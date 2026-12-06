# Tab 15 — Gravity — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/15-gravity.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/15-gravity.md` to locate feature sections without rereading completed work.

**Applicable production profiles:** `blueprints/15-gravity.md` (targeted original entity/form/VFX excerpts; read the relevant feature only). Shared renderer/AI details are indexed in `REFERENCE_MAP.md`.

**Manual testing:** `manual/15-gravity.md` (source acceptance conditions remain binding; user performs in-game checks).

Use Technique Fragment and Veil Matrix terminology without changing stable IDs. Preserve only actual existing internal energy mechanics; do not introduce a universal energy system or HUD.

---

[T15-P0781]
Veilbound — Gravity Progression and
Sovereign Overhaul
1. Objective
Overhaul Gravity progression and Gravity Sovereign while preserving the existing functionality
of ordinary Gravity abilities.

The discipline should focus on:

- Entity manipulation.
- Gravitational acceleration.
- Directional gravity manipulation.
- Attraction and repulsion.
- Localized gravitational fields.
- Environmental debris.
- Spatial distortion.
- Gravity Sovereign.
- End exploration and trial-based progression.

Do not introduce a dedicated Gravity resource.

Continue using the existing magical energy, cooldown and mastery systems.

Preserve existing normal ability behavior, animations and VFX unless explicitly changed.

2. Gravity Progression
Implement the following acquisition requirements.

        Ability           Crafting recipe                      Requirements

                   Spirit Gem + Darkness Gem
   Gravity Grasp                             None
                   + Lead

[T15-P0782]
   Increase
                    2 Earth Gems + Anvil           Gravity Grasp M2
   Gravity

   Reverse          Wind Gem + Earth Gem +
                                                   Gravity Grasp M3 + Increase Gravity M2
   Gravity          Phantom Membrane

                    Reverse Gravity Scroll +
   Rotate Gravity                                  Reverse Gravity M3
                    Compass + Wind Gem

                    Wind Gem + Earth Gem +
   Repel All                                       Increase Gravity M3
                    Reversal Red Scroll

   Heavy Grav       Increase Gravity Scroll +
                                                   Increase Gravity M3 + Reverse Gravity M3
   Zone             Spirit Gem + Obsidian

   Ultimate       Heavy Grav Zone Scroll +
                                             Heavy Grav Zone M4
   Planetary Ball Darkness Gem + Nether Star

   Gravity                                         Ultimate Planetary Ball M4 + Heavy Grav
                    Gravity Shrine Trial
   Sovereign                                       Zone M4 + Finding Gravity advancement

Remove Gravity Sovereign's crafting recipe.

Correct the Gravity discipline stage ordering to reflect the actual acquisition path.

Do not introduce additional mastery requirements.

3. Finding Gravity Advancement
3.1 Acquisition
Introduce a new advancement named Finding Gravity.

[T15-P0783]
Suggested description:

"Discover the force that governs even the emptiness between worlds."

The advancement is obtained through entering the void in the End for the first time.

This is a one-time supernatural discovery event rather than an ordinary death.

3.2 Trigger Conditions
Validate the following conditions server-side:

- The player is in the End dimension.
- The player has entered the dimension's void region.
- The player has not previously completed Finding Gravity.
- The player is not already undergoing the discovery event.
- The player is eligible for ordinary survival progression.

Use the dimension's actual void boundary rather than an arbitrary fixed coordinate.

Do not trigger the event in the Overworld or Nether.

Do not trigger the event repeatedly through teleportation or dimension synchronization.

3.3 Event Sequence
   1. Detect the qualifying player entering the End void.
   2. Begin the Finding Gravity discovery event.
   3. Temporarily suspend void damage for that player.
   4. Generate a dark violet gravitational distortion around the player.
   5. Pull surrounding cosmetic particles toward the player.
   6. Generate a concentrated gravitational formation.
   7. Award the Finding Gravity advancement.
   8. Safely return the player to their Overworld respawn location.
   9. Remove all temporary event states and modifiers.
   10.Synchronize advancement completion.

The event must not remove inventory, experience, learned abilities or mastery.

3.4 Discovery Visuals
The event should visually communicate that gravity is interacting with the emptiness of the End.

Phase I — Gravitational Anomaly

[T15-P0784]
Thin violet spatial currents begin appearing around the player.

Generate:

- Curved gravitational filaments.
- Small inward-moving particles.
- Subtle localized distortion.
- Dark violet material formations.

The surrounding visual space appears to converge toward the player.

Phase II — Gravitational Concentration

Several translucent gravitational rings develop around the player.

Each ring rotates independently along a different axis.

The rings gradually contract inward.

Nearby cosmetic particles curve toward the central formation.

Phase III — Spatial Collapse

The gravitational rings converge into a concentrated dark violet formation.

Generate:

- A near-black central region.
- Thin luminous violet boundaries.
- Curved spatial surfaces.
- A brief inward-moving pressure formation.

Avoid excessive full-screen flashes.

Phase IV — Return

The gravitational formation collapses.

The player is safely transported to the Overworld.

Remaining gravitational geometry dissipates at the destination.

Award the Finding Gravity advancement once.

3.5 Safe Destination Resolution

[T15-P0785]
Resolve the player's existing Overworld respawn location.

If the configured respawn location is invalid:

- Search for a safe nearby position.
- Fall back to a safe Overworld world-spawn position when necessary.

Validate:

- Solid supporting terrain.
- Sufficient player collision space.
- Loaded destination chunks.
- Valid world-border position.
- Absence of immediate environmental hazards.

Do not overwrite the player's existing respawn location.

3.6 Persistence
Persist Finding Gravity completion through:

- Death.
- Logout.
- Dimension changes.
- Server restarts.
- Ordinary player-data migration.

