package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class BrokenUmbrella extends Trash {
    public BrokenUmbrella(int column, double fallSeconds) {
        super("broken-umbrella", "Broken umbrella", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RESIDUAL; }
    @Override public String getSortingExplanation() { return "Broken fabric-and-metal umbrella: repair first, otherwise residual under the game policy; specialist recovery may exist."; }
}
