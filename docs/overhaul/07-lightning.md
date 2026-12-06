# Tab 07 — Lightning — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/07-lightning.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/07-lightning.md` to locate feature sections without rereading completed work.

**Applicable production profiles:** `blueprints/07-lightning.md` (targeted original entity/form/VFX excerpts; read the relevant feature only). Shared renderer/AI details are indexed in `REFERENCE_MAP.md`.

**Manual testing:** `manual/07-lightning.md` (source acceptance conditions remain binding; user performs in-game checks).

Use Technique Fragment and Veil Matrix terminology without changing stable IDs. Preserve only actual existing internal energy mechanics; do not introduce a universal energy system or HUD.

---

[T07-P0366]
   Veilbound — Lightning Discipline
    Overhaul
   1. Objective
Overhaul the Lightning discipline into a cohesive progression system focused on:

- High-speed combat.
- Electrical manipulation.
- Consecutive ability usage.
- Static Charge accumulation.
- Enhanced ability variants.
- Shock application.
- Melee and ranged combat integration.
- Atmospheric lightning manipulation.
- Thunder Ascension.

Remove the existing Electrical Charge resource system entirely.

Replace it with Static Charge, a passive mechanic that rewards consecutive Lightning ability
usage rather than restricting casting.

   2. Remove Electrical Charge
Remove the existing Electrical Charge system, including:

- Electrical Charge capacity.
- Electrical Charge generation.
- Electrical Charge consumption.
- Electrical Charge decay.
- Electrical Charge regeneration.
- Electrical Charge casting requirements.
- Electrical Charge HUD elements.
- Electrical Charge action bar messages.
- Obsolete configuration values.
- Obsolete networking packets.

[T07-P0367]
- Outdated Veil Codex descriptions.

Lightning abilities should continue using ordinary magical energy and cooldowns.

Do not introduce another consumable resource to replace Electrical Charge.

Static Charge is an enhancement mechanic, not a casting requirement.

   3. New Ore — Thunder Stone
Introduce Thunder Stone as a naturally generated Overworld ore.

   World Generation
Thunder Stone should generate exclusively in mountain biomes.

Use a configurable biome tag for eligible mountain biomes.

Recommended eligible environments:

- Jagged Peaks.
- Frozen Peaks.
- Stony Peaks.
- Windswept Hills.
- Windswept Gravelly Hills.
- Other compatible mountainous biomes.

Thunder Stone should not generate in ordinary plains, oceans, deserts, the Nether or the End.

   Recommended Initial Generation Values
                                Property                Value

                            Dimension           Overworld

                            Minimum Y           80

[T07-P0368]
                             Maximum Y           256

                             Vein size           2–5

                             Generation
                                                 6 per eligible chunk
                                attempts

                             Required tool       Iron pickaxe or better

                             Fortune             Supported

                                                 Drops Thunder
                             Silk Touch
                                                    Stone ore

Make generation values configurable.

   Material Drops
Thunder Stone is the ore block.

Thunder Gems are the crafting material obtained by mining Thunder Stone.

Use Thunder Gems consistently in Lightning crafting recipes.

   Ore Appearance
Thunder Stone should resemble ordinary stone containing irregular blue-white crystalline
electrical formations.

Visual characteristics:

- Dark blue crystalline regions.
- Thin branching white patterns.
- Small cyan highlights.
- Subtle emissive crystal surfaces where supported.
- Occasional restrained electrical particles.

[T07-P0369]
The ore should remain recognizable as a Minecraft ore rather than appearing as a solid glowing
magical block.

   Thunder Gem Appearance
Thunder Gems should have:

- A sharp crystalline silhouette.
- Deep blue exterior surfaces.
- A bright cyan-white interior.
- Thin branching electrical patterns.
- Subtle animated highlights where supported.

   4. Lightning Ability Progression
Implement the following progression path.

           Ability            Recipe or acquisition                   Prerequisites

        Lightning
                        2 Thunder Gems                         None
            Bolt

        Chain
                        2 Thunder Gems + 3 Chains              Lightning Bolt M2
           Lightning

        Lightning
                        2 Leather + 2 Lightning Bolt Scrolls   Chain Lightning M2
            Fist

        Lightning
                        Automatic unlock                       Lightning Fist M3
            Cloak

                        Storm Shard + 2 Wind Gems + 2          Lightning Fist M3 + Lightning
        Chidori
                           Thunder Gems                            Bolt M3

[T07-P0370]
       Kirin             Thunder Summit Trial                 Chidori M3

       Raigo             Automatic unlock                     Kirin M3

       Thunder
          Ascensio       Automatic unlock                     Lightning Fist M5 + Kirin M3
          n

       Static                                                 Any four active Lightning
                         Automatic passive unlock
          Charge                                                 abilities M2

Preserve existing ability tiers where applicable.

Recommended tiers for new abilities:

                                                          T
                                              Ability

                                            Lightning
                                                          D
                                                Bolt

                                            Chain
                                               Lightnin   C
                                               g

                                            Lightning
                                                          C
                                                Fist

                                            Lightning
                                                          B
                                                Cloak

Remove Raigo from Thunder Summit rewards.

Remove Thunder Ascension's existing crafting recipe.

[T07-P0371]
Do not create duplicate acquisition paths for automatically unlocked abilities.

   5. Passive — Static Charge
   5.1 Acquisition
Automatically unlock Static Charge when any four active Lightning abilities reach M2.

Do not count passive mastery or transformation milestones toward this requirement.

Static Charge does not require an independent mastery progression.

   5.2 Charge Capacity
Store Static Charge as an integer player value.

- Minimum: 0.
- Maximum: 5.
- Ordinary Lightning ability activation: +1 charge.
- Lightning ability activation during Thunder Ascension: +2 charges.

Static Charge does not naturally decay.

Static Charge does not prevent ability usage when empty.

   5.3 Enhanced Cast Mechanic
When a successful Lightning ability activation brings Static Charge to five, execute the
enhanced version of that ability.

After successfully executing the enhanced ability, reset Static Charge to zero.

The ability that generates the fifth charge receives the enhancement.

Do not enhance the following ability instead.

   Ordinary Casting Example

