# Infinite Mode

## Access and lifecycle

Normal access requires all five actual standard clears in the existing profile. Old fully completed profiles unlock automatically. Developer mode bypasses access without marking anything completed; it retains separate progress and score files. Infinite is a GameMode, not Level 6.

Start or Play Again resets score, HP to 3, combo, total correct, feedback, effects, mistake history, scene ordinal and cleanup. The first setting is random. No finite completion target, learning cards or first-clear celebrations interrupt play. Pause and Game Over retain their overlays; Review Mistakes is available after failure. Return to Menu and Level Select deliberately end a run.

A positive final score is recorded once on Game Over or explicit in-game exit. Score includes Double Points and belongs only to the Infinite top-five board. Zero-score runs are excluded. Closing the operating-system window does not finalize a score or save a suspended run. Standard-level and continuous-campaign ranking policies are unchanged. Best labels show the current mode's loaded saved best; SCORE remains the current run total.

## Initial balance

InfiniteConfig centralizes these playtesting values:

| Setting | Initial value |
|---|---|
| Starting full-height fall time | 3.2 seconds |
| Completed backgrounds per speed step | 1 |
| Reduction per step | 0.55 seconds |
| Minimum full-height fall time | 1.1 seconds |
| Reward combo interval | 12 |
| Fully clean hold | 1 running second |
| Pixel scenery transition | 0.6 running seconds |

Speed depends on completed cleanup backgrounds, counted once at target before the hold, independently of score, combo, total correct sorts and theme. Transition completion never adds a clear. Each step affects only newly spawned items; the active item's base speed stays fixed. Slow Motion uses its existing temporary multiplier, without overwriting base speed. Mistakes reset combo, including Shield-protected mistakes; they do not reverse speed or cleanup. Scene changes preserve HP, score, combo, effects and active item position.

## Settings and scene-order cleanup

InfiniteScenes uses a shuffled bag of all five settings. Each appears once before refill; a swap prevents the final setting of one bag repeating immediately at the next boundary. Background randomness has its own injected stream, separate from trash and rewards. Production uses three fresh streams; tests can seed each independently. No running bag is persisted.

Cleanup targets come from the ordered standard configurations, according to scene ordinal:

| Scene ordinal | Required eligible correct sorts |
|---|---|
| 1 | Level 1 target: 15 |
| 2 | Level 2 target: 25 |
| 3 | Level 3 target: 30 |
| 4 | Level 4 target: 40 |
| 5 and every later scene | Level 5 target: 50 |

Setting identity never chooses the target. Shopping Mall first still needs 15; Hospital second needs 25. Bag refill does not reset ordinal or targets. Ordinal increments exactly once when the incoming setting becomes active after the transition. Each new run resets ordinal to 1.

Cleanup uses the existing four quarter thresholds: floor(progress * 4 / target). Correct sorts count once regardless of Double Points. When the scene target is met, it stays fully clean for one running second, then transitions to the next dirty setting in 0.6 seconds. These phases belong to the engine scheduler, not JavaFX animation callbacks. The progress bar describes scene cleanup, not an Infinite finish target.

## Pools and eligibility

Cleaning uses the current setting's existing pool. Both clean hold and transition use this explicit generic pool:

- `banana-peel`
- `plastic-bottle`
- `aluminum-can`
- `cardboard-box`
- `newspaper`
- `snack-wrapper`

These existing classes describe specific verified conditions and ordinary waste/packaging suitable across settings. Clinical dressings, batteries and specialized electronics are excluded from the generic pool. No classification or educational fact changed.

At spawn, an item receives either the active cleaning scene's ordinal or an ineligible marker. Generic items never contribute to cleanup, even if they land in the incoming scene. An old themed item cannot overflow into a later ordinal or an already completed scene. All correctly sorted items still contribute to total correct, score, combo, speed and rewards. The engine discards its old shuffled trash bag when the scene/pool context changes; a falling item is never replaced or relabeled.

## Timing and rendering

Only RUNNING time advances InfiniteScenes and power-ups. PAUSED, focus-loss pause, Game Over and ordinary wrong-sort FEEDBACK freeze the scheduler. FEEDBACK retains its existing short spawn delay; excess update time is discarded before a fresh item can move. Large updates advance scenery only for the active item's actual elapsed travel time.

JavaFX renders the immutable InfiniteSnapshot: mode data, current/incoming settings, ordinal, cleanup counts, phase fraction and speed. Pixel blocks affect only the base scenery/litter canvas. Lanes are drawn afterward, with item tiles, bins, HUD and overlays above them. The playfield is reused through scene changes. Resizing redraws the current phase and does not restart it. Pause/focus also freeze quarter-removal animation.

## Console and testing

`levels` lists Infinite access and saved bests. `start infinite` begins an eligible run. `tick <seconds>` advances the same scheduler; output shows setting, scene ordinal, cleanup phase/counts, total correct and speed. `scores` lists the same saved boards; `retry` after Infinite Game Over means a fresh run.

Use the existing developer launchers to test locked access without modifying normal data. Automated tests use isolated storage and seeded streams, including more than three shuffled setting bags and seven real-window scene cycles. Check real keyboard holds, display scaling, focus changes and multiple full background bags on the school computer as well.
