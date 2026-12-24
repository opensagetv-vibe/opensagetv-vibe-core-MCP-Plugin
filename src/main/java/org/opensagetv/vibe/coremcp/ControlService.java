package org.opensagetv.vibe.coremcp;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import sage.SageTV;

final class ControlService {
    static final int CAPABILITY_VERSION = 1;
    private static final Set<String> COMMANDS = Collections.unmodifiableSet(
            new LinkedHashSet<String>(Arrays.asList(
                    "TV", "Back", "Home", "Options", "Info", "Full Screen On", "Full Screen Off",
                    "Play", "Pause", "Stop", "Time Scroll",
                    "Skip Fwd", "Skip Bkwd", "Channel Up", "Channel Down",
                    "Up", "Down", "Left", "Right", "Select",
                    "DVD Menu", "DVD Title Menu", "DVD Return",
                    "DVD Next Chapter", "DVD Prev Chapter",
                    "DVD Audio Change", "DVD Subtitle Change", "DVD Subtitle Toggle", "DVD Angle Change")));
    private static final List<String> ACTIONS = Collections.unmodifiableList(Arrays.asList(
            "capabilities", "server.activity", "setup.xmltv", "setup.recording_directory", "setup.capture_input", "guide.current", "guide.refresh", "recording.test", "ui.list", "ui.state", "ui.command",
            "media.resolve_exact_path", "media.watch", "media.seek", "media.control",
            "media.clear_watched", "channel.tune", "captions.get", "captions.set", "captions.trace",
            "library.add_import_path", "library.remove_import_path", "library.scan", "diagnostics.snapshot", "diagnostics.threads",
            "plugin.config_get", "plugin.config_set", "plugin.lifecycle", "plugin.dvd_fail_process",
            "plugin.commission_available", "plugin.commission_install", "plugin.bitrate_test", "plugin.adaptive_test", "plugin.hardware_test",
            "plugin.catalog", "plugin.inspect", "plugin.install", "plugin.install_status", "plugin.uninstall", "plugin.uninstall_status",
            "companion.config_get", "companion.config_set", "companion.dvd_hook", "companion.ts_hook",
            "companion.dvd_intent", "companion.dvd_bookmark", "companion.metadata_review", "companion.metadata_get",
            "companion.available", "companion.status", "companion.install"));
    private final PluginCaptionSettings pluginCaptionSettings=new PluginCaptionSettings(
            (name,arguments) -> api(name,arguments));
    private final SetupCommissioner setupCommissioner = new SetupCommissioner((name, arguments) -> api(name, arguments));
    private final GuideRecordingCommissioner guideCommissioner = new GuideRecordingCommissioner((name, arguments) -> api(name, arguments));
    private final CompanionSettings companionSettings = new CompanionSettings(new CompanionSettings.Api() {
        public Object global(String name, Object... arguments) { return api(name, arguments); }
        public Object ui(String context, String name, Object... arguments) {
            return apiUI(context, name, arguments);
        }
    });
    private volatile Map<String, Object> mediaPathIndex = Collections.emptyMap();
    private final CompanionInstaller companionInstaller = new CompanionInstaller(new CompanionSettings.Api() {
        public Object global(String name, Object... arguments) { return api(name, arguments); }
        public Object ui(String context, String name, Object... arguments) {
            return apiUI(context, name, arguments);
        }
    });
    private final PluginCommissioner pluginCommissioner = new PluginCommissioner(new CompanionSettings.Api() {
        public Object global(String name, Object... arguments) { return api(name, arguments); }
        public Object ui(String context, String name, Object... arguments) {
            return apiUI(context, name, arguments);
        }
    });
    private volatile long mediaPathIndexTime;
    private final PluginInstaller pluginInstaller = new PluginInstaller(new CompanionSettings.Api() {
        public Object global(String name,Object... arguments){return api(name,arguments);}
        public Object ui(String context,String name,Object... arguments){return apiUI(context,name,arguments);}
    });
    private final PluginLifecycle pluginLifecycle = new PluginLifecycle(new CompanionSettings.Api() {
        public Object global(String name, Object... arguments) { return api(name, arguments); }
        public Object ui(String context, String name, Object... arguments) { return apiUI(context, name, arguments); }
    });

