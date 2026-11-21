package org.binfinite.trashfall.fx;

import javafx.geometry.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.binfinite.trashfall.engine.StorySession;
import org.binfinite.trashfall.model.*;
import org.binfinite.trashfall.audio.AudioService;
import java.util.function.Consumer;

/** A stationary full-cell portrait above a flexible dialogue box. No gameplay clock starts here. */
final class StoryView extends BorderPane {
    private final StorySession session;
    private final AssetManager assets;
    private final AudioService audio;
    private final Label words=MenuViews.text("","story-words"),position=MenuViews.text("","muted");
    private final Portrait portrait=new Portrait();
    private int line;
    private boolean defeat;
    StoryView(StorySession session,AssetManager assets,AudioService audio,Consumer<Runnable> actions){
        this.session=session;this.assets=assets;this.audio=audio;getStyleClass().add("story-view");setId("story-view");
        Button next=new Button("Next"),skip=new Button("Skip Scene");next.getStyleClass().add("primary");skip.getStyleClass().add("secondary");
        next.setId("story-next");skip.setId("story-skip");next.setOnAction(e->actions.accept(()->{session.next();refresh();}));skip.setOnAction(e->actions.accept(()->{session.skip();refresh();}));
        var controls=new FlowPane(12,8,next,skip);controls.setAlignment(Pos.CENTER_LEFT);
        var box=new VBox(10,MenuViews.text("The Scrap Showman","card-heading"),words,position,controls);box.getStyleClass().add("learning-card");box.setMaxWidth(1080);
        words.setMinHeight(76);words.setMaxWidth(960);var bottom=new StackPane(box);bottom.setPadding(new Insets(12));setBottom(bottom);setCenter(portrait);
        audio.stopAll();audio.play("monster-enter");refresh();next.requestFocus();
    }
    void advance(double seconds){session.update(seconds);refresh();}
    private void refresh(){
        var s=session.snapshot();if(s.complete())return;
        if(line!=0 && line!=s.line())audio.play("dialogue-next");line=s.line();
        if(s.defeat() && !defeat){audio.stopAll();audio.play("monster-defeat");}defeat=s.defeat();
        words.setText(s.defeat()?s.fullText():s.text());position.setText(s.defeat()?"":"Line "+s.line()+" / "+s.count()+" · Enter / Space: reveal or advance");
        lookup("#story-next").setDisable(s.defeat());lookup("#story-skip").setDisable(s.defeat());portrait.draw();
    }
    private final class Portrait extends Pane {
        final Canvas canvas=new Canvas();Portrait(){getChildren().add(canvas);setMinHeight(80);}
        @Override protected void layoutChildren(){draw();}
        void draw(){
            double w=getWidth(),h=getHeight();if(w<=0||h<=0)return;canvas.setWidth(w);canvas.setHeight(h);var g=canvas.getGraphicsContext2D();
            var s=session.snapshot();String location=StoryCatalog.scene(s.scene()).location();String theme=switch(location){case "shopping-mall"->"mall";case "city-streets"->"city";default->location;};
            SceneScenery.paint(g,w,h,theme,assets,s.scene().equals("ending")?4:0);g.setFill(javafx.scene.paint.Color.web("#081b29",.28));g.fillRect(0,0,w,h);
            String frame=s.defeat()?ShowmanFrames.frame("defeat",s.defeatFraction()):s.pose();double fit=Math.min((w-24)/160,(h-8)/160);double scale=fit>=1?Math.floor(Math.min(3,fit)):fit;double size=160*scale;
            assets.image(ShowmanFrames.path(frame)).ifPresent(image->{g.setImageSmoothing(false);g.drawImage(image,Math.floor((w-size)/2),Math.floor((h-size)/2),size,size);});
        }
    }
}
