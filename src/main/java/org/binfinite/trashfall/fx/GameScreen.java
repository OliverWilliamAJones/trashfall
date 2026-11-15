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

/** Screen composition only; visual helpers read snapshots and commands go to one engine. */
public final class GameScreen extends BorderPane {
    static final double BOARD_BACKING_ALPHA=.75;
    private final GameEngine game;
    private final AssetManager assets;
    private Consumer<Runnable> actions = Runnable::run;
    private GameState displayedState;
    private GameplayHud hud;
    private Scenery scenery;
    private int displayedScene=-1;
    private RewardToast rewardToast;
    private final FeedbackPresentation feedbackClock = new FeedbackPresentation();
    private final EffectPresentation effectClock = new EffectPresentation();
    private final java.util.Map<String,String> shortItemNames = new java.util.HashMap<>();
    private Label feedback;
    private Label controlHint;
    private Label challengeStatus;
    private String challengeStatusIcon;
    private Board board;
    private BorderPane gameplay;
    private StackPane gameplayLayer;
    private StackPane gameplaySurface;
    private int viewAttempt = -1;
    private double visualCleanup;
    private CleanupPresentation presentation;
    private int celebratedAttempt = -1;
    private Node modalUnderlay;
    private SettingsPanel settings;
    private boolean hospitalExplained;
    /** Focus and engine pause freeze presentation clocks, including litter removal. */
    public void advancePresentation(double seconds) {
        synchronizeScene();
        observeFeedback();
        // A frame that began in the mistake transition must not spend its excess time here.
        feedbackClock.advance(seconds, game.getState()==GameState.RUNNING && displayedState==GameState.RUNNING);
        effectClock.advance(seconds, game.getState()==GameState.RUNNING && displayedState==GameState.RUNNING);
        if(rewardToast!=null) rewardToast.refresh(feedbackClock);
        if(displayedState!=GameState.CHALLENGE && displayedState!=GameState.PAUSED && (game.getState()==GameState.RUNNING || (game.getState()==GameState.FEEDBACK && game.getMode()==GameMode.STANDARD)))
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
        var catalog = new org.binfinite.trashfall.engine.TrashCatalog();
        for(String id:catalog.ids()) {
            var item=catalog.create(id,0,6);
            shortItemNames.put(item.getName(),AssetManager.displayName(id,item.getName()));
        }
        getStyleClass().add("game-root");
        setPadding(new Insets(26));
        setFocusTraversable(true);
        widthProperty().addListener(observable -> resizeHud());
        heightProperty().addListener(observable -> resizeHud());
        sceneProperty().addListener((observable,oldScene,newScene)->{
            if(newScene==null) { feedbackClock.clear(); effectClock.clear(); if(rewardToast!=null)rewardToast.refresh(feedbackClock); }
        });
    }
    private void resizeHud() { if(hud!=null) hud.setCompact(getWidth()<1000 || getHeight()<720); }
    public void setActionHandler(Consumer<Runnable> actions) { this.actions = actions; }
    public void render() {
        observeFeedback();
        if (displayedState != game.getState()) {
            displayedState = game.getState();
            boolean inPlay = displayedState == GameState.RUNNING || displayedState == GameState.CHALLENGE || displayedState == GameState.FEEDBACK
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
        if (gameplay != null && (displayedState == GameState.RUNNING || displayedState == GameState.CHALLENGE || displayedState == GameState.FEEDBACK
                || displayedState == GameState.PAUSED || displayedState == GameState.GAME_OVER)) {
            synchronizeScene();
            hud.setCompact(getWidth()<1000 || getHeight()<720); hud.update(game);
            rewardToast.refresh(feedbackClock);
            controlHint.setVisible(feedbackClock.current()==null);
            var result = game.getLastResult().orElse(null);
            feedback.setText(result != null && game.isFeedbackVisible()
                ? result.correct() ? "CORRECT  +" + result.awardedPoints() + "  |  Good sorting!"
                : "Incorrect — " + game.getDisplayItem().map(ItemView::name).orElse("") + " belongs in " + result.correctCategory().getLabel() + "."
                : "Choose the bin that fits this item's condition.");
            // The feedback names the landed item, even after a new item has spawned.
            if (result != null && !result.correct() && game.isFeedbackVisible() && !game.getMistakes().isEmpty()) {
                String fullName=game.getMistakes().getLast().itemName();
                feedback.setText("Incorrect — " + shortItemNames.getOrDefault(fullName,fullName) + " belongs in " + result.correctCategory().getLabel() + "." + (result.damagePrevented() ? " Shield used — no HP lost." : ""));
                feedback.setAccessibleText(fullName+". "+result.explanation());
            } else feedback.setAccessibleText(feedback.getText());
            var challenge=game.getChallengeSnapshot().orElse(null);
            if(challenge!=null && (challenge.animation().isPresent() || challenge.remaining().values().stream().anyMatch(n->n>0))) {
                var texts=new java.util.ArrayList<String>();
                challenge.remaining().forEach((type,left)->{if(left>0)texts.add(type.label()+" · "+left+" left");});
                challenge.animation().ifPresent(a->texts.add((a.restoring()?"Restoring ":"Setting up ")+a.type().label()));
                challengeStatus.setText(String.join(" · ",texts));
                String icon=challenge.active(ChallengeType.SHUFFLE) || challenge.animation().map(a->a.type()==ChallengeType.SHUFFLE).orElse(false)?"shuffle-arrows":"mutation-core";
                if(!icon.equals(challengeStatusIcon)){challengeStatus.setGraphic(assets.icon(icon,""));challengeStatusIcon=icon;}
            } else {challengeStatus.setText("");challengeStatus.setGraphic(null);challengeStatusIcon=null;}
            scenery.draw(); board.draw();
        }
    }
    private void observeFeedback() {
        feedbackClock.observe(game.getAttemptId(),game.getState(),game.getLastResult().orElse(null),game.getRewardNotice().orElse(null));
        effectClock.observe(game.getAttemptId(),game.getState(),game.getActiveEffects(),game.getLastResult().orElse(null),game.getDisplayItem().orElse(null));
    }
    private MenuViews menus(){return new MenuViews(game,assets,actions,this::requestStartLevel,()->requestStart(true,1),type->showChallengeGuide(type,null),this::requestContinue);}
    private void requestStartLevel(int number) {
        if(!game.canSelectLevel(number))return;
        var type=number==3?ChallengeType.MUTATION:number==4?ChallengeType.SHUFFLE:null;
        if(type!=null && !game.getProfile().tutorialSeen(type))showChallengeGuide(type,()->requestStart(false,number));else requestStart(false,number);
    }
    private void requestContinue() {
        int next=game.getLevel().number()+1;
        var type=next==3?ChallengeType.MUTATION:next==4?ChallengeType.SHUFFLE:null;
        if(type!=null && !game.getProfile().tutorialSeen(type))showChallengeGuide(type,game::continueLevel);else game.continueLevel();
    }
    private void showChallengeGuide(ChallengeType type,Runnable start) {
        Button back=button(start==null?"Close":"Back",this::closeModal,false);
        Button understood=button("Got it / Start",()->{if(game.markTutorialSeen(type)){closeModal();start.run();}},true);
        String copy=type.instructions();
        var guide=new GameplayOverlay(type.label(),copy+"\nGameplay pauses during setup and restoration.",start==null?new Button[]{back}:new Button[]{back,understood});
        var panel=(VBox)guide.lookup(".overlay-panel");panel.setMaxWidth(620);panel.getChildren().add(1,assets.icon(type==ChallengeType.MUTATION?"mutation-core":"shuffle-arrows",type.label()));
        showModal(guide);back.requestFocus();
    }
    private void requestStart(boolean infinite,int number) {
        if(infinite && !game.canStartInfinite())return;
        Runnable start=()->{if(infinite)game.startInfinite();else game.startLevel(number);};
        if(hospitalExplained || (!infinite && number!=1)){start.run();return;}
        Button back=button("Back",this::closeModal,false);
        Button understood=button("Understood",()->{hospitalExplained=true;closeModal();start.run();},true);
        understood.setId("hospital-understood");
        var guide=new GameplayOverlay("Hospital safety","",back,understood);
        var panel=(VBox)guide.lookup(".overlay-panel");
        panel.getChildren().add(1,MenuViews.hospitalSafetyGuide());
        panel.setMaxWidth(620);
        showModal(guide);
        back.requestFocus();
    }
    private void showModal(Node modal) {
        if(modalUnderlay!=null)return;
        modalUnderlay=getCenter();modalUnderlay.setDisable(true);setCenter(new StackPane(modalUnderlay,modal));
        applyCss();layout();
    }
    private void closeModal() {
        if(modalUnderlay==null)return;
        modalUnderlay.setDisable(false);setCenter(modalUnderlay);modalUnderlay=null;settings=null;
        var gear=lookup("#settings-gear");if(gear!=null)gear.requestFocus();else requestFocus();
    }
    /** Escape cancels home confirmations/guidance before any gameplay pause command. */
    public boolean closeMenuModal() {
        if(modalUnderlay==null)return false;
        if(settings!=null)settings.cancelOrClose();else closeModal();return true;
    }
    private void showSettings() {
        if(game.getState()!=GameState.READY || modalUnderlay!=null)return;
        settings=new SettingsPanel(game,actions,this::closeModal,()->{hospitalExplained=false;celebratedAttempt=-1;});
        showModal(settings);settings.focusDefault();
    }
    private void showMenu() {
        Label title = label("TrashFall", "menu-title");
        Button start = button("Start Game", game::showLevelSelection, true);
        Button help = button("How to Play", game::showHelp, false);
        start.getStyleClass().add("menu-button"); help.getStyleClass().add("menu-button");
        Button scores=button("High Scores",game::showHighScores,false);scores.getStyleClass().add("menu-button");
        VBox content = new VBox(20, title, start, help, scores);
        content.setAlignment(Pos.CENTER);
        Button gear=button("",this::showSettings,false);gear.setGraphic(assets.icon("settings","Settings"));
        gear.setId("settings-gear");gear.setAccessibleText("Settings");gear.setTooltip(new Tooltip("Settings"));
        gear.setStyle("-fx-padding: 8;");gear.setMinSize(52,52);gear.setPrefSize(52,52);gear.setMaxSize(52,52);
        StackPane menu=new StackPane(centered(content),gear);StackPane.setAlignment(gear,Pos.TOP_RIGHT);setCenter(menu);
        start.requestFocus();
    }
    private void showSelection() { setCenter(menus().selection()); }
    private void showHelp() { setCenter(menus().help()); }
    private void showPlayfield() {
        gameplay = new BorderPane(); gameplay.getStyleClass().add("playfield");
        gameplay.setPadding(new Insets(16)); gameplay.setMaxSize(1180, 940);
        scenery = new Scenery(); scenery.setMouseTransparent(true);
        gameplaySurface = new StackPane(scenery, gameplay);
        gameplayLayer = new StackPane(gameplaySurface);
        gameplayLayer.getStyleClass().add("arcade-session");
        hud = new GameplayHud(button("Pause / Esc", game::pause, false), assets);
        board = new Board(); VBox.setVgrow(board, Priority.ALWAYS);
        feedback = label("", "feedback"); feedback.setAlignment(Pos.CENTER);
        feedback.setMaxWidth(Double.MAX_VALUE);
        feedback.setMinHeight(52); feedback.setPrefHeight(52); feedback.setMaxHeight(52);
        rewardToast = new RewardToast(assets);
        HBox controls = new HBox(8,
            button("←  Left / A", game::moveLeft, false),
            button("Right / D  →", game::moveRight, false),
            button("Drop / Space / Down / S", game::hardDrop, true));
        controls.getStyleClass().add("gameplay-controls"); controls.setAlignment(Pos.CENTER);
        controls.setMinHeight(52); controls.setPrefHeight(52); controls.setMaxHeight(52);
        for (Node control : controls.getChildren()) if (control instanceof Button button) {
            button.setMinHeight(52); button.setPrefHeight(52); button.setMaxHeight(52);
        }
        controlHint = label("Release keys between actions · Esc pauses", "control-hint");
        // A brief acquisition replaces the hint in one fixed slot; controls never move.
        StackPane rewardSlot=new StackPane(controlHint,rewardToast);rewardSlot.setMinHeight(36);rewardSlot.setPrefHeight(36);rewardSlot.setMaxHeight(36);
        challengeStatus=label("","control-hint");challengeStatus.setAlignment(Pos.CENTER);challengeStatus.setMinHeight(44);challengeStatus.setPrefHeight(44);challengeStatus.setMaxHeight(44);challengeStatus.setMaxWidth(Double.MAX_VALUE);challengeStatusIcon=null;
        VBox noticeSlot=new VBox(rewardSlot,challengeStatus);noticeSlot.setMinHeight(80);noticeSlot.setPrefHeight(80);noticeSlot.setMaxHeight(80);
        VBox footer = new VBox(2, feedback, controls, noticeSlot);
        footer.getStyleClass().add("gameplay-footer"); footer.setAlignment(Pos.CENTER);
        VBox left = new VBox(6, board, footer); left.setMinWidth(0);
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox assembly = new HBox(14, left, hud); assembly.getStyleClass().add("gameplay-assembly");
        gameplay.setCenter(assembly);
    }
    private void showReview() {
        VBox content = new VBox(16, label("Learn for your next run", "title"));
        if(game.getMistakes().isEmpty())content.getChildren().add(paragraph("No mistakes this attempt. Keep checking each item's condition!"));
        for (Mistake mistake : game.getMistakes()) {
            StackPane art=new StackPane();art.setMinHeight(96);
            assets.sprite("/assets/trash/"+mistake.itemId()+".png",96,96).ifPresent(art.getChildren()::add);
            VBox card = new VBox(10, art,label(AssetManager.displayName(mistake.itemId(),mistake.itemName()), "card-title"),
                reviewBin("You chose",mistake.selectedCategory()),reviewBin("Try this bin",mistake.correctCategory()),
                paragraph("Why? "+mistake.explanation()),paragraph("In real life: "+switch(mistake.correctCategory()) {
                    case BIODEGRADABLE -> "Use suitable managed composting or organics collection; never leave food litter behind.";
                    case RECYCLABLE -> "Check that your collector accepts this exact material and condition.";
                    case RESIDUAL -> "Check reuse or dedicated collection options before ordinary disposal.";
                    case HAZARDOUS -> "Ask trained staff about dedicated collection. Keep clinical, pharmaceutical and battery waste separate.";
                }));
            if(mistake.shieldProtected())card.getChildren().add(paragraph("Shield protected your HP."));
            card.getStyleClass().add("learning-card"); content.getChildren().add(card);
        }
        content.getChildren().add(button("Back", game::closeReview, false));
        setCenter(scroll(content));
    }
    private Node reviewBin(String heading,WasteType type) {
        var art=new StackPane();String color=new String[]{"green","blue","gray","amber"}[type.ordinal()];
        assets.sprite("/assets/bins/"+color+".png",48,48).ifPresent(art.getChildren()::add);
        HBox row=new HBox(12,art,paragraph(heading+": "+type.getLabel()));row.setAlignment(Pos.CENTER_LEFT);return row;
    }
    private void showHighScores() { setCenter(menus().scores()); }
    private void showCelebration(boolean preview) {
        var level=preview ? game.getLevels().get(game.getPreviewLevel()-1) : game.getLevel();
        Runnable done=()->{presentation=null;if(preview)game.returnToLevelSelection();else showLearning();};
        presentation=new CleanupPresentation(level,assets,done,preview);
        if(!preview && gameplay!=null) {
            hud.update(game);
            feedback.setText("CORRECT — Level cleared!");
            visualCleanup=4;scenery.draw();board.draw();gameplay.applyCss();gameplay.layout();
            presentation.lastBoard(gameplaySurface.snapshot(null,null));
        }
        Button skip=button("Skip",done,true);
        VBox content=new VBox(12,presentation,skip);content.setAlignment(Pos.CENTER);
        VBox.setVgrow(presentation,Priority.ALWAYS);setCenter(content);skip.requestFocus();
    }
    private void showCleanupReview() {
        presentation=new CleanupPresentation(game.getLevel(),assets,()->{},false);presentation.review(false);
        ToggleGroup group=new ToggleGroup();ToggleButton before=new ToggleButton("Before"),after=new ToggleButton("After");
        before.setToggleGroup(group);after.setToggleGroup(group);before.setSelected(true);before.setId("cleanup-before");after.setId("cleanup-after");
        Label selected=label("Before · Dirty view","eyebrow");
        group.selectedToggleProperty().addListener((o,old,value)->{if(value==null){old.setSelected(true);return;}boolean clean=value==after;selected.setText(clean?"After · Clean view":"Before · Dirty view");presentation.review(clean);});
        HBox controls=new HBox(12,button("Back",game::closeCleanup,false),before,after,selected);controls.setAlignment(Pos.CENTER);
        VBox content=new VBox(8,presentation,controls);content.getStyleClass().add("cleanup-page");VBox.setVgrow(presentation,Priority.ALWAYS);setCenter(content);
    }
    private void showLearning() { presentation=null;setCenter(menus().learning()); }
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

    /** Surrounding scenery grows with the window; the gameplay assembly stays bounded. */
    private final class Scenery extends Pane {
        private final Canvas canvas = new Canvas();
        Scenery() { getChildren().add(canvas); }
        @Override protected void layoutChildren() { draw(); }
        void draw() {
            if (getWidth() <= 0 || getHeight() <= 0) return;
            canvas.setWidth(getWidth()); canvas.setHeight(getHeight());
            paintScenery(canvas.getGraphicsContext2D(), getWidth(), getHeight());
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
    }

    /** Pixels are derived from normalized engine coordinates only in this visual component. */
    private final class Board extends Pane {
        private final Canvas canvas = new Canvas();
        private final HBox bins = new HBox(0);
        private final Label[] binLabels = new Label[4];
        private final FallingItemView itemView = new FallingItemView(assets);
        private final PlayfieldEffects effects = new PlayfieldEffects(assets,effectClock);
        private final javafx.scene.image.ImageView[] binArt = new javafx.scene.image.ImageView[4];
        Board() {
            setMinHeight(250); setMinWidth(500);
            getStyleClass().add("board");
            for (TrashBin bin : game.getBins()) {
                Label label = label(new String[]{"BIO","RECYCLE","RESIDUAL","HAZARD"}[bin.column()], "bin");
                label.getStyleClass().add("bin-" + bin.column());
                label.setAlignment(Pos.TOP_CENTER); label.setMinWidth(0); label.setPrefWidth(1);
                label.setMaxWidth(Double.MAX_VALUE); label.setMaxHeight(Double.MAX_VALUE);
                label.setAlignment(Pos.TOP_CENTER);
                label.setAccessibleText((bin.column()+1)+" "+bin.type().getLabel());
                String symbol = switch(bin.column()) { case 0 -> "♧"; case 1 -> "♻"; case 2 -> "▤"; default -> "!"; };
                Label mark = label(symbol,"bin-symbol");
                String art = new String[]{"green","blue","gray","amber"}[bin.column()];
                StackPane visual = new StackPane(); visual.setMinHeight(144);visual.setPrefHeight(144);visual.setMaxHeight(144);
                visual.setAlignment(Pos.BOTTOM_CENTER);
                assets.sprite("/assets/bins/"+art+".png",144,144).ifPresent(sprite -> {
                    binArt[bin.column()]=sprite;visual.getChildren().add(sprite);
                });
                // Each approved bin already contains its own category symbol.
                label.setGraphic(visual); label.setContentDisplay(ContentDisplay.TOP); label.setGraphicTextGap(0);
                HBox.setHgrow(label, Priority.ALWAYS);
                bins.getChildren().add(label); binLabels[bin.column()] = label;
            }
            getChildren().addAll(canvas, effects, bins, itemView);
        }
        @Override protected void layoutChildren() { draw(); }
        void draw() {
            double width = getWidth(), height = getHeight();
            if (width <= 0 || height <= 0) return;
            canvas.setWidth(width); canvas.setHeight(height);
            GraphicsContext g = canvas.getGraphicsContext2D();
            g.clearRect(0, 0, width, height);
            g.setFill(Color.web("#0c2030", BOARD_BACKING_ALPHA)); g.fillRect(0, 0, width, height);
            g.setStroke(Color.web("#557b91")); g.setLineWidth(2); g.strokeRect(1,1,width-2,height-2);
            double laneWidth = width / 4;
            g.setStroke(Color.web("#ffffff", .28)); g.setLineWidth(1);
            for (int i = 1; i < 4; i++) g.strokeLine(i * laneWidth, 0, i * laneWidth, height - 214);
            bins.resizeRelocate(0, height - 214, width, 210);
            var challenge=game.getChallengeSnapshot().orElse(null);
            var item = challenge!=null && challenge.animation().isPresent()?null:game.getDisplayItem().orElse(null);
            if(challenge!=null) {
                var animation=challenge.animation().orElse(null);
                for(int category=0;category<4;category++) {
                    var type=WasteType.values()[category];double lane=challenge.order().indexOf(type),raise=0;
                    binLabels[category].setAccessibleText(((int)lane+1)+" "+type.getLabel());
                    if(animation!=null && animation.type()==ChallengeType.SHUFFLE) {
                        double f=animation.fraction(),stagingLane=category%2==0?.5:2.5;
                        double lift=category<2?-Math.min(120,Math.max(0,height-214-8)):0;
                        if(f<.5){lane=animation.from().indexOf(type)+(stagingLane-animation.from().indexOf(type))*f*2;raise=lift*f*2;}
                        else {lane=stagingLane+(animation.to().indexOf(type)-stagingLane)*(f-.5)*2;raise=lift*(2-2*f);}
                    }
                    binLabels[category].setTranslateX(Math.rint((lane-category)*laneWidth/2)*2);binLabels[category].setTranslateY(Math.rint(raise/2)*2);
                }
                boolean mutation=challenge.active(ChallengeType.MUTATION) || (animation!=null && animation.type()==ChallengeType.MUTATION);
                if(mutation) {
                    double fraction=animation!=null && animation.type()==ChallengeType.MUTATION?(animation.restoring()?1-animation.fraction():animation.fraction()):1;
                    double lineY=Math.floor(10+.4*Math.max(0,height-214-122));g.setFill(Color.web(challenge.remaining().getOrDefault(ChallengeType.MUTATION,0)<=3 && challenge.remaining().getOrDefault(ChallengeType.MUTATION,0)%2==0?"#bb817d":"#ee887b"));
                    for(int x=16;x<width*fraction-16;x+=12)g.fillRect(x,lineY+((x/12)%2)*2,12,2);
                    assets.image("/assets/ui/arcade/mutation-core.png").ifPresent(im->{g.setImageSmoothing(false);g.drawImage(im,4,lineY-12,24,24);});
                }
            }
            if(challenge==null)for(int i=0;i<4;i++){var label=binLabels[i];label.setTranslateX(0);label.setTranslateY(0);label.setAccessibleText((i+1)+" "+WasteType.values()[i].getLabel());}
            for (int i = 0; i < 4; i++) {
                var result = feedbackClock.highlighted();
                boolean wrong = result != null && game.getState()!=GameState.CHALLENGE;
                int left=challenge==null?0:challenge.remaining().getOrDefault(ChallengeType.SHUFFLE,0);
                binLabels[i].setStyle(left>0 && left<=3 && left%2==1 && !wrong?"-fx-border-color: #a69869;":"");
                binLabels[i].pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("incorrect"), wrong && result.selectedCategory().ordinal() == i);
                binLabels[i].pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("answer"), wrong && result.correctCategory().ordinal() == i);
            }
            double binSize=challenge!=null && challenge.animation().filter(a->a.type()==ChallengeType.SHUFFLE).isPresent()
                ?144-48*Math.sin(Math.PI*challenge.animation().orElseThrow().fraction()):144;
            for(int i=0;i<4;i++) if(binArt[i]!=null) AssetManager.fitSprite(binArt[i],laneWidth-18,binSize);
            itemView.setVisible(item!=null);
            double fallingHeight=Math.max(0,bins.getLayoutY());
            if (item == null) { for(var label:binLabels)label.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("selected"),false); effects.draw(width,fallingHeight,null,null);return; }
            itemView.show(item,width,Math.max(100,height-214));
            effects.draw(width,fallingHeight,itemView.objectBounds(),itemView.nameBounds());
            for (int i = 0; i < 4; i++) {
                binLabels[i].pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("selected"), i == game.getBins().get(item.column()).type().ordinal());
            }
        }

    }
}
