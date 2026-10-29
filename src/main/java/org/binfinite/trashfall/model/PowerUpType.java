package org.binfinite.trashfall.model;

public enum PowerUpType {
    SLOW_MOTION("Slow Motion", 8), SHIELD("Shield Ready", 0), DOUBLE_POINTS("Double Points", 10);
    private final String label;
    private final double duration;
    PowerUpType(String label, double duration) { this.label = label; this.duration = duration; }
    public String getLabel() { return label; }
    public double getDurationSeconds() { return duration; }
}
