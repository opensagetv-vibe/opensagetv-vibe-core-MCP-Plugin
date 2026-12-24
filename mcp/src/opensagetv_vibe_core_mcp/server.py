from __future__ import annotations

import re
from typing import Any

from mcp.server import MCPServer

from .client import BridgeClient
from .config import load_config


mcp = MCPServer("OpenSageTV Vibe Core MCP")


def _client(server: str = "") -> tuple[str, BridgeClient]:
    active, servers = load_config()
    selected = server.strip() or active
    if selected not in servers:
        raise ValueError(f"Unknown server {selected!r}; available={sorted(servers)}")
    return selected, BridgeClient(servers[selected])


def _call(action: str, server: str = "", **parameters: Any) -> dict[str, Any]:
    selected, client = _client(server)
    result = client.call(action, **parameters)
    result["server"] = selected
    return result


@mcp.tool()
def sage_server_health(server: str = "") -> dict[str, Any]:
    selected, client = _client(server)
    result = client.health()
    result["server"] = selected
    return result


@mcp.tool()
def sage_capabilities(server: str = "") -> dict[str, Any]:
    return _call("capabilities", server)


@mcp.tool()
def sage_server_activity(server: str = "") -> dict[str, Any]:
    """Observe recordings/clients before a restart; never restart or stop them.

    Recheck immediately before an authorized restart. A healthy zero-count
    snapshot does not itself grant restart authority or reserve future idle.
    Missing/failed bridge actions remain errors, never an idle fallback.
    """
    return _call("server.activity", server)


@mcp.tool()
def sage_hardware_test(operation: str = "status", job_id: str = "", request_id: str = "",
                       expected_version: str = "", confirm: bool = False,
                       platform: str = "linux", server: str = "") -> dict[str, Any]:
    """Run/poll the installed FFmpeg plugin's fixed synthetic hardware test.

    Start requires exact installed version, fresh caller request ID and idle
    recordings/UI/clients. Persist its job; duplicate request IDs only observe
    that job. Never replay a test after bridge restart or expose shell/argv.
    """
    if operation not in ("start", "status") or platform not in ("linux", "windows") or type(confirm) is not bool:
        raise ValueError("Bounded hardware test operation/platform required")
    if operation == "start":
        if not confirm or not re.fullmatch(r"[0-9a-f]{32}", request_id) or not re.fullmatch(r"[0-9]+(?:\.[0-9]+){2,5}", expected_version):
            raise ValueError("Confirmed request ID and exact installed version required")
    elif not re.fullmatch(r"[0-9a-f]{32}", job_id):
        raise ValueError("Exact owned hardware-test job required")
    return _call("plugin.hardware_test", server, operation=operation, job_id=job_id,
                 request_id=request_id, expected_version=expected_version, confirm=confirm,
                 plugin_id="sagetvffmpegpluginlinux" if platform == "linux" else "sagetvffmpegpluginwinx64")


@mcp.tool()
def sage_guide_current(offset: int = 0, limit: int = 25, server: str = "") -> dict[str, Any]:
    """Read a bounded page of viewable channels/current guide airings for commissioning."""
    if type(offset) is not int or not 0 <= offset <= 10000 or type(limit) is not int or not 1 <= limit <= 50:
        raise ValueError("Bounded guide page required")
    return _call("guide.current", server, offset=offset, limit=limit)


@mcp.tool()
def sage_guide_refresh(operation: str = "inspect", lineup: str = "", expected_checkpoint: str = "",
                       request_id: str = "", confirm: bool = False, server: str = "") -> dict[str, Any]:
    """Inspect or request one stock guide update with a restored lineup visibility toggle.

    Request requires an advertised lineup, fresh checkpoint and unique ID.
    Acceptance does not prove that the asynchronous XMLTV import succeeded.
    """
    if operation not in ("inspect", "request") or type(confirm) is not bool or not lineup or len(lineup) > 128:
        raise ValueError("Exact lineup and bounded operation required")
    if operation == "request" and (not confirm or not re.fullmatch(re.escape(lineup) + r":[0-9]+:[A-Za-z0-9.-]+:true", expected_checkpoint)
                                   or not re.fullmatch(r"[a-f0-9]{32}", request_id)):
        raise ValueError("Confirmed checkpoint and unique request ID required")
    return _call("guide.refresh", server, operation=operation, lineup=lineup,
                 expected_checkpoint=expected_checkpoint, request_id=request_id, confirm=confirm)


