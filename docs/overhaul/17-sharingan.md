# Tab 17 — Sharingan — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/17-sharingan.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/17-sharingan.md` to locate feature sections without rereading completed work.

**Applicable production profiles:** `blueprints/17-sharingan.md` (targeted original entity/form/VFX excerpts; read the relevant feature only). Shared renderer/AI details are indexed in `REFERENCE_MAP.md`.

**Manual testing:** `manual/17-sharingan.md` (source acceptance conditions remain binding; user performs in-game checks).

Use Technique Fragment and Veil Matrix terminology without changing stable IDs. Preserve only actual existing internal energy mechanics; do not introduce a universal energy system or HUD.

---

[T17-P0836]
Veilbound — Sharingan Progression and
Susanoo Evolution Overhaul
1. Objective
Overhaul Sharingan progression around ocular mastery, dimensional manipulation, rival ninja
encounters and five physically distinct Susanoo evolution stages.

The discipline should emphasize:

- Rare enemy encounters.
- Uchiha Eye acquisition and implantation.
- Sequential ocular ability mastery.
- Dimensional manipulation.
- Defensive spiritual manifestations.
- Evolving spiritual avatars.
- Encounter-based evolution requirements.
- Increasingly sophisticated procedural geometry.

Susanoo should represent one of Veilbound's most visually advanced abilities.

Use Divergent Fist as the minimum technical benchmark for procedural geometry, animated
materials, apparent material depth and model attachment.

Do not introduce a Sharingan resource meter, chakra system or additional progression currency.

Continue using existing casting energy, cooldowns and mastery systems.

2. Discipline Separation
Keep Sharingan and Spatial Magic separate.

Sharingan contains:

- Intangibility.
- Phase Drop.
- Kamui.
- Susanoo.

[T17-P0837]
Rift Pin remains part of Spatial Magic.

Remove all Rift Pin prerequisites from Sharingan progression.

Do not modify unrelated Spatial Magic functionality.

3. Revised Sharingan Progression
             Ability or evolution         Acquisition             Requirements

             Uchiha Eye             Rogue Ninja drop          Defeat Rogue Ninja

             Intangibility          Uchiha Eye implantation   Uchiha Eye

             Phase Drop             Automatic unlock          Intangibility M2

             Kamui                  Automatic unlock          Phase Drop M2

             Susanoo Stage I        Susanoo Ninja encounter Kamui M2

             Susanoo Stage II       Fire Ninja encounter      Susanoo M2 + Stage I

                                    Advanced Ninja
             Susanoo Stage III                                Susanoo M3 + Stage II
                                    encounter

             Susanoo Stage IV       Automatic evolution       Susanoo M4 + Stage III

                                                              Susanoo M5 + Stage
             Susanoo Stage V        Automatic evolution
                                                              IV

Do not introduce crafting recipes for Sharingan abilities.

[T17-P0838]
All five Susanoo stages must share one ability registry ID, one mastery track and one cooldown
system.

4. Rogue Ninja Redesign
Replace the existing modified zombie Rogue Ninja with a dedicated humanoid ninja entity.

Preserve its existing natural spawn rarity and intended spawn conditions.

Entity Architecture
Implement or reuse:

- Dedicated entity registration.
- Humanoid model.
- Dedicated textures.
- Custom animation controller.
- Navigation.
- Spellcasting AI.
- Ability cooldown management.
- Loot table.
- Spawn restrictions.
- Multiplayer animation synchronization.

Remove obsolete zombie conversion logic and duplicate loot handlers where appropriate.

Do not allow both the original and replacement Rogue Ninja implementations to spawn
simultaneously.

Uchiha Eye Drop
The Rogue Ninja must have a 100% Uchiha Eye drop chance.

Award one Uchiha Eye through the appropriate loot system.

Prevent duplicate drops from overlapping death callbacks.

Preserve other legitimate loot unless explicitly changed.

[T17-P0839]
5. Rogue Ninja Appearance
The Rogue Ninja should resemble an actual humanoid ninja rather than a recolored vanilla
hostile mob.

Model
Use a Minecraft-compatible humanoid model with independently animated:

- Head.
- Torso.
- Upper arms.
- Forearms.
- Legs.
- Hands where supported by the rendering architecture.
- Clothing accessories.

Clothing
Use a dark shinobi-inspired outfit containing:

- Dark fitted clothing.
- Layered fabric around the torso.
- Forearm wraps.
- Shin wraps.
- Waist sash.
- Ninja sandals.
- Forehead protector.
- Optional short cloth extensions.

The clothing should remain compatible with Minecraft's visual proportions.

Avoid unnecessary model complexity.

Sharingan Eyes
Use recognizable red ocular textures with dark internal markings.

During Sharingan ability activation:

- Increase eye emission.
- Briefly animate the internal markings where supported.

[T17-P0840]
- Synchronize the active ocular state.

The eye effect should be localized rather than illuminating the entire head.

Animations
Implement or reuse animations for:

- Idle.
- Walking.
- Running.
- Jumping.
- Melee attacks.
- Fireball casting.
- Chidori preparation.
- Chidori movement.
- Intangibility activation.
- Phase Drop.
- Kamui.
- Damage reactions.
- Defeat.

Ensure transitions between movement and casting animations remain visually coherent.

6. Rogue Ninja Spellcasting
The Rogue Ninja must be capable of using:

- Fireball.
- Chidori.
- Intangibility.
- Phase Drop.
- Kamui.

Reuse existing spell functionality and VFX wherever appropriate.

Create an NPC-compatible casting context instead of duplicating every spell implementation.

NPC casting must not require access to player-specific progression data.

NPC Casting Requirements

[T17-P0841]
Provide independently configurable:

- Ability cooldowns.
- Damage modifiers.
- Casting intervals.
- Activation conditions.
- Target selection.
- Maximum ability duration.

NPCs must not:

- Generate player mastery.
- Unlock player abilities through their own casts.
- Access private player Kamui storage.
- Permanently trap players in inaccessible dimensions.
- Bypass existing world protection rules.

Preserve existing spell geometry and visual identity.

7. Uchiha Eye Implantation
Implanting the Uchiha Eye permanently unlocks Sharingan access.

The implantation must grant only Intangibility.

Remove automatic Phase Drop and Kamui acquisition from the implantation handler.

Preserve the existing implantation controls and item consumption behavior.

Validation
Validate implantation server-side.

Prevent repeated implantation from:

- Resetting mastery.
- Duplicating ability unlocks.
- Bypassing progression.
- Duplicating notifications.

Existing players who already possess Sharingan must retain their learned abilities.

[T17-P0842]
8. Intangibility
Acquisition
Unlocked through Uchiha Eye implantation.

Gameplay
Preserve existing Intangibility functionality, duration, energy consumption, cooldown and
collision behavior.

