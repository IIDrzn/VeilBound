# Tab 04 — Wind — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/04-wind.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/04-wind.md` to locate feature sections without rereading completed work.

**Applicable production profiles:** `blueprints/04-wind.md` (targeted original entity/form/VFX excerpts; read the relevant feature only). Shared renderer/AI details are indexed in `REFERENCE_MAP.md`.

**Manual testing:** `manual/04-wind.md` (source acceptance conditions remain binding; user performs in-game checks).

Use Technique Fragment and Veil Matrix terminology without changing stable IDs. Preserve only actual existing internal energy mechanics; do not introduce a universal energy system or HUD.

---

[T04-P0174]
   Veilbound — Wind Discipline Overhaul

   1. Objective
Overhaul the Wind discipline into a complete progression system centered around movement,
aerial mobility, Momentum, individual ability mastery, passive abilities, Jet Stream and Tempest
Sovereign.

Wind should reward players who remain mobile, maintain aerial control and continuously
reposition during combat.

Unlike Fire, Wind should not primarily reward stationary environmental resource generation.

The discipline's core design principles are:

- Movement-based resource generation.
- High mobility.
- Aerial combat.
- Directional control.
- Large-scale atmospheric manipulation.
- Progressive mastery of Wind abilities.
- Visually impressive procedural effects.

Use Veilbound's existing Divergent Fist implementation as the minimum visual quality standard.

Inspect existing Wind ability implementations before making changes. Reuse existing ability
handlers, rendering systems, movement controllers, animations and networking wherever
possible.

   2. Ability Acquisition
Update Wind ability acquisition according to the following table.

          Ability              Acquisition                          Prerequisites

[T04-P0175]
Air Gust       2 Wind Gems + Arrow          None

Updraft        2 Wind Gems                  None

Air Fist       2 Wind Gems + Leather        Air Gust M2

               Echo Shard + Air Gust
Air Vortex                                  Air Gust M3 + Air Fist M2
                  Scroll + Wind Gem

               Phantom Membrane + Air
Air Barrier       Fist Scroll + Echo        I Feel the Wind advancement
                  Shard

Air Walk       Automatic unlock             Air Barrier M2

               Storm Shard + 2 Wind         Air Gust M4 + Air Vortex M2 + Active
Tornado
                  Gems                          storm

Tri-Tornado    Automatic unlock             Tornado M2

Mega           Storm Shard + Tornado
                                            Tornado M3 + Tri-Tornado M3
  Tornado         Scroll + Nether Star

Soundwave      Air Gust Scroll + Air Fist
                                            Air Fist M2 + Air Gust M2 + Air Barrier
   Disruptio       Scroll + Amethyst
                                                M2
   n               Shard + Wool

                                            Any five Wind abilities M3 + Momentum
Jet Stream     Automatic unlock                unlocked + Aerodynamic M2 +
                                               Feather Body M2

Atmospheric                                 Tempest Sovereign + Any five Wind
               Automatic unlock
   Collapse                                    abilities M5

[T04-P0176]
Preserve existing ability tiers unless explicitly changed.

Atmospheric Collapse is an SS-tier ultimate.

   2.1 Acquisition Rules
- Validate all acquisition requirements server-side.
- Automatically evaluate mastery-based unlocks when relevant mastery changes.
- Do not require crafting for automatic unlocks.
- Preserve existing learned abilities and mastery during migration.
- Preserve existing ability registry IDs wherever possible.
- Exclude passive abilities and transformations from active Wind ability mastery
      requirements.
- Update all relevant recipes, tooltips, localization and Veil Codex entries.

For storm-dependent acquisition, validate an active thunderstorm in the player's current
dimension when the player learns Tornado.

   3. Momentum Resource System
Momentum is a hidden supplementary resource that enhances Wind abilities based on the
player's movement.

Momentum exists alongside the existing magical energy system.

It does not replace ordinary energy costs.

   3.1 Acquisition
Automatically unlock the Momentum passive when all of the following requirements are
satisfied:

- Air Gust M2.
- Updraft M2.
- Air Fist M2.

Players without Momentum unlocked can continue using ordinary Wind abilities.

   3.2 Momentum Properties

[T04-P0177]
                                  Property            Value

                              Maximum
                                                  100
                                capacity

                              Minimum
                                                  0
                                 capacity

                                                  Floating-
                              Storage type
                                                     point

                              Base generation     0.5 per tick

                              Base stationary
                                                  2 per tick
                                 decay

                                                  10 per
                              Ability
                                                     activatio
                                  consumption
                                                     n

                              HUD bar             Disabled

                              Server
                                                  Yes
                                 authoritative

At 20 TPS:

- Moving generates 10 Momentum per second.
- Remaining stationary removes 40 Momentum per second.
- Reaching maximum Momentum from zero requires approximately 10 seconds of
      continuous movement.
- Losing maximum Momentum while stationary requires approximately 2.5 seconds.

Momentum should encourage continuous movement without requiring players to monitor
another HUD resource.

[T04-P0178]
   3.3 Qualifying Movement
Momentum generation occurs during:

- Running.
- Swimming.
- Falling.
- Jumping.
- Flying.
- Elytra gliding.
- Air Walk movement.
- Jet Stream movement.
- Valid Wind ability-driven movement.

Determine movement using actual server-side displacement and movement state rather than
client keyboard input.

Do not generate Momentum from:

- Standing still.
- Rotating the camera.
- Stationary casting animations.
- Teleportation displacement.
- Client-side movement spoofing.
- Passive vehicle movement.

Use a configurable minimum movement threshold to prevent minor position fluctuations from
generating Momentum.

   3.4 Momentum Scaling
Momentum increases the applicable size of Wind abilities.

Use a continuous linear scaling formula:

  None
        momentumMultiplier = 1.0 + (currentMomentum / maximumMomentum)

[T04-P0179]
                                  Momen           Ability size
                                    tum             multiplier

                                  0           1.00x

                                  25          1.25x

                                  50          1.50x

                                  75          1.75x

                                  100         2.00x

Momentum does not directly increase damage unless an individual ability explicitly defines
additional scaling.

Applicable geometry includes:

- Projectile dimensions.
- Attack radius.
- Wind wall dimensions.
- Vortex radius.
- Tornado radius and height.
- Defensive barrier dimensions.
- Pressure wave radius.

Do not increase player hitbox size, summon count, movement speed or ability duration through
the generic Momentum size multiplier.

   3.5 Momentum Consumption
Consume 10 Momentum per successful Wind ability activation.

Sample Momentum before consuming it.

For example, an ability activated at 80 Momentum receives a 1.8x size multiplier before
Momentum decreases to 70.

If the player has fewer than 10 Momentum:

[T04-P0180]
- Allow the ability to activate.
- Consume the remaining Momentum.
- Apply the size multiplier associated with the sampled Momentum.
- Do not apply an additional damage or size penalty.

At zero Momentum, abilities execute at their ordinary size.

Unlike Fire's insufficient-Heat system, low Momentum does not weaken abilities below their
normal strength.

   3.6 Consumption Rules
- Consume Momentum once per successful activation.
- Multi-projectile abilities consume Momentum only once.
- Sustained abilities consume Momentum only upon activation.
- Secondary tornadoes and pressure waves do not consume additional Momentum.
- Passive abilities do not consume Momentum.
- Jet Stream activation does not consume Momentum.
- Failed or cancelled casts do not consume Momentum.
- Preserve existing magical energy requirements.
- Tempest Sovereign permanently removes Momentum consumption.

   3.7 Momentum Visual Feedback
Do not introduce a Momentum HUD bar.

