package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class Newspaper extends Trash {
    public Newspaper(int column, double fallSeconds) {
        super("newspaper", "Clean dry newspaper", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RECYCLABLE; }
    @Override public String getSortingExplanation() {
        return org.binfinite.trashfall.model.ItemLessons.forId(getId()).why();
    }
}
