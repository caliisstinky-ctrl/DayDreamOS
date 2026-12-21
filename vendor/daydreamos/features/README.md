# Wild features — vendor prep index (stubs only)

> **Nothing in this directory builds or runs.** These are text stubs so
> build day starts from a spec, not a blank page. Full spec:
> [`../../../WILD_FEATURES.md`](../../../WILD_FEATURES.md).

| Stub | Feature(s) | Phase | State |
|---|---|---|---|
| `../config/wild_features.mk` | Packaging switches for all wild features | v1→later | All commented out; not inherited by `common.mk` |
| `../overlay/DayDreamFrameworkOverlay/` | Framework defaults: accent, dark mode, icon shape | v1 | Skeleton; resource names unverified |
| `../overlay/DayDreamSystemUIOverlay/` | SystemUI/QS Midnight Pink colors | v1 | Skeleton; resource names unverified |
| `../config/monet_max.mk` | Monet-max packaging switches (§29) | v1→later | All commented out; not inherited by `common.mk` |
| `../overlay/DayDreamSettingsOverlay/` | Settings-app Monet defaults (§29) | v1 | Skeleton; resource names unverified |
| `../permissions/privapp-permissions-com.sleeklauncher.app.xml` | Sleek priv-app allowlist template | v1 | Template; every permission commented out |
| `../bootanimation/README.md` | Boot animation v1/v2 | v1 | Zip exists locally, not in repo |

Rules (from `WILD_FEATURES.md`): lowest privilege that works, non-ROM
fallback for every feature, one logical change per build, SELinux
enforcing, planned = labeled planned.