@mcp.tool()
def sage_test_recording(operation: str = "status", job_id: str = "", airing_id: int = 0,
                         expected_checkpoint: str = "", confirm: bool = False, server: str = "") -> dict[str, Any]:
    """Start/status/stop only an explicit current test recording owned by this bridge.

    Start with an exact current-guide Airing ID/checkpoint and idle server.
    Record is asynchronous: poll the returned job; acceptance is not recording
    proof. Stop needs the owned job, confirmation and no other clients/recordings.
    No file deletion, future schedule edits or arbitrary cancellation.
    """
    if operation not in ("start", "status", "stop") or type(confirm) is not bool:
        raise ValueError("Explicit recording operation/confirmation required")
    if operation == "start":
        if not confirm or type(airing_id) is not int or not 1 <= airing_id <= 999999999 or not re.fullmatch(r"[0-9]+:[0-9]+:[0-9]+", expected_checkpoint):
            raise ValueError("Confirmed exact current guide Airing required")
    elif not re.fullmatch(r"[0-9a-f]{32}", job_id) or operation == "stop" and not confirm:
        raise ValueError("Owned recording job and explicit stop confirmation required")
    return _call("recording.test", server, operation=operation, job_id=job_id, airing_id=airing_id,
                 expected_checkpoint=expected_checkpoint, confirm=confirm)


@mcp.tool()
def sage_ffmpeg_hardware_setting(setting: str, value: str = "", expected: str = "",
                                  apply: bool = False, confirm: bool = False,
                                  platform: str = "linux", server: str = "") -> dict[str, Any]:
    """Read/CAS one fixed MIM enable/backend/GPU-decode/deinterlace setting.

    Hardware writes require independent idle recordings/UI/clients and readback.
    No arbitrary INI keys, ports, process commands or plugin actions are accepted.
    """
    allowed = {"general.enabled", "hardware.backend", "hardware.hardware_decode", "hardware.direct_hardware_decode",
               "hardware.active_file_hardware_decode", "hardware.linux_render_device", "filters.deinterlace",
               "closed_captions.preserve_a53cc", "stdinctrl.intel185_uhd_open_gop_rate",
               "stdinctrl.intel185_arc_open_gop_rate", "stdinctrl.intel185_completed_eof_loop"}
    if setting not in allowed or platform not in ("linux", "windows") or type(apply) is not bool or type(confirm) is not bool:
        raise ValueError("Fixed hardware setting/platform and Boolean operation required")
    if apply and (not confirm or not value or not expected):
        raise ValueError("Explicit value/expected/confirmation required")
    if setting.startswith("stdinctrl.intel185_") and platform != "linux":
        raise ValueError("Intel185 profile requires the Linux plugin")
    if setting == "hardware.linux_render_device" and (platform != "linux" or apply and not re.fullmatch(r"/dev/dri/renderD(?:12[89]|1[3-9][0-9]|2[0-4][0-9]|25[0-5])", value)):
        raise ValueError("Canonical Linux DRM render node128..255 required")
    return _call("plugin.config_set" if apply else "plugin.config_get", server,
                 plugin_id="sagetvffmpegpluginlinux" if platform == "linux" else "sagetvffmpegpluginwinx64",
                 setting=setting, expected=expected, value=value, confirm=confirm)


