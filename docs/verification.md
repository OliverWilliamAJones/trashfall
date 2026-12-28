# Verification record

## Continued challenge work — unfinished

Speed stage: InfiniteModeTest14 and AreaItemsAndResetTest18 passed, followed by affected GameEngineTest23 and new BackgroundSpeedTest2 after correcting the long-bag fixture for expanded pools. Scheduler helper: six tests passed; live challenge engine/presentation integration remains pending. Review: GameplayFlowTest4 and LearningReviewGuiTest1 passed with in-memory data. Optional tutorial storage: TutorialProgressTest3, ProgressTest7 and AreaItemsAndResetTest18 passed using temporary files. Full final regression, representative capture inspection, packaging and ZIP remain pending until the entire request is complete. No real player saves were read/reset for these checks.

## Item-guide/content foundation — 15 November 2026 (unfinished revision)

On feature/challenges-and-item-guide, 34 focused checks passed: 15 item factory/category/exclusive-pool cases, 18 item/reset regressions and one real-window catalog coverage/layout check. All 124 targeted protected hashes and 15 supplied sprite hashes match. No real profiles used. Full challenge implementation, full regression and final packaging remain pending; see [status](challenges-and-item-guide.md). This entry does not certify the whole requested revision.

## V3 litter and concise copy — 31 October 2026

Started clean at 1663c87; feature/litter-and-copy-polish preserves 182 protected full-file hashes and eleven independently compared nontext sources. Approved V3 Hospital/School corrections, City road placement, 72px source-scaled litter and sixteen-piece/four-group mixes are implemented. One Mall bag moves to exposed floor after the normal-layout crop check found all signature centers hidden. Twenty focused unit cases and five focused/existing GUI suites passed; only affected checks were repeated after fixture fixes and that placement change. No real save was used, no full campaign was replayed and no reference composite became a runtime background. The unchanged standard packaging script supplies final core regression/build; the handoff reports its actual outcome and isolated startup. [Audit, implementation, captures and limitations](litter-and-copy-polish.md).

## Area items and home Settings — 31 October 2026

Started clean at 60f5c68 on feature/powerup-refinement; checkpoint and implementation branches use feature/. All 166 protected hashes and ten approved asset hashes match. Narrow changes add ten subclasses/PNGs, exact setting pools, necessary safety/collection guidance, and independent confirmed home-only resets using unchanged repositories. No real player save was used for reset tests. AreaItemsAndResetTest passed 18 cases; AreaSettingsGuiTest passed isolated reset, keyboard, safety, sprite/Shield and minimum/normal/large layout checks. Existing EffectVisualGuiTest passed. After adapting its developer Infinite keyboard path for the required safety guide, GuiSmokeTest passed its existing campaign assertions. The unchanged packaging script supplies the final core regression and standard build; the handoff reports its final result. [Scope, audit, evidence and limitations](area-items-and-settings.md).

## Automatic power-ups — 30 October 2026

`mvnw.cmd test -Dtrashfall.guiTests=true` passed **53 tests**, with no failures, errors or skips. This includes the retained gameplay/progression/input suite, 15 controlled-randomness effect tests and a console-output test. Fixed-score campaign assertions now total actual SortResult awards; exact correct-sort thresholds, cumulative-score preservation and retry checkpoints remain checked.

Coverage includes intervals 5/6/8/10/12, streak resets, no zero/clearing-item awards, inactive-only selection, all-active skip without random draws, reproducible rewards independent of trash selection, Slow Motion integration across expiry, unscaled clocks, instant drop, one-use Shield, actual Double Points, exact-expiry scoring, transition/pause freezing, end-of-attempt cleanup and bonus rollback. Existing temporary-profile tests still cover normal/developer isolation and unlock persistence. No normal profile was cleared or artificially completed.

