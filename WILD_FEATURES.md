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
| 29 | Monet-max (DerpFest-level dynamic color, DayDream look) | v1→v2→later | app/RRO → SystemUI/Settings → framework | Med→hard / med (see §29) |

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
  (§20, ROM chrome), Settings-app Monet depth (§29 Monet-max). Avoid: features split across two settings apps —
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

## 29. Monet-max — DerpFest-level dynamic color, DayDream look

> **The ask (2026-12-21):** "I want as much Monet as possible
> like derpfest" — specifically how DerpFest's actual **Settings app
> itself** is Monet-colored from the wallpaper, not just QS/launcher.
> **Inspired only:** DayDreamOS keeps its own Midnight Pink identity
> (`branding/BRANDING.md`), its own Dream Settings hub (§21), and its
> own controls. No DerpFest code, assets, names, or layout cloning —
> the steal is the *depth* of dynamic color, credited like every other
> steal in §§15–18. **Status: spec only.** No build exists; nothing
> below is compiled, flashed, or tested. Every AOSP/LineageOS name
> marked *(verify in tree)* must be confirmed against the synced
> `lineage-24.0` tree before it is relied on — Monet internals have
> churned every Android release since 12.

### 29.1 The principle: every surface, one palette, pink by default

Stock LineageOS already has Monet (dynamic color) for the parts AOSP
themes. Monet-max is closing the gaps where surfaces fall back to
static colors — Settings pages that stay grey/teal, volume panel,
power menu, lockscreen extras, QS tiles from other apps — and giving
the user DerpFest/Iconify-grade control over the palette itself,
natively, no root module required.

