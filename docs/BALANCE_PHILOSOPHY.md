# Veilbound design and balance philosophy

Status: normative design standard; implementation and runtime verification are separate.
Baseline: balance-overhaul, December 2026. Preserve stable IDs, enum order, unlocks and saves.

## Identity
Veilbound should feel like an anime fighting game inside Minecraft, with vanilla progression extended rather than replaced. No universal energy system. The Veil Matrix is unlimited and death-persistent. Preserve discipline identity, unique obtainment and meaningful mastery.

## Balance
Compare techniques by combat role, not merely tier: poke, starter, extender, finisher, counter, burst, sustained, control, area denial, defense, mobility. Record delivery separately (beam, projectile, melee, area, etc.). D/C/B/A/S/SS/SSS represent progression and impact; SSS is reserved for Supreme Evolutions, not ordinary ultimates. Supreme designs require individual approval and eligible-only wishes. Preserve acquisition thresholds when changing display tiers.

Tier power multipliers: 1, 1.05, 1.10, 1.20, 1.30, 1.50, 1.75. PvP per-cast ceilings in HP: 3, 4, 6, 8, 10, 14, 18. One activation owns one per-target budget across delayed hits, pulses and secondary impacts. Do not reset budgets per tick. Apply modifiers before caps; account only successful hits. PvE and PvP must be tested separately. No blanket claim of coverage until each handler is audited.

Use TechniqueBalance and PvPBalance as shared authorities. Document exceptions. Balance damage, cooldown, range, width, radius, charge, reliability, control and hit count together. Keep visual geometry aligned with actual hitboxes. Avoid indiscriminate buffs and nerfs.

## Forms
Five axes: Power, Defense, Mobility, Coverage, Efficiency. M1 budgets D/C/B/A/S/SS/SSS = 3/5/8/11/14/17/20; M5 adds exactly one point, each axis capped at five. Per point: PvE power +8%, PvP power +4%, defense 6% reduction, movement +8%, eligible coverage +6%, eligible cooldown reduction 4%. Shared FormBalance and FormRuntime own generic stats; avoid overlapping legacy bonuses. Unique form mechanics remain distinct and must be documented. Stage-specific profiles and radar charts must reflect actual active stages. Recovery must not be bypassed by dismissal, death or relogging; preserve intentional exceptions and verify them.

## Presentation
Combat includes ultimates; Forms belongs within Techniques. Attack-type filters must distinguish delivery and role. Supremes must feel distinctly above ordinary forms. Divergent Fist is the visual quality floor. Prefer procedural 3D meshes, animated GLSL parallax materials and genuine emissivity for luminous effects. No generic placeholders. Animation, hitboxes and movement must remain synchronized. Preserve slim-model and accessory compatibility.

## Development and verification
Implement coherent systems end-to-end, then tune. Maintain atomic requirements, source mapping and a skill spreadsheet with stable IDs, tier, cooldown, damage, dimensions, attack type, role, obtainment and evidence status. Distinguish registry defaults from effective runtime values and config overrides. Never mark uninspected values as verified. Maintain a morning checklist with build, save compatibility, UI, PvE/PvP, multiplayer, visual and progression tests. Source commits are not compilation or gameplay evidence. Develop directly on main, without new branches; keep main buildable and fix regressions promptly; preserve the usual ZIP merge workflow.

## Open work
Universal cast-budget coverage, remaining special form timing and recovery persistence, full damage and dimension audit, compilation and runtime verification remain outstanding. Shared reaction-chain PvP scaling, stage previews, appendage timing and gear recovery have source implementations; runtime validation is outstanding. Live form profile synchronization, Orbit Blue/Hamon activation budgets and targeted legacy config annotations are source-implemented; see the implementation ledger for caveats. Combat delivery/role filters and conventional timing defaults are source-implemented; see docs/BALANCE_OVERHAUL_STATUS.md for implementation evidence and acceptance tests.

P0 implementation note: registry identity and form-point invariants checked; compilation is tracked by CI on main. Treat the registry export as nominal metadata, not runtime proof. Delayed and environmental damage exceptions, unique form mechanics and per-technique acceptance require the implementation ledger and explicit evidence.

## Mutually exclusive melee coatings (user-approved)
A player may use one native-melee coating or armed melee-contact technique at a time. Successfully activating another automatically dismisses the previous coating, including pending Divergent Fist follow-up and unspent armed strikes. Toggling off does not restore the previous selection or refund cooldowns. The explicit set is Divergent Fist (including Cursed Fist), Cleave, Air Fist, Lightning Fist, Increase Gravity, Reverse Gravity, Ultimate Planetary Ball, and Explosive Touch's alternate melee mode. Implement future coatings through Spell.meleeCoating() and MeleeCoatings.select(). Form bonuses, form-specific attack mechanics, ordinary passive procs (including Cursed Energy's Black Flash), and separately cast attacks are not coatings. Effects already inflicted by earlier independent attacks remain subject to their own existing lifecycles. Forms are not cancelled when selecting a coating. A separate cast must not accidentally invoke a native melee coating's hook.

## Mandatory skill spreadsheet synchronization (approved 2026-12-10)

Every implementation, fix, balance adjustment, unlock change, or retirement affecting a skill must update the skill catalog in the same feature group. Treat `docs/BALANCE_REGISTRY.csv` as the version-controlled spreadsheet data source; keep the latest Excel skill workbook synchronized with it and with source-backed handler data. Preserve the previous workbook as a checkpoint. Record stable ID, display name, status, discipline, tier, delivery/role, base and effective cooldown/duration, damage and caps, mastery/form scaling, range/radius, windup, acquisition, unique mechanics, source locator, and verification status. Add missing IDs and variants; never silently delete retired IDs or substitute estimates for source values. Distinguish nominal registry values from actual handlers/config and unresolved tuning. Compare all registered skill IDs to the catalog after registry changes; document and fix mismatches before calling a feature complete. If Excel is unavailable in the execution environment, update the CSV and record the workbook export as outstanding; never claim the workbook is synchronized without checking it. Preserve the cumulative playtest checklist. This rule overrides any older exemption from updating skill-catalog rows.

## Direct-to-main development (user-approved 2026-12-10)

Always work on and commit/push changes directly to the existing `main` branch. Never create new feature, development, temporary, review, or release branches, and do not use pull requests or separate branches as the default development workflow. Continue from the latest `main` HEAD; preserve concurrent and unrelated user changes, use non-forced updates with an expected-head check, and reconcile any conflict before committing. Run the available compile/tests on `main`, record actual results, and promptly fix regressions there. Do not treat a successful compile as gameplay or visual verification. The user's explicit direct-to-main instruction supersedes any earlier branch-only development or merge-after-testing practice. Preserve the normal ZIP installation method and mandatory spreadsheet/checklist updates.
