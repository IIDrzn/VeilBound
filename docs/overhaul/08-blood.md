# Tab 08 — Blood — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/08-blood.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/08-blood.md` to locate feature sections without rereading completed work.

**Applicable production profiles:** `blueprints/08-blood.md` (targeted original entity/form/VFX excerpts; read the relevant feature only). Shared renderer/AI details are indexed in `REFERENCE_MAP.md`.

**Manual testing:** `manual/08-blood.md` (source acceptance conditions remain binding; user performs in-game checks).

Use Technique Fragment and Veil Matrix terminology without changing stable IDs. Preserve only actual existing internal energy mechanics; do not introduce a universal energy system or HUD.

---

[T08-P0420]
Veilbound — Blood Discipline Overhaul
1. Objective
Overhaul the Blood discipline into a cohesive progression system focused on:

- Biological manipulation.
- Blood Vitality management.
- Regenerative capabilities.
- Organic weapon construction.
- Close-range combat.
- Independently animated appendages.
- Centipede transformation.
- Combined organic manifestation.

Use Divergent Fist as the minimum visual quality benchmark.

Blood abilities must possess recognizable three-dimensional geometry, animated
internal materials, layered surfaces and dedicated formation, movement, impact and
dissipation animations.

Blood should not resemble recolored Water magic. Its visual identity should be organic,
dense, muscular and responsive.

Fundamental Transformation Rules

Blood transformations are appendage-based transformations.

Neither Centipede nor Centipede Evolution should generate armor, replace the player
model or modify the player's skin.

Centipede Evolution is exclusively the simultaneous manifestation of Centipede and
Blood Tendrils.

Do not introduce additional appendage types, armor or unrelated transformation
features.

[T08-P0421]
2. Blood Vitality System
Introduce Blood Vitality as the discipline's casting resource, separate from ordinary
player health.

Represent its costs using heart-equivalent units.

                                  Ability     Blood Vitality
                                   tier           cost
                                            1 heart-
                              D
                                            equivalent
                                            1 heart-
                              C
                                            equivalent
                                            2 heart-
                              B
                                            equivalents
                                            2 heart-
                              A
                                            equivalents
                                            2 heart-
                              S
                                            equivalents
                                            2 heart-
                              SS
                                            equivalents

One heart-equivalent represents two Blood Vitality points.

Preserve existing magical energy requirements.

2.1 Casting Rules
- Resolve Blood Vitality requirements server-side.
- Consume Blood Vitality once per successful activation.
- Do not consume Blood Vitality for individual projectiles.
- Do not consume Blood Vitality for individual transformed melee attacks.
- Do not consume Blood Vitality for secondary effects.
- Do not consume resources when activation fails.
- Do not repeatedly consume activation costs during transformation maintenance
      unless explicitly defined.
- Prevent activation when insufficient Blood Vitality is available.

Blood Regeneration M5 permanently removes Blood Vitality casting costs.

[T08-P0422]
3. Blood Ability Acquisition
Update the Blood progression path.

       Ability             Recipe or acquisition                   Prerequisites
  Crimson Edge     Blood Gem + Iron Sword                     None
  Blood Beam       Steam Beam Scroll + 2 Blood Gems           Crimson Edge M2
  Blood Tendrils   4 Blood Gems                               Blood Beam M2
  Crimson
                   Lead + 4 Blood Gems                        Blood Tendrils M2
  Binding
  Slicing       Blood Beam Scroll + Blood Gem +
                                                      Crimson Edge M3
  Exorcism      Amethyst Shard
                Slicing Exorcism Scroll + Blood Gem + Crimson Binding M3 +
  Crimson Bloom
                Spirit Gem + Ghast Tear               Blood Beam M3
  Centipede     Centipede Nest Trial                  Blood Tendrils M4
  Centipede
                Automatic evolution                   Centipede M4
  Evolution
  Complete
                Automatic mastery reward              Centipede M5
  Control
  Blood                                               Any five active Blood
                Automatic passive unlock
  Regeneration                                        abilities M3

Remove the old Water Tentacles prerequisite from Blood progression.

Do not introduce Water mastery requirements. Blood Beam still requires the specified
Steam Beam Scroll crafting ingredient.

Centipede Evolution and Complete Control are milestones of Centipede rather than
independently learned abilities.

4. Blood Visual Architecture
Develop a shared rendering architecture for all Blood abilities.

[T08-P0423]
4.1 Color Palette
Ordinary Blood abilities should use:

- Deep burgundy outer surfaces.
- Dark crimson intermediate layers.
- Saturated red internal currents.
- Bright red emissive highlights.
- Small pale highlights at concentrated magical energy points.
- Near-black organic structural regions.

Centipede introduces dark chitin-like surfaces and segmented organic geometry
exclusively on its appendages.

These surfaces must never extend into armor covering the player's body.

Avoid uniform red emissive textures.

4.2 Layered Blood Material
Develop a dedicated animated Blood material using the existing Divergent Fist
rendering architecture as a reference.

The material should support:

- Independently animated internal texture layers.
- View-dependent apparent depth.
- Pulsating internal energy.
- Directional material flow.
- Dark outer membranes.
- Animated branching vein-like patterns.
- Variable emissive intensity.
- Surface deformation.
- Localized distortion where supported.

The outer surface should appear denser than the internal material.

Internal currents should remain visible through selected translucent regions.

Do not make the entire material transparent.

4.3 Organic Geometry

[T08-P0424]
Blood constructs should use procedural geometry capable of:

- Bending.
- Contracting.
- Expanding.
- Branching.
- Twisting.
- Pulsating.
- Following animated attachment points.
- Responding to movement and attack animations.

Use tapered tubular meshes for tendrils and elongated constructs.

Use curved surface meshes for blades and slashing effects.

Use layered three-dimensional meshes for concentrated Blood formations.

Use articulated segmented meshes for Centipede appendages.

