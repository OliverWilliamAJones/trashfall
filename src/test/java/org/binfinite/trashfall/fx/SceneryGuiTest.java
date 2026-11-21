package org.binfinite.trashfall.fx;
import javafx.application.Platform;
import javafx.scene.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.binfinite.trashfall.engine.*;
import org.binfinite.trashfall.model.*;
import org.binfinite.trashfall.storage.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named="trashfall.sceneryGuiTests",matches="true")
class SceneryGuiTest {
 @TempDir Path temp;
 private Stage stage;private GameScreen screen;private GameEngine game;private Scene scene;
 private final AssetManager assets=new AssetManager();
 @Test void normalSceneryRecapNavigationAndRapidStoryWork()throws Exception{
  Platform.startup(()->{});var task=new FutureTask<Void>(()->{
   stage=new Stage();
   try{
    var all=new ProgressProfile(5).withStory(new StoryProgress(true,false,StoryCatalog.lineIds()));
    for(int encountered:new int[]{0,1,7}){
     var profile=encountered==7?all:encountered==1?new ProgressProfile(0).withStory(StoryProgress.fresh().see("intro-1").see("intro-2")):new ProgressProfile(0);
     var recap=new StoryRecap(profile,assets,id->{},()->{});var root=new StackPane(recap);root.getStyleClass().add("game-root");scene=new Scene(root,1040,780);style(scene);stage.setScene(scene);stage.show();
     for(int[] size:new int[][]{{884,661},{1040,780},{1870,1000},{520,661}}){root.resize(size[0],size[1]);layout(root);var grid=(GridPane)root.lookup("#recap-grid");var scroller=(ScrollPane)root.lookup(".scroll-pane");
      if(encountered==0){assertNull(grid);assertTrue(root.lookupAll(".label").stream().anyMatch(n->((Label)n).getText().startsWith("Start a game")));save(root.snapshot(null,null),"recap-0-"+size[0]);continue;}
      int cols=StoryRecap.columns(Math.min(1280,scroller.getViewportBounds().getWidth()-36));assertEquals(cols,grid.getColumnConstraints().size());assertEquals(encountered,grid.getChildren().size());
      var labels=root.lookupAll(".label").stream().map(n->((Label)n).getText()).toList();assertFalse(labels.contains("Seen"));assertFalse(labels.contains("Not encountered yet"));
      var ids=grid.getChildren().stream().map(n->(String)n.getUserData()).toList();assertEquals(StoryCatalog.all().stream().filter(s->profile.story().encountered().stream().anyMatch(id->s.lines().stream().anyMatch(l->l.id().equals(id)))).map(StoryCatalog.Scene::id).toList(),ids);
      for(var card:grid.getChildren()){assertTrue(card.getBoundsInParent().getWidth()<=420);assertTrue(card.getBoundsInParent().getWidth()>240);}
      save(root.snapshot(null,null),"recap-"+encountered+"-"+size[0]);
     }
    }
    var config=new LaunchConfig(true,temp.resolve("progress.properties"));new ProgressRepository(config.progressFile()).save(all);game=new GameEngine(config);screen=new GameScreen(game,assets);scene=new Scene(screen,1040,780);style(scene);stage.setScene(scene);var controller=new GameController(game,screen,scene,stage);stage.requestFocus();screen.render();layout(screen);
    // Title Escape opens Settings. Confirmation Escape cancels only that layer, then closes.
    key(KeyCode.ESCAPE,false);assertNotNull(screen.lookup("#settings-modal"),"Title Escape opens Settings");key(KeyCode.ESCAPE,false);assertNotNull(screen.lookup("#settings-modal"));release(KeyCode.ESCAPE);click("Reset Progress");escape();assertNull(buttonOrNull("Confirm reset"));assertNotNull(screen.lookup("#settings-modal"));escape();assertNull(screen.lookup("#settings-modal"));assertEquals(all,game.getProfile());
    for(String page:List.of("How to Play","High Scores","Start Game","Story Recap")){click(page);escape();assertNotNull(screen.lookup("#settings-gear"));assertEquals(GameState.READY,game.getState());}
    click("Start Game");((Button)screen.lookup("#about-mutation")).fire();layout(screen);escape();assertEquals(GameState.LEVEL_SELECTION,game.getState());assertFalse(game.getProfile().mutationTutorialSeen());escape();assertEquals(GameState.READY,game.getState());
    click("Story Recap");var recapNode=screen.lookup("#story-recap");var scroll=(ScrollPane)screen.lookup(".scroll-pane");scroll.setVvalue(.7);double savedScroll=scroll.getVvalue();var records=game.getHighScores();var profileBefore=game.getProfile();
    click("Replay");assertTrue(screen.isStoryActive());screen.storySkip();screen.render();layout(screen);assertSame(recapNode,screen.lookup("#story-recap"));assertEquals(savedScroll,scroll.getVvalue());assertEquals(profileBefore,game.getProfile());assertEquals(records,game.getHighScores());escape();
    // Review Back returns to the failed attempt, not the title.
    game.startLevel(1);for(int n=0;n<3;n++){var item=game.getActiveItem().orElseThrow();var type=new TrashCatalog().create(item.id(),0,6).getCorrectBinType();int wrong=(type.ordinal()+1)%4;while(game.getActiveItem().orElseThrow().column()<wrong)game.moveRight();while(game.getActiveItem().orElseThrow().column()>wrong)game.moveLeft();game.hardDrop();game.update(.5);}
    assertEquals(GameState.GAME_OVER,game.getState());game.reviewMistakes();screen.render();layout(screen);escape();assertEquals(GameState.GAME_OVER,game.getState());game.returnToMenu();screen.render();
    controller.stop();
    // Only litter may differ from original background, at every cleanup stage and crop.
    for(String theme:List.of("hospital","school","mall","beach","city")){
     for(int cleaned=0;cleaned<=4;cleaned++){
      var image=paint(theme,1120,630,cleaned);save(image,theme+"-"+cleaned);
      assertOnlyLitter(theme,image,cleaned);
      if(cleaned==4)assertImages(image,original(theme,1120,630));
      if(cleaned==0){var dirtyAgain=paint(theme,1120,630,0);assertImages(image,dirtyAgain);assertTrue(differences(image,original(theme,1120,630))>0);}
     }
     for(int[] size:new int[][]{{832,609},{1818,948}}){var cropped=paint(theme,size[0],size[1],0);assertOnlyLitter(theme,cropped,0);save(cropped,theme+"-crop-"+size[0]);}
     var halfway=paint(theme,1120,630,.5);assertTrue(differences(halfway,paint(theme,1120,630,0))>0);assertTrue(differences(halfway,paint(theme,1120,630,1))>0);save(halfway,theme+"-pixel-half");
     // A clean render or outgoing/incoming paint cannot contaminate a same-theme dirty reset.
     var first=paint(theme,1120,630,0);paint(theme,1120,630,4);paint("school",1120,630,2);assertImages(first,paint(theme,1120,630,0));
    }
    var scenes=new InfiniteScenes(StandardLevels.all(),InfiniteConfig.standard(),new Random(9));
    for(int cycle=0;cycle<2;cycle++){for(int n=0;n<scenes.target();n++)scenes.correct(scenes.ordinal());assertEquals(CleanupPhase.CLEAN_HOLD,scenes.phase());assertImages(paint(scenes.setting().themeId(),1120,630,4),original(scenes.setting().themeId(),1120,630));scenes.update(1.6);assertEquals(0,scenes.progress());save(paint(scenes.setting().themeId(),1120,630,0),"infinite-reset-"+cycle);}
    return null;
   }finally{stage.close();}
  });Platform.runLater(task);try{task.get(90,TimeUnit.SECONDS);}finally{Platform.exit();}
 }
 private void assertOnlyLitter(String theme,WritableImage actual,double cleaned){
  int w=(int)actual.getWidth(),h=(int)actual.getHeight();var base=original(theme,w,h);var source=assets.image("/assets/backgrounds/"+theme+".png").orElseThrow();
  double scale=Math.max(w/source.getWidth(),h/source.getHeight()),iw=source.getWidth()*scale,ih=source.getHeight()*scale,ox=Math.floor((w-iw)/2),oy=Math.floor((h-ih)/2),size=72*iw/1672;
  var spots=SceneScenery.litter(theme);int changes=0;
  for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(actual.getPixelReader().getArgb(x,y)!=base.getPixelReader().getArgb(x,y)){
   boolean inside=false;for(int i=0;i<spots.size();i++)if(1-Math.clamp(cleaned-i/4,0,1)>0){var spot=spots.get(i);double left=Math.floor(ox+spot.x()*iw-size/2),top=Math.floor(oy+spot.y()*ih-size/2);if(x>=left-1&&x<=left+size+1&&y>=top-1&&y<=top+size+1){inside=true;break;}}
   assertTrue(inside,"Changed background pixel outside remaining litter: "+theme+" / "+cleaned+" / "+x+","+y);changes++;
  }
  if(cleaned<4)assertTrue(changes>0,"Ordinary litter still visible");else assertEquals(0,changes);
 }
 private void style(Scene s){s.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());}
 private static void layout(Parent root){root.applyCss();root.layout();root.applyCss();root.layout();}
 private void escape(){key(KeyCode.ESCAPE,true);}
 private void key(KeyCode code,boolean release){screen.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED,"","",code,false,false,false,false));if(release)release(code);screen.render();layout(screen);}
 private void release(KeyCode code){screen.fireEvent(new KeyEvent(KeyEvent.KEY_RELEASED,"","",code,false,false,false,false));}
 private Button buttonOrNull(String text){return screen.lookupAll(".button").stream().filter(n->n instanceof Button b&&b.getText().equals(text)).map(n->(Button)n).findFirst().orElse(null);}
 private void click(String text){var b=buttonOrNull(text);assertNotNull(b,text);b.fire();screen.render();layout(screen);}
 private WritableImage paint(String theme,int w,int h,double cleaned){var c=new Canvas(w,h);SceneScenery.paint(c.getGraphicsContext2D(),w,h,theme,assets,cleaned);return c.snapshot(null,null);}
 private WritableImage original(String theme,int w,int h){var c=new Canvas(w,h);var g=c.getGraphicsContext2D();g.setFill(javafx.scene.paint.Color.web("#102839"));g.fillRect(0,0,w,h);var im=assets.image("/assets/backgrounds/"+theme+".png").orElseThrow();double scale=Math.max(w/im.getWidth(),h/im.getHeight()),iw=im.getWidth()*scale,ih=im.getHeight()*scale;g.setImageSmoothing(false);g.drawImage(im,Math.floor((w-iw)/2),Math.floor((h-ih)/2),iw,ih);return c.snapshot(null,null);}
 private static int differences(WritableImage a,WritableImage b){assertEquals(a.getWidth(),b.getWidth());int n=0;for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++)if(a.getPixelReader().getArgb(x,y)!=b.getPixelReader().getArgb(x,y))n++;return n;}
 private static void assertImages(WritableImage a,WritableImage b){assertEquals(0,differences(a,b));}
 private static void save(WritableImage image,String name)throws Exception{var out=new java.awt.image.BufferedImage((int)image.getWidth(),(int)image.getHeight(),java.awt.image.BufferedImage.TYPE_INT_ARGB);for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++)out.setRGB(x,y,image.getPixelReader().getArgb(x,y));var dir=Path.of("target/scenery-captures");Files.createDirectories(dir);javax.imageio.ImageIO.write(out,"png",dir.resolve(name+".png").toFile());}
}


