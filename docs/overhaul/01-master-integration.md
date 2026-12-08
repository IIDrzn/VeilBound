# Tab 01 — Master Integration — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/01-master-integration.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/01-master-integration.md` to locate feature sections without rereading completed work.

**Manual testing:** `manual/01-master-integration.md` (source acceptance conditions remain binding; user performs in-game checks).

**Precedence:** Original early sequence is superseded: phase 2 Matrix, phases 3–17 disciplines in numeric order, 18–20 final entity/form/VFX integration, then final integration. Do not re-audit all tabs or require user approval to advance.

---

[T01-P0001]
Veilbound — Master Integration & Core
Changes
1. Objective
Implement a comprehensive overhaul of Veilbound's progression, ability acquisition, mastery,
transformations, relic weapons, visual effects, world integration and user interfaces.

The overhaul must preserve Veilbound's core design philosophies:

- Vanilla Progression++.
- Individual ability mastery.
- Freedom to develop multiple disciplines.
- Flashy, high-quality supernatural combat.
- Meaningful exploration and ability acquisition.
- Distinct discipline identities.
- Advanced procedural visual effects.
- Evolutions that expand existing mechanics.
- Awakenings that significantly alter ability functionality and visual presentation.
- Compatibility with existing Minecraft worlds and player progression.
- Fluidity over rigidity: continuous, interruptible, naturally blended movement, casting and combat.
- Visual fidelity: recognizable silhouettes, materials, articulation and choreography, not generic substitutes.
- Gameplay and visual synchronization: animation, visible contact, range, hit timing, cancellation and recovery reflect authoritative mechanics.
- Quality over quantity: prioritize complete, polished existing systems over additional unfinished content.
- Immersion over interface: communicate abilities through visuals, animation and sound; avoid intrusive move and transformation titles.

These five additions are approved 2026-12-08. The Core Philosophy Audit remediation roadmap is the current highest development priority; see `../status/CORE_PHILOSOPHY_AUDIT.md`.

This is an overhaul of the existing mod, not a complete reconstruction.

Reuse existing infrastructure wherever appropriate.

2. Specification Authority
All supplied discipline reworks must be treated as targeted modifications to the existing mod.

Content that is not explicitly modified or removed must remain unchanged.

Preserve existing:

- Abilities.
- Ability tiers.
- Crafting recipes.
- Acquisition methods.
- Mastery objectives.
- Damage values.
- Energy costs.
- Cooldowns.

[T01-P0002]
- Durations.
- Visual effects.
- Animations.
- Items and accessories.
- Entities.
- Structures.
- Dimensions.
- Rituals.
- Loot tables.
- Configuration options.
- Commands.
- Multiplayer functionality.

Individual rework specifications override existing behavior only where they explicitly define a
change.

Newer explicit instructions override older conflicting instructions.

This Master Integration specification governs shared architecture and implementation
standards. Individual discipline specifications govern discipline-specific gameplay.

Do not silently resolve contradictory gameplay requirements by inventing new mechanics.

Identify and report unresolved conflicts.

3. Implementation Order
Read every supplied rework before beginning implementation.

Implement the overhaul in the following order:

   1. Master Integration & Core Changes.
   2. Fire.
   3. Wind.
   4. Water and Steam.
   5. Earth, Lava and Metal.
   6. Lightning.
   7. Blood.
   8. Curse.
   9. Hollow.
   10.Sword Is Me — Soul Reaper progression.
   11.Fullbring.
   12.Quincy and Wandenreich Medallions.
   13.Ki.
   14.Gravity.

[T01-P0003]
    15.Temporal Magic.
    16.Sharingan and Susanoo.

Quirk is currently an empty placeholder and does not represent an additional rework.

Existing Quirk abilities must remain unchanged unless explicitly modified elsewhere.

Implement each discipline's associated recipes, resources, entities, structures, trials,
progression requirements, animations and visual effects during its corresponding
implementation phase.

Do not postpone all world integration until the end.

Compile and test after every major rework.

4. Initial Source-Code Audit
Before modifying the project, inspect the existing implementation.

Identify:

- Ability registries and stable ability IDs.
- Ability casting handlers.
- Spellbook functionality.
- Veil Codex functionality.
- Mastery storage and progression.
- Discipline progression definitions.
- Existing awakening and transformation controllers.
- Resource systems.
- Player persistent data.
- Networking and synchronization.
- Relic and accessory functionality.
- Ritual systems.
- Trial infrastructure.
- Entity AI.
- Structure generation.
- Loot tables.
- Crafting recipes.
- Procedural rendering infrastructure.
- Shader materials.
- Model-attached rendering layers.
- Existing configuration and administrative commands.

Determine which existing systems can support the requested reworks without replacement.

[T01-P0004]
Identify obsolete systems that are explicitly scheduled for removal.

Do not remove systems simply because their purpose is initially unclear.

Produce an initial dependency and architectural conflict report before beginning substantial
modifications.

5. Shared Architecture
Avoid introducing independent implementations of functionality that should be shared across
disciplines.

Where appropriate, use common infrastructure for:

- Ability registration.
- Acquisition validation.
- Mastery progression.
- Casting validation.
- Energy consumption.
- Supplementary resource consumption.
- Cooldowns.
- Transformation state.
- Passive activation.
- Temporary attribute modifiers.
- Persistent magical effects.
- Projectile ownership.
- Trial eligibility.
- Reward distribution.
- Relic authorization.
- Visual synchronization.
- Player-data migration.

Discipline-specific mechanics may extend shared systems without duplicating their foundational
functionality.

Do not rewrite working infrastructure solely for architectural consistency.

6. Ability Identity and Registry Stability
Preserve existing ability registry IDs wherever possible.

An enhanced ability variant must not automatically become a separate registered ability.

The following should generally share the underlying ability identity:

