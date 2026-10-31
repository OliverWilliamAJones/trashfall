package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class FoamBox extends Trash {
    public FoamBox(int column, double fallSeconds) {
        super("foam-box", "Expanded-polystyrene foam takeaway box", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RESIDUAL; }
    @Override public String getSortingExplanation() {
        return "This is EPS foam, not paper or compostable packaging. The game's ordinary recycling excludes it; specialist foam drop-offs may accept it.";
    }
}
