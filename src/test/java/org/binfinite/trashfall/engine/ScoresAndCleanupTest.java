package org.binfinite.trashfall.engine;
import org.binfinite.trashfall.model.*;
import org.binfinite.trashfall.storage.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ScoresAndCleanupTest {
    @TempDir Path temp;
    private final TrashCatalog catalog=new TrashCatalog();
    private GameEngine small() {
        var levels=new ArrayList<LevelConfig>();
        for(int i=1;i<=5;i++)levels.add(new LevelConfig(i,"Test","school",3,100,1,List.of("banana-peel"),StandardLevels.all().getFirst().facts()));
        return new GameEngine(levels,catalog,new Random(1),new Random(){@Override public int nextInt(int b){return b-1;}});
    }
    private void sort(GameEngine g,boolean correct) {
        int lane=correct ? catalog.create(g.getActiveItem().orElseThrow().id(),0,6).getCorrectBinType().ordinal() : 1;
        while(g.getActiveItem().orElseThrow().column()<lane)g.moveRight();
        while(g.getActiveItem().orElseThrow().column()>lane)g.moveLeft();g.hardDrop();
    }
    private void clear(GameEngine g) {while(g.getState()==GameState.RUNNING)sort(g,true);}
    @Test void topFiveStableTiesRoundTripAndImmutable() throws Exception {
        var repo=new HighScoreRepository(temp.resolve("scores"));var list=new ArrayList<HighScoreEntry>();
        for(int i=0;i<8;i++)list.add(new HighScoreEntry("level-1",i/2,Instant.EPOCH.plusSeconds(i)));
        var ranked=HighScoreRepository.rank(list);assertEquals(List.of(3,3,2,2,1),ranked.stream().map(HighScoreEntry::score).toList());
        assertEquals(Instant.EPOCH.plusSeconds(6),ranked.getFirst().recordedAt());
        repo.save(list);assertEquals(ranked,repo.load());assertThrows(UnsupportedOperationException.class,()->ranked.clear());
    }
    @Test void malformedMissingAndUnsupportedFiles() throws Exception {
        var file=temp.resolve("scores");var repo=new HighScoreRepository(file);assertTrue(repo.load().isEmpty());
        for(String bad:List.of("version=2\ncount=0","version=1\ncount=31","version=1\ncount=1", "version=1\ncount=-1")) {
            Files.writeString(file,bad);assertThrows(java.io.IOException.class,repo::load);
        }
        assertThrows(IllegalArgumentException.class,()->new HighScoreEntry("unknown-mode",0,Instant.EPOCH));
        assertThrows(IllegalArgumentException.class,()->new HighScoreEntry("campaign",-1,Instant.EPOCH));
        assertThrows(IllegalArgumentException.class,()->new HighScoreEntry("level-1",1,Instant.EPOCH.minusSeconds(1)));
        Files.writeString(file,"version=1\ncount=1\n0.board=level-1\n0.score=1\n0.time=broken");assertThrows(java.io.IOException.class,repo::load);
    }
    @Test void attemptsResetScoreAndIncludeDoubleBonus() {
        var g=small();g.startCampaign();clear(g);assertEquals(5,g.getScore());assertEquals(5,g.getHighScores().getFirst().score());
        g.continueLevel();clear(g);assertEquals(5,g.getScore());assertEquals(5,g.getHighScores().get(1).score());
        assertTrue(g.getActiveEffects().isEmpty());
    }
    @Test void continuousFiveLevelsRecordOnlyIndividualBestsWithRetryRollback() {
        var g=small();g.startCampaign();
        for(int level=1;level<=5;level++) {
            if(level==2){sort(g,true);for(int i=0;i<3;i++){sort(g,false);g.update(.5);}assertEquals(GameState.GAME_OVER,g.getState());g.retry();assertEquals(0,g.getScore());}
            clear(g);g.update(100);g.hardDrop();g.viewCleanup();g.closeCleanup();g.continueLevel();
        }
        assertEquals(List.of("level-1","level-2","level-3","level-4","level-5"),g.getHighScores().stream().map(HighScoreEntry::board).toList());
        assertTrue(g.getHighScores().stream().allMatch(e->e.score()==5));
    }
    @Test void menuEndsCampaignAndSelectedLaterLevelsCannotRecordIt() throws Exception {
        var path=temp.resolve("progress");new ProgressRepository(path).save(new ProgressProfile(5));
        var g=new GameEngine(new LaunchConfig(false,path));g.startLevel(1);clear(g);g.returnToMenu();g.showLevelSelection();g.startLevel(5);clear(g);
        assertTrue(g.getHighScores().stream().noneMatch(e->e.board().equals("campaign")));
    }
    @Test void saveFailureRetainsSessionScoresAndWarnsOnlyOnce() throws Exception {
        var blocker=temp.resolve("blocker");Files.writeString(blocker,"file");var g=small();
        g.configureHighScores(new HighScoreRepository(blocker.resolve("scores")),Clock.fixed(Instant.EPOCH,ZoneOffset.UTC));
        g.takeProgressWarning();g.startCampaign();clear(g);assertEquals(1,g.getHighScores().size());
        assertTrue(g.takeProgressWarning().isPresent());assertTrue(g.takeProgressWarning().isEmpty());
        g.continueLevel();clear(g);assertEquals(2,g.getHighScores().size());assertTrue(g.takeProgressWarning().isEmpty());
    }
    @Test void normalAndDeveloperFilesAreIsolatedAndReloadable() throws Exception {
        var normal=new LaunchConfig(false,temp.resolve("progress.properties"));var dev=new LaunchConfig(true,normal.normalProgressFile());
        assertNotEquals(normal.highScoreFile(),dev.highScoreFile());
        var g=new GameEngine(dev);g.startLevel(5);clear(g);
        assertTrue(new GameEngine(normal).getHighScores().isEmpty());assertEquals(g.getHighScores(),new GameEngine(dev).getHighScores());
        assertFalse(Files.exists(normal.progressFile()));assertFalse(Files.exists(normal.highScoreFile()));
    }
    @Test void firstClearIsCapturedBeforeSaveAndReplaysSkipIt() throws Exception {
        var config=new LaunchConfig(false,temp.resolve("progress"));var g=new GameEngine(config);g.startLevel(1);clear(g);
        assertTrue(g.isFirstClear());assertTrue(new ProgressRepository(config.progressFile()).load().isCompleted(1));
        assertEquals(g.getHighScores(),new HighScoreRepository(config.highScoreFile()).load());
        g.returnToMenu();g.startLevel(1);clear(g);assertFalse(g.isFirstClear());
        var reload=new GameEngine(config);reload.startLevel(1);clear(reload);assertFalse(reload.isFirstClear());
    }
    @Test void developerPreviewAwardsNothingAndNormalCannotPreview() throws Exception {
        var normal=new GameEngine(new LaunchConfig(false,temp.resolve("p")));normal.showLevelSelection();normal.previewCleanup(1);assertEquals(GameState.LEVEL_SELECTION,normal.getState());
        var dev=new GameEngine(new LaunchConfig(true,temp.resolve("p")));dev.showLevelSelection();dev.previewCleanup(5);assertEquals(GameState.CLEANUP_PREVIEW,dev.getState());
        dev.hardDrop();dev.update(100);dev.continueLevel();assertTrue(dev.getHighScores().isEmpty());assertFalse(dev.getProfile().isCompleted(5));assertTrue(dev.getActiveItem().isEmpty());
        dev.returnToLevelSelection();assertEquals(GameState.LEVEL_SELECTION,dev.getState());
    }
    @Test void nonDivisibleQuartersMistakesAndRetry() {
        assertEquals(List.of(0,0,1,1,2,2,3,3,4),java.util.stream.IntStream.rangeClosed(0,8).map(i->CleanupProgress.stage(i,8)).boxed().toList());
        assertEquals(0,CleanupProgress.stage(3,15));assertEquals(1,CleanupProgress.stage(4,15));assertEquals(2,CleanupProgress.stage(8,15));assertEquals(3,CleanupProgress.stage(12,15));assertEquals(4,CleanupProgress.stage(15,15));
        var g=small();g.startCampaign();sort(g,true);assertEquals(1,g.getCleanupStage());sort(g,false);assertEquals(1,g.getCleanupStage());g.update(.5);
        for(int i=0;i<2;i++){sort(g,false);g.update(.5);}g.retry();assertEquals(0,g.getCleanupStage());
    }
}
