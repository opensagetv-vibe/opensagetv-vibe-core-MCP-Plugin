package org.opensagetv.vibe.coremcp;

import java.util.Locale;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Commissioning-only control for the FFmpeg plugin caption listener. Uses a
 * typed installed Plugin from public APIs, never arbitrary expressions or a
 * direct INI write. Only one non-secret Boolean setting is exposed. Caller
 * checkpoints it and supplies the expected current value before any change.
 */
final class PluginCaptionSettings {
    interface Api { Object call(String name,Object... arguments); }
    private final Api api;
    private final Map<String, HardwareJob> hardwareJobs = new LinkedHashMap<>();
    private static final class HardwareJob {
        final String id=UUID.randomUUID().toString().replace("-", ""), request, plugin, version;
        String phase="queued", raw="", error="";
        HardwareJob(String request,String plugin,String version){this.request=request;this.plugin=plugin;this.version=version;}
    }
    static final String SETTING="caption_side_channel.enabled";
    static final String RATE_SETTING="stdinctrl.runtime_bitrate_control";
    static final String EOF_SETTING="stdinctrl.intel185_completed_eof_loop";
    PluginCaptionSettings(Api api) { this.api=api; }

    synchronized Map<String,Object> hardwareTest(Map<String,String> request) {
        String operation=request.get("operation");
        if("status".equals(operation)) {
            for(HardwareJob job:hardwareJobs.values()) if(job.id.equals(request.get("job_id")))return hardwareStatus(job);
            throw new IllegalArgumentException("Unknown hardware-test job; inspect after restart, never replay");
        }
        if(!"start".equals(operation)||!"true".equals(request.get("confirm")))
            throw new IllegalArgumentException("Hardware test requires explicit start/confirm=true");
        String key=request.get("request_id"),id=request.get("plugin_id"),version=request.get("expected_version");
        if(key==null||!key.matches("[0-9a-f]{32}")||version==null||!version.matches("[0-9]+(?:\\.[0-9]+){2,5}"))
            throw new IllegalArgumentException("Exact hardware-test request ID and installed version required");
        HardwareJob existing=hardwareJobs.get(key);
        if(existing!=null) {
            if(!existing.plugin.equals(id)||!existing.version.equals(version))throw new IllegalStateException("Request ID already owns a different test");
            return hardwareStatus(existing);
        }
        if(hardwareJobs.size()>=32||hardwareRunning())throw new IllegalStateException("Hardware-test capacity busy/full");
        Object selected=plugin(id,"action.runHardwareTest");plugin(id,"hardwareTest.raw");
        if(!version.equals(api.call("GetPluginVersion",selected)))throw new IllegalStateException("Installed plugin version changed");
        hardwareIdle();
        HardwareJob job=new HardwareJob(key,id,version);hardwareJobs.put(key,job);
        Thread worker=new Thread(()->runHardware(job),"VibeCoreMcpHardwareTest");worker.setDaemon(true);worker.start();
        return hardwareStatus(job);
    }
    private void runHardware(HardwareJob job) {
        try {
            synchronized(this){job.phase="running";}
            hardwareIdle();Object selected=plugin(job.plugin,"action.runHardwareTest");
            if(!job.version.equals(api.call("GetPluginVersion",selected)))throw new IllegalStateException("Installed plugin changed before test");
            Object failure=api.call("SetPluginConfigValue",selected,"action.runHardwareTest","run");
            String last=String.valueOf(api.call("GetPluginConfigValue",selected,"action.last"));
            if(failure!=null||!last.startsWith("hardware test complete:"))throw new IllegalStateException("Plugin hardware test refused/failed; do not reuse old result");
            Object value=api.call("GetPluginConfigValue",selected,"hardwareTest.raw");
            if(!(value instanceof String)||!((String)value).startsWith("{")||((String)value).length()>524288)
                throw new IllegalStateException("Bounded hardware result unavailable");
            synchronized(this){job.raw=(String)value;job.phase="complete";}
        } catch(RuntimeException failure) { synchronized(this){job.error="Hardware test failed or became unavailable; inspect plugin diagnostic";job.phase="failed";} }
    }
    private synchronized boolean hardwareRunning(){for(HardwareJob job:hardwareJobs.values())if("queued".equals(job.phase)||"running".equals(job.phase))return true;return false;}
    private Map<String,Object> hardwareStatus(HardwareJob job){
        Map<String,Object> result=new LinkedHashMap<>();result.put("jobId",job.id);result.put("pluginId",job.plugin);
        result.put("version",job.version);result.put("phase",job.phase);result.put("result",job.raw);result.put("error",job.error);
        result.put("terminal","complete".equals(job.phase)||"failed".equals(job.phase));return result;
    }
    private void hardwareIdle(){
        for(String query:new String[]{"GetCurrentlyRecordingMediaFiles","GetUIContextNames","GetConnectedClients"}){
            Object values=api.call(query);if(!(values instanceof Object[])||((Object[])values).length!=0)
                throw new IllegalStateException("Hardware test/settings require independently idle server");
        }
    }