@mcp.tool()
def sage_setup_xmltv(operation: str = "inspect", expected_checkpoint: str = "",
                     provider_name: str = "", provider_id: int = 0, source: str = "",
                     profile: str = "Generic", logos: bool = True, tmdb: bool = False,
                     confirm: bool = False, server: str = "") -> dict[str, Any]:
    """Configure only the installed XMLTV wrapper. Apply explicitly saves its provider.

    Inspect first; apply requires its checkpoint and independent idle server.
    Only existing local .xml/.xmltv sources and shipped profiles are supported.
    No guide import or tuner binding is implied by a successful provider save.
    """
    if operation not in ("inspect", "apply") or any(type(v) is not bool for v in (logos, tmdb, confirm)):
        raise ValueError("Explicit operation and Boolean settings required")
    if operation == "apply" and (not confirm or not re.fullmatch(r"[a-f0-9]{64}", expected_checkpoint)
                                 or type(provider_id) is not int or not 1 <= provider_id <= 998
                                 or not provider_name or not source):
        raise ValueError("Confirmed provider configuration and exact checkpoint required")
    return _call("setup.xmltv", server, operation=operation, expected_checkpoint=expected_checkpoint,
                 provider_name=provider_name, provider_id=provider_id, source=source, profile=profile,
                 logos=logos, tmdb=tmdb, confirm=confirm)


@mcp.tool()
def sage_setup_recording_directory(operation: str = "inspect", expected_checkpoint: str = "",
                                    old_directory: str = "", directory: str = "", confirm: bool = False,
                                    server: str = "") -> dict[str, Any]:
    """Replace one configured recording location using stock ChangeVideoDirectory.

    Preserves its disk-space rule. The new directory must exist and be writable;
    no directory creation, file movement/deletion or arbitrary property access.
    """
    if operation not in ("inspect", "replace") or type(confirm) is not bool:
        raise ValueError("Explicit operation and Boolean confirmation required")
    if operation == "replace" and (not confirm or not re.fullmatch(r"[a-f0-9]{64}", expected_checkpoint)
                                   or not old_directory or not directory):
        raise ValueError("Confirmed exact directories and checkpoint required")
    return _call("setup.recording_directory", server, operation=operation, expected_checkpoint=expected_checkpoint,
                 old_directory=old_directory, directory=directory, confirm=confirm)


@mcp.tool()
def sage_setup_capture_input(operation: str = "inspect", expected_checkpoint: str = "",
                              capture_input: str = "", lineup: str = "", confirm: bool = False,
                              server: str = "") -> dict[str, Any]:
    """Inspect/configure/release one exact discovered capture input and advertised lineup.

    No tuner scan, arbitrary device creation or server restart. Caller must also
    verify a shared network tuner is free on OTHER servers before configuring it.
    """
    if operation not in ("inspect", "configure", "release") or type(confirm) is not bool:
        raise ValueError("Explicit operation and Boolean confirmation required")
    if operation != "inspect" and (not confirm or not re.fullmatch(r"[a-f0-9]{64}", expected_checkpoint)
                                   or not capture_input or operation == "configure" and not lineup):
        raise ValueError("Confirmed exact discovered input, lineup and checkpoint required")
    return _call("setup.capture_input", server, operation=operation, expected_checkpoint=expected_checkpoint,
                 input=capture_input, lineup=lineup, confirm=confirm)


@mcp.tool()
def sage_adaptive_bitrate_test(operation: str = "status", session_id: str = "",
                             expected_revision: int = 0, target_kbps: int = 0,
                             lease_seconds: int = 120, confirm: bool = False,
                             platform: str = "linux", server: str = "") -> dict[str, Any]:
    """Inspect/override one MIM adjusted session. Not an encoder-success claim.

    Read status to obtain the opaque session_id and revision. Override holds
    automatic policy for 15..300s; clear resumes it. Range, readiness, ownership
    and handoff budgets are still enforced by MIM. No global settings change.
    """
    if operation not in ("status", "override", "clear") or platform not in ("linux", "windows"):
        raise ValueError("Unknown operation/platform")
    if type(confirm) is not bool:
        raise ValueError("Boolean confirmation required")
    if operation != "status":
        if not confirm or not isinstance(session_id, str) or not re.fullmatch(r"[0-9a-f]{32}", session_id):
            raise ValueError("Confirmed exact session required")
        if type(expected_revision) is not int or not 0 <= expected_revision <= 999999999999:
            raise ValueError("Exact revision required")
        if operation == "override" and (type(target_kbps) is not int or not 250 <= target_kbps <= 50000
                                       or type(lease_seconds) is not int or not 15 <= lease_seconds <= 300):
            raise ValueError("Bounded bitrate/lease required")
    return _call("plugin.adaptive_test", server,
                 plugin_id="sagetvffmpegpluginlinux" if platform == "linux" else "sagetvffmpegpluginwinx64",
                 operation=operation, session_id=session_id, expected_revision=expected_revision,
                 target_kbps=target_kbps if operation == "override" else 0,
                 lease_seconds=lease_seconds if operation == "override" else 0, confirm=confirm)


