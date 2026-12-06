# Tab 11 — Soul Reaper — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/11-soul-reaper.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/11-soul-reaper.md` to locate feature sections without rereading completed work.

**Applicable production profiles:** `blueprints/11-soul-reaper.md` (targeted original entity/form/VFX excerpts; read the relevant feature only). Shared renderer/AI details are indexed in `REFERENCE_MAP.md`.

**Manual testing:** `manual/11-soul-reaper.md` (source acceptance conditions remain binding; user performs in-game checks).

Use Technique Fragment and Veil Matrix terminology without changing stable IDs. Preserve only actual existing internal energy mechanics; do not introduce a universal energy system or HUD.

**T11-AM01 controls:** two-stage Dangai/Mugetsu, first successful release only starts power loss; after Fullbring recovery once per life without repeat sacrifice. Amendment below overrides any conflicting original text.

## Approved amendment authority

**T11-AM01 — Dangai / Mugetsu** (at the end of this file) supersedes conflicting Mugetsu lifecycle, appearance, mastery, restoration and availability instructions in this tab, including the former repeat-use prohibition on pages 615–617. Original page IDs remain for traceability; affected wording has been revised in place.

---

[T11-P0556]
Veilbound — Soul Reaper: The Path of
Ichigo
1. Core Concept
Soul Reaper progression follows Ichigo's spiritual journey from obtaining an unnamed Asauchi
to sacrificing his powers through Mugetsu and recovering them through Fullbring.

Unlike other disciplines, Soul Reaper progression is primarily driven by a continuous questline
involving:

- Zanpakutō awakening.
- Spiritual mastery.
- Shikai and Bankai.
- Hollow convergence.
- Inner World encounters.
- Spiritual power loss.
- Fullbring development.
- Complete spiritual recovery.

The three contributing disciplines are:

- Soul Reaper.
- Hollow.
- Fullbring.

Quincy remains an independent discipline and is not required for Soul Reaper progression.

Do not introduce a separate Reiatsu resource meter. Continue using existing magical energy,
mastery and cooldown systems.

The final chapter restores the original Soul Reaper powers, including repeatable Dangai / Mugetsu once per life. It introduces no permanent Fullbring enhancements or evolved ordinary Zanpakutō releases.

2. Complete Progression

[T11-P0557]
                Stag
                                   Milestone                   Acquisition
                 e

               1       Asauchi                        Craft an Asauchi

               2       Zanpakutō                      Spiritual Awakening Quest

                                                      Substitute Soul Reaper
               3       Flash Step
                                                      Quest

               4       Inner World                    The Voice Within Quest

               5       Shikai                         Zanpakutō Spirit Trial

               6       Bankai                         Bankai Manifestation Trial

               7       Hollowfication                 Inner Hollow Trial

               8       Mugetsu                        Final Getsuga Tenshō Trial

               9       Fullbring                      Lost Badge acquisition

               10      Spiritual Recovery             Fullbring Recovery Trial

               11      Fullbring Blade                Fullbring Blade Trial

               12      Complete Spiritual Restoration Fullbring Mantle Trial

Complete Spiritual Restoration is the final narrative milestone.

It restores the original Zanpakutō, Shikai, Bankai and Hollowfication without changing their
appearance, statistics or functionality.

[T11-P0558]
3. Asauchi
Acquisition
Craft an Asauchi using:

- Iron Sword.
- 2 Spirit Gems.
- Echo Shard.

Crafting an Asauchi begins the Soul Reaper questline.

Functionality
Initially, the Asauchi functions as an ordinary spiritual weapon without special release abilities.

The Asauchi binds to the player upon first equipping it.

Spiritual progression is associated with the player rather than the individual item.

Losing the Asauchi must not reset Soul Reaper progression.

Crafting another Asauchi must not duplicate quest rewards or bypass progression requirements.

Appearance
- Traditional katana.
- Silver blade.
- Dark cloth-wrapped handle.
- Simple rectangular guard.
- Minimal spiritual emission.
- Occasional white spiritual particles as the player progresses.

The Asauchi should appear relatively ordinary compared to later Zanpakutō releases.

4. Quest I — Spiritual Awakening
Requirements

[T11-P0559]
- Craft and equip an Asauchi.
- Defeat 20 hostile mobs using the Asauchi.
- Defeat 5 Hollows using the Asauchi.

Rewards
- Unlock Soul Reaper progression.
- Awaken the Asauchi into a Zanpakutō.
- Unlock spiritual perception.
- Unlock the next Soul Reaper quest.

Spiritual Perception
Allows the player to recognize nearby spiritual entities through subtle visual indicators.

Use existing spiritual entity classifications.

Do not introduce another numerical progression system.

Zanpakutō Appearance
The original Asauchi evolves into an oversized sealed Zanpakutō inspired by Ichigo's original
weapon.

- Large silver blade.
- Dark handle.
- Pronounced guard.
- Subtle white spiritual currents.
- Increased physical size compared to the Asauchi.

Awakening Animation
White spiritual currents gather around the Asauchi.

The blade briefly develops a luminous spiritual outline.

The outline expands into the awakened Zanpakutō silhouette.

Spiritual fragments dissolve from the original blade as the new appearance stabilizes.

The animation should represent a spiritual awakening rather than an ordinary crafting
transformation.

[T11-P0560]
5. Quest II — The Substitute Soul Reaper
Requirements
- Complete Spiritual Awakening.
- Defeat 20 hostile entities using the Zanpakutō.
- Successfully perform 10 defensive actions.
- Complete a Soul Reaper training trial.

Rewards
- Flash Step.
- Access to foundational Soul Reaper abilities.
- Zanpakutō Meditation.
- Access to the next quest.

Preserve existing foundational Soul Reaper abilities and their functionality.

Additional existing Soul Reaper abilities should be distributed throughout this questline where
appropriate.

Audit the existing Soul Reaper ability registry before assigning acquisition requirements.

Do not introduce unnecessary new abilities solely to increase the size of the discipline.

Flash Step
Functionality

Preserve existing Flash Step:

- Movement distance.
- Movement behavior.
- Charge system.
- Cooldown.
- Energy consumption.
- Mastery progression.
- Collision validation.

Flash Step represents rapid spiritual movement.

[T11-P0561]
VFX

At departure, generate a short-lived pose-matched spiritual afterimage.

Thin white-blue spiritual ribbons extend along the movement path.

At arrival, generate a small circular spiritual pressure ripple.

Use directional motion trails and smooth animation rather than relying exclusively on particles.

Mastery

Preserve existing Flash Step mastery requirements.

Flash Step M2 is required for Inner World progression.

Flash Step M3 is required for Bankai acquisition.

6. Zanpakutō Meditation
Acquisition
Unlock alongside Flash Step after completing The Substitute Soul Reaper.

Controls
Shift + Right-click while holding the Zanpakutō.

Functionality
When the player is eligible for an Inner World quest, meditating sends them into their Inner
World.

Meditation must validate:

- Current quest chapter.
- Required mastery ranks.
- Zanpakutō authorization.
- Active encounter state.
- Existing spiritual seals.

[T11-P0562]
- Valid destination.
- Server-side progression eligibility.

If the player does not meet the requirements, display the missing requirements.

Do not begin an encounter or consume progression materials.

Meditation Animation
The player enters a stationary meditation pose.

Thin spiritual currents converge around the Zanpakutō.

A subtle circular spiritual formation appears beneath the player.

The surrounding visual environment gradually fades into the Inner World transition.

Use existing teleportation and dimensional transition infrastructure.

Do not introduce unnecessarily long meditation delays.

7. Quest III — The Voice Within
Requirements
- Flash Step M2.
- Two foundational Soul Reaper abilities at M2.
- Meditate while holding the Zanpakutō.

Rewards
- Inner World access.
- Ability to communicate with the Zanpakutō spirit.
- Access to the Shikai trial.

Inner World
Introduce or expand a private spiritual dimension representing the player's inner consciousness.

The Inner World should be inspired by Ichigo's inner city.

[T11-P0563]
Environment

- Large modern buildings.
- Unusual gravitational orientations.
- Buildings extending sideways.
- Reflective surfaces.
- Endless blue sky.
- Floating structural fragments.
- A dedicated spiritual combat arena.

Use architectural orientation to communicate unusual gravity without unnecessarily changing
the player's actual movement physics.

The appearance of the Inner World changes throughout the Soul Reaper questline.

During Hollow-related quests, the environment becomes darker and increasingly distorted.

During spiritual recovery, the environment returns to its stable appearance.

Functionality

- Enter through Zanpakutō Meditation.
- Communicate with spiritual NPCs.
- Complete progression trials.
- Encounter Zangetsu.
- Encounter the Inner Hollow.
- Return to the original world position.

Do not allow the Inner World to function as unlimited private storage or a resource farming
dimension.

Encounter Isolation

Each player's quest progression must remain independent.

Prevent other players from completing private spiritual trials on behalf of the player.

Preserve existing compatible instance and dimension infrastructure.

Safely return players to their original world when an encounter ends, fails or is interrupted.

8. Quest IV — Call My Name

[T11-P0564]
Requirements
- Complete The Voice Within.
- Flash Step M2.
- Two foundational Soul Reaper abilities at M3.
- Enter the Inner World.
- Defeat the Zanpakutō spirit.

Zanpakutō Spirit
Use a dedicated spiritual humanoid NPC inspired by Zangetsu.