[T01-P0005]
- Ordinary and awakened variants.
- Ordinary and evolved variants.
- Ordinary Fire and Black Flame variants.
- Static Charge-enhanced Lightning variants.
- Transformation-enhanced projectiles.
- Alternate casting modes.
- Susanoo stages.
- Other explicitly specified ability profiles.

Shared variants must use the same mastery record and cooldown unless a discipline
specification explicitly states otherwise.

Separate techniques such as Quick Kamehameha and Full Power Kamehameha must retain
their independent identities.

Captured Bankai must retain their specified independent mastery and cooldown records.

Avoid duplicate ability entries in the Spellbook and Veil Codex.

7. Ability Progression
Individual ability mastery is the primary foundation of magical progression.

Ability acquisition may depend on:

- Crafting recipes.
- Previously learned abilities.
- Required mastery ranks.
- Environmental conditions.
- Advancements.
- Rituals.
- Relics.
- Entity encounters.
- Structure discovery.
- Trial completion.
- Transformation mastery.
- Permanent progression milestones.

Do not introduce additional generic progression currencies or numerical discipline levels unless
explicitly requested.

Do not introduce permanent class restrictions.

Players must remain capable of developing multiple disciplines.

[T01-P0006]
Preserve existing legitimate attunement or specialization mechanics unless explicitly modified
by a rework.

8. Mastery Architecture
Preserve the existing five-rank mastery structure:

- M1 — Learned.
- M2 — Practiced.
- M3 — Proficient.
- M4 — Mastered.
- M5 — Perfected.

Use existing mastery thresholds and objectives unless a discipline rework explicitly changes
them.

Where a new ability requires standard mastery thresholds and no specialized thresholds are
provided, use the existing standard mastery system.

Specialized mastery objectives take precedence over ordinary casting objectives.

Examples include:

- Successful Black Flash occurrences.
- Qualifying time spent inside Kamui.
- Successful defensive actions.
- Meaningful regeneration.
- Environmental exposure.
- Successful attacks during a transformation.
- Relic-specific combat objectives.

Mastery must represent meaningful use of an ability rather than merely activating it repeatedly.

Preserve legitimate existing Training Dummy and practice functionality.

Prevent mastery duplication caused by:

- Multiple projectiles from one cast.
- Multiple targets affected by one cast.
- Secondary explosions.
- Repeated damage callbacks.
- Lingering damage effects.
- Transformation-enhanced attacks.
- Clone attacks.
- Reflected damage.

[T01-P0007]
- Duplicate network packets.
- Repeated trial reward callbacks.

A single qualifying action should award mastery according to its intended objective.

Do not apply a universal mastery restriction that overrides explicitly defined specialized
objectives.

9. Ability Acquisition Validation
All ability acquisition must be server-authoritative.

Before unlocking an ability:

   1. Validate the requested ability.
   2. Validate the acquisition method.
   3. Validate required items.
   4. Validate required learned abilities.
   5. Validate mastery prerequisites.
   6. Validate environmental and progression conditions.
   7. Confirm the ability has not already been learned.
   8. Commit the unlock and required item consumption as one validated transaction.
   9. Synchronize the updated progression.
   10.Update the Veil Codex.

Failed acquisition attempts must not:

- Consume scrolls or materials.
- Reset mastery.
- Grant partial progression.
- Generate duplicate rewards.
- Produce duplicate unlock notifications.

Automatic unlocks must be evaluated when their relevant prerequisites change.

Do not continuously perform expensive full-registry progression checks every server tick.

Preserve existing administrative unlock functionality where applicable.

10. Cross-Discipline Dependencies
Several reworks intentionally require abilities or materials from other disciplines.

Preserve these dependencies.

[T01-P0008]
Examples include:

- Fire and Water progression converging into Steam.
- Wind techniques contributing to Water and Earth acquisition.
- Wind and Lightning contributing to Chidori.
- Steam contributing to Blood progression.
- Curse contributing to Gravity progression.
- Hollow contributing to Soul Reaper progression.
- Soul Reaper and Hollow converging into Mugetsu.
- Mugetsu leading into Fullbring recovery.
- Hollow materials contributing to Temporal Magic.

Audit all dependencies before implementation.

Ensure that:

- Every required ability exists.
- Every required material remains obtainable.
- Every required mastery rank is achievable.
- Removed abilities are not referenced by acquisition requirements.
- No unintended circular progression requirements exist.
- No discipline requires completing its own final ability before obtaining a foundational
        technique.

Use stable registry references rather than display names for progression dependencies.

11. Shared Casting Architecture
All gameplay-relevant casting must be validated by the server.

Before committing a cast, resolve:

- Ability identity.
- Current mastery.
- Selected casting mode.
- Active transformation.
- Permanent evolution state.
- Enabled passive effects.
- Relic authorization.
- Required energy.
- Supplementary resources.
- Cooldown availability.
- Targeting conditions.
- Environmental requirements.
- Applicable protection rules.

[T01-P0009]
Determine the final casting profile before applying damage, movement, resource consumption
or visual effects.

Commit resource consumption and cooldown activation only according to the ability's intended
successful casting behavior.

Do not consume resources multiple times because an ability creates multiple projectiles,
secondary effects or visual components.

Failed casts must follow their existing intended failure behavior.

Preserve explicitly defined exceptions, such as Fire abilities remaining usable with insufficient
Heat.

Do not force every discipline to use identical resource failure behavior.

12. Resource System Integration
Ordinary magical energy remains the foundational casting resource.

Supplementary resource systems must follow their individual discipline specifications.

Examples include:

- Fire Heat.
- Wind Momentum.
- Environmental Water availability.
- Earth, Lava and Metal material availability.
- Blood Vitality.
- Lightning Static Charge.

These mechanics serve different purposes and must not be implemented as interchangeable
resource meters.

Static Charge is an enhancement mechanic, not a mandatory casting resource.

Momentum is hidden unless its specification explicitly requires a display.

