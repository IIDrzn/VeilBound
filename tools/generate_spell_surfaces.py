"""Generate the tileable spell materials and the Divergent Fist flame sprite."""

from math import hypot, pi, sin, tau
from pathlib import Path
import random
import struct
import zlib

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/maxmod/textures/effect"
SIZE = 64


def save(path, color, size=SIZE):
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

    def row(y):
        return b"\0" + bytes(channel for x in range(size) for channel in color(x, y))

    path.parent.mkdir(parents=True, exist_ok=True)
    header = struct.pack(">2I5B", size, size, 8, 6, 0, 0, 0)
    pixels = zlib.compress(b"".join(row(y) for y in range(size)), 9)
    path.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header) + chunk(b"IDAT", pixels) + chunk(b"IEND", b""))


def clamp(value):
    return int(max(0, min(value, 255)))


def material(name, pattern, minimum, contrast, opacity=255):
    rng = random.Random(name)
    grain = [[rng.randrange(-9, 10) for _ in range(SIZE)] for _ in range(SIZE)]

    def pixel(x, y):
        u, v = x / SIZE, y / SIZE
        light = clamp(minimum + contrast * pattern(u, v) + grain[y][x])
        return light, light, light, opacity

    save(ROOT / "surfaces" / f"{name}.png", pixel)


def flame(u, v):
    tongue = abs(sin(tau * (4 * u + .28 * sin(tau * (2 * v + u)) + v)))
    curl = abs(sin(tau * (7 * u - v + .14 * sin(tau * (2 * u + v)))))
    return .33 * curl + .67 * (1 - tongue) ** .58


def cracked_stone(u, v):
    cells = ((.03, .08), (.39, .13), (.78, .26), (.18, .53), (.61, .55), (.94, .71), (.29, .87), (.62, .94))
    distances = []
    u += .028 * sin(tau * (7 * u + 3 * v))
    v += .028 * sin(tau * (5 * v + 2 * u))
    for number, (x, y) in enumerate(cells):
        dx, dy = (u - x + .5) % 1 - .5, (v - y + .5) % 1 - .5
        distances.append((hypot(dx, dy), number))
    (near, number), (far, _) = sorted(distances)[:2]
    seam = far - near
    if seam < .016:
        return .03
    if seam < .037:
        return .95
    grit = abs(sin(tau * (11 * u + 7 * v))) * abs(sin(tau * (9 * v - 4 * u)))
    return .38 + .19 * grit + .062 * (number % 5)


def current(u, v):
    foam = abs(sin(tau * (v * 5 + .38 * sin(tau * (u + v)))))
    ripples = abs(sin(tau * (10 * v - u + .16 * sin(tau * 3 * u))))
    return .22 + .55 * (1 - foam) ** 5 + .24 * (1 - ripples) ** 2


def lightning(u, v):
    fork = abs(sin(tau * (u * 3 + .25 * sin(tau * 3 * v) + .14 * sin(tau * 7 * v))))
    vein = abs(sin(tau * (u * 9 - 2 * v + .19 * sin(tau * 3 * v))))
    return .21 + .55 * (1 - fork) ** 7 + .24 * (1 - vein) ** 4


def shadow(u, v):
    ink = abs(sin(tau * (3 * u - 2 * v + .42 * sin(tau * (2 * u + v)))))
    grain = abs(sin(tau * (11 * u + 5 * v)))
    return .24 + .57 * (1 - ink) ** 3 + .17 * grain


def crystal(u, v):
    cut = abs(sin(tau * (2 * u + 3 * v))) * abs(sin(tau * (2 * u - 3 * v)))
    striation = abs(sin(tau * (u + 11 * v)))
    return .18 + .46 * cut + .31 * (1 - cut) ** 6 + .13 * striation


def curse(u, v):
    vein = abs(sin(tau * (3 * u + 2 * v + .38 * sin(tau * (2 * v - u)))))
    split = abs(sin(tau * (8 * u - v + .13 * sin(tau * 5 * u))))
    return .20 + .59 * (1 - vein) ** 4 + .22 * (1 - split) ** 2


def clock(u, v):
    band = abs(sin(tau * (5 * v + .26 * sin(tau * u))))
    ticks = abs(sin(tau * (12 * u))) < .21
    return .30 + .20 * (1 - band) + (.48 if ticks and band < .65 else .08)


def aether(u, v):
    return (crystal(u, v) + current(u, v)) * .5


def cursed_flame(x, y):
    u, v = (x + .5) / SIZE, (y + .5) / SIZE
    center = .5 + (.12 * sin(v * pi * 2.9) + .07 * sin(v * pi * 6)) * (1 - v)
    width = (.032 + .335 * v ** .82) * min(1, (1 - v) * 7)
    split = .052 * sin((v * 8 + u * 4) * pi) * (1 - v)
    edge = abs(u - center + split) / max(.001, width)
    if edge > 1:
        return 0, 0, 0, 0
    vein = abs(sin((12 * u + 3 * v + .5 * sin(9 * v)) * pi))
    if edge > .81 or (vein < .4 and v < .65 and abs(u - center) > .026):
        return 5, 10, 16, 230
    if edge < .36 and vein > .51 and v > .19:
        return 183, 250, 255, 246
    return 37, 197, 237, 241


