package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class Battery extends Trash {
    public Battery(int column, double fallSeconds) {
        super("battery", "Spent rechargeable lithium-ion battery", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.HAZARDOUS; }
    @Override public String getSortingExplanation() {
        return org.binfinite.trashfall.model.ItemLessons.forId(getId()).why();
    }
}
