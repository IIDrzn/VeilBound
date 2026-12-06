# Tab 09 — Curse — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/09-curse.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/09-curse.md` to locate feature sections without rereading completed work.
**Approved amendment — T09-AM01:** Both closed-domain capstones (Infinite Void and Shrine) are mandatory Phase 09 features. Read the complete amendment appended below; it supersedes conflicting base text, legacy blueprints and old roster limits. Its gameplay, balance defaults and production VFX are included here in full; no separate read of the authoritative file is required unless clarification is needed. AGENTS.md controls targeted checks, user acceptance and automatic advancement. Shrine does not restore Shrine Manifestation.
**Applicable production profiles:** `blueprints/09-curse.md` (targeted original entity/form/VFX excerpts; read the relevant feature only). Shared renderer/AI details are indexed in `REFERENCE_MAP.md`.

**Manual testing:** `manual/09-curse.md` (source acceptance conditions remain binding; user performs in-game checks).

**Binding override:** COMPLETELY REMOVE Steal globally; do not preserve/reclassify it under another discipline. Original §2.4 and later preservation language are superseded. Preserve unrelated medallions.

Use Technique Fragment and Veil Matrix terminology without changing stable IDs. Preserve only actual existing internal energy mechanics; do not introduce a universal energy system or HUD.

---

[T09-P0471]
Veilbound — Curse Discipline Overhaul
1. Objective
Overhaul the Curse discipline into a cohesive progression system focused on:

- Cursed Energy manipulation.
- Reinforced melee attacks.
- Black Flash probability and mastery.
- Advanced cursed techniques.
- Reverse Cursed Technique.
- Limitless manipulation.
- Sukuna curse-dependent progression.
- High-quality procedural cursed energy visuals.

Unlike the elemental disciplines, Curse should not introduce a dedicated consumable resource.

Continue using the existing magical energy and cooldown systems.

Preserve legitimate player progression and existing ability IDs wherever possible.

2. Removed and Reclassified Abilities
2.1 Remove Enlightenment
Remove Enlightenment as an obtainable and selectable ability.

Remove its:

- Crafting recipe.
- Scroll acquisition.
- Spell selection entry.
- Progression requirements.
- Transformation activation.
- Dedicated gameplay modifiers.
- Veil Codex entry.

[T09-P0472]
- Obsolete networking and rendering components.

Preserve shared components used by other abilities.

2.2 Remove Shrine Manifestation
Remove Shrine Manifestation as an independent transformation.

Remove its:

- Crafting recipe.
- Acquisition requirements.
- Spell selection entry.
- Transformation activation.
- Transformation-specific modifiers.
- Progression tree entry.
- Dedicated transformation visuals.

Do not remove Sukuna's curse or its existing possession mechanics.

Cleave, Dismantle and Fuga remain available through the revised Sukuna progression system.

2.3 Remove Black Flash as an Active Ability
Black Flash should no longer be a manually activated spell.

Remove its:

- Crafting recipe.
- Scroll acquisition.
- Spell selection entry.
- Manual activation handler.
- Independent mastery progression.
- Technique Path entry as an active ability.

Preserve its existing damage effect, impact geometry, animation, sound and visual assets for
use by the Cursed Energy passive.

2.4 Reclassify Steal
Remove Steal from the Curse discipline.

Preserve Steal itself, including its existing:

[T09-P0473]
- Ability ID.
- Gameplay functionality.
- Acquisition method.
- Mastery progression.
- Cooldown.
- Energy requirements.
- Visual effects.
- Existing player unlocks.

Steal must not count toward Curse mastery requirements.

Remove Curse-specific prerequisites from Steal where applicable.

Do not delete Steal or introduce a replacement ability.

Keep Steal under its appropriate non-Curse classification. If no appropriate classification exists,
report the classification decision before restructuring unrelated disciplines.

3. Curse Progression Overview
Implement the following progression path.

          Ability                      Acquisition                        Prerequisites
                      Blood Gem + Spirit Gem + Wither
   Cursed Energy                                                 None
                      Skeleton Skull
   Divergent Fist     Blood Gem + Fire Gem + Amethyst Shard Cursed Energy
                      Darkness Gem + Ender Pearl + Amethyst
   Boogie Woogie                                                 Cursed Energy
                      Shard
   Reverse Cursed     Bone Meal + Amethyst Shard + Darkness Any one active Curse ability
   Technique          Gem + Regeneration Potion                  M3
                      2 Darkness Gems + Wind Gem + Echo          Any one active Curse ability
   Infinity
                      Shard                                      M3
                      Infinity Scroll + Darkness Gem + Wind
   Lapse Blue                                                    Infinity M2
                      Gem
                                                                 Blue M2 + Reverse Cursed
   Reversal Red       Automatic unlock
                                                                 Technique M3
   Hollow Purple      Blue Scroll + Red Scroll + Infinity Scroll Blue M4 + Red M4
   Cleave             Automatic curse-dependent unlock           Sukuna curse for 5 minutes
   Dismantle          Automatic curse-dependent unlock           Sukuna curse for 2 hours
   Fuga               Automatic curse-dependent unlock           Sukuna curse for 10 hours

[T09-P0474]
Preserve existing ability tiers unless explicitly changed.

Cursed Energy is a passive and does not count toward active Curse mastery requirements.

Steal does not count toward Curse progression.

Shrine techniques should remain part of the Curse discipline but possess their own curse-
dependent acquisition conditions.

4. Foundational Passive — Cursed Energy
4.1 Acquisition
Craft the Cursed Energy unlock using:

- Blood Gem.
- Spirit Gem.
- Wither Skeleton Skull.

Cursed Energy is a permanently learned passive.

It should not require placement in an active spell slot.

Learning Cursed Energy grants access to the ordinary Curse discipline.

4.2 Functionality
Cursed Energy reinforces the player's ordinary melee attacks with cursed energy.

Reinforcement does not provide a constant melee damage bonus.

Its primary gameplay benefit is enabling the possibility of Black Flash during successful
qualifying melee attacks.

Do not introduce:

- A separate Cursed Energy capacity.
- A Cursed Energy regeneration system.
- A Cursed Energy HUD.
- Passive energy consumption.
- A permanent ordinary melee damage multiplier.

[T09-P0475]
Continue using the existing magical energy system for active Curse techniques.

4.3 Discipline Access
Cursed Energy is the foundational prerequisite for ordinary Curse techniques.

Divergent Fist and Boogie Woogie directly require Cursed Energy.

Advanced techniques inherit this requirement through their progression paths.

Sukuna curse-dependent acquisition should remain independent so that the existing curse
system can function without requiring the ordinary Cursed Energy crafting path.

Administrative unlock commands may bypass acquisition restrictions for testing.

5. Black Flash Passive Mechanic
5.1 Functionality
Once Cursed Energy is learned, every successful qualifying melee attack has a chance to
trigger Black Flash.

Black Flash probability is determined by Cursed Energy mastery.

Roll the probability exactly once per qualifying originating melee attack.

Do not roll separately for each damage event generated by the attack.

5.2 Mastery Progression
                                                     Successful Black Flashes
             Mastery Black Flash probability
                                                              required
             M1        1 in 500                  4 to reach M2
             M2        1 in 300                  10 to reach M3
             M3        1 in 200                  10 to reach M4
             M4        1 in 100                  10 to reach M5
             M5        1 in 50                   50 to complete M5

The probability increases as the player becomes more proficient with Cursed Energy.

[T09-P0476]
Track actual successful Black Flash activations rather than ordinary melee attack counts.

5.3 Cumulative Progression
If the existing mastery architecture uses cumulative counters, use the following thresholds.

                                               Total successful Black
                               Milestone
                                                       Flashes
                            M1            0
                            M2            4
                            M3            14
                            M4            24
                            M5            34
                            M5 completion 84