    Map<String, Object> execute(Map<String, String> request) {
        String action = required(request, "action");
        if (!ACTIONS.contains(action)) throw new IllegalArgumentException("Unsupported action: " + action);
        Map<String, Object> result;
        if ("capabilities".equals(action)) result = capabilities();
        else if ("server.activity".equals(action)) result = serverActivity();
        else if ("setup.xmltv".equals(action)) result = setupCommissioner.xmltv(request);
        else if ("setup.recording_directory".equals(action)) result = setupCommissioner.recordingDirectory(request);
        else if ("setup.capture_input".equals(action)) result = setupCommissioner.captureInput(request);
        else if ("guide.current".equals(action)) result = guideCommissioner.guide(
                Integer.parseInt(request.containsKey("offset") ? request.get("offset") : "0"),
                Integer.parseInt(request.containsKey("limit") ? request.get("limit") : "25"));
        else if ("guide.refresh".equals(action)) result = guideCommissioner.refresh(request);
        else if ("recording.test".equals(action)) result = guideCommissioner.recording(request);
        else if ("plugin.hardware_test".equals(action)) result = pluginCaptionSettings.hardwareTest(request);
        else if ("diagnostics.threads".equals(action)) result = JvmThreadSnapshot.capture();
        else if ("ui.list".equals(action)) result = uiList();
        else if ("ui.state".equals(action)) result = uiState(context(request));
        else if ("ui.command".equals(action)) result = uiCommand(context(request), required(request, "command"));
        else if ("media.resolve_exact_path".equals(action)) result = mediaInfo(resolveExactPath(required(request, "path")));
        else if ("media.watch".equals(action)) result = watch(request);
        else if ("media.seek".equals(action)) result = seek(request);
        else if ("media.control".equals(action)) result = control(request);
        else if ("media.clear_watched".equals(action)) result = clearWatched(request);
        else if ("channel.tune".equals(action)) result = tune(context(request), required(request, "channel"));
        else if ("captions.get".equals(action)) result = captionGet(context(request));
        else if ("captions.set".equals(action)) result = captionSet(context(request), required(request, "state"));
        else if ("captions.trace".equals(action)) result = captionTrace(required(request, "state"));
        else if ("library.add_import_path".equals(action)) result = libraryAddImportPath(request);
        else if ("library.remove_import_path".equals(action)) result = libraryRemoveImportPath(request);
        else if ("library.scan".equals(action)) result = libraryScan(bool(request, "wait_until_done", false));
        else if("plugin.adaptive_test".equals(action)){
            result=map();result.put("sessions",pluginCaptionSettings.adaptiveTest(required(request,"plugin_id"),
                required(request,"operation"),request.get("session_id"),request.get("expected_revision"),
                request.get("target_kbps"),request.get("lease_seconds"),bool(request,"confirm",false)));
        }
        else if("plugin.catalog".equals(action)) result=pluginInstaller.catalog(
            request.containsKey("query")?request.get("query"):"",
            Integer.parseInt(request.containsKey("offset")?request.get("offset"):"0"),
            Integer.parseInt(request.containsKey("limit")?request.get("limit"):"50"),bool(request,"refresh",false));
        else if("plugin.inspect".equals(action)) result=pluginInstaller.inspect(required(request,"plugin_id"),
            request.containsKey("context")?request.get("context"):"",bool(request,"refresh",false));
        else if("plugin.install".equals(action)) result=pluginInstaller.start(required(request,"plugin_id"),
            required(request,"expected_version"),required(request,"catalog_checkpoint"),
            request.containsKey("context")?request.get("context"):"",bool(request,"activate",true),bool(request,"confirm",false));
        else if("plugin.install_status".equals(action)) result=pluginInstaller.status(required(request,"job_id"));
        else if("plugin.uninstall".equals(action)) result=pluginInstaller.startUninstall(required(request,"plugin_id"),
            required(request,"expected_installed_version"),request.containsKey("context")?request.get("context"):"",
            bool(request,"confirm",false));
        else if("plugin.uninstall_status".equals(action)) result=pluginInstaller.uninstallStatus(required(request,"job_id"));
        else if("plugin.bitrate_test".equals(action)){
            result=map();result.put("status",pluginCaptionSettings.bitrateTest(
                required(request,"plugin_id"),bool(request,"start",false),bool(request,"confirm",false)));
        }
        else if ("plugin.config_get".equals(action) || "plugin.config_set".equals(action)) {
            result=map();
            String plugin=required(request,"plugin_id"), setting=required(request,"setting");
            String value="plugin.config_get".equals(action)
                    ? pluginCaptionSettings.get(plugin,setting)
                    : pluginCaptionSettings.set(plugin,setting,required(request,"expected"),
                            required(request,"value"),bool(request,"confirm",false));
            result.put("pluginId",plugin); result.put("setting",setting); result.put("value",value);
        }
        else if ("plugin.lifecycle".equals(action)) {
            if (!request.containsKey("expected") || !request.containsKey("enabled"))
                throw new IllegalArgumentException("Boolean lifecycle checkpoint required");
            result = pluginLifecycle.lifecycle(context(request), required(request,"plugin_id"),
                    CompanionSettings.enabledValue(required(request,"expected")),
                    CompanionSettings.enabledValue(required(request,"enabled")), bool(request,"confirm",false));
        }
        else if ("plugin.dvd_fail_process".equals(action)) {
            result = pluginLifecycle.failDvdProcess(context(request), required(request,"plugin_id"),
                    required(request,"expected_session"), bool(request,"confirm",false));
        }
        else if ("plugin.commission_available".equals(action)) {
            result = pluginCommissioner.available(required(request, "plugin_id"),
                    bool(request, "refresh", false));
        }
        else if ("plugin.commission_install".equals(action)) {
            String id = required(request, "plugin_id");
            result = pluginCommissioner.install(PluginCommissioner.SAGEMC_ID.equals(id)
                            ? "" : context(request), id,
                    required(request, "expected_version"), bool(request, "confirm", false));
        }
        else if ("companion.dvd_bookmark".equals(action)) result=companionSettings.dvdBookmark(context(request));
        else if ("companion.dvd_intent".equals(action)) {
            result=map();result.put("status",companionSettings.dvdIntent(context(request),
                    required(request,"operation"),bool(request,"confirm",false)));
        }
        else if ("companion.metadata_get".equals(action)) {
            result=map();String field=required(request,"field");
            result.put("field",field);result.put("value",companionSettings.metadataGet(
                    Integer.parseInt(required(request,"media_id")),field));
        }
        else if ("companion.metadata_review".equals(action)) {
            result=map();result.put("status",companionSettings.metadataReview(
                    Integer.parseInt(required(request,"media_id")),required(request,"field"),
                    request.get("expected"),request.get("value"),bool(request,"confirm",false)));
        }
        else if ("companion.config_get".equals(action) || "companion.config_set".equals(action)) {
            result = map();
            String key = required(request, "setting");
            String value = "companion.config_get".equals(action) ? companionSettings.get(key)
                    : companionSettings.set(key, required(request, "expected"),
                            required(request, "value"), bool(request, "confirm", false));
            result.put("setting", key); result.put("value", value);
        }
        else if ("companion.dvd_hook".equals(action) || "companion.ts_hook".equals(action)) {
            Boolean enabled = request.containsKey("enabled")
                    ? CompanionSettings.enabledValue(request.get("enabled")) : null;
            result = "companion.ts_hook".equals(action)
                    ? companionSettings.tsHook(context(request), request.get("expected"),
                            enabled, bool(request, "confirm", false))
                    : companionSettings.hook(context(request), request.get("expected"),
                            enabled, bool(request, "confirm", false));
        }
        else if ("companion.available".equals(action)) {
            result = companionInstaller.available(bool(request, "refresh", false));
        }
        else if ("companion.status".equals(action)) result = companionInstaller.status();
        else if ("companion.install".equals(action)) {
            result = companionInstaller.install(required(request, "expected_version"),
                    bool(request, "confirm", false));
        }
        else result = diagnostics(request.get("context"));
        result.put("ok", Boolean.TRUE);
        result.put("action", action);
        result.put("capabilityVersion", Integer.valueOf(CAPABILITY_VERSION));
        result.put("timestampMs", Long.valueOf(System.currentTimeMillis()));
        return result;
    }

