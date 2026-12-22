import ReplayKit

/// Receives screen samples after the user starts the iOS Broadcast Upload Extension.
/// WebRTC encoding and transport are intentionally a separate next milestone.
final class SampleHandler: RPBroadcastSampleHandler {
    override func broadcastStarted(withSetupInfo setupInfo: [String : NSObject]?) {
        NSLog("EcoluxLink Broadcast started")
    }

    override func broadcastPaused() {
        NSLog("EcoluxLink Broadcast paused")
    }

    override func broadcastResumed() {
        NSLog("EcoluxLink Broadcast resumed")
    }

    override func broadcastFinished() {
        NSLog("EcoluxLink Broadcast finished")
    }

    override func processSampleBuffer(_ sampleBuffer: CMSampleBuffer, with sampleBufferType: RPSampleBufferType) {
        guard sampleBufferType == .video else { return }
        // TODO: Feed video frames into the WebRTC video source.
        // ReplayKit owns the capture lifecycle; never attempt private screen capture APIs.
    }
}
