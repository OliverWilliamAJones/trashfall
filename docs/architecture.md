# Architecture

The same `GameEngine` serves the console and JavaFX. Front ends translate user actions into commands and display read-only results. They never decide whether a sort is correct or how points are awarded.

## Model

| Type | Responsibility |
|---|---|
| WasteType | Four category values and readable labels |
| Movable | Graphics-free `update(deltaSeconds)` contract |
| Trash | Abstract item identity, validated column, normalized y and base speed |
| 38 item subclasses | Specific name, category and short sorting explanation |
| TrashBin | Fixed column/type; `accepts(Trash)` asks the item's category |
| Player | Private HP, score, combo; controlled correct/wrong/reset operations |
| LevelConfig | Immutable level number, theme, target, fall time, item IDs and facts |
| LearningFact | Immutable topic and message |
| SortResult | Immutable outcome, selected/correct categories, explanation, actual points and Shield damage prevention |
| ItemView | Immutable item snapshot without movement methods or a revealed answer |
| GameState | READY, HELP, LEVEL_SELECTION, HIGH_SCORES, CLEANUP_REVIEW, CLEANUP_PREVIEW, RUNNING, PAUSED, FEEDBACK, LEVEL_COMPLETE, REVIEW_MISTAKES, GAME_OVER, CAMPAIGN_COMPLETE |

Neither model nor engine imports JavaFX, Swing or AWT. Java records provide immutable values; collection inputs are defensively copied.

## Engine and ownership

`GameEngine` exclusively owns its mutable `Player`, PowerUps helper, active `Trash`, current level index, score checkpoint and shuffled item bag. It exposes statistics as numbers and its item as an `ItemView`, so a view cannot silently modify HP, movement or sorting answers. `TrashCatalog` registers constructor references and creates fresh objects. `StandardLevels` holds the five data configurations.

On landing, the engine calls `TrashBin.accepts(active)` and the overridden category/explanation methods. It builds one result, clears the active reference, updates statistics and chooses a transition. Large elapsed steps resolve only the current item; unused time is not applied to the next one. Wrong choices are ordinary results, not exceptions.

## Four pillars to demonstrate

**Encapsulation:** Try to assign negative HP through the screen: there is no setter or exposed Player. `wrongSort()` clamps health, and `resetForLevel()` rejects negative scores. Columns can only move one step within 0..3.

**Inheritance:** `BananaPeel` and `Battery` extend `Trash`. Both reuse movement, identity and speed without copying those fields into each class.

**Polymorphism:** The engine's `active` variable has type `Trash`. Calling `getCorrectBinType()` dispatches to the actual item's override. The engine has no `instanceof` chain to recognize bananas or batteries.

**Abstraction:** `Movable` declares elapsed-time movement; abstract `Trash` declares the sorting operations every item must supply. Callers use these contracts without graphics or knowledge of a particular item subclass.

## Adapters

`ConsoleRunner` reads commands and prints state. `tick` supplies simulated seconds rather than waiting in real time.

`TrashFallApp` assembles the GUI. `GameController` translates keyboard events and animation pulses. It resets timing on transitions/focus changes and discards frames longer than 0.25 seconds instead of catching up after a stall. `FreshKeys` rejects repeated presses until release, retaining a release barrier across focus/screen changes. A key released outside the window may need one press/release to clear that barrier when returning.

`GameScreen` builds menus, feedback, cards and the centered gameplay assembly. Its inner `Board` translates normalized coordinates to pixels; a separate inner `Scenery` pane renders background/litter transitions behind it. `GameplayHud` reads immutable engine data into fixed right-panel fields and effect rows. These nodes are retained across pause and scenery changes. See [side HUD layout](side-hud-layout.md). `AssetManager` caches optional classpath images, including missing results, and supplies labeled neutral fallbacks. `Launcher` is the plain main class used by the packaged executable.

## State transitions