The real-window GUI test retains full five-level play, controls, overlays, review and card assertions. An additional test-only in-memory fixture earns all three effects through normal correct sorts; it is not shipped as a runtime cheat. Its combined HUD, independent announcement, doubled feedback, Shield correction and cleared navigation state were captured. Normal 1040×780, minimum content 884×661 and maximized effect layouts were visually inspected without observed clipping or obscured controls.

Power-up operation was tested with simulated time and automated JavaFX events, not a physical keyboard hold or a human playthrough of all effects. School-PC compatibility and student balancing remain pending. Source classes, effects and developer launch settings use no new frameworks, artwork or runtime network access.

The standard Windows packaging script completed clean verification and generated `dist/TrashFall`. The actual packaged executable launched with an isolated progress override; its menu and new How to Play explanation were inspected through Windows UI tools. The copied developer launcher had the same SHA-256 as its source. Effect behavior and the combined HUD were verified through the automated real-window fixture rather than a manual packaged streak playthrough. The final package is rebuilt after committing so `build-info.txt` names the clean source revision.

## Gameplay-flow revision — 30 October 2026

All **37 tests** passed with `mvnw.cmd test -Dtrashfall.guiTests=true`. Existing rule, progression, full-campaign and fresh-key assertions remain. New tests cover developer access without false completions, separate normal/developer saves, sparse clear persistence, timed feedback, pause/resume during transitions, discarded excess time, immutable mistake history, zero-HP no-spawn and review navigation. Updated GUI checks exercise Space/Down/S and overlapping drop keys, preserve the board node through overlays, and review both failed and completed attempts.

Inspected normal/minimum pause and game-over captures, the correction area, top-right Pause placement and both review screens. The real-window test also captured a maximized pause layout. Physical prolonged key holding was not tested on hardware; repeat suppression was tested with repeated key events.

The standard package at `dist/TrashFall` built successfully. Its packaged developer launcher was run with an isolated progress override: all five levels displayed Available, none falsely displayed Completed, the Developer Mode indicator was present, and Infinite Mode remained disabled. Level 5 started at zero score and reached its retained-board Game Over overlay through natural misses. The manual Escape attempt occurred after failure, so pause behavior is counted from the automated real-window tests. The source developer launcher also opened a real window and logged both the isolated save override and `trashfall.dev=true`.

No normal progress was cleared or artificially completed. Console commands were exercised using an isolated profile. School-PC testing and physical held-key testing remain pending. Older packages under `dist/menu-level-selection` are stale; only `dist/TrashFall` is the current standard distribution. `build-info.txt` identifies revision, dirty-source status, build time and JAR hash.

Date: 29 October 2026. Development host: Windows x64, Temurin JDK 26.0.1, Java release target 25, OpenJFX 25.0.2, Maven Wrapper 3.3.4 / Maven 3.9.11.

## Completed automated checks

- Direct `javac --release 25` compilation of graphics-free model, engine and console.
- Scripted console commands verified boundary movement, elapsed-time advancement, pause freezing, correct drop and return to menu.
- Deterministic five-level engine simulation completed with checkpoints 15, 40, 70, 110 and 160.
- Maven `test`: 23 engine/item checks and 2 held-key checks passed; the desktop-only test was intentionally skipped.
- Maven `test -Dtrashfall.guiTests=true`: all **26** checks passed, with no failures, errors or skips.
- The GUI test used a real JavaFX toolkit and routed key events. Thirty repeated Space presses resolved only one item; repeated Right moved one lane. It exercised incorrect feedback, game over, retry rollback, all levels/cards, final result and menu actions.
- The expanded GUI test also opened a second real window: loss of focus paused gameplay, simulated time stayed frozen, and regaining focus did not auto-resume. All 26 checks passed again after adding these assertions.
- Tests use seeded randomness and simulated time; there are no timing sleeps.
- Source checks enforce zero JavaFX/AWT/Swing imports in model and engine.

## Visual inspection

Inspected rendered menu, help, pause, wrong feedback, game over, all five background themes, learning cards, minimum 900 × 700 outer-window layout and a larger layout. Controls and full item names remained readable; no clipping was observed in those captures. The optional art paths were absent, so these checks exercised working fallbacks and stylesheet loading.

