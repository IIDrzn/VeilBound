# Tab 19 — Transformation Standards — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/19-transformation-standards.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/19-transformation-standards.md` to locate feature sections without rereading completed work.

**Manual testing:** `manual/19-transformation-standards.md` (source acceptance conditions remain binding; user performs in-game checks).

These are consolidated review phases. Required production assets already belong to their discipline phases; fix remaining defects and integrate unreviewed/remaining content. Do not regenerate working assets merely to create evidence. Production inspectors/previews remain actual features, even though routine manual verification belongs to the user.

## Approved amendment — T11-AM01

[Tab 11 — Soul Reaper](11-soul-reaper.md) T11-AM01 governs the new two-stage awakening. Add Dangai as its sustained first stage and Mugetsu as its brief final stage, not two independent unlocks. The revised visual profiles below and Tab 11 asset requirements supersede conflicting original pp. 1096–1098. Produce assets in Phase 11; Phase 19 reviews actual rendered output. No character customization system or permanent skin/hair edits.

## Approved amendment — T14-AM01

[Tab 14 T14-AM01](14-ki.md) adds Super Saiyan Rosé as a fourth Ki awakening; see T19-AM02 at the end of this file. Phase 14 produces the complete model/animation/material assets. Preserve the original three forms and T11-AM01.

---

[T19-P1053]
VEILBOUND — TAB 19

Transformation Architecture, Form
Modeling & Visual Implementation
Standards
PART I — AUTHORITY AND IMPLEMENTATION ORDER
1. Purpose

Establish a comprehensive technical standard for every player transformation, awakening,
evolution, alternate form and spiritual manifestation within Veilbound.

Transformations must represent some of the highest-quality visual content in the mod.

They must not consist solely of:

- Colored particles.
- Generic glowing outlines.
- Potion effects.
- Flat texture overlays.
- Uniform player scaling.
- Unmodified vanilla armor.
- Recolored versions of unrelated transformations.

Every major form must possess a recognizable visual identity, appropriate geometry, dedicated
materials, coherent animation and discipline-specific supernatural effects.

2. Mandatory reference during development

Read this entire specification before beginning the individual discipline reworks.

When implementing a discipline:

   1. Read its gameplay specification.
   2. Locate every corresponding form in Tab 19.
   3. Inspect the existing implementation.
   4. Implement the gameplay changes.

[T19-P1054]
    5. Construct the form according to its visual blueprint.
    6. Implement its animations and materials.
    7. Integrate its awakened technique variants.
    8. Verify its appearance in first and third person.
    9. Integrate it into the Veil Matrix.
    10.Complete its visual acceptance checklist.

Do not postpone form modeling until the final Tab 19 review.

3. Specification precedence

Individual discipline tabs remain authoritative for:

- Acquisition.
- Progression.
- Mastery.
- Damage.
- Resistance.
- Movement modifiers.
- Duration.
- Cooldown.
- Resource consumption.
- Ability modifications.
- Transformation compatibility.

Tab 19 is authoritative for:

- Visual construction.
- Model architecture.
- Materials.
- Shaders.
- Animation.
- Cosmetic geometry.
- Rendering.
- Attachment points.
- Visual verification.

Visual changes must not introduce unapproved gameplay effects.

The Master Integration specification remains authoritative for global conflicts.

4. Final Tab 19 review

After completing Tab 18, revisit every implemented form.

[T19-P1055]
The final review must identify:

- Missing geometry.
- Incomplete animations.
- Incorrect shaders.
- Inconsistent visual quality.
- Incorrect form stacking.
- First-person rendering problems.
- Multiplayer synchronization problems.
- Performance problems.
- Incorrect transformation cleanup.
- Incorrect Veil Matrix previews.

Do not recreate forms that already satisfy this specification.

PART II — TRANSFORMATION DESIGN
PHILOSOPHY
5. Evolution versus awakening
Maintain a deliberate distinction between evolutions and awakenings.

Evolutions

Evolutions represent refinement of an existing supernatural ability or characteristic.

Their visual changes should generally be localized.

Examples:

- Additional appendages.
- Refined weapon geometry.
- Improved energy circulation.
- More defined supernatural markings.
- Changes to an existing manifestation.
- More advanced control over an existing effect.

Evolutions should not automatically introduce:

- Full-body armor.

[T19-P1056]
- Entire player model replacements.
- Large permanent auras.
- Unrelated wings.
- Major changes to body proportions.

Specific discipline requirements override these general guidelines.

Awakenings

Awakenings represent substantial supernatural advancement.

They should possess:

- Distinctive silhouettes.
- Major changes to supernatural geometry.
- Dedicated transformation animations.
- More sophisticated materials.
- Recognizable idle effects.
- Modified technique presentation.
- Strong visual differentiation from ordinary casting.

An awakening should be recognizable without reading its name or examining its status effects.

Transformations

Transformations may range from localized alterations to complete model replacements.

Follow the actual form identity rather than forcing every transformation into the same visual
intensity category.

6. Visual hierarchy
Use the following hierarchy as a general artistic guideline.

                     Classification                   Visual intensity
                  Ordinary passive       Localized and restrained
                                         Recognizable markings or small
                  Advanced passive
                                         effects
                  Evolution              Refined existing geometry
                  Transformation         Distinct altered appearance
                  Awakening              Major supernatural silhouette
                  Ultimate manifestation Exceptional scale and complexity

Do not use visual intensity to infer gameplay strength.

[T19-P1057]
7. Silhouette-first design
Construct the primary geometry before adding decorative effects.

A form should remain recognizable when:

- Particles are disabled.
- Bloom is disabled.
- Decorative lightning is disabled.
- Ground effects are disabled.
- Secondary auras are disabled.

For inherently supernatural forms, retain their essential energy geometry during this test.

The underlying shape is more important than the quantity of particles.

8. Discipline identity
Each discipline must have its own visual language.

                   Discipline                 Visual language
                  Fire        Turbulent flame shells and combustion
                  Black Flame Dark internal material and violet edges
                  Wind        Curved airflow and pressure surfaces
                  Water       Flowing liquid volumes and reflective edges
                  Steam       Layered vapor and pressure distortion
                  Lightning   Branching electrical currents
                  Blood       Crimson organic appendages
                              Dense supernatural energy and spatial
                  Curse
                              distortion
                  Hollow      Ivory masks, dark bodies and spiritual pressure
                  Soul
                              Spiritual weapons and concentrated energy
                  Reaper
                  Fullbring   Object-centered spiritual manifestation
                  Quincy      Geometric spiritual construction
                  Ki          Volumetric auras and concentrated energy
                  Gravity     Orbital movement and spatial compression
                  Temporal    Time-related distortion
                  Sharingan Spiritual skeletal and armored manifestations

Do not give every discipline the same aura with a different color.

[T19-P1058]
PART III — SHARED TRANSFORMATION
ARCHITECTURE
9. Form rendering categories
Support four primary rendering categories.

Category A — Player overlay

Preserve the physical player model.

Add localized geometry or materials.

Examples:

- Jet Stream.
- Lightning Ascension.
- Gravity Sovereign.
- Primordial Tide.

Category B — Partial model replacement

Replace specific player components.

Examples:

- Super Saiyan hair.
- Hollow masks.
- Spiritual clothing.
- Fullbring weapon manifestations.

Category C — Complete model replacement

Replace the visible physical player model while preserving the authoritative player entity.

Examples:

- Infernal Manifestation.
- Black Infernal Manifestation.
- Vasto Lorde forms where required by their existing design.

[T19-P1059]
Category D — External manifestation

Render a separate supernatural model coordinated with the player.

Examples:

- Susanoo.
- Quincy spiritual wings.
- Large spiritual weapon manifestations.

A form may combine multiple categories.

10. Shared visual profile
Create a reusable form visual definition containing the equivalent of:

- Form identifier.
- Rendering category.
- Model identifier.
- Material profile.
- Texture profile.
- Emissive profile.
- Activation animation.
- Idle animation.
- Movement animation.
- Casting animation overrides.
- Deactivation animation.
- Attachment definitions.
- Visibility rules.
- First-person profile.
- Third-person profile.
- Equipment compatibility.
- Visual stacking rules.
- Distance-based detail settings.
- Veil Matrix preview configuration.

Adapt this structure to the existing codebase.

Do not create duplicate registries if equivalent infrastructure exists.

11. Separate gameplay from presentation
The server determines whether a form is active.

[T19-P1060]
The client renders the corresponding appearance.

The visual controller must not independently:

- Activate transformations.
- Modify attributes.
- Grant flight.
- Apply damage.
- Extend duration.
- Reset cooldowns.
- Unlock abilities.
- Alter mastery.
- Authorize technique variants.

Visual animation completion is not a substitute for server-side gameplay validation.

12. Visual state synchronization
Synchronize only the information required to reproduce the form.

Examples:

- Active form identifier.
- Form activation tick.
- Current transformation stage.
- Selected alternate state.
- Animation state.
- Relevant technique state.
- Form expiration.
- Manifestation orientation.
- Required cosmetic parameters.

Do not transmit complete meshes or individual vertices.

Generate procedural geometry locally.

13. Form lifecycle
Every form must support:

- Inactive.
- Activation requested.
- Activation animation.
- Active.

[T19-P1061]
- Alternate-state transition where applicable.
- Deactivation.
- Interrupted activation.
- Forced cleanup.

