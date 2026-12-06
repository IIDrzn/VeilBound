# Tab 10 — Hollow — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/10-hollow.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/10-hollow.md` to locate feature sections without rereading completed work.

**Applicable production profiles:** `blueprints/10-hollow.md` (targeted original entity/form/VFX excerpts; read the relevant feature only). Shared renderer/AI details are indexed in `REFERENCE_MAP.md`.

**Manual testing:** `manual/10-hollow.md` (source acceptance conditions remain binding; user performs in-game checks).

Use Technique Fragment and Veil Matrix terminology without changing stable IDs. Preserve only actual existing internal energy mechanics; do not introduce a universal energy system or HUD.

---

[T10-P0515]
Veilbound — Hollow Progression and
Vasto Lorde Overhaul
1. Objective
Overhaul the Hollow discipline's acquisition requirements, remove obsolete mechanics and
introduce a manually activated incomplete Vasto Lorde transformation.

The Hollow discipline should focus on:

- Spiritual evolution.
- Hueco Mundo exploration.
- Trial-based progression.
- High-speed movement.
- Spiritual energy manipulation.
- Defensive reinforcement.
- Powerful Cero manifestations.
- Hollowfication.
- Sudo Vasto Lorde.
- True Vasto Lorde.

Preserve the existing magical energy, cooldown and mastery systems.

2. Remove Obsolete Systems
2.1 Resurrección
Completely remove Resurrección as an obtainable, selectable and usable ability.

Remove its:

- Crafting recipe.

[T10-P0516]
- Acquisition requirements.
- Spell selection entry.
- Progression nodes.
- Dedicated transformation handlers.
- Mastery requirements.
- Localization.
- Networking references.
- Dedicated rendering logic.
- Veil Codex entry.

Replace its progression position with Sudo Vasto Lorde.

Preserve shared components used by Hollowfication, Hollow Rebirth and true Vasto Lorde.

2.2 Negación
Completely remove Negación.

Remove all associated acquisition, casting, rendering, progression and networking logic.

Do not remove Caja Negación.

Caja Negación remains a separate retained ability.

2.3 Hollow Pressure
Completely remove the numerical Hollow Pressure system.

Remove:

- Hollow Pressure capacity.
- Pressure generation.
- Pressure consumption.
- Pressure decay.
- Pressure-dependent damage bonuses.
- Pressure-dependent charge-time reductions.
- HUD indicators.
- Action bar messages.
- Dedicated synchronization packets.
- Obsolete player-data fields.
- Pressure-related progression requirements.

Preserve unrelated mastery-based modifiers and transformation bonuses.

All Hollow abilities should continue using ordinary magical energy and cooldowns.

[T10-P0517]
3. Revised Hollow Progression
    Ability            Acquisition                         Requirements

              Mask Shard + Fire Gem +
 Bala                                       None
              Wind Gem

 Pesquisa     Menos Forest Trial            Existing trial requirements

              Adjuchas Hunting Grounds
 Sonído                                     Bala M2
              Trial

              Menos Core + Fire Gem +
 Cero                                       Bala M3 + Pesquisa learned
              Spirit Gem

              Adjuchas Fang + Espada Crest
 Hierro                                    Pesquisa learned
              + Earth Gem

              Menos Core + Adjuchas Fang
 Cero Doble                              Cero M3 + Hierro learned
              + Cero Scroll

 Gran Rey
              Las Noches Espada Trial       Cero M4
 Cero

 Caja         Adjuchas Fang + Espada Crest
                                           Hierro M4 + Gran Rey Cero learned
 Negación     + Darkness Gem

 Garganta     Mask Shard + Wind Gem +
                                            Pesquisa M4
 Echo         Ender Pearl

 Sudo Vasto   Qualifying End void discovery Active Hollowfication + Cero M5 + Gran
 Lorde        event                         Rey Cero M4 + Hierro M2

[T10-P0518]
Preserve existing ability tiers unless explicitly changed.

Preserve the existing true Vasto Lorde acquisition system.

Do not introduce additional mastery gates.

4. Hollow Trials
Preserve the existing:

- Menos Forest Trial.
- Adjuchas Hunting Grounds Trial.
- Las Noches Espada Trial.

Preserve existing structures, enemies, encounter mechanics, difficulty, ownership rules and
reward handling.

Menos Forest
Reward Pesquisa through the existing trial.

Adjuchas Hunting Grounds
Require Bala M2 before activating the trial.

Reward Sonído upon successful completion.

Las Noches Espada Trial
Require Cero M4 before activating the trial.

Reward Gran Rey Cero upon successful completion.

Validate all prerequisites server-side.

Prevent duplicate rewards and preserve existing legitimate trial completion.

[T10-P0519]
5. Sudo Vasto Lorde Acquisition
5.1 Requirements
Require all of the following:

