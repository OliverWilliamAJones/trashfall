package org.binfinite.trashfall.fx;

import javafx.scene.input.KeyCode;
import java.util.EnumSet;
import java.util.Set;

/** Key-repeat guard. Screen transitions retain a release barrier for keys already down. */
final class FreshKeys {
    private final Set<KeyCode> held = EnumSet.noneOf(KeyCode.class);
    private final Set<KeyCode> awaitingRelease = EnumSet.noneOf(KeyCode.class);
    boolean press(KeyCode key) { return !awaitingRelease.contains(key) && held.add(key); }
    void release(KeyCode key) { held.remove(key); awaitingRelease.remove(key); }
    void screenChanged() { awaitingRelease.addAll(held); held.clear(); }
}
