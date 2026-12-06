"""Build tileable Veil Bound water and spell textures."""
import math

from generate_item_sprites import ROOT, Sprite


assets = ROOT / "src/main/resources/assets/maxmod/textures"


def main():
    effects = assets / "effect"
    effects.mkdir(exist_ok=True)
    material = Sprite(64)
    water = Sprite(32)
    for y in range(64):
        row, v = divmod(y, 16)
        for x in range(64):
            u = x * math.tau / 64
            if row == 0:
                center = 6.0 + 2.3 * math.sin(u * 3) + 1.45 * math.sin(u * 7)
                coverage = max(0, 1 - abs((v - center + 8) % 16 - 8) * .36)
                coverage = max(coverage, max(0, 1 - abs(v - 12 - 1.8 * math.sin(u * 5)) * .8) * .65)
            elif row == 1:
                center = 10 + 3.8 * math.sin(u * 5) + 1.2 * math.sin(u * 11)
                coverage = max(0, 1 - abs(v - center) * .33) * (1 - .028 * v)
            elif row == 2:
                center = 2 + (x * 7 // 13) % 11
                coverage = max(0, 1 - abs(v - center) * .62) * (.62 + .38 * math.sin(u * 7) ** 2)
            else:
                cell = math.sin(u * 7 + v * .93) + math.cos(u * 9 - v * .57)
                coverage = max(0, (abs(cell) - .89) * .88)
            detail = (x * 13 + y * 19) % 23
            white = min(255, 164 + round(coverage * 77) + detail)
            paint(material, x, y, white, white, white, min(255, round(coverage * 234)))
    for y in range(32):
        for x in range(32):
            a = math.sin(x * math.tau / 8 + math.sin(y * math.tau / 16) * .9)
            b = math.sin(y * math.tau / 8 - math.sin(x * math.tau / 16) * 1.15)
            shimmer = abs(a + b)
            base = (40, 119, 187) if shimmer < .7 else (64, 165, 226) if shimmer < 1.44 else (144, 221, 249)
            paint(water, x, y, *base, 255)
    material.save("filaments", effects)
    water.save("water_tendrils", assets / "entity")
    water.save("summoned_water", assets / "block")


def paint(sprite, x, y, red, green, blue, alpha):
    at = (y * sprite.size + x) * 4
    sprite.pixels[at:at + 4] = bytes((red, green, blue, alpha))


if __name__ == "__main__":
    main()
