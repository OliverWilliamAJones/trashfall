package org.binfinite.trashfall.model;

import java.util.Objects;

public record SortResult(boolean correct, WasteType selectedCategory, WasteType correctCategory,
                         String explanation, int awardedPoints) {
    public SortResult {
        Objects.requireNonNull(selectedCategory);
        Objects.requireNonNull(correctCategory);
        if (explanation == null || explanation.isBlank() || correct != (selectedCategory == correctCategory)
                || awardedPoints != (correct ? 1 : 0))
            throw new IllegalArgumentException("Inconsistent sort result");
    }
}
