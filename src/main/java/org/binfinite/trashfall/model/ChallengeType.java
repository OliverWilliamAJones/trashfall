package org.binfinite.trashfall.model;

public enum ChallengeType {
    MUTATION("Mutation Line"), SHUFFLE("Bin Shuffle");
    private final String label;
    ChallengeType(String label){this.label=label;}
    public String label(){return label;}
    public String instructions(){return this==MUTATION
        ? "Cross the red line and your item changes. Sort the NEW item. Drop before the line to keep the old one.\nMall, City & Infinite · Watch correct sorts left.\nThis is an arcade mechanic, not a real disposal rule."
        : "The bins switch places. Follow their labels—not their old lanes. They return when the counter ends.\nBeach, City & Infinite · Watch correct sorts left.";}

}
