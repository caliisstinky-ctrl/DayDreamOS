# SleekOS — Developer Build Brief

**Device:** Google Pixel 6 (`oriole`) only  
**Base:** LineageOS 24.0 / Android 17  
**Goal:** Stable, very customizable ROM with Evolution X + Resurrected Remix + DerpFest-inspired customization depth, implemented originally. Phantom Violet, darker, clean, eye-pleasing. Pink is a micro-accent only.  
**Credit:** Cali only. Never Cali's full name in ROM, repo, settings, or release notes.  
**Status:** No SleekOS build has been compiled or flashed yet. This brief is the contract for the first paid build.

> Bootability beats features. If a feature risks SystemUI, Settings, telephony, camera, fingerprint, or boot, it moves to a later phase or gets cut. No fake toggles. Every setting must visibly work or not ship.

---

## 1. Base choice — locked

Use the working official base, do not invent a device bring-up:

- Manifest: `https://github.com/LineageOS/android.git`
- Branch: `lineage-24.0`
- Init: `repo init -u https://github.com/LineageOS/android.git -b lineage-24.0 --git-lfs --no-clone-bundle`
- Device: `breakfast oriole`, then `brunch oriole`
- Device chain via roomservice: `android_device_google_oriole` stub → `android_device_google_raviole` → `android_device_google_gs101` + `android_device_google_raviole-kernels` prebuilt kernel.
- Vendor blobs, one source only:
  - Preferred for reproducibility: `TheMuppets/proprietary_vendor_google_oriole`, branch `lineage-24.0`, path `vendor/google/oriole`; or
  - Extract from a device running matching LineageOS 24.0 with `./extract-files.py`.
  - Never mix both into `vendor/google/oriole`.
- Do **not** add `android_device_google_gs-common`; it has no `lineage-24.0` branch and is not in the 24.0 dependency chain.
- Build machine: x86_64 Linux, 64 GB RAM, 400 GB free disk minimum, more for ccache/logs.
- Variant: `userdebug`, SELinux **enforcing**. Never `eng`, never permissive.

LineageOS 24.0 is the Android 17 branch and `oriole` is an officially supported device with current weekly builds, so Phase 1 is proving the stock base, not porting a device tree.

---

## 2. Removed / deferred — things that make ROMs not work

These are **out of the first paid build**. Do not add them to “be helpful.”

| Removed / deferred | Why | When it can return |
|---|---|---|
| AVB custom keys, bootloader relock, vbmeta changes | Highest brick risk; wrong key/vbmeta can make the phone unbootable | Separate later project with factory-image rescue proven |
| SELinux permissive, broad `allow` rules, `audit2allow` dumps | Hides real denials, breaks LineageOS charter, security hole | Never ship permissive; narrow rules only from real `avc: denied` logs |
| Play Integrity / Tricky Store / keybox / fingerprint spoofing promises | Cannot be guaranteed, breaks with Google changes, legal/ToS risk | Never promise; document as unsupported |
| Prebuilt Magisk/root baked in, root required for normal use | Root assumptions break banking, OTA, and clean-flash testing | ROM must work unrooted; user may root after |
| GApps baked into the ROM zip | Conflicts, permission loops if flashed after first boot, licensing | Vanilla build; optional separate Android 17 GApps sideloaded before first boot |
| Removing Trebuchet/QuickStep before SleekLauncher is proven as HOME | Can leave no launcher / broken recents gesture | Keep stock launcher installed; Sleek default only after recents/home test |
| SleekLauncher as priv-app with guessed signature permissions | Wrong privapp allowlist can bootloop or silently deny | Start as normal system/product app; priv-app only with verified permissions |
| Framework input/WM hooks: fan menu, native sidebar floating windows, transition picker, Dream Capsule | Framework patches are bootloop and upgrade-breakage magnets | Phase 4+, one patch per build |
| Native SystemUI edge-lighting service, AOD doze rewrite, screenshot/clipboard framework extras | SystemUI crash loops lock users out | Launcher/app versions first; native later, one surface per build |
| Per-app Hz/dark enforcement, per-app Monet seed, true chroma slider | Framework palette/display patches, high regression risk | Later phase with before/after tests |
| Kernel source build / custom kernel | Tree uses prebuilt raviole kernel; custom kernel adds boot risk | Only after stock-kernel ROM is stable |
| OTA server + release signing in first build | Key loss = no OTA path; wrong keys = sideload refusal | Test-keys first; release keys generated once, backed up encrypted/offline, before public release |
| Copied Evolution X / Resurrected Remix / DerpFest code, art, QS packs, settings layouts | License and originality risk | Inspiration/patterns only; original code and art, credits in About |
| Arcade, coins, shop, mascot economy in ROM v1 | Scope creep, delays bootable ROM | Launcher-only later; never blocks ROM |
| Animated QS header via heavy video decode in SystemUI | Battery, jank, SystemUI crash risk | Phase 3 with frame cap, pause on shade close, static fallback |

