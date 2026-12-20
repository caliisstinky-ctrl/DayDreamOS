# Sleek Launcher — ROM-readiness audit for DayDreamOS

Audit of `~/workspace/sleek-launcher/` as the future default HOME app in
DayDreamOS (LineageOS 24.0 / Android 17, Pixel 6 `oriole`). Read-only audit;
no launcher code was modified. Companion docs: `BUILD.md`,
`vendor/daydreamos/config/common.mk` (expects module `SleekLauncher`,
package `com.sleeklauncher.app`), `local_manifests/daydreamos.xml`
(launcher project currently commented out), `patches/README.md` patch #2,
`FIRST_BUILD_PLAYBOOK.md` §8.

**Verify-in-tree caveat:** several mechanisms below (exact overlay resource
names, Trebuchet module names, permission protection levels) must be
confirmed against the synced LineageOS 24.0 tree before use — names drift
between Android versions. Items marked *(verify in tree)* are candidates,
not confirmed 24.0 facts.

## What Sleek Launcher is today (audit snapshot)

- Package `com.sleeklauncher.app`, versionName `0.3.0`, versionCode `3`
  (`app/build.gradle`).
- **Plain Java, zero dependencies** — framework APIs only, no AndroidX, no
  Kotlin, no Gradle plugins beyond `com.android.application` 8.5.2.
  28 Java files, ~11,700 lines, single `:app` module. This is excellent
  news for in-tree building: nothing to vendor, no annotation processing,
  no resource-library merging surprises.
- `compileSdk 34`, `targetSdk 34`, `minSdk 26`, Java 17 source level.
  Debug APKs are currently built manually (`scripts/build-manual.sh`,
  aapt2+javac+d8 against android-34) because Gradle can't download plugins
  on the dev VM; the APK is debug-signed.
- HOME handling: `MainActivity` declares `MAIN` + `HOME` + `DEFAULT` +
  `LAUNCHER` + `MONKEY`, `singleTask`, `clearTaskOnLaunch`,
  `excludeFromRecents`. Settings deep-links to
  `Settings.ACTION_HOME_SETTINGS` for choosing the default home app. No
  `RoleManager` usage.
- Components: 8 activities (Main, Settings, WidgetSettings, Charge,
  SystemTools, Aod, WallpaperGallery, NotifHistory), 4 QS tile services
  (Edge/Torch/Aod/Charge, `BIND_QUICK_SETTINGS_TILE`), 1 notification
  listener (`EdgeLightService`, `BIND_NOTIFICATION_LISTENER_SERVICE`),
  1 receiver (`ChargeReceiver`: `ACTION_POWER_CONNECTED` +
  `BOOT_COMPLETED`). No accessibility service. No wallpaper service.
  No QuickStep/recents implementation (grep: no QuickStep code at all).
- Features touching privileged surfaces: edge lighting (notification
  listener + `TYPE_APPLICATION_OVERLAY` windows), charge animation/AOD
  overlay activities, app widgets via `AppWidgetHost` (bind flow with
  `bindAppWidgetIdIfAllowed` fallback to `ACTION_APPWIDGET_BIND`), icon
  packs (`<queries>` for ADW/GO theme intents), per-app lock (framework
  `BiometricPrompt` + PIN; explicitly launcher-level only — recents/other
  launchers bypass it), usage-stats suggestions, calendar/steps/weather
  built-in widgets (Open-Meteo over HTTPS), wallpaper gallery
  (`WallpaperManager.setBitmap`), backup/restore of SharedPreferences
  (`BackupManager`), crash capture to internal storage (`CrashCapture` →
  `getFilesDir()/crash_last.txt`), and a large root toolbox
  (`RootUtils` + callers in `MainActivity`, `SettingsActivity`,
  `SystemToolsActivity`).

## 1. priv-app vs system app vs regular app

| Placement | Path | Gets | Costs/risks |
|---|---|---|---|
| Regular preinstalled app | `/product/app/SleekLauncher/` | Nothing special; same as a sideloaded APK, but present out of the box and survives factory reset | Every special access (overlay, listener, usage stats) still needs manual user grants; can't hold signature/privileged permissions |
| **Priv-app (recommended)** | `/product/priv-app/SleekLauncher/` | Eligible for `signature\|privileged` permissions **if** each is allowlisted in a privapp-permissions XML (§3); can be granted appops/defaults by the ROM | Must maintain the allowlist (missing entry = permission silently not granted, and on some builds a boot-time privapp-permissions violation); higher blast radius if compromised — it is the HOME app, always running |
| Platform-signed | priv-app + `certificate: "platform"` | Additionally holds pure `signature` permissions; same signer as framework | Couples launcher updates to the ROM signing keys forever (§8); a platform-signed HOME app is a big trust commitment; only do it if a needed permission is signature-only |

