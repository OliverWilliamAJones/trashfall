package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.*;
import org.binfinite.trashfall.storage.ProgressRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class ProgressTest {
    @TempDir Path directory;
    private GameEngine saved(Path path) { return new GameEngine(new ProgressRepository(path)); }
    private void sort(GameEngine game, boolean correct) {
        int destination = game.getBins().stream().filter(bin->bin.type()==new TrashCatalog().create(game.getActiveItem().orElseThrow().id(), 0, 6).getCorrectBinType()).findFirst().orElseThrow().column();
        if (!correct) destination = (destination + 1) % 4;
        while (game.getActiveItem().orElseThrow().column() < destination) game.moveRight();
        while (game.getActiveItem().orElseThrow().column() > destination) game.moveLeft();
        game.hardDrop();

        while(game.getState()==GameState.CHALLENGE)game.update(100);
    }
    private void clear(GameEngine game) { while (game.getState() == GameState.RUNNING) sort(game, true); }
    @Test void freshAccessAndInvalidSelections() {
        var game = saved(directory.resolve("progress.properties"));
        game.showLevelSelection(); assertEquals(GameState.LEVEL_SELECTION, game.getState());
        assertTrue(game.getActiveItem().isEmpty());
        assertTrue(game.getProfile().isAvailable(1));
        for (int level = 2; level <= 5; level++) { assertFalse(game.getProfile().isAvailable(level)); assertFalse(game.startLevel(level)); }
        for (int level : new int[]{-1,0,6,99}) assertThrows(IllegalArgumentException.class, () -> game.startLevel(level));
        assertTrue(game.startLevel(1)); assertFalse(game.startLevel(1));
    }
    @Test void savesAtTargetBeforeContinueAndReplayIsIdempotent() throws Exception {
        Path file = directory.resolve("progress.properties"); var game = saved(file);
        game.startLevel(1);
        for (int i=0;i<14;i++) sort(game,true);
        assertFalse(Files.exists(file)); sort(game,true);
        assertEquals(GameState.LEVEL_COMPLETE, game.getState());
        assertEquals(1, new ProgressRepository(file).load().completedLevels());
        String original = Files.readString(file);
        game.update(100); game.hardDrop(); assertEquals(original, Files.readString(file));
        game.returnToMenu(); assertTrue(game.startLevel(1)); clear(game);
        assertEquals(original, Files.readString(file));
        var reopened = saved(file); assertTrue(reopened.getProfile().isCompleted(1));
        assertTrue(reopened.startLevel(2)); assertEquals(0,reopened.getScore());
        assertEquals(3,reopened.getHp()); assertEquals(0,reopened.getCombo()); assertEquals(0,reopened.getProgress());
        sort(reopened,true); for(int i=0;i<3;i++){sort(reopened,false);reopened.update(GameTiming.WRONG_TRANSITION_SECONDS);}
        reopened.retry(); assertEquals(0,reopened.getScore()); assertTrue(reopened.getProfile().isCompleted(1));
    }
    @Test void continueCarriesScoreAndFailureRollsBackWithoutRelocking() {
        var game = saved(directory.resolve("progress.properties"));game.startLevel(1);clear(game);int checkpoint = game.getScore();game.continueLevel();
        assertEquals(checkpoint,game.getScore()); sort(game,true);
        for(int i=0;i<3;i++){sort(game,false);game.update(GameTiming.WRONG_TRANSITION_SECONDS);}
        game.retry();assertEquals(checkpoint,game.getScore());assertTrue(game.getProfile().isAvailable(2));
        game.returnToMenu();game.startLevel(2);assertEquals(0,game.getScore());
    }
    @Test void malformedMissingTruncatedAndFutureFilesAreSafe() throws Exception {
        Path file=directory.resolve("progress.properties");assertEquals(0,new ProgressRepository(file).load().completedLevels());
        for(String text:new String[]{"", "version=1", "version=2\ncompletedLevels=4", "version=1\ncompletedLevels=-1",
                "version=1\ncompletedLevels=6", "version=1\ncompletedLevels=banana", "version=1\ncompletedLevels=\\uZZZZ"}) {
            Files.writeString(file,text);var game=saved(file);
            assertEquals(0,game.getProfile().completedLevels());assertTrue(game.takeProgressWarning().isPresent());
            assertTrue(game.takeProgressWarning().isEmpty());assertEquals(text,Files.readString(file));
        }
    }
    @Test void failedSaveKeepsSessionUnlockAndWarnsOnce() throws Exception {
        Path file=directory.resolve("blocked");
        var game=saved(file); assertTrue(game.takeProgressWarning().isEmpty());
        Files.createDirectory(file);Files.writeString(file.resolve("sentinel"),"preserve");
        game.startLevel(1);clear(game);assertTrue(game.getProfile().isAvailable(2));
        assertTrue(game.takeProgressWarning().orElseThrow().contains("could not be saved"));
        game.update(100);assertTrue(game.takeProgressWarning().isEmpty());
        game.returnToMenu();assertTrue(game.startLevel(2));clear(game);
        assertTrue(game.takeProgressWarning().isEmpty());
        assertEquals("preserve",Files.readString(file.resolve("sentinel")));
    }
    @Test void earlierReplayCannotReduceHigherCompletion() throws Exception {
        Path file=directory.resolve("progress.properties");new ProgressRepository(file).save(new ProgressProfile(4));
        var game=saved(file);game.startLevel(1);clear(game);game.returnToMenu();
        assertEquals(4,game.getProfile().completedLevels());assertEquals(4,new ProgressRepository(file).load().completedLevels());
    }
    @Test void repositoryRoundTripAndValidationUseOnlyTemporaryLocation() throws Exception {
        var repository=new ProgressRepository(directory.resolve("nested/progress.properties"));
        for(int i=0;i<=5;i++){repository.save(new ProgressProfile(i));assertEquals(i,repository.load().completedLevels());}
        try(var files=Files.list(directory.resolve("nested"))){assertEquals(1,files.count());}
        assertThrows(IllegalArgumentException.class,()->new ProgressProfile(6));
        assertThrows(IllegalArgumentException.class,()->new ProgressProfile(0).complete(2));
        assertEquals(5,new ProgressProfile(5).complete(1).completedLevels());
        assertThrows(IllegalArgumentException.class,()->new ProgressProfile(5).isAvailable(6));
    }
}
