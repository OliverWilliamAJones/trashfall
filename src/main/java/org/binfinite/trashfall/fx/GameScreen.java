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
    private Label headingTitle, bestScore, modeDetails;
    private int displayedScene=-1;
    private Label itemName;
    private Label powerUpStatus;
    private Label rewardAnnouncement;
    private Label feedback;
    private ProgressBar progress;
    private Board board;
    private BorderPane gameplay;
    private StackPane gameplayLayer;
    private int viewAttempt = -1;
    private double visualCleanup;
    private CleanupPresentation presentation;
    private int celebratedAttempt = -1;
    /** Focus and engine pause freeze presentation clocks, including litter removal. */
    public void advancePresentation(double seconds) {
        synchronizeScene();
        if(game.getState()==GameState.RUNNING || (game.getState()==GameState.FEEDBACK && game.getMode()==GameMode.STANDARD))
            visualCleanup=Math.min(game.getCleanupStage(),visualCleanup+seconds/.24);
        if(presentation!=null) presentation.advance(seconds);
    }


    private void synchronizeScene() {
        game.getInfiniteSnapshot().ifPresent(snapshot->{
            if(displayedScene!=snapshot.sceneOrdinal()){displayedScene=snapshot.sceneOrdinal();visualCleanup=0;}
        });
    }
    private String best(String board){return game.getBest(board).isPresent() ? Integer.toString(game.getBest(board).getAsInt()) : "—";}
    private String correctStatus(){return game.getMode()==GameMode.INFINITE ? Integer.toString(game.getProgress()) : game.getProgress()+" / "+game.getLevel().target();}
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
            boolean inPlay = displayedState == GameState.RUNNING || displayedState == GameState.FEEDBACK
                || displayedState == GameState.PAUSED || displayedState == GameState.GAME_OVER;
            if (inPlay) {
                if (gameplay == null || viewAttempt != game.getAttemptId()) {
                    viewAttempt = game.getAttemptId(); visualCleanup = 0; displayedScene=-1; showPlayfield();
                }
                setTop(null); setBottom(null); setCenter(gameplayLayer);
                if (gameplayLayer.getChildren().size() > 1) gameplayLayer.getChildren().remove(1);
                gameplay.setDisable(displayedState == GameState.PAUSED || displayedState == GameState.GAME_OVER);
                if (displayedState == GameState.PAUSED) gameplayLayer.getChildren().add(new GameplayOverlay("Paused", "",
                    button("Resume", game::resume, true), button("Return to Menu", game::returnToMenu, false), button("Level Select", game::returnToLevelSelection, false)));
                if (displayedState == GameState.GAME_OVER) {
                    Button retry = button(game.getMode()==GameMode.INFINITE ? "Play Again" : "Retry", game::retry, true);
                    Button select = button("Level Select", game::returnToLevelSelection, false);
                    String details = "Score " + game.getScore() + " · Correct " + correctStatus() + " · Best: " + best(game.getScoreboardId());
                    gameplayLayer.getChildren().add(new GameplayOverlay("Game Over", details, retry, select,
                        button("Review Mistakes", game::reviewMistakes, false)));
                }
            } else {
                presentation=null;
                setTop(null); setCenter(null); setBottom(null);
                switch (displayedState) {
                    case READY -> showMenu();
                    case HIGH_SCORES -> showHighScores();
                    case CLEANUP_REVIEW -> showCleanupReview();
                    case CLEANUP_PREVIEW -> showCelebration(true);
                    case HELP -> showHelp();
                    case LEVEL_SELECTION -> showSelection();
                    case LEVEL_COMPLETE -> {
                        if(game.isFirstClear() && celebratedAttempt!=game.getAttemptId()) {
                            celebratedAttempt=game.getAttemptId(); showCelebration(false);
                        } else showLearning();
                    }
                    case REVIEW_MISTAKES -> showReview();
                    case CAMPAIGN_COMPLETE -> showCompletion();
                    default -> { }
                }
            }
            game.takeProgressWarning().ifPresent(message -> setBottom(label(message, "muted")));
        }
        if (gameplay != null && (displayedState == GameState.RUNNING || displayedState == GameState.FEEDBACK
                || displayedState == GameState.PAUSED || displayedState == GameState.GAME_OVER)) {
            synchronizeScene();
            headingTitle.setText(game.getMode()==GameMode.INFINITE ? "INFINITE · "+game.getSetting().setting() : "LEVEL "+game.getLevel().number()+" / 5 · "+game.getLevel().setting());
            bestScore.setText("Best: "+best(game.getScoreboardId()));
            game.getInfiniteSnapshot().ifPresent(snapshot->modeDetails.setText("Scene "+snapshot.sceneOrdinal()+" · Cleanup "+snapshot.cleanupProgress()+" / "+snapshot.cleanupTarget()
                +" · "+snapshot.phase().getLabel()+" · Speed tier "+snapshot.speedTier()+" · "+String.format(java.util.Locale.ROOT,"%.2fs",snapshot.fallSeconds())));
            stats.setText("HP  " + game.getHp() + " / 3       SCORE  " + game.getScore()
                + "       COMBO  " + game.getCombo() + "       CORRECT  " + correctStatus());
            String effects = game.getActiveEffects().stream().map(effect -> effect.type().getLabel()
                + (effect.type() == PowerUpType.SHIELD ? "" : " · " + (int) Math.ceil(effect.remainingSeconds()) + "s"))
                .collect(java.util.stream.Collectors.joining("   |   "));
            powerUpStatus.setText("Next power-up: combo " + game.getNextPowerUpCombo() + (effects.isEmpty() ? "" : "   |   " + effects));
            rewardAnnouncement.setText(game.getRewardNotice().map(notice -> notice.type().getLabel() + "!").orElse(""));
            progress.setProgress(game.getInfiniteSnapshot().map(snapshot->(double)snapshot.cleanupProgress()/snapshot.cleanupTarget())
                .orElse((double)game.getProgress()/game.getLevel().target()));
            game.getDisplayItem().ifPresent(item -> itemName.setText(item.name()));
            var result = game.getLastResult().orElse(null);
            feedback.setText(result != null && game.isFeedbackVisible()
                ? result.correct() ? "CORRECT  +" + result.awardedPoints() + "  |  Good sorting!"
                : "Incorrect — " + game.getDisplayItem().map(ItemView::name).orElse("") + " belongs in " + result.correctCategory().getLabel() + "."
                : "Choose the bin that fits this item's condition.");
            // The feedback names the landed item, even after a new item has spawned.
            if (result != null && !result.correct() && game.isFeedbackVisible() && !game.getMistakes().isEmpty())
                feedback.setText("Incorrect — " + game.getMistakes().getLast().itemName() + " belongs in " + result.correctCategory().getLabel() + "." + (result.damagePrevented() ? " Shield used — no HP lost." : ""));
            board.draw();
        }
    }
    private void showMenu() {
        Label title = label("TrashFall", "menu-title");
        Button start = button("Start Game", game::showLevelSelection, true);
        Button help = button("How to Play", game::showHelp, false);
        start.getStyleClass().add("menu-button"); help.getStyleClass().add("menu-button");
        Button scores=button("High Scores",game::showHighScores,false);scores.getStyleClass().add("menu-button");
        VBox content = new VBox(20, title, start, help, scores);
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
            boolean available = game.canSelectLevel(number);
            String status = game.getProfile().isCompleted(number) ? "Completed" : available ? "Available" : "Locked";
            Button entry = button("Level " + number + " · " + level.setting() + "\n" + status
                + "\nBest: " + best("level-"+number) + (available ? "" : "\nComplete Level " + (number - 1) + " to unlock"), () -> game.startLevel(number), available);
            entry.getStyleClass().add("level-entry"); entry.setDisable(!available);
            entry.setMaxWidth(Double.MAX_VALUE); entry.setWrapText(true);
            grid.add(entry, index % 2, index / 2); index++;
        }
        boolean infiniteAvailable=game.canStartInfinite();
        Button infinite = button("Infinite Mode\n"+(infiniteAvailable ? "Available" : "Locked")+"\nBest: "+best("infinite")
            +(infiniteAvailable ? "" : "\nClear all five levels to unlock"), game::startInfinite, infiniteAvailable);
        infinite.getStyleClass().add("level-entry"); infinite.setDisable(!infiniteAvailable); infinite.setMaxWidth(Double.MAX_VALUE);infinite.setWrapText(true);
        grid.add(infinite, 1, 2);
        VBox content = new VBox(22, label("Select Level", "title"), grid, button("Back", game::returnToMenu, false));
        if(game.isDeveloperMode()) {
            content.getChildren().add(1,label("Developer Mode","muted"));
            ComboBox<Integer> preview=new ComboBox<>();preview.getItems().addAll(1,2,3,4,5);preview.setValue(1);
            HBox previews=new HBox(10,preview,button("Preview cleanup (no records)",()->game.previewCleanup(preview.getValue()),false));
            previews.setAlignment(Pos.CENTER);content.getChildren().add(previews);
        }
        content.setAlignment(Pos.CENTER); content.setMaxWidth(780);
        setCenter(centered(content));
    }
    private void showHelp() {
        VBox content = new VBox(16, label("How to play", "title"),
            paragraph("Left / A and Right / D move one lane per press. Release the key before pressing again. Space, Down arrow or S instantly drops one item. Escape pauses or resumes. You can also use the on-screen controls."),
            paragraph("Correct: +1 point (+2 with Double Points) and +1 toward the level target. Incorrect: -1 HP unless Shield absorbs it; combo resets either way. Every level starts with 3 HP. Retry restores the score from the start of that level."),
            paragraph("This game uses simplified categories. Actual disposal depends on material, condition, contamination and local or facility rules. Our recycling program accepts the named clean containers; your local program may differ."),
            paragraph("Hazardous means special collection in this game. Batteries, electronics and infectious clinical waste need different real collection systems. Do not mix them in a real bin. Ordinary hospital packaging here comes from non-clinical areas."),
            paragraph("Read the learning cards after each level, then choose Continue. Switching windows pauses play. If a key was held while switching, release it before playing again."),
            paragraph("Correct streaks automatically earn a random power-up at the level's combo interval. Slow Motion halves falling speed for 8 seconds; Shield absorbs one HP penalty; Double Points awards 2 points per correct sort for 10 seconds. Release each drop key between items. Effects pause with gameplay and reset when the attempt ends."),
            paragraph("Infinite unlocks after all five standard clears. It has no finish target: speed rises every 10 correct sorts. Scenery cleans in cycles while play continues. Game Over or an in-game exit records positive run scores; closing the window does not finalize a run."),
            button("Back to menu", game::returnToMenu, false));
        setCenter(scroll(content));
    }
    private void showPlayfield() {
        gameplay = new BorderPane(); gameplay.getStyleClass().add("playfield"); gameplayLayer = new StackPane(gameplay);
        headingTitle = label("", "title");
        bestScore=label("", "best-score");
        VBox headingInfo=new VBox(3,headingTitle,bestScore);
        stats = label("", "stats");
        progress = new ProgressBar(0); progress.setMaxWidth(Double.MAX_VALUE);
        itemName = label("", "current-item"); itemName.setWrapText(true);
        HBox heading = new HBox(16, headingInfo, button("Pause / Esc", game::pause, false));
        HBox.setHgrow(headingInfo, Priority.ALWAYS); headingInfo.setMaxWidth(Double.MAX_VALUE);
        heading.setAlignment(Pos.CENTER_LEFT);
        powerUpStatus = label("", "power-up-status");
        rewardAnnouncement = label("", "reward-announcement");
        rewardAnnouncement.setMinHeight(game.getMode()==GameMode.INFINITE ? 14 : 18);
        modeDetails=label("", "infinite-details");
        modeDetails.setManaged(game.getMode()==GameMode.INFINITE);modeDetails.setVisible(game.getMode()==GameMode.INFINITE);
        VBox header = new VBox(game.getMode()==GameMode.INFINITE ? 4 : 6, heading, stats, modeDetails, powerUpStatus, rewardAnnouncement, progress, itemName);
        header.setPadding(new Insets(0, 0, 14, 0));
        gameplay.setTop(header);
        board = new Board(); gameplay.setCenter(board);
        feedback = label("", "feedback");
        HBox controls = new HBox(10,
            button("←  Left / A", game::moveLeft, false),
            button("Right / D  →", game::moveRight, false),
            button("Drop / Space / Down / S", game::hardDrop, true));
        controls.setAlignment(Pos.CENTER);
        VBox footer = new VBox(8, feedback, controls, label("One fresh press per move or drop.  •  Release held keys after switching windows.", "muted"));
        footer.setAlignment(Pos.CENTER); footer.setPadding(new Insets(14, 0, 0, 0));
        feedback.setMaxWidth(Double.MAX_VALUE); feedback.setAlignment(Pos.CENTER); feedback.setMinHeight(42);
        gameplay.setBottom(footer);
    }
    private void showReview() {
        VBox content = new VBox(16, label("Review Mistakes", "title"));
        for (Mistake mistake : game.getMistakes()) {
            VBox card = new VBox(6, label(mistake.itemName(), "card-title"),
                paragraph("Selected: " + mistake.selectedCategory().getLabel() + " · Correct: " + mistake.correctCategory().getLabel()),
                paragraph(mistake.explanation()));
            card.getStyleClass().add("learning-card"); content.getChildren().add(card);
        }
        content.getChildren().add(button("Back", game::closeReview, false));
        setCenter(scroll(content));
    }
    private void showHighScores() {
        VBox content=new VBox(16,label("High Scores","title"),paragraph("Top five successful level attempts. Campaign totals require a continuous run from Level 1. Infinite ranks runs ended by Game Over or in-game exit. Earlier timestamps win ties."));
        for(String id:HighScoreEntry.BOARDS) {
            String heading=id.equals("infinite") ? "Infinite Mode · Run totals" : id.equals("campaign") ? "Full campaign totals" : game.getLevels().get(Integer.parseInt(id.substring(6))-1).setting()+" · Level attempt";
            VBox card=new VBox(8,label(heading,"card-title"));card.getStyleClass().add("learning-card");
            var entries=game.getHighScores().stream().filter(e->e.board().equals(id)).toList();
            if(entries.isEmpty()) card.getChildren().add(paragraph("No completed scores yet."));
            for(var entry:entries) card.getChildren().add(paragraph(entry.score()+" points · "+java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z").withZone(java.time.ZoneId.systemDefault()).format(entry.recordedAt())));
            content.getChildren().add(card);
        }
        if(game.isDeveloperMode()) content.getChildren().add(label("Developer scores only","muted"));
        content.getChildren().add(button("Back",game::returnToMenu,false));setCenter(scroll(content));
    }
    private void showCelebration(boolean preview) {
        var level=preview ? game.getLevels().get(game.getPreviewLevel()-1) : game.getLevel();
        Runnable done=()->{presentation=null;if(preview)game.returnToLevelSelection();else showLearning();};
        presentation=new CleanupPresentation(level,assets,done,preview);
        if(!preview && gameplay!=null) {
            stats.setText("HP "+game.getHp()+" / 3    SCORE "+game.getScore()+"    CORRECT "+game.getProgress()+" / "+game.getLevel().target());
            feedback.setText("CORRECT — Level cleared!");
            visualCleanup=4;board.draw();gameplay.applyCss();gameplay.layout();
            presentation.lastBoard(gameplay.snapshot(null,null));
        }
        Button skip=button("Skip",done,true);
        VBox content=new VBox(12,presentation,skip);content.setAlignment(Pos.CENTER);
        VBox.setVgrow(presentation,Priority.ALWAYS);setCenter(content);skip.requestFocus();
    }
    private void showCleanupReview() {
        presentation=new CleanupPresentation(game.getLevel(),assets,()->{},false);presentation.review(false);
        HBox controls=new HBox(12,button("Before",()->presentation.review(false),false),button("After",()->presentation.review(true),true),button("Back",game::closeCleanup,false));
        controls.setAlignment(Pos.CENTER);
        VBox content=new VBox(12,presentation,controls);VBox.setVgrow(presentation,Priority.ALWAYS);setCenter(content);
    }
    private void showLearning() {
        presentation=null;

        VBox content = new VBox(16,
            label("LEVEL " + game.getLevel().number() + " COMPLETE", "eyebrow"),
            label(game.getLevel().setting() + " · Field notes", "title"),
            paragraph("CORRECT! Target reached. Score: " + game.getScore() + ". Read these three ideas before continuing."));
        for (LearningFact fact : game.getLevel().facts()) {
            VBox card = new VBox(6, label(fact.topic(), "card-title"), paragraph(fact.message()));
            card.getStyleClass().add("learning-card"); content.getChildren().add(card);
        }
        if (!game.getMistakes().isEmpty()) content.getChildren().add(button("Review Mistakes", game::reviewMistakes, false));
        content.getChildren().add(button("View Cleanup",game::viewCleanup,false));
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
            setMinHeight(game.getMode()==GameMode.INFINITE ? 200 : 220);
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
        private void paintScenery(GraphicsContext g,double width,double height) {
            var snapshot=game.getInfiniteSnapshot().orElse(null);
            double cleaned=snapshot!=null && snapshot.phase()!=CleanupPhase.CLEANING ? 4 : visualCleanup;
            SceneScenery.paint(g,width,height,game.getSetting().themeId(),assets,cleaned);
            if(snapshot!=null && snapshot.phase()==CleanupPhase.TRANSITION) {
                g.save();g.beginPath();
                for(int row=0;row<12;row++)for(int col=0;col<24;col++)
                    if(((row*24+col)*137)%288 < snapshot.phaseProgress()*288)
                        g.rect(Math.floor(col*width/24),Math.floor(row*height/12),Math.ceil(width/24)+1,Math.ceil(height/12)+1);
                g.clip();SceneScenery.paint(g,width,height,snapshot.incoming().orElseThrow().themeId(),assets,0);g.restore();
            }
        }
        @Override protected void layoutChildren() { draw(); }
        void draw() {
            double width = getWidth(), height = getHeight();
            if (width <= 0 || height <= 0) return;
            canvas.setWidth(width); canvas.setHeight(height);
            GraphicsContext g = canvas.getGraphicsContext2D();
            paintScenery(g,width,height);
            double laneWidth = width / 4;
            g.setStroke(Color.web("#ffffff", .28)); g.setLineWidth(1);
            for (int i = 1; i < 4; i++) g.strokeLine(i * laneWidth, 0, i * laneWidth, height - 85);
            bins.resizeRelocate(8, height - 85, width - 16, 77);
            var item = game.getDisplayItem().orElse(null);
            for (int i = 0; i < 4; i++) {
                var result = game.getLastResult().orElse(null);
                boolean wrong = result != null && !result.correct() && game.isFeedbackVisible();
                binLabels[i].pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("incorrect"), wrong && result.selectedCategory().ordinal() == i);
                binLabels[i].pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("answer"), wrong && result.correctCategory().ordinal() == i);
            }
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

    }
}
