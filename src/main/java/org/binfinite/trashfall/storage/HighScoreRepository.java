package org.binfinite.trashfall.storage;
import org.binfinite.trashfall.model.HighScoreEntry;
import java.io.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
/** Bounded local format with safe replacement. Call only on load and legitimate clears. */
public final class HighScoreRepository {
    private final Path file;
    public HighScoreRepository(Path file) { this.file = file.toAbsolutePath(); }
    public List<HighScoreEntry> load() throws IOException {
        if (Files.notExists(file)) return List.of();
        if (Files.size(file) > 32768) throw new IOException("Score file too large");
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            p.load(reader);
            if (!"1".equals(p.getProperty("version"))) throw new IllegalArgumentException("Version");
            int count = Integer.parseInt(p.getProperty("count"));
            if (count < 0 || count > 35 || p.size() != 2 + count * 3) throw new IllegalArgumentException("Length");
            List<HighScoreEntry> entries = new ArrayList<>();
            for (int i=0; i<count; i++) {
                String board=p.getProperty(i+".board");int score=Integer.parseInt(p.getProperty(i+".score"));Instant time=Instant.parse(p.getProperty(i+".time"));
                // Version 1 previously allowed 35 rows including campaign. Ignore only that retired board.
                if("campaign".equals(board)) {
                    if(score<0 || time.isBefore(Instant.EPOCH) || time.isAfter(Instant.parse("9999-12-31T23:59:59Z")))throw new IllegalArgumentException("Legacy score");
                } else entries.add(new HighScoreEntry(board,score,time));
            }
            if (!rank(entries).equals(entries)) throw new IllegalArgumentException("Order or board length");
            return List.copyOf(entries);
        } catch (RuntimeException ex) { throw new IOException("Invalid high scores", ex); }
    }
    /** Earlier timestamps win score ties; identical timestamps retain insertion order. */
    public static List<HighScoreEntry> rank(List<HighScoreEntry> entries) {
        List<HighScoreEntry> result = new ArrayList<>();
        for (String board : HighScoreEntry.BOARDS) entries.stream().filter(e -> e.board().equals(board))
            .sorted(Comparator.comparingInt(HighScoreEntry::score).reversed().thenComparing(HighScoreEntry::recordedAt))
            .limit(5).forEach(result::add);
        return List.copyOf(result);
    }
    public void save(List<HighScoreEntry> entries) throws IOException {
        entries = rank(entries); Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), "scores-", ".tmp");
        try {
            Properties p = new Properties(); p.setProperty("version", "1"); p.setProperty("count", ""+entries.size());
            for (int i=0; i<entries.size(); i++) {
                var e=entries.get(i); p.setProperty(i+".board",e.board()); p.setProperty(i+".score",""+e.score()); p.setProperty(i+".time",e.recordedAt().toString());
            }
            try (Writer writer=Files.newBufferedWriter(temp)) { p.store(writer,"TrashFall local high scores"); }
            try { Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException ex) { Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(temp); }
    }
}
