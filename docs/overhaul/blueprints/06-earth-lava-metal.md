# Phase 06 — applicable production blueprints

Exact source excerpts, layout compacted. Read only relevant sections. Neighboring boundary-page text is retained for continuity; it is not permission to implement another phase early. Individual phase gameplay and approved overrides govern. Consult the adjacent source pages if a blueprint crosses a boundary.

## Tab 18 — npc-entities

Source: `../../overhaul/18-npc-entities.md`. Pages 906–907, 930–931, 988–989, 1012–1013.

[T18-P0906]
- Increased movement and jumping capability.
- No permanent unrestricted flight.

Combat behavior

Frequently reposition.

Use Air Gust to create distance.

Perform readable jumping attacks rather than repeatedly teleporting.

Rewards

Preserve Phase Thread and existing legitimate drops.

15. Runebone Skeleton
Classification

Early supernatural ranged enemy.

Health

60 HP.

Appearance

Create a dedicated skeletal construct.

Use:

- Ivory bone segments.
- Engraved supernatural markings.
- Dark stone or metallic joint connectors.
- A luminous spiritual core.
- Floating rune fragments around the shoulders.
- A distinctive angular skull.
- Independently animated fingers and jaw.

Use muted violet and spiritual blue energy.

Abilities

- Existing compatible Runebone ranged technique.

[T18-P0907]
- Basic spiritual projectile.
- Short defensive spiritual barrier where appropriate.

Reuse actual registered abilities rather than introducing an obtainable new discipline.

Passives

Construct Body

- Preserve appropriate undead immunities.
- Reduced ordinary knockback.

Rune Stability

- Moderate resistance to interruption during short casting animations.

Combat behavior

Maintain ranged combat distance.

Use defensive effects only when approached.

Do not continuously maintain a barrier.

Rewards

Preserve Rune Bone and existing legitimate drops.

PART II — HOLLOW ENTITIES
16. Masked Hollow
Classification

Early-to-mid spiritual enemy.

Health

65 HP.

Appearance

[T18-P0930]
34. Windshorn Spire — Gale Spirit
Classification

Wind trial enemy.

Health

65 HP.

Appearance

Create a floating atmospheric creature.

Use:

- Translucent humanoid upper body.
- Curved silver armor fragments.
- Compressed wind core.
- Tapered vortex lower body.
- White eyes.
- Rotating airflow ribbons.

Abilities

- Air Gust.
- Air Fist.
- Updraft.
- Air Vortex.

Passives

- Controlled hovering.
- Fall damage immunity.

Preserve existing Windshorn Spire progression.

35. Briar Archive — Geological Sentinel
Classification

Earth-associated trial construct.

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

[T18-P0988]
- Dark joints: #4D6669
- Mint: #82E6CB
- White: #E9FFF9

Materials

Physical leg segments use opaque pale surfaces.

Joints use translucent mint energy.

The abdomen contains a rotating atmospheric sphere.

Animation

Use an alternating eight-legged locomotion cycle.

During jumps:

- Fold the legs inward.
- Extend the rear legs during acceleration.
- Spread the legs before landing.

Air Gust originates from the front of the atmospheric core.

100. Runebone Skeleton
Dimensions

- Height: 2.15 blocks.
- Shoulder width: 0.65 blocks.
- Texture: 128 × 128.

Silhouette

A narrow ancient skeletal construct assembled from engraved bones and dark connectors.

Geometry

Construct:

- Angular skull.
- Separate lower jaw.
- Six to eight paired rib sections.
- Segmented spine.
- Pelvis.

[T18-P0989]
- Two parallel forearm bones per arm.
- Two parallel lower-leg bones per leg.
- Articulated skeletal hands.
- Dark joint connectors.
- Floating rune fragments.
- Recessed spiritual chest core.

The rib cage must contain actual visible gaps.

Palette

- Ivory: #D8D2BA
- Bone shadow: #8F8A7C
- Connector gray: #34323D
- Rune violet: #9B77E7
- Spiritual blue: #7DBBFF

Animation

Use restrained skeletal movement.

The jaw opens slightly during casting.

Rune fragments rotate slowly around the shoulders.

The chest core brightens during ranged attacks.

PART XVI — HOLLOW ENTITY
BLUEPRINTS
101. Masked Hollow family
Create a shared Hollow material and animation framework.

All variants retain:

- Ivory mask.
- Dark supernatural body.
- Visible Hollow opening.
- Distinctive silhouette.

[T18-P1012]
- Constant controlled hovering.
- Lower vortex rotates continuously.
- Arms move independently.
- Airflow ribbons respond to direction changes.
- Air Fist gathers around the animated forearm.

119. Geological Sentinel
Dimensions

- Height: 2.8 blocks.
- Shoulder width: 1.4 blocks.
- Texture: 256 × 256.

Geometry

Construct:

- Broad stone torso.
- Recessed angular head.
- Heavy shoulder formations.
- Large segmented arms.
- Thick stone hands.
- Reinforced legs.
- Embedded mineral formations.
- Root-like connectors.
- Moss patches represented through textures and selected geometry.
- Floating stone fragments.

Palette

- Stone gray: #666761
- Dark stone: #383B39
- Moss: #667D43
- Root brown: #69513A
- Ochre energy: #D5A34B

Animation

