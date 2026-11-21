# Creeping Slime, Recap and input — 1.2.2

Historical implementation record. Environmental corruption was removed in 1.2.3; see [current scenery](remove-corruption.md). Other approved behavior remains.

Started clean at 8e59eb4 (1.2.1). Branch: feature/creeping-slime; checkpoint: feature/checkpoint-1-2-1. Final source/build/ZIP identity and native smoke results are recorded after packaging in `dist/creeping-slime-release-verification.txt`.

## Visual changes

The approved Creeping Slime Implementation V2 pack replaces the weak wash/block/floor-stain treatment with reusable goo. All 24 supplied PNGs are copied unchanged. Original clean backgrounds, litter, items, bins, fonts, Showman and sound remain unchanged. No generated dirty backgrounds, raw sheets or browser preview code are runtime artwork.

Corruption caches a derived image using the V2 reference's sepia/hue/saturation/contrast/brightness treatment. It composites at **0.44, 0.33, 0.22, 0.11, 0** for settled cleanup stages 0–4. Thus new dirty uses half the old maximum environmental tint. Goo keeps its vivid original palette and full true 0–4 removal progress. City/night and other themes were compared visually with the supplied revised references; the tint was not increased to make it more dramatic.

During fractional progress, PixelReveal clips a fixed ranked square grid from the current grade stage to the next. Goo and matching attachment rails dissolve in local three-source-pixel chunks using the same helper. At integer stages no checkerboard remains; at 4 the renderer returns immediately and clean output matches the original cover render exactly. No extra cleanup clock, score rule, RNG or per-square sound.

SlimeLayout separates viewport perimeter from authored 1672×940 world attachments. Top rims own corners and clip at 9.5% of scene height. Proportioned side strips begin below that depth with at least a 14px gap; their width stays within 5–6%. Bottom strips have their own zone. No separate corner caps are stacked. Matching rails share each segment's removal band; opaque connectivity checks rule out settled floating edge fragments. Perimeter dimensions round outward to whole pixels, retaining contact through fractional layout sizes.

Each theme has ten authored roof/curb/wall/floor accents. Ground footprints avoid Hospital water, School benches and Beach surf/vegetation. World accents remain clear of the bottom rim. A whole world attachment is omitted when its padded footprint would enter a viewport perimeter zone or be cropped, preventing disconnected roots or stacked blobs. Source coordinates follow the existing background cover transform; sprites preserve aspect and nearest-neighbor scaling. Rendering remains behind existing litter and gameplay/UI.

Only two graded images and two immutable perimeter layouts are cached. Grading allocates pixel data only on a cache miss; ordinary frames reuse images/layouts and batch clip rectangles. No global last-cleaned state. Missing decoration images/configuration degrade with a bounded diagnostic; shipped-resource tests still require every export.

![All five themes, stages left to right](screenshots/creeping-slime/cleanup-stages.png)

Each row shows 0%, 25%, 50%, 75%, 100% cleanup. The last column is original scenery with no goo, tint or litter. Detailed normal/minimum/wide and fractional captures are in the same folder.

## Recap and navigation

Recap shows encountered scenes only, in authored order. Empty history has one friendly sentence. Fully viewed scenes have no redundant status; partial scenes show a line count. Cards have original clean landscape banners and keyboard-accessible Replay controls, with natural height for wrapping. The actual padded scroll viewport selects three columns at 872px, two at 576px, otherwise one; maximum grid width is 1280px. Header and bottom-left Back stay outside the scroller. Replays reuse the same page instance, retaining scroll/focus and awarding nothing.

![Previous rows versus current cards](screenshots/creeping-slime/recap-before-after.png)

Before: the previous full-width rows with repeated status/unknown placeholders (unchanged from 1.2.0 through 1.2.1). After: encountered-only cards, without fillers or spoilers.

BackNavigation marks actual Back controls. Escape fires that same control/callback, including mistake review's real result parent and cleanup review's level-clear parent. Topmost Settings/confirmation/tutorial cancellation takes precedence. At the title, Escape opens the existing Settings. Gameplay still pauses/resumes; live story still uses Skip Scene; the isolated finale ignores ordinary story input. FreshKeys prevents held Escape from cascading through pages.

StorySession no longer uses the 180ms cooldown. Each distinct primary release-click (including counts 2/3) immediately reveals or advances once. Previous also responds without waiting for simulated time. One StoryView filter consumes the event; interactive ancestry and control bounds still protect Previous/Skip, including JavaFX's disabled-button repick. Right-click, drag and scrolling do not advance. FreshKeys still guards keyboard repeats and navigation input cannot drop the first item.

## Preservation and checks

[Protected hashes](audits/creeping-slime-protected.json): 287 original non-CSS runtime assets and model/storage/rule/input files. [Supplied sprite audit](audits/slime-assets.json) identifies all 24 unchanged exports. Test profiles, scores and preferences are injected temporary paths; real profiles are never opened, seeded or reset. Save schema remains version 3 with existing legacy migration. No educational claims or game balance changed.

Focused tests passed for immediate next/previous calls, encounter bounds, one-shot finale, current story migration, removal masks, tint cap, all sprite dimensions/palette/binary alpha, root connectivity, full padded source footprints and edge ownership/cache stability. Source GUI suites passed: SlimeGuiTest, StoryGuiTest, StoryPolishGuiTest, GuiSmokeTest, ChallengeGuiTest, CleanupRenderingTest, EffectVisualGuiTest and ReadabilityGuiTest. Relevant old fixtures now follow the approved Recap/rapid-input behavior while retaining their input, score and full-text assertions. Targeted reruns followed actual edits or fixture failures; the full normal regression is reserved for the final package build.

GUI evidence includes 0/1/7 encountered histories, natural ordering, one/two/three columns, replay preservation, title/modal/tutorial/result Escape routes, fresh key holds, click counts 1/2/3, minimum/normal/wide captures, all five cleanup stages/themes, fractional reveal, exact clean pixels, cache reuse, clean-to-dirty same-theme reset and two seeded Infinite transitions. The existing cameos, power-up layers, finale and cleanup review regressions passed. Historical 1.2.1 timing/click assertions were updated only where this brief explicitly supersedes them.

The preview HTML/JS, all sprite exports and supplied five-theme reference PNGs were inspected directly. Source captures were visually inspected against those references. Native package checks and final regression totals are recorded in the generated release evidence. Physical held keys, actual school-PC scaling/output, extended play and subjective visual/audio balance remain human checks. Component one-column/enlarged-text simulations do not claim actual OS scaling.

## Provenance

Approved modular artwork was AI-generated, then cropped/cleaned and exported to five flat colors with binary transparency. The supplied generation-prompts.json records that process; no hand-drawn authorship is claimed. No new art was generated during implementation. Existing licenses and sound provenance remain. The pack's browser checks validate its reference preview, not the Java implementation.
