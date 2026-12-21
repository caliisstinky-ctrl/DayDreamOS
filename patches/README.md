# Planned DayDreamOS patches

Each patch should live as a commit in the relevant forked repo (preferred)
or a `.patch` file here applied by the build script. Keep the patch set
small — every patch is rebase work on each LineageOS update.

| # | Patch | Where | Difficulty | Risk / notes |
|---|-------|-------|-----------|--------------|
| 1 | Branding: DayDreamOS name in Settings → About, build display ID, `ro.daydreamos.*` props | vendor config + Settings overlay | Easy | Low. Props already in `config/common.mk`; About text via overlay. |
| 2 | Sleek Launcher as default HOME, remove/replace Trebuchet | vendor config + launcher module | Medium | Medium. Must keep exactly one working HOME handler; test recents/QuickStep integration — Sleek may need QuickStep support or keep Trebuchet for recents. |
| 3 | Default wallpaper (dark/pink) | framework overlay / wallpaper package | Easy | Low. Ship wallpapers in launcher gallery too. |
| 4 | Dark theme + pink accent defaults | framework/SystemUI/SettingsProvider overlays | Easy–Medium | Low. Overlay values rename across versions; verify per branch. |
| 5 | Boot animation | vendor copy-files | Easy | Low. See `vendor/daydreamos/bootanimation/`. |
| 6 | Edge lighting as system feature | SystemUI or standalone system service | Hard | High. Currently a launcher feature via notification listener + overlay permission. System-level version needs SystemUI patches or a privileged service + sepolicy. Ship launcher version first. |
| 7 | Charge animations as system feature | SystemUI / lockscreen | Medium–Hard | Medium. Launcher version works today via battery broadcasts; system version only if lockscreen integration is wanted. |
| 8 | Default settings: gestures, QS tiles, status bar clock | SettingsProvider defaults overlay | Easy | Low. |
| 9 | Debloat: remove unwanted Lineage apps | vendor config `PRODUCT_PACKAGES` removals | Easy | Medium. Removing the wrong package breaks dependencies; do incrementally with boot tests. |
| 10 | OTA updater endpoint | property + OTA server JSON | Medium | Medium. Verify Updater JSON format version in the 24.0 tree first; HTTPS required. |
| 11 | Signing keys (release) | keys dir / post-build signing | Medium | High if keys lost/leaked. Decide flow before first public build; back up keys. See BUILD.md §4. |
| 12 | AVB relock support | vbmeta signing + custom key enrollment | Hard | **Very high (brick risk). Out of scope for v1.** |

## Patch hygiene

- One logical change per commit, message explains why.
- Note the upstream branch each patch was written against.
- After each LineageOS sync, rebuild and boot-test before adding more.

## Wild-features patches (spec: `../WILD_FEATURES.md`)

Planned only — none of these exist as patches yet. Phase v1 = app/overlay
(no patch needed, ships in Sleek Launcher), v2 = SystemUI, later =
framework. Every feature keeps its Sleek-APK fallback; see the spec for
fallback, privilege, and risk detail per feature.

| # | Patch / feature | Where | Difficulty | Phase |
|---|-------|-------|-----------|-------|
| 13 | El Phantom arcade + Phantom Coins/shop baked in | Sleek module (priv-app) | Easy | v1 (no patch) |
| 14 | Cali mascot widget + empty-states | Sleek module | Easy | v1 (no patch) |
| 15 | Cali lockscreen/AOD/capsule cameos | SystemUI | Medium | v2 |
| 16 | Dream Capsule (Dynamic Island-style) | SystemUI status bar | Hard | v2 |
| 17 | Hold-Back fan menu (native) | framework input / SystemUI | Medium–Hard | v2 |
| 18 | Edge sidebar native + floating windows | framework WM + SystemUI/recents | Hard | v2–later |
| 19 | App transition picker (native) | framework window animations / QuickStep | Hard | later |
| 20 | Dream Game Space (native hooks) | SystemUI / GameManagerService *(verify)* | Medium | v2 |
| 21 | Privacy dashboard extras (full) | Settings + Permission module | Medium | v2 |
| 22 | AOD native doze (Cali AOD, edge pulse) | SystemUI doze | Medium | v2 |
| 23 | QS/volume/power-menu restyle | RRO (v1) → SystemUI (v2) | Easy→Medium | v1–v2 |
| 24 | Dream Settings hub in system Settings | Settings app | Medium | v2 |
| 25 | Screenshot extras / clipboard history | SystemUI / framework clipboard | Medium–Hard | v2–later |
| 26 | Per-app Hz/dark enforcement | framework display/compat *(verify)* | Medium | v2 |
| 27 | Monet-max v1: seed/style defaults (dark + Dream Pink `#FF5C9E`, Pink Lock) + framework/Settings/SystemUI RROs | vendor overlays + SettingsProvider defaults *(verify keys)* | Easy–Medium | v1 (RRO; one overlay per build) |
| 28 | Monet-max: Settings pages that ignore dynamic roles | Settings app (+ SettingsLib) | Medium | v2 (one page-group per build) |
| 29 | Monet-max: QS gradient tiles / volume gradient / power menu / lockscreen clock tint | SystemUI (lands with #23 restyle) | Medium | v2 (one surface per build) |
| 30 | Monet-max: true intensity (chroma) slider + contrast levels | framework/SystemUI palette generation *(verify)* | Medium–Hard | v2–later |
| 31 | Monet-max: per-surface SystemUI splits, per-app seed overrides | framework services + SystemUI | Hard | later |

Vendor stubs for the v1 pieces (all commented out, nothing wired in):
`vendor/daydreamos/config/wild_features.mk`,
`vendor/daydreamos/config/monet_max.mk` (Monet-max, `WILD_FEATURES.md` §29),
`vendor/daydreamos/overlay/DayDream{Framework,SystemUI,Settings}Overlay/`,
`vendor/daydreamos/permissions/`.
