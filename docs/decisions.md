# Governing decisions and override register

These are source-derived precedence decisions and explicitly approved amendments. Do not infer additional gameplay requirements beyond their authoritative scope. Original wording is retained in the page units for audit. Do not execute superseded wording.

| Decision | Governing source | Superseded or constrained source |
|---|---|---|
| Matrix is phase 2, before discipline reworks | PDF pp. 34–36 | Tab 1 §3 pp. 2–3 old sequence; Tab 2 §2 p. 40 timing |
| Remove Steal entirely; preserve unrelated medallions | Tab 1 §30 and final authority pp. 35–37 | Tab 9 §2.4 pp. 472–473 preserve/reclassify Steal |
| Technique Fragments and Veil Matrix terminology; stable internal IDs | Tab 1 final authority pp. 35–37; Tab 2 rebrand | Older Scroll/Spellbook presentation terminology |
| JEI owns crafting recipe presentation | Tab 1 final authority p. 36 | Tab 16 §13 p. 833 crafting recipe display; analogous older Codex instructions |
| No new universal energy system or HUD; preserve actual existing internal mechanics | Tab 1 final authority p. 36 | Energy references in discipline specifications must be audited against source |
| Revised Soul Reaper controls Mugetsu sealing and restoration; Quincy independent | Tab 1 final authority p. 36; Tab 11 | Conflicting broader Fullbring recovery or Quincy convergence instructions |
| Tabs 18–20 continuous references, final reviews after disciplines | Tab 1 pp. 37–39 | Earlier instructions that defer assets or final integration until immediately after discipline reworks |
| Preserve explicitly unchanged gameplay | Tab 1 pp. 35–37 | Do not infer gameplay changes from visual blueprints |
| Matrix accessory and relic storage has no gameplay capacity limit and survives player death | User decision, December 2, 2026 | Tab 2 §§21–24 delegates storage rules to the user. The existing worn accessory and player inventory drop rules still apply to items outside Matrix storage. |
| T11-AM01: revised Dangai / Mugetsu awakening; first successful release alone sacrifices powers; Complete Spiritual Restoration restores once-per-life use without further penalties or conventional cooldown | [Tab 11 T11-AM01](overhaul/11-soul-reaper.md), [Tab 12 integration](overhaul/12-fullbring.md), [Tab 19 profiles](overhaul/19-transformation-standards.md), [Tab 20 VFX](overhaul/20-technique-vfx-standards.md) | Original pp. 576–578, 588–589, 615–617 and any other legacy single-stage, single-use, repeat-sacrifice, hair-customization or conflicting visual instructions. Preserve original acquisition, first sealing, independent disciplines, ordinary Shikai/Bankai and unrelated global decisions. |
| T14-AM01: Divine Ki branch and fourth Ki awakening (Rosé); persistent Divine Guidance authorization is creative/developer-only in Overhaul I; Shenron wish grants same flag in Overhaul II Tab 12 | [Tab 14 T14-AM01](overhaul/14-ki.md), [Tab 19 T19-AM02](overhaul/19-transformation-standards.md), [Tab 20 T20-AM02](overhaul/20-technique-vfx-standards.md) | Original pp. 731, 734, 777, 779–780 limits of three transformations, four profiles, 48 test combinations and no additions; extend only for approved branch. Preserve existing Ki profiles and all T11-AM01 requirements. |

## T11-AM01 implementation authority

The revised Tab 11 is the primary gameplay source. One shared existing awakening ID/mastery: first cast with original Tensa Zangetsu enters Dangai; recast or timeout executes identical Mugetsu. Initial successful release starts Fullbring. Mantle Trial restores the awakening; thereafter activation consumes availability for the current Minecraft life, legitimate death/respawn resets it, and no repeated power loss, seal, sacrifice, extra resource penalty, upkeep or conventional cooldown applies. No character customization system. Phase 11 produces models, textures, animations and VFX; Phase 12 integrates restoration; Phases 19–20 review actual visual output. Matrix uses a single contextual awakening entry and countdown as specified in Tab 11. Preserve all other authority rows. Register superseded and new atomic requirements in the existing implementation trackers; do not restart unrelated phases.

## T14-AM01 implementation authority and deferred acquisition

