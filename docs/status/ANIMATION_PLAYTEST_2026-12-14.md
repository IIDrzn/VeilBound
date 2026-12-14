# Veilbound — animation and Kagune playtest checklist

Build: pull latest main and run the local development launcher. Tick only after observing the result in-game, not merely seeing a source commit.

## Build / regression
- [ ] Development client compiles and launches without errors.
- [ ] Existing world opens; forms, mastery, saved presets, and keybinds remain intact.
- [ ] Classic and slim skins retain normal textures, sleeves, and arms after cancel/expiry.
- [ ] No animation carries over to another player, a different form, or first-person hands.

## Refined Claw
- [ ] M1 sequence: left swipe → right swipe → overhead slam.
- [ ] No claw, stalk, or talon passes through the avatar; inspect front, side, rear.
- [ ] Whiff/recovery, locked target, moving target, and left-hand mirror look correct.
- [ ] Claw Demolition plays three distinct beats; full-refinement version repeats the sequence twice.
- [ ] Slams and contact VFX line up; verify damage/cooldowns and refinement behavior.

## Underground Kagune
- [ ] Subterranean Convergence: all four large tendrils dive once before the four target pillars.
- [ ] Kagune Forest: dive once, hold underground throughout all pulses, emerge once at end.
- [ ] Forest locked-on near/far targets and free-aim ground produce pillars, not repeated surface whips.
- [ ] Elevated/uneven ground, invalid terrain, dodge, cancel, and form swap return to normal.
- [ ] Test ordinary and full-refinement Forest; verify all intended contacts still land.

## Dragon stances
- [ ] Multi Sword M1 alternates wide arcs and a coordinated finishing slam.
- [ ] Six blade roots stay connected and avoid clipping; check from multiple angles.
- [ ] Multi Sword → Sword: six blades contract into connected strands and gather on the arm.
- [ ] Sword → Multi Sword: arm sword unravels into six distinct blades.
- [ ] First-person blade emerges in sync; rapid stance swaps and attacking mid-morph do not leave ghost blades.
- [ ] Blade Dominion ranged projectiles, Sword Form attacks and tracking remain functional.

## Ki
- [ ] Super Saiyan charge gathers bent arms, clenched-fist posture and controlled release.
- [ ] Legendary Super Saiyan winds up over its full cinematic; Ultra Instinct concentration reads differently from release.
- [ ] Rosé activation pose blends cleanly into idle (no new gameplay windup).
- [ ] Kamehameha full and quick: palms cradle moving charge sphere, then extend on release.
- [ ] Black Kamehameha: charge stays aligned to palms, with its existing divine material.
- [ ] Destructo Disc full/quick: casting arm lifts naturally and supports the disc.
- [ ] Spirit Ball: both arms support overhead charge.
- [ ] Special Beam Cannon: main hand near temple, then extends.
- [ ] Final Explosion: charge compresses arms toward torso, release opens.
- [ ] Left-handed, third-person, remote player, and VeilFX preview where a phase exists; cancel during charge.

## Shrine
- [ ] Ordinary Shrine brings both hands together near the chin/chest with bent elbows.
- [ ] No hands or forearms overlap the head or each other; compare reference silhouette.
- [ ] Incomplete Heian Shrine retains its one-handed seal; extra arms remain coordinated.
- [ ] Shrine formation timing, damage, existing model, and domain mechanics are unchanged.

## Previous Hollow regression
- [ ] True Vasto descending black/red aura, no extra white arm triangles.
- [ ] Both yellow eyes, plain side/back skull, connected crown, no horn stripes or hair.
- [ ] Horn Cero animated charge without hand animation.
- [ ] Gran Rey Cero kneels instead of splitting; ground and orb align.

## Known verification limits
- This checklist records intended behavior, not passed tests. CI diagnostics were unavailable and no new JAR is confirmed.
- Existing external armor meshes and finger articulation are not part of this pass. Shrine uses a block-style hand seal, not individual fingers.
- Claw Demolition now uses 3 normal or 6 enhanced contact beats rather than 4/8; nominal raw damage budget retained (24/44 before modifiers), actual PvP/mastery interaction requires playtesting.
- Forest uses ground-path checks even on close targets. The animation timings and charge alignment are provisional.

## Follow-up visual corrections
- [ ] Refined Claw has elastic follow-through and continuous left/right/slam transitions without clipping.
- [ ] Ultra Instinct activates without a charge phase; only the head tilts down and returns to neutral.
- [ ] Mana Infused Furnace retains matching custom frame, sides and top across both states; only the front energy lights up.
- [ ] Magic Redstone Torch uses vanilla wood shaft UVs with green cap, off/on.
- [ ] Vow Severance Seal has the Binding Covenant silhouette in charcoal.
- [ ] Magic Sensor inventory icon is tilted like other block models.
- [ ] Magic Relay uses the same green-panel pattern in both states, dim when off and luminous when on.

- [ ] Refined Claw swipes use compact 2.25–2.40 block visual sweep radius caps rather than 3.8–4.0; normal thrust and slam are shortened too, while movement/target-grasp paths and gameplay reach remain intact.
- [ ] Magic Redstone Torch inventory uses the same lit 3D model as the placed torch, including vanilla wood UVs, green cap and centered larger GUI transform; no stale flat sprite. Inspect hotbar, creative tab and item frame.

- [ ] Supersedes compact stretchy sweep: Refined Claw swings as one fixed-length articulated arm. Left/right M1, Demolition and slam rotate about the back and exterior hinge rather than lerping points toward a reach target; preserve original segment lengths and profile proportions. Check clearance with all camera angles, guard, movement and mirrored hands. Grasp, mobility and gameplay hit reach unchanged.
- [ ] Supersedes tilted torch inventory model: Magic Redstone Torch uses Minecraft's actual vanilla torch sprite and generated item transform, with a transparent four-pixel green flame overlay. Compare exact size, alignment, silhouette and wood against ordinary torch in adjacent hotbar slots. Placed torch model unchanged.

- [ ] Torch icon hotfix supersedes multi-layer overlay: one validated 16×16 RGBA sprite in the original item texture path, two-pixel-wide shaft and flame, vanilla torch proportions, green flame. No overlay dependency. Reload resources and compare adjacent hotbar slots; placed block models unchanged.