```mermaid
stateDiagram-v2
    [*] --> READY
    READY --> LEVEL_SELECTION: Start Game
    READY --> HELP: How to Play
    HELP --> READY: Back
    LEVEL_SELECTION --> READY: Back
    LEVEL_SELECTION --> RUNNING: choose available level
    RUNNING --> RUNNING: correct below target / spawn
    RUNNING --> FEEDBACK: wrong with HP remaining
    FEEDBACK --> RUNNING: 0.5 simulated seconds
    RUNNING --> PAUSED: Escape or lost focus
    PAUSED --> RUNNING: resume from falling
    PAUSED --> FEEDBACK: resume from transition
    RUNNING --> GAME_OVER: wrong leaves zero HP
    GAME_OVER --> RUNNING: retry / restore checkpoint
    GAME_OVER --> REVIEW_MISTAKES: Review
    LEVEL_COMPLETE --> REVIEW_MISTAKES: Review
    REVIEW_MISTAKES --> GAME_OVER: Back after failure
    REVIEW_MISTAKES --> LEVEL_COMPLETE: Back after clear
    RUNNING --> LEVEL_COMPLETE: correct target reached
    LEVEL_COMPLETE --> RUNNING: Continue / next level
    LEVEL_COMPLETE --> CAMPAIGN_COMPLETE: Continue after level 5 cards
    CAMPAIGN_COMPLETE --> READY: menu
```

Return-to-menu also works from pause, wrong feedback, game over and learning cards. Commands in inappropriate states are harmless no-ops. Invalid programmer inputs, such as NaN time or an unknown item ID, are rejected with standard `IllegalArgumentException`.

## Progress ownership

GameEngine owns an immutable ProgressProfile snapshot and controls locked-level access. A clear updates the profile inside resolveLanding, before exposing LEVEL_COMPLETE. Only a changed completion count triggers one save; rendering never performs file I/O. Runs started through startLevel reset statistics; continueLevel retains the score checkpoint behavior.

ProgressRepository lives in the storage package and uses java.nio.file and Properties. Application assembly injects the normal repository for both GUI and console. Constructors without a repository deliberately keep tests in memory. Repository tests inject temporary paths. No Player or Trash mutability is exposed, and storage has no graphics dependency.

## Gameplay-flow types

LaunchConfig selects normal/developer access and derives distinct save paths. ProgressProfile now stores immutable actual clear IDs; its count accessor returns the contiguous prefix for backward compatibility. ProgressRepository reads version 1 counts and version 2 sparse clears. GameEngine canSelectLevel owns access policy.

GameTiming centralizes the transition and feedback durations. GameEngine owns their countdowns, the prior pause state, landing snapshot, attempt ID and immutable Mistake snapshots. GameplayOverlay is a small JavaFX-only modal panel. GameScreen retains a single gameplay view across RUNNING, FEEDBACK, PAUSED and GAME_OVER. Review is a separate view and returns to the stored result state.

## Automatic effect ownership

PowerUpType defines three effects and their durations. ActiveEffect and RewardNotice are validated immutable snapshots. Package-private PowerUps owns an EnumMap of remaining durations, a separate Random and one short-lived notice. Its award method excludes active types; no available candidate means no random draw. Shield consumption removes the effect and any obsolete Ready announcement.

GameEngine calculates points once, builds SortResult with that same amount, and passes it to Player.correctSort(points). Player.wrongSort(protectedByShield) always resets combo and conditionally subtracts HP. Views only display the resulting data. Milestones derive from combo/LevelConfig.powerUpComboInterval and are checked only inside correct landing resolution, after scoring and before the next spawn. There is no separate milestone counter.

For running updates, the engine calculates the actual time to landing and integrates slowed and normal portions around Slow Motion expiry. It advances effect clocks using unscaled elapsed time before resolving the landing, so exact Double Points expiry is inactive. Time after landing is discarded. FEEDBACK updates do not advance PowerUps. Lifecycle transitions clear all effect state; pause preserves it. No graphics imports, storage changes or ScoreManager were needed.

The four-argument GameEngine constructor accepts separate trash and reward Random instances for reproducible tests. The three-argument seeded constructor uses a fixed independent reward seed; normal application launches use three fresh random streams. Adding rewards therefore does not consume the trash stream. See [build and testing](build-and-testing.md) for test outputs and isolated launch examples.


## Scores and scenery

GameEngine owns the independent attempt score, immutable six-board high-score lists and first-clear status. Continue and Retry reset the current score to zero without changing recorded bests. It records the successful level score and completion at the legitimate target event. HighScoreRepository handles bounded versioned file storage and safe replacement. LaunchConfig chooses isolated normal/developer files. Plain seeded engines keep scores in memory unless storage is explicitly configured.

CleanupProgress converts correct progress into a quarter stage; it owns no independent progress counter. SceneScenery renders shared base scenery and removable litter. CleanupPresentation handles the framed wipe, dissolve, modest pixel motion and review using a view-only clock. GameController advances visual time only while focused. GameScreen keeps an attempt ID guard so navigation cannot replay automatic celebrations. Console completion has no visual delay. See [detailed policy](scores-and-cleanup.md).


