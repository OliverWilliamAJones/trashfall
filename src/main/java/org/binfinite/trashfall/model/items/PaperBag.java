package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class PaperBag extends Trash {
    public PaperBag(int column, double fallSeconds) {
        super("paper-bag", "Clean dry uncoated paper bag with paper handles, no lining or window", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RECYCLABLE; }
    @Override public String getSortingExplanation() {
        return "Reuse first. Clean, dry, uncoated paper bags fit this game's paper recycling.";
    }
}
