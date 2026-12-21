# DayDreamOS — Wild Features Spec

> **Status: planned / pre-release. Nothing here is built, compiled, flashed,
> or tested.** DayDreamOS has no build yet (see `README.md`,
> `FIRST_BUILD_PLAYBOOK.md`): first a stock LineageOS 24.0 build must boot
> on Pixel 6 (`oriole`), then DayDreamOS layers land one at a time.
> This file is the design + prep backlog for "what we got, plus more wild
> things in the OS" — so the wild stuff is specced *before* build day,
> not improvised during it.
>
> Companion docs: `patches/README.md` (patch list), `SLEEK_LAUNCHER_ROM_NOTES.md`
> (priv-app / QuickStep reality), `branding/BRANDING.md` (Midnight Pink),
> Sleek Launcher `UI_RESEARCH.md` §§8–10 (Niagara / DerpFest / BlueOS steals).
> Exact AOSP resource names, module names, and permission levels marked
> *(verify in tree)* must be confirmed against the synced `lineage-24.0`
> tree — names drift every Android version.

## How to read this

**Phases**

| Phase | Meaning |
|---|---|
| **v1** | First DayDreamOS builds after stock LineageOS boots. App / priv-app / overlay level only. No SystemUI or framework forks. |
| **v2** | SystemUI-level work, once v1 daily-drives. One SystemUI feature per build, boot-test each. |
| **Later** | Framework / recents / kernel-adjacent. Fragile across LineageOS updates; only with a proven fallback already shipping. |

**Privilege ladder** (prefer the lowest rung that works — every rung up is
rebase pain and blast radius):

`regular app` → `priv-app (allowlisted)` → `RRO overlay` →
`SystemUI patch` → `framework patch` → `root module (user's choice, never required)`

**Golden rules**

1. **Every wild feature needs a non-ROM fallback.** If the ROM route stalls
   (no build server, broken base), the feature should still exist in Sleek
   Launcher as a regular app. The ROM makes it *native*, not *possible*.
2. **Base stays free.** Phantom Coins buy add-ons/cosmetics only — never
   core launcher/ROM functionality, never real-money purchase of coins.
3. **One logical change per build** (`patches/README.md` hygiene). Wild ≠
   bundled. A bootloop must have exactly one suspect.
4. **No fake claims.** Planned = labeled planned, in README and release posts.
5. **SELinux enforcing, always.** No permissive shortcuts for wild features.

---

## Summary table

| # | Feature | Phase | Privilege | Difficulty / risk |
|---|---|---|---|---|
| 1 | El Phantom arcade baked in | v1 | priv-app (Sleek) | Easy / low |
| 2 | Phantom Coins + add-on shop | v1 | priv-app (Sleek) | Easy–med / low (economy design is the hard part) |
| 3 | Cali mascot system-wide | v1→v2 | app → SystemUI | Easy→med / low |
| 4 | Edge lighting, SystemUI-native | v2 (launcher v1) | SystemUI | Hard / high |
| 5 | Charge animation, lockscreen-native | v2 (launcher v1) | SystemUI | Med–hard / med |
| 6 | Dream Capsule (Dynamic Island-style) | v2 | SystemUI | Hard / high |
| 7 | Hold-Back fan menu | v2 (accessibility/root v1) | framework/SystemUI | Med–hard / med |
| 8 | Edge sidebar + floating windows | v2–later (overlay v1) | SystemUI/framework | Hard / high |
| 9 | Boot animation v2 + shutdown anim | v1 | vendor copy-files | Easy / low |
| 10 | Themed icons for *all* apps + shape lab | v1 | priv-app (Sleek) | Med / low |
| 11 | Transition picker (app + page) | v1→later | app → framework | Easy→hard / low→high |
| 12 | Root toolbox integration | v1 | priv-app + root (optional) | Med / med |
| 13 | Dream Game Space (game mode) | v1→v2 | app → SystemUI | Med / med |
| 14 | Privacy dashboard extras | v1→v2 | priv-app → Settings patch | Med / med |
| 15 | Niagara steals (Wave Alphabet etc.) | v1 | priv-app (Sleek) | Med / low |
| 16 | DerpFest steals (Caddy, carousel…) | v1 | priv-app (Sleek) | Med / low |
| 17 | BlueOS steals (folders, frosted…) | v1→v2 | priv-app → SystemUI | Med–hard / med |
| 18 | crDroid steals (live-preview pickers) | v1 | priv-app (Sleek) | Easy–med / low |
| 19 | AOD extras (Cali AOD, EQ, edge pulse) | v1→v2 | app overlay → SystemUI | Med / med (burn-in/battery) |
| 20 | QS / volume / power-menu restyle | v2 (RRO v1) | RRO → SystemUI | Easy→med / low–med |
| 21 | Dream Settings hub | v1→v2 | priv-app → Settings patch | Med / low |
| 22 | Sound + haptics pack | v1 | vendor copy-files + overlay | Easy / low |
| 23 | Preset packs (`.dream` shareable themes) | v1 | priv-app (Sleek) | Med / low |
| 24 | Live wallpapers (aurora / weather / Cali) | v1 | wallpaper service app | Med / low (battery) |
| 25 | Screenshot + clipboard extras | v2 | SystemUI / framework | Med–hard / med (privacy) |
| 26 | Per-app controls (Hz, dark, freeze) | v1→v2 | priv-app+root → framework | Med / med |
| 27 | Battery lab (charge limit*, health) | v1→later | app → HAL/kernel* | Easy→hard / verify hardware |
| 28 | Easter eggs (coin rain, About Cali) | v1 | app / Settings overlay | Easy / low |

