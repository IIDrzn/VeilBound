# Tab 06 — Earth Lava Metal — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/06-earth-lava-metal.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/06-earth-lava-metal.md` to locate feature sections without rereading completed work.

**Applicable production profiles:** `blueprints/06-earth-lava-metal.md` (targeted original entity/form/VFX excerpts; read the relevant feature only). Shared renderer/AI details are indexed in `REFERENCE_MAP.md`.

**Manual testing:** `manual/06-earth-lava-metal.md` (source acceptance conditions remain binding; user performs in-game checks).

Use Technique Fragment and Veil Matrix terminology without changing stable IDs. Preserve only actual existing internal energy mechanics; do not introduce a universal energy system or HUD.

---

[T06-P0301]
Veilbound — Earth, Lava and Metal
Discipline Overhaul

1. Objective
Overhaul the Earth discipline into a material-dependent elemental progression system
consisting of three interconnected branches:

- Earth — Geological manipulation, physical constructs, terrain control and defense.
- Lava — Molten material manipulation, persistent area control and thermal attacks.
- Metal — Refined material manipulation and independently controlled metallic constructs.

The discipline's core design principles are:

- Environmental interaction.
- Material-dependent casting.
- Material-specific geometry and textures.
- Persistent physical constructs.
- Geological resource manipulation.
- Defensive specialization.
- Advanced Lava and Metal techniques.
- Integration with vanilla Minecraft mining and exploration.

Earth will not receive an awakening or dedicated ultimate.

Its progression should instead reward players through increasingly sophisticated abilities,
permanent passives and mastery over different physical materials.

Inspect existing Earth and Lava implementations before modifying them.

2. New Material — Lava Gem

[T06-P0302]
Introduce a new magical mineral obtained through Nether exploration.

2.1 Lava Gem Ore
Generate Lava Gem Ore naturally throughout appropriate Nether terrain.

Recommended initial world-generation configuration:

                                    Property            Value

                            Dimension                 Nether

                            Generation height         Y10–100

                            Vein size                 2–5

                            Generation attempts       5 per chunk

                            Minimum harvesting tool Iron pickaxe

                            Fortune support           Enabled

                            Silk Touch support        Enabled

Use configurable world-generation parameters.

Allow generation within appropriate Nether stone types through configurable replacement tags.

2.2 Ore Appearance
Lava Gem Ore should resemble dark volcanic rock containing concentrated molten mineral
deposits.

Visual characteristics:

- Dark netherrack or basalt-like base.
- Irregular orange-red mineral veins.

[T06-P0303]
- Deep crimson fracture boundaries.
- Small golden highlights near concentrated mineral deposits.
- Subtle emissive regions.

Avoid making the entire ore block uniformly emissive.

The glowing regions should appear embedded within the surrounding rock.

2.3 Lava Gem Appearance
The Lava Gem item should resemble a crystallized piece of molten material.

Use:

- Dark volcanic outer edges.
- A concentrated orange interior.
- Irregular red fracture lines.
- Golden-yellow internal highlights.
- Subtle emissive detailing where supported.

The gem should be visually distinct from Fire Gems.

Fire Gems represent magical combustion, while Lava Gems represent concentrated geological
heat.

2.4 Progression Purpose
Lava Gems are primarily used for:

- Lava ability acquisition.
- Ore Smelt.
- Advanced geological manipulation.

Do not require Lava Gems as recurring casting ammunition.

3. Earth Ability Acquisition
Update Earth ability acquisition according to the following table.

[T06-P0304]
        Ability                     Recipe                            Prerequisites

     Earth Wall    2 Earth Gems                              None

                   Earth Wall Scroll surrounded by 8
     Rock Throw                                              Earth Wall M2
                   Stone

     Earth Carve Shovel + 8 Earth Gems                       None

     Stone Walk Updraft Scroll + 4 Earth Gems                Earth Carve M2

     Earth
                   2 Earth Gems + 3 Obsidian                 Earth Wall M3 + Earth Carve M2
     Prison

     Ore Extract Earth Gem + Iron Pickaxe + Raw Iron         Earth Carve M2

                   Earth Gem + Lava Gem + Blast
     Ore Smelt                                               Ore Extract M2
                   Furnace

3.1 Lava Ability Acquisition
      Ability                       Acquisition                           Prerequisites

   Lava                                                             Enter the Nether + Earth
                  Existing ritual
   Summon                                                           Carve M2

   Lava Walker Lava Summon Scroll + Magma Cream + Basalt Lava Summon M2

   Lava Throw Rock Throw Scroll + Lava Gem                          Rock Throw M3

[T06-P0305]
                                                                 Earth Carve M3 + Lava
   Lava Carve Earth Carve Scroll + Lava Gem + Lava Bucket
                                                                 Throw M2

                 Earth Prison Scroll + Lava Gem + Magma          Earth Prison M2 + Lava
   Lava Prison
                 Cream                                           Throw M3

   Floor Is      Lava Carve Scroll + Lava Prison Scroll + 3      Any five Earth or Lava
   Lava          Wither Skeleton Skulls                          abilities M3

Preserve the existing Lava Summon ritual.

Record Nether exploration through an existing advancement or persistent progression flag.

The player should not be required to remain in the Nether after completing the exploration
requirement unless the existing ritual specifically requires it.

3.2 Metal Ability Acquisition
Introduce Summon Swords as the first advanced Metal ability.

Recommended acquisition:

- Ore Extract Scroll.
- Two Earth Gems.
- Two Iron Ingots.
- Mineral Affinity unlocked.

Recommended tier: B.

Keep the acquisition configurable.

3.3 Progression Rules
- Validate acquisition requirements server-side.
- Preserve existing learned abilities and mastery.
- Preserve existing registry IDs wherever possible.
- Do not consume scrolls when acquisition requirements are not satisfied.
- Update recipes, localization, tooltips and Veil Codex entries.
- Exclude passive abilities from active ability mastery requirements.
- Do not introduce an Earth awakening or transformation.
- Do not introduce a new SS-tier ultimate.

[T06-P0306]
Floor Is Lava is an advanced ordinary ability, not a dedicated ultimate.

4. Material Availability System
Earth, Lava and Metal abilities require access to appropriate physical materials.

Do not introduce a numerical Earth resource, Metal resource or additional HUD bar.

Material availability is resolved individually during successful ability activation.

The existing magical energy system remains active.

4.1 Valid Earth Materials
Create a configurable Earth material tag.

Initial supported materials should include:

- Stone.
- Cobblestone.
- Deepslate.
- Cobbled Deepslate.
- Dirt.
- Grass Block.
- Coarse Dirt.
- Rooted Dirt.
- Granite.
- Diorite.
- Andesite.
- Tuff.
- Netherrack.
- Basalt.
- Blackstone.

Additional compatible natural materials may be supported through configuration or datapacks.

Do not hardcode every material directly into individual ability handlers.

4.2 Environmental Material Detection
Recommended initial detection radius: six blocks.

[T06-P0307]
When activating an Earth or Lava ability, search the surrounding environment for valid Earth
materials.

Prioritize:

    1. Valid Earth material at the targeted casting location.
    2. Valid Earth material beneath the caster.
    3. The dominant valid Earth material within the detection radius.
    4. Compatible inventory materials.

When multiple environmental materials are available, select a consistent dominant material
using distance and availability.

Avoid randomly changing a construct's material between identical casts.

4.3 Environmental Material Consumption
Nearby natural Earth blocks are not consumed during ordinary construct creation.

For example:

- Casting Earth Wall near Dirt creates a Dirt wall.
- Casting Earth Wall near Stone creates a Stone wall.
- Casting Earth Wall near Cobblestone creates a Cobblestone wall.
- Casting Earth Wall in a Basalt Delta creates a Basalt wall.
- Casting Earth Wall near Blackstone creates a Blackstone wall.

