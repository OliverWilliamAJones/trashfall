package org.binfinite.trashfall.fx;

import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.*;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import org.binfinite.trashfall.engine.*;
import org.binfinite.trashfall.model.*;
import org.binfinite.trashfall.audio.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named="trashfall.confettiGuiTests",matches="true")
class CorrectSortGuiTest {
    private Stage stage;private GameScreen screen;private GameEngine game;
    private final TrashCatalog catalog=new TrashCatalog();
    static class First extends Random{public int nextInt(int b){return 0;}public double nextDouble(){return 0;}}
    private CorrectSortEffects effects(){return (CorrectSortEffects)screen.lookup("#correct-sort-effects");}
    @Test void actualBinsLandingLifecycleShuffleAndTerminalTail() throws Exception {
        Platform.startup(()->{});var work=new FutureTask<Void>(()->{
            stage=new Stage();
            try{
                String[] ids={"banana-peel","plastic-bottle","snack-wrapper","battery"};
                for(int type=0;type<4;type++){
                    var standard=StandardLevels.all().getFirst();var level=new LevelConfig(1,standard.setting(),standard.themeId(),99,6,50,List.of(ids[type]),standard.facts());
                    game=new GameEngine(List.of(level),catalog,new Random(1));game.startCampaign();show();
                    var bin=(Label)screen.lookup(".bin-"+type);var labelBounds=bin.getLayoutBounds();var graphic=(javafx.scene.layout.StackPane)bin.getGraphic();var art=(ImageView)graphic.getChildren().getFirst();
                    sort(true,type==0);screen.advancePresentation(.08);screen.render();layout();
                    assertEquals(1,effects().clock.bursts().size());assertEquals(WasteType.values()[type],effects().clock.bursts().getFirst().category());
                    assertTrue(art.getBoundsInParent().getHeight()<art.getLayoutBounds().getHeight());assertEquals(labelBounds,bin.getLayoutBounds(),"Only sprite, not panel/label, squashes");
                    assertTrue(effects().isMouseTransparent());assertFalse(effects().isManaged());
                    checkAnchor(type,art);save("bin-"+type+"-normal");screen.advancePresentation(.12);screen.render();layout();save("fan-"+type);
                    for(int n=0;n<10;n++)screen.render();assertEquals(1,effects().clock.bursts().size());
                    var frozen=effects().clock.bursts();game.pause();screen.render();layout();assertUncovered(screen.lookup(".overlay-panel"));save("pause-panel-protected");screen.advancePresentation(100);assertEquals(frozen,effects().clock.bursts());game.resume();screen.render();
                    for(int w:new int[]{884,1870}){screen.resize(w,w==884?661:1000);layout();checkAnchor(type,art);save("bin-"+type+"-"+w);}
                    screen.advancePresentation(.28);screen.render();assertTrue(effects().clock.bursts().isEmpty());
                    sort(false,false);assertTrue(effects().clock.bursts().isEmpty());game.returnToMenu();screen.render();assertTrue(effects().clock.bursts().isEmpty());
                }
                // Infinite: current physical mapping, transformed identity, all effects and short challenge tails.
                game=new GameEngine(StandardLevels.all(),catalog,new Random(1),new Random(){public int nextInt(int b){return b-1;}},new Random(3),InfiniteConfig.standard(),new ProgressProfile(5));
                game.configureChallengeRandoms(new First(),new First(),new Random(4),new Random(5));game.startInfinite();show();
                boolean shuffle=false,mutation=false,doublePoints=false;
                for(int n=0;n<40;n++){
                    if(game.getState()==GameState.CHALLENGE){var before=effects().clock.bursts();game.update(.05);screen.advancePresentation(.05);screen.render();if(!before.isEmpty())assertTrue(effects().clock.bursts().getFirst().age()>before.getFirst().age());}
                    while(game.getState()==GameState.CHALLENGE){game.update(100);screen.render();}
                    var challenges=game.getChallengeSnapshot().orElseThrow();shuffle|=challenges.active(ChallengeType.SHUFFLE);
                    if(challenges.active(ChallengeType.MUTATION) && !mutation){double base=game.getInfiniteSnapshot().orElseThrow().fallSeconds();game.update(base*.4+.01);screen.render();assertTrue(game.getActiveItem().orElseThrow().transformed());mutation=true;}
                    var item=game.getActiveItem().orElseThrow();var correct=catalog.create(item.id(),0,6).getCorrectBinType();sort(true,false);
                    assertEquals(correct,effects().clock.bursts().getLast().category());assertTrue(effects().clock.bursts().size()<=4);
                    var label=(Label)screen.lookup(".bin-"+correct.ordinal());var image=(ImageView)((javafx.scene.layout.StackPane)label.getGraphic()).getChildren().getFirst();checkAnchor(correct.ordinal(),image);
                    doublePoints|=game.getLastResult().orElseThrow().awardedPoints()==2;assertEquals(n+1,game.getProgress());
                    screen.advancePresentation(.08);screen.render();layout();if(n==9||n==20||n==35)save("overlap-"+n);
                }
                assertTrue(shuffle);assertTrue(mutation);assertTrue(doublePoints);
                // Shield blocks damage, never emits an extra burst.
                while(game.getState()==GameState.CHALLENGE){game.update(100);screen.render();}
                assertTrue(game.getActiveEffects().stream().anyMatch(e->e.type()==PowerUpType.SHIELD));int count=effects().clock.bursts().size();sort(false,false);assertTrue(game.getLastResult().orElseThrow().damagePrevented());assertEquals(count,effects().clock.bursts().size());
                game.update(.5);while(game.getState()!=GameState.GAME_OVER){sort(false,false);game.update(.5);screen.render();}game.retry();screen.render();assertTrue(effects().clock.bursts().isEmpty());
                game.returnToMenu();screen.render();assertTrue(effects().clock.bursts().isEmpty());game.startInfinite();screen.render();assertTrue(effects().clock.bursts().isEmpty());
                // Terminal clear uses existing celebration, with the success tail above its frozen board.
                var old=StandardLevels.all().getFirst();game=new GameEngine(List.of(new LevelConfig(1,old.setting(),old.themeId(),1,6,50,List.of("plastic-bottle"),old.facts())),catalog,new Random(2));game.startCampaign();show();sort(true,false);
                assertEquals(GameState.LEVEL_COMPLETE,game.getState());assertEquals(1,game.getScore());assertEquals(1,effects().clock.bursts().size());screen.advancePresentation(.08);screen.render();layout();save("terminal-tail");
                screen.advancePresentation(.4);screen.render();assertTrue(effects().clock.bursts().isEmpty());game.viewCleanup();screen.render();game.closeCleanup();screen.render();assertTrue(effects().clock.bursts().isEmpty());
                screen.disposeEffects();assertTrue(effects().clock.bursts().isEmpty());return null;
            }finally{stage.close();}
        });Platform.runLater(work);try{work.get(90,TimeUnit.SECONDS);}finally{Platform.exit();}
    }
    private void show(){screen=new GameScreen(game,new AssetManager());var scene=new Scene(screen,1040,780);scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());stage.setScene(scene);stage.show();screen.render();layout();}
    private void layout(){screen.applyCss();screen.layout();screen.applyCss();screen.layout();}
    private void checkAnchor(int type,ImageView art){layout();var bounds=screen.sceneToLocal(art.localToScene(art.getBoundsInLocal()));var a=effects().anchors().get(WasteType.values()[type]);assertEquals(bounds.getMinX(),a.getMinX()*screen.getWidth(),1);assertEquals(bounds.getWidth(),a.getWidth()*screen.getWidth(),1);assertEquals(bounds.getMinY()+bounds.getHeight()*.08,a.getMinY()*screen.getHeight(),1);}
    private void sort(boolean correct,boolean natural){var item=game.getActiveItem().orElseThrow();var type=catalog.create(item.id(),0,6).getCorrectBinType();int lane=game.getBins().stream().filter(b->b.type()==type).findFirst().orElseThrow().column();if(!correct)lane=(lane+1)%4;while(game.getActiveItem().orElseThrow().column()<lane)game.moveRight();while(game.getActiveItem().orElseThrow().column()>lane)game.moveLeft();if(natural)game.update(6);else game.hardDrop();screen.render();layout();}
    private void assertUncovered(Node node){
        assertNotNull(node);var area=screen.sceneToLocal(node.localToScene(node.getLayoutBounds()));var params=new SnapshotParameters();params.setFill(javafx.scene.paint.Color.TRANSPARENT);var image=effects().snapshot(params,null);
        for(int y=Math.max(0,(int)area.getMinY());y<Math.min(image.getHeight(),area.getMaxY());y++)for(int x=Math.max(0,(int)area.getMinX());x<Math.min(image.getWidth(),area.getMaxX());x++)assertEquals(0,image.getPixelReader().getArgb(x,y)>>>24,"No confetti above Pause panel/controls");
    }
    private void save(String name)throws Exception{
        var label=screen.lookup(".floating-item-name");
        if(label!=null && label.getScene()!=null){
            var area=screen.sceneToLocal(label.localToScene(label.getBoundsInLocal()));var params=new SnapshotParameters();params.setFill(javafx.scene.paint.Color.TRANSPARENT);var image=effects().snapshot(params,null);
            for(int y=Math.max(0,(int)area.getMinY());y<Math.min(image.getHeight(),area.getMaxY());y++)for(int x=Math.max(0,(int)area.getMinX());x<Math.min(image.getWidth(),area.getMaxX());x++)assertEquals(0,image.getPixelReader().getArgb(x,y)>>>24,"Confetti never covers current item name");
        }
var im=screen.snapshot(null,null);var png=new java.awt.image.BufferedImage((int)im.getWidth(),(int)im.getHeight(),java.awt.image.BufferedImage.TYPE_INT_ARGB);for(int y=0;y<png.getHeight();y++)for(int x=0;x<png.getWidth();x++)png.setRGB(x,y,im.getPixelReader().getArgb(x,y));var dir=Path.of("target/confetti-captures");Files.createDirectories(dir);javax.imageio.ImageIO.write(png,"png",dir.resolve(name+".png").toFile());}
}
