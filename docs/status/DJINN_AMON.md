# Amon — Metal Vessel implementation checkpoint

Status: **IN PROGRESS — binding, Weapon Equip, heat, independent mastery and six Creative Matrix technique entries committed; full build and Minecraft verification outstanding.** This is not a complete Djinn discipline.

## Approved scope (2026-12-14)

- Sword, axe, trident and bow can house every supported Djinn. Existing relics cannot be converted. The dormant weapon preserves its original item data; Weapon Equip is determined by the Djinn, not the base weapon. A bow housing Amon becomes the same canonical sword as an axe or sword.
- First Djinn: Amon, heat, magical swordsmanship and thermal absorption. No universal Magoi/energy meter; heat enhances but does not gate basic casting. Four visible heat states on the blade: dormant, heated, superheated, overheated.
- Eight techniques: Amon's Flame (D), Amol Saiqa / Sword of Melting (B), Amol Berka (B), Thermal Absorption (A), Amon's Royal Sword (A), Amol Dherrsaiqa (S), Djinn Equip: Amon (SS), Amol Al-Bador Saiqa (SS).
- Sword of Melting: broad, heavy, high barrier disruption; Royal Sword: compact, quick, mobile, combo-oriented. Both accessible regardless of original vessel. Partial Djinn Equip S; full Djinn Equip SS with flight, third eye, flame-themed appearance, enhanced techniques and Extreme Magic. Extreme Magic manifests the huge flame avatar and sword; maximum mastery phoenix variation is a candidate visual. Original SSS evolution explicitly deferred.
- Existing Matrix technique fragments, stable IDs, independent Djinn mastery and established visual standard must be preserved. No changes to unrelated systems. Spider concept on hold.

## Source landed

- DjinnVessels: Amon identity, versioned item binding and owner/instance UUIDs, no overwrite of occupied binding; vanilla supported weapon types, explicit compatibility/exclusion item tags for audited third-party weapons. Asauchi rejected. No base item replacement, enchantment, name, durability or attribute edits.
- MagicCommands: operator-only `/veil djinn bind amon` (held eligible item), `/veil djinn give amon` (new netherite sword), `/veil djinn status` (held item).
- MaxMod: tooltip event derives Metal Vessel identity from synchronized item data without rewriting original lore/name. Dormant only.

## Outstanding work / next action

- Verify the actual compile and the binding checks below. Audit all existing relic classifications and integrate the vessel predicate with them. Third-party weapons require explicit opt-in until compatibility and relic exclusion are audited.
- Implement real Djinn progression and server-authoritative activation, canonical two-stance Weapon Equip (including safe restoration of the exact original item functionality), cast registration/fragment integration, thermal source/ownership rules, combat, partial/full equip, Extreme Magic, models, materials, animation, VeilFX, network state and lifecycle cleanup. Do not treat a model override alone as a successful bow-to-sword transformation.
- No new build artifact available in this session. No rendered or runtime verification. No dungeon, Household or SSS implementation claimed.

## Manual checks (after successful build)

- [ ] DJINN-AMON-01: With operator access run `/veil djinn give amon`, hold awarded netherite sword, run `/veil djinn status`; tooltip identifies Amon and dormant state. Verify full inventory refuses rather than dropping or silently deleting the grant.
- [ ] DJINN-AMON-02: Name, enchant and damage an ordinary sword; hold it and run `/veil djinn bind amon`. Confirm unchanged damage, enchantments, name, attributes and existing custom data; save/reload and transfer dimension, verify binding stays. Repeat on vanilla axe, trident and bow.
- [ ] DJINN-AMON-03: Reject rebinding, empty hand, ineligible blocks, Asauchi/other unapproved mod items and spectator execution; non-operator cannot use commands. Another player holding a bound item reports not your vessel. No survival acquisition through these commands.

## Continuation — Weapon Equip and heat rehearsal

