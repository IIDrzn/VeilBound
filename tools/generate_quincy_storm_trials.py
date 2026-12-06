"""Generate the Quincy trials and Thunder Summit."""
from generate_overworld_trials import AIR, Site, write


def chapel():
    site = Site("reishi_chapel", 16)
    brick = "minecraft:stone_bricks"
    trim = "minecraft:chiseled_stone_bricks"
    site.hall(2, brick, trim, "minecraft:sea_lantern", roof=False)
    site.box((7, 2, 2, 15, 2, 14), brick)
    site.box((8, 3, 2, 14, 8, 14), AIR)
    for z in (3, 7, 11, 14, 19, 25, 29):
        for x in (2, 20) if z >= 14 else (7, 15):
            site.box((x, 3, z, x, 7 + z % 4, z), trim)
        if z >= 14:
            for x in range(3, 8):
                y = 7 + (x - 3) // 2
                site.block(x, y, z, brick)
                site.block(22 - x, y, z, brick)
    for x in (6, 16):
        site.box((x, 3, 28, x, 7, 28), "minecraft:quartz_pillar")
        site.block(x, 8, 28, "minecraft:light_blue_stained_glass")
    for x in range(8, 15):
        site.block(x, 7, 29, "minecraft:quartz_block")
    for y in range(5, 11):
        site.block(11, y, 29, "minecraft:quartz_block")
    return site


def sanctum():
    site = Site("sternritter_sanctum", 20)
    brick = "minecraft:smooth_quartz"
    trim = "minecraft:purpur_pillar"
    site.hall(2, brick, trim, "minecraft:sea_lantern", roof=False)
    site.box((4, 2, 2, 18, 2, 14), "minecraft:end_stone_bricks")
    site.box((5, 3, 2, 17, 10, 14), AIR)
    for z in (4, 9, 14, 19, 25, 29):
        for x in ((4, 18) if z < 14 else (2, 20)):
            site.box((x, 1, z, x, 10 + (z % 3), z), trim)
            site.block(x, 11 + z % 3, z, "minecraft:sea_lantern")
    for y in range(6, 15):
        site.block(11, y, 29, brick)
    for x in range(6, 17):
        site.block(x, 11, 29, brick)
    site.box((4, 3, 22, 4, 5, 22), trim)
    site.box((18, 3, 22, 18, 5, 22), trim)
    return site


def summit():
    site = Site("thunder_summit", 17)
    brick = "minecraft:polished_deepslate"
    trim = "minecraft:cut_copper"
    site.hall(2, brick, trim, "minecraft:sea_lantern", roof=False)
    site.box((7, 2, 2, 15, 2, 14), "minecraft:polished_andesite")
    site.box((8, 3, 2, 14, 6, 14), AIR)
    for x, z in ((2, 14), (20, 14), (2, 29), (20, 29)):
        site.box((x, 1, z, x, 9, z), "minecraft:deepslate_bricks")
        site.block(x, 10, z, trim)
        site.block(x, 11, z, "minecraft:lightning_rod[facing=up,powered=false,waterlogged=false]")
    for z in (18, 23, 28):
        for x in (4, 18):
            site.block(x, 3, z, "minecraft:copper_block")
    return site


if __name__ == "__main__":
    for layout in (chapel, sanctum, summit):
        write(layout())
