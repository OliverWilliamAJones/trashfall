package org.binfinite.trashfall.fx;

import javafx.application.Platform;
import javafx.event.Event;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.binfinite.trashfall.engine.GameEngine;
import org.binfinite.trashfall.model.*;
import org.binfinite.trashfall.storage.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named="trashfall.areaGuiTests",matches="true")
class AreaSettingsGuiTest {
    @TempDir Path temp;
    private Stage stage;
    private Scene scene;
    private GameScreen screen;
    private GameEngine game;
    private GameController controller;
    @Test void isolatedSettingsKeyboardGuidanceAndApprovedSprites() throws Exception {
        Platform.startup(()->{});
        var normal=new LaunchConfig(false,temp.resolve("progress.properties"));
        new ProgressRepository(normal.progressFile()).save(new ProgressProfile(5));
        new HighScoreRepository(normal.highScoreFile()).save(List.of(new HighScoreEntry("level-1",42,Instant.EPOCH),new HighScoreEntry("infinite",88,Instant.EPOCH)));
        try {
            fx(()->{stage=new Stage();stage.setTitle("TrashFall area/settings verification");mount(normal);stage.show();stage.requestFocus();});
            fx(()->{
                for(double[] size:new double[][]{{884,661},{1040,780},{1870,1000}}) {
                    screen.resize(size[0],size[1]);capture("home-"+(int)size[0]);
                    var gear=screen.lookup("#settings-gear");assertEquals("Settings",gear.getAccessibleText());
                    assertTrue(gear.localToScene(gear.getBoundsInLocal()).getMaxX()<=screen.getWidth());
                    var title=screen.lookup(".menu-title");assertEquals(screen.getWidth()/2,title.localToScene(title.getBoundsInLocal()).getCenterX(),1);
                    ((Button)gear).fire();capture("settings-"+(int)size[0]);checkPanel();click("Reset Progress");
                    assertEquals("Cancel",((Button)scene.getFocusOwner()).getText());capture("confirmation-"+(int)size[0]);checkPanel();
                    key(KeyCode.ESCAPE);assertNotNull(screen.lookup("#settings-modal"));key(KeyCode.ESCAPE);assertNull(screen.lookup("#settings-modal"));
                }
                screen.resize(884,661);
                byte[] original=read(normal.progressFile()),scores=read(normal.highScoreFile());
                ((Button)screen.lookup("#settings-gear")).fire();click("Clear High Scores");
                assertEquals("Cancel",((Button)scene.getFocusOwner()).getText());key(KeyCode.SPACE);
                assertArrayEquals(original,read(normal.progressFile()));assertArrayEquals(scores,read(normal.highScoreFile()));
                click("Reset Progress");Button confirm=button("Confirm reset");confirm.fire();screen.render();assertTrue(confirm.isDisabled());confirm.fire();
                assertEquals(Set.of(),game.getProfile().completed());assertEquals(42,game.getBest("level-1").orElseThrow());
                assertEquals(new ProgressProfile(0),loadProgress(normal));click("Close");click("Start Game");
                assertTrue(buttonStarting("Level 2 · School").isDisabled());assertTrue(buttonStarting("Infinite Mode").isDisabled());
                assertTrue(buttonStarting("Level 1 · Hospital").getText().contains("Best: 42"));capture("refreshed-locks");
                buttonStarting("Level 1 · Hospital").fire();screen.render();finishStory();
                assertTrue(game.getActiveItem().isEmpty());assertNotNull(screen.lookup("#hospital-understood"));capture("hospital-safety-minimum");checkPanel();
                key(KeyCode.ESCAPE);assertNull(screen.lookup("#hospital-understood"));assertTrue(game.getActiveItem().isEmpty());
                buttonStarting("Level 1 · Hospital").fire();screen.render();finishStory();
                ((Button)screen.lookup("#hospital-understood")).requestFocus();key(KeyCode.SPACE);
                assertEquals(GameState.RUNNING,game.getState());assertEquals(0,game.getScore());assertEquals(3,game.getHp());
                assertEquals(0,game.getActiveItem().orElseThrow().y(),"Activation Space cannot also drop the first item");
                game.returnToMenu();screen.render();var keptProfile=game.getProfile();((Button)screen.lookup("#settings-gear")).fire();click("Clear High Scores");click("Confirm clear");
                assertTrue(game.getHighScores().isEmpty());assertEquals(keptProfile,game.getProfile());click("Close");click("Start Game");
                assertTrue(buttonStarting("Level 1 · Hospital").getText().contains("Best: —"));capture("refreshed-best");
                game.returnToMenu();screen.render();checkSprites();
            });
            var dev=new LaunchConfig(true,normal.normalProgressFile());new ProgressRepository(dev.progressFile()).save(new ProgressProfile(2));
            byte[] normalBytes=Files.readAllBytes(normal.progressFile());
            fx(()->{
                mount(dev);((Button)screen.lookup("#settings-gear")).fire();
                assertTrue(screen.lookupAll(".label").stream().anyMatch(n->((Label)n).getText().contains("Developer profile")));
                click("Reset Progress");click("Confirm reset");assertTrue(game.isDeveloperMode());assertTrue(game.canSelectLevel(5));assertTrue(game.getProfile().completed().isEmpty());
                assertArrayEquals(normalBytes,read(normal.progressFile()));click("Close");click("Start Game");buttonStarting("Infinite Mode").fire();screen.render();
                assertNotNull(screen.lookup("#hospital-understood"));assertTrue(game.getActiveItem().isEmpty());key(KeyCode.ESCAPE);
            });
            var failure=new LaunchConfig(false,temp.resolve("failure/progress.properties"));new ProgressRepository(failure.progressFile()).save(new ProgressProfile(5));
            fx(()->mount(failure));Files.move(failure.progressFile(),temp.resolve("failure-backup"));Files.createDirectory(failure.progressFile());Files.writeString(failure.progressFile().resolve("sentinel"),"keep");
            fx(()->{
                ((Button)screen.lookup("#settings-gear")).fire();click("Reset Progress");click("Confirm reset");
                assertEquals(new ProgressProfile(5),game.getProfile());
                assertTrue(screen.lookupAll(".label").stream().anyMatch(n->((Label)n).getText().contains("Could not save")));capture("write-failure");
            });
        } finally {fx(()->{if(controller!=null)controller.stop();if(stage!=null)stage.close();});Platform.exit();}
    }
    private void mount(LaunchConfig config) {
        if(controller!=null)controller.stop();game=new GameEngine(config);screen=new GameScreen(game,new AssetManager());scene=new Scene(screen,1040,780);
        scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());stage.setScene(scene);controller=new GameController(game,screen,scene,stage);screen.render();
    }
    private void checkSprites() {
        var ids=List.of("used-syringe","contaminated-glove","worksheet","broken-crayons","paper-bag","foam-box","fishing-line","broken-flip-flop","street-mask","cold-cigarette-butt");
        var assets=new AssetManager();var item=new FallingItemView(assets);var clock=new EffectPresentation();
        clock.observe(1,GameState.RUNNING,List.of(new ActiveEffect(PowerUpType.SHIELD,0),new ActiveEffect(PowerUpType.SLOW_MOTION,8),new ActiveEffect(PowerUpType.DOUBLE_POINTS,10)),null,null);
        var effects=new PlayfieldEffects(assets,clock);var pane=new Pane(effects,item);pane.setStyle("-fx-background-color: #102430;");pane.resize(542,240);
        var fixtureScene=new Scene(pane,542,240);fixtureScene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());pane.applyCss();pane.layout();
        effects.setTranslateY(40);item.setTranslateY(40);
        var catalog=new org.binfinite.trashfall.engine.TrashCatalog();
        for(String id:ids) {
            var image=assets.image("/assets/trash/"+id+".png").orElseThrow();assertEquals(112,image.getWidth());assertEquals(112,image.getHeight());assertEquals(0,image.getPixelReader().getArgb(0,0)>>>24);
            assertFalse(assets.sprite("/assets/trash/"+id+".png",112,112).orElseThrow().isSmooth());
            for(int lane=0;lane<4;lane++) {
                var trash=catalog.create(id,lane,6);item.show(new ItemView(id,trash.getName(),lane,0),542,200);effects.draw(542,200,item.objectBounds(),item.nameBounds());
                assertTrue(effects.shieldBounds().contains(item.objectBounds()));
                var label=(Label)item.lookup(".floating-item-name");assertEquals(trash.getName(),label.getAccessibleText());label.layout();
                assertEquals(label.getText(),((javafx.scene.text.Text)label.lookup(".text")).getText());
                var title=effects.lookup("#effect-title").getBoundsInParent();assertFalse(title.intersects(item.objectBounds()));assertFalse(title.intersects(item.nameBounds()));assertFalse(title.intersects(effects.shieldBounds()));
                if(lane==1)save("item-"+id,pane);
            }
        }
    }
    private void key(KeyCode key) {
        Event.fireEvent(scene.getFocusOwner()==null?scene:scene.getFocusOwner(),new KeyEvent(KeyEvent.KEY_PRESSED,"","",key,false,false,false,false));
        Event.fireEvent(scene.getFocusOwner()==null?scene:scene.getFocusOwner(),new KeyEvent(KeyEvent.KEY_RELEASED,"","",key,false,false,false,false));screen.render();
    }
    private Button button(String text) {
        screen.applyCss();screen.layout();return screen.lookupAll(".button").stream().filter(n->n instanceof Button b && !b.isDisabled() && b.getText().equals(text)).map(n->(Button)n).findFirst().orElseThrow(()->new AssertionError("Missing "+text));
    }
    private Button buttonStarting(String prefix) {screen.applyCss();screen.layout();return screen.lookupAll(".button").stream().filter(n->n instanceof Button b && b.getText().startsWith(prefix)).map(n->(Button)n).findFirst().orElseThrow();}
    private void click(String text) {button(text).fire();screen.render();finishStory();}
    private byte[] read(Path path) {try{return Files.readAllBytes(path);}catch(Exception e){throw new AssertionError(e);}}
    private ProgressProfile loadProgress(LaunchConfig config) {try{return new ProgressRepository(config.progressFile()).load();}catch(Exception e){throw new AssertionError(e);}}
    private void checkPanel() {var p=screen.lookup(".overlay-panel");var b=p.localToScene(p.getBoundsInLocal());assertTrue(b.getMinY()>=0 && b.getMaxY()<=screen.getHeight());assertTrue(b.getMinX()>=0 && b.getMaxX()<=screen.getWidth());}
    private void capture(String name) {screen.applyCss();screen.layout();save(name,screen);}
    private void save(String name,Node node) {
        var image=node.snapshot(null,null);var png=new java.awt.image.BufferedImage((int)image.getWidth(),(int)image.getHeight(),java.awt.image.BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<png.getHeight();y++)for(int x=0;x<png.getWidth();x++)png.setRGB(x,y,image.getPixelReader().getArgb(x,y));
        try{var folder=Path.of("target","area-settings-gui");Files.createDirectories(folder);javax.imageio.ImageIO.write(png,"png",folder.resolve(name+".png").toFile());}catch(Exception e){throw new AssertionError(e);}
    }
    private void fx(Runnable action) throws Exception {var task=new FutureTask<Void>(action,null);Platform.runLater(task);task.get(45,TimeUnit.SECONDS);}
    private void finishStory(){if(screen.isStoryActive()){assertTrue(game.getActiveItem().isEmpty());screen.storySkip();screen.advancePresentation(4.6);screen.render();}}

}
