package org.binfinite.trashfall.fx;

import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class EffectPresentationTest {
    private final EffectPresentation clock=new EffectPresentation();
    private static final List<ActiveEffect> ALL=List.of(new ActiveEffect(PowerUpType.SLOW_MOTION,8),new ActiveEffect(PowerUpType.SHIELD,0),new ActiveEffect(PowerUpType.DOUBLE_POINTS,10));
    private static final ItemView ITEM=new ItemView("plastic-bottle","Clean empty PET drink bottle",2,1);
    private static SortResult mistake(boolean protectedSort) {return new SortResult(false,WasteType.RESIDUAL,WasteType.RECYCLABLE,"Use the named clean-container program",0,protectedSort);}
    @Test void observesAllEffectsWithoutInventingDurationOrRewards() {
        clock.observe(1,GameState.RUNNING,ALL,null,ITEM);
        for(var type:PowerUpType.values())assertTrue(clock.has(type));
        clock.advance(20,true); // Visual time alone cannot expire authoritative effects.
        assertTrue(clock.has(PowerUpType.SLOW_MOTION));
        clock.observe(1,GameState.RUNNING,List.of(ALL.get(1)),null,ITEM);
        assertFalse(clock.has(PowerUpType.SLOW_MOTION));assertFalse(clock.has(PowerUpType.DOUBLE_POINTS));assertTrue(clock.has(PowerUpType.SHIELD));
    }
    @Test void framesRunAtThreeAndAHalfPerSecondAndFreezeWithGameplay() {
        clock.observe(1,GameState.RUNNING,ALL,null,ITEM);assertEquals(0,clock.shieldFrame());
        clock.advance(.3,true);assertEquals(1,clock.shieldFrame());
        clock.advance(.3,true);assertEquals(2,clock.shieldFrame());
        clock.advance(50,false);assertEquals(.6,clock.seconds());assertEquals(2,clock.shieldFrame());
        clock.advance(.3,true);assertEquals(0,clock.shieldFrame());
    }
    @Test void onlyProtectedMistakesCreateOneBoundedBreakAtTheLandedColumn() {
        var result=mistake(true);clock.observe(1,GameState.FEEDBACK,List.of(),result,ITEM);
        assertEquals(2,clock.blockedColumn());clock.advance(30,false);assertEquals(0,clock.blockedAge());
        for(int i=0;i<10;i++)clock.observe(1,GameState.FEEDBACK,List.of(),result,ITEM);
        clock.advance(.55,true);assertEquals(-1,clock.blockedColumn());
        clock.observe(1,GameState.RUNNING,List.of(),result,new ItemView("banana-peel","Banana peel",0,0));
        assertEquals(-1,clock.blockedColumn(),"A new item must not replay an old shield break");
        clock.observe(1,GameState.FEEDBACK,List.of(),mistake(true),ITEM);assertEquals(2,clock.blockedColumn());
        clock.observe(1,GameState.FEEDBACK,List.of(),mistake(false),ITEM);assertEquals(-1,clock.blockedColumn(),"A new unprotected mistake cannot inherit BLOCKED");
    }
    @Test void retryAndAttemptEndingNavigationClearEverything() {
        for(var state:List.of(GameState.GAME_OVER,GameState.READY,GameState.LEVEL_SELECTION,GameState.LEVEL_COMPLETE,GameState.REVIEW_MISTAKES,GameState.CLEANUP_REVIEW)) {
            clock.observe(1,GameState.FEEDBACK,ALL,mistake(true),ITEM);clock.advance(.2,true);
            clock.observe(1,state,ALL,null,ITEM);
            assertEquals(-1,clock.blockedColumn());assertEquals(0,clock.seconds());
            for(var type:PowerUpType.values())assertFalse(clock.has(type));
        }
        clock.observe(1,GameState.FEEDBACK,ALL,mistake(true),ITEM);clock.observe(2,GameState.RUNNING,List.of(),null,null);
        assertEquals(-1,clock.blockedColumn());assertEquals(0,clock.seconds());assertFalse(clock.has(PowerUpType.SHIELD));
    }
    @Test void pauseDoesNotDiscardReadinessOrRestartBreak() {
        var result=mistake(true);clock.observe(1,GameState.FEEDBACK,List.of(ALL.getFirst()),result,ITEM);clock.advance(.2,true);
        clock.observe(1,GameState.PAUSED,List.of(ALL.getFirst()),result,ITEM);clock.advance(10,false);
        assertEquals(.2,clock.blockedAge());assertTrue(clock.has(PowerUpType.SLOW_MOTION));
        clock.observe(1,GameState.RUNNING,List.of(ALL.getFirst()),result,ITEM);clock.advance(.35,true);assertEquals(-1,clock.blockedColumn());
    }
}
