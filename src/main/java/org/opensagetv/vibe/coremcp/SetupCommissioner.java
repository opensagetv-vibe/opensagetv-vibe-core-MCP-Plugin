package org.opensagetv.vibe.coremcp;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Explicit admin setup through public SageTV/plugin APIs, never a generic proxy. */
final class SetupCommissioner {
    interface Api { Object call(String name, Object... args); }
    private final Api api;
    private static final String XMLTV = "opensagetvvibexmltvplugin";
    private static final String[] FIELDS = {"provider.name", "provider.id", "xmltv.files",
        "xmltv.profile", "sagetv.channel.IconDownload", "xmltv.tmdb.enrich"};
    private static final List<String> PROFILES = Arrays.asList("Generic", "EPG123", "Zap2XML",
        "Pluto", "Threadfin", "xTeVe", "IPTV", "OTA_FTA", "OTA_Local");

    SetupCommissioner(Api api) { this.api = api; }

    synchronized Map<String, Object> xmltv(Map<String, String> request) {
        String operation = operation(request, "inspect", "apply");
        Object plugin = xmltvPlugin();
        Map<String, Object> before = xmltvState(plugin);
        if ("inspect".equals(operation)) return before;
        confirmIdle(request, before);
        String name = required(request, "provider_name");
        String id = required(request, "provider_id");
        String source = required(request, "source");
        String profile = required(request, "profile");
        if (!name.matches("[A-Za-z0-9][A-Za-z0-9 _.-]{0,79}") || !id.matches("[1-9][0-9]{0,2}")
                || Integer.parseInt(id) > 998 || !PROFILES.contains(profile))
            throw new IllegalArgumentException("Bounded provider name, ID1..998 and shipped profile required");
        File file = existingPath(source, false);
        if (!(source.endsWith(".xml") || source.endsWith(".xmltv")) || !file.canRead())
            throw new IllegalArgumentException("Existing readable local XMLTV file required");
        String[] values = {name, id, source, profile, booleanValue(request, "logos"), booleanValue(request, "tmdb")};
        // Stage via the wrapper; only its explicit Save action owns provider-file writes.
        // A failed/uncertain request is inspected before retry, never auto-replayed.
        for (int i = 0; i < FIELDS.length; i++) set(plugin, FIELDS[i], values[i]);
        for (int i = 0; i < FIELDS.length; i++)
            if (!values[i].equals(api.call("GetPluginConfigValue", plugin, FIELDS[i])))
                throw new IllegalStateException("Provider staging readback differs; inspect before retry");
        idle();
        set(plugin, "provider.apply", "Save provider settings");
        Map<String, Object> after = xmltvState(plugin);
        if (!"Provider saved; select its lineup in SageTV setup".equals(after.get("status")))
            throw new IllegalStateException("XMLTV provider was not saved; inspect status before retry");
        after.put("saved", true);
        after.put("guideImported", false);
        return after;
    }

    synchronized Map<String, Object> recordingDirectory(Map<String, String> request) {
        String operation = operation(request, "inspect", "replace");
        Map<String, Object> before = directoryState();
        if ("inspect".equals(operation)) return before;
        confirmIdle(request, before);
        String oldPath = required(request, "old_directory"), newPath = required(request, "directory");
        File target = existingPath(newPath, true);
        if (!target.canRead() || !target.canWrite())
            throw new IllegalArgumentException("Existing writable recording directory required");
        Object[] current = array(api.call("GetVideoDirectories"));
        File selected = null;
        for (Object value : current) {
            if (!(value instanceof File)) throw new IllegalStateException("Unknown video directory type");
            File file = (File)value;
            if (file.getPath().equals(newPath)) throw new IllegalStateException("Target already configured; inspect first");
            if (file.getPath().equals(oldPath)) selected = file;
        }
        if (selected == null) throw new IllegalStateException("Exact existing recording directory required");
        Object rule = api.call("GetDiskspaceRuleForVideoDirectory", selected);
        Object size = api.call("GetDiskspaceSizeForVideoDirectory", selected);
        if (!(rule instanceof String) || !(size instanceof Number))
            throw new IllegalStateException("Unknown directory rule/size");
        idle();
        api.call("ChangeVideoDirectory", selected, target, rule, ((Number)size).longValue());
        Map<String, Object> after = directoryState();
        boolean found = false;
        for (Object value : array(api.call("GetVideoDirectories"))) {
            String path = ((File)value).getPath();
            if (path.equals(oldPath)) throw new IllegalStateException("Old directory still configured; inspect first");
            found |= path.equals(newPath);
        }
        if (!found) throw new IllegalStateException("Recording directory readback differs; inspect first");
        after.put("changed", true);
        after.put("filesMovedOrDeleted", false);
        return after;
    }

