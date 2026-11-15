# Game design

The [item-guide/challenge work](challenges-and-item-guide.md) is currently an unfinished source checkpoint: fifteen items and guide/review foundations are present, while challenge gameplay integration remains pending; speed tuning is implemented. Existing challenge-free mechanics below still apply.

The [area-item and Settings revision](area-items-and-settings.md) documents ten setting-specific additions, collection assumptions and independent confirmed home reset actions. Existing gameplay rules below remain in effect.

TrashFall is a single-player sorting game for Team Binfinite. Move the trash itself; there is no avatar, rotation, stacking or line clearing.

## Implemented rules

Four fixed columns are ordered Biodegradable, Recyclable, Residual / Non-recyclable, Hazardous. An item starts at y=0 in a random column and lands at y=1. Its full-height travel time is independent of frame rate. Each fresh Left/A or Right/D press changes one column with no wrapping. Space lands the current item immediately and requires release before another drop. Escape toggles pause.

Each correct item earns one point (two during Double Points), one correct-sort progress and one combo count. A wrong item costs one HP unless Shield absorbs it, and always resets combo. HP stays in 0..3. Wrong results enter a 0.5-second automatic transition, then spawn the next item. Corrections remain for 2.5 seconds; correct feedback lasts 1 second. GameTiming owns these simulated durations. A mistake that reduces HP to zero shows a Game Over overlay and offers optional mistake review. All items land in some bin.

Each attempt starts with 3 HP, zero combo and zero level progress. Score carries between completed levels. Retry restores the score at the **start of the failed level**, so failed attempts cannot farm points. Returning to the menu abandons the campaign and resets its statistics.

## Level data

| Level | Setting | Correct target | Full-height seconds |
|---|---|---|---|
| 1 | Hospital | 15 | 6.0 |
| 2 | School | 25 | 5.0 |
| 3 | Shopping Mall | 30 | 4.0 |
| 4 | Beach | 40 | 3.1 |
| 5 | City Streets | 50 | 2.5 |

These initial playtesting values are centralized in `StandardLevels`. Each immutable `LevelConfig` contains its facts and allowed item IDs. A shuffled bag shows every allowed item before refilling, and avoids repeating the final item immediately across bag boundaries. Items always start at the top; the shortest standard travel time is 2.5 seconds for at most three key presses.

Each completed level displays three cards. Continue explicitly advances; even Level 5 shows its cards before the campaign result. A standard campaign from Level 1 requires 160 correct sorts; score can be higher through Double Points. There is no time limit on cards or mistake review.

## Time and focus

Only RUNNING updates falling positions. Pause, failure, mistake review, learning cards and menus stop simulation. Losing window focus pauses an active game and requires deliberate resume. The controller resets its clock on transitions and focus changes; long frame stalls do not produce a catch-up jump. Correct-result messages use a separate visual timer.

## Deferred extensions

Bonus items, separate combo bonuses and soft drop remain deferred. Standard levels retain constant speeds; Infinite has its own capped progression.

- Automatic Slow Motion, Shield and Double Points are implemented through engine-owned PowerUps state. Future effects should preserve the configured base speed.
- Saved level/campaign scores use HighScoreEntry and HighScoreRepository. Infinite has its own run-score board.
- Background cleanliness derives from correct progress in four quarters. First clears and Before/After review are implemented; see [scores and cleanup](scores-and-cleanup.md).
- Infinite Mode is implemented with an independent scene scheduler and capped speed curve. See [Infinite rules](infinite-mode.md).

No empty extension classes have been added.

## Level selection and saved unlocks

The centered main menu contains TrashFall, Start Game, How to Play and High Scores. Start Game enters LEVEL_SELECTION with no active item. HELP is also a separate non-playing state. Selection shows five standard entries with Available/Locked/Completed status, plus Infinite Mode, locked until all five actual clears or available through developer access. Each entry shows its own saved best.

ProgressProfile records actual completed level IDs; its count accessor returns the contiguous completed prefix. Availability is derived, with Level 1 always available. GameEngine validates identifiers and locks even for commands issued outside JavaFX. Selecting an unlocked level starts a fresh zero-score run at that level; Continue still carries score, and retry uses the existing score checkpoint. Completion is recorded once at the target, before leaving the cards, and replay cannot reduce it.

ProgressRepository reads once on application construction and writes only for a new clear. It uses standard local file APIs, validates supported formats and replaces saves through a temporary file. A failed load/save produces at most one warning per session; in-memory unlocks stay usable.

## Save locations and formats

Normal Windows progress is `%LOCALAPPDATA%\Binfinite\TrashFall\progress.properties`; developer progress uses `dev-progress.properties` in the same directory. If LOCALAPPDATA is unavailable, the directory is `user.home/.local/share/Binfinite/TrashFall`. Source, console, and packaged runs under the same user share their normal save location.

Only completion/unlock information is stored. Version 1 contains `version=1` and `completedLevels=0..5`. Version 2 stores `version=2` and a comma-separated `completed` list for actual clears that are not a contiguous prefix, as can happen in developer mode. It does not falsely mark preceding levels completed.

Missing files start fresh. Malformed, incomplete, or unsupported files produce a fresh session with one warning and are not rewritten on load. A subsequent new clear attempts a save. Saving writes a temporary file beside the destination, then uses atomic replacement where supported, with a replacement fallback. A failed save keeps session unlocks usable. There is no reset button.

Concurrent sessions do not synchronize their in-memory profiles; use one playing session at a time. Testing can inject a repository path or set `-Dtrashfall.progressFile=<test-path>`. See the [build and testing reference](build-and-testing.md) for an isolated console example.

## Gameplay-flow revision

Space, Down and S are equivalent instant-drop keys. Overlapping held drop keys form one press group: release them before the next drop. The engine rejects movement/drop during FEEDBACK, retains the landing snapshot, and discards excess transition time. Pause saves RUNNING or FEEDBACK as the resume state. Zero HP goes directly to GAME_OVER with no spawn.

Mistake records contain the exact item name, chosen/correct category and verified explanation. The list exposed to views is immutable and attempt-only. Review never advances a level. The JavaFX overlay component blocks underlying controls while the engine freezes time; the same board is retained through pause and failure.

Developer mode is an explicit LaunchConfig access policy with separate progress storage, not another engine. Sparse developer clears do not mark preceding levels completed. Normal selection, scoring and retry rules remain unchanged.

## Automatic reward configuration

| Level | Setting | Combo interval |
|---|---|---|
| 1 | Hospital | 5 |
| 2 | School | 6 |
| 3 | Shopping Mall | 8 |
| 4 | Beach | 10 |
| 5 | City Streets | 12 |

PowerUps selects uniformly from inactive types only after a newly resolved correct milestone. No award occurs at zero, on updates/renders, or on a clearing item. All-active opportunities are skipped once. A separate random stream leaves seeded trash selection unchanged.

Slow Motion lasts 8 running seconds at 50% falling speed; Shield has no timer and consumes on one mistake; Double Points lasts 10 running seconds. Score is calculated before earning the next reward. Shield preserves HP but not combo, progress, points or mistake-review rules. Effect durations freeze in FEEDBACK as well as PAUSED and all other non-running states. Exact-expiry landings use the expired state. Effects and reward notices reset whenever the attempt ends or a new run/level begins. The README records the same player-facing rules.
