# Tab 05 — Water Steam — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/05-water-steam.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/05-water-steam.md` to locate feature sections without rereading completed work.

**Applicable production profiles:** `blueprints/05-water-steam.md` (targeted original entity/form/VFX excerpts; read the relevant feature only). Shared renderer/AI details are indexed in `REFERENCE_MAP.md`.

**Manual testing:** `manual/05-water-steam.md` (source acceptance conditions remain binding; user performs in-game checks).

Use Technique Fragment and Veil Matrix terminology without changing stable IDs. Preserve only actual existing internal energy mechanics; do not introduce a universal energy system or HUD.

---

[T05-P0234]
Veilbound — Water Discipline Overhaul

1. Objective
Overhaul the Water discipline into a complete elemental progression system centered around
water availability, environmental manipulation, battlefield control, utility, Steam abilities and
Primordial Tide.

The discipline's core design principles are:

- Environmental resource dependence.
- Water bottle consumption.
- Progressive independence from environmental water sources.
- Battlefield manipulation.
- Defensive and utility abilities.
- Liquid and vapor manipulation.
- Dual-state awakening.
- Large-scale atmospheric and oceanic effects.

Use Veilbound's existing Divergent Fist implementation as the minimum visual and technical
quality standard.

Inspect existing Water and Steam ability implementations before making changes.

Reuse existing ability handlers, ritual systems, procedural rendering architecture, animations
and networking wherever possible.

2. Water Ability Acquisition
Update Water ability acquisition according to the following table.

        Ability                         Acquisition                           Prerequisites

[T05-P0235]
   Water Bullets    2 Water Gems                                        None

   Waterlung        Existing acquisition                                Existing requirements

   Water Summon Existing ritual                                         Water Bullets M2

   Water Walking Lily Pad + Kelp + Water Gem                            Waterlung M2

   Water Pillar     Updraft Scroll + Water Gem + Water Walking Scroll Water Walking M3

   Water
                    4 Water Gems + Prismarine Crystals                  Water Pillar M2
   Tentacles

   Water Prison     Existing recipe                                     Existing requirements

   Tidal Wave       Existing recipe                                     Existing requirements

Do not unnecessarily redesign existing Water Prison, Tidal Wave or Waterlung acquisition.

2.1 Steam Ability Acquisition
       Ability                Acquisition                          Prerequisites

                                                       Steam Engine + existing compatible
   Steam Beam Existing recipe
                                                       requirements

   Steam Split     Automatic unlock                    Steam Engine + Steam Beam M2

                   Steam Beam Scroll + Ink Sac +
   Steam Veil                                          Steam Engine + Steam Beam M3
                   Diamond

[T05-P0236]
   Pressure
                   Automatic unlock                    Steam Engine + Steam Split M3
   Release

Recommended tiers for new abilities:

- Steam Split: A.
- Steam Veil: B.
- Pressure Release: S.
- Primordial Tide: S.
- Oceanic Collapse: SS.

Inspect existing tier definitions before assigning new tiers.

2.2 Awakening and Ultimate Acquisition
        Ability        Acquisition                              Prerequisites

   Primordial     Conduit awakening       Five core Water abilities M4 + Steam Beam M3 +
   Tide           interaction             Steam Split M3 + Heart of the Sea

   Oceanic
                  Automatic unlock        Primordial Tide permanently unlocked
   Collapse

Oceanic Collapse remains available outside the awakening.

2.3 Acquisition Rules
- Validate all acquisition requirements server-side.
- Automatically evaluate mastery-based unlocks when relevant mastery changes.
- Do not require crafting for automatic unlocks.
- Preserve existing learned abilities and mastery during migration.
- Preserve existing ability registry IDs wherever possible.
- Update recipes, tooltips, localization and Veil Codex entries.
- Do not consume scrolls when acquisition requirements are not satisfied.

For requirements involving five mastered Water abilities, count only the eight core Water
abilities.

Do not count Steam abilities, passives, Primordial Tide or Oceanic Collapse toward these
requirements.

[T05-P0237]
3. Water Availability System
Water abilities require access to physical water or an appropriate atmospheric water source.

Do not introduce a numerical Water resource or additional HUD bar.

Water availability is determined individually when an ability is activated.

The system exists alongside the existing magical energy system.

3.1 Water Bottle Requirements
                                Ability tier Water bottles required

                               D             1

                               C             1

                               B             1

                               A             2

                               S             2

                               SS            2

Consume ordinary filled Water Bottles and return the corresponding empty Glass Bottles.

Do not consume:

- Potion bottles containing effects.
- Splash potions.
- Lingering potions.
- Unrelated bottled liquids.
- Empty Glass Bottles.

[T05-P0238]
Apply the requirement to Water and Steam abilities unless explicitly exempted.

3.2 Environmental Water Sources
Players may cast Water abilities without consuming Water Bottles when a valid body of water is
nearby.

Recommended initial detection radius: six blocks.

Valid sources include:

- Oceans.
- Rivers.
- Lakes.
- Ponds.
- Underground water pools.
- Valid natural or player-placed water sources.

Use actual water fluid states rather than checking only block IDs.

Do not count temporary Water ability geometry as a valid water source.

Do not remove environmental water blocks during ordinary ability activation.

Environmental water acts as a renewable casting source.

3.3 Water Source Priority
Resolve water availability in the following order:

   1. Valid nearby environmental water.
   2. Atmospheric water through Water Vapor.
   3. Filled Water Bottles in the player's inventory.

Water Summon is exempt from the ordinary water source requirement.

Primordial Tide activation is also exempt.

If no valid water source exists and the player lacks the required bottles, prevent the ability from
activating.

Display a short contextual message explaining the missing requirement.

Do not consume magical energy or apply cooldowns when activation fails.

[T05-P0239]
3.4 Nether Restrictions
Atmospheric water extraction does not function in the Nether.

Water and Steam abilities continue requiring Water Bottles when no valid environmental water
source exists.

This restriction remains active during Primordial Tide, including Vapor State.

Do not allow the awakening to bypass Nether water requirements.

Water Summon remains a specific exception because it creates or replenishes water through its
existing magical functionality.

Preserve vanilla Nether restrictions on placing ordinary water blocks.

3.5 Bottle Consumption
- Consume bottles once per successful ability activation.
- Multi-projectile abilities consume bottles only once.
- Sustained abilities consume bottles only upon activation.
- Secondary waves and projectiles do not consume additional bottles.
- Failed or cancelled activations do not consume bottles.
- Return empty Glass Bottles to the player's inventory.
- If inventory insertion fails, use the existing safe item-return behavior.

Determine bottle consumption using the original ability tier rather than the number of awakened
projectiles.

3.6 Environmental Extraction Visuals
When drawing water from a nearby environmental source, generate several thin water streams
traveling from the approximate source location toward the caster.

The streams should consist of:

- Curved procedural ribbon geometry.
- Translucent blue surfaces.
- Animated internal currents.
- Small detached droplets.
- Tapered endpoints.

The extraction effect should occur during the ability's existing anticipation animation.

[T05-P0240]
Do not introduce additional casting delays solely for this visual.

When using Water Bottles, generate a smaller water convergence effect around the player's
hands.

When using atmospheric water, create condensation droplets that gradually merge into flowing
water ribbons.

These effects are cosmetic and must not create physical water entities.

4. Water Passive Abilities
Implement two permanent passive abilities:

   1. Water Vapor.
   2. Steam Engine.

Neither passive requires an additional numerical resource.

Neither passive counts toward active Water ability mastery requirements.

4.1 Water Vapor
Acquisition

Automatically unlock when any five core Water abilities reach M2.

Functionality

Water Vapor allows the player to extract moisture from the surrounding atmosphere.

After unlocking Water Vapor:

- Water Bottles are no longer required in dimensions that support atmospheric extraction.
- Nearby bodies of water remain valid casting sources.
- Nether casting still requires Water Bottles when no valid water source is available.
- Ordinary magical energy costs remain unchanged.

Water Vapor should not require rain, high humidity or proximity to water unless an optional
configuration explicitly enables those restrictions.

Visual Feedback

[T05-P0241]
During atmospheric extraction:

- Small translucent droplets appear around the caster.
- Thin moisture streams converge toward the casting location.
- Droplets merge into animated liquid surfaces.
- The resulting water transitions directly into the ability's formation animation.

