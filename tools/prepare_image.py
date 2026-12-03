"""Clean one picture for the Maryam World app.

Usage:
  python3 prepare_image.py INPUT.png OUTPUT.png            # one object per picture
  python3 prepare_image.py SHEET.png OUTDIR --split        # a sheet with several objects -> OUTDIR/part_01.png ...

What it does:
  * keeps existing transparency; otherwise removes a plain light background that touches the edges
    (flood fill from the border, so white inside the object – eyes, teeth, lace – is kept)
  * removes small stray bits (e.g. a neighbour's corner cut by a grid)
  * --holes: also clear large closed gaps of background (between cherry stems); check white objects
  * --tol N: how far from the background colour still counts as background (default 10;
    ~24 also removes the very light floor shadow – check white objects afterwards)
  * trims empty space, pads to a square, scales to 512 px (never enlarges more than 2x)
  * prints a warning when the picture is small or the background could not be removed
"""
import sys, os
from PIL import Image, ImageFilter
import numpy as np
from scipy import ndimage as ndi

def remove_background(im, tol=10, fill_holes=False):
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
    # --holes: large closed gaps of pure background inside the outline (between cherry stems, handles).
    # Off by default: it also eats big white parts of an object (a cloud, a cap).
    sizes = ndi.sum(close, lab, range(1, lab.max() + 1))
    for i, sz in enumerate(sizes, 1):
        if fill_holes and i not in edge and sz > 0.012 * close.size and (np.abs(rgb[lab == i] - bg).max(axis=1) <= 4).mean() > 0.9:
            mask |= lab == i
    # soft edge: 1px feather
    alpha = np.where(mask, 0, 255).astype(np.uint8)
    alpha = np.asarray(Image.fromarray(alpha).filter(ImageFilter.GaussianBlur(0.8)))
    a[..., 3] = np.minimum(a[..., 3], alpha)
    return Image.fromarray(a), "background removed"

def drop_crumbs(im, frac=0.015, edge_frac=0.0):
    """Remove small stray bits (pieces of a neighbour cut by a grid, specks, faint shadows) that are not
    part of the main object. A mark inside the object's outline (a pupil, a button) is always kept.
    edge_frac > 0 (grid cells): anything touching the picture's edge that is not the main object goes,
    up to edge_frac of the main object's size."""
    a = np.asarray(im.convert("RGBA")).copy()
    rgb = a[..., :3].astype(int)
    light_grey = (rgb.min(axis=2) > 200) & (rgb.max(axis=2) - rgb.min(axis=2) < 16)
    vis = a[..., 3] > 20
    solid = vis & ~light_grey
    lab, n = ndi.label(ndi.binary_dilation(vis, iterations=2))
    if n <= 1: return im
    sizes = ndi.sum(solid, lab, range(1, n + 1))
    main = int(np.argmax(sizes)) + 1
    boxes = ndi.find_objects(lab); big = boxes[main - 1]
    edge = set(np.unique(np.concatenate([lab[0], lab[-1], lab[:, 0], lab[:, -1]]))) - {0}
    def outside(sl): return sl[0].stop <= big[0].start or sl[0].start >= big[0].stop or sl[1].stop <= big[1].start or sl[1].start >= big[1].stop
    drop = []
    for i in range(1, n + 1):
        if i == main: continue
        s_ = sizes[i - 1]
        if edge_frac and i in edge and s_ < edge_frac * sizes[main - 1]: drop.append(i)
        elif s_ < frac * sizes[main - 1] and outside(boxes[i - 1]): drop.append(i)
    if not drop: return im
    a[..., 3][np.isin(lab, drop)] = 0
    return Image.fromarray(a)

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
    tol = int(sys.argv[sys.argv.index("--tol") + 1]) if "--tol" in sys.argv else 10
    im, note = remove_background(Image.open(src), tol, "--holes" in sys.argv)
    print(note)
    if "--split" in sys.argv:
        os.makedirs(dst, exist_ok=True)
        for k, p in enumerate(split(im), 1):
            out, s = square(drop_crumbs(p)); out.save(f"{dst}/part_{k:02d}.png")
            print(f"part_{k:02d}.png  original {s}px" + ("  WARNING small" if s < 200 else ""))
    else:
        out, s = square(drop_crumbs(im, edge_frac=0.15) if note != "kept existing transparency" else im); out.save(dst)
        print(f"saved {dst}  original {s}px" + ("  WARNING small (<200px) – ask for a bigger picture" if s < 200 else ""))
