# DayDreamOS wild-features product config — STUB / TODO, NOT WIRED IN.
#
# Spec: ../../WILD_FEATURES.md (repo root WILD_FEATURES.md).
# Nothing in this file is active: every line is commented out, and
# config/common.mk does not inherit this file. Enable pieces one at a
# time, one logical change per build, boot-test after each
# (FIRST_BUILD_PLAYBOOK.md section 8). Module names, package names, and
# property keys below are CANDIDATES to verify against the synced
# lineage-24.0 tree — they are not confirmed to exist.
#
# Phase key: v1 = app/priv-app/overlay, v2 = SystemUI, later = framework.

# --- v1: Sleek Launcher carries most wild features ---------------------------
# Arcade (WILD_FEATURES #1), Phantom Coins + shop (#2), Cali widget (#3),
# themed icons (#10), Niagara/DerpFest/BlueOS/crDroid steals (#15-18),
# Dream hub (#21), preset packs (#23) all live inside SleekLauncher.
# common.mk already adds SleekLauncher to PRODUCT_PACKAGES; no extra
# packages needed here until a feature splits into its own module.

# TODO(v1): live wallpapers (#24) if split from Sleek into own module.
# PRODUCT_PACKAGES += \
#     DayDreamWallpapers

# TODO(v1): sound pack (#22). Place original/open-licensed .ogg files in
# vendor/daydreamos/media/audio/ first, with a license note.
# PRODUCT_COPY_FILES += \
#     vendor/daydreamos/media/audio/notifications/daydream_chime.ogg:$(TARGET_COPY_OUT_PRODUCT)/media/audio/notifications/daydream_chime.ogg

# --- v1: feature-flag properties (read by Sleek / Dream hub) -----------------
# TODO: decide final property namespace before first build; changing
# ro.* keys later breaks settings migration. ro.* is read-only at runtime,
# so runtime toggles belong in Settings.Secure, not properties — these
# would only declare build-time capability.
# PRODUCT_PROPERTY_OVERRIDES += \
#     ro.daydreamos.wild.arcade=1 \
#     ro.daydreamos.wild.coins=1 \
#     ro.daydreamos.wild.cali=1

# Monet-max (#29) packaging stub: see monet_max.mk in this directory.

# --- v1: RRO overlays (#20 QS colors, framework defaults) --------------------
# Overlay skeletons live in ../overlay/DayDreamFrameworkOverlay and
# ../overlay/DayDreamSystemUIOverlay. They are NOT built until added here
# AND their Android.bp module names are verified in-tree.
# PRODUCT_PACKAGES += \
#     DayDreamFrameworkOverlay \
#     DayDreamSystemUIOverlay

# --- v1: priv-app permissions allowlist for SleekLauncher --------------------
# TODO: finalize list from SLEEK_LAUNCHER_ROM_NOTES.md section 3 against
# the synced tree. Template: ../permissions/privapp-permissions-com.sleeklauncher.app.xml
# PRODUCT_COPY_FILES += \
#     vendor/daydreamos/permissions/privapp-permissions-com.sleeklauncher.app.xml:$(TARGET_COPY_OUT_PRODUCT)/etc/permissions/privapp-permissions-com.sleeklauncher.app.xml

# --- v2 / later: SystemUI + framework features -------------------------------
# Edge lighting native (#4), charge native (#5), Dream Capsule (#6),
# fan menu (#7), sidebar/floating (#8), game mode native (#13),
# privacy full (#14), AOD native (#19), screenshot/clipboard (#25) are
# patches to frameworks/base (SystemUI/services), NOT vendor packages.
# Track them in patches/README.md; do not fake them here.
