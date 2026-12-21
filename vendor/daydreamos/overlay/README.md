# DayDreamOS overlays — notes

Resource overlays are how DayDreamOS changes framework/SystemUI/Settings
defaults without forking those repos. Two mechanisms, in order of
preference:

1. **Runtime Resource Overlays (RRO)** — separate overlay APKs targeting
   `android`, `com.android.systemui`, etc. Clean, survives upstream syncs,
   can be toggled. Use for accent color, dark theme defaults, icon shapes.
2. **PRODUCT_PACKAGE_OVERLAYS** — build-time overlay directories mirroring
   the target package's `res/` structure. Simpler, but more fragile across
   upstream changes. Enable in `config/common.mk` when used.

## Planned overlays

- Framework: default accent color pink, dark mode default
  (`config_defaultNightMode` / SettingsProvider defaults), default
  wallpaper reference
- SystemUI: QS tile accent, lockscreen clock style defaults
- Settings: Monet-max defaults for the Settings app itself
  (`WILD_FEATURES.md` §29; stub `DayDreamSettingsOverlay/`,
  packaging stub `../config/monet_max.mk`)
- SettingsProvider: `def_brightness`, night mode default, accent defaults
- Launcher defaults are handled inside Sleek Launcher itself (Midnight
  Pink preset is already its default) — no overlay needed

## Rules

- Keep overlays minimal and documented: one value per line, comment why.
- Re-check overlay targets after every LineageOS branch bump; renamed
  resources fail silently or break the build.
- Test with `cmd overlay list` on device to confirm overlays applied.
