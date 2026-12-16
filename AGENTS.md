# Veilbound — Codex implementation instructions

## 1. Primary objective

Build the approved Veilbound overhaul into playable Minecraft content. Prioritize the current Amon rework and then the Shared Flight Engine (user-directed 2026-12-16); subsequently resume the existing expansion queue; preserve outstanding Core Philosophy Audit remediation and address explicit bug-fix requests and build/save blockers. The user performs manual gameplay, progression, balance and visual acceptance testing and supplies feedback for later fixes.

These instructions replace older development-process requirements for exhaustive audits, atomic requirement tracking, repeated builds, mandatory rendered evidence and routine user approval between phases. They do not override approved gameplay, acquisition, balance, asset or visual requirements. The user-approval-before-design-decisions standard below (2026-12-16) is binding and supersedes conflicting workflow language.

## 1A. Current highest-priority initiative — expansion queue (user-directed 2026-12-12)

Follow [EXPANSION_QUEUE.md](docs/status/EXPANSION_QUEUE.md) as the active expansion sequence. Latest user direction (2026-12-16): finish Amon, then the Shared Flight Engine as the next major priority; resume the remaining expansion queue afterward. Preserve outstanding Space acceptance and supernatural weather, Ice, Heavenly Restriction and later work. This user-directed reprioritization supersedes the older audit-first ordering and ordinary phase advancement for expansion work. Resume Space from actual source and the approved celestial scope. Do not treat brainstormed details as finalized requirements or mark unfinished prior initiatives complete.

### Retained Core Philosophy Audit (approved 2026-12-08)

The [Core Philosophy Audit roadmap](docs/status/CORE_PHILOSOPHY_AUDIT.md) remains a binding quality and remediation reference; the user redirected expansion sequencing on 2026-12-12. All fifteen core beliefs in Master Integration are binding. Prioritize integrated fixes to existing combat, model quality, VFX, progression and world cohesion in roadmap order; audit findings are actionable implementation work, not merely reporting. Preserve prior approved gameplay and compatibility. New gameplay concepts require approval before implementation. Distinguish source, build and manual acceptance; do not claim audit closure without evidence.

## 2. Specification authority

- Use `docs/decisions.md`, `docs/implementation/INDEX.md` and final authority in `docs/overhaul/01-master-integration.md` to resolve scope and precedence. Read the relevant portions; do not reread all three in full on every continuation.
- Implement Overhaul I phases 1–20 in their approved order. Phase 2 establishes reusable Veil Matrix infrastructure.
- Use `docs/implementation/INDEX.md` and `docs/implementation/SHARED_STANDARDS.md`. Read the active implementation edition and its applicable amendments; use its source locator and phase-specific `blueprints/` companion to retrieve only the current feature. Original `docs/overhaul/` documents and `docs/decisions.md` remain authoritative; compact text does not remove approved functional/visual conditions. Do not perform a new all-20-tab audit.
- Tabs 18–20 remain continuous production references. Use phase-specific `blueprints/` excerpts and `REFERENCE_MAP.md` for applicable shared architecture; consult original pages if needed. Their final review phases address missing or defective implementation, not redundant documentation. Boundary-page neighboring disciplines are references, not permission to implement future phases early.
- Consult the original reference PDF only for ambiguous extraction, tables, figures or unresolved source details. Preserve its page identifiers and existing documentation.
- Preserve stable registry IDs, legitimate player progression, existing worlds and unspecified behavior. Do not invent gameplay requirements. Explicit approved amendments override older conflicting requirements within their scope.
- No new universal energy system, no Steal, no restoration of obsolete class selection, class XP, class levels or class-gated progression. Preserve independent Quincy and the approved Soul Reaper / Fullbring rules, including later amendments.
- `docs/reference/legacy/` is historical only. `CLASS_SYSTEM_DRAFT.md` and `OVERHAUL_CHECKLIST.md` are not implementation authority. Consult them only when needed for a specific regression or migration question. Do not delete working source solely because its historical documentation is obsolete.

## 2A. Mandatory user approval before new decisions (2026-12-16)