Mastery
Earn mastery through successful qualifying ability activations.

Do not grant mastery for:

- Failed activations.
- Canceled casts.
- Repeated network requests.
- Invalid activation conditions.

Reaching M2 automatically unlocks Phase Drop.

VFX
Preserve existing Intangibility visuals.

Where improvements are necessary, use:

- Subtle spatial deformation around the player.
- Translucent silhouette separation.
- Thin dark-violet spatial currents.
- Localized distortion at intersecting surfaces.
- Smooth transitions between tangible and intangible states.

Do not create a permanent aura.

[T17-P0843]
9. Phase Drop
Acquisition
Automatically unlock when Intangibility reaches M2.

Gameplay
Preserve existing Phase Drop behavior.

Do not redesign its functionality, targeting, energy consumption or cooldown.

Mastery
Preserve the existing Phase Drop mastery objective.

Reaching M2 automatically unlocks Kamui.

Validate automatic unlocks server-side.

VFX
Preserve existing Phase Drop visuals and improve only where required for compatibility with the
revised Sharingan material system.

Use existing spatial deformation and portal material architecture rather than introducing
unrelated elemental effects.

10. Kamui
Acquisition
Automatically unlock when Phase Drop reaches M2.

Gameplay

[T17-P0844]
Preserve existing Kamui functionality, dimension access, teleportation behavior and private
dimensional storage.

Mastery
Replace the existing mastery objective with cumulative server-side time spent inside the Kamui
dimension.

Recommended initial thresholds:

                              Mastery Cumulative qualifying time

                              M1       0 minutes

                              M2       5 minutes

                              M3       15 minutes

                              M4       30 minutes

                              M5       60 minutes

Treat these thresholds as configurable balancing defaults.

Count qualifying time only while the player is:

- Online.
- Alive.
- Inside the appropriate Kamui dimension.
- In a valid gameplay state.

Exclude creative and spectator progression according to existing mastery rules.

Prevent invalid or duplicated tick processing.

Persist accumulated mastery across legitimate dimension changes and server restarts.

Reaching Kamui M2 triggers the first Susanoo evolution encounter.

[T17-P0845]
11. Susanoo Encounter Architecture
Implement a reusable encounter system supporting three progression encounters.

                            Encounter       Trigger        Reward

                         Susanoo Ninja Kamui M2        Susanoo Stage I

                                          Susanoo
                         Fire Ninja                    Susanoo Stage II
                                          M2

                                          Susanoo      Susanoo Stage
                         Advanced Ninja
                                          M3           III

Each encounter must be associated with its initiating player.

Store:

- Encounter owner UUID.
- Required evolution stage.
- Encounter identifier.
- Pending encounter state.
- Active encounter state.
- Associated NPC UUID.
- Completion state.
- Failure state.

Prevent duplicate encounters.

Do not allow players to bypass encounters by manipulating mastery, reconnecting or changing
dimensions.

Encounter Scheduling
If the player reaches the required mastery while inside Kamui or another unsuitable location,
queue the encounter.

Spawn the encounter when a suitable location becomes available.

Validate:

[T17-P0846]
- Dimension.
- Loaded terrain.
- Sufficient entity space.
- World border.
- Protected areas.
- Existing active encounters.

Do not spawn the encounter inside solid blocks or inaccessible terrain.

Encounter Ownership
Only grant the permanent evolution reward to the eligible initiating player.

Preserve existing multiplayer contribution rules where applicable.

Other players must not automatically receive Susanoo progression by participating in an
encounter for which they are ineligible.

12. Encounter I — Susanoo Ninja
Trigger
Kamui reaches M2.

Enemy
Spawn an advanced Rogue Ninja possessing Stage I Susanoo.

The ninja uses existing Sharingan abilities and a defensive spiritual rib cage.

Appearance
Use the dedicated Rogue Ninja model with:

- Distinct clothing variation.
- Active Sharingan eyes.
- Purple spiritual rib cage.
- Visible defensive impact effects.

[T17-P0847]
Combat Identity
The encounter introduces Susanoo's defensive capabilities.

Use the same Stage I rendering and defensive architecture intended for players, with NPC-
specific balancing.

Do not grant the NPC player mastery or permanent progression.

Victory
Upon successful completion:

- Permanently unlock Susanoo.
- Unlock Susanoo Stage I.
- Initialize its mastery if not already learned.
- Record encounter completion.
- Remove temporary encounter state.
- Synchronize progression.
- Update the Veil Codex.

Failure
If the initiating player dies before completing the encounter:

- Despawn the associated ninja.
- Reset Kamui mastery to M1.
- Reset the underlying mastery progress to the M1 threshold.
- Clear pending and active encounter state.
- Require Kamui M2 again before retrying.

Do not remove previously learned Sharingan abilities.

13. Encounter II — Fire Ninja
Trigger
Require:

[T17-P0848]
- Susanoo Stage I unlocked.
- Susanoo M2.

Enemy
Spawn a Fire-based advanced ninja possessing Stage II Susanoo.

Appearance
Use a dedicated Rogue Ninja variant with:

- Dark clothing with crimson accents.
- Active Sharingan eyes.
- Red-orange spiritual rib cage.
- One large manifested skeletal arm.
- Animated internal flame-like spiritual currents.

The Susanoo material should retain its skeletal spiritual identity rather than becoming an
ordinary Fire transformation.

Ability Identity
The enemy specializes in existing Fire abilities and Stage II Susanoo.

Reuse appropriate existing spell handlers and VFX.

Use NPC-specific casting parameters.

Victory
Permanently unlock Susanoo Stage II.

Preserve Susanoo mastery.

Do not create another Susanoo spell entry.

Failure
If the initiating player dies:

- Despawn the associated ninja.
- Reset Susanoo mastery to M1.

[T17-P0849]
- Retain Stage I.
- Clear encounter state.
- Require Susanoo M2 again before retrying.

14. Encounter III — Advanced Ninja
Trigger
Require:

- Susanoo Stage II unlocked.
- Susanoo M3.

Enemy
Spawn an advanced ninja possessing Stage III Susanoo.

Recommended identity: a Lightning-specialized ninja.

Use existing Chidori and appropriate Lightning abilities alongside its skeletal Susanoo.

Appearance
Use:

- Dark clothing with pale-blue accents.
- Active Sharingan eyes.
- Blue-violet spiritual skeleton.
- Complete skeletal upper body.
- Two independently animated arms.
- Manifested skull.
- Glowing spiritual eyes.
- Subtle electrical currents around the skeletal structure.

Electrical effects should remain cosmetic unless produced by an actual Lightning ability.

Victory
Permanently unlock Susanoo Stage III.

[T17-P0850]
Preserve Susanoo mastery.

