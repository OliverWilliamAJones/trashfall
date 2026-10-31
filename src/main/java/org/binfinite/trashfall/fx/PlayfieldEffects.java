package org.binfinite.trashfall.fx;

import javafx.geometry.Bounds;
import javafx.geometry.BoundingBox;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import org.binfinite.trashfall.model.PowerUpType;

/** Snow/border/shield clip above the bins; the centered title uses the permanent outer gutter. */
final class PlayfieldEffects extends Pane {
    private static final int[] BREAK_X={-30,30,-30,30,-18,18,-8,8};
    private static final int[] BREAK_Y={-100,-100,-65,-65,-35,-35,-12,-12};
    private final EffectPresentation clock;
    private final Canvas canvas=new Canvas();
    private final Rectangle clip=new Rectangle();
    private final RaisedEffectTitle raisedTitle=new RaisedEffectTitle();
    private final Pane fallingLayer=new Pane();
    private final SnowField snow=new SnowField();
    private boolean snowActive;
    private double snowStarted;
    private final Label blocked=title("shield-blocked",18);
    private final Image[] shields=new Image[3];
    private Bounds shieldBounds;
    PlayfieldEffects(AssetManager assets,EffectPresentation clock) {
        this.clock=clock;setManaged(false);setMouseTransparent(true);
        fallingLayer.setId("effect-falling-layer");fallingLayer.setManaged(false);fallingLayer.setClip(clip);
        getStyleClass().add("powerup-effects");canvas.setId("effect-canvas");
        for(int i=0;i<3;i++)shields[i]=load(assets,"shield-"+i);
        fallingLayer.getChildren().addAll(canvas,blocked);
        getChildren().addAll(fallingLayer,raisedTitle);
    }
    private static Image load(AssetManager assets,String name) {return assets.image("/assets/effects/"+name+".png").orElse(null);}
    private static Label title(String id,int size) {
        Label label=new Label();label.setId(id);label.setManaged(false);label.setMouseTransparent(true);
        label.setStyle("-fx-font-family: 'Pixelify Sans'; -fx-font-size: "+size+"px; -fx-font-weight: bold; -fx-text-fill: #defff6; -fx-padding: 5 8;");
        label.setVisible(false);return label;
    }
    void draw(double width,double height,Bounds object,Bounds name) {
        resizeRelocate(0,0,width,height);fallingLayer.resizeRelocate(0,0,width,height);clip.setWidth(width);clip.setHeight(height);
        canvas.setWidth(width);canvas.setHeight(height);
        var g=canvas.getGraphicsContext2D();g.clearRect(0,0,width,height);g.setImageSmoothing(false);
        shieldBounds=null;blocked.setVisible(false);
        if(width<=0 || height<=0)return;
        if(clock.has(PowerUpType.SLOW_MOTION)) {
            if(!snowActive)snowStarted=clock.seconds();
            snowActive=true;drawSnow(g,width,height);
        } else snowActive=false;
        if(clock.has(PowerUpType.DOUBLE_POINTS))drawGold(g,width,height);
        if(clock.has(PowerUpType.SHIELD) && object!=null) {
            double w=Math.min(width-4,Math.max(64,Math.ceil((object.getWidth()+20)/2)*2));
            double h=Math.min(height-4,Math.max(80,Math.ceil((object.getHeight()+28)/2)*2));
            double x=clamp(Math.floor(object.getMinX()-(w-object.getWidth())/2),2,width-w-2);
            double y=clamp(Math.floor(object.getMinY()-12),2,height-h-2);
            shieldBounds=new BoundingBox(x,y,w,h);
            image(g,shields[clock.shieldFrame()],x,y,w,h);
        }
        boolean slow=clock.has(PowerUpType.SLOW_MOTION),gold=clock.has(PowerUpType.DOUBLE_POINTS);
        Bounds plaqueBounds=raisedTitle.show(width,slow,gold,object,name,shieldBounds);
        if(clock.blockedColumn()>=0) {
            double cx=(clock.blockedColumn()+.5)*width/4;
            g.setFill(javafx.scene.paint.Color.web("#64efc6"));
            int travel=(int)(clock.blockedAge()*28);
            for(int i=0;i<8;i++) {
                int dx=BREAK_X[i],dy=BREAK_Y[i];
                g.fillRect(Math.floor(cx+dx+Integer.signum(dx)*travel),Math.floor(height+dy-travel/2),3,3);
            }
            blocked.setText("BLOCKED");blocked.setVisible(true);blocked.applyCss();
            double w=Math.ceil(blocked.prefWidth(-1)),h=Math.ceil(blocked.prefHeight(w));
            var position=placeBlocked(width,height,w,h,cx,object,name,plaqueBounds);
            blocked.resizeRelocate(position.getMinX(),position.getMinY(),w,h);
        }
    }
    private void drawSnow(GraphicsContext g,double width,double height) {
        snow.position(width,height,Math.max(0,clock.seconds()-snowStarted));
        for(int i=0;i<snow.count();i++) {
            int x=snow.x(i),y=snow.y(i),size=snow.size(i);
            g.setGlobalAlpha(.62+(i%3)*.08);g.setFill(javafx.scene.paint.Color.web("#c9f5ff"));
            if(size==3)g.fillRect(x,y,3,3);
            else {
                int middle=size/2;g.fillRect(x+middle-1,y,3,size);g.fillRect(x,y+middle-1,size,3);
                g.setFill(javafx.scene.paint.Color.web("#f0ffff"));g.fillRect(x+middle-1,y+middle-1,3,3);
            }
        }
        g.setGlobalAlpha(1);
    }
    static int particleCount(double width) {return SnowField.countForWidth(width);}
    private void drawGold(GraphicsContext g,double w,double h) {
        PixelFrame.ring(g,0,0,w,h,6,PixelFrame.OUTLINE);
        PixelFrame.ring(g,1,1,w-2,h-2,4,PixelFrame.AMBER);
        PixelFrame.ring(g,2,2,w-4,h-4,3,PixelFrame.GOLD);
        PixelFrame.ring(g,2,2,w-4,h-4,1,PixelFrame.PALE);
    }
    private static void image(GraphicsContext g,Image image,double x,double y,double w,double h) {
        if(image!=null)g.drawImage(image,Math.floor(x),Math.floor(y),Math.floor(w),Math.floor(h));
    }
    private static Bounds place(double width,double height,double w,double h,boolean bottom,Bounds... obstacles) {
        // Search the highest free top slot (or lowest free BLOCKED slot), without moving the item.
        double maxY=Math.max(4,height-h-4);
        for(double offset=0;offset<=maxY;offset+=8) {
            double y=bottom?Math.max(4,maxY-offset):Math.min(maxY,4+offset);
            for(double x:new double[]{4,Math.max(4,width-w-4),Math.floor((width-w)/2)}) {
                var candidate=new BoundingBox(x,y,w,h);boolean free=true;
                for(var obstacle:obstacles)if(obstacle!=null && candidate.intersects(obstacle)) {free=false;break;}
                if(free)return candidate;
            }
        }
        return new BoundingBox(4,bottom?maxY:4,w,h);
    }
    private static Bounds placeBlocked(double width,double height,double w,double h,double cx,Bounds... obstacles) {
        double x=clamp(Math.floor(cx-w/2),4,width-w-4);
        for(double y=height-h-4;y>=4;y-=8) {
            var candidate=new BoundingBox(x,y,w,h);boolean free=true;
            for(var obstacle:obstacles)if(obstacle!=null && candidate.intersects(obstacle)){free=false;break;}
            if(free)return candidate;
        }
        return place(width,height,w,h,true,obstacles);
    }
    private static double clamp(double value,double low,double high) {return Math.max(low,Math.min(value,high));}
    Bounds shieldBounds() {return shieldBounds;}
    double animationSeconds() {return clock.seconds();}
}
