# Tab 03 — Fire — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/03-fire.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/03-fire.md` to locate feature sections without rereading completed work.

**Applicable production profiles:** `blueprints/03-fire.md` (targeted original entity/form/VFX excerpts; read the relevant feature only). Shared renderer/AI details are indexed in `REFERENCE_MAP.md`.

**Manual testing:** `manual/03-fire.md` (source acceptance conditions remain binding; user performs in-game checks).

Use Technique Fragment and Veil Matrix terminology without changing stable IDs. Preserve only actual existing internal energy mechanics; do not introduce a universal energy system or HUD.

---

[T03-P0110]
Veilbound — Fire Discipline Overhaul
1. Objective
Overhaul the existing Fire discipline into a complete progression system centered around Heat
management, environmental interactions, individual ability mastery, passive abilities, Infernal
Manifestation and Black Flame evolution.

The discipline should reward mastery and specialization while remaining integrated with
Minecraft's survival progression.

Inspect the existing Fire implementations before making changes. Reuse existing ability
handlers, rendering systems, procedural geometry, animations and networking wherever
possible.

2. Ability Acquisition
Update Fire ability acquisition according to the following table.

         Ability            Tier             Acquisition                   Prerequisites

   Fireball             D          Existing crafting recipe         None

   Fire Palm            D          Automatic unlock                 Fireball M2

                                   Diamond Sword + 2 Fire
   Flame Blade          C                                           Fire Palm M2
                                   Gems

                                   Swiftness Potion + 2 Fire
   Speed Demon          B                                           Flame Blade M2
                                   Gems

[T03-P0111]
   Flame Mirage       B           Existing crafting recipe       None

                                  2 Fire Gems + Blaze Rod +
   Fire Clone         B                                          Flame Mirage M2
                                  Armor Stand

   Flame Shield       B           Automatic unlock               Flame Blade M3

                      Existing
   Super Nova                     Existing crafting recipe       Fireball M5
                      tier

   Infernal           Existing                                   Any five active Fire abilities
                                  Automatic unlock
   Manifestation      tier                                       at M3

Preserve existing crafting recipes wherever a replacement recipe has not explicitly been
specified.

Acquisition Rules

- Validate all acquisition requirements server-side.
- Automatically evaluate mastery-based unlocks whenever relevant mastery changes.
- Do not require crafting for abilities designated as automatic unlocks.
- Passive abilities and transformations do not count toward active Fire ability mastery
      requirements.
- Preserve existing learned abilities and mastery during player-data migration.
- Update the Veil Codex to reflect all revised acquisition requirements.
- Preserve existing ability registry IDs wherever possible.

3. Heat Resource System
Heat is the primary supplementary resource used by Fire abilities.

Heat exists alongside the existing magical energy system and does not replace ordinary energy
requirements.

3.1 Heat Properties

[T03-P0112]
                                     Property                Value

                         Maximum capacity              100

                         Minimum capacity              0

                         Natural decay                 None

                         Storage type                  Floating-point

                         Normal Fire base cost         10

                         Black Flame base cost         20

                         Logout persistence            Enabled

                         Dimension change
                                                       Enabled
                         persistence

                         Death persistence             Disabled

Heat must be server-authoritative.

Clamp Heat between 0 and 100 at all times.

Heat generation and consumption must be calculated server-side, with synchronized client-side
HUD values.

3.2 Environmental Heat Generation
Players generate Heat when exposed to qualifying environmental conditions.

Environmental Heat generation does not require Infernal Heart to be unlocked.

[T03-P0113]
                                                             Heat per
                           Environmental condition
                                                             second

                          Within range of fire          2

                          Standing on a magma
                                                        3
                          block

                          Within range of lava          4

                          Player is burning             10

                          Player is submerged in
                                                        15
                          lava

Environmental Detection Rules

- Use a four-block environmental detection radius.
- Evaluate environmental conditions continuously on the server.
- When multiple conditions apply, use only the strongest environmental generation rate.
- Environmental generation stacks with passive Heat generation.
- Do not add together multiple nearby fire or lava sources.
- Optimize environmental block detection to avoid unnecessary block scanning every tick.
- Do not exceed maximum Heat capacity.

At 20 TPS, convert generation rates into their corresponding per-tick values.

3.3 Mastery-Based Heat Discounts
Individual Fire ability mastery reduces the Heat requirement of that ability.

Each mastery advancement after M1 reduces the base Heat cost by an additional 5%.

Discounts are additive rather than compounded.

                               Discoun      Normal Fire        Black Flame
                     Mastery
                                  t            cost                cost

[T03-P0114]
                     M1          0%      10                 20

                     M2          5%      9.5                19

                     M3          10%     9                  18

                     M4          15%     8.5                17

                     M5          20%     8                  16

Use the following calculation:

finalHeatCost = baseHeatCost × (1 - 0.05 × (masteryRank - 1))

Determine the Flame type before applying mastery discounts.

Do not round Heat costs to integers.

3.4 Insufficient Heat
Fire abilities remain usable when the player does not have sufficient Heat.

Sufficient Heat

- Consume the calculated Heat cost.
- Execute the ability at full strength.

Insufficient Heat

- Consume all remaining Heat.
- Reduce ability damage by 50%.
- Reduce applicable ability geometry and size by 50%.
- Preserve ordinary mastery credit.

Zero Heat

- Allow the ability to activate if all other casting requirements are satisfied.
- Apply the same 50% damage and size penalties.

The insufficient-Heat penalty must be applied after awakening enhancements.

[T03-P0115]
For example, an awakened Fireball with twice its normal projectile size returns to its ordinary
projectile size when cast with insufficient Heat.

Do not apply the size penalty twice to the same geometry.

3.5 Heat Consumption Rules
- Consume Heat only after successful ability activation.
- Consume Heat once per activation.
- Multi-projectile abilities do not consume Heat separately for each projectile.
- Summoned entities do not independently consume Heat.
- Secondary explosions, flame fields, trails and retaliation effects do not consume
        additional Heat.
- Passive abilities do not consume Heat.
- Transformation activation does not consume Heat.
- Failed or cancelled casts do not consume Heat.
- Preserve existing magical energy costs and casting requirements.

4. Fire Passives
Implement two permanent Fire passives:

   1. Flame Resistance
   2. Infernal Heart

Both passives have independent mastery progression from M1 to M5.

Passive mastery does not count toward requirements involving mastered active Fire abilities.

4.1 Flame Resistance
Acquisition

Automatically unlock Flame Resistance when any five active Fire abilities reach M2.

Functionality

Flame Resistance reduces ordinary fire damage received by the player.

[T03-P0116]
Its effectiveness increases with mastery until M5 provides complete immunity to ordinary fire
damage.

Flame Resistance does not reduce Black Flame damage.

Mastery Progression

                        Cumulative qualifying
          Mastery                                    Ordinary fire damage reduction
                             exposure

          M1        0                                20%

          M2        2 minutes                        40%

          M3        5 minutes                        60%

          M4        15 minutes                       80%

          M5        30 minutes                       100%

Qualifying exposure includes:

- Being near fire.
- Being near lava.
- Standing on magma blocks.
- Being affected by ordinary fire.
- Other qualifying environmental Heat conditions.

Mastery must not require receiving damage.

Use cumulative server-side exposure time. Multiple qualifying conditions must not accelerate
mastery simultaneously.

4.2 Infernal Heart
Acquisition

Automatically unlock Infernal Heart when any three active Fire abilities reach M2.

[T03-P0117]
Functionality

Infernal Heart provides two benefits:

   1. Continuous passive Heat generation.
   2. Reduced Fire ability cooldowns under qualifying environmental conditions.

Cooldown reduction applies when the player is:

- Near fire.
- Near lava.
- Standing on a magma block.
- Burning.
- Submerged in lava.

Use the same environmental detection system as Heat generation.

Mastery Progression

                    Cumulative qualifying        Passive Heat per            Cooldown
     Mastery
                           casts                     second                  reduction

     M1        0                             1                         10%

     M2        15                            2                         15%

     M3        50                            3                         20%

     M4        120                           4                         25%

     M5        250                           5                         30%

Grant Infernal Heart mastery only when a successfully activated Fire ability actually benefits
from the passive's environmental cooldown reduction.

Do not grant mastery from failed casts, passive generation, secondary effects or ordinary casts
that receive no cooldown reduction.

Transformation Heat Generation

[T03-P0118]
                           State                  Passive Heat per second

                                             Determined by Infernal Heart
               Normal
                                             mastery

               Infernal Manifestation        10

               Black Infernal Manifestation 20

Transformation Heat generation replaces ordinary Infernal Heart generation rather than stacking
with it.

