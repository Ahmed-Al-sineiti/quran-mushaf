#!/usr/bin/env bash
# Cold start and memory of a release APK on the connected device.
#   bash tools/measure.sh [app.apk] [output folder]
# With more than one device, set ANDROID_SERIAL. Tickets that add scrolling add late frames here.
set -euo pipefail
apk=${1:-androidApp/build/outputs/apk/release/androidApp-release.apk} out=${2:-build/measure}
app=app.quran.mushaf.test
mkdir -p "$out"
prop() { adb shell getprop "$1" | tr -d '\r'; }
start() {
  adb shell am force-stop $app
  sleep 1
  adb shell am start -W -n $app/app.quran.mushaf.MainActivity | tr -d '\r' | awk -F': ' '/TotalTime/{print $2}'
}

adb install -r "$apk" >/dev/null
start >/dev/null # the first start after installing is not what a reader meets every day
times=$(for _ in 1 2 3 4 5; do start; done | sort -n)
sleep 4
adb exec-out screencap -p > "$out/screen.png"
{
  echo "Device: $(prop ro.product.manufacturer) $(prop ro.product.model), Android $(prop ro.build.version.release), $(adb shell cat /proc/meminfo | awk '/MemTotal/{printf "%.1f", $2 / 1048576}') GB of RAM"
  echo "APK: $(awk -v b="$(wc -c < "$apk")" 'BEGIN{printf "%.1f", b / 1048576}') MB"
  echo "Cold start: median $(sed -n 3p <<< "$times") ms, all five: $(xargs <<< "$times")"
  echo "Memory (PSS): $(adb shell dumpsys meminfo $app | tr -d '\r' | awk '/TOTAL PSS:/{printf "%.0f", $3 / 1024; exit}') MB"
} | tee "$out/measure.txt"
