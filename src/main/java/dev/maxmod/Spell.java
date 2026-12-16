package dev.maxmod;

import net.minecraft.network.chat.Component;

public enum Spell {
    FIREBALL("fireball", 0xff663c, Tier.D, Category.COMBAT, 40, "Wind up and hurl a burning projectile."),
    WATER_BULLETS("water_bullets", 0x49caff, Tier.D, Category.COMBAT, 24, "Fire three shots in quick succession."),
    UPDRAFT("updraft", 0x96f7ce, Tier.D, Category.UTILITY, 100, "Launch upward and drift down safely."),
    MUD_WALL("mud_wall", 0xe2a467, Tier.D, Category.UTILITY, 120, "Raise a temporary wall of summoned mud."),
    STEAM_BEAM("steam_beam", 0xf4dbd2, Tier.C, Category.COMBAT, 94, "Sweep a beam of scalding steam."),
    SPIRIT_BALL("spirit_ball", 0x8ae8ff, Tier.S, Category.ULTIMATES, 600, "Charge overhead. Recast to throw."),
    FLASH_STEP("flash_step", 0xd3b3ff, Tier.B, Category.UTILITY, 45, "Long directional blink; alternate casts mark a return point."),
    DECAY_GRASP("decay_grasp", 0xc4d367, Tier.B, Category.COMBAT, 150, "Pull in and wither the closest target."),
    BLOOD_TENDRILS("blood_tendrils", 0xd93257, Tier.C, Category.FORMS, 90, "Start with one frail tendril. Falling sanity and mastery unlock four tendrils, four larger tendrils and six frayed tendrils. Recast to dismiss."),
    BLOOD_BEAM("blood_beam", 0xff385a, Tier.B, Category.COMBAT, 120, "Channel a piercing beam. Recast to stop."),
    MUGETSU("mugetsu", 0xa990e5, Tier.SS, Category.FORMS, 0, "With Tensa Zangetsu released, enter Dangai. Recast to release Mugetsu."),
    HOLLOWFICATION("hollowfication", 0xf54a60, Tier.A, Category.FORMS, 1200, "Boost combat stats and regenerate. Mask coverage grows from one fifth at M1 to a complete mask at M5."),
    BLACK_WHIP("black_whip", 0x9b83d0, Tier.A, Category.UTILITY, 100, "Pull a target to you or grapple to a block."),
    WAYLIGHT("waylight", 0xffcb6a, Tier.D, Category.UTILITY, 340, "See in darkness for 75 seconds."),
    WATERLUNG("waterlung", 0x4adad4, Tier.D, Category.UTILITY, 620, "Refill your air and breathe underwater."),
    FEATHERFALL("featherfall", 0xd7f7ff, Tier.D, Category.UTILITY, 400, "Drift safely for 16 seconds."),
    WAYMARK("waymark", 0xa1e581, Tier.D, Category.UTILITY, 25, "Track a personal point. Sneak-cast to move it."),
    RECALL("recall", 0xbaacff, Tier.A, Category.UTILITY, 920, "Mark safe ground. Cast again within 12 seconds."),
    CLEANSE("cleanse", 0xa0dcc7, Tier.C, Category.UTILITY, 400, "Clear poison and nausea from yourself."),
    MENDER("mender", 0xf4ad80, Tier.C, Category.UTILITY, 220, "Spend two levels to repair a held gathering tool."),
    PROSPECTOR("prospector", 0xffa182, Tier.C, Category.TOGGLES, 0, "Toggle a trail to visible, exposed ore."),
    PESQUISA("pesquisa", 0xa98dff, Tier.A, Category.TOGGLES, 0, "Toggle private marks on hostile mobs through walls."),
    SONIDO("sonido", 0xecd9ff, Tier.B, Category.UTILITY, 56, "Short Hollow blink that breaks enemy target locks; evolved Hollow forms can gain a reserve step."),
    GRAN_REY_CERO("gran_rey_cero", 0x58deff, Tier.S, Category.ULTIMATES, 600, "Charge a widening blast that carves terrain."),
    BALA("bala", 0xf26ea5, Tier.B, Category.COMBAT, 54, "Launch a small, fast Hollow orb."),
    CERO("cero", 0xfc577e, Tier.A, Category.COMBAT, 140, "Charge and release a destructive beam."),
    HIERRO("hierro", 0xdad9e6, Tier.B, Category.UTILITY, 380, "Brace against the next hostile mob hit."),
    CERO_DOBLE("cero_doble", 0xfa826f, Tier.A, Category.COMBAT, 156, "Release two charged beams in quick succession."),
    NEGACION("negacion", 0xf0ca8f, Tier.B, Category.UTILITY, 380, "Soften projectiles from hostile mobs."),
    CAJA_NEGACION("caja_negacion", 0x9a6bde, Tier.A, Category.COMBAT, 340, "Seal a lesser hostile mob in a dark pocket for 10 seconds."),
    GARGANTA_ECHO("garganta_echo", 0xbcacff, Tier.D, Category.UTILITY, 400, "Open a temporary Garganta for 10 seconds. Interact to travel between Hueco Mundo and the return location. Cannot travel in combat."),
    KI_FLIGHT("ki_flight", 0x98efff, Tier.A, Category.UTILITY, 440, "Glide, then recast to descend. Hold sneak to brake at M2 and hover at M3. M5 normal flight has unlimited duration. Fly straight up to the Overworld build limit to reach Space."),
    SOLAR_FLARE("solar_flare", 0xffffff, Tier.A, Category.COMBAT, 280, "Disorient nearby hostile mobs with white light."),
    KAMEHAMEHA("kamehameha", 0x83c4ff, Tier.S, Category.ULTIMATES, 420, "Charge at your right hip. Recast to fire."),
    KI_BLAST("ki_blast", 0xffc676, Tier.B, Category.COMBAT, 58, "Fire a quick concentrated burst of ki."),
    DESTRUCTO_DISC("destructo_disc", 0xffdf69, Tier.S, Category.ULTIMATES, 460, "Grow a disc overhead. Recast to throw."),
    KI_BARRIER("ki_barrier", 0x8ce8f0, Tier.A, Category.UTILITY, 360, "Reduce damage from hostile mobs for five seconds."),
    CENTIPEDE("centipede", 0xe23869, Tier.S, Category.FORMS, 320, "Enter with one Centipede tail. Mastery lets falling sanity unlock two tails, then the six-limb form."),
    KAMEHAMEHA_QUICK("kamehameha_quick", 0x68aaff, Tier.B, Category.COMBAT, 110, "Charge a narrow beam. M2 enables early release, M3 enables sneak-channel, and M4 unlocks Wide Beam."),
    DESTRUCTO_DISC_QUICK("destructo_disc_quick", 0xffdf69, Tier.B, Category.COMBAT, 150, "Throw a small ki disc that stops at cover."),
    SUPER_SAIYAN("super_saiyan", 0xffd864, Tier.B, Category.FORMS, 900, "Power up into Super Saiyan for 55 seconds."),
    DANKU("danku", 0xb6f1ff, Tier.A, Category.UTILITY, 320, "Raise a directional barrier against beams and projectiles."),
    DRAGON_FIST("dragon_fist", 0xffa62d, Tier.S, Category.ULTIMATES, 620, "Charge a close-range blow that staggers bosses."),
    INSTANT_TRANSMISSION("instant_transmission", 0xf6df92, Tier.A, Category.UTILITY, 420, "Sneak-cast to set a Waymark. Cast to return."),
    DIVERGENT_FIST("divergent_fist", 0x84b7ff, Tier.B, Category.TOGGLES, 0, "Toggle a delayed cursed-energy hit on melee attacks."),
    BOOGIE_WOOGIE("boogie_woogie", 0xb394f6, Tier.A, Category.UTILITY, 182, "Swap with a target. Sneak-cast to throw a rock."),
    WATER_PRISON("water_prison", 0x52c9ff, Tier.C, Category.COMBAT, 200, "Hold a hostile mob in water. Taking a hit breaks the bind."),
    BLUE("blue", 0x408bff, Tier.A, Category.COMBAT, 320, "Summon a gravity orb for five seconds. Recast to dismiss."),
    WATER_WALKING("water_walking", 0x68d6f3, Tier.D, Category.UTILITY, 280, "Run across water for 12 seconds. Sneak to dive."),
    ZOLTRAAK("zoltraak", 0xc3eafa, Tier.D, Category.COMBAT, 42, "Fire a fast, narrow bolt of magic."),
    HAINAWA("hainawa", 0xffd274, Tier.C, Category.COMBAT, 160, "Bind a hostile mob and interrupt its attack."),
    HAMON_OVERDRIVE("hamon_overdrive", 0xffb85b, Tier.C, Category.COMBAT, 110, "Throw five rapid punches that sear undead."),
    ICE_MAKE_LANCE("ice_make_lance", 0x94e2ff, Tier.B, Category.COMBAT, 135, "Throw an ice spear that pins hostile mobs."),
    BLACK_FLASH("black_flash", 0xe54155, Tier.A, Category.COMBAT, 360, "Arm, land a melee hit, then recast within five ticks."),
    REVERSAL_RED("reversal_red", 0xff3859, Tier.A, Category.COMBAT, 280, "Repel targets. Hit Blue to trigger a Hollow Nuke."),
    SPECIAL_BEAM_CANNON("special_beam_cannon", 0xffd677, Tier.S, Category.ULTIMATES, 540, "Charge a spiraling beam that pierces targets."),
    SENBONZAKURA_KAGEYOSHI("senbonzakura_kageyoshi", 0xf59bd2, Tier.S, Category.ULTIMATES, 720, "Mark three lanes and sweep them with blade petals."),
    BRINGER_LIGHT("bringer_light", 0x80ffe6, Tier.B, Category.UTILITY, 88, "Dash twice. Aim at a nearby wall to rebound."),
    BADGE_GUARD("badge_guard", 0xd5f4ec, Tier.B, Category.UTILITY, 125, "Hold the bound key to manifest a spiritual tsuba guard. No held badge required. Uses the normal guard and recovery rules."),
    CRESCENT_FANG("crescent_fang", 0xa7dfcb, Tier.A, Category.COMBAT, 180, "Energy Blast: hold to charge up to six spinning blades; repeated shots lose blades until recovered."),
    FULLBRING_MANTLE("fullbring_mantle", 0xe9f7e7, Tier.A, Category.FORMS, 850, "Summon armor and give sword swings an energy edge."),
    CROSS_FANG("cross_fang", 0xed354f, Tier.S, Category.COMBAT, 240, "Release a large cross-shaped black spiritual slash in Clad-Type or Complete Fullbring."),
    FINAL_EXPLOSION("final_explosion", 0xffd355, Tier.SS, Category.ULTIMATES, 2400, "Charge for 10 seconds and unleash an expanding blast."),
    THE_WORLD("the_world", 0xf5dd82, Tier.S, Category.COMBAT, 1800, "Stop time in a 50-block cube for six seconds. Cast it to counter an active stop."),
    LEGACY_REMOVED_TECHNIQUE("removed_technique", 0, Tier.SS, Category.COMBAT, 0, ""),
    HOLLOW_REBIRTH("hollow_rebirth", 0xe82652, Tier.SS, Category.FORMS, 0, ""),
    HOLLOW_REHEARSAL("hollow_rehearsal", 0xe82652, Tier.SS, Category.FORMS, 0, "Creative only. Preview the secret Hollow awakening."),
    AEGIS_STEP("aegis_step", 0xe4ba7c, Tier.C, Category.UTILITY, 200, "Four-block directional ward step with two seconds of Resistance I."),
    RIFT_PIN("rift_pin", 0xc891ee, Tier.C, Category.COMBAT, 130, "Fire a spirit line that slows hostile mobs."),
    SUTURE("suture", 0x8de7bd, Tier.C, Category.UTILITY, 340, "Heal an aimed-at living target and clear poison."),
    CLASS_DRAW_CUT("class_draw_cut", 0xe0c4a5, Tier.D, Category.CLASS, 55, "Step forward with a quick sword slash."),
    CLASS_STEEL_PARRY("class_steel_parry", 0xe0c4a5, Tier.C, Category.CLASS, 150, "Time a brief guard to deflect a frontal hit and open a counterattack."),
    CLASS_CRESCENT_EDGE("class_crescent_edge", 0xe0c4a5, Tier.B, Category.CLASS, 260, "Send a short crescent of force from your blade."),
    CLASS_RISING_CUT("class_rising_cut", 0xe0c4a5, Tier.B, Category.CLASS, 260, "Launch a light mob and follow it upward. Against players, deal damage without lifting them."),
    CLASS_CROSSING_BLADES("class_crossing_blades", 0xe0c4a5, Tier.A, Category.CLASS, 420, "Strike twice across intersecting lanes. Targets at the crossing take one stronger hit."),
    CLASS_BLADE_STORM("class_blade_storm", 0xe0c4a5, Tier.S, Category.CLASS, 800, "Mark a lane and send timed waves down it, leaving gaps opponents can use."),
    CLASS_HEAVEN_SPLITTER("class_heaven_splitter", 0xe0c4a5, Tier.SS, Category.CLASS, 1800, "Brace for a single, towering sword wave that temporarily carves a wide lane through eligible terrain."),
    CLASS_WALL_KICK("class_wall_kick", 0xaea0f5, Tier.D, Category.CLASS, 55, "Push off a nearby wall for height or a change of direction."),
    CLASS_SMOKE_VEIL("class_smoke_veil", 0xaea0f5, Tier.C, Category.CLASS, 150, "Drop a smoke cloud that disrupts mob tracking and obscures movement."),
    CLASS_SUBSTITUTION("class_substitution", 0xaea0f5, Tier.B, Category.CLASS, 260, "Plant a decoy and recast to retreat to it while it remains nearby."),
    CLASS_SHADOW_WIRE("class_shadow_wire", 0xaea0f5, Tier.B, Category.CLASS, 260, "Throw a line that briefly slows an enemy or pulls you toward a block."),
    CLASS_CLONE_FEINT("class_clone_feint", 0xaea0f5, Tier.A, Category.CLASS, 420, "Send decoys down two paths while you dash along a third."),
    CLASS_NIGHT_RAID("class_night_raid", 0xaea0f5, Tier.S, Category.CLASS, 800, "Mark three strike points you can see and dash between them in sequence."),
    CLASS_THOUSAND_SHADOWS("class_thousand_shadows", 0xaea0f5, Tier.SS, Category.CLASS, 1800, "Charge a wide field of shadow strikes with visible lanes and brief openings between waves."),
    CLASS_SPIRIT_LIGHT("class_spirit_light", 0x94e8ec, Tier.D, Category.CLASS, 55, "Summon a small guiding light that follows you."),
    CLASS_SOUL_THREAD("class_soul_thread", 0x94e8ec, Tier.C, Category.CLASS, 150, "Fire a spirit line that briefly marks a target for the caster."),
    CLASS_SPIRIT_WARD("class_spirit_ward", 0x94e8ec, Tier.B, Category.CLASS, 260, "Protect yourself or an aimed-at ally against one incoming magic hit."),
    CLASS_ECHO_WALK("class_echo_walk", 0x94e8ec, Tier.B, Category.CLASS, 260, "Reveal nearby hostile mobs through walls in short pulses."),
    CLASS_SEAL_CIRCLE("class_seal_circle", 0x94e8ec, Tier.A, Category.CLASS, 420, "Slow enemies inside a visible ward and weaken their outgoing spell damage."),
    CLASS_REQUIEM_GATE("class_requiem_gate", 0x94e8ec, Tier.S, Category.CLASS, 800, "Open a gate that draws in hostile mobs before releasing a spirit wave. Players feel a weaker pull."),
    CLASS_ASTRAL_CONVERGENCE("class_astral_convergence", 0x94e8ec, Tier.SS, Category.CLASS, 1800, "Gather spirits into a large overhead sphere and send down a delayed, telegraphed blast."),
    CLASS_BRACE("class_brace", 0xe2bb6e, Tier.D, Category.CLASS, 55, "Gain brief frontal damage reduction while you hold your ground."),
    CLASS_AEGIS_STEP("class_aegis_step", 0xe2bb6e, Tier.C, Category.CLASS, 150, "Blink four blocks with a short burst of Resistance."),
    CLASS_BASTION("class_bastion", 0xe2bb6e, Tier.B, Category.CLASS, 260, "Raise a directional barrier that absorbs a limited number of hits."),
    CLASS_ESCORT("class_escort", 0xe2bb6e, Tier.B, Category.CLASS, 260, "Move to a nearby ally and briefly reduce their incoming damage."),
    CLASS_SHIELD_BREAKER("class_shield_breaker", 0xe2bb6e, Tier.A, Category.CLASS, 420, "Charge forward behind a shield and interrupt a charging mob on hit."),
    CLASS_CITADEL("class_citadel", 0xe2bb6e, Tier.S, Category.CLASS, 800, "Raise a barrier ring that intercepts a limited number of projectiles."),
    CLASS_LAST_STAND("class_last_stand", 0xe2bb6e, Tier.SS, Category.CLASS, 1800, "Charge and raise a fortress ward. The Warden absorbs some damage meant for allies inside, up to a fixed cap."),
    CLASS_EMBER_SPARK("class_ember_spark", 0x7be0bd, Tier.D, Category.CLASS, 55, "Start a small fire at range or light an unlit campfire."),
    CLASS_ICE_PATH("class_ice_path", 0x7be0bd, Tier.C, Category.CLASS, 150, "Create temporary ice across a short stretch of water."),
    CLASS_GALE_BURST("class_gale_burst", 0x7be0bd, Tier.B, Category.CLASS, 260, "Push nearby enemies back with a cone of wind."),
    CLASS_STONE_SPIRE("class_stone_spire", 0x7be0bd, Tier.B, Category.CLASS, 260, "Raise a temporary pillar for climbing or cover."),
    CLASS_THUNDER_FORK("class_thunder_fork", 0x7be0bd, Tier.A, Category.CLASS, 420, "Fire lightning that branches to two nearby eligible enemies without repeating targets."),
    CLASS_STORMFRONT("class_stormfront", 0x7be0bd, Tier.S, Category.CLASS, 800, "Lay down a moving band of rain and wind, with marked lightning strikes along its route."),
    CLASS_CATACLYSM("class_cataclysm", 0x7be0bd, Tier.SS, Category.CLASS, 1800, "Charge a ground eruption that expands in rings and temporarily fractures eligible blocks."),
    CLASS_HEAVY_JAB("class_heavy_jab", 0xf18b72, Tier.D, Category.CLASS, 55, "Throw a short-range punch with an extra shove."),
    CLASS_VAULT_KICK("class_vault_kick", 0xf18b72, Tier.C, Category.CLASS, 150, "Dash into a kick or vault across a small gap."),
    CLASS_COUNTER_RUSH("class_counter_rush", 0xf18b72, Tier.B, Category.CLASS, 260, "Briefly brace against a blow, then close the distance if the guard catches a hit."),
    CLASS_GROUND_POUND("class_ground_pound", 0xf18b72, Tier.B, Category.CLASS, 260, "Dive from the air and land in a small shockwave."),
    CLASS_IRON_BARRAGE("class_iron_barrage", 0xf18b72, Tier.A, Category.CLASS, 420, "Deliver a rapid punch sequence that ends early if the target escapes your reach."),
    CLASS_BREAKER_STEP("class_breaker_step", 0xf18b72, Tier.S, Category.CLASS, 800, "Drive forward into a heavy blow that sends a pressure wave down a lane."),
    CLASS_MOUNTAIN_BREAKER("class_mountain_breaker", 0xf18b72, Tier.SS, Category.CLASS, 1800, "Wind up a two-fist slam that sends a broad, terrain-fracturing shockwave forward."),
    CLASS_QUICKSHOT("class_quickshot", 0xa7d8f2, Tier.D, Category.CLASS, 55, "Fire a fast, straight energy shot."),
    CLASS_FLARE_ARROW("class_flare_arrow", 0xa7d8f2, Tier.C, Category.CLASS, 150, "Light an area at range and briefly reveal nearby hostile mobs."),
    CLASS_SNARE_SHOT("class_snare_shot", 0xa7d8f2, Tier.B, Category.CLASS, 260, "Pin a hostile mob in place or briefly slow a player."),
    CLASS_RECOIL_SHOT("class_recoil_shot", 0xa7d8f2, Tier.B, Category.CLASS, 260, "Fire a short burst and use its recoil to hop backward."),
    CLASS_RICOCHET("class_ricochet", 0xa7d8f2, Tier.A, Category.CLASS, 420, "Fire a shot that bounces once off a solid surface."),
    CLASS_METEOR_VOLLEY("class_meteor_volley", 0xa7d8f2, Tier.S, Category.CLASS, 800, "Mark a wide area for a sequence of falling projectiles with visible impact points."),
    CLASS_HORIZON_BREAKER("class_horizon_breaker", 0xa7d8f2, Tier.SS, Category.CLASS, 1800, "Charge a long-range piercing shot that hits enemies in its lane and temporarily cuts through eligible terrain."),
    CLASS_FIRST_AID("class_first_aid", 0xa5e7ae, Tier.D, Category.CLASS, 55, "Restore a small amount of your own health after a short channel."),
    CLASS_SUTURE("class_suture", 0xa5e7ae, Tier.C, Category.CLASS, 150, "Heal the teammate you aim at and clear poison."),
    CLASS_TRIAGE("class_triage", 0xa5e7ae, Tier.B, Category.CLASS, 260, "Divide a heal between two nearby injured allies."),
    CLASS_REMEDY("class_remedy", 0xa5e7ae, Tier.B, Category.CLASS, 260, "Clear one harmful effect from an ally and grant a short grace period against that effect."),
    CLASS_RESCUE_LINE("class_rescue_line", 0xa5e7ae, Tier.A, Category.CLASS, 420, "Pull a consenting teammate a short distance toward safety."),
    CLASS_RALLY("class_rally", 0xa5e7ae, Tier.S, Category.CLASS, 800, "Give nearby allies temporary absorption and a limited cleanse."),
    CLASS_SANCTUARY("class_sanctuary", 0xa5e7ae, Tier.SS, Category.CLASS, 1800, "Charge a visible field that pulses capped healing and removes one harmful effect per ally during its lifetime."),
    HEILIG_BOGEN("heilig_bogen", 0x85ecff, Tier.C, Category.COMBAT, 52, "Hold your cast key to draw. Release to fire a spirit arrow."),
    HIRENKYAKU("hirenkyaku", 0xa8efff, Tier.B, Category.UTILITY, 84, "Reishi glide in your movement direction; one aerial glide per jump (two when ascended)."),
    BLUT_VENE("blut_vene", 0x72a9ff, Tier.B, Category.UTILITY, 180, "Blue veins guard the next three hits. Time the first for a stronger guard."),
    BLUT_ARTERIE("blut_arterie", 0xf192ba, Tier.A, Category.COMBAT, 180, "Empower your next fully drawn spirit arrow, or three releases in Vollständig."),
    VOLLSTANDIG("vollstandig", 0xcaf9ff, Tier.S, Category.FORMS, 950, "Awaken Reishi wings and enhance ordinary Quincy techniques. Base duration 30 seconds."),
    ANTITHESIS("antithesis", 0xa6adff, Tier.SS, Category.ULTIMATES, 1450, "Mark a rival and recast to reverse part of the damage they dealt to you."),
    CHIDORI("chidori", 0x85c7ff, Tier.A, Category.COMBAT, 182, "Charge lightning in your hand and dash into one thrust."),
    KIRIN("kirin", 0xc4daff, Tier.S, Category.ULTIMATES, 800, "Mark an outdoor impact point. Thunder speeds up the windup."),
    RAIGO("raigo", 0xb2bbff, Tier.SS, Category.ULTIMATES, 2100, "Charge a thunder sphere for eight seconds. Damage interrupts the charge."),
    LAVA_SUMMON("lava_summon", 0xff7642, Tier.C, Category.UTILITY, 140, "Transmute one off-hand magma block into lava in a main-hand empty bucket."),
    WATER_SUMMON("water_summon", 0x57b7f7, Tier.D, Category.UTILITY, 60, "Transmute one ice or four snow blocks in the off hand into a main-hand water bucket."),
    GUIDING_LIGHT("guiding_light", 0xffd37d, Tier.D, Category.UTILITY, 90, "Consume a torch, soul torch or fire charge to manifest a shoulder light. Recast to extinguish."),
    TILL_THE_WORLD("till_the_world", 0xb9a070, Tier.D, Category.UTILITY, 20, "Transmute exposed soil. Alternate cast inscribes a 50 × 50 field."),
    CLEAVE("cleave", 0xe26779, Tier.A, Category.TOGGLES, 0, "Toggle cursed cuts on landed melee swings."),
    DISMANTLE("dismantle", 0xda4460, Tier.S, Category.COMBAT, 340, "Unleash a wide cursed slash that carves a lane. Heian: Shift + forward + cast with a prepared Incantation releases Spatial Severance."),
    BLOOD_SUCK("blood_suck", 0xd73758, Tier.B, Category.COMBAT, 160, "Drain blood from a living mob in reach."),
    FREEZING_GRASP("freezing_grasp", 0x98e2ff, Tier.A, Category.COMBAT, 230, "Freeze a grabbed mob solid and deal ice damage."),
    LEGENDARY_SUPER_SAIYAN("legendary_super_saiyan", 0xb1ff32, Tier.SS, Category.FORMS, 1450, "Go berserk and grow stronger while you keep fighting."),
    ULTRA_INSTINCT("ultra_instinct", 0xdbeaff, Tier.SS, Category.FORMS, 1750, "Boost combat stats and dodge attacks. Right-click to step behind a target."),
    SHADOW_SNEAK("shadow_sneak", 0x8069a9, Tier.B, Category.TOGGLES, 0, "Fade into dim places. Light reveals you immediately."),
    SHADOW_CLONE_JUTSU("shadow_clone_jutsu", 0xa788d9, Tier.A, Category.COMBAT, 340, "Summon short-lived shadow clones to fight nearby mobs."),
    EXPLOSIVE_TOUCH("explosive_touch", 0xf58cba, Tier.A, Category.COMBAT, 260, "Mark a held item. Recast to detonate it wherever it is carried."),
    REVERSE_CURSED_TECHNIQUE("reverse_cursed_technique", 0x91dfc3, Tier.A, Category.UTILITY, 420, "Hold the cast key to heal yourself. Damage interrupts the channel. Heian doubles self-healing per pulse and shortens the channel."),
    LOCK_ON("lock_on", 0xdccf92, Tier.D, Category.PASSIVES, 0, "Learn this passive to unlock the target lock key."),
    BLACK_FLAME_ATTUNEMENT("black_flame_attunement", 0xff7033, Tier.S, Category.PASSIVES, 0, "Passive. Mastered fire spells can use black flames."),
    FLAME_BLADE("flame_blade", 0xff7033, Tier.C, Category.COMBAT, 65, "Carve downward with a wave of fire."),
    SPEED_DEMON("speed_demon", 0xff7033, Tier.B, Category.COMBAT, 240, "Sprint with a fire trail and burn enemies on contact."),
    SUPER_NOVA("super_nova", 0xff7033, Tier.SS, Category.ULTIMATES, 1500, "Charge an overhead sun. Recast to throw it."),
    FIRE_PALM("fire_palm", 0xff7033, Tier.D, Category.COMBAT, 42, "Blast a wide cone of fire at close range."),
    FIRE_CLONE("fire_clone", 0xff7033, Tier.B, Category.COMBAT, 285, "Summon a fire clone that attacks hostile mobs and burns on contact."),
    FLAME_SHIELD("flame_shield", 0xff7033, Tier.B, Category.COMBAT, 250, "Gain fire resistance, partially reduce hostile attack damage, and burn enemies who strike you."),
    FLAME_MIRAGE("flame_mirage", 0xff7033, Tier.B, Category.COMBAT, 320, "Counter a hit with a burst of fire and step behind your attacker."),
    STONE_WALK("stone_walk", 0xba9468, Tier.C, Category.TOGGLES, 40, "Ride a temporary stone pillar. Jump to rise and sneak to lower."),
    ROCK_THROW("rock_throw", 0xba9468, Tier.C, Category.COMBAT, 90, "Gather rock in front of you. Recast to throw."),
    EARTH_CARVE("earth_carve", 0xba9468, Tier.B, Category.COMBAT, 140, "Cut a temporary crater into the ground ahead."),
    EARTH_PRISON("earth_prison", 0xba9468, Tier.A, Category.COMBAT, 330, "Trap a target in a temporary stone cell."),
    ORE_EXTRACT("ore_extract", 0xba9468, Tier.B, Category.UTILITY, 180, "Work a stone or deepslate block for a small ore yield."),
    ORE_SMELT("ore_smelt", 0xba9468, Tier.C, Category.UTILITY, 75, "Smelt one raw ore held in either hand."),
    LAVA_THROW("lava_throw", 0xe04e27, Tier.A, Category.COMBAT, 210, "Gather molten rock in front of you. Recast to throw."),
    LAVA_CARVE("lava_carve", 0xe04e27, Tier.S, Category.COMBAT, 420, "Open a temporary molten crater ahead."),
    LAVA_PRISON("lava_prison", 0xe04e27, Tier.S, Category.COMBAT, 520, "Summon a temporary cell of molten rock."),
    FLOOR_IS_LAVA("floor_is_lava", 0xe04e27, Tier.S, Category.COMBAT, 1700, "Raise molten ground over a 50 × 50 area with a safe 3 × 3 center."),
    REVERSE_GRAVITY("reverse_gravity", 0xa98aff, Tier.B, Category.COMBAT, 125, "Arm a slap that reverses a target's gravity for two seconds."),
    INCREASE_GRAVITY("increase_gravity", 0xa98aff, Tier.B, Category.TOGGLES, 50, "Toggle heavy slaps that stack gravity and eventually deal damage."),
    SPIRITUAL_PRESSURE("spiritual_pressure", 0xa98aff, Tier.A, Category.COMBAT, 360, "Raise gravity throughout the area around you."),
    ULTIMATE_PLANETARY_BALL("ultimate_planetary_ball", 0xa98aff, Tier.SS, Category.ULTIMATES, 1900, "Arm a slap that launches a target and forms a collapsing gravity field."),
    REPEL_ALL("repel_all", 0xa98aff, Tier.S, Category.COMBAT, 420, "Push away foes and overhead blocks in a dome that follows you for 10 seconds."),
    INFINITY("infinity", 0xa98aff, Tier.S, Category.TOGGLES, 800, "Stop approaching shots for ten seconds. Recast to end early."),
    ROTATE_GRAVITY("rotate_gravity", 0xa98aff, Tier.A, Category.UTILITY, 180, "Rotate gravity to walk on walls and ceilings. Recast to rotate again."),
    GRAVITY_GRASP("gravity_grasp", 0xa98aff, Tier.A, Category.COMBAT, 380, "Grab a target at range. Aim to move it and recast to let go."),
    INTANGIBILITY("intangibility", 0xcf4163, Tier.A, Category.UTILITY, 260, "Phase through solid walls and avoid damage for a short time."),
    KAMUI("kamui", 0xcf4163, Tier.S, Category.UTILITY, 520, "Enter your private pocket. Use on a target to send them to theirs."),
    SUSANO_FORM("susano_form", 0xcf4163, Tier.SS, Category.FORMS, 1300, "Shift-cast to manifest and advance unlocked Susanoo stages. Normal recast dismisses; attack from Stage II onward."),
    TIDAL_WAVE("tidal_wave", 0x56caff, Tier.A, Category.COMBAT, 340, "Send a wide wall of water forward to damage and push targets."),
    WATER_PILLAR("water_pillar", 0x56caff, Tier.B, Category.TOGGLES, 100, "Toggle a moving platform above water. Hold Jump to raise it."),
    WATER_TENTACLES("water_tentacles", 0x56caff, Tier.B, Category.FORMS, 90, "Summon four water limbs for lashes, guarding and a double jump."),
    TIME_STOP_CONDENSED("time_stop_condensed", 0xddaf5c, Tier.S, Category.COMBAT, 1800, "Stop time in a 10-block cube for 10 seconds."),
    TIME_SLOW("time_slow", 0xddaf5c, Tier.A, Category.COMBAT, 340, "Slow an aimed target to one-twentieth speed briefly."),
    TIME_ACCELERATE("time_accelerate", 0xddaf5c, Tier.S, Category.UTILITY, 690, "Accelerate crop growth, animal growth, movement and cooldown recovery in an area."),
    ACCELERATED_AGING("accelerated_aging", 0xddaf5c, Tier.A, Category.COMBAT, 450, "Age a target rapidly for five seconds. Weakness gives way to damage."),
    PHASE_DROP("phase_drop", 0xcf4163, Tier.A, Category.COMBAT, 430, "Phase your target through the floor briefly."),
    CRIMSON_EDGE("crimson_edge", 0xeb486e, Tier.B, Category.COMBAT, 125, "Sweep a crackling blade of crimson energy."),
    SLICING_EXORCISM("slicing_exorcism", 0xeb486e, Tier.A, Category.COMBAT, 270, "Hurl three converging arcs of compressed blood magic."),
    CRIMSON_BINDING("crimson_binding", 0xeb486e, Tier.B, Category.COMBAT, 230, "Send flowing crimson ribbons that loop around and bind the first target hit."),
    CRIMSON_BLOOM("crimson_bloom", 0xeb486e, Tier.S, Category.ULTIMATES, 660, "Gather hostile mobs into a crimson field, then unfold a devastating bloom. Successful hits refresh Blood techniques."),
    LAVA_WALKER("lava_walker", 0xff592b, Tier.B, Category.UTILITY, 360, "Walk on lava for 30 seconds. Also activates with The Floor Is Lava."),
    FUGA("fuga", 0xff572d, Tier.SS, Category.ULTIMATES, 1600, "Stand still to charge a cursed flame arrow that erupts on impact."),
    AIR_GUST("air_gust", 0xc0eee5, Tier.D, Category.COMBAT, 65, "Fire a short gust that pushes targets away."),
    AIR_FIST("air_fist", 0xc0eee5, Tier.B, Category.TOGGLES, 85, "Wrap your fists in wind for quadruple barehanded knockback."),
    AIR_VORTEX("air_vortex", 0xc0eee5, Tier.B, Category.COMBAT, 220, "Constrict the air around a target's head."),
    TORNADO("tornado", 0xc0eee5, Tier.S, Category.COMBAT, 580, "A traveling funnel lifts targets and tears up temporary terrain."),
    TRI_TORNADO("tri_tornado", 0xc0eee5, Tier.S, Category.COMBAT, 820, "Send three smaller funnels along diverging paths."),
    AIR_WALK("air_walk", 0xc0eee5, Tier.A, Category.TOGGLES, 190, "Walk through the air. Jump to rise and crouch to descend."),
    AIR_BARRIER("air_barrier", 0xc0eee5, Tier.A, Category.COMBAT, 260, "Face incoming attacks to block them with layered winds."),
    SOUNDWAVE_DISRUPTION("soundwave_disruption", 0xc0eee5, Tier.B, Category.TOGGLES, 100, "Mute your footsteps and personal sounds until recast."),
    MEGA_TORNADO("mega_tornado", 0xc0eee5, Tier.SS, Category.ULTIMATES, 1500, "Gather wind for three seconds, then unleash a massive traveling funnel."),
    HOLLOW_PURPLE("hollow_purple", 0xbd76ff, Tier.S, Category.ULTIMATES, 780, "Fuse Blue and Red into an aimed blast. Charges for three seconds."),
    INFERNAL_MANIFESTATION("infernal_manifestation", 0xff6629, Tier.S, Category.FORMS, 1000, "Become a flaming skeleton and empower your Fire spells."),
    THUNDER_ASCENSION("thunder_ascension", 0xc4edff, Tier.S, Category.FORMS, 1400, "Wind up Lightning techniques faster."),
    GRAVITY_SOVEREIGN("gravity_sovereign", 0x8e65ee, Tier.S, Category.FORMS, 1400, "Expand Heavy Grav Zone and hold hostile mobs longer with Gravity Grasp."),
    ENLIGHTENMENT("enlightenment", 0xa6bbff, Tier.S, Category.FORMS, 1400, "Improve Blue's pull and extend Infinity briefly."),
    RESURRECCION("resurreccion", 0xf18c9e, Tier.S, Category.FORMS, 1400, ""),
    SHRINE_MANIFESTATION("shrine_manifestation", 0xee354d, Tier.SS, Category.FORMS, 1800, "Awaken the curse to strengthen Cleave, widen Dismantle, and expand Fuga."),
    FLAME_RESISTANCE("flame_resistance", 0xffa558, Tier.B, Category.PASSIVES, 0, "Train near fire to reduce fire damage. At M5, become immune to ordinary fire."),
    INFERNAL_HEART("infernal_heart", 0xff663c, Tier.B, Category.PASSIVES, 0, "Generate Heat and shorten Fire cooldowns near fire, lava, or magma."),
    BLACK_INFERNAL_MANIFESTATION("black_infernal_manifestation", 0xa463ff, Tier.SS, Category.FORMS, 1250, "Transform into a blackened skeleton and awaken Black Flame on every Fire cast."),
    WIND_MOMENTUM("wind_momentum", 0xc0eee5, Tier.B, Category.PASSIVES, 0, "Build Momentum by moving to increase the size of Wind techniques."),
    AERODYNAMIC("aerodynamic", 0xc0eee5, Tier.B, Category.PASSIVES, 0, "Build Momentum faster and lose it more slowly when stationary."),
    FEATHER_BODY("feather_body", 0xc0eee5, Tier.B, Category.PASSIVES, 0, "Train through airborne movement to reduce ordinary fall damage."),
    JET_STREAM("jet_stream", 0x99e9ed, Tier.S, Category.FORMS, 3600, "Awaken the Wind discipline with stronger Wind techniques and greater aerial mobility."),
    TEMPEST_SOVEREIGN("tempest_sovereign", 0x8edce9, Tier.SS, Category.PASSIVES, 0, "Wind techniques no longer consume Momentum."),
    ATMOSPHERIC_COLLAPSE("atmospheric_collapse", 0xbbeeff, Tier.SS, Category.ULTIMATES, 2400, "Compress the atmosphere into an expanding pressure wave."),
    WATER_VAPOR("water_vapor", 0x7bdcf1, Tier.B, Category.PASSIVES, 0, "Draw water from the atmosphere outside the Nether."),
    STEAM_ENGINE("steam_engine", 0xb7e8ee, Tier.B, Category.PASSIVES, 0, "Combine mastery of Fireball and Water to unlock Steam techniques."),
    STEAM_SPLIT("steam_split", 0xb7e8ee, Tier.A, Category.COMBAT, 200, "Sweep two opposing Steam Beams around you."),
    STEAM_VEIL("steam_veil", 0xb7e8ee, Tier.B, Category.UTILITY, 240, "Conceal an area in a cloud of steam."),
    PRESSURE_RELEASE("pressure_release", 0xcdeef4, Tier.S, Category.COMBAT, 420, "Release an expanding shockwave of compressed steam."),
    PRIMORDIAL_TIDE("primordial_tide", 0x82e9f5, Tier.S, Category.FORMS, 3600, "Awaken Water and Steam. Press Sneak to switch between Liquid and Vapor."),
    OCEANIC_COLLAPSE("oceanic_collapse", 0x98e9ff, Tier.SS, Category.ULTIMATES, 2400, "Gather and compress water into an expanding oceanic shockwave."),
    MINERAL_AFFINITY("mineral_affinity", 0xc8b59a, Tier.B, Category.PASSIVES, 0, "Improve mineral extraction and unlock advanced Metal techniques."),
    GEOLOGICAL_AFFINITY("geological_affinity", 0xae946e, Tier.B, Category.PASSIVES, 0, "Reduces the inventory cost of Earth and Lava techniques."),
    STONE_SKIN("stone_skin", 0xb2aaa0, Tier.B, Category.PASSIVES, 0, "Reduces physical damage while standing on geological ground."),
    SUMMON_SWORDS("summon_swords", 0xcad9e4, Tier.B, Category.COMBAT, 200, "Suspend metal swords. Recast to launch them, or sneak-recast to orbit."),
    LIGHTNING_BOLT("lightning_bolt", 0x94dfff, Tier.D, Category.COMBAT, 45, "Fire a bolt of electricity."),
    CHAIN_LIGHTNING("chain_lightning", 0xa9dfff, Tier.C, Category.COMBAT, 90, "Send electricity jumping between nearby enemies."),
    LIGHTNING_FIST("lightning_fist", 0x8bdfff, Tier.C, Category.TOGGLES, 100, "Shock with melee hits. Every fifth punch calls down magical lightning."),
    LIGHTNING_CLOAK("lightning_cloak", 0xb1eaff, Tier.B, Category.TOGGLES, 220, "Move faster and shock enemies you run past."),
    STATIC_CHARGE("static_charge", 0xc6eaff, Tier.B, Category.PASSIVES, 0, "Every fifth Lightning charge enhances the triggering technique."),
    BLOOD_REGENERATION("blood_regeneration", 0xe14c65, Tier.B, Category.PASSIVES, 0,
            "Use hunger to restore health. At M5, Blood techniques become free of Vitality costs."),
    CURSED_ENERGY("cursed_energy", 0x7d9bff, Tier.B, Category.PASSIVES, 0,
            "Direct melee hits can trigger Black Flash. Successful Black Flashes raise its chance."),
    INFINITE_VOID("infinite_void", 0xa5aaff, Tier.SS, Category.ULTIMATES, 3600, "Enclose enemies in a domain of information overload."),
    SHRINE_DOMAIN("shrine_domain", 0xb9253d, Tier.SS, Category.ULTIMATES, 3600, "Enclose enemies in a domain of repeated slashes."),
    SUDO_VASTO_LORDE("sudo_vasto_lorde", 0xb73e53, Tier.SS, Category.FORMS, 2400, "Manifest a controlled, incomplete Vasto Lorde form."),
    GETSUGA_TENSHO("getsuga_tensho", 0x9adcf9, Tier.B, Category.COMBAT, 145, "With your Zanpakutō released, send a crescent of spirit energy forward."),
    BANKAI("bankai", 0xb32f48, Tier.S, Category.FORMS, 1000, "Release Tensa Zangetsu to enhance Soul Reaper techniques."),
    RANSOTENGAI("ransotengai", 0x8cdeff, Tier.A, Category.PASSIVES, 0, "Spiritual threads reduce ordinary Slowness while you move."),
    FULL_POWER_GETSUGA("full_power_getsuga", 0x9adcf9, Tier.A, Category.COMBAT, 440, "Charge your released Zanpakutō and unleash an enlarged, full-power Getsuga Tenshō."),
    SPIRITUAL_POTENTIAL("spiritual_potential", 0xffd77a, Tier.S, Category.PASSIVES, 0, "A dragon's permanent blessing. Increase eligible technique damage by 10%."),
    DIVINE_KNOWLEDGE("divine_knowledge", 0xf5d58b, Tier.A, Category.UTILITY, 300, "Retired inspection technique."),
    HAKAI("hakai", 0x9b45dd, Tier.SS, Category.COMBAT, 2400, "Charge destruction energy and strike a single visible target."),
    DIVINE_KI("divine_ki", 0xd881bf, Tier.A, Category.PASSIVES, 0, "Divine techniques grow stronger through mastery."),
    GOD_SPLIT_CUT("god_split_cut", 0xe357ad, Tier.B, Category.COMBAT, 120, "Manifest a divine blade and release a close-range crescent."),
    BLACK_KAMEHAMEHA("black_kamehameha", 0xcf4d9a, Tier.A, Category.COMBAT, 440, "Charge and release a concentrated divine beam."),
    SUPER_SAIYAN_ROSE("super_saiyan_rose", 0xe58bc4, Tier.SS, Category.FORMS, 3600, "Manifest the fourth Ki awakening."),
    DIVINE_ENERGY_SCYTHE("divine_energy_scythe", 0xd44298, Tier.S, Category.COMBAT, 600, "Manifest a temporary divine scythe during Rosé."),
    DIVINE_RIFT("divine_rift", 0xb445ac, Tier.S, Category.COMBAT, 1200, "Open a bounded divine rupture with the manifested scythe."),
    SUBSTITUTION("substitution", 0xcbb5e0, Tier.B, Category.DODGE, 180, "Leave a decoy that runs toward your opponent and dissolves in smoke."),
    WIND_STEP("wind_step", 0xb6ffe8, Tier.B, Category.DODGE, 100, "Airy directional dodge; range scales with Wind Momentum."),
    LIGHTNING_FLICKER("lightning_flicker", 0x8ce7ff, Tier.A, Category.DODGE, 240, "Four lightning-coated steps spaced half a second apart."),
    KI_BURST_STEP("ki_burst_step", 0xffdc8a, Tier.B, Category.DODGE, 100, "Boost in your full three-dimensional look direction."),
    KAGUNE_VAULT("kagune_vault", 0xe54870, Tier.B, Category.DODGE, 120, "Use your current Kagune stance to vault. Centipede pounces forward."),
    CURSED_REINFORCEMENT_STEP("cursed_reinforcement_step", 0x58b9ff, Tier.B, Category.DODGE, 120, "Short dodge with a full-body cursed aura; red when afflicted by Sukuna. Heian extends ground range and enables directional aerial propulsion; jump + dodge lifts from the ground."),
    SHADOW_STEP("shadow_step", 0x68558d, Tier.B, Category.DODGE, 160, "Hop into the shadows and become invisible for 1.5 seconds."),
    GRAVITY_SHIFT("gravity_shift", 0xb4a1ff, Tier.A, Category.DODGE, 220, "Three omnidirectional steps with temporarily reduced gravity."),
    GUM_PISTOL("gum_pistol",0xc091e8,Tier.B,Category.COMBAT,80,"Pistol / Jet Stamp / Giant Pistol / Kong Gun. Changes with your active gear."),
    GUM_GATLING("gum_gatling",0xc091e8,Tier.B,Category.COMBAT,120,"Gatling / Jet Gatling / Giant Gatling / Kong Organ. Changes with your active gear."),
    GUM_BAZOOKA("gum_bazooka",0xc091e8,Tier.A,Category.COMBAT,160,"Bazooka / Jet Bazooka / Giant Axe / King Kong Gun. Changes with your active gear."),
    GUM_ROCKET("gum_rocket",0xc091e8,Tier.B,Category.UTILITY,85,"Rocket / Jet Rocket / Giant Rocket / Bound Rocket. Elastic terrain-assisted movement with sustained pull toward distant terrain."),
    GUM_GEARS("gum_gears",0xc091e8,Tier.A,Category.FORMS,0,"Tap to enter Gear Second or return to base. Shift + cast to advance through unlocked gears."),
    RUBBER_PHYSIOLOGY("rubber_physiology",0xc091e8,Tier.B,Category.PASSIVES,0,"Reduced fall and lightning damage while a rubber technique is equipped. Submersion suppresses rubber power."),
    RUBBER_REBOUND("rubber_rebound",0xc091e8,Tier.B,Category.DODGE,100,"Elastic directional spring dodge; changes with your gear."),
    HEIAN_ERA("heian_era",0xe62b47,Tier.SS,Category.FORMS,36000,"Supreme form. Eight-second incarnation, 120 seconds active, 30-minute recovery. Evolves Shrine techniques. Four-hit empty-hand chain; guard while casting Dismantle or Fuga. Sneak + recast prepares two Supreme Incantations; add left/right/back for one focused Dismantle/Fuga/Shrine incantation. Sneak + Shrine: Concentration; with left: Open; with right: Sealed; with back: Furnace. Alternate landed Shrine cuts to prime Furnace. Spatial Severance, enhanced self RCT and aerial Reinforcement Step are available during incarnation."),
    CURSED_INCANTATION("cursed_incantation",0xc13c53,Tier.A,Category.UTILITY,600,"Retired; reserved for save compatibility."),
    FLASH_STEP_ASSAULT("flash_step_assault",0xd3b3ff,Tier.B,Category.COMBAT,100,"Circle a target with Flash Step and open a melee combo."),
    POINT_BLANK_CERO("point_blank_cero",0xfc577e,Tier.B,Category.COMBAT,180,"Hold a target briefly and release a close-range Cero finisher."),
    RED_COUNTER("red_counter",0xff3859,Tier.B,Category.COMBAT,160,"Prepare a short counter window that repels an incoming melee attacker."),
    BLUE_IMPACT("blue_impact",0x408bff,Tier.B,Category.COMBAT,120,"Pull a target into melee range and start a combo."),
    METEOR_COMBINATION("meteor_combination",0xffc676,Tier.B,Category.COMBAT,150,"Deliver a rapid combination ending in knockback."),
    FLAME_FIST("flame_fist",0xff7033,Tier.B,Category.COMBAT,100,"Charge a fist with flame and finish with a burst."),
    KAGUNE_IMPALE("kagune_impale",0xe54870,Tier.B,Category.COMBAT,200,"Use a stance-specific impale. Refined tendrils can cast a tunneling trap."),
    MAGIC_PULSE("magic_pulse",0x85dbff,Tier.D,Category.UTILITY,20,"Emit a harmless magic signal in a nine-by-nine area."),
    WALL_PLACEMENT("wall_placement",0xe8be72,Tier.D,Category.UTILITY,20,"Mark two locations to build a one-block-high wall; sneak cast repeats one block higher."),
    FLOOR_PLACEMENT("floor_placement",0xe8be72,Tier.D,Category.UTILITY,20,"Mark two corners to build a floor; sneak cast repeats one block higher."),
    PILLAR_RAISE("pillar_raise",0xe8be72,Tier.D,Category.UTILITY,20,"Mark two heights to build a pillar at the first location."),
    CONSTRUCTION_FILL("construction_fill",0xe8be72,Tier.C,Category.UTILITY,40,"Mark two corners to fill an area; sneak cast the second corner to build only its shell."),
    HARDENED_BLOOD("hardened_blood",0xb52548,Tier.C,Category.TOGGLES,120,"Manifest crimson crystal gauntlets that reinforce barehanded hits and apply Blood Coated. Recast to dismiss."),
    BLOOD_RETURN("blood_return",0xce3659,Tier.C,Category.COMBAT,180,"Recall your Blood Coated marks within 12 blocks, lightly drawing targets closer and restoring a little health."),
    FLOWING_RED_SCALES("flowing_red_scales",0xd83755,Tier.A,Category.FORMS,40,"Burst physical enhancement. Vitality upkeep rises with extended use. Mastery 5 unlocks Stack with sneak-cast or an alternate binding."),
    FULLBRING_CLAD("fullbring_clad",0x1e1323,Tier.B,Category.FORMS,900,"Manifest spiritual clothing and an arm-bound blade."),
    SPIRITUAL_BLADE("spiritual_blade",0xed354f,Tier.C,Category.TOGGLES,120,"Draw or sheathe the spiritual blade while Fullbring is active."),
    BRINGER_KICK("bringer_kick",0x39e89c,Tier.C,Category.COMBAT,120,"A Bringer Light melee combo finisher."),
    FULLBRING_GETSUGA("fullbring_getsuga",0xedae32,Tier.A,Category.ULTIMATES,280,"Release a golden spirit crescent in Complete Fullbring."),
    ENERGY_INFUSION("energy_infusion",0xed354f,Tier.C,Category.TOGGLES,120,"Infuse the manifested weapon. Mutually exclusive melee coating."),
    ENERGY_BARRAGE("energy_barrage",0xed354f,Tier.S,Category.ULTIMATES,560,"Release three six-bladed spiritual projectiles with a shared damage budget. Consumes Complete Fullbring."),
    FROST_NOVA("frost_nova",0x8fddff,Tier.C,Category.COMBAT,160,"Release a close-range ring of frost that slows enemies."),
    FROST_WARD("frost_ward",0xb7edff,Tier.B,Category.UTILITY,360,"Briefly gain Resistance behind a crystalline shell."),
    GLACIAL_SURGE("glacial_surge",0x74c8f1,Tier.A,Category.COMBAT,420,"Send crystalline spires down a short, unobstructed corridor."),
    WHITEOUT("whiteout",0xc3f4ff,Tier.S,Category.ULTIMATES,880,"Release a wide glacial burst that slows hostile targets."),
    HR_PRESSURE_STRIKE("hr_pressure_strike",0xd7dce1,Tier.C,Category.COMBAT,100,"Release a short physical pressure wave."),
    HR_BURST_STEP("hr_burst_step",0xc4cbd0,Tier.B,Category.DODGE,32,"Dodge in your movement direction with a short physical burst. Without movement input, evade backward."),
    HR_IRON_STANCE("hr_iron_stance",0x9ea6ae,Tier.B,Category.UTILITY,340,"Brace for a short period of physical Resistance."),
    HR_SKYBREAK("hr_skybreak",0xe3e5e8,Tier.S,Category.ULTIMATES,760,"Release a broad physical shockwave."),
    SPATIAL_FOLD("spatial_fold",0x9b8bdb,Tier.C,Category.UTILITY,140,"Fold a short stretch of visible space to a safe landing."),
    RIFT_ANCHOR("rift_anchor",0x83b9ec,Tier.B,Category.UTILITY,200,"Record a safe location in one of three persistent anchor slots. Sneak-cast to cycle slots."),
    SPATIAL_SHEAR("spatial_shear",0xb0a1ef,Tier.A,Category.COMBAT,320,"Send a narrow spatial fracture through visible space."),
    RIFT_GATE("rift_gate",0xb9b3fa,Tier.S,Category.UTILITY,900,"Open a personal portal ahead to your selected, previously visited anchor. Walk into the aperture and sneak to cross; the anchor becomes your return point."),
    EMBER_INSTINCT("ember_instinct",0xff8050,Tier.D,Category.PASSIVES,0,"Take 5% less fire damage."),
    TIDAL_INSTINCT("tidal_instinct",0x55c8ed,Tier.D,Category.PASSIVES,0,"Take 10% less drowning damage."),
    STONE_INSTINCT("stone_instinct",0xb49a77,Tier.D,Category.PASSIVES,0,"Mine stone and ores 5% faster with a pickaxe."),
    BREEZE_INSTINCT("breeze_instinct",0xa9e6d5,Tier.D,Category.PASSIVES,0,"Take 10% less ordinary fall damage."),
    SPARK_INSTINCT("spark_instinct",0xaaa7ff,Tier.D,Category.PASSIVES,0,"Take 10% less lightning damage."),
    HR_RISING_IMPACT("hr_rising_impact",0xd7dce1,Tier.B,Category.COMBAT,130,"Launch a nearby enemy into the air with a physical impact."),
    HR_AIR_CANNON("hr_air_cannon",0xd7dce1,Tier.A,Category.COMBAT,200,"Send a concentrated pressure front through an unobstructed corridor."),
    HR_COUNTER_STANCE("hr_counter_stance",0xd7dce1,Tier.B,Category.UTILITY,180,"Brace briefly to reduce the next hostile hit and open a reflex counter window."),
    HR_FLASH_ASSAULT("hr_flash_assault",0xd7dce1,Tier.A,Category.COMBAT,180,"Close the gap to an enemy and perform a short three-impact sequence."),
    HR_METEOR_CRASH("hr_meteor_crash",0xd7dce1,Tier.S,Category.COMBAT,360,"Descend from the air and release a shockwave on landing."),
    HR_WALL_KICK("hr_wall_kick",0xd7dce1,Tier.B,Category.UTILITY,90,"Push away from a nearby wall once per airborne excursion."),
    HR_GROUND_RUPTURE("hr_ground_rupture",0xd7dce1,Tier.A,Category.COMBAT,240,"Send a ground-level pressure wave forward and temporarily fracture eligible terrain."),
    HR_LIMIT_BREAK("hr_limit_break",0xd7dce1,Tier.S,Category.ULTIMATES,1200,"Temporarily amplify physical attack, movement and attack speed for twelve seconds without an aura."),
    HR_ABSOLUTE_PHYSIQUE("hr_absolute_physique",0xd7dce1,Tier.SSS,Category.FORMS,3600,"Perfected physical form. Thirty seconds of enhanced physiology, cracked footsteps and amplified air shockwaves."),
    SPEED_BARRAGE("speed_barrage",0xffdb43,Tier.C,Category.COMBAT,100,"Unleash a rapid sequence of lightning-coated strikes."),
    SPEED_DODGE("speed_dodge",0xffdb43,Tier.B,Category.DODGE,100,"Leave a lightning streak and strike enemies along a safe directional dodge."),
    LIGHTNING_THROW("lightning_throw",0xffdb43,Tier.B,Category.COMBAT,140,"Throw a concentrated streak of Speedster lightning."),
    VORTEX("speed_vortex",0xffdb43,Tier.A,Category.UTILITY,260,"Generate twin outward wind currents with spinning hands."),
    FLASH_TIME("flash_time",0xffdb43,Tier.A,Category.UTILITY,340,"Slow nearby time for five seconds. Shares Time Slow recovery."),
    TORNADO_SUMMON("tornado_summon",0xffdb43,Tier.A,Category.COMBAT,400,"Generate a tornado through rapid circular motion."),
    INFINITE_MASS_PUNCH("infinite_mass_punch",0xffdb43,Tier.S,Category.ULTIMATES,900,"Physically run repeated lightning circuits before dashing into a concentrated impact."),
    GOD_OF_SPEED("god_of_speed",0xffdb43,Tier.SS,Category.FORMS,4800,"Build five Speedforce tiers by sprinting; each adds 30% compounded speed. Stopping or casting drains the bar. Full charge empowers the next Speedster technique to SS."),
    REFINED_KAGUNE("refined_kagune",0xb92d53,Tier.SS,Category.FORMS,4800,"Manifest heavy claws or long, fast tendrils. Sneak-cast to enter or switch stances."),
    KAGUNE_DRAGON("kagune_dragon",0xde405d,Tier.SSS,Category.FORMS,36000,"Awaken with a tunneling Dragon attack. Sneak-cast to switch between Multi Sword Form and Sword Form."),
    KAGUNE_BARRAGE("kagune_barrage",0xe54870,Tier.A,Category.COMBAT,160,"Unleash a rush, sweep, spike field, or precise jab depending on your active Kagune."),
    TRUE_VASTO_LORDE("true_vasto_lorde",0xc41e44,Tier.SSS,Category.FORMS,36000,"Controlled perfected Hollow form. Development preview until the Supreme arsenal is complete."),
    AMON_FLAME("amon_flame",0xff9b36,Tier.D,Category.COMBAT,40,"Release Amon's concentrated heat from an owned Metal Vessel."),
    AMOL_SAIQA("amol_saiqa",0xe8b065,Tier.B,Category.TOGGLES,0,"Manifest Amol Saiqa; recast to restore the original vessel."),
    AMOL_BERKA("amol_berka",0xffab51,Tier.B,Category.UTILITY,160,"Manifest a six-second stationary flame wall that blocks projectiles, repels enemies and deals 4 HP per second of contact. Alternate Cast surrounds you for three seconds."),
    AMON_THERMAL_ABSORPTION("amon_thermal_absorption",0xffc76b,Tier.A,Category.UTILITY,100,"Hold to absorb nearby heat and halve incoming compatible fire damage, converting the absorbed HP into Thermal Saturation."),
    AMON_ROYAL_SWORD("amon_royal_sword",0xffdf85,Tier.A,Category.TOGGLES,0,"Manifest Amon's curved Royal Sword; recast to restore the vessel."),
    AMOL_DHERRSAIQA("amol_dherrsaiqa",0xff8042,Tier.S,Category.COMBAT,300,"At 50% Thermal Saturation, sustain an enlarged flame sword with M1 attacks; drains 3% per second. Recast to dismiss. Alternate releases a thermal wave."),
    DJINN_EQUIP_AMON("djinn_equip_amon",0xffce78,Tier.SS,Category.FORMS,4800,"Choose the starting stage in Alt Cast. Cast to equip or restore; sneak-cast to advance; sneak + back casts switch swords in Partial or Full Equip."),
    AMOL_AL_BADOR_SAIQA("amol_al_bador_saiqa",0xffb640,Tier.SS,Category.ULTIMATES,1200,"Full Equip: at 75% Thermal Saturation, manifest a warrior behind you; M1 attacks, movement allowed, other casts locked; drains 5% per second. Recast to dismiss. M5 alternate Phoenix consumes 100%.");