- Before implementing a new or materially changed gameplay, balance, acquisition, progression, interaction, visual-design or player-facing control decision that is not explicitly authorized, ask the user first. Do not convert a brainstorm, suggested default, assumption or unanswered question into a requirement.
- Inspect existing source and approved specifications before asking; retain settled rules and do not ask the user to repeat answered questions. Group genuine unresolved decisions into concise, specific questions. Present alternatives or proposed values as proposals, not implemented decisions.
- Continue clearly specified independent work, source audits, ordinary bug fixes restoring approved behavior, and necessary technical implementation using existing standards. Do not require approval of routine implementation details that do not change the approved player-facing result. If an issue requires a new design decision, defer that part until the user answers; do not silently select an option.
- Record explicit answers in the decisions register and applicable feature specification/checkpoint. Report remaining decisions, implementation status and verification limitations separately. Automatic phase advancement does not authorize unresolved design choices.

## 3. Efficient implementation workflow

1. Identify the active phase from the latest progress record and actual repository state. If a phase is already in progress, resume its outstanding work rather than restart it.
2. Read the relevant section of the active implementation edition and companion blueprint. Use the phase index/section headings and checkpoint to retrieve remaining feature groups, not the entire phase on every continuation. Make a short feature-level checklist; reuse any existing useful checklist. The full active phase must eventually be covered. Consult original or manual criteria if a behavior is unclear; do not repeat manual testing reports.
3. Locate only the registry entries, handlers, data definitions, rendering code and assets needed for the current feature or related feature group. Use targeted searches and inspect shared code before extending it.
4. Implement related changes together. Reuse existing systems and assets where they meet the specification. Avoid unnecessary refactors and duplicate infrastructure.
5. Run targeted compilation or focused tests when they resolve a real uncertainty. Build the playable JAR after the phase's implementation is complete; fix relevant build failures before advancing.
6. Record a concise checkpoint, then automatically proceed to the next phase if the current phase satisfies the completion criteria below.

Do not require atomic requirement IDs, per-feature audit reports, exhaustive source inventories, repeated full repository scans, a full build after every feature, comprehensive regression suites, screenshots, visual evidence packages or rewritten specifications. Existing tracking documents may be retained, but updating each historical row is not mandatory. Track meaningful features and known blockers instead.

## 4. Implementation quality

- Follow the binding [Form Compatibility Standard](docs/overhaul/FORM_COMPATIBILITY_STANDARD.md): cross-discipline casting by default, contextual variants on stable IDs, narrowly scoped restrictions, one primary form, and persistent presets. Gum Gum is the implementation reference; audit existing exceptions.

- Complete the approved gameplay, recipes, acquisition, mastery, persistence, networking, migrations, UI and relevant multiplayer behavior. Do not leave core features as stubs, placeholder handlers or temporary survival bypasses.
- Produce the actual required models, textures, animations, shaders, procedural geometry, emissivity, materials, ability variants and Matrix integration within the responsible discipline phase. Do not postpone production assets until phases 18–20.
- The actual Divergent Fist implementation is the applicable visual quality floor. Use the corresponding shared rendering standards and technique-specific blueprints. Preserve dark non-additive materials and genuine emissive contributions where required. Claim bloom, dynamic lighting or distortion only when supported by the implementation; use the specified fallback where necessary.
- Preserve server authority, inventory/reward transaction integrity, modifier ownership and state cleanup. Give extra targeted attention to changes that risk duplication, data loss, broken progression or crashes.
- Respect approved deferred dependencies. For example, implement the Divine Ki branch and its persistent Divine Guidance authorization during Overhaul I, with developer testing access only until Overhaul II enables the intended survival acquisition. Do not implement future phases prematurely or invent temporary survival unlocks.

## 5. Validation and manual testing

Codex is responsible for code correctness, essential build checks and focused validation of materially risky or uncertain changes. The user is responsible for comprehensive in-game gameplay, balance, progression, visual inspection and final acceptance.

