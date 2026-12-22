# EcoluxLink

EcoluxLink is a local-network screen-mirroring project with two components:

- **EcoluxLink iOS** — iPhone app and ReplayKit Broadcast Upload Extension.
- **EcoluxLink TV** — lightweight Android receiver for Android 9 and newer.

## Current implementation status

This is the first committed development baseline, **not yet a working screen-mirroring release**.

Implemented:
- Android TV receiver landing screen.
- Android local TCP listener and Bonjour/mDNS service advertisement.
- iOS SwiftUI landing screen and Bonjour receiver browser.
- ReplayKit Broadcast Upload Extension target and sample-buffer lifecycle entry point.
- Separate GitHub Actions workflows for Android APK and iOS Simulator builds.

Not implemented yet:
- WebRTC offer/answer signaling and ICE exchange.
- H.264 video encoding/decoding and actual frame transport.
- Receiver selection and connection action in the iPhone UI.
- End-to-end device testing on the Evolux TV and iPhone 11.

## Target hardware and initial profile

- TV baseline: Android 9, 1 GB RAM.
- Initial video target: 1280×720 at 30 fps.
- Intended transport: WebRTC over the local Wi-Fi network.
- No cloud relay is required for devices on the same LAN.
- DRM-protected video may appear black because iOS and source apps control protected screen capture.

## Repository layout

- `android/` — Android TV receiver APK.
- `ios/` — iPhone app and ReplayKit Broadcast Upload Extension.
- `.github/workflows/` — separate cloud build workflows.

## Build the Android receiver

The Android workflow builds a debug APK on GitHub Actions. Download the `ecoluxlink-tv-debug` artifact from the workflow run. It can also be built locally with Gradle 8.9 and JDK 17:

```bash
gradle -p android :app:assembleDebug
```

The APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`.

## Build the iOS app

The iOS workflow generates an Xcode project using XcodeGen and builds the iOS Simulator products on a macOS runner. The simulator build is not an installable iPhone IPA.

A device-installable IPA requires code signing and provisioning with an Apple development/distribution identity and a matching provisioning profile. GitHub Actions can perform that signing after the appropriate credentials are configured as repository secrets. Never commit certificates, private keys, or provisioning profiles.

## Network and privacy

EcoluxLink is designed for local-network use. The TV advertises its receiver service using Bonjour/mDNS and opens a local TCP discovery endpoint. Do not expose the receiver port to the public internet. Use a trusted Wi-Fi network.

## Next engineering milestones

1. Add WebRTC signaling over the advertised local receiver service.
2. Connect the ReplayKit sample buffers to a WebRTC video source.
3. Render incoming video in the Android receiver using hardware decoding where available.
4. Add connection, disconnect, reconnect, and adaptive bitrate handling.
5. Test 720p/30fps on the actual TV before attempting higher resolutions.

## License

No license has been selected yet. All rights reserved by default unless a license is added.
