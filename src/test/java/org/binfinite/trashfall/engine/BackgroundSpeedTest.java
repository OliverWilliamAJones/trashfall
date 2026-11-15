package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class BackgroundSpeedTest {
    @Test void clearCountsExactlyAtTargetAcrossHoldTransitionAndBags() {
        var config=InfiniteConfig.standard();
        var scenes=new InfiniteScenes(StandardLevels.all(),config,new Random(7));
        for(int scene=1;scene<=12;scene++) {
            assertEquals(scene-1,scenes.backgroundsCleared());
            for(int i=0;i<scenes.target()-1;i++)scenes.correct(scene);
            assertEquals(scene-1,scenes.backgroundsCleared());scenes.correct(scene);
            assertEquals(scene,scenes.backgroundsCleared());assertEquals(CleanupPhase.CLEAN_HOLD,scenes.phase());
            scenes.correct(scene);scenes.correct(-1);scenes.update(0);assertEquals(scene,scenes.backgroundsCleared());
            assertEquals(Math.max(1.1,3.2-.55*scene),config.fallSeconds(scene),1e-10);
            scenes.update(1);assertEquals(scene,scenes.backgroundsCleared());scenes.update(.6);
            assertEquals(scene,scenes.backgroundsCleared());assertEquals(scene+1,scenes.ordinal());
        }
    }
    @Test void onlyNewItemsUseNewSpeedAndPauseAndRetryPreserveRules() {
        var catalog=new TrashCatalog();var game=new GameEngine(StandardLevels.all(),catalog,new Random(1),new Random(2),new Random(3),InfiniteConfig.standard(),new ProgressProfile(5));game.startInfinite();
        for(int i=0;i<15;i++) {
            var id=game.getActiveItem().orElseThrow().id();int target=game.getBins().stream().filter(bin->bin.type()==catalog.create(id,0,6).getCorrectBinType()).findFirst().orElseThrow().column();
            while(game.getActiveItem().orElseThrow().column()<target)game.moveRight();while(game.getActiveItem().orElseThrow().column()>target)game.moveLeft();game.hardDrop();while(game.getState()==GameState.CHALLENGE)game.update(100);
        }
        var snapshot=game.getInfiniteSnapshot().orElseThrow();assertEquals(1,snapshot.backgroundsCleared());assertEquals(2.65,snapshot.fallSeconds(),1e-10);
        var item=game.getActiveItem();game.pause();game.update(100);assertEquals(snapshot,game.getInfiniteSnapshot().orElseThrow());game.resume();
        game.update(.1);assertEquals(snapshot.fallSeconds(),game.getInfiniteSnapshot().orElseThrow().fallSeconds());assertEquals(item.orElseThrow().id(),game.getActiveItem().orElseThrow().id());
        game.returnToMenu();game.startInfinite();assertEquals(0,game.getInfiniteSnapshot().orElseThrow().backgroundsCleared());assertEquals(3.2,game.getInfiniteSnapshot().orElseThrow().fallSeconds());
    }
}
