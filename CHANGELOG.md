# Changelog

## 0.1.31 beta release candidate (2026-12-24)

- Add bounded `plugin.uninstall` and status polling through stock SageTV's
  `UninstallPlugin`, with confirmation, exact installed version, idle and
  dependent-plugin guards. The MCP bridge cannot remove itself.
- Preserve an in-flight or completed removal job for uncertain-request retry;
  after a genuine reinstall of the same version, allow a new removal job.
- Verify disposable stock-manager install/uninstall on Linux `.232` and native
  Windows `.185`; both correctly refuse FFmpeg removal while its STVI depends
  on it. Stock Core files remain unchanged. Normal playback does not depend
  on MCP.

## 0.1.30 beta release candidate (2026-12-19)

- Add bounded public-API guide refresh with exact lineup, checkpoint,
  confirmation and independent activity guards. A stock `.185` development
  install imported its configured feed and 107 logos after the correction.
- Report the precise missing capture-inventory API and expose only the fixed
  Linux Intel WSL profile controls already accepted by the Java bridge.
- Revalidate stock-JAR Java 8 compilation, Java/Python controls and the
  versioned plugin package. MCP remains optional for normal playback.

## 0.1.29 beta release preparation (2026-12-09)

- Publish bounded general plugin-manager, setup/guide/recording, hardware-test,
  source-audio and Linux render-node controls with explicit confirmations,
  checkpoints, activity guards and no ambiguous operation replay.
- Revalidated Java8 stock-JAR compile, Java/Python unit tests and packages.
  MCP stays optional for normal playback; no arbitrary Core/API/shell proxy.

## 0.1.29 development — bounded Linux render-node control

- Add only hardware.linux_render_device to the existing installed-plugin,
  Linux-only confirm/CAS/idle/readback setting route. Accept canonical DRM
  render128..255, reject traversal/arbitrary paths/Windows. No shell, generic
  INI access or automatic mutation retry. Physical stock225 proof is tracked
  by MCP-GPU-DEVICE-001: actual stock225 loaded29/FFmpeg41,128/129 CAS round-trip,
  stale/unconfirmed/invalid/Windows refusal and unchanged stock20 pass. Native
  GPU output/client qualification remains with the separate parent task.

## Unreleased0.1.28

- Add a fixed asynchronous installed-plugin Hardware Test with exact version,
  confirmation/request-ID/idle/one-job/no-replay and bounded result guards.
  Manager1600/JAR51ec2f80, stock-JAR12Java/23Python/package and actual diagnostic/
  duplicate/negative controls pass. MCP-HW-001 scoped complete; failing GPU
  stages remain failures, not inferred certification.

- Add bounded XMLTV, recording-directory and discovered capture-lineup MCP
  setup controls using supported public stock APIs. Confirmation, exact
  configuration checkpoints, independent idle guards and readback are required.
- Add bounded current guide, opaque owned current-recording custody and typed
  fixed hardware CAS controls. No arbitrary cancellation, INI/API/shell proxy
  or normal-playback dependency.
- Stock-JAR Java8 compatibility,11Java/22Python and packaging pass. Actual
  stock226 manager1500/JAR160ba793 verifies provider/storage/capture/guide,
  owned recording start-stop, hardware CAS/refusals/restoration and stock20.
  MCP-SETUP-001 scoped complete; parent GPU/client work remains, no publication.

## MCP-AUDIO-002 development (2026-12-02 UTC)

- Correct the existing TS-hook commissioning guard for an enabled source-audio
  option without requiring the unrelated restart feature. Old/missing options,
  exact UI, confirmation, expected state and third-party protections remain.
- Stock-JAR9Java/18Python and normal-manager131032 stock232 byte verification
  pass; actual Non-Pro audio-only consumer/disabled fallback/restoration and
  final stock232 activity0/protected20 pass. Scoped MCP-AUDIO-002 complete;
  Core remains unchanged, no Pro175 deployment or publication.

## MCP-AUDIO-001 development (2026-12-02 UTC)

