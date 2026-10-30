# Asset credits

## Small UI sample

[Generic Dark Pixel UI](https://flatus.itch.io/generic-dark-pixel-ui) by **Flatus**, licensed **CC0 1.0 Universal** on the official creator and download pages (inspected 2026-10-30). Downloaded `sheets.zip` from the creator; bundled only its unchanged `gdp_icons.png` (256 × 256) under `assets/ui/flatus/`.

JavaFX uses small heart, pause, clock and shield regions at 2× scale with smoothing disabled. No recoloring, Godot dependency, theme, script, font, or other sheet is included. Both official archives (`sheets.zip` and `GuiAssets.zip`) were inspected: neither contained a separate artwork license file. We preserve the creator's license declaration in `NOTICE.txt` and include the [official CC0 legal text](https://creativecommons.org/publicdomain/zero/1.0/legalcode.txt) as `CC0-1.0.txt` beside the PNG.

The navy/teal frames, matching button states, bin openings, Double Points text badge, neutral trash tiles, backgrounds and litter are code/CSS placeholders created for TrashFall. No generated artwork, external audio or redistributed font is used. Fonts come from the operating system. The reference concept was used for composition only; it is not bundled.

[Kenney UI Pack — Pixel Adventure](https://kenney.nl/assets/ui-pack-pixel-adventure) was considered but **not used**: the official ZIP link returned HTML during inspection. No Kenney files or license claims are attached to our sample. Neither inspected UI pack supplied a verified suitable trash sprite, so trash retains its labeled fallback. This is a layout sample, not final artwork.

## Runtime

Runtime components are OpenJDK (the selected packaging JDK) and OpenJFX. Preserve their bundled runtime legal notices when distributing the app folder. Maven and JUnit are development dependencies, not artwork.

When adding outside assets, record the title, creator, original URL, license, modifications and required attribution here before distributing a new package.

## School gameplay art sample

Original TrashFall placeholders (no external asset pack or generated reference image):

- `SchoolScenery.java`: grid-drawn classroom wings, windows, planters, trees, benches and paving; a separate removable litter pass uses the sample bottle/wrapper images.
- `assets/trash/banana-peel.png`, `plastic-bottle.png`, `snack-wrapper.png`: original transparent 32 × 32 integer-grid designs representing the existing named items. No names, conditions or classifications changed.
- `assets/bins/green.png`, `blue.png`, `gray.png`, `amber.png`: original matched shallow-frontal bins, transparent 32 × 32 PNGs. Category text and symbols are JavaFX content, not embedded in PNGs.

The original source geometry for all seven PNGs is `scripts/draw-sample-art.py`. Reproduction requires Python/Pillow for development only; the game loads bundled PNGs offline. The script uses rectangles/polygons, with no external image inputs, AI image service or third-party art. These are a limited code-native sample, not finished artwork for the whole game. Existing Flatus CC0 icons and their notices are unchanged. No additional packs were downloaded or bundled.

## HUD and item-label polish

The existing original banana peel, bottle and snack wrapper geometry was refined in `scripts/draw-sample-art.py`. The three 32 × 32 canvases remain transparent, with a shared dark outline; bottle highlights/ridges were clarified and the packet now has crimped ends, creases and a small silver inner tear. No brands, text or new classification claims were added. Red filled and dark lost hearts are original JavaFX pixel geometry in GameplayHud, replacing the previously used Flatus heart region. The unchanged Flatus sheet still supplies Pause, clock and Shield icons under the same CC0 notices. No new external artwork or pack was introduced.
