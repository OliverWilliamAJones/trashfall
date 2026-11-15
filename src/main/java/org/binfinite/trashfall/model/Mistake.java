package org.binfinite.trashfall.model;

/** Attempt-only review data, never saved to disk. */
public record Mistake(String itemId, String itemName, WasteType selectedCategory, WasteType correctCategory, String explanation, boolean shieldProtected) {
    public Mistake(String itemName, WasteType selectedCategory, WasteType correctCategory, String explanation) {
        this("",itemName,selectedCategory,correctCategory,explanation,false);
    }
}
