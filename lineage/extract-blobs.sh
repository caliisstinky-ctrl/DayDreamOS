#!/usr/bin/env bash
# Extract the proprietary Pixel 6 blobs using LineageOS's device-maintained helper.
# This reads files from the connected device; it does not flash or wipe it.
set -euo pipefail

usage() {
  echo "Usage: bash lineage/extract-blobs.sh /path/to/lineage/source" >&2
}

if [[ $# -ne 1 ]]; then
  usage
  exit 2
fi

source_root="$(cd "$1" 2>/dev/null && pwd)" || {
  echo "Error: source tree does not exist: $1" >&2
  exit 2
}

extractor="$source_root/device/google/oriole/extract-files.py"
if [[ ! -f "$source_root/build/envsetup.sh" || ! -d "$source_root/.repo" ]]; then
  echo "Error: $source_root is not a synced Android/LineageOS source tree." >&2
  exit 2
fi
if [[ ! -f "$extractor" ]]; then
  echo "Error: LineageOS oriole extractor is missing: $extractor" >&2
  echo "Sync/prepare the oriole device tree by following the official build guide." >&2
  exit 1
fi
if ! command -v adb >/dev/null 2>&1; then
  echo "Error: adb is not installed or not on PATH." >&2
  exit 1
fi

state="$(adb get-state 2>/dev/null || true)"
if [[ "$state" != "device" ]]; then
  echo "Error: no authorized Android device found. Connect the Pixel 6, enable USB debugging, and authorize this host." >&2
  adb devices -l || true
  exit 1
fi

product="$(adb shell getprop ro.product.device 2>/dev/null | tr -d '\r')"
if [[ "$product" != "oriole" ]]; then
  echo "Error: connected device reports '$product'; refusing to extract as Pixel 6 (oriole)." >&2
  exit 1
fi

release="$(adb shell getprop ro.build.version.release 2>/dev/null | tr -d '\r')"
echo "Connected device: oriole, Android $release"
echo "Use the exact firmware version required by the official LineageOS oriole guide."
echo "Running LineageOS's device-maintained extractor (read-only on the phone)..."
cd "$source_root"
bash "$extractor"

echo "Blob extraction finished. Verify vendor/google/oriole was generated before building."
