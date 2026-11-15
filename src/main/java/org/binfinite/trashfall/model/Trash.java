package org.binfinite.trashfall.model;

import java.util.Objects;

/** Shared logical movement. No pixels or graphics dependencies belong here. */
public abstract class Trash implements Movable {
    private final String id;
    private final String name;
    private final double baseFallingSpeed;
    private int column;
    private double y;

    protected Trash(String id, String name, int column, double fallSeconds) {
        if (column < 0 || column > 3) throw new IllegalArgumentException("Column must be 0..3");
        if (!Double.isFinite(fallSeconds) || fallSeconds <= 0 || !Double.isFinite(1 / fallSeconds))
            throw new IllegalArgumentException("Fall time must be positive and finite");
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.column = column;
        this.baseFallingSpeed = 1 / fallSeconds;
    }

    public final void move(int direction) {
        if (direction != -1 && direction != 1) throw new IllegalArgumentException("Move one column");
        column = Math.clamp(column + direction, 0, 3);
    }

    @Override public final void update(double deltaSeconds) {
        if (!Double.isFinite(deltaSeconds) || deltaSeconds < 0)
            throw new IllegalArgumentException("Time must be finite and nonnegative");
        y = Math.min(1, y + deltaSeconds * baseFallingSpeed);
    }

    /** Transfer motion only to a fresh replacement with the same lane and base speed. */
    public final void continueFallFrom(Trash previous) {
        Objects.requireNonNull(previous);
        if(y!=0 || column!=previous.column || baseFallingSpeed!=previous.baseFallingSpeed)throw new IllegalArgumentException("Replacement motion mismatch");
        y=previous.y;
    }
    public final void hardDrop() { y = 1; }
    public final String getId() { return id; }
    public final String getName() { return name; }
    public final int getColumn() { return column; }
    public final double getY() { return y; }
    public final double getBaseFallingSpeed() { return baseFallingSpeed; }
    public abstract WasteType getCorrectBinType();
    public abstract String getSortingExplanation();
}
