# Workflow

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

## Task evidence lifecycle (current workspace layout)

Use this project's `python workspace.py` before writing task data. Active raw
captures, logs and staging belong in `../../workspace/opensagetv-vibe-core-MCP-Plugin/tmp/active/<task-ID>/`;
compact results belong in `../../workspace/opensagetv-vibe-core-MCP-Plugin/output/results/<task-ID>/`.
The root `../../artifacts/` path and project-local `artifacts/` capture roots
are legacy paths, not destinations for new output. Update old tool arguments
before running them; do not recreate those folders.

At task closure, preserve the compact result and any unresolved failure or
canonical input. Preview `python -B ../shared/scripts/workspace-artifacts.py
retire --project opensagetv-vibe-core-MCP-Plugin --task TASK-001 --reason "completed and reviewed"`,
then rerun with `--execute` in the same session after checking the exact
source/destination. This moves redundant raw data to
`../../workspace/_deleteme/opensagetv-vibe-core-MCP-Plugin/tmp/active/<task-ID>/` with a verified
receipt; it never permanently deletes it. If evidence is mixed, first isolate
only the reviewed redundant files and use the exact-path retirement tool.
Run `python -B ../shared/scripts/workspace-artifacts.py audit` after the test
session to catch old roots and result-backed raw folders that still need review.
A result is a review candidate, not automatic proof that all raw data is safe
to retire. The canonical cleanup report is
`../../workspace/shared/output/CLEANUP_REPORT.md`.


## Screenshot-free stock setup (development0.1.28)

Use the bounded setup MCP tools instead of automating STV Configure/wizard
screens. `sage_setup_xmltv()` inspects the installed enabled wrapper; `apply`
requires its checkpoint and explicit name/ID/local source/profile/logo/TMDB
values. Save does not imply guide import. `sage_setup_recording_directory()`
inspects existing locations; `replace` preserves the selected directory's
disk-space rule through stock ChangeVideoDirectory, with an existing writable
canonical target. No files move or are deleted. `sage_setup_capture_input()`
inspects exact discovered inputs and local lineups; configure/release require
the current checkpoint and confirmation. Never select a shared tuner until
its other server is independently idle and borrowing is authorized.

All three refuse busy or unknown recording/UI/client state. Inspect after any
uncertain result before retry; there is no automatic mutation replay. An MCP
self-upgrade can stop the old listener before status polling: preserve its
original install job/receipt and inspect installed bytes, do not resubmit it.
Obtain the existing restart/activity authority for loading pending classes;
unknown activity is never zero merely because the bridge is unavailable.

Use `sage_guide_current` for bounded current-airing IDs/checkpoints, then
`sage_test_recording(start)` only after authorizing the exact tuner loan and
independently checking its other server. Persist the returned opaque job before
consumer tests. Poll actual `recording=true`/media ID; async Record acceptance
alone is not capture proof. Stop only that job after clients exit, and verify
the actual stopped state. Do not restart the bridge while an owned test job
needs its in-memory custody. No guessed cancellation or file deletion.
Consumer isolation during this exact recording is not restart-idle proof;
retain the real `recordingCount=1` and `safeToRestart=false` in evidence.

`sage_ffmpeg_hardware_setting` exposes only MIM enable, backend, hardware decode,
growing decode and deinterlace values with fixed types/choices. Read first,
confirm the expected value, require independent idle state for writes, verify
readback and restore borrowed settings. No arbitrary INI/property/API control.

The fixed hardware settings also include `hardware.direct_hardware_decode`
(Owned Stream GPU Decode), preserving its existing true default. An explicit
false selects Software decode/filter for owned streams while retaining a
requested working hardware encoder. It does not manufacture missing driver
profiles or qualify full-GPU output. On every failed test, inspect provider,
encoder and consumer diagnostics before retry; distinguish an unsupported
profile, invalid preflight, actual production defect and faulty test oracle.
Never infer unsupported hardware from a single failed synthetic command.

