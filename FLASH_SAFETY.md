# DayDreamOS — Flash Safety: bugs expected, bricks avoided

> **Honest status first: DayDreamOS is not flashable today, because no
> build exists.** Nothing has been compiled, flashed, or tested
> (`README.md`, `FIRST_BUILD_PLAYBOOK.md`). No document can guarantee a
> future build is "fully flashable" — only a build that has booted on a
> real Pixel 6 proves that. What this file does is make bricking as
> close to impossible as process can: hard gates before flashing, a
> known-good rescue path at every step, and explicit NO-GO conditions.
> **Bugs are expected in early builds. A brick should not be one of
> them** — if every gate below passes and the rescue path is staged
> before you start, the worst realistic outcome is "reflash the last
> known-good build or stock," not a dead phone.

Companion docs: `BUILD.md` (runbook), `FIRST_BUILD_PLAYBOOK.md`
(build-day sequence; its commands + the official LineageOS wiki win
over this file if anything drifts), `CHECKLIST.md`, `WILD_FEATURES.md`.
Anything marked *(verify in tree / on wiki)* must be re-checked against
the synced `lineage-24.0` tree and
<https://wiki.lineageos.org/devices/oriole/install/> on flash day —
partition names, firmware requirements, and steps drift per release.

---

## 0. The non-negotiables

1. **First build = stock LineageOS, zero DayDreamOS changes.**
   Prove base + device tree + vendor blobs boot before adding anything
   (`FIRST_BUILD_PLAYBOOK.md` §4–6). A stock-build failure is an
   upstream/blob problem, never debugged with DayDreamOS patches.
2. **One logical change per build, boot-test after each.** A bootloop
   must have exactly one suspect (`patches/README.md` hygiene).
3. **Rescue staged before flashing, not improvised after.** Last
   known-good zip + images + checksums on disk, stock factory image
   downloaded, cable that is known to work in fastboot.
4. **Never relock the bootloader** on a DayDreamOS/LineageOS build.
   AVB relock is explicitly out of scope (`patches/README.md` #12,
   `WILD_FEATURES.md` "Explicitly NOT wild"). Relocking with the wrong
   keys/state is the classic Pixel brick.
5. **SELinux enforcing, always.** Never ship or flash a permissive
   build to make denials go away (`vendor/daydreamos/sepolicy/README.md`).

## 1. Device assert — `oriole` only, no exceptions

- DayDreamOS v1 targets **Google Pixel 6, codename `oriole`** (Tensor
  GS101, `raviole` device tree) and nothing else.
- **`raven` (Pixel 6 Pro) files on an `oriole` can leave it
  unbootable.** Same for any other codename. No "close enough."
- Verify the device three ways before flashing:
  1. `adb shell getprop ro.product.device` → must print `oriole`
     (on stock, before unlocking).
  2. Bootloader screen product name, and `fastboot getvar product`
     → `oriole`.
  3. Every filename you are about to flash contains `oriole`
     (zip, `boot.img`, `dtbo.img`, `vendor_boot.img`).
- The OTA zip itself should assert the device in its updater script
  (`assert(getprop("ro.product.device") == "oriole" ...)` — LineageOS
  builds do this by default; *(verify in tree)* that DayDreamOS builds
  keep the assert and never remove it "to make flashing easier").
  If recovery refuses a zip on device-assert grounds, **believe it**.
- **NO-GO:** any of the three checks disagrees, or a file's codename
  is missing/ambiguous. Stop; re-download/rebuild. Do not force-flash
  with `--force` or by editing asserts.

## 2. Required stock firmware baseline

- Prerequisite: **Android 17 stock, latest security update**, booted
  once on stock with calls/SMS/VoLTE verified (`BUILD.md` §5,
  playbook §6). Another custom ROM does **not** count as the baseline.
- Why: bootloader, baseband/radio, and vendor firmware partitions come
  from stock; LineageOS/DayDreamOS does not replace them. Stale
  firmware = broken calls/camera/fingerprint or no boot, even with a
  perfect ROM zip.
- Record before flashing (build notes, per playbook §5):
  - Stock build fingerprint: `adb shell getprop ro.build.fingerprint`
  - Bootloader version: `fastboot getvar version-bootloader`
  - Baseband version: `adb shell getprop gsm.version.baseband`
  - Security patch level: `adb shell getprop ro.build.version.security_patch`
