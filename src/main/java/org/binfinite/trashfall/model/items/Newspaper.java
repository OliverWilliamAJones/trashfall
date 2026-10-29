package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class Newspaper extends Trash {
    public Newspaper(int column, double fallSeconds) {
        super("newspaper", "Clean dry newspaper", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RECYCLABLE; }
    @Override public String getSortingExplanation() {
        return "Clean newspaper is recyclable paper. Keep it dry and follow local collection rules.";
    }
}