- Cero M5.
- Gran Rey Cero M4.
- Hierro M2.
- Hollowfication currently active.
- Entry into the End void.
- Sudo Vasto Lorde not previously unlocked.

This is a one-time supernatural discovery event.

Do not require a crafting recipe.

5.2 Shared Void Event Infrastructure
Reuse the Finding Gravity event infrastructure introduced by the Gravity discipline.

Maintain independent eligibility and completion flags for each discovery.

A player may qualify for:

- Finding Gravity only.
- Sudo Vasto Lorde only.
- Both discoveries simultaneously.
- Neither discovery.

If both discoveries qualify during the same void entry, award both unlocks through a single event
and perform only one return teleportation.

Completing Finding Gravity must not prevent a later eligible Sudo Vasto Lorde discovery.

5.3 Event Sequence
   1. Detect the player entering the End void.
   2. Validate Sudo Vasto Lorde requirements.
   3. Temporarily suspend ordinary void damage for the discovery event.
   4. Generate a concentrated Hollow energy manifestation.
   5. Render a brief incomplete Vasto Lorde mask formation.
   6. Permanently unlock Sudo Vasto Lorde.

[T10-P0520]
   7. Safely return the player to their Overworld respawn location.
   8. Clear temporary event states.
   9. Synchronize progression.

Preserve inventory, experience, learned abilities and mastery.

Do not grant permanent void immunity.

Persist discovery completion across deaths, logout and server restarts.

5.4 Discovery Visuals
The event should communicate an incomplete manifestation of the player's existing Hollow
power.

Generate:

- Dark red spiritual currents.
- Near-black internal energy formations.
- Inward-moving crimson filaments.
- A concentrated spiritual formation surrounding the player.
- Brief fragments of the incomplete Hollow mask.
- Curved pressure surfaces.

The energy gradually converges around the player before the return teleportation.

If Finding Gravity also qualifies, combine the violet gravitational and crimson Hollow effects into
a coordinated discovery sequence without creating duplicate gameplay events.

6. Transformation Architecture
Implement three distinct Hollow casting profiles.

                     Profile                         Description

               Normal             Existing ordinary Hollow abilities

[T10-P0521]
               Sudo Vasto
                                  Controlled, incomplete Vasto Lorde power
               Lorde

                                  Existing stronger defeat-triggered
               Vasto Lorde
                                  transformation

Hollowfication remains a separate existing mechanic.

Preserve Hollow Rebirth.

Sudo Vasto Lorde and true Vasto Lorde must never be active simultaneously.

Both transformations should reuse the same transformed ability handlers with separate
configurable numerical profiles.

Do not duplicate the entire Vasto Lorde system.

7. Sudo Vasto Lorde
7.1 Functionality
Sudo Vasto Lorde is a manually activated transformation.

It represents incomplete but controlled access to Vasto Lorde power.

Unlike true Vasto Lorde:

- It does not require player defeat.
- The player remains standing during activation.
- Its enhancements are weaker.
- Its mask is incomplete.
- It uses ordinary transformation activation controls.

Preserve the existing true Vasto Lorde trigger and behavior.

7.2 Recommended Initial Values
- Tier: SS.

[T10-P0522]
- Base duration: 30 seconds.
- Base cooldown: 120 seconds.
- Activation duration: approximately three seconds.
- Energy requirement: use the former Resurrección energy requirement as an initial
        reference.

These values are configurable starting recommendations.

Inspect the existing transformation system before assigning final values.

7.3 Mastery
Progress Sudo Vasto Lorde mastery through meaningful successful Hollow ability usage while
transformed.

Do not grant mastery simply for repeatedly activating and deactivating the transformation.

Preserve true Vasto Lorde's existing mastery behavior.

8. Sudo Vasto Lorde Model and Cosmetics
8.1 Model Reuse
Reuse the existing Vasto Lorde:

- Player model.
- Textures.
- Body geometry.
- Aura.
- Hair geometry, if present.
- Animation controller.
- Rendering layers.
- Transformation infrastructure.

Do not create a completely separate character model.

The incomplete mask should be the primary cosmetic distinction.

8.2 Broken Mask

[T10-P0523]
Create a dedicated Sudo Vasto Lorde mask variant.

The mask is broken vertically down the middle.

One half retains the existing Vasto Lorde mask geometry.

The opposite half exposes the corresponding portion of the player's face.

The broken boundary should contain:

- Irregular bone-like edges.
- Small angular fractures.
- Subtle dark internal shading.
- Thin crimson spiritual energy along selected fractures.

Do not simply make half of the existing mask texture transparent if the underlying geometry
remains visibly present.

Use an actual partial mask mesh or an appropriate model-part visibility system.