The GUI smoke test runs on the classpath and may print JavaFX's unnamed-module warning; the regular GUI launcher and packaged runtime use JavaFX modules. Maven's dependency-injection library emits deprecation warnings on JDK 26. These warnings did not fail the checks.

## Interactive development launch

The documented `mvnw.cmd javafx:run` opened the actual game. Windows UI controls started a campaign and continued after an explanation. Natural landing updated HP and showed the correct category, and a real Escape key event displayed the pause screen. The documented Maven console command also completed successfully with piped start/pause/tick/menu/quit commands.

Physical prolonged key holding was covered with repeated JavaFX key events and unit tests, not a hardware keyboard hold. Focus behavior was verified in the automated real-window check; the manual window-switch attempt occurred after a result screen and therefore is not counted as an independent focus test.

## Windows package verification

`scripts/package-windows.ps1` completed its clean verification, dependency collection, `jlink` runtime creation and `jpackage --type app-image` build. Output is `dist/TrashFall/TrashFall.exe` with adjacent `app` and `runtime` folders. The runtime includes Java 26.0.1 and the three JavaFX 25.0.2 modules.

The packaged executable launched with `JAVA_HOME` cleared and PATH containing only Windows System32, from a working directory outside its application folder. Windows inspection identified the actual `dist/TrashFall/TrashFall.exe` process. Its menu, stylesheet, themed playfield, labeled fallback tiles and bins displayed correctly. Starting a campaign and a real Space key press produced sorting progress and CORRECT feedback.

This confirms a local packaged launch without using Java from PATH; it does not replace testing on another computer. No installed JDK was removed, and network connectivity was not disabled for this check. The game code itself performs no network access.

A second full packaging run successfully replaced the existing generated folder. The packaged application JAR and the freshly built target JAR had identical SHA-256 hashes. The application folder is approximately 95 MiB before compression. Generated outputs remain outside Git.

## School-computer checklist

- Copy the whole generated folder to a Windows x64 school PC, with no Java installed, and open its executable.
- Check the school's screen size/scaling, keyboard, graphics driver and security policy.
- Play the full campaign at natural falling speed; automated completion does not establish that the difficulty is comfortable.
- Ask the school/local collection provider to confirm relevant real disposal rules. Source-backed examples are not a local collection policy.

Dependency retrieval initially stalled. Recovery downloaded official JavaFX artifacts and one Maven packaging-plugin dependency and verified their published SHA-1 checksums before building. An account usage limit temporarily prevented automatic approval review of a download; the authorized retry later succeeded. No machine paths or dependency caches are part of the committed game.

## Menu and level-selection revision

All 33 tests passed with `mvnw.cmd test -Dtrashfall.guiTests=true`. The existing gameplay suite and full five-level GUI completion remain intact. New temporary-directory tests verify unlock persistence before Continue, idempotent replay, invalid/locked selection, zero-score selected starts, corrupt/truncated/future saves, failed writes retaining session unlocks, and preservation of higher completion during earlier replay.

GUI checks verify Start Game leaves no active item, Back/help navigation, disabled locked and Infinite entries, and actual Space press/release activation of the level button without dropping the first item. Normal 1040×780 and minimum-size menu/selection captures were inspected and fit without clipping. Tests did not access the normal user profile.

Existing running TrashFall instances are preserved. This revision uses the packaging script's optional BuildFolder to create a separate output under dist/menu-level-selection/TrashFall. School-computer verification remains pending.

The revision package built successfully with `-BuildFolder menu-level-selection`. Its actual executable was launched with an isolated `trashfall.progressFile` under target. The new menu and Start Game → level selection were inspected in the packaged window; only Hospital was available and Infinite Mode was disabled. A manual packaged Space-key attempt stopped when the computer-use tool detected user input, so keyboard activation is counted from the passing real-JavaFX event test rather than that manual attempt. The verification instance uses the isolated profile; reopening the executable normally uses the normal save location.

