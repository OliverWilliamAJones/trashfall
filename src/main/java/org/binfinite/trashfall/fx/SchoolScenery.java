package org.binfinite.trashfall.fx;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Original grid-drawn courtyard sample, shared by play, cleanup review and Infinite. */
final class SchoolScenery {
    private SchoolScenery() { }
    static void base(GraphicsContext g, double width, double height) {
        g.save(); g.beginPath(); g.rect(0,0,width,height); g.clip(); g.scale(4,4);
        int w=(int)Math.ceil(width/4), h=(int)Math.ceil(height/4);
        rect(g,0,0,w,h,"#91bdc5");
        rect(g,0,h*.56,w,h*.44,"#687b68");
        // Quiet central courtyard and two classroom wings at the edges.
        for(int side=0;side<2;side++) {
            int x=side==0 ? -12 : w-71;
            rect(g,x,h*.22,84,h*.48,"#ac9e7c");
            rect(g,x,h*.23,84,5,"#ddd1aa");
            rect(g,x-3,h*.20,90,5,"#795c52");
            rect(g,x+2,h*.18,80,5,"#a97660");
            for(int row=0;row<3;row++) for(int col=0;col<5;col++) {
                int wx=x+8+col*14, wy=(int)(h*.30)+row*23;
                rect(g,wx-2,wy-2,12,17,"#d8c8a2");rect(g,wx,wy,8,13,"#34576a");
                rect(g,wx+3,wy,1,13,"#8fa7a6");rect(g,wx,wy+6,8,1,"#8fa7a6");
            }
        }
        rect(g,0,h*.73,w,h*.27,"#aaad99");
        for(int y=(int)(h*.75);y<h;y+=13) {
            rect(g,0,y,w,1,"#8d9688");
            for(int x=(y%2)*12;x<w;x+=25)rect(g,x,y,1,13,"#929d90");
        }
        for(int side=0;side<2;side++) {
            int x=side==0 ? 18 : w-26;
            rect(g,x,h*.20,5,h*.48,"#5b5141");rect(g,x+3,h*.26,3,h*.30,"#7e6d4b");
            rect(g,x-17,h*.08,38,16,"#385d4f");rect(g,x-24,h*.14,48,20,"#427859");
            rect(g,x-15,h*.06,29,17,"#679165");rect(g,x-21,h*.12,15,9,"#80a875");
            int by=(int)(h*.83);
            rect(g,x-14,by,30,3,"#5e5147");rect(g,x-14,by+5,30,3,"#82705b");
            rect(g,x-11,by+8,2,9,"#354952");rect(g,x+11,by+8,2,9,"#354952");
            rect(g,x-15,h*.69,31,9,"#666c62");rect(g,x-17,h*.67,35,3,"#c2b998");
            for(int i=0;i<6;i++)rect(g,x-14+i*5,h*.63-(i%2)*3,5,8,"#508566");
        }
        g.restore();
    }
    static void litter(GraphicsContext g,double w,double h,double cleaned,AssetManager assets) {
        g.save(); g.beginPath(); g.rect(0,0,w,h); g.clip();
        for(int i=0;i<16;i++) {
            double visibility=1-Math.clamp(cleaned-i/4,0,1);
            if(visibility==0)continue;
            g.save();g.setGlobalAlpha(visibility);g.setImageSmoothing(false);
            int x=(int)(w*(.025+((i*7)%16)*.061)), y=(int)(h*(.77+(i%3)*.065));
            var image=assets.image("/assets/trash/"+(i%2==0 ? "snack-wrapper" : "plastic-bottle")+".png");
            if(image.isPresent())g.drawImage(image.get(),x,y,32,32);
            else rect(g,x,y,12,6,"#ddd3ac");
            g.restore();
        }
        g.restore();
    }
    private static void rect(GraphicsContext g,double x,double y,double w,double h,String color) {
        g.setFill(Color.web(color));g.fillRect(Math.floor(x),Math.floor(y),Math.ceil(w),Math.ceil(h));
    }
}