Preserve the existing complete mask for true Vasto Lorde.

8.3 Aura
Reuse the existing Vasto Lorde aura.

Sudo Vasto Lorde should exhibit slightly lower intensity and density than true Vasto Lorde.

Its appearance should communicate incomplete spiritual power without requiring a completely
different color palette.

Do not replace the existing aura with ordinary particles.

8.4 Standing Transformation Animation
The player must remain standing throughout Sudo Vasto Lorde activation.

Phase I — Spiritual Concentration

Dark red energy gathers around the player's feet and torso.

Thin spiritual currents begin rotating around the limbs.

The player remains upright.

[T10-P0524]
Phase II — Energy Manifestation

Spiritual energy expands around the body.

The existing Vasto Lorde model begins manifesting.

Several curved energy formations travel upward.

Phase III — Incomplete Mask Formation

The partial mask develops over one side of the face.

Thin crimson currents travel along the broken edge.

Small cosmetic spiritual fragments dissipate from the incomplete side.

Phase IV — Stabilization

The aura settles into its persistent transformed state.

Sudo Vasto Lorde becomes active.

Do not play the existing defeat, falling, recovery or rising animation used by true Vasto Lorde.

8.5 Deactivation
Reuse the existing transformation termination infrastructure.

Gradually dissolve the incomplete mask and transformed model into spiritual energy.

Restore the original player appearance correctly.

Remove all temporary rendering and gameplay states.

9. True Vasto Lorde Preservation
Preserve true Vasto Lorde's existing:

- Acquisition.
- Defeat-triggered activation.
- Complete mask.
- Player model.

[T10-P0525]
- Transformation animation.
- Aura.
- Existing global gameplay modifiers.
- Duration.
- Cooldown.
- Mastery behavior.

True Vasto Lorde receives the new transformed Hollow ability variants but uses stronger
numerical modifiers than Sudo Vasto Lorde.

Do not replace true Vasto Lorde with the manually activated transformation.

If true Vasto Lorde legitimately activates while Sudo Vasto Lorde is active, terminate the
incomplete transformation before activating the true form.

Preserve the existing defeat-trigger eligibility rules.

10. Transformed Ability Overview
         Ability                           Transformation enhancement

   Bala            Three rapid projectiles

   Pesquisa        Increased detection range and entity highlighting

                   Increased speed and distance, spiritual afterimages and one additional
   Sonído
                   charge

   Cero            Larger red-and-black beam with reduced charge time

   Hierro          Increased defense and temporary Hollow plating

   Cero Doble      Two opposing continuous Cero beams with full player rotation

[T10-P0526]
   Gran Rey
                  Substantially larger beam with spiraling outer energy
   Cero

   Caja
                  Increased confinement duration
   Negación

   Garganta
                  Unchanged
   Echo

Both transformations use the same fundamental variants.

True Vasto Lorde receives stronger numerical enhancements.

Normal and transformed variants must share:

- Ability IDs.
- Mastery.
- Cooldowns.
- Learned states.
- Core casting handlers.

Do not create separate spellbook entries for transformed variants.

11. Bala
Acquisition
Craft using:

- Mask Shard.
- Fire Gem.
- Wind Gem.

No mastery prerequisites.

Normal Behavior

[T10-P0527]
Preserve the existing Bala projectile, damage, speed, cooldown, energy consumption and
mastery.

Transformed Behavior
Fire three Bala projectiles in rapid succession.

All three projectiles originate from one successful activation.

Recommended interval: three ticks between projectiles.

Use a shared originating cast identifier.

Consume magical energy once and apply cooldown once.

Transformed Visuals
Each Bala should appear as a compact, concentrated spiritual projectile.

Generate:

- A luminous red core.
- A dark crimson intermediate layer.
- Thin near-black spiritual currents.
- A short directional energy trail.
- A compact release pressure ring.

The projectiles should emerge in rapid succession rather than appearing simultaneously.

Use actual three-dimensional projectile geometry.

True Vasto Lorde projectiles should have greater material intensity and stronger impact
formations.

Impact
Generate a concentrated spiritual burst.

Use expanding curved surfaces and short detached crimson filaments.

Do not generate additional gameplay damage from cosmetic fragments.

[T10-P0528]
12. Pesquisa
Acquisition
Complete the Menos Forest Trial.

Normal Behavior
Preserve existing spiritual detection mechanics.

Transformed Behavior
Increase detection range.

Highlight valid detected entities.

Preserve existing target eligibility and detection restrictions.

Transformed Visuals
Generate a thin spiritual detection sphere expanding from the caster.

The sphere should contain:

- Translucent crimson curved surfaces.
- Thin concentric spatial ripples.
- Subtle internal material depth.
- Independently expanding spiritual filaments.

Detected entities receive a restrained spiritual outline or marker.

