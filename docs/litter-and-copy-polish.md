# V3 litter and concise copy

V3 supersedes the earlier litter previews. This revision starts from clean commit `1663c871eec44f1e756017bee75213d6f10dbf53`. Local checkpoint: `feature/checkpoint-before-litter-polish`; work branch: `feature/litter-and-copy-polish`.

## Scenery

Each setting keeps sixteen authored pieces and four dispersed cleanup groups of four. Positions remain fixed across repaint, resize, review, celebration and Infinite rendering. No gameplay random stream is consumed.

| Setting | Five each | Two each |
|---|---|---|
| Hospital | used-syringe, contaminated-glove | contaminated-dressing, plastic-bottle, snack-wrapper |
| School | worksheet, broken-crayons | dry-leaf, plastic-bottle, snack-wrapper |
| Mall | paper-bag, foam-box | coffee-grounds, aluminum-can, snack-wrapper |
| Beach | fishing-line, broken-flip-flop | dry-leaf, aluminum-can, banana-peel |
| City | street-mask, cold-cigarette-butt | newspaper, aluminum-can, ceramic-cup |

All Hospital and School V3 corrections are retained exactly: visible footprints sit on pavement/courtyard tiles, away from fountain water, rims, walls and benches. City keeps the V3 foreground-road positions; Beach stays on sand. Whole visible footprints were inspected against clean art, not just center points.

Litter canvases are 72px at a 1672px source width. SceneScenery uses the existing background cover scale, crop, centered offsets and clip, without the former small-screen size clamp. Original sprite proportions and nearest-neighbor drawing remain. Litter has no labels, animation or interaction; falling items remain separate. Quarter-progress fade semantics and all timing are unchanged. Clean backgrounds and every sprite remain byte-identical. Reference composite PNGs/HTML were not copied into runtime assets.

**One necessary placement deviation:** Mall piece index 8 (third cleanup group), a paper bag, moves from `(0.6763, 0.7633)` to `(0.74, 0.87)`. At the normal 1040×780 layout, the approved placement and other signature pieces were cropped or hidden behind the HUD/footer. This bag now sits on exposed floor beneath the HUD at minimum, normal and large layouts, without moving UI. Its ID/group remain unchanged; all eighty IDs, counts and group assignments match V3. The other seventy-nine positions match exactly. [Final layout](audits/litter-polish-v3-layout.json).

## Copy

The shared Hospital notice has four plain lines. MenuViews presents them as separate bullets in both the existing entry gate and Help. The console's unchanged println prints four readable lines. Back and Understood keep the prior timing, no-spawn-before-acknowledgement and session-only acknowledgement behavior. Found sharps are left to trained staff; decorative litter does not authorize unsafe cleanup.

Ten explanations use the approved short wording. Full item condition names and category methods are unchanged. All twenty post-clear cards remain, with compact titles/bodies; Beach now emphasizes line and footwear. Help splits scoring, collection conditions, power-up overlap/timers and Infinite rules into labeled rows. Reward milestones, fresh-press instructions, first-clear/learning flows and Settings confirmations are preserved. Pixelify Sans remains unchanged. These are editorial paraphrases of supported guidance, not new disposal policies or local approval. [Evidence and policy limits](educational-sources.md).

## Preservation

[Starting audit](audits/litter-polish-v3-protected.json) contains 182 protected full-file hashes, eleven narrowly approved string-only files, four presentation/data exceptions and the approved-input hashes. Protected files include GameEngine, input/state/storage/reset logic, RNGs, Infinite scheduling, effects, clean backgrounds, sprites/fonts, CSS, scripts and dependencies. All 182 match.

For StandardLevels, only the shared safety string and LearningFact title/body literals are normalized before comparing source hashes; all pool IDs, numbers, targets, speeds, intervals and configuration construction stay in the comparison. For each of the ten item files, only the getSortingExplanation return literal is normalized: constructor/full names, category methods and other source stay in the comparison. All eleven nontext hashes match. GameScreen's entire scenery/board section also matches the starting source independently, preserving Infinite dissolve and effect rendering.

Only these existing production files/data change beyond the string-only scope:

- SceneScenery: one source-scaled size expression and explanatory comment.
- litter.properties: approved IDs/positions/order, with the single documented Mall correction.
- MenuViews: local Help formatting/copy and shared safety bullet formatting.
- GameScreen: Understood wording and safety-panel composition only; gameplay routing/acknowledgement logic is unchanged.

Tests add authored-list/copy invariants and actual rendering checks. AreaItemsAndResetTest's text keywords follow the approved paraphrases; category/freshness/reset assertions remain. CleanupRenderingTest replaces its obsolete global `y > .65` assumption with valid normalized bounds: V3's safe Hospital pavement point is at `.6428`. New art-aware captures and exact placement comparison cover that condition rather than treating a universal horizontal line as ground.

## Verification

All test engines use in-memory or temporary profiles; real saves were never reset, seeded or opened for verification.

```powershell
.\mvnw.cmd -B -ntp "-Dtest=LitterCopyTest,AreaItemsAndResetTest" test
.\mvnw.cmd -B -ntp "-Dtest=LitterPolishGuiTest,CleanupRenderingTest,GameplayPolishGuiTest,AreaSettingsGuiTest" "-Dtrashfall.litterGuiTests=true" "-Dtrashfall.cleanupRenderingTests=true" "-Dtrashfall.polishGuiTests=true" "-Dtrashfall.areaGuiTests=true" "-DreuseForks=false" test
.\mvnw.cmd -B -ntp "-Dtest=LitterPolishGuiTest,EffectVisualGuiTest" "-Dtrashfall.litterGuiTests=true" "-Dtrashfall.effectVisualTests=true" "-DreuseForks=false" test
.\mvnw.cmd -B -ntp "-Dtest=LitterPolishGuiTest" "-Dtrashfall.litterGuiTests=true" test
```

- Twenty focused non-GUI cases passed: sixteen-piece lists, exact mixes, four dispersed groups, valid IDs/coordinates, no nearby same-ID clusters, immutable/repeatable placements, four safety points, four concise cards per setting, and existing item/reset checks.
- LitterPolishGuiTest passed: all five dirty/clean source scenes and four removal stages, correct spatial group removal, source-scale size/clip, redraw/resize determinism, unchanged active item, useful signature litter in exposed ground at 884×661 / 1040×780 / 1870×1000, mandatory safety before spawn, full label text/Pixelify font, Help and all four cards at minimum layout.
- Existing CleanupRenderingTest, GameplayPolishGuiTest, AreaSettingsGuiTest and EffectVisualGuiTest passed. Review/celebration framing, focus/keyboard safety, Settings isolation and existing effects remained intact. No full campaign was replayed.
- The new GUI fixture initially assumed transparent snapshot fill, then looked up ScrollPane children before layout. Both fixture issues were corrected. Its crop assertion exposed the real Mall visibility problem described above. Only affected checks were rerun after those fixes; final capture follow-up passed. Existing successful suites were not repeatedly replayed.
- Protected/nontext hashes, exact V3 comparison with one documented coordinate exception, graphics-import scan and `git diff --check` passed. The unchanged standard packaging script supplies the final clean regression and package build; the final handoff reports its actual result, JAR/resource comparison and isolated startup.

Representative actual renderer/play captures are in [screenshots/litter-polish-v3](screenshots/litter-polish-v3/), including Hospital Before/After/intermediate, School Before/After, all five gameplay settings and the safety panel. Reference images were inspected independently and are not substituted for these captures.

Large-layout tests request maximization, but synchronous layout captures are not proof of every OS scaling/monitor configuration. School hardware, extended human play, physical held-key behavior and packaged mouse/keyboard interactions remain manual checks. Source GUI suites exercise those routes with automated events; the packaged check is startup/resource verification.

## Manual follow-up

1. Inspect Hospital pavement, School tiles, City road and Beach sand at minimum/normal/maximized sizes; ensure useful signature litter stays visible.
2. Compare Before/After and intermediate cleanup groups. Check first-clear reveal and multiple Infinite scene changes keep placements stable without stale litter.
3. Read all four Hospital bullets, Help tabs and four post-clear cards. Check scrolling, acknowledgement, pause/resume and keyboard controls on the demonstration computer.
