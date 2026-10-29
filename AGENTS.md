# TrashFall project rules

Keep all work in this repository. Preserve existing Git history; do not push unless requested.
Use `feature/<short-description>` for new work. Never create or recreate branches beginning with `codex/`; preserve existing history.
Use Java 25-compatible source, JavaFX 25, Maven Wrapper, and JUnit 5.
Model and engine must never import JavaFX, Swing, or AWT. Front ends send commands to one engine.
Do not expose mutable engine-owned items or player objects to the view. Use immutable snapshots.
Keep four fixed lanes, fresh-press controls, retry score rollback, and explicit learning-card advancement.
Research disposal claims and update docs/educational-sources.md when changing items or facts.
Do not add optional features or unnecessary frameworks without a request.
Build/test: `.\mvnw.cmd test`; GUI: `.\mvnw.cmd javafx:run`.
Console: `.\mvnw.cmd exec:java "-Dexec.mainClass=org.binfinite.trashfall.console.ConsoleRunner"`.
Package: `powershell -ExecutionPolicy Bypass -File scripts/package-windows.ps1`.
After changing code or resources, rebuild the package. Never commit target/, dist/, credentials, or local settings.
Keep the class diagram and documentation consistent with implementation. Test rules with simulated time and seeded randomness.
