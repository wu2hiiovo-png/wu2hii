# Aura VPN quick start

## Install
Use the APK matching the device ABI. Most modern Android phones use **arm64-v8a**. The debug APK is intended for testing and may show Android's normal debug-install warning.

## Add a node
1. Open **Locations**.
2. Paste one or more supported share links (one link per line), or use **Paste from clipboard**.
3. Tap **Encrypt and save nodes**.
4. Tap a node row to select it, then return to Home.

Supported formats in this build:
- VLESS over WebSocket + TLS
- Hysteria2 over TLS, including SHA-256 certificate pins and Salamander obfuscation

Unsupported transports are rejected instead of silently converted.

## Connect
1. Tap **Start protection** and approve Android's VPN permission prompt.
2. The foreground notification shows the tunnel state; use it to disconnect.
3. To enable Android's kill switch, open **Privacy & lockdown → Open system settings**, select Aura VPN, then enable **Always-on VPN** and **Block connections without VPN** if the device exposes those options.

## Privacy
- Share links are encrypted at rest using Android Keystore-backed AES-GCM.
- The app does not include analytics or advertising SDKs.
- Node credentials are not embedded in the APK or repository.
- Do not share node links publicly; rotate any credentials previously exposed in chat or screenshots.

## Testing note
The debug build and parser/config regression tests pass in CI. Physical-device end-to-end routing, DNS/IPv6 leak, network handover, and kill-switch testing still needs to be completed before treating this as production-ready.
