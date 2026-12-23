#!/usr/bin/env python3
"""Generates the mod icon. Run: python3 tools/generate.py"""
import os
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "enchant_splitter")

GOLD = (222, 178, 74, 255)
GOLD_D = (150, 108, 40, 255)


def out(path):
    p = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    return p


def clamp(v):
    return max(0, min(255, int(v)))


def shade(c, f):
    return (clamp(c[0] * f), clamp(c[1] * f), clamp(c[2] * f), c[3] if len(c) > 3 else 255)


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
    icon().save(out("icon.png"))
    print("generated")


if __name__ == "__main__":
    main()
