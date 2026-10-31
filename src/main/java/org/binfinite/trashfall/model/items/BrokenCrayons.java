package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class BrokenCrayons extends Trash {
    public BrokenCrayons(int column, double fallSeconds) {
        super("broken-crayons", "Ordinary broken wax crayons", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RESIDUAL; }
    @Override public String getSortingExplanation() {
        return "These wax crayons are excluded from the game's paper/container recycling. Reuse or remelting and dedicated collection may be available; check locally.";
    }
}
