# Approved artwork integration

All five distinct clean background scenes, 13 item sprites, four matching bins and the Clean Arcade UI family are bundled resources. Items use 112px source canvases and bins 144px. Images preserve aspect ratio with smoothing off; native art enlarges at whole-number scale where it fits and can shrink to remain inside a narrow lane.

The item caption follows the sprite, prefers its right and flips left near the edge. Short names are presentation-only: Clean bottle, Snack wrapper, Clean can, Clean cardboard, Clean newspaper, Dry leaves, Vegetable scraps, Used coffee grounds, Broken cup, Used rechargeable battery, Broken phone and Contaminated dressing. Full names remain in accessible labels, console, mistake review and educational content. Categories and sorting rules have not changed.

## Cleanup artwork

The five backgrounds are clean bases. `litter.properties` supplies 16 normalized sprite positions per scene, arranged in four removable groups matching the existing quarter-stage cleanup. Only ordinary litter is displayed on the ground; clinical dressings and batteries are not casually scattered around the hospital. Beach placement stays on dry sand rather than the water. Each setting has its own coordinates and item pool.

SceneScenery draws background and litter together using one aspect-preserving cover transform. Review scenes are 16:9 and show the whole background; differently shaped gameplay surfaces crop around center. The same renderer handles gameplay, Before/After, first-clear celebrations and Infinite incoming scenes. Clean backgrounds are never modified or independently saved as dirty duplicates. The old School-only geometry renderer was removed.

## UI family

Bundled heart, Pause, Slow Motion, Shield and Double Points PNGs replace earlier sample icons. The bin symbols are part of their PNG artwork; category text remains live and each bin retains its full accessible category label. Eight-pixel nine-slice frames are used by shared buttons, cards, overlays, HUD and the solid footer. Button states retain stable padding. Pixelify Sans is bundled for headings, buttons, bin labels and counters; longer copy keeps the existing readable system font.

The falling-board backing now uses centrally fixed 75% navy alpha (GameScreen.BOARD_BACKING_ALPHA). HUD, item caption, category plates and footer retain opaque backings. Feedback and control hints remain readable against every palette. On-screen Left/Right/Drop buttons and fresh-key handling remain; their 52px minimum heights prevent glyph clipping at the minimum window size. Existing pause/game-over overlays and navigation actions are retained. No settings or audio functionality was added merely because spare icons were available.

## Verification

GUI smoke checks cover screens, keyboard input, focus pause, minimum/large sizing, effects and seven Infinite cleanup cycles. CleanupRenderingTest now checks all five settings at three sizes, verifies image and litter availability, and compares repeated dirty/clean review and celebration rendering within the frame. Run both GUI suites with `-DreuseForks=false` because each owns a JavaFX toolkit lifetime.

Automated captures are in `docs/screenshots/approved-art/` and `docs/screenshots/approved-art/cleanup/`. Physical held-key behavior, school-PC display scaling and extended human visual/balance testing remain manual tasks. Asset sources and licenses are described in asset-credits.md. No saves were reset or artificially completed.
