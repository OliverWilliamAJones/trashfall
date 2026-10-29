package org.binfinite.trashfall.model;

/** Attempt-only review data, never saved to disk. */
public record Mistake(String itemName, WasteType selectedCategory, WasteType correctCategory, String explanation) { }