Forced cleanup must handle the actual lifecycle conditions defined by the discipline, including
applicable death, disconnect, dimension changes, expiration and incompatible form activation.

14. Animation synchronization
Transformation animation progress must derive from authoritative timestamps.

Use partial-tick interpolation.

Do not restart activation animations when:

- The player enters another client's render distance.
- A chunk reloads.
- The camera perspective changes.
- A player opens the Veil Matrix.
- The renderer recreates a model instance.

A newly observing client should reconstruct the correct current visual state.

15. Player model ownership
Preserve the underlying player entity.

A complete visual replacement must not replace:

- Player UUID.
- Inventory.
- Equipment.
- Progression data.
- Hit detection.
- Network identity.
- Existing movement controller.

Only alter gameplay collision or dimensions when explicitly required by the discipline
specification.

16. Standard attachment hierarchy
Create reusable attachment transforms for:

[T19-P1062]
- Root.
- Pelvis.
- Torso.
- Chest.
- Neck.
- Head.
- Eyes.
- Left shoulder.
- Right shoulder.
- Left upper arm.
- Right upper arm.
- Left forearm.
- Right forearm.
- Left hand.
- Right hand.
- Left thigh.
- Right thigh.
- Left shin.
- Right shin.
- Left foot.
- Right foot.
- Upper back.
- Lower back.
- Weapon grip.
- Weapon tip.
- Ground center.
- Manifestation root.

All attachment transforms must follow animated model parts.

Do not approximate every attachment using the player's world position.

17. Player proportions
Use Minecraft's model coordinate convention.

One block corresponds to 16 model units.

Support both:

- Standard player arms.
- Slim player arms.

Scale or position overlays according to the actual model variant.

[T19-P1063]
Do not allow limb armor, energy shells or supernatural markings to float incorrectly around slim
player models.

18. Equipment rendering
Determine equipment behavior separately for every form.

Possible behaviors:

- Equipment remains fully visible.
- Equipment remains visible beneath spiritual overlays.
- Selected equipment visuals are hidden.
- The complete physical player model is replaced.
- Spiritual clothing visually replaces ordinary clothing.

Hiding equipment must not remove equipment items or alter their attributes.

Do not universally hide armor during every transformation.

Preserve the equipment behavior established by the discipline specifications.

19. First-person rendering
Every applicable form must have a dedicated first-person rendering profile.

Support:

- Transformed arms.
- Hand-mounted effects.
- Weapon manifestations.
- Charging animations.
- Localized energy circulation.
- Appropriate material visibility.

Avoid:

- Large opaque effects covering the screen.
- Rendering the entire third-person aura directly in front of the camera.
- Incorrect arm alignment.
- Detached weapon effects.
- Permanent full-screen color overlays.

First-person effects should communicate the transformation without obstructing ordinary
gameplay.

[T19-P1064]
20. Third-person rendering
Third-person rendering must display the complete intended form.

Include:

- Physical geometry.
- Supernatural geometry.
- Clothing.
- Hair.
- Aura.
- Wings.
- Appendages.
- Weapons.
- Movement trails.
- Relevant secondary animation.

Ensure the form remains correct from all camera angles.

21. Visual stacking
Create source-owned visual layers.

Examples:

- Physical body.
- Clothing replacement.
- Head replacement.
- Mask.
- Weapon.
- Spiritual armor.
- Aura.
- Wings.
- Appendages.
- Orbiting objects.
- Post-processing.

Only combine forms that are gameplay-compatible.

For example, compatible Soul Reaper releases and Hollowfication must combine without one
renderer incorrectly removing the other's appearance.

Do not introduce unrestricted transformation stacking.

[T19-P1065]
22. Cleanup ownership
Every visual layer must belong to its originating form or effect.

When a form ends, remove only its own:

- Geometry.
- Material overrides.
- Post-processing.
- Camera changes.
- Movement trails.
- Looping sounds.
- Attached effects.
- Animation overrides.

Do not clear unrelated visual effects.

PART IV — GEOMETRY AND MATERIAL
STANDARDS
23. Procedural geometry library
Extend existing geometry utilities to support reusable construction of:

- Spheres.
- Ellipsoids.
- Curved ribbons.
- Tapered tubes.
- Segmented appendages.
- Conical shells.
- Cylindrical shells.
- Curved armor plates.
- Crescent surfaces.
- Pressure rings.
- Skeletal ribs.
- Geometric wings.
- Angular crystals.
- Layered aura surfaces.

[T19-P1066]
Inspect existing Veilbound utilities before creating replacements.

24. Curved ribbon construction
Use curved ribbons for:

- Wind.
- Flowing water.
- Spiritual currents.
- Ki trails.
- Gravity effects.
- Supernatural clothing extensions.

Each ribbon should support:

- Centerline.
- Width along its length.
- Surface orientation.
- Curvature.
- Texture coordinates.
- Animated texture flow.
- Opacity along its length.
- Edge illumination.
- Tapered endpoints.

Use approximately 12–32 longitudinal segments for ordinary close-range ribbons.

Increase detail only where visually necessary.

Avoid camera-facing flat strips as the sole representation of major three-dimensional effects.

25. Tube and appendage construction
Use articulated or spline-based tubes for:

- Centipede appendages.
- Spiritual tails.
- Curved flame tendrils.
- Skeletal manifestations.
- Flowing energy channels.

Generate a stable orientation frame along the centerline.

Prevent twisting, inverted faces and sudden cross-section rotation.

[T19-P1067]
Use approximately 6–12 radial segments for ordinary appendages and higher detail for
prominent close-range geometry where necessary.

26. Aura construction
Major auras should contain multiple independently animated surfaces.

Recommended layers:

Inner layer

- Close to the body.
- Higher visual density.
- Strong internal energy movement.

Intermediate layer

- Defines the main aura silhouette.
- Animated turbulence.
- Controlled transparency.

Outer layer

- Lower opacity.
- Tapered edges.
- Directional movement.
- Occasional detached wisps.

Use additional particles as secondary detail.

Do not make the aura an opaque sphere around the player.

27. Parallax materials
Reuse the established portal-material approach where suitable.

Support apparent internal depth through:

- Multiple texture samples.
- View-dependent UV offsets.
- Independently moving internal layers.
- Controlled depth displacement.
- Animated material coordinates.

[T19-P1068]
Distinguish apparent parallax depth from actual geometric displacement.

Do not describe a flat texture as volumetric geometry merely because it uses animated UVs.

28. Material layering
A major supernatural surface may contain:

    1. Physical or dark internal surface.
    2. Internal animated pattern.
    3. Intermediate energy layer.
    4. Emissive edge.
    5. Secondary translucent surface.
    6. Localized distortion.

Not every form requires all six layers.

Choose layers according to the discipline's identity.

29. Emissive rendering
Emissive rendering must be localized.

Use it for:

- Eyes.
- Energy channels.
- Fractures.
- Internal cores.
- Spiritual markings.
- Selected geometry edges.

Do not render every transformed surface at full brightness.

Physical surfaces must retain readable shading.

30. Dark supernatural materials
Black Flame and other dark energy effects require non-additive internal rendering.

Construct:

- Near-black internal material.
- Dark colored intermediate patterns.

[T19-P1069]
- Brighter peripheral illumination.
- Controlled transparency.
- Localized emissive edges.

Additive blending alone cannot create a convincing black flame.

Avoid replacing dark energy with ordinary bright purple fire.

31. Translucent materials
Use appropriate depth handling and rendering order.

Separate:

- Opaque physical surfaces.
- Translucent supernatural geometry.
- Emissive geometry.
- Distortion passes.

Prevent:

- Incorrect overlapping transparency.
- Invisible internal layers.
- Excessively opaque spiritual surfaces.
- Flickering surfaces.
- Incorrect depth intersections.

32. Distortion
Use restrained distortion for appropriate effects:

- Heat shimmer.
- Atmospheric pressure.
- Steam.
- Gravity.
- Spatial manipulation.
- Spiritual pressure.

Distortion must not be applied universally.

Provide a client setting to reduce or disable distortion.

Where framebuffer-based distortion is unavailable or incompatible with shader packs, use a
stable visual fallback.

[T19-P1070]
33. Texture standards
Recommended resolutions:

                            Asset                       Resolution
                 Small supernatural marking 32 × 32 or 64 × 64
                 Player form texture        128 × 128
                 Detailed model
                                            128 × 128 or 256 × 256
                 replacement
                 Major manifestation        256 × 256 where justified
                 Animated material          Appropriate tiled texture
                 Emissive mask              Matching relevant texture allocation

Create original assets.

Preserve pixel clarity and consistent texture density.

34. Color management
Define explicit form palettes.

Separate:

- Physical colors.
- Primary supernatural colors.
- Secondary supernatural colors.
- Internal energy colors.
- Edge highlights.
- Emissive colors.

Veil Matrix interface customization must not recolor world-space transformations.

PART V — TRANSFORMATION
ANIMATION
35. Activation structure
Major transformations should possess distinct activation sequences.

[T19-P1071]
A typical sequence may contain:

   1. Energy accumulation.
   2. Initial physical or supernatural changes.
   3. Geometry manifestation.
   4. Material stabilization.
   5. Completion effect.
   6. Transition to active idle.

Do not use identical sequences for every form.