## Infinite mode

GameMode separates STANDARD from INFINITE; it is independent of the current visual setting. InfiniteConfig holds generic IDs and a correct-sort velocity curve derived from ordered quotas and explicit Infinite-only fall durations. InfiniteScenes owns a five-setting bag, scene ordinal, scene cleanup and CLEANING / CLEAN_HOLD / TRANSITION timing. Its targets come from ordered standard-level data by ordinal. InfiniteSnapshot is an immutable view containing setting/timing/cleanup/speed data. GameEngine retains one sorting path, one Player, one PowerUps instance and one active Trash. It tracks spawn-time cleanup eligibility and finalizes an Infinite score once on death or explicit exit. Storage retains five level boards and Infinite in version 1; legacy campaign rows are validated and ignored on load. See [Infinite rules](infinite-mode.md).

`SceneScenery` draws the approved clean PNG for each setting plus its own normalized litter placement map from `assets/backgrounds/litter.properties`. Gameplay, cleanup review, first-clear reveal and Infinite share this renderer. Aspect-preserving cover transforms apply to both the image and its litter; review uses the complete 16:9 frame. Art, short display names, fonts and dimensions remain entirely in the JavaFX layer; full model names and educational conditions are preserved.

`FallingItemView` presents an immutable ItemView inside the board. It owns only a cached sprite and one name label; it clamps label placement to the falling area without changing columns, y, landing, input or scoring. `GameplayHud` switches between compact and normal presentation on window resize; it reads the same loaded snapshots.

`MenuViews` owns local help tabs, scoreboard filters and responsive card/learning composition. These are JavaFX presentation state, not engine modes. `GameScreen` still owns engine-screen routing; Before/After selection uses one ToggleGroup and never records scores or advances play.


`FeedbackPresentation` is disposable JavaFX-layer state, with simulated running time, immutable sort-result identity and attempt-scoped reward sequences. It owns no gameplay rules. `RewardToast` draws the current acquisition from that clock; it has no timer or award callback. The existing focus-aware controller supplies time. See [gameplay/help polish](gameplay-help-polish.md) for timing, queue and preservation evidence.


`EffectPresentation` reads immutable active-effect and sort-result snapshots. It owns only visual time and a short Shield-block transient. `PlayfieldEffects` draws cached PNGs and live labels on a mouse-transparent layer behind `FallingItemView`. The layer clips itself at the actual bin row; it never clips or moves the existing item/name. FallingItemView exposes only read-only rendered bounds for this purpose. Existing controller focus timing drives the visuals. See [power-up visuals](powerup-visuals.md).


The [power-up refinement](powerup-refinement.md) splits the raised title from the clipped falling layer. RaisedEffectTitle uses the existing permanent top gutter and checks sprite/name/Shield bounds. SnowField supplies a bounded stratified field from the existing active clock without consuming engine randomness. PixelFrame draws crisp shared frame details. These helpers do not own gameplay or introduce a second loop.

## Home settings and area items

`SettingsPanel` is a JavaFX-only confirmation component. `GameScreen` disables the underlying home menu while it is open; `GameController` routes Escape to cancel/close before considering pause. The engine remains READY. Only the engine's home-only `resetProgress()` and `clearHighScores()` commands change records: each saves through the existing active repository before publishing a replacement immutable snapshot. On an I/O failure it reports failure and attempts to reconcile from that repository. It never deletes folders or switches profiles.

The ten area-specific subclasses reuse Trash movement and override the same category/explanation contract as existing items. StandardLevels changes pool membership and adds necessary facts; selection, landing, timing and score algorithms remain unchanged. `MenuViews` requests level entry through GameScreen so a first-entry safety explanation can appear before Hospital or Infinite starts, without adding a gameplay state or spawning early. See [area items and Settings](area-items-and-settings.md).


The [V3 litter/copy revision](litter-and-copy-polish.md) keeps SceneScenery as the single renderer for play/review/celebration/Infinite. Its authored data changes IDs/coordinates/order and its canvas-size calculation follows source-image scaling. It owns no random source or clock. MenuViews formats the shared safety guidance as bullets; the console prints the same lines. Configuration/item edits change explanatory strings only, independently audited against the starting source.


### Challenges

ChallengeScheduler is a pure graphics-free helper with injected per-type and queue-order randomness. It exposes immutable remaining-count/order/animation snapshots and owns correct-event opportunities and transition queues. GameEngine owns and advances it in the explicit CHALLENGE state, resolving its queue before spawn or completion. JavaFX reads its immutable snapshots. Infinite speed already reads the new completed-background counter, which increments at the cleanup target before hold/transition.

