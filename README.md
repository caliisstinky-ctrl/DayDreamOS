<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="assets/daydreamos-banner.svg">
  <source media="(prefers-color-scheme: light)" srcset="assets/daydreamos-banner-light.svg">
  <img alt="DayDreamOS — Your phone, daydreaming." src="assets/daydreamos-banner.svg" width="100%">
</picture>

### Your phone, daydreaming.

![version](https://img.shields.io/badge/version-pre--release-A78BFA?style=flat-square&labelColor=0B0714) ![Android](https://img.shields.io/badge/Android-8.0%2B-A78BFA?style=flat-square&labelColor=0B0714) ![license](https://img.shields.io/badge/license-MIT-A78BFA?style=flat-square&labelColor=0B0714) ![by](https://img.shields.io/badge/by-Cali-FF5CA8?style=flat-square&labelColor=0B0714)

[Status](https://github.com/caliisstinky-ctrl/DayDreamOS) · [Features](#features) · [Install](#install) · [Screenshots](#screenshots) · [Support](#support)

*Vibe coded by Cali + Cali's Musekick.*

</div>

---

## Features

| | |
|---|---|
| **LineageOS base** | Android 17 for Pixel 6 (oriole), clean base, monthly patches underneath. |
| **SleekLauncher built in** | Deep customization out of the box, not bolted on. |
| **Phantom Violet identity** | True-black AMOLED, violet glass, pink micro accent. |
| **Root-friendly** | Magisk-friendly, deep root toolbox in the launcher. |
| **FOSS, no strings** | No proprietary additions of our own. GApps are your choice, flashed separately. |
| **Honest status** | Pre-release: no build to download yet, and this page says so. |

## Install

> [!TIP]
> There is no build yet. Star or watch the repo and check Releases — when a build exists, flashing steps land here first.

## Screenshots

<!-- Real device screenshots go here before publishing. Do not mock these up:
     capture on a Pixel, drop PNGs in assets/screenshots/, and list them below. -->

| Home | Settings | Detail |
|---|---|---|
| _screenshot pending_ | _screenshot pending_ | _screenshot pending_ |

## Honest notes

> [!NOTE]
> Nothing has been compiled, flashed, or tested on hardware yet. Bugs are expected; bricks are what the safety gates exist to prevent.

<details>
<summary><b>Full changelog and deep feature list</b></summary>

> [!WARNING]
> **Pre-release — there is no build to download yet.** DayDreamOS is in
> source-prep: branding, vendor skeleton, local manifest, and build
> runbook are done, and we're waiting on a Crave.io FOSS build server
> application (compiling Android needs ~400 GB disk and 64 GB RAM).
> Nothing has been compiled, flashed, or tested on hardware yet.
> This README describes the plan, honestly labeled — no fake
> screenshots, no fake downloads.

---

## ✨ Highlights

Stock Pixel software is fine. DayDreamOS is for people who want their
phone to feel like *theirs* out of the box, on LineageOS's clean base
with monthly security patches underneath.

| | |
|---|---|
| 🌙 **Dark + pink identity** | Midnight Pink out of the box: near-black OLED surfaces, Dream Pink (`#FF5C9E`) accent, Material You seeded to match, matching wallpapers and boot animation |
| 🏠 **Sleek Launcher built in** | `com.sleeklauncher.app` as the default home app — multi-page home, folders, drawer categories, gestures, icon shapes, badges, 15 customizable welcome widgets, theme presets |
| 💡 **Edge lighting** | Notification edge glow with styles, per-app colors, and keyword filters — ships in the launcher first, may graduate to a system service |
| ⚡ **Charge animations** | Plug-in animation with percentage and time-to-full, instead of a boring battery icon |
| 🔓 **Root-friendly** | `userdebug` build, Magisk-friendly, deep root toolbox in the launcher. No anti-root nonsense |
| 🕊️ **FOSS, no strings** | Source public, no proprietary additions of our own. Google apps are *not* included — flash a GApps package separately if you want them, same as LineageOS |

### 🌀 Planned wild features *(spec'd, not built)*

The tame list above is v1's floor, not the ceiling. The full wild
backlog — each feature specced with where it lives in the tree,
privilege needed, difficulty, phase, and a non-ROM fallback — is in
[`WILD_FEATURES.md`](WILD_FEATURES.md). Headliners, all **planned**:

| | |
|---|---|
| 👻 **El Phantom arcade + Phantom Coins** | Arcade baked into the ROM/launcher, one coin balance across OS + arcade, add-on shop (cosmetics only — base stays free, coins never sold) |
| 🍡 **Cali, system-wide** | Marshmallow mascot (low taper fade, gold Jesus piece, Cadillac-emblem shoes, Nothing earbuds): home widget, lockscreen/AOD cameos, charge-animation star, unlockable outfits |
| 💊 **Dream Capsule** | Dynamic Island-style pill around the punch-hole: music + EQ, timer, call, recording, coin earns |
| 🪭 **Hold-Back fan menu + edge sidebar** | 3-slot radial actions, sidebar with drag-to-floating-window |
| 🎨 **Themed icons for all apps + transition picker** | Generated monochrome icons even for third-party apps, icon shape lab, app/page transition styles with live preview |
| 🌈 **Monet-max** | DerpFest-depth dynamic color with a DayDream look: Settings app, SystemUI, QS tiles, lockscreen, volume panel, power menu, and launcher all follow one palette — palette styles (Tonal Spot, Vibrant, Expressive, Fruit Salad, Rainbow, Monochrome…), wallpaper extraction or custom seed, intensity presets, per-surface toggles, Iconify-grade controls built into the Dream hub, and **Pink Lock** (seed pinned to Dream Pink, dark+pink by default). Spec: `WILD_FEATURES.md` §29 |
| 🕹️ **Dream Game Space + privacy extras** | Per-game profiles, FPS/thermal overlay, sensor/clipboard access timeline |
| 🧭 **Best steals, credited** | Niagara Wave Alphabet + inline notifications, DerpFest Caddy drawer + wallpaper carousel, BlueOS resizable folders + frosted widgets, crDroid live-preview pickers |

Phasing is honest: **v1** = launcher/priv-app/overlay level (most of it
also ships in the Sleek Launcher APK on any ROM), **v2** = SystemUI-native
(edge lighting, charge, capsule, AOD), **later** = framework/recents work.
None of it jumps the queue ahead of a stock LineageOS build that boots.

## 🖼️ Showcase

Wallpaper pack (1080×2400, made for the Pixel 6). **Aurora** is the
default home + lock screen; all three ship in the ROM.

| Aurora *(default)* | Contour Moon | Nebula Halo |
|:---:|:---:|:---:|
| <img src="branding/wallpapers/daydream-aurora.svg" alt="Aurora wallpaper — pink aurora ribbon over black" width="220" /> | <img src="branding/wallpapers/daydream-contour-moon.svg" alt="Contour Moon wallpaper — thin pink contour waves and crescent" width="220" /> | <img src="branding/wallpapers/daydream-nebula-halo.svg" alt="Nebula Halo wallpaper — plum nebula with pink halo ring" width="220" /> |
| Pink aurora ribbon over black | Thin pink contour waves + crescent | Plum nebula, pink halo ring |

Boot animation: crescent + star fade-in with a gentle pulse loop —
keyframe at the top of this page. Full identity guide:
[`branding/BRANDING.md`](branding/BRANDING.md).

> Repo art is embedded as SVG previews so it renders on GitHub. The
> full-res PNG originals and ready-to-test `bootanimation.zip` are kept
> with the local source and will ship in the ROM build later.

*Real screenshots will land here after the first bootable build —
until then, the art above is exactly what it claims to be: wallpapers
and a boot keyframe, not UI mockups.*

## 📱 Device support

One device, done properly, before any expansion talk.

| Device | Codename | SoC | Base | Status |
|---|---|---|---|---|
| Google Pixel 6 | `oriole` | Tensor GS101 | LineageOS 24.0 (Android 17) | 🟡 Source prep — awaiting first build |

- **Device tree:** `LineageOS/android_device_google_raviole` (the
  `oriole` repo is a stub that points here) +
  `LineageOS/android_device_google_gs101` SoC-common tree
- **Kernel:** prebuilt 6.1 from
  `LineageOS/android_device_google_raviole-kernels`, fetched
  automatically by `breakfast oriole`
- **Vendor blobs:** extracted from device (official route) or
  `TheMuppets/proprietary_vendor_google_oriole` (community shortcut)
- **Build variant:** `userdebug` (LineageOS standard; rooted debugging
  available, SELinux enforcing)
- **Bootloader:** stays unlocked, like official LineageOS. No relock
  support in v1 — relocking with custom keys is possible on Pixels but
  high-risk and explicitly out of scope for now

> [!CAUTION]
> Only ever flash files built for `oriole` on a Pixel 6. `raven`
> (Pixel 6 Pro) files can leave it unbootable.

## 🚧 Status & roadmap

| Milestone | State |
|---|---|
| Vision, branding pack, wallpapers, boot animation | ✅ Done |
| Vendor skeleton, local manifest, build script, runbook | ✅ Done |
| Crave.io FOSS build server application | 🟡 Submitted — waiting on reply |
| First stock LineageOS 24.0 build (sanity check) | ⏳ Blocked on build server |
| DayDreamOS layer: launcher, theme, wallpapers, boot anim | ⏳ After first build |
| Wild features v1 (arcade/coins, Cali, steals — `WILD_FEATURES.md`) | 📋 Specced — after v1 layer boots |
| Wild features v2 (SystemUI: capsule, edge/charge native, AOD) | 📋 Specced — one per build, later |
| Monet-max (Settings/SystemUI/QS/lockscreen/volume/power/launcher dynamic color, Pink Lock — `WILD_FEATURES.md` §29) | 📋 Specced — v1 app/RRO, v2 Settings/SystemUI patches, later framework |
| Flash-test on a real Pixel 6, fix what breaks | ⏳ After first build |
| Signed public release + OTA | ⏳ Later — keys generated once, backed up properly |

Flash-safety gates (bugs expected, bricks avoided): [`FLASH_SAFETY.md`](FLASH_SAFETY.md) ·
Full road: [`CHECKLIST.md`](CHECKLIST.md) ·
First-build day playbook: [`FIRST_BUILD_PLAYBOOK.md`](FIRST_BUILD_PLAYBOOK.md) ·
Launcher integration notes: [`SLEEK_LAUNCHER_ROM_NOTES.md`](SLEEK_LAUNCHER_ROM_NOTES.md)

## 📲 Install (when builds exist)

There is nothing to install yet. When the first build lands, the flow
will follow the official LineageOS route — summary below, full detail
and brick warnings in [`BUILD.md`](BUILD.md). Always re-verify against
the [official LineageOS install page for oriole](https://wiki.lineageos.org/devices/oriole/install/)
before flashing anything.

<details>
<summary><b>Planned install flow (summary)</b></summary>

**Prerequisites**

- Google Pixel 6 (`oriole`) on **Android 17 stock, latest security
  update**, booted once on stock (calls/SMS/VoLTE verified)
- Unlocked bootloader (unlocking wipes data — back up everything)
- `adb` + `fastboot` on your computer

**Steps**

1. Back up everything. Unlocking and first install wipe the phone.
2. `adb -d reboot bootloader`, then `fastboot flashing unlock` (once).
3. Flash the additional partitions + recovery:
   `fastboot flash boot boot.img`, `fastboot flash dtbo dtbo.img`,
   reboot to bootloader, `fastboot flash vendor_boot vendor_boot.img`.
4. Reboot to Recovery → **Factory Reset → Format data / factory reset**.
5. **Apply update → Apply from ADB**, then
   `adb -d sideload <DayDreamOS zip>` (~47% / `Total xfer: 1.00x`
   means success). Sideload GApps now if you want them.
6. Reboot system. First boot can take up to 15 minutes.

</details>

> [!IMPORTANT]
> Flashing custom firmware can void your warranty and, done wrong,
> permanently damage your phone. You are choosing to make these
> modifications — research first, back up, and flash at your own risk.

## 🛠️ Build it yourself

Needs an x86_64 Linux machine with **64 GB RAM** and **400 GB free
disk** (SSD strongly recommended), or a Crave.io FOSS build server /
rented cloud VM. Full runbook, signing, and flashing detail:
[`BUILD.md`](BUILD.md).

```bash
repo init -u https://github.com/LineageOS/android.git -b lineage-24.0 --git-lfs --no-clone-bundle
mkdir -p .repo/local_manifests
cp /path/to/daydreamos/local_manifests/daydreamos.xml .repo/local_manifests/
repo sync -c -j"$(nproc)"

source build/envsetup.sh
breakfast oriole          # fetches device trees, sets lunch target
brunch oriole             # build + OTA zip
```

Or use the parameterized script: `scripts/build.sh --help`.

## 🗂️ Repository layout

```
daydreamos/
├── README.md                     this file
├── BUILD.md                      build / flash / signing runbook
├── CHECKLIST.md                  today → first bootable build
├── FIRST_BUILD_PLAYBOOK.md       Crave approval-day playbook
├── SLEEK_LAUNCHER_ROM_NOTES.md   launcher-in-ROM integration notes
├── WILD_FEATURES.md              wild OS features spec (planned, phased)
├── FLASH_SAFETY.md               brick-prevention gates + rescue path
├── branding/
│   ├── BRANDING.md               visual identity guide
│   ├── wallpapers/               Aurora (default), Contour Moon, Nebula Halo
│   └── bootanimation/            keyframe + ready-to-test bootanimation.zip
├── local_manifests/
│   └── daydreamos.xml            extra repos for .repo/local_manifests/
├── vendor/daydreamos/            vendor additions skeleton (merge into tree)
│   ├── config/common.mk          product packages + properties
│   ├── config/wild_features.mk   wild-features packaging stub (inactive)
│   ├── config/monet_max.mk       Monet-max packaging stub (inactive, §29)
│   ├── features/                 wild-features stub index
│   ├── permissions/              priv-app allowlist template (inactive)
│   ├── overlay/                  resource overlay notes
│   ├── bootanimation/            boot animation placeholder
│   └── sepolicy/                 SELinux policy placeholder
├── patches/                      planned patch list with risk notes
└── scripts/build.sh              parameterized build script
```

## 🙏 Credits

- **LineageOS team** and the oriole maintainer (**mikeioannina**) for
  the base this stands on
- **TheMuppets** for vendor blob mirrors
- **AOSP / Google** for Android and the Pixel 6 device trees
- Sleek Launcher and DayDreamOS customization: vibe coded by
  caliisstinky-ctrl with **Muse, your personal agent**

If you use this project or any part of it in your own ROM, give proper
credits — and keep them upstream, too.

## ☕ Support

DayDreamOS is free and open source. If you want to help keep development
(and Muse credits) topped up, you can tip on Ko-fi:
**[ko-fi.com/funsizedcali](https://ko-fi.com/funsizedcali)**.
No pressure — stars, testing, and bug reports help just as much.

## 📄 License

DayDreamOS additions are intended to be free and open source.
Upstream components keep their own licenses: most of AOSP/LineageOS is
Apache-2.0, the Linux kernel is GPL-2.0, and proprietary vendor blobs
remain under their owners' terms and are not redistributed as source.
A formal LICENSE file for the DayDreamOS additions will be added
before the first public release; until then, treat this as
source-available prep work.

---

<div align="center">

🌙 **DayDreamOS Aurora** — first release codename, when it earns it.

*Vibe coded with Muse, your personal agent.*

</div>

</details>

<details>
<summary><b>Credits and inspirations</b></summary>

LineageOS, DerpFest, Evolution X, and Resurrection Remix — feature patterns studied, identity original.

Design system: Phantom Violet AMOLED — true black, violet glass, purple
accent, pink micro accent only.

</details>

## Support

Free and open source, forever. If it helps you, a tip helps fund more
build time: [ko-fi.com/funsizedcali](https://ko-fi.com/funsizedcali)

## License

MIT © 2026 Cali
