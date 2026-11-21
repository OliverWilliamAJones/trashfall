package org.binfinite.trashfall.engine;
import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
class StoryPolishTest {
    @Test void previousIsBoundedFullyRevealedAndDoesNotInventEncounters(){
        var seen=new HashSet<String>();var done=new AtomicInteger();var source=StoryCatalog.scene("intro");
        var session=new StorySession(source,source.lines().subList(0,2),seen::add,done::incrementAndGet);
        session.previous();assertEquals(1,session.snapshot().line());session.update(.3);session.next();session.update(.2);session.next();
        assertEquals(2,session.snapshot().line());session.update(.2);session.previous();assertEquals(1,session.snapshot().line());assertEquals(session.snapshot().fullText(),session.snapshot().text());assertEquals(source.lines().getFirst().pose(),session.snapshot().pose());
        session.update(.2);session.next();session.update(.2);session.next();session.update(.2);session.next();assertEquals(1,done.get());assertEquals(Set.of("intro-1","intro-2"),seen);
    }
    @Test void finaleUsesExactPhasesFramesAndOneContinuation(){
        var done=new AtomicInteger();var scene=StoryCatalog.scene("ending");var s=new StorySession(scene,scene.lines(),x->{},done::incrementAndGet);s.skip();
        assertEquals(StoryFinale.Phase.WIPE,s.snapshot().finale().phase());s.update(.75);assertEquals(StoryFinale.Phase.ENLARGE,s.snapshot().finale().phase());
        s.next();s.previous();s.skip();assertEquals(.75,s.snapshot().finale().elapsed());
        s.update(.5);assertEquals("defeat-shock",s.snapshot().finale().frame());
        String[] frames={"sag","compress","silhouette","burst","fragments","sparse","last","empty"};double[] durations={.42,.44,.32,.10,.36,.42,.42,.32};
        for(int i=0;i<frames.length;i++){s.update(durations[i]);assertEquals("defeat-"+frames[i],s.snapshot().finale().frame());}
        s.update(.2);assertEquals(StoryFinale.Phase.EMPTY,s.snapshot().finale().phase());assertEquals(0,done.get());s.update(.349);assertEquals(0,done.get());s.update(.001);s.update(20);s.next();assertEquals(1,done.get());
    }
    @Test void presentationNeedsExplicitActiveTimeAndValidatesTime(){
        var scene=StoryCatalog.scene("ending");var s=new StorySession(scene,scene.lines(),x->{},()->{});s.skip();var held=s.snapshot();for(int i=0;i<10;i++)s.update(0);assertEquals(held,s.snapshot());assertThrows(IllegalArgumentException.class,()->s.update(Double.NaN));assertThrows(IllegalArgumentException.class,()->StoryFinale.at(-1));
        assertEquals("defeat-burst",StoryFinale.at(StoryFinale.SOUND_AT+.32+.001).frame());
    }
}