[T07-P0372]
                                  Cha
                           Ca
                                     r      Resu
                                     g         lt
                                     e

                           Fir
                                            Norm
                                  1/5
                                               al

                           Se
                                            Norm
                                  2/5
                                               al

                           Thi
                                            Norm
                                  3/5
                                               al

                           Fo
                                            Norm
                                  4/5
                                               al

                                            Enha
                                  5/5          n
                           Fift
                                        →      c
                                        0      e
                                               d

Thunder Ascension Example

                    Cha
               Ca
                       r
                                            Result
                       g
                       e

[T07-P0373]
                          Fir
                                 2/5       Awakened

                          Se

                                 4/5       Awakened

                          Thi    5/5
                                           Awakened + Static Charge
                                       →
                                             enhanced
                                       0

Discard charge overflow after a successful discharge.

Do not generate multiple enhanced casts from one activation.

   5.4 Charge Generation Rules
Generate Static Charge from successful active Lightning ability activations.

Do not generate charge from:

- Failed casts.
- Individual projectiles.
- Individual chained targets.
- Secondary lightning strikes.
- Shock damage ticks.
- Cosmetic lightning.
- Passive effects.
- Transformation maintenance.
- Repeated damage from persistent abilities.

Thunder Ascension activation itself should not generate Static Charge.

   5.5 Abilities Without Enhanced Variants
Lightning Cloak does not possess a Static Charge-enhanced variant.

[T07-P0374]
Lightning Cloak may generate Static Charge, but it must not consume a completed charge
cycle.

If Lightning Cloak brings Static Charge to five, retain the completed charge until the next eligible
Lightning ability is successfully activated.

   5.6 Lightning Fist Integration
Lightning Fist possesses its own charge-generating melee mechanic.

Each successful transformed M1 attack generates one charge.

When the fifth charge is reached through a Lightning Fist melee attack, strike the resolved
target with magical lightning.

Before unlocking the Static Charge passive, Lightning Fist uses a local five-hit counter.

After unlocking Static Charge, Lightning Fist uses the shared Static Charge counter instead.

Do not maintain two independently charging counters after the passive is unlocked.

Lightning Fist melee attacks generate one charge even during Thunder Ascension.

Thunder Ascension's two-charge generation applies to ability activations, not individual melee
attacks.

   5.7 Visual Charge Feedback
Communicate charge accumulation through electrical cosmetics.

          Static
           Charg                                   Visual intensity
              e

      0               No persistent charge effects

      1               Occasional small electrical arcs

      2               More frequent electrical arcs

[T07-P0375]
         3             Visible electrical currents around the hands

         4             Stronger electrical activity around the arms

                       Concentrated blue-white electrical formation indicating a prepared
         5
                          discharge

When Static Charge discharges:

- Electrical currents converge toward the casting origin.
- A brief blue-white pulse appears.
- The enhanced ability formation becomes visible.
- Persistent charge cosmetics return to their zero-charge state.

Do not use the old Electrical Charge capacity bar.

    6. Lightning Visual Architecture
Develop a reusable procedural rendering architecture for Lightning abilities.

Lightning should not resemble ordinary Minecraft lightning bolts repeatedly spawned around the
player.

Its visual identity should be:

- Fast.
- Sharp.
- Branching.
- Directional.
- Highly energetic.
- Three-dimensional.
- Responsive to player movement.
- Visually concentrated around electrical sources.

    6.1 Color Palette
Use:

[T07-P0376]
- White electrical cores.
- Pale cyan intermediate layers.
- Saturated blue outer layers.
- Deep blue atmospheric highlights.
- Occasional violet-blue secondary filaments.

Avoid using a single uniform blue color across every ability.

   6.2 Layered Electrical Material
Use the existing Divergent Fist material architecture as a technical reference.

Develop a dedicated electrical material supporting:

- Animated internal electrical currents.
- Directional texture movement.
- Multiple emissive layers.
- Procedural branching patterns.
- View-dependent apparent depth.
- Variable electrical intensity.
- Animated surface distortion.
- Rapid but controlled brightness variation.

Lightning should have a bright central core surrounded by thinner secondary electrical filaments.

Do not make the entire effect uniformly emissive.

   6.3 Procedural Lightning Geometry
Generate lightning using actual procedural meshes.

Each lightning formation should support:

- A primary electrical path.
- Multiple secondary branches.
- Tapered branch endpoints.
- Variable thickness.
- Animated curvature.
- Independent branch lifetimes.
- Directional energy flow.
- Layered emissive surfaces.

Use camera-independent three-dimensional geometry for major lightning formations.

Thin ribbons may supplement smaller electrical filaments.

[T07-P0377]
Avoid using disconnected particles to define the primary shape.

   6.4 Animation Principles
Lightning geometry should continuously evolve without becoming visually incoherent.

Use deterministic procedural seeds and smoothly interpolated control points.

Individual branches may rapidly appear and disappear, but the primary electrical silhouette
should remain readable.

Avoid excessive full-screen flashes or rapid high-contrast strobing.

   7. Lightning Bolt
   7.1 Acquisition
Craft using two Thunder Gems.

No mastery prerequisites.

   7.2 Functionality
Lightning Bolt is the foundational Lightning projectile.

The player releases a fast electrical projectile in the targeted direction.

Preserve consistent projectile collision and ordinary magical energy consumption.

   7.3 Normal Formation
Electrical currents gather around the casting hand.

Several thin blue-white branches converge into a compact electrical core.

The core briefly contracts before being released.

   7.4 Projectile Geometry

[T07-P0378]
Construct the projectile using:

- A concentrated white-blue core.
- An elongated electrical body.
- Branching arcs extending from the core.
- A tapered electrical trail.
- Animated internal currents.
- A thin translucent outer electrical layer.

The projectile should resemble a concentrated electrical discharge rather than a blue fireball.

Its shape should stretch in the direction of travel.

   7.5 Movement Animation
During travel:

- Electrical branches continuously change orientation.
- The central core remains concentrated.
- Secondary filaments trail backward.
- Internal energy travels toward the projectile's leading edge.
- Small electrical fragments dissipate behind the projectile.

   7.6 Normal Impact
On collision:

- The electrical core rapidly expands.
- Several branches spread across the impact region.
- A small blue-white pressure ring appears.
- Remaining electrical geometry dissipates.

   7.7 Static Charge Variant
The enhanced Lightning Bolt becomes substantially larger.

Recommended initial size multiplier: 2x.

Upon impact:

- Generate a magical lightning strike at the collision location.
- Expand the electrical impact formation.
- Produce additional branching ground-level electrical currents.

