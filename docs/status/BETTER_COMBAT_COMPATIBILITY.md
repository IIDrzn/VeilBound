# Better Combat optional integration — 0.72.41

Target: original Better Combat 3.2.2+26.2 for NeoForge, Minecraft 26.2. Do not confuse it with similarly named mods. Install its required Player Animation Library and Cloth Config from the release dependency listing on both client and server as appropriate.

Upstream references:
- https://github.com/ZsoltMolnarrr/BetterCombat
- https://github.com/ZsoltMolnarrr/BetterCombat/tree/26.2
- https://github.com/ZsoltMolnarrr/BetterCombat/blob/26.2/common/src/main/resources/data/bettercombat/weapon_attributes/sword.json

Veilbound ships data/maxmod/weapon_attributes/asauchi.json inheriting the sword preset. Asauchi, awakened Zanpakuto, Shikai, Tensa Zangetsu, Dangai and concealed Mugetsu appearance are state/model variants of the registered Asauchi, not separate weapon IDs. The upstream preset adds a three-move one-handed combo, with base damage multiplier 1 and zero range bonus. Actual hitboxes and timing follow Better Combat. Physical relic ownership and Veilbound ability rules remain authoritative.

No hard dependency and no extra attack-event listener. With Better Combat installed, CombatMelee skips its delayed cancellation/replay path to preserve native combo context; existing damage/cast listeners remain registered. Busy clash cancellation remains before this guard. This deliberately disables the delayed supernatural melee-clash queue in that configuration, not spell clashes. Without the mod the prior behavior is unchanged.

Not verified: combined launch, custom player model poses and offhand animations, unarmed reinforcement in Better Combat's optional unarmed configuration, all multi-target proc behavior, special manifested non-item weapons, or full melee-clash parity. Do not claim full support until manual tests. Test single target and multiple targets, damage once per actual hit, curse triggers, progression, relic ownership, cast interference and both with/without the mod. Do not add a second damage processing hook to compensate without tracing the original hit pipeline.
