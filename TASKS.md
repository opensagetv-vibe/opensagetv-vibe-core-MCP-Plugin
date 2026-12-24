# Tasks

PUBLISH-002 (Web owner),2026-12-09: explicit publication approval enables the
0.1.29 beta package. Stock-JAR build, bounded Java/Python control tests and
package validation precede exact-head CI and catalog publication. Existing
commissioning scopes are retained; MCP remains optional for normal playback.

MCP-GPU-DEVICE-001 is complete to stock225 configuration scope; native output
and consumer qualification remain with STOCK-013/MIM-AMD-LINUX-001.

MCP-AUDIO-002 is scoped complete in its ledger/results. Actual audio-only
Non-Pro commissioning/restoration and final protected stock232 audits pass.

MCP-PLUGIN-INSTALL-002 file-only Standard activation reporting is complete;
runtime27 on stock232, compact result and ledger own exact scope.

MCP-PLUGIN-INSTALL-001 is COMPLETE to stock232 commissioning scope; development
26 is loaded. General local/repository installation replaces the old fixed-ID
limitation, not the stock Core protections. See its ledger/result below.

MCP-DIAG-PAIR-001 COMPLETE: manager/runtime24/e9d28efb on unchanged stock175,
actual new capture Boolean CAS/readback and stale/unconfirmed refusal PASS.
Normal capture never depends on MCP; see its compact result/ledger below.



MCP-DVD-MENU-001 and MCP-TIMESCROLL-001 COMPLETE2026-11-10 on stock232/Non-Pro.
Actual manager0.1.19, stock-JAR7Java/11Python PASS. Shared Android restoration
also COMPLETE in VCE-022/STOCKDVD-003 at revision465, final0activity/hashes.

MCP-STOCK-MITIGATION-001 COMPLETE2026-11-10 on stock232, real manager0.1.17.
Windows deferred; no normal playback dependency. See ledger and Extension
artifacts/results/VCE-018/019/020/RESULT.md for exact gates/restoration.

> **Pre-commit task maintenance:** Immediately before every repository commit, move
> completed `[x]` items out of active sections and into
> `## Checklist change ledger`. Preserve IDs, evidence, and context; never
> discard completion history. Active sections contain unchecked work only.

This file records only the current project state.

MCP-HW-001 scoped complete; asynchronous diagnostic control is not a blanket
GPU certification. Parent STOCK-011 retains VAAPI/client qualification.

MCP-SETUP-001 is scoped complete; see its ledger/compact result. Parent
STOCK-011 retains GPU/client qualification, not an unfinished MCP setup gate.

Current2026-11-10: MCP0.1.14 manager-loaded on stock232. VCE-015/016/017
commissioning children complete; exact hooks/options/power restored,0activity/
protected hashes. Windows deferred, no production MCP dependency/publication.


MCP-ADAPT-TEST-001 control qualification is recorded in the ledger. Parent
ADAPT-001 and consumer automatic-pressure gates remain in their own projects.

## Checklist change ledger

- [x] **MCP-RELEASE-031 — 0.1.31 beta and SageTV catalog published,
  2026-12-24.** Stock-JAR Java 8 compile, 12 Java and 27 Python tests,
  deterministic package, private-email audit, exact-head source CI and
  independently downloaded release ZIP/XML hashes passed. The stock
  Linux/Windows install/uninstall fixture passed; catalog PR154 validation
  and the merged catalog build passed. Both servers have the identical
  development JAR loaded; the published release is `v0.1.31`. The FFmpeg
  STVI dependency guard and subsequent user-requested STVI removal were
  separate checks, not a main-FFmpeg uninstall pass.

- [x] **MCP-PLUGIN-REMOVE-001 — bounded stock plugin-manager uninstall,
  2026-12-24.** Exact installed-version and confirmation, idle/dependency
  guard, self-removal refusal, asynchronous job/idempotency and reinstall
  behavior pass stock-JAR Java and Python tests. MCP development 0.1.31.20261224.2
  and a disposable install/uninstall fixture pass on stock `.232` and `.185`;
  both refuse removal of the FFmpeg plugin while an STVI dependent is present.
  See `workspace/opensagetv-vibe-core-MCP-Plugin/output/results/MCP-PLUGIN-REMOVE-001/RESULT.md`.

- [x] **MCP-RELEASE-030 — 0.1.30 beta published, catalog update submitted
  (2026-12-19).** Exact-head `29df750` CI, stock-JAR Java 8 compile, Java/Python
  tests and deterministic package pass. GitHub prerelease assets were
  independently downloaded and SHA-256 verified. SageTV plugin catalog PR143
  changes only the version, ZIP URL and MD5; its validation passes. Upstream
  merge and generated-catalog aggregation passed. Development `.185`
  guide/manager evidence retains its exact scope; no normal playback or
  stock-Core change is implied.

- [x] **MCP-GUIDE-REFRESH-001 — bounded public-API guide refresh, 2026-12-17.**
  Exact advertised lineup, fresh checkpoint, unique request ID, idle guard
  and confirmation are required. The bridge temporarily toggles one
  channel's viewability, restores it, and invokes stock
  `RemoveUnusedLineups`; it does not expose arbitrary Sage expressions or
  claim asynchronous import success from command acceptance. The first
  implementation without `RemoveUnusedLineups` was observed not to import.
  The corrected development build was installed through SageTV's plugin
  manager on isolated stock `.185`, and the resulting XMLTV log independently
  reported 1/1 successful feed imports and 107 logo files. The WSL logo DNS
  issue needed a test-lab IPv4 JVM setting; the next unforced daily run
  remains parent STOCK-020 work. Stock-JAR Java/Python/package suite passed,
  and installed stock protected hashes passed 20/20. Evidence:
  `workspace/sagetvopen-sagetv-server-java11-gpu/output/results/STOCK-020/AMD185_GUIDE_LIVE_FINAL_20261217.md`.

