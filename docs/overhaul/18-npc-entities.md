# Tab 18 — Npc Entities — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/18-npc-entities.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/18-npc-entities.md` to locate feature sections without rereading completed work.

**Manual testing:** `manual/18-npc-entities.md` (source acceptance conditions remain binding; user performs in-game checks).

These are consolidated review phases. Required production assets already belong to their discipline phases; fix remaining defects and integrate unreviewed/remaining content. Do not regenerate working assets merely to create evidence. Production inspectors/previews remain actual features, even though routine manual verification belongs to the user.

---

[T18-P0894]
Veilbound — Tab 18: Complete NPC, Entity
and Encounter Overhaul
1. Objective
Comprehensively overhaul Veilbound's supernatural entities, NPCs, enemies, trial guardians
and bosses.

The quality of existing NPC models, animations, combat behavior and visual effects must be
brought up to the standard established by the individual discipline overhauls.

Every supernatural opponent should possess a recognizable identity, appropriate combat
capabilities and difficulty corresponding to its position within survival progression.

This specification consolidates both existing entities and entities introduced through earlier
discipline specifications.

The primary objectives are:

- Replace basic recolored vanilla enemies with dedicated supernatural models.
- Establish recognizable visual identities for every major NPC.
- Improve NPC combat animations.
- Integrate the reworked player techniques into NPC combat.
- Establish appropriate NPC health, damage and defensive capabilities.
- Introduce meaningful combat behavior and boss phases.
- Improve trial enemy identities.
- Preserve existing acquisition methods and progression rewards.
- Integrate every applicable entity into the Veil Archive.
- Balance encounters against the completed discipline overhauls.

2. Specification authority
Implement this overhaul after Sharingan and Susanoo.

Entities required for earlier discipline progression must already function before this phase
begins.

This specification serves as their final visual and combat integration pass.

Preserve explicitly defined:

[T18-P0895]
- Discipline progression requirements.
- Boss encounter prerequisites.
- Trial rewards.
- Permanent unlock conditions.
- Transformation mechanics.
- Encounter failure consequences.
- Medallion capture requirements.
- Quest completion requirements.
- Existing material acquisition paths.

Where an earlier specification establishes exact entity statistics or behavior, preserve those
requirements unless this document explicitly identifies a proposed balancing adjustment.

New NPC-exclusive passives do not become obtainable player techniques.

Do not introduce new player progression branches through this overhaul.

3. Initial entity audit
Inspect the complete entity roster before implementation.

Include:

- Dedicated registered entities.
- Modified vanilla entities.
- Entities created through persistent data.
- Trial-specific enemy variants.
- Named NPCs.
- Bosses.
- Quest enemies.
- Encounter-only enemies.
- Summoned entities.
- Training entities.
- Non-hostile NPCs.
- Entities introduced during the discipline overhauls.

For each entity, document its:

- Registry identifier.
- Current implementation class.
- Model and renderer.
- Texture.
- Dimensions.
- Maximum health.
- Attack damage.

[T18-P0896]
- Movement attributes.
- Defensive attributes.
- AI goals.
- Technique handlers.
- Spawn conditions.
- Loot tables.
- Trial associations.
- Quest associations.
- Progression rewards.

Do not assume that every entity has a dedicated registration.

Identify entities that share implementations, including supernatural enemies currently handled
through modified vanilla mobs or common entity classes.

Preserve legitimate shared infrastructure while separating visual and behavioral identities.

Any entity not explicitly listed in this document must still be audited and assigned an appropriate
visual and combat quality standard.

4. Universal visual standards
Every supernatural entity should have an intentional three-dimensional design.

Avoid:

- Recolored vanilla zombies.
- Recolored vanilla skeletons.
- Ordinary vanilla spiders with particle effects.
- Identical humanoid models distinguished only by texture color.
- Flat textures attempting to represent substantial three-dimensional features.
- Particle clouds replacing actual models.
- Static models without appropriate animations.

Use dedicated models or sufficiently distinct shared model families.

Models should retain Minecraft-compatible proportions and artistic consistency while offering
considerably more detail than vanilla hostile mobs.

Use original textures and geometry.

Anime-inspired characters should be recognizable through their characteristic hairstyles,
clothing, silhouettes, equipment, expressions and supernatural manifestations.

Do not directly import copyrighted game models or textures.

[T18-P0897]
5. Model architecture
Where applicable, models should support independently animated:

- Head.
- Jaw.
- Neck.
- Torso.
- Shoulders.
- Upper arms.
- Forearms.
- Hands.
- Fingers where appropriate.
- Upper legs.
- Lower legs.
- Feet.
- Hair.
- Clothing.
- Armor segments.
- Tails.
- Wings.
- Organic appendages.
- Spiritual manifestations.
- Floating accessories.

Do not require unnecessary model complexity for minor entities.

Allocate geometry according to the entity's size, importance and visual requirements.

Large bosses and transformations should receive more elaborate geometry than ordinary
enemies.

Use appropriate texture resolutions:

- Ordinary creatures: 64×64 or equivalent.
- Detailed humanoids: 128×128 or equivalent.
- Major bosses: 128×128 or 256×256 where justified.

These are recommended asset budgets rather than mandatory resolutions.

6. Materials and rendering
Use layered materials where appropriate.

Supported visual characteristics should include:

[T18-P0898]
- Opaque physical surfaces.
- Translucent supernatural surfaces.
- Emissive internal formations.
- Animated energy textures.
- Material-specific surface movement.
- Apparent internal depth.
- Procedural energy geometry.
- Localized distortion.
- Independent armor and appendage rendering.

Reuse the existing procedural rendering and shader architecture.

Divergent Fist remains the minimum technical quality benchmark for supernatural energy
effects.

Do not render every NPC with an unnecessary permanent aura.

Energy effects should communicate actual combat states, transformations, charging, defenses
or meaningful supernatural characteristics.

7. Universal animation standards
Every applicable NPC should possess:

- Idle animation.
- Walking animation.
- Running animation.
- Turning animation.
- Melee attack animation.
- Technique startup animation.
- Technique release animation.
- Technique recovery animation.
- Defensive animation.
- Hit reaction.
- Defeat animation.

Specialized entities should additionally support:

- Flight.
- Hovering.
- Swimming.
- Rapid movement.
- Teleportation.
- Transformation.
- Weapon manifestation.

[T18-P0899]
- Appendage movement.
- Shield manifestation.
- Beam charging.
- Sustained beam attacks.
- Phase transitions.

Use interpolation between animation states.

Avoid sliding across terrain while displaying unrelated walking animations.

Casting effects must originate from the appropriate animated model attachment point.

8. Shared NPC technique architecture
NPCs should use the actual reworked technique systems wherever possible.

Do not create inferior duplicate implementations merely because the caster is not a player.

Introduce or extend a shared caster context capable of representing:

- Player casters.
- Ordinary supernatural enemies.
- Trial enemies.
- Elite NPCs.
- Bosses.
- Summoned entities.

NPC-specific technique profiles should support:

- Damage multipliers.
- Cooldown overrides.
- Startup duration.
- Attack range.
- Geometry multipliers.
- Targeting restrictions.
- Resource policies.
- Transformation profiles.
- Allowed secondary effects.
- Encounter phase restrictions.

NPCs do not possess player mastery progression.

NPC technique usage must not grant player mastery credit unless the player's actual interaction
qualifies under an existing mastery objective.

[T18-P0900]
NPCs must not unlock player abilities, consume player inventory items or execute player-only
progression logic.

9. NPC combat AI
NPCs should select techniques according to their individual combat identities.

Evaluate relevant:

- Target distance.
- Line of sight.
- Current technique cooldowns.
- Current combat phase.
- Defensive state.
- Environmental conditions.
- Available movement options.
- Existing active effects.
- Target accessibility.
- Nearby allies.
- Encounter boundaries.

Do not select techniques exclusively through random ability rotation.

Use weighted combat decisions and meaningful cooldowns.

Avoid:

- Continuous teleportation.
- Permanent defensive effects.
- Repeated unavoidable crowd control.
- Excessive projectile accumulation.
- Simultaneous incompatible attacks.
- Instant repeated major attacks.
- Attacks through invalid terrain.
- Unbounded pursuit outside intended encounters.

Major attacks must have readable anticipation animations.

10. NPC progression and balancing
Enemy difficulty should correspond to intended survival progression rather than dynamically
matching the player's mastery.

Recommended progression categories:

[T18-P0901]
                                  Category           Initial health range
                         Early supernatural
                                                     30–60 HP
                         enemies
                         Developed enemies           60–120 HP
                         Elite enemies               120–250 HP
                         Advanced trial guardians    250–400 HP
                         Awakening bosses            400–650 HP
                         Endgame bosses              650–1000 HP

Two health points equal one Minecraft heart.

These ranges are initial balancing guidelines.

Individual encounter statistics may fall outside these ranges where justified.

Balance enemies using actual completed player techniques, including:

- M1–M5 damage.
- Technique cooldowns.
- Defensive abilities.
- Transformation multipliers.
- Accessory effects.
- Vanilla armor.
- Enchantments.
- Movement abilities.
- Resource limitations.
- Crowd control.
- Multiplayer contribution.

Do not rely exclusively on increased health.

Difficulty should also increase through combat complexity, technique selection, movement,
defensive opportunities and phase progression.

11. Encounter duration targets
Use the following approximate solo combat duration targets during testing.

                               Enemy category Target duration
                               Early enemy    5–12 seconds
                               Developed
                                              10–25 seconds
                               enemy
                               Elite enemy    25–60 seconds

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

[T18-P0914]
- Ki Blast.
- Ki Flight.
- Basic melee attacks.

Passives

Combat Training

- Increased movement speed compared with ordinary humanoid enemies.

Ki Flight

- Controlled aerial movement.

Combat behavior

Maintain medium-range pressure.

Use short aerial repositioning.

Avoid remaining indefinitely outside reachable combat space.

Rewards

Preserve existing Scout materials and Scouter Lens acquisition where applicable.

21. Piccolo — Namek Warden
Classification

Advanced Ki guardian.

Health

250 HP.

Appearance

Create a recognizable Piccolo-inspired humanoid model.

Use:

- Green skin.
- Pointed ears.
- Two forehead antennae.

[T18-P0915]
- Defined facial features.
- Purple training clothing.
- Blue waist sash.
- White cape.
- White turban where appropriate.
- Segmented arm details.

The cape should respond to movement and flight.

Abilities

- Ki Blast.
- Ki Flight.
- Special Beam Cannon.
- Close-range melee attacks.

Passives

Namekian Physiology

- Moderate damage resistance.
- Strong knockback resistance.

Focused Ki

- Improved casting stability during Special Beam Cannon.

Combat behavior

Alternate aerial movement, melee attacks and concentrated ranged attacks.

Special Beam Cannon requires a recognizable two-finger charging pose.

Do not introduce unrestricted regeneration unless explicitly approved.

Rewards

Preserve Elder's Sanctuary Trial rewards and existing materials.

22. Captain Ginyu — Ginyu Vanguard
Classification

Advanced Ki boss.

[T18-P0916]
Health

300 HP.

Appearance

Use:

- Purple skin.
- Black horns.
- Broad humanoid proportions.
- Recognizable Frieza Force armor.
- Armored shoulder plates.
- Scouter.
- Distinctive facial features.
- Characteristic dramatic combat poses.

Abilities

- Ki Blast.
- Ki Flight.
- Solar Flare.
- Quick Kamehameha using a Ginyu-specific energy color if appropriate.
- Basic melee combinations.

