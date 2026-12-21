# DayDreamOS Monet-max product config — STUB / TODO, NOT WIRED IN.
#
# Spec: ../../WILD_FEATURES.md section 29 (repo root WILD_FEATURES.md).
# DerpFest-level dynamic color depth, original DayDream look:
# Settings / SystemUI / QS / lockscreen / volume / power menu / launcher
# all consuming one Monet palette, dark + Dream Pink (#FF5C9E) seed by
# default, Pink Lock identity option.
#
# Nothing in this file is active: every line is commented out, and
# config/common.mk does not inherit this file. Enable pieces one at a
# time, one logical change per build, boot-test after each
# (FLASH_SAFETY.md, WILD_FEATURES.md section 29.5 build order).
# Module names, package names, resource names, and settings keys below
# are CANDIDATES to verify against the synced lineage-24.0 tree — they
# are not confirmed to exist. Do not ship guessed names: a wrong
# settings key fails silently, a wrong overlay resource can break the
# build or the target app.
#
# Phase key: v1 = app/priv-app/RRO, v2 = SystemUI/Settings patches,
# later = framework. Patches are tracked in patches/README.md (#27+);
# do not fake them here.

# --- v1: static RRO overlays (defaults only, no computed colors) ------------
# Skeletons: ../overlay/DayDreamFrameworkOverlay (target: android),
# ../overlay/DayDreamSystemUIOverlay (target: com.android.systemui),
# ../overlay/DayDreamSettingsOverlay (target: com.android.settings).
# None are built until added here AND their Android.bp module names,
# signing/certificate requirements, and resource names are verified
# in-tree. Enable ONE overlay per build, in spec order:
# framework defaults -> Settings -> SystemUI.
# PRODUCT_PACKAGES += \
#     DayDreamFrameworkOverlay
# PRODUCT_PACKAGES += \
#     DayDreamSettingsOverlay
# PRODUCT_PACKAGES += \
#     DayDreamSystemUIOverlay

# --- v1: seed/style defaults -------------------------------------------------
# TODO(verify-in-tree): confirm the theme-customization settings keys
# and their default-value mechanism (SettingsProvider defaults overlay
# vs. first-boot provisioning) in lineage-24.0. Candidate key families
# from AOSP theme customization (names drift per release; LineageOS
# may add its own):
#   - theme style (tonal spot / vibrant / expressive / fruit salad /
#     rainbow / neutral / monochromatic / spritz ...)
#   - system palette / seed color (DayDream default seed: #FF5C9E)
#   - accent color override
#   - wallpaper color source (home vs. lock extraction)
#   - dark mode default (DayDream: dark; pure-black option)
#   - contrast level, if the tree's scheme generation supports it
# Pink Lock (seed pinned to Dream Pink regardless of wallpaper) is a
# DayDream setting owned by the Dream hub (WILD_FEATURES.md 29.1/29.6),
# not an AOSP key — do not invent a system key for it here.

# --- v1: Dream hub controls --------------------------------------------------
# Monet controls live in Sleek Launcher / Dream hub (priv-app in ROM).
# TODO(verify-in-tree): exact signature-level permissions needed to
# write theme-customization keys and toggle mutable overlays; allowlist
# only those in ../permissions/privapp-permissions-com.sleeklauncher.app.xml.
# APK fallback themes Sleek surfaces only; no system writes.

# --- v2 / later: patches, NOT vendor packages --------------------------------
# Settings pages ignoring dynamic roles, QS gradient tiles, volume
# gradient, power-menu layout, lockscreen clock tint: patches to
# packages/apps/Settings and frameworks/base/packages/SystemUI.
# True intensity (chroma) slider, per-surface SystemUI splits, per-app
# seed overrides: framework palette-generation / services patches.
# Track in patches/README.md; one surface per build; rescue path in
# WILD_FEATURES.md 29.8 and FLASH_SAFETY.md section 9.
