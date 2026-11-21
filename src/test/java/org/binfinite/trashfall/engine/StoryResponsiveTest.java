package org.binfinite.trashfall.engine;
import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
class StoryResponsiveTest {
 @Test void rapidDistinctActivationsRevealAdvanceAndReturnWithoutTime(){
  var scene=StoryCatalog.scene("intro");var seen=new HashSet<String>();var done=new AtomicInteger();var s=new StorySession(scene,scene.lines().subList(0,2),seen::add,done::incrementAndGet);
  s.next();assertEquals(s.snapshot().fullText(),s.snapshot().text());s.next();assertEquals(2,s.snapshot().line());s.previous();s.previous();assertEquals(1,s.snapshot().line());assertEquals(s.snapshot().fullText(),s.snapshot().text());
  s.next();s.next();s.next();s.next();assertTrue(s.snapshot().complete());assertEquals(1,done.get());assertEquals(Set.of("intro-1","intro-2"),seen);
 }
 @Test void rapidFinaleInputCannotFastForwardOrRepeatCompletion(){
  var scene=StoryCatalog.scene("ending");var done=new AtomicInteger();var s=new StorySession(scene,scene.lines().subList(0,1),x->{},done::incrementAndGet);s.next();s.next();for(int i=0;i<10;i++){s.next();s.previous();s.skip();}assertEquals(0,s.snapshot().finale().elapsed());assertEquals(0,done.get());s.update(4.6);s.update(20);assertEquals(1,done.get());
 }
}
