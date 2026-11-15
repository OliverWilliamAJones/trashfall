package org.binfinite.trashfall.model.items;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.WasteType;

public final class ThermalReceipt extends Trash {
    public ThermalReceipt(int column, double fallSeconds) {
        super("thermal-receipt", "Thermal receipt", column, fallSeconds);
    }
    @Override public WasteType getCorrectBinType() { return WasteType.RESIDUAL; }
    @Override public String getSortingExplanation() { return "Thermal-coated receipt: excluded from this game's paper recycling. Ordinary uncoated receipts may differ."; }
}
