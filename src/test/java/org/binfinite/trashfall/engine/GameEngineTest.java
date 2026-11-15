package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest {
    private final TrashCatalog catalog = new TrashCatalog();
    private GameEngine standard() { return new GameEngine(StandardLevels.all(), catalog, new Random(42)); }
    private void sort(GameEngine game, boolean correct) {
        var item = game.getActiveItem().orElseThrow();
        int destination = game.getBins().stream().filter(bin->bin.type()==catalog.create(item.id(), 0, 6).getCorrectBinType()).findFirst().orElseThrow().column();
        if (!correct) destination = (destination + 1) % 4;
        while (game.getActiveItem().orElseThrow().column() < destination) game.moveRight();
        while (game.getActiveItem().orElseThrow().column() > destination) game.moveLeft();
        game.hardDrop();

        while(game.getState()==GameState.CHALLENGE)game.update(100);
    }

    @ParameterizedTest
    @CsvSource({"banana-peel,BIODEGRADABLE,compost", "food-scrap,BIODEGRADABLE,compost", "dry-leaf,BIODEGRADABLE,carbon",
        "coffee-grounds,BIODEGRADABLE,pod", "plastic-bottle,RECYCLABLE,local", "aluminum-can,RECYCLABLE,Empty",
        "newspaper,RECYCLABLE,dry", "cardboard-box,RECYCLABLE,Flatten", "snack-wrapper,RESIDUAL,Special schemes",
        "ceramic-cup,RESIDUAL,glass", "battery,HAZARDOUS,fires", "discarded-electronics,HAZARDOUS,collection",
        "contaminated-dressing,HAZARDOUS,infectious"})
    void verifiedItemContracts(String id, WasteType expected, String explanationKeyword) {
        Trash first = catalog.create(id, 0, 6);
        Trash second = catalog.create(id, 0, 6);
        assertEquals(expected, first.getCorrectBinType());
        assertTrue(first.getSortingExplanation().length() > 30);
        assertTrue(first.getSortingExplanation().contains(explanationKeyword), "Explanation must retain the relevant disposal condition");
        assertFalse(first.getName().isBlank());
        assertNotSame(first, second);
        first.hardDrop();
        assertEquals(0, second.getY());
        assertTrue(new TrashBin(expected.ordinal(), expected).accepts(first));
    }
    @Test void laneBoundariesAndElapsedTime() {
        Trash item = catalog.create("banana-peel", 0, 6);
        item.move(-1); assertEquals(0, item.getColumn());
        for (int i = 1; i <= 3; i++) { item.move(1); assertEquals(i, item.getColumn()); }
        item.move(1); assertEquals(3, item.getColumn());
        item.update(1.5); item.update(1.5); assertEquals(.5, item.getY(), 1e-12);
        item.update(20); assertEquals(1, item.getY());
        assertThrows(IllegalArgumentException.class, () -> item.move(2));
        for (double bad : new double[]{-1, Double.NaN, Double.POSITIVE_INFINITY})
            assertThrows(IllegalArgumentException.class, () -> item.update(bad));
        assertThrows(IllegalArgumentException.class, () -> catalog.create("banana-peel", 4, 6));
        assertThrows(IllegalArgumentException.class, () -> catalog.create("banana-peel", 0, 0));
        assertThrows(IllegalArgumentException.class, () -> catalog.create("unknown", 0, 6));
    }
    @Test void correctWrongComboAndFeedback() {
        var game = standard(); game.startCampaign();
        sort(game, true); sort(game, true);
        assertEquals(2, game.getScore()); assertEquals(2, game.getCombo()); assertEquals(2, game.getProgress());
        assertEquals(3, game.getHp()); assertEquals(1, game.getLastResult().orElseThrow().awardedPoints());
        sort(game, false);
        assertEquals(GameState.FEEDBACK, game.getState()); assertEquals(2, game.getHp());
        assertEquals(0, game.getCombo()); assertEquals(2, game.getProgress()); assertEquals(2, game.getScore());
        var result = game.getLastResult().orElseThrow();
        assertNotEquals(result.correctCategory(), result.selectedCategory()); assertEquals(0, result.awardedPoints());
        game.hardDrop(); game.moveLeft(); game.retry(); game.continueLevel();
        assertEquals(2, game.getHp()); assertTrue(game.getActiveItem().isEmpty());
        game.update(GameTiming.WRONG_TRANSITION_SECONDS); assertEquals(GameState.RUNNING, game.getState());
        assertEquals(0, game.getActiveItem().orElseThrow().y()); assertTrue(game.getLastResult().isPresent());
    }
    @Test void naturalLandingResolvesOnceAndDiscardsExcessTime() {
        var game = standard(); game.startCampaign();
        var item = game.getActiveItem().orElseThrow();
        int target = catalog.create(item.id(), 0, 6).getCorrectBinType().ordinal();
        while (game.getActiveItem().orElseThrow().column() < target) game.moveRight();
        while (game.getActiveItem().orElseThrow().column() > target) game.moveLeft();
        game.update(1000);
        assertEquals(1, game.getScore()); assertEquals(1, game.getProgress());
        assertEquals(0, game.getActiveItem().orElseThrow().y());
        game.update(0); assertEquals(1, game.getScore());
    }
    @Test void pauseAndInvalidStateCommandsFreezeEverything() {
        var game = standard(); game.hardDrop(); game.update(30); game.retry(); game.resume();
        assertEquals(GameState.READY, game.getState());
        game.startCampaign(); game.update(1); var before = game.getActiveItem();
        game.pause(); game.update(100); game.hardDrop(); game.moveLeft(); game.startCampaign();
        game.update(GameTiming.WRONG_TRANSITION_SECONDS); game.continueLevel(); game.retry();
        assertEquals(before, game.getActiveItem()); assertEquals(0, game.getScore());
        game.resume(); game.update(1);
        assertEquals(1.0 / 3, game.getActiveItem().orElseThrow().y(), 1e-12);
        assertThrows(IllegalArgumentException.class, () -> game.update(Double.NaN));
    }
    @Test void retryRollsBackOnlyFailedLevel() {
        var game = standard(); game.startCampaign();
        for (int i = 0; i < 15; i++) sort(game, true);
        int checkpoint = game.getScore();
        game.continueLevel();
        sort(game, true); sort(game, true);
        for (int i = 0; i < 3; i++) { sort(game, false); game.update(GameTiming.WRONG_TRANSITION_SECONDS); }
        assertEquals(GameState.GAME_OVER, game.getState()); assertEquals(0, game.getHp()); assertEquals(checkpoint + 2, game.getScore());
        game.update(100); game.hardDrop(); game.continueLevel(); game.update(GameTiming.WRONG_TRANSITION_SECONDS);
        assertEquals(0, game.getHp()); assertEquals(GameState.GAME_OVER, game.getState());
        game.retry();
        assertEquals(checkpoint, game.getScore()); assertEquals(3, game.getHp()); assertEquals(0, game.getCombo());
        assertEquals(0, game.getProgress()); assertTrue(game.getLastResult().isEmpty());
        assertEquals(2, game.getLevel().number()); assertEquals(0, game.getActiveItem().orElseThrow().y());
    }
    @Test void entireCampaignHasExactThresholdsAndExplicitLearningScreens() {
        var game = standard(); game.startCampaign();
        int expectedScore = 0;
        for (int level = 1; level <= 5; level++) {
            int target = game.getLevel().target();
            for (int i = 1; i < target; i++) { sort(game, true); expectedScore += game.getLastResult().orElseThrow().awardedPoints(); assertEquals(GameState.RUNNING, game.getState()); }
            sort(game, true); expectedScore += game.getLastResult().orElseThrow().awardedPoints();
            assertEquals(GameState.LEVEL_COMPLETE, game.getState());
            assertTrue(game.getActiveEffects().isEmpty()); assertTrue(game.getRewardNotice().isEmpty());
            game.update(100); game.hardDrop(); game.retry(); game.togglePause();
            assertEquals(expectedScore, game.getScore()); assertTrue(game.getActiveItem().isEmpty());
            assertEquals(level, game.getLevel().number());
            game.continueLevel();
        }
        assertEquals(expectedScore, game.getScore()); assertEquals(GameState.CAMPAIGN_COMPLETE, game.getState());
        game.hardDrop(); game.update(100); game.continueLevel(); game.retry();
        assertEquals(expectedScore, game.getScore());
        game.returnToMenu(); assertEquals(GameState.READY, game.getState()); assertEquals(0, game.getScore());
        game.startCampaign(); assertEquals(1, game.getLevel().number());
    }
    @Test void shuffledBagsAreVariedAndReproducible() {
        var base=StandardLevels.all().getFirst();
        var longLevel=new LevelConfig(1,base.setting(),base.themeId(),100,base.fallSeconds(),base.powerUpComboInterval(),base.itemIds(),base.facts());
        var a = new GameEngine(List.of(longLevel),catalog,new Random(42)); var b = new GameEngine(List.of(longLevel),catalog,new Random(42)); a.startCampaign(); b.startCampaign();
        String previous = null;
        for (int round = 0; round < 2; round++) {
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < a.getLevel().itemIds().size(); i++) {
                var item = a.getActiveItem().orElseThrow();
                assertEquals(item, b.getActiveItem().orElseThrow());
                assertNotEquals(previous, item.id()); previous = item.id(); ids.add(item.id());
                sort(a, true); sort(b, true);
            }
            assertEquals(Set.copyOf(a.getLevel().itemIds()), ids);
        }
        assertThrows(UnsupportedOperationException.class, () -> a.getBins().clear());
    }
    @Test void configurationsAndDefensiveCopies() {
        var levels = StandardLevels.all();
        assertEquals(List.of(15,25,30,40,50), levels.stream().map(LevelConfig::target).toList());
        assertEquals(List.of(6.0,5.0,4.0,3.1,2.5), levels.stream().map(LevelConfig::fallSeconds).toList());
        for (var level : levels) {
            assertTrue(level.facts().size() >= 3);
            assertTrue(catalog.ids().containsAll(level.itemIds()));
            Set<WasteType> types = new HashSet<>();
            level.itemIds().forEach(id -> types.add(catalog.create(id, 0, level.fallSeconds()).getCorrectBinType()));
            assertEquals(Set.of(WasteType.values()), types);
        }
        var facts = levels.getFirst().facts();
        assertThrows(IllegalArgumentException.class, () -> new LevelConfig(1,"Test","test",0,6,5,List.of("banana-peel"),facts));
        assertThrows(IllegalArgumentException.class, () -> new LevelConfig(1,"Test","test",1,Double.NaN,5,List.of("banana-peel"),facts));
        assertThrows(IllegalArgumentException.class, () -> new LevelConfig(1,"Test","test",1,6,5,List.of("banana-peel"),List.of(facts.getFirst())));
        var ids = new ArrayList<>(List.of("banana-peel"));
        var level = new LevelConfig(1,"Test","test",1,6,5,ids,facts); ids.clear();
        assertEquals(1, level.itemIds().size());
        var invalid = new LevelConfig(1,"Test","test",1,6,5,List.of("unknown"),facts);
        assertThrows(IllegalArgumentException.class, () -> new GameEngine(List.of(invalid),catalog,new Random()));
    }
    @Test void playerHealthIsBoundedAndNegativeScoreRejected() {
        var player = new Player();
        for (int i = 0; i < 10; i++) player.wrongSort();
        assertEquals(0, player.getHp());
        assertThrows(IllegalArgumentException.class, () -> player.resetForLevel(-1));
        player.resetForLevel(5); assertEquals(3, player.getHp()); assertEquals(5, player.getScore());
    }
    @Test void engineAndModelRemainGraphicsFree() throws Exception {
        for (String directory : List.of("model", "engine")) {
            try (var paths = Files.walk(Path.of("src/main/java/org/binfinite/trashfall", directory))) {
                for (Path path : paths.filter(p -> p.toString().endsWith(".java")).toList()) {
                    String source = Files.readString(path);
                    assertFalse(source.contains("import javafx.") || source.contains("import java.awt.")
                        || source.contains("import javax.swing."), path.toString());
                }
            }
        }
    }
}