[T07-P0379]
The secondary lightning strike must not generate additional Static Charge or Storm Shards.

    7.8 Thunder Ascension Variant
Fire three electrical projectiles.

Use:

- One central projectile.
- Two slightly angled secondary projectiles.
- Independent electrical trails.
- Coordinated formation and release animations.

All three projectiles share the original cast ID.

Consume resources and apply cooldown only once.

Recommended balancing: distribute the resolved cast damage across the projectiles rather than
automatically tripling total damage.

    7.9 Combined Enhanced Variant
When Thunder Ascension and Static Charge enhancement are both active:

- Fire three enhanced electrical projectiles.
- Apply the enhanced projectile size.
- Generate magical lightning at their valid impact locations.
- Prevent overlapping secondary effects from repeatedly damaging the same target
         without configured limits.

    8. Chain Lightning
    8.1 Acquisition
Require Lightning Bolt M2.

Craft using:

- Two Thunder Gems.
- Three Chains.

[T07-P0380]
    8.2 Functionality
Release a Lightning Bolt that transfers electrical energy between nearby hostile entities.

The initial projectile resolves its first target.

Subsequent electrical connections originate from previously affected targets.

Use server-authoritative target selection.

Prevent the same entity from being repeatedly selected within one chain unless explicitly
configured.

    8.3 Formation
Electrical currents gather around the casting hand.

Multiple small branches converge into a concentrated electrical projectile.

The formation should visually resemble Lightning Bolt while possessing more pronounced
branching.

    8.4 Chaining Geometry
Each connection between entities should use a procedural electrical mesh.

Include:

- A bright central electrical path.
- Irregular branching filaments.
- Multiple animated electrical layers.
- Tapered secondary branches.
- Localized electrical pulses at both endpoints.

The connection should follow the actual positions of the affected entities.

    8.5 Chaining Animation
When the initial projectile connects:

    1. Electrical energy concentrates around the first target.
    2. A new electrical branch extends toward the next target.
    3. The connection briefly intensifies.
    4. Electrical energy continues to subsequent targets.

[T07-P0381]
   5. Earlier connections gradually dissipate.

Do not render every connection as a permanent straight line.

   8.6 Static Charge Variant
Increase chaining distance.

Each affected target receives an additional magical lightning strike.

The electrical connections become thicker and develop additional secondary branches.

   8.7 Thunder Ascension Variant
Increase:

- Maximum target count.
- Maximum chaining distance.
- Electrical connection thickness.
- Secondary branching complexity.

   8.8 Combined Enhanced Variant
Apply both enhancements:

- Increased target count.
- Increased chaining distance.
- Magical lightning strikes on affected targets.
- More complex electrical connections.

   8.9 Recommended Initial Balancing
                                                                    Chain
                                                  Maximum
                              Variant                                distanc
                                                    targets
                                                                        e

                          Normal              3                  5 blocks

                          Static Charge       3                  7 blocks

[T07-P0382]
                        Thunder
                                             5                 7 blocks
                           Ascension

                        Combined             7                 9 blocks

Make these values configurable.

Do not generate Static Charge for each chained target.

   9. Lightning Fist
   9.1 Acquisition
Require Chain Lightning M2.

Craft using:

- Two Leather.
- Two Lightning Bolt Scrolls.

   9.2 Functionality
Lightning Fist is a sustained melee enhancement.

While active, the player's fists become surrounded by concentrated electrical currents.

Each successful M1 melee attack:

- Applies the existing or configured Shock effect.
- Generates one Static Charge or local Lightning Fist charge.
- Advances Lightning Fist mastery.

When the fifth charge is reached through a successful punch, strike the target with magical
lightning.

   9.3 Transformation Appearance
Preserve the player's original appearance.

[T07-P0383]
Generate electrical formations around both hands and forearms.

Visual components:

- Concentrated white-blue electrical cores around the fists.
- Thin branching currents around the forearms.
- Rotating electrical filaments.
- Small detached electrical wisps.
- Directional electrical trails during attacks.
- Increasing intensity as charge accumulates.

Do not create physical gauntlets or armor.

   9.4 Divergent Fist Rendering Reference
Lightning Fist should directly reference the technical approach used by Divergent Fist.

Inspect the existing implementation for:

- Player limb attachment.
- Procedural wrapping geometry.
- Layered internal materials.
- First-person rendering.
- Third-person rendering.
- Animated outer surfaces.
- Detached energy filaments.
- Impact geometry.

Adapt the architecture to electrical energy rather than merely recoloring Divergent Fist.

   9.5 Fist Geometry
Each fist should contain multiple independently animated electrical layers.

   Inner Layer

A concentrated white-blue electrical formation closely surrounding the hand.

   Intermediate Layer

Several rotating electrical currents following the shape of the hand and forearm.

   Outer Layer

[T07-P0384]
Thin branching electrical filaments that extend outward and reconnect with the primary
formation.

The geometry should follow the animated player limbs.

   9.6 Charge Progression Visuals
                       Ch
                            a
                            r             Lightning Fist appearance
                            g
                            e

                       1        Small electrical arcs around the hands

                       2        Additional rotating currents

                       3        Electrical branches extend along the forearms

                       4        Dense electrical formation around both fists

                                Concentrated discharge at the next qualifying
                       5
                                   impact

After discharge, return to the appropriate zero-charge visual state.

   9.7 Melee Impact
Each successful M1 attack produces:

- A directional electrical impact.
- Short branching electrical filaments.
- A compact expanding pressure ring.
- A brief electrical connection between the fist and impact location.

On the fifth charge:

- Generate a larger electrical impact.
- Strike the target with magical lightning.

[T07-P0385]
- Reset the charge counter.

   9.8 Thunder Ascension Variant
While Thunder Ascension is active:

- Increase electrical formation complexity.
- Extend electrical currents farther along the forearms.
- Increase impact geometry size.
- Improve Shock application.
- Generate more substantial directional attack trails.

Individual successful M1 attacks still generate one charge.

Do not double melee charge generation.

   9.9 Mastery
Lightning Fist mastery is gained through successful landed M1 attacks while active.

Do not award mastery simply for activation or maintenance.

Do not award additional mastery from the fifth-charge lightning strike.

Use unique melee attack identifiers to prevent duplicate credit.

   10. Lightning Cloak
   10.1 Acquisition
Automatically unlock at Lightning Fist M3.

