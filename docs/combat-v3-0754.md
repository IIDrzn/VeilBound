# Combat 0.75.4 — Vanilla-first hybrid

- Custom fighting styles are vaulted behind CombatMode.STYLES_VAULTED. Original classes, all 61 animation clips, saved style selections, and mastery XP remain intact. Style selection UI and custom strike animation playback are hidden/disabled.
- Native melee damage, attack recharge, movement, and swing animations are used. No custom melee replay, attack multiplier, forced immunity reset, or normal-hit style hitstun. The optional supernatural melee clash queue is disabled in this hybrid mode; ability clash systems remain untouched.
- Grounded Shift+M1 at at least 85% native attack strength launches only on a confirmed hit. Dodge pursues the launched target. Native aerial hits refresh suspension; a crouched aerial hit or third aerial hit slams. Existing bounded reaction and escape logic retained. Vanilla attack immunity and cooldown remain in effect.
- Dedicated dodge techniques, guard input, Sonido lock break, and all ability systems retained. Mastery is inactive but persisted.
- Dodge pose uses the full-avatar root for subtle directional tilt, unchanged part positions, modest limb rotations, and smooth entry/exit. Custom joint mesh/reaction overrides are inactive while styles are vaulted.
- Kagune Vault uses the existing four back-attached ordinary Kagune meshes, texture/material, and roots for an 18-tick temporary push-off animation. All tendrils extend opposite the dodge and retract on the player; the detached world-space effect is no longer emitted. Already-active tendrils return to their normal form.
- Source changes only. Compilation, real-time pose alignment, multiplayer launch/pursuit, and visual quality require local verification.
