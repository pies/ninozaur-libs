#!/usr/bin/env python3
"""Builds the car button icons (media/src/androidMain/res/drawable/ic_car_*.xml).

Every icon fits the same 24-unit box with the same margins, so the buttons look one size in
Android Auto: speed as a dial over the number, louder as a speaker over "+N" ("+0" when off; it and 1.0x grey), clear speech as
three bars, solid as many as the level (outlined ones are off; a dimmed icon would look disabled). Numbers are Roboto Bold outlines (SIL Open Font Licence):

    python3 tools/car_icons.py path/to/Roboto[wdth,wght].ttf [preview.png]

The font: https://github.com/google/fonts/tree/main/ofl/roboto. The preview needs ImageMagick.
"""
import os
import subprocess
import sys

from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.ttLib import TTFont
from fontTools.varLib import instancer

OUT = os.path.join(os.path.dirname(__file__), "..", "media", "src", "androidMain", "res", "drawable")

# Material's volume_up, 24 units
SPEAKER = ("M3,9v6h4l5,5L12,4L7,9L3,9zM16.5,12c0,-1.77 -1.02,-3.29 -2.5,-4.03v8.05c1.48,-0.73 2.5,-2.25 2.5,-4.02z"
           "M14,3.23v2.06c2.89,0.86 5,3.54 5,6.71s-2.11,5.85 -5,6.71v2.06c4.01,-0.91 7,-4.49 7,-8.77s-2.99,-7.86 -7,-8.77z")
# Material's speed, 24 units
DIAL = ("M20.38,8.57l-1.23,1.85a8,8 0,0 1,-0.22 7.58H5.07A8,8 0,0 1,15.58 6.85l1.85,-1.23A10,10 0,0 0,3.35 19a2,2 0,0 0,1.72 1"
        "h13.85a2,2 0,0 0,1.74 -1a10,10 0,0 0,-0.27 -10.44zM10.59,15.41a2,2 0,0 0,2.83 0l5.66,-8.49 -8.49,5.66a2,2 0,0 0,0 2.83z")
GREY = "0.5"  # the neutral state (1.0x, +0): there, but nothing changed
BARS = [(4, 12), (10, 4), (16, 9)]  # x, top of each bar (bottom 20, width 4), as Material's equalizer


class Text:
    def __init__(self, path):
        font = instancer.instantiateVariableFont(TTFont(path), {"wght": 700, "wdth": 100})
        self.glyphs = font.getGlyphSet()
        self.cmap = font.getBestCmap()
        self.upm = font["head"].unitsPerEm

    def width(self, s):
        return sum(self.glyphs[self.cmap[ord(c)]].width for c in s)

    def path(self, s, cap, cx, baseline):
        """[s] with capital/digit height [cap], centred on [cx], sitting on [baseline] (y down)."""
        k = cap / (0.711 * self.upm)  # Roboto's cap height is 0.711 em
        x = cx - self.width(s) * k / 2
        pen = SVGPathPen(self.glyphs)
        for c in s:
            g = self.glyphs[self.cmap[ord(c)]]
            g.draw(TransformPen(pen, (k, 0, 0, -k, x, baseline)))
            x += g.width * k
        return pen.getCommands()


def vector(paths, comment):
    body = "\n".join(
        f'  <path android:fillColor="#FFFFFFFF"{f" android:fillAlpha={chr(34)}{a}{chr(34)}" if a else ""} android:pathData="{d}"/>'
        for d, a in paths)
    return (f"<!-- {comment} Made by tools/car_icons.py. -->\n"
            '<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp"'
            ' android:viewportWidth="24" android:viewportHeight="24">\n' + body + "\n</vector>\n")