Source landed through f5299e44:
- Two distinct registered sword item types (not a cosmetic bow override), Sword of Melting and Royal Sword, with different base attack speed and damage. Preliminary modeled black/gold blade geometry and distinct heat-state item model resources. Production procedural geometry, animated reconstruction, custom attack animations, parallax, bloom and anime silhouette acceptance remain outstanding.
- Creative/operator commands: hold owned Amon vessel, `/veil djinn equip melting` or `/veil djinn equip royal`; switch directly between stances; `/veil djinn restore` restores the exact original item. `/veil djinn status` shows active stance and heat. Original weapon is escrowed in a persistent copy-on-death server attachment; preview swords contain only a token, not the original item. Invalid or abandoned proxies are scrubbed; no recovery loss intended if inventory is full. Dormant vessels now qualify for Matrix relic storage; active proxies do not.
- Environmental heat rehearsal: every second while equipped, sample fire/lava within a three-block sphere without loading chunks or modifying blocks. Fire +4, lava +8 (strongest only), otherwise -2, bounded 0–100. Thresholds 25/65/90. `/veil djinn heat set <0..100>` previews states; switching stance retains heat, restoration clears it. Model resources recolor blade engravings and request element light emission; actual rendering/bloom not verified. Enhancement function 1.0/1.10/1.20/1.30 is not yet connected to ability damage. All numbers provisional.
- Pure AmonHeatTest passed with copied matching Java source in the available local JDK 21; Gradle task added to existing veilFxTest suite. No full repository build, Minecraft 26.2/JDK 25 compile, CI success or visual/runtime verification available in this session.

## Additional manual checks (after successful build)

- [ ] DJINN-AMON-04: Creative operator binds an enchanted named damaged bow, equips melting, confirms actual sword behavior rather than drawing a bow, switches royal, restores, checks original exact components. Repeat axe/trident/sword. Check unauthorized and foreign vessels, Heavenly Restriction, seals and incompatible casts.
- [ ] DJINN-AMON-05: Switch hotbar, drop preview sword, move it into chest, open containers, duplicate preview in Creative, change game mode, die/relog, travel dimensions and test full inventory; verify one original item recovered, orphan proxies cannot recover any original or attack, and pending recovery remains accessible after space frees. These are high-priority data-integrity checks.
- [ ] DJINN-AMON-06: Run heat set 0/25/65/90/100 in both stances; compare model transitions, inspect first/third-person, GUI, actual emission and clipping. Test natural gain near fire/lava and decay away; no terrain consumption or new HUD. Confirm heat persists when switching stances and resets on restore.
- [ ] DJINN-AMON-07: Deposit/withdraw dormant vessel in Matrix relic vault; ensure active proxies cannot be deposited and existing relics/accessories remain unaffected.

Next: full compile and resolve any 26.2 API errors; implement independent persistent Djinn mastery, actual fragment/cast registrations and eight approved techniques, replace preview-only activation with lifecycle-safe production equip, implement Amon heat interaction with compatible techniques, partial/full equip and Extreme Magic. No SSS or survival dungeon acquisition added here.

## Continuation — mastery and active combat rehearsal

Source through 5a85b3da:
- Persistent Djinn discovery and independent mastery keyed by stable Djinn ID, using PlayerPersisted extras; M1/M2/M3/M4/M5 thresholds 0/15/50/120/250. Existing owned vessels are discovered when held. Creative/operator `/veil djinn mastery amon` and `/veil djinn mastery amon 5`. Qualifying practice helper excludes Creative, simulations and training dummies; no survival combat acquisition yet. Existing Matrix relics explicitly excluded from binding.
- Four Creative/operator rehearsals under `/veil djinn cast <technique>`: `amon_flame` M1 (short forward cone, can use dormant vessel); `amol_berka` M2 (equipped, three-second rotating ward with two 50% projectile reductions); `amon_thermal_absorption` M3 (equipped, deliberate environmental heat gain of 12 fire or 24 lava if heat can increase); `amol_dherrsaiqa` M4 (equipped, longer expanding vortex). Damage is capped through the existing PvP cast budget, uses compatible target and barrier traces, and incorporates the heat multiplier. Rehearsal geometry uses bounded colored particle patterns only; it is not production VeilFX. Cooldowns stored independently of stance in persistent player extras. Berka clears on restore/logout/invalid state/expiry. All provisional balance values; no survival access or ability slot bypass claimed.
- Isolated DjinnRankTest executed successfully against copied matching source using local JDK 21. Added Gradle regression task to veilFxTest. Full project JDK 25 compile and runtime remain unverified.

