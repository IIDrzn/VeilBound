"""Generate the four Overworld trial templates with the Python standard library."""
from gzip import GzipFile
from pathlib import Path
import struct

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/data/maxmod/structure"
AIR = "minecraft:air"
DARK = "minecraft:polished_deepslate"
STONE = "minecraft:tuff_bricks"
LIGHT = "minecraft:shroomlight"


class Site:
    def __init__(self, name, height=18):
        self.name = name
        self.size = (23, height, 32)
        self.blocks = {}

    def block(self, x, y, z, state, nbt=None):
        assert all(0 <= val < bound for val, bound in zip((x, y, z), self.size))
        self.blocks[(x, y, z)] = (state, nbt)

    def box(self, box, state):
        x0, y0, z0, x1, y1, z1 = box
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1):
                for x in range(x0, x1 + 1):
                    self.block(x, y, z, state)

    def hall(self, floor, brick, trim, lamp, roof=True):
        self.box((2, floor, 14, 20, floor, 29), brick)
        self.box((3, floor + 1, 15, 19, floor + 5, 28), AIR)
        for z in range(14, 30):
            for x in (2, 20):
                self.box((x, floor + 1, z, x, floor + 4, z), brick)
        for x in range(2, 21):
            for z in (14, 29):
                self.box((x, floor + 1, z, x, floor + 4, z), trim)
        if roof:
            self.box((2, floor + 5, 14, 20, floor + 5, 29), brick)
        self.box((9, floor + 1, 14, 13, floor + 3, 14), AIR)
        for x in (4, 18):
            for z in (16, 21, 26):
                self.box((x, floor + 1, z, x, floor + 3, z), trim)
                self.block(x, floor + 3, z, lamp)
        for z in range(15, 29):
            if z % 3 == 0:
                for x in (5, 11, 17):
                    self.block(x, floor, z, lamp)
            else:
                self.block(11, floor, z, trim)
        self.block(11, floor + 1, 17, f"maxmod:trial_altar[site={self.name},facing=south,lit=false]",
                   {"id": "maxmod:trial_altar"})
        for x in (3, 19):
            self.box((x, floor + 1, 28, x + 0, floor + 2, 28), trim)

    def stairs(self, z, y, rising):
        facing = "south" if rising else "north"
        for x in range(9, 14):
            self.block(x, y, z, f"minecraft:stone_brick_stairs[facing={facing},half=bottom,shape=straight,waterlogged=false]")


