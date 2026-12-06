# Tab 12 — Fullbring — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/12-fullbring.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/12-fullbring.md` to locate feature sections without rereading completed work.

**Applicable production profiles:** `blueprints/12-fullbring.md` (targeted original entity/form/VFX excerpts; read the relevant feature only). Shared renderer/AI details are indexed in `REFERENCE_MAP.md`.

**Manual testing:** `manual/12-fullbring.md` (source acceptance conditions remain binding; user performs in-game checks).

Use Technique Fragment and Veil Matrix terminology without changing stable IDs. Preserve only actual existing internal energy mechanics; do not introduce a universal energy system or HUD.

**T11-AM01 controls:** restored Dangai/Mugetsu once per life; ordinary restored Shikai/Bankai remain unchanged; independent Quincy.

## Approved amendment — T11-AM01

[Tab 11 — Soul Reaper](11-soul-reaper.md) governs the approved two-stage Dangai / Mugetsu awakening. Read its T11-AM01 requirements in full. Only the first successful final release initiates spiritual power loss and Lost Badge progression. Complete Spiritual Restoration permanently restores the same awakening, once per Minecraft life, without further sealing, power loss, additional resource cost, upkeep, negative effects or conventional cooldown. No change to the independent Fullbring ability roster or ordinary restored Shikai/Bankai statistics.

---

[T12-P0621]
   Veilbound — Fullbring Progression
    Cleanup
   1. Objective
Simplify the existing Fullbring progression system by completely removing Badge Guard and its
associated Guard Trial.

Preserve Fullbring's existing identity as a narrative-driven discipline obtained through releasing
Mugetsu, recovering lost powers and completing specialized trials.

This is a progression cleanup, not a discipline overhaul.

Do not introduce:

- New abilities.
- New passives.
- New resources.
- New crafting requirements.
- New mastery gates.
- New transformations.
- New trials.
- Additional combat mechanics.
- Global balance changes.

   2. Badge Guard Removal
Completely remove Badge Guard as an obtainable, selectable and usable ability.

Audit and remove all obsolete Badge Guard references from:

- Ability registration.
- Ability casting handlers.
- Ability selection.
- Crafting recipes.
- Scroll registration.
- Loot tables.

[T12-P0622]
- Progression definitions.
- Mastery tracking.
- Player ability data.
- Administrative unlock commands.
- Networking.
- Client rendering.
- Animation controllers.
- Localization.
- Veil Codex.
- Configuration.
- Trial eligibility.
- Trial rewards.

Preserve shared components that remain necessary for other abilities.

Do not remove general defensive mechanics simply because Badge Guard previously used
them.

   2.1 Guard Trial Removal
Remove the Guard Trial and its associated progression requirements if they remain in the
current source.

Remove:

- Guard Trial activation.
- Guard Trial eligibility checks.
- Guard Trial completion requirements.
- Guard Trial-specific encounter logic.
- Guard Trial rewards.
- Guard Trial progression flags from active progression evaluation.
- Guard Trial references within the Veil Codex.

If the Guard Trial shares an encounter structure or trial framework with other Fullbring trials,
preserve the shared infrastructure.

Do not remove or regenerate existing world structures unnecessarily.

   2.2 Crescent Fang Counterattack Removal
Remove Crescent Fang's Badge Guard counterattack interaction.

Specifically remove:

[T12-P0623]
- Badge Guard-dependent Crescent Fang activation.
- Badge Guard-dependent counterattack windows.
- Badge Guard-specific damage modifiers.
- Badge Guard-specific animation variants.
- Badge Guard-specific cooldown interactions.
- Badge Guard-specific conditional casting behavior.

Preserve Crescent Fang's ordinary functionality.

Do not change its base damage, geometry, energy consumption, cooldown, mastery objectives
or standard casting animation.

   3. Updated Fullbring Progression