Subsequent End void entries must behave normally.

The advancement must not provide permanent void immunity.

If another legitimate one-time void progression event is introduced by another discipline,
coordinate both events so eligible progression can be awarded without duplicate teleportation.

4. Gravity Shrine
4.1 Structure Concept
Introduce a rare structure named Gravity Shrine.

Gravity Shrines generate underneath outer End islands.

[T15-P0786]
The structure represents an ancient location where gravitational forces have become
concentrated and unstable.

The shrine should appear physically attached to the underside of an End island rather than
floating independently in empty space.

4.2 World Generation
Implement custom structure placement logic.

Validate:

- Outer End island location.
- Sufficient island thickness.
- Stable terrain attachment.
- Adequate arena space.
- Valid entrance placement.
- Accessible connection between the island and shrine.
- No substantial intersection with incompatible structures.
- Valid structure bounding box.

Do not generate shrines beneath the central End island.

Do not generate shrines in completely empty void regions.

Make structure rarity and placement parameters configurable.

Preserve existing End structures and world generation.

4.3 Structure Layout
The Gravity Shrine should contain:

Entrance

An opening or descending passage connecting the outer End island to the shrine beneath it.

Use existing End-compatible architectural materials.

The entrance should communicate that the player is entering an unusual gravitational
environment.

Descent Chamber

A transition area containing:

[T15-P0787]
- Suspended decorative stone fragments.
- Violet gravitational markings.
- Curved architectural formations.
- Subtle inward-moving particles.

Extreme Gravity gradually becomes visually apparent.

Central Arena

A large enclosed combat chamber.

Include:

- A circular or polygonal arena.
- Sufficient space for enemy movement.
- Multiple enemy spawn locations.
- A central Gravity Shrine altar.
- Thick structural supports.
- Suspended decorative debris.
- Violet gravitational rings.
- Dark architectural materials.

Recommended material palette:

- End Stone Bricks.
- Obsidian.
- Crying Obsidian.
- Purpur.
- Blackstone.
- Dark violet decorative materials.

The shrine should remain recognizable as a Minecraft structure.

Do not construct the entire shrine from magical emissive blocks.

Central Altar

The central altar initiates the Gravity Shrine Trial.

Visual components:

- A concentrated violet gravitational sphere.
- Slowly rotating gravitational rings.
- Suspended environmental fragments.
- Inward-moving particles.
- Animated gravitational markings.

[T15-P0788]
Use the existing trial altar framework where compatible.

5. Extreme Gravity
5.1 Functionality
Introduce a localized Extreme Gravity effect within the Gravity Shrine.

The effect applies approximately ten times ordinary gravitational acceleration.

The intended gameplay experience is:

- Dramatically reduced movement speed.
- Severely reduced jumping capability.
- Increased downward acceleration.
- Difficulty remaining airborne.
- Restricted ordinary movement.

The effect must be localized to the shrine's defined gravitational region.

Do not modify global End gravity.

5.2 Recommended Initial Values
                                        Property            Modifier

                              Gravitational acceleration   10×

                              Horizontal movement
                                                           -70%
                              speed

                              Jump strength                -80%

These are configurable initial balancing recommendations.

Actual acceleration and movement behavior must be validated against the current Minecraft
movement implementation.

[T15-P0789]
5.3 Movement Integration
Apply Extreme Gravity through controlled attribute modifiers and movement handling.

Use stable modifier identifiers.

Prevent:

- Repeated modifier stacking.
- Permanent movement reduction.
- Permanent gravity changes.
- Duplicate attribute application.
- Movement penalties persisting outside the shrine.

Remove temporary modifiers when:

- The player exits the shrine.
- The player changes dimensions.
- The player disconnects.
- The player dies.
- The gravitational region becomes invalid.

Reevaluate modifiers when a player rejoins.

5.4 Flight Interaction
Extreme Gravity should remain relevant to players possessing magical flight or directional
movement abilities.

Where necessary, apply localized restrictions to movement effects that would otherwise
completely bypass the shrine's defining mechanic.

Do not permanently disable learned flight abilities.

Do not modify flight behavior outside the shrine.

5.5 Trial Enemy Immunity
Wither Skeletons spawned specifically by the Gravity Shrine Trial must be immune to Extreme
Gravity.

They retain their normal movement and combat behavior.

Use an encounter-specific immunity flag or equivalent existing trial entity classification.

[T15-P0790]
Do not make every Wither Skeleton in the world immune to unrelated Gravity abilities.

5.6 Visual Feedback
While affected by Extreme Gravity, display:

- Downward-curving violet particles.
- Thin gravitational rings near the player's feet.
- Subtle spatial deformation.
- Small cosmetic environmental fragments pulled downward.
- Increased visual intensity near the central altar.

Do not introduce a dedicated Gravity HUD.

6. Gravity Shrine Trial
6.1 Eligibility
Require all of the following:

- Finding Gravity advancement completed.
- Heavy Grav Zone M4 or higher.
- Ultimate Planetary Ball M4 or higher.
- Valid Gravity Shrine altar.
- No incompatible active encounter.
- Existing trial ownership and eligibility requirements.

Validate all conditions server-side.

Display unmet requirements through the existing trial interface.

6.2 Activation
Upon successful activation:

   1. Register the trial owner and eligible participants.
   2. Initialize encounter state.
   3. Activate the arena's trial-specific visual effects.
   4. Ensure Extreme Gravity is applied correctly.
   5. Begin the first enemy wave.

[T15-P0791]
Do not consume additional crafting materials unless required by the existing shared trial
framework.

6.3 Encounter Identity
The Gravity Shrine Trial tests the player's ability to manipulate enemies and control space while
their own movement is severely restricted.

