# Veilbound — Cumulative manual playtest checklist

Created 2026-12-08 at source checkpoint `887fa9ce620bbb6e8abe50458b5bab93ec4bfdd3` (Minecraft 26.2). This is a living user test queue, not the implementation roadmap. FMA/Alchemy remains on hold. The approved Transmutation pass below supersedes earlier ritual expectations.

**Status:** Source changes are recorded; current compilation, resource/model bake and manual acceptance have not been confirmed. All items below are pending unless actual evidence is added. Older issues are regression checks, not assertions that their fixes are complete.

## How to test and report
- Pull latest `main`, back up existing worlds, and launch using the normal development client. Use a disposable survival test world for destructive/mining/placement checks; then inspect a copy of an existing save.
- Report the tested commit/version, test ID, PASS / FAIL / BLOCKED, observed result, and screenshot/video or log when useful. Keep failures open with reproduction details. A source-only check or compile does not count as in-game PASS.
- Run P0 first. Stop testing the affected feature if a crash or inventory loss occurs. Continue independent checks if safe.
- Add new checks under the appropriate section after each implementation. Retain prior results and reopen impacted checks after later fixes. No manual verification is assumed from elapsed time.

## P0 — Build, load, crash and save regressions

- [ ] KAGUNE-28 — Refined: confirmed combo/guard/pursuit/switch events, no whiffs, meter across stance switch, stage bonuses, six enhanced casts and resource consumption, HUD/Matrix, VeilFX projects and morph, reset on end.
- [ ] KAGUNE-29 — Dragon: starter nodes only on entry, 80-tick seeds, 400-tick nodes, 15 cap, stage effects, 120-block network/seed range, 27-block node targeting, 84-block Dragon lock, remote-only locked Impale, remote Vault/Impale/Barrage, refresh, collective at 15 with Shift+alternate slot, path protections, expiry and cleanup.
- [ ] KAGUNE-27 — Claw palm down in idle and slam, inward on H; both cameras. Space in every stage, grounded and airborne, hold traversal in four designated stages, release and land, no extra jump when Alt+Space. Basic and selected dodges including Vault, pursuit and blocked paths, while holding Space and during attack sequences. Verify cooldown, preserved traps and seeds, no interference with water or wing abilities.
- [ ] KAGUNE-25 — Psychological Descent: original sanity loss/mastery stages, survival hunger exhaustion and damage/bite replenishment, food use blocked only in active sanity forms, creative exemption, cooldown and short interruption, recovery after disengagement, visual fraying at all thresholds, heartbeat/HUD, guard and movement remain usable after interruptions.
- [ ] KAGUNE-26 — Refined near whip vs far tunnel at five blocks, lock-on and moving targets, blocked paths/range, close/far Impale and Barrage, right-click trap. Claw Impale holds/lifts/releases and Barrage contacts on all four animation phases. Compare curved Kakuja half-mask with provided reference from front/side.
- [ ] KAGUNE-24 — For each form confirm M1 light/light/heavy, whiff does not count, one sweep counts once, dodge pursuit, air/air/air finish; both sword handednesses show distinct full arm arcs. Multi-blade pulses leave each actual tendril; grab target stays attached including entity IDs >127; release on interruption. Centipede jump preserves curve, refined ground contact, mask from front/side, shader load plus day/night/grazing angle/bloom.
- [ ] KAGUNE-22 — Test Vault, Impale and Barrage in all eleven forms (33 combinations), existing fragment and mastery identity, Matrix labels, active stage change, target movement, cancellation, PvP budget, guard/dodge and Dragon seed cap.
- [ ] KAGUNE-23 — Open every variant in VeilFX, scrub all phases, save/reopen independent player pose and style, compare live effects and appendage timing. Check independent anatomy profile edits, inheritance, schema-8 ZIP/JSON roundtrip and old-profile imports; dedicated sound and arbitrary appendage-motion tracks outstanding.
- [ ] KAGUNE-19 — Verify each Kagune empty-hand right-click action independently; H guard, shift-M1 launcher/slam and dodge pursuit, allied targets, line of sight, cooldown and death/form-end cleanup. Dragon delayed hit at 80 ticks, target moves before eruption and stance switches.
- [ ] KAGUNE-20 — Space support walk, wall ascent/descent and ceiling on four large, six frayed, refined four and Centipede III; unsupported air, walls, feet and remote observers.
- [ ] KAGUNE-21 — Lateral Sword idle from rear/side; claw palm down idle/slam, inward guard, grab and jump. Kakuja mask reference silhouette, red eye, asymmetric cheek, both perspectives.
- [ ] KAGUNE-16 — Sword Form on ground without right-click: actual final player shoulder remains at 45 degrees in idle, full M1 motion visible on empty swing and hit, both handednesses and both camera modes; guard does not reset idle.
- [ ] KAGUNE-17 — Six consecutive Multi Sword M1s select six different swords, next repeats first. Centipede II/III alternates the two tails; other appendages do not attack simultaneously. Barrage remains a multi-limb move.
- [ ] KAGUNE-18 — Blood stages at M5: one frail, four, four large, six short frayed. Check 100/75/50/0, guard and Vault, Studio, remote observer. Supersedes earlier Blood counts.
- [ ] KAGUNE-13 — Sword Form idle shoulder roll approximately 45 degrees with forward pitch; verify no blade ground/body clipping, full arm windup and sweep, both dominant hands and first person.
- [ ] KAGUNE-14 — Multi Sword six distinct staggered arcs; Centipede two-tail and combined sequences; Refined Claw crouch-M1 overhead slam. Compare all attack animations on a remote observer and confirm unchanged damage.
- [ ] KAGUNE-15 — Blood Tendrils at M5: 100 single, 75 frayed eight, 50 four, 25 four-fold guard, zero eight full; check mastery gates and HUD. Verify the angular dark asymmetric Centipede mask on normal/slim skins and saved custom mask compatibility.
- [ ] KAGUNE-01 — On matching client and server builds, load a copy of a world with an existing Complete Centipede alternate in a preset and named loadout. Both should become normal Centipede, retaining unlock and mastery. Confirm removal of the old picker and Advanced Control. Open VeilFX Kagune preview and confirm existing saved visual profiles still load.
- [ ] KAGUNE-02 — In Creative, use `/veil unlockall`; bind Blood Tendrils, Centipede, Barrage, and Impale, and select Vault in Dodge. Use `/veil mastery set blood_tendrils 1` and other ranks to verify 1/1/2/3/4 at full sanity and eight at zero. Fight hostile mobs to drain sanity. At Centipede M1, the tail count stays one. At M3, it grows to two at 60. At M5, it grows to six at 25. Recast after recovery and check full sanity. Repeat with a remote observer and confirm Water Tentacles are unaffected.
- [ ] KAGUNE-03 — Cast Refined Kagune, then sneak-cast to change stance. Compare heavy claw M1 and sweep with rapid tendril M1, sneak-M1 ground impale, alternate Impale trap, and Barrage pillars. Trigger a trap with a hostile mob. Verify solid cover, ceilings, allied targets, No Magic veils, expiry and form end.
- [ ] KAGUNE-04 — Cast Dragon on open ground. Verify that the awakening moves and damages along the tunnel route, hits each victim once, then enters Multi Sword Form. Try a blocked route, uneven terrain, a domain wall, and death during the rush. Sneak-cast after emergence, compare the Multi Sword sweep and Sword Form jab, then verify persistent recovery after logout. In survival, verify the Super Shenron wish only appears at Refined Kagune M5.
- [ ] KAGUNE-05 — Compare every Barrage, Impale and Vault variant from first and third person. Confirm Centipede's forward pounce, dark chitin and glowing seams, staged limb growth, and Dragon buildup, burrow and emergence. Scrub the three Dragon phases in VeilFX Studio. Reload resources and check for missing models or shader errors.
- [ ] KAGUNE-06 — Observe Centipede from the side and above at M1. The segmented limb should rise over the head and hook forward. At M5 cross 60 and then 25 sanity during combat. Watch the two armored limbs spread, four crimson tendrils grow from the same back junction, and the avatar brace and open its arms. Compare the result with the Complete Centipede summon timeline in Studio and have a second player watch the live change.
- [ ] KAGUNE-07 — Sneak-cast Refined Kagune between stances. Check the hooked claws and the four longer, independently moving Rinkaku tendrils. Try Barrage, Impale and Vault in each stance, then compare both renders in the Kagune Studio.
- [ ] KAGUNE-08 — After Dragon awakens, orbit the six crossed blades in Multi Sword Form. Guard and sweep while watching the space in front of the avatar. Sneak-cast to Sword Form and check the mount from the back through the shoulder to the forearm. Swap dominant hands and try slim/classic skins, idle and swing, empty and ordinary occupied main hand, and first- and third-person views.
- [ ] KAGUNE-09 — Compare the blade bevels and Centipede seams in daylight and darkness, with selective bloom both on and off. Reopen a saved custom-art profile and check its original layered renderer, then return to the revised meshes in Studio.
- [ ] KAGUNE-10 — Refined Claw Form should show one large three-taloned claw from the back. Swing, guard, use Barrage and Vault, then switch to the four long tendrils. Inspect the flesh fibers in sunlight and at night.
- [ ] KAGUNE-11 — Inspect the single Centipede from the side. Check the overhead hook, visible overlapping plates, paired legs and pointed tip through a swipe, guard, Vault and Impale. With Blood Tendrils at 0% sanity, orbit all eight limbs and check for distinct thin silhouettes and animated fraying. In Studio, set Rinkaku sanity to zero to scrub the eight-tendril summon.
- [ ] KAGUNE-12 — In Sword Form, the blade should follow the forearm from shoulder to tip. Swing and use Barrage on level ground, on stairs, and while crouching. Check the outward rest pose and windup, strike and recovery from the side and in first person. Repeat with the other dominant hand, then sneak-cast back to Multi Sword Form.

- [ ] BOOT-01 — Run the normal Gradle development client from latest main; compilation succeeds, no Mixin injection failures, registry errors, or fatal exceptions.
- [ ] BOOT-02 — Inspect logs at resource reload and world creation for missing models/textures, invalid recipes, tags or enchantment definitions. Enter world, reopen inventory, reload resources.
- [ ] BOOT-03 — Place, power, unpower, break and replace Magic Sensor and Magic Redstone Torch; no missing state-property lighting crash. Reopen world with both placed.
- [ ] SAVE-01 — Load a backup copy of an older world. Existing learned abilities, Veil Matrix contents, mastery, equipment rolls, waystone links and structures remain intact.
- [ ] SAVE-02 — Save/reopen a world containing new utility blocks, furnace contents, powered torches and chalk circles. State and inventory persist; no item duplication or loss.

## P1 — Latest visual correction and Transmutation
Source: utility art `2c06b9eb830aeab60f911a690fc0449e6b32539e`; circle implementation `887fa9ce620bbb6e8abe50458b5bab93ec4bfdd3`.
- [ ] ART-01 — Place Empowered Torch beside a vanilla torch. Same familiar silhouette, restrained particles, no oversized flame stack; light level 15.
- [ ] ART-02 — Magic Redstone Torch off/on via Magic Pulse; vanilla redstone torch silhouette, green lit tip and particles; no missing UV/model. Verify item icon.
- [ ] ART-03 — Growth Lantern looks like vanilla lantern with green illuminated interior, correctly rendered in world and inventory. Current placement is standing only.
- [ ] ART-04 — Mana Infused Furnace looks like blast furnace; dark when idle, green aperture while smelting, correct facing and readable inventory model.
- [ ] ART-05 — Magic Relay resembles redstone lamp, green when pulsed, returns to off; inspect all faces and item display.
- [ ] ART-06 — Magic Sensor has readable low-profile body and prongs, distinct active glow, no missing textures.
- [ ] ART-07 — Storage Seal and Irrigation Seal are thin transparent circular glyphs, not opaque plates; check over storage and floor, hitbox, item icon.
- [ ] ART-08 — Inspect hotbar, inventory, held first/third person and dropped item rendering for all above blocks. Vanilla lighting is uncolored; green appearance is material/particle emission.
- [ ] RIT-01 — Craft 8 chalk from Mana Gem + String; place seven marks of 3x3 ring on supported floor. Last mark forms continuous circle. Break one mark; remaining marks revert, replace it; glyph returns.
- [ ] RIT-02 — Repeat with 16 chalk for 5x5 ring. Inspect center offering space, seams, rotation/alignment and depth clipping from multiple angles.
- [ ] RIT-03 — Test circles across chunk boundaries, save/reload, mixed-owner marks, broken support and overlapping rings. Valid same-owner rings alone form and activate; no stale glyphs or orphan blocks.
- [ ] RIT-04 — Complete 3×3 circles with lava source, water source, torch or dropped hoe; confirm correct fragments and single offering/chalk consumption. Verify all four spells appear in Transmutation in the Matrix/Codex. Test ordinary fluid casts with empty bucket in main hand and magma block (lava), ice or four snow blocks (water) off hand; exact material cost, reversed hands and missing/wrong materials fail, inventory-full and stacked buckets, creative behavior, Primordial Tide does not produce free fluids. Existing Nether acquisition/mastery dependencies remain.
- [ ] RIT-05 — Harvest: 3×3 with hay bale, mixed crops. Empty-hand use completed chalk; harvest only mature crops, replant from available drops, collect output at center, retain chalk. Empty or protected field must preserve offering; repeated activation must not duplicate resources.
- [ ] RIT-06 — Raincaller: 5×5 plus water source, empty-hand use chalk. Retain ring; 5–8 minute duration, moisture 7, up to four bonus crop stages per five seconds in radius 7–9. No farmland/protected farmland or active rain must preserve water. Move beyond 48 blocks; loaded field continues while owner is alive, online and in same dimension. Save/reload, break ring, expire, multiple circles and unloaded chunks.
- [ ] RIT-07 — Sentry: 3×3 plus dropped amethyst shard. Hostiles trigger alert and redstone strength 15; one bounded magic pulse from seal per alert (45-tick throttle), no repeated pulses from stationary mob. Test multiple entrants, exit/reentry, normal mobs, owner absence, radius cycling, save/reload and relay integration.
- [ ] RIT-08 — Create at least three waystones with independent 3×3 compass offerings. Main-hand compass use A then B links them; repeat to unlink. Link A–C, confirm reciprocal edges, selection with sneak empty-hand use, travel with empty-hand use. Test 1024/1536 range, link cap 16, unloaded destination, safe arrival, combat, cooldown, permissions, broken destination pruning, old pair migration and save/reload.
- [ ] RIT-09 — Journal, navigation, Codex and history use Transmutation label; all eight discoveries and master stage work with legacy IDs, Holy Water retired. Verify text fits and old discoveries survive.

- [ ] RIT-10 — Rename a name tag in an anvil and use it on a waystone; names display during connection, selection and arrival. Use all 16 dyes; glyph colors actually render, material consumed only on change, names/colors persist on reload. Confirm old purple defaults and owner-only changes.
- [ ] RIT-11 — Guiding Light requires and consumes one torch, soul torch or fire charge. Recast to extinguish without another item, remove from Matrix, logout and dimension change; no orphan light blocks.
- [ ] RIT-12 — Till the World normal/alternate casts show animated transmutation inscriptions. On flat 50×50 test field compare square bounds and enclosing circle; inspect first/third person, observer, uneven ground, protected blocks, no invalid replacement. Confirm effect timing against actual 72-column-per-tick work.

## P2 — Survival utilities, construction and automation
- [ ] UTIL-01 — Magic Sensor: compare awakened/non-awakened players, ordinary sheep/zombies, tagged supernatural mobs; test stationary detection, independent Magic Pulse and redstone strength 15.
- [ ] UTIL-02 — Magic Pulse 9x9 horizontal and relay 17x17 horizontal; test edges, chain, loop and overlapping receivers. Each torch toggles once per original pulse, no infinite feedback or forced chunk loads. Verify 32-relay cap.
- [ ] UTIL-03 — Mana furnace accepts tagged magical fuel only; compare normal smelting time (8x target), output, XP, hopper insertion/extraction and inventory preservation. No coal burn or lost ingredients.
- [ ] UTIL-04 — Enhanced pickaxe I/II/III mines 3x3/5x3/5x5. Test facing planes, durability, drops, sneaking, tool break, protected areas and block entities.
- [ ] UTIL-05 — Enhanced shovel 3x3 and hoe 3x3: actual durability per action; no effect when sneaking or on incompatible blocks. Test hoe near occupied/invalid farmland.
- [ ] UTIL-06 — Enhanced axe: natural trees, branches, Nether stems where eligible, nearby wooden buildings, adjacent trees and low durability. Only intended connected logs break, cap 128; leaves stay.
- [ ] UTIL-07 — One-Way Glass: view through both sides after placement and rotation, daylight and night; clear side must actually see through, opposite opaque. Check adjacent panes and Silk Touch.
- [ ] UTIL-08 — Camouflage Glass: right-neighbor priority, left fallback for air/one-way glass, neither valid -> black. Change neighboring block, check textures, tint limitations, chunk reload and facing.
- [ ] BUILD-01 — Learn Wall Placement and Floor Placement fragments; hold blocks in main hand, mark two points, place wall/floor, shift repeat twice. Correct geometry, exact block consumption, no replacement of occupied blocks.
- [ ] BUILD-02 — Pillar Raise and Fill/Hollow Fill: test marked heights, solid fill vs sneak shell, 32-block range, 256-block cap, running out of held material, creative consumption and protection.
- [ ] BUILD-03 — Construction discipline appears in Matrix, usable without combat target; materials and cooldown/mastery behave only on successful placements. Marks clear safely across dimensions.
- [ ] FARM-01 — Storage Seal: mixed stacks, damage, rarity, enchantments, custom names; consolidate only identical components. Chest/barrel/shulker and double chest halves; no machine inventory or unopened loot changes.
- [ ] FARM-02 — Animal Call: farm animals approach by pathfinding, no pets/hostile attraction; redstone stops call; check pen boundaries and save/reload.
- [ ] FARM-03 — Irrigation Seal: 13x13 footprint, soil same level/one below; moisture 7 with no water, no tilling, redstone disables refresh.
- [ ] FARM-04 — Growth Lantern: eligible immature crops within 9x9 receive at most one extra stage per 5 seconds per lantern; mature/unsupported crops unaffected, redstone disables bonus growth.
- [ ] LOOT-01 — Gum-Gum Fruit: fishing and shipwreck treasure loot entries valid. Expected chance 0.01% per catch and 0.1% per treasure chest; do not require manually obtaining a rare drop to confirm wiring. Existing fruit users retain progress.

## P2 — Equipment, mastery and brewing
- [ ] EQ-01 — Magic Iron: new unrolled armor/weapon receives stats only through reinforcement; accessories still auto-roll, old rolls unchanged. No free preview or repeated reinforcement.
- [ ] EQ-02 — Magic Netherite upgrades one rarity only, including Mythic -> Mythic Plus; cannot repeat. Unstable Netherite rerolls affixes at same rarity, does not reset upgrade eligibility. Ownership/enchantments preserved after save/reload.
- [ ] EQ-03 — Soul Steel + Netherite Sword smiths Asauchi; old recipe unavailable; sword and Soul Reaper progression still usable.
- [ ] EQ-04 — Knowledge Boost I–III (+10/20/30%) only on helmet, fractional mastery credit persists; Dodge Recovery I on boots reduces cooldown by 10%. Weapon rarity bonuses main hand only.
- [ ] EQ-05 — Spiritual Protection I–IV mitigates supernatural damage rather than ordinary melee; protection exclusivity, armor slots and total cap work.
- [ ] BREW-01 — Brew Cooldown (Nether Star), Spiritual Resistance (Spirit Gem) and Swift Casting (Wind Gem) from Awkward Potions. Verify actual effects, duration, no duplicate reset or invalid active form cancellation. Supreme cooldown protected; Holy Water no longer obtainable/cleansing.
- [ ] MAST-01 — Hollow Purple unlocks only once both Blue and Reversal Red reach M5. Old fragments/recipe no longer bypass mastery, existing unlock preserved. Test other retired mastery fragments and legitimate acquisition routes.

