> Historical design notes. Current resources, names, typography and dimensions are documented in [approved artwork integration](approved-art-integration.md).

# HUD and item-label polish

This presentation revision builds on the School sample. All engine rules, input handling, saves, educational conditions, scenery and mode policies remain unchanged.

The right HUD uses 17-pixel primary labels and 30-pixel score values at normal sizes, in a 280-pixel panel. Minimum windows use a 244-pixel compact panel with 14-pixel labels and 26-pixel values. Resize listeners update it even while paused. Context uses its actual content height rather than a fixed blank block; standard and Infinite information remain distinct. Countdown rows retain fixed heights. Original red/dark pixel hearts accompany accessible HP text. Restrained separators replace repetitive tiny frames.

The former top item bar is gone. `FallingItemView` follows normalized item coordinates, showing a sprite with a full-name label to its right, or left near the edge. Labels wrap at up to 246 pixels and stay within the board above the bins. A nearby above/below fallback is available for narrow spaces. Items without images use a single neutral label. The view is mouse-transparent and cannot change gameplay coordinates. Last-landed items remain visible during feedback/results, then the next snapshot replaces both image and name together.

`AssetManager` caches visible alpha bounds, trims transparent margins in memory, and uses whole-number scaling with smoothing off. Trash fits an 84-pixel visible-art box. Bins grow within their equal lanes, leaving 18 pixels of horizontal breathing room and space for full category text. Their normalized landing line remains y=1. No new raster pack or artwork service is required.

The three original PNG item samples keep 32 × 32 canvases: banana peel and bottle share a darker outline, the bottle has clearer highlights/ridges, and the wrapper has crimped ends, creases and a small silver inner tear. They remain a restrained geometry-based sample, not final production art. Other item fallbacks and the existing scenery remain intact.

## Checks and visual review

The focused real-window GuiSmokeTest passed after correcting clipped bin text, immediate resize behavior and the stress-screenshot fixture. Existing keyboard, focus, pause/results, learning/review, cleanup and Infinite assertions remain. New checks cover full names inside the falling area at edges/landing, responsive panel width, full bin/HUD labels and integer sprite scaling. Edge captures use a deliberately long immutable visual fixture without modifying a live engine or real profile. The Infinite all-effects fixture uses seeded in-memory state and 36 correct sorts without real time sleeps.

Representative captures in [screenshots/hud-and-item-labels](screenshots/hud-and-item-labels/) were inspected against the earlier School/side-HUD captures. They show a bottle label, long names left/right/near landing, a single fallback name, normal/maximized and minimum Infinite with three effects, pause and a lost-heart state. These are automated real-window captures with visual inspection, not physical held-key tests or a manual campaign playthrough.

Packaging performs the full non-GUI regression suite. Distribution uses the standard dist/TrashFall folder and developer launcher; build-info.txt identifies the final source commit. School-PC scaling and extended human visual approval remain open.