Recommendation: **`/product/priv-app`, signed with the ROM's default dev
certificate initially** (test-keys for test builds; the DayDreamOS release
key flow from BUILD.md §4 for releases). Sleek's current permission set
doesn't obviously require platform signature — see §2. Revisit
platform-signing only if a concrete feature needs a signature-only
permission (e.g. some recents/QuickStep integration paths do).

Note the update consequence either way: once Sleek ships in the ROM with
ROM signing, the standalone debug-signed APK can no longer update it
(signature mismatch) — §8.

## 2. Permissions audit

Declared in `app/src/main/AndroidManifest.xml` today:

| Permission | Type | ROM notes |
|---|---|---|
| `QUERY_ALL_PACKAGES` | normal (restricted on Play; fine in ROM) | Needed for drawer. As default launcher it would largely get package visibility anyway; keep declared. |
| `SYSTEM_ALERT_WINDOW` | appop / special access | Edge lighting + charge/AOD overlays gate on `Settings.canDrawOverlays()` in `EdgeLightService`/`SettingsActivity`. Pre-grant via appop default (§5), or the feature silently no-ops on first boot. |
| `VIBRATE`, `FLASHLIGHT`, `RECEIVE_BOOT_COMPLETED`, `WAKE_LOCK`, `SET_WALLPAPER`, `INTERNET`, `ACCESS_NETWORK_STATE` | normal | Granted automatically. No action. |
| `BATTERY_STATS` | `signature\|privileged\|development` *(verify in tree)* | Only actually grantable as priv-app + allowlist (or platform-signed). Currently declared but effectively unheld in the standalone APK. Decide: allowlist it if charge features use it, else drop the declaration for the ROM build. |
| `PACKAGE_USAGE_STATS` | `signature\|privileged\|appop` *(verify in tree)* | Usage-stats suggestions + SystemTools. Holding the permission is not the same as the appop being allowed — §5. |
| `READ_CALENDAR` | dangerous (runtime) | Built-in calendar widget; requested at runtime today. Pre-grant decision in §4 — recommend **not** pre-granting. |
| `ACCESS_COARSE_LOCATION` | dangerous (runtime) | Optional weather-by-location. Recommend **not** pre-granting. |
| `ACTIVITY_RECOGNITION` | dangerous (runtime) | Steps widget. Recommend **not** pre-granting. |
| `USE_BIOMETRIC` / `USE_FINGERPRINT` | normal | `USE_FINGERPRINT` is deprecated; harmless, but clean up when targetSdk is bumped (§7). |
| `FOREGROUND_SERVICE` | normal | Declared, but audit found **no `startForeground` call** and no `foregroundServiceType` in the manifest. Either remove the declaration or, if a service starts using it, add the typed-FGS declarations modern targetSdk requires. Dead declarations invite Play/policy-style scrutiny even in a ROM. |

Not declared, worth deciding explicitly:

- `POST_NOTIFICATIONS` — not needed unless Sleek posts its own
  notifications (it currently doesn't appear to; the listener reads others').
- Privileged candidates **only if** root features are re-implemented
  natively (§6): e.g. `CHANGE_COMPONENT_ENABLED_STATE` (freeze/unfreeze
  without `pm disable` via su), `REBOOT`, `EXPAND_STATUS_BAR`,
  `DELETE_PACKAGES`/`CLEAR_APP_CACHE` equivalents — all
  `signature|privileged` class *(verify each in tree)*. Don't allowlist
  speculatively; add per-feature with the feature.

## 3. privapp-permissions allowlist

Privileged permissions are only granted to priv-apps that are explicitly
allowlisted. Ship an XML in the product partition, e.g.
`vendor/daydreamos/config/privapp-permissions-com.sleeklauncher.app.xml`
installed to `$(TARGET_COPY_OUT_PRODUCT)/etc/permissions/`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<permissions>
    <privapp-permissions package="com.sleeklauncher.app">
        <!-- Only what Sleek actually uses; verify protection levels in tree -->
        <permission name="android.permission.BATTERY_STATS"/>
        <permission name="android.permission.PACKAGE_USAGE_STATS"/>
    </privapp-permissions>
