# P0 follow-up — remaining catalog handler review

Pinned Java source: 46223e51b1dcfd8dfc1ee086fe78dfc37281d057. Registry IDs unchanged. Build: [run 48450004964](https://github.com/IIDrzn/VeilBound/actions/runs/48450004964), compileJava SUCCESS. Prior documentation commit b75c2ec also compiled successfully (run 48448713299). No gameplay tests performed.

The following 43 prior gaps have a source path and representative effect/geometry or timing. Non-damaging utilities and forms do not require an invented raw HP value. These are source traces, not exhaustive handler acceptance or numerical gameplay sign-off. Values are base/config defaults unless noted; rank in code is often zero-based, mastery is 1–5. All paths below are relative to src/main/java/dev/maxmod/.

| Stable ID | Handler | Source evidence / limits |
|---|---|---|
| air_fist | WindTechniques.java | Empty-hand enhancement; knockback 4/8 awakened, secondary push radius 2.4 × wind size. |
| soundwave_disruption | WindTechniques.java | Silence toggle; awakened 8/9 × size soundwave/push. |
| jet_stream | JetStream.java, FormBalance.java | 75/120s M1, 90/108s M5; momentum and exhaustion specialty. |
| tempest_sovereign | WindMomentum.java | Wind size 1–2, removes 10-point cast consumption. |
| cursed_energy | AnimeMagic.java, CurseBalance.java | Confirmed native hit proc, odds 1/500 to 1/50; ordinary proc raw 24. Native+proc interaction still needs audit. |
| mud_wall | MagicCasting.java, EarthBalance.java | 3×3 wall, shift M3+ 5×3; 3×8 ascending ramp. 80/130 tick default lifetime plus rank. |
| ore_smelt | ElementalMagic.java | Up to 1+rank raw/ore items to ingots. |
| ore_extract | ElementalMagic.java | Ray 6; correct pickaxe, rank-gated ores, permission checks. |
| flame_mirage | ElementalMagic.java | 75 tick reactive window; awakened bolt raw 7 × snapshot scale, shares retaliation budget. |
| flame_resistance | FireProgression.java | 20% fire mitigation/mastery, M5 cancellation. |
| flame_shield | ElementalMagic.java | 180 tick base duration, projectile defense formula with 85% maximum, shared retaliation budget. |
| infernal_heart | FireProgression.java, FireBalance.java | Environmental heat and default cooldown reduction .10+.05×(mastery−1). |
| black_flame_attunement | FireProgression.java | Black profile gate and variant selection. |
| infernal_manifestation | FireProgression.java | 60–90s default duration, 180s recovery; normal heat +10/s. |
| black_infernal_manifestation | FireProgression.java | Same configured timing; black heat +20/s. |
| bringer_light | Fullbring.java | 5+.5×rank dash; rebound 5.5+.5×rank, wall probe 2.6. |
| fullbring_mantle | Fullbring.java, FormBalance.java | 60/60s M1, 72/54s M5; Cross Fang variants. |
| featherfall | UtilityMagic.java | Slow Falling, base 320 ticks. |
| waylight | UtilityMagic.java | Night Vision, base 1500 ticks. |
| waymark | UtilityMagic.java | Stored precise per-dimension position and bearing; transmission helper range 128. |
| cleanse | UtilityMagic.java | Poison/Nausea removal, combat tag gate. |
| mender | UtilityMagic.java | Repair max(12,max durability/10)+3×rank, costs 2 or 1 XP levels. |
| recall | UtilityMagic.java | 240 tick anchor, 32 block return, safe unobstructed position. |
| spiritual_pressure | GravityMagic.java | 105 tick base, 8.25/13 radius; PvP limit 8.25; slows and velocity damping. |
| gravity_sovereign | GravityMagic.java, FormBalance.java | 75/120s M1, 90/108s M5; longer mob grasp and expanded pressure. |
| divine_ki | KiProfiles.java | DivineCombat specialty +4%/mastery, no independent attack. |
| instant_transmission | ExpansionMagic.java, UtilityMagic.java | 64-block linked ally; 128-block stored waypoint. |
| legendary_super_saiyan | AscendedMagic.java | 75/240s M1, 90/216s M5; 120 qualifying ticks per stage; shortening idle windows. |
| super_saiyan_rose | DivineCombat.java | 75/240s M1, 90/216s M5; 80% divine windup except Hakai. |
| ultra_instinct | AscendedMagic.java | Same standard SS timing; 20–60% auto evasion, fatigue +16% incoming damage. |
| lava_walker | ElementalMagic.java | 600 tick base duration, lava immunity, practice every 6 blocks traveled. |
| thunder_ascension | StormMagic.java | 75/120s M1, 90/108s M5; reduces storm windup 12 ticks Raigo/4 others. |
| blut_vene | QuincyMagic.java | 150/210 ticks, 3/5 hits; timed and ordinary PvP/PvE mitigation. |
| hirenkyaku | QuincyMagic.java | 6/7.5 block glide, 1/2 airborne uses. |
| vollstandig | QuincyMagic.java, FormBalance.java | 75/120s M1, 90/108s M5; advanced Blut, glide and mark. |
| antithesis | QuincyMagic.java | Mark 16 blocks, 60/120 ticks, records 20 HP; reversal raw .65/.85 × recorded, caps 5/12 PvP/PvE. |
| shadow_sneak | ShadowMagic.java | Brightness ≤7 hides; scale .55; hostile targeting cleared within 64. |
| kamui | EyeMagic.java | Target range 12, nonplayer return 1200 ticks; player return path still needs full review. |
| time_accelerate | TimeTechniques.java | 180 tick zone; bounds ±8 horizontally, ±4 vertically; growth sampling. |
| guiding_light | RitualSpells.java | Consumes torch/soul torch/fire charge, following light, protected air placement. |
| till_the_world | RitualSpells.java | 10-block ray or 50×50 field, 72 tiles/tick. |
| water_summon | RitualSpells.java | Bucket + 1 ice or 4 snow blocks. |
| lava_summon | RitualSpells.java | Bucket + 1 magma block. |

## Source changes and additional acceptance
- Flame Mirage delayed bolt and retaliation now share the activation token; Flame Shield retaliation likewise shares one token for its window. Elemental bolt carries its own token throughout travel. Normal fire remains vanilla environmental damage, outside the attributed token. Existing afterimage/other retaliation paths must still be tested.
- Flame Shield projectile reduction is clamped to 85%, preventing negative or unbounded damage from heat/config combinations. This is a new tuning decision, subject to gameplay approval.
- Antithesis uses caster-aware damage scaling, with its existing local 5 HP PvP / 12 HP PvE caps and healing limited to recorded/actual damage. Direct-impact mode set in TechniqueBalance.
- Switching normal/black Infernal while active no longer refreshes fallback duration reservation.
- Test all 43 rows for actual cooldown, behavior, permissions, mastery and config. Measure Mirage impact plus burn, Shield burn across repeated attackers, high-heat mitigation, Antithesis actual reversal and heal, and Infernal variant switch then relog. All NOT TESTED.
- P0 remains open for complete attack variant/secondary damage accounting and gameplay approval. No claim that every attack is fully balanced merely because a source path is documented.
