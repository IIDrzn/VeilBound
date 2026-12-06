"""Build the Shattered Observatory structure NBT with the standard library."""
from gzip import GzipFile
from pathlib import Path
import math
import struct

WIDTH, HEIGHT, LENGTH = 35, 30, 69
OUT = Path(__file__).resolve().parents[1] / "src/main/resources/data/maxmod/structure/shattered_observatory.nbt"
blocks = {}

BRICK = "minecraft:end_stone_bricks"
DARK = "minecraft:polished_blackstone_bricks"
TRIM = "minecraft:chiseled_polished_blackstone"
GLASS = "minecraft:cyan_stained_glass"
LIGHT = "minecraft:sea_lantern"
AMETHYST = "minecraft:amethyst_block"
PURPUR = "minecraft:purpur_pillar[axis=y]"


def put(x, y, z, material, data=None):
    assert 0 <= x < WIDTH and 0 <= y < HEIGHT and 0 <= z < LENGTH, (x, y, z)
    blocks[x, y, z] = (material, data)


def box(x0, x1, y0, y1, z0, z1, material):
    for y in range(y0, y1 + 1):
        for z in range(z0, z1 + 1):
            for x in range(x0, x1 + 1):
                put(x, y, z, material)


def platform(x0, x1, z0, z1, y):
    box(x0, x1, y, y, z0, z1, BRICK)
    box(x0, x1, y - 1, y - 1, z0, z1, DARK)
    for x in range(x0, x1 + 1):
        for z in (z0, z1):
            put(x, y, z, TRIM)
    for z in range(z0, z1 + 1):
        for x in (x0, x1):
            put(x, y, z, TRIM)
    for x, z in ((x0, z0), (x0, z1), (x1, z0), (x1, z1)):
        put(x, y, z, LIGHT)


def anchor(x, y, z):
    box(x, x, y, y + 3, z, z, PURPUR)
    put(x, y + 3, z, AMETHYST)
    put(x, y + 4, z, LIGHT)


# Clear play space above the main deck and chasm. Cells outside the footprint stay untouched.
box(4, 30, 7, 17, 11, 41, "minecraft:air")
box(3, 31, 9, 17, 41, 65, "minecraft:air")

# Arrival stair, terrace, and the suspended traversal route.
for z in range(8):
    box(14, 20, 0, z, z, z, DARK)
    for x in range(14, 21):
        put(x, z, z, "minecraft:stone_brick_stairs[facing=south,half=bottom,shape=straight,waterlogged=false]")
platform(8, 26, 8, 15, 7)
platform(7, 13, 20, 25, 9)
platform(19, 25, 29, 34, 10)
platform(12, 22, 38, 42, 9)
anchor(10, 10, 23)
anchor(22, 11, 32)
anchor(17, 10, 40)

# Catch deck under the gaps and a slower walking route along the left wall.
for z in range(14, 43):
    for x in range(5, 30):
        if x in (5, 29) or z % 3 == 0 or x % 3 == 0:
            put(x, 3, z, DARK)
        else:
            put(x, 3, z, GLASS)
    if z % 5 == 0:
        put(5, 3, z, LIGHT)
        put(29, 3, z, LIGHT)
for z in range(14, 44):
    y = 7 if z < 17 else 8 if z < 34 else 9
    box(4, 6, y, y, z, z, DARK if z % 4 else BRICK)
    box(4, 4, y + 1, y + 1, z, z, "minecraft:purpur_slab[type=bottom,waterlogged=false]")
box(5, 13, 8, 8, 25, 26, BRICK)
box(5, 13, 9, 9, 43, 44, BRICK)
box(6, 9, 7, 7, 14, 15, BRICK)
for y in range(4, 8):
    put(6, y, 16, DARK)
    put(7, y, 16, "minecraft:ladder[facing=east,waterlogged=false]")

# Concentric face of the observatory and its combat perches.
for x in range(2, 33):
    for z in range(38, 67):
        radius = math.hypot(x - 17, z - 52)
        if radius > 14.2:
            continue
        put(x, 8, z, DARK)
        put(x, 3, z, DARK if (x % 3 == 0 or z % 3 == 0) else GLASS)
        material = BRICK if int(radius) % 4 != 0 else DARK
        if (x in (16, 18) or z in (51, 53)) and radius > 2:
            material = TRIM
        if radius > 13:
            material = LIGHT if (x + z) % 4 == 0 else TRIM
        put(x, 9, z, material)
        if radius > 13 and z > 42 and (x + z) % 3 != 0:
            put(x, 10, z, "minecraft:purpur_slab[type=bottom,waterlogged=false]")
