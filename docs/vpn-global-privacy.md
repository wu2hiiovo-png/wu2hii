# Aura VPN — implementation and privacy status

This document contains no node URLs, UUIDs, passwords, or subscription credentials.

## Implemented

- Dedicated Aura VPN launcher screen with custom icon, animated connection orb, connection state, node navigation, privacy guidance, and access to the existing toolbox.
- Android `VpnService` foreground service.
- Global IPv4 and IPv6 routes installed by Android; Xray TUN inbound consumes the VPN file descriptor.
- Xray/libXray engine pinned to upstream release `v26.11.9`. CI verifies the official Android release ZIP SHA-256 before use.
- VLESS WebSocket + TLS and Hysteria2 TLS outbound config generation.
- Hysteria2 certificate pin normalization (hex/Base64 to Xray's SHA-256 hex format) and Salamander UDP FinalMask support.
- Android socket protection for Xray outbound sockets and protected Go DNS resolver.
- Node import, selection, and deletion. Share links are stored locally using AES-GCM with an Android Keystore key; Android backup is disabled.
- Xray log level set to `none`; no analytics or advertising SDK has been added.
- Debug build and parser/config regression tests run in GitHub Actions.

## Supported node formats

- VLESS: WebSocket transport with TLS, required SNI/Host/path metadata.
- Hysteria2 / HY2: TLS with SNI, optional SHA-256 certificate pin and Salamander obfuscation.
- Hysteria2 defaults to port 443 when omitted.
- Unsupported transports and insecure TLS options are rejected rather than silently weakened.

## Global routing and DNS

- Android `VpnService.Builder` installs default IPv4 and IPv6 routes.
- DNS server addresses are assigned to the VPN interface and are covered by the default routes.
- Xray's TUN inbound routes captured traffic to the selected proxy outbound.
- Xray's own outbound sockets are protected from recirculating into the VPN.
- For system-level kill-switch protection, users can enable **Always-on VPN** and **Block connections without VPN** in Android VPN settings. The app opens that settings page; Android/ROM policy controls the final lockdown behavior.

## Privacy

- No node credentials or share links are committed to the repository or included in CI artifacts.
- No raw node URI or core error log is surfaced in app status.
- Node data is encrypted at rest with AES-GCM; the key is held by Android Keystore.
- App backup is disabled to avoid exporting local node data.
- No telemetry, ads, or background clipboard access.

## Verification status

- `gradle testDebugUnitTest assembleDebug` completed successfully in GitHub Actions.
- ABI-specific debug APK artifacts are produced by the workflow (arm64-v8a, armeabi-v7a, and x86_64). The arm64-v8a APK is the recommended build for modern Android phones.
- **A real Android device has not been available for end-to-end tunnel, DNS/IPv6 leak, network handover, and Always-on/lockdown testing.** Do not label the build production-ready until those tests pass on a physical device with valid, rotated node credentials.

## Build

The development workflow downloads the official libXray Android AAR at the pinned version and checks its published SHA-256. It then runs parser/config tests and assembles the debug APK. The AAR is not committed to the repository.

Never add user node links, UUIDs, passwords, or subscription URLs to the repository, screenshots, logs, or build artifacts.