Passives

Elite Combat Training

- Increased movement speed.
- Improved resistance to interruption.

Phase I — 100–50%

Balanced aerial and melee combat.

Phase II — Below 50%

More aggressive Ki attacks.

Use Solar Flare to create repositioning opportunities.

Do not introduce body-swapping mechanics without a separate approved specification.

Rewards

[T18-P0917]
Preserve Vanguard Badge and Solar Flare progression.

23. Frieza Force Commander
Classification

Late Ki boss.

Health

450 HP.

Appearance

Redesign the existing commander into a recognizable elite alien combatant.

Use:

- Sleek white bio-armor.
- Purple crystalline head and chest regions.
- Segmented limbs.
- Long articulated tail.
- Dark facial details.
- Distinctive alien proportions.

Use a Frieza-inspired visual identity while preserving the existing entity registration and
encounter role.

Abilities

- Ki Blast.
- Ki Flight.
- Quick Destructo Disc.
- Full Power Destructo Disc.
- Concentrated beam attacks using existing compatible Ki infrastructure.

Passives

Bio-Armor

- Moderate damage resistance.
- Strong knockback resistance.

Advanced Flight

[T18-P0918]
- Rapid aerial repositioning.

Phase I — 100–60%

Controlled ranged combat.

Phase II — Below 60%

Introduce faster flight and disc attacks.

Phase III — Below 25%

Increase attack complexity and concentrated beam usage.

Do not introduce additional Frieza transformation stages as player-obtainable abilities.

Rewards

Preserve Frieza Force Flagship rewards, including Full Power Kamehameha acquisition.

24. Legendary Saiyan
Classification

Endgame Ki transformation boss.

Health

650 HP.

Appearance

Create a Broly-inspired humanoid model.

Base form:

- Tall, muscular silhouette.
- Long black hair.
- Distinctive facial features.
- Dark trousers.
- Green waist covering.
- Arm and leg accessories.

Super Saiyan form:

[T18-P0919]
- Golden upright hair.
- Illuminated eyes.
- Golden aura.
- Increased spiritual presence.

Legendary Super Saiyan form:

- Larger physical silhouette.
- Green-gold hair.
- Bright eyes.
- Dense green energy aura.
- Pronounced transformation animation.

Use the actual Ki transformation rendering architecture.

Abilities

- Ki Blast.
- Ki Flight.
- Quick Kamehameha.
- Full Power Kamehameha.
- Dragon Fist.
- Existing Legendary Super Saiyan variants.

Passives

Saiyan Physiology

- Increased melee capability.
- Strong knockback resistance.

Legendary Power

- Phase-dependent transformation modifiers.
- No player mastery or numerical Ki Control system.

Phase I — 100–70%

Base form.

Use Ki Blast, flight and melee attacks.

Phase II — Below 70%

Activate Super Saiyan.

[T18-P0920]
Use enhanced Ki techniques and faster combat movement.

Phase III — Below 35%

Activate Legendary Super Saiyan.

Use larger energy manifestations and advanced Ki attacks.

Do not refill health during transformation.

Rewards

Preserve Legendary Crater Trial completion and Legendary Gem progression.

25. Angel
Classification

Endgame Ki mastery guardian.

Health

800 HP.

Appearance

Create a Whis-inspired humanoid model.

Use:

- Pale blue skin.
- Tall, slender proportions.
- White upright hair.
- Distinctive facial features.
- Maroon ceremonial clothing.
- Black and blue garment panels.
- Large cyan neck ring.
- Long ceremonial staff.
- Independently animated clothing.

Use restrained silver spiritual effects rather than an excessively large permanent aura.

Abilities

[T18-P0921]
- Ki Blast.
- Ki Flight.
- Instant Transmission.
- Special Beam Cannon or equivalent concentrated existing Ki beam.
- Ultra Instinct technique profiles.

Passives

Instinctive Evasion

- Bounded automatic evasion of qualifying attacks.
- Suggested initial probability: 25%.
- Suggested internal cooldown: 2 seconds.
- Environmental and explicitly unavoidable damage remain unaffected.

Angelic Movement

- Controlled flight and precise repositioning.

Phase I — 100–60%

Measured combat and occasional evasion.

Phase II — Below 60%

More frequent Instant Transmission and precise ranged attacks.

Phase III — Below 25%

Advanced Ultra Instinct movement and faster casting.

Preserve readable openings for players.

Do not make the Angel permanently untargetable.

Rewards

Preserve Angel Sanctum Trial and Ultra Instinct acquisition.

PART IV — FULLBRING ENTITIES

[T18-P0922]
26. Badge Echo
Classification

Mid-progression spiritual trial enemy.

Health

120 HP.

Appearance

Create a translucent humanoid spiritual reflection.

Use:

- Dark, semi-transparent body.
- Pale green internal currents.
- Fragmented badge-shaped chest core.
- Incomplete facial features.
- Floating spiritual fragments.
- Unstable silhouette.

Its appearance should communicate incomplete spiritual recovery.

Abilities

- Bringer Light-inspired movement.
- Basic spiritual melee attacks.
- Short-range spiritual projectiles using existing compatible effects.

Passives

Spiritual Echo

- Moderate knockback resistance.
- Brief cosmetic afterimages during movement.

Combat behavior

Use intermittent movement bursts.

Allow readable recovery opportunities.

Rewards

[T18-P0923]
Preserve Fullbring Recovery Trial rewards.

Apply the revised Soul Reaper spiritual restoration rules.

27. Hollow Swordsman
Classification

Advanced Fullbring trial enemy.

Health

300 HP.

Appearance

Use:

- Tall dark humanoid body.
- Fragmented ivory mask.
- Long spiritual sword.
- Torn dark clothing.
- Emerald and crimson internal spiritual markings.
- Independently animated sword arm.
- Floating spiritual fragments around the weapon.

Abilities

- Crescent Fang.
- Bringer Light.
- Spiritual sword combinations.

Passives

Spiritual Weapon Mastery

- Improved melee reach.
- Moderate resistance to attack interruption.

Combat behavior

Alternate sword combinations, movement bursts and Crescent Fang.

Do not use the removed Badge Guard counterattack.

[T18-P0924]
Rewards

Preserve Blade Trial rewards:

- Crescent Fang.
- Fullbring Mantle.

28. Mantle Warden
Classification

Late Fullbring trial guardian.

Health

400 HP.

Appearance

Create a complete armored spiritual humanoid.

Use:

- Dark physical silhouette.
- Layered white and emerald spiritual armor.
- Angular shoulder plates.
- Large spiritual blade.
- Bright green internal currents.
- Flowing mantle geometry.
- Recognizable chest core.

The armor belongs to the NPC and must not introduce a new player Fullbring armor upgrade.

Abilities

- Bringer Light.
- Crescent Fang.
- Cross Fang.
- Fullbring Mantle combat profile.

Passives

Manifested Mantle

[T18-P0925]
- Moderate damage resistance.
- Improved spiritual melee stability.

Phase I — 100–50%

Use movement and Crescent Fang.

Phase II — Below 50%

Introduce Cross Fang and more elaborate spiritual weapon effects.

Rewards

Preserve Mantle Trial completion.

Restore the player's original Soul Reaper powers according to the revised Soul Reaper
specification.

Do not grant additional Fullbring enhancements to Shikai or Bankai.

29. Badge Guardian removal
Remove the obsolete Badge Guardian encounter associated exclusively with the removed
Guard Trial.

Do not redesign this entity as an additional progression boss.

Preserve shared assets and infrastructure still required by other Fullbring encounters.

PART V — OBSERVATORY ENTITIES
30. Observatory Sentinel
Classification

Mid-to-late spatial guardian.

Health

150 HP.

[T18-P0926]
Appearance

Create a floating ancient construct.

Use:

- Angular dark stone armor.
- Detached shoulder formations.
- Floating geometric limbs.
- Cyan spiritual core.
- Rotating spatial rings.
- Illuminated engraved markings.
- Small orbiting stone fragments.

The body should hover rather than imitate ordinary humanoid walking.

Abilities

- Existing Observatory Sentinel attacks.
- Compatible spatial projectiles.
- Short spatial repositioning where supported.

Passives

Spatial Suspension

- Controlled hovering.
- Immunity to ordinary fall damage.

Construct Stability

- Moderate knockback resistance.

Combat behavior

Protect its assigned Observatory perch.

Use ranged attacks and controlled movement.

Preserve existing perch and encounter relationships.

Rewards

Preserve existing Sentinel rewards and Observatory progression.

[T18-P0927]
31. Parallax Keeper
Classification

Late spatial boss.

Health

500 HP.

Appearance

Create a large ancient spatial guardian.

Use:

- Approximately 4–5-block height.
- Dark metallic and stone armor.
- Detached geometric armor segments.
- Large central spatial core.
- Multiple independently rotating rings.
- Cyan and violet internal illumination.
- Layered portal-like material inside the torso.
- Floating geometric fragments.

The shielded state should produce a visible geometric spatial shell.

The exposed state should reveal the central core.

Abilities

- Existing Parallax Keeper attacks.
- Existing spatial shield mechanics.
- Existing exposed-state attacks.
- Compatible spatial distortion effects.

Do not replace its established encounter puzzle with a generic health-based fight.

Passives

Parallax Shield

- Preserve existing shielded-state protection.

Spatial Construct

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

[T18-P0936]
Use:

- Floating pale stone ceremonial armor.
- Independent rotating airflow around each limb.
- Compressed atmospheric sphere inside the torso.
- Bright white eyes.
- Large curved airflow ribbons extending behind the shoulders.
- Rotating circular pressure formation behind the upper body.

Armor segments should appear suspended by wind rather than physically connected.

Abilities

- Air Gust.
- Updraft.
- Air Fist.
- Air Vortex.
- Air Barrier.
- Air Walk.
- Tornado.
- Tri-Tornado.
- Soundwave Disruption.
- Mega Tornado during the final phase.

Use advanced Jet Stream profiles.

Passives

Atmospheric Body

- Controlled aerial movement.
- Fall damage immunity.

Tempest Casting

- Does not require player Momentum acquisition or player mastery.
- Uses boss-specific cooldowns.

Phase I — 100–60%

Directional Wind attacks, defensive barriers and moderate aerial movement.

Phase II — Below 60%

Advanced aerial movement, Updraft, Air Vortex, Tornado and spherical barriers.

[T18-P0937]
Phase III — Below 25%

Radial tornado formations, atmospheric pressure effects and Mega Tornado.

Rewards

Permanently unlock Tempest Sovereign.

Preserve the existing traversal and Wind mastery portions of the Tempest Temple Trial.

PART VIII — SOUL REAPER
ENCOUNTERS
40. Zanpakutō Spirit — Zangetsu
Classification

Inner World spiritual trial opponent.

Health

Suggested initial value: 200 HP.

Appearance

Create a recognizable Old Man Zangetsu-inspired humanoid model.

Use:

- Long dark hair.
- Dark facial hair.
- Tinted glasses.
- Long black coat.
- Layered dark clothing.
- Flowing fabric.
- Restrained blue-white spiritual illumination.

The coat should animate independently during movement.

[T18-P0938]
Abilities

- Flash Step.
- Spiritual sword attacks.
- Existing foundational Soul Reaper techniques.
- Appropriate Getsuga effects where required by the encounter.

Passives

Spiritual Manifestation

- Strong resistance to ordinary knockback.
- Controlled Inner World movement.

