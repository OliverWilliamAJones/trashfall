# Correct-sort pixel confetti — 1.2.6

Started clean at 3d9de50 / 1.2.5. Branch feature/correct-sort-confetti; checkpoint feature/checkpoint-1-2-5. No engine/model/storage/audio, controls, styles or balance changes. Proposal documents and diagrams are not edited.

## Behavior

Each distinct successful SortResult reference emits once, even if two consecutive records have identical fields. Repeated rendering does not emit again. Wrong results never emit, including Shield-protected mistakes. Receiving category comes from the resolved result; rendered bin-mouth bounds follow that category through actual Shuffle translations and resizing. Mutation uses the resolved item's actual category. Natural falls and hard drops share this path.

One unmanaged, mouse-transparent CorrectSortEffects Canvas draws the 16 approved cached sprites. Up to four 480ms bursts contain fourteen pieces each (56 maximum). If full, the oldest cosmetic burst is discarded; the new success always responds. Geometry is deterministic, using no gameplay/challenge/reward random stream. Positions snap to pixels, cropped pieces use their original hard-alpha pixel grid, and four disappearance groups replace smooth fading. Rise stays below 0.65 bin height and spread below 0.9 width; pieces are around 3–7 pixels. Current item and name rectangles are excluded, as are labels/controls/HUD by the local fan bounds.

The receiving sprite alone uses a base-anchored Scale: at most 4% vertical squash and 2% width expansion over 160ms. Parent Shuffle motion and its sprite fitting remain independent; label/layout/selection and physical mapping do not move because of the pulse. The existing frozen completion handoff uses only two board snapshots (pressed/settled), switching at 160ms. Confetti remains live over that frame for its short tail, without delaying saving, scores or the engine. There is no new waiting state.

The existing GameController presentation time advances effects. Pause/focus loss freezes them without catch-up; particles are dimmed and excluded from the Pause panel so frozen feedback cannot cover controls; a short burst may finish during unpaused challenge setup/restoration and ordinary feedback. Retry/new attempt/menu/story/teardown clear disposable visuals. Returning from review cannot resurrect the last clear. No reduced-motion preference currently exists, so none is added. SoundEvents and sound assets are byte-identical; this helper emits no audio and preserves the existing single-cue/priority policy.

## Assets and preservation

[Manifest/provenance](audits/confetti-assets.json) records all sixteen supplied hashes. Runtime directory: assets/effects/correct-sort. Original source atlas/HTML/reference assets are not shipped. All hashes, 32×32 dimensions, six-color palette, binary alpha and 2×2 logical pixels were checked before import. [Protected inventory](audits/confetti-protected.json) covers all other production Java/runtime resources. Real normal/developer progress, scores and audio preferences are never opened or reset for QA.

The requested browser preview could not open: browser policy disallowed local file URLs. No server/alternate-browser workaround was used. The supplied sprite-preview image, HTML trajectory/timing code and supplied reference capture were inspected instead, followed by actual JavaFX captures. This is a JavaFX implementation, not a transplanted web game.

## Checks and captures

Six focused tests cover identity deduplication, field-identical successes, wrong/Shield results, budget eviction, timing/pause/pulse/expiry, terminal/navigation/attempt lifecycle and sprite hashes/grid. CorrectSortGuiTest checks all receiving bins, natural/hard-drop, physical anchors through Shuffle/Mutation, overlap/Double Points, label stability, pause, menu/retry/new attempt, terminal tail, resizing and zero confetti alpha over the current name. Existing AudioTest and seven relevant GUI suites passed with separate JavaFX lifetimes. Targeted reruns followed a fixture correction, a real resize-order bug and final pulse/name-protection changes and a packaged inspection that caught Pause-panel layering; old assertions remain.

Representative captures were actually viewed at normal and smaller school-PC sizes. Final regression counts, package/native smoke, build identity, protected hashes and complete ZIP verification are in generated dist/confetti-release-verification.txt. Physical held input, audible sound, real OS scaling, school hardware and human perception remain manual checks.

![Receiving-bin fan at normal size](screenshots/correct-sort/fan-normal.png)

![School-PC window: next item name remains clear](screenshots/correct-sort/fan-small.png)

![Shuffled bins, Mutation cameo and active power-ups](screenshots/correct-sort/challenge-overlap.png)

![Final correct cue survives completion handoff](screenshots/correct-sort/terminal-tail.png)

![Frozen particles cannot cover Pause controls](screenshots/correct-sort/pause-panel-protected.png)

The first packaged smoke test caught the root effect layer drawing above the Pause panel. The final fix masks the panel, dims outside particles with the existing pause shade, and preserves their frozen ages. A pixel-alpha assertion covers the entire panel; the affected effect/navigation checks passed before the final clean rebuild. The initial candidate commit/build remains local history and is superseded by the final build identity.
