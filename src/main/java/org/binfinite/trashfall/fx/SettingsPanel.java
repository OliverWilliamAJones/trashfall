package org.binfinite.trashfall.fx;

import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.binfinite.trashfall.engine.GameEngine;
import java.util.function.Consumer;

/** Home-only confirmation UI; repositories and authoritative records remain in the engine. */
final class SettingsPanel extends StackPane {
    private final GameEngine game;
    private final Consumer<Runnable> actions;
    private final Runnable close,progressReset;
    private final BorderPane panel=new BorderPane();
    private Button focusTarget;
    private boolean confirming;
    private final org.binfinite.trashfall.audio.AudioService audio;
    private final org.binfinite.trashfall.audio.AudioPreferencesRepository preferences;
    private org.binfinite.trashfall.audio.AudioPreferences soundPreferences;
    private final Consumer<org.binfinite.trashfall.audio.AudioPreferences> soundChanged;
    SettingsPanel(GameEngine game,Consumer<Runnable> actions,Runnable close,Runnable progressReset) {
        this(game,actions,close,progressReset,org.binfinite.trashfall.audio.AudioService.silent(),null,org.binfinite.trashfall.audio.AudioPreferences.defaults(),p->{});
    }
    SettingsPanel(GameEngine game,Consumer<Runnable> actions,Runnable close,Runnable progressReset,org.binfinite.trashfall.audio.AudioService audio,org.binfinite.trashfall.audio.AudioPreferencesRepository preferences,org.binfinite.trashfall.audio.AudioPreferences soundPreferences,Consumer<org.binfinite.trashfall.audio.AudioPreferences> soundChanged) {
        this.audio=audio;this.preferences=preferences;this.soundPreferences=soundPreferences;this.soundChanged=soundChanged;
        this.game=game;this.actions=actions;this.close=close;this.progressReset=progressReset;
        getStyleClass().add("gameplay-overlay");setId("settings-modal");setPadding(new Insets(12));
        panel.getStyleClass().addAll("overlay-panel","settings-panel");panel.setMaxSize(720,650);getChildren().add(panel);showMain("");
    }
    private Button button(String text,Runnable action,boolean primary) {
        Button b=new Button(text);b.getStyleClass().add(primary?"primary":"secondary");b.setOnAction(e->actions.accept(action));return b;
    }
    private void header(String title){var head=new VBox(4,MenuViews.text(title,"title"),MenuViews.text(game.isDeveloperMode()?"Developer profile · separate local files":"Local player profile","eyebrow"));head.setAlignment(Pos.CENTER);head.setPadding(new Insets(0,0,12,0));panel.setTop(head);}
    private void middle(VBox content){var scroll=new ScrollPane(content);scroll.setFitToWidth(true);scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);content.setFillWidth(true);panel.setCenter(scroll);}
    private void footer(String status,Button...buttons){var controls=new FlowPane(12,8,buttons);controls.setAlignment(Pos.CENTER_RIGHT);var box=new VBox(6,MenuViews.text(status,"muted"),controls);box.getStyleClass().add("settings-footer");panel.setBottom(box);}
    private VBox progressRow(String title,String description,Runnable action){var row=new VBox(8,MenuViews.text(description,"paragraph"),button(title,action,false));row.getStyleClass().add("settings-section");return row;}
    private void showMain(String status) {
        confirming=false;header("Settings");Button done=button("Close",close,false);focusTarget=done;
        var sound=new AudioSettings(audio,preferences,soundPreferences,p->{this.soundPreferences=p;soundChanged.accept(p);});
        var progress=new VBox(10,MenuViews.text("Progress","card-heading"),progressRow("Reset Progress","Restart levels, tutorials and story. Keep high scores and sound.",()->confirm(true)),progressRow("Clear High Scores","Clear Best scores. Keep progress and sound.",()->confirm(false)));
        middle(new VBox(14,sound,progress));footer(status,done);focusDefault();
    }
    private void confirm(boolean progress) {
        confirming=true;header(progress?"Reset Progress?":"Clear High Scores?");
        Button cancel=button("Cancel",()->showMain(""),false);cancel.setCancelButton(true);focusTarget=cancel;
        Button apply=button(progress?"Confirm reset":"Confirm clear",()->{},true);
        apply.setOnAction(e->actions.accept(()->{
            apply.setDisable(true);
            boolean saved=progress?game.resetProgress():game.clearHighScores();
            if(saved){audio.stopAll();audio.play("settings-reset");if(progress)progressReset.run();}
            showMain(saved?(progress?"Progress reset. High scores kept.":"High scores cleared. Progress kept."):"Could not save the change. Records were retained or reloaded. Check file access.");
        }));
        var content=new VBox(12);content.getStyleClass().add("settings-section");
        String[] points=progress?new String[]{"• Clear levels, unlocks, tutorials and story history.","• Cleanup reviews and first-clear celebrations reset.","• Keep high scores and sound settings.",game.isDeveloperMode()?"• Developer access still bypasses locks.":"• Level 1 stays available; other modes lock."}:new String[]{"• Clear level, campaign and Infinite Best scores.","• Keep levels, unlocks, tutorials and story history.","• Keep cleanup reviews and sound settings."};
        for(String point:points)content.getChildren().add(MenuViews.text(point,"paragraph"));middle(content);footer("Only this profile is affected.",cancel,apply);focusDefault();
    }
    void focusDefault(){if(focusTarget!=null){applyCss();layout();focusTarget.requestFocus();}}
    void cancelOrClose(){if(confirming)showMain("");else close.run();}
}
