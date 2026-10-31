# Raised title, snow and gold frame

Starting revision: `0956323a9d3538a1f9d05ac61e2a0abfc595e997`, clean feature/powerup-visuals checkout. Checkpoint: feature/checkpoint-before-powerup-refinement. Task branch: feature/powerup-refinement. History was preserved; nothing was pushed or merged.

[Starting protected hashes](audits/powerup-refinement-protected.json) cover 171 existing files. Every hash matches after implementation, with no exceptions. This includes engine/model/storage/console, all input and effect timing, GameScreen geometry, FallingItemView, help/HUD/footer/activation badge, CSS, scripts, dependencies, educational sources, fonts and every existing image. Only PlayfieldEffects is an existing production-code edit; three small presentation helpers and focused tests were added. No real profiles were loaded by tests.

## Approved reference and scope

The complete local powerup-preview.html source was read, including its default 24 particles, 48px/s snow and six-pixel gold frame. The browser connector was unavailable, and native Computer Use stopped because it could not verify Chrome's current URL. Interactive browser inspection is therefore unverified; no attempt was made to bypass that stop. The implementation follows the source and requested refinements. The preview's gameplay, sidebar, Shield geometry and layout were not imported.

## Placement and appearance

RaisedEffectTitle centers on the falling area, excluding the sidebar. It shows SLOW, DOUBLE POINTS, or SLOW · DOUBLE POINTS; Shield alone creates no title. All supported sizes fit a single line in bundled 20px Pixelify Sans. The opaque navy pixel frame has stepped corners, a dark outline, a pale edge and symmetrical small shoulders. Slow uses cyan; Double uses gold/amber; combined uses gold with cyan accent pixels.

The existing permanent root/gameplay top insets already reserve 42 logical pixels. The title needs at most 40 upward pixels, so no new padding, wrapper height, board translation or falling-distance change is needed. Its usual inward overlap is six pixels. When a newly spawned sprite, name or Shield reaches that margin, the title rises rather than clipping the collision. Tests check middle and outer lanes with tall, wide and large sprites, and confirm that the title stays on screen. Snow, border, Shield and BLOCKED retain a falling-area clip; the raised title is a separate unclipped sibling. Decorative nodes remain mouse-transparent and unmanaged, so activation cannot affect layout.

The new gold frame is six logical pixels overall, drawn inward with dark outline, amber shadow, gold body and a thin pale highlight. Stepped corners use axis-aligned paths; no blur or glow is involved. Its top edge joins the opaque plaque, and cannot cross the live text. The normal border returns immediately on expiry. There is no item-side ×2 marker.

## Snow and lifecycle

SnowField reuses arrays for a maximum of 24 particles: a five-column/four-row field at narrow widths (20), and six columns/four rows normally (24). Each initial cell has independent jitter, so the full height is populated as soon as Slow activates. Mostly 3px squares mix with a few 7/9px crosses. Speeds vary from 40 to 55 logical pixels per active second, with at most 1.5px lateral drift. A particle changes horizontal jitter only when it wraps off the top; the entire field never reshuffles. Alpha varies from .62 to .78. Primitive square drawing avoids raster filtering.

All time still comes from the protected existing EffectPresentation clock. No gameplay randomness is consumed and no second timer exists. A local snow start phase initializes the cloud on activation. Pause, focus loss and mistake transitions freeze the same active clock. Expiry removes snow/frame/title immediately; retries and navigation preserve existing clearing behavior. Shield PNGs, fitting, three-frame cadence, BLOCKED and fragments remain unchanged. Sidebar timers and the activation badge remain unchanged.

## Verification

- Four SnowField tests passed: count/initial horizontal and vertical coverage, size/speed diversity, simulated displacement, bounded recycling, repeatability, frozen time and resize phase.
- EffectVisualGuiTest passed with the real JavaFX toolkit/window and seeded in-memory Standard/Infinite engines. Retained lifecycle checks cover individual effects, all effects, pause/focus loss, expiry, Shield consumption, HP/combo/mistake records, retry, navigation and all three aligned Shield frames.
- New GUI assertions check centered readable titles, distinct clipping, gutter containment, nonintersection with sprites/names/Shield, middle-lane spawn clearance, exact six-pixel frame weight, and unchanged board/bin/sidebar/footer bounds on activation, overlap and expiry. Viewports: 884×661, 1040×780 and 1870×1000. A new assertion initially needed the controlled fixture's Label skin laid out before inspecting its rendered Text; that affected check was corrected and rerun.
- The existing GameplayPolishGuiTest passed separately, retaining footer/help/navigation assertions. No full campaign was replayed. The unchanged package script supplies the final one-time `clean verify` regression and standard build.

Representative [actual JavaFX captures](screenshots/powerup-refinement) were visually inspected, including small/normal/large overlap, middle-lane spawn, Shield-only and Infinite. Controlled close-ups exercise sprite geometry; full screenshots use the shared engine. Physical held-key behavior, school-PC scaling/performance and extended human playtesting remain unverified. Desktop browser inspection was blocked as described above; packaged startup can be process-verified separately without further desktop automation.

Current destination: dist/TrashFall, including TrashFall.exe and run-packaged-dev.ps1. build-info.txt identifies the clean source commit and JAR hash. Copy the whole folder, including app and runtime. The older dist/menu-level-selection/TrashFall package is stale.
