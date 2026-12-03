"""Turns recordings into the app's audio files: app/src/main/assets/audio/<lang>/<key>.mp3

  python3 tools/prepare_audio.py batch RECORDING BATCH [START COUNT]  # a whole batch (or part of it), lines separated by ~2 s of silence
  python3 tools/prepare_audio.py single RECORDING KEY LANG  # one recording of one line
  python3 tools/prepare_audio.py status                     # how many lines of each batch are recorded

Any phone format works (m4a, mp3, ogg, opus, wav, aac). Each line is trimmed, made mono,
loudness-normalised (so all lines sound equally loud) and saved as 64 kbps MP3.
Exit code 2 = the number of lines found does not match the batch (nothing is written)."""
import csv, os, re, subprocess, sys, tempfile

MANIFEST = "design/audio/manifest.tsv"
OUT = "app/src/main/assets/audio"

def rows():
    with open(MANIFEST, encoding="utf-8") as f:
        return list(csv.DictReader(f, delimiter="\t"))

def duration(path):
    r = subprocess.run(["ffprobe", "-v", "error", "-show_entries", "format=duration", "-of", "csv=p=0", path], capture_output=True, text=True)
    return float(r.stdout.strip() or 0)

def speech_segments(path, noise_db, min_sil):
    r = subprocess.run(["ffmpeg", "-hide_banner", "-i", path, "-af", f"silencedetect=noise={noise_db}dB:d={min_sil}", "-f", "null", "-"],
                       capture_output=True, text=True)
    starts = [float(x) for x in re.findall(r"silence_start: ([\d.]+)", r.stderr)]
    ends = [float(x) for x in re.findall(r"silence_end: ([\d.]+)", r.stderr)]
    total = duration(path)
    segs, cur = [], 0.0
    for i, s in enumerate(starts):
        if s - cur > 0.25: segs.append((cur, s))
        cur = ends[i] if i < len(ends) else total
    if total - cur > 0.25: segs.append((cur, total))
    return segs

def find_lines(path, expected):
    """Try a few silence settings until the number of spoken parts equals the batch size."""
    tried = []
    for d in (1.2, 1.0, 0.8, 1.5, 0.6, 2.0):
        for db in (-35, -40, -30, -45, -25):
            segs = speech_segments(path, db, d)
            tried.append(len(segs))
            if len(segs) == expected:
                return segs, None
    return None, sorted(set(tried))

def encode(src, start, end, dst, pad=True):
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    pad_s, pad_e = (max(0, start - 0.08), end + 0.2) if pad else (start, end)
    af = ("silenceremove=start_periods=1:start_threshold=-50dB:start_silence=0.05,"
          "areverse,silenceremove=start_periods=1:start_threshold=-50dB:start_silence=0.08,areverse,"
          "highpass=f=70,loudnorm=I=-16:TP=-1.5:LRA=11,apad=pad_dur=0.12")
    subprocess.run(["ffmpeg", "-hide_banner", "-loglevel", "error", "-y", "-ss", f"{pad_s:.3f}", "-to", f"{pad_e:.3f}", "-i", src,
                    "-af", af, "-ac", "1", "-ar", "44100", "-b:a", "64k", dst], check=True)

def main():
    cmd = sys.argv[1] if len(sys.argv) > 1 else "status"
    rs = rows()
    if cmd == "status":
        done = total = 0
        for b in dict.fromkeys(r["batch"] for r in rs):
            lst = [r for r in rs if r["batch"] == b]
            have = sum(os.path.exists(f'{OUT}/{r["lang"]}/{r["key"]}.mp3') for r in lst)
            done += have; total += len(lst)
            print(f"{b:16} {have:3}/{len(lst)}" + ("  ✔" if have == len(lst) else ""))
        print(f"TOTAL {done}/{total}")
    elif cmd == "single":
        src, key, lang = sys.argv[2:5]
        if not any(r["key"] == key and r["lang"] == lang for r in rs):
            sys.exit(f"unknown key {key} ({lang}) – see {MANIFEST}")
        segs = speech_segments(src, -40, 0.8)
        start, end = (segs[0][0], segs[-1][1]) if segs else (0, duration(src))
        encode(src, start, end, f"{OUT}/{lang}/{key}.mp3")
        print(f"saved {lang}/{key}.mp3 ({end - start:.1f}s)")
    elif cmd == "batch":
        src, batch = sys.argv[2:4]
        lst = [r for r in rs if r["batch"] == batch]
        if not lst:
            sys.exit(f"unknown batch {batch}")
        if len(sys.argv) > 5:  # part of a batch: START COUNT (0-based)
            a0, n = int(sys.argv[4]), int(sys.argv[5])
            lst = lst[a0:a0 + n]
        segs, tried = find_lines(src, len(lst))
        if segs is None:
            print(f"MISMATCH: batch {batch} has {len(lst)} lines, the recording has {tried} parts. Nothing saved.")
            sys.exit(2)
        for r, (a, b) in zip(lst, segs):
            dst = f'{OUT}/{r["lang"]}/{r["key"]}.mp3'
            encode(src, a, b, dst)
            print(f'{r["key"]:22} {b - a:4.1f}s  {r["text"]}')
            if b - a > 12 or b - a < 0.3:
                print(f"   WARNING unusual length for {r['key']}")
    else:
        sys.exit(__doc__)

if __name__ == "__main__":
    main()
