# Space expansion — source checkpoint
IN_PROGRESS; compile and runtime acceptance pending.

Six fixed orbital destinations, five new terrain dimensions and existing Namek; procedural globe masks, noise terrain and biome palettes; shared orbital entry preserves original Earth return. Server-side proximity landing, safe landing search, persistent per-player landing coordinates, return via Ki Flight, Starfinder or gateway; Namek requires the existing Gran Rey Cero capsule unlock. Starfinder cycles planets and Earth in Space, retains End observatory function and never locates Super Dragon Balls. Existing SDB generation/respawn/collection unchanged.

Initial terrain uses vanilla materials and fauna; not final production art or creature roster. Remaining: custom ores/gear/accessories, asteroid mining, celestial atlas/contracts, multiple biomes and terrain features, unique mobs/bosses, NBT structures, orbital ruins, gravity/atmosphere, travel regression testing and visual acceptance. No phase advancement.

## Celestial resources and asteroid field
Registered ten celestial ore blocks and ten corresponding materials with 16x16 block/item textures, model and loot definitions, Fortune/Silk Touch and iron-tool tags; biome-bound ore placements on the new planets. Added persistent mineable asteroid/meteor field with two belts, sparse remote rocks, no chunk forcing or existing-block overwrites, and one successful body per level tick. Resource rates and material names are initial tuning, not approved final balance. Added test classpath correction after the first planetary commit compiled Java but failed compileTestJava because Gson was absent. Latest full build/runtime not yet verified.

## Atlas and terrain variety
Craftable Celestial Atlas lists the six planetary orbital coordinates, distances while in Space and persistent individual landing history; Starfinder remains the navigation tool. Five new worlds now have three biome bands each, distinct surface materials and procedural formations, with tall flowering canopies on Verdantis. Planetary terrain remains a source-first foundation; biome generation, landing and atlas behavior need runtime verification.

## Planetary landmark batch
Five new independent NBT structures, each 25×19×25 template bounds, with dedicated planet-biome tags, jigsaw pools, random-spread sets, and loot chests. pyron_forge (4162 placements); cryonis_vault (3939 placements); verdantis_grove (1443 placements); mechanos_relay (5053 placements); aetherion_sanctuary (1424 placements). Initial names/layouts and loot rates are implementation decisions, pending playtest. Existing trial altar and observatory remain untouched. No unique bosses, encounter scripts, or alien merchants are claimed for these sites yet. DataVersion 3955 follows the repository's existing NBT templates; runtime registry/worldgen validation pending.
