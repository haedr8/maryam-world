"""Renders content pictures (Noto Color Emoji, OFL) into app/src/main/res/drawable-nodpi as WebP.
Run: python3 tools/render_images.py   (needs Pillow + NotoColorEmoji.ttf)"""
import os, sys
from PIL import Image, ImageDraw, ImageFont
FONT = os.environ.get("EMOJI_FONT", "/usr/share/fonts/truetype/noto/NotoColorEmoji.ttf")
OUT = "app/src/main/res/drawable-nodpi"
f = ImageFont.truetype(FONT, 109)

def glyph(e):
    im = Image.new("RGBA", (200 * max(1, len(e)), 160), (0, 0, 0, 0))
    ImageDraw.Draw(im).text((10, 10), e, font=f, embedded_color=True)
    bb = im.getbbox()
    if bb is None:
        sys.exit(f"cannot render {e!r}")
    return im.crop(bb)

def square(im, size):
    s = max(im.size); c = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    c.paste(im, ((s - im.width) // 2, (s - im.height) // 2)); return c.resize((size, size), Image.LANCZOS)

CUSTOM = "design/content-images"

def custom(k):
    """A picture made by the owner (AI or drawn) always wins over the emoji."""
    p = f"{CUSTOM}/{k}.png"
    return Image.open(p).convert("RGBA") if os.path.exists(p) else None

for line in open("tools/images.tsv", encoding="utf-8"):
    k, e = line.rstrip("\n").split("\t")
    im = custom(k)
    if im is not None:
        bb = im.getbbox(); im = im.crop(bb) if bb else im
        square(im, 384).save(f"{OUT}/e_{k}.webp", "WEBP", quality=88, method=6)
    else:
        square(glyph(e), 192).save(f"{OUT}/e_{k}.webp", "WEBP", quality=88, method=6)

for line in open("tools/scenes.tsv", encoding="utf-8"):
    k, e = line.rstrip("\n").split("\t")
    c = custom(k)
    if c is not None:
        c.thumbnail((960, 440)); c.save(f"{OUT}/s_{k}.webp", "WEBP", quality=86, method=6); continue
    im = glyph(e)
    w, h = 480, 220
    r = min((w - 20) / im.width, (h - 20) / im.height); im = im.resize((int(im.width * r), int(im.height * r)), Image.LANCZOS)
    c = Image.new("RGBA", (w, h), (0, 0, 0, 0)); c.paste(im, ((w - im.width) // 2, (h - im.height) // 2))
    c.save(f"{OUT}/s_{k}.webp", "WEBP", quality=88, method=6)
print("ok")
