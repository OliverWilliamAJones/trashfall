package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class FoamBox extends Trash {
    public FoamBox(int column, double fallSeconds) {
        super("foam-box", "Expanded-polystyrene foam takeaway box", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RESIDUAL; }
    @Override public String getSortingExplanation() {
        return "EPS foam is excluded from our ordinary recycling. Check for specialist collection.";
    }
}