    synchronized Map<String, Object> captureInput(Map<String, String> request) {
        String operation = operation(request, "inspect", "configure", "release");
        Map<String, Object> before = captureState();
        if ("inspect".equals(operation)) return before;
        confirmIdle(request, before);
        String input = required(request, "input");
        boolean found = false;
        for (Object device : captureArray("GetCaptureDevices", api.call("GetCaptureDevices")))
            for (Object candidate : captureArray("GetCaptureDeviceInputs", api.call("GetCaptureDeviceInputs", device)))
                found |= input.equals(candidate);
        if (!found) throw new IllegalArgumentException("Exact discovered capture input required");
        String prior = string(api.call("GetLineupForCaptureDeviceInput", input));
        if ("release".equals(operation)) {
            if (prior.isEmpty()) throw new IllegalStateException("Input already unconfigured; inspect first");
            idle();
            api.call("ReleaseCaptureDeviceInput", input);
            if (!string(api.call("GetLineupForCaptureDeviceInput", input)).isEmpty())
                throw new IllegalStateException("Input release readback differs; inspect first");
        } else {
            String lineup = required(request, "lineup");
            if (!prior.isEmpty()) throw new IllegalStateException("Do not overwrite an existing source; release explicitly first");
            if (!Arrays.asList(captureArray("GetLocalMarketsFromEPGServer", api.call("GetLocalMarketsFromEPGServer"))).contains(lineup))
                throw new IllegalArgumentException("Exact advertised local lineup required");
            // A writable recording store must be configured before enabling a source.
            Object[] directories = array(api.call("GetVideoDirectories"));
            if (directories.length == 0) throw new IllegalStateException("Recording storage required before capture setup");
            for (Object path : directories)
                if (!(path instanceof File) || !((File)path).isDirectory() || !((File)path).canWrite())
                    throw new IllegalStateException("Every configured recording directory must be writable");
            idle();
            if (!Boolean.TRUE.equals(api.call("ConfigureInputForEPGDataLineup", input, lineup)))
                throw new IllegalStateException("Stock SageTV refused lineup; inspect before retry");
            if (!lineup.equals(api.call("GetLineupForCaptureDeviceInput", input)))
                throw new IllegalStateException("Capture lineup readback differs; inspect first");
        }
        Map<String, Object> after = captureState();
        after.put("changed", true);
        return after;
    }

    private Object xmltvPlugin() {
        Object selected = null;
        for (Object plugin : array(api.call("GetInstalledPlugins")))
            if (XMLTV.equalsIgnoreCase(string(api.call("GetPluginIdentifier", plugin)))) {
                if (selected != null) throw new IllegalStateException("Ambiguous XMLTV plugin");
                selected = plugin;
            }
        if (selected == null || !Boolean.TRUE.equals(api.call("IsPluginEnabled", selected)))
            throw new IllegalStateException("Installed enabled XMLTV wrapper required");
        List<Object> settings = Arrays.asList(array(api.call("GetPluginConfigSettings", selected)));
        for (String field : FIELDS) if (!settings.contains(field)) throw new IllegalStateException("XMLTV setting unavailable");
        if (!settings.contains("provider.apply") || !settings.contains("status"))
            throw new IllegalStateException("XMLTV Save/status unavailable");
        return selected;
    }

