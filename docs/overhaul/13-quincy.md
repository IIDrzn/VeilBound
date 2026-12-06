# Tab 13 — Quincy — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/13-quincy.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/13-quincy.md` to locate feature sections without rereading completed work.

**Applicable production profiles:** `blueprints/13-quincy.md` (targeted original entity/form/VFX excerpts; read the relevant feature only). Shared renderer/AI details are indexed in `REFERENCE_MAP.md`.

**Manual testing:** `manual/13-quincy.md` (source acceptance conditions remain binding; user performs in-game checks).

Use Technique Fragment and Veil Matrix terminology without changing stable IDs. Preserve only actual existing internal energy mechanics; do not introduce a universal energy system or HUD.

---

[T13-P0635]
Veilbound — Complete Quincy Discipline
Overhaul

1. Design Philosophy
Quincy progression should revolve around precision, spiritual manipulation, defensive
techniques, mobility and the acquisition of increasingly advanced spiritual abilities.

The discipline contains two parallel progression paths.

Primary Quincy Progression
- Quincy Pendant.
- Heilig Bogen.
- Hirenkyaku.
- Blut Vene.
- Ransōtengai.
- Blut Arterie.
- Vollständig.
- Antithesis.

Secondary Relic Progression
- Empty Wandenreich Medallion.
- Senbonzakura Kageyoshi.
- Hihiō Zabimaru.
- Jakuhō Raikōben.
- Daiguren Hyōrinmaru.

The primary progression represents the development of the player's own Quincy abilities.

The secondary progression represents capturing and mastering the Bankai of designated Soul
Reaper NPCs.

Neither progression path should require completion of the other beyond explicitly stated capture
prerequisites.

Quincy should maintain the following gameplay identities:

[T13-P0636]
- Precise ranged combat.
- Rapid spiritual movement.
- Defensive reinforcement.
- Offensive reinforcement.
- Resistance to movement restrictions.
- Elaborate spiritual transformations.
- Optional Bankai collection.

Maintain Veilbound's existing design philosophy of flashy procedural abilities integrated into
Minecraft survival progression.

2. Remove Numerical Reishi
Completely remove numerical Reishi as a Quincy-specific gameplay resource.

Remove:

- Current Reishi values.
- Maximum Reishi capacity.
- Reishi regeneration.
- Environmental Reishi generation.
- Reishi consumption.
- Reishi capacity upgrades.
- Reishi HUD elements.
- Reishi-dependent casting restrictions.
- Reishi-related networking.
- Reishi-specific progression requirements.

Quincy abilities should use the existing ordinary magical energy system.

Reishi remains a thematic and visual concept representing spiritual matter.

It is not a numerical resource that the player must manage.

Preserve the Quincy Pendant, Quincy Cross and other existing Quincy materials where they
remain relevant.

Audit their existing recipes before changing them.

[T13-P0637]
3. Complete Progression Table
          Ability         Acquisition                         Prerequisites

                     First equip of Quincy
 Heilig Bogen                              Crafted Quincy Pendant
                     Pendant

                     Alternate Heilig
 Arrow Rain                                    Heilig Bogen
                     Bogen mode

 Hirenkyaku          Automatic unlock          Heilig Bogen M2

 Blut Vene           Reishi Temple Trial I     Heilig Bogen learned

 Ransōtengai         Automatic passive         Heilig Bogen M2, Blut Vene M2

 Blut Arterie        Reishi Temple Trial II Trial I completed, Blut Vene M2

                                               Trial II completed, any three ordinary
 Vollständig         Reishi Temple Trial III
                                               active Quincy abilities M3

 Antithesis          Automatic unlock          Vollständig M3

 Empty Wandenreich
                     Crafting                  Required materials
 Medallion

 Senbonzakura        Bankai capture            Heilig Bogen learned

 Jakuhō Raikōben     Bankai capture            Heilig Bogen M3

 Hihiō Zabimaru      Bankai capture            Blut Arterie M3

[T13-P0638]
   Daiguren Hyōrinmaru      Bankai capture           Hirenkyaku M4

Arrow Rain is an alternate casting mode of Heilig Bogen, not an independent learnable ability.

Ransōtengai is a passive and does not count toward active ability requirements.

Stolen Bankai do not count toward ordinary Quincy mastery requirements.

4. Standard Mastery System
Use the existing Veilbound M1–M5 mastery architecture.

Unless an existing ability intentionally uses a different progression curve, use:

                                             Cumulative qualifying
                              Mastery
                                                    uses

                              M1        0

                              M2        15

                              M3        50

                              M4        120

                              M5        250

Mastery must represent meaningful ability usage.

Do not award mastery for repeatedly activating abilities without fulfilling their gameplay purpose.

Examples:

- Heilig Bogen: Successful spiritual arrow attacks.
- Hirenkyaku: Valid spiritual movement.

[T13-P0639]
- Blut Vene: Successfully absorbing incoming damage.
- Blut Arterie: Successful reinforced attacks.
- Ransōtengai: Moving while counteracting qualifying movement restrictions.
- Vollständig: Successful ordinary Quincy ability usage while transformed.
- Antithesis: Successful qualifying damage reversal.
- Stolen Bankai: Successful use of their respective techniques.

Use existing mastery validation intervals where applicable.

Do not award multiple mastery credits solely because one cast affects multiple targets.

Preserve existing mastery records during migration.

5. Quincy Pendant
Acquisition
Preserve the existing Quincy Pendant and Quincy Cross crafting progression.

The first successful equip of a legitimate Quincy Pendant unlocks Heilig Bogen.

The unlock is permanent.

Removing the pendant does not erase mastery or learned abilities.

Do not require players to repeatedly equip the pendant to restore learned abilities.

Appearance
Preserve the existing pendant model where appropriate.

Its appearance should communicate a metallic Quincy accessory with:

- A recognizable Quincy cross.
- Silver or pale metallic surfaces.
- Dark recessed engravings.
- Restrained blue-white spiritual emission.

When Heilig Bogen is manifested, the pendant may briefly illuminate as part of the existing
manifestation sequence.

[T13-P0640]
Do not introduce persistent expensive particles solely because the pendant is equipped.

6. Heilig Bogen
Acquisition
Automatically unlocked when the player first equips a crafted Quincy Pendant.

Gameplay Identity
Heilig Bogen is the foundational Quincy ranged ability.

It manifests a spiritual bow rather than requiring an ordinary Minecraft bow.

Preserve the existing bow functionality, damage, draw timing, energy consumption, projectile
behavior and cooldown unless modification is required to remove numerical Reishi.

The player gathers spiritual energy while drawing the bow.

Releasing the bow fires a spiritual arrow in the resolved aim direction.

Use ordinary magical energy instead of Reishi.

Preserve existing aiming and casting controls.

Mastery
Preserve existing Heilig Bogen mastery improvements where they are already implemented.

Mastery is earned through successful qualifying spiritual arrow attacks.

Heilig Bogen M2 unlocks Hirenkyaku.

Heilig Bogen M3 permits capture of Jakuhō Raikōben.

Heilig Bogen M2 is also one of the prerequisites for Ransōtengai.

Normal Bow Geometry
Construct an actual three-dimensional spiritual bow.

[T13-P0641]
The bow should contain:

- Two curved spiritual limbs.
- Angular outer extensions.
- A defined central grip.
- A luminous bowstring.
- A spiritual arrow nocking point.
- Thin floating spiritual details.

The bow should resemble a constructed spiritual weapon rather than a vanilla bow with blue
particles.

Use curved procedural geometry with angular accents.

The bow's central body should possess a darker translucent blue material surrounded by bright
cyan-white boundaries.

Bow Manifestation
Spiritual currents gather around the casting hand.

A central grip manifests first.

The upper and lower bow limbs extend outward.

Thin spiritual filaments connect the limb tips to form the bowstring.

The complete bow stabilizes around the player's hand.

Drawing Animation
The bowstring must follow the actual draw animation.

As the player draws:

- The bowstring moves backward.
- The bow limbs subtly respond to tension.
- Spiritual currents travel toward the arrow.
- The arrow develops progressively.
- Internal emission increases according to draw progress.

The spiritual arrow should possess:

- A luminous shaft.
- A defined arrowhead.

[T13-P0642]
- Angular spiritual fletching.
- Thin animated internal currents.
- A tapered trailing ribbon.

Release
The bowstring returns to its resting position.

A small circular spiritual ripple expands from the bow.

The arrow travels with a narrow blue-white trail.

The trail should communicate speed without obscuring the arrow's actual position.

Impact
Generate a concentrated blue-white spiritual flash.

Thin angular fragments and a small circular pressure ripple disperse from the impact.

Keep the impact proportional to the resolved attack.

7. Arrow Rain
Acquisition
Available as an alternate Heilig Bogen casting mode.

Do not register Arrow Rain as a separate progression ability.

It shares Heilig Bogen mastery.

Gameplay
Preserve existing Arrow Rain targeting, damage, duration and cooldown behavior.

Remove numerical Reishi consumption.

Use ordinary magical energy.

[T13-P0643]
The player directs spiritual arrows into a designated target area.

Arrows descend repeatedly throughout the resolved attack duration.

VFX
A large geometric spiritual formation appears above the target area.

Construct it from:

- Multiple thin concentric rings.
- Angular Quincy markings.
- Independently rotating geometric sections.
- Thin vertical spiritual currents.
- Blue-white emissive boundaries.

Spiritual arrows manifest within the formation before descending.

Each arrow possesses a readable three-dimensional shape and a tapered trail.

Small circular spiritual impacts appear where arrows land.

The overhead formation dissolves when Arrow Rain ends.

Do not permanently modify terrain unless the existing ability explicitly supports it.

Mastery
Qualifying Arrow Rain usage advances Heilig Bogen mastery.

Do not create a second independent mastery record.

8. Hirenkyaku
Acquisition
Automatically unlocked at Heilig Bogen M2.

Gameplay Identity

[T13-P0644]
Hirenkyaku is the Quincy equivalent of rapid spiritual movement.

Reuse Flash Step's existing movement, targeting, collision and charge architecture wherever
appropriate.

Hirenkyaku must possess its own:

