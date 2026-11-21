package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ItemLessonsTest {
    @Test void everyCatalogItemHasOneSharedLessonAndOnlyHazardsHaveSafetyTips() {
        var catalog=new TrashCatalog();assertEquals(catalog.ids(),ItemLessons.ids());
        for(String id:catalog.ids()) {
            var item=catalog.create(id,0,6);var lesson=ItemLessons.forId(id);
            assertEquals(lesson.why(),item.getSortingExplanation(),id);
            assertTrue(lesson.why().length()>40,id);
            assertEquals(item.getCorrectBinType()==WasteType.HAZARDOUS,lesson.hazardSafetyTip().isPresent(),id);
            lesson.hazardSafetyTip().ifPresent(tip->assertTrue(tip.length()>40,id));
        }
        assertThrows(IllegalArgumentException.class,()->ItemLessons.forId("not-an-item"));
        assertThrows(UnsupportedOperationException.class,()->ItemLessons.ids().clear());
    }
    @Test void slowerInfiniteBalanceHasRequestedBoundariesAndUnchangedOtherRules() {
        var config=InfiniteConfig.standard();
        for(int correct=0;correct<100;correct++)assertTrue(config.fallSeconds(correct,StandardLevels.all())>=2.25);
        assertEquals(2.25,config.fallSeconds(Integer.MAX_VALUE,StandardLevels.all()));
        assertEquals(12,config.rewardInterval());assertEquals(1,config.cleanHoldSeconds());assertEquals(.6,config.transitionSeconds());
        assertEquals(java.util.List.of(6.0,5.0,4.0,3.3,2.7),StandardLevels.all().stream().map(LevelConfig::fallSeconds).toList());
    }
}
