package org.opensagetv.vibe.coremcp;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/** General catalog installer. SageTV owns package resolution, checksums,
 * dependencies and installation; this class never writes files or Core state.
 * Local SageTVPluginsDev.xml and configured repositories share the stock API.
 * Jobs make a slow download/pending restart observable, not a retry trigger. */
final class PluginInstaller {
    private final CompanionSettings.Api api;
    private final Map<String,Job> jobs=new LinkedHashMap<String,Job>();
    private Job active;
    private final Map<String,RemovalJob> removals=new LinkedHashMap<String,RemovalJob>();
    private RemovalJob activeRemoval;
    private static final Set<String> TYPES=new HashSet<String>(Arrays.asList(
        "Standard","STVI","STV","Library","Theme","Images"));
    private static final class Job {
        final String id=UUID.randomUUID().toString().replace("-",""),plugin,version,context,checkpoint;
        final boolean activate;
        String phase="queued",result="",failure="";
        boolean restart,enabled,reloaded;
        Job(String plugin,String version,String context,String checkpoint,boolean activate){
            this.plugin=plugin;this.version=version;this.context=context;this.checkpoint=checkpoint;this.activate=activate;
        }
        boolean terminal(){return Arrays.asList("complete","restart_required","failed").contains(phase);}
    }
    private static final class RemovalJob {
        final String id=UUID.randomUUID().toString().replace("-",""),plugin,version,context;
        String phase="queued",result="",failure="";
        boolean restart;
        RemovalJob(String plugin,String version,String context){
            this.plugin=plugin;this.version=version;this.context=context;
        }
        boolean terminal(){return Arrays.asList("complete","restart_required","failed").contains(phase);}
    }
    PluginInstaller(CompanionSettings.Api api){this.api=api;}
    static String id(String value){
        if(value==null||!value.matches("[A-Za-z0-9_][A-Za-z0-9_. -]{0,255}"))
            throw new IllegalArgumentException("Exact catalog plugin identifier required");
        return value;
    }
    private static String version(String value){
        if(value==null||!value.matches("[0-9]{1,10}(?:\\.[0-9]{1,10}){0,10}"))
            throw new IllegalArgumentException("Exact numeric catalog version required");
        return value;
    }
    private Object[] array(Object value,String what){
        if(!(value instanceof Object[]))throw new IllegalStateException(what+" unavailable");
        return (Object[])value;
    }
    private String text(Object value,int max){
        if(!(value instanceof String))throw new IllegalStateException("Plugin metadata unavailable");
        String s=(String)value;return s.length()>max?s.substring(0,max):s;
    }
    private boolean bool(Object value){
        if(!(value instanceof Boolean))throw new IllegalStateException("Plugin status unavailable");
        return (Boolean)value;
    }
    private Map<String,Object> metadata(Object plugin,String expected){
        Map<String,Object> out=new LinkedHashMap<String,Object>();
        String actual=id(text(api.global("GetPluginIdentifier",plugin),256));
        if(expected!=null&&!actual.equalsIgnoreCase(expected))throw new IllegalStateException("Catalog identity mismatch");
        String type=text(api.global("GetPluginType",plugin),32);
        if(!TYPES.contains(type))throw new IllegalStateException("Unknown stock plugin type");
        out.put("pluginId",actual);out.put("version",version(text(api.global("GetPluginVersion",plugin),120)));
        out.put("type",type);out.put("name",text(api.global("GetPluginName",plugin),256));
        List<String> deps=new ArrayList<String>();
        Object[] dependencies=array(api.global("GetPluginDependencies",plugin),"Dependencies");
        if(dependencies.length>128)throw new IllegalStateException("Too many plugin dependencies");
        for(Object dep:dependencies)deps.add(text(dep,512));out.put("dependencies",deps);
        return out;
    }
    private String fingerprint(Map<String,Object> value){
        try{
            byte[] digest=MessageDigest.getInstance("SHA-256").digest(Json.encode(value).getBytes(StandardCharsets.UTF_8));
            StringBuilder out=new StringBuilder();for(byte b:digest)out.append(String.format(Locale.ROOT,"%02x",b&255));return out.toString();
        }catch(Exception impossible){throw new IllegalStateException(impossible);}
    }
    private Object installed(String plugin){
        Object found=null;
        for(Object candidate:array(api.global("GetInstalledPlugins"),"Installed inventory"))
            if(plugin.equalsIgnoreCase(String.valueOf(api.global("GetPluginIdentifier",candidate)))){
                if(found!=null)throw new IllegalStateException("Ambiguous installed plugin");found=candidate;
            }
        return found;
    }
    private Object candidate(String plugin){
        Object value=api.global("GetAvailablePluginForID",id(plugin));
        if(value==null)throw new IllegalStateException("Plugin absent from configured repository/local catalog");
        return value;
    }
    private Object scoped(String context,String method,Object... args){
        return context.isEmpty()?api.global(method,args):api.ui(context,method,args);
    }
    private void context(String context){
        if(context==null||context.length()>160)throw new IllegalArgumentException("Invalid UI context");
        if(!context.isEmpty()){
            for(Object c:array(api.global("GetUIContextNames"),"UI contexts"))if(context.equals(c))return;
            throw new IllegalArgumentException("Unknown selected UI context");
        }
    }
    private void idle(String context){
        if(array(api.global("GetCurrentlyRecordingMediaFiles"),"Recording status").length!=0)
            throw new IllegalStateException("Active recording; install refused");
        Object[] uis=array(api.global("GetUIContextNames"),"UI contexts");
        int clients=array(api.global("GetConnectedClients"),"Connected clients").length;
        if(context.isEmpty()?(uis.length!=0||clients!=0):
            (uis.length!=1||!context.equals(uis[0])||clients>1))
            throw new IllegalStateException("Requires idle server or one isolated selected commissioning UI");
    }
    private void refresh(boolean refresh){
        if(refresh){
            if(active!=null&&!active.terminal())throw new IllegalStateException("Install active; do not refresh its catalog");
            api.global("RefreshAvailablePlugins");
        }
    }
    synchronized Map<String,Object> catalog(String query,int offset,int limit,boolean refresh){
        if(query==null||query.length()>160||offset<0||offset>100000||limit<1||limit>100)
            throw new IllegalArgumentException("Bounded query/offset/limit required");
        refresh(refresh);List<Map<String,Object>> matches=new ArrayList<Map<String,Object>>();
        for(Object plugin:array(api.global("GetAllAvailablePlugins"),"Catalog")){
            Map<String,Object> meta=metadata(plugin,null);
            if((meta.get("pluginId")+" "+meta.get("name")).toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))matches.add(meta);
        }
        Collections.sort(matches,(a,b)->a.get("pluginId").toString().compareToIgnoreCase(b.get("pluginId").toString()));
        Map<String,Object> out=new LinkedHashMap<String,Object>();out.put("total",matches.size());out.put("offset",offset);
        out.put("plugins",new ArrayList<Map<String,Object>>(matches.subList(Math.min(offset,matches.size()),Math.min(offset+limit,matches.size()))));
        out.put("source","configured_repositories_and_local_catalog");return out;
    }
    synchronized Map<String,Object> inspect(String plugin,String context,boolean refresh){
        id(plugin);context(context);refresh(refresh);Object value=candidate(plugin);
        Map<String,Object> meta=metadata(value,plugin),out=new LinkedHashMap<String,Object>(meta);
        out.put("catalogCheckpoint",fingerprint(meta));
        boolean compatible=bool(scoped(context,"IsPluginCompatible",value));out.put("compatible",compatible);
        if(!compatible)out.put("incompatibilityReason",text(scoped(context,"GetPluginIncompatabilityReason",value),1024));
        Object current=installed(plugin);out.put("installed",current!=null);
        if(current!=null){out.put("installedVersion",metadata(current,plugin).get("version"));
            if("Standard".equals(meta.get("type"))||"STVI".equals(meta.get("type")))
                out.put("enabled",bool(scoped("STVI".equals(meta.get("type"))?context:"","IsPluginEnabled",current)));
        }
        out.put("source","configured_repositories_and_local_catalog");return out;
    }
    synchronized Map<String,Object> start(String plugin,String expected,String checkpoint,String context,boolean activate,boolean confirm){
        id(plugin);version(expected);context(context);
        if(!confirm||checkpoint==null||!checkpoint.matches("[0-9a-f]{64}"))throw new IllegalArgumentException("Confirmed catalog checkpoint required");
        // Repeated start/status after an HTTP timeout cannot reinstall a package.
        for(Job j:jobs.values())if(j.plugin.equalsIgnoreCase(plugin)&&j.version.equals(expected)&&j.checkpoint.equals(checkpoint)&&j.context.equals(context)&&j.activate==activate)return snapshot(j);
        if(active!=null&&!active.terminal())throw new IllegalStateException("Another plugin installation is active");
        if(activeRemoval!=null&&!activeRemoval.terminal())throw new IllegalStateException("Another plugin removal is active");
        if(activeRemoval!=null&&activeRemoval.restart)throw new IllegalStateException("Prior removal requires restart; verify it before another install");
        if(active!=null&&active.restart)throw new IllegalStateException("Prior installation requires restart; verify it before another install");
        if(jobs.size()>=64)throw new IllegalStateException("Installation history full; restart/verify before continuing");
        verify(plugin,expected,checkpoint,context);idle(context);
        Job job=new Job(plugin,expected,context,checkpoint,activate);jobs.put(job.id,job);active=job;
        Thread worker=new Thread(()->run(job),"Vibe-plugin-installer");worker.setDaemon(true);worker.start();
        return snapshot(job);
    }
    private Object verify(String plugin,String expected,String checkpoint,String context){
        Object value=candidate(plugin);Map<String,Object> meta=metadata(value,plugin);
        if(!expected.equals(meta.get("version"))||!checkpoint.equals(fingerprint(meta)))throw new IllegalStateException("Catalog checkpoint changed; inspect again");
        if("STVI".equals(meta.get("type"))&&context.isEmpty())throw new IllegalArgumentException("STVI requires its exact selected UI");
        if(!bool(scoped(context,"IsPluginCompatible",value)))throw new IllegalStateException("Plugin incompatible with selected server/UI");
        return value;
    }
    private void run(Job job){
        try{
            // Recheck on the worker immediately before mutation; queued preflight
            // is not an activity reservation. No lock held during downloads.
            Object value=verify(job.plugin,job.version,job.checkpoint,job.context);idle(job.context);
            synchronized(this){job.phase="installing";}
            Object result=scoped(job.context,"InstallPlugin",value);
            if(!("OK".equals(result)||"RESTART".equals(result)))throw new IllegalStateException("Stock plugin manager: "+String.valueOf(result));
            synchronized(this){job.result=(String)result;job.restart="RESTART".equals(result);}
            Object current=installed(job.plugin);
            if(current==null||!job.version.equals(metadata(current,job.plugin).get("version")))throw new IllegalStateException("Installed version readback differs");
            String type=String.valueOf(metadata(current,job.plugin).get("type"));
            // Pending Java classes are never enabled/reloaded before restart.
            if(!job.restart&&job.activate&&(type.equals("Standard")||type.equals("STVI"))&&
                bool(scoped(type.equals("STVI")?job.context:"","CanPluginBeDisabled",current))){
                String scope=type.equals("STVI")?job.context:"";
                if(!bool(scoped(scope,"IsPluginEnabled",current))&&!Boolean.TRUE.equals(scoped(scope,"EnablePlugin",current)))
                    throw new IllegalStateException("EnablePlugin failed");
                if(type.equals("STVI")){
                    Object stv=api.ui(job.context,"GetCurrentSTVFile");
                    if(!(stv instanceof String)||((String)stv).isEmpty()||!Boolean.TRUE.equals(api.ui(job.context,"LoadSTVFile",stv)))
                        throw new IllegalStateException("Selected STVI reload failed");
                    synchronized(this){job.reloaded=true;}
                }
                if(!bool(scoped(scope,"IsPluginEnabled",current)))throw new IllegalStateException("Enabled readback failed");
                synchronized(this){job.enabled=true;}
            }
            synchronized(this){job.phase=job.restart?"restart_required":"complete";}
        }catch(Exception failure){synchronized(this){job.failure=failure.getClass().getSimpleName()+": "+String.valueOf(failure.getMessage());
            if(job.failure.length()>1024)job.failure=job.failure.substring(0,1024);job.phase="failed";}}
    }
    synchronized Map<String,Object> status(String jobId){
        if(jobId==null||!jobId.matches("[0-9a-f]{32}")||!jobs.containsKey(jobId))throw new IllegalArgumentException("Unknown install job; inspect installed state after restart");
        return snapshot(jobs.get(jobId));
    }
    /** Stock-plugin-manager removal only. Installed dependents and the bridge itself are protected. */
    synchronized Map<String,Object> startUninstall(String plugin,String expected,String context,boolean confirm){
        id(plugin);version(expected);context(context);
        if(!confirm)throw new IllegalArgumentException("Confirmed installed-version checkpoint required");
        if("OpenSageTVVibeCoreMCPPlugin".equalsIgnoreCase(plugin))
            throw new IllegalArgumentException("Cannot remove the active control bridge");
        for(RemovalJob job:removals.values())if(job.plugin.equalsIgnoreCase(plugin)&&job.version.equals(expected)&&job.context.equals(context)){
            // A retry of a completed removal is idempotent only while the
            // plugin remains absent. Reinstallation starts a new lifecycle.
            if(!"complete".equals(job.phase)||installed(plugin)==null)return removalSnapshot(job);
        }
        if(active!=null&&!active.terminal())throw new IllegalStateException("Plugin installation is active");
        if(active!=null&&active.restart)throw new IllegalStateException("Prior installation requires restart; verify it before removal");
        if(activeRemoval!=null&&!activeRemoval.terminal())throw new IllegalStateException("Another plugin removal is active");
        if(activeRemoval!=null&&activeRemoval.restart)throw new IllegalStateException("Prior removal requires restart; verify it before another removal");
        if(removals.size()>=64)throw new IllegalStateException("Removal history full; verify installed state after restart");
        verifyRemoval(plugin,expected,context);idle(context);
        RemovalJob job=new RemovalJob(plugin,expected,context);removals.put(job.id,job);activeRemoval=job;
        Thread worker=new Thread(()->runRemoval(job),"Vibe-plugin-removal");worker.setDaemon(true);worker.start();
        return removalSnapshot(job);
    }
    private Object verifyRemoval(String plugin,String expected,String context){
        Object value=installed(plugin);
        if(value==null)throw new IllegalStateException("Plugin is not installed; inspect before retry");
        Map<String,Object> meta=metadata(value,plugin);
        if(!expected.equals(meta.get("version")))throw new IllegalStateException("Installed version changed; inspect again");
        for(Object other:array(api.global("GetInstalledPlugins"),"Installed inventory")){
            String otherId=id(text(api.global("GetPluginIdentifier",other),256));
            if(otherId.equalsIgnoreCase(plugin))continue;
            for(Object dependency:array(api.global("GetPluginDependencies",other),"Dependencies")){
                String item=text(dependency,512);
                if(item.regionMatches(true,0,"Plugin: ",0,8)){
                    String remainder=item.substring(8);
                    if(remainder.equalsIgnoreCase(plugin)||remainder.regionMatches(true,0,plugin+" ",0,plugin.length()+1))
                        throw new IllegalStateException("Installed dependent plugin blocks removal: "+otherId);
                }
            }
        }
        return value;
    }
    private void runRemoval(RemovalJob job){
        try{
            Object value=verifyRemoval(job.plugin,job.version,job.context);idle(job.context);
            synchronized(this){job.phase="removing";}
            Object result=scoped(job.context,"UninstallPlugin",value);
            if(!("OK".equals(result)||"RESTART".equals(result)))
                throw new IllegalStateException("Stock plugin manager: "+String.valueOf(result));
            synchronized(this){job.result=(String)result;job.restart="RESTART".equals(result);}
            if(!job.restart&&installed(job.plugin)!=null)
                throw new IllegalStateException("Installed plugin still present after uninstall");
            synchronized(this){
                job.phase=job.restart?"restart_required":"complete";
                if(!job.restart){jobs.clear();active=null;}
            }
        }catch(Exception failure){synchronized(this){
            job.failure=failure.getClass().getSimpleName()+": "+String.valueOf(failure.getMessage());
            if(job.failure.length()>1024)job.failure=job.failure.substring(0,1024);
            job.phase="failed";
        }}
    }
    synchronized Map<String,Object> uninstallStatus(String jobId){
        if(jobId==null||!jobId.matches("[0-9a-f]{32}")||!removals.containsKey(jobId))
            throw new IllegalArgumentException("Unknown uninstall job; inspect installed state after restart");
        return removalSnapshot(removals.get(jobId));
    }
    private Map<String,Object> removalSnapshot(RemovalJob job){
        Map<String,Object> out=new LinkedHashMap<String,Object>();
        out.put("jobId",job.id);out.put("pluginId",job.plugin);out.put("version",job.version);
        out.put("phase",job.phase);out.put("terminal",job.terminal());out.put("uninstallResult",job.result);
        out.put("restartRequired",job.restart);out.put("restarted",false);
        if(!job.failure.isEmpty())out.put("error",job.failure);
        return out;
    }
    private Map<String,Object> snapshot(Job job){
        Map<String,Object> out=new LinkedHashMap<String,Object>();out.put("jobId",job.id);out.put("pluginId",job.plugin);out.put("version",job.version);
        out.put("phase",job.phase);out.put("terminal",job.terminal());out.put("installResult",job.result);
        out.put("restartRequired",job.restart);out.put("restarted",false);out.put("enabledReadback",job.enabled);out.put("uiReloaded",job.reloaded);
        if(!job.failure.isEmpty())out.put("error",job.failure);
        return out;
    }
}
