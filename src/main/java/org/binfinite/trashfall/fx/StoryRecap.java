package org.binfinite.trashfall.fx;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.binfinite.trashfall.model.*;
import java.util.function.Consumer;

final class StoryRecap {
    private StoryRecap() { }
    static Node create(ProgressProfile profile,AssetManager assets,Consumer<String> replay,Runnable back){
        var body=new VBox(14,MenuViews.text("Story Recap","title"));body.getStyleClass().add("reading-panel");
        if(profile.story().encountered().isEmpty())body.getChildren().add(MenuViews.text("Your story starts when you choose Start Game. Come back to revisit the lines you've seen.","paragraph"));
        for(var scene:StoryCatalog.all()){
            long count=scene.lines().stream().filter(l->profile.story().encountered().contains(l.id())).count();
            if(count==0){var locked=new VBox(MenuViews.text("Not encountered yet","muted"));locked.getStyleClass().add("help-card");body.getChildren().add(locked);continue;}
            String theme=switch(scene.location()){case "shopping-mall"->"mall";case "city-streets"->"city";default->scene.location();};
            var thumbnail=assets.image("/assets/backgrounds/"+theme+".png").map(im->{var v=new javafx.scene.image.ImageView(im);v.setFitWidth(160);v.setFitHeight(90);v.setSmooth(false);v.setPreserveRatio(true);return v;}).orElse(null);
            var play=new Button("Replay");play.getStyleClass().add("secondary");play.setOnAction(e->replay.accept(scene.id()));
            var card=new VBox(8,MenuViews.text(scene.title(),"card-heading"),MenuViews.text(count==scene.lines().size()?"Seen":"Partly viewed · "+count+" / "+scene.lines().size()+" lines","muted"),play);
            if(thumbnail!=null)card.getChildren().addFirst(thumbnail);card.getStyleClass().add("help-card");body.getChildren().add(card);
        }
        var scroll=new ScrollPane(body);scroll.setFitToWidth(true);scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);var page=new BorderPane(scroll);
        var close=new Button("Back");close.getStyleClass().add("secondary");close.setOnAction(e->back.run());page.setBottom(close);return page;
    }
}
