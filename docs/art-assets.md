# Replacing placeholder art

No external art is required. JavaFX draws the backgrounds and bins, and `AssetManager` creates neutral labeled item tiles. Missing or unreadable images use those fallbacks. The current item's full name remains visible above the board even after adding sprites.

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

All trash images should have transparent margins and remain recognizable at roughly 44 × 44 display pixels. Keep labels as JavaFX text. Do not tint items by their correct category or encode answers in their borders. Backgrounds stretch to the board and receive a dark overlay; keep important details away from edges and do not embed text.

IDs match `TrashCatalog` and theme IDs match `StandardLevels`. To add an item, implement a shallow `Trash` subclass, register its constructor, research its explanation, add it to appropriate level pools and update tests/docs. Add credit and license details for any external art.

Restart after replacing assets because images are cached for the session. Rebuild the Windows package after any code, CSS or image change.

The current litter overlays and pixel cleanup frame are drawn in SceneScenery and CleanupPresentation. No image assets are required. Both gameplay and Before/After use the same scenery renderer.
