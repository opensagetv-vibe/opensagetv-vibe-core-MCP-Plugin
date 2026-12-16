package org.opensagetv.vibe.coremcp;

/** No live server; typed public-API allowlist/concurrency/readback checks. */
public final class PluginCaptionSettingsTest {
    static final class Api implements PluginCaptionSettings.Api {
        final Object plugin=new Object();
        String value="false";
        boolean enabled=true, available=true, refuse;
        int writes;
        boolean busy;
        final java.util.Map<String,String> hardware=new java.util.LinkedHashMap<>();
        Api(){hardware.put("general.enabled","true");hardware.put("hardware.backend","auto");hardware.put("hardware.linux_render_device","/dev/dri/renderD128");
            hardware.put("hardware.hardware_decode","false");hardware.put("hardware.direct_hardware_decode","true");hardware.put("hardware.active_file_hardware_decode","false");hardware.put("filters.deinterlace","auto");
            hardware.put("closed_captions.preserve_a53cc","true");hardware.put("stdinctrl.intel185_uhd_open_gop_rate","false");hardware.put("stdinctrl.intel185_arc_open_gop_rate","false");hardware.put(PluginCaptionSettings.EOF_SETTING,"true");}
        public Object call(String name,Object... args) {
            if(name.equals("GetCurrentlyRecordingMediaFiles")||name.equals("GetUIContextNames")||name.equals("GetConnectedClients"))return busy?new Object[]{"busy"}:new Object[0];
            if (name.equals("GetInstalledPlugins")) return available ? new Object[]{plugin} : new Object[0];
            if (name.equals("GetPluginIdentifier")) return "SageTVFFmpegPluginLinux";
            check(args[0]==plugin,"typed installed object only");
            if (name.equals("IsPluginEnabled")) return enabled;
            if (name.equals("GetPluginConfigSettings")) return new String[]{PluginCaptionSettings.SETTING,PluginCaptionSettings.RATE_SETTING,"action.runBitrateTest","runtimeBitrateTest.status","adaptiveTest.sessions","action.adaptiveTest","general.enabled","hardware.backend","hardware.hardware_decode","hardware.direct_hardware_decode","hardware.active_file_hardware_decode","hardware.linux_render_device","filters.deinterlace","closed_captions.preserve_a53cc","stdinctrl.intel185_uhd_open_gop_rate","stdinctrl.intel185_arc_open_gop_rate",PluginCaptionSettings.EOF_SETTING};
            if(hardware.containsKey(args[1])) {
                if(name.equals("GetPluginConfigValue"))return hardware.get(args[1]);
                if(name.equals("SetPluginConfigValue")){writes++;hardware.put((String)args[1],(String)args[2]);return null;}
            }
            if(args[1].equals("adaptiveTest.sessions"))return "[]";
            if(args[1].equals("action.adaptiveTest")){writes++;return refuse?"refused":null;}
            if(args[1].equals("runtimeBitrateTest.status"))return "Not run";
            if(args[1].equals("action.last"))return "running";
            if(args[1].equals("action.runBitrateTest")){writes++;return null;}
            check(args[1].equals(PluginCaptionSettings.SETTING)||args[1].equals(PluginCaptionSettings.RATE_SETTING),"fixed non-secret Boolean only");
            if (name.equals("GetPluginConfigValue")) return value;
            if (name.equals("SetPluginConfigValue")) {
                writes++; if (refuse) return "private error text";
                value=(String)args[2]; return null;
            }
            throw new AssertionError("Unexpected API "+name);
        }
    }
    static void check(boolean good,String why) { if (!good) throw new AssertionError(why); }
    static void rejected(Runnable request) {
        try { request.run(); throw new AssertionError("Expected rejection"); }
        catch (IllegalArgumentException | IllegalStateException expected) { }
    }
    public static void main(String[] args) {
        Api api=new Api(); PluginCaptionSettings settings=new PluginCaptionSettings(api);
        String id="sagetvffmpegpluginlinux", key=PluginCaptionSettings.SETTING;
        check(settings.get(id,key).equals("false"),"read effective Boolean");
        check(settings.set(id,key,"false","true",true).equals("true"),"confirmed set/readback");
        rejected(() -> settings.set(id,key,"false","false",true));
        rejected(() -> settings.set(id,key,"true","false",false));
        rejected(() -> settings.set(id,key,"true","password",true));
        rejected(() -> settings.get("arbitraryplugin",key));
        rejected(() -> settings.get(id,"caption_side_channel.api_port"));
        check(api.writes==1,"invalid/stale requests never mutate");
        api.enabled=false; rejected(() -> settings.get(id,key)); api.enabled=true;
        api.available=false; rejected(() -> settings.get(id,key)); api.available=true;
        api.refuse=true; rejected(() -> settings.set(id,key,"true","false",true));
        api.refuse=false;
        check(settings.set(id,key,"true","false",true).equals("false"),"checkpoint restore");
        int before=api.writes;
        check(settings.bitrateTest(id,false,false).equals("Not run"),"diagnostic status read");
        rejected(()->settings.bitrateTest(id,true,false));
        check(api.writes==before,"diagnostic confirmation precedes write");
        check(settings.bitrateTest(id,true,true).equals("Not run")&&api.writes==before+1,"fixed settings diagnostic only");
        check(settings.get(id,PluginCaptionSettings.RATE_SETTING).equals("false"),"rate site allowlist read");
        check(settings.set(id,PluginCaptionSettings.RATE_SETTING,"false","true",true).equals("true"),"rate site confirmation/CAS");
        rejected(()->settings.set(id,"action.runBitrateTest","true","false",true));
        String handle="0123456789abcdef0123456789abcdef";
        before=api.writes;
        check(settings.adaptiveTest(id,"status",null,null,null,null,false).equals("[]"),"read only session discovery");
        rejected(()->settings.adaptiveTest(id,"override",handle,"0","2000","120",false));
        rejected(()->settings.adaptiveTest(id,"override",handle,"0","2000","301",true));
        rejected(()->settings.adaptiveTest(id,"override","bad","0","2000","120",true));
        rejected(()->settings.adaptiveTest(id,"override",handle,"0","249","120",true));
        rejected(()->settings.adaptiveTest("other","status",null,null,null,null,false));
        check(api.writes==before,"invalid adaptive commands never write");
        settings.adaptiveTest(id,"override",handle,"0","2000","120",true);
        settings.adaptiveTest(id,"clear",handle,"1",null,null,true);
        check(api.writes==before+2,"fixed override and clear only");
        api.refuse=true;rejected(()->settings.adaptiveTest(id,"override",handle,"2","2000","120",true));
        api.refuse=false;before=api.writes;
        check(settings.get(id,"hardware.backend").equals("auto"),"fixed hardware read");
        rejected(()->settings.set(id,"hardware.backend","auto","shell",true));
        api.busy=true;rejected(()->settings.set(id,"hardware.backend","auto","nvenc",true));api.busy=false;
        rejected(()->settings.set(id,"filters.deinterlace","auto","yadif arbitrary",true));
        check(api.writes==before,"hardware enum/busy refusals never write");
        check(settings.set(id,"hardware.backend","auto","nvenc",true).equals("nvenc"),"hardware CAS and readback");
        check(settings.set(id,"hardware.backend","nvenc","auto",true).equals("auto"),"hardware restoration");
        check(settings.set(id,"hardware.hardware_decode","false","true",true).equals("true"),"GPU decode bounded Boolean");
        check(settings.set(id,"hardware.direct_hardware_decode","true","false",true).equals("false"),"Owned GPU decode bounded Boolean");
        check(settings.set(id,"hardware.direct_hardware_decode","false","true",true).equals("true"),"Owned GPU decode restoration");
        check(settings.set(id,"hardware.linux_render_device","/dev/dri/renderD128","/dev/dri/renderD129",true).equals("/dev/dri/renderD129"),"render-node CAS readback");
        before=api.writes;
        for(String invalid:new String[]{"/dev/sda","/dev/dri/../sda","/dev/dri/renderD127","/dev/dri/renderD256","/dev/dri/renderD129\n","/dev/dri/renderD129;id"})
            rejected(()->settings.set(id,"hardware.linux_render_device","/dev/dri/renderD129",invalid,true));
        rejected(()->settings.set(id,"hardware.linux_render_device","/dev/dri/renderD128","/dev/dri/renderD128",true));
        rejected(()->settings.get("sagetvffmpegpluginwinx64","hardware.linux_render_device"));
        api.busy=true;rejected(()->settings.set(id,"hardware.linux_render_device","/dev/dri/renderD129","/dev/dri/renderD128",true));api.busy=false;
        check(api.writes==before,"invalid/stale/busy render changes never write");
        check(settings.set(id,"hardware.linux_render_device","/dev/dri/renderD129","/dev/dri/renderD128",true).equals("/dev/dri/renderD128"),"render-node restoration");
        for(String option:new String[]{"closed_captions.preserve_a53cc","stdinctrl.intel185_uhd_open_gop_rate","stdinctrl.intel185_arc_open_gop_rate",PluginCaptionSettings.EOF_SETTING}) {
            String original=api.hardware.get(option),changed="true".equals(original)?"false":"true";
            int checkpoint=api.writes;
            rejected(()->settings.set(id,option,original,changed,false));
            rejected(()->settings.set(id,option,changed,changed,true));
            rejected(()->settings.set(id,option,original,"arbitrary",true));
            api.busy=true;rejected(()->settings.set(id,option,original,changed,true));api.busy=false;
            check(api.writes==checkpoint,"invalid or busy profile/caption changes never write");
            check(settings.set(id,option,original,changed,true).equals(changed),"profile/caption CAS readback");
            check(settings.set(id,option,changed,original,true).equals(original),"profile/caption restore");
            if(option.startsWith("stdinctrl.intel185_"))rejected(()->settings.get("sagetvffmpegpluginwinx64",option));
        }
        rejected(()->settings.get(id,"stdinctrl.intel185_unknown_rate"));
        System.out.println("PASS: typed installed plugin Boolean scope/confirm/expected/readback/restore");
    }
}
