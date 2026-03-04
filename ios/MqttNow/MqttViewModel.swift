import Foundation
import CocoaMQTT

struct LogEntry: Identifiable {
    let id = UUID()
    let text: String
    let kind: Kind

    enum Kind { case live, status }
}

@MainActor
final class MqttViewModel: ObservableObject {

    @Published var connected = false
    @Published var connecting = false
    @Published var logs: [LogEntry] = []

    private var mqtt: CocoaMQTT?
    private var delegate: Delegate?      // strong ref — CocoaMQTT holds delegate weakly

    private let topic = "mqtt-now"
    private let clientID = "ios-subscriber"

    func toggle(broker: String) {
        if connected { disconnect() } else { connect(broker: broker) }
    }

    // MARK: - Connect

    private func connect(broker: String) {
        connecting = true
        log("Connecting to \(broker):1883 …")

        let client = CocoaMQTT(clientID: clientID, host: broker.trimmingCharacters(in: .whitespaces), port: 1883)
        client.cleanSession = false
        client.keepAlive = 60
        client.autoReconnect = false

        let d = Delegate(vm: self)
        delegate = d                     // prevent deallocation
        client.delegate = d
        mqtt = client

        _ = client.connect()
    }

    // MARK: - Disconnect

    private func disconnect() {
        mqtt?.disconnect()
        log("Disconnected (session preserved on broker)")
        connected = false
    }

    // MARK: - Helpers

    fileprivate func didConnect() {
        log("Connected — subscribing to '\(topic)'")
        mqtt?.subscribe(topic, qos: .qos1)
        connected = true
        connecting = false
    }

    fileprivate func didDisconnect(error: Error?) {
        if let error { log("Connection lost: \(error.localizedDescription)") }
        connected = false
        connecting = false
    }

    fileprivate func didReceive(payload: String) {
        logs.append(LogEntry(text: "[RCV]  \(payload)", kind: .live))
    }

    private func log(_ text: String) {
        logs.append(LogEntry(text: text, kind: .status))
    }

    // MARK: - CocoaMQTT Delegate (bridged back to MainActor)

    private class Delegate: CocoaMQTTDelegate {
        private let vm: MqttViewModel
        init(vm: MqttViewModel) { self.vm = vm }

        func mqtt(_ mqtt: CocoaMQTT, didConnectAck ack: CocoaMQTTConnAck) {
            guard ack == .accept else { return }
            Task { @MainActor in vm.didConnect() }
        }
        func mqttDidDisconnect(_ mqtt: CocoaMQTT, withError err: Error?) {
            Task { @MainActor in vm.didDisconnect(error: err) }
        }
        func mqtt(_ mqtt: CocoaMQTT, didReceiveMessage message: CocoaMQTTMessage, id: UInt16) {
            guard let payload = message.string else { return }
            Task { @MainActor in vm.didReceive(payload: payload) }
        }

        // Required stubs
        func mqtt(_ mqtt: CocoaMQTT, didPublishMessage message: CocoaMQTTMessage, id: UInt16) {}
        func mqtt(_ mqtt: CocoaMQTT, didPublishAck id: UInt16) {}
        func mqtt(_ mqtt: CocoaMQTT, didSubscribeTopics success: NSDictionary, failed: [String]) {}
        func mqtt(_ mqtt: CocoaMQTT, didUnsubscribeTopics topics: [String]) {}
        func mqttDidPing(_ mqtt: CocoaMQTT) {}
        func mqttDidReceivePong(_ mqtt: CocoaMQTT) {}
    }
}
