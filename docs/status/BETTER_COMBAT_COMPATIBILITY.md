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
