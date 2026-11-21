package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.*;
import java.util.*;

/** App flow policy only. Entry scenes finish before the caller starts an engine attempt. */
public final class StoryDirector {
    private final GameEngine game;
    public StoryDirector(GameEngine game){this.game=Objects.requireNonNull(game);}
    public Optional<String> startScene(){
        var story=game.getProfile().story();
        if(story.pendingEnding())return Optional.of("ending");
        if(!story.introOffered())return Optional.of("intro");return Optional.empty();
    }
    public Optional<String> beforeLevel(int level){return game.canSelectLevel(level) && !game.getProfile().isCompleted(level)?Optional.of(StoryCatalog.levelScene(level)):Optional.empty();}
    public StorySession begin(String scene,boolean replay,Runnable done){
        var source=StoryCatalog.scene(scene);var story=game.getProfile().story();
        var lines=replay?source.lines().stream().filter(l->story.encountered().contains(l.id())).toList():source.lines();
        if(lines.isEmpty())throw new IllegalArgumentException("No encountered lines to replay");
        if(!replay && scene.equals("intro"))game.updateStory(story.offerIntro());
        return new StorySession(source,lines,replay?line->{}:line->game.updateStory(game.getProfile().story().see(line)),()->{
            if(!replay && scene.equals("ending"))game.updateStory(game.getProfile().story().ending(false));done.run();
        });
    }
}
