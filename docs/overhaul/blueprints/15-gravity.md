# Phase 15 — applicable production blueprints

Exact source excerpts, layout compacted. Read only relevant sections. Neighboring boundary-page text is retained for continuity; it is not permission to implement another phase early. Individual phase gameplay and approved overrides govern. Consult the adjacent source pages if a blueprint crosses a boundary.

## Tab 18 — npc-entities

Source: `../../overhaul/18-npc-entities.md`. Pages 952–953, 1033–1035.

[T18-P0952]
- Prevent duplicate medallion rewards.

Do not make Bankai capture depend on a new NPC rework achievement.

PART X — GRAVITY ENTITIES
54. Gravity Shrine Guardian
Classification

Advanced Gravity trial wave enemy.

Health

Suggested initial value: 100 HP.

Appearance

Replace the basic Wither Skeleton presentation with a dedicated gravitational skeletal guardian.

Use:

- Dark skeletal geometry.
- Heavy black stone armor.
- Violet internal fractures.
- Floating debris.
- Illuminated violet eyes.
- Small orbital formations around the shoulders.
- Large gravitationally suspended weapon.

Preserve its intended Wither Skeleton-related classification where required by existing
mechanics.

Abilities

- Gravity Grasp.
- Increase Gravity.
- Repel All where appropriate to wave difficulty.
- Heavy melee attacks.

Passives

[T18-P0953]
Gravity Adaptation

- Immune to the Gravity Shrine's environmental gravity penalty.

Gravitational Stability

- Strong knockback resistance.

Combat behavior

Maintain pressure within the shrine.

Use bounded gravitational control.

Do not introduce a separate Gravity Sovereign boss unless explicitly approved.

Preserve the established wave structure and Gravity Sovereign reward.

PART XI — SHARINGAN ENTITIES
55. Rogue Ninja
Classification

Rare advanced supernatural humanoid.

Health

Suggested initial value: 180 HP.

Appearance

Use the dedicated model established by the Sharingan specification.

Include:

- Dark shinobi clothing.
- Distinctive hairstyle.
- Forearm wraps.
- Shin wraps.
- Waist sash.

[T18-P1033]
Use angular tapered ice geometry rather than flat blue surfaces.

Palette

- Hair white: #F0F2F4
- Hair shadow: #B8C9D3
- Eye teal: #469C9C
- Robe black: #191C23
- Ice blue: #71C6E8
- Ice highlight: #D9F8FF
- Ice shadow: #3B83AE

Materials

Ice should use layered translucent surfaces with pale internal illumination.

Maintain visible crystalline edges.

Animation

- Wings unfold during Bankai activation.
- Wing segments respond to flight.
- Tail follows movement through segmented animation.
- Ice flowers float behind the character.
- Ice dragon originates from the corresponding sword attachment.

Preserve the original form.

Do not introduce the mature adult Bankai transformation.

PART XXIV — GRAVITY ENTITY
BLUEPRINT
137. Gravity Shrine Guardian
Dimensions

- Height: 2.65 blocks.
- Shoulder width: 1.05 blocks.

[T18-P1034]
- Texture: 128 × 128 or 256 × 256.

Geometry

Construct:

- Dark angular skull.
- Recessed violet eyes.
- Visible skeletal neck.
- Reinforced black stone chest armor.
- Segmented shoulder plates.
- Heavy forearm armor.
- Skeletal hands.
- Reinforced lower-leg armor.
- Floating gravitational weapon.
- Six to eight orbiting stone fragments.
- Small shoulder orbital formations.

Use an underlying skeletal framework rather than a recolored Wither Skeleton.

Palette

- Skeletal black: #18171E
- Stone: #302B3B
- Armor highlight: #51465F
- Gravity violet: #8154D0
- Deep indigo: #3D245F
- Core lavender: #C4A1F3

Animation

- Heavy grounded movement.
- Armor responds subtly to gravitational effects.
- Floating fragments orbit slowly.
- Gravity Grasp uses a closing-hand pose.
- Increase Gravity uses a downward palm gesture.
- Repel All produces an outward body movement.

Decorative debris must not remove real terrain.