An isolated console run also verified `levels`, rejection of locked Level 2 and invalid Level 6, fresh Level 1 statistics, pause and menu. No normal progress file was cleared, artificially completed or used by these checks.


## Scores and cleanup revision — 2026-10-30

- Updated main by fast-forward, preserved the clean baseline in feature/checkpoint-before-scores-and-cleanup, and worked on feature/scores-and-cleanup. No remote push.
- `./mvnw.cmd test`: 62 executed tests passed; the opt-in GUI test skipped. The first sandbox run encountered denied temporary-file replacements; the same suite passed with the required filesystem access.
- `./mvnw.cmd test "-Dtrashfall.guiTests=true"`: all 63 tests passed, including 10 score/cleanup engine/storage tests and the expanded real-window JavaFX smoke test. All storage fixtures used temporary paths or in-memory engines. No real progress was cleared or artificially completed.
- Coverage includes top-five order and stable ties, reload and malformed data, developer isolation, save failure preserving session data, successful-attempt score separation and Double Points, retries/campaign eligibility, first-clear capture before saving, replay suppression, non-divisible quarter thresholds, no reversal on mistakes, and retry reset.
- The GUI test exercised all five first-clear scenes, both Skip and timed completion, Before/After/Back without new records, empty/populated high scores, keyboard controls, Pause/Game Over overlays, mistake review, all power-up indicators, and normal/minimum/maximized fixtures. Developer preview and presentation resize/duration/review assertions were added. Input events and time were automated; this is not a physical held-key test.
- Inspected generated screenshots of the minimum menu, gameplay, developer preview, cleanup wipe, clean City Streets review and populated scores. Screens remained readable and scenery stayed behind lanes/labels. Captures are generated under target/gui-smoke and are removed by clean builds.
- Standard packaging script passed clean verification, jlink and jpackage, replacing dist/TrashFall after the user authorized closing the two blocking old game processes. The generated application includes build-info.txt, developer launcher and runtime legal notices. No alternate destination was used for this revision.
- Launched the rebuilt normal executable using an isolated progress override. Its TrashFall window was responsive. Also ran `scores`, `levels`, and `quit` through the packaged JAR using the bundled runtime and isolated storage; fresh normal locks remained enforced.
- Direct desktop inspection was unavailable: the computer-use native pipe failed to connect, including retry and session reset. Packaged screen-by-screen interaction and physical held-key behavior remain unverified; source real-window tests and screenshot inspection passed. Test the complete folder on the school PC, including focus loss during celebration and real display scaling. No gameplay difficulty or disposal claims changed.


## Infinite Mode and best-score placement — 2026-10-30