Implement the following progression sequence.

           Stage                  Requirement                             Reward

        Initial
             acquisit   First successful Mugetsu release     Lost Badge
             ion

        Recovery                                             Restore sealed spells and
                        Existing Lost Badge requirements
           Trial                                                unlock Bringer Light

                                                             Crescent Fang and Fullbring
        Blade Trial     Recovery Trial completed
                                                                Mantle

        Mantle          Blade Trial completed and
                                                             Cross Fang
          Trial            Fullbring Mantle active

Remove the Guard Trial from the progression sequence entirely.

Do not replace it with another encounter or mastery requirement.

[T12-P0624]
   4. Mugetsu and Lost Badge
Apply the revised Mugetsu interaction from Tab 11, T11-AM01. First cast activates Dangai with original Tensa Zangetsu held; manual recast or timeout releases Mugetsu. Only the initial successful final release triggers the existing sealing and Lost Badge transaction.

The first successful Mugetsu release remains the mandatory ordinary acquisition path for Fullbring.

Preserve:

- Existing Mugetsu prerequisites.
- Revised two-stage Mugetsu functionality (Tab 11, T11-AM01).
- Original spell sealing behavior on the first successful release only.
- Lost Badge acquisition.
- Existing player state transitions.
- Existing recovery conditions.
- Revised Dangai and Mugetsu visual effects from T11-AM01.
- Existing notifications, updated for the revised lifecycle.

Do not allow ordinary Fullbring acquisition to bypass Mugetsu.

Administrative testing commands may continue using their existing bypass behavior.

   5. Recovery Trial
Preserve the existing Recovery Trial.

   Requirements
Maintain all existing Recovery Trial requirements except any obsolete Badge Guard
dependencies.

   Completion Rewards
Upon successful completion:

- Restore ordinary sealed spells per Tab 11; keep Zanpakutō, Shikai, Bankai, Hollowfication and the revised Mugetsu awakening unavailable until Complete Spiritual Restoration.
- Unlock Bringer Light.
- Record Recovery Trial completion.
- Immediately make the Blade Trial available.

[T12-P0625]
Do not require Bringer Light mastery before the Blade Trial unless such a requirement is
explicitly requested later.

Do not introduce an additional trial between Recovery and Blade.

   Preservation
Preserve the existing encounter mechanics, enemies, difficulty, cosmetics, animations and
reward handling.

   6. Blade Trial
   Updated Eligibility
The Blade Trial becomes available immediately after successful completion of the Recovery
Trial.

Remove any requirement involving:

- Badge Guard acquisition.
- Badge Guard mastery.
- Guard Trial completion.
- Successful Badge Guard blocks.
- Badge Guard counterattacks.

Preserve unrelated existing encounter activation conditions.

   Completion Rewards
Successfully completing the Blade Trial unlocks:

- Crescent Fang.
- Fullbring Mantle.

Preserve existing reward handling and mastery initialization.

Do not award duplicate rewards to players who have already completed the Blade Trial.

   Preservation

[T12-P0626]
Do not redesign the Blade Trial.

Preserve its existing:

- Encounter mechanics.
- Enemies.
- Difficulty.
- Visual effects.
- Arena.
- Completion conditions.
- Retry behavior.
- Ownership rules.

   7. Mantle Trial
Preserve the existing Mantle Trial.

   Requirements
Require:

- Successful Blade Trial completion.
- Fullbring Mantle unlocked.
- Fullbring Mantle active when initiating the trial.

Preserve any other existing Mantle Trial conditions that are unrelated to Badge Guard.

   Completion Reward
Successfully completing the Mantle Trial unlocks Cross Fang and commits Complete Spiritual Restoration according to Tab 11. Restore original Zanpakutō, Shikai, Bankai, previously unlocked Hollowfication, and the revised Dangai / Mugetsu awakening with existing mastery. Initialize its once-per-life availability exactly once. Do not automatically activate a release or grant duplicate items.

Preserve existing Cross Fang mastery initialization and reward handling.

Do not introduce additional Fullbring Mantle mastery requirements.

Preserve the current behavior governing whether Fullbring Mantle must remain active
throughout the encounter.

[T12-P0627]
   8. Ability Preservation
