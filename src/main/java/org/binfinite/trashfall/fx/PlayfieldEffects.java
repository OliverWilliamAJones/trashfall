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

/** Decorative layer behind the existing item. Its own clip ends at the bins' upper edge. */
final class PlayfieldEffects extends Pane {
    private static final int[] BREAK_X={-30,30,-30,30,-18,18,-8,8};
    private static final int[] BREAK_Y={-100,-100,-65,-65,-35,-35,-12,-12};
    private final EffectPresentation clock;
    private final Canvas canvas=new Canvas();
    private final Rectangle clip=new Rectangle();
    private final Label plaque=title("effect-plaque",16);
    private final Label blocked=title("shield-blocked",18);
    private final Image[] shields=new Image[3],snow=new Image[3],plaques=new Image[3];
    private final Image corner,edge;
    private Bounds shieldBounds;
    PlayfieldEffects(AssetManager assets,EffectPresentation clock) {
        this.clock=clock;setManaged(false);setMouseTransparent(true);setClip(clip);
        getStyleClass().add("powerup-effects");canvas.setId("effect-canvas");
        for(int i=0;i<3;i++){shields[i]=load(assets,"shield-"+i);snow[i]=load(assets,"snow-"+i);}
        for(int i=0;i<3;i++)plaques[i]=load(assets,"plaque-"+new String[]{"mint","gold","combined"}[i]);
        corner=load(assets,"gold-corner");edge=load(assets,"gold-edge");
        getChildren().addAll(canvas,plaque,blocked);
    }
    private static Image load(AssetManager assets,String name) {return assets.image("/assets/effects/"+name+".png").orElse(null);}
    private static Label title(String id,int size) {
        Label label=new Label();label.setId(id);label.setManaged(false);label.setMouseTransparent(true);
        label.setStyle("-fx-font-family: 'Pixelify Sans'; -fx-font-size: "+size+"px; -fx-font-weight: bold; -fx-text-fill: #defff6; -fx-padding: 5 8;");
        label.setVisible(false);return label;
    }
    void draw(double width,double height,Bounds object,Bounds name) {
        resizeRelocate(0,0,width,height);clip.setWidth(width);clip.setHeight(height);
        canvas.setWidth(width);canvas.setHeight(height);
        var g=canvas.getGraphicsContext2D();g.clearRect(0,0,width,height);g.setImageSmoothing(false);
        shieldBounds=null;plaque.setVisible(false);blocked.setVisible(false);
        if(width<=0 || height<=0)return;
        if(clock.has(PowerUpType.SLOW_MOTION))drawSnow(g,width,height);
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
        Bounds plaqueBounds=null;
        if(slow || gold) {
            plaque.setText(slow && gold?(width<800?"SLOW\nDOUBLE POINTS":"SLOW · DOUBLE POINTS"):slow?"SLOW":"DOUBLE POINTS");plaque.setVisible(true);plaque.applyCss();
            double w=Math.ceil(plaque.prefWidth(-1)),h=Math.ceil(plaque.prefHeight(w));
            plaqueBounds=place(width,height,w,h,false,object,name,shieldBounds);
            plaque.resizeRelocate(plaqueBounds.getMinX(),plaqueBounds.getMinY(),w,h);
            frame(g,plaques[slow && gold?2:gold?1:0],plaqueBounds);
        }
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
        int count=particleCount(width);g.setGlobalAlpha(.42);
        for(int i=0;i<count;i++) {
            double x=8+((i*67+19)%101)/101.0*(width-24)+Math.floor(Math.sin(clock.seconds()*.35+i)*2);
            double y=((i*43+7)%103)/103.0*height+clock.seconds()*(7+i%3);
            image(g,snow[i%3],Math.floor(x),Math.floor(y%height),8,8);
        }
        g.setGlobalAlpha(1);
    }
    static int particleCount(double width) {return width<650?8:width<800?10:12;}
    private void drawGold(GraphicsContext g,double w,double h) {
        for(int x=16;x<w-16;x+=8) {image(g,edge,x,0,8,6);image(g,edge,x,h-6,8,6);}
        for(int y=16;y<h-16;y+=8) {
            g.save();g.translate(6,y);g.rotate(90);image(g,edge,0,0,8,6);g.restore();
            g.save();g.translate(w,y);g.rotate(90);image(g,edge,0,0,8,6);g.restore();
        }
        for(int i=0;i<4;i++) {
            g.save();g.translate(i==1 || i==2?w:0,i>=2?h:0);g.rotate(i*90);image(g,corner,0,0,16,16);g.restore();
        }
    }
    private static void image(GraphicsContext g,Image image,double x,double y,double w,double h) {
        if(image!=null)g.drawImage(image,Math.floor(x),Math.floor(y),Math.floor(w),Math.floor(h));
    }
    /** Nine-slice keeps the plaque's pixel corners intact while live text changes width. */
    private static void frame(GraphicsContext g,Image image,Bounds b) {
        if(image==null)return;
        double[] sx={0,8,image.getWidth()-8,image.getWidth()},sy={0,8,image.getHeight()-8,image.getHeight()};
        double[] dx={b.getMinX(),b.getMinX()+8,b.getMaxX()-8,b.getMaxX()},dy={b.getMinY(),b.getMinY()+8,b.getMaxY()-8,b.getMaxY()};
        for(int y=0;y<3;y++)for(int x=0;x<3;x++)g.drawImage(image,sx[x],sy[y],sx[x+1]-sx[x],sy[y+1]-sy[y],dx[x],dy[y],dx[x+1]-dx[x],dy[y+1]-dy[y]);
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
