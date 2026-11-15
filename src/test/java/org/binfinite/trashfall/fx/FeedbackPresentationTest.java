package org.binfinite.trashfall.fx;

import org.binfinite.trashfall.engine.*;
import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class FeedbackPresentationTest {
    @Test void challengeAnimationPreservesAcquisitionWithoutRestartingIt() {
        var notice=new RewardNotice(PowerUpType.SHIELD,1);
        clock.observe(1,GameState.RUNNING,null,notice);clock.advance(.4,true);
        clock.observe(1,GameState.CHALLENGE,null,notice);clock.advance(5,false);
        assertEquals(.4,clock.elapsed());assertEquals(notice,clock.current());
        clock.observe(1,GameState.RUNNING,null,notice);assertEquals(0,clock.queued());assertEquals(.4,clock.elapsed());
    }
    private final FeedbackPresentation clock = new FeedbackPresentation();
    private static SortResult wrong(boolean shield) {
        return new SortResult(false,WasteType.RESIDUAL,WasteType.BIODEGRADABLE,"Verified item explanation",0,shield);
    }
    private static SortResult correct() {
        return new SortResult(true,WasteType.BIODEGRADABLE,WasteType.BIODEGRADABLE,"Verified item explanation",1,false);
    }
    private void observe(int attempt, GameState state, SortResult result, RewardNotice notice) { clock.observe(attempt,state,result,notice); }
    @Test void eachSequenceAppearsOnceAndCanRestartInANewAttempt() {
        var notice=new RewardNotice(PowerUpType.SLOW_MOTION,1);
        observe(1,GameState.RUNNING,null,notice);clock.advance(.4,true);
        for(int i=0;i<20;i++)observe(1,GameState.RUNNING,null,notice);
        assertEquals(.4,clock.elapsed());assertEquals(0,clock.queued());
        clock.advance(.7,true);observe(1,GameState.RUNNING,null,notice);assertNull(clock.current());
        observe(2,GameState.RUNNING,null,notice);assertEquals(notice,clock.current());assertEquals(0,clock.elapsed());
    }
    @Test void rapidAwardsUseOneBadgeAndBoundedRecentQueue() {
        for(int i=1;i<=5;i++)observe(1,GameState.RUNNING,null,new RewardNotice(PowerUpType.SHIELD,i));
        assertEquals(2,clock.queued());assertEquals(1,clock.current().sequence());
        clock.advance(1.1,true);assertEquals(4,clock.current().sequence());
        clock.advance(1.1,true);assertEquals(5,clock.current().sequence());
        clock.advance(1.1,true);assertNull(clock.current());assertEquals(0,clock.queued());
    }
    @Test void pauseFocusAndMistakeTimeDoNotSpendVisualClocks() {
        var result=wrong(false);var notice=new RewardNotice(PowerUpType.SHIELD,1);
        observe(1,GameState.FEEDBACK,result,notice);clock.advance(40,false);
        assertEquals(0,clock.elapsed());assertSame(result,clock.highlighted());
        observe(1,GameState.PAUSED,result,notice);clock.advance(40,false);assertEquals(0,clock.elapsed());
        observe(1,GameState.RUNNING,result,notice);clock.advance(.3,true);
        assertEquals(.3,clock.elapsed());clock.advance(.7,true);assertNull(clock.highlighted());
        assertNotNull(clock.current());clock.advance(.1,true);assertNull(clock.current());
    }
    @Test void repeatedRenderingCannotRestartTheOneSecondHighlight() {
        var result=wrong(false);observe(1,GameState.RUNNING,result,null);
        for(int i=0;i<10;i++){clock.advance(.1,true);observe(1,GameState.RUNNING,result,null);}
        assertNull(clock.highlighted());
        var replacement=new SortResult(false,WasteType.HAZARDOUS,WasteType.RECYCLABLE,"Another correction",0,false);
        observe(1,GameState.FEEDBACK,replacement,null);assertSame(replacement,clock.highlighted());
        clock.advance(.999,true);assertNotNull(clock.highlighted());clock.advance(.001,true);assertNull(clock.highlighted());
    }
    @Test void correctSortClearsShieldProtectedHighlightImmediately() {
        observe(1,GameState.FEEDBACK,wrong(true),null);assertNotNull(clock.highlighted());
        observe(1,GameState.RUNNING,correct(),null);assertNull(clock.highlighted());
    }
    @Test void retryAndEveryExitClearPendingVisuals() {
        for(var exit:List.of(GameState.READY,GameState.LEVEL_SELECTION,GameState.GAME_OVER,GameState.LEVEL_COMPLETE,GameState.HELP)) {
            observe(1,GameState.RUNNING,wrong(false),new RewardNotice(PowerUpType.SHIELD,1));
            observe(1,GameState.RUNNING,wrong(false),new RewardNotice(PowerUpType.SLOW_MOTION,2));
            observe(1,exit,null,null);assertNull(clock.current());assertNull(clock.highlighted());assertEquals(0,clock.queued());
        }
        observe(1,GameState.RUNNING,wrong(false),new RewardNotice(PowerUpType.SHIELD,1));
        observe(2,GameState.RUNNING,null,null);assertNull(clock.current());assertNull(clock.highlighted());
    }
    @Test void realInfiniteGameplayContinuesWhileToastRunsAndCorrectClearsMistake() {
        var engine=new GameEngine(StandardLevels.all(),new TrashCatalog(),new Random(4),new Random(0),new Random(2),InfiniteConfig.standard(),new ProgressProfile(5));
        assertTrue(engine.startInfinite());
        for(int i=0;i<12;i++)sort(engine,true);
        sync(engine);assertNotNull(clock.current());double y=engine.getActiveItem().orElseThrow().y();
        engine.update(.2);clock.advance(.2,true);sync(engine);
        assertTrue(engine.getActiveItem().orElseThrow().y()>y);assertEquals(.2,clock.elapsed());
        sort(engine,false);sync(engine);assertNotNull(clock.highlighted());
        engine.pause();engine.update(10);clock.advance(10,false);assertNotNull(clock.highlighted());engine.resume();
        engine.update(.5);sync(engine);sort(engine,true);sync(engine);assertNull(clock.highlighted());
    }
    private void sync(GameEngine game) {observe(game.getAttemptId(),game.getState(),game.getLastResult().orElse(null),game.getRewardNotice().orElse(null));}
    private static void sort(GameEngine game,boolean correct) {
        var item=game.getActiveItem().orElseThrow();var truth=game.getBins().stream().filter(bin->bin.type()==new TrashCatalog().create(item.id(),0,6).getCorrectBinType()).findFirst().orElseThrow().column();
        int target=correct?truth:(truth+1)%4;
        while(game.getActiveItem().orElseThrow().column()<target)game.moveRight();
        while(game.getActiveItem().orElseThrow().column()>target)game.moveLeft();game.hardDrop();while(game.getState()==GameState.CHALLENGE)game.update(100);
    }
}
