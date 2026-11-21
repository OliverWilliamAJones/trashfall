# Final scoring and Infinite balance — 1.2.4

Historical 1.2.4 record. The Infinite speed curve alone is superseded by [1.2.5](infinite-speed-1.2.5.md); other behavior remains.

Started clean at 6af69ad / 1.2.3, checkpoint feature/checkpoint-1-2-3, work branch feature/final-balance. No dependency, save-location or artwork changes. Environmental corruption stays removed.

## Six boards, independent levels

Only level-1 through level-5 and infinite remain. Each level starts score zero, including Continue. Retry resets the failed attempt to zero instead of retaining its earned points; old successful records and unlocks stay. Double Points still awards two points, correct progress/combo still advance once. Learning cards show the legitimate level-attempt result; the final completion screen has no combined score.

GameEngine no longer owns campaign eligibility or a carried-score checkpoint. Player's reset operation cannot accept a carried score. HighScoreRepository keeps version 1 and the existing atomic write policy. Its reader accepts up to 35 legacy rows and validates/ignores only obsolete campaign records. Existing valid level and Infinite records survive; writes contain at most 30 records across six boards. Clear High Scores retains its existing isolated, confirmed behavior. No real files are migrated or reset during development.

## Equal Infinite Mutation

The engine caches sorted stable IDs from the complete authoritative catalog (currently 38), each exactly once. One injected replacementRandom.nextInt(pool.size()) selects an index uniformly. No background weighting, original-ID exclusion or reroll. An identity selection still marks the falling item transformed and cannot trigger again. ID/name/category/lesson/sprite and mistake review follow the selected item. Standard Mutation still uses only its level pool, excludes the current ID and preserves hard-drop bypass. Scheduling, cooldowns and animation formulas are untouched.

## Speed from successful sorts

InfiniteConfig derives milestones from ordered standard targets, not the random background. Targets remain 15/25/30/40/50, hold 1 second and transition 0.6 seconds. Start is still 3.5 seconds. Velocity interpolates linearly:

| Total correct | Full-height duration | Meaning |
|---|---|---|
| 0 | 3.5 s | Comfortable start |
| 40 = 15 + 25 | 2.7 s | Level 5 speed |
| 55 = 40 + 30/2 | 2.25 s | Maximum; Level 5 velocity × 1.20 |
| Above 55 | 2.25 s | Capped |

The maximum uses **2.7 / 1.20**, not 2.7 × 0.8. The prior Infinite maximum was 1.8 seconds (0.5556 heights/second); the new cap is 2.25 seconds (0.4444 heights/second), deliberately slower than that former cap while 20% faster than Level 5. For odd future third quotas, half rounds up.

Generic hold/transition successes count toward run correct/speed, but remain ineligible for scenery cleanup. They can reach the milestones before the nominal scene boundaries. Without extras, 40 cleanup successes end scene 2 and another 15 reach halfway through scene 3. No wall-time gate or quota change is added. Mistakes, score bonuses, combo, theme, pause and scenery changes cannot advance/reset difficulty. Only a fresh item captures the new base; Slow Motion retains its existing temporary multiplier. The HUD displays the actual current item's base fall duration.

## Gold-frame cause and fix

GameScreen explicitly applied inline #a69869 borders to all four bins when Shuffle had 3 or 1 correct sorts remaining. These counters advance only on correct landings, so the warning could persist indefinitely while falling or making mistakes. It was unrelated to Double Points or Canvas state leakage. Removed that inline style and its counter read. Normal CSS selection, answer/error states, focus and accessibility remain. Shuffle stays clear through animation, labels/mapping, HUD icon and countdown. Actual Double Points retains its own effect title/playfield presentation only when active; Hazardous artwork is unchanged.

## Verification and preservation

[Pre-edit protected hashes](audits/final-balance-protected.json) cover all runtime assets/CSS and audio code. Real normal/developer progress, scores and audio preferences are never opened, modified or seeded for QA. Tests use isolated files or in-memory engines.

Focused engine checks cover legacy 35-row compatibility, all six boards, Retry/level independence, every deterministic Mutation index across backgrounds, identity once, transformed mistakes, unchanged standard pools, quota-derived monotonic speed, cap units, generic counts, pause/mistakes and Slow Motion/Double Points. Source GUI suites: FinalBalanceGuiTest, GuiSmokeTest, ChallengeGuiTest and EffectVisualGuiTest. FinalBalanceGuiTest covers every board at minimum/normal/large widths and bins before/setup/active/near-expiry/restore, with/without Double Points, overlapping Mutation, pause/resume, scenery and Retry. ScrollPane captures wait for actual FX pulses; this is GUI rendering, not gameplay time.

Final ordinary Maven counts, package identity, native smoke outcome and complete ZIP verification are in generated dist/final-balance-release-verification.txt. Physical held inputs, OS scaling, audible playback, school hardware and human difficulty balance still need playtesting.

![Normal bin panels through Shuffle and effects](screenshots/final-balance/bin-states.jpg)

Only the selected destination retains its white frame. Double Points' separate gold playfield/title presentation remains intentional.

![Five-level selection and successful-attempt score](screenshots/final-balance/scores-level-1-884.jpg)

![Separate Infinite scoreboard](screenshots/final-balance/scores-infinite-1040.jpg)

![Scenery changes retain run totals, speed and effects](screenshots/final-balance/after-scenery-transition.jpg)
