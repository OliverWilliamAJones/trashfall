package org.binfinite.trashfall.fx;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.binfinite.trashfall.engine.GameEngine;

public final class TrashFallApp extends Application {
    private GameController controller;
    @Override public void start(Stage stage) {
        GameEngine game = new GameEngine(org.binfinite.trashfall.model.LaunchConfig.fromSystemProperties(
            org.binfinite.trashfall.storage.ProgressRepository.defaultPath()));
        GameScreen screen = new GameScreen(game, new AssetManager());
        Scene scene = new Scene(screen, 1040, 780);
        scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());
        stage.setTitle("TrashFall | Binfinite");
        stage.setMinWidth(900); stage.setMinHeight(700);
        stage.setScene(scene);
        controller = new GameController(game, screen, scene, stage);
        stage.show();
        controller.start();
    }
    @Override public void stop() { if (controller != null) controller.stop(); }
    public static void main(String[] args) { launch(args); }
}
