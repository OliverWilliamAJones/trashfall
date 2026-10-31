package org.binfinite.trashfall.fx;

import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import org.binfinite.trashfall.model.ItemView;

/** One mouse-transparent presentation of an item. Coordinates never flow back to the engine. */
final class FallingItemView extends Pane {
    private final AssetManager assets;
    private final Label name = new Label();
    private ImageView sprite;
    private String id;
    FallingItemView(AssetManager assets) {
        this.assets=assets;setMouseTransparent(true);setManaged(false);
        name.getStyleClass().add("floating-item-name");name.setWrapText(true);
        name.setManaged(false);name.setMouseTransparent(true);getChildren().add(name);
        getStyleClass().add("falling-item-view");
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
    private static double clamp(double value,double low,double high){return Math.max(low,Math.min(value,high));}
    /** Read-only rendered bounds for decorative effects; logical movement is unchanged. */
    javafx.geometry.Bounds objectBounds() {return sprite==null?name.getBoundsInParent():sprite.getBoundsInParent();}
    javafx.geometry.Bounds nameBounds() {return name.getBoundsInParent();}
}