- Add the fixed optional companion audio-selection Boolean checkpoint.
- Extend read-only ui.state with bounded public source audio labels/current
  language, including TS. Reject invalid/oversized and ambiguous ordinals.
  No generic API/property proxy, player mutation or normal-playback dependency.
- Stock-JAR9Java/18Python and runtime081800 public inventory/CAS/readback pass
  actual Non-Pro AUDIO-008 select/seek/new-source/disabled-fallback/restoration.
  The documented missing-bridge bootstrap preserves UNKNOWN immediate activity.

## 0.1.27 development - file-only activation reporting (2026-12-01 UTC)

- Consult public CanPluginBeDisabled before enable/readback. Standard plugins
  with no implementation class (such as Web WAR packages) install without
  falsely reporting failure; do not fabricate enabled=true. Java/STVI guards
  remain. Stock-JAR8Java/18Python and actual stock232 file-only job pass.
- Runtime27/JAR3bf54893 loaded through manager with protected stock20 unchanged;
  bootstrap UNKNOWN self-upgrade activity is recorded separately. No publication.

## 0.1.26 development - full stock catalog identifiers (2026-11-28 UTC)

- Actual stock catalog qualification found legitimate space-containing IDs
  (R5000 Tuning Mod and Comcast logo pack). Support these in catalog inspection,
  installation and MCP validation; retain control/path-character restrictions.
- Candidate25 is installed on stock232; qualify26 through its new direct
  installer, not another STV-navigation bootstrap. Qualification now passes:
  runtime26/JAR942fadf8, actual358-entry catalog, local FFmpeg/repository library
  install/status/duplicate/refusal/readback gates,20 protected hashes and final
  idle/original site policy. Eight Java/eighteen Python/source/package pass.
  No publication or all-third-party runtime certification.

## 0.1.25 development - general plugin commissioning (2026-11-28 UTC)

- Add authenticated catalog search/inspection and asynchronous install/status
  for any compatible repository or registered local-catalog plugin, all six
  stock types. Use only public SageTV plugin APIs; no installed-state writes.
- Require exact metadata checkpoint/version, confirmation and independent
  recording/client guards. Isolate STVI activation to its selected UI.
- Duplicate requests return the same job. Pending restart is reported rather
  than executed; package downloads no longer require a long blocking MCP call.
- No publication or normal playback MCP dependency.

## 0.1.24 development - paired diagnostic commissioning (2026-11-27)

- Allow only the fixed diagnostics.server_capture Boolean through existing
  companion configuration controls, preserving confirmation/CAS/readback and
  installed-plugin capability checks. No arbitrary settings or new endpoint.
- Normal client uploads and paired server capture do not require MCP.

## 0.1.23 release preparation - 2026-11-26

- Explicit user approval for the qualified bounded diagnostic/thread/plugin
  controls and exact-session adaptive-bitrate test tools below.
- Stock-JAR Java8, seven Java, fifteen Python, source and packaging checks pass;
  no stock Core replacement or normal-playback MCP dependency.

## 0.1.23 — development, unpublished

- Add fixed authenticated adaptive session status/override/clear through the
  FFmpeg plugin's public configuration API, with confirmation and revision
  checks. Provider enforces session limits, readiness, lease and replacement
  budget; no arbitrary settings, processes or normal-playback dependency.

## Unreleased0.1.21

- Add bounded manual public-JDK thread observation for native UI/seek diagnosis,
  without Core modification, shell, suspension or a playback dependency.

## Unreleased0.1.20

- Add a fixed read-only connected-UI DVD bookmark checkpoint for safe
  commissioning; return presence/digest/numeric title/time, never disc path.
  No arbitrary property key/value, writes, Core change or playback dependency.

## Unreleased0.1.19

- Fix friendly MCP command labels that stock SageCommand silently ignores:
  Skip Fwd/Bkwd and Channel Up/Down now use stable ff/rew/ch_up/ch_down names.
  Normalize the other already allowlisted names without widening controls;
  validate every mapping against the actual stock UserEvent binary.