Instead, communicate Momentum through subtle environmental and character-attached effects.

                   Momen
                                                Visual feedback
                     tum

                   0–25         Minimal airflow effects

                   25–50        Thin intermittent movement trails

                   50–75        Visible wind currents around moving limbs

                                Longer airflow ribbons and occasional pressure
                   75–100
                                   rings

[T04-P0181]
Outside Jet Stream, these effects should remain subtle.

They must not resemble a full transformation.

Interpolate visual intensity smoothly between Momentum values.

Synchronize Momentum to clients for visual reconstruction without exposing it as a permanent
HUD element.

   4. Advancement — I Feel the Wind
Implement a new advancement called I Feel the Wind.

   4.1 Requirements
The player must complete a continuous vertical descent of at least 200 blocks and successfully
reach a valid landing state.

Measure vertical displacement rather than total movement distance.

Horizontal movement must not contribute toward the required 200-block descent.

   4.2 Valid Landing Methods
The advancement must support:

- Landing in water.
- Landing while affected by Slow Falling.
- Using Updraft to interrupt or soften the landing after completing the required descent.
- Other existing safe landing mechanics where appropriate.

The player must not be required to receive fall damage.

   4.3 Tracking Rules
Track the descent server-side.

Do not reset the descent merely because the player's falling speed changes.

Reset or invalidate the tracked descent when:

[T04-P0182]
- The player teleports.
- The player changes dimensions.
- The player dies.
- The player begins an unrelated ascent before completing the required descent.
- The player enters Creative or Spectator mode.

Award the advancement only after the qualifying descent and valid landing have been
completed.

Persist the advancement normally.

Air Barrier acquisition requires this advancement.

   5. Wind Passive Abilities
Implement the following permanent passive abilities:

   1. Momentum.
   2. Aerodynamic.
   3. Feather Body.
   4. Tempest Sovereign.

Aerodynamic and Feather Body have independent M1–M5 mastery progression.

Momentum and Tempest Sovereign are permanent unlocks without additional mastery ranks
unless explicitly expanded later.

Passive mastery does not count toward requirements involving mastered active Wind abilities.

   5.1 Aerodynamic
   Acquisition

Automatically unlock when any three active Wind abilities reach M3.

   Functionality

Aerodynamic improves Momentum generation and reduces stationary Momentum decay.

Each mastery rank:

- Increases base Momentum generation by 5%.

[T04-P0183]
- Reduces base Momentum decay by 5%.

Calculate both modifiers additively from their original base values.

               Mas
                 t                               Decay                      Decay/
                          Generation                          Generation/
                 e                               reductio                      tic
                             bonus                                 tick
                 r                                  n                           k
                 y

               M1       5%                  5%                0.525         1.90

               M2       10%                 10%               0.550         1.80

               M3       15%                 15%               0.575         1.70

               M4       20%                 20%               0.600         1.60

               M5       25%                 25%               0.625         1.50

Use the following calculations:

  None
- generation = baseGeneration * (1 + 0.05 * masteryRank)

      decay = baseDecay * (1 - 0.05 * masteryRank)

   Mastery Acquisition

Aerodynamic mastery is earned through:

- Successfully activating Momentum-enhanced Wind abilities.
- Traveling while maintaining at least 50 Momentum.

Use meaningful movement distance rather than time spent holding movement inputs.

Recommended cumulative mastery defaults:

[T04-P0184]
                                  Mas
                                    t
                                               Qualifying mastery
                                    e
                                                       credits
                                    r
                                    y

                                  M1       0

                                  M2       15

                                  M3       50

                                  M4       120

                                  M5       250

Award one qualifying movement credit for every 100 blocks of valid travel while maintaining at
least 50 Momentum.

Award one casting credit for a successful Wind activation that benefits from Momentum, subject
to appropriate mastery credit intervals.

Do not grant duplicate credits from individual projectiles or secondary effects.

   5.2 Feather Body
   Acquisition

Automatically unlock when any five active Wind abilities reach M2.

   Functionality

Feather Body reduces ordinary fall damage.

                                     Mas          Fall damage
                                       t             reduction
                                       e

[T04-P0185]
                                       r
                                       y

                                  M1           20%

                                  M2           40%

                                  M3           60%

                                  M4           80%

                                  M5           100%

Apply the reduction to ordinary fall damage without modifying unrelated damage types.

   Mastery Acquisition

Earn Feather Body mastery through:

- Sustained airborne movement.
- Jumping and falling.
- Gliding.
- Air Walk.
- Updraft-assisted movement.
- Qualifying fall events.

Receiving fall damage must not be necessary for mastery progression.

Recommended cumulative airborne exposure defaults:

                                 Mas
                                   t
                                           Qualifying airborne
                                   e
                                                    time
                                   r
                                   y

                                 M1        0

[T04-P0186]
                                    M2          2 minutes

                                    M3          5 minutes

                                    M4          15 minutes

                                    M5          30 minutes

Track qualifying airborne exposure server-side.

Exclude Creative and Spectator movement.

Preserve existing fall protection effects and avoid applying damage reduction more than once.

   6. Jet Stream
Jet Stream is the primary Wind awakening.

It represents mastery over personal airflow and atmospheric movement.

Unlike Infernal Manifestation, Jet Stream preserves the player's original appearance.

   6.1 Acquisition
Recommended acquisition requirements:

- Any five active Wind abilities at M3.
- Momentum unlocked.
- Aerodynamic M2.
- Feather Body M2.

Automatically unlock when all requirements are satisfied.

   6.2 Global Transformation Modifiers
Use the following configurable initial defaults.

[T04-P0187]
                                   Modifier                Jet Stream

                            Movement speed
                                                       +50%
                              bonus

                            Jump strength              +100%

                            Wind damage                +25%

                            Wind cooldown
                                                       15%
                               reduction

                            Slow Falling               Enabled

                            Base duration              45 seconds

                            Awakening cooldown         180 seconds

                            Momentum                   Existing calculated
                              generation                  rate

                            Momentum                   Existing calculated
                              consumption                 cost

Apply transformation modifiers through centralized ability profiles.

Do not modify unrelated disciplines.

Jet Stream must not directly maximize Momentum or prevent stationary decay.

   6.3 Transformation Mastery
Earn Jet Stream mastery by successfully using Wind abilities while transformed.

Activating Jet Stream alone does not grant mastery.

[T04-P0188]
Recommended transformation progression:

                              Mas
                                t
                                       Durati     Relative energy
                                e
                                          on             cost
                                r
                                y

                                       45
                                            sec
                              M1                  100%
                                            on
                                            ds

                                       50
                                            sec
                              M2                  95%
                                            on
                                            ds

                                       55
                                            sec
                              M3                  90%
                                            on
                                            ds

                                       60
                                            sec
                              M4                  85%
                                            on
                                            ds

                                       75
                                            sec
                              M5                  80%
                                            on
                                            ds

Use existing transformation mastery thresholds where appropriate.

   6.4 Overall Visual Identity
Jet Stream must appear aerodynamic, lightweight and fast.

[T04-P0189]
Do not surround the player with a generic spherical aura.

The transformation should appear as though atmospheric currents are being precisely
controlled around individual body parts.

Preserve:

- Player skin.
- Player proportions.
- Armor.
- Held items.
- Existing player animations.

Add:

- Independently rotating wind currents around each limb.
- A larger torso airflow current.
- Thin translucent white airflow ribbons.
- Pale blue internal energy highlights.
- Subtle white emissive eyes.
- Movement-responsive trails.
- Localized atmospheric distortion.
- Small expanding pressure rings.
- Supplemental dust and leaf effects.

   6.5 Limb Geometry
Attach independently animated procedural wind ribbons to:

- Left upper arm and forearm.
- Right upper arm and forearm.
- Left thigh and lower leg.
- Right thigh and lower leg.
- Torso.

