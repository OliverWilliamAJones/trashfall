package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class UsedSyringe extends Trash {
    public UsedSyringe(int column, double fallSeconds) {
        super("used-syringe", "Used syringe with attached needle", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.HAZARDOUS; }
    @Override public String getSortingExplanation() {
        return org.binfinite.trashfall.model.ItemLessons.forId(getId()).why();
    }
}
