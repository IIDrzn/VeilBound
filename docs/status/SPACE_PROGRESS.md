# Space expansion — source checkpoint
IMPLEMENTATION_COMPLETE — approved Space source scope and production asset implementations are present; focused compile/resource/package checks passed at f03ccf0. Manual gameplay, visual, balance and multiplayer acceptance remain OPEN.

Six fixed orbital destinations, five new terrain dimensions and existing Namek; procedural globe masks, noise terrain and biome palettes; shared orbital entry preserves original Earth return. Server-side proximity landing, safe landing search, persistent per-player landing coordinates, return via Ki Flight, Starfinder or gateway; Namek requires the existing Gran Rey Cero capsule unlock. Starfinder cycles planets and Earth in Space, retains End observatory function and never locates Super Dragon Balls. Existing SDB generation/respawn/collection unchanged.

Initial terrain uses vanilla materials and fauna; not final production art or creature roster. Initial remaining scope is superseded by the implementation checkpoints below. No phase advancement.

## Celestial resources and asteroid field
Registered ten celestial ore blocks and ten corresponding materials with 16x16 block/item textures, model and loot definitions, Fortune/Silk Touch and iron-tool tags; biome-bound ore placements on the new planets. Added persistent mineable asteroid/meteor field with two belts, sparse remote rocks, no chunk forcing or existing-block overwrites, and one successful body per level tick. Resource rates and material names are initial tuning, not approved final balance. Added test classpath correction after the first planetary commit compiled Java but failed compileTestJava because Gson was absent. Resource/asteroid commit passed automated compile and VeilFX tests; runtime not yet verified.

## Atlas and terrain variety
Craftable Celestial Atlas lists the six planetary orbital coordinates, distances while in Space and persistent individual landing history; Starfinder remains the navigation tool. Five new worlds now have three biome bands each, distinct surface materials and procedural formations, with tall flowering canopies on Verdantis. Planetary terrain remains a source-first foundation; biome generation, landing and atlas behavior need runtime verification.

## Planetary landmark batch
Five new independent NBT structures, each 25×19×25 template bounds, with dedicated planet-biome tags, jigsaw pools, random-spread sets, and loot chests. pyron_forge (4162 placements); cryonis_vault (3939 placements); verdantis_grove (1443 placements); mechanos_relay (5053 placements); aetherion_sanctuary (1424 placements). Initial names/layouts and loot rates are implementation decisions, pending playtest. Existing trial altar and observatory remain untouched. No unique bosses, encounter scripts, or alien merchants are claimed for these sites yet. DataVersion 3955 follows the repository's existing NBT templates; runtime registry/worldgen validation pending.

## Planetary gravity, atmosphere and accessories
Added player-local gravity modifiers (+15% Pyron, -20% Cryonis, -5% Verdantis, +25% Mechanos, -35% Aetherion), exposed Pyron heat exhaustion and Cryonis cold movement penalty; transient, namespaced modifiers clean up on dimension change/creative/death and do not overwrite combat modifiers. Space retains the original safe flight behavior. Eight craftable accessories with separate flags, unique environmental effects, native accessory rarity/affix participation and dedicated 16×16 icons/attached geometry: Solar Ward, Cryo Seal, Verdant Charm, Gravity Stabilizer, Meteor Prospector, Neutron Brace, Astral Lens, Void Anchor. Values/names are provisional implementation choices; full armor sets and broader atmosphere system remain outstanding. The atlas now lists environmental conditions.

## Verification and next implementation action
- 23c3afa: compileJava succeeded; existing VeilFX test dependency failure corrected in 76940d8.
- 76940d8, 05d864e, b9c4b4d: GitHub compile and VeilFX test workflows passed.
- 1fc1bab: environmental/accessory compile and VeilFX workflow passed.
- Cumulative manual acceptance: SPACE-01 through SPACE-11 in PLAYTEST_CHECKLIST.md; no in-game acceptance recorded and no release JAR produced.
- KI_FLIGHT catalog evidence updated in BALANCE_REGISTRY.csv; workbook export/sync remains outstanding (no tracked XLSX found in repository). No tier, cooldown or numerical scale changes.
- Next: seven armor sets and their recipes, then unique planet entities (four per planet and one boss each), encounter/merchant/civilization and contracts, orbital stations/satellites/ruins, broader survival/atmosphere integration, rendering polish and full runtime regression. Exact tuning remains provisional. Space remains first in queue; weather is not started.

