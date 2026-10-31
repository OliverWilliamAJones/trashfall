# Active power-up visuals

## Preservation

Started clean at `5f0358b7ea474ccc486f0519ce02ec127ec20041`, branch feature/gameplay-help-polish. All 146 prior protected hashes matched. Checkpoint: feature/checkpoint-before-powerup-visuals. Task branch: feature/powerup-visuals. No reset, push or merge.

[Expanded starting audit](audits/powerup-visuals-protected.json) records 156 unchanged files: engine/model/storage/console, controller/input/overlay, existing JavaFX helpers, help/HUD/activation badge, CSS, dependencies, packaging scripts, educational sources and existing artwork/fonts. Final comparison: all 156 match, no exceptions. Only GameScreen integration and read-only FallingItemView bounds were changed in existing production code. New effect classes/assets are separate additions. Board backing remains 75%; item coordinates and layout are unchanged. Tests never load normal or developer player files.

## Artwork and rendering

The supplied sheet is a style reference, not runtime art. Eleven new transparent PNGs were drawn directly on a pixel grid, with hard alpha edges, no halo/background extraction and a restrained mint/cyan/gold/navy palette. `scripts/draw-powerup-effects.py` reproduces only assets/effects; it cannot overwrite approved old assets. No artwork download or extra runtime dependency is used. [New asset hashes](audits/powerup-effect-assets.json) identify the PNG resources for package checks.

| Files | Source size | Use |
| --- | --- | --- |
| shield-0/1/2.png | 64×80 | Same pointed silhouette, anchor and line thickness; only local highlights change |
| snow-0/1/2.png | 8×8 | Sparse native-size cyan/white pixels |
| gold-corner.png | 16×16 | Stepped corner, quarter-turn rotations |
| gold-edge.png | 8×6 | Repeated thin gold edge |
| plaque-mint/gold/combined.png | 72×24 | Nine-slice background for live effect titles |

All resources load once through AssetManager. Image smoothing is disabled; positions and shield destination dimensions use whole pixels. The hollow shield frame adapts to the actual visible sprite bounds with padding and stays inside the falling area. The three frames share identical alpha geometry, including at tall/wide destination sizes. Animation is 3.5 frames/second; no shape wobble or full-frame flash.

PlayfieldEffects is an unmanaged, mouse-transparent sibling behind the existing item/name. Its own rectangular clip ends at the actual bin-row layout position. It does not clip the original FallingItemView. Bins, labels, HUD, footer, scenery and overlays receive no new drawing. The gold frame covers only this smaller perimeter. Slow snow has 8/10/12 particles based on falling-area width, drifts slowly and never accumulates. Snow disappears immediately on authoritative expiry; no separate fade prolongs it.

The compact live plaque stays in the first free top slot that avoids the sprite, shield and name. It uses two short lines in narrow falling areas, and one combined line on wider areas. Shield consumption creates eight short-lived mint fragments and BLOCKED near the landed lane, with placement adjusted to keep the sprite/name readable. No extra item-side shield icon or ×2 badge was added. The optional +2 popup was omitted; existing score feedback remains.

## Lifecycle

EffectPresentation reads existing immutable ActiveEffect snapshots and stable SortResult identity, scoped to attempt ID. It never awards, expires or consumes an engine effect itself. A real damagePrevented result starts the .55-second BLOCKED visual once. A later unprotected sort immediately clears it. The transient remains anchored to the landed column rather than following a newly spawned item.

The existing focus-aware controller supplies active presentation time. Pause/focus loss and FEEDBACK freeze snow, frame cycling and the break transient; the first frame leaving FEEDBACK discards excess elapsed time. Native resize/layout can reposition a frozen drawing, but cannot advance its clock. Expiry/consumption update membership immediately from engine snapshots. Attempt-ending states, retry/new attempt and scene detachment clear visual state. There are no extra AnimationTimers, threads, callbacks or growing particle lists. The existing acquisition badge and sidebar countdowns are untouched.

## Verification and limits

- `mvnw.cmd -B -ntp -Dtest=EffectPresentationTest test`: five simulated-time cases cover membership/expiry, 3-frame timing, freeze/resume, protected-only breaks, repeated result identity, new mistakes, retry and navigation. These also run in the final standard regression.
- `mvnw.cmd -B -ntp -Dtest=EffectVisualGuiTest -Dtrashfall.effectVisualTests=true test`: passed in a real JavaFX toolkit/window with in-memory seeded engines. Covers individual effects and overlap; 884×661, 1040×780 and 1870×1000 content sizes; clipping above all bins; nearest-neighbor resources; identical shield alpha/anchors; tall bottle and wide box in both outer lanes; unchanged name placement; pause/focus; expiry, consumption, mistake penalty/combo/history, retry, navigation and Standard/Infinite. Real-window focus loss pauses and focus regain does not resume. It uses the actual visual clock to assert freezing independently of native one-pixel layout settling.
- `mvnw.cmd -B -ntp -Dtest=GameplayPolishGuiTest -Dtrashfall.polishGuiTests=true test`: existing focused footer/help regression passed in a separate toolkit run. Existing assertions were retained.
- Required final engine/model/input/storage/console regressions run once via the unchanged package script's `clean verify`. Old full-campaign and cleanup-renderer evidence is reused; neither was repeatedly replayed for this presentation-only change.

Representative [actual JavaFX captures](screenshots/powerup-visuals) were visually inspected. Tall/wide component close-ups are controlled rendering fixtures; full gameplay captures use the shared engine. Automated input/focus and simulated timing checks are distinct from human playtesting. Physical held-key behavior, school-PC DPI/performance and prolonged live-play evaluation remain manual checks.

The standard package is dist/TrashFall; build-info records its clean source revision and JAR hash. Copy the entire folder including app/runtime. The existing packaged developer launcher remains run-packaged-dev.ps1. The older dist/menu-level-selection/TrashFall copy is stale and is not this revision.
