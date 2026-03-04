# MQTT PoC

A simple MQTT proof-of-concept with a Python publisher and subscriber clients for Android and iOS.

## Architecture

- **Publisher** (`publisher.py`) — Publishes the current UTC time in ISO 8601 format every second to the `mqtt-now` topic.
- **Subscriber** (`subscriber.py`) — Python client that connects with a persistent session and prints received messages.
- **Android app** (`android/`) — Kotlin + Jetpack Compose subscriber app.
- **iOS app** (`ios/`) — SwiftUI + CocoaMQTT subscriber app.
- **Broker config** (`mosquitto.conf`) — Mosquitto configuration with persistent sessions and a 100-message queue limit per client.

## Prerequisites

- [Mosquitto](https://mosquitto.org/) MQTT broker
- Python 3.8+
- Android Studio (for the Android app)
- Xcode (for the iOS app)

## Quick Start

### 1. Start the broker

```bash
mosquitto -c mosquitto.conf
```

### 2. Run the Python publisher

```bash
bash setup.sh              # one-time: creates .venv and installs paho-mqtt
source .venv/bin/activate
python publisher.py
```

### 3. Run a subscriber

**Python:**

```bash
source .venv/bin/activate
python subscriber.py
```

**Android:** Open the `android/` folder in Android Studio, build and run. The default broker IP is `10.0.2.2` (emulator alias for host localhost).

**iOS:** Open `ios/MqttNow.xcodeproj` in Xcode. SPM will resolve the CocoaMQTT dependency automatically. The default broker IP is `localhost` (works in Simulator); use your Mac's LAN IP for a physical device.

## Persistent Sessions

All subscribers connect with `clean_session = false` and a fixed client ID. The broker queues messages (up to 100) for disconnected clients with active sessions. When a subscriber reconnects, it receives the queued messages.
