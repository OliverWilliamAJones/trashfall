package org.binfinite.trashfall.fx;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FreshKeysTest {
    @Test void holdingSpaceOrAnArrowRequiresRelease() {
        var keys = new FreshKeys();
        for (var key : new KeyCode[]{KeyCode.SPACE, KeyCode.DOWN, KeyCode.S, KeyCode.LEFT, KeyCode.RIGHT, KeyCode.A, KeyCode.D}) {
            assertTrue(keys.press(key));
            for (int i = 0; i < 20; i++) assertFalse(keys.press(key));
            keys.release(key); assertTrue(keys.press(key)); keys.release(key);
        }
    }
    @Test void screenAndFocusChangesCannotTurnHeldKeysIntoFreshPresses() {
        var keys = new FreshKeys();
        assertTrue(keys.press(KeyCode.SPACE));
        keys.screenChanged();
        assertFalse(keys.press(KeyCode.SPACE));
        keys.screenChanged(); assertFalse(keys.press(KeyCode.SPACE));
        keys.release(KeyCode.SPACE); assertTrue(keys.press(KeyCode.SPACE));
    }
}
