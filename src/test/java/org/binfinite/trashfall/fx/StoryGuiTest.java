package org.binfinite.trashfall.fx;

import javafx.application.Platform;
import javafx.scene.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.stage.Stage;
import org.binfinite.trashfall.engine.*;
import org.binfinite.trashfall.model.*;
import org.binfinite.trashfall.storage.*;
import org.binfinite.trashfall.audio.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named="trashfall.storyGuiTests",matches="true")
class StoryGuiTest {
    @TempDir Path temp;
    private Stage stage;private Scene scene;private GameScreen screen;private GameEngine game;private GameController controller;
    private final AssetManager assets=new AssetManager();
    @Test void storyInputRecapTutorialsCameosEndingAndScenery()throws Exception {
        Platform.startup(()->{});var work=new FutureTask<Void>(()->{
            var config=new LaunchConfig(true,temp.resolve("progress.properties"));game=new GameEngine(config);
            class Trigger extends Random{public int nextInt(int bound){return 0;}public double nextDouble(){return 0;}}
            game.configureChallengeRandoms(new Trigger(),new Trigger(),new Random(2),new Random(3));
            screen=new GameScreen(game,assets);scene=new Scene(screen,1040,780);scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());stage=new Stage();stage.setScene(scene);controller=new GameController(game,screen,scene,stage);stage.show();stage.requestFocus();screen.render();
            try{
                click("Story Recap");assertTrue(labels().stream().anyMatch(s->s.startsWith("Start a game")));assertTrue(screen.lookupAll(".recap-card").isEmpty());assertFalse(labels().contains("The final curtain"));assertTrue(game.getProfile().story().encountered().isEmpty());click("Back");
                click("Start Game");assertTrue(screen.isStoryActive());assertTrue(game.getActiveItem().isEmpty());assertEquals(Set.of("intro-1"),game.getProfile().story().encountered());
                for(int width:new int[]{884,1040,1870}){screen.resize(width,width==1870?1000:width==884?661:780);layout();capture("intro-"+width);var next=screen.lookup("#story-previous");assertTrue(next.localToScene(next.getBoundsInLocal()).getMaxY()<=screen.getHeight());}
                // First press reveals; held repeats must not advance even after debounce time.
                press(KeyCode.SPACE,false);screen.advancePresentation(.3);press(KeyCode.SPACE,false);assertEquals(1,screen.storySnapshot().orElseThrow().line());release(KeyCode.SPACE);press(KeyCode.SPACE,true);assertEquals(2,screen.storySnapshot().orElseThrow().line());
                screen.advancePresentation(.8);screen.storyNext();for(int width:new int[]{884,1040,1870}){screen.resize(width,width==1870?1000:width==884?661:780);layout();capture("story-readable-"+width);}
                screen.resize(884,661);((Label)screen.lookup(".story-words")).setStyle("-fx-font-size: 39px;");layout();capture("story-150-percent-text");assertTrue(screen.lookup("#story-previous").localToScene(screen.lookup("#story-previous").getBoundsInLocal()).getMaxY()<=screen.getHeight());((Label)screen.lookup(".story-words")).setStyle("");screen.resize(1870,1000);
                click("Skip Scene");assertEquals(GameState.LEVEL_SELECTION,game.getState());assertEquals(Set.of("intro-1","intro-2"),game.getProfile().story().encountered());
                choose(3);assertEquals("mall",screen.storySnapshot().orElseThrow().scene());click("Skip Scene");assertFalse(game.getProfile().mutationTutorialSeen());assertTrue(game.getActiveItem().isEmpty());capture("tutorial-after-story");screen.closeMenuModal();
                choose(3);click("Skip Scene");click("Start level");assertTrue(game.getProfile().mutationTutorialSeen());assertEquals(GameState.RUNNING,game.getState());assertEquals(0,game.getProgress());
                game.returnToMenu();screen.render();click("Story Recap");assertTrue(labels().stream().anyMatch(s->s.endsWith(" lines")));assertFalse(labels().contains("The final curtain"));capture("recap");click("Replay");assertEquals(2,screen.storySnapshot().orElseThrow().count());click("Skip Scene");assertEquals(0,game.getScore());assertTrue(game.getProfile().completed().isEmpty());click("Back");
                game.showLevelSelection();screen.render();choose(5);click("Skip Scene");assertEquals(GameState.RUNNING,game.getState());
                for(int i=0;i<5;i++)sort();
                while(game.getState()==GameState.CHALLENGE){var a=game.getChallengeSnapshot().orElseThrow().animation().orElseThrow();game.update(a.seconds()*.5);screen.render();layout();capture("cameo-"+a.type()+"-"+a.restoring());for(int width:new int[]{884,1040}){screen.resize(width,width==884?661:780);layout();verifyActor(a);capture("cameo-"+a.type()+"-"+width);}screen.resize(1870,1000);layout();var frozen=game.getChallengeSnapshot();game.pause();game.update(100);screen.render();assertEquals(frozen,game.getChallengeSnapshot());game.resume();game.update(100);screen.render();}
                for(int i=5;i<50;i++){sort();while(game.getState()==GameState.CHALLENGE){var a=game.getChallengeSnapshot().orElseThrow().animation().orElseThrow();game.update(a.seconds()*.5);screen.render();layout();if(a.restoring())capture("restore-"+a.type());game.update(100);screen.render();}}
                assertEquals(GameState.LEVEL_COMPLETE,game.getState());assertTrue(game.getProfile().story().pendingEnding());int records=game.getHighScores().size();click("Skip");assertEquals("ending",screen.storySnapshot().orElseThrow().scene());capture("ending");click("Skip Scene");
                for(double seconds:new double[]{.2,.55,.25,.25,.42,.44,.32,.10,.36,.42,.42,.32,.20,.15}){screen.advancePresentation(seconds);screen.render();layout();if(screen.isStoryActive()){
                    capture("finale-"+screen.storySnapshot().orElseThrow().finale().phase()+"-"+screen.storySnapshot().orElseThrow().finale().frame());
                    if(screen.storySnapshot().orElseThrow().finale().frame().equals("defeat-compress")){
                        var frozen=screen.storySnapshot();for(int width:new int[]{884,1040}){screen.resize(width,width==884?661:780);layout();assertEquals(frozen,screen.storySnapshot());capture("finale-isolated-"+width);}screen.resize(1870,1000);layout();
                    }
                }}
                screen.advancePresentation(1);screen.render();assertFalse(screen.isStoryActive());assertFalse(game.getProfile().story().pendingEnding());assertEquals(records,game.getHighScores().size());assertTrue(labels().stream().anyMatch(s->s.contains("City Streets cleared")));capture("learning-after-ending");
                for(String theme:List.of("hospital","school","mall","beach","city"))for(int clean:new int[]{0,1,4}){
                    var canvas=new Canvas(1040,585);SceneScenery.paint(canvas.getGraphicsContext2D(),1040,585,theme,assets,clean);screen.setCenter(new javafx.scene.layout.StackPane(canvas));layout();capture("ground-"+theme+"-"+clean);
                    assertEquals(10,SlimeLayout.world(theme).size());assertEquals(0,Corruption.visibility(4,3));
                }
                return null;
            }finally{controller.stop();stage.close();}
        });Platform.runLater(work);try{work.get(90,TimeUnit.SECONDS);}finally{Platform.exit();}
    }
    private void verifyActor(ChallengeSnapshot.Animation animation){
        var board=screen.lookup(".board");var overlay=screen.lookup("#showman-overlay");
        var bb=overlay.sceneToLocal(board.localToScene(board.getLayoutBounds()));
        assertTrue(bb.getWidth()>=500);var ob=overlay.getLayoutBounds();
        var rect=new javafx.geometry.Rectangle2D(bb.getMinX(),bb.getMinY(),bb.getWidth(),bb.getHeight());
        var box=ShowmanCameo.placement(rect,ob.getWidth(),ob.getHeight(),animation.type(),10+.4*Math.max(0,bb.getHeight()-336));
        var im=assets.image(ShowmanFrames.path(ShowmanFrames.challenge(animation.type(),animation.restoring(),animation.fraction()))).orElseThrow();
        for(int y=0;y<160;y++)for(int x=0;x<160;x++)if((im.getPixelReader().getArgb(x,y)>>>24)!=0){
            double px=box.getMinX()+(animation.type()==ChallengeType.MUTATION?159-x:x)*box.getWidth()/160,py=box.getMinY()+y*box.getHeight()/160;
            assertTrue(px>=0 && py>=0 && px<ob.getWidth() && py<ob.getHeight(),"Actual opaque actor pixel inside overlay");
            if(animation.type()==ChallengeType.MUTATION)assertTrue(px<bb.getMinX(),"Mutation is wholly outside falling area");
        }
        assertTrue(overlay.isMouseTransparent());assertTrue(overlay.getClip()==null);
    }
    private Set<String> labels(){var values=new HashSet<String>();for(var n:screen.lookupAll(".label"))values.add(((Label)n).getText());return values;}
    private void press(KeyCode code,boolean release){scene.getRoot().fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED,"","",code,false,false,false,false));screen.render();if(release)release(code);}
    private void release(KeyCode code){scene.getRoot().fireEvent(new KeyEvent(KeyEvent.KEY_RELEASED,"","",code,false,false,false,false));}
    private void click(String value){layout();var b=screen.lookupAll(".button").stream().filter(n->n instanceof Button x && x.getText().equals(value)).map(n->(Button)n).findFirst().orElseThrow(()->new AssertionError("Missing "+value));b.fire();screen.render();layout();}
    private void choose(int number){layout();screen.lookupAll(".environment-card").stream().filter(n->n.getAccessibleText().startsWith("Level "+number+" ·")).map(n->(Button)n).findFirst().orElseThrow().fire();screen.render();layout();}
    private void sort(){var item=game.getActiveItem().orElseThrow();var category=new TrashCatalog().create(item.id(),0,6).getCorrectBinType();int lane=game.getBins().stream().filter(b->b.type()==category).findFirst().orElseThrow().column();while(game.getActiveItem().orElseThrow().column()<lane)game.moveRight();while(game.getActiveItem().orElseThrow().column()>lane)game.moveLeft();game.hardDrop();screen.render();}
    private void layout(){screen.applyCss();screen.layout();}
    private void capture(String name)throws Exception{var image=screen.snapshot(null,null);assertEquals(screen.getWidth(),image.getWidth(),"No ancestor overflow in capture");assertEquals(screen.getHeight(),image.getHeight(),"No vertical overflow in capture");var out=new java.awt.image.BufferedImage((int)image.getWidth(),(int)image.getHeight(),java.awt.image.BufferedImage.TYPE_INT_ARGB);for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++)out.setRGB(x,y,image.getPixelReader().getArgb(x,y));var dir=Path.of("target/story-captures");Files.createDirectories(dir);javax.imageio.ImageIO.write(out,"png",dir.resolve(name+".png").toFile());}
}
