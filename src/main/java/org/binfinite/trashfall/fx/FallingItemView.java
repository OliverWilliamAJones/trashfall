package org.binfinite.trashfall.fx;

import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import org.binfinite.trashfall.model.ItemView;

/** One mouse-transparent presentation of an item. Coordinates never flow back to the engine. */
final class FallingItemView extends Pane {
    private final AssetManager assets;
    private final Label name = new Label();
    private final javafx.scene.canvas.Canvas mutationCue = new javafx.scene.canvas.Canvas();
    private ImageView sprite;
    private String id;
    FallingItemView(AssetManager assets) {
        this.assets=assets;setMouseTransparent(true);setManaged(false);
        name.getStyleClass().add("floating-item-name");name.setWrapText(true);
        name.setManaged(false);name.setMouseTransparent(true);getChildren().add(name);
        getStyleClass().add("falling-item-view");mutationCue.setManaged(false);mutationCue.setMouseTransparent(true);mutationCue.setId("mutation-item-cue");getChildren().add(mutationCue);
    }
    void show(ItemView item, double width, double playableHeight) {
        resizeRelocate(0,0,width,playableHeight);
        if(!item.id().equals(id)) {
            if(sprite!=null)getChildren().remove(sprite);
            sprite=assets.sprite("/assets/trash/"+item.id()+".png",112,112).orElse(null);
            if(sprite!=null)getChildren().addFirst(sprite);
            id=item.id();
        }
        name.setText(AssetManager.displayName(item.id(),item.name()));name.setAccessibleText(item.name());setAccessibleText(item.name());
        double lane=width/4;
        double objectWidth=sprite==null ? Math.min(210,lane+60) : sprite.getFitWidth();
        double objectHeight=sprite==null ? 0 : sprite.getFitHeight();
        double x=item.column()*lane+(lane-objectWidth)/2;
        double y=10+item.y()*Math.max(0,playableHeight-122);
        double labelWidth=Math.min(246,width-16);
        // A fallback is a single neutral label, rather than a duplicate tile plus label.
        if(sprite==null) {
            if(!name.getStyleClass().contains("fallback-item-name"))name.getStyleClass().add("fallback-item-name");
            labelWidth=Math.min(246,width-16);
            double h=name.prefHeight(labelWidth);
            name.resizeRelocate(clamp(item.column()*lane+(lane-labelWidth)/2,8,width-labelWidth-8),clamp(y,8,playableHeight-h-8),labelWidth,h);
            return;
        }
        name.getStyleClass().remove("fallback-item-name");
        sprite.relocate(Math.floor(x),Math.floor(Math.min(y,playableHeight-objectHeight-8)));
        double rightSpace=width-8-(x+objectWidth+10), leftSpace=x-18;
        double lx;
        if(rightSpace>=170) {labelWidth=Math.min(labelWidth,rightSpace);lx=x+objectWidth+10;}
        else if(leftSpace>=170) {labelWidth=Math.min(labelWidth,leftSpace);lx=x-10-labelWidth;}
        else {lx=clamp(x+(objectWidth-labelWidth)/2,8,width-labelWidth-8);y+=objectHeight+8;}
        double h=name.prefHeight(labelWidth);
        double ly=clamp(y+(objectHeight-h)/2,8,playableHeight-h-8);
        name.resizeRelocate(Math.floor(lx),Math.floor(ly),Math.ceil(labelWidth),Math.ceil(h));
    }
    /** Small square corner marks stay distinct from Shield's mint silhouette. No image work per frame. */
    void showMutationCue(boolean visible) {
        mutationCue.setVisible(visible);if(!visible)return;
        var bounds=objectBounds();double w=Math.ceil(bounds.getWidth()+12),h=Math.ceil(bounds.getHeight()+12);
        mutationCue.setWidth(w);mutationCue.setHeight(h);mutationCue.relocate(Math.floor(bounds.getMinX()-6),Math.floor(bounds.getMinY()-6));
        var g=mutationCue.getGraphicsContext2D();g.clearRect(0,0,w,h);
        for(int corner=0;corner<4;corner++) {
            boolean right=corner%2==1,bottom=corner>=2;double x=right?w-3:0,y=bottom?h-3:0;
            g.setFill(javafx.scene.paint.Color.web("#0b1a29"));g.fillRect(right?w-14:0,y,14,3);g.fillRect(x,bottom?h-14:0,3,14);
            g.setFill(javafx.scene.paint.Color.web("#ffb39d"));g.fillRect(right?w-12:1,bottom?h-3:1,11,2);g.fillRect(right?w-3:1,bottom?h-12:1,2,11);
            g.setFill(javafx.scene.paint.Color.web("#fff1cf"));g.fillRect(right?w-5:3,bottom?h-5:3,2,2);
        }
    }
    private static double clamp(double value,double low,double high){return Math.max(low,Math.min(value,high));}
    /** Read-only rendered bounds for decorative effects; logical movement is unchanged. */
    javafx.geometry.Bounds objectBounds() {return sprite==null?name.getBoundsInParent():sprite.getBoundsInParent();}
    javafx.geometry.Bounds nameBounds() {return name.getBoundsInParent();}
}
