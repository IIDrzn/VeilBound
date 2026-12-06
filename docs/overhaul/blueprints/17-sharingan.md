# Phase 17 — applicable production blueprints

Exact source excerpts, layout compacted. Read only relevant sections. Neighboring boundary-page text is retained for continuity; it is not permission to implement another phase early. Individual phase gameplay and approved overrides govern. Consult the adjacent source pages if a blueprint crosses a boundary.

## Tab 18 — npc-entities

Source: `../../overhaul/18-npc-entities.md`. Pages 953–958, 1035–1040.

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

[T18-P0954]
- Ninja sandals.
- Forehead protector.
- Red Sharingan eyes.
- Independently animated clothing accessories.

Abilities

- Fireball.
- Chidori.
- Intangibility.
- Phase Drop.
- Kamui.

Passives

Shinobi Mobility

- Increased movement speed.
- Improved repositioning.

Ocular Awareness

- Bounded defensive reactions using actual Sharingan mechanics.

Combat behavior

Alternate Fireball, close-range Chidori and spatial repositioning.

Do not maintain permanent Intangibility.

Rewards

Preserve the guaranteed single Uchiha Eye drop.

56. Susanoo Ninja
Classification

First Sharingan evolution encounter.

Health

Suggested initial value: 300 HP.

[T18-P0955]
Appearance

Use:

- Dedicated advanced Rogue Ninja model.
- Distinct dark clothing variation.
- Active Sharingan eyes.
- Purple spiritual rib cage.
- Visible defensive impact effects.
- Layered translucent skeletal material.

Abilities

- Existing Sharingan techniques.
- Susanoo Stage I.
- Compatible spiritual melee attacks.

Passives

Susanoo Defense

- Use the actual Stage I defensive architecture with NPC-specific balancing.

Combat behavior

Use defensive rib cage manifestation to demonstrate Susanoo's capabilities.

Preserve openings between defensive actions.

Rewards

Unlock Susanoo Stage I.

Preserve encounter ownership and Kamui mastery reset consequences.

57. Fire Ninja
Classification

Second Sharingan evolution encounter.

Health

Suggested initial value: 400 HP.

[T18-P0956]
Appearance

Use:

- Dark clothing with crimson accents.
- Active Sharingan eyes.
- Red-orange spiritual rib cage.
- One large manifested skeletal arm.
- Animated internal flame-like spiritual currents.

The skeletal arm must be independently animated.

The manifestation must retain its spiritual skeletal identity rather than becoming an ordinary Fire
transformation.

Abilities

- Fireball.
- Fire Palm.
- Flame Blade.
- Existing Sharingan techniques.
- Susanoo Stage II.
- Manifested skeletal arm attacks.

Passives

Susanoo Reinforcement

- Actual Stage II defensive profile with NPC-specific balancing.

Fire Affinity

- Moderate ordinary Fire resistance.
- No automatic Black Flame access.

Combat behavior

Alternate Fire techniques with large skeletal arm attacks.

Rewards

Unlock Susanoo Stage II.

Preserve the specified failure consequences.

[T18-P0957]
58. Advanced Ninja — Lightning Ninja
Classification

Third Sharingan evolution encounter.

Health

Suggested initial value: 500 HP.

Appearance

Use:

- Dark clothing with pale-blue accents.
- Active Sharingan eyes.
- Blue-violet spiritual skeleton.
- Complete skeletal upper body.
- Two independently animated arms.
- Manifested skull.
- Glowing spiritual eyes.
- Subtle electrical currents surrounding the skeleton.

Abilities

- Lightning Bolt.
- Lightning Fist.
- Chidori.
- Existing Sharingan techniques.
- Susanoo Stage III.
- Manifested skeletal arm attacks.

Passives

Advanced Susanoo Defense

- Actual Stage III defensive architecture with NPC-specific balancing.

Electrical Affinity

- Moderate Lightning resistance.

Decorative electrical effects must not independently inflict damage.

Combat behavior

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

[T18-P1036]
- Dark trousers.
- Shin wraps.
- Sandals.
- Short waist sash.

Palette