- Registry identity.
- Mastery.
- Cooldown.
- Charge state.
- Casting authorization.
- Visual profile.

Do not share Flash Step's actual cooldown or mastery record.

Functionality
The player rapidly moves in the resolved movement or aim direction using spiritual platforms
beneath their feet.

Preserve the existing Flash Step movement architecture rather than introducing uncontrolled
teleportation.

Respect:

- Solid block collision.
- World borders.
- Valid destination checks.
- Existing movement restrictions.
- Server-authoritative movement.
- Existing protection rules.

Do not permit Hirenkyaku to bypass walls or confinement unless the referenced movement
system explicitly permits it.

Mastery
Use standard M1–M5 thresholds.

Award mastery for valid completed Hirenkyaku movement.

Do not award mastery for failed movement or repeatedly attempting to move into a wall.

[T13-P0645]
Where Flash Step has appropriate mastery-based distance or cooldown improvements, use
them as balancing references without sharing its progression state.

Hirenkyaku M4 permits capture of Daiguren Hyōrinmaru.

VFX — Spiritual Platforms
Manifest thin translucent blue spiritual platforms beneath the player's feet.

Platforms should be constructed from actual geometric surfaces.

Each platform contains:

- A central translucent blue surface.
- Thin angular edges.
- Small Quincy geometric markings.
- Animated internal spiritual currents.
- A white-blue emissive boundary.

The platforms should briefly align with the player's movement direction.

They are cosmetic spiritual formations, not permanent world blocks.

Departure
A thin platform rapidly forms beneath the player.

Spiritual currents gather around the ankles.

The player begins rapid movement.

The departure location retains a short-lived pose-matched spiritual afterimage.

Movement
Long tapered blue-white ribbons extend behind the player.

Additional thin spiritual platform fragments briefly appear along the movement path.

Use directional stretching based on actual movement velocity.

Avoid excessive particle clouds.

Arrival

[T13-P0646]
A final spiritual platform forms beneath the player's destination.

A thin circular blue pressure ripple expands outward.

Trailing ribbons contract and dissolve.

Vollständig Variant
While Vollständig is active:

- Double Hirenkyaku's resolved travel distance.
- Add one maximum charge.
- Do not refill existing charges solely because Vollständig activates.

The platforms become wider and gain secondary geometric layers.

Additional luminous lines travel through the platforms.

Movement trails become longer and more defined.

The player's wings respond to the rapid movement animation.

Departure and arrival effects gain additional spiritual rings.

Preserve valid movement and collision checks.

9. Blut Vene
Acquisition
Complete Reishi Temple Trial I.

Requires Heilig Bogen learned.

Gameplay Identity
Blut Vene is the defensive Quincy reinforcement technique.

It channels spiritual energy through the player's body to protect against incoming attacks.

[T13-P0647]
Preserve the existing Blut Vene defensive behavior, damage mitigation, energy cost and
cooldown.

Remove numerical Reishi requirements.

The normal ability protects against three qualifying incoming hits according to its existing
defensive rules.

Only qualifying damage events should consume protection.

Do not consume protection for canceled damage or damage events that Blut Vene cannot
mitigate.

Mastery
Use existing Blut Vene mastery improvements and thresholds where implemented.

Award mastery when Blut Vene successfully mitigates qualifying damage.

Do not award mastery merely for activating the technique.

Blut Vene M2 unlocks eligibility for:

- Ransōtengai.
- Reishi Temple Trial II.

Blut Vene M3 is required for the Soul Reaper True Shikai reforging progression.

Blut Vene M5 is required for the Soul Reaper Blood Chains progression.

VFX — Defensive Veins
Manifest branching blue spiritual markings across the player's body.

These markings must follow animated model regions.

Include:

- Upper arms.
- Forearms.
- Shoulders.
- Torso.
- Lower legs.
- Optional restrained facial markings.

[T13-P0648]
Use narrow branching geometry or appropriate animated model-surface rendering.

The markings should resemble spiritual energy circulating through the body.

Use:

- Deep blue internal lines.
- Cyan intermediate emission.
- Thin white-blue highlights.
- Animated directional energy movement.

Preserve the player's skin and equipment.

Do not replace the entire player model.

Activation
Blue spiritual currents converge around the torso.

The currents branch outward toward the limbs.

The markings progressively illuminate.

A thin translucent defensive ripple briefly surrounds the player.

Damage Response
When Blut Vene successfully mitigates an attack:

- Nearby vein markings brighten.
- A curved defensive surface briefly manifests at the impact region.
- Blue-white ripples travel outward.
- Spiritual currents return toward the torso.

The defensive surface should appear only when appropriate rather than permanently
surrounding the player with an opaque sphere.

Vollständig Variant
Increase the normal protection capacity from three qualifying hits to five.

Manifest more extensive spiritual markings.

Successful mitigation creates a larger layered defensive shell.

[T13-P0649]
The shell contains:

- A translucent blue surface.
- Geometric Quincy markings.
- Thin emissive boundaries.
- Animated internal currents.

The wings and halo briefly illuminate in response to successful mitigation.

10. Ransōtengai
Acquisition
Automatically unlocked when both requirements are satisfied:

- Heilig Bogen M2.
- Blut Vene M2.

Classification
Passive Quincy ability.

Ransōtengai does not require manual casting.

It does not occupy an ordinary spell slot.

Gameplay Identity
Ransōtengai uses spiritual threads to assist the player's movement when affected by qualifying
movement-restricting effects.

It counteracts movement penalties rather than granting a permanent movement speed increase.

Mastery Scaling
                                      Qualifying movement penalty
                          Mastery
                                                 negated

[T13-P0650]
                       M1       20%

                       M2       40%

                       M3       60%

                       M4       80%

                       M5       100%

For example, if a qualifying effect reduces movement speed by 50%, M3 Ransōtengai negates
60% of that penalty.

The remaining movement penalty is 20%.

Ransōtengai must never increase movement speed above the player's ordinary unrestricted
movement speed solely because a slowing effect is present.

Supported Restrictions
Counteract ordinary qualifying Slowness effects and explicitly supported magical movement
penalties.

Use source-aware movement modifier handling.

Excluded Restrictions
Ransōtengai must not counteract:

- Gravity Magic restrictions.
- Temporal Magic restrictions.
- Physical confinement.
- Solid block collision.
- Water Prison confinement.
- Dimensional restrictions.
- Administrative movement restrictions.
- Other explicitly protected movement mechanics.

Do not globally remove Slowness or overwrite unrelated movement modifiers.

[T13-P0651]
Resolve only the qualifying portion of the movement penalty.

Mastery Objectives
Award mastery when the player meaningfully moves while Ransōtengai is actively counteracting
a qualifying movement restriction.

Do not award mastery for:

- Standing still.
- Merely possessing a Slowness effect.
- Effects that Ransōtengai cannot counteract.
- Creative or spectator movement.
- Teleportation.
- Repeated movement attempts without meaningful displacement.

Use bounded mastery credit intervals.

VFX — Spiritual Marionette Threads
Ransōtengai should visually resemble a spiritual marionette system.

Manifest thin blue spiritual threads attached to animated player joints.

Attachment regions include:

- Wrists.
- Elbows.
- Shoulders.
- Knees.
- Ankles.
- Upper torso.

Threads extend upward toward small floating spiritual anchor points.

Each thread should be a curved three-dimensional ribbon or narrow procedural tube.

Do not use simple rigid lines that ignore player animation.

Thread Material
Use:

- A thin white-blue central filament.

[T13-P0652]
- A translucent cyan outer layer.
- Directional internal spiritual currents.
- Small moving luminous pulses.

The threads should remain thin enough to communicate precision rather than resembling thick
energy tendrils.

Activation
When a qualifying movement penalty is detected:

   1. Small spiritual anchor points manifest around the player.
   2. Thin spiritual filaments extend toward the corresponding joints.
   3. The filaments connect.
   4. The threads tighten as the player begins moving.

Movement Animation
During movement:

- Threads connected to active limbs tighten.
- Threads connected to relaxed limbs develop slight curvature.
- Spiritual pulses travel toward the corresponding joints.
- Anchor points adjust smoothly to player orientation.

During stronger movement restrictions, increase thread tension and emission.

Do not increase the actual number of gameplay modifiers solely because more threads are
visible.

Deactivation
When no qualifying movement penalty remains, the threads gradually retract toward their
anchor points.

The anchor points dissolve.

The passive should not produce constant visual clutter when inactive.

Vollständig Variant
While Vollständig is active, learned Ransōtengai negates 100% of qualifying movement
penalties regardless of mastery.

[T13-P0653]
The normal exclusions still apply.

Replace ordinary floating anchor points with attachment regions around the wings and halo.

Spiritual threads become more luminous and develop additional thin internal filaments.

The transformed appearance should communicate the player's own spiritual power controlling
their movements.

Do not grant Ransōtengai to players who have not learned it.

11. Blut Arterie
Acquisition
Complete Reishi Temple Trial II.

Requirements:

- Trial I completed.
- Blut Vene M2.

Gameplay Identity
Blut Arterie is the offensive counterpart to Blut Vene.

It reinforces the player's offensive spiritual output.

Preserve the existing Blut Arterie offensive bonus, energy cost, cooldown and qualifying attack
behavior.

The normal version reinforces the next qualifying fully drawn Heilig Bogen release.

Arrow Rain and secondary effects should follow existing compatibility rules.

Do not allow individual arrows from one release to consume multiple reinforcement charges.

Mastery
Award mastery when a qualifying reinforced attack successfully resolves.

[T13-P0654]
Do not award mastery merely for activating Blut Arterie.

Blut Arterie M3 permits capture of Hihiō Zabimaru.

VFX — Offensive Veins
Manifest blue spiritual markings that communicate outward energy movement.

Unlike Blut Vene's distributed defensive markings, Blut Arterie should concentrate around:

- The torso.
- Shoulders.
- Casting arm.
- Forearm.
- Wrist.
- Hand.

Spiritual currents travel outward toward the weapon.

Use brighter and more directional emission than Blut Vene.

Activation
Spiritual energy gathers around the torso.