4.4 Animation Principles
Blood constructs should never appear completely static.

Even while idle, they should exhibit:

- Slow rhythmic pulsation.
- Subtle surface movement.
- Internal energy circulation.
- Independent organic motion.
- Small changes in curvature.

Movement should feel controlled and purposeful rather than random.

Particles supplement geometry and must not define the primary shape of major abilities.

4.5 Player Model Preservation
Blood Tendrils, Centipede and Centipede Evolution must preserve the player's original
model.

Do not generate transformation-specific:

- Torso armor.

[T08-P0425]
- Shoulder armor.
- Forearm armor.
- Leg armor.
- Helmets.
- Masks.
- Facial coverings.
- Spinal armor.
- Replacement skins.
- Full-body organic overlays.

Preserve equipped vanilla armor, held items, player skins and ordinary cosmetic layers.

Organic attachment geometry should remain localized to the appendage origins.

5. Crimson Edge
Acquisition
Craft using:

- Blood Gem.
- Iron Sword.

No mastery prerequisites.

Functionality
Preserve existing Crimson Edge gameplay behavior.

Crimson Edge serves as the foundational Blood technique and introduces organic
weapon construction.

Formation Animation
Crimson energy gathers around the player's casting hand.

Several narrow organic ribbons spiral around the forearm.

[T08-P0426]
The ribbons converge into an elongated blade formation.

A dark central structure develops first, followed by crimson outer layers and a
concentrated luminous edge.

Blade Geometry
Create a three-dimensional blade with:

- A defined central ridge.
- An irregular organic silhouette.
- Dark crimson structural surfaces.
- Animated internal energy currents.
- A thin luminous cutting edge.
- Small branching patterns beneath the surface.

The blade should appear grown rather than forged.

It should remain recognizable as a weapon without resembling an ordinary Minecraft
sword with red particles.

Attack Animation
During attacks:

- The blade briefly elongates.
- Internal currents accelerate toward its tip.
- A curved crimson motion ribbon follows the swing.
- The ribbon gradually contracts and dissipates.

The attack trail should use an actual curved mesh.

Impact
Generate a compact directional crimson pressure effect with branching energy
filaments.

Avoid replacing the entire impact with a generic explosion.

[T08-P0427]
6. Blood Beam
Acquisition
Require Crimson Edge M2.

Craft using:

- Steam Beam Scroll.
- Two Blood Gems.

Functionality
Preserve existing Blood Beam behavior.

Blood Beam represents concentrated Blood energy released in a sustained directional
formation.

Formation Animation
Several thin crimson streams converge around the casting hand.

The streams rotate into a compact spherical formation.

The sphere contracts as its internal currents accelerate.

A concentrated bright central point develops immediately before release.

Beam Geometry
Construct the beam using multiple independent layers.

Inner Core

- Dense luminous crimson.
- Rapid forward-moving internal texture.
- High energy concentration.

Intermediate Layer

[T08-P0428]
- Deep red rotating material.
- Branching organic filaments.
- Irregular surface movement.

Outer Membrane

- Dark translucent burgundy.
- Subtle distortion.
- Pulsating radius.
- Intermittent curved ribbons.

The beam should resemble pressurized organic energy rather than a smooth laser
cylinder.

Sustained Animation
Throughout the cast:

- Internal material continuously travels forward.
- The beam's outer surface contracts and expands.
- Thin organic filaments spiral around its length.
- The origin remains connected to the animated casting hand.
- Small pressure rings periodically travel down the beam.

Impact
The beam's endpoint should expand into a compact turbulent formation.

Use curved crimson surfaces, branching energy and a localized pressure ring.

Match the visual endpoint to the actual gameplay collision.

7. Blood Tendrils
Acquisition
Require Blood Beam M2.

[T08-P0429]
Craft using four Blood Gems.

Remove all Water Tentacles prerequisites.

Functionality
Preserve existing Blood Tendrils transformation and melee behavior.

Blood Tendrils mastery is gained through successful M1 melee attacks while the form is
active.

Do not award mastery simply for activating or maintaining the form.

Transformation Appearance
Blood Tendrils preserves the player's original appearance while manifesting flexible
organic appendages from the lower back.

Recommended visual components:

- Four independently animated crimson tendrils, subject to the existing appendage
      configuration.
- Small organic attachment structures at the lower back.
- Pulsating internal energy.
- Movement-dependent trails.
- Localized crimson energy around the appendage origins.

The tendrils should appear physically connected to the player without covering the
player's body.

Do not generate body armor or replacement player textures.

Tendril Geometry
Each tendril should contain:

- A thick organic base.
- A flexible central structure.
- A gradually tapering endpoint.
- Multiple animated surface layers.
- Dark outer membrane regions.

[T08-P0430]
- Visible internal crimson currents.
- Branching organic patterns.

Avoid constructing tendrils from disconnected particles or visibly separated cubes.

Use continuous curved tubular meshes.

Blood Tendrils should have smooth, muscular geometry rather than Centipede's
segmented geometry.

Independent Animation
Each tendril must have its own:

- Position.
- Curvature.
- Rotation.
- Idle animation.
- Attack animation.
- Recovery animation.
- Movement response.

Do not animate every tendril identically.

Use spline-based animation with smooth interpolation between control points.

Idle State
While standing still:

- Tendrils curve upward and outward.
- Their endpoints move slowly.
- Internal material pulses toward their tips.
- Individual appendages occasionally adjust their orientation.

The formation should feel alive without constantly obscuring the player.

Movement State
While running:

- Tendrils trail behind the player.

[T08-P0431]
- Their curvature responds to acceleration.
- Individual appendages sway independently.
- Sudden directional changes produce smooth secondary motion.

While airborne, the tendrils spread outward before gradually returning to their resting
positions.

M1 Combat Animation
Each melee attack should select an appropriate tendril animation.

