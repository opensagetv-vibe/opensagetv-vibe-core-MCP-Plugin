# Security

Report security problems through the repository's private GitHub security
advisory form:

`https://github.com/opensagetv-vibe/opensagetv-vibe-core-MCP-Plugin/security/advisories/new`

Do not put tokens, credentials, private addresses, diagnostic bundles, or
exploit details in a public issue.

The control bridge can change active playback and inspect SageTV state. Keep it bound to loopback unless LAN access is required, use a unique generated token, place TLS at a trusted reverse proxy for untrusted networks, and never commit real tokens or server credentials.

The project intentionally rejects arbitrary Sage API methods, arbitrary filesystem playback, Java reflection, class loading, and shell execution.

Development0.1.28 adds bounded administrator commissioning, not a general API
proxy: existing local XMLTV sources through the installed wrapper's explicit
Save, replacement of one writable recording directory without moving/deleting
files, discovered capture-input/advertised-lineup configuration and release,
and paginated current-guide inspection. Writes require confirmation, an exact
state checkpoint, independent recording/UI/client checks and readback.
Fixed FFmpeg enable/backend/GPU-decode/deinterlace settings use typed values,
expected-value checks and idle writes; arbitrary INI keys remain forbidden.

An explicit current-airing test recording returns an opaque bridge-owned job.
Record is asynchronous: acceptance is not proof of an actual recording. Only
that job can be polled/cancelled; duplicate requests do not replay Record or
CancelRecord, no recorded files are deleted, and ownership is not inferred
after a bridge restart. Stop test recordings before planned plugin restarts.
These controls require privileged administrator trust in the bearer token;
normal playback never requires MCP. Host OS/Docker controls stay outside the
SageTV JVM, and stock Core/native/FFmpeg bytes remain protected.

The fixed FFmpeg Hardware Test action is asynchronous: confirmed exact version
and caller request ID, independent idle inventory, one daemon worker and at
most32 owned receipts. Duplicate starts cannot replay the public plugin action;
unknown receipts after restart are not restarted. The plugin owns the bounded
synthetic diagnostic and cleanup, not caller-supplied commands or paths. A
failed/refused action cannot return an old result as a new PASS. Fixed hardware
settings refuse writes while the diagnostic is queued/running. Other new client
activity can still arrive after an idle observation; this is not a global server
reservation or permission to interrupt it.

Development0.1.25 intentionally extends installation to any compatible plugin
ID in administrator-configured repositories/local catalogs, on explicit user
request. This supersedes the historical fixed-ID installation scope below,
not the API/filesystem/shell restrictions. Treat the bearer token as privileged
plugin-install authority: trusted packages execute server code. Exact catalog
metadata checkpoint/version, confirmation and activity guards prevent accidental
selection/replay; they do not audit third-party code or attest package bytes.
Local staging remains administrator-controlled, not an unrestricted upload API.
Never expose this bridge to untrusted users or use plugins to replace protected
stock Core/FFmpeg. Asynchronous status polling cannot perform another install.

Authenticated0.1.5 commissioning can install only the fixed Vibe Client
Extension from SageTV's configured plugin repository. This is a privileged
plugin installation, not a read-only operation: require explicit confirmation,
an exact numeric version and trusted repository/package metadata. The bridge
does not accept caller-supplied URLs, paths, identifiers or class names.
Keep the development catalog under the existing administrator-controlled
deployment workflow; do not expose its writable directory to untrusted users.
Independent recording/UI/client checks fail closed, and a pending `RESTART`
never grants permission to restart or stop recordings. Availability/status
tools are read-only; only an explicit refresh contacts the repository.
