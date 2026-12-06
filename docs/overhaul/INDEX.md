# Veilbound implementation index — Overhaul I

Read `SHARED_STANDARDS.md` once per context. Start with the repository’s existing active-phase checkpoint. All 20 tabs use the same workflow; do not restart completed work. Full source is in `../overhaul/`, final decisions in `../decisions.md`. The original PDF/page IDs remain authoritative.

| Phase | Working document | Focused production profiles | Manual checks |
|---|---|---|---|
| 01 | [01-master-integration.md](01-master-integration.md) · [locator](indexes/01-master-integration.md) | Use relevant shared standards / consolidated review | [manual](manual/01-master-integration.md) |
| 02 | [02-veil-matrix.md](02-veil-matrix.md) · [locator](indexes/02-veil-matrix.md) | Use relevant shared standards / consolidated review | [manual](manual/02-veil-matrix.md) |
| 03 | [03-fire.md](03-fire.md) · [locator](indexes/03-fire.md) | [blueprints](blueprints/03-fire.md) | [manual](manual/03-fire.md) |
| 04 | [04-wind.md](04-wind.md) · [locator](indexes/04-wind.md) | [blueprints](blueprints/04-wind.md) | [manual](manual/04-wind.md) |
| 05 | [05-water-steam.md](05-water-steam.md) · [locator](indexes/05-water-steam.md) | [blueprints](blueprints/05-water-steam.md) | [manual](manual/05-water-steam.md) |
| 06 | [06-earth-lava-metal.md](06-earth-lava-metal.md) · [locator](indexes/06-earth-lava-metal.md) | [blueprints](blueprints/06-earth-lava-metal.md) | [manual](manual/06-earth-lava-metal.md) |
| 07 | [07-lightning.md](07-lightning.md) · [locator](indexes/07-lightning.md) | [blueprints](blueprints/07-lightning.md) | [manual](manual/07-lightning.md) |
| 08 | [08-blood.md](08-blood.md) · [locator](indexes/08-blood.md) | [blueprints](blueprints/08-blood.md) | [manual](manual/08-blood.md) |
| 09 | [09-curse.md](09-curse.md) · [locator](indexes/09-curse.md) | [blueprints](blueprints/09-curse.md) | [manual](manual/09-curse.md) |
| 10 | [10-hollow.md](10-hollow.md) · [locator](indexes/10-hollow.md) | [blueprints](blueprints/10-hollow.md) | [manual](manual/10-hollow.md) |
| 11 | [11-soul-reaper.md](11-soul-reaper.md) · [locator](indexes/11-soul-reaper.md) | [blueprints](blueprints/11-soul-reaper.md) | [manual](manual/11-soul-reaper.md) |
| 12 | [12-fullbring.md](12-fullbring.md) · [locator](indexes/12-fullbring.md) | [blueprints](blueprints/12-fullbring.md) | [manual](manual/12-fullbring.md) |
| 13 | [13-quincy.md](13-quincy.md) · [locator](indexes/13-quincy.md) | [blueprints](blueprints/13-quincy.md) | [manual](manual/13-quincy.md) |
| 14 | [14-ki.md](14-ki.md) · [locator](indexes/14-ki.md) | [blueprints](blueprints/14-ki.md) | [manual](manual/14-ki.md) |
| 15 | [15-gravity.md](15-gravity.md) · [locator](indexes/15-gravity.md) | [blueprints](blueprints/15-gravity.md) | [manual](manual/15-gravity.md) |
| 16 | [16-temporal.md](16-temporal.md) · [locator](indexes/16-temporal.md) | [blueprints](blueprints/16-temporal.md) | [manual](manual/16-temporal.md) |
| 17 | [17-sharingan.md](17-sharingan.md) · [locator](indexes/17-sharingan.md) | [blueprints](blueprints/17-sharingan.md) | [manual](manual/17-sharingan.md) |
| 18 | [18-npc-entities.md](18-npc-entities.md) · [locator](indexes/18-npc-entities.md) | Use relevant shared standards / consolidated review | [manual](manual/18-npc-entities.md) |
| 19 | [19-transformation-standards.md](19-transformation-standards.md) · [locator](indexes/19-transformation-standards.md) | Use relevant shared standards / consolidated review | [manual](manual/19-transformation-standards.md) |
| 20 | [20-technique-vfx-standards.md](20-technique-vfx-standards.md) · [locator](indexes/20-technique-vfx-standards.md) | Use relevant shared standards / consolidated review | Original source / user tests |

Use `REFERENCE_MAP.md` for shared technical sections and exact source IDs. The individual phase file may be read in targeted groups; maintain coverage of every required feature. Never use the locator alone as a complete spec.

## Precedence and dependencies
- Phase 2 Matrix before disciplines; automatic advancement once implementation complete.
- Global Steal removal and terminology/JEI/internal energy rules override stale individual wording.
- T11-AM01 Dangai/Mugetsu controls Soul Reaper and Fullbring recovery; Quincy independent.
- T14-AM01 Divine Ki and Rosé complete in Phase 14; only survival acquisition dependency T14-AM01-DEP01 deferred to Overhaul II Tab 12.
- Temporal existing VFX preservation controls until any conflict resolved.
- Hollow/Gravity shared End-void discovery infrastructure: independent eligibility flags, one return teleport, implement necessary hooks without prematurely implementing future phases.
- All 18–20 production requirements applied in originating phases; consolidated review then final integration.
- Existing source changes, decisions, phase checkpoints and implementation status remain untouched.