- Started from the clean, unmerged scores-and-cleanup commit 8dbf516; checkpoint feature/checkpoint-before-infinite-mode preserves it. Work is on feature/infinite-mode. No older main checkout or remote push.
- Existing regressions were retained, with exact level-card navigation strings updated for best labels and the actual Infinite lock. The invalid-board test now uses an actually unknown ID, since infinite is a supported board.
- Full opt-in run: `./mvnw.cmd test "-Dtrashfall.guiTests=true"` passed all 77 tests. This includes 14 new Infinite engine/storage tests, seeded scheduler runs covering 16 consecutive scenes for each of 20 seeds, and the expanded real-window JavaFX smoke test.
- Coverage includes actual-clear access/developer bypass, old score files and separate Infinite top five, saved best by board, session data on save failure, normal/developer isolation, positive/zero-score finalization and idempotence, fresh Play Again, speed steps/cap/Slow Motion, spawn-time cleanup eligibility, generic pools, no stale pool contents, independent streams, scene-order targets, pause and ordinary mistake timing.
- Real-window automated UI exercised seven live cleanup cycles, stable board identity, active-item continuity, a generic item across scene activation, keyboard activation without an initial drop, Infinite Game Over/review/Play Again, best labels and normal/minimum/maximized sizing. Existing standard campaigns, first-clear celebrations, learning cards, overlays, controls and power-up assertions still passed. Minimum-size screenshot inspection caught a clipped header; compact gameplay spacing fixed it and the check was rerun.
- Standard Windows packaging passed clean Maven verification (76 executed tests passed, optional GUI skipped), jlink, and jpackage at dist/TrashFall. No alternate destination or user-controlled game closure was needed.
- Direct packaged-window verification succeeded through computer use with an isolated developer profile under target/infinite-package-check: selection showed Infinite Available with no false clears, keyboard movement and S/Down instant drops produced correct sorts, Escape paused/resumed, explicit Level Select finalized a two-point score, the card showed Best: 2, and a new zero-score Infinite run showed Best: 2 in its HUD. These were injected native key events and visual observations, not physical held-key testing. The verification window was closed afterward.
- The packaged runtime/console also listed Infinite access/best, started developer Infinite, advanced/froze the same time-step simulation and reloaded the saved two-point entry. A separate fresh normal test profile kept Infinite locked and rejected its start command. Normal user progress and leaderboards were never unlocked or changed for testing.
- Remaining: school-PC runtime/display-scaling checks, physical key holds, extended human balance playtesting and multiple full bags played by a person. Automated UI and screenshot inspection cover the new transitions; they are not claimed as a long manual play session. Closing the OS window deliberately does not finalize an unfinished Infinite score.

## Side HUD layout sample — 2026-10-30

- Started clean at 8502038 on the completed Infinite Mode work; retained it on feature/checkpoint-before-side-hud and implemented on feature/side-hud-layout. No history rewrite, dependency upgrade or remote push.
- The full `./mvnw.cmd test "-Dtrashfall.guiTests=true"` run passed all 77 tests, with zero failures/errors/skips. The standard packaging script's clean verification passed 76 tests with the one optional GUI test skipped. Model, engine, console, input controller and persistence code remain unchanged; graphics-import checks still pass.
- The existing real-window JavaFX test retains the complete standard campaign, first-clear/learning/Before-After flow, Game Over and mistake review, focus loss/resume, fresh keyboard events, all effects, and seven Infinite cleanup cycles. New assertions verify the right-side fixed-width HUD, four equal lane/bin widths, untruncated full bin and HUD labels, exactly one Pause control, three reserved effect rows, bounded large-window board width, wrapped long item names, resource loading, nearest-neighbor icons, and missing-item fallback. On-screen movement buttons are exercised through the controller.
- Visually inspected captures at minimum (900 × 700 outer-window fixture), normal and maximized sizes, including corrections, rewards, all three effects, long descriptions, overlays and live pixel transitions. Final representative screenshots are retained in docs/screenshots/side-hud. The all-effects screenshot deliberately uses an in-memory test fixture with target 100/reward interval 1, not changed production values.
- Downloaded and inspected Flatus's official sheets.zip and GuiAssets.zip. The PNG sample is CC0 according to the creator's explicit license listing; neither archive included a separate artwork license file. Bundled the unchanged icon sheet, provenance notice and official CC0 legal text. No Godot assets/font/scripts or Kenney files are shipped. No suitable trash sprite was verified, so neutral labeled fallbacks remain.
- Rebuilt the exact standard dist/TrashFall folder after the user authorized closing the prior running game. jlink/jpackage succeeded. Direct inspection of the rebuilt executable used an isolated developer profile under target/side-hud-package-check: menu/selection, standard and Infinite HUD, loaded icons, correction feedback, Escape pause overlay, maximized layout, in-game Level Select and native S drop were observed. The verification game was closed afterward. The first sandbox-launched test instances had no visible desktop window; relaunching on the interactive desktop resolved that. An approval-service usage limit temporarily interrupted the check; the resumed check succeeded.
- Physical held-key behavior, extended human play sessions, and school-PC display scaling remain unverified. Automated injected events are not physical key holds. No normal user scores or unlocks were changed for these checks.

