package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.*;
import org.binfinite.trashfall.storage.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

class InfiniteModeTest {
    @TempDir Path temp;
    private final TrashCatalog catalog=new TrashCatalog();
    private GameEngine game(long backgroundSeed) {
        return new GameEngine(StandardLevels.all(),catalog,new Random(42),new Random(9),new Random(backgroundSeed),InfiniteConfig.standard(),new ProgressProfile(5));
    }
    private void sort(GameEngine g,boolean correct) {
        int lane = g.getBins().stream().filter(bin->bin.type()==catalog.create(g.getActiveItem().orElseThrow().id(),0,6).getCorrectBinType()).findFirst().orElseThrow().column();if(!correct)lane=(lane+1)%4;
        while(g.getActiveItem().orElseThrow().column()<lane)g.moveRight();while(g.getActiveItem().orElseThrow().column()>lane)g.moveLeft();g.hardDrop();

        while(g.getState()==GameState.CHALLENGE)g.update(100);
    }
    private InfiniteSnapshot snap(GameEngine g){return g.getInfiniteSnapshot().orElseThrow();}
    private void clean(GameEngine g){while(snap(g).phase()==CleanupPhase.CLEANING)sort(g,true);}
    @Test void accessRequiresAllActualClearsAndDeveloperDoesNotFalsifyThem() throws Exception {
        var path=temp.resolve("progress");var fresh=new GameEngine(new LaunchConfig(false,path));assertFalse(fresh.canStartInfinite());assertFalse(fresh.startInfinite());
        new ProgressRepository(path).save(new ProgressProfile(Set.of(1,2,3,5)));
        assertFalse(new GameEngine(new LaunchConfig(false,path)).canStartInfinite());
        new ProgressRepository(path).save(new ProgressProfile(5));assertTrue(new GameEngine(new LaunchConfig(false,path)).startInfinite());
        var dev=new GameEngine(new LaunchConfig(true,path));assertTrue(dev.startInfinite());assertTrue(dev.getProfile().completed().isEmpty());
        assertEquals(new ProgressProfile(5),new ProgressRepository(path).load());
    }
    @Test void configValidatesAndSpeedCapsWithoutUsingScore() {
        var c=InfiniteConfig.standard();var levels=StandardLevels.all();
        assertEquals(3.0,c.fallSeconds(0,levels));assertEquals(2.2,c.fallSeconds(40,levels),1e-10);
        assertEquals(1.8,c.fallSeconds(55,levels),1e-10);assertEquals(1.8,c.fallSeconds(Integer.MAX_VALUE,levels),1e-10);
        assertThrows(IllegalArgumentException.class,()->c.tier(-1,levels));
        assertThrows(IllegalArgumentException.class,()->new InfiniteConfig(3.0,2.2,0,12,1,.6,List.of("banana-peel")));
        assertThrows(IllegalArgumentException.class,()->new InfiniteConfig(Double.NaN,2.2,1.8,12,1,.6,List.of("banana-peel")));
    }
    @Test void freshResetNoTargetNoStandardRecordsAndSpeedChangesAtSpawn() {
        var g=game(1);g.startInfinite();assertEquals(3.0,snap(g).fallSeconds());assertEquals(15,snap(g).cleanupTarget());
        for(int i=0;i<9;i++)sort(g,true);assertEquals(0,snap(g).speedTier());assertEquals(InfiniteConfig.standard().fallSeconds(9,StandardLevels.all()),snap(g).fallSeconds());
        sort(g,true);assertEquals(0,snap(g).speedTier());assertEquals(InfiniteConfig.standard().fallSeconds(10,StandardLevels.all()),snap(g).fallSeconds(),1e-10);
        for(int i=0;i<150;i++)sort(g,true);assertEquals(GameState.RUNNING,g.getState());assertEquals(1.8,snap(g).fallSeconds(),1e-10);assertTrue(g.getHighScores().isEmpty());
        g.returnToMenu();assertEquals(1,g.getHighScores().size());g.startInfinite();assertEquals(0,g.getScore());assertEquals(0,g.getProgress());assertEquals(0,g.getCombo());assertEquals(3,g.getHp());assertEquals(1,snap(g).sceneOrdinal());assertEquals(15,snap(g).cleanupTarget());assertTrue(g.getActiveEffects().isEmpty());assertTrue(g.getMistakes().isEmpty());
    }
    @Test void sceneOrdinalControlsTargetsAcrossMultipleBagsAndSeededOrder() {
        for(int seed=0;seed<20;seed++) {
            var a=new InfiniteScenes(StandardLevels.all(),InfiniteConfig.standard(),new Random(seed));
            var b=new InfiniteScenes(StandardLevels.all(),InfiniteConfig.standard(),new Random(seed));
            Set<String> visited=new HashSet<>();String previous="";
            for(int n=1;n<=16;n++) {
                assertEquals(n,a.ordinal());assertEquals(a.setting(),b.setting());assertNotEquals(previous,a.setting().themeId());
                assertEquals(List.of(15,25,30,40,50).get(Math.min(n,5)-1),a.target());
                visited.add(a.setting().themeId());if(n%5==0){assertEquals(5,visited.size());visited.clear();}
                previous=a.setting().themeId();
                for(int i=0;i<a.target();i++){a.correct(n);b.correct(n);}
                assertEquals(CleanupPhase.CLEAN_HOLD,a.phase());a.correct(n);assertEquals(a.target(),a.progress());
                a.update(1);b.update(1);assertEquals(n,a.ordinal());assertEquals(CleanupPhase.TRANSITION,a.phase());
                a.update(.6);b.update(.6);assertEquals(0,a.progress());
                a.correct(-1);a.correct(n);assertEquals(0,a.progress());
            }
        }
    }
    @Test void genericSpawnEligibilityActivePreservationAndNoPoolLeak() {
        var g=game(6);g.startInfinite();clean(g);assertEquals(CleanupPhase.CLEAN_HOLD,snap(g).phase());
        var item=g.getActiveItem().orElseThrow();assertTrue(InfiniteConfig.standard().genericItemIds().contains(item.id()));
        var effects=g.getActiveEffects();int combo=g.getCombo(),score=g.getScore();
        g.update(1);assertEquals(CleanupPhase.TRANSITION,snap(g).phase());assertEquals(item.id(),g.getActiveItem().orElseThrow().id());
        assertEquals(item.column(),g.getActiveItem().orElseThrow().column());assertTrue(g.getActiveItem().orElseThrow().y()>0);
        // Generic hard drops during the transition count for run totals and rewards only.
        for(int i=0;i<10;i++){assertTrue(InfiniteConfig.standard().genericItemIds().contains(g.getActiveItem().orElseThrow().id()));sort(g,true);}
        assertEquals(15,snap(g).cleanupProgress());assertEquals(1,snap(g).sceneOrdinal());assertEquals(combo+10,g.getCombo());assertTrue(g.getScore()>score);
        g.update(.6);assertEquals(2,snap(g).sceneOrdinal());assertEquals(25,snap(g).cleanupTarget());assertEquals(0,snap(g).cleanupProgress());
        sort(g,true);assertEquals(0,snap(g).cleanupProgress(),"Generic item may not count even after scene activation");
        for(int i=0;i<8;i++){assertTrue(snap(g).setting().itemIds().contains(g.getActiveItem().orElseThrow().id()));sort(g,true);}
        assertEquals(8,snap(g).cleanupProgress());assertTrue(g.getActiveEffects().size()>=effects.size());
    }
    @Test void holdTransitionAndMistakeTimersFreezeDuringPauseAndFeedback() {
        var g=game(4);g.startInfinite();clean(g);g.update(.4);var frozen=snap(g);var item=g.getActiveItem();
        g.pause();g.update(100);g.hardDrop();assertEquals(frozen,snap(g));assertEquals(item,g.getActiveItem());g.resume();
        sort(g,false);var feedback=snap(g);var effects=g.getActiveEffects();g.update(.2);g.pause();g.update(100);g.resume();g.update(20);
        assertEquals(GameState.RUNNING,g.getState());assertEquals(feedback,snap(g));assertEquals(effects,g.getActiveEffects());
        g.update(.6);assertEquals(CleanupPhase.TRANSITION,snap(g).phase());g.pause();var transition=snap(g);g.update(100);assertEquals(transition,snap(g));
    }
    @Test void bonusPointsCountOnceAndSlowMotionDoesNotOverwriteBaseSpeed() {
        var g=new GameEngine(StandardLevels.all(),catalog,new Random(5),new Random(){@Override public int nextInt(int b){return b-1;}},new Random(2),InfiniteConfig.standard(),new ProgressProfile(5));
        g.startInfinite();for(int i=0;i<24;i++)sort(g,true);
        assertTrue(g.getScore()>g.getProgress());assertEquals(24,g.getProgress());assertEquals(0,snap(g).speedTier());assertEquals(15,snap(g).cleanupProgress());
        for(int i=0;i<12;i++)sort(g,true);
        assertTrue(g.getActiveEffects().stream().anyMatch(e->e.type()==PowerUpType.SLOW_MOTION));double base=snap(g).fallSeconds();assertEquals(InfiniteConfig.standard().fallSeconds(g.getProgress(),StandardLevels.all()),base,1e-10);
        g.update(.2);assertEquals(.1/base,g.getActiveItem().orElseThrow().y(),1e-9);assertEquals(base,snap(g).fallSeconds());
        sort(g,false);assertEquals(0,g.getCombo());assertEquals(0,snap(g).speedTier());
    }
    @Test void gameOverExitAndPlayAgainFinalizeExactlyOnceAndKeepBest() throws Exception {
        var g=game(8);var repo=new HighScoreRepository(temp.resolve("scores"));g.configureHighScores(repo,Clock.systemUTC());
        assertTrue(g.getBest("infinite").isEmpty());g.startInfinite();sort(g,true);
        while(g.getState()!=GameState.GAME_OVER){sort(g,false);g.update(.5);}
        assertEquals(1,g.getBest("infinite").orElseThrow());assertEquals(1,repo.load().size());
        g.update(99);g.reviewMistakes();g.closeReview();assertEquals(1,g.getHighScores().size());g.retry();assertEquals(0,g.getScore());assertEquals(3,g.getHp());
        g.pause();g.returnToLevelSelection();assertEquals(1,g.getHighScores().size(),"Zero run excluded");g.startInfinite();sort(g,true);sort(g,true);g.pause();g.returnToLevelSelection();
        assertEquals(2,g.getBest("infinite").orElseThrow());assertEquals(2,repo.load().size());g.returnToMenu();assertEquals(2,g.getHighScores().size());
    }
    @Test void infiniteTopFivePersistsAndOldVersionOneFilesStayReadable() throws Exception {
        var repo=new HighScoreRepository(temp.resolve("scores"));var old=List.of(new HighScoreEntry("level-1",24,Instant.EPOCH));repo.save(old);assertEquals(old,repo.load());
        var all=new ArrayList<>(old);for(int i=0;i<12;i++)all.add(new HighScoreEntry("infinite",i,Instant.EPOCH.plusSeconds(i)));
        repo.save(all);assertEquals(List.of(11,10,9,8,7),repo.load().stream().filter(e->e.board().equals("infinite")).map(HighScoreEntry::score).toList());assertEquals(old.getFirst(),repo.load().getFirst());
    }
    @Test void independentBackgroundStreamDoesNotConsumeTrashOrRewardRandomness() {
        class CountingRandom extends Random {int calls;CountingRandom(long s){super(s);}@Override public int nextInt(int b){calls++;return super.nextInt(b);}}
        var trash=new CountingRandom(1);var reward=new CountingRandom(2);var background=new CountingRandom(3);
        var g=new GameEngine(StandardLevels.all(),catalog,trash,reward,background,InfiniteConfig.standard(),new ProgressProfile(5));g.startInfinite();clean(g);
        int t=trash.calls,r=reward.calls;g.update(1);assertEquals(t,trash.calls);assertEquals(r,reward.calls);
        int bg=background.calls;sort(g,true);assertEquals(bg,background.calls);
        var a=game(7);var b=game(7);a.startInfinite();b.startInfinite();for(int i=0;i<20;i++){assertEquals(a.getActiveItem(),b.getActiveItem());sort(a,true);sort(b,true);}
    }
    @Test void savedBestIsPerBoardAndNeverUsesCampaignTotal() throws Exception {
        var repo=new HighScoreRepository(temp.resolve("scores"));
        repo.save(List.of(new HighScoreEntry("level-1",24,Instant.EPOCH),new HighScoreEntry("infinite",42,Instant.EPOCH)));
        var g=game(1);g.configureHighScores(repo,Clock.systemUTC());
        assertEquals(24,g.getBest("level-1").orElseThrow());assertTrue(g.getBest("level-2").isEmpty());assertEquals(42,g.getBest("infinite").orElseThrow());
        assertThrows(IllegalArgumentException.class,()->g.getBest("level-6"));
        g.startInfinite();assertEquals("infinite",g.getScoreboardId());assertEquals(42,g.getBest(g.getScoreboardId()).orElseThrow());
    }
    @Test void infiniteSaveFailureKeepsRankedSessionAndDoesNotRetryEveryUpdate() throws Exception {
        var blocker=temp.resolve("file");Files.writeString(blocker,"not a directory");var g=game(1);
        g.configureHighScores(new HighScoreRepository(blocker.resolve("scores")),Clock.systemUTC());g.takeProgressWarning();
        g.startInfinite();sort(g,true);g.returnToMenu();assertEquals(1,g.getBest("infinite").orElseThrow());
        assertTrue(g.takeProgressWarning().isPresent());for(int i=0;i<100;i++)g.update(1);g.returnToMenu();
        assertEquals(1,g.getHighScores().size());assertTrue(g.takeProgressWarning().isEmpty());assertEquals("not a directory",Files.readString(blocker));
    }
    @Test void developerInfiniteRecordsNeverEnterNormalFiles() throws Exception {
        var config=new LaunchConfig(false,temp.resolve("progress.properties"));new ProgressRepository(config.progressFile()).save(new ProgressProfile(5));
        var normalScores=List.of(new HighScoreEntry("level-1",24,Instant.EPOCH));new HighScoreRepository(config.highScoreFile()).save(normalScores);
        String before=Files.readString(config.progressFile()),scoresBefore=Files.readString(config.highScoreFile());
        var devConfig=new LaunchConfig(true,config.normalProgressFile());var dev=new GameEngine(devConfig);dev.startInfinite();sort(dev,true);dev.returnToMenu();
        assertEquals(1,new GameEngine(devConfig).getBest("infinite").orElseThrow());assertTrue(new GameEngine(config).getBest("infinite").isEmpty());
        assertEquals(before,Files.readString(config.progressFile()));assertEquals(scoresBefore,Files.readString(config.highScoreFile()));
    }
    @Test void repeatedZeroUpdatesAndMistakesCannotAdvanceSceneOrCleanup() {
        var g=game(3);g.startInfinite();sort(g,true);var before=snap(g);sort(g,false);g.update(.5);
        for(int i=0;i<100;i++)g.update(0);
        assertEquals(before.sceneOrdinal(),snap(g).sceneOrdinal());assertEquals(before.cleanupProgress(),snap(g).cleanupProgress());assertEquals(before.cleanupTarget(),snap(g).cleanupTarget());
        g.returnToLevelSelection();g.startInfinite();assertEquals(15,snap(g).cleanupTarget());assertEquals(1,snap(g).sceneOrdinal());
    }

}
