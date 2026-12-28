#!/usr/bin/env bash
# Builds the release APK of <version>, signed with the key in
# WALKTATORSHIP_KEYSTORE, a PKCS12 keystore whose one key is `walktatorship`
# and whose password is WALKTATORSHIP_KEYSTORE_PASSWORD, checks its signature,
# and writes it to dist/walktatorship.apk, the name every release publishes it
# under. Prints its path.
#
# A build that fails is tried again, 3 times in all, since it may have failed
# on a download. RELEASE_APK_RETRY_SECONDS is the pause between tries, 30 when
# unset.
#
# Android refuses to install an APK signed with another key over the app, so a
# release's key is never replaced.
#
# Usage: .github/release-apk.sh <version>
set -euo pipefail

cd "$(git rev-parse --show-toplevel)"
version=$1
code=$(.github/apk-version-code.sh "$version")
: "${WALKTATORSHIP_KEYSTORE:?the release APK is signed with the keystore WALKTATORSHIP_KEYSTORE names}"
: "${WALKTATORSHIP_KEYSTORE_PASSWORD:?the release APK is signed with the keystore password in WALKTATORSHIP_KEYSTORE_PASSWORD}"
: "${ANDROID_HOME:?ANDROID_HOME names the Android SDK, whose apksigner checks the signature}"

tries=3
for ((try = 1; ; try++)); do
  WALKTATORSHIP_VERSION_NAME=$version WALKTATORSHIP_VERSION_CODE=$code \
    ./gradlew assembleRelease >&2 && break
  if ((try == tries)); then
    echo "::error::the app did not build in $tries tries; Gradle's error is above" >&2
    exit 1
  fi
  echo "Try $try of $tries failed; trying again." >&2
  sleep "${RELEASE_APK_RETRY_SECONDS:-30}"
done
mkdir -p dist
mv app/build/outputs/apk/release/app-release.apk dist/walktatorship.apk
apksigner=$(find "$ANDROID_HOME/build-tools" -name apksigner | sort -V | tail -n 1)
"$apksigner" verify --verbose --print-certs dist/walktatorship.apk >&2
echo dist/walktatorship.apk
