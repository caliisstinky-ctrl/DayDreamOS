# DayDreamOS build runbook

Base: LineageOS 24.0 (Android 17), device `oriole` (Pixel 6).
Verified against LineageOS wiki/GitHub 2026-12-20. Re-verify the official
install page (https://wiki.lineageos.org/devices/oriole/install/) before
flashing anything.

## 1. Machine requirements

Per LineageOS wiki (lineage-21 and up, covers 24.0):

- x86_64 Linux (Ubuntu 20.04 LTS tested upstream; recent 64-bit Linux OK)
- **64 GB RAM** (less = much slower; ZRAM helps)
- **400 GB free disk**, SSD strongly recommended; +25–50 GB for ccache
- `git lfs install`, Python 3 (`python-is-python3`); OpenJDK ships in-tree

Options that meet this: a beefy local PC, a rented cloud VM by the hour
(~$3–4 of compute per full build on a 64 GB instance), or a Crave.io FOSS
build server if the application is approved (see CRAVE_APPLICATION.md).

## 2. Sync the source

```bash
mkdir -p ~/android/daydreamos && cd ~/android/daydreamos
repo init -u https://github.com/LineageOS/android.git -b lineage-24.0 --git-lfs --no-clone-bundle
# DayDreamOS additions (vendor skeleton, launcher, TheMuppets vendor):
mkdir -p .repo/local_manifests
cp /path/to/daydreamos/local_manifests/daydreamos.xml .repo/local_manifests/
repo sync -c -j"$(nproc)"
```

Notes:

- `breakfast oriole` (below) runs LineageOS **roomservice**, which
  auto-fetches the device chain: `android_device_google_oriole` (stub) →
  `android_device_google_raviole` (real tree) →
  `android_device_google_gs101` + `android_device_google_raviole-kernels`
  (prebuilt 6.1 kernel). It writes `.repo/local_manifests/roomservice.xml`
  — don't edit that file; ours is `daydreamos.xml`.
- Roomservice does **not** fetch proprietary vendor blobs. Two options:
  1. **TheMuppets (fast):** already in `daydreamos.xml`
     (`TheMuppets/proprietary_vendor_google_oriole`, branch `lineage-24.0`,
     syncs to `vendor/google/oriole`).
  2. **Extract (official):** with the phone on latest LineageOS 24.0,
     ADB + root: `cd device/google/oriole && ./extract-files.py`.
     Blobs land in `vendor/google/`. Some setups need vendor populated
     before `breakfast` succeeds — rerun `breakfast` after extracting.
- Do **not** add `android_device_google_gs-common` — it has no
  `lineage-24.0` branch and isn't in the 24.0 dependency chain.

## 3. Build

```bash
source build/envsetup.sh
breakfast oriole          # fetches device trees, sets lunch target
export USE_CCACHE=1
ccache -M 50G             # first time only
brunch oriole             # build + OTA zip
```

Or use the parameterized script: `scripts/build.sh --help`.

Output: `out/target/product/oriole/lineage-24.0-<date>-UNOFFICIAL-oriole.zip`
plus `boot.img`, `dtbo.img`, `vendor_boot.img` (recovery) in the same dir.

Build variant is **userdebug** (LineageOS standard: `ro.debuggable=1`,
rooted debugging, SELinux enforcing). Don't ship `eng`. A `user` build
only makes sense for a future hardened/relock project.

First full build: ~40 min on a 72-core/64 GB machine, ~6 hours on
6 cores/64 GB (Google's figures). Incremental builds with ccache are far
faster — avoid `make clean` unless truly needed.

## 4. Signing

Default builds are signed with public test-keys — fine for personal
testing, **not** for public releases (anyone can sign as you).

Generate release keys once, back them up immediately (encrypted/air-gapped;
losing them means existing installs can't OTA to new-key builds):

```bash
subject='/C=US/ST=California/L=Mountain View/O=DayDreamOS/OU=DayDreamOS/CN=DayDreamOS/emailAddress=caliisstinky@gmail.com'
mkdir -p ~/.android-certs
for cert in bluetooth cyngn-app media networkstack nfc platform releasekey sdk_sandbox shared testcert testkey verity; do
  ./development/tools/make_key ~/.android-certs/$cert "$subject"
done
```

⚠️ The exact key list changes per Android version (newer branches add
`verifiedboot`, APEX keys need RSA-4096, ~50 APEX keys for full re-signing).
Confirm against the synced tree before generating; missing-key errors at
sign time tell you what's absent. Generate **once** — see backup warning.

Two signing flows; pick one before the first public build and stay with it:

- **Post-build re-sign (documented):**
  ```bash
  mka target-files-package otatools
  sign_target_files_apks -o -d ~/.android-certs \
    --extra_apks <APEX/APK>=~/.android-certs/<key> \
    --extra_apex_payload_key <APEX>=~/.android-certs/<key>.pem \
    $OUT/obj/PACKAGING/target_files_intermediates/*-target_files*.zip \
    signed-target_files.zip
  ota_from_target_files -k ~/.android-certs/releasekey \
    --block --backup=true signed-target_files.zip signed-ota_update.zip
  ```
- **In-tree dev-keys (community practice):** keys in
  `vendor/lineage-priv/keys/` (private repo, never publish) +
  `PRODUCT_DEFAULT_DEV_CERTIFICATE`. Keys must have no password.

**Verified boot:** ship with unlocked bootloader like official LineageOS.
Do **not** relock — LineageOS explicitly warns relocking can brick.
Custom AVB key relock is possible on Pixels but is a separate high-risk
project, out of scope for v1.

**OTA updates:** the LineageOS Updater app reads `lineage.updater.uri`
(HTTPS required) and expects a JSON build list (format version depends on
branch — verify against the tree's Updater source). Until an OTA server
exists, updates are manual: `adb -d reboot sideload`, then
`adb -d sideload <zip>` in Lineage Recovery. Signature verification always
applies; the zip must be signed with the installed build's keys.

## 5. Flashing (summary — follow the official wiki page)

⚠️ **Brick risk.** Wrong firmware or wrong codename files can permanently
damage the phone. Back up everything; unlocking wipes data.

Prerequisite: **Android 17 stock OS, latest security update**, booted once
on stock (verify calls/SMS/VoLTE work). Another custom ROM does not count.

```bash
# Unlock (once, wipes): enable OEM unlocking + USB debugging first
adb -d reboot bootloader
fastboot devices
fastboot flashing unlock
# Flash additional partitions + recovery
fastboot flash boot boot.img
fastboot flash dtbo dtbo.img
fastboot reboot bootloader
fastboot flash vendor_boot vendor_boot.img
# Reboot to Recovery, then:
#   Factory Reset -> Format data / factory reset
#   Apply update -> Apply from ADB
adb -d sideload lineage-24.0-<date>-UNOFFICIAL-oriole.zip
# ~47% / "Total xfer: 1.00x" = success. Sideload GApps now if wanted.
# Reboot system. First boot can take up to 15 minutes.
```

Only ever flash files built for `oriole` on a Pixel 6 — `raven` (6 Pro)
files can leave it unbootable.

## 6. Crave.io flow (if approved)

Rules that matter: never build or `repo sync` in the devspace (ban risk),
one build at a time, one device per build, public FOSS repos only, avoid
`--clean` abuse (turns 15–30 min incremental into 3–4 hours).

```bash
# In devspace: clone a pre-synced base project (check IDs first)
crave clone list
crave clone create --projectID <lineage-24-base-id> /crave-devspaces/DayDreamOS
cd /crave-devspaces/DayDreamOS

# Build (all commands in one crave run):
crave run --no-patch -- "rm -rf .repo/local_manifests; \
  git clone https://github.com/caliisstinky-ctrl/DayDreamOS --depth 1 .repo/local_manifests-repo; \
  mkdir -p .repo/local_manifests; \
  cp .repo/local_manifests-repo/local_manifests/daydreamos.xml .repo/local_manifests/; \
  /opt/crave/resync.sh; \
  source build/envsetup.sh; \
  breakfast oriole; \
  brunch oriole"

# Retrieve artifacts
crave pull out/target/product/oriole/*.zip
crave pull out/target/product/oriole/*.img
```

`crave.conf` (from dashboard → API Keys) contains your auth token — treat
as a secret, never commit it. Free queue is default; `--platform
aosp-silver` is the paid queue if wallet tokens exist. Verify a
LineageOS 24 / Android 17 base project exists via `crave clone list`
before planning around it.

Avoid the GitHub Actions crave_aosp_builder route: upstream is archived
and there are reports of GitHub restricting Actions access for it. Direct
CLI/devspace avoids that risk.

## 7. Cloud VM flow (fallback)

1. Rent an x86_64 VM: ≥16 vCPU, 64 GB RAM, ≥400 GB SSD (spot/preemptible
   is cheapest; expect possible restarts).
2. Install deps, `git lfs install`, sync (section 2), build (section 3)
   or run `scripts/build.sh`.
3. Download the zip + images + checksums, then **shut the VM down**.
4. Keep signing keys off the VM if possible; sign locally or inject keys
   only for the signing step and wipe after.
