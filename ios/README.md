# EcoluxLink iOS

The iOS component will contain:

- A SwiftUI receiver discovery and connection interface.
- A ReplayKit Broadcast Upload Extension to capture the screen after the user explicitly starts a system broadcast.
- WebRTC video transport to the EcoluxLink TV receiver.

## Important

A device-installable IPA requires code signing and provisioning. The repository workflow will initially build an unsigned simulator/device artifact. Add signing credentials as GitHub Actions secrets only when ready to sign. Never commit certificates, private keys, or provisioning profiles.