Water and geological material availability must not introduce unnecessary numerical HUD
meters.

Remove obsolete resource systems where explicitly required, including:

- Electrical Charge.
- Numerical Reishi.
- Hollow Pressure.

[T01-P0010]
- Numerical Ki Control.
- Obsolete Ki Stage requirements.

Remove associated obsolete resource displays, progression requirements and synchronization
logic.

Do not remove ordinary magical energy functionality when removing discipline-specific
resources.

13. Modifier Calculation and Stacking
Establish a consistent method of resolving ability modifiers.

Potential modifier sources include:

- Base ability statistics.
- Mastery.
- Permanent evolutions.
- Active transformations.
- Enabled passives.
- Accessories.
- Relic-specific effects.
- Environmental conditions.
- Supplementary resource conditions.
- Temporary status effects.

Apply each legitimate modifier exactly once.

Respect the calculation order explicitly defined in individual discipline specifications.

Do not automatically convert all bonuses into multiplicative stacking.

Do not automatically convert all bonuses into additive stacking.

Preserve existing intended calculation behavior unless a rework specifies otherwise.

Avoid applying the same transformation bonus both through a global modifier and again through
an ability-specific profile.

Ability-specific enhancements may intentionally override or supplement global modifiers.

Ensure that damage, size, cooldowns, movement speed, duration and energy costs cannot
become invalid through unintended stacking.

Report unresolved modifier interactions instead of silently introducing new balancing rules.

[T01-P0011]
14. Transformation Architecture
Use shared transformation infrastructure wherever compatible.

Distinguish between:

- Temporary awakenings.
- Sustained transformations.
- Weapon releases.
- Permanent evolutions.
- Passive enhancements.
- Alternate casting profiles.
- Relic manifestations.
- Multi-stage avatars.

These systems must not automatically receive identical activation or expiration behavior.

Preserve each transformation's specified:

- Activation conditions.
- Startup animation.
- Energy requirements.
- Duration.
- Upkeep.
- Cooldown.
- Ability enhancements.
- Visual appearance.
- Mastery objectives.
- Deactivation conditions.

Transformations must not refresh their duration or bypass cooldowns simply because the player
changes an alternate mode, visual profile or unlocked stage.

15. Transformation Compatibility
Audit existing transformation compatibility rules.

Preserve explicitly intended combinations, including original Shikai or Bankai with
Hollowfication.

Respect incompatibilities defined in individual discipline reworks.

Do not introduce unrestricted stacking of unrelated awakenings.

[T01-P0012]
Do not introduce a universal one-transformation restriction that breaks existing legitimate
combinations.

Represent compatibility through a shared system capable of distinguishing compatible and
incompatible transformation categories.

Permanent evolutions must remain independent of temporary transformation activation unless
their specifications explicitly connect them.

When a transformation ends, remove only the effects and modifiers belonging to that
transformation.

Do not remove unrelated passive effects, accessories or legitimate active abilities.

Produce a compatibility report identifying combinations that require further design decisions.

16. Transformation Mastery Standards
For temporary transformations explicitly using the standardized mastery scaling, apply the
following duration multipliers:

                                                             Upkeep
                        Mastery Duration multiplier
                                                            reduction

                        M1       1.00×                 0%

                        M2       1.15×                 5%

                        M3       1.30×                 10%

                        M4       1.45×                 15%

                        M5       1.60×                 20%

Individual discipline specifications take precedence when they provide different duration or
energy scaling.

Recurring upkeep reductions must not automatically reduce initial activation costs or secondary
ability costs.

[T01-P0013]
Apply activation cost reductions only where explicitly specified.

Permanent evolutions, ordinary sustained releases and specialized transformations must retain
their intended mechanics.

Do not apply standardized temporary transformation duration scaling to permanent progression
states.

17. Enhanced Ability Profiles
Awakenings should enhance existing abilities according to their discipline specifications.

Possible enhancements include:

- Additional projectiles.
- Larger formations.
- Altered attack geometry.
- Increased range.
- Faster startup.
- Improved movement.
- Secondary pressure effects.
- Additional defensive charges.
- Altered targeting.
- Distinct materials and colors.
- Additional articulated components.

Resolve enhanced variants through the underlying ability's casting profile.

Do not register duplicate abilities solely to represent awakened variants.

Enhanced variants must retain the appropriate mastery, cooldown and acquisition relationships.

Secondary effects must not recursively generate additional secondary effects unless explicitly
intended.

Gameplay collision geometry must correspond to the intended enhanced ability dimensions.

Purely cosmetic geometry must not independently inflict damage.

18. Passive Ability Architecture
Establish a shared passive ability system that supports:

- Learned status.
- Mastery.

[T01-P0014]
- Enabled state.
- Persistent progression unlocks.
- Temporary effect application.
- Source-owned modifiers.
- Server synchronization.

Distinguish toggleable passive effects from permanent progression milestones.

A passive's learned status must remain independent of its enabled state.

Disabling a passive must not:

- Unlearn the passive.
- Reset its mastery.
- Remove previously earned progression.
- Relock legitimately learned abilities.
- Remove unrelated effects.
- Reset unrelated cooldowns.

Disabling a passive should stop its toggleable gameplay effects and associated visual effects.

Permanent evolution unlocks must remain recorded even when an associated optional effect is
disabled.

A disabled passive must not continue generating mastery through effects that are no longer
active.

If another ability requires a passive to be actively enabled rather than merely learned, that
requirement must be explicitly defined.

Do not invent additional passive activation requirements.

19. Relic Weapon Architecture
Relic weapons and supernatural accessories must integrate with existing ability systems.

Preserve the distinction between:

- Item ownership.
- Player-bound progression.
- Learned abilities.
- Relic-authorized abilities.
- Active weapon releases.
- Temporary manifestations.
- Permanent progression unlocks.

[T01-P0015]
A relic may authorize an ability without permanently granting that ability through the ordinary
Spellbook.

