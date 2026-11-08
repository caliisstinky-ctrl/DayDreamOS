# DayDreamOS

DayDreamOS is a Pixel 6 (`oriole`) customization project. The Kotlin/Compose app in `app/` preserves the visual design and settings concepts. It is a companion prototype, not Android SystemUI; simulated toggles do not modify OS behavior.

A minimal LineageOS product wrapper and a non-flashing build script are in [`lineage/`](lineage/README.md). Follow its instructions and the official LineageOS [oriole build guide](https://wiki.lineageos.org/devices/oriole/build/) and [installation guide](https://wiki.lineageos.org/devices/oriole/install/). The ROM has not yet been built or boot-tested, and the customization UI has not been ported into real SystemUI/framework controls.

**Do not flash or sideload `daydream_pixel6_rom_package.zip` or use the legacy installer files.** They are not verified build outputs. The safe bring-up branch disables the old installers. Only install artifacts from a successful, verified build and follow current official device instructions.
