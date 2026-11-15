package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class BrokenPlasticHanger extends Trash {
    public BrokenPlasticHanger(int column, double fallSeconds) {
        super("broken-plastic-hanger", "Broken plastic hanger", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RESIDUAL; }
    @Override public String getSortingExplanation() {
        return org.binfinite.trashfall.model.ItemLessons.forId(getId()).why(); }
}