## Direct flight and Sun (user correction)
Fixed central Sun at (0,128,0), radius 180; arrival relocated to (0,128,350) outside the photosphere while preserving Earth and saved return coordinates. Server enforces a non-damaging solar exclusion radius and faster orbital flight, checks fly-in landing every five ticks with failure throttling, and preserves existing Namek access gate. Fixed planet and Earth visuals use a distance-independent sky pass with true angular size/parallax and shading from the shared Sun; animated photosphere and corona, not a landable dimension. Existing SDB packet rendering/collection and regions unchanged. Fixed celestial positions and Sun scale are implementation choices; manual rendering/flight checks pending.

## Seven celestial armor sets
All seven approved names and 28 native equipment pieces registered, with distinct equipment textures and inventory icons generated at build time from original pixel-art rules, native armor/repair/enchantment tags, recipes using planetary resources, full-set environmental bonuses and no worn rarity tint. Set bonuses share the existing environmental modifier IDs with accessories (no additive duplication). Numerical defense/durability and full-set effects are provisional tuning. Runtime appearance and equipment acceptance pending.

- c0d11aa: Sun/direct-flight compile and VeilFX workflow passed.
- 72440ae: Gradle failed during armor asset script parsing (leading decimal syntax). Corrected syntax and added full-set tooltips in follow-up; check latest workflow before claiming build acceptance.

## Planetary creature registry and combat
25 new native entity types (four creatures and one boss per planet), family and role model attachments, original generated textures, attack windups, four shared combat patterns with family-specific effects, boss bars and second phase, and resource loot. Habitat data wired separately. Names, stats, rates and shared attack archetypes are initial tuning; unique bespoke boss choreography and runtime visual acceptance are not complete. Armor correction c90f9da passed automated compilation and VeilFX tests.

## Contracts and civilization foundation
Creature registry and spawn commits 23ba14b/b1b03fd passed automated compile/VeilFX checks. Five local cultures with repeatable per-player three-stage contracts (scout/bruiser, channeler/guardian, boss), saved progress, dimension and killer checks, explicit reward claiming via Atlas or envoy, 24000 game-tick restock and local material/XP rewards. Five peaceful persistent envoy entity types with dialogue and explicit held-item trade exchanges; settlement structure placement follows separately. No full city simulation or trading GUI claimed. Reward values, culture names and prices provisional.

## Settlement and orbital exploration structures
Five 29×12×29 NBT outposts with trade halls, homes and embedded persistent local envoy entities. Three 33×17×33 orbital NBT templates (station, satellite and derelict ruin) with separate native structure types, jigsaw pools, placement sets, altitude profiles and loot. Space flat-generator structure overrides enable these in newly generated chunks; fixed Sun/planet/Earth exclusion checks. Atlas sneak-use in Space surveys nearby orbital sites; no Dragon Ball tracking. Existing chunks are not retroactively populated. Outposts are a small civilization foundation, not fully simulated cities. Template layouts, distribution and loot provisional; registry/worldgen/merchant placement and visual acceptance pending.

## Distinct planetary boss signatures
Each boss now has a dedicated fifth attack with committed warning geometry, second-phase variation, line/zone checks, shield interaction, one hit per player per resolution and a distinct model pose: Forge Sovereign molten annulus, Glacial Monarch crystal corridors, Ancient Heart root blooms, Prime Architect crossed relay lines, Astral Regent radial spokes. Existing attack families and recovery retained. Boss visual effects reuse the current production effect library; bespoke procedural materials and in-game acceptance remain pending.

## Local atmosphere and settlement economy
Both orbital structures and signature boss commits passed compile/VeilFX checks. Added deterministic exposed industrial haze on Mechanos (12% mining penalty, Neutron/Celestial armor protection), thin highland atmosphere on Aetherion (small sprint exhaustion above Y150, Voidwalker/Celestial protection) and periodic exposure feedback for all four hazardous atmospheres. No mandatory oxygen timer or weather phase changes. Envoy purchases now have personal per-planet daily supply and contract-derived standing/discounts; no discipline locks, no creative reward generation. Atlas plus a compass surveys local outposts. Names, thresholds and economic tuning provisional. Runtime acceptance pending.

