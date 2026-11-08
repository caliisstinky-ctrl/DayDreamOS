# ==============================================================================
# DayDreamOS 7.2 • Device Tree Configuration for Google Pixel 6 (oriole)
# Android 17 (Vanilla Dream)
# ==============================================================================

# Inherit from common GS101 Tensor base
$(call inherit-product, device/google/raviole/device.mk)

PRODUCT_NAME := daydream_oriole
PRODUCT_DEVICE := oriole
PRODUCT_BRAND := google
PRODUCT_MODEL := Pixel 6
PRODUCT_MANUFACTURER := Google

# DayDreamOS Build Flags
DAYDREAM_BUILD_TYPE := OFFICIAL
DAYDREAM_CODENAME := DreamWeaver
PRODUCT_SYSTEM_DEFAULT_PROPERTIES += \
    ro.daydream.version=7.2 \
    ro.daydream.releasetype=OFFICIAL \
    ro.daydream.device=oriole

# DerpFest & Evolution X Features Enabled
PRODUCT_PACKAGES += \
    DayDreamSpace \
    DayDreamBootAnimation \
    DayDreamSoundFX \
    TensorTurboOptimizer \
    UdfpsIlluminationService

# Boot Animation resolution for Pixel 6 (1080x2400 AMOLED)
TARGET_BOOTANIMATION_WIDTH := 1080
TARGET_BOOTANIMATION_HEIGHT := 2400
TARGET_BOOTANIMATION_HALF := true

# Pixel 6 UDFPS optical sensor HAL
TARGET_USES_OPTICAL_UDFPS := true
EXTRA_UDFPS_ANIMATIONS := true
