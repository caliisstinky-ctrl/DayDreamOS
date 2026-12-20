# DayDreamOS first-build playbook — the day Crave approves

Companion to `BUILD.md` (the runbook; its commands win if anything here
drifts) and `CHECKLIST.md` (phases). This file is the ordered, do-it-in-this-
sequence version for the first Crave build. Context: DayDreamOS, FOSS Android
17 ROM for Pixel 6 (`oriole`) based on LineageOS 24.0; Crave.io build-server
application submitted 2026-12-20.

**Golden rule for day one: build and flash STOCK LineageOS first.** No
DayDreamOS vendor config, no Sleek Launcher, no patches, no branding. If the
stock build doesn't boot, you want to know it's the base/device/vendor-blob
chain — not your changes. DayDreamOS layers go on one at a time afterwards
(§8).

---

## 0. Before you touch anything (15 min)

- [ ] Re-read `BUILD.md` §5 and the official install page
      (https://wiki.lineageos.org/devices/oriole/install/). If they disagree,
      the wiki wins. Re-verify it the same day you flash.
- [ ] Confirm the phone is a Pixel 6, codename `oriole`. **Never** flash
      `raven` (Pixel 6 Pro) files on it — that can leave it unbootable.
- [ ] Phone charged > 50%, a known-good USB cable, `adb`/`fastboot` working
      on your computer (`adb devices`, `fastboot devices` both see it).
- [ ] Full backup of the phone taken and verified readable (photos, 2FA
      seeds, chats, files). Unlocking the bootloader **wipes data**.
- [ ] Decide now where build artifacts and checksums will live locally
      (e.g. `~/daydreamos-builds/<date>-stock/`) so pulled files don't end
      up scattered in Downloads.

## 1. Crave account setup

1. Accept the invite / log in to the Crave dashboard with the account from
   the application (the email used on the application form).
2. Read the current FOSS/build rules in the dashboard once, in full, before
   running anything. The rules that matter most (BUILD.md §6):
   - **Never build or `repo sync` inside the devspace** — ban risk. The
     devspace is for editing/cloning; builds go through `crave run`.
   - **One build at a time, one device per build.**
   - **Public FOSS repos only** — everything the build fetches must be
     public. (This is why the DayDreamOS repo and Sleek Launcher source
     need to be public before they can be part of a Crave build; see
     `CHECKLIST.md` Phase 0.)
   - **Avoid `--clean` / clean builds** — they turn a 15–30 min incremental
     build into 3–4 hours of shared queue time and are exactly the abuse
     pattern the rules target.
3. Confirm you're on the free queue. `--platform aosp-silver` is the paid
   queue — only use it if wallet tokens deliberately exist; don't spend
   tokens by accident.

## 2. `crave.conf` — secret handling

`crave.conf` (dashboard → API Keys) contains your auth token. Treat it like
a password:

- [ ] Download it from the dashboard and store it **only** where the Crave
      CLI expects it on your own machine, with owner-only permissions
      (`chmod 600 crave.conf`).
- [ ] **Never commit it** to any repo (DayDreamOS, Sleek Launcher, or
      anything else), never paste it into chat/issues/logs/screenshots,
      never `cat`/print it into a terminal you're screen-sharing or a log
      you might share. If you need to confirm it exists, `ls -l` it — don't
      print its contents.
- [ ] Add `crave.conf` to `.gitignore` in any repo you work in, as a
      belt-and-braces measure, *before* the first `git add -A` near it.
- [ ] If it ever leaks (committed, pasted, screenshot): rotate/regenerate
      the API key in the dashboard immediately, then clean up. Rotation
      first, cleanup second.
- [ ] Same discipline later for signing keys (BUILD.md §4): generate once,
      back up encrypted/offline immediately, never commit, never leave on
      a build server.

## 3. Devspace clone — check the base project exists first

In the devspace (editing/cloning only — no building, no `repo sync` here):

```bash
crave clone list
```

- [ ] Confirm a **LineageOS 24 / Android 17** base project exists and note
      its project ID. If only older LineageOS/Android bases exist, stop and
      re-plan (wait for a 24 base, or fall back to the cloud-VM route in
      BUILD.md §7) — do not try to force a 24.0 tree onto a mismatched base
      or sync the whole tree yourself in the devspace.
- [ ] Clone it (BUILD.md §6, substituting the real ID from the list):

```bash
crave clone create --projectID <lineage-24-base-id> /crave-devspaces/DayDreamOS
cd /crave-devspaces/DayDreamOS
```

- [ ] Sanity-check what you cloned: branch is `lineage-24.0`, tree looks
      like a LineageOS tree (`build/envsetup.sh` exists). Don't run
      `repo sync` or any build command in the devspace to "check" it.

## 4. First build: STOCK LineageOS, zero DayDreamOS changes

The point of this build is proving the base + device chain + vendor blobs.
The **only** addition to stock is the local manifest entry that fetches
proprietary vendor blobs (TheMuppets), because roomservice does not fetch
blobs (BUILD.md §2) and the build needs them. Everything else in
`local_manifests/daydreamos.xml` is currently commented out — keep it that
way for this build (vendor/daydreamos and Sleek Launcher stay out).

Prerequisite: `local_manifests/daydreamos.xml` must be reachable by the
build — the BUILD.md §6 flow clones the public DayDreamOS repo
(`https://github.com/caliisstinky-ctrl/DayDreamOS`) inside the build run.
If that repo isn't public/pushed yet (`CHECKLIST.md` Phase 0), do that
first; Crave builds only fetch public FOSS repos.

Run the whole thing as **one** `crave run` (BUILD.md §6):

```bash
crave run --no-patch -- "rm -rf .repo/local_manifests; \
  git clone https://github.com/caliisstinky-ctrl/DayDreamOS --depth 1 .repo/local_manifests-repo; \
  mkdir -p .repo/local_manifests; \
  cp .repo/local_manifests-repo/local_manifests/daydreamos.xml .repo/local_manifests/; \
  /opt/crave/resync.sh; \
  source build/envsetup.sh; \
  breakfast oriole; \
  brunch oriole"
```

What each step is doing, so failures are diagnosable:

| Step | Purpose | If it fails, suspect |
|---|---|---|
| clone DayDreamOS repo | fetch `daydreamos.xml` | repo not public / not pushed |
| `cp ... daydreamos.xml` | install local manifest (TheMuppets vendor blobs → `vendor/google/oriole`) | path drift in repo layout |
| `/opt/crave/resync.sh` | Crave's sanctioned sync inside the build run | network/manifest errors — read the exact project name in the error |
| `breakfast oriole` | roomservice fetches device chain: `android_device_google_oriole` stub → `android_device_google_raviole` → `android_device_google_gs101` + `android_device_google_raviole-kernels` (prebuilt 6.1 kernel); writes `.repo/local_manifests/roomservice.xml` (don't edit that file) | vendor blobs missing (some setups need `vendor/google/oriole` populated before `breakfast` succeeds — check the TheMuppets project actually synced), wrong branch |
| `brunch oriole` | build + OTA zip, `userdebug` variant | see failure modes, §9 |

Rules while it runs:

- [ ] **One build at a time.** Don't queue a second build "just in case",
      don't build another device in parallel.
- [ ] **No clean build.** If you have to re-run after a failure, re-run the
      same command; incremental state is your friend.
- [ ] Save the full build log locally. If it fails, the first real error
      (not the last cascade line) is what you debug or ask about.
- [ ] Expected output (BUILD.md §3):
      `out/target/product/oriole/lineage-24.0-<date>-UNOFFICIAL-oriole.zip`
      plus `boot.img`, `dtbo.img`, `vendor_boot.img` in the same directory.
      First full build time varies hugely with machine/queue — don't treat
      a long build as a hung build without checking log progress.

Note on `scripts/build.sh`: that's the parameterized script for a real
build machine / cloud VM (BUILD.md §7 fallback). On Crave, use the
`crave run` flow above — don't try to run `build.sh --sync` in the
devspace (that's exactly the devspace sync/build the rules ban).

## 5. Pull artifacts and verify them

```bash
crave pull out/target/product/oriole/*.zip
crave pull out/target/product/oriole/*.img
```

- [ ] Move the pulled files into your dated local folder (§0) immediately.
- [ ] Verify you have all four: the OTA zip, `boot.img`, `dtbo.img`,
      `vendor_boot.img`. Missing `vendor_boot.img` = no recovery to
      sideload from; don't start flashing.
- [ ] Checksum everything and keep the sums with the files:

```bash
cd ~/daydreamos-builds/<date>-stock && sha256sum -- * > SHA256SUMS.txt
```

- [ ] Confirm filenames say `oriole`, not `raven` or anything else.
- [ ] Record in a notes file: date, Crave base project ID, exact commit/
      state of `daydreamos.xml` used, build result. Future-you debugging a
      bootloop will want this.

## 6. Flash test — stock build (BUILD.md §5; wiki wins)

⚠️ **Brick risk.** Wrong firmware or wrong-codename files can permanently
damage the phone. Back up everything; unlocking wipes data. Do not relock
the bootloader afterwards — LineageOS explicitly warns relocking can brick
(BUILD.md §4); DayDreamOS ships unlocked like official LineageOS.

### Prerequisites checklist

- [ ] Phone is on **Android 17 stock OS, latest security update**, booted
      once on stock, calls/SMS/VoLTE verified working. Another custom ROM
      does **not** count as the prerequisite firmware.
- [ ] Full backup taken (§0) — unlocking wipes.
- [ ] Charge > 50%, good cable, `adb`/`fastboot` see the device.
- [ ] Artifacts verified (§5): `oriole` zip + `boot`/`dtbo`/`vendor_boot`.
- [ ] Official wiki install page open in front of you, re-read today.

### Flash sequence (summary — follow the wiki page step by step)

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
```

Then reboot to Recovery and, in Lineage Recovery:

- [ ] **Factory Reset → Format data / factory reset**
- [ ] **Apply update → Apply from ADB**, then from the computer:

```bash
adb -d sideload lineage-24.0-<date>-UNOFFICIAL-oriole.zip
```

- [ ] ~47% / `Total xfer: 1.00x` = success. (Sideload GApps now if wanted —
      DayDreamOS/LineageOS don't include Google apps.)
- [ ] Reboot system. First boot can take up to 15 minutes — don't
      force-restart a first boot that's merely slow; only intervene if
      it's clearly looping (repeated logo → reboot cycles).

### Post-flash verification (stock)

- [ ] Boots to LineageOS setup/home.
- [ ] Calls, SMS, VoLTE, mobile data.
- [ ] Wi-Fi, Bluetooth, NFC.
- [ ] Camera (front/rear), fingerprint unlock.
- [ ] Charging, battery percentage sane.
- [ ] Note anything broken in your build notes with the build date. A
      stock-build bug is an upstream/vendor-blob issue — don't chase it
      with DayDreamOS patches.

**Only when stock boots and basics work do you move to §8.** If stock
doesn't boot, §9 (bootloop recovery) — and do not layer changes on top of
a broken base.

## 7. Signing — not on day one, but decide before first public build

First stock/DayDreamOS test builds are signed with public test-keys: fine
for personal testing, **not** for public releases (anyone can sign as you).
Before any public release, follow BUILD.md §4 exactly:

- Generate release keys **once**, back up encrypted + offline immediately.
  Losing them means existing installs can't OTA to new-key builds; leaking
  them means anyone can sign as DayDreamOS.
- Confirm the exact key list against the synced tree (it changes per
  Android version; APEX keys etc.) before generating.
- Pick one flow — post-build re-sign or in-tree dev-keys
  (`vendor/lineage-priv/keys/`, private, never publish) — and stay with it.
- Never put keys on the Crave devspace/build nodes or commit them anywhere.

## 8. Layering DayDreamOS — one change at a time

Order follows `CHECKLIST.md` Phase 4 and `patches/README.md` (easy/low-risk
first). **One logical change per build, boot-test after each.** Dirty-flash
(sideload over the previous build, no format) for iterations once the base
is proven; format again if a change misbehaves and you need a clean read.

1. [ ] **Vendor skeleton only:** copy `vendor/daydreamos/` into the tree at
       `vendor/daydreamos/` (or uncomment the
       `caliisstinky-ctrl/android_vendor_daydreamos` project in
       `daydreamos.xml` once that repo exists — see the TODO in the
       manifest), inherit `vendor/daydreamos/config/common.mk` from the
       device product makefile. Build, flash, boot. (Note: `common.mk`
       already lists `SleekLauncher` in `PRODUCT_PACKAGES` — either land
       the launcher module in the same step or temporarily hold that line;
       a missing module fails the build.)
2. [ ] **Branding/props:** `ro.daydreamos.*` properties, About-screen name,
       build display ID (patch #1). Boot-test.
3. [ ] **Wallpaper + dark/pink defaults + boot animation** (patches #3–#5,
       #8): overlays and copy-files only. Boot-test; check dark mode and
       accent actually applied on first boot, not just after toggling.
4. [ ] **Sleek Launcher as default HOME** (patch #2 — medium risk): read
       `SLEEK_LAUNCHER_ROM_NOTES.md` first. Keep exactly one working HOME
       handler; decide the Trebuchet/QuickStep question explicitly (Sleek
       has no QuickStep/recents implementation today) before removing
       anything. Boot-test home, recents, gesture navigation specifically.
5. [ ] **Debloat** (patch #9) incrementally, a few packages at a time,
       boot-test each batch. Removing the wrong package breaks
       dependencies.
6. [ ] **Edge lighting / charge animations** stay launcher features first
       (patches #6–#7); system-level versions are later, high-effort work.
7. [ ] **OTA endpoint + signing** (patches #10–#11, BUILD.md §4) only when
       preparing a public release. Until then, updates are manual sideload
       (`adb -d reboot sideload`, then `adb -d sideload <zip>`); signature
       verification always applies — the zip must match the installed
       build's keys.
8. [ ] Daily-drive it; log bugs against build dates; monthly, sync
       LineageOS security updates, rebuild, boot-test before adding more
       (`patches/README.md` hygiene: one logical change per commit, note
       the upstream branch each patch was written against).

Explicitly out of scope for v1: AVB relock (patch #12, very high brick
risk), kernel source builds (tree uses the prebuilt
`android_device_google_raviole-kernels`), `android_device_google_gs-common`
(no `lineage-24.0` branch — do not add it).

## 9. Failure modes and fixes

### Crave / queue

| Symptom | Likely cause | Fix |
|---|---|---|
| No LineageOS 24 base in `crave clone list` | base project doesn't exist yet | Stop; wait or use cloud-VM fallback (BUILD.md §7). Don't sync/build in devspace to work around it. |
| Build rejected / account warning | rule violation: devspace build/sync, parallel builds, multiple devices, private repos, clean-build abuse | Re-read dashboard rules; one build, one device, public FOSS only, incremental builds. |
| Build queued forever | free-queue contention | Wait; check status rather than queueing duplicates. Paid `--platform aosp-silver` only if tokens were deliberately provisioned. |
| Clone/fetch fails inside `crave run` | DayDreamOS repo not public/pushed, or path drift | Push the repo public; verify `local_manifests/daydreamos.xml` path in the repo matches the `cp` in the command. |

### Sync / breakfast

| Symptom | Likely cause | Fix |
|---|---|---|
| `resync.sh` fails on a project | manifest error, branch missing (e.g. a project with no `lineage-24.0` branch), transient network | Read the named project in the error. Known trap: `android_device_google_gs-common` has no 24.0 branch — it must not be in the manifest. Re-run the same `crave run` for transient failures. |
| `breakfast oriole` fails | vendor blobs not present yet; device chain not fetched | Confirm TheMuppets project synced to `vendor/google/oriole`; re-run (roomservice writes `roomservice.xml` — never hand-edit it). Official alternative is `./extract-files.py` from a device on latest LineageOS 24.0 (BUILD.md §2) — pick one blob source, not both fighting over `vendor/google/oriole`. |
| Local manifest ignored | file not at `.repo/local_manifests/daydreamos.xml` inside the build run | Check the `cp` step and repo layout; the `rm -rf .repo/local_manifests` at the start means the manifest must be re-installed every run — that's intentional. |

### Build

| Symptom | Likely cause | Fix |
|---|---|---|
| OOM / killed compiler processes (`signal 9`, `Killed`) | RAM pressure (tree wants 64 GB; less = much slower/OOM, BUILD.md §1) | On Crave: re-run incrementally (ccache/state helps); don't add parallel builds. On a VM: bigger instance, ZRAM, lower parallelism. Don't reach for `--clean` — it makes the next build longer and heavier. |
| Missing module error (e.g. `SleekLauncher`) | `PRODUCT_PACKAGES` names a module not in the tree | Land the module or hold the `common.mk` line until it exists (§8 step 1). Verify module names against the synced tree, especially before removing/replacing Trebuchet. |
| Missing signing key errors | key list drifted for this Android version | Confirm key list against the synced tree (BUILD.md §4); only relevant once you generate release keys — test-key builds shouldn't hit this. |
| Build "succeeds" but no zip/images | wrong output path, or `brunch` didn't complete | Check `out/target/product/oriole/` contents in the log before pulling; pull both `*.zip` and `*.img`. |

### Flash / boot

| Symptom | Likely cause | Fix |
|---|---|---|
| `fastboot` doesn't see the phone | cable/driver/mode | Try another cable/port; confirm you're actually in bootloader mode; `fastboot devices` must list it before any flash command. |
| Sideload fails / signature verification error | zip signed with different keys than installed build, or corrupted download | Verify SHA256 against `SHA256SUMS.txt`; test-key vs release-key builds can't OTA over each other — format data or flash matching-key builds. |
| Stuck on logo > 15 min, or bootloop (logo → reboot → logo) | bad build, wrong firmware prerequisite, wrong-codename files, or a bad layer (§8) | See bootloop recovery below. First question: was the phone on Android 17 stock, latest security update, before flashing? Second: are these `oriole` files? |
| Boots but calls/camera/fingerprint broken | vendor blobs / firmware mismatch | Re-check stock-firmware prerequisite and blob source (TheMuppets `lineage-24.0` vs extracted). Compare against the stock build (§6) before blaming DayDreamOS layers. |

### Bootloop recovery

1. Don't panic-flash random files. Note exactly where it stops (Google
   logo, LineageOS boot animation, setup wizard crash-loop).
2. Force-restart if needed (power + volume-up held), then get back to
   bootloader/recovery with the hardware key combo from the wiki page.
3. In Lineage Recovery: try **Factory Reset → Format data** and reboot —
   this fixes data-incompatibility loops (e.g. dirty-flashing across
   signing keys or major changes).
4. Still looping: re-flash `boot.img`/`dtbo.img`/`vendor_boot.img` from the
   **last known-good build** (your dated artifact folders, §5) and
   sideload that known-good zip. This is why you keep every build's
   artifacts + checksums.
5. Last resort: return to stock Android 17 firmware using Google's
   official factory images / Android Flash Tool for `oriole`, boot stock
   once, verify calls/SMS, then restart from §6. (This is also the reset
   button if the firmware prerequisite was wrong.)
6. Whatever fixed it, write it in the build notes with the build date
   before building again. Change **one** thing before the next attempt.

### Secrets accidents

| Accident | Response |
|---|---|
| `crave.conf` committed/pasted/shared | Rotate the API key in the dashboard immediately; then remove from repo history. Assume the old token is compromised. |
| Signing keys lost | Existing installs can't OTA to new-key builds (BUILD.md §4). This is why keys are generated once and backed up encrypted + offline the same day. |
| Signing keys leaked | Anyone can sign as DayDreamOS. New keys + a clearly communicated clean-flash release; treat as a security incident, not a routine rebuild. |

---

## Day-one success criteria

- [ ] Crave account working, `crave.conf` stored as a secret, never printed
      or committed.
- [ ] LineageOS 24 base cloned; **stock** `brunch oriole` build completed
      in one `crave run`, no clean build, no devspace building.
- [ ] Zip + `boot`/`dtbo`/`vendor_boot` pulled, checksummed, archived with
      notes.
- [ ] Stock build flashed per wiki from Android 17 stock prerequisite;
      boots; calls/SMS/Wi-Fi/camera/fingerprint verified.
- [ ] Only then: §8 layering, one change per build.