Overhaul I implements a persistent **Divine Guidance authorization flag**.

- Creative testing commands can grant this authorization.
- Ordinary survival players cannot obtain it yet.
- All subsequent Divine Ki progression requirements are fully implemented.
- Overhaul II connects Shenron's Divine Guidance wish to this authorization flag.

This means implementing Dragon Balls later would not require rewriting Ki.

Phase 14 completes the branch's gameplay, downstream progression, models, textures, animations, VFX, Matrix/Codex and developer testing. Use one persistent, permission-checked, idempotent server authorization service; no alternative survival acquisition. T14-AM01-DEP01 alone defers the actual Shenron wish integration to Overhaul II Tab 12. Do not depend on future Dragon Ball classes in Phase 14. Four mutually exclusive transformations/five profiles, original three unchanged. Phase 19/20 review, not production deferral. New balance values and mastery/recipe details in the amendment are proposed configurable defaults for review, not original PDF facts. Register affected requirements and dependencies, preserve original page IDs and previous Dangai/Mugetsu decisions; do not restart unrelated work.

## Open audit issues
- Tab 16 explicitly preserves existing Temporal VFX (pp. 834–835), while Tab 20 calls for visual improvements (pp. 1217–1219). Audit existing effects against global standards; do not redesign without resolving this scope conflict.
- Tab 20 uses some alternate technique names (e.g. Flame Palm/Fire Palm, Wind Barrier/Air Barrier). Resolve by stable registry ID, not by adding duplicates.
- Verify actual shader capabilities, internal energy mechanics, existing registries, storage rules, and all cross-discipline dependencies in source before implementation.
- This register is not an exhaustive semantic conflict audit. Record newly discovered conflicts here and seek approval when the source does not resolve them.


## 2026-12-07 — Supreme presentation and equipment amendment

The latest binding production standard is `docs/overhaul/SUPREME_EVOLUTION_STANDARD.md`. Supreme forms need distinct evolved attacks, dramatic reference-led transformations, attached animated limbs, discipline-specific materials and ordinary Forms bindings. Shrine uses two hands, Infinite Void and incomplete Shrine one hand; active Shrine floor must be opaque. Weapon rarity and stats are approved alongside armor/accessories; weapon bonuses only apply from the main hand. This supersedes earlier exclusive-accessory rarity rules.

## 2026-12-11 — Art resolution amendment

User-approved [texture resolution standard](ART_TEXTURE_STANDARD.md): 16×16 vanilla-style blocks and ordinary icons, 32×32 default custom equipment, 64×64 maximum for individual authored texture regions/frames. Supersedes earlier higher-resolution artwork recommendations; does not limit procedural geometry, shader effects or engine-managed atlas packing. No gameplay changes.

## 2026-12-11 — VeilFX rendering overhaul

User approved the internal hybrid VFX engine and requested specification and implementation. [VeilFX specification](overhaul/VEILFX_SPECIFICATION.md) governs this visual initiative: procedural 3D geometry, animated sprites/adaptive billboards, data-driven graph/curve/timeline/attachment systems, GLSL parallax and distortion, native selective emissivity and bloom, discipline-specific production assets and developer tools. All transformation auras and Divergent Fist require bloom, without sacrificing their established silhouettes or color rules. Preserve existing gameplay and stable IDs, texture standards, server authority and the Divergent Fist visual floor. Retain working renderers until replacements are validated; source-only foundations are not rendered features.

### 2026-12-11 — VeilFX engine rules
User directed the engine rules be implemented in the files alongside continued development. [VEILFX_ENGINE_RULES.md](overhaul/VEILFX_ENGINE_RULES.md) is binding across future visual development and is linked from AGENTS.md. The original technical specification and approved technique requirements remain in force. This records standards, not completion of the engine. No gameplay or balance changes are authorized by this rule.

### 2026-12-11 — VeilFX Studio ordinary client access
User requested Studio no longer require preview launch mode. Register F9 in ordinary clients and expose Studio via Veil Matrix > Settings > VFX. Keep local Creative single-player editing/export permission, explicit isolated session lifetime and no automatic diagnostic effects in normal gameplay. Register shared scene-material pipelines for Studio; experimental native HDR bloom and network/automatic probe flags remain independent until GPU/production verification. This changes Studio availability, not approval of unfinished production replacements.

