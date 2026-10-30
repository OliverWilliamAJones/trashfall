package org.binfinite.trashfall.fx;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import org.binfinite.trashfall.engine.*;
import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

/** Focused rendering follow-up; runs in its own toolkit lifetime, without a campaign replay. */
@EnabledIfSystemProperty(named="trashfall.polishGuiTests",matches="true")
class GameplayPolishGuiTest {
    private GameEngine game;
    private GameScreen screen;
    private Stage stage;
    @Test void footerResizeRewardHighlightsAndHelpScroll() throws Exception {
        Platform.startup(()->{});
        try { fx(()->{
            var sample=StandardLevels.all().getFirst();
            game=new GameEngine(List.of(new LevelConfig(1,"School","school",100,100,1,List.of("banana-peel"),sample.facts())),new TrashCatalog(),new Random(42),new Random(){@Override public int nextInt(int bound){return 0;}});
            screen=new GameScreen(game,new AssetManager());var scene=new Scene(screen,1040,780);
            scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());
            stage=new Stage();stage.setTitle("TrashFall polish verification");stage.setScene(scene);stage.show();
            game.startCampaign();screen.render();sort(true);sort(true);sort(true);
            screen.advancePresentation(.2);screen.render();assertEquals(3,game.getActiveEffects().size());
            for(double[] size:new double[][]{{1870,1000},{1040,780},{884,661}}) {
                screen.resize(size[0],size[1]);capture("reward-"+(int)size[0]);checkFooter();
            }
            sort(false);assertTrue(game.getLastResult().orElseThrow().damagePrevented());
            screen.advancePresentation(10);screen.render();assertEquals(1,screen.lookupAll(".bin:incorrect").size());
            game.pause();screen.render();screen.advancePresentation(10);game.resume();screen.render();
            game.update(.5);screen.advancePresentation(.5);screen.render();screen.advancePresentation(.6);screen.render();
            capture("correction-minimum");checkFooter();assertEquals(1,screen.lookupAll(".bin:incorrect").size());
            sort(true);assertEquals(0,screen.lookupAll(".bin:incorrect").size());
            sort(false);game.update(.5);screen.render();screen.advancePresentation(1);screen.render();
            assertEquals(0,screen.lookupAll(".bin:incorrect").size());assertEquals(0,screen.lookupAll(".bin:answer").size());
            game.returnToMenu();screen.render();
            game=new GameEngine(StandardLevels.all(),new TrashCatalog(),new Random(42));
            screen=new GameScreen(game,new AssetManager());var helpScene=new Scene(screen,1040,780);
            helpScene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());stage.setScene(helpScene);
            game.showHelp();screen.render();
            var tabs=(TabPane)screen.lookup("#help-tabs");
            for(int i=0;i<3;i++) {
                tabs.getSelectionModel().select(i);var scroll=(ScrollPane)tabs.getTabs().get(i).getContent();
                for(double width:new double[]{884,1040,1870}) {
                    screen.resize(width,width==1870?1000:780);scroll.setVvalue(1);screen.applyCss();screen.layout();
                    if(i==0)for(var node:screen.lookupAll(".bin-example-name")) {
                        var label=(Label)node;var word=new javafx.scene.text.Text(label.getText().equals("Residual / Non-recyclable")?"Non-recyclable":label.getText());word.setFont(label.getFont());
                        assertTrue(label.getWidth()>=word.getLayoutBounds().getWidth(),"Demo must not split bin names inside words: "+label.getText());
                    }
                    capture("help-bottom-"+i+"-"+(int)width);
                }
            }
        }); } finally {fx(()->stage.close());Platform.exit();}
    }
    private void checkFooter() {
        var footer=screen.lookup(".gameplay-footer");var board=screen.lookup(".board");
        var f=footer.localToScene(footer.getBoundsInLocal());var b=board.localToScene(board.getBoundsInLocal());
        assertEquals(b.getMinX(),f.getMinX(),1);assertEquals(b.getMaxX(),f.getMaxX(),1,"Footer cannot keep a previous canvas width");
        assertTrue(f.getMaxY()<=screen.getHeight());
        for(var node:screen.lookupAll(".gameplay-controls .button")) {
            var bounds=node.localToScene(node.getBoundsInLocal());assertTrue(bounds.getMinX()>=f.getMinX());assertTrue(bounds.getMaxX()<=f.getMaxX());
            var label=(Button)node;assertEquals(label.getText(),((javafx.scene.text.Text)label.lookup(".text")).getText());
            var text=(javafx.scene.text.Text)label.lookup(".text");
            assertTrue(label.getHeight()-label.getInsets().getTop()-label.getInsets().getBottom()>=text.getLayoutBounds().getHeight()-1,"Button has room for full glyph height");
        }
        var label=(Label)screen.lookup(".feedback");assertEquals(label.getText(),((javafx.scene.text.Text)label.lookup(".text")).getText(),"Two-line correction fits");
    }
    private void sort(boolean correct) {
        int target=correct?0:1;while(game.getActiveItem().orElseThrow().column()<target)game.moveRight();while(game.getActiveItem().orElseThrow().column()>target)game.moveLeft();game.hardDrop();screen.render();
    }
    private void capture(String name) {
        screen.applyCss();screen.layout();WritableImage image=screen.snapshot(null,null);
        var png=new java.awt.image.BufferedImage((int)image.getWidth(),(int)image.getHeight(),java.awt.image.BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<png.getHeight();y++)for(int x=0;x<png.getWidth();x++)png.setRGB(x,y,image.getPixelReader().getArgb(x,y));
        try {var path=Path.of("target","polish-gui");Files.createDirectories(path);javax.imageio.ImageIO.write(png,"png",path.resolve(name+".png").toFile());}catch(Exception ex){throw new AssertionError(ex);}
    }
    private void fx(Runnable action) throws Exception {var task=new FutureTask<Void>(action,null);Platform.runLater(task);task.get(45,TimeUnit.SECONDS);}
}
