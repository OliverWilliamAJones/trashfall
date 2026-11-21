package org.binfinite.trashfall.fx;
import javafx.geometry.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.binfinite.trashfall.model.*;
import java.util.function.Consumer;

/** Encountered-only local view; the same instance retains scroll/focus during replay. */
final class StoryRecap extends BorderPane {
    private final ScrollPane scroll;
    private final GridPane grid=new GridPane();
    private Button focus;
    StoryRecap(ProgressProfile profile,AssetManager assets,Consumer<String> replay,Runnable back){
        setMaxWidth(1320);getStyleClass().add("menu-page");setId("story-recap");
        var heading=new VBox(4,MenuViews.text("TrashFall","brand-label"),MenuViews.text("Story Recap","page-title"));setTop(heading);
        grid.setId("recap-grid");grid.setHgap(18);grid.setVgap(18);grid.setMaxWidth(1280);grid.setMinWidth(0);
        int index=0;
        for(var scene:StoryCatalog.all()){
            long count=scene.lines().stream().filter(l->profile.story().encountered().contains(l.id())).count();if(count==0)continue;
            String theme=switch(scene.location()){case "shopping-mall"->"mall";case "city-streets"->"city";default->scene.location();};
            var play=new Button("Replay");play.getStyleClass().add("secondary");play.setAccessibleText("Replay "+scene.title());play.setOnAction(e->{focus=play;replay.accept(scene.id());});
            var title=MenuViews.text(scene.title(),"card-heading");
            var card=new VBox(8,banner(theme,assets),title);card.getStyleClass().addAll("learning-card","recap-card");card.setUserData(scene.id());card.setMinWidth(0);card.setMinHeight(230);card.setMaxWidth(420);
            if(count<scene.lines().size())card.getChildren().add(MenuViews.text(count+" / "+scene.lines().size()+" lines","recap-partial"));
            card.getChildren().add(play);grid.getChildren().add(card);GridPane.setConstraints(card,index++,0);
        }
        var body=new StackPane(grid);body.setPadding(new Insets(18));body.setAlignment(Pos.TOP_CENTER);body.setMinWidth(0);
        if(grid.getChildren().isEmpty())body.getChildren().setAll(MenuViews.text("Start a game to meet the Scrap Showman. Your story scenes will appear here.","paragraph"));
        scroll=new ScrollPane(body);scroll.setFitToWidth(true);scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);setCenter(scroll);BorderPane.setMargin(scroll,new Insets(14,0,14,0));
        scroll.viewportBoundsProperty().addListener((o,a,b)->reflow(b.getWidth()-36));
        var close=BackNavigation.mark(new Button("Back"));close.getStyleClass().add("secondary");close.setOnAction(e->back.run());focus=close;
        var footer=new HBox(close);footer.getStyleClass().add("action-bar");setBottom(footer);reflow(0);
    }
    static int columns(double width){return width>=872?3:width>=576?2:1;}
    private void reflow(double width){
        int columns=columns(Math.min(1280,width));if(grid.getColumnConstraints().size()==columns)return;
        grid.getColumnConstraints().clear();for(int i=0;i<columns;i++){var c=new ColumnConstraints();c.setPercentWidth(100.0/columns);grid.getColumnConstraints().add(c);}
        for(int i=0;i<grid.getChildren().size();i++)GridPane.setConstraints(grid.getChildren().get(i),i%columns,i/columns);
    }
    void restoreFocus(){focus.requestFocus();}
    private static Pane banner(String theme,AssetManager assets){
        var canvas=new Canvas();canvas.setManaged(false);
        return new Pane(canvas){
            {setMinWidth(0);setMinHeight(106);setPrefHeight(106);setMaxHeight(106);}
            @Override protected void layoutChildren(){double w=getWidth();canvas.setWidth(w);canvas.setHeight(106);var g=canvas.getGraphicsContext2D();g.clearRect(0,0,w,106);g.setImageSmoothing(false);
                assets.image("/assets/backgrounds/"+theme+".png").ifPresent(im->{double scale=Math.max(w/im.getWidth(),106/im.getHeight());double iw=im.getWidth()*scale,ih=im.getHeight()*scale;g.save();g.beginPath();g.rect(0,0,w,106);g.clip();g.drawImage(im,Math.floor((w-iw)/2),Math.floor((106-ih)/2),iw,ih);g.restore();});
            }
        };
    }
}
