package org.binfinite.trashfall.model;

public record LearningFact(String topic, String message) {
    public LearningFact {
        if (topic == null || topic.isBlank() || message == null || message.isBlank())
            throw new IllegalArgumentException("Facts need a topic and message");
    }
}