def stone_block(face):
    rng = random.Random(face)
    grain = [[rng.randrange(-12, 13) for _ in range(16)] for _ in range(16)]

    def pixel(x, y):
        u, v = (x + .5) / 16, (y + .5) / 16
        chips = cracked_stone(u, v)
        if face == "side" and (y + ((x + 1) // 5) % 3) % 5 == 0:
            chips *= .54
        brightness = 120 + 89 * (chips - .44) + grain[y][x]
        return clamp(brightness), clamp(brightness - 20), clamp(brightness - 39), 255

    save(ROOT.parent / "block" / f"summoned_stone_{face}.png", pixel, size=16)


def plume(x, y):
    u, v = (x + .5) / SIZE, (y + .5) / SIZE
    center = .50 + .12 * sin(v * 8) * (1 - v)
    width = (.036 + v * .46) * min(1, (1 - v) * 12)
    edge = abs(u - center) / width
    if edge > 1:
        return 0, 0, 0, 0
    split = .58 + .21 * sin(u * 35 + v * 16)
    brightness = clamp(181 + 57 * (1 - edge) + 18 * split)
    alpha = clamp(222 * (1 - edge ** 5) * min(1, v * 10 + .04))
    return brightness, brightness, brightness, alpha


def molten(x, y):
    u, v = (x + .5) / 32, (y + .5) / 32
    bend = .19 * sin(tau * (u - 2 * v))
    fissure = abs(sin(tau * (2 * u + v + bend)))
    branches = abs(sin(tau * (4 * v - u + .18 * sin(tau * (2 * u + v)))))
    hot = max((1 - fissure) ** 7, .89 * (1 - branches) ** 9)
    grit = ((x * 13 + y * 7 + x * y * 5) % 11) / 10
    crust = cracked_stone(u, v)
    return (clamp(37 + 231 * hot + 25 * crust + 13 * grit),
            clamp(15 + 169 * hot + 12 * crust + 5 * grit),
            clamp(13 + 45 * hot + 8 * crust + 5 * grit), 255)


def lava_walking_icon(x, y):
    boot = ((4 <= x <= 9 and 2 <= y <= 10) or (4 <= x <= 14 and 9 <= y <= 13))
    if boot:
        if x in (4, 14) or y in (2, 13):
            return 92, 32, 30, 255
        if (x + 2 * y) % 6 == 0 or y == 11:
            return 255, 187, 73, 255
        return 218, 66 + (x + y) % 3 * 14, 33, 255
    if y >= 14 and 1 <= x <= 16 and (x + y) % 5 < 3:
        return 255, 110, 36, 230
    return 0, 0, 0, 0


def wrapped_curse(red):
    def pixel(x, y):
        u, v = (x + .5) / SIZE, (y + .5) / SIZE
        tongue = (.43 + .19 * sin(tau * (3 * u + .19 * sin(tau * u)))
                  + .115 * sin(tau * (7 * u + .35)))
        inside = v - tongue
        bend = .31 * sin(tau * (v + u)) - 1.24 * v
        seam = abs(sin(tau * (5 * u + bend)))
        split = abs(sin(tau * (3 * u - 1.8 * v + .24 * sin(tau * 4 * u))))
        line = max((1 - seam) ** 3, .82 * (1 - split) ** 4)
        core = min(1, max(0, (v - .49) * 3.7)) * (.58 + .4 * line)
        if red:
            brightness = min(1, max(line * .96, core)) * min(1, max(0, inside * 21 - .65))
            color = 10 + 245 * brightness, 3 + 113 * brightness, 12 + 114 * brightness
            return *map(clamp, color), clamp(248 * max(0, min(1, inside * 21, (1 - v) * 18)))
        # Red stores distance into the ink silhouette. Green and blue carry
        # the continuous wave and brighter base independently of the outline.
        return (clamp(inside * 255 * 2.4), clamp(line * 255), clamp(core * 255),
                clamp(255 * max(0, min(1, inside * 39))))
    name = "red_curse_wrap" if red else "curse_wrap"
    save(ROOT / f"{name}.png", pixel)


def veil_materials():
    rng = random.Random(537)
    stars = {(rng.randrange(SIZE), rng.randrange(SIZE)): rng.randrange(40, 145) for _ in range(128)}

    def far(x, y):
        u, v = x / SIZE, y / SIZE
        nebula = (1 - abs(sin(tau * (u + 2 * v + .2 * sin(tau * (u - v)))))) ** 4
        star = stars.get((x, y), 0)
        return 5 + int(10 * nebula) + star // 4, 4 + int(9 * nebula) + star // 2, 13 + int(22 * nebula) + star, 255

    def gloss(x, y):
        u, v = x / SIZE, y / SIZE
        ripple = (1 - abs(sin(tau * (u + v + .17 * sin(tau * (3 * u - v)))))) ** 13
        broad = (1 - abs(sin(tau * (2 * u - v)))) ** 6
        return 152, 175, 238, clamp(15 + 116 * ripple + 35 * broad)

    save(ROOT / "veil_depth.png", far)
    save(ROOT / "veil_gloss.png", gloss)


def main():
    material("ember", flame, 111, 144)
    material("basalt", cracked_stone, 96, 159)
    material("current", current, 154, 101)
    material("lightning", lightning, 116, 139)
    material("shadow", shadow, 106, 149)
    material("crystal", crystal, 146, 109)
    material("curse", curse, 116, 139)
    material("time", clock, 146, 109)
    material("aether", aether, 151, 104)
    save(ROOT / "cursed_flame.png", cursed_flame)
    wrapped_curse(False)
    wrapped_curse(True)
    veil_materials()
    save(ROOT / "ember_plume.png", plume)
    stone_block("top")
    stone_block("side")
    save(ROOT.parent / "block" / "molten_fissures.png", molten, size=32)
    save(ROOT.parent / "mob_effect" / "lava_walking.png", lava_walking_icon, size=18)


if __name__ == "__main__":
    main()
