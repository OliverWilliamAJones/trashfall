package org.binfinite.trashfall.model;

import java.util.Objects;

public record TrashBin(int column, WasteType type) {
    public TrashBin {
        if (column < 0 || column > 3) throw new IllegalArgumentException("Column must be 0..3");
        Objects.requireNonNull(type);
    }
    public boolean accepts(Trash item) { return type == item.getCorrectBinType(); }
}
