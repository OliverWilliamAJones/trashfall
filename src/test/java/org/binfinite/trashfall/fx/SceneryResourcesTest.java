package org.binfinite.trashfall.fx;

import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;

class SceneryResourcesTest {
    @Test void retainedManifestAndLitterResourcesResolveWithoutRemovedDecoration() throws Exception {
        String manifest;
        try (var in = getClass().getResourceAsStream("/assets/showman/sprite-manifest.json")) {
            assertNotNull(in);
            manifest = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        assertFalse(manifest.contains("corruption"));
        var files = Pattern.compile("\"file\"\\s*:\\s*\"([^\"]+)\"").matcher(manifest);
        int frames = 0;
        while (files.find()) {
            assertNotNull(getClass().getResource("/assets/showman/" + files.group(1)), files.group(1));
            frames++;
        }
        assertEquals(29, frames, "All original Showman frames remain");
        for (String theme : new String[]{"hospital", "school", "mall", "beach", "city"}) {
            assertNotNull(getClass().getResource("/assets/backgrounds/" + theme + ".png"));
            assertEquals(16, SceneScenery.litter(theme).size());
            for (var litter : SceneScenery.litter(theme))
                assertNotNull(getClass().getResource("/assets/trash/" + litter.id() + ".png"), litter.id());
        }
        assertNull(getClass().getResource("/assets/slime/slime-manifest.json"));
        assertNull(getClass().getResource("/assets/showman/corruption.properties"));
        for (int n = 0; n < 4; n++)
            assertNull(getClass().getResource("/assets/showman/effects/corruption-" + n + ".png"));
    }
}