Existing audit notes: `vendor/sleekos/config/wild_features.mk` and `monet_max.mk` are stubs and must stay un-inherited until each piece is verified in-tree. Overlay skeletons have unverified resource names; enable one overlay per build. `common.mk` currently adds `SleekLauncher` to `PRODUCT_PACKAGES`, so the builder must provide a real module with that exact name or remove that line for Phase 1.

---

## 2A. First-touch defaults — options that touch the whole ROM first

Cali's meaning of **defaults**: the first-touch customization options users usually change first after flashing any ROM. These are not merely “standard options all ROMs include”; they are the options that immediately shape the whole ROM feel — home screen, color, shade, lockscreen, motion, sound, and daily navigation. Builder must prioritize them in this order, surface them early in Settings/Sleek hub search, and make first boot already feel like SleekOS before the user changes anything.

**Cali rule: modifications default off unless changed by user; essentials on.** Fresh install must feel clean, dark, and finished — not a Christmas tree. Upgrades must never reset user-changed values. Every first-touch option needs reset-to-default, Settings search indexing, backup/restore coverage, and a visible effect. If it cannot be wired visibly and safely in its phase, cut the toggle and list it as deferred. No dead settings, no placeholder switches, no settings that only change a property nothing reads.

| Priority | First-touch area | Options users touch first | Default state | Phase | Boot risk |
|---:|---|---|---|---|---|
| 1 | Launcher / home | SleekLauncher default HOME, grid, dock, drawer style, swipe-up drawer, home search, widgets, folders, icon/label size, edge spacing | SleekLauncher default with stock fallback, clean grid, modifications off | 2 | Low–Med |
| 2 | Wallpaper | Built-in Phantom Violet packs, home/lock/both apply, blur/dim, palette readout, daily/rotate optional | Phantom Violet wallpaper on, rotate off | 2 | Low |
| 3 | Monet / accent | Monet seed/style/contrast, wallpaper color source, accent picker, Pink Lock identity option | Monet on from wallpaper, pink micro only | 2 | Low–Med |
| 4 | Dark / AMOLED | Dark mode, pure-black AMOLED, per-app dark later, schedule | Dark on, pure-black available | 2 | Low |
| 5 | Icon shape / themed icons | Icon shape picker, themed icons home/drawer/dock, icon packs | Phantom Violet shape + themed icons on, packs optional | 2 | Low |
| 6 | App drawer / search | Drawer grid/list, categories, search position/style, alphabet rail, hidden apps, recent/frequent | Clean drawer + search on, extras off | 2–3 | Low–Med |
| 7 | Status bar | Clock position/format/seconds/date, battery icon/bar/percentage, network traffic, icon style/visibility, privacy indicators | Clock stock-clean, battery % on, traffic/seconds/logo off | 3 | Low–Med |
| 8 | QS layout / tiles | Tile edit, columns/rows, tile shape/labels, brightness slider style/position, footer, media player, quick/smart pulldown | Stock-clean layout, brightness on, extras off | 3 | Med |
| 9 | QS header banner | Static/time-of-day/custom/animated banner, height/opacity/blur/dim/fade/tint, collections | Tasteful static Phantom Violet banner on, animated off | 3 | Med |
| 10 | Lock clock / shortcuts | Clock styles/color/size/position, date, shortcuts, media art, fingerprint animation, lock wallpaper blur | Phantom Violet clock on, shortcuts stock, extras off | 3 | Med |
| 11 | Navigation gestures | Gesture/button nav, back arrow style/color/size, gesture height/sensitivity, pill hide, flush bottom | Gesture nav on, flush bottom, custom arrow off | 3 | Med |
| 12 | Edge lighting | Styles, palettes, per-app colors, keyword filters, auto-fit + sliders, always-on edge, strobe cap | Off | 3 | Med |
| 13 | Boot animation | Picker, preview, import validation, sound toggle | Phantom Violet default on, sound off | 2 | Low |
| 14 | Settings banner / theme | Settings banner art, category icons, Sleek hub, search, dashboard summaries, reset/export/import | Banner + hub on, layout stock-clean | 2 | Low–Med |
| 15 | Font | Font picker, size/weight where safe, open-licensed fonts only | Phantom Violet default font on | 2 | Low |
| 16 | Display size | Display size, font scale, smallest-width guardrails, cutout hide/force apps | Stock size, force-cutout off | 2–3 | Low–Med |
| 17 | Refresh rate | 60/90/auto, per-app refresh later, battery guard | 90 Hz auto | 2–4 | Low–Med |
| 18 | AOD / ambient | AOD styles, always-on vs wake-on-notification, edge pulse, charging info, burn-in shift | AOD off or wake-only, edge pulse off | 3–4 | Med |
| 19 | Charging animation | Animation styles, percentage/time-to-full, lock/AOD charging info, sound toggle | Tasteful animation on, sound off | 3 | Low–Med |
| 20 | Power menu | Layout, screenshot/partial, torch, reboot/recovery/bootloader, Monet tint, banner | Stock + screenshot on, advanced reboot off | 3 | Low–Med |
| 21 | Recents | Clear-all position, memory info, blur, icon/labels, split-screen shortcuts | Stock, clear-all on, extras off | 3–4 | Med |
| 22 | Notification style | Heads-up controls, snooze, counters, colored notifications, edge light per app, pocket mode | Stock heads-up on, counters/edge off | 3–4 | Med |
| 23 | Sound / vibration | Ring/notification/alarm packs, vibration patterns/intensity, charging sound, touch sounds, volume dialog, media steps | Stock sounds, custom off | 2–4 | Low |
| 24 | Backup / restore | Export/import Sleek customization, per-section select, preview/validator, rollback snapshot | Available, never auto-applies | 2 | Low |
| 25 | Root module Web UIs | Built-in Magisk/KernelSU/APatch module Web UI host in SleekLauncher Settings Root tab + long-press blank home → Module Web UIs; ROM Settings hub link where feasible | Off / empty until user roots and taps; ROM works unrooted | 2–3 | Low–Med |
| 26 | Integrity diagnostics | Diagnostic-only integrity test in same Root tab/home-menu family: clean output, plain failure list, copy report, legitimate attempt-fix actions, keybox/attestation failure opens installed Module Web UIs list | Off until user taps Test; no verdict spoofing or keybox provisioning | 2–3 | Low |
| 27 | Banner + settings-menu animation | Animated Phantom Violet banners in Settings/Sleek hub, QS, lock, boot surfaces; settings category/menu transitions, banner parallax/shimmer, QS tile/header motion, lock-clock/charging motion | Subtle Settings/hub motion on, heavy/looping effects off, reduced-motion respected | 2–3 | Low–Med |

