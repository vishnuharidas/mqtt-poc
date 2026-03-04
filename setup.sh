#!/usr/bin/env bash
# Creates a venv and installs the MQTT dependency.
# Run once:  bash setup.sh

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
VENV_DIR="$SCRIPT_DIR/.venv"

python3 -m venv "$VENV_DIR"
source "$VENV_DIR/bin/activate"
pip install "paho-mqtt<2"

echo ""
echo "Done! Activate the venv before running the scripts:"
echo "  source $VENV_DIR/bin/activate"
