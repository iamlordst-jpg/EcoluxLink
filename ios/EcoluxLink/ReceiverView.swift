import SwiftUI
import Network

struct Receiver: Identifiable, Hashable {
    let id: String
    let name: String
    let endpoint: NWEndpoint
}

@MainActor
final class ReceiverBrowser: ObservableObject {
    @Published private(set) var receivers: [Receiver] = []
    @Published private(set) var state = "Searching for EcoluxLink TVs…"
    private var browser: NWBrowser?

    func start() {
        guard browser == nil else { return }
        let browser = NWBrowser(for: .bonjour(type: "_ecoluxlink._tcp", domain: nil), using: .tcp)
        browser.stateUpdateHandler = { [weak self] newState in
            Task { @MainActor in
                switch newState {
                case .ready: self?.state = "Looking for receivers on this Wi-Fi"
                case .failed(let error): self?.state = "Discovery error: \(error.localizedDescription)"
                case .waiting: self?.state = "Waiting for network…"
                default: break
                }
            }
        }
        browser.browseResultsChangedHandler = { [weak self] results, _ in
            let found = results.compactMap { result -> Receiver? in
                guard case let .service(name, _, _, _) = result.endpoint else { return nil }
                return Receiver(id: name, name: name, endpoint: result.endpoint)
            }
            Task { @MainActor in
                self?.receivers = found
                self?.state = found.isEmpty ? "No receiver found yet" : "Choose your TV"
            }
        }
        self.browser = browser
        browser.start(queue: .main)
    }

    func stop() {
        browser?.cancel()
        browser = nil
        receivers = []
    }
}

struct ReceiverView: View {
    @StateObject private var browser = ReceiverBrowser()

    var body: some View {
        ZStack {
            Color(red: 0.035, green: 0.05, blue: 0.085).ignoresSafeArea()
            VStack(spacing: 22) {
                Spacer()
                Text("EcoluxLink")
                    .font(.system(size: 38, weight: .semibold, design: .rounded))
                    .foregroundStyle(.white)
                Text("WIRELESS SCREEN MIRRORING")
                    .font(.system(size: 11, weight: .semibold, design: .monospaced))
                    .tracking(2.2)
                    .foregroundStyle(Color(red: 0.55, green: 0.66, blue: 0.86))
                Image(systemName: "display")
                    .font(.system(size: 54, weight: .light))
                    .foregroundStyle(.white.opacity(0.9))
                    .padding(.top, 18)
                Text(browser.state)
                    .font(.system(size: 15))
                    .foregroundStyle(.white.opacity(0.72))
                if browser.receivers.isEmpty {
                    Text("Open EcoluxLink TV and keep both devices on the same Wi-Fi network.")
                        .multilineTextAlignment(.center)
                        .font(.system(size: 14))
                        .foregroundStyle(.white.opacity(0.55))
                        .padding(.horizontal, 28)
                } else {
                    ForEach(browser.receivers) { receiver in
                        Button(receiver.name) {
                            // Receiver selection is shown now; signaling/media connection
                            // will be wired in the WebRTC transport milestone.
                        }
                        .buttonStyle(.borderedProminent)
                    }
                }
                Spacer()
                Text("720p · 30 FPS target · Local network")
                    .font(.system(size: 12, design: .monospaced))
                    .foregroundStyle(.white.opacity(0.4))
                    .padding(.bottom, 18)
            }
            .padding()
        }
        .preferredColorScheme(.dark)
        .onAppear { browser.start() }
        .onDisappear { browser.stop() }
    }
}
