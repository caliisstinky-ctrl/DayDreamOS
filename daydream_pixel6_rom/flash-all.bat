@echo off
REM ==============================================================================
REM DayDreamOS 7.2 (DreamWeaver) • Android 17
REM Windows Fastboot Installation Script for Google Pixel 6 ("oriole")
REM ==============================================================================

echo ======================================================================
echo           DayDreamOS 7.2 • Google Pixel 6 (oriole) Fastboot Flasher   
echo                       Aesthetic Tranquility • Android 17              
echo ======================================================================

where fastboot >nul 2>nul
if %errorlevel% neq 0 (
    echo [!] Error: fastboot.exe could not be found.
    echo     Please install Android Platform-Tools and add to PATH.
    pause
    exit /b 1
)

echo [*] Checking connected Fastboot devices...
fastboot devices

echo [*] Flashing boot partitions...
fastboot flash boot_a boot.img
fastboot flash boot_b boot.img

if exist init_boot.img (
    fastboot flash init_boot_a init_boot.img
    fastboot flash init_boot_b init_boot.img
)

if exist dtbo.img (
    fastboot flash dtbo_a dtbo.img
    fastboot flash dtbo_b dtbo.img
)

if exist vendor_boot.img (
    fastboot flash vendor_boot_a vendor_boot.img
    fastboot flash vendor_boot_b vendor_boot.img
)

echo [*] Disabling verity and flashing vbmeta...
fastboot --disable-verity --disable-verification flash vbmeta_a vbmeta.img
fastboot --disable-verity --disable-verification flash vbmeta_b vbmeta.img

if exist vbmeta_system.img (
    fastboot --disable-verity --disable-verification flash vbmeta_system_a vbmeta_system.img
    fastboot --disable-verity --disable-verification flash vbmeta_system_b vbmeta_system.img
)

echo [*] Rebooting to fastbootd userspace...
fastboot reboot fastboot
timeout /t 5 /nobreak >nul

echo [*] Flashing DayDreamOS Android 17 Super partition...
fastboot flash super super.img

echo [*] Formatting data (Wipe)...
fastboot -w

echo ======================================================================
echo [✓] DayDreamOS 7.2 has been flashed successfully to your Google Pixel 6!
echo     Rebooting system now...
echo ======================================================================

fastboot reboot
pause