Combat behavior

Use measured attacks and clear defensive openings.

Preserve the encounter's intended role as the Shikai acquisition trial.

Rewards

Preserve Shikai and Getsuga acquisition.

41. Bankai Trial Spirit
Classification

Advanced Inner World guardian.

Health

Suggested initial value: 350 HP.

Appearance

Use the appropriate existing Zanpakutō spirit identity.

Enhance:

- Spiritual clothing.
- Weapon geometry.
- Movement animations.
- Dark spiritual energy.

[T18-P0939]
- Bankai-specific casting effects.

Do not introduce an unrelated Zanpakutō release.

Abilities

- Flash Step.
- Getsuga Tenshō.
- Existing Bankai combat profile.
- Spiritual sword combinations.

Passives

Advanced Spiritual Control

- Increased movement speed.
- Moderate damage resistance.

Combat behavior

Demonstrate faster movement and concentrated spiritual attacks.

Preserve the established Bankai Trial mechanics.

Rewards

Unlock the original Bankai.

42. Inner Hollow
Classification

Advanced Hollow convergence guardian.

Health

Suggested initial value: 400 HP.

Appearance

Create a White Ichigo-inspired spiritual humanoid.

Use:

[T18-P0940]
- White hair.
- Pale supernatural skin.
- Dark eyes with luminous irises.
- Inverted Soul Reaper clothing.
- Distinctive spiritual sword.
- Black and crimson spiritual effects.

Use aggressive posture and distinctive movement animations.

Abilities

- Flash Step.
- Getsuga Tenshō.
- Cero where appropriate.
- Hollowfication-compatible combat effects.
- Spiritual melee combinations.

Passives

Hollow Instinct

- Increased combat movement.
- Moderate damage resistance.

Combat behavior

Alternate aggressive melee attacks and spiritual projectiles.

Use readable movement bursts.

Rewards

Preserve Hollowfication acquisition.

43. Combined Zanpakutō Spirit
Classification

Final Getsuga Tenshō trial opponent.

Health

Suggested initial value: 600 HP.

[T18-P0941]
Appearance

Create the combined spiritual opponent established by the Soul Reaper specification.

Use:

- Dark spiritual clothing.
- Pale and dark contrasting hair and facial elements.
- Layered Hollow and Zanpakutō spiritual characteristics.
- Concentrated black spiritual energy.
- Distinctive sword geometry.
- Flowing spiritual material around the body.

The design must reflect the pre-Fullbring Final Getsuga Tenshō storyline.

Do not introduce Thousand-Year Blood War designs or true Zanpakutō releases.

Abilities

- Flash Step.
- Advanced Getsuga Tenshō.
- Existing Bankai combat profiles.
- Hollowfication-compatible attacks.
- Concentrated spiritual attacks appropriate to the trial.

Passives

Combined Spiritual Power

- Increased resistance to interruption.
- Advanced movement and spiritual casting.

Phase progression

Preserve the earlier Soul Reaper encounter requirements.

Use visually distinct escalation without introducing new player progression mechanics.

Rewards

Preserve Mugetsu acquisition.

[T18-P0942]
PART IX — QUINCY ENTITIES
44. Quincy Skeleton
Classification

Reishi Temple Trial I enemy.

Health

Suggested initial value: 75 HP.

Appearance

Create a dedicated spiritual skeletal archer.

Use:

- Pale ivory skeletal geometry.
- White and blue ceremonial clothing fragments.
- Blue illuminated eyes.
- Geometric spiritual bow.
- Small Quincy-inspired markings.
- Translucent blue spiritual joints.

Abilities

- Heilig Bogen.
- Basic spiritual arrow attacks.

Passives

Reishi Construction

- Appropriate construct or undead immunities.
- Moderate resistance to ordinary knockback.

Combat behavior

Maintain ranged distance.

Use visible bow-drawing animations.

[T18-P0943]
Preserve Trial I enemy count and Blut Vene reward.

45. Quincy Archer
Classification

Reishi Temple Trial II elite.

Health

Suggested initial value: 130 HP.

Appearance

Use:

- Dedicated humanoid model.
- White ceremonial uniform.
- Blue accents.
- Distinctive gloves.
- Large geometric spiritual bow.
- Flowing spiritual cape where appropriate.

Abilities

- Heilig Bogen.
- Arrow Rain.
- Hirenkyaku.

Passives

Precision Archer

- Improved ranged accuracy.
- No unavoidable projectile tracking.

Combat behavior

Maintain range and reposition using Hirenkyaku.

Use Arrow Rain with readable anticipation.

46. Quincy Striker

[T18-P0944]
Classification

Reishi Temple Trial II elite.

Health

Suggested initial value: 150 HP.

Appearance

Use:

- White fitted combat uniform.
- Dark blue arm guards.
- Illuminated spiritual forearms.
- Short ceremonial coat.
- Angular spiritual markings.

Abilities

- Heilig Bogen.
- Hirenkyaku.
- Blut Arterie.

Passives

Offensive Reinforcement

- Uses the actual Blut Arterie combat architecture.
- No permanent unrestricted damage multiplier.

Combat behavior

Use rapid repositioning and reinforced close-to-medium-range attacks.

47. Quincy Defender
Classification

Reishi Temple Trial II elite.

Health

Suggested initial value: 170 HP.

[T18-P0945]
Appearance

Use:

- Heavy white spiritual armor.
- Blue geometric shoulder formations.
- Illuminated branching markings.
- Large defensive spiritual formations.
- Distinctive helmet or facial covering.

Abilities

- Heilig Bogen.
- Blut Vene.
- Hirenkyaku where appropriate.

Passives

Defensive Reinforcement

- Uses the actual Blut Vene protection system.
- Defensive charges must be bounded.

Combat behavior

Protect other trial enemies.

Use defensive reinforcement in response to pressure.

Avoid permanent immunity.

48. Reishi Temple Guardian
Classification

Advanced Quincy awakening guardian.

Health

Suggested initial value: 400 HP.

Appearance

Base form:

[T18-P0946]
- Elaborate white Quincy ceremonial uniform.
- Blue and silver detailing.
- Long coat.
- Distinctive spiritual bow.

Vollständig form:

- Segmented spiritual wings.
- Geometric halo.
- Bright blue-white internal energy.
- Layered spiritual bow geometry.
- Animated spiritual currents.

Abilities

- Heilig Bogen.
- Arrow Rain.
- Hirenkyaku.
- Blut Vene.
- Blut Arterie.
- Vollständig.

Passives

Spiritual Thread Control

- Ransōtengai-compatible ordinary movement restriction resistance.
- Does not negate Gravity or Temporal restrictions.

Phase I — 100–50%

Use ordinary Quincy combat profiles.

Phase II — Below 50%

Activate Vollständig.

Use the established awakened Quincy technique variants.

Do not introduce Antithesis as a mandatory additional progression requirement.

Rewards

Preserve Vollständig acquisition.

[T18-P0947]
49. Senbonzakura Captain
Classification

Quincy Bankai capture opponent.

Health

300 HP.

Appearance

Create a Byakuya-inspired humanoid model.

Use:

- Long dark hair.
- White ornamental hair accessories.
- White scarf.
- Black Soul Reaper clothing.
- White captain's coat.
- Elegant spiritual sword.
- Restrained pink spiritual particles.

Abilities

- Flash Step.
- Spiritual sword attacks.
- Senbonzakura Kageyoshi.

Passives

Captain's Spiritual Control

- Improved movement.
- Moderate resistance to interruption.

Combat behavior

Use precise movement and controlled spiritual blade formations.

Preserve the existing Senbonzakura ability's geometry and presentation.

Capture

[T18-P0948]
Preserve Cherry Blossom Estate and all established medallion capture requirements.

50. Raikōben Captain
Classification

Quincy Bankai capture opponent.

Health

350 HP.

Appearance

Create a Soi Fon-inspired humanoid model.

Use:

- Short dark hair.
- Long tied hair details.
- Sleeveless black spiritual combat clothing.
- White captain's garment where appropriate.
- Distinctive arm accessories.
- Compact agile silhouette.

Bankai manifestation should use the established large golden spiritual weapon model.

Abilities

- Flash Step.
- Rapid spiritual melee attacks.
- Jakuhō Raikōben.

Passives

Assassin's Mobility

- Increased movement speed.
- Improved repositioning.

Combat behavior

Favor rapid movement and close-range pressure.

[T18-P0949]
Use the Bankai only with a clear startup animation and appropriate recovery period.

Capture

Preserve Silent Pavilion and existing medallion capture requirements.

51. Zabimaru Lieutenant
Classification

Quincy Bankai capture opponent.

Health

400 HP.

Appearance

Create a Renji-inspired humanoid model.

Use:

- Long tied red hair.
- Distinctive dark facial markings.
- Black Soul Reaper clothing.
- White waist sash.
- Spiritual sword.

Bankai manifestation:

- Large articulated ivory serpent head.
- Segmented skeletal body.
- Crimson spiritual connections.
- Fur mantle.
- Independently animated jaw.

Abilities

- Flash Step.
- Spiritual sword attacks.
- Hihiō Zabimaru.
- Established serpent sweep.
- Established spiritual beam.

[T18-P0950]
Passives

Extended Weapon Control

- Increased reach while Bankai is manifested.
- Moderate resistance to interruption.

Combat behavior

Alternate long-range serpent attacks and sweeping area attacks.

Preserve the original Hihiō Zabimaru identity.

Do not replace it with Sōō Zabimaru.

Capture

Preserve Serpent Shrine and existing medallion capture requirements.

52. Hyōrinmaru Captain
Classification

Advanced Quincy Bankai capture opponent.

Health

500 HP.

Appearance

Create a Tōshirō-inspired humanoid model.

Use:

- Short white spiked hair.
- Teal eyes.
- Black Soul Reaper clothing.
- White captain's coat.
- Dark spiritual sword.

Bankai manifestation:

- Crystalline ice wings.
- Articulated ice tail.

[T18-P0951]
- Ice-covered limbs.
- Three floating ice flowers.
- Pale cyan internal illumination.

Abilities

- Flash Step.
- Daiguren Hyōrinmaru.
- Ice-enhanced melee.
- Crystal flower.
- Ice dragon.
- Established advanced ice formation.

Passives

Ice Manifestation

- Controlled flight while Bankai is active.
- Existing Bankai defensive and movement modifiers.

Combat behavior

Alternate aerial movement, ice formations and spiritual melee attacks.

Use the original Daiguren Hyōrinmaru appearance.

Do not introduce its mature adult transformation.

Capture

Preserve Frozen Citadel and existing medallion capture requirements.

53. Bankai capture compatibility
All four Bankai capture opponents must preserve the Quincy specification's established capture
behavior.

When successfully captured:

- Remove the corresponding NPC Bankai access.
- Remove Bankai-specific modifiers.
- Remove active Bankai manifestations.
- Remove associated temporary effects.
- Preserve ordinary NPC health and non-Bankai combat functionality.
- Preserve the entity's capture depletion state.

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

[T18-P0960]
61. Training Dummy
Classification

Non-hostile practice entity.

Health

Preserve existing Training Dummy health and reset behavior.

Appearance

Create a dedicated training construct.

Use:

- Wooden or stone training body.
- Reinforced torso.
- Articulated limbs.
- Spiritual impact markings.
- Small illuminated measurement core.

The model should react visually to qualifying attacks.

Functionality

Preserve:

- Existing damage readouts.
- Practice functionality.
- Mastery restrictions.
- Owner-specific feedback.
- Existing reset behavior.

