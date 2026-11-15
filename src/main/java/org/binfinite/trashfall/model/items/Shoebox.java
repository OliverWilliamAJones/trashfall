package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class Shoebox extends Trash {
    public Shoebox(int column, double fallSeconds) {
        super("shoebox", "Clean shoebox", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RECYCLABLE; }
    @Override public String getSortingExplanation() { return "Clean, dry plain paperboard box, no plastic window or laminated coating. Flatten it; reuse first."; }
}
