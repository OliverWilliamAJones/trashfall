package org.binfinite.trashfall.model;

public enum ChallengeType {
    MUTATION("Mutation Line"), SHUFFLE("Bin Shuffle");
    private final String label;
    ChallengeType(String label){this.label=label;}
    public String label(){return label;}
}