The encounter represents the player's first successful communication with their Zanpakutō.

The spirit should use appropriate existing spiritual combat mechanics and Zanpakutō attacks.

Do not give this encounter advanced Bankai or Hollow abilities.

Rewards
- Shikai.
- Getsuga Tenshō.
- Zangetsu weapon appearance.

9. Shikai — Zangetsu
Functionality
Shikai is the first release of the Zanpakutō.

Shikai remains a sustained weapon release rather than a temporary awakening.

The player may activate or deactivate Shikai using the existing release controls.

Preserve existing Shikai energy requirements and gameplay functionality.

Appearance
- Oversized black cleaver-like blade.

[T11-P0565]
- Silver cutting edge.
- Cloth-wrapped handle.
- Long cloth extension.
- No traditional sword guard.
- Subtle blue-white spiritual currents.

Use actual three-dimensional weapon geometry.

The cloth extension should respond smoothly to player movement, turning and attacks.

Release Animation
White-blue spiritual currents gather around the sealed Zanpakutō.

The blade develops a larger spiritual silhouette.

The original weapon appearance dissolves into spiritual fragments.

The Shikai blade manifests and stabilizes.

The cloth extension unfurls.

A restrained spiritual pressure ripple expands outward.

Deactivation
The Shikai geometry dissolves into spiritual currents.

The original sealed Zanpakutō appearance returns.

Do not replace the player's underlying item with an unrelated duplicate.

Progression
Shikai retains this appearance and functionality for the remainder of the Soul Reaper questline.

Fullbring completion does not evolve Shikai.

10. Getsuga Tenshō

[T11-P0566]
Acquisition
Unlocked alongside Shikai.

Functionality
Launches a large spiritual crescent in the direction of the player's attack.

Preserve existing Getsuga Tenshō:

- Damage.
- Range.
- Projectile movement.
- Energy consumption.
- Cooldown.
- Mastery improvements.
- Collision behavior.

Use one underlying ability identity across all compatible release states.

Normal Shikai VFX
- Thick three-dimensional crescent geometry.
- Bright blue-white leading edge.
- Darker blue internal regions.
- Animated spiritual currents.
- Curved trailing ribbons.
- Layered material depth.
- Expanding spiritual pressure on impact.

The crescent should have actual thickness and curved surfaces.

Do not represent Getsuga Tenshō as a single flat texture.

Casting Animation
Spiritual energy gathers along the Zanpakutō blade.

Internal currents move toward the cutting edge.

The player's attack releases the accumulated energy into a curved spiritual projectile.

The projectile travels forward with a tapered spiritual trail.

[T11-P0567]
Impact
The crescent briefly compresses at the resolved impact location.

A concentrated spiritual flash appears.

Curved spiritual fragments and pressure ripples disperse.

Visual geometry must correspond to the resolved gameplay collision.

Mastery
Preserve existing Getsuga Tenshō mastery.

Getsuga Tenshō M4 is required for Bankai acquisition.

Getsuga Tenshō M5 is required for Mugetsu acquisition.

Fullbring recovery does not reset or increase Getsuga Tenshō mastery.

11. Quest V — Materialize the Spirit
Requirements
- Shikai unlocked.
- Getsuga Tenshō M4.
- Flash Step M3.
- Three Soul Reaper abilities at M3.
- Complete the Bankai manifestation trial.

Trial
The player returns to the Inner World and encounters a fully manifested Zanpakutō spirit.

Phase I

The spirit uses:

- Shikai.
- Getsuga Tenshō.

[T11-P0568]
- Zanpakutō attacks.

Phase II

The spirit introduces:

- Advanced Flash Step.
- More aggressive spiritual attacks.
- Increased movement capabilities.

Phase III

The spirit releases Bankai.

The encounter uses the existing Bankai gameplay and visual architecture with independent
NPC balancing.

Defeating the spirit permanently unlocks Bankai.

Rewards
- Bankai.
- Tensa Zangetsu weapon appearance.
- Bankai transformation access.
- Access to Soul Reaper and Hollow convergence.

12. Bankai — Tensa Zangetsu
Functionality
Bankai is the first major Soul Reaper transformation.

Bankai compresses the player's spiritual power, increasing offensive capabilities and movement
speed.

Preserve existing Bankai duration, activation cost, recurring energy consumption and cooldown
unless otherwise specified.

Appearance

[T11-P0569]
- Slender black katana.
- Distinctive black guard.
- Short chain extending from the handle.
- Black Soul Reaper robe.
- Red internal clothing accents.
- Flowing lower robe sections.
- Concentrated black-and-red spiritual energy.

The Bankai weapon should contrast with the oversized Shikai blade.

Its smaller silhouette communicates compressed spiritual power.

Ability Enhancements
                 Ability                      Bankai Enhancement

           Getsuga Tenshō     Larger black-and-red spiritual crescent

                              Increased distance and one additional maximum
           Flash Step
                              charge

           Zanpakutō attacks Increased damage and spiritual motion trails

           Movement           Increased movement speed

           Defensive abilities Increased effectiveness

Preserve existing ability-specific enhancement values where already implemented.

Do not refill Flash Step charges solely because Bankai activates.

Proposed Global Modifiers
- Soul Reaper ability damage: +25%.
- Zanpakutō melee damage: +25%.
- Movement speed: +30%.
- Ability size: +25%.
- Casting startup: -15%.

[T11-P0570]
Apply these modifiers only to their intended gameplay categories.

Do not apply Soul Reaper-specific damage bonuses to unrelated disciplines.

Transformation Animation
Phase I — Spiritual Compression

White-blue spiritual currents converge around the player and Shikai blade.

The currents gradually transition toward black and crimson.

Phase II — Weapon Compression

The oversized Shikai blade develops a concentrated dark spiritual outline.

Its geometry contracts into the slender Tensa Zangetsu silhouette.

The guard and handle chain manifest.

Phase III — Clothing Manifestation

Black spiritual currents travel across the player's body.

The Bankai robe assembles around the player.

The lower robe sections unfurl.

Red internal clothing accents become visible.

Phase IV — Stabilization

A circular black-and-red spiritual pressure ripple expands outward.

The aura contracts into a concentrated formation surrounding the player.

Bankai becomes fully active.

Use existing Bankai activation timing.

Do not introduce unnecessary startup solely for cosmetic animation.

Bankai Getsuga Tenshō
Replace the normal blue-white material profile with:

[T11-P0571]
- Near-black internal spiritual material.
- Crimson intermediate currents.
- Bright red leading boundaries.
- Thin white-red highlights.
- Turbulent curved trailing ribbons.

The crescent remains a three-dimensional spiritual projectile.

Apply the resolved Bankai geometry enhancement once.

Bankai Flash Step
Generate darker pose-matched afterimages.

Use thin black-and-red spiritual ribbons along the movement path.

Departure and arrival effects should communicate compressed spiritual movement.

Mastery
Earn Bankai mastery through successful qualifying Soul Reaper ability use while Bankai is
active.

Bankai M3 unlocks eligibility for Hollow convergence.

Bankai M5 is required for Mugetsu acquisition.

Bankai retains its original appearance, mastery and functionality after Fullbring completion.

13. Soul Reaper and Hollow Convergence
Soul Reaper and Hollow progression converge after Bankai.

The player must develop their Hollow abilities before continuing the main Soul Reaper questline.

Requirements
- Bankai M3.
- Cero M3.
- Hierro M2.

[T11-P0572]
Meeting these requirements unlocks the Inner Hollow Trial.

Preserve the independent Hollow progression path.

Sudo Vasto Lorde and True Vasto Lorde are not required for the main Soul Reaper questline.

Do not introduce Quincy requirements.

14. Quest VI — The Monster Within
Requirements
- Complete Soul Reaper and Hollow convergence requirements.
- Enter the Inner World through Zanpakutō Meditation.
- Defeat the Inner Hollow.

Inner World Appearance
During this quest, the Inner World becomes increasingly unstable.

Introduce:

- Darker environmental lighting.
- Distorted building silhouettes.
- Floating architectural fragments.
- Black-and-white spiritual currents.
- Unstable reflective surfaces.
- Occasional localized visual distortion.

Do not permanently alter the player's ordinary world.

Inner Hollow
The Inner Hollow resembles an inverted version of the player.

Appearance

- Pale spiritual body.
- Inverted Soul Reaper clothing colors.
- Dark eyes with luminous pupils.

[T11-P0573]
- White Zanpakutō.
- Unstable black-and-white spiritual energy.

Abilities

- Getsuga Tenshō.
- Flash Step.
- Cero.
- Sonído.
- Zanpakutō attacks.
- Hollow-enhanced Bankai.

Reuse existing ability handlers with NPC-specific cooldowns and balancing.

Do not award player mastery to the NPC.

Rewards
- Hollowfication.
- Access to the Final Getsuga Tenshō questline.

15. Hollowfication
Functionality
Hollowfication allows the player to combine Hollow power with their Soul Reaper abilities.

Hollowfication may be used alongside Shikai or Bankai.

Preserve existing Hollowfication mechanics and compatibility with the independent Hollow
discipline.

Appearance
- White Hollow mask.
- Red markings across the mask.
- Dark eye sockets.
- Luminous eyes.
- Black-and-red spiritual currents.
- More turbulent Getsuga Tenshō effects.

[T11-P0574]
- Brief spiritual pressure formations during activation.

The mask must use actual model geometry attached to the player's animated head.

