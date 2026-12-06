# Tab 02 — Veil Matrix — implementation edition

Authority: `../decisions.md`, final Master Integration authority, approved amendments; original: `../overhaul/02-veil-matrix.md`. This is a conservative working edition, not a replacement for approved gameplay. AGENTS.md governs execution and testing. Read `SHARED_STANDARDS.md`; use `indexes/02-veil-matrix.md` to locate feature sections without rereading completed work.

**Manual testing:** `manual/02-veil-matrix.md` (source acceptance conditions remain binding; user performs in-game checks).

**Precedence:** Implement Matrix in Phase 2 before disciplines. Later rebrand instructions and decisions register override older UI wording; JEI owns full recipe presentation.

---

[T02-P0040]
Veilbound — Veil Matrix Complete
Interface Overhaul
1. Project objective
Completely overhaul Veilbound's user interface into a unified, customizable supernatural RPG
interface called the Veil Matrix.

Take visual inspiration from the system interfaces in Solo Leveling and Sword Art Online while
establishing an original visual identity for Veilbound.

The interface should feel like a supernatural operating system through which players manage
their abilities, equipment, progression, contracts, knowledge and combat presentation.

This is a functional and visual overhaul, not simply a texture replacement.

The Veil Matrix must consolidate the existing interfaces without removing their functionality.

This specification supersedes the interface-related portions of the Master Integration & Core
Changes document. It does not supersede discipline mechanics, acquisition requirements,
mastery requirements or gameplay balance specifications.

2. Implementation timing
Implement this overhaul after the foundational progression architecture and discipline reworks
are sufficiently complete.

Shared UI infrastructure may be introduced earlier, including:

- Theme management.
- Technique metadata providers.
- Notification event dispatching.
- Shared interface rendering components.
- Progression graph data providers.
- Client configuration management.

Do not implement hardcoded discipline-specific interface content that will need to be rewritten
as disciplines are updated.

3. Existing interface audit

[T02-P0041]
Before modifying any interface, inspect the entire current implementation of:

- Spellbook.
- Veil Codex.
- Ritual Journal.
- Binding Vows.
- Combat HUD.
- Accessory management.
- Relic interactions.
- Technique assignment.
- Passive management.
- Transformation management.
- Quest and trial interfaces.
- Existing configuration screens.
- Existing notifications.
- Existing keybinds.
- Relevant networking and player persistence.

Produce a functionality inventory identifying every existing control, interaction and gameplay
operation.

Every existing function must either be preserved directly or relocated into an appropriate Veil
Matrix section.

Do not remove functionality because it does not appear in a visual mockup.

Do not introduce gameplay changes to simplify interface implementation.

4. Naming and navigation
Rename the existing Spellbook interface to Veil Matrix.

Retain Veil Codex as the name of the knowledge and progression section within the Matrix.

The Ritual Journal becomes the Rituals section.

The existing Spellbook keybind opens the Veil Matrix.

Existing dedicated interface keybinds should remain functional and open their corresponding
Matrix sections directly.

Do not unnecessarily rename internal registry identifiers, persistent data identifiers or network
identifiers merely because the displayed interface name changes.

5. Unified interface structure

[T02-P0042]
Organize the Matrix into the following navigation categories.

Player

- Overview.
- Techniques.
- Loadouts.
- Passives.
- Forms.
- Binding Vows.

Equipment

- Accessories.
- Relics.

Knowledge and Progression

- Veil Codex.
- Rituals.
- Quests.

System

- History.
- Settings.

Use a persistent navigation sidebar.

Support a collapsible icon-only sidebar when screen space is limited.

Switching between sections should not close the Matrix.

Preserve appropriate page state, scroll position and selected entries when navigating between
sections.

6. Visual identity
Use an original supernatural holographic RPG aesthetic.

The visual language should include:

- Dark translucent backgrounds.
- Angular geometric panels.
- Thin illuminated borders.

[T02-P0043]
- Subtle animated edge lighting.
- Geometric symbols.
- Layered information panels.
- Restrained background patterns.
- Smooth panel transitions.
- Clear information hierarchy.
- Compact, readable typography.
- Discipline-specific iconography.

Avoid excessive ornamentation, large empty panels and unnecessary glowing effects.

Do not make the interface resemble a conventional wooden, leather or parchment spellbook.

Do not directly reproduce copyrighted interface artwork from other games or anime.

The Matrix should retain Minecraft compatibility while feeling substantially more advanced than
a standard inventory screen.

7. Shared UI rendering architecture
Create reusable interface components rather than implementing every page independently.

Shared components should include:

- Panel renderer.
- Navigation buttons.
- Icon buttons.
- Technique cards.
- Item slots.
- Tooltips.
- Mastery indicators.
- Progress bars.
- Dropdown selectors.
- Search fields.
- Scrollable containers.
- Confirmation dialogs.
- Progression nodes.
- Notification panels.
- Theme-aware text.
- Help buttons.
- Animated borders.
- Toggle switches.

All components must obtain colors, spacing, opacity and animation settings from a shared
theme system.

[T02-P0044]
Use the rendering APIs appropriate to the actual Minecraft and NeoForge version of the project.

Inspect existing rendering infrastructure before introducing dependencies.

8. Theme customization
Allow every player to customize the appearance of their Veil Matrix independently.

Provide preset themes:

- System Blue.
- Crimson.
- Amethyst.
- Emerald.
- Gold.
- Monochrome.
- Amber.
- Custom.

Custom themes should support:

- RGB color selection.
- Hexadecimal color input.
- Primary interface accent.
- Secondary interface accent.
- Background color.
- Panel opacity.
- Border opacity.
- Glow intensity.
- Background dimming.
- Optional background blur.
- Text scaling.
- Interface animation intensity.
- Interface sound volume.

Provide a live theme preview.

Include reset-to-default functionality.

Save appearance settings locally on the client.

Changing interface colors must not change ability VFX, gameplay mechanics or server-side
progression.

[T02-P0045]
9. Independent color systems
Maintain separate color channels for:

    1. Player-selected interface theme.
    2. Discipline identity.
    3. Mastery rank.
    4. Ability tier.
    5. Functional status indicators.

The interface theme controls navigation, panel borders and general decoration.

Discipline colors identify techniques and progression branches.

Mastery colors identify M1 through M5.

Ability tiers retain their existing classification.

Functional warnings must remain recognizable regardless of the selected theme.

Allow players to disable discipline-specific interface accents and use their selected theme
instead.

Maintain readable contrast across all supported colors.

10. Discipline-specific accents
Provide default accent palettes for every registered discipline.

Examples:

- Fire: orange and amber.
- Black Flame: dark violet and lavender.
- Wind: pale mint and silver.
- Water: cyan and ocean blue.
- Steam: silver and pale cyan.
- Earth: ochre and stone brown.
- Lava: orange and dark red.
- Metal: metallic silver.
- Lightning: electric blue and white.
- Blood: crimson.
- Curse: violet.
- Hollow: ivory and crimson.
- Soul Reaper: spiritual blue and silver.
- Fullbring: emerald.

[T02-P0046]
- Quincy: pale spiritual blue.
- Ki: gold.
- Gravity: deep violet.
- Temporal: turquoise.
- Sharingan: crimson and black.

These are presentation defaults, not new gameplay classifications.

Include every other registered discipline without requiring manual changes to the interface
architecture.

11. Unique technique icons
Every technique should have a visually distinct icon.

Replace generic repeated scroll imagery in the interface with original technique-specific
illustrations.

Icons should communicate the actual technique visually.

Examples:

- Fireball: concentrated flame sphere.
- Flame Blade: burning crescent.
- Cero: concentrated spiritual beam.
- Chidori: electrical formation.
- Getsuga Tenshō: curved spiritual slash.
- Kamui: spatial distortion.
- Gravity Grasp: compressed gravitational formation.
- Water Tentacles: articulated water appendages.

Use consistent icon dimensions and visual composition.

Prefer high-quality 32×32 or 64×64 source textures with appropriate scaling.

The same technique icon should be reused throughout the Matrix, combat HUD, notifications
and Codex.

Provide alternate icon profiles where appropriate for existing ability variants.

Do not create duplicate technique registrations for alternate icons.

Use a clear fallback icon when a technique-specific texture is unavailable.

12. Overview section

[T02-P0047]
The Overview is a player status page.

It must not contain discipline progression trees, individual discipline progression bars or pinned
acquisition paths.

Those belong in the Veil Codex and Quests sections.

Display a live three-dimensional player model reflecting the player's actual skin, equipment and
supported cosmetic state.

Allow rotation of the player preview.

Display two prominent progression counters:

Techniques Learned

Display:

Learned techniques / Total registered obtainable techniques.

Techniques Perfected

Display:

Techniques at M5 / Total registered obtainable techniques.

