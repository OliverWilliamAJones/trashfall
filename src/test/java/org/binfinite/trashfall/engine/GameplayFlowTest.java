package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.*;
import org.binfinite.trashfall.storage.ProgressRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class GameplayFlowTest {
    @TempDir Path directory;
    private void sort(GameEngine game, boolean correct) {
        int lane = game.getBins().stream().filter(bin->bin.type()==new TrashCatalog().create(game.getActiveItem().orElseThrow().id(),0,6).getCorrectBinType()).findFirst().orElseThrow().column();
        if (!correct) lane=(lane+1)%4;
        while(game.getActiveItem().orElseThrow().column()<lane) game.moveRight();
        while(game.getActiveItem().orElseThrow().column()>lane) game.moveLeft();
        game.hardDrop();

        while(game.getState()==GameState.CHALLENGE)game.update(100);
    }
    @Test void developerAccessAndSparseClearsNeverModifyNormalSave() throws Exception {
        Path normal=directory.resolve("progress.properties");
        new ProgressRepository(normal).save(new ProgressProfile(1));String before=Files.readString(normal);
        LaunchConfig config=new LaunchConfig(true,normal);
        assertNotEquals(normal,config.progressFile());var game=new GameEngine(config);
        assertTrue(game.isDeveloperMode());
        for(int i=1;i<=5;i++){assertTrue(game.canSelectLevel(i));assertFalse(game.getProfile().isCompleted(i));}
        assertFalse(game.canSelectLevel(6));assertThrows(IllegalArgumentException.class,()->game.startLevel(6));
        assertTrue(game.startLevel(5));while(game.getState()==GameState.RUNNING)sort(game,true);
        assertEquals(GameState.LEVEL_COMPLETE,game.getState());
        var reopened=new GameEngine(config);assertTrue(reopened.getProfile().isCompleted(5));
        assertFalse(reopened.getProfile().isCompleted(1));assertEquals(before,Files.readString(normal));
        var player=new GameEngine(new LaunchConfig(false,normal));assertFalse(player.canSelectLevel(5));
        assertFalse(player.startLevel(5));assertFalse(player.isDeveloperMode());
        assertFalse(LaunchConfig.fromSystemProperties(normal).developerMode());
    }
    @Test void transitionPausesResumesAndSpawnsOnlyOnceWithoutExcessTime() {
        var game=new GameEngine();game.startCampaign();sort(game,true);sort(game,false);
        assertEquals(2,game.getHp());assertEquals(0,game.getCombo());assertEquals(1,game.getMistakes().size());
        var mistake=game.getMistakes().getFirst();assertFalse(mistake.itemName().isBlank());assertFalse(mistake.explanation().isBlank());
        assertThrows(UnsupportedOperationException.class,()->game.getMistakes().clear());
        game.update(.2);game.pause();game.update(100);game.hardDrop();game.moveLeft();
        assertEquals(GameState.PAUSED,game.getState());assertTrue(game.getActiveItem().isEmpty());
        game.resume();assertEquals(GameState.FEEDBACK,game.getState());game.update(.29);
        assertTrue(game.getActiveItem().isEmpty());game.hardDrop();game.moveRight();
        game.update(100);assertEquals(GameState.RUNNING,game.getState());
        var item=game.getActiveItem().orElseThrow();assertEquals(0,item.y());
        game.update(0);assertEquals(item,game.getActiveItem().orElseThrow());
        assertEquals(2,game.getHp());assertEquals(1,game.getMistakes().size());
    }
    @Test void feedbackPersistsWhileNextItemFallsAndRetryClearsHistory() {
        var game=new GameEngine();game.startCampaign();
        for(int i=0;i<3;i++) {
            sort(game,false);
            if(i<2){game.update(.5);assertTrue(game.isFeedbackVisible());game.update(.1);}
        }
        assertEquals(GameState.GAME_OVER,game.getState());assertTrue(game.getActiveItem().isEmpty());
        assertEquals(3,game.getMistakes().size());game.update(100);game.hardDrop();
        assertEquals(0,game.getHp());assertTrue(game.getActiveItem().isEmpty());
        game.reviewMistakes();assertEquals(GameState.REVIEW_MISTAKES,game.getState());game.update(100);
        game.closeReview();assertEquals(GameState.GAME_OVER,game.getState());
        game.retry();assertTrue(game.getMistakes().isEmpty());assertFalse(game.isFeedbackVisible());
        assertEquals(3,game.getHp());assertEquals(0,game.getScore());
    }
    @Test void completionReviewDoesNotAdvanceOrRelock() {
        var game=new GameEngine();game.startCampaign();sort(game,false);game.update(.5);
        while(game.getState()==GameState.RUNNING)sort(game,true);
        game.reviewMistakes();assertEquals(GameState.REVIEW_MISTAKES,game.getState());
        game.continueLevel();assertEquals(1,game.getLevel().number());game.closeReview();
        assertEquals(GameState.LEVEL_COMPLETE,game.getState());assertTrue(game.getProfile().isAvailable(2));
        int checkpoint=game.getScore();game.continueLevel();assertEquals(checkpoint,game.getScore());assertTrue(game.getMistakes().isEmpty());
    }
}
