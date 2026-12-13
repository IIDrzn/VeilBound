# Hollow overhaul checkpoint — 0.75.73

Status: Phase 4 implemented; Phase 5 automated foundation passed at 06d78d8; manual gameplay/visual acceptance remains open. Additional targeted source fixes below await CI. True Vasto Lorde remains the next gated Phase 6.

| Phase | Current implementation |
| --- | --- |
| 1 — Progression | Hollowfication scroll uses Bala M3, Pesquisa and Hierro M2. The Inner Hollow route remains available. Spirit stages use Full Power Getsuga M4 in place of Hollowfication M4. Existing unlock, mastery and saved stage keys are preserved. |
| 2 — Models | Rank-based Mask assembly, removal and mantle. Incomplete Vasto uses exposed skin and the broken horn at every rank. Rebirth uses a separate skull, white mane and armored torso with a recessed cavity. Both previous awakening sequences remain. |
| 3 — Combat | Primitive Reiatsu hooks, scoped melee poses and server-owned Rebirth pursuit, guard, melee and Cero. Rebirth controls and effects clear on dimension exit. |
| 4 — Techniques and Studio | Existing casts have new muzzle, contact, dual-hand, ward, scan, portal and return effects. Native pressure effects and form reactions have editable original layers. Caja containment has editable shell and seam layers. Sonido has independently authored departure, travel and arrival layers for each existing Hollow form. Finish transformed release, aftermath and pose coverage, including Hierro armor and Garganta portal authoring. |
| 5–7 — Verification and True Vasto | Check the production effects, client/server controls and saved progression before implementing the SSS form, its wish, Absolute Reiatsu, Hollow Instinct and eleven Supreme techniques. |

Development client smoke tests passed for world load and rejoin, Creative unlocks, binding and rendering all three forms, Rehearsal attacking a nearby Husk without input, and creative recast restoring Matrix input. Ordinary Cero also accepted its cast. Full technique, networking and survival progression acceptance remains open. Smoke-test frames are in the disposable client's screenshots folder under build/hollow-07573-playtest.

Build passed with Java 25 for Minecraft 26.2 and NeoForge 26.2.0.95. The versioned artifact is build/libs/veil-bound-26.2-0.75.73.jar. VeilFX and its linked regression suites passed, along with the package check. The new Caja seal and Sonido profiles passed automated checks. Their appearance has yet to be checked in game.

Use HOL-73-01 through 04 in [the cumulative checklist](PLAYTEST_CHECKLIST.md). Spreadsheet source rows updated in BALANCE_REGISTRY.csv. Excel workbook export is outstanding.

The next implementation step is to bind authored form-specific effects to the existing real technique events and finish the foundation verification.

## Continuation — source only

- Pesquisa now sends the exact resolved detection radius in its private visual packet and renders a sparse expanding three-dimensional boundary with separate native ink/flow layers; Studio uses representative M3 radii. Target filters, sorting and the 64-target cap are unchanged.
- Hierro snapshots its damage multiplier, rejects a stale guard before damage resolution, and cancels its active guard when the captured form/mask state no longer matches. Incomplete and Rebirth have distinct native formation and contact phases, plus beveled model-attached plating. The persistent plating itself is not yet editable in Studio. No spell/effect registry IDs were changed.
- This continuation has not been compiled or tested in Minecraft. The last verified build remains 0.75.73 at 9c972263. Phase 4 remains open; do not advance True Vasto or claim the visual quality floor has been verified.

- Bala continuation: transformed casts now launch a three-shot sequence at 0/3/6 ticks, snapshot launch direction and base power, share the original activation's PvP budget, and award hostile-target mastery at most once. Pending releases are canceled on owner/form invalidation. Each projectile carries its original form tag and uses a distinct Studio flight phase with dark shell, animated currents and directional trail; ordinary Bala retains its prior rendering. Added phase routing assertions (not yet executed). Full per-form muzzle/contact authoring and emissive/material acceptance remain open.

