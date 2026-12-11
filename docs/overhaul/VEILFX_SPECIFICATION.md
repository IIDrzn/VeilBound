# VeilFX — technical specification (approved direction, 2026-12-11)

Status: IN_PROGRESS. Baseline observed on main: build.gradle 0.75.34, NeoForge 26.2.0.95, Java 25. This is a rendering overhaul, not a gameplay redesign. Existing SpellVisuals, MagicClient, MagicNetwork and other renderers remain authoritative until individual replacements pass acceptance. No registry IDs, saves, progression, damage, cooldowns or server authority changes. No external Photon/Specter dependency or proprietary code/assets. Respect AGENTS.md and ART_TEXTURE_STANDARD.md (64x64 maximum authored frame, nearest sampling; atlas packing allowed).

## Architecture and contracts

| ID | Requirement | Acceptance |
|---|---|---|
| FX-01 | Versioned resource effect graphs, stable namespaced IDs, parent-child transforms, typed nodes; validate finite values, bounds, missing references and cycles; atomic reload; retain last good graph | Malformed graph cannot crash or replace valid graph |
| FX-02 | Geometry nodes: existing procedural shells, spheres, beams, ribbons, articulated meshes; 3D-first, not 3D-only | Shape remains readable at all angles |
| FX-03 | Animated sprite sheets and sequential frames; oriented, horizontal, vertical and camera-facing quads; smooth adaptive blend using view direction, no discontinuous switching | Orbit camera incl. overhead and axial views, no disappearance/flicker |
| FX-04 | Material descriptors: alpha/additive/dark non-additive, depth policy, emissive intensity, animated GLSL parallax and UV distortion; preserve silhouette and discipline palette | No generic recolored placeholder or loss of material detail |
| FX-05 | Native selective bloom, no shader pack required: depth-aware visible emissive extraction, multi-resolution blur, composite with unmodified scene; separate radius/intensity; HDR or explicit emissive mask; off/low/medium/high options, slider and safe fallback | SSJ, other transformation auras and Divergent Fist glow beyond contours without washing out player or dark detail; no glow through opaque terrain |
| FX-06 | Deterministic lifetime curves: constant/linear first, then cubic and gradients, seeded variation; evaluate fractional tick; independent width/height/depth and emissive/alpha channels | Smooth animation independent of FPS |
| FX-07 | Emitter modules: bursts/rate, bounded counts, local/world simulation, follow/orbit/converge/repel/noise/spiral/trail/terrain sampling, sub-emitters with depth cap | Controlled density, reproducibility, cleanup; no terrain mutations from renderers |
| FX-08 | Typed start/update/stop events with instance ID, effect ID, owner/target, world, seed and server timing; lifecycle handles duplicates, expiration, stop, unload, disconnect and dimension change; no server entity for cosmetic-only effects | Multiplayer/late join correct; no orphan visuals |
| FX-09 | World, entity, animated bone and weapon attachment; first/third-person pose-aware tracking; resolve transform per render extraction, not approximate hand coordinate; interpolate motion; handle missing owner | Fist coatings, charge and weapon effects track actual pose |
| FX-10 | Ability timeline: activation/charge/release/travel/impact/recovery, explicit event markers synchronized to existing authoritative animation/gameplay; interruptions cancel relevant layers | No change to hit timing or state; no duplicate effect |
| FX-11 | Rendering backend aligned with NeoForge extraction/submission, immutable frame snapshots, bounded instance/particle budgets, conservative frustum bounds, LOD, atlas/material batching, correct depth and transparent sorting; no unbounded per-frame allocations | Stress profile and compare frame time; no performance claim without measurements |
| FX-12 | Cinematic compositor with compatible effect layering, priority and interruption; independent reduced flash, reduced motion and shake-off controls | Settings effective; no mandatory flicker |
| FX-13 | Developer-only Studio: layer tree, timeline scrubbing, curves, pose/camera preview, material/bloom controls, diagnostics, save/reload original assets; safe path and validation | Iterate visuals without recompilation; no survival progression bypass |
| FX-14 | Production migration: original art (16/32/64 px frames), per-discipline shape/material language, Divergent Fist visual floor; existing renderer retained until verified replacement, mutually exclusive routing | No visual regression, duplicate drawing or silent missing effect |

## Runtime separation
Common immutable graph/curve/event data must not load client classes on a dedicated server. Client resource loading validates graph versions, node budgets, references and numeric ranges before publishing immutable definitions. Instance state is client/world scoped. Resource reload either swaps a validated snapshot or keeps prior definitions and emits actionable diagnostics. Existing MagicNetwork.Visual and SpellVisuals replay are adapter candidates; do not invent packet registrations or replace them without examining the actual source. Use typed API rather than command dispatch. Network payloads carry gameplay-approved visual parameters only; rendering cannot authorize gameplay.

A graph contains schema version, effect ID, duration or explicit looping, attachment, ordered layers/nodes with parent references, per-node renderer/material, transform and lifetime curves, bounded emitter and optional phase markers. Curves use normalized lifetime [0,1], sorted unique keys, finite values, clamped endpoints; render interpolation uses fractional tick. Adaptive planar coverage may use abs(dot(normal,viewDirection)); blend smoothstep between configurable thresholds, compensate with supplementary billboard rather than removing physical geometry. Validate vector normalization and zero-length inputs.

## Bloom and material policy
Use a distinct emissive contribution, preserving original non-emissive contour. Extract only visible designated luminous surfaces, blur at reduced resolution with quality-dependent passes and composite; restore render state, resize/release targets and handle reload/device failure. Bloom is not full-bright, additive blending alone, or dynamic world lighting. Shader pack compatibility requires testing; fallback keeps existing materials and reports unavailable bloom. No claim of bloom until render path is wired and tested. Aura width independent of height. Cursed Energy color follows existing player state including Disgraced Marks; Divergent Fist idle coating and separate initial/delayed impact pulses remain distinct. Aura bloom is mandatory for all transformation aura profiles, not only SSJ.

## Migration order
1. Integrated foundation: immutable curves, graph schema/validation, lifecycle, attachment contract, render adapters and budgets; original renderers remain unchanged initially.
2. Native material/bloom and hybrid sprite renderer: first prove SSJ and Divergent Fist without replacing their existing silhouettes, then other auras. Preserve dark material contrast and color rules.
3. Representative effects: LSSJ charge, Kamehameha, Purple/Blue/Red, Spirit Bomb (reduce particle clutter), Black Flash, Dragon Fist, Garganta, Final Explosion, Ki Burst Step, Divine Scythe/Ki Blade.
4. Studio and diagnostics; use same graph runtime, no separate preview-only renderer.
5. Migrate remaining disciplines in groups, preserve accepted visuals, update balance catalog when skills affected and cumulative playtest checklist. Retain fallback until source/build/manual evidence; no duplicate active render path.

## Acceptance / progress
Build/source/manual acceptance are separate. Record actual commit and build output. Check first/third person/observer, side/overhead/axial camera, night/day, opaque occluders, resource reload, world switching, multiplayer late join, interrupted cast, multiple simultaneous auras, low quality and shader pack interactions. Compare GPU/CPU frame time and peak instances to baseline; do not assert performance gains from design alone. No completed phase until required implementation and build succeed. Initial foundation implementation is not a rendered feature and must not be marked as such.

## Binding development rules
[VEILFX_ENGINE_RULES.md](VEILFX_ENGINE_RULES.md) codifies the engine-wide production requirements and workflow pursuant to the user's 2026-12-11 direction. All future work follows these rules; outstanding capabilities remain tracked separately in the progress record.
