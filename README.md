# OpenSageTV Vibe Core MCP Plugin

## Current local storage

Run this project's `python workspace.py` from any directory to recreate
`../../workspace/opensagetv-vibe-core-MCP-Plugin/tmp`, `output` and `persistent`.
Build/test/run entrypoints use these external folders; source stays here.
`tmp` holds caches/staging/active captures; `output` holds packages, fixtures
and compact results; `persistent` holds local settings, credentials and keys.
Do not delete the whole workspace without backing up persistent data and
private email. Missing folders are recreated; missing unique contents are not.
Retire obsolete owned data to `workspace/_deleteme/opensagetv-vibe-core-MCP-Plugin/` with its
original relative path. Never empty it automatically. Emails belong only in
`workspace/_EMAIL/` and never in Git/packages. Older artifact paths below are
historical; see `workspace/shared/output/STOCK-CLEANUP-001/LAYOUT_MOVES.jsonl`
for the hash-verified relocation map. Shared scripts now live in
`projects/shared/scripts/`, but this project's initializer is self-contained.

Development0.1.28 adds bounded stock setup tools: `sage_setup_xmltv`,
`sage_setup_recording_directory` and `sage_setup_capture_input`. Inspect first;
writes require explicit confirmation, the returned configuration checkpoint
and independently idle recording/UI/client inventories. XMLTV uses only its
installed wrapper's six provider fields and explicit Save. Sources are existing
local XML files; no generic plugin-setting/property/API proxy is exposed.
Storage uses public ChangeVideoDirectory, preserving its rule/size and never
moving/deleting files. Capture setup accepts only an exact discovered input and
advertised local lineup, refuses implicit overwrite and offers explicit release.
Shared tuner ownership on other servers still needs independent verification.
Additional tools paginate current guide (`sage_guide_current`), start/poll/stop
only opaque bridge-owned current test recordings (`sage_test_recording`), and
CAS fixed typed hardware settings (`sage_ffmpeg_hardware_setting`). Record
acceptance is asynchronous, not evidence of capture. No arbitrary cancellation,
file deletion or ownership inference after restart is allowed. Hardware writes
require independent idle state; normal playback never depends on these tools.
Stock-JAR12Java/23Python/package checks pass. MCP-SETUP-001 and MCP-HW-001
qualify actual stock226 controls; manager1700 additionally verifies fixed
`hardware.direct_hardware_decode` CAS/readback for the WSL encode-only gate.
No release or normal-playback dependency is implied.

The follow-up `sage_hardware_test` runs only the installed FFmpeg plugin's
fixed synthetic Hardware Test as an asynchronous owned job. Supply an exact
installed version, confirmation and a unique32-hex request ID; persist the
returned job and poll it. A duplicate request ID observes that job, never reruns
the diagnostic. Busy/unknown state, concurrent test/settings changes, stale
versions and missing providers refuse. Completion means the diagnostic ran,
not that every reported GPU/backend passed. MCP-HW-001 owns installed proof.

Development MCP-AUDIO-001 adds Boolean CAS/readback for the optional companion
`video.audio_selection` and bounded public STV audio labels in existing
`ui.state.audioTracks`. It uses `GetDVDAvailableLanguages` and
`GetDVDCurrentLanguage` for TS as well as DVD; it does not control the decoder,
expose arbitrary APIs or become a normal-playback dependency. Duplicate/unknown
labels have selectedIndex-1, not an invented first-track match. Audible/output
selection still needs separate physical evidence.

Development0.1.27 corrects file-only Standard installation reporting through
public CanPluginBeDisabled. Packages without a Java implementation (such as
Web WARs) do not falsely require enabled state. Existing Java/STVI activation
guards remain. Stock232 runtime27,8Java/18Python and actual file-only install
pass with stock20 unchanged; see MCP-PLUGIN-INSTALL-002. Unreleased.

Development **0.1.26** is qualified on stock Linux232:358-entry catalog,
direct MCP self/local FFmpeg/repository commons-io installations, job polling,
duplicate/refusal guards and loaded-version readback pass. Eight Java/eighteen
Python/source/package checks pass;20 protected stock files unchanged. See
MCP-PLUGIN-INSTALL-001 in TASKS/HANDOFF for physical scope, local-catalog inputs,
restart authority and limitations. No publication or third-party-runtime blanket
certification.26 also supports stock identifiers containing spaces.

