# Phase 03 — applicable production blueprints

Exact source excerpts, layout compacted. Read only relevant sections. Neighboring boundary-page text is retained for continuity; it is not permission to implement another phase early. Individual phase gameplay and approved overrides govern. Consult the adjacent source pages if a blueprint crosses a boundary.

## Tab 18 — npc-entities

Source: `../../overhaul/18-npc-entities.md`. Pages 902–903, 928–929, 933–935, 958–959, 984–985, 1009–1010, 1015–1017, 1040–1041.

[T18-P0902]
                               Trial guardian 60–120 seconds
                               Awakening boss 90–180 seconds
                                              120–300
                               Endgame boss
                                              seconds

These targets assume a reasonably equipped player at the intended progression stage.

A perfected endgame player should be capable of defeating early enemies considerably faster.

Do not introduce automatic player-mastery-based health scaling.

PART I — ELEMENTAL ENEMIES
12. Cinder Zombie
Classification

Early Fire-associated supernatural enemy.

Health

40 HP.

Appearance

Replace the ordinary zombie appearance with a humanoid combustion revenant.

Use:

- Approximately 2.1-block height.
- Charcoal-black body.
- Irregular volcanic surface plates.
- Orange illuminated fractures.
- Bright amber eyes.
- A concentrated ember core inside the torso.
- Dark, partially detached shoulder plates.
- Small animated flames emerging from its joints.

The torso should contain visible internal illumination rather than a uniformly glowing texture.

Its hands should brighten when preparing a Fire technique.

[T18-P0903]
Abilities

- Fireball.
- Fire Palm.
- Basic melee attacks.

Use smaller and weaker Fire profiles than advanced player techniques.

Passives

Combustion Body

- Immune to ordinary environmental fire damage.
- Resistant to ordinary Fire techniques.
- Does not receive Black Flame immunity.

Ember Core

- Cosmetic internal illumination increases during casting.
- No automatic area damage.

Combat behavior

Approach targets at medium speed.

Use Fireball when the target is outside melee range.

Use Fire Palm when the target approaches closely.

Avoid repeated consecutive Fire Palm attacks.

Rewards

Preserve Ember Resin and other legitimate existing drops.

Preserve existing spawn conditions unless balancing identifies a necessary correction.

13. Tidebound Drowned
Classification

Early aquatic supernatural enemy.

Health

[T18-P0928]
- Strong knockback resistance.
- Controlled hovering.

Combat behavior

Preserve the existing shielded and exposed combat states.

Improve state-transition animations, attack anticipation and visual readability.

Rewards

Preserve Twin Anchor and Black Whip-related Observatory progression.

PART VI — ELEMENTAL AND
SPECIALIZED TRIAL ENTITIES
32. Lantern Crypt — Cinder Revenant
Classification

Fire trial enemy.

Health

60 HP.

Appearance

Use an advanced Cinder Zombie model variant.

Add:

- Ancient charred armor.
- Larger ember core.
- Illuminated ribs.
- Dark ceremonial markings.
- Pronounced flames around the forearms.

Abilities

[T18-P0929]
- Fireball.
- Fire Palm.
- Flame Blade where appropriate to the trial.

Passives

- Ordinary fire immunity.
- Moderate Fire resistance.

Preserve the existing Lantern Crypt encounter and rewards.

33. Tidevault — Tide Guardian
Classification

Water trial enemy.

Health

75 HP.

Appearance

Use an aquatic humanoid construct with:

- Coral armor.
- Translucent blue limbs.
- Floating water formations.
- Pale cyan eyes.
- Large articulated fins.

Abilities

- Water Bullets.
- Water Pillar.
- Water Prison with bounded duration.

Passives

- Unlimited underwater breathing.
- Improved underwater movement.
- Moderate resistance to Water effects.

Preserve existing Tidevault progression.

[T18-P0933]
Appearance

Create an electrical humanoid construct.

Use:

- Dark metallic armor.
- Floating angular shoulder segments.
- Blue-white internal core.
- Branching illuminated fractures.
- Independently animated electrical currents.
- Bright white eyes.
- Electrical rings around the forearms.

Abilities

- Lightning Bolt.
- Chain Lightning.
- Lightning Fist.
- Lightning Cloak.

Passives

Electrical Body

- Moderate resistance to Lightning damage.

Static Accumulation

- Use a bounded NPC Static Charge profile.
- Enhanced casts follow the established Lightning mechanic.

Do not restore the removed Electrical Charge resource system.

Preserve Thunder Summit Trial and Kirin acquisition.

PART VII — FIRE AND WIND AWAKENING
BOSSES
38. Flame Avatar

[T18-P0934]
Classification

Black Flame evolution boss.

Health

500 HP.

Preserve the Fire specification's established health.

Appearance

The Flame Avatar should resemble a permanently manifested Black Infernal entity.

Use:

- Obsidian-black skeletal body.
- Visible violet illuminated fractures.
- Bright violet eyes.
- Concentrated spiritual core within the rib cage.
- Dark indigo and black flames.
- Lavender flame edges.
- Floating crown of approximately five to seven dark flame tendrils.
- Animated dark flame currents around the limbs.
- Layered internal supernatural materials.

The skeletal structure must be actual three-dimensional geometry.

Do not represent the boss through a recolored skeleton texture alone.

Abilities

- Black Fireball.
- Black Fire Palm.
- Black Flame Blade.
- Black Speed Demon.
- Black Flame Mirage.
- Black Fire Clone.
- Black Flame Shield.
- Black Super Nova.

Passives

Permanent Black Infernal Manifestation

[T18-P0935]
- Uses the established awakened Black Flame profiles.

Infernal Body

- Immune to ordinary fire and Black Flame damage.

Avatar Resource Policy

- Does not require player Heat generation or player mastery.
- Uses boss-specific cooldowns.

Phase I — 100–60%

Fireball, Flame Blade and Fire Palm.

Phase II — Below 60%

Introduce Fire Clone, Flame Shield and Speed Demon.

Phase III — Below 25%

Introduce Flame Mirage and Super Nova.

Preserve the maximum of four active clones.

Rewards

Permanently unlock Black Flame according to the Fire specification.

Preserve altar eligibility, retry rules and reward ownership.

39. Avatar of the Tempest
Classification

Tempest Sovereign evolution boss.

Health

450 HP.

Appearance

Create a translucent humanoid atmospheric entity.

[T18-P0958]
Use alternating skeletal attacks, electrical techniques and spatial repositioning.

Rewards

Unlock Susanoo Stage III.

Preserve the specified mastery reset consequences.

Do not introduce Stage IV or Stage V NPC encounters as additional player progression
requirements.

PART XII — SUMMONED AND AUXILIARY
ENTITIES
59. Fire Clone
Classification

Player- or NPC-summoned Fire entity.

Health

Suggested initial baseline: 20 HP per ordinary clone, subject to the established Fire ability
profile.

Appearance

Use:

- Charred skeletal silhouette.
- Orange illuminated fractures.
- Bright ember core.
- Animated flames around the body.

Black Flame clones use:

- Obsidian skeletal geometry.
- Violet illuminated fractures.
- Dark indigo flames.

[T18-P0959]
Abilities

Preserve the existing Fire Clone attack behavior.

Passives

- Appropriate ordinary Fire resistance or immunity.
- Owner-aware targeting.
- Existing summon lifetime.

Preserve awakened clone counts and insufficient-Heat modifiers.

Do not grant ordinary progression rewards for defeating summoned clones.

60. Spiritual and elemental summons
Audit all remaining existing summoned entities.

Include any retained:

- Spiritual constructs.
- Elemental constructs.
- Shadow summons.
- Ability-created creatures.
- Temporary clones.
- Existing allied entities.

Give each summon an appropriate dedicated model or visually distinct shared model variant.

Preserve its:

- Owner.
- Lifetime.
- Health calculation.
- Damage calculation.
- Targeting.
- Summon limit.
- Existing ability modifiers.
- Cleanup conditions.