Possible animation variations:

   1. Horizontal sweep.
   2. Diagonal sweep.
   3. Forward thrust.
   4. Downward strike.
   5. Alternating dual-tendril sweep.

Non-attacking tendrils remain animated.

The active tendril accelerates toward the target, produces a short curved motion trail
and then returns to its resting position.

Gameplay hit detection must remain synchronized with the attack animation.

Activation Animation
   1. Crimson energy gathers around the player's lower back.
   2. Small organic attachment formations emerge.
   3. Each tendril grows outward at a slightly different time.
   4. The appendages curve into their resting positions.
   5. Internal crimson currents gradually become visible.

Deactivation Animation
The tendrils retract toward their attachment points.

Their emissive intensity decreases.

The remaining organic geometry dissolves into crimson energy.

[T08-P0432]
8. Crimson Binding
Acquisition
Require Blood Tendrils M2.

Craft using:

- Lead.
- Four Blood Gems.

Functionality
Preserve existing Crimson Binding restraint behavior.

The ability should visually communicate organic appendages restricting a target's
movement.

Formation Animation
Several narrow crimson strands emerge from the casting origin.

The strands travel toward the resolved target.

As they approach, they expand into thicker organic tendrils.

Binding Geometry
Create multiple curved tendrils wrapping around the target.

The formation should contain:

- Independently animated organic strands.
- Dark crimson outer membranes.
- Pulsating internal currents.
- Overlapping curved geometry.
- Defined attachment and tension points.

[T08-P0433]
Avoid using a simple red ring or ordinary particle cage.

Persistent Animation
While the target remains bound:

- Tendrils subtly contract and expand.
- Individual strands adjust their curvature.
- Internal energy travels around the formation.
- Movement attempts produce visible tension responses.

The visual geometry must follow the actual target position.

Expiration
The binding gradually loosens.

Individual strands retract or dissolve.

Remove all gameplay restraint effects according to the existing duration rules.

9. Slicing Exorcism
Acquisition
Require Crimson Edge M3.

Craft using:

- Blood Beam Scroll.
- Blood Gem.
- Amethyst Shard.

Functionality
Preserve existing Slicing Exorcism gameplay behavior.

[T08-P0434]
The technique represents advanced projection of Crimson Edge's concentrated cutting
energy.

Formation
Crimson energy gathers along the casting arm.

Several curved ribbons converge into a narrow elongated formation.

The formation briefly compresses before release.

Slash Geometry
Create a large three-dimensional crescent consisting of:

- A bright concentrated leading edge.
- A thick dark crimson body.
- Animated internal currents.
- Irregular organic trailing edges.
- Thin branching energy filaments.
- A secondary translucent crescent layer.

The slash should possess actual thickness.

Do not render it as a single flat billboard.

Movement
As the crescent travels:

- Its leading edge remains sharply defined.
- The outer material gradually stretches backward.
- Internal energy travels along its curvature.
- Smaller crimson ribbons separate from the trailing edge.

Use smooth procedural mesh deformation.

Impact
The crescent briefly compresses at its collision point before separating into curved
crimson fragments.

[T08-P0435]
Generate a short directional pressure effect matching the impact orientation.

10. Crimson Bloom
Acquisition
Require:

- Crimson Binding M3.
- Blood Beam M3.

Craft using:

- Slicing Exorcism Scroll.
- Blood Gem.
- Spirit Gem.
- Ghast Tear.

Functionality
Preserve existing Crimson Bloom gameplay behavior.

Crimson Bloom should represent simultaneous expansion of multiple organic Blood
formations.

Phase I — Concentration
A dense crimson formation develops at the resolved origin.

Several thin tendrils coil around its center.

Internal energy becomes increasingly luminous.

Phase II — Growth
The central formation expands.

Multiple organic appendages emerge and curve outward.

[T08-P0436]
Each appendage develops independently.

Phase III — Bloom
The appendages rapidly unfold into a radial formation resembling an enormous organic
flower.

Use:

- Curved blade-like petals.
- Branching tendrils.
- A dense central crimson core.
- Multiple overlapping organic layers.
- Expanding pressure geometry.
- Animated internal currents.

The formation should possess significant vertical and horizontal depth.

Do not create a simple flat red explosion.

Phase IV — Dissipation
The outer appendages gradually lose their structure.

The formation contracts toward its center.

Remaining curved fragments dissolve into crimson energy.

Rendering Requirements
Crimson Bloom should be one of the most visually sophisticated ordinary Blood abilities.

Use deterministic procedural branching, independently animated appendages and
layered materials.

Its visual size must match the actual affected gameplay region.

11. Centipede

[T08-P0437]
11.1 Acquisition
Require Blood Tendrils M4.

Complete the existing Centipede Nest encounter.

Preserve the existing structure, encounter and reward system unless changes are
required for progression compatibility.

Centipede should not require Water mastery.

11.2 Functionality
Preserve existing Centipede gameplay mechanics, transformation behavior and
mechanical insanity effects unless explicitly changed.

Centipede represents an advanced organic combat form distinguished by large,
articulated centipede appendages.

Centipede mastery is gained through successful M1 melee attacks while transformed.

11.3 Transformation Appearance
Centipede should be substantially more dramatic than Blood Tendrils through its
appendage geometry, animation and material complexity.

The player's original appearance must remain unchanged.

Centipede must not generate:

- Torso armor.
- Shoulder armor.
- Forearm coverings.
- Leg plating.
- Facial coverings.
- Helmets.
- Masks.
- Spinal armor.
- Body shells.
- Replacement player textures.
- Additional body modifications.

[T08-P0438]
The entire visual identity of Centipede comes from its large segmented appendages.

Preserve the existing Centipede appendage count unless a separate change is explicitly
requested.

11.4 Centipede Appendage Geometry
Construct large segmented appendages using procedural mesh chains.

Each appendage should contain:

