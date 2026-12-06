# Phase 05 — applicable production blueprints

Exact source excerpts, layout compacted. Read only relevant sections. Neighboring boundary-page text is retained for continuity; it is not permission to implement another phase early. Individual phase gameplay and approved overrides govern. Consult the adjacent source pages if a blueprint crosses a boundary.

## Tab 18 — npc-entities

Source: `../../overhaul/18-npc-entities.md`. Pages 903–905, 929–930, 985–987, 1010–1011.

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

[T18-P0904]
50 HP.

Appearance

Replace the ordinary drowned appearance with a water-infused humanoid guardian.

Use:

- Dark blue-green physical body.
- Translucent water formations around the forearms.
- Coral-like shoulder structures.
- Aquatic fins along the head and back.
- Pale cyan eyes.
- A rotating water formation inside the chest.
- Flowing ribbon-like material around the lower body.

Its swimming animation should use its arms, legs and fins.

Abilities

- Water Bullets.
- Water Pillar.
- Basic melee attacks.

Passives

Aquatic Body

- Unlimited underwater breathing.
- Increased underwater movement.
- No ordinary underwater movement penalties.

Water Affinity

- Water techniques use the appropriate environmental source.
- No physical bottle inventory is required for the NPC.

Combat behavior

Prefer underwater combat.

Maintain medium range while using Water Bullets.

Use Water Pillar to disrupt approaching targets.

Do not repeatedly force players into indefinite vertical displacement.

[T18-P0905]
Rewards

Preserve Tide Pearl and other legitimate drops.

14. Gale Spider
Classification

Early Wind-associated supernatural creature.

Health

35 HP.

Appearance

Replace the ordinary spider model with an atmospheric arachnid.

Use:

- Eight elongated articulated legs.
- Pale gray and silver physical segments.
- Translucent mint-colored joints.
- A compact compressed-air core.
- Curved wind currents surrounding the abdomen.
- Several small luminous eyes.
- Thin aerodynamic leg geometry.

Its legs should animate independently during climbing, jumping and landing.

Abilities

- Air Gust.
- Short Updraft-assisted jumps.
- Basic lunging melee attack.

Passives

Feather Body

- Immune to ordinary fall damage.
- Improved aerial control.

Atmospheric Step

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

[T18-P0986]
Dimensions

- Height: 2.0 blocks.
- Shoulder width: 0.7 blocks.
- Texture: 128 × 128.

Silhouette

An aquatic humanoid with streamlined limbs and coral formations.

Geometry

Construct:

- Narrow aquatic head.
- Three backward-facing fins on the head.
- Small cheek fins.
- Segmented torso.
- Recessed chest cavity.
- Coral shoulder structures.
- Translucent forearm shells.
- Webbed hand geometry.
- Long calf fins.
- Three articulated dorsal fins.
- Two flowing waist ribbons.

Coral formations should use branching angular geometry.

Do not use ordinary drowned clothing as the primary body design.

Palette

- Deep ocean: #123D49
- Teal: #236B72
- Aquatic blue: #329EBA
- Coral: #719A9B
- Cyan: #73E9F3
- Foam: #D8FFFF

Materials

Use opaque blue-green skin.

Use translucent water shells around the forearms.

[T18-P0987]
The chest contains a rotating water formation with layered flow textures.

Animation

- Slow fin movement during idle.
- Streamlined horizontal swimming posture.
- Alternating arm and leg strokes.
- Water Bullets originate from the palms.
- Water Pillar uses a downward-facing hand gesture.
- Waist ribbons follow swimming direction.

99. Gale Spider
Dimensions

- Body length: 1.2 blocks.
- Maximum leg span: 2.4 blocks.
- Standing height: approximately 0.9 blocks.
- Texture: 128 × 128.

Silhouette

A lightweight atmospheric arachnid with long angular legs and a compact suspended abdomen.

Geometry

Construct:

- Small angular head.
- Four paired luminous eyes.
- Narrow thorax.
- Oval segmented abdomen.
- Eight legs.
- Three articulated segments per leg.
- Thin tapered feet.
- Translucent joint connectors.
- Central atmospheric core.

Use a minimum of 24 independently articulated leg segments.

Palette

- Pale gray: #C4D0D0
- Silver: #8EA2A7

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

[T18-P1011]
- Deep teal: #226F7C
- Foam white: #D6FFFF

Animation

Use controlled swimming and hovering motions appropriate to its actual movement capabilities.

Water Prison forms around the target through the existing ability handler.

Do not use a permanent decorative prison around the caster.

118. Gale Spirit
Dimensions

- Visual height: 2.5 blocks.
- Shoulder width: 0.8 blocks.
- Texture: 128 × 128.

Geometry

Construct:

- Translucent humanoid head.
- Floating silver face plates.
- Upper torso.
- Detached shoulder armor.
- Articulated arms.
- Compressed atmospheric core.
- Tapered vortex lower body.
- Four curved airflow ribbons.

The lower body should consist of layered rotating tapered meshes.

Do not use an ordinary humanoid leg model.

Palette

- Silver: #BFCFD2
- Pale mint: #B0F2DF
- Wind blue: #75C7D4
- Core white: #F0FFFF

Animation

## Tab 19 — transformation-standards

Source: `../../overhaul/19-transformation-standards.md`. Pages 1082–1086.

[T19-P1082]
Do not permanently cover the player with armor or a giant aura.

Storm presentation

When the corresponding approved cosmetic or transformed state is active:

- Expand the primary Jet Stream ribbons.
- Add two curved shoulder currents.
- Add a thin rotating atmospheric ring behind the torso.
- Increase internal material movement.
- Introduce controlled pressure distortion.

Palette

- White: #F2FFFF
- Storm silver: #A8BCC8
- Cyan: #76C9E5
- Pale blue: #C4E7F5

Compatibility

Permanent progression must remain unlocked regardless of whether optional cosmetic effects
are displayed.

Do not implement Tempest Sovereign as a new independently timed transformation unless
specified by the Wind gameplay document.

PART VIII — WATER AND STEAM FORM
BLUEPRINTS
48. Primordial Tide — Liquid State
Rendering classification

Player overlay.

Primary identity

A player surrounded by physically shaped liquid armor and circulating water.

[T19-P1083]
Preserve the underlying player model.

Eyes

Add restrained cyan illumination.

Do not replace the entire face.

Limb armor

Construct translucent water shells around:

- Both forearms.
- Both upper arms where appropriate.
- Both lower legs.

Use curved armor-like surfaces with irregular flowing edges.

Recommended surface offset: 0.04–0.1 blocks.

The shells must possess actual thickness and curvature.

Torso ribbons

Construct two independently circulating water ribbons around the torso.

Recommended width: 0.15–0.22 blocks.

Recommended radial offset: 0.25–0.45 blocks from the torso center, adjusted to avoid excessive
clipping.

Material

Use:

- Deep blue internal layers.
- Cyan moving surface patterns.
- Turquoise flow.
- White foam-like edge highlights.
- Subtle reflective-style shading.

Palette

- Deep water: #145D8C
- Ocean blue: #278FB8
- Cyan: #4BD8EC

[T19-P1084]
- Turquoise: #57E0D0
- Foam: #D9FFFF

Activation

- Water gathers around the feet.
- Liquid streams rise along the limbs.
- Forearm and lower-leg shells form.
- Torso ribbons begin circulating.
- Eyes illuminate.

Idle

Water continuously flows through the shells.

Do not use a stationary transparent blue armor texture.

Movement

Ribbons stretch and deform slightly in the direction opposite movement.

Casting

Liquid visually channels toward the active technique origin.

Do not temporarily remove the entire form during every cast.

First person

Display translucent water around the forearms.

Maintain visibility through the material.

49. Primordial Tide — Vapor State
Rendering classification

Player overlay.

Primary identity

A high-pressure steam state with a lighter and more diffuse silhouette than Liquid.

Geometry

[T19-P1085]
Construct:

- Two primary shoulder plumes.
- Thin vapor shells around the forearms.
- Thin vapor shells around the lower legs.
- Two intermittent pressure rings.
- Small upward-moving steam ribbons.

Shoulder plumes should extend approximately 0.25–0.45 blocks above the shoulders.

Material

Use multiple translucent layers with different flow speeds.

The interior should appear denser than the outer surface.

Avoid relying exclusively on vanilla cloud particles.

Palette

- Steam white: #F0F7FA
- Vapor gray: #AABFC8
- Pale cyan: #A5E3ED
- Internal blue: #70A8BD

State transition

When switching from Liquid:

- Existing liquid surfaces break into flowing streams.
- Streams become increasingly translucent.
- Steam plumes emerge.
- Pressure rings stabilize.
- Liquid armor disappears.

Reverse the process when returning to Liquid.

Use the state-transition duration established by the Water specification.

Do not restart the awakening or refresh its duration.

Idle

Steam rises continuously.

Pressure rings appear intermittently.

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

## Tab 20 — technique-vfx-standards

Source: `../../overhaul/20-technique-vfx-standards.md`. Pages 1176–1182.

[T20-P1176]
- Large atmospheric ribbons move inward.
- Pressure rings contract.
- Internal airflow density increases.

Compression:

- Dense spherical or ellipsoidal pressure formation.
- Multiple independently moving internal layers.
- Restrained spatial distortion.

Collapse:

- Expanding atmospheric pressure shell.
- Outward directional currents.
- Dedicated dissipation.

