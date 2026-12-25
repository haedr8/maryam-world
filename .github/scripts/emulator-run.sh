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
adb logcat -G 16M > /dev/null 2>&1 || true
adb logcat -c || true
# an old emulator sometimes hangs here: never wait for ever, start adb again and retry
inst() { for n in 1 2 3; do timeout 240 adb install -r "$1" >> "$OUT/install.txt" 2>&1 && return 0; echo "install try $n failed" >> "$OUT/install.txt"; adb kill-server; sleep 5; timeout 60 adb wait-for-device; done; return 1; }
: > "$OUT/install.txt"
inst app/build/outputs/apk/debug/app-debug.apk
inst app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
# never let a stuck test hold the whole run: 35 minutes at most
timeout 2100 adb shell am instrument -w -r $PKG.test/androidx.test.runner.AndroidJUnitRunner > "$OUT/test.txt" 2>&1 || true
adb pull /sdcard/Android/data/$PKG/files/shots "$OUT/" > /dev/null 2>&1 || true
# Cold start of the real app (not the test) to measure startup and catch crashes
adb shell am force-stop $PKG
adb shell am start -W -n $PKG/.MainActivity > "$OUT/startup.txt" 2>&1 || true
sleep 4
adb exec-out screencap -p > "$OUT/shots/99_cold_start.png" || true
adb shell dumpsys meminfo $PKG | head -40 > "$OUT/memory.txt" 2>&1 || true

# --- Stress test: thousands of random taps and swipes, like a small child playing ---
adb shell am force-stop $PKG
timeout 1200 adb shell monkey -p $PKG -s 7 --throttle 60 --pct-syskeys 0 --kill-process-after-error --pct-appswitch 3 --pct-anyevent 0 -v 6000 > "$OUT/monkey.txt" 2>&1 || true
# Only our app counts: the emulator's own system screen sometimes freezes on slow cloud machines
# (that is written down as a note, not a failure of the app).
if grep -qE "// (CRASH|NOT RESPONDING): $PKG( |$)" "$OUT/monkey.txt"; then MONKEY=FAIL; else MONKEY=PASS; fi
grep -E "// (CRASH|NOT RESPONDING): " "$OUT/monkey.txt" | grep -v "$PKG" > "$OUT/system-hiccups.txt" || true
{ echo "monkey: $MONKEY"; grep -E "Events injected|// CRASH|// NOT RESPONDING|Long Msg|Short Msg" "$OUT/monkey.txt" | head -20; } > "$OUT/monkey-summary.txt"
# the random taps can pull down the system's notification shade: close it before any screenshot
collapse() { adb shell cmd statusbar collapse > /dev/null 2>&1 || adb shell service call statusbar 2 > /dev/null 2>&1 || true; adb shell input keyevent 4 > /dev/null 2>&1 || true; }
collapse
adb exec-out screencap -p > "$OUT/shots/97_after_monkey.png" || true

# --- The same app in other phone settings: big text, landscape, dark mode ---
shot_fresh() { collapse; adb shell am force-stop $PKG; adb shell am start -W -n $PKG/.MainActivity > /dev/null 2>&1; sleep 5; collapse; adb shell am start -n $PKG/.MainActivity > /dev/null 2>&1; sleep 2; adb exec-out screencap -p > "$OUT/shots/$1.png" || true; }
adb shell settings put system font_scale 1.3; shot_fresh 96_big_text; adb shell settings put system font_scale 1.0
# Turn the screen sideways. Tablets are wide at rotation 0 and phones at rotation 1, so try both
# and keep the first picture that is wider than tall.
adb shell settings put system accelerometer_rotation 0
for rot in 1 0 3; do
  adb shell settings put system user_rotation $rot
  adb shell wm set-fix-to-user-rotation enabled > /dev/null 2>&1 || true
  adb shell wm fixed-to-user-rotation enabled > /dev/null 2>&1 || true
  adb shell wm user-rotation lock $rot > /dev/null 2>&1 || true
  adb shell cmd window user-rotation lock $rot > /dev/null 2>&1 || true
  sleep 3
  shot_fresh 95_landscape
  # record whether the screen really turned (the picture must be wider than tall)
  python3 - "$OUT/shots/95_landscape.png" "$rot" > "$OUT/landscape.txt" 2>&1 <<'PY' || true
import struct,sys
d=open(sys.argv[1],'rb').read(24); w,h=struct.unpack('>II',d[16:24])
print(f"landscape: {'YES' if w>h else 'NO'} ({w}x{h}, rotation {sys.argv[2]})")
PY
  grep -q YES "$OUT/landscape.txt" && break