Both counters use the same total denominator.

Only techniques with actual mastery progression can contribute to the perfected numerator.

Do not count alternate casting profiles as separate techniques unless they are genuinely
separate registered abilities.

Do not count removed, internal, NPC-exclusive or unobtainable techniques.

Permanent progression milestones without mastery should be tracked separately.

Additional Overview information may include:

- Awakenings unlocked.
- Transformations unlocked.
- Permanent evolutions.
- Active Binding Vows.
- Accessories equipped.
- Relics currently owned.
- Trials completed.
- Recent major achievements.

[T02-P0048]
- Existing effective player attributes.

Do not introduce generic player levels, spendable stat points or an artificial combat power
rating.

13. Techniques section
This section replaces the main ability management functionality of the existing Spellbook.

Preserve all existing Spellbook operations.

Provide:

- Learned technique grid.
- Search by technique name.
- Discipline dropdown.
- Relevant technique type filters.
- Favorite techniques.
- Current equipped techniques.
- Casting slot management.
- Technique information panel.
- Existing alternate casting controls.
- Existing technique configuration controls.
- Existing mastery and practice interactions.
- Existing Binding Vow interactions where contextually relevant.

Do not reintroduce unnecessary sorting controls previously removed by the Master Integration
specification.

Hide filters that are irrelevant to the currently displayed dataset.

Selecting a technique opens its contextual information panel.

The panel should display, where applicable:

- Technique name.
- Icon.
- Discipline.
- Tier.
- Technique type.
- Current mastery.
- Exact mastery progress.
- Mastery objective.
- Description.
- Damage.

[T02-P0049]
- Cooldown.
- Range.
- Radius.
- Startup time.
- Duration.
- Resource requirements.
- Defensive charges.
- Alternate casting profiles.
- Transformation enhancements.
- Acquisition information.
- Relevant controls.

Only display information supported by the actual technique implementation.

Do not invent numerical values for techniques that do not expose those values.

14. Technique assignment
Retain the existing casting slot count, casting behavior and keybinds.

Allow techniques to be assigned through:

- Selecting a technique and selecting a slot.
- Dragging a technique into a compatible casting slot.
- Existing assignment interactions.

Allow equipped techniques to be removed or replaced.

Display actual keybind names rather than hardcoded example keys.

Display sealed, unavailable or incompatible techniques appropriately.

Changing technique assignments must not reset cooldowns, restore charges or bypass casting
restrictions.

15. Mastery indicators
Use a consistent five-diamond mastery indicator throughout the entire interface.

Mastery presentation:

- M1 — Learned: silver.
- M2 — Practiced: emerald.
- M3 — Proficient: sapphire.
- M4 — Mastered: amethyst.

[T02-P0050]
- M5 — Perfected: gold.

Filled diamonds represent achieved mastery ranks.

Unfilled diamonds represent remaining ranks.

At M5, technique icons receive a subtle animated gold border.

Allow the animated border to be disabled through accessibility settings.

Use the same mastery indicator in:

- Techniques.
- Passives.
- Forms.
- Veil Codex.
- Combat HUD.
- Relics where applicable.
- Notifications.
- Technique tooltips.

Individual technique pages must display the actual mastery objective and progression toward
the next rank.

Do not assume all techniques use identical mastery thresholds or objectives.

16. Loadouts
Introduce saved combat loadouts.

A loadout can contain:

- Equipped techniques.
- Casting slot assignments.
- Compatible alternate casting selections.
- Optional passive configuration.
- Optional accessory configuration.

Allow players to:

- Create loadouts.
- Rename loadouts.
- Duplicate loadouts.
- Delete loadouts.
- Update existing loadouts.
- Apply loadouts.

[T02-P0051]
- Preview loadout contents.

Loadouts reference actual learned techniques and actual owned equipment.

Applying a loadout must validate every referenced technique and item.

Loadouts must never duplicate items, reset cooldowns, refresh transformations, restore
defensive charges or bypass equipment restrictions.

If a referenced item is missing, display that item as unavailable.

Use existing combat restrictions when deciding whether loadout changes are permitted during
combat.

Do not introduce an arbitrary combat lockout without reviewing existing gameplay.

17. Passives section
Display all learned passive abilities.

Each passive should display:

- Technique icon.
- Name.
- Discipline.
- Mastery.
- Current effect.
- Enabled or disabled state.
- Relevant mastery objective.
- Current activation conditions.

Allow supported passive effects to be enabled or disabled.

Disabling a passive must not remove learned status, mastery or progression unlocks.

Distinguish ordinary toggleable passives from permanent progression flags.

Do not allow a permanent evolution to be disabled in a way that invalidates progression or
removes its acquisition history.

Use source-owned modifiers so toggling a passive cannot remove unrelated effects.

18. Forms section
Display transformations, awakenings and permanent evolutions.

[T02-P0052]
Separate:

- Temporary transformations.
- Sustained forms.
- Awakenings.
- Permanent evolutions.
- Multi-stage forms.
- Alternate form profiles.

Display the actual form information:

- Unlock status.
- Mastery.
- Activation controls.
- Duration.
- Cooldown.
- Existing resource requirements.
- Stat modifications.
- Technique enhancements.
- Compatibility restrictions.
- Available stages.

Include a visual preview where the existing model and rendering systems support it.

Do not activate a gameplay transformation merely because the player previews its appearance.

Do not bypass existing casting or equipment requirements through this section.

19. Binding Vows section
Binding Vows must have a dedicated section.

Audit the existing Binding Vow implementation before designing its controls.

Preserve every existing vow type, creation option, restriction, reward, progression interaction
and termination condition.

Organize the section into appropriate views for:

- Available vows.
- Vow creation or configuration, where supported.
- Active vows.
- Completed or historical vows, where supported.

Display restrictions and benefits side by side.

[T02-P0053]
Clearly identify:

- Affected techniques.
- Affected disciplines.
- Restrictions.
- Benefits.
- Activation conditions.
- Duration.
- Current progress.
- Completion requirements.
- Consequences of breaking the vow.
- Termination restrictions.

Use confirmation dialogs before accepting consequential contracts.

Do not make vows freely toggleable if the existing mechanics prohibit that behavior.

Do not redesign Binding Vow gameplay as part of the UI overhaul.

20. Accessories section
Create a dedicated accessory management interface.

Include:

- Live player model.
- Existing compatible equipment slots.
- Dedicated accessory storage.
- Player inventory.
- Selected item information.
- Equip and unequip controls.
- Deposit and withdrawal controls.
- Drag-and-drop interactions.
- Shift-click transfers.
- Favorites.

Preserve existing accessory slot restrictions and equipment effects.

Determine the appropriate equipment slot count from the existing implementation.

Do not introduce additional equipped accessory slots merely because the interface has room for
them.

21. Physical accessory storage

[T02-P0054]
Accessory storage must contain actual item stacks.

Players must be able to transfer compatible accessory items from their Minecraft inventory into
Matrix storage and withdraw them later.

Supported operations:

- Inventory to storage.
- Storage to inventory.
- Storage to equipment.
- Equipment to storage.
- Equipment to inventory where appropriate.

Stored but unequipped accessories must not provide equipped effects.

Preserve all item components, enchantments, durability and custom data.

Storage capacity must be configurable or otherwise explicitly defined.

Do not silently introduce unlimited item storage.

22. Relics section
Create a dedicated relic interface containing:

- Physical relic storage.
- Player inventory.
- Relic collection records.
- Relic information.
- Acquisition information.
- Existing relic mastery.
- Associated techniques.
- Equipment requirements.
- Existing activation controls.

Distinguish between:

- Previously discovered relics.
- Currently owned relics.
- Stored relics.
- Equipped or held relics.
- Unacquired relics.

Discovering a relic does not grant a physical copy.

A collection record must never be treated as item ownership.

[T02-P0055]
23. Physical relic storage
Players must be able to deposit and withdraw actual relic items.

Support existing compatible relic categories, including relevant spiritual weapons and
medallions.

Stored relics must not automatically authorize weapon-dependent casting.

Preserve all existing item authorization requirements.

Do not grant temporary learned abilities simply because a relic is present in storage.

Where an existing mechanic requires a relic to be held, the player must withdraw and hold it.

Preserve item-specific Bankai authorization and mastery rules.

24. Storage transaction safety
Both accessory and relic storage must be server-authoritative.

Use actual inventory transactions.

Validate:

- Item compatibility.
- Source slot.
- Destination slot.
- Available capacity.
- Item ownership.
- Equipment restrictions.
- Current player state.

Handle full inventories without deleting items.

Prevent duplication through repeated packets, rapid clicking, disconnects, simultaneous
interactions or invalid client requests.

Persist stored items across sessions and server restarts.

Define death behavior explicitly.

