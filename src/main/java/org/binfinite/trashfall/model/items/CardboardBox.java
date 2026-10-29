package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class CardboardBox extends Trash {
    public CardboardBox(int column, double fallSeconds) {
        super("cardboard-box", "Clean dry cardboard box", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RECYCLABLE; }
    @Override public String getSortingExplanation() {
        return "Clean cardboard can be recycled. Flatten the box and keep it dry.";
    }
}