The encounter should encourage effective use of:

- Gravity Grasp.
- Increase Gravity.
- Reverse Gravity.
- Repel All.
- Heavy Grav Zone.
- Ultimate Planetary Ball.

Do not require specific abilities to be equipped beyond the established mastery prerequisites.

6.4 Recommended Wave Structure
                                     Enemy
                         Wave                   Encounter behavior
                                     count

                         1      4            Basic Wither Skeletons

                         2      6            Increased enemy pressure

                         3      8            Multiple spawn locations

                                             Coordinated arena
                         4      10
                                             pressure

                         5      12           Final sustained encounter

Recommended interval between waves: five seconds.

Spawn the next wave only after the current wave has been resolved.

[T15-P0792]
Use valid arena spawn positions.

Do not spawn enemies inside blocks, outside the arena or directly overlapping players.

Make wave counts, intervals and enemy attributes configurable.

6.5 Encounter Visual Progression
As the trial advances:

- Gravitational rings around the altar rotate faster.
- Suspended debris becomes more active.
- Violet architectural markings increase in intensity.
- Inward-moving particles become more concentrated.
- The central gravitational formation grows more unstable.

These visual changes must not silently increase Extreme Gravity beyond its configured value.

6.6 Failure Conditions
Use the existing trial framework's failure conditions where possible.

Potential failure conditions include:

- Trial owner death.
- Abandoning the encounter.
- Invalid arena state.
- Encounter timeout.
- No eligible participants remaining.

On failure:

- Remove trial-owned enemies.
- Remove trial-specific persistent effects.
- Reset the altar.
- Clear encounter ownership.
- Preserve existing player mastery.
- Allow the encounter to be retried.

Recommended initial retry cooldown: 60 seconds.

6.7 Completion
Upon successfully completing the final wave:

[T15-P0793]
   1. Validate encounter completion.
   2. Validate participant eligibility and contribution using the existing trial framework.
   3. Permanently unlock Gravity Sovereign for eligible players.
   4. Record successful trial completion.
   5. Display the existing ability unlock notification.
   6. Update the Veil Codex.
   7. Clean up trial-owned entities and effects.
   8. Return the altar to its completed or reusable state.

Prevent duplicate rewards.

Do not require previously legitimate Gravity Sovereign users to complete the new trial.

7. Gravity Sovereign
7.1 Acquisition
Remove Gravity Sovereign's existing crafting recipe.

Require:

- Finding Gravity advancement.
- Heavy Grav Zone M4.
- Ultimate Planetary Ball M4.
- Successful Gravity Shrine Trial completion.

Gravity Sovereign becomes a permanent learned ability after successful acquisition.

Preserve existing legitimate unlocks through migration.

7.2 Functionality
Gravity Sovereign enhances the player's existing Gravity abilities.

Preserve its current:

- Transformation duration.
- Magical energy requirements.
- Cooldown.
- Existing global modifiers.
- Mastery progression.

[T15-P0794]
- Activation conditions.

Do not introduce another transformation tier or dedicated resource.

7.3 Visual Identity
Gravity Sovereign should make the player appear to be the center of a localized gravitational
anomaly.

The transformation must communicate gravitational control rather than ordinary magical energy
emission.

Visual components:

- Orbiting environmental debris.
- Independently rotating violet gravitational rings.
- Inward-curving particles.
- Curved spatial distortion.
- Concentrated dark violet material regions.
- Movement-dependent gravitational trails.
- Increased orbital activity during spell activation.

Preserve the player's original skin and equipment.

Do not introduce physical armor or a replacement character model.

8. Environmental Debris System
8.1 Objective
Replace generic Gravity Sovereign debris with fragments that visually correspond to the player's
surrounding environment.

The debris must use actual sampled Minecraft block states.

Examples:

                  Environment                Possible debris appearance

[T15-P0795]
                Overworld plains Dirt, grass, stone

                Mountains         Stone, granite, deepslate

                Desert            Sandstone, sand, terracotta

                Nether            Netherrack, basalt, blackstone

                End               End Stone, End Stone Bricks

                                  Stone, deepslate, surrounding geological
                Underground
                                  blocks

Do not use a single generic gray rock texture in every environment.

8.2 Environmental Sampling
Sample valid solid blocks around the player.

Recommended initial sampling radius: five blocks.

Prioritize:

    1. Blocks directly supporting the player.
    2. Nearby natural terrain.
    3. Common surrounding solid materials.
    4. Other eligible environmental blocks.

Exclude:

- Air.
- Fluids.
- Temporary magical constructs.
- Invalid or invisible block states.
- Blocks requiring unsupported dynamic rendering.
- Trial entities and cosmetic geometry.

Sampling must never modify the actual world.

[T15-P0796]
8.3 Block-State Synchronization
The server should resolve and synchronize sampled block states.

Clients reconstruct the corresponding debris using Minecraft's existing block-model rendering
system.

Preserve:

- Block textures.
- Block-state variations.
- Applicable biome tinting.
- Resource-pack compatibility.
- Existing baked model materials.

Do not manually duplicate every Minecraft block texture into the mod.

8.4 Debris Geometry
Use irregularly sized fragments derived from the sampled block models.

Recommended initial values:

- Eight primary orbiting fragments.
- Fragment size between 0.15 and 0.35 blocks.
- Variable rotation speeds.
- Multiple orbital heights.
- Independently animated orientations.

The debris should resemble pieces of the environment suspended by gravity.

Avoid perfectly identical cubes moving along one rigid circular path.

8.5 Orbital Animation
Each fragment possesses independent orbital parameters.

Include:

- Orbital radius.
- Orbital inclination.
- Angular velocity.
- Vertical oscillation.
- Local rotation.

