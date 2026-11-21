package org.binfinite.trashfall.console;

import org.binfinite.trashfall.engine.GameEngine;
import org.binfinite.trashfall.model.GameState;
import java.util.Locale;
import java.util.Scanner;

/** Turn-based console adapter; tick uses exactly the same elapsed-time engine as JavaFX. */
public final class ConsoleRunner {
    private static org.binfinite.trashfall.model.RewardNotice lastNotice;
    private ConsoleRunner() { }
    public static void main(String[] args) {
        GameEngine game = new GameEngine(org.binfinite.trashfall.model.LaunchConfig.fromSystemProperties(
            org.binfinite.trashfall.storage.ProgressRepository.defaultPath()));
        var stories=new org.binfinite.trashfall.engine.StoryDirector(game);
        System.out.println("TrashFall | start [level|infinite], levels, scores, left/a, right/d, drop, tick <seconds>, pause, continue, ack mutation/shuffle, retry, menu, help, quit");
        System.out.println("Bins: 0 Biodegradable | 1 Recyclable | 2 Residual / Non-recyclable | 3 Hazardous");
        try (Scanner input = new Scanner(System.in)) {
            print(game);
            while (input.hasNextLine()) {
                String[] command = input.nextLine().strip().toLowerCase(Locale.ROOT).split("\\s+");
                try {
                    switch (command[0]) {
                        case "start" -> {
                            boolean infinite=command.length>1 && command[1].equals("infinite");
                            int level=infinite?0:command.length>1?Integer.parseInt(command[1]):1;
                            if(!infinite && game.canSelectLevel(level) && (game.getState()==GameState.READY || game.getState()==GameState.LEVEL_SELECTION)){
                                stories.startScene().ifPresent(id->printStory(stories,id));stories.beforeLevel(level).ifPresent(id->printStory(stories,id));
                            }
                            if(infinite || level==1)System.out.println(org.binfinite.trashfall.engine.StandardLevels.hospitalSafetyNotice());
                            var tutorial=level==3?org.binfinite.trashfall.model.ChallengeType.MUTATION:level==4?org.binfinite.trashfall.model.ChallengeType.SHUFFLE:null;
                            if(tutorial!=null && game.canSelectLevel(level) && !game.getProfile().tutorialSeen(tutorial))System.out.println(tutorial.instructions()+"\nUse ack "+tutorial.name().toLowerCase(Locale.ROOT)+", then start "+level+".");
                            else if(!(infinite?game.startInfinite():game.startLevel(level)))System.out.println("Level locked or run already active.");
                        }
                        case "scores" -> game.getHighScores().forEach(System.out::println);
                        case "levels" -> {
                            game.getLevels().forEach(level -> System.out.println(level.number()+" "+level.setting()+" "+(game.getProfile().isCompleted(level.number()) ? "Completed" : game.canSelectLevel(level.number()) ? "Available" : "Locked")+" | Best: "+best(game,"level-"+level.number())));
                            System.out.println("Infinite | "+(game.canStartInfinite() ? "Available" : "Locked: clear all five levels")+" | Best: "+best(game,"infinite"));
                        }
                        case "left", "a" -> game.moveLeft();
                        case "right", "d" -> game.moveRight();
                        case "drop" -> game.hardDrop();
                        case "tick" -> game.update(command.length > 1 ? Double.parseDouble(command[1]) : 1);
                        case "pause" -> game.togglePause();
                        case "continue" -> {
                            if(game.getState()==GameState.LEVEL_COMPLETE && game.getProfile().story().pendingEnding())printStory(stories,"ending");
                            int next=game.getLevel().number()+1;
                            if(game.getState()==GameState.LEVEL_COMPLETE && next<=5)stories.beforeLevel(next).ifPresent(id->printStory(stories,id));var tutorial=next==3?org.binfinite.trashfall.model.ChallengeType.MUTATION:next==4?org.binfinite.trashfall.model.ChallengeType.SHUFFLE:null;
                            if(game.getState()==GameState.LEVEL_COMPLETE && tutorial!=null && !game.getProfile().tutorialSeen(tutorial))System.out.println(tutorial.instructions()+"\nUse ack "+tutorial.name().toLowerCase(Locale.ROOT)+", then continue.");else game.continueLevel();
                        }
                        case "ack" -> {if(command.length<2)throw new IllegalArgumentException("Use ack mutation or ack shuffle");System.out.println(game.markTutorialSeen(org.binfinite.trashfall.model.ChallengeType.valueOf(command[1].toUpperCase(Locale.ROOT)))?"Instructions acknowledged.":"Instructions unavailable here.");}
                        case "review" -> {if(game.getMistakes().isEmpty())System.out.println("No mistakes this attempt. Keep checking item conditions!");else game.getMistakes().forEach(System.out::println);}
                        case "retry" -> {if(game.getState()==GameState.GAME_OVER && game.getMode()==org.binfinite.trashfall.model.GameMode.STANDARD)stories.beforeLevel(game.getLevel().number()).ifPresent(id->printStory(stories,id));game.retry();}
                        case "menu" -> game.returnToMenu();
                        case "quit" -> { game.returnToMenu(); return; }
                        case "help" -> System.out.println("Use levels to see unlocks, start <1-5> for a fresh run; start infinite begins an unlocked Infinite run; menu or quit finalizes it. Closing the OS window does not finalize. Progress is saved locally. scores lists successful level attempts and Infinite runs. Each level starts its own score at zero. Correct streaks automatically earn random Slow Motion (8s), Shield (one mistake), or Double Points (10s). Timers advance with tick during running play only. Sort the named item. tick advances simulated seconds. Wrong sort costs 1 HP; tick 0.5 advances the automatic wrong-sort transition; continue advances cards. Simplified categories: follow local/facility rules in real life.");
                        default -> System.out.println("Unknown command; use help.");
                    }
                } catch (IllegalArgumentException ex) { System.out.println("Invalid input: " + ex.getMessage()); }
                print(game);
            }
        }
    }
    private static void printStory(org.binfinite.trashfall.engine.StoryDirector director,String id){
        var story=director.begin(id,false,()->{});while(!story.snapshot().complete()){
            var before=story.snapshot();if(!before.defeat())System.out.println("The Scrap Showman: "+before.fullText());
            story.update(100);story.next();
        }
    }
    private static String best(GameEngine game,String board) {
        var value=game.getBest(board);return value.isPresent() ? Integer.toString(value.getAsInt()) : "none";
    }
    static void print(GameEngine game) {
        var notice = game.getRewardNotice().orElse(null);
        if (notice != null && !notice.equals(lastNotice)) System.out.println("POWER-UP: " + notice.type().getLabel() + "!");
        lastNotice = notice;
        System.out.println("Reward interval " + game.getRewardInterval() + " | Next combo " + game.getNextPowerUpCombo());
        game.getActiveEffects().forEach(effect -> System.out.println(effect.type().getLabel() +
            (effect.type() == org.binfinite.trashfall.model.PowerUpType.SHIELD ? "" : " | " + String.format(Locale.ROOT,"%.1fs",effect.remainingSeconds()))));
        game.takeProgressWarning().ifPresent(System.out::println);
        if(game.getMode()==org.binfinite.trashfall.model.GameMode.INFINITE) {
            System.out.println("INFINITE | HP "+game.getHp()+" | Score "+game.getScore()+" | Combo "+game.getCombo()+" | Best "+best(game,"infinite"));
            game.getInfiniteSnapshot().ifPresent(snapshot->System.out.println("Setting "+snapshot.setting().setting()+" | Scene "+snapshot.sceneOrdinal()
                +" | Cleanup "+snapshot.cleanupProgress()+"/"+snapshot.cleanupTarget()+" "+snapshot.phase().getLabel()
                +" | Total correct "+snapshot.totalCorrect()+" | Backgrounds cleared "+snapshot.backgroundsCleared()+" ("+snapshot.fallSeconds()+"s)"));
        } else System.out.printf("%s | L%d %s | HP %d | Score %d | Combo %d | Correct %d/%d%n",
            game.getState(), game.getLevel().number(), game.getLevel().setting(), game.getHp(),
            game.getScore(), game.getCombo(), game.getProgress(), game.getLevel().target());
        System.out.println("Lanes: "+game.getBins());
        game.getChallengeSnapshot().ifPresent(s->{s.remaining().forEach((type,left)->{if(left>0)System.out.println(type.label()+": "+left+" correct sorts left");});s.animation().ifPresent(a->System.out.println((a.restoring()?"Restoring ":"Setting up ")+a.type().label()+"; tick advances animation, gameplay frozen."));});
        game.getDisplayItem().ifPresent(item -> System.out.printf("%s | column %d | y %.3f%n", item.name(), item.column(), item.y()));
        game.getLastResult().ifPresent(result -> System.out.println(result.correct() ? "CORRECT! +" + result.awardedPoints() :
            "INCORRECT. " + game.getMistakes().getLast().itemName() + ". Correct: " + result.correctCategory().getLabel() + ". " + result.explanation() + (result.damagePrevented() ? " Shield used — no HP lost." : "")));
        if (game.getState() == GameState.LEVEL_COMPLETE) {
            game.getLevel().facts().forEach(fact -> System.out.println(fact.topic() + ": " + fact.message()));
            System.out.println("Level score recorded; cleanup complete. Use scores for rankings; continue when ready.");
        }
        if (game.getState() == GameState.GAME_OVER) System.out.println("Use retry to restart this level, or menu.");
    }
}
