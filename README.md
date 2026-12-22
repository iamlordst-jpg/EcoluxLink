# EcoluxLink

EcoluxLink is a local-network screen-mirroring project with two components:

- **EcoluxLink iOS** — discovers a receiver on the same Wi-Fi network and starts an iOS ReplayKit broadcast.
- **EcoluxLink TV** — a lightweight Android receiver for Android 9 and newer.

## Current status

This repository is the first implementation baseline. The Android receiver project and iOS project definitions are being assembled. Treat generated builds as development builds until tested on the actual Evolux TV and iPhone 11.

## Target hardware and initial profile

- TV baseline: Android 9, 1 GB RAM.
- Initial video target: 1280×720 at 30 fps.
- Transport: WebRTC over the local Wi-Fi network.
- No cloud relay is required for devices on the same LAN.
- DRM-protected video may appear black because iOS and the source app control protected screen capture.

## Repository layout

- `android/` — Android TV receiver APK.
- `ios/` — iPhone app and ReplayKit Broadcast Upload Extension.
- `.github/workflows/` — cloud build workflows.

## Build the Android receiver

The project uses Gradle. Open `android/` in Android Studio or run:

```bash
cd android
./gradlew assembleDebug
```

The APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`.

## Build the iOS app

The iOS project is generated with XcodeGen and uses the WebRTC binary Swift package. On a macOS runner:

```bash
cd ios
xcodegen generate
xcodebuild -project EcoluxLink.xcodeproj -scheme EcoluxLink -sdk iphoneos -configuration Release CODE_SIGNING_ALLOWED=NO
```

An unsigned iOS build is not installable on an iPhone. Installation requires signing with an Apple development/distribution identity and a matching provisioning profile. The GitHub workflow can build unsigned artifacts; signing can be configured separately.

## Network and privacy

EcoluxLink is designed for local-network use. The receiver listens only on the TV's LAN interface and advertises itself using Bonjour/mDNS. Do not expose its receiver port to the public internet. Use a trusted Wi-Fi network.

## Testing checklist

1. Install the receiver APK on the TV.
2. Put the iPhone and TV on the same Wi-Fi network.
3. Open EcoluxLink on iPhone and select the TV when it appears.
4. Start the system broadcast and choose EcoluxLink Broadcast.
5. Confirm video, orientation changes, stopping, and reconnection.
6. Test 720p/30fps before attempting higher resolutions.

## License

No license has been selected yet. All rights reserved by default unless a license is added.
