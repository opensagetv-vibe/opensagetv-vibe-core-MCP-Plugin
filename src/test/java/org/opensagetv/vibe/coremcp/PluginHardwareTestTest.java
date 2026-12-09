package org.opensagetv.vibe.coremcp;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** Fixed public plugin action is asynchronous, guarded and never replayed. */
public final class PluginHardwareTestTest {
    static class Api implements PluginCaptionSettings.Api {
        final CountDownLatch started=new CountDownLatch(1),finish=new CountDownLatch(1);
        boolean busy,unknown,enabled=true,refused;String version="0.1.36",last="previous PASS";
        int calls;
        public Object call(String name,Object... args){
            switch(name){
                case "GetInstalledPlugins":return new Object[]{"plugin"};
                case "GetPluginIdentifier":return "sagetvffmpegpluginlinux";
                case "IsPluginEnabled":return enabled;
                case "GetPluginVersion":return version;
                case "GetPluginConfigSettings":return new Object[]{"action.runHardwareTest","hardwareTest.raw","hardware.backend"};
                case "GetCurrentlyRecordingMediaFiles":return unknown?null:busy?new Object[]{"recording"}:new Object[0];
                case "GetUIContextNames":case "GetConnectedClients":return new Object[0];
                case "SetPluginConfigValue":
                    if(!"action.runHardwareTest".equals(args[1]))throw new AssertionError("No arbitrary setting");
                    calls++;started.countDown();
                    try{if(!finish.await(5,TimeUnit.SECONDS))throw new IllegalStateException("Test latch timed out");}
                    catch(InterruptedException e){throw new IllegalStateException(e);}
                    last=refused?"FAILED: busy":"hardware test complete: synthetic result";return null;
                case "GetPluginConfigValue":
                    if("action.last".equals(args[1]))return last;
                    if("hardware.backend".equals(args[1]))return "auto";
                    return "{\"state\":\"complete\",\"backends\":{}}";
                default:throw new AssertionError(name);
            }
        }
    }
    static Map<String,String> start(){Map<String,String> r=new LinkedHashMap<>();r.put("operation","start");r.put("plugin_id","sagetvffmpegpluginlinux");r.put("expected_version","0.1.36");r.put("request_id","aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");r.put("confirm","true");return r;}
    static void reject(Runnable action){try{action.run();throw new AssertionError("Expected refusal");}catch(IllegalArgumentException|IllegalStateException expected){}}
    static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    static Map<String,Object> await(PluginCaptionSettings control,String id)throws Exception{
        Map<String,String> r=new LinkedHashMap<>();r.put("operation","status");r.put("job_id",id);
        long end=System.nanoTime()+TimeUnit.SECONDS.toNanos(5);
        for(;;){Map<String,Object> value=control.hardwareTest(r);if(Boolean.TRUE.equals(value.get("terminal")))return value;
            check(System.nanoTime()<end,"Bounded test finish");Thread.sleep(5);}
    }
    public static void main(String[] args)throws Exception{
        Api api=new Api();PluginCaptionSettings control=new PluginCaptionSettings(api);Map<String,String> r=start();
        r.put("confirm","false");reject(()->control.hardwareTest(r));r.put("confirm","true");
        api.busy=true;reject(()->control.hardwareTest(r));api.busy=false;
        api.unknown=true;reject(()->control.hardwareTest(r));api.unknown=false;
        api.version="0.1.35";reject(()->control.hardwareTest(r));api.version="0.1.36";
        api.enabled=false;reject(()->control.hardwareTest(r));api.enabled=true;
        Map<String,Object> first=control.hardwareTest(r);String id=(String)first.get("jobId");
        check(api.started.await(5,TimeUnit.SECONDS),"Worker accepted without blocking HTTP");
        check(id.equals(control.hardwareTest(r).get("jobId")),"Duplicate only polls");
        Map<String,String> conflict=start();conflict.put("expected_version","0.1.37");reject(()->control.hardwareTest(conflict));
        Map<String,String> other=start();other.put("request_id","bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb");reject(()->control.hardwareTest(other));
        reject(()->control.set("sagetvffmpegpluginlinux","hardware.backend","auto","nvenc",true));
        api.finish.countDown();Map<String,Object> done=await(control,id);
        check("complete".equals(done.get("phase"))&&api.calls==1,"Exactly one executed action");
        check(id.equals(control.hardwareTest(r).get("jobId"))&&api.calls==1,"Completed request never replays");
        Map<String,String> status=new LinkedHashMap<>();status.put("operation","status");status.put("job_id",id);
        reject(()->new PluginCaptionSettings(api).hardwareTest(status));
        Api bad=new Api();bad.refused=true;bad.finish.countDown();PluginCaptionSettings failed=new PluginCaptionSettings(bad);
        Map<String,Object> badJob=failed.hardwareTest(start());
        Map<String,Object> failure=await(failed,(String)badJob.get("jobId"));
        check("failed".equals(failure.get("phase"))&&"".equals(failure.get("result")),"Old PASS cannot be a new failed result");
        System.out.println("PASS fixed hardware async job, confirmation/version/idle/custody/no replay/refusal guards");
    }
}
