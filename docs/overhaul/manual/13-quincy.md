# Tab 13 — Quincy — manual acceptance reference

Original acceptance/reporting text retained for user testing and targeted developer checks. AGENTS.md supersedes workflow/reporting burdens, not functional or visual criteria.

[T13-P0719]
64. Acceptance Tests — Ordinary Quincy
Verify:

- Numerical Reishi is completely removed.
- Existing ordinary magical energy functions correctly.
- First pendant equip unlocks Heilig Bogen.
- Arrow Rain shares Heilig Bogen mastery.
- Hirenkyaku unlocks at Heilig Bogen M2.
- Hirenkyaku has independent mastery and cooldowns.
- Hirenkyaku respects movement collision.
- Trial I unlocks Blut Vene.
- Ransōtengai unlocks at the correct mastery requirements.
- Ransōtengai only mitigates qualifying movement penalties.
- Ransōtengai does not bypass Gravity or Temporal Magic.
- Ransōtengai threads follow animated joints.
- Trial II unlocks Blut Arterie.
- Trial III validates three ordinary active Quincy abilities at M3.
- Trial III unlocks Vollständig.
- Vollständig M3 unlocks Antithesis.
- Vollständig variants share ordinary mastery and cooldown identities.
- Five-arrow releases do not consume five Blut Arterie charges.
- Vollständig does not refill Hirenkyaku charges.
- Antithesis cannot recursively reverse damage.
- Transformation duration and upkeep scaling function correctly.
- All Quincy VFX render correctly in multiplayer.

65. Acceptance Tests — Bankai Capture
Verify:

- All four Bankai can be captured.
- Each Bankai validates its individual prerequisite.
- Capture fails at exactly 50% health.
- Capture succeeds below 50% health when eligible.
- Capture works when the NPC's Bankai is not actively deployed.
- Successful capture removes all target Soul Reaper powers.
- Failed capture does not consume the medallion.

[T13-P0720]
- Duplicate capture is prevented.
- Spiritual depletion persists through server restarts.
- Each medallion stores the correct Bankai identifier.
- Filled medallions are not consumed during ordinary use.

66. Acceptance Tests — Individual Bankai
Senbonzakura
Verify:

- Existing gameplay remains unchanged.
- Existing VFX remain unchanged.
- Right-click directly executes the original handler.
- No additional startup animation is introduced.
- Existing mastery is preserved.

Hihiō Zabimaru
Verify:

- Segmented serpent manifestation.
- Smooth idle and movement animation.
- Correct Serpent Strike reach.
- Correct Sweeping Strike coverage.
- Hikotsu Taihō unlocks at M3.
- M5 sweep becomes 360 degrees.
- M5 beam geometry increases correctly.
- Overlapping segments do not duplicate damage.
- Deactivation removes all owned effects.

Jakuhō Raikōben
Verify:

- Right-click executes the complete casting sequence.
- Manifestation follows the animated player arm.
- Ordinary energy is consumed once.
- Cooldown is applied once.

[T13-P0721]
- Mastery-dependent damage and radius are correct.
- M5 secondary wave shares the damage budget.
- Canceled casts do not generate mastery.
- Temporary movement restrictions are removed correctly.

Daiguren Hyōrinmaru
Verify:

- Wings, tail, claws and flowers manifest correctly.
- Flight functions correctly.
- Flight termination preserves unrelated flight abilities.
- Ice flowers represent actual remaining duration.
- Frozen Blade applies intended effects.
- Ryūsenka unlocks at M3.
- Ice Dragon geometry increases at M4.
- Sennen Hyōrō unlocks at M5.
- Alternate technique selection does not reset cooldowns.
- Boss crowd-control resistance is respected.
- Temporary crystalline formations clean up correctly.

67. Acceptance Tests — Shared Systems
Verify:

- Independent mastery for every Bankai.
- Duplicate medallions share cooldowns.
- Trading does not transfer mastery.
- Main-hand and offhand interactions cannot duplicate casts.
- Only one sustained stolen Bankai remains active.
- Hollowfication compatibility functions correctly.
- Vollständig does not enhance stolen Bankai.
- Stolen Bankai do not advance ordinary Quincy progression.
- Invalid Bankai identifiers cannot execute arbitrary abilities.
- Death, logout and dimension changes clean up manifestations.
- Existing Soul Reaper convergence requirements remain functional.
- Existing unrelated disciplines remain unaffected.
- Migration cannot duplicate rewards.
- Multiplayer procedural visuals remain synchronized.

[T13-P0722]