Use procedural geometry for the converging streams.

Particles should supplement condensation rather than define the complete effect.

4.2 Steam Engine
Acquisition

Automatically unlock when:

- Any five core Water abilities reach M3.
- Fireball reaches M2.

Functionality

Steam Engine permanently unlocks access to Steam ability progression.

It represents the player's ability to combine Fire and Water magic into pressurized vapor.

Steam Engine does not automatically grant every Steam ability.

Individual Steam abilities retain their acquisition requirements.

Do not require Heat or introduce a Steam Pressure resource.

Steam abilities use the existing magical energy system and Water availability system.

Do not classify Steam abilities as ordinary Fire abilities for Heat consumption or Fire mastery
requirements.

5. Water Visual Language
All Water abilities must use a consistent liquid visual language while retaining unique silhouettes
and animations.

[T05-P0242]
Water should appear fluid, dimensional and continuously moving.

Do not represent substantial Water abilities using static blue spheres, flat textures or vanilla
splash particles alone.

5.1 Color Palette
Use:

- Transparent deep blue interior regions.
- Saturated cyan flowing currents.
- Pale turquoise surface highlights.
- White-blue compressed water edges.
- Nearly transparent outer liquid surfaces.
- White foam along turbulent boundaries.
- Small luminous droplets.

5.2 Procedural Geometry
Use actual animated three-dimensional geometry for major Water effects.

Relevant shapes include:

- Deformed liquid spheres.
- Flowing water ribbons.
- Curved wave surfaces.
- Animated cylindrical water columns.
- Flexible water tendrils.
- Rotating spherical shells.
- Thin liquid platforms.
- Expanding water pressure fronts.

Geometry must continuously deform to represent flowing liquid.

Avoid perfectly rigid geometric shapes unless the ability specifically represents compressed
water.

5.3 Water Material
Create or extend a reusable Water material supporting:

- Animated directional texture flow.
- Layered transparency.
- Internal liquid currents.

[T05-P0243]
- View-dependent apparent depth.
- Surface displacement.
- Edge illumination.
- Foam masks.
- Smooth boundary dissipation.
- Subtle reflective highlights.
- Optional background refraction.

Use Divergent Fist's layered material architecture as a technical reference.

Water should have apparent internal depth rather than resemble a blue transparent plastic
surface.

Use independently animated texture sampling layers to represent currents flowing beneath the
outer surface.

Do not describe internal parallax as actual background refraction.

Actual refraction requires appropriate scene-color sampling or an equivalent rendering pipeline.

5.4 Liquid Movement
Water geometry should respond to movement.

Moving water projectiles should:

- Compress at the leading edge.
- Stretch toward the rear.
- Develop turbulent surface currents.
- Shed small droplets.
- Maintain coherent directional flow.

Stationary Water effects should contain circulating internal currents rather than remain visually
static.

5.5 Foam and Droplets
Generate foam primarily along:

- Wave crests.
- Impact boundaries.
- Rapidly moving water surfaces.
- Colliding liquid streams.
- Expanding pressure waves.

[T05-P0244]
Use animated material masks for substantial foam regions.

Use particles or small procedural droplets for supplemental detail.

6. Steam Visual Language
Steam must have a substantially different appearance from ordinary Water.

It should resemble dense, pressurized atmospheric vapor rather than white Fire or recolored
Wind.

6.1 Color Palette
Use:

- White primary vapor.
- Pale gray internal density.
- Light cyan condensed moisture.
- Silver-white pressure highlights.
- Nearly transparent outer boundaries.

6.2 Steam Geometry
Use layered, continuously deforming surfaces to represent vapor.

Relevant geometry includes:

- Turbulent beam shells.
- Curved vapor ribbons.
- Expanding spherical pressure surfaces.
- Overlapping cloud meshes.
- Detached condensation wisps.
- Rotating pressure rings.

Steam geometry should expand, curl, separate and reconnect.

Avoid rigid white cylinders and opaque white spheres.

6.3 Steam Material

[T05-P0245]
Implement a dedicated Steam material supporting:

- Animated procedural turbulence.
- Layered density.
- Internal parallax.
- Soft transparency.
- Edge dissipation.
- Directional vapor flow.
- Localized pressure distortion.

Use multiple independently animated sampling layers to create apparent internal volume.

Steam clouds should have dense interiors and progressively thinner outer boundaries.

Do not create a cloud solely by spawning hundreds of vanilla particles.

6.4 Water-to-Steam Transition
When Water transitions into Steam:

- Liquid surfaces become increasingly turbulent.
- Cyan highlights brighten toward white.
- Liquid geometry separates into vapor ribbons.
- Condensation droplets dissolve.
- The outer surface expands into a softer atmospheric shell.

Use this transition during Steam abilities, Primordial Tide state switching and Oceanic Collapse.

7. Water Bullets
7.1 Normal Water Bullets
Anticipation

Several small water streams converge around the casting hand.

The streams merge into compact liquid projectiles.

Each projectile briefly compresses before release.

Projectile Geometry

[T05-P0246]
Construct each projectile using:

- A deformed liquid sphere.
- A translucent outer water surface.
- A denser cyan internal current.
- A compressed leading edge.
- A tapered liquid trail.
- Small detached droplets.

The projectile should resemble concentrated moving water rather than a static blue orb.

Use continuous vertex deformation and directional material flow.

Impact

Upon collision:

- The projectile compresses against the impact point.
- A curved liquid splash expands outward.
- Several small water ribbons separate from the main body.
- A thin circular ripple appears.
- Remaining droplets dissipate.

Generate dedicated impact geometry rather than relying exclusively on splash particles.

7.2 Primordial Tide Water Bullets — Oceanic Barrage
Replace the ordinary firing pattern with a continuous rotating barrage.

Recommended initial configuration:

- Eight projectiles per activation.
- Released over approximately 20 ticks.
- Projectiles emerge from a rotating formation around the caster.
- Each projectile travels toward the resolved target direction.

Create a rotating water ring around the caster's upper body.

Individual water spheres form along the ring and launch in rapid succession.

The ring should continuously replenish its visual water currents until the barrage ends.

Consume Water Bottles and magical energy only once.

Use one originating cast ID for the complete barrage.

[T05-P0247]
Balance total damage across the projectiles rather than automatically multiplying the full
ordinary cast damage by eight.

Liquid State

Projectiles appear larger and more fluid.

The rotating formation contains broader water ribbons and stronger cyan currents.

Vapor State

Projectiles form more rapidly.

Each projectile contains a compressed white-blue vapor trail.

Preserve its fundamental Water identity.

8. Waterlung
8.1 Normal Waterlung
Preserve existing Waterlung functionality and acquisition.

Improve its visual feedback without creating an intrusive permanent aura.

When underwater, generate:

- A thin translucent water current near the player's head.
- Small bubbles moving away from the face.
- Subtle cyan highlights.
- A brief circular ripple during activation.

The effect should communicate magical underwater adaptation.

8.2 Primordial Tide Waterlung
While awakened, Waterlung provides:

- Unlimited underwater breathing while the effect remains active.
- Improved underwater movement.
- Improved directional responsiveness.

[T05-P0248]
Recommended underwater movement bonus: 50%.

Reuse existing swimming and movement systems.

Do not overwrite unrelated movement attributes or permanent swimming effects.

Visual Appearance

Generate thin flowing water currents along the player's arms and legs while swimming.

The currents should align with the player's movement direction.

Add a tapered water trail behind the body.

The player's eyes should remain visibly cyan underwater.

The effect should make underwater movement appear smooth and hydrodynamic.

9. Water Summon
9.1 Acquisition
Preserve the existing Water Summon ritual.

Require Water Bullets M2.

9.2 Normal Functionality
Preserve existing Water Summon behavior.

Expand its functionality to support filling empty Glass Bottles.

Water Summon does not require:

- Nearby environmental water.
- Water Bottles.
- Water Vapor.

It creates or replenishes water through magical energy.

Do not create an infinite recursion between bottle consumption and bottle generation.

[T05-P0249]
9.3 Visual Appearance
Generate a small rotating water formation near the targeted container or casting hand.

Thin liquid ribbons converge into a concentrated water sphere.

The sphere gradually contracts as the container fills.

Use:

- Animated liquid surfaces.
- Flowing cyan currents.
- Small condensation droplets.
- A brief circular water ripple.

