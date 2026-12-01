# My Watch Faces V4 (experimental)
Build using the included GitHub Actions workflow. Upload repository contents including .github. Install phone-debug.apk on phone. Existing application ID retained; debug signing may differ between GitHub runs. Export imported faces before uninstalling if necessary.

## Direct installation
On your watch enable developer options and wireless debugging, and connect both devices to the same trusted Wi-Fi. Open Pair new device on the watch. Enter its IP, pairing port and six-digit code in the phone app; tap Pair watch while the dialog remains open. Then enter the separate debugging port from the main wireless debugging screen and tap Connect. Tap Install to Watch next to a trusted face. Select it manually on the watch. Disconnect and turn off debugging afterwards.

Uses libadb-android 3.1.1 (https://github.com/MuntashirAkon/libadb-android) and Conscrypt. The ADB identity is stored in Android Keystore. Manual IP/port entry only. This is an uncompiled, device-untested prototype; TLS/key compatibility, streaming install and watch face validation still require testing. The library has reported stream closure issues. No automatic activation or discovery yet. Computer export remains available.

V3: software RSA identity with self-signed certificate, stored in app-private no-backup storage (not hardware-backed); reset pairing control, numeric fields, clearer errors and AndroidX enabled. Pair again after upgrading. Automatic discovery is not implemented. Build and physical watch pairing require testing.

V4: preserves dependency exclusions, adds DNS-SD discovery and diagnostic copy, and requires process restart after credential reset. Manual entry remains available. Pairing fix is experimental.
