#!/usr/bin/env bash
# Cold start, memory and dropped frames of an APK on the connected device.
#   bash tools/measure.sh app.apk [output folder]
set -euo pipefail
apk=$1 out=${2:-.} app=app.quran.mushaf.test
adb install -r "$apk" >/dev/null
start() { adb shell am force-stop $app; sleep 2; adb shell am start -W -n $app/app.mushaf.android.MainActivity --ei page "$1" | tr -d '\r' | awk -F': ' '/TotalTime/{print $2}'; }
start 3 >/dev/null # the first start after installing is not what a reader meets every day
sleep 4
times=$(for _ in 1 2 3 4 5; do start 3; done | sort -n)
sleep 4
adb exec-out screencap -p > "$out/page-3.png"
adb shell dumpsys gfxinfo $app reset >/dev/null
read -r w h < <(adb shell wm size | tr -d '\r' | tail -1 | sed -E 's/.*: ([0-9]+)x([0-9]+)/\1 \2/')
for _ in $(seq 12); do adb shell input swipe $((w / 5)) $((h / 2)) $((w * 4 / 5)) $((h / 2)) 180; sleep 0.6; done
sleep 1
adb exec-out screencap -p > "$out/after-12-pages.png"
{
  echo "Cold start, median of 5: $(echo "$times" | sed -n 3p) ms"
  echo "Memory: $(adb shell dumpsys meminfo $app | tr -d '\r' | awk '/TOTAL PSS|TOTAL:/{print $0; exit}' | xargs)"
  adb shell dumpsys gfxinfo $app | tr -d '\r' | grep -E "Total frames|Janky frames|percentile" | head -6
} | tee "$out/measure.txt" | tee -a "${GITHUB_STEP_SUMMARY:-/dev/null}"