Recommended default: respect the world's existing inventory and keepInventory rules rather
than introducing unintended death-proof storage.

[T02-P0056]
Confirm the final death behavior and storage capacities before treating them as permanent
gameplay decisions.

25. Veil Codex
Retain the Veil Codex as the central knowledge and acquisition interface.

The default Codex view is the Technique Path.

Use a dynamic discipline dropdown instead of previous and next discipline arrows.

Retain individual technique information pages.

Provide contextual help buttons.

Every displayed acquisition requirement must originate from the actual progression system.

Do not maintain separate hardcoded copies of progression requirements inside the interface.

26. Interactive Technique Path
Render a navigable progression graph.

Support:

- Zooming.
- Panning.
- Dragging the graph viewport.
- Selecting nodes.
- Hovering over nodes.
- Searching for techniques.
- Highlighting prerequisites.
- Highlighting dependent techniques.
- Centering on selected nodes.
- Resetting graph position.
- Pinning progression objectives.
- Tracing the acquisition path toward a selected technique.

Use an automatic or data-driven graph layout with optional authored layout hints.

Avoid overlapping nodes, unreadable labels and ambiguous connections.

Support large discipline graphs without requiring the entire graph to fit on one screen.

[T02-P0057]
27. Progression node types
Use distinct geometric silhouettes to identify progression categories.

Active Technique

Regular square.

Passive

Diamond.

Awakening

Hexagon.

Permanent Evolution

Pentagon.

Ultimate

Jagged square with an irregular, energetic perimeter.

Do not use a conventional star for the Ultimate node.

Relic

Octagon.

Trial or Boss Encounter

Triangle.

Ritual

Circle with concentric markings.

Quest

Banner or downward-pointing document silhouette.

Transformation

[T02-P0058]
Shield-like geometric silhouette.

Material Requirement

Gem-shaped silhouette.

Progression Milestone

Star or achievement-shaped silhouette.

Additional useful node categories may include:

- Mastery requirement.
- Environmental requirement.
- Structure discovery.
- Crafting requirement.
- Advancement.
- Cross-discipline prerequisite.
- Binding Vow requirement, where applicable.

Provide a complete node legend through a contextual help button.

Node categories are visual representations of existing requirements, not new gameplay
registrations.

28. Node states
Distinguish:

- Locked.
- Requirements satisfied.
- Available to acquire.
- Learned.
- Mastered.
- Perfected.
- Temporarily sealed.
- Permanently completed.

Use combinations of border style, iconography, labels and color.

Do not rely exclusively on color.

Locked nodes should remain readable.

Available nodes may receive a subtle animated outline.

[T02-P0059]
Perfected techniques use their gold mastery presentation.

Sealed techniques retain their learned and mastery information while displaying their
unavailable state.

29. Progression connections
Display prerequisite connections accurately.

Distinguish between:

- Completed prerequisites.
- Incomplete prerequisites.
- Mandatory prerequisites.
- Alternative prerequisites.
- Cross-discipline prerequisites.
- Multi-technique mastery requirements.

Represent requirements such as five Fire techniques at M3 using grouped requirement nodes
rather than falsely requiring every connected technique.

Cross-discipline requirements should link to the appropriate discipline page.

Do not infer a prerequisite merely because two abilities are visually related.

The graph must represent the actual acquisition logic.

30. Pinned progression objectives
Allow players to pin techniques, trials, rituals and progression milestones.

Display the selected objective in the Quests section.

Automatically track satisfied and unsatisfied requirements.

Allow players to optionally display pinned objectives on the combat HUD.

Do not display progression paths or pinned objectives in the Overview.

Pinned objectives are informational and must not alter acquisition logic.

31. Rituals section
Integrate the existing Ritual Journal into the Matrix.

[T02-P0060]
Preserve all discovered rituals and existing ritual information.

Display:

- Ritual name.
- Ritual icon.
- Formation diagram.
- Required offerings.
- Required blocks.
- Environmental conditions.
- Activation instructions.
- Acquisition requirements.
- Discovery status.
- Expected result.

Provide readable formation diagrams using the actual ritual definitions.

Allow players to rotate or inspect diagrams where useful.

Do not invent ritual layouts or ingredient requirements.

32. Quests and Trials section
Display existing quest and trial progression.

Include:

- Active quests.
- Completed quests.
- Available trials.
- Completed trials.
- Pinned progression objectives.
- Current objectives.
- Eligibility requirements.
- Encounter rewards.
- Relevant structures.
- Existing retry restrictions.

Provide boss or encounter previews where appropriate.

Preserve individual player progression and party participation rules.

Do not allow players to start or complete trials remotely unless the existing mechanics explicitly
support that behavior.

[T02-P0061]
33. Combat HUD presets
Introduce multiple selectable combat HUD layouts.

All presets use the same authoritative technique assignments, cooldowns, resources and
casting controls.

Classic

Refined version of the current vertical combat HUD.

Horizontal

Compact technique slots above the vanilla hotbar.

Radial

Circular or semicircular contextual technique presentation.

Do not force radial selection behavior on players who use direct casting keybinds.

Tactical

Detailed technique panels displaying names, cooldowns and relevant combat information.

Minimal

Small, unobtrusive technique indicators with limited decorative elements.

Split

Distribute technique slots across separate sides or regions of the screen.

Allow players to select presets from the Matrix Settings section.

Retain Classic as the migration-safe default for existing players.

34. HUD editing mode
Create a dedicated interactive HUD editor.

Display a live or simulated gameplay preview.

Allow players to:

[T02-P0062]
- Drag HUD components.
- Resize components.
- Adjust component opacity.
- Change spacing.
- Change orientation where applicable.
- Select screen anchors.
- Enable snapping.
- Reset individual components.
- Reset the entire layout.
- Preview cooldown states.
- Preview resource states.
- Preview transformation states.
- Preview notifications.

Store customized layouts independently for each preset.

Use normalized screen positions and appropriate anchoring so layouts remain usable across
different resolutions and GUI scales.

Prevent components from becoming permanently inaccessible outside the screen.

35. Configurable HUD components
Support independent positioning and visibility settings for applicable components:

- Casting slots.
- Technique names.
- Keybind labels.
- Cooldown overlays.
- Cooldown countdowns.
- Mastery indicators.
- Defensive charges.
- Transformation duration.
- Transformation stage.
- Discipline-specific resources.
- Passive status indicators.
- Quest tracker.
- Boss phase indicators.
- System notifications.

Do not expose hidden gameplay resources that are explicitly intended to remain hidden.

For example, preserve Wind Momentum's hidden-resource design unless its discipline
specification is changed.

[T02-P0063]
36. Cooldown presentation
Display cooldowns directly on technique icons.

Use a darkened overlay, radial sweep or vertical fill depending on the selected HUD style.

Display remaining cooldown time when enabled.

Distinguish:

- Ready.
- On cooldown.
- Charging.
- Sustained.
- Active transformation.
- Insufficient resources.
- Sealed.
- Incompatible equipment.
- Otherwise unavailable.

Use actual server-authoritative cooldown state.

Switching HUD layouts must not affect cooldowns.

37. Resource presentation
Do not introduce a universal energy or mana system as part of this overhaul.

The current combat design is based on cooldowns and discipline-specific mechanics.

Audit any existing internal energy-related mechanics and display them only if they genuinely
exist and are intended to be visible.

Preserve discipline-specific resource rules.

Display Heat and other explicitly visible resources where appropriate.

Do not expose removed resource meters.

Do not add generic energy costs, regeneration or transformation upkeep merely because earlier
design documents referenced them.

Report any conflicts between earlier energy-related specifications and the actual gameplay
implementation.

[T02-P0064]
38. Notification architecture
Create a unified system notification manager.

Notifications must originate from actual gameplay events rather than detecting changes through
repeated client-side guesses.

Support the following event categories:

- Mastery progress.
- Mastery rank increase.
- New technique acquired.
- Passive acquired.
- Transformation unlocked.
- Awakening unlocked.
- Permanent evolution unlocked.
- Relic acquired.
- Quest completed.
- Trial completed.
- All techniques in a discipline unlocked.
- All progression in a discipline completed.
- Insufficient resources.
- Technique on cooldown.
- Other existing casting failure reasons.

Distinguish unlocking all techniques from perfecting all techniques.

Do not falsely report discipline completion when additional required progression remains.

39. Mastery progress notifications
Display ordinary mastery progress through a compact notification.

Include:

- Technique icon.
- Technique name.
- Progress gained.
- Current progress.
- Required progress for the next rank.
- Small progress bar.

Merge repeated updates for the same technique into a single updating notification.

Do not generate overlapping popups for every qualifying action.

[T02-P0065]
Use a short default duration of approximately 1.5 seconds.

Allow players to disable ordinary mastery progress notifications independently.