Branching markings illuminate outward toward the casting arm.

A thin rotating spiritual ring forms around the wrist.

The hand and weapon develop a concentrated blue-white glow.

Reinforced Bow Draw
While drawing Heilig Bogen:

- Spiritual currents travel through the arm markings.
- The wrist ring increases in emission.
- Energy transfers into the bow.
- The arrow develops a brighter and denser internal material.
- Thin angular spiritual extensions appear around the arrowhead.

Reinforced Release

[T13-P0655]
The spiritual markings briefly illuminate.

A concentrated pressure ripple expands from the casting hand.

The arrow possesses a more defined spiritual trail.

The offensive markings dissolve when the reinforcement is consumed.

Vollständig Variant
Reinforce the next three qualifying fully drawn Heilig Bogen releases instead of one.

A five-arrow Vollständig release consumes one reinforcement charge, not five.

The offensive markings extend farther across the upper body.

The halo and wings briefly channel visible spiritual currents toward the casting arm.

Do not recursively reinforce secondary projectiles.

12. Reishi Temple Structures
Replace the current fragmented Quincy trial progression with a unified Reishi Temple system.

Reuse existing Reishi Chapel or Reishi Temple structure infrastructure wherever appropriate.

Preserve existing compatible structures and world generation.

Do not require the player to locate three entirely different temples.

Any valid Reishi Temple should support the player's next eligible trial.

Architecture
The temple should feature:

- Pale stone construction.
- White and silver architectural details.
- Blue Quincy markings.
- Tall pillars.
- Geometric floor patterns.
- A central spiritual altar.

[T13-P0656]
- A sufficiently large combat arena.
- Thin ambient spiritual currents.

The structure should communicate Quincy precision and symmetry.

Altar Appearance
Construct a raised central altar with:

- A large Quincy cross.
- Engraved concentric geometric rings.
- Recessed spiritual channels.
- Blue-white emissive markings.
- A central activation surface.

When a trial becomes active, spiritual currents illuminate the altar and surrounding floor
patterns.

Do not require numerical Reishi to activate the altar.

Trial Selection
Interacting with the altar displays:

- Current trial.
- Prerequisites.
- Completion status.
- Trial objective.
- Reward.
- Retry availability.

Only the player's next incomplete eligible trial should be available.

Previously completed trials must not grant duplicate progression rewards.

Use existing TrialAltar infrastructure wherever possible.

13. Reishi Temple Trial I — Defensive
Foundation

[T13-P0657]
Requirements
Heilig Bogen learned.

Objective
Defeat three Quincy Skeletons within the temple arena.

The encounter should test the player's foundational ranged combat ability.

Enemies
Use existing compatible Quincy Skeleton entities where available.

Each enemy uses spiritual ranged attacks.

Avoid giving Trial I enemies advanced Vollständig techniques.

Reward
Permanently unlock Blut Vene.

The reward should be granted through the existing progression system.

Do not require an additional scroll craft after successful completion.

Completion VFX
The altar illuminates.

Blue spiritual currents converge around the player.

Branching defensive markings briefly manifest across the player's body.

The Veil Codex updates to display Blut Vene.

14. Reishi Temple Trial II — Offensive
Reinforcement

[T13-P0658]
Requirements
- Trial I completed.
- Blut Vene M2.

Objective
Defeat three specialized Quincy enemies.

Suggested encounter composition:

                         Enemy                          Role

                    Quincy Archer      Spiritual ranged attacks

                                       Rapid movement and reinforced
                    Quincy Striker
                                       attacks

                    Quincy Defender Defensive spiritual reinforcement

Reuse existing compatible entities and AI infrastructure.

The encounter should test the player's ability to combine Heilig Bogen, Hirenkyaku and Blut
Vene.

Reward
Permanently unlock Blut Arterie.

Completion VFX
Spiritual currents gather around the altar.

Blue-white markings extend across the player's casting arm.

A concentrated spiritual ring manifests around the wrist.

The Veil Codex updates to display Blut Arterie.

[T13-P0659]
15. Reishi Temple Trial III — Quincy
Ascension
Requirements
- Trial II completed.
- Any three ordinary active Quincy abilities at M3 or higher.

Eligible abilities include:

- Heilig Bogen.
- Hirenkyaku.
- Blut Vene.
- Blut Arterie.

Arrow Rain does not count independently.

Ransōtengai does not count because it is passive.

Stolen Bankai do not count.

Objective
Defeat a Quincy Ascendant.

The encounter should represent the player's final ordinary Quincy ascension trial.

Quincy Ascendant
Use a dedicated humanoid Quincy enemy or repurpose an existing compatible advanced
Quincy NPC.

The Ascendant uses:

- Heilig Bogen.
- Arrow Rain.
- Hirenkyaku.
- Blut Vene.
- Blut Arterie.

[T13-P0660]
At 50% health, the Ascendant activates Vollständig.

During the transformed phase, it uses the corresponding enhanced Quincy abilities.

Use independent NPC cooldowns and balancing values.

Do not give the NPC player mastery progression.

Transformation VFX
When the Ascendant transforms:

- Spiritual currents converge around its body.
- Blue-white geometric rings assemble.
- Wings manifest from the back.
- A halo forms above the head.
- A spiritual pressure ripple expands across the arena.

The NPC's transformation should use the same rendering architecture as the player version.

Reward
Permanently unlock Vollständig.

Remove any requirement to complete a separate Sternritter Sanctum encounter for Vollständig.

Preserve Sternritter structures for other existing content.

16. Shared Trial Rules
All three trials must support:

- Server-authoritative eligibility.
- Per-player progression.
- Existing party and contribution rules.
- Arena protection.
- Encounter ownership.
- Valid reward delivery.
- Persistent completion records.
- Safe encounter cleanup.
- Configurable retry delays.

[T13-P0661]
Use a proposed default retry delay of 60 seconds after failure.

Failure must not remove previously completed trials.

Do not consume permanent progression materials when an invalid trial activation is attempted.

Do not grant rewards for unrelated naturally spawned enemies.

Track trial-specific enemy identities and encounter identifiers.

17. Vollständig
Acquisition
Complete Reishi Temple Trial III.

Classification
Quincy awakening transformation.

Gameplay
Preserve existing Vollständig:

- Base duration.
- Activation timing.
- Ordinary energy cost.
- Recurring upkeep.
- Cooldown.
- Existing general transformation bonuses.

Remove all numerical Reishi dependencies.

Do not introduce a new Quincy resource.

Vollständig enhances ordinary Quincy abilities through dedicated transformed variants.

It does not enhance stolen Bankai.

Mastery

[T13-P0662]
Award mastery through successful qualifying ordinary Quincy ability usage while Vollständig is
active.

Do not award mastery for:

- Remaining transformed without using abilities.
- Stolen Bankai usage.
- Repeated failed casts.
- Cosmetic effects.
- Secondary projectiles independently.

Use standard transformation mastery scaling.

                                                                   Upkeep
                         Mastery Duration multiplier
                                                                  reduction

                         M1        1.00×                     0%

                         M2        1.15×                     5%

                         M3        1.30×                     10%

                         M4        1.45×                     15%

                         M5        1.60×                     20%

Apply upkeep reduction to recurring transformation energy consumption.

Do not automatically apply it to initial activation costs.

Vollständig M3 automatically unlocks Antithesis.

18. Vollständig Cosmetics
Vollständig must possess a recognizable spiritual transformation silhouette.

Preserve the player's skin and identity.

[T13-P0663]
Do not replace the player with an unrelated humanoid model.

Wings
Manifest two large independently animated spiritual wings extending from the player's back.

Each wing consists of:

- A central spiritual root.
- Several large angular structural sections.
- Floating geometric extensions.
- Thin connecting spiritual currents.
- Defined luminous outer edges.

Use actual three-dimensional geometry.

The wings should resemble constructed spiritual matter rather than biological feathered wings.

Individual sections may remain slightly separated while connected by spiritual filaments.

Wing Material
Use:

- Translucent cyan-blue internal surfaces.
- White-blue emissive edges.
- Darker blue intermediate regions.
- Animated internal spiritual currents.
- Layered apparent depth.

Avoid completely white wings with no readable internal structure.

Wing Animation
While idle:

- Wings remain partially extended.
- Individual sections gently adjust.
- Spiritual currents circulate slowly.

While running:

- Wings angle backward.
- Floating sections align with movement.

[T13-P0664]
- Thin spiritual ribbons trail behind.

While casting:

- Wings extend outward.
- Internal emission increases.
- Spiritual currents travel toward the casting arm.

During Hirenkyaku:

- Wings briefly align with the movement direction.
- Outer sections stretch backward visually.
- Additional tapered spiritual trails appear.

Do not grant flight solely because wings are visible.

Preserve existing flight behavior if Vollständig already supports it.

Halo
Manifest a floating geometric halo above the player's head.

Construct it from:

- A primary circular spiritual ring.
- Independently rotating angular segments.
- Quincy cross-inspired markings.
- Thin connecting filaments.
- Blue-white emissive boundaries.

The halo should follow player orientation smoothly.

It should remain separate from the player's head geometry.

During advanced ability casts, the halo rotates more rapidly and briefly increases emission.

Body Markings
Manifest restrained spiritual markings around:

- Shoulders.
- Forearms.
- Torso.
- Lower legs.

[T13-P0665]
Use thin angular Quincy-inspired patterns.

Preserve skin, armor and held items wherever compatible.

Aura
Generate a controlled spiritual aura surrounding the player.

Use thin rising ribbons, floating geometric fragments and occasional circular spiritual ripples.

Do not obscure the wings or player model with excessive particles.

19. Vollständig Transformation Animation
Phase I — Spiritual Gathering
Blue-white spiritual currents converge around the player's feet and torso.

A geometric spiritual formation develops beneath the player.

Small luminous fragments begin rising.

Phase II — Body Reinforcement
Spiritual markings illuminate across the body.

Thin currents extend toward the shoulders.

The player's aura increases in intensity.

Phase III — Wing Construction
Spiritual roots manifest behind the shoulders.

Large geometric wing sections assemble progressively.

Additional floating sections extend outward.

Connecting spiritual currents stabilize the wings.

