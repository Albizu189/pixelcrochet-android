#!/bin/sh
# PixelCrochet textual Gradle bootstrap.
# Downloads the official Gradle 8.9 distribution and verifies its SHA-256.
set -eu

VERSION=8.9
EXPECTED=d725d707bfabd4dfdc958c624003b3c80accc03f7037b5122c4b1d0ef15cecab
BASE=${GRADLE_USER_HOME:-"$HOME/.gradle"}
CACHE="$BASE/pixelcrochet-gradle"
GRADLE_HOME="$CACHE/gradle-$VERSION"
ZIP="$CACHE/gradle-$VERSION-bin.zip"
URL="https://services.gradle.org/distributions/gradle-$VERSION-bin.zip"

if [ ! -x "$GRADLE_HOME/bin/gradle" ]; then
    mkdir -p "$CACHE"
    if [ ! -f "$ZIP" ]; then
        echo "Downloading Gradle $VERSION..."
        if command -v curl >/dev/null 2>&1; then
            curl -fL --retry 3 "$URL" -o "$ZIP.tmp"
        elif command -v wget >/dev/null 2>&1; then
            wget -O "$ZIP.tmp" "$URL"
        else
            echo "Error: curl or wget is required." >&2
            exit 1
        fi
        mv "$ZIP.tmp" "$ZIP"
    fi

    if command -v sha256sum >/dev/null 2>&1; then
        ACTUAL=$(sha256sum "$ZIP" | cut -d' ' -f1)
    elif command -v shasum >/dev/null 2>&1; then
        ACTUAL=$(shasum -a 256 "$ZIP" | cut -d' ' -f1)
    else
        echo "Error: sha256sum or shasum is required." >&2
        exit 1
    fi
    if [ "$ACTUAL" != "$EXPECTED" ]; then
        echo "Error: Gradle distribution checksum mismatch." >&2
        rm -f "$ZIP"
        exit 1
    fi
    if ! command -v unzip >/dev/null 2>&1; then
        echo "Error: unzip is required." >&2
        exit 1
    fi
    rm -rf "$GRADLE_HOME"
    unzip -q "$ZIP" -d "$CACHE"
fi

exec "$GRADLE_HOME/bin/gradle" "$@"
