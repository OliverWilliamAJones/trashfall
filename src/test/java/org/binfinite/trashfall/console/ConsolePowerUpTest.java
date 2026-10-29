package org.binfinite.trashfall.console;

import org.binfinite.trashfall.engine.*;
import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.Test;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ConsolePowerUpTest {
    private void sort(GameEngine game, int lane) {
        while(game.getActiveItem().orElseThrow().column()<lane)game.moveRight();
        while(game.getActiveItem().orElseThrow().column()>lane)game.moveLeft();game.hardDrop();
    }
    @Test void consoleUsesActualPointsDurationsAndShieldResultWithoutRepeatingRewardNotice() {
        var level=new LevelConfig(1,"Test","test",100,100,1,List.of("banana-peel"),StandardLevels.all().getFirst().facts());
        var game=new GameEngine(List.of(level),new TrashCatalog(),new Random(42),new Random() {
            @Override public int nextInt(int bound) { return 0; }
        });
        PrintStream original=System.out;ByteArrayOutputStream output=new ByteArrayOutputStream();
        try (PrintStream capture=new PrintStream(output,true,StandardCharsets.UTF_8)) {
            System.setOut(capture);game.startCampaign();ConsoleRunner.print(game);sort(game,0);sort(game,0);sort(game,0);sort(game,0);
            ConsoleRunner.print(game);ConsoleRunner.print(game);
            String text=output.toString(StandardCharsets.UTF_8);
            assertEquals(1,text.split("POWER-UP:",-1).length-1);
            assertTrue(text.contains("Next combo 5"));assertTrue(text.contains("Slow Motion | 8.0s"));
            assertTrue(text.contains("Shield Ready"));assertTrue(text.contains("Double Points | 10.0s"));assertTrue(text.contains("CORRECT! +2"));
            sort(game,1);ConsoleRunner.print(game);
            assertTrue(output.toString(StandardCharsets.UTF_8).contains("Shield used — no HP lost."));
            game.returnToMenu();ConsoleRunner.print(game);
        } finally { System.setOut(original); }
    }
}
