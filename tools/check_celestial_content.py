"""Static celestial asset integrity checks; no Minecraft codec/runtime acceptance."""
from pathlib import Path
import gzip
import io
import json
import struct
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]
D = ROOT / "src/main/resources/data/maxmod"
A = ROOT / "src/main/resources/assets/maxmod"
J = ROOT / "src/main/java/dev/maxmod"
PLANETS = {
    "pyron": ("pyron_forge", "ash_skulker basalt_marauder cinder_seer magma_sentinel pyron_forge_sovereign"),
    "cryonis": ("cryonis_vault", "frost_stalker glacier_brute crystal_weaver rime_guardian cryonis_glacial_monarch"),
    "verdantis": ("verdantis_grove", "briar_prowler rootback spore_caller canopy_warden verdantis_ancient_heart"),
    "mechanos": ("mechanos_relay", "scrap_runner piston_enforcer relay_drone alloy_bulwark mechanos_prime_architect"),
    "aetherion": ("aetherion_sanctuary", "astral_wanderer ivory_knight radiant_oracle halo_custodian aetherion_astral_regent"),
}
ORES = dict(zip("meteoric_iron starsteel solarite infernal_titanium cryosteel astral_quartz voidstone living_alloy neutron_alloy divine_fragment".split(),
                "meteoric_iron_ore starsteel_ore solarite_ore infernal_titanium_ore cryosteel_ore astral_quartz_ore voidstone_ore living_alloy_ore neutron_alloy_ore divine_ore".split()))
SETS = "meteorite solar_forged cryogenic voidwalker bio_organic neutron celestial".split()
PIECES = "helmet chestplate leggings boots".split()
ACCESSORIES = "solar_ward cryo_seal verdant_charm gravity_stabilizer meteor_prospector neutron_brace astral_lens void_anchor".split()
ORBITAL = "orbital_station orbital_satellite orbital_ruin".split()


def read(path):
    return json.loads(path.read_text(encoding="utf-8"))


def resource(group, id):
    assert id.startswith("maxmod:"), id
    return read(D / group / (id.split(":", 1)[1] + ".json"))


def png(path, width, height):
    raw = path.read_bytes()
    assert raw[:8] == b"\x89PNG\r\n\x1a\n" and raw[12:16] == b"IHDR", path
    assert struct.unpack(">II", raw[16:24]) == (width, height), path


def template(path):
    f = io.BytesIO(gzip.decompress(path.read_bytes()))
    def take(n):
        b = f.read(n)
        assert len(b) == n, path
        return b
    def num(fmt):
        return struct.unpack(">" + fmt, take(struct.calcsize(">" + fmt)))[0]
    def string():
        return take(num("H")).decode("utf-8")
    def value(t):
        if t in (1, 2, 3, 4, 5, 6):
            return num({1: "b", 2: "h", 3: "i", 4: "q", 5: "f", 6: "d"}[t])
        if t == 8:
            return string()
        if t in (7, 11, 12):
            length = num("i")
            assert 0 <= length <= 1000000, path
            return take(length * {7: 1, 11: 4, 12: 8}[t])
        if t == 9:
            subtype, length = num("B"), num("i")
            assert 0 <= length <= 1000000, path
            return [value(subtype) for _ in range(length)]
        if t == 10:
            result = {}
            while (subtype := num("B")):
                key = string()
                assert key not in result, path
                result[key] = value(subtype)
            return result
        raise AssertionError(f"Unexpected NBT type {t}: {path}")
    assert num("B") == 10, path
    string()
    root = value(10)
    assert f.read() == b"", path
    seen = set()
    for block in root["blocks"]:
        pos = tuple(block["pos"])
        assert len(pos) == 3 and all(0 <= v < s for v, s in zip(pos, root["size"])), (path, pos)
        assert pos not in seen and 0 <= block["state"] < len(root["palette"]), (path, pos)
        seen.add(pos)
        if "LootTable" in block.get("nbt", {}):
            resource("loot_table", block["nbt"]["LootTable"])
    return root


