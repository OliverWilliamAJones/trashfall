# TrashFall

Version 1.2.5 · [Release notes](docs/output/release-notes-1.2.5.md) · [Infinite speed adjustment](docs/infinite-speed-1.2.5.md)

TrashFall is Team Binfinite’s Java OOP waste-sorting game. Move one falling item between four fixed columns and drop it into the correct bin. The JavaFX interface and console version share the same graphics-free engine.

## Play the Windows application

Open `dist\TrashFall\TrashFall.exe` after building the package. This application folder is generated locally and is **not included in the source repository**.

Copy or extract the **entire TrashFall folder**, including `app`, `runtime`, and the bundled legal notices. The executable alone will not work. Java and JavaFX are bundled, so the packaged game needs no separate Java installation or internet connection to play.

The packaging script targets Windows x64. Check the complete folder on your school computer before the demonstration; Windows ARM and 32-bit Windows are not supported by this script.

## Build and run from source

Open PowerShell in the project root—the folder containing `pom.xml` and `mvnw.cmd`. All commands below use that location.

Use a full **JDK 25 or 26**. Set `JAVA_HOME` to its folder or put its `bin` directory on PATH. The project compiles for Java 25 and uses JavaFX 25.0.2. Check your setup, then start the graphical game:

```powershell
java -version
javac -version
.\mvnw.cmd javafx:run
```

The Maven Wrapper downloads the pinned Maven version; a separate Maven installation is unnecessary. The first build needs internet to obtain Maven and dependencies. Later builds can use cached dependencies.

In NetBeans, choose **File → Open Project** and select this existing project folder. Select a JDK 25+ Java platform, then run the Maven goal `javafx:run`. Maven manages JavaFX dependencies; no manual JavaFX JAR setup is needed.

## Controls

| Action | Keys |
|---|---|
| Move one column left | Left arrow or A |
| Move one column right | Right arrow or D |
| Instantly drop one item | Space, Down arrow, or S |
| Pause or resume | Escape |

Each move or drop requires a fresh press. Release held keys after switching windows. On-screen buttons also work, with Pause at the top-right. Down and S are instant drops, not soft drop.

## Gameplay

The five levels are Hospital, School, Shopping Mall, Beach, and City Streets. Sort into Biodegradable, Recyclable, Residual / Non-recyclable, or Hazardous. Read each item’s name and condition; the highlighted bin shows its current destination.

Each level starts with 3 HP. A correct sort adds one correct-sort progress and increases combo. It normally awards 1 score point; Double Points awards 2 while progress still increases by only 1. A mistake resets combo and costs 1 HP unless Shield absorbs it. Correction feedback continues automatically; longer explanations are available through Review Mistakes after a clear or failure.

Consecutive correct sorts automatically activate randomized Slow Motion, Shield, or Double Points. Their intervals are 5, 6, 8, 10, and 12 for Levels 1–5. Slow Motion halves falling speed for 8 running seconds; Shield protects against one HP penalty; Double Points lasts 10 running seconds. Effects pause with gameplay and clear when an attempt ends.

High Scores ranks five successful attempts per level and five Infinite runs. Each level starts its own score at zero. Background litter clears in quarters; first clears show a skippable pixel reveal before the cards. [Score, storage, and cleanup details](docs/scores-and-cleanup.md).

Clearing levels saves unlocks locally. Previously unlocked levels remain replayable. Selecting a level starts with score 0; Continue carries score forward, and retry restores the failed level’s starting score. Read the learning cards before advancing. Clearing all five unlocks Infinite Mode: mixed settings, capped speed increases, continuous cleanup cycles, and a separate best score. Developer mode bypasses its lock. See [Infinite rules](docs/infinite-mode.md).

These are simplified teaching categories. Actual disposal follows local or facility rules; batteries and infectious clinical waste require different real collection systems. See the [educational sources](docs/educational-sources.md).

How to Play includes a 38-item illustrated guide. Mall introduces Mutation Line; Beach introduces Bin Shuffle; City and Infinite allow overlap. Watch correct sorts left and follow the live item/bin labels. [Challenge rules and speed tuning](docs/challenges-and-item-guide.md).

The Scrap Showman introduces uncleared standard levels. Story Recap replays encountered dialogue; Each left click reveals or advances immediately; Enter/Space also work. Previous revisits a line. Escape follows Back on ordinary pages, opens Settings from the title, and cancels the topmost popup first. Skip Scene is always available. Home Settings includes SFX volume, mute and Test Sound. [Story, sound and save details](docs/story-and-audio.md).

The home Settings gear offers separate confirmed resets for progress or high scores, affecting only the active normal/developer profile. [Area items, safety guidance and reset details](docs/area-items-and-settings.md).

## Tests and console

```powershell
.\mvnw.cmd test
.\mvnw.cmd test "-Dtrashfall.guiTests=true"
.\mvnw.cmd compile exec:java "-Dexec.mainClass=org.binfinite.trashfall.console.ConsoleRunner"
```

The optional GUI checks open a real window; keep it focused. Console commands include `levels`, `start 1`, `left`, `right`, `drop`, `tick 1.5`, `pause`, `continue`, `review`, `retry`, `menu`, `help`, and `quit`. Only `tick` advances console time.

## Rebuild the Windows package

Close the packaged copy you intend to replace, then run:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\package-windows.ps1
```

Repackage after code, CSS, or asset changes. Output is `dist\TrashFall`; preserve its legal notices when copying it. `build-info.txt` identifies the packaged source revision and build time.

## Developer testing

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\run-dev.ps1
powershell -ExecutionPolicy Bypass -File .\dist\TrashFall\run-packaged-dev.ps1
```

Developer mode makes all five standard levels and Infinite selectable without marking them completed. Its progress file is separate from normal progress. Build the package before using its launcher.

## More detail

- [Build, storage, and testing reference](docs/build-and-testing.md)
- [Game rules and deferred features](docs/game-design.md)
- [Architecture and OOP](docs/architecture.md) · [Class diagram](docs/class-diagram.md)
- [Educational sources](docs/educational-sources.md)
- [Artwork replacement](docs/art-assets.md) · [Asset credits](docs/asset-credits.md)
- [Verification history and limitations](docs/verification.md)
