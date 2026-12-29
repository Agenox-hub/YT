#!/usr/bin/env bash
# Apply the security patches to the submodules. Safe to run again.
# Not needed when .gitmodules points to forks that already have the patches.
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."

for name in SharedModules MediaServiceCore; do
    patch="$PWD/security/patches/$name.patch"

    # Without this git would apply the patch to the parent repository
    [ -e "$name/.git" ] || { echo "$name is empty. Run: git submodule update --init" >&2; exit 1; }

    if git -C "$name" apply --check "$patch" 2>/dev/null; then
        git -C "$name" apply "$patch"
        echo "$name: applied"
    elif git -C "$name" apply --check --reverse "$patch" 2>/dev/null; then
        echo "$name: already applied"
    else
        echo "$name: the patch doesn't fit commit $(git -C "$name" rev-parse HEAD)" >&2
        exit 1
    fi
done