Run `sage_hardware_test(start)` with exact installed FFmpeg-plugin version and
a fresh caller32-hex request ID. Persist the returned opaque job before polling;
duplicate starts may observe it but never submit another diagnostic. A stopped
bridge loses in-memory receipts: unknown status requires inspection, not a new
Start retry. The plugin's fixed synthetic action is bounded120s; do not restart
or reconfigure it mid-test. Missing confirmation, busy/unknown state, concurrent
hardware test/settings changes and stale version refuse. `phase=complete`
means diagnostics executed, not every codec/backend passed. Read stage results,
then independently prove representative output/strict decode/client behavior.

For AUDIO-008/009, read the exact owned UI's `ui.state.audioTracks` before/after
the public Audio Change command. `observed=false` is unknown, not empty/PASS;
an observed empty inventory is stock's advertised menu, not proof of no audio.
Only a unique selected label yields an ordinal. Associate it with current media
and advancing decoder/output evidence; one transcoded output track must not be
misreported as the source inventory. The optional companion Boolean/hook uses
existing exact-context/CAS/confirmation guards and must be restored after tests.
TS hook enablement accepts an installed enabled audio-selection OR restart
feature; do not enable the unrelated restart feature merely to commission audio.
Both features remain default-off and normal playback never requires MCP.

File-only Standard packages may install successfully without enabled state.
Consult public CanPluginBeDisabled before EnablePlugin/readback; never fabricate
enabled=true or replay an applied install after this reporting error. Java and
selected STVI activation remains strict. Self-upgrade can stop the bridge before
terminal polling: inspect installed/pending state, apply existing restart/activity
authority, then verify loaded version/bytes before any resubmission.

## General plugin installation (development0.1.26)

Prefer MCP over screenshot/STV navigation: search with sage_plugin_catalog,
inspect the exact ID/context, then start sage_plugin_install with the returned
version/catalogCheckpoint and explicit confirmation. Poll its job ID; never
retry InstallPlugin merely because a download is slow. Server plugins require
zero recordings/clients; STVI uses only the isolated selected commissioning UI.
An OK result still needs installed-version/enabled/runtime verification.
RESTART is pending work, not automatic restart authority or loaded-code proof.
Recheck activity immediately before an independently authorized restart.

For local builds, first stage the reviewed XML/ZIPs in the administrator-owned
normal SageTV local catalog using the existing guarded deployment workflow.
Use ordinary public RefreshAvailablePlugins, inspect and install exactly as
for repository plugins. Do not copy JARs into installed directories or edit
installed-plugin properties. Never accept arbitrary API/class/shell expressions.
The generic ID capability is intentional user-requested privileged installation;
it does not broaden unrelated configuration, filesystem or lifecycle tools.

Qualification includes stock-JAR Java8, all six plugin types, catalog/local
visibility, compatibility/confirmation/version/checkpoint/busy/unknown refusals,
asynchronous job/idempotent polling and pending-restart behavior. Deployment
must additionally verify stock hashes and real manager/runtime readback.

For ADAPT-001 testing, read `sage_adaptive_bitrate_test(operation="status")`
and match the exact opaque test handle to the owned client's buffer report.
Override with its current revision, target within startup min/max, confirmation
and a short 15..300s lease. Do not infer encoder application from acceptance:
wait for observedKbps and verify video/actual output separately. Each revision
emits advice once, not a mutation retry loop. Clear in finally with a fresh
revision; expiry is backup protection. Never select an unrelated session or
modify shared INI to force this test. Plain Fixed/old providers remain usable.

For a native UI stall use diagnostics.threads once, not a concurrent polling
loop or apiUI/GetMediaTime (which can wait on the lock being investigated).
The authenticated public-JDK snapshot is bounded/redacted; no Core reflection,
thread suspension, process command, PID or caller-selected API is exposed.
Treat installation and actual stock-JVM readback separately from unit tests.

Current server boundary:232/175/185 remain stock. Older non-stock232 Core
exceptions below are superseded by the workspace stock rule. No replacement
Sage.jar/native Core/stock FFmpeg; client first, supported plugin/container
integration next. Preserve restart/activity guards and optional fallback.

