# Hollow overhaul checkpoint — 0.75.73

Status: Phase 4 in progress. Phase 5 foundation verification is open. True Vasto Lorde remains the gated Phase 6.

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