Avoid large opaque effects obscuring detected entities.

The visual detection boundary should match the resolved gameplay range.

True Vasto Lorde receives a greater detection radius than Sudo Vasto Lorde.

13. Sonído

[T10-P0529]
Acquisition
Require Bala M2.

Complete the Adjuchas Hunting Grounds Trial.

Normal Behavior
Preserve existing Sonído movement, collision handling, charges and cooldowns.

Transformed Behavior
Increase:

- Movement speed.
- Travel distance.
- Spiritual afterimage quality.

Grant one additional maximum charge while transformed.

Do not reset existing cooldowns or refill all charges when activating a transformation.

Clamp available charges to the normal maximum when the transformation expires.

Transformed Visuals
Departure

Generate a concentrated spiritual pressure formation at the player's original location.

Leave a brief pose-matched afterimage.

Movement

Generate:

- Thin elongated crimson spiritual trails.
- Near-black internal energy filaments.
- Directional curved pressure surfaces.
- Subtle localized distortion.

Arrival

[T10-P0530]
Generate a compact spiritual ripple at the resolved destination.

Remaining trails contract and dissipate.

The afterimages must remain cosmetic.

Do not create physical duplicate player entities.

True Vasto Lorde should have faster movement and greater travel distance.

Preserve collision and destination validation.

14. Cero
Acquisition
Require:

- Bala M3.
- Pesquisa learned.

Craft using:

- Menos Core.
- Fire Gem.
- Spirit Gem.

Normal Behavior
Preserve existing Cero behavior.

Transformed Behavior
Generate a larger red-and-black Cero beam.

Reduce charge time.

Preserve existing firing controls and beam behavior.

Formation

[T10-P0531]
Spiritual energy converges toward the existing Cero casting origin.

Generate:

- A concentrated dark crimson sphere.
- Near-black internal regions.
- Thin red spiritual filaments.
- Independently rotating outer currents.
- Curved compression surfaces.

The formation becomes denser as charging progresses.

Beam Geometry
Construct the transformed Cero using multiple independent procedural layers.

Inner Core

A concentrated luminous red beam with animated internal energy.

Intermediate Layer

Dark crimson and near-black material currents moving along the beam.

Outer Layer

Irregular curved surfaces and rotating spiritual filaments.

The outer beam boundary should continuously deform.

Use independently animated material layers and view-dependent apparent depth.

Do not represent the beam as a flat billboard or a uniform glowing cylinder.

Release
Generate a compact expanding pressure formation at the casting origin.

The beam extends along the resolved direction.

Detached spiritual filaments briefly follow the beam's outer boundary.

Impact

[T10-P0532]
At the resolved impact location, generate:

- A concentrated red-and-black energy formation.
- Expanding curved pressure surfaces.
- Directional spiritual fragments.
- Brief localized distortion where supported.

True Vasto Lorde should produce a larger beam and shorter charge time than Sudo Vasto
Lorde.

15. Hierro
Acquisition
Require Pesquisa learned.

Craft using:

- Adjuchas Fang.
- Espada Crest.
- Earth Gem.

Normal Behavior
Preserve existing defensive mechanics.

Transformed Behavior
Increase Hierro's defensive effectiveness.

Temporarily render Hollow plating while Hierro is active.

This plating is an ability-specific cosmetic effect, not permanent transformation armor.

Visuals
Generate thin bone-like spiritual plates attached to selected player model regions.

Potential attachment regions:

[T10-P0533]
- Forearms.
- Shoulders.
- Upper torso.
- Lower legs.

The plating should follow animated player model parts.

Use pale bone-colored material with dark recessed regions and subtle crimson spiritual
currents.

Do not introduce actual equipment items or modify armor slots.

Defensive Interaction
When Hierro successfully reduces incoming damage:

- Generate a localized impact ripple.
- Briefly illuminate the relevant plating region.
- Produce small cosmetic spiritual fragments.
- Return the material to its ordinary active appearance.

True Vasto Lorde should provide stronger defensive reinforcement.

Remove plating when Hierro ends.

16. Cero Doble
Acquisition
Require:

- Cero M3.
- Hierro learned.

Craft using:

- Menos Core.
- Adjuchas Fang.
- Cero Scroll.

[T10-P0534]
Normal Behavior
Preserve existing Cero Doble behavior outside transformations.

Transformed Behavior
Cero Doble becomes a rotating dual-beam manifestation.

The player:

   1. Charges Cero energy in both hands.
   2. Extends both arms outward.
   3. Fires two opposing continuous Cero beams.
   4. Rotates through one complete circle.
   5. Terminates both beams.
   6. Returns to ordinary movement and animation.

Both beams belong to one authoritative cast.