- Hair: #1D2028
- Clothing: #262A35
- Wraps: #A8A9A5
- Metal: #87909A
- Sharingan red: #D72B43
- Eye black: #15141B

Animation

- Slightly crouched shinobi idle.
- Forward-leaning sprint.
- Fireball uses an appropriate casting pose.
- Chidori attaches to the animated hand.
- Kamui produces the established spatial distortion.
- Intangibility changes material opacity without replacing the model.

140. Susanoo Ninja
Dimensions

- Physical height: 2.05 blocks.
- Susanoo Stage I visual height: approximately 2.5 blocks.
- Texture: 128 × 128 plus manifestation materials.

Physical model

Use a dedicated Rogue Ninja variation.

Include:

- Longer dark hair.
- High-collared dark clothing.
- Violet waist sash.
- Individual facial texture.
- Active Sharingan eyes.

Susanoo Stage I geometry

[T18-P1037]
Construct:

- Curved spiritual spine.
- Five to seven pairs of translucent ribs.
- Open front-facing rib structure.
- Layered spiritual material.

Do not add:

- Skull.
- Arms.
- Legs.
- Complete armor.

Palette

- Physical clothing: #252330
- Spiritual inner violet: #4C287D
- Outer violet: #9862E2
- Edge lavender: #C7A6FF

Animation

Ribs remain attached to the physical caster's manifestation root.

Defensive impacts produce localized spiritual ripples.

The manifestation appears and disappears according to actual gameplay state.

141. Fire Ninja
Dimensions

- Physical height: 2.1 blocks.
- Susanoo Stage II visual height: approximately 4 blocks.
- Maximum manifestation width: approximately 3 blocks.

Physical geometry

Construct:

- Dark shinobi clothing.
- Crimson garment accents.
- Distinct spiked hairstyle.
- Individual facial texture.

[T18-P1038]
- Forearm wraps.
- Active Sharingan eyes.

Susanoo Stage II geometry

Construct:

- Spiritual spine.
- Enlarged rib cage.
- One manifested shoulder.
- One upper-arm bone.
- Paired forearm bones.
- Large articulated skeletal hand.
- Segmented fingers.

Do not add a complete skull or second arm.

Palette

- Clothing: #282329
- Crimson fabric: #743039
- Spiritual dark red: #702B35
- Spiritual orange: #F0753B
- Edge highlight: #FFB36C

Animation

The manifested arm must possess independent:

- Shoulder rotation.
- Elbow rotation.
- Wrist rotation.
- Finger movement.

The skeletal arm should not merely mirror the player's physical arm.

Use the existing Susanoo attack state to control manifestation movement.

Fire effects remain separate from the underlying skeletal material.

142. Advanced Ninja — Lightning Ninja
Dimensions

- Physical height: 2.15 blocks.

[T18-P1039]
- Susanoo Stage III visual height: approximately 6 blocks.
- Maximum manifestation width: approximately 4 blocks.

Physical geometry

Construct:

- Dark shinobi clothing.
- Pale-blue garment accents.
- Distinct angular hairstyle.
- Individual face texture.
- Active Sharingan eyes.

Susanoo Stage III geometry

Construct:

- Complete skeletal upper torso.
- Large spiritual skull.
- Recessed glowing eye sockets.
- Segmented spine.
- Open rib cage.
- Two shoulder assemblies.
- Two articulated upper arms.
- Paired forearm bones.
- Two skeletal hands.
- Segmented fingers.

Do not add:

- Complete muscular tissue.
- Complete armor.
- Lower-body legs.
- Wings.

Those belong to later player Susanoo stages.

Palette

- Clothing: #242936
- Pale-blue trim: #7594B8
- Spiritual indigo: #3C3A85
- Spiritual blue-violet: #7774DB
- Edge cyan: #A3DFFF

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

## Tab 19 — transformation-standards

Source: `../../overhaul/19-transformation-standards.md`. Pages 1111–1122.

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

## Tab 20 — technique-vfx-standards

Source: `../../overhaul/20-technique-vfx-standards.md`. Pages 1219–1221.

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
