#!/usr/bin/env bash
# DayDreamOS build script — LineageOS 24.0 base, Pixel 6 (oriole).
#
# Run on a real build machine (64 GB RAM / 400 GB disk) or a Crave build
# node. NOT for small VMs. See ../BUILD.md for the full runbook.
#
# Usage:
#   scripts/build.sh [options]
# Options:
#   --tree DIR        Source tree dir (default: ~/android/daydreamos)
#   --device CODENAME Device codename (default: oriole)
#   --branch BRANCH   LineageOS branch (default: lineage-24.0)
#   --sync            repo init (if needed) + repo sync before building
#   --clean           make clean before building (slow; avoid on Crave)
#   --out DIR         Artifact output dir (default: <tree>/daydreamos-out)
#   -h, --help        Show this help
set -euo pipefail

TREE="${HOME}/android/daydreamos"
DEVICE="oriole"
BRANCH="lineage-24.0"
DO_SYNC=0
DO_CLEAN=0
OUT_DIR=""

log() { printf '[daydreamos] %s\n' "$*"; }
die() { printf '[daydreamos] ERROR: %s\n' "$*" >&2; exit 1; }

while [ $# -gt 0 ]; do
  case "$1" in
    --tree)   TREE="$2"; shift 2 ;;
    --device) DEVICE="$2"; shift 2 ;;
    --branch) BRANCH="$2"; shift 2 ;;
    --out)    OUT_DIR="$2"; shift 2 ;;
    --sync)   DO_SYNC=1; shift ;;
    --clean)  DO_CLEAN=1; shift ;;
    -h|--help)
      sed -n '2,16p' "$0" | sed 's/^# \{0,1\}//'
      exit 0
      ;;
    *) die "unknown option: $1 (try --help)" ;;
  esac
done

[ -n "$OUT_DIR" ] || OUT_DIR="${TREE}/daydreamos-out"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
MANIFEST_SRC="${SCRIPT_DIR}/../local_manifests/daydreamos.xml"

command -v repo >/dev/null 2>&1 || die "'repo' tool not found in PATH"
command -v git  >/dev/null 2>&1 || die "'git' not found in PATH"

# --- Sanity: warn loudly on undersized machines ------------------------------
mem_gb="$(awk '/MemTotal/ {printf "%d", $2/1024/1024}' /proc/meminfo 2>/dev/null || echo 0)"
if [ "$mem_gb" -gt 0 ] && [ "$mem_gb" -lt 32 ]; then
  log "WARNING: only ${mem_gb} GB RAM detected; LineageOS ${BRANCH} wants 64 GB."
  log "Build will likely OOM or take many hours. Continuing anyway in 5s (Ctrl-C to abort)..."
  sleep 5
fi

mkdir -p "$TREE" "$OUT_DIR"
cd "$TREE"

# --- Sync ---------------------------------------------------------------------
if [ "$DO_SYNC" -eq 1 ]; then
  if [ ! -d .repo ]; then
    log "repo init (${BRANCH})"
    repo init -u https://github.com/LineageOS/android.git \
      -b "$BRANCH" --git-lfs --no-clone-bundle
  fi
  if [ -f "$MANIFEST_SRC" ]; then
    mkdir -p .repo/local_manifests
    cp "$MANIFEST_SRC" .repo/local_manifests/daydreamos.xml
    log "installed local manifest: .repo/local_manifests/daydreamos.xml"
  else
    log "WARNING: local manifest not found at ${MANIFEST_SRC}; syncing stock LineageOS only"
  fi
  log "repo sync (this takes a while on first run)"
  repo sync -c -j"$(nproc)"
fi

[ -f build/envsetup.sh ] || die "build/envsetup.sh missing in ${TREE} — run with --sync first"

# --- Build --------------------------------------------------------------------
# shellcheck disable=SC1091
source build/envsetup.sh

log "breakfast ${DEVICE} (roomservice fetches device trees if missing)"
breakfast "$DEVICE"

if command -v ccache >/dev/null 2>&1; then
  export USE_CCACHE=1
  ccache -M 50G >/dev/null 2>&1 || true
  log "ccache enabled (50G cap)"
fi

if [ "$DO_CLEAN" -eq 1 ]; then
  log "make clean (requested)"
  make clean
fi

log "brunch ${DEVICE} — full build, go make tea"
brunch "$DEVICE"

# --- Collect artifacts ---------------------------------------------------------
PRODUCT_OUT="${TREE}/out/target/product/${DEVICE}"
[ -d "$PRODUCT_OUT" ] || die "product output dir missing: ${PRODUCT_OUT}"

shopt -s nullglob
artifacts=(
  "$PRODUCT_OUT"/lineage-*.zip
  "$PRODUCT_OUT"/boot.img
  "$PRODUCT_OUT"/dtbo.img
  "$PRODUCT_OUT"/vendor_boot.img
)
[ "${#artifacts[@]}" -gt 0 ] || die "no artifacts found in ${PRODUCT_OUT}"

log "collecting artifacts to ${OUT_DIR}"
for f in "${artifacts[@]}"; do
  cp -v "$f" "$OUT_DIR/"
done

(
  cd "$OUT_DIR"
  sha256sum -- * > SHA256SUMS.txt
)
log "checksums written: ${OUT_DIR}/SHA256SUMS.txt"
log "done. Flash per BUILD.md section 5 (official wiki page wins)."
