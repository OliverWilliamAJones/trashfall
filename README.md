# trashfall

TrashFall is Team Binfinite's Java OOP sorting game. Play five settings with four fixed bins, 13 concrete item types, learning cards and retry score protection. Both console and JavaFX use one graphics-free engine.

## Play the Windows application

The current automatic-powerups revision is packaged at `dist\TrashFall\TrashFall.exe`. Older copies under `dist\menu-level-selection` are stale.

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
| Drop the current item immediately | Space, Down arrow or S |
| Pause/resume gameplay | Escape |

Release each key before the next move/drop. On-screen buttons also work. Down and S are instant drops. There is no soft drop, rotation, wrapping or stacking. The highlighted bin is your current destination, not necessarily the correct answer. Read the neutral tile's name and condition.

Correct sorts give 1 point (2 during Double Points), 1 level progress and increase combo. Wrong sorts cost 1 HP unless Shield absorbs it, reset combo and show a correction. The next item spawns automatically after 0.5 simulated seconds; the correction remains for 2.5 seconds. Longer explanations are available through Review Mistakes after a clear or failure. Each level starts with 3 HP. Retry restores the score from the start of the failed level. Correct targets are 15, 25, 30, 40 and 50; a campaign from Level 1 requires 160 correct sorts, while its score depends on Double Points. Read three cards after each level and explicitly continue.

Losing focus pauses an active game. Resume deliberately; release held keys after switching windows. A key released outside the window may need one press/release to clear its safety barrier. Time stops during pause, mistake review and learning cards. The wrong-sort transition also freezes on pause.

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

All five core levels are implemented. Automatic power-ups are implemented. Bonus items, separate combo bonus scoring, saved high scores, infinite mode and changing cleanliness remain deferred. Tune `StandardLevels` after student playtests, rather than adding duplicate level subclasses.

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

## Developer testing and gameplay overlays

Developer mode is off by default. The explicit JVM option is `-Dtrashfall.dev=true`. It grants access to the five standard levels, keeps Infinite Mode disabled and shows Developer Mode on selection. Only actual clears are marked Completed. Normal access continues to use saved unlocks.

Source launcher: `C:\Users\User\Projects\TrashFall\scripts\run-dev.ps1`.
Packaged launcher: `C:\Users\User\Projects\TrashFall\dist\TrashFall\run-packaged-dev.ps1`.
From File Explorer, right-click the launcher and choose Run with PowerShell, or execute:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/run-dev.ps1
powershell -ExecutionPolicy Bypass -File dist/TrashFall/run-packaged-dev.ps1
```

The repository also provides `scripts/run-packaged-dev.ps1`, which opens the standard package. Launchers restore their environment after starting the game. Developer progress uses `%LOCALAPPDATA%\Binfinite\TrashFall\dev-progress.properties` (the same fallback directory as normal progress). For an injected normal test path, developer mode prepends `dev-` to its filename. Normal saves are never used for developer writes. Version 1 remains supported; version 2 records individual actual clears for out-of-order developer testing.

Pause is at the top-right. Pause and Game Over are modal overlays over the frozen board. Resume preserves the item and any between-item transition. Game Over offers Retry, Level Select and Review Mistakes. Review is optional and returns to the same failure/completion screen; history is in memory and clears on a new attempt. Console `tick 0.5` advances the automatic wrong-sort transition; `continue` advances learning cards only, and `review` prints the current attempt's explanations.

The package's `build-info.txt` identifies its source revision, build time and application hash. Copy the entire standard TrashFall folder, including its developer launcher and runtime.

## Automatic power-ups

Each level awards an automatic random effect at positive combo multiples: Hospital 5, School 6, Shopping Mall 8, Beach 10, City Streets 12. These playtesting intervals are in StandardLevels/LevelConfig; targets and base fall times are unchanged. Earning a reward keeps combo growing. Any mistake, including a shielded one, resets combo and the next milestone.

- Slow Motion: 50% automatic falling for 8 running seconds. Movement and instant drop remain responsive.
- Shield: absorbs the next wrong-sort HP penalty, then disappears. The mistake still earns zero points, resets combo and appears in review.
- Double Points: correct sorts award 2 score points for 10 running seconds, while progress and combo increase by only 1.

Rewards apply after the triggering item's score. Only inactive effects are eligible; different types coexist, duplicates never stack or refresh. If all are active, that milestone is skipped without banking a reward. Level-clearing items never award a new effect.

Effects and announcements use simulated running time. Pause/focus loss, mistake transitions and other non-playing screens freeze them. An update integrates Slow Motion expiry partway through movement. At exact Double Points expiry, a landing scores its normal point; a landing before expiry can still score 2. Excess time after landing never reaches the next item or its effects.

All effects and announcements clear on failure, completion, retry, level changes and menu/selection navigation. Effects are never saved. Retry rolls back bonus points along with ordinary points. The HUD shows the next combo milestone and active effects, with a separate nonblocking reward announcement. The console reports the same state; tick advances effect durations only while RUNNING.

Tests can inject a fourth GameEngine constructor argument for reward randomness independently of the trash Random. The three-argument seeded constructor uses a fixed independent reward seed; normal application launches use two fresh random streams. No manual power-up controls or runtime cheats were added.
