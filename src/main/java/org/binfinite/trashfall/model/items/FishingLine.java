package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class FishingLine extends Trash {
    public FishingLine(int column, double fallSeconds) {
        super("fishing-line", "Monofilament fishing line without a hook", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RESIDUAL; }
    @Override public String getSortingExplanation() {
        return "Use dedicated monofilament collection where available. With no service in this game, cut line into short lengths and secure it in covered residual waste to prevent entanglement.";
    }
}