Environmental generation continues to stack with transformation generation.

5. Infernal Manifestation
Infernal Manifestation is the primary Fire awakening.

5.1 Acquisition
Automatically unlock Infernal Manifestation when any five active Fire abilities reach M3.

5.2 Global Transformation Modifiers
                Modifier           Infernal Manifestation Black Infernal Manifestation

        Fire damage                +25%                   +50%

        Damage resistance          +15%                   +25%

        Passive Heat
                                   10/s                   20/s
        generation

[T03-P0119]
        Base duration            45 seconds               45 seconds

        Awakening cooldown       180 seconds              180 seconds

Both variants share transformation mastery and awakening cooldowns.

Do not stack the two transformations.

Treat the listed values as configurable balancing defaults.

5.3 Transformation Mastery
Earn Infernal Manifestation mastery by successfully using Fire abilities while transformed.

Activating the transformation alone does not grant mastery.

Normal and Black Infernal Manifestation share the same mastery progression.

                                               Transformation energy
                        Mastery Duration
                                                       cost

                                 45
                        M1                  100%
                                 seconds

                                 50
                        M2                  95%
                                 seconds

                                 55
                        M3                  90%
                                 seconds

                                 60
                        M4                  85%
                                 seconds

                                 75
                        M5                  80%
                                 seconds

Energy cost percentages are relative to the existing base transformation energy cost.

[T03-P0120]
Use the existing transformation mastery thresholds unless explicitly replaced.

5.4 Awakened Ability Variants
All Fire abilities receive mechanical and visual enhancements while Infernal Manifestation is
active.

Fireball

- Increase projectile size to twice its normal size.
- Scale collision geometry and impact visuals appropriately.
- Preserve existing projectile behavior.

Fire Palm

- Replace the normal directional attack with a 360-degree circular area-of-effect attack
      centered on the player.
- Generate an expanding circular flame effect.
- Ensure the damage area matches the rendered geometry.

Flame Blade

- Increase flame blade size to 2.5 times its normal size.
- Render a substantially larger crescent-shaped flame projectile.
- Scale collision geometry accordingly.

Speed Demon

- Double the existing movement speed bonus.
- Double the radius of the associated flame area.
- Preserve existing duration and movement mechanics unless explicitly modified.

Fire Clone

- Summon four flaming skeletons instead of the ordinary clone configuration.
- Each skeleton inherits the owner's Flame type at activation.
- Reuse existing summon ownership, targeting and combat systems.
- Ensure summoned entities expire correctly.

Flame Shield

- Replace the ordinary shield configuration with four independently rotating shields
      surrounding the player.
- Give each shield its own interception state.

[T03-P0121]
- Animate shields orbiting the player.
- Ensure interception geometry matches the rendered shield positions.

Flame Mirage

- Upon a successful defensive activation, reposition the player above the attacker.
- Release a downward Fireball toward the attacker.
- Validate the destination before teleportation.
- Prevent teleportation inside solid blocks or invalid locations.
- Preserve existing defensive activation requirements.

Super Nova

- Increase the main energy sphere to twice its normal size.
- Generate a secondary expanding flame ring after the primary release.
- Prevent secondary effects from recursively triggering Super Nova.
- Preserve the existing ability's core casting sequence.

6. Black Flame Evolution
Black Flame is a permanent Fire evolution obtained after defeating the Flame Avatar.

Black Flame is not a separate discipline and must not create duplicate ability entries.

It modifies existing Fire abilities through alternate casting profiles.

6.1 Flame Type Switching
After unlocking Black Flame, allow players to toggle between ordinary Fire and Black Flame
using Alt Cast while a Fire ability is selected.

The selected Flame type determines:

- Heat cost.
- Cooldown multiplier.
- Ability behavior.
- Damage type.
- Status effects.
- Visual appearance.
- Active transformation variant.

[T03-P0122]
Allow Flame type switching during Infernal Manifestation.

Switching during an active transformation changes its variant without:

- Refreshing its duration.
- Resetting awakening cooldowns.
- Restoring magical energy.
- Restoring Heat.
- Resetting ability cooldowns.
- Terminating existing temporary effects.

6.2 Casting States
The Fire discipline supports four casting states.

                                               Base Heat
                      Casting state                          Cooldown multiplier
                                                 cost

               Normal Fire                   10              1.0x

               Infernal Manifestation        10              1.0x

               Black Flame                   20              1.25x

               Black Infernal Manifestation 20               1.25x

All four states share ability registry IDs, mastery and cooldowns.

Black Infernal Manifestation combines the awakened ability enhancements with the
corresponding Black Flame modifications.

Do not implement these states as separate learnable copies of each Fire ability.

6.3 Cooldown Calculation
All Black Flame abilities have 25% longer cooldowns than their ordinary counterparts.

Apply the Black Flame cooldown multiplier before applying Infernal Heart's environmental
cooldown reduction.

[T03-P0123]
finalCooldown = baseCooldown × flameTypeMultiplier × (1 -
infernalHeartReduction)

When Infernal Heart's environmental requirements are not satisfied, its cooldown reduction is
zero.

Determine the final cooldown when the ability activates.

Changing Flame type or environmental conditions afterward must not retroactively reset the
cooldown.

6.4 Black Flame Status Effect
Implement Black Flame burning as a separate magical status effect and damage type.

It must not simply reuse vanilla burning with different particles.

                        Property                 Ordinary Fire             Black Flame

          Extinguished by water                Yes                   No

          Blocked by Flame Resistance          Yes                   No

          Blocked by vanilla Fire
                                               Yes                   No
          Resistance

          Natural expiration                   Yes                   Yes

          Terrain spread                       Existing behavior Disabled

          Visual appearance                    Orange flames         Black and violet flames

Black Flame Burning Parameters

                                Property                        Value

[T03-P0124]
                    Duration                        8 seconds

                    Damage                          1 HP per second

                                                    Refresh existing
                    Reapplication
                                                    duration

                    Damage stacking                 Disabled

                    Water extinguishing             Disabled

                    Ordinary fire immunity bypass Enabled

                    Terrain spread                  Disabled

Black Flame damage-over-time effects must not generate additional Heat, trigger recursive
ability effects or grant additional mastery credits.

Respect existing PvP, ownership and protection rules.

6.5 Black Flame Ability Modifications
Fireball

- Leave a temporary Black Flame field at the impact location.
- Apply Black Flame burning to qualifying hostile entities entering the field.
- Render persistent black flames with violet emissive edges.

Fire Palm

- Apply persistent Black Flame burning to affected entities.
- Replace ordinary flame visuals with dark flames and violet highlights.

Flame Blade

- Leave a lingering crescent-shaped Black Flame trail.
- Preserve the blade's existing movement behavior.
- Ensure lingering damage follows the visible trail geometry.

[T03-P0125]
Speed Demon

- Leave temporary Black Flames along the player's movement path.
- Apply appropriate damage and burning effects to qualifying hostile entities.
- Prevent uncontrolled permanent fire placement.

Fire Clone

- Summon black flame skeletons.
- Replace ordinary flame effects with Black Flame visuals.
- When defeated, each clone releases a temporary burst of Black Flames.
- Prevent clone defeat effects from creating additional clones.

Flame Shield

- Replace ordinary shield flames with Black Flames.
- When intercepting an attack, apply Black Flame burning to nearby qualifying hostile
      entities.
- Preserve independent shield interception states while awakened.
- Prevent recursive retaliation effects.

Flame Mirage

- Leave behind a Black Flame afterimage at the original player position.
- Preserve the existing defensive activation and awakened counterattack behavior.

Super Nova

- Replace the ordinary energy sphere with a dark central sphere.
- Surround the sphere with a luminous violet flame corona.
- Preserve the existing casting sequence and awakened secondary flame ring.

7. Altar of the Fire Gods
Implement a new End-game structure called the Altar of the Fire Gods.

7.1 World Generation
Generate the altar on the outer End islands.

[T03-P0126]
The structure should visually represent an ancient Fire sanctuary corrupted by Black Flames.

Suggested architectural elements:

- Blackstone and obsidian.
- Large ceremonial pillars.
- A central summoning altar.
- Persistent decorative Black Flames.
- Violet emissive magical symbols.
- An open arena suitable for large Fire abilities.

Ensure the structure generates on valid terrain and provides sufficient space for the boss
encounter.

7.2 Summoning Requirements
The Flame Avatar can only be summoned when the player has all eight active Fire abilities at
M3 or higher:

- Fireball.
- Fire Palm.
- Flame Blade.
- Speed Demon.
- Flame Mirage.
- Fire Clone.
- Flame Shield.
- Super Nova.

Passive mastery and Infernal Manifestation mastery do not substitute for these requirements.