    String get(String pluginId,String setting) {
        requireSetting(setting);
        Object plugin=plugin(pluginId,setting);
        return value(setting,api.call("GetPluginConfigValue",plugin,setting));
    }
    /** Fixed optional settings diagnostic, never an arbitrary plugin action. */
    String bitrateTest(String pluginId,boolean start,boolean confirm){
        if(start&&!confirm)throw new IllegalArgumentException("Bitrate test requires confirm=true");
        Object selected=plugin(pluginId,start?"action.runBitrateTest":"runtimeBitrateTest.status");
        if(start){
            Object error=api.call("SetPluginConfigValue",selected,"action.runBitrateTest","run");
            if(error!=null)throw new IllegalStateException("Plugin refused bitrate test");
            if(String.valueOf(api.call("GetPluginConfigValue",selected,"action.last")).startsWith("FAILED:"))
                throw new IllegalStateException("Plugin refused bitrate test; previous result was not a new run");
        }
        return String.valueOf(api.call("GetPluginConfigValue",selected,"runtimeBitrateTest.status"));
    }
    synchronized String set(String pluginId,String setting,String expected,String requested,boolean confirm) {
        requireSetting(setting);
        if (!confirm) throw new IllegalArgumentException("Plugin setting change requires confirm=true");
        String before=value(setting,expected), after=value(setting,requested);
        Object plugin=plugin(pluginId,setting);
        if (!before.equals(value(setting,api.call("GetPluginConfigValue",plugin,setting))))
            throw new IllegalStateException("Plugin setting changed since checkpoint");
        if (hardwareSetting(setting)) {
            if(hardwareRunning())throw new IllegalStateException("Hardware test is running");
            for (String query : new String[]{"GetCurrentlyRecordingMediaFiles","GetUIContextNames","GetConnectedClients"}) {
                Object inventory=api.call(query);
                if (!(inventory instanceof Object[]) || ((Object[])inventory).length!=0)
                    throw new IllegalStateException("Hardware settings require independently idle server");
            }
        }
        Object failure=api.call("SetPluginConfigValue",plugin,setting,after);
        if (failure !=null) throw new IllegalStateException("Plugin rejected setting change");
        String actual=value(setting,api.call("GetPluginConfigValue",plugin,setting));
        if (!actual.equals(after)) throw new IllegalStateException("Plugin setting readback differs");
        return actual;
    }
    String adaptiveTest(String pluginId,String operation,String session,String revision,String target,String seconds,boolean confirm){
        if(!"status".equals(operation)&&!"override".equals(operation)&&!"clear".equals(operation))
            throw new IllegalArgumentException("Adaptive test operation not allowlisted");
        Object selected=plugin(pluginId,"adaptiveTest.sessions");
        if(!"status".equals(operation)){
            if(!confirm||session==null||!session.matches("[0-9a-f]{32}")||revision==null||!revision.matches("[0-9]{1,12}"))
                throw new IllegalArgumentException("Confirmed exact adaptive session/revision required");
            if("clear".equals(operation)){target="0";seconds="0";}
            if(target==null||!target.matches("[0-9]{1,5}")||Integer.parseInt(target)<250||Integer.parseInt(target)>50000){
                if(!"clear".equals(operation))throw new IllegalArgumentException("Bitrate must be 250..50000 kbps");
            }
            if(seconds==null||!seconds.matches("[0-9]{1,3}")||!"clear".equals(operation)&&(Integer.parseInt(seconds)<15||Integer.parseInt(seconds)>300))
                throw new IllegalArgumentException("Override lease must be 15..300 seconds");
            plugin(pluginId,"action.adaptiveTest");
            Object failure=api.call("SetPluginConfigValue",selected,"action.adaptiveTest",session+":"+revision+":"+target+":"+seconds);
            if(failure!=null)throw new IllegalStateException("Adaptive test override refused");
        }
        return String.valueOf(api.call("GetPluginConfigValue",selected,"adaptiveTest.sessions"));
    }
    private Object plugin(String pluginId,String setting) {
        String id=pluginId ==null ? "" : pluginId.toLowerCase(Locale.US);
        if (("hardware.linux_render_device".equals(setting)||setting.startsWith("stdinctrl.intel185_")) && !"sagetvffmpegpluginlinux".equals(id))
            throw new IllegalArgumentException("Linux render selection requires the Linux plugin");
        if (!("sagetvffmpegpluginlinux".equals(id) || "sagetvffmpegpluginwinx64".equals(id))
                || !(SETTING.equals(setting)||RATE_SETTING.equals(setting)||hardwareSetting(setting)||"action.runBitrateTest".equals(setting)||"runtimeBitrateTest.status".equals(setting)||"adaptiveTest.sessions".equals(setting)||"action.adaptiveTest".equals(setting)||"action.runHardwareTest".equals(setting)||"hardwareTest.raw".equals(setting))) throw new IllegalArgumentException("Plugin setting not allowlisted");
        Object installed=api.call("GetInstalledPlugins");
        Object selected=null;
        if (installed instanceof Object[]) for (Object plugin:(Object[])installed) {
            if (!id.equals(String.valueOf(api.call("GetPluginIdentifier",plugin)).toLowerCase(Locale.US))) continue;
            if (selected !=null) throw new IllegalStateException("Ambiguous installed plugin");
            selected=plugin;
        }
        if (selected ==null || !Boolean.TRUE.equals(api.call("IsPluginEnabled",selected)))
            throw new IllegalStateException("Installed plugin unavailable or disabled");
        Object settings=api.call("GetPluginConfigSettings",selected);
        boolean found=false;
        if (settings instanceof Object[]) for (Object key:(Object[])settings) if (setting.equals(key)) found=true;
        if (!found) throw new IllegalStateException("Installed plugin lacks caption setting");
        return selected;
    }
    private static String bool(Object value) {
        if (value !=null && "true".equalsIgnoreCase(value.toString())) return "true";
        if (value !=null && "false".equalsIgnoreCase(value.toString())) return "false";
        throw new IllegalArgumentException("Boolean plugin value required");
    }
    private static boolean hardwareSetting(String setting) {
        return Arrays.asList("general.enabled","hardware.backend","hardware.hardware_decode","hardware.direct_hardware_decode",
                "hardware.active_file_hardware_decode","hardware.linux_render_device","filters.deinterlace",
                "closed_captions.preserve_a53cc","stdinctrl.intel185_uhd_open_gop_rate","stdinctrl.intel185_arc_open_gop_rate",EOF_SETTING).contains(setting);
    }
    private static void requireSetting(String setting) {
        if (!SETTING.equals(setting)&&!RATE_SETTING.equals(setting)&&!hardwareSetting(setting))
            throw new IllegalArgumentException("Plugin setting not allowlisted");
    }
    private static String value(String setting,Object value) {
        if ("hardware.linux_render_device".equals(setting)) {
            if (value instanceof String && ((String)value).matches("/dev/dri/renderD(?:12[89]|1[3-9][0-9]|2[0-4][0-9]|25[0-5])")) return (String)value;
            throw new IllegalArgumentException("Canonical Linux DRM render node128..255 required");
        }
        if ("hardware.backend".equals(setting)) {
            if (Arrays.asList("auto","vaapi","qsv","nvenc","amf","d3d12va","software").contains(value)) return (String)value;
            throw new IllegalArgumentException("Unknown hardware backend");
        }
        if ("filters.deinterlace".equals(setting)) {
            if (Arrays.asList("auto","on","off").contains(value)) return (String)value;
            throw new IllegalArgumentException("Unknown deinterlace policy");
        }
        return bool(value);
    }
}