Do not replace the player's entire model solely to render the mask.

Activation Animation
Dark spiritual currents gather around the player's face.

White mask geometry progressively manifests.

Red markings illuminate across the mask.

The eye regions develop concentrated spiritual emission.

A brief black-and-red spiritual ripple expands outward.

The mask stabilizes and follows the player's head animation.

Ability Enhancements
Getsuga Tenshō

Becomes more turbulent and visually aggressive.

Use irregular crimson spiritual currents, thicker internal material layers and more pronounced
trailing ribbons.

Cero

Becomes more concentrated.

Use a brighter internal core surrounded by dark crimson spiral currents.

Flash Step

Produces dark spiritual afterimages and tapered black-and-red movement trails.

Sonído

Produces stronger Hollow energy trails and concentrated departure and arrival effects.

Zanpakutō Attacks

[T11-P0575]
Produce black-and-red spiritual crescents following the actual blade movement.

Mastery
Earn mastery through successful qualifying Hollow and Soul Reaper ability use while
Hollowfication is active.

Hollowfication M4 is required for Mugetsu acquisition.

Preserve existing Hollowfication balancing and mastery improvements.

Do not introduce Horn of Salvation or any additional Hollowfication evolution through the Soul
Reaper questline.

Independent Hollow transformations remain governed by their own progression.

16. Quest VII — Become Getsuga
Requirements
- Bankai M5.
- Getsuga Tenshō M5.
- Hollowfication M4.
- Complete the Final Getsuga Tenshō Trial.

Trial
The player enters the Inner World and encounters a combined manifestation of their Zanpakutō
spirit and Inner Hollow.

The encounter represents the culmination of the original Soul Reaper progression.

The combined spirit uses existing advanced Soul Reaper and Hollow techniques.

The encounter should test the player's mastery of:

- Getsuga Tenshō.
- Flash Step.
- Bankai.
- Hollowfication.

[T11-P0576]
- Compatible Hollow techniques.

Rewards
- Mugetsu.
- Final Getsuga Tenshō transformation access.

Unlocking Mugetsu does not immediately seal the player's powers.

Power loss occurs only after successfully completing the actual Mugetsu ability according to its
existing gameplay rules.

17. Mugetsu — Final Getsuga Tenshō
Appearance
- Temporary flowing black supernatural ribbons behind the unchanged player head (no hair customization).
- Dark spiritual coverings around the upper body.
- Black spiritual markings.
- Concentrated dark energy surrounding the player.
- Large flowing black spiritual ribbons.
- Subtle white internal highlights.
- Localized environmental distortion where supported.

Preserve the player's underlying identity wherever compatible with the transformation model.

Transformation Animation
Dark spiritual currents converge around the player.

The existing Zanpakutō manifestation dissolves into spiritual energy.

Long black spiritual ribbons form around the body.

Temporary head-associated ribbons and spiritual coverings manifest; preserve the player skin and head.

The surrounding aura contracts into a concentrated dark formation.

Attack VFX

[T11-P0577]
Preserve the existing Mugetsu gameplay and attack geometry.

Where rendering improvements are appropriate, use:

- Large curved dark spiritual surfaces.
- Near-black internal material.
- Thin white spiritual highlights.
- Animated layered spiritual currents.
- Broad flowing ribbons.
- Concentrated spiritual pressure effects.

Do not replace the existing attack with a generic particle explosion.

Functionality
Preserve existing Mugetsu functionality and power-loss mechanics.

Mugetsu represents a temporary culmination of the player's spiritual power.

Successfully completing Mugetsu initiates the Fullbring chapter.

Do not introduce a new resource or separate technique identity. Apply the two-stage awakening and mastery scaling in Amendment T11-AM01.

18. Mugetsu Power Loss
After the initial successful narrative Mugetsu release only, apply the following spiritual seals.

                          Power                           State

                 Zanpakutō             Sealed

                 Shikai                Sealed

                 Bankai                Sealed

                 Soul Reaper spells    Sealed

[T11-P0578]
                Hollowfication         Sealed

                                       Preserve existing independent access
                Hollow abilities
                                       rules

                Quincy abilities       Sealed

                Unrelated disciplines Sealed

                Ability mastery        Preserved

                Fullbring progression Available

Preserve the existing independent Hollow access rules.

Do not delete learned abilities or accumulated mastery.

Use a persistent spiritual seal system to temporarily prevent activation.

Power-Loss Sequence
After the existing Mugetsu ability successfully resolves:

   1. Terminate the active Mugetsu manifestation.
   2. Terminate incompatible Soul Reaper releases.
   3. Remove active Soul Reaper-owned transformation modifiers.
   4. Apply the appropriate spiritual seals.
   5. Preserve all learned abilities and mastery.
   6. Unlock the Lost Badge progression.
   7. Update the Veil Codex.

Do not trigger power loss merely because Mugetsu is unlocked, selected or unsuccessfully
activated.

The power-loss transition must be committed once per valid progression event.

Do not allow relogging, changing dimensions or changing equipment to bypass spiritual seals.

[T11-P0579]
19. Quest VIII — The Lost Agent
Acquisition
After completing Mugetsu, the player obtains access to the Lost Badge progression.

Preserve the existing Lost Badge acquisition method.

The Lost Badge becomes the foundation of the player's Fullbring powers.

Fullbring Progression
The Fullbring questline contains three sequential trials:

   1. Recovery Trial.
   2. Blade Trial.
   3. Mantle Trial.

Badge Guard and the Guard Trial are removed.

Do not introduce a replacement Guard Trial.

Fullbring is an independent discipline developed during the player's spiritual recovery.

Completing Fullbring does not permanently enhance Soul Reaper abilities.

20. Fullbring — Recovery Trial
Requirements
- Complete Mugetsu.
- Obtain the Lost Badge.
- Complete the Recovery Trial.

Preserve the existing Recovery Trial encounter and functionality wherever compatible.

Rewards

[T11-P0580]
- Bringer Light.
- Restore previously sealed ordinary spells.
- Restore access to their existing mastery.
- Unlock the Blade Trial.

The player should regain ordinary spellcasting capabilities without needing to relearn previously
acquired abilities.

Important Restriction
The Recovery Trial must not restore:

- Zanpakutō.
- Shikai.
- Bankai.
- Hollowfication.

The player has recovered their spiritual spellcasting capabilities but has not recovered their
Zanpakutō.

Getsuga Tenshō and other weapon-dependent abilities must support their existing recovered
casting behavior or an appropriate Fullbring casting context.

This temporary casting context must not grant access to a sealed Zanpakutō release.

Recovery VFX
Spiritual currents gather around the Lost Badge.

White and pale green Fullbring energy travels outward.

Previously sealed spellcasting capabilities become available.

Use a restrained spiritual recovery effect.

Do not manifest Shikai or Bankai during this sequence.

21. Bringer Light
Acquisition

[T11-P0581]
Automatically unlocked after completing the Fullbring Recovery Trial.

Functionality
Preserve existing Bringer Light gameplay.

Maintain its existing:

- Movement behavior.
- Distance.
- Charges.
- Energy consumption.
- Cooldown.
- Mastery improvements.
- Collision restrictions.

Bringer Light remains an independent Fullbring movement ability.

It does not replace Flash Step or Sonído.

VFX
Manifest a brief green-white spiritual formation beneath the player's feet.

Thin spiritual currents extend along the movement direction.

Generate a short-lived pose-matched afterimage at departure.

Use tapered green-white movement ribbons.

At arrival, generate a small spiritual pressure ripple.

Keep Bringer Light visually distinct from Flash Step's white-blue spiritual movement and
Sonído's Hollow visual identity.

Mastery
Preserve existing Bringer Light mastery requirements.

Do not introduce additional mastery gates for the Blade Trial unless already required by the
existing encounter.

[T11-P0582]
22. Fullbring — Blade Trial
Requirements
- Complete the Recovery Trial.
- Complete the Blade Trial.

The Blade Trial becomes available immediately after the Recovery Trial.

Do not require Badge Guard.

Preserve the existing Blade Trial encounter and functionality wherever compatible.

Rewards
- Crescent Fang.
- Fullbring Mantle.
- Access to the Mantle Trial.

Neither reward restores the player's original Zanpakutō releases.

23. Crescent Fang
Acquisition
Automatically unlocked after completing the Fullbring Blade Trial.

Functionality
Preserve existing Crescent Fang gameplay.

Remove any dependency on Badge Guard or its counterattack mechanic.

Crescent Fang must function independently through its ordinary casting behavior.

Preserve existing:

- Damage.

[T11-P0583]
- Range.
- Geometry.
- Energy consumption.
- Cooldown.
- Mastery improvements.
- Compatible Fullbring interactions.

VFX
Manifest a distinct three-dimensional Fullbring spiritual crescent.

Use:

- Curved layered geometry.
- Defined luminous boundaries.
- Animated internal spiritual currents.
- Tapered trailing ribbons.
- Concentrated spiritual impact effects.

Preserve the existing Crescent Fang color palette and visual identity.

Do not simply reuse Getsuga Tenshō with identical appearance.

Mastery
Preserve existing Crescent Fang mastery requirements.

Do not introduce additional mandatory mastery requirements for the Mantle Trial unless already
required by the existing encounter.

24. Fullbring Mantle
Acquisition
Automatically unlocked after completing the Fullbring Blade Trial.

Classification
Independent Fullbring transformation.