\* Charge-limit/bypass depends on Pixel 6 charging HAL/kernel support —
verify on hardware before promising it anywhere.

---

## 1. El Phantom arcade, baked into the ROM

- **What:** The El Phantom arcade (live today as a web page,
  <https://elphantom.surge.sh>; Sleek Launcher v0.4 carries arcade + coins +
  add-on shop) ships *inside* DayDreamOS: full-screen arcade with native
  chrome (back, title, gold coin-balance pill), pink wireframe loading
  shimmer, native "+N Phantom Coins" earn toasts. Entry points: dock
  swipe-up row, Glance card, home long-press sheet, Cali mascot tap,
  assignable gesture, optional home shortcut. Works offline for bundled
  mini-games; web arcade loads when online.
- **Where:** Sleek Launcher module (`packages/apps/SleekLauncher/`,
  `com.sleeklauncher.app`) — arcade activity + WebView/bundled assets.
  ROM side is only `vendor/daydreamos/config/common.mk` packaging it as
  priv-app. No SystemUI/framework patch.
- **Difficulty/risk:** Easy / low. WebView content is the risk surface:
  pin the arcade origin, no arbitrary URL loading, JS bridge exposes
  *only* coin-earn events with rate caps (see §2).
- **Privilege:** Priv-app (as part of Sleek); no special permission for
  the arcade itself beyond `INTERNET` for the web version.
- **Fallback:** Exactly what exists today — Sleek Launcher APK on any ROM
  + the public web arcade. ROM adds zero new dependency.
- **Phase:** **v1.**

## 2. Phantom Coins + add-on shop (the OS economy)

- **What:** One coin balance across launcher, arcade, and (later) ROM
  cosmetics. Earn: arcade play, daily quest, first-boot welcome quest,
  discovering easter eggs, streaks. Spend: add-ons only — themes,
  wallpapers, widgets, edge-light styles, charge animations, icon packs,
  arcade perks, Cali outfits. Shop UI per Sleek research: balance hero,
  category chips, preview cards, OWNED/APPLY states, purchase bottom
  sheet with balance-after, earn/spend history. **Base launcher and ROM
  features are always free; coins are never sold for real money.**
- **Where:** Sleek Launcher (balance store + shop UI). If a second ROM
  component ever needs the balance (e.g. SystemUI capsule skin), expose a
  read-only `ContentProvider` from Sleek with signature-level permission
  *(verify protection level in tree)* — do not invent a system service
  for coins.
- **Difficulty/risk:** Easy–medium code / low technical risk; the design
  risk is economy balance + cheating. Local-only balance = user *can*
  edit it with root, and that's fine (it's their phone, cosmetics only).
  Cap earn rates in the JS bridge so a web bug can't mint infinite coins
  and devalue the shop. No server, no accounts, no tracking.
- **Privilege:** Priv-app (Sleek). Balance in app-private storage;
  included in Sleek backup/restore + settings JSON export (§17).
- **Fallback:** Ships in Sleek APK today; ROM version is identical.
- **Phase:** **v1** (economy), v2 cosmetics that hook SystemUI skins.

## 3. Cali mascot, system-wide

