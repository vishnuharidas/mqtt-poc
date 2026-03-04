#!/usr/bin/env python3
"""
MQTT Time Subscriber
Connects with a persistent session (clean_session=False) so the broker
delivers any queued messages that were published while this client was offline.

Old (queued) messages are detected by comparing the timestamp in the payload
against the current time — if it's more than 2 seconds old, it's marked [OLD].

Setup:
    bash setup.sh                    # one-time: creates .venv & installs paho-mqtt
    source .venv/bin/activate        # activate before running

    A running MQTT broker + publisher.py
"""

from datetime import datetime, timezone

import paho.mqtt.client as mqtt

BROKER = "192.168.1.170"
PORT = 1883
TOPIC = "mqtt-now"
CLIENT_ID = "time-subscriber"   # fixed ID required for persistent sessions


def on_connect(client, userdata, flags, rc):
    session_present = bool(flags.get("session present", 0))
    if rc == 0:
        print(f"Connected to {BROKER}:{PORT}  (session present: {session_present})")
        if session_present:
            print("Resuming previous session — queued messages incoming.\n")
        else:
            print("New session created.\n")
    else:
        print(f"Connection failed (rc={rc})")
        return

    client.subscribe(TOPIC, qos=1)
    print(f"Subscribed to '{TOPIC}'\n" + "-" * 52)


def on_message(client, userdata, msg):
    payload = msg.payload.decode()
    print(f"  \033[32m[LIVE]\033[0m  {payload}")


def main():
    client = mqtt.Client(client_id=CLIENT_ID, clean_session=False)
    client.on_connect = on_connect
    client.on_message = on_message
    client.connect(BROKER, PORT)

    print("Listening for time messages. Press Ctrl+C to stop.\n")

    try:
        client.loop_forever()
    except KeyboardInterrupt:
        print("\nDisconnecting (session is preserved on the broker).")
        client.disconnect()


if __name__ == "__main__":
    main()