def lantern_crypt():
    s = Site("lantern_crypt")
    brick, trim = "minecraft:deepslate_bricks", "minecraft:polished_deepslate"
    s.hall(2, brick, trim, "minecraft:jack_o_lantern[facing=north]")
    s.box((8, 3, 1, 14, 13, 13), AIR)
    for z in range(1, 14):
        floor = max(2, 8 - z // 2)
        s.box((8, floor, z, 14, floor, z), brick)
        if z % 2 == 0 and floor > 2:
            s.stairs(z - 1, floor + 1, False)
        for x in (8, 14):
            s.box((x, floor + 1, z, x, floor + 3, z), DARK if z % 3 else STONE)
    for x in (7, 15):
        s.box((x, 7, 1, x, 13, 3), trim)
        s.block(x, 13, 2, LIGHT)
    s.box((7, 13, 1, 15, 13, 3), brick)
    s.box((4, 8, 15, 18, 8, 28), "minecraft:moss_block")
    for x in (6, 16):
        s.box((x, 8, 17, x, 10, 17), trim)
    return s


def tidevault():
    s = Site("tidevault")
    brick, trim, light = "minecraft:prismarine_bricks", "minecraft:dark_prismarine", "minecraft:sea_lantern"
    s.hall(2, brick, trim, light)
    s.box((7, 2, 2, 15, 2, 14), brick)
    s.box((8, 3, 2, 14, 7, 14), AIR)
    for z in (3, 7, 11, 14):
        for x in (7, 15):
            s.box((x, 3, z, x, 7, z), trim)
            s.block(x, 6, z, light)
        s.box((7, 7, z, 15, 7, z), brick)
    for x0, x1 in ((6, 9), (13, 16)):
        s.box((x0, 1, 20, x1, 1, 25), trim)
        s.box((x0, 2, 20, x1, 2, 25), "minecraft:water[level=0]")
    for x in range(6, 17, 2):
        s.block(x, 7, 21, light)
        s.block(x, 8, 21, "minecraft:cyan_stained_glass")
    for x in (3, 19):
        s.box((x, 3, 28, x, 10, 28), trim)
        s.block(x, 10, 28, light)
    return s


def windshorn_spire():
    s = Site("windshorn_spire", 23)
    brick, trim, light = "minecraft:stone_bricks", "minecraft:polished_andesite", "minecraft:sea_lantern"
    s.hall(8, brick, trim, light, roof=False)
    s.box((8, 1, 2, 14, 13, 13), AIR)
    for z in range(2, 14):
        y = min(8, 1 + (z - 2) * 2 // 3)
        s.box((8, 0, z, 14, y, z), brick)
        if z < 13 and y < 8:
            s.stairs(z, y, True)
    for x in (2, 20):
        for z in (14, 29):
            s.box((x, 0, z, x, 18, z), trim)
            s.block(x, 19, z, light)
            s.block(x, 20, z, "minecraft:light_blue_stained_glass")
    for x in range(2, 21):
        s.block(x, 18, 29, trim)
    for z in (16, 19, 22, 25, 28):
        for x in (3, 19):
            s.block(x, 13, z, "minecraft:light_blue_stained_glass")
    for z in range(8, 13):
        for x in (8, 14):
            s.block(x, min(8, 2 + (z - 2) * 2 // 3), z, light)
    return s


def briar_archive():
    s = Site("briar_archive")
    brick, trim, light = "minecraft:mossy_stone_bricks", "minecraft:stripped_birch_log[axis=y]", LIGHT
    s.hall(2, brick, trim, light, roof=False)
    s.box((6, 2, 1, 16, 2, 14), "minecraft:moss_block")
    s.box((6, 3, 1, 16, 7, 14), AIR)
    for z, start, end in ((4, 6, 12), (8, 10, 16), (11, 6, 12)):
        s.box((start, 3, z, end, 5, z), "minecraft:azalea_leaves[persistent=true,waterlogged=false,distance=7]")
        s.block(start, 5, z, light)
        s.block(end, 5, z, light)
    for x in (2, 20):
        for z in (14, 18, 23, 29):
            s.box((x, 3, z, x, 9, z), trim)
            s.block(x, 9, z, light)
    for z in (14, 29):
        s.box((2, 8, z, 20, 8, z), "minecraft:dark_oak_planks")
    for x in (5, 17):
        s.box((x, 8, 14, x, 8, 29), "minecraft:dark_oak_planks")
        for z in (17, 20, 25, 28):
            s.box((x, 9, z, x + (1 if x < 11 else 0), 9, z), "minecraft:flowering_azalea_leaves[persistent=true,waterlogged=false,distance=7]")
    return s


def nbt_string(value):
    encoded = value.encode("utf-8")
    return struct.pack(">H", len(encoded)) + encoded


def integer(value):
    return struct.pack(">i", value)


def tag(kind, name, payload):
    return bytes([kind]) + nbt_string(name) + payload


def items(kind, values):
    return bytes([kind]) + integer(len(values)) + b"".join(values)


def parse_state(value):
    block, _, properties = value.partition("[")
    result = tag(8, "Name", nbt_string(block))
    if properties:
        entries = (pair.split("=") for pair in properties.rstrip("]").split(","))
        result += tag(10, "Properties", b"".join(tag(8, k, nbt_string(v)) for k, v in entries) + b"\0")
    return result + b"\0"


def write(site):
    palette = {name: i for i, name in enumerate(sorted({value for value, _ in site.blocks.values()}))}
    entries = []
    for pos, (state, nbt) in sorted(site.blocks.items(), key=lambda pair: (pair[0][1], pair[0][2], pair[0][0])):
        entry = tag(9, "pos", items(3, [integer(coord) for coord in pos])) + tag(3, "state", integer(palette[state]))
        if nbt:
            entry += tag(10, "nbt", b"".join(tag(8, k, nbt_string(v)) for k, v in nbt.items()) + b"\0")
        entries.append(entry + b"\0")
    root = tag(3, "DataVersion", integer(3955))
    root += tag(9, "size", items(3, [integer(s) for s in site.size]))
    root += tag(9, "palette", items(10, [parse_state(s) for s in palette]))
    root += tag(9, "blocks", items(10, entries)) + tag(9, "entities", items(10, []))
    ROOT.mkdir(parents=True, exist_ok=True)
    with (ROOT / f"{site.name}.nbt").open("wb") as output:
        with GzipFile(filename="", mode="wb", fileobj=output, mtime=0) as archive:
            archive.write(tag(10, "", root + b"\0"))
    print(f"{site.name}: {len(site.blocks)} placements")


if __name__ == "__main__":
    for generator in (lantern_crypt, tidevault, windshorn_spire, briar_archive):
        write(generator())