    private Map<String, Object> capabilities() {
        Map<String, Object> out = map();
        out.put("plugin", SageTVCoreMcpPlugin.NAME);
        out.put("pluginVersion", SageTVCoreMcpPlugin.VERSION);
        out.put("actions", ACTIONS);
        out.put("uiCommands", COMMANDS);
        out.put("stockSageJarRequired", Boolean.TRUE);
        out.put("arbitraryApi", Boolean.FALSE);
        out.put("arbitraryFilesystem", Boolean.FALSE);
        out.put("miniClientProtocolExtensions", Boolean.FALSE);
        return out;
    }

    private Map<String, Object> uiList() {
        Map<String, Object> out = map();
        out.put("contexts", strings(api("GetUIContextNames")));
        out.put("connectedClients", strings(api("GetConnectedClients")));
        return out;
    }

    /** Read-only public-API preflight; zero UI clients alone is not idle proof. */
    private Map<String, Object> serverActivity() {
        int recordings = recordingCount(api("GetCurrentlyRecordingMediaFiles"));
        int contexts = activityArrayCount(api("GetUIContextNames"), "UI context");
        int clients = activityArrayCount(api("GetConnectedClients"), "Connected client");
        Map<String, Object> out = map();
        out.put("recordingCount", Integer.valueOf(recordings));
        out.put("uiContextCount", Integer.valueOf(contexts));
        out.put("connectedClientCount", Integer.valueOf(clients));
        out.put("safeToRestart", Boolean.valueOf(recordings == 0 && contexts == 0 && clients == 0));
        return out;
    }

    static int recordingCount(Object recordingFiles) {
        return activityArrayCount(recordingFiles, "Recording");
    }

    static int activityArrayCount(Object values, String label) {
        if (!(values instanceof Object[]))
            throw new IllegalStateException(label + " status unavailable; not idle proof");
        return ((Object[]) values).length;
    }

    private Map<String, Object> uiState(String context) {
        requireContext(context);
        Map<String, Object> out = map();
        out.put("context", context);
        out.put("fullyLoaded", boolObject(apiUI(context, "IsMediaPlayerFullyLoaded")));
        out.put("loading", boolObject(apiUI(context, "IsMediaPlayerLoading")));
        out.put("dvd", boolObject(apiUI(context, "IsCurrentMediaFileDVD")));
        out.put("dvdMenu", safeBoolean(context, "IsShowingDVDMenu"));
        if (Boolean.TRUE.equals(out.get("dvd"))) {
            // Public read-only evidence; zero remains unknown, never a passed
            // angle switch. No private VM access or normal playback dependency.
            out.put("dvdTitle", safeNumber(context, "GetDVDCurrentTitle"));
            out.put("dvdChapter", safeNumber(context, "GetDVDCurrentChapter"));
            out.put("dvdAngle", safeNumber(context, "GetDVDCurrentAngle"));
            out.put("dvdAngleCount", safeNumber(context, "GetDVDNumberOfAngles"));
        }
        Object media = apiUI(context, "GetCurrentMediaFile");
        if (media != null) out.put("media", mediaInfo(media));
        // These public APIs also expose stock TS audio choices. Do not limit
        // inventory evidence to IsCurrentMediaFileDVD or infer a source track
        // from the single transcoded output decoder. Testing only, no writes.
        try { out.put("audioTracks", AudioLanguageState.describe(
                apiUI(context,"GetDVDAvailableLanguages"),apiUI(context,"GetDVDCurrentLanguage"))); }
        catch(RuntimeException unavailable) { out.put("audioTracks",AudioLanguageState.describe(null,null)); }
        out.put("mediaTimeMs", number(apiUI(context, "GetMediaTime")));
        out.put("rawMediaTimeMs", safeNumber(context, "GetRawMediaTime"));
        out.put("durationMs", number(apiUI(context, "GetMediaDuration")));
        out.put("seekStartMs", number(apiUI(context, "GetAvailableSeekingStart")));
        out.put("seekEndMs", number(apiUI(context, "GetAvailableSeekingEnd")));
        out.put("playbackRate", number(apiUI(context, "GetPlaybackRate")));
        out.put("captionState", string(apiUI(context, "GetMediaPlayerClosedCaptionState")));
        return out;
    }

