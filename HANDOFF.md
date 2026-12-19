# Handoff

## 2026-12-19 0.1.30 beta publication

Version metadata now matches the bounded guide-refresh, capture-inventory and
Intel WSL profile controls already tested as development builds on stock
SageTV. `dev.cmd all` passes stock-JAR Java 8 compile, Java/Python tests,
source validation and package generation. Exact-head CI passed at `29df750`.
The [0.1.30 beta](https://github.com/opensagetv-vibe/opensagetv-vibe-core-MCP-Plugin/releases/tag/v0.1.30)
has three independently downloaded SHA-256-verified assets. The matching
[SageTV catalog PR143](https://github.com/OpenSageTV/sagetv-plugin-repo/pull/143)
passed its validation; maintainer merge and aggregation remain external. No
new playback or Core capability is claimed by the version bump.

## 2026-12-16 source synchronization

The bounded Python MCP hardware-setting adapter now exposes the same Linux-only
Intel185 completed-EOF-loop Boolean already accepted by the Java bridge. Its
allowlist/platform/confirmation tests and stock-JAR suite pass. This is a test
control only; it does not change playback or qualify the parent Mesa path.

## MCP-INTEL185-PROFILES-001 — bounded controls complete2026-12-14

The existing idle/Boolean CAS control now accepts only the two Linux Intel185
profile opt-ins and A53 preservation in addition to its previous fixed keys.
Stock-JAR Java and25 Python adapter tests pass. Normal-manager private
0.1.29.20261214.2 loaded; actual readback/restoration passes. Known self-update
stopped its listener: exact staged .jar.32 and installed version were inspected
before the authorized bootstrap, with missing lab activity recorded UNKNOWN.
Native185's independent guard remained available. No arbitrary INI/API access
or normal-playback MCP requirement. Parent STOCK-020 remains open after the
candidate's ordinary VAAPI startup assertion; stock owner
output/results/STOCK-020/handoff-20261214/RESULT.md owns acceptance/evidence.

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

## Stock-only cleanup and central raw storage (2026-12-09)

Raw captures/logs formerly under this project now resolve through workspace
`artifacts/results/STOCK-CLEANUP-001/CAPTURE_RELOCATIONS.jsonl` plus `PROJECT_FIRST_RELOCATIONS.jsonl`, or exact
retirement receipts. Ongoing evidence is under workspace
`artifacts/opensagetv-vibe-core-MCP-Plugin/active/`; retired data is in root `deleteme/`.
Written task/results retain their original build, device, settings and scope;
relocation does not establish a new PASS. Source/settings/current interfaces
and canonical fixtures remain. Follow workspace `artifacts/README.md` and use
`scripts/workspace-artifacts.py`; older project-local capture paths below are
historical. Mesa/WSL investigations remain paused; no publication in cleanup.


## MCP-GPU-DEVICE-001 complete2026-12-08

Normal-manager29/JAR87a332b2 and FFmpeg41/23e5ec50 load on unmodified stock225.
Canonical render-node CAS/readback/round-trip/negative gates pass, final129;
12 Java/24 Python/package and original20/installed-release20 protection pass.
See artifacts/results/MCP-GPU-DEVICE-001/RESULT.md. Known self-update listener
stop uses original saved job plus exact staged rename/bytes and dedicated225
bootstrap authority; UI remains UNKNOWN until post-start observations. No
reinstall replay or normal playback dependency. Parent native AMD gates active.

## Current2026-12-06 - fixed owned-decode control

Normal manager1700/JAR07257ec2 adds only typed fixed
hardware.direct_hardware_decode to the existing idle/confirm/expected/readback
setting allowlist. Stock-JAR12Java/23Python/package pass. Bootstrap155644Z
inspects exact job540cbd89 (no install replay), preserves pre-MCP UI UNKNOWN,
independent public idle and stock20/post0/0/0; exact installed bytes verify.
Actual true-to-false readback passes for MIM-WSL-003; parent must restore true
after fallback qualification. Standard provider owns its public setting/INI;
no arbitrary property, shell, Core change or playback dependency is introduced.

## Current2026-12-06 - MCP-HW-001 scoped COMPLETE

User requests most commissioning in MCP. Bounded async fixed installed-plugin
Hardware Test now requires exact version/confirmation/request ID/independent
idle and returns an opaque polled job; duplicate starts never replay, unknown
after restart refuses, concurrent hardware writes refuse. No shell/argv/API
proxy. Stock-JAR12Java/23Python/package PASS. Normal manager1600/JAR51ec2f80
loads under standing226 bootstrap authority, immediate MCP UI count UNKNOWN,
independent public observations/protected20 and post0/0/0 verified. Actual
baseline and WSL overlay diagnostics/duplicate receipts pass; NVENC stages pass,
VAAPI MPEG-2 stages fail honestly. Physical unconfirmed/stale/unknown refusals
pass. Compact results/MCP-HW-001/RESULT.md owns exact scope. STOCK-011 still
owns actual VAAPI output/client qualification and overlay restoration; do not
call diagnostic completion full GPU PASS. No publication or normal dependency.

## Current2026-12-06 - MCP-SETUP-001 scoped COMPLETE

User explicitly requests SageTV MCP, not screenshot/STV navigation, for the
remaining STOCK-011 commissioning. Development0.1.28 adds bounded provider
Save, recording-directory replacement and exact discovered capture-lineup
configure/release via public APIs. Confirmation/state-checkpoint/independent
idle/readback and missing/unknown/refusal guards apply; no arbitrary API,
property or shell proxy. Follow-up adds current-guide pagination, opaque owned
current-recording start/status/stop and fixed hardware-setting CAS controls.
Stock-JAR11Java/22Python/package pass in unified dev.
Initial build lacked explicit stock-JAR environment and failed before compile;
corrected invocation uses verified sibling FFmpeg .deps/stock/Sage.jar.

Normal manager job42ffaa2283f94d9d81127561e4302f90 on stock226 accepted
0.1.28.20261206.1435; old listener stopped before terminal polling, never
resubmitted. Package9572164c/JAR91944ea4, reviewed local catalogb476b7fa;
stock20 verified at staging. First staging case-sensitive lookup failed before
catalog mutation; explicit verified reuse of the SAME staged download corrected
it, no second copy/raw installed JAR. Current Web public API independently
reports0 active recordings/0 active tuner streams. Bootstrap restart approval
requested because current MCP UI contexts are unavailable. Preserve original
receipt20261206T142446Z-manager-OpenSageTVVibeCoreMCPPlugin.json and inspect
installed/runtime state after restart before claiming physical control PASS.
Follow-up normal manager job2e424d6238ef4ade9a3293b96faa9865 installs
0.1.28.20261206.1500, JAR160ba793/package8b932792, through a distinct reviewed
local download (not overwritten first-build bytes). User grants standing226
Windows/Docker/MCP bootstrap authority. Guarded144204Z service restart loads
the new actions, verifies exact installed JAR/20stock and actual0/0/0 activity.
Missing pre-restart MCP UI state remains UNKNOWN. A configured capture device
is not an active recording: stock GetActiveCaptureDevices means configured;
the independent bootstrap guard uses active recordings/current media/live owner.

Actual MCP provider Save, writable /var/tv replacement preserving25GB Leave
Free, and the authorized tuner3 lineup binding pass. Guide returns107 viewable
channels/current programmes. Owned recording9596efe72430407093af179932923707
for Airing24048 starts asynchronously then proves MediaFile70214/recordingtrue.
Its confirmed owned Stop observes recordingfalse/manualfalse; duplicate Stop
does not replay cancellation. Actual fixed hardwareauto→nvenc→auto plus busy,
missing-confirmation, invalid-enum and stale-CAS refusals pass. Tuner3 released
through MCP, final0/0/0 and backendauto. Guide/storage intentionally remain.
Consumer tests retain their separate parent scopes. Never restart while a new
recording's in-memory custody is needed or cancel by guessed ID.
The Non-Pro UI helper exited with214 preferences/power restored; it staged
provider fields but never saved a managed provider or configured a tuner.
Compact artifacts/results/MCP-SETUP-001/RESULT.md retains exact control scope,
corrected harness observations and retired raw paths. Root STOCK-011 owns the
remaining full GPU/client matrix; this is not parent closure or publication.

## Current2026-12-02 - MCP-AUDIO-002 runtime qualification

Audio-only TS commissioning no longer incorrectly requires video.restart_fix.
Either supported enabled audio/restart feature can enable the same exact-UI
hook; confirmation/CAS/third-party/refusal/restoration guards remain. Stock-JAR
9Java/18Python tests pass. Normal-manager131032 is loaded on stock232 with
the installed JAR digest and all20 protected files verified in
artifacts/results/MCP-AUDIO-002/RESULT.md and Android AUDIO-009/FIELD_FOLLOWUP.json.
Self-update stopped the bridge: immediate restart activity UNKNOWN under the
standing232 missing-MCP exception, prior independent idle and no installer
replay recorded. Actual audio-only Non-Pro source switching/seek/source-reset/
disabled fallback and restoration pass. Final stock232 activity0/protected20
verify. MCP-AUDIO-002 scoped complete; no normal-playback dependency, Pro175
change or publication. Raw installer receipt is recoverable through Android
artifacts/results/AUDIO-009/FIELD_RETIREMENT.json, not silently discarded.

## Current2026-12-02 - MCP-AUDIO-001 scoped complete

081800/JAR595868dd on stock232 adds only fixed companion audio Boolean CAS
and bounded public ui.state source-language evidence.9Java/18Python tests and
actual Non-Pro1222 enable/select/seek/new-source/disable/readback/restoration
pass with AUDIO-008. Normal manager self-update/bootstrap retains UNKNOWN
immediate pre-restart activity and original job;20stock verified, no replay.
No normal-playback dependency or generic API proxy. Consumer compact proof:
../opensagetv-vibe-android-client/artifacts/results/AUDIO-008/QUALIFICATION.json.

## Current2026-12-01 - MCP-PLUGIN-INSTALL-002 complete

Runtime27/JAR3bf54893 loaded by normal manager on unchanged stock232. Public
CanPluginBeDisabled gates activation: Standard file-only Web plugins have no
Java class and cannot report enabled; false is not installation failure.
Toggleable Java/STVI checks stay strict. Eight Java/eighteen Python/package
pass and actual file-only Web job completes under27, final activity0/stock20
unchanged. Self-upgrade stopped bridge before terminal poll; no replay,
standing232 bootstrap uses UNKNOWN pre-restart activity, not invented idle.
Installed Web version independently inspected before separate known-state
qualification. No175/Core/publication change. Compact owning result retains
original false-negative, exact hashes/authority and corrected result.

## Current 2026-11-28 UTC - MCP-PLUGIN-INSTALL-001 COMPLETE

Manager/runtime26/JAR942fadf8 loaded on unchanged stock232. Eight Java/eighteen
Python/source/package pass. Actual358-entry catalog found space-containing IDs;
26 corrects25 and installs via its new direct MCP route, no second UI bootstrap.
Actual local FFmpeg36 and repository commons-io2.5 tracked installs/duplicate
protection/refusals/readbacks pass. RESTART jobs receive independently guarded
restarts;20 stock hashes/final0/0/0/original sitefalse verified. Self-upgrade
pre-restart UNKNOWN uses standing232 authority, not idle proof. One connection
timeout recovered the same job, no precise cause claim. Local means registered
normal XML/ZIP catalog, not raw upload/JAR copying. No publication/Pro/175/185
mutation. Compact results/MCP-PLUGIN-INSTALL-001 records limits/retirement.
TRANSPORT-003 Media3 real Push A/V/three seeks/pause/down3000/up3750 passes on
1195; remaining delegate/fallback/physical gates stay open in its own project.

## Current2026-11-27 - MCP-DIAG-PAIR-001

COMPLETE. Development24/e9d28efb adds one fixed diagnostics.server_capture
Boolean to existing CompanionSettings CAS/confirm/readback. Seven Java/fifteen
Python/source/stock-JAR/package PASS. Normal manager/runtime24 loaded on stock175
under new explicit active-restart approval: pre1recording/1UI, immediate UNKNOWN
after self-update,26 stock hashes identical. Approval consumed. Actual false->
true capture readback and unconfirmed400/exact-message/stale500/exact-checkpoint
error refusals preserve true. Existing500 mapping is not a crash/accepted write.
VCE-025/Android DIAG-016 actual paired Pro report gates pass; normal capture
does not require MCP. Compact result artifacts/results/MCP-DIAG-PAIR-001/RESULT.md.
No Core/publication; approval marker false. No further175 restart authority.

## Current2026-11-26 - PUBLISH-001

User authorizes0.1.23 beta release/catalog submission. Approval marker is true
for this version; source validation agrees. Stock compile, seven Java/fifteen
Python and package checks pass; original qualified JAR package MD5c2f89e0a
is unchanged. Wait for serial CI and immutable public asset verification.
Keep MCP optional and authenticated; no production playback dependency.

## Current2026-11-25 — MCP-ADAPT-TEST-001

Development23 adds fixed plugin.adaptive_test / sage_adaptive_bitrate_test,
status/confirmed exact-session revision-checked override/clear through public
FFmpeg plugin configuration only. Provider enforces min/max/readiness/lease and
handoff budget. Seven Java/fifteen Python/source/stock-JAR/package gates pass;
normal manager23 is loaded on stock232. Self-update takes bridge offline, so
immediate pre-restart activity is UNKNOWN under standing232 bootstrap authority
with exact pending JAR verification, not idle proof. Pre-update0recordings/only
own managerUI, post0/0/0 and20stock hashes verified. Actual consumer/encoded-output
override/clear test is complete: both real browser QSV packet measurements and
Non-Pro VAAPI actual-frame handoffs/clear/restoration pass. Original139prefs/
power and zero owned sessions/idle restored. Installed MCP JAR76d86619 matches.
See results/MCP-ADAPT-TEST-001; broader automatic-policy gates remain parent
work, not a normal playback MCP dependency or publication.

## Current2026-11-24 — MCP-RATE-TEST-001 qualified

Normal manager0.1.22 adds fixed authenticated plugin.bitrate_test and Python
sage_bitrate_test. Confirmed Start/read Status call only the installed FFmpeg
plugin's public configuration. Provider refusals cannot reuse an old PASS as a
new test. Existing plugin Boolean controls additionally allow only the fixed
stdinctrl.runtime_bitrate_control with confirmation/CAS/readback. No arbitrary
API/path/class/command or normal-playback dependency. Seven Java/14 Python and
source/Java8/package tests pass. Actual stock232 manager self-update needed the
standing missing-MCP bootstrap restart: recording activity UNKNOWN immediately
before restart, not idle proof; pre-upgrade0recordings, post0/0/0 verified.
Actual corrected settings test started1795485523825 and passed67.548s:
6091.888/2016.281/2473.861kbps, same QSV process/clean60fps decode. Actual
Boolean CAS enable/restore false also passes through the Web consumer test.
Active-playback test invocation is refused, old PASS remains read-only.
MCP-RATE-TEST-001 ledger-complete; final docs/manifest reconciliation remains.
No publication/175/Windows change.

## MCP-THREADS-001 COMPLETE (parent Web WEB-049;2026-11-16)

Normal manager21 is loaded after authorized232 bootstrap restart. Exact
e7b47855af0f24cf0ec3c87cd87344f5d9191cbe64c1cb7f20de87741846a037 JAR,
runtime health21, expectedIP/healthy container and20protected hashes pass.
Post-restart actual activity0/0/0. Actual snapshot59idle/83during-phone threads,
no truncation; EventRouter waiting UIManager and ActiveRender legacy IMDb lookup
provide Web049's diagnostic evidence. Owning SageMC dependency correction is
SAGEMC-ART-001, not more MCP work. Tests sevenJava/thirteenPython/source/package
pass. No normal playback dependency or publication. Following pending notes
retain the pre-restart observations/history, not current installation status.

Local7Java/13Python/source/Java8/build/package checks pass. Normal stock232
plugin manager stages21 (exact JAR e7b47855af0f24cf0ec3c87cd87344f5d9191cbe64c1cb7f20de87741846a037)
as its pending .jar.300 rename; original live20 remains until restart. Before
install, independent activity0recordings/UI/clients; only approved phone was
stopped. After self-update bridge refuses connections and alternate exact
recording API returns404: pre-restart activity UNKNOWN, not zero. Owning manager
retired. Standing232 missing-MCP bootstrap restart authority applies; protected
20file manifest still verifies. Restart/readback and actual snapshot are next.

Actual user iPhone/HDMI reproduces native-STV busy spinner. Need a bounded
public-JDK thread snapshot to distinguish native media/UI lock delay; jcmd/
jstack absent and SIGQUIT output unavailable (no Core change). Candidate21 adds
diagnostics.threads and a fixed selected-server MCP tool,128threads/24frames/
192-character strings/opaque-hex redaction. No UI queries/suspension/sampling/
shell/private Core reflection. Build/deployment/readback NOT yet complete.
Stock232 remains loaded20; no175/185 changes or publication authorized.

## MCP-DVD-BOOKMARK-001 COMPLETE to Linux commissioning scope (2026-11-15)

WEB-055 needs proof that save/resume cannot overwrite an existing bookmark.
Candidate0.1.20 adds a read-only fixed connected-UI checkpoint through public
GetServerProperty: presence/digest/valid numeric title/time only, no disc path
or arbitrary property/value. Tests refuse pre-existing data; existing explicit
save/resume/clear production actions remain unchanged.7Java/12Python/source/
package pass; normal manager20/JAR9ed434f7 loaded stock232. Actual Chrome/
WebKit absence/save/clear proof and restoration pass. Self-update pre-restart
activity explicitly UNKNOWN under standing232 authority; post-guard0/0/0,
expectedIP/exactJAR/20protected hashes verified. Compact results/MCP-DVD-
BOOKMARK-001/RESULT.md. Normal playback never requires MCP; no Core change,
publication or Windows claim.

## MCP-DVD-MENU-001 / MCP-TIMESCROLL-001 COMPLETE (2026-11-10)

Actual stock232 manager0.1.19 JAR60bbedc48799cb931109e70384df4c6079c1ce9426608de5ad6531733b6514d7.
SevenJava/elevenPython PASS against unmodified stock JAR. Fixed Boolean CAS/
stale refusal and originalfalse readback pass. Time Scroll's friendly command
labels were silently event0 in stock SageCommand; canonical ff/rew/ch_up/ch_down
now pass actual UserEvent binary validation. Physical cursor122683ms holds,
commit275343ms and cancel278495ms pass, independent HDMI278712ms/STV4:38.
See artifacts/results/MCP-TIMESCROLL-001/RESULT.md. No production key/Core change
or normal playback MCP dependency. Server nine options restored, fresh0activity/
protected manifest/canonical TS/no child PASS. Shared VCE-022/STOCKDVD-003
restoration also COMPLETE at revision465:136prefs once, test bookmark cleared,
blank hooks/original options, app stopped, awake lease inactive/original power
7/2147483647 and final02:43:44UTC0activity. Windows deferred,
no175/Pro mutation, commit or publication. Older open TimeScroll prose is history.

## MCP-STOCK-MITIGATION-001 COMPLETE (2026-11-10)

Actual stock232 manager0.1.17 JARf4a4dd13f8ae69ef97a8cc7c704ac1619a19d3ddfe4ddecf245153379fc84c9f.
Fixed optional state Boolean, exact owned-DVD intent and imported descriptive
inspection/review/confirmation/readback pass affected Linux gates;7Java/
11Python/package/validate PASS. No arbitrary settings/API/path proxy or runtime
MCP dependency. Extension25/resultsVCE-018..021 hold compact physical evidence.
All136prefs/hooks/options/metadata/power restored, test bookmark cleared,
own app exited; final0activity/protected stock hashes/no child. Two self-update
bootstraps honestly record fresh activity UNKNOWN under standing232 exception;
the Extension-only restart has fresh0/0/0 proof. Windows remains deferred.
No175/Pro/185 mutation, commit or publication; old checkpoints are historical.

## Linux migration commissioning complete (2026-11-10; VCE-015/016/017)

Actual stock manager0.1.14 JAR65b636f5b03b3e4323a86d5c0b4761e302b6f78e49ebb5ebd57148c0cb62e355
on unchanged stock232. Fixed public TS/CC/preview option CAS/readback/restore
gates complete;7Java/11Python/package/validate pass. Experimental caption-hook
controls removed: production reads the public desired-state getter without
MiniPlayer/FastLoad changes. No production MCP dependency. Exact136prefs/
hooks/options/power restored, final0activity/protected hashes/no provider child.
Extension compact VCE-015/016/017 results preserve runtime and physical evidence.
Windows185 and original175/Pro TS field confirmation deferred; no175/Pro/185
mutation or publication. Independent MCP-TIMESCROLL-001 remains open: ordinary
command enqueue did not prove cursor/commit. Retain only its minimum screenshot/
before-after control records, not the completed migration's entire raw tree.

## MCP-DVD-ANGLE-001 COMPLETE (2026-11-10; VCE-014)

Supersedes progress below. Actual manager0.1.11/4a62efc1 on stock232;7Java/
11Python/package/validate PASS. Fixed public AngleChange213 and exact stock
title/chapter/angle/count APIs physically verify genuine three-branch picture
selection/wrap, not enqueue acknowledgement. Flattened rip branches decline
safely. No private Core access or production MCP dependency. Original settings/
power restored, final0activity/protected hashes/no child. Extension
artifacts/results/VCE-014/RESULT.md records evidence. Windows185 DEFERRED,
no175/Pro/publication. Normal restarts guarded; earlier self-update bootstrap
activity remains UNKNOWN, not retrospectively zero-recording proof.

## VCE-014 bounded angle controls IN PROGRESS

Candidate1.11 adds public DVD Angle Change and read-only stock current
title/chapter/angle/count evidence. Java/Python tests pass, API names verified
against stock source and corrected before deployment. Not installed yet;
232 remains1.10. Only stock232/Non-Pro25; Windows185 DEFERRED. No normal
playback depends on MCP. Extension VCE-014 owns active borrowed-state restore.

## MCP-DVD-LIFECYCLE-001 complete (2026-11-10)

Actual manager0.1.10/78bf1b3d on stock232; seven Java/ten Python tests pass.
Fixed Extension/FFmpeg lifecycle actions require exact isolated UI, fresh
recording checks, confirmation and expected state. Exact positive DVD session
ID kills only the provider-owned real child through public plugin configuration;
no arbitrary PID/command/API, reflection into Core or playback dependency.
Both Standard Disable/re-enable and full_gpu child4 failure are exercised;
Native A/V/HDMI fallback passes. Original enabled states/options/blank hook,
136 Android prefs and power restored, own app exited. Final0recordings/UIs/
clients, unchanged protected stock hashes/no DVD orphan. Windows185 DEFERRED;
Linux acceptance does not claim a Windows gate. No publication/commit.

## MCP-DVD-OWNED-001 complete to commissioning scope

Actual stock2320.1.8/aa15bc5d settings/hook CAS tests and readbacks pass; all
borrowed options/hook restored, Android136preferences/power lease restored,
final authoritative0recordings/UIs/clients. Ledger closes only this bounded
test-control task. Extension VCE-003 runtime/lifecycle and Windows remain
open; Windows185 explicitly PENDING by user. Core protected hashes unchanged.
No publication/commit. Earlier restoration-pending paragraphs are historical.

## MCP-DVD-OWNED-001 development0.1.8 (2026-11-09)

Installed through actual stock232 manager; Core/native/FFmpeg protected hashes
unchanged. Bounded companion controls now include dvd.owned_navigation and
dvd.skip_menus Booleans, fixed dvd.owned_mode native/copy/transcode choice,
and the one known owned-player hook. SixJava/tenPython stock tests pass. Actual
232 bool/hook readback and native->copy->transcode choice/CAS work; restoration
still pending with VCE-003. No arbitrary class/API/settings/URL proxy or normal
playback dependency. Self-update stops old bridge: fresh pre-restart bridge
activity UNKNOWN, recorded standing bootstrap exception, not zero-idle proof.
Pre-update query0recordings/only owned UI, public tuner currentMediaId0; own
client stopped. Post-restart authoritative0recordings/UIs/clients. Public0.1.6
unchanged. TS feature remains deferred/default off; no publication performed.

## Superseding client-only direction (2026-11-08)

MCP-COMPANION-TS-001/VCE-013 are deferred while Android investigates a client-
only RESTART-001 fix. User requires server/extension work only as a last resort
after a proven client boundary. Preserve the tested local0.1.7 candidate,
without deployment/restart/publication or normal playback dependency. The
earlier175 restart question is superseded, not a pending prerequisite.

## MCP-COMPANION-TS-001 candidate0.1.7 (2026-11-08)

Parent Android RESTART-001/VCE-013 needs a bounded test control for the new
optional TS player hook. Added video.restart_fix to companion Boolean keys
and companion.ts_hook for only media_player_plugin_class/ts and the fixed
ClientExtensionTsPlayer. Exact connected12-hex UI, supported installed option,
confirm/expected/readback, feature enables and third-party refusal retained;
DVD route unchanged. Six Java/ten Python/stock-JAR compile pass. No physical
gate, installation/restart or source publication performed. Publicationfalse,
version0.1.7 candidate; immutable public0.1.6 untouched.175 authorization
question pending, no active window.232 standing restart still needs idle proof.

## SageMC development commissioning (2026-10-21)

SAGEMC-PLUGIN-001 adds fixed opensagetv-vibe-sagemc/STV to the reviewed
commissioner. It uses global stock installation only after independently idle
recordings/UI/clients, exact metadata/version and confirmation. It never enables
passive STVs, switches a UI or restarts SageTV. Availability includes installed
version and stock incompatibility reason, not an arbitrary API proxy.
Java8/JDK11 against unchanged stock Jar, six Java/ten Python and an actual
isolated stock plugin-manager fixture pass;232 full dev installation/readback
passes with2648 files and unchanged Core. Development JAR a0072243... still
reports0.1.6; it is not a rebuilt public release. No tag/assets/catalog changes.
Ordinary SageMC use does not depend on MCP. Parent SageMC task owns UI/licensing.

## MCP-RELEASE-016 published / catalog submitted (2026-10-16)

Follow-up:PR129 is MERGED at3f910892a749d6079cf45cc2168f3f064c11c52f;
both generated regular/Beta catalogs still have no MCP entry. Publication and
catalog submission/merge are done; only external aggregation remains.

Completed at source7734a58b35dd095acec4cabe8fe905311c76aeb7, green requiredCI
38911062248. Immutablev0.1.6 has four public assets independently downloaded
and matched to GitHub digests/canonical packages. JAR ZIP SHA256
8c36a69f520cc88f1f00f429852714d45ddadf04d088db009c34d2fd5f97ee1c;
catalogMD5 e881031947b282b7aedcefe06681f0f2. New catalogPR129 is OPEN/MERGEABLE
with no registered checks, not approved/aggregated availability. Previous128
is merged. Compact publication.json under results/MCP-RELEASE-016 is authority.
This post-publication tracking commit changes docs only:0.1.6 runtime/version/
packages remain pinned to7734a58; do not rewrite its tag/assets or rebuild merely
for task tracking. MCP-TIMESCROLL-001 and companion DVD release gates remain.

## Approved0.1.6 publication candidate (2026-10-16)

User authorizes changed-source push and qualified plugin publication.
Release metadata/Java/Python versions are0.1.6; deterministic package date is
2026-10-16. Stock-JAR Java8/six Java/ten Python/source/package pass.
Existing stock175/185 diagnostic-control restoration and232 selected-UI
AutoAspect activation are the affected physical evidence; no new stock
AutoAspect or Time Scroll physical claim. Publish only after exact-HEAD CI,
independently verify public package hashes, then submit the matching catalog
leaf. Prior catalogPR128 is now MERGED; use a new branch/PR, not its old head.
Immutable0.1.5 assets must not be overwritten. Normal playback still needs no
MCP plugin and stockCore/server files remain protected.

## ONN-003 selected-UI commissioning correction (2026-10-16)

MCP-PLUGIN-COMMISSION-002 corrects the earlier false-readback explanation:
stock STVI IsPluginEnabled and EnablePlugin require the exact UIManager via
apiUI. Global calls return false / can acknowledge without setting that UI's
flag. Install compatibility, enable and readback now use the selected context;
STVI reload must end with enabled=true. Library dependencies are passive and
do not have an enable lifecycle. Stock-JAR Java8, six Java contracts and ten
Python tests pass. Final deployment8a866bb7 on232 reports actual AutoAspect
enabledReadback=true/activationRequired=true and also covers passive Library
handling; Core/rootFFmpeg hashes unchanged. No Android runtime fix or
OSD-bug closure follows from this commissioning correction. Android ONN-003
owns the physical results and exact remaining reproduction gap.

## Bounded AutoAspect commissioning (2026-10-15)

ONN-003 required the official Automatic Aspect Ratio STVI on `.232` without
manual plugin-manager navigation. The bridge now permits only `AutoAspect` and
`nielm_autoaspect`; availability and install use stock plugin APIs, exact
numeric version, compatibility, known UI context and explicit confirmation.
No caller URL/path/class/API/arbitrary plugin ID is accepted. STVIs use stock
enable then current-STV reload. The original global false `IsPluginEnabled`
readback was incorrectly described as an STVI limitation; the correction above
uses the UI-scoped API and requires true. Earlier physical import logs remain
valid evidence of those particular imports.

Java8 compile, focused commissioner tests, all existing Java suites and ten
Python tests pass. Official AutoAspect1.3.4/dependency1.3.1 source packages,
registered as exact local development versions1.3.4.2.2610152051 and
1.3.1.1.2610152023, installed on `.232`; the server log records the exact STVI
import and active aspect-setting calls.
Post-test activity is0 recordings/contexts/clients. Sage.jar stayed
`7d9a60b6...4259`, root FFmpeg `bdf6aabf...862f6`, and the installed bridge is
`d213ced5...d8426`. This is a compatibility test control, not a production
playback dependency or a general plugin installer.

## Stock175 diagnostics control qualification (2026-10-10)

User-requested plugin-only update/restart after Pro stop/disconnect and verified
0recordings/contexts/clients. MCPc1383fbf ->71befa1d, extension95557727->5a623266;
stockCore/rootFFmpeg/transcoder unchanged, verified rollback and existing four
options preserved. diagnostics.enabled false->true/capabilities->false passes
stock175; same71 candidate previously verified false/true/false on stock185.
MCP-DIAGNOSTICS-001 now closes its bounded controls (five stock-JAR Java/10Python
contracts retained); no production-runtime MCP dependency or publication change.
Report lives in companion results/VCE-011/175-diagnostic-update.json. Stock
host-network health via configuredauthenticated bridge, no Dockerhealthcheck;
new UI after startup does not invalidate pre-restart idle proof or authorize
another restart. One-time175 authority consumed; original defaultOff restored.

## 232 diagnostics bootstrap (2026-10-10)

User explicitly confirmed no recordings/viewers and approved one plugin-only
bootstrap despite old bridge's unknown recording status. Consumed once:
6fff42f0 -> qualified diagnostic-control candidate71befa1d, health0.1.5,
expected232 IP and post-upgrade public server.activity0recordings/contexts/
clients verified. Core/rootFFmpeg/SageTVTranscoder hashes unchanged and rollback
retained. Unknown pre-upgrade activity is not zero-recording proof. No175 restart
or published0.1.5 artifact change. All subsequent restarts require activity guard.
Compact artifacts/results/MCP-DIAGNOSTICS-001/232-bootstrap.json.

## Unreleased diagnostic commissioning candidate (2026-10-10 UTC)

VCE-011/012/Android DIAG-002 add only diagnostics.enabled to the existing
confirmed Boolean companion allowlist; no arbitrary port/path/API control.
Five stock-JAR Java contracts and10Python tests pass; candidate JAR71befa1d
installed on stock Windows185, Core unchanged. Actual receiverfalse->true->false
readback/restoration and client upload receipt pass. Publication remains0.1.5/
c1383fbf; do not rewrite that immutable package for these new source edits.
User now directs all further tests to232/non-Pro and forbids175 restart.
232 old0.1.4 lacks recording/activity controls; exact recording preflight is
needed before its authorized plugin-only update. No new release claimed.

## MCP-RELEASE-015 complete / catalog submission2026-10-09

https://github.com/OpenSageTV/sagetv-plugin-repo/pull/128 is OPEN/MERGEABLE/CLEAN,
head388a081f6bfde8f1ff2c8724a849138a2bccbf6c. Only one leaf's version/location/
MD5 changed. Fresh public ZIP independently matches canonical release XML,
SHA256e56e2d34/MD5e6d70dc8; shared verify-release passes exactsource8bb/four
immutablev0.1.5 assets. Target catalog repository registers no check runs;
do not claim absent checks are green. PR127 was already merged and was not
rewritten. MCP-RELEASE-015 moves into the ledger, workspace catalog acceptance
remains pending upstream merge/aggregate generation. Regular aggregate observed
today still carries FFmpeg0.1.2/noMCP; Beta contains no matching Vibe entries.
Compact results/MCP-RELEASE-015/catalog-submission.json records that boundary.
Documentation-only source follow-up changes no Java/runtime/version/tag/assets.
Independent Time Scroll physical enter/skip/commit/cancel stays open.

## MCP-RELEASE-015 / GitHub beta published, matching catalog pending

Version0.1.5 is published at
https://github.com/opensagetv-vibe/opensagetv-vibe-core-MCP-Plugin/releases/tag/v0.1.5
from exact source8bb3cff44b5eca18c7869f298705e2db7b8b4c37, green required
CI run37960685171. Four independent public downloads match GitHub digests,
local packages and SHA256SUMS; catalog MD5e6d70dc8a8f374de6dbbd4e52cd4fc68
matches ZIPe56e2d34 and inspected own-class Java8 JARc1383fbf. Shared
verify-release passes with tag==HEAD. Release notes are bullet points and
preserve optional commissioning/fallback/DVD parity limitations.

Compact publication evidence:
`artifacts/results/MCP-RELEASE-015/publication-verification.json`.
The matching catalog update is pending main, not live plugin-manager
availability. Earlier PR127 is now MERGED; submit0.1.5 on a new catalog
branch/PR, optionally together with the first qualified Client Extension.
Do not reuse the merged update-vibe-plugins-20261009 branch. Older "PR127
OPEN" paragraphs below describe their historical publication snapshot.
MCP-RELEASE-015 remains open for new-submission acceptance; independent
Time Scroll stays open. Do not rewrite published tags/assets. A subsequent
task/documentation-only commit changes no runtime package and requires fresh
exact-HEAD CI. Canonical packages remain; completed publication download/
notes/verifier staging retires recoverably to rootdeleteme.

## Current priority: 0.1.5 / Client Extension release dependencies

Control qualification now completes MCP-ACTIVITY-001,
MCP-EXACT-PATH-001 and MCP-COMPANION-INSTALL-001 on both unmodified stock
Linux175 and Windows185. Compact authority:
`artifacts/results/MCP-RELEASE-015/controls-qualification.json`.
Candidate JAR SHA256 is
`c1383fbfb7c64ecb97197643f3de74f054d648473557d979496da815808b4b2c`;
stock JDK11 `--release 8`, all5 Java contracts and10 Python tests pass.
Both stock Sage.jar hashes and Linux stock rootFFmpeg are unchanged.

Pre-commit cleanup: the three completed raw control reports are recoverably
retired to workspace rootdeleteme under their original project-relative path.
The compact controls qualification retains all meaningful acceptance and
limitations; parent VCE DVD/STV evidence remains active separately. Final
stock-JAR/JDK11 all gate again passes5Java/10Python/source/package; deterministic
runtime stillc1383fbf and catalogMD5e6d70dc8a8f374de6dbbd4e52cd4fc68.

Actual public InstallPlugin/EnablePlugin returns OK on both platforms,
installed companion0.1.0/enabledtrue and exact current JARaa1a5d44 verified;
no installer restart. Both bridges physically reject missing confirmation400,
changed version500/checkpoint error and malformed numeric version400. Busy,
unknown, wrong-type, third-party and RESTART-defer are unit coverage only.
Linux development descriptors appended a10-digit timestamp, causing strict
metadata refusal and a stock update-notification parse error. The reviewed
descriptor was retired recoverably; normal numeric catalog/public reinstall
repaired metadata, with no Core/registry editing. The refresh's real error was
reported, then independent availability verified0.1.0 before explicit install.

DVD parent/VIDEO_TS resolve the same indexed MediaFile on Linux65513423 in
0.015-0.031s and Windows294 in0.031-0.078s; earlier Windows cold lookup timed
out15s. These lookup measurements do not promise all playback startup times.
Authenticated idle activity is observed on both; active Windows UI yields
uiContextCount1/safeToRestartfalse. Earlier unknown bootstrap was explicitly
reported/separately approved, not inferred idle. Linux originaltrue/false/
false/true and Windowsfalse options restored with readback. Actual DVD playback
acceptance remains separate VCE-005. Public assets now verify; MCP-RELEASE-015
catalog acceptance and independent Time Scroll remain open. The preparation paragraphs below describe
earlier local-only state and are superseded by this qualification, not erased.

The user requests parallel completion of Client Extension release gates, with
stock Windows185 powered on and non-Pro25 connected to USB HDMI capture.
The new commissioning candidate is 0.1.5; the public 0.1.4 tag/assets below
remain immutable. Main owns actual Windows bootstrap, server/plugin load,
activity observations and physical extension gates. Do not infer those PASS
from the local contracts below or silently reuse older installed-JAR hashes.

Exact-path resolution now tries stock GetMediaFileForFilePath on the literal
indexed file before touching the canonical all-library cache. Canonical
spelling and verified VIDEO_TS/DVD-parent aliases remain, followed by the
existing fallback. ExactPathLookupTest proves cold indexed hits avoid a
simulated blocked unrelated library and retains invalid/non-DVD guards;
physical startup improvement needs measured server results.

`CompanionInstaller` provides fixed companion-ID availability/status/install
using public plugin APIs only. Installation requires `confirm=true`, exact
numeric expected version, Standard/compatibility guards and independently
idle recordings/UI/connected clients. It returns OK or RESTART, never
restarts, defers enabling pending Java classes and validates the exact
installed object. No URL/path/alternate-ID/class/registry access exists.
Standalone `javac --release 8` / `CompanionInstallerTest` passes; main's full
stock-JAR build/deployment remains distinct. Disposable standalone classes
were safely retired to root `deleteme/artifacts/temp/companion-installer-contract-20261009`.

External adapter now exposes `sage_companion_available(refresh=False)`,
`sage_companion_status` and `sage_companion_install(expected_version, confirm)`
with selected server routing and strict Boolean/numeric guards. All 10 Python
contracts pass, including 5 new tool contracts; failed bridge actions remain
errors. This is optional commissioning, not normal playback dependency.
The control dependencies now close with the physical record above;
MCP-RELEASE-015 remains unchecked until public-release acceptance. Newer task evidence supersedes old
"current"/pending/authorization notes below; those are retained history.

## PLUGIN-RELEASE-001 published and catalog submitted (2026-10-09)

Beta0.1.4: https://github.com/opensagetv-vibe/opensagetv-vibe-core-MCP-Plugin/releases/tag/v0.1.4
Tag c71792407c18c74248b1f080c70a563ada80fac0 has green CI and4 independently
downloaded/digest-verified assets. Catalog manifest MD5 matches public JAR ZIP.
Catalog PR127 OPEN/MERGEABLE: https://github.com/OpenSageTV/sagetv-plugin-repo/pull/127
Ordinary plugin-manager availability awaits merge/aggregate generation.
MCP-ACTIVITY-001 and MCP-TIMESCROLL-001 physical commissioning remain open;
no server installation/restart or recording interruption. Documentation-only
closure does not rewrite tag/runtime. Older pending-publication notes below
are historical, not current authority or a new deployment result.

Qualification detail: Core MCP0.1.4 stock-JAR Java8/JDK11,
three Java suites/five Python contracts/source validation pass. Package epoch
2026-10-09 yields JAR ZIP3934a21b7cd0c620578eddfee059d7172d853cf103829a675ae3cf3af0775a4e,
MD5 2fef6e12bbdca3ca3a8068dcbad82165. Verify exact-HEAD CI/public hashes
before catalog submission. New server.activity physical commissioning remains
open; publication neither installs a server nor grants recording interruption.

## Current next gate: MCP-ACTIVITY-001

Read-only server.activity source/stock-Java8/contracts/validation pass. It
counts current recordings/UI/connected clients and fails closed on unknown
arrays, not just zero UI clients. Stock175 currently reports3 recordings via
its existing exact read-only Sagex API; no replacement/restart while active.
Installed bridgebe765e9a lacks this new action; deployment waits for idle.
Corrected VCE comparison shows stock also resumes title after title exposure;
unproven playback changes withdrawn, local runtime exactly e25263da.175 still
has experimental27e loaded; restore after safe idle/explicit recording authority.
Window renewal remains valid through2026-10-09 03:52:59 UTC, not recording-stop
authority. Tool commissioning remains complete; parent physical gate is open.

2026-10-09 00:31 UTC follow-up: actual175 deployment preflight rejected active
recordings before opening SSH or replacing JARs; no recordings stopped.
Java stock-JAR build, three Java contracts, five Python adapter/transport
tests and source validation pass. New sage_server_activity MCP route only
observes activity, propagates bridge failures and grants no restart authority.
An independent232 bootstrap attempt stopped before SSH: its configured Sagex
recording route returned404 and installed bridge lacks server.activity. No
232 JAR replacement/restart occurred; unknown recording activity stays unsafe.
Deployment helper removes only its own hash-verified disposable .pending
stages on failure; rollback backups and local candidates remain recoverable.

Stock175 restart renewal received2026-10-08 23:52:59 UTC, four hours through
2026-10-09 03:52:59 UTC, unless revoked. This supersedes expiry/approval-pending
notes below. Check time before each plugin-only guarded restart.

## Current control state (supersedes the work-in-progress notes below)

MCP-COMPANION-001 control commissioning closes on stock175 candidatebe765e9a:
real installed options/hook write/readback/restoration and five precise HTTP
negative guards pass;113 app prefs/power and original four options restored,
effective hook blank, contexts empty, captionfalse unchanged. Local stock
Java8/linkage/contracts/three adapters/validation pass. Compact result under
artifacts/results/MCP-COMPANION-001. Third-party refusal remains local proof,
not a physical old-client claim. VCE-002 physical recovery/fallback gates stay
open. The later matched stock title test disproved the earlier root-only
Stop/restart oracle; the speculative PlaybackStopped cancellation change was
withdrawn. Restore qualified e252 runtime when idle under the renewed window
above. No publication or normal-runtime MCP dependency is authorized.

## Current work: MCP-COMPANION-001 (2026-10-08)

VCE-001 foundation qualifies, but its remaining per-UI companion gates need
bounded configuration controls. New test-only companion.config_get/set and
companion.dvd_hook use typed installed plugin/public apiUI, four non-secret
Booleans and one known adapter/blank property only. Confirm/expected/readback,
connected12-hex MiniClient and third-party refusal guards implemented; stock
compile/local contracts pass.175 candidatebe765e9a now deployed alongside
Client Extensione25263da with zero clients before restart, rollback copies
and unchanged stock Sage.jar/root FFmpeg. First physical gate rejected the
old companion's absent dvd.tv_skip_keys option; all borrowed values restored.
New metadata guard names this explicit unsupported option, never inventing a
Boolean default. Current non-Pro physical restoration/fallback gate runs. No
stock Sage.jar change, arbitrary API proxy or production playback dependency.
175 restart authorization expires2026-10-08 23:31:05 UTC unless revoked;
check time before restart. No publication.

## MCP-PLUGIN-CONFIG-001 / stock175 commissioning (2026-10-08)

Typed installed-plugin caption-listener Boolean control is implemented using
supported plugin APIs only: fixed FFmpeg Linux/Windows plugin IDs, enabled
typed plugin, fixed caption_side_channel.enabled key, confirm plus expected
value and readback. Java8 stock linkage, scope/restore contracts and3 Python
adapter tests pass. JAR6fff42f0 is installed on175; public health/actions and
false/true/false setting restoration passed, protected Sage.jar/root FFmpeg
unchanged. The parent has now restored the originalfalse value using this API
with readback after zero owned sessions. MCP-PLUGIN-CONFIG-001 closes; no production
playback dependency, arbitrary setting proxy or raw INI edits.
Time Scroll is now included in the installed175 bridge, but that physical
command's own gate is not implied by caption-listener proof. No publication.

## Stock Time Scroll test control (2026-10-06)

The installed `.175` bridge rejected `Time Scroll` as not allowlisted during
Android DVD-002 testing. Added only that standard UI command to ControlService
and its contract test. Stock Java 8 linkage, Java contracts and all three
Python adapter tests pass. No JAR was installed, no server was restarted and
no release was published. The next bridge deployment must verify the command
through its authenticated endpoint. Android additionally exposes existing
MiniClient event 10 as `time_scroll`, so the production stock-wire sequence
can be physically checked without deploying this test-bridge update.

## 0.1.4 Vibe `.232` test-control refresh (2026-10-03)

During the MIMFIX-003 authored-caption A/B cleanup, `.232`'s older Core MCP
JAR lacked `library.remove_import_path`. The current stock-API-compatible
0.1.4 source passed `dev.cmd all` against stock Sage.jar and was installed
only on the Vibe `.232` test container. Its installed JAR SHA-256 is
`4b5cb1b801957fbb073fea1b98bbffedfe2c8b3b91df56ca695e9976110b1288`;
the prior JAR SHA-256 was
`b73d97df92160f6920cef3dc09f866664f1e98005d9cb2debb51efb8e0b92167`
and remains recoverable as a non-`.jar` backup beside the installed JAR.
The container restarted at expected IP `.232`, `/health` reported 0.1.4,
and the exact temporary import was removed through stock
`RemoveLibraryImportPath` and rescanned. Sage.jar and production `.175` were
not modified. No commit or publication was made for this test checkpoint.

## 0.1.4 Windows Watch follow-up (2026-10-03)

Clean stock-Core Windows `.185` now runs the unreleased Core MCP 0.1.4 JAR.
Ordinary exact-path `Watch` acknowledges without decoder-state polling;
explicit watch-from-beginning retains its bounded wait and reports whether
the initial seek was applied. The Android MCP adapter and outer test timeout
were updated to match. The additional allowlisted
`library.remove_import_path` action calls stock `RemoveLibraryImportPath`
with an existing exact path and `confirm=true`, allowing temporary test
imports to be removed without editing Sage.properties.

Java 8 compilation against stock `Sage.jar`, Java/Python contract tests,
source validation, and deterministic v0.1.4 packaging pass (`dev.cmd all`).
The revised local ZIP SHA-256 is
`20e83740b93db092f6637b3b78f872e91d25bd34ff2f203a5235279650255da3`;
the installed JAR SHA-256 is
`4235f8a34245ae867df95a33ef41332878ffe508cde659f843464521ec22dee7`.
The original 0.1.1 JAR remains recoverable beside it with a non-`.jar`
backup suffix. Stock `Sage.jar` stayed unchanged at
`d76ded981b9bc51e25b9cec821b6abeb771b46c2996dc45e453349b5e703fcb0`.
The formerly locked desktop SageTV processes were absent when replacement
began; no process was terminated for this deployment. Only `SageTV64` was
restarted. Core `/health` reports 0.1.4.

The `.185` media database still indexed a `V:` drive that no longer existed.
The generated 1.125 GB seek/CEA fixture was copied to an explicitly named
temporary local directory, added/scanned through the stock API, and played
on non-Pro `.25` with `MIM_DIRECT` ownership and advancing A/V. A focused
FF/REW gate passed on repeat; one earlier attempt failed and remains a
stability finding. The caption side channel attached and was active, but
rendered no non-empty cue, so the combined caption gate remains open in the
Android/FFmpeg MIMFIX-003 backlog. The temporary import was removed through
the new API, the verified duplicate file/directory was deleted, and a final
scan restored the original import-path property. The Android test restored
all 108 checkpointed settings and device stay-awake values. No publication
has occurred.

## 0.1.3 release preparation (2026-09-29)

Version 0.1.3 synchronizes the repository policy/documentation updates with a
versioned rebuild of the existing bounded bridge. Runtime controls are
unchanged from 0.1.2. The release must still pass stock-Sage API linkage,
security contracts, Java/Python tests, deterministic packaging, manifest, and
catalog validation before publication.

## 0.1.2 public prerelease (2026-09-29)

Version 0.1.2 passes source validation, Java 8 compilation against the stock
Sage.jar, the stock API/JSON contract test, MCP adapter authentication/config
tests, and deterministic packaging. The packaged plugin ZIP SHA-256 is
`058e061fd733cfce7f860694bb719bd55a530ae36f280e5c58f4782913d589ff`.
This release extends only allowlisted stock APIs and does not modify Sage.jar.

## Objective

Provide deterministic SageTV server control to MCP tooling while leaving stock `Sage.jar` unchanged.

## Architecture

```text
AI/MCP client
  -> external Python MCP stdio adapter
  -> authenticated form/JSON HTTP bridge
  -> SageTV Standard plugin
  -> sage.SageTV.api / sage.SageTV.apiUI
  -> stock SageTV 9.2.17+
```

## Non-negotiable boundaries

- No private MiniClient events.
- No Core reflection.
- No arbitrary Sage API proxy.
- No shell or unrestricted path execution.
- Exact-path playback must resolve an already indexed SageTV MediaFile.
- The plugin must fail closed when its token, context, path, or capability is invalid.

## Commissioning target

The first physical target is the unmodified SageTV server at `.175`. Its stock `Sage.jar` hash must remain unchanged before and after installation. Existing Sagex/Web Interface plugins may remain installed, but bridge tests must call the new bridge endpoint directly.

## Commissioning result

- Plugin version: `0.1.1`.
- Stock server: SageTV `9.2.17.1056`, Java `11.0.15`, `.175`.
- Stock `Sage.jar` SHA-256 before and after: `d76ded981b9bc51e25b9cec821b6abeb771b46c2996dc45e453349b5e703fcb0`.
- Plugin JAR SHA-256 installed separately: `1f5bd8894314e330b63cd6c893493160d282b9792ef3a8ca4bece9cc054ccbb8`.
- Exact fixture: `/var/media/OpenSageTV_Vibe_Tests/VibeSeekTest-1080i-MPEG2-AC3-CC.ts` (`MediaFileID 65513439`).
- Direct bridge gate: all allowlisted control families passed.
- Android integration gate: non-Pro Fire TV `.25`, Media3, hardware decoding,
  SageTV Pull, MPEG-2/AC-3, exact-path start, seek, pause/resume, fullscreen,
  live channel `2.1`, and no crash signature passed.

The first exact-path lookup after a cold index cache measured about seven
seconds; the cached lookup measured milliseconds. The bridge cache is bounded
to 60 seconds and is invalidated by a requested library scan.

DVD roots now resolve through both their indexed `VIDEO_TS` path and the parent
disc directory. On stock `.175`, ALADDIN resolved as MediaFile `42983134` and
the authored fixture resolved as `65513423`. With ALADDIN's main title stable,
public `Seek(long)` moved from 505,537 ms to 900,399 ms within one second and
from 621,386 ms to exactly 240,000 ms on the first sample, then continued
advancing. This proves that event 233 is unnecessary for external MCP
automation. Android now handles display-mode recovery with a local Media3
Surface refresh that does not seek or replace the server stream, so the Vibe
Core event-233 handler is removed as well.

## Remaining Core boundary

The plugin replaces test and commissioning uses of private MiniClient events,
not the underlying media protocol. It cannot add native/hybrid/MIM DVD
transport, media command 30, `MEDIA_STATE_URL`, new caption payload delivery,
decoder scheduling, reconnect fixes, or DVD VM behavior. Those remain explicit
Core/client capabilities until accepted upstream as versioned protocol work.

## Publication status

Public source and the approved v0.1.2 prerelease are published under the
`opensagetv-vibe` organization. The downloaded release ZIP matches the SHA-256
above, current GitHub repository checks pass, and the verified SageTV catalog
entry is submitted in OpenSageTV/sagetv-plugin-repo pull request 126.

## Container integration

The Vibe container and unified build environment treat this plugin as a required
versioned component. Runtime images seed the exact packaged JAR into appdata,
register it as a SageTV Standard plugin, preserve local listener/token policy,
and fail validation unless SageTV loads it and its loopback health endpoint is
ready. Version `0.1.1` is installed and healthy in the rebuilt `.232` Vibe test
container; the previous container is retained under a rollback name.
