package org.binfinite.trashfall.fx;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.*;
import org.binfinite.trashfall.engine.GameEngine;
import org.binfinite.trashfall.model.PowerUpType;

import java.util.EnumMap;
import java.util.Locale;

/** A fixed-width readout. It reads immutable engine data and never owns gameplay rules. */
final class GameplayHud extends VBox {
    private final Label hp = text("", "hud-hp");
    private final Node[] hearts = new Node[3];
    private final Label score = text("", "hud-number");
    private final Label best = text("", "hud-number");
    private final Label combo = text("", "hud-number");
    private final Label mode = text("", "hud-mode");
    private final Label setting = text("", "hud-setting");
    private final Label details = text("", "hud-details");
    private final Label nextReward = text("", "hud-next");
    private final ProgressBar progress = new ProgressBar();
    private final EnumMap<PowerUpType, Label> effectValues = new EnumMap<>(PowerUpType.class);
    private final EnumMap<PowerUpType, HBox> effectRows = new EnumMap<>(PowerUpType.class);

    GameplayHud(Button pause, AssetManager assets) {
        super(4);
        getStyleClass().add("gameplay-hud");
        setMinWidth(244); setPrefWidth(244); setMaxWidth(244);
        setMaxHeight(USE_PREF_SIZE);
        HBox indicators = new HBox(3);
        for (int i = 0; i < hearts.length; i++) {
            hearts[i] = assets.uiIcon(121, 23, 9, 8, 2, "♥");
            indicators.getChildren().add(hearts[i]);
        }
        VBox health = new VBox(2, indicators, hp);
        pause.setText("Pause"); pause.setAccessibleText("Pause / Escape");
        pause.setGraphic(assets.uiIcon(184, 60, 10, 10, 2, "Ⅱ"));
        pause.getStyleClass().add("hud-pause");
        Region gap = new Region(); HBox.setHgrow(gap, Priority.ALWAYS);
        HBox top = new HBox(4, health, gap, pause); top.setAlignment(Pos.CENTER);
        top.setMinHeight(40); top.setPrefHeight(40); top.setMaxHeight(40);
        getChildren().addAll(top, metric("Score", score), metric("Best", best), metric("Combo", combo));
        VBox context = new VBox(3, mode, setting, details);
        context.getStyleClass().add("hud-context");
        context.setMinHeight(126); context.setPrefHeight(126); context.setMaxHeight(126);
        progress.setMaxWidth(Double.MAX_VALUE);
        nextReward.setMinHeight(38); nextReward.setPrefHeight(38); nextReward.setMaxHeight(38);
        getChildren().addAll(context, progress, nextReward);
        for (PowerUpType type : PowerUpType.values()) {
            Node icon = switch (type) {
                case SLOW_MOTION -> assets.uiIcon(84, 120, 12, 12, 2, "◷");
                case SHIELD -> assets.uiIcon(48, 180, 12, 12, 2, "◇");
                case DOUBLE_POINTS -> text("2×", "effect-icon");
            };
            Label name = text(type == PowerUpType.SHIELD ? "Shield" : type.getLabel(), "effect-name");
            Label value = text("—", "effect-value");
            Region space = new Region(); HBox.setHgrow(space, Priority.ALWAYS);
            HBox row = new HBox(6, icon, name, space, value); row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("effect-row");
            row.setMinHeight(38); row.setPrefHeight(38); row.setMaxHeight(38);
            effectValues.put(type, value); effectRows.put(type, row); getChildren().add(row);
        }
    }

    void update(GameEngine game) {
        hp.setText("HP " + game.getHp() + " / 3");
        for (int i = 0; i < hearts.length; i++) hearts[i].setOpacity(i < game.getHp() ? 1 : .2);
        score.setText(Integer.toString(game.getScore()));
        best.setText(game.getBest(game.getScoreboardId()).isPresent()
            ? Integer.toString(game.getBest(game.getScoreboardId()).getAsInt()) : "—");
        combo.setText(Integer.toString(game.getCombo()));
        setting.setText(game.getSetting().setting());
        var infinite = game.getInfiniteSnapshot().orElse(null);
        if (infinite == null) {
            mode.setText("LEVEL " + game.getLevel().number() + " / 5");
            details.setText("Correct  " + game.getProgress() + " / " + game.getLevel().target());
            progress.setProgress((double) game.getProgress() / game.getLevel().target());
        } else {
            mode.setText("INFINITE · Scene " + infinite.sceneOrdinal());
            details.setText("Cleanup  " + infinite.cleanupProgress() + " / " + infinite.cleanupTarget()
                + " · " + infinite.phase().getLabel() + "\nTotal correct  " + infinite.totalCorrect()
                + "\nTier " + infinite.speedTier() + " · " + String.format(Locale.ROOT, "%.2f s fall", infinite.fallSeconds()));
            progress.setProgress((double) infinite.cleanupProgress() / infinite.cleanupTarget());
        }
        nextReward.setText("Next power-up\nCombo " + game.getNextPowerUpCombo());
        for (PowerUpType type : PowerUpType.values()) {
            var active = game.getActiveEffects().stream().filter(effect -> effect.type() == type).findFirst();
            effectValues.get(type).setText(active.isEmpty() ? "—" : type == PowerUpType.SHIELD ? "Ready"
                : (int) Math.ceil(active.get().remainingSeconds()) + "s");
            effectRows.get(type).pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("active"), active.isPresent());
            effectRows.get(type).setAccessibleText(type.getLabel() + ": " + (active.isEmpty() ? "inactive" : effectValues.get(type).getText()));
        }
    }

    private HBox metric(String name, Label value) {
        Region gap = new Region(); HBox.setHgrow(gap, Priority.ALWAYS);
        HBox row = new HBox(6, text(name, "hud-metric-name"), gap, value);
        row.setAlignment(Pos.CENTER_LEFT); row.getStyleClass().add("hud-metric");
        row.setMinHeight(38); row.setPrefHeight(38); row.setMaxHeight(38);
        return row;
    }

    private static Label text(String value, String style) {
        Label label = new Label(value); label.getStyleClass().add(style); label.setWrapText(true);
        return label;
    }
}