Do not duplicate mastery records when a player obtains multiple copies of the same supported
relic.

Do not transfer player mastery through item trading unless explicitly specified.

Relic-specific casting must respect:

- Energy requirements.
- Cooldowns.
- Mastery prerequisites.
- Transformation compatibility.
- Targeting restrictions.
- Protection rules.
- Existing ownership requirements.

Use the individual Sword Is Me and Quincy specifications as the authoritative definitions for
Zanpakutō and captured Bankai progression.

Do not merge ordinary spell theft with legitimate Wandenreich Medallion capture mechanics.

20. Soul Reaper and Quincy Scope Overrides
Soul Reaper progression ends at the completion of Fullbring.

Do not introduce:

- Thousand-Year Blood War Shinigami progression.
- True Zanpakutō.
- True Shikai.
- True Bankai.
- Horn of Salvation.
- Getsuga Jūjishō.
- Fullbring-enhanced Zanpakutō.
- Permanent Fullbring buffs to Soul Reaper abilities.
- Additional post-Fullbring Shinigami evolutions.

Fullbring restores the original spiritual powers according to the supplied Sword Is Me and
Fullbring specifications.

Preserve existing legitimate Fullbring abilities.

Quincy remains an independent discipline.

[T01-P0016]
Removing Thousand-Year Blood War Shinigami progression does not remove:

- Vollständig.
- Antithesis.
- Ransōtengai.
- Wandenreich Medallions.
- Senbonzakura Kageyoshi.
- Hihiō Zabimaru.
- Jakuhō Raikōben.
- Daiguren Hyōrinmaru.

Do not introduce Quincy mastery prerequisites into Soul Reaper progression unless explicitly
requested by a newer specification.

21. Persistent Effects and Modifier Ownership
Every temporary gameplay effect should have an identifiable source and owner.

This includes:

- Movement restrictions.
- Damage resistance.
- Flight authorization.
- Attribute modifiers.
- Defensive barriers.
- Damage-over-time effects.
- Temporary terrain.
- Summoned constructs.
- Transformation effects.
- Passive effects.
- Relic manifestations.

When an effect expires or becomes invalid, remove only the state owned by that effect.

Do not globally reset player attributes.

Do not remove unrelated status effects.

Audit cleanup behavior when:

- An ability expires.
- A transformation ends.
- A passive is disabled.

[T01-P0017]
- A player dies.
- A player disconnects.
- A player changes dimensions.
- An entity becomes invalid.
- A relic is unequipped.
- A chunk unloads.
- The server reloads or restarts.

Preserve persistent effects that are explicitly intended to survive these events.

22. Movement Restriction Compatibility
Movement restrictions must distinguish their originating systems.

Examples include:

- Ordinary Slowness.
- Temporal Magic.
- Gravity Magic.
- Physical restraint.
- Transformation restrictions.
- Ability-specific movement limitations.

Ransōtengai may counteract only its qualifying ordinary movement penalties.

It must not globally negate movement restrictions.

Temporal and Gravity restrictions must remain effective even when Ransōtengai or Vollständig
is active.

Overlapping movement effects must expire independently.

Removing one effect must not incorrectly remove another.

23. Temporary Terrain and Environmental Interaction
Earth, Lava, Water and other terrain-interacting abilities must respect existing world protection
and terrain modification rules.

Temporary magical blocks and constructs must not create unintended resource duplication.

Where applicable:

- Record original block states.
- Track temporary block ownership.

[T01-P0018]
- Restore temporary terrain according to its intended duration.
- Avoid overwriting legitimate player modifications during restoration.
- Prevent temporary magical blocks from becoming unlimited casting resources.
- Prevent unintended block drops.
- Respect protected regions and existing terrain-damage settings.

Purely cosmetic debris must not remove real world blocks.

Preserve legitimate existing terrain manipulation and mining functionality.

24. Visual Effects Standards
Visual quality is a primary feature of Veilbound.

Use existing procedural rendering systems wherever possible.

Divergent Fist and other advanced existing effects should serve as architectural references for
new supernatural materials.

New major effects should use appropriate combinations of:

- Actual three-dimensional procedural geometry.
- Curved surfaces.
- Layered meshes.
- Animated internal materials.
- Emissive boundaries.
- Shader-based apparent depth.
- View-dependent parallax.
- Curved energy ribbons.
- Articulated appendages.
- Rotating formations.
- Model-attached geometry.
- Animated material currents.
- Controlled particle emission.
- Localized distortion where supported.

Do not represent major abilities exclusively through ordinary particles or flat billboard textures
when their specifications require three-dimensional formations.

Preserve each discipline's distinct material identity.

Fire should not resemble recolored Water.

Blood should not resemble recolored Fire.

[T01-P0019]
Lightning should not resemble generic glowing ribbons.

Quincy geometry should remain distinct from Ki energy.

Use the individual visual specifications as the authoritative definitions for appearance.

25. Animation and Model Integration
Major supernatural manifestations should have appropriate animation phases:

   1. Formation.
   2. Assembly or concentration.
   3. Activation or release.
   4. Sustained behavior where applicable.
   5. Impact where applicable.
   6. Dissipation.

Animation timing must correspond to actual gameplay timing.

Do not introduce unnecessary casting delays solely to accommodate visual effects.

Model-attached manifestations must follow the player's animated body.

Support appropriate:

- Standard player models.
- Slim player models.
- First-person rendering.
- Third-person rendering.
- Limb animation.
- Head rotation.
- Movement interpolation.
- Equipment rendering.
- Transformation-specific model replacement.

Preserve the player's appearance unless a specification explicitly requires replacing or covering
it.

Do not change gameplay hitboxes solely because cosmetic geometry extends beyond the
player.

Large manifestations such as Susanoo must follow their dedicated collision, positioning and
camera requirements.

26. Rendering Performance

