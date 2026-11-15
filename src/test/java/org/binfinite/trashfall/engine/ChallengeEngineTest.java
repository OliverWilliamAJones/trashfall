package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ChallengeEngineTest {
    @Test void mutationAndLandingIntegrateAcrossSlowExpiryAndKeepShieldMistakeCounter() {
        var levels=new ArrayList<>(StandardLevels.all());var old=levels.get(2);
        levels.set(2,new LevelConfig(3,old.setting(),old.themeId(),30,4,1,old.itemIds(),old.facts()));
        class First extends Random {@Override public int nextInt(int bound){return 0;}}
        var g=new GameEngine(levels,catalog,new Random(1),new First(),new Random(3),InfiniteConfig.standard(),new ProgressProfile(5));
        g.configureChallengeRandoms(new First(),new First(),new Random(4),new Random(5));g.startLevel(3);
        sort(g);g.update(7.5);for(int i=0;i<4;i++)sort(g);drain(g);
        assertEquals(.5,g.getActiveEffects().stream().filter(e->e.type()==PowerUpType.SLOW_MOTION).findFirst().orElseThrow().remainingSeconds(),1e-9);
        var item=g.getActiveItem().orElseThrow();var choices=g.getLevel().itemIds().stream().filter(id->!id.equals(item.id())).toList();String expected=choices.get(new Random(5).nextInt(choices.size()));
        int wrong=(catalog.create(expected,0,4).getCorrectBinType().ordinal()+1)%4;
        while(g.getActiveItem().orElseThrow().column()<wrong)g.moveRight();while(g.getActiveItem().orElseThrow().column()>wrong)g.moveLeft();
        g.update(100);assertEquals(expected,g.getMistakes().getLast().itemId());assertTrue(g.getMistakes().getLast().shieldProtected());assertEquals(3,g.getHp());
        assertEquals(5,g.getChallengeSnapshot().orElseThrow().remaining().get(ChallengeType.MUTATION));
        assertFalse(g.getActiveEffects().stream().anyMatch(e->e.type()==PowerUpType.SLOW_MOTION));
        assertEquals(5.75,g.getActiveEffects().stream().filter(e->e.type()==PowerUpType.DOUBLE_POINTS).findFirst().orElseThrow().remainingSeconds(),1e-9);
    }
    private final TrashCatalog catalog=new TrashCatalog();
    private GameEngine game(int level,boolean late) {
        var g=new GameEngine(StandardLevels.all(),catalog,new Random(1),new Random(2),new Random(3),InfiniteConfig.standard(),new ProgressProfile(5));
        class Trigger extends Random {@Override public int nextInt(int bound){return late?bound-1:0;}}
        g.configureChallengeRandoms(new Trigger(),new Trigger(),new Random(4),new Random(5));g.startLevel(level);return g;
    }
    private void sort(GameEngine g) {
        var type=catalog.create(g.getActiveItem().orElseThrow().id(),0,6).getCorrectBinType();
        int lane=g.getBins().stream().filter(b->b.type()==type).findFirst().orElseThrow().column();
        while(g.getActiveItem().orElseThrow().column()<lane)g.moveRight();while(g.getActiveItem().orElseThrow().column()>lane)g.moveLeft();g.hardDrop();
    }
    private void drain(GameEngine g){while(g.getState()==GameState.CHALLENGE)g.update(100);}
    @Test void introHasNoItemPauseFreezesAndHardDropBypassesCrossing() {
        var g=game(3,false);for(int i=0;i<5;i++)sort(g);assertEquals(GameState.CHALLENGE,g.getState());assertTrue(g.getActiveItem().isEmpty());
        var snapshot=g.getChallengeSnapshot();var effects=g.getActiveEffects();g.moveLeft();g.hardDrop();g.pause();g.update(100);assertEquals(snapshot,g.getChallengeSnapshot());assertEquals(effects,g.getActiveEffects());g.resume();drain(g);
        assertEquals(0,g.getActiveItem().orElseThrow().y());var id=g.getActiveItem().orElseThrow().id();var expected=catalog.create(id,0,6).getCorrectBinType();sort(g);assertEquals(expected,g.getLastResult().orElseThrow().correctCategory());assertTrue(g.getMistakes().isEmpty());assertEquals(6,g.getProgress());
    }
    @Test void naturalCrossingChangesIdOncePreservingMotionTokenAndUsesNewCategory() {
        var g=game(3,false);for(int i=0;i<5;i++)sort(g);drain(g);
        var old=g.getActiveItem().orElseThrow();assertFalse(old.transformed());long token=g.getItemToken();g.update(1.6);
        var changed=g.getActiveItem().orElseThrow();assertTrue(changed.transformed());assertNotEquals(old.id(),changed.id());assertEquals(old.column(),changed.column());assertEquals(.4,changed.y(),1e-9);assertEquals(token,g.getItemToken());
        g.update(.1);assertEquals(changed.id(),g.getActiveItem().orElseThrow().id());sort(g);assertEquals(6,g.getProgress());assertTrue(g.getLastResult().orElseThrow().correct());assertFalse(g.getActiveItem().orElseThrow().transformed());
    }
    @Test void shuffledPhysicalLanesAreAuthoritativeAndRestoreAfterSixCorrectItems() {
        var g=game(4,false);for(int i=0;i<5;i++)sort(g);var canonical=g.getBins();drain(g);
        for(int i=0;i<4;i++)assertNotEquals(canonical.get(i).type(),g.getBins().get(i).type());
        for(int i=0;i<6;i++)sort(g);assertEquals(11,g.getProgress());assertEquals(3,g.getHp());assertEquals(GameState.CHALLENGE,g.getState());assertTrue(g.getActiveItem().isEmpty());
        assertNotEquals(canonical,g.getBins());drain(g);assertEquals(canonical,g.getBins());
    }
    @Test void finalLandingRecordsOnceThenRestoresBeforeLearningWithoutSpawn() {
        var g=game(3,true);for(int i=0;i<25;i++)sort(g);drain(g);for(int i=0;i<5;i++)sort(g);
        assertEquals(30,g.getProgress());assertEquals(GameState.CHALLENGE,g.getState());assertTrue(g.getActiveItem().isEmpty());assertEquals(1,g.getHighScores().size());
        drain(g);assertEquals(GameState.LEVEL_COMPLETE,g.getState());g.update(100);assertEquals(1,g.getHighScores().size());assertTrue(g.getActiveItem().isEmpty());
        g.returnToMenu();assertTrue(g.getChallengeSnapshot().isEmpty());
    }
    @Test void infiniteMutationUsesGlobalCatalogAndPreservesSpawnCleanupEligibility() {
        class Pick extends Random {int index;@Override public int nextInt(int bound){return index;}}
        class Trigger extends Random {@Override public double nextDouble(){return 0;}@Override public int nextInt(int bound){return 0;}}
        var pick=new Pick();var g=new GameEngine(StandardLevels.all(),catalog,new Random(1),new Random(2),new Random(3),InfiniteConfig.standard(),new ProgressProfile(5));
        g.configureChallengeRandoms(new Trigger(),new Trigger(),new Random(4),pick);g.startInfinite();
        for(int i=0;i<5;i++)sort(g);drain(g);var item=g.getActiveItem().orElseThrow();
        var choices=catalog.ids().stream().sorted().filter(id->!id.equals(item.id())).toList();String replacement=choices.stream().filter(id->!g.getSetting().itemIds().contains(id)).findFirst().orElseThrow();pick.index=choices.indexOf(replacement);
        int cleanup=g.getInfiniteSnapshot().orElseThrow().cleanupProgress();long token=g.getItemToken();g.update(InfiniteConfig.standard().startingFallSeconds()*.4+.01);
        assertEquals(replacement,g.getActiveItem().orElseThrow().id());assertEquals(token,g.getItemToken());assertEquals(item.column(),g.getActiveItem().orElseThrow().column());
        sort(g);assertEquals(cleanup+1,g.getInfiniteSnapshot().orElseThrow().cleanupProgress());
    }
    @Test void largeStepCrossesAndResolvesNewItemOnceWithoutAdvancingFutureSpawn() {
        var g=game(3,false);for(int i=0;i<5;i++)sort(g);drain(g);
        var original=g.getActiveItem().orElseThrow();var choices=g.getLevel().itemIds().stream().filter(id->!id.equals(original.id())).toList();
        // The injected replacement seed makes a deterministic choice; route the physical lane elsewhere.
        String expected=choices.get(new Random(5).nextInt(choices.size()));var type=catalog.create(expected,0,4).getCorrectBinType();
        int wrong=(type.ordinal()+1)%4;while(g.getActiveItem().orElseThrow().column()<wrong)g.moveRight();while(g.getActiveItem().orElseThrow().column()>wrong)g.moveLeft();
        g.update(100);assertEquals(GameState.FEEDBACK,g.getState());assertEquals(expected,g.getMistakes().getLast().itemId());assertEquals(2,g.getHp());assertEquals(5,g.getProgress());
        g.update(.5);assertEquals(0,g.getActiveItem().orElseThrow().y());assertEquals(1,g.getMistakes().size());
    }
}