40. Major progression notifications
Use larger system-style panels for significant unlocks.

Examples:

SYSTEM // TECHNIQUE ACQUIRED

SYSTEM // MASTERY ADVANCED

SYSTEM // AWAKENING UNLOCKED

SYSTEM // EVOLUTION UNLOCKED

SYSTEM // DISCIPLINE COMPLETE

Include the relevant technique or progression icon.

Use discipline accents and mastery colors appropriately.

Animate the panel border into existence, followed by the icon and information.

Suggested default durations:

- Mastery rank increase: 3 seconds.
- Technique or passive acquisition: 4 seconds.
- Transformation or awakening: 5 seconds.
- Permanent evolution: 5 seconds.
- Relic acquisition: 4 seconds.
- Quest or trial completion: 3 seconds.
- Discipline completion: 6 seconds.

These durations are client presentation defaults and should be configurable.

41. Combat warnings
Display compact contextual warnings when a player attempts an unavailable technique.

Examples:

- Insufficient Heat.
- Required water unavailable.

[T02-P0066]
- Insufficient geological materials.
- Insufficient Blood Vitality.
- Technique on cooldown.
- Required equipment missing.
- Technique temporarily sealed.

Use the actual casting failure reason.

If a technique remains usable at reduced effectiveness, do not incorrectly display a hard casting
failure.

For example, insufficient Heat must respect the Fire discipline's actual reduced-effectiveness
rules.

Rate-limit repeated warnings.

Do not generate a warning every tick while a casting key is held.

Cooldown warnings should display the remaining cooldown where available.

42. Notification queue
Implement notification priorities.

Ordinary mastery updates have low priority.

Major unlocks have higher priority.

Combat warnings use a separate compact presentation channel where appropriate.

Prevent overlapping notifications.

Allow players to configure notification position, scale, opacity, duration and enabled categories.

Notifications must not obstruct essential gameplay controls.

43. History section
Maintain a history of significant player progression events.

Include:

- Technique acquisitions.
- Mastery rank increases.
- Awakening unlocks.

[T02-P0067]
- Permanent evolutions.
- Relic discoveries.
- Quest completions.
- Trial completions.
- Discipline completion.
- Relevant Binding Vow events.

Support filtering by category and discipline.

Display event ordering and timestamps where supported.

Do not store every cooldown warning or ordinary mastery increment.

Use bounded history storage to prevent unbounded player data growth.

History records must not grant rewards or restore items.

44. Tooltips
Create a shared tooltip system.

Tooltips should be contextual and theme-aware.

Support compact and expanded information.

Display exact gameplay values only where supported by authoritative data.

Include relevant controls, mastery requirements, acquisition requirements and resource
limitations.

Avoid duplicating large blocks of information already visible in the selected panel.

Support existing advanced tooltip behavior where appropriate.

45. Interface animations
Implement restrained animations:

- Matrix opening.
- Panel assembly.
- Navigation transitions.
- Button hover.
- Technique selection.
- Mastery advancement.
- Available progression nodes.

[T02-P0068]
- Notification entry and exit.
- Subtle illuminated borders.

Animations must not delay interaction unnecessarily.

Allow reduced-motion mode.

Disable or simplify expensive effects when requested.

Do not use world-space spell rendering systems for ordinary UI decoration when simpler GUI
rendering is sufficient.

46. Interface sounds
Introduce original subtle interface sounds for:

- Opening the Matrix.
- Navigation.
- Selection.
- Confirmation.
- Technique acquisition.
- Mastery advancement.
- Major awakening unlocks.
- Warnings.

Avoid repetitive or excessively loud sounds.

Allow independent interface sound volume and complete disabling.

Do not reuse copyrighted audio extracted from anime or other games.

47. Accessibility
Provide settings for:

- Reduced motion.
- Reduced flashing.
- Glow intensity.
- Text scaling.
- High-contrast presentation.
- Color customization.
- Background opacity.
- Interface sound volume.
- Notification visibility.
- HUD scale.

[T02-P0069]
Support mouse and keyboard navigation.

Ensure locked and available states remain distinguishable without color.

Avoid requiring precise dragging for essential actions.

Provide alternative button-based operations for item transfers and technique assignment.

48. Data architecture
The Matrix must consume existing gameplay systems through shared data providers.

Create or adapt appropriate providers for:

- Technique definitions.
- Technique availability.
- Mastery progression.
- Acquisition requirements.
- Discipline metadata.
- Form state.
- Passive state.
- Binding Vows.
- Accessories.
- Relics.
- Rituals.
- Quests.
- Trials.
- Cooldowns.
- Resource state.
- Player statistics.
- Notifications.

Use stable identifiers.

Do not duplicate gameplay logic in client screen classes.

Do not create a second independent progression registry solely for rendering the Codex.

Support newly registered techniques and disciplines without requiring extensive changes to the
interface.

49. Client and server separation
Client-side responsibilities:

[T02-P0070]
- Theme customization.
- HUD positioning.
- UI rendering.
- Visual animations.
- Local navigation.
- Presentation preferences.
- Interface sounds.

Server-authoritative responsibilities:

- Technique ownership.
- Mastery.
- Technique assignments.
- Passive state.
- Binding Vows.
- Equipment.
- Physical item storage.
- Loadout validation.
- Relic authorization.
- Progression.
- Quest completion.
- Trial completion.
- Gameplay notification events.

Never trust a client request to grant an ability, complete a quest or generate an item.

50. Persistence and migration
Preserve existing player progression and equipment.

Migrate the current Spellbook configuration into the Matrix.

Retain:

- Learned techniques.
- Mastery.
- Equipped techniques.
- Existing casting slots.
- Existing keybinds.
- Passive configurations.
- Binding Vows.
- Accessories.
- Relics.
- Quest progression.
- Ritual discoveries.

[T02-P0071]
- Existing cooldown state where applicable.

Do not reset player progression because of interface changes.

Use versioned persistent data for new storage and loadout systems.

Repeated loading must not duplicate items or progression rewards.

51. Performance requirements
The Matrix must remain responsive with the complete Veilbound technique registry.

Use:

- Cached technique metadata.
- Efficient icon rendering.
- Batched rendering where appropriate.
- Visible-region culling for large graphs.
- Efficient scrolling.
- Cached graph layouts.
- Event-driven data updates.
- Bounded notification queues.
- Bounded history storage.
- Appropriate texture reuse.

Do not rebuild the entire progression graph every frame.

Do not request full player progression data every render tick.

Avoid excessive shader passes for decorative effects.

Test at multiple GUI scales, screen resolutions and performance settings.

52. Implementation stages
Implement in the following order.

Stage A — Audit

Document existing UI functionality and identify all relevant gameplay data sources.

Stage B — Shared infrastructure

[T02-P0072]
Implement the theme system, reusable components, data providers, notification architecture
and client configuration.

Stage C — Matrix shell

Implement unified navigation, Overview, Settings and existing screen routing.

Stage D — Technique management

Migrate existing Spellbook functionality into Techniques, Passives, Forms and Binding Vows.

Stage E — Knowledge and progression

Implement the Veil Codex graph, Rituals and Quests sections.

Stage F — Equipment

Implement accessory management, physical accessory storage, relic collection and physical
relic storage.

Stage G — Loadouts

Implement saved combat presets and validated equipment references.

Stage H — Combat HUD

Implement all six HUD presets and the interactive HUD editor.

Stage I — Notifications and polish

Complete progression notifications, combat warnings, History, unique icons, sounds and
animations.

Stage J — Integration testing

Test all disciplines, multiplayer behavior, persistence, migration and performance.

Compile and test after every major stage.

Do not leave the mod in a non-compiling state between stages.

53. Demonstration profile
Provide a development-only demonstration profile for interface testing.

[T02-P0073]
Populate the profile with:

- All Fire progression unlocked.
- All Hollow progression unlocked.
- Four of the eight foundational Water techniques unlocked.
- Steam progression locked.
- A mixture of mastery ranks.
- Example compatible accessories.
- Example relic items.
- Example loadouts.
- Representative notification history.

Use actual registered technique identifiers and valid acquisition data.

Do not grant this demonstration progression to ordinary survival players.

The demonstration profile should allow developers to inspect learned, locked, perfected,
available and other relevant interface states.

> Manual acceptance/report section relocated to `manual/02-veil-matrix.md`. All functional conditions still apply; AGENTS.md controls who verifies them.

56. Expanded rebranding objective
The Veil Matrix rebrand must extend beyond the existing Spellbook interface.

[T02-P0075]
Establish a consistent identity throughout Veilbound's items, interfaces, progression systems,
notifications, world interactions and player-facing terminology.

The Matrix represents a supernatural interface capable of interpreting, organizing and displaying
knowledge acquired by the player.

It is not a technological computer, a physical spellbook or a new source of supernatural power.

