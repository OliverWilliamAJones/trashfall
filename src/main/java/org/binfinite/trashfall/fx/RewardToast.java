package org.binfinite.trashfall.fx;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.shape.*;
import org.binfinite.trashfall.model.PowerUpType;

/** One fixed footer slot, painted by the existing presentation clock; no timer or callback. */
final class RewardToast extends StackPane {
    private final HBox badge = new HBox(8);
    private final Label title = new Label();
    private final javafx.scene.canvas.Canvas sparks = new javafx.scene.canvas.Canvas();
    private final AssetManager assets;
    private PowerUpType shown;
    private double time;
    RewardToast(AssetManager assets) {
        this.assets = assets;
        setMinHeight(36); setPrefHeight(36); setMaxHeight(36); setMouseTransparent(true);
        title.getStyleClass().add("reward-announcement");
        badge.setAlignment(Pos.CENTER); badge.setMaxSize(USE_PREF_SIZE, 36);
        badge.getStyleClass().add("reward-badge");badge.getChildren().add(title);
        // A canvas retains its last pixel width; exclude it from preferred-size measurement.
        sparks.setManaged(false);sparks.setMouseTransparent(true);getChildren().addAll(badge,sparks);
        setMinWidth(0);
    }
    static String icon(PowerUpType type) { return type.name().toLowerCase(java.util.Locale.ROOT).replace('_','-'); }
    void refresh(FeedbackPresentation clock) {
        var notice = clock.current(); time = clock.elapsed();
        badge.setVisible(notice != null);
        sparks.setVisible(notice!=null);
        if (notice == null) { title.setText(""); shown = null; return; }
        if (shown != notice.type()) {
            shown = notice.type(); title.setText(switch(shown) {
                case SLOW_MOTION -> "Slow Motion!"; case SHIELD -> "Shield ready!"; case DOUBLE_POINTS -> "Double Points!";
            });
            badge.getChildren().setAll(assets.icon(icon(shown), ""), title);
        }
        badge.setTranslateY(time < .32 ? 2 : 0);
        mask();requestLayout();
    }
    @Override protected void layoutChildren() {
        super.layoutChildren();mask();
        sparks.setWidth(getWidth());sparks.setHeight(getHeight());
        var g=sparks.getGraphicsContext2D();g.clearRect(0,0,getWidth(),getHeight());
        if(time<.16 || time>=.85) {
            g.setFill(javafx.scene.paint.Color.web("#8fe6c4"));
            int step=(int)Math.floor((time<.16?time:time-.85)/.04);
            double left=Math.floor((getWidth()-badge.getWidth())/2);
            for(int i=0;i<4;i++)g.fillRect(left+(i%2==0?-6-step*2:badge.getWidth()+2+step*2),4+(i/2)*22,3,3);
        }
    }
    private void mask() {
        double w=badge.getWidth(), h=badge.getHeight();
        if(time >= .16 && time < .85) { badge.setClip(null); return; }
        double fraction=time < .16 ? Math.min(1,(Math.floor(time/.04)+1)/4) : Math.max(0,1-(time-.85)/.25);
        Path blocks=new Path();
        for(int row=0;row<4;row++) for(int col=0;col<16;col++) {
            if(((row*16+col)*37)%64 >= fraction*64) continue;
            double x=Math.floor(col*w/16), y=Math.floor(row*h/4), bw=Math.ceil(w/16), bh=Math.ceil(h/4);
            blocks.getElements().addAll(new MoveTo(x,y),new HLineTo(x+bw),new VLineTo(y+bh),new HLineTo(x),new ClosePath());
        }
        badge.setClip(blocks);
    }
}
