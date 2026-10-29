package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class DiscardedElectronics extends Trash {
    public DiscardedElectronics(int column, double fallSeconds) {
        super("discarded-electronics", "Broken phone with lithium-ion battery", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.HAZARDOUS; }
    @Override public String getSortingExplanation() {
        return "Use an approved electronics collection service. This battery-containing phone needs special handling, not an ordinary bin.";
    }
}
