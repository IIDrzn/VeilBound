# Phase 08 — applicable production blueprints

Exact source excerpts, layout compacted. Read only relevant sections. Neighboring boundary-page text is retained for continuity; it is not permission to implement another phase early. Individual phase gameplay and approved overrides govern. Consult the adjacent source pages if a blueprint crosses a boundary.

## Tab 18 — npc-entities

Source: `../../overhaul/18-npc-entities.md`. Pages 931–932, 1013–1014.

[T18-P0931]
Health

100 HP.

Appearance

Create a heavy stone construct.

Use:

- Layered stone armor.
- Moss and root details.
- Ochre internal illumination.
- Large articulated arms.
- Embedded mineral formations.
- Floating fragments around damaged armor.

Abilities

- Rock Throw.
- Mud Wall.
- Basic heavy melee attacks.

Passives

- Strong knockback resistance.
- Moderate physical resistance.
- Slow movement.

Verify the actual Briar Archive reward association before changing its combat identity.

If the existing trial serves a different discipline, preserve that association and adapt the model
and abilities accordingly.

36. Centipede Nest — Centipede Spawn
Classification

Advanced Blood trial enemy.

Health

120 HP.

[T18-P0932]
Appearance

Replace the reused Gale Spider with a dedicated organic supernatural creature.

Use:

- Segmented dark crimson body.
- Articulated chitin plates.
- Multiple independently animated legs.
- Bright red seams.
- Curved supernatural appendages.
- Distinctive armored head.
- Organic movement along the body.

Avoid excessive visual clutter.

Abilities

- Blood Tendrils.
- Crimson Binding.
- Basic appendage attacks.

Passives

Organic Regeneration

- Suggested regeneration: 1 HP every 4 seconds while outside recent combat.
- No unrestricted healing during sustained damage.

Chitin Armor

- Moderate physical resistance.

Preserve Centipede Nest Trial requirements and Centipede acquisition.

37. Thunder Summit — Storm Guardian
Classification

Advanced Lightning trial enemy.

Health

150 HP.

[T18-P1013]
Verify the Briar Archive's actual discipline association before finalizing this model.

If the trial is not Earth-associated, adapt the design to its verified progression identity.

120. Centipede Spawn
Dimensions

- Body length: approximately 3.5 blocks.
- Body width: 0.75 blocks.
- Standing height: 0.7 blocks.
- Texture: 128 × 128 or 256 × 256.

Geometry

Construct:

- Angular armored head.
- Two short antennae.
- Ten articulated body segments.
- Overlapping dark chitin plates.
- One pair of articulated legs per body segment.
- Curved supernatural appendages.
- Crimson seams between segments.

Use a shared segment mesh with independent transforms.

Palette

- Chitin black: #241C24
- Dark crimson: #642B3E
- Crimson seams: #C92F4C
- Highlight red: #F05D72

Animation

Use a traveling wave along the body.

Each segment follows the previous segment with a small movement delay.

Leg movement should correspond to the body's travel direction.

Blood Tendrils originate from defined appendage attachment points.

Keep the design stylized and supernatural.

[T18-P1014]
121. Storm Guardian
Dimensions

- Height: 2.7 blocks.
- Shoulder width: 1.05 blocks.
- Texture: 256 × 256.

Geometry

Construct:

- Angular metallic head.
- Recessed illuminated eyes.
- Segmented dark chest armor.
- Blue-white central core.
- Detached shoulder plates.
- Large forearm assemblies.
- Floating electrical rings.
- Reinforced legs.
- Branching illuminated surface markings.

Palette

- Dark metal: #252C39
- Steel gray: #546577
- Electric blue: #448BFF
- Cyan: #75E2FF
- Core white: #F0FAFF

Animation

- Controlled upright posture.
- Electrical currents follow animated limbs.
- Lightning Fist concentrates around the forearm.
- Lightning Cloak produces directional electrical currents.
- Static Charge changes illumination intensity without changing the physical model.

## Tab 19 — transformation-standards

Source: `../../overhaul/19-transformation-standards.md`. Pages 1086–1088.

[T19-P1086]
Keep the player's physical silhouette readable.

Casting

Steam compresses toward the casting origin before expanding outward.

First person

Use thin vapor layers around the arms.

Reduce density near the camera.

PART IX — BLOOD EVOLUTION
BLUEPRINT
50. Centipede Evolution
Rendering classification

Localized appendage evolution.

Primary identity

An advanced version of the existing Centipede and Blood Tendrils appendages.

This is an evolution, not a full-body awakening.

Strict appearance restrictions

Do not add:

- Chest armor.
- Full-body chitin armor.
- Helmets.
- Body markings unrelated to existing appendages.
- Additional appendage count.
- Increased appendage dimensions.
- Unapproved physical player modifications.

Preserve the existing appendage count and scale.

[T19-P1087]
Attachment

Attach each appendage to its actual lower-back or existing anatomical origin.

The root must follow torso movement.

Geometry

Enhance existing appendages with:

- Overlapping chitin plates.
- Defined segment boundaries.
- Tapered terminal sections.
- Crimson seams.
- Improved curvature.
- Articulated joint movement.

Use the existing appendage length and gameplay reach.

Choose segment count according to that length.

Palette

- Chitin black: #241C24
- Dark crimson: #642B3E
- Blood red: #B52E49
- Seam highlight: #F05D72

Materials

Chitin remains primarily opaque.

Seams use localized illumination.

Use restrained supernatural material between selected segments.

Animation

Implement:

- Idle curling.
- Movement-following motion.
- Existing melee animation.
- Existing extension behavior.
- Existing retraction behavior.
- Smooth transition between attack and idle.

[T19-P1088]
Use a shared appendage animation controller.

Do not create duplicate independent attacks from overlapping Centipede and Blood Tendrils
visuals.

Mastery appearance

At the specified mastery milestone, apply the approved appendage refinement.

At Mastery V, remove the insanity visual effect as established by the Blood specification.

Do not remove or alter the underlying insanity mechanic unless separately specified.

PART X — LIGHTNING FORM BLUEPRINT
51. Lightning Ascension
Rendering classification

Player overlay.

Primary identity

A player whose body is surrounded by controlled blue-white electrical currents.

Do not add physical armor.

Eyes

Use a white-blue emissive eye layer.

Preserve the original facial geometry.

Electrical geometry

Create branching electrical paths around:

- Both forearms.
- Both upper arms.
- Both lower legs.
- Shoulders.

## Tab 20 — technique-vfx-standards

Source: `../../overhaul/20-technique-vfx-standards.md`. Pages 1191–1194.

[T20-P1191]
- Dedicated dissipation.

103. Lightning Ascension and Static Charge
Lightning Ascension follows Tab 19.

Static Charge may influence restrained visual intensity and branching density.

Do not reintroduce the removed Electrical Charge resource meter.

PART XI — BLOOD TECHNIQUES
104. Shared Blood material
Palette:

- Dark organic surface: #321D28
- Deep crimson: #72243B
- Blood red: #B52D49
- Bright seam: #EE6076

Use a combination of physical organic geometry and supernatural crimson energy.

Avoid graphic anatomical details.

Do not make every Blood surface fully emissive.

105. Crimson Edge
Construct a defined crimson spiritual blade or blade coating.

Use:

- Physical weapon silhouette.
- Thin supernatural cutting surface.
- Moving crimson internal channels.
- Localized emissive edges.

106. Blood Beam

[T20-P1192]
Construct a concentrated crimson energy stream.

Use:

- Dense dark-red internal core.
- Animated intermediate shell.
- Bright moving crimson currents.
- Defined beam geometry.
- Dedicated impact.

Emissive profile: E2–E3.

107. Blood Tendrils
Construct articulated spline-based appendages.

Use:

- Tapered geometry.
- Stable attachment roots.
- Independent movement.
- Dark organic surfaces.
- Localized crimson seams.

Follow the actual appendage count and reach.

108. Blood Binding
Construct curved supernatural restraint geometry around actual affected targets.

Use:

- Defined tendril paths.
- Controlled wrapping animation.
- Localized luminous seams.
- Appropriate release animation.

Do not display restraints after the authoritative effect ends.

109. Slicing Exorcism
Construct the approved curved crimson slash geometry.

Use:

[T20-P1193]
- Dense internal surface.
- Defined curved silhouette.
- Tapered endpoints.
- Moving crimson energy.
- Brief residual strands.

110. Bloom
Construct the approved expanding supernatural formation.

Use:

- Curved branching crimson surfaces.
- Layered internal material.
- Defined expansion timing.
- Dedicated dissipation.

Preserve the actual gameplay shape.

111. Centipede
Use the existing appendage architecture refined through Tab 19.

Construct:

- Articulated segments.
- Overlapping chitin plates.
- Defined joints.
- Localized crimson seams.
- Smooth curling and extension.

Do not introduce unapproved additional appendages or body armor.

112. Blood Regeneration
Use restrained localized crimson-to-pale healing currents.

Display healing feedback only when appropriate.

Do not introduce a permanent large aura.

[T20-P1194]
PART XII — CURSE TECHNIQUES
113. Shared Curse material
Use Divergent Fist as the direct technical reference.

Construct:

- Dark internal material.
- Multiple animated depth layers.
- Irregular luminous currents.
- Curved supernatural boundaries.
- Detached energy wisps.

Preserve technique-specific colors.

Do not recolor every Curse ability purple.

114. Cursed Energy
Use localized reinforcement effects around the appropriate limbs.

Use:

- Dark internal material.
- Restrained blue or approved cursed-energy currents.
- Short impact feedback.

Do not create an unapproved resource meter.

115. Divergent Fist
Preserve the existing visual implementation.

It is the primary benchmark.

Only modify it to resolve verified defects or integrate shared architecture without degrading its
appearance.

116. Black Flash
Render only when the actual passive activation occurs.