- Compare against the LineageOS wiki install page's stated prerequisite
  **the same day you flash** *(verify on wiki)* — if the wiki names a
  minimum stock build/date, that number wins over this file.
- **NO-GO:** phone is not on the required stock Android 17 build, or
  stock telephony was never verified working. Return to stock first
  (§9), boot it, verify, then restart.

## 3. Partition images — what gets flashed, and what never does

Standard LineageOS `oriole` flow (playbook §6; wiki wins):

| File | Flashed how | Notes |
|---|---|---|
| `boot.img` | `fastboot flash boot boot.img` | Kernel + ramdisk. Wrong-codename boot = no boot. |
| `dtbo.img` | `fastboot flash dtbo dtbo.img` | Device-tree overlays. Must match the boot image's build. |
| `vendor_boot.img` | `fastboot reboot bootloader`, then `fastboot flash vendor_boot vendor_boot.img` | Contains recovery. Missing/wrong = no recovery to sideload from. |
| `lineage-24.0-<date>-UNOFFICIAL-oriole.zip` (later: DayDreamOS zip) | Recovery → Apply update → Apply from ADB → `adb -d sideload <zip>` | The ROM itself. ~47% / `Total xfer: 1.00x` = success. |

Rules:

- **All four files from the same build.** Never mix `boot.img` from
  build A with a zip from build B "because only the launcher changed."
  Kernel/vendor_boot/zip mismatches are a top bootloop cause.
- **Never flash `vbmeta.img` with `--disable-verity` /
  `--disable-verification` flags** as a shortcut, and never flash a
  vbmeta from another device/build. See §4.
- **Never flash individual partitions from a stock factory image over
  a custom ROM** (or vice versa) outside the full return-to-stock
  procedure (§9). Partial mixes create unbootable hybrids.
- GApps (optional, not included): sideload **immediately after the ROM
  zip, before first boot**, in the same recovery session. Flashing
  GApps after booting once causes permission/crash loops that look
  like ROM bugs.
- **NO-GO:** any of the four files missing, from different builds, or
  checksum-mismatched (§8). Do not start flashing "to see how far it
  gets."

## 4. vbmeta / AVB handling

- Bootloader stays **unlocked** (like official LineageOS). Unlocked =
  AVB verification is not enforcing custom-ROM signatures at boot;
  that is the expected, supported state for DayDreamOS v1.
- Do **not** relock, do not enroll custom AVB keys, do not flash
  modified vbmeta images in v1. Relock support is patch #12: hard,
  very high brick risk, out of scope until/unless it gets its own
  design + test device.
- If a guide for another ROM tells you to flash vbmeta with
  verification disabled: that guide is not for this ROM. Stop and
  check `BUILD.md`/wiki instead.
- **NO-GO:** any step requiring bootloader relock or vbmeta surgery.
  That is a different project with a sacrificial test device.

## 5. A/B slots

- Pixel 6 is an A/B (seamless-update) device: most partitions exist
  twice (`boot_a`/`boot_b`, etc.), recovery lives in `vendor_boot`,
  and OTA sideload writes the **inactive** slot, then switches.
- Consequences to respect:
  - After sideloading, the phone boots the *other* slot. A "successful"
    flash that boots the old build usually means the slot didn't
    switch or the sideload failed silently — check recovery output,
    don't just reflash blindly.
  - `fastboot getvar current-slot` tells you where you are;
    `fastboot --set-active=<a|b>` exists, but **only** use it as a
    deliberate rescue step (§9), never as routine. Setting active to
    a half-written slot is how a recoverable failure becomes a loop.
  - The inactive slot is your safety net *only until* the next OTA
    overwrites it. It is not a backup strategy.
  - Magisk/root patching of `boot.img` is per-slot: after an OTA
    slot switch, root is gone until re-patched on the new slot
    (expected, not a bug). Patch only the boot image from the exact
    build you are running (§3 same-build rule).
- **NO-GO:** you don't know which slot is active, or slots contain
  mismatched builds and you can't say which is known-good. Identify
  first (`getvar current-slot`, build dates in notes), flash second.

## 6. Dirty vs clean flash rules

