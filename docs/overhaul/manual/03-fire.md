# Tab 03 — Fire — manual acceptance reference

Original acceptance/reporting text retained for user testing and targeted developer checks. AGENTS.md supersedes workflow/reporting burdens, not functional or visual criteria.

[T03-P0134]
13. Testing Requirements
Test the following before considering the Fire overhaul complete.

Heat
- Generation under every environmental condition.
- Strongest-condition selection.
- Environmental and passive generation stacking.
- Transformation generation replacement.
- Capacity clamping.
- Fractional Heat consumption.
- All mastery discount calculations.
- Sufficient, insufficient and zero Heat casting.
- Multi-projectile resource consumption.
- Failed activation resource handling.
- Logout, death and dimension-change persistence.

Progression
- Every revised crafting recipe.
- Every automatic mastery unlock.
- Passive acquisition requirements.
- Passive mastery thresholds.
- Transformation acquisition.
- Existing player-data migration.
- Veil Codex accuracy.

Ability Variants
Test every Fire ability in all four casting states:

    1. Normal Fire.
    2. Infernal Manifestation.
    3. Black Flame.
    4. Black Infernal Manifestation.

Test each state with sufficient, insufficient and zero Heat.

Verify damage, geometry, status effects, resource consumption, mastery and cooldowns.

[T03-P0135]
Transformations
- Activation and expiration.
- Shared mastery.
- Shared awakening cooldowns.
- Flame type switching while transformed.
- No duration refresh when switching.
- No resource restoration when switching.
- Correct transformation modifiers.
- Correct procedural VFX.
- Multiplayer synchronization.

Flame Avatar
- Structure generation.
- Altar interaction.
- Eligibility validation.
- Boss spawning.
- All three boss phases.
- Ability execution.
- Encounter failure.
- Retry cooldown.
- Permanent Black Flame unlock.
- Duplicate reward prevention.
- Encounter cleanup.

HUD
- Heat synchronization.
- Different screen resolutions.
- Different GUI scales.
- No overlap with ability slots.
- Correct updates after generation and consumption.
