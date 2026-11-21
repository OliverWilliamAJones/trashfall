# Menu and cleanup polish

Historical revision record. For current scoring, Infinite speed/mutation and bin cues see [1.2.4 rules](final-balance.md).

## Preservation audit

Started clean at `fd76014cc09d6c9a9e09c8804a3ddf9cb2902ed1` on feature/approved-art-integration, parent de7c649. No subsequent work was reset. The prior art integration changed no protected gameplay/input/persistence/dependency/script/educational files relative to de7c649. The task checkpoint is feature/checkpoint-before-menu-polish and the implementation branch is feature/menu-and-cleanup-polish.

[Protected hashes](audits/menu-polish-protected.json) record 146 starting SHA256 values: engine/model/storage/console, controller/FreshKeys/overlay, Maven files/wrapper, scripts, educational sources and all bundled artwork/font resources. Completion comparison matched every value. Normal save contents were not read or modified; source and package checks use memory engines or isolated paths. Existing local save paths and developer separation remain governed by the unchanged LaunchConfig/repositories.

## Presentation

- Six clean-scene cards reflow from three columns to two with scrolling and pinned Back. All cards retain actual availability/completion/best/unlock text. Focus outlines differ from completion text. Developer preview/access remains in a secondary section. Infinite's thumbnail combines existing scenes; it does not introduce new artwork.
- Four local help tabs preserve disposal qualifications, controls, retry/learning flow, existing reward durations and Infinite policies. Controls include readable key diagrams and the actual yellow-hazard bin. Reading areas scroll; body copy retains the system font.
- High Scores shows one filtered table. Levels select an individual standard board; Campaign and Infinite remain distinct. Full timestamps are available in date tooltips/accessibility text using ISO offsets plus zone IDs. Repository ordering and score policies are untouched.
- Learning renders all three facts verbatim beside the current clean scene when wide, or stacked/scrollable when narrow. Menu, conditional Review, View Cleanup and explicit Continue remain reachable outside the reading area, including Level 5.
- Cleanup uses a larger bounded landscape picture, Pixelify heading and thin steel frame. Before is initially selected; one ToggleGroup preserves target selection during wipes, keyboard focus and resizing. Existing dirty/clean caches, duration, Skip/first-clear guard and clock remain. Infinite transition choreography was not changed.

All six approved reference images and the handoff notes were inspected. Existing Clean Arcade frames, fonts, icons, bins, sprites and background resources are reused unchanged. Menus use a subdued neutral navy backdrop rather than a permanently Hospital-specific scene. The existing live TrashFall wordmark text remains; no wordmark PNG was found in the bundled resources or supplied kit filenames, and no replacement logo was invented.

## Board visibility

The only backing alpha is `GameScreen.BOARD_BACKING_ALPHA = .75`. JavaFX shade studies at 65/75/85% for Hospital, Mall and City informed the 75% choice: it reveals scenery while keeping foreground contrast. This is fixed presentation, not a saved preference. Node opacity remains 1 for board, caption, controls and HUD; category text has compact opaque plates. Existing background litter stays in its scenery layer and keeps its cleanup eligibility/placement. Live bright/dark/all-effects captures were inspected; no parent opacity was used.

## Verification evidence

Commands:

```powershell
.\mvnw.cmd test '-Dtest=GuiSmokeTest,CleanupRenderingTest' '-Dtrashfall.guiTests=true' '-Dtrashfall.cleanupRenderingTests=true' '-DreuseForks=false'
powershell -ExecutionPolicy Bypass -File scripts/package-windows.ps1
```

Both GUI suites passed in separate JavaFX forks. Existing engine interactions and assertions remain: fresh/cross-key presses, focus pause/resume, retries, standard campaign, first-clear Skip/cards/review, developer preview and seven Infinite cleanup cycles. Added assertions cover all help tabs' live guidance; all standard/campaign/Infinite score filters with empty, populated and five-entry temporary boards; developer board display; full setting names; foreground opacity; and selected Before/After surviving focus on Back. The cleanup suite passed all five scenes at three sizes with deterministic dirty/clean toggles, frame containment and celebration parity. Early UI failures involved deferred ScrollPane skin lookup; visual review then fixed card sizing and clipped names. Assertions were retained rather than weakened.

[Retained captures](screenshots/menu-and-cleanup-polish/) cover minimum/normal/maximized menus, normal/developer selection, help tabs, empty/full/developer scores, Hospital and final-level facts/actions, cleanup selection/celebration, bright Hospital/Mall and dark City play, effects, an Infinite transition and shade studies. These are real JavaFX test windows with simulated input/time and subsequent visual inspection, not a manually replayed campaign. Minimum reading regions intentionally scroll with Back/Continue outside them.

The packaging script supplies the one final clean core regression run. Build identity is in the generated build-info.txt; the packaged JAR is checked against target. One isolated-save packaged startup follows GUI verification. No remote push or merge is performed. Physical held-key tests, school-PC scaling and extended manual play remain unverified; hashes alone are not claimed as proof of interaction correctness.