- [x] **MCP-AMD185-CAPTURE-001 — named public capture-inventory diagnostic
  (2026-12-17).** `setup.capture_input` now names the exact missing stock API
  instead of a generic bounded-inventory error. Stock-JAR Java and 25 Python
  tests pass; development `0.1.29.20261217.1` was installed via SageTV's
  manager on isolated stock `.185`. The self-update stopped its old listener,
  so the authorized single container bootstrap recorded immediate activity
  UNKNOWN, then verified the loaded version and stock protected files 20/20.
  The missing API was `GetLocalMarketsFromEPGServer`; installing/enabling the
  optional XMLTV plugin restored `XMLTV Lineup`. Capture inputs still read
  empty, so no genuine live/growing gate is claimed. Evidence: stock owner
  `output/results/STOCK-020/AMD185_WEB_CAPTION_20261217.md`.

- [x] **MCP-INTEL185-PROFILES-001** — bounded controls complete2026-12-14.
  Parent STOCK-020 remains failed/open. Stock-JAR Java and25 Python tests pass;
  private normal-manager0.1.29.20261214.2 loaded on isolated185. UHD/A53 CAS,
  readback/restoration and Arc default-false readback pass; both profile CAS
  negative/platform guards are covered by unit tests. Missing self-update
  inventory recorded UNKNOWN under the standing bootstrap exception. No
  arbitrary setting/API controls or normal-playback MCP dependency. Evidence:
  stock owner output/results/STOCK-020/handoff-20261214/RESULT.md.

- [x] **MCP-GPU-DEVICE-001 - Typed Linux render-node commissioning** (2026-12-08).
  Normal-manager29/JAR87a332b2 and FFmpeg41/JAR23e5ec50 load on stock225.
  Independent idle, canonical128->129 and129->128->129 CAS/readback pass;
  invalid path/unconfirmed/Windows refuse400 and stale expected value refuses
  without mutation. Twelve Java/24 Python/stock-package checks pass; original
  stock20 and retained installed-release20 unchanged. Known self-update stops
  old listener: persist original job, inspect staged rename/JAR hash, authorized
  dedicated225 bootstrap with UI UNKNOWN, never replay install. Final129 is
  RX5500, not onboard128. See artifacts/results/MCP-GPU-DEVICE-001/RESULT.md.
  No arbitrary API/INI/filesystem proxy, Core change or playback MCP dependency.

- [x] **MCP-HW-001 - Bounded asynchronous installed-plugin hardware diagnostic**
  (2026-12-06, parent STOCK-011/MIM-WSL-001). Original acceptance: fixed public
  FFmpeg Hardware Test, exact version/confirm/request ID, independent idle,
  opaque async job/no replay and no shell/API/path proxy. Stock-JAR12Java/
 23Python/package PASS; manager1600/JAR51ec2f80 and protected20 verified.
  Actual baseline/overlay diagnostics and duplicate-same-job polling pass;
  physical unconfirmed/stale/unknown refusals and final0/0/0 verify. A completed
  diagnostic honestly reports failing VAAPI stages; parent hardware proof stays
  separate. No Core175232/Pro/publication or normal-playback dependency.
  Exact hashes/authority/limits: artifacts/results/MCP-HW-001/RESULT.md.

- [x] **MCP-SETUP-001 - Screenshot-free stock server commissioning**
  (2026-12-06, parent STOCK-011). Original acceptance: public XMLTV Save,
  writable recording storage and discovered capture-lineup configure/release,
  with confirmation/checkpoint/independent idle/readback and no generic proxy.
  User follow-up adds bounded current guide, opaque owned recording custody
  and fixed typed hardware CAS. Stock-JAR11Java/22Python/package PASS; normal
  manager1500/JAR160ba793 loaded on stock226,20protected files unchanged.
  Actual107-channel guide/recording70214 start-stop, backendauto→nvenc→auto,
  busy/unconfirmed/unknown/stale refusals and tuner release pass. Final0/0/0,
  backendauto; saved guide/storage intentionally remain. Self-update bootstrap
  records UNKNOWN immediate MCP UI state and no install replay. No175/232,
  publication, Core change or normal-playback dependency. Compact scope and
  corrected harness observations: artifacts/results/MCP-SETUP-001/RESULT.md.

- [x] **MCP-AUDIO-002 - TS hook commissioning for audio-only opt-in.**
  AUDIO-008/VCE-028 dependency: accept either supported enabled source-audio or
  restart feature, retaining plugin enable, exact UI, confirmation/CAS and
  third-party guards. Stock-JAR9Java/18Python and actual Non-Pro audio-only
  opt-in/source switching/disabled fallback/restoration pass. Runtime131032/
  JAR7cd12db0 normal-manager installed,20stock protected. Self-update bootstrap
  immediate activity stays UNKNOWN under standing232 authority, no installer
  replay; final independent activity0. No normal-playback dependency, Pro175 or
  publication change. See artifacts/results/MCP-AUDIO-002/RESULT.md.