[T13-P0666]
Phase IV — Halo Manifestation
A thin spiritual ring forms above the head.

Angular segments assemble around the ring.

The Quincy markings illuminate.

The halo begins rotating.

Phase V — Ascension
The wings briefly extend into their complete formation.

A large circular spiritual pressure ripple expands outward.

The aura stabilizes.

The transformation becomes fully active.

Use existing transformation activation timing.

Do not unnecessarily increase gameplay startup solely to accommodate cosmetic animation.

Deactivation
The halo separates into luminous geometric fragments.

The wings progressively dissolve from their outer sections toward their roots.

Body markings fade.

Spiritual currents contract toward the player.

Remove only Vollständig-owned modifiers and effects.

20. Vollständig Heilig Bogen
Gameplay
Replace the normal single-arrow release with five spiritual arrows in a controlled spread.

[T13-P0667]
The arrows share the resolved attack's damage budget.

Do not independently apply the full normal arrow damage to all five arrows unless existing
balancing explicitly requires it.

Apply mastery and offensive reinforcement once per release.

Bow Appearance
Manifest a larger, more elaborate spiritual bow.

The transformed bow contains:

- Extended curved limbs.
- Additional angular outer branches.
- Floating spiritual segments.
- Multiple connecting spiritual filaments.
- A more defined central grip.
- A luminous bowstring.
- Blue-white internal currents.

The silhouette should remain recognizably bow-shaped.

Draw Animation
Five spiritual arrows gradually manifest.

Energy flows from the wings and halo toward the casting arm.

The bow limbs respond to draw tension.

Floating geometric sections rotate into alignment.

Release
The five arrows separate into their resolved spread.

A large geometric spiritual ripple expands from the bow.

Thin luminous trails follow each arrow.

Do not generate additional mastery or consume additional Blut Arterie charges for individual
arrows.

[T13-P0668]
21. Vollständig Arrow Rain
Enhance the existing Arrow Rain into a larger continuous spiritual barrage.

The overhead spiritual formation gains:

- Additional concentric rings.
- Larger angular sections.
- Multiple arrow manifestation regions.
- Rotating Quincy markings.
- Stronger vertical spiritual currents.

Spiritual arrows descend continuously throughout the resolved ability duration.

Use shared cast ownership and bounded per-target damage intervals.

Do not allow visual arrow density to unintentionally multiply gameplay damage.

Preserve the existing ability's alternate-mode relationship with Heilig Bogen.

22. Complete Vollständig Enhancement
Table
        Ability               Normal                                Vollständig

   Heilig Bogen Existing single-arrow release       Five-arrow spread

   Arrow Rain Existing barrage                      Larger continuous barrage

                                                    Double distance, one additional maximum
   Hirenkyaku Standard spiritual movement
                                                    charge

   Blut Vene      Three qualifying protected hits   Five qualifying protected hits

[T13-P0669]
  Blut Arterie One reinforced release             Three reinforced releases

  Ransōtengai Mastery-dependent mitigation        Full qualifying movement penalty mitigation

                Three-second window, 65%
  Antithesis                                      Six-second window, 85% reversal
                reversal

All transformed variants share their normal ability's mastery and cooldown identity.

Activating or deactivating Vollständig must not reset ordinary Quincy cooldowns.

Do not refill ability charges solely because the transformation changes maximum capacity.

23. Antithesis
Acquisition
Automatically unlocked at Vollständig M3.

Gameplay Identity
Antithesis is the advanced Quincy ability that reverses qualifying damage events between the
caster and a designated opponent.

Preserve the existing Antithesis gameplay handler wherever implemented.

Use the following proposed baseline if equivalent values are not already defined.

Normal Variant
- Reversal window: Three seconds.
- Reversal percentage: 65%.

Vollständig Variant
- Reversal window: Six seconds.

[T13-P0670]
- Reversal percentage: 85%.

Use the existing valid target selection system.

Track qualifying damage during the resolved reversal window.

Apply the reversal according to the existing Antithesis mechanic.

Do not create unlimited healing or recursive damage reversal.

Exclude:

- Previously reversed damage.
- Administrative damage.
- Invalid environmental damage.
- Self-generated damage loops.
- Damage events explicitly excluded by existing rules.

Apply appropriate health and damage caps.

Antithesis must not recursively trigger another Antithesis.

Mastery
Award mastery only when a qualifying reversal successfully resolves.

Use standard mastery thresholds unless the existing ability intentionally uses different
requirements.

VFX
Manifest two distinct spiritual formations associated with the caster and target.

Each formation consists of:

- Thin concentric rings.
- Angular Quincy markings.
- Rotating geometric sections.
- Blue-white spiritual currents.

The formations rotate in opposite directions.

Thin curved spiritual ribbons connect the two entities.

Internal energy moves along the ribbons to communicate reversal.

[T13-P0671]
Reversal Resolution
Both formations briefly contract.

The connecting currents change direction.

A concentrated spiritual ripple appears around both entities.

The formations dissolve.

Vollständig Variant
Increase the size and complexity of the formations.

Add secondary rings and more defined geometric sections.

The player's halo and wings illuminate.

Additional spiritual currents connect the formations.

Do not create a physical projectile unless the existing ability requires one.

24. Wandenreich Medallion System
Introduce a separate Quincy relic progression centered around capturing Bankai.

Initially support exactly four Bankai:

- Senbonzakura Kageyoshi.
- Hihiō Zabimaru.
- Jakuhō Raikōben.
- Daiguren Hyōrinmaru.

Use Renji's original skeletal serpent Bankai.

Do not implement Sōō Zabimaru.

Use Tōshirō's original Daiguren Hyōrinmaru.

Do not implement the mature adult transformation.

All four stolen Bankai are S-tier relic abilities.

[T13-P0672]
Do not introduce additional stealable Bankai during this overhaul.

25. Empty Wandenreich Medallion
Crafting
Use:

- Four Silver Ingots, or Iron Ingots if silver does not exist.
- Two Spirit Gems.
- One Darkness Gem.
- One Quincy Cross.
- One Espada Crest.

Inspect existing registered materials before selecting Silver or Iron.

Do not introduce a new silver material system solely for this recipe.

Appearance
The medallion should possess:

- A circular metallic body.
- A raised outer rim.
- A recessed central capture surface.
- A recognizable Quincy cross.
- Engraved spiritual markings.
- Restrained blue-white emission.

The empty medallion has an unoccupied central surface.

It cannot cast a Bankai.

26. Bankai Capture
Controls

[T13-P0673]
Right-click a compatible Soul Reaper NPC while holding an empty Wandenreich Medallion.

Universal Requirements
- Heilig Bogen learned.
- Bankai-specific capture prerequisite satisfied.
- Target is alive.
- Target possesses a supported Bankai.
- Target is strictly below 50% maximum health.
- Target has not previously been spiritually depleted.
- Player holds a valid empty medallion.
- Target is within valid interaction range.

The NPC does not need to have its Bankai actively manifested.

The NPC does not need to be defeated.

Capture Prerequisites
                                  Bankai             Requirement

                           Senbonzakura           Heilig Bogen learned

                           Jakuhō Raikōben        Heilig Bogen M3

                           Hihiō Zabimaru         Blut Arterie M3

                           Daiguren Hyōrinmaru Hirenkyaku M4

Successful Capture
Convert the empty medallion into a filled medallion containing the corresponding Bankai.

Permanently remove all Soul Reaper powers from the targeted NPC.

This includes:

- Active Bankai.
- Active Shikai.

[T13-P0674]
- Soul Reaper transformation bonuses.
- Soul Reaper spellcasting.
- Spiritual movement techniques.
- Soul Reaper-owned persistent effects.

The NPC retains ordinary movement, remaining health and basic non-spiritual combat
functionality.

Do not heal or damage the NPC solely because capture succeeds.

Persist spiritual depletion through:

- AI resets.
- Chunk unloading.
- Server restarts.
- Target changes.
- Combat termination.

Prevent duplicate captures.

Never permanently remove NPC powers without successfully committing the filled medallion
reward.

Initially restrict capture to designated NPCs.

Do not implement PvP Bankai theft.

27. Bankai Capture VFX
Phase I — Resonance
The medallion's Quincy cross illuminates.

Thin geometric rings assemble around its central capture surface.

Phase II — Spiritual Extraction
A spiritual formation appears around the target.

Curved spiritual ribbons connect the target to the medallion.

[T13-P0675]
Directional internal currents communicate spiritual matter transferring into the relic.

Use Bankai-specific extraction appearances.

                     Bankai                       Extraction appearance

             Senbonzakura            Pink petals and spiritual ribbons

             Hihiō Zabimaru          Ivory skeletal fragments and crimson currents

             Jakuhō Raikōben         Golden fragments and white-gold currents

                                     Pale blue crystalline fragments and frost
             Daiguren Hyōrinmaru
                                     currents

If the target's Bankai is active, dissolve its manifestation.

Phase III — Compression
Extracted spiritual matter converges above the medallion.

Blue-white Quincy rings rotate around the formation.

The captured energy contracts.

Phase IV — Sealing
The captured energy enters the recessed central surface.

The Quincy cross briefly illuminates.

A circular spiritual ripple expands outward.

The medallion transitions to its filled appearance.

Resolve the actual server-side capture transaction before playing the cosmetic sequence.

[T13-P0676]
28. Bankai NPCs and Structures
Introduce or repurpose four designated Soul Reaper NPCs.

                                                  Proposed
                           NPC                                      Structure
                                                   health

                                                             Cherry Blossom
             Senbonzakura Captain               300 HP
                                                             Estate

             Jakuhō Raikōben Captain            350 HP       Silent Pavilion

             Hihiō Zabimaru Lieutenant          400 HP       Serpent Shrine

             Daiguren Hyōrinmaru Captain 500 HP              Frozen Citadel

Each NPC uses its corresponding Bankai.

NPCs may also use compatible existing Soul Reaper techniques.

Reuse player Bankai gameplay and rendering handlers with independent NPC balancing
parameters.

Cherry Blossom Estate
Generate a traditional Japanese-inspired spiritual estate containing:

- Cherry blossom trees.
- Stone pathways.
- Decorative courtyards.
- Spiritual training grounds.
- A large central arena.
- Pink spiritual architectural details.

Silent Pavilion
Generate a secluded spiritual training compound in forest or bamboo environments.

[T13-P0677]
Include:

- Dark wooden architecture.
- Pale stone foundations.
- Gold spiritual markings.
- Covered walkways.
- Training courtyards.
- An open encounter arena.

Serpent Shrine
Generate a large spiritual shrine containing:

- Red and dark stone architecture.
- Skeletal serpent statues.
- Crimson spiritual markings.
- Tall pillars.
- Wide courtyards.
- A spacious encounter arena.

Frozen Citadel
Generate a rare spiritual fortress in snowy mountain environments.

Include:

- Packed ice and pale stone.
- Crystalline formations.
- Frozen pillars.
- Elevated platforms.
- Blue spiritual markings.
- A large arena with sufficient vertical space.

Reuse existing structure generation infrastructure.

Do not introduce a separate dimension for each Bankai.

29. Filled Medallion Appearance
Preserve the metallic body and Quincy cross across every variant.

[T13-P0678]
Senbonzakura
- Pink central capture surface.
- Small animated petal-shaped currents.
- Pale pink emission.

Hihiō Zabimaru
- Deep crimson central surface.
- Ivory skeletal engravings.
- Thin red internal currents.
- Segmented serpent motif.

Jakuhō Raikōben
- Golden central surface.
- Angular golden engravings.
- White-gold internal emission.
- Circular spiritual compression patterns.

Daiguren Hyōrinmaru
- Pale cyan crystalline surface.
- Angular frost patterns.
- Blue-white internal currents.
- Small ice-flower engraving.

Use animated item materials where supported.

Do not continuously generate world-space particles from inventory items.

30. Shared Medallion Functionality
Each medallion stores exactly one validated Bankai identifier.

Filled medallions are not consumed when used.

Right-click activates the corresponding Bankai.

[T13-P0679]
Do not grant ordinary spellbook acquisition.

Do not require the Bankai to occupy an ordinary spell slot.

Do not require the Quincy Pendant to be held simultaneously.

Use ordinary magical energy.

Each Bankai has independent player-specific mastery.

All medallions containing the same Bankai share:

- Mastery.
- Cooldown identity.
- Technique cooldowns.
- Relevant activation restrictions.

Trading a medallion does not transfer mastery.

Obtaining another medallion does not reset mastery or cooldowns.

31. Senbonzakura Kageyoshi
Acquisition
Capture the Senbonzakura Captain below 50% health using an empty medallion.

Requires Heilig Bogen learned.

Activation
Right-click the filled medallion.

Directly execute the existing Senbonzakura ability.

Do not introduce an additional activation sequence or startup delay.

Gameplay
Preserve all existing:

[T13-P0680]
- Damage.
- Targeting.
- Geometry.
- Duration.
- Energy consumption.
- Cooldown.
- Mastery improvements.
- Ability interactions.
- Casting animations.
- Visual effects.

VFX
Preserve the existing pink spiritual petal formations and all current rendering functionality.

Do not redesign Senbonzakura solely because its acquisition changes.

Mastery
Preserve the existing Senbonzakura mastery record and objectives.

Remove ordinary Soul Reaper spellbook acquisition and casting authorization.

Preserve its registry identity and underlying gameplay handler.

Do not introduce a Vollständig variant.

32. Hihiō Zabimaru
Acquisition
Capture the Hihiō Zabimaru Lieutenant below 50% health.

Requires Blut Arterie M3.

Classification
Sustained Bankai manifestation.

[T13-P0681]
Gameplay Identity
Hihiō Zabimaru specializes in medium-range combat, segmented spiritual weapon manipulation
and wide sweeping attacks.

Base Parameters
                              Attribute                Value

                      Duration                 45 seconds

                      Cooldown                 120 seconds

                      Base reach               14 blocks

                      Movement speed
                                               10%
                      penalty

                      Resource                 Ordinary magical energy

Use ordinary transformation upkeep.

Controls
                                    Input                  Function

                     Right-click medallion           Activate Bankai

                     Left-click while active         Serpent Strike

                     Shift + left-click              Sweeping Strike

                     Shift + right-click             Hikotsu Taihō

[T13-P0682]
                                                           Deactivate
                       Ordinary right-click while active
                                                           Bankai

Hikotsu Taihō requires M3.

Switching away from the medallion terminates the manifestation.

Prevent ordinary melee and Bankai attacks from unintentionally executing together.

33. Hihiō Zabimaru Manifestation and
Cosmetics
Manifest an enormous skeletal serpent connected to the player's casting hand.

The serpent consists of:

- A detailed skeletal head.
- An independently animated jaw.
- Multiple rigid ivory bone segments.
- Angular skeletal protrusions.
- Crimson spiritual connections.
- A tapered terminal section.

Use a procedural curved movement path.

Each segment independently follows and rotates along the curve.

Do not render the serpent as one rigid model.

Skeletal Material
Use:

- Ivory exterior surfaces.
- Dark recessed bone regions.
- Defined angular boundaries.
- Subtle material variation.
- Crimson spiritual currents between segments.

[T13-P0683]
The bone segments should appear solid.

The connecting spiritual matter should appear translucent and animated.

Player Cosmetics
Manifest:

- A fur shoulder mantle.
- Subtle crimson spiritual markings.
- Thin spiritual currents around the casting arm.

Preserve the player's skin and unrelated equipment.

Idle Animation
The serpent rests in a loose curved formation beside and behind the player.

Its head independently adjusts toward the player's orientation.

Individual bone segments exhibit subtle movement.

Crimson energy travels between segments.

Movement Animation
During running, the serpent extends backward.

Its curve responds to player acceleration.

During turning, the head adjusts first and the remaining segments follow smoothly.

Activation
   1. Crimson spiritual currents gather around the medallion.
   2. Skeletal segments progressively manifest along a curved path.
   3. The skeletal head assembles.
   4. The jaw briefly opens.
   5. Crimson connecting currents stabilize.
   6. The fur mantle manifests.

Deactivation

[T13-P0684]
The skeletal segments dissolve into spiritual fragments.

Crimson currents contract toward the medallion.

The mantle disappears.

Remove all Bankai-owned movement modifiers.

34. Serpent Strike
Gameplay
The serpent extends toward the player's resolved aim direction.

The head performs the primary attack.

Following segments form a continuous curved extension.

The serpent retracts after completing the attack.

                                      Attribute        Value

                                   Damage            16 HP

                                   Base reach        14 blocks

                                                     1.2
                                   Attack interval
                                                     seconds

VFX
During extension:

- Bone segments rotate along the attack curve.
- Crimson connections stretch.
- The jaw opens near the impact region.
- Thin red spiritual ribbons follow the movement path.

[T13-P0685]
On impact:

- A concentrated crimson spiritual flash appears.
- A curved pressure ripple expands.
- Small ivory and red cosmetic fragments disperse.

Do not create separate damaging entities for every segment.

35. Sweeping Strike
Gameplay
The serpent performs a wide horizontal sweep around the player.

                                    Attribute     Value

                                    Damage 12 HP

                                    Radius      8 blocks

                                                180
                                    Base arc
                                                degrees

                                    Cooldown 4 seconds

At M5, increase the sweep to 360 degrees.

Each target receives damage only once per sweep.

VFX
The serpent curves outward into a broad sweeping formation.

Individual segments rotate along the animated path.

A thick crimson crescent follows the serpent's movement.

[T13-P0686]
The crescent possesses:

- A luminous leading boundary.
- Dark crimson internal material.
- Animated directional energy currents.
- Thin trailing spiritual ribbons.

The visual sweep must correspond to the resolved attack area.

36. Hikotsu Taihō
Acquisition
Automatically available within Hihiō Zabimaru at M3.

Do not create a separate learnable spell.

Gameplay
The serpent raises its head and releases a concentrated crimson spiritual beam.

                                     Attribute     Value

                                     Damage 30 HP

                                     Range       28 blocks

                                                 1.5
                                     Startup
                                                 seconds

                                     Cooldown 15 seconds

At M5, increase beam geometry by 50%.

Charging VFX

[T13-P0687]
The skeletal jaw opens.

A concentrated spiritual sphere develops within the mouth.

Crimson currents travel through the connections between bone segments toward the head.

The sphere contains:

- A white-red central core.
- Dark crimson intermediate layers.
- Independently rotating spiritual filaments.
- Animated internal material depth.
- A thin outer compression ring.

Release VFX
Manifest a thick three-dimensional spiritual beam.

Use white-red central emission, dark crimson outer surfaces and rotating spiral currents.

Reuse suitable existing Cero rendering infrastructure.

The serpent remains connected to the player throughout the technique.

37. Hihiō Zabimaru Mastery
             Mastery                           Improvement

             M1        Base manifestation, Serpent Strike, Sweeping Strike

             M2        Serpent Strike reach increases to 16 blocks

             M3        Unlock Hikotsu Taihō

             M4        Serpent Strike reach increases to 20 blocks

[T13-P0688]
                       360-degree sweep, Hikotsu Taihō geometry increased by
              M5
                       50%

Use standard cumulative mastery thresholds.

Award mastery through successful qualifying Bankai attacks.

Do not award mastery for idle manifestation.

Apply standardized transformation duration and upkeep scaling.

All secondary techniques share Hihiō Zabimaru mastery.

38. Jakuhō Raikōben
Acquisition
Capture the Jakuhō Raikōben Captain below 50% health.

Requires Heilig Bogen M3.

Classification
Single-cast spiritual Bankai.

Gameplay Identity
A powerful fictional spiritual attack emphasizing concentrated burst damage and elaborate
manifestation VFX.

Unlike Hihiō Zabimaru and Daiguren Hyōrinmaru, this Bankai does not remain active as a
sustained transformation.

Activation
Right-click the filled medallion.

The complete casting sequence executes automatically.

[T13-P0689]
Do not require a second right-click.

Base Parameters
                             Attribute                 Value

                         Damage           80 HP

                         Impact radius    8 blocks

                         Maximum range 64 blocks

                         Startup          3 seconds

                         Cooldown         120 seconds

                                          35% maximum magical
                         Energy cost
                                          energy

