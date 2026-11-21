package org.binfinite.trashfall.model;
import java.util.*;

/** Discovery is separate from victory. Skipping never invents unseen dialogue. */
public record StoryProgress(boolean introOffered,boolean pendingEnding,Set<String> encountered) {
    public StoryProgress {encountered=Set.copyOf(encountered);if(!StoryCatalog.lineIds().containsAll(encountered))throw new IllegalArgumentException("Unknown encountered line");}
    public static StoryProgress fresh(){return new StoryProgress(false,false,Set.of());}
    public StoryProgress offerIntro(){return new StoryProgress(true,pendingEnding,encountered);}
    public StoryProgress see(String line){var next=new HashSet<>(encountered);next.add(line);return new StoryProgress(introOffered,pendingEnding,next);}
    public StoryProgress ending(boolean pending){return new StoryProgress(introOffered,pending,encountered);}
}
