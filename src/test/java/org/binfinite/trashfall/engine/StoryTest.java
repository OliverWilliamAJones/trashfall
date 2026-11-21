package org.binfinite.trashfall.engine;
import org.binfinite.trashfall.model.*;
import org.binfinite.trashfall.storage.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class StoryTest {
    @TempDir Path temp;
    @Test void legacyMigrationRoundTripAndAllProfileUpdatesPreserveStory()throws Exception{
        var path=temp.resolve("progress.properties");var repo=new ProgressRepository(path);
        for(String legacy:List.of("version=1\ncompletedLevels=4\nmutationTutorialSeen=true\n","version=2\ncompleted=1,3,5\nshuffleTutorialSeen=true\n")){
            Files.writeString(path,legacy);var old=repo.load();assertFalse(old.story().pendingEnding());assertTrue(old.story().encountered().isEmpty());
            var next=old.withStory(old.story().offerIntro().see("intro-1")).seeTutorial(ChallengeType.MUTATION).complete(1,true);
            repo.save(next);assertEquals(next,repo.load());assertEquals(old.completed(),next.completed());
        }
        var profile=new ProgressProfile(4).withStory(StoryProgress.fresh().offerIntro().see("intro-2")).complete(5);
        assertTrue(profile.story().pendingEnding());assertTrue(profile.seeTutorial(ChallengeType.SHUFFLE).story().pendingEnding());
        repo.save(profile);assertEquals(profile,repo.load());
        Files.writeString(path,Files.readString(path).replace("intro-2","unknown-line"));assertThrows(java.io.IOException.class,repo::load);
        assertThrows(IllegalArgumentException.class,()->new ProgressProfile(0).withStory(new StoryProgress(false,true,Set.of())));
    }
    @Test void offeredIntroPartialReplayRetryAndClearedEntryAreDistinct(){
        var game=new GameEngine();var director=new StoryDirector(game);assertEquals("intro",director.startScene().orElseThrow());
        var count=new AtomicInteger();var intro=director.begin("intro",false,count::incrementAndGet);
        assertTrue(director.startScene().isEmpty());assertEquals(Set.of("intro-1"),game.getProfile().story().encountered());
        intro.skip();intro.skip();assertEquals(1,count.get());assertEquals(Set.of("intro-1"),game.getProfile().story().encountered());
        var replay=director.begin("intro",true,count::incrementAndGet);assertEquals(1,replay.snapshot().count());replay.skip();assertEquals(0,game.getScore());assertEquals(Set.of(),game.getProfile().completed());
        assertEquals("hospital",director.beforeLevel(1).orElseThrow());
        game.startCampaign();var catalog=new TrashCatalog();while(game.getState()!=GameState.LEVEL_COMPLETE){var item=game.getActiveItem().orElseThrow();int lane=catalog.create(item.id(),0,6).getCorrectBinType().ordinal();while(game.getActiveItem().orElseThrow().column()<lane)game.moveRight();while(game.getActiveItem().orElseThrow().column()>lane)game.moveLeft();game.hardDrop();}
        assertTrue(director.beforeLevel(1).isEmpty());
    }
    @Test void endingPendingRecoveryDefeatCompletesOnceAndSkipDoesNotInventLines(){
        var game=new GameEngine();var director=new StoryDirector(game);game.updateStory(new StoryProgress(true,false,Set.of()));
        var seen=new ArrayList<String>();var done=new AtomicInteger();var scene=StoryCatalog.scene("ending");
        var session=new StorySession(scene,scene.lines(),seen::add,done::incrementAndGet);
        assertEquals(List.of("ending-1"),seen);session.skip();assertTrue(session.snapshot().defeat());session.update(.5);assertEquals(0,done.get());session.update(4.1);session.update(100);session.next();assertEquals(1,done.get());assertEquals(List.of("ending-1"),seen);
        var profile=new ProgressProfile(4).complete(5);game.updateStory(StoryProgress.fresh());
        assertTrue(profile.story().pendingEnding());assertFalse(profile.withStory(profile.story().ending(false)).story().pendingEnding());
    }
    @Test void canonicalLinesFramesAndTypewriterAreCovered(){
        assertEquals(26,StoryCatalog.lineIds().size());for(var scene:StoryCatalog.all())for(var line:scene.lines())assertNotNull(getClass().getResource(ShowmanFrames.path(line.pose())));
        assertEquals("mutation-snap",ShowmanFrames.frame("mutation",.47));assertEquals("defeat-empty",ShowmanFrames.frame("defeat",1));
        var session=new StorySession(StoryCatalog.scene("intro"),StoryCatalog.scene("intro").lines(),s->{},()->{});
        session.update(.1);assertTrue(session.snapshot().text().length()>0);session.next();assertEquals(session.snapshot().fullText(),session.snapshot().text());session.next();assertEquals(1,session.snapshot().line());session.update(.2);session.next();assertEquals(2,session.snapshot().line());assertEquals("story-boast",session.snapshot().pose());
    }
    @Test void interruptedFirstVictoryResumesPresentationWithoutReawarding()throws Exception{
        var config=new LaunchConfig(true,temp.resolve("pending.properties"));var repository=new ProgressRepository(config.progressFile());repository.save(new ProgressProfile(4));
        var game=new GameEngine(config);game.startLevel(5);var catalog=new TrashCatalog();
        while(game.getState()!=GameState.LEVEL_COMPLETE){
            if(game.getState()==GameState.CHALLENGE){game.update(100);continue;}
            var item=game.getActiveItem().orElseThrow();var type=catalog.create(item.id(),0,6).getCorrectBinType();int lane=game.getBins().stream().filter(b->b.type()==type).findFirst().orElseThrow().column();while(game.getActiveItem().orElseThrow().column()<lane)game.moveRight();while(game.getActiveItem().orElseThrow().column()>lane)game.moveLeft();game.hardDrop();
        }
        assertTrue(repository.load().story().pendingEnding());var records=game.getHighScores();
        var restarted=new GameEngine(config);var director=new StoryDirector(restarted);assertEquals("ending",director.startScene().orElseThrow());
        var ending=director.begin("ending",false,()->{});ending.skip();ending.update(.4);assertTrue(repository.load().story().pendingEnding());
        var again=new GameEngine(config);var second=new StoryDirector(again).begin("ending",false,()->{});second.skip();second.update(1.3);second.update(10);
        assertFalse(repository.load().story().pendingEnding());assertEquals(records,again.getHighScores());assertEquals(0,again.getScore());assertEquals(Set.of("ending-1"),again.getProfile().story().encountered());
        again.returnToMenu();assertTrue(again.clearHighScores());assertEquals(Set.of("ending-1"),again.getProfile().story().encountered());assertTrue(again.resetProgress());assertEquals(StoryProgress.fresh(),again.getProfile().story());
    }
    @Test void unsupportedProfileIsNotOverwrittenByAutomaticStoryDiscovery()throws Exception{
        var path=temp.resolve("future.properties");String original="version=99\nfuture=data\n";Files.writeString(path,original);var game=new GameEngine(new ProgressRepository(path));
        new StoryDirector(game).begin("intro",false,()->{}).skip();assertEquals(original,Files.readString(path));assertTrue(game.resetProgress());assertEquals(new ProgressProfile(0),new ProgressRepository(path).load());
    }
}