Additional checks:
- [ ] DJINN-AMON-08: Hold an old and a newly bound vessel, inspect discovery and mastery, set M1–M5, swap vessels and stances, relog/death, confirm rank follows player/Djinn and no Creative credit gain.
- [ ] DJINN-AMON-09: Equip Amon in Creative, set M5, run all four cast commands; test low-rank rejection, dormant flame, cooldown persistence between stances and logout, denied foreign vessel/Heavenly Restriction/locked states, target/ally/party/curtain/domain/wall boundaries and bounded PvP hit budget. Compare damage at heat 0 and 100.
- [ ] DJINN-AMON-10: Berka blocks at most two projectile hits within 60 ticks and not melee; restore, leave Creative, log out, switch dimension and expire; no stale ward. Absorption only accepts nearby supported environmental sources and cannot exceed 100. Inspect temporary rehearsal visuals; production quality not accepted.

Next: verify full compile; audit exhaustive Spell/School switches, fragment generation and Matrix sync, implement production technique entries and normal keybind routing, replace rehearsal geometry with dedicated VeilFX and animation, then implement partial/full equip and Extreme Magic. SSS stays deferred.

## User reference correction — 2026-12-15

- The first Weapon Equip is now displayed as **Amol Saiqa**, not Sword of Melting. Existing `amon_melting` item/model IDs, stance enum and `/veil djinn equip melting` command remain compatible; `/veil djinn equip saiqa` is the canonical alias.
- Rebuilt both in-game model silhouettes from the supplied appearance references: Amol Saiqa uses a straight tapered black blade, narrow pale edges, small flame seal, dark crossguard and red-wrapped grip; Royal Sword uses a recurved black blade, broad upper belly, scalloped inner edge, pointed tip, hooked guard and flame/circular seal. Heat variants inherit the corrected geometry and recolor the seal; the base engraving uses fixed model light emission. No gameplay balance changes.
- Source structural checks passed for both base models, all eight item-model links, heat inheritance, element bounds and texture variable references. No full Minecraft build or rendered appearance verification in this session; these remain static model resources rather than the final procedural/animated VeilFX renderer.
- [ ] DJINN-AMON-11: Equip `saiqa` and `royal`; compare first/third person and inventory silhouettes with the supplied anime images, check grip alignment, clipping, both faces of the seal, four heat stages, and retained original vessel restoration. Verify `melting` still works and no missing-model resources appear.

## Continuation — Veil Matrix integration (2026-12-15)

- Appended six stable technique enum entries: AMON_FLAME (D), AMOL_SAIQA (B), AMOL_BERKA (B), AMON_THERMAL_ABSORPTION (A), AMON_ROYAL_SWORD (A), AMOL_DHERRSAIQA (S). Existing 328 spell ordinals retained. All six register physical technique-fragment items through the existing MaxMod registry; distinct 32px faceted crystal glyphs generated during processResources with matching model and localization files.
- Matrix family/filter displays "Djinn — Amon"; internal school remains ARCANE until a complete new-school compatibility audit, avoiding accidental Fire discipline progression. Unlocks and displayed mastery derive from the same independent Djinn record. Creative only until production combat/acquisition is ready; rank gates M1/M2/M2/M3/M3/M4. No random scroll acquisition, generic unlock-all grant, survival ability-slot progression bypass, or Magoi meter.
- Existing Matrix keybind and operator cast commands share the four combat handlers and persistent cooldown clocks. Normal mastery-aware cooldown computation, accessory refund, cooldown reset, and Matrix clock synchronization now route to the same stored recovery. The two Weapon Equip entries are toggles: recast same stance to restore original item; cast the other unlocked stance to switch. Existing explicit equip/restore commands remain for rehearsal.
- Source checks against prior revision: all 328 old spell enum IDs/ordinals unchanged, six appended; all six item/model references, translations and icon generation entries present. No Gradle/JDK25 build, generated PNG rendering, Minecraft test or complete enum-switch audit executed here.
- [ ] DJINN-AMON-12: Enter Creative, obtain and hold Amon vessel, run `/veil djinn mastery amon 5`, open Matrix, filter Djinn — Amon; verify all six fragment glyphs and shared mastery. Bind techniques to existing unlocked preset slots, cast normally, toggle Amol Saiqa/Royal Sword, restore original, test old operator commands and cooldown agreement. Check rank M1–M4 gates, foreign/missing vessel rejection, death/relog and no Fire progression or survival unlock bypass. Verify preset icon matches fragment and no missing texture.
- Next: full source compilation and resolve any integration errors; replace rehearsal-only models and particle casts with dedicated animated visuals, then Partial Djinn Equip, Full Djinn Equip, Extreme Magic, and survival acquisition/mastery outcomes. Original SSS remains deferred.

