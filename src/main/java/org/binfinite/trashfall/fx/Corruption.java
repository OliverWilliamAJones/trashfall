package org.binfinite.trashfall.fx;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.*;
import javafx.scene.paint.Color;
import java.util.*;

/** One shared stateless cleanup compositor. Only immutable image/layout caches retain data. */
final class Corruption {
    private static final Map<String,Image> GRADES=new LinkedHashMap<>(4,.75f,true);
    private static final Color ROOT=Color.web("#268a3d");
    static final double MAX_TINT=.44;
    private static boolean warned;
    private Corruption() { }
    static double visibility(double cleaned,int band){return PixelReveal.remaining(cleaned,band);}
    static double strength(int stage){if(stage<0||stage>4)throw new IllegalArgumentException("Invalid cleanup stage");return MAX_TINT*(1-stage/4.0);}
    static int cacheSize(){return GRADES.size();}
    static Image grade(String theme,Image source){
        var existing=GRADES.get(theme);if(existing!=null)return existing;
        int w=(int)source.getWidth(),h=(int)source.getHeight();int[] data=new int[w*h];source.getPixelReader().getPixels(0,0,w,h,PixelFormat.getIntArgbInstance(),data,0,w);
        // CSS reference: sepia(1), hue-rotate(55deg), saturate(2.8), contrast(1.14), brightness(.82).
        double cos=Math.cos(Math.toRadians(55)),sin=Math.sin(Math.toRadians(55));
        for(int i=0;i<data.length;i++){
            int pixel=data[i];double r=(pixel>>16&255)/255.0,g=(pixel>>8&255)/255.0,b=(pixel&255)/255.0;
            double sr=clamp(.393*r+.769*g+.189*b),sg=clamp(.349*r+.686*g+.168*b),sb=clamp(.272*r+.534*g+.131*b);
            double hr=clamp((.213+.787*cos-.213*sin)*sr+(.715-.715*cos-.715*sin)*sg+(.072-.072*cos+.928*sin)*sb);
            double hg=clamp((.213-.213*cos+.143*sin)*sr+(.715+.285*cos+.140*sin)*sg+(.072-.072*cos-.283*sin)*sb);
            double hb=clamp((.213-.213*cos-.787*sin)*sr+(.715-.715*cos+.715*sin)*sg+(.072+.928*cos+.072*sin)*sb);
            double lum=.213*hr+.715*hg+.072*hb;
            int rr=channel(lum+2.8*(hr-lum)),gg=channel(lum+2.8*(hg-lum)),bb=channel(lum+2.8*(hb-lum));
            data[i]=(pixel&0xff000000)|(rr<<16)|(gg<<8)|bb;
        }
        var result=new WritableImage(w,h);result.getPixelWriter().setPixels(0,0,w,h,PixelFormat.getIntArgbInstance(),data,0,w);
        if(GRADES.size()>=2)GRADES.remove(GRADES.keySet().iterator().next());GRADES.put(theme,result);return result;
    }
    private static double clamp(double value){return Math.clamp(value,0,1);}
    private static int channel(double value){return (int)Math.round(clamp((clamp(value)-.5)*1.14+.5)*.82*255);}
    static void paint(GraphicsContext g,double viewportW,double viewportH,double iw,double ih,double ox,double oy,String theme,AssetManager assets,double cleaned){
        if(cleaned>=4)return;
        var source=assets.image("/assets/backgrounds/"+theme+".png").orElse(null);if(source==null)return;
        g.save();g.setImageSmoothing(false);
        int stage=(int)Math.floor(Math.max(0,cleaned));double fraction=Math.max(0,cleaned)-stage;
        var graded=grade(theme,source);g.setGlobalAlpha(strength(stage));g.drawImage(graded,ox,oy,iw,ih);g.setGlobalAlpha(1);
        if(fraction>0){
            g.save();g.translate(ox,oy);g.scale(iw/source.getWidth(),ih/source.getHeight());
            PixelReveal.clip(g,source.getWidth(),source.getHeight(),36,fraction,theme.hashCode(),false);
            g.drawImage(source,0,0);if(stage+1<4){g.setGlobalAlpha(strength(stage+1));g.drawImage(graded,0,0);}g.restore();
        }
        // The world list follows the same aspect-preserving source transform as the original art/litter.
        g.save();g.translate(ox,oy);g.scale(iw/1672,ih/940);
        for(var piece:SlimeLayout.world(theme))if(SlimeLayout.worldFits(piece,viewportW,viewportH,iw,ih,ox,oy))draw(g,piece,assets,cleaned);g.restore();
        // Perimeter has independent viewport coordinates, with exactly one owner at every corner.
        for(var piece:SlimeLayout.edges(viewportW,viewportH)){
            g.save();if(piece.surface().equals("top")){g.beginPath();g.rect(0,0,viewportW,SlimeLayout.topDepth(viewportH));g.clip();}
            draw(g,piece,assets,cleaned);g.restore();
        }
        g.restore();
    }
    private static void draw(GraphicsContext g,SlimeLayout.Piece piece,AssetManager assets,double cleaned){
        double removed=1-PixelReveal.remaining(cleaned,piece.band());if(removed>=1)return;
        var image=assets.image("/assets/slime/sprites/"+piece.id()+".png").orElse(null);
        if(image==null){if(!warned){warned=true;System.err.println("TrashFall slime decoration missing; scenery remains playable.");}return;}
        var sprite=SlimeLayout.sprite(piece.id());g.save();g.translate(Math.floor(piece.x()),Math.floor(piece.y()));g.scale(piece.scale(),piece.scale());
        if(piece.mirror()){g.translate(sprite.width(),0);g.scale(-1,1);}
        if(removed>0)PixelReveal.clip(g,sprite.width(),sprite.height(),3,removed,piece.band(),true);
        g.setGlobalAlpha(1);g.setFill(ROOT);
        if(piece.surface().equals("top") || piece.surface().equals("ledge"))g.fillRect(1,1,sprite.width()-2,2);
        else if(piece.surface().equals("side"))g.fillRect(1,1,2,sprite.height()-2);
        else if(piece.surface().equals("bottom"))g.fillRect(1,sprite.height()-3,sprite.width()-2,2);
        g.drawImage(image,0,0);g.restore();
    }
}
