"""Generate the End arena for the Flame Avatar."""

from generate_overworld_trials import AIR, Site, write


def altar():
    site = Site("fire_gods_altar", 18)
    floor = 2
    brick = "minecraft:polished_blackstone_bricks"
    trim = "minecraft:polished_blackstone"
    light = "minecraft:shroomlight"
    site.hall(floor, brick, trim, light, roof=False)
    site.box((7, floor, 1, 15, floor, 14), brick)
    site.box((8, floor + 1, 1, 14, floor + 5, 13), AIR)
    for x in (3, 19):
        for z in (15, 21, 28):
            site.box((x, 0, z, x, 10, z), "minecraft:basalt[axis=y]")
            site.block(x, 11, z, "minecraft:soul_campfire[facing=south,lit=true,signal_fire=false,waterlogged=false]")
        for z in range(16, 28):
            site.block(x + (1 if x == 3 else -1), floor, z, "minecraft:magma_block")
    for z in (5, 10, 14):
        for x in (7, 15):
            site.box((x, 0, z, x, 7, z), trim)
            site.block(x, 8, z, light)
    for x in range(6, 17):
        site.box((x, floor + 4, 29, x, floor + 8 + (5 - abs(x - 11)), 29), brick)
        site.block(x, floor + 3, 29, "minecraft:crying_obsidian")
    return site


if __name__ == "__main__":
    write(altar())
