package org.opensagetv.vibe.coremcp;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Fake public APIs plus owned temporary files, no server mutations. */
public final class SetupCommissionerTest {
    static class Api implements SetupCommissioner.Api {
        final Object plugin = new Object();
        final Map<String, String> fields = new LinkedHashMap<>();
        File directory; String lineup = "", epg = "Idle", status = "Ready";
        boolean busy, unknown, available = true, enabled = true, refuseSave, refuseSet, refuseCapture, missingCaptureDevices, missingMarkets;
        int writes;
        Api(File directory) { this.directory = directory;
            for (String key : new String[]{"provider.name", "provider.id", "xmltv.files", "xmltv.profile",
                    "sagetv.channel.IconDownload", "xmltv.tmdb.enrich"}) fields.put(key, ""); }
        public Object call(String name, Object... args) {
            switch (name) {
                case "GetCurrentlyRecordingMediaFiles": return unknown ? null : busy ? new Object[]{"recording"} : new Object[0];
                case "GetUIContextNames": case "GetConnectedClients": return new Object[0];
                case "GetInstalledPlugins": return available ? new Object[]{plugin} : new Object[0];
                case "GetPluginIdentifier": return "OpenSageTVVibeXMLTVPlugin";
                case "IsPluginEnabled": return enabled;
                case "GetPluginVersion": return "3.6.0";
                case "GetPluginConfigSettings": return new String[]{"provider.name", "provider.id", "xmltv.files", "xmltv.profile",
                    "sagetv.channel.IconDownload", "xmltv.tmdb.enrich", "provider.apply", "status"};
                case "GetPluginConfigValue": return "status".equals(args[1]) ? status : fields.get(args[1]);
                case "SetPluginConfigValue":
                    check(args[0] == plugin, "typed installed plugin required"); writes++;
                    if (refuseSet) return "rejected";
                    if ("provider.apply".equals(args[1])) status = refuseSave ? "ERROR: not saved" : "Provider saved; select its lineup in SageTV setup";
                    else { check(fields.containsKey(args[1]), "fixed setting only"); fields.put((String)args[1], (String)args[2]); }
                    return null;
                case "GetVideoDirectories": return new File[]{directory};
                case "GetDiskspaceRuleForVideoDirectory": return "Leave Free";
                case "GetDiskspaceSizeForVideoDirectory": return 123456789L;
                case "ChangeVideoDirectory":
                    check(args[0].equals(directory) && args[2].equals("Leave Free") && args[3].equals(123456789L), "exact original/rule/size");
                    writes++; directory = (File)args[1]; return null;
                case "GetCaptureDevices": return missingCaptureDevices ? null : new String[]{"HDHR"};
                case "GetCaptureDeviceInputs": return new String[]{"HDHR Digital TV Tuner 3"};
                case "GetLineupForCaptureDeviceInput": return lineup;
                case "GetLocalMarketsFromEPGServer": return missingMarkets ? null : new String[]{"FTA_60177"};
                case "GetEPGUpdateState": return epg;
                case "ConfigureInputForEPGDataLineup": writes++; if (refuseCapture) return false; lineup = (String)args[1]; return true;
                case "ReleaseCaptureDeviceInput": writes++; lineup = ""; return null;
                default: throw new AssertionError("Unexpected public API " + name);
            }
        }
    }
    static void check(boolean condition, String why) { if (!condition) throw new AssertionError(why); }
    static void reject(Runnable task) {
        try { task.run(); throw new AssertionError("Expected rejection"); }
        catch (IllegalArgumentException | IllegalStateException expected) { }
    }
    static Map<String, String> request(String operation) {
        Map<String, String> result = new LinkedHashMap<>(); result.put("operation", operation); return result;
    }
    static Map<String, String> write(String operation, Map<String, Object> state) {
        Map<String, String> result = request(operation); result.put("confirm", "true");
        result.put("expected_checkpoint", String.valueOf(state.get("checkpoint"))); return result;
    }
    public static void main(String[] args) throws Exception {
        Path temp = Files.createTempDirectory("vibe-setup-test-");
        Path guide = temp.resolve("guide.xml"); Files.write(guide, new byte[]{'<', 't', 'v', '/', '>'});
        Path old = Files.createDirectory(temp.resolve("old")), target = Files.createDirectory(temp.resolve("new"));
        try {
            Api api = new Api(old.toFile()); SetupCommissioner setup = new SetupCommissioner(api);
            Map<String, String> apply = write("apply", setup.xmltv(request("inspect")));
            apply.put("provider_name", "FTA_60177"); apply.put("provider_id", "2"); apply.put("source", guide.toString());
            apply.put("profile", "Generic"); apply.put("logos", "true"); apply.put("tmdb", "false");
            api.busy = true; reject(() -> setup.xmltv(apply)); api.busy = false;
            api.unknown = true; reject(() -> setup.xmltv(apply)); api.unknown = false;
            apply.put("confirm", "false"); reject(() -> setup.xmltv(apply)); apply.put("confirm", "true");
            apply.put("provider_id", "999"); reject(() -> setup.xmltv(apply)); apply.put("provider_id", "2");
            apply.put("source", "https://private:secret@example.test/feed.xml"); reject(() -> setup.xmltv(apply)); apply.put("source", guide.toString());
            apply.put("expected_checkpoint", "stale"); reject(() -> setup.xmltv(apply));
            apply.put("expected_checkpoint", String.valueOf(setup.xmltv(request("inspect")).get("checkpoint")));
            check(api.writes == 0, "all invalid/busy/unknown requests precede writes");
            check(Boolean.TRUE.equals(setup.xmltv(apply).get("saved")) && api.writes == 7, "six staged fields and one explicit Save");
            reject(() -> setup.xmltv(apply)); check(api.writes == 7, "old checkpoint never replays Save");
            apply.put("expected_checkpoint", String.valueOf(setup.xmltv(request("inspect")).get("checkpoint")));
            api.refuseSave = true; reject(() -> setup.xmltv(apply)); api.refuseSave = false;
            api.enabled = false; reject(() -> setup.xmltv(request("inspect"))); api.enabled = true;
            api.available = false; reject(() -> setup.xmltv(request("inspect"))); api.available = true;

            Map<String, String> replace = write("replace", setup.recordingDirectory(request("inspect")));
            replace.put("old_directory", old.toString()); replace.put("directory", target.toString());
            int before = api.writes; api.busy = true; reject(() -> setup.recordingDirectory(replace)); api.busy = false;
            replace.put("old_directory", "not configured"); reject(() -> setup.recordingDirectory(replace));
            replace.put("old_directory", old.toString()); replace.put("directory", temp.resolve("missing").toString());
            reject(() -> setup.recordingDirectory(replace)); replace.put("directory", target.toString());
            check(api.writes == before, "invalid storage never mutates");
            check(Boolean.TRUE.equals(setup.recordingDirectory(replace).get("changed")), "public ChangeVideoDirectory readback");
            check(Files.isDirectory(old) && Files.isDirectory(target), "no files/directories moved or deleted");
            reject(() -> setup.recordingDirectory(replace));
            try {
                Path link = Files.createSymbolicLink(temp.resolve("link"), target);
                Map<String,String> symlink = write("replace", setup.recordingDirectory(request("inspect")));
                symlink.put("old_directory", target.toString()); symlink.put("directory", link.toString());
                reject(() -> setup.recordingDirectory(symlink)); Files.delete(link);
            } catch (UnsupportedOperationException | java.nio.file.FileSystemException e) { /* non-Unix test host */ }

            Map<String, Object> capture = setup.captureInput(request("inspect")); api.epg = "Updating guide";
            api.missingCaptureDevices = true;
            try { setup.captureInput(request("inspect")); throw new AssertionError("Expected named capture inventory refusal"); }
            catch (IllegalStateException expected) { check(expected.getMessage().contains("GetCaptureDevices"), "capture API name retained"); }
            api.missingCaptureDevices = false;
            api.missingMarkets = true;
            try { setup.captureInput(request("inspect")); throw new AssertionError("Expected named lineup inventory refusal"); }
            catch (IllegalStateException expected) { check(expected.getMessage().contains("GetLocalMarketsFromEPGServer"), "lineup API name retained"); }
            api.missingMarkets = false;
            check(capture.get("checkpoint").equals(setup.captureInput(request("inspect")).get("checkpoint")), "EPG progress not a configuration race");
            Map<String, String> configure = write("configure", capture);
            configure.put("input", "HDHR Digital TV Tuner 3"); configure.put("lineup", "FTA_60177");
            configure.put("input", "invented input"); reject(() -> setup.captureInput(configure));
            configure.put("input", "HDHR Digital TV Tuner 3"); configure.put("lineup", "invented lineup"); reject(() -> setup.captureInput(configure));
            configure.put("lineup", "FTA_60177"); api.refuseCapture = true; reject(() -> setup.captureInput(configure)); api.refuseCapture = false;
            check(Boolean.TRUE.equals(setup.captureInput(configure).get("changed")), "discovered exact input and advertised lineup only");
            reject(() -> setup.captureInput(configure));
            Map<String, String> release = write("release", setup.captureInput(request("inspect"))); release.put("input", "HDHR Digital TV Tuner 3");
            check(Boolean.TRUE.equals(setup.captureInput(release).get("changed")) && api.lineup.isEmpty(), "explicit release and readback");
            reject(() -> setup.captureInput(release)); reject(() -> setup.captureInput(request("shell")));
            System.out.println("PASS bounded XMLTV/storage/capture public APIs, confirmation, CAS, idle/unknown, refusal and readback");
        } finally { Files.delete(guide); Files.delete(old); Files.delete(target); Files.delete(temp); }
    }
}