Use temporary movement restriction during manifestation.

Remove the restriction after completion or interruption.

Terrain modification follows existing spell destruction and world protection settings.

39. Jakuhō Raikōben VFX
Use an anime-inspired golden spiritual manifestation attached to the player's animated casting
arm.

The manifestation should possess a recognizable Bankai silhouette using actual three-
dimensional geometry.

Phase I — Manifestation

[T13-P0690]
Gold-white spiritual fragments converge around the casting arm.

Angular golden spiritual surfaces assemble.

Individual sections illuminate as they stabilize.

The complete manifestation follows the player's animated arm orientation.

Phase II — Spiritual Compression
A concentrated white-gold spiritual formation develops.

Thin geometric rings rotate around the manifestation.

Internal spiritual currents increase in intensity.

The material develops darker orange intermediate regions and bright golden boundaries.

Phase III — Release
A fictional spiritual projectile separates from the manifestation.

Circular spiritual pressure ripples expand around the player.

Gold-white ribbons remain briefly at the release origin.

The manifestation begins dissolving.

Phase IV — Impact
Generate a large layered spiritual impact containing:

- A concentrated white-gold central sphere.
- Multiple expanding translucent surfaces.
- Golden and orange intermediate layers.
- Animated internal spiritual currents.
- Large circular pressure ripples.
- Small procedural spiritual fragments.

Reuse existing Super Nova, Final Explosion and Raigo rendering techniques where appropriate.

Do not represent the entire effect using vanilla explosion particles.

[T13-P0691]
40. Jakuhō Raikōben Mastery
                                      Damag        Cooldow
                            Mastery         Radius
                                        e             n

                            M1        80 HP     8 blocks 120s

                            M2        85 HP     8 blocks 115s

                            M3        90 HP     10 blocks 110s

                            M4        100 HP 10 blocks 100s

                            M5        120 HP 12 blocks 90s

At M5, generate a secondary expanding spiritual pressure wave.

The primary impact and secondary wave share the resolved damage budget.

Do not apply the full damage value independently to both effects.

Mastery Thresholds
Use reduced thresholds because of the substantial cooldown.

                                           Cumulative qualifying
                            Mastery
                                                  casts

                            M1        0

                            M2        5

                            M3        15

[T13-P0692]
                             M4       30

                             M5       60

Award mastery once per successful qualifying cast.

Canceled or invalid activations do not generate mastery.

41. Daiguren Hyōrinmaru
Acquisition
Capture the Daiguren Hyōrinmaru Captain below 50% health.

Requires Hirenkyaku M4.

Classification
Sustained Bankai transformation.

Gameplay Identity
Daiguren Hyōrinmaru specializes in aerial movement, crystalline spiritual manifestations,
freezing effects and area control.

Use the original Bankai appearance.

Do not implement the mature adult transformation.

Base Parameters
                               Attribute              Value

                          Duration           60 seconds

[T13-P0693]
                           Cooldown         180 seconds

                           Damage
                                            15%
                           resistance

                           Movement speed +20%

                           Melee damage     +25%

                           Flight           Enabled

                           Resource         Ordinary magical energy

Use ordinary transformation upkeep.

Controls
                           Input                           Function

            Right-click medallion           Activate Bankai

            Left-click                      Frozen Blade

            Shift + left-click              Ryūsenka

            Shift + right-click             Ice Dragon

                                            Toggle Ice Dragon and Sennen
            Alternate Cast
                                            Hyōrō

            Ordinary right-click while active Deactivate Bankai

[T13-P0694]
              Existing flight controls           Bankai flight

Ryūsenka requires M3.

Sennen Hyōrō requires M5.

Switching away from the medallion terminates the transformation.

42. Daiguren Hyōrinmaru Cosmetics
Preserve the player's original skin and identity.

Manifest independently animated crystalline geometry attached to the player model.

Ice Wings
Generate two large articulated ice wings extending from the back.

Each wing contains:

- A defined crystalline root.
- Large angular structural sections.
- Smaller outer crystalline segments.
- Translucent blue surfaces.
- Bright white-blue edges.
- Animated internal frost currents.

Use actual three-dimensional geometry.

The wings must communicate rigid crystalline construction rather than Vollständig's floating
spiritual geometry.

Idle

The wings remain partially folded.

Individual crystalline sections gently adjust.

Internal frost currents circulate slowly.

[T13-P0695]
Running

The wings angle backward.

Outer segments align with movement.

Small crystalline fragments and pale blue ribbons trail behind.

Flight

The wings extend into their full formation.

Individual sections respond to acceleration, turning and vertical movement.

Ice Tail
Generate a segmented crystalline tail extending from the lower back.

Use a smooth procedural curve with independently oriented rigid segments.

The tail curls slightly while idle.

During flight, it extends backward and follows movement with controlled animation delay.

Ice Claws
Manifest angular crystalline geometry around the hands and feet.

The claws follow animated model regions.

Preserve compatible held-item rendering.

Do not alter the player's collision dimensions solely because cosmetic claws are visible.

Ice Flowers
Manifest three floating crystalline flowers behind and above the player.

Each flower represents one-third of the resolved transformation duration.

Individual petals progressively dissolve as the transformation approaches expiration.

Calculate their appearance using the actual mastery-adjusted duration.

Do not introduce a separate HUD meter.

[T13-P0696]
The flowers are visual duration indicators, not independent gameplay resources.

43. Daiguren Hyōrinmaru Transformation
Animation
Phase I — Frost Convergence
Pale blue spiritual currents gather around the player's hands, feet and torso.

A thin circular frost formation develops beneath the player.

Phase II — Crystalline Construction
Ice claws assemble around the hands and feet.

Crystalline segments extend from the lower back to construct the tail.

Phase III — Wing Manifestation
Large crystalline roots develop behind the shoulders.

Individual ice sections progressively extend outward.

The wings assemble into their full silhouette.

Phase IV — Ice Flowers
Three crystalline flowers manifest behind the player.

Each flower assembles from independently rotating angular petals.

The wings briefly extend.

A pale blue spiritual pressure ripple expands outward.

Deactivation
The flowers dissolve.

[T13-P0697]
The wings fracture into cosmetic crystalline fragments.

The tail retracts or dissolves.

The claws disappear.

Remove only Bankai-owned flight, movement and defensive modifiers.

Use safe flight termination behavior if the player is airborne.

Preserve unrelated flight abilities.

44. Frozen Blade
Gameplay
Ordinary qualifying melee attacks gain additional ice damage and apply Slowness.

                                        Attribute          Value

                                  Additional ice damage 4 HP

                                  Status effect         Slowness II

                                  Duration              3 seconds

Resolve the transformation's melee bonus and additional ice damage once.

Do not recursively trigger additional Frozen Blade attacks.

VFX
Generate a translucent crystalline coating around the player's active blade or casting hand.

Use:

- Angular ice surfaces.

[T13-P0698]
- Pale blue internal material.
- Thin white emissive boundaries.
- Directional frost currents.

During attacks, generate short crystalline spiritual crescents.

On impact, small ice formations briefly develop around the target before dissolving.

45. Ryūsenka
Acquisition
Available within Daiguren Hyōrinmaru at M3.

Gameplay
Perform a concentrated spiritual melee technique that creates a crystalline freezing formation
around the target.

                                        Attribute      Value

                                     Damage           20 HP

                                     Range            6 blocks

                                                      2
                                     Immobilization
                                                      seconds

                                                      8
                                     Cooldown
                                                      seconds

Respect existing boss crowd-control resistance.

VFX

[T13-P0699]
Crystalline formations extend outward from the resolved impact location.

Large angular ice petals assemble around the target.

The formation resembles a large frozen flower.

Each petal possesses:

- A translucent crystalline body.
- Defined angular boundaries.
- Pale blue internal frost currents.
- Bright white-blue edges.
- Layered apparent depth.

The formation remains visible during the resolved immobilization duration.

When the effect expires, the petals fracture and dissolve.

Do not permanently place ice blocks.

46. Ice Dragon
Gameplay
Manifest a large temporary crystalline dragon that travels toward the player's resolved aim
direction.

                                        Attribute      Value

                                    Damage          28 HP

                                    Range           32 blocks

                                    Impact radius   5 blocks

                                                    12
                                    Cooldown
                                                    seconds

[T13-P0700]
                                    Freezing
                                                         3 seconds
                                    duration

At M4, increase the dragon's geometry by 50%.

Keep gameplay collision and visual geometry consistent.

Dragon Geometry
Construct the dragon using:

- A detailed crystalline head.
- Angular horns.
- An articulated jaw.
- A curved segmented body.
- Crystalline fins.
- A tapered tail.
- Animated internal frost currents.
- Translucent layered ice surfaces.

Unlike Hihiō Zabimaru, the Ice Dragon is an independent temporary spiritual projectile.

It does not remain attached to the player.

Manifestation
Pale blue spiritual currents converge in front of the player.

The crystalline head forms first.

Remaining body segments assemble behind it.

Movement
The dragon follows a smooth procedural path.

Individual crystalline sections orient along the path.

The tail follows preceding segments with controlled delay.

Thin blue-white spiritual ribbons remain behind the dragon.

[T13-P0701]
Impact
The dragon dissolves into a large radial crystalline formation.

Angular ice petals and crystalline surfaces expand outward.

A circular frost ripple communicates the affected area.

The formation gradually fractures and disappears.

Do not permanently alter terrain.

47. Sennen Hyōrō
Acquisition
Automatically available as an alternate Ice Dragon mode at Daiguren Hyōrinmaru M5.

Gameplay
Manifest multiple enormous crystalline pillars around a resolved target area.

The pillars converge into a large freezing formation.

                                       Attribute          Value

                                    Damage           40 HP

                                    Radius           8 blocks

                                    Freezing
                                                     4 seconds
                                    duration

                                                     30
                                    Cooldown
                                                     seconds

[T13-P0702]
Respect existing boss resistance, protection rules and targeting restrictions.

Apply damage once per target per cast.

