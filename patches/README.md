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
