package org.binfinite.trashfall.model;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** One educational source for console explanations, Guide and captured-item Review. */
public final class ItemLessons {
    public static final String COLLECTION_NOTE = "These are the game's sorting rules. Your local collection may differ.";
    public record Lesson(String why, Optional<String> hazardSafetyTip) { }
    private static final Map<String, Lesson> LESSONS = load();
    private ItemLessons() { }
    public static Lesson forId(String id) {
        var lesson = LESSONS.get(id);
        if (lesson == null) throw new IllegalArgumentException("Unknown lesson ID: " + id);
        return lesson;
    }
    public static Set<String> ids() { return LESSONS.keySet(); }
    private static Map<String, Lesson> load() {
        var properties = new Properties();
        try (var stream = ItemLessons.class.getResourceAsStream("/content/item-lessons.properties")) {
            if (stream == null) throw new IllegalStateException("Missing item lessons");
            properties.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
        } catch (java.io.IOException e) { throw new IllegalStateException("Cannot load lessons", e); }
        var result = new HashMap<String, Lesson>();
        for (String key : properties.stringPropertyNames()) if (key.endsWith(".why")) {
            String id = key.substring(0, key.length() - 4);
            String why = properties.getProperty(key).strip();
            if (why.isEmpty()) throw new IllegalStateException("Empty lesson: " + id);
            result.put(id, new Lesson(why, Optional.ofNullable(properties.getProperty(id + ".safety"))));
        }
        return Map.copyOf(result);
    }
}
