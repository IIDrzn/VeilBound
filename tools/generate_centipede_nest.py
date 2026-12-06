"""Generate the Centipede Nest structure template."""
from generate_overworld_trials import AIR, Site, write

FLOOR = "minecraft:polished_blackstone_bricks"
PILLAR = "minecraft:crying_obsidian"
TRIM = "minecraft:crimson_hyphae[axis=y]"
LAMP = "minecraft:shroomlight"


def nest():
    site = Site("centipede_nest", 23)
    floor = 2
    site.hall(floor, FLOOR, TRIM, LAMP, roof=False)
    site.box((3, 8, 15, 19, 13, 28), AIR)
    site.box((7, floor, 1, 15, floor, 14), FLOOR)
    site.box((8, floor + 1, 1, 14, floor + 7, 13), AIR)

    for x in (2, 20):
        for z in (14, 18, 23, 29):
            site.box((x, 0, z, x, 14, z), PILLAR)
            for rise in range(5):
                inward = x + rise if x == 2 else x - rise
                site.box((inward, 12 + rise, z, inward, 13 + rise, z), PILLAR)
            site.block(x, 9, z, LAMP)

    for z in (18, 23, 29):
        site.box((7, 16, z, 15, 17, z), "minecraft:polished_blackstone")
        site.block(11, 15, z, LAMP)

    for x in (4, 18):
        for z in (16, 22, 27):
            site.box((x, 0, z, x, floor - 1, z), FLOOR)
            site.block(x, floor + 2, z, "minecraft:cobweb")
            site.block(x, floor + 3, z, "minecraft:cobweb")
            site.block(x, floor + 6, z, "minecraft:cobweb")

    for x in (7, 15):
        site.box((x, floor + 1, 9, x, floor + 6, 9), TRIM)
        site.block(x, floor + 7, 9, LAMP)
    site.box((7, floor + 7, 9, 15, floor + 7, 9), TRIM)
    return site


if __name__ == "__main__":
    write(nest())
