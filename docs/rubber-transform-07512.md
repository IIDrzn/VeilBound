# 0.75.12 — Rubber transform ownership

Reported after 0.75.11: stray layer during Pistol, Jet Stamp, Jet Gatling and Gear Third techniques; unwanted rear geometry in Gear Fourth.

Changes: immutable rubber profile now owns all three scale axes in final mesh-local units; native ModelPart scale is reset to one on suppressed parts, and the old scale-dependent shoulder translation is removed. Both skin and outer skin use the same profile. Accessory mapping is avatar-owned and shares that profile; native bends are not sampled for replacement parts. Corrected cap UV assignment. Temporarily removed Gear Fourth scarf to isolate rear geometry. No server mechanics, mastery, range or registry changes.

Source assertions and independent numerical tests of the equivalent longitudinal mapping (900 sampled intervals across scales 0.85, 1, 1.01, 2, 10, 70) passed: monotonicity, endpoints, junction continuity, and preservation of proximal/distal sections during extension. Java compilation and in-game rendering are unverified. Root cause of observed artifacts is not conclusively established. Check reported skills on classic/slim skins, overlay and accessories toggled, Gear Fourth idle from front/back, retraction to vanilla, perspective changes and multiple avatars.
