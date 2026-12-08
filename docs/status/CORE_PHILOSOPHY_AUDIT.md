# Core Philosophy Audit — primary development roadmap
Approved 2026-12-08. Governs current development ahead of ordinary phase advancement. Read with Master Integration and Supreme Evolution production standard. Do not expand the roster ahead of remediation unless the user redirects priorities. Implement integrated feature groups, then tune with user feedback.

## Baseline and acceptance
Baseline main f20210a1a87fa8f8f82628c2698225bb55cd8871 (0.75.30). Targeted source assessment, not complete asset inventory or runtime acceptance. Fifteen core beliefs are binding. Preserve stable IDs, save compatibility, server authority, no universal energy, and prior approved mechanics. No mandatory intrusive ability titles. Use Divergent Fist as the VFX production floor, applying appropriate materials to solid models rather than forcing glow everywhere.

## Priority order
| Priority | Work | Status |
|---|---|---|
| P0 | Combat flow: animation/contact/recovery/cancel consistency, pursuit, stun limits, first/third person, optional Better Combat | Open |
| P1 | Model quality: Bankai, extra limbs, Kagune, rubber forms, manifested weapons, attachments | In progress |
| P2 | VFX quality: dedicated silhouettes, material/animation families, accurate contact, distinct discipline identity | Open |
| P3 | Mastery, equipment, survival and vanilla progression integration | In progress: approved smithing, enchantments and brewing |
| P4 | World, exploration, structures, boss encounters and rewards | Open |

## P1 source checkpoint
Zabimaru: arc-length sampling, approximately 0.48-block spacing and fixed 0.35-block bone plates, adaptive visible plate count (bounded 128), dark flexible connectors, parallel-projected dorsal frame, pivoted jaw and attached teeth, corrected sweep orientation. No shoulder mantle on player. Plate count transitions, tight bends, animated wrist/armor clearance and visual contact need manual checks. No full physics chain or collision solver claimed.
Hyorinmaru: second wing joint motion with phase lag and faceted crystal vanes with light/dark faces; existing server-synchronized flight blending. Model changes only; specialized ice material, flight body pose and frost trails remain outstanding.
Other model backlog: Heian arms and accessories, Gum-Gum limbs and Gear 4, Kagune, Divine Scythe and Zanpakuto hand grip/pose compatibility. Re-evaluate current assets before edits.

## P2 VFX triage (source-grounded candidates, not a complete per-spell visual audit)
- Highest: Bankai Gold Shot/Impact, Hikotsu Taiho, ice dragon/field, Bankai release. Bankai uses solid vertex colors; gold/crimson effects have sheet overlays; ice effects use shared CURRENT surface. Add dedicated gold spiritual exhaust, crimson mouth-local charge/beam, crystalline frost/ice formation and distinct release.
- Highest: Meteor Combination, Blue Impact, Red Counter/Tracking Red, Flash Step Assault, Point Blank Cero, Flame Fist, Kagune Impale. MeleeTechniques reuses FIST_PULSE/KI_FLARE, BLUE_ORB, REVERSAL_WAVE, FLASH, CERO, FIRE_PALM_RING and DODGE_KAGUNE. Differentiate contact choreography and synchronize anchors. Flame Fist and Cero already have recent dedicated charge/compact beam work; Kagune already uses form material. Do not remove working layers.
- High: Kamehameha/Quick, Cero/Doble/Gran Rey/Vasto, Special Beam Cannon, Destructo Disc, Ki Blast, Bala. Shared beam/material and atlas paths already exist; improve unique geometry and timing where needed rather than replace all.
- High: Rosé aura, Black Kamehameha, God Split Cut, Divine Rift, Hakai; dedicated shader routes exist, so inspect presentation and preserve them. User identified Divine visual weakness.
- High: Super Saiyan, Legendary, Ultra Instinct, Final Explosion and Super Nova: existing aura/pressure artwork and geometry, refine silhouette, staging and synchronized release. No assumption every effect lacks advanced VFX.
- Next: Quincy bow/rain/Blut/Vollstandig, Chidori/Kirin/Raigo, Fullbring Crescent/Cross Fang, gravity, temporal, vampire, Susanoo and blood attacks: inspect each current material and choreography before marking deficient.
- Maintain accepted Fire, Wind, Water/Steam, Divergent Fist, Heian/Furnace and domain work; regressions prioritized. Do not blanket replace.
Evidence: SpellSurfaces material routing; SpellMaterials shader passes; AnimeArtVisuals atlas/beam support; MeleeTechniques server effects; BankaiRelicLayer geometry. No rendered ratings claimed.

