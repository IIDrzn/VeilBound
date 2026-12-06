# Tab 20 — Technique Vfx Standards — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/20-technique-vfx-standards.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/20-technique-vfx-standards.md` to locate feature sections without rereading completed work.

These are consolidated review phases. Required production assets already belong to their discipline phases; fix remaining defects and integrate unreviewed/remaining content. Do not regenerate working assets merely to create evidence. Production inspectors/previews remain actual features, even though routine manual verification belongs to the user.

## Approved amendment — T11-AM01

[Tab 11 — Soul Reaper](11-soul-reaper.md) T11-AM01 and [Tab 19 — Transformations](19-transformation-standards.md) govern Dangai and Mugetsu. Revised §140–143 below and T20-AM01 extend the existing blueprints; original gameplay dimensions remain authoritative. All production VFX belong to Phase 11, with consolidated Phase 20 review. The first release alone triggers sealing; restored use is once per life without additional penalties.

## Approved amendment — T14-AM01

[Tab 14 T14-AM01](14-ki.md) adds Divine Ki, God Split Cut, Black Kamehameha, Divine Energy Scythe, Divine Rift and Super Saiyan Rosé. See T20-AM02 below for production blueprints and ordinary Ki Rosé variants. Phase 14 owns production; Phase 20 reviews. Preserve all original profiles and T11-AM01.

---

[T20-P1148]
VEILBOUND — TAB 20

Technique VFX Architecture, Emissive
Rendering & Individual Ability Blueprints

PART I — AUTHORITY AND
IMPLEMENTATION
1. Purpose
Establish a comprehensive visual production standard for every technique in Veilbound.

Every supernatural technique must possess deliberate visual construction appropriate to its
identity, power, function and progression.

The existing Divergent Fist implementation establishes the minimum technical and visual
benchmark for applicable supernatural effects.

Veilbound should be recognizable through the quality of its:

- Procedural three-dimensional geometry.
- Animated supernatural materials.
- Internal energy movement.
- Apparent material depth.
- Emissive rendering.
- Charging animations.
- Projectile construction.
- Impact effects.
- Spiritual manifestations.
- Transformation-specific technique variants.

Do not treat visual effects as an optional addition after gameplay implementation.

2. Mandatory continuous reference

[T20-P1149]
Read Tab 20 before beginning any individual discipline rework.

Whenever implementing, modifying or reviewing an ability:

   1. Read its authoritative discipline specification.
   2. Inspect its existing gameplay and rendering implementation.
   3. Locate its corresponding Tab 20 blueprint.
   4. Identify applicable shared rendering components.
   5. Implement the required geometry.
   6. Implement its materials and shaders.
   7. Implement appropriate emissive rendering.
   8. Implement its complete animation lifecycle.
   9. Implement every authorized visual variant.
   10.Integrate its actual visual preview into the Veil Matrix.
   11.Inspect the rendered implementation.
   12.Complete its visual acceptance checklist.

Do not postpone VFX implementation until the final Tab 20 review.

Every discipline must leave development with its gameplay and visual implementation complete,
subject to explicitly documented verification limitations.

3. Global applicability
This specification applies to:

- Ordinary active techniques.
- Passive technique effects.
- Enhanced techniques.
- Awakened techniques.
- Alternate technique states.
- Ultimate techniques.
- Relic techniques.
- NPC techniques.
- Boss techniques.
- Summoned entities.
- Defensive manifestations.
- Movement techniques.
- Environmental effects.
- Ritual manifestations.
- Existing techniques outside the primary discipline reworks.

Audit every registered technique.

Do not limit implementation to techniques explicitly named in this document.

[T20-P1150]
4. Specification precedence
The individual discipline specifications remain authoritative for gameplay.

Tab 20 is authoritative for technique visual construction.

Tab 19 is authoritative for player transformation construction.

Tab 18 is authoritative for NPC appearance, animation and approved NPC gameplay.

The Master Integration specification remains authoritative for global conflicts.

Do not change gameplay radius, reach, damage, startup, duration, projectile count or other
mechanics merely to accommodate a visual design.

Where a blueprint contains proposed visual proportions or mesh budgets, adapt them to the
authoritative gameplay dimensions.

5. Final Tab 20 review
After completing Tab 19, perform a comprehensive technique visual review.

The final review is intended to identify:

- Incomplete visual implementations.
- Missing emissive materials.
- Incorrect bloom.
- Missing internal depth.
- Inconsistent visual quality.
- Incorrect ability geometry.
- Incorrect visual origins.
- Missing impact effects.
- Missing variants.
- Incorrect animation timing.
- Multiplayer synchronization problems.
- Rendering performance problems.

Do not rebuild effects that already satisfy the standard.

[T20-P1151]
PART II — DIVERGENT FIST TECHNICAL
FOUNDATION
6. Reference implementation audit
Inspect the actual source equivalents of:

- dev.maxmod.client.DivergentFistLayer
- dev.maxmod.client.PortalMaterials
- dev.maxmod.client.SpellVisuals
- dev.maxmod.client.SpellSurfaces
- dev.maxmod.client.SpellMaterials
- dev.maxmod.client.MagicClient
- assets/maxmod/shaders/core/portal_material.fsh
- assets/maxmod/shaders/core/portal_material.vsh

Verify the current source paths and implementations.

Do not assume historical class names remain unchanged.

Trace the complete pipeline from authoritative technique state to rendered geometry.

Inspect:

- Mesh generation.
- Vertex deformation.
- Material UV construction.
- Surface masks.
- Internal texture sampling.
- View-dependent parallax.
- Shader uniforms.
- Blend states.
- Depth states.
- Model attachment.
- First-person rendering.
- Third-person rendering.
- Detached supernatural geometry.
- Impact rendering.

Preserve the existing recognizable Divergent Fist appearance.

7. Procedural geometry benchmark

[T20-P1152]
The historical Divergent Fist implementation uses a circumferentially and longitudinally
subdivided animated shell.

The Fire specification identifies approximately:

- 28 circumferential subdivisions.
- 10 longitudinal subdivisions.
- Additional underside subdivisions.
- Independently constructed detached wisps.

Verify these values against the current source.

Use the architectural principles rather than copying identical subdivisions into every effect.

Construct each technique according to its actual shape.

8. Shader benchmark
Inspect the existing GLSL portal-material architecture.

The historical implementation includes multiple independently animated internal sampling layers
and derivative-based view-dependent UV displacement.

Inspect the current equivalents of:

- portalLayers()
- rayTravel()
- DIVERGENT_FIST
- ENERGY_FLOW
- FIRE_CURRENT
- FIRE_PLUME
- FUGA_FLAME
- RIFT_DEPTH

Reuse compatible shader infrastructure.

Extend it where necessary.

Do not create redundant rendering pipelines without justification.

9. Internal material depth
Applicable supernatural effects must contain apparent internal depth.

Use appropriate combinations of:

[T20-P1153]
- Multiple texture sampling layers.
- Independent sampling scales.
- Independent rotation.
- Independent animation velocities.
- Simulated depth offsets.
- View-dependent UV displacement.
- Surface masks.
- Internal density variation.
- Emissive currents.

Major energy surfaces should generally use three to five independently animated internal layers.

Simple effects may use fewer layers where their appearance remains convincing.

Do not confuse apparent parallax depth with actual volumetric ray marching or scene refraction.

10. Geometry and shader independence
A shader cannot replace the underlying shape of an ability.

A sphere must possess spherical geometry.

A crescent must possess curved crescent geometry.

A dragon manifestation must possess a recognizable articulated or spline-based dragon
silhouette.

A tornado must possess a three-dimensional rotating funnel.

The shader enhances the geometry.

It does not excuse inadequate geometry construction.

11. Independent animation channels
Separate:

- Geometry deformation.
- Internal material movement.
- Emissive intensity.
- Secondary geometry movement.
- Projectile movement.
- Impact animation.
- Dissipation.

[T20-P1154]
For example, a Fireball may rotate slowly while its internal combustion moves rapidly and its
outer flame tips deform independently.