Failure
If the initiating player dies:

- Despawn the associated ninja.
- Reset Susanoo mastery to M2.
- Retain Stage II.
- Clear encounter state.
- Require Susanoo M3 again before retrying.

15. Susanoo State Architecture
Susanoo is one evolving ability.

Store the following separately:

Mastery Rank
The existing M1–M5 ability mastery rank.

Highest Unlocked Evolution
The highest permanently unlocked Susanoo stage.

Active Evolution
The currently manifested Susanoo stage.

Use an inactive state when Susanoo is not manifested.

Example:

A player may possess:

- Susanoo mastery: M4.
- Highest unlocked evolution: Stage IV.
- Active evolution: Stage II.

[T17-P0851]
The player retains all permanent progression while using the smaller manifestation.

Do not derive the active evolution directly from mastery.

Progression Gates
Cap mastery progression at required encounter thresholds until the corresponding evolution
encounter has been completed.

Do not allow mastery accumulation to bypass Stage II or Stage III encounters.

Once Stage III has been unlocked:

- M4 automatically unlocks Stage IV.
- M5 automatically unlocks Stage V, provided Stage IV has been unlocked.

Automatic evolution unlocks must be validated server-side.

16. Susanoo Casting Controls
Use the existing Shift Cast control.

Initial Activation
Shift Cast while Susanoo is inactive manifests Stage I.

This applies even if the player has unlocked Stage V.

Evolution Selection
Each subsequent successful Shift Cast advances the active manifestation by one stage.

Example:

Stage I → Stage II → Stage III → Stage IV → Stage V.

Stop at the highest permanently unlocked stage.

Do not cycle automatically back to Stage I.

[T17-P0852]
Deactivation
Normal recasting while Susanoo is active deactivates the entire manifestation.

Preserve existing cooldown behavior.

Transition Restrictions
Evolution transitions must not:

- Refresh the transformation duration.
- Restore magical energy.
- Reset cooldowns.
- Refill defensive capacity.
- Reset damage tracking.
- Generate free mastery.
- Bypass activation restrictions.

Preserve the original activation timestamp.

Apply the selected stage's ongoing upkeep requirements.

Validate available energy before advancing to a more expensive manifestation.

17. Susanoo Stage I — Rib Cage
Identity
A compact defensive spiritual skeleton surrounding the player's torso.

Stage I contains no:

- Arms.
- Skull.
- Weapons.
- Wings.
- Offensive Susanoo attacks.

Gameplay

[T17-P0853]
- Blocks qualifying incoming attacks.
- Allows ordinary movement.
- Allows ordinary spellcasting.
- Uses existing casting energy.
- Earns mastery through successful defensive blocks.

Preserve existing damage classification and protection restrictions.

Geometry
Generate a three-dimensional skeletal rib cage.

Construct the ribs using curved procedural meshes.

Each rib should:

- Begin near the player's back.
- Curve outward around the torso.
- Extend forward.
- Taper toward its endpoint.
- Possess visible thickness.
- Remain individually recognizable.

Use a compact spiritual spinal anchor behind the torso where necessary to support the rib
geometry.

Do not render a complete humanoid skeleton at this stage.

Material
Use:

- Dark-violet internal regions.
- Translucent purple surfaces.
- Bright lavender emissive edges.
- Independently animated internal energy layers.
- Subtle apparent material depth.
- Directional energy flow along the ribs.

The ribs should resemble concentrated spiritual bone rather than flat purple lines.

Idle Animation
The rib cage remains centered on the player.

[T17-P0854]
Individual ribs subtly expand and contract.

Spiritual currents continuously travel along the skeletal geometry.

The manifestation follows player orientation without excessive rotation or jitter.

Activation
   1. Spiritual energy gathers behind the player's torso.
   2. The skeletal anchor manifests.
   3. Individual ribs grow outward.
   4. The ribs curve around the player.
   5. Internal energy begins circulating.
   6. The completed defensive structure stabilizes.

Defensive Impact
When an attack is successfully blocked:

- Illuminate the affected ribs.
- Generate a localized purple pressure ripple.
- Briefly deform nearby skeletal surfaces.
- Release a small number of spiritual fragments.
- Return the rib cage to its stable state.

The visual effect must correspond to a successful server-side block.

Deactivation
The ribs retract or separate into luminous spiritual fragments.

Remove the defensive state and all associated geometry.

18. Susanoo Stage II — Partial Skeletal
Identity
A defensive rib cage with one large articulated skeletal arm.

[T17-P0855]
Reuse the existing Veilbound Susanoo implementation wherever possible.

Gameplay
- Increased defensive coverage.
- Existing skeletal arm attacks.
- Increased Susanoo-specific melee reach.
- Ordinary player movement.
- Mastery through successful blocks and skeletal arm attacks.

Preserve existing Stage II attack functionality and animations.

Geometry
Retain the Stage I rib cage.

Add:

- Enlarged shoulder anchor.
- One articulated skeletal upper arm.
- Elbow joint.
- Forearm.
- Wrist.
- Skeletal hand.
- Individually defined fingers where appropriate.

The arm should appear connected to the spiritual skeleton rather than floating independently
beside the player.

Arm Material
Use the shared Susanoo spiritual material.

Generate:

- Dark-violet internal bone regions.
- Bright emissive boundaries.
- Animated spiritual currents.
- Layered translucent surfaces.
- Concentrated energy around joints.

Internal energy should travel from the shoulder toward the hand during attacks.

[T17-P0856]
Idle Animation
The arm rests beside the rib cage.

Use subtle joint movement and controlled spiritual circulation.

During player movement, the arm follows the manifestation's orientation.

Attack Animation
Synchronize the skeletal arm with existing Susanoo melee attack behavior.

Use articulated shoulder, elbow and wrist transformations.

Generate curved spiritual motion trails following the animated hand.

On a successful impact:

- Produce a localized spiritual flash.
- Generate a curved pressure surface.
- Release a small number of spiritual fragments.

Do not create additional damaging hits from cosmetic trails.

Evolution Animation
When advancing from Stage I:

   1. Preserve the existing rib cage.
   2. Concentrate spiritual energy near the shoulder.
   3. Manifest the upper arm.
   4. Assemble the forearm and hand.
   5. Connect the joints through spiritual currents.
   6. Stabilize the completed arm.

Do not dissolve and recreate the entire rib cage during evolution.

19. Susanoo Stage III — Complete Skeletal
Identity

[T17-P0857]
A complete skeletal upper-body avatar.

This stage should represent a substantial visual evolution rather than merely adding another
arm.

Gameplay
- Improved defensive coverage.
- Increased Susanoo-specific attack reach.
- Two independently animated skeletal arms.
- Alternating attack animations.
- Mastery through successful blocks and Susanoo-specific attacks.

