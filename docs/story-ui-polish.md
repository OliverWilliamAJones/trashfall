# Story and UI polish — 1.2.1

Historical implementation record. Environmental corruption was removed in 1.2.3; see [current scenery](remove-corruption.md). Other approved behavior remains.

Completed source revision on feature/story-polish, starting clean at 3ef851c. The checkpoint is feature/checkpoint-1-2-0. Final package revision, regression counts, launch limitations and ZIP checksum are recorded in `dist/story-polish-release-verification.txt` after the clean build.

## Changes

- Informational ScrollPanes keep identical unfocused/focused geometry. Their static surrounding frames remain. Keyboard focus/scrolling stays enabled; actionable descendants retain focus tokens, including slider/checkbox/scrollbar feedback.
- Primary release-click on non-controls reveals/advances a story. Drag, right-click and the second double-click do not advance. Previous goes back one session line, fully revealed; it cannot expose future lines in partial Recap. Focused buttons retain Enter/Space activation. All actions share the existing navigation/key barriers.
- Spoken text is 34px normally, 28px at widths below 950 or heights below 720. All 26 authored lines were checked at minimum content 884×661 with 42px text (an enlarged-layout check, not an OS150% claim). Instructions, Previous and Skip sit right-aligned beneath the left-aligned dialogue.
- Cinematic canvases are unmanaged visual children so prior wide dimensions cannot force a later narrow layout. A permanent scenery gutter sits left of the 500px-minimum board. The assembly reserves up to 240px horizontally plus 48px headroom on every gameplay screen, independent of challenge state. A sidebar below 1060px assembly width is 180px, with 24px effect icons; larger layouts retain 244/280px sidebar policy. CSS applies before layout to prevent first-frame truncation. Four lanes, bin trajectories, footer and top-right Pause remain.
- Mutation draws as a mirrored whole 160px-cell actor in an unclipped mouse-transparent sibling overlay. Its cached common opaque union, not independently trimmed frames, fits outside-left. Full-frame size adapts up to 352px; at minimum it is about 168px. Shuffle faces forward, centered near the board middle, up to 384px, with deliberate temporary overlap above bin labels. Actual opaque pixels were checked against overlay/board bounds; captures were inspected.
- Settings uses one 720px-wide framed panel with fixed header/footer and a scrollable middle. Sound comes first, with live percentage and no tick-number row. Progress follows with distinct described actions. Confirmations use concise bullets; Cancel preserves all state. Close remains reachable at minimum size.
- Existing corruption was extended, not recreated: the original floor tiles remain; a 10.5% dirty green wash and cached deterministic coarse blocks now share the same 0..4 cleanup input. They render behind litter/foreground, preserve each palette, and disappear completely at 4. The existing outgoing/incoming Infinite renderer is unchanged.

## Finale clock

StoryFinale is a plain-Java presentation snapshot. StorySession advances it only through the existing focused presentation clock. Resize changes drawing dimensions, not phase time. Ordinary input is inert during it; the pending-ending continuation occurs once after 4.60s.

| Active time | Presentation |
|---|---|
|0–0.75s|Fixed-order coarse pixel wipe of scenery/dialogue/controls to navy; distressed actor remains|
|0.75–1.25s|Eight discrete enlargement/recentering steps|
|1.25–4.25s|Shock 420, sag 440, compress 320, silhouette 100, burst 360, fragments 420, sparse 420, last 320, empty 200 milliseconds|
|4.25–4.60s|Empty navy hold, then existing explicit learning flow|

The actor uses roughly 82% full-cell content height, giving about 66% opaque height for the distressed body; fragments remain bounded. The approved WAV is unchanged: its noise burst starts 0.32s into the file, so the one-shot is scheduled at 2.21s to meet visible burst 2.53s. Navigation/focus/mute stop audio; late stale cues are discarded. No sound drives gameplay.

## Preservation and verification

[Protected audit](audits/story-polish-protected.json) covers all non-CSS runtime resources and key rule/save/input sources. No new art/audio, dependency changes, save migration or educational edits. Real save files were not opened, seeded or reset; all runs use explicit disposable paths.

Focused StoryPolish/Story/Audio/Corruption checks:14 passed. Source GUI suites passed: StoryGuiTest, StoryPolishGuiTest, SoundSettingsGuiTest, ChallengeGuiTest, GuiSmokeTest, ReadabilityGuiTest, EffectVisualGuiTest, CleanupRenderingTest. Relevant fixtures were adapted to Previous, the 4.6s finale and the intentional sidebar breakpoint while retaining full-text/input/scoring checks. Failed targeted runs exposed first-frame CSS truncation, an old-size cinematic canvas and fixture assumptions. The first packaged mouse check also exposed disabled-Previous click retargeting; the control-bounds guard and exact regression cover it. Native inspection also caught white snapshot padding at wipe start; an explicit navy snapshot fill and pixel assertion remove it. Corrected final commits/packages supersede those test candidates; only affected checks were repeated. The final normal regression is run once by packaging.

[Representative captures](screenshots/story-polish) include minimum/normal/wide actors, isolated finale, Settings/confirmation, enlarged story, Recap focus and all five dirty/quarter/half/three-quarter/clean comparisons. The filter test compares the exact background cover transform: dirty changes over 80% of pixels; clean matches the original scene exactly. Two seeded Infinite clean→transition→dirty cycles verify renderer reset. Source tests simulate mouse/key events and time; they do not prove physical held-key behavior or human perception.

Remaining human checks: actual OS125–150% scaling, physical keys/mouse dragging/wheel, subjective cameo/green-filter/audio balance, long sessions and school hardware. Packaged native interaction results and any tool blockers are reported separately in the generated release evidence. No push, merge, tag or publication.


## Subsequent 1.2.2 revision

[Current Creeping Slime/Recap/input rules](creeping-slime.md) replace the faint wash with V2 modular goo, replace full-width Recap rows, and remove the story cooldown/double-click rejection. The larger cameos, Settings and 4.6-second finale remain.
