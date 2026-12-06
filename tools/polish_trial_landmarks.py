"""Regenerate trial structures with landmark silhouettes while keeping their altar lanes."""
from generate_ascended_trials import angel_sanctum, legendary_crater
from generate_centipede_nest import nest
from generate_hueco_trials import adjuchas_grounds, las_noches, menos_forest
from generate_namek_trials import elder_sanctuary, frieza_flagship, vanguard_landing
from generate_overworld_trials import AIR, briar_archive, lantern_crypt, tidevault, windshorn_spire, write
from generate_quincy_storm_trials import chapel, sanctum, summit


def branch(site, x, y, z, material, sign):
    for length in range(1, 5):
        raised = y + length // 2
        site.block(x + sign * length, raised, z, material)
        if length >= 2:
            site.block(x + sign * length, raised + 1, z + 1, material)


def circular_top(site, x, y, z, radius, material):
    for dx in range(-radius, radius + 1):
        for dz in range(-radius, radius + 1):
            if (radius - 1) ** 2 <= dx * dx + dz * dz <= radius ** 2:
                site.block(x + dx, y, z + dz, material)


def landmarks():
    site = lantern_crypt()
    site.size = (23, 23, 32)
    for x in (3, 19):
        site.box((x, 4, 4, x + 1, 13, 5), "minecraft:chiseled_deepslate")
        site.block(x, 14, 4, "minecraft:soul_lantern")
    for z in (6, 9, 12, 13):
        site.box((2, 3, z, 5, 4, z), "minecraft:polished_deepslate")
        site.box((17, 3, z, 20, 4, z), "minecraft:polished_deepslate")
    yield site

    site = tidevault()
    for x in (3, 19):
        for z in (5, 9, 13):
            site.box((x, 3, z, x + 1, 8, z + 1), "minecraft:dark_prismarine")
            site.block(x, 9, z, "minecraft:sea_lantern")
    yield site

    site = windshorn_spire()
    site.size = (23, 33, 32)
    for y in range(18, 30):
        size = 2 if y < 24 else 1
        site.box((11 - size, y, 8 - size, 11 + size, y, 8 + size), "minecraft:tuff_bricks")
    circular_top(site, 11, 30, 8, 3, "minecraft:lightning_rod[facing=up]")
    yield site

    site = briar_archive()
    site.size = (23, 23, 32)
    for x in (3, 19):
        for z in (5, 7, 9, 11):
            site.box((x, 3, z, x, 7, z), "minecraft:bookshelf")
            site.block(x, 8, z, "minecraft:flowering_azalea")
    yield site

    site = nest()
    site.size = (23, 27, 32)
    for x in (4, 18):
        sign = -1 if x > 11 else 1
        for z, rise in ((8, 9), (13, 12), (24, 13), (30, 15)):
            site.box((x, 4, z, x, rise, z), "minecraft:crying_obsidian")
            branch(site, x, rise, z, "minecraft:polished_blackstone", sign)
    yield site

    site = menos_forest()
    site.size = (23, 32, 32)
    for x, z, rise, sign in ((7, 5, 23, -1), (16, 11, 20, 1), (7, 27, 24, -1), (16, 24, 26, 1)):
        site.box((x, 3, z, x, rise, z), "minecraft:bone_block[axis=y]")
        branch(site, x, rise, z, "minecraft:bone_block[axis=x]", sign)
    yield site

    site = adjuchas_grounds()
    for x in (1, 20):
        for z in (3, 11, 19, 28):
            site.box((x, 3, z, x + 1, 9, z + 1), "maxmod:pale_sandstone")
            site.block(x, 10, z, "minecraft:polished_blackstone")
    yield site

    site = chapel()
    site.size = (23, 27, 32)
    for y in range(13, 23):
        site.box((9, y, 8, 13, y, 12), "minecraft:quartz_bricks")
    site.box((6, 19, 10, 16, 20, 10), "minecraft:light_blue_stained_glass")
    site.block(11, 23, 10, "minecraft:sea_lantern")
    yield site

    site = sanctum()
    site.size = (23, 32, 32)
    for x in (4, 18):
        site.box((x, 3, 10, x + 1, 20, 11), "minecraft:quartz_pillar[axis=y]")
        site.block(x, 21, 10, "minecraft:sea_lantern")
    circular_top(site, 11, 22, 10, 5, "minecraft:quartz_bricks")
    yield site

    site = summit()
    site.size = (23, 25, 32)
    for x in (3, 18):
        for z in (8, 12):
            site.box((x, 3, z, x + 1, 10 + z // 4, z + 1), "minecraft:polished_deepslate")
            site.block(x, 11 + z // 4, z, "minecraft:lightning_rod[facing=up]")
    yield site

    site = elder_sanctuary()
    for y in range(12, 18):
        circular_top(site, 11, y, 7, 7 - (y - 12) // 2, "minecraft:smooth_quartz")
    site.block(11, 18, 7, "minecraft:verdant_froglight")
    yield site

    site = vanguard_landing()
    for x, facing in ((3, "east"), (18, "west")):
        site.box((x, 3, 5, x + 2, 3, 12), "minecraft:polished_andesite")
        site.box((x, 4, 5, x, 6, 12), "minecraft:waxed_weathered_cut_copper")
        site.box((x, 5, 7, x, 6, 10), AIR)
        site.box((x + 1, 4, 5, x + 1, 4, 12), f"minecraft:lightning_rod[facing={facing}]")
    yield site

    site = angel_sanctum()
    site.size = (23, 31, 32)
    for lift in (16, 19, 23):
        circular_top(site, 11, lift, 22, 7 - (lift - 16) // 3, "minecraft:quartz_bricks")
    site.block(11, 24, 22, "minecraft:sea_lantern")
    yield site

    yield las_noches()
    yield frieza_flagship()
    yield legendary_crater()


if __name__ == "__main__":
    for landmark in landmarks():
        write(landmark)
