"""Generate the three Hueco Mundo trial templates."""
from generate_overworld_trials import AIR, Site, write

PALE = "maxmod:pale_sandstone"
BONE = "minecraft:bone_block[axis=y]"
BLACK = "minecraft:polished_blackstone_bricks"
WHITE = "minecraft:quartz_bricks"
LAMP = "minecraft:sea_lantern"


def menos_forest():
    site = Site("menos_forest", 20)
    floor = 2
    site.hall(floor, BLACK, BONE, LAMP, roof=False)
    site.box((3, floor + 6, 15, 19, floor + 10, 28), AIR)
    site.box((7, floor, 1, 15, floor, 14), BLACK)
    site.box((8, floor + 1, 1, 14, floor + 8, 13), AIR)
    for x, z, height in ((5, 4, 14), (17, 7, 12), (5, 12, 16), (17, 12, 15),
                         (2, 17, 16), (20, 19, 13), (2, 27, 14), (20, 27, 17)):
        site.box((x, floor, z, x, height, z), BONE)
        site.box((x - 1, height - 4, z, x + 1, height - 4, z), "minecraft:bone_block[axis=x]")
        site.block(x - 1, height - 3, z, BONE)
        site.block(x + 1, height - 3, z, BONE)
        site.block(x, height + 1, z, LAMP)
    return site


def adjuchas_grounds():
    site = Site("adjuchas_grounds")
    floor = 2
    site.hall(floor, PALE, "minecraft:chiseled_sandstone", "minecraft:shroomlight", roof=False)
    site.box((7, floor, 1, 15, floor, 14), PALE)
    site.box((8, floor + 1, 1, 14, floor + 6, 13), AIR)
    for x0, x1, z0, z1, top in ((1, 5, 6, 9, 7), (17, 21, 5, 8, 8),
                                 (1, 4, 11, 14, 5), (18, 21, 11, 14, 6)):
        site.box((x0, floor, z0, x1, floor + 2, z1), BLACK)
        site.box((x0 + 1, floor + 3, z0 + 1, x1 - 1, top, z1 - 1), PALE)
        site.block((x0 + x1) // 2, top + 1, (z0 + z1) // 2, "minecraft:amethyst_cluster[facing=up,waterlogged=false]")
    for z in (15, 18, 24, 28):
        for x in (2, 20):
            site.box((x, floor + 1, z, x, floor + 6, z), BLACK)
            site.block(x, floor + 7, z, "minecraft:shroomlight")
    return site


def las_noches():
    site = Site("las_noches", 25)
    floor = 2
    site.hall(floor, WHITE, PALE, LAMP, roof=False)
    site.box((3, floor + 6, 15, 19, floor + 11, 28), AIR)
    site.box((6, floor, 1, 16, floor, 14), WHITE)
    site.box((7, floor + 1, 1, 15, floor + 7, 13), AIR)
    for x in (2, 20):
        for z in (14, 19, 24, 29):
            site.box((x, floor + 1, z, x, 16, z), "minecraft:quartz_pillar[axis=y]")
            site.block(x, 17, z, LAMP)
        site.box((x, 14, 14, x, 14, 29), WHITE)
    for z in (14, 29):
        for rise in range(5):
            site.box((2 + rise, 14 + rise, z, 2 + rise, 16 + rise, z), WHITE)
            site.box((20 - rise, 14 + rise, z, 20 - rise, 16 + rise, z), WHITE)
        site.box((7, 19, z, 15, 20, z), WHITE)
        site.block(11, 21, z, LAMP)
    for x in (6, 16):
        site.box((x, floor + 1, 5, x, 11, 5), WHITE)
        site.block(x, 12, 5, LAMP)
    site.box((6, 11, 5, 16, 11, 5), WHITE)
    for x in (5, 17):
        for z in (21, 26):
            site.box((x, floor + 1, z, x, floor + 3, z), BLACK)
    site.size = (49, 43, 46)
    for x, z, height in ((5, 33, 36), (20, 37, 39), (34, 13, 31), (42, 36, 33)):
        for dx in range(-3, 4):
            for dz in range(-3, 4):
                radial = dx * dx + dz * dz
                if radial > 11:
                    continue
                if radial >= 5 or height % 2 == 0:
                    site.box((x + dx, 2, z + dz, x + dx, height, z + dz), WHITE)
                site.block(x + dx, height + 1, z + dz, PALE)
    for y in range(3, 24):
        shell = min(1, 1.17 - ((max(y, 13) - 13) / 11) ** 2)
        for x in range(8, 46):
            for z in range(10, 45):
                radial = ((x - 27) / 18) ** 2 + ((z - 28) / 17) ** 2
                if shell - .115 < radial <= shell and not (x < 16 and y < 8 and 15 <= z <= 27):
                    site.block(x, y, z, WHITE if y != 9 else PALE)
    for x in (25, 29, 33, 37, 41):
        site.box((x, 2, 21, x + 1, 2, 35), PALE)
        site.block(x, 2, 33, LAMP)
    return site


if __name__ == "__main__":
    for generator in (menos_forest, adjuchas_grounds, las_noches):
        write(generator())