M5 completion does not introduce an M6 mastery rank.

Do not introduce another transformation or additional reward for M5 completion unless
separately requested.

The 1-in-50 probability remains active after completion.

5.4 Qualifying Melee Attacks
A qualifying attack must:

- Originate from the player.
- Successfully affect a valid target.
- Be classified as a direct melee attack.
- Respect existing PvP and friendly-fire rules.
- Possess a unique originating attack identifier.

Do not roll Black Flash for:

- Missed attacks.
- Attacks against invalid targets.
- Environmental damage.
- Damage-over-time effects.
- Projectile damage.
- Secondary spell impacts.
- Reflected damage.
- Cosmetic effects.
- Black Flash damage itself.

[T09-P0477]
- Duplicate damage events.

Divergent Fist's delayed secondary impact must not receive an independent Black Flash roll.

The original qualifying melee hit may trigger Black Flash.

5.5 Black Flash Execution
When a Black Flash roll succeeds:

   1. Resolve the original melee attack.
   2. Activate the existing Black Flash gameplay effect.
   3. Execute the Black Flash impact animation.
   4. Apply the existing Black Flash damage behavior.
   5. Synchronize the impact with nearby clients.
   6. Increment the Cursed Energy mastery counter once.
   7. Evaluate mastery advancement.
   8. Update the player's Veil Codex progression.

Preserve the existing Black Flash damage values where possible.

Do not automatically apply a new damage multiplier without reviewing the current
implementation.

5.6 Mastery Transition
Determine the Black Flash probability using the mastery rank that existed when the originating
attack was resolved.

If the resulting Black Flash advances mastery, use the new probability beginning with the next
qualifying attack.

Do not reroll the current attack using the newly unlocked probability.

5.7 Persistence
Persist:

- Cursed Energy learned state.
- Cursed Energy mastery rank.
- Total successful Black Flash count.
- Progress toward the next mastery milestone.
- M5 completion state.

[T09-P0478]
All progression must be server-authoritative.

6. Cursed Energy Visual Architecture
Cursed Energy should possess a distinct visual identity from elemental magic.

Its appearance should communicate unstable, concentrated supernatural energy rather than
ordinary fire or electricity.

6.1 Color Palette
Use:

- Near-black internal regions.
- Deep navy and indigo.
- Saturated blue cursed energy.
- Pale cyan highlights.
- Thin violet secondary filaments.

Black Flash introduces a distinct black-and-crimson impact palette.

Limitless techniques should retain their individual blue, red and purple identities.

6.2 Layered Material
Inspect the existing Divergent Fist material architecture.

Develop or reuse a cursed energy material supporting:

- Independently animated internal texture layers.
- View-dependent apparent material depth.
- Dark internal regions.
- Directional energy circulation.
- Irregular emissive boundaries.
- Procedural surface deformation.
- Detached energy wisps.
- Variable material intensity.

Avoid using uniform transparent blue textures.

Cursed Energy should appear to possess depth beneath its exterior surface.

[T09-P0479]
6.3 Passive Reinforcement Visuals
Ordinary Cursed Energy reinforcement should remain visually restrained.

Do not surround the player with a permanent aura.

During a qualifying melee attack:

- Thin cursed energy currents gather around the attacking hand.
- A small procedural energy formation follows the animated fist.
- Internal energy briefly accelerates during the attack.
- The formation dissipates shortly after impact.

The passive visual must remain distinguishable from the larger sustained Divergent Fist
manifestation.

7. Black Flash Visuals
Black Flash should remain one of the most visually recognizable melee effects in the Curse
discipline.

Preserve the existing Black Flash renderer where appropriate and improve it only if necessary.

7.1 Impact Formation
At the resolved melee impact location, generate:

- A concentrated near-black central formation.
- Sharp crimson electrical fractures.
- Irregular branching energy paths.
- A compact expanding pressure formation.
- Thin detached black-and-red energy fragments.

The black regions must remain visually dark.

Do not render the entire effect using additive blending, which would eliminate the intended dark
material appearance.

7.2 Spatial Distortion
Where supported by the existing rendering pipeline:

[T09-P0480]
- Briefly distort the region immediately surrounding the impact.
- Generate curved fracture-like geometry.
- Create apparent depth within the dark central formation.
- Allow crimson energy to travel through the fracture paths.

Distinguish material parallax from actual scene refraction.

Do not claim true environmental distortion unless the renderer implements it.

7.3 Animation
Phase I — Contact

The original melee attack connects.

A concentrated dark point briefly appears at the impact location.

Phase II — Black Flash

Crimson fractures rapidly extend outward from the dark core.

Several branching black-and-red formations develop around the impact.

Phase III — Expansion

A short directional pressure wave expands outward.

The fracture geometry stretches and separates.

Phase IV — Dissipation

The remaining crimson filaments fade.

Dark geometry contracts and disappears.

The effect should feel sudden and exceptionally powerful without relying on full-screen strobing.

7.4 Sound
Reuse the existing Black Flash sound if available.

The sound should communicate a concentrated supernatural impact rather than an ordinary
explosion.

[T09-P0481]
Do not repeatedly play the sound for secondary visual branches.

8. Divergent Fist
8.1 Acquisition
Require Cursed Energy.

Craft using:

- Blood Gem.
- Fire Gem.
- Amethyst Shard.

8.2 Functionality
Preserve the existing Divergent Fist gameplay behavior.

Divergent Fist should retain its delayed secondary cursed energy impact.

Do not merge Divergent Fist and Black Flash into the same mechanic.

Divergent Fist is a deliberately activated technique.

Black Flash is a probability-based passive event.

Both may occur during the same qualifying originating melee attack, subject to existing combat
rules.

8.3 Visual Preservation
Divergent Fist is the technical benchmark for the Curse discipline.

Preserve its existing:

- Procedural wrapping geometry.
- Animated fist and forearm attachment.
- Layered cursed energy material.
- Internal parallax.
- Dark internal surfaces.

[T09-P0482]
- Emissive exterior boundaries.
- Detached energy wisps.
- First-person rendering.
- Third-person rendering.
- Secondary impact effects.

Do not replace the existing high-quality renderer with ordinary particles.

8.4 Combat Animation
Maintain the distinction between the two impact stages.

Initial Impact

The ordinary melee attack connects.

The cursed energy formation follows the animated fist.

Delayed Impact

The secondary cursed energy formation resolves at the appropriate location.

Generate the existing expanding impact geometry and internal energy discharge.

The delayed impact must not trigger another Black Flash probability roll.

9. Boogie Woogie
9.1 Acquisition
Require Cursed Energy.

Craft using:

- Darkness Gem.
- Ender Pearl.
- Amethyst Shard.

9.2 Functionality

[T09-P0483]
Preserve existing Boogie Woogie target selection and position-swapping behavior.

Validate both destination positions before committing the swap.

Respect existing collision, protection and teleportation rules.

9.3 Activation Visuals
Cursed energy briefly gathers around both hands.

Thin curved energy ribbons converge toward the center of the activation.

Generate a compact pressure pulse when the technique resolves.

9.4 Spatial Swap Visuals
At both resolved locations:

- Generate a short-lived curved spatial formation.
- Leave a brief pose-matched afterimage where supported.
- Contract cursed energy toward the departing entity.
- Expand a corresponding energy formation at the destination.
- Dissipate the remaining spatial filaments.

Both effects should resolve simultaneously.

Avoid introducing a lengthy portal animation that delays the existing gameplay behavior.

9.5 Rendering Identity
Boogie Woogie should appear precise and instantaneous.

