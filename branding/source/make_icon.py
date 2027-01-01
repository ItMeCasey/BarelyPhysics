"""The Barely Physics icon in the Arc series look: a tumbling casing with a trail of sparks on the night tile.
Run from the repository root: python branding/source/make_icon.py"""
import base64
import io
import math
import random
from pathlib import Path

from PIL import Image, ImageChops, ImageFilter

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "branding" / "icon"
MATERIALS = {"metal": (66, 70, 84), "trim": (118, 124, 138), "dark": (40, 42, 52), "copper": (196, 108, 62),
             "gold": (222, 170, 52), "cyan": (74, 220, 236), "leather": (78, 52, 40)}
GLOW = {"cyan"}
PPU = 6
LIGHT = (-0.35, 0.75, 0.56)
FACES = {"north": ((1, 1, 0), (0, 1, 0), (1, 0, 0)), "south": ((0, 1, 1), (1, 1, 1), (0, 0, 1)),
         "west": ((0, 1, 0), (0, 1, 1), (0, 0, 0)), "east": ((1, 1, 1), (1, 1, 0), (1, 0, 1)),
         "up": ((0, 1, 0), (1, 1, 0), (0, 1, 1)), "down": ((0, 0, 1), (1, 0, 1), (0, 0, 0))}


def patch(material, w, h):
    """One face: base color with grain, light top and left, dark bottom and right, dark outline."""
    rng = random.Random(f"{material}{w}x{h}")
    base = MATERIALS[material]
    img = Image.new("RGB", (w, h))
    for y in range(h):
        for x in range(w):
            k = rng.randint(-5, 5)
            if material in GLOW:
                edge = min(x, y, w - 1 - x, h - 1 - y)
                k += min(edge, 5) * 14 - 30
            elif x in (0, w - 1) or y in (0, h - 1):
                k -= 30
            elif x == 1 or y == 1:
                k += 28
            elif x == w - 2 or y == h - 2:
                k -= 14
            img.putpixel((x, y), tuple(max(0, min(255, c + k)) for c in base))
    return img


def turn(p, axis, degrees):
    c, s = math.cos(math.radians(degrees)), math.sin(math.radians(degrees))
    q = list(p)
    i, j = [(1, 2), (2, 0), (0, 1)][axis]
    q[i], q[j] = c * p[i] - s * p[j], s * p[i] + c * p[j]
    return q


class Group:
    """Boxes that tumble together: spun about their own center (x, y, z degrees), then moved into place."""

    def __init__(self, at=(0, 0, 0), spin=(0, 0, 0)):
        self.at, self.spin, self.boxes = at, spin, []

    def box(self, a, b, material):
        self.boxes.append((a, b, material))

    def place(self, p):
        for axis in range(3):
            p = turn(p, axis, self.spin[axis])
        return [p[k] + self.at[k] for k in range(3)]


def render(groups, size=1024, view=(30, 45)):
    quads = []
    for g in groups:
        for a, b, material in g.boxes:
            for name, corners in FACES.items():
                tl, tr, bl = [turn(turn(g.place([(a, b)[c[k]][k] for k in range(3)]), 1, view[1]), 0, view[0]) for c in corners]
                across, down = [tr[k] - tl[k] for k in range(3)], [bl[k] - tl[k] for k in range(3)]
                n = [down[1] * across[2] - down[2] * across[1], down[2] * across[0] - down[0] * across[2],
                     down[0] * across[1] - down[1] * across[0]]
                length = math.sqrt(sum(v * v for v in n)) or 1
                n = [v / length for v in n]
                if n[2] <= 1e-6:
                    continue
                shade = 1.0 if material in GLOW else 0.6 + 0.55 * max(0, sum(n[k] * LIGHT[k] for k in range(3)))
                w, h = (max(3, round(PPU * math.dist(tl, p))) for p in (tr, bl))
                quads.append((tl, across, down, patch(material, w, h), shade))
    xs = [q[0][0] + i * q[1][0] + j * q[2][0] for q in quads for i in (0, 1) for j in (0, 1)]
    ys = [q[0][1] + i * q[1][1] + j * q[2][1] for q in quads for i in (0, 1) for j in (0, 1)]
    scale = size / max(max(xs) - min(xs), max(ys) - min(ys))
    left, top = size / 2 - scale * (max(xs) + min(xs)) / 2, size / 2 + scale * (max(ys) + min(ys)) / 2
    image = Image.new("RGBA", (size, size))
    out = image.load()
    depth = [[-1e9] * size for _ in range(size)]
    for tl, across, down, tex, shade in quads:
        ox, oy = left + scale * tl[0], top - scale * tl[1]
        ax, ay, bx, by = scale * across[0], -scale * across[1], scale * down[0], -scale * down[1]
        det = ax * by - ay * bx
        if abs(det) < 1e-9:
            continue
        texels = tex.load()
        px, py = [ox, ox + ax, ox + bx, ox + ax + bx], [oy, oy + ay, oy + by, oy + ay + by]
        for y in range(max(0, int(min(py))), min(size, int(max(py)) + 2)):
            for x in range(max(0, int(min(px))), min(size, int(max(px)) + 2)):
                dx, dy = x + 0.5 - ox, y + 0.5 - oy
                a, b = (dx * by - dy * bx) / det, (dy * ax - dx * ay) / det
                if not (-0.002 <= a <= 1.002 and -0.002 <= b <= 1.002):
                    continue
                z = tl[2] + a * across[2] + b * down[2]
                if z > depth[y][x]:
                    depth[y][x] = z
                    c = texels[min(tex.width - 1, max(0, int(a * tex.width))), min(tex.height - 1, max(0, int(b * tex.height)))]
                    out[x, y] = tuple(min(255, int(v * shade)) for v in c) + (255,)
    return image