## School gameplay art sample — 2026-10-30

Started clean at 090493a on feature/side-hud-layout; checkpoint feature/checkpoint-before-gameplay-art preserves it. Presentation-only work is on feature/gameplay-art-sample. Existing 76 engine/console/input tests passed on the initial shared-rendering regression; the GUI initially caught a nested-symbol selector and a truncated Residual label, which were corrected. The final focused GuiSmokeTest passed with full labels, sprite/resource checks, retained campaign/input/overlay/review coverage and Infinite cycles. Captures and visual-review details are in gameplay-art-sample.md. No normal saves or unlocks were changed; no dependencies or game rules changed. The normal packaging script supplies clean regression verification for distribution, with final source revision and build time recorded in the generated build-info.txt.

## HUD and object-label polish — 2026-10-30

Started clean at 24c1010; checkpoint feature/checkpoint-before-hud-labels preserves it. Work is on feature/hud-and-item-labels. Presentation changes only: responsive HUD, original red/dark hearts, bounded floating names, visible-alpha sprite scaling and refinements to the three existing original item PNGs. The focused real-window GuiSmokeTest passed with edge/landing labels, all Infinite effects and retained input/overlay/cleanup/learning regressions. Earlier failures caught bin-label height, resize timing and a screenshot fixture overwritten by the live view; those were corrected without weakening full-text assertions. See hud-and-item-labels.md and its retained captures. No real progress or scores were changed. The standard packaging script supplies the clean non-GUI regression run and records the source revision/build time in build-info.txt. Physical key holds and school-computer scaling remain unverified.

## Cleanup review and first-clear rendering fix — 2026-10-30

Started clean at 3317817 on feature/cleanup-review-fix, with checkpoint feature/checkpoint-before-cleanup-review-fix. The targeted renderer test reproduced identical dirty/clean output before the fix. CleanupPresentation always painted the clean scene even at a zero-width wipe; that clip did not suppress the clean repaint. Child renderers also share mutable GraphicsContext path state, and some scenery extends beyond its nominal bounds. Dirty and clean scenes are now rendered into cached, bounded Canvas images at the same dimensions. A nonzero source-image slice reveals the clean image, avoiding degenerate clips and isolating transforms/paths. The first-clear reveal uses these same images, its placement no longer bobs, and frozen-board transition blocks stay within the picture viewport.

`mvnw.cmd test -Dtest=CleanupRenderingTest -Dtrashfall.cleanupRenderingTests=true` passed. It checks School and Hospital at minimum/normal/maximized fixture sizes, visible litter differences, unchanged pixels outside the frame, deterministic Before/After/Before sampling, and first-clear/review dirty and clean parity. The test reproduced the missing-litter failure on the original renderer. Its independent opt-in property keeps its JavaFX toolkit lifecycle separate from the existing GUI smoke test. Before, After and transition captures are retained under screenshots/cleanup-review-fix and were visually inspected. The unchanged GUI flow test covers Skip to learning cards and live standard/Infinite cleanup. Packaging runs the normal regression suite; generated build-info.txt identifies the final package revision.

Only CleanupPresentation, the targeted regression test, this note and captures changed. Item-label timing, sprites, bins, HUD, scenery artwork, engine, saves and gameplay rules remain unchanged. Automated rendering/event checks are distinct from physical input testing and school-PC display validation.

## Approved artwork integration

Integrated five clean scenery images, setting-specific separate litter maps, all 13 item sprites, four bins, bundled Pixelify Sans and matching UI icons/frames. GUI checks passed after updating old full-name/84px expectations and fixing minimum-size control glyph clipping. Full item conditions remain accessible. All five cleanup maps passed dirty/clean, repeated-review and celebration comparisons at three sizes, with image and overlay availability checks. Run both GUI suites with -DreuseForks=false because they own separate JavaFX toolkit lifetimes.

