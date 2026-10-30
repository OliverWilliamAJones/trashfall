# Replacing placeholder art

The game works without external artwork; a small bundled CC0 UI icon sample now accompanies the code-drawn frames. See [credits](asset-credits.md) and [layout notes](side-hud-layout.md). JavaFX draws the backgrounds and bins, and `AssetManager` creates neutral labeled item tiles. Missing or unreadable images use those fallbacks. The current item's full name remains visible above the board even after adding sprites.

Put source images inside `src/main/resources/assets/`. They become classpath resources in the application JAR. Never reference a Downloads folder or an absolute machine path.

| Resource path beneath assets/ | Suggested dimensions | Requirements |
|---|---|---|
| trash/banana-peel.png | 256 × 256 | Transparent PNG |
| trash/food-scrap.png | 256 × 256 | Transparent PNG |
| trash/dry-leaf.png | 256 × 256 | Transparent PNG |
| trash/coffee-grounds.png | 256 × 256 | Grounds without a pod |
| trash/plastic-bottle.png | 256 × 256 | Clean empty drink bottle |
| trash/aluminum-can.png | 256 × 256 | Empty drink can |
| trash/newspaper.png | 256 × 256 | Clean paper |
| trash/cardboard-box.png | 256 × 256 | Clean cardboard |
| trash/snack-wrapper.png | 256 × 256 | Multilayer wrapper |
| trash/ceramic-cup.png | 256 × 256 | Broken ceramic, non-graphic depiction |
| trash/battery.png | 256 × 256 | Rechargeable lithium-ion battery |
| trash/discarded-electronics.png | 256 × 256 | Broken phone |
| trash/contaminated-dressing.png | 256 × 256 | Simple clinical dressing symbol, no graphic imagery |
| backgrounds/hospital.png | 1600 × 900 | Opaque, quiet background |
| backgrounds/school.png | 1600 × 900 | Opaque, quiet background |
| backgrounds/mall.png | 1600 × 900 | Opaque, quiet background |
| backgrounds/beach.png | 1600 × 900 | Opaque, quiet background |
| backgrounds/city.png | 1600 × 900 | Opaque, quiet background |

All trash images should have transparent margins and remain recognizable at roughly 48 × 48 display pixels. Keep labels as JavaFX text. Do not tint items by their correct category or encode answers in their borders. Backgrounds fit without distortion inside the surrounding scenery layer and receive a dark overlay; keep important details away from edges and do not embed text.

IDs match `TrashCatalog` and theme IDs match `StandardLevels`. To add an item, implement a shallow `Trash` subclass, register its constructor, research its explanation, add it to appropriate level pools and update tests/docs. Add credit and license details for any external art.

Restart after replacing assets because images are cached for the session. Rebuild the Windows package after any code, CSS or image change.

The current litter overlays and pixel cleanup frame are drawn in SceneScenery and CleanupPresentation. No image assets are required. Both gameplay and Before/After use the same scenery renderer.

The unchanged Flatus icon sheet lives at `assets/ui/flatus/gdp_icons.png`, with source/license notices alongside it. `GameplayHud` selects viewport regions at integer 2× scale. Do not stretch these tiny icons into larger artwork. The frame/button/bin treatment is CSS; there is no sprite dependency for it. Item and UI images disable smoothing, and absent resources retain working text fallbacks.

## Current School sample

Three 32 × 32 transparent PNGs now replace tiles for banana peel, clean empty PET drink bottle and multilayer plastic snack wrapper. They render at integer 2× scale with smoothing disabled; all other items retain neutral labels. Missing/corrupt PNGs fall back to labeled tiles. Full conditions always remain above the lanes.

The four bin PNGs use 32 × 32 source pixels, displayed at integer 3× scale. Their full accessible labels and symbols are JavaFX text. Original PNG geometry lives in `scripts/draw-sample-art.py`; this optional authoring script is not needed to build or play. School uses `SchoolScenery` rather than a flattened background PNG, with separate base/litter passes shared by all School appearances. Other settings keep their prior scenery. See [gameplay art sample](gameplay-art-sample.md).

## Current visible-art sizing and labels

`AssetManager.sprite` caches a copy trimmed to nontransparent pixel bounds, then uses the largest whole-number scale fitting the requested width/height. Trash fits an 84-pixel box and bin art fits each lane minus 18 pixels and a 144-pixel art height. Both preserve aspect ratio with smoothing disabled; the original PNG canvases are retained unchanged except the three intentionally refined item drawings. These common rules apply to future art with transparent margins.

The large top name bar has been replaced by `FallingItemView`: full names follow the object, preferring its right side and flipping left near the right edge. Names wrap at up to 246 pixels, clamp above the bins and use an above/below placement when neither side fits. Missing sprites produce one neutral name tile without a duplicate caption. See [HUD and item labels](hud-and-item-labels.md). Prior fixed-name-area descriptions describe the earlier sample, not the current interface.
