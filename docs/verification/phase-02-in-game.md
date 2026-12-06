# Veil Matrix in-game test guide

Use Veilbound 0.63.0 with Minecraft Java 26.2 and NeoForge 26.2.0.95. Replace the older Veilbound JAR in the test profile. For multiplayer, use the same JAR on the server and both clients. Test progression in a fresh world and migration in a copy of an existing world.

## Survival progression and records

- [ ] Craft and assimilate Fireball. In the Veil Matrix, opened with **B** by default, confirm the technique appears in **Techniques**, the fragment is consumed, and **Overview** counts the unlock.
- [ ] Carry a Fire Gem in Survival. Open **Veil Archive** and confirm Fire Gem appears among Materials. Drop it or reconnect and confirm the record remains. Pick it up again and check that History has only one corresponding discovery.
- [ ] Open **Veil Archive** in Discovery Mode and check that undiscovered names are hidden. Switch to Open Knowledge and check that names can be browsed without granting discoveries.
- [ ] Learn your first technique and open **Titles**. Equip **Veil Initiate**, then switch between prefix and suffix. Check **Overview** and the multiplayer player list. Clear the title and confirm it can still be equipped.
- [ ] Complete a ritual or trial. Confirm its record appears in **History** and the corresponding Archive category. Reconnect and check persistence.

## Techniques and loadouts

- [ ] Open **Techniques → Loadouts · Active set**, and switch between **Set 1** and **Set 2**. Return to Techniques and check that the displayed set and assignments agree. Browse named saved copies with the arrows, then apply a copy to the active set.

- [ ] Right-click a learned technique to star it. Use the star filter under the technique list and clear it again. Check that unlearned techniques remain hidden.
- [ ] Drag a technique onto an empty cast slot and use its displayed keybind. Try dropping onto a vow-locked slot and check that its existing binding remains.
- [ ] Disable a learned toggleable passive. Save a named loadout with **Save with passives** selected, enable that passive, and apply the loadout. Confirm the passive returns to disabled and remains learned at its previous mastery.
- [ ] Save and apply a different loadout with **Save techniques only**. Confirm its bindings change while passives and active cooldowns retain their current values.

## Accessories, relics, and appearance

- [ ] Open **Accessories**, then deposit a Disgraced Mark using **Deposit**, Shift-click, or drag from the displayed inventory to a storage slot. Equip it from storage, then use **Store worn**. Verify the effect is enabled only while it occupies an existing accessory slot.
- [ ] Deposit a Garganta Seal under **Relics**. Confirm the Archive discovery record and the stored item count are separate. Withdraw the Seal, then check that it is back in the inventory.
- [ ] Store 19 separate eligible stacks, inspect page two, then close and reopen the Matrix. Rename an item first and make sure the tooltip keeps the name when moved.
- [ ] Fill the normal inventory before trying to withdraw a relic. The transfer should fail, leaving the relic in storage. Free one slot and retry.
- [ ] Leave items in both vaults, die in a test world with **Keep Inventory** off, and respawn. Check storage before collecting ordinary drops. Save, reload, and verify the same stored stacks are present.
- [ ] Set a custom palette and inspect controls under **Loadouts**, **Accessories**, **Relics**, **Binding Vows**, and **Settings**. Check text fields, sliders, hover states, and disabled controls.

## Codex, objectives, and HUD

- [ ] Open **Veil Codex**. Confirm the graph opens first. Pan, zoom, and open a technique. Scroll through its requirements and use **Path** to return.
- [ ] Pin an eligible technique in its Codex detail page. Open **Quests**, follow the pinned button back to the technique, and unpin it.
- [ ] Open **Settings → Combat HUD**. Preview Classic, Horizontal, Radial, Tactical, Minimal, and Split. Change one preset's spacing, size, opacity, and position. Switch to another preset and back, then reload the world to confirm settings are saved independently.
- [ ] Cast using the normal keys in Radial and Tactical. Confirm the spell icon and remaining cooldown correspond to the existing spell binding. Try the layout at your usual GUI scale.
- [ ] Switch **Notices** off and back on. Confirm the setting affects pop-up presentation only and History continues recording progression.

## Migration and multiplayer

- [ ] In a copied existing world, compare learned techniques, mastery, active cast set, named loadouts, accessories, and inventory before and after installing 0.63.0.
- [ ] Use two players. Have one discover a material and equip a title. Check that the other player's Archive and equipped title do not change.
- [ ] Repeat a claim, reconnect, and restart the server. Check for duplicate History entries and confirm the earned title and loadout still appear.
- [ ] Open the same vault on two clients. Deposit from one player and verify the other player's storage is independent. Try fast repeated transfers and check the total item count after reconnecting.

Current Phase 2 limitations and automated evidence are recorded in [phase-02.md](phase-02.md).
