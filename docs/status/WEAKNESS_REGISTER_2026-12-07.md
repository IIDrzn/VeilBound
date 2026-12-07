# Project-wide weakness register — 2026-12-07

Evidence: user-supplied discipline audit image, current Heian screenshot, both supplied videos (sampled), prior project discussion excerpts, repository source at d47e94d484e6306bc7b0b5776298d66210d21b3f, historical source-audit and implementation-status documents. This is a follow-up register, not an exhaustive independent re-audit of all 2,251 tree entries. Earlier findings are risks to verify, not confirmed defects unless noted. Latest explicit decisions supersede earlier design notes.

| Discipline | Open weakness / next acceptance target |
| --- | --- |
| Cursed Energy | Consistent melee integration with reinforcement, RCT and Divergent Fist; combat guard, stun and dodge interaction. |
| Shrine | Heian arm/face clipping, repetitive red slash geometry, weak awakening and evolved skills; domain floor/poses and lifecycle need runtime acceptance. Source confirmed previous slash repeats cross-cuts and Cleave only handled entity contact. |
| Limitless | Consolidate Infinity/shield/projectile, domain and phase interaction rules. |
| Kagune | Full transformation framework missing per supplied audit; validate appendage placement and combat transitions. |
| Hollow | Complex rebirth, transformation and acquisition rules; verify lifecycle and survival reachability. |
| Soul Reaper | Many form/relic controllers; reconcile cleanup and ownership. Zanpakuto remain sword-compatible relics. |
| Fullbring | Overlap with spirit mechanics; check seals and restoration. |
| Quincy | The Almighty reported unimplemented; Ransotengai and temporal compatibility require validation. |
| Ki | Cross-form balancing/presentation, SSJ aura, circular Super Nova and Final Explosion pressure waves; upward Ki Flight Space route supersedes gateway as primary access. |
| Divine Ki | Rose aura, divine weapons/attacks and endgame distinction; Hakai approved, visuals still need acceptance. |
| Sharingan | Dimension travel, intangibility and invulnerability interactions. |
| Temporal | Cross-system synchronization, time stop cleanup and compatibility. |
| Devil Fruit | Gear Fifth reported missing. Gum-Gum belongs to Devil Fruit, linear mastery of previous abilities, slim/accessory compatibility, duplicated limbs, Gear Fourth visuals and Rocket reach to verify. |
| Shadow | Less extensive progression than flagship disciplines. |
| Vampirism/Hamon | Smaller content pool; expand only after explicit scope approval. |
| Other techniques | Quirks, Stands, Ice, Metal, Wither and general magic have uneven depth; preserve stable IDs. |
| Elemental disciplines | Historical implementation status includes paused/incomplete phases and manual checks; reconcile against current source before claiming completion. |

## Cross-cutting priorities
- Fluid server-authoritative combat (stun/guard/dodge/air launch and pursuit), no regressions to vanilla immunity rules outside approved rework, lock-on jitter and animation blending.
- Model-attached effects across classic/slim skins, overlays, armor, accessories and first/third-person. No redundant limbs or pose passes. Supreme tier needs independent visual language and full staged presentation; preserve billboard aura family, procedural 3D, animated parallax and emissivity. No impact-frame regression.
- Preserve Veil Matrix, persistent mastery, existing IDs/ordinals and saves. No universal energy. Weapon rarity bonuses main-hand only; appearance independent of rarity. Do not reinterpret previous armor/accessory decisions without reconciling latest explicit equipment rules.
- Space looks convincingly like space, access via upward Ki Flight, gate visuals still open. Super Dragon Ball 5% per 4096x4096 region, 24-hour randomized original-region respawn, six approved wishes and eligible-only individual Supreme wishes. Other Supreme designs deferred for separate approval.
- Record source evidence separately from build, shader, dedicated-server and rendered acceptance. The current patch is not a complete mod audit.

## Heian patch acceptance
Compare the current supplied screenshots and videos with updated classic/slim models in idle, M1, guard, entry, chant, slash, Furnace and incomplete domain; rotate camera and test accessories. Compare World Cutting Slash and Cataclysmic Cleave against their base versions. Hit ground and vertical walls while Cleave is enabled; check face-oriented web and ordinary mining/protection behavior. Verify form duration/cooldown and reload/dimension/death cleanup. Direct block web is visual only; irregular non-full block surfaces may need raycast/conformity refinement. Furnace and incomplete-domain presentation remain separate open visual tuning tasks. No build or runtime acceptance asserted by this register.
