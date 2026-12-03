#!/usr/bin/env bash
# Computes the next version, creates an annotated tag and pushes it. The push triggers .github/workflows/release.yml.
# Usage: tag-release.sh [major|minor|patch|auto] [--dry-run]
set -euo pipefail
cd "$(dirname "$0")/.."
mode="${1:-auto}"
next=$(scripts/next-version.sh "$mode")
echo "next version: v$next"
[ "${2:-}" = "--dry-run" ] && exit 0
git diff --quiet && git diff --cached --quiet || { echo "working tree not clean" >&2; exit 1; }
git tag -a "v$next" -m "Release $next"
git push origin "v$next"
