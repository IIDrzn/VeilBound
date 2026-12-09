# Balance overhaul — implementation and verification ledger

Source continuation: December 9, 2026. Branch: balance-overhaul. Design standard: [BALANCE_PHILOSOPHY.md](BALANCE_PHILOSOPHY.md).

## Committed in this pass
- Wind: Air Vortex, Tornado, Tri Tornado, Mega Tornado, Atmospheric Collapse and its aftermath share per-target activation budgets. Tempest secondary push-only waves remain non-damaging.
- Bala: constructor power/lifetime ordering corrected; computed profile-adjusted damage, shared volley budget, fixed 12-tick base lifetime (before accessory modifiers), base projectile speed 2 blocks/tick. Original ordinary projectile was 6 raw HP, 12 ticks; evolved lifetime had incorrectly depended on computed damage.
- Cero family: multiply raw damage before the common PvP calculation; existing local PvP caps remain additional constraints.
- Matrix: explicit primary delivery and combat role for all 107 non-class Combat/Ultimate registry entries (includes retired/hidden entries); filter buttons combine with school, search and favorites. OTHER indicates an exceptional or not separately classified technique. Primary tags are editorial design decisions and can be refined.
- Conventional form timing: Super Saiyan 55s/45s; Hollowfication and Fullbring Mantle 60s/60s; Bankai, Vollstandig, Sudo Vasto Lorde, Thunder Ascension, Gravity Sovereign 75s/120s; Legendary Super Saiyan, Ultra Instinct, Rose 75s/240s (M1 duration/recovery). Mastery increases duration 5% per step and reduces recovery 2.5% per step. Accessories/vows may alter final values. Client estimates and tooltip use shared table; server sends recovery clocks for form end. Both Fire awakening IDs receive the same end-of-form recovery.
- Special/configured timings retained: Heian, Infernal, Jet Stream, Tide, Susanoo, Gum gears, appendages, Dangai and rebirth. Their remaining recovery persistence and timer paths need audit.

## Morning acceptance tests (all NOT TESTED)
1. Build with gradlew compileJava, then build; report exact compiler errors.
2. Open existing backup world and verify learned techniques, presets and mastery.
3. Combat: cycle Type and Role, combine with school/search, ensure Forms/Utility unaffected; check empty result and selected technique.
4. Wind: measure total HP per victim in PvP for one vortex, each tornado type and primary+aftermath collapse; compare PvE separately.
5. Bala: compare ordinary and evolved spread, range, raw damage and total PvP damage; no more than C-tier activation ceiling.
6. Cero: test charged, alternate and evolved paths; verify displayed hitbox and local caps.
7. Form timings: compare server clock and client duration at M1/M5 for all 11 conventional forms; check accessory/vow differences and early dismissal.
8. Infernal: dismiss and try both IDs; verify shared recovery clock.
9. Verify old forms' special mechanics, death/relog/dimension transitions, no stuck modifiers.
10. Check other multi-hit paths and compound damage effects for missing budget integration.

## Outstanding
No compile or runtime evidence. Full PvP coverage (periodic fields, summons, other projectiles/custom damage), combo scaling, special form timings/persistence, config migration, complete damage and geometry audit, radar stage/mode selection and visual verification remain open. Do not merge to main until build and critical tests pass.

## Follow-up: persisted recovery and Divine Rift
- FormRecovery stores recovery by stable ID in PlayerPersisted using the overworld clock. Managed forms: 11 conventional timing profiles, both Infernal IDs, Jet Stream and Tide. Activation reservation uses actual configured/extended duration as fallback; end hooks replace it with recovery; logout and death paths preserve it. Existing cooldown reset items/admin reset intentionally clear ordinary saved recovery. Heian remains separate. Special stage/resource forms are not migrated.
- Divine Rift pulses use one PvPBalance.Cast per rift; existing overall raw allocation and per-event caps remain.
- Ki Blast delivery corrected to beam (instant ray handler).
- Additional acceptance: relog/die/dimension change while active and cooling; save/restart during active form; test Fire alternate IDs, cooldown reset consumable and no-cooldown creative mode; verify Divine Rift per-victim total; check UI cooldown clocks. All NOT TESTED.
