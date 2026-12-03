#!/usr/bin/env bash
# Prints the next semver (without "v") based on the latest v* tag, or the pom version if there is no tag.
# Usage: next-version.sh [major|minor|patch|auto]   (default auto)
#   auto: "BREAKING CHANGE" or "type!:" in a commit since the last tag => major, "feat" => minor, else patch
set -euo pipefail
mode="${1:-auto}"
last_tag=$(git describe --tags --abbrev=0 --match 'v[0-9]*' 2>/dev/null || true)
if [ -n "$last_tag" ]; then
  current="${last_tag#v}"; range="$last_tag..HEAD"
else
  current=$(sed -n 's/^version=//p' "$(dirname "$0")/../gradle.properties"); range="HEAD"
fi
current="${current%%-*}"
IFS=. read -r maj min pat <<<"$current"
if [ "$mode" = auto ]; then
  log=$(git log --format='%s%n%b' "$range")
  if grep -qE 'BREAKING CHANGE|^[a-z]+(\([^)]*\))?!:' <<<"$log"; then mode=major
  elif grep -qE '^feat(\([^)]*\))?:' <<<"$log"; then mode=minor
  else mode=patch; fi
fi
case "$mode" in
  major) echo "$((maj+1)).0.0" ;;
  minor) echo "$maj.$((min+1)).0" ;;
  patch) echo "$maj.$min.$((pat+1))" ;;
  *) echo "unknown mode $mode" >&2; exit 2 ;;
esac
