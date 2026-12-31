#!/usr/bin/env bash
# Builds both core mods from the commits in gradle.properties and puts their jars into libs/. Needs git, Java 21 and a network.
# prepare.sh [bannerhost|ancientwarfare]: only one of them. ANCIENT_WARFARE_COMMIT and BANNERHOST_COMMIT try others.
# GRADLE=gradle uses an installed Gradle (8.14) instead of the wrappers.
set -euo pipefail
cd "$(dirname "$0")/.."; root=$PWD; mkdir -p libs build/deps
value() { grep "^$1=" gradle.properties | cut -d= -f2; }
fetch() { # name, url, commit
    local d="build/deps/$1"
    [ -d "$d/.git" ] || git init -q "$d"
    git -C "$d" fetch -q --depth 1 "$2" "$3"; git -C "$d" checkout -q --force FETCH_HEAD
    echo "$1: $(git -C "$d" rev-parse HEAD)"
}
build_with() { local d=$1; shift; (cd "$d" && if [ -n "${GRADLE:-}" ]; then "$GRADLE" -q "$@"; else sh ./gradlew -q "$@"; fi); }

if [ "${1:-bannerhost}" = bannerhost ]; then
    fetch bannerhost https://github.com/KuroNeko87/bannerhost "${BANNERHOST_COMMIT:-$(value bannerhost_commit)}"
    # Bannerhost compiles against optional mods. They are fetched from Modrinth, used for that alone, and never passed on.
    build_with "$root" bannerhostLibraries
    build_with build/deps/bannerhost jar apiJar -x downloadAssets
    cp build/deps/bannerhost/build/libs/bannerhost-1.21.1-"$(value bannerhost)".jar build/deps/bannerhost/build/libs/bannerhost-api-1.21.1-"$(value bannerhost_api)".jar libs/
fi
if [ "${1:-ancientwarfare}" = ancientwarfare ]; then
    fetch ancientwarfare https://github.com/KuroNeko87/ancientwarfare2 "${ANCIENT_WARFARE_COMMIT:-$(value ancient_warfare_commit)}"
    build_with build/deps/ancientwarfare jar
    cp build/deps/ancientwarfare/build/libs/ancientwarfare-1.21.1-"$(grep ^mod_version= build/deps/ancientwarfare/gradle.properties | cut -d= -f2 | tr -d '\r')".jar libs/
fi
ls -l libs