    private Map<String, Object> uiCommand(String context, String command) {
        requireContext(context);
        if (!COMMANDS.contains(command)) throw new IllegalArgumentException("Command is not allowlisted: " + command);
        // DVD navigation must not depend on which STV menu happens to own the
        // UI event. Stock SageTV exposes DirectPlaybackControl specifically
        // for this purpose. Generic arrows remain SageCommand events outside
        // an active DVD menu so normal STV navigation is unchanged.
        long[] dvdControl = dvdControlForCommand(command,
                safeBoolean(context, "IsShowingDVDMenu").booleanValue());
        if (dvdControl != null) {
            apiUI(context, "DirectPlaybackControl", new Object[]{
                    Integer.valueOf((int) dvdControl[0]),
                    Long.valueOf(dvdControl[1]), Long.valueOf(dvdControl[2])});
        } else {
            apiUI(context, "SageCommand", new Object[]{canonicalCommand(command)});
        }
        Map<String, Object> out = map();
        out.put("context", context);
        out.put("command", command);
        if (dvdControl==null) out.put("dispatchedCommand",canonicalCommand(command));
        out.put("accepted", Boolean.TRUE);
        return out;
    }

    static long[] dvdControlForCommand(String command, boolean showingMenu) {
        if ("DVD Menu".equals(command)) return new long[]{201, 2, 0};
        if ("DVD Title Menu".equals(command)) return new long[]{201, 1, 0};
        if ("DVD Next Chapter".equals(command)) return new long[]{206, 0, 0};
        if ("DVD Prev Chapter".equals(command)) return new long[]{207, 0, 0};
        if ("DVD Return".equals(command)) return new long[]{209, 0, 0};
        if ("DVD Subtitle Change".equals(command)) return new long[]{214, -1, -1};
        if ("DVD Subtitle Toggle".equals(command)) return new long[]{215, 0, 0};
        if ("DVD Audio Change".equals(command)) return new long[]{216, -1, -1};
        if ("DVD Angle Change".equals(command)) return new long[]{213, -1, -1};
        if (!showingMenu) return null;
        if ("Select".equals(command)) return new long[]{208, 0, 0};
        if ("Up".equals(command)) return new long[]{210, 1, 0};
        if ("Right".equals(command)) return new long[]{210, 2, 0};
        if ("Down".equals(command)) return new long[]{210, 3, 0};
        if ("Left".equals(command)) return new long[]{210, 4, 0};
        return null;
    }

    /** Friendly bridge labels are not all valid SageCommand names. Use the
     * stock stable internal names, which also survive UI language changes.
     * This mapping never admits a command outside the existing allowlist. */
    static String canonicalCommand(String command) {
        if (!COMMANDS.contains(command)) throw new IllegalArgumentException("Command not allowlisted");
        if ("Skip Fwd".equals(command)) return "ff";
        if ("Skip Bkwd".equals(command)) return "rew";
        if ("Channel Up".equals(command)) return "ch_up";
        if ("Channel Down".equals(command)) return "ch_down";
        if ("DVD Next Chapter".equals(command)) return "dvd_chapter_up";
        if ("DVD Prev Chapter".equals(command)) return "dvd_chapter_down";
        return command.toLowerCase(java.util.Locale.ROOT).replace(' ','_');
    }

