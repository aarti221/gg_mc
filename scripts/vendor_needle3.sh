#!/usr/bin/env bash
set -euo pipefail

# Optional: vendor the Android-native Cactus/Needle 3 runtime using upstream tooling.
# The current Cactus project documents an Android target for the native engine.
# Keep the downloaded runtime/weights out of normal source control unless your
# licensing/distribution plan explicitly permits them.

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DEST="$ROOT/third_party/cactus/android"
mkdir -p "$DEST"

command -v cactus >/dev/null 2>&1 || {
  echo "cactus CLI not found. Install the upstream cactus-compute tooling first."
  exit 1
}

cactus build --platform android-arm64 --out "$DEST"
printf '\nNeedle 3 Android assets prepared under %s\n' "$DEST"
printf 'Next: wire the JNI bridge and enable the WITH_NEEDLE3 build flag.\n'
