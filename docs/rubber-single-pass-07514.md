# 0.75.14 — Single-pass rubber rendering

Previous replacement layer still produced stray geometry. Remove the separate RubberFormLayer registration and submitCustomGeometry calls entirely. A high-priority cancellable ModelPart.compile injection emits the affected native skin/outer cuboid exactly once, with the native pose, overlay, light and color. No skipDraw override or separate armament shell. Gear Four uses skin tint instead of a second mesh and retains native shoulder pivots. Explicit accessory pose evaluation for rubber avatars avoids stale model anchors. Existing mastery, damage, cooldowns, range and registry IDs unchanged.

ModelPart.compile descriptor checked against 26.2 mappings. No Java build or in-game test available here. Verify compatibility with Bendable Cuboids and PAL, skin/overlay/attachment behavior, Gear Four rear view, all reported casts, other players, and first-person restoration. Gear Four material refinement deferred until geometry is stable.