Its visual complexity should come from synchronized spatial effects rather than large explosions.

10. Reverse Cursed Technique
10.1 Acquisition
Require any one active Curse ability at M3.

[T09-P0484]
Craft using:

- Bone Meal.
- Amethyst Shard.
- Darkness Gem.
- Regeneration Potion.

Do not count Cursed Energy mastery toward the prerequisite.

10.2 Functionality
Preserve existing Reverse Cursed Technique healing behavior.

Reverse Cursed Technique represents the controlled conversion of cursed energy into
restorative energy.

Do not introduce a second regeneration resource.

10.3 Visual Identity
Use a lighter material palette than ordinary cursed energy.

Recommended colors:

- Pale cyan.
- White.
- Soft blue.
- Subtle lavender.

The effect should appear controlled, concentrated and stable.

10.4 Formation
Several narrow cursed energy currents converge around the player.

The dark internal regions gradually transition into pale restorative energy.

Small luminous formations travel toward the torso.

10.5 Restoration Animation
During effective restoration:

[T09-P0485]
- Thin energy currents circulate around the affected entity.
- Small restorative pulses travel across the body.
- A soft luminous formation appears near the torso.
- Remaining energy gradually dissipates.

Avoid replacing the player's skin or generating persistent body armor.

Preserve existing healing amount, energy consumption and cooldown.

11. Infinity
11.1 Acquisition
Require any one active Curse ability at M3.

Craft using:

- Two Darkness Gems.
- Wind Gem.
- Echo Shard.

Cursed Energy mastery does not satisfy the active ability requirement.

11.2 Functionality
Preserve existing Infinity gameplay behavior.

Infinity represents the manipulation of the space immediately surrounding the player.

Do not introduce additional defensive mechanics without reviewing the existing implementation.

11.3 Idle Appearance
Infinity should remain nearly invisible when not interacting with an incoming effect.

Generate:

- Extremely subtle translucent spatial curvature.
- Thin intermittent blue spatial filaments.
- Localized apparent depth.

[T09-P0486]
- Restrained silhouette distortion where supported.

Do not surround the player with a permanent opaque sphere.

11.4 Defensive Interaction
When Infinity intercepts an eligible attack:

   1. Resolve the actual interception position.
   2. Generate a localized curved spatial surface.
   3. Produce concentric distortion ripples.
   4. Concentrate thin blue-white filaments around the interception point.
   5. Gradually dissipate the spatial deformation.

The effect should appear as space being compressed or stretched rather than a conventional
physical shield.

11.5 Geometry
Use localized curved surface meshes positioned around the actual interception point.

Support:

- Variable curvature.
- Animated surface deformation.
- Concentric ripple propagation.
- Layered transparency.
- Apparent spatial depth.
- View-dependent material effects.

Only render the relevant section of Infinity during ordinary interception events.

12. Cursed Technique Lapse — Blue
12.1 Acquisition
Require Infinity M2.

Craft using:

[T09-P0487]
- Infinity Scroll.
- Darkness Gem.
- Wind Gem.

12.2 Functionality
Preserve existing Blue attraction and spatial manipulation mechanics.

Blue should visually represent space converging toward a concentrated point.

12.3 Formation
Thin blue spatial currents converge toward the resolved origin.

Several curved energy paths spiral inward.

The central formation becomes increasingly concentrated.

12.4 Core Geometry
Construct Blue using multiple independent layers.

Inner Core

- Deep navy central region.
- Concentrated blue-white highlights.
- Animated internal depth.

Intermediate Layer

- Rotating cyan and blue spatial currents.
- Curved inward-moving filaments.
- Independently animated material layers.

Outer Layer

- Translucent curved spatial surfaces.
- Inward deformation.
- Thin orbital ribbons.
- Localized distortion where supported.

The sphere should appear to pull its surrounding visual material inward.

[T09-P0488]
12.5 Persistent Animation
While Blue remains active:

- Internal currents continuously converge toward the center.
- Outer ribbons rotate inward.
- Curved spatial surfaces contract and expand.
- Cosmetic debris may orbit the formation where supported.

Cosmetic debris must not remove actual blocks or create item drops.

Match all visual attraction effects to the existing gameplay region.

12.6 Dissipation
The outer spatial currents collapse toward the central core.

The core contracts into a concentrated point.

Remaining energy dissipates inward rather than exploding outward.

13. Cursed Technique Reversal — Red
13.1 Acquisition
Automatically unlock when both conditions are met:

- Blue M2.
- Reverse Cursed Technique M3.

Remove the existing crafting recipe if one exists.

Do not require an additional scroll or crafting ritual.

13.2 Functionality
Preserve existing Red repulsion and damage mechanics.

Red should visually represent the opposite spatial behavior of Blue.

[T09-P0489]
Where Blue converges inward, Red expands outward.

13.3 Formation
Crimson spatial energy gathers around the casting origin.

Several narrow currents converge into a concentrated sphere.

The sphere briefly contracts before release.

13.4 Geometry
Construct Red using:

- A concentrated luminous crimson core.
- Rotating red spatial currents.
- Dark red internal regions.
- Curved translucent outer surfaces.
- Thin expanding spatial filaments.
- Localized distortion.

The material should possess the same technical sophistication as Blue while maintaining an
opposing visual identity.

13.5 Release
At activation:

- The central sphere rapidly expands or releases according to existing gameplay behavior.
- Curved pressure surfaces travel outward.
- Red spatial filaments extend away from the center.
- The affected region exhibits a short outward distortion effect.

Match the visual expansion to the actual repulsion behavior.

13.6 Dissipation
Outer spatial currents continue expanding while losing intensity.

The central formation disappears.

Remaining curved energy surfaces gradually fade.

[T09-P0490]
14. Hollow Purple
14.1 Acquisition
Require:

- Blue M4.
- Red M4.

Craft using:

- Blue Scroll.
- Red Scroll.
- Infinity Scroll.

14.2 Gameplay Change
Convert Hollow Purple into a forward-moving projectile.

Hollow Purple must travel outward from the caster in the direction they are facing.

Remove any previous implementation that resolves Hollow Purple exclusively as:

- A stationary sphere.
- A target-position-only effect.
- An instantaneous beam.
- A fixed area centered on the caster.

Preserve the existing damage, cooldown, energy cost and destruction rules unless adjustments
are required for projectile compatibility.

14.3 Projectile Direction
Resolve the projectile's direction from the player's aim when the release phase completes.

Spawn the projectile slightly in front of the casting origin.

Validate its initial position to prevent unintended collision with the caster.

The projectile should continue along its resolved direction after release.

[T09-P0491]
Do not make the projectile follow the player's aim after launch.

14.4 Phase I — Blue Manifestation
Generate a concentrated Blue formation near one side of the casting origin.

The Blue formation contains:

- Inward-moving spatial currents.
- Rotating cyan filaments.
- A concentrated blue core.
- Curved inward distortion surfaces.

14.5 Phase II — Red Manifestation
Generate a concentrated Red formation on the opposite side.

The Red formation contains:

- Outward-moving crimson currents.
- A luminous red core.
- Expanding spatial filaments.
- Curved pressure surfaces.

Both formations should remain independently recognizable.

14.6 Phase III — Convergence
Blue and Red begin moving toward one another.

Their respective spatial currents interact.

Generate:

- Curved blue and red energy connections.
- Increasingly concentrated spatial distortion.
- Rotating purple intermediate currents.
- A rapidly developing central formation.

The two formations converge into Hollow Purple.

Do not represent the fusion as an instantaneous color change.

[T09-P0492]
14.7 Phase IV — Purple Formation
Construct Hollow Purple as a substantial three-dimensional spatial sphere.

Inner Core

