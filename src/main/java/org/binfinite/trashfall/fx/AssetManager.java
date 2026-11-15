package org.binfinite.trashfall.fx;

import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Resources are optional and loaded from the classpath, never from personal file paths. */
public final class AssetManager {
    public AssetManager() {
        try (var font = getClass().getResourceAsStream("/assets/fonts/Jersey20-Regular.ttf")) {
            if (font == null || javafx.scene.text.Font.loadFont(font, 20) == null)
                throw new IllegalStateException("Bundled Jersey 20 font is unavailable");
        } catch (java.io.IOException failure) { throw new IllegalStateException("Cannot load bundled font", failure); }
    }
    static String displayName(String id, String fallback) {
        return switch (id) {
            case "banana-peel" -> "Banana peel";
            case "plastic-bottle" -> "Clean bottle";
            case "snack-wrapper" -> "Snack wrapper";
            case "aluminum-can" -> "Clean can";
            case "cardboard-box" -> "Clean cardboard";
            case "newspaper" -> "Clean newspaper";
            case "dry-leaf" -> "Dry leaves";
            case "food-scrap" -> "Vegetable scraps";
            case "coffee-grounds" -> "Used coffee grounds";
            case "ceramic-cup" -> "Broken cup";
            case "battery" -> "Used rechargeable battery";
            case "discarded-electronics" -> "Broken phone";
            case "contaminated-dressing" -> "Contaminated dressing";
            case "used-syringe" -> "Used syringe";
            case "contaminated-glove" -> "Contaminated glove";
            case "worksheet" -> "Clean worksheet";
            case "broken-crayons" -> "Broken crayons";
            case "paper-bag" -> "Clean paper bag";
            case "foam-box" -> "Foam takeaway box";
            case "fishing-line" -> "Fishing line";
            case "broken-flip-flop" -> "Broken flip-flop";
            case "street-mask" -> "Street mask";
            case "cold-cigarette-butt" -> "Cold cigarette butt";
            default -> fallback;
        };
    }
    Node icon(String id, String fallback) {
        var image = image("/assets/ui/arcade/" + id + ".png");
        if (image.isEmpty()) return new Label(fallback);
        ImageView view = new ImageView(image.get());
        view.setFitWidth(32); view.setFitHeight(32); view.setSmooth(false);
        view.setMouseTransparent(true); return view;
    }
    private final Map<String, Optional<Image>> images = new HashMap<>();
    private final Map<String, Optional<Image>> visibleImages = new HashMap<>();
    /** Trim only transparent margins once, then scale the visible art at whole pixels. */
    Optional<ImageView> sprite(String resource, double width, double height) {
        return visibleImages.computeIfAbsent(resource, path -> image(path).flatMap(source -> {
            int left=(int)source.getWidth(), top=(int)source.getHeight(), right=-1, bottom=-1;
            var pixels=source.getPixelReader();
            for(int y=0;y<source.getHeight();y++) for(int x=0;x<source.getWidth();x++)
                if((pixels.getArgb(x,y)>>>24)!=0) {left=Math.min(left,x);top=Math.min(top,y);right=Math.max(right,x);bottom=Math.max(bottom,y);}
            return right<left ? Optional.empty() : Optional.of(new WritableImage(pixels,left,top,right-left+1,bottom-top+1));
        })).map(image -> {
            ImageView view=new ImageView(image); view.setSmooth(false);view.setPreserveRatio(true);
            fitSprite(view,width,height);return view;
        });
    }
    static void fitSprite(ImageView view, double width, double height) {
        double fit=Math.min(width/view.getImage().getWidth(),height/view.getImage().getHeight());
        double scale=fit>=1 ? Math.max(1,Math.floor(fit)) : fit;
        view.setFitWidth(view.getImage().getWidth()*scale);view.setFitHeight(view.getImage().getHeight()*scale);
    }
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
        sprite("/assets/trash/" + id + ".png",112,112).ifPresent(sprite -> {
            tile.getStyleClass().add("sprite-item");tile.setText("");tile.setGraphic(sprite);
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
