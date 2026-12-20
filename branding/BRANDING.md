<div align="center">

<img src="bootanimation/boot-keyframe.svg" alt="DayDreamOS — glowing pink crescent moon and star on black" width="260" />

# DayDreamOS — Visual Identity

### Your phone, daydreaming in pink.

</div>

Dark, sleek, pink. A daydream at night: near-black surfaces, one confident
pink, soft glow instead of hard edges. Everything should look calm on an
OLED screen at 2am and still read clearly in daylight.

> [!NOTE]
> Presentation rule, everywhere DayDreamOS appears (README, release
> posts, XDA thread when there's a build): hero art first, honest
> status up top, no fake screenshots or downloads. Pre-release means
> labeled pre-release.

## Logo mark

A glowing pink crescent moon cradling a four-point star, on pure black,
with "DayDreamOS" in thin, wide-tracked white sans-serif below.
See `bootanimation/boot-keyframe.png` (1080×2400). The crescent + star is
the mark; use it alone (no wordmark) for icons, favicons, and the
Settings > About device header.

## Palette

| Role | Name | Hex | Use |
|---|---|---|---|
| Background | Void | `#000000` | Boot, AOD, OLED-true surfaces |
| Background | Midnight | `#0B0B10` | Default app/window background |
| Surface | Dusk | `#16161F` | Cards, sheets, dialogs |
| Surface raised | Twilight | `#1F1F2B` | Menus, elevated cards |
| Primary accent | Dream Pink | `#FF5C9E` | Accents, toggles on, links, glow |
| Accent bright | Neon Rose | `#FF2E88` | Edge lighting, charge animation, highlights |
| Accent soft | Blush | `#FFB3D1` | Secondary accents, pressed states on dark |
| Deep accent | Plum | `#7A1E4D` | Gradients, wallpaper shadows, containers |
| Text primary | Moonlight | `#F5F2F7` | Body text on dark |
| Text secondary | Haze | `#A79FB3` | Captions, disabled, hints |
| Success | Mint | `#4ADE80` | Confirmations only |
| Warning | Amber | `#FBBF24` | Warnings only |
| Error | Coral | `#FF6B6B` | Errors/destructive only |

Rules:
- Pink is the only brand color. Mint/amber/coral are semantic, never decorative.
- Material You seed color: `#FF5C9E` (Dream Pink) so dynamic color defaults
  to the brand instead of wallpaper-derived blue/green.
- Default theme: dark, pure-black option available. Light theme is
  supported but never the default screenshot.
- Glow (soft pink bloom) is a brand texture: boot animation, edge
  lighting, charge animation, wallpaper art. Keep it subtle in UI chrome.

## Typography

- **UI / body:** Inter or Roboto Flex (both open-licensed; Roboto Flex is
  already in AOSP, Inter needs bundling + license file). Default to
  Roboto Flex for v1 to avoid font-packaging work.
- **Display / wordmark:** thin weight (100–300), wide letter spacing
  (+200 tracking), sentence case "DayDreamOS" — never all-caps, never
  "Daydream OS" in the wordmark.
- **Mono:** JetBrains Mono or Roboto Mono for terminal/log surfaces.
- Clock/lockscreen numerals: light weight, large, Moonlight on Void.

## Wallpapers (`wallpapers/`, all 1080×2400 PNG)

> GitHub previews below are SVG wrappers with embedded compressed art.
> Full-res PNG originals and `bootanimation.zip` stay with the local
> source for now and will ship in the ROM build later.

Decided 2026-12-20: **keep all three, Aurora is the default.**

| Aurora *(default)* | Contour Moon | Nebula Halo |
|:---:|:---:|:---:|
| <img src="wallpapers/daydream-aurora.svg" alt="Aurora wallpaper — pink aurora ribbon over black" width="200" /> | <img src="wallpapers/daydream-contour-moon.svg" alt="Contour Moon wallpaper — thin pink contour waves and crescent" width="200" /> | <img src="wallpapers/daydream-nebula-halo.svg" alt="Nebula Halo wallpaper — plum nebula with pink halo ring" width="200" /> |

| File | Vibe | Role |
|---|---|---|
| `daydream-aurora.png` | Pink aurora ribbon over black | **Default** home + lock |
| `daydream-contour-moon.png` | Thin pink contour waves + crescent | Alt / light-content screens |
| `daydream-nebula-halo.png` | Plum nebula, pink halo ring | Lock screen alt |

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
  crescent draws itself with a pink glow trail → wordmark letters fade in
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

- Name: **DayDreamOS** (one word, capital D, D, OS).
- Release codenames (dream/sleep theme, alphabetical):
  Aurora, Blush, Crescent, Dusk, Eclipse, Reverie, Somnia, Twilight.
  First release suggestion: **DayDreamOS Aurora**.
- Tagline options:
  1. "Your phone, daydreaming in pink." ← recommended
  2. "A softer kind of custom ROM."
  3. "Dark mode, dream mode."
  4. "Built for the ones still awake."
- Credits line (keep everywhere): "Vibe coded with Muse, your personal agent."
- Version string format: `DayDreamOS-<codename>-<YYYY.MM.DD>-oriole`
  e.g. `DayDreamOS-Aurora-2027.01.15-oriole`.

## Do / Don't

- Do: black first, pink second, everything else quiet.
- Do: use the crescent+star mark alone at small sizes.
- Don't: gradients to blue/purple as brand colors (plum shadows are fine).
- Don't: stock LineageOS teal anywhere user-visible in a release build.
- Don't: put text in wallpapers; wordmark lives in boot/About only.
