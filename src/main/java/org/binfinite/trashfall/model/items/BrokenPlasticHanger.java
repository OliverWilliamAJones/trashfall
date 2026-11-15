package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class BrokenPlasticHanger extends Trash {
    public BrokenPlasticHanger(int column, double fallSeconds) {
        super("broken-plastic-hanger", "Broken plastic hanger", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RESIDUAL; }
    @Override public String getSortingExplanation() { return "Broken all-plastic hanger: excluded from this game's ordinary container recycling. Reuse or retailer take-back first if available."; }
}