    private Map<String, Object> watch(Map<String, String> request) {
        String context = context(request);
        requireContext(context);
        Object media;
        if (present(request, "media_id")) media = mediaById(intValue(request, "media_id", 0, 1, Integer.MAX_VALUE));
        else media = resolveExactPath(required(request, "path"));
        int id = mediaId(media);
        apiUI(context, "Watch", new Object[]{media});
        // Watch is a request, not a playback-health test. On stock Core the
        // media-state APIs below may cross a MiniClient decoder/socket while
        // it is being replaced. Do not hold the authenticated HTTP request on
        // that path unless the caller explicitly asks for the legacy wait.
        boolean fromBeginning = bool(request, "from_beginning", false);
        int waitMs = intValue(request, "wait_ms", defaultWatchWaitMs(fromBeginning), 0, 60000);
        boolean observed = waitMs > 0 && waitForMedia(context, id, waitMs);
        Long soughtTo = null;
        if (observed && fromBeginning) {
            long start = seekStart(context);
            apiUI(context, "Seek", new Object[]{Long.valueOf(Math.max(0, start))});
            soughtTo = Long.valueOf(Math.max(0, start));
        }
        Map<String, Object> out = map();
        out.put("context", context);
        out.put("media", mediaInfo(media));
        out.put("accepted", Boolean.TRUE);
        out.put("observed", Boolean.valueOf(observed));
        out.put("fromBeginning", Boolean.valueOf(fromBeginning));
        out.put("fromBeginningApplied", Boolean.valueOf(soughtTo != null));
        if (soughtTo != null) out.put("seekTargetMs", soughtTo);
        /*
         * Do not append uiState() here.  A DVD Watch can be accepted while
         * MiniDVDPlayer is still replacing its push transport.  uiState()
         * calls IsShowingDVDMenu/GetMediaTime/GetMediaDuration, which cross
         * the MiniClient media socket synchronously; during that replacement
         * those reads can wait for the old decoder generation and hold the
         * SageTV UI lock.  The HTTP caller then times out even though Watch
         * succeeded, and a repeated exact-path start can disconnect a healthy
         * client.  The watch response already contains the resolved media and
         * bounded observed flag.  Callers that need a complete state snapshot
         * may request ui.state after playback has settled.
         *
         * Keep a small response object for compatibility with clients that
         * log the former state field, but populate it only from values already
         * proven in this method; no player/socket API is called here.
         */
        Map<String, Object> watchState = map();
        watchState.put("context", context);
        watchState.put("fullyLoaded", Boolean.valueOf(observed));
        watchState.put("media", mediaInfo(media));
        watchState.put("deferredPlayerSnapshot", Boolean.TRUE);
        out.put("state", watchState);
        return out;
    }

    private Map<String, Object> seek(Map<String, String> request) {
        String context = context(request);
        requireContext(context);
        long requested = longValue(request, "target_ms", 0, Long.MAX_VALUE);
        boolean absolute = bool(request, "absolute", false);
        boolean dvd = boolObject(apiUI(context, "IsCurrentMediaFileDVD")).booleanValue();
        long start = seekStart(context);
        long end = number(apiUI(context, "GetAvailableSeekingEnd")).longValue();
        long target = absolute || dvd ? requested : safeAdd(start, requested);
        target = Math.max(dvd ? 0 : start, target);
        if (end > 0) target = Math.min(end, target);
        apiUI(context, "Seek", new Object[]{Long.valueOf(target)});
        Map<String, Object> out = map();
        out.put("context", context);
        out.put("requestedTargetMs", Long.valueOf(requested));
        out.put("absoluteTargetMs", Long.valueOf(target));
        out.put("coordinate", absolute ? "absolute" : "media_relative");
        out.put("dvd", Boolean.valueOf(dvd));
        out.put("accepted", Boolean.TRUE);
        return out;
    }

    private Map<String, Object> control(Map<String, String> request) {
        String context = context(request);
        requireContext(context);
        String operation = required(request, "operation").toLowerCase();
        if ("play".equals(operation)) apiUI(context, "Play");
        else if ("pause".equals(operation)) apiUI(context, "Pause");
        else if ("play_pause".equals(operation)) apiUI(context, "PlayPause");
        else if ("stop".equals(operation)) apiUI(context, "CloseAndWaitUntilClosed");
        else if ("skip_forward".equals(operation)) apiUI(context, "SkipForward");
        else if ("skip_forward2".equals(operation)) apiUI(context, "SkipForward2");
        else if ("skip_backward".equals(operation)) apiUI(context, "SkipBackwards");
        else if ("skip_backward2".equals(operation)) apiUI(context, "SkipBackwards2");
        else if ("rate".equals(operation)) {
            double rate = doubleValue(request, "rate", -64.0, 64.0);
            apiUI(context, "SetPlaybackRate", new Object[]{Float.valueOf((float) rate)});
        } else throw new IllegalArgumentException("Unsupported media operation: " + operation);
        Map<String, Object> out = map();
        out.put("context", context);
        out.put("operation", operation);
        out.put("accepted", Boolean.TRUE);
        return out;
    }

    private Map<String, Object> tune(String context, String channel) {
        requireContext(context);
        if (!channel.matches("[0-9A-Za-z._-]{1,32}")) throw new IllegalArgumentException("Invalid channel syntax");
        apiUI(context, "ChannelSet", new Object[]{channel});
        Map<String, Object> out = map();
        out.put("context", context);
        out.put("channel", channel);
        out.put("accepted", Boolean.TRUE);
        return out;
    }

    private Map<String, Object> captionGet(String context) {
        requireContext(context);
        Map<String, Object> out = map();
        out.put("context", context);
        out.put("state", string(apiUI(context, "GetMediaPlayerClosedCaptionState")));
        out.put("stvFile", string(apiUI(context, "GetCurrentSTVFile")));
        String trace = string(api("GetProperty", new Object[]{"cc_debug", "__VIBE_UNSET__"}));
        out.put("ccTracePropertyPresent", Boolean.valueOf(!"__VIBE_UNSET__".equals(trace)));
        out.put("ccTraceEnabled", Boolean.valueOf("true".equalsIgnoreCase(trace)));
        return out;
    }

    private Map<String, Object> captionSet(String context, String rawState) {
        requireContext(context);
        String normalized = rawState.trim();
        if ("off".equalsIgnoreCase(normalized)) normalized = "Captions Off";
        else if ("cc1".equalsIgnoreCase(normalized)) normalized = "CC1";
        else if ("cc2".equalsIgnoreCase(normalized)) normalized = "CC2";
        else if ("text1".equalsIgnoreCase(normalized)) normalized = "Text1";
        else if ("text2".equalsIgnoreCase(normalized)) normalized = "Text2";
        else throw new IllegalArgumentException("Caption state must be Off, CC1, CC2, Text1, or Text2");
        apiUI(context, "SetMediaPlayerClosedCaptionState", new Object[]{normalized});
        return captionGet(context);
    }

