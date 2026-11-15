package org.binfinite.trashfall.storage;

import org.binfinite.trashfall.model.ProgressProfile;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

/** Local-only versioned storage. An injected path keeps tests away from real profiles. */
public final class ProgressRepository {
    private final Path file;
    public ProgressRepository(Path file) { this.file = file.toAbsolutePath(); }
    public static Path defaultPath() {
        String override = System.getProperty("trashfall.progressFile");
        if (override != null && !override.isBlank()) return Path.of(override);
        String local = System.getenv("LOCALAPPDATA");
        Path base = local == null || local.isBlank() ? Path.of(System.getProperty("user.home"), ".local", "share") : Path.of(local);
        return base.resolve("Binfinite").resolve("TrashFall").resolve("progress.properties");
    }
    public ProgressProfile load() throws IOException {
        if (Files.notExists(file)) return new ProgressProfile(0);
        Properties values = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            values.load(reader);
            boolean mutation=optionalFlag(values,"mutationTutorialSeen"),shuffle=optionalFlag(values,"shuffleTutorialSeen");
            if ("2".equals(values.getProperty("version")) && values.size() == 2) {
                String clears = values.getProperty("completed", "!");
                if (!clears.matches("[1-5](,[1-5])*") && !clears.isEmpty()) throw new IllegalArgumentException("Invalid clears");
                java.util.Set<Integer> completed = new java.util.HashSet<>();
                if (!clears.isEmpty()) for (String id : clears.split(",")) {
                    if (!completed.add(Integer.parseInt(id))) throw new IllegalArgumentException("Duplicate clear");
                }
                return new ProgressProfile(completed,mutation,shuffle);
            }
            if (!"1".equals(values.getProperty("version")) || values.size() != 2)
                throw new IllegalArgumentException("Unsupported or incomplete progress");
            String completed = values.getProperty("completedLevels", "");
            if (!completed.matches("[0-5]")) throw new IllegalArgumentException("Invalid completion count");
            return new ProgressProfile(new ProgressProfile(Integer.parseInt(completed)).completed(),mutation,shuffle);
        } catch (IllegalArgumentException ex) { throw new IOException("Invalid progress file", ex); }
    }
    private static boolean optionalFlag(Properties values,String key) {
        String value=(String)values.remove(key);
        if(value==null)return false;
        if(!value.equals("true") && !value.equals("false"))throw new IllegalArgumentException("Invalid tutorial flag");
        return Boolean.parseBoolean(value);
    }
    public void save(ProgressProfile profile) throws IOException {
        Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(file.getParent(), "progress-", ".tmp");
        try {
            Properties values = new Properties();
            if (profile.completed().equals(new ProgressProfile(profile.completedLevels()).completed())) {
                values.setProperty("version", "1");
                values.setProperty("completedLevels", Integer.toString(profile.completedLevels()));
            } else {
                values.setProperty("version", "2");
                values.setProperty("completed", profile.completed().stream().sorted().map(String::valueOf).collect(java.util.stream.Collectors.joining(",")));
            }
            if(profile.mutationTutorialSeen())values.setProperty("mutationTutorialSeen","true");
            if(profile.shuffleTutorialSeen())values.setProperty("shuffleTutorialSeen","true");
            try (Writer writer = Files.newBufferedWriter(temporary)) { values.store(writer, "TrashFall local level progress"); }
            try { Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException ex) { Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(temporary); }
    }
}