16.1 Recommended Animation Timing
                                       Phase              Duration

                           Initial energy gathering       10 ticks

                           Dual Cero formation            20 ticks

                           Continuous firing and rotation 40 ticks

                           Dissipation and recovery       10 ticks

Total recommended duration: four seconds.

These timings are configurable and must be validated against the existing combat system.

16.2 Charging Animation
Generate an independent Cero formation in each hand.

[T10-P0535]
Both formations contain:

- Concentrated crimson cores.
- Near-black internal material.
- Rotating spiritual currents.
- Thin detached filaments.
- Curved compression surfaces.

Energy should visibly travel along both forearms toward the hands.

The formations remain attached to the animated hand positions.

16.3 Firing Pose
Extend both arms outward horizontally or according to the existing model's appropriate casting
pose.

Each beam originates from its corresponding hand.

The beams extend in opposite directions.

Do not originate both beams from the player's torso or eye position.

16.4 Rotation
Rotate the player through one complete 360-degree revolution during the continuous firing
phase.

Both beams must remain synchronized with the resolved player orientation.

Use one shared rotation timeline.

Recommended behavior:

- Restrict ordinary movement during the firing phase.
- Temporarily control body rotation.
- Preserve appropriate camera behavior.
- Restore ordinary movement and rotation controls afterward.

Do not force permanent camera changes.

16.5 Beam Geometry
Each beam uses the transformed Cero material architecture.

[T10-P0536]
Generate:

- A concentrated red core.
- Dark intermediate spiritual currents.
- Irregular emissive boundaries.
- Animated outer surfaces.
- Directional internal material flow.
- Detached crimson filaments.

The beams should remain visually continuous throughout rotation.

Do not repeatedly spawn independent short-lived projectile entities to simulate the beams.

16.6 Rotational Visuals
As the beams rotate:

- Generate curved spiritual trails behind their previous positions.
- Produce thin circular pressure surfaces around the caster.
- Accelerate the existing transformation aura.
- Stretch selected outer beam filaments opposite rotation.

These trails are cosmetic and must not possess independent hit detection.

16.7 Collision
Calculate beam collision server-side using the current resolved hand origins, beam directions,
lengths and radii.

Synchronize the visual geometry to those resolved values.

Preserve existing damage intervals.

Prevent a target from receiving uncontrolled duplicate damage merely because both beams or
their cosmetic trails overlap.

Maintain shared cast-level hit tracking where appropriate.

16.8 Completion
When rotation completes:

- Terminate both beams.
- Contract both hand formations.

[T10-P0537]
- Dissipate remaining spiritual trails.
- Restore normal player movement.
- Restore normal animation control.
- Clear temporary casting state.

Perform the same cleanup if the cast is interrupted.

16.9 True Vasto Lorde Enhancement
True Vasto Lorde uses the same rotating dual-beam architecture.

Increase beam dimensions, damage and material intensity through the true Vasto Lorde profile.

Do not introduce additional rotations or independent casts unless explicitly requested.

17. Gran Rey Cero
Acquisition
Require Cero M4.

Complete the Las Noches Espada Trial.

Normal Behavior
Preserve existing Gran Rey Cero functionality and VFX.

Transformed Behavior
Generate a substantially larger spiritual beam with a spiraling outer energy layer.

Gran Rey Cero should remain visually distinct from ordinary transformed Cero.

Formation
Generate a large concentrated spiritual formation at the existing casting origin.

Use:

[T10-P0538]
- A near-black central region.
- Concentrated red-white internal energy.
- Independently rotating crimson layers.
- Thin spiritual filaments.
- Several curved compression rings.
- An unstable outer material boundary.

The formation should appear denser and more complex than ordinary Cero.

Beam Geometry
Central Core

A large concentrated spiritual beam with animated internal depth.

Intermediate Layer

Turbulent red-and-black material currents moving along the beam.

Outer Spiral

Generate multiple procedural helical energy ribbons surrounding the central beam.

The ribbons should:

- Rotate independently.
- Travel along the beam's length.
- Possess irregular width.
- Deform over time.
- Contain layered spiritual materials.
- Remain synchronized with the beam's actual dimensions.

Do not use a single static spiral texture.

Release
Generate several curved pressure rings at the casting origin.

The beam expands into its resolved dimensions.

The outer spiral rapidly develops along the beam.

Persistent Animation

[T10-P0539]
While firing:

- Internal energy travels toward the beam's endpoint.
- Outer spirals rotate continuously.
- The beam boundary deforms.
- Detached spiritual filaments dissipate.
- Pressure surfaces periodically travel outward.

Impact
Generate a substantial three-dimensional spiritual impact formation.

Use:

- A concentrated dark crimson core.
- Expanding curved energy surfaces.
- Rotating spiritual fragments.
- Directional pressure formations.
- Localized spatial distortion where supported.

