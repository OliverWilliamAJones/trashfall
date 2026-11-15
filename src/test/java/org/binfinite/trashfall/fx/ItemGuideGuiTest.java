package org.binfinite.trashfall.fx;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;
import org.binfinite.trashfall.engine.TrashCatalog;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named="trashfall.guideGuiTests",matches="true")
class ItemGuideGuiTest {
    @Test void allItemsAppearExactlyOnceWithResponsiveCards() throws Exception {
        Platform.startup(()->{});
        var work=new FutureTask<Void>(()->{
            var guide=new ItemGuideView(new AssetManager());var scroll=new ScrollPane(guide);scroll.setFitToWidth(true);
            var scene=new Scene(scroll,884,661);scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());
            var stage=new Stage();stage.setScene(scene);stage.show();
            try {
                for(double width:new double[]{884,1040,1870}) {
                    scroll.resize(width,661);scroll.applyCss();scroll.layout();
                    assertEquals(38,guide.lookupAll(".help-card").size());
                    for(String id:new TrashCatalog().ids()) {
                        var card=guide.lookup("#guide-"+id);assertNotNull(card);
                        var lesson=org.binfinite.trashfall.model.ItemLessons.forId(id);
                        assertTrue(card.lookupAll(".label").stream().anyMatch(n->((javafx.scene.control.Label)n).getText().equals(lesson.why())));
                        assertEquals(lesson.hazardSafetyTip().isPresent()?1:0,card.lookupAll(".safety-strip").size());
                    }
                    for(var node:guide.lookupAll(".help-card"))assertTrue(node.getBoundsInParent().getWidth()>200);
                }
            } finally {stage.close();}
            return null;
        });Platform.runLater(work);try{work.get(30,TimeUnit.SECONDS);}finally{Platform.exit();}
    }
}