Each limb current should consist of several curved ribbon surfaces rotating around the limb's
longitudinal axis.

The ribbons should:

- Follow the actual animated limb transformations.
- Maintain a small distance from the player's body.
- Continuously deform.
- Vary in width along their length.
- Taper smoothly toward their endpoints.

[T04-P0190]
- Stretch backward during rapid movement.
- React to casting animations.

Use Divergent Fist's model attachment architecture as the technical reference.

Do not position all limb effects using only the player's world position.

    6.6 Torso Current
Create a larger helical airflow ribbon surrounding the torso.

The current should rotate independently of the limb effects.

Use multiple overlapping translucent surfaces with animated internal airflow.

During ability casting, the torso current should accelerate and visually transfer airflow toward the
relevant casting limb.

The current must remain thin enough that the player's original appearance remains clearly
visible.

    6.7 Movement-Responsive Effects
While stationary:

- Limb currents rotate slowly.
- Trails remain short.
- The torso current remains compact.

While running:

- Ribbons stretch backward.
- Airflow rotation accelerates.
- Thin pressure rings appear near the feet.
- Detached wind wisps dissipate behind the player.

While flying or gliding:

- Trails extend along the movement direction.
- The torso current becomes elongated.
- Limb ribbons align more closely with the direction of travel.

During sudden acceleration:

- Generate a brief expanding pressure ring.

[T04-P0191]
- Temporarily increase ribbon brightness.
- Produce a short-lived compressed airflow trail.

Visual intensity should respond to both actual movement speed and current Momentum.

   6.8 Activation Animation
Recommended animation length: approximately 50 ticks, synchronized with the existing
transformation startup.

   Phase I — Atmospheric Convergence

Small curved wind ribbons appear around the player.

Dust and decorative leaf particles move inward.

Airflow begins rotating around the player's feet.

   Phase II — Vortex Formation

The airflow expands into a rotating vertical vortex.

Multiple helical ribbons surround the player.

The vortex accelerates while its radius gradually decreases.

   Phase III — Compression

The large vortex separates into individual streams.

These streams converge toward the arms, legs and torso.

A thin spherical pressure wave expands outward.

   Phase IV — Stabilization

The streams settle into their independent limb currents.

The player's eyes acquire a subtle white glow.

The torso current stabilizes.

The transformation transitions into its continuous movement-responsive animation.

   6.9 Deactivation Animation

[T04-P0192]
The limb currents loosen and separate from the player's body.

The torso current expands briefly before dissolving.

Remaining airflow ribbons stretch outward and fade.

Restore ordinary player visual states immediately after the effect expires.

   7. Wind Ability Visual Language
All Wind abilities must use a consistent atmospheric visual language while maintaining unique
silhouettes.

Wind should not resemble white Fire, opaque magical energy or generic particle clouds.

   7.1 Color Palette
Use:

- Translucent white primary airflow surfaces.
- Pale blue internal currents.
- Silver-white compressed edges.
- Subtle gray-blue low-density regions.
- Nearly transparent outer airflow layers.
- Environmental dust and debris where appropriate.

   7.2 Procedural Geometry
Use actual animated three-dimensional geometry for major Wind effects.

Relevant shapes include:

- Curved airflow ribbons.
- Expanding pressure rings.
- Helical vortex meshes.
- Spherical pressure shells.
- Tapered airflow cones.
- Curved wind walls.
- Rotating funnel surfaces.
- Compressed atmospheric spheres.

[T04-P0193]
Geometry must continuously deform to represent moving air.

Avoid static transparent cylinders, flat white circles and particle-only tornadoes.

   7.3 Materials
Wind materials should support:

- Animated directional texture flow.
- Layered transparency.
- Edge illumination.
- Internal airflow filaments.
- View-dependent apparent depth.
- Soft boundary dissipation.
- Localized atmospheric distortion where supported.

Use layered parallax selectively to create the appearance of internal airflow.

Unlike Black Flame, Wind should not contain a dominant opaque dark core.

Use subtle density variation and overlapping surfaces to communicate atmospheric volume.

   7.4 Distortion
Actual background refraction and shader-based internal parallax are separate rendering
techniques.

Inspect the existing rendering architecture before implementing background distortion.

If actual scene refraction is unavailable, use animated transparent surfaces, internal material
depth and pressure geometry to preserve the intended visual identity.

Do not describe ordinary UV animation as actual environmental refraction.

   8. Air Gust
   8.1 Normal Air Gust
   Anticipation

[T04-P0194]
Small airflow ribbons converge around the casting hand.

The ribbons compress into a narrow directional current.

The player's casting animation should visually communicate the release of concentrated air.

   Release

Generate a forward-moving curved pressure front.

The attack should resemble a compressed wave of air rather than a solid white projectile.

Construct the effect using:

- A curved translucent leading surface.
- Thin luminous pressure edges.
- Several overlapping airflow ribbons.
- Animated directional internal currents.
- A tapered rear airflow trail.

The leading surface should expand slightly as it travels.

   Impact

On impact, the pressure front bends around the collision point.

A small expanding pressure ring forms.

The remaining airflow separates into curved wisps and dissipates.

Momentum increases the width and height of the pressure front.

   8.2 Jet Stream Air Gust — Wind Wall
Replace the ordinary gust with a massive forward-moving wall of compressed air.

Recommended base awakened dimensions: three times the ordinary Air Gust dimensions
before Momentum scaling.

The wall should:

- Extend horizontally and vertically.
- Push qualifying entities.
- Contain multiple independently animated pressure layers.
- Have curved outer edges.
- Display strong directional airflow.

[T04-P0195]
- Remain sufficiently transparent for gameplay readability.

The leading surface should appear compressed while trailing airflow ribbons stretch backward.

Generate pressure rings at significant impacts.

Do not render the attack as a flat rectangular white plane.

   8.3 Tempest Sovereign Enhancement
Generate a secondary pressure wave behind the primary Air Gust.

The secondary wave should appear thinner and less dense than the main wall.

It must not recursively generate additional pressure waves.

   9. Updraft
   9.1 Normal Updraft
   Formation

A thin circular airflow ring forms beneath the target location.

Wind ribbons rotate around the center.

The ring contracts briefly before releasing upward airflow.

   Vertical Current

Generate a narrow rising atmospheric column.

Construct it using:

- Multiple upward-moving helical ribbons.
- A translucent tapered outer surface.
- Rotating internal airflow.
- Thin vertical pressure filaments.
- Supplemental upward-moving dust.

The effect should visually communicate vertical lift.

[T04-P0196]
Avoid an opaque cylindrical beam.

    Dissipation

The airflow expands and separates near the top of the column before fading.

    9.2 Jet Stream Updraft
Convert Updraft into an area-of-effect lifting ability.

Recommended awakened radius: twice the ordinary radius before Momentum scaling.

Generate several interconnected upward wind currents inside a larger circular airflow field.

The affected area should be clearly visible through a rotating ground-level pressure ring.

The interior should contain independently animated vertical ribbons rather than one oversized
cylinder.

Preserve existing targeting and movement rules.

    9.3 Tempest Sovereign Enhancement
Generate an expanding ground-level pressure ring when Updraft activates.

The ring should visually separate from the vertical lifting current.

    10. Air Fist
    10.1 Normal Air Fist
Air Fist should be one of the closest visual comparisons to Divergent Fist.

    Fist Geometry

Construct a compact rotating airflow shell around the player's casting fist and forearm.

Use:

- Curved circumferential ribbon geometry.

[T04-P0197]
- Independently animated airflow layers.
- Thin compressed white pressure edges.
- Translucent internal surfaces.
- Detached procedural wind wisps.
- Directional airflow following the arm.

