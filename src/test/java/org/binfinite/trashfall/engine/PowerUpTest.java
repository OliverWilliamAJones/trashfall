package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class PowerUpTest {
    private static final class ChoiceRandom extends Random {
        private final int[] choices;
        private int calls;
        ChoiceRandom(int... choices) { this.choices = choices; }
        @Override public int nextInt(int bound) {
            int choice = calls < choices.length ? choices[calls] : 0;
            calls++;
            assertTrue(choice >= 0 && choice < bound, "Test choice must be eligible");
            return choice;
        }
    }
    private GameEngine game(int interval, int target, double fall, Random reward) {
        return new GameEngine(List.of(new LevelConfig(1,"Test","test",target,fall,interval,
            List.of("banana-peel"),StandardLevels.all().getFirst().facts())),new TrashCatalog(),new Random(42),reward);
    }
    private GameEngine started(int interval, Random reward) {
        var game=game(interval,100,100,reward);game.startCampaign();return game;
    }
    private void sort(GameEngine game, boolean correct) {
        int lane=correct ? 0 : 1;
        while(game.getActiveItem().orElseThrow().column()<lane)game.moveRight();
        while(game.getActiveItem().orElseThrow().column()>lane)game.moveLeft();
        game.hardDrop();

        while(game.getState()==GameState.CHALLENGE)game.update(100);
    }
    private double left(GameEngine game, PowerUpType type) {
        return game.getActiveEffects().stream().filter(effect->effect.type()==type).mapToDouble(ActiveEffect::remainingSeconds).findFirst().orElse(0);
    }
    @Test void configuredIntervalsAndValidatedInputs() {
        assertEquals(List.of(5,6,8,10,12),StandardLevels.all().stream().map(LevelConfig::powerUpComboInterval).toList());
        assertThrows(IllegalArgumentException.class,()->game(0,10,6,new Random()));
        assertThrows(IllegalArgumentException.class,()->new ActiveEffect(PowerUpType.SLOW_MOTION,0));
        assertThrows(IllegalArgumentException.class,()->new ActiveEffect(PowerUpType.SHIELD,1));
        assertThrows(IllegalArgumentException.class,()->new Player().correctSort(-1));
        assertThrows(IllegalArgumentException.class,()->new SortResult(true,WasteType.RECYCLABLE,WasteType.RECYCLABLE,"explanation",2,true));
    }
    @Test void milestonesUseStreakAndAreOnlyCheckedOnNewCorrectSorts() {
        var random=new ChoiceRandom(0);var game=started(5,random);
        for(int i=0;i<20;i++)game.update(0);
        assertEquals(0,random.calls);assertEquals(5,game.getNextPowerUpCombo());
        for(int i=0;i<4;i++){sort(game,true);assertTrue(game.getActiveEffects().isEmpty());}
        sort(game,true);assertEquals(5,game.getCombo());assertEquals(10,game.getNextPowerUpCombo());
        assertEquals(1,random.calls);var notice=game.getRewardNotice();
        for(int i=0;i<20;i++)game.update(0);
        assertEquals(1,random.calls);assertEquals(notice,game.getRewardNotice());
        sort(game,false);assertEquals(0,game.getCombo());assertEquals(5,game.getNextPowerUpCombo());
        game.update(.5);for(int i=0;i<4;i++)sort(game,true);assertEquals(1,random.calls);
        sort(game,true);assertEquals(2,random.calls);
    }
    @Test void everyStandardIntervalRequiresTheFullStreak() {
        for(var level:StandardLevels.all()) {
            var random=new ChoiceRandom(0);var game=started(level.powerUpComboInterval(),random);
            for(int i=1;i<level.powerUpComboInterval();i++)sort(game,true);
            assertEquals(0,random.calls);sort(game,true);assertEquals(1,random.calls);
            assertEquals(level.powerUpComboInterval()*2L,game.getNextPowerUpCombo());
        }
    }
    @Test void slowMotionLeavesHorizontalMovementAndInstantDropResponsive() {
        var game=started(5,new ChoiceRandom(0));for(int i=0;i<5;i++)sort(game,true);
        var item=game.getActiveItem().orElseThrow();
        if(item.column()<3){game.moveRight();assertEquals(item.column()+1,game.getActiveItem().orElseThrow().column());}
        else {game.moveLeft();assertEquals(2,game.getActiveItem().orElseThrow().column());}
        sort(game,true);assertEquals(6,game.getProgress());assertEquals(0,game.getActiveItem().orElseThrow().y());
        assertEquals(8,left(game,PowerUpType.SLOW_MOTION));
    }
    @Test void allThreeCoexistWithoutDuplicateRefreshOrRandomCallsWhenFull() {
        var random=new ChoiceRandom(0,0,0);var game=started(1,random);
        sort(game,true);game.update(1);sort(game,true);sort(game,true);
        assertEquals(Set.of(PowerUpType.values()),game.getActiveEffects().stream().map(ActiveEffect::type).collect(java.util.stream.Collectors.toSet()));
        assertEquals(7,left(game,PowerUpType.SLOW_MOTION));assertEquals(10,left(game,PowerUpType.DOUBLE_POINTS));
        var notice=game.getRewardNotice();sort(game,true);sort(game,true);game.update(0);
        assertEquals(3,random.calls);assertEquals(notice,game.getRewardNotice());
        assertEquals(7,left(game,PowerUpType.SLOW_MOTION));assertEquals(6,game.getNextPowerUpCombo());
        assertThrows(UnsupportedOperationException.class,()->game.getActiveEffects().clear());
    }
    @Test void expiredEffectsBecomeEligibleWithoutBankingSkippedMilestones() {
        var random=new ChoiceRandom(0,0,0,0);var game=started(1,random);
        sort(game,true);sort(game,true);sort(game,true);sort(game,true);assertEquals(3,random.calls);
        game.update(8);assertEquals(3,random.calls);assertEquals(2,game.getActiveEffects().size());
        sort(game,true);assertEquals(4,random.calls);assertEquals(8,left(game,PowerUpType.SLOW_MOTION));
    }
    @Test void slowMotionSplitsExpiryWithoutChangingBaseSpeedOrItsOwnClock() {
        var game=started(1,new ChoiceRandom(0));sort(game,true);
        game.update(6);assertEquals(.03,game.getActiveItem().orElseThrow().y(),1e-12);
        assertEquals(2,left(game,PowerUpType.SLOW_MOTION));
        game.update(4);assertEquals(.06,game.getActiveItem().orElseThrow().y(),1e-12);
        assertEquals(0,left(game,PowerUpType.SLOW_MOTION));
        game.update(2);assertEquals(.08,game.getActiveItem().orElseThrow().y(),1e-12);
        assertEquals(100,game.getLevel().fallSeconds());sort(game,true);
        assertEquals(0,game.getActiveItem().orElseThrow().y());assertEquals(2,game.getProgress());
    }
    @Test void doublePointsScoresSubsequentItemsOnlyAndDoesNotDoubleProgress() {
        var game=started(1,new ChoiceRandom(2,0,0));sort(game,true);
        assertEquals(1,game.getScore());assertEquals(1,game.getLastResult().orElseThrow().awardedPoints());
        sort(game,true);assertEquals(3,game.getScore());assertEquals(2,game.getCombo());assertEquals(2,game.getProgress());
        assertEquals(2,game.getLastResult().orElseThrow().awardedPoints());
        game.update(2);assertEquals(8,left(game,PowerUpType.DOUBLE_POINTS));assertEquals(6,left(game,PowerUpType.SLOW_MOTION));
        sort(game,false);assertEquals(0,game.getLastResult().orElseThrow().awardedPoints());assertEquals(3,game.getScore());
    }
    @Test void exactDoubleExpiryIsInactiveForHardDropAndNaturalLanding() {
        var before=started(10,new ChoiceRandom(2));for(int i=0;i<10;i++)sort(before,true);
        before.update(9.999);sort(before,true);assertEquals(2,before.getLastResult().orElseThrow().awardedPoints());
        var exact=started(10,new ChoiceRandom(2));for(int i=0;i<10;i++)sort(exact,true);
        exact.update(10);sort(exact,true);assertEquals(1,exact.getLastResult().orElseThrow().awardedPoints());
        var natural=game(10,100,10,new ChoiceRandom(2));natural.startCampaign();for(int i=0;i<10;i++)sort(natural,true);
        // Route before ticking so this item lands correctly exactly when Double Points expires.
        while(natural.getActiveItem().orElseThrow().column()>0)natural.moveLeft();
        natural.update(10);assertEquals(1,natural.getLastResult().orElseThrow().awardedPoints());
    }
    @Test void shieldAbsorbsExactlyOneMistakeButKeepsReviewAndResetsStreak() {
        var game=started(5,new ChoiceRandom(1));for(int i=0;i<5;i++)sort(game,true);
        sort(game,false);assertEquals(3,game.getHp());assertEquals(0,game.getCombo());assertEquals(5,game.getNextPowerUpCombo());
        assertTrue(game.getLastResult().orElseThrow().damagePrevented());assertEquals(1,game.getMistakes().size());
        assertTrue(game.getRewardNotice().isEmpty(), "Consumed Shield must not still announce Ready");
        assertEquals(5,game.getProgress());assertEquals(5,game.getScore());assertTrue(game.getActiveEffects().isEmpty());
        game.update(.5);sort(game,false);assertEquals(2,game.getHp());assertFalse(game.getLastResult().orElseThrow().damagePrevented());
        assertEquals(2,game.getMistakes().size());
    }
    @Test void pauseAndMistakeTransitionsFreezeEffectsAndAnnouncements() {
        var game=started(1,new ChoiceRandom(0,0,0));sort(game,true);sort(game,true);sort(game,true);
        game.update(1);var effects=game.getActiveEffects();var notice=game.getRewardNotice();
        game.pause();game.update(99);assertEquals(effects,game.getActiveEffects());assertEquals(notice,game.getRewardNotice());
        game.resume();sort(game,false);double slow=left(game,PowerUpType.SLOW_MOTION);double points=left(game,PowerUpType.DOUBLE_POINTS);
        game.update(.2);game.pause();game.update(99);game.resume();game.update(.3);
        assertEquals(GameState.RUNNING,game.getState());assertEquals(slow,left(game,PowerUpType.SLOW_MOTION));
        assertEquals(points,left(game,PowerUpType.DOUBLE_POINTS));assertEquals(0,game.getActiveItem().orElseThrow().y());
        game.update(1);assertEquals(slow-1,left(game,PowerUpType.SLOW_MOTION));
    }
    @Test void noRewardOnClearingItemAndCompletionClearsAllTemporaryState() {
        var random=new ChoiceRandom(0,0);var game=game(1,3,100,random);game.startCampaign();
        sort(game,true);sort(game,true);sort(game,true);
        assertEquals(2,random.calls);assertEquals(GameState.LEVEL_COMPLETE,game.getState());
        assertTrue(game.getActiveEffects().isEmpty());assertTrue(game.getRewardNotice().isEmpty());
        game.continueLevel();assertEquals(GameState.CAMPAIGN_COMPLETE,game.getState());
    }
    @Test void retryRollsBackBonusPointsAndMenuClearsEffects() {
        var game=started(1,new ChoiceRandom(2,0));sort(game,true);sort(game,true);assertEquals(3,game.getScore());
        for(int i=0;i<3;i++){sort(game,false);game.update(.5);}
        assertEquals(GameState.GAME_OVER,game.getState());assertTrue(game.getActiveEffects().isEmpty());assertTrue(game.getRewardNotice().isEmpty());
        game.retry();assertEquals(0,game.getScore());assertEquals(1,game.getNextPowerUpCombo());assertTrue(game.getActiveEffects().isEmpty());
        sort(game,true);game.returnToLevelSelection();assertTrue(game.getActiveEffects().isEmpty());assertTrue(game.getRewardNotice().isEmpty());
        game.startLevel(1);assertEquals(0,game.getScore());assertEquals(0,game.getCombo());
    }
    @Test void earlyLandingDiscardsExcessTimeIncludingEffectCountdowns() {
        var game=game(10,100,6,new ChoiceRandom(2));game.startCampaign();for(int i=0;i<10;i++)sort(game,true);
        while(game.getActiveItem().orElseThrow().column()>0)game.moveLeft();
        game.update(100);assertEquals(4,left(game,PowerUpType.DOUBLE_POINTS));
        assertEquals(0,game.getActiveItem().orElseThrow().y());assertEquals(2,game.getLastResult().orElseThrow().awardedPoints());
    }
    @Test void rewardRandomnessIsReproducibleAndIndependentOfTrashRandomness() {
        var a=new GameEngine(StandardLevels.all(),new TrashCatalog(),new Random(42),new Random(8));
        var b=new GameEngine(StandardLevels.all(),new TrashCatalog(),new Random(42),new Random(8));
        var c=new GameEngine(StandardLevels.all(),new TrashCatalog(),new Random(42),new Random(99));
        a.startCampaign();b.startCampaign();c.startCampaign();
        for(int i=0;i<14;i++) {
            assertEquals(a.getActiveItem(),b.getActiveItem());assertEquals(a.getActiveItem(),c.getActiveItem());
            sortActual(a);sortActual(b);sortActual(c);assertEquals(a.getActiveEffects(),b.getActiveEffects());
            assertEquals(a.getRewardNotice(),b.getRewardNotice());
        }
    }
    private void sortActual(GameEngine game) {
        int lane = game.getBins().stream().filter(bin->bin.type()==new TrashCatalog().create(game.getActiveItem().orElseThrow().id(),0,6).getCorrectBinType()).findFirst().orElseThrow().column();
        while(game.getActiveItem().orElseThrow().column()<lane)game.moveRight();
        while(game.getActiveItem().orElseThrow().column()>lane)game.moveLeft();game.hardDrop();

        while(game.getState()==GameState.CHALLENGE)game.update(100);
    }
}
