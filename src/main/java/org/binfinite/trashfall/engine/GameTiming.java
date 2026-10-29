package org.binfinite.trashfall.engine;

/** Durations in simulated gameplay seconds, frozen by pause/focus loss. */
public final class GameTiming {
    public static final double WRONG_TRANSITION_SECONDS = 0.5;
    public static final double INCORRECT_DISPLAY_SECONDS = 2.5;
    public static final double CORRECT_DISPLAY_SECONDS = 1.0;
    private GameTiming() { }
}