The 76 non-GUI checks passed in the integration run. Real-window GUI and cleanup rendering suites passed separately. Representative actual JavaFX captures are under docs/screenshots/approved-art. Physical keyboard holds, school-PC scaling and extended human playtesting remain unverified. No player saves were changed.
## Menu and cleanup polish — 2026-10-31

See menu-and-cleanup-polish.md for the starting audit, final protected-file comparison, implementation, commands and screenshot evidence. Both affected GUI suites passed with separate toolkit lifetimes. Local tabs/filters and ToggleGroup selection are JavaFX-only; 75% board backing alpha is central and no foreground opacity is changed. All 146 protected starting hashes matched after implementation. Existing artwork, licenses, engine/model/storage/console, input/overlay behavior, scripts, dependencies, educational sources and save rules are preserved. Packaging supplies the final core regression run; build-info.txt identifies its source revision. Physical input/display scaling remain manual checks.


## Gameplay/help polish — 2026-10-31

Started clean at 666e95e. The 146 recorded protected hashes matched before and after implementation; no protected-file exceptions. See [audit, focused tests and visual evidence](gameplay-help-polish.md). The seven simulated-time presentation tests and opt-in GUI flow test passed. The focused GUI follow-up caught and fixed retained canvas width, two-line correction height and button glyph clipping, then passed at minimum/normal/large sizes. The full GUI campaign was not rerun after those isolated footer fixes; only affected checks were repeated. The unchanged packaging script supplies the final core regression. Physical held keys and school-PC scaling remain unverified.

The standard package's clean verification passed 83 checks with zero failures (three opt-in GUI checks skipped there). One isolated-save packaged startup verified the menu and revised help/resources. It exposed inside-word wrapping in the normal controls demo: the demo now receives 60% of the wide row, and a focused no-split assertion passed at minimum/normal/large widths. The corrected standard package was rebuilt; no second packaged startup or full GUI campaign replay was performed. The final build-info revision/hash and packaged/build JAR match were checked.


## Power-up effect visuals — 2026-10-31

Started clean at 5f0358b on feature/gameplay-help-polish, then created feature/powerup-visuals and a local feature checkpoint. All 146 earlier protected hashes matched before editing. The expanded audit protects 156 existing files (including help, CSS, HUD, activation badge and visual/input clocks); all match after implementation. No protected exceptions. [Scope, test commands and captures](powerup-visuals.md) describe the new layer. The five effect-clock tests passed, and the opt-in effect GUI suite plus existing focused gameplay/help GUI suite passed separately. Targeted runs were repeated only after fixture corrections and relevant presentation edits; no full campaign was replayed. The unchanged packaging script supplies the final core regression and standard application build. Physical held keys, extended human playtesting and school-PC scaling remain unverified.


## Raised title, snow and border refinement — 2026-10-31

Started clean at 0956323; feature/powerup-refinement preserves 171 audited existing files, including GameScreen, FallingItemView, effect clocks and all artwork. Only PlayfieldEffects changes existing production behavior, limited to the requested presentation. Four SnowField tests and the focused effect GUI suite passed. Existing focused gameplay/help GUI regression passed separately. New assertions cover centered single-line title, reserved-gutter containment, no name/sprite/Shield collision in all lanes including large newly spawned items, unchanged layout during activation/overlap/expiry, exact six-pixel inward frame, snow density/speed/recycling and prior lifecycle behavior. Representative captures were inspected. The local HTML preview source was fully read; interactive Chrome inspection was blocked when Computer Use could not verify its current URL. No further desktop UI automation was attempted. Final core regression and standard packaging use the unchanged script. See [scope, audit and evidence](powerup-refinement.md).


## Live challenge integration — 15 November 2026

