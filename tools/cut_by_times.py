"""Cut one long recording into its lines using rough per-line times (from a transcription with word timings).

Usage: python3 tools/cut_by_times.py RECORDING LANG KEYS.json TIMES.json   (LANG = ar or en)
  KEYS.json  : ["key1", "key2", ...] in the order spoken (many keys exist in both languages, so LANG is required)
  TIMES.json : [[start_ms, end_ms], ...] one pair per line, same order

Each cut is placed in the quietest 20 ms point between the end of one line and the start of the next,
so short timing errors in the transcription do not clip words. Output goes through prepare_audio.encode
(trim silence, loudness, mono MP3) into app/src/main/assets/audio/<lang>/<key>.mp3.
"""
import json, subprocess, sys, os
import numpy as np
sys.path.insert(0, os.path.dirname(__file__))
import prepare_audio as P

def rms_track(path, sr=16000, hop=0.01):
    raw = subprocess.run(["ffmpeg", "-v", "error", "-i", path, "-ac", "1", "-ar", str(sr), "-f", "s16le", "-"], capture_output=True).stdout
    x = np.frombuffer(raw, dtype=np.int16).astype(np.float32) / 32768
    n = int(sr * hop)
    frames = x[: len(x) // n * n].reshape(-1, n)
    return np.sqrt((frames ** 2).mean(axis=1) + 1e-12), len(x) / sr

def main():
    src, lang, keys, times = sys.argv[1], sys.argv[2], json.load(open(sys.argv[3])), json.load(open(sys.argv[4]))
    assert lang in ("ar", "en") and len(keys) == len(times), (lang, len(keys), len(times))
    known = {(r["lang"], r["key"]) for r in P.rows()}
    missing = [k for k in keys if (lang, k) not in known]
    assert not missing, f"not in the manifest for {lang}: {missing}"
    rms, total = rms_track(src)
    def quietest(a, b):  # seconds -> seconds
        i, j = max(0, int(a * 100)), min(len(rms), int(b * 100))
        if j <= i + 1: return (a + b) / 2
        w = np.convolve(rms[i:j], np.ones(3) / 3, mode="same")
        return (i + int(np.argmin(w))) / 100
    cuts = [max(0.0, times[0][0] / 1000 - 0.2)]
    for (s0, e0), (s1, e1) in zip(times, times[1:]):
        a, b = e0 / 1000, s1 / 1000
        # the quiet spot just after the line ends, not halfway into a long pause
        cuts.append(quietest(a - 0.05, min(b + 0.05, max(a + 0.4, (a + b) / 2))))
    cuts.append(min(total, times[-1][1] / 1000 + 0.6))
    for k, key in enumerate(keys):
        dst = f"app/src/main/assets/audio/{lang}/{key}.mp3"
        start = max(cuts[k], times[k][0] / 1000 - 0.15)  # no long silence before the first word
        P.encode(src, start, cuts[k + 1], dst, pad=False)
        print(f"{key:28s} {start:7.2f}-{cuts[k+1]:7.2f}  {P.duration(dst):.2f}s")

if __name__ == "__main__":
    main()
