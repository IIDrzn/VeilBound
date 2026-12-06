"""Build the Veil Bound overhaul's pixel textures from the local Minecraft assets."""
from io import BytesIO
from pathlib import Path
from zipfile import ZipFile
import json
import math
import random
import sys

from PIL import Image, ImageDraw


ASSETS = Path(__file__).resolve().parents[1] / "src/main/resources/assets/maxmod"
TEXTURES = ASSETS / "textures"


def ore_textures(client):
    def block(name):
        return Image.open(BytesIO(client.read(f"assets/minecraft/textures/block/{name}.png"))).convert("RGBA")

    palettes = (
        ("fire_gem_ore", "stone", "iron_ore", (229, 77, 36)),
        ("water_gem_ore", "stone", "iron_ore", (54, 161, 223)),
        ("wind_gem_ore", "deepslate", "deepslate_iron_ore", (109, 219, 187)),
        ("earth_gem_ore", "deepslate", "deepslate_iron_ore", (198, 148, 77)),
        ("spirit_gem_ore", "netherrack", "nether_gold_ore", (150, 220, 247)),
        ("wither_gem_ore", "netherrack", "nether_gold_ore", (138, 114, 182)),
        ("darkness_ore", "end_stone", "iron_ore", (93, 56, 142)),
        ("mana_ore", "stone", "iron_ore", (192, 109, 229)),
    )
    for name, substrate, template, tint in palettes:
        base, source = block(substrate), block(template)
        original = block("stone" if template == "iron_ore" else substrate)
        for y in range(16):
            for x in range(16):
                sr, sg, sb, _ = source.getpixel((x, y))
                if source.getpixel((x, y)) == original.getpixel((x, y)) or sr - sb < 14 or sr - sg < 9:
                    continue
                light = .46 + .75 * max(sr, sg, sb) / 255
                base.putpixel((x, y), tuple(min(255, round(c * light)) for c in tint) + (255,))
        base.save(TEXTURES / "block" / f"{name}.png")
    water = block("water_still").crop((0, 0, 16, 16))
    water = Image.eval(water.convert("L"), lambda luminance: min(255, luminance + 24))
    tinted = Image.merge("RGBA", tuple(Image.eval(water, lambda n, c=color: int(n * c))
                                       for color in (.40, .78, 1, .83)))
    tinted.save(TEXTURES / "block" / "summoned_water.png")


def outfit(name, skin, top, bottom, trim, hair, eyes, style):
    rng = random.Random(name)
    image = Image.new("RGBA", (64, 64))
    d = ImageDraw.Draw(image)

    def panel(rect, color):
        left, up, right, down = rect
        for y in range(up, down):
            for x in range(left, right):
                delta = rng.randrange(-8, 9) - (10 if x in (left, right - 1) else 0)
                image.putpixel((x, y), tuple(max(0, min(255, c + delta)) for c in color) + (255,))

    panel((0, 8, 32, 16), skin)
    panel((8, 0, 24, 8), hair)
    for face in range(4):
        start = face * 8
        panel((start, 8, start + 8, 10 + (face % 2) * 2), hair)
    d.point((9, 12), fill=eyes)
    d.point((14, 12), fill=eyes)
    d.line((11, 14, 12, 14), fill=trim)
    panel((16, 20, 40, 32), top)
    panel((20, 16, 36, 20), top)
    for arm_x, arm_y in ((40, 16), (32, 48)):
        panel((arm_x + 4, arm_y, arm_x + 12, arm_y + 4), top)
        panel((arm_x, arm_y + 4, arm_x + 16, arm_y + 12), top)
        panel((arm_x, arm_y + 12, arm_x + 16, arm_y + 16), skin)
    for leg_x, leg_y in ((0, 16), (16, 48)):
        panel((leg_x + 4, leg_y, leg_x + 12, leg_y + 4), bottom)
        panel((leg_x, leg_y + 4, leg_x + 16, leg_y + 13), bottom)
        panel((leg_x, leg_y + 13, leg_x + 16, leg_y + 16), trim)
    panel((32, 48, 64, 62), trim)
    if style == "jacket":
        d.polygon([(22, 20), (26, 20), (25, 29), (23, 29), (21, 26)], fill=skin)
        d.rectangle((22, 26, 26, 29), fill=(20, 15, 23))
        d.rectangle((20, 30, 27, 31), fill=(28, 23, 29))
    elif style == "armor":
        d.line((20, 22, 23, 26, 26, 26, 27, 22), fill=trim, width=2)
        d.line((20, 28, 27, 28), fill=trim)
    elif style == "cloak":
        d.line((20, 20, 24, 23, 27, 20), fill=trim, width=2)
        d.line((20, 29, 27, 29), fill=(88, 171, 218), width=2)
    image.save(TEXTURES / "entity" / f"{name}.png")


