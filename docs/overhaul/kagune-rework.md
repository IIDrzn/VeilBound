# Kaneki-inspired Kagune rework

## 0.75.56 — Unobstructed Kagune view
- Removed the dedicated Kagune HUD draw call for all forms, including form name, sanity, instability text, Refinement and Dominion meters. Resource synchronization, gameplay, anatomy feedback and Matrix technique names remain unchanged. Other HUDs and vanilla hunger remain unchanged. No network change.
- 0.75.55 CI passed; runtime visual verification remains outstanding.

## 0.75.55 — Refined chaining and morph
- Claw M1 carries the confirmed native combo index into alternating lateral sweep arcs and a wider third sweep; shift slam unchanged. Base recovery 12 ticks. 
- A reversible 16-tick shared-path transition splits the Claw stalk into four tendrils and contracts them back into the palm. No stance-switch spawn reset. Attacks may interrupt the cosmetic morph.
- Blood Tendrils suppress inherited blue pursuit, unarmed contact and positive water-lash/draw effects; actual organic attacks remain. Other forms and water effects unchanged.
- Dragon balance unchanged: base SSS budget 20, but autonomous remote damage and 120-block network are additional utility not captured by stat chart. Cross-form runtime balance testing outstanding.

## 0.75.54 — Dominion expansion
- Node and pending-seed caps 15; Collective requires 15 established nodes and spends them. Existing stage thresholds 3/5/7, starter nodes, lifetimes and damage unchanged.
- Owner/node retention and seed eruption range 40 → 120 blocks; node acquisition and attack radius 9 → 27; Dragon-only lock-on 28 → 84. Seed visual position refresh every three ticks instead of ten. Long-range locked Impale can activate valid remote nodes without extending the direct attack hitbox. Ordinary lock-on range unchanged.
- HUD and packet resource limit support all 15. Remote visuals explicitly reach owner outside the ordinary broadcast radius. No force-loading chunks or bypassing protection/visibility. Protocol 129; build/runtime verification pending.

## 0.75.53 — Anatomical Refinement and Kagune Dominion
- Four Refinement segments from confirmed native heavy/air finish, perfect guard, pursuit and confirmed post-switch combo hit. Two reduces M1 recovery; three increases reach; four consumed by next accepted Vault/Impale/Barrage. Six enhanced techniques, independent VeilFX phase IDs and anatomy keys, stance morph, resource HUD/Matrix. No new spell IDs.
- Eight established Dragon nodes, up to three starter positions along actual one-time entry route, four-second target seeds and twenty-second ground nodes. Sword heavy and Dragon offensive techniques seed targets. Nodes assist Vault/Impale/Barrage from three; at five remote impact increases. Barrage partitions remote nodes into three successive waves with one shared remote damage budget and refreshes participating nodes. Impale only converges on the selected target from valid nodes. Shift+cast on alternate-bound Dragon slot activates Collective Manifestation at eight. Regular alternate switch unchanged.
- Procedural node/growth/connection and remote blade meshes; no persistent world corruption. Protocol 128. Source only pending build/runtime acceptance. Morph geometry is an initial blend, not a fully authored topology transition.

## 0.75.52 — Claw palm and movement regression
- Claw model-space palm direction is +Y (down) for idle/attack/slam; guard blends toward torso, not toward the sky. A stable fallback handles nearly vertical wrist axes. Jump animates the native appendages.
- Space spring is routed on ground or in air for non-traversal Kagune forms, once until landing. The four designated traversal stages still hold Space for supported 3D movement; legacy alternate Blood no longer silently replaces the stage's Space action. Water keeps airborne-only boost. Space+Alt does not send an extra jump packet.
- Confirmed shared dodges and pursuit cancel active Kagune attack sequences, release the guard and suspend terrain traversal for the dodge duration; placed traps and Dragon marks persist. Vault retries the intended safe directional path if surface-assisted trajectory is blocked. No bypass of cooldown, stun, or collision checks.
- Design direction accepted conceptually: Anatomical Refinement and Kagune Dominion. Keep Dragon Burrow as its one-time transformation entry; starter nodes may come from that entry, but replenishment should come from normal Dragon stance play rather than a repeated transformation. Both new mechanics remain design-only.
- Previous 0.75.51 CI passed. Runtime and current build verification outstanding.

