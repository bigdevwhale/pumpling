"""Cuts the Codex sheets in art/sheets into app drawables.

    python tools/cut.py

Pets (3×2): pet_<id>_<0..5>.webp – baby, teen, adult, signature move, cheer, asleep.
Items (4×4): item_<id>.webp. Eggs (5×4): egg_<species>.webp. Gym: gym_bg.webp, home_bg.webp, street_bg.webp.
The magenta background is keyed out; each frame is cropped to its creature.
"""
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
SHEETS = ROOT / "art" / "sheets"
OUT = ROOT / "app" / "src" / "main" / "res" / "drawable-nodpi"

PETS = ["bull", "otter", "lynx", "octopus", "crab", "hedgehog", "kangaroo", "hummingbird", "turtle", "sloth",
        "squirrel", "gorilla", "ant", "crane", "mole", "owl", "hamster", "phoenix", "mammoth", "dragon",
        "cat", "fox", "penguin"]
# the first 20 eggs are in eggs.png, the pets of the places (#21) in eggs_place.png
PLACE_PETS = ["cat", "fox", "penguin"]
ITEMS = ["rack", "treadmill", "rower", "bag", "plant", "poster", "boombox", "lights",
         "trophies", "mirror", "kettle", "mat", "cooler", "fan", "neon", "bench"]
MAX = 320


def key(im):
    """Keys out the magenta background: what joins the sheet's edge, and enclosed pockets of the background's own
    colour (between legs, inside a wheel). Purple things on the creature – a headband, dumbbells, an octopus – stay
    (#45): they are magenta-ish too, but walled in by the outline and not the background's colour."""
    from collections import deque
    im = im.convert("RGBA")
    px = im.load()
    w, h = im.size

    def mag(p):
        return min(p[0], p[2]) - p[1]

    corners = [px[0, 0], px[w - 1, 0], px[0, h - 1], px[w - 1, h - 1]]
    bg = tuple(sorted(c[i] for c in corners)[1] for i in range(3))
    bgm = bytearray(w * h)

    def far(p):  # a purple thing touching the edge (a yoga mat) is not the background
        return abs(p[0] - bg[0]) + abs(p[1] - bg[1]) + abs(p[2] - bg[2]) > 200

    q = deque((x, y) for x in range(w) for y in (0, h - 1))
    q.extend((x, y) for y in range(h) for x in (0, w - 1))
    while q:
        x, y = q.popleft()
        if x < 0 or y < 0 or x >= w or y >= h or bgm[y * w + x] or mag(px[x, y]) <= 40 or far(px[x, y]):
            continue
        bgm[y * w + x] = 1
        q.extend(((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)))
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            near_bg = abs(r - bg[0]) + abs(g - bg[1]) + abs(b - bg[2]) < 90
            if not bgm[y * w + x] and not near_bg:
                continue
            m = min(r, b) - g  # how magenta
            if m > 90:
                px[x, y] = (0, 0, 0, 0)
            elif m > 40:
                # a fringe: pull the pink out and fade it
                k = (m - 40) / 50
                px[x, y] = (int(r - (r - g) * k), g, int(b - (b - g) * k), int(255 * (1 - k)))
    # the pink rim of an enclosed pocket (inside a fan's grille): what touches a keyed pixel fades like a fringe
    for _ in range(2):
        rim = []
        for y in range(1, h - 1):
            for x in range(1, w - 1):
                r, g, b, a = px[x, y]
                if a < 255 or min(r, b) - g <= 40:
                    continue
                if any(px[x + dx, y + dy][3] == 0 for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    rim.append((x, y))
        for x, y in rim:
            r, g, b, a = px[x, y]
            m = min(r, b) - g
            k = min(1.0, (m - 40) / 50)
            px[x, y] = (int(r - (r - g) * k), g, int(b - (b - g) * k), int(255 * (1 - k)))
    return im


def frames(sheet, cols, rows):
    im = key(Image.open(sheet))
    w, h = im.size
    cw, ch = w / cols, h / rows
    out = []
    for j in range(rows):
        for i in range(cols):
            cell = im.crop((int(i * cw), int(j * ch), int((i + 1) * cw), int((j + 1) * ch)))
            box = cell.getchannel("A").point(lambda v: 255 if v > 30 else 0).getbbox()
            cell = cell.crop(box) if box else cell
            s = MAX / max(cell.size)
            if s < 1:
                cell = cell.resize((max(1, round(cell.width * s)), max(1, round(cell.height * s))), Image.LANCZOS)
            out.append(cell)
    return out


def save(im, name):
    im.save(OUT / f"{name}.webp", "WEBP", quality=90, method=6)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for p in PETS:
        f = SHEETS / f"{p}.png"
        if not f.exists():
            print("missing", p)
            continue
        for n, fr in enumerate(frames(f, 3, 2)):
            save(fr, f"pet_{p}_{n}")
        print("pet", p)
    if (SHEETS / "items.png").exists():
        for name, fr in zip(ITEMS, frames(SHEETS / "items.png", 4, 4)):
            save(fr, f"item_{name}")
        print("items")
    if (SHEETS / "eggs.png").exists():
        for name, fr in zip(PETS, frames(SHEETS / "eggs.png", 5, 4)):
            save(fr, f"egg_{name}")
        print("eggs")
    if (SHEETS / "gym.png").exists():
        g = Image.open(SHEETS / "gym.png").convert("RGB")
        g = g.resize((960, round(960 * g.height / g.width)), Image.LANCZOS)
        g.save(OUT / "gym_bg.webp", "WEBP", quality=88, method=6)
        print("gym")
    if (SHEETS / "eggs_place.png").exists():
        for name, fr in zip(PLACE_PETS, frames(SHEETS / "eggs_place.png", 3, 1)):
            save(fr, f"egg_{name}")
        print("eggs_place")
    for place in ("home", "street", "group"):   # the other places a workout can be (#13, #21)
        if (SHEETS / f"{place}.png").exists():
            g = Image.open(SHEETS / f"{place}.png").convert("RGB")
            g = g.resize((960, round(960 * g.height / g.width)), Image.LANCZOS)
            g.save(OUT / f"{place}_bg.webp", "WEBP", quality=88, method=6)
            print(place)
    for sheet in sorted(SHEETS.glob("scene_*.png")):   # the looks bought for the places (#30)
        g = Image.open(sheet).convert("RGB")
        g = g.resize((960, round(960 * g.height / g.width)), Image.LANCZOS)
        g.save(OUT / f"{sheet.stem}.webp", "WEBP", quality=88, method=6)
        print(sheet.stem)
    exercises()


def exercises():
    """art/ex/sheet_NN.png (3×3) → ex_<id>.webp, ids from art/ex/sheets.json."""
    import json
    d = ROOT / "art" / "ex"
    if not (d / "sheets.json").exists():
        return
    for n, ids in enumerate(json.loads((d / "sheets.json").read_text(encoding="utf-8"))):
        f = d / f"sheet_{n:02d}.png"
        if not f.exists():
            continue
        for i, fr in zip(ids, frames(f, 3, 3)):
            fr.thumbnail((256, 256), Image.LANCZOS)
            fr.save(OUT / f"ex_{i}.webp", "WEBP", quality=88, method=6)
    print("exercises")


if __name__ == "__main__":
    main()
