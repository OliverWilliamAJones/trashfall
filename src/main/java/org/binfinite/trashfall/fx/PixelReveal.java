package org.binfinite.trashfall.fx;
import javafx.scene.canvas.GraphicsContext;

/** Deterministic hard-edged reveal shared by scene grading, goo and attachment rails. */
final class PixelReveal {
    private PixelReveal() { }
    static double remaining(double cleaned,int band){return 1-Math.clamp(cleaned-band,0,1);}
    static double rank(int x,int y,int seed){return Math.floorMod(x*73+y*137+seed*19,256)/256.0;}
    static void clip(GraphicsContext g,double width,double height,double cell,double fraction,int seed,boolean keep){
        g.beginPath();for(int row=0;row*cell<height;row++)for(int col=0;col*cell<width;col++)
            if((rank(col,row,seed)>=fraction)==keep)g.rect(col*cell,row*cell,Math.min(cell,width-col*cell),Math.min(cell,height-row*cell));
        g.clip();
    }
}