- Near-black violet central region.
- Concentrated luminous purple internal material.
- Multiple independently animated depth layers.

Intermediate Layer

- Rotating violet spatial currents.
- Thin magenta and lavender filaments.
- Irregular internal energy circulation.
- Residual blue and red material patterns during formation.

Outer Layer

- Curved translucent purple surfaces.
- Turbulent spatial deformation.
- Thin orbital ribbons.
- Detached spatial fragments.
- Localized distortion where supported.

The sphere should possess substantial apparent internal depth.

Do not render Hollow Purple as a flat purple billboard or an ordinary glowing orb.

14.8 Phase V — Release
Release the completed Hollow Purple formation forward.

Generate:

- A compact release pressure ring.
- Rapidly extending purple spatial trails.
- A short-lived distortion formation at the casting origin.
- Detached energy filaments following the projectile.

The player should remain visually distinct from the projectile.

14.9 Projectile Movement

[T09-P0493]
During travel:

- Internal layers rotate independently.
- The outer surface continuously deforms.
- Purple spatial currents circulate around the core.
- Thin filaments stretch backward.
- A turbulent spatial trail follows the projectile.
- Curved pressure surfaces periodically dissipate behind it.

The projectile must retain a recognizable spherical silhouette.

Do not turn it into a continuous beam during movement.

14.10 Collision
Use server-authoritative projectile collision.

Account for the projectile's actual gameplay radius.

Prevent tunneling through valid collision targets at high movement speeds.

Use the existing destruction gamerules and protection systems.

If the current Hollow Purple implementation supports piercing, preserve that behavior through
the projectile conversion.

Otherwise, preserve its intended collision termination behavior.

Do not silently introduce unlimited piercing or terrain destruction.

14.11 Impact
At the final resolved impact:

   1. The central sphere briefly compresses.
   2. Purple spatial currents expand outward.
   3. Several curved pressure surfaces develop.
   4. Thin spatial fractures spread through the affected region.
   5. Remaining purple energy dissipates.

Use actual three-dimensional impact geometry.

Match the visual impact radius to the resolved gameplay area.

[T09-P0494]
14.12 Rendering Performance
Use:

- Distance-based sphere subdivisions.
- Configurable material layer counts.
- Frustum culling.
- Reusable mesh buffers.
- Deterministic visual seeds.
- Partial-tick interpolation.
- Configurable trail resolution.

Do not transmit procedural mesh vertices every tick.

Synchronize projectile position, velocity, radius, animation phase and visual seed.

15. Sukuna Curse Progression
Sukuna's Shrine techniques use a separate curse-dependent progression path.

Remove Shrine Manifestation as an independent transformation.

Preserve the existing Sukuna curse acquisition, possession, takeover and curse-removal
mechanics unless explicitly changed.

15.1 Exposure Tracking
Track the cumulative time the player spends affected by the current Sukuna curse instance.

Recommended implementation:

- Increment the exposure counter once per eligible server tick.
- Count only time while the player is online and the curse is active.
- Do not count offline time.
- Do not count time after curse removal.
- Persist exposure through logout and server restarts.
- Prevent relogging from resetting or duplicating exposure.

Use a server-authoritative integer or long tick counter.

[T09-P0495]
15.2 Unlock Thresholds
                        Techniqu      Required curse             Game
                            e             exposure               ticks
                        Cleave    5 minutes                   6,000
                        Dismantle 2 hours                     144,000
                        Fuga      10 hours                    720,000

Tick values assume 20 game ticks per second.

The thresholds are cumulative within the current curse instance.

Dismantle requires two total hours, not two additional hours after Cleave.

Fuga requires ten total hours, not ten additional hours after Dismantle.

15.3 Automatic Acquisition
When a threshold is reached:

- Automatically grant the corresponding Shrine technique.
- Preserve previously accumulated mastery.
- Notify the player of the unlock.
- Update the Veil Codex.
- Prevent duplicate unlock notifications.

Do not require crafting recipes for Cleave, Dismantle or Fuga.

Do not require Shrine Manifestation.

15.4 Curse Removal
When the Sukuna curse is removed or reset:

- Remove ordinary curse-dependent access to Cleave.
- Remove ordinary curse-dependent access to Dismantle.
- Remove ordinary curse-dependent access to Fuga.
- Reset the curse exposure counter.
- Remove unavailable Shrine techniques from equipped spell slots.
- Terminate incompatible active Shrine effects according to existing cleanup rules.
- Preserve all Shrine mastery ranks.
- Preserve all Shrine mastery progress.

Do not remove unrelated Curse techniques.

[T09-P0496]
Do not remove Cursed Energy.

Do not remove Limitless progression.

Do not remove Steal.

15.5 Reacquisition
If the player becomes affected by Sukuna's curse again:

- Begin a new exposure progression cycle.
- Require the corresponding exposure thresholds again.
- Restore access to each Shrine technique when its threshold is reached.
- Restore its existing mastery rank and mastery progress.

Do not require the player to remaster previously mastered Shrine techniques.

16. Cleave
Acquisition
Automatically unlock after five minutes of Sukuna curse exposure.

Functionality
Preserve existing Cleave gameplay mechanics.

Cleave remains a curse-dependent technique rather than a permanently available ordinary
Curse spell.

Visual Identity
Cleave should communicate precise, concentrated spatial cutting.

Use:

- Thin near-black slash geometry.
- Subtle crimson or pale highlights.
- Curved directional spatial fractures.

[T09-P0497]
- Brief localized distortion.
- Multiple layered cutting surfaces where appropriate.

Avoid excessive particle clouds.

The effect should appear fast and deliberate.

Impact
Generate a brief spatial fracture at the resolved impact location.

Use the existing gameplay hit detection.

Do not introduce additional damage events solely because multiple visual slash surfaces are
rendered.

17. Dismantle
Acquisition
Automatically unlock after two hours of Sukuna curse exposure.

Functionality
Preserve existing Dismantle gameplay mechanics.

Maintain its existing distinction from Cleave.

Visual Identity
Dismantle should emphasize projected spatial slashes.

Generate:

- Thin elongated slash formations.
- Sharp curved spatial boundaries.
- Near-black internal material.
- Subtle luminous edges.
- Directional trailing geometry.

[T09-P0498]
The primary slash should remain readable during movement.

Do not replace the existing projectile or collision mechanics without a separate gameplay
requirement.

Impact
The projected slash briefly expands into a localized spatial fracture.

Remaining curved surfaces rapidly dissipate.

18. Fuga
Acquisition
Automatically unlock after ten hours of Sukuna curse exposure.

Functionality
Preserve existing Fuga gameplay mechanics.

Fuga represents the most advanced Shrine technique in the curse exposure progression.

Visual Identity
Fuga should remain visually distinct from the ordinary Fire discipline.

Use:

- Concentrated white-orange internal energy.
- Deep crimson and dark orange intermediate layers.
- Turbulent flame-like geometry.
- Long directional energy filaments.
- Layered internal material depth.
- Strongly concentrated release geometry.

Do not integrate Fuga into Fire's Heat system.

Do not count Fuga toward Fire progression.

[T09-P0499]
Formation
Preserve the existing casting pose and formation sequence.

Improve the visual material where necessary using layered procedural flame geometry.

The formation should develop a recognizable concentrated silhouette before release.

Movement and Impact
Preserve the existing gameplay movement and collision behavior.

Use:

- Directional flame trails.
- Animated internal currents.
- Curved pressure surfaces.
- A concentrated impact formation.
- Gradual dissipation of residual energy.

Fuga must not require Shrine Manifestation.

19. Administrative Unlock All Integration
The existing Unlock All command must allow all remaining Curse techniques to be used for
testing.