36. Timing rules
Use normalized animation progress from 0.0 to 1.0.

Map this progress to the actual authoritative activation duration.

The animation specification must not silently increase gameplay startup.

If a form currently activates instantly, use a cosmetic transition after activation unless its
gameplay specification explicitly permits a startup period.

37. Animation curves
Support:

- Linear interpolation.
- Ease-in.
- Ease-out.
- Smoothstep.
- Controlled overshoot.
- Continuous periodic movement.

Avoid instantaneous geometry changes unless appropriate to the form.

38. Geometry manifestation
New geometry may appear through:

- Expansion.
- Unfolding.
- Sequential segment formation.
- Material reconstruction.
- Energy condensation.

[T19-P1072]
- Surface emergence.
- Spiritual assembly.

Do not simply toggle every model part visible on the same frame when a more coherent
sequence is possible.

39. Active idle
Every major form must possess an identifiable idle state.

Examples:

- Internal energy circulation.
- Subtle breathing.
- Floating appendages.
- Moving atmospheric ribbons.
- Rotating orbital objects.
- Slowly moving wing segments.
- Pulsing spiritual markings.

Idle animation must not rely on excessive particle generation.

40. Movement response
Forms must respond appropriately to:

- Walking.
- Running.
- Jumping.
- Falling.
- Swimming.
- Flight where supported.
- Direction changes.
- Sudden acceleration.
- Technique movement.

Secondary geometry should follow the direction and intensity of movement.

41. Technique response
Forms should visually respond to casting.

Examples:

[T19-P1073]
- Flame currents concentrate toward the casting hand.
- Wind ribbons compress before release.
- Water armor channels liquid toward a technique origin.
- Lightning currents converge around the forearm.
- Ki auras contract during charging.
- Susanoo limbs follow manifestation attack animations.

These responses are cosmetic unless the discipline explicitly defines gameplay effects.

42. Deactivation
Use a short, appropriate visual transition.

Examples:

- Flame dissipation.
- Water returning to flowing ribbons.
- Spiritual armor separating into fragments.
- Wings folding and dissolving.
- Orbital debris dispersing.
- Aura contraction.

Forced cleanup must remain immediate where required for correctness.

Do not leave functional or visible remnants after the form has ended.

43. Sound
Use original transformation sounds.

Separate:

- Activation.
- Completion.
- Continuous ambience.
- Technique-specific response.
- Deactivation.

Continuous sounds must be restrained and properly cleaned up.

Do not use copyrighted anime audio clips.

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

[T19-P1080]
- Two curved airflow ribbons around the torso.
- One primary ribbon around each forearm.
- One primary ribbon around each lower leg.
- Small shoulder currents.
- Directional foot trails.

Use approximately six primary ribbons.

Ribbon construction

Recommended widths:

- Limb ribbons: 0.06–0.12 blocks.
- Torso ribbons: 0.12–0.2 blocks.

Use tapered endpoints and layered translucent materials.

The ribbons should curve around the body rather than remain flat against its surface.

Palette

- Atmospheric white: #EFFFFF
- Silver: #BCCFD5
- Wind cyan: #8BDDE9
- Pale mint: #A7F0DA

Material

Use:

- Low-opacity outer surfaces.
- Brighter internal currents.
- Animated directional UV flow.
- Subtle pressure distortion.

Activation

- Air currents gather near the feet.
- Currents spiral upward.
- Limb ribbons form.
- Torso ribbons stabilize.
- A brief outward pressure ring dissipates.

Idle

[T19-P1081]
Maintain slow controlled circulation.

Do not constantly generate large tornadoes around the player.

Running

Extend the ribbons backward according to movement speed.

Increase visible directional airflow.

Jumping and falling

Shift the lower-leg currents toward the direction of travel.

Casting

Compress the relevant currents toward the casting limb before release.

Momentum

Where Momentum influences technique geometry, its visual contribution should interpolate
smoothly.

Do not expose the hidden Momentum resource as an additional permanent HUD meter.

47. Tempest Sovereign
Rendering classification

Permanent progression-related visual state with optional active storm presentation according to
the Wind specification.

Primary identity

Refined atmospheric control rather than a permanent large transformation.

Permanent appearance

Use restrained effects:

- Subtle silver-white airflow near the ankles.
- Occasional thin atmospheric currents around the wrists.
- Small pressure disturbances during movement.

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

[T19-P1093]
Only implement the approved Soul Reaper visual progression through the Fullbring restoration storyline, including the two-stage Dangai / Mugetsu awakening which remains usable after restoration per T11-AM01.

Do not introduce:

- Fullbring-enhanced Shikai.
- Fullbring-enhanced Bankai.
- Fullbring Soul Reaper armor.
- True Shikai.
- True Bankai.
- Thousand-Year Blood War player releases.
- Permanent restoration-related cosmetic upgrades.

Restoration returns the original approved appearances.

56. Original Shikai
Rendering classification

Weapon manifestation or replacement.

Character identity

Use the original Zangetsu-inspired Shikai appearance.

Geometry

Construct a large angular spiritual blade with:

- Distinctive broad profile.
- Tapered cutting silhouette.
- Dark central surface.
- Pale edge.
- Wrapped handle.
- Appropriate trailing cloth attachment where established.

Use the existing weapon dimensions where defined.

Palette

- Blade dark: #202129
- Blade edge: #C8D0D8
- Handle wrap: #D8D6CF
- Spiritual blue: #76BFE5

[T19-P1094]
Animation

The release should visually reconstruct the sealed weapon into its Shikai geometry.

The weapon must remain correctly attached to the player's hand.

Getsuga Tenshō originates from the animated weapon rather than an unrelated position.

57. Original Bankai
Rendering classification

Weapon replacement and approved spiritual clothing replacement.

Character identity

Original Tensa Zangetsu appearance.

Weapon

Construct:

- Slender black blade.
- Defined angular guard.
- Dark handle.
- Appropriate chain or trailing detail.
- Restrained crimson accents.

Do not use the later True Bankai appearance.

Clothing

Construct the original dark spiritual robe.

Include:

- High-quality layered torso garment.
- Separate sleeves.
- Segmented lower coat panels.
- Dark red interior accents where appropriate.
- Independently animated garment sections.

Preserve the player's face and ordinary identity.

Palette

[T19-P1095]
- Robe black: #14141A
- Robe shadow: #26242D
- Crimson lining: #772737
- Blade black: #101116
- Blade highlight: #656875

Activation

- Spiritual energy gathers around the Shikai weapon.
- The weapon contracts into its Bankai silhouette.
- Spiritual clothing manifests.
- Dark energy briefly expands.
- The appearance stabilizes.

Movement

Coat panels respond to running, jumping and Flash Step.

Do not allow them to remain rigid during movement.

Compatible Hollowfication

The Bankai weapon and clothing must remain visible when Hollowfication is active.

The mask is a separate source-owned visual layer.

58. Hollowfication
Rendering classification

Localized head attachment.

Primary identity

The original Hollow mask associated with the approved Soul Reaper progression.

Geometry

Construct:

- Curved ivory facial shell.
- Recessed eye openings.
- Defined nose region.
- Angular cheek sections.

[T19-P1096]
- Appropriate jaw coverage.
- Characteristic crimson markings.

The mask must follow the player's head rotation.

Do not use a flat texture applied directly over the face.

Dimensions

Fit the mask to the standard player head.

Use approximately 0.2–0.5 model units of additional surface offset where required.

Palette

- Ivory: #E5E0D1
- Bone shadow: #A49D90
- Crimson: #B22D3D
- Recessed black: #18151B

Activation

Mask geometry manifests progressively over the face.

Use the existing activation behavior.

First person

Do not render an opaque mask over the player's camera.

Any optional peripheral effect must remain restrained and configurable.

59. Dangai / Mugetsu (T11-AM01)
Rendering classification

One awakening, two visual stages: sustained Dangai partial model overlay and held-weapon override, followed by temporary Mugetsu transformation and final release. Mugetsu itself is not a separately sustained or collectible form.

Dangai: preserve player skin/head, equipment data and hitbox. Construct actual black Shihakusho torso, shoulders, waist and independently animated torn lower robe panels; distinct dark tapered Tensa Zangetsu mesh, guard, wrapped handle, pommel and 10–18 articulated open chain links following the weapon and arm. Dedicated 128/256 texture atlas with physical metal/fabric and separate supernatural masks. Restrained dark pressure currents and detached wisps. Activation 30–40 ticks: concentrate pressure, assemble robe, morph existing sword, wrap chain, stabilize. Follow real standard/slim player and held-item transforms in first and third person; movement, sprint, jump, fall, attack and Flash Step animation. No new item or customization system.

Mugetsu: temporary Final Getsuga Tenshō overlay as specified below.

[T19-P1097]
Construct the approved temporary appearance using:

- Temporary black supernatural ribbons attached behind the head, not hair customization.
- Dark spiritual material around the upper body.
- Appropriate layered clothing or wrapping details.
- Flowing dark supernatural surfaces.

The appearance must remain consistent with the original storyline.

Head and body attachments

Use 4–8 primary tapered head-associated ribbons, 0.7–1.4 blocks long, 16–32 longitudinal subdivisions, independently animated secondary wisps. Preserve original head and skin. Add 3–5 overlapping lower-face wraps, layered torso coverings (128/256 atlas), 4–6 major lower-body flowing sections and irregular arm shells (24–32 circumference × 12–18 longitudinal sections, wrist/hand transitions). Actual animated attachment transforms; physical equipment data and collision unchanged. Conceal rather than delete the underlying Tensa Zangetsu during sword absorption.

