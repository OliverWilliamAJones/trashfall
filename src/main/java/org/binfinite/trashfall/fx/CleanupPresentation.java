package org.binfinite.trashfall.fx;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import org.binfinite.trashfall.model.LevelConfig;
/** Focus-aware visual clock only. Completion and saving already happened in the engine. */
final class CleanupPresentation extends Pane {
    static final double DURATION=4.8;
    private final Canvas canvas=new Canvas();
    private final LevelConfig level;
    private final AssetManager assets;
    private final Runnable finished;
    private final boolean preview;
    private javafx.scene.image.Image lastBoard,settledBoard;
    private javafx.scene.image.WritableImage dirtyScene,cleanScene;
    private int sceneWidth,sceneHeight;
    private double elapsed,wipe,target;
    private boolean done,review;
    CleanupPresentation(LevelConfig level,AssetManager assets,Runnable finished,boolean preview) {
        this.level=level;this.assets=assets;this.finished=finished;this.preview=preview;
        getChildren().add(canvas);setMinHeight(200);
    }
    /** Same frozen-board frame used to attach the final success tail during handoff. */
    javafx.geometry.Rectangle2D lastBoardFrame(){
        double w=getWidth(),h=getHeight(),sw=Math.floor(Math.min(w-24,(h-50)*16/9)),sh=Math.floor(sw*9/16);
        return new javafx.geometry.Rectangle2D(Math.floor((w-sw)/2),Math.floor((h-sh)/2),Math.max(0,sw),Math.max(0,sh));
    }
    void lastBoard(javafx.scene.image.Image image,javafx.scene.image.Image settled) {lastBoard=image;settledBoard=settled;}
    void review(boolean after) {review=true;target=after ? 1 : 0;draw();}
    void advance(double seconds) {
        if(done)return;
        if(review)wipe+=Math.copySign(Math.min(Math.abs(target-wipe),seconds/.5),target-wipe);
        else {elapsed+=seconds;wipe=Math.clamp((elapsed-1.4)/1.6,0,1);if(elapsed>=DURATION){done=true;finished.run();return;}}
        draw();
    }
    @Override protected void layoutChildren(){draw();}
    private void draw() {
        double w=getWidth(),h=getHeight();if(w<=0 || h<=0)return;
        canvas.setWidth(w);canvas.setHeight(h);var g=canvas.getGraphicsContext2D();
        g.setFill(Color.web("#101e2b"));g.fillRect(0,0,w,h);
        double sw=Math.floor(Math.min(w-24,(h-50)*16/9)),sh=Math.floor(sw*9/16);if(sw<1)return;
        double x=Math.floor((w-sw)/2),y=Math.floor((h-sh)/2);
        prepareScenes((int)sw,(int)sh);
        g.setFill(Color.web("#426d87"));g.fillRect(x-6,y-3,sw+12,sh+6);g.fillRect(x-3,y-6,sw+6,sh+12);
        g.setImageSmoothing(false);g.drawImage(dirtyScene,x,y);
        double revealed=Math.min(sw,Math.floor(sw*wipe/4)*4);
        if(wipe>=1)revealed=sw;
        // Never issue a zero-area clip: it can leave the full clean scene visible.
        if(revealed>0)g.drawImage(cleanScene,0,0,revealed,sh,x,y,revealed,sh);
        g.save();g.translate(x,y);g.beginPath();g.rect(0,0,sw,sh);g.clip();
        if(!review && elapsed<1.1){
            g.setFill(Color.web("#101e2b"));
            for(int row=0;row<12;row++)for(int col=0;col<20;col++)
                if(((col*7+row*3)%20)/20.0>elapsed/1.1)g.fillRect(col*sw/20,row*sh/12,Math.ceil(sw/20),Math.ceil(sh/12));
        }
        if(!review && elapsed>3){g.setFill(Color.web("#f0deb1"));for(int i=0;i<6;i++)g.fillRect((i+1)*sw/7,12+((i*11+(int)(elapsed*5))%4)*4,4,4);}
        g.restore();g.setFill(Color.WHITE);g.setFont(Font.font("Jersey 20",24));
        String text=preview ? level.setting()+" · Preview (no records)" : review ? "LEVEL "+level.number()+" · "+level.setting()+" · Before / After" : level.setting()+" cleared!";
        g.fillText(text,Math.max(8,x),Math.max(24,y-18));
        if(!review && lastBoard!=null && elapsed<1.1) {
            // Two bounded snapshots let the final bin settle without a new timer or live gameplay.
            var frame=elapsed<CorrectSortEffects.PULSE_SECONDS?lastBoard:settledBoard;
            // Hold final feedback, then remove square blocks of the frozen board/HUD.
            double removed=Math.clamp((elapsed-.35)/.65,0,1);
            for(int row=0;row<12;row++)for(int col=0;col<20;col++)
                if(((col*7+row*3)%20)/20.0>=removed) {
                    double sx=col*frame.getWidth()/20, sy=row*frame.getHeight()/12;
                    g.drawImage(frame,sx,sy,frame.getWidth()/20,frame.getHeight()/12,
                        x+Math.floor(col*sw/20),y+Math.floor(row*sh/12),Math.min(Math.ceil(sw/20),sw-Math.floor(col*sw/20)),Math.min(Math.ceil(sh/12),sh-Math.floor(row*sh/12)));
                }
        }
    }
    /** Canvas bounds isolate child transforms/paths and clip all settings, not just School. */
    private void prepareScenes(int width,int height) {
        if(dirtyScene!=null && sceneWidth==width && sceneHeight==height)return;
        sceneWidth=width;sceneHeight=height;
        dirtyScene=scene(width,height,0);cleanScene=scene(width,height,4);
    }
    private javafx.scene.image.WritableImage scene(int width,int height,double cleaned) {
        Canvas picture=new Canvas(width,height);
        SceneScenery.paint(picture.getGraphicsContext2D(),width,height,level.themeId(),assets,cleaned);
        return picture.snapshot(null,null);
    }

}
