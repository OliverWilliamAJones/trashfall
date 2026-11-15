package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ChallengeSchedulerTest {
    static class Fixed extends Random {
        int rolls;final double value;Fixed(double value){this.value=value;}
        @Override public int nextInt(int bound){return 0;}
        @Override public double nextDouble(){rolls++;return value;}
    }
    private ChallengeScheduler scheduler(int level,boolean infinite,Random mutation,Random shuffle){return new ChallengeScheduler(level,level==3?30:level==4?40:50,infinite,mutation,shuffle,new Random(8));}
    private void drain(ChallengeScheduler scheduler){while(scheduler.busy())scheduler.advance(100);}
    @Test void standardSingleUseGuaranteesAndCapturedDuration() {
        for(int level:new int[]{3,4}) {
            var s=scheduler(level,false,new Fixed(0),new Fixed(0));int starts=0;
            for(int correct=1;correct<=(level==3?30:40);correct++) {
                s.correctLanding(correct,0,4,correct==(level==3?30:40));
                if(s.busy() && !s.snapshot().animation().orElseThrow().restoring()) {
                    starts++;assertEquals(5,correct);assertEquals(0,s.snapshot().remaining().get(level==3?ChallengeType.MUTATION:ChallengeType.SHUFFLE));
                    drain(s);assertEquals(level==3?5:6,s.snapshot().remaining().get(level==3?ChallengeType.MUTATION:ChallengeType.SHUFFLE));
                } else drain(s);
            }
            assertEquals(1,starts);assertEquals(List.of(WasteType.values()),s.snapshot().order());
        }
    }
    @Test void overlappingIntroductionsQueueWithoutSpendingCountersAndOrderCommitsAtomically() {
        var s=scheduler(5,false,new Fixed(0),new Fixed(0));for(int i=1;i<=5;i++)s.correctLanding(i,0,2.5,false);
        var first=s.snapshot().animation().orElseThrow();assertEquals(List.of(WasteType.values()),s.snapshot().order());
        s.advance(first.seconds()/2);assertEquals(.5,s.snapshot().animation().orElseThrow().fraction(),1e-9);
        s.advance(100);assertTrue(s.busy());assertEquals(0,s.snapshot().animation().orElseThrow().fraction());
        drain(s);assertEquals(7,s.snapshot().remaining().get(ChallengeType.MUTATION));assertEquals(7,s.snapshot().remaining().get(ChallengeType.SHUFFLE));
        for(int lane=0;lane<4;lane++)assertNotEquals(WasteType.values()[lane],s.snapshot().order().get(lane));
        s.correctLanding(6,0,2.5,false);assertEquals(6,s.snapshot().remaining().get(ChallengeType.MUTATION));assertEquals(6,s.snapshot().remaining().get(ChallengeType.SHUFFLE));
        assertThrows(UnsupportedOperationException.class,()->s.snapshot().order().clear());
    }
    @Test void cooldownBlocksExactlyThreeFutureCorrectEventsAndDoesNotAgeOdds() {
        var m=new Fixed(0);var b=new Fixed(0);var s=scheduler(5,true,m,b);
        for(int i=1;i<=5;i++)s.correctLanding(i,0,3.2,false);drain(s);
        for(int i=6;i<=12;i++)s.correctLanding(i,0,3.2,false);assertTrue(s.busy());drain(s);
        int rolls=m.rolls;for(int i=13;i<=15;i++){s.correctLanding(i,0,3.2,false);assertFalse(s.busy());assertEquals(rolls,m.rolls);}
        s.correctLanding(16,0,3.2,false);assertTrue(s.busy());assertEquals(rolls+1,m.rolls);
    }
    @Test void failedEligibleRollAgesOnlyItsOwnChanceAndAnimationFreezesOtherCounters() {
        var m=new Fixed(.13);var b=new Fixed(.99);var s=scheduler(5,true,m,b);
        for(int i=1;i<=5;i++)s.correctLanding(i,0,3.2,false);assertFalse(s.busy());
        s.correctLanding(6,3,1.55,false);assertTrue(s.busy());assertEquals(ChallengeType.MUTATION,s.snapshot().animation().orElseThrow().type());
        int rolls=b.rolls;assertThrows(IllegalStateException.class,()->s.correctLanding(7,3,1.55,false));assertEquals(rolls,b.rolls);
        drain(s);assertEquals(10,s.snapshot().remaining().get(ChallengeType.MUTATION));assertEquals(0,s.snapshot().remaining().get(ChallengeType.SHUFFLE));
    }
    @Test void derangementsAreCompleteAndAnimationDurationsAreBounded() {
        assertEquals(9,ChallengeScheduler.derangements().size());assertEquals(9,new HashSet<>(ChallengeScheduler.derangements()).size());
        for(var order:ChallengeScheduler.derangements())for(int i=0;i<4;i++)assertNotEquals(WasteType.values()[i],order.get(i));
        assertEquals(.9,ChallengeScheduler.introSeconds(.1));assertEquals(1.8,ChallengeScheduler.introSeconds(10));
        assertEquals(.3,ChallengeScheduler.restoreSeconds(1.1));assertEquals(.55,ChallengeScheduler.restoreSeconds(10));
        assertThrows(IllegalArgumentException.class,()->ChallengeScheduler.introSeconds(Double.NaN));
    }
    @Test void terminalLandingRestoresBeforeCompletionAndDoesNotTriggerMore() {
        var s=scheduler(5,false,new Fixed(0),new Fixed(0));for(int i=1;i<=5;i++)s.correctLanding(i,0,2.5,false);drain(s);
        for(int i=6;i<=12;i++)s.correctLanding(i,0,2.5,i==12);
        assertTrue(s.busy());assertTrue(s.snapshot().animation().orElseThrow().restoring());drain(s);
        assertEquals(List.of(WasteType.values()),s.snapshot().order());assertFalse(s.snapshot().active(ChallengeType.MUTATION));assertFalse(s.snapshot().active(ChallengeType.SHUFFLE));
    }
}