Do not animate every layer using the same sine wave.

PART III — GLOW, EMISSIVITY AND
LIGHTING
12. Mandatory luminous rendering
Every technique that represents luminous supernatural energy must use an appropriate
emissive material.

A bright texture is not sufficient.

A technique intended to glow must remain visibly luminous:

- At night.
- Underground.
- Inside unlit structures.
- In dark dimensions.
- Against dark backgrounds.

Environmental darkness must not make concentrated supernatural energy appear dull.

13. Emissive classification
Assign every technique an emissive profile.

E0 — Non-emissive

Ordinary physical materials.

Examples:

- Natural stone.
- Ordinary mud.
- Physical debris.
- Nonmagical metal surfaces.

[T20-P1155]
These materials should respond naturally to environmental lighting.

E1 — Localized supernatural illumination

Small markings, seams or subtle currents.

Examples:

- Hierro markings.
- Blood appendage seams.
- Spiritual perception effects.
- Gravity debris highlights.

E2 — Standard luminous technique

Clearly glowing supernatural energy.

Examples:

- Fireball.
- Water Bullets highlights.
- Bala.
- Ki Blast.
- Lightning Bolt.
- Spiritual arrows.

E3 — High-energy technique

Strong concentrated energy with prominent emissive regions.

Examples:

- Cero.
- Chidori.
- Kamehameha.
- Gran Rey Cero.
- Raigo.
- Steam Beam pressure core where appropriate.

E4 — Exceptional energy manifestation

Large or highly concentrated supernatural energy.

Examples:

- Super Nova.

[T20-P1156]
- Hollow Purple.
- Atmospheric Collapse.
- Oceanic Collapse.
- Spirit Bomb.
- Final Explosion.
- Mugetsu's luminous boundaries.

Classification determines visual treatment, not gameplay strength.

14. Emissive masks
Use dedicated emissive masks or equivalent shader-controlled regions.

Separate:

- Physical material.
- Dark supernatural material.
- Internal luminous currents.
- Outer illumination.
- Concentrated energy core.

Do not render the entire effect at maximum brightness.

The shape and internal details must remain visible.

15. Emissive intensity targets
Where the rendering pipeline supports HDR values, use the following as initial relative intensity
targets:

                                             Relative emissive
                               Profile
                                                 intensity
                               E0        0
                               E1        0.2–0.7
                               E2        0.7–1.5
                               E3        1.5–3.0
                               E4        2.5–5.0

These are artistic starting values, not mandatory engine-specific constants.

Adapt them to the actual color space, framebuffer format, exposure and post-processing
pipeline.

If HDR is unavailable, use appropriate full-bright rendering and controlled glow geometry.

[T20-P1157]
Do not claim HDR rendering exists unless verified.

16. Bloom
Implement or reuse a controlled bloom system where supported.

Bloom should:

- Originate from genuinely bright regions.
- Extend softly beyond luminous geometry.
- Preserve the original silhouette.
- Respond to emissive intensity.
- Remain stable during movement.
- Avoid excessive screen coverage.

Do not implement bloom by simply enlarging an opaque colored texture.

Where framebuffer bloom is unavailable, use a restrained translucent outer glow as a fallback.

Clearly distinguish fallback glow from actual post-processing bloom.

17. Dynamic environmental illumination
Where technically supported, strongly luminous techniques should provide temporary
environmental illumination.

Potential examples:

- Fireball illuminating nearby cave surfaces.
- Cero illuminating the area around its beam.
- Chidori illuminating the casting arm and nearby terrain.
- Kamehameha illuminating its charging location.
- Spirit Bomb illuminating its surrounding area.

Use an appropriate client-side dynamic-lighting implementation or compatible existing
integration.

Do not place real light blocks throughout the world solely to simulate cosmetic lighting.

Do not create gameplay-affecting light changes unless explicitly authorized.

Dynamic lighting must not:

- Alter mob spawning.
- Change block states.

[T20-P1158]
- Cause excessive chunk rebuilds.
- Persist after the effect expires.
- Require one independent light source per particle.

18. Lighting fallback
If dynamic environmental lighting is unavailable:

- Preserve emissive geometry.
- Preserve internal energy animation.
- Preserve appropriate bloom or glow fallback.
- Preserve the technique's visual identity.

Document the missing capability.

Do not claim that nearby terrain is illuminated when only the technique itself is full-bright.

19. Dark energy
Dark supernatural effects require a combination of non-additive and luminous material
contributions.

Examples:

- Black Flame.
- Divergent Fist.
- Mugetsu.
- Dark Gravity effects.
- Selected Hollow manifestations.
- Hollow Purple.
- Susanoo spiritual interiors.

Use:

- Near-black or dark colored internal material.
- Animated intermediate currents.
- Selective emissive channels.
- Luminous boundaries.
- Restrained outer glow.

Do not make the entire effect brightly emissive.

Black Flame must remain visibly black.

Mugetsu must retain its dark silhouette.

[T20-P1159]
Gravity must communicate compression and depth rather than resemble a purple light source.

20. Glow quality requirements
A glowing effect fails visual acceptance if:

- It becomes dull in darkness.
- It is uniformly white.
- Bloom completely conceals its geometry.
- Its internal energy patterns disappear.
- It resembles a flat luminous billboard.
- Its glow flickers incorrectly during camera movement.
- Its brightness changes unpredictably with environmental lighting.

21. Accessibility
Provide client controls for:

- Bloom intensity.
- Dynamic lighting.
- Emissive decorative intensity.
- Distortion.
- Screen effects.
- Flash intensity.
- Secondary particles.

Reduced visual settings must preserve important technique silhouettes and gameplay
indicators.

Avoid rapid high-contrast flashing.

PART IV — SHARED GEOMETRY LIBRARY
22. Shared procedural mesh components
Inspect existing geometry utilities and extend them as required.

Support:

- Spheres.

[T20-P1160]
- Deformed spheres.
- Ellipsoids.
- Cylindrical beams.
- Tapered beams.
- Curved ribbons.
- Crescent meshes.
- Spline tubes.
- Conical funnels.
- Rotating vortices.
- Expanding rings.
- Pressure shells.
- Defensive domes.
- Segmented appendages.
- Angular spiritual structures.
- Irregular debris.
- Geometric projectiles.
- Layered aura shells.

23. Recommended geometry budgets
Use these as initial close-range detail targets.

           Geometry                           Recommended construction
   Small energy sphere        12–20 radial, 8–12 vertical subdivisions
   Major energy sphere        24–48 radial, 16–24 vertical subdivisions
   Limb-attached energy shell 20–32 circumferential, 8–16 longitudinal subdivisions
   Ordinary beam              12–24 radial subdivisions
   Major beam                 24–40 radial subdivisions
   Crescent                   20–40 curved longitudinal segments
   Curved ribbon              12–32 longitudinal segments
   Tornado                    24–40 circumferential, 16–32 vertical subdivisions
   Ordinary spline appendage 6–12 radial subdivisions
   Large dragon
                                12–20 radial subdivisions with sufficient longitudinal segments
   manifestation
   Expanding ring               32–64 circumferential segments
   Major defensive dome         24–48 radial, 12–24 vertical subdivisions

Adjust according to profiling, effect size and simultaneous effect counts.

Do not maximize subdivisions indiscriminately.

24. Spherical projectiles

[T20-P1161]
Construct energy spheres using actual spherical or ellipsoidal geometry.

Recommended layers:

   1. Concentrated internal core.
   2. Animated intermediate shell.
   3. Irregular outer surface.
   4. Optional detached energy wisps.
   5. Optional movement trail.

The sphere must remain recognizable from every viewing angle.

25. Beam construction
A major beam should contain:

- Charging origin.
- Concentrated core.
- Cylindrical or tapered primary body.
- Animated intermediate shell.
- Secondary directional currents.
- Defined leading region.
- Dedicated termination or impact geometry.

Use actual three-dimensional beam geometry.

Avoid representing beams exclusively through crossed flat quads.

