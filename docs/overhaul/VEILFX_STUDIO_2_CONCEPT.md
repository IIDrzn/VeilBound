# VeilFX Studio 2.0 — integrated visual authoring concept

**Status:** CONCEPT RECORDED / IMPLEMENTATION OUTSTANDING. User direction, 2026-12-12: the existing VFX engine/editor remains impossible to use; add the proposed Studio 2.0 overhaul to the current VeilFX concept in GitHub. This document supersedes conflicting earlier editor workflow choices, not the shared VeilFX runtime or visual quality rules. Read with [technical specification](VEILFX_SPECIFICATION.md), [engine rules](VEILFX_ENGINE_RULES.md), [phase-complete authoring standard](VEILFX_AUTHORING_STANDARD.md) and [progress](../status/VEILFX_PROGRESS.md).

## Problem and objective

The present implementation is an engine with authoring controls attached, rather than a usable visual creation program. The source review found only five connected moves and eleven phase entries at the reviewed checkpoint, many original effects still procedural and opaque to the layer editor, a world-camera viewer rather than an isolated viewport, native-animation sampling requiring manual interaction, a slider rather than a full timeline, property edits that can replace curves, no undo/redo, fragmented screens, experimental HDR bloom gating, and exports that omit original procedural source. These are historical source-review findings, not a guarantee of the latest runtime state.

Rebuild the editor around familiar Blockbench/Roblox Studio and animation-software workflows while retaining the production VeilFX renderer, procedural geometry, adaptive 2D/3D coverage, animated GLSL parallax, genuine emissivity and selective bloom. The editor is intended to become the primary visual creation and maintenance workflow, not a supplementary slider menu. Preserve Minecraft art direction, the actual Divergent Fist quality floor, and each discipline's identity. No third-party proprietary assets or mandatory external editor dependency.

## Unified workspace

```text
+-------------------------------------------------------------------+
| VeilFX Studio 2.0 | Undo Redo | Save / Apply | Import | Export     |
+-------------------+---------------------------+-------------------+
| ABILITY / PHASES  |                           | PROPERTIES        |
| Search technique  |   ISOLATED 3D VIEWPORT    | Position          |
| Divergent Fist    |   Actual avatar and VFX   | Rotation / Scale  |
| Startup           |   Select / Move / Rotate  | Color / Texture   |
| Coating           |   Scale / Orbit / Zoom    | Emissivity        |
| First hit         |   Original / Edited       | Bloom / Parallax  |
| Pending energy    |                           | Curves / Material |
| Second impact     |                           |                   |
| Crimson impact    |                           |                   |
| LAYERS / ASSETS   |                           |                   |
| Core / Streaks    |                           |                   |
| Ring / Shockwave  |                           |                   |
| + Add layer       |                           |                   |
+-------------------+---------------------------+-------------------+
| TIMELINE | Play Pause Loop | Keyframe | Scrub | Frame step         |
| Right arm    *-----------*-----------------*                      |
| Core flash   *----*                                               |
| Streaks          *-------------*                                  |
| Shockwave              *------------------*                       |
+-------------------------------------------------------------------+
```

The schematic is a layout target, not a pixel-exact mockup. F9 and the existing Veil Matrix entry open this workspace. Keep move search, phase navigation, layer hierarchy and assets on the left; a usable central viewport; context-sensitive inspector on the right; and expandable multitrack timeline below. Toolbar carries common document actions. Panels should remain usable at supported Minecraft GUI scales; avoid overlapping controls, truncated essential actions or requiring a second workshop. Advanced graph controls may be an optional view within this workspace.

## Authoring requirements and acceptance

