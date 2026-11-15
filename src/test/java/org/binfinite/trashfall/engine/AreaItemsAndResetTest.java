package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.*;
import org.binfinite.trashfall.storage.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class AreaItemsAndResetTest {
    @TempDir Path temp;
    private final TrashCatalog catalog=new TrashCatalog();
    @ParameterizedTest @CsvSource({"used-syringe,HAZARDOUS,sharps","contaminated-glove,HAZARDOUS,Clinical",
        "worksheet,RECYCLABLE,unlaminated","broken-crayons,RESIDUAL,specialist","paper-bag,RECYCLABLE,uncoated",
        "foam-box,RESIDUAL,specialist","fishing-line,RESIDUAL,entanglement","broken-flip-flop,RESIDUAL,specialist",
        "street-mask,RESIDUAL,nonclinical","cold-cigarette-butt,RESIDUAL,cool"})
    void newItemsUseFreshPolymorphicContracts(String id,WasteType type,String condition) {
        Trash a=catalog.create(id,0,6),b=catalog.create(id,0,6);
        assertEquals(type,a.getCorrectBinType());assertTrue(a.getSortingExplanation().contains(condition));
        assertTrue(a.getSortingExplanation().length()>50);assertNotSame(a,b);a.hardDrop();assertEquals(0,b.getY());
        assertTrue(new TrashBin(type.ordinal(),type).accepts(a));assertFalse(a.getName().isBlank());
    }
    @Test void exactPoolsCategoriesExclusiveAdditionsAndUnchangedBalance() {
        List<List<String>> expected=List.of(
            List.of("contaminated-iv-bag","expired-medicine","medicine-carton","used-syringe","food-scrap","plastic-bottle","contaminated-glove","snack-wrapper","contaminated-dressing"),
            List.of("paper-notebook","broken-plastic-ruler","pencil-shavings","banana-peel","dry-leaf","worksheet","plastic-bottle","snack-wrapper","battery","broken-crayons"),
            List.of("thermal-receipt","shoebox","broken-plastic-hanger","coffee-grounds","food-scrap","aluminum-can","paper-bag","snack-wrapper","foam-box","discarded-electronics"),
            List.of("broken-sand-spade","sunscreen-bottle","coconut-husk","banana-peel","dry-leaf","fishing-line","aluminum-can","broken-flip-flop","battery"),
            List.of("paper-flyer","broken-umbrella","discarded-vape","dry-leaf","coffee-grounds","newspaper","street-mask","aluminum-can","cold-cigarette-butt","ceramic-cup","battery","discarded-electronics"));
        var levels=StandardLevels.all();assertEquals(38,catalog.ids().size());assertTrue(catalog.ids().contains("cardboard-box"));
        assertEquals(List.of(9,10,10,9,12),levels.stream().map(l->l.itemIds().size()).toList());
        assertEquals(List.of(15,25,30,40,50),levels.stream().map(LevelConfig::target).toList());
        assertEquals(List.of(6.0,5.0,4.0,3.1,2.5),levels.stream().map(LevelConfig::fallSeconds).toList());
        for(int i=0;i<5;i++) {
            assertEquals(expected.get(i),levels.get(i).itemIds());var types=new HashSet<WasteType>();
            levels.get(i).itemIds().forEach(id->types.add(catalog.create(id,0,6).getCorrectBinType()));
            assertEquals(Set.of(WasteType.values()),types);assertTrue(levels.get(i).facts().size()>=3);
        }
        assertEquals(List.of("banana-peel","plastic-bottle","aluminum-can","cardboard-box","newspaper","snack-wrapper"),InfiniteConfig.standard().genericItemIds());
    }
    @Test void revisedBagsStaySeededVariedAndScoreCorrectSortsOnce() {
        for(int level=1;level<=5;level++) {
            var a=seeded();var b=seeded();a.startLevel(level);b.startLevel(level);String previous=null;
            int size=a.getLevel().itemIds().size();
            for(int round=0;round<1;round++) {
                Set<String> seen=new HashSet<>();
                for(int i=0;i<size;i++) {
                    var item=a.getActiveItem().orElseThrow();assertEquals(item,b.getActiveItem().orElseThrow());
                    assertNotEquals(previous,item.id());previous=item.id();seen.add(item.id());sort(a);sort(b);
                }
                assertEquals(Set.copyOf(a.getLevel().itemIds()),seen);
            }
            assertEquals(size,a.getProgress());assertEquals(3,a.getHp());assertEquals(a.getScore(),b.getScore());
        }
    }
    @Test void progressResetPersistsButKeepsScoresAndAllowsFirstClearAgain() throws Exception {
        var config=seed(false,5,90);var game=new GameEngine(config);assertTrue(game.resetProgress());
        assertEquals(new ProgressProfile(0),game.getProfile());assertEquals(90,game.getBest("level-1").orElseThrow());
        var reload=new GameEngine(config);assertTrue(reload.canSelectLevel(1));assertFalse(reload.canSelectLevel(2));assertFalse(reload.canStartInfinite());
        reload.startLevel(1);while(reload.getState()==GameState.RUNNING)sort(reload);
        assertTrue(reload.isFirstClear());assertTrue(reload.getProfile().isCompleted(1));
    }
    @Test void scoreResetPersistsButKeepsAllProgressAndUnlocks() throws Exception {
        var config=seed(false,5,90);var game=new GameEngine(config);assertTrue(game.clearHighScores());
        var reload=new GameEngine(config);assertTrue(reload.getHighScores().isEmpty());assertTrue(reload.getBest("infinite").isEmpty());
        assertEquals(new ProgressProfile(5),reload.getProfile());assertTrue(reload.canStartInfinite());
    }
    @Test void developerResetsNeverTouchNormalFilesAndKeepBypass() throws Exception {
        var normal=seed(false,5,90);var dev=seed(true,2,80);
        byte[] progress=Files.readAllBytes(normal.progressFile()),scores=Files.readAllBytes(normal.highScoreFile());
        var game=new GameEngine(dev);assertTrue(game.resetProgress());assertTrue(game.clearHighScores());
        var reload=new GameEngine(dev);assertTrue(reload.isDeveloperMode());assertTrue(reload.canSelectLevel(5));assertTrue(reload.canStartInfinite());
        assertEquals(Set.of(),reload.getProfile().completed());assertTrue(reload.getHighScores().isEmpty());
        assertArrayEquals(progress,Files.readAllBytes(normal.progressFile()));assertArrayEquals(scores,Files.readAllBytes(normal.highScoreFile()));
    }
    @Test void activeRunsAndNonHomeScreensRejectResetWithoutWrites() throws Exception {
        var config=seed(false,5,90);var game=new GameEngine(config);byte[] progress=Files.readAllBytes(config.progressFile());
        game.startLevel(2);assertFalse(game.resetProgress());assertFalse(game.clearHighScores());assertArrayEquals(progress,Files.readAllBytes(config.progressFile()));
        game.returnToMenu();game.showHelp();assertFalse(game.resetProgress());game.returnToMenu();game.showLevelSelection();assertFalse(game.clearHighScores());
    }
    @Test void failedWritesKeepAuthoritativeRecordsAndNeverDeleteDirectories() throws Exception {
        var config=seed(false,5,90);var game=new GameEngine(config);
        Files.move(config.progressFile(),temp.resolve("progress-backup"));Files.createDirectory(config.progressFile());
        Files.writeString(config.progressFile().resolve("sentinel"),"keep");
        assertFalse(game.resetProgress());assertEquals(new ProgressProfile(5),game.getProfile());assertEquals("keep",Files.readString(config.progressFile().resolve("sentinel")));
        Files.move(config.highScoreFile(),temp.resolve("score-backup"));Files.createDirectory(config.highScoreFile());Files.writeString(config.highScoreFile().resolve("sentinel"),"keep");
        assertFalse(game.clearHighScores());assertEquals(90,game.getBest("level-1").orElseThrow());assertEquals("keep",Files.readString(config.highScoreFile().resolve("sentinel")));
    }
    @Test void missingAndCorruptRecordsCanBeResetToReadableDefaults() throws Exception {
        var config=new LaunchConfig(false,temp.resolve("missing/progress.properties"));var missing=new GameEngine(config);
        assertTrue(missing.resetProgress());assertTrue(missing.clearHighScores());assertEquals(new ProgressProfile(0),new ProgressRepository(config.progressFile()).load());
        Files.writeString(config.progressFile(),"version=99\ntruncated=");Files.writeString(config.highScoreFile(),"corrupt");
        var corrupt=new GameEngine(config);assertTrue(corrupt.resetProgress());assertTrue(corrupt.clearHighScores());
        assertEquals(new ProgressProfile(0),new ProgressRepository(config.progressFile()).load());assertTrue(new HighScoreRepository(config.highScoreFile()).load().isEmpty());
    }
    private LaunchConfig seed(boolean developer,int clears,int score) throws Exception {
        var config=new LaunchConfig(developer,temp.resolve("progress.properties"));new ProgressRepository(config.progressFile()).save(new ProgressProfile(clears));
        new HighScoreRepository(config.highScoreFile()).save(List.of(new HighScoreEntry("level-1",score,Instant.EPOCH),new HighScoreEntry("campaign",score,Instant.EPOCH),new HighScoreEntry("infinite",score,Instant.EPOCH)));return config;
    }
    private GameEngine seeded() {return new GameEngine(StandardLevels.all(),catalog,new Random(42),new Random(2),new Random(3),InfiniteConfig.standard(),new ProgressProfile(5));}
    private void sort(GameEngine game) {
        int lane = game.getBins().stream().filter(bin->bin.type()==catalog.create(game.getActiveItem().orElseThrow().id(),0,6).getCorrectBinType()).findFirst().orElseThrow().column();
        while(game.getActiveItem().orElseThrow().column()<lane)game.moveRight();while(game.getActiveItem().orElseThrow().column()>lane)game.moveLeft();game.hardDrop();

        while(game.getState()==GameState.CHALLENGE)game.update(100);
    }
}
