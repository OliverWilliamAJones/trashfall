package org.binfinite.trashfall.fx;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import org.binfinite.trashfall.engine.GameEngine;
import org.binfinite.trashfall.model.GameState;
import java.util.Set;

/** Translates input and time only. Sorting, scoring and transitions belong to GameEngine. */
public final class GameController {
    private static final Set<KeyCode> CONTROLS = Set.of(KeyCode.LEFT, KeyCode.RIGHT, KeyCode.A,
        KeyCode.D, KeyCode.ENTER, KeyCode.SPACE, KeyCode.DOWN, KeyCode.S, KeyCode.ESCAPE);
    private final GameEngine game;
    private final GameScreen screen;
    private final FreshKeys keys = new FreshKeys();
    private final AnimationTimer timer;
    private long previousFrame;
    private boolean focused;
    private GameState previousState;
    private long navigation;
    private final org.binfinite.trashfall.audio.SoundEvents sounds;

    public GameController(GameEngine game, GameScreen screen, Scene scene, Stage stage) {
        this.game = game;
        this.screen = screen;focused=stage.isFocused();
        previousState = game.getState();sounds=new org.binfinite.trashfall.audio.SoundEvents(screen.audioService());navigation=screen.navigationVersion();
        screen.setActionHandler(this::perform);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::pressed);
        scene.addEventFilter(KeyEvent.KEY_RELEASED, event -> keys.release(event.getCode()));
        stage.focusedProperty().addListener((observable, oldValue, newValue) -> {
            focused = newValue;
            previousFrame = 0;
            keys.screenChanged();
            if (!focused) {game.pause();screen.stopAudio();}
            refresh();
        });
        timer = new AnimationTimer() {
            @Override public void handle(long now) {
                double elapsed = previousFrame == 0 ? 0 : (now - previousFrame) / 1_000_000_000.0;
                previousFrame = now;
                // A stalled window must not suddenly punish the player on the next frame.
                if (focused && elapsed <= 0.25) { if(!screen.isStoryActive())game.update(elapsed); screen.advancePresentation(elapsed); }
                refresh();
            }
        };
    }
    private void pressed(KeyEvent event) {
        KeyCode key = event.getCode();
        if(screen.isStoryActive() && (CONTROLS.contains(key)||key==KeyCode.ENTER)) {
            boolean fresh=keys.press(key);
            if((key==KeyCode.SPACE || key==KeyCode.ENTER) && StoryView.interactive(screen.getScene().getFocusOwner()) && fresh){
                if(key==KeyCode.ENTER && screen.getScene().getFocusOwner() instanceof javafx.scene.control.ButtonBase button){event.consume();button.fire();}
                return;
            }
            event.consume();if(fresh && focused){if(key==KeyCode.SPACE || key==KeyCode.ENTER)perform(screen::storyNext);else if(key==KeyCode.ESCAPE)perform(screen::storySkip);refresh();}return;
        }
        if (!CONTROLS.contains(key)) return;
        boolean fresh = keys.press(key);
        // Let Space activate focused menu buttons, but never let repeats activate them.
        if (game.getState() != GameState.RUNNING && game.getState() != GameState.FEEDBACK && game.getState()!=GameState.CHALLENGE && key != KeyCode.ESCAPE && fresh) return;
        event.consume();
        if (!fresh || !focused) return;
        var before=game.getState();
        switch (key) {
            case LEFT, A -> game.moveLeft();
            case RIGHT, D -> game.moveRight();
            case SPACE, DOWN, S -> {if(game.getState()==GameState.RUNNING)screen.playSound("hard-drop");game.hardDrop();}
            case ESCAPE -> screen.escape();
            default -> { }
        }
        refresh();
        if(before!=game.getState() && (before==GameState.PAUSED || game.getState()==GameState.PAUSED))screen.playSound(game.getState()==GameState.PAUSED?"pause":"resume");
    }
    private void perform(Runnable action) {
        keys.screenChanged();
        previousFrame = 0;
        var before=game.getState();action.run();
        refresh();
        if(before!=game.getState() && (before==GameState.PAUSED || game.getState()==GameState.PAUSED))screen.playSound(game.getState()==GameState.PAUSED?"pause":"resume");
        if (game.getState() == GameState.RUNNING) screen.requestFocus();
    }
    private void refresh() {
        sounds.observe(game);
        if(navigation!=screen.navigationVersion()){keys.screenChanged();previousFrame=0;navigation=screen.navigationVersion();}
        if (previousState != game.getState()) {
            keys.screenChanged(); previousFrame = 0; previousState = game.getState();
        }
        screen.render();
    }
    public void start() { timer.start(); screen.render(); }
    public void stop() { timer.stop(); screen.disposeEffects(); }
}
