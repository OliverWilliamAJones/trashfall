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
    private boolean progressReadOnly;
    private String progressWarning;
    private boolean warned;
    private boolean developerMode;
    private GameState pausedState;
    private GameState reviewState;
    private double transitionRemaining;
    private double feedbackRemaining;
    private ItemView lastLanding;
    private final List<Mistake> mistakes = new ArrayList<>();
    private int attemptId;
    private final PowerUps powerUps;
    private GameMode mode=GameMode.STANDARD;
    private final InfiniteConfig infiniteConfig;
    private final Random backgroundRandom;
    private InfiniteScenes scenes;
    private int itemCleanupScene;
    private String poolKey="";
    private boolean infiniteFinalized;
    private double itemFallSeconds;
    private ChallengeScheduler challenges;
    private Random challengeMutationRandom=new Random(101),challengeShuffleRandom=new Random(102),challengeOrderRandom=new Random(103),replacementRandom=new Random(104);
    private boolean transformed,pendingCompletion;
    private long itemToken;
    public Optional<ChallengeSnapshot> getChallengeSnapshot(){return challenges==null?Optional.empty():Optional.of(challenges.snapshot());}
    public long getItemToken(){return itemToken;}
    /** Independent streams, configured before play; never consume trash/reward/scenery RNG. */
    public void configureChallengeRandoms(Random mutation,Random shuffle,Random order,Random replacement) {
        if(state!=GameState.READY || attemptId!=0)throw new IllegalStateException("Configure before play");
        challengeMutationRandom=Objects.requireNonNull(mutation);challengeShuffleRandom=Objects.requireNonNull(shuffle);challengeOrderRandom=Objects.requireNonNull(order);replacementRandom=Objects.requireNonNull(replacement);
    }

    public GameMode getMode(){return mode;}
    public boolean canStartInfinite(){return levels.size()==5 && levels.stream().map(LevelConfig::themeId).distinct().count()==5 && (developerMode || profile.completed().containsAll(List.of(1,2,3,4,5)));}
    public java.util.OptionalInt getBest(String board) {
        if(!HighScoreEntry.BOARDS.contains(board))throw new IllegalArgumentException("Unknown scoreboard");
        return highScores.stream().filter(e->e.board().equals(board)).mapToInt(HighScoreEntry::score).max();
    }
    public String getScoreboardId(){return mode==GameMode.INFINITE ? "infinite" : "level-"+getLevel().number();}
    public LevelConfig getSetting(){return mode==GameMode.INFINITE ? scenes.setting() : getLevel();}
    public Optional<InfiniteSnapshot> getInfiniteSnapshot(){return mode==GameMode.INFINITE ? Optional.of(scenes.snapshot(progress,itemFallSeconds)) : Optional.empty();}
    public int getRewardInterval(){return mode==GameMode.INFINITE ? infiniteConfig.rewardInterval() : getLevel().powerUpComboInterval();}
    public boolean startInfinite() {
        if((state!=GameState.READY && state!=GameState.LEVEL_SELECTION) || !canStartInfinite())return false;
        var nextScenes=new InfiniteScenes(levels,infiniteConfig,backgroundRandom);
        mode=GameMode.INFINITE;campaignEligible=false;infiniteFinalized=false;
        scenes=nextScenes;beginAttempt(0);return true;
    }
    private void finalizeInfinite() {
        if(mode!=GameMode.INFINITE || infiniteFinalized)return;
        infiniteFinalized=true;
        if(player.getScore()>0){var entries=new ArrayList<>(highScores);entries.add(new HighScoreEntry("infinite",player.getScore(),scoreClock.instant()));saveScores(entries);}
    }

    private org.binfinite.trashfall.storage.HighScoreRepository scoreRepository;
    private List<HighScoreEntry> highScores = List.of();
    private java.time.Clock scoreClock = java.time.Clock.systemUTC();
    private boolean campaignEligible;
    private boolean firstClear;
    private int previewLevel = 1;
    public List<HighScoreEntry> getHighScores() { return highScores; }
    public boolean isFirstClear() { return firstClear; }
    public int getCleanupStage() { return mode==GameMode.INFINITE ? CleanupProgress.stage(scenes.progress(),scenes.target()) : CleanupProgress.stage(progress, getLevel().target()); }
    public int getPreviewLevel() { return previewLevel; }
    public void showHighScores() { if (state == GameState.READY) state = GameState.HIGH_SCORES; }
    public void viewCleanup() { if (state == GameState.LEVEL_COMPLETE) state = GameState.CLEANUP_REVIEW; }
    public void closeCleanup() { if (state == GameState.CLEANUP_REVIEW) state = GameState.LEVEL_COMPLETE; }
    public void previewCleanup(int number) {
        if (developerMode && state == GameState.LEVEL_SELECTION && number >= 1 && number <= levels.size()) {
            previewLevel = number; state = GameState.CLEANUP_PREVIEW;
        }
    }
    /** Assemble storage once before play; plain seeded engines remain in memory. */
    public void configureHighScores(org.binfinite.trashfall.storage.HighScoreRepository repository, java.time.Clock clock) {
        if (state != GameState.READY || scoreRepository != null) throw new IllegalStateException("Configure before play");
        scoreRepository = Objects.requireNonNull(repository); scoreClock = Objects.requireNonNull(clock);
        try { highScores = repository.load(); }
        catch (IOException | SecurityException ex) { warn("High scores could not be loaded. Using session scores."); }
    }
    private void recordScores() {
        var entries = new ArrayList<>(highScores); var time = scoreClock.instant();
        entries.add(new HighScoreEntry("level-" + getLevel().number(), player.getScore() - levelStartScore, time));
        if (campaignEligible && levelIndex == 4 && levels.size() == 5)
            entries.add(new HighScoreEntry("campaign", player.getScore(), time));
        saveScores(entries);
    }
    private void saveScores(List<HighScoreEntry> entries) {
        highScores = org.binfinite.trashfall.storage.HighScoreRepository.rank(entries);
        if (scoreRepository != null) try { scoreRepository.save(highScores); }
        catch (IOException | SecurityException ex) { warn("High scores could not be saved. Scores remain available this session."); }
    }

    public GameEngine() { this(StandardLevels.all(), new TrashCatalog(), new Random(), new Random(), new Random(), InfiniteConfig.standard()); configureChallengeRandoms(new Random(),new Random(),new Random(),new Random()); }
    /** Seeded callers get a deterministic independent reward stream; production uses three fresh streams. */
    public GameEngine(List<LevelConfig> levels, TrashCatalog catalog, Random random) {
        this(levels, catalog, random, new Random(0));
    }
    public GameEngine(List<LevelConfig> levels, TrashCatalog catalog, Random random, Random rewardRandom) {
        this(levels,catalog,random,rewardRandom,new Random(0),InfiniteConfig.standard());
    }
    public GameEngine(List<LevelConfig> levels, TrashCatalog catalog, Random random, Random rewardRandom,
            Random backgroundRandom, InfiniteConfig infiniteConfig) {
        this(levels,catalog,random,rewardRandom,backgroundRandom,infiniteConfig,new ProgressProfile(0));
    }
    /** Immutable starting profile and independent streams make mode rules reproducible without disk. */
    public GameEngine(List<LevelConfig> levels, TrashCatalog catalog, Random random, Random rewardRandom,
            Random backgroundRandom, InfiniteConfig infiniteConfig, ProgressProfile profile) {
        this.profile=Objects.requireNonNull(profile);
        this.backgroundRandom=Objects.requireNonNull(backgroundRandom);
        this.infiniteConfig=Objects.requireNonNull(infiniteConfig);
        if(!catalog.ids().containsAll(infiniteConfig.genericItemIds()))throw new IllegalArgumentException("Unknown generic items");
        powerUps = new PowerUps(rewardRandom);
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
        catch (IOException | SecurityException ex) { progressReadOnly=true;warn("Saved progress could not be loaded. Using a fresh session."); }
    }
    public GameEngine(LaunchConfig config) {
        this(new ProgressRepository(config.progressFile()));
        developerMode = config.developerMode();
        configureHighScores(new org.binfinite.trashfall.storage.HighScoreRepository(config.highScoreFile()), java.time.Clock.systemUTC());
    }
    public boolean isDeveloperMode() { return developerMode; }
    public boolean canSelectLevel(int number) {
        return number >= 1 && number <= levels.size() && number <= 5 && (developerMode || profile.isAvailable(number));
    }
    public List<ActiveEffect> getActiveEffects() { return powerUps.snapshots(); }
    public Optional<RewardNotice> getRewardNotice() { return powerUps.notice(); }
    public long getNextPowerUpCombo() {
        int interval = getRewardInterval();
        return ((long) player.getCombo() / interval + 1) * interval;
    }
    public int getAttemptId() { return attemptId; }
    public List<Mistake> getMistakes() { return List.copyOf(mistakes); }
    public boolean isFeedbackVisible() { return feedbackRemaining > 0; }
    public Optional<ItemView> getDisplayItem() { return active == null ? Optional.ofNullable(lastLanding) : getActiveItem(); }
    public void reviewMistakes() {
        if (state == GameState.GAME_OVER || state == GameState.LEVEL_COMPLETE) {
            reviewState = state; state = GameState.REVIEW_MISTAKES;
        }
    }
    public void closeReview() { if (state == GameState.REVIEW_MISTAKES) state = reviewState; }
    public void returnToLevelSelection() { returnToMenu(); state = GameState.LEVEL_SELECTION; }
    private void warn(String message) {
        if (!warned) { progressWarning = message; warned = true; }
    }
    public Optional<String> takeProgressWarning() {
        String message = progressWarning; progressWarning = null; return Optional.ofNullable(message);
    }
    public ProgressProfile getProfile() { return profile; }
    /** Home-only reset: persist first, then publish the new authoritative snapshot. */
    public boolean resetProgress() {
        if(state!=GameState.READY)return false;
        var fresh=new ProgressProfile(0);
        try {
            if(repository!=null)repository.save(fresh);
            profile=fresh;progressReadOnly=false;firstClear=false;previewLevel=1;return true;
        } catch(IOException | SecurityException failure) {
            // Reconcile an ambiguous I/O failure, while never reporting it as success.
            if(repository!=null)try {profile=repository.load();}catch(IOException | SecurityException ignored) { }
            return false;
        }
    }
    public boolean clearHighScores() {
        if(state!=GameState.READY)return false;
        try {
            if(scoreRepository!=null)scoreRepository.save(List.of());
            highScores=List.of();return true;
        } catch(IOException | SecurityException failure) {
            if(scoreRepository!=null)try {highScores=scoreRepository.load();}catch(IOException | SecurityException ignored) { }
            return false;
        }
    }
    /** Called only by explicit pre-entry confirmation; on-demand Help does not call this. */
    public boolean markTutorialSeen(ChallengeType type) {
        Objects.requireNonNull(type);
        if((state!=GameState.READY && state!=GameState.LEVEL_SELECTION && state!=GameState.LEVEL_COMPLETE) || !canSelectLevel(type==ChallengeType.MUTATION?3:4))return false;
        var next=profile.seeTutorial(type);if(next.equals(profile))return true;
        profile=next;
        if(repository!=null && !progressReadOnly)try {repository.save(profile);}catch(IOException | SecurityException failure){warn("Tutorial reminder could not be saved. It may appear again next launch.");}
        return true;
    }
    /** Presentation-only discovery; these operations cannot award clears or points. */
    void updateStory(StoryProgress story) {
        var next=profile.withStory(story);if(next.equals(profile))return;profile=next;
        if(repository!=null && !progressReadOnly)try {repository.save(profile);}catch(IOException | SecurityException failure){warn("Story progress could not be saved. It remains available this session.");}
    }
    public List<LevelConfig> getLevels() { return levels; }
    public void showLevelSelection() { if (state == GameState.READY) state = GameState.LEVEL_SELECTION; }
    public void showHelp() { if (state == GameState.READY) state = GameState.HELP; }
    public boolean startLevel(int number) {
        if (number < 1 || number > levels.size() || number > 5) throw new IllegalArgumentException("Invalid level number");
        if ((state != GameState.READY && state != GameState.LEVEL_SELECTION) || !canSelectLevel(number)) return false;
        mode=GameMode.STANDARD;
        campaignEligible = number == 1;
        levelIndex = number - 1;
        beginAttempt(0);
        return true;
    }
    private void recordCompletion() {
        ProgressProfile next = profile.complete(getLevel().number(), developerMode);
        if (next.equals(profile)) return;
        profile = next; // A failed disk write never loses this session's unlock.
        if (repository != null && !progressReadOnly) {
            try { repository.save(profile); }
            catch (IOException | SecurityException ex) { warn("Progress could not be saved. Unlocks remain available this session."); }
        }
    }
    public void startCampaign() {
        if (state != GameState.READY) return;
        startLevel(1);
    }
    private void beginAttempt(int startScore) {
        challenges=new ChallengeScheduler(getLevel().number(),getLevel().target(),mode==GameMode.INFINITE,challengeMutationRandom,challengeShuffleRandom,challengeOrderRandom);pendingCompletion=false;
        powerUps.clear();
        firstClear = false;
        attemptId++; mistakes.clear(); transitionRemaining = 0; feedbackRemaining = 0; lastLanding = null;
        levelStartScore = startScore;
        player.resetForLevel(startScore);
        progress = 0;
        lastResult = null;
        lastItemId = null;
        bag.clear();poolKey="";
        spawn();
    }
    private void spawn() {
        List<String> pool=mode==GameMode.INFINITE ? scenes.pool() : getLevel().itemIds();
        String key=mode==GameMode.INFINITE ? scenes.ordinal()+":"+(scenes.phase()==CleanupPhase.CLEANING ? "themed" : "generic") : "standard-"+levelIndex;
        if(!poolKey.equals(key)){bag.clear();poolKey=key;}
        if (bag.isEmpty()) {
            bag.addAll(pool);
            Collections.shuffle(bag, random);
            // Avoid a duplicate at the boundary between two shuffled bags.
            int next = bag.size() - 1;
            if (next > 0 && bag.get(next).equals(lastItemId)) Collections.swap(bag, 0, next);
        }
        lastItemId = bag.removeLast();
        itemCleanupScene=mode==GameMode.INFINITE ? scenes.spawnEligibility() : -1;
        itemFallSeconds=mode==GameMode.INFINITE ? infiniteConfig.fallSeconds(scenes.backgroundsCleared()) : getLevel().fallSeconds();
        active = catalog.create(lastItemId, random.nextInt(4), itemFallSeconds);transformed=false;itemToken++;
        state = GameState.RUNNING;
    }
    public void moveLeft() { if (state == GameState.RUNNING) active.move(-1); }
    public void moveRight() { if (state == GameState.RUNNING) active.move(1); }
    public void update(double deltaSeconds) {
        if (!Double.isFinite(deltaSeconds) || deltaSeconds < 0)
            throw new IllegalArgumentException("Time must be finite and nonnegative");
        if(state==GameState.CHALLENGE) {
            challenges.advance(deltaSeconds);
            if(!challenges.busy()) {if(pendingCompletion)finishLevel();else spawn();}
            return;
        }
        if (state != GameState.RUNNING && state != GameState.FEEDBACK) return;
        if (state == GameState.FEEDBACK) {
            feedbackRemaining = Math.max(0, feedbackRemaining - deltaSeconds);
            transitionRemaining = Math.max(0, transitionRemaining - deltaSeconds);
            if (transitionRemaining == 0) spawn();
            return;
        }
        // Integrate only until landing. Slow Motion's countdown uses real gameplay seconds.
        double normalTravel = (1 - active.getY()) / active.getBaseFallingSpeed();
        double slowLeft = powerUps.remaining(PowerUpType.SLOW_MOTION);
        double landingTime = normalTravel <= slowLeft * 0.5 ? normalTravel * 2
            : slowLeft + normalTravel - slowLeft * 0.5;
        double elapsed = Math.min(deltaSeconds, landingTime);
        double slowed = Math.min(elapsed, slowLeft);
        active.update(slowed * 0.5 + elapsed - slowed);
        if(mode==GameMode.INFINITE)scenes.update(elapsed);
        powerUps.elapse(elapsed); // At exact expiry the effect is inactive for this landing.
        feedbackRemaining = Math.max(0, feedbackRemaining - elapsed);
        // Base speed is unchanged by replacement, so integrated travel remains identical.
        // Crossing is processed before landing even if this update crosses both anchors.
        if(!transformed && challenges.snapshot().active(ChallengeType.MUTATION) && active.getY()>=.4) {
            var pool=mode==GameMode.INFINITE?catalog.ids().stream().sorted().toList():getLevel().itemIds();
            var choices=pool.stream().filter(id->!id.equals(active.getId())).toList();
            if(!choices.isEmpty()) {
                var replacement=catalog.create(choices.get(replacementRandom.nextInt(choices.size())),active.getColumn(),itemFallSeconds);
                replacement.continueFallFrom(active);active=replacement;
            }
            transformed=true;
        }
        if (deltaSeconds >= landingTime) { active.hardDrop(); resolveLanding(); }
        // Excess time is deliberately discarded: it must never affect a newly spawned item.
    }
    public void hardDrop() {
        if (state != GameState.RUNNING) return;
        active.hardDrop();
        resolveLanding();
    }
    private void resolveLanding() {
        TrashBin selected = getBins().get(active.getColumn());
        boolean correct = selected.accepts(active);
        int points = correct ? (powerUps.has(PowerUpType.DOUBLE_POINTS) ? 2 : 1) : 0;
        boolean shieldUsed = !correct && powerUps.consumeShield();
        lastResult = new SortResult(correct, selected.type(), active.getCorrectBinType(),
            active.getSortingExplanation(), points, shieldUsed);
        lastLanding = new ItemView(active.getId(), active.getName(), active.getColumn(), 1);
        feedbackRemaining = correct ? GameTiming.CORRECT_DISPLAY_SECONDS : GameTiming.INCORRECT_DISPLAY_SECONDS;
        if (!correct) mistakes.add(new Mistake(active.getId(), active.getName(), selected.type(), active.getCorrectBinType(), active.getSortingExplanation(), shieldUsed));
        active = null; // Remove ownership before making any transition: this item cannot resolve twice.
        if (correct) { player.correctSort(points); progress++; if(mode==GameMode.INFINITE)scenes.correct(itemCleanupScene); }
        else player.wrongSort(shieldUsed);
        if (player.getHp() == 0) { powerUps.clear(); challenges=null; finalizeInfinite(); state = GameState.GAME_OVER; }
        else if (mode==GameMode.STANDARD && progress == getLevel().target()) {
            pendingCompletion=true;
            firstClear = !profile.isCompleted(getLevel().number());recordCompletion();recordScores();
            challenges.correctLanding(progress,0,itemFallSeconds,true);
            if(challenges.busy())state=GameState.CHALLENGE;else finishLevel();
        }
        else if (!correct) { transitionRemaining = GameTiming.WRONG_TRANSITION_SECONDS; state = GameState.FEEDBACK; }
        else {
            if (player.getCombo() > 0 && player.getCombo() % getRewardInterval() == 0) powerUps.award();
            double nextBase=mode==GameMode.INFINITE?infiniteConfig.fallSeconds(scenes.backgroundsCleared()):getLevel().fallSeconds();
            challenges.correctLanding(progress,mode==GameMode.INFINITE?scenes.backgroundsCleared():0,nextBase,false);
            if(challenges.busy())state=GameState.CHALLENGE;else spawn();
        } // Correct feedback is nonblocking; the front end briefly shows lastResult.
    }
    private void finishLevel(){powerUps.clear();challenges=null;pendingCompletion=false;state=GameState.LEVEL_COMPLETE;}
    public void pause() { if (state == GameState.RUNNING || state == GameState.FEEDBACK || state==GameState.CHALLENGE) { pausedState = state; state = GameState.PAUSED; } }
    public void resume() { if (state == GameState.PAUSED) state = pausedState; }
    public void togglePause() { if (state == GameState.PAUSED) resume(); else pause(); }
    public void retry() {
        if(state!=GameState.GAME_OVER)return;
        if(mode==GameMode.INFINITE){infiniteFinalized=false;scenes=new InfiniteScenes(levels,infiniteConfig,backgroundRandom);beginAttempt(0);}
        else beginAttempt(levelStartScore);
    }
    public void continueLevel() {
        if (state != GameState.LEVEL_COMPLETE) return;
        if (levelIndex == levels.size() - 1) state = GameState.CAMPAIGN_COMPLETE;
        else { levelIndex++; beginAttempt(player.getScore()); }
    }
    public void returnToMenu() {
        finalizeInfinite();
        challenges=null;pendingCompletion=false;
        mode=GameMode.STANDARD;scenes=null;poolKey="";
        campaignEligible = false; firstClear = false;
        powerUps.clear();
        mistakes.clear(); lastLanding = null; feedbackRemaining = 0; transitionRemaining = 0;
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
    public List<TrashBin> getBins() { if(challenges==null)return bins;var order=challenges.snapshot().order();return java.util.stream.IntStream.range(0,4).mapToObj(i->new TrashBin(i,order.get(i))).toList(); }
    public int getHp() { return player.getHp(); }
    public int getScore() { return player.getScore(); }
    public int getCombo() { return player.getCombo(); }
    public int getProgress() { return progress; }
    public Optional<SortResult> getLastResult() { return Optional.ofNullable(lastResult); }
    public Optional<ItemView> getActiveItem() {
        return active == null ? Optional.empty() : Optional.of(new ItemView(
            active.getId(), active.getName(), active.getColumn(), active.getY(), transformed));
    }
}
