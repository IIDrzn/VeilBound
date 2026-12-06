# Source audit and implementation baseline

Phase 1 follows Tab 1 final authority, PDF pp. 34–39. Matrix work follows in Phase 2. The 20 tab extracts were inventoried against the index and reviewed for phase scope, governing decisions, and shared interfaces. Feature-level atomic traceability is maintained in atomic-requirements.csv. Later tabs still require an individual acceptance audit before edits.

| Tab | Current code or assets | Integration dependency or gap |
| --- | --- | --- |
| 1 Master Integration | Spell, Spellbook, MagicCasting, MagicNetwork, TechniqueProgression, DisciplineStages, VeilCodexScreen | Preserve string IDs and wire ordinals. Book state currently mixes unlocks, mastery, presets, and trial history. |
| 2 Veil Matrix | SpellbookScreen, VeilCodexScreen, MagicClient, ArcanePage, FilterDropdown, RitualJournalScreen | Reuse navigation and book synchronization. Legacy presentation and multiple screens need Phase 2 migration. |
| 3 Fire | FireProgression, ElementalMagic, FurnaceMagic, FireAvatar, ShadowClone, FlameShieldLayer, Fire Gods altar data | Existing Heat and form aliases need Tab 3 reconciliation. Shrine Fuga has separate acquisition and no Fire Heat. |
| 4 Wind | WindTechniques, MagicCasting, TrialAltar, windshorn_spire | Traversal and projectile defense exist. Momentum must stay separate from the Fire resource. |
| 5 Water and Steam | WaterProgression, WaterTechniques, BloodMagic, AdvancedMagic, tidevault | Source priority and bottle lifecycle must reconcile with Water and Steam prerequisites. |
| 6 Earth, Lava and Metal | EarthProgression, ElementalMagic, FracturedTerrain, CurtainVeils | Reuse server terrain permissions and restoration. Audit material conservation and newly required metal. |
| 7 Lightning | StormMagic, DisciplineAwakening, TrialAltar, thunder_summit | Electrical Charge is live and affects casting. Remove in Lightning phase and audit Static Charge interaction. |
| 8 Blood | BloodTechniques, BloodMagic, TendrilLayer, centipede_nest | Reuse tendril state. Blood Vitality and Steam Beam requirements need explicit survival and PvP tests. |
| 9 Curse | AnimeMagic, CursedMagic, ReverseTechnique, FurnaceMagic | Steal is explicitly overridden by Tab 1. Retain curse exposure and unrelated systems until the discipline phase. |
| 10 Hollow | HuecoMagic, HollowProgression, HollowRebirth, HollowMob | Hollow Pressure is live. Shared End void event needs Gravity coordination. |
| 11 Soul Reaper | HollowMagic, Mugetsu, Fullbring, Spellbook, AnimeMagic | Existing sealing spans older features. Tab 11 governs revised seal and restoration. |
| 12 Fullbring | LostBadgeItem, Fullbring, FullbringMantleLayer | Badge Guard is already retired. Confirm migration without changing independently acquired abilities. |
| 13 Quincy | QuincyMagic, Accessories, TrialAltar, Reishi Chapel, Sternritter Sanctum | Numerical Reishi is live. Keep Quincy independent and preserve applicable medallions. |
| 14 Ki | KiMagic, KiProgression, HeavyKi, SaiyanMagic, AscendedMagic, Namek structures | Ki Stage and Control are live and shared by several handlers. Remove together in Ki phase. |
| 15 Gravity | GravityMagic, RotatedGravity, gravity mixins | Trace movement and collision coupling. Coordinate shared End void event and Curse materials. |
| 16 Temporal | TemporalMagic, TimeTechniques | Tab 16 visual-preservation constraint conflicts with Tab 20. Quincy compatibility depends on Ransōtengai. |
| 17 Sharingan | EyeMagic, PhasingPlayer, SpellVisuals Susanoo branch, Kamui dimension | Verify phase cleanup, target returns and stable stage identity. |
| 18 NPCs | MagicMobs, HollowMob, TrialAltar, FireAvatar, ShadowClone, entity renderers and loot tables | AI, reward ownership, equipment and encounter assets are required inside each discipline. |
| 19 Transformations | Form controllers, MagicNetwork, MagicClient, PlayerRendererMixin, model-attached layers | Current controllers and packet lifetimes are heterogeneous. Stage migrations by discipline and check third and first person. |
| 20 Technique VFX | DivergentFistLayer, SpellVisuals, SpellMaterials, SpellDepth, SpellSurfaces, PortalMaterials, shader assets | Existing material and model-attached pipeline is the baseline. Shader compatibility, bloom, dynamic light, and rendered coverage need measured evidence. |

