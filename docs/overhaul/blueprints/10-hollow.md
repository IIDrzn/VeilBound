# Phase 10 — applicable production blueprints

Exact source excerpts, layout compacted. Read only relevant sections. Neighboring boundary-page text is retained for continuity; it is not permission to implement another phase early. Individual phase gameplay and approved overrides govern. Consult the adjacent source pages if a blueprint crosses a boundary.

## Tab 18 — npc-entities

Source: `../../overhaul/18-npc-entities.md`. Pages 907–913, 989–995.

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

[T18-P0908]
Create multiple dedicated Hollow body and mask variations.

Shared characteristics:

- Dark supernatural body.
- White or ivory mask.
- Hollow opening through the torso.
- Elongated limbs.
- Clawed hands.
- Distinctive posture.
- Dark spiritual material surrounding the body.

Recommended variants:

- Humanoid Hollow.
- Long-armed Hollow.
- Quadrupedal Hollow.
- Heavy-bodied Hollow.

Variations should share the existing Hollow progression classification.

Do not require a separate mastery or acquisition system for every cosmetic variant.

Abilities

- Bala.
- Basic melee attacks.

Passives

Hollow Physiology

- Appropriate supernatural entity classification.
- Moderate resistance to ordinary knockback.

Combat behavior

Aggressive pursuit with occasional Bala attacks.

Use variant-specific movement animations.

Rewards

Preserve Mask Shards and existing Hollow progression credit.

[T18-P0909]
17. Gillian — Menos Grande
Classification

Mid-progression large Hollow.

Health

150 HP.

Appearance

Create a recognizable Gillian-inspired entity.

Use:

- Approximately 8–10-block height as an initial model target.
- Long black cloak-like body.
- Tall, narrow silhouette.
- Large ivory mask.
- Elongated pointed facial geometry.
- Dark openings around the eyes.
- Large clawed hands.
- Broad pale feet.
- Subtle crimson spiritual illumination.

The body should sway slowly while moving.

Cero should form in front of the mask rather than originating from an arbitrary point inside the
body.

Abilities

- Bala.
- Pesquisa.
- Cero.
- Large sweeping melee attack.

Passives

Massive Spiritual Body

- Strong knockback resistance.
- Slow movement.
- Increased melee reach appropriate to its size.

[T18-P0910]
Spiritual Detection

- Pesquisa-assisted target awareness.

Combat behavior

Favor long-range attacks.

Cero should have a clear charging sequence.

Avoid rapid movement inconsistent with its enormous body.

Rewards

Preserve Menos Core acquisition and Menos Forest Trial rewards.

18. Adjuchas
Classification

Advanced Hollow enemy.

Health

220 HP.

Appearance

Create a compact, powerful, beast-like Hollow.

Use:

- Approximately 2.5–3.5-block height.
- Ivory external armor.
- Dark underlying supernatural material.
- Distinctive animal-like mask.
- Articulated claws.
- Armored shoulders.
- Long tail.
- Crimson energy visible between armor segments.

Use a substantially more agile silhouette than Gillian.

Abilities

[T18-P0911]
- Bala.
- Sonído.
- Cero.
- Hierro.
- Basic melee combinations.

Passives

Reinforced Hollow Body

- Moderate physical damage resistance.
- Increased knockback resistance.

Predatory Mobility

- Increased movement speed.
- Improved acceleration during pursuit.

Combat behavior

Alternate between rapid repositioning and close-range attacks.

Use Hierro defensively.

Use Cero after creating sufficient distance.

Rewards

Preserve Adjuchas Fang and existing trial progression.

19. Grimmjow — Espada Challenger
Classification

Late Hollow boss.

Health

400 HP.

Appearance

Replace generic humanoid enemy presentation with a dedicated Grimmjow-inspired model.

Use:

[T18-P0912]
- Spiked blue hair.
- Distinctive facial markings.
- Fragmented ivory jaw mask.
- Open white jacket.
- Black interior clothing.
- White trousers.
- Dark waist sash.
- Visible Hollow opening.
- Spiritual sword where appropriate.

Clothing and hair should animate independently during rapid movement.

Abilities

- Bala.
- Sonído.
- Hierro.
- Cero.
- Cero Doble.
- Gran Rey Cero.

Passives

Espada Physiology

- Increased movement speed.
- Moderate damage resistance.
- Strong knockback resistance.

Spiritual Pressure

- Cosmetic blue spiritual aura during advanced combat.
- No numerical Hollow Pressure resource.

Phase I — 100–60%

Use melee attacks, Bala, Sonído and ordinary Cero.

Phase II — Below 60%

Increase movement frequency.

Introduce Hierro reactions and Cero Doble.

Phase III — Below 25%

[T18-P0913]
Introduce Gran Rey Cero and more aggressive movement.

Use a pronounced blue spiritual aura.