Animate internal material along the direction of travel.

Beam geometry must match authoritative range and width.

26. Crescent construction
Use curved surfaces with:

- Defined inner radius.
- Defined outer radius.
- Variable thickness.
- Tapered endpoints.
- Animated material flow.
- Optional secondary curved layers.

A slash should possess readable thickness and curvature from side angles.

[T20-P1162]
27. Vortex construction
Construct vortices from rotating curved surfaces or tapered shells.

Support:

- Vertical radius variation.
- Angular velocity.
- Directional internal movement.
- Independent spiral ribbons.
- Inward or outward energy flow.
- Tapered endpoints.

Do not use a stack of flat rotating circles as the complete tornado.

28. Spline-based manifestations
Use stable spline geometry for:

- Water Tentacles.
- Blood Tendrils.
- Centipede appendages.
- Kirin.
- Dragon Fist.
- Spiritual serpents.
- Flowing supernatural tails.

Generate stable orientation frames along the centerline.

Prevent:

- Sudden twisting.
- Inverted faces.
- Disconnected segments.
- Unstable cross-sections.
- Incorrect attachment origins.

29. Impact geometry
Every significant offensive technique must possess an appropriate impact presentation.

Potential components:

- Compressed impact core.

[T20-P1163]
- Expanding pressure rings.
- Directional energy strands.
- Fragmenting supernatural surfaces.
- Short-lived residual fields.
- Dissipating material shells.

Match the originating technique's material identity.

Do not use the same generic explosion for every discipline.

30. Defensive geometry
Defensive techniques must communicate their actual protected region.

Use appropriate:

- Curved walls.
- Domes.
- Limb armor.
- Directional shields.
- Rotating protective surfaces.

When the defense successfully intercepts an attack, render a localized response.

Do not display successful interception effects when no interception occurred.

31. Movement trails
Movement techniques should use geometry representing actual displacement.

Examples:

- Tapered ribbons.
- Compressed energy streaks.
- Short-lived afterimages.
- Geometric platforms.
- Directional pressure surfaces.

Do not create permanent trails.

Do not use decorative trails as additional gameplay collision.

[T20-P1164]
PART V — TECHNIQUE ANIMATION
ARCHITECTURE
32. Complete visual lifecycle
Each technique must define applicable phases:

   1. Anticipation.
   2. Charging.
   3. Formation.
   4. Release.
   5. Travel.
   6. Sustained activity.
   7. Impact.
   8. Dissipation.
   9. Cleanup.

Not every technique requires every phase.

Instant techniques must remain instant.

Do not add unapproved gameplay startup.

33. Charging
Charging effects should communicate energy accumulation.

Use:

- Contracting geometry.
- Inward-moving currents.
- Increasing material density.
- Controlled emissive growth.
- Appropriate casting poses.
- Secondary energy convergence.

Avoid simply scaling a finished projectile from zero to full size.

34. Release
Release animation should establish:

[T20-P1165]
- Correct technique origin.
- Correct direction.
- Appropriate initial shape.
- Visual transition from charge to active effect.
- Short-lived recoil or pressure response where appropriate.

35. Travel
Moving effects must interpolate smoothly.

Synchronize authoritative movement parameters.

Use partial-tick interpolation.

Do not reconstruct projectiles at visibly discontinuous positions.

36. Sustained effects
Sustained techniques should possess continuous internal animation.

Do not restart the effect's complete animation every tick.

Use authoritative start time and duration.

37. Dissipation
Choose discipline-specific dissipation behavior.

Examples:

- Fire burns into tapered wisps.
- Water breaks into flowing droplets.
- Wind unravels into thin pressure currents.
- Lightning branches collapse.
- Spiritual geometry separates into luminous fragments.
- Ki contracts and disperses.
- Gravity rings collapse inward.

Avoid abruptly removing major effects without an appropriate transition unless immediate
cleanup is required.

38. Gameplay timing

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

[T20-P1172]
49. Shared Wind material
Palette:

- Atmospheric white: #F0FFFF
- Silver: #B9D0D7
- Cyan: #91DCE8
- Mint: #A8EBD6

Wind should appear translucent, curved and directional.

Use internal pressure patterns rather than bright solid energy.

Most Wind effects use E1 or restrained E2.

50. Air Gust
Construct a curved directional pressure front.

Use:

- Wide curved ribbon or shell.
- Thin white internal currents.
- Tapered boundaries.
- Short outward expansion.
- Secondary airflow strands.

Awakened:

- Construct the approved expanded pressure wall.

Momentum:

- Interpolate visual dimensions according to resolved Momentum.

51. Updraft
Construct a vertical atmospheric column.

Use:

- Rising spiral ribbons.
- Curved cylindrical pressure surfaces.
- Upward-moving material coordinates.
- Thin expanding rings near the base.

[T20-P1173]
Awakened:

- Apply the approved larger column geometry.

52. Air Fist
Construct a concentrated hand-centered pressure shell.

Use:

- Curved airflow around the forearm.
- Compressed palm or fist region.
- Directional release surface.
- Expanding impact ring.

Awakened:

- Display the approved stronger pressure pulse.

53. Vortex
Construct a three-dimensional inward-moving atmospheric vortex.

Use:

- Rotating curved surfaces.
- Multiple spiral paths.
- Darker or denser central region.
- Inward directional material movement.

Awakened:

- Apply the approved dimensions.
- Add the authorized expiration pulse.

54. Wind Barrier
Construct a curved protective pressure surface.

Use:

- Thin translucent shell.
- Moving atmospheric currents.
- Visible edge definition.

[T20-P1174]
- Localized interception deformation.

Awakened:

- Construct the approved spherical barrier.

55. Wind Walk
Use:

- Thin atmospheric platforms or foot-centered pressure surfaces.
- Short-lived directional ribbons.
- Subtle pressure rings at actual movement events.

Awakened:

- Follow the approved sky-running behavior.

Do not render decorative platforms as physical blocks unless gameplay requires them.

56. Tornado
Construct a tapered rotating funnel.

Use:

- Three-dimensional curved shell.
- Multiple independent spiral ribbons.
- Variable cross-sectional radius.
- Upward internal movement.
- Subtle atmospheric debris.

The funnel must possess visible depth.

Awakened:

- Apply the approved larger tornado geometry.

57. Tri Tornado
Reuse the Tornado renderer.

Maintain independent:

- Rotation.

[T20-P1175]
- Position.
- Material phase.
- Animation state.

Render the actual approved tornado count.

Do not merge separate tornadoes into one large generic effect.

58. Mega Tornado
Construct a substantially larger atmospheric funnel.

Use:

- Multiple nested curved shells.
- Independent large spiral ribbons.
- Denser internal pressure patterns.
- Broad rotating outer currents.

Apply the actual resolved geometry multipliers.

Awakened Mega Disaster must communicate its exceptional scale without unnecessarily
increasing shader work on distant surfaces.

59. Soundwave
Construct an expanding pressure front.

Use:

- Curved translucent shell.
- Concentric internal pressure patterns.
- Brief controlled distortion.
- Tapered boundaries.

Awakened:

- Construct the approved spherical expansion and delayed secondary pulse.

60. Atmospheric Collapse
Emissive profile: restrained E3.

Convergence:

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

[T20-P1195]
Use:

- Brief concentrated dark energy.
- Irregular crimson luminous branches.
- Distinct impact compression.
- Short outward energy strands.

Emissive profile: E3 for localized currents.

Avoid excessive full-screen flashing.

Do not restore Black Flash as an independent active technique.

117. Boogie Woogie
Use:

- Brief geometric or curved spatial separation.
- Localized cursed-energy currents.
- Short afterimages at actual affected positions.

Do not display successful swapping when gameplay validation fails.

118. Reverse Cursed Technique
Use restrained restorative supernatural currents.

Palette should distinguish healing from ordinary offensive cursed energy.

Use:

- Pale luminous internal currents.
- Localized body-attached geometry.
- Short-lived restorative animation.

119. Infinity
Construct a subtle spatial defensive surface.

