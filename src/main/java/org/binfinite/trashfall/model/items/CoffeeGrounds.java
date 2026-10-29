package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class CoffeeGrounds extends Trash {
    public CoffeeGrounds(int column, double fallSeconds) {
        super("coffee-grounds", "Used coffee grounds (no pod)", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.BIODEGRADABLE; }
    @Override public String getSortingExplanation() {
        return "Coffee grounds can be composted. This item has no plastic or metal pod.";
    }
}
