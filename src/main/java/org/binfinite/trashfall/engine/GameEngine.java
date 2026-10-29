package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.io.IOException;
import org.binfinite.trashfall.storage.ProgressRepository;

/** The sole owner of gameplay rules. Commands outside their valid state are harmless no-ops. */
public final class GameEngine {
    private final List<LevelConfig> levels;
    private final TrashCatalog catalog;
    private final Random random;
    private final Player player = new Player();
    private final List<TrashBin> bins = List.of(
        new TrashBin(0, WasteType.BIODEGRADABLE), new TrashBin(1, WasteType.RECYCLABLE),
        new TrashBin(2, WasteType.RESIDUAL), new TrashBin(3, WasteType.HAZARDOUS));
    private final List<String> bag = new ArrayList<>();
    private GameState state = GameState.READY;
    private Trash active;
    private SortResult lastResult;
    private String lastItemId;
    private int levelIndex;
    private int progress;
    private int levelStartScore;
    private ProgressProfile profile = new ProgressProfile(0);
    private ProgressRepository repository;
    private String progressWarning;
    private boolean warned;

    public GameEngine() { this(StandardLevels.all(), new TrashCatalog(), new Random()); }
    public GameEngine(List<LevelConfig> levels, TrashCatalog catalog, Random random) {
        this.levels = List.copyOf(levels);
        this.catalog = Objects.requireNonNull(catalog);
        this.random = Objects.requireNonNull(random);
        if (levels.isEmpty()) throw new IllegalArgumentException("At least one level is required");
        for (int i = 0; i < levels.size(); i++) {
            var level = levels.get(i);
            if (level.number() != i + 1 || !catalog.ids().containsAll(level.itemIds()))
                throw new IllegalArgumentException("Levels must be sequential with known items");
        }
    }

    public GameEngine(ProgressRepository repository) {
        this();
        this.repository = Objects.requireNonNull(repository);
        try { profile = repository.load(); }
        catch (IOException | SecurityException ex) { warn("Saved progress could not be loaded. Using a fresh session."); }
    }
    private void warn(String message) {
        if (!warned) { progressWarning = message; warned = true; }
    }
    public Optional<String> takeProgressWarning() {
        String message = progressWarning; progressWarning = null; return Optional.ofNullable(message);
    }
    public ProgressProfile getProfile() { return profile; }
    public List<LevelConfig> getLevels() { return levels; }
    public void showLevelSelection() { if (state == GameState.READY) state = GameState.LEVEL_SELECTION; }
    public void showHelp() { if (state == GameState.READY) state = GameState.HELP; }
    public boolean startLevel(int number) {
        if (number < 1 || number > levels.size() || number > 5) throw new IllegalArgumentException("Invalid level number");
        if ((state != GameState.READY && state != GameState.LEVEL_SELECTION) || !profile.isAvailable(number)) return false;
        levelIndex = number - 1;
        beginAttempt(0);
        return true;
    }
    private void recordCompletion() {
        ProgressProfile next = profile.complete(getLevel().number());
        if (next.equals(profile)) return;
        profile = next; // A failed disk write never loses this session's unlock.
        if (repository != null) {
            try { repository.save(profile); }
            catch (IOException | SecurityException ex) { warn("Progress could not be saved. Unlocks remain available this session."); }
        }
    }
    public void startCampaign() {
        if (state != GameState.READY) return;
        startLevel(1);
    }
    private void beginAttempt(int startScore) {
        levelStartScore = startScore;
        player.resetForLevel(startScore);
        progress = 0;
        lastResult = null;
        lastItemId = null;
        bag.clear();
        spawn();
    }
    private void spawn() {
        if (bag.isEmpty()) {
            bag.addAll(getLevel().itemIds());
            Collections.shuffle(bag, random);
            // Avoid a duplicate at the boundary between two shuffled bags.
            int next = bag.size() - 1;
            if (next > 0 && bag.get(next).equals(lastItemId)) Collections.swap(bag, 0, next);
        }
        lastItemId = bag.removeLast();
        active = catalog.create(lastItemId, random.nextInt(4), getLevel().fallSeconds());
        state = GameState.RUNNING;
    }
    public void moveLeft() { if (state == GameState.RUNNING) active.move(-1); }
    public void moveRight() { if (state == GameState.RUNNING) active.move(1); }
    public void update(double deltaSeconds) {
        if (!Double.isFinite(deltaSeconds) || deltaSeconds < 0)
            throw new IllegalArgumentException("Time must be finite and nonnegative");
        if (state != GameState.RUNNING) return;
        active.update(deltaSeconds);
        if (active.getY() >= 1) resolveLanding();
        // Excess time is deliberately discarded: it must never affect a newly spawned item.
    }
    public void hardDrop() {
        if (state != GameState.RUNNING) return;
        active.hardDrop();
        resolveLanding();
    }
    private void resolveLanding() {
        TrashBin selected = bins.get(active.getColumn());
        boolean correct = selected.accepts(active);
        lastResult = new SortResult(correct, selected.type(), active.getCorrectBinType(),
            active.getSortingExplanation(), correct ? 1 : 0);
        active = null; // Remove ownership before making any transition: this item cannot resolve twice.
        if (correct) { player.correctSort(); progress++; }
        else player.wrongSort();
        if (player.getHp() == 0) state = GameState.GAME_OVER;
        else if (progress == getLevel().target()) {
            recordCompletion();
            state = GameState.LEVEL_COMPLETE;
        }
        else if (!correct) state = GameState.FEEDBACK;
        else spawn(); // Correct feedback is nonblocking; the front end briefly shows lastResult.
    }
    public void acknowledgeFeedback() { if (state == GameState.FEEDBACK) { lastResult = null; spawn(); } }
    public void pause() { if (state == GameState.RUNNING) state = GameState.PAUSED; }
    public void resume() { if (state == GameState.PAUSED) state = GameState.RUNNING; }
    public void togglePause() { if (state == GameState.PAUSED) resume(); else pause(); }
    public void retry() { if (state == GameState.GAME_OVER) beginAttempt(levelStartScore); }
    public void continueLevel() {
        if (state != GameState.LEVEL_COMPLETE) return;
        if (levelIndex == levels.size() - 1) state = GameState.CAMPAIGN_COMPLETE;
        else { levelIndex++; beginAttempt(player.getScore()); }
    }
    public void returnToMenu() {
        state = GameState.READY;
        active = null;
        lastResult = null;
        bag.clear();
        lastItemId = null;
        levelIndex = 0;
        progress = 0;
        levelStartScore = 0;
        player.resetForLevel(0);
    }

    public GameState getState() { return state; }
    public LevelConfig getLevel() { return levels.get(levelIndex); }
    public List<TrashBin> getBins() { return bins; }
    public int getHp() { return player.getHp(); }
    public int getScore() { return player.getScore(); }
    public int getCombo() { return player.getCombo(); }
    public int getProgress() { return progress; }
    public Optional<SortResult> getLastResult() { return Optional.ofNullable(lastResult); }
    public Optional<ItemView> getActiveItem() {
        return active == null ? Optional.empty() : Optional.of(new ItemView(
            active.getId(), active.getName(), active.getColumn(), active.getY()));
    }
}