def main():
    creatures = (J / "PlanetCreature.java").read_text()
    definitions = (J / "MaxMod.java").read_text()
    structure_ids = list(ORBITAL)
    features_seen = set()
    all_mobs = []
    for planet, (landmark, mobs) in PLANETS.items():
        mobs = mobs.split()
        all_mobs += mobs
        dimension = resource("dimension", "maxmod:" + planet)
        dtype = resource("dimension_type", dimension["type"])
        assert dtype["attributes"]["neoforge:custom_skybox"] == "maxmod:" + planet, planet
        generator = dimension["generator"]
        resource("worldgen/noise_settings", generator["settings"])
        biomes = [x["biome"] for x in generator["biome_source"]["biomes"]]
        assert len(set(biomes)) == 3, planet
        for id in biomes:
            biome = resource("worldgen/biome", id)
            assert len(biome["features"]) == 11, id
            assert {x["type"] for x in biome["spawners"]["monster"]} == {"veil:" + m for m in mobs}, id
            for features in biome["features"]:
                for id in features:
                    if id.startswith("maxmod:"):
                        placed = resource("worldgen/placed_feature", id)
                        resource("worldgen/configured_feature", placed["feature"])
                        features_seen.add(id)
        for mob in mobs:
            assert '"' + mob + '"' in creatures, mob
            read(ROOT / "src/main/resources/data/veil/loot_table/entities" / (mob + ".json"))
        structure_ids += [landmark, planet + "_outpost"]
    space = resource("dimension", "maxmod:space")
    assert set(space["generator"]["settings"]["structure_overrides"]) == {"maxmod:" + id for id in ORBITAL}
    for id in structure_ids:
        structure = resource("worldgen/structure", "maxmod:" + id)
        pool = resource("worldgen/template_pool", "maxmod:" + id)
        assert pool["elements"][0]["element"]["location"] == "maxmod:" + id
        placement = resource("worldgen/structure_set", "maxmod:" + id)["placement"]
        assert placement["spacing"] > placement["separation"], id
        resource("tags/worldgen/biome", structure["biomes"][1:])
        nbt = template(D / "structure" / (id + ".nbt"))
        if id.endswith("_outpost"):
            assert nbt["size"] == [41, 21, 41], id
            assert any(e["nbt"]["id"] == "veil:" + id.removesuffix("_outpost") + "_envoy" for e in nbt["entities"]), id
            blocks = {tuple(b["pos"]): nbt["palette"][b["state"]]["Name"] for b in nbt["blocks"]}
            for e in nbt["entities"]:
                x, y, z = e["blockPos"]
                assert blocks[(x, y, z)] == blocks[(x, y+1, z)] == "minecraft:air", id
                assert blocks[(x, y-1, z)] != "minecraft:air", id
        assert any("LootTable" in b.get("nbt", {}) for b in nbt["blocks"]), id
    for material, ore in ORES.items():
        assert 'registerCelestialOre("' + material + '","' + ore + '")' in definitions, ore
        assert "maxmod:" + ore in features_seen, ore
        resource("loot_table/blocks", "maxmod:" + ore)
        for id in (ore, material):
            read(A / "items" / (id + ".json"))
        png(A / "textures/block" / (ore + ".png"), 16, 16)
        png(A / "textures/item" / (material + ".png"), 16, 16)
    for id in ACCESSORIES:
        resource("recipe", "maxmod:" + id)
        read(A / "items" / (id + ".json"))
        png(A / "textures/item" / (id + ".png"), 16, 16)
    for id in SETS:
        read(A / "equipment" / (id + ".json"))
        for piece in PIECES:
            item = id + "_" + piece
            resource("recipe", "maxmod:" + item)
            read(A / "items" / (item + ".json"))
    if "--generated" in sys.argv:
        base = ROOT / "build/generated/celestialArmorResources/assets/maxmod/textures"
        for id in SETS:
            png(base / "entity/equipment/humanoid" / (id + ".png"), 64, 32)
            png(base / "entity/equipment/humanoid_leggings" / (id + ".png"), 64, 32)
            for piece in PIECES:
                png(base / "item" / (id + "_" + piece + ".png"), 16, 16)
        base = ROOT / "build/generated/celestialCreatureResources/assets/maxmod/textures/entity/celestial"
        for id in all_mobs + [p + "_envoy" for p in PLANETS]:
            png(base / (id + ".png"), 128, 64)
    weather_id = "weather_lookout"
    lookout = resource("worldgen/structure", "maxmod:" + weather_id)
    assert lookout["start_pool"] == "maxmod:" + weather_id
    pool = resource("worldgen/template_pool", "maxmod:" + weather_id)
    assert pool["elements"][0]["element"]["location"] == "maxmod:" + weather_id
    resource("worldgen/structure_set", "maxmod:" + weather_id)
    resource("tags/worldgen/biome", lookout["biomes"][1:])
    assert resource("tags/worldgen/structure", "maxmod:weather_lookouts")["values"] == ["maxmod:" + weather_id]
    nbt = template(D / "structure/weather_lookout.nbt")
    assert nbt["size"] == [19, 14, 19]
    assert any(b.get("nbt", {}).get("LootTable") == "maxmod:chests/weather_lookout" for b in nbt["blocks"])
    loot = resource("loot_table/chests", "maxmod:weather_lookout")
    assert any(e.get("name") == "maxmod:weather_journal" for p in loot["pools"] for e in p["entries"])
    resource("recipe", "maxmod:weather_journal")
    read(A / "items/weather_journal.json")
    png(A / "textures/item/weather_journal.png", 16, 16)
    if "--jar" in sys.argv:
        jar_path = Path(sys.argv[sys.argv.index("--jar") + 1])
        with zipfile.ZipFile(jar_path) as jar:
            assert jar.testzip() is None, jar_path
            names = set(jar.namelist())
            for id in PLANETS:
                assert f"data/maxmod/dimension/{id}.json" in names
                assert f"assets/maxmod/textures/entity/celestial/{id}_envoy.png" in names
            for id in structure_ids:
                assert f"data/maxmod/structure/{id}.nbt" in names
            for id in SETS:
                assert f"assets/maxmod/textures/entity/equipment/humanoid/{id}.png" in names
                assert f"assets/maxmod/textures/entity/equipment/humanoid_leggings/{id}.png" in names
                for piece in PIECES:
                    assert f"assets/maxmod/textures/item/{id}_{piece}.png" in names
            for id in all_mobs:
                assert f"assets/maxmod/textures/entity/celestial/{id}.png" in names
            for cls in ("SpacePlanets", "CelestialBodies", "PlanetCreature", "CelestialEnvoy", "CelestialEnvironment", "OrbitalStructure", "CelestialContracts"):
                assert f"dev/maxmod/{cls}.class" in names
            assert "dev/maxmod/client/PlanetSky.class" in names
            assert "dev/maxmod/client/OrbitalBloom.class" in names
            for cls in ("CelestialSignatureVisual", "CelestialSignatureMaterials"):
                assert f"dev/maxmod/client/{cls}.class" in names
            assert "assets/maxmod/shaders/core/celestial_signature.fsh" in names
            for cls in ("WeatherCycle", "SupernaturalWeather", "WeatherProfile", "WeatherGameplay", "WeatherResearch", "WeatherEncounters", "WeatherJournalItem"):
                assert f"dev/maxmod/{cls}.class" in names
            assert "dev/maxmod/client/RegionalWeatherVisual.class" in names
            assert "assets/maxmod/shaders/core/regional_weather.fsh" in names
            assert "data/maxmod/structure/weather_lookout.nbt" in names
            assert "assets/maxmod/textures/item/weather_journal.png" in names
            for ext in ("vsh", "fsh"):
                assert f"assets/maxmod/shaders/core/orbital_material.{ext}" in names
        print(f"Packaged celestial content verified: {jar_path} ({jar_path.stat().st_size} bytes)")
    print("Celestial static checks passed: five dimensions, 15 biomes, 13 NBT templates, 25 creatures, 10 ores, 28 armor pieces and 8 accessories.")


if __name__ == "__main__":
    main()
