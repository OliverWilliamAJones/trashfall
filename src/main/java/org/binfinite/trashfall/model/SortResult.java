package org.binfinite.trashfall.model;

import java.util.Objects;

public record SortResult(boolean correct, WasteType selectedCategory, WasteType correctCategory,
                         String explanation, int awardedPoints, boolean damagePrevented) {
    public SortResult {
        Objects.requireNonNull(selectedCategory);
        Objects.requireNonNull(correctCategory);
        if (explanation == null || explanation.isBlank() || correct != (selectedCategory == correctCategory)
                || (correct ? awardedPoints != 1 && awardedPoints != 2 : awardedPoints != 0)
                || (correct && damagePrevented))
            throw new IllegalArgumentException("Inconsistent sort result");
    }
}
