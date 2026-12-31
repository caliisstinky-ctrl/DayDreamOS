#!/bin/sh
# DayDreamOS / SleekOS — setup checklist
set -eu
cd "$(dirname "$0")"
# Android ROM (LineageOS-based) — docs, vendor config and overlays.
# This script only checks prerequisites and prints next steps; it does not
# download source, build, or flash anything.
echo "1. Read README.md, BUILD.md and FLASH_SAFETY.md first."
echo "2. Replace placeholders: YOUR_GITHUB_USERNAME, you@example.com"
echo "3. You need: Linux build host, ~300GB free disk, repo tool, JDK per BUILD.md"
echo "4. Sync LineageOS per BUILD.md, copy local_manifests/sleekos.xml into"
echo "   .repo/local_manifests/, then run scripts/build.sh"
echo "5. Generate your own signing keys locally; never commit them (.gitignore covers this)."
command -v repo >/dev/null || echo "NOTE: 'repo' tool not found in PATH"
command -v java >/dev/null || echo "NOTE: java not found in PATH"
