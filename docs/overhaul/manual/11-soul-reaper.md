# Tab 11 — Soul Reaper — manual acceptance reference

Original acceptance/reporting text retained for user testing and targeted developer checks. AGENTS.md supersedes workflow/reporting burdens, not functional or visual criteria.

[T11-P0607]
44. Acceptance Tests — Soul Reaper
Progression
Verify:

- Crafting an Asauchi begins the questline.
- Equipping the Asauchi binds progression correctly.
- Losing the Asauchi does not reset progression.
- Spiritual Awakening validates both combat objectives.
- The Substitute Soul Reaper unlocks Flash Step and meditation.
- Shift + Right-click activates meditation when eligible.
- Meditation validates mastery requirements.
- Inner World encounters remain player-specific.
- Players return safely from Inner World encounters.
- The Shikai trial unlocks original Shikai and Getsuga Tenshō.
- The Bankai trial validates all mastery requirements.
- Bankai unlocks original Tensa Zangetsu.
- Hollow convergence validates Bankai, Cero and Hierro mastery.
- The Inner Hollow Trial unlocks Hollowfication.
- Hollowfication remains compatible with original Shikai and Bankai.
- The Final Getsuga Tenshō Trial unlocks Mugetsu.
- Unlocking Mugetsu does not immediately seal powers.
- Successfully completing Mugetsu applies the intended spiritual seals.
- Mugetsu preserves learned abilities and mastery.
- Sealed abilities cannot be activated through alternate authorization paths.

45. Acceptance Tests — Fullbring and
Restoration
Verify:

[T11-P0608]
- Mugetsu unlocks Lost Badge progression.
- The Recovery Trial unlocks Bringer Light.
- The Recovery Trial restores ordinary sealed spells.
- The Recovery Trial does not restore Zanpakutō.
- The Recovery Trial does not restore Shikai.
- The Recovery Trial does not restore Bankai.
- The Recovery Trial does not restore Hollowfication.
- The Blade Trial becomes available immediately after recovery.
- Badge Guard is not required.
- The Blade Trial unlocks Crescent Fang and Fullbring Mantle.
- The Mantle Trial validates active Fullbring Mantle.
- The Mantle Trial unlocks Cross Fang.
- The Mantle Trial restores original Zanpakutō access.
- The Mantle Trial restores original Shikai.
- The Mantle Trial restores original Bankai.
- The Mantle Trial restores previously unlocked Hollowfication.
- All four Fullbring abilities remain independently usable.
- Existing mastery is preserved.
- No duplicate quest rewards are granted.
- No additional narrative chapter becomes available.

Restoration Regression Tests
Compare the player's Soul Reaper state before Mugetsu and after Fullbring restoration using
identical mastery, equipment and active transformation conditions.

Verify that the following remain identical:

- Zanpakutō model.
- Shikai model.
- Bankai model.
- Bankai clothing.
- Getsuga Tenshō damage.
- Getsuga Tenshō geometry.
- Flash Step distance.
- Flash Step charges.
- Bankai movement bonus.
- Zanpakutō melee damage.
- Transformation duration.
- Energy consumption.
- Cooldowns.
- Hollowfication functionality.

[T11-P0609]
Any differences must come from legitimate independent mastery progression or equipment
changes, not from Fullbring completion.

---

[T11-P0619]
56. Additional Acceptance Tests
Verify:

- Relic progression belongs to the player.

[T11-P0620]
- Relic ownership cannot transfer another player's progression.
- Replacement Asauchi restores legitimate weapon access.
- Replacement Asauchi cannot bypass Mugetsu seals.
- Weapon manifestations do not duplicate items.
- Relic replacement does not reset cooldowns.
- Meditation does not conflict with ordinary casting.
- Mugetsu activation does not immediately initiate power loss.
- Successful Mugetsu release initiates power loss even if the attack misses.
- Interrupted Mugetsu manifestation does not initiate power loss.
- Active sealed transformations are terminated correctly.
- Sealed passive abilities cannot remain functional.
- Sealed relic abilities cannot bypass authorization.
- Stored stolen Bankai remain intact.
- Fullbring Recovery restores ordinary spellcasting.
- Fullbring Recovery does not restore Zanpakutō releases.
- Mantle Trial restores original weapon functionality.
- Fullbring completion introduces no permanent Soul Reaper bonuses.
- Mugetsu cannot initiate a second narrative sacrifice.
- Restored Dangai / Mugetsu can activate once per life and automatically releases on timeout.
- Existing player progression migrates correctly.
- Every quest prerequisite is obtainable before it becomes mandatory.