Validate requirements server-side when interacting with the altar.

Display missing requirements to ineligible players.

7.3 Flame Avatar
Implement the Flame Avatar as a dedicated boss entity rather than a modified vanilla skeleton.

                            Property                          Value

                Maximum health                    500 HP

[T03-P0127]
                Appearance                      Black Infernal Manifestation

                Encounter location              Altar of the Fire Gods

                                                Permanent Black Flame
                Reward
                                                evolution

                Failed encounter retry
                                                60 seconds
                cooldown

The Avatar must reuse existing Fire ability handlers and visual systems with configurable boss-
specific parameters.

Do not duplicate entire player ability implementations for the boss.

7.4 Boss Phases
Phase I — 100% to 60% Health

Available abilities:

- Black Flame Fireball.
- Black Flame Flame Blade.
- Black Flame Fire Palm.

The Avatar primarily uses ranged attacks and close-range area attacks.

Phase II — Below 60% Health

Retain Phase I abilities and add:

- Black Flame Fire Clone.
- Black Flame Flame Shield.
- Black Flame Speed Demon.

The Avatar becomes more mobile and defensive while introducing summoned enemies.

Phase III — Below 25% Health

Retain previous abilities and add:

[T03-P0128]
- Black Flame Flame Mirage.
- Black Flame Super Nova.

The Avatar gains its complete Fire ability repertoire.

All phases use Black Infernal Manifestation ability variants.

7.5 Encounter Management
- Prevent duplicate active Flame Avatar encounters at the same altar.
- Validate summoning eligibility server-side.
- Allow failed encounters to be retried after the specified cooldown.
- Grant Black Flame as a permanent player-specific unlock.
- Prevent duplicate permanent evolution rewards.
- Clean up temporary boss summons and ability effects after encounter completion or
      failure.
- Reuse existing trial ownership and participation systems where applicable.
- Preserve existing terrain protection and destruction gamerules.

8. Transformation Cosmetics and VFX
The two Infernal Manifestation variants must be visually distinct.

Use existing procedural rendering systems, animated geometry, emissive materials, particles
and distortion effects wherever possible.

8.1 Infernal Manifestation
Visual characteristics:

- Charred skeletal body.
- Flaming skull.
- Bright orange glowing eyes.
- Flaming ribcage.
- Orange flames surrounding the body.
- Burning footprints.
- Floating orange embers.
- Standard heat distortion.

[T03-P0129]
The transformation should create the appearance of a living infernal skeleton surrounded by
animated flames.

8.2 Black Infernal Manifestation
Visual characteristics:

- Obsidian-like skeletal body.
- Black flames with luminous violet edges.
- Bright violet glowing eyes.
- Dark luminous energy core within the torso.
- Lingering Black Flame footprints.
- Dark spatial distortion.
- Floating black and purple embers.
- Floating crown of Black Flames above the skull.

Black Infernal Manifestation should appear as a more advanced and visually intense evolution
rather than a simple recolor.

8.3 Rendering Requirements
- Reuse existing procedural mesh and shader systems.
- Preserve animated player limb movement.
- Attach transformation geometry to the appropriate player model transformations.
- Keep flames, skeletal components and energy effects synchronized with player
        movement.
- Ensure awakened projectile and area-of-effect geometry matches server-side collision.
- Synchronize Flame type and transformation state with tracking clients.
- Prevent excessive particle counts and unnecessary temporary rendering entities.
- Clean up transformation visuals immediately when the transformation ends.
- Preserve unrelated rendering systems and shared assets.

9. Heat HUD
Move the existing Heat bar farther left so that it no longer overlaps or obstructs the ability
interface.

HUD Requirements

- Preserve the existing Heat bar functionality.

[T03-P0130]
- Display the synchronized current Heat value.
- Support fractional Heat values internally.
- Adapt positioning to different screen resolutions and Minecraft GUI scales.
- Prevent overlap with ability slots and other existing HUD components.
- Keep HUD positioning independent of server-side resource calculations.

Do not introduce a second Heat bar.

10. Veil Codex Integration
Update all Fire discipline entries to reflect the new progression system.

The Veil Codex must display:

- Updated crafting recipes.
- Ability tiers.
- Acquisition requirements.
- Automatic mastery-based unlocks.
- Individual ability mastery.
- Normal and Black Flame Heat costs.
- Mastery-based Heat discounts.
- Insufficient-Heat penalties.
- Environmental Heat generation.
- Flame Resistance acquisition and mastery.
- Infernal Heart acquisition and mastery.
- Infernal Manifestation acquisition and mastery.
- Awakened ability enhancements.
- Black Flame acquisition requirements.
- Flame type switching instructions.
- Black Flame ability modifications.
- Altar of the Fire Gods encounter requirements.

Update relevant tooltips, localization entries and progression milestones.

Do not create duplicate Codex entries for ordinary and Black Flame versions of the same ability.

11. Technical Architecture

[T03-P0131]
Centralize Fire-specific calculations rather than implementing separate resource logic inside
every ability.

Integrate the following responsibilities into existing systems or dedicated Fire-specific
components where appropriate:

- Heat storage and persistence.
- Environmental Heat detection.
- Heat generation.
- Heat cost calculation.
- Passive mastery tracking.
- Flame type selection.
- Transformation profiles.
- Black Flame status effects.
- Flame Avatar encounter management.
- Client synchronization.
- HUD rendering.

Inspect existing architecture before introducing new classes. Avoid duplicating systems that
already provide equivalent functionality.

11.1 Casting Pipeline
Use a consistent Fire ability activation pipeline:

   1. Validate the ability, acquisition state, cooldown and existing energy requirements.
   2. Determine the selected Flame type.
   3. Determine the active transformation state.
   4. Resolve individual ability mastery.
   5. Calculate the final Heat requirement.
   6. Determine whether sufficient Heat is available.
   7. Resolve global transformation modifiers.
   8. Resolve ability-specific awakening enhancements.
   9. Resolve Black Flame modifications.
   10.Apply insufficient-Heat penalties when necessary.
   11.Validate and commit the successful activation.
   12.Consume the required Heat and existing magical energy.
   13.Apply the calculated cooldown.
   14.Execute the resolved ability variant.
   15.Synchronize relevant state and visual parameters with clients.
   16.Award qualifying mastery through existing mastery systems.

Ensure resource consumption and cooldown application cannot occur multiple times for the
same activation.

[T03-P0132]
11.2 Cast State Snapshot
Snapshot the following properties when an ability activates:

- Flame type.
- Transformation state.
- Ability mastery.
- Heat sufficiency.
- Damage modifiers.
- Geometry modifiers.
- Applicable status effects.
- Ownership information.

Existing projectiles, summoned entities, flame fields and temporary effects must retain their
original cast properties even if the player subsequently switches Flame type or exits their
transformation.

11.3 Mastery and Cooldown Sharing
- Normal Fire and Black Flame share individual ability mastery.
- Awakened and unawakened variants share individual ability mastery.
- Both Infernal Manifestation variants share transformation mastery.
- All four Fire casting states share ability cooldowns.
- Switching Flame type must not reset cooldowns.
- Transformation activation must not reset ability cooldowns.
- Secondary effects must not generate duplicate mastery credits.

11.4 Persistence and Migration
Persist:

- Current Heat.
- Flame Resistance mastery.
- Infernal Heart mastery.
- Infernal Manifestation mastery.
- Permanent Black Flame unlock.
- Selected Flame type.
- Existing learned Fire abilities.
- Existing individual ability mastery.

Heat persists through logout and dimension changes but resets upon death.

Preserve existing player progression during migration.

[T03-P0133]
Migration must be idempotent and must not duplicate unlocks or rewards.

11.5 Configuration
Make all new numerical balancing parameters configurable, including:

- Heat capacity.
- Heat costs.
- Environmental generation rates.
- Environmental detection radius.
- Mastery discounts.
- Passive mastery thresholds.
- Fire damage resistance.
- Cooldown reductions.
- Transformation durations.
- Transformation modifiers.
- Awakening cooldowns.
- Black Flame burning duration and damage.
- Awakened geometry multipliers.
- Flame Avatar health and phase thresholds.
- Encounter retry cooldowns.

Use the values specified in this document as initial defaults.

12. Safety, Cleanup and Compatibility
- Prevent recursive secondary ability activation.
- Prevent uncontrolled Fire or Black Flame terrain spread.
- Respect existing PvP and entity ownership rules.
- Respect existing block protection and destruction gamerules.
- Validate teleportation destinations.
- Prevent duplicate boss rewards.
- Prevent duplicate resource consumption.
- Clean up expired summons, shields, trails, projectiles and flame fields.
- Clean up temporary transformation state on death, logout or dimension transitions where
      required by existing transformation behavior.
