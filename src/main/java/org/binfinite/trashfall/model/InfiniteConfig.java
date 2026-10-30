package org.binfinite.trashfall.model;
import java.util.List;
/** Initial playtesting balance. Base fall time is applied only when an item is created. */
public record InfiniteConfig(double startingFallSeconds, int correctPerStep, double secondsPerStep,
        double minimumFallSeconds, int rewardInterval, double cleanHoldSeconds, double transitionSeconds,
        List<String> genericItemIds) {
    public InfiniteConfig {
        genericItemIds = List.copyOf(genericItemIds);
        if (!Double.isFinite(startingFallSeconds) || !Double.isFinite(secondsPerStep)
                || !Double.isFinite(minimumFallSeconds) || !Double.isFinite(cleanHoldSeconds) || !Double.isFinite(transitionSeconds)
                || minimumFallSeconds<=0 || startingFallSeconds<minimumFallSeconds || secondsPerStep<=0
                || correctPerStep<=0 || rewardInterval<=0 || cleanHoldSeconds<=0 || transitionSeconds<=0
                || genericItemIds.isEmpty() || genericItemIds.stream().anyMatch(String::isBlank)
                || genericItemIds.stream().distinct().count()!=genericItemIds.size())
            throw new IllegalArgumentException("Invalid Infinite configuration");
    }
    public static InfiniteConfig standard() {
        return new InfiniteConfig(3.5,10,.15,1.6,12,1,.6,
            List.of("banana-peel","plastic-bottle","aluminum-can","cardboard-box","newspaper","snack-wrapper"));
    }
    public int tier(int totalCorrect) {
        if(totalCorrect<0) throw new IllegalArgumentException("Negative correct count");
        return Math.min(totalCorrect/correctPerStep,(int)Math.ceil((startingFallSeconds-minimumFallSeconds)/secondsPerStep));
    }
    public double fallSeconds(int totalCorrect) {
        return Math.max(minimumFallSeconds,startingFallSeconds-tier(totalCorrect)*secondsPerStep);
    }
}