    public static final int DIRECT_PURPLE_WINDUP = 60;
    public static final int DIRECT_PURPLE_RADIUS = 8;

    public static final int FUGA_WINDUP = 96;
    public static final int SLOT_COUNT = 5;
    public static final int PRESET_COUNT = 4;
    public static final int SPIRIT_CHARGE_TICKS = 400;
    public static final int TENDRIL_DURATION = 2 * 60 * 20;
    public static final int BLOOD_BEAM_WINDUP = 18;
    public static final int BLOOD_BEAM_FREE_TICKS = 40;
    public static final int MUGETSU_WINDUP = 110;
    public static final int MUGETSU_TRANSFORM_TICKS = 80;
    public static final int MUGETSU_DISSIPATION_TICKS = 24;
    public static final int DANGAI_AWAKEN_TICKS = 36;
    public static final int GRAN_REY_WINDUP = 100;
    public static final int CENTIPEDE_ENTRY_TICKS = 30;
    public static final int KI_FLIGHT_TICKS = 600;
    public static final int HOLLOW_DURATION = 1200;
    public static final int SAIYAN_DURATION = 1100;
    public static final int SAIYAN_WINDUP = 32;
    public static final int SUDO_VASTO_WINDUP = 60;
    public static final int DRAGON_FIST_WINDUP = 64;
    public static final int DRAGON_FIST_DASH = 7;
    public static final int REPEL_ALL_RADIUS = 10;
    public static final int SPECIAL_BEAM_WINDUP = 76;
    public static final int SENBONZAKURA_WINDUP = 64;
    public static final int HOLLOW_PURPLE_COOLDOWN = 45 * 20;
    public static final int FULLBRING_DURATION = 900;
    public static final int FULLBRING_SUMMON_TICKS = 42;
    public static final int FULLBRING_SUMMON_REVEAL = 29;
    public static final int CROSS_FANG_WINDUP = 20;
    public static final int ENERGY_BARRAGE_WINDUP = 64;
    public static final int FINAL_EXPLOSION_WINDUP = 200;
    public static final int FINAL_EXPLOSION_RADIUS = 55;
    public static final int FINAL_EXPLOSION_RING_TICKS = 2;
    public static final int RED_ORB_FLIGHT = 6;
    public static final int BLUE_RED_RANGE = 20;
    public static final int HOLLOW_PURPLE_WINDUP = 80;
    public static final int HOLLOW_NUKE_WINDUP = 110;
    public static final int HOLLOW_PURPLE_RADIUS = 18;
    public static final int HAMON_PUNCH_SPACING = 3;
    public static final int HAMON_PUNCHES = 5;
    public static final int HEILIG_BOGEN_DRAW = 20;
    public static final int VOLLSTANDIG_DURATION = 600;
    public static final int VOLLSTANDIG_ENTRY = 48;
    public static final int CHIDORI_WINDUP = 24;
    public static final int RAIGO_WINDUP = 160;
    public final String id;
    public final int color;
    public final Tier tier;
    /** Acquisition-era tier retained for existing mastery thresholds. */
    final Tier legacyTier;
    public final Category category;
    public final int cooldown;
    public final String description;

