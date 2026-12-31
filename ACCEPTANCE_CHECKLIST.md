# SleekOS Acceptance Checklist — Verify Before Paying

Cali: do not release escrow until every box for that milestone is checked or honestly marked untested with a price/plan adjustment.

## Every milestone
- [ ] Filenames contain `oriole`, never `raven`/`bluejay`.
- [ ] Zip + `boot.img` + `dtbo.img` + `vendor_boot.img` are from the same build/date.
- [ ] `SHA256SUMS.txt` matches downloaded files.
- [ ] Build log shows success and exact commands.
- [ ] Repo manifest + local manifests delivered; branch is `lineage-24.0`.
- [ ] Device tree, vendor blobs source, kernel prebuilt/source declared.
- [ ] SleekOS changes delivered as commits/patches, not binary-only.
- [ ] Changelog + known bugs + untested areas written plainly.
- [ ] SELinux enforcing, `userdebug`, no permissive, no AVB relock step.
- [ ] No Play Integrity/root/GApps promises baked in.
- [ ] Cali-only credit; no full name anywhere.
- [ ] Rescue/rollback instructions included.

## Milestone 1 — stock base
- [ ] Stock LineageOS 24.0, no SleekOS patches/branding/launcher.
- [ ] Boots to setup on real `oriole`, or builder honestly states no-device limit.
- [ ] Calls/SMS/data, Wi-Fi, Bluetooth, camera, fingerprint, audio, GPS, NFC, charging checked or marked untested.
- [ ] Logcat/SELinux denials reviewed; no repeating SystemUI/Settings crash.

## Milestone 2 — theming / Settings / Monet
- [ ] Phantom Violet default: true black, violet glass, pink micro only.
- [ ] Monet applies in Settings, SystemUI, QS, lockscreen, volume, power menu, launcher.
- [ ] Settings banner/hub present, search finds Sleek settings, no dead toggles.
- [ ] Default wallpapers, boot animation, charging assets original and validated.
- [ ] SleekLauncher default HOME; recents/gesture navigation works; stock launcher fallback present.
- [ ] SleekBoard optional, not forced default IME.
- [ ] Wallpaper picker, icon shapes/themed icons, font/icon packs work or are cut.
- [ ] Magisk/KernelSU/APatch module Web UI host present at Concept 3 placement: SleekLauncher Settings Root tab + long-press blank home → Module Web UIs; ROM Settings/Sleek hub links to same surface where feasible.
- [ ] Module with `webroot/index.html` is discovered, listed/searchable, opens in SleekLauncher WebView, and local CSS/JS/image assets load; back/refresh/close work.
- [ ] Module without `webroot/index.html` is labeled “No Web UI” plainly, not hidden silently or shown as a crash/broken page.
- [ ] Root is requested only on explicit scan/open/action tap; no background `su`, no prompt on boot/launcher start/home long-press/Settings or Root tab open.
- [ ] Denied root / no root installed shows a plain error or honest empty state and returns safely; ROM boots, setup completes, and SleekLauncher HOME/recents work unrooted.
- [ ] Path traversal, symlink escape, and files outside the selected module webroot are blocked; remote content is blocked or explicitly confirmed per module.
- [ ] Common WebUI JS bridge actions are whitelisted; dangerous exec/spawn-style actions show confirmation naming module/action, and cancel does nothing.
- [ ] SELinux remains enforcing with no permissive/broad allow rules added for the Web UI host; no baked-in Magisk/root and no Play Integrity promises.
- [ ] Integrity diagnostics present in same Root family: SleekLauncher Settings Root tab → Integrity, reachable from home-menu family; idle/off until user taps Test integrity, no background checks or root prompt on open.
- [ ] Test integrity shows clean pass/fail/unknown output plus a plain failure list from legitimate local signals only; unknown is never shown as pass; copyable report contains no credentials/tokens/keybox material/module secrets.
- [ ] Attempt-to-fix button opens only legitimate actions: Play Protect/Play Store certification help, Android security settings, reboot prompt, retest, or installed Module Web UIs list chosen by user; no “fix integrity” guarantee wording.
- [ ] Keybox/attestation failure button opens Module Web UIs list filtered to installed `webroot/index.html` modules; ROM does not fetch/install/configure/update keyboxes or spoofing modules automatically.
- [ ] No Play Integrity verdict spoofing, fingerprint/prop spoofing, root hiding, integrity-standing data clearing, or banking/payment pass promises in code, settings copy, or release notes.
- [ ] Animated Phantom Violet banners present in Settings/Sleek hub with subtle default motion; heavy/looping banner effects off by default, static fallback works, banner animation pauses off-screen.
- [ ] Settings menu/category transitions are smooth and interruptible (open category, back, search, rotate, rapid taps) with no jank, stuck half-open pages, or lost scroll/search state.
- [ ] Reduced-motion / animator-duration-scale-off is respected across banners and settings transitions; animation intensity/speed controls visibly work and reset cleanly.
- [ ] Animation performance/battery caps verified: frame-rate caps, pause when surface hidden/shade closed/screen off, no heavy video decode in Settings/SystemUI, no measurable boot-time regression vs Phase 1 baseline.

## Milestone 3 — SystemUI / QS / lockscreen
- [ ] QS static/time-of-day/custom/animated banners work; animated pauses when shade closes; static fallback works.
- [ ] QS tiles/columns/rows/shape/brightness/footer/media/haptics work.
- [ ] Status bar, lock clocks, AOD, power menu, edge lighting, navigation gestures work.
- [ ] Edge lighting auto-fit + sliders; strobe cap and warning present.
- [ ] No SystemUI crash loop after reboot, theme change, wallpaper change, dirty flash.
- [ ] Animated QS/lock/boot banners respect reduced-motion and heavy-effects-off defaults, pause when shade closed/screen off, fall back to static art on error, and add no boot delay or shade/lock jank.

## Final handover
- [ ] Full source + patches + manifests + rebuild instructions delivered.
- [ ] Signing keys handed over with encrypted/offline backup plan; builder does not keep sole copy.
- [ ] OTA path stated honestly: test-keys vs release keys, dirty-flash rules, GApps rules.
- [ ] Another builder could rebuild from delivered source without asking for missing files.
