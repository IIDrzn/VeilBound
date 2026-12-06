# Tab 16 — Temporal — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/16-temporal.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/16-temporal.md` to locate feature sections without rereading completed work.

**Applicable production profiles:** `blueprints/16-temporal.md` (targeted original entity/form/VFX excerpts; read the relevant feature only). Shared renderer/AI details are indexed in `REFERENCE_MAP.md`.

**Manual testing:** `manual/16-temporal.md` (source acceptance conditions remain binding; user performs in-game checks).

Use Technique Fragment and Veil Matrix terminology without changing stable IDs. Preserve only actual existing internal energy mechanics; do not introduce a universal energy system or HUD.

**Conflict guard:** preserve existing Temporal VFX as specified in Tab 16; Tab 20 suggestions are reference only until the conflicting scope is resolved. No new gameplay.

---

[T16-P0828]
Veilbound — Temporal Magic Progression
Overhaul
1. Objective
Revise Temporal Magic acquisition requirements to establish a coherent mastery-based
progression path.

Temporal Magic should progress from basic time manipulation to increasingly advanced
temporal acceleration, aging and time suspension.

Preserve all existing ability functionality, visual effects, mastery objectives, casting energy costs,
durations, cooldowns and ability tiers.

Do not introduce new abilities, resources, passives, evolutions or awakenings.

2. Revised Acquisition Table
         Ability                      Crafting recipe                         Requirements

   Time Slow           Clock + Spirit Gem + Packed Ice                 None

                       Clock + Spirit Gem + Bone Meal + Golden
   Accelerate                                                          Time Slow M3
                       Carrot

                       Time Slow Scroll + Wither Gem +                 Time Slow M3, Accelerate
   Accelerated Aging
                       Fermented Spider Eye                            M2

   Time Stop                                                           Time Slow M4, Accelerate
                       Darkness Gem + Clock + Spirit Gem
   Condensed                                                           M4

                       Clock + 2 Darkness Gems + Espada Crest
   The World                                                  Time Stop Condensed M4
                       + Nether Star

Use the listed recipes as the authoritative recipe definitions.

[T16-P0829]
Inspect existing recipes before modifying them. Preserve their crafting arrangement and output
behavior where compatible with the specified ingredients.

3. Time Slow
Acquisition

Craft using:

- Clock.
- Spirit Gem.
- Packed Ice.

No mastery prerequisites.

Implementation

Preserve existing:

- Temporal slowing functionality.
- Targeting.
- Affected area.
- Duration.
- Movement restrictions.
- Energy consumption.
- Cooldown.
- Mastery objective.
- Visual effects.

Time Slow serves as the foundational Temporal Magic ability.

4. Accelerate
Acquisition

Craft using:

- Clock.
- Spirit Gem.
- Bone Meal.
- Golden Carrot.

Require Time Slow M3 before learning.

[T16-P0830]
Preserve all existing acceleration mechanics, visual effects and mastery behavior.

5. Accelerated Aging
Acquisition

Craft using:

- Time Slow Scroll.
- Wither Gem.
- Fermented Spider Eye.

Require:

- Time Slow M3.
- Accelerate M2.

Preserve existing aging functionality, damage behavior, targeting, duration and visual effects.

Do not require Accelerated Aging to be learned before acquiring Time Stop Condensed.

6. Time Stop Condensed
Acquisition

Craft using:

- Darkness Gem.
- Clock.
- Spirit Gem.

Require:

- Time Slow M4.
- Accelerate M4.

Preserve existing time suspension functionality, affected area, duration, energy consumption,
cooldown and VFX.

7. The World
Acquisition

[T16-P0831]
Craft using:

- Clock.
- Two Darkness Gems.
- Espada Crest.
- Nether Star.

Require Time Stop Condensed M4.

The World remains the final Temporal Magic ability.

Preserve its existing functionality and presentation.

Do not convert The World into a transformation or awakening.

8. Server-Side Acquisition Validation
Integrate all revised requirements into the existing ability progression system.