[T11-P0584]
Functionality
Preserve existing Fullbring Mantle:

- Transformation duration.
- Activation cost.
- Recurring energy consumption.
- Cooldown.
- Existing Fullbring-specific bonuses.
- Existing ability interactions.
- Mastery progression.

Fullbring Mantle must not permanently modify Soul Reaper statistics.

Do not introduce additional Getsuga Tenshō, Flash Step, Shikai or Bankai enhancements
through Fullbring.

Appearance
Preserve the existing Fullbring Mantle model and visual identity.

Improve rendering quality where necessary using:

- Actual model-attached spiritual geometry.
- Layered spiritual materials.
- Animated internal currents.
- Smooth transformation transitions.
- Defined emissive boundaries.
- Controlled spiritual motion trails.

The mantle should follow the player's animated model.

Preserve compatible skin, armor and held-item rendering.

Activation Animation
Spiritual currents converge around the Lost Badge.

Energy extends outward across the player's body.

The Fullbring Mantle manifestation progressively assembles.

A restrained spiritual pressure ripple expands outward.

The mantle stabilizes.

[T11-P0585]
Deactivation
The mantle dissolves into spiritual fragments and retracting currents.

Remove only Fullbring Mantle-owned effects and modifiers.

Mastery
Preserve existing Fullbring Mantle mastery objectives.

Apply the standardized transformation duration and upkeep progression.

Fullbring Mantle remains independently usable after completing the Soul Reaper questline.

25. Fullbring — Mantle Trial
Requirements
- Complete the Blade Trial.
- Fullbring Mantle unlocked.
- Complete the Mantle Trial while Fullbring Mantle is active.

Preserve the existing Mantle Trial encounter and functionality wherever compatible.

This is the final trial of the Soul Reaper and Fullbring narrative progression.

Rewards
- Cross Fang.
- Restore original Zanpakutō access.
- Restore original Shikai.
- Restore original Bankai.
- Restore previously unlocked Hollowfication.
- Restore Dangai / Mugetsu once per life without repeated sacrifice.
- Complete the Soul Reaper questline.

Preserve all existing ability mastery.

Important Restrictions

[T11-P0586]
The Mantle Trial must not:

- Evolve the Zanpakutō.
- Introduce Fullbring Shikai.
- Introduce Fullbring Bankai.
- Change the original Shikai model.
- Change the original Bankai model.
- Change the original Bankai clothing.
- Increase Soul Reaper damage.
- Increase Getsuga Tenshō size.
- Increase Flash Step distance.
- Increase Bankai movement bonuses.
- Increase Zanpakutō melee damage.
- Introduce permanent Fullbring reinforcement.
- Reset existing Soul Reaper mastery.

The player recovers exactly the Soul Reaper powers they possessed before Mugetsu.

Fullbring abilities remain independently available.

26. Cross Fang
Acquisition
Automatically unlocked after completing the Fullbring Mantle Trial.

Functionality
Preserve existing Cross Fang gameplay.

Maintain its existing:

- Attack behavior.
- Damage.
- Range.
- Geometry.
- Energy consumption.
- Cooldown.
- Mastery improvements.
- Fullbring-specific interactions.

[T11-P0587]
Cross Fang is the final ability acquired through the Fullbring questline.

It does not evolve into a Soul Reaper technique.

VFX
Preserve the existing Cross Fang visual identity.

Where procedural rendering improvements are necessary, use:

- Intersecting three-dimensional spiritual crescents.
- Defined luminous leading boundaries.
- Animated internal spiritual currents.
- Layered material depth.
- Curved trailing ribbons.
- A concentrated intersection region.
- Directional spiritual pressure effects on impact.

Keep the attack visually distinct from Crescent Fang and Getsuga Tenshō.

Do not introduce Getsuga Jūjishō or use Cross Fang as a disguised replacement for it.

Mastery
Preserve existing Cross Fang mastery requirements.

Cross Fang can continue progressing through M1–M5 after the Soul Reaper questline is
completed.

No additional narrative progression is unlocked at Cross Fang M5.

27. Complete Spiritual Restoration
Identity
Complete Spiritual Restoration represents the conclusion of the Soul Reaper questline.

It is a permanent quest completion state, not an ability, passive, transformation or power
enhancement.

[T11-P0588]
The player has recovered their original Soul Reaper powers and independently developed
Fullbring.

Restoration Sequence
After successfully completing the Mantle Trial:

   1. Validate the player's Fullbring progression.
   2. Validate successful completion of the Mantle Trial.
   3. Unlock Cross Fang.
   4. Remove the remaining Zanpakutō seal.
   5. Remove the Shikai seal.
   6. Remove the Bankai seal.
   7. Remove the Hollowfication seal.
   8. Restore any remaining abilities sealed exclusively by Mugetsu.
   9. Preserve all existing mastery.
   10.Mark the Soul Reaper questline as complete.
   11.Update the Veil Codex.

Commit the restoration transaction once.

Do not grant duplicate weapons or progression rewards.

Restoration VFX
White spiritual currents gather around the player.

The original Zanpakutō silhouette manifests.

The player's original spiritual energy returns.

A circular spiritual pressure ripple expands outward.

The restoration effect dissolves.

The original Zanpakutō remains available.

Do not manifest a redesigned Fullbring Zanpakutō.

Do not automatically activate Bankai or Hollowfication.

Final Available Releases
The player retains access to:

[T11-P0589]
- Original sealed Zanpakutō.
- Original Shikai — Zangetsu.
- Original Bankai — Tensa Zangetsu.
- Hollowfication.
- Compatible Shikai and Hollowfication combinations.
- Compatible Bankai and Hollowfication combinations.

Restore Dangai / Mugetsu permanently after Complete Spiritual Restoration, usable once per Minecraft life without repeated sacrifice. See Amendment T11-AM01.

Do not introduce repeatable power-loss loops or duplicate Fullbring rewards.

28. Final Soul Reaper and Fullbring Ability
Structure
        Ability or release            Discipline                     Acquisition

   Zanpakutō                  Soul Reaper                Spiritual Awakening

   Spiritual Perception       Soul Reaper                Spiritual Awakening

   Flash Step                 Soul Reaper                Substitute Soul Reaper

   Foundational Soul Reaper                              Existing abilities distributed through
                            Soul Reaper
   abilities                                             early quests

   Zanpakutō Meditation       Soul Reaper                Substitute Soul Reaper

   Shikai                     Soul Reaper                Zanpakutō Spirit Trial

   Getsuga Tenshō             Soul Reaper                Shikai acquisition

   Bankai                     Soul Reaper                Bankai Manifestation Trial

[T11-P0590]
                              Soul Reaper/Hollow
   Hollowfication                                        Inner Hollow Trial
                              convergence

   Mugetsu                    Soul Reaper                Final Getsuga Tenshō Trial

   Bringer Light              Fullbring                  Recovery Trial

   Crescent Fang              Fullbring                  Blade Trial

   Fullbring Mantle           Fullbring                  Blade Trial

   Cross Fang                 Fullbring                  Mantle Trial

Spiritual Perception, Zanpakutō Meditation and weapon releases should retain their appropriate
classifications.

Do not automatically register every progression milestone as a selectable spell.

29. Mastery Requirements Overview
     Progression milestone                           Required mastery

  Inner World access            Flash Step M2, two foundational Soul Reaper abilities M2

  Shikai                        Flash Step M2, two foundational Soul Reaper abilities M3

                                Getsuga Tenshō M4, Flash Step M3, three Soul Reaper
  Bankai
                                abilities M3

  Hollowfication                Bankai M3, Cero M3, Hierro M2

[T11-P0591]
  Mugetsu                       Bankai M5, Getsuga Tenshō M5, Hollowfication M4

  Recovery Trial                Existing trial requirements

  Blade Trial                   Recovery Trial completed

  Mantle Trial                  Blade Trial completed, Fullbring Mantle active

  Complete Spiritual
                                Mantle Trial completed
  Restoration

Preserve existing mastery thresholds and ability-specific objectives.

Do not introduce additional mandatory mastery grinding after Mugetsu solely to extend the
Fullbring chapter.

Do not require Blut Vene or any other Quincy ability.

30. Transformation Profiles
                   Profile                Zanpakutō            Active manifestation

          Sealed release         Original Zanpakutō           None

          Shikai                 Original Zangetsu            Shikai

          Bankai                 Original Tensa Zangetsu      Bankai

          Hollowfication Shikai Original Zangetsu             Shikai + Hollowfication

          Hollowfication Bankai Original Tensa Zangetsu       Bankai + Hollowfication

[T11-P0592]
                                   Final Getsuga
          Mugetsu                                                Mugetsu
                                   manifestation

          Fullbring                Lost Badge manifestation      Fullbring Mantle

Use the same original Shikai and Bankai profiles before Mugetsu and after Fullbring restoration.

Do not introduce separate restored, Fullbring-enhanced or evolved versions of these profiles.

Fullbring completion changes ability availability, not transformation statistics.

Preserve existing independent Hollow and Fullbring compatibility rules.

31. Transformation Mastery
Preserve existing transformation mastery objectives wherever possible.

Use the standardized transformation mastery progression:

                                                               Upkeep
                         Mastery Duration multiplier
                                                              reduction

                         M1       1.00×                  0%

                         M2       1.15×                  5%

                         M3       1.30×                  10%

                         M4       1.45×                  15%

                         M5       1.60×                  20%

