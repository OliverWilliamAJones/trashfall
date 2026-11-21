package org.binfinite.trashfall.fx;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.io.IOException;
import java.util.List;
import java.util.Properties;

/** One clean background plus independent litter, shared by play, review and Infinite. */
final class SceneScenery {
    private static final Properties PLACEMENTS = placements();
    record Litter(String id, double x, double y) { }
    private SceneScenery() { }
    static List<Litter> litter(String theme) {
        return java.util.Arrays.stream(PLACEMENTS.getProperty(theme, "").split(";"))
            .filter(s -> !s.isBlank()).map(s -> {
                String[] parts = s.trim().split(":");
                return new Litter(parts[0], Double.parseDouble(parts[1]), Double.parseDouble(parts[2]));
            }).toList();
    }
    private static Properties placements() {
        Properties data = new Properties();
        try (var input = SceneScenery.class.getResourceAsStream("/assets/backgrounds/litter.properties")) {
            if (input != null) data.load(input);
        } catch (IOException failure) { throw new IllegalStateException("Cannot load scenery placements", failure); }
        return data;
    }
    static void paint(GraphicsContext g, double w, double h, String theme, AssetManager assets, double cleaned) {
        if (w <= 0 || h <= 0) return;
        g.save(); g.beginPath(); g.rect(0, 0, w, h); g.clip();
        g.setFill(Color.web("#102839")); g.fillRect(0, 0, w, h);
        var image = assets.image("/assets/backgrounds/" + theme + ".png").orElse(null);
        double scale = image == null ? 1 : Math.max(w / image.getWidth(), h / image.getHeight());
        double iw = image == null ? w : image.getWidth() * scale;
        double ih = image == null ? h : image.getHeight() * scale;
        double ox = Math.floor((w - iw) / 2), oy = Math.floor((h - ih) / 2);
        g.setImageSmoothing(false);
        if (image != null) g.drawImage(image, ox, oy, iw, ih);
        Corruption.paint(g,w,h,iw,ih,ox,oy,theme,assets,cleaned);
        var spots = litter(theme);
        // Approved 72px canvas at 1672px source width; share the background transform, without a screen-size cap.
        double size = 72 * iw / 1672;
        for (int i = 0; i < spots.size(); i++) {
            double visibility = 1 - Math.clamp(cleaned - i / 4, 0, 1);
            if (visibility <= 0) continue;
            var spot = spots.get(i);
            var sprite = assets.image("/assets/trash/" + spot.id() + ".png").orElse(null);
            if (sprite == null) continue;
            g.setGlobalAlpha(visibility);
            g.drawImage(sprite, Math.floor(ox + spot.x() * iw - size / 2),
                Math.floor(oy + spot.y() * ih - size / 2), size, size);
        }
        g.restore();
    }
}
