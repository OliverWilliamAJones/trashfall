# Infinite speed adjustment — 1.2.5

Started clean at e6aad02 / 1.2.4. Branch feature/infinite-speed; checkpoint feature/checkpoint-1-2-4.

Normal Infinite full-height durations are now **3.0 seconds at 0 correct, 2.2 at 40, 1.8 at 55 and afterward**. The explicit durations replace the prior Level 5 percentage formula. InfiniteConfig remains the sole balance configuration: it replaces its percentage field with absolute middle/cap durations and retains velocity interpolation. No user-facing speed setting is added. The first milestone method is named firstSpeedMilestone because it no longer represents Level 5 speed.

Milestone counts retain the existing quota derivation (15 + 25, then half of 30). Generic transition successes count as total correct but not cleanup; themes, mistakes, combo, points and scene changes never advance/reset the curve. New items capture the configured base; Slow Motion still applies its existing multiplier. Cleanup, challenge timing/scheduling/scaling, scoring, save data, bins, story, artwork, sound and styling are untouched. Help now describes the first milestone accurately. Campaign fall times remain 6 / 5 / 4 / 3.3 / 2.7 seconds.

Focused speed tests verify exact endpoints/cap, strict duration decrease before cap, linear velocity at every successful-sort count, background independence, generic counts, mistakes/pause, Slow Motion, bonuses and configuration validation. The pre-edit [protected hash inventory](audits/infinite-speed-protected.json) covers every other production Java/resource file. Real progress, scores and preferences are never opened or changed; GUI/package checks use injected temporary profiles.

Final regression counts, focused GUI results, current commit/package identity, native launch evidence and complete ZIP hash verification are in generated dist/infinite-speed-release-verification.txt. Physical held input, audible sound, display scaling, school hardware and subjective difficulty remain human playtests.
