# Tab 15 — Gravity — manual acceptance reference

Original acceptance/reporting text retained for user testing and targeted developer checks. AGENTS.md supersedes workflow/reporting burdens, not functional or visual criteria.

[T15-P0822]
27. Testing Requirements
Progression Tests
Verify:

- All revised recipes.
- All revised mastery prerequisites.

[T15-P0823]
- Correct discipline stage ordering.
- Removal of Gravity Sovereign's crafting recipe.
- Preservation of existing unlocks and mastery.

Finding Gravity Tests
Verify:

- Correct End void detection.
- One-time event activation.
- Temporary void damage suspension.
- Advancement acquisition.
- Safe Overworld destination resolution.
- Inventory preservation.
- Experience preservation.
- Mastery preservation.
- Persistence through logout and restart.
- Ordinary void behavior after completion.
- Cleanup after interrupted events.

Gravity Shrine Generation Tests
Verify:

- Outer End island generation.
- Correct underside attachment.
- Accessible entrance.
- Sufficient arena space.
- No unsupported floating structures.
- No incompatible structure intersections.
- Correct generation rarity.

Extreme Gravity Tests
Verify:

- Correct localized gravitational acceleration.
- Correct movement penalties.
- Correct jump penalties.
- No modifier stacking.
- Correct trial enemy immunity.
- Correct cleanup when leaving.
- Correct cleanup on death.

[T15-P0824]
- Correct cleanup on disconnect.
- Correct cleanup on dimension change.
- Preservation of unrelated movement modifiers.

Trial Tests
Verify:

- Server-side eligibility validation.
- Correct wave progression.
- Valid enemy spawn locations.
- Trial ownership.
- Multiplayer contribution.
- Failure cleanup.
- Retry behavior.
- Permanent Gravity Sovereign acquisition.
- Duplicate reward prevention.

Environmental Debris Tests
Verify:

- Correct environmental block sampling.
- Correct block textures.
- Correct biome tinting where applicable.
- Resource-pack compatibility.
- Material refresh while moving.
- Continuous orbital animation.
- No terrain removal.
- No item generation.
- No physical collision.
- Correct rendering cleanup.

Awakened Ability Tests
Test every Gravity ability in ordinary and Gravity Sovereign states.

Verify:

- Correct target count.
- Correct gravitational strength.
- Correct affected area.
- Correct movement speed.

[T15-P0825]
- Correct repulsion.
- Correct field tracking.
- Correct attraction.
- Shared cooldowns.
- Shared mastery.
- Single energy consumption.
- Correct visual geometry.
- Multiplayer synchronization.
- Persistent effect cleanup.

Regression Tests
Verify that ordinary Gravity abilities retain their existing functionality and VFX.

Verify that unrelated disciplines, dimension travel, player movement and existing trial systems
remain functional.