- [x] **MCP-AUDIO-001 - Bounded optional Push-audio commissioning setting.**
  Fixed video.audio_selection Boolean CAS/readback preserves confirmation,
  target and old/missing refusal; ui.state exposes bounded public audio labels/
  current language without guessed ambiguous ordinals or generic API proxy.
 9Java/18Python tests pass against verified stock Jar.081800/JAR595868dd
  normal manager and recorded missing-bridge bootstrap verify protected20;
  immediate bootstrap activity remains UNKNOWN, never idle proof. Actual
  Non-Pro AUDIO-008 enable/select/seek/new-source/disable/readback/restoration
  pass. No normal-playback dependency. Details in sibling Android
  artifacts/results/AUDIO-008/QUALIFICATION.json.

- [x] **MCP-PLUGIN-INSTALL-002 (2026-12-01 UTC).** WEB-134 installed its Web WAR
  but MCP26 incorrectly required enabled state for Standard with no Java class.
  Public CanPluginBeDisabled now gates activation; file-only enabledReadback
  stays false, not false enabled or install failure. Toggleable Java/STVI
  checks remain. Eight Java/eighteen Python/stock-JAR/package pass; manager
  runtime27/JAR3bf54893 and actual file-only Web install job complete on stock232.
  Self-upgrade bridge stopped before terminal poll; no uncertain install replay,
  standing232 bootstrap pre-activity UNKNOWN recorded, stock20 unchanged/final0.
  Previously applied Web state independently inspected before a separate known-
  state idempotent qualification under27. No175/Core/publication change.

- [x] **MCP-PLUGIN-INSTALL-001 (2026-11-28 UTC).** User requests all compatible
  local/repository plugins. General public-API catalog/inspect and asynchronous
  install/status support all six types, exact metadata/version/confirmation,
  independent activity guards, isolated STVI activation and duplicate-job
  protection; no filesystem/installed-registry bypass or implicit restart.
  Eight stock-JAR Java/eighteen Python/source/package gates pass. Actual358-entry
  catalog exposed/fixed space-containing IDs. Normal manager26/JAR942fadf8 is
  loaded on stock232;25->26 self-update, local FFmpeg36 and repository commons-io
 2.5 installations/readbacks pass directly through MCP without UI navigation.
  Both ordinary installs report restart_required, not loaded-code success;
  separately guarded restarts/readbacks pass. Actual bad confirmation/version/
  checkpoint and pending-restart refusals pass. One transient HTTP connection
  timeout recovers the same existing job without replay; no root-cause claim.
 20 protected stock files unchanged, final0/0/0 activity, original runtime site
  false restored. MCP self-update pre-restart activity remains UNKNOWN under
  standing232 bootstrap authority; later restarts have fresh idle proof. No
  Pro/175/185/publication or all-third-party runtime certification. Local means
  administrator-registered normal XML/ZIP catalog, not raw JAR seeding. Compact
  artifacts/results/MCP-PLUGIN-INSTALL-001/RESULT.md and VALIDATION.json;
  raw retirement preserves original relative paths in root deleteme.

- [x] **MCP-DIAG-PAIR-001 (VCE-025/Android DIAG-016,2026-11-27).**
  Add only diagnostics.server_capture Boolean to existing bounded authenticated
  companion CAS/confirm/readback; stock compile/seven Java/fifteen Python/source/
  package PASS. Normal manager24/e9d28efb loaded on stock175 after new explicitly
  authorized active restart: pre1recording/1UI, immediate UNKNOWN after bridge
  self-update,26 protected hashes identical. Actual capture false->true readback
  and exact unconfirmed400/stale-CAS500 error refusals preserve true. The500 is
  the existing checked-state error mapping, not an accepted write or JVM crash.
  Actual Pro paired evidence is qualified by VCE-025/DIAG-016. No Core/normal
  playback dependency/publication; approval remains false. Compact result in
  artifacts/results/MCP-DIAG-PAIR-001/RESULT.md.

- [x] **PUBLISH-001 MCP preparation (2026-11-26).** User authorizes0.1.23
  beta publication. Enable its explicit approval marker; stock-JAR Java8
  build/seven Java/fifteen Python/source/package checks pass. Package remains
  c2f89e0a MD5, matching the qualified implementation. Normal playback never
  requires MCP. Serial repository CI/public asset verification precede catalog.

- [x] **MCP-ADAPT-TEST-001 (parent FFmpeg ADAPT-001;2026-11-25).** Fixed
  authenticated status/override/clear through public FFmpeg config only. Exact
  session/revision, confirmation, startup range,15..300s lease and existing
  rate/frame-ACK/budget guards; no global bitrate/INI/process/Core changes.
  Stock-JAR Java8/seven Java/fifteen Python/source/package pass; actual manager23
  on stock232/20protected hashes. Actual WebKit QSV same-encoder2000/2500 targets
  measure2012.592/2494.724kbps; Chromium independently measures both targets,
  with focused transport/cleanup harness checks separately recorded. Non-Pro
  AFTMM/Media3 VAAPI handoff2000/2500/presented/clear and139prefs/power/zero owned
  sessions/idle restoration pass. Accepted/observed/measured are distinct.
  Immediate MCP self-update restart activity UNKNOWN under standing232 bootstrap
  exception, not idle proof. No normal playback MCP dependency, publication,
  physical-phone/WAN or all-platform claim. Compact results/MCP-ADAPT-TEST-001.

