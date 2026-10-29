package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class PlasticBottle extends Trash {
    public PlasticBottle(int column, double fallSeconds) {
        super("plastic-bottle", "Clean empty PET drink bottle", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RECYCLABLE; }
    @Override public String getSortingExplanation() {
        return "This clean empty drink bottle is accepted by the game's recycling program. Check local acceptance.";
    }
}