Environmental blocks act as reusable material sources.

Do not permanently remove nearby terrain merely to construct an ordinary magical wall or
projectile.

Abilities explicitly designed to manipulate or extract actual terrain must follow their own terrain
modification rules.

4.4 Inventory Material Consumption
When no sufficient environmental material source exists, consume compatible Earth blocks from
the player's inventory.

Each ability defines its required material quantity.

For example:

A 3x3 Earth Wall requires nine Earth blocks.

[T06-P0308]
If the player has no nearby Earth source:

- Nine Stone blocks create a Stone wall.
- Nine Dirt blocks create a Dirt wall.
- Nine Blackstone blocks create a Blackstone wall.

Geological Affinity reduces this inventory requirement.

Do not consume inventory materials when sufficient environmental materials are available.

4.5 Recommended Material Costs
Use the actual number of generated block-equivalent units for abilities that construct physical
structures.

For other abilities, define configurable material equivalents.

                     Ability         Recommended material requirement

                 Earth Wall      Actual wall block count

                 Rock Throw      1 block

                                 1 block per generated material unit, if
                 Earth Carve
                                 applicable

                 Stone Walk      Based on initial platform formation

                 Earth Prison    Actual generated shell block count

                 Ore Extract     Valid targeted source

                 Ore Smelt       Valid ore or raw mineral input

                 Lava
                                 1 block
                 Summon

[T06-P0309]
                 Lava Walker    2 blocks

                 Lava Throw     2 blocks

                 Lava Carve     4 blocks

                 Lava Prison    Based on generated shell volume

                 Floor Is Lava Based on configured affected surface area

These are initial balancing recommendations.

Inspect existing ability dimensions and mechanics before finalizing material costs.

For sustained abilities, consume the resolved material budget once upon successful activation
unless the ability explicitly creates additional independently requested constructs.

Do not consume materials every rendering tick.

4.6 Insufficient Materials
If neither environmental nor inventory materials satisfy the requirement:

- Prevent activation.
- Display a contextual message.
- Do not consume magical energy.
- Do not consume partial inventory materials.
- Do not apply cooldowns.
- Do not award mastery.

Example notification:

"Insufficient geological material. Requires 9 Earth blocks or a nearby Earth source."

4.7 Material Selection Consistency
For ordinary Earth constructs, use one dominant selected material.

Do not randomly mix unrelated block textures throughout a single wall.

[T06-P0310]
Optional mixed-material visual variants may be implemented later, but must not interfere with
predictable material consumption.

When using inventory materials, select a material stack or combination of matching stacks
capable of satisfying the complete requirement.

5. Metal Material System
Metal abilities use a separate configurable material resolver.

5.1 Environmental Sources
Initial environmental Metal sources:

- Iron Ore.
- Deepslate Iron Ore.

Nearby Iron Ore acts as a reusable magical Metal source.

Do not remove the ore during ordinary Metal ability activation.

Ore Extract remains a separate resource extraction mechanic.

5.2 Inventory Sources
Valid initial inventory Metal materials:

- Iron Ingots.
- Copper Ingots.

Metal abilities should resolve their material requirements independently from ordinary Earth
blocks.

For Summon Swords, consume one Iron Ingot when no qualifying environmental Metal source
is available.

Copper support should be implemented through the general Metal material system, but
Summon Swords should default to Iron unless explicitly configured to accept Copper.

5.3 Material Appearance

[T06-P0311]
Iron constructs should use:

- Silver-gray metallic surfaces.
- Dark recessed regions.
- Sharp pale highlights.
- Subtle reflective material behavior.

Copper constructs should use:

- Warm copper-orange surfaces.
- Dark reddish metallic interiors.
- Bronze highlights.
- Optional subtle oxidized accents.

Do not represent Metal abilities as ordinary stone geometry with a different particle color.

Metal requires a distinct material and rendering profile.

6. Earth Visual Language
Earth should communicate physical mass, weight, structural strength and geological movement.

Unlike Fire, Wind and Water, Earth should primarily use opaque physical geometry.

Its visual identity should come from:

- Actual Minecraft block materials.
- Layered geological surfaces.
- Irregular rock geometry.
- Structural fractures.
- Floating debris.
- Material-dependent dust.
- Heavy formation animations.
- Ground interaction.
- Directional impact effects.

6.1 Material-Specific Rendering
Earth constructs must use the selected source material.

Prefer Minecraft's existing baked block models and block texture atlas where appropriate.

[T06-P0312]
Support:

- Material-specific top textures.
- Material-specific side textures.
- Appropriate biome tinting for Grass Blocks.
- Material-specific dust colors.
- Existing texture-pack compatibility.

Do not create one generic brown Earth texture for every construct.

6.2 Procedural Rock Geometry
Use procedural geometry for:

- Rock projectiles.
- Floating geological fragments.
- Jagged rock formations.
- Fractured surfaces.
- Irregular geological shells.
- Impact debris.
- Rising terrain structures.

Rock geometry should contain uneven surfaces and varied silhouettes.

Use seeded procedural generation so all tracking clients reconstruct consistent shapes.

6.3 Geological Fractures
Implement a reusable fracture rendering system.

Fractures should:

- Follow irregular branching paths.
- Appear during formation or impact.
- Expand as constructs approach expiration.
- Reveal darker internal regions.
- Emit material-specific dust.

Ordinary Earth fractures should not glow.

Molten Lava fractures may contain emissive interiors.

6.4 Physical Weight

[T06-P0313]
Earth abilities should not move like weightless energy effects.

Formation animations should communicate:

- Initial ground disturbance.
- Gradual displacement.
- Acceleration.
- Structural assembly.
- Settling.
- Heavy impact.

Use small secondary debris movements to reinforce the apparent weight of larger constructs.

Do not rely on excessive screen shake to communicate mass.

6.5 Material-Specific Dust
Generate dust matching the selected geological material.

Examples:

                           Material           Dust appearance

                         Dirt         Warm brown, soft particulate clouds

                         Stone        Gray mineral dust

                         Deepslate Dark gray fragments

                         Netherrac
                                   Dark red volcanic dust
                         k

                         Basalt       Charcoal-gray fragments

                         Blackston
                                   Near-black dust and sharp debris
                         e

Particles supplement the primary geometry rather than define it.

[T06-P0314]
7. Lava Visual Language
Lava abilities represent Earth material undergoing magical melting and thermal manipulation.

Lava should not simply resemble Fire magic.

Fire is combustion and turbulent flame.

Lava is dense molten material with flowing interiors, volcanic crust and extreme geological heat.

7.1 Lava Color Palette
Use:

- Black volcanic crust.
- Dark crimson fracture boundaries.
- Saturated red molten material.
- Orange flowing interiors.
- Golden-yellow concentrated heat.
- Small white-hot regions.

7.2 Lava Material
Implement or extend a dedicated molten material supporting:

- Animated internal magma flow.
- Independently moving texture layers.
- View-dependent apparent depth.
- Dark crust masks.
- Emissive fracture networks.
- Surface deformation.
- Localized thermal distortion.
- Animated cooling and solidification.

Use Divergent Fist's layered shader architecture as a technical reference.

The molten material should appear to contain flowing heat beneath a physical crust.

Avoid flat orange textures with uniform emissive intensity.

[T06-P0315]
7.3 Crust Formation
Persistent Lava constructs should develop animated volcanic crust.

The crust should:

- Begin as small dark regions.
- Expand across slower-moving surfaces.
- Break apart when the construct moves.
- Reveal glowing molten interiors.
- Re-form as the construct stabilizes.

