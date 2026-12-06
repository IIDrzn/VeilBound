# Phase 3 · Fire

## Reconciliation before edits

- Phase 2 received explicit user approval. The current source snapshot and 0.63.0 build form the baseline. The working directory has no Git metadata, so a Git checkpoint is unavailable.
- Tab 3, PDF pp. 110–173, governs Fire. The supplied Fire draft matches the numbered extract for progression, resource and form rules. Tab 1 final authority preserves JEI recipe ownership and excludes a new universal energy resource. The earlier direct Black Flame Fuga request extends the existing Shrine Fuga only when Black Infernal is active. Preserve curse acquisition and the absence of Fire Heat for Fuga.
- Tabs 18 pp. 934–935 and its production blueprints, 19 Fire form blueprints, and 20 Fire VFX requirements apply in this phase. DivergentFistLayer, PortalMaterials, SpellDepth, and SpellSurfaces are the benchmark paths. The current shader supports apparent internal depth. Actual scene refraction and dynamic lighting have no verified supported path in this baseline.

| Area | Existing sources | Reconciled scope |
| --- | --- | --- |
| Acquisition | Spellbook, TechniqueProgression, DisciplineProgression, Fire recipes | Automatic grants and server checks already exist. Audit exact ingredients, thresholds, and migration. |
| Heat, passives and casts | FireProgression, ElementalMagic, MagicCasting, FireStatus, MagicClient | Existing fractional Heat and cooldowns. Audit realm sampling, profile snapshots, insufficient Heat, damage and persistence. |
| Profiles and transformations | FireProgression, MagicCasting, InfernalBoneLayer, PlayerRendererMixin, SpellMaterials | Shared mastery and cooldown exist. No persisted selected Flame type or in-place form switch. Third-person bone layer hides the base skin. First-person anatomy and actual material checks remain open. |
| Burns and releases | ElementalMagic, MagicCasting, FurnaceMagic | Separate status and damage ID exist. Field durations, shield state, Nova ring and Black Flame Fuga need reconciliation. |
| Altar and entity | TrialAltar, FireAvatar, FlameAvatarMob, ObservatoryRenderer | Dedicated registered entity and altar exist. Rendering uses a vanilla Wither Skeleton. Phase timings, attack handlers, summons, and reward need verification. |
| Matrix | VeilCodexScreen, MatrixRecords, MagicClient, MatrixHudLayout | Existing Fire entries and Heat HUD. Profile, progression and encounter details need checking. |

The earlier automatic checks cover part of this baseline. They do not establish Phase 3 visual acceptance.

## 0.64.0 implementation checkpoint

- Fire progression retains the eight existing active IDs, recipe IDs, automatic milestone gates, existing saved mastery and the Flame Avatar evolution. Added Survival advancements for Infernal Manifestation and Black Flame, using the existing advancement hook. Codex reads server Heat costs and identifies awakened and Black Flame behavior. JEI remains the crafting reference.
- The server applies fractional Heat costs and selects the strongest environmental source even when balance settings reorder the sources. Normal and Black Infernal share mastery, the bound activation key and recharge. Players with Black Flame unlocked may select it in the Matrix on a Fire technique, including during an active transformation. Existing per-slot alternate bindings still work when untransformed. Switching does not recast or refund resources.
- Fireball uses the same radius multiplier for its procedural shell and entity sweep. Fire Palm's awakened ring uses the resolved radius. Flame Blade uses a moving crescent, aligned hit sampling and lingering Black Flame geometry. The low-Heat Mirage keeps its defensive activation and validated teleport. Speed Demon, Clone and Nova separate damage from their geometry and movement multipliers. Awakened Nova has a two-second expanding ring. The orbiting Flame Shield plates have individual per-tick interception state and use the same time basis for model placement and projectile checks.
- Ordinary and Black Infernal have articulated replacement geometry, emissive eyes and chest components, and shader-animated flames attached to their animated model parts. Fire Clones and the Flame Avatar use the existing skeletal animation rig with their own render profiles. The boss sends phase state, has a summon cue, and fires actual Fireball and Super Nova projectiles. Black Flame's burn status uses the same damage path for players and the Avatar and skips recursive burn retaliation.
- Black Flame Fuga uses its existing Shrine spell ID, cast timing and unlock. Its input captures the Black Infernal state for the cast. It does not debit Fire Heat. `veilbound-fire.toml` configures Heat, selected damage and recovery values, and Avatar health and thresholds. Remaining configuration coverage is listed below.
- A curtain roof spans the ordered footprint at the dimension's exclusive upper build boundary (Y=320 in the standard Overworld). The same opaque or transparent material is used for the walls and roof. Existing movement, sight, hostile mob and projectile rules now treat the roof as a boundary.

## Verification

- `build/phase-03-server-release.log` records 47 progression checks and the passing isolated NeoForge GameTest. This included the real concave stake activation and vertical movement, projectile and sight checks, recipe validation, default Heat discounts, one successful Heat debit, low-Heat handling, passive milestones, Fire Profile switching, 500 HP Flame Avatar and evolution reward. The server uses the actual mod registries.
- Actual Minecraft 26.2 observations: both player Infernal profiles rendered and switched in place. The violet Heat HUD and selected profile remained after restarting. The custom Flame Avatar rendered in daylight. After visual inspection, removed the Black Infernal cyan particles and billboard-like glow.
- Observed an opaque No View roof from above in the isolated test world. The [Minecraft screenshot](../../build/progression-qa/client-runtime/screenshots/2026-12-02_12.02.23.png) captures the roof. Server verification also covered the concave footprint and travel entirely above the roof. Transparent roof appearance remains to be checked.

## Outstanding Phase 3 acceptance

- Full four-profile × three-Heat-budget in-game comparison, including daylight, darkness, slim model, first person, and a graphical second client. Complete rendering comparisons against Divergent Fist and full boss fight/retry coverage are still required.
- The Avatar summon column now reveals articulated legs, torso, arms, skull, chest glow, eyes and crown in sequence. Passive mastery thresholds, Infernal Heart recovery, awakened geometry multipliers and Avatar timing and damage are configurable. Remaining work includes shared boss/player execution for the full roster, Fire-specific Matrix previews, and the remaining visual and balance requirements.
- Shader depth is internal parallax. Actual scene distortion, bloom and dynamic lighting remain unverified. Phase 3 remains IN_PROGRESS. [In-game checklist](phase-03-in-game.md).
