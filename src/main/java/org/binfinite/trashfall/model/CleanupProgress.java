package org.binfinite.trashfall.model;
/** Integer quarters work consistently for targets not divisible by four. */
public final class CleanupProgress {
    private CleanupProgress() { }
    public static int stage(int progress, int target) {
        if (target <= 0 || progress < 0 || progress > target) throw new IllegalArgumentException("Invalid progress");
        return (int) ((long) progress * 4 / target);
    }
}
