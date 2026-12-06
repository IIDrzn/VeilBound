# Tab 12 — Fullbring — manual acceptance reference

Original acceptance/reporting text retained for user testing and targeted developer checks. AGENTS.md supersedes workflow/reporting burdens, not functional or visual criteria.

[T12-P0632]
13. Testing Requirements
    Progression Testing
Verify:

- First successful Mugetsu release still grants the Lost Badge exactly once; subsequent restored releases never grant another badge or repeat sealing.
- Existing spell sealing remains functional.
- Recovery Trial restores sealed spells.
- Recovery Trial unlocks Bringer Light.
- Blade Trial becomes available immediately after Recovery Trial completion.
- Blade Trial unlocks Crescent Fang and Fullbring Mantle.
- Mantle Trial requires Fullbring Mantle activation.
- Mantle Trial unlocks Cross Fang and restores the revised awakening without resetting mastery.
- After restoration, one Dangai activation per life; manual or automatic Mugetsu release has no further sacrifice. Death and respawn reset availability, not logout, restart or dimension transfer.
- No remaining progression path requires Badge Guard or the Guard Trial.

    Removal Testing
Verify:

- Badge Guard cannot be learned.
- Badge Guard cannot be equipped.
- Badge Guard cannot be cast.
- Badge Guard cannot be granted through Unlock All.
- Guard Trial cannot be initiated.
- Crescent Fang no longer references Badge Guard.
- Obsolete Badge Guard packets are handled safely.

    Migration Testing
Test existing player data representing every previous Fullbring progression stage.

Verify:

- Retained abilities remain unlocked.
- Existing mastery remains unchanged.
- Existing trial completion remains valid.
- Obsolete spell selections are safely removed.
- Repeated migration does not duplicate rewards.
- Unrelated disciplines remain unchanged.

[T12-P0633]
   Regression Testing
Verify that Bringer Light, Crescent Fang, Fullbring Mantle and Cross Fang retain their existing:

- Damage.
- Movement.
- Energy costs.
- Cooldowns.
- Mastery objectives.
- Rendering.
- Animations.
- Multiplayer synchronization.
- Transformation interactions.
