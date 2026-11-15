package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.*;
import java.util.*;

/** Correct-landing opportunities only. This helper never reads a frame clock or gameplay RNG. */
public final class ChallengeScheduler {
    private static final List<WasteType> CANONICAL=List.of(WasteType.values());
    private static final List<List<WasteType>> DERANGEMENTS=derangements();
    private final EnumMap<ChallengeType,Episode> episodes=new EnumMap<>(ChallengeType.class);
    private final ArrayDeque<Transition> queue=new ArrayDeque<>();
    private final Random orderRandom;
    private final boolean infinite;
    private final int level,target;
    private List<WasteType> order=CANONICAL;
    private double elapsed;
    private static final class Episode {
        final Random random;
        int first,remaining,cooldown,failed;
        boolean started,queued;
        Episode(Random random){this.random=Objects.requireNonNull(random);}
    }
    private record Transition(ChallengeType type,boolean restoring,int duration,double seconds,List<WasteType> to) { }

    public ChallengeScheduler(int level,int target,boolean infinite,Random mutationRandom,Random shuffleRandom,Random orderRandom) {
        if(level<1 || level>5 || target<=0)throw new IllegalArgumentException("Invalid challenge level");
        this.level=level;this.target=target;this.infinite=infinite;this.orderRandom=Objects.requireNonNull(orderRandom);
        for(var type:ChallengeType.values()) {
            var e=new Episode(type==ChallengeType.MUTATION?mutationRandom:shuffleRandom);episodes.put(type,e);
            if(!infinite && available(type)) {
                int max=level==5?12:target-duration(0);
                if(max>=5)e.first=5+e.random.nextInt(max-4);
            }
        }
    }
    private boolean available(ChallengeType type){return infinite || level==5 || (level==3 && type==ChallengeType.MUTATION) || (level==4 && type==ChallengeType.SHUFFLE);}
    private int duration(int cleared){return infinite?7+Math.min(3,cleared):level==3?5:level==4?6:7;}
    public static double introSeconds(double baseFallSeconds){validateSpeed(baseFallSeconds);return Math.clamp(1.8*Math.sqrt(baseFallSeconds/4),.9,1.8);}
    public static double restoreSeconds(double baseFallSeconds){validateSpeed(baseFallSeconds);return Math.clamp(.3*Math.sqrt(baseFallSeconds/1.1),.3,.55);}
    private static void validateSpeed(double speed){if(!Double.isFinite(speed)||speed<=0)throw new IllegalArgumentException("Invalid base speed");}

    /** Call exactly once after each correct landing, including the terminal one; never for mistakes. */
    public void correctLanding(int totalCorrect,int backgroundsCleared,double baseFallSeconds,boolean terminal) {
        if(totalCorrect<1 || backgroundsCleared<0)throw new IllegalArgumentException("Invalid progress");
        validateSpeed(baseFallSeconds);
        if(busy())throw new IllegalStateException("No landing during challenge animation");
        var starts=new ArrayList<Transition>();
        // Both types observe this same post-landing snapshot. Newly queued events are not activated here.
        for(var type:ChallengeType.values()) {
            var e=episodes.get(type);if(!available(type))continue;
            if(e.remaining>0) {
                e.remaining--;
                if(e.remaining==0) {
                    e.cooldown=3;e.queued=true;
                    queue.add(new Transition(type,true,0,restoreSeconds(baseFallSeconds),CANONICAL));
                }
                continue; // Expiry landing does not consume its newly created cooldown.
            }
            if(e.queued)continue;
            if(e.cooldown>0){e.cooldown--;continue;} // Three subsequent events blocked; fourth is eligible.
            if(terminal || totalCorrect<5)continue;
            int d=duration(backgroundsCleared);
            if(!infinite && target-totalCorrect<d)continue;
            boolean activate;
            if(!infinite && !e.started)activate=e.first>0 && totalCorrect==e.first;
            else if(!infinite && level!=5)activate=false;
            else {
                double probability=Math.min(.35,.12+.03*e.failed);
                activate=e.random.nextDouble()<probability;
                if(!activate)e.failed++;
            }
            if(activate) {
                e.started=true;e.queued=true;e.failed=0;
                List<WasteType> destination=type==ChallengeType.SHUFFLE?DERANGEMENTS.get(e.random.nextInt(DERANGEMENTS.size())):order;
                starts.add(new Transition(type,false,d,introSeconds(baseFallSeconds),destination));
            }
        }
        // Restores are already queued before intros. No collision-avoidance or joint-probability roll.
        if(starts.size()==2 && orderRandom.nextBoolean())Collections.reverse(starts);
        queue.addAll(starts);elapsed=0;
    }
    public boolean busy(){return !queue.isEmpty();}
    /** Advances only the front animation. Excess time never skips another queued animation or a spawn. */
    public void advance(double seconds) {
        if(!Double.isFinite(seconds)||seconds<0)throw new IllegalArgumentException("Invalid animation time");
        if(!busy())return;
        var transition=queue.getFirst();elapsed=Math.min(transition.seconds,elapsed+seconds);
        if(elapsed>=transition.seconds-1e-12) {
            var e=episodes.get(transition.type);
            if(transition.type==ChallengeType.SHUFFLE)order=transition.to;
            e.remaining=transition.restoring?0:transition.duration;e.queued=false;
            queue.removeFirst();elapsed=0;
        }
    }
    public ChallengeSnapshot snapshot() {
        var remaining=new EnumMap<ChallengeType,Integer>(ChallengeType.class);episodes.forEach((type,e)->remaining.put(type,e.remaining));
        var animation=queue.isEmpty()?Optional.<ChallengeSnapshot.Animation>empty():Optional.of(new ChallengeSnapshot.Animation(queue.getFirst().type,queue.getFirst().restoring,elapsed/queue.getFirst().seconds,queue.getFirst().seconds,order,queue.getFirst().to));
        return new ChallengeSnapshot(remaining,animation,order,.4);
    }
    public static List<List<WasteType>> derangements() {
        var result=new ArrayList<List<WasteType>>();
        for(var a:WasteType.values())for(var b:WasteType.values())for(var c:WasteType.values())for(var d:WasteType.values()) {
            var permutation=List.of(a,b,c,d);
            if(new HashSet<>(permutation).size()==4 && java.util.stream.IntStream.range(0,4).allMatch(i->permutation.get(i)!=CANONICAL.get(i)))result.add(permutation);
        }
        return List.copyOf(result);
    }
}
