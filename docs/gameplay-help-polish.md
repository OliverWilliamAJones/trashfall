# Gameplay and help polish

Historical revision record. For current scoring, Infinite speed/mutation and bin cues see [1.2.4 rules](final-balance.md).

Started with a read-only audit of the clean checkout at `666e95e9284663a16ef5132c7c1f4277002c8ba2` on feature/menu-and-cleanup-polish. Parent fd76014 and previous cleanup/menu work were preserved. Origin remains the existing trashfall repository. Checkpoint: feature/checkpoint-gameplay-help-polish-666e95e. Work branch: feature/gameplay-help-polish. No push or merge.

[Starting SHA256 audit](audits/gameplay-help-protected.json) records 146 protected files. All match at the final comparison, with zero exceptions: engine/model/storage/console, controller/input/overlay, dependencies/wrapper, scripts, educational sources and approved assets. Board backing is still 75% navy. Normal and developer saves were never used by tests. Tests use in-memory engines or isolated files.

## Presentation changes

- Footer: centered two-line correction, full-height clickable buttons and a stable 36px acquisition/hint slot. A 1.1-second acquisition temporarily replaces the redundant hint; it never moves controls or covers feedback. The footer remains opaque.
- Corrections: a catalog-derived short name is looked up from the actual recorded mistake name. Accessible text retains the full condition and explanation. Review Mistakes is unchanged.
- Sorting: four bounded cards, four columns on wide pages and two on narrower pages. Each contains its bin, full category, existing catalog explanation and matching transparent example. The old unbounded bin row and disconnected gameplay tile are removed. Collection qualifications, scoring and explicit learning advancement remain below.
- Controls: contained bottle-over-Recyclable example with four evenly spaced labeled bins; two columns reflow vertically. Bindings, fresh presses, on-screen controls and focus guidance are retained.
- Power-ups: matching approved icons, readable effect cards, configuration-derived milestone table and skip/overlap/timing/reset notes. Infinite guidance is unchanged.
- Typography: Pixelify Sans regular for reading, bold for hierarchy; body 20px, secondary labels at least 16px. Actual rendered label fonts are asserted, including help, HUD and scores. Popup/list/tooltip selectors are covered. Bundled font cmap inspection confirms that ← → ↓ are absent: JavaFX uses per-glyph system fallback for these existing control symbols. Other text stays Pixelify; no new artwork or dependencies.

## View-only clocks

`FeedbackPresentation` observes stable immutable SortResult objects, plus RewardNotice sequence and attempt ID. A new wrong result starts a one-second highlight; a correct result clears it immediately. Repeated rendering cannot restart it. Pause, focus loss and the engine's ordinary mistake transition spend no highlight or acquisition time. A frame crossing out of FEEDBACK discards its excess visual time.

`RewardToast` uses the existing presentation clock, not a Timeline/thread. Its 32px native icon stays sharp. Square reveal: 0–0.16s; readable hold with a 2px settle: 0.16–0.85s; block dissolve: 0.85–1.1s. It cannot award effects or delay play. One badge and at most two pending notices are retained. Under an artificial burst exceeding that capacity, oldest pending visuals are discarded in favor of recent ones; observed sequences never replay. No missed engine notices are invented. Navigation, new attempts, results/learning and scene detachment clear this disposable state.

## Bounded verification

- `mvnw.cmd -B -ntp -Dtest=FeedbackPresentationTest test`: seven tests passed. Covers sequence/attempt identity, bounded rapid awards, freeze/resume, exact expiry, next-correct clearing, Shield, retry/exits, Infinite and actual falling during a toast.
- `mvnw.cmd -B -ntp -Dtest=GuiSmokeTest -Dtrashfall.guiTests=true test`: passed after correcting the enlarged HUD label's height. Existing event, campaign, cleanup, Infinite, effects and score assertions remain. Added help-card/demo bounds, milestone values and rendered-font assertions at 884×661, 1040×780 and 1870×1000 content sizes.
- `mvnw.cmd -B -ntp -Dtest=GameplayPolishGuiTest -Dtrashfall.polishGuiTests=true test`: passed in a separate toolkit lifetime. Caught retained canvas width, correction height and button glyph clipping; affected checks alone were rerun after fixes. Tests real rendering, large-to-minimum resizing, Shield correction, highlight expiry/clearing and scroll-to-bottom help content. It does not replay the campaign.
- The unchanged Windows packaging script passed `clean verify`: 83 checks passed, zero failures; three opt-in GUI tests were skipped in that invocation (the two affected suites passed separately). The cleanup renderer was unchanged and its prior evidence was reused. The standard package at 0338d29 launched once with an isolated target/packaged-startup profile; menu and revised help loaded. That real-window inspection exposed an awkward inside-word bin-name wrap, so the controls demo now receives 60% of the wide layout. A new no-split assertion passed at all three widths. This justified one final rebuild after the correction, with no second packaged startup. Build-info identifies the final clean source revision and JAR SHA256.

Representative actual JavaFX captures are in [screenshots/gameplay-help-polish](screenshots/gameplay-help-polish). Minimum/normal/large footer, all effects, correction, 2×2 Sorting and scrolled help were visually inspected. Wider Sorting has no former giant gap. The full flow test also covers empty/populated score views and paused/game-over layouts. Physical held-key behavior, school-PC display scaling and human playtesting remain manual checks. No gameplay or save policy changed.

Distribution: copy the entire generated TrashFall folder, including app and runtime. Normal launcher: dist/TrashFall/TrashFall.exe. Developer launcher: dist/TrashFall/run-packaged-dev.ps1 (`powershell -ExecutionPolicy Bypass -File .\run-packaged-dev.ps1`). The older dist/menu-level-selection/TrashFall copy is stale.
