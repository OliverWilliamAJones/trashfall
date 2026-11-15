package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.*;
import org.binfinite.trashfall.storage.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class TutorialProgressTest {
    @TempDir Path temp;
    @Test void oldProfilesDefaultFalseAndOptionalFlagsSurviveBothFormats() throws Exception {
        var file=temp.resolve("progress");var repo=new ProgressRepository(file);
        Files.writeString(file,"version=1\ncompletedLevels=2\n");var old=repo.load();assertFalse(old.mutationTutorialSeen());assertFalse(old.shuffleTutorialSeen());
        var seen=old.seeTutorial(ChallengeType.MUTATION);repo.save(seen);assertEquals(seen,repo.load());assertFalse(seen.shuffleTutorialSeen());
        var sparse=new ProgressProfile(Set.of(2,4)).seeTutorial(ChallengeType.SHUFFLE);repo.save(sparse);assertEquals(sparse,repo.load());
        assertTrue(seen.complete(3).mutationTutorialSeen());
        Files.writeString(file,"version=1\ncompletedLevels=2\nmutationTutorialSeen=maybe\n");assertThrows(java.io.IOException.class,repo::load);
    }
    @Test void activeProfileResetAndScoreClearKeepTheirSeparatePolicies() throws Exception {
        var config=new LaunchConfig(false,temp.resolve("progress.properties"));var repo=new ProgressRepository(config.progressFile());repo.save(new ProgressProfile(3));
        var game=new GameEngine(config);assertTrue(game.markTutorialSeen(ChallengeType.MUTATION));assertTrue(game.markTutorialSeen(ChallengeType.SHUFFLE));
        assertTrue(game.clearHighScores());assertTrue(new GameEngine(config).getProfile().shuffleTutorialSeen());
        assertTrue(game.resetProgress());assertEquals(new ProgressProfile(0),new GameEngine(config).getProfile());
        assertFalse(game.markTutorialSeen(ChallengeType.MUTATION));
    }
    @Test void developerFlagsAreIsolatedAndOpeningOrStartingDoesNotAcknowledge() throws Exception {
        var normal=new LaunchConfig(false,temp.resolve("progress.properties"));var repo=new ProgressRepository(normal.progressFile());repo.save(new ProgressProfile(5));byte[] bytes=Files.readAllBytes(normal.progressFile());
        var devConfig=new LaunchConfig(true,normal.normalProgressFile());var dev=new GameEngine(devConfig);dev.showLevelSelection();assertFalse(dev.getProfile().mutationTutorialSeen());
        assertTrue(dev.markTutorialSeen(ChallengeType.MUTATION));assertTrue(new GameEngine(devConfig).getProfile().mutationTutorialSeen());assertArrayEquals(bytes,Files.readAllBytes(normal.progressFile()));
        dev.startLevel(4);assertFalse(dev.markTutorialSeen(ChallengeType.SHUFFLE));assertFalse(dev.getProfile().shuffleTutorialSeen());
    }
}
