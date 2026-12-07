# Veilbound combat animation authoring — 0.74.0

Open `animation/veilbound_player.bbmodel` in Blockbench (Bedrock model project).
The model has body/root, head, torso, articulated upper/lower arms and legs,
and item sockets. It is a classic-width authoring rig, not the live player skin.
The project contains all 41 clips and the bone names required by the exporter.

## Edit an existing animation

1. Open Animate mode and select a clip by its stable name, e.g. `cursed_energy_2`.
2. Edit the shoulder/hip rotation and the child `*_bend` rotation separately.
   Keep X as the native bend axis. The exporter reverses the X sign for the
   Y-up editing rig. Keep keyframe times within the clip; use 20 fps snapping.
3. Save the .bbmodel. Edit `animation/combat_metadata.json` if you want to
   change the normalized impact marker, damage multiplier, route or mastery gate.
4. From the project root run `python tools/export_combat_animations.py`.
   This writes `src/main/resources/assets/maxmod/player_animations/veilbound_combat.json`.
5. Rebuild and use the normal project ZIP merge workflow. The server and
   clients must use the same shipped JSON and protocol 86. No separate installer.

## Add another normal combo clip

Duplicate a clip in Blockbench, assign the next unused numeric ID for its style
(e.g. `unarmed_10` with the initial 0.74.0 assets), and create an entry in
`animation/combat_metadata.json` with `route: "normal"`, `mastery: 0`, `hit`
between 0 and 1, `damage` between .1 and 2, plus boolean `kick` and `primary`.
The server derives normal ordering from the numeric slots, retaining old IDs.
The six named mastery routes are single slots, not additional base attacks.
Do not rename or delete existing slots. For example, a custom new normal clip
becomes part of the base chain after the previous last normal clip; the previous
finisher is now an intermediate attack. All clients and the server require the
new built artifact. Arbitrary new route types require code changes.

## Local inspector

Veil Matrix > Fighting Style > Animations. Cycle style and clip, play/pause,
loop, step in 5% increments, and select .25x/.5x/1x/1.5x/2x. The 2D projected
articulated schematic is not a full textured 3D preview. Yellow timeline marker
is contact phase; the selected clip's resource is sampled directly. A client
resource pack with the JSON at the same resource path can preview cosmetic
changes; use F3+T to reload PAL and then the inspector Reload control. The server
does not accept combat timing or damage from client resource packs.

Run `python tools/export_combat_animations.py --check` for a round-trip data check.
Blockbench opening and export behavior, PAL playback, native deformation, actual
held-item transform and resource reload still require runtime verification.

## 0.75.0 Combat V2
All four styles include five new air routes. Shift + M1 while grounded chooses launcher. Dodge after a confirmed launch follows that target, then M1 attacks the same target in the air; Shift + M1 finishes early. Normal M1 after two air hits selects the finisher. The launcher and air chain do not require mastery. Metadata adds `reaction`, `stun` (ticks), `lunge` (blocks), `cancel` and `defend` (normalized clip fractions). Pursuit is movement-only, so its nominal impact marker is not used. Preserve one clip for each named route. Use exporter after edits, rebuild client/server together (protocol 87). Prior sneak mastery inputs are remapped to sprint opener and sprint finisher; signature is sprint + airborne finisher outside the pursuit chain. Full runtime and Blockbench verification pending.

A dodge pressed up to four ticks before launcher contact is buffered. Heavy wall collision may rebound once within the existing stun budget. Launch/pursuit/slam have distinct procedural effects. The pursuit has no damage event. The existing lock-on can be used for aiming; subsequent M1 still requires the launched target to be a valid native attack target.