- A reinforced organic attachment point.
- Multiple overlapping chitin-like segments.
- Flexible connecting geometry.
- Dark crimson external surfaces.
- Near-black segmented plates.
- Crimson internal material.
- Bright emissive seams between segments.
- A tapered articulated endpoint.
- Small protrusions along the segmented structure.

The segments should follow a continuous curved path.

Do not leave visible gaps during ordinary movement.

The segmented surfaces belong exclusively to the appendages.

Do not extend these surfaces onto the player's torso or limbs.

11.5 Material Architecture
Centipede should use a distinct material variant derived from the shared Blood
rendering architecture.

Exterior Layer

- Near-black organic surfaces.
- Deep burgundy highlights.
- Subtle curved surface patterns.
- Defined segmented edges.

Internal Layer

[T08-P0439]
- Saturated crimson currents.
- Animated energy flowing along the appendage.
- Pulsating organic patterns.
- Apparent internal depth.

Structural Seams

- Thin luminous crimson gaps between segments.
- Increased emissive intensity during attacks.
- Directional energy movement.
- Smooth intensity transitions.

The material should appear dense and physically substantial rather than resembling
transparent energy ribbons.

11.6 Appendage Animation
Each appendage should independently respond to:

- Player movement.
- Acceleration.
- Rotation.
- Jumping.
- Falling.
- Melee attacks.
- Idle animation.
- Transformation activation.
- Transformation expiration.

Use smooth procedural interpolation and secondary motion.

Appendages should possess greater apparent weight than ordinary Blood Tendrils.

11.7 Idle Animation
While stationary:

- Appendages curve upward and outward behind the player.
- Individual segments continuously adjust their orientation.
- Endpoints move independently.
- Crimson energy travels along the appendages.

[T08-P0440]
- The formation exhibits subtle rhythmic pulsation.

Avoid identical mirrored animations.

Centipede should appear heavier and more deliberate than Blood Tendrils.

11.8 Movement Animation
While moving:

- Appendages trail behind the player.
- Individual segments respond to acceleration.
- Directional changes produce smooth secondary motion.
- Appendages spread outward while airborne.
- Higher movement speeds increase trailing curvature.
- Appendages gradually return to their resting positions when movement stops.

Use procedural spline animation with interpolated segment orientations.

Do not move the appendages as rigid objects.

11.9 Combat Animation
Centipede M1 attacks should use larger, heavier organic movements.

Possible animations:

- Broad segmented sweep.
- Forward appendage thrust.
- Alternating appendage strikes.
- Overhead strike.
- Combined radial sweep.

Each attack should have preparation, acceleration, contact and recovery phases.

Use curved crimson motion meshes and localized pressure effects.

Non-attacking appendages remain independently animated.

Avoid awarding multiple mastery credits from one originating melee attack.

11.10 Transformation Activation

[T08-P0441]
Phase I — Organic Concentration

Crimson energy gathers around the player's lower back.

Small localized organic attachment structures begin forming.

The player's body remains unchanged.

Phase II — Appendage Emergence

The first Centipede segments emerge from their attachment points.

Additional segments progressively form along curved paths.

Each appendage grows independently.

Phase III — Articulation

The appendages extend into their full resting shapes.

Individual segments adjust their orientation.

Crimson internal patterns become visible between the segments.

Phase IV — Stabilization

The appendages settle into their combat-ready positions.

A compact crimson pressure ring expands outward.

The existing insanity visual becomes active unless Centipede M5 has been achieved.

No armor formation phase should exist.

11.11 Transformation Deactivation
The appendages retract toward their attachment points.

Individual segments progressively disappear.

Internal emissive intensity decreases.

Remaining organic energy dissipates.

[T08-P0442]
Remove all transformation geometry and associated effects upon completion.

The player's original model and equipment remain unchanged throughout the process.

12. Centipede Evolution — Combined
Manifestation
12.1 Acquisition
Automatically unlock when Centipede reaches M4.

Do not require a second Centipede Nest encounter.

Do not create a separate mastery progression for the evolved form.

Centipede Evolution uses the original Centipede ability ID, mastery, duration and
cooldown.

12.2 Fundamental Evolution Concept
Centipede Evolution is the simultaneous manifestation of the existing Centipede and
Blood Tendrils transformations.

The evolution consists exclusively of:

- All existing Centipede appendages.
- All existing Blood Tendrils appendages.
- Both appendage types active simultaneously.
- A shared transformation controller.
- Coordinated melee animations.

Do not redesign Centipede into an armored transformation.

Do not introduce additional appendage types.

Do not automatically increase the length, thickness or segment count of the existing
appendages.

[T08-P0443]
The evolution's increased visual complexity comes from combining the two existing
appendage systems.

12.3 Visual Composition
The Centipede appendages form the larger outer silhouette.

Blood Tendrils occupy the spaces between, above or inside the Centipede appendages.

Both appendage types must remain visually recognizable.

Centipede Appendages

Preserve their existing:

- Thick segmented geometry.
- Dark chitin-like surfaces.
- Crimson internal seams.
- Heavy, deliberate movement.
- Broad curved resting positions.
- Substantial attack trails.

Blood Tendrils

Preserve their existing:

- Smooth organic tubular geometry.
- Deep crimson surfaces.
- Pulsating internal currents.
- Faster and more flexible movement.
- Narrower curved resting positions.
- Thin organic attack trails.

Do not simply duplicate Centipede appendages and recolor them to represent Blood
Tendrils.

Both systems should use their original geometry and material configurations.

12.4 Combined Attachment System
Both appendage types originate from appropriate attachment points on the player's
lower back.

[T08-P0444]
Offset their attachment positions to prevent excessive geometry intersection.

The appendages must:

- Follow the animated player torso.
- Respond to movement independently.
- Maintain separate spline controllers.
- Blend smoothly between animation states.
- Avoid excessive visual clipping.
- Preserve recognizable individual silhouettes.

The attachment system should allow both appendage renderers to operate
simultaneously without one replacing the other.