The remaining Fullbring abilities should not receive gameplay or visual redesigns.

   Bringer Light
Preserve existing:

- Movement mechanics.
- Distance.
- Speed.
- Cooldown.
- Energy consumption.
- Charges.
- Mastery objectives.
- Movement trails.
- Activation and arrival effects.

   Crescent Fang
Preserve existing:

- Base damage.
- Projectile or slash behavior.
- Geometry.
- Collision.
- Cooldown.
- Energy consumption.
- Mastery progression.
- Casting animation.
- Impact effects.

Only remove the Badge Guard counterattack interaction.

   Fullbring Mantle
Preserve existing:

- Transformation appearance.
- Player model attachments.
- Transformation animation.
- Duration.

[T12-P0628]
- Energy consumption.
- Gameplay modifiers.
- Mastery progression.
- Existing ability interactions.
- Deactivation behavior.

Do not introduce new awakened ability variants.

   Cross Fang
Preserve existing:

- Damage.
- Casting mechanics.
- Geometry.
- Collision.
- Energy consumption.
- Cooldown.
- Mastery progression.
- Visual effects.
- Existing Fullbring Mantle interactions.

   9. Rendering and Networking Cleanup
Remove rendering components exclusively associated with Badge Guard.

Remove obsolete Badge Guard:

- Player rendering layers.
- Shield geometry.
- Animation states.
- Material registrations.
- Particle emitters.
- Visual event handlers.
- Client state fields.
- Dedicated synchronization packets.

Before deleting any component, verify whether it is shared by another ability.

Preserve all remaining Fullbring visual effects.

[T12-P0629]
Do not replace existing Fullbring geometry, materials, shaders or animations.

Handle obsolete Badge Guard identifiers safely during data loading and network validation.

Invalid or outdated ability references must not cause crashes.

   10. Veil Codex Integration
Update the Fullbring Technique Path to reflect the simplified progression.

The displayed sequence should be:

   1. Initial successful Mugetsu release (Dangai manual recast or timeout).
   2. Lost Badge.
   3. Recovery Trial.
   4. Bringer Light.
   5. Blade Trial.
   6. Crescent Fang and Fullbring Mantle.
   7. Mantle Trial.
   8. Cross Fang and Complete Spiritual Restoration: Dangai / Mugetsu restored once per life.

Remove:

- Badge Guard entries.
- Guard Trial entries.
- Badge Guard mastery requirements.
- Guard Trial prerequisite connections.
- Crescent Fang counterattack descriptions.
- Obsolete progression hints.

Update Blade Trial eligibility descriptions to reference Recovery Trial completion.

Preserve all unaffected ability descriptions, mastery objectives, recipe information and existing
progression terminology.

Do not redesign the overall Veil Codex interface as part of this cleanup.

   11. Player Data Migration

[T12-P0630]
Implement a backward-compatible migration for existing Fullbring players.

   11.1 Existing Badge Guard Data
If existing player data contains Badge Guard:

- Remove Badge Guard from learned ability selections.
- Remove Badge Guard from equipped spell slots.
- Remove obsolete active Badge Guard states.
- Safely ignore or migrate obsolete mastery data.
- Prevent invalid ability identifiers from reaching casting handlers.

Do not automatically transfer Badge Guard mastery to another ability.

   11.2 Existing Guard Trial Completion
Players who previously completed the Guard Trial must retain all subsequent legitimate
Fullbring progression.

Do not require them to repeat the Recovery Trial, Blade Trial or Mantle Trial solely because the
Guard Trial has been removed.

   11.3 Migration Scenarios
                  Previous progression                           Result after migration

        Mugetsu released, Recovery Trial
                                                         Recovery Trial remains available
          incomplete

        Recovery Trial completed, Guard Trial
                                                         Blade Trial becomes available
           incomplete

        Guard Trial completed, Blade Trial
                                                         Blade Trial remains available
           incomplete

                                                         Crescent Fang and Fullbring Mantle
        Blade Trial completed
                                                            retained

