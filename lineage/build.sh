#!/usr/bin/env bash
# Stage the DayDreamOS product wrapper into a LineageOS source tree and build it.
# This script never flashes or wipes a device.
set -euo pipefail

usage() {
  echo "Usage: bash $0 /path/to/lineage/source" >&2
}

if [[ $# -ne 1 ]]; then
  usage
  exit 2
fi

source_root="$(cd "$1" 2>/dev/null && pwd)" || {
  echo "Error: source tree does not exist: $1" >&2
  exit 2
}
repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
product_dir="$source_root/vendor/daydream"

if [[ ! -f "$source_root/build/envsetup.sh" || ! -d "$source_root/.repo" ]]; then
  echo "Error: $source_root is not a synced Android/LineageOS source tree." >&2
  usage
  exit 2
fi

if [[ -e "$product_dir" ]]; then
  echo "Error: refusing to overwrite existing path: $product_dir" >&2
  echo "Move it aside yourself if you want to replace it, then rerun." >&2
  exit 1
fi

mkdir -p "$product_dir"
cp "$repo_root/lineage/vendor/daydream/AndroidProducts.mk" "$product_dir/"
cp "$repo_root/lineage/vendor/daydream/daydream_oriole.mk" "$product_dir/"

cd "$source_root"
# breakfast obtains the official device configuration/dependencies through
# LineageOS roomservice. Follow the device guide separately for vendor blobs.
source build/envsetup.sh
breakfast oriole

if [[ ! -f "$source_root/vendor/google/oriole/oriole-vendor.mk" ]]; then
  cat >&2 <<'MESSAGE'
Error: extracted Pixel 6 proprietary files were not found at
vendor/google/oriole/oriole-vendor.mk.
Connect an authorized Pixel 6 running the firmware required by the official
LineageOS guide, then run:
  bash /path/to/DayDreamOS/lineage/extract-blobs.sh /path/to/lineage
Then rerun this build script. No device partitions have been modified.
MESSAGE
  exit 1
fi

lunch daydream_oriole-userdebug
mka bacon
