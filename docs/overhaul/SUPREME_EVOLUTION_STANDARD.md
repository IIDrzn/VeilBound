# Supreme Evolution production standard — binding user amendment (2026-12-07)

Supreme Evolutions must feel like a separate tier beyond ordinary awakenings. Heian Era Sukuna is the first test case; in-game user acceptance is required before treating the visuals as the benchmark.

## Gameplay and progression
- Forms category and existing Veil Matrix technique bindings; no dedicated Supreme key. Each has its own eligible-only Super Shenron wish, permanent unlock, temporary form, long persistent cooldown, one Supreme active at a time. Unlock All is the developer test path.
- Existing techniques evolve on the same binding and mastery. Every added technique has a playable base counterpart and a distinctly transformed version. Preserve IDs, progression and server authority. No universal energy.

## Visual and animation production floor
- Transformations must be staged cinematic events: pressure buildup, intentional posture and silhouette change, dramatic eruption, pressure waves, reveal and persistent form presentation. A recolored ordinary awakening is insufficient. Match supplied reference choreography, using original procedural assets. Heian reference: compact raised upper arms, folded lower pair, wide crimson eruption and ember-filled reveal.
- Every evolved technique has a recognizable new shape, animation, effect timing, material behavior and gameplay. Scale alone is insufficient. World Cutting Slash is a spatial fault along its travel path; Cleave is a multi-cut contact burst with pressure and permitted terrain interaction; Divine Furnace is a dense catastrophic flame formation; Incomplete Shrine has separate asymmetric architecture and an oppressive red-only interior.
- Heian uses the cursed reinforcement camera-facing billboard family, layered crimson/black, animated emissive edges and drifting energy fragments, not a cylindrical shell. Maintain existing procedural 3D, GLSL parallax and genuine emissivity standards for volumetric effects.
- Extra limbs are attached and articulated, respecting the native hierarchy, classic/slim models and accessories. Native arms are the upper pair; lower pair attaches to rib cage. No copied child transforms or redundant skin passes. PAL remains removed; preserve accepted Gum-Gum implementation.
- Domain casting: ordinary Malevolent Shrine two hands; Infinite Void one raised hand; incomplete Malevolent Shrine one command hand, remaining arms lowered. Active Shrine floor opaque and depth-writing with red fissures, not translucent. Incomplete interior strictly crimson/black, no green or cyan. Preserve permission-aware terrain restoration.
- Camera and accessibility: avoid compulsory intense flashing or disorienting camera changes; existing configurable presentation settings remain authoritative.

## Equipment
- Accessories receive natural randomized rarity and stat affixes. Armor and weapons receive their first rolls only through Magic Iron smithing (legacy rolls preserved). Magic Netherite advances rarity once per item; Unstable Netherite rerolls affixes at the existing rarity without restoring the upgrade allowance. Existing rolls never reroll merely because equipped. Armor bonuses count only in the matching equipped slots. Weapon affixes count only from the main hand, never offhand/inventory. Shared stat caps and modifier ownership prevent duplication. Preserve vanilla defense, damage, durability, enchantments, trims, item IDs and model identity.
- Zanpakuto remain relics and sword-compatible; sword-tagged relics receive weapon affixes. Weapon classification includes swords, axes, ranged weapons, tridents, maces and combat attack-attribute items, excluding ordinary mining tools. Other tool categories are not added by this amendment.
- Flat inventory art remains 16x16; rarity does not recolor worn models.

## Acceptance
Source implementation is not a successful build or rendered acceptance. Validate arms from front/back/side, slim/classic, accessories, all three domain poses and active floor, evolved attacks vs base, transformation start/reveal/end, main-hand/offhand swaps and save persistence. Do not claim exact reference reproduction or in-game quality without evidence.

## 0.75.19 checkpoint
Source: redesigned arms, billboard aura, dedicated Supreme attack effects, wider eruption, opaque floor, domain poses and main-hand weapon rolls. Reference interpreted into existing eight-second sequence; no frame-exact cinematic camera recreation. Existing gameplay durations and cooldowns unchanged. Build/shader compilation and in-game visual checks pending. No Space or other Supreme implementation.

## December 7 — Heian reference correction
- The world-cut is one continuous, predominantly white/black spatial plane with a narrow crimson parallax fringe, never repeated red crossbars. Cataclysmic Cleave is a visibly greater multi-cut contact burst; a direct ground or wall hit emits a radial polygon web in the actual hit-face plane. Direct block input does not independently destroy terrain; existing entity-hit fractures retain their permission-aware restoration.
- Keep the upper native arms out of the head silhouette during entry. Lower pair uses rib-cage attachment, outward elbows and independent folded/guard/cast poses. Do not rerun native pose setup just to render Heian accessories. Keep the asymmetrical face plate inside the head profile and preserve the player's ordinary eye and mouth.
- Source patch only: exact skin sampling, surface conformity on uneven blocks, compile, shader, multiplayer and rendered visual acceptance are still open. Do not mark these as accepted until verified.