@mcp.tool()
def sage_bitrate_test(start: bool = False, confirm: bool = False,
                      server: str = "") -> dict[str, Any]:
    """Run/read the FFmpeg plugin's bounded synthetic bitrate settings test.

    No arbitrary plugin/settings/process selection. Explicit confirmation is
    required to start; the provider owns activity guards, scratch and cleanup.
    This tool is optional commissioning, never a playback dependency.
    """
    if type(start) is not bool or type(confirm) is not bool or (start and not confirm):
        raise ValueError("Boolean start/confirm; starting requires confirm=true")
    selected, client = _client(server)
    result = client.call("plugin.bitrate_test", plugin_id="sagetvffmpegpluginlinux", start=start, confirm=confirm)
    result["server"] = selected
    return result


@mcp.tool()
def sage_companion_available(refresh: bool = False, server: str = "") -> dict[str, Any]:
    """Inspect only Client Extension metadata; refresh the repository explicitly.

    This never installs a package or restarts SageTV. It cannot accept a plugin
    ID, URL, path or class name from the caller.
    """
    if type(refresh) is not bool:
        raise ValueError("refresh must be a Boolean")
    return _call("companion.available", server, refresh=refresh)


@mcp.tool()
def sage_plugin_catalog(query: str = "", offset: int = 0, limit: int = 50,
                        refresh: bool = False, server: str = "") -> dict[str, Any]:
    """Search any configured repository or local development-catalog plugin.

    Read-only; refresh explicitly reloads SageTV's configured catalogs. Local
    ZIPs must first be registered through SageTVPluginsDev.xml (or developer
    mode's Dev.d). No raw JAR copying, arbitrary API or installation occurs.
    """
    if (not isinstance(query, str) or len(query) > 160 or type(offset) is not int
            or not 0 <= offset <= 100000 or type(limit) is not int or not 1 <= limit <= 100
            or type(refresh) is not bool):
        raise ValueError("Bounded query/offset/limit and Boolean refresh required")
    return _call("plugin.catalog", server, query=query, offset=offset, limit=limit, refresh=refresh)


@mcp.tool()
def sage_plugin_inspect(plugin_id: str, context: str = "", refresh: bool = False,
                        server: str = "") -> dict[str, Any]:
    """Inspect catalog identity/version/dependencies, compatibility and installed state.

    Returns a catalogCheckpoint for install. This is a metadata checkpoint,
    not a package SHA256. SageTV owns package checksum/dependency validation.
    Supply a connected UI context for STVI compatibility; leave blank for
    server plugins. Both remote and registered local catalogs are supported.
    """
    if (not isinstance(plugin_id, str) or not re.fullmatch(r"[A-Za-z0-9_][A-Za-z0-9_. -]{0,255}", plugin_id)
            or not isinstance(context, str) or len(context) > 160 or type(refresh) is not bool):
        raise ValueError("Exact catalog plugin ID, bounded UI context and Boolean refresh required")
    return _call("plugin.inspect", server, plugin_id=plugin_id, context=context, refresh=refresh)