This is primarily a visual system.

Do not create permanent Obsidian, Basalt or Blackstone blocks unless explicitly supported by
an existing terrain interaction.

7.4 Thermal Distortion
Use localized heat distortion where the rendering architecture supports it.

If actual scene refraction is unavailable, use:

- Animated internal material displacement.
- Layered apparent depth.
- Transparent thermal ribbons.
- Subtle atmospheric geometry.

Do not claim actual background distortion exists when only internal texture parallax is
implemented.

7.5 Earth-to-Lava Transition
When Earth material becomes molten:

   1. The original rock develops branching fractures.
   2. The fractures begin glowing dark red.
   3. Internal orange highlights intensify.
   4. Sections of the outer crust separate.
   5. Molten material becomes visible.
   6. The construct transitions into its final Lava geometry.

This transition should be visible during Lava ability formation.

[T06-P0316]
8. Earth Wall
Rename Mud Wall to Earth Wall.

Preserve the original ability ID, mastery and learned state.

8.1 Acquisition
Craft using two Earth Gems.

Remove outdated acquisition requirements that conflict with the revised progression.

8.2 Functionality
Create a physical wall using the selected environmental or inventory material.

Base example dimensions:

- Width: three blocks.
- Height: three blocks.
- Depth: one block.

The resulting construct requires nine block-equivalent material units.

Increase its lifetime substantially compared with the existing Mud Wall.

Recommended initial lifetime: 60 seconds.

Preserve appropriate mastery-based improvements.

8.3 Formation Animation
The wall should not instantly appear.

Phase I — Geological Disturbance

Small fractures appear along the intended wall footprint.

Material-specific dust rises from the ground.

Several small geological fragments become displaced.

[T06-P0317]
Phase II — Structural Formation

Large block sections rise from the ground.

Individual sections move upward at slightly different times.

The sections align into the final wall.

Phase III — Stabilization

The wall settles into position.

Small debris falls around its base.

Dust dissipates.

The construct becomes visually stable.

8.4 Wall Appearance
Use the actual selected block material.

The wall should appear as a substantial physical construct rather than a transparent magical
barrier.

Include:

- Slightly irregular exposed geological surfaces.
- Small cracks between sections.
- Material-specific side textures.
- Minor debris near the base.
- Subtle formation remnants.

Do not obscure the recognizable Minecraft material identity.

8.5 Defensive Impact
When an attack strikes the wall:

- Generate a localized fracture effect.
- Release small material-specific fragments.
- Produce a short dust burst.
- Briefly emphasize the impact location.

If the existing wall supports durability, increase fracture intensity as durability decreases.

[T06-P0318]
Do not introduce a separate durability system without first inspecting existing mechanics.

8.6 Expiration
During expiration:

- Fractures spread across the wall.
- Individual sections become unstable.
- Small fragments separate.
- The wall collapses or sinks into the ground.
- Remaining debris dissipates.

Temporary wall sections must never drop resources.

9. Rock Throw
9.1 Acquisition
Require Earth Wall M2.

Craft using an Earth Wall Scroll surrounded by eight Stone blocks.

9.2 Functionality
Preserve the existing projectile behavior.

The projectile uses the resolved Earth material.

Consume one compatible inventory block when no environmental source is available.

9.3 Formation
Several small geological fragments rise around the casting hand or targeted formation point.

The fragments converge into one concentrated rock.

The assembled rock briefly rotates before release.

9.4 Projectile Geometry

[T06-P0319]
Generate an irregular three-dimensional rock mesh.

Include:

- Multiple uneven polygonal surfaces.
- Material-specific textures.
- Small structural fractures.
- Rotating geological fragments.
- A slightly asymmetrical silhouette.

The projectile should resemble a substantial piece of rock rather than a perfect sphere or cube.

Its rotation should remain consistent with its movement.

9.5 Movement
As the rock travels:

- Small fragments detach from its trailing edge.
- A tapered material-specific dust trail develops.
- The main rock continues rotating.
- Minor geological particles follow its path.

The rock itself must remain the dominant visible element.

9.6 Impact
Upon collision:

- The main rock fractures.
- Several larger procedural rock fragments separate.
- A material-specific dust cloud expands.
- A short ground pressure ring appears when appropriate.
- Remaining fragments dissipate.

The impact should feel heavy and physical.

Do not use an ordinary magical explosion as the primary impact effect.

10. Earth Carve

[T06-P0320]
10.1 Acquisition
Craft using:

- Shovel.
- Eight Earth Gems.

10.2 Functionality
Preserve existing Earth Carve gameplay behavior.

Integrate the centralized Earth material system where appropriate.

Earth Carve is an explicit terrain-manipulation ability.

Any actual terrain modification must respect:

- Existing destruction gamerules.
- Block protection.
- Tool and block restrictions.
- Block entity protection.
- Dimension-specific restrictions.

Do not duplicate blocks through terrain restoration or temporary constructs.

10.3 Formation
Generate a narrow geological disturbance at the initial casting location.

Branching fractures spread in the intended direction.

Small fragments begin rising from the affected surface.

10.4 Terrain Manipulation Visuals
As Earth Carve progresses:

- Geological surfaces separate along irregular boundaries.
- Rock sections shift relative to one another.
- Material-specific fragments rise.
- Dust travels along the affected terrain.
- A moving fracture front communicates the ability's progression.

Use actual block material information from the affected terrain.

[T06-P0321]
The effect should resemble controlled geological displacement.

10.5 Completion
Affected material settles into its final state.

Temporary cosmetic fragments fall or dissolve.

Dust gradually dissipates.

Synchronize the visual sequence with actual server-side terrain changes.

Do not visually remove blocks that remain physically present without clearly distinguishing the
effect.

11. Stone Walk
11.1 Acquisition
Require Earth Carve M2.

Craft using:

- Updraft Scroll.
- Four Earth Gems.

11.2 Functionality
Preserve existing Stone Walk movement mechanics.

Use the selected Earth material for all generated platforms or supporting constructs.

If the ability generates temporary physical surfaces, ensure they use appropriate collision and
expiration behavior.

Resolve the initial material requirement when activation succeeds.

11.3 Visual Appearance

[T06-P0322]
Stone Walk should resemble geological material continuously assembling beneath the player's
movement path.

Each formation consists of:

- A central solid geological platform.
- Smaller surrounding rock fragments.
- Material-specific fractures.
- Small falling debris.
- Brief dust trails.

The platforms should feel heavy and physical despite being magically supported.

11.4 Formation Animation
When a platform forms:

   1. Small rock fragments converge beneath the player's foot.
   2. Larger sections rise and align.
   3. The platform becomes structurally stable.
   4. Dust and small debris separate from its edges.

Synchronize collision activation with the visible platform formation.

11.5 Movement Response
At higher movement speeds:

- Platform formation becomes more rapid.
- Small debris trails become longer.
- Previous platforms begin destabilizing.
- Geological fragments follow the player's movement direction.

Do not create permanent terrain.

11.6 Expiration
Platforms should visibly fracture before disappearing.

Provide a brief warning before collision expires.

Temporary platforms cannot be harvested or used as environmental Earth material sources.

[T06-P0323]
12. Earth Prison
12.1 Acquisition
Require:

- Earth Wall M3.
- Earth Carve M2.

Craft using:

- Two Earth Gems.
- Three Obsidian.

12.2 Functionality
Preserve existing imprisonment behavior.

Construct the prison using the selected Earth material.

Determine material requirements from the actual generated shell.

Do not charge materials for empty internal space.

Validate the target and available construction space server-side.

12.3 Formation
Several branching geological fractures appear around the target.

Large rock sections begin rising from multiple directions.