## P3 vanilla progression concept — NOT APPROVED
Netherite smithing for optional relic/weapon/armor refinement, controlled accessory affix upgrades, preserve rolls/ownership. Enchanting: conduction, stability, momentum, guard, resonance with caps. Brewing: temporary stability, dodge recovery, knockback resistance, control recovery, between-encounter recovery, not an energy system. Ender Dragon dimensional materials, Wither Nether Star refinement/ritual uses, Elder Guardian defensive materials, ancient-city exploration sensory materials (no mandatory Warden kill). Preserve vanilla recipes and progression; numerical values, recipes and rewards require approval.

## Verification
Source changes only; compilation, runtime and shader/render acceptance pending. Test stationary and moving player, standard/slim models, both hands, accessories, all Bankai attack windows, first/third person and remote tracking, flight transitions, optional integration and save/load. Record actual successful build and user visual feedback before closing items.

## P3 approved vanilla integration — 2026-12-08
- Magic Netherite: eight chalk around a Netherite ingot; one permanent rarity upgrade per item, including Mythic to Mythic Plus. Unstable Netherite: eight different elemental/spiritual gems around Netherite; reroll affixes without changing rank or upgrade flag. Magic Iron: mana gem and iron ingot; manually reinforce unrolled armor/weapons. Accessories retain natural rolls; old gear keeps existing rolls. Soul Steel: four spirit gems around an iron block; smith with a Netherite Sword to produce Asauchi.
- Knowledge Boost I–III: helmet, +10/20/30% mastery credit (fractional carry); Dodge Recovery I: boots, 10% cooldown reduction. Initial numerical tuning selected for review.
- Cooldown potion: Awkward Potion + Nether Star, resets normal casting, dodge, Bankai and domain recovery without ending active forms; Supreme Evolution recovery remains protected. Holy Water ritual retired; legacy item IDs preserved. Ender Dragon/Hueco Mundo unchanged.
- Retire redundant mastery fragments without deleting save IDs. Reversal Red fragment remains a Hollow Purple crafting component, not a learnable fragment. Targeted recipe audit only; full inventory of datapack recipes still required.
- New additional enchantment/brewing concepts remain proposals. Build and runtime verification pending.


## P3 magical utility expansion — 2026-12-08
- Hollow Purple unlocks automatically at M5 Blue and M5 Reversal Red; crafting recipe and Red fragment reward removed. Existing learned abilities and old item registry IDs are preserved.
- Spiritual Resistance (Awkward Potion + Spirit Gem, 120 seconds, 15 percentage points of supernatural resistance) and Swift Casting (Awkward Potion + Wind Gem, 120 seconds, 15% casting speed) integrate with the existing resistance and eligible windup pathways.
- Spiritual Protection I–IV: armor enchantment, 2 protection points per level, capped at 20 points; supernatural damage only, combined mitigation capped at 80%. Uses protection enchantment exclusivity.
- Magic Sensor: sculk sensor plus four mana gems, detects awakened players and tagged supernatural entities within eight blocks, emits redstone strength 15 while detected or briefly after Magic Pulse. Magic Pulse is harmless utility, crafted from redstone block surrounded by eight mana gems, affects a 9×9×9 region without loading chunks. Magic Redstone Torch: redstone torch + mana gem, toggles once per explicit pulse, persistent powered state. Empowered Torch: torch + mana gem + Fire Gem; maximum vanilla light level 15 and additional flame particles. Both torch variants currently support upright placement.
- Enhanced pickaxe I/II/III: 3×3, 5×3, 5×5 area respectively. Sneak for single-block mining. Extra breaks use normal server player destruction, tool checks and durability; skip block entities, protected blocks and unusually hard blocks.
- Mana Infused Furnace: furnace surrounded by any eight tagged magic materials. Uses ordinary smelting recipes at 8× speed, with only tagged magic materials as fuel (400 burn ticks). New menu and block entity retain vanilla furnace inventory and output handling.
- New values, recipes not fully specified by the user and all asset decisions are initial tuning defaults. Block models reuse existing/vanilla textures; dedicated art, wall-mounted torches, exhaustive spell-path integration and runtime validation remain outstanding.

