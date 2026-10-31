package org.binfinite.trashfall.fx;

import org.binfinite.trashfall.engine.StandardLevels;
import org.binfinite.trashfall.engine.TrashCatalog;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class LitterCopyTest {
    @Test void stableValidAuthoredListsKeepTheApprovedMixAndDispersedGroups() {
        String[][] mixes={
            {"used-syringe","contaminated-glove","contaminated-dressing","plastic-bottle","snack-wrapper"},
            {"worksheet","broken-crayons","dry-leaf","plastic-bottle","snack-wrapper"},
            {"paper-bag","foam-box","coffee-grounds","aluminum-can","snack-wrapper"},
            {"fishing-line","broken-flip-flop","dry-leaf","aluminum-can","banana-peel"},
            {"street-mask","cold-cigarette-butt","newspaper","aluminum-can","ceramic-cup"}};
        var catalog=new TrashCatalog();var levels=StandardLevels.all();
        for(int t=0;t<5;t++) {
            var spots=SceneScenery.litter(levels.get(t).themeId());assertEquals(16,spots.size());
            var counts=new HashMap<String,Integer>();
            for(var spot:spots) {
                assertTrue(catalog.ids().contains(spot.id()));assertTrue(spot.x()>0 && spot.x()<1 && spot.y()>0 && spot.y()<1);
                counts.merge(spot.id(),1,Integer::sum);
            }
            assertEquals(Map.of(mixes[t][0],5,mixes[t][1],5,mixes[t][2],2,mixes[t][3],2,mixes[t][4],2),counts);
            for(int group=0;group<4;group++) {
                var pieces=spots.subList(group*4,group*4+4);
                assertTrue(pieces.stream().mapToDouble(SceneScenery.Litter::x).max().orElseThrow()-pieces.stream().mapToDouble(SceneScenery.Litter::x).min().orElseThrow()>.4,"Group spans ground regions");
                assertTrue(pieces.stream().mapToDouble(SceneScenery.Litter::y).max().orElseThrow()-pieces.stream().mapToDouble(SceneScenery.Litter::y).min().orElseThrow()>.1,"Group spans ground rows");
            }
            for(int i=0;i<16;i++)for(int j=i+1;j<16;j++)if(spots.get(i).id().equals(spots.get(j).id()))
                assertTrue(Math.hypot(spots.get(i).x()-spots.get(j).x(),spots.get(i).y()-spots.get(j).y())>.08,"No nearby identical cluster");
            assertEquals(spots,SceneScenery.litter(levels.get(t).themeId()));
            assertThrows(UnsupportedOperationException.class,()->spots.clear());
        }
    }
    @Test void conciseSafetyAndCardsKeepTheTeachingConditions() {
        var lines=StandardLevels.hospitalSafetyNotice().lines().toList();assertEquals(4,lines.size());
        assertTrue(lines.get(0).contains("special handling"));assertTrue(lines.get(1).contains("puncture-resistant"));assertTrue(lines.get(1).contains("open bins"));
        assertTrue(lines.get(2).contains("Leave it") && lines.get(2).contains("trained staff"));
        assertTrue(lines.get(3).contains("clinically contaminated") && lines.get(3).contains("Ordinary gloves") && lines.get(3).contains("clean packaging"));
        for(var level:StandardLevels.all()) {
            assertEquals(4,level.facts().size());
            level.facts().forEach(fact->{assertFalse(fact.topic().isBlank());assertFalse(fact.message().isBlank());assertTrue(fact.message().length()<170);});
        }
    }
}