- [x] **MCP-RATE-TEST-001 (parent FFmpeg RATE-TEST-001; 2026-11-24).**
  Fixed authenticated plugin.bitrate_test / sage_bitrate_test invoke only the
  installed provider's public settings action/status; confirmation required.
  Seven Java/fourteen Python allowlist/confirmation/refusal tests and stock-JAR
  build/package pass. Normal manager installed 0.1.22 on stock232; actual start
  at1795485523825 and readback report PASS after67.548s, while a later active
  playback invocation is refused. No arbitrary settings/classes/commands/paths
  and no playback dependency. Detailed measured output and scope:
  `../opensagetv-vibe-FFmpeg-Plugin/artifacts/results/RATE-TEST-001/RESULT.md`.

- [x] **MCP-THREADS-001 (parent WEB-049;2026-11-16).** Java8/stock-JAR seven
  Java/thirteen Python tests, source/build/package pass. Normal manager loads
  0.1.21 on unchanged stock232; runtime health21 and exact JAR e7b47855af0f24cf
  verified. Idle snapshot59threads and during-phone snapshot83threads, neither
  truncated; limits128threads/24frames/192characters, redaction/routing/failure
  contracts pass. Actual EventRouter/UIManager wait and ActiveRender legacy
  IMDb lookup identify owning SAGEMC-ART-001 follow-up. Before self-update idle
  independently verified; pre-restart activity UNKNOWN because bridge stops
  during its own upgrade, using standing232 bootstrap authority, not idle proof.
  Post-restart actual0/0/0 activity, expectedIP/health and20protected hashes pass.
  No Core change, normal playback dependency, publication or175/185 mutation.


- [x] **MCP-DVD-BOOKMARK-001 (parent WEB-055;2026-11-15).** Candidate20 adds
  only fixed connected-UI read-only presence/digest/numeric title/time; no disc
  path, arbitrary property, writes or restoration proxy.7stock-JAR Java/
 12Python tests pass, normal manager20/JAR9ed434f7 loads on unchanged stock232.
  Actual browser tests prove initial absence, saved title/time and clear back
  to absence; borrowed options/hooks restore. Self-update restart pre-activity
  explicitly UNKNOWN under standing232 bootstrap authority; post-guard0/0/0
  and20stock hashes pass. Compact results/MCP-DVD-BOOKMARK-001/RESULT.md.
  No production dependency, publication or Windows claim.

- [x] **MCP-TIMESCROLL-001 (2026-11-10).** Former queue-only gate now physically
  qualifies stock232/Non-Pro with manager19. Fix invalid friendly SageCommand
  labels to stock internal ff/rew/ch_up/ch_down; real stock UserEvent tests
  validate every existing allowlist mapping. Cursor holds122683ms, commit
  reaches275343ms, Play cancellation ends278495ms without second150s jump.
  HDMI burned278712ms/STV4:38 confirms actual post-commit picture. SevenJava/
  elevenPython PASS. No production keys/Core change. Compact
  artifacts/results/MCP-TIMESCROLL-001/RESULT.md supersedes old queue-only
  observations; raw corrected evidence retires recoverably. Windows deferred.
- [x] **MCP-DVD-MENU-001 (parent VCE-022/STOCKDVD-003; 2026-11-10).** Fixed
  default-off dvd.client_controls Boolean only; real manager18/19 CAS/stale
  refusal and originalfalse readback PASS. Nine server options restored with
  fresh0activity/protected hashes/no child. No normal playback MCP dependency.
  Shared136 Android prefs/awake/bookmark restoration subsequently completes in
  VCE-022/STOCKDVD-003/revision465; no repeated command gate was needed.

- [x] **MCP-STOCK-MITIGATION-001 (2026-11-10; VCE-018/019/020).** Fixed
  video.state_bridge Boolean/CAS, exact connected-UI owned DVD save/resume/
  beginning/clear and allowlisted imported descriptive metadata_get/review.
  Preview does not write metadata; confirmed expected-value edit and stock
  readback restore original generated fixture. No arbitrary config/API/path.
  Actual manager17 stock232 Native/Copy/full_gpu intent, refusal/Disable and
  metadata gates pass;7Java/11Python/validate/package pass. Original136prefs,
  hooks/options/metadata/power restored,0activity/protected hashes/no child.
  Self-update bootstrap activity correctly UNKNOWN, not idle proof. Windows
  deferred; no175/Pro/Core/publication or normal runtime MCP requirement.

- [x] **MCP-DVD-PREVIEW-001 (2026-11-10; VCE-017).** Only dvd.skip_previews
  Boolean/CAS/readback added. Real manager0.1.14,7Java/11Python/package/validate,
  actual option false/true/false and stock232 preview policy/fallback gates pass.
  Original hook/options restored; no private Core or production dependency.

- [x] **MCP-CAPTION-HOOK-001 (2026-11-10; VCE-016).** Stable ID retained, but
  experimental caption player-hook controls removed after public API audit.
  Only video.caption_bridge Boolean/CAS/readback; real manager13/14 and actual
  CEA/Teletext/DVB/Disable/local fallback tests pass. No MiniPlayer/FastLoad
  modification. Original false restored; production bridge does not use MCP.