Maintain Veilbound's Vanilla++ progression philosophy. Players must still explore, craft, fight
enemies, complete trials, discover structures and master techniques.

The Matrix organizes these systems rather than replacing them.

57. Terminology standardization
Update player-facing terminology throughout the entire mod.

                               Previous
                                                    New terminology
                             terminology
                        Spellbook               Veil Matrix
                        Open Spellbook          Open Veil Matrix
                        Spell                   Technique
                        Spell Scroll            Technique Fragment
                        Read Scroll             Assimilate Fragment
                        Spell Slots             Technique Slots
                        Spell Selection         Technique Assignment
                        Spell Mastery           Technique Mastery
                        Spell Learned           Technique Acquired
                        Spell Requirements      Acquisition Requirements
                        Ritual Journal          Rituals
                        Combat HUD              Battle HUD
                        Veil Codex              Veil Codex
                        Binding Vows            Binding Vows

Apply the terminology changes to:

- Item names.
- Item descriptions.
- Localization files.
- Tooltips.
- Keybind descriptions.
- Interface headings.
- Advancement descriptions.

[T02-P0076]
- Quest descriptions.
- Trial information.
- Notifications.
- Casting failure messages.
- Help information.
- Creative inventory categories.
- Player-facing configuration descriptions.
- Player-facing command feedback.
- JEI item names and descriptions.

Do not unnecessarily rename internal Java classes, registry identifiers, network identifiers,
saved data keys or command identifiers.

Maintain backward compatibility with existing worlds, recipes, commands and player data.

Preserve terminology specific to individual disciplines, such as Bankai, Shikai, Hollowfication,
Vollständig and Susanoo.

58. Technique Fragments
Replace the visual presentation and displayed names of ordinary spell scrolls with Technique
Fragments.

A Technique Fragment represents crystallized supernatural knowledge containing the
information necessary to acquire a particular technique.

The Veil Matrix interprets and assimilates this knowledge.

Technique Fragments must remain physical Minecraft items.

They retain their existing:

- Acquisition methods.
- Crafting recipes.
- Loot sources.
- Acquisition prerequisites.
- Stack behavior.
- Consumption rules.
- Technique associations.
- Registry identifiers.
- Progression interactions.

Do not introduce a generic fragment currency.

Every existing technique-specific scroll becomes its corresponding technique-specific fragment.

[T02-P0077]
Examples:

- Fireball Technique Fragment.
- Flame Blade Technique Fragment.
- Cero Technique Fragment.
- Chidori Technique Fragment.
- Gravity Grasp Technique Fragment.
- Steam Beam Technique Fragment.
- Time Stop Technique Fragment.

Automatically acquired techniques, trial rewards and permanent progression milestones do not
require fragments unless their existing discipline specification explicitly requires one.

59. Technique Fragment visual identity
Technique Fragments should resemble crystallized supernatural knowledge rather than
conventional gemstones, paper scrolls or electronic devices.

Establish a shared visual language consisting of:

- Crystalline or geometric outer silhouettes.
- Translucent supernatural material.
- Illuminated internal formations.
- Technique-specific central symbols.
- Discipline-specific colors.
- Layered internal energy.
- Subtle animated highlights.
- Distinctive edges and facets.

Fragments should appear mysterious and supernatural while remaining recognizable as
Minecraft inventory items.

Use original pixel-art textures, preferably 32×32 or 64×64 where appropriate.

Maintain readability at standard Minecraft inventory icon sizes.

Avoid excessive visual noise, particularly when multiple fragments are displayed together in an
inventory.

Technique Fragments should remain visually distinct from ordinary crafting gems.

Crafting gems represent raw supernatural materials. Technique Fragments represent organized
supernatural knowledge.

60. Discipline-specific fragment designs

[T02-P0078]
Each discipline should have a recognizable fragment family.

Fragments within the same discipline share a common visual foundation while displaying
individual technique symbols.

Fire

- Angular, irregular crystalline silhouettes.
- Orange, amber and golden internal energy.
- Dark red outer facets.
- Bright internal flame formations.
- Subtle animated ember highlights.

Black Flame

- Near-black crystalline material.
- Dark indigo internal formations.
- Violet and lavender illuminated fractures.
- Restrained dark flame effects.

Black Flame should only receive separate fragment items if the actual acquisition system
requires them. Do not duplicate ordinary Fire techniques solely to create Black Flame
fragments.

Wind

- Thin, elongated crystalline silhouettes.
- Pale mint, white and silver coloration.
- Curved internal currents.
- Light, flowing visual composition.

Water

- Smooth, translucent crystalline silhouettes.
- Cyan and deep blue internal layers.
- Curved flowing formations.
- Pale highlights resembling water reflections.

Steam

- Pale silver and translucent white material.
- Soft cyan internal highlights.
- Layered vapor formations.
- Subtle internal pressure rings.

[T02-P0079]
Earth

- Thick, irregular mineral silhouettes.
- Brown, ochre and stone-gray outer surfaces.
- Illuminated internal mineral veins.
- Heavy, solid visual composition.

Lava

- Dark volcanic outer crust.
- Orange and red internal fractures.
- Molten internal formations.
- High contrast between dark material and luminous energy.

Metal

- Angular metallic silhouettes.
- Silver and steel-gray surfaces.
- Sharp internal geometric formations.
- Restrained reflective highlights.

Lightning

- Sharp, asymmetric crystalline silhouettes.
- Electric blue and white internal energy.
- Branching electrical formations.
- Bright angular highlights.

Blood

- Deep crimson translucent material.
- Dark red internal layers.
- Branching vein-like formations.
- Bright red central symbols.

Curse

- Dark violet crystalline material.
- Black and purple internal formations.
- Irregular supernatural markings.
- Restrained violet energy highlights.

Hollow

[T02-P0080]
- Ivory or bone-like outer material.
- Dark recessed internal areas.
- Crimson spiritual energy.
- Mask-inspired geometric markings.
- Fragmented, asymmetric silhouettes.

Soul Reaper

- Elongated crystalline silhouettes.
- Silver, white and spiritual blue.
- Sharp blade-inspired internal formations.
- Flowing spiritual energy.

Fullbring

- Emerald and pale green internal energy.
- Dark translucent outer material.
- Angular spiritual formations.
- Subtle luminous connections between internal facets.

Quincy

- Precise geometric crystalline silhouettes.
- Pale blue and white internal energy.
- Cross-inspired and symmetrical formations.
- Clean, angular illuminated edges.

Ki

- Golden or amber crystalline material.
- Bright white-gold internal energy.
- Concentrated spherical formations.
- Layered energy rings.

Gravity

- Deep violet and near-black material.
- Dark central formations.
- Curved internal orbital lines.
- Illuminated purple outer edges.

Temporal

- Turquoise and silver crystalline material.

[T02-P0081]
- Concentric internal formations.
- Clock-inspired geometric markings.
- Layered translucent facets.

Sharingan

- Crimson and black crystalline material.
- Circular internal formations.
- Dark angular markings.
- Bright red central energy.

Provide equivalent visual identities for every other registered discipline.

Do not force unrelated techniques into an existing fragment family merely to reuse textures.

61. Technique-specific fragment symbols
Every Technique Fragment should identify its associated technique visually.

Examples:

- Fireball: concentrated flame sphere.
- Flame Palm: flame-covered palm.
- Flame Blade: burning crescent.
- Fire Shield: curved protective formation.
- Super Nova: layered spherical explosion.
- Cero: concentrated spiritual beam.
- Bala: compact spiritual projectile.
- Sonído: compressed movement streaks.
- Hierro: reinforced spiritual shell.
- Water Tentacles: curved articulated appendages.
- Chidori: concentrated electrical formation.
- Kirin: dragon-like electrical silhouette.
- Gravity Grasp: gravitational compression.
- Time Stop: suspended concentric rings.
- Kamui: distorted spatial vortex.

Reuse the visual language established by the corresponding technique icon.

The physical fragment and its interface icon do not need to be identical, but they should clearly
represent the same technique.

Do not generate entirely unrelated symbols for the same ability across different interfaces.

[T02-P0082]
62. Technique Fragment item rendering
Technique Fragments should use a combination of:

- Original item textures.
- Appropriate item models.
- Optional animated internal energy textures.
- Restrained emissive presentation where supported.
- Discipline-specific visual details.

The default inventory presentation should remain readable without requiring custom shaders.

Held and dropped fragments may use enhanced visual presentation where appropriate.

Optional dropped-item effects may include:

- Slow rotation.
- Subtle floating movement.
- Small discipline-colored particles.
- Restrained internal illumination.

Do not create persistent expensive particle emitters for every dropped fragment.

Do not render full technique VFX for ordinary inventory items.

Respect existing client performance settings.

