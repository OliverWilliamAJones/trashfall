# Asset credits

## Approved TrashFall artwork

The current five scenery backgrounds, 23 trash illustrations and four matching bins are original project artwork approved for TrashFall. The background compositions and palettes were developed separately for Hospital, School, Shopping Mall, Beach and City Streets. Backgrounds contain no baked-in litter. Item PNGs were normalized to 112 x 112 and bin PNGs to 144 x 144, with hard alpha edges and a 2x pixel grid. These are pixel-style illustrations, not a claim of hand-pixelled authorship or a rigorously indexed palette.

The Clean Arcade icons and nine-slice frames are original grid drawings supplied with the project artwork. Runtime icons are 32px PNGs; frame sources are 48px PNGs with 8px nine-slice corners. No third-party sprite pack is required for the current interface. The previous Flatus CC0 sheet remains available as a compatibility resource for the existing uiIcon helper and test; its notices are retained at assets/ui/flatus. Current gameplay uses assets/ui/arcade instead.

## Bundled font

Pixelify Sans Regular and Bold: Copyright 2021 The Pixelify Sans Project Authors. Licensed under SIL Open Font License 1.1. Static unmodified TTFs and the complete OFL license are included under assets/fonts. They are loaded from the application JAR and do not need installation or internet access.

- Source: https://github.com/eifetx/Pixelify-Sans/tree/main/fonts/ttf
- License: https://github.com/google/fonts/blob/main/ofl/pixelifysans/OFL.txt

Long educational text uses the existing operating-system font, which is not redistributed.

## Visual research references

These places informed the original background concepts; no reference photograph is bundled as a game asset:

- Hospital garden/bridges: https://cpgcorp.com.sg/project/khoo-teck-puat-hospital/
- Mall atrium/galleries: https://www.safdiearchitects.com/projects/jewel-changi-airport
- Beach shoreline/sunset: https://www.philippines.travel/activities/beaches
- City heritage architecture: https://whc.unesco.org/en/list/502

## Legacy sample

Generic Dark Pixel UI by Flatus, CC0: https://flatus.itch.io/generic-dark-pixel-ui . The unchanged gdp_icons.png and its NOTICE/CC0 license remain in assets/ui/flatus. The earlier scripts/draw-sample-art.py is historical authoring code for the replaced sample art; do not run it to regenerate the approved files.

## Runtime

OpenJDK and OpenJFX retain their bundled legal notices in the application runtime. Maven and JUnit are development dependencies, not artwork.

## Power-up effect additions

The transparent shield, snow, gold-border and plaque PNGs under assets/effects are project pixel-grid drawings prepared to follow the user-approved effect reference. The reference sheet is not bundled and no background-removal cutout is used. The repeatable authoring source is scripts/draw-powerup-effects.py. No third-party authorship or license is asserted for these new drawings; existing artwork and font notices are retained unchanged.

## Area-item additions

Ten approved project sprites were supplied with the Area Items v1 package: used syringe, contaminated glove, worksheet, broken crayons, paper bag, foam box, fishing line, broken flip-flop, street mask and cold cigarette butt. Their individual 112×112 PNGs are bundled unchanged. No third-party pack or additional license is asserted for these supplied additions. Existing credits and license notices remain in place. See [asset hashes](audits/area-item-assets.json).


## Approved location-item expansion

Fifteen additional 112×112 PNGs were supplied in the approved New Location Items v1 pack. The pack records generated project artwork exported on a 56px logical grid with nearest-neighbor scaling. Runtime files are copied unchanged; source images, preview sheets and exporter scripts were not imported. See [verified hashes](audits/new-location-item-assets.json). Existing notices remain unchanged.


## Challenge icons

The supplied approved Challenge Expansion v1 icons mutation-core, shuffle-arrows and mechanic-alert are bundled unchanged as64×64 project PNGs, normally drawn at24–32px without smoothing. Their [hash manifest](audits/challenge-icon-assets.json) matches the supplied validation. Line, status, paths and timing are code-native; no reference screenshots, generated masters or export scripts were imported. Existing genuine license notices remain unchanged.
