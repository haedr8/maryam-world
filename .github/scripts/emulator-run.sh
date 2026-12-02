#!/usr/bin/env bash
# Runs inside the emulator: install, run the walkthrough test, collect screenshots + logs.
set -u
OUT="out/$1"; mkdir -p "$OUT/shots"
PKG=com.maryamworld.app
# Old emulators (Android 6/7) encrypt their disk on first boot and then restart the whole
# system. Wait for that to finish, otherwise the test is killed half-way.
for i in $(seq 1 90); do
  st=$(adb shell getprop ro.crypto.state 2>/dev/null | tr -d '\r')
  prog=$(adb shell getprop vold.encrypt_progress 2>/dev/null | tr -d '\r')
  boot=$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')
  if [ "$st" = "encrypted" ] && [ -z "$prog" ] && [ "$boot" = "1" ]; then break; fi
  sleep 5
done
adb wait-for-device
until [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; do sleep 2; done
until adb shell pm path android > /dev/null 2>&1; do sleep 2; done
sleep 10
# Slow CI emulators sometimes show "Pixel Launcher isn't responding": hide such system dialogs.
adb shell settings put global hide_error_dialogs 1 || true
adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS > /dev/null 2>&1 || true
echo "crypto=$(adb shell getprop ro.crypto.state) waited=${i}x5s" > "$OUT/boot.txt"
adb logcat -c || true
adb install -r app/build/outputs/apk/debug/app-debug.apk > "$OUT/install.txt" 2>&1
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk >> "$OUT/install.txt" 2>&1
adb shell am instrument -w -r $PKG.test/androidx.test.runner.AndroidJUnitRunner > "$OUT/test.txt" 2>&1 || true
adb pull /sdcard/Android/data/$PKG/files/shots "$OUT/" > /dev/null 2>&1 || true
# Cold start of the real app (not the test) to measure startup and catch crashes
adb shell am force-stop $PKG
adb shell am start -W -n $PKG/.MainActivity > "$OUT/startup.txt" 2>&1 || true
sleep 4
adb exec-out screencap -p > "$OUT/shots/99_cold_start.png" || true
adb shell dumpsys meminfo $PKG | head -40 > "$OUT/memory.txt" 2>&1 || true
adb logcat -d > "$OUT/logcat.txt" 2>&1 || true
grep -E "FATAL EXCEPTION|ANR in|AndroidRuntime" -A 25 "$OUT/logcat.txt" > "$OUT/crashes.txt" || true
if grep -q "^OK (" "$OUT/test.txt"; then echo PASS > "$OUT/result.txt"; else echo FAIL > "$OUT/result.txt"; fi
cat "$OUT/result.txt"
