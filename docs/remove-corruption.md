# Original scenery restored — 1.2.3

Historical revision record. For current scoring, Infinite speed/mutation and bin cues see [1.2.4 rules](final-balance.md).

Started clean at 1dc7a4a on feature/creeping-slime; checkpoint feature/checkpoint-1-2-2, work branch feature/remove-corruption. This removes decoration only, without reverting the mixed 1.2.2 commit.

## What changed

SceneScenery now draws original artwork directly, then ordinary litter. Its sole corruption call and three dedicated classes (Corruption, SlimeLayout, PixelReveal) were removed. Deleted the 24-piece slime kit, its three configs/manifest, four older ground patches, old corruption.properties and obsolete dedicated tests. Removed the original ground-patch manifest registration. No tint, goo, masks, derived-image caches, toggle or replacement backgrounds remain.

[Inventory and pre-edit hashes](audits/remove-corruption.json) lists every deleted file and all retained runtime resources/Java files. Only SceneScenery, sprite-manifest and version metadata change in production. Model, engine, controls, story discovery, all save/audio code, litter and educational content remain byte-identical. Real progress, score and audio-preference files are never opened or changed for QA. No save migration.

## Preserved behavior

Recap cards, Escape/Settings/Back routes, immediate story input, held-key protection, Showman character/cameos/finale, challenges, power-ups, sound, scores, HP, retry and Infinite timing remain. Shared scenery in campaign, stories, previews, celebrations and both Infinite transition layers uses the same direct renderer. Cleanup still removes only ordinary litter over the existing 0–4 interpolation. Intentional board backing, story dimming and modal overlays remain.

## Verification

SceneryGuiTest retains mixed Recap/navigation/replay assertions and verifies every changed scenery pixel belongs to remaining litter, all five settings/stages and minimum/wide crops. Clean renders must exactly equal original cover rendering. Two simulated Infinite changes reset litter without recoloring backgrounds. StoryGuiTest retains story/finale/cameo checks and validates ordinary litter entries instead of removed goo. Existing cleanup, story-input, challenge and effect GUI suites are retained.

Final passed counts, packaged smoke limitations, retained hashes, JAR resource checks, final commit and complete ZIP hashes are recorded in `dist/remove-corruption-release-verification.txt`. Historical release notes, screenshots and audits remain historical evidence rather than runtime resources.

### Source checks actually run

Seven JavaFX suites passed in separate forks: SceneryGuiTest, StoryGuiTest, StoryPolishGuiTest, CleanupRenderingTest, EffectVisualGuiTest, GuiSmokeTest and ChallengeGuiTest. SceneryResourcesTest passed after a clean build, confirming the Showman manifest and all litter assets resolve and removed resources are absent. A retained old broad-filter assertion initially failed as expected; it was replaced with decreasing, small litter-footprint differences and the affected suite passed. No unrelated assertions were removed.

All 314 retained runtime-resource/production-Java hashes match the pre-edit baseline. All 37 inventoried owned files are absent; remaining literal resource references and the character manifest resolve. Model/engine stay graphics-free. The final ordinary Maven regression runs once in the clean package build. OS scaling, physical held-input behavior, audible sound and school hardware still require human checks.

![Original colors throughout cleanup: dirty, half clean, fully clean](screenshots/original-scenery/all-settings-cleanup.jpg)

All five settings retain identical original scenery colors as ordinary litter disappears. Representative gameplay, Recap and incoming Infinite captures were also visually inspected; green character/bin/UI artwork remains intentional.

![Gameplay preserves Showman, challenges, bins and ordinary litter](screenshots/original-scenery/gameplay.jpg)

![Encountered-only Recap cards are preserved](screenshots/original-scenery/recap.jpg)

![Second Infinite scene starts with normal colors and ordinary litter](screenshots/original-scenery/infinite-next.jpg)