- Heavy deliberate steps.
- Large torso rotations.
- Slow arm movement.
- Stone fragments briefly separate during attacks.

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

## Tab 20 — technique-vfx-standards

Source: `../../overhaul/20-technique-vfx-standards.md`. Pages 1182–1187.

[T20-P1182]
Compression:

- Dense internal water layers.
- Rotating liquid currents.
- Increasing pressure patterns.

Collapse:

- Large expanding water and pressure surfaces.
- Curved wave geometry.
- Foam-like boundaries.
- Dedicated dissipation.

Awakened:

- Apply approved dimensions and timing.
- Render the authorized lingering Steam Veil.

77. Water and Steam passives
Water Vapor and Steam Engine should not create permanent large visual effects.

Primordial Tide follows Tab 19.

PART IX — EARTH, LAVA AND METAL
TECHNIQUES
78. Shared Earth material
Earth techniques should retain the physical identity of their actual material.

Use:

- Sampled block textures.
- Appropriate biome tint.
- Irregular rock geometry.
- Defined mineral surfaces.
- Physical shading.
- Cosmetic dust and fragments.

[T20-P1183]
Do not make ordinary stone uniformly emissive.

79. Mud Wall
Construct a physically recognizable raised mud barrier.

Use:

- Irregular layered surfaces.
- Appropriate mud or soil texture.
- Formation animation rising from the ground.
- Small displaced cosmetic fragments.

Preserve authoritative terrain behavior.

80. Rock Throw
Construct an irregular three-dimensional rock projectile.

Use:

- Sampled source material.
- Angular physical geometry.
- Independent rotation.
- Small dust trail.
- Fragmenting impact effect.

Emissivity: E0 unless an approved supernatural mineral marking requires E1.

81. Stone Walk
Use actual approved terrain or platform behavior.

Add:

- Brief stone formation.
- Small cosmetic fragments.
- Localized surface dust.

Do not conceal platform boundaries.

82. Carve

[T20-P1184]
Use:

- Directional material displacement.
- Short-lived rock fragments.
- Localized dust.
- Clear visual alignment with the affected terrain.

Do not display destruction beyond the actual modified region.

83. Earth Prison
Construct an enclosing physical stone structure.

Use:

- Individually defined stone sections.
- Formation from the appropriate directions.
- Visible material texture.
- Controlled gaps where appropriate.

Preserve actual collision and restoration behavior.

84. Ore Extract
Use:

- Localized mineral illumination.
- Small moving fragments.
- Brief extraction animation.
- Appropriate source material.

Do not fabricate visible ore deposits that do not exist.

85. Ore Smelt
Use:

- Concentrated thermal material.
- Small molten highlights.
- Short-lived heat shimmer.
- Appropriate conversion animation.

86. Shared Lava material

[T20-P1185]
Palette:

- Volcanic crust: #211B1C
- Dark rock: #392B2A
- Molten red: #E13E17
- Orange: #FF7822
- Hot core: #FFD46A

Use opaque dark crust with genuinely emissive molten fractures.

Lava should not resemble ordinary Fire.

87. Lava Summon
Construct a localized molten formation.

Use:

- Dark crust boundaries.
- Animated molten interior.
- Emissive fractures.
- Restrained heat distortion.

88. Lava Walker
Use:

- Foot-centered molten surfaces.
- Dark crust formation.
- Brief glowing fractures.

Match actual platform and terrain behavior.

89. Lava Throw
Construct an irregular molten rock projectile.

Use:

- Physical volcanic shell.
- Animated emissive fractures.
- Molten interior.
- Small glowing droplets.
- Dedicated molten impact.

[T20-P1186]
90. Lava Carve
Construct a directional molten surface.

Use:

- Dark fractured edges.
- Moving orange internal material.
- Brief heat distortion.
- Appropriate displaced cosmetic debris.

91. Lava Prison
Construct an enclosing volcanic structure.

Use:

- Dark physical geometry.
- Moving molten fractures.
- Defined containment boundaries.
- Localized emissive illumination.

92. Floor Is Lava
Render the actual approved affected terrain.

Use:

- Animated molten surfaces.
- Dark crust islands where appropriate.
- Moving internal patterns.
- Restrained heat distortion.

Avoid generating unnecessary overlapping translucent geometry across every affected block.

93. Metal Summon Swords
Construct actual three-dimensional spiritual metal swords.

Use:

- Defined blade thickness.
- Angular edges.
- Metallic shading.

[T20-P1187]
- Appropriate handles.
- Restrained supernatural highlights.

Support:

- Initial formation.
- Suspended idle.
- Independent sword orientation.
- Authorized launch behavior.
- Approved orbiting state.
- Cleanup.

Do not use flat sword textures as the complete manifestation.

94. Earth-related passives
Geological Affinity, Stone Skin and Mineral Affinity should use restrained event-driven feedback.

Stone Skin may display localized mineral reinforcement where appropriate.

Do not introduce unapproved permanent armor or transformations.

PART X — LIGHTNING TECHNIQUES
95. Shared Lightning material
Palette:

- Electric blue: #387FFF
- Bright blue: #65B8FF
- Cyan: #A3E9FF
- Core white: #F5FCFF

Lightning must use genuinely luminous energy paths.

Construct:

- Bright central paths.
- Wider blue intermediate surfaces.
- Restrained outer glow.
- Independent branches.