9.4 Primordial Tide Water Summon
When awakened, refill all eligible empty water-fillable items in the player's inventory.

Examples include:

- Empty Glass Bottles.
- Empty Buckets.
- Other explicitly supported water containers.

Use the existing item registry and container interaction rules.

Do not modify:

- Filled potion bottles.
- Containers already holding another fluid.
- Unrelated inventory items.
- Unsupported modded containers.

Perform the inventory transformation server-side.

Preserve inventory stack rules.

Visual Appearance

Multiple small water streams orbit the player.

The streams converge toward the player's hands before separating into smaller liquid ribbons.

A brief spherical water ripple indicates successful inventory replenishment.

[T05-P0250]
Do not spawn one physical water entity per filled item.

10. Water Walking
10.1 Normal Water Walking
Preserve the existing movement functionality.

Improve its visual representation using thin liquid platforms beneath the player's feet.

Each platform should contain:

- A translucent circular water surface.
- Animated radial ripples.
- A cyan outer boundary.
- Small droplets around the perimeter.
- Subtle internal water currents.

Platforms should appear in response to movement rather than remain permanently visible.

10.2 Primordial Tide Water Walking — Oceanic Path
Allow the player to create temporary water platforms beneath their feet, including over empty
space.

Unlike Jet Stream's cosmetic Air Walk platforms, these platforms must support actual temporary
collision.

Other entities should be able to walk across the platforms while they remain active.

Platform Functionality

Recommended initial defaults:

- Platform diameter: approximately three blocks.
- Platform lifetime: three seconds.
- Maximum active platforms per caster: 24.
- Platforms form only where valid space exists.

Platforms should:

[T05-P0251]
- Support the caster.
- Support other players and qualifying entities.
- Expire automatically.
- Produce no item drops.
- Never become permanent water blocks.
- Never replace protected terrain.
- Never count as environmental water sources.

Use temporary collision geometry or an efficient existing temporary-block system.

Do not generate unnecessary physical entities.

Visual Appearance

Each platform should resemble a thin disc of compressed water suspended in the air.

Construct it using:

- A shallow translucent liquid surface.
- Rotating cyan internal currents.
- Concentric ripples.
- Curved liquid edges.
- Small droplets falling from the perimeter.

During formation, water converges beneath the player's foot and expands into a stable platform.

During expiration, the surface contracts, separates into droplets and disappears.

Provide a short visual indication before collision expires.

Liquid State

Platforms appear broader and contain more pronounced water ripples.

Vapor State

Platforms form more rapidly and contain subtle condensation around their edges.

Do not allow the Vapor State to remove their required collision behavior.

11. Water Pillar

[T05-P0252]
11.1 Normal Water Pillar
Formation

A circular water ripple appears at the targeted location.

Water currents converge toward its center.

A compressed liquid column begins rising.

Pillar Geometry

Construct a three-dimensional water column using:

- A continuously deforming cylindrical surface.
- Multiple upward-moving liquid ribbons.
- Rotating internal currents.
- Cyan surface highlights.
- White foam near turbulent regions.
- Small detached droplets.

The pillar should appear to contain flowing water rather than resemble a rigid blue cylinder.

Dissipation

The upper section separates into liquid ribbons.

The pillar gradually collapses toward its base.

Remaining water dissipates into droplets.

11.2 Primordial Tide Water Pillar
Allow the player to summon multiple controllable Water Pillars.

Recommended initial maximum: three simultaneous pillars per activation.

Reuse existing targeting and control mechanics where possible.

If the current implementation does not support pillar control, use a shared cast controller that
allows the caster to redirect or reposition the active formation through existing ability inputs.

Do not introduce a separate control menu.

Visual Appearance

[T05-P0253]
Several circular water formations appear at valid target locations.

Each pillar rises independently.

Give each pillar:

- Independent surface deformation.
- Independent rotation timing.
- Separate internal currents.
- Individual foam and impact effects.

When redirected, the pillar should bend or flow toward its new position rather than abruptly
teleport its geometry.

Use one originating cast state for the entire formation.

Liquid State

Pillars become broader and more visually substantial.

Vapor State

Pillars form more quickly and produce white vapor near their upper sections.

12. Water Tentacles
12.1 Normal Water Tentacles
Preserve the existing core functionality.

Represent each tentacle using a continuously animated flexible water mesh.

Tentacle Geometry

Construct each tendril along a curved procedural spline.

Use:

- Variable cross-sectional radius.
- A thick base.
- A gradually tapered tip.

[T05-P0254]
- Animated internal water flow.
- Translucent outer liquid surfaces.
- Cyan highlights.
- Detached droplets during rapid movement.

The tentacle must bend smoothly along its entire length.

Avoid constructing the primary shape using disconnected particle segments.

Animation

Each tendril should support:

- Formation.
- Idle movement.
- Target tracking.
- Attack extension.
- Retraction.
- Impact deformation.
- Dissipation.

Synchronize the visible tendril path with its actual gameplay interaction geometry.

12.2 Primordial Tide Water Tentacles
Manifest four independently animated water tendrils around the player.

The tendrils should emerge from a rotating water formation near the torso or lower back.

Each tendril has its own:

- Animation phase.
- Curvature.
- Targeting state.
- Extension timing.
- Impact effect.

Do not make all four tendrils move identically.

Visual Appearance

The tendrils should appear substantial, flexible and continuously flowing.

Internal cyan currents travel from the base toward each tip.

[T05-P0255]
During attacks, the active tendril extends while its internal currents accelerate.

Upon impact, the tip briefly expands into a curved liquid splash.

Liquid State

Tendrils become larger and contain thicker liquid surfaces.

Vapor State

Tendrils extend and respond more rapidly.

Thin steam trails appear during rapid tendril movement.

Preserve one shared resource cost and mastery event per originating activation.

13. Water Prison
13.1 Normal Water Prison
Preserve existing acquisition and gameplay functionality.

Improve the spherical prison's visual quality using layered animated geometry.

Prison Geometry

Construct the prison using:

- A translucent spherical liquid shell.
- Multiple rotating water currents.
- Curved internal ribbons.
- Cyan pressure boundaries.
- Animated surface displacement.
- Small foam regions.
- View-dependent apparent depth.

The imprisoned entity must remain visible inside the sphere.

The sphere should appear to contain moving water rather than resemble a transparent static
bubble.

[T05-P0256]
Formation

Water streams converge around the target.

Curved liquid surfaces assemble into a closed spherical shell.

The internal currents begin rotating once the prison is established.

Dissipation

The shell separates into several curved water ribbons.

The ribbons collapse and disperse into droplets.

13.2 Primordial Tide Water Prison
Create a rotating spherical Water Prison capable of moving with the caster.

Preserve existing imprisonment restrictions and target eligibility.

Maintain the prison's relative position to the caster through a server-authoritative movement
controller.

Validate:

- Collision with solid terrain.
- Maximum movement distance.
- Maximum separation from the caster.
- Existing imprisonment duration.
- Target validity.

Do not move imprisoned entities through solid blocks or protected boundaries.

Visual Appearance

Use multiple independently rotating spherical water layers.

The inner layer should contain dense circulating currents.

The outer layer should contain broader flowing water ribbons.

During movement, the sphere stretches slightly opposite the direction of travel.

Its internal currents adjust continuously.

Liquid State

[T05-P0257]
Increase the prison's size according to the resolved Liquid State profile.

Vapor State

The prison forms more rapidly.

Condensation appears around its surface.

Do not replace the liquid prison with an ordinary steam cloud.

14. Tidal Wave
14.1 Normal Tidal Wave
Preserve existing acquisition and core gameplay behavior.

Tidal Wave should be one of the most visually impressive ordinary Water abilities.

Formation

Water converges into a broad rotating formation near the caster.

The liquid begins rising into a curved wave.

Wave Geometry

Construct the wave using a procedural curved surface with actual thickness.

Include:

- A rising liquid body.
- A curling upper crest.
- Animated internal water currents.
- White foam along the crest.
- Transparent lower edges.
- Multiple overlapping liquid layers.
- Small detached droplets.

The wave should resemble moving ocean water rather than a flat blue wall.

The crest should curl forward while the lower body continuously advances.

[T05-P0258]
Movement

The wave should:

- Maintain a coherent curved silhouette.
- Continuously deform.
- Contain forward-moving internal currents.
- Spread slightly during travel.
- Produce small lateral water ribbons.

Impact

Upon reaching an obstruction or valid target:

- The wave compresses.
- The crest folds forward.
- Water spreads outward.
- Foam and droplets separate from the main body.
- Remaining liquid surfaces dissipate.

14.2 Primordial Tide Tidal Wave
Generate a substantially larger curved wave spreading outward from the player.

Recommended awakened base dimensions: twice the ordinary Tidal Wave dimensions before
state modifiers.

Use a broad crescent-shaped wave front rather than a narrow directional wall.

The awakened wave should contain:

- Multiple independently animated wave layers.
- A taller curling crest.
- Dense internal currents.
- Larger foam regions.
- Curved secondary liquid ribbons.
- Expanding water pressure boundaries.

Liquid State

The wave becomes broader and taller through the Liquid State size modifier.

Vapor State

The wave forms more rapidly.

[T05-P0259]
Steam develops along its turbulent crest and dissipating edges.

Preserve the main liquid wave geometry.

15. Steam Beam
15.1 Acquisition
Preserve the existing Steam Beam recipe and compatible mastery requirements.

Require Steam Engine.

Inspect the current acquisition implementation to identify redundant requirements introduced by
Steam Engine.

Do not silently remove existing mastery requirements without documenting the change.

15.2 Normal Steam Beam
Anticipation

Water and vapor converge around the casting hand.

The water compresses into a small luminous white-blue core.

Steam begins escaping from the forming energy.

Beam Geometry

Construct a concentrated directional beam using:

- A bright pressurized central core.
- Multiple turbulent vapor shells.
- Curved helical steam ribbons.
- Animated internal density.
- Thin pressure rings.
- Soft outer vapor boundaries.

The beam should appear to contain continuously flowing pressurized steam.

Avoid a rigid opaque white cylinder.

[T05-P0260]
The central core should remain relatively narrow while the surrounding vapor expands and
curls.

Impact

Generate a concentrated pressure impact.

Include:

- A brief compressed white flash.
- Expanding vapor rings.
- Turbulent outward steam surfaces.
- Small condensation droplets.

15.3 Primordial Tide Steam Beam
Produce a denser beam with substantially more turbulent vapor surrounding its core.

Add:

- Additional independently animated vapor shells.
- Stronger internal material depth.
- Larger helical steam ribbons.
- More pronounced pressure boundaries.
- A denser impact cloud.

Liquid State

Preserve the awakened beam profile and apply Liquid State cooldown benefits.

Vapor State

Increase Steam Beam damage and reduce startup time.

The beam's vapor should appear more compressed and energetic.

Steam should visibly escape from the player's shoulders during the cast.

16. Steam Split

[T05-P0261]
16.1 Acquisition
Automatically unlock at Steam Beam M2.

Require Steam Engine.

16.2 Normal Functionality
Release two Steam Beams in opposite directions around the player.

Rotate both beams around the caster in a continuous circular sweep.

Recommended initial configuration:

- Two beams separated by 180 degrees.
- One complete rotation.
- Rotation duration: 40 ticks.

Preserve existing Steam Beam interaction rules where appropriate.

Use one shared cast state.

Consume resources only once.

Visual Appearance

A circular steam pressure formation develops around the player's torso.

Two concentrated beams emerge from opposite sides of the formation.

Each beam contains:

- A compressed central core.
- Turbulent outer vapor.
- Curved internal steam ribbons.
- Thin pressure boundaries.
- Condensation trails.

As the beams rotate, generate curved residual vapor trails that follow their previous positions.

The residual trails should dissipate quickly.

They must not create additional damage unless explicitly defined by the gameplay profile.

16.3 Primordial Tide Steam Split

[T05-P0262]
Generate four rotating Steam Beams instead of two.

Position the beams at 90-degree intervals.

All four beams rotate around the caster as one coordinated formation.

Each beam has independently animated vapor turbulence.

Add a rotating circular pressure ring connecting the visual origins of the beams.

The connecting ring is cosmetic unless explicitly assigned gameplay functionality.

Use shared per-target hit intervals to prevent excessive overlapping damage.

Liquid State

Preserve the four-beam formation and apply cooldown benefits.

Vapor State

Increase beam damage and reduce startup time.

Add denser vapor shells and stronger pressure rings.

17. Steam Veil
17.1 Acquisition
Craft using:

- Steam Beam Scroll.
- Ink Sac.
- Diamond.

Require:

- Steam Engine.
- Steam Beam M3.

17.2 Normal Functionality

[T05-P0263]
Create a persistent cloud of steam at the targeted location.

The cloud should:

- Obscure visibility.
- Interfere with qualifying hostile entity targeting.
- Reduce the effectiveness of ordinary visual detection.
- Provide temporary battlefield concealment.

Recommended initial defaults:

- Radius: five blocks.
- Duration: eight seconds.

Implement enemy targeting interference server-side.

Do not permanently clear enemy targets or disable AI.

Do not allow Steam Veil to bypass boss encounter rules or unrelated targeting protections.

Visual Appearance

Construct the cloud using multiple overlapping procedural vapor meshes.

Include:

- Dense internal vapor regions.
- Softer translucent outer layers.
- Continuously deforming cloud surfaces.
- Curved internal vapor currents.
- Detached steam wisps.
- Condensation droplets.

The cloud should expand gradually from its formation point.

Its edges should continuously curl, separate and reconnect.

Avoid using a single opaque white sphere.

Use layered material sampling to create apparent internal depth.

17.3 Primordial Tide Steam Veil
Create a larger, denser cloud that follows the caster.

Recommended awakened radius: eight blocks.

[T05-P0264]
Recommended awakened duration: 12 seconds.

The cloud's movement should follow the caster smoothly rather than snap between positions.

Preserve server-side targeting interference.

The caster should retain sufficient visibility to navigate and use abilities.

Do not make the caster's entire screen opaque.

Liquid State

The cloud contains more visible condensation droplets and pale cyan internal currents.

Vapor State

The cloud appears denser and more turbulent.

The outer vapor surfaces should respond more strongly to the caster's movement.

Do not increase Steam Veil damage through Vapor State unless the ability explicitly has a
damaging component.

18. Pressure Release
18.1 Acquisition
Automatically unlock at Steam Split M3.

Require Steam Engine.

18.2 Normal Functionality
Release accumulated atmospheric steam pressure in an expanding spherical shockwave
centered on the player.

Recommended initial radius: seven blocks.

Use the existing magical energy system.

Do not introduce a separate pressure accumulation resource.

[T05-P0265]
Formation

Steam converges toward the player's torso.

Several curved vapor ribbons compress into a compact spherical formation.

The central sphere briefly becomes denser.

Release

Generate an expanding spherical pressure shell.

Construct the effect using:

- A bright compressed center.
- Multiple translucent spherical surfaces.
- Curved outward vapor ribbons.
- Thin pressure boundaries.
- Rapidly expanding concentric rings.
- Localized distortion where supported.

The shockwave should expand continuously rather than instantly appear at its maximum radius.

Dissipation

The outer shell becomes increasingly transparent.

Remaining vapor separates into curved wisps.

The central pressure formation disappears.

18.3 Primordial Tide Pressure Release
Generate three consecutive expanding spherical pressure waves.

Each successive wave has a larger radius.

Recommended initial configuration:

                                 Radius relative to ordinary Pressure
                      Wave
                                               Release

                     First    1.0x

[T05-P0266]
                     Secon
                           1.4x
                     d

                     Third   1.8x

Recommended interval: eight ticks between waves.

All three waves originate from the same cast.

Divide or configure damage across the complete sequence to avoid unintended triple damage.

Visual Appearance

The first wave should appear narrow and highly compressed.

The second should contain broader vapor surfaces.

The third should produce the largest and most turbulent atmospheric shell.

Each wave must have an independent expansion and dissipation animation.

Liquid State

Preserve the three-wave sequence and apply cooldown benefits.

Vapor State

Increase Steam damage and reduce startup time.

The pressure waves should contain stronger internal turbulence and more pronounced white
pressure boundaries.

19. Awakening — Primordial Tide
Primordial Tide is the primary awakening of the Water discipline.

It represents mastery over both liquid water and atmospheric vapor.