## 0.75.51 — Psychological Descent
- Blood/Centipede retain existing sanity loss, mastery gates and anatomy thresholds. Added tiered Minecraft food exhaustion, capped combat food recovery (1 point per 30 ticks; bite 2 per 12 ticks), blocked normal food use while manifested, heartbeat, progressive organic fraying, and short low-sanity combat interruptions (8–12 ticks, minimum 80-tick gap). No involuntary targeting. Creative exempt from hunger changes. Recovery begins after eight seconds out of combat: 1 sanity/sec or 2 guarding. Refined and Dragon retain mastered anatomy without sanity penalties.
- Refined Tendrils close within five blocks use whip attacks, beyond use terrain travel. Valid lock-on targets selected directly; delayed ground attacks revalidate and follow the lock at emergence. No through-wall or out-of-range guaranteed hits. Existing right-click trap preserved.
- Claw Impale uses attached capture/lift/release; Barrage receives four different claw trajectories with delayed contact frames. Refined whip packets encode target and appendage for actual interpolated attachment. Default Centipede mask now uses continuous curved face bands, swept cheek and orbital ring rather than separate pyramidal face plates. Timings/ranges provisional. Protocol 127. Source only until CI and visual testing.

## 0.75.50 — combat and visual feedback
- Normal Kagune M1s explicitly route confirmed hits through the shared native light/light/heavy combo and aerial routes. Sword M1 uses three distinct shoulder/torso arcs with 12-tick recovery.
- Dragon blade pulses originate at alternating tendril anchors instead of the eye; existing delayed seed logic preserved. Claw right-click directly guides a captured entity through lift and slam, and renders its palm at the actual interpolated entity position. Protocol 126 carries full entity IDs in the motion limb field.
- Centipede I propulsion uses a continuous tail arc. Refined tendril strike/impale/pillar/barrage visuals dive into terrain; actual grounded contacts emit existing underground tunnel and eruption effects. Half-mask rebuilt with a longer asymmetric shell and single recessed red eye.
- Native evolved mesh uses an atlas-bounded GLSL relief pipeline, with stronger ray-shifted depth sampling on layered tendril materials. Actual shader compilation and visual acceptance require the development client.
- 0.75.49 CI passed. 0.75.50 is source-only until CI and runtime verification.

## 0.75.49 — technique variants
- All eleven form/stage identities map to the existing Vault, Impale and Barrage spell IDs. Matrix labels and descriptions follow the live stage.
- Vault uses individual form propulsion, collision-checked surface assistance and existing dodge accounting. Impale uses a server-side target sequence with contact, launch/reaction and form-specific ground/advance mechanics. Barrage uses bounded individual pulse sequences, shared PvP budgets and sequential terrain/blade effects. Dragon seeds share one pending mark per target per owner.
- Thirty-three VeilFX phase IDs use the authoritative variant visual code, independent pose projects and existing Studio preview. Variant-specific anatomy profiles (schema 8) now inherit the base form until saved; the advanced Studio's Kagune anatomy preview opens the selected variant, with independent spline points, limb parameters, materials and player keys. Existing schema 1–7 imports remain supported. Per-variant sound-track authoring and arbitrary time-keyed appendage motion tracks still require further editor integration. No new unlocks or spell IDs.
- Timings/damage provisional. Test actual hit cadence, contact, pose and network behavior in game. 

