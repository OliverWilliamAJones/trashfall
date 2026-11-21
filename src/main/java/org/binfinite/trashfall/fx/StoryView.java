package org.binfinite.trashfall.fx;

import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import org.binfinite.trashfall.engine.*;
import org.binfinite.trashfall.model.*;
import org.binfinite.trashfall.audio.AudioService;
import java.util.function.Consumer;

/** Shared action routing and full-cell portrait; the cinematic has its own isolated visual layer. */
final class StoryView extends StackPane {
    private final StorySession session;
    private final AssetManager assets;
    private final AudioService audio;
    private final BorderPane ordinary=new BorderPane();
    private final Label words=MenuViews.text("","story-words"),position=MenuViews.text("","story-position");
    private final Portrait portrait=new Portrait();
    private final Canvas finale=new Canvas();
    private final Button previous=new Button("Previous"),skip=new Button("Skip Scene");
    private WritableImage departing;
    private double initialX,initialY,initialSize;
    private int line;
    private double lastFinaleTime;
    private boolean defeat,soundHandled;
    StoryView(StorySession session,AssetManager assets,AudioService audio,Consumer<Runnable> actions){
        this.session=session;this.assets=assets;this.audio=audio;getStyleClass().add("story-view");setId("story-view");
        previous.getStyleClass().add("secondary");skip.getStyleClass().add("secondary");
        previous.setId("story-previous");skip.setId("story-skip");previous.setOnAction(e->actions.accept(()->{session.previous();refresh();}));skip.setOnAction(e->actions.accept(()->{session.skip();refresh();}));
        var buttons=new FlowPane(12,8,previous,skip);buttons.setAlignment(Pos.CENTER_RIGHT);
        var right=new VBox(8,position,buttons);right.setAlignment(Pos.CENTER_RIGHT);right.setMaxWidth(Double.MAX_VALUE);
        var box=new VBox(10,MenuViews.text("The Scrap Showman","card-heading"),words,right);box.getStyleClass().add("learning-card");box.setMaxWidth(1080);
        words.setMinHeight(USE_PREF_SIZE);words.setMaxWidth(Double.MAX_VALUE);var bottom=new StackPane(box);bottom.setPadding(new Insets(12));ordinary.setBottom(bottom);ordinary.setCenter(portrait);
        finale.setManaged(false);finale.setMouseTransparent(true);finale.setVisible(false);getChildren().addAll(ordinary,finale);
        addEventFilter(MouseEvent.MOUSE_CLICKED,e->{
            // Button actions fire on release. Previous may become disabled before JavaFX
            // repicks MOUSE_CLICKED, so protect its bounds as well as the target ancestry.
            boolean onControl=previous.localToScene(previous.getBoundsInLocal()).contains(e.getSceneX(),e.getSceneY())
                || skip.localToScene(skip.getBoundsInLocal()).contains(e.getSceneX(),e.getSceneY());
            if(e.getButton()!=MouseButton.PRIMARY || !e.isStillSincePress() || e.getClickCount()!=1 || interactive(e.getTarget()) || onControl)return;
            e.consume();actions.accept(()->{session.next();refresh();});
        });
        audio.stopAll();audio.play("monster-enter");setFocusTraversable(true);refresh();
    }
    static boolean interactive(Object target){
        for(Node n=target instanceof Node node?node:null;n!=null;n=n.getParent())
            if(n instanceof ButtonBase || n instanceof Slider || n instanceof ScrollBar || n instanceof TextInputControl || n instanceof ComboBoxBase<?>)return true;
        return false;
    }
    void advance(double seconds){session.update(seconds);refresh();}
    @Override protected void layoutChildren(){
        pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("compact"),getWidth()<950 || getHeight()<720);
        applyCss();super.layoutChildren();if(defeat)drawFinale();
    }
    private void refresh(){
        var s=session.snapshot();if(s.complete())return;
        if(line!=0 && line!=s.line())audio.play("dialogue-next");line=s.line();
        if(s.defeat() && !defeat){
            audio.stopAll();portrait.hideActor=true;portrait.draw();ordinary.applyCss();ordinary.layout();
            double size=portrait.size();var point=sceneToLocal(portrait.localToScene((portrait.getWidth()-size)/2,(portrait.getHeight()-size)/2));
            initialX=point.getX()/Math.max(1,getWidth());initialY=point.getY()/Math.max(1,getHeight());initialSize=size/Math.max(1,getHeight());
            if(ordinary.getWidth()>0 && ordinary.getHeight()>0){
                var capture=new javafx.scene.SnapshotParameters();capture.setFill(Color.web("#081b29"));
                departing=ordinary.snapshot(capture,null);
            }
            ordinary.setVisible(false);ordinary.setManaged(false);finale.setVisible(true);defeat=true;
        }
        if(s.defeat()){
            double now=s.finale().elapsed();
            if(!soundHandled && now>=StoryFinale.SOUND_AT){soundHandled=true;if(lastFinaleTime<StoryFinale.SOUND_AT && now-StoryFinale.SOUND_AT<.25)audio.play("monster-defeat");}
            lastFinaleTime=now;drawFinale();return;
        }
        words.setText(s.text());position.setText("Line "+s.line()+" / "+s.count()+" · Click anywhere · Enter / Space to continue");
        previous.setDisable(s.line()==1);portrait.draw();
    }
    private void drawFinale(){
        double w=getWidth(),h=getHeight();if(w<=0||h<=0)return;finale.setWidth(w);finale.setHeight(h);var g=finale.getGraphicsContext2D();
        g.setImageSmoothing(false);g.setFill(Color.web("#081b29"));g.fillRect(0,0,w,h);var f=session.snapshot().finale();
        if(f.phase()==StoryFinale.Phase.WIPE && departing!=null){
            g.save();g.beginPath();for(int row=0;row<12;row++)for(int col=0;col<24;col++)
                if(((row*24+col)*137)%288>=f.fraction()*288)g.rect(Math.floor(col*w/24),Math.floor(row*h/12),Math.ceil(w/24)+1,Math.ceil(h/12)+1);
            g.clip();g.drawImage(departing,0,0,w,h);g.restore();
        }
        double target=Math.floor(Math.min(w*.9,h*.82)/8)*8;
        double steps=f.phase()==StoryFinale.Phase.WIPE?0:f.phase()==StoryFinale.Phase.ENLARGE?Math.floor(f.fraction()*8)/8:1;
        double size=Math.rint(initialSize*h+(target-initialSize*h)*steps),x=Math.rint(initialX*w+((w-target)/2-initialX*w)*steps),y=Math.rint(initialY*h+((h-target)/2-initialY*h)*steps);
        assets.image(ShowmanFrames.path(f.frame())).ifPresent(im->g.drawImage(im,x,y,size,size));
    }
    private final class Portrait extends Pane {
        final Canvas canvas=new Canvas();boolean hideActor;
        Portrait(){canvas.setManaged(false);getChildren().add(canvas);setMinHeight(80);setMinWidth(0);}
        @Override protected void layoutChildren(){draw();}
        double size(){double fit=Math.min((getWidth()-24)/160,(getHeight()-8)/160);return 160*(fit>=1?Math.floor(Math.min(3,fit)):Math.max(0,fit));}
        void draw(){
            double w=getWidth(),h=getHeight();if(w<=0||h<=0)return;canvas.setWidth(w);canvas.setHeight(h);var g=canvas.getGraphicsContext2D();
            var s=session.snapshot();String location=StoryCatalog.scene(s.scene()).location();String theme=switch(location){case "shopping-mall"->"mall";case "city-streets"->"city";default->location;};
            SceneScenery.paint(g,w,h,theme,assets,s.scene().equals("ending")?4:0);g.setFill(Color.web("#081b29",.28));g.fillRect(0,0,w,h);
            double size=size();if(!hideActor)assets.image(ShowmanFrames.path(s.pose())).ifPresent(im->{g.setImageSmoothing(false);g.drawImage(im,Math.floor((w-size)/2),Math.floor((h-size)/2),size,size);});
        }
    }
}
