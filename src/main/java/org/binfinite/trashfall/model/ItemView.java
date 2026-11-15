package org.binfinite.trashfall.model;

/** Immutable public projection; a front end cannot move or reveal the engine's item. */
public record ItemView(String id, String name, int column, double y, boolean transformed) {
    public ItemView(String id, String name, int column, double y) { this(id, name, column, y, false); }
}