No crafting recipe.

   10.2 Functionality
Use Fire's Speed Demon as the gameplay reference.

Lightning Cloak provides:

[T07-P0386]
- Increased movement speed.
- Continuous electrical cosmetics.
- Shock application through the corresponding contact or proximity mechanics.
- Movement-dependent electrical trails.

Replace Speed Demon's fire-related effects with Lightning and Shock effects.

Do not copy Fire-specific resource mechanics.

   10.3 Activation
Electrical currents converge around the player's feet.

The currents rapidly travel upward along the player's limbs.

Thin electrical formations spread around the body.

A compact electrical pressure ring expands outward.

   10.4 Active Appearance
The player remains visually unchanged beneath the electrical effects.

Generate:

- Thin electrical currents around the legs.
- Smaller electrical arcs around the arms.
- Occasional currents across the torso.
- Blue-white electrical trails.
- Small electrical discharges near the feet.

Lightning Cloak should appear lightweight and aerodynamic.

It must remain visually distinct from Thunder Ascension.

   10.5 Movement Animation
While moving:

- Electrical trails become longer.
- Branching arcs follow the player's movement direction.
- Small electrical discharges appear along the movement path.
- Footstep effects become more pronounced at higher speeds.

[T07-P0387]
While stationary:

- Movement trails disappear.
- Small electrical currents continue surrounding the player.

   10.6 Static Charge Interaction
Lightning Cloak has no enhanced variant.

It may generate charge on successful activation.

It must not consume a completed five-charge cycle.

Persistent Shock applications do not generate charges.

   10.7 Thunder Ascension Variant
Increase the existing Lightning Cloak movement speed bonus.

Enhance movement visuals with:

- Longer continuous electrical trails.
- More complex electrical branches.
- Larger movement-dependent pressure rings.
- Electrical afterimages.
- Faster internal electrical animation.

Do not introduce additional resource costs for the awakened visual variant.

   11. Chidori
   11.1 Acquisition
Require:

- Lightning Fist M3.
- Lightning Bolt M3.

Craft using:

- Storm Shard.

[T07-P0388]
- Two Wind Gems.
- Two Thunder Gems.

    11.2 Functionality
Preserve existing Chidori gameplay mechanics.

Chidori represents a concentrated electrical formation designed for close-range offensive use.

    11.3 Formation Animation
Electrical currents gather along the casting forearm.

Several branching currents travel toward the hand.

The currents converge into a dense electrical sphere.

The sphere continuously emits short electrical branches.

As the formation stabilizes, its internal electrical activity accelerates.

    11.4 Chidori Geometry
Construct the formation using:

- A dense white electrical core.
- A rotating cyan intermediate layer.
- A turbulent blue electrical exterior.
- Multiple independently animated branching currents.
- Thin electrical filaments extending along the forearm.
- Detached electrical wisps.

The formation should possess actual three-dimensional volume.

Avoid representing Chidori as a simple glowing sphere with particles.

    11.5 Movement Animation
While Chidori is active:

- The formation remains attached to the animated casting hand.
- Electrical branches respond to movement.
- The outer layer stretches backward during rapid movement.

[T07-P0389]
- Electrical trails follow the casting arm.
- Internal currents remain concentrated toward the hand.

   11.6 Impact Animation
At the resolved impact:

   1. The electrical core rapidly compresses.
   2. Branching currents expand outward.
   3. A directional electrical pressure ring appears.
   4. Electrical filaments briefly spread across the impact region.
   5. Remaining electrical geometry dissipates.

   11.7 Static Charge Variant
Increase Chidori's size and damage.

Recommended initial values:

- Formation size: 1.5x.
- Damage: +50%.

Increase electrical branch density and impact complexity.

   11.8 Thunder Ascension Variant
Expand the electrical formation from the hand across the entire casting arm.

Visual components:

- Concentrated electrical core around the hand.
- Rotating electrical currents around the forearm.
- Branching electrical currents extending toward the shoulder.
- Thick directional electrical trails.
- Increased internal material intensity.

The arm should remain visible beneath the electrical formation.

Do not generate physical armor.

   11.9 Combined Enhanced Variant
Apply the Static Charge size and damage enhancement to the Thunder Ascension formation.

[T07-P0390]
The result should be a larger, denser full-arm electrical manifestation with a more substantial
impact.

Use one cast, one resource cost and one cooldown.

   12. Kirin
   12.1 Acquisition
Require Chidori M3.

Complete the existing Thunder Summit Trial.

Preserve existing trial ownership, eligibility validation and reward behavior.

   12.2 Functionality
Preserve existing Kirin gameplay mechanics.

Kirin represents advanced atmospheric lightning manipulation.

   12.3 Atmospheric Formation
Kirin should possess a recognizable atmospheric silhouette rather than appearing as an
ordinary vertical lightning strike.

   Phase I — Atmospheric Concentration

Electrical currents begin gathering above the resolved target area.

Thin branching formations appear throughout the affected atmospheric region.

   Phase II — Manifestation

The currents converge into a large electrical formation.

Use an elongated dragon-like silhouette consistent with Kirin's existing visual identity.

The formation should consist entirely of electrical geometry.

[T07-P0391]
Do not use a solid creature model.

   Phase III — Descent

The atmospheric formation rapidly descends toward the resolved impact location.

Its central electrical path remains concentrated while secondary branches extend outward.

   Phase IV — Impact

The formation converges at the impact point.

Multiple electrical branches spread outward.

A large electrical pressure ring expands across the affected region.

Residual electrical filaments gradually dissipate.

   12.4 Static Charge Variant
Increase the size of Kirin's atmospheric formation.

Recommended initial size multiplier: 2x.

Increase:

- Main electrical path thickness.
- Atmospheric branch coverage.
- Impact geometry size.
- Secondary electrical filament density.

Apply gameplay size changes consistently with the resolved affected area.

   12.5 Thunder Ascension Variant
Create a substantially larger atmospheric lightning formation.

Include:

- A massive central electrical structure.
- Multiple independently animated branching strikes.
- Several secondary atmospheric electrical paths.
- Layered white-blue internal materials.
- Large expanding impact rings.
- Residual electrical currents across the affected area.

[T07-P0392]
The primary formation must remain visually recognizable as Kirin.

   12.6 Combined Enhanced Variant
Apply the Static Charge size enhancement to the awakened Kirin formation.