63. Fragment assimilation
Rename the existing scroll-learning interaction to Technique Assimilation.

When a player attempts to assimilate a Technique Fragment, validate the existing acquisition
requirements.

Validation must include applicable:

- Prerequisite techniques.
- Mastery requirements.
- Discipline progression.
- Trial completion.
- Quest completion.
- Environmental requirements.
- Equipment requirements.
- Existing learned status.
- Other existing acquisition restrictions.

[T02-P0083]
The Matrix may display a contextual information panel showing the fragment's associated
technique and acquisition requirements.

Example:

SYSTEM // KNOWLEDGE DETECTED

Fireball

Technique Fragment — Fire

Compatible supernatural knowledge detected.

Display satisfied and unsatisfied acquisition requirements clearly.

Preserve the existing learning interaction and avoid introducing unnecessary confirmation steps
for ordinary fragment use.

If the existing interaction directly learns a technique through right-clicking, retain that behavior
unless a confirmation is genuinely necessary.

64. Successful assimilation presentation
When a Technique Fragment is successfully assimilated:

   1. Validate the acquisition on the server.
   2. Complete the existing technique unlock transaction.
   3. Consume the fragment according to its existing consumption rules.
   4. Synchronize the player's learned technique state.
   5. Play the assimilation visual effect.
   6. Display the Technique Acquired notification.
   7. Update relevant Codex nodes and progression counters.
   8. Record the acquisition in History.

The assimilation visual effect should consist of:

- A brief luminous formation around the fragment.
- Small geometric fragments separating from the item.
- Discipline-colored energy converging toward the player.
- A restrained supernatural pulse.
- A short system confirmation sound.

The effect should be brief and visually satisfying without obstructing gameplay.

Failed assimilation must not consume the item, grant the technique or play a successful
acquisition effect.

[T02-P0084]
Do not duplicate unlock rewards or notifications.

65. Unique acquisition items
Do not replace every supernatural acquisition item with a Technique Fragment.

Preserve meaningful physical objects associated with specific disciplines.

Examples include:

- Lost Badge.
- Uchiha Eye.
- Quincy Cross.
- Quincy Pendant.
- Zanpakutō.
- Asauchi.
- Wandenreich Medallions.
- Cursed Fingers.
- Existing boss materials.
- Existing ritual components.
- Existing transformation-related relics.

These items retain their identities, models, mechanics and acquisition methods.

The Matrix should recognize and describe them without converting them into generic knowledge
items.

66. Matrix initialization
Introduce a brief first-time Matrix initialization presentation.

Trigger initialization when the player successfully acquires their first supernatural technique.

Example sequence:

SYSTEM INITIALIZATION

Supernatural signature detected.

Personal interface synchronized.

Technique database established.

VEIL MATRIX ONLINE

[T02-P0085]
This sequence is purely presentational.

It must not introduce a new progression gate, resource requirement or gameplay ability.

Players must be able to access the Matrix and Veil Codex before learning their first technique.

The initialization sequence should:

- Play once per player.
- Use the player's selected interface theme.
- Be dismissible.
- Respect reduced-motion settings.
- Respect notification and sound preferences.
- Avoid interrupting combat.
- Avoid repeating after death or reconnecting.

Existing players who already possess techniques should not be forced through a new
acquisition process.

Provide an appropriate migration-safe initialization state.

67. Veil Archive
Introduce a new Matrix section named Veil Archive.

The Archive is a discoverable supernatural encyclopedia containing knowledge about
Veilbound's world.

The distinction between the Codex and Archive must remain clear.

Veil Codex

Explains technique acquisition, mastery and supernatural progression.

Veil Archive

Documents entities, structures, materials, dimensions, artifacts and supernatural phenomena.

The Archive should reduce the need for external documentation while encouraging players to
discover content naturally.

Place the Archive under Knowledge & Progression in the Matrix navigation.

68. Archive categories

[T02-P0086]
Organize Archive entries into the following categories.

Entities

- Ordinary supernatural enemies.
- Hollows.
- Specialized NPCs.
- Trainers.
- Trial enemies.
- Bosses.
- Summoned entities where appropriate.

Structures

- Ruins.
- Dungeons.
- Temples.
- Trial arenas.
- Discipline-specific structures.
- Important supernatural locations.

Materials

- Elemental gems.
- Spiritual materials.
- Enemy drops.
- Boss materials.
- Ritual components.
- Specialized crafting materials.

Dimensions

- Relevant vanilla dimensions.
- Custom dimensions.
- Spiritual realms.
- Existing temporary or specialized dimensions where appropriate.

Artifacts

- Accessories.
- Relics.
- Spiritual weapons.
- Unique progression items.
- Medallions.

[T02-P0087]
- Other meaningful supernatural objects.

Phenomena

- Supernatural environmental events.
- Spiritual anomalies.
- Dimensional disturbances.
- Special weather-related events.
- Existing world events.
- Unusual supernatural interactions.

Only create entries for actual implemented content.

Do not invent entities, structures, events or materials merely to populate an Archive category.

69. Archive overview
The Archive landing page should display:

- Total discovered entries.
- Total obtainable entries.
- Completion percentage.
- Individual category completion.
- Recently discovered entries.
- Favorite entries.
- Search field.
- Category filters.

Each category should display:

Discovered entries / Total obtainable entries.

Use the existing registry and Archive definitions to calculate totals dynamically.

Do not hardcode totals.

Support newly registered content without requiring a redesign of the Archive.

70. Archive entry presentation
Each entry should have a dedicated information page.

Where applicable, display:

- Entry name.

[T02-P0088]
- Category.
- Discipline association.
- Discovery status.
- Original icon or model preview.
- Description.
- Relevant gameplay information.
- Associated locations.
- Associated materials.
- Associated techniques.
- Associated quests.
- Associated trials.
- Related Archive entries.
- Relevant Codex links.

Use the Matrix's existing theme system.

Display discipline-specific accents where appropriate.

Do not duplicate entire Codex pages inside the Archive.

Instead, provide direct navigation to the relevant Codex entry.

71. Entity records
Entity records should display supported information such as:

- Entity name.
- Three-dimensional model preview.
- Classification.
- Associated discipline.
- Health.
- Existing combat abilities.
- Known spawn environments.
- Associated structures.
- Existing drops.
- Encounter information.
- Associated progression.
- Relevant trial information.

Use actual entity definitions and gameplay configuration.

Do not invent health values, drop rates or spawn conditions.

Where an entity has multiple variants, display those variants within the same record or separate
records according to their actual implementation.

[T02-P0089]
72. Structure records
Structure records should display:

- Structure name.
- Associated dimension.
- Relevant biome or environmental conditions.
- Structure description.
- Associated discipline.
- Inhabitants.
- Associated trials.
- Associated bosses.
- Relevant materials.
- Associated progression rewards.

Where supported, include an original structure illustration or preview.

Do not automatically reveal undiscovered structure coordinates.

Preserve the importance of exploration and existing structure-locating mechanics.

If discovered coordinates are recorded, they must originate from actual player discoveries rather
than unrestricted world-generation searches.

73. Material records
Material records should display:

- Item name.
- Actual item texture.
- Material category.
- Associated discipline.
- Acquisition sources.
- Relevant dimensions.
- Relevant entities or structures.
- Associated techniques.
- Associated progression.

Examples include Fire Gems, Water Gems, Thunder Gems, Spirit Gems, Menos Cores, Espada
Crests and other implemented materials.

Do not implement a complete recipe viewer.

JEI remains responsible for recipe browsing and ingredient usage information.

[T02-P0090]
74. Dimension records
Dimension records should display:

- Dimension name.
- Environmental description.
- Existing entry methods.
- Existing exit methods.
- Relevant inhabitants.
- Relevant structures.
- Relevant materials.
- Associated progression.
- Existing environmental restrictions.

Examples may include the Overworld, Nether, End, Hueco Mundo, Namek and Inner World
where implemented.

Do not reveal inaccessible dimensions or their complete acquisition secrets prematurely.

75. Artifact records
Artifact records should document meaningful supernatural objects.

Display:

- Item name.
- Item appearance.
- Artifact category.
- Associated discipline.
- Acquisition information.
- Existing effects.
- Associated techniques.
- Existing equipment requirements.
- Discovery status.

Distinguish discovery from physical ownership.

An Archive entry does not grant the item.

The Archive must not duplicate the physical storage functionality of the Accessories and Relics
sections.

76. Phenomena records

[T02-P0091]
Phenomena records should document existing supernatural events and unusual world
interactions.

Display:

- Event name.
- Description.
- Associated dimension or environment.
- Known triggering conditions.
- Associated discipline.
- Relevant progression.
- Associated effects.

Only include actual implemented phenomena.

Do not introduce new world events as part of the Archive implementation.

77. Archive discovery system
Archive entries should unlock through actual player interactions.