Use:

- Transparent curved geometry.
- Layered internal distortion.
- Localized interception ripples.

[T20-P1196]
- Controlled apparent depth.

Do not render an opaque permanent sphere around the player.

120. Blue
Emissive profile: E3.

Construct a concentrated blue spatial sphere.

Use:

- Dense internal core.
- Multiple rotating depth layers.
- Inward-moving curved currents.
- Subtle surrounding spatial distortion.

The visual movement should communicate attraction.

121. Red
Emissive profile: E3.

Construct a concentrated crimson spatial formation.

Use:

- Bright red internal core.
- Expanding curved currents.
- Defined outward pressure surfaces.
- Dedicated impact.

Distinguish its outward visual motion from Blue's inward movement.

122. Hollow Purple
Emissive profile: E4.

Construct a large violet supernatural projectile.

Use:

- Dark internal mass.
- Multiple independently rotating parallax layers.

[T20-P1197]
- Bright violet internal currents.
- Irregular outer geometry.
- Luminous lavender boundaries.
- Controlled distortion.

The projectile must follow its actual forward travel behavior.

Do not add tracking through visual implementation.

123. Cleave
Construct short, sharply defined supernatural slash surfaces.

Use:

- Thin curved geometry.
- Restrained dark internal material.
- Bright brief edges.
- Appropriate target-relative placement.

Match the actual authoritative effect.

124. Dismantle
Construct directional supernatural slash geometry.

Use:

- Tapered curved surfaces.
- Short residual trails.
- Controlled emissive boundaries.

Maintain visual distinction from Cleave.

125. Fuga
Emissive profile: E4.

Use the existing Fuga flame material architecture where appropriate.

Construct:

- Concentrated supernatural combustion.
- Defined charging geometry.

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

[T20-P1203]
- Animated internal spiritual material.
- Directional energy movement.
- Dedicated impact geometry.

Shikai and Bankai variants must preserve their approved visual identities. Dangai adds a distinct denser black crescent with silver-white structural currents, irregular layered material depth and the approved +50% eligible geometry modifier applied once. Retain curved thickness, tapered endpoints, animated weapon origin and resolved impact; do not replace it with Mugetsu.

The technique must originate from the actual animated spiritual weapon.

142. Mugetsu — Final Getsuga Tenshō (T11-AM01)
Emissive profile: E2–E3 structural currents; E4 selected brief peak boundaries only, never the complete dark surface.

Construct a thick, sweeping three-dimensional curved body of dark spiritual material matching authoritative range/collision. Variable cross-section, irregular leading boundaries, tapered trailing regions, independently animated shells and edge geometry. Close-LOD target 48–96 longitudinal × 20–40 cross-sectional subdivisions; major curved/spline structural ribbons 20–40 longitudinal. Cache topology and profile simultaneous effects.

Five independently identifiable contributions: (A) near-black nonadditive foundation, (B) animated internal spiritual patterns, (C) gray/silver structural currents, (D) narrow emissive boundaries, (E) irregular peripheral material and secondary deformation. Additional detached dark wisps/fragments and expanding pressure geometry. Palette #030307, #0C0C14, #1C1C29, #555563, #B1B1C2, #E5E5F0. Preserve black silhouette even with bloom enabled.

Use camera-responsive parallax and independent internal layer offsets, scales, movement and rotation. Actual geometry remains separate from apparent material depth. Real supported emissivity/bloom/dynamic illumination only; controlled fullbright/glow fallback otherwise; no temporary light blocks. Local screen distortion only where verified and configurable.

Use Tab 19 Dangai-to-Mugetsu transformation: identical manual and timeout sequence, sword absorption, head ribbons, body wraps, procedural arm shells and release pose. Align concentration, emergence, release, travel/expansion, resolved impact, secondary separation and dissipation with one authoritative release transaction. Visual geometry never independently authorizes damage or changes existing range/collision/destruction.

No flat black plane, billboard, generic particle cloud, or enlarged ordinary Getsuga. First successful final release alone initiates sealing. After restoration, remove only owned VFX/modifiers and restore normal authorized appearance, without new sealing or penalty. Life availability is server-authoritative.

143. Soul Reaper releases
Shikai, Bankai and Hollowfication follow Tab 19. Dangai and Mugetsu follow T11-AM01 and Tab 19; Dangai Zanpakutō melee uses animation-aligned dark curved trails with narrow silver-white currents and brief irregular ribbons. Originate from actual morphed held sword; no duplicate damage events.

Audit every remaining registered foundational Soul Reaper technique.

Preserve existing gameplay and apply equivalent visual standards.

Do not introduce Fullbring-enhanced Zanpakutō or later TYBW releases.

PART XV — FULLBRING TECHNIQUES
144. Shared Fullbring material

[T20-P1204]
Palette:

- Deep emerald: #205C4A
- Spiritual green: #48BE94
- Mint: #A0F1CF
- Pale highlight: #E1FFF1

Use object-centered spiritual geometry.

145. Bringer Light
Construct:

- Localized spiritual illumination at the movement origin.
- Short emerald directional trails.
- Appropriate ground or object interaction feedback.

Do not create permanent glowing footprints.

146. Crescent Fang
Construct a defined curved spiritual crescent.

Use:

- Dark emerald internal surface.
- Moving mint currents.
- Tapered boundaries.
- Appropriate weapon attachment.

Preserve the approved ordinary technique.

Do not restore its removed counterattack.

147. Cross Fang
Construct the approved intersecting spiritual slash geometry.

Use:

- Independent curved surfaces.
- Correct intersection.
- Layered emerald material.
- Dedicated combined impact.

[T20-P1205]
Do not create additional damage from decorative overlapping geometry.

148. Fullbring Mantle and Blade
Follow Tab 19.

Do not restore Badge Guard.

Do not introduce permanent Fullbring-related upgrades to restored Soul Reaper weapons.

PART XVI — QUINCY TECHNIQUES
149. Shared Quincy material
Palette:

- Spiritual navy: #24466F
- Quincy blue: #4A91D5
- Cyan: #82DFFF
- Pale blue: #BCEEFF
- Core white: #F3FFFF

Quincy effects should emphasize precise geometric construction.

Use:

- Angular spiritual geometry.
- Defined translucent surfaces.
- Geometric internal patterns.
- Luminous structural edges.
- Controlled independent animation.

150. Heilig Bogen
Emissive profile: E3.

Construct an actual three-dimensional spiritual bow.

Use:

[T20-P1206]
- Defined curved or angular limbs.
- Spiritual grip.
- Luminous internal channels.
- Animated spiritual string.
- Concentrated arrow formation.

The bow must follow actual hand placement and draw animation.

Projectiles must possess defined spiritual arrow geometry.

Vollständig:

- Apply the approved larger bow.
- Render the actual five-arrow configuration.

151. Arrow Rain
Construct an overhead geometric spiritual formation.

Use:

- Rotating geometric rings.
- Defined arrow formation points.
- Luminous internal patterns.
- Independently rendered spiritual projectiles.

Vollständig:

- Apply the approved larger continuous formation.

Bound visual projectile counts according to actual gameplay and performance requirements.

152. Hirenkyaku
Construct:

- Short blue-white geometric surfaces beneath movement.
- Compressed spiritual trails.
- Brief destination formation.

Reuse compatible Flash Step movement infrastructure without copying its artistic identity.

153. Blut Vene

[T20-P1207]
Use:

- Branching spiritual markings attached to animated body parts.
- Thin translucent defensive surfaces.
- Localized successful interception effects.

Vollständig:

- Render the approved enhanced protective shell.

154. Blut Arterie
Use:

- Concentrated spiritual currents around the casting arms.
- Directional energy flow toward the bow.
- Appropriate empowered-release feedback.

Display enhancement only when the actual empowered state applies.

155. Ransōtengai
Construct thin spiritual threads connected to appropriate animated joints.

Use:

- Pale luminous lines.
- Controlled joint-relative movement.
- Restrained internal energy pulses.