- **What:** Cali — marshmallow mascot, low taper fade, gold Jesus piece,
  Cadillac-emblem shoes, Nothing earbuds — as the living face of the OS:
  home-screen mascot widget (tap = arcade, shows coin balance + daily
  quest, reacts to charging/music/notifications), lockscreen cameo,
  AOD mini-Cali (§19), setup-wizard host, empty-states in Settings/Dream
  hub, charge-animation star (§5), boot-animation cameo (§9), Dream
  Capsule avatar (§6), easter eggs (§28). Outfits/accessories unlockable
  with Phantom Coins (§2). Animation: lightweight frame/vector animation
  in-app; Spine-style skeletal only if licensing/size make sense (BlueOS
  mascot uses Spine with assets imported separately — steal the idea,
  not the assets).
- **Where:** Assets + widget in Sleek Launcher; lockscreen/AOD/capsule
  cameos are SystemUI patches (`frameworks/base/packages/SystemUI/`)
  reading mascot state via the §2 provider or a simple settings key.
  Setup wizard: LineageOS SetupWizard overlay/fork *(verify module name
  in tree)*.
- **Difficulty/risk:** Easy (widget) → medium (SystemUI cameos) / low.
  Keep asset size sane; mascot must never block boot or lockscreen unlock.
- **Privilege:** App/priv-app for widget; SystemUI for lock/AOD/capsule.
- **Fallback:** Mascot widget + arcade entry in Sleek APK on any ROM.
- **Phase:** **v1** widget + empty-states; **v2** lockscreen/AOD/capsule.

## 4. Edge lighting, SystemUI-native

- **What:** Notification edge glow around the display perimeter: styles
  (pulse, chase, breathing, Cali sparkle), per-app colors, keyword
  filters, live preview on a device mockup in settings (DerpFest steal),
  works with screen off (AOD pulse) and on, respects DND/focus modes.
  Today: Sleek feature via notification listener + overlay windows.
- **Where:** v1 stays in Sleek. v2: SystemUI
  (`frameworks/base/packages/SystemUI/`, notification pipeline /
  `NotificationListenerService` equivalent inside SystemUI) drawing in a
  system window layer — no overlay permission, works on lockscreen,
  survives launcher changes. Settings UI in Dream hub (§21) writing
  `Settings.Secure` keys SystemUI reads.
- **Difficulty/risk:** Hard / high. SystemUI notification internals churn
  per Android release; screen-off wake behavior is a battery + burn-in
  risk; must not fight AOD/doze. This is patch #6 in `patches/README.md`.
- **Privilege:** SystemUI (platform). No root.
- **Fallback:** Sleek listener+overlay version (shipping route) — keep it
  maintained even after v2, for non-DayDream installs.
- **Phase:** **v1 launcher, v2 SystemUI.**

## 5. Charge animations, lockscreen-native

- **What:** Plug-in animation (Cali + pink glow ring, percentage,
  time-to-full, wattage if HAL reports it), styles unlockable with coins,
  optional always-on charging AOD variant. Today: Sleek overlay activity
  via battery broadcasts.
- **Where:** v1 Sleek. v2: SystemUI lockscreen/keyguard + charging
  indication path *(verify in tree)*, so it shows before unlock and
  after reboot-while-plugged.
- **Difficulty/risk:** Medium–hard / medium. Keyguard patches are
  security-adjacent — animation must never obscure PIN/biometric prompts
  or delay unlock. Patch #7 in `patches/README.md`.
- **Privilege:** SystemUI for native; app overlay for fallback.
- **Fallback:** Sleek charge activity (exists).
- **Phase:** **v1 launcher, v2 SystemUI.**

## 6. Dream Capsule (Dynamic Island-style)

- **What:** A pill/capsule around the Pixel 6 punch-hole camera that
  expands for: music (art, title, 32-band EQ bars — BlueOS steal),
  timer/stopwatch, ongoing call, voice recording, charging, navigation
  turn, Phantom Coin earn moments, Cali reactions. Tap = expand,
  long-press = open app, swipe = dismiss. Coexists with status-bar
  notification icons (capsule is for *ongoing* things only).
- **Where:** SystemUI status-bar window
  (`frameworks/base/packages/SystemUI/`). Media session / call / timer
  state from SystemUI's existing controllers — do not re-implement
  detection in the launcher.
- **Difficulty/risk:** Hard / high. Status-bar window geometry, cutout
  handling, and gesture conflicts (notification shade pull) are fiddly
  and version-sensitive. Battery: EQ animation must pause when screen
  off / music paused.
