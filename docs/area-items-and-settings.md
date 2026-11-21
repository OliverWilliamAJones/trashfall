# Area items and home Settings

Historical revision record. For current scoring, Infinite speed/mutation and bin cues see [1.2.4 rules](final-balance.md).

This revision adds ten approved setting-specific items and two independent home reset actions. Movement, sorting resolution, HP, scoring, effects, campaign eligibility, Infinite scheduling, cleanup timing and retry behavior remain unchanged.

## Setting pools

| Setting | Add | Remove from this setting only | Pool size |
|---|---|---|---|
| Hospital | used-syringe, contaminated-glove | banana-peel, cardboard-box | 6 |
| School | worksheet, broken-crayons | newspaper, cardboard-box | 7 |
| Shopping Mall | paper-bag, foam-box | cardboard-box, ceramic-cup | 7 |
| Beach | fishing-line, broken-flip-flop | plastic-bottle, snack-wrapper | 6 |
| City Streets | street-mask, cold-cigarette-butt | cardboard-box, snack-wrapper | 9 |

The catalog now has 23 classes; old types remain registered. All four categories remain in every setting. Targets, fall times, reward intervals and shuffled selection are unchanged. Infinite inherits the themed pools; its generic pool remains banana-peel, plastic-bottle, aluminum-can, cardboard-box, newspaper and snack-wrapper.

Full conditions and overridden explanations live in item subclasses; AssetManager supplies only short display names. New assets are unchanged 112×112 individual PNGs. The design preview, master sheet and export script were not copied. Syringe/line strokes are fine at actual size: readable live labels remain essential. Shield and raised-title clearance were checked in all lanes at minimum layout width.

## Safety and collection assumptions

Before the first Hospital or Infinite start in a graphical session, a mandatory panel explains dedicated puncture-resistant sharps containment, never an open bin, and warns against picking up found sharps. No item exists until acknowledgement. Back/Escape cancels entry. Infinite receives this explanation before the run, keeping live scenery changes uninterrupted. Progress reset re-arms the explanation. Console entry prints the same notice before starting.

The glove is clinically contaminated; the street mask is nonclinical; the butt is extinguished and cold. Paper acceptance depends on clean, dry, unlaminated/uncoated conditions. Residual classifications for crayons, EPS, line and footwear describe the game's collection service, not universal impossibility of recovery. School/local acceptance remains unconfirmed. See [evidence and source limitations](educational-sources.md#area-item-additions--reviewed-31-october-2026).

## Settings

Open the boxed gear at home's top-right. The title/buttons stay centered. Settings disables the underlying menu and identifies the active normal/developer profile.

- **Reset Progress:** clear actual completions, derived unlocks and cleanup-review access. Normally Level 1 becomes available and later levels/Infinite lock. High scores remain. New clears can trigger first-clear celebrations again. Developer bypass stays enabled without false clears.
- **Clear High Scores:** empty all level, campaign and Infinite leaderboards/Best values. Preserve progress and cleanup access.

Each operation has a separate confirmation describing changed and retained records. Cancel has initial focus. Escape cancels the confirmation, then closes Settings. Confirmation disables itself before executing. No combined reset, directory deletion or active-run reset exists.

GameEngine accepts resets only in READY. Existing repositories save safely before the engine publishes replacement snapshots. Failure reports no success and retains or reloads authoritative records. Navigation refreshes selection, Best and review access after success. Formats and save locations are unchanged; source/packaged runs share the active user's normal location, with developer files separate. Tests inject temporary files exclusively. See [storage reference](build-and-testing.md).

## Preservation audit

Started clean at `60f5c681b81d4a640626da53998e3486a5d8ba57`, preserving completed power-up refinement. Checkpoint: `feature/checkpoint-before-area-items`; implementation: `feature/area-items-and-settings`. No push, merge, history rewrite or dependency update.

[Starting hashes](audits/area-items-protected.json) protect 166 existing files; all remain byte-identical. Baselines were not regenerated. Protected files include existing model types, Infinite/PowerUps clocks, effects/input guards, previous artwork/fonts/CSS, storage, dependencies and scripts. [Ten asset hashes](audits/area-item-assets.json) match the unchanged approved PNGs.

Narrow existing-file exceptions:

| File | Necessary change |
|---|---|
| GameEngine | Two home-only save-first reset commands; no gameplay algorithm edits |
| TrashCatalog | Register ten constructors |
| StandardLevels | Exact pool replacements, shared notice, one extra fact per setting; original facts retained |
| AssetManager | Ten approved short labels |
| GameScreen | Home gear/modal and pre-start safety gate |
| GameController | Escape cancels menu modal before pause |
| MenuViews | Entry callbacks for safety gate and necessary sorting-help additions |
| ConsoleRunner | Shared notice before Hospital/Infinite entry |
| educational-sources.md | New conditions/evidence/policy limits; correct obsolete no-mask/glove statement |

Other changes are new item classes/assets, SettingsPanel, focused tests, GUI-test navigation adaptation and relevant documentation/evidence. Existing assertions remain; GuiSmokeTest now acknowledges required safety guidance and verifies no early spawn. No unrelated deviations were identified. Model/engine graphics-import scan found no JavaFX, Swing or AWT imports.

## Focused verification

Commands run from the root, with temporary saved profiles:

```powershell
.\mvnw.cmd -B -ntp "-Dtest=AreaItemsAndResetTest" test
.\mvnw.cmd -B -ntp "-Dtest=AreaSettingsGuiTest" "-Dtrashfall.areaGuiTests=true" test
.\mvnw.cmd -B -ntp "-Dtest=GuiSmokeTest,EffectVisualGuiTest" "-Dtrashfall.guiTests=true" "-Dtrashfall.effectVisualTests=true" "-DreuseForks=false" test
```

- **AreaItemsAndResetTest:** 18 cases passed: exact pools/categories/counts, fresh contracts, seeded bags, scoring, reset persistence/separation, home guards, developer isolation, missing/corrupt files and failed writes preserving sentinel directories.
- **AreaSettingsGuiTest:** passed with a real JavaFX toolkit/window. Layout captures at 884×661, 1040×780 and 1870×1000; centered home, gear/modals, Cancel focus, Escape/Space, duplicate guard, refreshed locks/Best, guide-before-spawn, failure message, all ten sprites in all lanes with Shield/title clearance. Representative [captures](screenshots/area-items-and-settings/) were inspected.
- **EffectVisualGuiTest:** passed in the combined run. GuiSmokeTest initially reached developer Infinite but its keyboard path omitted acknowledgement of the new guide. Only this fixture path was corrected. The affected GuiSmokeTest rerun passed all existing campaign/navigation assertions with zero failures.
- Protected/asset hashes, graphics-import scan and `git diff --check` passed.

The unchanged packaging script supplies the final clean core-regression/build gate; the handoff reports its actual result and packaged-JAR comparison. It rebuilds standard `dist\TrashFall`, including build-info/legal notices. One isolated packaged startup is the launch check; source GUI checks provide detailed interaction evidence. Real player saves were never reset or seeded. Physical held keys, actual maximize/OS scaling and school hardware remain human checks; large-layout captures do not prove those conditions.

## Manual follow-up

Use an isolated test profile or developer files for destructive checks. Test Cancel/Escape first, then confirm each reset separately and restart to verify retained records. Read Hospital safety before entry. Inspect each new item's label/explanation and thin syringe/line, wide bag/glove and Shield/title clearance at minimum/maximized sizes. Check ordinary controls, pause, retry and Infinite generic transitions remain familiar. Never reset real saves solely for testing.