Display qualifying movement support without implying immunity to Gravity or Temporal effects.

156. Antithesis
Construct two corresponding spiritual formations.

Use:

- Opposing geometric circles.
- Moving internal patterns.
- Short connecting spiritual currents.
- Distinct reversal animation.

Only display successful reversal after authoritative validation.

[T20-P1208]
157. Vollständig
Follow Tab 19.

All enhanced Quincy techniques must use their actual approved geometry and gameplay
variants.

158. Bankai Medallions
Follow the corresponding Tab 18 and Tab 19 manifestations.

Senbonzakura Kageyoshi must preserve its existing approved VFX.

Hihiō Zabimaru must use articulated skeletal serpent geometry.

Jakuhō Raikōben must retain its fictional golden spiritual manifestation and dedicated
supernatural release effects.

Daiguren Hyōrinmaru must use actual crystalline geometry, ice dragon construction and
approved frost effects.

Do not apply ordinary Vollständig enhancement to medallion techniques.

PART XVII — KI TECHNIQUES
159. Shared Ki material
Ordinary Ki must possess a concentrated luminous core and animated internal energy.

Use:

- Bright core geometry.
- Independently moving intermediate shells.
- Tapered outer energy surfaces.
- Directional charging currents.
- Restrained secondary wisps.
- Appropriate bloom.

Form palettes:

- Ordinary: approved existing technique colors.

[T20-P1209]
- Super Saiyan: gold and white.
- Legendary Super Saiyan: green-gold and pale lime.
- Ultra Instinct: silver and pale blue.

Do not indiscriminately recolor techniques whose established identity requires a specific color.

160. Ki Blast
Emissive profile: E2.

Construct a compact energy sphere.

Use:

- Concentrated luminous core.
- Animated intermediate shell.
- Tapered travel trail.
- Dedicated compact impact.

Forms:

- Render the actual approved projectile counts.
- Apply the corresponding size and material profiles.

161. Ki Flight
Construct:

- Movement-responsive body-adjacent energy.
- Directional flight trails.
- Brief acceleration pressure rings.
- Appropriate form-specific aura response.

Do not grant flight through the renderer.

162. Solar Flare
Emissive profile: E3.

Construct a brief expanding luminous formation.

Use:

- Defined radial energy surfaces.

[T20-P1210]
- Controlled bloom.
- Short-lived outward illumination.

Respect reduced-flashing settings.

Do not use unnecessary repeated full-screen flashes.

163. Quick Kamehameha
Emissive profile: E3.

Construct a compact concentrated beam.

Charging:

- Hand-centered blue-white energy sphere.
- Inward-moving currents.
- Short material buildup.

Release:

- Defined cylindrical beam.
- Bright white-blue core.
- Blue intermediate shell.
- Directional energy flow.
- Dedicated leading and impact geometry.

Preserve the shorter approved charging behavior.

164. Quick Destructo Disc
Emissive profile: E3.

Construct an actual thin circular energy disc.

Use:

- Defined thickness.
- Bright central surface.
- Rotating internal patterns.
- Tapered luminous outer edge.
- Directional travel trail.

The disc must remain visible from oblique angles.

[T20-P1211]
165. Special Beam Cannon
Emissive profile: E3.

Construct:

- Concentrated narrow energy core.
- Independently rotating helical outer energy.
- Defined charging origin.
- Dedicated impact geometry.

Do not use an ordinary straight beam without its characteristic spiral construction.

166. Full Kamehameha
Emissive profile: E4.

Palette:

- Deep blue: #1D5EC5
- Energy blue: #479EFF
- Cyan: #90E6FF
- Core white: #F2FCFF

Charging:

- Concentrated sphere between the actual animated hands.
- Inward curved energy streams.
- Increasing internal material density.
- Appropriate form aura compression.

Beam:

- Bright cylindrical core.
- Independently animated intermediate shell.
- Wider translucent outer surface.
- Curved spiral or directional currents.
- Defined leading region.
- Appropriate bloom.

Impact:

- Expanding spherical energy formation.
- Curved pressure rings.
- Directional energy fragments.

[T20-P1212]
- Dedicated dissipation.

Apply the actual form-specific size, charging and material variants.

167. Full Destructo Disc
Emissive profile: E3–E4.

Construct a larger refined disc.

Use:

- Layered circular surfaces.
- Defined rotating edge.
- Internal geometric energy patterns.
- Controlled thickness.
- Appropriate movement trail.

Render approved multiple-disc variants independently.

168. Instant Transmission
Construct:

- Brief spatial compression around the player.
- Thin supernatural streaks.
- Short origin afterimage.
- Destination reconstruction.

Follow actual teleport success and destination.

Do not add an unapproved movement path between the two locations.

169. Dragon Fist
Emissive profile: E4.

Construct a recognizable golden spiritual dragon.

Use:

- Curved spline-based body.
- Defined dragon head.
- Tapered tail.

[T20-P1213]
- Layered supernatural scales or equivalent surface patterns.
- Moving internal golden energy.
- Independently animated peripheral currents.

The dragon must follow the authoritative technique trajectory.

Do not substitute a large golden beam.

170. Spirit Bomb
Emissive profile: E4.

Construct a large concentrated spiritual sphere.

Charging:

- Multiple inward-moving energy streams.
- Growing spherical geometry.
- Independently rotating internal layers.
- Increasing luminous core.

Active sphere:

- Bright internal core.
- Blue-white intermediate layers.
- Irregular outer energy surfaces.
- Controlled bloom.

Impact:

- Large expanding spiritual pressure shell.
- Dedicated secondary energy surfaces.
- Gradual dissipation.

Use bounded decorative geometry for large versions.

171. Final Explosion
Emissive profile: E4.

Construct a player-centered expanding energy manifestation.

Use:

- Concentrated initial energy.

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

[T20-P1218]
Use:

- Forward-moving temporal currents.
- Brief directional afterimages.
- Thin accelerating ring patterns.

Do not imply movement changes beyond actual gameplay.

185. Aging
Use stylized supernatural temporal deterioration.

Construct:

- Localized desaturated energy surfaces.
- Moving temporal markings.
- Restrained fragment-like visual dissipation.

Avoid graphic physical deterioration.

186. Time Stop
Use:

- Defined temporal boundary.
- Concentric suspended rings.
- Controlled internal material movement.
- Restrained visual contrast between affected and unaffected regions.

Do not globally freeze unrelated client animation unless the existing technique requires it.

187. The World
Preserve its existing established visual identity.

Improve applicable:

- Temporal geometry.
- Spatial boundaries.
- Internal material depth.
- Activation and expiration effects.
- Readable affected region.

[T20-P1219]
Do not add a new awakening or spiritual manifestation not present in the authoritative
specification.

PART XX — SHARINGAN TECHNIQUES
188. Shared spatial material
Use:

- Dark internal material.
- Crimson or violet accents according to the actual technique.
- View-dependent parallax.
- Curved spatial geometry.
- Controlled distortion.

189. Spatial Rift Pin
Construct a localized spatial formation.

Use:

- Defined curved rift boundaries.
- Dark internal depth.
- Moving spatial patterns.
- Appropriate restraint feedback.

Preserve actual affected targets and duration.

190. Intangibility
Use:

- Controlled body transparency.
- Localized spatial displacement.
- Subtle internal distortion.
- Brief edge effects.

Follow Tab 19.

Do not obscure the player completely unless authorized.

[T20-P1220]
191. Phase Drop
Construct:

- Localized spatial opening.
- Curved dark boundary.
- Brief directional distortion.
- Appropriate disappearance and reappearance.

Match authoritative movement and position.

192. Kamui
Construct a three-dimensional spatial vortex.

Use:

- Curved inward-moving surfaces.
- Dark internal depth.
- Multiple rotating parallax layers.
- Distorted outer boundaries.
- Restrained crimson or violet illumination.

Do not represent Kamui as a flat spinning texture.

Render only the actual authorized portal or spatial interaction.

193. Susanoo
Follow the complete Tab 19 manifestation blueprints.

