package org.binfinite.trashfall.model;
public enum CleanupPhase {
    CLEANING("Cleaning"), CLEAN_HOLD("Clean hold"), TRANSITION("Changing scenery");
    private final String label;
    CleanupPhase(String label){this.label=label;}
    public String getLabel(){return label;}
}