[T15-P0797]
- Fragment scale.
- Material assignment.
- Deterministic animation seed.

Use elliptical and inclined orbital paths.

Some fragments may orbit near the player's waist while others move around the shoulders or
lower body.

The formation should remain coherent without becoming mechanically symmetrical.

8.6 Environmental Refresh
Periodically resample surrounding materials as the player travels.

Recommended refresh interval: 40 ticks.

When materials change:

- Preserve each fragment's orbital position.
- Preserve its current rotation.
- Preserve its animation phase.
- Gradually replace the old material.
- Avoid resetting the entire orbital formation.

If no valid nearby materials exist, retain the last valid sample until new materials become
available.

8.7 Casting Interaction
During Gravity ability activation:

- Increase orbital velocity.
- Pull selected fragments closer to the player.
- Increase gravitational ring intensity.
- Generate additional inward-curving particles.
- Temporarily alter orbital inclinations.

After the ability resolves, smoothly return the debris to its ordinary orbital behavior.

Do not spawn additional physical entities for every cast.

8.8 Gameplay Restrictions

[T15-P0798]
Environmental debris is entirely cosmetic.

It must not:

- Remove terrain.
- Generate item drops.
- Possess physical collision.
- Damage entities.
- Block projectiles.
- Trigger pressure plates.
- Interfere with player movement.
- Generate mastery.
- Cause block updates.

Preserve any existing legitimate gameplay-based terrain manipulation performed by individual
Gravity abilities.

The new cosmetic debris system must remain independent from those mechanics.

9. Gravity Sovereign Transformation
Visuals
9.1 Gravitational Rings
Generate multiple independently animated gravitational rings surrounding the player.

Use:

- Inclined orbital planes.
- Thin violet emissive boundaries.
- Dark translucent internal surfaces.
- Animated inward-moving material currents.
- Slightly irregular ring geometry.
- Independent rotational speeds.

Avoid using a single flat horizontal ring.

The rings should suggest multiple gravitational vectors interacting around the player.

9.2 Spatial Material

[T15-P0799]
Develop or reuse a dedicated gravitational material supporting:

- Near-black internal regions.
- Violet emissive boundaries.
- Animated internal material layers.
- View-dependent apparent depth.
- Inward-moving texture coordinates.
- Curved surface deformation.
- Variable material intensity.

Use Divergent Fist as the technical quality reference.

Gravity should not resemble a recolored Fire or Lightning effect.

Its defining animation direction is inward convergence and orbital movement.

9.3 Inward-Curving Particles
Particles surrounding Gravity Sovereign should follow curved trajectories.

Rather than moving directly toward the player:

- Begin at varying distances.
- Curve along gravitational paths.
- Accelerate inward.
- Briefly orbit the central formation.
- Dissipate before intersecting the player model.

Use procedural ribbons or small meshes for larger gravitational filaments.

Particles should supplement the main geometry.

9.4 Movement Animation
While moving:

- Orbiting debris follows the player's position smoothly.
- Orbital paths stretch slightly opposite movement.
- Gravitational rings tilt toward the movement direction.
- Small curved spatial trails appear behind the player.

While stationary:

- Debris returns to stable orbital paths.
- Rings continue rotating independently.

[T15-P0800]
- Inward particle movement remains active.

9.5 Activation Animation
Phase I — Gravitational Concentration

Thin violet currents gather around the player's feet.

Nearby cosmetic fragments begin appearing and moving toward the player.

Phase II — Orbital Formation

Environmental debris rises into several orbital paths.

Gravitational rings develop around the player.

The central spatial material becomes increasingly concentrated.

Phase III — Gravitational Collapse

The rings briefly contract.

Debris accelerates inward without intersecting the player.

A dark violet pressure formation develops.

Phase IV — Sovereign Manifestation

The gravitational formation stabilizes.

Debris enters its persistent orbital animation.

The rings expand to their ordinary active positions.

Gravity Sovereign becomes active.

Match these phases to the existing transformation startup duration.

Do not increase gameplay startup solely to accommodate new cosmetics.

9.6 Deactivation
When Gravity Sovereign ends:

- Orbital velocity gradually decreases.

[T15-P0801]
- Gravitational rings contract and dissipate.
- Environmental fragments dissolve into small cosmetic particles.
- Spatial distortion fades.
- Persistent rendering states are removed.

Do not drop actual blocks or items.

10. Awakened Ability Architecture
All existing Gravity abilities receive specific enhancements while Gravity Sovereign is active.

             Ability                          Gravity Sovereign enhancement

     Gravity Grasp             Grasp multiple entities simultaneously

     Increase Gravity          Increased gravitational strength and affected area

     Reverse Gravity           Affect multiple entities within an inversion field

     Rotate Gravity            Increased movement speed while gravity is rotated

     Repel All                 Larger spherical repulsion wave

     Heavy Grav Zone           Gravitational field follows the player

                               Larger sphere, stronger attraction and additional orbiting
     Ultimate Planetary Ball
                               debris

Normal and awakened variants must share:

- Ability IDs.
- Learned states.
- Mastery progression.
- Cooldowns.

[T15-P0802]
- Acquisition requirements.
- Core casting handlers.

Do not create independently learned awakened spells.

Resolve the awakened state when the ability is successfully activated.

Persistent effects retain their resolved casting profile unless existing gameplay rules explicitly
require termination when the transformation ends.

11. Gravity Grasp
Acquisition
Craft using:

- Spirit Gem.
- Darkness Gem.
- Lead.

No mastery prerequisites.

Normal Functionality
Preserve existing single-target Gravity Grasp behavior.

Preserve normal hold duration, movement restrictions, range, energy consumption and mastery.

