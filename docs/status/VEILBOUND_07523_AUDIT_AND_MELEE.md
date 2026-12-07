# 0.75.23 — concise system audit and melee proposal

Scope: repository tree inventory, existing 20-tab source audit, implementation status and December weakness register, and targeted source review of casting, contact solver, flow, storage, progression, terrain, gates, Bankai, Shrine and Inner World. This is a whole-system triage, not a line-by-line or runtime audit of all files.

| Priority | Finding | Evidence / next fix |
| --- | --- | --- |
| P0 | Build and save migration | No confirmed build for recent checkpoints. Canonical entity namespace changed; validate registry aliases, entity NBT, tags and loot. Items, blocks, dimensions, attachments, mod identity still legacy. |
| P0 | Combat lifecycle | MagicCasting (1905 lines), CombatFlow, relic and discipline state maps own overlapping lifecycles. Add common cancellation and regression tests for death, logout, dimension transfer, dodge, guard, time stop and form switching. |
| P0 | Terrain performance | CursedMagic.fractureWorldCut can process 3200 candidates in one tick. InnerWorldCity builds many complete volumes synchronously; DimensionalGates builds/cleans rooms synchronously. Budget per tick, preserve restoration and chunk guards. |
| P1 | Contact scalability | CombatInteractions.resolve sweep-and-prune is good, but dense overlapping contacts still produce quadratic candidates; stress test and cap with deterministic fairness. |
| P1 | Dungeon longevity | DimensionalGates increments nextSlot up to 262144 without recycling; cleanup exists but slot allocator never reuses cleaned cells. Recycle only after verified cleanup; test offline participants and stale mob IDs. |
| P1 | Reward durability | Gate ledger and Matrix rewardOnce use separate persistence stores; transaction IDs guard replay, but crash ordering requires testing. Never remove transaction protection. |
| P1 | Visual consistency | Separate model, aura, depth, shader and artwork paths have caused repeated Heian/Fuga clipping and duplication. Use shared skin/pose anchors and a single owner per visual stage. |
| P1 | Progression | Spellbook wire ordinals must stay stable; previous source audit has paused elemental phases and manual checks. Reconcile acquisition/mastery and test survival paths rather than marking all complete. |
| P2 | Content parity | Previous register flags Kagune evolution, Almighty, Gear Fifth, Shadow/Vampirism depth, Divine Ki differentiation, temporal/phase interactions. These are inherited open checks, not newly confirmed missing features. |

## Melee ability concept — proposal only
All use existing CombatFlow launch, pursuit, stun, guard and escape rules, and no global energy meter.

- Cursed Energy: delayed reinforcement combo, timed heavy finisher, aerial follow-up.
- Ki: vanish pursuit, rapid strike chain, airborne finishing kick.
- Hollow: claw rush, Sonido cross-up, short-range Cero finisher.
- Soul Reaper: Shunpo draw-cut, rising blade, aerial Getsuga follow-through.
- Kagune: tendril-assisted dash, sweeping strike, airborne capture-and-release.
- Devil Fruit: elastic counter, rebound combo, aerial Gatling.
- Quincy: Blut counter, Hirenkyaku approach and spiritual blade combo.
- Universal: equip a melee technique in the Matrix; integrate through existing clips, preserve damage scaling, guard windows and escape limits.

## Acceptance
Test canonical and legacy summon IDs, entity loot, saved-world reload, base and Supreme charge comparison, five-by-five contact grid and separate wall/ground web, real gate preview/expiry/rewards (no creative rewards), cinematic titles, new medallions. Compile and run dedicated server before declaring any runtime pass.