## 0.75.48 — stance controls and Kakuja
- Empty-main-hand right click uses authoritative form secondary; H remains guard. One tendril poke; four/four large leap and landing slam; six whip pulses; Centipede I area sweep, II leap slam, III pounce with modeled bite effect; claw bounded pull/capture; refined tendrils ground trap; Dragon guard six ranged blade pulses and Sword wide sweep. Dragon secondary successful hits schedule a target-following eruption 80 ticks later while the form remains active. Cooldowns/damage provisional.
- Shared PvP hit budgets, target restrictions and CombatFlow launcher/slam for Kagune M1; Water unchanged. Space extended movement for four large, six frayed, refined four and Centipede III; nearby collision support, wall climb and overhead support, client ray-resolved foot contacts. Contacts are not persistent world-space IK anchors.
- Lateral sword rest, explicit claw palm orientation, claw jump push pose, asymmetrical dark Kakuja carapace with pointed cheek and fullbright red eye. Custom mask fallback retained. Protocol 125. Runtime verification outstanding.

## 0.75.47 — live feedback corrections
- Sword idle and M1 were overwritten by FormMeleePose at the final PlayerModel hook, while right-click guard bypassed that generic override. Apply the actual arm-sword pose after generic form bracing; the shoulder rests at 45 degrees, with a forward pitch, and normal M1 uses an eight-tick shoulder/torso swing. Authored tracks remain available.
- Multi Sword normal M1 advances one sword at a time through all six; Centipede II/III alternates its two segmented tails per M1. Barrage retains independent multi-limb timing. No new damage or balance changes.
- Blood now manifests one frail tendril at full sanity, four at M2/75, four larger at M3/50, and six short fraying tendrils at M5/0. Final tendrils are .96 native width and .58 idle length, replacing the previous eight-limb form. Four Fold Guard is retired as a progression stage; manual guard remains. HUD and Studio use shared stage names. Protocol 124.
- Source only pending CI and actual visual acceptance.

## 0.75.46 — live feedback follow-up

- Blood starts with one tendril at every mastery. At M2/75 sanity, eight fine frayed strands; M3/50, four full tendrils; M4/25, four-fold braced silhouette; M5/0, eight full tendrils. The existing manual guard and damage values are unchanged. Protocol 123 is required because stage IDs now represent anatomy rather than raw counts.
- Sword Form uses an outward 45-degree shoulder roll and forward clearance pitch; server motion drives shoulder, torso and first-person movement. Multi Sword and multi-tail Centipede use staggered per-appendage clocks. Refined Claw crouch-M1 uses an overhead slam pose with unchanged hit budget.
- Default Centipede mask is now an original angular dark lower-face mask with an asymmetric covered eye and metallic zipper motif, retaining the custom-mask fallback.
- Source changes only until CI and live model/animation checks. Verify blade clearance at rest and across the swing, six distinct sword arcs, two independent tail arcs, combined tail/tendril sequence, mask fit and all five Blood stages.

## Current combat and progression revision

This revision replaces anatomy selection and Advanced Control in gameplay. The existing Kagune Studio, imported assets, profile files, and cosmetic preview remain available. World saves retain learned techniques and mastery. A legacy Complete Centipede preset or loadout binding becomes a normal Centipede binding.

- Blood Tendrils start at full sanity. M1 and M2 have one tendril, M3 has two, M4 has three, and M5 has four. At zero sanity, all ranks manifest eight.
- Centipede starts with one segmented tail. M3 opens the second tail at 60 sanity. M5 opens the combined stage at 25 sanity, with both segmented tails and four Blood Tendrils. Combat can advance a form during the same activation.
- For Blood Tendrils and Centipede, a landed Kagune strike drains six sanity once per attack. Qualifying incoming combat damage drains eight. This pressure drains another three per second for up to five seconds. Empty sanity changes the available form without forcing a shutdown.
- Refined Kagune unlocks at Centipede M5 as an SS form. Sneak-cast toggles claw and long-tendril stances while active. Long-tendril sneak attacks raise an aimed spike. Its alternate Impale places a temporary tunneling trap. Centipede remains S.
- The SSS Dragon unlocks through a Super Shenron wish at Refined Kagune M5. Its 32-tick awakening attacks along an approved, collision-checked ground route before emerging in Multi Sword Form. Sneak-cast switches between Multi Sword Form and Sword Form. The route and attacks leave terrain intact. Refined and Dragon use existing persistent form recovery.
- Kagune Barrage, Vault and Impale use the actual stance. Barrage shares one PvP budget across its repeated strikes or pillars. Dragon startup, travel and emergence have separate editable VeilFX phases.

