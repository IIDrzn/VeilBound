"""Render Veilbound item sprites and 32-pixel Technique Fragments."""

from pathlib import Path
import re
import struct
import sys
import zlib


ROOT = Path(__file__).resolve().parents[1]
TEXTURES = ROOT / "src/main/resources/assets/maxmod/textures/item"


def rgb(value):
    return tuple(bytes.fromhex(value))


def blend(first, second, amount):
    return tuple(round(a * (1 - amount) + b * amount) for a, b in zip(first, second))


class Sprite:
    def __init__(self, size=16):
        self.size = size
        self.pixels = bytearray(size * size * 4)

    def stamp(self, rows, colors, left=0, top=0):
        assert 0 <= top and top + len(rows) <= self.size
        for y, row in enumerate(rows, top):
            assert 0 <= left and left + len(row) <= self.size
            for x, shade in enumerate(row, left):
                if shade != ".":
                    i = (y * self.size + x) * 4
                    self.pixels[i:i + 4] = bytes((*colors[shade], 255))

    def save(self, name, directory=TEXTURES):
        def chunk(kind, body):
            return (struct.pack(">I", len(body)) + kind + body
                    + struct.pack(">I", zlib.crc32(kind + body)))
        stride = self.size * 4
        rows = b"".join(b"\0" + self.pixels[i:i + stride] for i in range(0, len(self.pixels), stride))
        (directory / f"{name}.png").write_bytes(
            b"\x89PNG\r\n\x1a\n"
            + chunk(b"IHDR", struct.pack(">IIBBBBB", self.size, self.size, 8, 6, 0, 0, 0))
            + chunk(b"IDAT", zlib.compress(rows))
            + chunk(b"IEND", b"")
        )


def mineral(hue, depth="292330"):
    base, dark = rgb(hue), rgb(depth)
    return {
        "O": blend(dark, base, .16),
        "S": blend(dark, base, .41),
        "M": blend(dark, base, .72),
        "L": base,
        "H": blend(base, rgb("fff3d7"), .63),
    }


FRAGMENT_SHAPES = {
    "FIRE": ((19, 2), (26, 9), (27, 19), (11, 30), (5, 23), (7, 11)),
    "WATER": ((18, 2), (25, 10), (27, 22), (15, 29), (5, 23), (9, 11)),
    "WIND": ((23, 3), (28, 8), (25, 17), (10, 29), (4, 23), (8, 12)),
    "EARTH": ((13, 3), (25, 7), (28, 22), (19, 28), (5, 24), (4, 11)),
    "LAVA": ((16, 3), (26, 8), (28, 20), (13, 30), (5, 22), (6, 12)),
    "LIGHTNING": ((22, 2), (26, 6), (27, 16), (11, 30), (6, 23), (7, 10)),
    "BLOOD": ((17, 2), (24, 9), (27, 20), (16, 30), (5, 20), (8, 10)),
    "CURSE": ((13, 3), (23, 7), (28, 20), (18, 29), (5, 25), (6, 12)),
    "HOLLOW": ((14, 3), (28, 7), (24, 21), (17, 29), (4, 23), (7, 10)),
    "SPIRIT": ((19, 2), (26, 8), (24, 21), (12, 30), (5, 25), (7, 12)),
    "FULLBRING": ((12, 3), (25, 8), (28, 19), (19, 29), (5, 24), (6, 12)),
    "QUINCY": ((16, 2), (26, 9), (26, 22), (16, 29), (5, 22), (5, 9)),
    "KI": ((16, 3), (25, 7), (29, 18), (17, 28), (5, 23), (4, 11)),
    "GRAVITY": ((16, 4), (27, 8), (29, 21), (17, 28), (4, 23), (6, 9)),
    "TIME": ((16, 3), (25, 8), (28, 21), (16, 29), (4, 21), (7, 8)),
    "SHARINGAN": ((16, 3), (27, 10), (27, 21), (16, 28), (5, 21), (5, 10)),
}
FRAGMENT_FAMILIES = {
    "KAGUNE": "BLOOD", "VAMPIRISM": "BLOOD", "KIDO": "SPIRIT", "HAMON": "KI",
    "STEAM": "WIND", "ICE": "WATER", "WITHER": "EARTH", "SHADOW": "CURSE",
    "STAND": "TIME", "QUIRK": "FULLBRING", "NINJUTSU": "LIGHTNING",
}
ARCANE_FRAGMENT = ((18, 3), (25, 8), (27, 21), (15, 29), (5, 24), (7, 10))