Recommended discovery triggers:

                       Category             Discovery trigger
                     Entity     Valid encounter with the entity
                     Structure  Valid discovery or entry into the structure
                     Material   Obtain the material
                     Dimension Enter the dimension
                     Artifact   Obtain or identify the artifact
                     Phenomeno
                                Experience the associated event
                     n

Implement discovery tracking on the server.

Use stable Archive entry identifiers.

Discovery must be persistent per player.

Repeated encounters must not repeatedly unlock the same entry.

Avoid expensive continuous world scanning.

Prefer existing gameplay events and bounded discovery checks.

[T02-P0092]
Define valid entity encounter conditions so entries are not unlocked merely because an entity
exists somewhere in a loaded chunk.

Define valid structure discovery conditions using the actual world-generation and structure
systems.

78. Archive spoiler protection
Undiscovered Archive entries should not automatically reveal every piece of information.

Support configurable presentation modes:

Discovery mode

Undiscovered entries appear as unknown records or silhouettes.

Display limited discovery hints where appropriate.

Open knowledge mode

Display general information about obtainable entries while retaining discovery completion
tracking.

Allow players or servers to configure the appropriate spoiler policy.

Do not hide information necessary for basic technique acquisition.

The Veil Codex must remain capable of explaining legitimate progression requirements.

79. Archive navigation
Support:

- Searching entries.
- Filtering by category.
- Filtering by discipline.
- Filtering by discovery status.
- Favoriting entries.
- Viewing recently discovered entries.
- Opening related entries.
- Opening associated Codex nodes.
- Opening associated quest information.
- Viewing relevant item information.

[T02-P0093]
Preserve selected entries and scroll position when navigating between the Archive and other
Matrix sections.

80. Archive notifications
Add a dedicated notification category for newly discovered Archive entries.

Notification heading:

SYSTEM // ARCHIVE UPDATED

Display:

- Entry icon.
- Entry name.
- Entry category.
- Discipline accent where applicable.
- Discovery confirmation.

Examples:

Menos Grande

ENTITY RECORD ADDED

Las Noches

STRUCTURE RECORD ADDED

Fire Gem

MATERIAL RECORD ADDED

Hueco Mundo

DIMENSION RECORD ADDED

Use a suggested default duration of approximately three seconds.

Allow Archive notifications to be configured independently.

81. Archive notification aggregation
Archive discovery notifications must not overwhelm the player.

When multiple entries are discovered within a short period, aggregate them into one notification.

[T02-P0094]
Example:

SYSTEM // ARCHIVE UPDATED

4 new records discovered.

2 Materials

1 Entity

1 Structure

Allow the player to open the Archive's recently discovered view from the notification where
appropriate.

Only generate discovery notifications when a record is first unlocked.

Do not repeat notifications after reconnecting, changing dimensions or encountering previously
discovered content.

Record significant Archive discoveries in the Matrix History section.

82. Titles and Achievements
Introduce a dedicated Matrix section named Titles & Achievements.

Achievements recognize meaningful accomplishments throughout Veilbound.

Titles are cosmetic rewards associated with selected achievements.

Titles must not provide:

- Damage bonuses.
- Cooldown reductions.
- Resource generation.
- Defensive bonuses.
- Additional technique slots.
- Increased mastery gain.
- Other gameplay advantages.

The system should provide long-term collection and completion goals without introducing
additional power creep.

83. Achievement categories

[T02-P0095]
Organize achievements into categories.

General Progression

- First technique acquired.
- Technique mastery milestones.
- Multiple disciplines discovered.
- Total technique acquisition milestones.

Discipline Progression

- Individual discipline discovery.
- Advanced technique acquisition.
- Awakening acquisition.
- Permanent evolution acquisition.
- Discipline completion.

Mastery

- First perfected technique.
- Multiple perfected techniques.
- Individual discipline mastery completion.
- Global mastery completion.

Exploration

- Structure discoveries.
- Dimension discoveries.
- Archive completion milestones.
- Relevant supernatural phenomena.

Encounters

- Trial completion.
- Boss encounters.
- Significant quest completion.

Collection

- Relic discoveries.
- Accessory discoveries.
- Artifact collection.
- Archive completion.

[T02-P0096]
Special Achievements

- Existing unusual progression milestones.
- Hidden achievements.
- Particularly difficult accomplishments.

Achievement definitions must reference actual implemented gameplay conditions.

Do not introduce unnecessary repetitive grinding requirements solely to increase achievement
counts.

84. Achievement presentation
The Titles & Achievements section should display:

- Total achievements completed.
- Total obtainable achievements.
- Total titles unlocked.
- Total obtainable titles.
- Achievement categories.
- Achievement descriptions.
- Completion requirements.
- Current progress.
- Associated title rewards.
- Completion timestamps where supported.

Distinguish:

- Locked achievements.
- In-progress achievements.
- Completed achievements.
- Hidden achievements.

Hidden achievements should reveal their information after completion.

Use the existing Minecraft advancement system where appropriate.

Avoid duplicating advancement tracking unnecessarily.

85. Title definitions
Each title definition should contain:

- Stable title identifier.
- Display name.

[T02-P0097]
- Description.
- Rarity.
- Associated achievement.
- Unlock condition.
- Display color.
- Optional original icon.
- Hidden or visible status.

Title unlocks must be permanent unless an explicit administrative operation removes them.

Changing equipped titles must not affect the associated achievement.

Titles should be data-driven where practical.

Adding a new discipline should allow new titles to be registered without rewriting the title
interface.

86. Initial discipline titles
Implement the following title concepts using actual progression conditions.

                    Title                         Unlock condition
         Veil Initiate        Acquire the first technique
         Ember Initiate       Acquire the first Fire technique
         Infernal Monarch     Obtain Black Flame
         Sovereign of the
                              Obtain Tempest Sovereign
         Skies
         Primordial Sovereign Obtain Primordial Tide
                              Perfect all mastery-capable Water and Steam
         Master of the Tide
                              techniques
         Earthshaper          Complete Earth progression
         Thunder Incarnate    Complete Lightning progression
         Crimson Centipede Obtain the Centipede evolution
         The Honored One      Complete Curse progression
         Lord of Hollows      Complete Hollow progression
         The Blade Is Me      Complete Soul Reaper progression
         Lost Agent           Complete Fullbring progression
         Divine Archer        Obtain Vollständig
         Legendary Warrior    Obtain Legendary Super Saiyan
         Beyond Instinct      Obtain Ultra Instinct
         Gravity Sovereign    Obtain Sovereign of Gravity
         Beyond Time          Complete Temporal progression

[T02-P0098]
          Perfect Susanoo         Unlock Susanoo Stage V
          Archivist               Complete the Veil Archive
          Relic Collector         Discover every obtainable relic
          The Perfected           Perfect every obtainable mastery-capable technique

Use the actual registered names and progression identifiers.

These titles must not introduce new abilities, forms, requirements or progression stages.

For example, The Blade Is Me must reference the final Soul Reaper restoration milestone
established by the revised Soul Reaper specification.

Do not reintroduce Thousand-Year Blood War Soul Reaper progression to accommodate a title.

87. Title rarity
Introduce cosmetic title rarity classifications.

                                                   Default
                                         Rarity
                                                    color
                                      Common Silver-gray
                                      Uncommon Emerald
                                                Sapphire
                                      Rare
                                                blue
                                      Epic      Amethyst
                                      Legendary Gold
                                      Mythic    Crimson

Rarity represents achievement difficulty and significance.

Rarity is not randomized.

Do not introduce randomized title drops, loot boxes or title rerolls.

Suggested examples:

- Veil Initiate: Common.
- Ember Initiate: Uncommon.
- Earthshaper: Rare.
- Infernal Monarch: Epic.
- Beyond Instinct: Legendary.
- The Perfected: Mythic.

Assign remaining title rarities according to their actual acquisition difficulty.

[T02-P0099]
Keep rarity colors independent of the player's selected Matrix theme.

Maintain readable contrast and accessibility.

88. Title equipment
Players must be able to equip and unequip unlocked titles through the Matrix.

Allow one active title at a time.

Provide:

- Unlocked title list.
- Locked title list.
- Search.
- Rarity filters.
- Discipline filters.
- Favorite titles.
- Selected title information.
- Equip button.
- Unequip button.
- Live display preview.

Equipping a title must not consume an item or occupy an accessory slot.

Titles are persistent cosmetic unlocks, not physical items.

89. Prefix and suffix placement
Allow players to choose whether their equipped title appears before or after their username.

Prefix example

[Infernal Monarch] Player

Suffix example

Player [Infernal Monarch]

The selected placement should apply consistently to enabled title display locations.

Provide a live preview within the Titles & Achievements section.

Persist the selected placement.