## P3 — Combat, forms and progression regression backlog
These are previously reported issues and changed systems; do not assume any was runtime-verified.
- [ ] COMBAT-01 — Dodge cooldown and selected dodge match pursuit; Shift M1 launcher -> aerial follow-up, reach, no jitter, no terrain destruction on slam; block animation and recovery; first/third person and Better Combat optional compatibility.
- [ ] COMBAT-02 — Flash Step Assault circling speed, Point Blank Cero compact offhand charge, Blue Impact, Red Counter, Meteor Combination animation/contact, Flame Fist hand tracking, Kagune Impale range/form models and mouse control. Check cooldown, target, animation and server hit synchronization.
- [ ] MODEL-01 — Zabimaru skeletal plate spacing, jaw pivot, mane/skull, sweep direction and wrist attachment, no shoulder fur clipping. Hyorinmaru articulated wings/flight flap, medallions hidden in both hands and first/third person; Jakuho held item invisible. Mastery 5 after all medallion unlocks.
- [ ] MODEL-02 — Heian extra-arm placement, billboard aura, upgraded technique distinction, solid domain floor and distinct domain cast poses; transformation presentation, no intrusive ability titles.
- [ ] MODEL-03 — Gum-Gum limbs no duplication on standard/slim skins, accessories preserved, Gear 4 silhouette/steam, Rocket range and linear previous-ability mastery progression, Devil Fruit category.
- [ ] SPACE-01 — Ki Flight upward access to space, gate visuals, convincing space presentation; Divine Rosé aura and ability appearance; Super Dragon Ball acquisition/respawn and wishes as approved. Do not assert a system works simply because its source exists.
- [ ] VFX-01 — Compare current Bankai, Divine, Ki/Hollow, form/ultimate and melee visual quality against Divergent Fist baseline. Record individual problem moves and clips; outstanding production work is tracked separately in Core Philosophy Audit.

## Results log
No manual test results recorded in this checklist yet.

| Date | Commit/version | Test ID | Result | Evidence / issue |
|---|---|---|---|---|


### Multiplayer balance correction
- [ ] MP-DOM-01: Compare ordinary and Heian Shrine pulse damage against mobs and players with and without technique damage equipment; verify standard spell scaling and PvP cap, barriers, and domain expiration.

- [ ] BUILD-DYE-01: Recompile Minecraft 26.2 after replacing unavailable dye constants with registry-ID matching; verify all 16 waystone colors and saved color indices.

- [ ] BUILD-STAGE-01: Enter existing and new worlds after Transmutation reclassification; verify Lava Summon remains the first Lava milestone and appears under Transmutation in the Codex.

### Hitstun regression
- [ ] COM-HIT-01: Ordinary successful unguarded melee hits stop movement input, mob AI and new attacks for six ticks; verify sweeps and native Better Combat attacks without duplicate reactions.
- [ ] COM-HIT-02: Heavy hits retain knockback, guard breaks use 16 ticks, blocks and successful evasions retain existing counterplay; verify aerial combos and 22-tick ground reaction cap, escape and recovery.
- [ ] COM-HIT-03: Verify movement speed is restored after hitstun, death, dimension change and reconnect; test two-player latency and mob ranged AI.

### Techniques interface redesign
- [ ] UI-TECH-01: Verify eight compact rows, one-row scroll, independent school rail scroll, category/search/favorites filters and selection inspector at supported GUI scales.
- [ ] UI-TECH-02: Verify mastery and registry cooldown labels, live remaining timer, alternate tooltip and requirements, drag/drop, keyboard and click assignment, dodge slot, passive and form screens unchanged.
- [ ] UI-TECH-03: Verify long names, descriptions, empty results, small window, sidebar collapse, resize and filter persistence. Full executable damage/range statistics and transformation variants remain audit-dependent.

### Hitstun tuning (supersedes COM-HIT-01/02 durations)
- [ ] COM-HIT-04: Against normal mobs, verify 20-tick light hitstun, 24-tick heavy hitstun and ability to continue an ordinary M1 chain before retaliation. Against players verify 16/20 ticks and 24-tick guard break; confirm normal blocks do not stun.
- [ ] COM-HIT-05: Verify shared grounded combo cap 60 ticks PvE / 48 ticks PvP, aerial cap 72 ticks, five-hit budget and 18-tick escape window; launchers/finishers must not reset the combo clock or hit count. Verify wall rebound and movement speed restoration.

### Shrine reflection, technique filters, Hakai and camera
- [ ] VIS-SHRINE-03: Compare ordinary Shrine against the original reflective screenshot in first and third person; check mirrored shrine, layered blue surface, solid collision, boundary and restoration. Supreme floor remains red; check reflection independently.
- [ ] UI-TECH-04: Techniques shows one school filter; selecting Ki persists across category changes, empty categories remain filtered, search expands and range display is correct. Forms/passives keep existing dropdown.
- [ ] KI-HAKAI-01: Hakai appears under Ki; existing unlock, cooldown and destruction behavior unchanged. Check element-specific accessories and Codex.
- [ ] CAM-01: Rear third-person shoulder camera default, left/right and vanilla toggle in Matrix Settings; wall/corner clipping, smooth distance recovery, scale and elytra distance, first/front-person, lock-on, rotated gravity and clash cinematic fallback. Verify aiming parallax; FOV override and shoulder keybind are not included in this pass.

- [ ] CAM-LOCK-02: Lock reticle/name/health track interpolated entity center using final camera pose, including shoulder switching, movement, walls, different FOV settings, and offscreen targets. Verify dynamic FOV and view bob alignment separately.

### Magic Infused Forest
- [ ] WORLD-FOREST-01: Install TerraBlender NeoForge 26.2.0.0.2 on client/server (dev dependency included); create test world, /locate biome maxmod:magic_infused_forest, verify natural forest patches and adjacent vanilla biomes.
- [ ] WORLD-FOREST-02: Verify luminous trees, leaves, log orientation/decay, planks crafting, berry maturation and repeat harvest, eating and planting; verify texture/model bake.
- [ ] WORLD-FOREST-03: Compare magic ore generation attempts and vanilla ore distribution; verify no placed-feature ordering cycle, chunk boundary behavior, and existing-world compatibility.

### Speedster Ring and Point Blank Cero
- [ ] DASH-RING-01: Ring grants one additional Basic Dodge and every learned Dodge Matrix technique (including Gravity Shift, Lightning Flicker, Rubber Rebound); verify successful casts only, normal recovery, pursuit, innate Sonido/Bankai reserves and unequip/selection changes.
- [ ] VFX-CERO-01: Point Blank Cero uses normal red Cero coil on animated offhand and same beam artwork/volume at .17 radius; ray exits through target shoulder with wall clipping. Verify first/third person, release timing and combo damage unaffected.

- [ ] ITEM-DESC-01: Inspect Speedster Ring, accessories, Asauchi, medallions, travel tools, transmutation items, utility blocks and smithing materials in inventory; confirm descriptions match gameplay and display without raw translation keys. Further audit custom-config numerical values and specialized progression materials.

### Unique M1 and Shift+M1 regression
- [ ] COM-FORM-01: With and without Better Combat, test Blood Tendrils and Water Tentacles M1 at normal and extended reach, locked/unlocked, Centipede M1 sweep and Shift+M1 slam; verify damage, limb animation and recovery, guarding and no duplicate native damage.
- [ ] COM-FORM-02: Test Susanoo M1 and Shift+M1, Zabimaru/Hyorinmaru M1 and Shift+M1, Divine Scythe normal swing and cooldown-limited sweep. Verify custom input is blocked while stunned, and native fallback does not double-hit.
- [ ] COM-FORM-03: Retest Vasto third-hit shockwave/right-click Cero, Hollow/Fullbring sword trail, Gum-Gum and Heian melee, normal launcher/pursuit and weapon animation after form ends. These routes require runtime verification; no general moveset replacement in this pass.

### Forgotten mechanics audit (source findings; pending decisions)
- [ ] VOW-01: Binding Vow screen still directs players to retired Holy Water cleansing. Decide a new release ritual or explicit out-of-combat release; verify saved vows can be removed without losing bindings.
- [ ] VOW-02: Client blocks vow activation for Cleave/Blood Suck owners, but BindingVow.activate has no equivalent curse exclusivity check. Decide whether vows are independent of curses; align server and client.
- [ ] VOW-03: Check each existing vow against specialized recovery/damage/mastery paths (including Heian recovery, domains, Bankai, Gum-Gum and advanced dodge); VowKind eligibility currently includes broad categories and does not explicitly reject retired spells. Do not claim effects that bypass shared calculations.
- [ ] COM-LEGACY-01: CombatMode.STYLES_VAULTED is deliberately true; keep authored style data, verify intended native/Better Combat integration rather than silently restore competing combat engines.
- [ ] COM-FORM-04: Divine Scythe input reads the actual layer's appearance state, not the effect list (DIVINE_SCYTHE packets are intercepted by MagicClient). Verify normal and alternate attack with a locked target outside vanilla melee range.

### Binding Covenant acquisition and retirement
- [ ] VOW-04: Craft covenant (paper, mana gem, amethyst shard), use inside owned supported 3x3/5x5 chalk circle; five distinct server-selected offers, rare reroll occupies one slot, no additional reroll, skip forfeits spent item, reopening with empty-hand chalk click or covenant preserves offers across relog. Reject foreign rings, stale/forged choices and combat use.
- [ ] VOW-05: Active vows view-only; no vow sidebar tab without active vow; existing saved vows retain ID and no slot lock. Severance consumes one seal, preserves mastery.
- [ ] VOW-06: Legacy fighting style/mastery values remain in saves but confer no reductions or XP; native Better Combat and supernatural melee remain.
- [ ] VOW-07: Verify each new vow effect against standard and specialized ability paths; acquisition UI must not imply unimplemented modifiers. Further integration pass required.

- [ ] VOW-08: Check UUID-gated rare Master Cleric trade (24 emeralds, one use per restock), predicate decoding and vanilla trades remain. Verify acquisition and consumption outside combat.
- [ ] VOW-09: Verify Shared Spell damage, charge, radius, incoming damage, healing, duration/recovery, unarmed damage, dodge reserve and block suppression. Untouchable and Speedster share one bonus reserve rather than stack. Check explicitly specialized form, alternate cast and damage handlers for exceptions.
- [ ] VOW-10: Lock onto a player with Revealing One's Hand; only current opponent sees equipped spells and recovery estimates; HUD updates every 10 ticks and clears after unlock/expiry. Compare specialized cooldowns and alternate casts with authoritative actual timers.

- [ ] VOW-11: Read each covenant offer's visible benefit/cost, confirm acceptance/skip/reroll, check both item tooltips. Verify Heian and learned dodge readiness in opponent reveal panel; other specialized cooldowns need individual validation.

### Revealing One's Hand test dummy
- [ ] VOW-TEST-01: Give maxmod:reveal_test_dummy, place it, learn/enable Lock On and target it. Verify five distinct random techniques plus a dodge display via the ordinary VowReveal packet/HUD; cooldowns count down, reach Ready, then cycle. Unlock, move out of range, obstruct line of sight and switch to a normal dummy; the reveal panel must disappear.
- [ ] VOW-TEST-02: Save/reload with a placed Reveal Test Dummy; loadout remains stable, cooldown simulation resumes, ordinary damage/combo reporting stays intact. Sneak-use pickup returns the Reveal Test Dummy item; placing again randomizes loadout. No actual spellcasting or changes to player vows. Test actual player-vs-player reveal separately.

- [ ] BUILD-FOREST-01: Recompile after importing ResourceKey in MaxMod for magic log and leaf registration; verify world loading and biome registration separately.

- [x] BUILD-FOREST-01 compilation: user log 2026-12-09 05:20 UTC confirms compileJava and client startup, TerraBlender region registered. World load subsequently blocked by two datapack codecs.
- [ ] REGISTRY-26.2-01: Verify world opens after migrating magic_berry_patch to simple_block plus placement count/random_offset/ground filters (26.2 vanilla berry layout) and wrapping vow_severance merchant predicate in entity_properties with entity=this. Verify mature berries generate and Master Cleric eligible trade still works. Existing registry IDs unchanged.

### Visual correction pass (2026-12-09)
- [ ] CAMO-02: Place aligned camouflage glass wall with one stone source, verify middle panes copy source through other camouflage panes; vertical runs, corners, isolated loops, mixed materials, source removal, section boundaries and clear inner face. Search bounded to 24 blocks/96 visited positions; distant rebuild propagation requires testing.
- [ ] VOW-UI-02: Covenant screen dark ritual panel, gold selected row, purple rare reroll, explicit benefit/restriction and technique, dynamic confirm, secondary skip, persistent offer note; test multiple GUI scales and keyboard selection.
- [ ] WORLD-FOREST-04: New chunks only: three vanilla-derived tree forms, ground-only placement, lower density, natural branching and no trees rooted atop other trees. Existing chunks retain old trees.

- [ ] ART-FOREST-05: Verify new original 16x16 covenant, severance, glowing berry and reveal dummy sprites; all should read distinctly in inventory. Confirm muted wood-tone plank boards, irregular bark and end rings, less noisy leaf clusters in daylight and night. Assets apply to existing blocks on resource reload.

### Form-owned attack animations
- [ ] FORM-ANIM-05: With and without Better Combat, test Kagune, Water Tentacles, both Centipede variants, Susanoo and sustained Bankai M1/Shift+M1. Custom appendage or weapon replaces ordinary punch, body braces, guards/casts/dodge remain intact. Check local and tracking client, slim/default and left-handed models. Verify Better Combat startUpswing injection actually applies (optional mixin); no generic fist or double hit. Vasto and other native-melee augmentations retain native swings.
- [ ] SCYTHE-ANIM-01: Video shows detached God Split crescents on scythe melee. Verify accepted M1 plays alternating hand-mounted stroke, Shift+M1 has distinct overhead pose, attached blade wake, no projected God Split on ordinary M1, real God Split/Rift unchanged. Damage and original cooldowns preserved; hit timing is still immediate, precise contact sync and first-person model verification pending.

### Super Saiyan aura — golden serrated rim (2026-12-09)
Source: SSJ golden-rim visual correction commit (based on `6025c934575eb8f97a7d7ad458ae4b2a45c840fc`). Build and render acceptance pending.
- [ ] SSJ-AURA-01 — Activate normal Super Saiyan. At normal third-person distance, verify a continuous golden-yellow rim from feet to above hair, uneven upward-pointing sharp side tongues and crown, a translucent center, no solid white capsule or visible rectangle. Compare against the supplied three reference images.
- [ ] SSJ-AURA-02 — Orbit 360 degrees, look down from above and up from below while using Ki Flight, sprint, jump, crouch and stop. Verify anchored artwork, independent 3D currents and pressure ring, no detached crown, camera-angle pop or repetitive packet-refresh flicker. Inspect standard/slim skins and accessories, day/night, terrain occlusion and other players.
- [ ] SSJ-AURA-03 — Verify charge growth, activation, sustained effect and cancellation, death/relog and first-person readability. Check Legendary Super Saiyan, Rosé, Ultra Instinct and Final Explosion visuals unchanged. Compile and watch resource reload logs for GLSL errors; fullbright material is not a claim of bloom or dynamic world lighting.

### SSJ billboard follow-up (2026-12-09)
Source: SSJ billboard correction based on `927d13ebdd0c28a1944a2d62e8b7dbbce9175a9c`; source only, compile and visual acceptance pending. Supersedes the hybrid expectation in SSJ-AURA-01/02.
- [ ] SSJ-BILLBOARD-01 — Normal SSJ and charge use a single camera-facing golden flame artwork, broad connected pointed mantle, translucent center, not a thin oval ring; no detached pressure ring or volumetric ribbons. Inspect normal, overhead and underside views; model remains readable; Rosé, Legendary and Instinct unchanged.

### Debug free camera (2026-12-09)
Source: local creative debug camera commit based on `7f8250b0d5d013d36e1b8c7ddb37bc942fe06eb1`; compile/runtime acceptance pending.
- [ ] FREECAM-01 — In local creative world activate an aura, press F8 (rebindable), use normal WASD, Space up, Shift down, Sprint faster, mouse look. Player movement and yaw are not driven by camera inputs; inspect all angles; F8 restores previous view. Verify no attack/use/cast/dodge/guard triggered by camera inputs; movement pauses in menu or unfocused window.
- [ ] FREECAM-02 — Test dimension transition, death, leaving world, switching out of creative, reconnect, F5 and cinematics. Camera exits cleanly; ordinary movement/aim restored; remote multiplayer and survival cannot enable debug camera. Confirm build and camera mixin application.

### SSJ aura and freecam casting correction
Source based on `061246eddabebb2ba8d3d3bb54eb9de1c430d389`; source-only, compile/runtime pending. Supersedes SSJ-BILLBOARD-01 appearance and FREECAM-01 cast suppression (movement/mouse remain detached).
- [ ] SSJ-AURA-REDO-01 — Verify continuous classic golden flame mantle; no individual rigid triangles or detached crown.
- [ ] SSJ-AURA-REDO-02 — Check wider lower/mid-body, taper, swept uneven side tongues and short crown.
- [ ] SSJ-AURA-REDO-03 — Verify soft translucent warm interior, bright perimeter, upward flow and no white opaque blob; existing gold particles retained.
- [ ] SSJ-AURA-REDO-04 — Orbit in freecam, including flight and overhead; compare reference and test charge/cancel.
- [ ] FREECAM-03 — In local creative F8 freecam cast equipped techniques (C/V/G/R/X or custom bindings), toggle forms and release held channels. Cast from player's actual pose/direction, not camera position; camera WASD/Space/Shift does not feed movement modifiers. Remote and survival restrictions unchanged. Ordinary mouse interactions and dodge remain blocked while detached.

### Susanoo visual reconstruction — Divergent Fist material standard
Source: Susanoo reconstruction commit based on `6f3d360949deb811960fa7a700a06850bfd47aff`; five existing progression stages and color profiles retained. Build, shader link and manual acceptance pending.
- [ ] SUSANOO-REWORK-01 — Stage III skeletal skull, sculpted jaw/teeth, distinct sockets and yellow fullbright eyes; Stage IV/V angular helmet; inspect from below and rear.
- [ ] SUSANOO-REWORK-02 — Stages I–III curved connected rib pairs, segmented vertebrae, asymmetry of staggered ribs; player visible inside compact cage; no mechanical stacked square rings.
- [ ] SUSANOO-REWORK-03 — Stage II single arm, III paired limbs, IV/V sculpted shield/sword, tapered jointed bones and segmented fingers. Check attachment through M1/Shift M1 and guard.
- [ ] SUSANOO-REWORK-04 — Dedicated chakra material: dark foundation, moving depth channels, view-dependent rim, yellow emissive eyes, translucent interior; compare to Divergent Fist in daylight/night. No promised bloom or dynamic light.
- [ ] SUSANOO-REWORK-05 — Turbulent color-matched billboard mantle and transparent internal chakra shell, not opaque plastic or detached plane.
- [ ] SUSANOO-REWORK-06 — All five existing stages retain gameplay, sizes, palette and progression; armored IV, winged full-body V, layered feather plates. Verify flight and avatar elevation.
- [ ] SUSANOO-REWORK-07 — Summon staged growth, idle breathing, attack/slam and guard poses, wing motion; cancel fades over 12 ticks without retaining melee ownership. Check death, relog, repeated casts, stage transitions.
- [ ] SUSANOO-REWORK-08 — Freecam orbit, high/low/side/rear angles, nearby walls and multiplayer observer; check translucency ordering, performance and shader reload. No in-game result assumed.
- [ ] SUSANOO-REWORK-09 — Turn player head relative to body; helmet/skull tracks independently, body orientation and guard/melee unchanged. In perfect form confirm feet align with original avatar ground offset during growth and full manifestation.
- [ ] FREECAM-04 — Trigger rebirth/Legendary transformation and clash cinematics while detached; freecam retains control, normal cinematic behavior resumes after exit. Existing gameplay motion locks remain active.

### SSJ thicker flame mantle (2026-12-09)
User screenshot at 06:11 UTC: single billboard is visible with continuous flame outline, but the aura is still too thin. Reopen SSJ-AURA-REDO-02/03; screenshot is evidence of the rejected appearance, not acceptance of this correction.
- [ ] SSJ-AURA-THICK-01 — Normal SSJ should display broad, densely filled golden flame bands at the sides, shoulders and lower body, with warm translucent interior instead of a clear hole; verify player stays readable and the flame tips retain their connected animated silhouette. Compare in flight and on ground against 06:11 UTC screenshot; check freecam orbit, charging and unaffected Rosé/Legendary/Final Explosion profiles. Source based on `9ff5efdeb58dfb0c35259a564c85f3cec758f858`; build and manual acceptance pending.