GEM_SHAPES = {
    "cut": (
        "....OO....", "...OHHOO..", "..OHLMLSO.", ".OHLMLLMSO", "OHLMMMLLSO", "OMLMMLMMSO",
        ".OMLSMMSO.", "..OMSSSO..", "...OSSO...", "....OO....",
    ),
    "shard": (
        "......O...", ".....OHO..", "....OHLO..", "...OHLMSO.", "..OHLMMSO.", ".OHLMSMO..",
        ".OLMMSO...", "OMMMSO....", "OOSSO.....", "..OO......",
    ),
    "raw": (
        "...OO.....", "..OHMOOO..", ".OHLMMSMO.", ".OLHLMMSSO", "OMLMMLMLSO", "OMMLSMLSO.",
        ".OMSLMSO..", "..OMMSO...", "...OOO....",
    ),
    "core": (
        "...OOOO...", "..OMHLSO..", ".OHMMLMSO.", "OHMLHLMMSO", "OLLHLHLMSO",
        "OMLMHLMMSO", ".OMSMLMSO.", "..OSMMSO..", "...OOOO...",
    ),
}

GEMS = {
    "fire_gem": ("e77442", "cut"), "water_gem": ("52a5e0", "cut"),
    "wind_gem": ("79d5ac", "cut"), "earth_gem": ("b88e58", "cut"),
    "spirit_gem": ("addcef", "cut"), "wither_gem": ("c2b86d", "cut"),
    "darkness_gem": ("8f75ba", "raw"), "blood_gem": ("db5667", "raw"),
    "mana_gem": ("b795da", "raw"), "legendary_gem": ("bdd866", "core"),
    "ki_crystal": ("89d3a2", "shard"), "storm_shard": ("869ff0", "shard"),
    "tide_pearl": ("81cbbf", "core"), "menos_core": ("a086c8", "core"),
    "reactor_core": ("cc8fec", "core"), "ember_resin": ("dc9953", "raw"),
}

RELICS = {
    "mask_shard": ("dccfb7", ["..OOOO.", ".OHHMSO", "OHLLSO.", "OLMSO..", ".OLMO..", "..OSO..", "...O..."]),
    "adjuchas_fang": ("d8c3d1", ["....OOOOO.", "...OHHHMSO", "..OHLMMSO.", ".OHLMSOO..", ".OLMO.....", "OLSO......", "OOO......."]),
    "rune_bone": ("d8c6a1", [".......OO.", "......OHLO", ".....OHLLO", "..OOOHLSSO", ".OHLMMOOO.", "OLMOOMMO..", ".OOMMSO...", "...OOO...."]),
    "phase_thread": ("b1a3e3", ["..OOOOO...", ".OHLLMSO..", "OHMOOMMSO.", "OMSO..OSO.", ".OMSO.OO..", "..OMLO....", "...OMMOO.O", "....OSMSOO", ".....OOO.."]),
    "scouter_lens": ("79bdac", ["..OOOOOO..", ".OHLLLMO..", "OHLLMMMSOO", "OLHMMMSSMO", "OLMMMMSOO.", ".OMMSSO...", "..OOOO...."]),
    "espada_crest": ("c0778d", ["O.......O", "OMOOOOOMO", "OLMLHLMSO", ".OLHHLMSO", ".OLMLMSO.", "..OMMSO..", "...OSO...", "....O...."]),
    "angel_crest": ("dabf80", ["....OO....", "....OHO...", "O...OHMO.O", "OMOOOLMOMO", "OHLLHLMLSO", ".OMLLLMSO.", "..OMMMSO..", "...OSO....", "....O....."]),
    "vanguard_badge": ("d7a467", ["..OOOOOO..", ".OHHLLLSO.", "OHMLHLMMSO", "OLMLLLMMSO", ".OMLLLMSO.", "..OMMSOO..", "...OSSO...", "....OO...."]),
    "cursed_finger": ("c06e68", [".........OO", "........OHO", ".......OHSO", "......OLMO.", ".....OHMSO.", "....OLLMSO.", "...OHMSO...", "..OLMSO....", ".OHMSO.....", "OLMSO......", "OMSO.......", ".OO........"]),
    "magic_chalk": ("e3dbc3", ["........OO", ".......OHMO", "......OHLMO", ".....OHMSO", "....OHLMSO", "...OHMMSO", "..OHLMSO", ".OHLMSO", "OHLMSO", "OMSSO", ".OOO"]),
}


