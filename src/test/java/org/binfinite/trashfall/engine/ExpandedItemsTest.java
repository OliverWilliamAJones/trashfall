package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class ExpandedItemsTest {
    @ParameterizedTest
    @CsvSource({"contaminated-iv-bag,HAZARDOUS,1","expired-medicine,HAZARDOUS,1","medicine-carton,RECYCLABLE,1",
        "paper-notebook,RECYCLABLE,2","broken-plastic-ruler,RESIDUAL,2","pencil-shavings,BIODEGRADABLE,2",
        "thermal-receipt,RESIDUAL,3","shoebox,RECYCLABLE,3","broken-plastic-hanger,RESIDUAL,3",
        "broken-sand-spade,RESIDUAL,4","sunscreen-bottle,RECYCLABLE,4","coconut-husk,BIODEGRADABLE,4",
        "paper-flyer,RECYCLABLE,5","broken-umbrella,RESIDUAL,5","discarded-vape,HAZARDOUS,5"})
    void additionsAreFreshExclusiveAndHaveConditionedLessons(String id,WasteType type,int level) {
        var catalog=new TrashCatalog();var first=catalog.create(id,2,6);var second=catalog.create(id,2,6);
        assertNotSame(first,second);assertEquals(type,first.getCorrectBinType());assertFalse(first.getSortingExplanation().isBlank());
        first.hardDrop();assertEquals(0,second.getY());
        for(var config:StandardLevels.all())assertEquals(config.number()==level,config.itemIds().contains(id));
    }
}