## P3 Construction and survival infrastructure — 2026-12-08
- Unique original 16×16 mana furnace textures, glowing front, green Magic Redstone Torch texture and particles, dedicated flat item icons for furnace/sensor/torches. Vanilla block lighting remains uncolored.
- Enhanced enchantment now accepts pickaxes, shovels, hoes and axes. Shovels excavate 3×3, hoes till 3×3 using normal item actions, axes fell connected same-species logs upward from stump with nearby foliage; 128-log cap and bounded spread. Sneak opts out; ordinary durability/permission logic is retained.
- One-Way Glass has a directional opaque face and clear other faces. Camouflage variant uses the right-side neighbor as viewed from the opaque face, then left if unsuitable; copies eligible full-block untinted face quads, fallback black. No recursion into other one-way glass. Visual culling, tint-dependent blocks and resource packs require verification.
- Construction discipline: four appended spell IDs (Wall Placement, Floor Placement, Pillar Raise, Fill/Hollow Fill), craftable fragments. All use actual main-hand BlockItems, normal placement checks, no replacing occupied blocks, 32-block range and 256-block cap; wall/floor shift-cast repeats one block higher, fill shift on second mark selects shell. Marks are session-local. Pillar uses first mark's X/Z and two marked heights.
- Storage Seal automatically consolidates and sorts chest, barrel and shulker inventories directly below; preserves stack components, skips unopened loot containers and machine inventories. Double chests are sorted per sealed half. Animal Call attracts nearby eligible farm animals with pathfinding within 12 blocks; redstone disables it.
- Added all associated registry IDs, recipes, item definitions and locale entries. Additional concepts are not implemented. Source and asset registration only, build and visual/runtime acceptance pending.

## P3 farming, signal networks and ritual travel — 2026-12-08
- Gum-Gum Fruit: independent 0.01% roll per vanilla fishing catch and 0.1% per shipwreck treasure chest (formerly 2% per treasure chest). Existing fruits/unlocks preserved. Shipwreck treasure table covers vanilla shipwreck variants, not exclusively submerged wrecks.
- Irrigation Seal: refresh existing farmland to moisture 7 once per second in a 13×13 horizontal footprint, seal level and one below. No tilling or water placement. Redstone disables operation; loaded positions only.
- Growth Lantern: original green crystal lantern, light level 15, one bonus growth stage for one randomly selected eligible immature crop per five seconds within 9×9, two below to one above. Budget is per lantern, not per crop. Redstone disables bonus growth. Standard crops only, not trees or Nether wart.
- Magic Relay: 17×17 horizontal, nine-block vertical coverage per received explicit Magic Pulse. Transaction-wide deduplication prevents cycles and multiple toggles at shared receivers; max 32 relays/cast. Existing sensor entity detection does not generate a magic pulse. No forced chunk loads for relays.
- Waystone ritual: 1,024-block link range (previously 128); 1,536 for Ritual Masters (previously 192). Load recorded endpoints on demand with ownership, reciprocal link, bounds, combat, cooldown and safe-destination checks; no permanent chunk loading. Existing pairs retain IDs. Failed travel attempts rate-limited.
- Three new craftable blocks with original textures, flat icons and loot tables. Numerical defaults and recipes selected for tuning. Compile, asset bake, save/reload, cross-chunk teleportation and multiplayer testing outstanding.