- A successful compile or build does not prove gameplay or visual correctness. Report those distinctions accurately.
- Do not spend usage launching Minecraft, capturing screenshots, exhaustively testing every mastery/ability combination or collecting visual evidence unless the user specifically requests it or a focused check is necessary to resolve a blocker.
- Produce a fresh playable development JAR at each finished phase using the project's existing Gradle build workflow. Record the actual artifact path and version. Do not rebuild an unchanged successful artifact just to create evidence.
- Provide brief manual test instructions: how to obtain or access the new content, what to try and any known limitations. Reuse actual registered commands and identifiers; do not invent working commands.
- User-reported bugs and tweaks take priority when explicitly requested. Fix the affected features without restarting completed phases or repeating unrelated audits. Rebuild after substantive fixes.

### Cumulative user playtest queue (approved 2026-12-08)

Maintain [PLAYTEST_CHECKLIST.md](docs/status/PLAYTEST_CHECKLIST.md) throughout implementation while the user is away from the development client. Append or update concrete manual tests in the same commit or feature group as each implementation/fix. Include a stable test ID, feature/access or reproduction steps, expected result, and relevant build/commit reference. Keep unresolved checks and known regressions visible; consolidate duplicates instead of restarting the list. Preserve user feedback and previously confirmed results; reopen a passed check when a later change invalidates its evidence. Source review or a successful compile is not manual acceptance. Mark a check passed only with actual test evidence, and distinguish failures, blocked tests and untested features. Put build/startup, data loss and crash risks first. Do not require the user's return or manual sign-off to continue approved independent implementation; do not execute unapproved concepts. Keep the checklist concise and separate from the primary Core Philosophy Audit roadmap. Do not promise background work.

## 6. Automatic phase advancement

A phase is **implementation complete** when its required features and production assets are implemented, the relevant build succeeds, essential targeted checks are satisfactory, and there are no known unresolved blockers to its required functionality. Approved future acquisition dependencies do not block completion if the current phase's obligations are satisfied.

When these criteria are met:

1. Record `IMPLEMENTED — AWAITING USER TESTING` and the build result.
2. Deliver or record the playable JAR and short test notes.
3. Continue the active expansion queue first; retain outstanding Core Philosophy Audit work and ordinary phase advancement for their appropriate scope.
4. Continue implementing phases in order while the session permits. After phase 20, perform the specified final integration using the same lean workflow.

Manual testing, screenshots and user sign-off are not prerequisites for advancement. Do not stop solely to request approval. Do not call an untested phase fully verified; record manual verification separately when the user provides it. Do not advance past a genuinely incomplete or blocked phase by marking it complete prematurely.

If a blocker is encountered, first complete independent work within the active phase. Ask the user for unresolved design decisions under section 2A, material specification conflicts, destructive/data-loss risks or external dependencies that cannot reasonably be resolved. Do not repeatedly attempt an unchanged failing operation. Report the exact blocker and next useful action.

## 7. Continuation and usage efficiency

Maintain one concise progress record in the existing project status location. Include only:

- Active phase and feature-level completed/outstanding work.
- Known blockers, relevant decisions and approved deferred dependencies.
- Latest successful build/artifact and pending manual tests.
- Exact next implementation action.

Update this record after meaningful feature groups and at phase boundaries. Retain completed code and assets; do not discard work on interruption. Respect existing uncommitted user changes. On a new session, read the latest checkpoint, check relevant actual source/build state, and continue from the next outstanding action. Do not reconstruct the entire project history or re-audit completed work.

Suggested phase states: `NOT_STARTED`, `IN_PROGRESS`, `BLOCKED`, `IMPLEMENTED — AWAITING USER TESTING`, `REVISION_REQUIRED`, `VERIFIED`. Existing status formats may be reused if equivalent; implementation completion and manual verification must remain distinct.

Keep tool output and final reports concise. Prefer focused file retrieval over reading large unrelated files. Avoid repeating unchanged tests or reports. Use the available session for implementation; if execution or usage limits interrupt work, preserve an actionable checkpoint and resume later when requested. Do not promise background execution.

## 8. Compact-document precedence and existing progress

