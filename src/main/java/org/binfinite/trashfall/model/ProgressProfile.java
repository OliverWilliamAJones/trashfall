package org.binfinite.trashfall.model;

import java.util.Set;
import java.util.TreeSet;
import java.util.stream.IntStream;
import java.util.stream.Collectors;

/** Immutable actual clears. Normal access remains sequential; developers can test out of order. */
public record ProgressProfile(Set<Integer> completed, boolean mutationTutorialSeen, boolean shuffleTutorialSeen, StoryProgress story) {
    public ProgressProfile { completed = Set.copyOf(completed); completed.forEach(ProgressProfile::validate); java.util.Objects.requireNonNull(story); if(story.pendingEnding() && !completed.contains(5))throw new IllegalArgumentException("Ending requires a clear"); }
    public ProgressProfile(Set<Integer> completed,boolean mutation,boolean shuffle){this(completed,mutation,shuffle,StoryProgress.fresh());}
    public ProgressProfile withStory(StoryProgress next){return new ProgressProfile(completed,mutationTutorialSeen,shuffleTutorialSeen,next);}
    public ProgressProfile(Set<Integer> completed) { this(completed,false,false); }
    public ProgressProfile(int count) { this(prefix(count)); }
    public boolean tutorialSeen(ChallengeType type){return type==ChallengeType.MUTATION?mutationTutorialSeen:shuffleTutorialSeen;}
    public ProgressProfile seeTutorial(ChallengeType type){java.util.Objects.requireNonNull(type);return new ProgressProfile(completed,mutationTutorialSeen || type==ChallengeType.MUTATION,shuffleTutorialSeen || type==ChallengeType.SHUFFLE,story);}
    private static Set<Integer> prefix(int count) {
        if (count < 0 || count > 5) throw new IllegalArgumentException("Invalid completion count");
        return IntStream.rangeClosed(1, count).boxed().collect(Collectors.toSet());
    }
    public int completedLevels() { int count=0; while(completed.contains(count+1)) count++; return count; }
    public boolean isCompleted(int level) { validate(level); return completed.contains(level); }
    public boolean isAvailable(int level) { validate(level); return level == 1 || completed.contains(level-1) || completed.contains(level); }
    public ProgressProfile complete(int level) { return complete(level, false); }
    public ProgressProfile complete(int level, boolean developer) {
        validate(level);
        if (!developer && !isAvailable(level)) throw new IllegalArgumentException("Level is locked");
        var next = new TreeSet<>(completed); next.add(level); return new ProgressProfile(next,mutationTutorialSeen,shuffleTutorialSeen,level==5 && !completed.contains(5)?story.ending(true):story);
    }
    private static void validate(int level) { if (level<1 || level>5) throw new IllegalArgumentException("Level must be 1..5"); }
}