**0.75.43 — IMPLEMENTED — AWAITING USER TESTING.** Gradle packaging, sanity and progression tests, VeilFX foundation and generated-resource checks passed. Existing Technique and Effect ordinals were preserved. Use matching builds on client and server (protocol 122). The build is `build/libs/veil-bound-26.2-0.75.43.jar`. In-game checks are KAGUNE-01–05 in [the playtest checklist](../status/PLAYTEST_CHECKLIST.md). The catalog CSV includes all current spell IDs. Excel export remains outstanding. The next step is to apply gameplay, artwork, or balance feedback from those checks.

### 0.75.44 visual revision

**IMPLEMENTED — AWAITING USER TESTING.** Gradle build, VeilFX foundation and packaged-resource checks passed. Development JAR is `build/libs/veil-bound-26.2-0.75.44.jar`. Keep matching client and server builds. Next step is in-game acceptance of the revised silhouettes, live transformation and hand tracking.

- A thick single Centipede arches overhead and forward. Its bend, armored segments and paired hooked legs move together. Complete Centipede opens two darker armored limbs and four crimson tendrils from the lower back during a 24-tick reveal pose. The native pose uses the stage-change clock for live players and Studio and leaves player input unchanged.
- Refined Claw Form has two arched limbs ending in three curling talons and an opposing hook. Refined Long Tendril Form retains four independently animated Rinkaku tendrils with longer reach on the idle mesh. Both share the existing Refined profile ID. Studio can preview either stance.
- Multi Sword Form uses three pairs of back-mounted swords with faceted crossguards. Sword Form joins the torso and actual dominant arm transforms to carry a cuff and an oversized blade. The same cuff and blade render on the native first-person arm outside the map and item-use poses.
- The renderer reuses the native Kagune and VeilFX material paths, with an original eight-tile chitin atlas and separate emissive channels. Existing custom art profiles retain their legacy layered renderer, also available for comparison in Studio for the advanced forms. Playtest KAGUNE-06–09 for visual approval. The catalog CSV is current and the workbook export is outstanding.

### 0.75.45 playtest corrections

**IMPLEMENTED — AWAITING USER TESTING.** Gradle assembly, the VeilFX foundation checks including Sword Form pose sampling, and packaged-resource checks passed. The development JAR is `build/libs/veil-bound-26.2-0.75.45.jar`. Next check the actual swing clearance, silhouette and texture in-game.

- Refined Claw Form manifests a single large three-taloned claw on the dominant side. It curls on strikes and follows the existing guard and vault poses.
- Centipede has a wider forward hook, overlapping beveled plates, smaller paired legs, and a solid terminal stinger. The shell uses the same 16px material tiles as Refined and Dragon, with separate animated seams. The segmented mesh follows the active limb paths through guard, Vault and Impale. Imported shell textures retain the layered compatibility renderer.
- The default flesh map has a 32px fiber pattern with deep maroon folds and scarlet highlights. Blood Tendrils at zero sanity have eight independently posed, thinner limbs and three animated tapered strands per limb. Studio can preview the eight-tendril state by setting the Rinkaku sanity slider to zero.
- Sword Form builds the blade along the forearm axis and holds the arm sideways. The native rig uses a windup, slash or thrust, and recovery. First person applies the same motion envelope to the held-item and arm transforms. Damage, timing, progression, network messages and the Multi Sword Form geometry remain unchanged.
- Runtime visual review for this revision is tracked in KAGUNE-10–12. The CSV includes the revised techniques. Excel export remains outstanding.

The entries below record the earlier implementation and visual-authoring history.

This specification supersedes the appendage-count and M5 visual-exemption portions of the older Blood overhaul. It does not replace Blood Vitality or introduce universal energy.