Do not create a second player model.

12.5 Combined Idle Animation
The Centipede appendages move slowly in broad arcs.

Blood Tendrils move more actively between them.

The different movement speeds create a layered organic formation.

Crimson energy circulates independently through both appendage types.

Each appendage maintains its own animation phase.

The evolution should look like two distinct organic systems operating together.

12.6 Combined Movement Animation
While sprinting:

- Centipede appendages extend backward with heavier secondary motion.
- Blood Tendrils curve between and around the larger appendages.
- Both appendage types respond independently to acceleration.
- Movement trails reflect their different materials.

While airborne:

- Centipede appendages spread into a broad outer formation.
- Blood Tendrils extend into a more flexible inner formation.

[T08-P0445]
While turning:

- Centipede appendages respond with slower, heavier secondary motion.
- Blood Tendrils adjust their curvature more rapidly.
- Both systems smoothly return to their appropriate resting orientations.

12.7 Combined M1 Combat
Expand the transformed melee animation pool to incorporate both appendage types.

Recommended animation variations:

   1. Blood Tendril horizontal sweep.
   2. Centipede diagonal strike.
   3. Alternating Blood Tendril thrusts.
   4. Centipede overhead strike.
   5. Combined sweeping attack.

Centipede appendages should communicate power and weight.

Blood Tendrils should communicate speed and flexibility.

Do not require every appendage to attack simultaneously.

Non-attacking appendages should continue their independent animations.

Use coordinated animation sequences rather than overlapping unrelated attack
animations.

All attacks share the original Centipede melee controller.

Do not multiply damage or mastery credit merely because additional appendages are
present.

12.8 Evolution Activation Animation
Phase I — Concentration

Crimson energy gathers around the player's lower back.

The player's original model remains unchanged.

Phase II — Centipede Manifestation

[T08-P0446]
The existing Centipede appendages progressively emerge.

Their segments form and extend along their ordinary curved paths.

Phase III — Blood Tendrils Manifestation

Additional crimson currents gather between the Centipede attachment points.

The existing Blood Tendrils grow outward.

Each tendril develops independently.

Phase IV — Combined Stabilization

Both appendage types spread into their combined resting formation.

A curved crimson pressure wave expands around the player.

The completed combined manifestation becomes active.

The existing insanity visual activates unless Centipede M5 has been achieved.

The evolution should feel like two previously mastered techniques being manifested
together.

12.9 Evolution Deactivation
Both appendage systems retract toward their respective attachment points.

Blood Tendrils gradually contract.

Centipede segments progressively disappear.

Their internal material intensity decreases.

Both appendage systems are removed when the transformation ends.

Do not leave independent Blood Tendrils active after Centipede expires.

12.10 Gameplay Integration
The evolution is a single transformation, not two independently active transformations.

Use:

[T08-P0447]
- One transformation state.
- One activation.
- One duration.
- One ordinary magical energy cost.
- One Blood Vitality cost.
- One cooldown.
- One melee controller.
- One Centipede mastery progression.

Preserve existing Centipede gameplay mechanics.

Integrate compatible Blood Tendrils attack animations.

Prevent simultaneous independent Blood Tendrils activation.

Do not automatically stack both transformations' damage, resistance, reach or other
gameplay bonuses.

Additional numerical modifiers require explicit configuration.

12.11 Evolution Mastery
Successful M1 attacks while Centipede Evolution is active advance the original
Centipede mastery.

The presence of Blood Tendrils does not create a separate mastery progression.

Do not automatically award Blood Tendrils mastery from evolved Centipede attacks.

Do not award multiple mastery credits for a single attack involving multiple appendages.

13. Centipede M5 — Complete Control
When Centipede reaches M5, permanently remove the insanity visual effects
associated with the transformation.

This represents complete mastery over Centipede.

Apply the visual exemption to all Centipede transformation variants.

[T08-P0448]
13.1 Remove Centipede-Specific Insanity Visuals
Disable:

- Screen distortion associated with insanity.
- Insanity overlays.
- Unwanted visual obstruction.
- Insanity-related color filtering.
- Insanity-related camera effects.

Inspect the existing implementation to identify all relevant visual components.

13.2 Preserve Transformation Appearance
Preserve:

- All Centipede appendages.
- All Blood Tendrils appendages.
- Organic material animation.
- Emissive internal currents.
- Attack trails.
- Transformation activation effects.
- Ordinary environmental distortion.

M5 does not introduce additional appendages, armor or body modifications.

The appearance remains identical to the M4 combined manifestation.

13.3 Gameplay
M5 does not automatically remove mechanical insanity effects unless explicitly
specified.

Do not disable unrelated shader effects or ordinary transformation cosmetics.

M5 should represent complete visual control without introducing another transformation.

14. Passive — Blood Regeneration

[T08-P0449]
Acquisition
Automatically unlock when any five active Blood abilities reach M3.

Do not count passive mastery toward this requirement.

Centipede Evolution does not count as an additional ability.

Functionality
Blood Regeneration grants passive health restoration using Minecraft's hunger and
exhaustion systems.

The passive must be independently masterable.

Recommended Mastery Scaling
                  Master                         Blood Vitality
                          Regeneration strength
                     y                               cost
                  M1     25% of Regeneration I  Normal
                  M2     50% of Regeneration I  Normal
                  M3     75% of Regeneration I  Normal
                         Equivalent to
                  M4                            Normal
                         Regeneration I
                         Equivalent to
                  M5                            Removed
                         Regeneration I

Regeneration I ordinarily restores one health point every 50 game ticks.

Recommended initial restoration intervals:

                            Master Interval per health
                               y            point
                            M1    200 ticks
                            M2    100 ticks
                            M3    Approximately 67 ticks
                            M4    50 ticks
                            M5    50 ticks

Use configurable intervals or an equivalent fractional regeneration accumulator.

[T08-P0450]
Hunger Integration
Passive regeneration consumes hunger through Minecraft's existing exhaustion system.

