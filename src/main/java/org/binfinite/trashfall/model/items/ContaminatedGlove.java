package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class ContaminatedGlove extends Trash {
    public ContaminatedGlove(int column, double fallSeconds) {
        super("contaminated-glove", "Blood/body-fluid-contaminated clinical glove", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.HAZARDOUS; }
    @Override public String getSortingExplanation() {
        return "Clinical contamination needs special handling. Ordinary gloves may follow different rules.";
    }
}
