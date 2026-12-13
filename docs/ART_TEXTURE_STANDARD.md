# Veilbound — Texture resolution and pixel-art standard

Approved by the user on 2026-12-11. Applies to all disciplines and future artwork production and corrections. This is an art-direction requirement, not a gameplay change.

## Native resolution

| Asset | Standard |
| --- | --- |
| Ordinary blocks, utility blocks, torches, lanterns, ritual components | 16×16 per block face or tile |
| Ordinary inventory icons, ingredients, fragments | 16×16 |
| Detailed inventory icons | 32×32 maximum; only when readability benefits |
| Masks (including Hollow Mask), accessories, relics, custom equipment | 32×32 default |
| Armor, Fullbring, Shikai/Bankai and custom weapon skins | 32×32 default; up to 64×64 for complex models |
| Complex transformations, Vasto Lorde, bosses, summons, Susanoo | 64×64 maximum; use 32×32 when sufficient |
| Authored VFX sprites and individual animation frames | 16×16, 32×32 or 64×64, according to readability |

**64×64 is the hard ceiling for any individual authored texture tile, sprite, frame or model texture region.** Do not use 128×128 or 256×256 authored detail as a shortcut for model complexity. A larger packed atlas or animation strip may only assemble compliant regions/frames, not increase their native detail; engine-managed atlases, framebuffer resolution and mathematical procedural geometry/GLSL are not texture-art resolution. This packing interpretation preserves existing Minecraft UV/animation infrastructure. Do not upscale a low-resolution source to claim extra detail.

## Art direction and implementation

- Keep vanilla-compatible pixel density and hard, deliberate texel edges. Use nearest-neighbor sampling for pixel artwork, no unintended bilinear smoothing or painted gradients; shader-generated energy materials retain their existing approved rendering behavior.
- Use limited purposeful palettes, clustered highlights, stepped shading, readable silhouettes and intentional transparent gaps. Choose the lowest effective resolution; increased resolution is not itself an improvement.
- Maintain consistent perceived pixel density across adjacent surfaces and equipment. For large physical forms use coherent UV islands, geometry, material separation and silhouette rather than excessively high-resolution artwork. Preserve the established Divergent Fist visual floor, animated GLSL, emissivity and art-driven hybrid energy effects. The resolution cap does not reduce mesh detail, animation quality, or shader complexity.
- Mastery changes that affect appearance should have distinct authored geometry/coverage/art as appropriate; avoid uniform crop, stretch or recolor placeholders. Hollow Mask remains five native 32×32 mastery textures, progressively reconstructing from shattered fragments.
- Preserve stable IDs, UV compatibility, save data, progression and unspecified gameplay.
- Apply immediately to new and revised assets. Existing oversized artwork is not certified compliant and should be inspected and deliberately reauthored as affected features are revised; no indiscriminate resize or removal of accepted visuals.
- Review actual PNG dimensions, frame/tile dimensions and UV density when adding or replacing art. Inspect near and far gameplay appearance, transparency, filtering and model fit; record source, build and manual acceptance separately.

This amendment supersedes older recommendations for 128×128 or larger individual artwork. No higher individual texture resolution is authorized without a subsequent explicit user decision.

## Physical inventory and world art — 2026-12-12

Ordinary items, armor and world blocks must read as Minecraft pixel art rather than ability VFX. Celestial armor uses original vanilla-like silhouettes with localized material accents; preserve wearable UV layouts, material identity and vanilla armor behavior. Do not use rarity color to repaint armor. Ores retain the visual host of their actual configured feature: stone, deepslate, netherrack, packed ice, calcite or end stone; lava ore uses netherrack appearance as a compromise for its three Nether substrates. Mineral deposits are irregular, restrained clusters; avoid full-block luminous patterns and uniform repeating symbols. Match ore and processed-material palettes; keep Nether and planetary substrates distinct. Preserve magical utility-block function/state cues and existing high-quality unique relic silhouettes. This standard does not flatten or limit ability VFX beyond their existing engine rules. The physical world resource generator produces 16x16 replacements during processResources; the legacy source PNGs remain as fallback source assets and are not the packaged revisions.

### Correction — actual vanilla physical textures (2026-12-12)
The earlier original-look approximation is superseded for ores and armor. Use the actual vanilla Minecraft 26.2 host block pixels under ore deposits, and actual vanilla iron armor inventory and wearable pixels as the recoloring base. Preserve the exact alpha/silhouette and UV coverage; no reconstructed masks or synthetic host noise. Localized accents must not obscure vanilla shading. The build resolves the client from official version metadata with size/SHA-1 verification, or accepts a local client JAR via `-PveilVanillaClientJar=...`. Ability shader materials remain separate.

### Preset technique icons
Every occupied ability slot, including alternate bindings and saved loadout previews, uses the technique's own fragment item model. New standalone glyphs are mounted on faceted 32px crystals at resource-processing time, preserving the original rune and discipline color. Legacy atlas-backed fragments are unchanged. No gameplay or acquisition changes are part of this UI/art correction.