    Spell(String id, int color, Tier tier, Category category, int cooldown, String description) {
        this.id = id;
        this.color = color;
        this.legacyTier = tier;
        this.tier = TechniqueBalance.tier(id, tier);
        this.category = category;
        this.cooldown = TechniqueBalance.cooldown(id, cooldown, this.tier.cooldownFloor);
        this.description = description;
    }

    /** UI grouping only: do not change mechanical form, cooldown or accessory rules. */
    public Category displayCategory() {
        return switch (this) {
            case KI_FLIGHT, DIVINE_ENERGY_SCYTHE -> Category.TOGGLES;
            case THE_WORLD -> Category.COMBAT;
            case SPEED_DEMON -> Category.UTILITY;
            case FLASH_STEP, SONIDO, BRINGER_LIGHT, HIRENKYAKU, AEGIS_STEP -> Category.DODGE;
            default -> category == Category.ULTIMATES ? Category.COMBAT : category;
        };
    }

    public enum Category {
        COMBAT("Combat"), UTILITY("Utility"), TOGGLES("Toggles"), FORMS("Forms"), ULTIMATES("Ultimates"), PASSIVES("Passives"), CLASS("Class"), DODGE("Dodge");

        public final String label;

        Category(String label) { this.label = label; }
    }

    /** Relic-powered technique family; deliberately separate from elemental Fire mechanics. */
    public boolean djinn() {
        return switch (this) {
            case AMON_FLAME, AMOL_SAIQA, AMOL_BERKA, AMON_THERMAL_ABSORPTION, AMON_ROYAL_SWORD, AMOL_DHERRSAIQA, DJINN_EQUIP_AMON, AMOL_AL_BADOR_SAIQA -> true;
            default -> false;
        };
    }
    public String schoolLabel() { return djinn() ? "Djinn — Amon" : school().label; }

