# Rename — SleekOS

Dec 26, 2026: Cali renamed the ROM **DayDreamOS → SleekOS** ("entire rename of it to sleekOS").

Done locally:
- All docs in this folder: README, DEVELOPER_BRIEF, ACCEPTANCE_CHECKLIST, UPWORK_MESSAGE (now the short version, paused/not sent), BUILD, CHECKLIST, FIRST_BUILD_PLAYBOOK, FLASH_SAFETY, WILD_FEATURES, CRAVE_APPLICATION, SLEEK_LAUNCHER_ROM_NOTES, WHILE_YOU_WERE_OUT, branding, patches.
- Internal paths: `vendor/daydreamos/` → `vendor/sleekos/`, overlays `DayDream*Overlay` → `Sleek*Overlay`, `local_manifests/daydreamos.xml` → `local_manifests/sleekos.xml`, wallpapers `daydream-*` → `sleek-*`, `daydream_chime` → `sleek_chime`. References updated to match.
- Tagline: "Your phone, sleek in Phantom Violet."
- SleekLauncher ROM references: README, UI_RESEARCH, DEBUG_RESEARCH, LAUNCHER_DEEP_RESEARCH, Settings night-banner strings in source, arcade ROM links/labels. Launcher APK not rebuilt for this rename; strings land in the next build.

Kept on purpose:
- This folder stays `~/daydreamos/` for now so existing paths/links don't break. Rename to `~/sleekos/` later if Cali wants, with a symlink left behind.
- GitHub repo is still https://github.com/YOUR_GITHUB_USERNAME/DayDreamOS — NOT renamed yet (login issue). Clone/link URLs in docs still point there until the repo rename happens; GitHub redirects old repo URLs after a rename, so links will keep working.
- Crave.io application was submitted under the old name; if they reply, tell them it's now SleekOS.

Pending:
- [ ] Rename GitHub repo DayDreamOS → sleekos (or SleekOS) once logins are fixed, then push renamed docs/vendor tree.
- [ ] Optional: rename this workspace folder to `sleekos/` + symlink.
- [ ] Next SleekLauncher build picks up the renamed night-banner strings.

QA pass (same day): README/BRANDING/WILD_FEATURES §29/overlay stubs
aligned to Phantom Violet AMOLED (true black #000000, violet glass
#171221/#2A1B45, accent #A78BFA, pink micro #FF5CA8 only); old
Midnight Pink/Dream Pink identity and Dream hub retired (now Sleek
hub); Pink Lock opt-in/off by default everywhere; badges violet;
markdown links verified; brief/checklist/Joel short message coherent.
Historical snapshots outside this folder (feed research, browser
snapshots, archived cron/proactivity notes) left untouched.
