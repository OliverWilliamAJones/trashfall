package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class ContaminatedDressing extends Trash {
    public ContaminatedDressing(int column, double fallSeconds) {
        super("contaminated-dressing", "Blood-contaminated clinical dressing", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.HAZARDOUS; }
    @Override public String getSortingExplanation() {
        return org.binfinite.trashfall.model.ItemLessons.forId(getId()).why();
    }
}
