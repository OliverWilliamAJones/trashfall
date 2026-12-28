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
    private final org.binfinite.trashfall.engine.StoryDirector stories;
    private org.binfinite.trashfall.engine.StorySession story;
    private StoryView storyView;
    private StoryRecap recapPage;
    private long navigationVersion;
    private final org.binfinite.trashfall.audio.AudioService audio;
    private final org.binfinite.trashfall.audio.AudioPreferencesRepository preferences;
    private org.binfinite.trashfall.audio.AudioPreferences audioPreferences;
    public long navigationVersion(){return navigationVersion;}
    public java.util.Optional<org.binfinite.trashfall.engine.StorySession.Snapshot> storySnapshot(){return story==null?java.util.Optional.empty():java.util.Optional.of(story.snapshot());}
    public boolean isStoryActive(){return story!=null;}
    public void storyNext(){if(story!=null){story.next();if(storyView!=null)storyView.advance(0);}}
    public void storyPrevious(){if(story!=null){story.previous();if(storyView!=null)storyView.advance(0);}}
    public void storySkip(){if(story!=null){story.skip();if(storyView!=null)storyView.advance(0);}}
    org.binfinite.trashfall.audio.AudioService audioService(){return audio;}
    public void stopAudio(){audio.stopAll();}
    public void playSound(String cue){audio.play(cue);}
    static final double BOARD_BACKING_ALPHA=.75;
    private final GameEngine game;
    private final AssetManager assets;
    private final CorrectSortEffects correctSort;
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
    private CameoLayer cameo;
    private int viewAttempt = -1;
    private double visualCleanup;
    private CleanupPresentation presentation;
    private javafx.geometry.Rectangle2D terminalSource;
    private int celebratedAttempt = -1;
    private Node modalUnderlay;
    private SettingsPanel settings;
    private boolean hospitalExplained;
    /** Focus and engine pause freeze presentation clocks, including litter removal. */
    public void advancePresentation(double seconds) {
        if(storyView!=null){correctSort.clear();storyView.advance(seconds);return;}
        synchronizeScene();
        observeFeedback();
        correctSort.clock.advance(seconds,game.getState()!=GameState.PAUSED && CorrectSortEffects.visible(game.getState()));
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
    public GameScreen(GameEngine game, AssetManager assets) { this(game,assets,org.binfinite.trashfall.audio.AudioService.silent(),null,org.binfinite.trashfall.audio.AudioPreferences.defaults()); }
    public GameScreen(GameEngine game,AssetManager assets,org.binfinite.trashfall.audio.AudioService audio,org.binfinite.trashfall.audio.AudioPreferencesRepository preferences,org.binfinite.trashfall.audio.AudioPreferences audioPreferences) {
        this.game=game;this.assets=assets;correctSort=new CorrectSortEffects(assets);getChildren().add(correctSort);this.audio=audio;this.preferences=preferences;this.audioPreferences=audioPreferences;this.stories=new org.binfinite.trashfall.engine.StoryDirector(game);audio.configure(audioPreferences);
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
            if(newScene==null) { correctSort.clear();feedbackClock.clear(); effectClock.clear(); if(rewardToast!=null)rewardToast.refresh(feedbackClock); }
        });
    }
    public void disposeEffects(){correctSort.clear();if(board!=null)for(var pulse:board.pulses)if(pulse!=null){pulse.setX(1);pulse.setY(1);}}
    @Override protected void layoutChildren(){super.layoutChildren();drawCorrectSort();}
    private void drawCorrectSort(){
        if(board!=null && board.getScene()!=null && getWidth()>0 && getHeight()>0)board.updateConfettiAnchors();
        javafx.geometry.Rectangle2D destination=null;
        if(terminalSource!=null && presentation!=null && presentation.getWidth()>0){
            var frame=presentation.lastBoardFrame();var origin=sceneToLocal(presentation.localToScene(frame.getMinX(),frame.getMinY()));
            destination=new javafx.geometry.Rectangle2D(origin.getX(),origin.getY(),frame.getWidth(),frame.getHeight());
        }
        javafx.geometry.Rectangle2D modal=null;var panel=lookup(".overlay-panel");
        boolean paused=game.getState()==GameState.PAUSED;
        // The root layer must stay visually beneath the Pause controls, even on its first layout.
        correctSort.setVisible(!paused || (panel!=null && panel.getLayoutBounds().getWidth()>0));correctSort.setOpacity(paused?.35:1);
        if(paused && panel!=null){var b=sceneToLocal(panel.localToScene(panel.getLayoutBounds()));modal=new javafx.geometry.Rectangle2D(b.getMinX()-4,b.getMinY()-4,b.getWidth()+8,b.getHeight()+8);}
        correctSort.draw(getWidth(),getHeight(),terminalSource,destination,modal);correctSort.toFront();
    }
    private void resizeHud() { if(hud!=null) hud.setCompact(getWidth()<1000 || getHeight()<720); }
    public void setActionHandler(Consumer<Runnable> actions) { this.actions = actions; }
    public void render() {
        if(story!=null){correctSort.clear();return;}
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
                    Button retry = button(game.getMode()==GameMode.INFINITE ? "Play Again" : "Retry", this::requestRetry, true);
                    Button select = button("Level Select", game::returnToLevelSelection, false);
                    String details = "Score " + game.getScore() + " · Correct " + correctStatus() + " · Best: " + best(game.getScoreboardId());
                    gameplayLayer.getChildren().add(new GameplayOverlay("Game Over", details, retry, select,
                        button("Review Mistakes", game::reviewMistakes, false)));
                }
            } else {
                terminalSource=null;
                if(displayedState==GameState.LEVEL_COMPLETE && gameplaySurface!=null && gameplaySurface.getScene()!=null){
                    var b=sceneToLocal(gameplaySurface.localToScene(gameplaySurface.getLayoutBounds()));
                    terminalSource=new javafx.geometry.Rectangle2D(b.getMinX(),b.getMinY(),b.getWidth(),b.getHeight());
                }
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
            hud.update(game);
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
        drawCorrectSort();
    }
    private void observeFeedback() {
        correctSort.clock.observe(game.getAttemptId(),game.getState(),game.getLastResult().orElse(null));
        feedbackClock.observe(game.getAttemptId(),game.getState(),game.getLastResult().orElse(null),game.getRewardNotice().orElse(null));
        effectClock.observe(game.getAttemptId(),game.getState(),game.getActiveEffects(),game.getLastResult().orElse(null),game.getDisplayItem().orElse(null));
    }
    private MenuViews menus(){return new MenuViews(game,assets,actions,this::requestStartLevel,()->requestStart(true,1),type->showChallengeGuide(type,null),this::requestContinue,audio);}
    private void showStory(String id,boolean replay,Runnable done) {
        if(story!=null)return;correctSort.clear();navigationVersion++;audio.stopAll();
        var underlay=getCenter();
        story=stories.begin(id,replay,()->{story=null;storyView=null;navigationVersion++;audio.stopAll();setCenter(underlay);done.run();});
        storyView=new StoryView(story,assets,audio,actions);setCenter(storyView);requestFocus();
    }
    private void beforeLevel(int number,Runnable next){var scene=stories.beforeLevel(number);if(scene.isPresent())showStory(scene.get(),false,next);else next.run();}
    private void requestCampaignMenu(){var scene=stories.startScene();if(scene.isPresent())showStory(scene.get(),false,game::showLevelSelection);else game.showLevelSelection();}
    private void showRecap(){
        navigationVersion++;audio.stopAll();audio.play("ui-confirm");
        if(recapPage==null)recapPage=new StoryRecap(game.getProfile(),assets,id->actions.accept(()->showStory(id,true,this::showRecap)),()->actions.accept(this::showMenu));
        setCenter(recapPage);applyCss();layout();recapPage.restoreFocus();
    }
    private void requestRetry(){if(game.getMode()==GameMode.INFINITE)game.retry();else beforeLevel(game.getLevel().number(),game::retry);}
    private void requestStartLevel(int number) {
        if(!game.canSelectLevel(number))return;beforeLevel(number,()->requestStartLevelAfterStory(number));
    }
    private void requestStartLevelAfterStory(int number) {
        if(!game.canSelectLevel(number))return;
        var type=number==3?ChallengeType.MUTATION:number==4?ChallengeType.SHUFFLE:null;
        if(type!=null && !game.getProfile().tutorialSeen(type))showChallengeGuide(type,()->requestStart(false,number));else requestStart(false,number);
    }
    private void requestContinue(){int next=game.getLevel().number()+1;if(next<=5)beforeLevel(next,this::continueAfterStory);else game.continueLevel();}
    private void continueAfterStory() {
        int next=game.getLevel().number()+1;
        var type=next==3?ChallengeType.MUTATION:next==4?ChallengeType.SHUFFLE:null;
        if(type!=null && !game.getProfile().tutorialSeen(type))showChallengeGuide(type,game::continueLevel);else game.continueLevel();
    }
    private void showChallengeGuide(ChallengeType type,Runnable start) {
        Button back=button(start==null?"Close":"Back",this::closeModal,false);
        Button understood=button("Start level",()->{if(game.markTutorialSeen(type)){closeModal();start.run();}},true);
        var guide=new GameplayOverlay(TeachingViews.challengeTitle(type),"",start==null?new Button[]{back}:new Button[]{back,understood});
        var panel=(VBox)guide.lookup(".overlay-panel");panel.setMaxWidth(650);panel.getChildren().add(1,TeachingViews.challenge(type,assets));
        showModal(guide);back.requestFocus();
    }
    private void requestStart(boolean infinite,int number) {
        if(infinite && !game.canStartInfinite())return;
        Runnable start=()->{if(infinite)game.startInfinite();else game.startLevel(number);};
        if(hospitalExplained || (!infinite && number!=1)){start.run();return;}
        Button back=button("Back",this::closeModal,false);
        Button understood=button("Start level",()->{hospitalExplained=true;closeModal();start.run();},true);
        understood.setId("hospital-understood");
        var guide=new GameplayOverlay("Before you sort at the hospital","",back,understood);
        var panel=(VBox)guide.lookup(".overlay-panel");
        panel.getChildren().add(1,MenuViews.hospitalSafetyGuide());
        panel.setMaxWidth(620);
        showModal(guide);
        back.requestFocus();
    }
    private void showModal(Node modal) {
        if(modalUnderlay!=null)return;
        navigationVersion++;audio.stopAll();
        modalUnderlay=getCenter();modalUnderlay.setDisable(true);setCenter(new StackPane(modalUnderlay,modal));audio.play("ui-confirm");
        applyCss();layout();
    }
    private void closeModal() {
        if(modalUnderlay==null)return;
        navigationVersion++;audio.stopAll();
        modalUnderlay.setDisable(false);setCenter(modalUnderlay);modalUnderlay=null;settings=null;
        audio.play("ui-back");
        var gear=lookup("#settings-gear");if(gear!=null)gear.requestFocus();else requestFocus();
    }
    /** Escape cancels home confirmations/guidance before any gameplay pause command. */
    public boolean closeMenuModal() {
        if(modalUnderlay==null)return false;
        if(settings!=null)settings.cancelOrClose();else closeModal();return true;
    }
    /** Topmost modal first; ordinary pages share the visible Back button's callback. */
    public void escape(){
        if(story!=null){storySkip();return;}
        if(closeMenuModal())return;
        var back=BackNavigation.find(getCenter());if(back!=null){back.fire();return;}
        if(game.getState()==GameState.READY){showSettings();return;}
        if(game.getState()==GameState.RUNNING || game.getState()==GameState.FEEDBACK || game.getState()==GameState.CHALLENGE || game.getState()==GameState.PAUSED)game.togglePause();
    }
    private void showSettings() {
        if(game.getState()!=GameState.READY || modalUnderlay!=null)return;
        settings=new SettingsPanel(game,actions,this::closeModal,()->{hospitalExplained=false;celebratedAttempt=-1;},audio,preferences,audioPreferences,p->audioPreferences=p);
        showModal(settings);settings.focusDefault();
    }
    private void showMenu() {
        recapPage=null;navigationVersion++;
        Label title = label("TrashFall", "menu-title");
        Button start = button("Start Game", this::requestCampaignMenu, true);
        Button help = button("How to Play", game::showHelp, false);
        start.getStyleClass().add("menu-button"); help.getStyleClass().add("menu-button");
        Button scores=button("High Scores",game::showHighScores,false);scores.getStyleClass().add("menu-button");
        Button recap=button("Story Recap",this::showRecap,false);recap.getStyleClass().add("menu-button");
        VBox content = new VBox(14, title, start, help, scores,recap);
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
        gameplay.setPadding(new Insets(6)); gameplay.setMaxSize(1400, 940);
        scenery = new Scenery(); scenery.setMouseTransparent(true);
        cameo=new CameoLayer();
        gameplaySurface = new StackPane(scenery, gameplay,cameo){
            @Override protected void layoutChildren(){super.layoutChildren();gameplay.layout();cameo.draw();}
        };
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
            button("Drop / Space / Down / S", ()->{if(game.getState()==GameState.RUNNING)audio.play("hard-drop");game.hardDrop();}, true));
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
        Region actorHeadroom=new Region();actorHeadroom.setMinHeight(48);actorHeadroom.setPrefHeight(48);actorHeadroom.setMaxHeight(48);
        VBox left = new VBox(6, actorHeadroom, board, footer); left.setMinWidth(0);
        HBox.setHgrow(left, Priority.ALWAYS);
        Pane assembly=new Pane(left,hud){
            @Override protected void layoutChildren(){
                double w=getWidth(),h=getHeight();boolean narrow=w<1060;
                hud.setCompact(narrow || h<720);hud.setNarrow(narrow);hud.applyCss();
                double sidebar=hud.prefWidth(-1),gutter=Math.min(240,Math.max(0,w-500-sidebar-16));
                double boardWidth=w-gutter-sidebar-16;
                left.resizeRelocate(gutter,0,boardWidth,h);left.layout();
                hud.resizeRelocate(w-sidebar,0,sidebar,Math.min(h,hud.prefHeight(sidebar)));hud.layout();
            }
        };assembly.getStyleClass().add("gameplay-assembly");
        gameplay.setCenter(assembly);
    }
    private void showReview() {
        VBox content = new VBox(16, label("Learn for your next run", "title"), paragraph(ItemLessons.COLLECTION_NOTE));
        content.setAlignment(Pos.TOP_CENTER);content.setFillWidth(true);
        if(game.getMistakes().isEmpty())content.getChildren().add(paragraph("No mistakes to review. Nice sorting!"));
        for (Mistake mistake : game.getMistakes()) content.getChildren().add(TeachingViews.review(mistake,assets));
        BorderPane page=new BorderPane(scroll(content));
        page.setBottom(button("Back",game::closeReview,false));
        BorderPane.setMargin(page.getBottom(),new Insets(12,0,0,0));
        setCenter(page);
    }
    private void showHighScores() { setCenter(menus().scores()); }
    private void showCelebration(boolean preview) {
        var level=preview ? game.getLevels().get(game.getPreviewLevel()-1) : game.getLevel();
        Runnable done=()->{presentation=null;if(preview)game.returnToLevelSelection();else if(game.getLevel().number()==5 && game.getProfile().story().pendingEnding())showStory("ending",false,this::showLearning);else showLearning();};
        presentation=new CleanupPresentation(level,assets,done,preview);
        if(!preview && gameplay!=null) {
            hud.update(game);
            feedback.setText("CORRECT — Level cleared!");
            visualCleanup=4;scenery.draw();board.draw();gameplay.applyCss();gameplay.layout();
            // Capture only twice: pressed receiving sprite, then its neutral settled pose.
            int category=game.getLastResult().orElseThrow().correctCategory().ordinal();
            if(board.pulses[category]!=null){board.pulses[category].setX(1.02);board.pulses[category].setY(.96);}
            var pressed=gameplaySurface.snapshot(null,null);
            for(var pulse:board.pulses)if(pulse!=null){pulse.setX(1);pulse.setY(1);}
            presentation.lastBoard(pressed,gameplaySurface.snapshot(null,null));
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
    private void showLearning() { navigationVersion++;presentation=null;setCenter(menus().learning()); }
    private void showCompletion() {
        setCenter(centered(new VBox(20, label("CAMPAIGN COMPLETE", "eyebrow"),
            label("All five places cleared!", "title"),
            paragraph("You finished the campaign. You can replay any level or try Infinite Mode."),
            button("Return to menu", game::returnToMenu, true))));
    }
    private Button button(String text, Runnable action, boolean primary) {
        Button button = new Button(text);
        button.getStyleClass().add(primary ? "primary" : "secondary");
        button.setOnAction(event -> actions.accept(action));if(text.startsWith("Back"))BackNavigation.mark(button);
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
        content.setPadding(new Insets(20)); content.setMaxWidth(1090);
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

    /** Unclipped scenery-space sibling: only its drawing reads animation state. */
    private final class CameoLayer extends Pane {
        private final Canvas canvas=new Canvas();
        CameoLayer(){canvas.setManaged(false);setMinSize(0,0);setMouseTransparent(true);setId("showman-overlay");getChildren().add(canvas);}
        @Override protected void layoutChildren(){draw();}
        void draw(){
            double w=getWidth(),h=getHeight();if(w<=0 || h<=0)return;
            canvas.setWidth(w);canvas.setHeight(h);var g=canvas.getGraphicsContext2D();g.clearRect(0,0,w,h);
            if(board==null || board.getScene()==null)return;
            var animation=game.getChallengeSnapshot().flatMap(ChallengeSnapshot::animation).orElse(null);if(animation==null)return;
            var b=sceneToLocal(board.localToScene(board.getLayoutBounds()));
            var rect=new javafx.geometry.Rectangle2D(b.getMinX(),b.getMinY(),b.getWidth(),b.getHeight());
            double lineY=10+.4*Math.max(0,b.getHeight()-214-122);
            var box=ShowmanCameo.placement(rect,w,h,animation.type(),lineY);
            String frame=ShowmanFrames.challenge(animation.type(),animation.restoring(),animation.fraction());
            assets.image(ShowmanFrames.path(frame)).ifPresent(im->{
                g.save();g.setImageSmoothing(false);
                if(animation.type()==ChallengeType.MUTATION){g.translate(box.getMinX()+box.getWidth(),box.getMinY());g.scale(-1,1);g.drawImage(im,0,0,box.getWidth(),box.getHeight());}
                else g.drawImage(im,box.getMinX(),box.getMinY(),box.getWidth(),box.getHeight());
                g.restore();
            });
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
        private final javafx.scene.transform.Scale[] pulses=new javafx.scene.transform.Scale[4];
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
                    binArt[bin.column()]=sprite;pulses[bin.column()]=new javafx.scene.transform.Scale();sprite.getTransforms().add(pulses[bin.column()]);visual.getChildren().add(sprite);
                });
                // Each approved bin already contains its own category symbol.
                label.setGraphic(visual); label.setContentDisplay(ContentDisplay.TOP); label.setGraphicTextGap(0);
                HBox.setHgrow(label, Priority.ALWAYS);
                bins.getChildren().add(label); binLabels[bin.column()] = label;
            }
            getChildren().addAll(canvas, effects, bins, itemView);
        }
        void updateConfettiAnchors(){
            var protectedAreas=new java.util.ArrayList<javafx.geometry.Rectangle2D>();
            if(itemView.isVisible())for(var b:java.util.List.of(itemView.objectBounds(),itemView.nameBounds())){
                var r=GameScreen.this.sceneToLocal(localToScene(b));protectedAreas.add(new javafx.geometry.Rectangle2D(r.getMinX()/GameScreen.this.getWidth(),r.getMinY()/GameScreen.this.getHeight(),r.getWidth()/GameScreen.this.getWidth(),r.getHeight()/GameScreen.this.getHeight()));
            }
            correctSort.protect(protectedAreas);
            for(int i=0;i<4;i++)if(binArt[i]!=null){
                var bounds=GameScreen.this.sceneToLocal(binArt[i].localToScene(binArt[i].getBoundsInLocal()));
                correctSort.anchor(WasteType.values()[i],new javafx.geometry.Rectangle2D(bounds.getMinX()/GameScreen.this.getWidth(),
                    (bounds.getMinY()+bounds.getHeight()*.08)/GameScreen.this.getHeight(),bounds.getWidth()/GameScreen.this.getWidth(),bounds.getHeight()/GameScreen.this.getHeight()));
            }
        }
        @Override protected void layoutChildren() { draw();bins.layout();drawCorrectSort(); }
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
                    double fraction=animation!=null && animation.type()==ChallengeType.MUTATION?(animation.restoring()?1-animation.fraction():Math.clamp((animation.fraction()-.47)/.30,0,1)):1;
                    double lineY=Math.floor(10+.4*Math.max(0,height-214-122));g.setFill(Color.web(challenge.remaining().getOrDefault(ChallengeType.MUTATION,0)<=3 && challenge.remaining().getOrDefault(ChallengeType.MUTATION,0)%2==0?"#bb817d":"#ee887b"));
                    g.setStroke(Color.web("#102333"));g.setLineWidth(6);g.strokeLine(16,lineY+2,Math.max(16,width*fraction-16),lineY+2);
                    for(int x=16;x<width*fraction-16;x+=12)g.fillRect(x,lineY+((x/12)%2),12,4);
                    assets.image("/assets/ui/arcade/mutation-core.png").ifPresent(im->{g.setImageSmoothing(false);g.drawImage(im,4,lineY-12,24,24);});
                }
            }
            if(challenge==null)for(int i=0;i<4;i++){var label=binLabels[i];label.setTranslateX(0);label.setTranslateY(0);label.setAccessibleText((i+1)+" "+WasteType.values()[i].getLabel());}
            for (int i = 0; i < 4; i++) {
                var result = feedbackClock.highlighted();
                boolean wrong = result != null && game.getState()!=GameState.CHALLENGE;
                binLabels[i].pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("incorrect"), wrong && result.selectedCategory().ordinal() == i);
                binLabels[i].pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("answer"), wrong && result.correctCategory().ordinal() == i);
            }
            double binSize=challenge!=null && challenge.animation().filter(a->a.type()==ChallengeType.SHUFFLE).isPresent()
                ?144-48*Math.sin(Math.PI*challenge.animation().orElseThrow().fraction()):144;
            for(int i=0;i<4;i++) if(binArt[i]!=null){
                AssetManager.fitSprite(binArt[i],laneWidth-18,binSize);
                var bounds=binArt[i].getLayoutBounds();double pulse=correctSort.clock.pulse(WasteType.values()[i]);
                pulses[i].setPivotX(bounds.getMinX()+bounds.getWidth()/2);pulses[i].setPivotY(bounds.getMaxY());
                pulses[i].setX(1+.02*pulse);pulses[i].setY(1-.04*pulse);
            }
            if(cameo!=null)cameo.draw();
            itemView.setVisible(item!=null);
            double fallingHeight=Math.max(0,bins.getLayoutY());
            if (item == null) { itemView.showMutationCue(false); for(var label:binLabels)label.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("selected"),false); effects.draw(width,fallingHeight,null,null);return; }
            itemView.show(item,width,Math.max(100,height-214));
            itemView.showMutationCue(challenge!=null && challenge.active(ChallengeType.MUTATION)
                    && game.getActiveItem().isPresent() && !item.transformed()
                    && item.y()<challenge.mutationThreshold());
            effects.draw(width,fallingHeight,itemView.objectBounds(),itemView.nameBounds());
            for (int i = 0; i < 4; i++) {
                binLabels[i].pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("selected"), i == game.getBins().get(item.column()).type().ordinal());
            }
        }

    }
}