### 2026-12-11 — Phase-complete VeilFX authoring
User directed that each ability's actual phases be independently editable with add/remove/custom layers, tintable templates, imported PNGs and animation frames, portable move exports, and an in-game player animation editor. [VEILFX_AUTHORING_STANDARD.md](overhaul/VEILFX_AUTHORING_STANDARD.md) defines the mandatory requirements. Begin with the existing move adapters and explicitly include Divergent Fist startup; continue catalog migration without changing authoritative mechanics. Original visuals/animations remain recoverable and source/runtime verification remain separate.

## Technique fragment coverage — 2026-12-12
Register a technique-specific physical fragment for active Matrix techniques, preserving `_spell` item IDs. Ordinary mastery branches now award their fragments once through Matrix Rewards; the player assimilates the earned item to learn. Existing learned techniques are not revoked. The old `hasScroll` predicate still controls existing ordinary acquisition and trial compatibility; new `hasTechniqueFragment` controls registration. No generic currency. Unique item, origin, wish, physical covenant and specialized progression grants retain existing access conditions and are not bypassed by a fragment. Retired and vaulted class entries and captured relic-only Senbonzakura are excluded from new fragment registration. Further special-route integration requires explicit changes to those acquisition paths.

## Automatic mastery unlocks — 2026-12-13 (supersedes mastery fragment redemption)
User clarified that mastery should directly unlock techniques, with no additional claim or consumption step. All 34 converted mastery routes now grant ownership on their existing qualifying checks. Previously earned pending fragments are migrated to learned ownership using their persisted eligibility flags; old items and registry IDs remain intact. Fragment artwork stays in presets, HUD, and Codex. Crafted/found fragments and distinct origin, trial, relic, wish and other acquisition paths retain their existing rules. No balance thresholds changed.

## 2026-12-15 — Universal form compatibility

User approved the [Form Compatibility Standard](overhaul/FORM_COMPATIBILITY_STANDARD.md). All transformations permit otherwise available cross-discipline abilities by default, with contextual variants and explicitly justified individual restrictions. One primary transformation remains active at a time; preset bindings persist. Heavenly Restriction and approved temporary control/action restrictions retain their distinct rules. This supersedes conflicting blanket form-only casting restrictions within its scope; existing controllers must be audited. No Amon redesign concept is approved by this amendment.

## 2026-12-15 — Amon contextual equipment cycle