    public enum School {
        FIRE("Fire"), EARTH("Earth"), LAVA("Lava"), GRAVITY("Gravity"), SHARINGAN("Sharingan"),
        WATER("Water"), WIND("Wind"), SPIRIT("Spirit"), BLOOD("Blood"), HOLLOW("Hollow"), KI("Ki"),
        QUINCY("Quincy"), LIGHTNING("Lightning"), SHADOW("Shadow"), CURSE("Curse"), TIME("Time"),
        FULLBRING("Fullbring"), ARCANE("Arcane"), HAMON("Hamon"), KIDO("Kidō"),
        NINJUTSU("Ninjutsu"), QUIRK("Quirk"), STAND("Stand"), VAMPIRISM("Vampirism"), KAGUNE("Kagune"),
        ICE("Ice"), STEAM("Steam"), WITHER("Wither"), METAL("Metal"), DEVIL_FRUIT("Devil Fruit"), CONSTRUCTION("Construction"), TRANSMUTATION("Transmutation"), HEAVENLY_RESTRICTION("Heavenly Restriction"), SPATIAL("Spatial"), SPEEDSTER("Speedster");

        public final String label;
        School(String label) { this.label = label; }
    }

    public School school() {
        return switch (this) {
            case WALL_PLACEMENT,FLOOR_PLACEMENT,PILLAR_RAISE,CONSTRUCTION_FILL -> School.CONSTRUCTION;
            case LAVA_SUMMON, WATER_SUMMON, GUIDING_LIGHT, TILL_THE_WORLD -> School.TRANSMUTATION;
            case FLASH_STEP_ASSAULT -> School.SPIRIT;
            case POINT_BLANK_CERO -> School.HOLLOW;
            case RED_COUNTER -> School.CURSE;
            case BLUE_IMPACT -> School.CURSE;
            case METEOR_COMBINATION -> School.KI;
            case FLAME_FIST -> School.FIRE;
            case KAGUNE_IMPALE, KAGUNE_BARRAGE -> School.BLOOD;
            case GUM_PISTOL,GUM_GATLING,GUM_BAZOOKA,GUM_ROCKET,GUM_GEARS,RUBBER_PHYSIOLOGY,RUBBER_REBOUND -> School.DEVIL_FRUIT;
            case SUBSTITUTION -> School.SHARINGAN;
            case WIND_STEP -> School.WIND;
            case LIGHTNING_FLICKER -> School.LIGHTNING;
            case KI_BURST_STEP -> School.KI;
            case KAGUNE_VAULT -> School.BLOOD;
            case CURSED_REINFORCEMENT_STEP -> School.CURSE;
            case SHADOW_STEP -> School.SHADOW;
            case GRAVITY_SHIFT -> School.GRAVITY;
            case HAMON_OVERDRIVE -> School.HAMON;
            case FIREBALL, FLAME_BLADE, SPEED_DEMON, SUPER_NOVA, FIRE_PALM, FIRE_CLONE, FLAME_SHIELD,
                    FLAME_MIRAGE, BLACK_FLAME_ATTUNEMENT, INFERNAL_MANIFESTATION,
                    FLAME_RESISTANCE, INFERNAL_HEART, BLACK_INFERNAL_MANIFESTATION -> School.FIRE;
            case MUD_WALL, PROSPECTOR, STONE_WALK, ROCK_THROW, EARTH_CARVE, EARTH_PRISON,
                    ORE_EXTRACT, ORE_SMELT, MINERAL_AFFINITY, GEOLOGICAL_AFFINITY, STONE_SKIN -> School.EARTH;
            case SUMMON_SWORDS -> School.METAL;
            case LAVA_WALKER, LAVA_THROW, LAVA_CARVE, LAVA_PRISON, FLOOR_IS_LAVA -> School.LAVA;
            case BLUE, REVERSAL_RED, INFINITY, HOLLOW_PURPLE, ENLIGHTENMENT -> School.CURSE;
            case REVERSE_GRAVITY, INCREASE_GRAVITY, SPIRITUAL_PRESSURE,
                    REPEL_ALL, ROTATE_GRAVITY, GRAVITY_GRASP, GRAVITY_SOVEREIGN -> School.GRAVITY;
            case INTANGIBILITY, KAMUI, SUSANO_FORM, PHASE_DROP -> School.SHARINGAN;
            case SHADOW_CLONE_JUTSU, CHIDORI, KIRIN, ULTIMATE_PLANETARY_BALL -> School.NINJUTSU;
            case TIDAL_WAVE, WATER_PILLAR, WATER_TENTACLES, WATER_BULLETS, WATERLUNG, WATER_PRISON, WATER_WALKING, WATER_VAPOR, PRIMORDIAL_TIDE, OCEANIC_COLLAPSE -> School.WATER;
            case STEAM_BEAM, STEAM_ENGINE, STEAM_SPLIT, STEAM_VEIL, PRESSURE_RELEASE -> School.STEAM;
            case ICE_MAKE_LANCE, FROST_NOVA, FROST_WARD, GLACIAL_SURGE, WHITEOUT -> School.ICE;
            case HR_PRESSURE_STRIKE, HR_BURST_STEP, HR_IRON_STANCE, HR_SKYBREAK, HR_RISING_IMPACT, HR_AIR_CANNON, HR_COUNTER_STANCE, HR_FLASH_ASSAULT, HR_METEOR_CRASH, HR_WALL_KICK, HR_GROUND_RUPTURE, HR_LIMIT_BREAK, HR_ABSOLUTE_PHYSIQUE -> School.HEAVENLY_RESTRICTION;
            case SPATIAL_FOLD,RIFT_ANCHOR,SPATIAL_SHEAR,RIFT_GATE -> School.SPATIAL;
            case SPEED_BARRAGE,SPEED_DODGE,LIGHTNING_THROW,VORTEX,FLASH_TIME,TORNADO_SUMMON,INFINITE_MASS_PUNCH,GOD_OF_SPEED -> School.SPEEDSTER;
            case DECAY_GRASP -> School.QUIRK;
            case UPDRAFT, FEATHERFALL, AEGIS_STEP, AIR_GUST, AIR_FIST, AIR_VORTEX, TORNADO, TRI_TORNADO, MEGA_TORNADO, AIR_WALK, AIR_BARRIER, SOUNDWAVE_DISRUPTION, WIND_MOMENTUM, AERODYNAMIC, FEATHER_BODY, JET_STREAM, TEMPEST_SOVEREIGN, ATMOSPHERIC_COLLAPSE -> School.WIND;
            case MUGETSU, RIFT_PIN, FLASH_STEP, SENBONZAKURA_KAGEYOSHI, GETSUGA_TENSHO, FULL_POWER_GETSUGA, BANKAI -> School.SPIRIT;
            case DANKU, HAINAWA -> School.KIDO;
            case CRIMSON_EDGE, SLICING_EXORCISM, CRIMSON_BINDING, CRIMSON_BLOOM, BLOOD_BEAM, BLOOD_REGENERATION, HARDENED_BLOOD, BLOOD_RETURN, FLOWING_RED_SCALES -> School.BLOOD;
            case BLOOD_TENDRILS, CENTIPEDE, REFINED_KAGUNE, KAGUNE_DRAGON -> School.BLOOD;
            case BLOOD_SUCK, FREEZING_GRASP -> School.VAMPIRISM;
            case HOLLOWFICATION, SONIDO, GRAN_REY_CERO, BALA, CERO, HIERRO, CERO_DOBLE, NEGACION,
                    CAJA_NEGACION, GARGANTA_ECHO, PESQUISA, HOLLOW_REBIRTH, HOLLOW_REHEARSAL, RESURRECCION, SUDO_VASTO_LORDE, TRUE_VASTO_LORDE -> School.HOLLOW;
            case SPIRIT_BALL, KI_FLIGHT, SOLAR_FLARE, KAMEHAMEHA, KI_BLAST, DESTRUCTO_DISC, KI_BARRIER,
                    KAMEHAMEHA_QUICK, DESTRUCTO_DISC_QUICK, SUPER_SAIYAN, DRAGON_FIST, INSTANT_TRANSMISSION,
                    SPECIAL_BEAM_CANNON, FINAL_EXPLOSION, LEGENDARY_SUPER_SAIYAN, ULTRA_INSTINCT, DIVINE_KI, GOD_SPLIT_CUT, BLACK_KAMEHAMEHA, SUPER_SAIYAN_ROSE, DIVINE_ENERGY_SCYTHE, DIVINE_RIFT, HAKAI -> School.KI;
            case HEILIG_BOGEN, HIRENKYAKU, BLUT_VENE, BLUT_ARTERIE, VOLLSTANDIG, ANTITHESIS, RANSOTENGAI -> School.QUINCY;
            case LIGHTNING_BOLT, CHAIN_LIGHTNING, LIGHTNING_FIST, LIGHTNING_CLOAK, STATIC_CHARGE, RAIGO, THUNDER_ASCENSION -> School.LIGHTNING;
            case SHADOW_SNEAK -> School.SHADOW;
            case BLACK_WHIP -> School.QUIRK;
            case HEIAN_ERA, CURSED_INCANTATION, SHRINE_MANIFESTATION, FUGA, CLEAVE, DISMANTLE, BLACK_FLASH, DIVERGENT_FIST, CURSED_ENERGY, INFINITE_VOID, SHRINE_DOMAIN,
                    REVERSE_CURSED_TECHNIQUE, BOOGIE_WOOGIE -> School.CURSE;
            case THE_WORLD, EXPLOSIVE_TOUCH -> School.STAND;
            case TIME_STOP_CONDENSED, TIME_SLOW, TIME_ACCELERATE, ACCELERATED_AGING -> School.TIME;
            case BRINGER_LIGHT, BADGE_GUARD, CRESCENT_FANG, FULLBRING_MANTLE, CROSS_FANG, FULLBRING_CLAD, SPIRITUAL_BLADE, BRINGER_KICK, FULLBRING_GETSUGA, ENERGY_INFUSION, ENERGY_BARRAGE -> School.FULLBRING;
            case WAYLIGHT, WAYMARK, RECALL, CLEANSE, MENDER, ZOLTRAAK, SUTURE, LOCK_ON -> School.ARCANE;
            default -> School.ARCANE;
        };
    }

