#!/usr/bin/env bash
# Prints the Android versionCode of release version <major>.<minor>.<patch>:
# major*1000000 + minor*1000 + patch, which rises with every release while each
# part is below 1000. Exits 1 for any other version.
#
# Usage: .github/apk-version-code.sh <version>
set -euo pipefail

part='(0|[1-9][0-9]{0,2})'
if [[ ! ${1:-} =~ ^$part\.$part\.$part$ ]]; then
  echo "apk-version-code.sh: '${1:-}' is not <major>.<minor>.<patch> with each part below 1000" >&2
  exit 1
fi
echo $((BASH_REMATCH[1] * 1000000 + BASH_REMATCH[2] * 1000 + BASH_REMATCH[3]))
