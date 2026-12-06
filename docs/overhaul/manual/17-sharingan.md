# Tab 17 — Sharingan — manual acceptance reference

Original acceptance/reporting text retained for user testing and targeted developer checks. AGENTS.md supersedes workflow/reporting burdens, not functional or visual criteria.

[T17-P0882]
37. Acceptance Tests
Sharingan Progression
Verify:

- Rogue Ninja uses the dedicated humanoid model.
- Existing natural spawn rarity is preserved.
- Rogue Ninja drops one Uchiha Eye.
- Implantation grants only Intangibility.
- Intangibility M2 unlocks Phase Drop.
- Phase Drop M2 unlocks Kamui.
- Kamui mastery uses qualifying time inside Kamui.
- Rift Pin is not required.

Encounter Progression
Verify:

- Kamui M2 triggers Encounter I.
- Unsuitable spawn locations queue encounters.
- Encounter I unlocks Stage I.
- Encounter I failure resets Kamui to M1.
- Susanoo M2 triggers Encounter II.
- Encounter II unlocks Stage II.
- Encounter II failure resets Susanoo to M1.
- Susanoo M3 triggers Encounter III.
- Encounter III unlocks Stage III.
- Encounter III failure resets Susanoo to M2.
- Duplicate encounters cannot spawn.
- Duplicate rewards cannot be granted.
- Logout and dimension changes cannot bypass progression.

Evolution Tests
Verify:

[T17-P0883]
- Stage I contains only the defensive rib cage.
- Stage II contains the rib cage and one arm.
- Stage III contains the complete skeletal upper body.
- Stage IV contains spiritual tissue, armor, sword and shield.
- Stage V contains the complete armored avatar and wings.
- M4 cannot bypass Stage III acquisition.
- M5 cannot bypass previous evolution requirements.
- All stages share one mastery track.
- All stages share one cooldown system.

Casting Controls
Verify:

- Initial Shift Cast activates Stage I.
- Subsequent Shift Cast advances one unlocked stage.
- Locked stages cannot be selected.
- Normal recasting deactivates Susanoo.
- Evolution does not refresh duration.
- Evolution does not restore energy.
- Evolution does not reset cooldowns.
- Evolution does not refill defensive capacity.

Combat and Flight
Verify:

- Stage I earns mastery through blocks.
- Subsequent stages earn mastery through qualifying attacks.
- Multiple avatar components do not duplicate damage.
- Cosmetic trails do not independently damage targets.
- Stage IV and V shield protection is directional.
- Stage V flight functions correctly.
- Susanoo-granted flight is removed correctly.
- Unrelated flight remains functional.

Rendering
Verify:

- All five evolution silhouettes are visually distinct.
- Components assemble continuously during evolution.
- Skeletal joints animate independently.

[T17-P0884]
- Armor follows the underlying skeleton.
- Sword and shield follow animated hands and arms.
- Perfect Susanoo legs animate during movement.
- Wings respond to flight.
- Materials retain visible depth and geometry.
- NPC color profiles function.
- Multiple simultaneous manifestations remain performant.

Migration
Verify:

- Existing Sharingan unlocks remain available.
- Existing mastery is preserved.
- Existing Susanoo players retain Stage II access.
- Existing Kamui storage remains accessible.
- Migration does not duplicate rewards.
- Repeated migration does not reset progression.
