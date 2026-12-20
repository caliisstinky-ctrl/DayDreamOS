# DayDreamOS checklist — today to first bootable build

## Phase 0: prep (done / in progress)

- [x] Research LineageOS 24.0 oriole trees, Crave, signing/OTA
- [x] Source skeleton in `~/workspace/daydreamos/` (this repo)
- [x] Crave application drafted (`CRAVE_APPLICATION.md`)
- [ ] Push this prep work to https://github.com/caliisstinky-ctrl/DayDreamOS
      (public — reviewers and Crave both want to see a real FOSS project)
- [ ] Publish Sleek Launcher source to a public GitHub repo
- [ ] Create `android_vendor_daydreamos` repo from `vendor/daydreamos/`
      and uncomment it + the launcher in `local_manifests/daydreamos.xml`

## Phase 1: get a build machine

- [ ] **Approve the exact Crave application text** — Muse has permission
      to submit it in the browser *after* showing the user the exact text
      for approval. Do not submit before that approval.
- [ ] Submit Crave invite form (https://forms.gle/Jhvy9osvdmcS9B7fA),
      contact caliisstinky@gmail.com; watch inbox for invite
- [ ] In parallel, price the fallback: cloud VM trial credits
      (Oracle/AWS/GCP) or hourly spot instance, 64 GB RAM / 400 GB SSD
- [ ] If Crave approved: download `crave.conf` from dashboard API Keys,
      store it as a secret (never commit), run `crave clone list` and
      confirm a LineageOS 24 / Android 17 base project exists

## Phase 2: first build (stock Lineage first!)

- [ ] Sync lineage-24.0 + `daydreamos.xml` local manifest (BUILD.md §2)
- [ ] Vendor blobs: TheMuppets manifest (already included) **or**
      `./extract-files.py` from device — pick one
- [ ] `breakfast oriole` succeeds (roomservice fetched raviole/gs101/kernel)
- [ ] First `brunch oriole` with **no DayDreamOS patches yet** — prove the
      base builds before changing anything
- [ ] Collect zip + boot/dtbo/vendor_boot images + checksums

## Phase 3: first flash

- [ ] Phone on **Android 17 stock, latest security update**, booted once,
      calls/SMS verified; full backup taken
- [ ] Bootloader unlocked (wipes data), charge > 50%
- [ ] Flash per BUILD.md §5 / official wiki; confirm it boots to LineageOS
- [ ] Verify basics: calls, SMS, VoLTE, Wi-Fi, camera, fingerprint, NFC

## Phase 4: make it DayDreamOS

- [ ] Add vendor/daydreamos to tree, inherit `config/common.mk`
- [ ] Sleek Launcher module builds as system app; set as default HOME;
      verify recents/QuickStep behavior
- [ ] Branding, boot animation, default wallpaper, dark+pink defaults
      (patches/README.md order: easy/low-risk first)
- [ ] Rebuild, dirty-flash over Phase 3 build, boot test
- [ ] Daily-drive it; log bugs; iterate

## Phase 5: release properly

- [ ] Generate signing keys **once**, back up encrypted + offline
      (BUILD.md §4); decide post-build vs in-tree signing
- [ ] Signed build; verify OTA sideload from previous build works
- [ ] GitHub Release with zip, images, SHA256SUMS, changelog, flashing
      instructions, known issues
- [ ] Optional: OTA server JSON + `lineage.updater.uri` for in-app updates
- [ ] Monthly: sync LineageOS security updates, rebuild, release