ProgressProfile also owns two optional tutorial-seen flags. ProgressRepository reads absent flags as false without changing version1/version2 completion semantics. GameEngine controls explicit acknowledgement and warns nonfatally on save failure. First-use UI gates cover level selection and campaign advancement; on-demand buttons do not acknowledge. Review uses captured stable item IDs and Shield status and does not reconstruct identity from a label.


The challenge integration adds validated Trash.continueFallFrom for a fresh replacement with identical lane/base speed, retaining exact normalized position. A monotonic engine item token is unchanged by replacement. GameEngine.getBins now returns immutable physical-lane mappings. GameController consumes inputs in CHALLENGE, and the existing frame loop advances only its animation path there. Presentation clocks preserve acquisition/effect identity while frozen. Native bin groups are category identities translated through staged paths, keeping sprites and labels together; mapping commits only in the engine.

### Educational presentation

ItemLessons loads immutable why/safety metadata from UTF-8 resources by stable ID. Concrete Trash subclasses still override category and explanation contracts; explanations delegate to this source. Guide and Review use the same lesson. Review retains the real landing identity/categories and Shield flag; no name matching or synthetic history is used. TeachingViews shares bullet layouts between Help and mechanic modals and lays out review portraits/comparisons. ItemView now includes the engine-owned transformed flag; FallingItemView draws warning corners only for active, untransformed items above the unchanged .40 crossing.

## Story and audio (1.2.0)

StoryCatalog/StoryProgress are immutable graphics-free data. StoryDirector coordinates pre-start gates and discovery persistence through GameEngine; StorySession advances typewriter/defeat presentation with simulated focused time. StoryView and StoryRecap render that shared content. ShowmanFrames maps scheduler fractions to authored cells; ShowmanCameo only finds available drawing space. SceneScenery renders original backgrounds and ordinary litter without changing gameplay rules.

AudioService separates sound from rules. SoundEvents compares typed snapshots; DesktopAudioService caches PCM and bounds asynchronous output. AudioPreferencesRepository atomically stores independent settings; AudioSettings owns only the controls/debounce. Engine/model import no audio or graphics APIs. See [implementation and save migration](story-and-audio.md).

## Story presentation polish (1.2.1)

StorySession now owns bounded Previous navigation and a StoryFinale snapshot for the4.6s phases. StoryView routes click/reveal and renders an isolated pixel wipe/stepped portrait, without a separate gameplay clock. GameScreen places a mouse-transparent CameoLayer beside the board and reserves the same actor space in every gameplay state. ShowmanCameo converts board bounds into full-cell overlay placement; only Mutation is mirrored. SettingsPanel fixes header/footer around a scrolling middle. See [timings, breakpoints and verification](story-ui-polish.md).

## Original scenery and shared Back (1.2.3)

SceneScenery draws the original background directly, followed by ordinary litter using existing cleanup progress. No environmental grading, goo, masks or derived-image caches remain. Every gameplay/story/preview view shares this renderer. BackNavigation fires the actual Back button callback. StoryRecap owns responsive cards, scroll and focus; StorySession accepts distinct activations without a time cooldown. FreshKeys owns physical repeat suppression. See [removal and verification](remove-corruption.md).

## 1.2.4 mutation and bin cues

GameEngine caches one sorted complete catalog-ID pool for Infinite mutation; one nextInt(pool.size()) chooses uniformly, including identity. Standard mutation still excludes identity within the level pool. The transformed snapshot remains authoritative for art, sorting and review. Shuffle no longer writes inline bin border styles: existing CSS selection/answer cues and the challenge HUD countdown remain; effect membership still comes from PowerUps snapshots. See [balance and verification](final-balance.md).

## Correct-sort presentation — 1.2.6

CorrectSortEffects is one mouse-transparent, unmanaged JavaFX Canvas. Its nested Clock stores at most four immutable burst records and compares SortResult references, independent of gameplay/sound/random streams. GameScreen supplies rendered category-to-bin-mouth anchors and protects item/name bounds. A separate sprite Scale composes with parent Shuffle motion without moving labels. The existing controller clock advances effects; stop/detach/navigation clears visuals. CleanupPresentation uses two bounded final-board snapshots for the 160ms terminal settle while the short confetti tail stays live. Engine/model/storage and proposal/class diagrams are unchanged. See [timing and verification](correct-sort-confetti.md).