Do not assign ordinary enemy loot tables to summoned entities.

Do not introduce independent mastery tracks for summoned creatures.

[T18-P0984]
However, each major anime-inspired character must have:

- Individual body proportions.
- Individual face texture.
- Individual hair geometry.
- Individual clothing geometry.
- Individual equipment.
- Individual idle posture.
- Individual casting poses.
- Individual transformation components where applicable.

Sharing a skeleton does not justify sharing an identical appearance.

PART XV — ELEMENTAL ENTITY
BLUEPRINTS
97. Cinder Zombie
Dimensions

- Height: 2.1 blocks.
- Shoulder width: 0.85 blocks.
- Body depth: approximately 0.45 blocks.
- Texture: 128 × 128.

Silhouette

A broad humanoid combustion revenant with uneven volcanic armor and slightly hunched
shoulders.

Geometry

Construct:

- Angular charcoal head.
- Recessed eye sockets.
- Segmented neck.
- Dark torso framework.
- Five to seven irregular chest armor plates.

[T18-P0985]
- Recessed central ember cavity.
- Two partially detached shoulder plates.
- Articulated upper arms and forearms.
- Thick volcanic hands.
- Segmented legs.
- Heavy angular feet.

The chest plates should surround the ember cavity without covering it completely.

Use asymmetric volcanic plates across the arms and legs.

Palette

- Charcoal: #202024
- Obsidian: #111116
- Volcanic gray: #3B3739
- Ember orange: #FF681F
- Molten yellow: #FFC34D
- Core highlight: #FFF0B2

Materials

Physical volcanic surfaces remain opaque.

Fractures and eyes use emissive masks.

The chest core uses a recessed layered emissive sphere.

Small procedural flames emerge from shoulder gaps and forearm joints.

Animation

- Slight forward lean during idle.
- Slow uneven breathing motion.
- Heavy walking cycle.
- Fireball: right hand moves forward while its internal fractures brighten.
- Fire Palm: open hand extends outward with a short torso rotation.
- Hit reaction: armor fragments briefly separate and return.

Verification

The entity must resemble a volcanic construct even with all flames disabled.

98. Tidebound Drowned

[T18-P1009]
- Armor plates close around the core.
- Rings align into a protective formation.
- Geometric shell becomes visible.
- Core illumination remains visible through gaps.

Exposed state

- Armor plates separate.
- Rings change orientation.
- Central core becomes clearly visible.
- Shield surfaces disappear.

Animation

All visual transitions must correspond to actual encounter shield states.

Do not create decorative exposure that contradicts gameplay vulnerability.

PART XX — SPECIALIZED TRIAL ENTITY
BLUEPRINTS
116. Cinder Revenant
Dimensions

- Height: 2.35 blocks.
- Shoulder width: 0.95 blocks.
- Texture: 128 × 128.

Construction

Use the Cinder Zombie model family with additional dedicated geometry:

- Heavy ceremonial shoulder plates.
- Reinforced volcanic chest shell.
- Larger exposed ember cavity.
- Illuminated rib sections.
- Angular forearm armor.
- Crown-like head projections.

[T18-P1010]
- Dark ceremonial waist panels.

Palette

- Charcoal: #17171C
- Ancient volcanic stone: #3A3031
- Ember orange: #FF6324
- Molten gold: #FFB944
- Core white: #FFF1C6

Animation

Use a heavier locomotion cycle than the ordinary Cinder Zombie.

Flame Blade manifests from the animated weapon hand.

Forearm flames intensify during casting.

117. Tide Guardian
Dimensions

- Height: 2.4 blocks.
- Shoulder width: 0.9 blocks.
- Texture: 128 × 128.

Construction

Create a larger aquatic construct with:

- Coral helmet-like head geometry.
- Four prominent head fins.
- Layered coral chest armor.
- Translucent water limbs.
- Large forearm fins.
- Broad dorsal fin.
- Floating water rings.
- Recessed cyan core.