User approved consolidation of Amol Saiqa, Royal Sword, Partial Djinn Equip and Full Djinn Equip into one Matrix technique, `djinn_equip_amon`. Unlock stages at M2/M3/M4/M5 respectively. Normal cast enters the selected starting stage; sneak-cast advances one unlocked stage (no reset of an ongoing primary form's duration); normal recast restores the dormant vessel. Alt Cast in the Matrix selects the persistent starting stage, limited by mastery. Either sword is compatible with Partial/Full Equip; use sneak + backward cast to switch sword stance without replacing the body form. Legacy sword technique IDs/items and explicit rehearsal commands remain; migrate preset and saved-loadout bindings to one canonical technique. Do not add the two undecided replacement abilities without approval. Preserve independent Djinn mastery, existing combat handlers and Extreme Magic's Full Equip requirement. This approval does not authorize unrelated form or gameplay redesign.

## 2026-12-16 — Ask before making design decisions

User explicitly directed that asking questions become a development standard. AGENTS.md section 2A and Shared Standards are binding: ask before choosing unspecified gameplay, balance, progression, acquisition, interaction, controls, or visual-design decisions; continue independently approved work and do not ask again about settled matters. This supersedes older automatic-advancement language where it might permit unapproved design choices.

## 2026-12-16 — Shared flight engine scheduling

User requested a flight engine be added to the development schedule. It is queued for design, with placement relative to existing expansion priorities and detailed flight-engine behavior awaiting approval. Full Djinn Equip uses temporary creative-style flight in the interim. No flight engine implementation or replacement of existing flight systems authorized by scheduling alone.

## 2026-12-16 — Amon rework follow-up decisions

- Amol Berka blocks projectiles and damages enemies on contact; enemies are pushed away from the wall rather than hard-stopped.
- Amol Dherrsaiqa's sustained sword enhancement depends on Amon's heat-like mechanic. Exact activation threshold, upkeep/depletion behavior, dismissal and numerical values await approval.
- Extreme Magic flame warrior manifests behind the player, mirrors ordinary M1 attacks, permits player movement, and blocks other ability casts while active. This is an explicitly approved narrow action-lock exception to the general form-compatibility rule. Phoenix is the stronger finisher, directed by player aim. Shared registered technique and cooldown remain; duration, exit/recast and balance details not yet specified.
- Temporary Amon portal dungeons remain command-spawned; do not add natural generation.
- Amon's vessel resource must be distinct from ordinary Fire heat. Consider a distinct name; final name and tuning await approval. Each ability generates a different amount of this resource, and fire moves used with the Amon weapon in the main hand generate it too. Exact fire eligibility and per-move amounts require confirmation; no universal energy system. Preserve the approved reset to zero on returning to dormant vessel and other settled requirements unless explicitly revised.

## 2026-12-16 — Thermal Saturation and flight priority confirmed

- Resource name: **Thermal Saturation**, distinct from ordinary Fire Heat, 0–100. Keep existing stored field and IDs for save compatibility; clear when reverting to dormant Metal Vessel.
- Approved generation: successful ordinary Amon blade hit +2; Amon's Flame +8; Amol Berka +5; Thermal Absorption uses existing source-dependent gains. External Fire moves with Amon equipped in the main hand: D +4, C +6, B +8, A +12, S +18, SS +25. No SSS amount supplied. Apply the approved amounts at the existing server-side commit/confirmed-hit hooks, once per activation/hit; do not change Fire's own resource. Inclusion of non-Fire-discipline fire-element skills such as Fuga remains unanswered.
- Amol Dherrsaiqa sustained manifestation requires at least 50% Thermal Saturation to enter and is resource-dependent. Flame Warrior drains Thermal Saturation while active. Exact per-second drain rates, end threshold and any Phoenix cost are not approved yet. Do not apply the sustained-mode threshold to the old instant vortex as a substitute for the actual rework.
- Shared Flight Engine is the next major development priority **after the current Amon rework**. Resume the previously ordered expansion queue afterward; detailed engine design still requires user approval.

## 2026-12-16 — Amon sustained technique resource costs approved

User confirmed Dherrsaiqa entry at 50% Thermal Saturation, upkeep 3 percentage points per second; Flame Warrior entry at 75%, upkeep 5 percentage points per second; M5 Phoenix entry at 100%, consumption 100%. Both sustained techniques end at zero or manual dismissal. Preserve ordinary heat generation, cap/reset, shared stable technique IDs, individual mastery, Full Equip requirement for Extreme Magic, warrior movement/M1 and other-ability lock, Phoenix aimed release, and existing cooldown protection. Do not add unapproved resource costs, new SSS or new bindings. Inclusion of non-Fire-discipline fire-element techniques remains undecided.

## 2026-12-16 — Berka damage/duration and cross-discipline fire

User approved Berka contact damage of 4 HP per second, stationary lifetime six seconds, personal lifetime three seconds. Existing enemy pushback, projectile interception and shared PvP budget apply. User also approved fire-element techniques outside the Fire discipline generating Thermal Saturation, including Fuga, while the Amon blade is equipped in the main hand. Use the already approved effective-tier amounts, at actual commit/release, without double-crediting Amon's native moves or Fire commits. SSS amount is still unspecified. User did not answer the proposed 50% incoming-fire reduction and conversion rule for held absorption; do not assume approval of that rule.

## 2026-12-16 — Held Thermal Absorption mitigation approved

User confirmed holding Thermal Absorption reduces compatible incoming fire damage by 50% and converts the absorbed damage to Thermal Saturation. Direct conversion implementation is 1 percentage point per absorbed HP, fractions accumulated within the current channel, cap 100, no banking beyond cap. Existing environment absorption, held binding, mastery, recovery and invalidation rules retained. Non-fire and invulnerability-bypassing damage not absorbed. The direct conversion interpretation is disclosed; no extra multiplier selected.
