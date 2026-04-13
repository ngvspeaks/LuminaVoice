#!/bin/bash

# Riva Setup Script for LuminaVoice
# This script downloads and initializes NVIDIA Riva Quick Start scripts.

if [ -z "$NGC_API_KEY" ]; then
    echo "Error: NGC_API_KEY environment variable is not set."
    exit 1
fi

RIVA_VERSION="2.14.0"
RIVA_DIR="riva_quickstart_v$RIVA_VERSION"

echo "Initializing Riva v$RIVA_VERSION setup..."

# Create directory
mkdir -p "$RIVA_DIR"
cd "$RIVA_DIR"

# Download Riva Quick Start (using NGC CLI if available, otherwise direct link might be tricky)
# We'll use the official NGC CLI command as it's the most reliable way.
echo "Downloading Riva Quick Start scripts via NGC CLI..."
ngc registry resource download-version "nvidia/riva/riva_quickstart:$RIVA_VERSION"

if [ $? -ne 0 ]; then
    echo "Failed to download Riva Quick Start. Please ensure ngc cli is installed and configured."
    exit 1
fi

cd "riva_quickstart_v$RIVA_VERSION"

# Initialize Riva
echo "Running riva_init.sh..."
chmod +x riva_init.sh riva_start.sh riva_stop.sh
bash riva_init.sh

echo "Riva initialization complete. Use bash riva_start.sh to start the services."
