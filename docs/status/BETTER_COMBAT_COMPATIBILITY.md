# Better Combat optional integration — 0.72.41

Target: original Better Combat 3.2.2+26.2 for NeoForge, Minecraft 26.2. Do not confuse it with similarly named mods. Install its required Player Animation Library and Cloth Config from the release dependency listing on both client and server as appropriate.

Upstream references:
- https://github.com/ZsoltMolnarrr/BetterCombat
- https://github.com/ZsoltMolnarrr/BetterCombat/tree/26.2
- https://github.com/ZsoltMolnarrr/BetterCombat/blob/26.2/common/src/main/resources/data/bettercombat/weapon_attributes/sword.json

Veilbound ships data/maxmod/weapon_attributes/asauchi.json inheriting the sword preset. Asauchi, awakened Zanpakuto, Shikai, Tensa Zangetsu, Dangai and concealed Mugetsu appearance are state/model variants of the registered Asauchi, not separate weapon IDs. The upstream preset adds a three-move one-handed combo, with base damage multiplier 1 and zero range bonus. Actual hitboxes and timing follow Better Combat. Physical relic ownership and Veilbound ability rules remain authoritative.

No hard dependency and no extra attack-event listener. With Better Combat installed, CombatMelee skips its delayed cancellation/replay path to preserve native combo context; existing damage/cast listeners remain registered. Busy clash cancellation remains before this guard. This deliberately disables the delayed supernatural melee-clash queue in that configuration, not spell clashes. Without the mod the prior behavior is unchanged.

Not verified: combined launch, custom player model poses and offhand animations, unarmed reinforcement in Better Combat's optional unarmed configuration, all multi-target proc behavior, special manifested non-item weapons, or full melee-clash parity. Do not claim full support until manual tests. Test single target and multiple targets, damage once per actual hit, curse triggers, progression, relic ownership, cast interference and both with/without the mod. Do not add a second damage processing hook to compensate without tracing the original hit pipeline.

## 0.75.24 — integrated native-attack bridge

Default Gradle development runtime now resolves Better Combat 3.2.2+26.2 (NeoForge), Player Animation Library 1.2.5+26.2 and Cloth Config 26.2.155+neoforge from pinned Modrinth Maven version IDs. The mod remains optional for distributed Veilbound builds; no upstream binary is embedded. Use `gradlew.bat runClient -PveilBetterCombat=false` for the original fallback, and `gradlew.bat runClient` for integration. Standalone installations need the three separate matching jars. No registry or progression IDs are changed. Asauchi remains the single physical sword item; the existing sword profile covers its variants, not medallions or virtual weapons. Vanilla weapons use upstream profiles.

The bridge blocks attacks during server guard/dodge/stun/locked transformations or busy relic states, checks Asauchi ownership on the actual attacking stack and rejects cross-domain attacks. Native damage, Cleave, reinforcement and other existing listeners remain authoritative. No delayed replay or second attack event is added. Shift+M1 native route no longer requires full vanilla charge at Better Combat's impact; eligible successful attacks can trigger one supernatural launcher/air route per server tick, while ordinary sweep damage is not suppressed. The first eligible landed target is selected, not necessarily the crosshair target. Dodge pursuit uses existing CombatFlow. Custom melee styles remain vaulted. The old melee clash queue is intentionally bypassed; projectile/spell clashes remain.

### Acceptance checklist (not yet run)
- [ ] Build and start client and dedicated server with default integration; resolve all three pinned dependencies.
- [ ] Launch without Better Combat using -PveilBetterCombat=false; no missing classes.
- [ ] Vanilla sword and owned/foreign Asauchi, each form and both hands; animation, ordinary attack cadence and ownership.
- [ ] Sweep multiple targets: one launch/air route per tick, normal hits still land; no duplicate damage or mastery events.
- [ ] Shift+M1 launcher, dodge pursuit, air follow-ups and slam.
- [ ] Guard, stun, dodge, domains, transformations, ability casts and relic busy states.
- [ ] Cursed Fist, Cleave, Black Flash and other melee procs with one and multiple targets; verify main-hand-only rarity with upstream temporary offhand swap.
- [ ] Heian, rubber, tendrils and manifested weapons remain custom; no new transformation-specific Better Combat animation clips authored. Test model layer priority and input conflicts.
- [ ] Optional Better Combat unarmed setting; no claim of automatic unarmed animation enablement.
- [ ] Test native fallback melee clashes; Better Combat melee-clash parity deferred rather than replay attacks.

