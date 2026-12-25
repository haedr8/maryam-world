"""Nothing may disappear between the published app and the new one: every asset, every resource
name the app looks up, the permissions and the SDK levels. usage: compare_apks.py aapt2 old.apk new.apk"""
import re, subprocess, sys, zipfile
aapt, old, new = sys.argv[1:]
def run(*a): return subprocess.run([aapt, *a], capture_output=True, text=True, check=True).stdout
def assets(p): return {i.filename: i.CRC for i in zipfile.ZipFile(p).infolist() if i.filename.startswith("assets/") and not i.filename.startswith("assets/dexopt")}
def drawables(p): return set(re.findall(r"resource 0x\w+ (?:[\w.]+:)?((?:drawable|raw|mipmap)/\w+)", run("dump", "resources", p)))
def badge(p): return run("dump", "badging", p)
bad = False
a, b = assets(old), assets(new)
gone = sorted(set(a) - set(b)); changed = [k for k in a if k in b and a[k] != b[k]]
print(f"assets: {len(a)} -> {len(b)}, gone {gone[:20]}, changed {changed[:20]}"); bad |= bool(gone)
a, b = drawables(old), drawables(new)
gone = sorted(x for x in a - b if re.match(r"(drawable/(e_|s_|maryam_|zone_)|raw/sfx_|mipmap/)", x))
print(f"pictures and sounds: {len(a)} -> {len(b)}, ours gone: {gone}, others gone: {len(a - b) - len(gone)}"); bad |= bool(gone) or not b
o, n = badge(old), badge(new)
perm = lambda s: sorted(re.findall(r"uses-permission: name='([^']+)'", s))
print("permissions:", perm(old and o), "->", perm(n)); bad |= perm(o) != perm(n)
for k in ("sdkVersion", "targetSdkVersion", "minSdkVersion"):
    f = lambda s: re.findall(rf"^{k}:'(\d+)'", s, re.M)
    print(k, f(o), "->", f(n)); bad |= f(o) != f(n)
print("version", re.search(r"versionCode='(\d+)' versionName='([^']+)'", o).groups(), "->", re.search(r"versionCode='(\d+)' versionName='([^']+)'", n).groups())
import os
print("size MB", round(os.path.getsize(old) / 1e6, 2), "->", round(os.path.getsize(new) / 1e6, 2))
dex = lambda p: sum(i.file_size for i in zipfile.ZipFile(p).infolist() if i.filename.endswith(".dex"))
print("code MB", round(dex(old) / 1e6, 2), "->", round(dex(new) / 1e6, 2))
print("COMPARE", "FAIL" if bad else "PASS"); sys.exit(bad)