Unlike ordinary awakenings, Primordial Tide supports two interchangeable states:

[T05-P0267]
   1. Liquid State.
   2. Vapor State.

Both states share the same transformation duration, cooldown, mastery and activation record.

They are not separate learnable abilities.

19.1 Acquisition Requirements
Require:

- Any five core Water abilities at M4.
- Steam Beam M3.
- Steam Split M3.
- Heart of the Sea.
- A qualifying interaction with an active Conduit.

Validate all requirements server-side.

19.2 Conduit Awakening Interaction
The player must enter the water surrounding an active Conduit while possessing a Heart of the
Sea.

Recommended implementation:

- Require the player to be submerged.
- Require an active Conduit within eight blocks.
- Require the Heart of the Sea in the player's inventory.
- Validate all mastery requirements.
- Begin a dedicated awakening discovery sequence.
- Permanently unlock Primordial Tide after successful completion.

The Heart of the Sea is an acquisition catalyst.

Recommended behavior: consume one Heart of the Sea when the permanent unlock is
successfully granted.

Do not consume it when requirements are missing.

Do not require a separate Heart of the Sea for subsequent awakening activations.

Do not require an additional boss or trial structure.

[T05-P0268]
19.3 Awakening Discovery Animation
The initial Conduit awakening should have a dedicated visual sequence.

Phase I — Oceanic Resonance

The Conduit begins emitting stronger cyan energy.

Several curved water streams converge toward the player.

The Heart of the Sea produces a brief luminous visual.

Phase II — Water Convergence

Surround the player with multiple rotating water ribbons.

The surrounding liquid currents gradually form a spherical shell.

The shell contracts toward the player's body.

Phase III — Primordial Manifestation

Release a large spherical water ripple.

Translucent water armor assembles around the player.

The player's eyes become luminous cyan.

Two flowing water ribbons form around the body.

Phase IV — Stabilization

The rotating water ring forms beneath the player's feet.

The surrounding currents stabilize.

Award the permanent Primordial Tide unlock.

This discovery animation must not damage nearby entities or consume resources beyond the
defined catalyst.

20. Primordial Tide Global Mechanics

[T05-P0269]
20.1 Transformation Duration
Recommended configurable defaults:

                                     Property             Value

                              Base duration            60 seconds

                                                       180
                              Awakening cooldown
                                                       seconds

                              State-switch cooldown 3 seconds

                              State-switch
                                                       10 ticks
                              animation

Use the existing awakening framework where possible.

20.2 Transformation Mastery
Earn Primordial Tide mastery by successfully using Water and Steam abilities while
transformed.

Activating or switching states does not independently grant mastery.

Recommended mastery progression:

                                                 Relative activation energy
                 Mastery Duration multiplier
                                                            cost

                M1        1.00x                 100%

                M2        1.15x                 95%

                M3        1.30x                 90%

[T05-P0270]
                  M4        1.45x                  85%

                  M5        1.60x                  80%

Use existing transformation mastery thresholds where appropriate.

20.3 State Switching
Primordial Tide initially activates in Liquid State.

While transformed, pressing Sneak switches between Liquid State and Vapor State.

Detect the initial key press rather than continuously switching while Sneak remains held.

Use a server-authoritative state-switch request.

Do not repeatedly switch every tick.

Switching states must not:

- Refresh transformation duration.
- Reset cooldowns.
- Restore magical energy.
- Remove existing ability costs.
- Award transformation mastery.
- Reapply temporary effects as new activations.

Existing projectiles and sustained effects retain their resolved casting profiles.

20.4 State Modifier Profiles
Use the following configurable initial defaults.

                                                                        Vapor
                                 Modifier              Liquid State
                                                                        State

                       Water ability size              +40%           Unchanged

                       Water and Steam cooldowns -30%                 Unchanged

[T05-P0271]
                      Damage received              -20%          Unchanged

                      Steam ability damage         Unchanged +30%

                      Movement speed               Unchanged +25%

                      Water and Steam startup
                                                   Unchanged -40%
                      time

                      Reactive steam retaliation   Disabled      Enabled

                      Orbiting water ribbons       Enabled       Disabled

                      Steam aura                   Minimal       Enabled

Ability-specific awakening enhancements apply in both states.

State modifiers are applied after the individual awakened ability profile has been resolved.

Do not apply the same modifier multiple times.

21. Primordial Tide — Liquid State
21.1 Overall Appearance
Liquid State should resemble a player wearing continuously flowing oceanic armor.

Preserve the player's original skin and body proportions.

The transformation should feel elegant, powerful and fluid rather than bulky.

Its primary visual identity consists of:

- Glowing cyan eyes.
- Translucent liquid armor.

[T05-P0272]
- Two large orbiting water ribbons.
- Rotating water beneath the feet.
- Flowing internal currents.
- Small floating droplets.
- Water ripples during movement.

21.2 Water Armor
Create translucent water armor covering:

- Shoulders.
- Forearms.
- Lower legs.

The armor must follow the player's actual animated model parts.

Do not use rigid blue armor textures as the primary effect.

Construct the armor from curved procedural liquid shells.

Each armor section should contain:

- A translucent outer surface.
- Flowing cyan internal currents.
- Thin luminous edges.
- Continuous surface deformation.
- Small detached droplets.

The player's original appearance should remain visible beneath the water.

Shoulder Armor

Create curved liquid surfaces flowing over each shoulder.

The surfaces should occasionally extend into short trailing water ribbons.

During Steam casting, small white vapor currents escape from the shoulders.

Forearm Armor

Create rotating liquid shells surrounding each forearm.

The shells should respond to casting animations.

During Water ability formation, internal currents accelerate toward the casting hand.

[T05-P0273]
Leg Armor

Create flowing water surfaces surrounding the lower legs.

During movement, the liquid stretches backward into short tapered trails.

During swimming, the trails align with the direction of movement.

21.3 Orbiting Water Ribbons
Generate two large flowing water ribbons around the player.

Each ribbon should:

- Follow an independent curved orbital path.
- Continuously deform.
- Vary in width and thickness.
- Contain animated internal water currents.
- Maintain a translucent liquid surface.
- Produce occasional detached droplets.

The ribbons should orbit at different angles and animation phases.

They must not resemble rigid circular hoops.

Use procedural spline-based ribbon geometry.

During casting, the ribbons should temporarily bend toward the casting location before returning
to their normal orbital paths.

During movement, they should stretch opposite the player's direction of travel.

21.4 Ground Water Ring
Generate a rotating water ring beneath the player's feet.

The ring should contain:

- A thin translucent liquid surface.
- Rotating cyan currents.
- Expanding circular ripples.
- Small droplets around its perimeter.

The ring follows the player without creating actual water blocks.

[T05-P0274]
While airborne, it may remain as a compact suspended liquid formation beneath the feet.

21.5 Footstep Effects
Each qualifying footstep generates a small expanding water ripple.

The ripple should:

- Begin beneath the contacting foot.
- Expand across the nearby surface.
- Contain a thin cyan boundary.
- Fade smoothly.

Do not create permanent water or wet terrain.

21.6 Liquid State Casting Response
During Water ability activation:

- The orbiting ribbons accelerate.
- Internal armor currents converge toward the casting limb.
- The ground water ring expands briefly.
- Additional droplets separate from the armor.

During Steam ability activation:

- Water near the shoulders becomes turbulent.
- Small vapor ribbons emerge.
- Cyan highlights transition briefly toward white.
- The ordinary water armor remains intact.

22. Primordial Tide — Vapor State
22.1 Overall Appearance
Vapor State should feel faster, lighter and more pressurized than Liquid State.

Remove the two large orbiting water ribbons.

Replace them with:

[T05-P0275]
- A thin steam outline around the body.
- Independently animated vapor currents.
- White atmospheric pressure rings.
- Movement-responsive steam trails.
- Bright white-cyan eyes.
- Localized atmospheric distortion.

Preserve the player's original appearance.

Vapor State should not resemble a large opaque cloud surrounding the player.

22.2 Steam Body Outline
Create a thin animated vapor shell following the player's body.

The shell should remain close to the skin and equipment silhouette.

Use:

- Translucent white surfaces.
- Animated internal vapor density.
- Thin luminous pressure edges.
- Small detached steam wisps.
- Continuous surface deformation.

Attach appropriate sections to animated player model parts.

