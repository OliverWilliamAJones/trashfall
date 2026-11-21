package org.binfinite.trashfall.fx;
import javafx.scene.canvas.GraphicsContext;
import java.util.*;
import org.binfinite.trashfall.model.StoryCatalog;
/** Authored whole-tile footprints share the background cover transform and existing cleanup bands. */
final class Corruption {
    record Patch(double x,double y,int variant,int band) { }
    private static final Map<String,List<Patch>> PATCHES=load();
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
        double width=96*iw/1672,height=width/2;g.save();
        for(var patch:patches(theme)){
            double alpha=.4*visibility(cleaned,patch.band());if(alpha<=0)continue;
            g.setGlobalAlpha(alpha);assets.image("/assets/showman/effects/corruption-"+patch.variant()+".png").ifPresent(im->g.drawImage(im,Math.floor(ox+patch.x()*iw-width/2),Math.floor(oy+patch.y()*ih-height/2),width,height));
        }g.restore();
    }
}