Live Mutation/Shuffle, timers/queues, physical mapping, profile flags/first-use gates, six Help tabs, educational review and speed tuning are implemented. Focused challenge engine7, scheduler6, tutorial3, feedback8 and existing effect5 checks passed. Affected normal gameplay suites passed after routing helpers followed physical bins and drained challenge states. ChallengeGuiTest, existing footer/effect GUI and full GuiSmokeTest passed separately. Captures were inspected; actual reward/status overlap and mid-shuffle occlusion were fixed, with only affected checks repeated. Legacy scenery ticks were adapted to keep live items alive at1.1s. All124 protected hashes and15+3 approved asset hashes match. Final clean regression/package/ZIP identities are reported in the handoff and generated package verification note. Real saves were not used. See [rules, evidence and remaining human checks](challenges-and-item-guide.md).


Final focused follow-up: ChallengeGuiTest, AreaSettingsGuiTest, ItemGuideGuiTest and LearningReviewGuiTest passed separately from the normal build. The final challenge capture check also passed after validating mapping-aware accessible bin names and preserving an empty board when pausing setup. Mid-shuffle captures were re-inspected after separated staging fixed sprite occlusion; current captures show all four sprites/labels. The reward slot retains its original36px height, separate from the fixed44px challenge slot. No package has been built during intermediate stages. Final clean regression results and shipped identity are in the package verification note/handoff.

## Final readability revision

See [copy/font/layout decisions, focused checks and limitations](readability-polish.md). Its final clean regression and isolated packaged launch are recorded in the generated current package verification note; historical counts above describe earlier builds.

## Story and sound — 1.2.0

See [implementation, focused checks, captures and limitations](story-and-audio.md). Existing story-aware GUI fixtures retain input/scoring/save checks. All protected artwork, lessons, challenge scheduler, power-up rules and FreshKeys are hash-checked against the pre-edit baseline. Real saves are hashed read-only, never reset/seeded. Final clean regression and packaged resource/audio/ZIP identity are recorded in generated `dist/story-release-verification.txt`, separate from the source commit so final build identity remains clean.

## 1.2.1 story/UI polish

[Current evidence and captures](story-ui-polish.md) record targeted tests, real-window renders, input/focus checks, actual opaque actor bounds and all cleanup stages. Final normal regression/package identity and any native interaction limitations are recorded in generated dist/story-polish-release-verification.txt. Real saves are not used for QA.

## 1.2.2 Creeping Slime, Recap and input

[Current implementation/captions](creeping-slime.md) record sprite validation, tint/cleanup endpoints, root/crop checks, responsive cards, shared Escape and immediate input. All 287 protected baseline hashes match. Real profiles remain unopened; all test paths are disposable. Final clean package/ZIP identity and native smoke limitations are in generated dist/creeping-slime-release-verification.txt.

## 1.2.3 original scenery

See [removal record and preservation inventory](remove-corruption.md). Current screenshots and final test/build/ZIP evidence supersede environmental-corruption assertions in historical sections above. Recap, Escape and immediate story input remain covered.

## 1.2.4 scoring, mutation, speed and bin frames

[Current implementation and inspected captures](final-balance.md) supersede previous campaign-tally/background-speed statements. Focused rules and four JavaFX suites passed with isolated files/engines. Final clean regression and package/ZIP/native-smoke results are recorded in dist/final-balance-release-verification.txt. No real profile used.

## 1.2.5 Infinite speed only

[Current curve and preservation](infinite-speed-1.2.5.md) supersede only the 1.2.4 percentage-based speed rule. Explicit durations: 3.0 / 2.2 / 1.8 seconds at 0 / 40 / 55 correct. Focused tests use simulated time and isolated paths. Final package/ZIP and native-launch evidence are in dist/infinite-speed-release-verification.txt.

## 1.2.6 correct-sort confetti

See [current presentation record](correct-sort-confetti.md), approved sprite hashes and protected runtime inventory. Source checks cover exact-once feedback, physical category anchors, bounded bursts, lifecycle/timing, readable names and terminal handoff. Final clean package/ZIP identity and actual native smoke results are in dist/confetti-release-verification.txt. Real saves remain untouched.