Recommended behavior:

- Only regenerate when the player has sufficient food.
- Apply exhaustion according to actual health restored.
- Stop passive regeneration when the food requirement is no longer satisfied.
- Do not consume hunger when the player is already at maximum health.
- Do not award mastery for attempted restoration that produces no effective
      healing.

Do not introduce a second hunger system.

Mastery Progression
Track effective health restored specifically by Blood Regeneration.

Award mastery based on actual restoration.

Do not count:

- Ordinary natural regeneration.
- Regeneration potions.
- Golden apples.
- Unrelated healing spells.
- Administrative healing.
- Attempted healing at maximum health.
- Duplicate healing events.

Use the existing passive mastery framework where possible.

M5 Reward
At M5:

- Remove Blood Vitality casting costs.
- Preserve ordinary magical energy costs.
- Preserve cooldowns.
- Preserve hunger consumption from passive regeneration.
- Preserve existing ability damage and duration rules.

[T08-P0451]
The player should no longer need to manage Blood Vitality when casting Blood abilities.

Passive Visual Feedback
Blood Regeneration should not create a permanent transformation or obstructive aura.

During effective restoration:

- Small crimson energy currents briefly move around the player.
- Subtle branching energy patterns appear and fade.
- A small concentrated pulse travels toward the torso.
- The effect dissipates quickly.

Keep the visual effect restrained during ordinary survival gameplay.

Do not generate permanent organic body coverings.

15. Mastery Architecture
Ordinary Blood Abilities
Preserve existing mastery objectives unless explicitly changed.

Blood Tendrils
Award mastery through successful M1 melee attacks while the independent Blood
Tendrils transformation is active.

Centipede
Award mastery through successful M1 melee attacks while Centipede or its evolution is
active.

Both forms share the original Centipede mastery progression.

Blood Regeneration

[T08-P0452]
Award mastery based on effective health restored by the passive.

Transformation Milestones
                Centipede
                                                 Reward
                 mastery
           M1                  Existing Centipede transformation
           M2                  Existing mastery benefits
           M3                  Existing mastery benefits
                               Centipede + Blood Tendrils combined
           M4
                               manifestation
           M5                  Removal of Centipede insanity visuals

Do not introduce separate mastery values for Centipede Evolution or Complete Control.

Mastery Validation
All mastery progression must be server-authoritative.

Prevent mastery credit from:

- Failed attacks.
- Invalid targets.
- Duplicate hit events.
- Cosmetic appendages.
- Secondary visual effects.
- Repeated transformation activation.
- Creative-mode testing unless explicitly enabled.
- Multiple appendages registering the same originating melee attack.

Use unique attack or cast identifiers to deduplicate mastery events.

16. Centipede Nest Progression
Preserve the existing Centipede Nest structure and encounter.

Update the acquisition requirement to Blood Tendrils M4.

[T08-P0453]
Encounter Integration
- Validate eligibility server-side.
- Display unmet requirements before starting the encounter.
- Preserve existing encounter ownership.
- Preserve existing retry and cleanup behavior.
- Prevent duplicate transformation rewards.
- Preserve existing legitimate Centipede unlocks.
- Award Centipede only after successful encounter completion.

Visual Environment
Where appropriate, enhance the existing Centipede Nest using:

- Dark organic formations.
- Segmented structures along walls.
- Crimson emissive seams.
- Large curved appendage-like decorations.
- Pulsating environmental material.
- Subtle atmospheric distortion.
- Concentrated crimson lighting around the encounter altar.

Do not unnecessarily replace the existing structure or world-generation configuration.

Do not require a second encounter for Centipede Evolution.

17. Procedural Appendage Renderer
Develop a reusable appendage renderer for Blood Tendrils and Centipede.

Centipede Evolution must reuse both renderers simultaneously.

17.1 Conceptual Components
- OrganicAppendageMesh.
- SegmentedAppendageMesh.
- AppendageSpline.
- AppendageAnimationController.

[T08-P0454]
- AppendageAttachmentController.
- BloodTransformationController.
- OrganicMaterial.
- ChitinMaterial.
- BloodMotionTrail.
- BloodTendrilsLayer.
- CentipedeAppendageLayer.

Adapt these names to the existing source architecture.

Do not implement an OrganicArmorLayer or other transformation-specific player armor
renderer.

17.2 Shared Transformation Controller
Support the following transformation states:

                                    Blood Tendrils           Centipede
                   State
                                      geometry               geometry
             Inactive           Disabled                 Disabled
             Blood Tendrils     Enabled                  Disabled
             Centipede          Disabled                 Enabled
             Centipede
                                Enabled                  Enabled
             Evolution

Complete Control should be represented as an insanity visual exemption rather than
another geometry state.

Conceptually:

- Blood Tendrils active: render Blood Tendrils only.
- Centipede active below M4: render Centipede only.
- Centipede active at M4 or higher: render both.
- Centipede active at M5: render both and suppress insanity visuals.

The server resolves the active transformation state.

The client reconstructs the appropriate appendage configuration.

17.3 Mesh Generation

[T08-P0455]
Generate appendage geometry along a series of interpolated control points.

Each cross-section should support:

- Variable radius.
- Variable orientation.
- Material coordinates.
- Surface normals.
- Segment-specific deformation.
- Tapering.
- Optional segmented exterior geometry for Centipede appendages.

Use a stable local reference frame along the spline to prevent unwanted mesh twisting.

Blood Tendrils Mesh

Use continuous curved tubular geometry.

Support smooth changes in radius and curvature.

Centipede Mesh

Use articulated segmented geometry following a continuous spline.

Each segment should maintain appropriate orientation and overlap with adjacent
segments.

Combined Manifestation

Render both existing mesh systems.

Do not create a third mesh system that duplicates their implementations.

17.4 Animation Blending
Support smooth transitions between:

- Idle.
- Movement.
- Airborne.
- Attack preparation.
- Attack execution.
- Attack recovery.

[T08-P0456]
- Transformation growth.
- Transformation retraction.

Avoid abrupt animation resets when the player changes movement state.

Each appendage should maintain its own animation state.

The combined manifestation should coordinate both systems through a shared
animation controller.

17.5 Player Attachment
Attach appendages to appropriate animated torso or lower-back anchor points.

Account for:

- Player rotation.
- Sneaking.
- Swimming.
- Sprinting.
- Jumping.
- Falling.
- First-person rendering.
- Third-person rendering.
- Standard player models.
- Slim player models.
- Equipped armor.
- Existing cosmetic layers.

Do not attach all appendages to a fixed world-space point behind the player.

Do not replace or hide the player's original body.

17.6 Rendering Performance
Use:

- Distance-based mesh resolution.
- Frustum culling.
- Configurable appendage subdivisions.
- Reusable mesh buffers where supported.
- Material batching.

[T08-P0457]
- Deterministic animation seeds.
- Partial-tick interpolation.
- Configurable cosmetic particle limits.

Centipede Evolution will render more geometry than either individual transformation.

Ensure that combining the two systems does not unnecessarily duplicate rendering
calculations.

18. Divergent Fist Visual Quality Standard
Inspect the existing Divergent Fist renderer and related material architecture before
implementing new Blood visuals.

Potential relevant components include:

- DivergentFistLayer.
- PortalMaterials.
- SpellMaterials.
- SpellSurfaces.
- SpellVisuals.
- Existing procedural mesh writers.
- Existing player rendering layers.
- Existing Centipede shaders.

Verify actual class names in the current source.

Blood effects should achieve equivalent visual sophistication through:

- Animated internal material layers.
- Organic three-dimensional geometry.
- Independently animated appendages.
- Continuous mesh deformation.
- Layered translucent and opaque surfaces.
- Emissive internal patterns.
- Apparent material depth.
- Dedicated attack animations.
- Dedicated transformation sequences.
- Localized distortion where supported.

[T08-P0458]
Do not merely recolor Divergent Fist's existing shader.

Blood requires its own material identity.

Technical Priorities
Prioritize:

   1. Recognizable three-dimensional geometry.
   2. Smooth procedural animation.
   3. Layered internal material depth.
   4. Correct player attachment.
   5. Distinct attack animations.
   6. Impact and dissipation geometry.
   7. Supplementary particles.
   8. Optional environmental distortion.

Do not substitute excessive particles for proper appendage geometry.

Do not introduce body armor as a method of increasing Centipede's visual complexity.

19. Centralized Casting Pipeline
Integrate Blood Vitality into the existing casting architecture.

Recommended sequence:

   1. Validate learned ability.
   2. Validate applicable prerequisites.
   3. Validate cooldown.
   4. Resolve mastery.
   5. Resolve active transformation state.
   6. Resolve Centipede evolution eligibility.
   7. Resolve Centipede insanity visual eligibility.
   8. Resolve Blood Regeneration mastery.
   9. Calculate Blood Vitality requirement.
   10.Apply M5 Blood Regeneration cost exemption if unlocked.
   11.Validate ordinary magical energy.
   12.Validate Blood Vitality availability.

[T08-P0459]
   13.Validate target and activation conditions.
   14.Commit successful activation.
   15.Consume Blood Vitality once.
   16.Consume ordinary magical energy.
   17.Apply cooldown.
   18.Execute the ability.
   19.Synchronize gameplay and visual state.
   20.Award qualifying mastery.

Do not consume resources before successful activation is confirmed.

Acquisition prerequisites should not unnecessarily invalidate legitimately learned
abilities during migration.

Cast Snapshot
Store relevant cast information:

- Ability ID.
- Mastery.
- Transformation state.
- Evolution state.
- Blood Tendrils rendering eligibility.
- Centipede rendering eligibility.
- Insanity visual eligibility.
- Blood Vitality cost.
- Resolved damage.
- Resolved duration.
- Ownership.
- Unique cast ID.
- Deterministic visual seed.

Existing effects should not unexpectedly change when the player unlocks a new
mastery rank during their duration.

Resolve the M4 combined manifestation on the next transformation activation.

M5 insanity visual removal may update immediately when the mastery milestone is
achieved.

Combined Transformation Validation

[T08-P0460]
Centipede Evolution must not execute two independent transformation casts.

Do not call Blood Tendrils as a separate paid activation when activating evolved
Centipede.

Instead, resolve the combined manifestation through the original Centipede activation
and enable both appendage systems.

20. Multiplayer Synchronization
Keep the following server-authoritative:

- Blood Vitality.
- Blood Regeneration.
- Hunger consumption.
- Transformation activation.
- Centipede evolution.
- Melee hit detection.
- Mastery progression.
- Insanity visual eligibility.

Synchronize sufficient information for clients to reconstruct organic animations.

Examples:

- Active form.
- Evolution state.
- Mastery rank.
- Blood Tendrils enabled state.
- Centipede enabled state.
- Insanity visual enabled state.
- Animation state.
- Attack animation identifier.
- Attack start tick.
- Appendage configuration.
- Deterministic visual seed.

Generate cosmetic spline movement client-side.

[T08-P0461]
Do not transmit every procedural mesh vertex every tick.

Gameplay hit detection must not depend on unsynchronized cosmetic appendage
movement.

Transformation Cleanup
Remove all associated appendage geometry and transformation effects when required
by existing rules, including:

- Transformation expiration.
- Manual deactivation.
- Player death.
- Logout.
- Dimension transitions where applicable.
- Administrative transformation removal.

Centipede Evolution must clean up both appendage systems together.

Do not leave orphaned render states or persistent independent Blood Tendrils after
Centipede ends.

21. Veil Codex Integration
Update the Blood Technique Path.

Display:

- Revised recipes.
- Blood mastery prerequisites.
- Blood Vitality casting requirements.
- Blood Regeneration acquisition.
- Blood Regeneration mastery progression.
- Hunger consumption.
- M5 casting cost exemption.
- Blood Tendrils melee mastery objective.
- Centipede Nest acquisition.
- Centipede melee mastery objective.
- Centipede M4 combined manifestation.

[T08-P0462]
- Centipede M5 insanity visual removal.

Remove outdated Water Tentacles prerequisites.

Centipede Codex Description
Centipede manifests large segmented organic appendages from the player's lower
back. Its appendages possess independent movement and specialized melee
animations.

Mastery is gained through successful transformed melee attacks.

Centipede M4 Description
Combined Manifestation: Manifest Blood Tendrils and Centipede simultaneously,
combining both existing appendage types into one transformation.

Centipede M5 Description
Complete Control: Permanently suppress Centipede's insanity visual effects while
retaining the combined manifestation.

Centipede Evolution and Complete Control should appear as milestones within
Centipede progression rather than unrelated spells.

Remove any outdated descriptions referring to Centipede armor, body plating or facial
coverings.

22. Persistence and Migration
Preserve:

- Existing Blood ability unlocks.
- Existing Blood mastery ranks.
- Existing mastery progress.
- Equipped Blood abilities.
- Existing Centipede unlocks.
- Existing encounter completion.

[T08-P0463]
- Existing legitimate progression.

Persist newly introduced:

- Blood Vitality.
- Blood Regeneration unlock.
- Blood Regeneration mastery.
- Effective restoration progress.

Resolve Centipede evolution and visual control eligibility from existing Centipede
mastery.

If eligibility flags are required by the existing architecture, keep them consistent with
mastery.

Existing players with Centipede M4 or higher should automatically receive the combined
manifestation.

Existing players with Centipede M5 should automatically receive insanity visual
removal.

Do not reset existing mastery because mastery objectives have changed.

If an earlier implementation introduced Centipede body armor, remove its rendering and
associated obsolete configuration without affecting unrelated player armor systems.

23. Configuration
Make new balancing parameters configurable.

Include:

- Blood Vitality capacity.
- Blood Vitality recovery behavior.
- Tier-based Blood Vitality costs.
- Blood Regeneration intervals.
- Hunger and exhaustion requirements.
- Regeneration mastery thresholds.

[T08-P0464]
- Blood Tendrils appendage configuration.
- Centipede appendage configuration.
- Combined manifestation attachment offsets.
- Appendage animation speeds.
- Organic mesh resolution.
- Centipede segment subdivisions.
- Material animation intensity.
- Cosmetic particle limits.
- Distortion intensity.

Preserve existing gameplay values where no replacement has been specified.

Preserve existing appendage counts and dimensions by default.

Do not automatically introduce Centipede Evolution damage, resistance or reach
multipliers.

Do not include configuration for transformation-specific body armor.

> Manual acceptance/report section relocated to `manual/08-blood.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

25. Implementation Order
   1. Audit existing Blood abilities and Centipede.
   2. Identify existing Blood Tendrils and Centipede appendage configurations.
   3. Update acquisition recipes.
   4. Remove Water Tentacles prerequisites.
   5. Implement centralized Blood Vitality requirements.
   6. Implement Blood Regeneration.
   7. Integrate hunger and exhaustion.

[T08-P0468]
   8. Update Blood Tendrils mastery.
   9. Update Centipede mastery.
   10.Update Centipede Nest eligibility.
   11.Implement Centipede M4 evolution eligibility.
   12.Implement Centipede M5 visual control.
   13.Develop the shared Blood material.
   14.Develop or improve procedural Blood Tendrils rendering.
   15.Develop or improve segmented Centipede rendering.
   16.Implement shared appendage attachment handling.
   17.Implement the combined transformation controller.
   18.Implement coordinated combined M1 animations.
   19.Overhaul ordinary Blood ability visuals.
   20.Complete Blood Tendrils activation and deactivation visuals.
   21.Complete Centipede activation and deactivation visuals.
   22.Complete combined manifestation activation and deactivation visuals.
   23.Update the Veil Codex.
   24.Complete migration.
   25.Test multiplayer synchronization.
   26.Compile and perform regression testing.

Do not implement animated organic player armor layers.

Compile after major implementation stages to identify regressions early.

26. Final Implementation Directive
Implement Blood as a cohesive organic manipulation discipline.

Its progression should move from basic organic weapons into advanced Blood
projection, independently controlled appendages, regeneration and complete Centipede
mastery.

The defining visual characteristic of Blood should be its sophisticated procedural
organic geometry and independently animated appendages.

The transformation progression is definitive:

Blood Tendrils

[T08-P0469]
The existing smooth, flexible organic appendages.

Centipede

The existing large segmented Centipede appendages.

No transformation-generated player armor or body modifications.

Centipede M4 — Combined Manifestation

The existing Centipede appendages and existing Blood Tendrils manifested
simultaneously.

No additional armor, appendage types or unrelated cosmetic features.

Centipede M5 — Complete Control

The same combined manifestation with Centipede insanity visuals permanently
disabled.

Do not introduce another transformation at M5.

Do not create a dedicated Blood ultimate unless separately requested.

Prioritize visual sophistication, organic animation, resource consistency, meaningful
melee mastery and integration with vanilla Minecraft survival.

After implementation, compile the project and report:

- Implemented features.
- Modified classes.
- Updated recipes.
- Resource architecture.
- Regeneration behavior.
- Mastery changes.
- Existing appendage configurations.
- Centipede rendering behavior.
- Combined manifestation behavior.
- Confirmation that no player armor is generated.
- Insanity visual changes.
- Rendering architecture.
- Multiplayer synchronization.
- Migration results.

[T08-P0470]
- Testing results.
- Remaining limitations.
- Deviations from this specification.

Do not claim implementation or testing success without performing the corresponding
work.