This includes:

- Cursed Energy.
- Divergent Fist.
- Boogie Woogie.
- Reverse Cursed Technique.
- Infinity.
- Blue.
- Red.
- Hollow Purple.
- Cleave.
- Dismantle.
- Fuga.

[T09-P0500]
Do not restore removed abilities.

Enlightenment, Shrine Manifestation and manually activated Black Flash must remain removed.

Steal should follow its separate classification.

19.1 Unlock Source Tracking
Distinguish between:

- Ordinary learned abilities.
- Curse-dependent ability access.
- Administrative testing unlocks.

Administrative Shrine unlocks must remain available when the Sukuna curse is removed.

Do not rely exclusively on a single learned-ability boolean for Shrine access.

Conceptually, a Shrine technique is available when either:

- Its current curse exposure requirement has been satisfied.
- An administrative testing override grants access.

19.2 Administrative Persistence
Persist administrative testing overrides until an appropriate administrative reset removes them.

Ordinary curse removal must not clear these overrides.

A complete player progression reset may clear administrative unlocks according to existing
command behavior.

19.3 Restrictions
Administrative unlocks must not:

- Reapply Sukuna's curse.
- Artificially advance curse exposure.
- Automatically increase mastery unless the command explicitly does so.
- Reintroduce removed abilities.
- Affect unrelated players.

[T09-P0501]
20. Mastery Architecture
Preserve existing active ability mastery objectives unless explicitly changed.

Cursed Energy
Mastery is gained exclusively through successful Black Flash activations.

Divergent Fist
Preserve existing mastery behavior.

Do not grant additional mastery from the same attack merely because Black Flash also
activates.

Boogie Woogie
Preserve existing mastery behavior.

Reverse Cursed Technique
Preserve existing restoration-based mastery where applicable.

Infinity
Preserve existing defensive mastery objectives.

Blue
Preserve existing mastery behavior.

Red
Preserve existing mastery behavior.

Hollow Purple
Adapt existing mastery validation to the new projectile implementation.

[T09-P0502]
Do not award mastery for every visual fragment or duplicate collision event.

Shrine Techniques
Preserve mastery independently of curse-dependent access.

Losing the Sukuna curse must never reset legitimate Cleave, Dismantle or Fuga mastery.

21. Centralized Combat Integration
Integrate Black Flash into the existing server-side melee resolution pipeline.

Recommended sequence:

   1. Resolve the originating melee attack.
   2. Validate the attacker.
   3. Validate the target.
   4. Validate the melee attack classification.
   5. Resolve ordinary melee damage.
   6. Determine whether Cursed Energy is learned.
   7. Resolve the current Cursed Energy mastery.
   8. Check whether the attack already received a Black Flash roll.
   9. Roll Black Flash probability once.
   10.Execute Black Flash if successful.
   11.Synchronize the resulting visual and sound effects.
   12.Increment successful Black Flash progression.
   13.Evaluate mastery advancement.
   14.Process automatic Curse ability unlocks.

Use unique attack identifiers to prevent duplicate probability rolls.

Do not implement Black Flash as a generic damage listener without filtering originating attacks.

Secondary effects must not recursively trigger Black Flash.

22. Centralized Ability Acquisition
Use the existing progression framework to evaluate:

[T09-P0503]
- Cursed Energy acquisition.
- Ordinary Curse prerequisites.
- Active Curse mastery requirements.
- Automatic Red acquisition.
- Sukuna exposure thresholds.
- Administrative testing overrides.

Keep acquisition logic separate from ordinary casting validation.

Existing legitimately learned ordinary Curse abilities should remain learned during migration.

New acquisition requirements should apply to future unlocks.

Shrine techniques are the exception because their availability is explicitly tied to the current
Sukuna curse or an administrative override.

23. Procedural Rendering Architecture
Inspect the current source before implementing rendering changes.

Potential relevant components include:

- DivergentFistLayer.
- PortalMaterials.
- SpellMaterials.
- SpellSurfaces.
- SpellVisuals.
- Existing Black Flash renderer.
- Existing Infinity renderer.
- Existing Blue and Red renderers.
- Existing Hollow Purple renderer.
- Existing projectile rendering architecture.

Verify actual class names.

23.1 Shared Curse Material
Reuse or extend the existing material system to support:

- Ordinary cursed energy.
- Black Flash.
- Reverse Cursed Technique.

[T09-P0504]
- Infinity.
- Blue.
- Red.
- Hollow Purple.
- Shrine spatial effects.

These materials should share reusable rendering infrastructure without becoming visually
identical.

23.2 Spatial Geometry
Develop reusable geometry for:

- Curved spatial surfaces.
- Procedural fracture meshes.
- Layered spherical formations.
- Rotating orbital ribbons.
- Expanding pressure surfaces.
- Inward-converging currents.
- Directional projectile trails.
- Localized interception effects.

23.3 Divergent Fist Quality Standard
Use Divergent Fist as the reference for:

- Actual procedural geometry.
- Animated internal material depth.
- Multiple independent texture layers.
- Dark and emissive material composition.
- Correct player attachment.
- Smooth surface deformation.
- Detached energy geometry.
- First-person and third-person compatibility.

Do not regress Divergent Fist while modifying shared rendering components.

23.4 Rendering Priorities
Prioritize:

    1. Recognizable three-dimensional geometry.
    2. Layered internal material depth.

[T09-P0505]
   3. Dedicated formation animations.
   4. Correct spatial behavior.
   5. Smooth procedural deformation.
   6. Dedicated impact geometry.
   7. Supplementary particles.
   8. Optional actual scene distortion.

Avoid substituting particles for major spell geometry.

24. Multiplayer Synchronization
Keep the following server-authoritative:

- Cursed Energy acquisition.
- Cursed Energy mastery.
- Black Flash probability rolls.
- Successful Black Flash counts.
- Ordinary Curse acquisition.
- Sukuna exposure.
- Shrine technique availability.
- Administrative overrides.
- Hollow Purple projectile movement.
- Hollow Purple collision.
- Damage and healing.
- Mastery progression.

Synchronize sufficient information for clients to reconstruct visual effects.

Examples:

- Ability ID.
- Cast identifier.
- Attack identifier.
- Black Flash activation state.
- Impact location.
- Projectile position.
- Projectile velocity.
- Resolved effect radius.
- Animation phase.
- Animation start tick.
- Deterministic visual seed.

[T09-P0506]
Do not calculate Black Flash probability independently on clients.

Do not transmit every procedural mesh vertex.

25. Veil Codex Integration
Rebuild the Curse Technique Path around Cursed Energy.

25.1 Ordinary Curse Progression
Display:

- Cursed Energy acquisition.
- Divergent Fist acquisition.
- Boogie Woogie acquisition.
- Reverse Cursed Technique prerequisites.
- Infinity prerequisites.
- Blue acquisition.
- Red automatic unlock.
- Hollow Purple acquisition.

Remove:

- Enlightenment.
- Shrine Manifestation.
- Black Flash as an active ability.
- Steal from the Curse discipline.

25.2 Cursed Energy Passive Entry
Display:

- Current mastery.
- Current Black Flash probability.
- Successful Black Flash count.
- Progress toward the next mastery.
- Remaining successful Black Flashes.
- Next mastery probability.
- M5 completion progress.

Example:

[T09-P0507]
Cursed Energy — M3

Black Flash probability: 1 in 200 (0.5%)

Successful Black Flashes at this rank: 6/10

Remaining Black Flashes: 4

Next mastery probability: 1 in 100 (1%)

25.3 Shrine Progression
Create a separate Shrine branch within the Curse Technique Path.

Display:

- Current Sukuna curse status.
- Current curse exposure duration.
- Cleave unlock threshold.
- Dismantle unlock threshold.
- Fuga unlock threshold.
- Remaining exposure required.
- Current technique availability.
- Preserved mastery for temporarily unavailable techniques.

Clearly explain that removing Sukuna's curse removes access to Shrine techniques but
preserves mastery.

Administrative testing overrides should be identified separately where appropriate.

25.4 Hollow Purple Description
Update Hollow Purple's description to explain that it combines Blue and Red into a concentrated
spatial projectile released forward from the caster.

Remove outdated descriptions referring exclusively to stationary or instantaneous behavior.

26. Persistence and Migration
Preserve:

[T09-P0508]
- Existing legitimate ordinary Curse unlocks.
- Existing Curse mastery ranks.
- Existing Curse mastery progress.
- Existing Divergent Fist progression.
- Existing Limitless progression.
- Existing Shrine mastery.
- Existing Sukuna curse state.
- Existing Steal progression.

Persist newly introduced:

- Cursed Energy learned state.
- Cursed Energy mastery.
- Successful Black Flash count.
- M5 completion state.
- Sukuna curse exposure.
- Shrine unlock sources.
- Administrative testing overrides.

26.1 Removed Ability Migration
Safely remove obsolete equipped references to:

- Enlightenment.
- Shrine Manifestation.
- Active Black Flash.

Prevent invalid spell selection entries and obsolete ability packets from causing errors.

Remove obsolete crafting recipes and loot references.

Do not delete shared rendering assets still used by retained abilities.

26.2 Existing Black Flash Progression
Inspect the previous Black Flash mastery architecture.

If actual historical successful Black Flash counts exist, preserve them where appropriate.

Do not assume that old active Black Flash mastery directly represents successful random Black
Flash events.

If no compatible historical data exists, initialize the new passive progression separately and
report the migration behavior.

[T09-P0509]
26.3 Existing Shrine Progression
Preserve mastery regardless of current availability.

Where reliable historical Sukuna exposure data exists, migrate it.

Do not fabricate historical exposure duration from unrelated mastery values.

27. Configuration
Make new balancing values configurable.

Include:

- Black Flash probability at each mastery.
- Black Flash mastery thresholds.
- M5 completion threshold.
- Cleave exposure requirement.
- Dismantle exposure requirement.
- Fuga exposure requirement.
- Hollow Purple projectile speed.
- Hollow Purple projectile lifetime.
- Hollow Purple collision radius.
- Hollow Purple impact radius.
- Curse material layer counts.
- Spatial mesh resolution.
- Projectile trail resolution.
- Black Flash visual intensity.
- Spatial distortion intensity.
- Cosmetic particle limits.

Preserve existing gameplay values where no replacement has been specified.

Do not introduce another Curse resource system.