Do not restore the removed player Resurrección ability.

Any future character-specific release form requires a separate explicit design decision.

Rewards

Preserve Espada Crest and Las Noches progression rewards.

PART III — KI ENTITIES
20. Frieza Force Scout
Classification

Developed Namek enemy.

Health

90 HP.

Appearance

Create dedicated humanoid alien soldier models.

Use:

- Recognizable Frieza Force-inspired armor.
- Segmented chest armor.
- Shoulder guards.
- Armored boots.
- Scouter accessory.
- Distinct alien skin colors.
- Multiple head and facial variations.

Use cosmetic species variations without duplicating progression requirements.

Abilities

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

[T18-P0990]
- Characteristic mask geometry.

Shared palette

- Body black: #17171D
- Dark purple: #292331
- Mask ivory: #E5E0CF
- Mask shadow: #9E9A90
- Eye glow: #F5CE72
- Spiritual crimson: #A9273B

Variant A — Humanoid Hollow

- Height: 2.4 blocks.
- Narrow waist.
- Broad upper torso.
- Elongated arms.
- Three angular claw segments per hand.
- Oval mask with narrow eye openings.
- Two backward-facing mask projections.
- Hollow opening through the upper abdomen.

Use a slightly crouched aggressive posture.

Variant B — Long-Armed Hollow

- Height: 2.7 blocks.
- Arm length: approximately 1.5 blocks.
- Narrow torso.
- Elevated shoulders.
- Long segmented forearms.
- Elongated mask.
- Thin pointed jaw geometry.
- Large articulated hands.

Its hands should hang close to the ground during idle.

Use a swinging locomotion cycle.

Variant C — Quadrupedal Hollow

- Standing height: 1.5 blocks.
- Body length: 2.2 blocks.
- Four articulated legs.
- Narrow animal-like mask.

[T18-P0991]
- Two swept-back mask horns.
- Segmented tail.
- Hollow opening through the torso.

Use a four-legged running animation.

Variant D — Heavy Hollow

- Height: 2.8 blocks.
- Shoulder width: 1.4 blocks.
- Broad torso.
- Heavy forearms.
- Thick legs.
- Large mask with reinforced cheek geometry.
- Short angular horns.
- Hollow opening in the abdomen.

Use slower, weightier movement.

Technical requirement

Variants may share gameplay registration where appropriate.

Store the selected appearance persistently.

Do not randomly change the model whenever the entity reloads.

102. Gillian — Menos Grande
Dimensions

- Height: approximately 9 blocks.
- Maximum lower-body width: 2.6 blocks.
- Shoulder width: approximately 1.8 blocks.
- Texture: 256 × 256.

Silhouette

An extremely tall, narrow spiritual figure with a tapering black cloak and elongated white mask.

Geometry

Construct:

[T18-P0992]
- Tall tapered cloak body.
- Upper and lower cloak sections.
- Narrow shoulder assembly.
- Two long articulated arms.
- Large pale clawed hands.
- Broad pale feet.
- Elongated mask.
- Prominent pointed nose projection.
- Dark recessed eye openings.
- Angular mask ridges.

The mask should occupy approximately the upper 15% of the model height.

The cloak must have an actual tapered three-dimensional silhouette.

Do not construct the body as one rectangular column.

Palette

- Cloak black: #101015
- Cloak shadow: #08080C
- Surface gray: #24242B
- Mask ivory: #E7E3D5
- Mask shadow: #A6A29B
- Crimson energy: #D42D42

Animation

- Slow body sway.
- Deliberate foot movement.
- Long arm swings.
- Mask tracks targets.
- Cero startup tilts the head forward.
- Energy gathers directly in front of the mask.
- Cloak sections react to movement.

Verification

The entity must be recognizable as a Gillian from its silhouette alone.

103. Adjuchas
Dimensions

[T18-P0993]
- Height: approximately 3.1 blocks.
- Shoulder width: 1.25 blocks.
- Tail length: approximately 1.8 blocks.
- Texture: 256 × 256.

Silhouette

An agile armored beast with a forward-leaning torso and prominent external skeletal armor.

Geometry

Construct:

- Animal-like skull mask.
- Angular cheek plates.
- Separate lower jaw.
- Swept-back horns.
- Dark neck.
- Layered ivory chest armor.
- Large shoulder plates.
- Segmented forearm armor.
- Three or four claws per hand.
- Digitigrade-inspired legs.
- Segmented tail with six to eight sections.
- Visible Hollow opening.

Use overlapping armor sections rather than a single white body texture.

Palette

- Armor ivory: #DED8C8
- Armor shadow: #99958D
- Inner body: #18171F
- Crimson seams: #9F233D
- Eye glow: #F2CA70

Animation

Use a predatory idle stance.

During running, lean the torso forward and extend the tail backward.

Sonído produces a brief compressed posture followed by a directional afterimage.