- [x] **MCP-COMPANION-TS-001 (2026-11-10; VCE-013/VCE-015).** Fixed TS Boolean
  and exact one-UI known/blank-class CAS controls qualify on stock232. Stock/
  enabled/Off/Standard Disable/restore near-zero seeks pass; other-UI/third-party/
  missing-version guards and public-JAR tests pass. Original blank hook/false
  option restored. Original175/Pro field reproduction remains the parent's
  deferred confirmation, not evidence supplied by this Linux commissioning.

- [x] **MCP-DVD-ANGLE-001 - Bounded angle evidence (2026-11-10; VCE-014).**
  Actual manager0.1.11 on stock232,7Java/11Python/package/validate PASS.
  Fixed public213 plus exact stock title/chapter/angle/count readbacks verify
  real generated red/green/blue branches2->3->1, not enqueue/angle count alone.
  Flattened RAYA/SOUL missing branches refuse safely. No private Core access
  or production MCP dependency. Full evidence Extension results/VCE-014/RESULT.md;
  exact original settings/power restored,0activity/protected hashes/no child.

- [x] **MCP-DVD-LIFECYCLE-001 - Bounded Linux migration failure controls
  (2026-11-10; parent VCE-003).** Real manager0.1.10/78bf1b3d on official stock232;
  seven Java/ten Python tests pass. Exact isolated UI/fresh recording guard,
  confirm/expected state and fixed Standard IDs; actual provider child session4
  terminated via public plugin API only, no arbitrary PID/command/URL. Standard
  Disable/re-enable and child-failure Native A/V/HDMI pass. Original Standard
  states, hook/options/136prefs/power restored, final0recordings/UIs/clients,
  stock protected hashes/no orphan PASS. Compact Extension VCE-003 report;
  Windows DEFERRED, not a physical pass. Normal playback independent of MCP.

- [x] **MCP-DVD-OWNED-001 - Bounded owned-DVD commissioning (2026-11-10;
  parent VCE-003).** Installed0.1.8/aa15bc5d through actual stock232 manager;
  six Java/ten Python stock-JAR tests pass. Exact UI444556303031 configuration,
  native/copy/transcode CAS and fixed owned-hook selection/readback exercised.
  Original blank hook, enabledfalse, owned_navigationfalse, skip_menusfalse,
  modNative and tracefalse restored/read back; client136prefs/power restored,
  final authoritative0recordings/UIs/clients. No arbitrary class/API boundary
  or normal playback dependency. Parent DVD/Windows parity remains open;
  this closes only the bounded commissioning control, not its runtime parent.

- [x] **SAGEMC-PLUGIN-001 dependency (2026-10-21):** Reviewed commissioner
  permits only fixed opensagetv-vibe-sagemc/STV, exact version/confirmation and
  independently idle recording/UI/client arrays for global stock InstallPlugin.
  No arbitrary API/path, UI rebinding, passive enable or implicit restart;
  installed readback and public incompatibility reason are explicit. Stock-JAR
  Java8/six Java/ten Python and actual isolated stock STV install/repeated-refresh
  guards pass. Development candidate a0072243... deployed only232; actual0.1.0
  install/guarded restart/2648-file readback pass, Core7d9a60b6 unchanged.
  No new release/tag/catalog submission or normal SageMC runtime dependency.

- 2026-10-16 post-publication catalog check:PR129 is MERGED at3f910892;
  generated regular/Beta feeds still have no MCP entry. No pending review,
  live availability claim, runtime/version change or package replacement.

- [x] **MCP-RELEASE-016 -0.1.6 published and catalog submitted.**
  User-approved qualified diagnostic/selected-UI control update: stock-JAR
  Java8/sixJava/tenPython/source/package and exact-source CI38911062248 pass.
  Release source7734a58, four independent public downloads match GitHub/
  canonical hashes; ZIP8c36a69f/MD5e8810319 exactly matches catalogPR129 leaf.
  PR129 is OPEN/MERGEABLE/no registered checks, not merged/live availability.
  Immutable0.1.5 unchanged; new0.1.6 remains pinned to its tested runtime source.
  This follow-up changes tracking docs only. Independent Time Scroll remains
  open; no extra stock install/restart or unrelated matrix rerun. Evidence:
  `artifacts/results/MCP-RELEASE-016/publication.json`.

- 2026-10-16 pre-commit release review: completed checkoffs remain only in this
  ledger; user authorizes MCP-RELEASE-016, affected contracts/package pass.
  No unrelated physical matrix or stock server/Core change is required by the
  version-only final packaging. Workspace publication order reviewed374.

- [x] **MCP-PLUGIN-COMMISSION-002 - Correct STVI UI-scoped activation
  (2026-10-16; parent Android ONN-003).** Global EnablePlugin can acknowledge
  without a UIManager and global IsPluginEnabled returns false for STVIs.
  Compatibility/enable/readback now use the exact selected UI; require true
  after STV reload. Passive Library dependencies have no activation lifecycle.
  Stock-JAR Java8/six Java/ten Python tests pass, including ineffective-enable
  rejection and passive-Library coverage. Final232 bridge8a866bb7 actual
  AutoAspect installation/reload returns OK/enabledtrue/activationRequiredtrue;
  guarded plugin-only restart preserves Core/FFmpeg hashes. Actual runtime
  scope is232; no new stock175/185 physical claim, Core patch or release.
  Android136prefs/power restored; OSD defect remains open after non-reproduction.
  Compact evidence: `artifacts/results/MCP-PLUGIN-COMMISSION-002/RESULT.md`.

