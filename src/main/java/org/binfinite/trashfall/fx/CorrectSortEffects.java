package org.binfinite.trashfall.fx;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.Image;
import org.binfinite.trashfall.model.*;
import java.util.*;

/** Bounded, disposable success feedback; owns no gameplay clock, random stream or sound. */
final class CorrectSortEffects extends Canvas {
    static final double DURATION=.48, PULSE_SECONDS=.16;
    static final int PARTICLES=14, MAX_BURSTS=4;
    static final List<String> IDS=List.of("confetti-mint-diagonal","confetti-coral-tab","confetti-cyan-tab",
        "confetti-gold-diamond","confetti-coral-fold","confetti-cyan-zigzag","confetti-mint-square",
        "confetti-gold-zigzag","confetti-cyan-diamond","confetti-gold-tab","confetti-coral-zigzag","confetti-mint-bend",
        "sparkle-0","sparkle-1","sparkle-2","sparkle-3");
    record Burst(WasteType category,double age) { }
    /** Identity matters: two field-identical results are still two real landings. */
    static final class Clock {
        private int attempt=-1;
        private SortResult observed;
        private final ArrayDeque<Burst> bursts=new ArrayDeque<>();
        void observe(int attemptId,GameState state,SortResult result) {
            if(attempt!=attemptId){clear();attempt=attemptId;}
            if(!visible(state)){bursts.clear();observed=result;return;}
            if(result!=observed){observed=result;if(result!=null && result.correct()){
                if(bursts.size()==MAX_BURSTS)bursts.removeFirst();
                bursts.addLast(new Burst(result.selectedCategory(),0));
            }}
        }
        void advance(double seconds,boolean running){
            if(!Double.isFinite(seconds)||seconds<0)throw new IllegalArgumentException("Invalid effect time");
            if(!running)return;
            int size=bursts.size();for(int i=0;i<size;i++){var b=bursts.removeFirst();double age=b.age()+seconds;if(age<DURATION-1e-9)bursts.addLast(new Burst(b.category(),age));}
        }
        List<Burst> bursts(){return List.copyOf(bursts);}
        double pulse(WasteType type){return bursts.stream().filter(b->b.category()==type && b.age()<PULSE_SECONDS).mapToDouble(b->Math.sin(Math.PI*b.age()/PULSE_SECONDS)).max().orElse(0);}
        void hide(){bursts.clear();}
        void clear(){hide();observed=null;attempt=-1;}
    }
    static boolean visible(GameState state){return state==GameState.RUNNING || state==GameState.FEEDBACK || state==GameState.CHALLENGE || state==GameState.PAUSED || state==GameState.LEVEL_COMPLETE;}
    private record Sprite(Image image,int x,int y,int width,int height) { }
    private final List<Sprite> sprites;
    final Clock clock=new Clock();
    private List<Rectangle2D> protectedAreas=List.of(),exclusions=List.of();
    private final Map<WasteType,Rectangle2D> anchors=new EnumMap<>(WasteType.class);
    CorrectSortEffects(AssetManager assets){
        setManaged(false);setMouseTransparent(true);setId("correct-sort-effects");
        sprites=IDS.stream().map(id->assets.image("/assets/effects/correct-sort/"+id+".png").map(CorrectSortEffects::trim).orElse(null)).toList();
    }
    private static Sprite trim(Image image){
        int left=32,top=32,right=-1,bottom=-1;var pixels=image.getPixelReader();
        for(int y=0;y<32;y++)for(int x=0;x<32;x++)if((pixels.getArgb(x,y)>>>24)!=0){left=Math.min(left,x);right=Math.max(right,x);top=Math.min(top,y);bottom=Math.max(bottom,y);}
        return new Sprite(image,left,top,right-left+1,bottom-top+1);
    }
    void protect(List<Rectangle2D> areas){protectedAreas=List.copyOf(areas);}
    void anchor(WasteType type,Rectangle2D normalized){anchors.put(type,normalized);}
    Map<WasteType,Rectangle2D> anchors(){return Map.copyOf(anchors);}
    void clear(){clock.hide();anchors.clear();protectedAreas=List.of();exclusions=List.of();getGraphicsContext2D().clearRect(0,0,getWidth(),getHeight());}
    /** Root-normalized anchors follow the bin category through Shuffle and window resizing. */
    void draw(double width,double height,Rectangle2D from,Rectangle2D to,Rectangle2D modal){
        setWidth(width);setHeight(height);var g=getGraphicsContext2D();g.clearRect(0,0,width,height);g.setImageSmoothing(false);
        exclusions=protectedAreas.stream().map(a->{
            double x=a.getMinX()*width,y=a.getMinY()*height,w=a.getWidth()*width,h=a.getHeight()*height;
            if(from!=null && to!=null){x=to.getMinX()+(x-from.getMinX())*to.getWidth()/from.getWidth();y=to.getMinY()+(y-from.getMinY())*to.getHeight()/from.getHeight();w*=to.getWidth()/from.getWidth();h*=to.getHeight()/from.getHeight();}
            return new Rectangle2D(x-3,y-3,w+6,h+6);
        }).toList();
        if(modal!=null)exclusions=java.util.stream.Stream.concat(exclusions.stream(),java.util.stream.Stream.of(modal)).toList();
        for(var b:clock.bursts()){
            var a=anchors.get(b.category());if(a==null)continue;
            double x=(a.getMinX()+a.getWidth()/2)*width,y=a.getMinY()*height,w=a.getWidth()*width,h=a.getHeight()*height,u=b.age()/DURATION;
            if(from!=null && to!=null){x=to.getMinX()+(x-from.getMinX())*to.getWidth()/from.getWidth();y=to.getMinY()+(y-from.getMinY())*to.getHeight()/from.getHeight();w*=to.getWidth()/from.getWidth();h*=to.getHeight()/from.getHeight();}
            g.save();g.beginPath();g.rect(x-w*.5,y-h*.65,w,h*.7);g.clip();
            for(int i=0;i<PARTICLES;i++){
                if(b.age()>.34 && i%4<(b.age()-.34)/.14*4)continue;
                double dx=(i%7-3)/3.0*w*.43*u,dy=-h*(.24+.075*(i%5))*(3*u-2.2*u*u);
                stamp((i+b.category().ordinal()*3)%12,x+dx,y+dy,.5);
            }
            if(b.age()<.24)stamp(12+Math.min(3,(int)(b.age()/.06)),x,y,.75);
            g.restore();
        }
    }
    private void stamp(int index,double x,double y,double scale){
        var s=sprites.get(index);if(s==null)return;
        double w=Math.round(s.width()*scale),h=Math.round(s.height()*scale);
        var bounds=new Rectangle2D(Math.rint(x-w/2),Math.rint(y-h/2),w,h);
        if(exclusions.stream().anyMatch(b->b.intersects(bounds)))return;
        getGraphicsContext2D().drawImage(s.image(),s.x(),s.y(),s.width(),s.height(),Math.rint(x-w/2),Math.rint(y-h/2),w,h);
    }
}