- **Privilege:** SystemUI.
- **Fallback:** Sleek overlay capsule (notification listener + media
  session access + overlay window) — approximates it on any ROM, minus
  lockscreen and perfect cutout blending. Prototype as overlay first;
  only graduate to SystemUI if the overlay proves people want it.
- **Phase:** **v2** (overlay prototype can ride along in v1 Sleek).

## 7. Hold-Back fan menu

- **What:** Hold Back (gesture or button) → 3-slot radial fan menu
  (BlueOS steal): assignable actions — screenshot, torch, arcade,
  sidebar, kill app, Cali menu, etc. Haptic tick per slot, release to fire.
- **Where:** v1: Sleek accessibility service or root key interception
  (opt-in, clearly labeled). Native: framework input/policy
  (`frameworks/base/services/core/`, phone window manager *(verify in
  tree)*) or SystemUI gesture handling, drawing the fan in a system window.
- **Difficulty/risk:** Medium–hard / medium. Back is sacred: fan must
  never eat a normal Back press or break predictive-back animations.
  Accessibility route has Play-policy baggage if Sleek is ever
  store-listed; fine for FOSS sideload/ROM.
- **Privilege:** Accessibility/root (v1) → framework/SystemUI (native).
- **Fallback:** Sleek gesture assignments (swipe/double-tap actions)
  cover most of the value without touching Back.
- **Phase:** **v2 native; v1 only as opt-in accessibility experiment.**

## 8. Edge sidebar + floating windows

- **What:** Swipe from edge → app sidebar (BlueOS steal): tap = full
  screen, drag out = floating window. Floating windows also from
  recents ("pop-out") and long-press sheets. Pair apps, remember
  floating size/position per app.
- **Where:** True floating windows need framework window-manager support:
  freeform windowing exists in AOSP behind flags
  (`config_freeformWindowManagement` *(verify in tree)*) + SystemUI/
  Launcher3 recents integration. Sidebar UI itself can be SystemUI or
  a priv-app overlay.
- **Difficulty/risk:** Hard / high. Freeform on a phone form factor is
  janky upstream; recents integration needs QuickStep ownership Sleek
  doesn't have (see `SLEEK_LAUNCHER_ROM_NOTES.md` — v1 keeps
  TrebuchetQuickStep for recents). Expect per-app breakage.
- **Privilege:** Framework + SystemUI for real freeform; overlay for sidebar.
- **Fallback:** Sleek overlay sidebar that launches apps full-screen or
  in split-screen via intents; picture-in-picture where apps support it.
  Sidebar-without-floating still feels wild and ships safely.
- **Phase:** **v1 sidebar (overlay), v2–later floating windows.**

## 9. Boot animation v2 + shutdown animation

- **What:** Current: crescent+star fade-in + pulse loop, `bootanimation.zip`
  exists locally (540×1200 half-res, stored zip — see
  `branding/BRANDING.md`). v2: star twinkle → crescent draws itself with
  pink glow trail → wordmark letters fade in → Cali cameo wink → pulse
  loop; ≤2s intro. Plus a matching shutdown animation where the platform
  supports it *(verify in tree)*, and a coin-shop variant pack.
- **Where:** `vendor/daydreamos/bootanimation/` →
  `PRODUCT_COPY_FILES` to `$(TARGET_COPY_OUT_PRODUCT)/media/bootanimation.zip`
  (line already stubbed, commented, in `config/common.mk`).
- **Difficulty/risk:** Easy / low. Stored (uncompressed) zip, sane size.
- **Privilege:** None — vendor copy-files.
- **Fallback:** Root module / manual push to `/data/local/bootanimation.zip`
  on userdebug for testing before baking in.
- **Phase:** **v1** (current zip), v2 art whenever it's drawn.

## 10. Themed icons for *all* apps + icon shape lab

- **What:** DerpFest steal: monochrome themed icons generated for every
  app, including third-party apps without themed-icon support (tint
  extraction from the app icon). Plus: icon shape picker (circle,
  squircle, teardrop, super-ellipse — Trebuchet set), custom corner
  radius, icon/folder blur + outline controls (BlueOS steal), per-surface
  label toggles, icon-pack support (ADW/GO intents, already in Sleek).
- **Where:** Sleek Launcher icon pipeline. ROM side: default icon shape /
  themed-icon defaults via framework RRO *(verify resource names in tree)*.