The effect should attach directly to the animated arm model.

Unlike Divergent Fist's turbulent supernatural flame appearance, Air Fist should resemble
compressed air rotating rapidly around the fist.

   Punch Release

During the punch animation:

- The airflow contracts toward the fist.
- Internal rotation accelerates.
- A narrow directional pressure burst releases.
- The remaining airflow stretches along the punch direction.

   Impact

Generate a localized spherical pressure burst.

Include:

- A bright compressed impact center.
- Expanding concentric pressure rings.
- Several curved outward airflow strands.
- Short-lived atmospheric distortion.

   10.2 Jet Stream Air Fist
Double the existing knockback strength.

Increase the density and apparent compression of the fist's airflow.

The limb current should accelerate and converge toward the fist immediately before impact.

Generate a substantially larger impact pressure sphere and longer outward airflow strands.

Preserve existing attack timing and melee integration.

Momentum increases the applicable impact geometry.

[T04-P0198]
   10.3 Tempest Sovereign Enhancement
Generate a secondary spherical pressure wave at the impact location.

The secondary wave must not trigger Air Fist again or generate additional mastery credits.

   11. Air Vortex
   11.1 Normal Air Vortex
   Formation

Wind currents converge toward the target location.

Several curved ribbons begin rotating around a shared central axis.

   Vortex Geometry

Construct a three-dimensional rotating atmospheric vortex using:

- Multiple helical ribbon layers.
- A translucent funnel-shaped outer surface.
- Animated inward-moving airflow.
- Curved internal pressure filaments.
- A clearly defined central axis.

The vortex should appear to pull surrounding air toward its center.

Use independent rotation speeds for the inner and outer layers.

The vortex must remain readable from multiple camera angles.

   Dissipation

The rotating airflow slows and expands outward.

The remaining ribbons separate into curved wisps.

   11.2 Jet Stream Air Vortex

[T04-P0199]
Expand Air Vortex into a larger area-of-effect atmospheric field.

Recommended awakened radius: twice the ordinary radius before Momentum scaling.

Create a broad rotating vortex with multiple internal airflow streams.

Preserve the existing vortex functionality while allowing it to affect qualifying entities throughout
the enlarged area.

The outer boundary should be visible through rotating curved pressure surfaces.

   11.3 Tempest Sovereign Enhancement
Release a secondary outward pressure pulse when the vortex expires.

The pulse should contrast visually with the vortex's inward rotation.

   12. Air Barrier
   12.1 Normal Air Barrier
   Formation

Airflow converges in front of the player.

Several curved wind ribbons assemble into a coherent defensive surface.

   Barrier Geometry

Create a curved translucent pressure barrier.

The barrier should contain:

- A thin atmospheric surface.
- A brighter compressed perimeter.
- Internal airflow moving across the surface.
- Several curved pressure filaments.
- Subtle view-dependent material depth.

The barrier should resemble air being held under continuous pressure.

[T04-P0200]
Do not render it as a flat white rectangle.

   Interception

When intercepting an attack:

- Generate a localized compression effect.
- Deform the surface around the impact point.
- Release circular ripples across the barrier.
- Emit several detached airflow wisps.
- Return the barrier to its stable shape.

   12.2 Jet Stream Air Barrier — Atmospheric Shell
Replace the directional barrier with a spherical defensive airflow shell surrounding the player.

Use the existing Water Prison geometry as a reference for spherical construction, but create a
dedicated Wind material.

The shell must not resemble recolored water.

Construct it using:

- Multiple rotating translucent spherical surfaces.
- Curved airflow ribbons following the sphere.
- Thin white pressure boundaries.
- Internal atmospheric currents.
- Localized impact ripples.

Provide defensive coverage from all directions.

The shell must remain transparent enough to preserve visibility of the player and surroundings.

Momentum increases the shell's radius.

Do not alter the player's actual hitbox.

   12.3 Tempest Sovereign Enhancement
Successful interceptions generate a short outward pressure pulse.

Use appropriate hit intervals and prevent recursive retaliation.

[T04-P0201]
   13. Air Walk
   13.1 Normal Air Walk
Preserve the existing Air Walk movement functionality.

Improve its visual representation by generating temporary compressed airflow platforms
beneath the player's feet.

Each platform should consist of:

- A small translucent pressure disc.
- Rotating curved airflow ribbons.
- A thin expanding outer ring.
- A brief downward airflow trail.

Platforms should dissipate almost immediately after the player moves away.

These platforms are cosmetic and must not create permanent blocks or independent physical
entities.

   13.2 Jet Stream Air Walk — Sky Runner
While Jet Stream is active, Air Walk allows unrestricted directional aerial movement.

Support:

- Forward movement.
- Backward movement.
- Strafing.
- Upward movement.
- Downward movement.

Use existing movement controllers where possible.

Recommended controls:

- Existing directional movement keys for horizontal movement.
- Jump for ascending.
- Sneak for descending.

Preserve collision detection.

Do not allow movement through solid blocks.

[T04-P0202]
   Visual Appearance

Generate compressed wind platforms beneath each foot during movement.

The platforms should form in response to the player's actual movement and animation state.

Long curved airflow trails extend behind the legs during rapid movement.

The torso current aligns with the direction of travel.

Generate small pressure rings during acceleration and direction changes.

Momentum continues generating while the player is moving through Air Walk.

   13.3 Tempest Sovereign Enhancement
Increase aerial acceleration and directional responsiveness.

Recommended initial aerial control bonus: 25%.

Generate cosmetic pressure rings during aerial footsteps and significant direction changes.

Do not generate continuous damaging pressure waves from every movement tick.

   14. Tornado
   14.1 Normal Tornado
Tornado must be represented by substantial animated procedural geometry.

Do not construct the primary tornado silhouette using only cloud particles.

   Formation

Wind ribbons converge toward the target location.

A rotating ground-level pressure ring appears.

The lower portion of the funnel begins forming before extending upward.

   Funnel Geometry

[T04-P0203]
Construct the tornado using multiple independently animated funnel surfaces.

Include:

- A narrow lower funnel.
- A widening upper funnel.
- Several rotating helical airflow layers.
- Animated internal atmospheric currents.
- Thin luminous pressure filaments.
- Irregular vertex deformation.
- Supplemental dust and cosmetic debris.

The funnel should bend slightly and continuously deform rather than remain a rigid geometric
cone.

Inner layers should rotate at different speeds from outer layers.

The upper portion should disperse into broader atmospheric ribbons.

   Ground Interaction

Generate a rotating airflow ring beneath the tornado.

Decorative dust and small cosmetic debris should follow the lower circulation.

Do not remove terrain unless permitted by existing gameplay mechanics and destruction rules.

   Dissipation

The upper funnel gradually separates into curved airflow ribbons.

The lower funnel contracts and fades.

Momentum increases funnel dimensions and corresponding gameplay geometry.

   14.2 Jet Stream Tornado
Increase Tornado to a size approaching ordinary Mega Tornado.

Determine the awakened dimensions from the existing Mega Tornado baseline rather than
inventing unrelated dimensions.

Recommended target: approximately 80% of ordinary Mega Tornado's unmodified dimensions
before Momentum scaling.

Add:

[T04-P0204]
- Additional independently rotating funnel layers.
- More pronounced atmospheric turbulence.
- Larger ground pressure rings.
- Longer curved airflow strands.
- Stronger internal airflow movement.

   14.3 Tempest Sovereign Enhancement
Generate periodic outward pressure rings around the tornado's lower region.

Use a configurable interval and shared per-target hit tracking.

Pressure rings must not recursively generate additional tornadoes or pressure waves.

   15. Tri-Tornado
   15.1 Normal Tri-Tornado