- [x] **MCP-PLUGIN-COMMISSION-001 - Bounded AutoAspect compatibility-gate
  commissioning.** Added direct bridge actions for only reviewed plugin IDs
  `AutoAspect` and `nielm_autoaspect`. Availability may refresh the stock
  repository; installation requires an exact available version, known UI
  context, compatibility, and `confirm=true`, and accepts no caller URL, path,
  class, API name or arbitrary ID. STVI activation follows SageTV's stock
  enable-then-current-STV-reload order. Its original global false readback was
  misdiagnosed as unreliable; MCP-PLUGIN-COMMISSION-002 corrects that API scope
  and requires selected-UI activation. Library dependencies are passive.
  Java8, focused commissioner and all
  existing Java/Python tests pass. On `.232`, official AutoAspect1.3.4 and
  nielm_autoaspect1.3.1 installed/imported, server logs proved activation, and
  protected Sage.jar/root FFmpeg remained unchanged. This is bounded test
  commissioning, not arbitrary plugin management or a normal playback
  dependency.

- [x] **MCP-DIAGNOSTICS-001 - Companion receiver opt-in commissioning.**
  Original acceptance/dependency of VCE-011/012 and Android DIAG-002: extend
  existing confirmed expected-value/readback Boolean controls with only
  diagnostics.enabled; refuse unknown/missing/disabled plugins and arbitrary
  non-Boolean/path/port settings; verify stockLinux/Windows restoration. This
  is test control, not a runtime upload dependency or published0.1.5 update.
  Five stock-JAR Java/10Python contracts pass; same71befa1d source candidate
  physically restoresfalse/true/false on earlier stockWindows185 and now
  stockLinux175. Protected Core unchanged, actual receiver capability on175
  verified and originalOff restored. Companion compact175-diagnostic-update
  and previous Windows partial report preserve distinct physical scope.
  Qualified control only, no full client upload/DVD/release claim. Immutable
  published0.1.5c1383fbf unchanged; any new release must be separately versioned.

- [x] **MCP-DIAGNOSTICS-001232 bootstrap/control sub-gate (2026-10-10).**
  Explicit one-time UNKNOWN-recording bootstrap approved/consumed once;
 71befa1d health0.1.5/expected232IP/post-activityidle, Core/FFmpeg unchanged,
  prior6fff42f0 verified rollback retained. Actual diagnostics.enabled false/
  true/false API readback and restoration supports VCE-011232 uploads. Values
  are documented Boolean strings. No published0.1.5 rewrite, no Core patch,
  and232 is not the still-open stockLinux commissioning requirement.

- [x] **MCP-RELEASE-015 - Publish qualified 0.1.5 commissioning dependency.**
  User requests completion of Client Extension release and permits bounded
  dependency plugin fixes. Select affected Java8/stock-JAR, Java/Python guards,
  source/package/identity gates; complete installer/lookup physical acceptance
  and recording-aware activity proof before claiming readiness. Then update
  task ledger/source manifest immediately before commit, require exact-HEAD
  green CI, publish immutable assets with bullet notes, independently verify
  public SHA256/catalog MD5 and submit the matching catalog update. Local
  source edits/Windows deployment are not themselves publication.
  GitHub publication sub-gate now passes at8bb3cff with four independently
  digest/hash-verified assets and immutablev0.1.5 tag. Remaining acceptance:
  main submits matching catalog XML/MD5 and records its actual PR status;
  do not equate submission with upstream approval/live availability.
  Earlier PR127 is MERGED;0.1.5 requires a new branch/PR, not editing that
  merged publication branch. Main may combine the first qualified extension.
  Pre-commit catalog review2026-10-09: fresh upstream master branch
  update-core-mcp-015-20261009 changes only the Core MCP leaf's version/URL/MD5.
  XML equals the qualified canonical package; fresh public ZIP verifies SHA256
  e56e2d34 and MD5e6d70dc8. Shared verify-release passes exacttag8bb3cff/four
  assets. No generated aggregates/other plugins changed. Submission pending;
  completed tasks remain only in the ledger and workspace order was reviewed.
  Closure2026-10-09: matching catalog PR128 submitted/open/mergeable at
  commit388a081f6bfde8f1ff2c8724a849138a2bccbf6c, one leaf/three lines only.
  Postflight CLEAN; target catalog repository registers no check runs, not
  falsely reported as CI green. Qualified source8bb has green CI, four verified
  immutable assets and fresh public ZIP matching canonical XML/SHA256/MD5.
  Upstream merge/aggregate availability stays the workspace catalog task.
  As observed today, regular aggregate still carries FFmpeg0.1.2 and no MCP;
  leaf acceptance/public GitHub release does not imply plugin-manager availability.
  Compact results/MCP-RELEASE-015/catalog-submission.json.

- [x] **MCP-RELEASE-015 / GitHub publication sub-gate (2026-10-09).** Parent
  release task retains its catalog acceptance above. Source8bb3cff44b5eca18c7869f298705e2db7b8b4c37
  passes required exact-HEAD CI run37960685171 and shared release gate.
  Beta v0.1.5 publishes4 assets with bullet notes; independent downloads match
  every GitHub digest/local package/SHA256SUMS. Catalog MD5
  e6d70dc8a8f374de6dbbd4e52cd4fc68 matches ZIPe56e2d34; JARc1383fbf contains
  only own Java8 classes. Stock physical control proof remains scoped in the
  completed dependency entries; no server/device modification by publication.
  Canonical output/packages retained; completed download/helper staging retires
  to rootdeleteme after compact publication-verification.json is recorded.
  No catalog write yet and no tag/runtime rewrite in documentation follow-up.

