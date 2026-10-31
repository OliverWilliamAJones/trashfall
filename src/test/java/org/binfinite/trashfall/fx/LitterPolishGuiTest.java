package org.binfinite.trashfall.fx;

import javafx.application.Platform;
import javafx.scene.*;
import javafx.scene.canvas.Canvas;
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

/** Authored scenery and copy checks; no real profile, sleeps, live timer or campaign replay. */
@EnabledIfSystemProperty(named="trashfall.litterGuiTests",matches="true")
class LitterPolishGuiTest {
    private Stage stage;
    private final AssetManager assets=new AssetManager();
    @Test void referenceScaleGroupsStableCropsAndReadableCopy() throws Exception {
        Platform.startup(()->{});
        try {fx(()->{
            stage=new Stage();stage.setTitle("TrashFall V3 litter verification");
            for(var level:StandardLevels.all())checkScene(level.themeId());
            var game=new GameEngine(StandardLevels.all(),new TrashCatalog(),new Random(42),new Random(2),new Random(3),InfiniteConfig.standard(),new ProgressProfile(5));
            var screen=new GameScreen(game,assets);Scene scene=mount(screen);
            for(var level:StandardLevels.all()) {
                game.startLevel(level.number());screen.render();var item=game.getActiveItem();
                for(int[] size:new int[][]{{884,661},{1040,780},{1870,1000}}) {
                    stage.setMaximized(size[0]>1800);if(size[0]<1800){stage.setWidth(size[0]+16);stage.setHeight(size[1]+39);}
                    screen.resize(size[0],size[1]);screen.applyCss();screen.layout();
                    save(screen.snapshot(null,null),level.themeId()+"-play-"+size[0]);
                    assertEquals(item,game.getActiveItem(),"Resize/render never changes the active item");
                    checkExposedLitter(screen,level.themeId());
                }
                game.returnToMenu();screen.render();
            }
            stage.setMaximized(false);stage.setWidth(900);stage.setHeight(700);screen.resize(884,661);
            game.showLevelSelection();screen.render();screen.applyCss();screen.layout();
            var levelButton=screen.lookupAll(".button").stream().filter(n->n instanceof Button b && b.getText().startsWith("Level 1 · Hospital")).map(n->(Button)n).findFirst().orElseThrow();
            levelButton.fire();screen.render();screen.applyCss();screen.layout();
            assertTrue(game.getActiveItem().isEmpty());assertNotNull(screen.lookup("#hospital-understood"));
            assertEquals(4,screen.lookupAll(".overlay-panel .paragraph").stream().filter(n->n instanceof Label l && !l.getText().equals("•")).count());
            checkText(screen);save(screen.snapshot(null,null),"hospital-safety-minimum");
            screen.closeMenuModal();game.returnToMenu();screen.render();game.showHelp();screen.render();
            var tabs=(TabPane)screen.lookup("#help-tabs");
            for(int i=0;i<4;i++) {
                tabs.getSelectionModel().select(i);var scroll=(ScrollPane)tabs.getTabs().get(i).getContent();
                for(double position:new double[]{0,1}) {
                    screen.applyCss();screen.layout();scroll.setVvalue(position);screen.layout();checkText(scroll.getContent());
                    save(screen.snapshot(null,null),"help-"+i+"-"+(int)position);
                }
            }
            for(var level:StandardLevels.all()) {
                var fixture=new LevelConfig(1,level.setting(),level.themeId(),1,6,5,List.of("banana-peel"),level.facts());
                var cardsGame=new GameEngine(List.of(fixture),new TrashCatalog(),new Random(42),new Random(2),new Random(3),InfiniteConfig.standard(),new ProgressProfile(5));
                var cards=new GameScreen(cardsGame,assets);mount(cards);cardsGame.startLevel(1);
                while(cardsGame.getActiveItem().orElseThrow().column()>0)cardsGame.moveLeft();cardsGame.hardDrop();cards.render();cards.resize(884,661);cards.applyCss();cards.layout();
                assertEquals(4,cards.lookupAll(".learning-card").size());checkText(cards);
                save(cards.snapshot(null,null),level.themeId()+"-cards-minimum");
                cards.lookupAll(".scroll-pane").stream().filter(n->n instanceof ScrollPane).map(n->(ScrollPane)n).forEach(s->s.setVvalue(1));cards.layout();
                save(cards.snapshot(null,null),level.themeId()+"-cards-bottom");
            }
        });}finally{fx(()->{if(stage!=null)stage.close();});Platform.exit();}
    }
    private Scene mount(GameScreen screen) {
        var scene=new Scene(screen,1040,780);scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());stage.setScene(scene);stage.show();return scene;
    }
    private void checkScene(String theme) {
        var before=paint(theme,1672,941,0);var clean=paint(theme,1672,941,4);
        assertSamePixels(before,paint(theme,1672,941,0));
        save(before,theme+"-before");save(clean,theme+"-after");
        var spots=SceneScenery.litter(theme);WritableImage previous=before;
        for(int group=0;group<4;group++) {
            var next=paint(theme,1672,941,group+1);int changes=0;
            for(int y=0;y<941;y++)for(int x=0;x<1672;x++)if(previous.getPixelReader().getArgb(x,y)!=next.getPixelReader().getArgb(x,y)) {
                changes++;final int px=x,py=y;
                assertTrue(spots.subList(group*4,group*4+4).stream().anyMatch(s->Math.abs(px-s.x()*1672)<=37 && Math.abs(py-s.y()*941)<=37),"Only the current dispersed group fades");
            }
            assertTrue(changes>100);previous=next;
            if(theme.equals("hospital") || theme.equals("school"))save(next,theme+"-stage-"+(group+1));
        }
        for(int[] size:new int[][]{{832,468},{988,728},{1818,948}}) {paint(theme,size[0],size[1],2);assertSamePixels(before,paint(theme,1672,941,0));}
        var canvas=new Canvas(1712,981);var g=canvas.getGraphicsContext2D();g.setFill(javafx.scene.paint.Color.MAGENTA);g.fillRect(0,0,1712,981);g.translate(20,20);SceneScenery.paint(g,1672,941,theme,assets,0);
        var clipped=canvas.snapshot(null,null);
        for(int y=0;y<981;y+=17)for(int x=0;x<1712;x+=19)if(x<20 || y<20 || x>=1692 || y>=961)assertEquals(0xffff00ff,clipped.getPixelReader().getArgb(x,y),"Scenery clip contains enlarged sprites");
    }
    private void checkExposedLitter(GameScreen screen,String theme) {
        // Use actual scenery canvas dimensions and opaque UI bounds, not an assumed lane width.
        var canvases=screen.lookupAll("Canvas");
        var canvas=canvases.stream().filter(n->n instanceof Canvas && n.getBoundsInLocal().getWidth()>500 && n.getBoundsInLocal().getHeight()>400)
            .max(Comparator.comparingDouble(n->n.getBoundsInLocal().getWidth()*n.getBoundsInLocal().getHeight())).orElseThrow();
        double w=((Canvas)canvas).getWidth(),h=((Canvas)canvas).getHeight();var image=assets.image("/assets/backgrounds/"+theme+".png").orElseThrow();
        double scale=Math.max(w/image.getWidth(),h/image.getHeight()),iw=image.getWidth()*scale,ih=image.getHeight()*scale;
        double ox=Math.floor((w-iw)/2),oy=Math.floor((h-ih)/2);int visible=0;
        String[] signature=switch(theme){case "hospital"->new String[]{"used-syringe","contaminated-glove"};case "school"->new String[]{"worksheet","broken-crayons"};case "mall"->new String[]{"paper-bag","foam-box"};case "beach"->new String[]{"fishing-line","broken-flip-flop"};default->new String[]{"street-mask","cold-cigarette-butt"};};
        for(var spot:SceneScenery.litter(theme))if(List.of(signature).contains(spot.id())) {
            var point=canvas.localToScene(ox+spot.x()*iw,oy+spot.y()*ih);
            if(point.getX()<0 || point.getY()<0 || point.getX()>screen.getWidth() || point.getY()>screen.getHeight())continue;
            boolean hidden=false;for(String selector:new String[]{".board",".gameplay-hud",".gameplay-footer",".current-item-strip"})for(var node:screen.lookupAll(selector))if(node.localToScene(node.getBoundsInLocal()).contains(point))hidden=true;
            if(!hidden)visible++;
        }
        assertTrue(visible>0,"Some signature litter remains in exposed ground: "+theme+" at "+screen.getWidth());
    }
    private WritableImage paint(String theme,int w,int h,double stage) {var c=new Canvas(w,h);SceneScenery.paint(c.getGraphicsContext2D(),w,h,theme,assets,stage);return c.snapshot(null,null);}
    private void assertSamePixels(WritableImage a,WritableImage b) {for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++)assertEquals(a.getPixelReader().getArgb(x,y),b.getPixelReader().getArgb(x,y));}
    private void checkText(Node root) {
        root.applyCss();if(root instanceof javafx.scene.Parent parent)parent.layout();
        for(var n:root.lookupAll(".label"))if(n instanceof Label label && label.isVisible() && label.getWidth()>0 && label.getHeight()>0) {
            var rendered=label.lookup(".text");if(rendered instanceof javafx.scene.text.Text text)assertEquals(label.getText(),text.getText(),"No truncated copy: "+label.getText());
            assertTrue(label.getFont().getFamily().contains("Pixelify"),label.getText());
        }
    }
    private void save(WritableImage image,String name) {
        var png=new java.awt.image.BufferedImage((int)image.getWidth(),(int)image.getHeight(),java.awt.image.BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++)png.setRGB(x,y,image.getPixelReader().getArgb(x,y));
        try{var folder=Path.of("target/litter-polish-v3");Files.createDirectories(folder);javax.imageio.ImageIO.write(png,"png",folder.resolve(name+".png").toFile());}catch(Exception e){throw new AssertionError(e);}
    }
    private void fx(Runnable action) throws Exception {var work=new FutureTask<Void>(action,null);Platform.runLater(work);work.get(60,TimeUnit.SECONDS);}
}
