package org.binfinite.trashfall.engine;
import org.binfinite.trashfall.model.*;
import java.util.*;

/** Graphics-free scene scheduler. Only running gameplay advances this clock. */
public final class InfiniteScenes {
    private final List<LevelConfig> settings;
    private final InfiniteConfig config;
    private final Random random;
    private final List<LevelConfig> bag = new ArrayList<>();
    private LevelConfig current, incoming;
    private int ordinal=1, progress, backgroundsCleared;
    private CleanupPhase phase=CleanupPhase.CLEANING;
    private double phaseElapsed;
    public InfiniteScenes(List<LevelConfig> settings, InfiniteConfig config, Random random) {
        this.settings=List.copyOf(settings);this.config=Objects.requireNonNull(config);this.random=Objects.requireNonNull(random);
        if(settings.size()!=5 || settings.stream().map(LevelConfig::themeId).distinct().count()!=5)
            throw new IllegalArgumentException("Infinite needs five distinct settings");
        current=next();
    }
    private LevelConfig next() {
        if(bag.isEmpty()) {
            bag.addAll(settings);Collections.shuffle(bag,random);
            int end=bag.size()-1;
            if(current!=null && bag.get(end).equals(current)) Collections.swap(bag,0,end);
        }
        return bag.removeLast();
    }
    public int backgroundsCleared(){return backgroundsCleared;}
    public int ordinal(){return ordinal;}
    public int target(){return settings.get(Math.min(ordinal,5)-1).target();}
    public int progress(){return progress;}
    public LevelConfig setting(){return current;}
    public CleanupPhase phase(){return phase;}
    public int spawnEligibility(){return phase==CleanupPhase.CLEANING ? ordinal : -1;}
    public List<String> pool(){return phase==CleanupPhase.CLEANING ? current.itemIds() : config.genericItemIds();}
    public void correct(int spawnedScene) {
        if(phase!=CleanupPhase.CLEANING || spawnedScene!=ordinal) return;
        progress++;
        if(progress==target()){backgroundsCleared++;phase=CleanupPhase.CLEAN_HOLD;phaseElapsed=0;}
    }
    public void update(double seconds) {
        if(!Double.isFinite(seconds) || seconds<0)throw new IllegalArgumentException("Invalid time");
        while(seconds>0 && phase!=CleanupPhase.CLEANING) {
            double duration=phase==CleanupPhase.CLEAN_HOLD ? config.cleanHoldSeconds() : config.transitionSeconds();
            double used=Math.min(seconds,duration-phaseElapsed);phaseElapsed+=used;seconds-=used;
            if(phaseElapsed>=duration-1e-12) {
                phaseElapsed=0;
                if(phase==CleanupPhase.CLEAN_HOLD){incoming=next();phase=CleanupPhase.TRANSITION;}
                else {current=incoming;incoming=null;ordinal++;progress=0;phase=CleanupPhase.CLEANING;}
            }
        }
    }
    public InfiniteSnapshot snapshot(int totalCorrect, double itemFallSeconds) {
        double fraction=phase==CleanupPhase.CLEANING ? 0 : phaseElapsed/(phase==CleanupPhase.CLEAN_HOLD ? config.cleanHoldSeconds() : config.transitionSeconds());
        return new InfiniteSnapshot(totalCorrect,ordinal,current,Optional.ofNullable(incoming),progress,target(),phase,fraction,config.tier(totalCorrect,settings),itemFallSeconds,backgroundsCleared);
    }
}
