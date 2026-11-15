package org.binfinite.trashfall.model;

import java.util.*;

/** Immutable animation and physical-lane data; the view cannot commit a bin order. */
public record ChallengeSnapshot(Map<ChallengeType,Integer> remaining, Optional<Animation> animation,
        List<WasteType> order, double mutationThreshold) {
    public ChallengeSnapshot {remaining=Map.copyOf(remaining);order=List.copyOf(order);}
    public boolean active(ChallengeType type){return remaining.getOrDefault(type,0)>0;}
    public record Animation(ChallengeType type, boolean restoring, double fraction, double seconds,
            List<WasteType> from, List<WasteType> to) {
        public Animation {from=List.copyOf(from);to=List.copyOf(to);}
    }
}