Apply these modifiers to the existing base transformation duration and recurring energy upkeep.

[T11-P0593]
Apply them to compatible temporary transformations, including:

- Bankai.
- Hollowfication.
- Fullbring Mantle.

Preserve Mugetsu's specialized behavior rather than forcing it into an incompatible
transformation duration model.

Shikai remains a sustained release and is not subject to temporary transformation duration
scaling.

Mastery Preservation
Bankai uses one mastery record throughout the entire questline.

Shikai uses its existing release progression.

Hollowfication retains its existing mastery.

Fullbring abilities maintain independent mastery records.

Mugetsu power loss does not delete mastery.

Fullbring recovery does not increase mastery automatically.

32. Permanent Soul Reaper Progression
Store the player's permanent narrative progression separately from their active release.

                         Stat
                                          Permanent progression
                          e

                        E0      Asauchi

                        E1      Awakened Zanpakutō

                        E2      Original Shikai unlocked

[T11-P0594]
                         E3     Original Bankai unlocked

                         E4     Powers sealed after Mugetsu

                         E5     Ordinary spells recovered through Fullbring

                         E6     Original Soul Reaper powers fully restored

These states represent narrative progression rather than numerical mastery ranks.

E6 is the final progression state.

E6 must not select an evolved Zanpakutō model or grant additional combat modifiers.

The original Shikai and Bankai unlock records remain intact throughout E4 and E5.

Their availability is temporarily controlled by spiritual seals.

Track individual Fullbring trial completion separately.

33. Spiritual Seal System
Maintain separate states for:

- Learned abilities.
- Ability mastery.
- Sealed abilities.
- Available abilities.
- Permanent Soul Reaper progression.
- Active Zanpakutō release.
- Current quest chapter.
- Completed Fullbring trials.

A sealed ability remains learned but cannot be activated until its seal is removed.

Before Mugetsu
Previously acquired abilities remain available according to ordinary discipline requirements.

[T11-P0595]
After initial narrative Mugetsu
Apply the defined spiritual seals. Restored releases never apply them.

Preserve learned abilities and mastery.

After Recovery Trial
Restore ordinary sealed spells.

Keep Zanpakutō, Shikai, Bankai and Hollowfication sealed.

After Blade Trial
Unlock Crescent Fang and Fullbring Mantle.

Maintain the remaining spiritual seals.

After Mantle Trial
Remove the remaining Mugetsu-related seals.

Restore original Zanpakutō releases and Hollowfication.

Mark the questline as complete.

Validation
All casting authorization must validate spiritual seals server-side.

Prevent bypass through:

- Equipment switching.
- Spellbook selection.
- Alternate casting.
- Duplicate items.
- Relogging.
- Dimension changes.
- Existing compatible item-based casting systems.

Do not remove seals imposed by unrelated systems.

[T11-P0596]
34. Soul Reaper Quest Journal
Introduce a dedicated Soul Reaper quest page within the Veil Codex.

Display:

- Current chapter.
- Completed chapters.
- Active objectives.
- Objective progress.
- Required abilities.
- Required mastery ranks.
- Required materials.
- Trial locations.
- Quest rewards.
- Current Zanpakutō state.
- Sealed abilities.
- Available releases.
- Upcoming progression milestones.
- Meditation availability.
- Fullbring trial completion.
- Final quest completion status.

Completed Questline
After the Mantle Trial, display:

The Path of Ichigo — Complete

Explain that:

- The original Zanpakutō has been restored.
- Shikai and Bankai are available again.
- Previously unlocked Hollowfication has been restored.
- All four Fullbring abilities remain available.
- Existing mastery can continue progressing.

Do not display additional Soul Reaper narrative chapters.

Do not display unavailable Thousand-Year Blood War transformations as future unlocks.

[T11-P0597]
35. Quest and Encounter Architecture
Use server-authoritative quest progression.

Each quest definition should contain:

- Quest identifier.
- Required previous chapter.
- Required abilities.
- Required mastery ranks.
- Objective definitions.
- Encounter definition where applicable.
- Reward definitions.
- Completion state.
- Appropriate spiritual seal changes.

Objective Validation
Count only legitimate qualifying actions.

Do not allow duplicate objective credit from a single event.

Preserve existing mastery validation and encounter contribution rules.

Inner World Encounters
Track:

- Encounter owner.
- Encounter identifier.
- Current phase.
- Associated quest.
- Spawned spiritual entities.
- Completion status.
- Original world return position.

Prevent duplicate encounter rewards.

Failed encounters must not erase previously completed chapters or accumulated mastery.

Use existing trial retry and cleanup infrastructure.

NPC Ability Usage

[T11-P0598]
Reuse existing player ability handlers where appropriate.

Use independent NPC cooldowns, health and combat balancing.

NPCs must not consume or modify player mastery records.

36. General Technical Requirements
- Preserve existing Soul Reaper ability registry IDs.
- Preserve existing Hollow, Fullbring and Quincy progression where not explicitly changed.
- Use shared ability handlers for compatible transformation variants.
- Do not create duplicate Getsuga Tenshō abilities.
- Do not create separate restored Bankai mastery tracks.
- Validate quest completion server-side.
- Persist quest progression across server restarts.
- Prevent duplicate quest rewards.
- Prevent players from bypassing spiritual seals.
- Prevent ordinary crafting from bypassing Zanpakutō progression.
- Preserve unrelated disciplines.
- Preserve existing magical energy and cooldown systems.
- Synchronize weapon appearance and transformation state in multiplayer.
- Remove temporary transformation modifiers correctly.
- Do not refresh transformation duration by switching release profiles.
- Preserve legitimate existing player progression during migration.

Fullbring completion must not introduce additional Soul Reaper attribute modifiers.

Use the original Shikai and Bankai handlers, models and material profiles after restoration.

37. Casting and Transformation
Architecture
Use a server-authoritative casting pipeline.

   1. Validate ability authorization.
   2. Validate spiritual seals.
   3. Resolve mastery.

[T11-P0599]
   4. Resolve the current release or transformation profile.
   5. Validate compatibility.
   6. Validate magical energy.
   7. Validate cooldown and charge state.
   8. Validate targeting.
   9. Resolve gameplay parameters.
   10.Commit activation.
   11.Consume energy once.
   12.Apply cooldown once.
   13.Execute the ability.
   14.Synchronize visual parameters.
   15.Award qualifying mastery.

Shared Ability Identity
Getsuga Tenshō retains one underlying ability identity across:

- Shikai.
- Bankai.
- Hollowfication Shikai.
- Hollowfication Bankai.
- Existing recovered Fullbring casting context.

Do not introduce an enhanced post-Fullbring Getsuga Tenshō.

Modifier Ownership
Track which transformation owns each temporary attribute modifier.

Removing Bankai must remove only Bankai-owned modifiers.

Removing Hollowfication must remove only Hollowfication-owned modifiers.

Removing Fullbring Mantle must remove only Fullbring Mantle-owned modifiers.

Do not remove unrelated discipline or equipment effects.

38. Visual Quality Requirements
All new Zanpakutō releases, transformations and spiritual abilities must meet the technical
visual standard established by Divergent Fist.

[T11-P0600]
Audit the existing rendering implementation before introducing new systems.

Use:

- Actual three-dimensional geometry.
- Procedural curved meshes.
- Animated internal material layers.
- View-dependent apparent depth.
- Emissive spiritual boundaries.
- Articulated model attachments.
- Animated cloth and chain geometry.
- Spiritual motion trails.
- Localized surface deformation.
- Smooth transformation transitions.
- Partial-tick animation interpolation.

Avoid relying exclusively on:

- Vanilla particles.
- Flat billboards.
- Simple recolored projectiles.
- Generic spherical auras.
- Uniformly emissive surfaces.

Every major release must possess a recognizable silhouette and visual identity.

Visual Identity Overview
            Manifestation                         Primary visual identity

        Asauchi                 Ordinary silver spiritual katana

        Awakened
                                Oversized silver blade
        Zanpakutō

        Shikai                  Large black cleaver, blue-white spiritual currents

                                Slender black katana, black robe, crimson spiritual
        Bankai
                                currents

[T11-P0601]
        Hollowfication        White Hollow mask, turbulent black-and-red energy

        Mugetsu               Concentrated dark spiritual energy and flowing ribbons

        Fullbring             Existing independent Fullbring visual identity

Do not create Fullbring-enhanced Shikai or Bankai visual profiles.

39. Procedural Rendering Architecture
Reuse existing rendering systems wherever appropriate.

Potential reusable components include:

- Curved spiritual crescent meshes.
- Layered spiritual material shaders.
- Procedural motion ribbons.
- Model-attached geometry.
- Pose-matched afterimages.
- Spiritual pressure rings.
- Animated cloth extensions.
- Procedural chain geometry.

Verify the actual existing source before selecting implementations.

Model Attachment
Support:

- Standard player models.
- Slim player models.
- First-person rendering.
- Third-person rendering.
- Existing casting animations.
- Compatible armor and held items.

The Hollow mask must follow the animated head.

[T11-P0602]
Bankai clothing must follow the animated player model.

Zanpakutō cloth and chain extensions must follow the weapon's actual movement.

Material Depth
Use layered internal spiritual materials to create visible depth.

Distinguish view-dependent shader parallax from actual scene refraction.

Do not claim environmental distortion unless the renderer genuinely supports scene sampling.

Performance
Use:

- Distance-based mesh resolution.
- Frustum culling.
- Reusable buffers.
- Material batching.
- Bounded translucent layers.
- Configurable particle limits.
- Partial-tick interpolation.

Do not create unnecessary physical entities solely for cosmetic spiritual geometry.

40. Multiplayer Synchronization
Keep the following server-authoritative:

- Quest progression.
- Learned abilities.
- Mastery.
- Spiritual seals.
- Active Zanpakutō release.
- Active transformations.
- Energy.
- Cooldowns.
- Charges.
- Trial completion.
- Inner World encounter state.

[T11-P0603]
Synchronize sufficient parameters for clients to reconstruct visuals.

Include:

- Ability identifier.
- Owner identifier.
- Current release profile.
- Transformation state.
- Animation timing.
- Remaining transformation duration.
- Relevant target identifiers.
- Resolved geometry parameters.
- Deterministic visual seed.

Generate procedural meshes client-side.

Do not transmit individual mesh vertices every tick.

41. Persistence and Player Data Migration
Preserve legitimate existing player progression.

Persist:

- Soul Reaper quest chapter.
- Completed objectives.
- Learned abilities.
- Ability mastery.
- Spiritual seals.
- Permanent Soul Reaper progression.
- Fullbring trial completion.
- Final spiritual restoration status.

Existing Fullbring Progression
If the player has already completed the Recovery Trial, make the Blade Trial available.

If the player has already completed the Blade Trial, preserve Crescent Fang and Fullbring
Mantle.

If the player has already completed the Mantle Trial, preserve Cross Fang and restore their
original Soul Reaper powers.

[T11-P0604]
Do not require legitimately completed trials to be repeated.

Removed Guard Progression
Remove Badge Guard and the Guard Trial from acquisition and progression requirements.

Preserve downstream Fullbring progression for players who previously completed the Guard
Trial.

Do not grant duplicate rewards.

Previously Planned Evolution States
If Fullbring Shikai, Fullbring Bankai or later Soul Reaper evolution states have already been
implemented, migrate affected players to the appropriate original release and completed
recovery state.

Preserve underlying legitimate mastery.

Remove unsupported evolution-specific modifiers.

Do not delete unrelated shared assets or ability infrastructure.

Migration must remain idempotent across repeated logins and server restarts.

42. Explicitly Excluded Content
Do not implement the following content as part of the Soul Reaper overhaul:

Fullbring Enhancements
- Fullbring Shikai.
- Fullbring Bankai.
- Fullbring-enhanced Zangetsu.
- Fullbring-enhanced Tensa Zangetsu.
- Fullbring Bankai clothing.
- Permanent Fullbring damage bonuses.
- Permanent Fullbring melee bonuses.
- Permanent Fullbring movement bonuses.
- Permanent Fullbring Getsuga Tenshō enhancements.

[T11-P0605]
- Permanent Fullbring Flash Step enhancements.

Thousand-Year Blood War Progression
- The Broken Blade quest.
- Broken Zanpakutō.
- Mandatory defeat against a Quincy adversary.
- Quincy heritage convergence.
- Blut Vene progression requirements.
- Palace of the Blade.
- Spiritual reforging ritual.
- True Zanpakutō.
- Dual Zangetsu.
- True Shikai.
- Getsuga Jūjishō.
- Zanpakutō Unification Trial.
- True Bankai.
- Hollow Reconciliation Trial.
- Horn of Salvation.
- Gran Rey Getsuga.
- Final Spiritual Convergence Trial.
- Blood Chains.
- Spiritual Echo.

Remove planned recipes, structures, encounters, progression requirements and Codex entries
exclusively associated with these excluded features.

Do not introduce replacement transformations or equivalent abilities under different names.

43. Independent Discipline Compatibility
Hollow
Preserve independent Hollow progression.

This includes existing:

- Bala.
- Pesquisa.
- Sonído.

[T11-P0606]
- Cero.
- Hierro.
- Cero Doble.
- Gran Rey Cero.
- Caja Negación.
- Garganta Echo.
- Sudo Vasto Lorde.
- True Vasto Lorde.
- Hollow Rebirth.

Do not require completion of the entire Hollow discipline for Soul Reaper progression.

Only the explicitly defined Cero and Hierro mastery requirements are mandatory for the Inner
Hollow Trial.

Fullbring
Preserve the four independent Fullbring abilities:

- Bringer Light.
- Crescent Fang.
- Fullbring Mantle.
- Cross Fang.

Remove Badge Guard.

Fullbring completion restores Soul Reaper powers but does not enhance them.

Quincy
Preserve the independent Quincy overhaul, including:

- Heilig Bogen.
- Arrow Rain.
- Hirenkyaku.
- Blut Vene.
- Ransōtengai.
- Blut Arterie.
- Vollständig.
- Antithesis.
- Reishi Temple progression.
- Wandenreich Medallions.
- Supported stolen Bankai.

[T11-P0607]
Remove all planned Quincy mastery requirements for Soul Reaper progression.

Do not remove Quincy content solely because the Thousand-Year Blood War Shinigami
storyline has been excluded.

