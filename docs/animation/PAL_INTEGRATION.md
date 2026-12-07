# PAL combat backend (0.73.0)

Install matching NeoForge Minecraft 26.2 versions of:
- Player Animation Library 1.2.9: https://modrinth.com/mod/player-animation-library/version/HehiWi0E
- More Rotation 1.3.0: https://modrinth.com/mod/playeranimationlibrarymorerotation/version/XPKMqgiA (includes Bendable Cuboids)

Use both in the mods folder on client and server for the test configuration. Gradle includes both in development runs. Veilbound remains usable without the optional libraries; no separate installer or shaded JAR. Do not install a second Bendable Cuboids copy alongside the embedded one.

The existing authoritative StyleStrike packet triggers the local PAL controller for the represented avatar. No server damage or protocol changes. If the clip cannot start, the procedural renderer stays active. The first-person overlay stays native intentionally. PAL and the procedural style poses must not both own third-person rotation. The old rigid-limb third-person sweep is suppressed during PAL playback pending bend-socket migration; contact VFX are unaffected.

The JSON contains twelve editable Blockbench-compatible clips with new bend curves. Test each style and handedness, cancel mid-clip into guard/dodge, combo links, world change, armor/sleeves, slim skins, flight, remote players and absent dependencies. Check 0.72.52 SSJ and lock-on regression. Verify the shared PAL default controller with other animation mods. No build or in-game acceptance is claimed yet.

### 0.73.1 attachment repair
The combat bend curves now use native flat keyed vectors. Accessory and Blut Vein mesh vertices use the same native Bendable Cuboids deformation as the underlying skin, captured per avatar render-state. No library or missing native bend API uses the procedural fallback. Third-person specialized ability VFX remain a separate migration, and first-person continues to use native rigid rendering.

### 0.73.2 final native bend pass
The 12 style clips retain PAL whole-body poses; Veilbound explicitly applies correctly signed native bend angles after PlayerModel setup to the five skin parts and matching overlays. Accessories use the actual cuboid state. Check latest.log for "Veilbound native joint API resolved", "Veilbound final joint pass active", or missing cuboid warning. No changes to gameplay or dependencies. Compile and runtime verification pending.

### 0.74.0 combat authoring
See [COMBAT_AUTHORING.md](COMBAT_AUTHORING.md) for the reusable Blockbench project, metadata and exporter. The shared JSON now drives fallback rotations, native mesh bends, root motion, timing and markers. PAL's speed modifier uses the authoritative duration packet. Sword grip correction and bend-aware attached trails are implemented but not runtime-tested.