## 0.75.25 — three-hit native combos
Empty-hand profile is registered for minecraft:air using the upstream fist preset; a guarded optional mixin prevents empty hands being treated as a second weapon. Normal native hits route light/light/heavy, one landed route per server tick. Shift+M1 substitutes the built-in uppercut or original rising slash, dodge pursues, air hits one and two suspend, third slams. Server publishes combo state to the attacker; the optional client hook changes the animation string before both local playback and upstream animation packet. Terrain fracture is queued until the victim actually lands; one bounded 3-block radius, existing protected-terrain and restoration checks, no secondary damage. Native fallback retains ordinary input with the same landed route logic. Third-party animation hook and air registration remain build/runtime unverified. Ground chain resets after 35 ticks, launch available at any ground step, early Shift in air retains existing slam shortcut. No new damage events or replay. Custom clips are authored resources, not copied upstream.

### 0.75.25 checklist
- [ ] Empty main hand + empty offhand uses upstream fist animation; no phantom dual wield or offhand damage.
- [ ] Sword with empty offhand, sword with shield, actual dual wield still behave normally.
- [ ] Land two M1s then third M1: distinct heavy finish and stronger knockback. Whiffs and secondary sweep victims do not advance the landed chain.
- [ ] Shift+M1 on ground: uppercut/rising slash; dodge pursuit then two M1s and third slam. Early airborne Shift retains slam shortcut.
- [ ] Compare local and remote animation playback, clip timing and first-person behavior; optional Mixin targets must actually apply.
- [ ] Slam lands on real terrain, one crater, restores after approximately 28 seconds; no block edits on air hit, protected terrain or expired/missing owner.
- [ ] Build and launch integrated and fallback profiles; verify no missing optional classes or duplicate attacks.

## 0.75.26 — launcher and practice feedback
Reviewed the December 8 gameplay clips (stationary dummy, quick unarmed sequence). Source changes: sword rising slash uses lower windup, torso twist, leg counterpose and high diagonal follow-through; optional animation hook anchored to the upstream Attack.animation invocation. Ground heavy/guard-break horizontal impulse 0.72 -> 1.12; lift 0.15 -> 0.24; reaction horizontal retention 0.86 instead of 0.45 for heavies. Heavy confirmed hit emits a localized seven-tick monochrome impact burst with a single initial ink accent and knockback sound, no screen-wide flash. Dummy now has no goals but active physics, pushability and zero default resistance; old NoAI dummies and legacy 0.65 resistance migrate on load. Empty hand attack delay has a nine-tick floor only with Better Combat installed, affecting vanilla charge and upstream windup. No new registry or progression IDs.
- [ ] New/existing dummy stays idle but moves, launches, suspends and slams; practice counter and nonlethal health reset unchanged.
- [ ] Sword Shift+M1 visible low-to-high sweep, held sword aligned, remote pose matches, hit timing.
- [ ] Fist cooldown on both sides, actual cadence and no sword speed regression.
- [ ] Ground third hit produces visible displacement and localized impact accent; test walls, guard, knockback-resistant targets.
- [ ] Compile and verify both client profiles; no runtime claim.

Upstream 26.2 preset inventory: fist, claw, dagger, soul_knife, sickle, sword, cutlass, rapier, katana, coral_blade, twin_blade, claymore, axe, double_axe, heavy_axe, hammer, mace, vanilla_mace, anchor, pickaxe, spear, lance, glaive, halberd, scythe, trident, staff, battlestaff, wand; two-handed bow/crossbow light and heavy profiles. Weapon presets are attack sequences and poses, not independent new animation skeletons. Built-in animation families: punches, uppercuts, one-handed horizontal and switchblade slashes, swipes, stabs and slams; dual-hand cross/uncross slashes and stab; two-handed vertical/horizontal slashes, stabs, spin and slams; idle poses for sword, katana, heavy, polearm, scythe, bow, crossbow and backward grip.

