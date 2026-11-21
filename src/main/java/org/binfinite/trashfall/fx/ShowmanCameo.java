package org.binfinite.trashfall.fx;
import javafx.geometry.Rectangle2D;
import java.util.*;

/** Find free space above moving bin artwork, without moving bins or resizing the board. */
final class ShowmanCameo {
    private ShowmanCameo() { }
    static Rectangle2D placement(double width,boolean left,List<Rectangle2D> bins){
        for(int size=160;size>=24;size-=8){
            double preferred=left?8:Math.floor((width-size)/2);
            var candidates=new ArrayList<Double>();candidates.add(preferred);
            for(double x=8;x+size<=width-8;x+=8)candidates.add(x);
            candidates.sort(Comparator.comparingDouble(x->Math.abs(x-preferred)));
            for(double x:candidates){var box=new Rectangle2D(x,4,size,size);if(bins.stream().noneMatch(b->b.intersects(box)))return box;}
        }
        return new Rectangle2D(8,4,24,24);
    }
}