The result should be one of Lightning's largest atmospheric manifestations.

Prevent secondary branches from generating additional charges or uncontrolled environmental
effects.

   13. Raigo
   13.1 Acquisition
Automatically unlock at Kirin M3.

Remove Raigo from Thunder Summit Trial rewards.

Do not require another trial or crafting recipe.

Preserve existing legitimate Raigo unlocks.

   13.2 Functionality
Preserve existing Raigo gameplay mechanics.

Raigo represents the concentration of atmospheric electrical energy into an enormous spherical
formation.

   13.3 Phase I — Atmospheric Gathering
Electrical currents converge toward a central atmospheric point.

Multiple thin electrical branches travel inward.

A concentrated blue-white core gradually develops.

   13.4 Phase II — Sphere Formation

[T07-P0393]
The central formation expands into a large electrical sphere.

Construct the sphere using several independent layers.

   Inner Core

- Dense white-blue electrical energy.
- Rapidly animated internal currents.
- High emissive intensity.

   Intermediate Layer

- Rotating blue electrical currents.
- Branching electrical patterns.
- Independently animated internal material layers.

   Outer Layer

- Dark blue atmospheric material.
- Irregular electrical filaments.
- Curved translucent electrical surfaces.
- Subtle distortion where supported.

The sphere should possess recognizable three-dimensional depth.

   13.5 Phase III — Release
The electrical sphere moves or resolves according to existing Raigo mechanics.

During movement:

- Internal currents accelerate.
- Outer electrical filaments stretch backward.
- Atmospheric branches reconnect with the sphere.
- Electrical pressure rings periodically expand from its surface.

   13.6 Phase IV — Impact
The sphere compresses before releasing its electrical energy.

Generate:

- A large expanding electrical formation.
- Multiple branching currents.

[T07-P0394]
- Concentric spherical pressure waves.
- Residual atmospheric electrical filaments.

Match the visual size to the resolved gameplay area.

   13.7 Static Charge Variant
Reduce Raigo's startup or charge duration.

Recommended initial modifier: 50% shorter startup.

The electrical gathering and sphere formation animations should accelerate proportionally.

Do not remove necessary gameplay telegraphing entirely.

Preserve the existing damage and size unless separately modified.

   13.8 Thunder Ascension Variant
Create a larger and denser electrical sphere.

Add:

- Multiple rotating electrical current layers.
- More pronounced internal material depth.
- Larger branching atmospheric connections.
- A brighter concentrated core.
- Additional curved electrical surface geometry.
- More substantial spherical impact rings.

   13.9 Combined Enhanced Variant
Use the larger Thunder Ascension sphere with the reduced Static Charge startup duration.

The formation should rapidly accumulate atmospheric electricity while retaining readable
formation and release phases.

   14. Awakening — Thunder Ascension

[T07-P0395]
   14.1 Acquisition
Automatically unlock when the player reaches:

- Lightning Fist M5.
- Kirin M3.

Remove Thunder Ascension's crafting recipe.

Do not require Raigo mastery.

Preserve existing legitimate Thunder Ascension unlocks.

   14.2 Core Functionality
Thunder Ascension enhances Lightning abilities and accelerates Static Charge accumulation.

While active:

- Successful Lightning ability activations generate two Static Charges instead of one.
- Lightning Fist M1 attacks continue generating one charge.
- Lightning abilities use their awakened variants.
- Static Charge-enhanced variants remain available.
- Existing Thunder Ascension gameplay modifiers remain active.

Do not introduce a separate Electrical Charge resource.

Preserve existing transformation duration, energy requirements and cooldown unless explicitly
changed.

   14.3 Transformation Appearance
Thunder Ascension should preserve the player's original appearance.

The transformation surrounds the player with a complex, continuously animated electrical
manifestation.

Visual components:

- Continuous blue-white lightning surrounding the entire body.
- Bright white glowing eyes.
- Electrical markings across the arms and torso.
- Thin rotating electrical rings around the wrists.
- Lightning trails following movement.
- Periodic atmospheric electrical flashes.

[T07-P0396]
- Subtle electrical distortion around the player's silhouette.
- Increased electrical intensity as Static Charge accumulates.

Do not generate physical armor or replace the player's model.

   14.4 Electrical Body Currents
Generate independent electrical currents around:

- Left arm.
- Right arm.
- Left leg.
- Right leg.
- Torso.
- Shoulders.

Each region should possess its own procedural electrical paths.

Currents should follow the animated player model.

Electrical connections may occasionally travel between different body regions.

Do not render the entire transformation as a single cylindrical aura.

   14.5 Electrical Markings
Create thin branching electrical patterns following the player's animated arms and torso.

The markings should:

- Appear emissive.
- Pulse with electrical energy.
- Change intensity during ability activation.
- Become brighter as Static Charge accumulates.

Use localized overlays or attached geometry without replacing the original player skin.

   14.6 Wrist Rings
Generate thin rotating electrical rings around both wrists.

Each ring consists of:

- A primary curved electrical path.

[T07-P0397]
- Smaller branching currents.
- Independently animated material layers.
- Intermittent electrical connections to the forearm.

The rings must follow animated wrist positions.

They should accelerate or intensify during Lightning ability activation.

   14.7 Eye Effects
Render concentrated white emissive eye highlights.

Preserve the original player face.

Avoid large obstructive eye beams or unrelated facial geometry.

   14.8 Atmospheric Electrical Effects
Occasionally generate small atmospheric electrical connections around the player.

These should:

- Remain primarily cosmetic.
- Use controlled brightness.
- Dissipate rapidly.
- Respond to Static Charge intensity.
- Avoid uncontrolled environmental lightning.

Do not repeatedly trigger vanilla lightning entities.

   14.9 Movement Appearance
While running:

- Electrical trails follow the limbs.
- Secondary branches stretch backward.
- Small electrical pressure rings appear near the feet.
- Electrical intensity increases with movement speed.

While airborne:

- Electrical currents extend around the legs and torso.
- Trails follow the direction of movement.
- Secondary atmospheric connections become more pronounced.

[T07-P0398]
While stationary:

- Movement trails shorten.
- Body currents continue circulating.
- Wrist rings remain active.

   14.10 Static Charge Appearance
