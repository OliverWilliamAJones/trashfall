package org.binfinite.trashfall.fx;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.binfinite.trashfall.engine.GameEngine;
import java.util.function.Consumer;

/** Home-only confirmation UI; repositories and authoritative records remain in the engine. */
final class SettingsPanel extends StackPane {
    private final GameEngine game;
    private final Consumer<Runnable> actions;
    private final Runnable close,progressReset;
    private final VBox panel=new VBox(14);
    private Button focusTarget;
    private boolean confirming;
    SettingsPanel(GameEngine game,Consumer<Runnable> actions,Runnable close,Runnable progressReset) {
        this.game=game;this.actions=actions;this.close=close;this.progressReset=progressReset;
        getStyleClass().add("gameplay-overlay");setId("settings-modal");
        panel.getStyleClass().add("overlay-panel");panel.setMaxSize(620,USE_PREF_SIZE);panel.setAlignment(Pos.CENTER);
        getChildren().add(panel);showMain("");
    }
    private Button button(String text,Runnable action,boolean primary) {
        Button b=new Button(text);b.getStyleClass().add(primary?"primary":"secondary");b.setOnAction(e->actions.accept(action));return b;
    }
    private void showMain(String status) {
        confirming=false;
        Button done=button("Close",close,false);focusTarget=done;
        panel.getChildren().setAll(MenuViews.text("Settings","title"),
            MenuViews.text(game.isDeveloperMode()?"Developer profile · separate local files":"Local player profile","eyebrow"),
            button("Reset Progress",()->confirm(true),false),button("Clear High Scores",()->confirm(false),false));
        if(!status.isEmpty())panel.getChildren().add(MenuViews.text(status,"paragraph"));
        panel.getChildren().add(done);focusDefault();
    }
    private void confirm(boolean progress) {
        confirming=true;
        Button cancel=button("Cancel",()->showMain(""),false);cancel.setCancelButton(true);focusTarget=cancel;
        Button apply=button(progress?"Confirm reset":"Confirm clear",()->{},true);
        apply.setOnAction(e->actions.accept(()->{
            apply.setDisable(true); // Removed/disabled confirmation cannot execute twice.
            boolean saved=progress?game.resetProgress():game.clearHighScores();
            if(saved && progress)progressReset.run();
            showMain(saved?(progress?"Progress reset. High scores kept.":"High scores cleared. Progress kept.")
                :"Could not save the change. Records were retained or reloaded. Check file access.");
        }));
        String changes=progress
            ? "Clear completed levels, saved unlocks, cleanup review access and first-use challenge tips. First-clear celebrations can occur again. High scores stay. "
                +(game.isDeveloperMode()?"Developer access still bypasses locks.":"Level 1 becomes available; Levels 2–5 and Infinite lock.")
            : "Clear all level, campaign and Infinite high scores and Best values. Completed levels, unlocks and cleanup review access stay.";
        panel.getChildren().setAll(MenuViews.text(progress?"Reset Progress?":"Clear High Scores?","title"),
            MenuViews.text(game.isDeveloperMode()?"Developer profile only":"Local player profile only","eyebrow"),
            MenuViews.text(changes,"paragraph"),cancel,apply);
        focusDefault();
    }
    void focusDefault() {if(focusTarget!=null){applyCss();layout();focusTarget.requestFocus();}}
    void cancelOrClose() {if(confirming)showMain("");else close.run();}
}