[T18-P1035]
PART XXV — SHARINGAN ENTITY
BLUEPRINTS
138. Shared shinobi model architecture
Create a dedicated articulated shinobi model family.

Include:

- Individual humanoid face.
- Physical forehead protector.
- Three-dimensional hairstyle.
- Layered dark clothing.
- Forearm wraps.
- Shin wraps.
- Waist sash.
- Sandals.
- Separate clothing accessories.
- Emissive Sharingan eye mask.

Sharingan eyes should remain visible at ordinary combat distance without becoming
excessively large.

Use a dedicated high-resolution eye texture region.

139. Rogue Ninja
Dimensions

- Height: 2.0 blocks.
- Shoulder width: 0.65 blocks.
- Texture: 128 × 128.

Geometry

Construct:

- Angular head.
- Medium-length dark angular hair.
- Physical forehead protector.
- Dark fitted shinobi jacket.
- Layered forearm wraps.

## Tab 19 — transformation-standards

Source: `../../overhaul/19-transformation-standards.md`. Pages 1108–1111.

[T19-P1108]
- Occasional rising silver wisps.

Recommended idle radial extension: approximately 0.1–0.25 blocks.

Use smoother, more controlled motion than Super Saiyan.

Activation

- Existing aura contracts.
- Silver currents appear close to the body.
- Hair and eyes transition.
- A restrained pressure wave dissipates.
- Aura settles into continuous controlled movement.

Evasion response

When the actual Ultra Instinct dodge mechanic successfully activates:

- Display a short silver afterimage.
- Shift the visual pose briefly.
- Dissipate the afterimage.

Do not display successful dodge effects for attacks that were not actually evaded.

First person

Use restrained silver-blue currents around the forearms.

Do not continuously obscure the screen.

PART XVI — GRAVITY FORM BLUEPRINT
69. Gravity Sovereign
Rendering classification

Player overlay and orbital manifestation.

Primary identity

[T19-P1109]
A player surrounded by controlled gravitational fields, floating debris and intersecting orbital
paths.

Preserve the player's physical appearance.

Do not add physical armor.

Orbiting debris

Use the approved eight cosmetic debris objects.

Sample appropriate nearby block states according to the Gravity specification.

Recommended object size: 0.15–0.35 blocks.

Each object must possess:

- Independent orientation.
- Independent orbital phase.
- Slow local rotation.
- Smooth movement.
- Stable lifetime.

Do not remove actual blocks.

Orbital structure

Distribute objects across multiple orbital planes.

Recommended arrangement:

- Three objects in a lower tilted orbit.
- Three objects in an upper tilted orbit.
- Two objects in a steeper intersecting orbit.

Avoid a single flat horizontal circle.

Orbit radii

Recommended visual range: 0.65–1.1 blocks from the player's central axis.

Adjust to prevent excessive intersections with the player.

Gravitational rings

Construct thin violet orbital surfaces.

[T19-P1110]
Use:

- Dark internal material.
- Violet edge illumination.
- Animated internal parallax.
- Variable opacity.
- Controlled spatial distortion.

Palette

- Deep gravity: #18132D
- Indigo: #38245F
- Violet: #7950C7
- Lavender: #B69AF2
- Edge highlight: #E2D6FF

Activation

- Nearby cosmetic fragments appear.
- Fragments lift into orbital positions.
- Gravitational rings form.
- Orbital motion stabilizes.
- Localized distortion appears.

Idle

Maintain smooth independent orbital movement.

Do not repeatedly respawn all debris.

Movement

Orbital planes tilt slightly in response to acceleration.

Casting

Gravity techniques may visually reorganize the orbiting objects.

For example, during a compression technique, objects may briefly move inward before returning
to their ordinary orbit.

Do not use cosmetic debris as additional damaging projectiles.

Deactivation

[T19-P1111]
Orbital rings contract and disappear.

Cosmetic fragments dissolve or disperse.

Do not place sampled blocks into the world.

PART XVII — SHARINGAN AND SUSANOO
BLUEPRINTS
70. Sharingan eye presentation
Use a dedicated eye overlay compatible with the player head.

Construct:

- Crimson iris.
- Dark pupil.
- Appropriate existing Sharingan pattern.
- Restrained emissive illumination.

Preserve the rest of the player's face.

Do not create permanent full-face illumination.

Use the actual progression-defined eye appearance.

71. Intangibility
Intangibility is a technique state rather than an additional awakening.

Use:

- Controlled material transparency.
- Subtle spatial distortion.
- Localized edge displacement.
- Brief spiritual afterimages where appropriate.

Do not make the player completely invisible unless explicitly required by gameplay.

Restore all material properties when the state ends.

## Tab 20 — technique-vfx-standards

Source: `../../overhaul/20-technique-vfx-standards.md`. Pages 1214–1217.

[T20-P1214]
- Multiple expanding spherical surfaces.
- Animated internal material.
- Strong but controlled emissive regions.
- Curved outward pressure fronts.
- Dedicated dissipation.

Preserve the actual gameplay timing.

Avoid prolonged opaque screen coverage.

172. Ki transformations
Super Saiyan, Legendary Super Saiyan and Ultra Instinct follow Tab 19.

Use their approved technique variants.

Do not restore removed Ki Stage, numerical Ki Control or the removed Ki Super Nova.

PART XVIII — GRAVITY TECHNIQUES
173. Shared Gravity material
Palette:

- Near-black violet: #18132D
- Indigo: #38245F
- Violet: #7950C7
- Lavender: #B69AF2

Use:

- Dark internal material.
- View-dependent parallax.
- Curved orbital patterns.
- Controlled spatial distortion.
- Restrained luminous boundaries.

Gravity should communicate invisible force through the deformation and movement of
surrounding supernatural geometry.

[T20-P1215]
174. Gravity Grasp
Construct a localized gravitational enclosure around actual affected targets.

Use:

- Curved inward-moving rings.
- Dark internal pressure surfaces.
- Restrained distortion.

Awakened:

- Render independent formations around the approved affected targets.

175. Gravity Increase
Construct a downward-oriented gravitational field.

Use:

- Descending pressure rings.
- Compressed dark material.
- Appropriate ground-centered patterns.

Apply approved enhanced dimensions.

176. Reverse Gravity
Construct upward-moving gravitational surfaces.

Use:

- Rising orbital rings.
- Inverted directional currents.
- Localized distortion.

Render actual affected regions and targets.

177. Rotate
Construct curved orbital paths around the player or authoritative origin.

Use:

[T20-P1216]
- Independently rotating rings.
- Dark violet internal patterns.
- Directional movement trails.

178. Repel
Construct an expanding gravitational pressure shell.

Use:

- Dark internal compression.
- Luminous violet boundaries.
- Outward-moving curved surfaces.

Awakened:

- Construct the approved larger spherical expansion.

179. Heavy Zone
Construct a bounded gravitational field.

Use:

- Intersecting curved surfaces.
- Dark internal patterns.
- Downward pressure currents.
- Readable outer boundary.

Awakened:

- Follow the caster according to actual gameplay.

180. Ultimate Planetary Ball
Emissive profile: E3 for supernatural currents.

Construct:

- Dense gravitational core.
- Multiple orbital planes.
- Independently moving cosmetic debris.
- Dark internal parallax.
- Concentrated violet channels.

[T20-P1217]
- Appropriate spatial distortion.

Debris must remain cosmetic unless gameplay explicitly defines otherwise.

Apply approved awakened dimensions and debris count.

181. Gravity Sovereign
Follow Tab 19.

Reuse shared orbital geometry and material profiles.

PART XIX — TEMPORAL TECHNIQUES
182. Shared Temporal material
Palette:

- Deep temporal teal: #205F68
- Turquoise: #4FBFC2
- Pale cyan: #A3E6E8
- Silver: #D7E4E9

Preserve existing technique visual identities.

Use controlled temporal patterns, curved surfaces and restrained distortion.

Do not introduce new Temporal gameplay mechanics.

183. Time Slow
Use:

- Thin expanding temporal rings.
- Localized slowed material movement.
- Restrained target-relative distortion.

Match the actual affected region.

184. Time Accelerate