Thunder Ascension's visual intensity should directly respond to the synchronized Static Charge
counter.

                           Static
                            Charg                  Appearance
                               e

                                      Stable blue-white electrical
                       0
                                         manifestation

                       1              Additional small electrical branches

                       2              Increased wrist-ring intensity

                                      More pronounced arm and torso
                       3
                                         currents

                       4              Dense branching electrical formation

                                      Concentrated electrical discharge
                       5
                                         readiness

Interpolate intensity changes smoothly.

Do not abruptly replace the entire aura when charge changes.

   14.11 Activation Animation
   Phase I — Electrical Concentration

[T07-P0399]
Small electrical currents appear around the player's feet and hands.

Atmospheric electrical filaments converge toward the player.

   Phase II — Atmospheric Connection

A large magical electrical formation briefly connects with the player.

Electrical currents travel across the body.

This effect is cosmetic and must not damage the player or environment.

   Phase III — Manifestation

Independent electrical formations develop around the limbs and torso.

Electrical markings become visible.

Wrist rings form and begin rotating.

The eyes become luminous.

   Phase IV — Stabilization

A spherical electrical pressure wave expands outward.

The electrical formations settle into their active animation states.

Thunder Ascension becomes active.

Match the animation to the existing transformation startup duration.

   14.12 Deactivation Animation
Electrical currents gradually contract toward the body.

Wrist rings fragment into thin electrical filaments.

Eye highlights fade.

Electrical markings lose their emissive intensity.

Remaining atmospheric currents dissipate.

Restore ordinary player rendering without leaving persistent transformation effects.

[T07-P0400]
   15. Thunder Ascension Ability
    Enhancements
               Ability                          Awakened enhancement

            Lightning
                               Fires three electrical projectiles
                Bolt

            Chain
               Lightnin        Increased target count and chaining distance
               g

            Lightning
                               Larger electrical impacts and improved Shock application
                Fist

            Lightning
                               Increased movement speed and continuous electrical trails
                Cloak

                               Larger electrical formation surrounding the entire casting
            Chidori
                                  arm

                               Massive atmospheric formation with multiple branching
            Kirin
                                 strikes

                               Larger, denser electrical sphere with rotating electrical
            Raigo
                                  currents

All awakened variants share their original:

- Ability IDs.
- Mastery progression.
- Cooldowns.
- Casting handlers.

[T07-P0401]
- Acquisition requirements.

Do not create separately learned awakened abilities.

   16. Ability Variant Architecture
Each eligible Lightning ability supports four possible casting profiles.

                                             Thunder               Static Charge
                      Profile
                                             Ascension              enhancement

                 Normal                No                    No

                 Enhanced              No                    Yes

                 Awakened              Yes                   No

                 Awakened
                                       Yes                   Yes
                   Enhanced

Lightning Cloak supports only normal and awakened profiles.

Lightning Fist uses the corresponding transformation and melee-discharge states.

Resolve the casting profile before spawning projectiles, electrical geometry or persistent effects.

   Modifier Order
   1. Resolve the existing base ability values.
   2. Apply ordinary mastery modifiers.
   3. Resolve Thunder Ascension state.
   4. Apply Thunder Ascension-specific ability enhancements.
   5. Resolve Static Charge generation.
   6. Determine whether the cast triggers a discharge.
   7. Apply Static Charge-specific enhancements.
   8. Store the resolved cast values.

[T07-P0402]
   9. Execute the selected variant.

Do not repeatedly apply the same enhancement in secondary handlers.

Do not allow awakened and enhanced variants to independently consume magical energy or
trigger cooldowns.

   17. Shock and Magical Lightning
Reuse the existing Shock status system wherever possible.

Do not introduce duplicate electrical status effects with identical functionality.

   Shock Integration
Lightning Fist and Lightning Cloak should use the shared Shock implementation.

Thunder Ascension may improve Shock application through configured duration, strength or
application behavior.

Do not silently replace existing Shock balancing.

   Magical Lightning
All ability-generated lightning strikes must use controlled magical lightning effects.

They must not:

- Generate Storm Shards.
- Start uncontrolled environmental fires.
- Create unintended vanilla mob conversions.
- Trigger unrelated natural lightning rewards.
- Recursively generate Static Charge.
- Award duplicate mastery.
- Damage unintended targets through uncontrolled vanilla lightning behavior.

Respect existing PvP rules, friendly-fire rules, ownership and protection systems.

Use the mod's existing magical damage architecture.

[T07-P0403]
   18. Mastery Architecture
Preserve existing mastery objectives unless explicitly changed.

   Lightning Bolt
Use the existing projectile mastery framework or qualifying successful projectile hits.

   Chain Lightning
Award mastery through qualifying successful casts.

Do not award unrestricted mastery for every chained target.

   Lightning Fist
Award mastery through successful landed M1 attacks while Lightning Fist is active.

   Lightning Cloak
Use the existing sustained movement or qualifying Shock application mastery framework.

   Chidori
Preserve existing mastery objectives.

   Kirin
Preserve existing mastery objectives.

   Raigo
Preserve existing mastery objectives.

   Thunder Ascension
Preserve existing transformation mastery objectives.

[T07-P0404]
   Static Charge
Static Charge does not possess independent mastery.

Its effectiveness is determined by successful Lightning ability usage and Thunder Ascension.

   Mastery Validation
Prevent mastery credit from:

- Failed casts.
- Invalid targets.
- Cosmetic effects.
- Duplicate hit events.
- Secondary magical lightning strikes.
- Individual visual branches.
- Repeated transformation activation.
- Recursive Shock effects.

Use unique cast and melee attack identifiers.

   19. Thunder Summit Trial
Preserve the existing Thunder Summit structure and encounter.

   Updated Eligibility
Require Chidori M3.

   Updated Rewards
Award Kirin upon successful encounter completion.

Remove Raigo from the reward pool.

Raigo becomes an automatic Kirin M3 mastery reward.

   Encounter Validation

[T07-P0405]
- Validate eligibility server-side.
- Display unmet requirements.
- Preserve existing encounter ownership.
- Preserve existing retry behavior.
- Prevent duplicate rewards.
- Preserve existing legitimate completion data.
- Preserve existing world generation.

Do not require players to repeat the trial if they already legitimately unlocked Kirin.

   Visual Environment
Where appropriate, enhance the existing Thunder Summit using:

- Electrical currents around the encounter altar.
- Blue-white crystalline formations.
- Atmospheric electrical filaments.
- Rotating electrical rings.
- Restrained magical lightning effects.

