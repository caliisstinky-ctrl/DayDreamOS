# DayDreamOS

A FOSS Android 17 ROM for the Google Pixel 6 (`oriole`), based on
LineageOS 24.0, with a sleek dark + pink identity and Sleek Launcher as the
default home app.

> Vibe coded by caliisstinky-ctrl with Muse, your personal agent.

## Vision

Stock Pixel software is fine. DayDreamOS is for people who want their phone
to feel like *theirs* out of the box: dark by default, pink accents, a
launcher with real customization, and the fun stuff (edge lighting, charge
animations, welcome widgets) built in instead of bolted on — while staying
free and open source, with LineageOS's clean base and monthly security
patches underneath.

## Base

- **Upstream:** LineageOS 24.0 (Android 17), branch `lineage-24.0`
- **Device:** Google Pixel 6, codename `oriole` (Tensor GS101)
  - Device tree: `LineageOS/android_device_google_raviole` (the `oriole`
    repo is a stub that points here), plus
    `LineageOS/android_device_google_gs101` SoC-common tree
  - Prebuilt kernel: `LineageOS/android_device_google_raviole-kernels`
    (kernel 6.1), fetched automatically by `breakfast oriole`
  - Vendor blobs: extracted from device (official route) or
    `TheMuppets/proprietary_vendor_google_oriole` (community shortcut)
- **Build variant:** `userdebug` (LineageOS standard; rooted debugging
  available, SELinux enforcing)
- **Bootloader:** stays unlocked, like official LineageOS. No relock
  support in v1 — relocking with custom keys is possible on Pixels but
  high-risk and explicitly out of scope for now.

## Planned features

- **Sleek Launcher** (`com.sleeklauncher.app`) as the default home app:
  multi-page home, folders, drawer categories, gestures, icon shapes,
  badges, 15 customizable welcome widgets, theme presets
- **Dark + pink defaults:** Midnight Pink theme out of the box, dark mode
  on, pink accent, matching wallpapers and boot animation
- **Edge lighting** for notifications (styles, per-app colors, keyword
  filters) — ships in the launcher first; may graduate to a system service
- **Charge animations** on plug-in with percentage and time-to-full
- **Root-friendly:** userdebug build, Magisk-friendly, deep root toolbox in
  the launcher; no anti-root nonsense
- **FOSS:** source public, no proprietary additions of our own; Google apps
  are *not* included (flash a GApps package separately if you want them,
  same as LineageOS)

## Status

**Source prep.** The vendor skeleton, local manifest, build script, and
runbook in this repo are ready. There is no build yet: compiling Android
needs ~400 GB disk and 64 GB RAM, so DayDreamOS is waiting on a build
server (Crave.io FOSS application drafted, see `CRAVE_APPLICATION.md`) or a
rented cloud machine. Nothing here has been flashed or tested on hardware.

See `CHECKLIST.md` for the road to the first bootable build and
`BUILD.md` for the full runbook.

## Repository layout

```
daydreamos/
├── README.md                  this file
├── CRAVE_APPLICATION.md       ready-to-paste build server application
├── BUILD.md                   build/flash/signing runbook
├── CHECKLIST.md               today → first bootable build
├── local_manifests/
│   └── daydreamos.xml         extra repos for .repo/local_manifests/
├── vendor/daydreamos/         vendor additions skeleton (merge into tree)
│   ├── config/common.mk       product packages + properties
│   ├── overlay/               resource overlay notes
│   ├── bootanimation/         boot animation placeholder
│   └── sepolicy/              SELinux policy placeholder
├── patches/                   planned patch list with risk notes
└── scripts/build.sh           parameterized build script
```

## Credits

- LineageOS team and the oriole maintainer (mikeioannina) for the base
- TheMuppets for vendor blob mirrors
- Sleek Launcher and DayDreamOS customization: vibe coded with Muse,
  your personal agent

## License

DayDreamOS additions are intended to be free and open source. Upstream
components keep their own licenses: most of AOSP/LineageOS is Apache-2.0,
the Linux kernel is GPL-2.0, and proprietary vendor blobs remain under
their owners' terms and are not redistributed as source. A formal LICENSE
file for the DayDreamOS additions will be added before the first public
release; until then, treat this as source-available prep work.