The sections curve inward and assemble into a closed prison.

12.4 Prison Geometry
The prison should appear as a thick geological shell.

Use:

- Large interlocking rock sections.
- Irregular exposed surfaces.
- Material-specific textures.

[T06-P0324]
- Deep structural cracks.
- Smaller fragments filling gaps.
- Dust escaping from assembly points.

Avoid representing Earth Prison as a simple recolored Water Prison.

Water Prison is fluid and spherical.

Earth Prison is solid, heavy and structurally assembled.

12.5 Defensive Response
When the prison receives an impact:

- The affected section briefly fractures.
- Small rock fragments detach.
- Dust escapes from the impact point.
- Existing structural damage becomes more visible.

Do not create actual collectible debris.

12.6 Expiration
The upper sections begin separating.

The prison develops larger fractures.

Individual rock sections collapse outward or sink into the ground.

Remaining fragments dissipate.

Restore any affected temporary terrain safely.

13. Ore Extract
13.1 Acquisition
Require Earth Carve M2.

Craft using:

[T06-P0325]
- Earth Gem.
- Iron Pickaxe.
- Raw Iron.

13.2 Functionality
Extract mineral resources from valid ore blocks or eligible natural Stone.

Ore Extract should provide an alternative magical method of mining and mineral discovery.

It must not create unlimited minerals from reusable ordinary Earth sources.

13.3 Ore Block Extraction
When targeting a valid ore block:

- Resolve the block's actual mineral type.
- Validate protection and extraction eligibility.
- Determine the legitimate extraction output.
- Consume or transform the targeted ore block.
- Award the appropriate mineral resources.
- Prevent subsequent extraction from the same consumed ore.

Use the existing loot system or a dedicated configurable extraction table.

Do not simultaneously award ordinary mining drops and magical extraction drops unless
explicitly balanced.

13.4 Stone Extraction
When targeting eligible natural Stone, allow a configurable chance to extract trace mineral
resources.

Recommended behavior:

- Consume or permanently transform the targeted Stone block.
- Resolve one extraction attempt.
- Award resources according to a configurable mineral table.
- Prevent repeated extraction from an unchanged block.

Stone extraction should not guarantee valuable minerals.

Exclude temporary magical blocks and protected terrain.

[T06-P0326]
13.5 Visual Appearance
Ore Extract should visually communicate minerals being separated from their surrounding
geological material.

Phase I — Geological Resonance

Thin mineral-colored highlights appear across the targeted block.

Small cracks develop around its surface.

Phase II — Separation

Rock fragments begin moving away from the block.

Concentrated mineral fragments become visible inside the formation.

The mineral fragments should use appropriate resource-specific colors and textures.

Phase III — Extraction

The mineral fragments converge into a compact floating formation.

Surrounding geological fragments separate and dissipate.

Phase IV — Collection

The extracted mineral formation travels toward the player.

Award the actual item output server-side.

Do not create both a collectible physical item and an additional inventory reward.

13.6 Mastery
Award Ore Extract mastery only for valid completed extraction operations.

Do not award mastery for:

- Invalid targets.
- Cancelled casts.
- Previously extracted blocks.
- Temporary magical constructs.
- Protected blocks.

[T06-P0327]
14. Ore Smelt
14.1 Acquisition
Require Ore Extract M2.

Craft using:

- Earth Gem.
- Lava Gem.
- Blast Furnace.

14.2 Functionality
Use magical geological heat to process valid ores and raw minerals.

Preserve existing Ore Smelt functionality where applicable.

Resolve outputs using legitimate smelting recipes or a dedicated compatible processing table.

Consume the actual input material.

Do not generate output without consuming an appropriate input.

14.3 Visual Appearance
Ore Smelt should resemble a compact magical geological furnace.

Phase I — Mineral Suspension

The targeted mineral or raw ore becomes represented by a small floating formation.

Several dark rock fragments orbit the material.

Phase II — Thermal Concentration

Orange fractures appear across the surrounding fragments.

The fragments develop molten interiors.

[T06-P0328]
A compact ring of magma forms around the mineral.

Phase III — Refinement

The mineral formation becomes increasingly luminous.

Dark impurities separate from the central material.

Small molten fragments fall away and dissipate.

Phase IV — Stabilization

The refined metallic material emerges from the heated formation.

Its emissive intensity decreases as it cools.

Award the legitimate processed output.

14.4 Rendering Requirements
Use:

- Actual mineral item or block geometry where appropriate.
- Animated molten material layers.
- Small volcanic fragments.
- Concentrated thermal highlights.
- Localized heat distortion.
- A compact cooling animation.

Avoid using ordinary Fire particles as the complete smelting effect.

15. Lava Summon
15.1 Acquisition
Require:

- Nether exploration.
- Earth Carve M2.
- Completion of the existing Lava Summon ritual.

[T06-P0329]
Preserve the ritual's existing pattern and materials.

15.2 Functionality
Preserve the existing Lava Summon behavior.

Integrate the Earth material resolver.

Lava Summon represents the ability to transform geological material into temporary magical
lava.

Do not generate permanent vanilla lava sources through ordinary ability activation.

15.3 Formation
Small geological fragments converge at the targeted location.

The fragments assemble into a compact rocky formation.

Glowing fractures begin spreading across its surface.

The formation gradually melts.

15.4 Lava Geometry
Generate a concentrated molten formation containing:

- A dense orange-red interior.
- Dark volcanic crust.
- Animated magma currents.
- Irregular glowing fractures.
- Small molten droplets.
- Subtle rising thermal ribbons.

The molten formation should appear thick and viscous.

Avoid treating lava as recolored Water.

15.5 Dissipation
The molten surface gradually darkens.

Volcanic crust spreads across the formation.

[T06-P0330]
The remaining material fractures and disappears.

Do not leave permanent volcanic blocks unless explicitly defined by existing functionality.

16. Lava Walker
16.1 Acquisition
Require Lava Summon M2.

Craft using:

- Lava Summon Scroll.
- Magma Cream.
- Basalt.

16.2 Functionality
Preserve existing Lava Walker functionality.

Integrate the Earth material availability system.

Do not grant unrelated permanent Fire Resistance or general immunity unless already part of
the ability.

16.3 Visual Appearance
Generate a thin volcanic formation beneath the player's feet during movement.

The formation should contain:

- Dark volcanic crust.
- Glowing orange fracture lines.
- Small molten regions.
- Subtle thermal distortion.
- Rising embers.
- Cooling geological fragments.

When walking across actual lava, the visual formation should appear to stabilize the molten
surface beneath each foot.

[T06-P0331]
16.4 Footstep Animation
Each qualifying step creates a small circular volcanic formation.

The formation begins with a bright molten interior.

Dark crust gradually spreads across its surface.

The remaining glowing fractures cool and disappear.

Do not create permanent Obsidian or Basalt.

16.5 Movement Trails
At higher movement speeds, generate short volcanic trails.

The trails should consist of:

- Small crust fragments.
- Thin glowing fracture geometry.
- Brief thermal ribbons.
- Dissipating embers.

The trails must remain visually distinct from Speed Demon's Fire trails.

17. Lava Throw
17.1 Acquisition
Require Rock Throw M3.

Craft using:

- Rock Throw Scroll.
- Lava Gem.

17.2 Functionality
Preserve existing Lava Throw gameplay behavior.

[T06-P0332]
Use Earth materials as the underlying casting source.

Lava Throw should visually represent a geological projectile heated into a molten state.

17.3 Formation
Several rock fragments converge into a concentrated projectile.

The projectile begins as ordinary selected Earth material.

Branching fractures spread across its surface.

The fractures brighten from dark red to orange.