    private Map<String, Object> xmltvState(Object plugin) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("version", string(api.call("GetPluginVersion", plugin)));
        for (String field : FIELDS) result.put(field, string(api.call("GetPluginConfigValue", plugin, field)));
        result.put("status", string(api.call("GetPluginConfigValue", plugin, "status")));
        checkpoint(result);
        return result;
    }
    private Map<String, Object> directoryState() {
        List<String> rows = new ArrayList<>();
        for (Object value : array(api.call("GetVideoDirectories"))) {
            if (!(value instanceof File)) throw new IllegalStateException("Unknown video directory type");
            File file = (File)value;
            rows.add(file.getPath() + "\n" + string(api.call("GetDiskspaceRuleForVideoDirectory", file))
                + "\n" + string(api.call("GetDiskspaceSizeForVideoDirectory", file)));
        }
        Collections.sort(rows);
        Map<String, Object> result = new LinkedHashMap<>(); result.put("directories", rows); checkpoint(result); return result;
    }
    private Map<String, Object> captureState() {
        List<String> rows = new ArrayList<>();
        for (Object device : captureArray("GetCaptureDevices", api.call("GetCaptureDevices")))
            for (Object input : captureArray("GetCaptureDeviceInputs", api.call("GetCaptureDeviceInputs", device)))
                rows.add(string(input) + "\n" + string(api.call("GetLineupForCaptureDeviceInput", input)));
        Collections.sort(rows);
        List<String> lineups = new ArrayList<>();
        for (Object lineup : captureArray("GetLocalMarketsFromEPGServer", api.call("GetLocalMarketsFromEPGServer"))) lineups.add(string(lineup));
        Collections.sort(lineups);
        Map<String, Object> result = new LinkedHashMap<>(); result.put("inputs", rows); result.put("lineups", lineups);
        checkpoint(result);
        result.put("epgUpdateState", string(api.call("GetEPGUpdateState"))); return result;
    }
    private void set(Object plugin, String key, String value) {
        if (api.call("SetPluginConfigValue", plugin, key, value) != null)
            throw new IllegalStateException("XMLTV setting refused; inspect before retry");
    }
    private void idle() {
        for (String name : new String[]{"GetCurrentlyRecordingMediaFiles", "GetUIContextNames", "GetConnectedClients"})
            if (array(api.call(name)).length != 0) throw new IllegalStateException("Setup requires independently idle recordings/UI/clients");
    }
    private void confirmIdle(Map<String, String> request, Map<String, Object> state) {
        if (!"true".equals(request.get("confirm"))) throw new IllegalArgumentException("Setup requires confirm=true");
        if (!String.valueOf(state.get("checkpoint")).equals(required(request, "expected_checkpoint")))
            throw new IllegalStateException("Setup state changed; inspect before retry");
        idle();
    }
    private static File existingPath(String value, boolean directory) {
        File file = new File(value);
        try {
            if (!file.isAbsolute() || !file.getCanonicalPath().equals(file.getAbsolutePath()) || file.getParentFile() == null)
                throw new IllegalArgumentException("Canonical absolute existing path required");
            for (Path path = file.toPath(); path != null; path = path.getParent())
                if (Files.isSymbolicLink(path)) throw new IllegalArgumentException("Symlink traversal refused");
            if (directory ? !file.isDirectory() : !file.isFile()) throw new IllegalArgumentException("Existing path type differs");
            if (directory && (file.equals(new File(System.getProperty("user.home")))
                    || file.equals(new File(System.getProperty("user.dir")))))
                throw new IllegalArgumentException("Home/server directory is not recording storage");
            return file;
        } catch (IOException e) { throw new IllegalArgumentException("Existing path cannot be verified"); }
    }
    private static String operation(Map<String, String> request, String... allowed) {
        String operation = required(request, "operation");
        if (!Arrays.asList(allowed).contains(operation)) throw new IllegalArgumentException("Unknown setup operation");
        return operation;
    }
    private static String required(Map<String, String> request, String key) {
        String value = request.get(key);
        if (value == null || value.isEmpty() || value.length() > 1024 || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0)
            throw new IllegalArgumentException("Bounded required field: " + key);
        return value;
    }
    private static String booleanValue(Map<String, String> request, String key) {
        String value = required(request, key);
        if (!"true".equals(value) && !"false".equals(value)) throw new IllegalArgumentException("Boolean required: " + key);
        return value;
    }
    private static String string(Object value) { return value == null ? "" : String.valueOf(value); }
    private static Object[] array(Object value) {
        if (!(value instanceof Object[]) || ((Object[])value).length > 512)
            throw new IllegalStateException("Bounded public inventory unavailable");
        return (Object[])value;
    }
    private static Object[] captureArray(String apiName, Object value) {
        if (!(value instanceof Object[]) || ((Object[])value).length > 512)
            throw new IllegalStateException("Bounded public inventory unavailable: " + apiName);
        return (Object[])value;
    }
    private static void checkpoint(Map<String, Object> state) {
        try {
            StringBuilder encoding = new StringBuilder();
            for (Map.Entry<String, Object> entry : state.entrySet()) {
                token(encoding, entry.getKey());
                if (entry.getValue() instanceof List) {
                    List<?> list = (List<?>)entry.getValue(); encoding.append('L').append(list.size()).append(':');
                    for (Object value : list) token(encoding, String.valueOf(value));
                } else { encoding.append('S'); token(encoding, String.valueOf(entry.getValue())); }
            }
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(encoding.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder text = new StringBuilder(); for (byte value : hash) text.append(String.format("%02x", value & 255));
            state.put("checkpoint", text.toString());
        } catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException("SHA-256 unavailable", e); }
    }
    private static void token(StringBuilder target, String value) { target.append(value.length()).append(':').append(value); }
}