- Preserve permanent unlocks during temporary state cleanup.
- Ensure server-side hit detection matches client-side procedural geometry.
- Preserve unrelated disciplines, assets and functionality.

[T03-P0134]

> Manual acceptance/report section relocated to `manual/03-fire.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

14. Final Implementation Directive
Implement the Fire overhaul as a cohesive extension of Veilbound's existing architecture.

[T03-P0136]
Prioritize reusable ability handlers, centralized resource calculations, configurable
transformation profiles, procedural VFX, server-authoritative gameplay and backward-
compatible player progression.

Do not introduce unnecessary duplicate abilities, parallel mastery systems or additional Fire
resources.

After implementation, compile the project, resolve compilation errors, perform available tests
and report:

- Implemented features.
- Modified and added classes.
- Modified data and configuration files.
- Player-data migration behavior.
- Testing results.
- Remaining limitations.
- Any deviations from this specification.

Do not silently omit requirements or replace specified mechanics with unrelated alternatives.

Fire Discipline — Visual Effects and
Animation Specification
1. Visual Quality Standard
Use Veilbound's existing Divergent Fist implementation as the minimum visual quality
benchmark for every Fire ability and transformation.

Before implementing new Fire visuals, inspect the complete Divergent Fist rendering and
animation pipeline, including:

- Procedural geometry generation.
- Mesh construction and vertex manipulation.
- Shader implementations.
- Layered energy surfaces.
- Emissive materials.
- Transparency and blending.
- Depth handling.

[T03-P0137]
- Parallax and distortion.
- Player animation integration.
- Effect timing and interpolation.
- Impact effects.
- Secondary energy effects.
- Effect dissipation.

Identify what makes Divergent Fist visually successful and apply those same principles
throughout the Fire discipline.

Do not simply recolor Divergent Fist. Use its visual quality, animation fidelity, rendering depth
and technical implementation as the standard.

Fire abilities must not consist primarily of vanilla particles arranged into basic shapes.

Use procedural animated meshes as the primary visual representation of substantial magical
effects. Particles should supplement geometry rather than replace it.

Every ability should have a distinct silhouette, animation sequence and visual identity.

2. Fire Visual Language
2.1 Ordinary Fire
Ordinary Fire should resemble highly concentrated magical combustion rather than vanilla
Minecraft fire.

Color Palette

- White-yellow concentrated energy cores.
- Bright golden-orange inner flames.
- Saturated orange primary flame surfaces.
- Deep red outer flame edges.
- Dark red dissipating energy.
- Small glowing orange embers.

Geometry

Use layered, irregular flame surfaces that continuously deform and flow.

Flames should stretch, curl, separate and reconnect as energy moves through them.

[T03-P0138]
Avoid static cones, perfect cylinders, flat orange rectangles and visibly low-resolution spheres.

Rendering

Each major Fire effect should contain multiple visual layers:

   1. Concentrated luminous energy core.
   2. Primary animated flame geometry.
   3. Secondary turbulent flame shell.
   4. Thin heat-distortion layer.
   5. Supplemental embers and sparks.

Use animated shader noise to create the appearance of energy moving across and through the
geometry.

Where appropriate, use parallax to create apparent internal depth rather than a flat animated
surface.

2.2 Black Flame
Black Flame should resemble an unstable supernatural substance that behaves like fire but
appears substantially denser and more unnatural.

It must not look like ordinary Fire with its orange texture replaced by purple.

Color Palette

- Nearly black central flame surfaces.
- Deep indigo internal layers.
- Saturated violet emissive edges.
- Occasional bright lavender energy filaments.
- Dark purple dissipating fragments.
- Black and violet embers.

Geometry

Black Flames should have sharper, longer and more irregular silhouettes than ordinary Fire.

Flame surfaces should twist into elongated tendrils, occasionally folding inward before
expanding outward again.

The outer violet edges should define the shape of the dark flame body.

Rendering

[T03-P0139]
Use a layered dark flame material consisting of:

   1. Dense black interior.
   2. Slowly moving internal violet energy.
   3. Emissive purple boundary.
   4. Animated dark flame tendrils.
   5. Localized spatial distortion.
   6. Sparse floating dark embers.

Black surfaces must remain readable in dark environments, particularly the End.

Do not implement Black Flame using only additive blending, because this will make the dark
portions disappear. Use appropriate transparency and emissive rendering passes.

3. Infernal Manifestation
3.1 Overall Appearance
Infernal Manifestation transforms the player into an animated infernal skeleton composed of
charred skeletal geometry and concentrated magical flames.

The form should remain compatible with Minecraft's player proportions and animations while
substantially changing the player's appearance.

The transformation must be recognizable from its silhouette alone.

3.2 Skeletal Body
Create a dedicated skeletal visual model containing:

- Skull.
- Jaw.
- Ribcage.
- Spine.
- Pelvis.
- Upper and lower arm bones.
- Upper and lower leg bones.
- Skeletal hands and feet.

Use dark charcoal and scorched stone-like materials.

[T03-P0140]
The skeletal components should contain subtle glowing orange cracks, suggesting magical
energy flowing beneath their surfaces.

Do not render the form as a vanilla skeleton with fire particles attached.

The skeletal model must follow the player's actual limb transformations during walking, sprinting,
jumping, swimming, attacking and casting.

3.3 Head
The skull should contain bright orange emissive eyes recessed within dark eye sockets.

A continuous flame should emerge from the top and rear of the skull.

The flame should:

- Extend upward while stationary.
- Bend backward during sprinting.
- Stretch during rapid movement.
- Intensify during ability casting.
- Briefly expand during powerful attacks.

The skull flame should consist of multiple independently animated flame surfaces with visible
internal depth.

3.4 Torso
The ribcage should surround a concentrated white-orange energy core.

The core should pulse slowly while idle.

Animated energy should flow outward from the core through the ribcage and along the spine.

During casting, the core should become brighter and temporarily transfer energy toward the
casting limb.

Flames should emerge between the ribs without obscuring the entire skeletal structure.

3.5 Arms and Legs
Attach independent animated flame currents to each limb.

The flames should closely follow the skeletal geometry instead of forming a generic spherical
aura around the player.

[T03-P0141]
During movement:

- Arm flames stretch opposite the direction of movement.
- Leg flames produce short animated trails.
- Footsteps briefly leave glowing orange flame impressions.
- Rapid movement increases trail length and intensity.

Footstep effects are temporary visual effects and must not place permanent fire blocks.

3.6 Heat-Dependent Appearance
Make the transformation visually respond to the player's current Heat.

       Heat
                                              Visual intensity
       level
     0–25       Dim core, short flames, sparse embers
     25–50      Stable flames and visible skeletal energy
     50–75      Brighter core, longer flames and stronger distortion
                Intense combustion, pronounced limb currents and brighter emissive
     75–100
                cracks

Heat intensity changes must not alter the player's collision geometry.

Interpolate between intensity levels smoothly.

3.7 Activation Animation
Recommended total activation animation: approximately 60 ticks, synchronized with the actual
transformation startup.

Phase I — Ignition

Small flames emerge around the player's feet and hands.

Orange energy travels upward along the body.

A thin circular flame ring begins forming beneath the player.

Phase II — Convergence

The surrounding flames spiral inward toward the chest.

The torso core becomes increasingly luminous.

[T03-P0142]
Heat distortion increases around the player's silhouette.

Phase III — Manifestation

A bright orange flash temporarily obscures the player.

The skeletal form assembles beneath the surrounding flame geometry.

A circular pressure wave expands outward from the player's feet.

Phase IV — Stabilization

The initial flame eruption contracts into the final skeletal form.

Limb currents stabilize.

The skull flame and ribcage core enter their continuous idle animations.

3.8 Deactivation Animation
Flames gradually contract toward the torso core.

The skeletal geometry dissolves into glowing embers.

The original player appearance becomes visible as the transformation energy dissipates.

Avoid an abrupt model swap unless immediate cleanup is required by death, logout or another
forced state change.

4. Black Infernal Manifestation
4.1 Overall Appearance
Black Infernal Manifestation is the evolved version of Infernal Manifestation.

It should appear more refined, supernatural and visually imposing rather than merely larger or
brighter.

Preserve the recognizable skeletal anatomy of Infernal Manifestation while introducing a
substantially different material and energy system.

[T03-P0143]
4.2 Skeletal Material
Replace the charred skeletal material with an obsidian-like surface.

The bones should appear:

- Nearly black.
- Smooth but fractured.
- Slightly reflective.
- Internally illuminated by thin violet cracks.

Violet energy should travel through these cracks during ability activation.

The skeletal silhouette must remain visible against the dark End environment.

4.3 Head and Crown
Replace orange eyes with bright violet emissive eyes.

The skull should be surrounded by a dark flame plume with violet boundaries.

Above the skull, render a floating crown composed of approximately five to seven independent
Black Flame tendrils.

The crown should:

- Hover above the head without physically attaching to the skull.
- Slowly rotate and deform.
- Maintain its relative position during movement.
- Expand during powerful Fire casts.
- Contract during periods of low Heat.

The crown should resemble suspended supernatural flame geometry rather than a solid
wearable crown.

4.4 Torso Core
Replace the ordinary orange core with a dense black energy sphere surrounded by rotating
violet energy filaments.

The core should contain several visual layers:

- Dark central sphere.
- Internal purple energy movement.
- Thin luminous orbital filaments.

[T03-P0144]
- Distorted outer energy shell.

The surrounding ribcage should intermittently illuminate as energy pulses through it.

During powerful attacks, the core briefly contracts before releasing energy toward the casting
limb.

4.5 Limb Effects
Black Flame currents should wrap around each arm and leg independently.

Unlike ordinary Infernal Manifestation, these currents should occasionally separate from the
body into floating flame fragments before reconnecting or dissipating.

Rapid movement should produce elongated dark flame trails with violet edges.

Footsteps should leave short-lived Black Flame impressions.

4.6 Spatial Distortion
Introduce localized distortion around the skull, torso core and major limb flames.

The distortion should appear to bend the surrounding environment toward the dark energy.

Keep distortion localized and subtle enough that the player's silhouette and nearby gameplay
remain readable.

Do not apply an excessive full-screen effect.

4.7 Activation Animation
Black Infernal Manifestation should use a distinct activation sequence.

Phase I — Dark Ignition

Thin violet cracks of energy appear across the player's body.

Small Black Flames emerge around the feet.

Phase II — Compression

Nearby visual energy spirals inward.

The torso core forms as a dark sphere.

[T03-P0145]
The surrounding flame ring contracts toward the player.

Phase III — Manifestation

A violet-edged dark pressure wave expands outward.

The obsidian skeletal model appears as the Black Flames unfold around it.

Phase IV — Coronation

Independent flame tendrils rise above the skull and assemble into the floating crown.

The torso core stabilizes.

The limb flames begin their continuous orbital movement.

4.8 Switching Between Forms
When the player changes Flame type during an active transformation, animate the transition
instead of abruptly replacing the model.

Infernal to Black Infernal

- Orange flames progressively darken.
- Violet energy travels through the skeletal cracks.
- The torso core contracts and becomes black.
- The floating flame crown assembles above the skull.
- Ordinary embers transition into dark violet fragments.

Black Infernal to Infernal

- The flame crown dissolves.
- Violet energy recedes into the torso.
- The dark core brightens into orange-white combustion.
- The skeletal material returns to its charred appearance.
- Ordinary flame currents replace the Black Flame currents.

This transition is cosmetic and must not refresh transformation duration, restore resources or
reset cooldowns.

5. Fireball

[T03-P0146]
5.1 Normal Fireball
Casting

Concentrated orange energy gathers around the casting hand.

Small curved flame ribbons spiral inward and form a compact sphere.

The sphere briefly brightens immediately before release.

Projectile

The Fireball should be a three-dimensional turbulent flame sphere, not a flat billboard or a
simple textured orb.

Construct it using:

- Bright spherical inner core.
- Animated irregular flame shell.
- Secondary rotating flame surfaces.
- Rearward-stretching flame tendrils.
- Thin heat-distortion envelope.
- Tapered trailing embers.

The shell should deform continuously as the projectile travels.

The front should appear compressed by forward movement while the rear stretches into a flame
tail.

Impact

Upon collision:

- The central sphere compresses briefly.
- A bright impact flash appears.
- An expanding spherical flame burst forms.
- A thin circular pressure ring travels outward.
- Smaller flame fragments separate and dissipate.

The impact must feel substantially different from a vanilla fireball explosion.

5.2 Infernal Fireball
Increase the projectile size to twice its normal size.

[T03-P0147]
The awakened projectile should resemble a miniature burning sun.

Add:

- Multiple rotating flame layers.
- Larger turbulent surface protrusions.
- Brighter internal core.
- Stronger trailing geometry.
- More pronounced impact distortion.
- Larger expanding flame burst.

During casting, energy should visibly travel from the player's torso core into the casting hand.

5.3 Black Flame Fireball
Replace the ordinary luminous core with a dense black sphere containing internal violet
currents.

The outer flame shell should have sharp violet-edged tendrils that stretch backward during
travel.

Upon impact, the sphere collapses into a dark flash before releasing a violet-edged flame burst.

A temporary Black Flame field remains at the impact location.

The field should consist of animated ground-level flame geometry, irregular rising tendrils and
localized distortion.

5.4 Black Infernal Fireball
Combine the doubled awakened size with Black Flame materials.

Add multiple rotating dark flame shells and stronger violet energy filaments.

The impact should produce a large dark pressure sphere followed by an expanding violet
boundary and persistent Black Flame field.

6. Fire Palm
6.1 Normal Fire Palm

[T03-P0148]
Casting

Flames gather tightly around the player's palm and forearm.

Energy flows from the forearm toward the center of the hand.

The player performs a short forward palm-thrust animation.

Release

Generate a directional burst of flame originating directly from the palm.

The effect should have:

- A compressed bright origin.
- A widening turbulent flame front.
- Curved flame ribbons.
- A rapidly expanding pressure ring.
- Short-lived heat distortion.

The attack should feel like concentrated combustion being released through the player's hand.

Dissipation

The main flame front separates into smaller curling flame surfaces before fading.

6.2 Infernal Fire Palm
Replace the directional burst with a 360-degree circular attack.

Energy converges toward the player's torso before being released outward.

Generate an expanding ring of flame with vertical flame crests around its circumference.

The ring should:

- Begin close to the player.
- Expand rapidly.
- Contain independently deforming flame segments.
- Produce a secondary thin pressure boundary.
- Dissipate from its outer edges inward.

The player remains visually centered within the attack.

6.3 Black Flame Fire Palm

[T03-P0149]
Replace the directional orange burst with a dense black flame front surrounded by violet energy.

Affected entities receive the persistent Black Flame burning effect.

The attached burning visual should follow the affected entity's model and movement rather than
rely exclusively on vanilla burning overlays.

6.4 Black Infernal Fire Palm
Generate a large expanding circular wall of Black Flames.

Violet energy should travel around the ring while dark flame tendrils rise from its circumference.

The attack should briefly distort the environment around its expanding boundary.

7. Flame Blade
7.1 Normal Flame Blade
Casting

Concentrated flame energy gathers around the casting arm.

A curved flame edge forms alongside the arm immediately before the release animation.

Projectile Geometry

Generate a three-dimensional crescent-shaped blade using procedural curved geometry.

The blade should contain:

- A thin white-orange leading edge.
- A thicker turbulent flame body.
- Deep red trailing flame surfaces.
- Animated energy traveling along the crescent.
- Small trailing flame fragments.

The crescent must have visible thickness and internal depth from multiple viewing angles.

Do not implement it as a single flat textured quad.

[T03-P0150]
Movement

The leading edge remains visually sharp while the trailing surfaces stretch and deform during
travel.

Impact

On collision, the crescent breaks into several curved flame fragments and releases a brief
directional flame burst.

7.2 Infernal Flame Blade
Increase the blade size to 2.5 times its ordinary size.

The awakened blade should resemble a massive curved wave of compressed fire.

Add:

- Multiple overlapping curved flame layers.
- Stronger emissive leading edge.
- Longer trailing ribbons.
- Pronounced directional distortion.
- Larger impact fragments.

7.3 Black Flame Blade
Use a dense black crescent with a luminous violet cutting edge.

Leave a temporary crescent-shaped Black Flame trail along its movement path.

The trail should retain the curvature of the original projectile rather than appear as unrelated
particles.

7.4 Black Infernal Flame Blade
Combine the enlarged awakened crescent with Black Flame geometry.

The blade should contain several independently animated dark layers separated by thin violet
filaments.

Its lingering trail should appear as a suspended curved fracture of Black Flames before
gradually dissolving.

[T03-P0151]
8. Speed Demon
8.1 Normal Speed Demon
Activation

Flame energy gathers around the player's legs.

A small expanding flame ring appears beneath the feet.

The flames then stretch backward as the movement enhancement begins.

Continuous Effect

Attach animated flame currents to the lower legs, feet and forearms.

During movement, generate tapered flame ribbons behind the player.

Trail length should respond dynamically to actual movement speed.

The player should appear propelled by concentrated combustion rather than surrounded by a
static aura.

Flame Area

Represent the associated flame area with animated ground-level flame geometry that follows
the player.

Keep the visible effect aligned with its gameplay radius.

8.2 Infernal Speed Demon
Double the existing speed bonus and flame radius.

Increase:

- Limb flame intensity.
- Trail length.
- Flame area size.
- Heat distortion.
- Frequency of movement pressure rings.

[T03-P0152]
During rapid movement, generate short-lived skeletal afterimages surrounded by orange flame
ribbons.

The effect should remain readable at high movement speeds.

8.3 Black Flame Speed Demon
Replace ordinary movement flames with elongated dark flame ribbons.

Leave temporary Black Flames along the player's movement path.

The path should resemble a continuous animated supernatural flame trail rather than scattered
fire blocks.

8.4 Black Infernal Speed Demon
Generate intense Black Flame propulsion around the legs and lower torso.

Add violet-edged afterimages, dark movement distortion and long tapering flame trails.

The floating flame crown should bend backward dynamically during rapid movement.

9. Fire Clone
9.1 Normal Fire Clone
Summoning

Flame energy gathers at the intended summon position.

A rotating circular flame pattern appears beneath the clone.

The clone's silhouette gradually forms inside a rising column of flame.

Appearance

Preserve the existing ordinary clone model and behavior.

Enhance its appearance with:

[T03-P0153]
- Animated emissive flame surfaces.
- Subtle internal energy movement.
- Glowing eyes where appropriate.
- Small drifting embers.
- Movement-responsive flame trails.

Expiration

The clone contracts into a concentrated flame silhouette before dispersing into embers.

9.2 Infernal Fire Clone
Summon four flaming skeletons.

Each skeleton should use a simplified version of the Infernal Manifestation visual model.

Include:

- Charred skeletal geometry.
- Orange emissive eyes.
- Small torso energy core.
- Animated skull flames.
- Independent limb flames.
- Movement-responsive embers.

Each clone should have independent animation timing so the group does not appear
mechanically synchronized.

The summoning sequence should create four separate flame columns around the player.

9.3 Black Flame Fire Clone
Replace the ordinary clone appearance with black flame skeletal summons.

Use dark skeletal materials, violet eyes and animated Black Flame surfaces.

When defeated, each clone's energy core contracts and releases a temporary Black Flame
burst.

9.4 Black Infernal Fire Clone
Summon four advanced Black Flame skeletons.

[T03-P0154]
Each should resemble a lesser version of Black Infernal Manifestation without the player's full
floating crown.

Use smaller dark cores, violet skeletal cracks and independently animated limb flames.

Their defeat effects should create distinct dark flame bursts without recursively generating
additional summons.

10. Flame Shield
10.1 Normal Flame Shield
Formation

Flames spiral outward from the casting arm and assemble into a curved defensive surface.

Shield Geometry

Construct a three-dimensional curved shield composed of:

- A translucent inner energy surface.
- A concentrated emissive border.
- Animated flame currents traveling around its perimeter.
- Secondary flame filaments.
- Localized distortion.

The shield should appear to be a coherent magical barrier made from compressed Fire.

Avoid using a flat orange rectangle.

Interception

When an attack is blocked:

- Generate a localized impact flash.
- Deform the shield surface around the impact point.
- Release a circular ripple across the shield.
- Emit small flame fragments.
- Return the shield to its stable shape.

[T03-P0155]
10.2 Infernal Flame Shield
Create four independently rotating flame shields surrounding the player.

Position the shields around a circular orbit centered on the torso.

Each shield should have:

- Independent geometry.
- Independent rotation and orientation.
- Independent interception state.
- Independent impact animations.

Thin circular flame currents should visually connect the shields' orbital movement without
creating an additional collision surface.

When a shield intercepts an attack, briefly intensify its flames and generate a localized pressure
ripple.

10.3 Black Flame Shield
Replace ordinary shield materials with a translucent dark energy surface surrounded by a thick
violet flame border.

Internal violet filaments should travel across the surface.

When intercepting an attack, generate a short-range Black Flame pulse that applies the existing
burning effect to qualifying nearby hostile entities.

10.4 Black Infernal Flame Shield
Create four orbiting dark flame shields.

Each shield should resemble a curved obsidian-like magical plate with animated violet cracks
and Black Flame boundaries.

During interception, the impacted shield briefly brightens, deforms and releases a violet-edged
pressure ripple.

11. Flame Mirage

[T03-P0156]
11.1 Normal Flame Mirage
Defensive Preparation

A subtle flame outline appears around the player's body.

Small heat-distortion currents move across the player's silhouette.

Dodge Activation

When the defensive ability triggers:

- The player leaves behind a translucent flame afterimage.
- The afterimage briefly retains the player's original pose.
- The silhouette stretches and breaks apart into flame ribbons.
- The actual player appears at the valid destination with a small flame burst.

The afterimage must use the player's pose at the moment of activation rather than a generic
standing model.

11.2 Infernal Flame Mirage
Upon a successful defensive activation, reposition the player above the attacker.

Animation Sequence

   1. The original skeletal silhouette remains as a flaming afterimage.
   2. A vertical spiral of flame briefly connects the departure and arrival locations.
   3. The player appears above the attacker surrounded by a compact flame ring.
   4. Energy travels from the torso core into the casting hand.
   5. A downward Fireball is released.
   6. The original afterimage dissipates.

The downward Fireball must use the awakened Fireball visual profile.

Treat it as a secondary effect of Flame Mirage rather than a separate resource-consuming cast.

11.3 Black Flame Mirage
Leave behind a dark translucent afterimage surrounded by violet flame edges.

The afterimage should briefly distort the environment before collapsing into Black Flame
fragments.

[T03-P0157]
11.4 Black Infernal Flame Mirage
The departure afterimage should resemble the complete Black Infernal skeletal silhouette.

The arrival effect should consist of a compressed violet-edged dark sphere that unfolds around
the player.

Release the Black Infernal Fireball downward using the appropriate visual profile.

12. Super Nova
Super Nova should be the most visually impressive Fire ability.

Its visual quality must exceed the ordinary Fire abilities and meet or surpass the existing
Divergent Fist benchmark.

12.1 Normal Super Nova
Phase I — Energy Gathering

Small flame fragments and curved energy ribbons converge toward the casting location.

A compact luminous sphere begins forming.

The surrounding environment develops subtle localized heat distortion.

Phase II — Sphere Formation

The sphere gradually expands into a large three-dimensional energy mass.

Construct the sphere using multiple independently animated layers:

- White-yellow central energy core.
- Dense orange inner sphere.
- Turbulent red-orange outer shell.
- Rotating flame ribbons.
- Thin orbital energy filaments.
- Distorted outer boundary.

The surface must appear alive and unstable.

[T03-P0158]
Use procedural sphere geometry, animated displacement and layered shader effects.

Avoid a static glowing ball.

Phase III — Compression

Immediately before release, the outer shell contracts.

The core becomes brighter.

Rotating flame currents accelerate.

A thin pressure ring forms around the sphere.

Phase IV — Release

The sphere releases according to the existing Super Nova gameplay behavior.

Maintain continuous animation throughout movement or expansion.

Phase V — Impact

Generate a large spherical flame eruption.

The eruption should contain:

- Bright central flash.
- Expanding turbulent flame sphere.
- Multiple curved flame fronts.
- Circular pressure waves.
- Heat distortion.
- Dissipating flame fragments.

The visible expansion must match the actual gameplay damage area.

12.2 Infernal Super Nova
Increase the main sphere size to twice its ordinary size.

Add several additional rotating flame shells and orbital energy currents.

Energy should visibly transfer from the player's torso core into the forming sphere.

After the primary release, generate a secondary expanding flame ring.

The ring should have a recognizable flame boundary and independent dissipation animation.

[T03-P0159]
12.3 Black Flame Super Nova
Replace the ordinary luminous sphere with a dense dark energy sphere.

The central sphere should appear almost completely black, with violet energy moving beneath
its surface.

Surround the sphere with a luminous violet flame corona.

The corona should:

- Continuously rotate.
- Produce irregular flame protrusions.
- Contain independently animated energy filaments.
- Contract during the compression phase.
- Expand dramatically during release.

The impact should begin with a dark central compression followed by an expanding violet-edged
pressure sphere.

12.4 Black Infernal Super Nova
This is the highest visual tier of the Fire discipline.

Generate an enormous dark sphere surrounded by multiple rotating Black Flame coronas.

Include:

- Dense black central core.
- Internal violet energy currents.
- Multiple independently rotating orbital flame layers.
- Large irregular flame tendrils.
- Pronounced localized spatial distortion.
- Thin luminous pressure boundaries.
- Secondary expanding Black Flame ring.

During compression, all surrounding flame layers should briefly converge toward the core.

During release, the dark sphere should expand into a massive supernatural flame eruption with
clearly defined geometry.

The effect should remain readable despite its scale.

Do not rely on excessive screen shake, particles or full-screen flashes to create the impression
of power.

[T03-P0160]
13. Black Flame Burning Visuals
Black Flame burning must have a dedicated visual implementation.

Attach animated flame surfaces to the affected entity's body.

The effect should contain:

- Small dark flame tendrils.
- Violet emissive boundaries.
- Sparse dark embers.
- Subtle localized distortion.

The flames should follow the entity's actual movement and approximate model dimensions.

Scale the visual intensity according to the entity's size.

Reapplying the status effect refreshes its duration without spawning duplicate visual layers.

When the status expires, the flames contract and dissipate.

Do not use the ordinary vanilla fire overlay as the primary Black Flame visual.

14. Flame Avatar Visual Design
The Flame Avatar should visually resemble an advanced, ancient version of Black Infernal
Manifestation.

14.1 Body
Use a dedicated enlarged skeletal model containing:

- Heavy obsidian-like skeletal components.
- Bright violet skeletal cracks.
- Large ribcage surrounding a dark energy core.
- Elongated Black Flame currents.
- An expanded floating flame crown.
- Independently animated arm and leg flames.

[T03-P0161]
The Avatar must have a recognizable silhouette and dedicated animation proportions.

14.2 Phase Progression
Phase I

Stable Black Flame aura.

Slowly rotating crown.

Moderate torso core intensity.

Phase II

The torso core becomes brighter.

Additional violet cracks appear across the skeletal body.

Limb flames increase in length.

The floating crown expands.

Phase III

The core becomes increasingly unstable.

Multiple dark energy rings rotate around the torso.

Black Flame currents become more turbulent.

The crown separates into several independently orbiting flame tendrils.

The Avatar's visual intensity should communicate its current combat phase.

Do not rely exclusively on the boss health bar.

14.3 Summoning Animation
The altar's decorative flame geometry activates.

Violet energy travels through the altar toward its center.

A large dark flame column forms.

The Avatar's skeletal components assemble within the column.

[T03-P0162]
Its torso core ignites, followed by the eyes and floating crown.

The flame column disperses into an expanding pressure ring, revealing the completed boss.

Reuse the same rendering materials and ability VFX as player Black Infernal Manifestation.

15. Insufficient Heat Visual Variants
Insufficient Heat should be visually apparent.

Apply the specified 50% geometry and damage penalties after resolving the ability's normal or
awakened profile.

In addition to reduced geometry:

- Reduce flame brightness.
- Reduce secondary flame layer intensity.
- Reduce distortion strength.
- Reduce supplemental ember density.
- Make the flame shell less stable.

Black Flame abilities cast with insufficient Heat should retain their black and violet identity.

Do not simply disable all secondary geometry.

Even weakened abilities must maintain the same fundamental visual quality standard.

16. Procedural Rendering Architecture
Inspect and reuse existing Veilbound rendering systems, particularly those responsible for
Divergent Fist.

Where existing functionality is insufficient, implement reusable Fire rendering components.

Potential components include:

- FireSphereMesh
- FlameRibbonMesh
- FlameCrescentMesh

[T03-P0163]
- FlameRingMesh
- FlameShieldMesh
- FlameTrailRenderer
- FlameMaterial
- BlackFlameMaterial
- HeatDistortionRenderer
- InfernalSkeletonRenderer
- InfernalTransformationRenderer
- FlameCrownRenderer
- FireCastVisualProfile

These are conceptual component names. Adapt them to the existing codebase rather than
introducing unnecessary duplicate classes.

16.1 Mesh Requirements
- Use actual three-dimensional geometry for substantial ability shapes.
- Support animated vertex deformation.
- Use interpolated animation timing.
- Preserve continuous geometry between adjacent segments.
- Avoid visible seams and abrupt mesh transitions.
- Support scalable geometry resolution.
- Ensure effects remain readable from multiple viewing angles.
- Avoid excessive per-frame memory allocation.

16.2 Shader Requirements
Support appropriate combinations of:

- Animated procedural noise.
- Surface displacement.
- Emissive energy.
- Layered transparency.
- Internal energy movement.
- Parallax-based apparent depth.
- Heat distortion.
- Edge illumination.
- Smooth dissipation.
- Depth-aware rendering.

Use the existing shader architecture where possible.

Do not introduce expensive rendering passes when equivalent results can be achieved using
existing materials.

[T03-P0164]
16.3 Animation Requirements
Every active Fire ability should contain appropriate animation phases:

   1. Anticipation.
   2. Energy formation.
   3. Release.
   4. Travel or sustained activity.
   5. Impact or interception.
   6. Dissipation.

Animation timing must remain synchronized with actual ability gameplay.

Do not introduce additional startup delays solely to accommodate cosmetic animations unless
explicitly approved.

16.4 Multiplayer Synchronization
Synchronize only the information necessary to reconstruct effects accurately on tracking clients.

Examples include:

- Ability ID.
- Flame type.
- Awakening state.
- Cast origin.
- Cast direction.
- Resolved geometry scale.
- Start tick.
- Duration.
- Heat sufficiency.
- Deterministic animation seed where required.

Generate procedural geometry client-side whenever possible.

Do not synchronize individual particles or mesh vertices unnecessarily.

17. Visual Performance and Readability
The Fire discipline should be visually impressive without causing unacceptable rendering
overhead.

[T03-P0165]
Implement:

- Distance-based geometry resolution.
- Particle density scaling.
- Frustum culling.
- Appropriate effect lifetime limits.
- Reusable mesh buffers.
- Shared shader materials.
- Efficient rendering batches.
- Configurable distortion intensity.
- Configurable visual quality settings.

Large abilities must not create thousands of independent rendering entities.

Use procedural meshes and reusable rendering instances instead.

Preserve visual silhouettes at reduced quality settings.

Avoid excessive screen shake, strobing, full-screen flashes and distortion that obscures
gameplay.

18. Visual Acceptance Criteria
An ability is not visually complete simply because its gameplay functionality works.

Every Fire ability and transformation must satisfy the following criteria:

- Meets or exceeds Divergent Fist's visual quality.
- Has recognizable and intentional geometry.
- Uses layered visual effects with apparent depth.
- Contains continuous procedural animation.
- Has appropriate anticipation and release animations.
- Has distinct impact and dissipation effects.
- Integrates with player movement and casting animations.
- Has visually distinct normal, awakened, Black Flame and Black Infernal variants.
- Remains readable from multiple camera angles.
- Matches server-side gameplay geometry.
- Performs acceptably when multiple players cast simultaneously.
- Does not rely primarily on vanilla particles.
- Does not appear as a basic geometric shape with an emissive texture.
- Does not introduce visual regressions to unrelated abilities.

[T03-P0166]
Before finalizing the implementation, compare each completed Fire ability against the existing
Divergent Fist effect in-game.

Capture representative screenshots or recordings of each casting state where the development
environment supports it.

If an ability falls below the established visual standard, refine its geometry, materials, animation
and effect layering before marking it complete.

Report any rendering limitations that prevent the requested quality from being achieved.

The objective is for Fire to become one of Veilbound's most visually polished and mechanically
complete disciplines.

Verified Divergent Fist Rendering
Standard
The existing Divergent Fist implementation is the minimum technical and visual quality standard
for the Fire discipline.

Reference Implementation
Inspect and reuse the relevant techniques from:

- dev.maxmod.client.DivergentFistLayer
- dev.maxmod.client.PortalMaterials
- dev.maxmod.client.SpellVisuals
- dev.maxmod.client.SpellSurfaces
- dev.maxmod.client.SpellMaterials
- dev.maxmod.client.MagicClient
- assets/maxmod/shaders/core/portal_material.fsh
- assets/maxmod/shaders/core/portal_material.vsh

Use the actual implementation as the reference, not merely screenshots or generic descriptions
of fire effects.

Procedural Geometry
Divergent Fist constructs animated three-dimensional flame shells using circumferential and
longitudinal mesh subdivisions.

[T03-P0167]
Its primary mesh uses 28 circumferential segments, 10 longitudinal segments and additional
underside subdivisions.

Fire abilities must use similarly intentional procedural geometry where appropriate.

Implement ability-specific shapes using:

- Spherical flame shells.
- Curved crescent meshes.
- Tapered flame ribbons.
- Expanding circular flame fronts.
- Curved defensive surfaces.
- Limb-attached flame shells.
- Detached flame wisps.

Use continuous time-dependent vertex deformation to create animated silhouettes.

Do not rely exclusively on particles or static textured primitives.

Mesh resolution must scale according to effect size and complexity. Do not blindly apply
Divergent Fist's subdivision counts to every ability.

Shader Architecture
Extend the existing GLSL 330 portal material architecture.

Inspect the following shader definitions:

- DIVERGENT_FIST
- FIRE_CURRENT
- FIRE_PLUME
- FUGA_FLAME
- ENERGY_FLOW
- RIFT_DEPTH

Reuse appropriate existing materials before creating new shader pipelines.

Do not modify shared shaders in ways that regress existing Curse, Spatial or other ability
visuals.

Internal Energy and Parallax
Divergent Fist's appearance is produced partly through five independently animated texture
sampling layers.

[T03-P0168]
Each layer uses separate rotation, sampling scale, animation velocity, simulated depth and
intensity.

Preserve this approach for major Fire effects wherever appropriate.

Use derivative-based view-dependent UV displacement, following the existing rayTravel()
implementation.

Maintain continuous material UVs across curved mesh surfaces to avoid visible seams.

Use nonlinear simulated depth distribution to produce apparent internal energy volume.

Do not describe or implement this effect as true volumetric ray marching unless a separate
rendering requirement explicitly calls for it.

Texture Mask Architecture
Use multilayer material masks rather than simple full-color flame textures.

Following the existing Divergent Fist material:

- Use mask channels to control different internal shading properties.
- Use alpha masks to define flame boundaries.
- Preserve dark and bright regions independently.
- Animate internal energy through separate texture sampling.
- Combine primary surface masks with depth-layer sampling.

Black Flame must retain a dense, nearly black internal body with animated violet energy and
luminous boundaries.

Do not implement Black Flame as exclusively additive rendering.

Extend the existing dark-energy material techniques used by Divergent Fist and
ENERGY_FLOW.

Detached Flame Geometry
Reuse the architectural approach of DivergentFistLayer.shed() and wispPoint().

Detached flame wisps must be procedural animated geometry rather than exclusively vanilla
particles.

Allow detached flames to reuse the same material field as their parent effect.

[T03-P0169]
Preserve consistent color, internal depth, flame motion and dissipation between primary and
detached geometry.

Apply this technique to Fireball, Flame Blade, Speed Demon, Infernal Manifestation, Black
Infernal Manifestation and Super Nova.

Model-Attached Effects
Follow Divergent Fist's use of animated ModelPart transformations.

Attach effects to the corresponding player model parts using the existing pose-stack
architecture.

Infernal transformations must support independent animation of:

- Head and skull flames.
- Torso energy core.
- Left and right arm flames.
- Left and right leg flames.
- Floating crown.
- Movement-responsive trails.

Provide independent first-person and third-person rendering paths where necessary.

Support normal and slim player models.

Preserve compatibility with existing player animations.

Use partial-tick interpolation for continuous visual movement.

Impact Geometry
Follow SpellVisuals.divergentImpact() as the architectural reference for dedicated impact
effects.

Divergent Fist uses independently generated expanding rings and layered outward energy
strands.

Fire abilities must have their own distinct impact, interception or dissipation geometry.

Do not merely remove the traveling projectile and spawn vanilla explosion particles.

Impact geometry should retain the visual material identity of the originating ability.

[T03-P0170]
Distortion
The existing Divergent Fist shader creates view-dependent internal parallax. This is not the
same as refracting the rendered background.

Treat apparent internal depth and actual scene distortion as separate rendering features.

If implementing heat haze or background refraction, inspect the available render targets and
post-processing architecture first.

Do not claim that actual background distortion exists unless it is implemented and verified.

Visual Acceptance Requirements
For every Fire ability and transformation:

- Procedural geometry must define the primary silhouette.
- The material must contain animated internal energy.
- Major flame surfaces must exhibit convincing apparent depth.
- Body-attached geometry must follow animated player model parts.
- Detached elements must retain material consistency.
- Effects must use partial-tick animation where appropriate.
- Impact geometry must be independently animated.
- Normal, awakened and Black Flame variants must be visually distinguishable.
- Major abilities must remain readable from multiple camera angles.
- Server-side ability geometry must correspond to the resolved visual scale.
- Existing Divergent Fist rendering quality must not regress.

Divergent Fist is the minimum visual benchmark, not a requirement that all Fire abilities share its
shape.

Preserve the individual artistic identity of every ability described in the Fire visual specification.

Before marking the overhaul complete, compare each ability and transformation against
Divergent Fist in-game under equivalent graphics settings.

Report any shader, animation, performance or rendering limitations that prevent the requested
quality from being achieved.

Final Fire Implementation Clarifications
Insufficient Heat

[T03-P0171]
Apply insufficient-Heat penalties to ability-specific gameplay properties rather than
indiscriminately scaling every property.

- Fireball: halve damage and projectile size.
- Fire Palm: halve damage and attack radius.
- Flame Blade: halve damage and blade size.
- Speed Demon: halve movement bonus, flame radius and damage.
- Fire Clone: halve summon damage and health while preserving summon count.
- Flame Shield: halve shield size and defensive effectiveness.
- Flame Mirage: preserve defensive activation and teleportation functionality, but halve
      counterattack damage and size.
- Super Nova: halve damage and sphere size.
- Infernal Manifestation: exempt from insufficient-Heat penalties.

Apply these penalties after resolving transformation enhancements and Black Flame
modifications.

Secondary damaging effects inherit the resolved damage and geometry modifiers of their
originating cast. Do not apply the same modifier twice.

Persistent Black Flame Effects
Use the following configurable initial defaults:

- Fireball impact field: 6 seconds.
- Flame Blade trail: 4 seconds.
- Speed Demon trail segments: 3 seconds.
- Fire Clone defeat field: 3 seconds.
- Flame Shield retaliation radius: 3 blocks.
- Flame Mirage cosmetic afterimage: 1 second.
- Super Nova secondary ring: 2 seconds.

Use server-side hit intervals and per-target hit tracking to prevent overlapping persistent effects
from producing unintended damage multiplication.

Black Flame burning must refresh its duration rather than stack.

Flame Avatar
The Flame Avatar must use a dedicated boss casting context that bypasses player-specific
acquisition, mastery, magical energy and Heat requirements.

The Avatar has unlimited Heat and permanently uses Black Infernal Manifestation ability
profiles.

[T03-P0172]
Give the Avatar configurable boss-specific damage, cooldowns and casting parameters.

Limit the Avatar to four simultaneously active Fire Clones.

Make the Avatar immune to ordinary Fire and Black Flame burning.

Preserve visible anticipation animations for major attacks so that the encounter remains
readable and fair.

Transformation Model Replacement
Infernal Manifestation and Black Infernal Manifestation must replace the visible player body with
the dedicated skeletal model.

Do not simply render skeletal geometry over the ordinary player skin.

Preserve the player's actual hitbox, equipment, inventory and gameplay state.

Ensure compatibility with:

- Standard and slim player models.
- First-person hands.
- Third-person animations.
- Held items.
- Armor.
- Capes.
- Elytra.
- Swimming.
- Sprinting.
- Sneaking.
- Existing casting animations.

Hide conflicting cosmetic model layers where necessary without removing their gameplay
functionality.

Restore all ordinary player rendering states when the transformation ends.

Rendering Priorities
Prioritize the following in order:

    1. Correct procedural geometry and recognizable silhouettes.
    2. Continuous geometry animation.
    3. Layered material depth and internal energy movement.
    4. Player-model attachment.

[T03-P0173]
   5. Dedicated impact and dissipation geometry.
   6. Supplemental particles.
   7. Optional background distortion.

Do not substitute excessive particles, bloom, screen shake or flashes for high-quality geometry
and materials.

Actual scene distortion is separate from shader-based internal parallax. If scene refraction is
unavailable, preserve the layered material depth and report the limitation.

Implementation Order
Implement and validate the overhaul in the following phases:

   1. Ability acquisition and progression.
   2. Heat resource calculations and persistence.
   3. Passive abilities and mastery.
   4. Centralized Fire casting profiles.
   5. Infernal Manifestation mechanics.
   6. Black Flame mechanics.
   7. Procedural Fire materials and geometry.
   8. Individual ability visual variants.
   9. Transformation models and animations.
   10.Altar of the Fire Gods and Flame Avatar.
   11.Veil Codex and HUD integration.
   12.Multiplayer, migration, performance and regression testing.

Compile and validate each phase before proceeding.

Do not consider the overhaul complete until both gameplay functionality and the Divergent Fist
visual quality standard have been satisfied.
