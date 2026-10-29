package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class CeramicCup extends Trash {
    public CeramicCup(int column, double fallSeconds) {
        super("ceramic-cup", "Broken ceramic cup (no contamination)", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RESIDUAL; }
    @Override public String getSortingExplanation() {
        return "Ceramics do not belong in ordinary glass recycling. Follow local rules for safe handling of broken pieces.";
    }
}
