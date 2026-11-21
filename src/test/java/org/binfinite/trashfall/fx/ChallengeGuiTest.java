package org.binfinite.trashfall.fx;

import javafx.application.Platform;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.binfinite.trashfall.engine.*;
import org.binfinite.trashfall.model.*;
import org.binfinite.trashfall.storage.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named="trashfall.challengeGuiTests",matches="true")
class ChallengeGuiTest {
    @TempDir Path temp;
    private GameEngine game;private GameScreen screen;private Stage stage;private final Set<String> captured=new HashSet<>();
    @Test void tutorialsSixTabsAnimatedMappingOverlapAndReview() throws Exception {
        Platform.startup(()->{});
        var task=new FutureTask<Void>(()->{
            var config=new LaunchConfig(true,temp.resolve("progress.properties"));game=new GameEngine(config);
            class Trigger extends Random {@Override public int nextInt(int bound){return 0;}@Override public double nextDouble(){return 0;}}
            game.configureChallengeRandoms(new Trigger(),new Trigger(),new Random(2),new Random(3));
            screen=new GameScreen(game,new AssetManager());var scene=new Scene(screen,1040,780);scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());stage=new Stage();stage.setScene(scene);stage.show();
            try {
                screen.render();click("How to Play");var tabs=(TabPane)screen.lookup("#help-tabs");assertEquals(List.of("Controls","Sorting","Power-ups","Item Guide","Challenges","Infinite"),tabs.getTabs().stream().map(Tab::getText).toList());
                for(int w:new int[]{884,1040,1870})for(int n=0;n<6;n++){screen.resize(w,w==1870?1000:661);tabs.getSelectionModel().select(n);layout();save("help-"+w+"-"+n);}
                game.returnToMenu();screen.render();click("Start Game");((Button)screen.lookup("#about-mutation")).fire();layout();assertTrue(game.getActiveItem().isEmpty());assertFalse(game.getProfile().mutationTutorialSeen());save("about");screen.closeMenuModal();
                choose(3);assertTrue(game.getActiveItem().isEmpty());screen.closeMenuModal();assertFalse(game.getProfile().mutationTutorialSeen());choose(3);click("Start level");assertTrue(game.getProfile().mutationTutorialSeen());assertEquals(0,game.getActiveItem().orElseThrow().y());
                for(int i=0;i<5;i++)sort(true);assertEquals(GameState.CHALLENGE,game.getState());assertTrue(game.getActiveItem().isEmpty());
                var frozen=game.getChallengeSnapshot();game.pause();screen.render();layout();assertFalse(screen.lookup(".falling-item-view").isVisible());game.update(20);assertEquals(frozen,game.getChallengeSnapshot());game.resume();game.update(.4);screen.render();layout();save("mutation-intro");drain();
                game.returnToMenu();screen.render();click("Start Game");choose(5);assertEquals(GameState.RUNNING,game.getState());
                for(int i=0;i<38;i++){sort(true);drain();}
                for(var bin:game.getBins())assertEquals((bin.column()+1)+" "+bin.type().getLabel(),screen.lookup(".bin-"+bin.type().ordinal()).getAccessibleText());
                assertEquals(3,game.getActiveEffects().size());assertTrue(game.getChallengeSnapshot().orElseThrow().active(ChallengeType.SHUFFLE));assertTrue(game.getChallengeSnapshot().orElseThrow().active(ChallengeType.MUTATION));
                for(int w:new int[]{884,1040,1870}){screen.resize(w,w==1870?1000:661);layout();save("overlap-"+w);}
                var old=game.getActiveItem().orElseThrow();game.update(game.getLevel().fallSeconds()*.8+.01);screen.render();layout();assertNotEquals(old.id(),game.getActiveItem().orElseThrow().id());String changed=game.getActiveItem().orElseThrow().id();save("changed-item");
                sort(false);assertEquals(changed,game.getMistakes().getFirst().itemId());assertTrue(game.getMistakes().getFirst().shieldProtected());
                while(game.getState()!=GameState.GAME_OVER){game.update(.5);sort(false);}game.reviewMistakes();screen.render();layout();save("review");assertFalse(screen.lookupAll(".learning-card").isEmpty());
                var normalConfig=new LaunchConfig(false,temp.resolve("normal.properties"));new ProgressRepository(normalConfig.progressFile()).save(new ProgressProfile(2));
                var normal=new GameEngine(normalConfig);var normalScreen=new GameScreen(normal,new AssetManager());var normalScene=new Scene(normalScreen,884,661);normalScene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());stage.setScene(normalScene);normal.showLevelSelection();normalScreen.render();normalScreen.applyCss();normalScreen.layout();
                assertNotNull(normalScreen.lookup("#about-mutation"));assertNull(normalScreen.lookup("#about-shuffle"));assertTrue(normalScreen.lookup("#about-mutation").isFocusTraversable());
                ((Button)normalScreen.lookup("#about-mutation")).fire();assertFalse(normal.getProfile().mutationTutorialSeen());assertTrue(normal.getActiveItem().isEmpty());normalScreen.closeMenuModal();
                return null;
            }finally{stage.close();}
        });Platform.runLater(task);try{task.get(60,TimeUnit.SECONDS);}finally{Platform.exit();}
    }
    private void layout(){screen.applyCss();screen.layout();}
    private void click(String text){layout();screen.lookupAll(".button").stream().filter(n->n instanceof Button b && b.getText().equals(text)).map(n->(Button)n).findFirst().orElseThrow(()->new AssertionError(text)).fire();screen.render();finishStory();layout();}
    private void choose(int level){layout();screen.lookupAll(".button").stream().filter(n->n instanceof Button b && b.getText().startsWith("Level "+level+" ·")).map(n->(Button)n).findFirst().orElseThrow().fire();screen.render();finishStory();layout();}
    private void drain(){while(game.getState()==GameState.CHALLENGE){
        var animation=game.getChallengeSnapshot().orElseThrow().animation().orElseThrow();String name="shuffle-"+(animation.restoring()?"restore":"intro");
        if(animation.type()==ChallengeType.SHUFFLE && captured.add(name)){game.update(animation.seconds()/2);screen.render();layout();assertTrue(game.getActiveItem().isEmpty());save(name);}
        game.update(100);screen.render();}layout();}
    private void sort(boolean correct){var item=game.getActiveItem().orElseThrow();var type=new TrashCatalog().create(item.id(),0,6).getCorrectBinType();int lane=game.getBins().stream().filter(b->b.type()==type).findFirst().orElseThrow().column();if(!correct)lane=(lane+1)%4;while(game.getActiveItem().orElseThrow().column()<lane)game.moveRight();while(game.getActiveItem().orElseThrow().column()>lane)game.moveLeft();game.hardDrop();screen.render();}
    private void save(String name){var image=screen.snapshot(null,null);var png=new java.awt.image.BufferedImage((int)image.getWidth(),(int)image.getHeight(),java.awt.image.BufferedImage.TYPE_INT_ARGB);for(int y=0;y<png.getHeight();y++)for(int x=0;x<png.getWidth();x++)png.setRGB(x,y,image.getPixelReader().getArgb(x,y));try{var folder=Path.of("target/challenge-gui");Files.createDirectories(folder);javax.imageio.ImageIO.write(png,"png",folder.resolve(name+".png").toFile());}catch(Exception ex){throw new AssertionError(ex);}}
    private void finishStory(){if(screen.isStoryActive()){assertTrue(game.getActiveItem().isEmpty());screen.storySkip();screen.advancePresentation(1.3);screen.render();}}

}
