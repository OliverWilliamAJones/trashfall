package org.binfinite.trashfall.model;

/** Sequential level clears are enough to derive both completion and availability. */
public record ProgressProfile(int completedLevels) {
    public ProgressProfile {
        if (completedLevels < 0 || completedLevels > 5) throw new IllegalArgumentException("Invalid completion count");
    }
    public boolean isCompleted(int level) { validate(level); return level <= completedLevels; }
    public boolean isAvailable(int level) { validate(level); return level <= Math.min(5, completedLevels + 1); }
    public ProgressProfile complete(int level) {
        validate(level);
        if (!isAvailable(level)) throw new IllegalArgumentException("Level is locked");
        return new ProgressProfile(Math.max(completedLevels, level));
    }
    private static void validate(int level) {
        if (level < 1 || level > 5) throw new IllegalArgumentException("Level must be 1..5");
    }
}