## December 7 — second Heian/Shrine integrated pass
- Upper native arm meshes replaced with Heian-colored marked geometry on actual item anchors; lower pair separately articulated. Cursed Fist selects cursed bonus in Heian and renders on all four arms, retaining one authoritative melee hit per attack. Verify first-person and accessory compatibility.
- Normal World Cutting Slash vertical, shift horizontal; tapered planar silhouette and oriented server hit filtering. Heian Cleave planar. Surface spiderweb applies bounded area damage and permission-aware temporary terrain fractures, including walls. Initial tuning: 5.5 block radius, 18-tick repeat gate, 24 base damage to secondary victims, no duplicate direct victim damage.
- Base Shrine rear wall; cohesive mask, eye panels, cupped hands and ivory crown ribs for incomplete Shrine. Entry levitates toward 3.4 blocks above origin, with collision check. Inner World layout version marker migrates exact legacy city shapes to navy paneled arenas and horizontal suspended facades; hollow retains distinct palette. Fuga charge, shot and impact meshes replaced for both profiles. Separate Flash Step and Sonido audio routing.
- Build, shader, multiplayer, migration and user visual/audio acceptance remain unverified. Preserve spell IDs, ordinals, persistent unlocks and terrain protection.

### 0.75.20 audio and choreography checkpoint
Original procedural Flash Step (0.24s) and Sonido (0.29s) mono Vorbis cues are committed; source binary Git hashes verified. These are distinct anime-inspired cues, not extracted anime audio. Fuga charge now uses an opening, widening flame funnel between upper hands, a separate release pose and cancellation handling. Version bumped to 0.75.20; runtime acceptance remains open.

## 0.75.21 feedback correction
- Upper and lower arms have elbow segments; upper wrist endpoint remains on the native item anchor. Suppress body and jacket geometry in Heian and emit matching skin/marking geometry with the arms. Lower arms remain below chest level with outward elbows. All third-person Heian wrists now call the same native FIST material, wrap and shed implementation.
- World Cutting Slash fractures a bounded tapered planar region in both orientations using the existing clearObstacle permission and restoration path; capped at 3200 candidate blocks per cast. No permanent terrain deletion or registry changes.
- Compact Fuga charge below the eye line, follow caster every frame, one material pass; updated upper arm charge angles. Exact hand alignment is pending runtime verification.
- Inner World has full rotated building volumes (including its walkable central facade, surrounding and overhead towers), no standalone arena slab. Versioned migration clears matching earlier generated shapes; room ownership and return logic preserved.
- Source-only checkpoint: compile, performance, pose and world migration acceptance pending.

## 0.75.22 feedback
- Restore native skin, jacket, original arms and accessory anchors. Lower pair duplicates native left/right skin UVs, including enabled sleeves, and bends forward; shared FIST shader stays on all wrists.
- Web Cleave only from direct block surface event; melee impact does not generate a ground web.
- All Inner World skyscraper axes parallel. Migrate prior transverse volumes by clearing matching generated blocks before new generation.
- Base Fuga restores pre-Heian charge pose, anchor and original flame plume path. Supreme Furnace has separate larger impact (56 radius, 96 strength, 104 height); values provisional.
- Raikoben forms on arm, raises vertically, then aims near release. Gold model revised; Zabimaru uses open outward idle arc, reduced segment width and spikes.
- `veil:` aliases for registered static content preserve legacy canonical saved IDs. Full namespace migration, including datapack dynamic registries and mod identity, is not yet complete; never bulk rename without save migration tests.

## 0.75.23
- Canonical entity registry namespace `veil`; `maxmod` aliases retained, both entity translation prefixes and loot table namespaces preserved. The mod ID, block/item registries, data attachments and dimension/worldgen IDs are not migrated in this checkpoint. Do not rename them without a tested data migration.
- Divine Furnace uses base Fuga charge anchor, pose, core and flame-plume implementation, 1.5x strength and 42 vs 28 tongues; preserve separate release and impact. Heian contact Cleave is a five-by-five orthogonal cut grid; terrain web remains separate.
- Creative preview/automatic manifestation creates real gates with survival-only entry/reward; explicit simulation stays non-rewarding. Previously open previews convert on tick. Major releases show brief rate-limited vanilla titles.
- No compile or runtime acceptance asserted.

## December 8 — Bankai presentation and global titles
- All four captured Bankai medallions are hidden only in held-item rendering while their corresponding form or cast is active; inventory and progression remain intact.
- Remove the Zabimaru player shoulder mantle; the serpent carries its own red mane. Use a long ivory segmented body with dorsal spines, articulated skull/jaw, and an open outward idle curve. Preserve the hand anchor and existing attack mechanics. Captain costume mantle is unchanged.
- Hyorinmaru wings flap around their back anchors during actual server-authorized flight; landing blends back to the static pose. Existing ice tail, blade and remaining-duration markers are preserved.
- Disable move and transformation title overlays through the common AbilityTitles dispatcher. This supersedes the 0.75.23 major-release title rule; ordinary interface and unrelated notifications remain.
- Source-only checkpoint: compile, multiplayer rendering and user visual acceptance remain open. The form payload now includes a flight flag, so use matching client and server builds.
