"""Checks the shop version (after R8) on a real emulator, from the outside, like a parent would:
install the published version, make a child, update to the new version, and see that the child is
still there and that every area opens. usage: release_check.py OUT"""
import re, subprocess, sys, time
import xml.etree.ElementTree as ET
OUT = sys.argv[1]; PKG = "com.maryamworld.app"; log = []
def sh(*a, t=90):
    try: return subprocess.run(["adb", *a], capture_output=True, timeout=t).stdout.decode("utf-8", "replace")
    except subprocess.TimeoutExpired: return ""
def say(s): log.append(s); print(s, flush=True)
def shot(n):
    d = subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True, timeout=60).stdout
    open(f"{OUT}/shots/rel_{n}.png", "wb").write(d[max(d.find(b"\x89PNG"), 0):])  # foldables print a warning first
def nodes():
    for _ in range(6):
        sh("shell", "rm", "-f", "/sdcard/w.xml"); sh("shell", "uiautomator", "dump", "/sdcard/w.xml")
        x = sh("shell", "cat", "/sdcard/w.xml")
        if "<hierarchy" in x:
            out = []
            for n in ET.fromstring(x[x.index("<?xml") if "<?xml" in x else 0:].strip()).iter("node"):
                b = list(map(int, re.findall(r"\d+", n.get("bounds"))))
                out.append((n.get("text") or n.get("content-desc") or "", n.get("class"), ((b[0] + b[2]) // 2, (b[1] + b[3]) // 2), b, n.get("package")))
            return out
        time.sleep(2)
    raise SystemExit("cannot read the screen")
W, H = map(int, re.findall(r"(\d+)x(\d+)", sh("shell", "wm", "size"))[-1])
def tap(p): sh("shell", "input", "tap", str(p[0]), str(p[1])); time.sleep(1.5)
def swipe(up=True):
    a, b = (int(H * .7), int(H * .35)) if up else (int(H * .35), int(H * .75))
    sh("shell", "input", "swipe", str(W // 2), str(a), str(W // 2), str(b), "500"); time.sleep(1)
def find(text, tries=9, low=.86):
    # low: how far down a thing may be (the home screen has a bar at the bottom)
    for i in range(tries):
        for t, c, p, b, _ in nodes():
            if text in t and b[3] - b[1] > 8 and H * .06 < p[1] < H * low: return p
        swipe()
    return None
def top():
    for _ in range(7): swipe(False)
def has(text): return any(text in n[0] for n in nodes())
def start(): sh("shell", "am", "start", "-W", "-n", f"{PKG}/.MainActivity"); time.sleep(6)
def alive(): return bool(sh("shell", "pidof", PKG).strip())
fails = []
def check(name, ok):
    say(("ok   " if ok else "FAIL ") + name)
    if not ok: fails.append(name); shot("fail_" + re.sub(r"\W+", "_", name)[:30])
def main():
    sh("shell", "settings", "put", "system", "accelerometer_rotation", "0"); sh("shell", "settings", "put", "system", "user_rotation", "0")
    sh("shell", "settings", "put", "system", "font_scale", "1.0")
    sh("uninstall", PKG + ".test"); sh("uninstall", PKG); sh("logcat", "-c")
    check("install the published version", "Success" in sh("install", "relcheck/old.apk", t=300))
    start()
    # first run: name, code twice, start
    def fields(): return sorted((n for n in nodes() if n[1] == "android.widget.EditText" and n[3][3] < H * .97), key=lambda n: n[3][1])
    def type_in(p, v):
        tap(p); sh("shell", "input", "text", v); time.sleep(1.5)
        # hide the keyboard only when it is open, or "back" would leave the app
        if "mInputShown=true" in sh("shell", "dumpsys", "input_method"): sh("shell", "input", "keyevent", "4"); time.sleep(1.5)
    for _ in range(6):
        if fields(): break
        swipe()
    type_in(fields()[0][2], "Mimi")
    # the two code fields are the last two on the page (the screen may move when the keyboard closes)
    for k in (-2, -1):
        for _ in range(3): swipe()
        type_in(fields()[k][2], "1234")
    p = find("ابدأ", low=.97); check("first-run button", p is not None)
    if p: tap(p); time.sleep(4)
    check("a child was made in the published version", has("Mimi") and has("العب مع مريم")); shot("old_home")
    check("update to the new version", "Success" in sh("install", "-r", "relcheck/new.apk", t=300))
    v = re.findall(r"versionName=(\S+)", sh("shell", "dumpsys", "package", PKG)); say("version now " + str(v))
    start(); check("the child is still there after the update", has("Mimi") and has("العب مع مريم")); shot("new_home")
    # open every area and its first activity
    for z in ("روضة مريم", "مدينة الحروف", "مدينة الأرقام", "حديقة الحيوانات", "بيت العمّة", "مكتبة الحكايات", "رمضان والعيد"):
        top(); p = find(z)
        if not p: check("find " + z, False); continue
        tap(p); time.sleep(2); ok = alive() and any(n[4] == PKG for n in nodes()); shot("zone_%d" % len(log)); check("open " + z, ok)
        if z == "روضة مريم":
            q = find("باب الروضة")
            if q: tap(q); time.sleep(2); shot("door"); check("goodbye story", has("ست نور") or has("مريم رايحة")); sh("shell", "input", "keyevent", "4"); time.sleep(1.5)
        sh("shell", "input", "keyevent", "4"); time.sleep(2)
        if not alive() or not any(n[4] == PKG for n in nodes()): start()
    # a fresh install (no old data) opens too, and random taps do not break it
    m = sh("shell", "monkey", "-p", PKG, "-s", "11", "--throttle", "60", "--pct-syskeys", "0", "--pct-appswitch", "3", "--pct-anyevent", "0", "-v", "2500", t=600)
    check("2500 random taps", not re.search(rf"// (CRASH|NOT RESPONDING): {PKG}( |$)", m, re.M) and "Events injected" in m)
    # random taps can leave the notification shade open over the app
    for c in (["cmd", "statusbar", "collapse"], ["service", "call", "statusbar", "2"]): sh("shell", *c)
    sh("shell", "pm", "clear", PKG); start(); check("fresh start", alive() and has("اسم الطفل")); shot("fresh")
    crash = [l for l in sh("logcat", "-d", "-b", "crash").splitlines() if PKG in l]
    check("no crash in the log", not crash); log.extend(crash[:10])
try: main()
except BaseException as e: fails.append(repr(e)); say("FAIL " + repr(e)); shot("fail_stop")
say("release version: " + ("PASS" if not fails else "FAIL " + "; ".join(fails)))
open(f"{OUT}/release.txt", "w").write("\n".join(log) + "\n")
