package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class ContaminatedIvBag extends Trash {
    public ContaminatedIvBag(int column, double fallSeconds) {
        super("contaminated-iv-bag", "Contaminated IV bag", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.HAZARDOUS; }
    @Override public String getSortingExplanation() { return "Blood-contaminated IV plastic needs the facility's infectious-waste stream. No needle is attached; sharps stay separate."; }
}