> Manual acceptance/report section relocated to `manual/11-soul-reaper.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

46. Implementation Order
Phase I — Source Audit
   1. Inspect existing Soul Reaper abilities.
   2. Inspect Zanpakutō item and release architecture.
   3. Inspect existing mastery systems.
   4. Inspect Mugetsu power-loss behavior.
   5. Inspect existing Fullbring progression.
   6. Inspect existing Inner World and trial infrastructure.
   7. Inspect existing procedural rendering systems.

Phase II — Soul Reaper Foundation
   8. Implement Asauchi acquisition.
   9. Implement Spiritual Awakening.
   10.Implement the Substitute Soul Reaper quest.
   11.Integrate foundational Soul Reaper abilities.
   12.Implement Zanpakutō Meditation.
   13.Implement Inner World access.

Phase III — Zanpakutō Releases
   14.Implement the Shikai trial.
   15.Integrate original Shikai.
   16.Integrate Getsuga Tenshō.
   17.Implement the Bankai manifestation trial.
   18.Integrate original Bankai.
   19.Implement Bankai rendering improvements.

Phase IV — Hollow Convergence
   20.Implement Hollow mastery prerequisites.
   21.Implement the Inner Hollow Trial.
   22.Integrate Hollowfication.

[T11-P0610]
   23.Implement compatible transformation profiles.
   24.Implement the Final Getsuga Tenshō Trial.
   25.Integrate Mugetsu.

Phase V — Power Loss and Fullbring
   26.Implement persistent spiritual seals.
   27.Integrate Mugetsu power loss.
   28.Integrate Lost Badge acquisition.
   29.Remove Badge Guard and Guard Trial requirements.
   30.Implement the Recovery Trial.
   31.Integrate Bringer Light.
   32.Implement the Blade Trial.
   33.Integrate Crescent Fang.
   34.Integrate Fullbring Mantle.
   35.Implement the Mantle Trial.
   36.Integrate Cross Fang.
   37.Implement complete restoration of original Soul Reaper powers.

Phase VI — Integration
   38.Implement multiplayer synchronization.
   39.Implement persistence and migration.
   40.Complete the Veil Codex quest journal.
   41.Remove excluded progression references.
   42.Compile the project.
   43.Perform acceptance testing.
   44.Perform cross-discipline regression testing.

Compile after each major implementation phase.

47. Final Discipline Identity
Soul Reaper progression should represent a complete spiritual journey without requiring an
excessive number of transformations.

The player:

   1. Obtains an Asauchi.
   2. Awakens their Zanpakutō.

[T11-P0611]
   3. Learns foundational Soul Reaper abilities.
   4. Discovers their Inner World.
   5. Unlocks Shikai.
   6. Masters Bankai.
   7. Encounters their Inner Hollow.
   8. Unlocks Hollowfication.
   9. Achieves Mugetsu.
   10.Sacrifices their spiritual powers.
   11.Develops Fullbring.
   12.Recovers their original spiritual powers.

The final reward is complete spiritual restoration and access to an independent Fullbring
discipline.

The player does not become permanently stronger through a new Zanpakutō evolution.

The original Shikai, Bankai and Hollowfication remain the definitive Soul Reaper manifestations.

Prioritize the quality of these existing transformations, their gameplay, procedural VFX, quest
encounters and mastery systems rather than introducing additional forms.

After implementation, report:

- Modified source files.
- Final quest progression.
- Asauchi acquisition.
- Zanpakutō progression.
- Meditation functionality.
- Inner World implementation.
- Shikai and Bankai implementation.
- Hollow convergence.
- Hollowfication.
- Mugetsu power loss.
- Spiritual seal architecture.
- Fullbring trial progression.
- Independent Fullbring abilities.
- Original Soul Reaper restoration.
- Removed progression requirements.
- Procedural rendering improvements.
- Multiplayer synchronization.
- Persistence and migration.
- Veil Codex changes.
- Compilation results.
- Completed acceptance tests.
- Remaining limitations.

[T11-P0612]
- Architectural conflicts.
- Deviations from this specification.

48. Relic Weapon Architecture
Implement the Asauchi and Zanpakutō progression using the existing relic weapon architecture
wherever possible.

The Zanpakutō is a persistent player-bound spiritual relic with multiple unlockable manifestation
profiles.

Relic Manifestations
- Asauchi.
- Awakened Zanpakutō.
- Shikai — Zangetsu.
- Bankai — Tensa Zangetsu.
- Spiritually sealed Zanpakutō.

These manifestations must not maintain independent copies of the player's progression.

Resolve the appropriate manifestation from the player's persistent Soul Reaper progression,
spiritual seals and active release state.

Persistent Relic Data
Track:

- Relic type.
- Bound owner UUID.
- Relic instance identifier.
- Relevant item data version.
- Valid ownership state.

Store permanent quest progression, learned abilities, mastery and release unlocks in player
progression data.

Do not store authoritative mastery or quest completion exclusively on the weapon.

[T11-P0613]
Relic Ownership
The Asauchi binds to the player upon first equipping it.

A different player cannot use another player's relic to bypass their own Soul Reaper
progression.

An unbound Asauchi may be traded normally.

A bound relic cannot transfer its owner's progression.

Duplicating, dropping or replacing the relic must not duplicate progression rewards.

Replacement and Durability
The Zanpakutō should not permanently break through ordinary durability consumption.

If the player loses their relic, crafting and binding a replacement Asauchi restores access to their
existing legitimate weapon progression.

Do not require the player to repeat completed quests.

Replacing the relic must not remove spiritual seals.

Do not reset mastery, cooldowns or transformation state through relic replacement.

Preserve compatible enchantments and item data when changing manifestation profiles.

49. Relic Weapon Controls
Use the existing relic weapon and spellcasting input architecture.

Implement the following input priority:

- Left-click: ordinary Zanpakutō melee attack.
- Right-click: existing selected relic ability or release interaction.
- Shift + Right-click: Zanpakutō Meditation.
- Existing Cast input: selected authorized Soul Reaper ability.
- Existing Alt Cast input: supported alternate ability behavior.

Preserve existing dedicated Shikai and Bankai activation controls wherever available.

Audit all existing input handlers before assigning new bindings.

[T11-P0614]
One input must not simultaneously activate meditation, release Bankai and cast a selected
ability.

Meditation takes priority when Shift + Right-click is used with an authorized Zanpakutō.

Provide clear feedback when an interaction is unavailable.

Equipment Authorization
Weapon-dependent Soul Reaper abilities require an authorized Zanpakutō.

Distinguish weapon-dependent abilities from independent spiritual abilities.

Flash Step and other independent techniques should retain their existing equipment
requirements.

During Fullbring recovery, use the Lost Badge as the authorized casting context for restored
weapon-dependent spells where necessary.

This must not manifest or unlock a sealed Zanpakutō.

Unequipping
When the player unequips the Zanpakutō, validate whether its active release can remain active.

If the release requires the weapon to remain equipped, terminate the release and remove its
owned modifiers.

Do not reset cooldowns or refill charges.

50. Mugetsu Activation Lifecycle
Rework Mugetsu into an explicitly managed, server-authoritative narrative ability.

Activation Requirements
- Mugetsu permanently unlocked.
- Original Tensa Zangetsu held in the main hand; validate compatible transformation state. Dangai replaces Bankai modifiers; no unauthorized Hollowfication stacking.
- Authorized Zanpakutō equipped.
- Before restoration, validate existing applicable activation cost; after restoration no additional awakening resource penalty.
- No conflicting transformation.

[T11-P0615]
- No active spiritual seal preventing activation.
- Initial sacrifice not yet completed, OR Complete Spiritual Restoration achieved and the current life activation unused.

Activation
The first successful activation enters Dangai, the sustained combat stage defined in Amendment T11-AM01.

Preserve existing base energy costs, startup timing and attack balancing unless an explicit
replacement is provided.

During manifestation:

- During Dangai, override the sword model; conceal it only during the final Mugetsu transformation.
- Manifest the existing Mugetsu appearance.
- Suspend incompatible transformation modifiers.
- During the final release sequence only, suspend incompatible casting; Dangai permits ordinary compatible combat.
- Allow the dedicated Mugetsu attack release.
- Preserve the underlying relic item and progression data.

Use the explicit Dangai mastery durations in Amendment T11-AM01 (90/100/110/120/135 seconds). Timeout automatically initiates the final release.

Attack Release
Recasting during Dangai, or reaching its timeout, initiates the Mugetsu transformation and releases the existing spiritual attack exactly once.

Preserve its existing attack geometry, damage, range and collision behavior.

Resolve the attack server-side.

The initial narrative spiritual sacrifice occurs after the attack has successfully been committed and released. Restored releases never trigger it.

A successful hit is not required.

Do not allow the player to avoid the spiritual sacrifice by missing the target.

Cancellation
If manifestation is interrupted before successful attack release:

- Remove the Mugetsu manifestation.
- Remove Mugetsu-owned modifiers.
- Restore ordinary rendering.

[T11-P0616]
- Preserve permanent ability unlocks.
- Do not initiate Fullbring progression.
- Do not apply spiritual power loss.

Handle death and invalid equipment as interruptions; persist valid active state across disconnect and dimension changes. Expiration is a release trigger, not cancellation.

Do not refund committed activation costs unless required by existing cancellation rules.

Narrative Completion
Only the initial successful Mugetsu release is a one-time narrative sacrifice. Persist the sacrifice-completed flag permanently. After Complete Spiritual Restoration, restore the same awakening and mastery, with one Dangai activation per Minecraft life. Manual recast or timeout releases Mugetsu without power loss, sealing or additional penalties. Death and respawn restore availability; logout, dimension transfer and restart do not. Display the awakening as usable or consumed for this life in the Veil Codex. Never repeat the Fullbring recovery loop. Amendment T11-AM01 governs the complete lifecycle.

51. Spiritual Seal Reconciliation
Only when the initial narrative Mugetsu successfully resolves, perform the following spiritual seal reconciliation. Never apply it to restored releases.

For every ability or manifestation affected by the Mugetsu seal:

- Prevent new activation.
- Terminate active transformations.
- Remove transformation-owned attribute modifiers.
- Disable applicable passive benefits.
- Cancel maintained abilities.
- Remove persistent summons where required.
- Terminate sustained relic manifestations.
- Clear incompatible active casting states.
- Preserve learned abilities and mastery.
- Preserve legitimate item ownership.

Apply the same authorization checks to:

- Spellbook casting.

[T11-P0617]
- Relic casting.
- Alternate casting.
- Passive activation.
- Transformation activation.
- Wandenreich Medallion casting.
- Equipment-triggered abilities.
- Existing automatic ability triggers.

Do not delete stored Bankai from Wandenreich Medallions.

Temporarily prevent their activation if their authorization is affected by the Mugetsu seal.

Independent Hollow abilities retain the access rules defined in the main specification.

Ordinary Minecraft equipment and nonmagical functionality remain unaffected.

52. Explicit Restoration Matrix
Use the following availability states throughout Fullbring progression.

                                     After
               System                                     After Recovery           After Mantle
                                   Mugetsu
   Zanpakutō functionality       Sealed            Sealed                          Restored
   Shikai                        Sealed            Sealed                          Restored
   Bankai                        Sealed            Sealed                          Restored
   Hollowfication                Sealed            Sealed                          Restored
   Ordinary Soul Reaper spells Sealed              Restored                        Restored
   Quincy abilities              Sealed            Restored                        Restored
   Unrelated magical disciplines Sealed            Restored                        Restored
   Previously authorized relic                     Restored, except Zanpakutō
                                 Sealed                                            Restored
   abilities                                       releases
   Ability mastery               Preserved         Preserved                       Preserved
   Dangai / Mugetsu              Sealed            Sealed                          Restored once per life

Restore only abilities that the player legitimately possesses.

Restoration removes Mugetsu-owned seals, not unrelated restrictions.

Restoration does not automatically activate transformations, refill charges or reset cooldowns.

53. Progression Dependency Audit

[T11-P0618]
Before implementing the questline, enumerate every existing foundational Soul Reaper ability.

Explicitly assign:

- Acquisition chapter.
- Equipment requirement.
- Mastery objective.
- Mastery thresholds.
- Compatibility with Shikai.
- Compatibility with Bankai.
- Compatibility with Hollowfication.
- Availability during Fullbring recovery.

Ensure that enough foundational Soul Reaper abilities are available before the Inner World
mastery requirements become active.

Flash Step is counted separately from the two required foundational abilities for the Shikai trial.

For Bankai acquisition, Flash Step and Getsuga Tenshō may count toward the three required
Soul Reaper abilities at M3.

Prevent circular progression dependencies.

Do not require mastery of an ability that is unlocked by the same quest.

54. Existing Player Migration
Audit existing Soul Reaper player data and relic items.

Players who legitimately possess Shikai or Bankai before the overhaul must retain their
corresponding unlocks and mastery.

Associate existing compatible Zanpakutō items with the new relic architecture.

Do not require established Soul Reaper players to repeat Asauchi progression solely because
the implementation changed.

Players who have already completed Mugetsu must retain their appropriate spiritual recovery
state.

Players who have completed Fullbring must retain:

- Original Zanpakutō.
- Original Shikai.
- Original Bankai.

[T11-P0619]
- Previously unlocked Hollowfication.
- Bringer Light.
- Crescent Fang.
- Fullbring Mantle.
- Cross Fang.
- Existing mastery.

Do not grant abilities that were not legitimately acquired.

Make migration idempotent.

55. Encounter Configuration
Define all new quest encounters through configurable encounter definitions.

Each definition must specify:

- NPC identity.
- Maximum health.
- Movement behavior.
- Available abilities.
- Ability cooldowns.
- Encounter phases.
- Phase transition conditions.
- Arena boundaries.
- Retry behavior.
- Completion conditions.
- Reward transaction.
- Cleanup behavior.

Audit existing encounter balancing before assigning final numerical values.

Do not leave new trials as empty placeholder encounters.

Reuse compatible existing trial infrastructure.

Report the final encounter statistics and balancing decisions after implementation.

> Manual acceptance/report section relocated to `manual/11-soul-reaper.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