Geometry
Retain and expand previous components.

Add:

- Complete spinal column.
- Enlarged rib cage.
- Shoulder girdle.
- Second skeletal arm.
- Neck.
- Manifested skull.
- Defined jaw.
- Recessed spiritual eye sockets.

The upper body should have a coherent skeletal silhouette.

Skull
Construct a recognizable spiritual skull using actual three-dimensional geometry.

Include:

- Brow.
- Eye sockets.
- Cheek structure.
- Jaw.
- Defined cranial shape.

Generate concentrated lavender-white light within the eye sockets.

[T17-P0858]
The skull follows the avatar's orientation.

Use limited independent head movement where compatible with the existing animation system.

Arms
Both arms must have independent animation controllers.

Support:

- Resting poses.
- Alternating attacks.
- Defensive reactions.
- Movement adjustments.
- Recovery animations.

Do not simply mirror every animation simultaneously.

Material
Increase spiritual material depth and internal energy intensity.

Generate visible currents traveling:

- Along the spine.
- Through the ribs.
- Into the shoulders.
- Along both arms.
- Toward the skull.

Use layered animated surfaces to make the skeleton appear filled with spiritual energy.

Evolution Animation
When advancing from Stage II:

   1. Expand the existing rib cage.
   2. Extend the spinal column.
   3. Assemble the second shoulder and arm.
   4. Manifest the neck.
   5. Assemble the skull and jaw.
   6. Illuminate the eye sockets.
   7. Synchronize the completed upper-body animation state.

[T17-P0859]
20. Susanoo Stage IV — Armored Susanoo
Acquisition
Automatically unlock at Susanoo M4 after Stage III has been unlocked.

Identity
A fully manifested armored upper-body spiritual avatar.

The skeleton becomes surrounded by spiritual tissue and layered armor.

Gameplay
- Improved defensive strength.
- Increased Susanoo-specific attack reach.
- Manifested spiritual sword.
- Manifested spiritual shield.
- Sword-generated energy crescents.
- Directional shield protection.

Preserve ordinary player casting unless explicitly restricted by existing Susanoo behavior.

Spiritual Tissue
Construct spiritual tissue over the Stage III skeletal framework.

Use:

- Defined shoulder mass.
- Upper-arm formations.
- Forearm formations.
- Chest structure.
- Back structure.
- Neck and facial formations.

The spiritual tissue should follow the underlying skeleton.

Use semi-translucent purple material with visible internal energy currents.

[T17-P0860]
Do not completely obscure all underlying skeletal detail.

Armor
Add layered spiritual armor over the tissue.

Include:

- Chest armor.
- Shoulder plates.
- Forearm guards.
- Layered waist armor.
- Armored head formation.
- Defined helmet silhouette.

The armor should belong to the spiritual avatar, not the player's ordinary body.

Preserve the player's original skin and equipped armor.

Armor Material
Use a distinct material from skeletal bone.

Skeletal regions:

- More translucent.
- Bright internal energy.
- Clearly defined emissive boundaries.

Armor regions:

- Denser dark-purple surfaces.
- Brighter beveled edges.
- Animated internal spiritual patterns.
- Layered apparent depth.
- Controlled material distortion.

Avoid making the avatar entirely opaque or uniformly emissive.

Spiritual Sword
Manifest a recognizable three-dimensional spiritual sword.

Include:

[T17-P0861]
- Defined grip.
- Guard.
- Blade ridge.
- Tapered blade.
- Emissive cutting boundary.
- Animated internal spiritual currents.

The sword must remain attached to the avatar's animated hand.

Generate thick curved energy crescents during qualifying sword attacks.

The crescent's gameplay dimensions must correspond to its resolved server-side geometry.

Do not create independent damage from cosmetic sword trails.

Spiritual Shield
Manifest a large spiritual shield attached to the opposite arm.

Use:

- Curved defensive surface.
- Defined geometric silhouette.
- Layered spiritual plating.
- Bright outer boundaries.
- Animated internal energy patterns.

Directional protection must use the resolved defensive orientation.

Successful shield blocks generate localized surface ripples and spiritual flashes.

Do not treat every visible shield surface as an independent defensive charge.

Evolution Animation
When advancing from Stage III:

   1. Preserve the complete skeletal upper body.
   2. Generate spiritual currents along the skeleton.
   3. Manifest spiritual tissue over the bones.
   4. Assemble armor plates in sequence.
   5. Manifest the sword in one hand.
   6. Manifest the shield on the opposite arm.
   7. Illuminate armor boundaries.
   8. Stabilize the armored avatar.

[T17-P0862]
21. Susanoo Stage V — Perfect Susanoo
Acquisition
Automatically unlock at Susanoo M5 after all previous stages have been unlocked.

Identity
A complete giant armored spiritual avatar with full-body locomotion and flight.

Perfect Susanoo must be the culmination of every previous evolution.

Gameplay
- Complete full-body manifestation.
- Increased defensive strength.
- Increased Susanoo-specific attack reach.
- Large spiritual sword.
- Large spiritual shield.
- Sweeping energy attacks.
- Wing-supported flight.
- Full-body movement animations.

Use existing casting energy.

Do not introduce another resource system.

Full-Body Geometry
Expand the armored upper body into a complete avatar.

Add:

- Pelvis.
- Hip joints.
- Thighs.
- Knees.
- Lower legs.
- Ankles.

[T17-P0863]
- Feet.
- Full lower-body armor.
- Large spiritual wings.

The avatar must maintain coherent humanoid proportions.

Do not simply scale the Stage IV upper body and place static legs beneath it.

Legs and Locomotion
Implement articulated leg geometry.

Support:

- Standing.
- Walking.
- Running.
- Jumping.
- Takeoff.
- Airborne movement.
- Hovering.
- Landing.

The avatar's feet should respond to the resolved player movement and terrain position.

Use smooth animation blending.

Do not create physical entities for individual limbs.

Perfect Armor
Expand the Stage IV armor into a complete spiritual armor set.

Include:

- Enlarged shoulder armor.
- Defined helmet.
- Layered chest armor.
- Waist plates.
- Thigh protection.
- Knee guards.
- Shin armor.
- Armored feet.
- Articulated forearm guards.

[T17-P0864]
Use multiple independently animated armor components.

Armor should move with the underlying avatar skeleton.

Spiritual Wings
Manifest two large spiritual wings behind the avatar.

Construct the wings from several articulated structural segments and curved spiritual surfaces.

Each wing contains:

- Defined structural supports.
- Large translucent purple surfaces.
- Bright lavender boundaries.
- Animated internal energy currents.
- Tapered outer segments.
- Detached spiritual filaments.

The wings should appear as part of the spiritual avatar rather than ordinary vanilla elytra.

Wing Animation
Standing