Hierro visually hardens the armor surface without replacing the model.

[T18-P0994]
104. Grimmjow — Espada Challenger
Dimensions

- Height: 2.05 blocks.
- Shoulder width: 0.72 blocks.
- Texture: 128 × 128 or 256 × 256.

Character reference

Use Grimmjow's original Arrancar appearance.

Do not use his released Resurrección appearance.

Head

Construct:

- Angular humanoid head.
- Narrow blue eyes.
- Dark eyebrows.
- Turquoise markings beneath the eyes.
- Separate ivory jaw mask attached to the right side of the face.
- Recessed mask teeth represented through angular geometry.

Hair

Use approximately 12–16 angular blue hair sections.

Front sections sweep upward and backward.

Side sections extend outward.

The rear silhouette should remain distinctly spiked.

Clothing

Construct:

- Open white jacket.
- Raised collar.
- Dark interior jacket surfaces.
- Separate lower jacket panels.
- White loose trousers.
- Dark waist sash.

[T18-P0995]
- Dark footwear.
- Spiritual sword and sheath.

Place the Hollow opening through the abdomen using recessed geometry.

Palette

- Hair blue: #49A9DF
- Hair shadow: #226A9F
- Hair highlight: #82C9F2
- Jacket white: #E8E8E8
- Interior black: #202027
- Mask ivory: #DED4B7
- Skin: #D6AD94

Animation

- Relaxed asymmetric idle stance.
- Forward-leaning sprint.
- Hair and jacket movement during Sonído.
- Open-palm Cero charging.
- Hierro defensive pose.
- Pronounced Gran Rey Cero startup.

Phase escalation increases blue spiritual effects without introducing a new release form.

PART XVII — KI ENTITY BLUEPRINTS
105. Frieza Force Scout
Dimensions

- Height: 1.9–2.2 blocks depending on species variant.
- Texture: 128 × 128.

Geometry

Construct a modular alien humanoid with:

- Individual alien head.

## Tab 19 — transformation-standards

Source: `../../overhaul/19-transformation-standards.md`. Pages 1090–1092.

[T19-P1090]
- Current density.
- Internal illumination.
- Branching frequency.

Do not reintroduce the removed Electrical Charge meter.

Casting

Chidori and Lightning Fist should visibly concentrate surrounding currents toward the casting
arm.

Awakened technique geometry must remain distinct from the ordinary transformation aura.

PART XI — HOLLOW FORM BLUEPRINTS
52. Shared Vasto Lorde visual identity
Sudo Vasto Lorde and true Vasto Lorde must share the same established physical appearance.

Their gameplay differences must not be used as justification to invent unrelated transformations.

Inspect the existing Vasto Lorde model and preserve its intended identity.

Improve its geometry rather than replacing recognizable characteristics arbitrarily.

Primary construction requirements

- Dedicated Hollow mask geometry.
- Distinctive dark supernatural body.
- Appropriate ivory skeletal or mask structures.
- Recognizable Hollow opening where established.
- Articulated limbs.
- Characteristic spiritual energy.

Mask construction

Use actual three-dimensional geometry.

Construct:

- Main facial shell.

[T19-P1091]
- Recessed eye openings.
- Angular cheek sections.
- Defined jaw.
- Existing horn geometry where applicable.
- Existing facial markings.

Do not introduce new horns or unrelated mask designs merely to increase visual complexity.

Palette

- Hollow black: #15141B
- Dark spiritual surface: #292431
- Ivory: #E4DECD
- Mask shadow: #A29C91
- Crimson: #A92B43
- Eye highlight: #F0C76A

Adapt the palette to the verified existing form.

53. Sudo Vasto Lorde
Activation identity

A controlled but incomplete access to the existing Vasto Lorde appearance.

Sequence

- Spiritual pressure gathers.
- The existing mask begins manifesting.
- The mask's approved vertical fracture becomes visible.
- The physical transformation completes.
- Spiritual energy stabilizes.

Use the standing manual transformation sequence established by the Hollow specification.

Visual distinction

Preserve the specified broken-mask detail.

Do not make Sudo Vasto Lorde an entirely different species or body type.

Technique response

Use the transformed technique profiles defined by the Hollow document.

[T19-P1092]
Do not invent additional attacks.

54. True Vasto Lorde
Activation identity

The established defeat-triggered transformation.

Preserve the existing authoritative activation conditions.

Sequence

- Existing defeat-related transition begins.
- Spiritual pressure concentrates around the player.
- The Hollow manifestation reconstructs.
- The complete intended mask and body become visible.
- The transformed stance stabilizes.

Keep the presentation stylized and supernatural.

Active appearance

Use the same underlying physical model family as Sudo Vasto Lorde.

Only use the differences explicitly authorized by the Hollow specification.

Technique response

