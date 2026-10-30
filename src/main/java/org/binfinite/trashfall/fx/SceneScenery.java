package org.binfinite.trashfall.fx;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
/** Shared base scenery and deterministic removable litter behind all gameplay nodes. */
final class SceneScenery {
    private SceneScenery() { }
    static void paint(GraphicsContext g, double w, double h, String theme, AssetManager assets, double cleaned) {
        if (theme.equals("school")) {
            SchoolScenery.base(g,w,h); SchoolScenery.litter(g,w,h,cleaned,assets); return;
        }
        base(g,w,h,theme,assets);
        for(int i=0;i<16;i++) {
            double visible=1-Math.clamp(cleaned-i/4,0,1);
            int size=(int)Math.ceil(visible*4)*3; if(size==0) continue;
            int x=(int)(w*(.06+((i*7)%16)*.057)), y=(int)(h*(.38+((i*5)%11)*.045));
            g.setFill(Color.web(i%2==0 ? "#a99b79" : "#8eabae",.48));g.fillRect(x,y,size*2,size);
            if(theme.equals("school") || theme.equals("mall")) g.fillRect(x+size,y-size/2,size,size/2);
            else g.fillRect(x+size/2,y-size/2,size/2,size/2);
        }
    }
        private static void base(GraphicsContext g, double w, double h, String theme, AssetManager assets) {
            Color base = switch (theme) {
                case "hospital" -> Color.web("#294d60");
                case "school" -> Color.web("#365b51");
                case "mall" -> Color.web("#57465e");
                case "beach" -> Color.web("#246c7b");
                default -> Color.web("#363f61");
            };
            g.setFill(base); g.fillRect(0, 0, w, h);
            var background = assets.image("/assets/backgrounds/" + theme + ".png");
            if (background.isPresent()) {
                // Fit inside the scenery layer without distorting future artwork.
                var image = background.get();
                double scale = Math.min(w / image.getWidth(), h / image.getHeight());
                if (scale >= 1) scale = Math.floor(scale);
                double imageWidth = image.getWidth() * scale, imageHeight = image.getHeight() * scale;
                g.setImageSmoothing(false);
                g.drawImage(image, Math.floor((w-imageWidth)/2), Math.floor((h-imageHeight)/2), imageWidth, imageHeight);
                g.setFill(Color.web("#102235", .35)); g.fillRect(0, 0, w, h);
                return;
            }
            g.setFill(Color.web("#ffffff", .07));
            switch (theme) {
                case "hospital" -> {
                    g.fillRoundRect(w * .25, h * .16, w * .5, h * .65, 20, 20);
                    for (int x = 0; x < 5; x++) for (int y = 0; y < 3; y++)
                        g.fillRect(w * .29 + x * w * .09, h * .26 + y * h * .17, w * .05, h * .09);
                }
                case "school" -> {
                    for (int i = 0; i < 10; i++) g.fillRoundRect(i * w / 10 + 8, h * (.25 + .04 * (i % 3)), w / 12, h * .55, 6, 6);
                    g.fillRect(0, h * .82, w, 12);
                }
                case "mall" -> {
                    for (int i = 0; i < 8; i++) {
                        g.fillRoundRect(i * w / 8 + 10, h * .2, w / 9, h * .6, 12, 12);
                        g.fillRect(i * w / 8 + 10, h * .2, w / 9, h * .08);
                    }
                }
                case "beach" -> {
                    g.fillOval(w * .78, h * .08, 80, 80);
                    g.setFill(Color.web("#bde9e1", .15));
                    for (int i = 0; i < 5; i++) g.fillOval(i * w / 4 - 80, h * .55, w / 3, h * .55);
                }
                default -> {
                    for (int i = 0; i < 9; i++) {
                        double roof = h * (.15 + (i % 3) * .12);
                        g.fillRect(i * w / 9 + 8, roof, w / 11, h - roof);
                    }
                }
            }
        }
}
