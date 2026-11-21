# Challenges, item guide and learning review

Historical revision record. For current scoring, Infinite speed/mutation and bin cues see [1.2.4 rules](final-balance.md).

The requested source implementation is complete. Final clean regression, packaged identity and ZIP verification are recorded in the delivery/build verification note. This page supersedes the earlier unfinished-checkpoint status.

## Content and learning

The catalog contains 38 subclasses and unchanged approved PNGs. Pools contain 9/10/10/9/12 items, retaining every prior member and all twenty learning cards. Infinite themed pools inherit additions; its six-item generic pool is unchanged. How to Play tabs are Controls, Sorting, Power-ups, Item Guide, Challenges, Infinite. The guide shows each ID once across General and five settings, deriving actual location membership from StandardLevels. Mutation in Infinite can select any catalog ID.

Review Mistakes uses the captured actual item ID, item/category snapshots, bin images and labels, shared item lesson and Shield status. Only hazardous items have an extra Handle safely strip. Different mistakes remain individual cards. Back returns to the same result state; the empty state invents no data. History is attempt-only.

## Speed

Standard fall times: 6.0/5.0/4.0/3.3/2.7 seconds. Infinite base fall time is max(1.8, 3.5 - .20 × backgroundsCleared). A clear increments once at the cleanup target, before hold/transition; neither transition completion nor score adds a clear. New speed applies at next spawn. Slow Motion still applies its existing multiplier. Reward interval12, scene targets15/25/30/40/50, generic eligibility and hold1/transition.6 seconds remain.

## Challenge rules

ChallengeScheduler is graphics-free and owned by GameEngine. It receives separate Mutation, Shuffle and queue-order streams; replacement selection has a fourth independent stream. No spawn, reward or background random stream is consumed by challenges. Seeded callers can inject all four before play.

| Mode | Availability | First activation | Correct sorts per episode |
|---|---|---|---|
| Levels1–2 | None | None | None |
| Level3 | Mutation once | Uniform5 through target-minus5 | 5 |
| Level4 | Shuffle once | Uniform5 through target-minus6 | 6 |
| Level5 | Both; independent repeats | Independently uniform5–12 | 7 each |
| Infinite | Both; independent repeats | Eligible rolls from correct sort5 | 7 + min(3, clears), captured at activation |

Only correct landings advance counters. An activation landing never consumes its own episode count. Each type skips three subsequent correct landings after expiry; the fourth is eligible. Repeats require enough remaining standard sorts. Probability is min(.35,.12+.03×earlier eligible failed rolls). Inactive/ineligible/cooldown time does not age odds. The other challenge never changes a type's chance. Tied starts get independently randomized queue order without a joint-probability boost.

Intro duration is clamp(.9,1.8,1.8×sqrt(baseFallSeconds/4)); restoration is clamp(.3,.55,.3×sqrt(baseFallSeconds/1.1)). Each event captures its duration when queued. Expiries precede intros. Animations run sequentially with no intervening item; excess delta never advances the next animation or spawned item. CHALLENGE state consumes movement/drop, supports pause/focus loss and freezes scene, effect/reward and gameplay clocks. Fresh-key barriers survive state changes. Small numerical tolerance (1e-12 seconds) avoids missing exact simulated phase endpoints.

Landing resolution scores once, decrements challenges active for that item, queues expiry, updates existing cooldowns and independently evaluates starts. Correct-sort power-up awards remain unchanged. At a finite terminal landing the clear/score is recorded once at the legitimate target; required restoration finishes before learning/completion and never spawns another item. End/menu/retry/next level clear challenge state.

### Mutation Line

Timed falling at normalized anchor y=.40 replaces the item once with a different ID. Standard uses the full current pool; Infinite uses all38. Hard drop before a crossing bypasses mutation. Replacement preserves lane, exact y, captured base speed, spawn cleanup eligibility and item token. Because speed is invariant under replacement, existing Slow Motion integration is mathematically unchanged; replacement is processed before natural landing even for a delta crossing both anchors. Scoring, feedback, Shield and review use the replacement's methods/identity.

### Bin Shuffle