- **Difficulty/risk:** Medium / low. Generated themed icons can look bad
  for complex icons — per-app opt-out + manual override required.
- **Privilege:** Priv-app (Sleek); RRO for system defaults.
- **Fallback:** Sleek APK feature, identical.
- **Phase:** **v1.**

## 11. Transition picker

- **What:** App open/close animation styles: stock, One UI-style,
  iOS-spring with blur + momentum (BlueOS steal), Dream Fade, Cali Bounce
  (coin unlock). Home page transition effects with live preview
  (crDroid steal). Reduce-motion respect: crossfades only.
- **Where:** Page transitions: Sleek. App transitions: real ones belong
  to the window manager / QuickStep recents provider — Sleek approximating
  with overlay scale/fade is the v1 route; native needs framework
  `ActivityOptions`/window-animation patches or QuickStep ownership.
- **Difficulty/risk:** Easy (page) → hard (app, native) / low → high.
  Window-animation patches break subtly (rotation, split-screen, PiP).
- **Privilege:** App → framework.
- **Fallback:** Sleek page transitions + overlay-approximated app transitions.
- **Phase:** **v1 page + approximated app; later native.**

## 12. Root toolbox integration

- **What:** Sleek's existing deep root toolbox, ROM-aware: module manager
  shortcuts (Magisk/KernelSU/APatch detection), Module Medic lite health
  card on Glance page (conflict warnings), freeze/kill/uninstall in
  long-press sheet (DerpFest steal), priv-app installer, hidden-API
  toggle, QuickSwitch experiment toggle (recents provider override —
  clearly labeled experimental, per-ROM, reboot required; see Sleek
  `UI_RESEARCH.md` §9). DayDreamOS stays root-*friendly* (`userdebug`,
  Magisk-friendly) but never root-*requiring*: every toolbox action
  degrades gracefully without root.
- **Where:** Sleek Launcher (`RootUtils` + SystemTools). ROM side: nothing
  but not getting in the way — no anti-root checks, SELinux enforcing.
- **Difficulty/risk:** Medium / medium. Root actions are destructive-capable:
  confirm sheets, undo where possible, never auto-run on boot.
- **Privilege:** Priv-app + user-granted root (optional).
- **Fallback:** Sleek APK on rooted stock/BlueOS — this is its home turf.
- **Phase:** **v1.**

## 13. Dream Game Space (game mode)

- **What:** Per-game profiles: block notifications/calls (allowlist),
  lock brightness, disable gestures/fan menu/sidebar, FPS + temperature
  overlay (small, pink), touch-sampling/refresh-rate pin to 90 Hz where
  the panel/HAL allows, screenshot/record quick actions, Cali hype
  reactions on launch. Auto-enter for chosen games.
- **Where:** v1: Sleek foreground-app detection (usage stats) + DND
  control + overlay FPS (frame callbacks; true FPS needs SurfaceFlinger
  stats via root/dumpsys). v2: SystemUI game-mode hooks / AOSP Game
  Manager (`GameManagerService` *(verify in tree)*) + Settings toggles.
- **Difficulty/risk:** Medium / med. Foreground detection is unreliable
  without privileged access (Niagara has this bug too); privileged
  Sleek + usage-stats grant is the mitigation. Thermal claims must be
  honest — overlay shows numbers, doesn't magically cool the Tensor.
- **Privilege:** Priv-app + usage access (v1); SystemUI/framework (v2).
- **Fallback:** Sleek game-mode-lite (DND + brightness + overlay).
- **Phase:** **v1 lite, v2 native.**

## 14. Privacy dashboard extras

- **What:** Beyond stock privacy indicators: per-app sensor/mic/camera/
  location access timeline, clipboard-access log, background-start log,
  tracker-ish network activity summary (per-app data usage already in
  Settings — surface it readably), one-tap revoke + freeze from the
  dashboard, "Cali is watching (the watchers)" empty-state. No cloud,
  no telemetry — all on-device, clearable.
- **Where:** v1: Sleek/Dream hub reading usage stats + appops where
  privileged access allows. v2: Settings app patch
  (`packages/apps/Settings/`) + permission-controller data
  (`packages/modules/Permission/`) for real access history.
- **Difficulty/risk:** Medium / medium. AppOps history APIs are
  privileged/hidden; showing *wrong* privacy data is worse than showing
  less. Label every number with its source.