Development0.1.25 adds general screenshot-free plugin commissioning on explicit
user request. `sage_plugin_catalog` searches all configured repositories and
stock local development catalogs. `sage_plugin_inspect(plugin_id, context="")`
returns exact available version, dependencies, compatibility, installed state
and `catalogCheckpoint`. `sage_plugin_install(plugin_id, expected_version,
catalog_checkpoint, confirm=True)` returns a job ID; poll
`sage_plugin_install_status(job_id)`. All six stock types and third-party IDs
are supported, not a Vibe-only allowlist. No STV navigation is needed for server
plugins. STVI activation requires its exact isolated connected UI, but no
screenshots or UI navigation. Pending restart is reported, never executed.

Version 0.1.31 adds `sage_plugin_uninstall(plugin_id,
expected_installed_version, confirm=True)` and
`sage_plugin_uninstall_status(job_id)`. Removal uses the stock plugin manager
and requires an idle server. It refuses installed dependents and self-removal;
poll a returned job rather than resubmitting after a timeout. A `RESTART`
result is pending state, not permission to restart or proof that classes have
reloaded. The disposable install/uninstall fixture passed on stock Linux and
Windows; removing the main FFmpeg plugin with its STVI installed was correctly
refused.

Local bundles must have normal SageTV plugin XML and ZIP packages registered
by the administrator in `SageTVPluginsDev.xml`, or `SageTVPluginsDev.d` with
developer mode enabled. Stock SageTV merges those with repository entries;
the installer sees both. This is not a raw ZIP/JAR upload or an arbitrary
filesystem-writing API. Installing never fabricates plugin registry state.
SageTV resolves dependencies and checks packages. The checkpoint covers public
catalog metadata, not a cryptographic package attestation; trust the configured
catalogs. Use checksummed local package descriptors without bypassing stock
Core protection. Ordinary playback remains independent of MCP.

Repeated identical install requests return the same job, including terminal
failures, rather than replaying a download after an HTTP timeout. A pending
restart blocks another install. After restart, inspect installed state again;
job history is in-memory and unknown jobs must not imply failure or trigger
automatic reinstallation. Read-only discovery never installs a plugin.

Development0.1.24 adds only the fixed diagnostics.server_capture Boolean to
existing companion configuration get/set, with confirmation/CAS/readback.
It commissions optional Client Extension paired AUTO server evidence; normal
capture/upload never depends on MCP. No arbitrary API/setting/control added.

Development0.1.23 adds `sage_adaptive_bitrate_test`: inspect the shared MIM
controller's opaque session handles, override one adjusted session's bitrate,
or clear its override. Writes require confirmation and the current revision.
The provider enforces its startup min/max, eligibility and finite handoff
budget. A 15..300-second lease holds automatic adaptation, then clears itself.
The result distinguishes requested override from the subsequently observed
encoder target; it is not measured bitrate or a playback PASS. No INI change,
arbitrary process/API/setting or normal-playback MCP dependency is introduced.

Test sequence: start Fixed (Adjusted), inspect status, match the owned client's
`testSessionId`, then call `sage_adaptive_bitrate_test("override", session_id,
expected_revision, target_kbps, lease_seconds=120, confirm=True, server="test")`.
Read status again before changing/clearing it. `operation="clear"` with the
fresh revision resumes automatic policy; it does not force a return to Maximum.
Ordinary Fixed and non-transcoded sources do not expose an adjusted controller.

Development0.1.21 adds manual authenticated `diagnostics.threads` /
`sage_diagnostics_threads(server="")`: one public-JDK snapshot, bounded to128
threads/24frames and192-character strings, with opaque hex identities redacted.
No shell, thread suspension, arbitrary selector, Core reflection or player/UI
clock query. This test diagnostic never becomes a playback dependency.

