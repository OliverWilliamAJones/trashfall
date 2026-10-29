package org.binfinite.trashfall.fx;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Resources are optional and loaded from the classpath, never from personal file paths. */
public final class AssetManager {
    private final Map<String, Optional<Image>> images = new HashMap<>();
    public Optional<Image> image(String resource) {
        return images.computeIfAbsent(resource, path -> {
            var url = getClass().getResource(path);
            if (url == null) return Optional.empty();
            try {
                Image image = new Image(url.toExternalForm());
                return image.isError() ? Optional.empty() : Optional.of(image);
            } catch (IllegalArgumentException ex) { return Optional.empty(); }
        });
    }
    public Label itemTile(String id, String name) {
        Label tile = new Label(name);
        tile.getStyleClass().add("item-tile");
        tile.setWrapText(true);
        tile.setAlignment(Pos.CENTER);
        image("/assets/trash/" + id + ".png").ifPresent(image -> {
            ImageView sprite = new ImageView(image);
            sprite.setFitWidth(44); sprite.setFitHeight(44); sprite.setPreserveRatio(true);
            tile.setGraphic(sprite);
        });
        tile.setAccessibleText(name);
        return tile;
    }
}
