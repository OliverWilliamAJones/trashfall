package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class StreetMask extends Trash {
    public StreetMask(int column, double fallSeconds) {
        super("street-mask", "Nonclinical street mask with no known blood/body-fluid contamination", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RESIDUAL; }
    @Override public String getSortingExplanation() {
        return "This nonclinical disposable mask goes in Residual under our collection rules.";
    }
}
