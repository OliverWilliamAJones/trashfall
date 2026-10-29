# Game design

TrashFall is a single-player sorting game for Team Binfinite. Move the trash itself; there is no avatar, rotation, stacking or line clearing.

## Implemented rules

Four fixed columns are ordered Biodegradable, Recyclable, Residual / Non-recyclable, Hazardous. An item starts at y=0 in a random column and lands at y=1. Its full-height travel time is independent of frame rate. Each fresh Left/A or Right/D press changes one column with no wrapping. Space lands the current item immediately and requires release before another drop. Escape toggles pause.

Each correct item earns one point, one correct-sort progress and one combo count. A wrong item costs one HP and resets combo. HP stays in 0..3. Wrong-result explanations wait for an explicit Continue action, while correct-result feedback does not stop the next item. The third mistake shows game over and its explanation. All items land in some bin.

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

Each completed level displays three cards. Continue explicitly advances; even Level 5 shows its cards before the campaign result. A perfect standard campaign scores 160. There is no time limit on cards or wrong-sort explanations.

## Time and focus

Only RUNNING updates falling positions. Pause, wrong feedback, failure, learning cards and menus stop simulation. Losing window focus pauses an active game and requires deliberate resume. The controller resets its clock on transitions and focus changes; long frame stalls do not produce a catch-up jump. Correct-result messages use a separate visual timer.

## Deferred extensions

No bonus items, combo bonuses, soft drop, saves, power-ups, infinite mode or within-level acceleration are implemented.

- Timed effects could use `PowerUpType` and `ActiveEffect` owned by the engine. Compute effective speed from base speed; never permanently replace the base value.
- High scores could use `HighScoreEntry` and `HighScoreRepository` outside the movement model. Standard and infinite scores need separate boards.
- Background cleanliness can be derived by the view from progress/target without changing rules.
- Infinite mode would need its own progression policy and capped speed curve. Add this only when requested and after the five-level game is stable.

No empty extension classes have been added.