### Susanoo ground movement, lower body and face correction (2026-12-09)
Screenshots at 06:14 UTC reject lower-body proportions/ground clipping and weak face; user reports unable to walk. Source changes based on `7010e49f1549d0acd4414272d522bcd41e046990`. Supersedes elevated-core/10.2-block offset expectation in SUSANOO-REWORK-06/09: player now remains at base of visual manifestation, optional vanilla flight instead of forced flight. Gameplay reach/damage values and stage IDs unchanged; stage V attacks originate from actual player position rather than elevated core. No giant collision entity added.
- [ ] SUSANOO-CORRECT-01 — Stage V with F8 freecam OFF: activate, walk/strafe/jump, toggle normal flight, land and walk again. Verify no elevation teleport, repeated support teleports or mandatory flight; other stage movement, guard/attack locks, cancel, death/relog and survival flight grant/revoke remain correct. F8 still deliberately detaches movement.
- [ ] SUSANOO-CORRECT-02 — Check stage V on flat terrain, slopes, stairs, ledges, jumping and airborne from front/side/rear. Waist joins ribs and pelvis; long armored legs/greaves follow hip-knee-ankle chain; soles above ground. Cosmetic clearance samples nearby terrain up to 2 blocks; extreme cliffs/walls can still intersect a visual-only giant. No terrain mutation or movement override.
- [ ] SUSANOO-CORRECT-03 — Stage III–V head visibly larger and denser, stronger jaw/helmet, deep dark socket contrast and broad bright yellow-white eyes, independent head tracking. Compare all palettes and day/night, near/far. No promised bloom/dynamic light. Clouds and normal terrain occlusion remain.
- [ ] SUSANOO-CORRECT-04 — Verify stage V attacks and slam from the new grounded origin, same damage/reach/cooldowns, flight and guard poses; compare visual hit timing to actual damage. Compilation, shader loading and acceptance still pending.

### SSJ width-only correction (2026-12-09)
User clarified at 06:24 UTC that thin meant horizontal width, not opacity. Revert SSJ-only shader changes from 7010e49 exactly; preserve subsequent Susanoo changes. Billboard half-width is 80% of the pre-7010e49 size, height unchanged. Supersedes SSJ-AURA-THICK-01.
- [ ] SSJ-WIDTH-01 — Compare with 06:11 screenshot: narrower aura hugging player, restored original opacity, flow, shape and color; verify charge and sustained SSJ, no change to other auras. Compile/render pending.

### Perfect Susanoo visible core restoration (2026-12-09)
User screenshot at 06:23 UTC confirms the grounded base design removed the player from the chest core. Retain server-side walking/optional flight correction; project the entire rendered player model into the chest using the same size and terrain foot-plane calculation as the giant. Third-person camera follows the projection; first-person remains at the real grounded eye. This is a visual-only solution, not a physical elevated pilot: hitbox, attack origin, server position, nametag/shadow and unrelated world-space effects may still be at the base. No teleport or movement lock reintroduced.
- [ ] SUSANOO-CORE-01 — Stage V chest contains the visible player model (local and tracking client), at growth/full size, while walking, jumping and flying. Verify held items/accessories and fade on cancellation; check renderer culling from elevated freecam and distant angles.
- [ ] SUSANOO-CORE-02 — Third-person follows the visible core and freecam starts near it; first-person and server attacks remain grounded. Check walls, terrain clearance, camera aim/lock-on, player hitbox mismatch and remote observer behavior. A physically elevated pilot with grounded locomotion would require a separate movement/mount architecture; this patch does not implement it.


## December 10 — Earth, Lava, Gravity filter, Fullbring follow-up (runtime pending)
- [ ] Earth Throw gathers 19 actual geological block displays in a round cluster, with no fire impact; check inventory-only fallback, cancellation, impact and cleanup.
- [ ] Lava Throw gathers visible ground/inventory material, then becomes magma/obsidian with a molten core, retaining the cluster in flight.
- [ ] Ultimate Planetary gathers real fractured terrain blocks into a bounded growing sphere; verify normal impact, cancellation, and restoration.
- [ ] Floor Is Lava uses animated vanilla lava texture and converts only one exposed surface block per column, follows slopes inside existing vertical range, preserves caster platform and restores terrain; check rank-five sneak variant separately.
- [ ] Gravity filter excludes Curse-school techniques but retains actual Gravity and non-Curse gravity-element techniques; Curse filter unchanged.
- [ ] Fullbring mantle chest/arms/legs/visor assemble in sequence, no axial stretching, ribbons close to body; test both skin widths, moving, reactivation, remote players and sword swings.
- [ ] Crescent Fang and Cross Fang have readable sweeps and release follow-through; test projectile alignment, both main hands, and interrupted casts.
Source correction only; local build and rendered verification not performed.


## Fullbring rework — projectile and guard foundation
- [ ] Existing mantle appearance, summon effect and duration unchanged.
- [ ] Energy Blast tap vs 30-tick charge; successive 6/4/2 blades and 480-tick recovery; complete form ignores degradation.
- [ ] Projectile contacts, collision, PvP shared budgets, PvE single hit per target per activation, multiplayer, cancel/logout.
- [ ] Badge Guard bound hold, actual badge possession, release/unequip, guard break, slowdown and 125-tick recovery.
- [ ] Energy Barrage three full-blade shots and existing mantle consumption; verify shared damage cap.
- [ ] Existing legacy stage unlocks preserved; recovery trial grants restored guard and energy blast.
- [ ] Remaining new abilities and Clad-Type form are NOT implemented by this source pass.

### Fullbring continuation
- [ ] FB-06 Stage I/II M3 trial gates, stage III unlock, existing stage 4 mantle owners retain access.
- [ ] FB-07 Clad 55/45 timing and lifecycle; virtual blade has no inventory item; native attack caps and mastery.
- [ ] FB-08 Infusion expiry and coating exclusivity; form remains active.
- [ ] FB-09 New rendering and attack handlers still pending; do not mark complete until compiled and integrated.

- [ ] FB-10 Kick: approach, collision, animation, target hit and finisher recovery.
- [ ] FB-11 Golden Getsuga: charge, golden mesh, travel, contact and shared PvP cap.
- [ ] FB-12 Clad and weapon: first/third person, slim/standard model, no ghost effects. Compare original mantle summon and appearance.

### Fullbring reference correction (2026-12-10)
- [ ] FB-13 Stage 4 Cross Fang and Stage 5 Energy Barrage separate; old Cross Fang mastery/bindings preserved and stage 5 copies mastery once to Barrage. Cross Fang does not end form; Barrage retains prior mantle consumption.
- [ ] FB-14 Badge Guard, Energy Blast and Clad activation with empty hands or normal equipment, no badge item in hand; locked and sealed players remain denied.
- [ ] FB-15 Bringer Light ground/air and pursuit use independent new green path; cooldown unchanged. Check existing mantle summon and armor unchanged.
- [ ] FB-16 Cross Fang and spinning projectiles, charge/impact and ragged Clad rendering need runtime visual review; source changes not visual acceptance.

- [ ] FB-17 Validate new shader compiles in-game (F3+T), black bodies and red edges readable with shader packs off; no purple flickering or detached wheel charge.
- [ ] FB-18 Clad stage reveal spreads from main arm through torso and legs; irregular black robe silhouette, white trim, blade tracking, no exposed corners on both skin widths.
- [ ] FB-19 Cross Fang wheel distinct from six-blade barrage, charge disappears on cancel/release, impact immediately removes traveling mesh; Bringer Light afterimages and ground/aerial flares.

### Fullbring recording follow-up (0.75.31)

- [ ] FB-20 In the Matrix and equipped HUD, inspect the Clad-Type, Spiritual Blade, Bringer Kick, Golden Getsuga, Energy Infusion and Energy Barrage icons. Check that each has its own sprite.
- [ ] FB-21 In Clad-Type, check the torn silhouette and progressive assembly. Draw Spiritual Blade in each hand setting with empty hands and with an equipped sword. Check hand tracking in first and third person, then activate Energy Infusion in Complete Fullbring and check that the stronger red edge clears on expiry.
- [ ] FB-22 With a training dummy in daylight, use Cross Fang, Energy Blast and Energy Barrage from several steps away. Check the cross charge and impact, visible spinning blades as the Energy Blast blade count drops, and that the three Barrage projectiles remain individually readable. Hold and release Badge Guard while turning and verify the solid black tsuba clears on release.
- [ ] FB-23 Use Bringer Light from the ground and in midair. Look for the low ground flare and the vertical aerial flare. Repeat in Complete Fullbring and check the staggered sprint afterimages.

### Fullbring visual revision (0.75.32)

- [ ] FB-24 Hold Badge Guard in first person, pan horizontally and vertically, and release. The slim black tsuba should sit off the crosshair and clear on release. In third person, check the guard from the front and side each time.
- [ ] FB-25 Cast Energy Blast against a dummy at arm's reach and at range, in daylight and at night. Check the small red-haloed disc and visible impact on the near side of the dummy. Recast to see the disappearing blades. Check all three Energy Barrage discs and the gathering cuts before release.
- [ ] FB-26 Hold Cross Fang facing a dummy. Check the braced-hand charge and the black X with a scarlet halo. Cancel the cast, then land a point-blank hit and check that the full X briefly appears before it breaks apart.
- [ ] FB-27 Enter Clad-Type, turn and sprint. Check the cloth wraps and torn drape before drawing Spiritual Blade. In Complete Fullbring, activate Energy Infusion and check the moving scarlet blade edge and landed-hit effect.
- [ ] FB-28 Try Golden Getsuga from Complete Fullbring and check its golden charge, thick crescent, and impact. Use Bringer Kick and compare its contact cue to Bringer Light's ground and aerial wakes.

### Fullbring held sword and guard (0.75.33)

- [ ] FB-29 Load a save with Spiritual Blade or Energy Infusion in a preset or stored loadout. Confirm the old bindings clear and both techniques disappear from the Matrix. Check that a new character can qualify for the completion trial with M3 Clad-Type and Bringer Kick.
- [ ] FB-30 During both Fullbring forms, equip a wooden sword, then a different sword, and swing in first and third person. Check that the shadow blade follows native swings and the active sword style. Try both hand settings, put the sword in the off hand, and switch to an empty hand or a non-sword. Confirm the original sword remains in the inventory and its original look returns on form exit.
- [ ] FB-31 View Clad-Type from behind, above and in front on a classic and slim skin. Swing, crouch, and sprint. Check the shoulders stay covered and the pale trim stays inside the front V at rest.
- [ ] FB-32 Hold Badge Guard and turn while watching the black cross spin, with curved perimeter rails and red energy. Check that the first-person reticle stays clear and the effect disappears when released.

FB-21 and the blade-toggle and infusion portions of FB-27 are superseded by FB-29–FB-31.

### Fullbring fit correction (0.75.34)

- [ ] FB-33 In Clad-Type and Complete Fullbring, equip a wooden sword and compare its grip position with the unmorphed sword. Inspect both sides in third person, then swing in first person and repeat left-handed. Check that the fist stays centered on the hilt and the narrower blade has a single restrained red edge.
- [ ] FB-34 Inspect the Clad neck and shoulders from above and behind on classic and slim skins. Watch the joints during a swing and while sprinting. Look for continuous dark cloth, with pale trim only at the V and sash.
- [ ] FB-35 Hold Badge Guard in daylight. Check the open arcs and staggered spikes against the previous rigid ring, with the scarlet glow concentrated at the crossing. Repeat in first person and check that the reticle stays clear.

### Hollow corrections
- [ ] HOL-21 Garganta opens 2–4 blocks ahead on safe clear ground, right-click travel and return, disappears after 10s, cannot drop seal or overwrite blocks, persists expiry across save/reload, denied in combat.
- [ ] HOL-22 Sudo Vasto and full Vasto show owned awakened Bankai sword; restore prior model on end/swap/death, no separate Bankai power or cooldown bypass.
- [ ] HOL-23 Hollowfication M1/M2/M3/M4/M5 mask coverage 20/40/60/80/100%, hand-to-face pose and black/red reveal from clip, first/third person and observers, no ghost mask after cancel.

### Hollow audio and Gran Rey Cero
- [ ] HOL-24 Sonido and Flash Step each play only the new single-take cue, no auxiliary vanilla sound, test ordinary and pursuit variants.
- [ ] HOL-25 Cero charge/firing are separate sounds triggered once at accepted cast and actual release; test mastery/accessory timing, cancellation, multiplayer and clashes. Black Flash sound unchanged (silent recording).
- [ ] HOL-26 Gran Rey Cero raises dominant arm overhead, gathers cyan sphere and irregular streams from the hand, then thrusts forward; right/left-handed, first/third person, target lock, movement, cancellation and observer synchronization; GLSL runtime compile and no flicker. Existing windup, damage and cooldown unchanged.

### Hollow/Blood follow-up
- [ ] HOL-27 M5 complete mask covers both eyes and mouth; M1–M4 20/40/60/80% of the same opaque texture; no scaled texture, cancellation or observer ghosts.
- [ ] HOL-28 Temporary Garganta starts as horizontal black slit and opens vertically, jagged rim, cast pose, expiry and travel unchanged; chunk reload displays open gate; existing permanent gates remain unchanged.
- [ ] HOL-29 Sudo/full Vasto silhouette, curved horns, mane, shoulder/arm/leg joint fit and new shader in first/third person, armor/skin overlay and slim/normal rigs; Bankai size, one-handed normal/air/finisher clips, ordinary Bankai unchanged, restore model on end/death/swap.
- [ ] BLOOD-20 Blood school includes Kagune Vault/Impale, Tendrils, Centipede and Blood manipulation; old mastery and bindings remain; progression path, vitality and form exclusivity unchanged.

### User follow-up corrections
- [ ] HOL-30 Gran Rey grounded kneel stays throughout charge, hand center matches both handednesses and release; test airborne, first-person and modified charge duration.
- [ ] HOL-31 Point Blank Cero charge/fire and Cero Doble ordinary/sweep sounds; Flash Step plays single cue, no second transient.
- [ ] GATE-21 Dungeon Break mobs take normal melee, projectile, magic and environmental damage in Overworld, creative and survival; private instance protection and no-reward rules remain.
- [ ] HOL-32 Hollow Mask 8x8 blocky face art and unscaled M1-M5 coverage; no face clipping.
- [ ] HOL-33 Summoned Garganta matches placed Garganta model, tint and material when open; inner aperture opens smoothly, expiry and travel unchanged.

### Hollow Mask 32×32 reference redesign
- HOL-23, HOL-27 and HOL-32's rectangular coverage and 8×8 texture expectations are superseded by HOL-34–HOL-37; their cancellation/observer regressions remain relevant.
- [ ] HOL-34 Inspect Hollowfication M1–M5 on classic and slim skins: irregular separate fragments at early mastery, larger asymmetric plates at intermediate mastery, visible gaps at M4, complete bone-white hornless faceplate with crimson markings, dark eye sockets, yellow eyes and blocky teeth at M5. No horizontal crop or stretching.
- [ ] HOL-35 Inspect at near and far camera distances, facing sideways and while turning head; nearest-neighbor pixel art, no z-fighting with hat/skin layer, no clipping or unexpected floating mask.
- [ ] HOL-36 Check assembly animation at every mastery, cancel/expire/death, multiplayer observers, Bankai and Vasto interactions; no extra gameplay or mastery changes.
- [ ] HOL-37 Equip vampire mask independently and during Hollowfication; existing layer precedence and vampire appearance unchanged.

### Hollow Mask fit and reference correction
- [ ] HOL-38 On classic and slim skins, compare the M5 mask against the bare head: no width/height overhang, stepped forehead, tapered jaw, shallow shell physically meeting face. Orbit sideways and overhead; check opaque and transparent hat overlays, hair, head rotation, armor interaction and absence of floating gaps or z-fighting.
- [ ] HOL-39 Inspect all five ranks and assembly in motion: real missing mesh cells, visible fracture thickness, no rectangular backing; full mask has brighter ivory, continuous crimson half with pale streaks, sharp dark eye sockets and two interlocking tooth rows. Check near/far readability, no missing texture, expiry and observers. Vampire mask path unchanged.

- [ ] HOL-40 — Wider lower Hollow Mask: M5 jaw stays broad through cheeks and mouth, final chin spans ten of sixteen mesh cells (formerly four), no head overhang or floating; compare user screenshot and check all mastery fragments, teeth and side profile.

### User visual feedback — 2026-12-11 (after Hollow Mask jaw correction)
- [ ] HOL-41 — Gran Rey Cero grounded charge pose: **FAIL / rework requested**, screenshot `image(20261211-082421).png` shows a split-like pose with widely separated legs rather than kneeling. Supersedes the pose acceptance portion of HOL-30. Implement an articulated kneel with one grounded knee, the other foot planted near the body, believable hip lowering and torso balance. Avoid merely rotating straight native legs apart. Maintain overhead charge alignment with the dominant hand, both handednesses, existing gameplay timing, and airborne-specific pose. Test from front/side/back, classic/slim, on uneven ground, charge/release/recovery and cancellation.

### Vasto Lorde model and effects (0.75.35)

- [ ] HOL-42 — In a Creative test world, run `/veil unlockall` and bind Hollow Awakening Rehearsal, Sudo Vasto Lorde and Cero. Use `/veil mastery set sudo_vasto_lorde 1` and then `5` between casts. Check the broken mask, exposed side and shorter broken horn at M1, then compare the completed M5 head and body with Rehearsal. Check running, crouching and swinging on slim and classic skins. Confirm a helmet is hidden while transformed and reappears afterward.
- [ ] HOL-43 — Watch Rehearsal from several angles. Check that ribbons gather toward the chest, the reveal surrounds the body, and the mane and skirt move with the form. Compare Sudō’s shorter reveal. Check camera motion settings and observe a second player entering, cancelling or dying during the sequence.
- [ ] HOL-44 — Right-click in True Vasto to fire the horn Cero and use its third melee swing to see the pressure wave. Cast regular Cero while in Sudō and again outside it. Check charge tracking while turning, the white core and red intake, release alignment from side and end-on angles, and cleanup after interruption. Use matching mod versions on client and server.
- [ ] KI-41 — Kamehameha charge choreography: **REWORK requested**, recording `20261211-0827-48.5720712.mp4` (9.6 s; sampled frames show repeated hip-side charge sphere and transitions to beam). Charge needs more expressive animated motion, not just a held orb and largely static pose. Proposed implementation: distinct hand/arm gather, torso and stance anticipation, progressive compression and energy buildup with animated currents, smooth thrust into beam release and recovery. Verify quick/full profiles separately, first/third person, both handednesses, varying charge time, cancellation and multiplayer. Preserve existing server timing, beam direction/hitbox, charge rules and damage unless separately approved.
Both entries are unresolved user feedback, not implemented fixes. Attachment filenames identify chat evidence; binary recordings are not committed.

### Minecraft-style Vasto model and Sudō transformation (0.75.36)

- [ ] HOL-45 — In Creative, run `/veil unlockall`, equip Hollow Awakening Rehearsal and Sudo Vasto Lorde, and use `/veil mastery set sudo_vasto_lorde 1` and `5` between casts. Check the ivory chest, inset socket, horns, copper mane and split coat from the front, side and back. The broken mask and horn should read at M1, and the complete model at M5 should match Rehearsal. Check slim and classic skins, first-person arms, sprinting, crouching and armor restoration when the form ends.
- [ ] HOL-46 — Activate Sudō in third person. Follow the standing concentration, hand moving toward the mask, torso and limb manifestation, then the upright recoil as the mask appears and horns and mane settle. Repeat left-handed, interrupt the charge by leaving the ground, and end the transformation early. Check that movement resumes naturally and that another player sees the same reveal. Rehearsal still uses its own awakening.
- [ ] HOL-47 — In local Creative, open VeilFX Studio with F9 and choose Sudo Vasto Lorde. Scrub Standing concentration and Controlled reveal separately. Check that the pose and phase effects advance with the playhead and the model appears during the reveal. Close Studio and check that the preview clears.

