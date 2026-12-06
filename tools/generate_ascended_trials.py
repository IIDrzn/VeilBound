"""Generate the Legendary Crater and Angel Sanctum Namek trial templates."""
from generate_namek_trials import arena
from generate_overworld_trials import write


def legendary_crater():
    site = arena("legendary_crater", 2, "minecraft:smooth_basalt", "minecraft:polished_blackstone",
                 "minecraft:pearlescent_froglight[axis=y]")
    site.size = (45, 26, 52)
    for x in range(45):
        for z in range(10, 52):
            radius = ((x - 21) / 22) ** 2 + ((z - 29) / 22) ** 2
            if radius >= 1:
                continue
            if 8 <= x <= 14 and 14 <= z <= 21:
                continue
            height = int(2 + radius ** 2 * 8)
            surface = "minecraft:smooth_basalt" if radius < .56 else "maxmod:namek_stone"
            if (x * 17 + z * 37) % 19 == 0:
                surface = "minecraft:deepslate_tiles"
            site.box((x, 0, z, x, height, z), surface)
            site.box((x, height + 1, z, x, 15, z), "minecraft:air")
    return site


def angel_sanctum():
    site = arena("angel_sanctum", 2, "minecraft:smooth_quartz", "minecraft:light_blue_terracotta",
                 "minecraft:sea_lantern")
    for x in (3, 19):
        for z in (14, 21, 29):
            site.box((x, 3, z, x, 11, z), "minecraft:quartz_pillar[axis=y]")
            site.block(x, 12, z, "minecraft:oxidized_copper_bulb[lit=true]")
        site.box((x, 10, 14, x, 10, 29), "minecraft:waxed_weathered_cut_copper")
    for x in range(7, 16):
        for z in range(17, 27):
            if abs(x - 11) + abs(z - 22) == 4:
                site.block(x, 2, z, "minecraft:light_blue_glazed_terracotta")
    return site


if __name__ == "__main__":
    write(legendary_crater())
    write(angel_sanctum())
