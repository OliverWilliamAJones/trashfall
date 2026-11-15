# Artwork resources

The approved artwork is bundled under src/main/resources/assets and works offline. Restart after changing resources because images are cached. Rebuild the Windows package after any art, font, CSS or code change.

- trash/<catalog-id>.png: 38 transparent 112 x 112 item canvases.
- bins/green.png, blue.png, gray.png, amber.png: four 144 x 144 bins with built-in symbols.
- backgrounds/hospital.png, school.png, mall.png, beach.png, city.png: distinct clean scenery images.
- backgrounds/litter.properties: 16 source-normalized ground positions per setting, four cleanup groups each.
- ui/arcade/: matching 32px UI icons and frames/ nine-slice resources.
- fonts/: Jersey20-Regular.ttf and Jersey20-OFL.txt are the active bundled typeface/license. Legacy Pixelify Sans files remain for compatibility.

Do not bake text or rubbish into background replacements. Keep asset IDs and educational conditions consistent with the existing catalog. Display names can be shortened in AssetManager without changing model names or classification. Category colors are reinforced with symbols, live text and accessible names.

AssetManager trims transparent margins in memory and fits art inside its target box. The new sources are large enough for the approved 112px item treatment. Smaller lanes can shrink a sprite rather than allowing overflow. Smoothing is disabled. Missing trash PNGs retain one name-label fallback.

Board, HUD, item label and footer must stay opaque. Frames use 8px nine-slice borders. Keep control padding consistent across focus/press states. Gameplay cover cropping and litter coordinates must share the same transform; cleanup review uses the complete scene.

See [integration notes](approved-art-integration.md), [credits](asset-credits.md) and [architecture](architecture.md). Older sample-layout documents describe the previous art; this document and integration notes supersede their asset dimensions and placeholder status.

## Active power-up visuals

`assets/effects/` contains 11 clean transparent PNGs: three aligned 64×80 shield frames, three 8×8 snow shapes, a 16×16 gold corner and 8×6 repeatable edge, and three 72×24 title frames. Text is live Jersey 20. These are precise project pixel-grid drawings following the approved reference, without importing its shaded background. `scripts/draw-powerup-effects.py` reproduces only this new directory using standard Python. See [effect geometry, scaling and evidence](powerup-visuals.md).


The subsequent [power-up refinement](powerup-refinement.md) retains every original effect PNG unchanged. Shield still uses its three aligned images. The thicker border and raised plaque now use precise JavaFX pixel-grid drawing; SnowField draws 3px dots and occasional 7/9px crosses. The old snow/border/plaque PNGs remain bundled as reference/replacement assets. No new image cutouts, fonts or licenses were introduced.

The ten [area-item additions](area-items-and-settings.md) use the approved individual PNGs unchanged, with short live labels and full condition names in accessible text/model explanations. [SHA-256 manifest](audits/area-item-assets.json) identifies these exact bytes. The design master sheet, reference HTML and export script are not runtime assets and were not copied. Syringe/line strokes are fine at 112px; labels remain essential, especially on small or scaled displays. No approved sprite was redrawn to compensate. The home Settings button reuses `ui/arcade/settings.png`.


## V3 litter presentation

Each setting uses 16 authored pieces: five of each new exclusive type, two other fitting items and four generic pieces. Four ordered groups of four retain existing quarter-cleanup fades. Litter uses a 72px canvas at 1672px source width, scaled by the exact background cover transform with no old size clamp; nearest-neighbor sampling, sprite proportions and clipping remain. Hospital uses pavement, School courtyard tiles, City road and Beach sand. One Mall bag moves to exposed floor for normal-size visibility. Clean backgrounds and all sprites are unchanged; composite previews are never runtime assets. See [placement audit and captures](litter-and-copy-polish.md).