> Manual acceptance/report section relocated to `manual/09-curse.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

29. Implementation Order
    1. Audit existing Curse abilities and progression.
    2. Identify shared Black Flash and Divergent Fist components.
    3. Remove Enlightenment.
    4. Remove Shrine Manifestation.
    5. Remove Black Flash as an active ability.
    6. Reclassify Steal without deleting it.
    7. Implement Cursed Energy acquisition.
    8. Implement Cursed Energy passive progression.
    9. Integrate Black Flash probability into melee resolution.

[T09-P0513]
   10.Implement Black Flash mastery thresholds.
   11.Update ordinary Curse recipes.
   12.Update ordinary Curse prerequisites.
   13.Implement Red automatic acquisition.
   14.Convert Hollow Purple into a projectile.
   15.Implement Hollow Purple formation and release visuals.
   16.Implement Sukuna exposure tracking.
   17.Implement Cleave exposure acquisition.
   18.Implement Dismantle exposure acquisition.
   19.Implement Fuga exposure acquisition.
   20.Implement curse removal and mastery preservation.
   21.Implement administrative unlock-source tracking.
   22.Integrate Unlock All.
   23.Improve retained Curse visuals where necessary.
   24.Update the Veil Codex.
   25.Complete persistence and migration.
   26.Test multiplayer synchronization.
   27.Compile and perform regression testing.

30. Final Implementation Directive
Implement Curse as a technique-oriented discipline with two distinct progression paths.

The ordinary Curse path begins with Cursed Energy and advances through reinforced melee
combat, Black Flash mastery, restorative techniques and Limitless spatial manipulation.

The Shrine path advances through sustained Sukuna curse exposure and grants increasingly
advanced Shrine techniques.

The defining visual characteristics of Curse should be:

- Layered cursed energy materials.
- Dark internal material regions.
- Procedural spatial geometry.
- Precise directional effects.
- Animated internal parallax.
- Concentrated Black Flash impacts.
- Inward Blue spatial formations.
- Outward Red spatial formations.
- A sophisticated forward-moving Hollow Purple projectile.

[T09-P0514]
Do not introduce a dedicated Curse resource meter.

Do not introduce a replacement awakening for Enlightenment or Shrine Manifestation.

Do not delete Steal.

After implementation, compile the project and report:

- Implemented features.
- Removed abilities.
- Steal classification.
- Modified classes.
- Updated recipes.
- Cursed Energy architecture.
- Black Flash probability implementation.
- Mastery progression.
- Hollow Purple projectile implementation.
- Sukuna exposure tracking.
- Shrine acquisition and removal behavior.
- Administrative override behavior.
- Veil Codex changes.
- Rendering architecture.
- Multiplayer synchronization.
- Migration results.
- Testing results.
- Remaining limitations.
- Deviations from this specification.

Do not claim implementation or testing success without performing the corresponding work.

---

# T09-AM01 — Closed Domain Expansions

## 1. Scope and progression

Add two independent SS-rank active capstones to the Curse discipline. Both are closed, fully spherical domains, not open-world area spells, transformations, or teleports to another dimension. Keep every other approved Curse mechanic unchanged.

| Technique | Acquisition | Requirements |
|---|---|---|
| Infinite Void | Automatic permanent unlock | Cursed Energy, Divergent Fist, Reverse Cursed Technique, Infinity, Lapse Blue, Reversal Red and Hollow Purple all M5 |
| Shrine | Automatic curse-dependent unlock | Cleave, Dismantle and Fuga all M5, with ordinary access to all three under the current Sukuna curse |

For Infinite Void, M5 means attaining rank M5, not completing the separate 84-Black-Flash milestone. Boogie Woogie is not a domain prerequisite. Do not add a separate Six Eyes acquisition path or resource. The ordinary Limitless/Gojo branch and the Sukuna/Shrine branch remain independent.

For Shrine, maintain the existing exposure thresholds of 6,000 / 144,000 / 720,000 eligible ticks. Losing the curse removes ordinary Shrine access and terminates its active domain, but preserves its mastery. Reacquisition restores eligibility when all three prerequisite techniques are again available; do not require remastering them. Authorized administrative access remains independent of curse removal, consistent with §19. Unlock All must include both new domains without advancing exposure, artificially raising mastery, or restoring removed techniques.

Evaluate automatic unlocks on relevant mastery, acquisition and curse-state changes, including existing-player migration. Preserve existing IDs and create distinct stable IDs for the two domains; inspect the actual registry before selecting names. Never reuse Shrine Manifestation's obsolete behavior or data as authorization for Shrine.

## 2. Initial balance defaults

These are configurable implementation defaults introduced to resolve unspecified numerical details. They are not previously approved fixed balance values. Keep gameplay independent of client visual settings.

| Mastery | Shared radius (blocks) | Infinite Void duration (s) | Shrine duration (s) | Shrine damage per pulse (HP) | Shared cooldown (s) |
|---|---:|---:|---:|---:|---:|
| M1 | 12 | 10 | 12 | 2 | 180 |
| M2 | 13 | 11 | 13 | 2.25 | 175 |
| M3 | 14 | 12 | 14 | 2.5 | 170 |
| M4 | 15 | 13 | 15 | 2.75 | 160 |
| M5 | 16 | 14 | 16 | 3 | 150 |

Formation: 40 ticks. Active duration starts at successful closure. Dissipation: 30 ticks (cosmetic only; gameplay restrictions end immediately when active duration expires). Shrine damage pulse interval: 10 server ticks. Infinite Void has no intrinsic damage pulses. Use the existing ordinary ability cost/cooldown framework; do not introduce a domain meter, recurring resource drain or new universal energy system. Follow final Master Integration decisions for legacy energy behavior.

Snapshot radius, mastery and resolved duration at commitment. Start cooldown once at successful closure, not each pulse. Cancelled or invalid formations do not create an active domain; use existing failed/interrupted cast handling. A qualifying domain activation grants at most one ordinary mastery credit per cast through the existing meaningful-use/credit-window rules, requiring a valid affected hostile target. Never grant separate credit per slash, text element, target, or frame.

## 3. Shared domain gameplay and lifecycle

Create a single reusable Closed Domain controller, not two unrelated barrier systems.

- At successful closure, fix the spherical center at the caster's resolved position (approximately torso height). The domain does not follow the caster.
- Resolve actual hostile/eligible combatants within the sphere on the server. Respect PvP, teams, ownership, protected entities and encounter rules. Do not trap nonparticipating allied or neutral players simply because they are nearby.
- Affected entities and the caster cannot cross the boundary during the active domain. Prevent entry by other combatants and attacks crossing the boundary; do not globally suppress unrelated combat outside it. Noncombatants must not become trapped or forcibly repositioned.
- Use swept sphere boundary intersections for movement, knockback, dashes, teleportation, projectiles and dimension-transfer attempts initiated by captured combatants. Validate both origin and destination. Keep ordinary server/administrative rescue and disconnect handling available.
- Apply boundary correction using last valid interior/exterior position or a safe collision-checked position. Never force an entity into solid terrain, remove blocks to create an arena, or cause boundary-induced suffocation. No forced relocation of the world into a private dimension.
- Do not use actual barrier blocks, chunk edits or a permanent claim. Preserve ordinary terrain, loot, entity identity and player inventory.
- One active domain per caster; reject intersecting active domains at commitment. No automatic overwrite, domain stacking or clash minigame in this amendment. Expose a clean future domain-interaction hook without implementing speculative counters.
- Cancel/release via the existing contextual technique action where appropriate. Cancelling does not refund a completed cast. End the domain on caster death, disconnect, dimension change, invalid world state or loss of required Shrine access. Remove dead/disconnected targets' domain-owned effects immediately.
- Effects and capture state are transient. On restart, terminate safely and clear orphaned restrictions; preserve learned state, mastery and legitimate cooldowns. No permanent stun, invisible barrier or skill lock after teardown.
- Represent every active domain with a unique cast ID, owner, dimension, center, radius, phase, start/end ticks, captured entity state and deterministic visual seed. Track clients entering render range and synchronize current phase rather than replaying activation.

Use existing spatial/teleport/combat validation hooks and reuse any applicable Curtain/Veil infrastructure, but do not change the ordinary stake-based Curtain rules. The domain requires a true spherical containment test, not a rectangular region or vertical polygon wall.

## 4. Infinite Void — gameplay

At closure, apply a domain-owned full stun and supernatural skill lock to eligible enemies inside. Both persist for the active duration.

- Stun blocks voluntary movement, jumping, sprinting, melee attacks, ranged combat and hostile NPC combat AI actions. Allow gravity, essential physics, ordinary camera movement and emergency/menu controls.
- The skill lock rejects all manual supernatural casts, alternate casts, toggles, mobility techniques, new transformations and autonomous offensive skill activations by affected targets. Interrupt pending casts/channels and suppress outgoing sustained skill effects through existing cleanup mechanisms; do not delete learned skills or reset mastery.
- Existing passive statistics and permanent progression are not erased. Do not invent a permanent anti-magic debuff. The caster is exempt from their own domain's stun and skill lock.
- Apply the full restriction to eligible PvE/PvP opponents by default. Respect explicit pre-existing encounter immunities; do not silently add universal boss immunity. Any future balance exception must be configurable and visible.
- Implement the lock at the common authoritative activation/action validation layer, including NPC casters, not merely by hiding client keybinds. Domain expiry removes only its own lock token and cannot remove unrelated control effects.
- Do not add direct damage, automatic execution, or automatic wins. Infinite Void's reward is temporary complete combat control.

### Victim information overload

Use a dedicated client-only overlay driven by the authoritative affected state. Render rapidly changing abstract text fragments, numbers, glyphs, repeated short information sequences and layered scrolling bands across the screen. Do not send real chat, notifications, packets or commands for individual text fragments.

Initial visual budget: 32–64 visible fragments across 3 depth planes, refresh selected fragments every 4–8 ticks, use varied positions, scales, opacity and movement. Fade in over 6–10 ticks at closure and fade out over 10–15 ticks at release. Do not use continuous white flashes, full-screen strobing or obscure essential UI/escape controls. Support reduced-motion and reduced-flash settings (fewer static/slower fragments, no distortion); gameplay stun and skill lock remain identical. The caster and unaffected outside observers do not receive this overlay.

## 5. Shrine — gameplay

Shrine subjects captured eligible enemies to relentless supernatural slashes for its entire active duration.

- Begin the slash sequence immediately at closure. Every 10 server ticks, resolve one authoritative damage pulse per eligible captured target using the mastery table, existing damage/resistance handling and PvP/protection rules.
- Use rapidly changing directional Cleave-like and Dismantle-like slash geometry, alternating thin projected cuts and wider curved cuts. Both are presentations of the same bounded domain damage budget, not extra ordinary ability casts.
- The target's existing resistance and invulnerability rules remain valid. Do not bypass every defensive ability or guarantee defeat. Do not duplicate damage for multiple rendered slash surfaces, and do not introduce new damage entities per visual cut.
- Shrine does not stun or disable all techniques by default. Captured opponents retain ordinary combat options within the boundary, subject to legitimate protections and the closed-domain restriction.
- No Fuga fire pulses, terrain destruction, block deletion or item damage. Do not consume Fire Heat. No gore or bodily injury overlays; depict impacts as abstract spatial fractures and cursed-energy effects.
- The caster is not hit by their own domain. Secondary slashes do not trigger Black Flash, extra Cleave/Dismantle mastery or recursive domain activation.

## 6. Shared spherical production geometry

Apply the actual Divergent Fist technical quality benchmark and relevant Tab 20 standards. Produce two distinct interior material profiles and two exterior profiles using shared reusable geometry and shader infrastructure.

**Closed shell:** complete 360-degree sphere including both poles and underside. Build an outward-facing exterior mesh and inward-facing interior mesh with proper normals, winding, tangents and UVs. Use 96×64 circumferential/vertical subdivisions at near range for the main shell, 48×32 intermediate, 24×16 distant. Use cached unit sphere meshes, scale by resolved radius, interpolate smoothly. Offset shell surfaces slightly (approximately 0.02–0.06 blocks where appropriate) to prevent z-fighting; collision remains at the authoritative radius.

**Interior:** high-detail inward-facing material, at least five independently animated contributions: non-additive dark foundation, deep parallax environment, moving intermediate structures, emissive currents, peripheral fog/ribbons/fractures. Use view-dependent tangent-space or direction-based sampling, actual procedural geometry for prominent silhouettes and independent scroll/rotation/pulse rates. Avoid flat wallpaper, a single noise texture or one additive sphere. Provide correct seams/poles and stable near-wall and first/third-person viewing.

**Exterior:** lower complexity than interior but not flat: at least three independently animated depth contributions (dark shell, apparent internal currents, thin luminous boundaries). Use genuine view-dependent material parallax, subtle procedural deformation and occasional geometry accents. Exterior should obscure the detailed inner scene, not show the entire interior through a transparent bubble. Keep dark material visible with bloom off.

Separate material parallax (apparent depth) from true geometric separation. Actual scene refraction, reflections, bloom and dynamic lighting are conditional on verified renderer support. Use controlled fallback glow and layered geometry where necessary; do not omit actual parallax or the production shell. Use existing PortalMaterials/SpellMaterials/SpellSurfaces architecture where suitable; verify actual names. Do not create a separate rendering framework without need.

**Render order:** select inward/outward presentation by camera position, not player UUID. Handle spectator/camera transitions without flicker. Render background-like interior scenery behind world/entity geometry using appropriate depth testing; preserve terrain, target visibility and world occlusion. Do not modify world time/weather or globally replace the sky. Avoid render-state leakage into other spells. Cull using the sphere bounds, not the caster's ordinary bounding box.

## 7. Infinite Void — interior and exterior art direction

Use the supplied cosmic reference aesthetic: a dark, apparently endless void, black central disc, brilliant curved white ring, blue-white flowing bands, faint gold rim and deep violet outer haze.

Interior production layers:

1. Near-black foundation (#03040D, #080D21), with deep directional void sampling.
2. Large fixed-direction dark disc and luminous accretion-like ring in the interior backdrop. This is a cosmetic celestial formation, not a gameplay singularity.
3. Multiple independent curved blue-white and pale-gold streams, with ring geometry (64–96 segments), directional parallax and layered flowing material. Preserve a dark center and readable bright edges.
4. Fine star-like points, abstract information fragments and thin luminous ribbons at different apparent depths; use bounded geometry rather than full-screen particle clouds.
5. Localized violet nebular haze and soft edge gradients, with slow independent motion.

Use color accents #345B91, #74BDE8, #D5ECFF, #F6E3AF and #7562A2. Use E2–E3 localized emission during sustain, E4 only at the concentrated closure peak where supported. The impression should be of an enormous cosmic interior despite the actual finite sphere; do not implement infinite draw distance.

Exterior: smooth dark navy/black sphere with restrained cyan-white orbital bands, faint violet internal flows and pale rim highlights. Two to three parallax depths plus the primary surface. Preserve an identifiable, closed silhouette.

## 8. Shrine — interior and exterior art direction

Use the supplied dark ceremonial shrine reference: crimson sky-like turbulent material, black negative space, a red/orange architectural shrine, cool blue ground-like haze and a reflection-like lower image.

**Central shrine manifestation:** a dedicated non-colliding cosmetic three-dimensional architectural model anchored within the domain, slightly behind the caster's initial facing direction. Recommended height 5–7 blocks, width 5–7 blocks; scale down to fit the actual sphere and avoid obstructing combat. Include articulated visual elements: layered curved roof/eaves, red pillars, dark lintels, ornamental horns, recessed abstract archway, steps and cool luminous recesses. Use a dedicated 128×128 or 256×256 UV atlas with red wood/lacquer, dark stone, weathered gold details and restrained emissive accents. Do not make the shrine a flat picture, vanilla structure pasted into the world or a second combat entity. No graphic anatomy; ornamental arch and spikes are abstract supernatural architecture.

Interior production layers:

1. Deep black/crimson foundation (#080508, #25070F).
2. Independent slow red cloud-like parallax patterns (#630D1C, #9A2430).
3. Dark architectural silhouettes and repeating ritual forms at multiple depths, with pronounced perspective.
4. Cool cyan/blue ground-haze contribution (#164454, #3A99B8). If supported, a reflection-like rendering of the central shrine below its visual base; otherwise use a localized mirrored/fading cosmetic mesh. Never replace the actual terrain with a false collision floor.
5. Thin red/gold structural currents, spatial fractures and independent slash geometry passing through the interior.

Exterior: dark charcoal/crimson spherical surface with slow internal cursed currents, subtle dimensional fracture lines, occasional red glowing seams and low-intensity haze. Use at least three material contributions with parallax. Keep it less detailed than the inside and visually distinct from Infinite Void.

**Slash meshes:** tapered curved ribbons and elongated spatial fracture surfaces, 16–32 longitudinal samples for major cuts, independently animated dark core, pale/red edge and trailing secondary surface. Use 6–12 concurrent primary decorative cuts per near-range domain plus bounded secondary fragments; distribute across the spherical volume and target locations from deterministic seeds. Each authoritative pulse may spawn a synchronized abstract impact cue at the affected target; visual cuts are not individual projectiles or damage sources. Use fast expansion, short persistence and fading trails. No ordinary sword-item spam.

## 9. Domain activation and teardown animation

| Phase | Timing | Visual behavior |
|---|---|---|
| Formation | ticks 0–10 | Concentrated cursed currents gather at the caster's hands/body; branch-specific palette and pose-compatible attachment. |
| Expansion | ticks 10–30 | Curved shell segments rapidly expand toward the resolved sphere; layered material develops; boundary indicator shows eventual capture region. |
| Closure | ticks 30–40 | Segments converge into a sealed sphere; localized pressure ripple; interior layers and Shrine model materialize or Infinite Void's cosmic field resolves. |
| Sustain | after closure | Independently animated shell layers, branch-specific interior effects, victim overload or slashes. |
| Release | 30 ticks | Gameplay restrictions end immediately; shell fractures or contracts; currents and shrine/cosmic motifs fade; clear all render and sound state. |

Use synchronized start/phase timestamps, partial-tick interpolation, bounded sound cues and spatial audio. Interrupted formation dissolves without applying sustained effects. No extended forced player camera movement.

## 10. Matrix, integration and lean delivery

- Add both domain capstones to the existing Curse Codex graph with explicit M5 prerequisites and automatic unlock relationships. Show Shrine's current curse-dependent availability and retained mastery.
- Register both as ordinary active SS-rank techniques, assignable to normal slots/loadouts. Add distinct technique icons and descriptions, current radius/duration/cooldown and mastery objectives. Do not add them to Forms as awakenings.
- Include both in legitimate administrative testing tools and Unlock All; document actual commands used. Include configurable radius, duration, damage interval/amount, cooldown, mesh budgets and overlay intensity. Support existing accessibility settings.
- Extend shared combat/teleport/skill-state synchronization using compact authoritative state updates; generate visuals on clients. Bound target scans to the domain region and reuse cached render assets. Ensure teardown releases all domain-owned locks, temporary effects, meshes, audio and overlays.
- Implement the complete gameplay and production VFX in Phase 09. Later visual review does not authorize placeholder spheres, missing parallax, missing shrine model or deferred interior effects. Follow AGENTS.md's implementation-first execution; avoid exhaustive audits, per-requirement evidence records and mandatory screenshot production.

Essential checks before build: successful acquisition/curse access, correct containment, one active domain per caster, server-side lock and pulse deduplication, release on every termination route, no persistent orphaned locks, valid registry/Matrix integration. Compile and include the domains in the playable Phase 09 JAR. Mark visual/gameplay acceptance as awaiting user testing, not verified unless actually tested. Suggested manual tests: view both surfaces from inside/outside and near the boundary; test PvE/PvP, opposing cast/teleport attempts, simultaneous separated domains, curse removal, death/disconnect, accessibility toggles, and the existing Curse skills. Automatically advance under the current AGENTS.md after implementation is complete; do not wait for manual acceptance.