Preserve the existing three-tornado attack pattern.

Each tornado should use the improved procedural Tornado geometry.

Give each funnel independent:

- Animation timing.
- Rotation phase.
- Surface deformation.
- Internal airflow movement.

Avoid three visually identical synchronized effects.

   15.2 Jet Stream Tri-Tornado — Radial Tempest
Replace the ordinary directional formation with an area-of-effect radial release.

Generate tornadoes traveling outward in multiple directions around the player.

Recommended initial configuration:

- Six tornadoes.

[T04-P0205]
- Even angular distribution around the player.
- Independent movement paths.
- Shared originating cast ID.

During activation, a large rotating airflow ring forms around the player.

Individual tornadoes emerge from the ring and move outward.

Momentum increases the dimensions of each tornado.

Do not consume Momentum or magical energy separately for each tornado.

Prevent overlapping tornadoes from unintentionally multiplying damage every tick.

   15.3 Tempest Sovereign Enhancement
Each tornado generates secondary pressure rings using the originating cast's resolved
properties.

Use shared hit tracking and effect limits to prevent excessive damage or entity accumulation.

   16. Mega Tornado
   16.1 Normal Mega Tornado
Mega Tornado should appear substantially more complex than ordinary Tornado.

Do not simply scale up the same mesh without adding visual complexity.

   Formation

Several large atmospheric currents converge toward the target location.

A broad rotating pressure field forms near the ground.

The central funnel rises as surrounding airflow spirals inward.

   Geometry

Construct a large multi-layered atmospheric funnel containing:

[T04-P0206]
- A dense central vortex.
- Multiple independently rotating outer funnels.
- Large helical airflow ribbons.
- Irregular turbulent surface deformation.
- Vertical atmospheric filaments.
- Rotating ground-level pressure rings.
- Broader upper atmospheric circulation.
- Cosmetic environmental debris.

The outer funnel should visibly interact with the inner airflow.

The upper portion should resemble a large rotating atmospheric formation rather than terminate
abruptly.

   16.2 Jet Stream Mega Tornado — Disaster Tornado
Transform Mega Tornado into Disaster Tornado.

Disaster Tornado has base linear dimensions ten times those of ordinary Tornado before
Momentum scaling.

This is a replacement awakened size profile, not an additional ten-times multiplier applied to
Mega Tornado.

   Visual Appearance

Disaster Tornado should resemble a large-scale atmospheric disaster within Minecraft's visual
environment.

Include:

- An enormous central funnel.
- Multiple independently rotating outer circulation layers.
- Large atmospheric ribbons extending from the upper funnel.
- A broad rotating ground pressure field.
- Smaller secondary airflow vortices within the main visual structure.
- Dense internal atmospheric movement.
- Large expanding pressure boundaries.
- Cosmetic debris circulating near the lower funnel.

The tornado must maintain a coherent silhouette at long viewing distances.

Use distance-based geometry resolution.

Do not create thousands of physical entities or particles to represent its size.

[T04-P0207]
   Gameplay Geometry

Apply Momentum scaling after resolving the Disaster Tornado dimensions.

At maximum Momentum, its nominal linear dimensions may reach twenty times ordinary
Tornado.

Implement configurable performance limits for:

- Maximum entity search radius.
- Maximum affected entities.
- Geometry resolution.
- Cosmetic debris count.
- Secondary pressure wave frequency.
- Active effect lifetime.

Any gameplay size limits must be reflected accurately in the rendered effect.

Do not silently render a much larger damaging region than the server actually processes.

   16.3 Tempest Sovereign Enhancement
Generate large periodic pressure waves from the lower atmospheric circulation.

The waves should remain visually distinguishable from the main tornado.

Prevent recursive effects and excessive overlapping damage.

   17. Soundwave Disruption
   17.1 Normal Soundwave Disruption
   Formation

Airflow compresses near the casting location.

Several thin pressure rings form in rapid succession.

   Release

Generate a directional atmospheric pulse.

[T04-P0208]
Construct the effect using:

- Multiple expanding curved pressure surfaces.
- Thin concentric distortion rings.
- Transparent internal airflow.
- Brief compressed white edges.
- Rapid directional dissipation.

The effect should resemble a visible atmospheric pressure disturbance rather than a
conventional energy beam.

Preserve existing disruption mechanics.

   17.2 Jet Stream Soundwave Disruption — Atmospheric
     Pulse
Replace the directional soundwave with a spherical pressure pulse centered on the player.

The pulse disrupts qualifying surrounding hostile entities and interruptible abilities.

   Visual Appearance

Airflow converges toward the player's torso.

The torso current compresses briefly.

A spherical pressure shell expands outward.

Several concentric spherical boundaries follow the primary shell at slightly different speeds.

The shells should:

- Remain highly translucent.
- Display animated pressure filaments.
- Expand continuously.
- Distort the surrounding atmosphere where supported.
- Dissipate smoothly at maximum radius.

Momentum increases the pulse radius.

   17.3 Tempest Sovereign Enhancement
Generate a delayed secondary atmospheric pulse.

[T04-P0209]
The secondary pulse must not repeatedly interrupt the same ability or recursively activate
additional pulses.

   18. Tempest Sovereign
Tempest Sovereign is the permanent Wind evolution obtained through an advanced
atmospheric trial.

It is not a separate transformation or resource.

   18.1 Acquisition Requirements
The player must satisfy all of the following:

- Any seven active Wind abilities at M4.
- Jet Stream unlocked.
- Aerodynamic M5.
- Feather Body M5.
- Active thunderstorm.
- Successful completion of the Tempest Sovereign trial.

Validate all requirements server-side.

   18.2 Permanent Benefits
Tempest Sovereign provides:

- Complete removal of Wind ability Momentum consumption.
- Increased aerial control.
- Secondary atmospheric pressure waves.
- An advanced Jet Stream cosmetic profile.
- Access to Atmospheric Collapse progression.

Momentum continues generating through movement and decaying while stationary.

Do not permanently lock Momentum at maximum.

Tempest Sovereign does not remove ordinary magical energy costs or cooldowns.

   18.3 Secondary Pressure Waves

[T04-P0210]
Implement pressure waves as secondary effects associated with the originating Wind ability.

                         Ability                    Secondary effect

                   Air Gust               Trailing directional pressure wave

                   Updraft                Expanding ground pressure ring

                   Air Fist               Spherical impact pulse

                   Air Vortex             Outward pulse upon expiration

                   Air Barrier            Interception pressure pulse

                   Air Walk               Cosmetic movement pressure rings

                   Tornado                Periodic lower-funnel pressure rings

                   Tri-Tornado            Pressure rings from individual funnels

                   Mega Tornado           Large atmospheric pressure waves

                   Soundwave
                                          Delayed secondary pulse
                      Disruption

                   Atmospheric            Additional expanding pressure
                      Collapse               boundaries

Recommended damaging pressure wave strength: 20% of the originating ability's resolved
damage.

For non-damaging abilities, secondary waves should remain cosmetic or preserve the ability's
existing utility identity unless explicitly configured otherwise.

All secondary effects must:

[T04-P0211]
- Inherit the originating cast's ownership.
- Respect existing PvP rules.
- Use appropriate hit intervals.
- Avoid duplicate mastery credits.
- Avoid additional resource consumption.
- Never recursively generate additional pressure waves.

   18.4 Advanced Jet Stream Appearance
After obtaining Tempest Sovereign, unlock a more dramatic storm-like Jet Stream appearance.

This is a cosmetic evolution of Jet Stream rather than a separate transformation.

Allow the player to toggle between ordinary Jet Stream and the Tempest Sovereign appearance
using Alt Cast.

