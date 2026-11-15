package org.binfinite.trashfall.model;
import java.util.Optional;
/** Immutable run/scenery data. Scene target belongs to its ordinal, never its setting identity. */
public record InfiniteSnapshot(int totalCorrect, int sceneOrdinal, LevelConfig setting, Optional<LevelConfig> incoming,
        int cleanupProgress, int cleanupTarget, CleanupPhase phase, double phaseProgress, int speedTier, double fallSeconds, int backgroundsCleared) { }
