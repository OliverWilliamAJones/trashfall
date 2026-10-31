package org.binfinite.trashfall.fx;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.FillRule;

/** Axis-aligned steps keep shared frame details crisp at whole logical pixels. */
final class PixelFrame {
    static final Color NAVY=Color.web("#091522"),OUTLINE=Color.web("#06101d"),
        GOLD=Color.web("#efbd52"),AMBER=Color.web("#936029"),PALE=Color.web("#fff0b1"),
        CYAN=Color.web("#82ddef"),CYAN_SHADOW=Color.web("#35677b");
    private PixelFrame() { }
    static void fill(GraphicsContext g,double x,double y,double w,double h,Color color) {
        g.setFill(color);g.beginPath();outline(g,x,y,w,h);g.fill();
    }
    static void ring(GraphicsContext g,double x,double y,double w,double h,double thickness,Color color) {
        g.save();g.setFillRule(FillRule.EVEN_ODD);g.setFill(color);g.beginPath();
        outline(g,x,y,w,h);outline(g,x+thickness,y+thickness,w-2*thickness,h-2*thickness);g.fill();g.restore();
    }
    private static void outline(GraphicsContext g,double x,double y,double w,double h) {
        if(w<=0 || h<=0)return;
        g.moveTo(x+4,y);g.lineTo(x+w-4,y);g.lineTo(x+w-4,y+2);g.lineTo(x+w-2,y+2);g.lineTo(x+w-2,y+4);g.lineTo(x+w,y+4);
        g.lineTo(x+w,y+h-4);g.lineTo(x+w-2,y+h-4);g.lineTo(x+w-2,y+h-2);g.lineTo(x+w-4,y+h-2);g.lineTo(x+w-4,y+h);
        g.lineTo(x+4,y+h);g.lineTo(x+4,y+h-2);g.lineTo(x+2,y+h-2);g.lineTo(x+2,y+h-4);g.lineTo(x,y+h-4);
        g.lineTo(x,y+4);g.lineTo(x+2,y+4);g.lineTo(x+2,y+2);g.lineTo(x+4,y+2);g.closePath();
    }
}