Energy

Construct:

- Dense near-black inner surfaces.
- Dark gray spiritual currents.
- Restrained pale edge highlights.
- Large flowing supernatural trails during the technique.

Palette

- Near-black: #08090D
- Spiritual black: #15151D
- Dark gray: #30313B
- Edge gray: #777A87
- Pale highlight: #C5C7D0

Sequence

Align all visual events to the actual technique:

- Manual recast or timeout: identical 80-tick final sequence.
- 0–10t concentrate pressure; 10–25t sword absorption; 25–40t head ribbons extend.
- 40–55t coverings manifest; 55–70t arm shells and currents assemble.
- 70–80t dedicated release pose, final motion and authoritative release.
- 20–30t dissipation: remove owned geometry and restore appropriate weapon/body presentation.
- First successful release enters recovery; after restoration return to normal authorized Shinigami appearance without penalties.

Cleanup

[T19-P1098]
After the first successful final release, follow the actual initial sealing progression in Tab 11. After Complete Spiritual Restoration, never apply another spiritual seal; enforce once-per-life availability in the server gameplay state only.

Do not leave Dangai sword overrides, chains, robes, Mugetsu head ribbons, coverings, arm shells, sounds or effects permanently attached. On death, unequip, logout, invalid state or dimension change follow T11-AM01 lifecycle and restore/reconstruct only authorized visual state. Do not reset the life flag or release transaction from rendering.

PART XIII — FULLBRING FORM
BLUEPRINTS
60. Fullbring visual identity
Fullbring should communicate spiritual manipulation through its existing object and weapon
identities.

Do not introduce additional Fullbring Soul Reaper releases or permanent Fullbring-enhanced
Zanpakutō models.

61. Fullbring Blade
Where the existing implementation contains a manifested blade, preserve its established
identity.

Improve:

- Physical silhouette.
- Blade thickness.
- Edge definition.
- Internal spiritual channels.
- Hand attachment.
- Swing animation.
- Technique origins.

Use the existing approved weapon dimensions.

Do not restore removed Badge Guard mechanics or Crescent Fang counterattack behavior
through visual changes.

62. Fullbring Mantle

[T19-P1099]
Rendering classification

Localized supernatural overlay.

Primary identity

The existing Fullbring Mantle manifestation refined with detailed spiritual geometry.

Construction

Inspect the established Mantle appearance.

Preserve its recognizable shape and approved coverage.

Improve it through:

- Layered supernatural surfaces.
- Defined physical or spiritual edges.
- Independent garment-like sections where appropriate.
- Internal emerald energy circulation.
- Movement-responsive geometry.

Do not introduce unrelated full-body armor.

Palette

- Deep emerald: #205C4A
- Spiritual green: #48BE94
- Mint: #A0F1CF
- Edge white: #E1FFF1

Activation

Spiritual energy gathers from the established Fullbring origin.

The mantle forms progressively around its intended attachment regions.

Idle

Internal spiritual currents move continuously.

Casting

Cross Fang follows the corresponding approved weapon or manifestation animation.

[T19-P1100]
Restoration

The final Soul Reaper restoration must not create a permanent enhanced Mantle, Shikai or
Bankai appearance.

PART XIV — QUINCY FORM BLUEPRINT
63. Vollständig
Rendering classification

Player overlay and external spiritual manifestation.

Primary identity

A geometric spiritual ascension with segmented blue-white wings and a floating halo.

Preserve the physical player identity.

Wing attachment

Attach both wing assemblies to the upper-back region.

Recommended initial root separation: approximately 0.3–0.45 blocks.

Adjust to the actual player model.

Wing dimensions

Recommended total wingspan: 3.5–4.5 blocks.

Each wing should contain five to seven primary geometric segments.

Recommended default: six segments per wing.

Wing construction

Each segment should possess:

- Defined angular silhouette.
- Tapered endpoint.

[T19-P1101]
- Layered translucent material.
- Internal moving energy channels.
- Illuminated edge.
- Independent local transform.

Do not construct ordinary feathered bird wings.

Wing hierarchy

- Upper-back root.
- Left wing root.
- Left inner segments.
- Left outer segments.
- Right wing root.
- Right inner segments.
- Right outer segments.

Each segment should animate independently while maintaining the overall wing shape.

Halo

Construct a three-dimensional geometric spiritual ring.

Recommended diameter: 0.65–0.85 blocks.

Position above the head with appropriate clearance.

Use:

- Angular ring segments.
- Internal geometric markings.
- Controlled rotation.
- Thin illuminated edges.

Spiritual markings

Add approved branching spiritual currents during relevant techniques.

Do not permanently display active Blut Vene or Blut Arterie effects when those abilities are
inactive.

Palette

- Spiritual navy: #24466F
- Quincy blue: #4A91D5
- Cyan: #82DFFF

[T19-P1102]
- Pale blue: #BCEEFF
- Core white: #F3FFFF

Activation

- Geometric spiritual markings appear behind the player.
- Wing roots manifest.
- Inner wing segments unfold.
- Outer wing segments extend.
- Halo assembles.
- Spiritual material stabilizes.

Idle

Wing segments maintain subtle independent movement.

Internal energy travels from wing roots toward their endpoints.

Movement

Wings tilt in response to player movement.

Do not grant flight solely because wings exist.

Bogen

The transformed spiritual bow should possess expanded geometric construction.

Preserve the established projectile count and damage distribution.

Hirenkyaku

Movement trails should consist of short geometric blue-white surfaces.

Deactivation

Wing segments dissolve progressively toward their roots.

The halo separates into geometric fragments.

Medallion compatibility

Bankai Medallion manifestations remain independent of ordinary Quincy transformation
enhancements.

[T19-P1103]
Do not automatically apply Vollständig-specific geometry or gameplay modifiers to stolen Bankai
manifestations.

PART XV — KI FORM BLUEPRINTS
64. Shared Ki transformation architecture
Ki transformations should use:

- Dedicated hair geometry where appropriate.
- Form-specific eye appearance.
- Layered aura surfaces.
- Controlled secondary lightning.
- Movement-responsive energy.
- Form-specific charging behavior.

Do not make every Ki transformation the same aura with a different color.

Preserve the player's identity and equipment according to existing rendering rules.

65. Hair replacement compatibility
Inspect the current player hair implementation.

Minecraft skins may contain painted hair on the base head texture.

When adding three-dimensional transformation hair:

- Preserve the face.
- Preserve skin tone.
- Prevent visible overlapping painted hair where practical.
- Preserve supported head accessories.
- Support slim and standard player models.

Do not permanently modify the player's skin.

Use a reversible visual layer.

Where arbitrary custom skins make perfect hair replacement impossible, provide a documented
compatible fallback.

[T19-P1104]
66. Super Saiyan
Rendering classification

Partial head appearance replacement and supernatural aura.

Primary identity

Sharp golden hair and an energetic golden aura.

Hair geometry

Construct approximately 12–18 primary angular sections.

Use:

- Fitted base hair geometry.
- Upward-facing central spikes.
- Outward-facing side spikes.
- Smaller rear sections.
- Characteristic front sections.

Recommended maximum extension above the ordinary head: 0.25–0.45 blocks.

Do not use one solid golden cuboid.

Palette

- Hair shadow: #A66C20
- Hair gold: #E8B83D
- Hair highlight: #FFF09A
- Aura orange: #F0A22C
- Aura gold: #FFD65B
- Aura white: #FFF5CA

Aura

Construct three principal layers:

- Dense body-adjacent golden layer.
- Turbulent intermediate shell.
- Tapered outer flame-like energy surfaces.

Recommended idle radial extension: approximately 0.15–0.35 blocks beyond the body
silhouette.

[T19-P1105]
The aura should expand during charging.

Activation

- Golden energy gathers.
- Aura begins expanding.
- Hair transitions to its transformed geometry.
- Eyes transition.
- A brief golden pressure wave dissipates.
- Aura stabilizes.

Movement

Aura surfaces stretch backward during rapid movement.

Casting

Ki charging compresses energy toward the body before directing it into the technique.

67. Legendary Super Saiyan
Rendering classification

Advanced partial appearance replacement and major supernatural aura.

Primary identity

An overwhelming green-gold Ki manifestation.

Body proportions

Only modify visual body proportions if consistent with the approved player transformation
design.

Do not automatically copy the enlarged Legendary Saiyan NPC proportions onto the player.

Do not introduce collision or reach changes through cosmetic scaling.

Hair geometry

Construct approximately 18–24 primary angular sections.

Compared with ordinary Super Saiyan:

[T19-P1106]
- Broader hair silhouette.
- More pronounced central spikes.
- Larger outward-facing sections.
- Increased overall visual mass.

Palette

- Hair shadow: #648C30
- Hair green-gold: #B4DB52
- Hair highlight: #E8F8A1
- Aura green: #7AD83D
- Aura lime: #B8FF68
- Core white: #F4FFD7

Aura

Construct:

- Dense inner green energy.
- Broad turbulent intermediate shell.
- Large tapered outer surfaces.
- Occasional spiral currents.
- Restrained secondary lightning where appropriate.