Do not unnecessarily replace the existing structure.

   20. Procedural Electrical Renderer
Develop reusable rendering components for Lightning abilities.

Conceptual components:

- LightningArcMesh.
- LightningBranchMesh.
- LightningSpline.
- ElectricalMaterial.
- ElectricalAuraLayer.
- LightningFistLayer.
- LightningTrailRenderer.
- ElectricalSphereMesh.
- AtmosphericLightningRenderer.
- ElectricalPressureRing.
- LightningAnimationController.
- ThunderAscensionLayer.

[T07-P0406]
Adapt these names to the existing source architecture.

   20.1 Electrical Path Generation
Represent major electrical formations using procedural control points.

Each path should support:

- Start position.
- End position.
- Intermediate control points.
- Variable thickness.
- Branching probability.
- Branch depth.
- Animation phase.
- Material coordinates.
- Deterministic random seed.

Use a stable primary path with animated secondary branches.

Do not regenerate the entire electrical silhouette randomly every frame.

   20.2 Electrical Branches
Generate secondary branches from selected points along the primary electrical path.

Branches should:

- Taper toward their endpoints.
- Possess independent animation phases.
- Vary in length.
- Gradually appear and disappear.
- Remain visually connected to the primary formation.

Limit recursive branch depth for performance.

   20.3 Electrical Sphere Rendering
Use reusable spherical meshes for Chidori and Raigo.

Support:

- Multiple independently rotating layers.
- Animated internal electrical materials.

[T07-P0407]
- Variable radius.
- Surface deformation.
- Procedural external branches.
- Emissive core geometry.
- Configurable mesh resolution.

Chidori should remain compact and concentrated.

Raigo should appear atmospheric and substantially larger.

   20.4 Player Attachment
Attach electrical formations to animated player model transformations.

Account for:

- Player rotation.
- Sprinting.
- Sneaking.
- Swimming.
- Jumping.
- Falling.
- First-person rendering.
- Third-person rendering.
- Standard player models.
- Slim player models.
- Equipped armor.
- Held items.

Lightning Fist and Chidori must follow the correct animated casting limb.

Thunder Ascension's body currents and wrist rings must follow the corresponding body regions.

   20.5 Rendering Performance
Use:

- Distance-based mesh resolution.
- Configurable branch counts.
- Configurable branch recursion limits.
- Frustum culling.
- Reusable mesh buffers where supported.
- Material batching.
- Partial-tick interpolation.

[T07-P0408]
- Deterministic visual seeds.
- Configurable particle limits.

Avoid allocating unnecessary temporary mesh objects every frame.

    21. Divergent Fist Visual Quality
     Standard
Inspect the existing Divergent Fist implementation before developing Lightning visuals.

Potential relevant components include:

- DivergentFistLayer.
- PortalMaterials.
- SpellMaterials.
- SpellSurfaces.
- SpellVisuals.
- Existing procedural mesh writers.
- Existing player rendering layers.
- Existing material shaders.

Verify actual class names and rendering architecture in the current source.

Lightning should achieve equivalent visual sophistication through:

- Actual three-dimensional geometry.
- Animated internal material layers.
- View-dependent apparent depth.
- Independently animated electrical currents.
- Procedural branching.
- Correct player limb attachment.
- Layered emissive surfaces.
- Dedicated formation animations.
- Dedicated impact animations.
- Controlled atmospheric distortion.

Do not merely recolor Divergent Fist's existing material.

Develop a distinct electrical visual identity.

[T07-P0409]
    Technical Priorities
Prioritize:

    1. Recognizable electrical geometry.
    2. Procedural branching.
    3. Smooth animation.
    4. Layered material depth.
    5. Correct player attachment.
    6. Directional movement.
    7. Impact geometry.
    8. Supplementary particles.
    9. Optional environmental distortion.

If the existing shader architecture only provides apparent internal parallax, do not describe it as
actual scene refraction.

Implement true environmental distortion only where the rendering pipeline supports it.

    22. Centralized Casting Pipeline
Integrate Static Charge into the existing Lightning casting architecture.

Recommended sequence:

    1. Validate learned ability.
    2. Validate cooldown.
    3. Validate ordinary magical energy.
    4. Validate target and activation conditions.
    5. Resolve ability mastery.
    6. Resolve Thunder Ascension state.
    7. Resolve Static Charge passive eligibility.
    8. Determine charge generation amount.
    9. Calculate prospective Static Charge.
    10.Determine whether the ability supports a discharge.
    11.Resolve the appropriate casting profile.
    12.Calculate final gameplay values.
    13.Validate successful activation.
    14.Commit the cast.
    15.Consume ordinary magical energy.
    16.Apply cooldown.

[T07-P0410]
   17.Commit Static Charge generation or discharge.
   18.Execute the resolved ability variant.
   19.Synchronize gameplay and visual state.
   20.Award qualifying mastery.

Failed casts must not generate or consume Static Charge.

   Cast Snapshot
Store relevant cast information:

- Ability ID.
- Mastery.
- Thunder Ascension state.
- Static Charge before activation.
- Static Charge generation amount.
- Enhanced cast eligibility.
- Resolved casting profile.
- Resolved damage.
- Resolved size.
- Resolved startup duration.
- Resolved projectile count.
- Resolved chaining parameters.
- Ownership.
- Unique cast ID.
- Deterministic visual seed.

Secondary effects must inherit their originating cast's resolved values.

Do not recalculate enhancement eligibility for individual projectiles or chained targets.

   23. Multiplayer Synchronization
Keep the following server-authoritative:

- Static Charge.
- Static Charge generation.
- Static Charge discharge.
- Lightning Fist melee charge generation.
- Thunder Ascension activation.
- Ability variant selection.

[T07-P0411]
- Projectile collision.
- Chain Lightning target selection.
- Shock application.
- Magical lightning damage.
- Mastery progression.

Synchronize sufficient information for clients to reconstruct electrical visuals.

Examples:

- Active ability.
- Active transformation.
- Static Charge level.
- Enhanced cast state.
- Awakened cast state.
- Casting origin.
- Resolved target position.
- Chained entity identifiers.
- Animation start tick.
- Resolved effect size.
- Deterministic visual seed.

Generate cosmetic electrical geometry client-side.

Do not transmit every procedural electrical vertex every tick.

Gameplay collision must not depend on unsynchronized cosmetic electrical branches.

   24. Veil Codex Integration