Preserve existing damage, destruction and protection rules.

True Vasto Lorde receives the largest and most visually intense Gran Rey Cero manifestation.

18. Caja Negación
Acquisition
Require:

- Hierro M4.
- Gran Rey Cero learned.

Craft using:

- Adjuchas Fang.
- Espada Crest.
- Darkness Gem.

Normal Behavior

[T10-P0540]
Preserve existing Caja Negación mechanics.

Do not confuse Caja Negación with the removed Negación ability.

Transformed Behavior
Increase confinement duration.

Do not introduce additional permanent confinement or independent dimensions.

Transformed Visuals
Preserve the existing confinement geometry.

Increase its material complexity through:

- Dark internal spiritual regions.
- Thin crimson boundaries.
- Independently animated spatial surfaces.
- Subtle internal apparent depth.
- Curved spiritual filaments.

The confinement formation should remain visually stable for its resolved duration.

True Vasto Lorde provides a longer confinement duration than Sudo Vasto Lorde.

Ensure the confined entity is correctly released when the effect terminates.

19. Garganta Echo
Acquisition
Require Pesquisa M4.

Craft using:

- Mask Shard.
- Wind Gem.
- Ender Pearl.

[T10-P0541]
Functionality
Preserve Garganta Echo unchanged.

Preserve existing:

- Utility behavior.
- Destination handling.
- Dimension interactions.
- Energy consumption.
- Cooldown.
- Mastery.
- Rendering.
- Portal geometry.

Neither transformation introduces a new Garganta Echo variant.

Do not increase its range or alter its destination rules through transformation scaling.

20. Centralized Transformation Profiles
Use centralized configurable profiles instead of hardcoding transformation modifiers inside
individual spell handlers.

The following values are recommended initial balancing targets.

                                                      Sudo Vasto
                         Modifier                                    True Vasto Lorde
                                                        Lorde

           Bala projectile count                 3                   3

           Bala total damage relative to
                                                 1×                  1.5×
           normal

           Pesquisa detection radius             1.5×                2×

           Sonído movement speed                 1.25×               1.5×

[T10-P0542]
           Sonído travel distance              1.5×               2×

           Sonído additional charges           +1                 +1

           Cero beam radius                    1.5×               2×

           Cero charge time                    -25%               -50%

           Hierro defensive effectiveness      1.25×              1.5×

           Cero Doble total damage             1×                 1.5×

           Gran Rey Cero beam radius           1.75×              2.5×

           Caja Negación duration              1.25×              1.5×

           Garganta Echo                       Unchanged          Unchanged

These modifiers describe ability-specific enhancements.

Preserve existing global true Vasto Lorde modifiers.

Audit existing transformation scaling to prevent unintentionally applying the same enhancement
twice.

For multi-projectile and multi-beam variants, distinguish total cast damage from damage per
projectile or beam.

Apply appropriate defensive effectiveness caps.

Do not permit Hierro scaling to produce unintended permanent damage immunity.

21. Shared Hollow Rendering Architecture

[T10-P0543]
Inspect the existing Hollow and Vasto Lorde rendering systems before implementation.

Potential relevant systems include:

- Existing Vasto Lorde rendering layers.
- Existing Hollow player models.
- Existing Cero beam renderer.
- Existing transformation animation controller.
- DivergentFistLayer.
- PortalMaterials.
- SpellMaterials.
- SpellSurfaces.
- SpellVisuals.

Verify actual source names.

21.1 Hollow Material Identity
Hollow energy should appear dense, aggressive and spiritually unstable.

Use:

- Near-black internal regions.
- Deep crimson intermediate layers.
- Saturated red energy.
- Concentrated pale red highlights.
- Irregular emissive boundaries.
- Independently animated material currents.

Do not merely recolor existing Fire or Lightning materials.

21.2 Internal Material Depth
Use the technical principles demonstrated by Divergent Fist.

Support:

- Multiple independently animated texture layers.
- View-dependent apparent depth.
- Procedural surface deformation.
- Dark internal material regions.
- Directional energy circulation.
- Detached spiritual geometry.
- Smooth animation interpolation.

[T10-P0544]
Preserve dark regions through appropriate material composition.

Avoid relying exclusively on additive blending.

21.3 Reusable Geometry
Develop or reuse procedural components for:

- Spiritual projectiles.
- Continuous beams.
- Concentrated energy spheres.
- Helical beam ribbons.
- Curved pressure surfaces.
- Spiritual afterimages.
- Model-attached energy formations.
- Temporary Hollow plating.
- Spatial confinement surfaces.

Reuse the existing beam architecture for Cero, Cero Doble and Gran Rey Cero.

Do not implement three incompatible beam renderers.