Gravity Sovereign Enhancement
Allow Gravity Grasp to affect multiple valid entities simultaneously.

Preserve the existing awakened hold-duration bonus.

Recommended initial maximum: five entities.

Use the existing target selection method to resolve the primary target.

Select additional eligible targets within a configurable area surrounding the primary target.

Do not automatically grasp every loaded entity.

[T15-P0803]
Awakened Visuals
Generate a central gravitational formation around the casting hand.

Several curved violet gravitational connections extend toward the affected entities.

Each entity receives an independently animated gravitational containment formation.

Visual components:

- Curved gravitational ribbons.
- Thin orbital rings around each target.
- Inward-moving material currents.
- Localized dark violet spatial deformation.
- A shared central casting formation.

The connections should follow actual target positions.

When an entity is released, its individual gravitational formation dissipates without terminating
the remaining targets.

Technical Requirements
Maintain a bounded collection of affected entity identifiers.

Remove invalid, defeated or unloaded targets safely.

Consume magical energy once per activation.

Award mastery according to the existing qualifying cast rules.

Do not multiply mastery credit by the number of affected entities.

12. Increase Gravity
Acquisition
Craft using:

- Two Earth Gems.
- Anvil.

[T15-P0804]
Require Gravity Grasp M2.

Normal Functionality
Preserve existing Increase Gravity mechanics.

Gravity Sovereign Enhancement
Increase both gravitational strength and affected area.

Recommended initial modifiers:

- Gravitational strength: 2×.
- Affected radius: 2×.

Apply the strength modifier to the ability's existing resolved gravitational effect, not the world's
global gravity.

Awakened Visuals
Generate a large gravitational formation above the affected region.

Multiple translucent violet rings descend toward the ground.

The rings should:

- Contract as they descend.
- Possess independently animated internal currents.
- Generate curved downward-moving filaments.
- Match the resolved affected area.

At ground level, generate a compressed gravitational surface.

Nearby cosmetic fragments move downward or become suspended near the ground.

The effect should visually communicate increased gravitational pressure.

Technical Requirements
Prevent gravitational modifiers from stacking indefinitely.

Remove modifiers when the effect expires or the entity leaves the affected area.

Preserve unrelated movement and gravity modifiers.

[T15-P0805]
13. Reverse Gravity
Acquisition
Craft using:

- Wind Gem.
- Earth Gem.
- Phantom Membrane.

Require:

- Gravity Grasp M3.
- Increase Gravity M2.

Normal Functionality
Preserve existing Reverse Gravity behavior.

Gravity Sovereign Enhancement
Convert the awakened variant into a multi-entity gravitational inversion field.

Recommended initial affected radius: six blocks.

Preserve existing inversion duration unless separately changed.

Awakened Visuals
Generate a broad circular gravitational formation beneath the affected entities.

Thin violet rings travel upward through the field.

Environmental fragments rise along curved paths.

Visual components:

- Upward-moving gravitational ribbons.
- Rotating inversion rings.
- Inward-curving particles.

[T15-P0806]
- Translucent spatial columns.
- Independently animated target effects.

The field should appear to reverse the gravitational direction of the affected region.

Do not render the effect as a conventional wind tornado.

Technical Requirements
Track affected entities independently.

Restore their ordinary gravitational state when the effect expires.

Prevent indefinite suspension through overlapping casts.

Do not permanently modify entity gravity attributes.

14. Rotate Gravity
Acquisition
Craft using:

- Reverse Gravity Scroll.
- Compass.
- Wind Gem.

Require Reverse Gravity M3.

Normal Functionality
Preserve existing directional gravity rotation and movement behavior.

Gravity Sovereign Enhancement
Increase movement speed while gravity is rotated.

Recommended initial modifier: +50% to the existing rotated movement speed.

[T15-P0807]
Do not increase unrelated ordinary movement speed unless already provided by Gravity
Sovereign.

Awakened Visuals
Generate thin gravitational rings aligned with the player's current gravitational orientation.

The rings rotate as the player's gravitational direction changes.

Environmental debris should reorient toward the resolved gravitational vector.

Generate:

- Directional violet spatial trails.
- Curved gravitational filaments.
- Rotating spatial reference rings.
- Subtle distortion along the direction of movement.

Visual orientation must follow actual gameplay gravity rather than remaining fixed to the world
vertical axis.

Technical Requirements
Preserve existing collision handling.

Synchronize gravitational orientation.

Interpolate visual orientation changes.

Restore ordinary gravity according to existing termination rules.

15. Repel All
Acquisition
Craft using:

- Wind Gem.
- Earth Gem.
- Reversal Red Scroll.

[T15-P0808]
Require Increase Gravity M3.

Normal Functionality
Preserve existing repulsion behavior.

Gravity Sovereign Enhancement
Generate a larger spherical repulsion wave centered on the caster.

Recommended initial radius multiplier: 2×.

The awakened wave should affect eligible entities in all supported directions rather than
appearing exclusively as a horizontal ring.

Awakened Formation
Several violet gravitational currents converge around the player's torso.

The surrounding rings briefly contract.

Orbiting debris accelerates away from the central formation.

Awakened Release
Generate an expanding spherical pressure surface.

Use:

- Multiple curved translucent shells.
- Violet emissive boundaries.
- Dark internal material regions.
- Independently expanding gravitational layers.
- Outward-moving spatial filaments.

The sphere should possess recognizable three-dimensional volume.

Do not substitute a flat expanding circle for the entire effect.

Impact
Affected entities receive localized gravitational ripple effects.

[T15-P0809]
Environmental fragments may visually move outward before dissolving.

These fragments remain cosmetic.

Technical Requirements
Resolve affected entities server-side.

Apply repulsion once per qualifying target per cast unless existing behavior specifies otherwise.