Recommended idle radial extension: approximately 0.35–0.65 blocks beyond the body
silhouette.

Ground effects

Use cosmetic pressure rings and temporary visual debris where appropriate.

Do not remove terrain or introduce additional destruction through the transformation aura.

Activation

- Green-gold energy gathers around the body.
- The aura contracts.
- Transformed hair appears.
- Aura expands into its larger silhouette.
- Secondary currents stabilize.

Casting

Large Ki techniques should visibly draw energy from the surrounding aura.

[T19-P1107]
Do not allow the aura to conceal the actual technique geometry.

68. Ultra Instinct
Rendering classification

Partial head appearance replacement and refined supernatural aura.

Primary identity

Controlled silver-blue energy rather than uncontrolled explosive power.

Hair

Use dedicated silver hair geometry.

Construct approximately 10–16 primary angular sections.

Preserve a recognizable natural hair silhouette.

Avoid making the hairstyle merely a silver recolor of the largest Legendary Super Saiyan model.

Eyes

Use restrained silver-gray eye details.

Avoid excessively bright full-eye illumination.

Palette

- Hair shadow: #8995A5
- Hair silver: #CBD5E0
- Hair highlight: #F3F7FC
- Aura blue: #719ECF
- Aura silver: #C4D8ED
- Core white: #F1FAFF

Aura

Construct:

- Thin silver inner layer.
- Flowing blue-white intermediate surfaces.
- Soft tapered outer currents.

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

[T19-P1112]
72. Shared Susanoo architecture
Susanoo requires a dedicated articulated supernatural model.

Do not implement Susanoo as a large translucent player-shaped cuboid.

Create a shared manifestation rig supporting:

- Root.
- Pelvis where applicable.
- Spine.
- Rib cage.
- Neck.
- Skull.
- Left shoulder.
- Right shoulder.
- Upper arms.
- Forearms.
- Hands.
- Fingers.
- Spiritual tissue.
- Armor.
- Weapons.
- Lower-body limbs.
- Wings.

Only display the components belonging to the active stage.

73. Shared Susanoo materials
Use at least three principal visual layers.

Skeletal layer

Dense spiritual bone geometry with readable shapes.

Spiritual tissue layer

Translucent supernatural surfaces surrounding the skeletal structure.

Only display this layer at the appropriate stages.

Armor layer

[T19-P1113]
Defined angular spiritual armor with visible thickness and distinct panel geometry.

Only display this layer at the appropriate stages.

Palette

- Deep spiritual violet: #2D174C
- Inner violet: #4C287D
- Primary violet: #8050CA
- Outer violet: #A06DE7
- Lavender edge: #D0B5FF

Use the approved Sharingan form color profile.

74. Susanoo Stage I — Rib Cage
Visual height

Approximately 2.5 blocks.

Geometry

Construct:

- Curved spiritual spine.
- Five to seven paired ribs.
- Open front-facing structure.
- Small lower rib connections.
- Layered spiritual surfaces.

The rib cage should surround the player's torso.

Rib construction

Use curved tapered meshes.

Each rib should possess:

- Defined attachment to the spine.
- Curved outward path.
- Tapered forward endpoint.
- Spiritual material thickness.

Do not use straight rectangular bars as the complete rib structure.

[T19-P1114]
Restrictions

Do not display:

- Skull.
- Arms.
- Legs.
- Full armor.
- Wings.

Activation

The spine manifests first.

Rib pairs extend outward sequentially.

Defensive response

When the actual defensive mechanic activates, display a localized ripple through the
corresponding rib region.

Do not create additional defense from the ripple itself.

75. Susanoo Stage II — Single Arm
Visual height

Approximately 4 blocks.

Geometry

Retain the rib cage.

Add:

- One shoulder assembly.
- One upper-arm bone.
- Paired forearm bones.
- Wrist.
- Palm.
- Articulated fingers.

Hand construction

[T19-P1115]
Construct five recognizable fingers with appropriate segmented joints.

Use simplified angular anatomy.

Arm animation

Support:

- Shoulder rotation.
- Elbow rotation.
- Wrist rotation.
- Finger movement.
- Existing attack animation.
- Existing defensive animation.

The manifestation arm must possess independent animation.

Do not simply scale up and mirror the player's physical arm.

Restrictions

Do not display:

- Second arm.
- Complete skull.
- Full spiritual tissue.
- Complete armor.
- Legs.
- Wings.

Stage transition

The existing rib cage expands smoothly.

The shoulder manifests.

Upper arm, forearm and hand assemble in sequence.

76. Susanoo Stage III — Skeletal Upper Body
Visual height

Approximately 6 blocks.

Geometry

[T19-P1116]
Construct:

- Complete skeletal upper torso.
- Large spiritual skull.
- Recessed eye sockets.
- Separate jaw.
- Segmented spine.
- Open rib cage.
- Two shoulder assemblies.
- Two articulated arms.
- Two skeletal hands.
- Segmented fingers.

Skull

Use a distinctive angular supernatural skull.

Construct:

- Defined brow.
- Recessed eye regions.
- Angular cheek geometry.
- Separate jaw.
- Spiritual internal illumination.

Animation

Both arms animate independently.

The skull follows manifestation orientation.

The rib cage and torso follow the player's movement.

Restrictions

Do not display:

- Complete spiritual tissue.
- Complete armor.
- Lower-body legs.
- Wings.

77. Susanoo Stage IV — Armored Manifestation

[T19-P1117]
Visual height

Approximately 8 blocks.

Geometry

Retain the skeletal upper-body structure.

Add:

- Spiritual tissue around the torso.
- Spiritual tissue around the arms.
- Layered chest armor.
- Angular shoulder armor.
- Forearm armor.
- Defined helmet.
- Spiritual sword.
- Spiritual shield.

Tissue construction

Use translucent curved surfaces surrounding the skeletal structure.

The tissue should communicate a more complete supernatural body.

Do not use an ordinary opaque humanoid body.

Armor construction

Use:

- Layered chest plates.
- Angular shoulder guards.
- Segmented forearm guards.
- Distinct helmet geometry.
- Internal spiritual seams.
- Defined edges.

Armor must have visible thickness.

Weapon attachment

Attach the spiritual sword and shield to their correct manifestation hands.

Weapons must follow independent manifestation animations.

[T19-P1118]
Restrictions

Do not introduce complete lower-body legs or wings before Stage V.

78. Susanoo Stage V — Perfect Susanoo
Visual height

Approximately 16 blocks.

Primary identity

A complete articulated spiritual giant.

This stage must appear as a separate supernatural character coordinated with the player.

Player core

The player is physically positioned within the chest core according to the Sharingan gameplay
specification.

Recommended core height: approximately 11 blocks above the manifestation's ground-level
origin.

Do not render the entire avatar above the player's head.

Coordinate architecture

Maintain separate transforms for:

- Authoritative player position.
- Manifestation root.
- Chest core.
- Pelvis.
- Torso.
- Head.
- Limb joints.
- Weapon origins.
- Wing roots.
- Camera targets.

Derive the manifestation root from the authoritative player core and active pose.

Physical structure

[T19-P1119]
Construct:

- Complete pelvis.
- Full torso.
- Neck.
- Helmeted head.
- Two articulated arms.
- Two articulated hands.
- Two upper legs.
- Two lower legs.
- Two feet.
- Complete spiritual tissue.
- Layered spiritual armor.
- Large spiritual wings.
- Approved spiritual weapons.

Proportion targets

Recommended initial visual proportions:

- Total height: 16 blocks.
- Shoulder width: approximately 5–6 blocks.
- Torso height: approximately 5 blocks.
- Leg assembly height: approximately 6–7 blocks.
- Arm length: approximately 6 blocks.
- Head and helmet height: approximately 2 blocks.

These are overlapping construction dimensions and must be refined to produce the correct total
silhouette.

Armor

Construct individual armor assemblies for:

- Helmet.
- Chest.
- Shoulders.
- Forearms.
- Waist.
- Thighs.
- Shins.
- Feet.

Use layered angular geometry.

[T19-P1120]
Do not create one enormous armor-textured cuboid.

Wings

Construct two large articulated spiritual wings.

Recommended total wingspan: approximately 18–24 blocks.

Use five to eight major structural sections per wing.

Add layered spiritual surfaces between the primary structures where appropriate.

The wings must contribute to the complete Perfect Susanoo silhouette.

Player core appearance

Construct a translucent spiritual chamber around the suspended player.

Recommended visual diameter: approximately 1.3–1.7 blocks.

Include:

- Transparent spherical boundary.
- Two or three rotating spiritual rings.
- Inward-moving energy currents.
- Outward energy channels connecting to the avatar.
- Restrained illumination.

The player should remain visible within the core.

Grounded locomotion

Animate:

- Pelvis movement.
- Alternating leg motion.
- Knee rotation.
- Foot placement.
- Torso counter-rotation.
- Arm movement.
- Wing stabilization.

Avoid moving the entire giant as a rigid statue.

Terrain awareness

[T19-P1121]
Use the terrain-aware visual and gameplay behavior established by the Sharingan specification.

Do not allow cosmetic foot placement to override authoritative movement.

Flight

When actual Stage V flight is active:

- Adjust leg posture.
- Extend the wings.
- Animate wing orientation.
- Stabilize torso movement.
- Apply appropriate flight trails.

Do not grant flight from the visual renderer.