def art():
    outfit("espada_challenger", (218, 151, 119), (219, 229, 234), (225, 234, 238),
           (39, 32, 47), (89, 187, 239), (49, 193, 255), "jacket")
    outfit("ginyu_vanguard", (146, 99, 173), (41, 32, 46), (133, 86, 159),
           (199, 151, 79), (121, 76, 152), (255, 88, 107), "armor")
    outfit("legendary_saiyan", (216, 157, 111), (50, 61, 62), (67, 53, 91),
           (178, 187, 115), (159, 222, 71), (228, 255, 185), "armor")
    outfit("namek_warden", (89, 170, 99), (97, 60, 140), (100, 57, 135),
           (231, 231, 222), (104, 182, 103), (38, 29, 34), "cloak")
    for index, trim in enumerate(((192, 103, 78), (124, 181, 163), (166, 117, 208)), 1):
        outfit(f"masked_hollow_{index}", (204, 199, 176), (37, 31, 45), (44, 36, 49),
               trim, (221, 214, 193), (251, 195, 80), "cloak")
    angel = Image.open(TEXTURES / "entity/angel.png").convert("RGBA")
    ImageDraw.Draw(angel).rectangle((46, 51, 63, 59), fill=(49, 157, 255))
    angel.save(TEXTURES / "entity/angel.png")
    limb = Image.new("RGBA", (64, 64))
    for y in range(64):
        for x in range(64):
            seam = (y + abs(x % 16 - 8) * 2) % 16
            glass = int(14 * math.sin(x * .5 + y * .23)) + 12
            red = 241 - 23 * seam if seam < 4 else 40 + glass + max(0, 13 - seam) * 5
            limb.putpixel((x, y), (red, 4 + glass // 4, 18 + glass // 2, 255))
    limb.save(TEXTURES / "entity/centipede_kagune.png")


def travel_assets():
    model = ASSETS / "models/block/namek_pod.json"
    elements = []
    def piece(start, end, texture, faces=("up", "down", "north", "south", "east", "west")):
        box = {"from": start, "to": end, "faces": {face: {"texture": f"#{texture}"} for face in faces}}
        elements.append(box)
        return box

    # Shape the hull into a rounded capsule with a stepped cross-section.
    piece([5, 0, 5], [11, 2, 11], "jet")
    for low, high, inset, texture in (
            (2, 5, 4, "hull"), (5, 8, 2, "hull"), (8, 11, 1, "seam"),
            (11, 23, 0, "hull"), (23, 26, 1, "hull"), (26, 29, 2, "hull"), (29, 31, 4, "hull")):
        piece([inset, low, inset + 4], [16 - inset, high, 12 - inset], texture)
        for side in (0, 1):
            near, far = (inset + 1, inset + 4) if side == 0 else (12 - inset, 15 - inset)
            piece([inset + 2, low, near], [14 - inset, high, far], texture)

    # Separate the gasket and window planes so they never fight for the same pixels.
    for low, high, inset in ((11.5, 13, 5), (13, 14.5, 3.5), (14.5, 20.5, 2.75),
                             (20.5, 22, 3.5), (22, 23.5, 5)):
        piece([inset, low, .46], [16 - inset, high, 1.02], "rim")
    for low, high, inset in ((12.5, 14, 5.5), (14, 15, 4.5), (15, 20, 3.75),
                             (20, 21, 4.5), (21, 22.5, 5.5)):
        box = piece([inset, low, .40], [16 - inset, high, .46], "glass", ("north",))
        box["faces"]["north"]["uv"] = [(inset - 3.75) * 16 / 8.5, (22.5 - high) * 1.6,
                                        (12.25 - inset) * 16 / 8.5, (22.5 - low) * 1.6]

    obj = {"ambientocclusion": False, "textures": {
        "hull": "minecraft:block/quartz_block_side", "seam": "minecraft:block/light_gray_concrete",
        "rim": "minecraft:block/polished_blackstone", "glass": "maxmod:block/namek_pod",
        "jet": "minecraft:block/sea_lantern", "particle": "#hull",
    }, "elements": elements}
    for element in elements:
        for bound in ("from", "to"):
            point = element[bound]
            for axis in (0, 2):
                point[axis] = round(8 + (point[axis] - 8) * 1.32, 3)
    model.write_text(json.dumps(obj, indent=2) + "\n")

    window = Image.new("RGBA", (16, 16), "#3f102a")
    glass = ImageDraw.Draw(window)
    glass.polygon([(0, 0), (15, 0), (15, 3), (5, 13), (0, 12)], fill="#771932")
    glass.line([(1, 9), (8, 2), (12, 2)], fill="#d2586c", width=2)
    glass.polygon([(15, 6), (15, 15), (3, 15)], fill="#260e24")
    window.save(TEXTURES / "block/namek_pod.png")
    for name, pod in (("namek_capsule", True), ("garganta_seal", False)):
        sprite = Image.new("RGBA", (16, 16))
        d = ImageDraw.Draw(sprite)
        if pod:
            d.polygon([(5, 2), (10, 2), (13, 5), (13, 11), (10, 14), (5, 14), (2, 11), (2, 6)], fill="#3a344a")
            d.polygon([(5, 3), (10, 3), (12, 5), (12, 11), (10, 13), (5, 13), (3, 11), (3, 6)], fill="#ebe7da")
            d.ellipse((4, 5, 11, 11), fill="#302332")
            d.ellipse((5, 6, 10, 10), fill="#781e39")
            d.line((6, 7, 8, 6), fill="#da7485")
            d.line((4, 11, 11, 11), fill="#9a94a4")
        else:
            d.polygon([(1, 8), (4, 5), (7, 4), (10, 5), (14, 7), (12, 10), (8, 12), (5, 10)], fill="#534269")
            d.polygon([(2, 8), (5, 6), (7, 5), (10, 6), (13, 7), (11, 9), (8, 11), (5, 9)], fill="#130c22")
            d.line((4, 7, 7, 5, 11, 6), fill="#9869ca")
        sprite.save(TEXTURES / "item" / f"{name}.png")


if __name__ == "__main__":
    with ZipFile(sys.argv[1]) as client:
        ore_textures(client)
    art()
    travel_assets()
