# Phase 07 — applicable production blueprints

Exact source excerpts, layout compacted. Read only relevant sections. Neighboring boundary-page text is retained for continuity; it is not permission to implement another phase early. Individual phase gameplay and approved overrides govern. Consult the adjacent source pages if a blueprint crosses a boundary.

## Tab 18 — npc-entities

Source: `../../overhaul/18-npc-entities.md`. Pages 932–933, 1014–1015.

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

## Tab 19 — transformation-standards

Source: `../../overhaul/19-transformation-standards.md`. Pages 1088–1090.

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

[T19-P1089]
- Upper torso.

Use a mixture of short branching meshes and animated spline-based currents.

Current construction

Each major current should contain:

- Bright narrow central path.
- Slightly wider blue intermediate surface.
- Faint outer illumination.
- Small branching secondary paths.

Use irregular angular segments rather than smooth circular ribbons for the majority of lightning.

Palette

- Electric blue: #397FFF
- Bright blue: #65B7FF
- Cyan: #A2E9FF
- Core white: #F4FCFF

Activation

- Small electrical currents appear near the feet and hands.
- Currents travel upward.
- Major limb paths form.
- Eyes illuminate.
- A brief electrical ring dissipates.

Idle

Currents circulate around the limbs.

Individual paths regenerate at controlled intervals.

Do not generate entirely new complex meshes every rendered frame.

Movement

Electrical trails extend behind the player during rapid movement.

Static Charge

Where appropriate, represent Static Charge through restrained changes in:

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

## Tab 20 — technique-vfx-standards

Source: `../../overhaul/20-technique-vfx-standards.md`. Pages 1187–1191.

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

[T20-P1188]
- Irregular angular geometry.

Do not use only vanilla electric particles.

96. Lightning Bolt
Emissive profile: E3.

Construct a branching three-dimensional electrical path.

Use:

- Narrow white-blue core.
- Angular primary path.
- Smaller secondary branches.
- Brief residual electrical currents.

Static Charge:

- Apply the approved enhanced geometry.

Awakened:

- Render the actual approved bolt count.

97. Chain Lightning
Emissive profile: E3.

Construct independent electrical connections between actual affected targets.

Use:

- Angular primary paths.
- Small secondary branches.
- Directional internal illumination.
- Brief localized target feedback.

Do not render connections to targets that were not selected by gameplay.

Apply the approved ordinary, Static Charge, awakened and combined configurations.

98. Lightning Fist
Emissive profile: E2–E3.

[T20-P1189]
Construct:

- Forearm-attached electrical shell.
- Branching currents.
- Concentrated fist region.
- Dedicated impact geometry.

Use the Divergent Fist attachment architecture.

Render enhanced impacts only when the actual qualifying counter activates.

99. Lightning Cloak
Emissive profile: E2.

Construct movement-responsive electrical currents around the body.

Use:

- Limb-attached paths.
- Short trailing branches.
- Concentrated acceleration effects.

Do not create a solid blue shell.

100. Chidori
Emissive profile: E3.

Construct a concentrated electrical formation around the casting hand.

Use:

- Dense white-blue core.
- Multiple irregular branching paths.
- Animated electrical shell.
- Independent outward branches.
- Directional current movement.

Static Charge:

- Apply the approved enhanced geometry.

Awakened:

[T20-P1190]
- Extend the formation along the approved arm region.

The effect must follow the animated hand and arm.

101. Kirin
Emissive profile: E4.

Construct a recognizable supernatural electrical dragon.

Use:

- Curved spline-based body.
- Defined head silhouette.
- Angular horns or equivalent approved details.
- Branching electrical body surfaces.
- Tapered tail.
- Independent electrical currents.

The dragon must be actual three-dimensional geometry.

Do not substitute a large lightning bolt with a dragon-shaped particle cloud.

Apply the approved enhanced and awakened dimensions.

102. Raigo
Emissive profile: E4.

Construct a large electrical sphere.

Use:

- Dense luminous core.
- Multiple curved electrical shells.
- Branching surface paths.
- Independently rotating internal patterns.
- Controlled outer glow.

Charging must follow actual startup.

Impact:

- Expanding electrical pressure front.
- Outward branching currents.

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
