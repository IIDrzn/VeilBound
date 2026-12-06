# Tab 07 — Lightning — manual acceptance reference

Original acceptance/reporting text retained for user testing and targeted developer checks. AGENTS.md supersedes workflow/reporting burdens, not functional or visual criteria.

[T07-P0414]
27. Testing Requirements
    27.1 Electrical Charge Removal
Verify:

- Old Electrical Charge requirements are removed.
- Old HUD elements are removed.
- Old action bar messages are removed.
- Old generation and decay handlers are removed.
- Lightning abilities remain functional.
- Unrelated disciplines remain unchanged.

    27.2 Thunder Stone Tests
Verify:

- Overworld-only generation.
- Mountain biome restrictions.
- Correct ore drops.

[T07-P0415]
- Correct tool requirements.
- Fortune compatibility.
- Silk Touch compatibility.
- No generation in unrelated biomes.

    27.3 Static Charge Tests
Verify:

- Correct passive acquisition.
- One charge per ordinary successful cast.
- Two charges per awakened successful cast.
- Correct five-charge discharge.
- Correct enhanced variant selection.
- No charge generation from failed casts.
- No recursive charge generation.
- No duplicate projectile charge generation.
- No charge generation from individual chained targets.
- Lightning Cloak retains completed charges.
- Charge overflow is handled correctly.
- Charge persistence functions correctly.

    27.4 Lightning Fist Tests
Verify:

- Correct crafting recipe.
- Correct acquisition requirements.
- One charge per landed M1.
- Correct fifth-charge lightning strike.
- Correct local counter before passive acquisition.
- Shared counter after passive acquisition.
- Correct melee mastery.
- No duplicate mastery.
- No recursive charge generation.
- One charge per M1 during Thunder Ascension.

    27.5 Ability Variant Tests
Test all supported abilities in:

- Normal state.
- Static Charge-enhanced state.

[T07-P0416]
- Thunder Ascension state.
- Combined enhanced and awakened state.

Verify:

- Correct gameplay size.
- Correct damage.
- Correct projectile count.
- Correct chaining distance.
- Correct startup duration.
- Correct Shock application.
- Shared cooldowns.
- Shared mastery.
- Single resource consumption.
- Correct visual variant selection.

    27.6 Progression Tests
Verify:

- Lightning Bolt acquisition.
- Chain Lightning acquisition.
- Lightning Fist acquisition.
- Lightning Cloak automatic unlock.
- Chidori acquisition.
- Thunder Summit eligibility.
- Kirin reward.
- Raigo automatic unlock.
- Thunder Ascension automatic unlock.
- Removal of obsolete recipes.
- Preservation of existing player progression.

    27.7 Visual Tests
Verify:

- Procedural electrical geometry.
- Electrical branch animation.
- Layered internal materials.
- Lightning Fist limb attachment.
- Chidori hand attachment.
- Thunder Ascension body attachment.
- Wrist-ring animation.
- Movement-dependent trails.

[T07-P0417]
- Static Charge intensity changes.
- First-person rendering.
- Third-person rendering.
- Standard and slim player models.
- Multiple simultaneous Lightning users.
- Reduced graphics settings.
- Transformation cleanup.

    27.8 Environmental Tests
Verify:

- Magical lightning does not generate Storm Shards.
- Magical lightning does not create uncontrolled fires.
- Magical lightning does not cause unintended mob conversions.
- Existing protection rules remain functional.
- Natural lightning mechanics remain unchanged.
