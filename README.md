# DayDreamOS

DayDreamOS is a customization project for the Google Pixel 6 (`oriole`). This repository is **not a complete Android ROM source tree**, and it does not contain buildable boot, vendor, or `super` images. The Kotlin application in `app/` is an Android app prototype; it is not Android SystemUI or a replacement operating system.

## Build a real Pixel 6 ROM from LineageOS

Use the official LineageOS source and device-specific instructions. Do not use the legacy installer files in `daydream_pixel6_rom/` or the archive `daydream_pixel6_rom_package.zip` in this repository; they are not a functional ROM package.

1. Follow the [LineageOS build guide for oriole](https://wiki.lineageos.org/devices/oriole/build/) and its linked host setup and proprietary-file instructions. Check the [oriole download page](https://download.lineageos.org/devices/oriole) for current supported releases and firmware requirements.
2. On a supported Linux build host, initialize and sync the LineageOS source branch specified by that guide. The current LineageOS source manifest branch is `lineage-24.0`:

   ```bash
   repo init -u https://github.com/LineageOS/android.git -b lineage-24.0
   repo sync -c -j"$(nproc)"
   ```

3. Follow the device guide to prepare proprietary vendor files from a compatible, official Pixel 6 firmware. Do not substitute files from another device or Android version.
4. From the source root, configure and build using the device guide:

   ```bash
   source build/envsetup.sh
   breakfast oriole
   brunch oriole
   ```

5. Install only images/packages produced by your successful build, and follow the official [oriole installation guide](https://wiki.lineageos.org/devices/oriole/install/). Unlocking and installing an OS can erase data and carries a risk of making the device unbootable. Verify every image and target device before proceeding.

LineageOS device support, required proprietary files, build targets, and installation steps can change. The official device guide is authoritative. This repository does not yet contain a maintained LineageOS patch set or integrated DayDreamOS system customizations; building upstream LineageOS will produce LineageOS, not a fully realized DayDreamOS release.

## Legacy files

The files under `daydream_pixel6_rom/` and `daydream_pixel6_rom_package.zip` were not generated from a successful Android build. The scripts now stop safely rather than flashing. The old archive is retained in Git history/repository contents and must not be sideloaded or flashed. Replace it only with a verified package produced by a real build; do not rename a ZIP or app APK and present it as a ROM.