[T01-P0020]
The server should synchronize gameplay-relevant visual parameters rather than transmitting
complete procedural meshes.

Generate appropriate visual geometry client-side.

Use:

- Reusable mesh buffers.
- Material batching.
- Distance-based geometry resolution.
- Frustum culling.
- Partial-tick interpolation.
- Bounded particle counts.
- Bounded translucent layers.
- Appropriate render distances.
- Deterministic visual seeds where useful.

Avoid uncontrolled per-frame object allocation.

Avoid unnecessary shader recompilation.

Avoid generating independent gameplay entities solely to represent cosmetic mesh segments.

Large awakenings and multiple simultaneous spell effects must remain reasonably performant
in multiplayer.

Preserve existing working rendering infrastructure unless modification is required.

27. World Generation and Material Availability
Every discipline must remain integrated with Minecraft survival progression.

Preserve the relevance of:

- Mining.
- Crafting.
- Exploration.
- Farming.
- Vanilla materials.
- Nether exploration.
- End exploration.
- Vanilla boss progression.

Implement new ores, materials, structures and entities according to their individual
specifications.

[T01-P0021]
Preserve existing world generation unless explicitly modified.

Do not impose universal vanilla progression gates on every discipline.

Ensure all newly required materials have legitimate survival acquisition methods.

Audit:

- Ore generation.
- Biome restrictions.
- Dimension restrictions.
- Mining tool requirements.
- Loot tables.
- Entity drops.
- Structure placement.
- Recipe dependencies.
- Trial rewards.

Do not silently invent structure rarity or material drop probabilities when a specification leaves
them unresolved.

Use existing compatible values where appropriate and report any required new design
decisions.

28. Trial and Encounter Integration
Reuse existing Trial Altar and encounter infrastructure wherever compatible.

Trials must support their specified:

- Entry requirements.
- Preparation periods.
- Enemy waves.
- Boss phases.
- Arena restrictions.
- Contribution tracking.
- Individual progression.
- Rewards.
- Retry conditions.

Validate eligibility before granting progression rewards.

Do not grant duplicate rewards through repeated callbacks or multiplayer participation.

Preserve legitimate cooperative progression.

[T01-P0022]
NPC abilities must not depend on ordinary player mastery unless explicitly intended.

NPC casting must respect its own configured combat behavior.

Ensure newly introduced encounters remain compatible with existing world protection systems.

29. Existing Content Preservation
The following disciplines and systems do not receive additional redesigns unless explicitly
modified by a supplied specification:

- General Magic.
- Shadow Magic.
- Vampire.
- Hamon.
- Independent Spatial Magic.
- Existing Quirk abilities other than Steal.
- Black Whip.
- Shattered Observatory.
- Existing rituals.
- Existing accessories.
- Existing independent techniques.
- Existing administrative functionality.
- Training Dummy.
- Curtain systems.
- Replay functionality.

Rift Pin remains part of independent Spatial Magic.

Sharingan-specific techniques move into the dedicated Sharingan discipline according to its
rework.

Do not remove abilities simply because they are absent from the new discipline documents.

Audit existing registered content before making removal decisions.

30. Remove Steal
Completely remove Steal from Veilbound.

Remove:

- The ability.
- Its crafting recipe.
- Its scroll.

[T01-P0023]
- Its acquisition methods.
- Its mastery objectives.
- Its Veil Codex entries.
- Its discipline references.
- Its associated casting logic.
- Its dedicated visual effects.
- Its localization entries.
- Its dedicated networking handlers.
- Spell theft mechanics.
- Stolen scroll generation mechanics.

Safely remove Steal from existing players':

- Learned abilities.
- Equipped ability slots.
- Selected abilities.
- Saved mastery data.
- Active casting state.
- Relevant persistent progression records.

Handle existing Steal scrolls and obsolete registry references without causing crashes or world-
loading failures.

Use an appropriate compatibility or migration mechanism for obsolete saved items.

Do not leave Steal obtainable or usable through legacy data.

Preserve shared assets and functionality used by unrelated abilities.

Do not remove legitimate Wandenreich Medallion capture functionality.

Bankai capture is an independent relic mechanic and is not part of ordinary Steal functionality.

Do not replace Steal with another ability.

Do not introduce an ability-copying system.

Compile the project after removal and check for remaining functional references.

Necessary migration references may remain solely for backward compatibility.

31. Veil Codex Navigation Rework
Refine the Veil Codex interface.

[T01-P0024]
Replace the existing back-and-forth discipline navigation arrows with a discipline dropdown
menu.

The dropdown must:

- Display registered disciplines.
- Allow direct selection of any displayed discipline.
- Clearly indicate the selected discipline.
- Support newly registered disciplines automatically.
- Avoid hardcoded discipline counts.
- Remain usable as additional disciplines are introduced.
- Support scrolling when necessary.

Selecting a discipline should update its displayed progression information.

Do not require players to cycle through unrelated disciplines.

Preserve existing ability information and functionality.

32. Technique Path Default Page
Make the Technique Path page the default page of the Veil Codex.

When opening the Codex, players should initially see the progression path rather than an
individual ability information page.

The Technique Path should clearly communicate:

- Foundational abilities.
- Progression branches.
- Mastery prerequisites.
- Required materials.
- Trial requirements.
- Relic requirements.
- Automatic unlocks.
- Evolutions.
- Awakenings.
- Final techniques.

Players must still be able to select individual abilities to inspect their detailed information.

Returning from an individual ability page should restore the appropriate discipline progression
context.

Do not remove individual ability pages.

[T01-P0025]
33. Veil Codex Help Button
Add a clearly visible “?” button to the Veil Codex.

Activating it should open a compact help panel explaining the available interface controls.

Explain:

- Discipline selection.
- Technique Path navigation.
- Individual ability pages.
- Mastery displays.
- Acquisition requirements.
- Progression indicators.
- Locked and unlocked ability states.
- Existing navigation controls.
- Other applicable Codex buttons.

