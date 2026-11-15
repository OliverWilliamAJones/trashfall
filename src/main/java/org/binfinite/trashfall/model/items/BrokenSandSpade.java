package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class BrokenSandSpade extends Trash {
    public BrokenSandSpade(int column, double fallSeconds) {
        super("broken-sand-spade", "Broken sand spade", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RESIDUAL; }
    @Override public String getSortingExplanation() { return "Broken non-electronic rigid-plastic toy: excluded from this game's ordinary bottle/container collection. Repair/reuse or specialist collection first."; }
}