Awakened:

- Apply the approved radius.
- Render the actual six secondary tornadoes.

61. Wind passives and forms
Aerodynamic and Feather Body should use localized feedback only when appropriate.

Jet Stream and Tempest Sovereign follow Tab 19.

PART VIII — WATER AND STEAM
TECHNIQUE BLUEPRINTS
62. Shared Water material
Palette:

- Deep blue: #145C8A
- Ocean blue: #258FBB
- Cyan: #4AD7ED
- Turquoise: #58DECE
- Foam highlight: #DFFFFF

[T20-P1177]
Use:

- Translucent curved geometry.
- Independently moving internal liquid layers.
- Apparent internal depth.
- Directional surface movement.
- White foam-like edges.
- Restrained reflective-style highlights.

Water should not resemble blue fire.

Use selective emissivity for supernatural currents, not uniformly luminous water.

63. Water Bullets
Construct small concentrated liquid spheres.

Use:

- Rounded geometry.
- Internal circulating liquid.
- Slight deformation during travel.
- Short liquid trail.
- Curved splash geometry on impact.

Awakened:

- Render the approved projectile count.
- Preserve the actual damage distribution.

64. Waterlung
Use restrained visual feedback:

- Small curved water currents near the player.
- Subtle bubble-like geometry.
- Brief activation effect.

Do not create a permanent opaque helmet or full-body aura.

65. Water Summon
Construct:

[T20-P1178]
- Small converging liquid streams.
- A localized water formation.
- Brief transfer animation toward the appropriate item or origin.

Do not create additional world water through cosmetic geometry.

66. Water Walking
Construct thin curved liquid surfaces beneath the feet.

Use:

- Animated internal water movement.
- Thin foam boundaries.
- Short-lived surface ripples.

Awakened:

- Render the approved wider temporary platforms.
- Match actual support geometry.

67. Water Pillar
Construct a vertical liquid column.

Use:

- Deformed cylindrical shell.
- Rising internal currents.
- Curved surface ribbons.
- White foam near active boundaries.

Awakened:

- Render the actual three pillar formations.

68. Water Tentacles
Construct spline-based liquid appendages.

Use:

- Stable curved centerlines.
- Tapered cross-sections.

[T20-P1179]
- Independent movement.
- Internal directional liquid flow.
- Defined attachment origins.

Awakened:

- Render the approved four appendages.
- Maintain independent animation.

69. Water Prison
Construct a three-dimensional liquid enclosure.

Use:

- Deformed spherical geometry.
- Multiple internal liquid layers.
- Moving curved surface currents.
- Translucent boundaries.

Keep trapped entities visible.

Awakened:

- Follow the authoritative moving prison behavior.

70. Tidal Wave
Construct a curved advancing water front.

Use:

- Defined wave crest.
- Curved liquid body.
- Forward-moving internal currents.
- Foam-like crest geometry.
- Trailing liquid surfaces.

Do not represent the wave as a flat blue wall.

Awakened:

- Apply the approved dimensions.

[T20-P1180]
71. Shared Steam material
Palette:

- Steam white: #F1F7FA
- Vapor gray: #AABFC8
- Pale cyan: #A5E4EE
- Pressure blue: #72A9BF

Use:

- Multiple translucent vapor layers.
- Soft internal density variation.
- Directional pressure movement.
- Irregular boundaries.
- Restrained distortion.

Steam should generally remain less emissive than concentrated Ki or Lightning.

72. Steam Beam
Construct a concentrated cylindrical pressure stream.

Use:

- Dense pale internal core.
- Independently animated vapor shells.
- Directional internal flow.
- Irregular outer vapor wisps.
- Dedicated impact expansion.

Emissive profile: E1–E2, depending on the established supernatural appearance.

Awakened:

- Increase visual density according to the approved variant.

73. Split Beam
Reuse the Steam Beam material.

Construct independent beam origins and directions.

Synchronize their actual rotation.

[T20-P1181]
Awakened:

- Render the approved four-beam configuration.
- Preserve shared gameplay hit handling.

74. Steam Veil
Construct a bounded three-dimensional vapor volume.

Use:

- Multiple curved translucent surfaces.
- Independent internal flow.
- Soft irregular boundaries.
- Controlled visibility.

Do not use hundreds of opaque particles to approximate a cloud.

Awakened:

- Follow the caster and approved dimensions.

75. Pressure Release
Construct an expanding spherical pressure shell.

Use:

- Concentrated initial vapor region.
- Curved expanding surfaces.
- Directional internal movement.
- Restrained distortion.

Awakened:

- Render the approved three sequential pressure waves.

76. Oceanic Collapse
Convergence:

- Multiple large liquid ribbons.
- Inward-moving water surfaces.
- Concentrated spherical liquid formation.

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