def build(font_path):
    t = Text(font_path)
    icons = {}
    # speed: one size for every number (and louder's), the widest ("1.75") fitting 22 units
    speeds = {"0_9": "0.9", "1_0": "1.0", "1_1": "1.1", "1_2": "1.2", "1_3": "1.3", "1_5": "1.5", "1_75": "1.75", "2_0": "2.0"}
    cap = min(9.0, 22 * 0.711 * t.upm / max(t.width(s) for s in speeds.values()))
    for key, s in speeds.items():
        icons[f"ic_car_speed_{key}"] = symbol_over(t, DIAL, s, cap, f"Speed {s}x: the dial over the number.", s == "1.0")
    icons["ic_car_speed_dial"] = vector([(DIAL, None)], "A speed without its own number.")
    # louder: the speaker over "+N" ("+0": off)
    for level, label in enumerate(["+0", "+3", "+6", "+9", "+12"]):
        icons[f"ic_car_louder_{level}"] = symbol_over(t, SPEAKER, label, cap, "Louder: the speaker over how many dB it adds.", level == 0)
    # clear speech: three bars, as many solid as the level, the rest outlined
    for level in range(4):
        icons[f"ic_car_speech_{level}"] = bars(level)
    return icons


def bars(level):
    paths = []
    for i, (x, top) in enumerate(BARS):
        if i < level:
            paths.append(f'  <path android:fillColor="#FFFFFFFF" android:pathData="M{x},20h4V{top}h-4z"/>')
        else:  # the outline inside the bar's box, so solid and outlined bars are the same size
            paths.append(f'  <path android:strokeColor="#FFFFFFFF" android:strokeWidth="1.5" android:strokeLineJoin="round"'
                         f' android:pathData="M{x + 0.75},19.25h2.5V{top + 0.75}h-2.5z"/>')
    return (f"<!-- Clear speech {'off' if level == 0 else f'level {level}'}. Made by tools/car_icons.py. -->\n"
            '<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp"'
            ' android:viewportWidth="24" android:viewportHeight="24">\n' + "\n".join(paths) + "\n</vector>\n")


def symbol_over(t, symbol, label, cap, comment, grey=False):
    # the symbol in the top part (24 -> 14 units, centred), the number below
    k = 14 / 24
    head = (f"<!-- {comment} Made by tools/car_icons.py. -->\n"
            '<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp"'
            ' android:viewportWidth="24" android:viewportHeight="24">\n')
    a = f' android:fillAlpha="{GREY}"' if grey else ""
    top = (f'  <group android:scaleX="{k:.4f}" android:scaleY="{k:.4f}" android:translateX="{12 - 12 * k:.3f}" android:translateY="-0.75">\n'
               f'    <path android:fillColor="#FFFFFFFF"{a} android:pathData="{symbol}"/>\n  </group>\n')
    number = f'  <path android:fillColor="#FFFFFFFF"{a} android:pathData="{t.path(label, cap, 12, 22.5)}"/>\n'
    return head + top + number + "</vector>\n"


def preview(icons, png):
    """The icons in a row on a car-dark background, with Media3's skip icons for scale."""
    import re
    svgs = []
    for name, xml in icons.items():
        s = re.sub(r"<!--.*?-->\n", "", xml)
        s = s.replace('<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">',
                      '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="96" height="96">').replace("</vector>", "</svg>")
        s = re.sub(r'<group android:scaleX="([^"]+)" android:scaleY="[^"]+" android:translateX="([^"]+)" android:translateY="([^"]+)">',
                   r'<g transform="translate(\2,\3) scale(\1)">', s).replace("</group>", "</g>")
        s = s.replace('android:strokeColor="#FFFFFFFF"', 'fill="none" stroke="white"').replace("android:strokeWidth", "stroke-width").replace("android:strokeLineJoin", "stroke-linejoin").replace('android:fillColor="#FFFFFFFF"', 'fill="white"').replace("android:fillAlpha", "fill-opacity").replace("android:pathData", "d")
        svgs.append((name, s))
    tmp = os.path.dirname(os.path.abspath(png))
    files = []
    for name, s in svgs:
        f = os.path.join(tmp, name + ".svg")
        open(f, "w").write(s)
        files.append(f)
    subprocess.run(["montage", "-background", "#202124", "-fill", "white", "-label", "%t", *files,
                    "-tile", "x2", "-geometry", "96x96+16+12", png], check=True)


if __name__ == "__main__":
    icons = build(sys.argv[1])
    for name, xml in icons.items():
        open(os.path.join(OUT, name + ".xml"), "w").write(xml)
    if len(sys.argv) > 2:
        preview(icons, sys.argv[2])
    print(f"wrote {len(icons)} icons")
