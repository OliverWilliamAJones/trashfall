package org.binfinite.trashfall.model;

import java.util.Objects;

/** Read-only presentation snapshot. Shield uses zero because it has no countdown. */
public record ActiveEffect(PowerUpType type, double remainingSeconds) {
    public ActiveEffect {
        Objects.requireNonNull(type);
        if (!Double.isFinite(remainingSeconds) || (type == PowerUpType.SHIELD ? remainingSeconds != 0
                : remainingSeconds <= 0 || remainingSeconds > type.getDurationSeconds()))
            throw new IllegalArgumentException("Invalid remaining duration");
    }
}
