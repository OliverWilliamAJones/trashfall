package org.binfinite.trashfall.fx;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import org.binfinite.trashfall.engine.*;
import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named="trashfall.reviewGuiTests",matches="true")
class LearningReviewGuiTest {
    @Test void capturedItemShieldLessonsAndEmptyStateHaveBackRoutes() throws Exception {
        Platform.startup(()->{});
        var work=new FutureTask<Void>(()->{
            var level=new LevelConfig(1,"Hospital","hospital",10,6,1,List.of("contaminated-iv-bag"),StandardLevels.all().getFirst().facts());
            var game=new GameEngine(List.of(level),new TrashCatalog(),new Random(1),new Random(){@Override public int nextInt(int bound){return Math.min(1,bound-1);}});
            game.startCampaign();while(game.getActiveItem().orElseThrow().column()<3)game.moveRight();game.hardDrop();
            while(game.getState()!=GameState.GAME_OVER) {
                while(game.getActiveItem().orElseThrow().column()>0)game.moveLeft();game.hardDrop();game.update(.5);
            }
            assertEquals(4,game.getMistakes().size());assertTrue(game.getMistakes().getFirst().shieldProtected());
            assertTrue(game.getMistakes().stream().allMatch(m->m.itemId().equals("contaminated-iv-bag")));
            game.reviewMistakes();var screen=new GameScreen(game,new AssetManager());var scene=new Scene(screen,884,661);
            scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());var stage=new Stage();stage.setScene(scene);stage.show();
            try {
                screen.render();screen.applyCss();screen.layout();assertEquals(4,screen.lookupAll(".learning-card").size());
                assertEquals(4,screen.lookupAll(".label").stream().filter(n->n instanceof Label l && l.getText().startsWith("In real life:")).count());
                assertTrue(screen.lookupAll("ImageView").stream().filter(n->n instanceof ImageView).count()>=12);
                game.closeReview();assertEquals(GameState.GAME_OVER,game.getState());
                var emptyLevel=new LevelConfig(1,"School","school",1,6,5,List.of("banana-peel"),level.facts());
                var empty=new GameEngine(List.of(emptyLevel),new TrashCatalog(),new Random(1));empty.startCampaign();while(empty.getActiveItem().orElseThrow().column()>0)empty.moveLeft();empty.hardDrop();empty.reviewMistakes();
                assertEquals(GameState.REVIEW_MISTAKES,empty.getState());assertTrue(empty.getMistakes().isEmpty());empty.closeReview();assertEquals(GameState.LEVEL_COMPLETE,empty.getState());
            }finally{stage.close();}return null;
        });Platform.runLater(work);try{work.get(30,TimeUnit.SECONDS);}finally{Platform.exit();}
    }
}