Toggling the appearance must not change gameplay modifiers, refresh duration or reset
cooldowns.

   Visual Characteristics

Preserve Jet Stream's aerodynamic silhouette.

Enhance it with:

- Additional independently rotating limb currents.
- Longer silver-white airflow ribbons.
- Stronger pale-blue internal highlights.
- A larger double-layered torso current.
- Thin atmospheric rings orbiting the shoulders.
- More pronounced glowing white eyes.
- Small storm-like currents surrounding the feet.
- Longer movement trails.
- More visible atmospheric compression during casting.
- Occasional decorative electrical flashes within the airflow.

Decorative electrical flashes must not apply Lightning damage or interact with Lightning
progression.

   Advanced Torso Current

Create two independently rotating helical airflow currents around the torso.

The inner current should rotate rapidly and remain close to the player.

[T04-P0212]
The outer current should rotate more slowly and produce occasional detached atmospheric
wisps.

During powerful Wind casts, both currents should briefly converge toward the casting location.

   Movement Effects

At high movement speeds, the advanced form should produce:

- Longer tapered wind trails.
- More pronounced acceleration rings.
- Curved atmospheric afterimages.
- Brief compressed airflow cones.
- Stronger localized distortion.

Do not obscure the player's original appearance.

   19. Tempest Temple
Implement a new floating structure called the Tempest Temple.

   19.1 World Generation
Generate the temple in the Overworld approximately 100 blocks above the surrounding terrain.

Do not interpret this as a fixed world Y-coordinate of 100.

Validate world height limits and sufficient open space before generating the structure.

The temple should be accessible through existing aerial mobility mechanics.

   19.2 Architectural Design
The temple should resemble an ancient sanctuary dedicated to atmospheric control.

Suggested architectural elements:

- Floating stone platforms.
- Tall curved pillars.
- Suspended bridges.
- Circular ceremonial rings.

[T04-P0213]
- Open-air combat arenas.
- Floating stone fragments.
- Animated decorative wind currents.
- Pale-blue and white magical symbols.
- A central atmospheric altar.

The structure should have minimal enclosed spaces.

Players should be able to see the surrounding sky and terrain.

Decorative wind effects should use efficient procedural rendering rather than large persistent
particle emitters.

    19.3 Trial Activation
Allow the player to activate the trial through the central altar.

Validate:

- All Tempest Sovereign mastery requirements.
- Jet Stream acquisition.
- Aerodynamic M5.
- Feather Body M5.
- Active thunderstorm.
- No conflicting active encounter.

Display missing requirements when the player is ineligible.

Require a thunderstorm at activation, but do not automatically fail an active encounter solely
because natural weather changes.

    19.4 Trial Design
The trial should test movement, aerial control and Wind mastery rather than consist exclusively
of ordinary enemy waves.

Recommended encounter phases:

    Phase I — Atmospheric Traversal

The player traverses several suspended platforms around the temple.

Activate atmospheric seals using qualifying Wind abilities.

Use existing aerial movement mechanics.

[T04-P0214]
   Phase II — Wind Mastery

Activate multiple atmospheric nodes using different Wind ability categories:

- Directional airflow.
- Vertical movement.
- Defensive airflow.
- Vortex manipulation.

Validate successful ability interactions server-side.

   Phase III — Avatar of the Tempest

Summon a dedicated Wind guardian.

Defeat the guardian to complete the trial and permanently unlock Tempest Sovereign.

   19.5 Avatar of the Tempest
Recommended initial health: 450 HP.

The Avatar should resemble a humanoid atmospheric entity formed from compressed wind and
floating ceremonial armor.

   Visual Design

Use:

- A translucent humanoid silhouette.
- Floating pale stone armor segments.
- Independent rotating airflow around each limb.
- A compressed atmospheric sphere inside the torso.
- Bright white eyes.
- Large curved airflow ribbons extending behind the shoulders.
- A rotating circular pressure formation behind the upper body.

Armor segments should appear suspended by wind rather than physically connected.

The Avatar should maintain a recognizable silhouette while remaining substantially translucent.

   Combat Behavior

Reuse existing Wind ability handlers through a dedicated boss casting context.

The Avatar should use:

[T04-P0215]
- Air Gust.
- Updraft.
- Air Fist.
- Air Vortex.
- Air Barrier.
- Air Walk.
- Tornado.
- Tri-Tornado.
- Soundwave Disruption.
- Mega Tornado during its final phase.

The Avatar uses advanced Jet Stream ability profiles.

It does not require player mastery, magical energy or Momentum acquisition.

Use boss-specific cooldowns and configurable damage parameters.

   Phase Progression

Phase I: 100%–60% health.

- Controlled directional Wind attacks.
- Basic defensive barriers.
- Moderate aerial movement.

Phase II: Below 60% health.

- Increased aerial movement.
- Area-of-effect Updraft and Air Vortex.
- Tornado attacks.
- Spherical defensive barriers.

Phase III: Below 25% health.

- Radial tornado formations.
- Atmospheric Pulse.
- Mega Tornado.
- More pronounced secondary pressure waves.

Major attacks must have readable anticipation animations.

   19.6 Encounter Management
- Prevent duplicate active encounters at the same temple.
- Reuse existing trial ownership and contribution systems.

[T04-P0216]
- Prevent duplicate permanent rewards.
- Allow failed encounters to be retried.
- Recommended retry cooldown: 60 seconds.
- Clean up temporary effects after encounter completion or failure.
- Preserve existing terrain protection rules.
- Persist the permanent Tempest Sovereign unlock.

   20. Ultimate — Atmospheric Collapse
Atmospheric Collapse is the SS-tier ultimate of the Wind discipline.

It represents the player's ability to compress a large atmospheric region into a concentrated
point and release its stored pressure.

   20.1 Acquisition
Automatically unlock when:

- Tempest Sovereign is unlocked.
- Any five active Wind abilities reach M5.

Do not require an additional crafting recipe.

   20.2 General Functionality
The player creates an enormous spherical atmospheric vortex.

Surrounding airflow converges toward its center.

The sphere gradually compresses before releasing a large expanding spherical pressure wave.

The ability should have a deliberate multi-stage casting sequence.

Recommended initial values:

                                        Property              Value

                                Tier                         SS

[T04-P0217]
                               Convergence duration         40 ticks

                               Compression duration         30 ticks

                               Collapse duration            20 ticks

                                                            16
                               Base pressure wave
                                                                 bloc
                                  radius
                                                                 ks

                                                            120
                               Cooldown                        seco
                                                               nds

                               Awakened radius
                                                            1.5x
                                 multiplier

                                                            10
                               Awakened aftermath
                                                                 seco
                                 duration
                                                                 nds

Preserve ordinary magical energy requirements and use configurable ultimate energy costs.

Momentum enhances applicable geometry after the awakening profile has been resolved.

Tempest Sovereign prevents Momentum consumption.

   20.3 Phase I — Convergence
Generate a large spherical atmospheric vortex at the casting location.

Wind ribbons spiral inward from every direction.

Construct the sphere using:

- Multiple curved spherical airflow surfaces.
- Large inward-moving helical ribbons.
- Thin internal pressure filaments.

[T04-P0218]
- Rotating atmospheric currents.
- Supplemental environmental dust.
- A gradually forming compressed center.

The sphere should initially appear broad and relatively transparent.

Airflow should visibly move toward its center.

Do not represent convergence using only inward-moving particles.

    20.4 Phase II — Compression
The atmospheric sphere gradually decreases in radius.

Its internal airflow accelerates.

The individual layers become denser and more closely packed.

The central region becomes brighter and more compressed.

Thin pressure rings form around the sphere and contract inward.

