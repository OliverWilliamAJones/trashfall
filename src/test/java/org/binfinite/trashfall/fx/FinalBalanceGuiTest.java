package org.binfinite.trashfall.fx;

import javafx.application.Platform;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.binfinite.trashfall.engine.*;
import org.binfinite.trashfall.model.*;
import org.binfinite.trashfall.storage.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named="trashfall.finalBalanceGuiTests",matches="true")
class FinalBalanceGuiTest {
    @TempDir Path temp;
    private GameEngine game;private GameScreen screen;private Stage stage;
    private final Set<String> captured=new HashSet<>();
    @Test void sixScoreboardsAndNormalBinsAcrossChallengesEffectsAndTransitions() throws Exception {
        Platform.startup(()->{});var work=new FutureTask<Void>(()->{
            class First extends Random{public int nextInt(int b){return 0;}public double nextDouble(){return 0;}}
            game=new GameEngine(StandardLevels.all(),new TrashCatalog(),new Random(1),new Random(){public int nextInt(int b){return b-1;}},new Random(3),InfiniteConfig.standard(),new ProgressProfile(5));
            game.configureChallengeRandoms(new First(),new First(),new Random(4),new Random(5));
            var repo=new HighScoreRepository(temp.resolve("scores"));var scores=new ArrayList<HighScoreEntry>();for(int i=0;i<HighScoreEntry.BOARDS.size();i++)scores.add(new HighScoreEntry(HighScoreEntry.BOARDS.get(i),20+i,Instant.EPOCH));repo.save(scores);game.configureHighScores(repo,Clock.systemUTC());
            screen=new GameScreen(game,new AssetManager());var scene=new Scene(screen,1040,780);scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());stage=new Stage();stage.setScene(scene);stage.show();
            try{
                game.showHighScores();screen.render();layout();
                var mode=(ComboBox<String>)screen.lookup("#score-mode");assertEquals(List.of("Levels","Infinite"),mode.getItems());var level=(ComboBox<String>)screen.lookup("#score-level");assertEquals(5,level.getItems().size());
                for(int width:new int[]{884,1040,1870}){screen.resize(width,width==1870?1000:width==884?661:780);for(int i=0;i<5;i++){mode.setValue("Levels");level.getSelectionModel().select(i);layout();pulse();assertTrue(labels().contains("Best: "+(20+i)));save("scores-level-"+(i+1)+"-"+width);}mode.setValue("Infinite");layout();pulse();assertEquals("Infinite",mode.getValue());assertEquals("Infinite",((Label)((VBox)screen.lookup("#score-table")).getChildren().getFirst()).getText());assertTrue(labels().contains("Best: 25"));assertFalse(level.isManaged());save("scores-infinite-"+width);}
                game.returnToMenu();game.startInfinite();screen.render();layout();checkBins();save("before-shuffle");
                boolean near=false,doubleActive=false,noDouble=false,overlap=false;
                for(int correct=1;correct<=60;correct++){
                    sort(true);drain();screen.render();layout();checkBins();
                    var challenge=game.getChallengeSnapshot().orElseThrow();
                    if(challenge.active(ChallengeType.SHUFFLE)){
                        boolean doubled=game.getActiveEffects().stream().anyMatch(e->e.type()==PowerUpType.DOUBLE_POINTS);doubleActive|=doubled;noDouble|=!doubled;overlap|=challenge.active(ChallengeType.MUTATION);
                        if(captured.add("active-double-"+doubled))save("active-double-"+doubled);
                        int remaining=challenge.remaining().get(ChallengeType.SHUFFLE);if(remaining<=3){near=true;save("near-expiration-"+remaining+"-double-"+doubled);}
                    }
                    if(correct==9){var frozen=game.getChallengeSnapshot();game.pause();screen.render();layout();checkBins();save("paused-near-expiry");game.update(100);assertEquals(frozen,game.getChallengeSnapshot());game.resume();screen.render();checkBins();}
                }
                assertTrue(near);assertTrue(doubleActive);assertTrue(noDouble);assertTrue(overlap);assertTrue(captured.contains("restore"));assertTrue(captured.contains("setup"));
                game.update(1.6);screen.advancePresentation(.6);screen.render();layout();checkBins();assertEquals(2,game.getInfiniteSnapshot().orElseThrow().sceneOrdinal());save("after-scenery-transition");
                while(game.getState()!=GameState.GAME_OVER){sort(false);game.update(.5);screen.render();}game.retry();screen.render();layout();checkBins();assertEquals(0,game.getScore());assertEquals(0,game.getProgress());assertTrue(game.getActiveEffects().isEmpty());save("retry-normal-bins");
                return null;
            }finally{stage.close();}
        });Platform.runLater(work);try{work.get(90,TimeUnit.SECONDS);}finally{Platform.exit();}
    }
    private Set<String> labels(){return screen.lookupAll(".label").stream().map(n->((Label)n).getText()).collect(java.util.stream.Collectors.toSet());}
    /** Let ScrollPane cached rendering consume actual FX pulses before capturing changed filters. */
    private void pulse(){Object key=new Object();new javafx.animation.AnimationTimer(){int frames;public void handle(long now){if(++frames==2){stop();Platform.exitNestedEventLoop(key,null);}}}.start();Platform.enterNestedEventLoop(key);layout();}
    private void layout(){screen.applyCss();screen.layout();screen.applyCss();screen.layout();}
    private void checkBins(){
        layout();assertEquals(4,screen.lookupAll(".bin").size());
        int selected=0;for(var n:screen.lookupAll(".bin")){
            var bin=(Label)n;assertEquals("",bin.getStyle(),"No inline Shuffle warning may override selection/answer CSS");
            for(var stroke:bin.getBorder().getStrokes())for(var paint:List.of(stroke.getTopStroke(),stroke.getBottomStroke(),stroke.getLeftStroke(),stroke.getRightStroke()))assertNotEquals(Color.web("#a69869"),paint);
            if(bin.getPseudoClassStates().contains(javafx.css.PseudoClass.getPseudoClass("selected")))selected++;
        }
        if(game.getState()==GameState.RUNNING)assertEquals(1,selected,"Current physical destination stays highlighted");
    }
    private void sort(boolean correct){var item=game.getActiveItem().orElseThrow();var type=new TrashCatalog().create(item.id(),0,6).getCorrectBinType();int lane=game.getBins().stream().filter(b->b.type()==type).findFirst().orElseThrow().column();if(!correct)lane=(lane+1)%4;while(game.getActiveItem().orElseThrow().column()<lane)game.moveRight();while(game.getActiveItem().orElseThrow().column()>lane)game.moveLeft();game.hardDrop();screen.render();}
    private void drain(){while(game.getState()==GameState.CHALLENGE){var a=game.getChallengeSnapshot().orElseThrow().animation().orElseThrow();if(a.type()==ChallengeType.SHUFFLE){game.update(a.seconds()*.5);screen.render();layout();checkBins();String name=a.restoring()?"restore":"setup";captured.add(name);save(name);}game.update(100);screen.render();}layout();}
    private void save(String name){try{var im=screen.snapshot(null,null);var png=new java.awt.image.BufferedImage((int)im.getWidth(),(int)im.getHeight(),java.awt.image.BufferedImage.TYPE_INT_ARGB);for(int y=0;y<png.getHeight();y++)for(int x=0;x<png.getWidth();x++)png.setRGB(x,y,im.getPixelReader().getArgb(x,y));var dir=Path.of("target/final-balance-captures");Files.createDirectories(dir);javax.imageio.ImageIO.write(png,"png",dir.resolve(name+".png").toFile());}catch(Exception e){throw new AssertionError(e);}}
}
