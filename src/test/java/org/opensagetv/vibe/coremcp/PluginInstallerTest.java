package org.opensagetv.vibe.coremcp;

import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public final class PluginInstallerTest {
    static void check(boolean value){if(!value)throw new AssertionError("General plugin installer contract");}
    static void rejects(Runnable work){try{work.run();throw new AssertionError("Expected refusal");}catch(IllegalArgumentException|IllegalStateException expected){}}
    static final class Api implements CompanionSettings.Api {
        String type="Standard",id="any-third-party-plugin",version="1.2.3.20261128.123456",result="OK";
        volatile boolean installed,enabled,compatible=true,unknown,recording,otherClient;
        volatile int installs,uninstalls,enables,reloads,refreshes;
        boolean ui,fileOnly,dependent;
        final Object candidate=new Object(),current=new Object(),dependentPlugin=new Object();
        CountDownLatch hold;
        public Object global(String name,Object... args){
            if(name.equals("GetAllAvailablePlugins"))return new Object[]{candidate};
            if(name.equals("RefreshAvailablePlugins")){refreshes++;return true;}
            if(name.equals("GetAvailablePluginForID"))return args[0].equals(id)?candidate:null;
            if(name.equals("GetInstalledPlugins"))return installed?(dependent?new Object[]{current,dependentPlugin}:new Object[]{current}):new Object[0];
            if(name.equals("GetPluginIdentifier"))return args[0]==dependentPlugin?"dependent-plugin":id;
            if(name.equals("GetPluginVersion"))return args[0]==dependentPlugin?"1.0":version;
            if(name.equals("GetPluginType"))return type;
            if(name.equals("GetPluginName"))return "Local or repository fixture";
            if(name.equals("GetPluginDependencies"))return args[0]==dependentPlugin?new String[]{"Plugin: "+id+" 1.0+"}:new String[]{"Plugin: test-dependency 1.0+"};
            if(name.equals("IsPluginCompatible"))return compatible;
            if(name.equals("GetPluginIncompatabilityReason"))return "Fixture platform mismatch";
            if(name.equals("GetCurrentlyRecordingMediaFiles"))return unknown?null:recording?new Object[]{"recording"}:new Object[0];
            if(name.equals("GetUIContextNames"))return ui?new String[]{"selected-ui"}:new String[0];
            if(name.equals("GetConnectedClients"))return otherClient?new Object[]{"other"}:new Object[0];
            if(name.equals("InstallPlugin")){
                check(args[0]==candidate);installs++;
                if(hold!=null)try{check(hold.await(5,TimeUnit.SECONDS));}catch(InterruptedException failure){throw new IllegalStateException(failure);}
                installed=true;return result;
            }
            if(name.equals("UninstallPlugin")){check(args[0]==current);uninstalls++;installed=false;return result;}
            if(name.equals("CanPluginBeDisabled"))return !fileOnly&&(type.equals("Standard")||type.equals("STVI"));
            if(name.equals("IsPluginEnabled"))return enabled;
            if(name.equals("EnablePlugin")){check(args[0]==current);enables++;enabled=true;return true;}
            throw new AssertionError("Unexpected global API: "+name);
        }
        public Object ui(String context,String name,Object... args){
            check(context.equals("selected-ui"));
            if(name.equals("GetCurrentSTVFile"))return "/fixed/current/stv.xml";
            if(name.equals("LoadSTVFile")){check(args[0].equals("/fixed/current/stv.xml"));reloads++;return true;}
            return global(name,args);
        }
    }
    static Map<String,Object> inspect(PluginInstaller service,Api api){return service.inspect(api.id,api.ui?"selected-ui":"",false);}
    static Map<String,Object> start(PluginInstaller service,Api api){
        return service.start(api.id,api.version,(String)inspect(service,api).get("catalogCheckpoint"),api.ui?"selected-ui":"",true,true);
    }
    static Map<String,Object> finish(PluginInstaller service,Map<String,Object> job)throws Exception{
        long end=System.nanoTime()+TimeUnit.SECONDS.toNanos(5);
        while(!Boolean.TRUE.equals(job.get("terminal"))){check(System.nanoTime()<end);Thread.sleep(5);job=service.status((String)job.get("jobId"));}
        return job;
    }
    static Map<String,Object> finishRemoval(PluginInstaller service,Map<String,Object> job)throws Exception{
        long end=System.nanoTime()+TimeUnit.SECONDS.toNanos(5);
        while(!Boolean.TRUE.equals(job.get("terminal"))){check(System.nanoTime()<end);Thread.sleep(5);job=service.uninstallStatus((String)job.get("jobId"));}
        return job;
    }
    public static void main(String[] args)throws Exception{
        for(String type:Arrays.asList("Standard","STVI","STV","Library","Theme","Images")){
            Api api=new Api();api.type=type;api.ui=type.equals("STVI");PluginInstaller service=new PluginInstaller(api);
            Map<String,Object> info=inspect(service,api);check(Boolean.TRUE.equals(info.get("compatible")));
            check(((List<?>)service.catalog("fixture",0,1,true).get("plugins")).size()==1&&api.refreshes==1);
            Map<String,Object> job=start(service,api);String handle=(String)job.get("jobId");job=finish(service,job);
            check("complete".equals(job.get("phase"))&&api.installs==1);
            check(api.enables==(type.equals("Standard")||type.equals("STVI")?1:0));
            check(api.reloads==(type.equals("STVI")?1:0));
            check(handle.equals(start(service,api).get("jobId"))&&api.installs==1);
        }
        Api api=new Api();PluginInstaller service=new PluginInstaller(api);
        Api web=new Api();web.fileOnly=true;web.id="sagetvwebplayer";
        PluginInstaller webService=new PluginInstaller(web);
        Map<String,Object> webJob=finish(webService,start(webService,web));
        check("complete".equals(webJob.get("phase"))&&web.installs==1&&web.enables==0);
        check(Boolean.FALSE.equals(webJob.get("enabledReadback")));
        Api spaced=new Api();spaced.id="The Complete Comcast Transparent Channel Logo Pack";spaced.type="Images";
        PluginInstaller catalogNames=new PluginInstaller(spaced);
        check(((List<?>)catalogNames.catalog("Comcast",0,10,false).get("plugins")).size()==1);
        check("complete".equals(finish(catalogNames,start(catalogNames,spaced)).get("phase")));
        String checkpoint=(String)inspect(service,api).get("catalogCheckpoint");
        rejects(()->service.start(api.id,api.version,checkpoint,"",true,false));
        rejects(()->service.start(api.id,"1.0",checkpoint,"",true,true));
        rejects(()->service.start(api.id,api.version,new String(new char[64]).replace('\0','0'),"",true,true));
        rejects(()->service.inspect("file:///arbitrary.zip","",false));
        rejects(()->service.inspect("missing-plugin","",false));
        rejects(()->service.catalog("",0,101,false));
        rejects(()->service.status("00000000000000000000000000000000"));
        api.recording=true;rejects(()->start(service,api));api.recording=false;
        api.unknown=true;rejects(()->start(service,api));api.unknown=false;
        api.otherClient=true;rejects(()->start(service,api));api.otherClient=false;
        api.compatible=false;check("Fixture platform mismatch".equals(inspect(service,api).get("incompatibilityReason")));
        rejects(()->start(service,api));api.compatible=true;api.type="STVI";
        rejects(()->start(service,api));check(api.installs==0);
        Api pending=new Api();pending.result="RESTART";PluginInstaller deferred=new PluginInstaller(pending);
        Map<String,Object> job=finish(deferred,start(deferred,pending));
        check("restart_required".equals(job.get("phase"))&&pending.enables==0&&pending.reloads==0);
        check(Boolean.FALSE.equals(job.get("restarted")));
        pending.version="1.2.4";rejects(()->start(deferred,pending));
        Api failed=new Api();failed.result="FAILED - dependency";PluginInstaller refused=new PluginInstaller(failed);
        job=finish(refused,start(refused,failed));check("failed".equals(job.get("phase"))&&failed.enables==0);
        check(start(refused,failed).get("jobId").equals(job.get("jobId"))&&failed.installs==1);
        Api slow=new Api();slow.hold=new CountDownLatch(1);PluginInstaller async=new PluginInstaller(slow);
        job=start(async,slow);check(!Boolean.TRUE.equals(job.get("terminal")));
        check(job.get("jobId").equals(start(async,slow).get("jobId")));
        rejects(()->async.catalog("",0,1,true));slow.hold.countDown();finish(async,job);check(slow.installs==1);
        Api removal=new Api();removal.installed=true;PluginInstaller manager=new PluginInstaller(removal);
        rejects(()->manager.startUninstall(removal.id,removal.version,"",false));
        rejects(()->manager.startUninstall(removal.id,"1.2.2","",true));
        removal.dependent=true;rejects(()->manager.startUninstall(removal.id,removal.version,"",true));removal.dependent=false;
        removal.recording=true;rejects(()->manager.startUninstall(removal.id,removal.version,"",true));removal.recording=false;
        removal.unknown=true;rejects(()->manager.startUninstall(removal.id,removal.version,"",true));removal.unknown=false;
        Map<String,Object> removeJob=manager.startUninstall(removal.id,removal.version,"",true);
        removeJob=finishRemoval(manager,removeJob);
        check("complete".equals(removeJob.get("phase"))&&removal.uninstalls==1&&!removal.installed);
        check(removeJob.get("jobId").equals(manager.startUninstall(removal.id,removal.version,"",true).get("jobId")));
        rejects(()->manager.uninstallStatus("00000000000000000000000000000000"));
        Map<String,Object> reinstalled=finish(manager,start(manager,removal));
        check("complete".equals(reinstalled.get("phase"))&&removal.installed&&removal.installs==1);
        Map<String,Object> secondRemoval=finishRemoval(manager,
                manager.startUninstall(removal.id,removal.version,"",true));
        check("complete".equals(secondRemoval.get("phase"))&&removal.uninstalls==2&&!removal.installed);
        check(!secondRemoval.get("jobId").equals(removeJob.get("jobId")));
        System.out.println("PASS general local/repository catalog, six types, version/checkpoint, activity, async/idempotency, pending restart and failure contracts");
    }
}