@mcp.tool()
def sage_plugin_install(plugin_id: str, expected_version: str, catalog_checkpoint: str,
                        context: str = "", activate: bool = True, confirm: bool = False,
                        server: str = "") -> dict[str, Any]:
    """Start exact catalog install/update; poll sage_plugin_install_status(job_id).

    Any compatible stock plugin type/ID is supported, not just Vibe plugins.
    Needs confirm=True and the checkpoint from inspection. Recordings/other
    clients must be idle; STVI requires one isolated selected UI. Downloads run
    asynchronously. Repeating this exact request returns the same job, never
    a second installation. RESTART is reported, never performed. After restart
    inspect installed state; jobs are not persisted. No normal playback needs MCP.
    """
    if (confirm is not True or type(activate) is not bool or not isinstance(plugin_id, str)
            or not re.fullmatch(r"[A-Za-z0-9_][A-Za-z0-9_. -]{0,255}", plugin_id)
            or not isinstance(expected_version, str)
            or not re.fullmatch(r"[0-9]{1,10}(?:\.[0-9]{1,10}){0,10}", expected_version)
            or not isinstance(catalog_checkpoint, str) or not re.fullmatch(r"[0-9a-f]{64}", catalog_checkpoint)
            or not isinstance(context, str) or len(context) > 160):
        raise ValueError("Confirmed exact plugin/version/catalog checkpoint required")
    return _call("plugin.install", server, plugin_id=plugin_id, expected_version=expected_version,
                 catalog_checkpoint=catalog_checkpoint, context=context, activate=activate, confirm=True)


@mcp.tool()
def sage_plugin_install_status(job_id: str, server: str = "") -> dict[str, Any]:
    """Read an install job without replaying its mutation; unknown jobs are errors."""
    if not isinstance(job_id, str) or not re.fullmatch(r"[0-9a-f]{32}", job_id):
        raise ValueError("Exact install job ID required")
    return _call("plugin.install_status", server, job_id=job_id)


@mcp.tool()
def sage_plugin_uninstall(plugin_id: str, expected_installed_version: str,
                          context: str = "", confirm: bool = False,
                          server: str = "") -> dict[str, Any]:
    """Remove an idle, unneeded plugin through SageTV's stock plugin manager.

    Requires the exact installed-version checkpoint, confirmation and no
    recordings/other clients. Installed dependents and this control bridge are
    protected. Poll sage_plugin_uninstall_status; a pending restart is never
    performed automatically. After a bridge restart, inspect installed state.
    """
    if (confirm is not True or not isinstance(plugin_id, str)
            or not re.fullmatch(r"[A-Za-z0-9_][A-Za-z0-9_. -]{0,255}", plugin_id)
            or not isinstance(expected_installed_version, str)
            or not re.fullmatch(r"[0-9]{1,10}(?:\.[0-9]{1,10}){0,10}", expected_installed_version)
            or not isinstance(context, str) or len(context) > 160):
        raise ValueError("Confirmed exact installed plugin/version required")
    return _call("plugin.uninstall", server, plugin_id=plugin_id,
                 expected_installed_version=expected_installed_version,
                 context=context, confirm=True)


@mcp.tool()
def sage_plugin_uninstall_status(job_id: str, server: str = "") -> dict[str, Any]:
    """Read an uninstall job without replaying its mutation; unknown jobs are errors."""
    if not isinstance(job_id, str) or not re.fullmatch(r"[0-9a-f]{32}", job_id):
        raise ValueError("Exact uninstall job ID required")
    return _call("plugin.uninstall_status", server, job_id=job_id)


@mcp.tool()
def sage_companion_status(server: str = "") -> dict[str, Any]:
    """Read the fixed Client Extension's installed version and enabled state."""
    return _call("companion.status", server)


@mcp.tool()
def sage_companion_dvd_bookmark(context: str, server: str = "") -> dict[str, Any]:
    """Read one connected UI's bookmark presence/digest, never its disc path.

    Refuse pre-existing data before a commissioning save/clear test. This tool
    accepts no property key/value and performs no mutation or playback action.
    """
    if not isinstance(context, str) or not re.fullmatch(r"[0-9a-fA-F]{12}", context):
        raise ValueError("Exact connected12-hex MiniClient context required")
    return _call("companion.dvd_bookmark", server, context=context)


