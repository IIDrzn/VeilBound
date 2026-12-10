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

## Further continuation: reaction scaling and staged forms
- Shared Spell.damage(caster, ...) now uses the existing reaction-chain multiplier for PvP after tier limits: 1.00, 0.88, 0.76, 0.64, 0.52, floor 0.50. Native player melee uses the same multiplier even with styles vaulted or Better Combat loaded. Style multiplier and reaction multiplier are not applied twice on the same native route. Other bespoke damage sources still require audit.
- Accelerated Aging marks and lightning volleys use per-activation budgets; lightning's existing distinct-target logic remains intact. No new raw damage values for these attacks.
- Form timing table now includes Blood Tendrils (90s/20s), Water Tentacles (75s/30s), Centipede (90s/120s); same mastery progression (+5% duration, -2.5% recovery per step). Susanoo retains existing shared timer and gains persisted end recovery. Gear Second/Third/Fourth retain their M1 burst windows of 45/35/25s and receive 30/45/90s recovery after returning to base, with mastery growth. Stage advances preserve their original behavior; only entry from base is gated. Gear recovery is saved directly by the gear controller.
- Matrix form inspector allows clicking the profile header to cycle unlocked Susanoo and gear stages or Tide mode previews; preview does not change active form. Default Tide display is liquid, not a live mode indicator. Actual server state sync for Tide/Fire modes remains open. Cooldown inspector reads remaining client clock rather than nominal cooldown.
- Additional tests (NOT TESTED): mix M1/native melee and techniques into the same PvP reaction chain, compare PvE, test Better Combat and styles vaulted; verify Aging and lightning ceilings; compare all new form timing values M1/M5; cycle radar previews without casting; dismiss, expire, relog and die with gears/appendages/Susanoo, confirm recovery and stage transitions. Verify original gear mastery unlocks unchanged.
- Still outstanding: remaining direct custom damage/periodic/summon paths and compound effects, special form timing/config consistency, full damage and size audit, source compilation and runtime/visual verification.

## Continuation: periodic attacks, live profiles and config migration
- Orbit Blue pulses share a PvPBalance.Cast, retained across position updates. Raw pulse values remain 2 HP for players / 5 HP for mobs before shared modifiers. Hamon Overdrive keeps its existing divided punch damage and adds one per-activation budget.
- Dragon Fist and delayed Divergent Fist use the technique damage source rather than the native player attack source; this avoids applying native-melee form and combo corrections a second time. Confirmed hits explicitly enter the existing light reaction route. Delayed Divergent Fist uses the caster-aware calculation; Cursed Fist additive melee interaction still needs a separate audit.
- BalanceFormStatus packet sends the actual active form ID, stage and mastery to the local player. Tide liquid/vapor and both Infernal forms now display the active profile by default; explicit preview overrides remain until reset. Right-click the header or reselect a different technique to return to the live/default profile. Network protocol 92 requires matching server/client builds.
- Marked legacy Ki generic damage, size and recovery settings, Fire awakening damage/resistance fields, and Susanoo generic defense/speed keys as superseded compatibility fields. Keep old TOML keys; discipline-specific modifiers and config values (e.g. charge time, guardian reach and damage) remain intentional until separately audited. This is a targeted config reconciliation, not a full migration.
- Verification (all NOT TESTED): measure orbit Blue's entire PvP activation; verify Hamon total across punches; compare Dragon Fist and delayed Divergent Fist against native melee while transformed and during a reaction chain; check actual Tide and Fire radar modes, stage preview/reset, reconnect/dimension change and protocol match; load old server TOML files with changed legacy values and confirm shared generic stats do not stack. Compare retained specialty effects separately.
- Remaining: compound damage (including Cursed Fist and combined Purple), other untraced periodic/summon/custom sources, full legacy config reconciliation, complete damage/geometry audit, build and gameplay tests. No CI workflow exists in this repository at the inspected snapshot; no build was executed.
