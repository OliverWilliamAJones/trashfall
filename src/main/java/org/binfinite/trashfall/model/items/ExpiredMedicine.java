package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class ExpiredMedicine extends Trash {
    public ExpiredMedicine(int column, double fallSeconds) {
        super("expired-medicine", "Expired medicine", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.HAZARDOUS; }
    @Override public String getSortingExplanation() { return "Unused or expired medicines need the facility's pharmaceutical-waste collection, not drains or ordinary bins."; }
}
