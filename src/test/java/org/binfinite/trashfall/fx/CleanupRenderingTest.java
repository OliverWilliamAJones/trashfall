package org.binfinite.trashfall.fx;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import org.binfinite.trashfall.engine.StandardLevels;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named="trashfall.cleanupRenderingTests",matches="true")
class CleanupRenderingTest {
    @Test void dirtyCleanAndRepeatedReviewStayInsideTheirFrame() throws Exception {
        Platform.startup(()->{});
        var work=new FutureTask<Void>(()->{
            for(int level:new int[]{1,2,3,4,5}) for(int[] size:new int[][]{{884,550},{1040,680},{1870,900}}) {
                String theme=StandardLevels.all().get(level-1).themeId();
                var assets=new AssetManager();
                assertTrue(assets.image("/assets/backgrounds/"+theme+".png").isPresent());
                assertEquals(16,SceneScenery.litter(theme).size());
                for(var spot:SceneScenery.litter(theme)) {
                    assertTrue(spot.x()>0 && spot.x()<1 && spot.y()>.65 && spot.y()<1);
                    assertTrue(assets.image("/assets/trash/"+spot.id()+".png").isPresent());
                }
                var view=new CleanupPresentation(StandardLevels.all().get(level-1),new AssetManager(),()->{},false);
                var root=new StackPane(view);new Scene(root,size[0],size[1]);root.resize(size[0],size[1]);root.layout();
                view.review(false);var before=view.snapshot(null,null);
                view.review(true);view.advance(.5);var after=view.snapshot(null,null);
                compare(before,after);
                if(size[0]==1040){save(before,theme+"-before");save(after,theme+"-after");}
                view.review(false);view.advance(.5);var again=view.snapshot(null,null);
                compare(again,after);
                var celebration=new CleanupPresentation(StandardLevels.all().get(level-1),new AssetManager(),()->{},false);
                root.getChildren().setAll(celebration);root.layout();celebration.advance(1.2);
                var start=celebration.snapshot(null,null);celebration.advance(2);var end=celebration.snapshot(null,null);
                compare(start,end);
                // Below the heading/confetti, the celebration uses exactly the review scenes.
                for(int y=size[1]/2;y<size[1]-40;y+=11)for(int x=40;x<size[0]-40;x+=13) {
                    assertEquals(before.getPixelReader().getArgb(x,y),start.getPixelReader().getArgb(x,y));
                    assertEquals(after.getPixelReader().getArgb(x,y),end.getPixelReader().getArgb(x,y));
                }
                for(int y=0;y<size[1];y+=17)for(int x=0;x<size[0];x+=19)
                    assertEquals(before.getPixelReader().getArgb(x,y),again.getPixelReader().getArgb(x,y),"Repeated review is deterministic");
                if(level==2 && size[0]==1040){save(before,"before");save(after,"after");view.review(true);view.advance(.25);save(view.snapshot(null,null),"transition");}
            }
            return null;
        });
        Platform.runLater(work);try{work.get(30,TimeUnit.SECONDS);}finally{Platform.exit();}
    }
    private void compare(WritableImage before,WritableImage after) {
        int w=(int)before.getWidth(),h=(int)before.getHeight();
        int sw=(int)Math.floor(Math.min(w-32,(h-90)*16/9.0)),sh=(int)Math.floor(sw*9/16.0),ox=(w-sw)/2,oy=(h-sh)/2;
        int changes=0;
        for(int y=0;y<h;y++)for(int x=0;x<w;x++) {
            int a=before.getPixelReader().getArgb(x,y),b=after.getPixelReader().getArgb(x,y);
            if(a!=b) {changes++;assertTrue(x>=ox && x<ox+sw && y>=oy && y<oy+sh,"Changes stay inside scene");}
            if(x<ox-7 || x>ox+sw+7 || y>oy+sh+7)
                assertEquals(0xff101e2b,a,"No scenery escapes frame");
        }
        assertTrue(changes>100,"Before must contain visible litter absent from After");
    }
    private static void save(WritableImage image,String name) throws Exception {
        var png=new java.awt.image.BufferedImage((int)image.getWidth(),(int)image.getHeight(),java.awt.image.BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++)png.setRGB(x,y,image.getPixelReader().getArgb(x,y));
        var folder=java.nio.file.Path.of("target/cleanup-rendering");java.nio.file.Files.createDirectories(folder);
        javax.imageio.ImageIO.write(png,"png",folder.resolve(name+".png").toFile());
    }
}
