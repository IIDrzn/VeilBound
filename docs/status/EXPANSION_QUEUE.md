# Veilbound — expansion development queue

User-directed priority order, 2026-12-12. This governs expansion sequencing, not automatic approval of every previously brainstormed detail. Explicit bug-fix requests, build-breaking regressions and save-integrity fixes remain actionable. Preserve existing work, including the VeilFX editor and Core Philosophy Audit; neither is marked complete by this reprioritization. Follow AGENTS.md and the latest explicit design decisions.

| Order | Feature | State |
| --- | --- | --- |
| 1 | Space / celestial expansion | IMPLEMENTATION_COMPLETE — source and verified package at f03ccf0; manual acceptance OPEN ([handoff](SPACE_PROGRESS.md)) |
| 2 | Supernatural weather and regional world events | IN_PROGRESS — regional lifecycle, 16 exposure profiles, research journal, natural variants and lookouts ([tracker](WEATHER_PROGRESS.md)); Space acceptance remains open |
| 3 | Ice discipline | QUEUED |
| 4 | Heavenly Restriction Binding Covenant | QUEUED |
| 5 | Spatial discipline | QUEUED — proposed order after explicit first four |
| 6 | Origins and obtainable passives | QUEUED — proposed order |
| 7 | NPC/entity overhaul and world integration | QUEUED — proposed order; targeted fixes may occur earlier |
| 8 | Further Minecraft survival integration and endgame | PLANNING — further scope approval needed |

## Scheduled addition — Shared Flight Engine (2026-12-16)

**NEXT PRIORITY — immediately after the current Amon rework (user-confirmed 2026-12-16); design approval pending.** Resume the existing expansion order after the Flight Engine. No previously queued feature is removed. Existing flight controllers and the interim creative-style Full Djinn Equip flight remain unchanged by this scheduling entry. Before implementation, ask about shared controls, flight profiles, movement/animation behavior, compatibility and migration of existing flight techniques. No new flight engine or gameplay behavior is approved solely by this queue entry.

## 1. Space — first in line

Implement the remaining approved [Celestial Ascension Space scope](../celestial-ascension.md) as a cohesive playable expansion. Preserve the existing Ki Flight ascent, safe Earth return, independent celestial generation, Super Dragon Ball 5% chance per 4096×4096 region and randomized 24-hour respawn inside its original region; preserve wishes and existing save data. Do not reintroduce a Dragon Ball radar.

- Five landable planets: Pyron (volcanic), Cryonis (frozen), Verdantis (living), Mechanos (machine), Aetherion (sacred). Each has distinct persistent terrain/landing coordinates, biomes, resources, structures, four unique mobs and a boss. Space travel must reach actual playable surfaces, not just decorative spheres.
- Make existing Namek discoverable and accessible through Space without replacing its dimension, progression or saves.
- Mineable meteors, asteroids, asteroid belts; space stations, satellites, orbital ruins and rare celestial structures. Alien civilizations, merchants and planetary bosses.
- Ten approved celestial ores, seven armor sets, celestial atlas, navigation, contracts and eight accessories as listed in the approved specification. Extend Starfinder navigation while preserving its existing End observatory function; no Super Dragon Ball tracking.
- Planet-specific gravity, atmosphere and survival challenges. Preserve observatory core and trial altar, existing progression gates, permission rules and save compatibility.
- Prepare clean integration points for later weather, Ice and Spatial phases; do not implement those entire systems out of order. Cryonis can host advanced Ice discoveries once Ice exists; Space weather and discovered-planet portals follow their own phases.
- Maintain convincing Space visuals, procedural geometry and production art standards. Verify dimension entry/return, repeatable landing, persistent generation, multiplayer, loot and build; visual acceptance remains separate.

Historical source baseline before planetary foundation: SpacePlanets.java implements the empty Space dimension travel, Earth return and collectible Super Dragon Ball spheres. PlanetSky.java has the custom stars/nebula. The five planetary dimensions/surfaces and their content are missing; Namek already has a dimension but no Space link. StarfinderItem.java currently targets End observatories. These are source observations, not runtime acceptance.

## 2. Supernatural weather and regional world events

Build a reusable regional supernatural weather/event system integrated with the world, entities, structures, dimensions and rewards. Include event formation, peak and dissipation, regional rather than universally global effects where appropriate, discoverable opportunities and bounded server performance. Preserve vanilla weather and accessibility controls. Proposed event roster includes Blood Moon, Spiritual Storm, Cursed Eclipse, Spatial Storm, Glacial Front, Solar Flare, Thunder Surge, Gravity Storm, Temporal Anomaly, Hollow Night, Divine Aurora, Ashfall, Meteor Shower and Veil Collapse. Space-specific events include solar storms, meteor showers, cosmic auroras and dimensional fractures. Exact event rates, rewards and mechanics require balancing/design confirmation where not already specified; do not force all progression behind random weather.

## 3. Ice discipline

Add a dedicated Ice discipline distinct from Water/Steam, with freezing, solid crystalline constructs, terrain control and defensive/survival utility. Audit the existing Ice skill and retain its stable ID/progression; do not duplicate it. Candidate roster: Ice Shard, Frost Step, Ice Wall, Ice Lance, Frozen Ground, Frost Armor, Ice Prison, Ice Pillar, Ice Mirror, Glacial Wave, Permafrost, Blizzard, Glacial Fortress and Absolute Zero. Exact roster and tuning remain proposals where not explicitly approved. Respect restoration/claims, material and resource rules; physical crystalline procedural geometry, translucent frost and animated growth, not generic blue magic. Use VeilFX and existing discipline standards. Integrate Cryonis discoveries and glacial weather where appropriate.

## 4. Heavenly Restriction — Binding Covenant

Exceptionally rare voluntary Binding Covenant; SS base classification and a dedicated SSS physical form. It has its own exclusive techniques. Replace the player's normal Matrix presentation with a visibly cracked, broken Matrix showing only Heavenly Restriction techniques and its form. All other techniques and disciplines must be invisible and unusable, including through presets, ordinary commands, alternative cast paths and equipment-granted techniques. Preserve previous progression internally rather than delete it. Enforce on server and across death/relog; no universal energy. Physical strength, speed and mobility are the identity. Only air and shockwave VFX are allowed, including the SSS form: no glow, emissivity, bloom, energy aura, magical particles or energy projectiles. Candidate moves and acquisition probability/form name from brainstorming are not locked; settle exact balance and compatibility before implementing uncertain details.

## 5–8. Remaining queue

Spatial: portal networks, anchors and dimension hopping; preserve Kamui, Garganta, Instant Transmission, Temporal, Gravity and Ki Flight identities and progression gates. Origins: modest entry-level starter spell plus a small passive; no powerful starting disciplines; all Origin passives earnable through quests/rewards, no exclusive progression or universal energy. NPC/entity overhaul: combat AI, navigation, flight, transformations, friendly interactions, boss behaviors and lifecycle/performance; resolve known Dungeon Break invulnerability and other user-reported issues as appropriate. Further survival integration and endgame follow after those phases; exact ordering after the first four is delegated and can be revised.

## Completion and continuation

Finish the active Amon rework, then the Shared Flight Engine, then resume the existing expansion queue. Read actual source and the approved scope; implement related systems together, maintain stable registry IDs and save compatibility, update skill catalog/workbook and cumulative playtest checklist where applicable, run relevant build checks, and record source/build/manual acceptance separately. Do not mark queued work implemented based on this document. Advance to weather only after the Space phase's implementation criteria are met, unless the user changes priorities. No automatic background execution.