    private Map<String, Object> captionTrace(String rawState) {
        String state = rawState.trim();
        if ("on".equalsIgnoreCase(state))
            api("SetProperty", new Object[]{"cc_debug", "true"});
        else if ("off".equalsIgnoreCase(state))
            api("SetProperty", new Object[]{"cc_debug", "false"});
        else if ("clear".equalsIgnoreCase(state))
            api("RemoveProperty", new Object[]{"cc_debug"});
        else
            throw new IllegalArgumentException("Caption trace state must be on, off, or clear");
        Map<String, Object> out = map();
        String configured = string(api("GetProperty", new Object[]{"cc_debug", "__VIBE_UNSET__"}));
        out.put("ccTracePropertyPresent", Boolean.valueOf(!"__VIBE_UNSET__".equals(configured)));
        out.put("ccTraceEnabled", Boolean.valueOf("true".equalsIgnoreCase(configured)));
        return out;
    }

    private Map<String, Object> libraryScan(boolean wait) {
        api("RunLibraryImportScan", new Object[]{Boolean.valueOf(wait)});
        mediaPathIndex = Collections.emptyMap();
        mediaPathIndexTime = 0;
        Map<String, Object> out = map();
        out.put("requested", Boolean.TRUE);
        out.put("waitUntilDone", Boolean.valueOf(wait));
        return out;
    }

    private Map<String, Object> libraryAddImportPath(Map<String, String> request) {
        File directory;
        try { directory = new File(required(request, "path")).getCanonicalFile(); }
        catch (IOException error) { throw new IllegalArgumentException("Invalid library import path"); }
        if (!directory.isAbsolute() || !directory.isDirectory())
            throw new IllegalArgumentException("Library import path must be an existing absolute directory");
        api("AddLibraryImportPath", new Object[]{directory.getPath()});
        mediaPathIndex = Collections.emptyMap();
        mediaPathIndexTime = 0;
        Map<String, Object> out = map();
        out.put("path", directory.getPath());
        out.put("added", Boolean.TRUE);
        return out;
    }

    private Map<String, Object> libraryRemoveImportPath(Map<String, String> request) {
        if (!bool(request, "confirm", false))
            throw new IllegalArgumentException("confirm=true is required");
        File directory;
        try { directory = new File(required(request, "path")).getCanonicalFile(); }
        catch (IOException error) { throw new IllegalArgumentException("Invalid library import path"); }
        if (!directory.isAbsolute())
            throw new IllegalArgumentException("Library import path must be absolute");
        boolean found = false;
        for (Object existing : objects(api("GetLibraryImportPaths"))) {
            if (!(existing instanceof File)) continue;
            try {
                if (directory.equals(((File) existing).getCanonicalFile())) {
                    found = true;
                    break;
                }
            } catch (IOException error) { /* An unreadable, unrelated import cannot match. */ }
        }
        if (!found) throw new IllegalArgumentException("Path is not a library import path");
        api("RemoveLibraryImportPath", new Object[]{directory});
        mediaPathIndex = Collections.emptyMap();
        mediaPathIndexTime = 0;
        Map<String, Object> out = map();
        out.put("path", directory.getPath());
        out.put("removed", Boolean.TRUE);
        return out;
    }

    private Map<String, Object> clearWatched(Map<String, String> request) {
        if (!bool(request, "confirm", false)) throw new IllegalArgumentException("confirm=true is required");
        Object media = mediaById(intValue(request, "media_id", 0, 1, Integer.MAX_VALUE));
        Object airing = api("GetMediaFileAiring", new Object[]{media});
        if (airing == null) throw new IllegalArgumentException("MediaFile has no content Airing");
        api("ClearWatched", new Object[]{airing});
        Map<String, Object> out = map();
        out.put("media", mediaInfo(media));
        out.put("cleared", Boolean.TRUE);
        return out;
    }

    private Map<String, Object> diagnostics(String requestedContext) {
        Map<String, Object> out = capabilities();
        out.put("os", string(api("GetOS")));
        out.put("javaVersion", System.getProperty("java.version", "unknown"));
        out.put("contexts", strings(api("GetUIContextNames")));
        if (requestedContext != null && requestedContext.trim().length() > 0) {
            out.put("state", uiState(requestedContext.trim()));
        }
        return out;
    }

    private Object resolveExactPath(String requested) {
        return resolveIndexedPathFirst(requested, new MediaPathLookup() {
            public Object byIndexedFile(File file) {
                return api("GetMediaFileForFilePath", new Object[]{file});
            }
            public boolean isDvd(Object media) {
                return boolObject(api("IsDVD", new Object[]{media})).booleanValue();
            }
            public Object byCanonicalPath(String path) { return resolveCachedCanonicalPath(path, requested); }
        });
    }

    interface MediaPathLookup {
        Object byIndexedFile(File file);
        boolean isDvd(Object media);
        Object byCanonicalPath(String path);
    }