- **Privilege:** Priv-app (partial) → Settings/platform (full).
- **Fallback:** Dream hub lite version with usage-stats-level data.
- **Phase:** **v1 lite, v2 full.**

## 15. Niagara steals

- **What:** Wave Alphabet scrubber (curved letter strip, letters bulge
  toward thumb), favorites-list home style (large type, one-thumb),
  inline notifications under favorites (swipe right read/reply, left
  dismiss), pop-up cards on swipe (folder/widget/notifications),
  widget stacks (up to 4, swipe to cycle), one-tap theme packs (§23).
  Avoid: paywalling looks, list-only forcing — grid stays default.
- **Where:** Sleek Launcher home/drawer. Inline notifications via
  notification listener (already present for edge lighting).
- **Difficulty/risk:** Medium / low. Notification reply actions must
  handle every app's RemoteInput quirks gracefully.
- **Privilege:** Priv-app (Sleek) + notification listener grant.
- **Fallback:** Sleek APK — pure launcher work.
- **Phase:** **v1.**

## 16. DerpFest steals

- **What:** Caddy app-drawer grouping, wallpaper pop-up carousel in
  long-press menu, local-color popup menus (adapt to wallpaper under
  them), kill/uninstall in long-press sheet (§12), recents blur/opacity
  sliders *if* recents ever becomes ours, DT2S (double-tap to sleep)
  toggle, edge-light live preview mockup (§4), gradient QS/volume
  (§20, ROM chrome). Avoid: features split across two settings apps —
  Dream hub (§21) is the single home.
- **Where:** Sleek for launcher items; SystemUI for QS/volume gradients.
- **Difficulty/risk:** Medium / low (launcher), medium (SystemUI chrome).
- **Privilege:** Priv-app → SystemUI.
- **Fallback:** Launcher items ship in Sleek APK.
- **Phase:** **v1 launcher items, v2 chrome.**

## 17. BlueOS steals

- **What:** (The ROM this project is daily-driven alongside today;
  steal the feel, not assets/code.) Resizable folders *and* icons with
  direct-launch from visible folder slots, multi-select home edit mode
  (move/distribute/remove/uninstall as group), frosted widget family
  sharing one style (music/weather/calendar/battery/toggles + Cali
  mascot widget §3), live weather on wallpaper (§24), HSV color picker
  with before/after preview, settings JSON export/restore, 3 live
  previews in customization (home/lock/AOD), transition picker (§11),
  fan menu (§7), capsule (§6), sidebar (§8). Avoid: depending on ROM
  SystemUI patches for launcher features.
- **Where:** Sleek for home/widgets/picker/export; SystemUI for
  capsule/fan/sidebar-native.
- **Difficulty/risk:** Medium–hard / medium. Resizable-folder grid math
  is the fiddly part; JSON export must version its schema from day one.
- **Privilege:** Priv-app → SystemUI.
- **Fallback:** Sleek APK (most of this list is launcher-level).
- **Phase:** **v1 launcher items, v2 SystemUI items.**

## 18. crDroid / Trebuchet / AOSPA steals

- **What:** Live-preview pickers everywhere (page transitions, folder
  shapes, icon/font size — preview before apply), folder shape editor,
  folders *in* the app drawer (drag to home), protected apps
  (PIN/fingerprint, hides widgets too — match Trebuchet UX; Sleek app
  lock exists), lock-desktop toggle, drag-icon-to-Edit-target
  personalization (AOSPA), Color Engine-style accent system (Midnight
  Pink presets + custom HSV §17). Avoid: settings sprawl without search.
- **Where:** Sleek Launcher.
- **Difficulty/risk:** Easy–medium / low.
- **Privilege:** Priv-app (Sleek).
- **Fallback:** Sleek APK.
- **Phase:** **v1.**

## 19. AOD extras

- **What:** Cali AOD (mini mascot, subtle idle animation, shifts position
  to avoid burn-in), pink edge pulse on notification (§4 screen-off
  mode), now-playing with EQ bars, coin/quest glance, charge ring.
  Strict rules: true-black background, low brightness, pixel-shift,
  pause animation when face-down/in-pocket (proximity), battery budget
  shown in settings.
- **Where:** v1: Sleek AOD overlay activity (exists). v2: SystemUI
  doze/AOD path *(verify in tree)* for proper low-power display states.
- **Difficulty/risk:** Medium / medium — OLED burn-in and battery are
  real; overlay AOD keeps the SoC/display more awake than native doze.
  Be honest in settings about the cost.
