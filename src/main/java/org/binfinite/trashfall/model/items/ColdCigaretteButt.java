package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class ColdCigaretteButt extends Trash {
    public ColdCigaretteButt(int column, double fallSeconds) {
        super("cold-cigarette-butt", "Completely extinguished cold cigarette butt", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RESIDUAL; }
    @Override public String getSortingExplanation() {
        return "Fully extinguish and cool it before disposal. The plastic-containing filter is not compostable.";
    }
}
