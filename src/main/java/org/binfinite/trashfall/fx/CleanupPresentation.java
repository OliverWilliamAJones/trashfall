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
    private javafx.scene.image.Image lastBoard;
    private double elapsed,wipe,target;
    private boolean done,review;
    CleanupPresentation(LevelConfig level,AssetManager assets,Runnable finished,boolean preview) {
        this.level=level;this.assets=assets;this.finished=finished;this.preview=preview;
        getChildren().add(canvas);setMinHeight(200);
    }
    void lastBoard(javafx.scene.image.Image image) {lastBoard=image;}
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
        double sw=Math.floor(Math.min(w-32,(h-90)*16/9)),sh=Math.floor(sw*9/16);if(sw<1)return;
        double x=Math.floor((w-sw)/2),y=Math.floor((h-sh)/2);
        if(!review && elapsed>3)y-=Math.round(3+Math.sin((elapsed-3)*Math.PI*2)*2);
        g.setFill(Color.web("#8fe0ca"));g.fillRect(x-6,y-3,sw+12,sh+6);g.fillRect(x-3,y-6,sw+6,sh+12);
        g.save();g.translate(x,y);SceneScenery.paint(g,sw,sh,level.themeId(),assets,0);
        g.save();g.beginPath();g.rect(0,0,Math.floor(sw*wipe/4)*4,sh);g.clip();SceneScenery.paint(g,sw,sh,level.themeId(),assets,4);g.restore();
        if(!review && elapsed<1.1){
            g.setFill(Color.web("#101e2b"));
            for(int row=0;row<12;row++)for(int col=0;col<20;col++)
                if(((col*7+row*3)%20)/20.0>elapsed/1.1)g.fillRect(col*sw/20,row*sh/12,Math.ceil(sw/20),Math.ceil(sh/12));
        }
        if(!review && elapsed>3){g.setFill(Color.web("#f0deb1"));for(int i=0;i<6;i++)g.fillRect((i+1)*sw/7,12+((i*11+(int)(elapsed*5))%4)*4,4,4);}
        g.restore();g.setFill(Color.WHITE);g.setFont(Font.font("Monospaced",20));
        String text=preview ? level.setting()+" · Preview (no records)" : review ? level.setting()+" · Before / After" : level.setting()+" cleared!";
        g.fillText(text,Math.max(8,x),Math.max(24,y-18));
        if(!review && lastBoard!=null && elapsed<1.1) {
            // Hold final feedback, then remove square blocks of the frozen board/HUD.
            double removed=Math.clamp((elapsed-.35)/.65,0,1);
            for(int row=0;row<12;row++)for(int col=0;col<20;col++)
                if(((col*7+row*3)%20)/20.0>=removed) {
                    double sx=col*lastBoard.getWidth()/20, sy=row*lastBoard.getHeight()/12;
                    g.drawImage(lastBoard,sx,sy,lastBoard.getWidth()/20,lastBoard.getHeight()/12,
                        Math.floor(col*w/20),Math.floor(row*h/12),Math.ceil(w/20),Math.ceil(h/12));
                }
        }
    }
}