First-touch acceptance test: after clean flash, within five minutes a user can change launcher/home feel, wallpaper, Monet/accent, dark/AMOLED, icon shape, status bar, QS layout/header, lock clock, navigation, and Settings theme without hunting through buried menus — and every change visibly applies, survives reboot, exports/restores, and resets cleanly.
---

## 3. Feature spec — Evolution X × Resurrected Remix × DerpFest depth, original implementation

Design law: **Phantom Violet AMOLED** — true black, violet glass surfaces, purple accent, pink micro dot/tick/slider-tip only, Monet/user color kept, darker clean eye-pleasing, modifications default off unless changed by user, settings must visibly do something, detailed plain-English debug report default where applicable.

### Phase 1 — Stock Lineage boot proof
No SleekOS patches, no vendor config, no SleekLauncher, no branding.
- Clean `brunch oriole` from `lineage-24.0`.
- Flashable zip + `boot.img` + `dtbo.img` + `vendor_boot.img` from same build.
- Boots to setup, Wi-Fi, SIM/calls/SMS, camera, fingerprint, Bluetooth, audio, charging verified or honestly reported untested.

### Phase 2 — Theming, Settings, Monet, default apps
Low-risk, high-identity layer. One logical change per build, boot-test after each.
- **Default art:** original Phantom Violet wallpapers, lock/home defaults, Settings banner art, About banner, boot animation zip validated (`desc.txt`, stored entries, resolution), charging animation assets.
- **Monet everywhere:** framework, Settings, SystemUI, QS, lockscreen, volume, power menu, launcher consume one palette. Seed/style defaults, wallpaper color source, dark default, pure-black option, contrast where tree supports it, Pink Lock identity option. Verify every Settings page that ignores dynamic roles; fix page-group by page-group.
- **Settings app customization:** Dream/Sleek settings hub inside system Settings, banner header with art, category icons, search indexing, summaries that match actual state, no dead toggles, reset-to-defaults, export/import Sleek settings.
- **SleekLauncher default:** built as system/product app, HOME role default, stock launcher kept as fallback until recents/gesture test passes. SleekBoard optional preinstalled, never forced as default IME on first boot.
- **Wallpaper picker:** built-in original packs, categories, favorites, apply home/lock/both, blur/dim, palette readout.
- **Icon shapes / themed icons:** shape picker, themed-icon support extended where safe, per-surface toggles.
- **Fonts/icon packs:** font picker with original/open-licensed fonts only, icon-pack support in launcher, no proprietary font packs.
- **Magisk module Web UI host:** see dedicated spec below. Ships only after Phase 1 stock boot proof and SleekLauncher HOME/recents are proven; feature-flagged, default off/empty on unrooted installs, never a reason to bake in root.
- **Integrity diagnostics:** see dedicated spec below. Diagnostic-only, same Root tab/home-menu family as Module Web UIs; no Play Integrity verdict spoofing, no keybox fetching/installing/configuring, no promises that banking/payment apps will pass.
- **Animated banners + settings-menu motion:** see dedicated spec below. Subtle Phantom Violet banner animation in Settings/Sleek hub and smooth settings category/menu transitions in Phase 2; QS/lock/boot animated surfaces join in Phase 3, one surface per build, static fallback everywhere.

