package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class FoodScrap extends Trash {
    public FoodScrap(int column, double fallSeconds) {
        super("food-scrap", "Raw vegetable scraps", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.BIODEGRADABLE; }
    @Override public String getSortingExplanation() {
        return "Unpackaged vegetable scraps are suitable compost ingredients.";
    }
}