## First source pass
- Preserve BLOOD_TENDRILS and CENTIPEDE IDs, unlocks, mastery, existing damage budgets and trial.
- Blood Tendrils: M1 two limbs, M2+ four. Centipede: M1 one segmented limb, M2+ two; M4 alternate manifests two segmented limbs plus four ordinary tendrils. Existing M5 players retain the alternate.
- Sanity = 100 - mental drain. Drain accrues every second while manifested, persists across casts/logout, recovers while not manifested at three points per second. Mastery reduces accrual; 100 ends the form. Rates are provisional. Water tentacles are excluded.
- Tracking packets carry anatomy, drain and elapsed manifestation time. Client mesh deformation and screen grading consume the same drain state; screen intensity respects existing client options. Protocol revision 97 requires matching client/server.
- Staggered appendage growth and retraction are source-level geometry animation, not completed unique player summon poses.

## Remaining
- Independently selectable unlocked anatomy stages, Black Reaper, One-Eyed King, Post-Dragon, unique summon/retraction poses, procedural mask/material variations, VeilFX phase and sanity preview editing, optional audio, balance and accessibility tuning.
- Dragon/Supreme Evolution requires separate approval.
- Compile, verify M1/M2/M4/M5 migration, local/remote tracking, death/logout/transfer, first-person guard counts, summon/retraction, no water regression and screen-effect settings in-game. Source commit is not runtime evidence.

## Second source pass
- Normal cast anatomy selection via /veil kagune auto|rinkaku|awakened|partial_centipede|centipede; validates existing unlocks and mastery, only while inactive. Complete Centipede stays the M4 alternate. Matrix selector remains pending.
- Five stage-specific screen grading profiles, fixed peripheral patterns without flicker; existing accessibility scale applies to both grading and summon vignette.
- Stage-specific player summon/retraction pose blending, per-appendage growth widths, partial mask coverage driven by drain, summon sound pitch variations and active sanity HUD. Existing textures reused; new full Kakuja anatomy and editable animation timelines remain pending.
- Later Kaneki forms remain pending, as do VeilFX integration and runtime verification.

## Third source pass
- Shared stable anatomy table; Black Reaper (4), One-Eyed King (6), Post-Dragon (8) unlock as optional normal Centipede cast selections. M5 unlocks Black Reaper; 15 qualifying advanced-control credits unlock King; 40 unlock Post-Dragon. Credits from successful hostile-mob Centipede strikes in advanced forms, once per 400 ticks, excluding creative/spectator/simulated/training dummy contexts. Black Reaper cannot train past 15. No new spell ordinals; M4 alternate remains Complete Centipede.
- Commands /veil kagune black_reaper|one_eyed_king|post_dragon|progress; choices persist and are checked at cast. Advanced-control thresholds and recovery/power/drain profiles provisional; later forms do not get a raw damage increase over Complete Centipede. King holds drain, Post-Dragon recovers it during the form.
- Advanced appendages have distinct procedural fan profiles and movement responses, with stage-specific screen grading and upright summon poses. Correct ordinary upper/lower limb selection, first-person advanced guard coverage, and old centipede mask exclusion from advanced stages. No new textures, genuinely adaptive topology, unique combat animation assets or Matrix/VeilFX stage selection yet.
- Earlier compile passed; this pass requires compilation and runtime review.

## Fourth source pass
- Matrix Techniques and Codex open a Kagune forms selection panel. Server publishes unlocked mask, both normal-cast preferences and advanced-control credits on login/mastery/selection. Choice packet uses the existing authoritative selection checks; Complete Centipede stays the alternate. Protocol 98 requires matching versions.
- Initial procedural body-attached Kakuja back plates expand with drain in Centipede forms and during guard in King/Post-Dragon. Uses existing chitin texture; full masks/armor and dynamic topology remain incomplete.
- Correct stale Codex mastery text. Previous third-pass compile succeeded; fourth pass requires compile and in-game review. VeilFX preview/editing still pending.