#### Magisk / KernelSU / APatch module Web UI host — Concept 3 placement

Cali chose **Concept 3** on Dec 26, 2026 because KernelSU's WebUI and WebUI X Portable do not work well for him. SleekOS/SleekLauncher must provide a built-in replacement host for using installed root modules' Web UIs. This is an app/launcher-level feature, not a framework or SystemUI patch, and it must never block boot, setup, HOME, recents, or unrooted daily use.

**Placement (locked):**
- SleekLauncher **Settings → Root tab** with a **Module Web UIs** section: module list, search, status, options.
- Long-press blank home → **Module Web UIs**, opening the same surface/list.
- ROM Settings customization/Sleek hub links to the same surface where feasible without duplicating state or adding a second implementation.
- No edge/pie-only placement as the primary route; those may be optional shortcuts later only if Cali asks.

**Discovery and use:**
- Discover installed Magisk/KernelSU/APatch modules that expose `webroot/index.html` (for example under the root solution's module directory, such as `/data/adb/modules/<module-id>/webroot/index.html` where readable after explicit root grant). Do not hard-code one root solution only; report which root solution/module path was detected.
- List/search modules with name, id, version, author/description where module metadata provides it, enabled/disabled state where safely readable, and Web UI availability. Modules without `webroot/index.html` are labeled plainly as “No Web UI” rather than hidden silently or shown as broken.
- Open/use module Web UIs inside SleekLauncher WebView with Phantom Violet chrome: back, refresh, close, module title/status, loading/error states. Local assets (HTML/CSS/JS/images/fonts) must load correctly relative to the module webroot.
- Support common module WebUI JavaScript bridge expectations safely: module info/status, toast, and whitelisted/confirmed exec/spawn-style actions only where the module page requests them. No arbitrary shell bridge. Dangerous actions require an explicit confirmation naming the module and action/command summary before execution.
- Debug report records host version, detected root solution, module count, last opened module id, bridge denials, and plain errors — never credentials, tokens, or module secrets.

**Security / ROM rules:**
- Root only on explicit user tap/grant. No background `su`, no root prompt on boot, launcher start, home long-press, Settings open, or Root tab open; prompt only when the user taps scan/open/action that needs root.
- No baked-in Magisk/root, no root required for normal ROM use, no Play Integrity/keybox promises. ROM must boot and work unrooted; the host shows an honest empty/unrooted state.
- SELinux stays **enforcing**. No permissive mode, no broad `allow` rules, no `audit2allow` dump to make the host work. If a narrow policy is truly required, it must come from real `avc: denied` logs, be reviewed, and be delivered as a patch with rationale.
- Path validation: module ids and webroot paths are validated/canonicalized; `..`, symlink escapes, absolute-path tricks, and files outside the selected module webroot are blocked. Local files only by default; remote network content from module pages is blocked or explicitly confirmed per module, never silently loaded.
- WebView hardening: JavaScript only for local module pages, file access scoped to the selected webroot, no universal file access, no mixed content, downloads/uploads only with explicit user action, clear cache/cookies per module available.
- Modifications default off: host does not auto-open modules, auto-run module scripts, auto-grant bridge actions, or change module state on discovery. Enable/disable/remove module actions, if offered later, are separate confirmed actions and not required for v1 host.

**Acceptance tests for this feature:** module with `webroot/index.html` opens and its local assets load; module without webroot is labeled “No Web UI”; denied root shows a plain error and returns safely; path-traversal/symlink escape attempts are blocked; dangerous bridge action shows confirmation and cancel does nothing; back/refresh/close work; ROM boots, setup completes, SleekLauncher HOME/recents work, and the Root tab/home-menu entry are harmless with no root installed.

#### Integrity diagnostics — diagnostic-only, same Root family

Cali wants the same integrity options in the ROM on Dec 26, 2026: test integrity, clean failure output, a list of what it sees failing, an attempt-to-fix button, and keybox failure opening a keybox module they already have installed. Ship this as **diagnostics and legitimate next steps only**. It is not a Play Integrity bypass, not a verdict spoofer, and not a keybox provisioner.

**Placement:** same family as Module Web UIs Concept 3 — SleekLauncher **Settings → Root tab → Integrity** section, reachable from long-press blank home menu family (Module Web UIs / Integrity), ROM Settings/Sleek hub link where feasible. Default off/idle until user taps **Test integrity**; no background checks, no root prompt on tab/menu open.

**Test integrity (legitimate local signals only):**
- Report clean, plain-English output with pass / fail / unknown per signal and a short failure list naming exactly what was observed. No raw stack traces as the primary UI; detailed debug report copyable on demand.
- Signals may include, where legitimately readable without spoofing: build type (`userdebug`), bootloader lock state as reported by system properties, verified-boot state as reported, SELinux enforcing/permissive, root solution/module presence the user explicitly grants access to read, Play Protect / Play Store device certification status surfaces Android exposes, security patch level, and attestation/keybox-related failure wording only as “attestation/keybox check failed or unavailable” when a legitimate local signal reports it.
- Do not call private Google APIs to fabricate verdicts, do not spoof fingerprints/props, do not hide root, do not clear app data to reset integrity standing, and do not present unknown signals as passes. Copy report excludes credentials, tokens, keybox material, and module secrets.

**Attempt to fix button — legitimate actions only:**
- Opens Play Protect / Play Store certification help surfaces Android provides, Android security settings, reboot prompt, retest button, and the **Module Web UIs list** so the user can choose an already-installed module themselves.
- **Keybox/attestation failure:** button labeled plainly, e.g. “Open installed module Web UIs”, opens the Module Web UIs list filtered to installed modules that expose `webroot/index.html`. The user chooses what to open. SleekOS does not identify, recommend, fetch, install, configure, or update keyboxes or spoofing modules, and does not guarantee any module will change a verdict.
- No one-tap “fix integrity” claim. Wording must say attempt/next steps, show what will open before opening it, and retest after return so the user sees whether anything actually changed.

**Acceptance tests for this feature:** Test integrity produces clean pass/fail/unknown output and a plain failure list on rooted and unrooted installs; copy report contains no secrets; attempt-fix opens only legitimate settings/help/reboot/retest/Module Web UIs surfaces; keybox/attestation failure button opens installed webroot module list and nothing is downloaded/configured automatically; no fingerprint/prop spoofing, root hiding, data-clearing, or verdict promises in code, settings copy, or release notes; SELinux enforcing and ROM works unrooted.

#### Animated banners + settings-menu motion

Cali wants animations with banners and the settings menu on Dec 26, 2026. Motion is identity, not decoration spam: Phantom Violet AMOLED, violet glass, purple accent, pink micro dot/tick only, original art/code, Monet-aware where safe. Every animated surface ships with a static fallback that looks finished on its own.

**Surfaces and phasing:**
- **Phase 2:** Settings app banner + Sleek hub banner (subtle gradient drift, crescent/star shimmer, parallax on scroll), settings category open/back transitions, hub tile press/expand motion, search result fade/slide, toggle/slider micro-motion. Settings must remain fast and searchable; animation never blocks input.
- **Phase 3, one surface per build:** QS header banner animation, lockscreen clock/banner motion, charging animation, power-menu banner, boot animation refinement. Each joins only after its static version is stable; SystemUI surfaces get the strictest caps below.
- **Controls:** animation intensity (Off / Subtle / Full), speed slider, per-surface toggles (Settings banner, hub, QS header, lock, boot, menu transitions), reset-to-default, Settings search indexing, backup/restore coverage. **Heavy/looping effects default off**; subtle Settings/hub motion may default on only if Phase 2 performance checks pass. Upgrades never reset user-changed values.

**Reduced motion and accessibility:**
- Respect Android animator duration scale (including off), remove-animations accessibility settings, and Sleek intensity Off: banners become static art, transitions become instant/crossfade-free, no parallax/shimmer/strobe.
- No flashing above safe thresholds; edge/strobe caps from Phase 3 still apply. Text over banners keeps contrast in every animation frame, not just the poster frame.

**Performance / battery caps (hard requirements):**
- Frame-rate cap per surface (banner ambient motion ≤30 fps, transitions at display refresh only while animating), pause when off-screen, shade closed, screen off, app backgrounded, or battery saver on; resume cleanly without time jumps.
- No heavy video decode in Settings/SystemUI for banners; prefer vector/gradient/shader-light or pre-rendered frame sequences with bounded memory. Cache decoded assets, recycle on surface destroy, no per-frame allocations in draw loops.
- No boot delay: boot animation must not extend time-to-setup/home vs Phase 1 baseline; Settings cold start and category navigation must not regress measurably vs stock Lineage Settings. Builder reports boot time and Settings navigation timing with animation on/off/reduced.
- Jank gate: no dropped-frame storms, stuck half-open categories, lost scroll/search state, or input lag during rapid open/back/search/rotate. If a surface janks on `oriole`, it ships static until fixed.

**Acceptance tests for this feature:** animated Settings/hub banners render and pause off-screen; category/menu transitions survive rapid taps, back, search, and rotation; reduced-motion and intensity Off produce static/instant UI; heavy effects are off on fresh install and on after user enables them; QS/lock/boot animated surfaces pause correctly and fall back to static on error; boot time and Settings navigation show no regression vs baseline; SELinux enforcing, ROM works unrooted, no baked-in root.

### Phase 3 — SystemUI / QS / lockscreen
One surface per build. Static fallback for every animated piece.
- **QS banners:** static, time-of-day collections, custom photo, height/opacity/blur/dim/fade/tint, **animated QS headers** with frame-rate cap, pause when shade closed, battery guard, reduce-motion respect, instant static fallback on error.
- **QS tiles:** columns/rows, tile shape, labels, brightness slider style/position, footer data usage, media player compact mode, haptics, quick pulldown, smart pulldown.
- **Status bar:** clock position/format/seconds, battery icon/bar/percentage, network traffic, icon visibility, privacy indicators, logo optional off by default.
- **Lock clocks:** multiple original styles, color/size/position, 12/24h, seconds/date, AOD clock, fingerprint animation where hardware path is safe, media art filters.
- **Power menu:** layout, screenshot/partial screenshot, torch, reboot options, Monet tint, banner art.
- **Ambient display:** AOD styles, edge pulse, charging info, wake gestures, burn-in shift.
- **Charging animation:** plug-in animation, percentage, time-to-full, styles, off by default or tasteful default.
- **Edge lighting:** notification edge glow, styles, per-app colors, keyword filters, auto-fit to screen edges plus manual sliders, strobe cap ≤2 flashes/sec with warning.
- **Navigation gestures:** back gesture arrow styles/color/size, gesture height/sensitivity, nav bar styles, button nav correctness, gesture-nav flush bottom.

### Phase 4 — Extras, only after stable daily-driver
- Per-app theme, per-app refresh/dark, privacy dashboard extras, app lock, screenshot extras, clipboard history, game mode, screen-off animations, volume dialog styles, toast styles, heads-up controls, smart pixels, Dream Capsule, sidebar/floating windows, transition picker.
- Each extra: feature flag default off, kill switch, log tag, rollback by disabling, test on clean and dirty flash.

---

## 4. Test gates — no gate, no next phase

Every phase deliverable must include:
1. Build log tail showing success, exact branch/commit/manifest state.
2. Artifact list with SHA256 for zip, `boot.img`, `dtbo.img`, `vendor_boot.img`.
3. Device assert: filenames contain `oriole`; never `raven`.
4. Clean-flash test result or honest “not tested on hardware.”
5. Boot time, setup completion, logcat/`dmesg` errors, SELinux denials.
6. Hardware checklist: calls/SMS/data, Wi-Fi, Bluetooth, camera front/rear, fingerprint, face unlock if present, audio/mic, GPS, NFC, charging, sensors, 90 Hz display.
7. Dirty-flash/OTA-over-previous-Sleek test once signing is fixed.
8. GApps test only as separate sideload before first boot; vanilla must boot without GApps.
9. Rollback proof: previous zip + images archived, factory image rescue path documented.
10. Known-bugs list. “No bugs” without hardware test is not accepted.

Rescue path: bootloader → flash matching `boot`/`dtbo`/`vendor_boot` → recovery sideload last known-good zip → format data if keys/GApps/Android version changed → factory image / Android Flash Tool for `oriole` as last resort. Magisk modules disabled before any test flash.

---

## 5. Exact deliverables to demand from builder

- Flashable OTA zip for `oriole`, named clearly with date/version.
- Matching `boot.img`, `dtbo.img`, `vendor_boot.img` from same build.
- Recovery included via `vendor_boot.img`; state recovery version.
- `SHA256SUMS.txt`.
- Full build log or log tail + exact commands used.
- Source manifest: `repo manifest` output, local manifests, branch names, commit hashes for device tree, vendor, kernel, SleekOS additions.
- Device tree, vendor blobs source, kernel source/prebuilt declaration.
- All SleekOS patches as git commits or patch files with license/credit notes. No binary-only changes.
- Signing statement: test-keys or release keys, who holds keys, backup plan. Builder must **not** keep sole copy of release keys.
- Changelog per build, known bugs, untested areas.
- Test proof: photos/video/logcat from real `oriole`, or explicit emulator/no-device limit.
- Install instructions matching LineageOS oriole wiki, including stock firmware prerequisite.
- No-brick wording: builder may promise brick-prevention gates and rescue instructions, never guarantee no brick.

---

## 6. Payment gates

Do not pay in full up front. Milestones:
1. **Milestone 1:** Stock LineageOS 24.0 `oriole` build artifacts + logs + manifest. Small payment only after artifacts verify.
2. **Milestone 2:** Phase 2 theming/Settings/Monet/Sleek default build, boot proof, source patches.
3. **Milestone 3:** Phase 3 QS/SystemUI/lockscreen build, animated QS header proof, hardware checklist.
4. **Final:** Source delivery, signing handover, changelog, known bugs, rebuild instructions Cali can hand to another builder.

Escrow on Upwork, source delivered each milestone, revisions defined, real total quoted before work starts. $10 is treated as a starting-price listing until builder confirms in writing what it covers.
