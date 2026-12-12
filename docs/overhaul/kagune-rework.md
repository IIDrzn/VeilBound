# Kaneki-inspired Kagune rework

This specification supersedes the appendage-count and M5 visual-exemption portions of the older Blood overhaul. It does not replace Blood Vitality or introduce universal energy.

## First source pass
- Preserve BLOOD_TENDRILS and CENTIPEDE IDs, unlocks, mastery, existing damage budgets and trial.
- Blood Tendrils: M1 two limbs, M2+ four. Centipede: M1 one segmented limb, M2+ two; M4 alternate manifests two segmented limbs plus four ordinary tendrils. Existing M5 players retain the alternate.
- Sanity = 100 - mental drain. Drain accrues every second while manifested, persists across casts/logout, recovers while not manifested at three points per second. Mastery reduces accrual; 100 ends the form. Rates are provisional. Water tentacles are excluded.
- Tracking packets carry anatomy, drain and elapsed manifestation time. Client mesh deformation and screen grading consume the same drain state; screen intensity respects existing client options. Protocol revision 97 requires matching client/server.
- Staggered appendage growth and retraction are source-level geometry animation, not completed unique player summon poses.

## Remaining
- Independently selectable unlocked anatomy stages, Black Reaper, One-Eyed King, Post-Dragon, unique summon/retraction poses, procedural mask/material variations, VeilFX phase and sanity preview editing, optional audio, balance and accessibility tuning.
- Dragon/Supreme Evolution requires separate approval.
- Compile, verify M1/M2/M4/M5 migration, local/remote tracking, death/logout/transfer, first-person guard counts, summon/retraction, no water regression and screen-effect settings in-game. Source commit is not runtime evidence.
