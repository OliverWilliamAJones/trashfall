package org.binfinite.trashfall.model;

import java.util.HashSet;
import java.util.List;

public record LevelConfig(int number, String setting, String themeId, int target,
                          double fallSeconds, int powerUpComboInterval, List<String> itemIds, List<LearningFact> facts) {
    public LevelConfig {
        if (number < 1 || target < 1 || powerUpComboInterval < 1 || setting == null || setting.isBlank()
                || themeId == null || !themeId.matches("[a-z-]+")
                || !Double.isFinite(fallSeconds) || fallSeconds < 1)
            throw new IllegalArgumentException("Invalid level settings");
        itemIds = List.copyOf(itemIds);
        facts = List.copyOf(facts);
        if (itemIds.isEmpty() || itemIds.stream().anyMatch(id -> !id.matches("[a-z-]+"))
                || new HashSet<>(itemIds).size() != itemIds.size()
                || facts.size() < 3 || facts.stream().map(LearningFact::message).distinct().count() < 3)
            throw new IllegalArgumentException("Use unique item IDs and at least three distinct facts");
    }
}
