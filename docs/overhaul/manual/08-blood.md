# Tab 08 — Blood — manual acceptance reference

Original acceptance/reporting text retained for user testing and targeted developer checks. AGENTS.md supersedes workflow/reporting burdens, not functional or visual criteria.

[T08-P0464]
24. Testing Requirements
24.1 Resource Tests
Verify:

- Correct D–C casting costs.
- Correct B–SS casting costs.
- Insufficient Blood Vitality behavior.
- Failed activation behavior.
- Single resource consumption per activation.
- No additional M1 consumption.
- No duplicate projectile consumption.
- Blood Regeneration M5 exemption.
- Single activation cost for Centipede Evolution.

24.2 Regeneration Tests
Verify:

[T08-P0465]
- Correct passive acquisition.
- Independent mastery progression.
- Effective restoration tracking.
- Hunger consumption.
- Maximum-health behavior.
- Insufficient hunger.
- Interaction with ordinary regeneration.
- Interaction with regeneration potions.
- M4 regeneration strength.
- M5 casting cost exemption.

24.3 Blood Tendrils Tests
Verify:

- Correct acquisition.
- Removal of Water Tentacles prerequisites.
- Independent appendage animation.
- Successful M1 mastery.
- Correct transformation cleanup.
- Preservation of the player's original model.

24.4 Centipede Tests
Verify:

- Centipede Nest eligibility.
- Correct Centipede acquisition.
- Existing appendage count preservation.
- Segmented mesh rendering.
- Independent appendage animation.
- Successful M1 mastery.
- Existing insanity visual behavior.
- No transformation-generated body armor.
- No transformation-generated masks.
- No replacement player textures.
- Preservation of equipped vanilla armor.

24.5 Centipede Evolution Tests

[T08-P0466]
Verify:

- Automatic unlock at Centipede M4.
- Both existing appendage types render simultaneously.
- Existing Centipede appendages remain recognizable.
- Existing Blood Tendrils remain recognizable.
- No additional appendage types are introduced.
- No automatic appendage size increase.
- Both appendage systems follow the player.
- Both systems animate independently.
- Combined M1 animations function correctly.
- One activation cost.
- One cooldown.
- One transformation duration.
- One mastery progression.
- No automatic stacking of transformation bonuses.
- No duplicate damage events.
- No duplicate mastery credit.
- Both appendage systems disappear upon deactivation.
- No player armor is generated.

24.6 Complete Control Tests
Verify:

- Automatic unlock at Centipede M5.
- Centipede insanity visuals are disabled.
- Centipede appendages remain visible.
- Blood Tendrils remain visible.
- Ordinary transformation effects remain visible.
- Unrelated shaders remain functional.
- Existing mechanical insanity behavior is preserved.
- M5 introduces no additional cosmetic transformation.

24.7 Visual Tests
Verify:

- First-person appearance.
- Third-person appearance.
- Animated torso attachment.

[T08-P0467]
- Appendage spline deformation.
- Independent appendage movement.
- Segmented mesh articulation.
- Running and jumping.
- Swimming and sneaking.
- Direction changes.
- Attack animation synchronization.
- Transformation formation.
- Transformation expiration.
- Internal material animation.
- Multiple simultaneous transformed players.
- Reduced graphics settings.
- Standard and slim player models.
- Equipped vanilla armor.
- Compatibility with existing player rendering layers.

24.8 Regression Tests
Verify:

- Unrelated disciplines remain unchanged.
- Existing Blood spells retain their intended functionality.
- Existing player progression is preserved.
- Existing legitimate Centipede unlocks remain valid.
- Existing Centipede Nest encounters remain functional.
- No obsolete armor rendering remains.
- Divergent Fist and shared rendering materials remain functional.