## P3 utility art correction — 2026-12-08
- User-directed style rule: preserve vanilla silhouettes and proportions for supernatural utility variants, recolor the relevant luminous sections rather than redesigning the entire asset. Use the vanilla torch, redstone torch and lantern model families; blast-furnace casing; redstone-lamp relay; recognizable low-profile sculk-style sensor.
- Green emissive relay, lantern, redstone torch and furnace heating aperture; less oversized torch particles. Storage and irrigation seals use transparent circular ritual glyphs on the floor. Inventory icons use corresponding familiar silhouettes; solid blocks use their 3D block models. No gameplay, registry ID or recipe changes in this art pass.
- Runtime model bake, transparency, item display and in-world visual acceptance remain pending. Vanilla lighting remains uncolored.


## P3 ritual-system focus — 2026-12-08
FMA/Alchemy concept is on hold by user direction. Do not implement its equivalent-exchange engine, Gate of Truth or discipline roster before separate approval. Improve existing chalk rituals first.
- Completed 3×3 (8 chalk) and 5×5 (16 chalk) perimeters receive synchronized circle segment states, continuous transparent concentric glyph art and decorative geometry. Incomplete or broken rings return to ordinary marks. Uses existing owner/support/chunk-validation rules. No extra center blocks, ingredient changes, acquisition changes or new ritual tiers. 5×5 leaves center offering tile clear. Largest valid circle wins if layouts overlap. Scheduled validation refreshes visual state; chunk-border rendering, existing saves and overlapping rings need runtime testing. Existing ritual release flash retained.
- Current activation: one Mana Gem + string makes 8 chalk. Same-owner supported perimeter, owner alive in dimension within 10 blocks with build permission; center offering detected automatically, checked with claim hook; success consumes perimeter and one offering, then records first discovery. Eight live ritual discoveries; Holy Water bit retained but retired. No normal craft recipes found at expected paths for four ritual-acquired spells.
- Lava source / Water source / Torch / any Hoe (3×3): create respective Lava Summon, Water Summon, Guiding Light and Till the World fragments. Their spells fill buckets (Water also has special Primordial Tide inventory fill), maintain moving level-14 shoulder light, and till targeted soil or alternate 50×50 field at 72 columns per tick. Lava has free recurring fuel generation; field tilling uses synthetic hoe rather than tool durability and is missing an explicit final placement/break protection event.
- Harvest (3×3 hay bale): one-shot mature CropBlock harvest, radius 6–9 depending on previously discovered stage, Y ±1; replant using one seed from its own drops, otherwise clears the crop. Drops spawn in world. No preflight for useful harvest; offering can be consumed for zero crops.
- Rain (5×5 water source): temporary moisture refresh every second, radius 7–9 and duration 5–8 min based on stage; player must stay in dimension/alive and within 48 blocks for refresh. One transient per-player Rain record; no persistence across restarts. Irrigation Seal now overlaps its purpose.
- Sentry (3×3 amethyst shard): persistent owner-only ward, initial radius 7, checks hostile Enemy entities in bounded area, notifies owner for newly entering hostiles, 45-tick alert throttle. Architect/Master can cycle 4/7/10 or 12 blocks. No output to magic redstone.
- Waystone (3×3 compass twice): owner-only paired seals per dimension; 1024/1536 block linking, reciprocal validation, safe arrival, combat restrictions and on-demand chunk load. One pending coordinate per dimension; no named links, destinations menu or access sharing.
- Proposed next (not implemented): separate construction, ready/armed, activation and result stages; show offering hints and recipe validation; reject empty/blocked operations before consuming; retain reusable infrastructure with material costs; distinct utility roles for Raincaller vs Irrigation Seal, Sentry vs Magic Sensor, and ritual tilling vs Enhanced hoes. Named persistent waystone network, explicit owner access policy; data-driven ritual registry and per-ritual outcome mastery; improve journal and release VFX with unique discipline-specific glyphs. Preserve existing discoveries and stable registry IDs. Do not introduce universal energy.
- Source/model assets reviewed only, no local compilation, shader/model bake, screenshots or runtime acceptance.