Wings remain partially folded behind the avatar.

Takeoff

Wings extend outward and generate a downward spiritual pressure formation.

Forward Flight

Wings angle backward and stretch slightly along the movement direction.

Turning

Individual wings adjust independently.

Hovering

Wings perform controlled slow movement.

Landing

[T17-P0865]
Wings extend to stabilize the avatar before returning to their resting pose.

Perfect Sword
Generate a larger and more elaborate version of the Stage IV sword.

Use:

- Thick three-dimensional blade geometry.
- Defined central ridge.
- Multiple animated material layers.
- Concentrated spiritual energy along the edge.
- Long curved motion trails.

Sweeping attacks generate large spiritual crescents.

The actual damage area must match the resolved attack parameters.

Perfect Shield
Expand the shield into a substantial spiritual defensive structure.

Use layered geometric surfaces, articulated attachment and localized impact deformation.

Preserve directional protection.

Ground Pressure Effects
During qualifying grounded movement:

- Generate expanding spiritual pressure rings.
- Produce small cosmetic dust formations.
- Generate subtle environmental distortion.

Do not destroy terrain merely because Perfect Susanoo is walking.

Respect existing block destruction rules.

Flight
Enable flight while Stage V is active.

Reuse existing flight infrastructure.

[T17-P0866]
Track flight ownership so Susanoo only removes flight that it granted.

Do not disable unrelated flight abilities when Perfect Susanoo ends.

Preserve collision, world-border and protected-area restrictions.

Evolution Animation
When advancing from Stage IV:

   1. Preserve the armored upper body.
   2. Expand the spiritual spinal structure downward.
   3. Manifest the pelvis.
   4. Assemble the skeletal legs and feet.
   5. Generate spiritual tissue around the lower body.
   6. Assemble lower-body armor.
   7. Expand the upper-body armor.
   8. Manifest the wing supports.
   9. Extend the spiritual wing surfaces.
   10.Enlarge the sword and shield.
   11.Generate an expanding spiritual pressure formation.
   12.Stabilize the complete avatar.

22. Susanoo Balancing Profiles
Use centralized configurable stage profiles.

The following values are recommended initial balancing defaults, not replacements for
confirmed existing values without an audit.

                   Attribute               Stage I Stage II Stage III Stage IV Stage V

       Approximate manifestation height 2.5 blocks 4 blocks 6 blocks 8 blocks 16 blocks

       Defensive damage reduction         25%       40%      50%         65%   80%

[T17-P0867]
       Susanoo melee damage
                                            1.0×     1.5×    2.0×       2.5×   4.0×
       multiplier

       Susanoo attack reach                 Normal   5 blocks 7 blocks 9 blocks 16 blocks

       Ground movement speed                100%     100%    95%        90%    80%

       Energy upkeep multiplier             1.0×     1.25×   1.5×       2.0×   3.0×

       Flight                               No       No      No         No     Yes

Stage I does not possess offensive Susanoo attacks.

The Stage I melee multiplier must not be interpreted as an additional player melee bonus.

Apply defensive modifiers through the existing Susanoo protection system rather than stacking
conflicting damage reduction implementations.

Preserve existing defensive exclusions.

Do not automatically apply Susanoo melee multipliers to unrelated spells.

Use playtesting to establish final balancing.

23. Susanoo Mastery
All five stages share one mastery track.

                     Active
                                           Qualifying mastery actions
                     stage

                I             Successful defensive blocks

                II            Successful blocks and skeletal arm attacks

[T17-P0868]
                III          Successful blocks and skeletal arm attacks

                IV           Successful shield blocks and sword attacks

                             Successful shield blocks and Perfect Susanoo
                V
                             attacks

Do not grant mastery merely for:

- Activating Susanoo.
- Advancing evolution stages.
- Standing inside the manifestation.
- Flying without qualifying mastery actions.
- Generating cosmetic effects.

Use existing mastery credit intervals and thresholds where compatible.

Prevent multiple mastery credits from individual limbs, weapon trails or secondary effects
belonging to one attack.

Encounter Thresholds
When Susanoo reaches M2:

- Queue the Stage II encounter.
- Cap further mastery progression until completion.

When Susanoo reaches M3:

- Queue the Stage III encounter.
- Cap further mastery progression until completion.

After Stage III is unlocked, ordinary mastery progression may continue to M5.

24. Modular Rendering Architecture
Do not create five completely independent Susanoo renderers.

[T17-P0869]
Implement a modular renderer with reusable skeletal, tissue, armor, weapon and wing
components.

Suggested architecture:

  None
  SusanooManager

  SusanooProgression

  SusanooStage

  SusanooStageProfile

  SusanooCombatController

  SusanooEncounterManager

  SusanooAnimationController

  SusanooRenderer

          RibCageMesh

          SpineMesh

          SkullMesh

          ShoulderMesh

          ArmMesh

          HandMesh

          PelvisMesh

          LegMesh

          FootMesh

          SpiritualTissueMesh

          ArmorMesh

[T17-P0870]
       SwordMesh

       ShieldMesh

       WingMesh

Inspect the actual project architecture before selecting final class names.

Reuse existing Susanoo components wherever possible.

Component Availability
                                 Component            I   II   III IV V

                                                    Ye Ye Ye Ye Ye
                          Rib cage
                                                    s s s s s

                                                          Ye Ye Ye Ye
                          One skeletal arm          No
                                                          s s s s

                                                               Ye Ye Ye
                          Second skeletal arm       No No
                                                               s s s

                          Complete spine and                   Ye Ye Ye
                                                    No No
                          skull                                s s s

                                                                  Ye Ye
                          Spiritual tissue          No No No
                                                                  s s

                                                                  Ye Ye
                          Upper-body armor          No No No
                                                                  s s

                                                                  Ye Ye
                          Sword and shield          No No No
                                                                  s s

[T17-P0871]
                                                                       Ye
                           Pelvis and legs            No No No No
                                                                       s

                                                                       Ye
                           Lower-body armor           No No No No
                                                                       s

                                                                       Ye
                           Wings                      No No No No
                                                                       s

Evolution stages enable additional components and adjust their proportions.

Preserve existing component animation states during evolution transitions.

25. Skeletal Geometry
Use actual three-dimensional meshes for skeletal components.

Do not substitute particle clouds, flat billboards or simple rectangular outlines for the spiritual
skeleton.

Ribs
Generate curved tapered meshes with visible cross-sectional thickness.

Spine
Use articulated vertebra-like segments connected through spiritual energy.

Arms and Legs
Use independent upper and lower limb meshes connected through animated joints.

Hands
Use recognizable skeletal hand geometry.

[T17-P0872]
Finger animation may be simplified according to rendering performance requirements.

Skull
Use a dedicated procedural or reusable model mesh with defined facial structure.