Every stage-specific attack must originate from the correct articulated manifestation component.

Use:

- Actual spiritual weapon geometry.
- Independent manifestation limb animation.
- Layered spiritual materials.
- Localized impact geometry.
- Appropriate luminous structural channels.

Do not render attacks from the ordinary player hand when the authoritative origin belongs to the
manifestation.

[T20-P1221]
PART XXI — REMAINING DISCIPLINES
194. Complete registry coverage
Audit all remaining disciplines and techniques, including:

- Vampire.
- Hamon.
- Shadow.
- Spatial.
- General Magic.
- Any additional registered discipline.

Preserve their existing gameplay.

Do not invent new progression requirements, abilities or transformations.

Create individual visual blueprints for every remaining registered technique.

195. Vampire material guidance
Use:

- Dark supernatural materials.
- Restrained crimson internal currents.
- Appropriate physical or spiritual geometry.
- Localized emissive regions.

Preserve the actual technique identity.

196. Hamon material guidance
Use:

- Golden luminous currents.
- Thin branching energy paths.
- Localized body-attached effects.
- Defined ripple-like surfaces.

Applicable Hamon energy should genuinely glow.

197. Shadow material guidance

[T20-P1222]
Use:

- Near-black internal surfaces.
- Dark translucent layers.
- Restrained violet or approved edge highlights.
- Controlled apparent depth.

Do not render Shadow as uniformly bright purple energy.

198. Spatial material guidance
Use:

- Curved portal geometry.
- Multiple internal depth layers.
- View-dependent parallax.
- Controlled spatial distortion.
- Defined portal boundaries.

Preserve existing spatial behavior.

199. General Magic material guidance
Select materials according to each technique's actual purpose.

For example:

- Waylight requires genuine luminous rendering.
- Detection techniques require restrained readable geometry.
- Movement techniques require directional trails.
- Defensive techniques require clear protected boundaries.

Do not force every General Magic technique into a single generic material.

PART XXII — VARIANTS AND MASTERY
200. Shared technique identity
Ordinary and enhanced variants must retain their shared technique identity.

[T20-P1223]
Do not create duplicate registered abilities solely to represent visual variants.

Use a resolved visual profile containing:

- Technique identifier.
- Active transformation.
- Alternate state.
- Enhancement state.
- Mastery-related visual parameters.
- Authoritative geometry.
- Material profile.
- Animation profile.

201. Variant construction
A variant may change:

- Geometry dimensions.
- Projectile count.
- Material density.
- Internal layer movement.
- Color profile.
- Secondary geometry.
- Charging appearance.
- Impact appearance.

Only reflect changes authorized by gameplay or explicitly cosmetic visual refinement.

202. Mastery
Do not automatically make every mastery rank larger or brighter.

Only display mastery-related geometry changes where defined.

Where mastery affects gameplay without changing appearance, preserve the same visual
identity.

203. Resource-responsive visuals
Where gameplay defines resource-dependent technique geometry, render the resolved result.

Examples:

- Fire Heat penalties.

[T20-P1224]
- Wind Momentum scaling.
- Lightning Static Charge enhancement.
- Alternate transformation profiles.

Do not calculate independent client-side gameplay multipliers.

204. Cast snapshots
Snapshot resolved visual parameters at authoritative activation.

Existing projectiles and sustained effects must not unexpectedly change appearance because
the caster later switches form.

Follow the discipline's actual snapshot and state-transition rules.

PART XXIII — NPC AND ENTITY VFX
205. Shared player and NPC effects
NPCs using the same supernatural technique should reuse compatible player technique
geometry and materials.

For example:

- A Hollow NPC's Cero should use the shared Cero material.
- A Ki NPC's beam should use the shared Ki beam architecture.
- A Quincy NPC's spiritual arrows should use the shared Quincy material.
- A Fire NPC's combustion should use the shared Fire material.

Use NPC-specific dimensions and timing where authorized.

206. NPC attachment points
Attach techniques to actual animated NPC components.

Examples:

- Mouth.
- Hands.
- Horns.

[T20-P1225]
- Weapons.
- Chest cores.
- Appendages.
- Spiritual manifestations.

Do not assume every NPC uses ordinary player hand coordinates.

207. Boss telegraphs
Boss effects should communicate their actual upcoming gameplay behavior.

Use:

- Charging geometry.
- Defined affected-region indicators.
- Directional material buildup.
- Distinct technique animations.

Do not conceal important gameplay telegraphs beneath excessive decorative effects.

208. Boss transformations
Use Tab 18 for the actual NPC model.

Use Tab 19 where compatible transformation assets are shared.

Use Tab 20 for technique geometry and materials.

PART XXIV — VEIL MATRIX INTEGRATION
209. Technique previews
Every applicable technique must have an actual rendered preview.

Do not use a static icon as the complete technique demonstration.

210. Preview capabilities
Support applicable:

[T20-P1226]
- Charging animation.
- Release.
- Projectile travel.
- Impact.
- Sustained effects.
- Dissipation.
- Ordinary variant.
- Enhanced variant.
- Awakened variant.
- Alternate material profile.

211. Preview isolation
Technique previews must not:

- Consume resources.
- Activate real gameplay.
- Damage entities.
- Modify terrain.
- Award mastery.
- Trigger cooldowns.
- Unlock techniques.

Use an isolated client-side preview context.

212. Material preview
The preview must use the actual implemented geometry and material.

Do not show an attractive concept animation that differs substantially from gameplay.

Provide an appropriate preview background so luminous and dark materials remain visible.

PART XXV — RENDERING
ARCHITECTURE AND PERFORMANCE
213. Shared visual definition

[T20-P1227]
Create or extend a reusable technique visual definition.

Potential fields:

- Technique ID.
- Geometry profile.
- Material profile.
- Emissive profile.
- Bloom profile.
- Dynamic-light profile.
- Animation profile.
- Attachment definition.
- Impact profile.
- Dissipation profile.
- Variant definitions.
- Render bounds.
- Detail settings.
- Preview configuration.

Adapt to the existing codebase.

214. Server authority
Synchronize gameplay-relevant visual parameters.

Do not transmit individual vertices.

Do not allow visual controllers to determine damage or technique authorization.

215. Material batching
Batch compatible geometry by material and render state where practical.

Avoid unnecessary shader switches.

Avoid recompiling shaders for individual technique instances.

216. Mesh caching
Cache:

- Static spherical geometry.

[T20-P1228]
- Beam cross-sections.
- Crescent topology.
- Spiritual weapon geometry.
- Reusable ring geometry.
- Shared appendage topology.

Animate cached geometry through transforms or bounded dynamic updates.

217. Dynamic geometry
Use efficient updates for:

- Flame deformation.
- Lightning paths.
- Spline appendages.
- Tornado surfaces.
- Curved water geometry.
- Orbital formations.

Avoid unnecessary allocations every rendered frame.

218. Distance-based detail
Recommended initial thresholds:

Near: 0–16 blocks

- Full primary geometry.
- Complete internal material layers.
- Secondary geometry.
- Appropriate glow and distortion.

Medium: 16–48 blocks

- Complete silhouette.
- Reduced secondary geometry.
- Reduced internal sampling where necessary.
- Reduced decorative effects.

Far: beyond 48 blocks

- Preserve recognizable primary geometry.
- Simplify secondary animation.
- Reduce decorative particles.

[T20-P1229]
- Reduce nonessential lighting work.

Large techniques may require different thresholds.

Do not make distant beams or major manifestations disappear incorrectly.

219. Dynamic-light budgets
If supported, prioritize dynamic lighting according to:

- Distance from the camera.
- Emissive profile.
- Effect size.
- Gameplay relevance.
- Existing light-source count.

Use bounded light budgets.

Do not allocate separate lights for every projectile fragment or electrical branch.

220. Transparency and depth
Separate:

- Opaque geometry.
- Dark supernatural surfaces.
- Translucent geometry.
- Emissive geometry.
- Distortion passes.

Prevent:

