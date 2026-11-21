package org.binfinite.trashfall.fx;

import javafx.application.Platform;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import org.binfinite.trashfall.engine.*;
import org.binfinite.trashfall.model.GameState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

/** Opt-in real JavaFX toolkit test. Does not use sleeps or ship test shortcuts in the game. */
@EnabledIfSystemProperty(named = "trashfall.guiTests", matches = "true")
class GuiSmokeTest {
    private GameEngine game;
    private GameScreen screen;
    private Scene scene;
    private Stage stage;
    private GameController controller;
    private Stage focusWindow;
    private final TrashCatalog catalog = new TrashCatalog();

    @Test void rendersAllScreensAndRoutesFreshKeyEvents() throws Exception {
        Platform.startup(() -> { });
        onFx(() -> {
            game = new GameEngine(StandardLevels.all(), catalog, new Random(42));
            screen = new GameScreen(game, new AssetManager());
            scene = new Scene(screen, 1040, 780);
            scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());
            stage = new Stage(); stage.setTitle("TrashFall GUI verification"); stage.setScene(scene);
            controller = new GameController(game, screen, scene, stage);
            stage.show(); stage.requestFocus(); screen.render();
        });
        try {
            onFx(() -> {
                click("Start Game"); click("Level 1 · Hospital\nAvailable\nBest: —"); game.update(1);
                focusWindow = new Stage(); focusWindow.setTitle("TrashFall focus test");
                focusWindow.setScene(new Scene(new javafx.scene.layout.StackPane(), 200, 100));
                focusWindow.show(); focusWindow.requestFocus();
            });
            onFx(() -> {
                assertEquals(GameState.PAUSED, game.getState(), "Losing window focus must pause");
                var frozen = game.getActiveItem(); game.update(100); assertEquals(frozen, game.getActiveItem());
                focusWindow.close(); stage.requestFocus();
            });
            onFx(() -> {
                assertEquals(GameState.PAUSED, game.getState(), "Regaining focus must not auto-resume");
                game.returnToMenu(); screen.render();
            });
            onFx(() -> {
                capture("01-menu");
                click("High Scores"); checkScores();capture("scores-empty"); click("Back");
                click("How to Play"); checkHelp(); capture("02-help"); click("Back to menu");
                click("Start Game");
                assertEquals(GameState.LEVEL_SELECTION, game.getState());
                assertTrue(game.getActiveItem().isEmpty());
                Button locked = findButton("Level 2 · School\nLocked\nBest: —\nComplete Level 1 to unlock");
                assertTrue(locked.isDisabled()); locked.fire(); assertTrue(game.getActiveItem().isEmpty());
                assertTrue(findButton("Infinite Mode\nLocked\nBest: —\nClear all five levels to unlock").isDisabled());
                capture("selection-normal");screen.resize(1870,1000);capture("selection-maximized");screen.resize(1040,780);click("Back");
                stage.setWidth(900); stage.setHeight(700); screen.resize(884, 661);
                capture("menu-minimum"); click("Start Game"); capture("selection-minimum");
                stage.setWidth(1040); stage.setHeight(819); screen.resize(1040, 780);
                Button levelButton = findButton("Level 1 · Hospital\nAvailable\nBest: —");
                levelButton.requestFocus();
                Event.fireEvent(levelButton, new KeyEvent(KeyEvent.KEY_PRESSED, " ", " ", KeyCode.SPACE, false, false, false, false));
                Event.fireEvent(levelButton, new KeyEvent(KeyEvent.KEY_RELEASED, " ", " ", KeyCode.SPACE, false, false, false, false));
                finishStory();
                var entryGuide=screen.lookup("#hospital-understood");if(entryGuide!=null){((Button)entryGuide).fire();screen.render();}
                assertEquals(GameState.RUNNING, game.getState());
                assertEquals(0, game.getScore()); assertEquals(3, game.getHp()); assertEquals(0, game.getActiveItem().orElseThrow().y());
                assertTrue(stage.isFocused(), "Keyboard smoke test needs the test window focused");
                capture("standard-normal");
                // Mouse button actions route through the existing controller too.
                int initialColumn = game.getActiveItem().orElseThrow().column();
                click("Right / D  →"); assertEquals(Math.min(3, initialColumn + 1), game.getActiveItem().orElseThrow().column());
                click("←  Left / A");
                route(true);
                key(KeyEvent.KEY_PRESSED, KeyCode.SPACE);
                for (int i = 0; i < 30; i++) key(KeyEvent.KEY_PRESSED, KeyCode.SPACE);
                assertEquals(1, game.getScore()); assertEquals(3, game.getHp());
                key(KeyEvent.KEY_RELEASED, KeyCode.SPACE);
                for (KeyCode drop : new KeyCode[]{KeyCode.DOWN, KeyCode.S}) {
                    route(true); int score = game.getScore();
                    key(KeyEvent.KEY_PRESSED, drop); key(KeyEvent.KEY_PRESSED, drop);
                    key(KeyEvent.KEY_PRESSED, KeyCode.SPACE);
                    assertEquals(score + 1, game.getScore());
                    key(KeyEvent.KEY_RELEASED, drop); key(KeyEvent.KEY_RELEASED, KeyCode.SPACE);
                }
                int before = game.getActiveItem().orElseThrow().column();
                key(KeyEvent.KEY_PRESSED, KeyCode.RIGHT); key(KeyEvent.KEY_PRESSED, KeyCode.RIGHT);
                assertEquals(Math.min(3, before + 1), game.getActiveItem().orElseThrow().column());
                key(KeyEvent.KEY_RELEASED, KeyCode.RIGHT);
                key(KeyEvent.KEY_PRESSED, KeyCode.ESCAPE); key(KeyEvent.KEY_RELEASED, KeyCode.ESCAPE);
                var frozen = game.getActiveItem(); game.update(500); assertEquals(frozen, game.getActiveItem());
                Node preservedBoard = screen.lookup(".board");
                capture("03-pause");
                screen.resize(884,661); capture("pause-minimum"); screen.resize(1040,780); stage.setMaximized(true); screen.resize(1870,1000); capture("pause-maximized"); stage.setMaximized(false); screen.resize(1040,780);
                Button resumeButton = findButton("Resume"); resumeButton.requestFocus();
                int pausedScore = game.getScore();
                Event.fireEvent(resumeButton, new KeyEvent(KeyEvent.KEY_PRESSED, " ", " ", KeyCode.SPACE, false, false, false, false));
                Event.fireEvent(resumeButton, new KeyEvent(KeyEvent.KEY_RELEASED, " ", " ", KeyCode.SPACE, false, false, false, false));
                screen.render(); assertEquals(GameState.RUNNING, game.getState());
                assertEquals(pausedScore, game.getScore()); assertEquals(frozen, game.getActiveItem());
                assertSame(preservedBoard, screen.lookup(".board"));
                sort(false); capture("04-incorrect"); game.update(GameTiming.WRONG_TRANSITION_SECONDS); screen.render();
                sort(false); game.update(GameTiming.WRONG_TRANSITION_SECONDS); screen.render(); sort(false); capture("05-game-over");
                screen.resize(884,661); capture("gameover-minimum"); screen.resize(1040,780);
                assertSame(preservedBoard, screen.lookup(".board"));
                click("Review Mistakes"); capture("review-failed"); click("Back");
                assertEquals(GameState.GAME_OVER, game.getState());
                click("Retry"); assertEquals(0, game.getScore()); assertEquals(3, game.getHp());
                sort(false); game.update(GameTiming.WRONG_TRANSITION_SECONDS); screen.render();
                int expectedLevelScore = 0;
                for (int level = 1; level <= 5; level++) {
                    expectedLevelScore = 0;
                    if(level==2)screen.resize(1040,780);
                    capture("level-" + level + "-play");
                    if (level == 2) {
                        capture("school-normal"); screen.resize(884,661);capture("school-minimum");screen.resize(1040,780);
                    }
                    if (level == 1) {
                        stage.setWidth(900); stage.setHeight(700);
                        screen.resize(884, 661); capture("06-minimum-size");
                        stage.setWidth(1300); stage.setHeight(900);
                        screen.resize(1284, 861); capture("07-large-size");
                    }
                    while (game.getState() == GameState.RUNNING) {
                        sort(true); screen.advancePresentation(.25); expectedLevelScore += game.getLastResult().orElseThrow().awardedPoints();
                        if (game.getRewardNotice().isPresent() && game.getCombo() % game.getLevel().powerUpComboInterval() == 0)
                            capture("effects-level-" + level);
                    }
                    assertEquals(GameState.LEVEL_COMPLETE, game.getState());
                    assertTrue(findButton("Skip").isVisible());
                    capture("level-" + level + "-celebration");
                    screen.advancePresentation(2);capture("cleanup-wipe-"+level);
                    if(level==1)click("Skip");else screen.advancePresentation(3);finishStory();
                    capture("level-" + level + "-cards");
                    int savedScore=game.getScore(); var savedEntries=game.getHighScores();
                    click("View Cleanup");click("After");screen.advancePresentation(.5);capture("cleanup-after-"+level);
                    click("Before");screen.advancePresentation(.5);capture("cleanup-before-"+level);click("Back");assertEquals(savedScore,game.getScore());assertEquals(savedEntries,game.getHighScores());
                    if (level == 1) { click("Review Mistakes"); capture("review-completed"); click("Back"); assertEquals(GameState.LEVEL_COMPLETE, game.getState()); }
                    click(level == 5 ? "Continue to final results" : "Continue to next level");
                }
                assertEquals(GameState.CAMPAIGN_COMPLETE, game.getState()); assertEquals(expectedLevelScore, game.getScore());
                capture("08-campaign-complete"); click("Return to menu");
                click("High Scores");checkScores();capture("scores-populated");click("Back");
                assertEquals(GameState.READY, game.getState());
                var sampleAssets = new AssetManager();
                assertTrue(sampleAssets.image("/assets/missing.png").isEmpty());
                assertTrue(sampleAssets.image("/assets/ui/flatus/gdp_icons.png").isPresent());
                for(String id:java.util.List.of("banana-peel","plastic-bottle","snack-wrapper")) {
                    var tile=sampleAssets.itemTile(id,"Full condition");
                    assertEquals("",tile.getText()); assertTrue(tile.getStyleClass().contains("sprite-item"));
                    var sprite=(javafx.scene.image.ImageView)tile.getGraphic();
                    assertFalse(sprite.isSmooth());assertTrue(sprite.isPreserveRatio());
                    assertTrue(Math.max(sprite.getFitWidth(),sprite.getFitHeight())<=112);
                    assertEquals(Math.floor(sprite.getFitWidth()/sprite.getImage().getWidth()),sprite.getFitWidth()/sprite.getImage().getWidth());assertEquals("Full condition",tile.getAccessibleText());
                }
                var icon = (javafx.scene.image.ImageView) sampleAssets.uiIcon(121,23,9,8,2,"HP");
                assertFalse(icon.isSmooth()); assertEquals(18,icon.getFitWidth());
                assertEquals("Unknown sample",sampleAssets.itemTile("missing","Unknown sample").getText());
                // Re-layout does not restart the sequence; review never advances to another screen.
                var finished=new java.util.concurrent.atomic.AtomicInteger();
                var visual=new CleanupPresentation(game.getLevels().getFirst(),new AssetManager(),finished::incrementAndGet,false);
                visual.resize(1040,700);visual.layout();visual.advance(2);
                visual.resize(884,550);visual.layout();visual.resize(1870,900);visual.layout();
                visual.advance(2.79);assertEquals(0,finished.get());visual.advance(.02);assertEquals(1,finished.get());
                visual.advance(100);assertEquals(1,finished.get());
                var reviewVisual=new CleanupPresentation(game.getLevels().getFirst(),new AssetManager(),finished::incrementAndGet,false);
                reviewVisual.review(false);reviewVisual.advance(100);reviewVisual.review(true);reviewVisual.advance(100);assertEquals(1,finished.get());
                // Developer preview is isolated, explicit, and cannot create records.
                controller.stop();
                Path previewRoot;
                try {previewRoot=Files.createTempDirectory("trashfall-preview-test-");} catch(java.io.IOException ex){throw new AssertionError(ex);}
                game=new GameEngine(new org.binfinite.trashfall.model.LaunchConfig(true,previewRoot.resolve("progress.properties")));
                screen=new GameScreen(game,new AssetManager());scene=new Scene(screen,1040,780);
                scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());stage.setScene(scene);
                controller=new GameController(game,screen,scene,stage);screen.render();
                click("Start Game");
                byte[] discoveryBeforePreview;try{discoveryBeforePreview=Files.readAllBytes(previewRoot.resolve("dev-progress.properties"));}catch(java.io.IOException ex){throw new AssertionError(ex);}
                click("Preview cleanup (no records)");assertEquals(GameState.CLEANUP_PREVIEW,game.getState());
                capture("developer-preview-normal");screen.resize(884,661);screen.advancePresentation(2);capture("developer-preview-minimum");
                screen.resize(1870,1000);capture("developer-preview-maximized");
                click("Skip");assertEquals(GameState.LEVEL_SELECTION,game.getState());assertTrue(game.getHighScores().isEmpty());assertTrue(game.getProfile().completed().isEmpty());
                click("Preview cleanup (no records)");screen.advancePresentation(5);screen.render();assertEquals(GameState.LEVEL_SELECTION,game.getState());
                try(var files=Files.list(previewRoot)){assertEquals(1,files.count());assertArrayEquals(discoveryBeforePreview,Files.readAllBytes(previewRoot.resolve("dev-progress.properties")),"Cleanup previews cannot change story discovery or progress");}catch(java.io.IOException ex){throw new AssertionError(ex);}
                // Infinite reuses this same board while scenery changes around the active item.
                screen.resize(1040,780);capture("infinite-selection-developer");
                Button infiniteButton=findButton("Infinite Mode\nAvailable\nBest: —");infiniteButton.requestFocus();
                Event.fireEvent(infiniteButton,new KeyEvent(KeyEvent.KEY_PRESSED," "," ",KeyCode.SPACE,false,false,false,false));
                Event.fireEvent(infiniteButton,new KeyEvent(KeyEvent.KEY_RELEASED," "," ",KeyCode.SPACE,false,false,false,false));
                screen.render();assertTrue(game.getActiveItem().isEmpty(),"Infinite must explain Hospital sharps before any scene can sort");
                var understood=(Button)screen.lookup("#hospital-understood");assertNotNull(understood);understood.requestFocus();
                Event.fireEvent(understood,new KeyEvent(KeyEvent.KEY_PRESSED," "," ",KeyCode.SPACE,false,false,false,false));
                Event.fireEvent(understood,new KeyEvent(KeyEvent.KEY_RELEASED," "," ",KeyCode.SPACE,false,false,false,false));
                screen.render();assertEquals(0,game.getScore());assertEquals(0,game.getActiveItem().orElseThrow().y());
                assertEquals(org.binfinite.trashfall.model.GameMode.INFINITE,game.getMode());
                var infiniteBoard=screen.lookup(".board");
                capture("infinite-normal");screen.resize(884,661);capture("infinite-minimum");
                screen.resize(1870,1000);capture("infinite-maximized");screen.resize(1040,780);
                for(int sceneNumber=1;sceneNumber<=7;sceneNumber++) {
                    while(game.getInfiniteSnapshot().orElseThrow().phase()==org.binfinite.trashfall.model.CleanupPhase.CLEANING)sort(true);
                    assertEquals(sceneNumber,game.getInfiniteSnapshot().orElseThrow().sceneOrdinal());
                    capture("infinite-hold-"+sceneNumber);
                    var activeBefore=game.getActiveItem().orElseThrow();
                    game.update(.1);screen.render();assertEquals(activeBefore.id(),game.getActiveItem().orElseThrow().id());advancePlay(1.2);
                    assertTrue(game.getActiveItem().isPresent());assertSame(infiniteBoard,screen.lookup(".board"));
                    capture("infinite-transition-"+sceneNumber);
                    var scenery = game.getInfiniteSnapshot().orElseThrow();
                    if(scenery.setting().themeId().equals("school") || scenery.incoming().orElseThrow().themeId().equals("school")) capture("school-infinite-transition");
                    if(sceneNumber==1) {
                        click("Pause");var pausedScene=game.getInfiniteSnapshot();var pausedItem=game.getActiveItem();
                        game.update(10);screen.advancePresentation(10);screen.resize(884,661);capture("infinite-pause-minimum");
                        assertEquals(pausedScene,game.getInfiniteSnapshot());assertEquals(pausedItem,game.getActiveItem());
                        click("Resume");screen.resize(1040,780);
                    }
                    sort(true); // A fresh generic item stays alive across the incoming boundary.
                    advancePlay(.3);assertEquals(sceneNumber+1,game.getInfiniteSnapshot().orElseThrow().sceneOrdinal());
                    assertSame(infiniteBoard,screen.lookup(".board"));assertEquals(0,game.getInfiniteSnapshot().orElseThrow().cleanupProgress());
                    sort(true);assertEquals(0,game.getInfiniteSnapshot().orElseThrow().cleanupProgress());
                }
                while(game.getState()!=GameState.GAME_OVER){sort(false);game.update(.5);screen.render();}
                capture("infinite-gameover");screen.resize(884,661);capture("infinite-gameover-minimum");screen.resize(1040,780);
                assertTrue(game.getBest("infinite").isPresent());click("Review Mistakes");click("Back");
                int finalizedCount=game.getHighScores().size();click("Play Again");assertEquals(0,game.getScore());assertEquals(1,game.getInfiniteSnapshot().orElseThrow().sceneOrdinal());
                assertTrue(game.getActiveEffects().isEmpty());click("Pause");click("Level Select");assertEquals(finalizedCount,game.getHighScores().size());
                capture("infinite-selection-best");
                game.returnToMenu();screen.render();click("High Scores");checkScores();capture("developer-scores");click("Back");
                // Test-only in-memory fixture: exercise all indicators and Shield feedback together.
                controller.stop();
                var sample = StandardLevels.all().getFirst();
                game = new GameEngine(java.util.List.of(new org.binfinite.trashfall.model.LevelConfig(1,"School","school",100,100,1,
                    java.util.List.of("banana-peel"),sample.facts())),catalog,new Random(42),new Random() {
                        @Override public int nextInt(int bound) { return 0; }
                    });
                screen = new GameScreen(game,new AssetManager());scene = new Scene(screen,1040,780);
                scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());
                stage.setScene(scene);controller = new GameController(game,screen,scene,stage);screen.render();
                game.startCampaign();sort(true);sort(true);sort(true);
                assertEquals(3,game.getActiveEffects().size());
                stage.setWidth(1056);stage.setHeight(819);screen.resize(1040,780);capture("all-effects-normal");
                stage.setMaximized(true);screen.resize(1870,1000);capture("all-effects-maximized");stage.setMaximized(false);
                stage.setWidth(900);stage.setHeight(700);screen.resize(884,661);capture("all-effects-minimum");
                game.pause(); screen.render();capture("school-pause");game.resume();screen.render();
                sort(false);assertTrue(game.getLastResult().orElseThrow().damagePrevented());
                assertTrue(screen.lookupAll(".feedback").stream().anyMatch(node -> node instanceof javafx.scene.control.Label label && label.getText().contains("Shield used")));
                capture("shield-correction-minimum");
                game.update(.5);screen.render();assertEquals(2,game.getActiveEffects().size());
                for (int mistake = 0; mistake < 3; mistake++) { sort(false); game.update(.5); screen.render(); }
                assertEquals(GameState.GAME_OVER, game.getState());click("Retry");
                assertTrue(game.getActiveEffects().isEmpty());assertTrue(game.getRewardNotice().isEmpty());
                assertTrue(((javafx.scene.control.Label)screen.lookup(".reward-announcement")).getText().isEmpty());
                capture("retry-hud-clear");sort(true);
                screen.resize(1040,780);captureItem("bottle-label-normal",new org.binfinite.trashfall.model.ItemView("plastic-bottle","Clean empty PET drink bottle",1,.3));
                screen.resize(884,661);
                String longName="Clean empty PET drink bottle, rinsed with no liquid remaining (long condition layout fixture)";
                captureItem("long-left",new org.binfinite.trashfall.model.ItemView("plastic-bottle",longName,0,0));
                captureItem("long-right",new org.binfinite.trashfall.model.ItemView("plastic-bottle",longName,3,0));
                captureItem("long-landing",new org.binfinite.trashfall.model.ItemView("plastic-bottle",longName,3,1));
                captureItem("fallback-name",new org.binfinite.trashfall.model.ItemView("contaminated-dressing","Blood-contaminated clinical dressing",0,1));
                game.returnToMenu();screen.render();assertTrue(game.getRewardNotice().isEmpty());
                game.startCampaign();screen.render();assertTrue(game.getActiveEffects().isEmpty());capture("new-run-hud-clear");
                controller.stop();
                game=new GameEngine(StandardLevels.all(),catalog,new Random(42),new Random(){@Override public int nextInt(int bound){return 0;}},
                    new Random(0),org.binfinite.trashfall.model.InfiniteConfig.standard(),new org.binfinite.trashfall.model.ProgressProfile(5));
                screen=new GameScreen(game,new AssetManager());scene=new Scene(screen,1040,780);
                scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());stage.setScene(scene);
                controller=new GameController(game,screen,scene,stage);game.startInfinite();screen.render();
                for(int i=0;i<36;i++)sort(true);
                assertEquals(3,game.getActiveEffects().size());screen.resize(1040,780);capture("infinite-effects-normal");
                screen.resize(1870,1000);capture("infinite-effects-maximized");
                screen.resize(884,661);capture("infinite-effects-minimum");
                game.pause();screen.render();capture("infinite-effects-pause");
                game.returnToMenu();screen.render();
                try {
                    var repo=new org.binfinite.trashfall.storage.HighScoreRepository(Files.createTempDirectory("trashfall-score-ui-").resolve("scores.properties"));
                    var entries=new java.util.ArrayList<org.binfinite.trashfall.model.HighScoreEntry>();
                    for(String id:org.binfinite.trashfall.model.HighScoreEntry.BOARDS)for(int i=0;i<5;i++)entries.add(new org.binfinite.trashfall.model.HighScoreEntry(id,100-i,java.time.Instant.parse("2026-10-30T12:00:00Z").plusSeconds(i)));
                    repo.save(entries);game.configureHighScores(repo,java.time.Clock.systemUTC());
                }catch(java.io.IOException failure){throw new AssertionError(failure);}
                shadeStudy();click("High Scores");checkScores();screen.resize(1040,780);capture("scores-five-normal");screen.resize(884,661);capture("scores-five-minimum");click("Back");
            });
        } finally {
            onFx(() -> { controller.stop(); stage.close(); });
            Platform.exit();
        }
    }
    private void shadeStudy() {
        for(String theme:java.util.List.of("hospital","mall","city")) {
            var canvas=new javafx.scene.canvas.Canvas(960,540);var g=canvas.getGraphicsContext2D();
            SceneScenery.paint(g,960,540,theme,new AssetManager(),0);
            for(int i=0;i<3;i++){g.setFill(javafx.scene.paint.Color.web("#0c2030",.65+i*.10));g.fillRect(i*320+8,35,304,490);g.setFill(javafx.scene.paint.Color.WHITE);g.fillText(Integer.toString(65+i*10)+"%",i*320+20,28);}
            var old=screen.getCenter();screen.setCenter(new javafx.scene.layout.StackPane(canvas));capture("alpha-study-"+theme);screen.setCenter(old);
        }
    }
    private void checkHelp() {
        screen.applyCss();screen.layout();
        var tabs=(javafx.scene.control.TabPane)screen.lookup("#help-tabs");assertEquals(6,tabs.getTabs().size());
        for(int i=0;i<6;i++){tabs.getSelectionModel().select(i);screen.applyCss();screen.layout();
            String content=tabs.getTabs().get(i).getContent().toString();assertNotNull(content);capture("help-tab-"+i);
            var scroll=(javafx.scene.control.ScrollPane)tabs.getTabs().get(i).getContent();
            var body=(javafx.scene.layout.VBox)scroll.getContent();
            String required=new String[]{"Instant drop","local collection","half speed","Appears in:","correct sorts","Closing the window"}[i];
            assertTrue(body.lookupAll(".label").stream().anyMatch(n->n instanceof javafx.scene.control.Label l && l.getText().contains(required)),"Tabs retain full accessible guidance: "+required);
            for(double[] size:new double[][]{{884,661},{1040,780},{1870,1000}}) {
                screen.resize(size[0],size[1]);screen.applyCss();screen.layout();
                for(var node:body.lookupAll(".label")) {
                    var label=(javafx.scene.control.Label)node;
                    assertEquals("Jersey 20",label.getFont().getFamily(),label.getText());
                    assertTrue(label.getFont().getSize()>=16,label.getText());
                }
                if(i==1) {
                    var cards=(javafx.scene.layout.GridPane)screen.lookup("#sorting-cards");assertEquals(4,cards.getChildren().size());
                    for(var card:cards.getChildren()) {
                        assertTrue(card.getBoundsInParent().getHeight()<650,"No vertically expanding bin row");
                        assertTrue(card.getBoundsInParent().getMaxX()<=cards.getWidth()+1,"Cards fit their grid");
                    }
                    assertTrue(body.lookupAll(".item-tile").isEmpty(),"Education uses transparent sprites");
                }
                if(i==0) {
                    var demo=(javafx.scene.layout.GridPane)screen.lookup("#controls-demo");
                    for(var child:demo.getChildren())assertTrue(child.getBoundsInParent().getMaxX()<=demo.getWidth()+1,"Demo contained horizontally");
                }
                if(i==2) {
                    var values=(javafx.scene.layout.GridPane)screen.lookup("#reward-milestones");assertEquals(12,values.getChildren().size());
                    for(String expected:java.util.List.of("Every 5","Every 6","Every 8","Every 10","Every 12"))
                        assertTrue(values.getChildren().stream().anyMatch(n->n instanceof javafx.scene.control.Label l && l.getText().equals(expected+" correct")));
                }
                capture("polish-help-"+i+"-"+(int)size[0]);
            }
        }
        screen.resize(1040,780);
        tabs.getSelectionModel().selectFirst();
    }
    @SuppressWarnings("unchecked") private void checkScores() {
        screen.applyCss();screen.layout();
        var mode=(javafx.scene.control.ComboBox<String>)screen.lookup("#score-mode");
        var level=(javafx.scene.control.ComboBox<String>)screen.lookup("#score-level");
        for(String filter:java.util.List.of("Levels","Infinite")) {
            mode.setValue(filter);
            for(int i=0;i<(filter.equals("Levels")?5:1);i++) {
                level.getSelectionModel().select(i);screen.applyCss();screen.layout();
                String id=filter.equals("Levels")?"level-"+(i+1):filter.toLowerCase();
                var entries=game.getHighScores().stream().filter(e->e.board().equals(id)).toList();
                var table=(javafx.scene.layout.VBox)screen.lookup("#score-table");
                var rows=table.lookup(".score-rows");
                if(entries.isEmpty())assertNull(rows);else assertEquals((entries.size()+1)*3,((javafx.scene.layout.GridPane)rows).getChildren().size());
                String expected="Best: "+(game.getBest(id).isPresent()?game.getBest(id).getAsInt():"—");
                assertTrue(table.getChildren().stream().anyMatch(n->n instanceof javafx.scene.control.Label l && l.getText().equals(expected)));
                for(var n:table.lookupAll(".score-date"))assertTrue(((javafx.scene.control.Label)n).getAccessibleText().contains("["));
            }
        }
        mode.setValue("Levels");level.getSelectionModel().selectFirst();
    }
    private void captureItem(String name, org.binfinite.trashfall.model.ItemView item) {
        screen.render();screen.applyCss();screen.layout();
        var board=(javafx.scene.layout.Pane)screen.lookup(".board");
        var original=(FallingItemView)screen.lookup(".falling-item-view");
        var fixture=new FallingItemView(new AssetManager());
        // Replace only the visual node for this screenshot; no live engine state or user save is changed.
        board.getChildren().remove(original);board.getChildren().add(fixture);
        screen.applyCss();screen.layout();
        fixture.show(item,board.getWidth(),board.getHeight()-214);
        capture(name);
        var label=(javafx.scene.control.Label)screen.lookup(".floating-item-name");
        assertEquals(AssetManager.displayName(item.id(),item.name()),label.getText());
        assertEquals(item.name(),label.getAccessibleText(),"Full sorting condition remains accessible");
        board.getChildren().remove(fixture);board.getChildren().add(original);
    }
    /** Keep play live at the newly approved 1.1s cap while advancing scenery, sorting before landing. */
    private void advancePlay(double seconds) {
        while(seconds>1e-10) {
            if(game.getState()==GameState.CHALLENGE){game.update(100);screen.render();continue;}
            double step=Math.min(.05,seconds);game.update(step);screen.render();seconds-=step;
            if(game.getState()==GameState.RUNNING && game.getActiveItem().orElseThrow().y()>.6)sort(true);
        }
    }
    private void route(boolean correct) {
        int column = game.getBins().stream().filter(bin->bin.type()==catalog.create(game.getActiveItem().orElseThrow().id(), 0, 6).getCorrectBinType()).findFirst().orElseThrow().column();
        if (!correct) column = (column + 1) % 4;
        while (game.getActiveItem().orElseThrow().column() < column) game.moveRight();
        while (game.getActiveItem().orElseThrow().column() > column) game.moveLeft();
    }
    private void sort(boolean correct) { route(correct); game.hardDrop(); screen.render();
        while(game.getState()==GameState.CHALLENGE)game.update(100);screen.render();
    }
    private void key(javafx.event.EventType<KeyEvent> type, KeyCode code) {
        Event.fireEvent(scene, new KeyEvent(type, "", "", code, false, false, false, false));
    }
    private void click(String text) {
        screen.applyCss(); screen.layout();
        if(text.equals("Before") || text.equals("After")) {
            var toggle=(javafx.scene.control.ToggleButton)screen.lookup(text.equals("Before")?"#cleanup-before":"#cleanup-after");toggle.fire();screen.render();
            assertTrue(toggle.isSelected());assertEquals(1,screen.lookupAll(".toggle-button").stream().filter(n->((javafx.scene.control.ToggleButton)n).isSelected()).count());
            findButton("Back").requestFocus();assertTrue(toggle.isSelected(),"Focus must not change selected view");
        } else {
            Button button=findButton(text);button.fire();screen.render();finishStory();
            var safety=screen.lookup("#hospital-understood");
            if(safety!=null) {
                assertTrue(game.getActiveItem().isEmpty(),"Mandatory safety guide precedes sorting");
                assertEquals(GameState.LEVEL_SELECTION,game.getState());((Button)safety).fire();screen.render();
            }
            var tutorial=screen.lookupAll(".button").stream().filter(n->n instanceof Button b && b.getText().equals("Start level")).map(n->(Button)n).findFirst();
            tutorial.ifPresent(b->{assertTrue(game.getActiveItem().isEmpty());b.fire();screen.render();});
        }
    }
    private void finishStory(){if(screen.isStoryActive()){assertTrue(game.getActiveItem().isEmpty());screen.storySkip();screen.advancePresentation(4.6);screen.render();}}
    private Button findButton(String text) {
        screen.applyCss();screen.layout();
        return screen.lookupAll(".button").stream().filter(node -> node instanceof Button b && b.getText().equals(text))
            .map(node -> (Button) node).findFirst().orElseThrow(() -> new AssertionError("Missing button: " + text));
    }
    private void capture(String name) {
        screen.applyCss(); screen.layout();
        for(var node:screen.lookupAll(".label"))if(node.isVisible())assertEquals("Jersey 20",((javafx.scene.control.Label)node).getFont().getFamily(),node.toString());
        Node board = screen.lookup(".board");
        if (board != null && screen.lookup(".gameplay-hud") != null) {
            var hud = screen.lookup(".gameplay-hud");
            var boardBounds = board.localToScene(board.getBoundsInLocal());
            var hudBounds = hud.localToScene(hud.getBoundsInLocal());
            assertTrue(hudBounds.getMinX() > boardBounds.getMaxX(), "HUD stays to the right");
            assertEquals(screen.getWidth()<1124 ? 180 : screen.getHeight()<784 ? 244 : 280, hudBounds.getWidth(), .1, "Permanent actor gutter uses the responsive sidebar width");
            assertTrue(hudBounds.getMaxY() <= screen.getHeight(), "HUD stays inside the window");
            assertTrue(boardBounds.getWidth() <= 890, "Wide windows add scenery, not oversized lanes");
            var floating=screen.lookup(".floating-item-name");
            if(floating!=null && floating.isVisible()) {
                var bounds=floating.localToScene(floating.getBoundsInLocal());
                assertTrue(bounds.getMinX()>=boardBounds.getMinX() && bounds.getMaxX()<=boardBounds.getMaxX()+1,"Name stays within board horizontally");
                assertTrue(bounds.getMinY()>=boardBounds.getMinY() && bounds.getMaxY()<=boardBounds.getMaxY()-214+1,"Name stays above bins");
                var label=(javafx.scene.control.Label)floating;
                assertEquals(label.getText(),((javafx.scene.text.Text)label.lookup(".text")).getText(),"Full item condition must fit");
            }
            for(String selector:java.util.List.of(".board",".gameplay-hud",".floating-item-name",".gameplay-controls"))assertEquals(1,screen.lookup(selector).getOpacity(),"Foreground opacity stays intact");
            var bins = screen.lookupAll(".bin");
            assertEquals(4, bins.size());
            for (Node node : bins) {
                assertEquals(boardBounds.getWidth() / 4, node.getBoundsInParent().getWidth(), 1);
                var label = (javafx.scene.control.Label) node;
                var rendered = label.lookupAll(".text").stream().filter(n -> n.getParent()==label).map(n -> (javafx.scene.text.Text)n).findFirst().orElseThrow();
                assertEquals(label.getText(), rendered.getText(), "Full bin labels must fit without ellipsis");
            }
            assertEquals(3, screen.lookupAll(".effect-row").size(), "Reserve all effect rows even when inactive");
            assertEquals(1, screen.lookupAll(".hud-pause").size(), "Exactly one gameplay Pause button");
            for (Node node : screen.lookupAll(".gameplay-hud .label")) {
                var label = (javafx.scene.control.Label) node;
                var rendered = label.lookupAll(".text").stream().filter(n -> n.getParent()==label).map(n -> (javafx.scene.text.Text)n).findFirst().orElseThrow();
                if (rendered != null) assertEquals(label.getText(), rendered.getText(), "HUD label must not truncate: " + label.getText()+" width="+label.getWidth()+" font="+label.getFont().getSize()+" parent="+label.getParent().getLayoutBounds());
            }
        }
        for(Node node:screen.lookupAll(".environment-card .card-heading")) {
            var label=(javafx.scene.control.Label)node;assertEquals(label.getText(),((javafx.scene.text.Text)label.lookup(".text")).getText(),"Full setting name must fit");
        }
        WritableImage image = screen.snapshot(null, null);
        BufferedImage png = new BufferedImage((int) image.getWidth(), (int) image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < png.getHeight(); y++) for (int x = 0; x < png.getWidth(); x++)
            png.setRGB(x, y, image.getPixelReader().getArgb(x, y));
        try {
            Path folder = Path.of("target", "gui-smoke"); Files.createDirectories(folder);
            ImageIO.write(png, "png", folder.resolve(name + ".png").toFile());
        } catch (Exception ex) { throw new AssertionError(ex); }
    }
    private void onFx(Runnable action) throws Exception {
        FutureTask<Void> task = new FutureTask<>(action, null);
        Platform.runLater(task); task.get(45, TimeUnit.SECONDS);
    }
}
