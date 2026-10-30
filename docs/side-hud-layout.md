> Historical design notes. Current resources, names, typography and dimensions are documented in [approved artwork integration](approved-art-integration.md).

# Side HUD layout sample

This presentation revision keeps all engine, console, scoring, persistence and input policies unchanged. It does not replace final artwork or redesign menus and educational screens.

- A centered gameplay assembly is capped at 1180 × 940 logical pixels. The four-lane board uses the remaining width beside a 244-pixel right HUD, separated by 14 pixels. Bigger windows reveal surrounding scenery rather than very wide lanes. The existing 900 × 700 minimum window remains supported.
- The HUD distinguishes Score, Best and Combo; displays three HP indicators plus the only Pause button; and reads standard progress or Infinite scene/cleanup/total-correct/difficulty information. Its three fixed effect rows show inactive dashes, Ready for Shield, or remaining seconds. Values use already-loaded engine data.
- The item name has a fixed 62-pixel area above the lanes. Full conditions wrap there, including when an optional sprite is present. Corrections have 60 reserved pixels below the board, followed by a separate 22-pixel reward notice and compact movement/drop controls. These areas do not grow with each spawn or result.
- Scenery/litter are behind the navy board; lanes, items and bins are separate nodes/layers. Infinite pixel transitions repaint only scenery. The board and HUD are retained when pausing, losing focus, showing Game Over, or changing scenes. The first-clear snapshot includes the surrounding scenery.
- One square navy/teal code/CSS frame and button system is scoped to gameplay. Bins share a simple opening treatment, full category names, and the existing selected/incorrect/correct highlights. No category is revealed by an unsorted item.

`GameplayHud` is a presentation component. `GameScreen` composes it with the existing Board, a separate Scenery pane, feedback and overlays. Neither can spawn items or change scoring rules.

## Art sample and replacement

Only four small monochrome icons are drawn from Flatus's CC0 `gdp_icons.png`; see [asset credits](asset-credits.md) for the verified source and license notices. The Double Points badge is ordinary text. Panels/buttons/bins remain code-drawn placeholders. UI-only packs did not provide a verified trash sprite: neutral labeled tiles remain deliberately intact. No flags, generated images or runtime downloads were added.

Icon regions use classpath loading, integer 2× sizing and nearest-neighbor rendering. Missing sheets fall back to text. Future trash PNGs keep aspect ratio and disable smoothing; their full item name stays above the board. Future scenery images fit within their layer without stretching, with empty space when needed. See [art assets](art-assets.md).

## Visual playtest

Try standard and Infinite gameplay at minimum, normal and maximized sizes. Check long item names, the four aligned bins, Score versus Best, and all three effects. Use the on-screen controls and Space/Down/S, pause/resume, switch windows, and reach Game Over. Play several Infinite cleanup cycles and confirm the scenery changes while the item and HUD remain stable. Clear a standard level and inspect its celebration, learning cards and Before/After review.

Representative captures are in [screenshots/side-hud](screenshots/side-hud/). The all-effects capture uses an in-memory test level (target 100, reward interval 1) so all three effects can be shown reproducibly; those values are not production balancing.