## Visual overhaul requirement / first visual source pass
This is an audiovisual overhaul, not only an unlock/stat expansion. All eight stages must have recognizable silhouettes, distinct materials and animation timing, and meet the established Veilbound visual floor. Replace flat mask cards and generic tubes rather than merely recoloring them. Keep Minecraft-scale angular anatomy, restrained luminous channels, opaque depth-tested organic surfaces, and no generic particle aura. Sanity changes morphology and material behavior, not merely tint. Preserve water and unrelated disciplines.
- New main transformation mesh uses parallel-transported six/eight-sided cross sections, continuous longitudinal coordinates, articulated shell profiles, tapered silhouette, and form-specific palette/width. Dedicated opaque GLSL material modes for flexible anatomy, segmented shell, and mask; animated four-layer ray-based subsurface parallax; separate selective emission replay through existing opt-in GPU bloom system (not always-on).
- Replaced planar Centipede mask card with head-attached faceted procedural shell, eye openings, asymmetrical partial coverage, and additional side plates at higher stages. Existing sampled texture sources retained; bespoke texture maps, full skull coverage and further visual tuning pending.
- Main transformation mesh only: attack-specific Impale/Vault and first-person legacy meshes, deeper adaptive topology, unique sound assets, VeilFX phase/sanity editing and in-game visual comparisons remain pending. Source commit does not establish visual quality or shader compilation.

## Second visual source pass
- New deterministic 32x32 pixel-art maps for Rinkaku, chitin, mask and subsurface channels; old assets retained. Dedicated GLSL material and emission modes sample new maps; fallback uses new cutouts.
- Impale and Vault use sculpted geometry, new materials and selective bloom. Impale preserves four control limbs plus additional manifested anatomy; Vault preserves active form counts and shell limbs. First-person guard uses the new material/mesh without world bloom replay. Water retains legacy mesh.
- Remove duplicate legacy seam ribbons in layered mode; prevent fractional-power endpoint errors. Runtime shader, clipping, texture palette and attachment verification pending. Full armor, VeilFX editing, dedicated poses and audio remain open.

## Third visual source pass
- Raised, faceted Kakuja torso plates and side wraps replace the initial single-plane back armor. Centipede head shell grows around temples and (Complete, high drain) back of head; eye openings stay clear. The same body material uses the authored chitin map.
- One-Eyed King guard and Post-Dragon guard/movement unfold actual connected shell surfaces between currently posed appendages. This is a first topology change, not just length scaling. Collision, first-person equivalence, and visual readability need runtime review.

## Animation and inspection pass
- Dedicated visual motion evaluator for eight stages. Per-limb growth/retraction order, distinct animated body poses and initial locomotion/guard/strike blending share synchronized ages. Complete Centipede extends ordinary limbs before shell limbs. Server readiness/cooldown timings unchanged.
- Local Creative VeilFX Kagune preview screen: stage selector, summon/idle/retract/guard/move/strike modes, timeline scrubbing, sanity slider and orbit/zoom. Synthetic poses are screen/player scoped; no packets, unlocks or saved form state change. Preview is inspection only, not an anatomy profile/keyframe editor. Existing gameplay kneel input reads real tracking state.
- Previous two visual source commits passed full workflow. In-game visual verification still pending.

## Anatomy profile editing pass
- Creative preview now supports per-appendage length, thickness, spread, lift and summon timing offsets, plus per-form strain exponent, deformation strength, torso armor coverage and screen intensity. Drafts preview in the real main transformation renderer; Save All applies local client profiles atomically. Export writes all eight forms to config/veilfx/exports/kagune-visual-profiles.json; existing export at that path is replaced. No gameplay stats, limb counts, unlocks or packets change. Original profiles remain default if no edits exist.
- Dedicated attack/first-person profile binding, arbitrary geometry/keyframes, import, custom assets and sound remain pending. Preview timing and visual behavior require runtime verification. Fixed duplicate weather preview local variable if present at base.