- Incorrect depth intersections.
- Invisible internal layers.
- Excessive opacity.
- Flickering surfaces.
- Incorrect transparency ordering.

221. Compatibility
Provide appropriate fallbacks for:

- Unsupported shader features.
- External shader packs.

[T20-P1230]
- Missing framebuffer capabilities.
- Disabled bloom.
- Disabled dynamic lighting.
- Reduced visual settings.

Essential technique geometry must remain visible.

222. Cleanup
Remove all technique-owned visual state when appropriate.

Include:

- Mesh instances.
- Dynamic lights.
- Looping sounds.
- Post-processing.
- Trails.
- Residual effects.
- Animation state.

Do not clear unrelated effects.

PART XXVI — DEVELOPMENT
INSPECTOR
223. Technique visual inspector
Extend the shared development inspector from Tabs 18 and 19.

Allow selection of every registered technique.

224. Inspector controls
Support:

- Technique selection.
- Variant selection.
- Model rotation.

[T20-P1231]
- Camera zoom.
- Timeline scrubbing.
- Playback speed.
- Charging preview.
- Release preview.
- Impact preview.
- Dissipation preview.
- Geometry-only mode.
- Material-only mode.
- Emissive-mask mode.
- Bloom toggle.
- Dynamic-light toggle.
- Parallax toggle.
- Distortion toggle.
- Attachment visualization.
- Render bounds visualization.

225. Lighting test environments
Provide preview conditions representing:

- Bright daylight.
- Ordinary indoor lighting.
- Complete environmental darkness.
- Dark supernatural backgrounds.
- Bright backgrounds.

Verify that luminous techniques remain luminous without losing their internal detail.

226. Divergent Fist comparison
Allow the existing Divergent Fist effect to be previewed alongside other applicable supernatural
effects.

Compare:

- Geometry.
- Internal depth.
- Material animation.
- Silhouette.
- Emissive behavior.
- Attachment accuracy.
- Overall visual sophistication.

[T20-P1232]
Do not judge quality solely through brightness or particle count.

PART XXVII — MANDATORY PER-
TECHNIQUE VERIFICATION
227. Visual acceptance checklist
Every applicable technique must pass:

- Correct geometry.
- Correct material identity.
- Correct internal animation.
- Appropriate parallax.
- Appropriate emissive rendering.
- Appropriate glow.
- Correct visual origin.
- Correct animation timing.
- Correct impact behavior.
- Correct dissipation.
- Correct variants.
- Correct gameplay dimensions.
- Correct cleanup.
- Correct multiplayer synchronization.

Mark nonapplicable requirements explicitly rather than forcing unnecessary effects.

228. Glow verification
For every luminous technique:

   1. Inspect it in daylight.
   2. Inspect it in complete darkness.
   3. Disable bloom and inspect its emissive material.
   4. Enable bloom and inspect silhouette readability.
   5. Verify dynamic lighting if supported.
   6. Verify that light disappears when the effect ends.
   7. Test reduced visual settings.

A technique must not depend on bloom alone to appear luminous.

[T20-P1233]
229. Geometry verification
Inspect the technique with decorative particles disabled.

Verify that its intended shape remains recognizable.

If disabling particles makes the entire technique disappear, review whether its primary geometry
is inadequate.

230. Material verification
Inspect:

- Internal sampling layers.
- UV stability.
- View-dependent depth.
- Emissive regions.
- Dark material contribution.
- Transparency.
- Surface animation.

231. Variant verification
Test every authorized combination.

Examples:

- Ordinary Fireball.
- Black Fireball.
- Awakened Fireball.
- Awakened Black Fireball.
- Resource-reduced Fireball.
- Ordinary Lightning.
- Static Charge Lightning.
- Awakened Lightning.
- Combined enhanced Lightning.
- Ordinary Ki techniques.
- Super Saiyan variants.
- Legendary Super Saiyan variants.
- Ultra Instinct variants.

Do not assume one successful variant verifies every other variant.

[T20-P1234]
232. Actual rendered evidence
Produce actual implementation previews showing applicable:

- Charging.
- Release.
- Travel.
- Impact.
- Dissipation.
- Front view.
- Side view.
- Dark-environment appearance.
- Enhanced variants.

Do not substitute concept art.

Do not fabricate screenshots or claim verification that was not performed.

233. Technique coverage manifest
Maintain a complete development manifest containing one entry for every registered technique.

Record:

- Stable technique identifier.
- Discipline.
- Gameplay specification reference.
- Visual blueprint reference.
- Geometry implementation.
- Material implementation.
- Emissive classification.
- Bloom implementation.
- Dynamic-light support.
- Animation phases.
- Variant coverage.
- NPC reuse.
- Veil Matrix preview.
- Performance results.
- Known limitations.
- Verification status.

Automatically compare the manifest against the registered technique collection where practical.

Identify missing entries.

[T20-P1235]
234. Completion gate
A discipline is not complete merely because:

- Its abilities activate.
- Damage is correct.
- Progression functions.
- Textures exist.
- The renderer compiles.
- Particles appear.
- The Veil Matrix displays the ability.

Applicable visual requirements must also be satisfied.

Where the development environment cannot render Minecraft, distinguish:

- Implemented.
- Compiled.
- Functionally tested.
- Visually unverified.
- Visually verified.

Do not mark visually unverified effects as fully complete.

235. Regression testing
Whenever shared rendering infrastructure changes, retest:

- Divergent Fist.
- Existing portal effects.
- Previously completed disciplines.
- Existing transformation materials.
- NPC supernatural effects.
- First-person rendering.
- Third-person rendering.
- Multiplayer rendering.

Do not improve one discipline by degrading another.

PART XXVIII — FINAL REVIEW

[T20-P1236]
236. Complete technique audit
After the Tab 19 review, inspect every remaining technique in the registry.

Compare its actual implementation against:

- Its authoritative discipline specification.
- Its Tab 20 blueprint.
- The Divergent Fist rendering benchmark.
- Its emissive classification.
- Its approved variants.

Create individual supplemental blueprints for any registered techniques not explicitly named in
this document.

237. Final quality requirements
Every applicable supernatural technique should possess:

- Recognizable three-dimensional geometry.
- Discipline-specific materials.
- Appropriate internal depth.
- Independent material animation.
- Genuine luminous rendering where appropriate.
- Appropriate charging and release.
- Dedicated impact or termination.
- Correct visual attachment.
- Stable performance.

D-tier techniques must not look unfinished simply because they are low-tier.

Higher-tier techniques should distinguish themselves through scale, complexity, concentration
and animation rather than basic rendering quality.

238. Final objective
Veilbound must establish a consistent supernatural visual identity across its entire technique
collection.

Fire must look like combustion.

Water must look like moving liquid.

Wind must look like atmospheric pressure.

[T20-P1237]
Lightning must look electrically luminous.

Blood must possess recognizable organic spiritual construction.

Quincy must possess precise geometric spiritual energy.

Ki must possess concentrated luminous volume.

Gravity must communicate compression and orbital force.

Spatial and Temporal effects must communicate their distinct supernatural behavior.

Dark energy must remain dark while containing appropriate luminous currents.

Every applicable effect must meet the Divergent Fist technical quality standard.

Implement the required visual quality during each discipline rework.

Use the final Tab 20 review to verify and refine completed work, not to compensate for
knowingly incomplete initial implementations.

---

## T20-AM01 — Technique VFX review extension

- **T20-AM01-R0001:** Audit actual Divergent Fist renderer/shaders and verify reusable topology, material masks, view-dependent sampling, dark/emissive separation and animation before implementation. Record real paths and capabilities.
- **T20-AM01-R0002:** Verify Dangai Getsuga, Flash Step and melee variants as distinct actual geometry/material/animation profiles. Preserve normal variants and shared technique IDs.
- **T20-AM01-R0003:** Verify Final Getsuga Tenshō mesh thickness/curvature, independent five material contributions, parallax, silver-white emissions, dark silhouette, procedural secondary geometry and complete lifecycle at every mastery. Actual released effect must exceed the benchmark in scale without sacrificing material sophistication.
- **T20-AM01-R0004:** Compare actual rendered manual and automatic releases, first and restored use, first/third-person camera, day/night, reduced motion, LOD, concurrent effects, cleanup and synchronization. Verify no duplicate damage or unintended terrain interaction.
- **T20-AM01-R0005:** Include actual visual inspector/Matrix preview and recorded evidence; distinguish compiled, runtime-tested and visually verified. Phase 11 produces the complete assets; Phase 20 consolidates review. Use Tab 11 T11-AM01-R0006 and R0008 for detailed acceptance and delivery.


