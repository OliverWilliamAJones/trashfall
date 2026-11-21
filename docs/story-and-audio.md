# Scrap Showman, story and sound — 1.2.0

Historical implementation record. Environmental corruption was removed in 1.2.3; see [current scenery](remove-corruption.md). Other approved behavior remains.

Implemented on `feature/story-and-audio` from clean 1.1.0 (`c093c2c`). Local milestones `25ff89d` and `3b1a430` preserve the data/storage and integration stages. Final shipped identity is in `dist/TrashFall/build-info.txt`; post-build evidence is in `dist/story-release-verification.txt`.

## What changed

- First Start Game offers the intro, then selection. Uncleared standard attempts show their authored scene before existing safety/mechanic tutorials. Cleared levels and Infinite do not auto-play level scenes.
- The first new Level 5 victory saves its rewards immediately. Existing cleanup runs, then ending, 1.3-second defeat and explicit learning cards. Interrupted endings resume on Start Game without another award.
- Story Recap shows only encountered lines, in authored order. Unseen cards reveal no title or picture. Skipping does not invent viewing history; partial scenes remain replayable.
- All 29 full-cell frames are used without trimming. Challenge cameos read the existing scheduler fraction; gameplay geometry, durations, mapping and mutation crossing remain unchanged. Welcome alone blinks; text uses about 35 characters/second with punctuation pauses. Next/Enter/Space reveal, then advance; Skip remains available.
- Eight faint ground patches per setting reuse the existing four cleanup bands. Shared scenery rendering covers live play, Infinite and Before/After. Existing clean art and litter are untouched.
- Approved synthetic WAV effects provide quiet, prioritized feedback. Home Settings adds volume, mute and Test Sound. There is no music or voice-over. Optional typewriter ticks were deliberately omitted.

## State and saves

StoryCatalog is the single runtime source for immutable scenes/lines, translated exactly from the supplied story JSON into UTF-8 properties. StoryDirector coordinates gates; StorySession owns presentation time, exposure and one-shot continuation. Neither owns sorting or scoring. The console prints the same dialogue without sound or toolkit imports.

Progress format **3** retains completions, celebration count and tutorial flags, adding `introOffered`, `pendingEnding` and validated encountered line IDs. Versions 1/2 remain readable. Legacy Level 5 clears have no pending ending and no fabricated discovery. Unknown/invalid profiles remain protected from automatic replacement; explicit confirmed Reset Progress can replace them. Atomic replacement and nonfatal session fallback remain.

Normal saves stay under `%LOCALAPPDATA%/Binfinite/TrashFall` (fallback `.local/share/Binfinite/TrashFall` under user.home). Sound uses separate `audio-preferences.properties`, format 1: version, volume 0–1 and muted boolean. Developer files carry `dev-`. Reset Progress clears discovery/pending state; Clear High Scores preserves it; both retain sound preferences. Test overrides are `trashfall.progressFile`, `trashfall.scoresFile` and `trashfall.preferencesFile`, all redirected during packaged QA.

## Audio design

AudioService has silent/fake implementations. DesktopAudioService preloads all 36 mono PCM16/44.1 kHz cues off the FX thread. Four persistent SourceDataLine voices, a four-entry queue and a 150ms stale-request limit bound work. This standard Java alternative to Clips avoids closing/reopening differently sized clips. Software gain multiplies authored cue gain by user volume. Mute/focus loss/navigation discard pending sound. Missing devices yield one diagnostic and silent play; audio never drives rules.

SoundEvents compares typed immutable snapshots and stable result/item/reward identities. Priority chooses one stinger per observation; Shield replaces mistake, rewards can replace correct/combo, and warning/commit events deduplicate. No English parsing or rendering-triggered awards. The package explicitly includes `java.desktop`, still using only the existing three JavaFX modules.

## Verification and limits

Focused checks actually passed: StoryTest 6, AudioTest 4, CorruptionTest 1; existing progress/tutorial/reset suites; StoryGuiTest, SoundSettingsGuiTest, ChallengeGuiTest, AreaSettingsGuiTest, GuiSmokeTest, ReadabilityGuiTest, EffectVisualGuiTest and CleanupRenderingTest. The latter was explicitly enabled with `trashfall.cleanupRenderingTests=true`. GUI fixtures now follow real story gates and preserve their input/scoring/save assertions.

Source-window checks cover minimum 900×700 outer size (884×661 content), normal and wide/maximized-size layouts, enlarged dialogue text, partial Recap, tutorial cancellation, fresh Space barriers, both challenge setups/restores, pending ending/defeat and learning flow. Audio tests decode all cues, exercise dispatch/dedup and an injected missing mixer; these do not prove audible output. Representative [captures](screenshots/story) were visually inspected.

All 135 [protected hashes](audits/story-protected.json) must match; [approved exports](audits/showman-assets.json) identify the imported frames/audio. The initial restricted save inventory exposed no files; a full-visibility read-only hash baseline was captured before packaged QA, in ignored output, for the final comparison. Earlier automated checks use injected temporary paths. No real saves are seeded/reset.

The HTML preview was read, but interactive browser inspection was blocked because the browser tool could not safely identify Chrome's URL. Actual exported PNGs and JavaFX renders were inspected instead. Physical held keys, real OS 150% scaling, school-PC mixer/volume and extended human play remain manual checks. Source tests use automated key events and enlarged text, not physical-key or OS-scaling claims. Final clean regression, packaged smoke/audio status and archive identity are recorded after packaging in the release evidence file.

## Sources and provenance

The approved pack supplies original dialogue, AI-assisted character/corruption artwork and original procedurally synthesized effects. Its runtime exports and audio license are bundled unchanged. No assets, identities, scripts or voices were copied from reference games. Frame weights/acting are original project decisions, not assertions about another game's code.

- [Java Clip lifecycle](https://docs.oracle.com/en/java/javase/25/docs/api/java.desktop/javax/sound/sampled/Clip.html)
- [Java SourceDataLine](https://docs.oracle.com/en/java/javase/25/docs/api/java.desktop/javax/sound/sampled/SourceDataLine.html)
- [java.desktop module](https://docs.oracle.com/en/java/javase/25/docs/api/java.desktop/module-summary.html)
- [Temmie Chang interview](https://toby.fangamer.com/interviews/temmie/)
- [PlatinumGames animation discussion](https://www.platinumgames.com/official-blog/article/9863)

## Human playtest

Use a disposable developer profile. Check first intro/partial Recap, story→tutorial→game, Retry and Continue; clear City to inspect cleanup→ending→defeat→cards; interrupt/reopen a pending ending. Check both cameos while paused and at narrow size, all five dirty/clean scenes, muted play, Test Sound/volume, and ordinary keyboard control after leaving every new screen. Try the full folder on school hardware before distribution.

## Subsequent presentation revision

Version1.2.1 supersedes the Next button, small cameos,1.3s defeat and floor-only influence described above. See [current story/UI rules](story-ui-polish.md); save schema/audio exports remain unchanged.