- **One palette engine, many surfaces.** A single seed + style
  generates the tonal palettes; every surface below consumes the same
  generated roles (primary / secondary / tertiary / surface /
  surface-container tiers / on-* text roles). No surface invents its
  own accent. If a surface can't consume generated roles yet, it gets
  the static Midnight Pink fallback, never stock teal
  (`branding/BRANDING.md` do/don't).
- **Dark + pink is the default seed.** Out of the box: dark theme,
  seed = Dream Pink `#FF5C9E`, Aurora wallpaper (pink ribbon) as the
  default wallpaper, so even wallpaper extraction lands pink. First
  boot must look like DayDreamOS before the user touches anything.
- **Pink Lock (identity option).** A toggle that locks the seed to
  Dream Pink regardless of wallpaper. Palette *style* (§29.3) and
  intensity still apply — Pink Lock pins the hue, not the whole look —
  so Expressive-pink and Monochrome-pink are both possible. Spec
  default: **Pink Lock ON at first boot**, with a first-run Dream hub
  card offering one-tap "Follow my wallpaper" (Pink Lock off) with a
  live preview. Rationale: brand identity survives a wallpaper change
  the user didn't mean as a re-theme; unlocking is one tap, clearly
  labeled, never buried. *(Open decision: if we'd rather
  default to follow-wallpaper, flip the default — Aurora makes both
  defaults pink on day one.)*
- **Kill switch / reset.** One "Reset to Midnight Pink" action in the
  Dream hub: Pink Lock on, Tonal Spot, balanced intensity, all
  surfaces on, per-app overrides cleared. This is also the rescue
  lever if a palette ever makes UI unreadable (§29.8).

### 29.2 Surface map — what gets themed, how, and when

| Surface | What Monet colors | Mechanism (lowest rung first) | Phase |
|---|---|---|---|
| **Settings app** (`packages/apps/Settings/`, `com.android.settings`) | Dashboard icons/cards, category headers, toggles/sliders, search, About header, Dream hub entry — the DerpFest headline surface | v1: Settings RRO stub (`DayDreamSettingsOverlay`, §29.7) for static defaults + writing the standard theme-customization settings keys so AOSP dynamic color follows the seed. v2: Settings patch where pages hardcode colors / ignore dynamic roles *(verify per-page in tree — Settings has been migrating UI toolkits; some pages may already follow dynamic color and need no patch)* | v1 RRO/keys → v2 patch |
| **SystemUI chrome** (`frameworks/base/packages/SystemUI/`) | Notification shade background tint, notification cards/actions, status-bar icons tint where appropriate, brightness slider | v1: SystemUI RRO (existing stub) + dynamic-color roles SystemUI already consumes. v2: patch hardcoded shade/notification colors | v1→v2 |
| **QS tiles** | Tile on/off containers, icon+label on-colors, tile shape corners, gradient option (§20), footer buttons, edit-mode UI | v1: RRO colors + Sleek's own QS tile services tinted from the palette (tiles we own). v2: SystemUI patch for gradient tiles + per-tile-state roles for *all* tiles, including third-party tiles (container is SystemUI-drawn even when the tile service isn't ours) | v1→v2 |
| **Lockscreen** | Clock color/style accents, notification cards, shortcuts (torch/camera) containers, charging indication, Cali cameo frame (§3/§5) | v1: RRO defaults + Sleek AOD/charge overlay tinted. v2: keyguard patch — security-adjacent, animation/color must never obscure PIN/biometric (§5 rule applies) | v1→v2 |
| **Volume panel** | Slider track/thumb, stream icons, ringer-mode toggle, expand panel, EQ-bar accent (§20) | v1: RRO. v2: SystemUI volume-dialog patch (gradient slider, per-stream hues derived from tertiary palette — subtle, never rainbow-by-default) | v1→v2 |
| **Power menu** | Menu card, action icons/containers, emergency button stays semantic-red (never Monet-tinted — safety affordance), Cali header (§20) | v1: RRO. v2: SystemUI/global-actions patch | v1→v2 |
| **Launcher (Sleek)** | Home/drawer/folders/widgets/dock/search, themed-icon tint (§10), Glance cards, arcade chrome, Dream hub itself | App-level palette engine in Sleek (see §29.5) — no ROM needed; this is the non-ROM fallback and ships first | v1 (APK too) |
| **Recents / overview** | Task cards frame, clear-all, split-screen divider, app-icon chips | Whoever owns recents: TrebuchetQuickStep in v1 (see `SLEEK_LAUNCHER_ROM_NOTES.md`) → RRO/overlay only; native tinting waits for recents ownership | v1 RRO → later |
| **System dialogs / toasts / permission prompts** | Dialog containers, buttons, permission-controller UI (`packages/modules/Permission/` *(verify)*) | Framework RRO defaults v1; per-dialog hardcoded colors are framework-patch territory — only if a specific dialog visibly clashes | v1→later |
| **Setup wizard, About, easter eggs** | Wizard host UI (Cali, §3), About header, egg screens (§28) | Overlay/fork per §3/§28, palette-aware from the start | v1→v2 |

Rules for every surface: semantic colors (error coral, warning amber,
success mint, emergency red) are **never** Monet-shifted; text roles
come from generated on-* roles, never raw seed color on a surface;
light theme gets the same treatment (supported, never the default
screenshot — branding rule).

### 29.3 Palette styles, seed sources, intensity

**Styles** (Material color scheme variants; exact enum names
*(verify in tree)* — AOSP `ThemeStyle` / material-color-utilities
scheme names have drifted between releases):

| Style | Feel | DayDream note |
|---|---|---|
| **Tonal Spot** | Balanced, muted, AOSP default | Default with Pink Lock — calm Midnight Pink |
| **Vibrant** | Saturated, punchy | Neon Rose energy; guard contrast (§29.8) |
| **Expressive** | Playful hue shifts between palettes | Cali/arcade-adjacent; tertiary drifts furthest |
| **Fruit Salad** | Multi-hue, candy | Fun with coin-shop themes; easy to make unreadable — preview required |
| **Rainbow** | Full-spectrum palettes | Maximum chaos option; surfaces stay tonal, accents roam |
| **Neutral** | Desaturated, grey-forward | "Stealth" DayDream; pink survives only as accent |
| **Monochrome / Monochromatic** | Single-hue tonal | Pink Lock + Monochrome = the identity flex; also an accessibility-friendly option |
| **Spritz / Content / Fidelity** *(whichever the tree exposes)* | Low-chroma / wallpaper-faithful | Include if the platform scheme exists; don't fork the color library just to add one |