Phase I — Ground Formation
A thin pale blue spiritual circle appears around the target area.

Crystalline markings develop along its outer boundary.

Phase II — Pillar Manifestation
Large angular ice pillars rise around the formation.

Each pillar contains:

- Multiple beveled crystalline surfaces.
- Translucent cyan material.
- White-blue emissive edges.
- Animated internal frost currents.
- Small branching crystalline details.

Phase III — Convergence
The pillars visually converge toward the central formation.

Internal emission increases.

A concentrated frost ripple expands through the affected area.

Phase IV — Dissolution
The pillars develop visible crystalline fractures.

Cosmetic fragments separate.

The remaining geometry gradually dissolves.

Use temporary procedural geometry rather than permanently placing hundreds of ice blocks.

[T13-P0703]
48. Daiguren Hyōrinmaru Mastery
                   Mastery                    Improvement

                             Base transformation, Frozen Blade, Ice
                   M1
                             Dragon

                   M2        Flight speed increased by 25%

                   M3        Unlock Ryūsenka

                   M4        Ice Dragon geometry increased by 50%

                   M5        Unlock Sennen Hyōrō

Use standard cumulative mastery thresholds.

Award mastery through successful qualifying Frozen Blade attacks and Bankai techniques.

Do not award mastery merely for remaining transformed or flying.

Apply standardized transformation duration and upkeep scaling.

All secondary techniques share Daiguren Hyōrinmaru mastery.

49. Sustained Bankai Mastery Scaling
Apply the following to Hihiō Zabimaru and Daiguren Hyōrinmaru.

                                                            Upkeep
                        Mastery Duration multiplier
                                                           reduction

                        M1      1.00×                 0%

[T13-P0704]
                       M2       1.15×               5%

                       M3       1.30×               10%

                       M4       1.45×               15%

                       M5       1.60×               20%

Resulting Durations
                               Mastery Zabimaru Hyōrinmaru

                              M1        45s       60s

                              M2        51.75s    69s

                              M3        58.5s     78s

                              M4        65.25s    87s

                              M5        72s       96s

Apply upkeep reduction only to recurring transformation energy consumption.

Secondary techniques may possess individual energy costs and cooldowns.

Do not create separate mastery records for secondary techniques.

50. Bankai Compatibility
Only one sustained stolen Bankai may be active at a time.

[T13-P0705]
Include Senbonzakura in this restriction if its existing implementation creates a sustained
manifestation.

Do not allow multiple medallions to bypass transformation restrictions.

Vollständig
Vollständig does not enhance stolen Bankai.

Exclude stolen Bankai from:

- Vollständig damage bonuses.
- Geometry bonuses.
- Additional projectiles.
- Duration improvements.
- Cooldown reductions.
- Additional charges.
- Vollständig mastery objectives.

Hollowfication
Prevent stolen Bankai activation while Hollowfication or its evolved Hollow release is active.

If an incompatible Hollow transformation activates, safely terminate the sustained stolen Bankai.

Do not remove permanent ownership or mastery.

Other Restrictions
- Tensa Zangetsu cannot be stolen.
- True Bankai cannot be stolen.
- Horn of Salvation cannot be stolen.
- Blood Chains cannot be stolen.
- Capturing Bankai does not grant corresponding Shikai.
- Capturing Bankai does not advance ordinary Soul Reaper progression.
- No PvP Bankai theft.
- No additional stealable Bankai during this overhaul.

51. Soul Reaper Convergence

[T13-P0706]
Preserve the relationship between Quincy progression and the Ichigo-based Soul Reaper
progression.

                                                        Quincy
                         Soul Reaper milestone
                                                      prerequisite

                         True Shikai reforging    Blut Vene M3

                         Blood Chains acquisition Blut Vene M5

Do not require:

- Vollständig.
- Antithesis.
- Blut Arterie.
- Stolen Bankai ownership.
- Wandenreich Medallion mastery.

Remove Senbonzakura from ordinary Ichigo-based Soul Reaper acquisition.

Preserve its existing gameplay and rendering handler for relic usage.

The three newly implemented Bankai are initially available only through designated NPCs and
Wandenreich Medallions.

52. Technical Rendering Standard
Use the existing Divergent Fist implementation as the minimum technical rendering benchmark.

Audit the actual current source before implementing new rendering systems.

Reuse existing procedural rendering infrastructure wherever appropriate.

Potential systems to inspect:

                        Feature                     Existing reference

[T13-P0707]
              Spiritual material depth     Divergent Fist

              Hirenkyaku movement          Flash Step

              Ransōtengai threads          Procedural ribbons and tendrils

              Blut markings                Existing player-attached ability layers

              Zabimaru segments            Blood Tendrils and Centipede

              Hikotsu Taihō                Cero

              Jakuhō Raikōben
                                           Divergent Fist
              attachment

              Jakuhō Raikōben impact       Super Nova, Final Explosion, Raigo

              Hyōrinmaru wings             Vollständig

                                           Dragon Fist and segmented
              Hyōrinmaru dragon
                                           appendages

              Hyōrinmaru flight            Ki Flight

              Crystalline confinement      Water Prison

              Transformation state         Existing awakening controllers

Verify actual class names and functionality before reuse.

Do not assume these systems already expose every required reusable feature.

Rendering Priorities

[T13-P0708]
   1. Recognizable three-dimensional geometry.
   2. Smooth procedural animation.
   3. Animated internal material depth.
   4. Accurate model attachment.
   5. Clear impact and movement effects.
   6. Controlled particles.
   7. Optional scene distortion where genuinely supported.

Do not use flat particles as the primary representation of complex spiritual manifestations.

53. Quincy Material Architecture
Create reusable spiritual material profiles.

Standard Quincy Material
- Deep translucent blue internal regions.
- Cyan intermediate surfaces.
- White-blue emissive boundaries.
- Directional internal spiritual currents.
- Animated layered apparent depth.

Defensive Material
Used for Blut Vene.

- Controlled blue emission.
- Branching spiritual markings.
- Curved translucent defensive surfaces.
- Localized impact ripples.

Offensive Material
Used for Blut Arterie.

- Brighter concentrated emission.
- Directional energy movement.
- Angular spiritual reinforcement.
- Wrist and weapon-associated currents.

[T13-P0709]
Spiritual Thread Material
Used for Ransōtengai.

- Thin white-blue central filament.
- Translucent cyan outer layer.
- Directional moving pulses.
- Smooth curved geometry.

Vollständig Material
- Layered translucent cyan surfaces.
- White-blue angular boundaries.
- Animated internal currents.
- Geometric spiritual markings.
- Independently rotating components.

Bankai Materials
Senbonzakura:

- Preserve existing pink spiritual materials.

Hihiō Zabimaru:

- Solid ivory skeletal geometry.
- Dark recessed bone regions.
- Crimson connecting currents.
- White-red concentrated energy.

Jakuhō Raikōben:

- Golden spiritual surfaces.
- White-gold concentrated emission.
- Orange intermediate energy layers.

Daiguren Hyōrinmaru:

- Translucent pale blue ice.
- Cyan intermediate layers.
- White-blue crystalline boundaries.
- Animated internal frost currents.

Distinguish shader-based apparent depth from genuine scene refraction.

[T13-P0710]
Do not claim background distortion unless actual scene sampling is implemented.

54. Procedural Geometry Architecture
Develop or extend reusable procedural mesh components for:

- Curved spiritual ribbons.
- Narrow spiritual threads.
- Segmented appendages.
- Articulated wings.
- Rotating geometric rings.
- Layered spherical surfaces.
- Crystalline formations.
- Curved spiritual crescents.
- Model-attached manifestations.

Segmented Geometry
Support:

- Curved movement paths.
- Independent segment orientation.
- Variable segment dimensions.
- Animated head and tail components.
- Smooth partial-tick interpolation.
- Model-space attachment.
- Deterministic animation.

Use this architecture for Zabimaru, Hyōrinmaru's tail and the Ice Dragon.

Do not create independent physical entities solely for cosmetic segments.

Model Attachment
Support:

- Standard player models.
- Slim player models.
- First-person rendering.
- Third-person rendering.

[T13-P0711]
- Existing casting animations.
- Armor.
- Held items.
- Equipment rendering.

Attach Ransōtengai threads to actual animated joints.

Attach Blut markings to corresponding model regions.

Attach wings to the animated torso.

Attach tails to the lower back.

Attach spiritual manifestations to the correct animated casting hand or arm.

Avoid fixed world-space positions for model-attached geometry.

55. Shared Casting Architecture
Use a server-authoritative casting pipeline.

   1. Validate ability or item authorization.
   2. Resolve the requested ability.
   3. Resolve player mastery.
   4. Resolve normal or transformed profile.
   5. Validate mastery-dependent techniques.
   6. Validate transformation compatibility.
   7. Validate ordinary magical energy.
   8. Validate cooldown and charge state.
   9. Validate targeting and activation conditions.
   10.Resolve gameplay parameters.
   11.Commit activation.
   12.Consume energy once.
   13.Apply cooldown once.
   14.Execute gameplay handler.
   15.Synchronize visual parameters.
   16.Award mastery when the qualifying objective succeeds.

Do not apply transformation modifiers repeatedly every tick.

Do not recursively apply mastery or offensive reinforcement.

Normal and transformed variants share their underlying ability identities.

[T13-P0712]
56. Generalized Bankai Registry
Implement one reusable Bankai relic architecture.

Each supported Bankai definition should contain:

- Bankai identifier.
- Display name.
- Ability handler.
- Capture prerequisite.
- Compatible NPC definition.
- Item appearance.
- Mastery thresholds.
- Mastery objectives.
- Cooldown identity.
- Activation behavior.
- Secondary techniques.
- Transformation controller where applicable.
- Material profile.

Use a validated supported Bankai registry.

Invalid item identifiers must not execute arbitrary registered abilities.

Do not implement four unrelated medallion systems.

57. Cast Snapshots
Store resolved parameters for successful casts.

Include:

- Ability identifier.
- Technique identifier.
- Unique cast identifier.
- Owner.
- Mastery.
- Transformation profile.