Do not repeatedly apply force because multiple visual shells intersect an entity.

16. Heavy Grav Zone
Acquisition
Craft using:

- Increase Gravity Scroll.
- Spirit Gem.
- Obsidian.

Require:

- Increase Gravity M3.
- Reverse Gravity M3.

Normal Functionality
Preserve the existing stationary gravitational field.

Gravity Sovereign Enhancement
The gravitational field follows the player instead of remaining stationary.

Preserve the existing awakened radius bonus.

Do not introduce an additional radius multiplier unless necessary to preserve current behavior.

[T15-P0810]
Awakened Visuals
Generate a persistent gravitational region centered on the caster.

Visual components:

- A broad curved gravitational boundary.
- Multiple rotating ground-level rings.
- Inclined translucent spatial surfaces.
- Downward-curving violet currents.
- Inward-moving particles.
- Cosmetic environmental fragments suspended within the region.

The outer boundary should communicate the actual gameplay radius.

The formation should resemble a moving gravitational domain rather than an ordinary player
aura.

Movement Animation
As the player moves:

- The gravitational field follows the resolved player position.
- Outer rings interpolate smoothly.
- Gravitational filaments bend opposite movement.
- Environmental fragments adjust their orbital paths.
- The field retains its existing animation phase.

Do not repeatedly recreate the entire field every tick.

Technical Requirements
Maintain one persistent field instance per originating cast.

Update its center using the caster's server-authoritative position.

Track entities entering and leaving the affected region.

Apply and remove modifiers without stacking.

Clean up the field on expiration, death, disconnect or dimension change.

[T15-P0811]
17. Ultimate Planetary Ball
Acquisition
Craft using:

- Heavy Grav Zone Scroll.
- Darkness Gem.
- Nether Star.

Require Heavy Grav Zone M4.

Normal Functionality
Preserve existing Ultimate Planetary Ball gameplay and VFX.

Gravity Sovereign Enhancement
Increase:

- Gravitational sphere size.
- Attraction strength.
- Orbiting environmental debris.
- Gravitational material complexity.

Recommended initial modifiers:

                                        Property        Modifier

                                  Sphere size           2×

                                  Attraction strength   +50%

                                  Cosmetic debris
                                                        3×
                                  count

Keep these values configurable.

[T15-P0812]
Distinguish visual sphere size from gameplay attraction radius.

Do not automatically increase every gameplay radius by the same multiplier unless explicitly
configured.

17.1 Awakened Formation
Thin gravitational currents begin converging toward the resolved sphere origin.

Environmental fragments move inward along curved trajectories.

Multiple inclined gravitational rings develop around the central point.

The formation gradually becomes denser.

17.2 Central Core
Construct a substantial three-dimensional gravitational sphere.

Inner Layer

- Near-black gravitational core.
- Concentrated violet internal material.
- Independently animated depth layers.
- Inward-moving energy currents.

Intermediate Layer

- Curved violet spatial surfaces.
- Rotating gravitational filaments.
- Irregular material deformation.
- Thin luminous boundaries.

Outer Layer

- Multiple inclined orbital rings.
- Suspended environmental fragments.
- Curved attraction trails.
- Translucent gravitational distortion surfaces.

The core should appear to pull surrounding visual material inward.

Avoid rendering the entire sphere using additive blending.

[T15-P0813]
Dark material regions must remain visibly dark.

17.3 Environmental Debris
Sample valid environmental block states around the sphere's resolved location.

Use the same environmental block-model architecture as Gravity Sovereign.

Debris should orbit the sphere at multiple distances and inclinations.

Larger fragments remain farther from the core.

Smaller fragments may follow tighter orbital paths.

Fragments should rotate independently.

Do not remove actual terrain for cosmetic purposes.

Preserve existing legitimate terrain interactions separately.

17.4 Persistent Attraction
While Ultimate Planetary Ball remains active:

- Internal material layers continuously converge inward.
- Gravitational rings rotate independently.
- Environmental debris follows orbital paths.
- Thin spatial currents curve toward the sphere.
- Attraction visuals respond to the resolved gameplay region.

Affected entities should receive localized gravitational visual feedback.

Do not generate additional gameplay attraction merely because cosmetic filaments are present.

17.5 Dissipation
Preserve the existing ability termination behavior.

Adapt the awakened visual sequence accordingly.

Environmental fragments should dissolve or disperse cosmetically.

Gravitational rings contract or expand according to the existing resolved termination effect.

Remove all persistent rendering and gameplay state.

[T15-P0814]
18. Shared Gravity Rendering Architecture
Inspect the current rendering implementation before developing new components.

Potential reference components include:

- DivergentFistLayer.
- PortalMaterials.
- SpellMaterials.
- SpellSurfaces.
- SpellVisuals.
- Existing Gravity renderers.
- Existing block-model rendering utilities.
- Existing transformation rendering layers.

Verify actual source names and architecture.

18.1 Reusable Geometry
Develop or reuse components for:

- Gravitational rings.
- Curved spatial surfaces.
- Layered gravitational spheres.
- Environmental debris.
- Orbital trajectories.
- Inward-moving ribbons.
- Spherical repulsion waves.
- Directional gravity fields.
- Target-attached gravitational effects.

Do not implement separate incompatible rendering systems for every Gravity ability.

18.2 Material Depth
Use Divergent Fist as the minimum technical quality reference.

Support:

- Animated internal material layers.
- Apparent view-dependent depth.

[T15-P0815]
- Dark internal material regions.
- Emissive boundaries.
- Smooth procedural deformation.
- Independently animated surfaces.
- Deterministic visual seeds.

Gravity materials should emphasize orbital movement, inward convergence and spatial
curvature.

Do not merely recolor existing elemental materials.