Do not introduce an independent mastery farming method.

62. Existing non-hostile NPCs
Audit any existing:

- Merchants.
- Trainers.
- Quest NPCs.
- Spiritual instructors.

[T18-P0961]
- Passive world inhabitants.

Preserve their actual functions and existing acquisition relationships.

Improve:

- Dedicated models.
- Clothing.
- Facial textures.
- Idle animations.
- Interaction animations.
- Matrix-compatible dialogue and trading interfaces.

Do not invent new mandatory trainers or merchants merely to populate the world.

PART XIII — CONSOLIDATED HEALTH
REGISTRY
63. Initial NPC health values
                                   Entity           Health Classification
                       Gale Spider                  35    Early
                       Cinder Zombie                40    Early
                       Tidebound Drowned            50    Early
                       Runebone Skeleton            60    Early
                       Cinder Revenant              60    Trial
                       Masked Hollow                65    Early–mid
                       Gale Spirit                  65    Trial
                       Tide Guardian                75    Trial
                       Quincy Skeleton              75    Trial
                       Frieza Force Scout           90    Mid
                       Geological Sentinel          100   Trial
                       Gravity Shrine Guardian      100   Trial
                       Badge Echo                   120   Mid
                       Centipede Spawn              120   Trial
                       Quincy Archer                130   Elite
                       Gillian                      150   Mid
                       Observatory Sentinel         150   Elite

[T18-P0962]
                       Storm Guardian               150     Trial
                       Quincy Striker               150     Elite
                       Quincy Defender              170     Elite
                       Rogue Ninja                  180     Rare elite
                       Zanpakutō Spirit             200     Spiritual trial
                       Adjuchas                     220     Advanced
                       Piccolo                      250     Advanced
                       Captain Ginyu                300     Advanced
                       Hollow Swordsman             300     Advanced
                       Senbonzakura Captain         300     Capture boss
                       Susanoo Ninja                300     Evolution boss
                       Bankai Trial Spirit          350     Spiritual trial
                       Raikōben Captain             350     Capture boss
                       Grimmjow                     400     Late
                       Mantle Warden                400     Late
                       Inner Hollow                 400     Spiritual trial
                                                            Awakening
                       Reishi Temple Guardian       400
                                                            boss
                       Zabimaru Lieutenant       400        Capture boss
                       Fire Ninja                400        Evolution boss
                       Frieza Force Commander 450           Late
                       Avatar of the Tempest     450        Evolution boss
                       Flame Avatar              500        Evolution boss
                       Parallax Keeper           500        Late
                       Hyōrinmaru Captain        500        Capture boss
                       Advanced Ninja            500        Evolution boss
                       Combined Zanpakutō Spirit 600        Spiritual trial
                       Legendary Saiyan          650        Endgame
                       Angel                     800        Endgame

These values represent the consolidated initial balancing targets.

Previously established explicit health values retain specification authority.

Other values must be tested against the actual completed combat systems.

Do not treat this table as evidence of completed balancing.

64. NPC damage and cooldown balancing
After all discipline overhauls are implemented, measure actual technique damage.

[T18-P0963]
Create NPC-specific casting profiles.

Recommended starting damage multipliers relative to the corresponding untransformed player
technique:

                               Classification    Initial multiplier
                              Early enemy        0.35–0.55
                              Developed
                                                 0.50–0.75
                              enemy
                              Elite enemy        0.65–0.90
                              Trial guardian     0.75–1.00
                              Awakening boss     0.85–1.15
                              Endgame boss       1.00–1.25

Apply these as initial testing ranges, not universal mandatory values.

Account for existing transformation modifiers separately.

Do not accidentally apply both NPC profile multipliers and player transformation multipliers
multiple times.

Major attacks should have longer recovery periods than ordinary attacks.

Test actual damage after armor, enchantments, defensive techniques and resistance modifiers.

65. Passive architecture
NPC passives must be explicitly registered or represented through dedicated entity profiles.

Distinguish:

- Physical characteristics.
- Environmental immunities.
- Movement capabilities.
- Damage resistance.
- Regeneration.
- Defensive technique behavior.
- Transformation effects.
- Cosmetic characteristics.

Do not implement every passive as a permanent potion effect.

Use source-owned modifiers and existing defensive systems.

Avoid uncontrolled resistance stacking.

[T18-P0964]
Remove temporary passive modifiers when their owning transformation or encounter ends.

66. Crowd-control compatibility
NPCs should interact with player crowd-control techniques consistently.

Audit:

- Gravity.
- Temporal Magic.
- Water Prison.
- Crimson Binding.
- Lightning Shock.
- Spatial displacement.
- Knockback.
- Other retained movement restrictions.

Large bosses may receive configurable resistance to repeated crowd control where necessary.

Do not grant blanket immunity to entire disciplines without justification.

Use bounded resistance and recovery windows rather than permanent immunity.

Ransōtengai must not negate Gravity or Temporal restrictions.

67. Boss phase architecture
Boss phase changes must be server-authoritative.

Store:

- Current phase.
- Completed phase transitions.
- Active transformation.
- Available technique profile.
- Encounter ownership.
- Encounter identifier.
- Associated temporary entities.

Trigger each phase transition once.

Do not reset boss health unless explicitly required by an existing encounter.

Do not repeatedly trigger transformation animations because the boss crosses a health
threshold through healing.

[T18-P0965]
Clean up obsolete phase-specific effects.

68. Boss interface
Use the Veil Matrix visual language for major encounter presentation.

Display:

- Boss name.
- Health bar.
- Current combat phase.
- Active transformation where applicable.
- Trial objective where appropriate.

Major phase transitions may display:

SYSTEM // ENCOUNTER UPDATED

Legendary Saiyan

Legendary Super Saiyan manifested.

Avoid excessive notification spam.

Preserve configurable Battle HUD visibility.

69. Spawning and encounter preservation
Preserve existing:

- Natural spawn locations.
- Biome restrictions.
- Dimension restrictions.
- Structure associations.
- Trial activation requirements.
- Encounter ownership.
- Respawn behavior.
- Rare encounter conditions.

Only modify spawn conditions when necessary to correct an identified problem or accommodate
an approved replacement entity.

Do not make major trial bosses spawn naturally.

Do not populate ordinary Overworld environments with endgame bosses.

[T18-P0966]
70. Trial enemy replacement compatibility
When replacing reused vanilla-derived trial enemies:

- Preserve the trial's identity.
- Preserve its progression reward.
- Preserve existing eligibility.
- Preserve wave counts unless balancing explicitly requires adjustment.
- Preserve encounter boundaries.
- Preserve contribution tracking.
- Preserve retry rules.
- Preserve completion flags.

Do not require existing players to repeat completed trials.

New trial-specific entities must not accidentally appear in unrelated trials.

71. Loot and progression preservation
Preserve legitimate existing material acquisition.

Examples include:

- Ember Resin.
- Tide Pearl.
- Phase Thread.
- Rune Bone.
- Mask Shard.
- Menos Core.
- Adjuchas Fang.
- Espada Crest.
- Scouter Lens.
- Vanguard Badge.
- Reactor Core.
- Legendary Gem.
- Uchiha Eye.

Verify actual loot sources and drop probabilities before modification.

Do not assume every material is dropped by the visually associated enemy.

Avoid unnecessary new crafting materials.

Do not duplicate loot through overlapping death handlers.

[T18-P0967]
72. Veil Archive integration
Every eligible supernatural entity should receive an Archive record.

Display:

- Entity name.
- Model preview.
- Classification.
- Maximum health.
- Known abilities.
- Known passives.
- Associated discipline.
- Spawn environment.
- Associated structure.
- Relevant drops.
- Associated trials.
- Associated progression.

Use actual registered statistics and definitions.

Where boss phases are hidden, reveal their information through appropriate discovery rules.

Discovery must not grant loot, progression or encounter completion.

73. Entity model verification interface
Extend the development-only Matrix preview tools to support entity inspection.

Allow developers to preview:

- Base model.
- Alternate textures.
- Idle animation.
- Movement animations.
- Casting animations.
- Defensive animations.
- Transformation states.
- Boss phases.
- Spiritual manifestations.
- Emissive materials.
- Model attachment points.

Support model rotation and zoom.

[T18-P0968]
This is a development verification tool, not an ordinary survival gameplay feature.

Use it to verify that every entity matches its specification before release.

74. Performance
Optimize entity rendering and combat behavior.

Use:

- Shared model resources.
- Cached geometry.
- Appropriate animation interpolation.
- Distance-based VFX reduction.
- Bounded particle counts.
- Efficient AI evaluation.
- Frustum culling.
- Appropriate texture budgets.
- Existing rendering batches where supported.

Do not recreate static geometry every frame.

Do not synchronize individual rendered vertices through networking.

Synchronize authoritative combat states, animation states and effect parameters.

75. Multiplayer compatibility
Ensure:

- NPC targeting remains server-authoritative.
- Boss phases synchronize correctly.
- Transformations synchronize correctly.
- Technique cooldowns remain authoritative.
- Encounter rewards cannot duplicate.
- Trial ownership remains valid.
- Medallion capture remains atomic.
- Summon ownership remains correct.
- Disconnected players do not leave invalid encounter states.
- Dimension changes do not duplicate enemies.

Preserve existing party and contribution mechanics.

76. Entity migration

[T18-P0969]
Preserve existing entity registry identifiers wherever practical.

When replacing modified vanilla entities with dedicated registered entities:

- Identify legitimate legacy variants.
- Prevent duplicate spawning.
- Preserve applicable health state.
- Preserve encounter ownership.
- Preserve capture depletion.
- Preserve persistent progression flags.
- Preserve relevant equipment.
- Preserve legitimate custom names.

Do not convert ordinary vanilla mobs accidentally.

Do not remove existing world entities without a migration strategy.

77. Explicit exclusions
Do not introduce:

- A universal player power level.
- Automatic mastery-based enemy scaling.
- New player progression currencies.
- Mandatory faction reputation.
- New player transformations.
- Unapproved discipline abilities.
- Additional Soul Reaper storyline stages.
- Additional Sharingan evolution requirements.
- Removed abilities.
- Removed resource systems.
- Unnecessary crafting materials.

NPC-exclusive behavior must not alter the established player progression system.

78. Implementation sequence
Stage A — Complete entity audit

Inventory every existing and newly introduced entity.

Identify missing entities and specification conflicts.

Stage B — Shared entity infrastructure

[T18-P0970]
Implement reusable:

- NPC caster contexts.
- Combat profiles.
- Animation state handling.
- Passive profiles.
- Boss phase controllers.
- Archive metadata.
- Model preview tools.

Stage C — Elemental enemies

Implement dedicated elemental models and combat behavior.

Stage D — Hollow entities

Implement Hollow model families, spiritual combat and advanced encounter presentation.

Stage E — Ki entities

Implement dedicated humanoid alien models, recognizable characters, flight and transformation
behavior.

Stage F — Fullbring and Observatory entities

Implement spiritual trial enemies and spatial guardians.

Stage G — Specialized trial enemies

Replace inappropriate reused enemy variants.

Stage H — Previously introduced discipline entities

Verify and refine:

- Flame Avatar.
- Avatar of the Tempest.
- Soul Reaper spirits.
- Quincy trial enemies.
- Bankai capture opponents.
- Gravity Shrine guardians.
- Sharingan encounter opponents.

Stage I — Summons and auxiliary entities

