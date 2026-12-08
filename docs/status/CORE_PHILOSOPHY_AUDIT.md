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
