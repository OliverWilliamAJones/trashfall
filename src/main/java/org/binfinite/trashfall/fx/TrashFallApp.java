package org.binfinite.trashfall.fx;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.binfinite.trashfall.engine.GameEngine;

public final class TrashFallApp extends Application {
    private GameController controller;
    private org.binfinite.trashfall.audio.AudioService audio;
    @Override public void start(Stage stage) {
        var config=org.binfinite.trashfall.model.LaunchConfig.fromSystemProperties(org.binfinite.trashfall.storage.ProgressRepository.defaultPath());
        GameEngine game=new GameEngine(config);audio=new org.binfinite.trashfall.audio.DesktopAudioService();
        var preferences=new org.binfinite.trashfall.audio.AudioPreferencesRepository(config.preferencesFile());
        var settings=org.binfinite.trashfall.audio.AudioPreferences.defaults();
        try{settings=preferences.load();}catch(java.io.IOException|SecurityException failure){System.err.println("TrashFall audio preferences unavailable; using session defaults.");}
        GameScreen screen=new GameScreen(game,new AssetManager(),audio,preferences,settings);
        Scene scene = new Scene(screen, 1040, 780);
        scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());
        stage.setTitle("TrashFall | Binfinite");
        stage.setMinWidth(900); stage.setMinHeight(700);
        stage.setScene(scene);
        controller = new GameController(game, screen, scene, stage);
        stage.show();
        controller.start();
    }
    @Override public void stop() { if (controller != null) controller.stop();if(audio!=null)audio.close(); }
    public static void main(String[] args) { launch(args); }
}