## Task fix and server-boundary policy

Apply this policy to every task workflow, including dependency fixes across
Vibe repositories. Fix and test necessary plugins and update the test-server
plugin without asking again solely for repository-boundary approval.

Prefer client fixes, then the owning stock-compatible plugin. All commissioned
servers, including `.232`, preserve stock Sage.jar, bundled Core natives and
stock FFmpeg. Missing interfaces use supported plugin/container options or stay
documented unavailable; never patch Core as a production or testing fallback.

Stock `.175` installation changes are limited to plugin installation/update.
Do not modify its stock Sage.jar, stock FFmpeg, Core binaries, or server
installation/configuration files. Preserve user settings, recordings and
unrelated clients; reversible supported SageTV playback APIs remain allowed.

Stock `.232` restarts are authorized for task updates without asking
again; coordinate them with active test guards and preserve data/settings.
  Always ask the user before restarting stock `.175`, even when it appears idle,
  unless an explicit user-granted bounded restart window is active. Record
  its UTC expiry in the task/handoff, and check expiry and revocation before
  every restart. After expiry or revocation, ask again; stock files stay protected.

Update owning TASKS.md, linked dependencies and the workspace suggested order
as work changes; move completed checkoffs into the checklist change ledger.
Test only affected gates, preserve unrelated completed matrices, and do not
stop independent authorized work for a status question or a dependency-only
permission request. Unrelated work, publication, destructive actions and
interruption of recordings/other users still require their own authority.

Use the location-independent project entry points:

```text
dev.cmd test
dev.cmd validate
dev.cmd build
dev.cmd install
dev.cmd package
dev.cmd all
dev.cmd mcp
```

The standard `test`, `validate`, `build`, `install`, and `all` commands delegate
to the sibling unified build environment. `install` is intentionally an
artifact-only no-op; physical server commissioning remains explicit. Update and
handoff packages use `update.cmd` and `create_ai_handoff_zip.cmd` like the other
OpenSageTV Vibe repositories.

Release compilation requires an unmodified stock `Sage.jar` through `SAGETV_JAR` or `.deps/stock/Sage.jar`.

Physical installation is a separate commissioning operation. A build or package command must never modify a SageTV server.

Before replacement/restart, verify zero recordings and zero connected clients,
not just a restart permission window. Prefer server.activity on the installed
bridge. If that action is absent, document the gap and use only the existing
exact read-only recording API alongside bridge UI discovery; bridge health or
unknown activity failures must abort. Recheck before the final replacement.

Local server addresses, tokens, and credentials belong only in ignored TOML configuration. The tracked example must contain documentation-safe placeholders.

## Fresh Client Extension commissioning

1. Use `sage_companion_available(refresh=True)` only when a repository refresh
   is explicitly wanted; subsequent metadata reads should use its default
   false. Stage any approved development catalog through the existing guarded
   deployment workflow, not an MCP-supplied arbitrary file or URL.
2. Inspect `sage_companion_status` and checkpoint current plugin/UI settings.
   Check `sage_server_activity` and preserve recordings and other clients.
3. Call `sage_companion_install` only with the exact available numeric version
   and `confirm=True`. Server-side metadata/compatibility and independent
   recording/UI/client guards fail closed. Never edit the plugin registry as
   an alternative to the supported installer.
4. Treat `RESTART` as a successfully staged package requiring a separately
   authorized, freshly idle restart. The installer never restarts SageTV or
   enables pending classes. Verify post-restart installed version, enabled
   state, health and the expected runtime JAR before physical DVD tests.
5. Qualify only affected stock Windows/Linux, configuration, fallback and
   restoration gates. Normal client playback must work without this MCP
   commissioning dependency. Record compact results and retire completed raw
   staging/captures using the workspace artifact workflow.

For0.1.5 release validation, include ExactPathLookupTest,
CompanionInstallerTest, existing security/config/restoration contracts and
Python selected-server/confirmation/version/error tests. Source tests model
failure paths; actual server installs/playback and public-release verification
must be recorded separately. Do not repeat unrelated device/player matrices.
