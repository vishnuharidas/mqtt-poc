#!/usr/bin/env python3
"""
MQTT Time Publisher
Publishes the current UTC time in ISO8601 format every second to "mqtt-now".
Uses QoS 1 so the broker queues messages for offline persistent-session clients.

Setup:
    bash setup.sh                    # one-time: creates .venv & installs paho-mqtt
    source .venv/bin/activate        # activate before running

    A running MQTT broker is required (e.g. mosquitto):
        apt install mosquitto        # Linux
        brew install mosquitto       # macOS
        mosquitto -c mosquitto.conf  # start with the included config (100-msg queue limit)
"""

import time
from datetime import datetime, timezone

import paho.mqtt.client as mqtt

BROKER = "localhost"
PORT = 1883
TOPIC = "mqtt-now"


def on_connect(client, userdata, flags, rc):
    if rc == 0:
        print(f"Publisher connected to {BROKER}:{PORT}")
    else:
        print(f"Connection failed (rc={rc})")


def main():
    client = mqtt.Client(client_id="time-publisher")
    client.on_connect = on_connect
    client.connect(BROKER, PORT)
    client.loop_start()

    print(f"Publishing to '{TOPIC}' every second. Press Ctrl+C to stop.\n")

    try:
        while True:
            now = datetime.now(timezone.utc).isoformat()
            client.publish(TOPIC, now, qos=1)
            print(f"  >> {now}")
            time.sleep(1)
    except KeyboardInterrupt:
        print("\nStopping publisher.")
        client.loop_stop()
        client.disconnect()


if __name__ == "__main__":
    main()