## 0.75.27 — Zanpakuto form profiles and reverse-grip launcher
- Sword Shift+M1 uses original revised rising_slash clip with reverse-grip held-item pitch (pi radians) and hand-relative item translation throughout windup, impact and follow-through. Uses Better Combat's playback and packet path; normal grip returns with clip blending. Check both dominant hands and first person.
- Runtime preset selection in WeaponRegistry.getAttributes(ItemStack) substitutes a preset identifier based on the existing synchronized Asauchi ITEM_MODEL. No item ID, relic UUID, ownership, progression or persistent third-party data component changes. Base/awakened remains sword; shikai_zangetsu uses maxmod:zangetsu_heavy (claymore attacks, heavy idle); tensa_zangetsu uses bettercombat:katana (katana attacks, katana idle). Dangai and Mugetsu keep existing behavior; stolen Bankai medallion systems unchanged.
- Shikai held display thickness and breadth increased, original length retained, optional Better Combat attack interval floor 15 ticks (initial tuning). Form-specific finishers select two-handed slams or katana vertical slash instead of ordinary one-handed slam. Bankai uses existing attack speed.
- [ ] Build and launch with and without Better Combat; confirm optional preset hook applies, reload/switch/seal forms, no identity loss.
- [ ] Base / Shikai / Tensa stances and attacks update locally and remotely; shield/offhand, classic/slim, right/left dominant hands.
- [ ] Reverse-grip launcher item orientation, swing timing, aerial pursuit; large Shikai model grip and clipping, both perspectives.
- [ ] Existing Bankai robe, ribbon and chain anchors unchanged; no duplicated effects or extra attacks.

## 0.75.28 — pursuit and domain feedback
Normal third airborne M1 sends the target outward instead of downward, and ends the current aerial session. Shift+M1 during a pursued air chain explicitly selects slam and retains landing fracture. Ground heavy and air knockback offer a 20-tick dodge pursuit window; chase is one use, range 12 blocks, at most 8 ticks, collision/LOS/domain validated, with 24-tick reuse delay after pursuit. It does not re-suspend the target or add damage; normal combat can resume when in range. Initial values subject to testing. Existing escape limits remain; no new registry or network IDs. Normal Shrine restores original blue-green shader floor with opaque rendering; Incomplete retains red floor using the existing shrine offset discriminator. Startup warnings are third-party deprecated metadata; do not edit dependency jars or suppress errors. Test base and incomplete floors, normal air finisher vs shift slam, ground/air chase, pursuit interruption and collisions, multiplayer, compile and launch. Runtime not verified.

## 0.75.29 — pursuit, melee and medallions
Pursuit consumes selected dodge's normal cooldown, selected pose and common trail mapping; Flash Step/Sonido use own sounds. Chase duration up to 12 ticks, aerial reach 12 blocks. Slam landing is dust/rings only, no block edits. Unlock-all sets all four Bankai mastery counters to M5. Raikoben held item hidden during active gold action; Zabimaru proximal mesh guides outward. Seven appended melee spell ordinals, mastery 3 of parent prerequisite (or debug unlock), standard mastery, existing Matrix combat category. Tracking Red is an M5 alternate, steering and return by recast, bounded lifetime and collision. New melee techniques use staged server ticks, existing damage/permission and combo helpers, and initial pose/VFX reuse. Balance values provisional. Runtime/build and complete animation/audio parity unverified; custom dodge side effects are not copied to pursuit. Red tracking does not yet support Blue combination. No terrain changes from these new skills.

## 0.75.30 — melee presentation pass
Two gameplay clips inspected: detached Flame Fist burst and oversized Cero orb. Flame Fist windup 16 ticks, animated dominant-hand material wrap; Point Blank Cero windup 32 ticks, offhand charge grows to 0.19 block radius, dedicated 0.20-radius compact beam bypasses general beam artwork. Flash Step Assault attempts eight circling steps at two-tick spacing, final contact tick 16, collision checks retained. Meteor Combination alternating full-body poses with hits at 6/14/24 ticks. Kagune Impale initial targeting 15 blocks, max control range 18, captured distance 5–13, 54-tick session; actual form tube material and four back-rooted meshes, cursor steering with bounded target motion and automatic temporary camera-lock release through charge pose. Existing IDs and packet enums preserved; reserved visual scale variants for compact Cero and temporary Kagune. Initial timing and range chosen for testing. First-person extra offhand rendering, remote interpolation and PAL interaction require runtime verification. No claim of build or rendered verification.

Follow-up: first-person empty offhand explicitly submitted during Point Blank Cero, with blended charge/release stance. Meteor impact times 6/17/28 supersede 6/14/24 to leave 11 ticks between hits for vanilla damage recovery. Runtime still unverified.