Use the actual implemented controls when generating explanations.

Do not include instructions for obsolete or removed buttons.

The help panel should be dismissible without closing the entire Codex.

Opening or closing the help panel must not alter player progression or selected abilities.

34. Veil Codex Data Integration
The Veil Codex must display authoritative progression information.

Avoid maintaining separate hardcoded prerequisite definitions for the interface.

Where possible, derive displayed information from the same progression definitions used by
server-side acquisition validation.

Display appropriate:

- Ability names.
- Descriptions.
- Tiers.
- Current mastery.
- Mastery objectives.
- Mastery progress.
- Crafting recipes.
- Required abilities.

[T01-P0026]
- Required mastery ranks.
- Trial requirements.
- Environmental requirements.
- Missing prerequisites.
- Transformation relationships.
- Relic acquisition requirements.

Update all discipline paths during their respective reworks.

Remove obsolete progression stages and resource requirements.

Do not create duplicate entries for ordinary and enhanced variants that share one ability identity.

Relic-authorized techniques should be represented appropriately without incorrectly implying
ordinary Spellbook acquisition.

35. Spellbook Sorting Simplification
Remove unnecessary Spellbook sorting options.

Inspect existing sorting controls and determine which options provide meaningful functionality.

Remove redundant sorting controls that unnecessarily crowd the interface.

Preserve useful existing sorting and search functionality.

Do not introduce additional sorting categories without a clear purpose.

Do not remove access to abilities while simplifying sorting.

Preserve existing ability selection and equipped-slot functionality.

36. Spellbook Filter Reduction
Remove filters that contain three or fewer associated spells.

Determine filter visibility dynamically from the relevant ability collection.

Do not hardcode the current number of abilities within a discipline.

When additional abilities are introduced, qualifying filters should become available automatically.

When abilities are removed, filters that no longer meet the minimum size should disappear
automatically.

[T01-P0027]
Removing a filter must not remove or hide its associated abilities from the general Spellbook
view.

The general unfiltered view must continue providing access to all appropriate learned abilities.

If the currently selected filter becomes invalid, return to an appropriate general view.

Preserve search functionality and other legitimate navigation mechanisms.

37. Spellbook Passive Toggles
Add a toggle button for passive abilities in the Spellbook.

The toggle must clearly communicate whether the passive is enabled or disabled.

The player must be able to change the enabled state of learned toggleable passives.

Passive toggles must:

- Be server-authoritative.
- Persist across sessions.
- Synchronize correctly in multiplayer.
- Apply or remove only the passive's owned effects.
- Preserve learned status.
- Preserve mastery.
- Preserve permanent progression unlocks.
- Support newly registered toggleable passives automatically.

Do not allow players to activate unlearned passives.

Do not require players to equip passive abilities into ordinary active casting slots solely to toggle
them.

Permanent progression milestones that are not intended to be disabled must be distinguished
from toggleable passive effects.

Existing learned passives should preserve their previous effective behavior when migrating to
the new system.

Do not unexpectedly disable all existing passives during migration.

38. HUD Integration
Update the HUD as discipline resource systems are revised.

[T01-P0028]
Remove obsolete displays associated with removed resource systems.

Implement the Fire Heat HUD according to the Fire specification.

Do not introduce a visible Momentum meter.

Do not introduce unnecessary Water, Earth, Lava or Metal resource meters.

Do not introduce replacement numerical meters for removed Reishi, Hollow Pressure or Ki
Control systems.

Preserve existing ordinary energy displays and unrelated HUD functionality.

Ensure temporary transformation displays accurately represent their current duration and state.

Do not clutter the HUD with permanent progression information that belongs in the Veil Codex.

39. Multiplayer and Networking
All gameplay-relevant state must remain server-authoritative.

Clients may request:

- Ability activation.
- Alternate casting modes.
- Passive toggles.
- Relic activation.
- Transformation changes.
- Valid interface actions.

The server must validate requests before modifying gameplay state.

Do not trust client-provided:

- Mastery ranks.
- Learned abilities.
- Damage values.
- Resource quantities.
- Cooldown availability.
- Transformation eligibility.
- Relic authorization.
- Trial completion.
- Progression rewards.

Synchronize relevant state after successful changes.

[T01-P0029]
Prevent duplicate packets from producing duplicate casts, rewards or resource consumption.

Ensure nearby players receive appropriate visual information for supernatural manifestations.

Do not send unnecessary full-state synchronization every tick.

40. Player-Data Migration
Maintain compatibility with existing worlds and player progression.

Preserve legitimate:

- Learned abilities.
- Mastery ranks.
- Accumulated mastery progress.
- Equipped abilities.
- Spellbook selections.
- Relic ownership.
- Permanent evolution unlocks.
- Trial completion.
- Ritual progression.
- Quest progression.
- Existing configuration.

Players who legitimately learned an ability before its acquisition requirements changed should
retain it unless a specification explicitly requires removal or temporary sealing.

Do not retroactively lock learned abilities simply because their new prerequisites are unmet.

Explicit narrative sealing mechanics, such as Mugetsu, must follow their dedicated
specifications.

Remove obsolete saved resource values where appropriate.

Safely migrate renamed disciplines, replaced abilities and revised progression states.

Migration must be:

- Server-authoritative.
- Backward-compatible.
- Idempotent.
- Safe to execute repeatedly.
- Resistant to duplicate reward generation.

Do not reset all player progression as a shortcut.

[T01-P0030]
41. Configuration and Administrative Compatibility
Preserve existing configuration options and administrative commands wherever compatible.

New configurable gameplay values should use existing configuration infrastructure where
appropriate.

Avoid scattering duplicate balancing constants across unrelated classes.

Keep ability definitions and configurable values organized.

Remove obsolete configuration entries only when their associated systems are explicitly
removed.

Preserve compatibility with existing administrative ability unlocks and testing functionality.