Unreleased0.1.20 adds read-only `companion.dvd_bookmark` / MCP
`sage_companion_dvd_bookmark(context,server)`: exact connected12-hex UI,
presence/SHA-256 fingerprint and bounded numeric title/time, never a disc path.
It accepts no property/value and cannot write or restore bookmarks. This lets
commissioning refuse pre-existing user data before save/resume/clear testing.
Normal playback remains independent of MCP. MCP-DVD-BOOKMARK-001 now qualifies
7Java/12Python/stock-JAR/package and actual manager20/Linux absence/save/clear
readback with exact original-state restoration; not a published update.

Unreleased0.1.19 corrects existing allowlisted command labels to the stock
SageCommand internal names; the Time Scroll cursor/commit/cancel gate now
passes on stock232/Non-Pro. Every mapping is checked against stock UserEvent.
Development0.1.18 adds only the fixed dvd.client_controls Boolean with existing
confirmation/CAS/readback. These are test controls, not playback dependencies.
Shared device restoration is complete (TASKS/HANDOFF); Windows deferred.

Unreleased0.1.17 adds direct bounded bridge actions `companion.dvd_intent`
(exact connected context; operation save_resume/resume/beginning/clear_resume;
confirm=true), `companion.metadata_get` (exact imported ID/descriptive field)
and `companion.metadata_review` (same ID/field plus expected/value; false
confirmation is read-only Preview, true is explicit reviewed Apply). These
use the installed companion's public plugin configuration, not Core internals.
The fixed `video.state_bridge` Boolean retains expected/confirmation/readback.
No arbitrary config/API/path is accepted. Stock232 physical qualification and
restoration are recorded in MCP-STOCK-MITIGATION-001; Windows deferred.
Normal playback, bookmarks and state publication do not require this MCP plugin.

Development0.1.7 additionally allows companion Boolean `video.restart_fix`
and `companion.ts_hook` for only the fixed selected-UI TS adapter. Confirmation,
expected-value/readback, exact connected context and installed option guards
apply as for the DVD hook; old companions reject unsupported options. This is
commissioning control, not a runtime playback dependency. Not yet physically
qualified/published;0.1.6 remains the public release.

Unreleased development commissioning also permits the fixed
`opensagetv-vibe-sagemc` **STV** through `plugin.commission_available/install`.
Installation requires independently idle recordings/UI/clients, explicit
confirmation and the exact discovered numeric version. It accepts no alternate
URL/path/API, does not rebind a UI or enable a passive STV, and reports required
restarts without executing them. Availability returns stock incompatibility
details. This control is commissioning-only, not a normal SageMC dependency.

Release line **0.1.6** adds the bounded diagnostic-receiver control and
reviewed AutoAspect commissioning, including selected-UI STVI enable/readback.
Stock-JAR Java8 and focused Java/Python contracts pass. Diagnostic controls
have stock Linux/Windows proof; new AutoAspect import/activation proof is on
the isolated Vibe test server, not a new stock-platform playback matrix.
The independent Time Scroll physical gate remains open. Release artifacts and
catalog submission are distinct; upstream approval/regeneration is required
before plugin-manager availability.

