package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class CoconutHusk extends Trash {
    public CoconutHusk(int column, double fallSeconds) {
        super("coconut-husk", "Discarded coconut husk", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.BIODEGRADABLE; }
    @Override public String getSortingExplanation() { return "Discarded vendor food husk, not naturally occurring habitat material. Biodegradable but slow: suitable managed processing, never leave on the sand."; }
}