21.4 Rendering Priorities
Prioritize:

    1. Recognizable three-dimensional geometry.
    2. Layered internal material depth.
    3. Correct player model attachment.
    4. Dedicated formation animations.
    5. Smooth procedural deformation.
    6. Dedicated impact geometry.
    7. Supplementary particles.
    8. Optional actual scene distortion.

Distinguish internal material parallax from actual scene refraction.

Do not claim actual environmental distortion unless supported by the rendering implementation.

22. Casting Pipeline

[T10-P0545]
Integrate transformed variants into the existing Hollow casting pipeline.

Recommended sequence:

   1. Validate ability acquisition.
   2. Validate cooldown.
   3. Validate magical energy.
   4. Validate activation conditions.
   5. Resolve mastery modifiers.
   6. Determine the active transformation profile.
   7. Resolve ability-specific enhancements.
   8. Validate resolved targets and geometry.
   9. Commit successful activation.
   10.Consume energy once.
   11.Apply cooldown once.
   12.Execute the resolved ability.
   13.Synchronize gameplay and visual parameters.
   14.Award qualifying mastery.

Store a cast snapshot containing:

- Ability ID.
- Unique cast ID.
- Owner.
- Mastery.
- Transformation profile.
- Resolved damage.
- Resolved radius.
- Resolved duration.
- Resolved charge time.
- Projectile count.
- Beam count.
- Movement modifiers.
- Animation timing.
- Visual seed.

Persistent projectiles and beams inherit their originating cast profile.

Do not repeatedly recalculate transformation multipliers during secondary effect execution.

23. Mastery Preservation

[T10-P0546]
Preserve existing ordinary Hollow mastery objectives.

Normal, Sudo Vasto Lorde and true Vasto Lorde variants contribute to the same underlying
ability mastery.

Prevent duplicate mastery from:

- Individual cosmetic fragments.
- Secondary spiritual currents.
- Repeated beam rendering.
- Overlapping beam collision events.
- Spiritual afterimages.
- Transformation activation alone.
- Duplicate projectile events.

Preserve existing legitimate mastery through migration.

24. Multiplayer Synchronization
Keep the following server-authoritative:

- Ability acquisition.
- Trial eligibility.
- Void-event eligibility.
- Sudo Vasto Lorde acquisition.
- Transformation activation.
- Transformation profile selection.
- Damage.
- Defensive modifiers.
- Projectile movement.
- Beam collision.
- Cero Doble rotation.
- Sonído charges.
- Mastery progression.

Synchronize sufficient information for clients to reconstruct visual effects.

Include:

- Transformation identifier.
- Mask variant.
- Animation phase.

[T10-P0547]
- Animation start tick.
- Cast identifier.
- Beam dimensions.
- Beam directions.
- Resolved rotation.
- Projectile positions and velocities.
- Visual seeds.

Do not transmit every mesh vertex or individual cosmetic particle.

25. Cleanup and Transformation
Transitions
Prevent Sudo Vasto Lorde and true Vasto Lorde from being active simultaneously.

Transformation activation and expiration must not reset ordinary ability cooldowns.

Remove temporary effects when:

- Their duration expires.
- Their owner dies.
- Their owner disconnects.
- Their owner changes dimensions.
- Their associated cast is interrupted.
- Their transformation becomes invalid.

Cleanup must restore:

- Ordinary movement.
- Ordinary rotation controls.
- Appropriate player rendering.
- Normal Sonído charge limits.
- Temporary defensive modifiers.
- Casting animation state.

Remove persistent beams, plating and transformation-specific visual states.

Do not remove unrelated active abilities or effects.

[T10-P0548]
26. Player Data Migration
Preserve:

- Existing Hollow ability unlocks.
- Existing Hollow mastery.
- Existing trial completion.
- Existing Hollowfication.
- Existing Hollow Rebirth.
- Existing true Vasto Lorde acquisition.
- Existing legitimate progression.

Safely remove obsolete references to:

- Resurrección.
- Negación.
- Hollow Pressure.

Remove invalid equipped spell selections.

Reject obsolete ability identifiers without crashing.

Do not automatically transfer Resurrección mastery to Sudo Vasto Lorde.

Do not automatically grant Sudo Vasto Lorde merely because a player previously learned
Resurrección.

The new transformation requires its specified discovery event unless an administrative testing
command grants it.

Migration must be idempotent and preserve unrelated disciplines.

27. Veil Codex
Rebuild the Hollow Technique Path around the revised acquisition table.

Display:

- All retained Hollow abilities.

[T10-P0549]
- Updated crafting recipes.
- Menos Forest Trial.
- Adjuchas Hunting Grounds Trial.
- Las Noches Espada Trial.
- Revised mastery requirements.
- Hollowfication.
- Hollow Rebirth.
- Sudo Vasto Lorde acquisition.
- True Vasto Lorde's existing acquisition.
- Transformation-specific enhancements.