- Added ten independent form-specific release/impact phases for Bala, Cero, Gran Rey and Point Blank Cero. The native ink/flow geometry uses resolved event anchors, curved layered rings and detached filaments. Delayed Bala, Cero and Gran contacts use the originating profile; Point Blank uses its resolved finisher profile. Fixed transformed Bala's procedural opacity after removing its billboard. The main transformed Gran charge/beam, Cero Doble and Point Blank beam remain open. Added routing regression assertions; unbuilt and unrendered.

- Gran Rey Cero: added distinct Incomplete and Rebirth charge/release origins, preserved across attached charge interpolation and delayed beam release. Transformed charge uses crimson/ink intake, expanded form-specific arc density and a larger formation; transformed release adds a deforming dark shell, independent helical ribbons and pressure filaments around the existing animated depth core. The ordinary blue renderer, health cost, damage, terrain budget and collision path are unchanged. Four new Studio phases reuse the existing cast motion and separate native geometry/depth. Source only; build, shader appearance and emission verification remain pending.

- Cero Doble: appended separate Incomplete and Rebirth visual origins; both hand charges and both continuous beams now have independent projects (eight phases). Server-sent normalized sweep progress drives authored timing; signed resolved width preserves hand identity without visual radius guessing. Existing charge/rotation/recovery, shared hit set and terrain budget remain. Added form-specific hand charge shell, spiral ribbons, pressure rings and depth material. Preview follows the existing hand formulas and sweep angle. Source only, not compiled or rendered.

- CI on dc181f6 compiled production and test Java, packaged the JAR and passed the preceding linked regression tasks, but failed `veilFxTest` because the transformed Bala graph still contained a non-rendering artwork layer. Removed that dead default node rather than weakening the assertion; also corrected the Doble assertion to use `sampleScale` and aligned the preview rotation direction with server yaw. Latest CI has not yet been confirmed green.

- Cero and Point Blank Cero: retained existing Cero and horn-charge projects, aligned the Incomplete visible release with its forward charge focus without changing gameplay collision, added curved crimson shell currents and selective core/ring emission replay. Rebirth horn Cero sends a transformed contact at blocked endpoints. Point Blank now carries independent form tags while preserving the ordinary -6 lifecycle, uses distinct short compressed 3D beams with separate core, shell and pressure-ring projects, and preserves existing damage/finisher logic. Added two Studio phases and regression assertions. No runtime or visual quality claim.

- Persistent Hierro and Garganta Studio integration: three form-specific model-attached armor phases with separate original plate/edge nodes, normalized live guard lifetime and player-model preview; three real Garganta block-renderer aperture phases (opening, stable, closing) with independently scoped outer/inner GLSL lens geometry, using the same live renderer for Studio preview. No teleport or guard gameplay changes. Synthetic client-only origins are appended and do not alias old payloads. This is source implementation; build, native picking, in-game visual checks and gate lifecycle tests remain open.

## Phase 5 — automated foundation and targeted follow-up

GitHub Actions run 49171650363 at 06d78d847dd48b293695c94c37b4a7567a3dfde7 completed successfully on December 13, 2026. Logs confirm compileJava, jar, celestialPackageCheck, compileTestJava, heianChainTest, sandevistanTest, shrineVisualStageTest, slotProgressionTest, weatherCycleTest and veilFxTest; BUILD SUCCESSFUL. This is a CI-packaged artifact, not evidence of a local Minecraft launch or an uploaded downloadable JAR. The 0.75.73 development client smoke remains the earlier manual checkpoint. Updated all affected skill evidence rows in BALANCE_REGISTRY.csv; Excel export still outstanding.

Follow-up source changes: cancel pending Bala releases if the mask, equipped ability or magic/control eligibility changes; render transformed Bala core/trail and transformed Gran/Doble depth core in selective baseline emission passes without emitting their dark shells. Existing native layer controls remain scoped. Latest CI and in-game shader/brightness/picking acceptance pending. Do not claim the visual floor from compilation alone.

Next: complete remaining targeted checks, then implement approved SSS True Vasto Lorde from the current Codex-ready specification, not the obsolete defeat-triggered True Vasto label. Exact eleven Supreme technique definitions and wish/instinct mechanics must be recovered before adding new gameplay IDs.