Sections of the crust separate, revealing the molten interior.

17.4 Projectile Geometry
Construct an irregular molten rock projectile containing:

- A dense magma core.
- Rotating volcanic crust sections.
- Glowing internal fractures.
- Animated molten currents.
- Small detached molten fragments.
- A tapered thermal trail.

The outer crust should rotate around the internal molten material.

The projectile must not resemble a generic Fireball.

17.5 Movement
As the projectile travels:

- The molten core stretches slightly toward the rear.
- Crust fragments rotate independently.
- Small glowing droplets detach.
- Thermal distortion follows the projectile.
- A narrow volcanic trail develops.

17.6 Impact

[T06-P0333]
Upon collision:

- The outer crust fractures.
- The molten core expands into a concentrated splash.
- Several dark geological fragments separate.
- A curved molten pressure front spreads outward.
- Small molten regions cool and dissipate.

Preserve existing impact and terrain interaction rules.

Do not generate permanent lava sources.

18. Lava Carve
18.1 Acquisition
Require:

- Earth Carve M3.
- Lava Throw M2.

Craft using:

- Earth Carve Scroll.
- Lava Gem.
- Lava Bucket.

18.2 Functionality
Preserve existing Lava Carve mechanics.

Integrate Earth material availability.

Lava Carve should represent controlled geological melting along the affected terrain.

18.3 Formation
A narrow fracture appears at the initial casting location.

Dark red light becomes visible beneath the fracture.

[T06-P0334]
The fracture begins spreading in the intended direction.

18.4 Moving Geological Front
As the ability advances:

- Branching cracks spread across the terrain.
- Small geological sections become displaced.
- Orange molten interiors appear beneath the fractures.
- Dark crust separates along the moving front.
- Small molten fragments rise and fall.
- Thermal distortion follows the affected area.

Use a continuous animated fracture mesh rather than disconnected orange particles.

18.5 Molten Surface
Where the existing ability creates temporary Lava regions, render:

- A dark volcanic outer boundary.
- Dense animated molten material.
- Flowing internal magma currents.
- Irregular cooling crust.
- Emissive fracture networks.

The visual surface must match the actual gameplay region.

18.6 Dissipation
The affected regions gradually cool.

Orange interiors darken.

Volcanic crust spreads.

The remaining temporary material fractures and disappears.

Do not permanently alter terrain unless allowed by the existing ability and destruction
gamerules.

[T06-P0335]
19. Lava Prison
19.1 Acquisition
Require:

- Earth Prison M2.
- Lava Throw M3.

Craft using:

- Earth Prison Scroll.
- Lava Gem.
- Magma Cream.

19.2 Functionality
Preserve existing Lava Prison gameplay behavior.

Use the centralized Earth material system.

The prison should represent a geological enclosure containing molten material rather than an
ordinary Fire barrier.

19.3 Formation
Several large geological sections rise around the target.

The sections assemble into a thick enclosure.

Glowing fractures begin spreading across their surfaces.

Molten material becomes visible between the assembled sections.

19.4 Prison Geometry
Construct a layered volcanic prison containing:

- Thick dark geological sections.
- Irregular structural gaps.
- Animated molten interiors.
- Branching emissive fractures.

[T06-P0336]
- Rotating internal magma currents.
- Small escaping molten droplets.
- Localized thermal distortion.

The external shell should remain primarily solid.

The molten material should appear concentrated beneath and between the volcanic sections.

19.5 Internal Animation
Molten currents should continuously move around the prison's interior.

Some sections of the outer crust should gradually cool while other sections develop new
glowing fractures.

The prison must appear geologically active throughout its duration.

19.6 Impact Response
When the prison receives an impact:

- The affected volcanic section fractures.
- Molten highlights briefly intensify.
- Small crust fragments separate.
- A localized thermal pressure effect appears.

19.7 Expiration
The internal magma currents slow.

Dark crust spreads across the prison.

The glowing fractures gradually disappear.

The shell separates into geological fragments and collapses.

Clean up all temporary gameplay effects and geometry.

20. Floor Is Lava
Floor Is Lava is the advanced large-area Lava technique.

[T06-P0337]
It is not an awakening or dedicated ultimate.

20.1 Acquisition
Require any five active Earth or Lava abilities at M3.

Craft using:

- Lava Carve Scroll.
- Lava Prison Scroll.
- Three Wither Skeleton Skulls.

Do not count Geological Affinity, Stone Skin, Mineral Affinity or Metal abilities toward the five-
ability requirement.

20.2 Functionality
Preserve existing Floor Is Lava gameplay behavior.

Integrate the Earth material availability system.

The affected region should remain temporary.

Do not generate permanent lava sources.

20.3 Formation — Geological Instability
A broad circular geological disturbance appears around the caster or resolved target location.

Small cracks begin spreading across the affected terrain.

The cracks initially appear dark and non-emissive.

Several small rock fragments rise.

20.4 Expansion — Fracture Network
The fracture network expands outward.

Dark red highlights appear beneath the cracks.

The fractures branch and connect into increasingly complex geological patterns.

Individual sections of the affected surface begin developing molten interiors.

[T06-P0338]
The expansion must follow the actual server-side affected region.

20.5 Molten Region
The affected terrain becomes visually covered by temporary molten surfaces.

Construct the region using:

- Terrain-conforming procedural surface geometry.
- Animated molten currents.
- Irregular dark crust islands.
- Branching emissive fractures.
- Small rising magma formations.
- Localized thermal distortion.
- Sparse molten droplets and embers.

The entire region should not resemble one flat orange disc.

Its surface should contain varying levels of molten density.

Some areas should appear partially cooled while others contain concentrated flowing magma.

20.6 Persistent Animation
Throughout the ability's duration:

- Crust islands gradually change shape.
- Molten currents travel between geological sections.
- Small glowing fractures appear and disappear.
- Thermal ribbons rise from concentrated molten regions.
- Small geological fragments become displaced.

Keep the effect visually active without creating excessive physical entities.

20.7 Dissipation — Geological Cooling
When the ability expires:

   1. Molten currents slow.
   2. Bright orange regions become dark red.
   3. Volcanic crust spreads.
   4. Emissive fractures contract.
   5. Remaining molten surfaces darken.
   6. Temporary geometry separates and disappears.

[T06-P0339]
Restore the ordinary terrain appearance.

20.8 Visual Acceptance
Floor Is Lava should be one of the most visually substantial Earth and Lava abilities.

Its visual quality must come from:

- Large-scale geological transformation.
- Animated fracture networks.
- Layered molten materials.
- Terrain-conforming geometry.
- Continuous cooling and melting animations.

Do not rely primarily on vanilla lava particles or temporary vanilla lava blocks.

21. Metal Ability — Summon Swords
Summon Swords introduces advanced refined material manipulation.

Unlike ordinary Earth abilities, the technique uses independently animated metallic constructs
with multiple control modes.

21.1 Acquisition
Recommended acquisition:

- Mineral Affinity unlocked.
- Ore Extract Scroll.
- Two Earth Gems.
- Two Iron Ingots.

Recommended tier: B.

21.2 Material Requirement
Resolve a valid nearby Iron Ore source.

If no valid environmental source exists, consume one Iron Ingot.

[T06-P0340]
Consume the material only during the initial successful summon.

Subsequent control inputs must not consume additional Iron Ingots.

21.3 Ability States
Implement the following server-authoritative states:

- Inactive.
- Summoning.
- Suspended.
- Forward Release.
- Orbital Release.
- Expired.

The complete sword group belongs to one originating cast.

21.4 Initial Activation
Summon several metallic swords that float around the player.

