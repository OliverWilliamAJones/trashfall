package org.binfinite.trashfall.model;

import java.util.Objects;

public record RewardNotice(PowerUpType type, long sequence) {
    public RewardNotice {
        Objects.requireNonNull(type);
        if (sequence < 1) throw new IllegalArgumentException("Reward sequence must be positive");
    }
}
