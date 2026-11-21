package org.binfinite.trashfall.model;
import java.util.List;

/** Active-run balance. Interpolate velocity; apply the resulting duration only to fresh items. */
public record InfiniteConfig(double startingFallSeconds, double milestoneFallSeconds, double maximumFallSeconds,
        int rewardInterval, double cleanHoldSeconds, double transitionSeconds, List<String> genericItemIds) {
    public InfiniteConfig {
        genericItemIds=List.copyOf(genericItemIds);
        if(!Double.isFinite(startingFallSeconds) || startingFallSeconds<=0
                || !Double.isFinite(milestoneFallSeconds) || !Double.isFinite(maximumFallSeconds)
                || maximumFallSeconds<=0 || milestoneFallSeconds<maximumFallSeconds || startingFallSeconds<milestoneFallSeconds
                || !Double.isFinite(cleanHoldSeconds) || cleanHoldSeconds<=0
                || !Double.isFinite(transitionSeconds) || transitionSeconds<=0 || rewardInterval<=0
                || genericItemIds.isEmpty() || genericItemIds.stream().anyMatch(String::isBlank)
                || genericItemIds.stream().distinct().count()!=genericItemIds.size())
            throw new IllegalArgumentException("Invalid Infinite configuration");
    }
    public static InfiniteConfig standard() {
        return new InfiniteConfig(3.0,2.2,1.8,12,1,.6,
            List.of("banana-peel","plastic-bottle","aluminum-can","cardboard-box","newspaper","snack-wrapper"));
    }
    private static void validate(List<LevelConfig> levels) {
        if(levels.size()!=5)throw new IllegalArgumentException("Infinite needs five ordered levels");
        for(int i=0;i<levels.size();i++)if(levels.get(i).number()!=i+1)throw new IllegalArgumentException("Unordered levels");
    }
    /** Quotas, not setting identity or hold duration, define the two correct-sort milestones. */
    public int firstSpeedMilestone(List<LevelConfig> levels) {
        validate(levels);return Math.addExact(levels.get(0).target(),levels.get(1).target());
    }
    public int capMilestone(List<LevelConfig> levels) {
        return Math.addExact(firstSpeedMilestone(levels),levels.get(2).target()/2+levels.get(2).target()%2);
    }
    /** Snapshot milestone band: 0 before first speed milestone, 1 before cap, 2 capped. */
    public int tier(int totalCorrect,List<LevelConfig> levels) {
        if(totalCorrect<0)throw new IllegalArgumentException("Negative correct-sort count");
        return totalCorrect>=capMilestone(levels)?2:totalCorrect>=firstSpeedMilestone(levels)?1:0;
    }
    public double fallSeconds(int totalCorrect,List<LevelConfig> levels) {
        if(totalCorrect<0)throw new IllegalArgumentException("Negative correct-sort count");
        int first=firstSpeedMilestone(levels),cap=capMilestone(levels);
        if(totalCorrect==0)return startingFallSeconds;
        if(totalCorrect==first)return milestoneFallSeconds;
        if(totalCorrect>=cap)return maximumFallSeconds;
        double start=1/startingFallSeconds,middle=1/milestoneFallSeconds;
        double speed=totalCorrect<=first ? start+(middle-start)*totalCorrect/first
            : middle+(1/maximumFallSeconds-middle)*Math.min(1,(double)(totalCorrect-first)/(cap-first));
        return 1/speed;
    }
}