Recommended initial mastery scaling:

                                                    Sword
                                     Mastery
                                                    count

                                     M1         2

                                     M2         3

                                     M3         4

                                     M4         5

                                     M5         6

Recommended suspended lifetime: 30 seconds at M1, increasing to 60 seconds at M5.

Allow only one active sword group per caster.

[T06-P0341]
21.5 Normal Recast — Forward Release
When the player activates Summon Swords again while swords are suspended:

- Resolve the current aiming direction.
- Reorient the available swords.
- Release the swords forward.
- Consume the active sword group.

Use the existing projectile and collision architecture.

The forward release must not create a second sword group.

21.6 Shift Recast — Orbital Release
When the player uses Shift Cast while swords are suspended:

- Move the swords into a rotating formation around the player.
- Allow the swords to interact with qualifying nearby hostile entities.
- Consume the swords as they complete their defined attacks or orbital duration.
- Remove the remaining formation when its duration expires.

Recommended initial orbital duration: four seconds, increasing with mastery up to eight
seconds.

Use bounded per-target hit intervals.

Do not allow the swords to repeatedly apply damage every tick without restriction.

21.7 Summoning Animation
Phase I — Mineral Convergence

Small metallic fragments appear around the player.

The fragments rotate and converge into several elongated formations.

Phase II — Blade Assembly

The fragments begin aligning into sword shapes.

Metallic surfaces connect along the length of each blade.

The sword guards and handles assemble.

[T06-P0342]
Phase III — Refinement

The irregular metallic surfaces become smooth and defined.

Thin silver highlights travel along the blade edges.

Remaining mineral fragments dissipate.

Phase IV — Suspension

The completed swords move into independent floating positions around the player.

21.8 Sword Geometry
Create actual three-dimensional sword geometry.

Each sword should contain:

- A defined blade.
- A central blade ridge.
- Beveled cutting edges.
- A distinct guard.
- A compact handle.
- Material-specific metallic surfaces.

Use Minecraft-compatible proportions and styling.

The swords should not resemble flat item sprites floating around the player.

Use procedural geometry or reusable three-dimensional models integrated with the existing
renderer.

21.9 Metallic Material
Create or extend a Metal material supporting:

- Directional surface highlights.
- View-dependent metallic shading.
- Dark recessed regions.
- Thin luminous magical edge accents.
- Animated refinement highlights.
- Subtle apparent surface depth.

Actual environmental reflections should only be implemented if supported by the existing
rendering pipeline.

[T06-P0343]
Avoid excessive bloom that obscures the blade geometry.

21.10 Suspended Formation
Each sword occupies an independent position around the player.

Recommended arrangement:

- Lower mastery: swords positioned diagonally behind the shoulders.
- Intermediate mastery: additional swords positioned beside the torso.
- Higher mastery: a broader radial formation around the upper body.

Each sword should have:

- Independent idle movement.
- Small rotational adjustments.
- Smooth positional interpolation.
- Slight movement-responsive trailing behavior.

The swords should follow the player without rigidly attaching to the body.

21.11 Forward Release Animation
When released:

   1. The swords rotate toward the resolved direction.
   2. Their metallic highlights intensify.
   3. The formation briefly compresses.
   4. The swords travel forward.
   5. Thin metallic motion trails follow their movement.

Each sword retains a visible three-dimensional silhouette during travel.

Use narrow silver-white motion ribbons rather than oversized energy trails.

21.12 Orbital Release Animation
When Shift Cast activates the orbital mode:

- The swords move outward into a circular formation.
- Each sword rotates to align with its orbital direction.
- The formation accelerates.
- Thin silver motion ribbons connect recent sword positions.
- Small metallic highlights travel along the blades.

[T06-P0344]
The swords should remain individually visible.

Do not replace them with a generic circular damage aura.

During qualifying impacts, generate localized metallic sparks and brief directional pressure
effects.

As swords are consumed, their geometry should fragment into small metallic pieces and
dissipate.

21.13 Expiration
Unused swords gradually destabilize.

Their magical edge highlights disappear.

The metallic geometry separates into small fragments.

The fragments dissolve without producing collectible Iron Ingots or swords.

21.14 Resource and Mastery Rules
- Consume one material cost during initial activation.
- Apply the ordinary magical energy cost once.
- Use one shared cooldown.
- Do not reset the cooldown through recasting.
- Do not award mastery merely for repeatedly summoning and dismissing swords.
- Award qualifying mastery through successful use.
- Prevent duplicate sword groups.
- Clean up all swords when their owner becomes invalid.

22. Passive — Geological Affinity
22.1 Acquisition
Automatically unlock when any three active Earth abilities reach M2.

Do not count Lava, Metal or passive abilities toward this acquisition requirement.

[T06-P0345]
22.2 Functionality
Reduce inventory material consumption for Earth and Lava abilities.

                                   Mastery Material reduction

                                   M1       10%

                                   M2       20%

                                   M3       30%

                                   M4       40%

                                   M5       50%

Geological Affinity does not reduce ordinary magical energy costs.

It does not reduce Metal material consumption.

Environmental material sources remain free.

22.3 Material Cost Calculation
Calculate the final inventory material cost using:

Final cost = ceiling(Base material cost × (1 − Material reduction))

For abilities that ordinarily require materials, enforce a minimum inventory cost of one.

Example for a nine-block Earth Wall:

                                             Required inventory
                               Mastery
                                                  blocks

[T06-P0346]
                             No
                                         9
                             passive

                             M1          9

                             M2          8

                             M3          7

                             M4          6

                             M5          5

This conservative rounding prevents single-block abilities from becoming free.

22.4 Mastery
Award mastery through:

- Successfully constructing Earth abilities.
- Valid geological manipulation.
- Successfully manipulating natural terrain.

Do not award mastery for:

- Failed activations.
- Cosmetic debris.
- Secondary projectiles.
- Temporary block expiration.
- Repeatedly triggering the same originating cast event.

Use the existing mastery framework.

22.5 Visual Feedback
Geological Affinity is a passive and should not create a permanent aura.

During qualifying Earth ability formation:

[T06-P0347]
- Geological fragments assemble more coherently.
- Smaller fragments fill structural gaps.
- Material convergence becomes slightly more efficient-looking.

Do not significantly increase ability size solely because Geological Affinity mastery increases.

23. Passive — Stone Skin
23.1 Acquisition
Automatically unlock when any five active Earth abilities reach M2.

23.2 Functionality
Provide physical damage resistance while standing on qualifying natural Earth material.

                                              Physical damage
                              Mastery
                                                 reduction

                              M1        4%

                              M2        8%

                              M3        12%

                              M4        16%

                              M5        20%

Resolve the supporting block beneath the player's feet.

The player must be supported by a qualifying Earth material.

Do not grant the passive while:

[T06-P0348]
- Airborne.
- Swimming without valid ground support.
- Standing on temporary magical constructs.
- Standing on unrelated materials.

Use a configurable physical damage classification.

Stone Skin should not provide universal resistance against every damage type.

23.3 Mastery
Award mastery through:

- Blocking qualifying attacks using Earth constructs.
- Successfully using defensive Earth abilities.
- Preventing qualifying damage through defensive Earth interactions.

Do not require the player to receive damage to progress.

Prevent duplicate mastery credit when multiple defensive systems respond to the same attack.

23.4 Visual Feedback
Stone Skin should not resemble a transformation.

When its damage resistance activates:

- A small localized geological surface briefly appears near the impact location.
- Thin stone-like fractures become visible.
- A few small material-specific fragments separate.
- The temporary surface dissipates.

The effect should follow the player's animated body where appropriate.

Do not permanently replace the player's skin with stone.

24. Passive — Mineral Affinity
24.1 Acquisition

[T06-P0349]
Automatically unlock when:

- Ore Extract reaches M3.
- Ore Smelt reaches M2.

24.2 Functionality
Mineral Affinity represents advanced understanding of geological resources and refined
materials.

It provides:

- Improved mineral extraction efficiency.
- Improved trace mineral discovery.
- Access to advanced Metal manipulation.
- Access to Summon Swords progression.

Recommended extraction efficiency scaling:

                                           Relative efficiency
                               Mastery
                                                 bonus

                               M1        +20%

                               M2        +40%

                               M3        +60%

                               M4        +80%

                               M5        +100%

Apply this bonus through configurable extraction tables or bonus-output probabilities.

Do not directly multiply all ore outputs without considering existing Fortune and loot mechanics.

Avoid unbounded stacking between Mineral Affinity and ordinary mining enchantments.

Mineral Affinity should reward legitimate extraction rather than create an unlimited mineral
source.

[T06-P0350]
24.3 Mastery
Award mastery through:

- Mining legitimate ore blocks.
- Successful Ore Extract operations.
- Successful Ore Smelt operations.
- Valid mineral processing.

Exclude:

- Temporary magical constructs.
- Duplicate extraction events.
- Creative-mode resource generation.
- Invalid or cancelled processing operations.
- Repeated processing loops that generate no meaningful resource transformation.

Use existing mastery thresholds where appropriate.

24.4 Visual Feedback
Mineral Affinity should not create a permanent transformation.

During qualifying extraction:

- Mineral-colored highlights become more pronounced.
- Small mineral fragments separate cleanly from surrounding rock.
- Refined materials produce subtle metallic highlights.
- Extraction animations appear more controlled.

The visual changes should communicate precision rather than raw destructive power.

25. Centralized Material Resolution
Architecture
Do not implement separate incompatible material checks inside every Earth, Lava and Metal
ability.

Create a shared material resolution architecture.

[T06-P0351]
Conceptual components:

- EarthMaterialResolver.
- MetalMaterialResolver.
- MaterialRequirement.
- ResolvedMaterial.
- GeologicalAffinityModifier.
- TemporaryConstructRegistry.
- MaterialAwareCastProfile.

Adapt these conceptual names to the existing source architecture.

25.1 Material Requirement Data
Each relevant ability should define:

- Material category.
- Base material quantity.
- Environmental detection radius.
- Environmental source eligibility.
- Inventory source eligibility.
- Material consumption behavior.
- Geological Affinity compatibility.
- Temporary construct requirements.

25.2 Resolved Material Data
Store:

- Selected BlockState or material identifier.
- Source type.
- Required material quantity.
- Final inventory consumption quantity.
- Relevant source location.
- Material-specific rendering parameters.
- Whether Geological Affinity was applied.

Do not store unnecessary copies of entire inventory contents.

25.3 Casting Pipeline
Use the following centralized activation sequence:

[T06-P0352]
   1. Validate learned ability.
   2. Validate prerequisites.
   3. Validate cooldown.
   4. Validate magical energy.
   5. Resolve individual ability mastery.
   6. Determine required material category.
   7. Determine base material quantity.
   8. Search valid environmental sources.
   9. Resolve inventory materials if necessary.
   10.Apply Geological Affinity where appropriate.
   11.Validate final material availability.
   12.Validate target and construction space.
   13.Validate terrain protection.
   14.Commit successful activation.
   15.Consume inventory materials if required.
   16.Consume ordinary magical energy.
   17.Apply cooldown.
   18.Create the resolved ability state.
   19.Synchronize visual material information.
   20.Award qualifying mastery.

Do not consume materials or magical energy before all relevant activation requirements have
been satisfied.

25.4 Cast Snapshot
Snapshot the following at successful activation:

- Ability ID.
- Individual mastery.
- Selected material.
- Material source type.
- Final material cost.
- Resolved geometry.
- Resolved damage.
- Resolved duration.
- Ownership.
- Unique cast ID.
- Deterministic visual seed.

Existing constructs retain their original material even if the player moves into a different
environment.

Do not dynamically change a Stone wall into Dirt because the caster moves onto Dirt.

[T06-P0353]
26. Temporary Construct Architecture
Earth and Lava abilities may generate persistent temporary gameplay geometry.

Create or extend a shared temporary construct system.

26.1 Construct Metadata
Track:

- Construct ID.
- Originating cast ID.
- Owner.
- Selected material.
- Creation tick.
- Expiration tick.
- Occupied positions.
- Collision behavior.
- Original block states where applicable.
- Cleanup state.

26.2 Construct Restrictions
Temporary constructs must not:

- Drop resources.
- Provide valid Earth material sources.
- Provide valid Metal material sources.
- Provide valid Ore Extract targets.
- Generate permanent lava sources.
- Duplicate terrain.
- Replace protected block entities.
- Bypass existing protection rules.

26.3 Terrain Restoration
If temporary constructs replace actual block states:

- Store the original state.

[T06-P0354]
- Restore it safely when the construct expires.
- Avoid overwriting legitimate subsequent player modifications.
- Handle chunk unloading correctly.
- Prevent duplicate restoration.
- Preserve block entity data by avoiding unsupported replacements.

Prefer existing temporary geometry systems where available.

26.4 Cleanup
Handle cleanup during:

- Normal expiration.
- Player death.
- Player logout.
- Dimension changes.
- Chunk unloading.
- Server shutdown.
- Server restart.
- Ability cancellation.

Persistent temporary constructs should either restore safely after restart or be removed through
a deterministic cleanup process.

27. Divergent Fist Visual Quality Standard
Use the existing Divergent Fist implementation as the minimum visual benchmark.

Inspect the current implementations of relevant rendering components, including:

- DivergentFistLayer.
- PortalMaterials.
- SpellVisuals.
- SpellSurfaces.
- SpellMaterials.
- MagicClient.
- Existing portal material shaders.
- Existing procedural mesh writers.
- Existing block-model rendering helpers.

Adapt these references to the current source tree.

[T06-P0355]
Do not assume class names or implementations remain identical between versions.

27.1 Earth Rendering Requirements
Earth effects should achieve equivalent visual sophistication through:

- Detailed material-specific geometry.
- Procedural geological fragments.
- Animated structural assembly.
- Continuous fracture animation.
- Physical impact geometry.
- Material-specific dust.
- Weight and momentum.
- Accurate terrain interaction.

Earth does not need the same transparent energy shells as Divergent Fist.

Its visual sophistication should come from physical geometry and geological behavior.

27.2 Lava Rendering Requirements
Lava effects should use:

- Layered molten material sampling.
- Animated internal magma currents.
- Emissive fracture masks.
- Independently animated crust layers.
- Continuous surface deformation.
- Cooling and melting transitions.
- Apparent internal depth.
- Dedicated thermal impact effects.

Reuse suitable existing shader architecture rather than creating unrelated rendering systems for
every Lava ability.

27.3 Metal Rendering Requirements
Metal effects should use:

- Actual three-dimensional geometry.
- Defined silhouettes.
- View-dependent surface highlights.
- Independent object animation.

[T06-P0356]
- Smooth positional interpolation.
- Directional motion trails.
- Dedicated metallic impact effects.

Do not render Summon Swords as flat inventory icons or generic magical projectiles.

27.4 Reusable Rendering Components
Potential reusable components include:

- GeologicalFragmentMesh.
- RockProjectileMesh.
- EarthConstructRenderer.
- GeologicalFractureRenderer.
- MaterialDustEmitter.
- MoltenMaterial.
- VolcanicCrustMesh.
- MoltenSurfaceRenderer.
- MetalMaterial.
- FloatingSwordRenderer.
- SwordMotionTrail.
- GeologicalImpactRenderer.