Armor
Use layered surfaces with beveled edges, visible thickness and independent transformations.

All components must share a coherent avatar coordinate system.

26. Shared Susanoo Material System
Inspect the existing rendering systems, including the technical principles demonstrated by
Divergent Fist.

Potential references include:

- DivergentFistLayer.
- PortalMaterials.
- SpellMaterials.
- SpellSurfaces.
- SpellVisuals.
- Existing Susanoo rendering.
- Existing transformation animation systems.

Verify actual source names before implementation.

Material Layers
Use a shared spiritual material containing:

Internal Layer

Dark-violet regions with independently animated spiritual currents.

Intermediate Layer

Translucent purple material providing visible apparent depth.

[T17-P0873]
Outer Layer

Bright lavender emissive boundaries and localized energy flow.

Detached Geometry

Thin spiritual filaments and small fragments generated during activation, attacks and impacts.

Material Animation
Support:

- Directional spiritual energy flow.
- Independently animated internal layers.
- View-dependent apparent depth.
- Variable emission.
- Localized impact illumination.
- Procedural surface deformation.
- Smooth interpolation.
- Configurable material colors.

Avoid excessive additive blending.

Maintain visible dark internal regions so the geometry retains volume and structure.

Distortion
Distinguish between:

- Internal material parallax.
- Surface deformation.
- Actual scene refraction.

Use actual scene refraction only where supported by the rendering pipeline.

Do not describe internal shader distortion as environmental refraction unless the scene is
genuinely being sampled and distorted.

27. NPC Susanoo Color Profiles
Use shared geometry with configurable material profiles.

[T17-P0874]
                                                            Secondary
                         Variant     Primary material
                                                             material

                     Player Susanoo Deep purple         Lavender-white

                     Susanoo Ninja Violet               Pale purple

                     Fire Ninja     Crimson             Orange-red

                     Advanced Ninja Blue-violet         Blue-white

Do not create separate mesh implementations solely to change colors.

NPC variants should reuse the appropriate evolution geometry and animation architecture.

28. Animation Architecture
Use a shared animation controller supporting:

- Activation.
- Idle.
- Movement.
- Melee attacks.
- Sword attacks.
- Shield blocks.
- Defensive reactions.
- Evolution transitions.
- Flight.
- Deactivation.

Maintain separate component transformations for articulated limbs, armor and wings.

Evolution Continuity
When advancing stages:

[T17-P0875]
- Preserve existing geometry.
- Preserve existing component orientation.
- Interpolate changes in scale.
- Assemble new components.
- Blend into the new animation state.

Do not despawn and recreate the entire avatar.

Do not restart the transformation duration.

Attack Synchronization
Use server-authoritative attack events.

Synchronize:

- Attack identifier.
- Active evolution.
- Animation start tick.
- Attack direction.
- Resolved attack dimensions.
- Impact timing.

Render the appropriate animation client-side.

Do not resolve damage based exclusively on client-side mesh positions.

29. Collision and Gameplay Geometry
The player remains the controlling entity.

Do not create separate physical entities for individual Susanoo components.

Keep avatar rendering dimensions separate from the player's ordinary collision dimensions
unless an explicit existing mechanic requires otherwise.

Large Susanoo stages must not automatically allow players to:

- Pass through walls.
- Bypass protected areas.
- Attack invalid targets through solid terrain.
- Ignore world borders.

[T17-P0876]
- Escape unrelated movement restrictions.

Use server-side attack volumes corresponding to the animated manifestation.

Preserve existing block destruction and PvP rules.

Avoid repeated damage from overlapping limb or weapon geometry.

30. Shared Casting Architecture
Integrate Susanoo into the existing casting pipeline.

Recommended sequence:

   1. Validate Sharingan acquisition.
   2. Validate Susanoo acquisition.
   3. Determine the requested activation or evolution action.
   4. Validate the highest unlocked evolution.
   5. Validate cooldown and available energy.
   6. Resolve the selected stage profile.
   7. Validate movement and environmental restrictions.
   8. Commit the successful activation or transition.
   9. Apply the appropriate defensive and combat state.
   10.Synchronize the active manifestation.
   11.Execute the appropriate animation.
   12.Award mastery only through qualifying gameplay events.

Use stable identifiers for temporary attribute modifiers.

Do not stack modifiers from multiple Susanoo stages.

When advancing stages, replace the previous stage's modifiers with the new profile.

31. Persistent Effect Cleanup
Remove temporary Susanoo state when:

- The transformation expires.
- The player deactivates it.

[T17-P0877]
- The player dies.
- The player disconnects.
- The player changes dimensions.
- The required supporting state becomes invalid.

Clean up:

- Skeletal geometry.
- Spiritual tissue.
- Armor.
- Weapons.
- Wings.
- Temporary defensive state.
- Temporary attribute modifiers.
- Susanoo-owned flight.
- Active attack animations.
- Temporary pressure effects.
- Invalid targeting state.

Preserve permanent evolution unlocks and mastery except where encounter failure explicitly
requires a reset.

32. Multiplayer Synchronization
Keep the following server-authoritative:

- Sharingan acquisition.
- Ability unlocks.
- Mastery.
- Kamui mastery time.
- Encounter scheduling.
- Encounter ownership.
- Encounter completion.
- Encounter failure.
- Highest unlocked Susanoo stage.
- Active Susanoo stage.
- Energy consumption.
- Cooldowns.
- Defensive protection.
- Attack damage.

[T17-P0878]
- Flight state.

Synchronize sufficient parameters for clients to reconstruct visuals.

Include:

- Entity identifier.
- Active evolution.
- Material profile.
- Activation timestamp.
- Animation state.
- Evolution transition timing.
- Avatar orientation.
- Attack identifier.
- Defensive impact direction.
- Flight animation state.
- Deterministic visual seed.

Do not transmit individual mesh vertices, skeletal component positions or cosmetic fragments
every tick.

33. Rendering Performance
Perfect Susanoo may occupy a substantial portion of the screen.

Use:

- Distance-based mesh resolution.
- Frustum culling.
- Component visibility checks.
- Reusable mesh buffers.
- Material batching.
- Partial-tick interpolation.
- Deterministic animation seeds.
- Configurable skeletal subdivisions.
- Configurable armor subdivisions.
- Configurable wing resolution.
- Bounded translucent material layers.
- Configurable cosmetic particle limits.

[T17-P0879]
Reduce distant avatar complexity.

Do not alter gameplay collision or damage based on visual quality settings.

Test multiple simultaneous Perfect Susanoo manifestations.

Avoid unnecessary mesh reconstruction when only animation transforms change.

34. Player Data Migration
Preserve existing:

