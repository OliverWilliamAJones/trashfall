package org.binfinite.trashfall.fx;

import org.binfinite.trashfall.model.*;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Visual time only. Authoritative effect membership always comes from engine snapshots. */
final class EffectPresentation {
    static final double BLOCK_SECONDS = .55;
    private int attempt = -1;
    private Set<PowerUpType> active = Set.of();
    private SortResult observedSort;
    private double seconds;
    private double blockedAge;
    private int blockedColumn = -1;

    void observe(int attemptId, GameState state, List<ActiveEffect> effects, SortResult result, ItemView landed) {
        if(attemptId!=attempt) { clear(); attempt=attemptId; }
        if(state!=GameState.RUNNING && state!=GameState.CHALLENGE && state!=GameState.FEEDBACK && state!=GameState.PAUSED) { clear();return; }
        active=effects.stream().map(ActiveEffect::type).collect(Collectors.toUnmodifiableSet());
        if(result!=observedSort) {
            observedSort=result;
            if(result!=null && result.damagePrevented() && landed!=null) {
                blockedColumn=landed.column();blockedAge=0;
            } else {blockedColumn=-1;blockedAge=0;}
        }
    }
    void advance(double delta,boolean running) {
        if(!Double.isFinite(delta) || delta<0)throw new IllegalArgumentException("Invalid visual time");
        if(!running)return;
        seconds+=delta;
        if(blockedColumn>=0) {
            blockedAge+=delta;
            if(blockedAge>=BLOCK_SECONDS)blockedColumn=-1;
        }
    }
    boolean has(PowerUpType type) { return active.contains(type); }
    int shieldFrame() { return (int)(seconds*3.5)%3; }
    double seconds() { return seconds; }
    int blockedColumn() { return blockedColumn; }
    double blockedAge() { return blockedAge; }
    void clear() {attempt=-1;active=Set.of();observedSort=null;seconds=0;blockedAge=0;blockedColumn=-1;}
}
