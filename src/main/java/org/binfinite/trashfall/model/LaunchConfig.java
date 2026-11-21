package org.binfinite.trashfall.model;

import java.nio.file.Path;

/** Explicit launch policy. Developer saves always use a different file from normal saves. */
public record LaunchConfig(boolean developerMode, Path normalProgressFile) {
    public LaunchConfig { normalProgressFile = normalProgressFile.toAbsolutePath().normalize(); }
    public Path progressFile() {
        return developerMode ? normalProgressFile.resolveSibling("dev-" + normalProgressFile.getFileName()) : normalProgressFile;
    }
    public Path preferencesFile(){String override=System.getProperty("trashfall.preferencesFile");Path normal=override==null?normalProgressFile.resolveSibling("audio-preferences.properties"):Path.of(override).toAbsolutePath();return developerMode?normal.resolveSibling("dev-"+normal.getFileName()):normal;}
    public Path highScoreFile() {
        String override=System.getProperty("trashfall.scoresFile");if(override!=null){Path path=Path.of(override).toAbsolutePath();return developerMode?path.resolveSibling("dev-"+path.getFileName()):path;}
        return progressFile().resolveSibling(developerMode ? "dev-high-scores.properties" : "high-scores.properties");
    }
    public static LaunchConfig fromSystemProperties(Path normalFile) {
        return new LaunchConfig(Boolean.getBoolean("trashfall.dev"), normalFile);
    }
}