- Sharingan implantation state.
- Intangibility unlocks.
- Phase Drop unlocks.
- Kamui unlocks.
- Ability mastery.
- Existing Susanoo unlocks.
- Legitimate dimensional storage.

Existing players who have already unlocked the original Susanoo must retain access to its
equivalent Stage II manifestation.

Do not require those players to repeat Stage I or Stage II encounters.

Reconcile existing mastery with the new evolution requirements.

If an existing player possesses mastery above M3 but has not completed the new Stage III
encounter, preserve their mastery while preventing access to later evolution stages until the
missing encounter is completed.

Do not silently erase legitimate mastery during migration.

Evaluate automatic Sharingan unlocks after migration.

Migration must be:

- Server-authoritative.
- Backward-compatible.
- Idempotent.
- Safe across repeated logins.
- Safe across server restarts.

[T17-P0880]
35. Veil Codex Integration
Rebuild the Sharingan Technique Path.

Display:

- Rogue Ninja acquisition.
- Uchiha Eye drop chance.
- Eye implantation.
- Intangibility acquisition.
- Intangibility mastery objective.
- Phase Drop acquisition.
- Phase Drop mastery objective.
- Kamui acquisition.
- Kamui mastery time.
- Susanoo encounter requirements.
- Encounter failure penalties.
- Susanoo mastery.
- All five evolution stages.
- Permanently unlocked evolution.
- Current evolution.
- Evolution controls.
- Perfect Susanoo flight.

Remove obsolete Rift Pin prerequisites.

Susanoo Evolution Preview
Provide an evolution preview within the single Susanoo ability entry.

Allow the player to inspect each stage's:

- Appearance.
- Geometry.
- Acquisition requirements.
- Defensive properties.
- Offensive capabilities.
- Energy upkeep.
- Movement modifiers.
- Flight availability.

[T17-P0881]
Locked stages should display their missing requirements.

Do not create five separate spellbook entries.

Encounter Status
Display relevant progression states:

- Mastery requirement incomplete.
- Encounter pending.
- Encounter active.
- Encounter completed.
- Evolution unlocked.

Do not mark an encounter complete merely because its mastery requirement has been reached.

36. Configuration
Centralize configurable values for:

- Kamui mastery time thresholds.
- NPC ability cooldowns.
- NPC ability damage.
- Encounter enemy health.
- Encounter spawn validation.
- Susanoo stage dimensions.
- Susanoo defensive modifiers.
- Susanoo attack damage.
- Susanoo attack reach.
- Movement modifiers.
- Energy upkeep.
- Sword crescent geometry.
- Shield protection parameters.
- Flight parameters.
- Evolution animation timing.
- Material colors.
- Mesh resolution.
- Cosmetic distortion.
- Particle limits.

Preserve existing values where no replacement has been specified.

[T17-P0882]
Report all newly introduced balancing constants.