Palette

- Ocean blue: #174E68
- Coral gray: #799DA4
- Water cyan: #48CBEA

[T18-P1015]
PART XXI — AWAKENING AND
EVOLUTION BOSS BLUEPRINTS
122. Flame Avatar
Dimensions

- Height: 3.2 blocks.
- Shoulder width: 1.2 blocks.
- Maximum visual height including crown: approximately 4 blocks.
- Texture: 256 × 256.

Skeletal geometry

Construct an entirely dedicated skeletal model.

Include:

- Angular obsidian skull.
- Separate lower jaw.
- Deep eye sockets.
- Segmented cervical spine.
- Six to eight pairs of curved ribs.
- Visible sternum.
- Segmented spine.
- Skeletal pelvis.
- Separate upper-arm bones.
- Paired forearm bones.
- Articulated skeletal hands.
- Separate upper-leg bones.
- Paired lower-leg bones.
- Angular skeletal feet.

The rib cage must contain actual open spaces.

Do not place a solid torso cuboid behind the ribs.

Chest core

Place a layered supernatural sphere inside the rib cage.

Recommended diameter: 0.45 blocks.

[T18-P1016]
Construct:

- Near-black inner sphere.
- Rotating indigo energy layer.
- Violet internal currents.
- Lavender edge highlights.

Crown

Construct six independently animated flame tendrils.

Arrange them in an arc above and behind the skull.

Use curved procedural meshes.

Each tendril should have:

- Dark inner material.
- Violet intermediate layer.
- Lavender edge.
- Tapered tip.

Palette

- Obsidian: #101018
- Bone surface: #242332
- Dark flame: #090912
- Indigo: #29204F
- Violet: #7844CF
- Lavender: #C6A4FF

Materials

The skeleton remains opaque.

Fractures use localized emissive masks.

Black Flame uses dark non-additive inner layers with luminous outer edges.

Do not represent Black Flame as ordinary purple additive particles.

Animation

- Slow supernatural breathing through rib and shoulder movement.
- Crown tendrils move independently.
- Flames follow limb orientation.

[T18-P1017]
- Fireball forms in the palm.
- Flame Blade follows the weapon attachment.
- Super Nova uses a distinct full-body charging pose.

Phase appearance

Phase I:

- Stable crown.
- Restrained flame currents.

Phase II:

- Stronger forearm currents.
- Expanded chest illumination.

Phase III:

- Larger crown tendrils.
- More turbulent Black Flame.
- Increased internal core activity.

Do not add unapproved gameplay modifiers through these visual changes.

123. Avatar of the Tempest
Dimensions

- Height: 3.3 blocks.
- Shoulder width: 1.3 blocks.
- Maximum visual width including ribbons: approximately 3.8 blocks.
- Texture: 256 × 256.

Geometry

Construct:

- Translucent humanoid head.
- Floating ceremonial face plates.
- Bright white eyes.
- Hollow atmospheric torso.
- Compressed spherical core.
- Detached pale stone chest plates.
- Two floating shoulder assemblies.
- Articulated upper arms.

[T18-P1040]
Animation

- Both spiritual arms animate independently.
- Skull follows the manifestation's orientation.
- Rib cage follows the caster.
- Electrical currents remain attached to spiritual bones.
- Chidori originates from the physical hand unless the actual technique profile specifies a
        manifestation origin.

Do not introduce additional Stage IV or Stage V encounters.

PART XXVI — SUMMONS AND AUXILIARY
MODELS
143. Fire Clone
Dimensions

- Height: approximately 1.9 blocks.
- Texture: 128 × 128.

Geometry

Reuse a simplified version of the dedicated Infernal skeletal architecture.

Include:

- Charred skull.
- Separate jaw.
- Open rib cage.
- Segmented spine.
- Skeletal arms.
- Skeletal legs.
- Small chest core.

Reduce unnecessary geometry compared with the Flame Avatar.

Ordinary Fire palette

- Charcoal: #242126

