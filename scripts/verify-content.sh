#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
# Package isolation avoids name conflicts across exercises in a single compiler invocation.
for mode in Solution Starter; do
  mkdir "$tmp/$mode"
  for exercise in "$root"/backend/src/main/resources/challenges/*/; do
    id="$(basename "$exercise")"
    pkg="verify.${id//-/_}"
    { echo "package $pkg"; cat "$exercise/$mode.kt"; } > "$tmp/$mode/${id}_Submission.kt"
    { echo '@file:JvmName("ExerciseTests")'; echo "package $pkg"; cat "$exercise/Tests.kt"; echo; cat "$root/backend/src/main/resources/challenges/Suite.kt"; } > "$tmp/$mode/${id}_Tests.kt"
  done
  kotlinc "$tmp/$mode/"*.kt -include-runtime -d "$tmp/$mode.jar"
  for exercise in "$root"/backend/src/main/resources/challenges/*/; do
    id="$(basename "$exercise")"
    echo "=== $mode / $id ==="
    if java -cp "$tmp/$mode.jar" "verify.${id//-/_}.ExerciseTests"; then
      if [ "$mode" = Starter ]; then echo "Unexpected starter success" >&2; exit 1; fi
    else
      if [ "$mode" = Solution ]; then echo "Unexpected solution failure" >&2; exit 1; fi
    fi
  done
done
