package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class Worksheet extends Trash {
    public Worksheet(int column, double fallSeconds) {
        super("worksheet", "Clean dry unlaminated paper worksheet", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RECYCLABLE; }
    @Override public String getSortingExplanation() {
        return "This clean, dry, unlaminated worksheet is ordinary paper accepted by the game collection. Reuse it first; check the school's actual paper rules.";
    }
}
