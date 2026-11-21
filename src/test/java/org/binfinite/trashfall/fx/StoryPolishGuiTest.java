package org.binfinite.trashfall.fx;
import javafx.application.Platform;
import javafx.scene.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.binfinite.trashfall.engine.*;
import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named="trashfall.storyPolishGuiTests",matches="true")
class StoryPolishGuiTest {
 @TempDir Path temp;
 private GameScreen screen;private GameEngine game;private Scene scene;private Stage stage;
 @Test void clickControlsFocusSettingsSceneryAndTwoInfiniteResets()throws Exception{
  Platform.startup(()->{});var task=new FutureTask<Void>(()->{
   game=new GameEngine(new LaunchConfig(true,temp.resolve("progress.properties")));screen=new GameScreen(game,new AssetManager());scene=new Scene(screen,884,661);scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());stage=new Stage();stage.setScene(scene);var controller=new GameController(game,screen,scene,stage);stage.show();stage.requestFocus();screen.render();
   try{
    button("Start Game").fire();layout();var words=(Label)screen.lookup(".story-words");assertTrue(words.getFont().getSize()>=28);var previous=(Button)screen.lookup("#story-previous");assertTrue(previous.isDisabled());
    mouse(words,MouseButton.PRIMARY,1,true);assertEquals(screen.storySnapshot().orElseThrow().fullText(),screen.storySnapshot().orElseThrow().text());
    mouse(words,MouseButton.PRIMARY,2,true);assertEquals(2,screen.storySnapshot().orElseThrow().line());
    mouse(words,MouseButton.PRIMARY,3,true);assertEquals(screen.storySnapshot().orElseThrow().fullText(),screen.storySnapshot().orElseThrow().text());
    mouse(words,MouseButton.SECONDARY,1,true);mouse(words,MouseButton.PRIMARY,1,false);assertEquals(2,screen.storySnapshot().orElseThrow().line());
    mouse(screen.lookup("#story-view"),MouseButton.PRIMARY,1,true);assertEquals(3,screen.storySnapshot().orElseThrow().line());previous.fire();previous.fire();assertEquals(1,screen.storySnapshot().orElseThrow().line());assertEquals(screen.storySnapshot().orElseThrow().fullText(),screen.storySnapshot().orElseThrow().text());
    screen.advancePresentation(.3);
    // Real JavaFX repicks the click after Previous disables itself on the first line.
    var prevPoint=previous.localToScene(previous.getWidth()/2,previous.getHeight()/2);var storyNode=screen.lookup("#story-view");var localPoint=storyNode.sceneToLocal(prevPoint);
    storyNode.fireEvent(new MouseEvent(MouseEvent.MOUSE_CLICKED,localPoint.getX(),localPoint.getY(),prevPoint.getX(),prevPoint.getY(),MouseButton.PRIMARY,1,false,false,false,false,false,false,false,false,false,true,new PickResult(storyNode,localPoint.getX(),localPoint.getY())));
    assertEquals(1,screen.storySnapshot().orElseThrow().line(),"Retargeted disabled-Previous click must not advance");
    screen.requestFocus();key(screen,KeyCode.ENTER,true);assertEquals(2,screen.storySnapshot().orElseThrow().line());screen.advancePresentation(.3);previous.requestFocus();key(previous,KeyCode.ENTER,true);assertEquals(1,screen.storySnapshot().orElseThrow().line());
    screen.requestFocus();screen.advancePresentation(.3);key(screen,KeyCode.ENTER,true);assertEquals(2,screen.storySnapshot().orElseThrow().line());
    mouse(previous,MouseButton.PRIMARY,1,true);assertEquals(2,screen.storySnapshot().orElseThrow().line());screen.advancePresentation(.3);previous.requestFocus();key(previous,KeyCode.SPACE,false);assertEquals(2,screen.storySnapshot().orElseThrow().line());keyRelease(previous,KeyCode.SPACE);assertEquals(1,screen.storySnapshot().orElseThrow().line());
    screen.storySkip();screen.render();assertEquals(GameState.LEVEL_SELECTION,game.getState());assertTrue(game.getActiveItem().isEmpty());
    game.returnToMenu();screen.render();button("Story Recap").fire();layout();var scroll=(ScrollPane)screen.lookup(".scroll-pane");var before=scroll.getBoundsInParent();var padding=scroll.getPadding();var border=scroll.getBorder();scroll.requestFocus();layout();assertEquals(before,scroll.getBoundsInParent());assertEquals(padding,scroll.getPadding());assertEquals(border,scroll.getBorder());
    assertTrue(scroll.isFocusTraversable());scroll.setVvalue(1);assertEquals(1,scroll.getVvalue());capture("recap-focus-min");button("Back").fire();screen.render();
    ((Button)screen.lookup("#settings-gear")).fire();layout();
    for(int[] size:new int[][]{{884,661},{1040,780},{1870,1000}}){screen.resize(size[0],size[1]);layout();Button close=button("Close");assertTrue(close.localToScene(close.getBoundsInLocal()).getMaxY()<=screen.getHeight());assertEquals("45%",((Label)screen.lookup("#audio-percentage")).getText());capture("settings-"+size[0]);button("Reset Progress").fire();layout();assertTrue(button("Cancel").localToScene(button("Cancel").getBoundsInLocal()).getMaxY()<=screen.getHeight());capture("confirmation-"+size[0]);button("Cancel").fire();layout();}
    var volume=(Slider)screen.lookup("#audio-volume");volume.requestFocus();key(volume,KeyCode.RIGHT,true);assertTrue(volume.getValue()>45);button("Close").fire();screen.render();
    var assets=new AssetManager();for(String theme:List.of("hospital","school","mall","beach","city")){
     int last=Integer.MAX_VALUE;for(int clean=0;clean<=4;clean++){
      var canvas=new Canvas(832,468);SceneScenery.paint(canvas.getGraphicsContext2D(),832,468,theme,assets,clean);var picture=canvas.snapshot(null,null);
      var ground=new Canvas(832,468);var g=ground.getGraphicsContext2D();g.setFill(Color.web("#102839"));g.fillRect(0,0,832,468);assets.image("/assets/backgrounds/"+theme+".png").ifPresent(im->{double scale=Math.max(832/im.getWidth(),468/im.getHeight()),iw=im.getWidth()*scale,ih=im.getHeight()*scale;g.setImageSmoothing(false);g.drawImage(im,Math.floor((832-iw)/2),Math.floor((468-ih)/2),iw,ih);});var base=ground.snapshot(null,null);
      int diff=differences(picture,base);assertTrue(diff<832*468*.10,"Only small litter footprints differ from original scenery");assertTrue(diff<last,"Ordinary litter decreases at each quarter");if(clean==4)assertEquals(0,diff,"Fully clean means original art exactly");else assertTrue(diff>0);last=diff;
      save(picture,"scenery-"+theme+"-"+clean);
     }
    }
    var scenes=new InfiniteScenes(StandardLevels.all(),InfiniteConfig.standard(),new Random(4));
    for(int cycle=0;cycle<2;cycle++){
     for(int n=0;n<scenes.target();n++)scenes.correct(scenes.ordinal());assertEquals(CleanupPhase.CLEAN_HOLD,scenes.phase());
     var clean=new Canvas(832,468);SceneScenery.paint(clean.getGraphicsContext2D(),832,468,scenes.setting().themeId(),assets,4);save(clean.snapshot(null,null),"infinite-clean-"+cycle);
     scenes.update(1);assertEquals(CleanupPhase.TRANSITION,scenes.phase());scenes.update(.6);assertEquals(0,scenes.progress());assertEquals(CleanupPhase.CLEANING,scenes.phase());
     var dirty=new Canvas(832,468);SceneScenery.paint(dirty.getGraphicsContext2D(),832,468,scenes.setting().themeId(),assets,0);save(dirty.snapshot(null,null),"infinite-dirty-"+cycle);
    }
    // Every authored line, including longest copy at enlarged text, fits the supported minimum.
    var director=new StoryDirector(new GameEngine(new org.binfinite.trashfall.storage.ProgressRepository(temp.resolve("line-layout.properties"))));
    for(var authored:StoryCatalog.all()){
        var session=director.begin(authored.id(),false,()->{});var view=new StoryView(session,assets,org.binfinite.trashfall.audio.AudioService.silent(),Runnable::run);
        var probeScene=new Scene(view,884,661);probeScene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());stage.setScene(probeScene);
        for(int n=0;n<authored.lines().size();n++){
            view.advance(100);view.applyCss();view.layout();var text=(Label)view.lookup(".story-words");text.setStyle("-fx-font-size: 42px;");view.applyCss();view.layout();
            assertEquals(session.snapshot().fullText(),((javafx.scene.text.Text)text.lookup(".text")).getText());
            assertTrue(view.lookup("#story-skip").localToScene(view.lookup("#story-skip").getBoundsInLocal()).getMaxY()<=661,"Enlarged longest line and controls fit");
            if(authored.id().equals("city") && n==1)save(view.snapshot(null,null),"story-enlarged-min");
            session.next();
        }
    }
    var cues=new ArrayList<String>();var audio=new org.binfinite.trashfall.audio.AudioService(){public void play(String id){cues.add(id);}public void stopAll(){}public void configure(org.binfinite.trashfall.audio.AudioPreferences value){}public void close(){}};
    var ending=director.begin("ending",true,()->{});var finaleView=new StoryView(ending,assets,audio,Runnable::run);var finaleScene=new Scene(finaleView,884,661);finaleScene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());stage.setScene(finaleScene);finaleView.applyCss();finaleView.layout();ending.skip();finaleView.advance(0);assertEquals(0xff081b29,finaleView.snapshot(null,null).getPixelReader().getArgb(1,660),"Snapshot gaps stay navy, never white during the wipe");
    finaleView.advance(2.20);assertEquals(0,Collections.frequency(cues,"monster-defeat"));finaleView.advance(.02);assertEquals(1,Collections.frequency(cues,"monster-defeat"));finaleView.advance(0);finaleView.resize(1040,780);finaleView.layout();assertEquals(1,Collections.frequency(cues,"monster-defeat"));
    stage.setScene(scene);screen.resize(884,661);layout();
    game.showLevelSelection();screen.render();layout();screen.lookupAll(".environment-card").stream().filter(n->n.getAccessibleText().startsWith("Level 2 ·")).map(n->(Button)n).findFirst().orElseThrow().fire();layout();
    while(screen.isStoryActive()){screen.advancePresentation(100);if(!screen.isStoryActive())break;mouse(screen.lookup("#story-view"),MouseButton.PRIMARY,1,true);}
    assertEquals(GameState.RUNNING,game.getState());assertEquals(0,game.getScore());assertEquals(3,game.getHp());assertEquals(0,game.getActiveItem().orElseThrow().y());
    return null;
   }finally{controller.stop();stage.close();}
  });Platform.runLater(task);try{task.get(60,TimeUnit.SECONDS);}finally{Platform.exit();}
 }
 private Button button(String text){return screen.lookupAll(".button").stream().filter(n->n instanceof Button b&&b.getText().equals(text)).map(n->(Button)n).findFirst().orElseThrow(()->new AssertionError(text));}
 private void layout(){screen.applyCss();screen.layout();}
 private void key(Node n,KeyCode code,boolean release){n.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED,"","",code,false,false,false,false));if(release)keyRelease(n,code);layout();}
 private void keyRelease(Node n,KeyCode code){n.fireEvent(new KeyEvent(KeyEvent.KEY_RELEASED,"","",code,false,false,false,false));layout();}
 private void mouse(Node n,MouseButton button,int count,boolean still){n.fireEvent(new MouseEvent(MouseEvent.MOUSE_CLICKED,20,20,20,20,button,count,false,false,false,false,false,false,false,false,false,still,new PickResult(n,20,20)));layout();}
 private static int differences(WritableImage a,WritableImage b){int count=0;for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++)if(a.getPixelReader().getArgb(x,y)!=b.getPixelReader().getArgb(x,y))count++;return count;}
 private void capture(String name)throws Exception{save(screen.snapshot(null,null),name);}
 private static void save(WritableImage image,String name)throws Exception{var out=new java.awt.image.BufferedImage((int)image.getWidth(),(int)image.getHeight(),java.awt.image.BufferedImage.TYPE_INT_ARGB);for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++)out.setRGB(x,y,image.getPixelReader().getArgb(x,y));var dir=Path.of("target/polish-captures");Files.createDirectories(dir);javax.imageio.ImageIO.write(out,"png",dir.resolve(name+".png").toFile());}
}






