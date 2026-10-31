package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class ColdCigaretteButt extends Trash {
    public ColdCigaretteButt(int column, double fallSeconds) {
        super("cold-cigarette-butt", "Completely extinguished cold cigarette butt", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RESIDUAL; }
    @Override public String getSortingExplanation() {
        return "Only a fully extinguished, cold butt goes to ordinary residual waste. Plastic-containing filters are not compostable. Never put hot ash or an ember in an ordinary bin.";
    }
}