[T12-P0631]
        Mantle Trial completed                        Cross Fang retained; restored awakening migrated once per T11-AM01

        All Fullbring abilities mastered              All retained ability mastery preserved

Preserve legitimate downstream unlocks even if older player data uses a different progression
flag structure.

Do not grant downstream abilities merely because Badge Guard was previously learned.

   11.4 Migration Safety
Migration must be:

- Server-authoritative.
- Backward-compatible.
- Idempotent.
- Safe across repeated logins.
- Safe across server restarts.

Do not reset unrelated player progression.

   12. Administrative Commands
Update existing administrative commands to exclude Badge Guard.

Ensure:

- Unlock All does not grant Badge Guard.
- Ability selection commands cannot select Badge Guard.
- Mastery commands safely reject obsolete Badge Guard identifiers.
- Fullbring progression commands no longer require Guard Trial completion.
- Existing administrative testing behavior remains functional.

Do not introduce new administrative commands unless necessary for migration or debugging.

[T12-P0632]

> Manual acceptance/report section relocated to `manual/12-fullbring.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

   14. Implementation Order
   1. Audit the existing Fullbring progression system.
   2. Identify all Badge Guard references.
   3. Identify all Guard Trial references.
   4. Remove Badge Guard-specific Crescent Fang interactions.
   5. Remove Badge Guard acquisition and activation.
   6. Remove Guard Trial progression dependencies.
   7. Connect Recovery Trial completion directly to Blade Trial eligibility.
   8. Verify existing Blade Trial rewards.
   9. Verify existing Mantle Trial requirements and rewards.
   10.Remove obsolete rendering and networking components.
   11.Update administrative commands.
   12.Implement player data migration.
   13.Update the Veil Codex and verify T11-AM01 restoration integration.
   14.Compile the project.
   15.Perform progression and regression testing.

   15. Final Implementation Directive
Fullbring should remain mechanically and visually identical to its existing implementation, with
the exception of Badge Guard removal, simplified trial progression and the T11-AM01 restoration integration.

[T12-P0634]
Do not treat this task as an opportunity to rebalance, redesign or expand Fullbring.

After implementation, report:

- Removed Badge Guard components.
- Removed Guard Trial components.
- Modified progression requirements.
- Removed Crescent Fang counterattack interactions.
- Player data migration behavior.
- Veil Codex changes.
- Modified source files.
- Compilation results.
- Regression testing results.
- Remaining limitations.

Verify all relevant source references before deleting shared components.

---

## T12-AM01 — Dangai / Mugetsu restoration integration

Primary gameplay and rendering authority: [Tab 11](11-soul-reaper.md), T11-AM01-R0001–R0008. Implement the restoration connection in Phase 12; do not reimplement the awakening or defer its production assets.

- **T12-AM01-R0001:** First successful release alone grants original Lost Badge progression and seals. Activation alone, death or cancellation before release does not. Preserve independent Hollow access and the governing Tab 11 seal rules.
- **T12-AM01-R0002:** Recovery Trial restores ordinary authorized spells only; no early awakening or weapon release restoration. Blade and Mantle Trial prerequisites and all four Fullbring abilities remain unchanged.
- **T12-AM01-R0003:** Mantle Trial commits restoration once, removes only applicable Mugetsu seals, restores the same awakening and mastery, initializes life availability once, preserves other seals and rewards, and updates Matrix/Codex. No additional Fullbring chapter, form or permanent modifier.
- **T12-AM01-R0004:** After restoration, successful Dangai activation consumes that life's availability; recast or expiry commits the same Mugetsu release. No repeated spiritual loss, negative status, additional resource penalty or conventional cooldown. Death/respawn restores availability; reconnect, restart, dimension transfer and repeated quest callbacks do not.
- **T12-AM01-R0005:** Verify migrated restored players, interrupted initial release, recovery and Blade states, Mantle completion, subsequent manual/automatic releases, life reset, persistence and all original Fullbring regressions. Track actual source paths and tests; no unverified completion claims.