[T13-P0713]
- Authorization type.
- Damage budget.
- Energy cost.
- Cooldown.
- Duration.
- Geometry parameters.
- Target identifiers.
- Status effect parameters.
- Animation timing.
- Deterministic visual seed.

Persistent effects inherit their originating cast profile.

Secondary projectiles and effects must not independently reapply mastery or transformation
bonuses.

Do not allow changing mastery during an existing cast to unexpectedly multiply its resolved
damage.

58. Multiplayer Synchronization
Keep server-authoritative:

- Learned abilities.
- Mastery.
- Trial progression.
- Energy.
- Cooldowns.
- Charges.
- Transformation state.
- Movement authorization.
- Damage mitigation.
- Damage reversal.
- Bankai capture eligibility.
- Captured Bankai identity.
- NPC spiritual depletion.
- Medallion authorization.
- Flight authorization.
- Status effects.

Synchronize sufficient parameters for clients to reconstruct procedural visuals.

[T13-P0714]
Include:

- Active ability identifier.
- Owner identifier.
- Transformation profile.
- Current animation phase.
- Animation timing.
- Aim direction.
- Relevant targets.
- Transformation expiration.
- Remaining duration fraction.
- Mastery profile.
- Deterministic visual seed.

Do not transmit individual mesh vertices, wing vertices, skeletal segment vertices or spiritual
thread vertices every tick.

59. Cleanup and Persistence
Safely terminate sustained abilities when:

- Duration expires.
- Energy becomes insufficient.
- The player manually deactivates.
- The player dies.
- The player disconnects.
- The player changes dimension.
- An incompatible transformation activates.
- A sustained Bankai's authorizing medallion becomes invalid.
- The player switches away from a sustained Bankai medallion.

Remove only modifiers and effects owned by the terminated ability.

Preserve unrelated:

- Flight abilities.
- Equipment effects.
- Movement modifiers.
- Learned abilities.
- Mastery.

[T13-P0715]
- Other discipline progression.

Do not reset cooldowns when transformations terminate.

Persist:

- Learned Quincy abilities.
- Quincy mastery.
- Trial completion.
- Captured Bankai identifiers.
- Player-specific Bankai mastery.
- Relevant cooldowns.
- NPC spiritual depletion.
- Migration records.

60. Player Data Migration
Preserve existing Quincy progression wherever legitimate.

Remove obsolete numerical Reishi data.

Do not reset existing mastery.

Do not require players to repeat legitimately completed progression milestones.

Migrate existing Quincy abilities into the revised progression architecture.

Senbonzakura Migration
For players who legitimately learned Senbonzakura before this overhaul:

   1. Preserve accumulated mastery.
   2. Remove ordinary spellbook authorization.
   3. Remove obsolete spell selections.
   4. Grant exactly one filled Senbonzakura Medallion.
   5. Record migration reward completion.

If an earlier medallion implementation already exists, migrate its stored Bankai identity into the
generalized registry format.

Do not grant duplicate migration rewards.

[T13-P0716]
Handle full inventories safely.

Migration must remain idempotent across repeated logins and server restarts.

61. Veil Codex
Create a complete Quincy discipline progression page.

Ordinary Quincy Path
Display:

- Ability name.
- Ability description.
- Acquisition method.
- Mastery requirements.
- Current mastery.
- Mastery objectives.
- Energy cost.
- Cooldown.
- Controls.
- Normal functionality.
- Vollständig functionality.
- Upcoming unlocks.

Display the three Reishi Temple trials and their completion states.

Explain that numerical Reishi has been removed.

Quincy Relics
Create a separate Bankai collection subsection.

Display all four supported Bankai.

For each Bankai, show:

- Name.
- Associated NPC.
- Associated structure.
- Capture prerequisite.

[T13-P0717]
- Below-50% health requirement.
- Capture instructions.
- Current mastery.
- Mastery objectives.
- Activation controls.
- Secondary techniques.
- Mastery-dependent unlocks.
- Energy requirements.
- Cooldowns.
- Transformation duration.
- Individual improvements.

Explain that capture permanently removes the targeted NPC's Soul Reaper powers.

Explain that Vollständig does not enhance stolen Bankai.

Do not display stolen Bankai as ordinary selectable spells.

62. Rendering Performance
Use:

- Distance-based mesh resolution.
- Frustum culling.
- Reusable mesh buffers.
- Material batching.
- Partial-tick interpolation.
- Deterministic animation seeds.
- Configurable segment counts.
- Configurable wing subdivisions.
- Configurable crystalline geometry resolution.
- Bounded translucent layers.
- Configurable particle limits.

Reduce distant serpent and dragon mesh complexity.

Reduce distant crystalline wing and tail subdivisions.

Reduce distant spiritual thread detail.

Avoid excessive overlapping translucent surfaces.

[T13-P0718]
Preserve gameplay damage, movement and collision regardless of client visual quality.

Test multiple simultaneous Quincy, Vollständig and Bankai users.

63. Configuration
Centralize all newly introduced balancing constants.

Include:

- Trial enemy health.
- Trial retry delay.
- Trial encounter parameters.
- Hirenkyaku movement scaling.
- Blut Vene protection capacity.
- Blut Arterie reinforcement capacity.
- Ransōtengai mitigation percentages.
- Antithesis reversal percentages and windows.
- Vollständig duration and upkeep scaling.
- Bankai capture prerequisites.
- Capture health threshold.
- Bankai NPC health.
- NPC spawn rarity.
- Bankai activation costs.
- Sustained Bankai upkeep.
- Transformation duration.
- Transformation cooldowns.
- Secondary technique costs.
- Technique damage.
- Technique cooldowns.
- Attack reach.
- Ability geometry.
- Status effect duration.
- Flight speed.
- Mastery thresholds.
- Mastery-dependent improvements.
- Procedural mesh resolution.
- Cosmetic fragment limits.

Preserve existing ordinary ability balancing unless explicitly changed by this specification.

Report all newly introduced defaults.

[T13-P0719]

> Manual acceptance/report section relocated to `manual/13-quincy.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

68. Implementation Order
Implement the overhaul in the following order.

Phase I — Source Audit
   1. Inspect existing Quincy registry identities.
   2. Inspect numerical Reishi implementation.
   3. Inspect current Quincy acquisition and mastery.
   4. Inspect existing Reishi Temple infrastructure.
   5. Inspect current Senbonzakura gameplay.
   6. Inspect existing procedural rendering systems.

Phase II — Ordinary Quincy Foundation
   7. Remove numerical Reishi.
   8. Preserve and update Quincy Pendant acquisition.
   9. Update Heilig Bogen and Arrow Rain.
   10.Implement Hirenkyaku.
   11.Update Blut Vene.
   12.Implement Ransōtengai.
   13.Update Blut Arterie.

Phase III — Trials and Awakening
   14.Implement unified Reishi Temple progression.
   15.Implement Trial I.
   16.Implement Trial II.
   17.Implement Trial III.
   18.Update Vollständig gameplay.
   19.Implement Vollständig cosmetics.
   20.Implement all transformed Quincy variants.
   21.Update Antithesis.

Phase IV — Bankai Relic Foundation
   22.Implement generalized Bankai registry.
   23.Implement empty and filled medallions.
   24.Implement item-based casting authorization.
   25.Implement independent Bankai mastery.
   26.Implement universal Bankai capture.

[T13-P0723]
   27.Implement persistent NPC spiritual depletion.
   28.Integrate existing Senbonzakura.

Phase V — New Bankai
   29.Implement sustained Bankai state management.
   30.Implement Hihiō Zabimaru gameplay.
   31.Implement skeletal serpent rendering.
   32.Implement Jakuhō Raikōben gameplay.
   33.Implement manifestation and impact rendering.
   34.Implement Daiguren Hyōrinmaru transformation.
   35.Implement secondary ice techniques.
   36.Implement wings, tail, claws and flowers.
   37.Implement Ice Dragon and crystalline formations.

Phase VI — World Content
   38.Implement designated Bankai NPCs.
   39.Implement associated structures.
   40.Implement Bankai capture VFX.
   41.Implement filled medallion appearances.

Phase VII — Integration
   42.Implement compatibility restrictions.
   43.Complete multiplayer synchronization.
   44.Complete cleanup and persistence.
   45.Implement player-data migration.
   46.Expand the Veil Codex.
   47.Complete configuration.
   48.Compile the project.
   49.Perform acceptance testing.
   50.Perform cross-discipline regression testing.

Compile after each major implementation phase.

69. Final Implementation Directive
Implement Quincy as a complete discipline with two distinct progression branches.

[T13-P0724]
Ordinary Quincy progression develops the player's own spiritual abilities through Heilig Bogen,
Hirenkyaku, Blut techniques, Ransōtengai, Reishi Temple trials, Vollständig and Antithesis.

Relic progression allows the player to capture and independently master four stolen Bankai.

Every ability must possess a recognizable mechanical and visual identity.

Use actual procedural geometry, articulated model attachments, animated internal materials,
layered spiritual surfaces and smooth animation.

Maintain Divergent Fist as the minimum technical rendering benchmark.

Do not introduce additional numerical resources, unrelated abilities or additional stealable
Bankai.

Preserve existing functionality where this specification does not explicitly request changes.

After implementation, compile the project and report:

- Modified source files.
- Removed Reishi systems.
- Final Quincy progression.
- Ability acquisition implementation.
- Mastery implementation.
- Reishi Temple trial implementation.
- Hirenkyaku functionality and rendering.
- Ransōtengai functionality and rendering.
- Blut technique changes.
- Vollständig gameplay and cosmetics.
- Antithesis changes.
- Generalized Bankai registry.
- Medallion item architecture.
- Capture validation.
- NPC spiritual depletion.
- Senbonzakura preservation.
- Hihiō Zabimaru implementation.
- Jakuhō Raikōben implementation.
- Daiguren Hyōrinmaru implementation.
- NPC and structure implementations.
- Procedural rendering components.
- Multiplayer synchronization.
- Persistence and cleanup.
- Player-data migration.
- Veil Codex changes.
- Configurable balancing values.
- Compilation results.

[T13-P0725]
- Completed tests.
- Remaining limitations.
- Architectural conflicts.
- Deviations from this specification.
