package org.binfinite.trashfall.fx;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.*;
import org.binfinite.trashfall.model.*;

/** Shared reading components; these never change gameplay or tutorial acknowledgement. */
final class TeachingViews {
    private TeachingViews() { }
    static VBox bullets(String... points) {
        VBox rows = new VBox(10);
        for (String point : points) {
            var copy = MenuViews.text(point, "paragraph"); copy.setMinWidth(0);
            HBox.setHgrow(copy, Priority.ALWAYS);
            var row = new HBox(10, MenuViews.text("•", "paragraph"), copy);
            row.setAlignment(Pos.TOP_LEFT); rows.getChildren().add(row);
        }
        return rows;
    }
    static String challengeTitle(ChallengeType type) {
        return type == ChallengeType.MUTATION ? "Watch the Mutation Line" : "Keep an eye on the bins";
    }
    static VBox challenge(ChallengeType type, AssetManager assets) {
        boolean mutation = type == ChallengeType.MUTATION;
        var card = new VBox(12, assets.icon(mutation ? "mutation-core" : "shuffle-arrows", type.label()),
                bullets(mutation ? new String[]{
                    "Drop before the red line to keep this item.",
                    "Let it cross and it changes. Check its new name before choosing a bin.",
                    "The counter shows how many correct sorts are left."
                } : new String[]{
                    "The bins move to new lanes. Their labels move with them.",
                    "Match the item to the bin's current position.",
                    "When the counter ends, the bins return to normal."
                }),
                MenuViews.text("Appears in " + (mutation ? "Mall" : "Beach") + ", City and Infinite. Play pauses while the challenge sets up and ends.", "muted"));
        if (mutation) card.getChildren().add(MenuViews.text("This item-changing effect is an arcade rule.", "muted"));
        return card;
    }
    static Node review(Mistake mistake, AssetManager assets) {
        var lesson = ItemLessons.forId(mistake.itemId());
        var portrait = new VBox(10, image(assets, "/assets/trash/" + mistake.itemId() + ".png", 104),
                MenuViews.text(mistake.itemName(), "card-heading"));
        portrait.setMinWidth(0); portrait.setAlignment(Pos.TOP_CENTER);
        var comparison = new GridPane(); comparison.setHgap(16); comparison.setVgap(8);
        for (int i=0;i<2;i++) { var c=new ColumnConstraints();c.setPercentWidth(50);comparison.getColumnConstraints().add(c); }
        comparison.add(bin("You chose", mistake.selectedCategory(), assets),0,0);
        comparison.add(bin("Correct bin", mistake.correctCategory(), assets),1,0);
        var copy = new VBox(12, comparison, MenuViews.text("Why", "card-heading"),
                MenuViews.text(lesson.why(), "paragraph")); copy.setMinWidth(0);
        lesson.hazardSafetyTip().ifPresent(tip -> {
            var safety = new VBox(6, MenuViews.text("Handle safely", "card-heading"), MenuViews.text(tip,"paragraph"));
            safety.getStyleClass().add("safety-strip");copy.getChildren().add(safety);
        });
        if (mistake.shieldProtected()) copy.getChildren().add(MenuViews.text("Shield protected your heart. The sorting lesson still counts.", "muted"));
        var card = new GridPane();card.getStyleClass().addAll("learning-card", "review-lesson");card.setHgap(24);card.setVgap(16);
        card.setMaxWidth(1050);card.getChildren().addAll(portrait,copy);
        Runnable reflow=()-> {
            boolean wide=card.getWidth()>=900;card.getColumnConstraints().clear();
            var a=new ColumnConstraints();a.setPercentWidth(wide?25:100);card.getColumnConstraints().add(a);
            if(wide){var b=new ColumnConstraints();b.setPercentWidth(75);card.getColumnConstraints().add(b);}
            GridPane.setConstraints(portrait,0,0);GridPane.setConstraints(copy,wide?1:0,wide?0:1);
            GridPane.setValignment(portrait,javafx.geometry.VPos.TOP);
        };card.widthProperty().addListener(o->reflow.run());reflow.run();return card;
    }
    private static Node bin(String title, WasteType type, AssetManager assets) {
        var name=MenuViews.text(type.getLabel(),"paragraph");name.setMinWidth(0);HBox.setHgrow(name,Priority.ALWAYS);
        var row=new HBox(8,image(assets,"/assets/bins/"+new String[]{"green","blue","gray","amber"}[type.ordinal()]+".png",40),name);
        row.setAlignment(Pos.CENTER_LEFT);return new VBox(6,MenuViews.text(title,"eyebrow"),row);
    }
    static Node image(AssetManager assets,String path,double size) {
        var slot=new StackPane();slot.setMinSize(size,size);slot.setPrefSize(size,size);slot.setMaxSize(size,size);
        assets.sprite(path,size,size).ifPresent(slot.getChildren()::add);return slot;
    }
}
