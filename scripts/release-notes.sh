#!/usr/bin/env bash
# Generates markdown release notes for <tag> from commits since the previous v* tag,
# grouped by type, plus the GitHub issues they reference (needs gh + GH_TOKEN for titles).
# Usage: release-notes.sh <tag>
set -euo pipefail
tag="$1"
prev=$(git describe --tags --abbrev=0 --match 'v[0-9]*' "$tag^" 2>/dev/null || true)
# before the first tag, start at the last commit preceding this fork's releases (not the whole upstream history)
range="${prev:-f0f1db2}..$tag"
repo="${GITHUB_REPOSITORY:-$(git remote get-url origin | sed -E 's#.*github.com[:/](.*)(\.git)?$#\1#; s#\.git$##')}"

section() { # title, regex
  local out; out=$(git log --no-merges --format='%s|%h' "$range" | grep -E "$2" | sed -E 's/^([^|]*)\|(.*)$/- \1 (\2)/' || true)
  [ -n "$out" ] && printf '### %s\n\n%s\n\n' "$1" "$out"
  return 0
}

echo "# ${tag}"
echo
[ -n "$prev" ] && echo "Changes since ${prev}. Full diff: https://github.com/${repo}/compare/${prev}...${tag}" || echo "Initial tagged release of this fork."
echo
section "Breaking changes" '^[a-z]+(\([^)]*\))?!:|BREAKING'
section "Features" '^feat(\([^)]*\))?:'
section "Fixes" '^fix(\([^)]*\))?:'
section "Performance" '^perf(\([^)]*\))?:'
section "Build, CI and docs" '^(build|ci|docs|chore|test|refactor)(\([^)]*\))?:'
other=$(git log --no-merges --format='%s|%h' "$range" | grep -vE '^(feat|fix|perf|build|ci|docs|chore|test|refactor)(\([^)]*\))?!?:' | sed -E 's/^([^|]*)\|(.*)$/- \1 (\2)/' || true)
[ -n "$other" ] && printf '### Other changes\n\n%s\n\n' "$other"

issues=$(git log --no-merges --format='%s%n%b' "$range" | grep -oE '#[0-9]+' | tr -d '#' | sort -un || true)
if [ -n "$issues" ]; then
  echo "### Issues referenced"
  echo
  for n in $issues; do
    title=$(gh issue view "$n" -R "$repo" --json title -q .title 2>/dev/null || echo "")
    echo "- #$n${title:+ $title}"
  done
  echo
fi

cat <<NOTE
### Using this release

Gradle: \`implementation("io.github.alfu32:kotlin-jdbc:${tag#v}")\` from GitHub Packages (\`https://maven.pkg.github.com/${repo}\`, needs a token with read:packages), or download the attached jars.
NOTE
