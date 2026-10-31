package org.binfinite.trashfall.fx;

import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

/** Decorative top-edge extension. It uses the already-reserved outer gutter, never board space. */
final class RaisedEffectTitle extends Pane {
    static final double UPWARD_RESERVE=40;
    private final Canvas frame=new Canvas();
    private final Label text=new Label();
    RaisedEffectTitle() {
        setManaged(false);setMouseTransparent(true);setId("effect-title");
        text.setId("effect-plaque");text.setManaged(false);text.setAlignment(Pos.CENTER);
        text.setStyle("-fx-font-family: 'Pixelify Sans'; -fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #f2f3df; -fx-padding: 5 18;");
        getChildren().addAll(frame,text);setVisible(false);text.setVisible(false);
    }
    Bounds show(double width,boolean slow,boolean gold,Bounds... obstacles) {
        setVisible(slow || gold);text.setVisible(isVisible());
        if(!isVisible())return null;
        text.setText(slow && gold?"SLOW · DOUBLE POINTS":slow?"SLOW":"DOUBLE POINTS");
        text.applyCss();double w=Math.ceil(text.prefWidth(-1)),h=Math.ceil(text.prefHeight(w));
        double x=Math.floor((width-w)/2),inward=6;
        // A ready shield can reach y=2 at spawn. Raise the title instead of hiding that collision.
        for(var obstacle:obstacles)if(obstacle!=null && obstacle.getMaxX()>x-8 && obstacle.getMinX()<x+w+8)
            inward=Math.min(inward,Math.max(0,obstacle.getMinY()-2));
        resizeRelocate(x-8,inward-h,w+16,h);frame.setWidth(w+16);frame.setHeight(h);
        text.resizeRelocate(8,0,w,h);
        var g=frame.getGraphicsContext2D();g.clearRect(0,0,w+16,h);
        var accent=gold?PixelFrame.GOLD:PixelFrame.CYAN;
        var shadow=gold?PixelFrame.AMBER:PixelFrame.CYAN_SHADOW;
        // Symmetrical stepped shoulders join the title to the frame without a large banner.
        for(double shoulder:new double[]{0,w+6}) {
            g.setFill(PixelFrame.OUTLINE);g.fillRect(shoulder+2,h-10,6,10);
            g.setFill(shadow);g.fillRect(shoulder+3,h-8,4,8);
            g.setFill(accent);g.fillRect(shoulder+4,h-6,2,6);
        }
        PixelFrame.fill(g,8,0,w,h,PixelFrame.NAVY);
        PixelFrame.ring(g,8,0,w,h,4,PixelFrame.OUTLINE);
        PixelFrame.ring(g,9,1,w-2,h-2,3,shadow);
        PixelFrame.ring(g,10,2,w-4,h-4,2,accent);
        PixelFrame.ring(g,10,2,w-4,h-4,1,gold?PixelFrame.PALE:javafx.scene.paint.Color.web("#d9faff"));
        if(slow && gold) {
            g.setFill(PixelFrame.CYAN);
            for(double px:new double[]{14,w}) {g.fillRect(px,4,3,2);g.fillRect(px,h-6,3,2);}
        }
        return getBoundsInParent();
    }
}
