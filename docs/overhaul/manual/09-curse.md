# Tab 09 — Curse — manual acceptance reference

Original acceptance/reporting text retained for user testing and targeted developer checks. AGENTS.md supersedes workflow/reporting burdens, not functional or visual criteria.

[T09-P0509]
28. Testing Requirements

[T09-P0510]
28.1 Removed Ability Tests
Verify:

- Enlightenment cannot be crafted or selected.
- Shrine Manifestation cannot be crafted or selected.
- Black Flash cannot be manually activated.
- Removed abilities do not appear in the Technique Path.
- Removed abilities do not return through Unlock All.
- Shared rendering components remain functional.
- Steal remains functional outside Curse.

28.2 Cursed Energy Tests
Verify:

- Correct acquisition recipe.
- Passive unlock behavior.
- No active spell slot requirement.
- No constant melee damage bonus.
- Correct discipline access.
- Correct mastery thresholds.
- Correct probability at every mastery.
- Correct M5 completion behavior.
- Persistent successful Black Flash counts.

28.3 Black Flash Tests
Verify:

- One probability roll per qualifying melee attack.
- No roll on missed attacks.
- No duplicate rolls.
- No recursive Black Flash activation.
- No independent roll from Divergent Fist's delayed impact.
- Correct mastery advancement.
- Correct damage behavior.
- Correct visual and sound synchronization.

Use deterministic test seeds or controlled probability overrides during automated testing.

Do not require developers to perform thousands of ordinary melee attacks to validate the
system.

[T09-P0511]
28.4 Ordinary Progression Tests
Verify:

- Divergent Fist recipe.
- Boogie Woogie recipe.
- Reverse Cursed Technique prerequisites.
- Infinity prerequisites.
- Blue recipe and prerequisite.
- Red automatic acquisition.
- Hollow Purple recipe and prerequisites.
- Passive mastery exclusion.
- Steal classification exclusion.

28.5 Hollow Purple Tests
Verify:

- Correct formation animation.
- Blue and Red convergence.
- Forward projectile release.
- Correct aim resolution.
- Correct projectile movement.
- Server-authoritative collision.
- Existing damage behavior.
- Existing destruction rules.
- Correct impact geometry.
- Correct multiplayer synchronization.
- Projectile cleanup.
- No duplicate mastery events.

28.6 Shrine Progression Tests
Verify:

- Cleave unlocks at 6,000 eligible ticks.
- Dismantle unlocks at 144,000 eligible ticks.
- Fuga unlocks at 720,000 eligible ticks.
- Exposure persists through logout.
- Offline time does not advance exposure.
- Curse removal resets exposure.
- Curse removal removes ordinary Shrine access.
- Shrine mastery remains unchanged.

[T09-P0512]
- Reacquisition restores previous mastery.
- Unrelated Curse progression remains unchanged.

28.7 Administrative Tests
Verify:

- Unlock All grants every retained Curse technique.
- Administrative Shrine access persists after curse removal.
- Removed abilities remain unavailable.
- Administrative resets behave correctly.
- Administrative unlocks do not artificially advance exposure.
- Administrative unlocks do not affect unrelated players.

28.8 Visual Regression Tests
Verify:

- Divergent Fist remains visually unchanged or improved.
- Black Flash retains its distinctive impact.
- Infinity interception geometry remains functional.
- Blue displays inward spatial behavior.
- Red displays outward spatial behavior.
- Hollow Purple uses a recognizable spherical projectile.
- First-person rendering remains functional.
- Third-person rendering remains functional.
- Multiple simultaneous Curse users render correctly.
- Shared materials do not regress unrelated disciplines.