- Stock232/Non-Pro cursor/commit/cancel and independent HDMI picture pass;
  seven Java/eleven Python checks pass. Fixed option readback/restoration passes;
  shared device preference/awake/bookmark restoration completes in revision465
  after ADB recovers. Windows deferred; no publication or production-key/Core changes.

## Unreleased0.1.18

- Add only dvd.client_controls Boolean commissioning with existing explicit
  confirmation, expected-value comparison, supported-setting and readback guards.
  Production Android DVD controls do not use MCP.

## Unreleased0.1.17

- Add fixed companion state-publication Boolean and explicit exact-UI owned
  DVD save/resume/beginning/clear commissioning, without changing selected UI.
- Add bounded imported descriptive inspection and reviewed edit with explicit
  confirmation/expected value and original config restoration. No arbitrary
  field, format/database, API, class, URL or path controls.
- Actual stock232/Non-Pro gates and exact settings/metadata restoration pass;
  stock-JAR7Java/11Python/packaging pass. Production playback never needs MCP.
  Windows remains deferred; no publication or Core mutation.

## Unreleased0.1.14

- Complete bounded Linux TS/caption/preview commissioning on stock232 with
  exact restoration. Manager-loaded0.1.14,7Java/11Python/package/validate and
  affected Non-Pro physical rows pass; no private Core or normal MCP dependency.

- Add only the fixed companion dvd.skip_previews Boolean to confirmation/CAS/
  readback commissioning. Missing older options remain explicit errors;
  production DVD playback never depends on the test bridge.

## Unreleased0.1.13

- Commission only the optional caption-bridge Boolean with confirmation/CAS/
  readback and unknown-option refusal. Public-API audit removed experimental
  caption player hooks before qualification; no player override or arbitrary
  API/property/class proxy. Physical stock232 commissioning is recorded in
  the completed0.1.14/VCE-016 qualification; Windows stays deferred.

## Unreleased0.1.11

- Add bounded public DVD Angle Change213 and exact stock title/chapter/angle/
  count readbacks. Real three-branch picture selection verifies the control on
  stock232; no private Core access or normal-playback dependency.

## Unreleased0.1.10

- Add fixed Extension/FFmpeg Standard lifecycle controls with confirmation,
  expected state/readback and exact one-UI/no-recordings isolation.
- Add exact active DVD-provider child-failure commissioning through supported
  plugin configuration API; no arbitrary plugins, PIDs, shell or filesystem.
- Seven Java/ten Python tests pass; stock232 actual provider Disable and real
  full-GPU child failure controls exercised. Normal playback never needs MCP.

## Unreleased0.1.8

- Add bounded owned-DVD option/mode and fixed-hook commissioning on stock Core.
  Six Java/ten Python checks and actual232 CAS/readback/restoration pass.
  MCP remains test-only; parent DVD/Windows runtime acceptance stays open.

## Unreleased0.1.7

- Bound TS restart companion commissioning to one new Boolean and the fixed
  per-UI TS adapter class/property. Preserve explicit confirmation, expected
  values, feature/option support, other clients and stock APIs.
- Extend stock-JAR tests for denied/disabled/missing/stale/other-UI cases.
  Physical stock-server gate is pending; no new release or Core modification.

- Unreleased2026-10-21 SAGEMC-PLUGIN-001: bounded fixed STV commissioning,
  installed readback and stock incompatibility diagnostics. Stock-JAR contracts,
  isolated stock fixture and232 full dev install pass. No new public release.

## Unreleased

## 0.1.6 - 2026-10-16

- Published immutable beta assets after exact-source green CI; all four public
  downloads independently match hashes. Matching catalogPR129 is submitted,
  pending upstream approval/aggregation. Later tracking docs change no runtime.

- Version the diagnostic commissioning and selected-UI STVI controls without
  changing published0.1.5 artifacts. Keep stock-JAR/Java8 compatibility and
  the authenticated bounded API; no normal playback dependency is introduced.

