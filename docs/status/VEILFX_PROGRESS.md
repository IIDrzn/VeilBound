# VeilFX implementation checkpoint — 2026-12-11

Status: IN_PROGRESS. Source baseline observed: 0.75.34 / NeoForge 26.2.0.95 / Java 25. No phase completion or playable artifact claimed.

## Source committed
- Specification: 117e8f5da82a050a4e5902adccc61fc01ad96c45.
- VeilFxGraph: 7b64065f96f6e8d1e459d798584a28fde5754342. Immutable validated graphs, parent references/cycle checks, linear/constant curves, bounded channels, sprite frame and adaptive blend math, material descriptors (not actual GPU materials).
- VeilFxRuntime: 23363493f298e79a106802ca23b9780f2bba2d67. Atomic graph publication, typed in-process events, world reset, instance and particle reservation budgets, expiry, snapshots. Not registered as network payloads or client callbacks. Position updates are not interpolated yet; no owner resolution, replay protection after stop, or late-join synchronization.
- Foundation test main: 37a4fdcc426ece462da6fb67088bfa801f3c75a5. Written, not executed.
- VeilFxJson: 46be1aeacd08fb3df8990e9616229132aefd1014. Version-one decoding, known-field and type validation, publish only after all assets decode. Gson tree parsing does not guarantee duplicate-key rejection; resource discovery/reload hook and parser regression tests outstanding.
- Governing decision and cumulative playtest checklist updated.

## Next integrated work
1. Verify Java 25 build and run foundation checks; add decoder tests and enforce duplicate key rejection. Resolve current resource manager, extraction/submission, player pose and existing shader APIs before adding client adapters. Identify actual aura and Divergent Fist draw paths.
2. Implement resource discovery/reload, client lifecycle registration and adapter for existing visual events; add renderer-independent node asset/material references, phase markers, transforms, interpolated positions, owner tracking, and deterministic event lifecycle. Do not activate graph rendering before equivalent backends exist.
3. Implement render nodes, original animated sprites, geometry/material integration and native depth-aware selective bloom. Validate SSJ and Divergent Fist first; preserve existing renderers, color rules and silhouettes.
4. Continue all transformation auras, representative effects, Studio, and discipline migration. Update skill catalog only when skills affected; no skill changes in this foundation pass.

## Verification
GitHub writes succeeded. No local checkout or Java 25 build environment available in this session (installed JDK 21). No Gradle build, test execution, runtime visuals, benchmarks or shader-pack compatibility checks performed. Existing game renderer and ability registry untouched. See cumulative FX-* playtest checks.
