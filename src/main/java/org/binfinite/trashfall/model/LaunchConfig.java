package org.binfinite.trashfall.model;

import java.nio.file.Path;

/** Explicit launch policy. Developer saves always use a different file from normal saves. */
public record LaunchConfig(boolean developerMode, Path normalProgressFile) {
    public LaunchConfig { normalProgressFile = normalProgressFile.toAbsolutePath().normalize(); }
    public Path progressFile() {
        return developerMode ? normalProgressFile.resolveSibling("dev-" + normalProgressFile.getFileName()) : normalProgressFile;
    }
    public Path highScoreFile() {
        return progressFile().resolveSibling(developerMode ? "dev-high-scores.properties" : "high-scores.properties");
    }
    public static LaunchConfig fromSystemProperties(Path normalFile) {
        return new LaunchConfig(Boolean.getBoolean("trashfall.dev"), normalFile);
    }
}
