# Third-party notices

Aura VPN's Android proxy engine is based on the following upstream projects:

- **libXray** — MIT License. Source: https://github.com/XTLS/libXray
- **Xray-core** — Mozilla Public License 2.0. Source: https://github.com/XTLS/Xray-core

The development build workflow fetches the official libXray Android release **v26.11.9** and verifies the published ZIP SHA-256 before packaging:
`1b1aa12124a7112af983a6cea74c77f27aadc6b650acf3c5a57019619ba9fa48`

License texts are included in `app/src/main/assets/licenses/` and are packaged with the app. The engine is not modified or repackaged from a separately built Go runtime.