Style picker UX (crDroid steal, §18): live-preview cards showing a
mini Settings + QS mockup per style, applied on tap, no reboot,
undo via Reset (§29.1). Preview before apply is mandatory for
Fruit Salad / Rainbow.

**Seed sources** (exactly one active; Dream hub shows which):

1. **Pink Lock** — seed pinned to `#FF5C9E` (default, §29.1).
2. **Wallpaper extraction** — dominant/seed colors extracted from the
   current wallpaper (home and lock separately if the platform
   supports split extraction *(verify)*; otherwise home wins and the
   UI says so). Offer the top extracted candidates as swatches
   (wallpapers rarely have one obvious color), not just the single
   auto pick. Re-extract on wallpaper change, debounced, with a
   "palette updated" preview toast the first time — never silently
   re-theme mid-task without the user knowing why.
3. **Preset seeds** — curated swatches (Midnight Pink set from
   `branding/BRANDING.md` + coin-shop seasonal seeds, §2/§23).
4. **Custom seed** — HSV picker + hex entry (BlueOS steal, §17) with
   before/after preview. Validate hex; reject near-white/near-black
   seeds with an explanation instead of generating a broken palette.

**Intensity.** A Soft / Balanced / Vivid / Max control scaling palette
chroma (saturation) and, at Max, surface tint strength. Honesty note:
AOSP dynamic color does not expose a general chroma slider — v1
approximates intensity by mapping it to style choice (Soft≈Neutral/
Spritz, Balanced≈Tonal Spot, Vivid≈Vibrant, Max≈Expressive/Vibrant +
stronger Sleek-side tint). A true continuous intensity slider means
patching palette generation in framework/SystemUI *(verify where
`ColorScheme`/dynamic scheme generation lives in tree)* — **v2/later**,
one change per build. The UI must not promise a slider that secretly
only switches styles; label v1 as presets.

**Contrast level.** Standard / Medium / High palette contrast
(Material contrast levels) if the tree's scheme generation supports
it *(verify)*; High contrast + system high-contrast/accessibility
settings always win over Monet choices (§29.8).

**Dark/light + pure black.** Monet applies in both modes; dark is
default. Pure-black (Void `#000000`) surfaces option keeps OLED-true
backgrounds while containers/accents stay Monet-tinted — surface
roles collapse toward black, on-roles unchanged. This is a
surface-role override, not a separate theme.

### 29.4 Per-surface toggles and per-app Monet

**Per-surface toggles** (Dream hub, §29.6): Settings / SystemUI+QS /
Lockscreen / Volume / Power menu / Launcher / Recents, each
Monet-on or static-Midnight-Pink. Implementation reality: RROs are
per-target-package, so v1 toggles map naturally to enabling/disabling
that surface's overlay + whether Sleek applies its engine. Surfaces
sharing SystemUI (QS/volume/power/lockscreen) can only split cleanly
once v2 SystemUI patches read per-surface settings keys — v1 groups
them as one "SystemUI" toggle and the UI says so; v2 splits them.
Toggling must never require reboot for app/RRO surfaces; if a surface
needs a SystemUI restart, say so in the toggle subtitle instead of
pretending it applied.

**Per-app Monet** — honest tiers, because arbitrary apps cannot be
recolored by wishful thinking:

- **Tier A — dynamic-color apps (free):** apps using Material You
  dynamic color APIs follow the system seed/style automatically.
  Monet-max's job is just setting seed/style correctly system-wide.
  Most Google/system apps land here.
- **Tier B — our apps (full control):** Sleek, Dream hub, arcade,
  DayDream wallpapers/widgets consume the palette engine directly,
  including per-app seed override (e.g. arcade always Neon Rose).
- **Tier C — system apps with hardcoded colors (patch/overlay):**
  Settings, Permission controller, SetupWizard, etc. — RRO first,
  targeted patch only where RRO can't reach (§29.5). Each app is its
  own build change; no bulk "theme everything" patch.
