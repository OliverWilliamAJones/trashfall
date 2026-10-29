# Game design

TrashFall is a single-player sorting game for Team Binfinite. Move the trash itself; there is no avatar, rotation, stacking or line clearing.

## Implemented rules

Four fixed columns are ordered Biodegradable, Recyclable, Residual / Non-recyclable, Hazardous. An item starts at y=0 in a random column and lands at y=1. Its full-height travel time is independent of frame rate. Each fresh Left/A or Right/D press changes one column with no wrapping. Space lands the current item immediately and requires release before another drop. Escape toggles pause.

Each correct item earns one point, one correct-sort progress and one combo count. A wrong item costs one HP and resets combo. HP stays in 0..3. Wrong results enter a 0.5-second automatic transition, then spawn the next item. Corrections remain for 2.5 seconds; correct feedback lasts 1 second. GameTiming owns these simulated durations. The third mistake shows a Game Over overlay and offers optional mistake review. All items land in some bin.

Each attempt starts with 3 HP, zero combo and zero level progress. Score carries between completed levels. Retry restores the score at the **start of the failed level**, so failed attempts cannot farm points. Returning to the menu abandons the campaign and resets its statistics.

## Level data

| Level | Setting | Correct target | Full-height seconds |
|---|---|---|---|
| 1 | Hospital | 15 | 6.0 |
| 2 | School | 25 | 5.0 |
| 3 | Shopping Mall | 30 | 4.0 |
| 4 | Beach | 40 | 3.3 |
| 5 | City Streets | 50 | 2.7 |

These initial playtesting values are centralized in `StandardLevels`. Each immutable `LevelConfig` contains its facts and allowed item IDs. A shuffled bag shows every allowed item before refilling, and avoids repeating the final item immediately across bag boundaries. Items always start at the top; the shortest travel time is 2.7 seconds for at most three key presses.

Each completed level displays three cards. Continue explicitly advances; even Level 5 shows its cards before the campaign result. A perfect standard campaign started from Level 1 scores 160. There is no time limit on cards or mistake review.

## Time and focus

Only RUNNING updates falling positions. Pause, failure, mistake review, learning cards and menus stop simulation. Losing window focus pauses an active game and requires deliberate resume. The controller resets its clock on transitions and focus changes; long frame stalls do not produce a catch-up jump. Correct-result messages use a separate visual timer.

## Deferred extensions

No bonus items, combo bonuses, soft drop, saves, power-ups, infinite mode or within-level acceleration are implemented.

- Timed effects could use `PowerUpType` and `ActiveEffect` owned by the engine. Compute effective speed from base speed; never permanently replace the base value.
- High scores could use `HighScoreEntry` and `HighScoreRepository` outside the movement model. Standard and infinite scores need separate boards.
- Background cleanliness can be derived by the view from progress/target without changing rules.
- Infinite mode would need its own progression policy and capped speed curve. Add this only when requested and after the five-level game is stable.

No empty extension classes have been added.

## Level selection and saved unlocks

The centered main menu contains TrashFall, Start Game and How to Play. Start Game enters LEVEL_SELECTION with no active item. HELP is also a separate non-playing state. Selection shows five standard entries with Available/Locked/Completed status, plus disabled Infinite Mode / Coming soon.

ProgressProfile records the highest sequential completed level (0..5). Availability is derived, with Level 1 always available. GameEngine validates identifiers and locks even for commands issued outside JavaFX. Selecting an unlocked level starts a fresh zero-score run at that level; Continue still carries score, and retry uses the existing score checkpoint. Completion is recorded once at the target, before leaving the cards, and replay cannot reduce it.

ProgressRepository reads once on application construction and writes only for a new clear. It uses standard local file APIs, validates version 1 and replaces saves through a temporary file. A failed load/save produces at most one warning per session; in-memory unlocks stay usable. See README for save paths and isolated test overrides.

## Gameplay-flow revision

Space, Down and S are equivalent instant-drop keys. Overlapping held drop keys form one press group: release them before the next drop. The engine rejects movement/drop during FEEDBACK, retains the landing snapshot, and discards excess transition time. Pause saves RUNNING or FEEDBACK as the resume state. Zero HP goes directly to GAME_OVER with no spawn.

Mistake records contain the exact item name, chosen/correct category and verified explanation. The list exposed to views is immutable and attempt-only. Review never advances a level. The JavaFX overlay component blocks underlying controls while the engine freezes time; the same board is retained through pause and failure.

Developer mode is an explicit LaunchConfig access policy with separate progress storage, not another engine. Sparse developer clears do not mark preceding levels completed. Normal selection, scoring and retry rules remain unchanged.
