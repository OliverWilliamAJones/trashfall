package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class BrokenFlipFlop extends Trash {
    public BrokenFlipFlop(int column, double fallSeconds) {
        super("broken-flip-flop", "Damaged rubber/plastic flip-flop", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RESIDUAL; }
    @Override public String getSortingExplanation() {
        return "Damaged footwear is excluded from our ordinary recycling. Try repair or specialist collection.";
    }
}