> Manual acceptance/report section relocated to `manual/17-sharingan.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

38. Implementation Order
    1. Audit existing Sharingan handlers.
    2. Audit Rogue Ninja spawning and loot.
    3. Audit existing Kamui mastery.
    4. Audit existing Susanoo rendering and combat.
    5. Implement the dedicated Rogue Ninja entity.
    6. Implement NPC-compatible spellcasting.
    7. Update Uchiha Eye acquisition.
    8. Update implantation behavior.
    9. Implement sequential automatic ability unlocks.
    10.Implement Kamui time-based mastery.
    11.Implement reusable ninja encounter architecture.
    12.Implement encounter failure and retry behavior.
    13.Implement separate Susanoo mastery and evolution state.
    14.Implement Stage I.
    15.Adapt existing Susanoo as Stage II.
    16.Implement Stage III.
    17.Implement Stage IV.
    18.Implement Stage V.
    19.Implement Shift Cast evolution controls.

[T17-P0885]
   20.Implement modular procedural geometry.
   21.Implement shared spiritual materials.
   22.Implement continuous evolution animations.
   23.Implement Perfect Susanoo locomotion and flight.
   24.Complete multiplayer synchronization.
   25.Complete persistent effect cleanup.
   26.Implement player-data migration.
   27.Update the Veil Codex.
   28.Compile the project.
   29.Perform progression, combat, rendering and regression testing.

Do not unnecessarily rewrite functioning systems.

39. Final Implementation Directive
Implement Sharingan as a cohesive ocular mastery and evolution discipline.

Its progression must move from Uchiha Eye acquisition through Intangibility, Phase Drop, Kamui
and dedicated rival ninja encounters.

Susanoo must remain one evolving ability with five physically distinct manifestations.

Each evolution must introduce recognizable new geometry and functionality rather than merely
increasing size or damage.

Stage I represents defensive skeletal protection.

Stage II introduces the first articulated skeletal arm.

Stage III manifests the complete skeletal upper body.

Stage IV develops spiritual tissue, armor, sword and shield.

Stage V manifests the complete Perfect Susanoo avatar with full-body movement and flight.

Use actual procedural geometry, layered animated materials, articulated components,
continuous evolution animations and synchronized gameplay effects.

Do not introduce additional Sharingan abilities, resources or transformations.

[T17-P0886]
After implementation, compile the project and report:

- Modified source files.
- Rogue Ninja entity implementation.
- NPC spellcasting architecture.
- Uchiha Eye acquisition.
- Revised Sharingan progression.
- Kamui mastery implementation.
- Encounter scheduling.
- Encounter failure behavior.
- Susanoo evolution architecture.
- All five evolution implementations.
- Casting controls.
- Procedural geometry.
- Material and shader changes.
- Animation architecture.
- Perfect Susanoo flight.
- Configurable balancing constants.
- Multiplayer synchronization.
- Persistent effect cleanup.
- Player-data migration.
- Veil Codex changes.
- Compilation results.
- Completed tests.
- Remaining limitations.
- Architectural conflicts.
- Deviations from this specification.

Perfect Susanoo — Player Core
Integration
Override the previous Perfect Susanoo player positioning specification.

Core Positioning
While Stage V Susanoo is active, position the player inside a spiritual core located in the center
of the avatar's upper torso.

The player must not remain at the avatar's feet.

[T17-P0887]
For the proposed 16-block-tall manifestation, position the core approximately 11 blocks above
the avatar's ground origin. Calculate the final offset from the avatar's actual skeletal proportions.

Core Geometry
Construct a dedicated spiritual chamber inside the chest.

The core should contain:

- A translucent spherical spiritual membrane.
- Multiple independently rotating energy rings.
- Inward-moving spiritual currents.
- Bright purple energy flowing outward into the avatar's limbs.
- A visible suspended player.
- Protective spiritual armor surrounding the chamber.

The core should appear to be the central source of energy sustaining the entire manifestation.

Avatar Coordinate System
Separate the following positions:

- Avatar ground origin.
- Player core position.
- Avatar skeletal joint positions.
- Camera position.
- Server-side attack and collision volumes.

The player remains the authoritative controlling entity.

Calculate the avatar's position relative to the player's core position rather than rendering the
entire avatar above the player.

Movement
Translate player movement inputs into full-body avatar locomotion.

Keep the player suspended inside the core during walking, running, jumping, hovering and
flight.

Synchronize the core with the animated torso.

Prevent ordinary player movement animations from making the player appear to walk inside the
chamber.

[T17-P0888]
Camera
Implement a dedicated Perfect Susanoo camera profile.

- First-person view originates from the core.
- Third-person view dynamically moves backward to accommodate the complete avatar.
- Preserve camera collision handling.
- Restore the original camera configuration upon deactivation.

Evolution Transition
When evolving from Stage IV to Stage V:

   1. Concentrate spiritual energy around the player.
   2. Manifest the spiritual core.
   3. Gradually elevate the player.
   4. Expand the avatar around the core.
   5. Manifest the pelvis, legs and feet beneath the player.
   6. Complete the lower-body armor.
   7. Manifest the wings.
   8. Stabilize the complete avatar.

Preserve the existing upper-body geometry throughout the transition.

Combat and Collision
Resolve Susanoo attacks from the appropriate animated avatar components rather than the
player's suspended position.

Maintain server-authoritative collision checks for movement, attacks and core positioning.

Prevent the elevated core position from allowing players to bypass terrain, protected boundaries
or unrelated movement restrictions.

Deactivation
When Perfect Susanoo expires or is deactivated:

- Dissolve the spiritual avatar progressively.
- Lower the player toward a validated safe position.
- Prevent transformation-related fall damage during the controlled descent.
- Remove Susanoo-owned flight and movement modifiers.
- Restore ordinary player movement and camera behavior.

[T17-P0889]
Handle death, disconnection and dimension changes safely.

Technical Constraints
- Do not create a separate rideable entity unless required by the existing architecture.
- Do not create physical entities for individual avatar components.
- Synchronize the avatar origin and core offset to clients.
- Preserve existing mastery, energy consumption, duration and cooldown.
- Prevent evolution transitions from refreshing transformation resources.
- Apply core positioning exclusively to Stage V.
- Preserve Stages I–IV as previously specified.

Final Sharingan Implementation
Clarifications
Integrate these requirements into the existing Sharingan specification rather than implementing
them as independent systems.

Perfect Susanoo Coordinate Architecture
Stages I–IV use the player's ordinary position as the manifestation origin.

Stage V uses a separate avatar origin and a model-defined core attachment point.

Maintain the following independent values:

- Avatar root position.
- Avatar orientation.
- Player core attachment position.
- Animated skeletal joint transforms.
- Ground contact position.
- Camera position.
- Server-authoritative combat volumes.

The core attachment point must follow the animated chest structure.

Do not simply translate the existing Susanoo renderer downward while leaving its gameplay
systems unchanged.

Core Position Validation

[T17-P0890]
Before allowing Stage V activation:

- Validate sufficient space for the player's elevated position.
- Validate the elevation path.
- Validate terrain collision.
- Validate world borders.
- Validate applicable movement restrictions.
- Validate available casting energy.

If the transition cannot be completed safely, retain Stage IV without resetting duration,
cooldowns or defensive capacity.

Player Rendering
Render the actual player inside the spiritual core.

Preserve:

- Player skin.
- Equipped armor.
- Held items.
- Player orientation.
- Appropriate casting animations.

Suppress ordinary walking and running animations while the player is suspended inside the
core.

The avatar's legs must perform locomotion animations instead.

Core Material
The core must use actual three-dimensional geometry rather than a particle sphere.

Construct it from:

- A translucent outer spiritual membrane.
- Independently rotating internal rings.
- Curved inward-flowing spiritual ribbons.
- Animated violet material layers.
- Concentrated lavender emissive regions.
- Energy channels extending into the avatar's spine, shoulders and limbs.

Keep the player visible through the core membrane.

[T17-P0891]
Avoid excessive transparency layers that obscure the player or create unnecessary rendering
overhead.

Grounded Locomotion
Calculate grounded movement relative to the avatar's feet rather than the player's elevated
position.

The player must remain suspended inside the chest during movement.

Support:

- Standing.
- Walking.
- Running.
- Turning.
- Jumping.
- Uneven terrain traversal.
- Takeoff.
- Flight.
- Landing.

Use terrain-aware foot positioning where practical.

Do not allow the elevated player position to bypass ordinary grounded movement restrictions.

Camera and Targeting
First-person camera positioning must originate from the spiritual core.

Third-person camera distance must account for the full manifestation dimensions.

Ensure the avatar's translucent geometry does not unnecessarily obstruct the controlling
player's view.

Resolve ordinary player spell origins separately from Susanoo weapon attack origins.

Susanoo sword attacks originate from the animated weapon geometry, while ordinary spells
preserve their existing casting behavior unless explicitly overridden.

Defensive Architecture
Perfect Susanoo must use the existing Susanoo defensive system.

[T17-P0892]
The chest core, armor plates, wings and limbs must not create independent defensive charges.

Do not introduce separate health bars for individual avatar components.

Do not grant additional defensive capacity merely because the manifestation has more
geometry.

Safe Deactivation
When Stage V ends, determine a valid player return position beneath or near the avatar.

Lower the player safely while the manifestation dissolves.

If the original return position becomes obstructed, search for a nearby valid position.

Prevent transformation-related fall damage during the controlled descent without granting
permanent fall damage immunity.

Remove only movement, flight and camera modifications owned by Susanoo.

Multiplayer Synchronization
Synchronize:

- Avatar root position.
- Avatar orientation.
- Core attachment offset.
- Active evolution.
- Locomotion state.
- Flight state.
- Animation timing.
- Evolution transition progress.
- Attack identifiers.
- Material profile.

Reconstruct skeletal animations and procedural geometry client-side.

Do not transmit individual mesh vertices every tick.

Additional Acceptance Tests
Verify that:

- Stage V places the player inside the chest core.

[T17-P0893]
- The player remains inside the core throughout movement and flight.
- Stage V cannot elevate players through solid terrain.
- Failed Stage V transitions retain Stage IV.
- Avatar feet respond correctly to terrain.
- First-person and third-person cameras function correctly.
- Sword attacks originate from the correct avatar components.
- Ordinary spellcasting remains functional.
- Deactivation returns the player safely to the ground.
- Disconnecting cannot leave permanent movement or flight modifiers.
- Other clients correctly render the player inside the core.
- Multiple simultaneous Perfect Susanoo manifestations remain performant.

Preserve all previously specified Sharingan progression, encounter requirements, mastery
objectives, evolution controls and migration behavior.
