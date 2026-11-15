# Challenges and item guide: implementation status

This is an unfinished implementation checkpoint, not a completed release of the challenge brief.

## Verified content foundation

- Fifteen approved item subclasses/PNGs added without removing current pool members. Catalog: 38; pools: 9/10/10/9/12. Existing twenty facts and Infinite generic pool retained.
- Item Guide in How to Play: General plus the five settings, category-labelled image cards, conditions and membership derived from StandardLevels. Every catalog ID appears once. General includes the twelve specified common types; clinical dressing remains in Hospital. No mutation availability claim is shown before that mechanic exists.
- Mistake snapshots now capture stable itemId and Shield protection at landing. Review uses that ID for its image and displays selected/correct bin images and names. It no longer depends on fuzzy item-name reconstruction. Console retains record text.
- New artwork hashes match supplied validation. All 124 targeted protected files match, including existing resources/litter, scripts, fonts, PowerUps, SettingsPanel and FreshKeys.

Focused verification: ExpandedItemsTest (15 cases), AreaItemsAndResetTest (18 cases), ItemGuideGuiTest (1 real-window layout case at 884/1040/1870 widths): **34 passed, zero failures/errors/skips**. Full regression, broader visual inspection, review navigation and packaged checks have not yet run. Real profiles were never used.

## Still required before final packaging

1. Pure scheduler and immutable snapshots are implemented/tested. Engine landing/update/lifecycle integration remains required.
2. Natural-crossing Mutation with preserved anchor/column/base speed/cleanup eligibility, all-catalog Infinite replacement and hard-drop bypass; segment integration through Slow Motion and landing.
3. Uniform derangements, authoritative lane mapping, stable active episodes and canonical restoration; rendering/highlights must follow mapping.
4. Nonblocking code-native intro/outro rendering, status/warnings and fresh-key barriers; overlap, focus/pause lifecycle and console routes.
5. Optional persisted tutorial flags and engine acknowledgement are implemented/tested; first-use L3/L4 modals and separate accessible level-card info buttons remain required.
6. Speed rebalance is implemented and verified; challenge integration must preserve it.
7. Challenges Help tab in the requested six-tab order, final condition-aware lesson-card polish, final HUD/help updates and reference verification.
8. Targeted engine/GUI tests, full regression once, updated architecture/rules/verification documentation, final commit and a single standard package rebuild/startup after implementation is complete.

The current dist/TrashFall is still the earlier 24624c2 V3-litter build. Do not describe it as containing this checkpoint. The final package build has deliberately not been consumed before completing the brief.

## Speed milestone

Level 4/5 now use 3.1/2.5 seconds. Infinite uses max(1.1, 3.2 - .55 × backgroundsCleared), independent of correct totals/score/theme. InfiniteScenes increments clears only when a scene first reaches its cleanup target, before hold/transition. Spawn captures the current fall time; an already falling item keeps its speed. Snapshot/HUD/console expose clear count. Existing reward interval12, generic pool, target progression and transition timing remain unchanged.

Focused verification: InfiniteModeTest14 and AreaItemsAndResetTest18 passed. The old two-bag engine fixture reached the newly enlarged Hospital pool's finite target before finishing; its fixture now uses target100 with the actual pool, retaining both bag assertions. The affected GameEngineTest23 and new BackgroundSpeedTest2 then passed. No full regression or packaging run yet. No real profiles used.


## Scheduler milestone (not yet connected to live gameplay)

ChallengeScheduler and immutable ChallengeSnapshot/ChallengeType implement independent milestone samples and repeat opportunities, all nine uniformly selected derangements, captured active/animation durations, expiry-before-intro queues, sequential full animations with excess-time discard, atomic mapping commit, and three blocked subsequent correct events before repeat eligibility. The helper uses three explicitly injected random streams separate from gameplay randomness; GameEngine wiring is still pending. No live challenge is claimed at this checkpoint.

ChallengeSchedulerTest: six focused cases passed, covering single-use milestones, queued overlap, captured counters, atomic mapping, cooldown off-by-one, failed-roll aging, nine derangements, duration clamps and terminal restoration. These are helper tests, not engine/mutation/GUI integration tests. No full regression or package was repeated.

## Review and tutorial-storage milestone

Review cards now include a short actionable “In real life” row, retaining captured ID/image, selected/correct bin images/names, explanation and Shield marker. Individual errors remain separate; an empty completed attempt can enter/leave review without invented records and has encouraging copy. LearningReviewGuiTest and GameplayFlowTest passed five checks using in-memory fixtures. Representative captured-state visual inspection remains pending.

ProgressProfile now has optional mutationTutorialSeen/shuffleTutorialSeen booleans. Existing version1/version2 files default absent flags to false; invalid flag values fail safely. Completion preserves flags, Reset Progress clears them and Clear High Scores preserves them. GameEngine.markTutorialSeen requires READY/LEVEL_SELECTION and actual access to the appropriate level; it retains session acknowledgement with the existing nonfatal warning policy on write failure. Normal/developer paths are unchanged. TutorialProgressTest3, ProgressTest7 and AreaItemsAndResetTest18 passed (28 cases) in temporary profiles. No automatic tutorial modal or on-demand card button is wired yet; starting/opening a level does not itself mark seen.