    /**
     * Stock GetMediaFileForFilePath searches SageTV's existing MediaFile index.
     * A cold bridge cache must not enumerate/canonicalize every unrelated SMB
     * or DVD segment before returning an already indexed exact file. Try the
     * literal path first (no filesystem stat); canonical spelling is second.
     * The one DVD alias preserves the established parent-disc lookup, but only
     * when the indexed VIDEO_TS object really is a DVD. Other authored layouts
     * retain the existing canonical-segment fallback below. No file is imported
     * or accepted merely because it exists on disk.
     */
    static Object resolveIndexedPathFirst(String requested, MediaPathLookup lookup) {
        validateMediaPath(requested);
        File literal = new File(requested);
        Object match = lookup.byIndexedFile(literal);
        if (match != null) return match;
        String wanted = canonical(requested);
        File normalized = new File(wanted);
        if (!normalized.equals(literal)) {
            match = lookup.byIndexedFile(normalized);
            if (match != null) return match;
        }
        if (!"VIDEO_TS".equalsIgnoreCase(normalized.getName())) {
            match = lookup.byIndexedFile(new File(normalized, "VIDEO_TS"));
            if (match != null && lookup.isDvd(match)) return match;
        }
        return lookup.byCanonicalPath(wanted);
    }

    private Object resolveCachedCanonicalPath(String wanted, String requested) {
        Map<String, Object> snapshot = mediaPathIndex;
        if (System.currentTimeMillis() - mediaPathIndexTime > 60000 || snapshot.isEmpty()) {
            snapshot = rebuildMediaPathIndex();
        }
        Object match = snapshot.get(wanted);
        if (match != null) return match;
        snapshot = rebuildMediaPathIndex();
        match = snapshot.get(wanted);
        if (match != null) return match;
        throw new IllegalArgumentException("No SageTV-indexed MediaFile has exact path: " + requested);
    }

    private synchronized Map<String, Object> rebuildMediaPathIndex() {
        if (System.currentTimeMillis() - mediaPathIndexTime <= 60000 && !mediaPathIndex.isEmpty())
            return mediaPathIndex;
        Map<String, Object> rebuilt = new LinkedHashMap<String, Object>();
        Object mediaFiles = api("GetMediaFiles");
        for (Object media : objects(mediaFiles)) {
            boolean dvd = boolObject(api("IsDVD", new Object[]{media})).booleanValue();
            int segments = number(api("GetNumberOfSegments", new Object[]{media})).intValue();
            for (int segment = 0; segment < segments; segment++) {
                Object raw = api("GetFileForSegment", new Object[]{media, Integer.valueOf(segment)});
                if (raw instanceof File) {
                    File segmentFile = (File) raw;
                    rebuilt.put(canonical(segmentFile.getPath()), media);
                    if (dvd) indexDvdRoots(rebuilt, segmentFile, media);
                }
            }
        }
        mediaPathIndex = Collections.unmodifiableMap(rebuilt);
        mediaPathIndexTime = System.currentTimeMillis();
        return mediaPathIndex;
    }

    private static void indexDvdRoots(Map<String, Object> index, File segmentFile, Object media) {
        File current = segmentFile.isDirectory() ? segmentFile : segmentFile.getParentFile();
        for (int depth = 0; current != null && depth < 4; depth++, current = current.getParentFile()) {
            if ("VIDEO_TS".equalsIgnoreCase(current.getName())) {
                putIfAbsent(index, canonical(current.getPath()), media);
                File discRoot = current.getParentFile();
                if (discRoot != null) putIfAbsent(index, canonical(discRoot.getPath()), media);
                return;
            }
        }
    }

    private static void putIfAbsent(Map<String, Object> index, String path, Object media) {
        if (!index.containsKey(path)) index.put(path, media);
    }

    private Object mediaById(int id) {
        Object media = api("GetMediaFileForID", new Object[]{Integer.valueOf(id)});
        if (media == null) throw new IllegalArgumentException("Unknown SageTV MediaFile ID: " + id);
        return media;
    }

    private Map<String, Object> mediaInfo(Object media) {
        Map<String, Object> out = map();
        out.put("mediaFileId", Integer.valueOf(mediaId(media)));
        out.put("title", string(api("GetMediaTitle", new Object[]{media})));
        int segments = number(api("GetNumberOfSegments", new Object[]{media})).intValue();
        List<String> paths = new ArrayList<String>();
        for (int segment = 0; segment < segments; segment++) {
            Object path = api("GetFileForSegment", new Object[]{media, Integer.valueOf(segment)});
            if (path instanceof File) paths.add(((File) path).getPath());
        }
        out.put("paths", paths);
        return out;
    }

    private int mediaId(Object media) {
        return number(api("GetMediaFileID", new Object[]{media})).intValue();
    }