Camera

Support the approved first-person core view and expanded third-person camera behavior.

Camera adjustments must:

- Respect obstruction.
- Remain configurable where appropriate.
- Restore correctly when the form ends.
- Avoid leaving permanent zoom changes.

Stage IV to V transition

Only begin the final manifestation after successful gameplay validation.

Sequence:

- Existing upper-body armor stabilizes.
- Pelvis and lower-body structure manifest.
- Legs and feet form.
- Full-body armor completes.
- Wings unfold.
- Player core stabilizes at the authorized position.

If gameplay validation fails, retain Stage IV.

Do not visually manifest Stage V before its activation succeeds.

Deactivation

[T19-P1122]
Follow the approved safe descent and player-position restoration behavior.

Remove the complete manifestation only in coordination with the authoritative state.

Do not strand the player in the air because the renderer removed the avatar.

79. Susanoo performance
Reuse shared skeletal and armor geometry across stages.

Do not allocate a completely separate full model every time the stage changes.

Use:

- Component visibility.
- Cached meshes.
- Stage-specific animation profiles.
- Material variants.
- Distance-based decorative detail reduction.

Preserve the main silhouette even at reduced detail.

PART XVIII — RELIC MANIFESTATIONS
80. Bankai Medallions
Medallion manifestations must receive the same technical quality standard as ordinary forms.

They remain separate from ordinary player Soul Reaper progression.

Reuse compatible visual assets from the corresponding Tab 18 NPC blueprints.

Do not create inconsistent player and NPC versions of the same Bankai.

81. Senbonzakura Kageyoshi
Preserve the existing implementation.

Do not redesign its established geometry, animation or VFX.

Improve only verified rendering defects or compatibility problems.

[T19-P1123]
82. Hihiō Zabimaru
Use the original skeletal serpent manifestation.

Reuse the corresponding Tab 18 model architecture.

Require:

- Articulated serpent skull.
- Independent jaw.
- Segmented skeletal body.
- Crimson spiritual connections.
- Continuous curved movement.
- Correct hand or weapon attachment.
- Original fur mantle where established.

Preserve the approved ability geometry and reach.

Do not introduce Sōō Zabimaru.

83. Jakuhō Raikōben
Use the original fictional golden spiritual manifestation.

Reuse the corresponding Tab 18 visual architecture.

Require:

- Recognizable golden silhouette.
- Defined angular spiritual ornamentation.
- Correct arm attachment.
- Dedicated manifestation animation.
- Appropriate charging illumination.
- Correct cleanup after the technique.

Do not substitute real-world weapon assets.

84. Daiguren Hyōrinmaru
Use the original ice manifestation.

Require:

- Two articulated crystalline wings.
- Segmented ice tail.

[T19-P1124]
- Approved ice formations around limbs.
- Three floating ice flowers.
- Crystalline spiritual weapon details.

Reuse the corresponding Tab 18 assets where appropriate.

The ice flowers must reflect the actual established duration behavior.

Do not introduce the mature adult transformation.

PART XIX — ADDITIONAL FORM AND
STATE COVERAGE
85. Complete registry audit
Before implementing any discipline, identify every registered:

- Transformation.
- Awakening.
- Evolution.
- Sustained manifestation.
- Alternate form.
- Temporary appearance replacement.
- Spiritual armor state.
- Form-related visual effect.

Compare the results against Tab 19.

Do not assume that this document contains every existing internal identifier.

86. Unlisted existing forms
If an existing form is not explicitly listed:

- Preserve its gameplay.
- Preserve its established visual identity.
- Apply the shared technical standards.
- Create a dedicated visual blueprint.
- Document the blueprint before making substantial appearance changes.

[T19-P1125]
Do not invent new forms to fill perceived gaps.

87. Removed forms
Do not restore removed content through the rendering architecture.

This includes any removed transformations, abilities or progression systems identified by the
Master Integration and discipline specifications.

Unused legacy visual assets may be retained only where necessary for migration or compatible
remaining content.

PART XX — VEIL MATRIX INTEGRATION
88. Form previews
Every obtainable form must have a Veil Matrix preview using its actual implemented model.

Do not use a static placeholder icon as the complete form preview.

89. Preview controls
Support:

- Model rotation.
- Zoom.
- Base appearance.
- Transformed appearance.
- Idle animation.
- Activation animation.
- Deactivation animation.
- Alternate-state selection.
- Manifestation-stage selection.
- Relevant technique preview where supported.

90. Player appearance
Where practical, previews should use the player's current appearance.

[T19-P1126]
Support:

- Current skin.
- Standard or slim model.
- Equipment.
- Relevant visual replacements.
- Applicable compatible form layers.

Previewing a form must not activate it in gameplay.

91. Mastery previews
Display actual mastery-related visual changes where defined.

Do not invent cosmetic upgrades for every mastery rank.

If mastery only changes gameplay, preserve the same visual appearance.

92. Locked form previews
Follow the Veil Matrix spoiler and discovery settings.

Previewing locked forms must not:

- Unlock them.
- Grant abilities.
- Change progression.
- Reveal prohibited discovery information.
- Activate their effects.

93. Technique variant previews
Where a transformation modifies technique geometry, the preview should use the actual
transformed variant.

Do not display ordinary Fireball geometry while labeling it as its awakened version.

PART XXI — PERFORMANCE AND
COMPATIBILITY

[T19-P1127]
94. Mesh caching
Cache reusable static geometry.

Avoid rebuilding:

- Hair meshes.
- Skeletal body meshes.
- Armor geometry.
- Wing geometry.
- Mask geometry.
- Weapon geometry.

Animate cached geometry through transforms where possible.

95. Procedural geometry updates
Update dynamic geometry only when necessary.

Use appropriate interpolation between updates.

Avoid unnecessary allocations during rendering.

Reuse buffers and temporary data structures.

96. Distance-based detail
Recommended initial detail tiers:

Near: 0–16 blocks

- Complete primary geometry.
- Full material layers.
- Secondary animation.
- Decorative effects.

Medium: 16–48 blocks

- Complete silhouette.
- Reduced secondary motion.
- Reduced decorative effects.
- Simplified internal material layers where necessary.

Far: beyond 48 blocks

[T19-P1128]
- Preserve recognizable silhouette.
- Reduce minor decorative geometry.
- Reduce secondary particles.
- Simplify nonessential shader work.

Adjust thresholds through profiling.

Large manifestations may require different distance thresholds.

97. Multiplayer
Test multiple transformed players simultaneously.

Verify:

- Correct independent form states.
- Correct appearance.
- Correct animations.
- Correct attachment positions.
- Correct activation timing.
- Correct cleanup.
- Acceptable rendering performance.

Do not share mutable animation state between different players.

98. Shader compatibility
Inspect compatibility with the actual rendering environment.

Provide appropriate fallbacks for:

- Unsupported shader features.
- Framebuffer limitations.
- Transparency problems.
- External shader packs.
- Reduced visual settings.

A missing optional distortion effect must not make the entire transformation invisible.

99. Accessibility
Respect client visual settings.

Provide options for:

[T19-P1129]
- Reduced particles.
- Reduced distortion.
- Reduced screen effects.
- Reduced flashing.
- Reduced secondary animation.
- Reduced transformation sound volume.

Essential gameplay indicators and primary form geometry should remain readable.

100. Render bounds
Large supernatural manifestations require appropriate visual bounds.

Prevent incorrect disappearance caused by ordinary player-sized render culling.

Expand visual render bounds where required.

Do not expand gameplay collision solely to correct rendering.

PART XXII — DEVELOPMENT VISUAL
INSPECTOR
101. Shared inspector
Extend the development-only model inspector established in Tab 18.

Support both NPC and player transformation assets.

102. Inspector controls
Include:

- Form selection.
- Model rotation.
- Camera zoom.
- Animation selection.
- Timeline scrubbing.
- Playback speed.
- Activation progress.

[T19-P1130]
- Alternate state.
- Susanoo stage.
- Physical geometry visibility.
- Aura visibility.
- Emissive visibility.
- Translucent layer visibility.
- Distortion visibility.
- Attachment visibility.
- Collision visibility.
- Render bounds visibility.
- Standard or slim player model.
- Equipment visibility.

103. Debug visualization
Provide development-only indicators for:

- Model roots.
- Joint pivots.
- Attachment origins.
- Manifestation origins.
- Player core.
- Weapon origins.
- Visual bounds.
- Gameplay collision bounds.

Use these indicators to verify alignment.

Do not expose debug geometry during ordinary gameplay.

PART XXIII — MANDATORY PER-FORM
VERIFICATION
104. Required visual previews
For every form, produce actual rendered previews of:

- Front.
- Rear.

[T19-P1131]
- Left side.
- Right side.
- Front three-quarter.
- Rear three-quarter.
- First person where applicable.

Use implemented assets rather than concept art.

105. Animation previews
Verify:

- Activation.
- Active idle.
- Walking.
- Running.
- Jumping.
- Falling.
- Flight where applicable.
- Technique charging.
- Technique release.
- Deactivation.
- Alternate-state transitions.
- Stage transitions.

106. Geometry-only verification
Disable decorative effects.

Inspect the essential form geometry.

Confirm:

- Correct silhouette.
- Correct dimensions.
- Correct attachment points.
- Correct body coverage.
- Correct model hierarchy.
- Correct proportions.
- Correct geometry construction.