The NeoForge entry point is MaxMod. It registers scroll items from Spell.hasScroll, creative tabs from registered items, entities, structures, and event hooks. Most items have data-driven recipes, recipe advancements and item models. The server cast dispatcher resolves slots with Spellbook and delegates to discipline handlers. Registry-shaped enum ordinals are also serialized on the wire. Player state uses PlayerPersisted compounds, world state uses SavedData or block entities, and server sync uses MagicNetwork. World structures have NBT templates, structure sets, template pools, and biome selectors. Commands and event subscribers must be checked alongside changes in IDs or state. The current checkout has no Git metadata, so Git checkpoints cannot be recorded here.

## Open scope issues

- Tab 16 explicitly preserves current Temporal visuals while Tab 20 requests revisions. Keep both requirements open pending a governing decision.
- The previous request for Infernal skeletal improvements maps to Tab 3 with Tabs 18–20. Black Flame Fuga has no dedicated profile in the current tab extracts. Tab 9 preserves Shrine Fuga and excludes it from Fire Heat. Track the requested variant for the discipline phase without assuming resource or acquisition changes.
- Existing replacement network and save compatibility must be tested before obsolete resource keys are removed. Current readers include EarthProgression calling FireProgression, and separate Quincy, Hollow, Lightning, and Ki consumers. No global mana system is present or introduced.

## Phase 1 reconciliation

All 20 numbered tab extracts cover PDF pages 1–1237 once, in order. The 20-tab source map above still identifies the implementation owners. The current decision register supersedes older text for T11-AM01 and T14-AM01. Those amendments belong to their assigned phases and require no Phase 1 registry or save changes. Phase 2 and Fire code already present in the workspace remains part of the baseline and keeps its open verification status.

| Tab 1 scope | Current implementation and verification handoff |
| --- | --- |
| §§4–10, shared data, identity, mastery and acquisition | `Spell`, `Spellbook`, `TechniqueProgression`, and `DisciplineProgression` remain authoritative. The shipped prerequisite table now rejects retired techniques, impossible credit thresholds, and closed dependency chains. It checks declared technique prerequisites. Recipe ingredients, world availability, relic authorization and conditional encounter gates still require their discipline and final survival audits. |
| §§11–18, casting, resources, modifiers, forms and passives | `MagicNetwork` dispatches player requests against server-owned bindings. `MagicCasting` and existing discipline controllers retain their activation and cleanup rules. `Spellbook` owns mastery and learned passive controls. Existing specialized modifiers and duration formulas stay active until their governing discipline changes them. |
| §§19–23, relics, ownership, movement and terrain | `Accessories`, `Fullbring`, `QuincyMagic`, `TemporalMagic`, `GravityMagic`, and `FracturedTerrain` own the current paths. Ransōtengai, captured Bankai authorization and revised Shikai/Bankai compatibility are later discipline requirements. Tab 1 protects temporal and gravity restraints from Quincy overrides, and allows the specified release with Hollowfication. No code for a universal form exclusion or cleanup policy was added. |
| §§24–28, rendering, world content and trials | `DivergentFistLayer`, `SpellDepth`, `SpellSurfaces`, `TrialAltar` and structure data remain shared entry points. Use the corresponding tabs for geometry, emissivity, release phases and trial content. The Phase 1 input and metadata changes require no new effect assets. |
| §§29–42, immediate core work and compatibility | Steal is retired with its original ordinal reserved. Existing migrated save and embedded-connection evidence is in Phase 1 verification. Rift Pin remains Spatial in the authoritative progression catalog. The Codex and Matrix inherit the previous UI verification. General magic, access to existing techniques, independent Quincy, and the resource and protection policy follow the override register. |
| §§43–48, reporting and final integration | Phase-specific verification records remain required. Full survival reachability, combined balance, all captured Bankai, final resource removal, and rendered coverage of later disciplines belong to their assigned implementation and final reviews. |