for x, z in ((8, 48), (26, 48), (17, 61)):
    platform(x - 2, x + 2, z - 2, z + 2, 12)
    box(x - 1, x + 1, 10, 11, z + 1, z + 1, PURPUR)
    put(x, 12, z, DARK)
    put(x - 1, 13, z + 2, AMETHYST)
    put(x + 1, 13, z + 2, AMETHYST)
    for rise in range(1, 4):
        put(x, 9 + rise, z - 5 + rise, "minecraft:stone_brick_stairs[facing=south,half=bottom,shape=straight,waterlogged=false]")
put(17, 10, 52, "maxmod:observatory_core[facing=north,lit=false]",
    {"id": "maxmod:observatory_core"})
for y in range(4, 10):
    put(29, y, 52, DARK)
    put(30, y, 52, "minecraft:ladder[facing=east,waterlogged=false]")

# Rising rings and an asymmetric needle visible from a neighboring island.
for z, ry, rx in ((14, 8, 10), (48, 11, 13), (62, 13, 12)):
    for i in range(97):
        a = math.pi * i / 96
        x = round(17 + math.cos(a) * rx)
        y = 9 + round(math.sin(a) * ry)
        put(x, y, z, DARK)
        if i % 4 == 0:
            put(x, y + 1, z, GLASS if i % 12 else LIGHT)
for y in range(9, 27):
    width = 1 if y < 17 else 0
    box(30 - width, 30 + width, y, y, 54, 55, PURPUR if y % 3 else DARK)
put(30, 27, 54, AMETHYST)
put(30, 28, 54, LIGHT)
for x, z in ((8, 13), (26, 13), (11, 42), (23, 42), (8, 57), (26, 57)):
    box(x, x, 0, 7, z, z, DARK)
    put(x, 10, z, AMETHYST)

# A broken telescope tube leans from the dome toward the northern sky.
for length in range(11):
    center_x = 23 - length // 3
    center_y = 17 + length // 2
    z = 39 - length
    for dx in range(-3, 4):
        for dy in range(-3, 4):
            radius = dx * dx + dy * dy
            if 4 <= radius <= 10 and (dx < 2 or length < 4 or length > 8):
                put(center_x + dx, center_y + dy, z, DARK if length % 4 == 0 else PURPUR)
            elif length == 10 and radius < 4:
                put(center_x + dx, center_y + dy, z, GLASS)

# Binary NBT. A missing cell is intentionally absent from the palette placement.
def string(value):
    encoded = value.encode("utf-8")
    return struct.pack(">H", len(encoded)) + encoded


def integer(value):
    return struct.pack(">i", value)


def named(kind, name, payload):
    return bytes([kind]) + string(name) + payload


def items(kind, values):
    return bytes([kind]) + integer(len(values)) + b"".join(values)


def state(value):
    name, _, properties = value.partition("[")
    fields = named(8, "Name", string(name))
    if properties:
        pairs = (pair.split("=") for pair in properties.rstrip("]").split(","))
        fields += named(10, "Properties", b"".join(named(8, k, string(v)) for k, v in pairs) + b"\0")
    return fields + b"\0"


palette = {name: ix for ix, name in enumerate(sorted({value for value, _ in blocks.values()}))}
entries = []
for position, (value, data) in sorted(blocks.items(), key=lambda pair: (pair[0][1], pair[0][2], pair[0][0])):
    entry = named(9, "pos", items(3, [integer(coord) for coord in position]))
    entry += named(3, "state", integer(palette[value]))
    if data:
        entry += named(10, "nbt", b"".join(named(8, k, string(v)) for k, v in data.items()) + b"\0")
    entries.append(entry + b"\0")
root = named(3, "DataVersion", integer(3955))
root += named(9, "size", items(3, [integer(WIDTH), integer(HEIGHT), integer(LENGTH)]))
root += named(9, "palette", items(10, [state(value) for value in palette]))
root += named(9, "blocks", items(10, entries))
root += named(9, "entities", items(10, []))
OUT.parent.mkdir(parents=True, exist_ok=True)
with OUT.open("wb") as output:
    with GzipFile(filename="", mode="wb", fileobj=output, mtime=0) as archive:
        archive.write(named(10, "", root + b"\0"))
print(f"Wrote {len(blocks)} placements to {OUT.name}.")

