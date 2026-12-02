#!/usr/bin/env python3
"""Generates every PNG in src/main/resources (2x resolution art). Run: python3 tools/generate.py"""
import math
import os
import random
from PIL import Image, ImageDraw, ImageFilter

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "enchant_splitter")


def out(path):
    p = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    return p


def clamp(v):
    return max(0, min(255, int(v)))


def shade(c, f):
    return (clamp(c[0] * f), clamp(c[1] * f), clamp(c[2] * f), c[3] if len(c) > 3 else 255)


def noisy(img, rng, amount, grain=1):
    px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            n = 1 + rng.uniform(-amount, amount)
            px[x, y] = (clamp(r * n), clamp(g * n), clamp(b * n), a)


# ---------------------------------------------------------------- block textures (32x32)
GOLD = (222, 178, 74, 255)
GOLD_D = (150, 108, 40, 255)
GOLD_L = (255, 230, 140, 255)


def tex_base():
    rng = random.Random(11)
    img = Image.new("RGBA", (32, 32), (58, 52, 78, 255))
    d = ImageDraw.Draw(img)
    # stone blocks: faint mortar lines
    for y in range(32):
        for x in range(32):
            v = 1 + 0.10 * math.sin(x * 0.9) * math.sin(y * 0.7)
            img.putpixel((x, y), shade((58, 52, 78, 255), v))
    noisy(img, rng, 0.10)
    d.line([(0, 15), (31, 15)], fill=(36, 32, 52, 255))
    d.line([(16, 0), (16, 15)], fill=(36, 32, 52, 255))
    d.line([(8, 16), (8, 31)], fill=(36, 32, 52, 255))
    d.line([(24, 16), (24, 31)], fill=(36, 32, 52, 255))
    # gold trim: top (rows 0-1) and bottom (rows 30-31) of the sheet
    for x in range(32):
        img.putpixel((x, 0), GOLD_L)
        img.putpixel((x, 1), GOLD)
        img.putpixel((x, 2), GOLD_D)
        img.putpixel((x, 31), GOLD_D)
        img.putpixel((x, 30), GOLD)
        img.putpixel((x, 29), GOLD_L if x % 4 < 2 else GOLD)
    return img


