package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class MedicineCarton extends Trash {
    public MedicineCarton(int column, double fallSeconds) {
        super("medicine-carton", "Clean medicine carton", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RECYCLABLE; }
    @Override public String getSortingExplanation() { return "Only clean, empty, uncontaminated paperboard outer packaging. No medicines or clinical waste inside."; }
}