- **Privilege:** App overlay → SystemUI.
- **Fallback:** Sleek AOD activity.
- **Phase:** **v1 overlay, v2 native doze.**

## 20. QS / volume / power-menu restyle

- **What:** Midnight Pink QS: gradient tiles (DerpFest steal), Cali in
  QS header, custom tile shapes, extra tiles (arcade, coins, game mode,
  sidebar, fan menu, root health), volume panel restyle with EQ bars,
  power menu with Cali + reboot-to-recovery/bootloader entries
  (userdebug-appropriate, confirm-gated).
- **Where:** v1: RRO overlay for colors/shapes *(verify resource names)*
  + Sleek QS tile services (4 exist: Edge/Torch/AOD/Charge — add
  Arcade/Game). v2: SystemUI patches for gradient/layout/power menu.
- **Difficulty/risk:** Easy (RRO/tiles) → medium (SystemUI) / low–med.
- **Privilege:** RRO + app tiles → SystemUI.
- **Fallback:** Sleek QS tiles on any ROM; RRO only in ROM.
- **Phase:** **v1 RRO + tiles, v2 SystemUI restyle.**

## 21. Dream Settings hub

- **What:** One customization hub (Evolution X Evolver steal, without the
  sprawl): categories — Look (theme/icons/transitions/wallpaper),
  Glow (edge/charge/capsule/AOD), Cali & Coins (mascot/arcade/shop),
  Gestures (fan/sidebar/DT2S), Game, Privacy, Root, Backup (JSON
  export §17, preset packs §23). Every screen: live preview, search,
  reset-to-default. No feature lives in two places: hub links out to
  stock Settings where stock owns it.
- **Where:** v1: Sleek settings (exists) reorganized as the hub.
  v2: Settings app integration (`packages/apps/Settings/`) so
  "DayDreamOS" appears in system Settings with About/branding.
- **Difficulty/risk:** Medium / low. Mostly information architecture.
- **Privilege:** Priv-app → Settings patch.
- **Fallback:** Sleek settings as hub on any ROM.
- **Phase:** **v1 in Sleek, v2 in system Settings.**

## 22. Sound + haptics pack

- **What:** DayDream ringtone/notification/alarm set (soft synth, pink
  energy — original compositions only), UI sounds toggleable per event,
  haptic signatures (coin earn = double-tick, purchase = burst,
  fan-menu slot = tick). Defaults via overlay; files via vendor copy.
- **Where:** `vendor/daydreamos/` media copy-files + SettingsProvider/
  framework overlay defaults *(verify keys in tree)*. Haptics in Sleek/
  SystemUI call sites.
- **Difficulty/risk:** Easy / low. Licensing: original or open-licensed
  only, license file in repo.
- **Privilege:** None (vendor) / app (haptics).
- **Fallback:** Sleek can set sounds via ringtone APIs on any ROM.
- **Phase:** **v1.**

## 23. Preset packs (`.dream` shareable themes)

- **What:** Niagara `.nlt` steal, DayDream edition: one file = wallpaper
  + theme preset + icon shape/pack choice + widgets layout + edge/charge
  styles + Cali outfit. Export/share/import; curated packs in coin shop;
  community packs via file share (no server). Versioned JSON + assets
  zip, schema-validated on import (never execute anything from a pack).
- **Where:** Sleek Launcher import/export.
- **Difficulty/risk:** Medium / low. Import validation is the security
  surface — treat packs as untrusted input.
- **Privilege:** Priv-app (Sleek).
- **Fallback:** Sleek APK feature.
- **Phase:** **v1.**

## 24. Live wallpapers

- **What:** Aurora reactive (pink ribbon drifts with tilt/time, Cali
  silhouette cameo), live weather wallpaper (BlueOS steal — rain/snow/
  stars over Midnight Pink, Open-Meteo like Sleek weather widget),
  coin-rain celebration wallpaper (temporary, after big earns).
  Battery rules: 30 fps cap, pause when covered/screen off, static
  fallback frame.
- **Where:** Wallpaper service in Sleek or a small companion module
  (`packages/apps/DayDreamWallpapers/` if split out). Default wallpaper
  still static Aurora (branding) — live is opt-in.
- **Difficulty/risk:** Medium / low. Battery honesty in settings.
- **Privilege:** Regular app (wallpaper service).
- **Fallback:** Sleek APK wallpaper service on any ROM.
- **Phase:** **v1.**