[T18-P1041]
- Ember: #FF6D26
- Gold: #FFBD55

Black Flame palette

- Obsidian: #12111B
- Indigo: #30204E
- Violet: #8653D9

Animation

Use the actual clone movement and attack behavior.

All clones should use shared model assets and material variants.

Do not create separate full model resources for every individual summoned clone.

144. Training Dummy
Dimensions

- Height: 2.0 blocks.
- Shoulder width: 0.8 blocks.
- Texture: 128 × 128.

Geometry

Construct:

- Angular wooden head.
- Reinforced wooden torso.
- Metal support bands.
- Articulated arms.
- Reinforced legs or existing support stand.
- Circular spiritual measurement core.
- Small engraved measurement markings.

Palette

- Wood: #8A6847
- Wood shadow: #5D432F
- Metal: #69727B
- Spiritual blue: #64C7E7
- Core white: #D8F7FF

## Tab 19 — transformation-standards

Source: `../../overhaul/19-transformation-standards.md`. Pages 1074–1079.

[T19-P1074]
PART VI — FIRE FORM BLUEPRINTS
44. Infernal Manifestation
Rendering classification

Complete player model replacement.

Primary identity

A humanoid combustion skeleton whose physical structure is surrounded by turbulent orange
and golden flames.

The skeleton must remain visible through the flames.

Physical dimensions

Preserve the existing player collision dimensions.

Recommended visual body height: approximately 1.9–2.0 blocks.

Flames may extend beyond the physical body.

Skull

Construct:

- Angular charred skull.
- Recessed eye sockets.
- Separate lower jaw.
- Angular cheek geometry.
- Subtle surface fractures.
- Illuminated internal eye material.

Do not use an ordinary skeleton head with a recolored texture.

Torso

Construct:

- Segmented spine.
- Sternum.
- Six to eight paired rib sections.
- Skeletal shoulder attachments.

[T19-P1075]
- Open spaces between ribs.
- Pelvis.

Use actual curved or angular rib geometry.

Do not place a solid torso cuboid behind the ribs.

Limbs

Construct:

- Separate upper-arm bones.
- Paired forearm bones.
- Skeletal hands.
- Separate thigh bones.
- Paired lower-leg bones.
- Angular skeletal feet.

All limb geometry must follow player animations.

Chest core

Place a supernatural combustion core inside the rib cage.

Recommended diameter: 0.25–0.35 blocks.

Use:

- White-yellow central core.
- Rotating golden internal layer.
- Orange turbulent outer layer.
- Localized emissive highlights.

Palette

- Charcoal: #211D20
- Bone shadow: #111014
- Bone highlight: #494043
- Flame red: #D63A16
- Flame orange: #FF721E
- Flame gold: #FFC34A
- Core white: #FFF2C2

Flame geometry

Construct independent flame shells around:

[T19-P1076]
- Skull.
- Upper torso.
- Left forearm.
- Right forearm.
- Left lower leg.
- Right lower leg.

Use tapered curved surfaces with animated internal material flow.

Recommended flame extension:

- Head: 0.3–0.5 blocks.
- Shoulders: 0.15–0.3 blocks.
- Forearms: 0.1–0.25 blocks.
- Lower legs: 0.1–0.2 blocks.

Activation

Normalized sequence:

- 0–20%: Embers gather around limbs and chest.
- 20–50%: Flame surfaces expand and obscure the transition to skeletal geometry.
- 50–75%: Rib cage, skull and limbs become fully visible.
- 75–90%: Chest core ignites.
- 90–100%: Flame surfaces stabilize and a cosmetic pressure ring dissipates.

The sequence must align with actual activation behavior.

Idle

- Slow chest-core rotation.
- Subtle skeletal breathing.
- Continuous upward flame movement.
- Small independent ember wisps.
- Restrained heat distortion.

Movement

Flame surfaces bend opposite the player's movement direction.

Footstep embers remain cosmetic.

Do not ignite terrain through decorative footsteps.

Technique response