These are conceptual components.

Integrate them with the existing renderer rather than unnecessarily duplicating functionality.

27.5 Geometry Quality
Major Earth and Lava effects must have:

- Recognizable three-dimensional silhouettes.
- Appropriate surface detail.
- Material-specific appearance.
- Continuous formation animations.
- Dedicated impact animations.
- Dedicated expiration animations.
- Accurate correspondence between gameplay and rendered geometry.

Particles should supplement primary geometry.

Particles must not define the complete shape of substantial Earth, Lava or Metal abilities.

[T06-P0357]
28. Multiplayer Synchronization
Keep material availability, consumption, terrain changes, damage, construct ownership and
progression server-authoritative.

Synchronize sufficient information for clients to reconstruct the correct effects.

Examples:

- Ability ID.
- Selected material identifier.
- Relevant BlockState.
- Origin.
- Direction.
- Start tick.
- Duration.
- Geometry parameters.
- Construct positions.
- Sword count.
- Sword control state.
- Deterministic visual seed.

Generate procedural fragments and cosmetic geometry client-side.

Do not synchronize individual cosmetic rock fragments or mesh vertices unnecessarily.

Ensure tracking clients see the same material selection and primary construct geometry.

Synchronize gameplay-relevant sword positions and collision independently from purely
cosmetic idle movement.

29. Rendering Performance
Earth and Lava abilities can produce substantial geometry.

Implement:

- Distance-based geometry resolution.
- Frustum culling.
- Reusable mesh buffers.
- Shared material instances.

[T06-P0358]
- Cached block-model data.
- Bounded cosmetic fragment counts.
- Efficient spatial queries.
- Configurable dust density.
- Configurable thermal distortion.
- Efficient opaque rendering.
- Limited translucent molten layers.
- Deterministic client-side animation.

Do not create physical entities for every cosmetic rock fragment.

Large Floor Is Lava regions should use batched terrain-conforming geometry rather than
thousands of independent rendered objects.

Summon Swords should use a bounded shared cast controller.

Preserve the primary visual silhouette at reduced graphics settings.

30. Veil Codex Integration
Update the Earth discipline's Technique Path.

Organize the discipline into three related branches:

- Earth.
- Lava.
- Metal.

Display:

- Revised ability recipes.
- Mastery prerequisites.
- Nether exploration requirements.
- Lava Gem acquisition.
- Existing Lava Summon ritual.
- Earth material availability rules.
- Environmental material priority.
- Inventory material requirements.
- Geological Affinity reductions.
- Stone Skin activation conditions.
- Mineral Affinity progression.
- Summon Swords control instructions.

[T06-P0359]
- Material-specific visual behavior.

Display Earth Wall instead of Mud Wall.

Preserve the original ability's learned state and mastery.

Do not introduce:

- An Earth resource bar.
- A Metal resource bar.
- An Earth awakening entry.
- An Earth ultimate entry.

31. Persistence and Migration
Persist:

- Existing Earth ability acquisition.
- Existing Earth ability mastery.
- Existing Lava ability acquisition.
- Existing Lava ability mastery.
- Geological Affinity unlock and mastery.
- Stone Skin unlock and mastery.
- Mineral Affinity unlock and mastery.
- Summon Swords acquisition and mastery.
- Nether exploration progression.
- Existing ritual discoveries.

31.1 Mud Wall Migration
Rename the displayed ability to Earth Wall.

Preserve the original registry ID where possible.

Preserve:

- Learned state.
- Mastery rank.
- Mastery progress.
- Equipped ability slots.
- Existing cooldown references.
- Existing scroll compatibility.

[T06-P0360]
Update localization and acquisition references.

Do not create a second independently learnable Earth Wall ability.

31.2 Migration Safety
Migration must be idempotent.

Do not duplicate learned abilities or mastery records.

Do not remove existing legitimately acquired progression because recipes have changed.

32. Configuration
Make newly introduced balancing parameters configurable.

Include:

- Earth material tags.
- Metal material tags.
- Environmental detection radius.
- Material selection priority.
- Material requirements per ability.
- Geological Affinity reductions.
- Stone Skin damage reductions.
- Mineral Affinity extraction bonuses.
- Lava Gem Ore generation.
- Earth Wall duration.
- Temporary construct limits.
- Ore Extract mineral tables.
- Ore Smelt processing behavior.
- Summon Swords acquisition.
- Sword material requirements.
- Sword count by mastery.
- Sword suspension duration.
- Orbital duration.
- Per-target hit intervals.
- Maximum active constructs.
- Cosmetic fragment limits.
- Molten material quality.
- Thermal distortion intensity.

[T06-P0361]
Use the specified numerical values as initial balancing defaults unless existing preserved
mechanics require adjustment.

> Manual acceptance/report section relocated to `manual/06-earth-lava-metal.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

34. Visual Acceptance Criteria
An ability is not visually complete merely because its gameplay works.

Every Earth, Lava and Metal ability must satisfy:

- Recognizable three-dimensional geometry.
- Material-specific visual identity.
- Appropriate physical weight.
- Continuous formation animation.
- Dedicated impact geometry where applicable.
- Dedicated expiration animation.
- Accurate gameplay and visual dimensions.

[T06-P0364]
- Appropriate environmental interaction.
- Consistent multiplayer appearance.
- Acceptable rendering performance.
- Minimal reliance on vanilla particles as primary geometry.

Earth must look geological.

Lava must look molten.

Metal must look refined and physically constructed.

None of these branches should resemble simple recolored Fire, Water, Wind or Curse abilities.

Divergent Fist remains the minimum quality benchmark.

35. Implementation Order
Implement the overhaul in the following phases:

   1. Audit existing Earth and Lava ability implementations.
   2. Register Lava Gem and Lava Gem Ore.
   3. Implement Nether ore generation.
   4. Update acquisition recipes and prerequisites.
   5. Rename Mud Wall to Earth Wall.
   6. Implement centralized Earth material resolution.
   7. Implement centralized Metal material resolution.
   8. Integrate material consumption with existing casting.
   9. Implement temporary construct restrictions.
   10.Implement Geological Affinity.
   11.Implement Stone Skin.
   12.Update Ore Extract.
   13.Update Ore Smelt.
   14.Implement Mineral Affinity.
   15.Implement Summon Swords.
   16.Develop reusable geological rendering components.
   17.Develop molten material and crust rendering.
   18.Develop metallic rendering components.
   19.Update all Earth ability visuals.
   20.Update all Lava ability visuals.
   21.Complete Summon Swords rendering.
   22.Update Veil Codex.
   23.Complete migration.

[T06-P0365]
   24.Complete multiplayer and performance testing.

Compile and validate each implementation phase before proceeding.

36. Final Implementation Directive
Implement Earth, Lava and Metal as a cohesive material-dependent discipline within Veilbound.

Prioritize environmental interaction, material-specific rendering, physical geological constructs,
resource processing, centralized casting requirements and advanced Metal manipulation.

Preserve existing magical energy costs, ability IDs, mastery systems and unrelated progression.

Do not introduce an awakening, transformation, dedicated ultimate or numerical resource bar.

Earth's advanced progression should come from increasingly sophisticated material
manipulation rather than temporary transformation-based power increases.

After implementation, compile the project, resolve compilation errors, perform available tests
and report:

- Implemented features.
- Modified and added classes.
- Modified recipes and progression files.
- Material resolution architecture.
- Temporary construct behavior.
- Ore generation changes.
- Resource extraction behavior.
- Rendering architecture changes.
- Player-data migration.
- Testing results.
- Performance limitations.
- Remaining issues.
- Any deviations from this specification.

Do not silently omit requirements or replace specified mechanics with unrelated alternatives.
