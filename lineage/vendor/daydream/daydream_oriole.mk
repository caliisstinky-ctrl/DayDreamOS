# DayDreamOS product wrapper for the Pixel 6 (oriole).
# Keep device support, vendor configuration, and firmware inherited from LineageOS.
$(call inherit-product, device/google/raviole/lineage_oriole.mk)

# Give this product its own lunch target while retaining the upstream device setup.
PRODUCT_NAME := daydream_oriole