def tex_top():
    rng = random.Random(12)
    img = Image.new("RGBA", (32, 32), (84, 48, 128, 255))
    px = img.load()
    for y in range(32):
        for x in range(32):
            dx, dy = x - 15.5, y - 15.5
            glow = 1 + 0.18 * math.exp(-(dx * dx + dy * dy) / 120.0)
            px[x, y] = shade((84, 48, 128, 255), glow)
    noisy(img, rng, 0.07)
    d = ImageDraw.Draw(img)
    # gold border and inner thin line
    d.rectangle([0, 0, 31, 31], outline=GOLD_D)
    d.rectangle([1, 1, 30, 30], outline=GOLD)
    d.rectangle([3, 3, 28, 28], outline=shade(GOLD, 0.55))
    for cx, cy in [(5, 5), (26, 5), (5, 26), (26, 26)]:
        d.rectangle([cx - 1, cy - 1, cx + 1, cy + 1], fill=GOLD_L)
        d.point((cx, cy), fill=GOLD_D)
    # engraved split rune: a diamond cut down the middle
    for i in range(8):
        d.point((15 - i // 2, 10 + i), fill=shade(GOLD, 0.8))
        d.point((16 + i // 2, 10 + i), fill=shade(GOLD, 0.8))
    return img


def tex_cover():
    rng = random.Random(13)
    img = Image.new("RGBA", (32, 32), (122, 34, 66, 255))
    noisy(img, rng, 0.10)
    px = img.load()
    for y in range(32):  # leather grain
        for x in range(32):
            if (x * 7 + y * 13) % 11 == 0:
                px[x, y] = shade(px[x, y], 0.88)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=shade((122, 34, 66, 255), 0.6))
    d.rectangle([2, 2, 29, 29], outline=GOLD)
    d.rectangle([3, 3, 28, 28], outline=shade(GOLD, 0.6))
    return img


def tex_pages():
    rng = random.Random(14)
    img = Image.new("RGBA", (32, 32), (238, 226, 190, 255))
    noisy(img, rng, 0.05)
    d = ImageDraw.Draw(img)
    for y in range(4, 30, 4):  # lines of text
        x1 = 28 - (y * 5) % 9
        d.line([(4, y), (x1, y)], fill=(150, 126, 92, 255))
    d.rectangle([0, 0, 31, 31], outline=(196, 178, 140, 255))
    return img


# ---------------------------------------------------------------- GUI (2x), drawn on a 512x512 sheet
S = 2


def gui():
    img = Image.new("RGBA", (512, 512), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rng = random.Random(5)

    def rect(x, y, w, h, c):
        d.rectangle([x * S, y * S, (x + w) * S - 1, (y + h) * S - 1], fill=c)

    W, H = 176, 166
    # panel
    rect(0, 0, W, H, (198, 198, 198, 255))
    rect(0, 0, W, 1, (255, 255, 255, 255))
    rect(0, 0, 1, H, (255, 255, 255, 255))
    rect(0, H - 1, W, 1, (85, 85, 85, 255))
    rect(W - 1, 0, 1, H, (85, 85, 85, 255))
    for (cx, cy) in [(0, 0), (W - 1, 0), (0, H - 1), (W - 1, H - 1)]:
        rect(cx, cy, 1, 1, (0, 0, 0, 0))
    # fine 2x bevel detail
    d.rectangle([2, 2, W * S - 3, 2], fill=(236, 236, 236, 255))
    d.rectangle([2, H * S - 3, W * S - 3, H * S - 3], fill=(120, 120, 120, 255))

    def inset(x, y, w, h, fill):
        rect(x, y, w, h, (55, 55, 55, 255))
        rect(x + 1, y + 1, w - 1, h - 1, (255, 255, 255, 255))
        rect(x + 1, y + 1, w - 2, h - 2, fill)

    def slot(x, y):  # (x, y) is the item position; frame is 1px larger
        inset(x - 1, y - 1, 18, 18, (139, 139, 139, 255))

    for row in range(3):
        for col in range(9):
            slot(8 + col * 18, 84 + row * 18)
    for col in range(9):
        slot(8 + col * 18, 142)

    slot(12, 22)
    slot(12, 50)
    # result slot: bigger frame with gold accent
    inset(147, 32, 24, 24, (139, 139, 139, 255))
    d.rectangle([148 * S, 33 * S, 170 * S - 1, 55 * S - 1], outline=(214, 170, 70, 255))
    slot(150, 35)

    # enchantment list panel (dark inset) with row separators
    px0, py0, pw, ph = 33, 16, 99, 54
    rect(px0, py0, pw, ph, (85, 85, 85, 255))
    rect(px0, py0, pw - 1, ph - 1, (28, 25, 38, 255))
    rect(px0 + 1, py0 + 1, pw - 2, ph - 2, (255, 255, 255, 0))
    inner = Image.new("RGBA", ((pw - 2) * S, (ph - 2) * S))
    ip = inner.load()
    for y in range(inner.size[1]):
        for x in range(inner.size[0]):
            g = 1 - 0.25 * y / inner.size[1]
            n = 1 + rng.uniform(-0.04, 0.04)
            ip[x, y] = (clamp(30 * g * n), clamp(27 * g * n), clamp(42 * g * n), 255)
    img.paste(inner, ((px0 + 1) * S, (py0 + 1) * S))
    # darker top/left edge for depth
    rect(px0, py0, pw - 1, 1, (16, 14, 22, 255))
    rect(px0, py0, 1, ph - 1, (16, 14, 22, 255))
    for r in range(1, 4):
        rect(34, 17 + r * 13 - 1, 97, 1, (44, 40, 60, 255))

    # scroll track
    rect(135, 16, 7, 54, (85, 85, 85, 255))
    rect(135, 16, 6, 53, (28, 25, 38, 255))
    rect(136, 17, 5, 51, (36, 32, 50, 255))

    # arrow from list towards the result
    for i in range(5):
        rect(142 + i, 41 - 2 + (i // 3), 1, 5 - 2 * (i // 3) if i < 3 else 3 - (i - 3) * 2, (112, 104, 140, 255))

    # ghost icons in empty input slots
    def ghost_book(x, y, enchanted):
        cover = (150, 120, 168, 255) if enchanted else (170, 150, 120, 255)
        page = (190, 182, 170, 255)
        rect(x + 2, y + 2, 12, 12, cover)
        rect(x + 3, y + 3, 5, 10, page)
        rect(x + 8, y + 3, 5, 10, page)
        rect(x + 7, y + 2, 2, 12, shade(cover, 0.8))
        if enchanted:
            rect(x + 12, y, 1, 3, (214, 170, 255, 255))
            rect(x + 11, y + 1, 3, 1, (214, 170, 255, 255))
    ghost_book(12, 22, True)
    ghost_book(12, 50, False)
    # translucent veil so ghosts read as placeholders
    veil = Image.new("RGBA", (512, 512), (0, 0, 0, 0))
    vd = ImageDraw.Draw(veil)
    for (x, y) in [(12, 22), (12, 50)]:
        vd.rectangle([x * S, y * S, (x + 16) * S - 1, (y + 16) * S - 1], fill=(139, 139, 139, 150))
    img = Image.alpha_composite(img, veil)
    return img


def icon():
    img = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([6, 6, 121, 121], radius=14, fill=(40, 30, 64, 255), outline=GOLD, width=4)
    # two books side by side with a glowing split line
    for i, (x, col) in enumerate([(18, (122, 34, 66, 255)), (68, (84, 48, 160, 255))]):
        d.rectangle([x, 30, x + 42, 98], fill=col, outline=GOLD_D, width=2)
        d.rectangle([x + 7, 38, x + 35, 44], fill=GOLD)
        d.rectangle([x + 7, 52, x + 35, 56], fill=shade(GOLD, 0.7))
        d.rectangle([x + 7, 62, x + 28, 66], fill=shade(GOLD, 0.7))
    for yy in range(22, 108):
        a = int(200 * (1 - abs(yy - 64) / 46))
        d.line([(64, yy), (64, yy)], fill=(255, 240, 170, max(a, 0)))
    d.rectangle([62, 22, 65, 106], fill=(255, 240, 170, 160))
    return img


def main():
    tex_base().save(out("textures/block/splitter_base.png"))
    tex_top().save(out("textures/block/splitter_top.png"))
    tex_cover().save(out("textures/block/splitter_cover.png"))
    tex_pages().save(out("textures/block/splitter_pages.png"))
    gui().save(out("textures/gui/container/enchantment_splitter.png"))
    icon().save(out("icon.png"))
    print("generated")


if __name__ == "__main__":
    main()