## 2026-12-15 — Equipment cycle consolidation

Source updated: `djinn_equip_amon` is unlocked at M2. Matrix Alt Cast selects a server-validated persistent starting stage (Saiqa M2, Royal M3, Partial M4, Full M5). Normal cast starts at selection or returns to the original vessel; sneak-cast advances to the next unlocked stage, stopping at the highest unlocked stage. Sneak + backward cast in Partial/Full changes sword stance without changing body form or resetting its duration. The last sword preference persists. Existing independent sword technique entries are hidden from learned abilities; old enum/item IDs remain. Migrate old preset and saved-loadout bindings to one canonical slot, keeping an existing canonical slot when present and clearing duplicate sword slots. Old direct rehearsal commands remain, subject to stage mastery. No new replacement abilities have been invented.

- [ ] DJINN-AMON-13: In Creative, grant a vessel and unlock all. Select Djinn Equip in Matrix and cycle Alt Cast through all four stages. Bind a single slot. Test direct Full entry, normal restore, sneak progression from Saiqa to Full, no further stage at M5, sneak+back sword switching without resetting form timer/heat, unrelated technique casts and Extreme Magic only at Full. Repeat at M2/M3/M4; confirm locked choices cannot be selected. Relog and inspect saved starting preference. Load a pre-consolidation save containing both weapon bindings and saved loadouts; confirm only the canonical equip binding remains, unrelated slots preserved, original vessel restored exactly. Check both old equip commands still work at matching mastery. Source-only; build and in-game results pending.

## 2026-12-16 — Canon-based rework approved, first source correction

User approved the six-binding rework with Thermal Dominance, stage-specific variants, individual technique mastery alongside Djinn mastery, dedicated sword movesets, full flight, flame barrier, active absorption, sustained sword vortex and M5 phoenix Extreme Magic. Preserve existing IDs, SS ceiling, no universal energy, and VeilFX standards. User requires approval before unspecified gameplay decisions. No new tuning or survival acquisition rules inferred.

Implemented only the explicit at-cap absorption behavior: an equipped vessel with a compatible environmental source accepts absorption even at 100 heat; still bounded and rejects when no source exists. Existing numbers, cooldown routing, and decay unchanged. Reconciled eight Amon registry IDs in CSV (two legacy stage IDs retained); Excel export outstanding. Remaining gameplay/visual work not implemented; decisions and build/runtime verification pending. See DJINN-AMON-14.

## 2026-12-16 — User-approved decisions and gameplay integration

- Separate skill mastery; Djinn/Equip rank is trained through confirmed native melee with the owned dormant vessel or either manifested sword, not spell hits. Existing shared Djinn credits remain the Equip rank; individual technique records use the ordinary Matrix mastery map, and unlockall perfects them. Ordinary qualifying spell outcomes train their own mastery; existing credit intervals retained. No automatic copy of legacy shared credits into each skill.
- Heat clears when restored; own fire techniques now add the existing fire-source increment while equipped. Matrix Thermal Absorption is held, with release and heartbeat timeout; existing environmental sample amounts and one-second cadence, cooldown on release after a compatible absorption. Incoming supernatural fire interception still pending.
- Full Djinn Equip grants temporary creative-style flight in Survival, with grant ownership and cleanup on end/logout/invalid form. No new flight engine.
- Temporary operator-spawned dungeon: /veil gate amon creates an existing-style gate in the Overworld. Enter in Survival holding an eligible unbound main-hand weapon, then bind Amon on successful transfer and mark the room cleared. No ordinary wave rewards; exit via /veil gate exit. Natural spawn rule not selected. Survival Matrix casting enabled and actual equipment-stage tiers used for slot milestones.
- Approved but not yet implemented: Berka wall blocks projectiles, damages enemies on contact and prevents passage; Dherrsaiqa sustained M1 enhancement (duration/dismissal clarification pending); warrior Susanoo-like active manifestation and stronger Phoenix finisher; all contextual movesets and production VeilFX. Pending flight/absorption/portal/migration compilation and playtest. No SSS.

