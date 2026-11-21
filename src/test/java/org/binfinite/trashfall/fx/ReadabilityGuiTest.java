package org.binfinite.trashfall.fx;

import javafx.application.Platform;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.input.*;
import javafx.stage.Stage;
import org.binfinite.trashfall.engine.*;
import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

/** Real JavaFX layout/skin checks, with captures; synthetic input is not a physical keyboard test. */
@EnabledIfSystemProperty(named="trashfall.readabilityGuiTests",matches="true")
class ReadabilityGuiTest {
    @TempDir Path temp;
    private Stage stage;private GameScreen screen;private GameEngine game;
    @Test void lessonsHelpFontScrollAndMutationCueAcrossWindowSizes() throws Exception {
        Platform.startup(()->{});var work=new FutureTask<Void>(()->{
            game=new GameEngine(new LaunchConfig(true,temp.resolve("progress.properties")));
            class Trigger extends Random {public int nextInt(int n){return 0;}public double nextDouble(){return 0;}}
            game.configureChallengeRandoms(new Trigger(),new Trigger(),new Random(2),new Random(3));
            var assets=new AssetManager();screen=new GameScreen(game,assets);stage=new Stage();
            var scene=new Scene(screen,1040,780);scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());stage.setScene(scene);stage.show();
            try {
                game.showHelp();screen.render();var tabs=(TabPane)screen.lookup("#help-tabs");
                assertEquals(6,tabs.getTabs().size());
                for(int width:new int[]{884,1040,1870}) {
                    screen.resize(width,width==1870?1000:width==1040?780:661);
                    for(int tab=0;tab<6;tab++) {
                        tabs.getSelectionModel().select(tab);layout();var pane=(ScrollPane)tabs.getTabs().get(tab).getContent();
                        assertEquals(0,pane.getVvalue(),1e-10);
                        var viewport=pane.lookup(".viewport");assertNotNull(viewport);
                        assertTrue(pane.localToScene(pane.getBoundsInLocal()).getMinY()>=tabs.localToScene(tabs.getBoundsInLocal()).getMinY()+38);
                        assertTrue(pane.getContent().getBoundsInLocal().getWidth()<=pane.getViewportBounds().getWidth()+2,"No horizontal overflow");
                        for(var node:pane.getContent().lookupAll(".label"))if(node instanceof Label label)assertEquals("Jersey 20",label.getFont().getFamily(),label.getText());
                        if(tab==3)assertEquals(38,pane.getContent().lookupAll(".help-card").size());
                        capture("help-"+width+"-"+tab);
                        pane.setVvalue(.5);layout();screen.resize(width,width==1870?1000:width==1040?780:661);layout();assertEquals(.5,pane.getVvalue(),1e-8,"Resize doesn't reset scroll");
                    }
                }
                tabs.getSelectionModel().select(3);layout();var pane=(ScrollPane)tabs.getTabs().get(3).getContent();
                var bar=(ScrollBar)pane.lookupAll(".scroll-bar").stream().filter(n->((ScrollBar)n).getOrientation()==javafx.geometry.Orientation.VERTICAL).findFirst().orElseThrow();
                assertTrue(bar.getWidth()>=14);assertNotNull(bar.lookup(".thumb"));assertNotNull(bar.lookup(".track"));
                var thumb=(Region)bar.lookup(".thumb");var track=(Region)bar.lookup(".track");assertFalse(thumb.getBackground().equals(track.getBackground()));
                pane.setVvalue(0);pane.lookup(".viewport").fireEvent(new ScrollEvent(ScrollEvent.SCROLL,50,100,50,100,false,false,false,false,false,false,0,-200,0,-200,ScrollEvent.HorizontalTextScrollUnits.NONE,0,ScrollEvent.VerticalTextScrollUnits.NONE,0,0,null));
                assertTrue(pane.getVvalue()>0,"Native wheel handler scrolls");
                pane.requestFocus();double before=pane.getVvalue();pane.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED,"","",KeyCode.PAGE_DOWN,false,false,false,false));assertTrue(pane.getVvalue()>before,"Keyboard page scroll");
                before=pane.getVvalue();bar.increment();assertTrue(pane.getVvalue()>before,"Native scrollbar is connected to viewport");capture("scrollbar");
                for(int width:new int[]{884,1040,1870})for(int level:new int[]{1,3,4}) {
                    game.returnToMenu();game.showLevelSelection();screen.render();screen.resize(width,width==1870?1000:width==1040?780:661);layout();
                    var card=screen.lookupAll(".environment-card").stream().filter(n->n.getAccessibleText().startsWith("Level "+level+" ·")).map(n->(Button)n).findFirst().orElseThrow();card.fire();if(screen.isStoryActive()){screen.storySkip();screen.advancePresentation(4.6);screen.render();}layout();
                    var panel=screen.lookup(".overlay-panel");assertNotNull(panel);var bounds=panel.localToScene(panel.getBoundsInLocal());
                    assertTrue(bounds.getMinY()>=0 && bounds.getMaxY()<=screen.getHeight()+1,"Modal actions fit "+level+" at "+width);
                    capture("modal-"+width+"-"+level);assertTrue(screen.closeMenuModal());
                }
                // Wide/narrow image lessons: only hazardous objects receive a safety strip.
                for(int width:new int[]{884,1040,1870}) {
                    var lessons=new VBox(14,TeachingViews.review(new Mistake("battery","Spent rechargeable lithium-ion battery",WasteType.RECYCLABLE,WasteType.HAZARDOUS,ItemLessons.forId("battery").why(),true),assets),
                        TeachingViews.review(new Mistake("snack-wrapper","Multilayer plastic snack wrapper",WasteType.BIODEGRADABLE,WasteType.RESIDUAL,ItemLessons.forId("snack-wrapper").why(),false),assets));
                    var scroll=new ScrollPane(lessons);scroll.setFitToWidth(true);screen.setCenter(scroll);screen.resize(width,width==1870?1000:780);layout();assertEquals(1,lessons.lookupAll(".safety-strip").size());capture("review-"+width);
                }
                var sample=new VBox(12,MenuViews.text("5 S s 2 Z 0 O 1 I l 8 B · 15 / 25 / 50","title"),MenuViews.text("Clean empty PET drink bottle","paragraph"),MenuViews.text("This cup is fired ceramic, not bottle glass. Its material behaves differently during recycling.","paragraph"),MenuViews.text("You chose • Correct bin → Recyclable — Best: 50","paragraph"));screen.setCenter(sample);layout();capture("font");
                game.returnToMenu();screen.render();game.startLevel(5);screen.render();for(int i=0;i<38;i++){correct();drain();}
                assertEquals(3,game.getActiveEffects().size());assertTrue(game.getChallengeSnapshot().orElseThrow().active(ChallengeType.MUTATION));
                for(int column:new int[]{0,1,3}){move(column);screen.render();layout();assertTrue(screen.lookup("#mutation-item-cue").isVisible());capture("cue-lane-"+column);}
                var frozen=game.getActiveItem().orElseThrow();game.pause();screen.render();game.update(10);assertEquals(frozen,game.getActiveItem().orElseThrow());capture("cue-paused");game.resume();screen.render();
                game.update(2.3);screen.render();layout();assertTrue(game.getActiveItem().orElseThrow().transformed());assertFalse(screen.lookup("#mutation-item-cue").isVisible());capture("cue-after");
                game.returnToMenu();screen.render();game.startLevel(1);screen.render();layout();assertFalse(screen.lookup("#mutation-item-cue").isVisible());capture("no-cue");
                return null;
            } finally {stage.close();}
        });Platform.runLater(work);try{work.get(90,TimeUnit.SECONDS);}finally{Platform.exit();}
    }
    private void move(int lane){while(game.getActiveItem().orElseThrow().column()<lane)game.moveRight();while(game.getActiveItem().orElseThrow().column()>lane)game.moveLeft();}
    private void correct(){String id=game.getActiveItem().orElseThrow().id();var type=new TrashCatalog().create(id,0,6).getCorrectBinType();move(game.getBins().stream().filter(b->b.type()==type).findFirst().orElseThrow().column());game.hardDrop();screen.render();}
    private void drain(){while(game.getState()==GameState.CHALLENGE){game.update(100);screen.render();}}
    private void layout(){screen.applyCss();screen.layout();}
    private void capture(String name)throws Exception{var image=screen.snapshot(null,null);var out=new java.awt.image.BufferedImage((int)image.getWidth(),(int)image.getHeight(),java.awt.image.BufferedImage.TYPE_INT_ARGB);for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++)out.setRGB(x,y,image.getPixelReader().getArgb(x,y));var dir=Path.of("target/readability-captures");Files.createDirectories(dir);javax.imageio.ImageIO.write(out,"png",dir.resolve(name+".png").toFile());}
}

