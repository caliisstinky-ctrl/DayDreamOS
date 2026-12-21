# DayDreamOS common product config — SKELETON / starting point.
#
# Merge into a real tree at vendor/daydreamos/config/common.mk and inherit
# it from the device product makefile, e.g. in
# device/google/raviole/lineage_oriole.mk (or a daydreamos_oriole.mk):
#
#   $(call inherit-product, vendor/daydreamos/config/common.mk)
#
# Everything here is a starting point to adapt, not a tested config.

# --- Branding / version properties -------------------------------------------
PRODUCT_PROPERTY_OVERRIDES += \
    ro.daydreamos.version=0.1.0 \
    ro.daydreamos.base=lineage-24.0 \
    ro.daydreamos.device=oriole

# OTA updater endpoint (HTTPS required by the LineageOS Updater app).
# TODO: point at a real OTA JSON endpoint, or remove until one exists.
# PRODUCT_PROPERTY_OVERRIDES += \
#     lineage.updater.uri=https://example.com/api/v2/devices/{device}/builds

# --- Default apps -------------------------------------------------------------
# Sleek Launcher as the default home app. Requires the SleekLauncher module
# in the tree (see local_manifests/daydreamos.xml) with an Android.bp/mk
# declaring module name "SleekLauncher", package com.sleeklauncher.app,
# privileged/system app as appropriate.
PRODUCT_PACKAGES += \
    SleekLauncher

# Remove/replace the stock launcher so Sleek is the only HOME handler.
# Verify the exact module name in the synced tree before enabling —
# removing the wrong package can break the build or leave no launcher.
# PRODUCT_PACKAGES += \
#     TrebuchetQuickStep

# --- Defaults: dark + pink ----------------------------------------------------
# Preferred approach is resource overlays (see ../overlay/README.md) for
# framework/SystemUI defaults (dark theme, accent color) plus Settings
# defaults via overlay of SettingsProvider defaults. Properties below are
# placeholders for anything that is genuinely property-driven.
PRODUCT_PROPERTY_OVERRIDES += \
    ro.daydreamos.theme.default=midnight_pink

# --- Boot animation -----------------------------------------------------------
# Place bootanimation.zip in vendor/daydreamos/bootanimation/ and enable:
# PRODUCT_COPY_FILES += \
#     vendor/daydreamos/bootanimation/bootanimation.zip:$(TARGET_COPY_OUT_PRODUCT)/media/bootanimation.zip

# --- Overlays -----------------------------------------------------------------
# PRODUCT_PACKAGE_OVERLAYS += vendor/daydreamos/overlay

# --- Wild features -------------------------------------------------------------
# Spec: WILD_FEATURES.md (repo root). Packaging stubs, all commented out,
# live in config/wild_features.mk — do NOT inherit it until pieces are
# verified against the synced tree and enabled one per build.
# $(call inherit-product, vendor/daydreamos/config/wild_features.mk)
