import SwiftUI

struct ContentView: View {
    @StateObject private var vm = MqttViewModel()
    @State private var brokerIp = "homeserver"

    var body: some View {
        VStack(spacing: 12) {

            // ── top bar ──
            HStack {
                TextField("Broker IP", text: $brokerIp)
                    .textFieldStyle(.roundedBorder)
                    .autocorrectionDisabled()
                    .textInputAutocapitalization(.never)
                    .disabled(vm.connected || vm.connecting)

                Button(vm.connecting ? "…" : vm.connected ? "Disconnect" : "Connect") {
                    vm.toggle(broker: brokerIp)
                }
                .buttonStyle(.borderedProminent)
                .disabled(vm.connecting)
            }

            // ── log panel ──
            ScrollViewReader { proxy in
                ScrollView {
                    LazyVStack(alignment: .leading, spacing: 2) {
                        ForEach(vm.logs) { entry in
                            Text(entry.text)
                                .font(.system(size: 13, design: .monospaced))
                                .foregroundColor(entry.kind == .live ? .green : .gray)
                                .id(entry.id)
                        }
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(8)
                }
                .background(Color(white: 0.07))
                .clipShape(RoundedRectangle(cornerRadius: 8))
                .onChange(of: vm.logs.count) { _ in
                    if let last = vm.logs.last {
                        withAnimation { proxy.scrollTo(last.id, anchor: .bottom) }
                    }
                }
            }
        }
        .padding()
    }
}
