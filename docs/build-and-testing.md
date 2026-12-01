# Build, storage, and testing reference

Open PowerShell in the project root for these commands. The README covers the usual first run.

## Tool versions and cached builds

`pom.xml` targets Java 25 and pins JavaFX 25.0.2. Use a full JDK 25 or 26; the recorded development environment used Temurin 26.0.1. Maven Wrapper 3.3.4 selects Maven 3.9.11 through `.mvn/wrapper/maven-wrapper.properties`.

The first build downloads Maven, JavaFX, and build/test dependencies. Once the required dependencies are cached, run offline tests with `./mvnw.cmd -o test`. An offline build can still fail if a newly used Maven goal needs an uncached plugin. Packaged gameplay performs no dependency downloads.

## Console and test details

After compilation, the graphics-free console can run directly without Maven or JavaFX on its runtime classpath:

```powershell
java -cp target/classes org.binfinite.trashfall.console.ConsoleRunner
```

Console columns are numbered 0–3; the GUI labels them 1–4. `tick 0.5` advances the automatic mistake transition. `continue` advances learning cards, and `review` prints attempt explanations. The console shares normal progress with the GUI unless an isolated path is supplied.

JUnit checks use seeded randomness, simulated time, and temporary save locations. Reports are in `target/surefire-reports`. The opt-in real-window GUI test writes captures to `target/gui-smoke`; it is skipped by normal `test` and packaging runs. Its in-memory effect fixture exists only in test sources. Consult [verification history](verification.md) for checks actually run and remaining hardware limitations.

For an isolated source launch, use the existing JVM property:

```powershell
java "-Dtrashfall.progressFile=target/test-profile/progress.properties" -cp target/classes org.binfinite.trashfall.console.ConsoleRunner
```

That example intentionally uses a generated test location. Normal saves belong outside the project; see [save locations and formats](game-design.md#save-locations-and-formats).

## Developer launch details

`scripts/run-dev.ps1` and `scripts/run-packaged-dev.ps1` enable `-Dtrashfall.dev=true`. The packaged launcher is copied beside `TrashFall.exe`; the repository launcher opens the standard package. Both restore their process environment after launching.

With an injected progress path, developer mode prepends `dev-` to the filename. This keeps its writes separate from normal play even during isolated testing. Infinite Mode is available in developer mode without creating false clears; normal access requires all five actual standard clears.

## Packaging details

`scripts/package-windows.ps1` checks Windows x64 and a full JDK 25+, runs Maven clean verification, and collects the pinned JavaFX modules. It builds a runtime with `jlink` and an application folder with `jpackage --type app-image`. No WiX or installer-building tool is needed.

The script derives paths from its location. It clears generated `target` outputs and replaces its designated package folder, rejecting redirected output paths and a running executable at that destination. It does not close applications. A separate output can be requested explicitly:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\package-windows.ps1 -BuildFolder testing
```

That creates `dist/testing/TrashFall`; standard output remains `dist/TrashFall`. To open a freshly built standard package automatically, use `-Launch` instead. Rebuild after code, styles, or assets change. A failed build does not make an older executable current.

Distribute the whole folder and retain `runtime/legal` notices. `build-info.txt` records source revision, uncommitted-source status, UTC build time, and application hash. See [asset credits](asset-credits.md) for visual assets and runtime attribution, and test the complete folder on the actual school PC.

## Story and sound — 1.2.0

Progress format 3 reads v1/v2 and adds discovery/pending-ending fields. Separate audio preferences survive progress and score resets. Developer files remain isolated. See [schema, lifecycle and limits](story-and-audio.md). For isolated GUI/package QA set all three system properties: `trashfall.progressFile`, `trashfall.scoresFile`, `trashfall.preferencesFile`. Developer mode prefixes each injected filename with `dev-`.

Focused GUI suites are enabled individually: `trashfall.storyGuiTests`, `trashfall.soundSettingsGuiTests`, `trashfall.cleanupRenderingTests`, `trashfall.readabilityGuiTests`, `trashfall.effectVisualTests`. Use separate forks when running multiple JavaFX suites (`-DreuseForks=false`). A normal package build runs the full non-GUI regression; it does not enable these windows. The runtime includes `java.desktop` explicitly for standard Java sampled sound; no JavaFX media module is needed.

## 1.2.1 presentation checks

The new focused suite is `StoryPolishGuiTest`, enabled with `-Dtrashfall.storyPolishGuiTests=true`. Existing `StoryGuiTest` uses Previous and the4.6s finale. Separate JavaFX forks remain required when combining suites. All packaged smoke paths must override progress, scores and preferences; never run reset tests against real profiles. See [current implementation evidence](story-ui-polish.md).

## 1.2.3 scenery checks

`SceneryGuiTest` uses `-Dtrashfall.sceneryGuiTests=true`; combine JavaFX suites with `-DreuseForks=false`. It retains the responsive Recap/Escape checks and verifies original colors outside remaining litter at every cleanup stage and crop. Obsolete corruption-only tests are removed; StoryResponsiveTest remains. The package derives version 1.2.3 from pom.xml. Native smoke runs must override progress, scores AND preferences. See [scope/evidence](remove-corruption.md).

## 1.2.4 focused checks

FinalBalanceTest uses simulated time, indexed replacement randomness and temporary score files. FinalBalanceGuiTest is enabled by `-Dtrashfall.finalBalanceGuiTests=true`; use `-DreuseForks=false` alongside GuiSmokeTest, ChallengeGuiTest and EffectVisualGuiTest. It checks six boards and ordinary bin borders across challenge/effect lifecycles. Normal clean verify is supplied once by final packaging. All packaged QA must inject progress, scores AND preferences. See [rules and captures](final-balance.md).

## 1.2.6 correct-sort effects

CorrectSortEffectsTest runs in the normal regression. CorrectSortGuiTest uses `-Dtrashfall.confettiGuiTests=true`; combine GUI suites with `-DreuseForks=false`. Tests use simulated presentation time and in-memory/injected profiles. Final full clean regression runs once in packaging. See [scope and captures](correct-sort-confetti.md).
