# VPN feature: global routing and privacy requirements

This checklist contains no user node, subscription URL, UUID, password, or server credentials.

## Scope
- Android VPN service with VLESS (WebSocket + TLS) and Hysteria2 support.
- Global routing by default: route all eligible IPv4 and IPv6 traffic through the tunnel. Per-app and LAN bypass are explicit opt-ins.
- DNS goes through the tunnel by default. Avoid system-resolver fallback while connected unless the user explicitly enables it.
- Handle IPv6 deliberately: route it through the core or block it inside the VPN interface; never leak it outside accidentally.
- Use Android VPN consent, foreground notification, and reconnect behavior.

## Privacy and security
- Node/subscription configuration stays in app-private storage. Never put credentials in source, assets, logs, analytics, crash reports, screenshots, or CI artifacts.
- No telemetry or advertising SDK; no remote configuration endpoint.
- Treat import/share links as secrets. Redact credentials and query values from logs and errors.
- TLS certificate validation remains enabled. Reject allowInsecure=1 / insecure=1; never weaken verification to make a node connect.
- Encrypt stored credentials with Android Keystore-backed encryption and exclude sensitive config from Android backup.
- Subscription refresh is user-triggered or clearly configurable; require HTTPS and never send credentials to unrelated hosts.
- Do not read clipboard continuously. Only inspect it when the user explicitly taps Import from clipboard.
- Explain Android Always-on VPN and Block connections without VPN as the user-controlled kill switch; behavior can vary by ROM.

## Global mode behavior
- Global means all eligible device app traffic is captured by the VPN interface, including DNS and IPv6.
- Per-app exclusions and LAN bypass are opt-in and clearly displayed.
- If tunnel establishment fails, show disconnected and do not claim protection is active.
- Show a persistent notification while connected and a one-tap disconnect action.

## Parser
- NodeUriParser is a pure parser for VLESS WebSocket + TLS and Hysteria2 links. It validates required fields, ports, and insecure TLS flags; it does not connect to servers.
- Treat its credential and parameters as secrets and never log them.

## Not yet implemented
The parser is the first isolated component. A production tunnel still requires a vetted proxy core with Android integration, VPN service adapter, routing/DNS policy, encrypted local storage, UI, and device leak testing. Do not publish a release APK as a working VPN until these parts and leak tests pass.