## Focused data checks
Added Gradle celestialContentCheck, invoked by the existing veilFxTest CI task. Validates cross-references in dimension, biome, feature and structure JSON; decodes 13 NBT templates and checks positions, palette, loot and envoy references; verifies equipment/resource PNG headers and generated texture dimensions. Explicit air block predicates replace unverified air tags in formations. Static checks do not validate Minecraft codecs or in-game appearance. New workflow outcome pending.

## Settlement NPC availability and direct flight navigation
Envoys retain a persistent home anchor, perform bounded safe patrols, stop and face the player during interaction, and navigate back if displaced. Starfinder in Space reports actual 3D distance and destination Y, with a short player-local guide pointing toward selected Earth/planet; no teleport or collectible tracking. Celestial data validation is explicit locally and automatic in GitHub Actions; configurable Python executable avoids forcing Python on ordinary local VeilFX tests. Atmosphere/reputation commit 9129755 passed compile/VeilFX tests. New checks and navigation remain unverified in-game.

## Distinct settlement architecture
Replaced five shared-layout 29×12×29 outpost templates with individually authored 41×21×41 designs under their original stable IDs: fortified Pyron forge court, Cryonis glacier enclave, Verdantis radial living grove, Mechanos industrial relay hub and Aetherion celestial colonnade. Each retains its existing loot table and one persistent envoy with a clear floor and interaction space. Added reproducible Node.js NBT authoring source; existing generated chunks remain untouched. Earlier celestial validation/navigation commits 6344944 and ae534dd passed CI. New structure templates require validation and fresh-chunk playtest.

## Orbital surface polish and envoy identity
Camera-ray/sphere intersections replace longitude-cell culling, with a continuous tangent silhouette and adaptive geometry. Separate volcanic, glacial, living, mechanical, celestial and Namek materials, animated color accents and solar granulation. This is CPU-generated colored geometry in the existing sky pass, not a new GLSL/HDR bloom implementation. Five envoys have dedicated generated textures and distinct garments rather than reused hostile skins. Runtime rendering acceptance pending.

## Development packaging check
Added celestialPackageCheck to build the actual mod JAR and validate ZIP integrity and embedded celestial dimensions, NBT, generated equipment/creature/envoy textures and compiled classes. Existing GitHub CI runs the package check automatically without requiring workflow-file permissions. It does not upload the JAR as a downloadable artifact; local development builds use the repository's normal Gradle build. No version bump was made because other active work shares main. Settlement architecture f7cc87b passed CI. Current packaging/visual build result pending.

## Dedicated orbital GLSL material pass
Orbital globes now use a separate native shader pipeline and the exact tangent-ray mesh. Per-fragment seamless 3D value noise, animated solar granulation, cloud strata, volcanic fissures, ice crystalline strata, living continents, machine grids and celestial bands; view-dependent tangential sampling adds shallow parallax without UV seams. Day/night lighting and emissive color are computed separately. The existing starfield and corona remain in the base sky pass. This is LDR emissive shading, not genuine HDR bloom; GPU shader loading, appearance and performance require client runtime acceptance. 65f44a3 and 626c279 passed CI before this change.

## Planet surface skies
Five planet-specific native skybox registrations and dimension attributes: Pyron amber volcanic haze, Cryonis blue glacial atmosphere, Verdantis green temperate horizon, Mechanos muted industrial haze and Aetherion lavender sacred sky/ribbons. Stable Sun angular scale and azimuth derived from each fixed orbital body; stylized fixed local elevation rather than a new orbital rotation simulation. Existing Namek, Hueco Mundo and Space sky registrations remain intact. This changes only appearance, not precipitation or supernatural weather rules. Runtime verification pending.

