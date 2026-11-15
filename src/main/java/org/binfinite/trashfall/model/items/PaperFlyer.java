package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class PaperFlyer extends Trash {
    public PaperFlyer(int column, double fallSeconds) {
        super("paper-flyer", "Torn paper flyer", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RECYCLABLE; }
    @Override public String getSortingExplanation() { return "Clean, dry, uncoated paper with no tape or lamination. Collect and recycle; not a laminated sign."; }
}
