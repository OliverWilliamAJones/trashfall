package org.binfinite.trashfall.fx;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** A modal visual layer; the engine has already stopped simulation before this is shown. */
final class GameplayOverlay extends StackPane {
    GameplayOverlay(String title, String details, Button... buttons) {
        getStyleClass().add("gameplay-overlay");
        Label heading = new Label(title); heading.setWrapText(true); heading.getStyleClass().add("title");
        VBox panel = new VBox(16, heading); panel.setAlignment(Pos.CENTER);
        if (!details.isBlank()) { Label info = new Label(details); info.setWrapText(true); panel.getChildren().add(info); }
        panel.getChildren().addAll(buttons);
        panel.getStyleClass().add("overlay-panel");
        panel.setMaxSize(390, USE_PREF_SIZE);
        getChildren().add(panel);
        setPickOnBounds(true);
        javafx.application.Platform.runLater(buttons[0]::requestFocus);
    }
}