## 25. Screenshot + clipboard extras

- **What:** Long/scrolling screenshot, screenshot frame styles (pink
  border, Cali corner), partial screenshot shapes, clipboard history
  with auto-expire + sensitive-content redaction (passwords/OTPs never
  stored), clipboard sync *never* (no cloud, by design).
- **Where:** SystemUI screenshot flow; clipboard history needs framework
  clipboard service hooks (`frameworks/base/services/core/`) — Android
  restricts background clipboard access for good reasons; ROM-level
  history must be opt-in, encrypted at rest, clearable, and excluded
  from backup.
- **Difficulty/risk:** Medium–hard / medium (privacy). Clipboard history
  is a credential honeypot if done sloppily — later phase, extra review.
- **Privilege:** SystemUI / framework.
- **Fallback:** Sleek screenshot QS tile + share-sheet framing editor;
  no clipboard history fallback (by design).
- **Phase:** **v2 screenshot, later clipboard.**

## 26. Per-app controls

- **What:** Per-app: refresh-rate pin (60/90 Hz), force dark, freeze on
  screen-off, notification style (edge color §4, capsule eligibility
  §6), game profile (§13), floating-window default (§8), icon/label
  override (§10/§18).
- **Where:** Sleek per-app sheet (exists in spirit: app lock) writing
  settings; enforcement split — launcher-level (icon/label/freeze via
  root) vs framework (Hz/dark: `DisplayManager`/compat overrides
  *(verify in tree)*).
- **Difficulty/risk:** Medium / medium. Force-dark and Hz pins break
  some apps; per-app reset must be one tap.
- **Privilege:** Priv-app+root → framework.
- **Fallback:** Sleek per-app sheet, launcher-level subset.
- **Phase:** **v1 launcher subset, v2 framework enforcement.**

## 27. Battery lab

- **What:** Battery health/cycle stats where HAL exposes them, charging
  wattage + temperature graph, smart-charging schedule UI, charge-limit
  (e.g. 80%) *only if* Pixel 6 charging HAL/kernel actually supports
  capping *(verify on hardware — do not promise)*, per-app drain
  explanations in plain language, Cali low-battery warnings with
  personality (dismissible, never nagging).
- **Where:** Sleek/Dream hub UI; stats via BatteryManager/HAL health
  service; charge limit via health HAL / kernel sysfs if present.
- **Difficulty/risk:** Easy (stats UI) → hard (charge control) / verify.
- **Privilege:** App → HAL/root.
- **Fallback:** Sleek battery card with broadcast-level data.
- **Phase:** **v1 stats, later charge control if hardware allows.**

## 28. Easter eggs

- **What:** Tap About → Cali dance + coin rain; Konami-style gesture on
  home → secret arcade room; hold Cali mascot → outfit roulette;
  first-boot welcome quest (§2); release-codename hidden wallpaper per
  version (Aurora, Blush, Crescent…); "daydream" typing anywhere in
  Dream hub search → confetti-lite. Eggs grant coins once, then just joy.
- **Where:** Sleek + Settings overlay (About) + Dream hub.
- **Difficulty/risk:** Easy / low.
- **Privilege:** App / overlay.
- **Fallback:** Sleek APK eggs.
- **Phase:** **v1**, new eggs each release.

---

## Explicitly NOT wild (out of scope, on purpose)

- **AVB relock** — very high brick risk, already out of scope
  (`patches/README.md` #12).
- **Spoofing / integrity bypass / hiding root from banking apps** — not a
  DayDreamOS feature. Root-friendly means honest `userdebug`, not
  deception tooling. Banking/Wallet may refuse any unofficial ROM;
  say so plainly in release posts.
- **Real-money coin sales, ads, telemetry, accounts** — never.
- **Closed Pixel features** (call screening etc.) — chasing them breaks
  every release (Evolution X lesson, Sleek research §8).
- **Kernel builds in v1** — prebuilt `raviole-kernels` 6.1, per playbook.

## Build-order reminder

Wild features do **not** jump the queue. Order stays
(`FIRST_BUILD_PLAYBOOK.md` §8): stock LineageOS boots → vendor skeleton →
branding → wallpaper/theme/boot → Sleek as HOME → *then* v1 wild
(app/overlay) → v2 wild (SystemUI, one per build) → later wild.
Every feature above that can ship in Sleek APK first, does.
