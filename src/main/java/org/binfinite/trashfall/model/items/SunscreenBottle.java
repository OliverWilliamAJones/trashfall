package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class SunscreenBottle extends Trash {
    public SunscreenBottle(int column, double fallSeconds) {
        super("sunscreen-bottle", "Empty sunscreen bottle", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RECYCLABLE; }
    @Override public String getSortingExplanation() {
        return org.binfinite.trashfall.model.ItemLessons.forId(getId()).why(); }
}