- [x] **MCP-COMPANION-INSTALL-001 - Fresh companion installation on stock Core
  (2026-10-09).** Original acceptance/parent VCE-002/004/005/006: fixed
  companion ID; supported GetAvailablePluginForID/InstallPlugin/EnablePlugin;
  numeric expected-version, Standard/compatibility and confirmation guards;
  independently idle recording/UI/client status; separate availability/status
  and explicit repository refresh; no caller URL/path/class/alternate ID or
  raw registry/property edits; exact OK/RESTART and installed metadata; no
  automatic restart. Candidate0.1.5 JAR SHA256
  c1383fbfb7c64ecb97197643f3de74f054d648473557d979496da815808b4b2c
  passes stock-JAR JDK11/Java8, all5 Java contracts and10 Python tests. Actual
  public installation on stock Windows185 and Linux175 returns OK, installed
  version0.1.0/enabledtrue; current extension JARaa1a5d44 independently verified.
  No installer restart. Both authenticated bridges reject missing confirmation
  HTTP400, changed numeric version HTTP500 with exact checkpoint error and
  malformed numeric version HTTP400. Busy/unknown/wrong-type/third-party and
  RESTART-defer remain unit proof, not physical old-device claims. Linux Dev.d
  timestamp versions caused strict status refusal/stock notification parsing;
  the reviewed descriptor was retired recoverably and repaired via normal
  numeric catalog/public installation, never Core/registry editing. The real
  refresh error was reported; subsequent read-only availability independently
  verified0.1.0 before install. Original Linuxtrue/false/false/true and Windows
  false options restored with readback. Parent playback acceptance is VCE-005,
  not this installer gate. Compact evidence:
  artifacts/results/MCP-RELEASE-015/controls-qualification.json.
- [x] **MCP-EXACT-PATH-001 - Cold indexed-file lookup qualification
  (2026-10-09).** Original acceptance/parent VCE Windows startup: literal stock
  GetMediaFileForFilePath first, canonical spelling, verified DVD VIDEO_TS
  alias and existing canonical-segment fallback; blocked unrelated-library,
  exact/canonical hit, DVD/non-DVD alias and invalid-path guards; record actual
  Windows/Linux results without admitting unindexed files or claiming a broad
  matrix. Same candidate0.1.5 stock-JAR contracts pass. Actual DVD parent and
  VIDEO_TS resolve the same indexed object: Linux MediaFile65513423 in
  0.015-0.031s; Windows MediaFile294 in0.031-0.078s. Previous Windows cold
  lookup timed out at15s. These are measured lookup results, not a guarantee
  of every file's playback startup. Both stock Sage.jar hashes unchanged;
  no unindexed files admitted. Compact evidence: the controls qualification
  report above; exact source revision is preserved by the release commit.
- [x] **MCP-ACTIVITY-001 - Recording-aware restart preflight (2026-10-09).**
  Original acceptance: zero UI clients did not prove idle (earlier175 had3
  recordings); public GetCurrentlyRecordingMediaFiles/GetUIContextNames/
  GetConnectedClients, read-only sage_server_activity selected-server routing,
  fail-closed null/error handling and authenticated deployment count/readback.
  Earlier helper refused the active recordings before replacement, with no
  recordings stopped. Candidate0.1.5 now returns actual authenticated idle
  counts on stock Linux175 and Windows185; connected Windows UI produces
  uiContextCount1 and safeToRestartfalse. Unknown earlier bootstrap status was
  explicitly reported and separately approved, never classified as idle.
  All5 Java/10 Python contracts pass; stock Sage.jar unchanged on both and
  Linux rootFFmpeg ff4289cd unchanged. This observation grants no restart
  authority or reservation: recheck immediately before any approved restart.
  Compact evidence: artifacts/results/MCP-RELEASE-015/controls-qualification.json.
- 2026-10-09 pre-commit qualification review: moved the three completed
  control dependencies into this ledger, preserving IDs/parent acceptance and
  measured evidence. Active MCP-RELEASE-015 publication and independent
  MCP-TIMESCROLL-001 remain unchecked. Main owns root suggested order/cleanup;
  qualified controls are not a published0.1.5 release or full DVD parity.

- 2026-10-09 release-preparation review: added MCP-COMPANION-INSTALL-001,
  MCP-EXACT-PATH-001 and MCP-RELEASE-015 as bounded VCE dependencies. No active
  physical gate is checked off by source/adapter tests; main owns workspace
  suggested-order update and physical results. All existing completion
  history and immutable0.1.4 evidence remain intact.

- [x] **PLUGIN-RELEASE-001 / original0.1.4 publication acceptance.** User
  approval received2026-10-09; nonblocking ordinary Watch, synchronized Java/
  Python metadata, stock-JAR Java8/JDK11 linkage, three Java/five Python suites,
  source/package validation pass. Released at c71792407c18c74248b1f080c70a563ada80fac0
  with green CI and4 independently downloaded/digest-verified public assets.
  JAR ZIP3934a21b and MD5 2fef6e12bbdca3ca3a8068dcbad82165 match submitted
  catalog PR127 OPEN/MERGEABLE, not merged/live availability. server.activity
  physical commissioning remains MCP-ACTIVITY-001; independent Time Scroll
  deployment requirement preserved as MCP-TIMESCROLL-001. No normal playback
  MCP dependency/server installation/restart. Documentation-only follow-up
  keeps tag/runtime fixed; compact workspace PLUGIN-RELEASE-001 evidence.