## VeilFX — foundation and pending integration (2026-12-11)
Source foundation: 7b64065f96f6e8d1e459d798584a28fde5754342 and 23363493f298e79a106802ca23b9780f2bba2d67; test: 37a4fdcc426ece462da6fb67088bfa801f3c75a5. No rendering changes yet; visual checks are blocked until adapters/bloom are implemented.
- [ ] FX-BOOT-01 — Run `.\gradlew.bat veilFxTest` from the repository root with Java 25. Expected: `VeilFX foundation checks passed` and `BUILD SUCCESSFUL`. Covers graph validation, strict JSON parsing, curves, interpolation, budgets and recent-instance replay rejection.
- [x] FX-RELOAD-01 — PASS on user log 2026-12-11, reported mod version 0.75.30 (startup 04:22:19; F3+T 04:22:40), not current main — Launch normal client; inspect `logs/latest.log` (or the development run directory's `logs/latest.log`) for `VeilFX: loaded 1 effect graphs`. Press F3+T; verify the same message and no reload failure. The graph is deliberately invisible.
- [ ] FX-WORLD-01 — FAIL reported: abilities deactivate across dimensions; source correction committed, retest pending — Enter a disposable world, leave/rejoin and change dimensions; confirm no crash or VeilFX lifecycle errors. Existing SSJ and Divergent Fist should remain visually unchanged.
- [ ] FX-VIS-01 (blocked: renderer integration) — SSJ and other transformation auras: inspect first/third person, side/overhead, night/day, width vs height, glow falloff, terrain occlusion and original silhouette; compare bloom off/on and quality levels.
- [ ] FX-VIS-02 (blocked: renderer integration) — Divergent Fist: inspect hand tracking, ordinary blue vs Disgraced Marks color, initial and delayed impact, coating cleanup and preservation of existing visual detail.
- [ ] FX-LIFE-01 (blocked: actual effect routing) — World reload, dimension change, disconnect, multiple clients and interrupted abilities leave no orphan effects, duplicates or stale state.
- [ ] FX-PERF-01 (blocked: render backend) — Compare CPU/GPU frame times, draw calls and peak active effects under multiple simultaneous auras and large effects; verify low-quality fallback and shader pack behavior.

### Dimension travel regression — 2026-12-11
- [ ] DIM-FX-01 — Pull latest main and compile; activate SSJ and Divergent Fist, change dimension and return while still active. Verify actual ability, aura/coating and HUD, remaining duration and ability to deactivate normally; no activation bonus or timer reset.
- [ ] DIM-FX-02 — Repeat independently for LSSJ, Ultra Instinct, elemental awakenings, Hollowfication/Sudo Vasto Lorde, tendril forms, infernal forms and Fullbring Mantle. Preserve normal expiration, resource restrictions and recovery.
- [ ] DIM-FX-03 — Start a cooldown, change dimension and check remaining time; old-world cast anchors, targets and projectiles must not follow. Death/logout retain their original rules. Test with a second player if possible.
- [ ] DIM-FX-04 — Retest expanded source transfer handlers (4530cdb..c679ad7): Vollständig and Blut, ordinary Bankai and sustained relic Bankai, Susanoo, Fullbring Clad, Rosé/scythe, Heian Era, completed Hollow Rebirth and Dangai. Check appearance, mechanics and remaining duration; no activation replay.
- [ ] DIM-FX-05 — Check Air Fist/Air Walk, Lightning Fist/Cloak, Hardened Blood, Cleave, Increase/Reverse Gravity, Infinity, alternate Explosive Touch, Stone Walk, Speed Demon, Flame Shield/Mirage, Prospector/Pesquisa. Ensure coatings remain mutually exclusive, charges and cast budgets are not reset, and old targets/marks do not follow.
- [ ] DIM-FX-06 — Ordinary dimension flight: Ki Flight and Vampire Bat preserve eligible state; landing and normal eligibility restrictions still end them. Space ascent hands control to Space's flight system; Perfect Susanoo, flying relic Bankai and bat flight end at Space boundaries to avoid overlapping flight ownership. Verify return never grants unauthorized permanent flight. Collision phasing, gravity rotation, spatial attacks, encounter trials and anchored windups cancel on transfer.
- [ ] DIM-FX-07 — Remaining audit: ancillary ability controllers, exact packet ordering, player/entity replacement and multiplayer tracking, old-world resource cleanup, UI indicators and secondary states. Source corrections not blanket proof of all abilities.
- [ ] FX-EVAL-01 — Run `.\gradlew.bat veilFxTest` after pulling main (4cf8bbf or newer); includes parent inheritance of independent width/height/depth, opacity and emissivity and sprite frame evaluation. No new rendering expected.

### VeilFX renderer diagnostic — 2026-12-11
- [ ] FX-CI-01 — Java 25 GitHub Actions workflow now runs `veilFxTest` (086a8a0). Earlier Quincy compile failure fixed in 019152d; verify latest workflow result. This does not require user action.
- [ ] FX-RENDER-01 — Optional diagnostic only: `.\gradlew.bat runClient -PveilfxPreview=true` from repository root, then enter a disposable world and look at the point four blocks ahead of the entry position. Expect one blue translucent ellipsoid and a cycling energy ring; walk around it and view from above/below to check smooth adaptive orientation, depth occlusion, UV isolation and no flicker. Normal launcher intentionally does not show it.
- [ ] FX-RENDER-02 — Check resource startup/reload logs: bundled graph count now 2 (foundation_probe and render_probe), unless extra resource packs add graphs. Malformed graph or missing/mis-sized texture should reject the candidate set and retain last-good definitions. Preview is local-only and must be cleared on world replacement; no gameplay effects, no new aura/bloom yet.
- [ ] FX-RENDER-03 — Existing SSJ and Divergent Fist visuals remain unchanged in normal launcher. Full dimension retest queue DIM-FX-01..06 remains pending; no user testing required immediately.

### VeilFX material and attachment diagnostic
- [x] FX-CI-01 — Java 25 regression suite passed at 44a9105 (run 48792476757); previous Gson classpath failure fixed. New material/attachment commits require a separate green CI result.
- [ ] FX-MAT-01 — Optional preview launch `.\gradlew.bat runClient -PveilfxPreview=true`. Three bundled graphs load; world ellipsoid uses dark nonadditive parallax and ring uses alpha; main-hand ring uses alpha/additive. Orbit world probe, inspect stable silhouettes, no atlas bleeding, terrain occlusion, shader errors or flicker. Ordinary launcher should show neither diagnostic.
- [ ] FX-ATT-01 — In preview, test local player's main-hand ring in first and third person, slim/classic skins, left/right dominant arm, walking and casting. Expect joint-following fixed local crossed rings, not production Divergent Fist changes. Check reload and dimension cleanup. Actual bend deformation, weapon attachment, remote players and bone-space billboards remain pending.
- [ ] FX-BLOOM-01 — BLOCKED: selective GPU emission buffer and postprocess not yet wired. Do not expect any new bloom in this checkpoint.

### VeilFX selective bloom diagnostic
- [x] FX-CI-02 — Prior material/attachment checkpoint 10eae8f: Java 25 CI 48793493508 succeeded. No GPU test implied.
- [ ] FX-BLOOM-01 — Optional launch `.\gradlew.bat runClient -PveilfxPreview=true -PveilfxBloomPreview=true` in test world. World ring should show soft colored light spill beyond its unchanged geometry; dark core should not independently emit. Check startup, logs, shader errors, black screen or scene corruption. Normal .bat unchanged.
- [ ] FX-BLOOM-02 — Compare off/low/medium/high and intensity 0, .5, 1, 2 via Gradle properties veilfxBloomQuality/veilfxBloomIntensity. Verify opaque wall blocks emission at its source, camera orbit, window resize, dimension change, resource reload, performance and clean fallback. This is a diagnostic, not production acceptance.
- [ ] FX-BLOOM-03 — Validate actual GPU output-target routing, depth copy after opaque features and composite timing. If unsupported, disable diagnostic and report error. Framegraph alternatives, shader packs, first-person and model-part bloom are not yet validated or integrated; do not expect hand-ring bloom.
- [ ] FX-BLOOM-04 — BLOCKED until production integration: SSJ and Divergent Fist bloom must preserve geometry, discipline colors (including Disgraced Marks), visibility from all angles, hand tracking and dark detail. Other transformation auras follow. Independent per-material radius, settings UI and performance budget still pending.

### VeilFX integrated continuation
- [x] FX-CI-03 — Java 25 CI at e4de0cc (run 48822901232) passed graph/timeline, particle determinism and cap, export roundtrip and main/test compilation. Subsequent commits require their own CI checks.
- [ ] FX-EMIT-01 — Preview launch `.\gradlew.bat runClient -PveilfxPreview=true`; world probe displays bounded spiral sparks, fades and resets at its declared window. Verify no overdraw, flicker or stale particles on level change.
- [ ] FX-ABILITY-BLOOM-01 — Optional `.\gradlew.bat runClient -PveilfxAbilityBloomPreview=true`. Activate SSJ, LSSJ, Ultra Instinct and Divergent Fist, view third-person/observer, compare disabled vs enabled. Preserve original silhouette, widths, dark contours and blue/red fist palette; opaque terrain blocks emission. Check global intensity and quality, reload/resize/dimension transitions. First-person bloom, other auras and fist impacts are not included.
- [ ] FX-STUDIO-01 — Preview launch in local creative single-player, F9. Select graph/layer, scrub, play, change width/height independently, alpha, bloom, opacity curve mode and export. Check exported JSON at run-26.2/veilfx-studio, close/reopen, small window, dimension change and survival/multiplayer denial. No bundled file mutation or survival bypass.
- [ ] FX-WIRE-01 — Optional lifecycle channel registered and client handler implemented; needs explicit server producer/test and multiplayer/dedicated server verification before production use. Existing Visual packets unchanged.
- [ ] FX-FULL-01 — Remaining acceptance gates listed in VEILFX_PROGRESS; no blanket completion claim.

### VeilFX engine rules and path geometry
- [x] FX-CI-04 — Previous 13b6ac7 checkpoint passed Java 25 CI 48823465741; prior intensity variant passed 48823334490. New path changes require fresh CI.
- [ ] FX-PATH-01 — Optional path preview: `.\gradlew.bat runClient -PveilfxPreview=true -PveilfxPathPreview=true`. In test world, inspect moving blue tube and fading ribbon from side, end-on and overhead. Tube depth controls length, width/height independently control cross section. Ribbon should join smoothly, taper, not bridge teleport jumps; check reload, resize and level transfer. Add `-PveilfxBloomPreview=true` for separate experimental bloom comparison.
- [ ] FX-PATH-02 — F9 Studio selects path probe; beam width/height changes and JSON export should work. Static scrub intentionally lacks motion history so ribbon is absent in Studio. No weapon/ability trail promised yet.
- [ ] FX-RULES-01 — Follow docs/overhaul/VEILFX_ENGINE_RULES.md for future production visual acceptance; existing pending aura/fist/GPU tests remain open. No user action required for repository instruction changes.

### VeilFX world particles, poses and accessibility
- [x] FX-CI-05 — 897aebb path checkpoint and 850018f trail tests passed Java 25 CI; b2187f0 world emitter tests (48907662949) and 6f98a20 attachment source (48907757838) also passed. New settings/mixer and graph changes pending CI.
- [ ] FX-WORLD-PARTICLES-01 — Path preview launch `.\gradlew.bat runClient -PveilfxPreview=true -PveilfxPathPreview=true`: small sparks remain at birth locations while tube/ribbon moves. Check density, reload, teleport and dimension cleanup. No world mutation.
- [ ] FX-POSE-02 — Ordinary preview launch with `-PveilfxPreview=true`: main-hand blue, off-hand orange, head purple and green weapon diagnostic when Divine Scythe geometry is present. Inspect both dominant hands, first/third person, animated weapon motion and missing attachment suppression. No production pose replacement.
- [ ] FX-CIN-01 — Normal launch: Veil Matrix > Settings > VFX. Test motion and flash sliders independently at 0/50/100, camera shake off/on; confirm values persist across restart. Hollow Rebirth, Purple impact and Final Explosion camera motion respects controls; Solar Flare overlay respects flash and vanilla lightning-flash setting. Ability mechanics/timing remain unchanged. Other cinematics not yet fully routed.

### VeilFX expanded aura/impact bloom and authoring
- [x] FX-CI-06 — Previous cinematic/settings checkpoint 3ec6a6f and mixer tests 1d7d22b passed. Expanded aura adapter 01e2e46 and two-scale graph bloom fc3f7b7 passed Java 25 CI. Studio authoring checks pending CI.
- [ ] FX-ABILITY-BLOOM-02 — Opt-in `.\gradlew.bat runClient -PveilfxAbilityBloomPreview=true`: inspect Rosé, Heian aura, Vollständig wings/ascension and initial/pending/delayed Divergent Fist effects. Existing shape and palette remain readable; no broad dark-area emission, duplicate scene geometry or glow through opaque terrain. First-person fist and other form layers remain pending.
- [ ] FX-BLOOM-RADIUS-01 — Compare graph materials with radius 0, 8, 16, 24, 32 using preview and bloom flags and exported resource copies. Medium/high should show distinct narrow/broad diffusion, low intentionally shares one scale. Check resize/cleanup, performance and fallback; no exact pixel-radius or GPU correctness claim.
- [ ] FX-STUDIO-02 — F9 local creative preview: Authoring mode adds transform root, duplicates layer, safely deletes leaves and refuses parent/final-node deletion. Scrub to local window time and set/remove keys for all five channels; export and reload copy. Existing Move, graph selection and property controls retained. No full node-type or asset editing promised.

### Studio ordinary client access (supersedes preview requirement for FX-STUDIO-01/02)
- [ ] FX-STUDIO-03 — Launch via usual development .bat with no preview properties; enter local Creative single-player and press F9, or Veil Matrix > Settings > VFX > Open VeilFX Studio. Verify Controls shows Open VeilFX Studio and remapping works. Scene graph preview and pose attachments should render only during Studio, close cleanly and leave normal gameplay free of probes. Survival/multiplayer denied; world change clears session. HDR bloom remains experimental and opt-in; normal Studio can edit its parameters without visible HDR halo. Check ordinary startup shader logs and GUI rendering.

### Move-first Studio (replaces default diagnostic-graph entry)
- [ ] FX-STUDIO-MOVE-01 — Normal .bat launch, Creative local world, F9. Search actual technique names or discipline; filter all/editable; select SSJ/Rosé/Instinct/LSSJ or Divergent Fist and named phase. Compare original/edited, width and height independently, opacity, timeline scrub/restart; inspect live preview visibility at GUI scales. Unsupported moves clearly show not connected. Advanced graphs still opens old graph authoring workspace.
- [ ] FX-STUDIO-MOVE-02 — Edit two different phases, switch back to each (draft retained during session), save one, close, use actual corresponding ability and verify only that phase changes. Restart to verify saved profile persists; reset then save to restore defaults. Survival/multiplayer editing denied; saved profiles local single-player only. No ability acquisition or mechanical timing change; no lingering preview after close. Check actual first/third-person hand coating, initial/pending/delayed/crimson contacts and world aura. Rosé body accents and Heian wrist-specific layers excluded. GPU/bloom verification remains separate.

### Player viewer and second-impact editor
- [ ] FX-STUDIO-VIEW-01 — Normal launcher, F9 in local Creative. Actual avatar centered; camera starts facing player, orbit/tilt/zoom/Home work, preview remains anchored to avatar, no bob or actual player movement, normal camera restored on close, permission loss and world change. View uses current world lighting and scenery, not a standalone render target. Verify compact and full GUI sizes; all slider names and values visible immediately.
- [ ] FX-STUDIO-IMPACT-01 — Divergent Fist > Second hit. Opens Layers tab paused at tick three. Size sliders independent; core, streaks and broken ring disable at zero; add shockwave at >0; Shape adjusts radius, thickness, streak count and expansion curve; Color accepts six-digit RGB and default palette. Play/restart/scrub, original comparison, orbit from side/front/top. Save / Apply, close, use actual second impact; compare initial/pending/crimson remain unchanged unless edited separately. Restart retains profile; reset/save restores original burst and removes optional shockwave. No changes to hit delay/damage. Old three-field config remains compatible. Experimental bloom unaffected; manual GPU verification pending.

### Phase Workshop and player animation
- [ ] FX-PHASE-01 — Normal .bat, local Creative, F9 > Divergent Fist > Startup > Edit layers. Add ring, sphere, core, beam, sparks; edit dimensions, material, tint, transforms, opacity, key curves and original visibility. Duplicate/delete and compare original. Main/off hand/head attachment supported for fixed rigid geometry; verify actual posed tracking. Save and activate Divergent Fist, verify startup graph stops at its own phase boundary and coating separately remains active. Restore defaults and save. No change to hit timing or damage.
- [ ] FX-PHASE-02 — Second hit > Edit layers: add/delete additional layers, edit properties, disable original group only explicitly, compare against default; verify initial/pending/second/crimson phases do not overwrite one another. Normal legacy default remains if no save. Pending VFX remains target-attached; pending caster animation not yet bound.
- [ ] FX-PHASE-03 — Player animation: choose joint, scrub, adjust pitch/yaw/roll or XYZ, inspect smooth keys, delete at playhead, play/pause and original comparison. Test startup actual activation, contact and coating where bound, native skin and joint attachments, no hitbox/movement change, close/world cleanup. Preview other supported phase clips; full first-person and unbound phase gameplay routes outstanding.
- [ ] FX-PHASE-04 — Place an original PNG in run-26.2/veilfx-studio/imports (create folder if missing), type filename in Texture tab, choose columns/rows (each tile <=64px), import and set frame rate/tint. Check single frame and atlas, invalid filename/oversize rejection, F3+T/restart, persistence, GPU resource behavior.
- [ ] FX-PHASE-05 — Export move ZIP; inspect run-26.2/veilfx-studio/exports. Manifest, each connected phase JSON, legacy settings, animation keys and referenced PNGs should be present. Selected unsaved draft exported; other phases are last saved. Share ZIP for source review. Whole-bundle reimport is not implemented yet. Check latest CI separately; shader/GPU tests remain pending.

### Existing player animation editing correction
- [ ] FX-ANIM-NATIVE-01 — Normal .bat, local Creative standing on ground, F9 > Divergent Fist > Startup > Player animation. Press Play and scrub; original startup uses existing cast pose (not static idle); press Load original motion, observe all six joints populated with 13 sampled frames. Select arm/head/body/leg, Prev/Next key, adjust actual pitch/yaw/roll and XYZ, inspect key markers, delete selected frame keys and clear selected joint to restore native. Original comparison bypasses edits. Save/Apply then activate actual Divergent Fist, verify changed pose and no gameplay/timing change; export ZIP contains absolute keys. Repeat SSJ Charging aura. Other phases without native replay explicitly show Standing reference. Check close/reopen, world cleanup and restart, actual skin/hand attachments and both dominant hands. First-person native animation and all remaining phase mappings not yet complete. No claim of exact interpolation or runtime verification.

### Studio 2.0 unified workspace
- [ ] FX-ST2-01 — Normal F9 in local Creative: opens directly on Divergent Fist Second Impact; Moves search and Phases/Layers navigation remain in same screen. Native tab exposes original impact controls. Add a layer, rename/reorder, change width key and interpolation, undo/redo, switch phases and back; drafts persist. Save All then reopen; unsaved Close warns before discard. Export move ZIP includes unsaved drafts from multiple phases. Test at supported GUI scales. World-camera preview retained; isolated viewport/gizmos/import still outstanding.
- [ ] FX-ST2-02 — Startup > Player tab automatically samples native reference, shows joint tracks without a manual load; scrub, edit arm at playhead, compare original, undo/redo, save and test actual startup. Reference sampling must not dirty or replace unchanged native motion. Check frame stepping and loop/once. Timeline tracks are visual markers, not yet draggable keys. CI/manual verification pending.

- [ ] FX-ST2-03 — Export multiple unsaved phases, copy ZIP into veilfx-studio/imports, F9 > Moves > Browse ZIPs > Import as draft. Check all phases/legacy profiles and custom atlas, undo imported draft, save only explicitly, reject mismatched phases, extra/path-traversal/oversized entries, invalid texture/hash. In Texture tab Browse cycles available PNG files. Existing renderer version must match for native defaults; no arbitrary file extraction. CI/manual pending.

- [ ] FX-ST2-04 — F9 Second Impact: default core/streak/ring/shockwave native layer list; compare untouched original exactly, select Streaks and scale/rotate/translate, animate opacity, delete/re-add native layer, duplicate and reorder, set layer window; Save All and test actual second hit independently of initial and crimson. Repeat Crimson and legacy profile migration. Native palette remains shared; optional shockwave defaults off; verify bloom emission and dark outlines. Export/import v2 graph preserves deletions and old v1 projects migrate. CI and visual parity pending.

- [ ] FX-ST2-05 — Click track row/marker, drag an authored key to another time, verify other tracks and interpolation preserved; reject collision; undo/redo single drag. Test player joint frame drag, native reference not draggable until authored, mouse-drag orbit, exact transforms, particle settings, and 64-node v1 migration roundtrip. No isolated GPU viewport yet.

- [ ] FX-ST2-06 — Startup > Player: after automatic reference sampling, drag a grey native key or change a joint axis without manually capturing; edited axis becomes absolute, unedited joints stay native. Copy/paste a selected joint pose and mirror to other arm/leg, undo each action, verify original comparison and saved gameplay. Sampled interpolation may differ from original between samples; check exact fidelity visually.

- [ ] FX-ST2-07 — Divergent Fist initial/pending/second/crimson: select original native layer, Material tab tint, count, reach, thickness and strength, independently edit each duplicate, restore inherited look. Compare unchanged defaults, export/reimport v3 and existing v1/v2 projects; verify native contact layers in actual gameplay and no changes to timing. Native material shaders remain original; no GPU acceptance yet.

- [ ] FX-ST2-08 — F9 viewport: click numbered layer badges (including co-located native layers), cycle PICK/MOVE/ROTATE/SCALE, drag colored axis handles, undo once restores entire gesture. Check world and entity roots at multiple orbit angles/FOVs; right drag orbit and middle drag pan, Home resets. Projection is configured-FOV approximation, not exact mesh picking; bones/children and isolated scene outstanding. Check GUI clipping and native preview alignment.

- [ ] FX-ST2-09 — Layer template library Prev/Next: add and tint all 18 entries, orbit cylinder/cone/torus/arc/crescent, change mesh type, inspect transparent seams, animated lightning atlas and smoke/embers/motes motion. Preview shockwave expansion and flash decay, export/import all referenced generated PNGs. Test render budgets and shader behavior; no new assets above 32px per frame. CI/manual pending.

- [ ] FX-ST2-10 — Add sprite/mesh, select Layer > Hierarchy, group selected; unchanged pose with identity group. Hide/show group and confirm child's original opacity keys retained; edit group transform, reparent/detach, reject cycles; export/reimport enabled state. Hide/show native impact layer without changing curves. Native layers cannot be grouped; manual/GPU pending.

- [ ] FX-ST2-11 — Put several PNGs/ZIPs in imports; Browse opens same-workspace list, search/filter, page, refresh after adding file, select and import explicitly, cancel without changing selection. Expand View/Tracks toggles timeline rows without changing phase, playhead or draft; viewport drag still works. Check compact emitter panel and native core/shockwave inspector. Source/build/manual acceptance separate.


## Reference-only Hollow / Zangetsu visual correction (0.75.37)
Source acceptance pending; user-provided anime and in-game references plus approved daylight Bankai concept only. No gameplay changes. No passive Vasto aura.
- [ ] HOL-48 — Check True horns from front/side: connected flat angular bone, outward bend, forward and downward tapered tip. Sudō M1–M4 has one full matching horn and one fractured matching horn, same black-striped mask geometry with missing cells; M5 and True must be pixel-identical when posed alike. Verify orange scalp and flowing mane, crimson neck/wrist accents, native-sized limbs, shallow chest socket and black chest stripes.
- [ ] HOL-49 — Combine Vasto and Tensa Bankai; robe/arm overlays must not fight Vasto body; first-person sword and transformed arm remain readable. Check classic/slim, both hands, expiry and armor restoration. No idle aura for either Vasto.
- [ ] HOL-50 — Bankai: original head, black long coat, ivory edging and sash. Dangai: original head/hair, open V-neck, one torn sleeve with fine dark chain, dark-red lining; no orange extensions or Mugetsu face wraps. Inspect walking, sprint, crouch and first-person weapon arm.
- [ ] HOL-51 — Mugetsu: blue-gray wraps, black head hair and tapered back locks, dark lower garments, broad smooth black shader flames rising from the body and weapon arm (no orbit ring or pixel sparks). Check start/release fade, all camera angles and multiplayer, shader reload, and frame time. Preserve original clocks.

- [ ] FX-ST2-12 — Player tab: select actual projected arm/head/leg bone, switch MOVE or ROTATE, drag colored handle, undo once; compare native animation and save/reopen. Verify slim/classic rig and both main-arm settings, orbited camera, pose scrubbing. Add head/hand attached and grouped child layers, check anchors and translation alignment against actual geometry. Capture may be unavailable when avatar is occluded; world-camera preview and FOV approximation remain. CI and manual pending.

- [ ] FX-ST2-13 — Click actual rendered graph sphere/beam/sprite and native second-impact geometry rather than badges, verify nearest layer selected at multiple angles, duplicates retain correct identity, hidden layer pick via badge only, compare no scene changes when Studio closed. Check native initial/pending/second/crimson and transformed nodes. Texture-transparent pixels and world occlusion are not accounted for; projection uses configured FOV. CI/manual pending.

- [ ] FX-ST2-14 — Create a layer, Keys > X/Y/Z/yaw/pitch/roll, author two signed keys, scrub/play and verify actual movement/rotation in preview and saved gameplay. Drag key, change interpolation, edit via Move inspector/gizmo at playhead, undo; duplicate/export/import retains curves. Repeat native second impact and attached/grouped child. Existing static projects retain appearance. CI/manual pending.

- [ ] FX-ST2-15 — F9 > Stage: neutral background, selected actual player and selected phase only, terrain/sky/clouds/other entities/particles removed, orbit through formerly obstructing terrain. Check stage hook status, real rig, authored VFX and native emission; switch World and close screen to restore normal rendering. Test different graphics modes/dimensions, fog, weather and reload/disconnect; validate optional runtime mixin hooks. Third-party submitters, world lighting and a true offscreen scene target remain unverified/outstanding. CI/manual pending.


## 0.75.38 — user recording correction pass
Evidence: 20261212-0718-13.4667950.mp4 (Shikai handle/ribbon), 20261212-0718-51.9403693.mp4 (Bankai conical skirt, Dangai base shirt leaks, Mugetsu purple head and particles), 20261212-0720-14.2546698.mp4 (Vasto angular horns too narrow, mane/body proportions and chest). Source changes only; rerun HOL-48–51.
- [ ] HOL-52 — Shikai grip center: both hands and first/third-person, idle and Better Combat swing, verify hilt lies inside hand and ribbon begins at pommel. Inventory/GUI appearance unchanged.
- [ ] HOL-53 — Bankai close-fitting skirt and original head; Dangai skin sampled from player hand texture for exposed chest/weapon arm, narrower links, preserve original hair. Test skin variants; sampled hand pixel can be glove-colored on some skins.
- [ ] HOL-54 — Mugetsu: no purple particle cloud/old giant charge shroud, body fire starts before full transformation, cap covers original crown/temples, longer angular locks and continuous wraps. Check all frames and first person; attack wave geometry unchanged.
- [ ] HOL-55 — Vasto: enlarged connected zigzag horns, forward profile, longer mane and thinner body overlays, black octagonal chest cavity. Confirm M1 and M5/True parity, no idle aura and no sword/robe interference. Actual appearance not yet accepted.


## 0.75.39 — Vasto full-model redesign
User video 20261212-0730-36.3013187.mp4 (front, side, rear): prior geometry still read as armor, narrow straight hair and pants. Reference-only visual correction; no combat/timing changes.
- [ ] HOL-56 — True Vasto and Sudō M5 use the same exact head/body renderer. Compare in daylight, front, profile, rear, close and gameplay distance. Preserve prior zigzag horn front silhouette, now project farther forward in profile; M1–M4 one complete, one fractured horn and missing mask cells. Confirm no purple skin on complete skull, no passive aura, and no clipping when looking down.
- [ ] HOL-57 — Check cohesive ivory/black mask (black stripes, amber eyes, two tooth rows), broad orange mane, crimson collar/wrist/ankle tufts, painted chest and tied sash, torn hakama and exposed ivory feet. Test walk/sprint/crouch/flight, first-person arms, both skin models and sword hands, Bankai compatibility, expiry and armor restoration. No rendered acceptance yet.

- [ ] FX-ST2-16 — Keys > Curve editor: add by double click, drag time and value, right-click remove; exact signed numeric input; copy/paste key and entire same-channel curve to another layer, reject collision, one undo per slider or curve drag. Ctrl+S/Z/Y/C/V/D, Shift+Ctrl+V full curve, Space and arrow keys; text entry must remain unaffected. Switch phase then return to confirm playhead and selected layer/track restored, dirty marker disappears after save. CI/manual pending.


## 0.75.40 — Vasto texture / clearance follow-up
Evidence: 20261212-0737-57.2928704.mp4 (27 seconds, front/profile/rear and closeups). Keep the approved angular horn mesh; mirrored 16-degree forward yaw around each temple. Fix the 18-row face tile previously clipped at 16 rows and fit it within the head height; separate crown/side surfaces, remove overlapping chest rectangles, use texel-inset UVs and attach shorter notched cloth panels to the same leg frame as the ankle and foot. No aura or gameplay changes.
- [ ] HOL-58 — Compare horns head-on and in profile; check clearance while turning, looking up/down, sprinting and flying. Inspect jaw, crown, chest socket, collar, ankles and coat from all angles; check no flickering or holes during walking and first-person rendering. Repeat Sudō M1/M5 and True parity. Freecam placed inside geometry may still intersect normally. Source only, visual acceptance pending.

- [ ] FX-ST2-17 — Divergent Fist Startup and Hand Coating: edit main/off wrap and wisps independently; tint, opacity, hide/delete, add, animate offset/rotation, compare original. Verify first/third person, slim/classic and left-main settings, startup/coating saved profiles. Export/reimport v4, migrate v3, verify shader/emission quality. Heian extra wrists retain prior rendering. CI/manual pending.


## 0.75.41 — Vasto horn pitch and material corrections
Evidence: 20261212-0744-13.7218447.mp4 (31.7 seconds, profile and shoulder closeups). Keep the current horn mesh, change its mirrored local yaw to 30 degrees and pitch forward by 12 degrees at the temple pivot. Remove rectangular black markings from the pale left-arm front/back/side atlas tiles. Dark right sleeve now uses a dark shoulder cap. Add a centered rear Hollow socket aligned with the painted front socket; retain the existing front art and other materials. No gameplay changes or passive aura.
- [ ] HOL-59 — Compare 0.75.40/0.75.41 horn silhouettes in profile and head-on; check tips and bases for intersections with the face, hair and each other at extreme head pitch. Verify clean ivory left arm, dark right shoulder from above, and back socket with matching height to the front. Test both slim/classic rigs, first-person arm, Sudō M1/M5 and True. Rear socket remains a painted cavity, not a literal through-body opening. Rendered acceptance pending.

- [ ] FX-ST2-18 — SSJ, SSJ charge, LSSJ, Ultra Instinct, Rosé: select original aura layer, scale/tint/animate/hide/duplicate independently; default unchanged, orbit steep angles for hybrid forms, click geometry, save/reopen and v5 ZIP roundtrip. Compare legacy gated bloom when enabled. SSJ original billboard preserved; body-attached accents not yet editable. Verify shader compilation and native visuals in game. CI/manual pending.

- [ ] FX-ST2-19 — Material tab on graph layer: cycle all four Depth policies behind/in front of terrain and other effects, verify default test/no write unchanged; export/reimport policy. Inspect emissivity 0–32 and bloom 0–8, GPU gated indicator, test with existing bloom preview flags and attached head/hand graph geometry. Ensure emission never writes shared scene depth, first-person remains safe; check transparent sorting, GPU validation and ordinary startup. CI/manual pending.


## 0.75.42 — Vasto gaze-aligned horns and skull
Evidence: 20261212-0749-42.9961207.mp4 (20.77 s, sampled front, profile, rear, above and below) and five supplied anime reference images. Remove the extra horn yaw/pitch transforms; author both mirrored angular bases directly in local coordinates, with the terminal taper parallel to local -Z (gaze). Use transported 3D cross sections and shared full/stub prefix. Rebuild mask as 24x24 shared full/fracture art, curved connected grid, defined narrow eye sockets, nasal bridge, cheek contours, two tooth rows and elongated jaw. No torso/hair redesign, no new aura, no gameplay changes.
- [ ] HOL-60 — Inspect the full horn from front/profile/above; front elbow stays angular and tip points straight ahead along gaze, without crossing mask or other horn. Rotate head with camera and animation. Check skull stripes, eyes, narrow jaw, no exposed original skin on complete model, broken mask and stub on Sudō M1–M4, exact M5/True parity. Test first/third-person and daylight. Source geometry and texture changes only; in-game acceptance pending.

- [ ] FX-ST2-20 — With existing legacy bloom gate enabled, set native aura/hand/contact EMISSIVITY curve to zero then >1, verify scene geometry and opacity unchanged while actual HDR glow disappears/intensifies; animate keyframes and save/reimport. Compare untouched native defaults, dark impact core and bright edge selectivity, first-person fallback. Shader attribute/format compatibility and GPU acceptance pending. Ordinary launch remains gated.

- [ ] FX-ST2-21 — Vasto and Sudō: edit actual dark ink/red current, charge orb/intake/sparks, release core/shell/rings and pressure plume independently; compare default original, hide/duplicate/tint/animate, save/reimport v6, verify material separation and flow bloom under existing gate. Other form/model overlays unaffected. CI/manual pending.

- [ ] FX-ST2-22 — Gran Rey Cero, Special Beam Cannon, Bala, Ki Blast: edit spatial/animated art/depth/filament groups where available; hide, duplicate, tint, rotate, scrub; compare original defaults and end-on/broadside beams, native charge/release pose, projectile position, export/import and saved live behavior. Pass-level only, internal primitive split and runtime acceptance outstanding. CI pending.

- [ ] FX-ST2-23 — Edit two phases' graph and native Style, Save All, restart and check both pairs persisted; legacy phase/profile files still readable and unchanged. With a backup, simulate invalid workspace.json or failed atomic write; no partial applied state, drafts retained, original file preserved. Restore backup before further testing. CI/manual pending.

- [ ] FX-ST2-24 — Add mesh/sprite to Gran/Special and aura phases, cycle world/entity/main/off/head, scrub and orbit to inspect actual caster motion, verify local gameplay, remote entity does not incorrectly attach to local avatar, no ghost effect after expiration/disconnect; first-person head and weapon/target not claimed. Unsupported emitter/bone options skip. CI/manual pending.

- [ ] FX-ST2-25 — Blue stationary/orbit, Red release/merge, Purple direct/merged/maximum, Final Explosion charge/wave and Spirit Ball impact: edit real spatial/art/depth/filament groups, compare default and variant isolation, scrub charge and travel, save/reimport, verify actual gameplay route and cast pose. Confirm unlinked alternate red/blue and shared Spirit Orb packets stay original. Check native shader and original visuals. CI/manual pending.

- [ ] FX-ST2-26 — Pause at fractional tick, orbit and compare exact procedural geometry, art/material, authored graph and native pose across frames; fresh repeated charge sample stays visible. Gran charge actual kneel/arm motion follows scrub and root height; Vasto horn Player tab auto-reference and live authored charge pose; Sudō Cero clip does not affect ordinary Cero. Global shader GameTime remains animated. CI/manual pending.

- [ ] FX-ST2-27 — Fuga four profiles, Raigo charge/descent/wave, Kirin descent, Zoltraak circle/release, Hakai impact, God Split base/Rosé, Black beam base/Rosé. Inspect original layer routing, edit one pass without suppressing unexposed passes, compare variants, scrub, export/import, test local gameplay. Shared casts remain unlinked. CI/manual pending.

- [ ] FX-ST2-28 — Import a valid older one-phase move bundle after adding other phases; confirm only listed drafts change and missing phases persist. Reject duplicate/unrelated entries; ensure oversized exports fail cleanly without publishing partial ZIP. CI/manual pending.

- [ ] FX-ST2-29 — Player tab: load original Fuga/black/Heian charge, Raigo, Hakai and base/Rosé divine release motions, edit one joint and verify correct live cast variant. Unobserved/expired effects do not select another variant; no hit Hakai leaves native pose. Compare original motion and scrub. CI/manual pending.

## Space planetary foundation — unverified
- SPACE-01: Ki Flight ascent to shared orbit, Earth returns to original safe X/Z; legacy active trip retains old Earth coordinates.
- SPACE-02: Starfinder sneak-use cycles six planets and Earth; End observatory behavior unchanged; no Dragon Ball tracking.
- SPACE-03: Approach each planet, land, return via Ki Flight/Starfinder/gateway; check persistent landing, surface flight cleanup, relog, death and multiple players.
- SPACE-04: Namek requires Gran Rey Cero for orbital entry; capsule route unchanged; test combat restrictions, alternative teleports and border.
- SPACE-05: Existing Super Dragon Ball collection, regional rarity and respawn unchanged; check planet visuals and performance.

- SPACE-06: Explore fresh planetary chunks; mine each of ten ores with iron pickaxe, Fortune and Silk Touch; compare block and item sprites.
- SPACE-07: Fly around orbital belts 700–1250 and 1900–2600 blocks from origin; verify physical asteroid collision, mining, persistent removal after reload, and no overwrite of existing/protected builds. Verify sparse remote meteors.

- SPACE-08: Craft Celestial Atlas (book, compass, spirit gem); confirm unvisited/landed status survives death and relog and that it never exposes SDB locations.
- SPACE-09: Generate fresh chunks across each planet; verify three biomes, surface variation, formations, ore generation and Verdantis canopies without missing registry errors.

- SPACE-10: In fresh chunks on each planet, locate its landmark using /locate structure maxmod:<id> (pyron_forge, cryonis_vault, verdantis_grove, mechanos_relay, aetherion_sanctuary); inspect alignment, doors, floors, chest loot, and biome restrictions. Confirm existing trial altars and observatories are unaffected.

- SPACE-11: Compare jump/fall and exposed weather on all five planets. Equip/remove each celestial accessory, check its described effect, appearance, rolls, death persistence and cleanup on Earth/creative/relog; verify Gravity discipline and existing accessories still function. Check no unintended modifier stacking or permanent penalty.

- [ ] FX-ST2-30 — Open Studio (F9): Divergent Fist second impact opens the actual core layer and Material tab rather than global legacy sliders. Select energy streaks/ring, hide/show using the layer stack, add/duplicate a template at compact GUI scale, and confirm selection stays visible. Search linked moves; toggle All moves to inspect unsupported entries; selecting another phase opens its layers. Confirm full names on hover. (800c790, cbc62c3; CI/manual pending.)
- [ ] FX-ST2-31 — Create keys on two graph channels at distinct times; click either visible marker, verify its channel is selected, drag and undo. Overlapping markers prefer current channel. Scrub to the end, author a key at 1.000 and check timeline/curve; stepping and timeline release refresh the exact value and inspector. For a phase without a dedicated native cast pose, author standing-rig tracks, scrub and inspect slider values. Export after edits; reimport a valid ZIP and verify no incomplete export is published on oversize rejection. (800c790, 8313bd4, cbc62c3; CI/manual pending.)

- SPACE-12: At 4/8/16 chunk render distance, fly directly from Earth orbit to every planet and back; compare planet scale and direction while moving, Sun visibility, solar approach boundary, cruise speed, and Earth flight restoration. Confirm the six planets do not disappear across render distance and no extra teleport is required in orbit.

- SPACE-13: Craft and equip each of seven sets (28 items), inspect first/third-person armor textures, repair, enchant, trim, affix policy, death persistence and full-set effects; mix pieces and confirm bonuses turn off. Verify accessory effects do not stack with the same armor environmental effect.
- [ ] FX-ST2-32 — In F9 second-impact Material, open Tint, drag the saturation/value square and hue strip; check live RGB, exact hex, and native inherit reset. A full drag must be one undo action, and inherit resets only tint. Repeat on a new sprite's Texture tab. At smallest supported GUI size confirm controls do not overlap Save All. Solo a native layer and a grouped added layer; test hidden ancestors, sibling suppression, compare Original, switch phase, delete the selected last layer, and Save/Export while soloed. Neither isolation nor temporary visibility may be persisted. Unmapped native passes can remain. Keys > Channel opens direct selection for all eleven channels. (3c3f5df, 3fb9c87, fa798c0; manual pending.)
- [ ] FX-ST2-33 — Browse all templates from Layers; search ring, lightning, smoke, beam and mesh variants, click one and play/scrub/orbit the actual effect preview. Cancel and compare draft/undo history; no template should be saved or added. Add one explicitly and confirm exactly one real editable layer, one undo, and correct appearance. Verify gallery cannot edit existing tracks and Escape returns to layers. (be48fed; CI/manual pending.)

- SPACE-14: Summon all 25 `veil:<id>` planetary creatures, inspect family/role models, walk and attack poses, telegraphs, loot, damage and boss phase II; verify no invulnerability and check shields and multiplayer.

- SPACE-15: On each planet sneak-use Atlas to accept; defeat correct local enemies, relog/die, claim once, check cooldown and subsequent stages; no credit for other planets or non-player kills. Interact with envoy, check explicit emerald/material trade and insufficient payment; check survival and multiplayer.

- SPACE-16: Generate fresh planetary terrain, /locate each maxmod:<planet>_outpost; inspect building alignment, trade hall, envoy persistence and loot. Test on an old save outside existing chunks.
- SPACE-17: Sneak-use Atlas in Space to survey orbital sites; fly to station, satellite and ruin; inspect physical collision, accessibility, loot and generation altitudes. Verify no structure intersects the Sun or fixed planets, no overwrite of old chunks, no collectible tracking, and asteroid compatibility.

- SPACE-18: Trigger each boss signature in both phases; verify warning geometry matches hit geometry, safe gaps, one hit per player, shield and block interaction, no terrain damage, distinct pose, recovery, frozen/curtain cancellation and phase transition.

- SPACE-19: On Mechanos compare exposed vs sheltered mining and armor protection; on Aetherion compare sprint above/below Y150, shelter and gear. Return to Earth and verify modifiers and messages clear. Existing heat/cold and Ki Flight remain functional.
- SPACE-20: Use Atlas with compass in other hand to locate settlement; complete contracts to reach Recognized/Trusted/Honored; verify cost and eight-item daily stock are persistent, independent by player and planet, and refresh next Minecraft day. No discounts gate abilities or planetary access.

- SPACE-21: Observe an envoy patrol and interact while moving; verify it stops, returns toward its saved home after displacement and stays near the hall after relog. Check Starfinder directional particles, actual 3D range and Y for all planets from different positions; no Super Dragon Ball targeting.
- SPACE-22: Run celestialContentCheck (optionally -PcelestialPython=python on Windows) or check CI. Verify fresh world startup and generation separately; static checks are not runtime acceptance.
- [ ] FX-ST2-34 — Save a custom regular layer or group via Layers > Templates / my presets > My presets. Reopen the Studio, search and audition it, then add it to a different linked phase. Confirm graph properties, child hierarchy, imported atlas references, timing, and visibility survive; duplicate names/native-only layers fail clearly. Cancel restores the prior playhead; insertion is a single undo operation. (3592d53 / 87eb411; CI passed.)
- [ ] FX-ST2-35 — Zoom/pan the timeline, page layer rows, select names without seeking, and retime both ordinary layer keys and native-reference keys. Verify visible time range, playhead, selected channel, normalized layer-window time and full-phase slider remain consistent at endpoints. (f6d8dcf / a1217bc; source CI partial.)
- [ ] FX-ST2-36 — Player tab: choose a joint, toggle Axes and drag only Pitch/Yaw/Roll/X/Y/Z; verify other axes stay unchanged, axis deletion/reset, original reference promotion, and collision rejection. Full rig: key, copy/paste across frames and phases, delete whole frame, explicitly replace with native motion, Undo/Redo, save/reopen/export. Test exact numeric values and 13–33 sampled native frames, >512 authored keys, native and additive tracks. (2aefa2c / b9476ec / 1e6c4de / 6d6aae1 / a1217bc.)
- [ ] FX-ST2-37 — In viewport select rendered effect and press F/Frame, orbit and zoom around the actual effect; test large beams, solo geometry selection, bone framing, invisible-layer anchor fallback, and Home reset. Verify no player/world movement. World collision may still constrain camera; neutral stage is not a separate framebuffer. (de4ae93; CI/manual pending.)

- SPACE-23: Locate the five outposts in new chunks, inspect distinct building silhouettes, flooring/entrances, lighting, shelter, envoy placement and chest access. Verify previous generated settlements are unchanged and /locate uses the original stable IDs.
- [ ] FX-ST2-38 — Verify Cero standard/point-blank and Cero Doble release/orange/red variants separately. Toggle each actual artwork, depth, procedural ring/muzzle (where present), and streamer group; edit tint, transform, window and opacity; save/export/reload and compare with default. Check sustained-packet timing and no cross-variant changes. Dragon Fist: isolate charge orb/ring and strike body/head/horns; compare untouched geometry with baseline. (2d9730e / 9368414 / 21e001ce.)
- [ ] FX-ST2-39 — Black Whip, Blood Beam, Sonido and Instant Transmission echo: verify native passes listed in Studio match live effects. Pick default depth/filament geometry directly in viewport, then solo/frame/edit it. Check ordinary world rendering, existing animation behavior, no extra geometry or gameplay changes, and shared charge packets remain unlinked. (a828285 / e31a2bd.)

- SPACE-24: Fly close to every planet and check complete silhouettes, materials, Sun corona, distant visibility and frame pacing. Compare each peaceful envoy's clothing and face to its local hostile mobs.

- SPACE-25: Run `./gradlew celestialPackageCheck` (or `gradlew.bat celestialPackageCheck -PcelestialPython=python`); check archive integrity and presence of generated assets. Install the normal development JAR and test fresh Space generation separately.

- SPACE-26: Inspect the GLSL material shader in a real client with shader compile logging, near/far planet approaches, day/night sides, animation and parallax while moving; confirm all seven worlds and the Sun render with no seams or missing shader pipeline. Check ordinary dimension skies remain unchanged. HDR bloom not yet covered.

- SPACE-27: Visit each planet and inspect its custom surface sky, fog blending, sun disk and existing precipitation; confirm Namek and Hueco Mundo are unchanged and ascent returns to the shared orbit. No new weather events should trigger.

- SPACE-28: Verify orbital HDR bloom, foreground occlusion, resize/reload, disabled fallback, no leakage to other dimensions or ability bloom and frame pacing.
- [ ] FX-ST2-40 — With matching protocol-99 client/server, test Kamehameha vs Quick charge/release/channel and Destructo Disc vs Quick charge/flight with identical radii; edit each independently and verify the other variant is unchanged. Check full and shortened accessory-adjusted charge clocks, held max charge, synthetic projectile IDs, interrupted casts, repeated packets, replay, original render appearance, export/import, and unchanged gameplay. (85cb6b1 / f5988fa / f20a21f / 4e2080f.)
- [ ] FX-ST2-41 — Ordinary Cero and Doble charges plus red/orange hand charge, Spirit Ball overhead and travel: inspect source-tagged phase selection, exact actual normalized progress, independent native passes, and default parity. Verify ordinary/untagged effects retain original behavior. Exercise Kame/Disc/Spirit and ordinary Cero cast animation editing during live charge; signed dual-hand charge and projectile motion are visual-only, not independent player-pose overrides. Check client/server packet roundtrip in actual game. (89f5688 / efda085 / b7480b2 / 38ffc18.)

- SPACE-29: Inspect every boss signature release against its fixed telegraph in both phases; check annular safe center, crystal corridors, root ribbons, relay lanes and astral spokes, shader compilation, visibility from oblique angles, recovery and multiplayer effects. No damage changes expected.

### Space implementation handoff (0.75.42, f03ccf0)
CI compile, VeilFX tests, celestial static and packaged JAR checks passed. All SPACE-01–SPACE-29 manual checks remain OPEN unless actual user evidence has been recorded separately. Prioritize launch/datapack registry errors, ascent/return and save/flight cleanup first, then fresh-chunk generation, loot and transactions, combat and visuals. Build locally with the ordinary Gradle workflow; verified CI output path `build/libs/veil-bound-26.2-0.75.42.jar`. No uploaded downloadable artifact.
- [ ] FX-ST2-42 — In a fresh Studio workspace, independently select, solo, tint, transform, time, hide, duplicate and delete Gran Rey charge sphere/intake/surface arcs; Cero and all Doble charge sphere/bands/tails; Bala core/shell/trail; Ki Blast and Spirit Ball outer sphere/white core; regular/quick disc faces/rim; Black Whip strands/target ring. Verify real geometry and baseline render order/appearance from multiple angles, not only added overlay sprites. Existing first-person Cero coil must still render all components. (72acfbd / f32b2a2 / 1b8eb61 / fb382c1.)
- [ ] FX-ST2-43 — Open saved schema-6 combined spatial projects and old move ZIPs. Confirm untouched original renders and picks as before. Select combined layer > Material > Split original components; verify all original channel curves, window, transform, tint and visibility copied; undo/redo, export and reload schema 7; confirm deleted original layers stay deleted, full budget rejects split without mutation, and duplicates remain separate. (a05eab4 / 12f517f / e714ffb / edaa1aa / 715164e / 3cffe0c.)

- WEATHER-01: Compare nearby and distant players, negative region coordinates, dimension travel, formation/peak/dissipation and edge fade; verify natural schedule persists after reload, no forced chunks or vanilla rain changes, preview is local and cosmetic, visual settings persist, global enable/disable works, Atlas/envoy forecast status and existing natural magic mob loot remains obtainable. Check no events in private realms.

- WEATHER-02: Preview each weather identity in a permitted dimension; inspect unique patterns, shelter occlusion, slow transitions and edge fade, compare reduced/full/off modes, dimension change, disconnect and stale packet expiry. Confirm ordinary planet skies, vanilla rain and VeilFX editor previews remain intact. GLSL compile and appearance require a client.

- WEATHER-03: Run `/veil weather survey` on Earth, Verdantis and in Space; compare region-center coordinates and estimated formation to local status on arrival. Check border filtering and no chunk loads or collectible locations. Preview events do not appear in natural surveys.
- [ ] FX-ST2-44 — Open every normal/black and Heian Fuga charge, flight and impact phase. Select flame material; hide/solo/duplicate, tint, transform, retime and change opacity. Compare inherited shader against original, including black flame branch and Heian crimson. Explicit hue uses shader metadata, not replacement meshes; check shader linking, rendered hue and geometry picking on real GPU. Import schema-7 projects with edited or deleted spatial layers; implicit flame material becomes explicit without restoring deleted spatial geometry. Export/reload schema 8 and confirm deleted shader stays deleted.
- [ ] FX-ST2-45 — With ability bloom preview enabled, edit Extra glow on furnace and supported depth layers, animate it with emissivity keys and reset curve. Confirm 1 preserves inherited appearance, <=1 adds no emission, >1 adds selective HDR emission only; hiding/solo/opacity and timing apply to emission too. Compare disabled bloom flag, no-GPU fallback, and ensure no duplicate ordinary-scene submissions. Verify unaffected aura/contact bloom and shader tint metadata. (9261a75 / f9e9233 / 096e36a / 33bac35 / e356843 / 79b8f96 / 93543ae.)

- WEATHER-04: Check natural exposure, phase scaling, shelter, gear protections, dimension travel, flight, domains and creative/spectator cleanup. Verify previews cannot alter natural gameplay and planetary atmosphere remains independent.
- [ ] FX-ST2-46 — Open F9 Studio with no preview flags. Default stage should show the actual avatar and production effect in the centered dedicated texture panel, with opaque chrome outside. Verify camera orbit/pan/zoom, F frame, Home reset, wide/compact windows and timeline expand/collapse. Compare stage/world switch and original/edited/solo. Check UV orientation, render ordering (including bloom), geometry pick and joint/layer gizmo alignment at multiple GUI scales and aspect ratios. Resize while previewing; switch worlds and close/reopen, ensuring no stale texture or GPU errors. Force capture failure and verify live-stage fallback. (1ba0fd3 / 7596dbc / 21c3aa3 / b4df39b / 54dd2ec / be9a049 / db111be / b95b370.)
- [ ] FX-ST2-47 — Studio camera: use View toolbar front/back/left/right/top, A (frame all), F (selected), Home, +/- and wheel, middle-drag pan and right-drag orbit. Check player/effect fit on narrow, short and expanded panels; resize and switch world/stage without jumps, verify distant large effects center at camera limit rather than unexpectedly reset. Compare actual gizmo and pick alignment and crop orientation. (afd7d8b / a82ec3e / 44937c7 / 6abefde / 3be880e / 143e12a / e607f5a.)
- [ ] FX-ST2-48 — Player Exact tab: scrub between keyed and native reference frames; verify all three values follow playhead, editing pauses playback, typed values remain stable while on the same frame, and seeking discards unapplied input with a clear status. Test original/edited comparison, phase switch, absolute and additive tracks, unavailable native sample, and apply/undo. Never key stale values from a different frame. (44937c7 / 3be880e.)

- WEATHER-05: During a natural peak, use /veil weather observe or sneak-use Weather Journal at three distinct exposed locations (48 blocks/20 seconds apart); verify same-event restriction, persisted reward limit, ordinary samples and no preview/creative rewards.
- WEATHER-06: Observe marked naturally spawned creatures during matching peaks; verify local cap, ordinary loot, one extra sample per day, expiry and restoration, no extra spawning or boss buffs, and particle settings.
- WEATHER-07: Craft Weather Journal; use with compass/spyglass, interact with planetary envoy, find new Weather Lookout in fresh chunks, inspect deck, ladder and chest. Verify no changes to old observatory or trial IDs, and shelter suppresses orbital weather visuals/exposure.
- [ ] FX-ST2-49 — Edit and compare Getsuga Tenshō and Full Power Getsuga in Shikai, Bankai and Dangai (Hollow uses the existing Bankai visual band). Verify independent crescent body/rim/wake/arrival-ring/artwork, baseline inherited appearance, native selection at broadside and edge-on angles, and radius/accessory adjustments without cross-form leakage. Legacy unencoded profiles remain unchanged. Export, reimport, and save all six phases. (8e00f54 / 4049611 / 1ea6383 / 71c45d1.)
- [ ] FX-ST2-50 — Heilig Bogen light/strong arrows: independently edit body/core/art/filament. Hirenkyaku: rings, ground trail and artwork. Dankū: face, frame, scanning bands and repeat timeline. Chidori contact: thrust lightning, conditional contact arcs, artwork/filament. Reverse Cursed Technique: self/linked current and separate healing pulse ring/orb/art. Verify independent edits, solo, duplication, deletion, export, inherited appearance and original gameplay. Chidori hand-attached charge, Quincy bow draw and player cast motion are not newly bound by this pass. (8e00f54 / 4049611 / b7b5308 / 6dc61af.)
- [ ] FX-ST2-51 — Edit normal and awakened Chidori charge in Studio: core, branching lightning, awakened forearm currents. Confirm actual posed main-hand anchor for both dominant-arm settings and slim/classic skins, accurate geometry picking/gizmos, scrubbed lightning clock, add/duplicate/remove/tint/transform/opacity/window edits and custom attachments. Compare first/third person and unedited appearance. Test actual accessory-adjusted windup and full charge during rush; confirm contact pose only for observed contact, not a miss. (8ab89b1 / e6483c9 / befde47 / b4986c8 / 7989f65 / d5ed2da / 614d853.)
- [ ] FX-ST2-52 — Edit Heilig Bogen normal, Blut, ascended, ascended Blut draw separately: limbs/grip, bowstring, nocked arrows. At early draw arrows are naturally absent; verify original conditional geometry, fully drawn pose, held input, release/cancel, actual draw progress including accessory windup changes, left/right handedness, first-person presentation, NPC fallback and no duplicate world bow. Verify native grip transforms versus custom bone attachments, saved edits, export/import, solo/visibility and cutout-material opacity behavior. New held layers do not expose HDR emissivity controls. (1de4cf0 / 54a29ec / 94de779 / f0a0332 / 58e96b0.)
- [ ] FX-ST2-53 — In Studio open Ice-Make Lance release and target pin, Frost Nova, Frost Ward, Glacial Surge, Whiteout. Verify native crystal group selection, tint, opacity, transforms, timing, solo/duplicate/delete, original inherited appearance, and world vs captured stage. Test Frost Ward continuous age across refresh packets, actual wearer-following geometry, release/pin positions and absence of extra geometry. Check original animated parallax facets and per-layer emission: 0 removes vein glow, 1 retains baseline, >1 boosts it. Verify shader link and tint in scene and HDR output; disabled GPU bloom fallback; picking excludes duplicate emission. (4510f37 / 1cea5ff / 734772b / 27103e9 / 2ddc289 / 0089f36 / 2bd0e5e / db7fbe7 / b311b38.)
- [ ] FX-ST2-54 — Edit normal and black Fireball flight separately: outer sphere, inner core, animated art and actual flame shader. Compare charged/awakened/accessory size variations, lifetime progression across repeated packets, early impacts, spell replay, solo, save and reimport. Verify original material branch, optional HDR flame extra glow (1=baseline), shader tint and source geometry picking. Preview path is representative, not a simulation of projectile collision. Charge/impact and vanilla particles are not newly bound. (4f0d171 / a6b7ea1 / 8e62bb5 / 05c5318 / 384bee4 / dd5f21e / 30ac8a1 / 28b9e78 / 58f9b92.)
- [ ] FX-ST2-55 — F9 Heavenly Restriction: Pressure Strike leading/trailing fronts, Burst Step alternate streak groups, Iron Stance single ground ring, Skybreak lower/upper waves. Confirm default neutral air appearance, original duration, no built-in glow/energy/particles, isolated groups and editable opacity/transforms/timing, stage picking, export/reimport and actual gameplay parity. (3138539 / 4653b95 / 425d72f / 2476eb1 / 957bc30 / 660c3fa.)

- [ ] FX-ST2-56 — F9 wind phases: Air Barrier forward inner/outer rings, awakened bright/secondary shell rings, Air Vortex target spiral ribbons/filaments, Mega Tornado bright/teal charge rings. Scrub and play, solo, duplicate, remove, edit opacity/transform/time and export/reimport. Confirm signed variant isolation across size changes, continuous looping for barrier and vortex, actual target/guard following, charge progress through cancel/release, original live world-clock rotation and untouched appearance. Check shared gust, step and funnel visuals stay unchanged. Preview target location is representative. (19a1018 / 781d72b / e4219f8 / df01dc0.)

- [ ] FX-ST2-57 — F9 Tornado, Tri Tornado, Mega Tornado travel and Atmospheric Collapse aftermath: edit original ribbon/filament layers; check scrubbed rotation, normalized live lifetime, size variations including awakened wind, multiple simultaneous funnels, independent saved profiles, unchanged original geometry and particles. Edit Air Walk foot ring versus Wind Step pursuit ring; Air Fist contact versus Air Barrier contact (bright/teal rings and animated artwork). Check no shared-origin leakage, solo/duplicate/remove, export/reimport, replay, matching protocol 100 multiplayer and legacy untagged appearance. (98a6490 / 8a56d86 / ea67e28 / 9bb719c / 42af846 / 82a0d3b / 2c421c6.)

- [ ] FX-ST2-58 — F9 Atmospheric Collapse contraction, burst and delayed echo; Tempest Sovereign secondary pressure wave; Soundwave Disruption pulse. Verify three independent native pressure bands and animated artwork, producer identity, actual normalized timing and radius, concurrent unrelated waves, untouched geometry, scrub/solo/duplicate/remove, save and export/reimport. Jet Stream standard/Tempest currents, separate trailing air ring and Updraft artwork: verify loop, sign, current rotation, original posed overlays and ability-specific edits. Test protocol 102 matching client/server, replay and GPU appearance. (67f060b / a398236 / eb23e1a / 2c908db / 5bbba9f / 994a224 / b9de6b9.)

- [ ] FX-ST2-59 — F9 Spatial Fold departure/arrival, Rift Anchor ground/upright seal, Spatial Shear upper/lower/cross-section, Rift Gate open parallax interior/rim/depth and independent arrival aperture. Confirm real native picking, masks, original shader/depth, unchanged untouched geometry, timeline scrub, solo, duplicate, delete, export/reimport. Check gate timeline through refreshes and stop, distinct fold/arrival saved profiles, existing teleport behavior, protocol 103, scene/HDR matching and emission multiplier 0/1/boost with bloom enabled. Preview positions representative. (21f885c / e94b471 / 549c087 / 0e9de6c / dfe1c72 / 05b2703 / d32bd08 / e116f3f.)

- [ ] FX-ST2-60 — F9 Wind native material: across all 19 affected phases isolate/remove/duplicate the material independently of procedural and art tracks; verify picking, transform, tint, opacity, scrubbed age and unmodified visual parity, old schema 8 migration and schema 9 deletion preservation. Air Fist Hand currents: two original layers on each main/off hand, slim/classic and handedness, first/third-person, native picking, independent pose-following transforms, looping preview, custom attached layers, visibility, roundtrip and simultaneous Divergent Fist/Jet Stream; verify original gameplay and nonemissive wind shader. (4c611ce / 6d45fd7 / 6c2643a / 136f297 / 8091c09 / a1eacef / dfd3c9d / 113f62a / 3ce864b.)

- [ ] FX-ST2-61 — F9 Jet Stream standard and Tempest limb phases: verify 2/3 native currents per actual arm and leg, scrubbed rotation, native geometry picking, exact gizmo placement, independent transforms/tint/opacity/time, solo/delete/duplicate/restore and export/reimport. Test authored fixed local custom limb layers, slim/classic, both handednesses, first-person arm and third-person all-limb rendering, ordinary/Tempest form switching and expiry, simultaneous Air Fist arm priority, unchanged world current and trail profiles. Verify original shader and untouched appearance; native wind remains non-HDR. (367b31a / d1a23d0 / d6e6e18 / d85bfee / fc36993 / 5411ce6 / dbe8ed9 / 81344d7 / d28632c.)


- [ ] ART-PHYSICAL-01 — Open Relics & Tools and Magic Materials; compare all seven celestial armor sets (28 icons) to vanilla armor at GUI scale, equip helmet/chest/legs/boots individually and together on classic/slim players, inspect transparency, trim, back/side and layering. Compare ten revised celestial material icons to ore deposits. World Blocks: inspect all twenty ore textures next to actual substrate in each dimension, including packed ice, calcite, end stone, Nether and deepslate; check lava ore next to basalt and blackstone (shared texture is intentional). Check Namek stone/turf and pale sand/sandstone at distance and adjacent seams. Confirm packaged replacements are present, no missing textures and no change to ability VFX, equipment behavior or existing saves. Source revision only; build and manual acceptance pending.

- [ ] FX-ST2-62 — F9 Player tab: capture original native Air Gust/Air Vortex/Tornado/Tri Tornado/Mega Tornado initial/Updraft and Rift Anchor/Gate cast clips; edit joints, scrub, preview Original versus Edited, export/reimport and replay actual local START casts. Verify 17/28 tick reference windows, no duplicate native VFX, optional custom avatar effects, no replay from lingering funnel/gate or arrival. Spatial Fold/Shear existing tracks: verify original pose and authored changes. Idle Air Fist and standard/Tempest Jet Stream motion: verify loop, empty clip fallback, actual active state, Divergent Fist precedence, cast priority and expiration. (74aadfa / 1e85f6c / 2e6b54a.)

- [ ] ART-PHYSICAL-02 — Reopened from screenshot feedback: compare 20 ore backgrounds directly with vanilla stone/deepslate/netherrack/packed ice/calcite/end stone; exact non-deposit pixels must match the host. Compare all 28 armor icons and 14 worn texture layers with vanilla iron silhouettes/alpha and material colors. Build with actual 26.2 client JAR or official download; inspect generated/packaged files and equipped armor. Lava retains a single netherrack host texture across its three replaceables. Source only; build and manual acceptance pending.
- [ ] MATRIX-RESPONSIVE-01 — Open Techniques at the reported 1599×900 and several GUI scales, resize window and toggle sidebar. Verify wider list/inspector, more visible rows, no page counter or school text overlap, correct scrolling, filter/tab selection, favorites, drag/drop including dodge, alternate mode, slots and form preview hitboxes. Other Matrix pages retain fixed content layouts.
- [ ] FX-SPATIAL-ICE-01 — Inspect Spatial Fold/Gate/Anchor/Shear and Ice Lance/Pin/Surge/Ward/Nova/Whiteout from front/side and at distance, including bloom on/off and editor native passes. Verify coherent aperture/strip and crystal UVs, dark spatial interior, selective emission, stable ice facets and tint; shader compilation and actual visual acceptance pending.

- [ ] FX-ST2-63 — F9 Steam Split rotating streams, Pressure Release contraction/expansion, Oceanic Collapse ordinary/liquid/vapor gather/compress/release, liquid aftermath and shared cloud. Verify actual material/animated art picking, native isolate/delete/duplicate/restore, tint, transforms, opacity, scrub, export/reimport, normalized live timing under changed WaterBalance config, ordinary/awakened state identity, zero-scale terminal packets, unrelated steam visuals untouched, and original particles unaffected. Check original water/steam material geometry, frame rate and protocol 105 matching builds. No independent per-stream or per-particle binding claimed. (da91a63 / 264e46d / a6ce2e6 / d215e07 / 68bbe06 / ac84ba8 / 813f619 / 8a608bc.)

- [ ] MATRIX-RESPONSIVE-02 — Verify enlarged Overview, Passives, Loadouts, Titles, Archive, History, Accessories, Relics, Rewards, Codex, Transmutation, Quests, Origin, Settings, HUD and VFX settings, plus available vow/style/animation inspector pages. Techniques retains responsive layout. Compare GUI scales 2/3/4 and window resizing; verify sidebar, focus, typing, sliders, inventory dragging, tooltips, codex zoom/pan and player preview. Source-only; build and manual acceptance pending.

- [ ] FX-ST2-64 — Open Liquid and Vapor aftermath clouds separately in F9. Confirm an old shared cloud project is inherited by Vapor before a dedicated save; edit/save Vapor and verify Liquid is unaffected, export/reimport, scrub both radii, and verify actual gameplay cloud geometry and final zero-radius packets. Matching protocol 106 builds required. Source only until CI/runtime checks.

- [ ] MATRIX-RESPONSIVE-03 — Compile regression from user local build: FireFormPreviewScreen and KaguneSelectionScreen migrated to the final Matrix background hook. Verify both subpages open from Techniques, scale as fixed-layout pages, retain model/selection controls and return to the previous page. Build and runtime acceptance pending.

- [ ] FX-ST2-65 — Open all four Steam Split tracks in F9, verify primary/opposite and awakened cross directions at identical scrub time; independently recolor, hide, duplicate, export/reimport and save each stream; verify unedited tracks inherit prior primary settings until explicitly saved. Compare ordinary and awakened casts to original material geometry and rotation at altered configured duration; confirm no cross streams in ordinary form. Matching protocol 107 client/server required. No vanilla particle authoring added.

- [ ] SANDEVISTAN-01 — Confirm half-health crossing starts 200 ticks of local quarter-rate simulation, then 500 ticks of cooldown (700 ticks from activation; persistent through relog/death). Test healing and recrossing, two active wearers, dimension change and unequip. The old ten-minute cooldown key is superseded. Confirm one provisional layered electronic cue per activation (both supplied MP4 audio tracks were silent; exact sound not integrated). Compare third-person animated pose echoes with second reference: dense closely spaced solid-looking blue silhouettes shading toward cyan, pose changes even in place, no bridging teleports, bounded lifetime and no stationary buildup. First-person echoes remain approximated. Verify green grade retains blue/cyan accents, back implant and recipe. Verify compile, GPU appearance, networking and frame rate in game. (5f97a0e / 7cfb1c7 / 8162673 / b4b13b9.)

- [ ] FX-ST2-66 — Open Rising Impact, Air Cannon and Counter Stance in F9; compare original air geometry, isolate each of the two actual masked groups, change opacity/transforms, export/reimport, capture and edit each START pose, and compare actual gameplay playback. Verify no built-in HDR, elemental aura or particle emission. Confirm prior Steam Split regression after updated five-stage covenant tests. Runtime acceptance pending.

- [ ] MATRIX-ORIGIN-HIDE-01 — Before selection, Origin sidebar and first-open prompt remain available. After server confirmation, Techniques opens and Origin disappears. Verify existing chosen players, reopen/relog/respawn, rejection, and Quests > Origin quests remains available without reselection. Source only; build and runtime pending.

- [ ] MATRIX-PREVIEW-01 — Screenshot follow-up: Overview entity preview now submits scaled PiP bounds, model size and mouse coordinates with the outer 2D scale temporarily canceled; opaque preview backdrop prevents third-person world player showing through. Confirm centered, appropriately sized player and cursor tracking at all GUI scales, resized windows and sidebar states; verify Accessories model and Fire awakening preview use the same helper without double scaling. Source only; compilation and rendered acceptance pending.

- [ ] FX-ST2-67 — F9 Waterlung trail, Tidal Wave three forms, Water Walking draw and liquid/vapor rings, Water Pillar side currents and cloud. Compare original water/steam GLSL geometry, independent phase editing and native material picking; test delete/restore/tint/opacity/export and altered path lifetime and projectile travel durations. Untagged shared water visuals and original particles should remain unchanged. Matching protocol 110 builds required.

- [ ] MATRIX-SHARED-FRAME-01 — Video follow-up: all Matrix pages share the exact Techniques viewport, panel bounds and sidebar bounds, with no per-page zoom. Verify navigation does not shift panel or text scale at each GUI scale, both sidebar states, resize, and narrow windows. Overview, Quests and Origin content reflow to frame; other existing fixed-coordinate bodies are centered inside it to preserve hitboxes and inventory/codex interactions. Verify player preview alignment, all controls, first-open origin and hidden chosen Origin sidebar. Source implemented; build and runtime pending.

- [ ] FX-ST2-68 — F9 Black-flame charge and ordinary/black Fireball impact. Check hand focus, actual windup, shader/art/rays/ring isolation and export/reimport, zero/default/boost emission, unrelated BLACK_BURN and ELEMENTAL_BURST producers, original particles, matching protocol 112. GPU acceptance pending.

- [ ] EARLY-SLOTS-01 — Fresh survival player: select Origin to unlock ability slot 1; learn one ability from each of B/A/S/SS in any order, unlocking one next slot per distinct tier (SSS counts as SS; repeats, D/C and passives do not count). S first must grant slot 2 only; B afterward grants slot 3. Inspect locked labels, drag, keybind, preset, loadout and packet enforcement. Check permanent distinct tier history through death, relog and technique removal; migrate legacy highest tier as one proven milestone plus actual currently learned tiers (previous skipped capacity may be reduced, saved bindings retained); Heavenly Restriction counts as alternative first-slot path. Obtain iron ingot, visit Nether, End, Hueco Mundo: unlock corresponding independent accessory slot permanently. Verify vanilla slot insertion, Matrix equip/quick-equip, duplicate accessories, worn appearance and stat/unique-effect exclusion. Existing stored items/bindings are not deleted; locked worn items remain removable. Existing known techniques and recorded Hueco Mundo archive are recovered; older iron/Nether/End milestones not present in the new record may require repeating. No new technique acquisition restrictions or storage capacity limits. CI and game verification pending. (0f3aa2c / a27a380 / ea278a5 / 0305ec6 / 46da2d1 / e095b05 / ab9ceca / 71a976c.)

- [ ] FX-ST2-69 — F9 all ten Earth/Lava overlay tracks; isolate rays/ring or molten orb/drips, edit artwork and actual flame material, compare original geometry and export/import. Test unrelated shared effects, untouched rock bundle entities/temporary terrain/particles, and matching protocol 113. GPU acceptance pending.

- [ ] FRAGMENT-COVERAGE-01 — All active non-class, non-relic techniques have stable per-technique fragment item registrations. Verify ordinary recipes/loot, and mastery-earned Fire, Water/Steam, Earth, Wind, Lightning, Blood, Quincy, Limitless, Ice and Spatial fragments: automatic unlock at threshold without claim or consumption (supersedes the previous mastery reward flow), duplicate use rejected, no early acquisition by crafting or trading, persistence on relog/death, legacy learned techniques retained. Explicit origin, wish, unique relic/fruit, physical restriction, trial and other special progression grants remain independent. Verify retired/vaulted entries hidden, all new item models and no missing-texture icons. Test developer unlock-all and preexisting saves. Source only; build/runtime pending.

- [ ] FX-ST2-70 — F9 Super Nova normal/black charge, flight, impact and awakened front; isolate original sphere/art and impact subparts, adjust flame material and export/import; verify no lingering charge on release. Capture and edit Fireball charge/release and Nova release, compare live cast animation and variable hold time, preserve original particles. Matching protocol 115. GPU acceptance pending.

- [ ] FX-ST2-71 — F9 Fireball > Charge animation & ordinary particles. Edit and isolate flame/dust density, spread, dust tint/size, transform and timeline; verify original counts on reset and actual ordinary charge output in local world, unchanged black charge and dedicated server vanilla output. Verify schema 9 migration, schema 10 delete/restore/export, preview approximation and matching protocol 117. Runtime acceptance pending.

- [ ] FRAGMENT-PRESET-01 — Compare equipped Matrix and HUD slot icons (all HUD styles), dodge assignment, and active/saved loadout preview with actual inventory fragment models. Inspect Ice, Spatial, restriction, Origin and Fullbring newly packaged crystal sprites; verify each glyph remains distinct, no missing models, alternate and empty slots, and no changes to bindings or acquisition. Build and runtime visual acceptance pending.

- [ ] FX-ST2-72 — F9 Fireball flight/ordinary impact/black impact: isolate original trail flame/dust, impact ring and lava/soul flame; verify original counts and native ring radius, independent delete/duplicate/tint/size/spread, impact emission at timeline zero, preview approximation, shader separation, migration and unchanged black flight/dedicated server fallback. Protocol 118. Runtime pending.

- [ ] MASTERY-AUTO-01 — Verify all 34 mastery routes unlock in the Matrix directly when their original thresholds are satisfied; no reward transaction, no item use and no new inventory step. Test Fire Palm at Fireball 15, Ice and Spatial chains, Red/Purple, passive milestones, slot tier updates, no premature unlocks, existing learned techniques, pending legacy earned markers with missing/claimed/unclaimed items, relog/death, and restricted players. Legacy fragment stacks remain intact but cannot bypass mastery. Check Codex instructions and unchanged preset/HUD icons. Catalog rows updated; three previously missing Spatial rows added; Excel export and runtime acceptance pending.

- [ ] FX-ST2-73 — Steam Veil ordinary/liquid/vapor native cloud projects and seven Oceanic Collapse water drop layers. Verify actual moving/fixed cloud anchor, original configured cadence/radius/count and spread, rotating eight-site drops, independently hidden/duplicated layers and schema 11 migration, vapor exclusion, dedicated fallback, and approximate editor previews. Protocol 119. Runtime acceptance pending.

- [ ] FX-ST2-74 — Tidal Wave three crest variants, Oceanic Path draw splash/expiry drips, Water Pillar primary spray and falling water; compare original cadence/count/positions/spread, independent native edits and deletion, schema 12 migration, dedicated fallback, approximate preview anchor, and matching protocol 120. GPU/runtime acceptance pending.

- [ ] SPEEDSTER-01 — Survive an unowned vanilla lightning-bolt hit, verify Speed Barrage and actual mastery branches (Speed Dodge/Throw M2; Vortex M3/M2; Flash Time and Tornado prerequisites; Infinite Mass Punch and God of Speed). Check dedicated dodge swept contact once per target, no wall crossing, timed barrage, projectile collision, Vortex deflection, circle movement and simulated world circuits without chunk loading. Verify regional Flash Time five seconds, single shared Time Slow clock across presets/relog, recovery reduction and no stacked slowdown. God of Speed 17/18 mobility-only points, exclusivity, timed recovery. Cycle nine colors in Speed Barrage alternate-cast controls; test all eight skills, arc phase identity, particles, pose echoes and relog/death persistence. F9 thirteen native arc phases and eight native pose tracks: isolate, edit, scrub, export/reimport; verify actual emission and camera-angle appearance. Test protocol 121 multiplayer, shader, performance, and existing Sandevistan interaction. First-person echoes approximated; fragment icons share existing Lightning Bolt model pending distinct art. (cf33c5c / 9757102 / 4539a28 / b06a4df / 0480c68 / 0f4ced9 / 11dcd20 / 72b58de / 0b221e8 / 7000955.)


### Heian Shrine incantation rework — 0.75.57
- [ ] HEIAN-INC-01: Enter Heian normally, sneak + recast form to prepare two incantations. Confirm 12-second expiry, 30-second preparation recovery, no refresh while charges remain, normal recast dismisses form, no new HUD or Hollow Wicker Basket. Creative no-cooldowns bypasses recovery only.
- [ ] HEIAN-INC-02: Use Dismantle, Fuga and Shrine in different orders; exactly one charge per valid slash release, furnace release or domain formation. Fuga and Shrine preserve release/formation variant after form expiry. Check ordinary Shrine is unchanged and PvP caps remain enforced. Cancelled formation spends its prepared charge; cancelled Fuga before release does not.
- [ ] HEIAN-INC-03: Test logout, death, dimension transfer, unequip and form expiry. Charges and recovery must not leak across separate incarnations. No extra skill ID or acquisition bypass. Source only; build/manual pending.


### Heian four-arm and Shrine Authority — 0.75.58
- [ ] HEIAN-ARMS-01: With both hands empty, land four native M1s; first three use light reaction, fourth heavy, sneak launcher and air route retained. Check ordinary three-hit chain, weapon attacks, reaction escape and Better Combat on/off. Verify lower-arm motion for each contact in third person and remote observer; no duplicate damage, no HUD.
- [ ] HEIAN-ARMS-02: Hold ordinary guard and cast Dismantle or charge Fuga, and sneak + form binding to prepare incantations. Guard remains directional and existing damage reductions apply; unrelated techniques and dodge stay gated. Check Fuga still anchors, stun interruption, end of form and normal guard pose recovery. No simultaneous guarded melee enabled.
- [ ] HEIAN-AUTH-01: Cast Shrine normally in Heian for Expansion; sneak + cast for Concentration, half Expansion radius and twice pulse rate subject to 5-tick floor. Verify shared cooldown, PvP aggregate cap, ordinary Shrine unchanged, domain expiry and floor/boundary restoration. Existing procedural Shrine geometry scales with radius; independent configuration artwork pending.


### Shrine Authority completion — 0.75.59
- [ ] HEIAN-AUTH-02: Heian Shift+A+Shrine Open: walk, fly, teleport across boundary; entrants gain and leavers lose pulse eligibility, no arena floor or terrain conversion; no persistent shell/floor, shrine model remains. Test ordinary closed Shrine/Infinite Void unchanged, expiry and logout clear visuals. Check reentry does not refresh PvP budget.
- [ ] HEIAN-AUTH-03: Shift+D+Shrine Sealed: ordinary-radius Supreme closed field, duration 1.5x, existing absolute containment; normal cooldown and per-target cap. Shift+S+Shrine Furnace: Expansion radius, 75% Supreme pulse raw damage, six distinct successful pulse ticks (not six victims) grant one 25% raw Fuga bonus at release. No fuel on miss/cancel or extra uses; expiry discards unused fuel. Confirm no separate HUD. Both forms preserve shared cooldowns and existing caps.


### Heian linked Shrine arsenal — 0.75.60
- [ ] HEIAN-CHAIN-01: In Heian, land Cleave then Dismantle on one mob; next Dismantle without fresh Cleave loses alternating bonus. Reverse order for Cleave PvE bonus; ordinary form and flat PvP Cleave unchanged. Check surface Cleave, misses, protected targets, different targets and caster isolation.
- [ ] HEIAN-CHAIN-02: Land both cuts then Fuga within 15 seconds; only marked targets receive raw bonus. Successful Supreme Shrine pulse primes Dismantle or Fuga for five seconds. Test combined bonuses and reservation on launch, missed projectile, form expiration after release, dimension transfer and logout; no duplicate damage, cap bypass or unbounded marks. Check existing Furnace Authority and Incantations stack through existing power path.


### Heian Spatial Severance, RCT and mobility — 0.75.61
- [ ] HEIAN-SEVER-01: Prepare a Supreme Incantation, hold sneak+forward and cast Dismantle. Crossed horizontal/vertical planes, one hit per target including intersection, one chant spent, same cooldown and PvP cap; protected boundaries remain. Without chant, variant rejects with message and does not spend recovery. Ordinary Heian horizontal/vertical and base Dismantle unchanged. Check terrain restoration and visual alignment with both planes.
- [ ] HEIAN-RCT-01: Heian self RCT heals four pulses at 0/12/24/36 ticks (5 raw each); tap one pulse, existing food/blood per pulse, damage interrupts, release/full health/form expiry terminate and recover. Guard-compatible; normal self and ally RCT unchanged; no automatic healing.
- [ ] HEIAN-MOVE-01: Bind Cursed Reinforcement Step to dodge; Heian ground range 5, jump+dodge or aerial directional boost incl jump/sneak vertical controls. Verify collision, curtain/domain boundaries, cooldown and shared dodge mechanics, no persistent flight or speed modifier, ordinary form unchanged. Check animation and aura scale in both perspectives.


### Heian independent hands and focused incantations — 0.75.62
- [ ] HEIAN-HANDS-01: Heian unarmed M1 while ordinary guard held; native cadence and four-hit route, no duplicate damage. Verify guard remains directional; badge guard and weapons retain original restrictions. Hold guard through Fuga windup/self RCT, refresh beyond 12 ticks, test native M1 routing and lower-arm animation, ordinary relic/dodge exclusivity, stuns and form exit. Better Combat on/off; client guard/pose composition requires manual verification.
- [ ] HEIAN-CHANT-04: Shift+left/right/back+form selects Dismantle/Fuga/Shrine focus; one 1.60x raw activation, matching spell only, ordinary two-charge mode unchanged. Nonmatching casts do not consume focus; Spatial Severance requires matching or universal charge. Verify cooldown, expiration, snapshots, transfer and damage caps.


### Heian visual pass — 0.75.63
- [ ] HEIAN-VIS-01: Incarnate from side, overhead and ground views. Check converging ink slashes, sculpted crimson columns, final crown, original 160-tick timing and transition to six-lobe aura. Verify near/far culling, first-person view clearance, interruption and multiplayer cleanup; bloom on/off and shader compatibility.
- [ ] HEIAN-VIS-02: Inspect face, chest and back in normal/slim skins, moving, guarding and casting. Ink remains dark with narrow animated crimson currents; abdominal marking integrated. Verify attachment, sleeve/clothing depth, emissive extraction and no clipping/bleed on nearby blocks. Check World Cutting Slash from grazing angle and crossed Severance alignment. Manual acceptance pending.


### Heian technique visuals — 0.75.64
- [ ] HEIAN-VIS-03: Compare all five Supreme Shrine configurations side by side, including active refresh, formation/cancel/expiry, multiple simultaneous domains, ordinary Shrine and Infinite Void. Expansion outward crown, Concentration inward rotating teeth, Sealed spherical ribs, Furnace flame vents, Open interrupted perimeter only. Verify closed barrier/floor and model still render, Open has no enclosed shell/floor or interior silhouettes, visual lifetime and bloom on/off. Check large radii and overhead views.
- [ ] HEIAN-VIS-04: Compare Cataclysmic Cleave contact and surface web, Divine Furnace charge/flight/impact and black variant. Verify progressive cross-cut bevels, compact charge, sculpted impact crown, stable attachments, original timing/area, performance and no duplicate scene/overdraw artifacts. Manual acceptance pending.


### Heian visual and Studio continuation — 0.75.65
- [ ] HEIAN-VIS-05: Observe lower-arm elbows in entry, hand signs, successive M1s, guard/cast overlap; check slim/normal sleeves, no stretched upper/forearm segments, and first-person transitions. Check Spiderweb radial propagation and beveled edge alignment to terrain; inspect Furnace projectile exhaust from front/side/rear, black and normal flame colors.
- [ ] HEIAN-STUDIO-01: In F9 select Heian incarnation/mantle, Cleave contact/web, Dismantle vertical/horizontal. Confirm actual native preview, layer selection, geometry and shader edits, save/reset/original comparison, scrubbing and existing Fuga phases. Confirm default aura/rise bloom extracts with no authored multiplier. Extra-arm rig and complete Shrine phase layers are not yet migrated.


### Heian Shrine Studio — 0.75.66
- [ ] HEIAN-STUDIO-02: In F9 select each of five Shrine Authority active phases. Confirm production model, shell, floor, cuts and energy layers select/edit/hide/reset independently; Open has only model, cuts and energy. Confirm saved settings do not alter radius/gameplay; test actual native render, model reflection, cutout opacity limits, original comparison, picking and bloom. Formation/dissipation remain legacy; 120-tick sample is a cosmetic loop, not gameplay duration.
- [ ] HEIAN-REG-01: Rescue a non-owner standing within Open Shrine; domain persists and remains enterable/exitable. Rescue owner or captured player of a closed domain retains prior behavior. Verify ordinary Shrine and Infinite Void remain unchanged.


### Heian Shrine lifecycle regression — 0.75.67
- [ ] HEIAN-STUDIO-03: F9 Shrine formation (closed/open) and closed dissipation; scrub and edit existing shell/model/floor/cut layers as applicable. Open formation has no shell or tilted enclosure arcs, still raises the Shrine model, cancels immediately on interruption and ends immediately as before. Configured formation/dissipation durations map to normalized authored time. Verify closed Supreme interior detection, original ordinary Shrine/Infinite Void, and all five active modes after transitioning.


### Dragon stance animation alignment and Heian CI repair — 0.75.68
- [ ] DRAGON-SWEEP-01: In Multi Sword, M1 all six blades sweep in unison, with separate roots and fan offsets; left/reverse/heavy phases, first and third person, left/right handed, misses, repeated attacks and guard release. Individual Blade Dominion projectiles and targeted convergence remain unchanged. Check clipping on recovery.
- [ ] DRAGON-SWEEP-02: Sword Form attached arm blade follows the same alternating sweep clock; compare Claw, left/right-handed, native combo reset, special thrust and four-phase barrage. Verify unchanged reach/damage/cooldown, no double motion cue on basic sword M1. Check transitions and first-person arm attachment.
- [ ] HEIAN-REG-02: Native pass regression distinguishes all eight Shrine phases using full frame stage + offset, not shared radius alone. Run veilFxTest and confirm ordinary Shrine unbound.


### Heian cut sublayers — 0.75.69
- [ ] HEIAN-STUDIO-04: Select Cleave contact/web and vertical/horizontal slash; independently select, tint, transform and hide body/edge/bevel. Verify default render unchanged, legacy aggregate project still renders, split migration preserves authored channels, no duplicate geometry and correct pick target. Compare actual cast and Studio. Run headless suite without registry initialization.


### Heian aura and Furnace spatial layer split — 0.75.70
- [ ] HEIAN-STUDIO-05: Edit incarnation gather/column/pressure, mantle primary/side/scraps, normal and black Furnace charge/travel/impact spatial sublayers. Compare default render, individual picking, transforms, hiding, legacy aggregate migration and separate shader layer. Verify default bloom and that ordinary cursed aura/ordinary Fuga are unchanged. Shader geometry remains aggregate and can be hidden separately.


### Heian additional-arm editor — 0.75.71
- [ ] HEIAN-RIG-01: F9 Heian incarnation/mantle and both Furnace charge phases -> Player -> Additional arms. Capture original reference, key each lower shoulder and elbow separately; scrub, save/reload, mirror, original/reset, direct handles and whole-rig capture. Shoulder carries elbow/hand; elbow rotates forearm; translations use model units. Verify stable skin, limb lengths for rotation-only edits, no early incarnation reveal, no edits on other players or unrelated phases, and Kagune six-joint editor unaffected. Verify live mantle and Furnace playback in single-player and no change to guard or damage.
- [ ] HEIAN-REG-03: Run veilFxTest; check Shrine default shader IDs and schema 7 restoration, modern deletion preserved, all native phases and additional-joint serialization. CI and manual acceptance pending.


### Heian formation arm tracks and CI correction — 0.75.72
- [ ] HEIAN-RIG-02: F9 closed/open Shrine formation -> Additional arms. Confirm owner-specific hand sign tracks apply only to the matching mode, normalize across configured formation times, and stop on cancellation/release. Test concurrent nearby Shrine casters. Native gathering strands retain prior short visibility; no extra world HUD. Scrub repeated frames for deterministic arm pose; unrelated guard/action states must not affect preview. Test dense ten-joint save/reload, ordinary six-joint limits, original comparison and untouched arm parity.

### Hollow overhaul foundation (0.75.73)

- [ ] HOL-73-01 — With a fresh survival character, earn Bala M3 and Hierro M2 and learn Pesquisa. Confirm the Hollowfication scroll accepts these prerequisites without Flash Step. Follow the Soul Reaper track separately. Retest an existing character's unlocks, mastery and discipline stages after upgrading.
- [ ] HOL-73-02 — In disposable Creative, run `/veil unlockall` and bind Hollowfication, Incomplete Vasto Lorde and Hollow Awakening Rehearsal in the Veil Matrix. Use `/veil mastery set hollowfication 1` and `5` between mask casts. Check the free hand, assembly, eye glow, pressure mantle and removal. Test mask plus Shikai or Bankai. Check the Incomplete skull, intact horn and stump at M1 and M5, and confirm exposed skin. This supersedes the old completed-head expectations in HOL-42/45.
- [ ] HOL-73-03 — Watch both Vasto awakenings in third person. Place a hostile mob and an allied or passive entity near the Rehearsal. Try moving, jumping, casting and looking during autonomous control. Verify target selection, pursuit around obstacles, sword or bare-hand combos, forward horn Cero, restoration on Rehearsal recast, dimension travel and expiry, and tracking from a second client. Repeat with eligible normal Rebirth in Hueco Mundo.
- [ ] HOL-73-04 — Equip Bala, Cero, Gran Rey Cero, Cero Doble, Point Blank Cero, Sonido, Hierro, Pesquisa, Garganta and Caja Negación. Compare ordinary, masked and available Vasto casts. Check the paired charge hands, hit and guard cues, private detection, portal opening and return, Caja expiry and editable matching phases in F9. Confirm releases and cancellation clear their charges.

- [ ] HOL-73-05 — CI compiled at 06d78d8; manual pending: compare Pesquisa at multiple mastery ranks and all available forms; check that the expanding boundary matches the resolved range, remains private and does not obscure targets. Cast Hierro in Incomplete and Rebirth; inspect beveled plating, formation/contact Studio phases, guard consumption, and form expiry or equipment change immediately before incoming damage. Persistent armor Studio authoring remains open.

- [ ] HOL-73-06 — CI compiled at 06d78d8; manual pending: cast Bala normally and in each Vasto form. Verify one vs three sequential shots, one cooldown and one qualifying mastery award, same cast PvP budget, independent projectile visuals and F9 flight phases. Change form or dimension between releases and check that pending shots do not spawn afterward; verify unrelated discs still work.

- [ ] HOL-73-07 — CI compiled at 06d78d8; manual pending: inspect transformed Bala muzzle and contact, Cero contact, Gran contact and Point Blank contact in world and F9. Confirm the effect stays at the resolved impact rather than moving with the player, survives ordinary visual latency with the original cast profile, and has visible separate ink and flow layers. Compare normal visuals and check that the transformed Bala projectile is not nearly invisible.

- [ ] HOL-73-08 — CI compiled at 06d78d8; manual pending: compare normal Gran Rey blue charge/beam with Incomplete and Rebirth crimson variants. Check hand attachment in both camera perspectives, spiral dimensions and endpoint, cast cancellation, retained health cost and independent F9 charge/release layers. Inspect dark ink and depth core against Divergent Fist; verify emissive/bloom behavior rather than assuming it.

- [ ] HOL-73-09 — CI compiled at 06d78d8; manual pending: compare ordinary two-shot Doble with transformed charge + full rotation. Inspect both hand origins, distinct colors, continuous rotation, wall occlusion, one shared hit set and cleanup after interrupt/form exit. Check eight F9 phases and resolved beam width, shader appearance and emissivity.

- [ ] HOL-73-10 — CI compiled at 06d78d8; manual pending: compare Cero and Point Blank in normal and transformed forms; check charge/release alignment, short beam endpoint and target-contact anchor, dark shell versus emissive core and rings, no old blue/artwork overlay, F9 layer visibility, interrupted cast cleanup, and autonomous Rebirth horn Cero against hostile mobs. No cinematic changes.

- [ ] HOL-73-11 — CI compiled at 06d78d8; manual pending: inspect Hierro plate/edge selection and visibility on moving torso and arms in each form and verify expiration/cancellation. Inspect actual temporary Garganta open, stable and closing stages in F9 and world, including saved visual overrides, travel/return, chunk reload, no generic gate overlay and correct original dimensions. Verify all six native layer graphs and existing ordinary gate behavior.

- [ ] HOL-73-12 — Compare transformed Bala/Gran/Doble under bloom on/off and ordinary baseline. Confirm only bright core/trail contributes to native emission, dark shell remains dark, disabling authored layer removes its emission, and pending Bala shots stop if cast eligibility or mask changes. Latest source pending CI.

- [ ] HOL-73-13 — In F9 author a conspicuously different pose for each Doble hand phase and Point Blank release; confirm saved main-hand pose plays consistently through simultaneous Doble visuals (secondary VFX stay independent), normalized sweep progress stays in sync, Point Blank ordinary and transformed clips appear under Point Blank Cero, and original empty clips preserve normal motion. Check left-handed player and shortened charge. Source pending CI.

- [ ] HOL-73-14 — Creative `/veil unlockall` and bind True Vasto Lorde. Inspect controlled convergence, forward horns, no autonomous Rebirth input or camera, other-form exclusion, cooldown/expiry/unequip/death/logout/dimension cleanup, hostile pressure, remote appearance and F9 aura layers. Survival wish remains gated. Source pending CI.

- [ ] HOL-73-15 — In True Vasto preview compare six-shot Bala with three-shot Rebirth and ordinary one-shot; check shared budget and interruption, private scan range and 20-tick pulse, Phantom Sonido collision/arrival, enhanced guard and separate Studio phases. Only eligible nearby hostile-mob projectiles should be disrupted, max two per four ticks with 40-tick per-projectile repeat lock; no player projectiles. Source awaiting CI.

- [ ] HOL-73-16 — Cero Oscuras: verify distinct dark nucleus, selectively emissive crimson boundary, converging charge, actual resolved endpoints, alternate shared hits, interruption, independent charge/release/impact editing, and unchanged ordinary/Incomplete/Rebirth Cero. Source awaiting CI.

- [ ] HOL-73-17 — Verify Supreme Gran Rey charge alignment, converging collars, cone silhouette and contact; verify both Supreme Doble hand charges and sweep clips independently and shared damage budget. Confirm Rebirth phases stay distinct and unchanged. Source awaiting CI.

- [ ] HOL-73-16 — In True Vasto preview compare Supreme Point Blank release/contact and ordinary fallback. Confirm accepted perfect guard against same valid target accelerates charge (16 vs 32 ticks), expired/wrong target does not, cooldown remains unchanged, form expiry cancels preview move. Absolute Hierro shows five attached beveled plates and selectively emissive edge strips, separate F9 graph and no stale plate. Source awaiting CI.

- [ ] HOL-73-17 — Supreme Caja closes six sides around eligible targets, displays separate editable seal and return effects, retains normal travel and return restrictions, cancels pending seal on form exit, and preserves saved return visual identity after reload. Verify ordinary capture has unchanged appearance. Source awaiting CI.

- [ ] HOL-73-18 — Compare ordinary Garganta with Spatial Rupture open/stable/close, including an observer who joins mid-lifetime, unload/reload, form expiry, Namek pod and old saves. Test original blocked combat travel, placement permissions, dimension checks, expiry and return location; isolate depth, folded material and luminous edge in F9; verify bloom and no stale gates. Source awaiting CI.

- [ ] HOL-73-19 — Supreme Negacion only reacts in active controlled True Vasto; valid incoming hostile-mob shots, no friendly/player/ownerless shots, no ownership transfer, per-projectile recovery, no more than two per scan or four per rolling second, cleanup on exit. F9 isolate membrane and crimson edge; check emission, old Negacion remains retired and normal Caja retains original material. Source awaiting CI.

- [ ] HOL-73-20 — Exercise all eight Hollow Instinct transitions, same-target continuation, missed/blocked actions, canceled Doble, expired windows, same-tick sweep dedupe, aerial step, form exit/transfer, charge and Bala interval, no extra hit/cooldown budget, existing perfect guard counter. Inspect all eight new pressure phases in F9 and verify independent ink/edge bloom. Source awaiting CI; animation blending and gameplay tuning not accepted.

- [ ] HOL-73-21 — Inspect controlled True Vasto on default/slim rigs, first-person arm plates, skull eye clearance, forward horn direction, mane and armor clipping through all stances and sword animations. Compare Incomplete/Rebirth against previous visuals; verify idle pressure starts/stops on movement, confirmed step/cast/contact and controlled emergence in F9, independent ink and emissive layers, no terrain changes, existing suppression/Negacion budgets. Source awaiting CI and in-game verification.

- [ ] HOL-73-22 — True Vasto 100-tick controlled cinematic: native compression, body reveal 38–82, skull/horns 58–96, expansion at 100, 22-tick settle, interruption/new cast precedence, first/third person, late tracking, entry cancellation, Studio scrubbing convergence/emergence and native pose edits, camera motion disabled setting, compare earlier Incomplete/Rebirth tracks. Source pending build and visual acceptance.

- [ ] HOL-73-23 — Cast Garganta during active True Vasto on flat ground in each of four facings. Verify F3 targeted block reports `temporary=true,supreme=true`; only the vertical crimson Spatial Rupture aperture appears, no horizontal ordinary baked model, including opening/closing and late chunk tracking. Compare normal cast outside form and permanent return gates. Confirm right-click travel and 200-tick expiration unchanged.

- [ ] HOL-73-24 — inspect all three skulls from front/side/rear/top, broken exposed skin, horn stripes at all angles, absence of mane on Rebirth and True Vasto. Check Supreme brow/collar, arm cuffs, ankle and cloak during sprint/flight/casts and first person; pressure should be vertically flowing and translucent, not rigid spikes. Compare Studio aura scrub and legacy bloom. No visual acceptance until rendered.

- [ ] HOL-73-25 — Gran Rey grounded ordinary/Incomplete/Rebirth/True Vasto: front foot planted, raised knee, rear shin folded backward, no splits, smooth entry/release and mirrored main hand, consistent palm charge origin, Studio scrub, cancel and airborne fallback, skin and outer pants (classic/slim), Vasto cloak/ankle intersections, vanilla armor compatibility. True Vasto aura currents descend while Rebirth rises. Source assertions pending CI.

- [ ] ANIM-2026-12-14 — Complete [Kagune, Ki and Shrine animation playtest checklist](ANIMATION_PLAYTEST_2026-12-14.md). Includes prior Hollow regression and build gate.

- [ ] DJINN-AMON-01–12 — [Metal Vessel and Amon rehearsal](DJINN_AMON.md): binding, escrow recovery, both corrected sword stances, relic storage, heat states, independent mastery, six Matrix technique fragments and keybinds, PvP/ward/cooldown lifecycle and preliminary visual inspection. Source asset/ordinal checks passed; full build/runtime unverified. Production transformation forms, VFX and survival acquisition remain outstanding.

- [ ] DJINN-AMON-14 — At heat 100, cast Thermal Absorption near loaded fire/lava: accepted, visual and ordinary cooldown apply, heat stays at 100. Without a compatible source, reject and do not consume recovery. Check all equipped stages; verify passive decay unchanged. Source-only; compile and runtime pending.

- [ ] DJINN-AMON-15 — Spawn /veil gate amon as operator in Creative, switch Survival, enter while holding named enchanted eligible weapon; confirm exact item components, owned Amon binding only after transfer, reject empty/foreign/relic/ineligible items, exit and relog. Expired unused Amon gate must not breach; no normal gate reward; unrelated gates unchanged.
- [ ] DJINN-AMON-16 — Confirm native landed hostile melee with dormant vessel and both swords trains Equip rank, spell hits train only their own rank, misses/Creative/dummies excluded, no slot SS milestone until Full unlocked, legacy shared Djinn rank and old binding intact. Verify unlockall still perfects each technique.
- [ ] DJINN-AMON-17 — Hold absorption Matrix binding near fire/lava, release, lose focus, rebind, teleport or invalidate vessel; stop channel and no duplicate recovery, preserve cap, no valid source means no cooldown. Own flame, ward, vortex and Extreme release grant bounded heat only while equipped; restoring clears heat.
- [ ] DJINN-AMON-18 — Full Equip in Survival permits creative-style flight; Partial does not grant it. Dismiss, expire, die, change dimension, relog, enter incompatible form or change game mode; no flight leak or removal of pre-existing Creative flight. Source-only; compile and runtime pending.

- [ ] DJINN-AMON-19 — Thermal Saturation name in /veil djinn status and /veil djinn saturation set (legacy heat command still works). Land an eligible native blade hit (+2), Flame (+8), Berka (+5); test Fire D/C/B/A/S/SS committed casts (+4/6/8/12/18/25 by effective tier) with/without equipped Amon. Compare environmental sample timing, confirm no double credit/overcap, Fire Heat independence, no credit in dormant vessel or with foreign/unowned proxy. Pure threshold assertions for 49/50/100 added; sustained Dherrsaiqa and warrior drain not yet implemented. Source only; build/manual pending.
