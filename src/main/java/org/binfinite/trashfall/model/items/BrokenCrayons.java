package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class BrokenCrayons extends Trash {
    public BrokenCrayons(int column, double fallSeconds) {
        super("broken-crayons", "Ordinary broken wax crayons", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RESIDUAL; }
    @Override public String getSortingExplanation() {
        return "Wax crayons do not belong in paper recycling. Reuse or specialist collection may be available.";
    }
}