    public enum Element {
        FIRE("Fire"), WATER("Water"), EARTH("Earth"), WIND("Wind"), LAVA("Lava"),
        ICE("Ice"), STEAM("Steam"), LIGHTNING("Lightning"), GRAVITY("Gravity"),
        BLOOD("Blood"), SHADOW("Shadow"), TIME("Time"), SPIRIT("Spirit"),
        KI("Ki"), CURSED("Curse"), DECAY("Decay"), LIGHT("Light"), ARCANE("Arcane"),
        PHYSICAL("Physical"), SPACE("Space");

        public final String label;
        Element(String label) { this.label = label; }
    }

    public Element element() {
        return switch (this) {
            case RED_COUNTER,BLUE_IMPACT -> Element.GRAVITY;
            case FLAME_FIST, AMON_FLAME, AMOL_SAIQA, AMOL_BERKA, AMON_THERMAL_ABSORPTION, AMON_ROYAL_SWORD, AMOL_DHERRSAIQA, DJINN_EQUIP_AMON, AMOL_AL_BADOR_SAIQA -> Element.FIRE;
            case METEOR_COMBINATION -> Element.KI;
            case CHIDORI, KIRIN, RAIGO -> Element.LIGHTNING;
            case BLUE, REVERSAL_RED, INFINITY, HOLLOW_PURPLE, ULTIMATE_PLANETARY_BALL, ENLIGHTENMENT -> Element.GRAVITY;
            case FUGA -> Element.FIRE;
            case DESTRUCTO_DISC, DESTRUCTO_DISC_QUICK, KI_BLAST -> Element.KI;
            case SOLAR_FLARE, GUIDING_LIGHT -> Element.LIGHT;
            case LAVA_SUMMON -> Element.LAVA;
            case WATER_SUMMON -> Element.WATER;
            case TILL_THE_WORLD -> Element.EARTH;
            case KAMUI, PHASE_DROP, INTANGIBILITY, INSTANT_TRANSMISSION, GARGANTA_ECHO,
                    CAJA_NEGACION, BOOGIE_WOOGIE, WAYMARK, RECALL -> Element.SPACE;
            case FREEZING_GRASP -> Element.ICE;
            case DECAY_GRASP -> Element.DECAY;
            case EXPLOSIVE_TOUCH -> Element.FIRE;
            case THE_WORLD -> Element.TIME;
            case BLACK_WHIP, SHADOW_CLONE_JUTSU -> Element.SHADOW;
            case LOCK_ON -> Element.PHYSICAL;
            default -> switch (school()) {
                case FIRE -> Element.FIRE;
                case WATER -> Element.WATER;
                case EARTH, METAL -> Element.EARTH;
                case WIND -> Element.WIND;
                case LAVA -> Element.LAVA;
                case ICE -> Element.ICE;
                case STEAM -> Element.STEAM;
                case LIGHTNING, SPEEDSTER -> Element.LIGHTNING;
                case GRAVITY -> Element.GRAVITY;
                case BLOOD, KAGUNE, VAMPIRISM -> Element.BLOOD;
                case SHADOW -> Element.SHADOW;
                case TIME -> Element.TIME;
                case SPIRIT, HOLLOW, QUINCY, FULLBRING, KIDO -> Element.SPIRIT;
                case KI -> Element.KI;
                case HAMON -> Element.LIGHT;
                case CURSE, SHARINGAN -> Element.CURSED;
                case WITHER -> Element.DECAY;
                case QUIRK, NINJUTSU, STAND, DEVIL_FRUIT, HEAVENLY_RESTRICTION -> Element.PHYSICAL;
                case SPATIAL -> Element.SPACE;
                case ARCANE, CONSTRUCTION, TRANSMUTATION -> Element.ARCANE;
            };
        };
    }