57. Final Implementation Directive
The original 47-section specification and this supplement form one implementation contract.

Where this supplement explicitly resolves an ambiguity, follow the supplement, except where Amendment T11-AM01 explicitly supersedes it.

Do not redesign unrelated disciplines.

Do not introduce Fullbring Zanpakutō variants.

Do not introduce Fullbring-enhanced Shikai or Bankai.

Do not introduce permanent Fullbring bonuses to Soul Reaper.

Do not extend the Soul Reaper questline beyond Complete Spiritual Restoration.

Prioritize functional progression, reliable relic authorization, persistent spiritual seals, high-
quality procedural rendering and multiplayer correctness.

Compile and test the implementation before reporting completion.

---

## T11-AM01 — Dangai / Mugetsu awakening amendment

### Authority and acquisition
Retain the existing Mugetsu registry ID, mastery, Final Getsuga Tenshō Trial and prerequisites (Bankai M5, Getsuga Tenshō M5, Hollowfication M4). One awakening, two stages; no new obtainable sword or independent mastery. This amendment governs all conflicting source units, particularly T11-P0576–0578, P0585–0589, P0592–0595, P0614–0617 and P0618–0620. Preserve all unrelated requirements. Cross-reference Matrix, Fullbring, transformation and VFX standards; implement production assets during Phase 11.

### T11-AM01-R0001 — Activation and combat
Require living authorized owner holding original Tensa Zangetsu in main hand, learned awakening, valid compatibility and no blocking seal. First cast activates Dangai, replacing Bankai modifiers rather than stacking them. Preserve independent abilities and ordinary compatible casting. No unauthorized Hollowfication stacking. Use existing pre-restoration activation cost where applicable; restored awakening has no additional cost, upkeep or conventional cooldown. No new resource.

| Mastery | Dangai duration | Soul Reaper damage bonus | Final release multiplier |
|---|---:|---:|---:|
| M1 | 90s | +75% | 1.0× |
| M2 | 100s | +80% | 1.1× |
| M3 | 110s | +85% | 1.2× |
| M4 | 120s | +90% | 1.3× |
| M5 | 135s | +100% | 1.5× |

All ranks: melee +100%, movement +50%, resistance +40%, eligible geometry +50%, startup −30%. These are total Dangai modifiers, not additive Bankai bonuses. Final release uses existing base damage times its mastery multiplier, without double-applying Dangai damage. Preserve existing final attack range/collision and destruction rules. Shared mastery credits meaningful combat and release under existing deduplication rules; no idle timeout farming. Dangai Getsuga retains crescent identity with dark layered currents; Flash Step retains collision and charges with dark pose-matched afterimages; melee uses animation-aligned spiritual trails without extra damage events.

### T11-AM01-R0002 — Release lifecycle
Server states: unavailable, available, activation, Dangai active, Mugetsu transformation, release committed, dissipation, life consumed, recovery required. Manual recast or duration zero initiates identical final transformation and attack. Snapshot authorized aim at commitment. One release transaction per activation; deduplicate timeout/input races, network retries and reconnects. Empty valid release counts. Warnings at 10s (pressure), 5s (sword currents), 3s (HUD/audio), 0s release. No second activation cost. Initial successful release alone commits original sacrifice and seal reconciliation. No sacrifice on activation or interruption.

### T11-AM01-R0003 — Restoration and persistence
Complete Spiritual Restoration (Mantle Trial) permanently restores the same awakening and mastery, once per Minecraft life. Consume availability at successful Dangai activation. Manual and automatic releases remain authorized within that activation. No repeated power loss, sealing, health sacrifice, item loss, mastery reset, negative effects or Fullbring loop. Death followed by respawn resets availability; logout, restart, dimension transfer, loadout and item changes never do. Persist stage, remaining duration, life consumption and release transaction; pause offline, resume valid state, never duplicate committed damage. Unequipping required sword cancels without release and retains consumed life; death cancels without release; invalid destination cancels safely. Initial interrupted activation remains retryable until successful narrative release. Restore availability once at restoration/migration, never repeatedly through quest callbacks. Preserve legitimate existing progression, seals, mastery and item components; no unrelated seals removed.

### T11-AM01-R0004 — Dangai production assets
Preserve original player skin/head, standard/slim body, equipment and hitbox. No hair customization. Actual black Shihakusho torso front/rear, shoulders, waist, independent lower robe and torn rear fabric sections; animate idle, walking, sprint, jump, fall, melee, Flash Step and transitions. Dedicated tapered dark Tensa mesh with distinct blade surfaces, tip, guard, wrapped handle, pommel and chain connection; 128/256 atlas with physical metal/fabric and separate emission masks. Visual override only, preserve underlying item. Articulated 10–18 open chain links following weapon arm and sword, physical E0 metal with selected emissive currents. First/third person attachment and interpolation. Restrained near-black wisps, silver currents, peripheral ribbons, movement deformation, not generic spherical aura. Activation 30–40 ticks: pressure, fabric assembly, sword morph, chain wrap, stabilization.

### T11-AM01-R0005 — Mugetsu transformation assets
Temporary lower-face coverings (3–5 overlapping sections), layered torso wraps with 128/256 atlas, 4–6 flowing lower-body ribbons, 4–8 head-associated supernatural ribbons (0.7–1.4 blocks, 16–32 longitudinal subdivisions), irregular arm shells (24–32 circumferential × 12–18 longitudinal, wrist/hand transitions), detached wisps and silver currents. Preserve head/skin and hitbox; no hair edits. Sword dissolves visually and is concealed, never deleted or duplicated. Same manual/automatic animation: 0–10t pressure; 10–25t sword absorption; 25–40t head ribbons; 40–55t coverings; 55–70t arm shells; 70–80t actual release pose/motion and damage commitment. Dissipation 20–30t, remove owned visuals/modifiers, restore normal sword presentation and appropriate Bankai state where authorized. No post-restoration weakness.

### T11-AM01-R0006 — Final Getsuga Tenshō production VFX
Audit actual Divergent Fist source and reuse verified attachment, shader, parallax, dark/emissive and animation infrastructure. Signature thick curved 3D sweeping geometry with irregular boundaries, varying cross-section, tapered trailing regions, multiple independent shells (48–96 longitudinal × 20–40 cross-section close LOD), structural ribbons (20–40 longitudinal), detached wisps and pressure rings. Five independent contributions: nonadditive dark foundation, animated internal patterns, structural gray/silver currents, narrow emissive boundaries, irregular peripheral material. Palette #030307, #0C0C14, #1C1C29, #555563, #B1B1C2, #E5E5F0. View-dependent apparent depth with independent offsets, scale, rotation and movement; parallax is not physical volumetric simulation. E2–E3 currents, brief E4 peak only if supported; preserve dark silhouette. Actual supported bloom/lighting only, fallback fullbright controlled glow; no temporary light blocks/chunk rebuilds. Optional localized screen distortion only with verified support and accessibility controls. Concentration, emergence, release, travel/expansion, impact, separation and dissipation synchronized to one gameplay event. No billboard, generic particle cloud or enlarged flat Getsuga. Cache topology, bounded transparency, LOD/culling, client reconstruction from authoritative parameters, cleanup on interruption/reload/transfer.

### T11-AM01-R0007 — Matrix and migration
One awakening entry, contextual Activate Dangai / Release Mugetsu / Final Getsuga Tenshō / Unavailable until next life / Restoration required. Forms shows active stage, HUD duration/mastery/countdown/life availability; no conventional restored cooldown. Codex shows acquisition, sword requirement, both stages, first sacrifice and restored repeat use; Archive records Dangai, Mugetsu, Final Getsuga Tenshō and restoration. Preserve original Shikai/Bankai profiles and independent Quincy/Fullbring/Hollow progression. No additional narrative chapter. Audit actual source IDs, flags and item data; idempotent migration for unused, recovery and restored players; report ambiguous cases.

### T11-AM01-R0008 — Acceptance and delivery
Verify acquisition, equipment, modifiers at every mastery, manual/automatic identical output, one release, first sacrifice even on miss, no sacrifice on interrupted first use, recovery trials, restored use, no second activation same life, death reset, persistence/restart/transfer, invalid equipment, simultaneous timeout/recast, duplicate packets, no item loss/duplication, migration and unrelated regression. Inspect actual first/third-person standard/slim models, sword, chain, fabric, coverings, ribbons, arm shells, absorption, parallax, dark/emissive separation, animation and release lifecycle against actual Divergent Fist. Creative-only previews/tests for stages, mastery, timeout, recovery, restored state, life availability and material layers without modifying legitimate survival progression. Track atomic requirements and superseded IDs in existing manifests; expand these grouped IDs as needed. Internal checkpoints: audit, state machine, gameplay, restoration/persistence, Dangai assets, Mugetsu assets, final VFX, Matrix, verification, fresh playable JAR. Record actual source/asset paths, tests, limitations and manual guide. Do not claim visual verification without rendered evidence. No routine approval between checkpoints; follow AGENTS.md review gate.