## Profile integration and growth keyframes
- Schema 2 adds validated per-limb summon/retraction growth remap curves (up to 32 ordered keys, fixed endpoints; schema 1 defaults to identity). Keys tab edits interior input/output points, previews the real geometry, supports previous/next/delete/reset. These are appendage growth keyframes, not arbitrary skeletal animation keys.
- Import from config/veilfx/imports/kagune-visual-profiles.json into drafts only; bounded file/schema/count/value validation and existing dirty-draft protection. Save All atomically applies changes. Export includes curves.
- First-person guard and Impale/Vault apply saved visual shape/width/strain profiles; Impale keeps exact target endpoints while intermediate shape changes. Ordinary strike customization is attenuated toward contact during the strike. Mask follows the edited strain response. Water bypasses shape edits.
- Previous profile commit passed CI. New source requires compile and runtime verification. Material/texture imports, custom sound and full skeletal tracks remain open.

## Control-point and material editing
- Schema 3 adds six fixed-index spline control points per limb; five editable local offsets and radius values, root locked. Renderer interpolates radius along the sculpted spline; edits apply to the main forms, guard, Impale and Vault, with Impale contact anchors preserved. Stage limb counts and server geometry remain unchanged.
- Per-form flexible/shell RGB tint, ridge depth and cross-section ratio; tint uses layered GLSL mode and the existing emission replay. Native palette is the default; legacy cutout fallback retains texture color. Shell tint also reaches torso and adaptive surfaces. Mask palette and custom texture imports remain separate work.
- Preview UI adds Points and Material tabs, and exports/imports schema 3 while supporting prior versions. New controls need runtime inspection; these are bounded spline controls, not arbitrary mesh authoring or skeletal keyframes.

## Player skeletal tracks
- Schema 4 adds per-form, per-phase VeilFX skeletal clips: summon, idle, retract, guard, move and strike; six joints and six channels, additive or absolute per axis, bounded to 256 keys per phase. Old schemas 1-3 load empty tracks. Existing native pose is preserved for unedited axes. Player tab edits at scrubbed tick, previews native player model, navigates/deletes keys, resets tracks and copies current native axis. Save/import/export include clips.
- Live phase selection uses synchronized form/motion age, guard blend and movement state. Tracks apply after native Kagune poses and generic guard and skip unrelated casts, swimming/fall flight, passenger and dodge poses. Preview and live phase clocks share normalized tracks but idle/move are 40-tick loops and guard uses its real blend. No authoritative state changes. Full drag/rig gizmos, dedicated Vault/Impale skeletal tracks and asset imports remain open. Previous geometry/material CI passed; new pass requires runtime/CI validation.

- Follow-up: guard preview uses the actual four-tick guard blend, strike preview targets the selected limb, and the native preview rig starts from a stable standing base rather than unrelated live cast poses. Player tab pauses when changing modes.

## Emission and ability-track pass
- Schema 5 introduces independent 0–2 flexible/shell emission gain, default 1 when reading older profiles. UV bands carry quantized gain independently of the strain alpha, decoded in the Kagune shader for both surface and emission replay. Torso and adaptive shell surfaces now submit selective bloom; legacy seam opacity follows shell gain. Mask remains non-emissive. Layered rendering and GPU bloom support required for full effect.
- Two additional player phases (Impale and Vault) sampled from actual cast/dodge state. Preview uses the genuine appendage renderer with a local virtual target and synthetic directional Vault sample; no world entity or server state created. Impale preview/native timing is provisionally 20 ticks, Vault preview 12 ticks (live uses actual packet progress). The unmanifested cast uses Awakened Rinkaku's profile. Full release/hold-specific tracks, custom texture imports, direct joint handles and sound remain open.
- Prior skeletal pass CI passed; current Java/GLSL and visual preview execution require validation.

- Follow-up: preserve masks during Impale, prevent water width from using cosmetic Kagune profiles, fade sanity vision during retraction, and carry the server's final strain into the retraction interpolation. Added headless CI tests for profile count, independent emission/tint, root lock, growth curves, schema 5 roundtrip and older schema defaults.

## Custom texture authoring
- Schema 6 adds optional content-addressed PNG bindings for flexible, shell, mask and channel maps. Uses the existing VeilFX validated local PNG library, no external paths or URLs. Texture tab imports a single PNG from veilfx-studio/imports, previews and saves the binding per form, restores native slot independently. Both base shader and bloom use the same selected maps; native fallback if asset missing or render-layer budget reached. Custom maps currently use the layered renderer only and are static, not animated atlases. Exported JSON references local content-addressed assets; portable texture bundle and in-game testing remain pending.

