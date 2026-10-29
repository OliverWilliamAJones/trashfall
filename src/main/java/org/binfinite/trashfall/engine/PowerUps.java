package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.*;
import java.util.*;

/** Engine-owned state, with its own random stream. No view can activate an effect. */
final class PowerUps {
    static final double ANNOUNCEMENT_SECONDS = 2;
    private final Random random;
    private final EnumMap<PowerUpType, Double> active = new EnumMap<>(PowerUpType.class);
    private RewardNotice notice;
    private long sequence;
    private double noticeRemaining;

    PowerUps(Random random) { this.random = Objects.requireNonNull(random); }
    boolean has(PowerUpType type) { return active.containsKey(type); }
    double remaining(PowerUpType type) { return active.getOrDefault(type, 0.0); }
    List<ActiveEffect> snapshots() {
        return active.entrySet().stream().map(e -> new ActiveEffect(e.getKey(), e.getValue())).toList();
    }
    Optional<RewardNotice> notice() { return noticeRemaining > 0 ? Optional.of(notice) : Optional.empty(); }
    void award() {
        var eligible = Arrays.stream(PowerUpType.values()).filter(type -> !has(type)).toList();
        if (eligible.isEmpty()) return;
        PowerUpType chosen = eligible.get(random.nextInt(eligible.size()));
        active.put(chosen, chosen.getDurationSeconds());
        notice = new RewardNotice(chosen, ++sequence);
        noticeRemaining = ANNOUNCEMENT_SECONDS;
    }
    boolean consumeShield() {
        boolean consumed = active.remove(PowerUpType.SHIELD) != null;
        if (consumed && notice != null && notice.type() == PowerUpType.SHIELD) {
            notice = null; noticeRemaining = 0;
        }
        return consumed;
    }
    void elapse(double seconds) {
        if (!Double.isFinite(seconds) || seconds < 0) throw new IllegalArgumentException("Invalid elapsed time");
        for (PowerUpType type : List.copyOf(active.keySet())) {
            if (type == PowerUpType.SHIELD) continue;
            double left = active.get(type) - seconds;
            if (left <= 0) active.remove(type); else active.put(type, left);
        }
        noticeRemaining = Math.max(0, noticeRemaining - seconds);
    }
    void clear() { active.clear(); notice = null; noticeRemaining = 0; sequence = 0; }
}