Cero and Gran Rey Cero should visibly concentrate spiritual energy at their correct origins.

Cero Doble must use its established dual manifestation origins.

Sonído trails should follow the actual movement path.

PART XII — SOUL REAPER RELEASE
BLUEPRINTS
55. Scope

## Tab 20 — technique-vfx-standards

Source: `../../overhaul/20-technique-vfx-standards.md`. Pages 1198–1202.

[T20-P1198]
- Bright internal energy.
- Irregular flame boundaries.
- Dedicated release and impact surfaces.

Preserve the actual technique identity and gameplay.

126. Removed Curse content
Do not restore:

- Steal.
- Enlightenment.
- Shrine Manifestation.
- Black Flash as an independent active ability.

Preserve approved Sukuna-related states according to the Curse specification.

PART XIII — HOLLOW TECHNIQUES
127. Shared Hollow material
Palette:

- Spiritual black: #15141B
- Dark crimson: #641E31
- Crimson: #C42D49
- Bright red: #F35B69
- Pale spiritual highlight: #FFD6D9

Adapt colors to the approved existing technique variants.

128. Bala
Emissive profile: E2.

Construct a compact concentrated spiritual projectile.

Use:

- Small spherical or tapered core.

[T20-P1199]
- Animated crimson internal material.
- Thin luminous boundary.
- Short directional trail.
- Compact impact.

Bala should appear faster and more compact than Cero.

129. Pesquisa
Construct a thin expanding spiritual detection surface.

Use:

- Curved radial waves.
- Restrained translucent material.
- Short-lived spiritual patterns.
- Appropriate detection feedback.

Do not reveal targets outside authoritative detection rules.

130. Sonído
Construct:

- Compressed spiritual movement streaks.
- Brief origin distortion.
- Short-lived destination afterimage.
- Directional dark-red currents.

Use actual movement positions.

131. Cero
Emissive profile: E3.

Charging:

- Concentrated spiritual sphere.
- Inward-moving crimson currents.
- Increasing luminous core.

Release:

- Cylindrical or tapered beam.

[T20-P1200]
- Dense bright core.
- Darker intermediate spiritual layer.
- Animated outer shell.
- Directional internal currents.

Impact:

- Expanding crimson pressure front.
- Dedicated residual strands.

Transformed:

- Use the approved red-black material and geometry changes.

132. Hierro
Use localized spiritual reinforcement.

Construct:

- Thin protective body-attached surfaces.
- Restrained supernatural markings.
- Localized interception response.

Do not introduce permanent heavy armor unless authorized.

133. Cero Doble
Reuse compatible Cero geometry.

Render the approved independent beam origins.

Transformed:

- Construct the authorized dual-handed rotating beam behavior.

Maintain correct beam orientation and authoritative hit handling.

134. Gran Rey Cero
Emissive profile: E4.

Construct a major concentrated spiritual beam.

Use:

[T20-P1201]
- Dense internal core.
- Multiple independently animated shells.
- Curved spiral currents.
- Defined beam boundaries.
- Dedicated large impact geometry.

Transformed:

- Apply the approved larger spiral configuration.

135. Caja Negación
Construct a dark supernatural containment manifestation.

Use:

- Defined geometric enclosure.
- Multiple dark internal layers.
- Restrained crimson or violet boundaries.
- Appropriate formation and disappearance.

Preserve actual containment behavior.

136. Garganta Echo
Construct the approved spatial opening.

Use:

- Irregular three-dimensional portal boundary.
- Dark internal depth.
- View-dependent parallax.
- Moving spiritual edges.
- Controlled opening and closing.

Do not represent the portal as a flat black rectangle.

137. Hollow transformations
Sudo Vasto Lorde and true Vasto Lorde follow Tab 19.

Use the approved transformed technique profiles.

Do not restore removed Resurrección or Hollow Pressure mechanics.

[T20-P1202]
PART XIV — SOUL REAPER TECHNIQUES
138. Shared spiritual material
Use:

- Concentrated spiritual currents.
- Defined weapon geometry.
- Dark or luminous internal energy according to the release.
- Appropriate blue, white, crimson or black palettes.

Preserve the original pre-TYBW progression.

139. Spiritual Perception
Use restrained expanding spiritual detection geometry.

Display only information authorized by gameplay.

140. Flash Step
Construct:

- Short compressed spiritual streaks.
- Brief origin and destination afterimages.
- Thin directional energy trails.

Do not create a large persistent aura.

Dangai variant: darker pose-matched departure/arrival afterimages, thin tapered dark spiritual ribbons, localized spiritual distortion only where supported. Follow actual movement path and existing collision/charge handling; no additional damage or gameplay teleport.

141. Getsuga Tenshō
Emissive profile: E3.

Construct a three-dimensional curved spiritual crescent.

Use:

- Defined inner and outer curvature.
- Tapered endpoints.