def cube(at, spin, r, core="cyan", frame="trim"):
    """An Arc casing: recessed body, a framed glowing window on every face."""
    g = Group(at, spin)
    g.box((-r + 0.5,) * 3, (r - 0.5,) * 3, "metal")
    t = r * 0.3
    for axis in range(3):
        i, j = [k for k in range(3) if k != axis]
        for u in (-1, 1):
            for v in (-1, 1):  # the twelve edges
                a, b = [-r] * 3, [r] * 3
                for k, s in ((i, u), (j, v)):
                    a[k], b[k] = sorted((s * r, s * (r - t)))
                g.box(tuple(a), tuple(b), frame)
        for s in (-1, 1):  # the six windows
            a, b = [-r * 0.38] * 3, [r * 0.38] * 3
            a[axis], b[axis] = sorted((s * (r - 0.6), s * (r - 0.15)))
            g.box(tuple(a), tuple(b), core)
    return g


def trail(cx, cy, radius, start, end, count):
    """Small glowing cubes along an arc in the screen plane, growing toward the front."""
    groups = []
    for i in range(count):
        a = math.radians(start + (end - start) * i / (count - 1))
        x, y = cx + radius * math.cos(a), cy + radius * math.sin(a)
        p = turn(turn([x, y, 0], 0, -30), 1, -45)  # screen space back to model space
        g = Group(tuple(p), (0, 0, 0))
        r = 0.25 + 0.5 * i / (count - 1)
        g.box((-r,) * 3, (r,) * 3, "cyan")
        groups.append(g)
    return groups


def model():  # one casing tumbling
    return [cube((0, 0, 0), (22, 10, 28), 6)] + trail(0, 0, 13.5, 110, 200, 7) + trail(0, 0, 13.5, -70, 20, 7)


def tile(size):
    n = 32
    small = Image.new("RGBA", (n, n))
    for y in range(n):
        for x in range(n):
            if math.hypot(x - min(max(x, 3.5), n - 4.5), y - min(max(y, 3.5), n - 4.5)) > 4:
                continue
            glow = max(0.0, 1.0 - math.hypot(x - 16, y - 13) / 20)
            small.putpixel((x, y), tuple(int(a + (b - a) * glow) for a, b in zip((24, 22, 38), (30, 78, 108))) + (255,))
    edge = small.copy()
    for y in range(n):
        for x in range(n):
            if small.getpixel((x, y))[3] and any(not (0 <= x + dx < n and 0 <= y + dy < n) or not small.getpixel((x + dx, y + dy))[3]
                                                 for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                edge.putpixel((x, y), (58, 54, 88, 255) if y < n // 2 else (46, 42, 70, 255))
    return edge.resize((size, size), Image.NEAREST)


def icon(groups):
    art = render(groups)
    art = art.crop(art.getbbox())
    art.thumbnail((860, 860), Image.LANCZOS)
    at = ((1024 - art.width) // 2, (1024 - art.height) // 2)
    result = tile(1024)
    mask = Image.new("L", (1024, 1024))
    mask.paste(art.getchannel("A"), at)
    rim = mask.filter(ImageFilter.MaxFilter(17))
    result.paste(Image.new("RGBA", result.size, (8, 7, 14, 255)), (0, 0), ImageChops.multiply(rim, result.getchannel("A")))
    result.alpha_composite(art, at)
    return result


OUT.mkdir(parents=True, exist_ok=True)
art = icon(model())
for size in (32, 64, 128, 256, 512, 1024):
    art.resize((size, size), Image.LANCZOS).save(OUT / f"icon_{size}.png", optimize=True)
data = io.BytesIO()
art.resize((256, 256), Image.LANCZOS).save(data, "PNG", optimize=True)
(OUT / "icon.svg").write_text('<svg xmlns="http://www.w3.org/2000/svg" width="256" height="256"><image width="256" height="256" href="data:image/png;base64,'
                              + base64.b64encode(data.getvalue()).decode() + '"/></svg>\n', encoding="utf-8")
jar = ROOT / "common" / "src" / "main" / "resources"
jar.mkdir(parents=True, exist_ok=True)
art.resize((256, 256), Image.LANCZOS).save(jar / "icon.png", optimize=True)
