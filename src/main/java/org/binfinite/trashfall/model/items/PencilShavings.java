package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class PencilShavings extends Trash {
    public PencilShavings(int column, double fallSeconds) {
        super("pencil-shavings", "Unpainted pencil shavings", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.BIODEGRADABLE; }
    @Override public String getSortingExplanation() { return "Only clean shavings from untreated, unpainted wooden pencils. Suitable managed composting; not colored coatings or eraser debris."; }
}
