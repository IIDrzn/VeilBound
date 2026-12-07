# External animation backend retired in 0.75.15

Veilbound no longer declares or loads Player Animation Library, Player Animation Library More Rotation, or the embedded Bendable Cuboids dependency. Native procedural pose handling and the existing authored animation data remain. The former bridge is a no-op internal compatibility surface. Attachment frames now capture immutable native rubber profiles only. External joint and sword grip integration is disabled.

Development: Gradle no longer adds either Modrinth dependency. If manually copied into run-26.2/mods or a normal instance's mods folder, move both PAL jars and any separately installed Bendable Cuboids jar out of that instance for a clean test. Do not remove unrelated mods or saves. Compare the same Gum-Gum skills and Gear Fourth from all camera angles with 0.75.14, checking latest.log for loaded mods. The native rubber renderer is unchanged in this isolation checkpoint. Compilation and visual confirmation remain required.