def simple(name, hue, rows):
    width = max(map(len, rows))
    sprite = Sprite()
    sprite.stamp(rows, mineral(hue), (16 - width) // 2, (16 - len(rows)) // 2)
    sprite.save(name)


def intricate(name, rows, palette):
    sprite = Sprite()
    sprite.stamp(rows, {key: rgb(color) for key, color in palette.items()}, (16 - max(map(len, rows))) // 2,
                 (16 - len(rows)) // 2)
    sprite.save(name)


def gear():
    dial = (
        ".....OO.....", "....OHLO....", "..OOOHMOOO..", ".OHLLDDMLSO.", "OHLDDADDMMSO", "OLMDABBWDMSO",
        "OLMWBBAADMSO", "OLMDADDDDMSO", ".OMMDDMMSSO.", "..OSMMMSSO..", "...OOOOOO...",
    )
    compass_palette = dict(zip("OSMLHDABW", ("3d2c2d", "806451", "b4936d", "d8b989", "ffdda5",
                                               "4a4746", "c56747", "963e33", "eae2c3")))
    intricate("delvers_compass", dial, compass_palette)
    star_palette = compass_palette | {"D": "314c60", "A": "81bfc8", "B": "4387ab", "W": "dcfbeb"}
    star = [row.replace("DADDDD","DAWADD").replace("DABBWD","DAAWAD").replace("WBBAAD","WAWAAD") for row in dial]
    intricate("starfinder", star, star_palette)
    intricate("garganta_seal", [
        "...OOO.....", "..OHLSO....", ".OHLLMSOO..", "OHLMMDMMSO.", "OLMDADDMSOO", "OLMADADMSOO",
        "OLMDDAMSOSO", ".OMSDMSOSO.", "..OSMSOSO..", "...OOO.SO..", ".......OO..",
    ], dict(zip("OSMLHDA", ("382a3a", "72526e", "987588", "c2a2ab", "efd3c0", "372a40", "755995"))))
    intricate("namek_capsule", [
        ".......OOO", "......OHLO", ".....OHLSO", "....OHLMO.", "...OHLDMSO", "..OHLDASO.", ".OHLDDMO..",
        "OHLDMMO...", "OLMMSO....", "OMSSO.....", ".OOO......",
    ], dict(zip("OSMLHDA", ("313842", "61738a", "8d9da9", "bfced0", "edf2de", "4d7084", "72c6b9"))))
    intricate("holy_water", [
        "....OOOO....", "....OHLO...", "....OOO.....", "....OLMO....",
        "...OHLMSO...", "..OHLLMMSO..", ".OHLDADMSO..", ".OLDBDBMSO..", ".OLDBADMSO..", "..OMDBMSO...",
        "...OOOOO....",
    ], dict(zip("OSMLHDAB", ("33323e", "676675", "8f9ba3", "b8cad0", "ecf1e1", "4e7696", "9fced3", "67adc4"))))
    intricate("lost_badge", [
        "....OOOO....", "...OH..LO...", "..OOOOOOOO..", ".OHLLLLLMMO.", "OHSMHHMMSMSO", "OLSSHHHHSSSO",
        "OLMHDOODHMSO", "OLMHDWWDHMSO", "OLMSHDDDHSOO", ".OMSSDDDSSO.",
        "..OMMMSSOO..", "...OOOOOO...",
    ], dict(zip("OSMLHDW", ("3b332e", "857251", "b09565", "d4ba82", "ebd6a0", "423836", "ebdfbb"))))
    intricate("quincy_cross", [
        ".....OO.....", "....OHLO....", "....OHMO....", "...OOHLOO...", "..OOLHLMOO..",
        ".OHHHHLMMSO.", ".OOMMHMMSOO.", "...OOHLOO...", "....OHMO....",
        "....OLSO....", "....OMSO....", ".....OO.....",
    ], dict(zip("OSMLH", ("3c4854", "668690", "9db1b3", "c3d4c9", "eff2d9"))))



def mask():
    intricate("vampire_mask", [
        "OOOOOOOOOOOO",
        "OHLLLLLMLMSO",
        "OHLMHLLMLMSO",
        "OLMHLMLMLMSO",
        "OLHSMHHMLSSO",
        "OLMDDHHDDSSO",
        "OLSDDHHDDSSO",
        "OLMMLHHSSMSO",
        "OLMLLLHMMSSO",
        "OLMSSMMSMSSO",
        "OLMSDDDDMSSO",
        "OLMSWDDWMSSO",
        "OSMMLMLSSSSO",
        "OOOOOOOOOOOO",
    ], dict(zip("OSMLHDW", ("353535", "69695e", "8f9181", "acaf97", "cacfaf", "242629", "e3ddbb"))))


def accessories():
    metal = dict(zip("OSMLHDAB", ("383238", "705761", "a98470", "d4b487", "f2dbac",
                                   "42364b", "8cc9c8", "d7f2e5")))
    intricate("speedster_ring", [
        ".....OOO...", "....OAAHO..", "...OHABHSO.", "..OHLOHMSO.",
        ".OLO..OSSO.", "OLSO...OSO.", "OLSO...OSO.", ".OMOOOOOSO.",
        "..OMMSSOO..", "...OOOO....",
    ], metal)
    intricate("afterimage_anklet", [
        "..OOOOO....", ".OHLLMOOO..", "OLSOOOMSSO.", "OMSO..OMSSO",
        "OMSO...OSSO", ".OMSODOOMSO", "..OMDAASOO.", "..OADBASO..",
        "...OASOO...", "....OO.....",
    ], metal | {"A": "aaa5d2", "B": "e6d8ee"})
    intricate("quincy_pendant", [
        "....OOOO....", "...OH..MO...", "..OMO...SO..", "..OM....SO..", "...OS..OO...",
        "....OOOH....", "....OBAO....", "..OOOBAOOO..", "..OBBBBBASO.", "..OOOBASOO..",
        "....OASO....", "....ODSO....", ".....OO.....",
    ], metal | {"M": "8d939c", "L": "b7c5cd", "H": "edf1e4"})
    intricate("disgraced_mark", [
        "......OO....", ".....ODOO...", "....ODSODO..", "....ODOODO..",
        "...ODSADO...", "..ODOAADOO..", ".ODDASDDDSO.", ".ODADDDDDDO.",
        ".ODDDSDDDO.", "..OODDDOOO..", "....OOO.....",
    ], metal | {"O": "28232b", "D": "38303b", "A": "645464", "S": "4b3e50"})


def curtain_stakes():
    hues = {"no_pvp": "bf5559", "no_lock_on": "e1b64c", "no_magic": "aa81d8",
            "no_view": "67617d", "no_entrance": "5d99dc", "no_exit": "69a766",
            "no_terrain_damage": "c48856", "projectile_screen": "5fbfbf", "sparring": "e283ae",
            "no_hostile_mobs": "8e9a79"}
    block_textures = TEXTURES.parent / "block"
    for rule, hue in hues.items():
        name = f"curtain_stakes_{rule}"
        colors = PARCHMENT | {
            "A": rgb(hue), "D": blend(rgb(hue), rgb("241d27"), .58),
            "T": rgb("40353c"), "W": rgb("65545b"), "B": rgb("8e8188"),
            "P": rgb("a99ba0"),
        }
        intricate(name, [
            ".......OO", "......OPO", ".....OTOO", "....OHLO.", "...OHADO.", "...OLMOO.",
            "..OHADO..", ".OTMMO...", ".OWTO....", "OTTO.....", ".OO......",
        ], {key: bytes(color).hex() for key, color in colors.items()})
        sprite = Sprite()
        sprite.stamp([
            "TTTWWBBBBWWTTTTT", "TTWWWWWWWWWWTTTT",
            "SSMLHHHHHHLLMSSS", "SMHLDDDLLLHHLMSS", "SMLLLADALLLLLMSS", "SMLLLADALLHHMMSS",
            "SMLLDDDDDLLMLMSS", "SMLLLLMLLLHHMMSS", "SOOOSOOMSOOOMSSS",
            "TTWWBBBWWWWTTTTT", "TTWWPBBWWWWTTTTT", "TTWWBBBWWWWTTTTT", "TTWWBBBWWWWTTTTT",
            "TTTWWBWWWWTTTTTT", "TTTWWBWWWWTTTTTT", "TTTTTWWWTTTTTTTT",
        ], colors)
        sprite.save(name, block_textures)


def training_tools():
    intricate("training_dummy", [
        "....OOOO....", "...OHHLSO...", "...OHDLSO...", "....OOOO....", "..OOOLSOOO..",
        ".OPWOHLSOWPO", ".OWSOHDLOWTO", "..OOOHLSOOO.", "....OSSO....", "....OWTO....",
        "...OPWTO....", "..OOOOOOOO..", ".OTWWWWWWTO.", ".OOOOOOOOOO.",
    ], dict(zip("OHLSDPWT", ("45302c", "f5da9b", "ddb574", "a87846", "8e403e", "c39866", "a06b49", "795139"))))
    intricate("replay_crystal", [
        ".....OO.....", "....OHLO....", "...OHLLSO...", "..OHLDLMSO..", ".OHLDHDLMSO.",
        ".OLDDHDDMSO.", ".OLLDHDMMSO.", "..OSDDDMSO..", "...OMMSOO...", "....OSO.....",
        "....OTO.....", "...OWSWO....", "..OOOOOOO...",
    ], dict(zip("OHLSMDTW", ("38303c", "fbefec", "c4a8de", "705481", "9c7eba", "685679", "795447", "c28b62"))))
    intricate("ritual_journal", [
        "........OOO..", ".....OOOPLO..", "..OOOPPWHSO..", ".OPPHHHLLSO..", ".OWHHOLLLSO..",
        ".OWHODOLLSO..", ".OWHODOOLSO..", ".OWHLOOLLSO..", ".OWLLLLLLSO..", ".OWLLLHHHOO..",
        ".OPPPEEEEO...", "..OEEEEEO....", "...OOOOO.....",
    ], dict(zip("OPLWHSDE", ("422e32", "a67550", "775151", "9b6048", "b77757", "57383e", "edcb90", "e3b984"))))

    straw = {"O": rgb("604434"), "L": rgb("c2945b"), "H": rgb("ddba7b"), "S": rgb("a1744d"),
             "D": rgb("6f4b38"), "R": rgb("aa5748"), "W": rgb("f3d399")}
    sprite = Sprite(64)
    for left, top, width, height in [(0, 0, 32, 16), (16, 16, 24, 16), (40, 16, 16, 16),
                                     (0, 16, 16, 16), (16, 48, 16, 16), (32, 48, 16, 16)]:
        sprite.stamp(["".join("HLSSLLSH"[(x * 3 + y + x // 3) % 8] for x in range(width))
                      for y in range(height)], straw, left, top)
    sprite.stamp(["SHHHHSHS", "HLLLHSHS", "SLDLLDLS", "HLOLSOLS", "SLLSHLLS", "HLSLLLHS", "SLLDOOLS", "SSSHSSLS"],
                 straw, 8, 8)
    sprite.stamp(["DHHLLHHD", "RRRRRRRR", "RDWWWWDR", "RWRRRRWR", "RWRDDRWR", "RWRDDRWR",
                  "RWRRRRWR", "RDWWWWDR", "RRRRRRRR", "DSSLLSSD", "DSSLLSSD", "DDDDDDDD"], straw, 20, 20)
    for x in (16, 28, 32):
        width = 8 if x == 32 else 4
        rows = ["O" * width, "R" * width, "D" * width, "R" * width,
                "R" * width, "R" * width, "R" * width, "D" * width,
                "R" * width, "S" * width, "S" * width, "D" * width]
        sprite.stamp(rows, straw, x, 20)
    for x in range(40, 56, 4):
        sprite.stamp(["SLLS", "HHLS", "SHLS", "SLLS", "SHHS", "LLLL",
                      "SSSS", "ORRO", "DDDD", "HLLS", "HLSS", "SDDD"], straw, x, 20)
    for x in range(0, 16, 4):
        sprite.stamp(["SHLS", "SLLS", "SHHS", "SLLS", "LLLL", "LSSL", "SSHS",
                      "SSSS", "ORRO", "DLLD", "DLOD", "OOOO"], straw, x, 20)
    for x in (8, 48):
        sprite.stamp(["DDDD", "DOOD", "DOOD", "DDDD"], straw, x, 16)
    sprite.save("training_dummy", TEXTURES.parent / "entity")


def attunement_items():
    intricate("uchiha_eye", [
        "....OOOO....", "..OOSSSSOO..", ".OSLHHLHLSO.", "OSLHOWOHLHSO",
        "OLHODWDOHLSO", "OSLHOOOHLLSO", ".OSLLLHLLSO.", "..OOSSSSOO..", "....OOOO....",
    ], dict(zip("OSLHDW", ("36212e", "6e3d4b", "b46567", "e78b84", "191524", "efc5ae"))))
    intricate("black_flame_totem", [
        ".....OOOO.....", "....OHHLSO....", "...OHDOHLSO...", "..OHHDODHLSO..", ".OHHORDORHLSO.",
        ".OLHORDORLLSO.", "..OOORRROOO...", "....OLLMSO....", "...OHLMLMSO...", "..OMSOOSMSO...",
        "..OSO..OSSO...", "..OO....OOO...",
    ], dict(zip("OHLDMSR", ("291e32", "dda9ca", "ad78b1", "54365d", "895f9d", "513758", "342241"))))


def fill_polygon(sprite, vertices, color):
    for y in range(sprite.size):
        for x in range(sprite.size):
            crossings = 0
            for index, (x1, y1) in enumerate(vertices):
                x2, y2 = vertices[index - 1]
                if (y1 > y + .5) != (y2 > y + .5) and x + .5 < x1 + (y + .5 - y1) * (x2 - x1) / (y2 - y1):
                    crossings += 1
            if crossings % 2:
                offset = (y * sprite.size + x) * 4
                sprite.pixels[offset:offset + 4] = bytes((*color, 255))


def fragment(name, glyph, hue, tier, family):
    sprite = Sprite(32)
    vertices = FRAGMENT_SHAPES.get(FRAGMENT_FAMILIES.get(family, family), ARCANE_FRAGMENT)
    ink, light = rgb("12141f"), rgb("ecfaff")
    outline = blend(ink, hue, .21)
    fill_polygon(sprite, vertices, outline)
    inset = tuple((round(x * .86 + 16 * .14), round(y * .86 + 16 * .14)) for x, y in vertices)
    pivot = (16, 16)
    for index, shade in enumerate((.75, .44, .31, .44, .63, .94)):
        color = blend(ink, hue, shade)
        if index == 5:
            color = blend(color, light, .42)
        fill_polygon(sprite, (pivot, inset[index], inset[(index + 1) % len(inset)]), color)
    fill_polygon(sprite, ((15, 7), (22, 10), (24, 20), (16, 25), (9, 21), (10, 12)), blend(ink, hue, .27))
    rune = blend(hue, light, .39)
    hot = blend(hue, light, .77)
    scaled = ["".join(symbol * 2 for symbol in row) for row in glyph for _ in range(2)]
    sprite.stamp(scaled, {"#": hot, "+": rune}, 10, 10)
    if tier in ("S", "SS"):
        crest = rgb("ffcf78") if tier == "S" else rgb("e9b0ff")
        sprite.stamp(("..+.", ".++.", "++.."), {"+": crest}, inset[5][0] + 1, inset[5][1] - 1)
    sprite.save(f"{name}_spell")


def fragments():
    source = (ROOT / "src/main/java/dev/maxmod/Spell.java").read_text(encoding="utf-8")
    spells = dict(
        (identifier, (constant, color, tier))
        for constant, identifier, color, tier in re.findall(
            r'([A-Z_0-9]+)\("([a-z_0-9]+)",\s*0x([0-9a-f]{6}),\s*Tier\.([A-Z]+)', source
        )
    )
    school_source = source.split("public School school()", 1)[1].split("public enum Element", 1)[0]
    schools = {
        constant.strip(): school
        for names, school in re.findall(r'case ([A-Z_0-9,\s]+) -> School\.([A-Z_]+);', school_source)
        for constant in names.split(",")
    }
    schools.update(CHIDORI="LIGHTNING", KIRIN="LIGHTNING", ULTIMATE_PLANETARY_BALL="GRAVITY",
                   BLUE="GRAVITY", REVERSAL_RED="GRAVITY", INFINITY="GRAVITY", HOLLOW_PURPLE="GRAVITY",
                   ENLIGHTENMENT="GRAVITY")
    glyphs = ROOT / "tools/spell_item_glyphs.txt"
    written = 0
    for line in glyphs.read_text(encoding="utf-8").splitlines():
        if not line.strip():
            continue
        name, *glyph = line.split()
        if not (TEXTURES.parent.parent / "items" / f"{name}_spell.json").exists():
            continue
        constant, color, tier = spells[name]
        fragment(name, glyph, rgb(color), tier, schools.get(constant, "ARCANE"))
        written += 1
    print(f"Updated {written} existing Technique Fragment item textures.")


def main():
    for name, (hue, shape) in GEMS.items():
        simple(name, hue, GEM_SHAPES[shape])
    for name, (hue, rows) in RELICS.items():
        simple(name, hue, rows)
    gear()
    mask()
    accessories()
    curtain_stakes()
    training_tools()
    attunement_items()
    fragments()


if __name__ == "__main__":
    if sys.argv[1:] == ["--fragments-only"]:
        fragments()
    else:
        main()

