package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.*;
import org.binfinite.trashfall.storage.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class FinalBalanceTest {
    @TempDir Path temp;
    private final TrashCatalog catalog=new TrashCatalog();
    static class First extends Random { public int nextInt(int bound){return 0;} public double nextDouble(){return 0;} }
    static class Pick extends Random {int index,calls,bound;public int nextInt(int b){calls++;bound=b;return index;}}
    private GameEngine game(long background,Pick pick) {
        var g=new GameEngine(StandardLevels.all(),catalog,new Random(7),new Random(9),new Random(background),InfiniteConfig.standard(),new ProgressProfile(5));
        g.configureChallengeRandoms(new First(),new First(),new Random(2),pick);return g;
    }
    private void sort(GameEngine g,boolean correct) {
        var item=g.getActiveItem().orElseThrow();var type=catalog.create(item.id(),0,6).getCorrectBinType();
        int lane=g.getBins().stream().filter(b->b.type()==type).findFirst().orElseThrow().column();if(!correct)lane=(lane+1)%4;
        while(g.getActiveItem().orElseThrow().column()<lane)g.moveRight();while(g.getActiveItem().orElseThrow().column()>lane)g.moveLeft();g.hardDrop();
        while(g.getState()==GameState.CHALLENGE)g.update(100);
    }
    @Test void legacyFullThirtyFiveRowsLoadOnlySixBoardsAndNeverWriteCampaignAgain() throws Exception {
        var config=new LaunchConfig(false,temp.resolve("progress"));var file=config.highScoreFile();var p=new Properties();p.setProperty("version","1");p.setProperty("count","35");
        var oldBoards=List.of("level-1","level-2","level-3","level-4","level-5","campaign","infinite");int n=0;
        for(String board:oldBoards)for(int score=5;score>=1;score--){p.setProperty(n+".board",board);p.setProperty(n+".score",""+score);p.setProperty(n+".time",Instant.EPOCH.toString());n++;}
        try(var out=Files.newBufferedWriter(file)){p.store(out,"Legacy fixture only");}
        var repo=new HighScoreRepository(file);var loaded=repo.load();assertEquals(30,loaded.size());assertEquals(6,HighScoreEntry.BOARDS.size());
        assertEquals(Set.copyOf(HighScoreEntry.BOARDS),loaded.stream().map(HighScoreEntry::board).collect(java.util.stream.Collectors.toSet()));
        assertThrows(IllegalArgumentException.class,()->new HighScoreEntry("campaign",5,Instant.EPOCH));
        var g=new GameEngine(config);for(String board:HighScoreEntry.BOARDS)assertEquals(5,g.getBest(board).orElseThrow());
        repo.save(loaded);assertEquals(loaded,repo.load());assertFalse(Files.readString(file).contains("campaign"));
        assertTrue(g.clearHighScores());assertTrue(repo.load().isEmpty());assertEquals(new ProgressProfile(0),g.getProfile());
    }
    @Test void infiniteUniformPoolReachesEveryIdRegardlessOfBackgroundAndRecordsTransformedMistake() {
        var ids=catalog.ids().stream().sorted().toList();assertEquals(ids.size(),new HashSet<>(ids).size());
        Set<String> backgrounds=new HashSet<>();
        for(long seed:new long[]{0,1,17})for(int index=0;index<ids.size();index++){
            var pick=new Pick();pick.index=index;var g=game(seed,pick);g.startInfinite();backgrounds.add(g.getSetting().themeId());
            for(int i=0;i<5;i++)sort(g,true);
            assertEquals(ids,g.mutationCandidates());assertThrows(UnsupportedOperationException.class,()->g.mutationCandidates().clear());
            var before=g.getActiveItem().orElseThrow();long token=g.getItemToken();double base=g.getInfiniteSnapshot().orElseThrow().fallSeconds();g.update(base*.4+.001);
            var item=g.getActiveItem().orElseThrow();String expected=ids.get(index);assertEquals(expected,item.id());assertTrue(item.transformed());assertEquals(token,g.getItemToken());assertEquals(before.column(),item.column());
            assertEquals(ids.size(),pick.bound);assertEquals(1,pick.calls);g.update(.01);assertEquals(1,pick.calls);assertEquals(item.id(),g.getActiveItem().orElseThrow().id());
            var actual=catalog.create(expected,0,base);sort(g,false);var mistake=g.getMistakes().getFirst();
            assertEquals(expected,mistake.itemId());assertEquals(actual.getName(),mistake.itemName());assertEquals(actual.getCorrectBinType(),mistake.correctCategory());assertEquals(actual.getSortingExplanation(),mistake.explanation());
        }
        assertTrue(backgrounds.size()>1);
    }
    @Test void identityMutationStillCountsOnceAndCampaignPoolStillExcludesOriginal() {
        var pick=new Pick();var g=game(3,pick);g.startInfinite();for(int i=0;i<5;i++)sort(g,true);
        var original=g.getActiveItem().orElseThrow();pick.index=g.mutationCandidates().indexOf(original.id());double base=g.getInfiniteSnapshot().orElseThrow().fallSeconds();g.update(base*.4+.001);
        assertEquals(original.id(),g.getActiveItem().orElseThrow().id());assertTrue(g.getActiveItem().orElseThrow().transformed());g.update(.1);assertEquals(1,pick.calls);
        g.returnToMenu();g.startLevel(3);var expected=g.getLevel().itemIds().stream().filter(id->!id.equals(g.getActiveItem().orElseThrow().id())).toList();assertEquals(expected,g.mutationCandidates());
    }
    @Test void quotasDeriveSmoothMonotonicVelocityAndExplicitDurations() {
        var c=InfiniteConfig.standard();var levels=StandardLevels.all();assertEquals(40,c.firstSpeedMilestone(levels));assertEquals(55,c.capMilestone(levels));
        double previous=Double.POSITIVE_INFINITY;for(int correct=0;correct<10000;correct++){
            double duration=c.fallSeconds(correct,levels);assertTrue(duration<=previous);assertTrue(duration>=1.8);
            if(correct>0 && correct<=55)assertTrue(duration<previous,"Strict increase in speed before cap");
            double expectedVelocity=correct<=40 ? 1/3.0+(1/2.2-1/3.0)*correct/40 : 1/2.2+(1/1.8-1/2.2)*Math.min(1,(correct-40)/15.0);
            assertEquals(expectedVelocity,1/duration,1e-12,"Smooth linear velocity interpolation");previous=duration;
        }
        assertEquals(3.0,c.fallSeconds(0,levels));assertEquals(2.2,c.fallSeconds(40,levels),1e-10);assertEquals(1.8,c.fallSeconds(55,levels),1e-10);
        assertEquals(1.8,c.maximumFallSeconds());
        var changed=new ArrayList<>(levels);var old=levels.get(0);changed.set(0,new LevelConfig(1,old.setting(),old.themeId(),17,old.fallSeconds(),old.powerUpComboInterval(),old.itemIds(),old.facts()));
        assertEquals(42,c.firstSpeedMilestone(changed));assertEquals(57,c.capMilestone(changed));
        assertThrows(IllegalArgumentException.class,()->c.fallSeconds(-1,levels));assertThrows(IllegalArgumentException.class,()->c.fallSeconds(1,List.of(levels.getFirst())));
    }
    @Test void genericSuccessesAdvanceSpeedButMistakesPauseAndSceneryNeverResetIt() {
        var a=game(1,new Pick());var b=game(17,new Pick());a.startInfinite();b.startInfinite();var c=InfiniteConfig.standard();
        for(int i=1;i<=60;i++)for(var g:List.of(a,b)){
            sort(g,true);assertEquals(c.fallSeconds(i,StandardLevels.all()),g.getInfiniteSnapshot().orElseThrow().fallSeconds(),1e-10);
        }
        assertEquals(1,a.getInfiniteSnapshot().orElseThrow().sceneOrdinal(),"Hard drops don't advance hold time; generic successes still count");
        var base=a.getInfiniteSnapshot().orElseThrow().fallSeconds();int correct=a.getProgress();sort(a,false);a.update(.5);assertEquals(correct,a.getProgress());assertEquals(base,a.getInfiniteSnapshot().orElseThrow().fallSeconds());
        var item=a.getActiveItem();a.pause();a.update(100);assertEquals(item,a.getActiveItem());a.resume();a.update(1.6);assertEquals(2,a.getInfiniteSnapshot().orElseThrow().sceneOrdinal());assertEquals(base,a.getInfiniteSnapshot().orElseThrow().fallSeconds());
    }
}