[T19-P1077]
Fire techniques draw visible currents toward their relevant attachment points.

Super Nova charging concentrates the flame mantle toward the chest and hands.

First person

Render skeletal forearms and hands.

Retain readable weapon and item placement.

Reduce flame geometry near the camera.

Acceptance

The form must remain recognizable as a detailed combustion skeleton with decorative particles
disabled.

45. Black Infernal Manifestation
Rendering classification

Complete player model replacement with a dedicated Black Flame material profile.

Primary identity

An obsidian skeletal entity surrounded by near-black supernatural flames with violet internal
currents.

This must be visually distinct from ordinary Infernal Manifestation.

Physical geometry

Reuse the compatible skeletal rig.

Modify the appearance with:

- Darker bone surfaces.
- More angular skull details.
- Violet fractures.
- Dark recessed eye sockets.
- Illuminated violet eyes.
- Dark internal chest core.

Crown

[T19-P1078]
Construct five to seven independently animated flame tendrils above and behind the skull.

Recommended default: six.

Each tendril should:

- Follow a curved centerline.
- Taper toward its endpoint.
- Possess a near-black interior.
- Contain moving indigo patterns.
- Have a restrained violet edge.

Recommended extension: 0.3–0.65 blocks above the skull.

Do not use a static solid crown.

Palette

- Obsidian: #101018
- Bone surface: #242332
- Dark flame: #080810
- Indigo: #29204F
- Violet: #7844CF
- Lavender: #C6A4FF

Chest core

Construct:

- Near-black inner sphere.
- Rotating indigo intermediate layer.
- Violet internal currents.
- Thin lavender edge illumination.

Flame material

Use a non-additive dark internal layer.

Add luminous edges separately.

The result should communicate black fire rather than ordinary purple fire.

Alternate-state transition

When switching between ordinary and Black Flame while transformed:

[T19-P1079]
- Preserve the active skeletal rig.
- Transition physical materials.
- Replace flame material profiles.
- Manifest or remove the crown.
- Transition eye and chest-core colors.

Do not restart the complete transformation animation.

Do not refresh duration or cooldown.

Idle

Black flames should move more slowly and densely than ordinary flames.

The crown tendrils move independently.

First person

Use obsidian skeletal hands with localized violet fractures.

Avoid large dark surfaces obstructing the camera.

PART VII — WIND FORM BLUEPRINTS
46. Jet Stream
Rendering classification

Player overlay.

Primary identity

A player surrounded by highly controlled atmospheric currents.

Preserve the physical player skin.

Do not introduce physical armor.

Geometry

Construct:

## Tab 20 — technique-vfx-standards

Source: `../../overhaul/20-technique-vfx-standards.md`. Pages 1166–1171.

[T20-P1166]
Visual timing must follow authoritative gameplay events.

Do not:

- Extend damage duration through lingering visuals.
- Trigger damage from animation completion.
- Display a successful hit before server confirmation.
- Restart cooldowns through visual transitions.
- Change projectile behavior through shader animation.

PART VI — FIRE TECHNIQUE
BLUEPRINTS
39. Shared Fire material
Use the detailed Fire specification as the primary authority.

Palette:

- Deep red: #A92B13
- Orange: #F5651C
- Amber: #FFB338
- Golden yellow: #FFDA73
- Concentrated core: #FFF3C5

Use turbulent combustion masks, independently moving internal layers, irregular flame
boundaries and upward material flow.

Ordinary Fire must visibly glow.

40. Fireball
Emissive profile: E2.

Construct:

- Concentrated spherical core.
- Animated intermediate combustion shell.
- Irregular outer flame geometry.
- Detached tapered flame wisps.

[T20-P1167]
- Directional travel trail.

The outer silhouette should deform continuously.

Use three to five internal sampling layers where appropriate.

Impact:

- Brief compressed core.
- Expanding curved flame front.
- Outward flame strands.
- Short dissipation.

Awakened:

- Apply the approved size multiplier.
- Increase visual shell complexity.
- Preserve recognizable spherical identity.

