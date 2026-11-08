# DayDreamOS 7.2 (DreamWeaver) • Google Pixel 6 ("oriole")
## Android 17 Custom ROM Official Installation & Flashing Guide

---

### Device Information
* **Target Device**: Google Pixel 6 (Code: `oriole`)
* **Processor / SoC**: Google Tensor G1 (GS101, Titan M2 Security)
* **Android Version**: Android 17 (Vanilla Dream)
* **Kernel Version**: Linux 5.10.205-DayDream-Netlink+
* **Partition Scheme**: Dynamic Partitions with Virtual A/B (VAB)

---

### Prerequisites
1. **Google Pixel 6 (`oriole`)** with battery charged to at least 60%.
2. **Official Google USB Type-C Cable** connected to a USB 3.0/3.1 port.
3. **Android SDK Platform-Tools (Fastboot & ADB)** version 35.0.0 or higher.
4. **Unlocked Bootloader**:
   * On your Pixel 6: Go to `Settings > About phone` and tap `Build number` 7 times to enable Developer options.
   * Go to `Settings > System > Developer options` and toggle **OEM unlocking** and **USB debugging**.
   * Reboot to bootloader: `adb reboot bootloader`
   * Unlock bootloader: `fastboot flashing unlock` (Confirm on phone screen using volume buttons and power key. Note: this will factory reset).

---

### Flashing via Fastboot (Recommended Method)

#### Step 1: Download & Extract DayDreamOS ROM Package
Extract the `DayDreamOS-7.2-oriole-OFFICIAL.zip` archive into your `platform-tools` folder.

Package contents:
* `boot.img` (Android 17 GKI Kernel + Ramdisk)
* `init_boot.img` (Pixel 6 Ramdisk init)
* `dtbo.img` (Device Tree Blob Overlay for Tensor G1)
* `vendor_boot.img` (Vendor Ramdisk with GS101 firmware)
* `vbmeta.img` (AVB 2.0 Verity Metadata)
* `vbmeta_system.img` (System Verity Metadata)
* `super.img` (Dynamic Partitions: system, system_ext, product, vendor)
* `flash-all.sh` (Linux / macOS fastboot automated flash script)
* `flash-all.bat` (Windows fastboot automated flash script)

#### Step 2: Boot Pixel 6 to Fastboot Mode
```bash
adb reboot bootloader
# Verify connection
fastboot devices
```
You should see: `<serial_number>   fastboot`

#### Step 3: Run the Automated Flasher
* **On Linux / macOS:**
  ```bash
  chmod +x flash-all.sh
  ./flash-all.sh
  ```
* **On Windows:**
  Double click `flash-all.bat` or run:
  ```cmd
  flash-all.bat
  ```

---

### Manual Step-by-Step Fastboot Commands (For Advanced Users)

If you prefer to flash individual partitions manually:

```bash
# 1. Ensure target device is oriole
fastboot getvar product
# Expected output: product: oriole

# 2. Flash core boot partitions to both slots
fastboot flash boot_a boot.img
fastboot flash boot_b boot.img
fastboot flash init_boot_a init_boot.img
fastboot flash init_boot_b init_boot.img
fastboot flash dtbo_a dtbo.img
fastboot flash dtbo_b dtbo.img
fastboot flash vendor_boot_a vendor_boot.img
fastboot flash vendor_boot_b vendor_boot.img

# 3. Disable verity & verification for custom ROM signature
fastboot --disable-verity --disable-verification flash vbmeta_a vbmeta.img
fastboot --disable-verity --disable-verification flash vbmeta_b vbmeta.img

# 4. Reboot into fastbootd (Dynamic Partitions Userspace)
fastboot reboot fastboot

# 5. Flash Super Partition (contains system, system_ext, product, vendor)
fastboot flash super super.img

# 6. Wipe User Data (Required on first install from stock)
fastboot -w

# 7. Reboot into DayDreamOS 7.2!
fastboot reboot
```

---

### Flashing via Custom Recovery (TWRP / DayDream Recovery)

1. Boot into DayDream Recovery or TWRP:
   `fastboot boot vendor_boot.img`
2. In Recovery:
   * Select `Wipe > Factory Reset` (Format `/data` to remove encryption).
   * Select `Apply Update > Apply from ADB`.
3. On your computer:
   ```bash
   adb sideload DayDreamOS-7.2-oriole-OFFICIAL.zip
   ```
4. Once completed (shows Step 2/2 completed), tap **Reboot System**.

---

### Post-Install Verification & Features
* **Calming Boot Animation**: On initial boot, you will be greeted by the serene DayDreamOS cosmic boot sequence.
* **Pixel 6 Features**: Google Tensor TPU voice processing, 90Hz Smooth Display, In-Display Optical Fingerprint (UDFPS), and Unlimited Google Photos backup are active out-of-the-box.
* **Customization Hub**: Open `Settings > DayDream Space` to access all status bar, Monet, Quick Settings, lockscreen, and hardware mods.