Do not use a single spherical aura.

22.3 Shoulder Vapor
Generate continuous thin steam plumes from the shoulders.

The plumes should:

- Rise while stationary.
- Bend backward during movement.
- Intensify during Steam casting.
- Separate into curved vapor ribbons.
- Dissipate smoothly.

The shoulder effects should provide a recognizable Vapor State silhouette.

22.4 Pressure Rings

[T05-P0276]
Generate thin atmospheric rings around the player.

Recommended locations:

- Torso.
- Wrists.
- Ankles.
- Beneath the feet.

Each ring should briefly form, expand and dissipate.

Do not render all rings continuously at maximum intensity.

Their frequency should respond to movement and casting activity.

22.5 Movement Trails
During rapid movement, generate tapered steam trails behind the player's limbs.

The trails should contain:

- Curved translucent vapor surfaces.
- Animated directional turbulence.
- Soft dissipating boundaries.
- Small condensation droplets.

Trail length should respond to actual movement speed.

22.6 Reactive Steam Retaliation
When the player receives a qualifying direct attack, release a small localized steam pressure
effect against the attacker.

This functions similarly to Thorns.

Recommended initial defaults:

- Retaliation damage: two HP.
- Internal retaliation cooldown: 10 ticks.
- Maximum retaliation range: four blocks.

Do not trigger retaliation from:

- Environmental damage.
- Damage-over-time effects.

[T05-P0277]
- Another retaliation effect.
- Self-generated secondary effects.
- Unrelated non-attack damage.

Respect existing PvP rules.

Retaliation Visual

At the point of impact:

- The steam body outline compresses.
- A short curved vapor burst releases toward the attacker.
- A small pressure ring expands.
- The body outline returns to its stable shape.

The effect should originate from the approximate impact region rather than always from the
player's center.

Do not recursively trigger additional retaliation.

23. Primordial Tide Transformation
Animations
23.1 Ordinary Activation
Recommended animation duration: approximately 60 ticks, synchronized with the existing
transformation startup.

Phase I — Gathering

Water droplets and curved liquid streams converge toward the player.

A rotating water ring forms beneath the feet.

Phase II — Spherical Formation

The surrounding streams merge into a rotating spherical water shell.

Internal currents accelerate.

[T05-P0278]
The sphere gradually contracts.

Phase III — Manifestation

Release an expanding spherical water wave.

Reveal the player with translucent water armor and glowing cyan eyes.

Phase IV — Stabilization

Two large water ribbons emerge and settle into their orbital paths.

The ground water ring stabilizes.

The transformation enters its continuous Liquid State animation.

23.2 Liquid-to-Vapor Transition
When switching to Vapor State:

   1. The two orbiting water ribbons accelerate.
   2. The ribbons become increasingly turbulent.
   3. Their liquid surfaces brighten toward white.
   4. The ribbons separate into curved vapor currents.
   5. The water armor contracts into a thin steam outline.
   6. A small spherical pressure ring expands outward.
   7. Shoulder steam plumes and movement-responsive vapor trails stabilize.

The transition must communicate evaporation rather than an abrupt cosmetic replacement.

23.3 Vapor-to-Liquid Transition
When switching to Liquid State:

   1. The steam outline contracts.
   2. Condensation droplets appear around the player.
   3. Droplets merge into curved liquid surfaces.
   4. Water armor reforms around the limbs.
   5. Two large water ribbons emerge from the condensed moisture.
   6. The ground water ring expands.
   7. Cyan internal currents stabilize.

23.4 Deactivation

[T05-P0279]
When Primordial Tide expires:

- Liquid armor gradually separates into droplets.
- Orbiting ribbons contract and dissipate.
- Steam currents fade.
- Eye illumination returns to normal.
- Ground ripples disappear.
- All temporary state modifiers are removed.

Restore ordinary player rendering and movement states.

24. Ultimate — Oceanic Collapse
Oceanic Collapse is the SS-tier ultimate of the Water discipline.

It represents the convergence of liquid water and atmospheric vapor into a concentrated
spherical pressure formation.

24.1 Acquisition
Automatically unlock Oceanic Collapse when Primordial Tide is permanently unlocked.

Do not require additional crafting.

Do not require Primordial Tide to be active to use the ultimate.

24.2 General Functionality
Oceanic Collapse has three primary casting profiles:

- Ordinary Oceanic Collapse.
- Liquid State Oceanic Collapse.
- Vapor State Oceanic Collapse.

All profiles share:

- Ability ID.
- Individual mastery.
- Cooldown.
- Acquisition record.

[T05-P0280]
Recommended configurable defaults:

                   Property                  Ordinary              Awakened

            Gathering duration      30 ticks                 40 ticks

            Compression duration 20 ticks                    30 ticks

            Release duration        15 ticks                 25 ticks

            Base shockwave
                                    10 blocks                22 blocks
            radius

            Lingering steam cloud None                       12 seconds

            Cooldown                120 seconds              120 seconds

                                    2 bottles or valid       2 bottles or valid
            Water requirement
                                    source                   source

Apply state modifiers after resolving the ordinary or awakened profile.

Preserve ordinary magical energy costs.

Recommended initial energy costs are 30% of maximum magical energy for the ordinary version
and 40% for the awakened version.

24.3 Ordinary Oceanic Collapse
Phase I — Gathering

Water and atmospheric moisture converge around the player.

Generate a massive rotating liquid sphere.

Construct the sphere using:

- A translucent outer water shell.

[T05-P0281]
- Multiple independently rotating internal water layers.
- Broad curved liquid ribbons.
- Cyan internal currents.
- Small detached droplets.
- Thin circular pressure boundaries.

Water streams should converge from multiple directions.

The sphere should appear to contain circulating liquid rather than resemble a static blue orb.

The sphere's surface should continuously deform as the internal currents accelerate.

Phase II — Compression

The sphere gradually contracts.

Its internal water currents become increasingly concentrated.

The outer shell becomes more turbulent.

Cyan highlights brighten toward white.

Water begins transitioning into pressurized steam.

Generate:

- Thin vapor ribbons emerging from the liquid surface.
- Rotating compressed pressure rings.
- Dense internal material movement.
- Increasingly luminous central regions.
- Localized distortion where supported.

The liquid-to-vapor transition must occur continuously.

Phase III — Release

The compressed sphere expands into a medium spherical shockwave of water and steam.

Generate:

- A bright compressed central flash.
- An expanding translucent water shell.
- Multiple curved liquid fronts.
- White vapor layers following the liquid boundary.
- Concentric spherical pressure rings.
- Small detached water droplets.

[T05-P0282]
- Dissipating steam ribbons.

The water shell should form the primary leading boundary.

Steam should expand behind and around the liquid front.

Use per-target hit tracking to prevent repeated unintended damage during expansion.

Phase IV — Dissipation

The expanding shell loses density.

Water surfaces separate into curved ribbons.

Remaining vapor disperses.

Do not leave a persistent steam cloud in the ordinary version.

24.4 Awakened Oceanic Collapse
The awakened version should substantially exceed the ordinary version in visual complexity and
scale.

Do not merely increase the size of the ordinary sphere.

Phase I — Oceanic Gathering

Multiple large water currents converge from the surrounding area.

Create an enormous rotating liquid sphere.

Include:

- Several independently rotating spherical water shells.
- Large curved orbital water ribbons.
- Dense cyan internal currents.
- Multiple rotating pressure boundaries.
- Smaller liquid spheres merging into the main formation.
- Substantial surface deformation.
- Atmospheric condensation around the sphere.

The player's transformation effects should visibly contribute to the gathering sequence.

In Liquid State, the two orbiting water ribbons temporarily merge into the forming sphere.

[T05-P0283]
In Vapor State, shoulder steam and body vapor converge into the sphere's outer atmospheric
layers.

Phase II — Extreme Compression

The enormous sphere contracts toward a concentrated central point.

Internal currents accelerate dramatically.

The liquid layers become progressively denser.

The outer water shell begins transitioning into turbulent white steam.

Generate several independently contracting pressure rings.

The central sphere should become increasingly luminous without obscuring its internal
structure.

Use layered shader sampling and procedural geometry to communicate extreme compression.

Phase III — Oceanic Release

Release a massive expanding spherical shockwave containing both water and steam.

Construct the shockwave using:

- Multiple expanding liquid shells.
- Large curved water fronts.
- Dense white vapor layers.
- Broad spherical pressure boundaries.
- Curved outward liquid ribbons.
- Large foam regions along turbulent edges.
- Detached droplets.
- Localized atmospheric distortion.

The shockwave should maintain a coherent spherical silhouette throughout its expansion.

The visible affected region must correspond to the actual server-side gameplay radius.

Phase IV — Steam Aftermath

After the primary shockwave dissipates, leave a lingering steam cloud throughout the affected
region.

The cloud should gradually lose density over its lifetime.

[T05-P0284]
Construct the aftermath using:

- Multiple overlapping vapor meshes.
- Dense internal cloud regions.
- Curved atmospheric currents.
- Soft outer boundaries.
- Condensation droplets.
- Detached steam wisps.

Do not create a single opaque white sphere covering the entire area.

Use the existing Steam Veil targeting-interference system where appropriate.

Do not repeatedly apply full ultimate damage throughout the aftermath.

Recommended behavior: the aftermath provides temporary concealment and targeting
interference rather than additional continuous ultimate damage.

24.5 Liquid State Oceanic Collapse
Apply the Liquid State Water size modifier to the awakened shockwave.

Visual characteristics:

- Larger liquid shells.
- Broader curved water fronts.
- More pronounced cyan internal currents.
- Larger foam regions.
- More substantial water ribbons.

The liquid portion should dominate the visual identity.

Apply the Liquid State cooldown reduction through the centralized casting profile.

24.6 Vapor State Oceanic Collapse
Apply the Vapor State startup reduction.

Apply the Steam damage bonus only to the resolved Steam damage component of Oceanic
Collapse.

Visual characteristics:

- Faster atmospheric convergence.
- Denser white vapor shells.

[T05-P0285]
- Stronger pressure boundaries.
- More turbulent compression.
- More pronounced steam aftermath.
- Thinner liquid surfaces surrounding a dense vapor core.

The pressurized vapor portion should dominate the visual identity.

Do not apply the Steam damage bonus twice to mixed Water and Steam damage.

24.7 Visual Acceptance
Oceanic Collapse should be the most visually impressive ability in the Water discipline.

Its geometry, material depth, animation, convergence, compression and release must meet or
exceed the existing Divergent Fist benchmark.

Do not rely primarily on:

- Excessive particles.
- Full-screen flashes.
- Screen shake.
- Bloom.
- Oversized static spheres.

The impression of power should come from the continuously animated liquid-to-vapor
transformation and large-scale spherical pressure geometry.

25. Centralized Water Casting Profiles
Water and Steam abilities support three primary gameplay states.

                             Awakened       Water size     Steam damage            Startup
           State
                              abilities      bonus             bonus              reduction

   Ordinary             No                No             No                  No

   Primordial Tide
                        Yes               Yes            No                  No
   Liquid

[T05-P0286]
   Primordial Tide
                        Yes                No              Yes                  Yes
   Vapor

Liquid State also provides cooldown reduction and defense.

Vapor State also provides movement enhancement and reactive retaliation.

All variants share their original ability IDs, mastery and cooldown tracking.

Do not create duplicate learnable ability entries.

25.1 Casting Pipeline
Use the following centralized activation sequence:

   1. Validate ability acquisition.
   2. Validate Steam Engine where required.
   3. Validate cooldown and magical energy.
   4. Determine the original ability tier.
   5. Determine whether Primordial Tide is active.
   6. Resolve Liquid or Vapor State.
   7. Resolve individual ability mastery.
   8. Resolve the individual awakened ability profile.
   9. Apply appropriate state modifiers.
   10.Determine the required water quantity.
   11.Resolve environmental water availability.
   12.Resolve atmospheric extraction availability.
   13.Resolve Water Bottle consumption if necessary.
   14.Validate the final cast.
   15.Consume ordinary magical energy.
   16.Consume required Water Bottles.
   17.Return empty Glass Bottles.
   18.Apply cooldown.
   19.Execute the ability.
   20.Synchronize resolved visual parameters.
   21.Award qualifying mastery.

Do not consume resources before the activation has been successfully validated.

25.2 Cast State Snapshot
Snapshot the following at successful activation:

[T05-P0287]
- Ability ID.
- Individual mastery.
- Awakening state.
- Liquid or Vapor State.
- Resolved damage.
- Resolved geometry.
- Resolved duration.
- Resolved startup.
- Water source type.
- Secondary effect parameters.
- Ownership.
- Unique cast ID.

Existing projectiles, water prisons, platforms, beams and clouds retain their original resolved
properties when the player switches states.

Do not recalculate their damage or geometry every time the caster changes awakening state.

26. Verified Divergent Fist Rendering
Standard
Use the existing Divergent Fist implementation as the minimum technical and visual reference.

Inspect the relevant implementations in:

- DivergentFistLayer.
- PortalMaterials.
- SpellVisuals.
- SpellSurfaces.
- SpellMaterials.
- MagicClient.
- portal_material.fsh.
- portal_material.vsh.

Adapt these references to the current source tree.

26.1 Procedural Geometry
Divergent Fist uses animated procedural shell geometry, circumferential and longitudinal
subdivisions, and detached flame meshes.

[T05-P0288]
Apply equivalent technical principles to Water and Steam.

Potential reusable components include:

- WaterSphereMesh.
- WaterRibbonMesh.
- WaterWaveMesh.
- WaterColumnMesh.
- WaterTentacleMesh.
- WaterPlatformMesh.
- WaterPrisonMesh.
- SteamBeamMesh.
- SteamCloudMesh.
- PressureSphereMesh.
- WaterMaterial.
- SteamMaterial.
- PrimordialTideLayer.
- OceanicCollapseRenderer.

These are conceptual component names.

Adapt them to the existing architecture rather than introducing unnecessary duplicate classes.

26.2 Animated Geometry
Water and Steam meshes must support:

- Continuous time-dependent vertex deformation.
- Independently animated surface layers.
- Smoothly varying cross-sectional dimensions.
- Curved and tapered boundaries.
- Directional material flow.
- Partial-tick interpolation.
- Continuous geometry between adjacent segments.
- Smooth formation and dissipation.

Use spline-based geometry for ribbons and tendrils.

Use deformed spherical meshes for prisons and ultimate formations.

Use curved volumetric-looking surfaces for waves and pressure fronts.

26.3 Shader Architecture

[T05-P0289]
Inspect and extend the existing GLSL portal material architecture.

Reuse suitable existing Water, energy-flow and depth-related materials.

Implement dedicated Water and Steam material profiles where existing materials cannot
achieve the required appearance.

Follow Divergent Fist's independently animated texture sampling and view-dependent apparent
depth techniques.

Major Water and Steam effects should contain multiple internal sampling layers where
appropriate.

Use separate material controls for:

- Surface transparency.
- Internal density.
- Directional flow.
- Foam.
- Condensation.
- Edge illumination.
- Apparent depth.
- Dissipation.

Do not simply recolor existing Fire or Curse shaders.

26.4 Actual Refraction
Treat apparent internal material depth and actual background refraction as separate rendering
features.

Inspect available render targets before implementing scene refraction.

If scene refraction is unavailable:

- Preserve animated internal currents.
- Preserve layered parallax.
- Preserve translucent geometry.
- Preserve convincing liquid surface deformation.

Report the rendering limitation rather than claiming actual environmental refraction exists.

26.5 Model Attachment
Follow Divergent Fist's animated player model-part attachment architecture.

[T05-P0290]
Primordial Tide effects must attach to corresponding animated limbs.

Support:

- Standard and slim player models.
- Left and right arms.
- First-person rendering.
- Third-person rendering.
- Swimming.
- Sprinting.
- Sneaking.
- Gliding.
- Existing casting animations.
- Held items.
- Armor and cosmetic layers.

Do not replace the player's original model.

26.6 Independent Impact Geometry
Follow the architectural approach of SpellVisuals.divergentImpact().

Generate dedicated Water and Steam impact effects.

Relevant impact geometry includes:

- Curved liquid splashes.
- Expanding water ripples.
- Spherical pressure shells.
- Detached liquid ribbons.
- Vapor bursts.
- Condensation droplets.
- Localized pressure rings.

Impact effects must retain the originating ability's material identity.

Do not merely remove the projectile and spawn vanilla splash or cloud particles.

