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
        KeyCode.D, KeyCode.SPACE, KeyCode.DOWN, KeyCode.S, KeyCode.ESCAPE);
    private final GameEngine game;
    private final GameScreen screen;
    private final FreshKeys keys = new FreshKeys();
    private final AnimationTimer timer;
    private long previousFrame;
    private boolean focused;
    private GameState previousState;

    public GameController(GameEngine game, GameScreen screen, Scene scene, Stage stage) {
        this.game = game;
        this.screen = screen;
        previousState = game.getState();
        screen.setActionHandler(this::perform);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::pressed);
        scene.addEventFilter(KeyEvent.KEY_RELEASED, event -> keys.release(event.getCode()));
        stage.focusedProperty().addListener((observable, oldValue, newValue) -> {
            focused = newValue;
            previousFrame = 0;
            keys.screenChanged();
            if (!focused) game.pause();
            refresh();
        });
        timer = new AnimationTimer() {
            @Override public void handle(long now) {
                double elapsed = previousFrame == 0 ? 0 : (now - previousFrame) / 1_000_000_000.0;
                previousFrame = now;
                // A stalled window must not suddenly punish the player on the next frame.
                if (focused && elapsed <= 0.25) { game.update(elapsed); screen.advancePresentation(elapsed); }
                refresh();
            }
        };
    }
    private void pressed(KeyEvent event) {
        KeyCode key = event.getCode();
        if (!CONTROLS.contains(key)) return;
        boolean fresh = keys.press(key);
        // Let Space activate focused menu buttons, but never let repeats activate them.
        if (game.getState() != GameState.RUNNING && game.getState() != GameState.FEEDBACK && game.getState()!=GameState.CHALLENGE && key != KeyCode.ESCAPE && fresh) return;
        event.consume();
        if (!fresh || !focused) return;
        switch (key) {
            case LEFT, A -> game.moveLeft();
            case RIGHT, D -> game.moveRight();
            case SPACE, DOWN, S -> game.hardDrop();
            case ESCAPE -> { if(!screen.closeMenuModal())game.togglePause(); }
            default -> { }
        }
        refresh();
    }
    private void perform(Runnable action) {
        keys.screenChanged();
        previousFrame = 0;
        action.run();
        refresh();
        if (game.getState() == GameState.RUNNING) screen.requestFocus();
    }
    private void refresh() {
        if (previousState != game.getState()) {
            keys.screenChanged(); previousFrame = 0; previousState = game.getState();
        }
        screen.render();
    }
    public void start() { timer.start(); screen.render(); }
    public void stop() { timer.stop(); }
}