- Add bounded stock-API commissioning for only the reviewed `AutoAspect` and
  `nielm_autoaspect` compatibility fixtures. Require exact available version,
  compatible metadata, known UI context and explicit confirmation; accept no
  caller URL/path/class/API/arbitrary ID. Follow stock STVI enable/reload order
  in the selected UI and require its enabled readback. Global STVI calls can
  return a misleading success/false state because they have no UIManager.
  Passive Library dependencies require no activation. Java8 and all
  focused/existing tests pass; `.232` physical import/activation is proven with
  Sage.jar and root FFmpeg unchanged.

- Qualify the diagnostic receiver Boolean control on stock Linux175 and stock
  Windows185; retain default-Off restoration, expected-value/confirmation and
  stock Core compatibility. This does not rewrite published0.1.5 artifacts.

- Allow only the companion's diagnostics.enabled Boolean in existing
  confirmed/expected-value/readback test controls. Missing/disabled/old
  plugins and arbitrary ports/paths remain refused. Normal diagnostic uploads
  and web viewing do not require MCP. Stock-JAR contracts pass; Windows
  readback/restoration qualifies the control,232 commissioning remains.
  Published0.1.5 assets are unchanged.

## 0.1.5 - 2026-10-09

- Published the beta at exact source commit8bb3cff44b5eca18c7869f298705e2db7b8b4c37
  after green required checks. Four independent public downloads match GitHub
  digests and SHA256SUMS; catalog MD5e6d70dc8a8f374de6dbbd4e52cd4fc68 matches
  the JAR ZIP. Matching catalog update is submitted as PR128, open/mergeable;
  generated catalog availability still awaits upstream merge/regeneration.

- Resolve an already indexed exact path through stock `GetMediaFileForFilePath`
  before enumerating unrelated media. Preserve canonical spelling, verified
  DVD parent/`VIDEO_TS` aliases, existing segment-cache fallback and invalid-
  path guards. The cold-cache contract models a blocked unrelated library
  without claiming an unmeasured physical speedup.
- Add fixed-ID Client Extension availability, installed-status and confirmed
  installation controls through public SageTV plugin APIs. Require exact
  numeric version, Standard metadata, compatibility and fail-closed independent
  recording/UI/client idle checks. No URLs, arbitrary IDs, registry edits,
  stock Core changes or automatic restart are exposed.
- Expose strict `sage_companion_available`, `sage_companion_status` and
  `sage_companion_install` MCP tools. Only an explicit availability request
  refreshes the repository. Propagate installation failures and pending
  `RESTART` without interpreting either as loaded-runtime success.
- Qualify the control candidate against unmodified stock Linux/Windows:
  JDK11/Java8, all5 Java contracts and10 Python tests pass. Both actual public
  companion installations returnOK with numeric0.1.0/enabledtrue readback,
  no installer restart and three actual HTTP confirmation/version refusals.
  Restore borrowed options; Core/registry files remain untouched.
- Measure indexed DVD parent/VIDEO_TS lookup at0.015-0.031s on Linux and
  0.031-0.078s on Windows, where earlier cold lookup timed out15s. Read-only
  activity observes actual idle counts and an active Windows UI returns
  safeToRestartfalse. Do not infer generic startup or legacy hardware results.
- Repair timestamp-suffixed Linux development metadata through a reviewed
  numeric catalog/public reinstall, not Core or registry edits. The real
  refresh notification parse error is reported; independent availability
  verifies the intended version before install. Public hashes and exact-HEAD
  green CI now pass; catalog submission remains separate.

### Previously implemented commissioning controls

- Add fail-closed, read-only stock server.activity restart preflight. Zero
  UI clients alone is not idle proof; recording and connected-client counts
  must also be zero. Expose it as sage_server_activity without stop/restart
  authority; routing/error contracts pass. The actual deployment preflight
  refuses active175 recordings before replacement. Physical deployment pending idle.

- Add bounded companion commissioning controls for four fixed Boolean options
  and a known DVD hook on one connected MiniClient, with checkpoint/readback
  guards and third-party refusal. Focused stock175 control/restore and negative
  guards pass; broader DVD/Windows gates remain separate;
  this does not change normal runtime playback or expose an arbitrary API.