    public boolean retired() {
        return this == LEGACY_REMOVED_TECHNIQUE || this == NEGACION || this == KI_BARRIER
                || this == ENLIGHTENMENT || this == SHRINE_MANIFESTATION
                || this == BLACK_FLASH || this == RESURRECCION || this == DIVINE_KNOWLEDGE || this == CURSED_INCANTATION
                || this == SPIRITUAL_BLADE || this == ENERGY_INFUSION;
    }

    public boolean movementDash() {
        return this == FLASH_STEP || this == SONIDO || this == BRINGER_LIGHT || this == HIRENKYAKU || this == AEGIS_STEP || advancedDodge();
    }

    public boolean gumGum(){return switch(this){case GUM_PISTOL,GUM_GATLING,GUM_BAZOOKA,GUM_ROCKET,GUM_GEARS,RUBBER_PHYSIOLOGY,RUBBER_REBOUND -> true;default -> false;};}
    public boolean advancedDodge(){return switch(this){
        case SUBSTITUTION,WIND_STEP,LIGHTNING_FLICKER,KI_BURST_STEP,KAGUNE_VAULT,CURSED_REINFORCEMENT_STEP,SHADOW_STEP,GRAVITY_SHIFT,RUBBER_REBOUND,HR_BURST_STEP,SPEED_DODGE -> true;
        default -> false;
    };}