## T20-AM02 — Divine Ki and Rosé technique VFX profiles

Primary gameplay authority: [Tab 14 T14-AM01](14-ki.md); transformation geometry: [Tab 19 T19-AM02](19-transformation-standards.md). Produce all assets in Phase 14, verify again in Phase 20. Divine Guidance's future survival acquisition does not defer VFX. Preserve original profiles and T11-AM01. No new gameplay dimensions inferred from visual topology. The five casting profiles include Normal and four awakenings. Inspect actual Divergent Fist shaders and geometry; reuse verified architecture for independently animated meshes, UV masks, 3–5 internal layers on major surfaces, view-dependent parallax, nonadditive dark foundations and separately controlled emissions. Palette shared with Rosé form; distinguish each ability by geometry, behavior and lifecycle.

| Technique | Emissive profile | Main production geometry |
|---|---|---|
| Divine Ki | E1–E2 | Localized hand/torso currents on qualifying divine casts; no permanent full-body aura from passive |
| God Split Cut | E2–E3 | Hand-attached tapered blade, curved thick crescent and impact |
| Black Kamehameha | E3–E4 | Concentrated dark-rose charge sphere and directional layered beam |
| Divine Energy Scythe | E2–E3 | Articulated held curved blade and shaft, independent emissive channels |
| Divine Rift | E3–E4 | Irregular curved tear with recessed material and animated perimeter |
| Rosé ordinary Ki variants | Existing tier, localized rose accents | Preserve each of 12 original silhouettes and actual resolved cast parameters |

**Divine Ki passive:** brief thin current at actual arm/torso attachment when authorized divine cast occurs; no continuous unrelated glow, no visual state granting a passive. 12–20 subdivision ribbons, tapered width, E1 sustained where applicable, E2 pulse. Use actual cast ID and normalized timeline.

**God Split Cut:** real 3D hand blade with tapered tip and thickness, 20–32 longitudinal sections, 8–16 cross-sectional subdivisions where curved. Near-black plum foundation, rose intermediate layer, pink luminous edges and irregular secondary wisps. Startup draws current into hand; release follows actual animation and creates a 24–40-section curved crescent; impact compresses locally and disperses curved fragments; no cosmetic duplicate hit. Rosé version has distinct wider curved sweep per Tab 14 and faster internal motion, not simple uniform enlargement. Render actual first-person hand and third-person limb transforms.

**Black Kamehameha:** between actual animated hands a concentrated 24–40 radial × 16–24 vertical deformed sphere; inward moving ribbons, dark core with brighter rose/pale violet directional currents. Beam has physical thickness, 24–40 radial segments and sufficient longitudinal subdivision for deformation, nonadditive inner body, independently animated intermediate shell, bright narrow structural currents, outer secondary spiral and leading/impact surface. Three to five internal layers with view-dependent sampling. Rosé compresses core and increases rose spiral density while following authorized 1.4x radius. Use dedicated impact pressure geometry and dissipation; no independent damage from particles. Do not substitute recolored ordinary Kamehameha plane or uniform additive cylinder.

**Divine Energy Scythe:** dedicated supernatural model: long tapered shaft approximately 1.6–2.1 blocks and curved blade approximately 0.8–1.2 blocks across as visual starting dimensions, adapted to actual player grip and approved combat parameters. Shaft 8–12 radial sides with 6–10 longitudinal sections; blade 32–48 curved sections with varying thickness and taper, distinct inner/outer edge and modeled recessed regions. Dark plum physical-looking foundation, internal layered magenta currents, pale rose cutting-edge mask. 128/256 texture atlas with distinct shaft/blade/edge/material channels. Manifest over ~12–20 cosmetic ticks, assemble from hand outward; animate held idle, ordinary swings and alternate sweep following real hand/weapon transforms. Sweep uses thick curved procedural trail (24–48 sections), directional secondary ribbons, short resolved impact. Dismiss by edge contraction and inward flowing wisps. No permanent item or double melee, no scythe in incompatible forms. E2 ordinary, E3 peak. Preserve standard/slim and first/third-person behavior.

**Divine Rift:** signature irregular spatial-looking 3D rupture, not Gate or traversable portal. Build actual recessed curved rim and opposing irregular boundary meshes (48–96 longitudinal sections, 12–24 across the depth/width as justified), offset interior surfaces, narrow jagged branching edges, 4–8 detached tapered ribbons and brief pressure geometry. Near-black plum interior, animated deep violet/rose strata, pale rose structural currents. Use five independent apparent-depth material contributions: dark base, independently drifting deep pattern, moving intermediate currents, selective emissive boundary, irregular peripheral geometry. Camera-responsive parallax is apparent depth, not true scene refraction; use actual supported scene distortion only with accessibility controls and documented fallback. Startup grows from committed scythe sweep; opening deforms from thin line into rupture; active pulse matches actual authorized damage event and budget; fading indicates exhausted damaging state; edges close and wisps dissipate. Cosmetic lifetime cannot imply damage after first 4s or budget depletion. No teleport, block damage or hidden-target tracking from renderer. E3 currents, brief E4 edge peak, dark silhouette dominant.

**All ordinary Ki Rosé variants:** Ki Blast retains sphere and actual projectile count; Flight uses body-adjacent rose trails and acceleration rings; Solar Flare preserves brief radial luminous event and reduced flashing; Quick and Full Power Kamehameha retain beam identities with concentrated rose edge/charging accents; Quick and Full Destructo Disc retain thin rotating disc and actual count; Special Beam Cannon retains helical structure; Instant Transmission follows real departure/destination with rose compression; Dragon Fist preserves recognizable golden dragon with rose charging/secondary accents; Spirit Bomb preserves established sphere palette with rose gathering accents; Final Explosion retains spherical pressure surfaces with controlled rose currents. No new projectiles, teleport paths, extra damage or altered target mechanics from rendering. Audit actual twelve registered abilities and all eligible profile combinations; preserve original normal/SS/LSS/UI output.

**Shared verification:** use authoritative cast snapshots, owner, timestamps and seed; transmit parameters, not vertices; cache topology, use bounded LOD, preserve depth/occlusion and nonadditive dark material, independent geometry/material/emissive animation, true supported bloom/fullbright fallback, no temporary light blocks; reduced motion/flash settings preserve essential cues. Actual authored icons, textures, meshes, shader masks, production sounds and animation must be connected to actual gameplay renderers. Test day/night, multiple players, camera motion, reload, expiration, death, dimension change and incompatible form transition. Real Matrix previews and layer inspector required.

- **T20-AM02-R0001:** Audit actual Divergent Fist implementation and material/mesh reuse; verify five profiles of ordinary Ki.
- **T20-AM02-R0002:** Verify Divine Ki and God Split Cut model attachment, charging, release and impact.
- **T20-AM02-R0003:** Verify Black Kamehameha layered charge/beam/impact, normal and Rosé variants.
- **T20-AM02-R0004:** Verify scythe actual geometry, atlas, animated attachment, swing/sweep and cleanup.
- **T20-AM02-R0005:** Verify Rift geometry, five material contributions, parallax, lifecycle, bounded damage/cosmetic distinction, no unauthorized terrain or teleport effects.
- **T20-AM02-R0006:** Capture actual rendered evidence and performance/LOD, first/third person, standard/slim, accessibility, multiplayer and cleanup; record actual paths/IDs and limitations. Phase 14 production, Phase 20 review only.