| Situation | Rule |
|---|---|
| First install from stock | **Clean.** Unlocking wipes; recovery → Factory Reset → Format data. No exceptions. |
| DayDreamOS build → next DayDreamOS build, same signing keys, same Android version | Dirty (sideload over) is OK for iteration, *after* the base is proven. Format if anything misbehaves and you need a clean read (playbook §8). |
| Signing keys change (test-keys → release keys, or any key rotation) | **Clean.** Signature verification will (correctly) refuse OTA over mismatched keys; forcing it = data incompatibility loops. |
| Android version jump (e.g. 17 → 18 base) | **Clean**, unless upstream LineageOS explicitly supports dirty for that jump *(verify on wiki)*. |
| Coming from another custom ROM / BlueOS / stock | **Clean.** Always. |
| Adding/removing GApps | **Clean** (or accept crash loops). GApps go in before first boot (§3). |
| Bootloop after a dirty flash | Format data once (§9) before declaring the build bad — data incompatibility is the most common cause. |

- "Clean" means **Format data / factory reset in recovery**, not just
  wiping cache (there is no useful cache wipe on modern A/B devices).
- **NO-GO:** dirty-flashing across keys, versions, or ROMs to "save
  setup time." That time is repaid, with interest, debugging ghosts.

## 7. Backup checklist (before unlock, before every clean flash)

Unlocking the bootloader **wipes data**. So does Format data. Assume
everything on the phone is gone and be pleasantly surprised.

- [ ] Internal storage copied off-device and **verified readable**
      (photos, downloads, documents — open a few files from the copy).
- [ ] 2FA seeds / authenticator export, passkeys, banking app
      re-enrollment plan. Some apps refuse custom ROMs entirely —
      know which of yours do *before* wiping.