107. Material verification

[T19-P1132]
Inspect individual material layers.

Confirm:

- Correct physical shading.
- Correct transparency.
- Correct internal energy movement.
- Correct emissive regions.
- Correct dark material rendering.
- Correct depth handling.
- Correct color palette.

108. Animation verification
Inspect normal and reduced playback speeds.

Check for:

- Disconnected components.
- Incorrect pivots.
- Inverted geometry.
- Excessive clipping.
- Floating accessories.
- Incorrect weapon orientation.
- Sudden unwanted changes.
- Incorrect secondary movement.
- Animation desynchronization.

109. Compatibility verification
Test:

- Standard player model.
- Slim player model.
- Different player skins.
- Equipment.
- First-person camera.
- Third-person camera.
- Compatible simultaneous forms.
- Multiplayer.
- Dimension changes.
- Reconnection.
- Reduced visual settings.

[T19-P1133]
110. Gameplay preservation
Confirm that visual implementation has not changed:

- Damage.
- Defense.
- Movement.
- Reach.
- Collision.
- Duration.
- Cooldown.
- Mastery.
- Acquisition.
- Resource requirements.
- Ability authorization.

Any intentional gameplay change must originate from its authoritative discipline specification.

111. Form completion gate
Do not consider a discipline complete while its required forms are visually incomplete.

A form does not pass merely because:

- It activates.
- Its buffs function.
- Its renderer compiles.
- Its texture exists.
- It produces particles.
- It appears in the Veil Matrix.

It must satisfy its individual blueprint and applicable shared standards.

If actual visual verification is unavailable, report the form as implemented but visually unverified.

Do not fabricate preview results.