- Portable ZIP bundle export/import added: profiles.json and all referenced content-addressed PNGs, validated entry names, exact hashes, decompression and per-entry limits (40 MiB total, 2 MiB each). Imports install verified assets into the shared library and stage profiles as drafts; no arbitrary extraction or gameplay changes. ZIP export replaces previous ZIP at config/veilfx/exports/kagune-visual-profiles.zip, and import reads config/veilfx/imports/kagune-visual-profiles.zip. JSON import remains supported; manual JSON export API retained. Asset installs may remain in the local library if a subsequent install fails; no applied profile changes until Save All. Runtime verification pending.

## Direct viewport editing
- Dedicated scene capture in Kagune preview and shared world-camera projection; actual rendered player bone anchors and transformed spline control points are captured from renderer stacks. Player and Points tabs allow click selection and axis-constrained dragging at the current time. Player edits author skeletal keys; point edits update model-space offsets. Orbit, pan and scroll zoom; numerical sliders remain available. Direct manipulation uses bounded model-space axes, not a full inverse-kinematics rig. Impale/Vault-specific point handles and runtime picking accuracy remain to be checked.

## Animated atlas authoring
- Schema 7: per-slot row-major animated atlases of 2–8 frames, 1–40 ticks per frame. Import crops validated sheet into content-addressed PNG frames, never loads arbitrary paths. Active layered shader and emission select the same frame; preview scrubbing uses the preview clock. ZIP bundles include the referenced frames (64 unique assets maximum, 40 MiB total). Native fallback on unavailable textures/layer cache limit; no interpolation between frames. Static bindings and legacy schemas remain valid. Runtime validation pending.

## Audiovisual refinement pass
- Three original short procedural Vorbis cues (manifest, shell shift, retract), registered sound events and English subtitles. Eight anatomy-specific pitch profiles and timed ready/retraction cues; high strain threshold warning. Water keeps its previous sound and entry particles. Removed generic non-water entry/ready dust bursts in favor of the authored mesh animation. Actual audio mix requires in-game audition.
- Closed sculpted mesh ends, strengthened faceted mask edge shape, continuous front mask UVs instead of repeating the entire texture in each tile. Earlier animated atlas and direct manipulation work is now on main; atlas integration CI passed. In-game verification is still outstanding: shader compile on real GPU, viewport picking, clipping, mask art, movement/ability continuity and sound quality. No claim of final artistic approval before visual inspection.

## Runtime acceptance checklist (all forms, final user review)
1. Confirm count, independent back roots, staggered summon/retraction, smooth idle/movement and strike poses for stages 1–8. Complete Centipede must keep 2 segmented + 4 flexible appendages; water must remain unaffected. Check Black Reaper narrow, King controlled guard, Post-Dragon connected adaptive shell.
2. Test sanity at 100/75/50/25/0 in preview; verify smooth deformation, masks and shell coverage, controlled screen grading, HUD readability, and no abrupt retraction fade. Check screen-effect setting at 0.
3. Orbit every angle in world and dedicated viewport, test first-person guard, Impale and Vault, clipping, depth, root attachments, terminal mesh caps, and bloom on/off and shader fallback. Compare against Divergent Fist floor.
4. Edit a control point with axis handle and numerical slider, edit one player axis in all eight phases, scrub and loop; verify other limbs/joints retain native poses. Verify Impale endpoint remains attached; extra temporary limbs are not persistent form limbs. Test different GUI scales, camera orbit/pan/zoom, stage switching and discard drafts.
5. Import static PNG and 2–8 frame atlas, change frame duration, test shader and emission frame agreement, export ZIP, import into clean instance and compare settings and textures; reject missing/corrupt or oversized inputs. Save and reload. Confirm backward profile compatibility.
6. Listen to manifestation, ready, strain and retraction cues across all eight forms; tune pitch/volume and artistically refine any poor masks, shells, animations or audio after capture. No in-game observation has occurred yet.