Black Flame:

- Near-black internal sphere.
- Indigo moving material.
- Violet emissive currents.
- Lavender edge illumination.
- Approved lingering field.

41. Flame Palm
Emissive profile: E2.

Construct a hand-centered combustion formation.

Use:

- Animated palm-attached flame shell.
- Short curved flame surfaces.
- Expanding directional pressure front.
- Tapered peripheral flames.

The effect must originate from the animated palm.

Awakened:

- Construct the approved 360-degree flame expansion.

[T20-P1168]
- Use a circular expanding front rather than duplicating the ordinary directional effect
      repeatedly.

42. Flame Blade
Emissive profile: E2.

Construct a curved three-dimensional flame crescent.

Use:

- Dense internal cutting surface.
- Turbulent intermediate flame layer.
- Irregular outer flame boundary.
- Tapered crescent endpoints.
- Detached flame strands.

Awakened:

- Apply the approved crescent dimensions.
- Add a secondary trailing curved surface.

Black Flame:

- Dark crescent interior.
- Violet moving currents.
- Approved residual trail.

43. Speed Demon
Emissive profile: E2.

Construct localized combustion shells around the legs.

Use:

- Ankle and lower-leg flame geometry.
- Movement-responsive flame extensions.
- Directional trails.
- Brief acceleration pressure rings.

Do not obscure the entire player with a generic fire aura.

Awakened:

[T20-P1169]
- Increase trail intensity and dimensions according to the approved movement variant.

Black Flame:

- Dark violet flame paths.
- Approved lingering path effects.

44. Mirage
Emissive profile: E1–E2.

Use:

- Brief heat distortion.
- Translucent flame-shaped afterimage.
- Curved energy separation.
- Short disappearance and reappearance effects.

Awakened:

- Align the visual relocation with the actual teleport destination.
- Use the approved downward Fireball variant.

Black Flame:

- Dark afterimage with violet internal currents.

45. Flame Clone
Emissive profile: E2.

Reuse the corresponding NPC and transformation model standards.

Construct a recognizable humanoid flame manifestation with:

- Articulated body.
- Visible skeletal structure where specified.
- Animated combustion surfaces.
- Localized emissive eyes.
- Appropriate attack animations.

Do not use an unmodified player-shaped orange translucent cube.

Awakened:

[T20-P1170]
- Render the approved four independent clones.
- Maintain independent animation state.

Black Flame:

- Dark skeletal material.
- Violet combustion.
- Approved defeat-related field.

46. Fire Shield
Emissive profile: E2.

Construct a curved defensive flame surface.

Use:

- Actual curved shell geometry.
- Animated internal combustion.
- Defined protected region.
- Tapered outer edges.
- Localized interception ripples.

Awakened:

- Render the approved rotating shield assemblies.
- Animate each independently.

Black Flame:

- Dark internal surface.
- Violet emissive boundaries.
- Approved retaliation effect.

47. Super Nova
Emissive profile: E4.

Construct a major layered combustion sphere.

Charging:

- Inward flame streams.
- Concentrated white-gold core.
- Rotating intermediate shells.

[T20-P1171]
- Increasing internal density.

Release:

- Large spherical geometry.
- Independently animated turbulent layers.
- Irregular outer flame tips.
- Secondary pressure surfaces.

Impact:

- Expanding combustion sphere.
- Curved outward energy fronts.
- Dedicated secondary ring where approved.
- Dissipating flame fragments.

Awakened:

- Apply the approved geometry multipliers.
- Preserve the authoritative secondary effect.

Black Flame:

- Near-black internal mass.
- Multiple indigo depth layers.
- Violet currents.
- Restrained lavender bloom.
- Approved lingering secondary ring.

48. Fire passives and transformations
Flame Resistance and Infernal Heart should use restrained localized feedback when relevant.

Do not create permanent large auras for ordinary passive ownership.

Infernal Manifestation and Black Infernal Manifestation follow Tab 19.

PART VII — WIND TECHNIQUE
BLUEPRINTS