</permissions>
```

Rules of thumb: allowlist exactly what the manifest declares and the code
uses — no more. Keep the XML next to `common.mk` so the pairing is obvious
in review. After first boot, verify with
`adb shell dumpsys package com.sleeklauncher.app` (granted permissions
section) rather than assuming.

## 4. Runtime (dangerous) permissions: default-grant policy

The ROM *can* pre-grant runtime permissions via a default-permissions XML
(`$(TARGET_COPY_OUT_PRODUCT)/etc/default-permissions/`, with
`fixed="false"` so the user can still revoke). For Sleek, the honest
default is to pre-grant **none** of `READ_CALENDAR`,
`ACCESS_COARSE_LOCATION`, `ACTIVITY_RECOGNITION`: all three back optional
widgets, the code already requests them at runtime in context, and
silently pre-granting location/calendar to the launcher is a bad look for
a FOSS ROM. If first-boot UX testing shows the prompts are annoying, add
them with `fixed="false"` and document why in the XML.

## 5. Special access that is NOT a normal permission grant

Three Sleek features depend on appop/secure-settings state that neither
privapp-permissions nor default-permissions XML covers. Each needs an
explicit ROM mechanism, or the feature is off until the user digs through
Settings — acceptable for v1 if it's a conscious choice, surprising if not:

1. **Notification listener** (`EdgeLightService`, edge lighting +
   notification history). User grant today: Settings →
   Notification access (`ACTION_NOTIFICATION_LISTENER_SETTINGS` deep links
   exist in `MainActivity`/`SettingsActivity`/`NotifHistoryActivity`).
   ROM options *(verify in tree)*: framework overlay arrays for default
   notification-listener access, or a SettingsProvider defaults overlay
   seeding `enabled_notification_listeners`. Check how LineageOS itself
   pre-grants listeners for its own components in the 24.0 tree and copy
   that mechanism. Also consider: pre-granting notification access to the
   launcher by default is a privacy decision — edge lighting is a headline
   DayDreamOS feature, so pre-granting with a clear first-run explanation
   and easy revocation is defensible; silently doing it is not.
2. **Draw over other apps** (`SYSTEM_ALERT_WINDOW` appop). Same shape:
   overlay/appop-default mechanism *(verify in tree)* or first-run prompt
   via the existing `ACTION_MANAGE_OVERLAY_PERMISSION` deep link.
3. **Usage access** (`PACKAGE_USAGE_STATS` appop,
   `OPSTR_GET_USAGE_STATS` checked in `SystemToolsActivity`). Same shape:
   appop default or `ACTION_USAGE_ACCESS_SETTINGS` deep link (exists).

Whichever route: test on a **fresh flash + factory reset**, not a dirty
flash — defaults only apply cleanly on first boot, and dirty-flash testing
will hide missing pre-grants because your manual grants persist.

## 6. Root-dependent features: gate or remove in the ROM build

`RootUtils` runs everything through `su -c` and probes
`/system/bin/su`, `/system/xbin/su`, `/sbin/su`, `/data/adb/magisk`,
`/data/adb/ksu`, `/data/adb/ap`. In a stock DayDreamOS build there is **no
`su` for apps** (`userdebug` gives rooted *adb*, not app root; Magisk is
not shipped). Worse, a priv-app runs in a SELinux domain that should not be
executing `su` or poking `/data/adb` even if the user later installs
Magisk — expect denials, and do not add sepolicy to permit them.

Root call sites found (grouped):

- **MainActivity:** long-press app actions `pm disable/enable`,
  `pm clear [--cache-only]`; gesture actions `cmd statusbar
  expand-notifications/expand-settings`, `input keyevent 26` (screen off).
- **SettingsActivity:** reboot / reboot recovery / reboot bootloader /
  soft reboot; airplane-mode, Wi-Fi, mobile-data, Bluetooth toggles via
  `settings put` + `svc`; freeze/unfreeze (`pm disable/enable`); CPU
  governor read/write (`/sys/devices/system/cpu/cpu*/cpufreq/...`);
  ad-block hosts editing (`/system/etc/hosts`, `mount -o rw,remount /`);
  Private DNS via `settings put global`; refresh-rate caps
  (`peak_refresh_rate`, hardcoded "Pixel 6 max 90" messaging); animation
  scales; `screencap` to `/sdcard/Pictures/sleek-shot.png`;
  `dumpsys display`.
- **SystemToolsActivity:** Magisk/KernelSU/APatch module list/enable/
  disable under `/data/adb/modules`; freeze/unfreeze
  (`pm disable-user --user 0`); `logcat -d`; `getprop`; various
  `RootUtils.run(...)` diagnostics.

ROM-build policy (prioritized):

1. **Gate the whole root UI** behind a runtime check
   (`RootUtils.suBinaryExists()`/`hasRoot()`) so a non-rooted DayDreamOS
   install doesn't show a toolbox full of actions that all fail. Today the
   UI largely assumes the rooted-Pixel-6 prototype context ("Prototype for
   rooted Pixel 6" strings in `SettingsActivity`/`MainActivity`).
2. **Remove or hard-disable in the ROM flavor:** hosts-file editing +
   remount-rw (fights verified boot / read-only system; a ROM should ship
   ad-blocking properly or not at all), CPU governor writes, root-module
   management (meaningless without a root manager; also `/data/adb` access
   from priv-app is an SELinux non-starter).
3. **Re-implement natively where a privileged permission exists** (§2
   candidates): freeze/unfreeze, clear cache, reboot, expand
   notifications/QS, screen-off (or drop screen-off; double-tap-to-sleep
   properly belongs in SystemUI/framework, patches/README #6–#7 territory).
   Each conversion = manifest permission + allowlist entry + code path,
   landed and boot-tested individually.
4. Keep the root toolbox available in the **standalone APK** for rooted
   users on other ROMs — i.e. a build flavor / feature flag, not deletion.
   The standalone and ROM builds will diverge; plan for that (§8).

## 7. Default HOME in a ROM: RoleManager, Trebuchet, QuickStep

- Sleek's HOME intent-filter is correct and sufficient to be *a* launcher.
  Being the **default** HOME on first boot is a ROM decision: Android's
  role system (`ROLE_HOME`) picks the default; a ROM sets it via framework
  overlay defaults *(verify in tree: look for the default-home/recents
  component config resources and how LineageOS points them at Trebuchet)*
  and/or by shipping exactly one HOME handler.
- **The Trebuchet/QuickStep problem is the biggest ROM-readiness gap.**
  In LineageOS, Trebuchet (Launcher3-based, `TrebuchetQuickStep` module
  name per `common.mk`'s commented note — *verify in tree*) provides not
  just HOME but **QuickStep: recents UI and gesture-navigation
  integration**. Sleek has no QuickStep implementation. Options:
  1. **Keep TrebuchetQuickStep for recents, Sleek as default HOME**
     (recommended v1). Recents/gesture nav keep working; Sleek is home.
     Verify the recents component overlay still points at Trebuchet and
     that gesture nav behaves with a non-QuickStep HOME app — test
     swipe-up-to-recents and swipe-up-and-hold specifically.
  2. Remove Trebuchet entirely and accept degraded/broken recents +
     gesture nav. **Not recommended** — users will read it as "the ROM is
     broken", and `common.mk` already warns removing the wrong package
     can break the build or leave no launcher.
  3. Implement QuickStep in Sleek (huge: `IOverviewProxy`, recents
     activity, gesture plumbing, likely platform-signature requirements).
     Out of scope for v1; revisit only if DayDreamOS goes all-in.
- Whatever is chosen: **exactly one default HOME, at least one working
  HOME handler at all times**, including after an OTA and after a user
  disables Sleek. Test: fresh flash → setup wizard → home; change default
  launcher in Settings → back; disable Sleek (if the ROM allows it) →
  phone still has a home screen.
- Add `RoleManager` awareness in Sleek eventually (request `ROLE_HOME`
  from first-run instead of only deep-linking `ACTION_HOME_SETTINGS`) —
  nice-to-have, not a ROM blocker, since the ROM pre-selects it.

## 8. Building inside the AOSP tree vs prebuilt APK

**Option A — build from source in-tree (recommended long-term).**
Sleek is ideal for this: dependency-free plain Java, tiny resource set
(5 drawables, 3 values files, adaptive-icon mipmaps, empty `res/xml/`).

- Uncomment/fill the launcher project in `local_manifests/daydreamos.xml`
  (currently a commented `caliisstinky-ctrl/SleekLauncher` →
  `packages/apps/SleekLauncher` placeholder; publish the source publicly
  first — Crave builds fetch public FOSS only).
- Add an `Android.bp` in the launcher repo root, roughly:

  ```
  android_app {
      name: "SleekLauncher",          // must match PRODUCT_PACKAGES in common.mk
      srcs: ["app/src/main/java/**/*.java"],
      resource_dirs: ["app/src/main/res"],
      manifest: "app/src/main/AndroidManifest.xml",
      privileged: true,
      product_specific: true,          // /product/priv-app
      // certificate: "platform",      // only if §1 decision changes
      sdk_version: "current",          // public APIs only today; "system" if needed later
      min_sdk_version: "26",
      target_sdk_version: "34",        // bump deliberately, see below
  }
  ```

  *(Sketch only — adapt to the 24.0 tree's conventions; verify attribute
  names/defaults against another priv-app in the tree.)*
- `targetSdk 34` on Android 17: the app will run, but targetSdk gates
  behavior changes (typed foreground services, exact-alarm, photo picker,
  etc.). Bump `compileSdk`/`targetSdk` in the Gradle build and the
  `Android.bp` together, in a dedicated change with on-device testing —
  not as a drive-by during ROM bring-up. Note the Gradle build
  (`app/build.gradle`) and `Android.bp` must be kept in sync manually
  (versionCode/versionName, SDK levels) or one will lie.
- Manifest uses `tools:ignore` attributes (`QUERY_ALL_PACKAGES`,
  `PACKAGE_USAGE_STATS`) — harmless in-tree, but confirm aapt2 in the
  tree accepts the `tools` namespace declarations as-is.

**Option B — prebuilt APK import (fastest first boot).**

```
android_app_import {
    name: "SleekLauncher",
    apk: "SleekLauncher.apk",
    privileged: true,
    product_specific: true,
    presigned: true,   // or certificate: ... to re-sign with ROM keys
}
```

- Gets Sleek into the ROM *today* with zero source-tree surgery; good for
  the first "is it DayDreamOS yet?" build.
- Costs: the APK binary lives in a repo (review-hostile, bloats history),
  version bumps are manual binary swaps, and `presigned: true` with a
  debug/release key outside the ROM key flow complicates §9. If used,
  treat it as a bridge to Option A, with the APK built from a tagged
  public source release.
- Either way, the module name must be `SleekLauncher` to match
  `PRODUCT_PACKAGES` in `vendor/daydreamos/config/common.mk`, and the
  privapp-permissions XML (§3) ships alongside.

## 9. Update path and signing identity

- **In-ROM updates:** Sleek updates with the ROM OTA (manual sideload
  until an OTA server exists, BUILD.md §4). Its data
  (SharedPreferences `sleek`, widget host IDs, notification history,
  crash log) survives OTAs as long as package name + signing identity
  stay constant. Bump `versionCode` monotonically; the OTA replaces the
  priv-app in place.
- **Standalone APK vs ROM build:** the standalone debug-signed APK
  (versionCode 3) and a ROM-signed priv-app are different signing
  identities — neither can update the other; switching requires uninstall
  (data loss) or a factory reset. Decide early and tell users plainly.
  `BackupManager` export/import exists — point switchers at it, and test
  that a backup from the standalone build imports cleanly into the ROM
  build.
- **Signing decision timing:** pick the identity before the first public
  DayDreamOS build (BUILD.md §4: test-keys for personal testing only;
  release keys generated once, backed up encrypted/offline). Changing
  Sleek's signer later = every user wipes or loses launcher data.
- If Sleek is ever also distributed standalone (GitHub releases), keep its
  release key **separate** from ROM keys unless you deliberately want the
  standalone APK to be able to update the ROM priv-app (it generally
  shouldn't: a user-installed update to a priv-app keeps privileged
  permissions, which is a security-sensitive capability to hand to a
  sideloaded APK).

## 10. Hardcoded assumptions found

- Pixel 6 / rooted-prototype copy and values: "built for your rooted
  Pixel 6" (`MainActivity`), "Prototype for rooted Pixel 6"
  (`SettingsActivity`), refresh-rate cap messaging "Pixel 6 max 90",
  density hint "Pixel 6 default ~411". Fine for `oriole`-only v1; scrub
  before any second device.
- Root-manager paths (`/data/adb/magisk|ksu|ap`, module dirs) — §6.
- `/sdcard/...` paths for screenshot/hosts backup (root features, §6);
  `BackupManager` also has a legacy
  `Environment.getExternalStoragePublicDirectory` fallback alongside the
  MediaStore path — verify the MediaStore path is the one that runs on
  Android 17.
- External services: Open-Meteo geocoding/forecast APIs (no key; fine for
  FOSS, but note the network dependency + `INTERNET` permission in the
  ROM privacy story), Google search URL for the search widget.
- App-widget host ID `1024` hardcoded in `MainActivity` — fine, but widget
  bindings are per-install state; expect users to re-add widgets after a
  signer change/reset.
- `allowBackup="true"` with no backup rules XML (`res/xml/` is empty):
  decide what Android Auto Backup / `adb backup` should include for a
  priv-app HOME app, and add `dataExtractionRules`/`fullBackupContent`
  when targetSdk is bumped.
- No `android:directBootAware` anywhere and `ChargeReceiver` handles
  `BOOT_COMPLETED` (not `LOCKED_BOOT_COMPLETED`): charge animation/AOD
  won't run before first unlock after reboot. Probably fine; conscious
  choice.
- Crash capture writes only to internal storage — in the ROM, consider
  whether crash logs should be user-shareable from Settings (they're
  currently only reachable via the app's own UI/adb).

## Prioritized checklist

### P0 — before Sleek ships in any DayDreamOS build

- [ ] Publish Sleek Launcher source to a public repo; fill in the launcher
      project in `local_manifests/daydreamos.xml` (Crave = public FOSS
      only).
- [ ] Decide build route: prebuilt `android_app_import` bridge vs in-tree
      `Android.bp` source build (§8). Module name `SleekLauncher`.
- [ ] Ship as `/product/priv-app` + privapp-permissions XML (§1, §3);
      verify grants via `dumpsys package` after first boot.
- [ ] Decide Trebuchet/QuickStep: keep `TrebuchetQuickStep` for recents,
      Sleek as default HOME (§7). Do not remove Trebuchet in v1.
- [ ] Set default HOME via ROM overlay/mechanism *(verify in tree)*;
      test fresh-flash → setup → Sleek home; test changing default and
      disabling Sleek.
- [ ] Gate root UI behind root detection; disable hosts-editing, governor
      writes, and module management in the ROM build (§6).
- [ ] Decide pre-grants for notification listener / overlay / usage
      access (§5) — mechanism or conscious first-run prompts; test on
      factory-reset first boot.
- [ ] Pick signing identity before first public build (§9, BUILD.md §4).

### P1 — before first public release

- [ ] Convert high-value root actions to privileged-permission
      implementations (freeze/unfreeze, clear cache, reboot, expand
      QS/notifications), each with allowlist entry + boot test (§6).
- [ ] Bump `compileSdk`/`targetSdk` from 34 toward the Android 17 level
      in both Gradle and `Android.bp`; fix fallout (typed FGS or drop
      `FOREGROUND_SERVICE`, drop `USE_FINGERPRINT`, backup rules).
- [ ] Runtime-permission policy finalized (§4): no silent pre-grants, or
      documented `fixed="false"` defaults.
- [ ] Scrub rooted-Pixel-6-prototype copy; keep Pixel 6 values only where
      `oriole`-correct (§10).
- [ ] Test standalone→ROM migration: `BackupManager` export from debug
      APK imports into ROM priv-app build.
- [ ] First-run UX: explain edge-lighting/listener/overlay grants in-app
      if pre-granted; deep links already exist for manual granting.

### P2 — later / nice-to-have

- [ ] `RoleManager` `ROLE_HOME` request flow in first-run (§7).
- [ ] Evaluate QuickStep implementation or SystemUI-level edge
      lighting/charge animation (patches/README #6–#7) — only with eyes
      open about scope and platform-signing implications.
- [ ] Platform-signing decision revisited only if a concrete feature
      requires a signature-only permission (§1).
- [ ] Shareable crash-log export; direct-boot awareness for charge/AOD if
      pre-unlock behavior is wanted (§10).
