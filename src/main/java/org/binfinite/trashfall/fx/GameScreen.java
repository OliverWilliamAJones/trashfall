package org.binfinite.trashfall.fx;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import org.binfinite.trashfall.engine.GameEngine;
import org.binfinite.trashfall.model.*;
import java.util.function.Consumer;

/** All presentation stays here. The view reads snapshots and sends engine commands. */
public final class GameScreen extends BorderPane {
    private final GameEngine game;
    private final AssetManager assets;
    private Consumer<Runnable> actions = Runnable::run;
    private GameState displayedState;
    private Label stats;
    private Label itemName;
    private Label feedback;
    private ProgressBar progress;
    private Board board;
    private SortResult displayedResult;
    private long feedbackUntil;

    public GameScreen(GameEngine game, AssetManager assets) {
        this.game = game; this.assets = assets;
        getStyleClass().add("game-root");
        setPadding(new Insets(26));
        setFocusTraversable(true);
    }
    public void setActionHandler(Consumer<Runnable> actions) { this.actions = actions; }
    public void render() {
        if (displayedState != game.getState()) {
            displayedState = game.getState();
            setTop(null); setCenter(null); setBottom(null);
            switch (displayedState) {
                case READY -> showMenu();
                case HELP -> showHelp();
                case LEVEL_SELECTION -> showSelection();
                case RUNNING -> showPlayfield();
                case PAUSED -> showPause();
                case FEEDBACK -> showIncorrect(false);
                case GAME_OVER -> showIncorrect(true);
                case LEVEL_COMPLETE -> showLearning();
                case CAMPAIGN_COMPLETE -> showCompletion();
            }
            game.takeProgressWarning().ifPresent(message -> setBottom(label(message, "muted")));
        }
        if (displayedState == GameState.RUNNING) {
            stats.setText("HP  " + game.getHp() + " / 3       SCORE  " + game.getScore()
                + "       COMBO  " + game.getCombo() + "       CORRECT  " + game.getProgress() + " / " + game.getLevel().target());
            progress.setProgress((double) game.getProgress() / game.getLevel().target());
            game.getActiveItem().ifPresent(item -> itemName.setText(item.name()));
            var result = game.getLastResult().orElse(null);
            if (result != displayedResult) {
                displayedResult = result;
                feedbackUntil = System.nanoTime() + 1_000_000_000L;
            }
            feedback.setText(result != null && result.correct() && System.nanoTime() < feedbackUntil
                ? "CORRECT  +1  |  Good sorting!" : "Choose the bin that fits this item's condition.");
            board.draw();
        }
    }
    private void showMenu() {
        Label title = label("TrashFall", "menu-title");
        Button start = button("Start Game", game::showLevelSelection, true);
        Button help = button("How to Play", game::showHelp, false);
        start.getStyleClass().add("menu-button"); help.getStyleClass().add("menu-button");
        VBox content = new VBox(24, title, start, help);
        content.setAlignment(Pos.CENTER);
        setCenter(centered(content));
        start.requestFocus();
    }
    private void showSelection() {
        GridPane grid = new GridPane(); grid.setHgap(18); grid.setVgap(18);
        for (int column = 0; column < 2; column++) {
            ColumnConstraints constraints = new ColumnConstraints(); constraints.setPercentWidth(50);
            constraints.setHgrow(Priority.ALWAYS); grid.getColumnConstraints().add(constraints);
        }
        int index = 0;
        for (var level : game.getLevels()) {
            int number = level.number();
            boolean available = game.getProfile().isAvailable(number);
            String status = game.getProfile().isCompleted(number) ? "Completed" : available ? "Available" : "Locked";
            Button entry = button("Level " + number + " · " + level.setting() + "\n" + status
                + (available ? "" : "\nComplete Level " + (number - 1) + " to unlock"), () -> game.startLevel(number), available);
            entry.getStyleClass().add("level-entry"); entry.setDisable(!available);
            entry.setMaxWidth(Double.MAX_VALUE); entry.setWrapText(true);
            grid.add(entry, index % 2, index / 2); index++;
        }
        Button infinite = button("Infinite Mode\nComing soon", () -> { }, false);
        infinite.getStyleClass().add("level-entry"); infinite.setDisable(true); infinite.setMaxWidth(Double.MAX_VALUE);
        grid.add(infinite, 1, 2);
        VBox content = new VBox(22, label("Select Level", "title"), grid, button("Back", game::returnToMenu, false));
        content.setAlignment(Pos.CENTER); content.setMaxWidth(780);
        setCenter(centered(content));
    }
    private void showHelp() {
        VBox content = new VBox(16, label("How to play", "title"),
            paragraph("Left / A and Right / D move one lane per press. Release the key before pressing again. Space drops one item. Escape pauses or resumes. You can also use the on-screen controls."),
            paragraph("Correct: +1 point and +1 toward the level target. Incorrect: -1 HP and combo reset. Every level starts with 3 HP. Retry restores the score from the start of that level."),
            paragraph("This game uses simplified categories. Actual disposal depends on material, condition, contamination and local or facility rules. Our recycling program accepts the named clean containers; your local program may differ."),
            paragraph("Hazardous means special collection in this game. Batteries, electronics and infectious clinical waste need different real collection systems. Do not mix them in a real bin. Ordinary hospital packaging here comes from non-clinical areas."),
            paragraph("Read the learning cards after each level, then choose Continue. Switching windows pauses play. If a key was held while switching, release it before playing again."),
            button("Back to menu", game::returnToMenu, false));
        setCenter(scroll(content));
    }
    private void showPlayfield() {
        Label title = label("LEVEL " + game.getLevel().number() + " / 5   ·   " + game.getLevel().setting(), "title");
        stats = label("", "stats");
        progress = new ProgressBar(0); progress.setMaxWidth(Double.MAX_VALUE);
        itemName = label("", "current-item"); itemName.setWrapText(true);
        VBox header = new VBox(8, title, stats, progress, itemName);
        header.setPadding(new Insets(0, 0, 14, 0));
        setTop(header);
        board = new Board(); setCenter(board);
        feedback = label("", "feedback");
        HBox controls = new HBox(10,
            button("←  Left / A", game::moveLeft, false),
            button("Right / D  →", game::moveRight, false),
            button("Drop / Space", game::hardDrop, true),
            button("Pause / Esc", game::pause, false));
        controls.setAlignment(Pos.CENTER);
        VBox footer = new VBox(8, feedback, controls, label("One fresh press per move or drop.  •  Release held keys after switching windows.", "muted"));
        footer.setAlignment(Pos.CENTER); footer.setPadding(new Insets(14, 0, 0, 0));
        setBottom(footer);
    }
    private void showPause() {
        setCenter(centered(new VBox(20, label("Paused", "hero"),
            paragraph("Take your time. Falling, HP and progress are frozen.\nPress Escape or choose Resume when you are ready."),
            button("Resume", game::resume, true), button("Return to menu", game::returnToMenu, false))));
    }
    private void showIncorrect(boolean gameOver) {
        SortResult result = game.getLastResult().orElseThrow();
        VBox content = new VBox(18,
            label(gameOver ? "Attempt over" : "Let's learn from this one", "title"),
            label("INCORRECT", "incorrect"),
            paragraph("Selected: " + result.selectedCategory().getLabel()),
            label("Correct: " + result.correctCategory().getLabel(), "subtitle"),
            paragraph(result.explanation()),
            paragraph("HP " + game.getHp() + " / 3   ·   Score " + game.getScore() + "   ·   Correct " + game.getProgress() + " / " + game.getLevel().target()),
            button(gameOver ? "Retry level" : "Continue sorting", gameOver ? game::retry : game::acknowledgeFeedback, true));
        if (gameOver) content.getChildren().add(paragraph("Retry restores your score from the start of this level and resets HP, combo and progress."));
        content.getChildren().add(button("Return to menu", game::returnToMenu, false));
        content.setMaxWidth(720); setCenter(scroll(content));
    }
    private void showLearning() {
        VBox content = new VBox(16,
            label("LEVEL " + game.getLevel().number() + " COMPLETE", "eyebrow"),
            label(game.getLevel().setting() + " · Field notes", "title"),
            paragraph("CORRECT! Target reached. Score: " + game.getScore() + ". Read these three ideas before continuing."));
        for (LearningFact fact : game.getLevel().facts()) {
            VBox card = new VBox(6, label(fact.topic(), "card-title"), paragraph(fact.message()));
            card.getStyleClass().add("learning-card"); content.getChildren().add(card);
        }
        content.getChildren().add(button(game.getLevel().number() == 5 ? "Continue to final results" : "Continue to next level", game::continueLevel, true));
        content.getChildren().add(button("Return to menu", game::returnToMenu, false));
        setCenter(scroll(content));
    }
    private void showCompletion() {
        setCenter(centered(new VBox(20, label("CAMPAIGN COMPLETE", "eyebrow"),
            label("Five places. Better habits.", "title"), label("Final score  " + game.getScore(), "hero"),
            paragraph("You completed all five settings and their learning cards.\nKeep checking local disposal rules beyond the game."),
            button("Return to menu", game::returnToMenu, true))));
    }
    private Button button(String text, Runnable action, boolean primary) {
        Button button = new Button(text);
        button.getStyleClass().add(primary ? "primary" : "secondary");
        button.setOnAction(event -> actions.accept(action));
        return button;
    }
    private Label label(String text, String style) {
        Label label = new Label(text); label.getStyleClass().add(style); label.setWrapText(true);
        return label;
    }
    private Label paragraph(String text) { return label(text, "paragraph"); }
    private Node centered(VBox content) {
        content.setMaxWidth(760); content.setMaxHeight(Region.USE_PREF_SIZE);
        return new StackPane(content);
    }
    private ScrollPane scroll(VBox content) {
        content.setPadding(new Insets(20)); content.setMaxWidth(850);
        StackPane wrapper = new StackPane(content); wrapper.setAlignment(Pos.TOP_CENTER);
        ScrollPane scroll = new ScrollPane(wrapper); scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); return scroll;
    }

    /** Pixels are derived from normalized engine coordinates only in this visual component. */
    private final class Board extends Pane {
        private final Canvas canvas = new Canvas();
        private final HBox bins = new HBox(8);
        private final Label[] binLabels = new Label[4];
        private Label tile;
        private String tileId;
        Board() {
            setMinHeight(220);
            getStyleClass().add("board");
            for (TrashBin bin : game.getBins()) {
                Label label = label((bin.column() + 1) + "  " + bin.type().getLabel(), "bin");
                label.getStyleClass().add("bin-" + bin.column());
                label.setAlignment(Pos.CENTER); label.setMinWidth(0); label.setPrefWidth(1);
                label.setMaxWidth(Double.MAX_VALUE); label.setMaxHeight(Double.MAX_VALUE);
                HBox.setHgrow(label, Priority.ALWAYS);
                bins.getChildren().add(label); binLabels[bin.column()] = label;
            }
            getChildren().addAll(canvas, bins);
        }
        @Override protected void layoutChildren() { draw(); }
        void draw() {
            double width = getWidth(), height = getHeight();
            if (width <= 0 || height <= 0) return;
            canvas.setWidth(width); canvas.setHeight(height);
            GraphicsContext g = canvas.getGraphicsContext2D();
            paintTheme(g, width, height);
            double laneWidth = width / 4;
            g.setStroke(Color.web("#ffffff", .28)); g.setLineWidth(1);
            for (int i = 1; i < 4; i++) g.strokeLine(i * laneWidth, 0, i * laneWidth, height - 85);
            bins.resizeRelocate(8, height - 85, width - 16, 77);
            var item = game.getActiveItem().orElse(null);
            if (item == null) return;
            if (!item.id().equals(tileId)) {
                if (tile != null) getChildren().remove(tile);
                tile = assets.itemTile(item.id(), item.name()); tileId = item.id();
                getChildren().add(tile);
            }
            double tileWidth = Math.min(190, laneWidth - 20);
            tile.resizeRelocate(item.column() * laneWidth + (laneWidth - tileWidth) / 2,
                10 + item.y() * Math.max(0, height - 175), tileWidth, 74);
            for (int i = 0; i < 4; i++) {
                binLabels[i].pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("selected"), i == item.column());
            }
        }
        private void paintTheme(GraphicsContext g, double w, double h) {
            String theme = game.getLevel().themeId();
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
                g.drawImage(background.get(), 0, 0, w, h);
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
}