## 0.1.4 - 2026-10-09

- Published4 public assets; independent downloads match GitHub digests and
  catalog JAR ZIP MD5. Catalog update submitted in plugin-repo#127, awaiting
  merge/aggregate generation. Physical activity/Time Scroll gates stay open;
  post-release task closure is documentation-only with immutable tag/runtime.

- Prepare the user-approved beta publication with stock-JAR Java8/JDK11,
  three Java suites, five Python contracts and deterministic package validation.
  Existing caption/companion physical results remain scoped; new server.activity
  physical commissioning stays open. Publication never grants recording-stop
  or restart authority and is not a normal-playback dependency.

- Add bounded typed FFmpeg caption-listener commissioning through public
  plugin APIs with confirmation, expected-value guard and readback. Scope/
  restore contracts and authenticated stock175 false/true/false proof pass;
  no arbitrary settings proxy or normal-playback MCP dependency.

- Add the stock `Time Scroll` command to the bounded UI allowlist for
  STV-owned DVD seek-cursor testing. It remains a supported SageCommand call,
  not a new MiniClient protocol event or arbitrary API proxy.

- Acknowledge ordinary exact-path `Watch` without synchronously polling the
  replacing MiniClient decoder. Callers still verify playback separately;
  explicit watch-from-beginning retains a bounded loaded-media wait and now
  reports whether its initial seek was actually applied.
- Preserve the stock `Sage.jar` API boundary and allow an explicit legacy
  `wait_ms` request for commissioning clients that need the old behavior.
- Allow temporary library-import commissioning to be undone through the stock
  `RemoveLibraryImportPath` API, with explicit confirmation and exact-path
  validation. This supports clean stock-server test teardown.

## 0.1.3 - 2026-09-29

- Standardized impact-based release validation and the stock-server MCP-first
  test-control policy across the Vibe repositories.
- Rebuilt the unchanged bounded stock-SageTV control surface with synchronized
  Java and Python adapter version metadata. No new control capability, Core
  patch, reflection path, or unrestricted filesystem/shell access was added.

## 0.1.2 - 2026-09-29

- Allowlist SageTV's existing DVD menu, return, chapter, audio, and subtitle
  commands for deterministic physical-disc commissioning, and expose read-only
  DVD/menu state without adding a private Core protocol.
- Prepared the project for public source publication with explicit security,
  dependency-license, executable-mode, metadata, and CI contracts.
- Made the stock-server MCP bridge the required first option for new testing,
  commissioning, diagnostic, and automation controls across Vibe projects.
- Adopted the common twelve-repository Vibe workflow, update, handoff, and
  release metadata contract.
- Integrated version `0.1.1` as a required seeded component in every Vibe
  production/debug server image and verified SageTV plugin loading plus the
  loopback health endpoint in the rebuilt `.232` test container.

- Resolve indexed DVD media by both `VIDEO_TS` and parent disc-root paths so
  stock-server exact-path commissioning can use the same directory users see.
- Created a stock-compatible SageTV Standard control bridge and external MCP adapter project.
- Added bounded, authenticated controls for UI contexts, exact indexed media, playback, channels, captions, library scans, and diagnostics.
- Added deterministic build/package, source validation, and stock-Core compatibility tests.
- Translate MCP media-relative seek targets to SageTV's absolute recording timeline while retaining explicit absolute mode.
- Cache the exact indexed-path lookup for one minute and invalidate it after a library scan.
- Use stock `GetMediaFileAiring` for confirmation-guarded watched-state clearing.
- Installed version 0.1.1 on stock `.175` and passed the direct control gate,
  non-Pro Android exact-path playback/seek/pause gate, and live-channel gate.
  The stock `Sage.jar` remained byte-identical.
- Physically proved the public `Seek(long)` API against stock `.175`'s
  server-owned ALADDIN DVD Push session. Stable backward and forward targets
  landed within one VOBU and continued playback; the earlier timeout was a
  commissioning/startup race, not a missing DVD API implementation.
