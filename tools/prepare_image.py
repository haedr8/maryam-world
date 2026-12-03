"""Clean one picture for the Maryam World app.

Usage:
  python3 prepare_image.py INPUT.png OUTPUT.png            # one object per picture
  python3 prepare_image.py SHEET.png OUTDIR --split        # a sheet with several objects -> OUTDIR/part_01.png ...

What it does:
  * keeps existing transparency; otherwise removes a plain light background that touches the edges
    (flood fill from the border, so white inside the object – eyes, teeth, lace – is kept)
  * trims empty space, pads to a square, scales to 512 px (never enlarges more than 2x)
  * prints a warning when the picture is small or the background could not be removed
"""
import sys, os
from PIL import Image, ImageFilter
import numpy as np
from scipy import ndimage as ndi

def remove_background(im, tol=10):
    a = np.asarray(im.convert("RGBA")).copy()
    if (a[..., 3] < 10).mean() > 0.05:        # already transparent enough
        return Image.fromarray(a), "kept existing transparency"
    rgb = a[..., :3].astype(int)
    border = np.concatenate([rgb[0], rgb[-1], rgb[:, 0], rgb[:, -1]])
    bg = np.median(border, axis=0)
    if bg.min() < 200:
        return Image.fromarray(a), "WARNING: background is not light/plain – left as is"
    # only pixels almost exactly the background colour; light fur/wool/teeth are a few steps darker and stay
    close = (np.abs(rgb - bg).max(axis=2) <= tol)
    # a thin light line can still connect the background to a white face: cut such bridges
    close = ndi.binary_opening(close, iterations=2)
    lab, _ = ndi.label(close)
    edge = set(np.unique(np.concatenate([lab[0], lab[-1], lab[:, 0], lab[:, -1]]))) - {0}
    mask = np.isin(lab, list(edge))
    # soft edge: 1px feather
    alpha = np.where(mask, 0, 255).astype(np.uint8)
    alpha = np.asarray(Image.fromarray(alpha).filter(ImageFilter.GaussianBlur(0.8)))
    a[..., 3] = np.minimum(a[..., 3], alpha)
    return Image.fromarray(a), "background removed"

def square(im, size=512):
    bb = im.getbbox()
    if bb: im = im.crop(bb)
    s = max(im.size)
    c = Image.new("RGBA", (s, s), (0, 0, 0, 0)); c.paste(im, ((s - im.width) // 2, (s - im.height) // 2))
    target = min(size, s * 2)
    return c.resize((target, target), Image.LANCZOS), s

def split(im, min_frac=0.004):
    a = np.asarray(im); m = a[..., 3] > 20
    m2 = ndi.binary_closing(m, iterations=6)
    lab, n = ndi.label(m2)
    parts = []
    for i, sl in enumerate(ndi.find_objects(lab), 1):
        if sl is None: continue
        area = (lab[sl] == i).sum()
        if area < min_frac * m.size: continue
        piece = a[sl].copy(); piece[..., 3] = np.where(lab[sl] == i, piece[..., 3], 0)
        parts.append((sl[0].start, sl[1].start, Image.fromarray(piece)))
    # reading order: group into rows by vertical centre, then left→right inside each row
    items = [(p[0] + p[2].height / 2, p[1] + p[2].width / 2, p[2]) for p in parts]
    items.sort(key=lambda t: t[0])
    rows, med = [], (sorted(t[2].height for t in items)[len(items) // 2] if items else 1)
    for t in items:
        if rows and abs(t[0] - rows[-1][-1][0]) < med * 0.5: rows[-1].append(t)
        else: rows.append([t])
    return [t[2] for r in rows for t in sorted(r, key=lambda t: t[1])]

if __name__ == "__main__":
    src, dst = sys.argv[1], sys.argv[2]
    im, note = remove_background(Image.open(src))
    print(note)
    if "--split" in sys.argv:
        os.makedirs(dst, exist_ok=True)
        for k, p in enumerate(split(im), 1):
            out, s = square(p); out.save(f"{dst}/part_{k:02d}.png")
            print(f"part_{k:02d}.png  original {s}px" + ("  WARNING small" if s < 200 else ""))
    else:
        out, s = square(im); out.save(dst)
        print(f"saved {dst}  original {s}px" + ("  WARNING small (<200px) – ask for a bigger picture" if s < 200 else ""))
