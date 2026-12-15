# Amon — Metal Vessel implementation checkpoint

Status: **IN PROGRESS — binding source committed; build and playtest unverified.** This is not a complete Djinn discipline or playable combat implementation.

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
