package org.binfinite.trashfall.fx;

import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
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
            double scale = Math.max(1, Math.floor(64 / Math.max(image.getWidth(), image.getHeight())));
            sprite.setFitWidth(image.getWidth()*scale); sprite.setFitHeight(image.getHeight()*scale); sprite.setPreserveRatio(true); sprite.setSmooth(false);
            tile.getStyleClass().add("sprite-item");
            tile.setText(""); // The fixed name area above the board still shows the full condition.
            tile.setGraphic(sprite);
        });
        tile.setAccessibleText(name);
        return tile;
    }

    /** Small source-sheet regions at integer scale, with a working text fallback. */
    Node uiIcon(int x, int y, int width, int height, int scale, String fallback) {
        var sheet = image("/assets/ui/flatus/gdp_icons.png");
        if (sheet.isEmpty()) return new Label(fallback);
        ImageView icon = new ImageView(sheet.get());
        icon.setViewport(new Rectangle2D(x, y, width, height));
        icon.setFitWidth(width * scale); icon.setFitHeight(height * scale);
        icon.setSmooth(false); icon.setMouseTransparent(true);
        return icon;
    }
}