18.3 Spatial Distortion
Use localized spatial distortion where the existing rendering pipeline supports it.

Distinguish between:

- Internal material parallax.
- Procedural surface deformation.
- Actual scene refraction.

Do not describe material parallax as actual environmental distortion.

Implement scene refraction only when supported by the rendering architecture.

18.4 Rendering Performance
Use:

- Distance-based mesh resolution.
- Frustum culling.
- Cached baked block models.
- Reusable mesh buffers.
- Material batching.
- Configurable debris limits.
- Configurable orbital ring counts.
- Partial-tick interpolation.
- Deterministic animation seeds.
- Configurable particle limits.

Do not create physical Minecraft entities for every cosmetic fragment.

Do not transmit procedural mesh vertices every tick.

[T15-P0816]
19. Centralized Casting Pipeline
Integrate Gravity Sovereign enhancements into the existing Gravity casting architecture.

Recommended sequence:

   1. Validate ability acquisition.
   2. Validate cooldown.
   3. Validate magical energy.
   4. Validate target and activation conditions.
   5. Resolve mastery modifiers.
   6. Determine Gravity Sovereign state.
   7. Resolve the ordinary or awakened casting profile.
   8. Apply ability-specific awakened modifiers.
   9. Validate resolved target and geometry parameters.
   10.Commit successful activation.
   11.Consume magical energy once.
   12.Apply cooldown once.
   13.Execute the resolved ability variant.
   14.Synchronize gameplay and visual parameters.
   15.Award qualifying mastery.

Do not create independent casting transactions for awakened secondary effects.

Cast Snapshot
Store relevant resolved information:

- Ability ID.
- Unique cast ID.
- Owner.
- Mastery.
- Gravity Sovereign state.
- Resolved gravitational strength.
- Resolved radius.
- Resolved duration.
- Maximum affected entities.
- Gravitational direction.
- Field tracking behavior.
- Environmental block states.
- Visual animation seed.

Persistent effects must inherit their originating cast's resolved values.

[T15-P0817]
Do not repeatedly apply awakening multipliers in secondary handlers.

20. Gravitational Effect Safety
Gravity abilities manipulate entity movement and attributes.

Use a centralized modifier or effect ownership system wherever possible.

Prevent:

- Permanent gravity changes.
- Permanent movement penalties.
- Indefinite entity suspension.
- Recursive gravitational effects.
- Uncontrolled entity accumulation.
- Repeated force application from duplicate events.
- Conflicting modifiers overwriting unrelated effects.
- Persistent fields surviving invalid ownership.

Use stable modifier identifiers and explicit ownership.

Respect existing:

- PvP rules.
- Friendly-fire rules.
- Entity immunity rules.
- Protection systems.
- World borders.
- Dimension restrictions.
- Existing magical damage rules.

Do not allow cosmetic geometry to determine gameplay collision.

21. Multiplayer Synchronization
Keep the following server-authoritative:

- Finding Gravity eligibility.
- Finding Gravity completion.

[T15-P0818]
- Safe destination resolution.
- Gravity Shrine placement.
- Extreme Gravity modifiers.
- Trial eligibility.
- Trial ownership.
- Enemy waves.
- Gravity Sovereign acquisition.
- Gravity Sovereign activation.
- Awakened variant selection.
- Entity attraction and repulsion.
- Gravitational field positions.
- Environmental material sampling.
- Mastery progression.

Synchronize sufficient information for clients to reconstruct visuals.

Examples:

- Ability ID.
- Active transformation state.
- Resolved awakened profile.
- Casting origin.
- Target identifiers.
- Resolved radius.
- Gravitational direction.
- Field center.
- Sampled block states.
- Animation start tick.
- Deterministic visual seed.

Generate cosmetic geometry client-side.

Do not synchronize individual debris positions every tick when deterministic orbital animation
can reconstruct them.

22. Persistent Effect Cleanup
Remove or terminate persistent Gravity effects when:

- Their duration expires.
- Their owner dies.
- Their owner disconnects.

[T15-P0819]
- Their owner changes dimensions.
- Their associated encounter becomes invalid.
- Their target is no longer valid.
- Their supporting world state becomes invalid.

Cleanup must remove:

- Temporary gravitational modifiers.
- Temporary movement modifiers.
- Entity suspension states.
- Persistent attraction fields.
- Persistent repulsion states.
- Cosmetic environmental debris.
- Transformation rendering states.
- Trial-owned entities where applicable.

Do not remove unrelated active ability effects.

Ensure cleanup operations are safe to execute repeatedly.

23. Mastery Preservation
Preserve existing mastery objectives for:

- Gravity Grasp.
- Increase Gravity.
- Reverse Gravity.
- Rotate Gravity.
- Repel All.
- Heavy Grav Zone.
- Ultimate Planetary Ball.
- Gravity Sovereign.

Do not introduce new mastery requirements beyond the revised acquisition table.

Normal and awakened variants contribute to the same mastery progression.

Prevent duplicate mastery from:

- Individual cosmetic fragments.
- Multiple visual rings.
- Repeated modifier application.

[T15-P0820]
- Duplicate target events.
- Secondary gravitational effects.
- Trial-owned visual effects.

Preserve existing legitimate mastery progress during migration.

24. Veil Codex Integration
Update the Gravity Technique Path.

Display:

- Revised crafting recipes.
- Revised mastery prerequisites.
- Correct acquisition ordering.
- Finding Gravity advancement.
- Gravity Shrine location information.
- Gravity Shrine Trial eligibility.
- Gravity Sovereign acquisition.
- Gravity Sovereign awakened enhancements.

Remove Gravity Sovereign's obsolete crafting recipe.

Finding Gravity Entry
Display the advancement's discovery requirement and completion state.