The new implementation edition is a working view, not a new gameplay design. AGENTS.md supersedes older instructions about reading all tabs, repeated audits, atomic tracking, per-feature builds, evidence reports and manual approval. It does not supersede substantive gameplay, production inspectors, preview functionality or visual requirements. Any source acceptance criteria moved into `docs/implementation/manual/` remain binding behavior; they are user testing references, not mandatory audit tasks. For a conflict, apply explicit approved authority, not newest filename or document order. Use current `docs/decisions.md`; `reference/decisions-snapshot.md` is a recovery/reference copy only. If the user has approved newer decisions, preserve them. Do not reset Fire, prior phases, status files, saves or existing implementation when installing these docs. Resume from the actual latest progress checkpoint.


## Supreme and equipment production amendment

For every Supreme or equipment change follow [Supreme Evolution production standard](docs/overhaul/SUPREME_EVOLUTION_STANDARD.md). This binding latest user-approved amendment overrides older conflicting rarity, activation and visual specifications.

## Mandatory skill spreadsheet synchronization (approved 2026-12-10)

Every implementation, fix, balance adjustment, unlock change, or retirement affecting a skill must update the skill catalog in the same feature group. Treat `docs/BALANCE_REGISTRY.csv` as the version-controlled spreadsheet data source; keep the latest Excel skill workbook synchronized with it and with source-backed handler data. Preserve the previous workbook as a checkpoint. Record stable ID, display name, status, discipline, tier, delivery/role, base and effective cooldown/duration, damage and caps, mastery/form scaling, range/radius, windup, acquisition, unique mechanics, source locator, and verification status. Add missing IDs and variants; never silently delete retired IDs or substitute estimates for source values. Distinguish nominal registry values from actual handlers/config and unresolved tuning. Compare all registered skill IDs to the catalog after registry changes; document and fix mismatches before calling a feature complete. If Excel is unavailable in the execution environment, update the CSV and record the workbook export as outstanding; never claim the workbook is synchronized without checking it. Preserve the cumulative playtest checklist. This rule overrides any older exemption from updating skill-catalog rows.

## Direct-to-main development (user-approved 2026-12-10)

Always work on and commit/push changes directly to the existing `main` branch. Never create new feature, development, temporary, review, or release branches, and do not use pull requests or separate branches as the default development workflow. Continue from the latest `main` HEAD; preserve concurrent and unrelated user changes, use non-forced updates with an expected-head check, and reconcile any conflict before committing. Run the available compile/tests on `main`, record actual results, and promptly fix regressions there. Do not treat a successful compile as gameplay or visual verification. The user's explicit direct-to-main instruction supersedes any earlier branch-only development or merge-after-testing practice. Preserve the normal ZIP installation method and mandatory spreadsheet/checklist updates.

## Texture resolution standard (approved 2026-12-11)

Follow [docs/ART_TEXTURE_STANDARD.md](docs/ART_TEXTURE_STANDARD.md) for all new and revised visual assets: 16×16 ordinary blocks/icons, 32×32 custom equipment default, 64×64 hard maximum per authored tile/sprite/frame/model region. No higher authored detail; preserve procedural geometry/GLSL quality. Check dimensions and UV density during implementation. Reauthor existing noncompliant assets deliberately when touched, not via indiscriminate rescaling.

## Mandatory VeilFX engine rules (user-directed 2026-12-11)

Follow [VEILFX_ENGINE_RULES.md](docs/overhaul/VEILFX_ENGINE_RULES.md) and [VEILFX_SPECIFICATION.md](docs/overhaul/VEILFX_SPECIFICATION.md) for all new or revised VFX. These are binding production rules, including the Divergent Fist floor, 3D-first hybrid coverage, native selective aura/fist bloom, pose tracking, resource validation, bounded rendering and independent accessibility controls. Reuse the shared engine and documented adapters, retain unverified replacements behind explicit gates, preserve existing technique-specific requirements, and continue from the VeilFX progress record. Source, build and manual acceptance are separate. Do not stop independent approved implementation merely because manual testing is pending.

## Move-phase VFX and animation authoring
Follow [VEILFX_AUTHORING_STANDARD.md](docs/overhaul/VEILFX_AUTHORING_STANDARD.md) as a binding extension of the engine rules. Each actual ability phase requires separately editable VFX layers and a player animation clip, reversible originals, tintable templates, bounded PNG/atlas imports and portable move bundles. Source, build and visual acceptance remain separate.