[T02-P0100]
Allow the player to change placement freely without affecting title ownership.

90. Title display locations
Allow independently configurable title visibility in:

- Above-character nameplates.
- Chat messages.
- Multiplayer player list.
- Matrix Overview.
- Supported multiplayer profile interfaces.

Players should be able to disable individual display locations.

Title presentation should respect server configuration.

Do not modify the player's actual Minecraft username, UUID, authentication identity or
command identity.

Titles are visual decorations applied to supported display components.

91. Multiplayer title compatibility
Title ownership and equipped title state must be server-authoritative.

Synchronize relevant title presentation data to other players.

Preserve compatibility with:

- Vanilla player names.
- Scoreboard teams.
- Existing team prefixes and suffixes.
- Chat formatting.
- Multiplayer permissions.
- Existing nickname systems where possible.
- Other compatible name-decoration mods.

Do not overwrite existing scoreboard teams merely to display titles.

Do not alter signed chat message content.

Use appropriate display decoration mechanisms for the actual Minecraft and NeoForge version.

If compatibility conflicts exist, provide configurable display options and report the limitations.

[T02-P0101]
92. Title and achievement notifications
Add two dedicated notification categories.

Achievement Completed

SYSTEM // ACHIEVEMENT COMPLETE

Display:

- Achievement icon.
- Achievement name.
- Completed requirement.
- Associated reward where applicable.

Title Acquired

SYSTEM // TITLE ACQUIRED

Display:

- Title name.
- Title rarity.
- Title color.
- Associated achievement.
- Confirmation that the title is available in the Matrix.

Example:

SYSTEM // TITLE ACQUIRED

Infernal Monarch

EPIC

Obtained Black Flame.

Title available in the Veil Matrix.

Use a suggested default duration of four seconds for ordinary achievements and five seconds
for title acquisitions.

Major Mythic title acquisitions may use a more elaborate presentation while respecting
accessibility settings.

[T02-P0102]
93. Notification consolidation
Integrate Archive, achievement and title notifications into the existing unified notification
architecture.

A single progression event may unlock:

- A technique.
- An evolution.
- An achievement.
- A title.
- An Archive record.
- A discipline completion milestone.

Do not display six competing large notifications simultaneously.

Use notification priorities, grouping and sequential presentation.

Where appropriate, combine related achievements and titles into a single major notification.

Example:

SYSTEM // EVOLUTION UNLOCKED

Black Flame

Permanent evolution acquired.

TITLE ACQUIRED

Infernal Monarch

Record each actual event independently in History while presenting a concise combined
notification to the player.

94. History expansion
Expand the History section to include:

- Archive discoveries.
- Achievement completions.
- Title acquisitions.
- Existing technique acquisitions.
- Mastery advancements.
- Awakening unlocks.

[T02-P0103]
- Permanent evolutions.
- Quest completions.
- Trial completions.
- Relic discoveries.
- Binding Vow events.
- Discipline completion.

Provide relevant category filters.

Keep history bounded.

Do not use History as an authoritative source of item ownership or progression rewards.

Deleting or clearing a History entry must not remove the corresponding achievement, title or
Archive discovery.

95. Overview integration
Update the Matrix Overview to display the player's equipped title.

Respect the selected prefix or suffix placement.

Additional summary information may include:

- Achievements completed / Total achievements.
- Titles unlocked / Total titles.
- Archive entries discovered / Total Archive entries.

Retain the two primary technique counters:

- Techniques Learned / Total Techniques.
- Techniques Perfected / Total Techniques.

Do not introduce individual discipline progression bars, acquisition paths or pinned objectives
into the Overview.

Keep detailed progression information within the Codex, Archive and Quests sections.

96. JEI integration and recipe presentation
Do not implement a standalone recipe viewer within the Matrix.

JEI remains responsible for:

- Crafting recipe browsing.

[T02-P0104]
- Ingredient usage browsing.
- Recipe category presentation.
- Standard recipe transfer functionality where supported.

The Veil Codex must continue displaying actual technique acquisition requirements.

The Veil Archive may display material acquisition sources.

Neither section needs to reproduce complete crafting grids.

Where supported, provide optional JEI integration that allows players to:

- Open recipes for a selected Technique Fragment.
- Open recipes for a selected material.
- Open item usage information.
- Navigate from relevant Archive entries to JEI.

Veilbound must remain functional without JEI installed.

Do not make JEI a mandatory dependency solely for interface integration.

Do not introduce remote crafting through the Matrix.

97. Updated Matrix navigation
The final unified navigation structure becomes:

Player

- Overview.
- Techniques.
- Loadouts.
- Passives.
- Forms.
- Binding Vows.
- Titles & Achievements.

Equipment

- Accessories.
- Relics.

Knowledge & Progression

- Veil Codex.

[T02-P0105]
- Veil Archive.
- Rituals.
- Quests.

System

- History.
- Settings.

Integrate the new sections into the existing Matrix shell.

Do not create disconnected standalone interfaces for the Archive or Titles & Achievements.

Existing navigation, theme settings and accessibility options must apply consistently.

98. Expanded persistence
Extend persistent player data to support:

- Matrix initialization state.
- Discovered Archive entry identifiers.
- Completed achievement identifiers.
- Unlocked title identifiers.
- Equipped title identifier.
- Title prefix or suffix preference.
- Relevant title visibility preferences.
- Favorite Archive entries.
- Favorite titles.
- Significant discovery history.

Use versioned data.

Use stable identifiers rather than localized display names.

Preserve progression through death, reconnecting, dimension changes and server restarts.

Do not store unnecessary duplicate copies of authoritative gameplay information.

99. Existing player migration
The rebrand must support existing survival worlds.

Existing scroll items must automatically display their new Technique Fragment names and
appearances without requiring players to craft replacements.

[T02-P0106]
Preserve:

- Existing item stacks.
- Existing item components.
- Existing recipes.
- Existing learned techniques.
- Existing mastery.
- Existing progression.
- Existing equipment.
- Existing Binding Vows.
- Existing ritual discoveries.
- Existing quest completion.
- Existing trial completion.

Where achievements and titles can be derived from existing authoritative progression, grant
them retroactively.

Examples:

- A player who already possesses Black Flame should qualify for Infernal Monarch.
- A player who has already completed Hollow progression should qualify for Lord of
      Hollows.
- A player with existing perfected techniques should receive applicable mastery
      achievements.

Do not invent historical Archive discoveries that cannot be verified.

Use existing recorded discoveries, owned items and progression evidence where available.

Do not generate dozens of individual notifications during migration.

Provide a single migration summary where appropriate.

100. Completion handling when new content is added
The Archive, achievements and title systems must support future Veilbound updates.

When new techniques, Archive records or relics are introduced:

- Update total obtainable counts dynamically.
- Preserve existing unlocked titles.
- Preserve completed achievements.
- Preserve discovered Archive records.

[T02-P0107]
- Preserve historical completion events.
- Recalculate current completion percentages.

Previously earned completion titles must not be revoked merely because new content is added.

Distinguish historical achievement completion from current registry completion.

For example, a player who earned The Perfected before a new discipline was introduced retains
the title, even if their current technique completion percentage is no longer 100%.

Do not repeatedly grant the same title when the player completes newly introduced content.

101. Expanded implementation timing
Integrate these changes into the overall overhaul in the following order.

Master Integration

- Standardize player-facing terminology.
- Preserve existing internal identifiers.
- Establish shared achievement definitions.
- Establish shared Archive definitions.
- Establish title definitions.
- Establish discovery and progression event hooks.
- Establish persistent data requirements.

Individual discipline overhauls

For each discipline:

- Replace ordinary scroll presentation with Technique Fragments.
- Create discipline-specific fragment textures.
- Create technique-specific symbols.
- Register relevant Archive entries.
- Register relevant achievements.
- Register relevant titles.
- Connect unlock and discovery conditions to actual gameplay events.
- Verify that acquisition and mastery mechanics remain unchanged by the rebrand.

Veil Matrix overhaul

- Implement Matrix initialization presentation.
- Implement fragment assimilation presentation.
- Implement Veil Archive.
- Implement Titles & Achievements.

[T02-P0108]
- Implement title equipment.
- Implement prefix and suffix placement.
- Implement title display locations.
- Implement Archive notifications.
- Implement achievement notifications.
- Implement title notifications.
- Integrate the new information into Overview and History.

Final integration

- Implement optional JEI compatibility.
- Test migration.
- Test multiplayer title formatting.
- Test Archive discovery accuracy.
- Test achievement unlock accuracy.
- Test notification aggregation.
- Test all fragment textures.
- Test performance and accessibility.
- Verify completion counters across all disciplines.

> Manual acceptance/report section relocated to `manual/02-veil-matrix.md`. All functional conditions still apply; AGENTS.md controls who verifies them.
