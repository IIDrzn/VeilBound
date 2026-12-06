"""Generate the three Namek arena templates."""
from generate_overworld_trials import AIR, Site, write

QUARTZ = "minecraft:smooth_quartz"
BLUE = "minecraft:cyan_terracotta"
FRAME = "minecraft:polished_blackstone"
LIGHT = "minecraft:sea_lantern"
COPPER = "minecraft:waxed_weathered_cut_copper"


def arena(name, floor, main, trim, light):
    site = Site(name, 26)
    site.hall(floor, main, trim, light, roof=False)
    site.box((3, floor + 6, 15, 19, floor + 10, 28), AIR)
    site.box((7, floor, 1, 15, floor, 14), main)
    site.box((8, floor + 1, 1, 14, floor + 5, 13), AIR)
    for x in (4, 18):
        for z in (16, 27):
            site.box((x, 0, z, x, floor - 1, z), FRAME)
    return site


def elder_sanctuary():
    floor = 2
    site = arena("elder_sanctuary", floor, QUARTZ, BLUE, LIGHT)
    for x in (2, 20):
        for z in (14, 22, 29):
            site.box((x, floor + 1, z, x, 11, z), "minecraft:quartz_pillar[axis=y]")
            site.block(x, 12, z, LIGHT)
        site.box((x, 10, 14, x, 10, 29), BLUE)
    for rise in range(5):
        site.box((2 + rise, 8 + rise, 14, 2 + rise, 10 + rise, 14), QUARTZ)
        site.box((20 - rise, 8 + rise, 14, 20 - rise, 10 + rise, 14), QUARTZ)
    site.box((6, 13, 14, 16, 14, 14), QUARTZ)
    for x in (5, 17):
        site.box((x, floor, 6, x, floor + 5, 6), BLUE)
        site.block(x, floor + 6, 6, "minecraft:ochre_froglight[axis=y]")
    return site


def vanguard_landing():
    floor = 2
    site = arena("vanguard_landing", floor, "minecraft:polished_andesite", FRAME, "minecraft:redstone_lamp[lit=true]")
    for x in (2, 20):
        for z in (14, 20, 29):
            site.box((x, floor + 1, z, x, floor + 6, z), COPPER)
            site.block(x, floor + 7, z, LIGHT)
    for x in (3, 17):
        site.box((x, floor + 1, 7, x + 3, floor + 3, 11), COPPER)
        site.box((x + 1, floor + 4, 8, x + 2, floor + 4, 10), FRAME)
    for z in range(15, 29):
        for x in (6, 16):
            site.block(x, floor, z, "minecraft:yellow_concrete" if z % 3 == 0 else FRAME)
    return site


def frieza_flagship():
    floor = 2
    site = arena("frieza_flagship", floor, QUARTZ, "minecraft:purple_concrete", LIGHT)
    for x in range(23):
        for z in range(13, 32):
            distance = ((x - 11) / 11.4) ** 2 + ((z - 22) / 9.4) ** 2
            if .48 < distance <= 1:
                site.block(x, floor - 1, z, FRAME)
                site.block(x, 9 if distance > .78 else 10, z, QUARTZ)
                if int(distance * 30) % 4 == 0:
                    site.block(x, 8, z, "minecraft:purple_stained_glass")
    site.box((7, 11, 19, 15, 12, 25), "minecraft:purple_stained_glass")
    site.box((9, 13, 20, 13, 13, 24), QUARTZ)
    for x in (4, 18):
        site.box((x, floor, 18, x, 9, 18), "minecraft:quartz_pillar[axis=y]")
        site.box((x, floor, 25, x, 9, 25), "minecraft:quartz_pillar[axis=y]")
    site.size = (49, 31, 50)
    for y in range(3, 21):
        section = max(.17, 1 - ((y - 11) / 10) ** 2)
        for x in range(49):
            for z in range(5, 50):
                radial = ((x - 23) / 24) ** 2 + ((z - 26) / 23) ** 2
                if not section - .13 < radial <= section or (9 <= x <= 13 and z < 15 and y < 7):
                    continue
                state = QUARTZ if y > 8 else FRAME
                if y in (11, 12) and (x + z) % 9 in (1, 2, 3):
                    state = "minecraft:purple_stained_glass"
                site.block(x, y, z, state)
    site.box((21, 20, 22, 27, 23, 30), "minecraft:purple_stained_glass")
    for x, z in ((13, 10), (34, 13), (13, 42), (34, 39)):
        site.box((x - 2, 1, z - 2, x + 2, 3, z + 2), FRAME)
        site.box((x - 1, 4, z - 1, x + 1, 7, z + 1), QUARTZ)
        site.block(x, 1, z, LIGHT)
    for x in (22, 28, 34, 40):
        site.box((x, 3, 16, x + 3, 3, 36), "minecraft:polished_andesite")
        for z in range(17, 37, 5):
            site.block(x + 1, 3, z, "minecraft:end_rod[facing=up]")
    site.box((8, 3, 18, 14, 6, 27), AIR)
    return site


if __name__ == "__main__":
    for generator in (elder_sanctuary, vanguard_landing, frieza_flagship):
        write(generator())