27. Multiplayer Synchronization
Keep Water availability, bottle consumption, movement, damage, awakening state and
acquisition server-authoritative.

[T05-P0291]
Synchronize only the information required to reconstruct effects accurately.

Examples include:

- Ability ID.
- Origin.
- Direction.
- Start tick.
- Duration.
- Water source type.
- Approximate environmental source location.
- Awakening state.
- Liquid or Vapor State.
- Resolved geometry.
- Resolved projectile count.
- Deterministic animation seed.

Generate procedural mesh vertices client-side.

Do not synchronize individual droplets, particles or mesh vertices unnecessarily.

Use appropriate tracking-client synchronization for:

- Moving Water Prisons.
- Controllable Water Pillars.
- Animated Water Tentacles.
- Temporary Water Walking platforms.
- Rotating Steam Split beams.
- Following Steam Veil clouds.
- Primordial Tide state transitions.

28. Rendering Performance
Water contains several potentially expensive translucent effects.

Implement:

- Distance-based geometry resolution.
- Frustum culling.
- Reusable mesh buffers.
- Shared material instances.
- Efficient translucent rendering.

[T05-P0292]
- Configurable particle density.
- Configurable distortion intensity.
- Bounded cloud complexity.
- Effect lifetime limits.
- Efficient spatial queries.
- Appropriate rendering batches.

Large Water and Steam abilities must not create thousands of independent physical entities.

Pay particular attention to overlapping translucent layers.

Avoid excessive transparency overdraw from:

- Water Prison.
- Primordial Tide armor.
- Orbiting water ribbons.
- Steam Veil.
- Oceanic Collapse aftermath.

Preserve the primary silhouette at reduced graphics settings.

Do not replace high-quality geometry with excessive bloom, particles or screen effects.

29. Veil Codex Integration
Update the Water discipline's Technique Path and individual ability entries.

Display:

- Revised recipes.
- Acquisition requirements.
- Individual ability mastery.
- Water Bottle requirements by tier.
- Environmental water source functionality.
- Water Vapor acquisition.
- Nether restrictions.
- Steam Engine acquisition.
- Steam ability progression.
- Primordial Tide acquisition.
- Heart of the Sea and Conduit requirements.
- Transformation mastery.
- Liquid State modifiers.

[T05-P0293]
- Vapor State modifiers.
- State-switch instructions.
- Awakened ability enhancements.
- Oceanic Collapse acquisition.

Do not introduce a permanent Water or Steam resource bar.

Use contextual notifications when an ability cannot activate because water is unavailable.

Display Water and Steam as related branches of the same discipline rather than unrelated
progression trees.

30. Persistence and Migration
Persist:

- Existing learned Water abilities.
- Existing Water ability mastery.
- Water Vapor unlock.
- Steam Engine unlock.
- Learned Steam abilities.
- Steam ability mastery.
- Primordial Tide unlock.
- Primordial Tide mastery.
- Oceanic Collapse unlock.
- Existing ritual discoveries.

Temporary awakening state does not need to persist through death or logout.

Preserve existing player progression.

Do not duplicate abilities, mastery records or permanent rewards.

Existing players who already possess Steam Beam should retain it.

Evaluate how grandfathered Steam Beam access interacts with Steam Engine without removing
legitimately acquired progression.

[T05-P0294]
31. Gameplay Cleanup and Compatibility
- Prevent duplicate Water Bottle consumption.
- Prevent duplicate mastery credits.
- Prevent recursive steam retaliation.
- Prevent recursive secondary projectiles.
- Respect existing PvP rules.
- Respect terrain protection and destruction gamerules.
- Preserve vanilla Nether water-placement restrictions.
- Prevent temporary water platforms from generating drops.
- Prevent temporary Water geometry from becoming a valid water source.
- Validate moving prisons and controllable pillars server-side.
- Prevent imprisonment through solid terrain.
- Clean up expired platforms, prisons, beams, clouds and tendrils.
- Remove temporary transformation modifiers when Primordial Tide ends.
- Preserve unrelated movement and defense modifiers.
- Prevent state switching from resetting cooldowns.
- Preserve existing ritual functionality.
- Preserve unrelated disciplines and rendering assets.
- Ensure gameplay geometry matches rendered geometry.

32. Configuration
Make newly introduced balancing parameters configurable.

Include:

- Environmental water detection radius.
- Bottle requirements by tier.
- Atmospheric extraction dimension restrictions.
- Water Bullets barrage count.
- Awakened Waterlung movement bonus.
- Water Walking platform dimensions.
- Platform lifetime.
- Maximum active platforms.
- Water Pillar count.
- Water Tentacle count.
- Steam Split rotation duration.
- Steam Veil radius and duration.
- Pressure Release radius.

[T05-P0295]
- Pressure wave intervals.
- Primordial Tide duration.
- Awakening cooldown.
- State-switch cooldown.
- Liquid State modifiers.
- Vapor State modifiers.
- Steam retaliation damage.
- Steam retaliation cooldown.
- Oceanic Collapse phase durations.
- Oceanic Collapse radius.
- Ultimate energy costs.
- Aftermath duration.
- Maximum affected entities.
- Visual quality settings.

Use the numerical values in this specification as initial balancing defaults unless they conflict
with existing explicitly preserved mechanics.

> Manual acceptance/report section relocated to `manual/05-water-steam.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

34. Visual Acceptance Criteria
An ability is not visually complete merely because its gameplay functionality works.

Every Water and Steam ability must satisfy the following:

- Recognizable procedural geometry.
- Continuous animated silhouettes.
- Convincing internal liquid or vapor movement.
- Appropriate apparent material depth.
- Distinct formation and release animations.
- Dedicated impact and dissipation effects.
- Accurate model attachment where applicable.
- Readability from multiple viewing angles.
- Visually distinct awakened variants.
- Recognizable Liquid and Vapor State identities.
- Accurate correspondence between gameplay and rendered geometry.
- Acceptable performance during simultaneous casts.
- Minimal reliance on vanilla particles as primary geometry.
- No regressions to existing Divergent Fist rendering.

Divergent Fist is the minimum visual quality benchmark.

Water and Steam must maintain their own artistic identities rather than resemble recolored
Curse, Fire or Wind effects.

35. Implementation Order
Implement and validate the overhaul in the following phases:

   1. Audit existing Water and Steam ability implementations.
   2. Update acquisition requirements and recipes.
   3. Implement Water availability and bottle consumption.
   4. Expand Water Summon container functionality.
   5. Implement Water Vapor.
   6. Implement Steam Engine.
   7. Implement Steam Split.
   8. Implement Steam Veil.
   9. Implement Pressure Release.
   10.Centralize Water and Steam casting profiles.
   11.Implement Primordial Tide acquisition.

[T05-P0299]
   12.Implement Liquid and Vapor State mechanics.
   13.Implement state switching.
   14.Develop reusable procedural Water geometry and materials.
   15.Develop reusable Steam geometry and materials.
   16.Update ordinary Water ability visuals.
   17.Implement awakened Water ability variants.
   18.Implement awakened Steam ability variants.
   19.Implement Primordial Tide transformation rendering.
   20.Implement transformation transition animations.
   21.Implement Oceanic Collapse.
   22.Update Veil Codex integration.
   23.Complete migration, multiplayer and performance testing.

Compile and validate each phase before proceeding.

36. Final Implementation Directive
Implement the Water overhaul as a cohesive extension of Veilbound's existing architecture.

Prioritize environmental resource interaction, centralized water availability calculations, reusable
ability handlers, procedural liquid geometry, atmospheric vapor materials, dual-state
transformation profiles, server-authoritative mechanics and backward-compatible progression.

Do not introduce unnecessary numerical resources, additional HUD bars, duplicate ability
entries or parallel mastery systems.

After implementation, compile the project, resolve compilation errors, perform available tests
and report:

- Implemented features.
- Modified and added classes.
- Modified data and configuration files.
- Rendering architecture changes.
- Water availability behavior.
- Player-data migration behavior.
- Testing results.
- Performance limitations.
- Remaining issues.
- Any deviations from this specification.

[T05-P0300]
Do not silently omit requirements or replace specified mechanics with unrelated alternatives.

The objective is for Water to become one of Veilbound's most versatile, visually polished and
mechanically expressive disciplines.
