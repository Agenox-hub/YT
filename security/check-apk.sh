#!/usr/bin/env bash
# Check that a built APK doesn't bring back what was removed. Usage: security/check-apk.sh file.apk...
set -euo pipefail

[ $# -gt 0 ] || { echo "Usage: $0 file.apk..." >&2; exit 2; }
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
aapt="$(find "$sdk/build-tools" -name aapt -type f | sort -V | tail -n 1)"
[ -n "$aapt" ] || { echo "aapt not found, set ANDROID_HOME" >&2; exit 2; }
failed=0

fail() { echo "  FAIL: $1"; failed=1; }

for apk in "$@"; do
    [ -f "$apk" ] || { echo "$apk not found" >&2; exit 2; }
    echo "$(basename "$apk")"
    tmp="$(mktemp -d)"
    unzip -qq "$apk" 'classes*.dex' resources.arsc AndroidManifest.xml -d "$tmp"

    badging="$("$aapt" dump badging "$apk")"
    grep -q "sdkVersion:'26'" <<< "$badging" || fail "minSdkVersion isn't 26"

    for permission in REQUEST_INSTALL_PACKAGES REQUEST_DELETE_PACKAGES; do
        ! grep -q "android.permission.$permission'" <<< "$badging" || fail "has the permission $permission"
    done

    "$aapt" dump xmltree "$apk" AndroidManifest.xml | grep 'allowBackup' | grep -q '=(type 0x12)0x0' || fail "allowBackup isn't false"

    # Look inside of the code and the resources (utf-8 and utf-16)
    for text in api.qrserver.com SYTV_Bridge smarttube_beta smarttube_stable FirebaseInitProvider com/google/firebase com/localebro/okhttpprofiler; do
        utf16="$(sed 's/[^^]/[&]\\x00/g' <<< "$text")"
        if grep -rqaF -- "$text" "$tmp" || LC_ALL=C grep -rqaP -- "$utf16" "$tmp"; then
            fail "contains $text"
        fi
    done

    ! unzip -l "$apk" | grep -q 'libalphasdk' || fail "has libalphasdk.so"
    echo "  native libraries: $(unzip -Z1 "$apk" 'lib/*' | sed 's#.*/##' | sort -u | tr '\n' ' ')"
    rm -rf "$tmp"
done

[ "$failed" = 0 ] && echo "OK" || exit 1