[T18-P0971]
Audit and improve summons, Training Dummy and existing non-hostile NPCs.

Stage J — Final balancing

Test against actual player combat strength.

Adjust proposed health, damage, resistance and cooldown values where necessary.

Stage K — Final integration

Verify Archive records, animations, multiplayer, migration, loot and progression.

Compile and test after each major stage.

> Manual acceptance/report section relocated to `manual/18-npc-entities.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

Veilbound — Tab 18: Technical Entity
Modeling and Animation Specification
81. Specification authority
This specification expands the existing Complete NPC, Entity and Encounter Overhaul.

The individual model blueprints below supersede the general appearance descriptions of their
corresponding entities.

Preserve all previously established:

- Health.
- Abilities.
- Passives.
- Combat behavior.
- Boss phases.
- Progression requirements.
- Loot.
- Trial associations.
- Encounter mechanics.

The purpose of this specification is to remove ambiguity from model construction and establish
a consistent visual quality standard throughout Veilbound.

Do not interpret these visual changes as additional gameplay mechanics.

PART XIV — UNIVERSAL MODEL
CONSTRUCTION
82. Artistic direction
Veilbound entities should use a detailed Minecraft-compatible anime fantasy aesthetic.

The visual style should exist between traditional Minecraft geometry and articulated anime
character models.

[T18-P0974]
Models should retain:

- Recognizable Minecraft-compatible geometry.
- Pixel-based textures.
- Clearly defined silhouettes.
- Angular construction.
- Three-dimensional clothing and accessories.
- Stylized supernatural anatomy.

Models should avoid:

- Basic vanilla mob recolors.
- Entirely flat character skins.
- Photorealistic textures.
- Excessively smooth realistic human models.
- Single-cuboid hair.
- Painted-on armor that should have physical depth.
- Painted-on wings, horns, masks or tails.
- Excessive particle effects used to conceal poor geometry.

A model should remain recognizable with all supernatural effects disabled.

VFX should enhance an already recognizable model.

83. Model coordinate system
Use a consistent model coordinate system throughout the mod.

- One Minecraft block corresponds to 16 model units.
- The root origin represents the entity's ground-level center.
- Positive vertical coordinates represent height above the root in the design specification.
- Convert coordinates to the actual Minecraft rendering convention within the model
      implementation.
- Every independently animated component must possess a defined local pivot.

Document both visual dimensions and gameplay collision dimensions.

Visual appendages, clothing, hair, spiritual wings and decorative effects must not automatically
expand the entity's collision box.

Do not change collision dimensions solely because a model becomes more detailed.

84. Standard humanoid construction
Create a reusable articulated humanoid foundation.

[T18-P0975]
The default humanoid should have a height of approximately 32 model units, equivalent to two
blocks.

Recommended initial proportions:

                           Componen Dimensions in model
                                 t               units
                           Head      8×8×8
                           Torso     8 × 11 × 5
                           Pelvis    7×3×5
                           Upper arm 3.5 × 6 × 3.5
                           Forearm   3×5×3
                           Hand      3×2×3
                           Upper leg 3.8 × 6 × 4
                           Lower leg 3.5 × 6 × 3.5
                           Foot      3.5 × 2.5 × 5

These are component construction dimensions rather than additive height measurements. Joint
overlap and pivot placement must produce the intended overall height.

Individual characters should modify these proportions.

Do not give every humanoid the exact same body shape.

85. Humanoid model hierarchy
Use the following conceptual hierarchy:

  None
  root
  ├── pelvis
  │       ├── left_upper_leg
  │       │   └── left_lower_leg
  │       │       └── left_foot
  │       ├── right_upper_leg
  │       │   └── right_lower_leg
  │       │       └── right_foot
  │       └── torso
  │           ├── neck
  │           │   └── head

[T18-P0976]
  │            │         ├── face
  │            │         ├── eyes
  │            │         ├── hair
  │            │         └── head_accessories
  │            ├── left_shoulder
  │            │    └── left_upper_arm
  │            │         └── left_forearm
  │            │              └── left_hand
  │            ├── right_shoulder
  │            │    └── right_upper_arm
  │            │         └── right_forearm
  │            │              └── right_hand
  │            ├── clothing
  │            ├── back_accessories
  │            └── chest_effect_origin
  ├── ground_effect_origin
  └── manifestation_root

Extend this hierarchy for individual characters.

Hair sections, capes, coat panels, waist sashes, tails and supernatural manifestations must use
their own attachment points.

Avoid attaching independently moving components directly to the global root when they should
follow a body part.

86. Geometry construction rules
Use a combination of:

- Standard cuboids.
- Rotated cuboids.
- Tapered geometry.
- Custom polygonal meshes.
- Segmented appendages.
- Procedural geometry.
- Layered surface meshes.

Use cuboids for the majority of ordinary physical anatomy.

[T18-P0977]
Use custom geometry where cuboids cannot adequately represent:

- Hollow masks.
- Horns.
- Hair spikes.
- Curved armor.
- Skeletal ribs.
- Claws.
- Fins.
- Wings.
- Spiritual weapons.
- Energy manifestations.

Avoid creating hundreds of tiny cuboids to approximate a simple curved shape when a
lightweight custom mesh would be more appropriate.

87. Facial construction
Humanoid characters must possess individual facial textures.

Use:

- Character-specific eye shapes.
- Distinct eyebrow positions.
- Character-specific facial markings.
- Appropriate hairlines.
- Individual skin palettes.
- Defined mouths.
- Subtle nose and jaw shading.

Major humanoid characters should use a minimum facial texture allocation of approximately 16
× 16 pixels.

Use higher facial texture allocation where required by the selected texture atlas.

Do not use ordinary Minecraft player faces with different hair colors.

Physical facial accessories such as masks, glasses and forehead protectors must be modeled
separately.

Eye illumination should use an independent emissive mask where applicable.

88. Hair construction
Hair must contribute to the character's three-dimensional silhouette.

[T18-P0978]
Construct hair using:

- A fitted base layer.
- Primary hair masses.
- Secondary angular sections.
- Individual prominent spikes or strands.
- Optional animated long sections.

Use approximately:

- 4–8 sections for simple hairstyles.
- 8–16 sections for detailed hairstyles.
- 12–24 sections for major spiked hairstyles.

These are recommended complexity budgets.

Do not create every hair strand as an individual mesh.

Use darker colors near roots and overlapping sections, midtones across the main surfaces and
restrained highlights along exposed edges.

89. Clothing construction
Clothing must have physical thickness.

Use separate geometry for:

- Jackets.
- Robes.
- Coats.
- Capes.
- Shoulder guards.
- Armor plates.
- Collars.
- Waist sashes.
- Skirts.
- Loose trousers.
- Gloves.
- Boots.

Recommended clothing surface offset is approximately 0.2–0.6 model units from the underlying
body, depending on material thickness.

Long garments should use segmented panels with independent pivots.

[T18-P0979]
Avoid excessive clipping during:

- Running.
- Crouching.
- Jumping.
- Flying.
- Casting.
- Weapon attacks.

90. Texture standards
Recommended texture resolutions:

                                 Entity type        Texture resolution
                          Small ordinary creature 64 × 64
                          Detailed ordinary enemy 128 × 128
                          Humanoid anime NPC 128 × 128
                          Major humanoid boss 128 × 128 or 256 × 256
                          Large creature          128 × 128 or 256 × 256
                                                  Separate dedicated
                          Complex manifestation
                                                  atlas

Use original textures.

Textures should include:

- Base color.
- Material shading.
- Local surface details.
- Ambient-style shading.
- Emissive masks where applicable.
- Transparency masks where applicable.

Preserve pixel clarity.

Avoid stretching a low-resolution texture across a large model surface.

Provide deliberate UV allocation for faces, masks, armor and other visually important
components.

Do not reuse mirrored UVs where asymmetric details are essential to character identity.

91. Material architecture

[T18-P0980]
Support the following material categories.

Physical opaque material

Used for:

- Skin.
- Cloth.
- Stone.
- Bone.
- Metal.
- Physical armor.
- Ordinary hair.

Emissive material

Used for:

- Illuminated eyes.
- Spiritual markings.
- Internal cores.
- Magical fractures.
- Activated technique markings.

Emissive areas must not cause the entire model to render at maximum brightness.

Translucent supernatural material

Used for:

- Susanoo.
- Spiritual armor.
- Water formations.
- Wind bodies.
- Quincy wings.
- Energy manifestations.

Use layered opacity and appropriate depth handling.

Procedural energy material

Used for:

- Flames.
- Ki auras.

[T18-P0981]
- Spiritual currents.
- Lightning.
- Atmospheric pressure.
- Spatial distortion.
- Internal supernatural formations.

Reuse the existing procedural shader infrastructure where appropriate.

92. Animation framework
Create reusable animation controllers capable of blending:

- Idle.
- Locomotion.
- Looking.
- Casting.
- Attacking.
- Defending.
- Recoil.
- Transformation.
- Flight.
- Swimming.
- Defeat.

Use animation layers so that head tracking, movement and casting can coexist where
appropriate.

Recommended priority:

   1. Defeat.
   2. Transformation.
   3. Major technique animation.
   4. Defensive reaction.
   5. Ordinary attack.
   6. Movement.
   7. Idle.

Technique animations must follow actual server-authoritative casting states.

Do not introduce a separate visual attack timer that can become desynchronized from the
gameplay attack.

93. Animation timing

[T18-P0982]
Recommended initial animation lengths:

                                     Animation           Duration
                                                       40–80
                              Idle breathing loop
                                                       ticks
                                                       20–30
                              Walking cycle
                                                       ticks
                                                       12–18
                              Running cycle
                                                       ticks
                                                       10–18
                              Ordinary melee animation
                                                       ticks
                              Hit reaction             4–8 ticks
                              Defensive reaction       6–12 ticks
                                                       30–60
                              Transformation
                                                       ticks
                                                       20–40
                              Defeat
                                                       ticks

Actual technique startup and release timing must follow the corresponding gameplay profile.

Use animation interpolation between keyframes.

Avoid instantaneous limb rotation changes.

94. Secondary motion
Support lightweight secondary motion for:

- Hair.
- Cloth.
- Capes.
- Waist sashes.
- Tails.
- Floating ornaments.
- Spiritual tendrils.

Secondary motion should respond to:

- Movement velocity.
- Direction changes.
- Acceleration.
- Falling.
- Flight.
- Casting motion.

[T18-P0983]
Use bounded procedural movement rather than requiring expensive full physics simulation.

95. Technique attachment points
Every entity must define the attachment points required by its abilities.

Examples:

  None
  hand_left
  hand_right
  palm_left
  palm_right
  fist_left
  fist_right
  weapon_grip
  weapon_tip
  mouth
  mask_front
  forehead
  chest_core
  back_center
  shoulder_left
  shoulder_right
  foot_left
  foot_right
  ground_center
  manifestation_hand_left
  manifestation_hand_right

Technique VFX must follow the animated attachment point.

Do not spawn every effect at the entity's center.

Server-side gameplay origins and client-side visual origins must remain consistent.

96. Shared humanoid asset strategy
Reuse the underlying humanoid animation architecture where appropriate.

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

[T18-P0996]
- Segmented chest armor.
- Curved abdominal armor.
- Separate shoulder guards.
- Arm guards.
- Fitted undersuit.
- Armored boots.
- Single-eye scouter.

Create at least three visual head variants:

- Smooth-headed humanoid alien.
- Short-horned alien.
- Angular reptilian alien.

The scouter must include a physical earpiece and translucent lens.

Palette

- Armor cream: #E5DDC4
- Armor gold: #A88B4D
- Undersuit: #292C38
- Armor shadow: #656575
- Scouter green: #64E6A0

Use individual skin palettes for each species.

Animation

- Military-style idle.
- Controlled flight.
- One-handed Ki Blast casting.
- Short aerial acceleration.
- Scouter remains attached to the head.

106. Piccolo — Namek Warden
Dimensions

- Height: 2.35 blocks.
- Shoulder width: 0.85 blocks.
- Texture: 256 × 256.

Head

[T18-P0997]
Construct:

- Angular green head.
- Pointed ears.
- Two forehead antennae.
- Pronounced brow.
- Narrow dark eyes.
- Separate white turban.

Antennae should use two or three connected angular sections.

Body

Construct:

- Purple training garment.
- Segmented arm details.
- Blue waist sash.
- Loose purple trousers.
- Brown pointed footwear.
- Broad white shoulder cape.
- Long segmented rear cape.

The cape should be constructed from several connected panels.

Palette

- Skin green: #65A947
- Skin shadow: #39743A
- Arm details: #C98E91
- Purple clothing: #5B397C
- Blue sash: #3764A1
- Cape white: #EAE8E0

Animation

- Upright, composed idle.
- Arms-crossed idle variation.
- Cape follows movement and flight.
- Special Beam Cannon uses a two-finger forehead charging pose.
- The casting origin follows the extended fingers during release.

107. Captain Ginyu

[T18-P0998]
Dimensions

- Height: 2.3 blocks.
- Shoulder width: 0.95 blocks.
- Texture: 128 × 128 or 256 × 256.

Head

Construct:

- Broad purple head.
- Two prominent black horns.
- Angular jaw.
- Heavy brow.
- Distinct facial lines.
- Separate scouter.

Horns must be three-dimensional tapered geometry.

Body

Construct:

- Broad armored chest.
- Layered abdominal armor.
- Large shoulder guards.
- Dark fitted undersuit.
- Arm guards.
- Armored boots.

Palette

- Purple skin: #9C75B4
- Skin shadow: #63477F
- Horn black: #1B1B22
- Armor cream: #E5DDC4
- Armor gold: #B79B5C
- Undersuit: #252633

Animation

Use exaggerated character-specific combat poses.

Include:

[T18-P0999]
- Wide-legged idle.
- Dramatic arm movements.
- Strong torso rotation.
- Controlled flight.
- Solar Flare hand placement near the face.

Do not introduce body-swapping behavior.

108. Frieza Force Commander
Dimensions

- Height: 1.9 blocks.
- Shoulder width: 0.65 blocks.
- Tail length: 1.8 blocks.
- Texture: 256 × 256.

Character reference

Use a sleek final-form Frieza-inspired alien appearance.

Geometry

Construct:

- Smooth angular head.
- Purple crown-like cranial plate.
- Narrow eyes.
- Small facial markings.
- White bio-armored torso.
- Purple chest plate.
- Segmented forearms.
- Smooth armored legs.
- Three-dimensional feet.
- Long articulated tail.

The tail should contain approximately eight to twelve segments.

Taper the tail toward its tip.

Palette

- Bio-armor white: #E7E5E9
- Bio-armor shadow: #AAA6B4

[T18-P1000]
- Purple plates: #7743A6
- Purple highlight: #B378D9
- Eye red: #B92D46

Materials

Purple plates use restrained reflective-style shading.

Do not make the entire physical body emissive.

Animation

- Relaxed upright idle.
- Tail slowly curves behind the body.
- Controlled hovering.
- Finger-directed ranged attacks.
- Disc casting uses an elevated hand.
- Tail responds to rapid flight.

109. Legendary Saiyan
Character reference

Use a Dragon Ball Super Broly-inspired appearance.

Dimensions
                                                 Visual        Shoulder
                              Form
                                                 height          width
                     Base                     2.35 blocks   0.95 blocks
                     Super Saiyan             2.45 blocks   1.05 blocks
                     Legendary Super
                                              2.85 blocks   1.35 blocks
                     Saiyan

These visual dimensions do not automatically change gameplay collision.

Base geometry

Construct:

- Broad articulated humanoid body.
- Individual facial texture.
- Long angular black hair.
- Dark trousers.

[T18-P1001]
- Green waist covering.
- Arm guards.
- Leg accessories.
- Layered footwear.

Use approximately 12–18 major hair sections.

Super Saiyan geometry

Replace the base hair with approximately 16–20 upward-facing golden sections.

Increase the hair silhouette.

Change eye appearance and aura.

Retain recognizable clothing.

Legendary Super Saiyan geometry

Use a separate expanded body profile.

Construct:

- Broader torso.
- Larger shoulders.
- Enlarged arms.
- More pronounced upper-leg geometry.
- Approximately 18–24 green-gold hair sections.
- Larger waist-covering silhouette.

Do not uniformly scale the entire base model.

Adjust proportions individually.

Palette

- Base hair: #17171C
- Skin: #D7A486
- Trousers: #3C3744
- Waist covering: #5E9B46
- Super Saiyan gold: #F4D65C
- Legendary hair: #B6E85C
- Legendary aura: #80F44D

Animation

[T18-P1002]
Base:

- Heavy breathing.
- Powerful grounded movement.
- Controlled Ki Flight.

Super Saiyan:

- Faster movement.
- Stronger forward combat posture.
- Increased aura movement.

Legendary Super Saiyan:

- Wider stance.
- Heavy upper-body motion.
- Large casting gestures.
- Pronounced transformation animation.

Use layered procedural Ki auras.

Do not conceal the physical model inside an opaque energy sphere.

110. Angel
Character reference

Use a Whis-inspired appearance.

Dimensions

- Height: 2.65 blocks.
- Shoulder width: 0.65 blocks.
- Texture: 256 × 256.

Head

Construct:

- Slender pale-blue head.
- Refined facial texture.
- Narrow eyes.
- Tall white swept-up hairstyle.
- Approximately 8–12 angular hair sections.

[T18-P1003]
Clothing

Construct:

- Long maroon ceremonial robe.
- Black central garment panel.
- Blue geometric garment details.
- White and orange decorative accents.
- Separate lower robe panels.
- Long sleeves.
- Cyan neck ring.

The neck ring should use a lightweight curved mesh rather than a flat texture.

Staff

Construct:

- Long dark shaft.
- Metallic decorative sections.
- Circular upper ornament.
- Suspended central sphere.

Palette

- Skin: #9ED6E4
- Hair: #E9EDF3
- Maroon: #783B58
- Black garment: #24242D
- Blue details: #5C9BBE
- Neck ring: #72E3F2

Animation

- Calm upright posture.
- Minimal unnecessary motion.
- Smooth hovering.
- Precise hand movements.
- Subtle automatic evasion animation.
- Robe follows movement without excessive flapping.

Use restrained silver and cyan effects.

[T18-P1004]
PART XVIII — FULLBRING ENTITY
BLUEPRINTS
111. Badge Echo
Dimensions

- Height: 2.0 blocks.
- Texture: 128 × 128.

Geometry

Construct:

- Incomplete humanoid silhouette.
- Partially separated torso sections.
- Simplified facial geometry.
- Fragmented badge-shaped chest core.
- Semi-transparent limbs.
- Six to eight floating spiritual fragments.

Use small physical gaps between selected body sections.

Palette

- Dark spirit: #202C2A
- Emerald: #54C79C
- Pale green: #A8E7C9
- Core white: #D9FFF0

Materials

Use layered translucent surfaces with a darker inner body.

Avoid rendering the entity as an almost invisible transparent player.

Animation

- Subtle silhouette fluctuation.
- Slightly delayed limb motion.
- Floating fragments orbit the torso.
- Bringer Light movement produces a brief green afterimage.

[T18-P1005]
112. Hollow Swordsman
Dimensions

- Height: 2.35 blocks.
- Shoulder width: 0.8 blocks.
- Texture: 128 × 128.

Geometry

Construct:

- Tall dark humanoid body.
- Fragmented ivory facial mask.
- Torn spiritual coat.
- Separate coat panels.
- Arm wraps.
- Long spiritual sword.
- Recessed spiritual markings.
- Small floating weapon fragments.

Use a blade length of approximately 1.3 blocks.

Palette

- Body black: #18191E
- Cloth gray: #30343A
- Mask ivory: #DAD7C8
- Emerald: #4BCFA3
- Crimson: #B93C51

Animation

- Forward sword-ready posture.
- Distinct two-handed and one-handed poses where applicable.
- Coat follows movement.
- Crescent Fang originates from the animated blade.
- Bringer Light produces short directional afterimages.

113. Mantle Warden
Dimensions

[T18-P1006]
- Height: 2.8 blocks.
- Shoulder width: 1.15 blocks.
- Texture: 256 × 256.

Geometry

Construct:

- Dark humanoid core.
- Layered white chest armor.
- Angular shoulder plates.
- Segmented forearm armor.
- Reinforced lower-leg armor.
- Recessed emerald chest core.
- Large spiritual blade.
- Four to six independently animated mantle panels.

Armor should appear layered and partially spiritual.

Palette

- Physical black: #181C21
- Armor white: #DDE7E3
- Armor shadow: #859D97
- Emerald: #40C89A
- Core mint: #B4FFE1

Animation

- Upright guardian posture.
- Heavy but controlled sword movement.
- Mantle follows movement.
- Cross Fang uses the corresponding crossed attack pose.
- Phase II increases internal illumination.

The armor is NPC-exclusive.

Do not create a new player Fullbring armor progression.

[T18-P1007]
PART XIX — OBSERVATORY ENTITY
BLUEPRINTS
114. Observatory Sentinel
Dimensions

- Visual height: 2.8 blocks.
- Maximum width: 1.4 blocks.
- Hover offset: approximately 0.3 blocks.
- Texture: 128 × 128.

Geometry

Construct:

- Angular floating head.
- Recessed cyan eye.
- Central stone torso shell.
- Spherical spatial core.
- Detached shoulder plates.
- Floating forearm assemblies.
- Geometric hands.
- Segmented lower-body fragments.
- Two rotating spatial rings.
- Four to six orbiting stone fragments.

The entity should not require ordinary humanoid legs.

Palette

- Dark stone: #242B36
- Metallic gray: #495363
- Engraved cyan: #54D5EC
- Core white: #C6FAFF
- Spatial blue: #466EBD

Animation

- Constant controlled hovering.
- Small independent armor movement.
- Rings rotate at different speeds.

[T18-P1008]
- Arms align toward the target during casting.
- Core brightness increases before attack release.

115. Parallax Keeper
Dimensions

- Visual height: 4.6 blocks.
- Maximum width: 3.2 blocks.
- Texture: 256 × 256.

Geometry

Construct:

- Large floating angular head.
- Recessed central eye.
- Massive torso shell.
- Central spherical spatial core approximately 0.9 blocks in diameter.
- Six to eight surrounding armor plates.
- Detached shoulder assemblies.
- Two articulated floating arms.
- Large geometric hands.
- Three independently rotating spatial rings.
- Eight to twelve orbiting fragments.

The chest shell must open or separate during the exposed state.

Palette

- Dark metal: #242735
- Stone gray: #424958
- Cyan: #4FD7E9
- Violet: #9A70E6
- Core white: #E0F7FF
- Portal interior: #101326

Materials

Use layered portal material inside the central core.

The shield should consist of translucent geometric surfaces and moving spatial patterns.

Shielded state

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

[T18-P1018]
- Detached forearm armor.
- Translucent hands.
- Segmented leg armor.
- Six curved atmospheric ribbons.
- Large rotating pressure ring behind the torso.

The armor should appear suspended around an invisible atmospheric body.

Palette

- Pale stone: #D2D9D5
- Stone shadow: #879F9E
- Atmospheric mint: #A1E8D5
- Wind cyan: #78D2DE
- Core white: #F1FFFF

Materials

Use opaque ceremonial armor.

Use translucent atmospheric surfaces.

Use procedural flow textures with apparent internal depth.

Animation

- Constant controlled hovering.
- Armor sections rotate slightly around their attachment points.
- Atmospheric ribbons respond to movement.
- Pressure ring rotates behind the torso.
- Wind attacks originate from palms or atmospheric core as appropriate.

Phase appearance

Phase I:

- Stable airflow.
- Single rear pressure ring.

Phase II:

- Faster ring movement.
- Increased limb currents.

Phase III:

[T18-P1019]
- Multiple layered pressure rings.
- Wider atmospheric ribbons.
- More pronounced core turbulence.

Do not add permanent tornado damage merely because decorative vortex geometry is present.

PART XXII — SOUL REAPER SPIRIT
BLUEPRINTS
124. Zangetsu
Character reference

Use the original Old Man Zangetsu appearance from the pre-Fullbring storyline.

Dimensions

- Height: 2.2 blocks.
- Shoulder width: 0.7 blocks.
- Texture: 256 × 256.

Geometry

Construct:

- Angular mature humanoid head.
- Long dark hair.
- Separate rear hair sections.
- Dark facial hair.
- Physical tinted glasses.
- High-collared black coat.
- Long segmented coat panels.
- Layered inner garments.
- Dark footwear.

Use approximately eight to twelve major hair sections.

Palette

[T18-P1020]
- Hair: #252329
- Coat black: #16161C
- Inner cloth: #30303A
- Skin: #C7A58F
- Glasses: #54434D
- Spiritual blue: #85C6E5

Animation

- Composed upright idle.
- Restrained head movement.
- Deliberate sword attacks.
- Coat movement during Flash Step.
- Minimal unnecessary aura.

125. Bankai Trial Spirit
Dimensions

- Height: approximately 2.1 blocks.
- Texture: 256 × 256.

Character identity

Preserve the actual spirit identity established by the Soul Reaper implementation.

Where the encounter represents the same Zangetsu spirit, reuse its recognizable face and hair
rather than inventing an unrelated character.

Geometry

Enhance the appropriate existing model with:

- More defined dark spiritual clothing.
- Separate flowing coat panels.
- Original Bankai sword geometry.
- Dark red clothing accents where appropriate.
- Restrained black spiritual currents.

Palette

- Black: #121217
- Cloth gray: #292830
- Dark crimson: #792637

[T18-P1021]
- Spiritual highlight: #C2D7E3

Animation

Use faster and more precise sword movement than the earlier Shikai trial.

Flash Step should produce short spiritual afterimages.

The model must remain consistent with the original Bankai storyline.

126. Inner Hollow
Character reference

Use a White Ichigo-inspired appearance from the original Hollowfication storyline.

Dimensions

- Height: 2.0 blocks.
- Shoulder width: 0.72 blocks.
- Texture: 256 × 256.

Geometry

Construct:

- Angular youthful humanoid head.
- Short spiked white hair.
- Dark eye regions.
- Luminous yellow irises.
- White spiritual robe.
- Dark inverted clothing accents.
- Segmented robe panels.
- Original spiritual sword.

Use approximately 10–14 major hair sections.

Palette

- Skin: #E5E2DD
- Hair: #F2F0EC
- Eye region: #15141B
- Iris: #E6BD54
- Robe white: #DDDDE2

[T18-P1022]
- Dark cloth: #24232B
- Spiritual crimson: #AD2E43

Animation

- Asymmetric aggressive idle.
- Pronounced torso rotation.
- Fast sword movements.
- Forward-leaning movement.
- Black and crimson spiritual casting effects.

Do not introduce Thousand-Year Blood War transformations.

127. Combined Zanpakutō Spirit
Character reference

Use the combined Tensa Zangetsu and Inner Hollow identity associated with the original Final
Getsuga Tenshō training.

Dimensions

- Height: 2.15 blocks.
- Shoulder width: 0.75 blocks.
- Texture: 256 × 256.

Geometry

Construct:

- Individual angular face.
- Dark hair with contrasting pale elements.
- Layered dark spiritual clothing.
- Partial Hollow-inspired facial geometry.
- Long flowing garment sections.
- Original concentrated Bankai-style sword.
- Subtle spiritual material surrounding the body.

The model should communicate a unified spirit rather than two characters physically attached
together.

Palette

- Hair black: #19191F

[T18-P1023]
- Pale accents: #DAD9DD
- Clothing: #14141B
- Crimson: #782338
- Spiritual black: #08090F
- Energy edge: #777C9B

Animation

Use precise controlled movement with occasional aggressive acceleration.

Garment panels and spiritual material follow sword movement.

Do not use True Shikai, True Bankai or later storyline designs.

PART XXIII — QUINCY ENTITY
BLUEPRINTS
128. Quincy Skeleton
Dimensions

- Height: 2.05 blocks.
- Texture: 128 × 128.

Geometry

Construct:

- Pale skeletal body.
- Angular skull.
- Articulated jaw.
- Open rib cage.
- Blue spiritual joint connectors.
- White ceremonial shoulder cloth.
- Blue waist sash.
- Geometric spiritual bow.

Palette

[T18-P1024]
- Bone: #DEDCD1
- Bone shadow: #9FA8AC
- Uniform white: #E5E9EF
- Quincy blue: #4B9BDF
- Energy cyan: #91E8FF

Animation

Use a dedicated bow-drawing animation.

The bow and spiritual arrow must follow the animated hands.

Do not use an ordinary vanilla wooden bow model.

129. Quincy Archer
Dimensions

- Height: 2.05 blocks.
- Shoulder width: 0.65 blocks.
- Texture: 128 × 128.

Geometry

Construct:

- Individual humanoid head.
- Fitted white ceremonial coat.
- Blue chest accents.
- Separate coat panels.
- Gloves.
- Narrow boots.
- Small shoulder cape.
- Large geometric spiritual bow.

Palette

- Uniform white: #E6EAF0
- Blue trim: #477FB8
- Dark interior: #263D58
- Energy cyan: #85E7FF

Animation

[T18-P1025]
- Narrow ranged-combat stance.
- Full bow-drawing pose.
- Hirenkyaku produces short blue-white movement trails.
- Arrow Rain uses the established overhead spiritual formation.

130. Quincy Striker
Dimensions

- Height: 2.1 blocks.
- Shoulder width: 0.8 blocks.
- Texture: 128 × 128.

Geometry

Construct:

- Individual humanoid face.
- Short fitted white combat coat.
- Dark blue forearm guards.
- Segmented gloves.
- Angular shoulder details.
- Fitted trousers.
- Reinforced boots.

Palette

- White: #E5E8ED
- Navy: #273D62
- Blue: #4E9FE1
- Arterie glow: #A3EDFF

Animation

- Forward combat stance.
- Rapid directional movement.
- Blut Arterie produces branching illuminated arm markings.
- Reinforced attacks use pronounced upper-body movement.

131. Quincy Defender
Dimensions

[T18-P1026]
- Height: 2.3 blocks.
- Shoulder width: 1.0 block.
- Texture: 128 × 128.

Geometry

Construct:

- Heavy white chest armor.
- Large geometric shoulder plates.
- Reinforced forearms.
- Layered waist armor.
- Thick boots.
- Angular helmet or facial covering.
- Branching spiritual markings.

Palette

- Armor white: #DCE5EF
- Armor shadow: #92A7BF
- Navy: #253E64
- Vene glow: #69C9FF

Animation

- Broad defensive stance.
- Controlled heavy movement.
- Blut Vene forms the established protective shell.
- Defensive impacts illuminate the branching markings.

Do not permanently display an active defensive shell.

132. Reishi Temple Guardian
Dimensions

- Base height: 2.2 blocks.
- Shoulder width: 0.8 blocks.
- Vollständig wingspan: approximately 4.5 blocks.
- Texture: 256 × 256.

Base geometry

Construct:

[T18-P1027]
- Individual humanoid face.
- Elaborate white ceremonial uniform.
- Long segmented coat.
- Blue and silver trim.
- Reinforced gloves.
- Geometric spiritual bow.

Vollständig geometry

Add:

- Two spiritual wing assemblies.
- Five to seven geometric segments per wing.
- Floating geometric halo.
- Layered blue-white spiritual bow.
- Branching spiritual markings.
- Animated spiritual currents.

The wings must not resemble ordinary feathered bird wings.

Use geometric segmented spiritual surfaces.

Palette

- White: #EDF1F5
- Silver: #B0C1D1
- Quincy blue: #4A91D5
- Energy cyan: #8EEAFF
- Core white: #F3FFFF

Animation

Base:

- Controlled bow combat.
- Hirenkyaku movement.
- Defensive and offensive reinforcement poses.

Vollständig:

- Wings unfold through a dedicated transformation animation.
- Halo appears above the head.
- Wings respond to movement.
- Spiritual bow expands.

[T18-P1028]
Do not introduce flight solely because wings are visible.

133. Senbonzakura Captain
Character reference

Use Byakuya Kuchiki's original captain appearance.

Dimensions

- Height: 2.1 blocks.
- Shoulder width: 0.7 blocks.
- Texture: 256 × 256.

Head

Construct:

- Refined angular face.
- Long dark hair.
- Separate side and rear hair sections.
- White ornamental hair accessories.

Clothing

Construct:

- White scarf with independently animated ends.
- Black Soul Reaper robe.
- White captain's coat.
- Layered sleeves.
- Loose black trousers.
- Traditional footwear.
- Elegant spiritual sword.

Palette

- Hair: #20212A
- Skin: #D9B8A4
- Robe black: #17181E
- Coat white: #E8E8E6
- Scarf: #F0F0EB
- Senbonzakura pink: #F0A4CE

[T18-P1029]
Animation

Use restrained elegant movement.

The scarf and coat respond independently to Flash Step.

Preserve the existing Senbonzakura Kageyoshi geometry and VFX.

Do not replace the established technique with a new generic pink particle attack.

134. Raikōben Captain
Character reference

Use Soi Fon's original captain appearance.

Dimensions

- Height: 1.85 blocks.
- Shoulder width: 0.6 blocks.
- Texture: 256 × 256.

Head

Construct:

- Individual narrow facial texture.
- Short dark hair.
- Two tied rear hair sections.
- Distinctive hair ornaments.

Clothing

Construct:

- Sleeveless black combat garment.
- White waist sash.
- Arm accessories.
- Fitted lower garments.
- Traditional footwear.
- Captain garment where appropriate.

Bankai manifestation

[T18-P1030]
Use the established fictional golden Jakuhō Raikōben model.

It should include:

- Large elongated golden spiritual body.
- Dark decorative bands.
- Angular spiritual ornamentation.
- Dedicated arm attachment.
- Spiritual illumination during charging.

Do not substitute a real-world weapon model.

Palette

- Hair: #22232B
- Clothing: #17181D
- White fabric: #E5E3DD
- Gold: #D5A94E
- Gold shadow: #87682E
- Spiritual highlight: #FFF0AF

Animation

- Compact combat stance.
- Rapid movement.
- Precise hand gestures.
- Dedicated Bankai manifestation pose.
- Clear startup and recovery animations.

135. Zabimaru Lieutenant
Character reference

Use Renji Abarai with the original Hihiō Zabimaru Bankai.

Dimensions

- Height: 2.2 blocks.
- Shoulder width: 0.8 blocks.
- Texture: 256 × 256.

Humanoid geometry

Construct:

[T18-P1031]
- Angular face.
- Distinctive forehead markings.
- Long red hair tied behind the head.
- Independently animated ponytail.
- Black Soul Reaper robe.
- White waist sash.
- Spiritual sword.
- Layered robe panels.

Bankai geometry

Construct a dedicated articulated skeletal serpent.

Include:

- Large ivory serpent skull.
- Angular upper jaw.
- Independently animated lower jaw.
- Recessed eyes.
- Segmented skeletal body.
- Crimson spiritual connections between segments.
- Fur mantle attached to the caster.
- Dedicated wrist or weapon attachment.

Use a reusable bone segment mesh.

Recommended initial segment count: 12–18, adjusted to the actual ability geometry.

Use spline-based movement so the serpent follows a continuous curved path.

Do not create a chain of unrelated floating skulls.

Palette

- Hair crimson: #B9383C
- Hair shadow: #70252F
- Robe black: #19191F
- Sash white: #E6E4DB
- Bone ivory: #DDD2B7
- Spiritual crimson: #C4384D
- Fur: #9A8270

Animation

- Ponytail follows movement.

[T18-P1032]
- Serpent segments follow the animated casting path.
- Jaw opens during beam charging.
- Body curves during sweeping attacks.
- Bankai retracts or disappears cleanly when deactivated.

Do not introduce Sōō Zabimaru.

136. Hyōrinmaru Captain
Character reference

Use Tōshirō Hitsugaya with original Daiguren Hyōrinmaru.

Dimensions

- Height: 1.7 blocks.
- Shoulder width: 0.55 blocks.
- Manifested wingspan: approximately 4 blocks.
- Texture: 256 × 256.

Humanoid geometry

Construct:

- Individual youthful facial texture.
- Short white spiked hair.
- Teal eyes.
- Black Soul Reaper clothing.
- White captain's coat.
- Dark spiritual sword.
- Separate coat panels.

Use approximately 10–14 angular hair sections.

Bankai geometry

Construct:

- Two crystalline ice wings.
- Four to six major crystalline sections per wing.
- Segmented ice tail.
- Ice formations around the arms and legs.
- Three floating ice flowers.
- Crystalline weapon details.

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

[T18-P1042]
Animation

- Stable idle posture.
- Small impact recoil.
- Brief core illumination during qualifying attacks.
- Return to original pose.

Preserve the existing damage readout and practice mechanics.

145. Remaining summoned entities
For every remaining registered summon, create an individual model blueprint using the same
structure as the preceding entries.

Document:

- Exact existing entity identifier.
- Owner ability.
- Physical dimensions.
- Geometry.
- Texture.
- Material layers.
- Attachment points.
- Animation hierarchy.
- Lifetime appearance.
- Activation appearance.
- Cleanup appearance.

Do not invent additional summons to satisfy this requirement.

146. Remaining non-hostile NPCs
For every verified existing merchant, trainer, quest NPC or passive supernatural inhabitant,
create an individual appearance blueprint.

Each must possess:

- Distinctive face.
- Distinctive hairstyle or head geometry.
- Clothing appropriate to its role.
- Relevant equipment.
- Individual idle posture.
- Interaction animation.

[T18-P1043]
Do not reuse a single generic humanoid texture across every non-hostile NPC.

PART XXVII — TECHNICAL MODEL
IMPLEMENTATION
147. Asset organization
Inspect the actual project architecture before selecting the final asset format.

Recommended conceptual organization:

  None
  client/
     entity/
          model/
           common/
           elemental/
           hollow/
           ki/
           fullbring/
           spatial/
           soul_reaper/
           quincy/
           gravity/
           sharingan/
           summon/
          renderer/
          animation/
          material/
          attachment/
          preview/

  resources/
     assets/
          <mod_namespace>/

[T18-P1044]
          textures/
             entity/
             manifestation/
             emissive/
          shaders/
          animations/
          models/

Adapt these paths to the existing mod namespace and implementation.

Do not introduce a parallel asset architecture if equivalent infrastructure already exists.

148. Model implementation strategy
Use the most appropriate supported rendering method for each component.

Physical humanoid anatomy

Use reusable articulated model parts.

Hair and clothing

Use separate model parts or lightweight custom meshes.

Skeletal creatures

Use dedicated bone geometry with actual gaps.

Large organic appendages

Use segmented meshes and hierarchical transforms.

Spiritual manifestations

Use procedural or custom meshes with appropriate shader materials.

Atmospheric and spatial constructs

Use layered procedural geometry and existing material infrastructure.

Do not force every entity into the same model construction method.

[T18-P1045]
149. External model libraries
Do not introduce GeckoLib or another external animation dependency automatically.

First determine:

- Existing Minecraft version.
- Mod loader.
- Existing rendering architecture.
- Existing animation infrastructure.
- Compatibility requirements.
- Performance implications.

If the existing infrastructure can support the required models and animations, extend it.

If an external dependency would materially improve implementation, document the justification
before introducing it.

150. Animation state synchronization
Synchronize only the authoritative information required to reproduce the visual state.

Examples:

- Active animation identifier.
- Animation start tick.
- Animation progress.
- Active technique.
- Transformation state.
- Boss phase.
- Relevant target direction.
- Manifestation state.
- Material variant.

Do not synchronize individual vertices or complete rendered meshes.

Interpolate animation locally.

151. Attachment synchronization
Technique origins must remain consistent between gameplay and rendering.

When the server cannot evaluate a client-only animated model:

[T18-P1046]
- Define an authoritative logical attachment position.
- Calculate it from entity position, rotation and casting state.
- Align the client animation to that position.
- Allow minor cosmetic offsets without changing gameplay hit detection.

Do not allow visually displaced projectiles to contradict their actual gameplay origin.

152. Translucent rendering
Translucent spiritual models require deliberate render ordering.

Avoid:

- Incorrect overlapping transparency.
- Invisible internal geometry.
- Entire manifestations becoming opaque.
- Spiritual surfaces obscuring the caster unnecessarily.
- Flickering overlapping surfaces.
- Uncontrolled depth conflicts.

Separate physical geometry, translucent surfaces and emissive effects into appropriate
rendering passes.

Reuse existing shader functionality.

153. Procedural VFX integration
Use the established Veilbound VFX quality benchmark.

Energy manifestations should support:

- Multiple depth layers.
- Animated internal material movement.
- Distinct inner and outer surfaces.
- Procedural flow.
- Controlled distortion.
- Animated emissive edges.
- Geometry that follows the model's attachment points.

Do not use a single billboard particle as the primary representation of a major spiritual
manifestation.

154. Model performance

[T18-P1047]
Cache static geometry.

Reuse shared textures and model families.

Use distance-based reduction for:

- Decorative particles.
- Secondary cloth motion.
- Minor hair movement.
- Small orbiting fragments.
- Internal procedural layers.
- Nonessential emissive effects.

Maintain the primary character silhouette at all distances.

Do not replace distant entities with unrelated vanilla models.

155. Visual consistency
Use consistent lighting, shading and texture density across the entire entity roster.

Ordinary enemies should be simpler than major bosses, but not appear to belong to an entirely
different mod.

All supernatural entities should share the same underlying artistic direction.

PART XXVIII — VISUAL VERIFICATION
156. Required model previews
Before considering an entity visually complete, generate actual rendered previews of:

   1. Front view.
   2. Rear view.
   3. Left-side view.
   4. Right-side view.
   5. Front three-quarter view.
   6. Rear three-quarter view.

Additionally provide:

[T18-P1048]
- Idle pose.
- Movement pose.
- Primary technique pose.
- Defensive pose where applicable.
- Every transformation.
- Every major manifestation.
- Every visually distinct boss phase.

Use actual implemented model assets.

Concept art alone is not sufficient.

157. Reference verification
For recognizable anime-inspired characters, establish the intended reference identity and
canonical form before creating geometry.

Record:

- Character.
- Relevant anime storyline or era.
- Intended clothing.
- Intended hairstyle.
- Intended equipment.
- Intended transformation.
- Excluded later forms.

Use legally accessible references.

Create original Minecraft-compatible model assets rather than extracting copyrighted
commercial game assets.

158. Development model inspector
Extend the development-only Veil Matrix entity preview interface.

Provide controls for:

- Entity selection.
- Model rotation.
- Zoom.
- Front view.
- Side view.
- Rear view.

[T18-P1049]
- Three-quarter view.
- Animation selection.
- Animation playback.
- Animation speed.
- Animation timeline scrubbing.
- Transformation selection.
- Boss phase selection.
- Texture selection.
- Emissive layer visibility.
- VFX visibility.
- Collision box visibility.
- Attachment point visibility.
- Model hierarchy visibility where supported.

This inspector should operate independently of ordinary survival progression.

159. Geometry-only verification
Every entity must be inspected with:

- Particles disabled.
- Auras disabled.
- Emissive effects disabled.
- Temporary technique manifestations disabled.

Verify that the physical model remains recognizable.

For entities whose body is inherently supernatural, preserve the necessary body geometry while
disabling decorative effects.

A visually poor model must not pass verification because its aura conceals it.

160. Animation verification
Verify every applicable animation at normal and reduced playback speed.

Check for:

- Disconnected joints.
- Incorrect pivots.
- Inverted limbs.
- Excessive clipping.
- Floating equipment.
- Detached accessories.

[T18-P1050]
- Incorrect hand placement.
- Incorrect weapon orientation.
- Sliding feet.
- Sudden pose changes.
- Incorrect manifestation movement.

Verify that the corresponding gameplay event occurs at the correct animation moment.

161. Transformation verification
For every transformed entity, verify:

- Correct base model.
- Correct transformed geometry.
- Correct transformation colors.
- Correct manifestation attachments.
- Correct animation transition.
- Correct deactivation.
- Correct cleanup on defeat.
- Correct cleanup on encounter reset.
- Correct synchronization for other players.

Do not leave transformation geometry attached after the gameplay state ends.

162. Entity visual acceptance checklist
Each individual entity must pass the following checks:

- Recognizable silhouette.
- Correct dimensions.
- Correct body proportions.
- Correct facial identity.
- Correct hair geometry.
- Correct clothing geometry.
- Correct armor geometry.
- Correct palette.
- Correct texture mapping.
- Correct material layers.
- Correct joint hierarchy.
- Correct pivots.
- Correct animation states.
- Correct technique origins.
- Correct transformation geometry.
- Correct visual cleanup.

[T18-P1051]
- Acceptable performance.
- Correct Archive preview.

Mark non-applicable categories explicitly.

Do not mark incomplete categories as passed.

163. Entity completion requirements
An entity is not complete merely because:

- It spawns successfully.
- It possesses the correct health.
- Its texture has changed.
- Its abilities function.
- Its renderer compiles.

An entity is complete only when its gameplay behavior and implemented visual model satisfy
the corresponding specification.

If visual verification cannot be performed in the available environment, report the model as
implemented but visually unverified.

> Manual acceptance/report section relocated to `manual/18-npc-entities.md`. All functional conditions still apply; AGENTS.md controls who verifies them.