- **Tier D — third-party apps without dynamic color (not promised):**
  recoloring arbitrary apps needs resource interception / runtime
  hooking (Xposed/Iconify-module territory) or generated per-app
  overlays — fragile, per-app breakage, update-hostile. **Out of
  scope for v1/v2.** What we *can* offer per-app (§26 sheet): themed
  icon tint (§10), force-dark where the platform compat path allows
  *(verify)*, notification/edge-light color (§4), and "exclude from
  Monet" for Tier A apps only if the platform supports per-app
  dynamic-color opt-out *(verify — if it doesn't, don't fake it)*.
  Per-app seed overrides for Tier A apps = framework research,
  **later**, only with a proven fallback.

Per-app sheet (§26) gains a Monet row: Follow system / Pink Lock /
Exclude (Tier A, if supported) / icon-tint color. Default: follow.

### 29.5 Where it lives — RRO vs patch, privilege, phase

Preference order is the doc's privilege ladder: app → priv-app →
RRO → SystemUI/Settings patch → framework patch. Monet specifics:

| Piece | Tree location *(verify names in tree)* | Mechanism | Privilege | Phase |
|---|---|---|---|---|
| Sleek palette engine (extract wallpaper colors, generate palettes, theme launcher/hub/widgets/arcade) | Sleek module (`packages/apps/SleekLauncher/` in ROM; same code in APK) | App code; wallpaper colors via `WallpaperManager` colors API; palette generation via bundled material-color-utilities (open-licensed; keep license file) | Regular app (priv-app in ROM, but engine needs no privilege) | **v1**, ships in APK first |
| Seed/style defaults (dark, Dream Pink seed, Tonal Spot) | `vendor/daydreamos/overlay/` + SettingsProvider defaults overlay | Static RRO + default settings values for theme-customization keys *(verify key names — candidates in §29.7 stub)* | Product-partition static RRO (platform/product signing per tree rules) | **v1** |
| Framework defaults (accent fallback, icon shape, dialog defaults) | RRO targeting `android` (`DayDreamFrameworkOverlay` stub exists) | Static RRO over `frameworks/base/core/res` resources | Static RRO | **v1** |
| SystemUI/QS/lockscreen/volume/power colors | RRO targeting `com.android.systemui` (`DayDreamSystemUIOverlay` stub exists) | Static RRO over SystemUI resources | Static RRO | **v1** |
| Settings colors/defaults | RRO targeting `com.android.settings` (`DayDreamSettingsOverlay` stub added with this spec) | Static RRO over `packages/apps/Settings` resources | Static RRO | **v1** |
| Dream hub Monet controls writing theme keys | Sleek/Dream hub (priv-app in ROM) | Write standard theme-customization settings keys; toggle mutable overlays if used | Priv-app allowlist for the specific permissions *(verify: writing secure settings / overlay toggling are signature-level — allowlist exactly what's needed, nothing blanket)*. APK fallback: controls theme Sleek only + deep-link to system wallpaper/style picker | **v1** (ROM), APK subset |
| Wallpaper/style picker integration | `packages/apps/ThemePicker` / WallpaperPicker2 *(verify module name)* | Prefer *not* forking: Dream hub is the picker; stock picker keeps working and both write the same keys (last writer wins, hub re-reads on open) | — | v1 (no fork) |
| Settings pages ignoring dynamic roles | `packages/apps/Settings/` (+ SettingsLib) | Targeted patches, one page-group per build | Platform app patch | **v2** |
| QS gradient tiles, volume gradient, power-menu layout, lockscreen clock tint | `frameworks/base/packages/SystemUI/` | SystemUI patches, one surface per build (§20 overlap — Monet color roles land with the §20 restyle, not as a second competing patch) | Platform | **v2** |
| True intensity (chroma) slider, contrast levels if absent | Palette generation in framework/SystemUI *(verify)* | Framework/SystemUI patch to scheme generation | Platform/framework | **v2–later** |
| Per-surface SystemUI splits, per-app seed overrides | SystemUI + `frameworks/base/services/core/` (overlay/wallpaper/UiMode services *(verify)*) | Framework patch reading DayDream settings keys | Framework | **later** |
| Mutable (user-toggleable) overlay packs, coin-shop Monet presets | `vendor/daydreamos/overlay/` + Sleek shop (§2/§23) | Non-static RROs toggled via OverlayManager; presets as `.dream` packs (§23) carrying seed/style/intensity/surface toggles | Priv-app + overlay permission allowlist *(verify)* | v1 presets (settings-only) → v2 overlay packs |

**RRO vs patch decision rule:** if the color is a *resource*, RRO it.
If the color is *computed* (hardcoded in code, gradient stops,
state-dependent logic), it's a patch — and patches wait for v2, land
one surface per build, boot-test each (`FLASH_SAFETY.md` §0/§8).
Never fork ThemePicker/Settings wholesale for color; small patches
rebase, forks rot.

**Build order inside Monet-max** (each step its own build once builds
exist): (1) Sleek engine in APK → (2) RRO defaults + seed keys →
(3) Dream hub controls → (4) Settings RRO → (5) SystemUI RRO →
(6) v2 Settings patch → (7) v2 QS patch → (8) volume → (9) power →
(10) lockscreen → (11) intensity/framework. Steps 1–5 are v1 and
none of them can bootloop the phone by themselves if values are sane
(§29.8); steps 6+ are gated like all v2 work.

### 29.6 Dream Settings hub — Iconify-grade controls, built in

Iconify is the reference for *control granularity* (per-element
color/shape controls people install root modules for); DayDreamOS
builds the equivalent natively in the Dream hub (§21, Look category →
**Monet** screen). No Xposed, no root, no third-party module needed
on DayDreamOS; on other ROMs the APK version controls Sleek surfaces
only and says so.

Monet screen contents:

- **Preview header:** live mini-mockups (Settings page, QS shade,
  lockscreen) rendered from the current palette — updates as controls
  move, before anything is applied system-wide.
- **Seed:** Pink Lock toggle, Follow wallpaper (+ extracted swatches),
  preset swatches, custom HSV/hex (§29.3).
- **Style:** preview cards for every style in §29.3.
- **Intensity:** Soft/Balanced/Vivid/Max presets (v1) → slider (v2+).
- **Mode:** Dark (default) / Light / Follow system; Pure black toggle.
- **Surfaces:** per-surface toggles (§29.4) with honest grouping.
- **Elements** (Iconify-style, as surfaces allow): QS tile shape +
  corner radius, QS gradient on/off + direction, status-bar icon tint,
  volume slider style, lockscreen clock color, notification card tint
  strength, themed-icon tint strength (§10). Each element control
  labels its phase — controls for v2 surfaces appear only when the
  surface ships, never as dead toggles.
- **Per-app:** link to §26 per-app sheet Monet row.
- **Presets:** save/load/share Monet presets via `.dream` packs (§23);
  coin-shop presets are cosmetics (§2) — the controls themselves are
  always free (golden rule 2).
- **Reset to Midnight Pink** (§29.1) + export/import in settings JSON
  (§17) with schema versioning.

Every control: search-indexed (§21), resettable, previewed. No Monet
control lives anywhere else — stock Settings wallpaper/style entries
deep-link here in v2 (§21 rule: no feature in two places).

### 29.7 Safe stubs (TODO only — nothing here builds or runs)

Added with this spec, all commented/inert, following the existing
stub pattern (`vendor/daydreamos/features/README.md`):

- `vendor/daydreamos/config/monet_max.mk` — commented packaging
  switches: overlay packages, candidate theme-customization default
  keys, phase notes. Not inherited by `common.mk`.
- `vendor/daydreamos/overlay/DayDreamSettingsOverlay/` — skeleton RRO
  targeting `com.android.settings` (manifest + commented
  `Android.bp` + placeholder `colors.xml`), mirroring the existing
  framework/SystemUI overlay stubs. Not in `PRODUCT_PACKAGES`;
  resource names unverified placeholders.

Candidate settings keys to verify in tree before any use (names from
AOSP theme customization; LineageOS may add/rename): theme style,
system palette / seed color, accent color, wallpaper color source,
dark-mode and contrast keys. The stub file lists them as comments
only — **do not ship guessed keys**; a wrong key fails silently and
the feature looks broken, a wrong overlay resource can break the
build or the target app.

### 29.8 Risks, fragility, rescue

- **Per-release fragility (highest risk).** Monet internals, Settings
  UI toolkit, SystemUI shade/QS code, and overlay resource names
  churn every Android/LineageOS release. Mitigation: RRO-first (renames
  fail build/silently, not bootloop — and silent failure is caught by
  a per-release surface checklist screenshot pass), patches kept
  small and per-surface, re-verify every *(verify in tree)* name on
  each branch bump (`vendor/daydreamos/overlay/README.md` rule).
- **Contrast / accessibility.** Vivid/Fruit Salad/Rainbow + custom
  seeds can generate unreadable combinations; wallpaper extraction
  can pick a seed whose tonal palettes fight dark surfaces.
  Guardrails: text only on generated on-* roles; minimum contrast
  check in the Dream hub preview (warn + one-tap fix to a safe style);
  system high-contrast, color-correction, and font/display-size
  settings override Monet; semantic colors never tinted (§29.2);
  Monochrome + High contrast is the documented safe combo. Never
  encode meaning in hue alone (QS on/off also differs in icon/label
  weight, not just color).
- **Overlay conflicts.** User-installed Iconify/root modules, GApps
  overlays, or another ROM-customization pack targeting the same
  packages can fight DayDream RROs (priority wins, results look
  random). Mitigation: documented overlay priorities, Dream hub
  "overlay health" line listing active overlays on our targets
  *(verify OverlayManager query permissions)*, and support docs that
  ask about modules first. DayDreamOS never requires those modules;
  if the user runs them, their module wins and we say so.
- **Bootloop / crash-loop surfaces.** Static RRO with sane values:
  low risk. Real risks: framework-res RRO with malformed values,
  SystemUI patch crash-looping the shade/lockscreen (phone boots,
  UI unusable — feels like a bootloop), Settings patch crash on open,
  palette generation edge cases (seed near black/white) crashing
  SystemUI on wallpaper change. Mitigation: one change per build
  (`FLASH_SAFETY.md`), seed validation (§29.3), wallpaper-change
  palette update must be crash-isolated with fallback to last-good
  palette, boot-test + wallpaper-swap test in the per-build checklist.
- **Rescue.** In order: (1) Dream hub Reset to Midnight Pink;
  (2) `adb shell cmd overlay disable <overlay>` for the suspect RRO
  *(verify exact overlay ids in tree)*; (3) safe mode (third-party
  overlays/modules out of the equation); (4) reflash last known-good
  build; (5) stock factory image. Full path: `FLASH_SAFETY.md` §9.
  Monet must never touch bootloader/vbmeta/persist — it can't brick
  the phone if §29.5 phasing is respected; worst case is an ugly or
  crash-looping UI with a known rescue.
- **Identity drift.** Follow-wallpaper + Rainbow can make DayDreamOS
  unrecognizable (no pink anywhere). That's the user's right — but
  Pink Lock default + Reset keep the brand one tap away, and release
  screenshots always show Midnight Pink (branding rule).
- **Battery/perf.** Palette generation on wallpaper change only;
  negligible. Live-preview rendering in Dream hub is UI-thread work —
  keep mockups cheap, no continuous animation.

### 29.9 Fallback (golden rule 1)

Sleek Launcher APK on any ROM: full palette engine for launcher, hub,
widgets, arcade, themed icons, QS tile services we own, AOD/charge
overlays — plus writing nothing system-wide it doesn't have
permission for. The ROM adds Settings/SystemUI/framework surfaces and
native controls. If the ROM route stalls, Monet-max still exists
where the user looks most: the home screen.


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