## 2026-12-16 — Follow-up design decisions (approved; not implementation evidence)

- Berka: projectile interception, enemy contact damage and pushback away from the flame wall; no rigid enemy stop.
- Dherrsaiqa: sustained weapon/M1 enhancement reliant on the Amon-specific thermal resource; precise threshold/upkeep/exit behavior pending.
- Extreme Magic: warrior behind player, mirrors M1, allows movement but locks other ability casting; stronger Phoenix finisher follows the player's aim. Do not add a separate skill ID or SSS.
- Temporary Amon gate stays command-spawned via the existing registered command. No natural spawn rule.
- Distinguish Amon's thermal resource from ordinary Fire heat; name pending. Each ability generates distinct amounts, including fire moves cast with the Amon weapon in the main hand. Exact amounts, eligibility, and heat-dependent tuning require approval before changes. Dormant reset remains approved.
- Creative-style flight remains interim; shared Flight Engine added to expansion schedule for future design approval.

Previous gameplay commit d85ae461: GitHub Actions compile workflow 49725391020 reported failure; job logs returned 404, no step summaries. Build and manual acceptance unverified; resolve actual build failure before claiming a playable package. This checkpoint records decisions only, not completed combat or visual changes. Mandatory question-before-decision standard now in AGENTS.md section 2A.

## 2026-12-16 — Thermal Saturation and next priority

Approved and source changes: resource presentation now Thermal Saturation (legacy saved key and /veil djinn heat set retained; /veil djinn saturation set added). Confirmed valid melee hit +2 while Weapon Equip active, accepted Flame +8, accepted Berka +5. Ordinary Fire discipline move commits now grant D/C/B/A/S/SS +4/6/8/12/18/25 by effective tier while an owned Amon sword is actively equipped. Existing environmental/absorption gains and cap/reset retained. Fire Heat stays independent. No SSS value or non-Fire-element expansion inferred. Old instant Dherrsaiqa/Extreme provisional gains unchanged pending replacement. Pure resource test assertions added; not executed in this connector environment.

Approved, not yet gameplay implemented: sustained Dherrsaiqa entry requires 50%; Flame Warrior drains resource. Drain rates and precise exit behavior require approval. Phoenix cost and fire-element eligibility beyond existing Fire discipline moves unresolved. Full visual/animation rework, Berka wall, active magical absorption, sustained modes and Phoenix remain outstanding. Flight Engine next after Amon, design pending. Build/runtime unverified; prior compile workflow failed with logs unavailable.

## 2026-12-16 — Sustained techniques and Phoenix source pass

User approved 50%/3 per second Dherrsaiqa, 75%/5 per second Flame Warrior, and 100%/100 consumption Phoenix. Both sustained modes recast-dismiss and terminate at zero. Source now includes server-owned sustained state, confirmed resource payments, ordinary M1 routing, shared per-activation target PvP budgets, mastery and blade generation on landed attacks, manual cleanup/recovery reservation, Full Equip warrior cast lock, M5 alternate Phoenix and actual timed aimed travel. Legacy ordinary ambient decay is replaced by approved upkeep while sustained, and paused during Phoenix charge; environmental gains remain. Phoenix uses the existing 60-tick windup/22-tick travel, former Extreme range/radius and base damage, spends on release and samples release aim rather than automatically targeting. Existing Dherrsaiqa geometry/base damage, Susanoo M1 timing and native blade attack power provide provisional swing behavior; no new independently tuned damage profile is asserted. Mutually exclusive enhanced M1 controllers prevent duplicate attacks. Existing spell IDs and cooldowns retained. Added separate combat visual synchronization and provisional attached sword vortex, behind-player warrior swing animation and articulated six-winged phoenix. These are legacy shader/bloom preview effects, NOT production VeilFX acceptance. Pure resource test assertions added, not executed yet. Remaining: Berka wall (contact damage/pushback tuning pending), magical-fire absorption, stage-specific movesets, production VFX and animation, alternate wave behavior polish, full compile/runtime and multiplayer validation. Non-Fire fire-element generation remains undecided. Flight Engine still next after Amon.
