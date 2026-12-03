"""Makes the short game sounds in app/src/main/res/raw/sfx_*.ogg from code (no outside sounds, no licence needed).
Run from the repo root: python3 tools/make_sfx.py   (needs numpy and ffmpeg)"""
import os, subprocess, tempfile, wave
import numpy as np

SR = 44100
OUT = "app/src/main/res/raw"


def bell(f, d, amp=1.0, decay=6.0):
    t = np.arange(int(SR * d)) / SR
    s = (np.sin(2 * np.pi * f * t) + 0.35 * np.sin(2 * np.pi * 2 * f * t) + 0.12 * np.sin(2 * np.pi * 3.01 * f * t)) * np.exp(-decay * t)
    return amp * s * np.minimum(1, t / 0.004)


def place(buf, s, at):
    i = int(at * SR)
    buf[i:i + len(s)] += s[:len(buf) - i]
    return buf


def save(name, x, vol=0.6):
    x = x / np.max(np.abs(x)) * vol
    n = int(0.01 * SR)
    x[-n:] *= np.linspace(1, 0, n)
    with tempfile.TemporaryDirectory() as d:
        wav = os.path.join(d, name + ".wav")
        w = wave.open(wav, "w"); w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes((x * 32767).astype(np.int16).tobytes()); w.close()
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", wav, "-c:a", "libvorbis", "-q:a", "4", f"{OUT}/{name}.ogg"], check=True)


# right answer: two quick bells going up
b = np.zeros(int(SR * 0.7)); place(b, bell(1046.5, 0.6, 0.8, 7), 0); place(b, bell(1568, 0.6, 1, 6), 0.09); save("sfx_correct", b, 0.55)
# wrong answer: a soft, low, friendly "boop" going down
t = np.arange(int(SR * 0.38)) / SR; ph = 2 * np.pi * np.cumsum(np.linspace(330, 220, len(t))) / SR
save("sfx_wrong", np.sin(ph) * np.sin(np.pi * t / t[-1]) ** 1.5 * (1 + 0.15 * np.sin(2 * np.pi * 18 * t)), 0.35)
# lesson finished: arpeggio + chord + sparkles
b = np.zeros(int(SR * 1.6))
for i, fq in enumerate([523.25, 659.25, 783.99, 1046.5]): place(b, bell(fq, 1.0, 0.8, 4), i * 0.11)
for fq in [1046.5, 1318.5, 1568]: place(b, bell(fq, 1.1, 0.5, 3), 0.5)
rng = np.random.default_rng(3)
for k in range(10): place(b, bell(rng.uniform(2000, 3200), 0.25, 0.15, 14), 0.55 + k * 0.08)
save("sfx_win", b, 0.6)
# card flip: soft swish
n = int(SR * 0.16); noise = np.random.default_rng(1).standard_normal(n)
sw = np.convolve(noise, np.ones(25) / 25, "same") - np.convolve(noise, np.ones(200) / 200, "same")
save("sfx_flip", sw * np.sin(np.pi * np.arange(n) / n) ** 2, 0.3)
# button tap: bubble pop
t = np.arange(int(SR * 0.09)) / SR; ph = 2 * np.pi * np.cumsum(np.linspace(500, 1100, len(t))) / SR
save("sfx_tap", np.sin(ph) * np.exp(-30 * t) * np.minimum(1, t / 0.003), 0.3)
# star: sparkle going up
b = np.zeros(int(SR * 0.8))
for i, fq in enumerate([1568, 1976, 2349, 2637, 3136]): place(b, bell(fq, 0.4, 0.6, 9), i * 0.06)
save("sfx_star", b, 0.4)
