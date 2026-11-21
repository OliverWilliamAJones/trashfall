package org.binfinite.trashfall.fx;
import javafx.scene.canvas.GraphicsContext;
import java.util.*;
import org.binfinite.trashfall.model.StoryCatalog;
/** Authored whole-tile footprints share the background cover transform and existing cleanup bands. */
final class Corruption {
    record Patch(double x,double y,int variant,int band) { }
    private static final Map<String,List<Patch>> PATCHES=load();
    record Block(int col,int row,int band,double alpha) { }
    private static final javafx.scene.paint.Color GREEN=javafx.scene.paint.Color.web("#397b32");
    private static final Map<String,List<Block>> BLOCKS=blocks();
    private static Map<String,List<Block>> blocks(){
        var result=new HashMap<String,List<Block>>();
        for(String theme:PATCHES.keySet()){
            var list=new ArrayList<Block>();int seed=theme.hashCode();
            for(int row=0;row<14;row++)for(int col=0;col<24;col++){
                int hash=(row*73+col*137+seed)&1023;if(hash%5==0)list.add(new Block(col,row,(hash/5)%4,.035+(hash%4)*.012));
            }result.put(theme,List.copyOf(list));
        }return Map.copyOf(result);
    }
    private Corruption() { }
    private static Map<String,List<Patch>> load(){
        var data=StoryCatalog.resource("corruption.properties");var result=new HashMap<String,List<Patch>>();
        for(String theme:data.stringPropertyNames()){
            var patches=new ArrayList<Patch>();String[] positions=data.getProperty(theme).split(";");
            for(int i=0;i<positions.length;i++){var xy=positions[i].split(":");double x=Double.parseDouble(xy[0]),y=Double.parseDouble(xy[1]);if(x<.03||x>.97||y<.68||y>.98)throw new IllegalStateException("Unsafe corruption footprint");patches.add(new Patch(x,y,i%4,i/2));}
            if(patches.size()!=8)throw new IllegalStateException("Eight patches required");result.put(theme,List.copyOf(patches));
        }return Map.copyOf(result);
    }
    static List<Patch> patches(String theme){return PATCHES.getOrDefault(theme,List.of());}
    static double visibility(double cleaned,int band){return 1-Math.clamp(cleaned-band,0,1);}
    static void paint(GraphicsContext g,double iw,double ih,double ox,double oy,String theme,AssetManager assets,double cleaned){
        if(cleaned>=4)return;
        g.save();
        double dirty=1-Math.clamp(cleaned/4,0,1);
        g.setFill(GREEN);g.setGlobalAlpha(.105*dirty);g.fillRect(ox,oy,iw,ih);
        // Cached theme layout stays in source-image coordinates through every crop/resize.
        for(var block:BLOCKS.getOrDefault(theme,List.of())){
            g.setGlobalAlpha(block.alpha()*visibility(cleaned,block.band()));
            g.fillRect(Math.floor(ox+block.col()*iw/24),Math.floor(oy+block.row()*ih/14),Math.ceil(iw/24),Math.ceil(ih/14));
        }
        double width=96*iw/1672,height=width/2;
        for(var patch:patches(theme)){
            double alpha=.4*visibility(cleaned,patch.band());if(alpha<=0)continue;
            g.setGlobalAlpha(alpha);assets.image("/assets/showman/effects/corruption-"+patch.variant()+".png").ifPresent(im->g.drawImage(im,Math.floor(ox+patch.x()*iw-width/2),Math.floor(oy+patch.y()*ih-height/2),width,height));
        }g.restore();
    }
}