    private boolean waitForMedia(String context, int id, int waitMs) {
        long end = System.currentTimeMillis() + waitMs;
        while (System.currentTimeMillis() < end) {
            Object current = apiUI(context, "GetCurrentMediaFile");
            if (current != null && mediaId(current) == id &&
                    boolObject(apiUI(context, "IsMediaPlayerFullyLoaded")).booleanValue()) return true;
            try { Thread.sleep(100); }
            catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); return false; }
        }
        return false;
    }

    static int defaultWatchWaitMs(boolean fromBeginning) {
        // A requested restart needs a loaded seek window; an ordinary Watch
        // must acknowledge immediately and let the caller verify playback.
        return fromBeginning ? 15000 : 0;
    }

    private long seekStart(String context) {
        return Math.max(0, number(apiUI(context, "GetAvailableSeekingStart")).longValue());
    }

    private static long safeAdd(long left, long right) {
        if (right > 0 && left > Long.MAX_VALUE - right) return Long.MAX_VALUE;
        return left + right;
    }

    private String context(Map<String, String> request) { return required(request, "context"); }

    private void requireContext(String context) {
        if (!strings(api("GetUIContextNames")).contains(context)) {
            throw new IllegalArgumentException("Unknown SageTV UI context: " + context);
        }
    }

    private static String canonical(String path) {
        validateMediaPath(path);
        try { return new File(path).getCanonicalPath(); }
        catch (IOException error) { throw new IllegalArgumentException("Invalid media path: " + path, error); }
    }

    private static void validateMediaPath(String path) {
        if (path == null || path.indexOf('\0') >= 0 || path.indexOf('\n') >= 0 || path.indexOf('\r') >= 0)
            throw new IllegalArgumentException("Invalid media path");
    }

    private static Object api(String method) { return api(method, new Object[0]); }
    private static Object api(String method, Object[] arguments) {
        try { return SageTV.api(method, arguments); }
        catch (InvocationTargetException error) { throw failure(method, error); }
    }
    private static Object apiUI(String context, String method) { return apiUI(context, method, new Object[0]); }
    private static Object apiUI(String context, String method, Object[] arguments) {
        try { return SageTV.apiUI(context, method, arguments); }
        catch (InvocationTargetException error) { throw failure(method, error); }
    }
    private static IllegalStateException failure(String method, InvocationTargetException error) {
        Throwable cause = error.getCause() == null ? error : error.getCause();
        return new IllegalStateException("SageTV API " + method + " failed: " + cause.getClass().getSimpleName() + ": " + cause.getMessage());
    }

    private static List<Object> objects(Object value) {
        if (value == null) return Collections.emptyList();
        if (value instanceof Iterable) {
            List<Object> out = new ArrayList<Object>();
            for (Object item : (Iterable) value) out.add(item);
            return out;
        }
        if (value.getClass().isArray()) {
            List<Object> out = new ArrayList<Object>();
            for (int i = 0; i < Array.getLength(value); i++) out.add(Array.get(value, i));
            return out;
        }
        return Collections.singletonList(value);
    }
    private static List<String> strings(Object value) {
        List<String> out = new ArrayList<String>();
        for (Object item : objects(value)) if (item != null) out.add(String.valueOf(item));
        return out;
    }
    private static Number number(Object value) {
        if (value instanceof Number) return (Number) value;
        if (value == null || String.valueOf(value).trim().length() == 0) return Long.valueOf(0);
        try { return Double.valueOf(String.valueOf(value)); }
        catch (NumberFormatException error) { return Long.valueOf(0); }
    }
    private static Number safeNumber(String context, String method) {
        try { return number(apiUI(context, method)); }
        catch (RuntimeException unavailable) { return Long.valueOf(-1); }
    }
    private static Boolean safeBoolean(String context, String method) {
        try { return boolObject(apiUI(context, method)); }
        catch (RuntimeException unavailable) { return Boolean.FALSE; }
    }
    static boolean isUiCommandAllowed(String command) { return COMMANDS.contains(command); }
    static boolean isActionAllowed(String action) { return ACTIONS.contains(action); }
    private static Boolean boolObject(Object value) {
        return Boolean.valueOf(value instanceof Boolean ? ((Boolean) value).booleanValue() : Boolean.parseBoolean(String.valueOf(value)));
    }
    private static String string(Object value) { return value == null ? "" : String.valueOf(value); }
    private static Map<String, Object> map() { return new LinkedHashMap<String, Object>(); }
    private static boolean present(Map<String, String> request, String key) {
        return request.containsKey(key) && request.get(key) != null && request.get(key).trim().length() > 0;
    }
    private static String required(Map<String, String> request, String key) {
        String value = request.get(key);
        if (value == null || value.trim().length() == 0) throw new IllegalArgumentException(key + " is required");
        return value.trim();
    }
    private static boolean bool(Map<String, String> request, String key, boolean fallback) {
        return present(request, key) ? Boolean.parseBoolean(request.get(key)) : fallback;
    }
    private static int intValue(Map<String, String> request, String key, int fallback, int min, int max) {
        if (!present(request, key)) return fallback;
        try {
            int value = Integer.parseInt(request.get(key));
            if (value < min || value > max) throw new IllegalArgumentException(key + " is outside allowed range");
            return value;
        } catch (NumberFormatException error) { throw new IllegalArgumentException(key + " must be an integer"); }
    }
    private static long longValue(Map<String, String> request, String key, long min, long max) {
        try {
            long value = Long.parseLong(required(request, key));
            if (value < min || value > max) throw new IllegalArgumentException(key + " is outside allowed range");
            return value;
        } catch (NumberFormatException error) { throw new IllegalArgumentException(key + " must be an integer"); }
    }
    private static double doubleValue(Map<String, String> request, String key, double min, double max) {
        try {
            double value = Double.parseDouble(required(request, key));
            if (Double.isNaN(value) || Double.isInfinite(value) || value < min || value > max)
                throw new IllegalArgumentException(key + " is outside allowed range");
            return value;
        } catch (NumberFormatException error) { throw new IllegalArgumentException(key + " must be numeric"); }
    }
}
