# DayDreamOS ROM bring-up

This directory contains a small, out-of-tree LineageOS product wrapper for the Google Pixel 6 (`oriole`). It inherits the official LineageOS device product; it is not a device tree, kernel, vendor tree, or prebuilt ROM. The wrapper currently adds no privileged customization code or unsupported device properties.

## Host prerequisites

Use a supported 64-bit Linux host and satisfy the current LineageOS [build guide](https://wiki.lineageos.org/devices/oriole/build/) requirements (disk, RAM, packages, Java, and platform tools). Follow that guide for the Android source branch, device firmware, and proprietary vendor-file extraction. Do not reuse blobs or firmware from a different device or release.

## Build

1. Clone this repository on the build host.
2. Obtain and sync the LineageOS source as directed by the official oriole build guide. The current source manifest branch is `lineage-24.0`; confirm the branch and exact device prerequisites in the guide before each build.
3. Prepare the required oriole proprietary files exactly as the guide describes. With your Pixel 6 connected and authorized for ADB, you can run this repository's guarded helper:

   ```bash
   bash lineage/extract-blobs.sh /path/to/lineage
   ```

   It verifies that ADB sees an authorized device reporting product `oriole`, then calls the device-maintained LineageOS extractor from the synced source checkout. It reads files from the phone; it does not flash or erase it. Check the current guide for the required stock firmware before extracting.
4. From the DayDreamOS checkout, stage the product wrapper and build:

   ```bash
   bash lineage/build.sh /path/to/lineage
   ```

   The script stages this product wrapper under `vendor/daydream`, runs `breakfast oriole`, selects `daydream_oriole-userdebug`, and invokes `mka bacon`. It does not flash, erase, or otherwise modify a connected phone. It fails instead of overwriting an existing `vendor/daydream` directory and checks for extracted vendor files before starting the build.
5. Install only outputs from a successful build, following the official [oriole installation guide](https://wiki.lineageos.org/devices/oriole/install/). Installation can erase user data and can make a device unbootable if the firmware or package is wrong.

The first integration build may fail until proprietary files and host prerequisites are correctly prepared. This repo has not been built or boot-tested as a ROM. Do not describe a build as working until it has been built and tested on the intended device.

## Keeping the customization work

The existing Kotlin/Compose app in `app/` remains unchanged and is still the home for the existing visual concepts and settings UI. It is an app prototype, not Android SystemUI, and its simulated toggles do not change operating-system behavior. The product wrapper does not claim to implement those controls. Porting the visual options into real ROM settings requires implementing and testing each control in LineageOS framework/SystemUI/device code; hardware controls and spoofing claims should not be enabled without a real, safe implementation. This separation preserves the customization work without falsely presenting mock UI as functional OS features.

The legacy files under `daydream_pixel6_rom/` and `daydream_pixel6_rom_package.zip` are not build outputs and must not be flashed or sideloaded. The scripts and recovery stubs are disabled on the bring-up branch. A ROM package must come from a verified successful build.
