# Readability and gameplay polish — 1.1.0

Historical revision record. For current scoring, Infinite speed/mutation and bin cues see [1.2.4 rules](final-balance.md).

Started from clean `0c8e4ec` on `feature/challenges-and-item-guide`. No push, merge, real-save test, reset or profile seeding was performed.

## What changed

- `ItemLessons` is the shared stable-ID source for all 38 item explanations. Concrete item overrides, Guide and Review use it. Landing identity/category and Shield history remain authoritative. Only the eight hazardous items have an extra Handle safely strip. The shared collection caveat appears once per reading view.
- Review uses a portrait/name column beside bin comparisons and a short Why lesson; narrower cards stack. Back stays outside the scroll pane. Individual mistakes remain intact rather than inventing grouped counts.
- Help keeps the same six tabs and unchanged Controls wording. Other tabs use cards, real bullet rows, readable reward milestones and concise teaching. Tab changes start at the top; resize does not reset reading position. First-use/on-demand routing is unchanged and uses shared challenge teaching nodes. All twenty learning-card ideas remain.
- Jersey 20 replaces the active Pixelify Sans styling. The official unmodified static cut is loaded from the classpath, not the OS. Font comparison and real JavaFX captures include `5 S s 2 Z 0 O 1 I l 8 B`, 15/25/50, object names and paragraphs. Its 5 has an angular top while S has a curved/stepped outline. The heavier, more continuous small strokes were clearer in inspected captures. Old files/licenses are retained. Native JavaFX fallback handles arrow symbols in the unchanged Controls; inspected frames have no missing-glyph boxes. Sprites retain nearest-neighbor rendering. No variable-font conversion or new dependency was needed.
- Every native ScrollBar has a navy track/corner and contrasting teal thumb. Wheel, Page Down and native increment behavior were exercised in the GUI suite; packaged drag/track-click checks are recorded with delivery verification.
- Mutation keeps the .40 logical crossing. Its line is four logical pixels with a dark edge. Coral/ivory square corner marks appear only for the active untransformed item above the line, using immutable `ItemView.transformed`. Natural mutation removes them in the same render. Mint Shield, snow and gold effects remain distinct. Drawing is bounded and uses cached sprites.
- Standard fall times are 6/5/4/3.3/2.7 seconds. Infinite uses `max(1.8, 3.5 - .20 * backgroundsCleared)`: clears 0/1/4/8/9 yield 3.5/3.3/2.7/1.9/1.8. Only the next spawn captures a new base speed; Slow Motion and cleanup timing remain unchanged. This is a playtest target, not proof of fairness.

## Preservation

[Protected baseline](audits/readability-protected.json) contains 133 entries: 132 remain byte-identical. The only exception is the explicitly authorized pom release version 1.0.0 → 1.1.0; dependencies/plugins are unchanged. Original backgrounds, litter placements, sprites, effects, old fonts, `FreshKeys`, `PowerUps` and `ChallengeScheduler` match their starting hashes. The 38 IDs/categories and 9/10/10/9/12 pools remain. Model/engine contain no graphics imports. Save/storage code is unchanged. Settings copy now explicitly names tutorial reminders among the existing progress-reset effects.

## Focused evidence

Passed during this revision: ItemLessons coverage/safety typing and cap boundaries; existing Infinite, completed-background speed, scheduler and challenge-engine checks; LearningReviewGuiTest, ItemGuideGuiTest, GameplayPolishGuiTest, ChallengeGuiTest, EffectVisualGuiTest, AreaSettingsGuiTest, GuiSmokeTest and the new ReadabilityGuiTest. The latter checks all six Help tabs, Guide membership, font family, top bounds, horizontal containment, native wheel/keyboard scrolling, modal action bounds at 884/1040/1870 logical widths, review safety strips, active cue, natural transformation, pause and simultaneous three-power-up effects.

Early test failures were corrected: old hard-coded crossing times/old speed expectations; obsolete exact copy/table-cell expectations; a synthetic wheel event targeted the pane instead of its viewport; an overly broad test-copy replacement was narrowed. These were not unresolved gameplay failures. Only affected checks were repeated. No equivalent full-suite reruns were used. The final package script performs the one clean normal regression; its actual counts and build identity are recorded in the package delivery verification note.

[Inspected captures](screenshots/readability/) include minimum Help/tutorials, Guide, wide/narrow lesson cards and before/after mutation with all effects. Standard score/save, gameplay controls, campaign/Infinite, cleanup and overlays also pass the existing full navigation GUI test. Historical source GUI suites for unchanged litter placement/cleanup rendering were not all rerun.

## Delivery and remaining human checks

Use the current `dist/TrashFall` folder. The final EXE is built after the source commit; `build-info.txt` identifies it. The versioned ZIP includes the whole folder with app/runtime and licenses. `docs/output/release-notes-1.1.0.md` is ready to paste; a generated `.sha256` sidecar is written to docs/output after ZIP creation and intentionally ignored by Git so source remains clean. Package verification and ZIP hash cannot be embedded as their own checksums.

Still test physical held keys, school hardware/Windows scaling, and extended human fairness. Automated key events and screenshots do not establish those. Local collection acceptance remains a declared teaching policy, not verified Philippine disposal guidance. Full pharmaceutical treatment procedures are outside this game's public-level advice.