| ID | Required capability | Acceptance evidence |
|---|---|---|
| ST2-01 | Single move-first workspace: searchable catalog, real phases, named selectable layers, clear capability/unsaved state, shared selection and playhead | Open and edit a connected move from F9 without switching editors; unsupported phases explicitly marked |
| ST2-02 | Isolated interactive 3D avatar and VFX viewport with production renderer/rig, neutral environment, orbit/pan/zoom/reset, stable frame scrubbing, original comparison and representative target preview | Player and effect framed independently of world obstacles; same pose/effect at same time in Studio and corresponding gameplay render path |
| ST2-03 | Viewport picking and visible translation/rotation/scale gizmos with numerical inspector; actual entity, limb, weapon, target and world attachment where supported | Selecting, dragging or typing updates the chosen layer only; correct model/world transforms across camera views |
| ST2-04 | Complete editable original layer hierarchy, including native geometry and materials; add, delete, duplicate, rename, hide, reorder, group and reset | Original effect is reconstructed with equivalent default appearance; individual layers can be changed or removed without altering unrelated layers |
| ST2-05 | Contextual property inspector: independent dimensions, position, rotation, color, texture, opacity, emissivity, bloom strength/radius, parallax, distortion, blend/depth, particle parameters and animation timing | Named controls have values before interaction; verified bloom preview needs no experimental flag; editing one parameter does not erase unrelated animation keys |
| ST2-06 | Original neutral/tintable template library and asset browser; file picker for PNGs and animated sprite sheets; atlas/frame/FPS controls and previews | Add a recolored template or imported animation and see it immediately; validate dimensions, resource bounds, and paths under existing art rules |
| ST2-07 | Multitrack timeline synchronized between effects and player motion; play/pause/loop/scrub/step, draggable keys, add/delete/copy/paste, editable interpolation and property curves | Time/phase selections survive view changes; manipulating a key preserves other tracks and does not change authoritative combat timing |
| ST2-08 | Existing native player animations automatically ready to edit on phase selection; selectable visible skeleton, rotation/translation gizmos, individual bone tracks, pose copy/paste and mirror, reset and original comparison | Original motion plays without manual capture; changing a joint at a chosen key previews and persists on the actual rig; preserve unedited motion and recover original |
| ST2-09 | Reversible authoring: undo/redo for all document mutations, persistent drafts across workspace navigation, explicit Save / Apply, dirty-state handling and reset to original | Undo/redo layer, texture, transform and key edits; navigate phases without losing drafts; reopen saved project and recover original |
| ST2-10 | Complete versioned move import/export roundtrip: stable ability/phase IDs, original and added layer definitions, editable procedural parameters or stable versioned renderer references, animation, materials, textures, manifest and dependencies | Export full move including all applicable phases and required assets; import into compatible clean workspace, reconstruct authored appearance, reject invalid bundles without partial activation |
| ST2-11 | Production parity, quality, safety and migration evidence | No duplicate visual route or gameplay change; verified runtime uses the same authored graph/pose and renderer path; maintain separate source, build and manual evidence |
| ST2-12 | Ordinary local developer workflow with validated permissions and verified rendering features accessible without diagnostic/preview launch flags | Ordinary permitted F9 session supports creation, preview, save, export/import; no survival progression bypass; unverified GPU paths remain gated with explicit diagnostics and fallback |

## Template library

| Category | Initial target templates |
|---|---|
| Geometry | Spheres, rings, cones, cylinders, arcs, crescents |
| Energy | Beams, slashes, lightning, energy cores, auras |
| Impact | Shockwaves, flashes, radial bursts, ground rings |
| Particles | Sparks, smoke, embers, energy motes |
| Animated textures | Billboards, flipbooks, sprite sheets |
| Advanced | Distortion, trails, procedural meshes, hybrid 2D/3D effects |

Templates are neutral starting points, not finished discipline visuals. All expose appropriate tint, scale, material, lifetime, motion and attachment controls. Use original assets; maximum authored frame 64x64, nearest pixel-art sampling, atlases allowed. Preserve procedural detail and avoid generic placeholder effects as shipped defaults.

## Data and implementation boundaries

Use one versioned move document containing stable phase IDs, editable graph/layer hierarchy, asset references, material/particle data, timeline channels and player tracks. Keep existing saved projects and additive pose tracks readable. Prefer an explicit versioned conversion rather than destructive rewriting. Original procedural renderers and animation evaluators remain recoverable until equivalent editable representations pass acceptance. Convert native motion automatically on opening its phase where needed; a sampled representation must identify itself, meet fidelity checks and retain native fallback. A phase without a native animation must be clearly identified; do not invent an existing animation.

Use the actual shared render backend and actual player rig in the isolated preview, not a separate mock renderer or duplicated hardcoded scene. Document attachment support, validation and performance limits. Project changes remain local cosmetic edits unless deliberately migrated through the production source workflow. Do not change damage, cooldowns, acquisition, authoritative phase timing, network authority or save compatibility. Import must be bounded, safe and atomic; no executable content, path traversal or implicit writes to bundled assets. Keep experimental GPU features gated until their actual build and rendered acceptance; the finished ordinary workspace must expose verified features without launch flags.

## Reference acceptance workflow: Divergent Fist second impact

1. Press F9; search and select Divergent Fist.
2. Select Second Impact and see all original named layers playing on the shared timeline in the isolated viewport.
3. Select Energy Streaks in the viewport or hierarchy; resize using a gizmo or numeric input.
4. Add a shockwave from the template library and adjust its tint, material and timing.
5. Scrub, compare original and edited, undo/redo, then save/apply and verify actual gameplay.
6. Switch to Startup; automatically open the actual native player animation, edit an arm key, scrub, save and verify the same motion in gameplay.
7. Export the entire move, including other phases and referenced assets, and reimport into a compatible workspace without loss.

No JSON editing, separate workshop or manual animation capture should be necessary. Preserve initial contact, pending energy, delayed impact, crimson variant and hand coating as independent targets. Preserve existing color rules and original defaults unless the author explicitly changes them.

## Delivery sequence and definition of done

Prioritize the integrated editor overhaul before broad new move migration. First inventory original layer/pose source mappings, design the shared authoring state and reversible edit model, integrate isolated viewport + selection/gizmos + timeline + inspector + assets + roundtrip persistence, and prove the full Divergent Fist workflow. Then extend the same architecture to existing connected moves and the remaining catalog in coherent groups. Do not create another parallel disposable engine or mark a move editable solely because it appears in a list. Maintain the atomic requirement ledger, source mapping and cumulative playtest checklist. Source changes, CI/build, actual in-game behavior, GPU performance and user acceptance are independent gates; record evidence separately.

This is a concept and requirement baseline only. No Studio 2.0 feature is claimed implemented or verified by this document.