Explain that it is a one-time discovery event in the End.

Gravity Shrine Entry
Display:

- Finding Gravity requirement.
- Heavy Grav Zone M4 requirement.
- Ultimate Planetary Ball M4 requirement.
- Trial completion state.
- Gravity Sovereign reward.

Gravity Sovereign Entry

[T15-P0821]
Explain that Gravity Sovereign enhances existing Gravity abilities and surrounds the player with
environmental debris controlled by gravitational forces.

Display each awakened enhancement under its corresponding ordinary ability.

Do not display awakened variants as independently learnable spells.

Do not introduce a Gravity resource bar.

25. Persistence and Migration
Preserve:

- Existing Gravity ability unlocks.
- Existing Gravity mastery ranks.
- Existing mastery progress.
- Existing equipped Gravity abilities.
- Existing Gravity Sovereign unlocks.
- Existing legitimate progression.

Persist newly introduced:

- Finding Gravity completion.
- Gravity Shrine Trial completion.
- Relevant encounter progression.
- Permanent Gravity Sovereign acquisition.

Existing players who already legitimately unlocked Gravity Sovereign must retain access.

Do not require them to obtain Finding Gravity or complete the Gravity Shrine Trial retroactively.

Do not automatically grant Finding Gravity merely because Gravity Sovereign was previously
unlocked.

Apply revised acquisition requirements to future unlocks.

Migration must be server-authoritative, backward-compatible and idempotent.

26. Configuration

[T15-P0822]
Make new balancing parameters configurable.

Include:

- Gravity Shrine generation rarity.
- Structure placement restrictions.
- Extreme Gravity acceleration multiplier.
- Extreme Gravity movement penalty.
- Extreme Gravity jump penalty.
- Trial wave counts.
- Trial enemy attributes.
- Wave intervals.
- Trial retry cooldown.
- Gravity Grasp awakened target count.
- Increase Gravity awakened strength.
- Increase Gravity awakened radius.
- Reverse Gravity awakened radius.
- Rotate Gravity awakened movement speed.
- Repel All awakened radius.
- Ultimate Planetary Ball awakened size.
- Ultimate Planetary Ball awakened attraction strength.
- Environmental sampling radius.
- Environmental sampling interval.
- Environmental debris count.
- Environmental debris size.
- Orbital animation speed.
- Gravitational ring count.
- Material animation intensity.
- Spatial distortion intensity.
- Rendering distance and mesh resolution.

Preserve existing values where no replacement has been specified.

> Manual acceptance/report section relocated to `manual/15-gravity.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

28. Implementation Order
   1. Audit existing Gravity abilities and progression.
   2. Update crafting recipes.
   3. Update mastery prerequisites.
   4. Correct discipline stage ordering.
   5. Remove Gravity Sovereign's crafting recipe.
   6. Implement Finding Gravity advancement.
   7. Implement the one-time End void event.
   8. Implement safe Overworld destination resolution.
   9. Implement Gravity Shrine structure placement.
   10.Build the Gravity Shrine structure.
   11.Implement localized Extreme Gravity.
   12.Implement trial enemy immunity.
   13.Implement the Gravity Shrine Trial.
   14.Integrate permanent Gravity Sovereign acquisition.
   15.Implement environmental block-state sampling.
   16.Implement cosmetic environmental debris rendering.
   17.Implement continuous orbital animation.
   18.Improve Gravity Sovereign transformation visuals.
   19.Implement centralized awakened variant resolution.
   20.Implement Gravity Grasp enhancement.
   21.Implement Increase Gravity enhancement.

[T15-P0826]
   22.Implement Reverse Gravity enhancement.
   23.Implement Rotate Gravity enhancement.
   24.Implement Repel All enhancement.
   25.Implement Heavy Grav Zone tracking.
   26.Implement Ultimate Planetary Ball enhancement.
   27.Implement multiplayer synchronization.
   28.Complete persistent effect cleanup.
   29.Update the Veil Codex.
   30.Implement player-data migration.
   31.Compile and perform regression testing.

29. Final Implementation Directive
Implement Gravity as a cohesive battlefield manipulation discipline.

The ordinary progression should advance from individual entity manipulation into increasingly
advanced gravitational fields and spatial control.

Finding Gravity introduces the player to supernatural gravitational manipulation within the End.

The Gravity Shrine Trial tests the player's ability to overcome extreme gravitational conditions.

Gravity Sovereign represents mastery over gravitational forces and transforms the player into
the center of a localized gravitational anomaly.

Its defining visual characteristics should be:

- Dynamically sampled environmental debris.
- Independently animated orbital trajectories.
- Dark violet gravitational materials.
- Layered internal material depth.
- Inward-curving spatial currents.
- Multiple inclined gravitational rings.
- Three-dimensional repulsion waves.
- Large gravitational spheres.
- Localized spatial distortion.

Preserve normal ability behavior and existing mastery objectives.

Do not introduce a dedicated Gravity resource.

[T15-P0827]
Do not introduce another awakening or additional ultimate.

Do not modify unrelated disciplines.

After implementation, compile the project and report:

- Implemented features.
- Modified source files.
- Updated recipes.
- Updated prerequisites.
- Finding Gravity implementation.
- Safe teleportation behavior.
- Gravity Shrine generation architecture.
- Extreme Gravity implementation.
- Trial mechanics.
- Environmental debris architecture.
- Gravity Sovereign visual changes.
- Awakened ability enhancements.
- Multiplayer synchronization.
- Persistent effect cleanup.
- Migration results.
- Veil Codex changes.
- Compilation results.
- Testing results.
- Remaining limitations.
- Deviations from this specification.

Do not claim implementation or testing success without performing the corresponding work.