- [ ] Chat backups (and their encryption keys/passwords) exported.
- [ ] Sleek Launcher / DayDreamOS settings JSON + preset packs
      exported (`WILD_FEATURES.md` #17/#23), Phantom Coin balance
      included in backup.
- [ ] Magisk modules list recorded; **all modules disabled** before
      flashing a new build (a module built for the old build is a
      classic bootloop cause — §9). Re-enable one at a time after.
- [ ] EFS/persist-type partitions: on Pixel, modem/identity data lives
      in partitions (`persist`, modem EFS equivalents) that the
      LineageOS flow never touches — **the rule is don't touch them**.
      No `fastboot erase persist`, no flashing persist/EFS images
      from the internet, ever. If a guide says to erase persist to
      "fix" something, that guide is a brick recipe. *(Verify exact
      partition list in tree/wiki; the rule stands regardless.)*
- [ ] Last known-good build archived: zip + `boot`/`dtbo`/`vendor_boot`
      + `SHA256SUMS.txt` + build notes (playbook §5).
- [ ] Stock Android 17 factory image for `oriole` downloaded and
      checksum-verified — the ultimate rescue (§9).
- [ ] Charge > 50%, known-good USB cable, `adb devices` and
      `fastboot devices` both see the phone.

**NO-GO:** backup unverified, modules still enabled, no known-good
build or stock image on disk, battery low, flaky cable. Flashing is
never urgent enough to skip this list.

## 8. Pre-flash verification checklist

Run through this immediately before flashing, every time:

- [ ] Device assert: `oriole` confirmed three ways (§1).
- [ ] Stock firmware baseline recorded and meets wiki prerequisite (§2)
      — first install only; later builds: current build + keys noted.
- [ ] All four files present, same build, `oriole` in every name (§3).
- [ ] **Checksums:** `sha256sum -c SHA256SUMS.txt` passes for zip +
      images. A mismatch = corrupted download/build artifact. Re-pull,
      never flash.
- [ ] **Zip integrity:** `unzip -t <zip>` (or equivalent) completes
      without errors; zip opens and contains the expected payload
      (`payload.bin` for A/B OTA zips *(verify in tree)*).
- [ ] **Build fingerprint sanity:** build notes record date, branch
      (`lineage-24.0`), commit/state of local manifest, and which
      DayDreamOS layer (if any) this build adds. One change (§0).
- [ ] **Signing continuity:** zip signed with the same keys as the
      installed build for dirty/OTA; if keys changed, clean flash
      planned (§6). Test-key builds are personal-testing only, never
      public releases (`BUILD.md` §4).
- [ ] **SELinux:** build is enforcing. If you cannot confirm, assume
      the build is wrong — permissive is a NO-GO for anything beyond
      a throwaway debug boot that never touches real data.
- [ ] **`userdebug` warnings understood:** DayDreamOS v1 is
      `userdebug` (rooted debugging available, LineageOS standard).
      That means: `adb root` works, debug surface is larger than a
      `user` build, and some apps may treat the device as less
      trustworthy. Fine for the target audience; never market it as
      hardened. Release builds keep SELinux enforcing regardless.
- [ ] Wild-features gate: any SystemUI/framework feature in this build
      (`WILD_FEATURES.md` v2/later) landed **alone**, with its
      Sleek-APK fallback already shipping. No bundled experiments.
- [ ] Rescue staged: known-good build + stock image + this file +
      wiki page open (§7).

**NO-GO summary — stop and fix, do not flash, if any is true:**
wrong/ambiguous codename · stock baseline not met · files missing,
mixed-build, or checksum-mismatched · keys changed but dirty flash
planned · permissive SELinux · relock/vbmeta step required ·
backup unverified · Magisk modules enabled · battery/cable doubtful ·
you can't name the one change this build adds over the last known-good.

## 9. Rescue & bootloop recovery

Work top to bottom; stop at the first step that boots. Note exactly
where it stops (Google logo / boot animation / setup crash-loop) —
that detail is the diagnosis.

1. **Wait first.** First boot can take up to 15 minutes. A slow first
   boot is not a bootloop; repeated logo → reboot cycles are.
2. **Safe mode** (third-party apps disabled): if it boots in safe
   mode, a user app/module is the culprit, not the ROM. Uninstall/
   disable suspects, reboot normally. *(Verify safe-mode entry for
   the build — typically long-press Power off in the power menu, or
   volume-down during boot.)*
3. **Disable Magisk modules:** if rooted, boot with modules disabled
   (Magisk safe-mode / module-disable flag via recovery or
   `adb` if reachable) or flash the **unpatched stock `boot.img`
   from the exact same build** (§3/§5) to remove root+modules from
   the equation. Re-root only after the ROM boots clean.
4. **Format data** in Lineage Recovery (Factory Reset → Format data),
   reboot. Fixes data-incompatibility loops (dirty flash across
   keys/versions/GApps changes). This wipes — §7 backup is why
   that's survivable.
5. **Reflash last known-good:** `boot`/`dtbo`/`vendor_boot` from the
   archived known-good build, then sideload its zip (playbook §9).
   If the inactive slot still holds known-good and hasn't been
   overwritten, slot switch (`fastboot --set-active=...`, §5) is the
   faster version — only when you *know* that slot is good.
6. **Return to stock:** Google factory image / Android Flash Tool
   for `oriole`, boot stock once, verify calls/SMS, then restart
   from §2. This is also the reset button for a wrong firmware
   baseline. Use the full official procedure — never partial
   partition mixes (§3).
7. **Fastboot not seeing the phone:** different cable/port, confirm
   bootloader mode, `fastboot devices` must list it before any flash
   command. Force-restart: power + volume-up held *(verify combo on
   wiki)*, then hardware keys to bootloader/recovery.

What rescue can **not** fix — the true brick paths this file exists
to prevent: relocking the bootloader on a custom build (§4),
flashing wrong-codename bootloader/radio firmware, erasing
persist/EFS partitions (§7), interrupting a bootloader/radio flash
(dead battery, yanked cable mid-firmware-write). Everything else —
bad zip, bad module, bad data, bad layer — is recoverable with the
steps above, which is the whole point: **bugs, not bricks.**

## 10. Signing / OTA key continuity

- Generate release keys **once**, back up encrypted + offline the same
  day, never commit, never leave on a build server (`BUILD.md` §4,
  playbook §7).
- Losing keys = existing installs can't OTA to new-key builds
  (clean flash required, §6). Leaking keys = anyone can sign as
  DayDreamOS; treat as a security incident, rotate + clean-flash
  release.
- OTA endpoint (when it exists): HTTPS only, JSON format verified
  against the 24.0 Updater *(verify in tree)*, and every OTA zip
  checksum-published alongside (§8 applies to OTA exactly as to
  manual sideload — signature verification always applies).

---

*Bottom line: DayDreamOS earns the word "flashable" only after a build
boots on real `oriole` hardware and survives this checklist. Until
then: pre-release, planned, and gated like it matters — because the
phone on the other end of the cable is someone's daily driver.*