- 2026-10-09 pre-commit publication review: user approval received; JDK11
  stock-JAR Java8/three Java suites/five Python contracts/source/package gates
  pass. server.activity physical commissioning stays unchecked. Publication
  pending public verification/catalog PR; active checkoffs remain unchecked,
  workspace PLUGIN-RELEASE-001 priority reviewed, Android order306 unchanged.

- 2026-10-08 pre-commit source-sync review: stock-JAR Java8, three Java suites,
  five adapter/transport tests and source validation pass. Bounded companion/
  caption controls stay qualified in their scope; MCP-ACTIVITY-001 deployment
  remains open and recordings were not interrupted. Ledger-only completed
  entries; workspace order305. Source update is not a plugin binary release.

- [x] **MCP-COMPANION-001 bounded-control closure (2026-10-08).**
  Candidatebe765e9a installed stock175 during authorized window with zero
  clients, rollback and unchanged stock Core/root FFmpeg. Stock Java8/linkage,
  Java scope/caption/companion contracts and3 adapters/validation pass.
  Real option/hook write/readback and exact effective restoration pass on
  non-Pro25 (APK381ae608 independently read).113 prefs/power/Dev exit restored,
  four original plugin values restored, UI hook blank and contexts empty.
  Five actual HTTP negative guards reject exact expected reasons/statuses,
  with no value changes; caption listener remainsfalse. Third-party and old/
  disabled/missing-option refusal are local unit proof, not legacy hardware.
  Compact artifacts/results/MCP-COMPANION-001/qualification.json.
  Parent VCE-002 remains open for physical recovery/fallback. The later matched
  stock test corrected the root-only Stop/restart oracle; no demonstrated
  Stop/restart product defect remains. This is control commissioning, not DVD/Windows/malformed/
  publication approval. Original acceptance below is retained for context.

- [x] **MCP-COMPANION-001 - Bounded stock companion gate control.** Dependency
  of VCE-002/004/005/007. Expose only the installed Client Extension's four
  non-secret Boolean options and known DVD adapter/blank property for one
  exact connected MiniClient. Require confirm/expected current value/readback,
  refuse third-party player replacement and unknown/disconnected contexts.
  No arbitrary settings/class proxy, Core patch or production MCP dependency.
  Prove stock Java8/unit contracts, install within authorized175 restart
  window, physically checkpoint/restore exact UI/plugin settings and then run
  focused companion restart/fallback controls. Keep Windows/malformed-disc
  prerequisites honest; publication remains separate.

- [x] **MCP-PLUGIN-CONFIG-001 - Bounded FFmpeg caption-listener test control.**
  Parent Android TABLET-MIM-001 / FFmpeg MIM-DIRECT-005. Typed installed enabled
  plugin, fixed non-secret caption_side_channel.enabled Boolean only, confirm/
  expected-value/readback guards pass stock-JAR Java8 contracts and3 adapter
  tests. Candidate6fff42f0 installed175/232 with unchanged Core/root FFmpeg.
  Authenticated175 false/true/false proof passed; borrowedtrue for parent gates
  is now restoredfalse with readback after zero owned sessions. No arbitrary
  API/settings/INI write or normal playback MCP dependency. Publication remains
  a separate approved-release gate; Time Scroll physical proof is not implied.

- [x] Installed unreleased Core MCP v0.1.4 on stock-Core Windows `.185`,
  verified `/health`, unchanged stock `Sage.jar`, retained rollback JAR, and
  non-Pro `.25` exact-path MIM Direct owned playback with advancing A/V.
  The fixture import was added and removed through stock SageTV APIs; the
  copied file was deleted after the focused gate. Caption and intermittent
  seek findings remain in Android/FFmpeg MIMFIX-003, not Core deployment.


### Archived completed checklist items (2026-09-30)

These completed items were moved from active task sections immediately
before commit. Stable IDs, acceptance evidence, and source context are
preserved; active sections contain unchecked work only.

#### From `# Tasks`

- [x] Build the Standard plugin against stock SageTV.

- [x] Pass host unit, contract, package, and MCP adapter tests.

- [x] Install on stock `.175` without changing `Sage.jar`.

- [x] Prove authenticated capability, context, exact-path, watch, playback-state, seek, command, channel, caption, scan, and watched-state controls.

- [x] Integrate bridge-first discovery into Android commissioning MCP with Sagex/Web fallback.

- [x] Re-run required Android stock-server control tests on the non-Pro Fire TV.

- [x] Remove Core-only commissioning events 230-232 after proving their public bridge replacements.

- [x] Update the Core upstream/MCP evaluation with measured results and remaining gaps.

- [x] Prove public `Seek(long)` against server-owned DVD playback and record
  that no Core API correction is required for a stable title session.

- [x] Expose stock DVD menu/chapter/audio/subtitle Sage commands and read-only
  DVD/menu state for deterministic authored-disc commissioning.

- [x] Prepare and publish the source repository under the `opensagetv-vibe`
  organization with Vibe documentation, security, CI, and reproducibility
  contracts.

- [x] Publish the explicitly approved v0.1.2 GitHub prerelease and submit its
  verified package through the SageTV plugin catalog.
