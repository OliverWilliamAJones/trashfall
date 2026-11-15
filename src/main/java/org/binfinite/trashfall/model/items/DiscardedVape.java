package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class DiscardedVape extends Trash {
    public DiscardedVape(int column, double fallSeconds) {
        super("discarded-vape", "Discarded vape", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.HAZARDOUS; }
    @Override public String getSortingExplanation() { return "Battery and possible nicotine residue require dedicated collection. Never put a vape into ordinary trash or mixed recycling; do not dismantle it."; }
}