Before learning a Temporal Magic ability:

   1. Validate the requested ability.
   2. Validate the acquisition item.
   3. Validate all required learned abilities.
   4. Validate their current mastery ranks.
   5. Confirm the ability has not already been learned.
   6. Commit the unlock.
   7. Consume the acquisition item.
   8. Synchronize progression.
   9. Update the Veil Codex.

Failed acquisition attempts must not consume scrolls, reset mastery or generate duplicate
unlock notifications.

Use the existing administrative unlock behavior where applicable.

9. Temporal Effect Compatibility
Preserve existing interactions between Temporal Magic abilities.

Audit how overlapping temporal effects are currently applied and removed.

Ensure that:

- Temporary movement modifiers cannot remain permanently active.

[T16-P0832]
- Repeated effects cannot produce unintended indefinite suspension.
- Overlapping effects do not create uncontrolled modifier stacking.
- Expiration of one effect does not incorrectly remove another legitimate effect.
- Accelerate does not unintentionally bypass existing cooldown or mastery restrictions.
- Temporal effects respect existing targeting and protection rules.

Do not redesign legitimate existing interactions unless necessary to correct an identified bug.

10. Ransōtengai Compatibility
Temporal movement restrictions must remain independent of ordinary Slowness.

Ransōtengai must not counteract movement restrictions originating from Temporal Magic,
including while Vollständig is active.

Use source-aware movement restriction handling.

Do not globally cancel movement modifiers or remove underlying status effects.

If Temporal Magic and ordinary Slowness affect the same player simultaneously, Ransōtengai
may counteract only the qualifying ordinary Slowness component.

11. Persistent Effect Cleanup
Audit temporary Temporal Magic state and ensure appropriate cleanup when:

- An effect expires.
- An affected entity dies.
- An affected player disconnects.
- An affected entity changes dimensions.
- A persistent effect becomes invalid.
- The server reloads or restarts.

Preserve legitimate persistent effects according to their existing intended behavior.

Remove only modifiers and restrictions owned by the corresponding expired or invalid temporal
effect.

12. Player Data Migration
Preserve:

[T16-P0833]
- Existing Temporal Magic ability registry IDs.
- Previously learned abilities.
- Existing mastery ranks.
- Accumulated mastery progress.
- Spellbook selections.
- Legitimate persistent player progression.

Players who previously learned an ability must retain it even if they do not meet its revised
acquisition requirements.

Do not retroactively lock learned abilities.

Migration must be server-authoritative, backward-compatible and idempotent.

13. Veil Codex Integration
Update the Temporal Magic Technique Path to reflect the revised acquisition requirements.

Display:

- Crafting recipes.
- Required abilities.
- Required mastery ranks.
- Current mastery progress.
- Missing acquisition requirements.
- Existing mastery objectives.
- Existing ability descriptions.

The progression structure must accurately represent:

- Time Slow → Accelerate.
- Time Slow and Accelerate → Accelerated Aging.
- Time Slow and Accelerate → Time Stop Condensed.
- Time Stop Condensed → The World.

Accelerated Aging is an independent progression branch, not a prerequisite for Time Stop
Condensed.

Remove obsolete acquisition requirements and incorrect discipline stage ordering.

Do not create duplicate ability entries.

> Manual acceptance/report section relocated to `manual/16-temporal.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

15. Final Implementation Directive
Inspect the existing Temporal Magic source code before implementation.

Modify only the systems necessary to implement the revised acquisition path, migration,
compatibility requirements and identified temporal effect bugs.

Do not introduce:

- A Temporal resource meter.
- A new progression currency.
- Additional abilities.
- Passive abilities.
- Transformations.
- Awakenings.
- Unrequested balancing changes.
- Unrequested VFX redesigns.

Compile the project after implementation.

Report:

- Modified source files.
- Existing recipes and any required corrections.
- Updated mastery prerequisites.
- Server-side acquisition validation.
- Temporal effect compatibility changes.
- Ransōtengai compatibility.

[T16-P0835]
- Player-data migration.
- Veil Codex updates.
- Compilation results.
- Completed tests.
- Failed tests.
- Architectural conflicts.
- Remaining limitations.
