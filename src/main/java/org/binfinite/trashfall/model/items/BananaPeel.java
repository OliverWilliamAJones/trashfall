package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class BananaPeel extends Trash {
    public BananaPeel(int column, double fallSeconds) {
        super("banana-peel", "Banana peel", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.BIODEGRADABLE; }
    @Override public String getSortingExplanation() {
        return org.binfinite.trashfall.model.ItemLessons.forId(getId()).why();
    }
}