Update the Lightning Technique Path.

Display:

- Thunder Stone acquisition.
- Thunder Gem acquisition.
- Revised Lightning recipes.
- Lightning mastery prerequisites.
- Static Charge passive acquisition.
- Static Charge generation rules.
- Five-charge discharge behavior.
- Lightning Fist melee mastery.

[T07-P0412]
- Enhanced ability descriptions.
- Thunder Summit acquisition.
- Raigo automatic acquisition.
- Thunder Ascension automatic acquisition.
- Thunder Ascension ability enhancements.
- Thunder Ascension's two-charge generation mechanic.

Remove outdated Electrical Charge descriptions.

   Static Charge Description
Successful Lightning ability activations accumulate Static Charge. Reaching five charges
enhances the current eligible ability and releases the accumulated electricity.

Thunder Ascension increases charge generation to two per successful Lightning ability
activation.

   Lightning Fist Description
Surround the player's fists with concentrated electrical currents. Successful melee attacks
generate Static Charge and advance mastery. Reaching the fifth charge through a melee attack
strikes the target with magical lightning.

   Thunder Ascension Description
Manifest a powerful electrical transformation that enhances Lightning abilities and accelerates
Static Charge generation.

Do not display enhanced variants as separately learnable abilities.

   25. Persistence and Migration
Preserve:

- Existing Lightning ability unlocks.
- Existing Lightning mastery ranks.
- Existing mastery progress.
- Equipped Lightning abilities.
- Existing Thunder Summit completion.
- Existing Kirin unlocks.

[T07-P0413]
- Existing Raigo unlocks.
- Existing Thunder Ascension unlocks.
- Existing legitimate progression.

Persist newly introduced:

- Static Charge passive eligibility.
- Static Charge counter.
- Lightning Fist local counter where applicable.

Resolve automatic unlocks from existing mastery.

Existing players with four Lightning abilities at M2 should automatically receive Static Charge.

Existing players with Kirin M3 should automatically receive Raigo.

Existing players with Lightning Fist M5 and Kirin M3 should automatically receive Thunder
Ascension.

Remove obsolete Electrical Charge data safely.

Do not convert old Electrical Charge values directly into Static Charge.

Initialize newly introduced Static Charge counters at zero.

   26. Configuration
Make new balancing parameters configurable.

Include:

- Thunder Stone biome tags.
- Thunder Stone generation heights.
- Thunder Stone vein size.
- Thunder Stone generation frequency.
- Thunder Gem drops.
- Static Charge capacity.
- Ordinary charge generation.
- Thunder Ascension charge generation.
- Lightning Fist melee charge generation.
- Lightning Bolt projectile size.

[T07-P0414]
- Lightning Bolt enhanced size multiplier.
- Lightning Bolt awakened projectile count.
- Chain Lightning target count.
- Chain Lightning chaining distance.
- Lightning Fist Shock application.
- Lightning Cloak movement speed.
- Chidori enhanced size.
- Chidori enhanced damage.
- Kirin enhanced size.
- Raigo enhanced startup duration.
- Thunder Ascension ability modifiers.
- Electrical branch count.
- Electrical branch recursion limits.
- Electrical mesh resolution.
- Material animation intensity.
- Cosmetic particle limits.
- Atmospheric distortion intensity.

Preserve existing gameplay values where no replacement has been specified.

> Manual acceptance/report section relocated to `manual/07-lightning.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

    28. Implementation Order
    1. Audit existing Lightning abilities and Electrical Charge.
    2. Remove the old Electrical Charge system.
    3. Implement Thunder Stone ore and Thunder Gems.
    4. Implement mountain biome world generation.
    5. Implement Lightning Bolt.
    6. Implement Chain Lightning.
    7. Implement Lightning Fist.
    8. Implement Lightning Cloak.
    9. Update Lightning progression requirements.
    10.Implement Static Charge.
    11.Integrate Lightning Fist melee charge generation.
    12.Implement centralized ability variant resolution.
    13.Implement Static Charge-enhanced variants.
    14.Update Thunder Summit rewards.
    15.Implement Raigo automatic acquisition.
    16.Implement Thunder Ascension automatic acquisition.
    17.Implement Thunder Ascension charge generation.
    18.Implement awakened ability variants.
    19.Develop shared electrical materials.
    20.Develop procedural electrical path geometry.

[T07-P0418]
   21.Develop procedural electrical branching.
   22.Complete Lightning Bolt visuals.
   23.Complete Chain Lightning visuals.
   24.Complete Lightning Fist visuals.
   25.Complete Lightning Cloak visuals.
   26.Overhaul Chidori visuals.
   27.Overhaul Kirin visuals.
   28.Overhaul Raigo visuals.
   29.Complete Thunder Ascension rendering.
   30.Implement multiplayer synchronization.
   31.Update the Veil Codex.
   32.Complete persistence and migration.
   33.Compile and perform regression testing.

   29. Final Implementation Directive
Implement Lightning as a cohesive high-speed electrical manipulation discipline.

The discipline should progress from basic electrical projectiles into chained electrical attacks,
enhanced melee combat, high-speed movement, concentrated electrical formations and
advanced atmospheric manipulation.

Static Charge should reward consecutive ability usage without restricting ordinary casting.

Thunder Ascension should accelerate the Static Charge cycle and provide distinct
enhancements to every active Lightning ability.

The defining visual characteristics of Lightning should be:

- Sophisticated procedural electrical geometry.
- Independently animated branching currents.
- Concentrated white-blue electrical cores.
- Layered internal material depth.
- Fast directional movement.
- Animated player limb attachment.
- Large atmospheric lightning formations.
- Visually distinct enhanced and awakened variants.

Do not reintroduce Electrical Charge as a consumable resource.

[T07-P0419]
Do not create a dedicated Lightning ultimate unless separately requested.

After implementation, compile the project and report:

- Implemented features.
- Modified classes.
- Removed Electrical Charge components.
- Thunder Stone generation configuration.
- Updated recipes.
- Static Charge architecture.
- Lightning Fist melee behavior.
- Enhanced ability variants.
- Thunder Ascension variants.
- Rendering architecture.
- Thunder Summit reward changes.
- Automatic unlock behavior.
- Multiplayer synchronization.
- Migration results.
- Testing results.
- Remaining limitations.
- Deviations from this specification.

Do not claim implementation or testing success without performing the corresponding work.