@mcp.tool()
def sage_companion_install(expected_version: str, confirm: bool = False,
                           server: str = "") -> dict[str, Any]:
    """Commission the exact available Client Extension through stock plugin APIs.

    Requires explicit confirmation, numeric version and independently idle
    recording/client counts. RESTART means pending installation, not that this
    tool restarted SageTV. Restart authorization and a fresh preflight remain
    separate; normal playback never requires this MCP commissioning tool.
    """
    if confirm is not True:
        raise ValueError("confirm=true is required for companion installation")
    if not isinstance(expected_version, str) or not re.fullmatch(
            r"(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)", expected_version):
        raise ValueError("expected_version must be exact numeric major.minor.patch")
    return _call("companion.install", server, expected_version=expected_version, confirm=True)


@mcp.tool()
def sage_ui_contexts(server: str = "") -> dict[str, Any]:
    return _call("ui.list", server)


@mcp.tool()
def sage_playback_state(context: str, server: str = "") -> dict[str, Any]:
    return _call("ui.state", server, context=context)


@mcp.tool()
def sage_resolve_media_path(path: str, server: str = "") -> dict[str, Any]:
    return _call("media.resolve_exact_path", server, path=path)


@mcp.tool()
def sage_watch_media(context: str, path: str = "", media_file_id: int = 0,
                     from_beginning: bool = False, wait_ms: int | None = None,
                     server: str = "") -> dict[str, Any]:
    """Request Watch; verify actual playback separately with state/diagnostics.

    Ordinary Watch acknowledges promptly by default. Supply ``wait_ms`` only
    when a bounded loaded-media observation is explicitly required.
    """
    return _call("media.watch", server, context=context, path=path,
                 media_id=media_file_id or None, from_beginning=from_beginning,
                 wait_ms=wait_ms)


@mcp.tool()
def sage_seek(context: str, target_ms: int, absolute: bool = False,
              server: str = "") -> dict[str, Any]:
    """Seek to media-relative milliseconds by default; absolute uses SageTV timeline units."""
    return _call("media.seek", server, context=context, target_ms=target_ms,
                 absolute=absolute)


@mcp.tool()
def sage_playback_control(context: str, operation: str, rate: float = 1.0,
                          server: str = "") -> dict[str, Any]:
    return _call("media.control", server, context=context, operation=operation, rate=rate)


@mcp.tool()
def sage_tune_channel(context: str, channel: str, server: str = "") -> dict[str, Any]:
    return _call("channel.tune", server, context=context, channel=channel)


@mcp.tool()
def sage_caption_state(context: str, state: str = "", server: str = "") -> dict[str, Any]:
    return _call("captions.set" if state else "captions.get", server,
                 context=context, state=state or None)


@mcp.tool()
def sage_ui_command(context: str, command: str, server: str = "") -> dict[str, Any]:
    return _call("ui.command", server, context=context, command=command)


@mcp.tool()
def sage_scan_library(wait_until_done: bool = False, server: str = "") -> dict[str, Any]:
    return _call("library.scan", server, wait_until_done=wait_until_done)


@mcp.tool()
def sage_add_import_path(path: str, server: str = "") -> dict[str, Any]:
    return _call("library.add_import_path", server, path=path)


@mcp.tool()
def sage_remove_import_path(path: str, confirm: bool = False,
                            server: str = "") -> dict[str, Any]:
    if not confirm:
        raise ValueError("confirm=true is required because this changes library settings")
    return _call("library.remove_import_path", server, path=path, confirm=True)


@mcp.tool()
def sage_clear_watched(media_file_id: int, confirm: bool = False,
                       server: str = "") -> dict[str, Any]:
    if not confirm:
        raise ValueError("confirm=true is required because this changes SageTV watch history")
    return _call("media.clear_watched", server, media_id=media_file_id, confirm=True)


@mcp.tool()
def sage_diagnostics(context: str = "", server: str = "") -> dict[str, Any]:
    return _call("diagnostics.snapshot", server, context=context or None)


@mcp.tool()
def sage_diagnostics_threads(server: str = "") -> dict[str, Any]:
    """One bounded read-only JVM thread snapshot; no UI/player calls or sampling loop."""
    return _call("diagnostics.threads", server)


def main() -> None:
    mcp.run(transport="stdio")


if __name__ == "__main__":
    main()