[0.1.6 beta release](https://github.com/opensagetv-vibe/opensagetv-vibe-core-MCP-Plugin/releases/tag/v0.1.6)
is published with four independently verified assets. Its matching SageTV
catalog update [PR129](https://github.com/OpenSageTV/sagetv-plugin-repo/pull/129)
has merged, as has the earlier0.1.5 PR128. Generated regular/Beta catalogs
still lack the MCP entry at the publication check; merge is not proof that
0.1.6 already appears in the plugin manager. Aggregation remains external.

Read-only `server.activity` reports recording, UI-context and connected-client
counts through stock APIs, exposed as the `sage_server_activity` MCP tool.
`safeToRestart` requires every count to be zero;
unknown status is an error, not idle. Always recheck immediately before a
restart; a user-approved window alone does not authorize interrupting
recordings. MCP-ACTIVITY-001 now records stock Linux/Windows physical idle
readback and an active Windows UI yielding `safeToRestart=false`.

Companion commissioning optionally uses `companion.config_get/set` for only
`enabled`, `reload.recovery`, `trace.dvd`, `dvd.tv_skip_keys`; the current
unreleased candidate also allowlists `diagnostics.enabled` for companion
receiver tests, not arbitrary diagnostic ports or file paths. Writes require
`confirm=true`, Boolean `value` and matching `expected`. `companion.dvd_hook`
inspects one exact connected12-hex MiniClient; an explicit Boolean `enabled`
requires confirmation and the exact prior blank/known-adapter `expected`.
It never accepts arbitrary class names or replaces another third-party player.
Checkpoint and restore every borrowed value, including the UI hook, even on
failure. This is test control, not a normal playback dependency.

Stock-compatible SageTV server control for deterministic commissioning and MCP automation.

The project contains two deliberately separated components:

- **Vibe Core Control Bridge** — a Java 8-compatible SageTV Standard plugin that invokes only supported stock SageTV APIs.
- **Vibe Core MCP adapter** — an external Python MCP stdio server that calls the authenticated bridge API.

The bridge does not patch `Sage.jar`, add MiniClient wire events, replace Sagex, execute arbitrary Sage expressions, or expose a shell.

## Version 0.1.5 commissioning controls

Exact-path lookup first asks stock `GetMediaFileForFilePath` for the literal
indexed file, then its canonical spelling and a verified DVD `VIDEO_TS`
alias. Only a miss enters the existing bounded canonical-segment cache. This
avoids scanning unrelated, unavailable network media for an already indexed
hit; it never imports a file or treats filesystem existence as authorization.

Three bounded MCP tools support a fresh Client Extension installation:

- `sage_companion_available(refresh=False, server="")` reads the fixed
  companion's available metadata; repository refresh is explicit.
- `sage_companion_status(server="")` reads its installed version/enabled state.
- `sage_companion_install(expected_version="0.1.0", confirm=True, server="")`
  installs only that exact numeric version through SageTV's public plugin
  manager. Its identifier and Standard-plugin type are validated, and current
  recordings, UI contexts and connected clients must independently be idle.

No tool accepts a package URL, path, alternate plugin ID or class name. An
installer `RESTART` result is pending work, not an automatic restart or proof
that the new Java classes loaded. Recheck activity and obtain applicable
restart authority separately. The Client Extension does not require this MCP
plugin for ordinary playback. The installer/lookup/activity controls now pass
actual stock Linux/Windows commissioning: public companion installation
returns `OK`, numeric0.1.0/enabledtrue is read back, and both bridges reject
three actual confirmation/version errors. Local busy/unknown/RESTART and
legacy-client contracts remain distinct from physical playback claims.
Indexed DVD parent/VIDEO_TS lookup measured0.015-0.031s on Linux and
0.031-0.078s on Windows, compared with the previous Windows cold timeout15s.
Stock Sage.jar remains unchanged on both; DVD playback qualification is a
separate Client Extension gate. Version 0.1.5 is now a published beta.

## Supported controls

- Discover UI contexts and connected clients.
- Resolve a SageTV-indexed MediaFile by exact server path or MediaFile ID.
- Watch media, including a verified watch-from-beginning sequence.
- Query active media, playback time, duration, seek window, rate, and caption state.
- Commission only the installed FFmpeg plugin's caption-listener Boolean
  through bounded public plugin APIs, with confirmation, expected-value
  protection and readback. Restore the checkpointed value after testing;
  this is not a general plugin-settings proxy or playback dependency.
- Commission only the reviewed `AutoAspect`/`nielm_autoaspect` compatibility
  fixtures through the direct bridge actions `plugin.commission_available`
  and `plugin.commission_install`. Installation requires an exact numeric
  available version, an existing UI context and `confirm=true`; callers cannot
  supply a URL, path, class, API name or alternate plugin ID. An STVI follows
  stock SageTV's enable/current-STV-reload activation order, using the exact
  selected UI for compatibility, enable and readback. An STVI must report
  enabled after reload. A Library dependency is passive and requires no
  enable/disable lifecycle; its false enable readback is reported separately.
- Play, pause, stop, seek, skip, and set supported playback rates.
- Tune an exact channel.
- Get/set stock SageTV CC state.
- Send a small allowlisted set of Sage commands such as `TV`, `Back`, `Home`,
  and the stock DVD menu/chapter/audio/subtitle commands.
  The current validation candidate also permits `Time Scroll`. This is a
  stateful STV seek-cursor command, not a timeline keepalive: send it once to
  enter, adjust with primary Skip Fwd/Bkwd, then send it once to commit.
- Run the ordinary SageTV library import scan.
- Clear watched state for one explicitly identified MediaFile.
- Return a bounded diagnostic snapshot.

## Security defaults

- Bind address: `127.0.0.1`
- Port: `8270`
- LAN access: disabled
- Bearer token: generated on first start
- Maximum request body: 64 KiB
- No arbitrary file paths: playback resolves only SageTV-indexed MediaFiles
- No arbitrary Sage API names: actions and command names are allowlisted

For a container using host networking, enable LAN access and set the bind address to `0.0.0.0` through the SageTV plugin configuration before connecting from another host.

## Build

Provide an unmodified stock `Sage.jar`:

```powershell
$env:SAGETV_JAR = "C:\path\to\stock\Sage.jar"
.\dev.cmd all
```

Or place it at `.deps/stock/Sage.jar`. Compile-only SageTV classes are never packaged in the plugin JAR.

## Publication status

The source repository is public at
<https://github.com/opensagetv-vibe/opensagetv-vibe-core-MCP-Plugin>.
Version [0.1.5](https://github.com/opensagetv-vibe/opensagetv-vibe-core-MCP-Plugin/releases/tag/v0.1.5)
is published as a beta, with four independently downloaded and digest-verified
assets. Its matching catalog update is submitted in
[PR128](https://github.com/OpenSageTV/sagetv-plugin-repo/pull/128), currently
open and mergeable. The earlier0.1.4 leaf was merged through PR127, but current
generated catalogs have not yet caught up; submission/leaf merge is not proof
of plugin-manager availability. Versioned artifacts
and the SageTV plugin-catalog entry are published only from the deterministic
packages produced by `dev.cmd all`.

GitHub publication does not imply SageTV plugin-manager availability: the
matching catalog entry must be submitted, approved and aggregated upstream.
Published0.1.4 and0.1.5 tags/assets remain immutable.

The read-only server.activity action now has stock Linux/Windows deployment
and physical count/readback proof in MCP-ACTIVITY-001. This is control
qualification, not permission to interrupt users or a broad DVD matrix pass.
No normal playback requires this MCP plugin. Companion controls refuse absent,
disabled, unknown or third-party providers rather than replacing them.

Ordinary `media.watch` now acknowledges the stock `Watch` request without a
decoder-state wait; the caller must then verify playback through `ui.state` or
client diagnostics. `from_beginning=true` retains a bounded load/seek wait and
reports `fromBeginningApplied=false` if the seek could not yet be applied.

## Local MCP configuration

Copy the example and keep real tokens only in the ignored file:

```powershell
Copy-Item config\core-mcp.example.toml config\core-mcp.toml
```

Run the stdio server:

```powershell
.\dev.cmd mcp
```

## Compatibility boundary

The bridge replaces server-side commissioning controls, not MiniClient playback implementation. Native/Hybrid/MIM DVD transport, new caption payload delivery, decoder scheduling, and other internal player changes remain Core/client capabilities and are reported as unavailable when stock SageTV cannot provide them.

## Commissioned stock-server result

Version 0.1.1 was installed as a Standard plugin on unmodified SageTV
9.2.17.1056 at the `.175` compatibility server. The stock `Sage.jar` remained
byte-identical before and after installation. The bridge passed authenticated
capability discovery, UI-context selection, exact indexed-path resolution,
watch/from-beginning, state, relative seek, play/pause, exact channel tune,
caption get/set, library scan, watched-state clearing, and diagnostics.

The Android commissioning MCP then passed Media3 hardware Pull playback on the
non-Pro Fire TV `.25`, including MPEG-2 video, AC-3 audio, fullscreen, seek,
pause/resume, live-TV channel control, and crash-log gates. See `HANDOFF.md` for
the exact boundary and `output/BUILD_REPORT.md` after running `dev.cmd all`.