Increase localized atmospheric distortion where supported.

The effect should communicate increasing pressure through geometry, animation and material
density.

    20.5 Phase III — Collapse
The compressed sphere reaches its minimum radius.

A brief atmospheric flash marks the release.

Generate a rapidly expanding spherical pressure shell.

Include:

- A bright compressed central region.
- Multiple translucent spherical pressure boundaries.
- Curved outward airflow ribbons.
- Expanding concentric atmospheric rings.
- Short-lived directional pressure filaments.
- Localized environmental distortion.

The visible expansion must correspond to the server-side affected region.

[T04-P0219]
Use per-target hit tracking so the primary pressure wave does not repeatedly damage the same
entity during expansion.

   20.6 Normal Atmospheric Collapse Dissipation
After reaching maximum radius:

- The primary shell becomes increasingly transparent.
- Internal pressure filaments separate.
- Curved airflow ribbons dissipate outward.
- The remaining atmospheric distortion fades.

Do not leave permanent terrain changes unless permitted by existing destruction mechanics.

   20.7 Jet Stream Atmospheric Collapse
While Jet Stream is active:

- Increase the primary pressure wave radius.
- Increase the complexity of the convergence geometry.
- Add additional rotating spherical airflow layers.
- Increase the visual density of the compressed center.
- Produce a larger collapse effect.

After the primary collapse, generate multiple smaller tornadoes around the affected region.

Recommended initial configuration:

- Six aftermath tornadoes.
- Distributed around the collapse area.
- Independent rotation and animation.
- Ten-second maximum duration.
- Shared originating cast ID.

The aftermath tornadoes must not recursively generate Atmospheric Collapse or consume
additional resources.

   20.8 Tempest Sovereign Pressure Enhancement
Atmospheric Collapse generates additional expanding pressure boundaries.

The secondary waves should be thinner and visually distinct from the primary collapse shell.

Prevent unintended repeated damage from overlapping primary and secondary effects.

[T04-P0220]
   20.9 Visual Quality Requirement
Atmospheric Collapse should be the most visually impressive Wind ability.

Its procedural geometry, material depth, animation and impact quality must meet or exceed
Divergent Fist.

Do not rely primarily on:

- Excessive particles.
- Full-screen flashes.
- Screen shake.
- Bloom.
- Oversized static spheres.

The impression of scale and power must come from the continuous convergence, compression
and release of animated atmospheric geometry.

   21. Centralized Wind Casting Profiles
Wind abilities support four primary gameplay states:

                                    Awakening               Momentum             Secondary
              State                 enhancement              consumptio            pressure
                                         s                       n                  waves

        Ordinary Wind         No                       Yes                  No

        Jet Stream            Yes                      Yes                  No

        Tempest Sovereign     No                       No                   Yes

        Tempest Sovereign
                              Yes                      No                   Yes
           + Jet Stream

Momentum consumption applies only after the Momentum passive has been unlocked.

[T04-P0221]
The advanced Tempest Sovereign cosmetic appearance is independent of gameplay state.

All variants share:

- Ability registry IDs.
- Individual ability mastery.
- Existing cooldown tracking.
- Existing magical energy requirements.
- Existing acquisition records.

Do not create duplicate learnable ability entries for awakened or evolved variants.

   21.1 Casting Pipeline
Use the following centralized activation sequence:

   1. Validate ability acquisition, cooldown and ordinary energy requirements.
   2. Determine whether Momentum is unlocked.
   3. Determine whether Jet Stream is active.
   4. Determine whether Tempest Sovereign is unlocked.
   5. Resolve individual ability mastery.
   6. Sample current Momentum.
   7. Resolve global transformation modifiers.
   8. Resolve ability-specific awakening enhancements.
   9. Calculate the Momentum size multiplier.
   10.Apply Momentum scaling to applicable geometry.
   11.Resolve secondary pressure wave properties.
   12.Validate and commit the successful activation.
   13.Consume ordinary magical energy.
   14.Consume Momentum unless exempt.
   15.Apply the resolved cooldown.
   16.Execute the ability.
   17.Synchronize visual parameters.
   18.Award qualifying mastery.

Do not apply the same size multiplier multiple times.

For example:

  None
        finalSize = awakenedBaseSize * momentumMultiplier

Use replacement awakened profiles where appropriate.

[T04-P0222]
Do not multiply Disaster Tornado's ten-times ordinary Tornado dimensions by Mega Tornado's
existing size multiplier.

   21.2 Cast State Snapshot
Snapshot the following properties at successful activation:

- Momentum value.
- Momentum multiplier.
- Jet Stream state.
- Tempest Sovereign state.
- Ability mastery.
- Resolved damage.
- Resolved geometry.
- Resolved duration.
- Secondary effect parameters.
- Ownership information.
- Unique cast ID.

Existing projectiles, tornadoes, barriers and temporary effects retain their original resolved
properties if the player's Momentum or transformation state changes afterward.

   22. Verified Divergent Fist Rendering
    Standard
Use the existing Divergent Fist rendering architecture as the minimum technical reference.

Inspect the relevant implementations in:

- DivergentFistLayer
- PortalMaterials
- SpellVisuals
- SpellSurfaces
- SpellMaterials
- MagicClient
- portal_material.fsh
- portal_material.vsh

Adapt these references to the current source tree.

[T04-P0223]
Do not duplicate existing functionality unnecessarily.

   22.1 Procedural Geometry
Divergent Fist uses animated procedural shell geometry, circumferential subdivisions,
longitudinal subdivisions and detached flame meshes.

Apply equivalent technical principles to Wind-specific geometry.

Potential reusable components include:

- WindRibbonMesh.
- WindFunnelMesh.
- PressureRingMesh.
- PressureSphereMesh.
- WindWallMesh.
- AtmosphericVortexMesh.
- WindBarrierMesh.
- WindTrailRenderer.
- JetStreamLayer.
- WindMaterial.
- AtmosphericCollapseRenderer.

These are conceptual component names.

Adapt them to the existing architecture.

Use appropriate subdivision counts for each effect's size and complexity.

Do not blindly copy Divergent Fist's exact geometry resolution into every Wind ability.

   22.2 Animated Geometry
Wind meshes must support:

- Continuous time-dependent vertex deformation.
- Independent layer rotation.
- Smoothly varying ribbon width.
- Curved and tapered boundaries.
- Directional movement.
- Partial-tick interpolation.
- Continuous geometry between adjacent segments.
- Smooth formation and dissipation.

Geometry should define the primary silhouette before shader effects are applied.

[T04-P0224]
   22.3 Shader Architecture
Inspect the existing GLSL portal material architecture.

Reuse suitable techniques from:

- DIVERGENT_FIST.
- ENERGY_FLOW.
- RIFT_DEPTH.
- Existing Wind-related shader definitions.

Implement dedicated Wind material profiles where existing materials cannot achieve the
required appearance.

Use animated material sampling to represent directional airflow.

Use layered parallax where appropriate to create apparent internal atmospheric depth.

Major Wind effects should have multiple independently animated internal sampling layers.

Preserve:

- Continuous UV mapping.
- View-dependent apparent depth.
- Animated internal energy.
- Smooth transparency.
- Readable silhouettes.

Do not implement Wind as a simple white recolor of Divergent Fist.

   22.4 Model Attachment
Follow Divergent Fist's use of animated player model-part transformations.

Jet Stream effects must attach to the actual animated limbs.

Support:

- Standard player models.
- Slim player models.
- Left and right arms.
- First-person rendering.
- Third-person rendering.
- Running.
- Swimming.

[T04-P0225]
- Sneaking.
- Gliding.
- Flying.
- Existing casting animations.