    /** Mutually exclusive native-melee coatings; Explosive Touch only in armed alternate mode. */
    public boolean meleeCoating() {
        return switch (this) {
            case DIVERGENT_FIST, CLEAVE, AIR_FIST, LIGHTNING_FIST, HARDENED_BLOOD, INCREASE_GRAVITY,
                 REVERSE_GRAVITY, ULTIMATE_PLANETARY_BALL, EXPLOSIVE_TOUCH -> true;
            default -> false;
        };
    }

    public boolean passive() { return category == Category.PASSIVES; }

    public boolean toggleablePassive() { return passive() && this != DIVINE_KI && this != STATIC_CHARGE && this != GEOLOGICAL_AFFINITY && this != STONE_SKIN && this != MINERAL_AFFINITY && this != BLACK_FLAME_ATTUNEMENT && this != WIND_MOMENTUM && this != AERODYNAMIC && this != FEATHER_BODY && this != JET_STREAM && this != TEMPEST_SOVEREIGN && this != ATMOSPHERIC_COLLAPSE && this != WATER_VAPOR && this != STEAM_ENGINE; }

    public boolean blackFlameAlternate() {
        return school() == School.FIRE && !passive() && category != Category.FORMS && this != GUIDING_LIGHT;
    }

    public enum Tier {
        D(20, 1, 3, 0xaed6a5),
        C(45, 1.05f, 4, 0x82d5ea),
        B(75, 1.10f, 5, 0xa1aefe),
        A(130, 1.20f, 6, 0xd7a1f6),
        S(240, 1.30f, 8, 0xffbe60),
        SS(0, 1.50f, 12, 0xff86bd),
        SSS(0, 1.75f, 18, 0xe62b47);

        private final int cooldownFloor;
        final float power;
        final float pvpLimit;
        public final int color;

        Tier(int cooldownFloor, float power, float pvpLimit, int color) {
            this.cooldownFloor = cooldownFloor;
            this.power = power;
            this.pvpLimit = pvpLimit;
            this.color = color;
        }

        float damage(float base, net.minecraft.world.entity.Entity target) {
            float scaled = base * power;
            return target instanceof net.minecraft.world.entity.player.Player ? Math.min(scaled, pvpLimit) : scaled;
        }
    }

    float damage(float base, net.minecraft.world.entity.Entity target) {
        return damageForTier(base, target, tier);
    }

    private float damageForTier(float base, net.minecraft.world.entity.Entity target, Tier effective) {
        float damage = PvPBalance.damage(this, effective, base, target);
        return target instanceof StormGuardian && element() == Element.LIGHTNING
                ? damage * (1 - LightningBalance.GUARDIAN_RESISTANCE.get().floatValue()) : damage;
    }

    
float damage(
        net.minecraft.server.level.ServerPlayer caster,
        float base,
        net.minecraft.world.entity.Entity target
) {

    return damage(caster, base, target, this == CLEAVE || this == DISMANTLE ? HeianSupreme.active(caster) : false);
}

    float damage(net.minecraft.server.level.ServerPlayer caster, float base, net.minecraft.world.entity.Entity target, boolean supreme) {
        Tier effective=supreme&&TechniqueBalance.supremeVariant(this)?Tier.SSS:tier;
        if(this==SUSANO_FORM){
            var profile=FormBalance.profile(this,EyeMagic.activeStage(caster));
            if(profile!=null)effective=profile.tier();
        }
        return damageAtTier(caster,base,target,effective,true);
    }
    /** Additive native melee effects share the native attack's reaction scaling later in the event. */
    float meleeBonus(net.minecraft.server.level.ServerPlayer caster,float base,net.minecraft.world.entity.Entity target,boolean supreme){
        return damageAtTier(caster,base,target,supreme&&TechniqueBalance.supremeVariant(this)?Tier.SSS:tier,false);
    }
    float speedforceDamage(net.minecraft.server.level.ServerPlayer caster,float base,net.minecraft.world.entity.Entity target,boolean empowered){
        return damageAtTier(caster,base,target,empowered?Tier.SS:tier,true);
    }
    private float damageAtTier(net.minecraft.server.level.ServerPlayer caster,float base,net.minecraft.world.entity.Entity target,Tier effective,boolean reaction){
    float power = BindingVow.power(caster, this, base, target)
            * FormRuntime.techniquePower(caster, this, target);

    if (category != Category.CLASS) {
        power *= AccessoryRolls.techniqueDamageMultiplier(caster) * AccessoryEffects.techniquePower(caster, this, target) * KiProfiles.damage(caster, this);
        if (Spellbook.passiveEnabled(caster, SPIRITUAL_POTENTIAL)) power *= 1.10f;
    }

    float amount=damageForTier(power, target, effective);
    // Apply the existing bounded reaction-chain scale once, after PvP limits.
    if(reaction&&target instanceof net.minecraft.world.entity.player.Player rival)
        amount*=CombatFlow.damageScale(caster,rival);
    return amount;
}


    private TechniqueProgression.Milestones configuredMilestones() {
        var defaults = TechniqueProgression.forSpell(this).mastery();
        return this == KAMUI ? SharinganBalance.kamuiRanks() : this == CURSED_ENERGY ? CurseBalance.flashRanks(defaults)
                : BloodVitality.masteryThresholds(this, FireBalance.passiveRanks(this, defaults));
    }

    public int masteryGoal() {
        if (this == HEIAN_ERA) return 30;
        var milestones = configuredMilestones();
        if (milestones != null) return milestones.m4();
        if (usesStandardDisciplineRanks()) return 120;
        return switch (legacyTier) {
            case D, C -> 1800;
            case B, A -> 1200;
            case S -> 540;
            case SS, SSS -> this == MUGETSU ? 65 : 240;
        };
    }

    public int masteryRank(int uses) {
        if (uses >= masteryGoal()) return 3;
        if (uses >= expertGoal()) return 2;
        return uses >= practicedGoal() ? 1 : 0;
    }

    public int perfectedGoal() {
        if (this == HEIAN_ERA) return 50;
        var milestones = configuredMilestones();
        if (milestones != null) return milestones.m5();
        if (usesStandardDisciplineRanks()) return 250;
        return masteryGoal() + Math.max(10, masteryGoal() / 5);
    }

    public int disciplineMasteryRank(int uses) {
        return uses >= perfectedGoal() ? 5 : masteryRank(uses) + 1;
    }

