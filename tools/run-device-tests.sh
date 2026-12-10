#!/usr/bin/env bash
set -euo pipefail
shopt -s nullglob
apps=(app/build/outputs/apk/debug/*.apk)
tests=(app/build/outputs/apk/androidTest/debug/*.apk)
(( ${#apps[@]} == 1 && ${#tests[@]} == 1 ))
adb install -r "${apps[0]}"
adb install -r -t "${tests[0]}"
adb shell am instrument -w -r com.nous.customtabs.lab.test/androidx.test.runner.AndroidJUnitRunner | tee device-test-report.txt
grep -Eq '^OK \([1-9][0-9]* tests?\)' device-test-report.txt
if grep -Eq 'FAILURES!!!|INSTRUMENTATION_FAILED|INSTRUMENTATION_ABORTED' device-test-report.txt; then exit 1; fi
