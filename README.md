# trashfall

TrashFall is Team Binfinite's Java OOP sorting game. Play five settings with four fixed bins, 13 concrete item types, learning cards and retry score protection. Both console and JavaFX use one graphics-free engine.

## Play the Windows application

This menu revision is packaged at `dist\menu-level-selection\TrashFall\TrashFall.exe` while existing app sessions remain open.

After packaging, open `dist\TrashFall\TrashFall.exe`. Copy or zip the **entire `TrashFall` folder**, including `app`, `runtime` and legal notices. Copying only the executable will not work. The packaged game needs no Java installation, Maven, account or internet connection on the school computer.

This build targets Windows x64. Test it on the actual school PC before your demonstration; Windows ARM and 32-bit Windows are not supported by this packaging script.

## Build and run from source

Use a full **JDK 25 or 26**, with its `bin` folder on PATH or `JAVA_HOME` pointing to the JDK folder. Source is compiled for Java 25. The initial development machine has Temurin JDK 26.0.1; JavaFX 25.0.2 supports this combination. Maven 3.9.11 is pinned by the genuine Apache Maven Wrapper 3.3.4. You do not need to install Maven separately.

Open PowerShell in this repository root:

```powershell
java -version
javac -version
.\mvnw.cmd test
.\mvnw.cmd javafx:run
```

The first build needs internet to download Maven, JavaFX and test/build dependencies. Later builds can use cached dependencies (`.\mvnw.cmd -o test`). Packaged play never downloads dependencies.

In NetBeans, open this folder as a Maven project and select a JDK 25+ Java platform. Run the Maven goal `javafx:run`. Do not create a second project or manually add downloaded JavaFX JARs.

## Controls and rules

| Action | Control |
|---|---|
| Move one column left | Left arrow or A |
| Move one column right | Right arrow or D |
| Drop the current item immediately | Space |
| Pause/resume gameplay | Escape |

Release each key before the next move/drop. On-screen buttons also work. There is no soft drop, rotation, wrapping or stacking. The highlighted bin is your current destination, not necessarily the correct answer. Read the neutral tile's name and condition.

Correct sorts give 1 point, 1 level progress and increase combo. Wrong sorts cost 1 HP, reset combo and show an explanation. Each level starts with 3 HP. Retry restores the score from the start of the failed level. Correct targets are 15, 25, 30, 40 and 50; a perfect campaign started from Level 1 scores 160. Read three cards after each level and explicitly continue.

Losing focus pauses an active game. Resume deliberately; release held keys after switching windows. A key released outside the window may need one press/release to clear its safety barrier. Time stops during pause, explanations and learning cards.

The game uses simplified categories. Real disposal follows local or facility rules. “Hazardous” is a special-handling teaching category, not permission to mix batteries and infectious waste. See Help in the game and [educational sources](docs/educational-sources.md).

## Console version

```powershell
.\mvnw.cmd compile exec:java "-Dexec.mainClass=org.binfinite.trashfall.console.ConsoleRunner"
```

Enter `levels` to inspect unlocks, `start 1` (or another unlocked level number), `left`/`a`, `right`/`d`, `drop`, `tick 1.5`, `pause`, `continue`, `retry`, `menu`, `help` or `quit`. Console time advances only with `tick`; it is intentionally not real time. Bin columns are numbered 0–3 internally (the GUI labels them 1–4 for players).

After compilation you can also launch the console without Maven or JavaFX on its runtime classpath:

```powershell
java -cp target/classes org.binfinite.trashfall.console.ConsoleRunner
```

## Tests

```powershell
.\mvnw.cmd test
```

JUnit tests use seeded randomness and simulated time for sorting, boundaries, exact thresholds, retry rollback, pause, rejected commands, item factories, shuffled selection, immutable configurations and graphics-free engine imports. Input tests check held-key rejection and release barriers. Reports are in `target/surefire-reports`.

An additional GUI smoke test opens a real window and captures every screen. Run it on a desktop with the test window in focus:

```powershell
.\mvnw.cmd test "-Dtrashfall.guiTests=true"
```

It checks routed repeated key events, retry, all five levels and their learning screens, and two window sizes. Screenshots go to `target/gui-smoke`. This opt-in test is skipped by normal `test` and package builds.

## Build a fresh Windows app folder

Close any running packaged copy, then run from the repository root:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/package-windows.ps1
# To also open the resulting application:
powershell -ExecutionPolicy Bypass -File scripts/package-windows.ps1 -Launch
```

The script checks an x64 JDK, runs clean verification, collects pinned JavaFX modules, builds a runtime with `jlink` and uses `jpackage --type app-image`. No WiX or installer builder is needed. It replaces only its named generated package folder and leaves unrelated `dist` content alone. The Maven clean goal clears generated `target` outputs. Paths are derived from the script's location.

Output: `dist/TrashFall/TrashFall.exe`. **Rebuild after every code, CSS or asset change.** Copy the rebuilt whole folder to school. Preserve `runtime/legal` notices. If rebuilding fails, read the error and do not assume an older package contains your latest changes.

## Project guide

- [Game design and deferred extras](docs/game-design.md)
- [Architecture and four OOP pillars](docs/architecture.md)
- [Class diagram](docs/class-diagram.md)
- [Educational sources and local-rule limits](docs/educational-sources.md)
- [Replacing placeholder artwork](docs/art-assets.md)
- [Asset credits](docs/asset-credits.md)
- [Verification record](docs/verification.md)

All five core levels are implemented. Bonus points, combo bonuses, power-ups, saved scores, infinite mode and changing cleanliness are deliberately deferred. Tune `StandardLevels` after student playtests, rather than adding duplicate level subclasses.

## Local level progress

Start Game opens level selection without spawning trash. A fresh profile offers Hospital; clearing each level unlocks the next. Completed levels remain replayable. Infinite Mode is disabled and marked Coming soon.

Only completion/unlock progress is saved, at the legitimate level target before the cards are dismissed. Choosing any available level starts with score 0, HP 3, combo 0 and progress 0. Continue carries score forward; retry restores the current level's score checkpoint. Neither retry nor returning to the menu removes unlocks.

Windows save: `%LOCALAPPDATA%\Binfinite\TrashFall\progress.properties`. If LOCALAPPDATA is unavailable, the fallback is `user.home/.local/share/Binfinite/TrashFall/progress.properties`. Console and packaged/source GUI runs share this location. No account or network is involved.

Version 1 stores only `version=1` and `completedLevels=0..5`. Missing files start fresh. Invalid/incomplete/future formats use a fresh session with one warning, without rewriting the file on load. New clears save through a temporary file and atomic replacement when supported. Save failure keeps session unlocks and warns once. There is no reset button. Concurrent app sessions do not synchronize their in-memory profiles; use one playing session at a time.

For isolated testing, pass JVM property `-Dtrashfall.progressFile=<test-path>`; JUnit repository tests always inject temporary paths and GUI tests use an in-memory profile. The normal location is never used by automated tests.

To package beside an existing running copy:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/package-windows.ps1 -BuildFolder menu-level-selection
```

Copy the entire generated TrashFall folder as before. The script rejects rebuilding the specific folder whose executable is running and does not close applications.
