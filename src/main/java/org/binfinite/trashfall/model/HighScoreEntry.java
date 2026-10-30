package org.binfinite.trashfall.model;
import java.time.Instant;
import java.util.List;
/** Explicit board IDs; no unused modes. Scores are immutable completion records. */
public record HighScoreEntry(String board, int score, Instant recordedAt) {
    public static final List<String> BOARDS = List.of("level-1", "level-2", "level-3", "level-4", "level-5", "campaign", "infinite");
    public HighScoreEntry {
        if (!BOARDS.contains(board) || score < 0 || recordedAt == null || (recordedAt.isBefore(Instant.EPOCH) || recordedAt.isAfter(Instant.parse("9999-12-31T23:59:59Z"))))
            throw new IllegalArgumentException("Invalid high score");
    }
}