    public int recoveryRank(int uses) {
        return uses >= perfectedGoal() ? 4 : masteryRank(uses);
    }

    private int practicedGoal() {
        if (this == HEIAN_ERA) return 5;
        var milestones = configuredMilestones();
        if (milestones != null) return milestones.m2();
        return usesStandardDisciplineRanks() ? 15 : masteryGoal() / 6;
    }
    private int expertGoal() {
        if (this == HEIAN_ERA) return 15;
        var milestones = configuredMilestones();
        if (milestones != null) return milestones.m3();
        return usesStandardDisciplineRanks() ? 50 : masteryGoal() / 2;
    }

    boolean usesStandardDisciplineRanks() {
        return djinn() || school()==School.SPEEDSTER || SpatialMagic.handles(this) || HeavenlyRestriction.handles(this) || MeleeTechniques.handles(this) || gumGum() || this == BANKAI || this == GETSUGA_TENSHO || this == FULL_POWER_GETSUGA || this == BLUE || this == REVERSAL_RED || (school() == School.WIND && this != FEATHERFALL && this != AEGIS_STEP) || FireProgression.usesFireRanks(this)
                || KiProgression.usesKiRanks(this) || WaterProgression.usesWaterRanks(this)
                || EarthProgression.usesRanks(this) || WindTechniques.usesWindRanks(this)
                || BloodTechniques.usesBloodRanks(this) || this == BLOOD_REGENERATION || HollowProgression.usesRanks(this)
                || QuincyMagic.usesRanks(this) || this == LIGHTNING_BOLT || this == CHAIN_LIGHTNING || this == LIGHTNING_FIST || this == LIGHTNING_CLOAK || this == CHIDORI || this == KIRIN
                || GravityMagic.usesRanks(this)
                || this == RIFT_PIN || this == INTANGIBILITY || this == BLACK_FLASH || this == DIVERGENT_FIST
                || this == WAYLIGHT || this == FEATHERFALL || this == MENDER || this == BLOOD_SUCK || this == FREEZING_GRASP
                || this == CLEAVE || this == DISMANTLE || this == FUGA
                || this == TIME_SLOW || this == TIME_ACCELERATE || this == ACCELERATED_AGING || this == TIME_STOP_CONDENSED || this == THE_WORLD || this == SHADOW_SNEAK;
    }

    public int masteryMilestone(int uses) {
        return switch (masteryRank(uses)) {
            case 0 -> practicedGoal();
            case 1 -> expertGoal();
            default -> masteryGoal();
        };
    }

    public int cooldownAt(int rank) {
        int reduction = switch (rank) {
            case 1 -> 5;
            case 2 -> 10;
            case 3 -> 20;
            case 4 -> 25;
            default -> 0;
        };
        return (cooldown * (100 - reduction) + 99) / 100;
    }

    public int durationAt(int base, int rank) {
        return base + base * rank / 10;
    }

    public int chargeTicks() {
        return switch (this) {
            case SPIRIT_BALL -> SPIRIT_CHARGE_TICKS;
            case KAMEHAMEHA -> 160;
            case DESTRUCTO_DISC -> 240;
            default -> 0;
        };
    }

    int minChargeTicks() {
        return switch (this) {
            case SPIRIT_BALL, KAMEHAMEHA -> 40;
            case DESTRUCTO_DISC -> 60;
            default -> 0;
        };
    }

    public boolean kamehameha() { return this == KAMEHAMEHA || this == KAMEHAMEHA_QUICK; }

    public boolean destructoDisc() { return this == DESTRUCTO_DISC || this == DESTRUCTO_DISC_QUICK; }

    public Component nameText() {
        if(HeavenlyRestriction.handles(this))return Component.literal(switch(this){case HR_PRESSURE_STRIKE->"Pressure Strike";case HR_BURST_STEP->"Burst Step";case HR_IRON_STANCE->"Iron Stance";case HR_SKYBREAK->"Skybreak";case HR_RISING_IMPACT->"Rising Impact";case HR_AIR_CANNON->"Air Cannon";case HR_COUNTER_STANCE->"Counter Stance";case HR_FLASH_ASSAULT->"Flash Assault";case HR_METEOR_CRASH->"Meteor Crash";case HR_WALL_KICK->"Wall Kick";case HR_GROUND_RUPTURE->"Ground Rupture";case HR_LIMIT_BREAK->"Limit Break";case HR_ABSOLUTE_PHYSIQUE->"Absolute Physique";default->id;});
        if(this==GARGANTA_ECHO)return Component.literal("Garganta");
        if(this==HEIAN_ERA)return Component.literal("Heian Era Sukuna");
        if(this==TRUE_VASTO_LORDE)return Component.literal("True Vasto Lorde");
        if(this==CURSED_INCANTATION)return Component.literal("Cursed Incantation");
        if(this==CRESCENT_FANG)return Component.literal("Energy Blast");
        if(this==CROSS_FANG)return Component.literal("Cross Fang");
        if(this==ENERGY_BARRAGE)return Component.literal("Energy Barrage");
        if(this==FULLBRING_CLAD)return Component.literal("Clad-Type Fullbring");
        if(this==FULLBRING_MANTLE)return Component.literal("Complete Fullbring");
        if(this==SPIRITUAL_BLADE)return Component.literal("Spiritual Blade");
        if(this==BRINGER_KICK)return Component.literal("Bringer Kick");
        if(this==FULLBRING_GETSUGA)return Component.literal("Golden Getsuga Tenshō");
        if(this==ENERGY_INFUSION)return Component.literal("Energy Infusion");
        return Component.translatable("item.maxmod." + id + "_spell");
    }

    public boolean trialReward() {
        return this == WAYLIGHT || this == WATERLUNG || this == FEATHERFALL || this == WAYMARK
                || huecoReward() || namekReward() || this == CENTIPEDE || this == HEILIG_BOGEN || this == HIRENKYAKU
                || this == BLUT_VENE || this == BLUT_ARTERIE || this == VOLLSTANDIG || this == ANTITHESIS
                || this == KIRIN || this == RAIGO || this == LAVA_SUMMON || this == WATER_SUMMON
                || this == GUIDING_LIGHT || this == TILL_THE_WORLD || this == ULTRA_INSTINCT;
    }

    boolean unlockAllEligible() {
        if (djinn() || retired() || this == SENBONZAKURA_KAGEYOSHI || category == Category.CLASS) return false;
        if(school()==School.SPEEDSTER||fullbringRequirement()>0||IceMagic.handles(this)||SpatialMagic.handles(this)||OriginPath.isPassive(this))return true;
        if(MeleeTechniques.handles(this)||this==HEIAN_ERA||this==CURSED_INCANTATION||gumGum()||advancedDodge()
                ||this==REFINED_KAGUNE||this==KAGUNE_DRAGON||this==KAGUNE_BARRAGE)return true;
        return hasScroll() || switch (this) {
            case HAKAI, DIVINE_KI, SUPER_SAIYAN_ROSE, SUDO_VASTO_LORDE, GETSUGA_TENSHO, FULL_POWER_GETSUGA, BANKAI, RANSOTENGAI, STATIC_CHARGE, RAIGO, THUNDER_ASCENSION, LIGHTNING_CLOAK, GEOLOGICAL_AFFINITY, STONE_SKIN, MINERAL_AFFINITY, WIND_MOMENTUM, AERODYNAMIC, FEATHER_BODY, JET_STREAM, TEMPEST_SOVEREIGN, ATMOSPHERIC_COLLAPSE,
                    WATER_VAPOR, STEAM_ENGINE, STEAM_SPLIT, PRESSURE_RELEASE, PRIMORDIAL_TIDE, OCEANIC_COLLAPSE, BLOOD_REGENERATION -> true;
            default -> false;
        };
    }

    /** Every active Matrix technique has its own stable fragment item; vaulted and relic-only entries remain distinct. */
    public boolean hasTechniqueFragment(){return !retired()&&category!=Category.CLASS&&this!=SENBONZAKURA_KAGEYOSHI;}

    /** Legacy fragment route classification; these mastery milestones now unlock directly. */
    public boolean fragmentFromMastery(){return switch(this){
        case FIRE_PALM,FLAME_SHIELD,INFERNAL_MANIFESTATION,AIR_WALK,TRI_TORNADO,WIND_MOMENTUM,AERODYNAMIC,FEATHER_BODY,JET_STREAM,ATMOSPHERIC_COLLAPSE,
            WATER_VAPOR,STEAM_ENGINE,STEAM_SPLIT,PRESSURE_RELEASE,OCEANIC_COLLAPSE,GEOLOGICAL_AFFINITY,STONE_SKIN,MINERAL_AFFINITY,
            STATIC_CHARGE,RAIGO,THUNDER_ASCENSION,BLOOD_REGENERATION,RANSOTENGAI,ANTITHESIS,REVERSAL_RED,HOLLOW_PURPLE,LIGHTNING_CLOAK,
            FROST_NOVA,FROST_WARD,GLACIAL_SURGE,WHITEOUT,RIFT_ANCHOR,SPATIAL_SHEAR,RIFT_GATE -> true;
        default -> false;
    };}

    // Keep old registry IDs for existing worlds; mastery is the acquisition path.
    public boolean masteryOnlyFragment() {
        return FireProgression.automatic(this) || switch(this) {
            case AIR_WALK, TRI_TORNADO, RAIGO, THUNDER_ASCENSION, ANTITHESIS, REVERSAL_RED, HOLLOW_PURPLE -> true;
            default -> false;
        };
    }

    public boolean hasScroll() {
        if(djinn()||school()==School.SPEEDSTER||OriginPath.isPassive(this)||IceMagic.handles(this)||HeavenlyRestriction.handles(this)||SpatialMagic.handles(this)&&this!=SPATIAL_FOLD)return false;
        if(fullbringRequirement()>0)return false;
        if (tier == Tier.SSS) return false;
        if(MeleeTechniques.handles(this)||this==HEIAN_ERA||this==CURSED_INCANTATION||gumGum()||advancedDodge()
                ||this==REFINED_KAGUNE||this==KAGUNE_BARRAGE)return false;
        if (this == HAKAI || this == DIVINE_KI || this == SUPER_SAIYAN_ROSE || this == SPIRITUAL_POTENTIAL || this == DIVINE_KNOWLEDGE || ClosedDomains.isDomain(this) || this == SUDO_VASTO_LORDE || this == GETSUGA_TENSHO || this == FULL_POWER_GETSUGA || this == BANKAI || this == RANSOTENGAI) return false;
        return this != LEGACY_REMOVED_TECHNIQUE && this != HOLLOW_REBIRTH && this != CLEAVE && this != DISMANTLE && this != FUGA && this != BLOOD_SUCK && this != BLOOD_REGENERATION
                && this != FREEZING_GRASP && this != BLACK_FLAME_ATTUNEMENT && school() != School.SHARINGAN
                && this != WIND_MOMENTUM && this != AERODYNAMIC && this != FEATHER_BODY && this != JET_STREAM && this != TEMPEST_SOVEREIGN && this != ATMOSPHERIC_COLLAPSE && this != WATER_VAPOR && this != STEAM_ENGINE
                && this != FLAME_RESISTANCE && this != INFERNAL_HEART && this != BLACK_INFERNAL_MANIFESTATION
                && this != STEAM_SPLIT && this != PRESSURE_RELEASE && this != PRIMORDIAL_TIDE && this != OCEANIC_COLLAPSE && this != GEOLOGICAL_AFFINITY && this != STONE_SKIN && this != MINERAL_AFFINITY && this != STATIC_CHARGE  && this != LIGHTNING_CLOAK && category != Category.CLASS;
    }

    public boolean creativeOnly() { return this == HOLLOW_REHEARSAL; }

    public int fullbringRequirement() {
        return switch (this) {
            case BRINGER_LIGHT, BADGE_GUARD, CRESCENT_FANG -> 3;
            case FULLBRING_CLAD, SPIRITUAL_BLADE, BRINGER_KICK, CROSS_FANG -> 4;
            case FULLBRING_MANTLE, ENERGY_BARRAGE, FULLBRING_GETSUGA, ENERGY_INFUSION -> 5;
            default -> 0;
        };
    }

    public boolean huecoReward() {
        return this == PESQUISA || this == SONIDO || this == GRAN_REY_CERO;
    }

    public boolean namekReward() {
        return this == KI_FLIGHT || this == SOLAR_FLARE || this == KAMEHAMEHA;
    }

    public static Spell byIndex(int index) {
        return index >= 0 && index < values().length ? values()[index] : null;
    }
}