## Isolated orbital HDR bloom
Separate RGBA16_FLOAT sky emission and quarter/eighth-resolution blur targets; selective Sun and luminous planet radiance with nearer disks masking farther sources. Composite before terrain, independent of ability bloom. Disable via -Dveilfx.orbitalBloom=false. GPU failures fall back to normal sky. Both prior orbital and planet-surface shader commits passed CI. Runtime HDR acceptance pending.

## Dedicated planetary signature effects
Five append-only visual packet IDs now replace borrowed effects on signature releases. Forge annulus preserves the safe inner ring; glacial corridor uses faceted crystal prisms; root blooms use raised radial foliage ribbons; relay cross uses geometric signal lanes; astral spokes use layered hexagonal rays. Dedicated animated parallax shader variants and fog-aware translucent geometry, dimensions derived from the same server zone/line definitions. No changes to damage or telegraph duration. GPU appearance, material quality and frame pacing remain manual acceptance items.

## Space implementation handoff — 2026-12-12

Implementation completion refers to the approved Space expansion only, not final visual/gameplay acceptance or completion of the Core Philosophy Audit, VeilFX editor, Supreme Evolutions or later expansions.

| Approved requirement group | Source evidence | Acceptance |
| --- | --- | --- |
| Ki Flight ascent, direct solar-system flight, Sun, Earth return, six planetary destinations | SpacePlanets, CelestialBodies, PlanetSky, KiMagic; existing Namek unlock preserved | Source implemented; manual travel/regression OPEN |
| Independent Super Dragon Ball generation | SpacePlanets retains region size 4096, 5% chance and 24-hour randomized in-region respawn; no tracking in Atlas/Starfinder | Preserved in source; manual regression OPEN |
| Five planet dimensions and 15 biomes | dimension, dimension_type, biome, noise_settings and placed/configured features | Static references checked; actual codec/terrain generation OPEN |
| Ten ore/material pairs, asteroid belts, eight accessories, seven armor sets | MaxMod, SpaceAsteroids, CelestialArmor, Accessories, CelestialEnvironment, generated equipment assets and recipes | Static resources and packaged assets checked; survival, affixes and rendering OPEN |
| Planetary creatures and five bosses | PlanetCreature, PlanetCreatureRenderer, native biome spawns, entity loot, CelestialSignatureVisual/Materials | 25 creature registrations and assets checked; AI, hit geometry, shader rendering and tuning OPEN |
| Civilization contracts, merchants, settlements | CelestialContracts, CelestialEnvoy, CelestialAtlasItem, five independent outpost NBT templates, persistent local reputation/supply | Static templates checked; player transactions and persistence OPEN |
| Landmarks and orbital structures | 13 NBT templates, pools and sets; OrbitalStructure; existing trial altar and observatory unchanged by Space work | NBT integrity/refs checked; fresh-chunk placement OPEN |
| Convincing orbital and planetary visuals | PlanetSky, orbital_material shader, OrbitalBloom, surface sky registrations, distinct procedural boss geometry and celestial_signature shader variants | GLSL files and classes packaged; GPU compilation, bloom, parallax, silhouettes, performance and visual quality OPEN |

Latest verified **Space-feature** commit: `f03ccf0826c23a14052a5bc8a2eedc364f20e400`.
GitHub workflow run 49027218568: success. CI log confirms `celestialContentCheck`, `celestialPackageCheck`, VeilFX tests and Java compilation. Actual package: `build/libs/veil-bound-26.2-0.75.42.jar` (5,310,654 bytes). The CI workflow does not upload this as a downloadable artifact; build it with the existing local Gradle workflow. Concurrent Kagune/VeilFX changes are independent and are not certified by this Space-feature build.

Manual verification is tracked by SPACE-01 through SPACE-29 in PLAYTEST_CHECKLIST.md. In-game testing is the user's acceptance step; do not mark any of these passed from compilation alone. Use fresh chunks for new structures and terrain. The 0.75.42 version is retained because main is shared with concurrent work. No numerical Ki Flight technique budget changes; workbook synchronization remains outstanding because no workbook is tracked in the repository.

Next expansion in the user-directed queue: supernatural weather and regional world events. Preserve deterministic planetary atmosphere modifiers as a separate layer; do not replace them with random weather or implement unapproved event-specific reward/balance details.