Do not introduce unrestricted client-side administrative behavior.

42. Protection System Compatibility
All reworked abilities must respect applicable existing protection systems.

This includes existing Curtain functionality, PvP restrictions, targeting restrictions, terrain
protection and trial arena rules.

New movement abilities, projectiles, summons, relic attacks and large transformations must not
bypass protection rules simply because they use new handlers.

Preserve legitimate exceptions explicitly supported by the existing mod.

43. Implementation Checkpoints
After each discipline rework:

   1. Compile the project.
   2. Verify registry integrity.
   3. Verify crafting recipes.
   4. Verify acquisition prerequisites.
   5. Verify mastery progression.
   6. Verify resource consumption.
   7. Verify cooldown behavior.
   8. Verify transformation behavior where applicable.
   9. Verify visual synchronization.
   10.Verify associated structures and encounters.

[T01-P0031]
    11.Verify player-data migration.
    12.Verify Veil Codex information.
    13.Verify unrelated content remains functional.

Resolve identified compilation failures and critical regressions before proceeding.

Maintain a functional project throughout the overhaul.

Do not defer all testing until every discipline has been implemented.

44. Final Survival Progression Audit
After completing all reworks, audit the entire survival progression graph.

Verify that:

- Every intended survival ability is obtainable.
- Every required material is obtainable.
- Every crafting recipe uses valid registered ingredients.
- Every mastery prerequisite references a valid ability.
- Every required trial is accessible.
- Every required entity can be encountered.
- Every required structure generates appropriately.
- Every automatic unlock can trigger.
- Every permanent evolution can be acquired.
- Every awakening can be acquired.
- Every relic has its intended acquisition method.
- No unintended circular progression dependencies exist.
- No removed ability remains a prerequisite.

Verify progression in both newly created worlds and migrated existing worlds where possible.

45. Final Balancing Audit
Review the combined gameplay balance after implementation.

Compare:

- Damage output.
- Energy efficiency.
- Cooldowns.
- Casting startup.
- Effective range.
- Area coverage.

[T01-P0032]
- Mobility.
- Defensive effectiveness.
- Resource availability.
- Mastery difficulty.
- Transformation duration.
- Acquisition difficulty.
- Trial difficulty.

Do not automatically rebalance all disciplines to produce identical performance.

Disciplines should retain distinct strengths, weaknesses and gameplay identities.

Identify unintended dominant combinations, infinite resource loops, excessive modifier stacking
and progression exploits.

Report significant balancing concerns before introducing substantial unrequested numerical
changes.

