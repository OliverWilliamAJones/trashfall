> Historical design notes. Current resources, names, typography and dimensions are documented in [approved artwork integration](approved-art-integration.md).

# School gameplay art sample

The School courtyard is an original code-drawn placeholder on a four-pixel grid: classroom wings, windows, trees, planters, benches and paving. `SchoolScenery.base` and `litter` are separate rendering passes, clipped to the scene bounds. The shared renderer serves School play, first-clear reveal, Before/After and Infinite. The other four settings keep their previous scenes.

Three original transparent pixel sprites represent banana peel, clean empty PET drink bottle and multilayer plastic snack wrapper. They do not encode category colors or change educational conditions. They render at integer 2× scale without smoothing; failed image loads and all other items retain neutral labeled tiles. Full item conditions remain in the reserved label above the board.

Four matched green/blue/gray/amber bin sprites render at integer 3× scale with JavaFX symbols and full accessible category labels. Destination and correction highlights remain lane-aligned. The art is authored with the checked-in geometry script, not collected from unverified packs. Existing Flatus icons remain the only external artwork; see [credits](asset-credits.md).

The bounded gameplay assembly now supports up to 1180 × 940 logical pixels to use more vertical space on large displays. A 244-pixel HUD uses larger values/labels while retaining all three fixed effect rows. The existing minimum window remains supported. Bin presentation reserves more height; normalized landing remains y=1 in the unchanged engine. Menus and educational content retain their previous styles.

## Verification

The existing engine/console/input regressions passed (76 tests). The real-window JavaFX test passed after updating its category-text selector for the new nested symbol and fixing minimum-size label height. Only the affected GUI test was repeated after visual changes. It retains the standard campaign, pause/focus/input, reviews, celebrations and Infinite cycle coverage; sample resource assertions check all three sprites, full accessible names, nearest-neighbor rendering and missing-item fallback.

Screenshots in [screenshots/gameplay-art-sample](screenshots/gameplay-art-sample/) show normal/minimum School, maximized School with three effects, pause, Before/After, and an Infinite transition involving School. The all-effects view is an in-memory School fixture with target 100/reward interval 1, not production level balancing. Screenshots were visually inspected; they are automated real-window captures, not a long manual play session.

Physical held-key behavior, school-PC display scaling and extended human art approval remain open. This sample deliberately leaves the other backgrounds and ten item sprites unfinished. Use the developer launcher to select School directly for review.
