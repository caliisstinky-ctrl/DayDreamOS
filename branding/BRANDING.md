<div align="center">

<img src="bootanimation/boot-keyframe.svg" alt="SleekOS — glowing violet crescent moon and star on black" width="260" />

# SleekOS — Visual Identity

### Your phone, sleek in Phantom Violet.

</div>

Phantom Violet AMOLED: true black, violet glass surfaces, purple
accent, pink as a micro dot/tick only, soft glow instead of hard edges.
Darker, clean, eye-pleasing — the Sleek aesthetic everywhere. Everything should look calm on an
OLED screen at 2am and still read clearly in daylight.

> [!NOTE]
> Presentation rule, everywhere SleekOS appears (README, release
> posts, XDA thread when there's a build): hero art first, honest
> status up top, no fake screenshots or downloads. Pre-release means
> labeled pre-release.

## Logo mark

A glowing violet crescent moon cradling a four-point star, on pure black,
with "SleekOS" in thin, wide-tracked white sans-serif below.
See `bootanimation/boot-keyframe.png` (1080×2400). The crescent + star is
the mark; use it alone (no wordmark) for icons, favicons, and the
Settings > About device header.

## Palette

| Role | Name | Hex | Use |
|---|---|---|---|
| Background | Void | `#000000` | Boot, AOD, OLED-true surfaces |
| Background | Void raised | `#050507` | Almost-AMOLED app/window background |
| Surface | Violet Glass | `#171221` | Cards, sheets, dialogs |
| Surface pressed | Deep Violet | `#2A1B45` | Pressed states, elevated cards |
| Primary accent | Phantom Violet | `#A78BFA` | Accents, toggles on, links, glow |
| Micro-accent | Sleek Pink | `#FF5CA8` | Pink micro dot/tick/slider-tip only, never a fill |
| Slider groove | Violet Groove | `#1A1426` | Slider tracks, quiet chrome |
| Deep accent | Plum | `#7A1E4D` | Wallpaper shadows, containers (art only) |
| Text primary | Moonlight | `#F5F0FF` | Body text on dark |
| Text secondary | Haze | `#9D92B8` | Captions, disabled, hints |
| Success | Mint | `#4ADE80` | Confirmations only |
| Warning | Amber | `#FBBF24` | Warnings only |
| Error | Coral | `#FF6B6B` | Errors/destructive only |

Rules:
- Purple is the brand accent; pink is a micro-accent only (dot/tick/slider-tip). Mint/amber/coral are semantic, never decorative.
- Material You: Monet follows the wallpaper by default; Phantom Violet
  seed `#A78BFA` is the brand fallback. Pink Lock (seed `#FF5CA8`) is
  opt-in and off by default.
- Default theme: dark, pure-black option available. Light theme is
  supported but never the default screenshot.
- Glow (soft violet bloom, pink tip) is a brand texture: boot animation, edge
  lighting, charge animation, wallpaper art. Keep it subtle in UI chrome.

## Typography

- **UI / body:** Inter or Roboto Flex (both open-licensed; Roboto Flex is
  already in AOSP, Inter needs bundling + license file). Default to
  Roboto Flex for v1 to avoid font-packaging work.
- **Display / wordmark:** thin weight (100–300), wide letter spacing
  (+200 tracking), sentence case "SleekOS" — never all-caps, never
  "Sleek OS" in the wordmark.
- **Mono:** JetBrains Mono or Roboto Mono for terminal/log surfaces.
- Clock/lockscreen numerals: light weight, large, Moonlight on Void.

## Wallpapers (`wallpapers/`, all 1080×2400 PNG)

> GitHub previews below are SVG wrappers with embedded compressed art.
> Full-res PNG originals and `bootanimation.zip` stay with the local
> source for now and will ship in the ROM build later.

Decided 2026-12-20: **keep all three, Aurora is the default.**

| Aurora *(default)* | Contour Moon | Nebula Halo |
|:---:|:---:|:---:|
| <img src="wallpapers/sleek-aurora.svg" alt="Aurora wallpaper — pink aurora ribbon over black" width="200" /> | <img src="wallpapers/sleek-contour-moon.svg" alt="Contour Moon wallpaper — thin pink contour waves and crescent" width="200" /> | <img src="wallpapers/sleek-nebula-halo.svg" alt="Nebula Halo wallpaper — plum nebula with pink halo ring" width="200" /> |

| File | Vibe | Role |
|---|---|---|
| `sleek-aurora.png` | Pink aurora ribbon over black | **Default** home + lock |
| `sleek-contour-moon.png` | Thin pink contour waves + crescent | Alt / light-content screens |
| `sleek-nebula-halo.png` | Plum nebula, pink halo ring | Lock screen alt |

All three keep the top third dark for clock/widgets and avoid bright
areas behind the status bar. To ship in the ROM: place the default at
`frameworks/base/core/res/res/drawable-nodpi/default_wallpaper.png`
(or via the vendor overlay) and bundle the set in the wallpaper picker
through the LineageOS wallpaper app resources / a vendor wallpaper pack.
Verify final paths against the synced lineage-24.0 tree.

## Boot animation (`bootanimation/`)

- `boot-keyframe.png` — hero frame, 1080×2400.
- `bootanimation.zip` — ready-to-test animation built from the keyframe:
  - `desc.txt`: `540 1200 30` (half-res frames, scaled by the player;
    keeps the zip ~4.8 MB), 30 fps.
  - `part0/` — 30 frames, smooth fade-in of moon + wordmark (plays once).
  - `part1/` — 30 frames, gentle brightness pulse (loops until boot completes).
  - Zip is **stored, not compressed** (`ZIP_STORED`) — required; Android's
    bootanimation player memory-maps entries and will not play deflated zips.
- Frame sequence concept for a fancier v2: black → single star twinkles →
  crescent draws itself with a violet glow trail → wordmark letters fade in
  left to right → soft pulse loop. Keep total intro ≤ 2s; the loop part
  must look good if boot takes 30s+.
- Install path in ROM: `system/media/bootanimation.zip` (via vendor
  `PRODUCT_COPY_FILES`). Test on-device with
  `adb shell setprop ctl.start bootanim` after pushing to
  `/data/local/bootanimation.zip` on a rooted/userdebug build, before
  baking it in.
- Regenerate frames: fade/pulse script logic is documented in
  WHILE_YOU_WERE_OUT.md; source keyframe is the single source of truth.

## Naming & taglines

- Name: **SleekOS** (one word, capital S, capital OS).
- Release codenames (night/violet theme, alphabetical):
  Aurora, Blush, Crescent, Dusk, Eclipse, Reverie, Somnia, Twilight.
  First release suggestion: **SleekOS Aurora**.
- Tagline options:
  1. "Your phone, sleek in Phantom Violet." ← recommended
  2. "A softer kind of custom ROM."
  3. "Dark, clean, eye-pleasing."
  4. "Built for the ones still awake."
- Credits line (keep everywhere): "Vibe coded with Muse, your personal agent."
- Version string format: `SleekOS-<codename>-<YYYY.MM.DD>-oriole`
  e.g. `SleekOS-Aurora-2027.01.15-oriole`.

## Do / Don't

- Do: true black first, violet glass second, purple accent, pink micro only.
- Do: use the crescent+star mark alone at small sizes.
- Don't: pink floods or pink fills; pink never carries a surface.
- Don't: stock LineageOS teal anywhere user-visible in a release build.
- Don't: put text in wallpapers; wordmark lives in boot/About only.