> Manual acceptance/report section relocated to `manual/01-master-integration.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

48. Final Implementation Directive
Treat this document as the governing integration specification for the entire Veilbound overhaul.

Implement the immediate core changes first:

[T01-P0034]
   1. Audit the existing source and supplied specifications.
   2. Establish or adapt necessary shared infrastructure.
   3. Completely remove Steal.
   4. Rework Veil Codex navigation.
   5. Add the Codex help button.
   6. Make Technique Path the default page.
   7. Simplify Spellbook sorting.
   8. Remove unnecessary small filters.
   9. Implement passive toggles.
   10.Verify migration and multiplayer compatibility.
   11.Compile and test.

Proceed through the remaining discipline specifications in the established implementation order.

Implement discipline-specific systems when their corresponding rework is reached.

Do not prematurely implement every future mechanic during the initial core phase.

Do not rebuild the entire mod from scratch.

Do not remove unspecified content.

Do not introduce unrequested abilities, transformations, progression currencies or balancing
changes.

Maintain a functional, expandable and coherent codebase throughout implementation.

The final result should preserve Veilbound's existing identity while integrating all specified
progression, gameplay and visual improvements into one consistent supernatural Minecraft
experience.

Revised Implementation Order — Veil Matrix First
After completing Master Integration & Core Changes, implement the Veil Matrix interface
overhaul and expanded rebrand before beginning individual discipline overhauls.

The Veil Matrix is foundational infrastructure for the entire mod rather than a final cosmetic
overhaul.

Implement the Matrix using the existing registered gameplay content initially. Do not prematurely
implement future discipline mechanics.

All Matrix systems must be data-driven and capable of adapting to subsequent discipline
changes without requiring substantial interface rewrites.

[T01-P0035]
During each individual discipline overhaul, complete its integration with:

- Technique Fragments and item textures.
- Technique icons.
- Veil Codex progression paths.
- Mastery indicators and objectives.
- Veil Archive entries and discovery conditions.
- Titles and achievements.
- Progression notifications.
- Discipline-specific resource warnings.
- Battle HUD components.
- Transformation and passive information.
- Equipment and relic interactions.
- Relevant quest, ritual and trial information.

A discipline is not considered complete until its gameplay mechanics and Veil Matrix integration
are both implemented and tested.

After all discipline overhauls are complete, perform a final Matrix refinement pass to resolve
layout issues, improve visual consistency, optimize performance and verify that every interface
accurately reflects the completed gameplay systems.

Do not rebuild the Matrix during this final pass unless a demonstrated architectural problem
requires it.

Preserve existing gameplay functionality throughout development. Compile and test after every
major implementation stage.

Final Specification Authority and Implementation Sequence
Read every supplied overhaul specification before beginning implementation.

Implement the specifications in their supplied order, beginning with Master Integration & Core
Changes, followed by the Veil Matrix interface and rebrand, followed by each individual
discipline.

Temporal Magic is implemented between Gravity and Sharingan.

The Veil Matrix must be implemented as reusable, data-driven infrastructure before individual
discipline overhauls begin.

During each discipline overhaul, complete its gameplay mechanics, acquisition requirements,
world content, visual effects, Technique Fragment presentation, Matrix integration, Codex paths,
Archive entries, achievements, titles and notifications.

[T01-P0036]
The following decisions override older conflicting instructions:

- Completely remove Steal.
- Rename ordinary spell scrolls to Technique Fragments while preserving registry
      compatibility.
- Rename the Spellbook to Veil Matrix.
- Retain Veil Codex as the technique progression section.
- Leave complete crafting recipe presentation to JEI.
- Do not introduce a universal magical energy system or energy HUD. Preserve existing
      internal energy mechanics only where they actually exist.
- Use the revised Soul Reaper specification as the authority for Mugetsu sealing and
      Fullbring spiritual restoration.
- Keep Quincy independent of Soul Reaper progression.
- Preserve all explicitly unchanged gameplay content.
- Do not introduce additional abilities, resources or transformations to resolve architectural
      conflicts.

Implement shared cross-discipline infrastructure before dependent disciplines require it.

Where a discipline depends on a later discipline's implementation, establish the necessary
shared interface or event hook without prematurely implementing the later discipline's complete
gameplay rework.

Compile, test and create a version-control checkpoint after every major implementation phase.

After all disciplines are complete, perform a final integration pass covering Matrix refinement,
survival progression, multiplayer synchronization, migration, performance, accessibility and
cross-discipline compatibility.

Report unresolved conflicts before making unrequested gameplay decisions.

Specification Precedence
The Final Specification Authority and Implementation Sequence section of Master Integration
takes precedence over all conflicting instructions contained within the individual discipline and
Veil Matrix specifications.

Individual discipline specifications remain authoritative for their respective gameplay mechanics
unless explicitly overridden by this section.

Older terminology, implementation timing, removal instructions and conflicting progression
requirements must not override the final decisions established here.

Document order determines implementation sequence, not specification authority.

[T01-P0037]
Do not interpret a later document as automatically overriding Master Integration's final
decisions.

If an unresolved contradiction remains, report it before implementing the affected mechanic. Do
not invent a compromise or silently select one interpretation.

Phase 18 — Consolidated NPC and Entity Overhaul
After completing Sharingan and Susanoo, implement Tab 18: Complete NPC, Entity and
Encounter Overhaul.

All entities required by earlier discipline specifications must already be functional before this
phase.

Tab 18 consolidates and finalizes their models, textures, animations, combat profiles, health,
passives, technique usage, boss phases and Archive integration.

Read Tab 18 before beginning individual discipline development so that shared entity
infrastructure and newly introduced NPCs can be designed consistently from the beginning.

Do not postpone required progression entities until Phase 18.

After Phase 18, proceed to final world integration, survival balancing, multiplayer verification,
performance optimization and release testing.

Mandatory Cross-Reference — Tab 19
Tab 19, Transformation Architecture, Form Modeling & Visual Implementation Standards, is a
mandatory reference throughout the entire implementation process.

Read Tab 19 before beginning any individual discipline rework.

Whenever a discipline contains a transformation, awakening, evolution, alternate form, spiritual
manifestation or temporary model replacement, implement its appearance according to the
corresponding Tab 19 blueprint during that discipline's implementation phase.

Do not postpone model construction, shaders, animation, attachment systems or form-specific
visual verification until the final review.

Implement shared transformation rendering infrastructure when first required and extend it
throughout subsequent discipline phases.

The individual discipline specifications remain authoritative for gameplay. Tab 19 is authoritative
for transformation presentation and technical visual construction.

[T01-P0038]
After completing Tab 18, perform the comprehensive Tab 19 review to identify and correct
remaining visual inconsistencies, compatibility problems, incomplete assets and performance
issues.

Do not mark a form visually verified without inspecting its actual rendered implementation.

Where Tab 19 contains proposed visual dimensions, geometry budgets or animation
construction details, adapt them to the existing architecture without introducing unauthorized
gameplay changes.

Mandatory Cross-Reference — Tabs 18, 19 and 20
Tabs 18, 19 and 20 establish shared production standards for Veilbound's entities,
transformations and technique visual effects.

Read all three tabs before beginning individual discipline implementation.

Tab 18 — NPC and Entity Reworks

Reference whenever implementing or modifying an NPC, boss, summon, trial guardian or other
custom entity.

Tab 19 — Transformation Architecture

Reference whenever implementing or modifying a player transformation, awakening, evolution,
alternate form or supernatural manifestation.

Tab 20 — Technique VFX Architecture

Reference whenever implementing, modifying or reviewing any technique or supernatural visual
effect.

This includes ordinary techniques, enhanced variants, awakened variants, ultimates, passive
effects, relic techniques, NPC techniques and existing abilities outside the primary discipline
reworks.

The existing Divergent Fist implementation is the minimum technical and visual benchmark for
applicable supernatural rendering.

All techniques intended to glow must possess genuine emissive rendering. Use appropriate
bloom and temporary environmental illumination where technically supported.

Preserve dark internal material for techniques such as Black Flame, Divergent Fist, Mugetsu
and Gravity.

[T01-P0039]
Do not substitute bright textures for emissive materials.

Do not postpone geometry, shaders, animation, glow, impact effects or visual verification until
the final review.

Each discipline implementation must include its corresponding entity, transformation and
technique visual requirements before proceeding to the next discipline.

Extend shared rendering infrastructure throughout development.

Preserve the existing Divergent Fist appearance and regression-test it whenever shared
rendering systems change.

Individual discipline specifications remain authoritative for gameplay.

Tabs 18, 19 and 20 govern their respective approved entity and visual implementation
requirements without introducing unauthorized gameplay changes.

After completing the individual discipline reworks:

   1. Complete the Tab 18 NPC and entity review.
   2. Complete the Tab 19 transformation review.
   3. Complete the Tab 20 technique VFX review.
   4. Perform final cross-discipline integration, survival balancing, performance testing and
       release verification.

Maintain a complete technique visual coverage manifest.

Do not mark a technique visually verified without inspecting its actual rendered implementation.

Report unsupported rendering capabilities, incomplete visual assets and unverified effects
explicitly.
