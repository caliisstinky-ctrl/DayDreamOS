#!/usr/bin/env bash
# This legacy script is intentionally disabled. It is not a ROM installer.
set -euo pipefail

cat >&2 <<'MESSAGE'
DayDreamOS: flashing is disabled.
This repository does not contain verified Pixel 6 ROM images. The old
package/scripts are not a functional ROM and must not be flashed. Build a
real image using the official LineageOS oriole guide:
https://wiki.lineageos.org/devices/oriole/build/
Install only verified build outputs using:
https://wiki.lineageos.org/devices/oriole/install/
MESSAGE
exit 1
