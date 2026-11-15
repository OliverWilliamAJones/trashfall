package org.binfinite.trashfall.fx;

import javafx.application.Platform;
import javafx.scene.*;
import javafx.scene.control.Label;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.binfinite.trashfall.engine.*;
import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

/** One focused real-window run, in-memory engines and simulated time; no campaigns or real saves. */
@EnabledIfSystemProperty(named="trashfall.effectVisualTests",matches="true")
class EffectVisualGuiTest {
    private Stage stage,other;
    private GameScreen screen;
    private GameEngine game;
    private GameController controller;
    private final TrashCatalog catalog=new TrashCatalog();
    @Test void effectsRespectRenderedBoundsTimeAndAuthoritativeState() throws Exception {
        Platform.startup(()->{});
        try {
            fx(()->{
                stage=new Stage();stage.setTitle("TrashFall effect verification");
                checkArtwork();
                for(int reward=0;reward<3;reward++) {
                    fixture(reward,false);sort(true);screen.advancePresentation(.2);screen.render();
                    assertEquals(1,game.getActiveEffects().size());capture("individual-"+PowerUpType.values()[reward].name().toLowerCase());
                    checkBounds();
                    if(reward==2)checkGoldWeight();
                }
                fixture(0,false);capture("inactive-layout");var fixedGeometry=geometry();
                sort(true);assertEquals(fixedGeometry,geometry(),"Activation cannot move the board, bins, HUD or footer");
                sort(true);sort(true);assertEquals(fixedGeometry,geometry(),"Overlap cannot move layout");screen.advancePresentation(.6);screen.render();
                assertEquals(3,game.getActiveEffects().size());
                for(double[] size:new double[][]{{1870,1000},{1040,780},{884,661}}) {
                    stage.setMaximized(size[0]>1800);if(size[0]<1800){stage.setWidth(size[0]+16);stage.setHeight(size[1]+39);}
                    screen.resize(size[0],size[1]);capture("combined-"+(int)size[0]);checkBounds();
                }
                var board=(Pane)screen.lookup(".board");var item=(FallingItemView)screen.lookup(".falling-item-view");
                var effects=(PlayfieldEffects)screen.lookup(".powerup-effects");
                assertTrue(board.getChildren().indexOf(effects)<board.getChildren().indexOf(item),"Snow/shield stay behind sprite and name");
                assertEquals(20,PlayfieldEffects.particleCount(board.getWidth()));
                var before=game.getActiveItem();double remaining=game.getActiveEffects().getFirst().remainingSeconds();
                game.pause();screen.render();screen.applyCss();screen.layout();
                double frozenTime=effects.animationSeconds();
                screen.advancePresentation(20);game.update(20);screen.render();
                // Geometry may settle/resize while paused; animation time must remain frozen.
                assertEquals(frozenTime,effects.animationSeconds(),"Pause freezes snow and shield animation time");
                assertEquals(before,game.getActiveItem());assertEquals(remaining,game.getActiveEffects().getFirst().remainingSeconds());capture("paused-minimum");
                game.resume();screen.render();
                checkShieldFits();
                screen.render();sort(false);assertTrue(game.getLastResult().orElseThrow().damagePrevented());
                assertEquals(3,game.getHp());assertEquals(0,game.getCombo());assertEquals(1,game.getMistakes().size());
                assertFalse(game.getActiveEffects().stream().anyMatch(e->e.type()==PowerUpType.SHIELD));
                assertTrue(screen.lookup("#shield-blocked").isVisible());capture("shield-blocked");
                game.update(.5);screen.advancePresentation(.5);screen.render();
                assertTrue(screen.lookup("#shield-blocked").isVisible(),"Mistake transition freezes the short visual");
                screen.advancePresentation(.55);screen.render();assertFalse(screen.lookup("#shield-blocked").isVisible());
                sort(false);assertFalse(game.getLastResult().orElseThrow().damagePrevented());assertFalse(screen.lookup("#shield-blocked").isVisible());
                game.update(.5);screen.render();sort(false);sort(false);assertEquals(GameState.GAME_OVER,game.getState());
                assertEffectsEmpty();game.retry();screen.render();assertEffectsEmpty();capture("retry-clear");
                // Expiration is reflected immediately, without a separate visual duration timer.
                fixture(0,false);capture("before-expiry-layout");var expiryGeometry=geometry();sort(true);sort(true);sort(true);game.update(8);screen.render();
                assertEquals(expiryGeometry,geometry(),"Slow expiry must not move layout");
                assertFalse(((Label)screen.lookup("#effect-plaque")).getText().contains("SLOW"));
                game.update(2);screen.render();assertFalse(screen.lookup("#effect-plaque").isVisible());assertEquals(expiryGeometry,geometry(),"Title removal must not move layout");
                assertNotNull(((PlayfieldEffects)screen.lookup(".powerup-effects")).shieldBounds());
                game.returnToMenu();screen.render();assertNull(screen.lookup(".powerup-effects"));
                fixture(0,true);for(int i=0;i<36;i++)sort(true);screen.advancePresentation(.3);screen.render();
                assertEquals(GameMode.INFINITE,game.getMode());assertEquals(3,game.getActiveEffects().size());checkBounds();capture("infinite-combined");
                game.returnToLevelSelection();screen.render();assertNull(screen.lookup(".powerup-effects"));
                fixture(0,false);sort(true);sort(true);sort(true);
                controller=new GameController(game,screen,stage.getScene(),stage);
                other=new Stage();other.setTitle("TrashFall focus verification");other.setScene(new Scene(new StackPane(),150,100));other.show();other.requestFocus();
            });
            fx(()->{
                assertEquals(GameState.PAUSED,game.getState());var before=game.getActiveItem();
                game.update(20);screen.advancePresentation(20);assertEquals(before,game.getActiveItem());
                other.close();stage.requestFocus();
            });
            fx(()->{assertEquals(GameState.PAUSED,game.getState(),"Focus regain never resumes play");capture("focus-paused");});
        } finally {fx(()->{if(controller!=null)controller.stop();if(other!=null)other.close();if(stage!=null)stage.close();});Platform.exit();}
    }
    private void fixture(int chosen,boolean infinite) {
        if(controller!=null){controller.stop();controller=null;}
        var levels=infinite?StandardLevels.all():List.of(new LevelConfig(1,"School","school",100,100,1,List.of("plastic-bottle","cardboard-box"),StandardLevels.all().getFirst().facts()));
        game=new GameEngine(levels,catalog,new Random(42),new Random(){@Override public int nextInt(int bound){return Math.min(chosen,bound-1);}},new Random(5),InfiniteConfig.standard(),new ProgressProfile(5));
        screen=new GameScreen(game,new AssetManager());var scene=new Scene(screen,1040,780);scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());
        stage.setScene(scene);stage.setWidth(1056);stage.setHeight(819);stage.show();stage.requestFocus();
        if(infinite)game.startInfinite();else game.startCampaign();screen.render();screen.applyCss();screen.layout();
    }
    private void sort(boolean correct) {
        if(game.getState()==GameState.FEEDBACK){game.update(.5);screen.render();}
        var item=game.getActiveItem().orElseThrow();int target=game.getBins().stream().filter(bin->bin.type()==catalog.create(item.id(),0,6).getCorrectBinType()).findFirst().orElseThrow().column();if(!correct)target=(target+1)%4;
        while(game.getActiveItem().orElseThrow().column()<target)game.moveRight();while(game.getActiveItem().orElseThrow().column()>target)game.moveLeft();game.hardDrop();while(game.getState()==GameState.CHALLENGE)game.update(100);screen.render();
    }
    private void assertEffectsEmpty() {
        assertFalse(screen.lookup("#effect-plaque").isVisible());assertFalse(screen.lookup("#shield-blocked").isVisible());
        assertNull(((PlayfieldEffects)screen.lookup(".powerup-effects")).shieldBounds());
    }
    private void checkBounds() {
        screen.applyCss();screen.layout();var board=screen.lookup(".board");var layer=(PlayfieldEffects)screen.lookup(".powerup-effects");
        assertTrue(layer.isMouseTransparent());assertFalse(layer.isManaged());
        assertEquals(((Region)board).getHeight()-214,layer.getHeight(),.01);
        var falling=(Pane)layer.lookup("#effect-falling-layer");var b=falling.localToScene(falling.getLayoutBounds());
        for(var bin:screen.lookupAll(".bin"))assertTrue(b.getMaxY()<=bin.localToScene(bin.getBoundsInLocal()).getMinY()+.1,"Effects end above bins");
        var clip=(javafx.scene.shape.Rectangle)falling.getClip();assertEquals(layer.getHeight(),clip.getHeight());assertEquals(layer.getWidth(),clip.getWidth());
        assertNull(layer.getClip(),"The raised title has a separate unclipped gutter");
        var title=layer.lookup("#effect-title");
        if(title.isVisible())assertTrue(title.localToScene(title.getBoundsInLocal()).getMinY()>=0,"Permanent gutter keeps the title on screen");
        assertNoTextOverlap(layer,(FallingItemView)screen.lookup(".falling-item-view"));
    }
    private void assertNoTextOverlap(PlayfieldEffects layer,FallingItemView item) {
        var title=layer.lookup("#effect-title");if(title.isVisible()) {
            assertEquals(layer.getWidth()/2,title.getBoundsInParent().getCenterX(),.51,"Title centers on falling area, excluding HUD");
            assertTrue(title.getBoundsInParent().getMinY()>=-RaisedEffectTitle.UPWARD_RESERVE,"Maximum rise fits permanent gutter");
            assertTrue(title.getBoundsInParent().getMaxY()<=6,"Only a shallow part overlaps the falling area");
            assertFalse(title.getBoundsInParent().intersects(item.nameBounds()),"Plaque cannot cover the item name");
            assertFalse(title.getBoundsInParent().intersects(item.objectBounds()),"Plaque cannot cover the sprite");
            if(layer.shieldBounds()!=null)assertFalse(title.getBoundsInParent().intersects(layer.shieldBounds()),"Raise the plaque rather than hiding a ready shield");
            var label=(Label)layer.lookup("#effect-plaque");
            label.layout();
            assertEquals(label.getText(),((javafx.scene.text.Text)label.lookup(".text")).getText(),"Single/combined title must not truncate");
            assertFalse(label.getText().contains("\n"),"All supported sizes fit a single line");
        }
    }
    private List<javafx.geometry.Bounds> geometry() {
        screen.applyCss();screen.layout();var result=new ArrayList<javafx.geometry.Bounds>();
        for(String selector:List.of(".board",".gameplay-hud",".gameplay-footer",".gameplay-controls")) {
            var node=screen.lookup(selector);result.add(node.localToScene(node.getLayoutBounds()));
        }
        screen.lookupAll(".bin").stream().sorted(Comparator.comparingDouble(n->n.localToScene(n.getLayoutBounds()).getMinX()))
            .forEach(n->result.add(n.localToScene(n.getLayoutBounds())));return result;
    }
    private void checkGoldWeight() {
        var canvas=screen.lookup("#effect-canvas");var parameters=new SnapshotParameters();parameters.setFill(javafx.scene.paint.Color.TRANSPARENT);
        var image=canvas.snapshot(parameters,null);int y=(int)image.getHeight()/2;
        for(int x=0;x<6;x++)assertNotEquals(0,image.getPixelReader().getArgb(x,y)>>>24,"Gold frame has six inward pixels");
        assertEquals(0,image.getPixelReader().getArgb(6,y)>>>24,"Border must not spread into the lanes");
    }
    private void checkArtwork() {
        var assets=new AssetManager();Image first=assets.image("/assets/effects/shield-0.png").orElseThrow();
        for(int i=0;i<3;i++) {
            Image frame=assets.image("/assets/effects/shield-"+i+".png").orElseThrow();assertEquals(64,frame.getWidth());assertEquals(80,frame.getHeight());
            assertEquals(0,frame.getPixelReader().getArgb(32,30)>>>24,"Shield interior stays transparent");
            for(int y=0;y<80;y++)for(int x=0;x<64;x++) {
                int alpha=frame.getPixelReader().getArgb(x,y)>>>24;assertTrue(alpha==0 || alpha==255,"No halo alpha");
                assertEquals(first.getPixelReader().getArgb(x,y)>>>24,alpha,"All frames share the exact anchor and silhouette");
            }
        }
    }
    private void checkShieldFits() {
        var assets=new AssetManager();var clock=new EffectPresentation();
        clock.observe(1,GameState.RUNNING,List.of(new ActiveEffect(PowerUpType.SHIELD,0),new ActiveEffect(PowerUpType.SLOW_MOTION,8),new ActiveEffect(PowerUpType.DOUBLE_POINTS,10)),null,null);
        var layer=new PlayfieldEffects(assets,clock);var item=new FallingItemView(assets);var pane=new Pane(layer,item);
        pane.setStyle("-fx-background-color: #0c2030;");pane.resize(540,200);
        var scene=new Scene(pane,540,200);scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());pane.applyCss();pane.layout();
        for(String id:List.of("plastic-bottle","cardboard-box","food-scrap"))for(int lane:new int[]{0,1,2,3}) {
            var model=catalog.create(id,lane,6);item.show(new ItemView(id,model.getName(),lane,0),540,200);layer.draw(540,200,item.objectBounds(),item.nameBounds());
            var bounds=layer.shieldBounds();assertNotNull(bounds);assertTrue(bounds.contains(item.objectBounds()));
            assertNoTextOverlap(layer,item);captureLayer("shield-"+id+"-lane-"+lane,pane);
            for(int frame=0;frame<3;frame++) {
                clock.advance(.3,true);layer.draw(540,200,item.objectBounds(),item.nameBounds());assertEquals(bounds,layer.shieldBounds(),"Highlight frames never move the outline");
            }
        }
    }
    private void capture(String name) {screen.applyCss();screen.layout();captureLayer(name,screen);}
    private void captureLayer(String name,Node node) {
        WritableImage image=node.snapshot(null,null);var png=new java.awt.image.BufferedImage((int)image.getWidth(),(int)image.getHeight(),java.awt.image.BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<png.getHeight();y++)for(int x=0;x<png.getWidth();x++)png.setRGB(x,y,image.getPixelReader().getArgb(x,y));
        try{var path=Path.of("target","effect-visuals");Files.createDirectories(path);javax.imageio.ImageIO.write(png,"png",path.resolve(name+".png").toFile());}catch(Exception ex){throw new AssertionError(ex);}
    }
    private void fx(Runnable action) throws Exception {var task=new FutureTask<Void>(action,null);Platform.runLater(task);task.get(45,TimeUnit.SECONDS);}
}
