package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class PaperNotebook extends Trash {
    public PaperNotebook(int column, double fallSeconds) {
        super("paper-notebook", "Used paper notebook", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RECYCLABLE; }
    @Override public String getSortingExplanation() { return "Clean, dry paper cover/pages without plastic lamination. Reuse blank pages first; follow local binding rules."; }
}
