package org.binfinite.trashfall.model;

public enum WasteType {
    BIODEGRADABLE("Biodegradable"), RECYCLABLE("Recyclable"),
    RESIDUAL("Residual / Non-recyclable"), HAZARDOUS("Hazardous");

    private final String label;
    WasteType(String label) { this.label = label; }
    public String getLabel() { return label; }
}