Remove:

- Resurrección.
- Negación.
- Hollow Pressure descriptions.
- Pressure-related progression nodes.
- Obsolete pressure-dependent ability bonuses.

Sudo Vasto Lorde Entry
Explain:

- Required mastery ranks.
- Active Hollowfication requirement.
- End void discovery requirement.
- Manual activation.
- Incomplete mask.
- Weaker enhancements relative to true Vasto Lorde.

Transformed Ability Descriptions
Display normal behavior and transformation enhancements within each ability's existing entry.

Do not create duplicate spellbook entries.

Clearly distinguish Sudo Vasto Lorde and true Vasto Lorde numerical profiles.

28. World Preservation

[T10-P0550]
Preserve existing:

- Hueco Mundo generation.
- Hollow enemy spawning.
- Menos enemies.
- Adjuchas enemies.
- Espada enemies.
- Existing structures.
- Existing loot tables unrelated to removed abilities.
- Existing trial encounters.
- Existing Hollow progression items.
- Dimension travel.
- Hollow Rebirth.
- Hollowfication.

Do not redesign Hueco Mundo as part of this task.

Do not introduce additional structures, enemies or resources unless necessary to implement an
explicitly requested feature.

29. Performance Requirements
Use:

- Distance-based mesh resolution.
- Frustum culling.
- Reusable mesh buffers.
- Material batching.
- Partial-tick interpolation.
- Deterministic visual seeds.
- Configurable beam subdivisions.
- Configurable spiral resolution.
- Bounded cosmetic particle counts.

For Cero Doble, maintain two continuous beam instances rather than spawning new beams
every tick.

For Gran Rey Cero, generate procedural spiral geometry client-side.

Avoid uncontrolled entity creation.

Preserve first-person and third-person rendering compatibility.

[T10-P0551]
Test simultaneous transformed players and overlapping beam effects.

> Manual acceptance/report section relocated to `manual/10-hollow.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

31. Implementation Order
    1. Audit existing Hollow abilities and progression.
    2. Audit Vasto Lorde, Hollowfication and Hollow Rebirth.
    3. Remove Hollow Pressure.
    4. Remove Negación.
    5. Remove Resurrección.
    6. Update crafting recipes.
    7. Update trial prerequisites.
    8. Implement shared void-event integration.
    9. Implement Sudo Vasto Lorde acquisition.
    10.Implement manual transformation activation.
    11.Implement the standing transformation animation.
    12.Implement the incomplete mask model.
    13.Implement centralized transformation profiles.
    14.Implement transformed Bala.
    15.Implement transformed Pesquisa.
    16.Implement transformed Sonído.
    17.Implement transformed Cero.
    18.Implement transformed Hierro.
    19.Implement rotating dual-beam Cero Doble.
    20.Implement transformed Gran Rey Cero.
    21.Implement transformed Caja Negación.
    22.Verify unchanged Garganta Echo.
    23.Complete procedural rendering improvements.
    24.Complete multiplayer synchronization.
    25.Complete transformation and cast cleanup.
    26.Implement player-data migration.
    27.Update the Veil Codex.
    28.Compile and perform regression testing.

[T10-P0554]
32. Final Implementation Directive
Implement Hollow as a spiritual evolution discipline with two distinct Vasto Lorde manifestations.

Sudo Vasto Lorde provides controlled access to incomplete Vasto Lorde power through manual
activation.

True Vasto Lorde remains the stronger existing defeat-triggered transformation.

Both transformations enhance existing Hollow abilities through centralized casting profiles.

Their defining visual characteristics should include:

- Dense red-and-black spiritual materials.
- Procedural three-dimensional energy geometry.
- Animated internal material depth.
- Concentrated Cero formations.
- Spiritual afterimages.
- Model-attached energy effects.
- Rotating dual Cero beams.
- Large spiraling Gran Rey Cero manifestations.

Preserve existing ordinary Hollow mechanics.

Do not introduce another resource meter.

Do not introduce additional transformations.

Do not redesign unrelated disciplines.

After implementation, compile the project and report:

- Modified source files.
- Removed systems.
- Updated recipes.
- Updated prerequisites.
- Sudo Vasto Lorde acquisition.
- Shared void-event behavior.
- Transformation architecture.
- Broken mask implementation.
- Standing activation animation.
- True Vasto Lorde preservation.
- Transformed ability variants.

[T10-P0555]
- Cero Doble rotation and collision architecture.
- Rendering changes.
- Configurable balancing values.
- Multiplayer synchronization.
- Player-data migration.
- Veil Codex changes.
- Compilation results.
- Testing results.
- Remaining limitations.
- Deviations from this specification.

Do not claim implementation or testing success without performing the corresponding work.
