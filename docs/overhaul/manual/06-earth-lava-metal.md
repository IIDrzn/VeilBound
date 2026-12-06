# Tab 06 — Earth Lava Metal — manual acceptance reference

Original acceptance/reporting text retained for user testing and targeted developer checks. AGENTS.md supersedes workflow/reporting burdens, not functional or visual criteria.

[T06-P0361]
33. Testing Requirements
33.1 Material Availability
Test:

- Earth casting near Dirt.
- Earth casting near Stone.
- Earth casting near Cobblestone.
- Earth casting near Deepslate.
- Earth casting near Nether materials.
- Casting with inventory materials.
- Insufficient inventory materials.
- Environmental material priority.
- Geological Affinity cost reduction.
- Failed activation.
- Mixed inventory materials.
- Temporary construct exclusion.
- Material synchronization between clients.

33.2 Resource Processing
Test:

- Ore Extract on legitimate ore blocks.
- Ore Extract on eligible natural Stone.
- Ore Extract on protected blocks.
- Ore Extract on temporary constructs.
- Repeated extraction attempts.
- Fortune interaction.
- Mineral Affinity bonuses.
- Ore Smelt input consumption.
- Ore Smelt output generation.
- Prevention of duplicate resources.

33.3 Temporary Constructs

[T06-P0362]
Test:

- Earth Wall formation.
- Earth Wall expiration.
- Earth Prison formation.
- Stone Walk collision.
- Temporary Lava regions.
- Construct cleanup.
- Chunk unloading.
- Server restart.
- Block protection.
- Terrain restoration.
- No item drops.
- No permanent lava generation.

33.4 Summon Swords
Test:

- Initial activation.
- Environmental Metal sources.
- Iron Ingot consumption.
- Insufficient materials.
- Mastery-based sword counts.
- Suspended formation.
- Normal recast.
- Shift recast.
- Orbital consumption.
- Shared cooldown.
- Shared magical energy cost.
- Duplicate summon prevention.
- Owner death and logout.
- Multiplayer synchronization.

33.5 Passives
Test:

- Geological Affinity acquisition.
- Geological Affinity mastery.
- Material cost calculations.
- Stone Skin acquisition.
- Stone Skin activation on valid terrain.

[T06-P0363]
- Stone Skin deactivation when airborne.
- Defensive mastery credit.
- Mineral Affinity acquisition.
- Mining mastery credit.
- Extraction bonuses.
- Processing mastery credit.

33.6 Visual Validation
Compare every major Earth, Lava and Metal ability against Divergent Fist.

Test:

- Different Earth material textures.
- Resource-pack compatibility.
- First-person rendering.
- Third-person rendering.
- Geological formation animations.
- Fracture animation.
- Rock impact geometry.
- Molten internal material depth.
- Crust formation.
- Cooling animations.
- Floor Is Lava at maximum area.
- Multiple simultaneous sword formations.
- Multiple simultaneous temporary constructs.
- Reduced graphics settings.

### Custom construct materials

Add the source block to the data pack tag `maxmod:geological_materials`. Set its full block ID in either `constructs.customMaterial1` or `constructs.customMaterial2` in the server's `veilbound-earth.toml`. The first slot uses model index 15 and the second uses 16. Ship the full block and slab models in a resource pack by overriding `maxmod:block/geology_custom_15_false` and `maxmod:block/geology_custom_15_true`, or the equivalent names for slot 16. The default slot models use stone. Client model assets must be available to all players who should see the custom appearance.

- Cast a full wall and ramp with the tagged block. Check that both use the intended model and restore their original blocks after expiration.
- Use Lava Carve with the target material present and check that it spends no inventory blocks. Repeat with an eligible target outside the geology tag and with no nearby source to test the configured fallback cost.
- Test Floor Is Lava at the edge of a protected area and verify the surface returns to its prior state.