done
# last resort: turn the emulator itself, like a child turning the phone
if ! grep -q YES "$OUT/landscape.txt"; then
  adb shell settings put system accelerometer_rotation 1
  adb emu rotate > /dev/null 2>&1 || true; sleep 4
  shot_fresh 95_landscape
  python3 - "$OUT/shots/95_landscape.png" > "$OUT/landscape.txt" 2>&1 <<'PY' || true
import struct,sys
d=open(sys.argv[1],'rb').read(24); w,h=struct.unpack('>II',d[16:24])
print(f"landscape: {'YES' if w>h else 'NO'} ({w}x{h}, emulator turned)")
PY
  adb emu rotate > /dev/null 2>&1 || true; adb emu rotate > /dev/null 2>&1 || true; adb emu rotate > /dev/null 2>&1 || true
  adb shell settings put system accelerometer_rotation 0
fi
adb shell wm user-rotation lock 0 > /dev/null 2>&1 || true; adb shell cmd window user-rotation lock 0 > /dev/null 2>&1 || true; adb shell settings put system user_rotation 0
if [ "$(adb shell getprop ro.build.version.sdk | tr -d '\r')" -ge 29 ]; then adb shell cmd uimode night yes > /dev/null 2>&1; shot_fresh 94_dark_mode; adb shell cmd uimode night no > /dev/null 2>&1; fi
adb logcat -d > "$OUT/logcat.txt" 2>&1 || true
grep -E "FATAL EXCEPTION|ANR in" -A 25 "$OUT/logcat.txt" > "$OUT/crashes.txt" || true
# only crashes of OUR app count (the emulator's own apps also crash sometimes)
grep -E "FATAL EXCEPTION" -A 3 "$OUT/logcat.txt" | grep -E "Process: $PKG" > "$OUT/app-crashes.txt" || true
grep -E "ANR in $PKG" "$OUT/logcat.txt" >> "$OUT/app-crashes.txt" || true
# sentences the app spoke with the phone's voice because no recording exists
grep "MaryamTest" "$OUT/logcat.txt" > "$OUT/setup.txt" || true
grep -o "no-recording .*" "$OUT/logcat.txt" | sort | uniq -c | sort -rn > "$OUT/voice-gaps.txt" || true
if grep -q "^OK (" "$OUT/test.txt" && [ "$MONKEY" = PASS ] && [ ! -s "$OUT/app-crashes.txt" ]; then echo PASS > "$OUT/result.txt"
else echo "FAIL (tests: $(grep -c '^OK (' "$OUT/test.txt"), monkey: $MONKEY, app crashes: $(wc -l < "$OUT/app-crashes.txt"))" > "$OUT/result.txt"; fi
# how long the app takes to open (cold start), shown in the summary
st=$(grep -E "TotalTime" "$OUT/startup.txt" | grep -oE "[0-9]+" | head -1)
# buttons too small for a child's finger, or without a name for a screen reader (each button once)
a11y=0
if [ -f "$OUT/shots/a11y.txt" ]; then
  cut -f2,3 "$OUT/shots/a11y.txt" | sort -u > "$OUT/a11y-unique.txt"
  a11y=$(wc -l < "$OUT/a11y-unique.txt")
fi
# --- the shop version (after R8): update from the published version, open every area, random taps ---
REL="not checked"
if [ -f relcheck/new.apk ]; then
  timeout 1500 python3 .github/scripts/release_check.py "$OUT" > "$OUT/release-run.txt" 2>&1 || true
  REL=$(tail -1 "$OUT/release.txt" 2>/dev/null | sed 's/^release version: //'); REL=${REL:-FAIL (no result)}
  case "$REL" in PASS*) ;; *) echo "FAIL (shop version) $(cat "$OUT/result.txt")" > "$OUT/result.txt";; esac
fi
echo "$(cat "$OUT/result.txt") · shop version: $REL · start ${st:-?}ms · a11y ${a11y} · $(head -1 "$OUT/landscape.txt" 2>/dev/null)" > "$OUT/result.txt"
cat "$OUT/result.txt"
# the cloud emulator sometimes never closes by itself and holds the job until it is cancelled
timeout 20 adb emu kill > /dev/null 2>&1 || true; sleep 5
pkill -9 -f crashpad_handler > /dev/null 2>&1 || true; pkill -9 -f qemu-system > /dev/null 2>&1 || true
exit 0
