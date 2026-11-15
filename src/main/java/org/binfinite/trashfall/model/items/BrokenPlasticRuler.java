package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class BrokenPlasticRuler extends Trash {
    public BrokenPlasticRuler(int column, double fallSeconds) {
        super("broken-plastic-ruler", "Broken plastic ruler", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RESIDUAL; }
    @Override public String getSortingExplanation() { return "Broken non-electronic plastic stationery is excluded from this game's ordinary container recycling."; }
}
