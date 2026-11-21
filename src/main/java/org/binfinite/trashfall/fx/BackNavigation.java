package org.binfinite.trashfall.fx;
import javafx.scene.*;
import javafx.scene.control.Button;

/** Escape activates the actual visible Back control, preserving its one authoritative callback. */
final class BackNavigation {
    private static final Object KEY=new Object();
    private BackNavigation() { }
    static Button mark(Button button){button.getProperties().put(KEY,true);return button;}
    static Button find(Node root){
        if(root==null || !root.isVisible() || root.isDisabled())return null;
        if(root instanceof Button b && b.getProperties().containsKey(KEY))return b;
        if(root instanceof Parent parent)for(Node child:parent.getChildrenUnmodifiable()){var found=find(child);if(found!=null)return found;}
        return null;
    }
}
