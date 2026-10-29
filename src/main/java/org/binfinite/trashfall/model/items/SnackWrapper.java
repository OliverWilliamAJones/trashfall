package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class SnackWrapper extends Trash {
    public SnackWrapper(int column, double fallSeconds) {
        super("snack-wrapper", "Multilayer plastic snack wrapper", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RESIDUAL; }
    @Override public String getSortingExplanation() {
        return "This mixed-layer wrapper is not accepted by the game's ordinary recycling program. Special schemes may differ.";
    }
}