Uniform choice among all nine canonical derangements moves all four categories. Physical movement lanes remain fixed. Authority commits the new mapping atomically after setup and restores canonical order after expiry. All sorting and highlight routes use category-to-physical-lane mapping. The view moves each real sprite and label together through separated staging positions with modest sprite scaling; labels retain their font. Canonical sizing/positions return at endpoints. The board/footer/sidebar geometry never changes when challenges toggle.

A four-pixel coral stepped line with a dark edge, small imported icons and a permanently reserved challenge-status slot coexist with the existing power-up layer. Last-three warning text remains explicit; subtle outlines/tints change only with correct-count events. No dense blinking or full-screen tint is used. Reward toast and challenge status have separate fixed slots. No item falls during setup/restoration.

## Tutorials and storage

First automatic entry to Mall/Beach, including campaign Continue, shows the appropriate illustrated modal. Only Got it / Start records seen status. Back/Escape and separate on-demand level-card buttons never mark seen or start a run. Only actually unlocked Level3/4 cards contain focusable info buttons. Existing Hospital/Infinite safety acknowledgement remains.

Optional mutationTutorialSeen/shuffleTutorialSeen booleans extend existing version1/version2 properties. Absent means false; malformed booleans fail safely. Completion preserves flags, Reset Progress clears flags, and Clear High Scores preserves flags. Developer paths/bypass remain separate. Console uses ack mutation / ack shuffle then start/continue; tick advances the same engine animations. No real profile was seeded/reset for verification.

## Preservation and verification

Started from edc962b on feature/challenges-and-item-guide. Local milestones: 1a0454d speed, 724cbb7 scheduler, 66a9038 review/tutorial storage; subsequent integration joins them. All124 targeted protected hashes remain unchanged: old resources/litter/fonts/art, dependencies, scripts, SettingsPanel, FreshKeys and PowerUps. Fifteen item and three icon hashes match supplied validation. [Audits](audits/) retain original baselines. Model/engine graphics-import scan is empty.

Focused checks passed: speed/engine/reset suites; scheduler6; challenge engine7 (natural/hard-drop/large-delta/Slow-expiry/global-pool/eligibility/mapping/terminal cases); tutorial storage3 plus existing storage/reset tests; review GUI and flow; six-tab/access/overlap/transformed-review GUI; existing footer/effect GUI and full GUI navigation. Legacy helpers now route by physical mapping and explicitly drain challenge animations. The old scenery GUI fixture uses short live-play steps to keep items alive at the former 1.1s cap (historical fixture) rather than expecting an item to survive a1.3s tick. Assertions were adapted to new rules, not removed.

Visual inspection found and fixed reward-status overlap and mid-shuffle sprite occlusion; the affected checks were repeated. [Representative captures](screenshots/challenges/) show line setup, separated shuffle/restore, all-three-power-up overlap, minimum Help and actual-item review. The final package script supplies one clean normal regression; opt-in GUI checks run separately. Build-info and the generated package verification note identify the shipped commit and actual outcomes.

Remaining human checks: school hardware/OS scaling, physical held keys, extended play and fairness at peak speed. Automated events/captures do not establish human difficulty balance. Actual local disposal acceptance remains unconfirmed; the supplied NEA PDF could not be retrieved, so thermal-receipt exclusion is explicitly game collection policy.

## Design references

[JavaFX25 AnimationTimer](https://openjfx.io/javadoc/25/javafx.graphics/javafx/animation/AnimationTimer.html) supports the existing nonblocking FX frame loop; only elapsed seconds enter the engine. [Controls reminders](https://gameaccessibilityguidelines.com/indicate-allow-reminder-of-controls-during-gameplay/), [non-colour cues](https://gameaccessibilityguidelines.com/ensure-no-essential-information-is-conveyed-by-a-fixed-colour-alone/) and [avoiding flicker](https://gameaccessibilityguidelines.com/avoid-flickering-images-and-repetitive-patterns/) inform our design. The exact geometry, timings/probabilities and separated motion are project choices, not values prescribed by those sources.

## Final readability revision

The follow-up release 1.1.0 uses the slower values above, shared stable-ID ItemLessons, Jersey 20 reading text, responsive lesson comparisons, native dark scrollbars and authoritative mutation warning corners. Challenge scheduling, cooldowns and setup/restore formulas are unchanged. See [current verification and copy/font decisions](readability-polish.md).