Restore all ordinary rendering states when Jet Stream expires.

   22.5 Independent Impact Geometry
Follow the architectural approach of SpellVisuals.divergentImpact().

Generate dedicated procedural impact effects rather than simply removing the originating
projectile.

Wind impacts should use appropriate combinations of:

- Expanding pressure rings.
- Spherical pressure shells.
- Curved outward airflow strands.
- Localized compression effects.
- Detached atmospheric wisps.

The impact must retain the visual identity of the originating ability.

   22.6 Multiplayer Synchronization
Synchronize only the information required to reconstruct effects accurately.

Examples include:

- Ability ID.
- Origin.
- Direction.
- Start tick.
- Duration.
- Momentum multiplier.
- Awakening state.
- Tempest Sovereign state.
- Cosmetic profile.
- Resolved geometry.
- Deterministic animation seed.

Generate procedural mesh vertices client-side.

[T04-P0226]
Do not synchronize individual vertices or particles unnecessarily.

   23. Rendering Performance
Wind contains potentially enormous effects, particularly Disaster Tornado and Atmospheric
Collapse.

Implement:

- Distance-based geometry resolution.
- Frustum culling.
- Shared material instances.
- Reusable mesh buffers.
- Configurable particle density.
- Configurable distortion intensity.
- Effect lifetime limits.
- Bounded entity searches.
- Efficient spatial queries.
- Appropriate rendering batches.

Large atmospheric effects must not create thousands of independent physical entities.

Cosmetic debris should use lightweight rendering instances where possible.

Do not generate physical blocks merely to represent wind-blown debris.

Preserve the primary effect silhouette at lower graphics settings.

Avoid excessive full-screen distortion, strobing and screen shake.

   24. Veil Codex Integration
Update the Wind discipline's Technique Path and individual ability entries.

Display:

- Updated recipes.
- Acquisition requirements.
- Ability mastery.

[T04-P0227]
- Momentum acquisition.
- Momentum generation and decay.
- Momentum size scaling.
- Momentum consumption.
- I Feel the Wind advancement requirements.
- Aerodynamic acquisition and mastery.
- Feather Body acquisition and mastery.
- Jet Stream acquisition.
- Jet Stream transformation mastery.
- Awakened ability enhancements.
- Tempest Sovereign requirements.
- Tempest Temple trial requirements.
- Permanent Tempest Sovereign benefits.
- Advanced cosmetic toggle instructions.
- Atmospheric Collapse acquisition.

Do not create a permanent Momentum HUD bar.

The Veil Codex may explain Momentum and its scaling without continuously displaying the
resource during gameplay.

   25. Persistence and Migration
Persist:

- Momentum passive unlock.
- Aerodynamic mastery and progress.
- Feather Body mastery and progress.
- Jet Stream unlock.
- Jet Stream mastery.
- Tempest Sovereign unlock.
- Selected Jet Stream cosmetic profile.
- Atmospheric Collapse unlock.
- Existing Wind ability mastery.
- Existing learned Wind abilities.

Momentum itself is a temporary movement-dependent resource.

Recommended behavior:

- Reset Momentum on death.
- Reset Momentum on logout.

[T04-P0228]
- Reset Momentum on dimension changes.
- Do not generate Momentum while offline.

Preserve existing player progression during migration.

Do not duplicate unlocks, rewards or mastery records.

   26. Gameplay Cleanup and Compatibility
- Prevent recursive secondary pressure wave generation.
- Prevent duplicate Momentum consumption.
- Prevent duplicate mastery credits.
- Respect existing PvP rules.
- Respect terrain protection and destruction gamerules.
- Validate aerial movement and collision server-side.
- Prevent movement through solid blocks.
- Clean up expired tornadoes, barriers and temporary effects.
- Clean up temporary movement modifiers when Jet Stream ends.
- Remove only movement or flight permissions granted by the relevant Wind ability.
- Preserve flight permissions granted by unrelated systems.
- Preserve permanent passive unlocks during temporary state cleanup.
- Preserve unrelated disciplines and rendering assets.
- Ensure server-side gameplay geometry matches client-side visual geometry.

   27. Configuration
Make all newly introduced balancing parameters configurable.

Include:

- Momentum capacity.
- Momentum generation.
- Momentum decay.
- Momentum consumption.
- Momentum scaling.
- Minimum qualifying movement threshold.

[T04-P0229]
- Aerodynamic modifiers.
- Passive mastery thresholds.
- Feather Body damage reduction.
- Jet Stream duration.
- Jet Stream cooldown.
- Transformation modifiers.
- Awakened geometry multipliers.
- Tornado counts.
- Pressure wave damage.
- Pressure wave intervals.
- Aerial control modifiers.
- Trial guardian health.
- Trial retry cooldown.
- Atmospheric Collapse radius.
- Atmospheric Collapse phase durations.
- Atmospheric Collapse aftermath duration.
- Maximum affected entities.
- Visual quality settings.

Use the numerical values specified in this document as initial balancing defaults.

> Manual acceptance/report section relocated to `manual/04-wind.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

   29. Visual Acceptance Criteria
An ability is not visually complete merely because its gameplay works.

Every Wind ability and transformation must satisfy the following:

- Recognizable procedural geometry.
- Continuous animated silhouettes.

[T04-P0232]
- Convincing internal airflow.
- Appropriate apparent material depth.
- Distinct formation and release animations.
- Dedicated impact and dissipation effects.
- Accurate player-model attachment where applicable.
- Readability from multiple viewing angles.
- Visually distinct awakened variants.
- Accurate correspondence between gameplay and rendered geometry.
- Acceptable performance during simultaneous casts.
- Minimal reliance on vanilla particles as primary geometry.
- No regressions to existing Divergent Fist rendering.

Divergent Fist is the minimum visual quality benchmark, not a requirement that Wind share its
flame-like appearance.

Wind must maintain its own atmospheric artistic identity.

   30. Implementation Order
Implement and validate the overhaul in the following phases:

   1. Audit existing Wind ability implementations.
   2. Update acquisition requirements and recipes.
   3. Implement Momentum.
   4. Implement I Feel the Wind.
   5. Implement Aerodynamic and Feather Body.
   6. Centralize Wind casting profiles.
   7. Implement Jet Stream gameplay.
   8. Develop reusable procedural Wind geometry and materials.
   9. Update ordinary Wind ability visuals.
   10.Implement awakened Wind ability variants.
   11.Implement Jet Stream transformation rendering.
   12.Implement Tempest Sovereign.
   13.Implement secondary pressure waves.
   14.Implement advanced Jet Stream cosmetics.
   15.Implement Tempest Temple and Avatar of the Tempest.
   16.Implement Atmospheric Collapse.
   17.Update Veil Codex integration.
   18.Complete migration, multiplayer and performance testing.

Compile and validate each phase before proceeding.

[T04-P0233]
   31. Final Implementation Directive
Implement the Wind overhaul as a cohesive extension of Veilbound's existing architecture.

Prioritize movement-based gameplay, centralized resource calculations, reusable ability
handlers, procedural atmospheric geometry, configurable transformation profiles, server-
authoritative mechanics and backward-compatible progression.

Do not introduce unnecessary duplicate abilities, additional resource bars or parallel mastery
systems.

After implementation, compile the project, resolve compilation errors, perform available tests
and report:

- Implemented features.
- Modified and added classes.
- Modified data and configuration files.
- Rendering architecture changes.
- Player-data migration behavior.
- Testing results.
- Performance limitations.
- Remaining issues.
- Any deviations from this specification.

Do not silently omit requirements or replace specified mechanics with unrelated alternatives.

The objective is for Wind to become one of Veilbound's most mechanically expressive, mobile
and visually polished disciplines.
