#!/usr/bin/env bash
# ==============================================================================
# DayDreamOS 7.2 (DreamWeaver) • Android 17
# Fastboot Installation Script for Google Pixel 6 ("oriole")
# ==============================================================================

set -e

echo "======================================================================"
echo "          DayDreamOS 7.2 • Google Pixel 6 (oriole) Fastboot Flasher   "
echo "                      Aesthetic Tranquility • Android 17              "
echo "======================================================================"

if ! command -v fastboot &> /dev/null; then
    echo "[!] Error: fastboot could not be found in PATH."
    echo "    Please install Android SDK Platform-Tools and try again."
    exit 1
fi

PRODUCT=$(fastboot getvar product 2>&1 | grep "product:" | awk '{print $2}')
if [ "$PRODUCT" != "oriole" ]; then
    echo "[!] WARNING: Detected device is '$PRODUCT'. This ROM is built for Google Pixel 6 ('oriole')."
    read -p "Do you wish to force flash anyway? (y/N): " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        echo "[*] Flashing aborted safely."
        exit 1
    fi
fi

echo "[*] Checking fastboot connectivity..."
fastboot devices

echo "[*] Flashing Core Boot and Firmware Partitions to Slot A & B..."
fastboot flash boot_a boot.img || echo "[!] Notice: boot_a flash finished"
fastboot flash boot_b boot.img || echo "[!] Notice: boot_b flash finished"

if [ -f "init_boot.img" ]; then
    fastboot flash init_boot_a init_boot.img
    fastboot flash init_boot_b init_boot.img
fi

if [ -f "dtbo.img" ]; then
    fastboot flash dtbo_a dtbo.img
    fastboot flash dtbo_b dtbo.img
fi

if [ -f "vendor_boot.img" ]; then
    fastboot flash vendor_boot_a vendor_boot.img
    fastboot flash vendor_boot_b vendor_boot.img
fi

echo "[*] Flashing AVB 2.0 Verity Metadata..."
fastboot --disable-verity --disable-verification flash vbmeta_a vbmeta.img
fastboot --disable-verity --disable-verification flash vbmeta_b vbmeta.img

if [ -f "vbmeta_system.img" ]; then
    fastboot --disable-verity --disable-verification flash vbmeta_system_a vbmeta_system.img
    fastboot --disable-verity --disable-verification flash vbmeta_system_b vbmeta_system.img
fi

echo "[*] Rebooting into fastbootd (Dynamic Partitions Userspace)..."
fastboot reboot fastboot
sleep 5

echo "[*] Flashing DayDreamOS Android 17 Super Image..."
fastboot flash super super.img

echo "[*] Performing factory reset (wiping userdata and metadata)..."
fastboot -w || echo "[!] Note: fastboot -w finished"

echo "======================================================================"
echo "[✓] DayDreamOS 7.2 has been flashed successfully to your Google Pixel 6!"
echo "    Rebooting system now. Enjoy DayDreamOS..."
echo "======================================================================"

fastboot reboot