> Manual acceptance/report section relocated to `manual/19-transformation-standards.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

114. Final objective

[T19-P1135]
Veilbound transformations should feel like substantial supernatural manifestations rather than
ordinary Minecraft status effects.

Every form should communicate its identity through deliberate geometry, animation, material
construction and discipline-specific effects.

The player should be able to recognize a transformation from its silhouette, movement and
supernatural presentation without needing to read its name.

Implement each form correctly during its discipline rework.

Use the final Tab 19 review to verify and refine completed work, not to compensate for
knowingly incomplete initial implementations.

PART XXIV — DIVERGENT FIST
RENDERING STANDARD
115. Primary visual benchmark
The existing Divergent Fist implementation is the primary technical and visual benchmark for
supernatural rendering throughout Veilbound.

Before constructing new supernatural forms, inspect the actual Divergent Fist implementation,
including:

- Procedural mesh construction.
- Body-part attachment transforms.
- Shader programs.
- Material definitions.
- Texture sampling.
- Parallax calculations.
- Internal energy animation.
- Surface deformation.
- Transparency.
- Dark internal material.
- Emissive regions.
- Detached wisps.
- First-person rendering.
- Third-person rendering.

Trace the complete rendering pipeline from the technique state to the final rendered surface.

[T19-P1136]
Do not merely inspect screenshots or imitate its color palette.

Understand how its geometry and materials work together.

116. Minimum visual quality
All applicable supernatural transformations and manifestations must meet or exceed the visual
sophistication of Divergent Fist.

This does not mean every effect should resemble cursed energy.

It means every effect should demonstrate comparable attention to:

- Three-dimensional shape.
- Internal material depth.
- Animated energy.
- Surface construction.
- Material layering.
- Silhouette.
- Attachment accuracy.
- Movement.
- Lighting.
- Transparency.

Divergent Fist establishes the quality floor, not a universal artistic appearance.

117. Geometry-driven supernatural effects
Supernatural effects must begin with deliberately constructed geometry.

Do not begin with a generic particle emitter and attempt to approximate the desired shape.

Construct actual surfaces representing the intended effect.

Examples:

- Fire shells around skeletal limbs.
- Curved atmospheric ribbons.
- Liquid armor shells.
- Branching electrical channels.
- Spiritual skeletal ribs.
- Geometric spiritual wings.
- Volumetric Ki aura shells.
- Gravitational orbital surfaces.

[T19-P1137]
Geometry must remain recognizable independently of its shader.

118. Internal material architecture
For applicable energy surfaces, construct a material using multiple independently controlled
layers.

Layer A — Internal foundation

Defines the deepest visible portion of the supernatural material.

Depending on the discipline, this may be:

- Near-black cursed energy.
- Dense combustion.
- Deep blue liquid.
- Concentrated spiritual energy.
- Compressed atmospheric energy.
- Dark gravitational material.

Layer B — Internal moving patterns

Contains animated energy structures beneath the apparent surface.

Use multiple texture samples moving at different speeds and orientations.

Avoid identical movement across every layer.

Layer C — Structural energy currents

Contains brighter irregular patterns traveling through the material.

These currents should appear to follow the shape of the geometry.

Layer D — Peripheral illumination

Defines selected edges and surface boundaries.

Use controlled emissive highlights.

Avoid uniform neon outlines.

Layer E — Secondary surface

[T19-P1138]
Where appropriate, add a separate translucent shell with independently animated geometry or
material coordinates.

Layer F — Detached energy

Where appropriate, generate small wisps, fragments or currents separating from the primary
manifestation.

These must complement the primary geometry rather than replace it.

119. Parallax depth
Reuse or extend the existing Divergent Fist material architecture for effects requiring apparent
internal depth.

Inspect the existing implementation before selecting the sampling method.

Support:

- View-dependent texture displacement.
- Multiple internal sampling layers.
- Independent layer rotation.
- Independent layer movement.
- Controlled depth separation.
- Surface-relative material coordinates.
- Stable behavior during camera rotation.

The internal material must not appear as a single animated texture attached to a flat surface.

When viewed from different angles, the internal energy should exhibit convincing apparent
depth.

Parallax is not a replacement for actual three-dimensional geometry.

Use both where appropriate.

120. Material coordinate stability
Supernatural materials must remain correctly attached to their geometry.

Avoid:

- Textures sliding incorrectly across limbs.
- Patterns restarting during movement.
- Camera-dependent texture stretching.

[T19-P1139]
- Visible UV seams.
- Discontinuous energy flow between adjacent surfaces.
- Sudden changes during camera perspective transitions.

Use appropriate local-space, surface-space or world-space coordinates depending on the effect.

Body-attached effects should generally use stable local attachment coordinates.

121. Independent animation systems
Separate the following animation categories:

Model animation

Movement of the physical or supernatural model.

Geometry animation

Changes to the actual supernatural surface shape.

Material animation

Movement of internal energy patterns.

Emissive animation

Changes to localized illumination.

Secondary effect animation

Movement of detached wisps, trails and other decorative elements.

These systems must not depend on one shared oscillation.

For example, a flame shell may slowly change its silhouette while internal currents move rapidly
upward and detached wisps move independently.

This independence is essential to creating convincing supernatural energy.

122. Irregular surface construction
Where appropriate, supernatural geometry must possess controlled irregularity.

Avoid perfectly smooth:

[T19-P1140]
- Spheres.
- Cylinders.
- Cones.
- Tubes.
- Uniform ribbons.

Use controlled deformation to create:

- Tapered flame tips.
- Uneven energy boundaries.
- Localized surface expansion.
- Curved energy currents.
- Irregular supernatural protrusions.
- Moving surface disturbances.

Preserve deliberate geometric precision for disciplines such as Quincy, where irregularity would
conflict with the intended identity.

123. Dark energy rendering
Use Divergent Fist as the primary reference for dark supernatural energy.

Dark energy requires actual dark material contribution.

Do not rely exclusively on additive blending.

Construct dark internal regions with brighter energy moving through and around them.

Apply this principle where appropriate to:

- Black Flame.
- Cursed Energy.
- Mugetsu.
- Dark Hollow energy.
- Gravity.
- Susanoo internal spiritual materials.

Adapt the material to each discipline.

Do not simply recolor Divergent Fist.

124. Attachment accuracy
All body-attached supernatural effects must follow the actual animated body part.

[T19-P1141]
Reuse the attachment methodology demonstrated by Divergent Fist.

Effects must follow:

- Limb rotation.
- Joint movement.
- Walking.
- Running.
- Attack animations.
- Item-use animations.
- First-person arm movement.
- Third-person poses.

A supernatural forearm effect must rotate with the forearm rather than remain aligned with the
player's global orientation.

125. Discipline-specific material profiles
Create reusable material profiles derived from the shared rendering architecture.

Fire

- Turbulent combustion patterns.
- Upward internal flow.
- White-yellow concentrated regions.
- Orange and red intermediate surfaces.
- Irregular tapered flame boundaries.
- Heat distortion where supported.

Black Flame

- Near-black internal surfaces.
- Indigo internal movement.
- Violet fractures and currents.
- Lavender peripheral illumination.
- Dense irregular flame geometry.

Wind

- Transparent curved surfaces.
- Directional internal currents.
- White and silver pressure patterns.
- Tapered ribbon geometry.
- Restrained atmospheric distortion.

[T19-P1142]
Water

- Deep blue internal layers.
- Cyan and turquoise circulation.
- Moving surface highlights.
- Curved translucent shells.
- White foam-like boundaries.
- Convincing apparent liquid depth.

Steam

- Multiple independently moving vapor layers.
- Soft internal density variation.
- Pale pressure currents.
- Irregular translucent boundaries.
- Restrained distortion.

Lightning

- Branching three-dimensional geometry.
- Bright central electrical paths.
- Blue intermediate illumination.
- Independent secondary branches.
- Rapid directional material movement.

Blood

- Opaque organic geometry.
- Dark crimson internal seams.
- Localized supernatural currents.
- Layered chitin surfaces.
- Articulated appendages.

Curse

- Dense dark internal material.
- Bright irregular cursed-energy currents.
- Apparent internal depth.
- Irregular curved boundaries.
- Detached supernatural wisps.

Hollow

- Physical ivory mask geometry.

[T19-P1143]
- Dark spiritual material.
- Concentrated crimson or approved energy colors.
- Layered spiritual pressure surfaces.

Soul Reaper

- Defined physical weapon geometry.
- Concentrated spiritual material.
- Directional internal energy.
- Appropriate dark or luminous energy layers.

Fullbring

- Object-centered spiritual material.
- Emerald internal currents.
- Defined manifestation geometry.
- Localized spiritual illumination.

Quincy

- Precise angular geometry.
- Geometric internal patterns.
- Blue-white spiritual currents.
- Defined translucent surfaces.
- Controlled edge illumination.

Ki

- Layered volumetric aura shells.
- Concentrated internal energy.
- Form-specific turbulence.
- Independent outer wisps.
- Directional movement during charging and flight.

Gravity

- Dark internal material.
- Violet parallax layers.
- Rotating orbital patterns.
- Curved spatial surfaces.
- Localized distortion.

Temporal

[T19-P1144]
- Controlled spatial and temporal distortion.
- Independently moving material layers.
- Appropriate afterimage behavior.
- Existing technique-specific visual identity.

Sharingan

- Layered spiritual skeletal geometry.
- Translucent spiritual tissue.
- Dense armor surfaces.
- Violet internal energy circulation.
- Illuminated structural seams.

126. Shared implementation rather than duplication
Where technically appropriate, extend the existing Divergent Fist rendering infrastructure into
reusable systems.

Potential shared components include:

- Procedural mesh builder.
- Curved surface builder.
- Limb attachment utilities.
- Spline geometry.
- Material profile registry.
- Parallax material renderer.
- Emissive surface renderer.
- Animated energy texture system.
- Dark material renderer.
- Detached wisp renderer.
- Visual state controller.

Use the actual existing code architecture as the starting point.

Do not create redundant systems for every discipline.

Do not break the existing Divergent Fist implementation while generalizing its infrastructure.

127. Prohibited shortcuts
Do not substitute the required visual construction with:

- Vanilla flame particles.
- Generic dust particles.

[T19-P1145]
- Flat billboard textures.
- Simple colored transparent cubes.
- Unmodified vanilla potion effects.
- Static glowing outlines.
- Single-layer animated textures.
- Identical aura geometry across unrelated forms.
- Recolored Divergent Fist meshes without discipline-specific construction.

These may be used as secondary details where appropriate, but never as the complete
implementation of a major supernatural effect.

128. Benchmark comparison
During every applicable discipline rework, compare the new effect against the existing Divergent
Fist implementation.

Evaluate:

- Geometry quality.
- Apparent depth.
- Internal animation.
- Material complexity.
- Silhouette.
- Attachment accuracy.
- Movement response.
- Transparency.
- Visual readability.
- Performance.

The new effect should possess comparable visual sophistication while retaining its own
discipline identity.

Do not judge quality solely by particle count, brightness or effect size.

129. Regression testing
After modifying shared rendering infrastructure, verify that Divergent Fist continues to render
correctly.

Test:

- First person.
- Third person.
- Both arms.

[T19-P1146]
- Walking.
- Running.
- Attacking.
- Camera rotation.
- Different player models.
- Multiplayer.
- Reduced visual settings.

Preserve its existing recognizable appearance unless a separate specification explicitly
authorizes changes.

130. Global applicability
The Divergent Fist standard applies beyond player transformations.

Apply it wherever appropriate to:

- Ordinary techniques.
- Awakened technique variants.
- Ultimate techniques.
- NPC supernatural effects.
- Boss transformations.
- Spiritual weapons.
- Summoned manifestations.
- Ritual effects.
- Environmental supernatural phenomena.

Reference this section during Tab 18 NPC implementation as well as every individual discipline
rework.

Physical models do not require supernatural shader effects on every surface.

Apply the standard intelligently according to the intended material.

131. Completion requirement
An applicable supernatural effect must not be considered visually complete simply because it
functions correctly.

It must demonstrate deliberate geometry, material construction, internal animation and
appropriate visual depth.

Use Divergent Fist as the established visual benchmark throughout development.

Actual rendered inspection is mandatory.

[T19-P1147]
If the existing renderer cannot support a required effect, document the limitation and extend the
shared infrastructure where practical rather than silently substituting a lower-quality
implementation.

---

## T19-AM01 — Transformation review extension

- **T19-AM01-R0001:** Verify actual Dangai production sword, robe, chain, texture atlas and movement animations against T11-AM01-R0004; first/third person, standard/slim, weapon arm orientation, equipment and original head preservation.
- **T19-AM01-R0002:** Verify Mugetsu production wraps, torso, lower-body material, temporary head ribbons, procedural arm shells, absorption and release animation against T11-AM01-R0005. No customization system, skin edits or separate collectible stage.
- **T19-AM01-R0003:** Apply actual Divergent Fist architecture: nonadditive dark foundation, 3–5 independently animated layers where appropriate, structural currents, emissive masks, camera-responsive parallax, secondary geometry, actual attachment transforms. Verify daylight/darkness, occlusion, all angles, reduced motion, LOD, Matrix previews and source-owned cleanup.
- **T19-AM01-R0004:** Verify manual and timeout transitions, 10/5/3-second warnings, late observers, reconnect, dimension changes, death/unequip and restored normal appearance. Phase 11 owns production; this is consolidated review, not asset deferral. Record actual asset paths, screenshots/video and limitations; compilation alone is not visual verification.


## T19-AM02 — Super Saiyan Rosé production profile and review

Primary gameplay authority: [Tab 14 T14-AM01](14-ki.md). Add Rosé as the fourth mutually exclusive Ki awakening; retain all three previous forms. Phase 14 owns production, Phase 19 reviews completed assets. Creative-only authorization in Overhaul I does not reduce the production standard or defer visual work. The Overhaul II Shenron wish is the only deferred acquisition dependency.

**Rendering category:** player overlay plus compatible temporary model attachments. Preserve player UUID, skin, face, head, collision, equipment and standard/slim model. No new character/hair customization. If existing reversible Ki hair geometry is genuinely supported, a dedicated fitted rose-colored temporary spiked overlay may be used without skin edits; otherwise use asymmetrical, tapered head-adjacent spiritual ribbons (6–10 sections, not literal hair). Preserve existing Ki hair implementation elsewhere. Do not create a full-body replacement or generic recolored Super Saiyan aura.

**Palette:** near-black plum #130B20, dark magenta #43213F, rose #B74478, hot rose #EE76A9, pale pink #FFD2E5, optional pale violet #AC8AD6. Dark nonadditive foundation remains readable; pink-white currents independently emissive. Use actual mask atlas 128×128 or 256×256 where warranted, separate physical/energy/emissive regions. Distinct narrow, controlled, rising silhouette with asymmetrical angular folds and curved pressure surfaces. Close aura shell 24–32 circumferential × 12–20 vertical sections, idle extension 0.18–0.35 blocks, variable width and 3–5 independent internal parallax layers. Outer 4–8 detached tapered ribbons, 16–32 longitudinal subdivisions, and sparse branching currents following actual model transforms. Hand shells 24–32 circumferential × 10–16 longitudinal where charging or divine blade/scythe is active. No constant opaque aura or fake hair customization. E1–E2 idle, E3–E4 localized cast peaks only.

**Animation:** use existing compatible Ki activation timing; proposed cosmetic 30–40 ticks: inward compression, dark plum shell, rising rose currents, defined head/shoulder silhouette, brief pressure ring, stable aura. Idle controlled directional motion; sprint/flight trails follow actual movement; casting draws currents into actual animated hands/weapon, without moving authoritative cast origin. Deactivation 15–25 cosmetic ticks contracts layers and clears source-owned state; gameplay ends at authoritative timestamp. No duration refresh from animation/reload. First person uses small forearm/hand currents and attached scythe/blade, not full third-person aura. Verify both perspectives, standard/slim, equipment visibility, all angles and resource reload. Scythe is external/held attachment, not player armor; only active Rosé permits it per Tab 14. Use real weapon model transforms and separate material mask; see Tab 20 T20-AM02.

- **T19-AM02-R0001:** Verify actual Rosé silhouette, geometry, texture atlas, dark material, emissivity, independent animation and parallax, including fallback when reversible hair layer unavailable. No customization or permanent skin changes.
- **T19-AM02-R0002:** Verify activation, idle, movement, charging, scythe attachment, dissipation, standard/slim and first/third person; normal equipment, form exclusivity, owner cleanup, reconnect and late observers.
- **T19-AM02-R0003:** Include real Matrix preview and actual rendered evidence; compare with Divergent Fist, preserve all prior Ki forms and T11-AM01 Dangai/Mugetsu. Record implementation, runtime and visual verification separately. Phase 19 cannot be used to postpone Phase 14 production.
