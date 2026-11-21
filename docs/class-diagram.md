# Class diagram

This diagram lists every production class. Method lists show the important public operations rather than every getter. `Board` and `Scenery` are private visual helpers inside `GameScreen`.

```mermaid
classDiagram
    class Movable {
        <<interface>>
        +update(double deltaSeconds)
    }
    class Trash {
        <<abstract>>
        -String id
        -String name
        -int column
        -double y
        -double baseFallingSpeed
        +move(int direction)
        +update(double deltaSeconds)
        +hardDrop()
        +continueFallFrom(Trash previous)
        +getCorrectBinType() WasteType
        +getSortingExplanation() String
    }
    Movable <|.. Trash
    Trash <|-- BananaPeel
    Trash <|-- FoodScrap
    Trash <|-- DryLeaf
    Trash <|-- CoffeeGrounds
    Trash <|-- PlasticBottle
    Trash <|-- AluminumCan
    Trash <|-- Newspaper
    Trash <|-- CardboardBox
    Trash <|-- SnackWrapper
    Trash <|-- CeramicCup
    Trash <|-- Battery
    Trash <|-- DiscardedElectronics
    Trash <|-- ContaminatedDressing
    Trash <|-- UsedSyringe
    Trash <|-- ContaminatedGlove
    Trash <|-- Worksheet
    Trash <|-- BrokenCrayons
    Trash <|-- PaperBag
    Trash <|-- FoamBox
    Trash <|-- FishingLine
    Trash <|-- BrokenFlipFlop
    Trash <|-- StreetMask
    Trash <|-- ColdCigaretteButt
    Trash <|-- ContaminatedIvBag
    Trash <|-- ExpiredMedicine
    Trash <|-- MedicineCarton
    Trash <|-- PaperNotebook
    Trash <|-- BrokenPlasticRuler
    Trash <|-- PencilShavings
    Trash <|-- ThermalReceipt
    Trash <|-- Shoebox
    Trash <|-- BrokenPlasticHanger
    Trash <|-- BrokenSandSpade
    Trash <|-- SunscreenBottle
    Trash <|-- CoconutHusk
    Trash <|-- PaperFlyer
    Trash <|-- BrokenUmbrella
    Trash <|-- DiscardedVape
    class WasteType {
        <<enumeration>>
        BIODEGRADABLE
        RECYCLABLE
        RESIDUAL
        HAZARDOUS
        +getLabel() String
    }
    class TrashBin {
        <<record>>
        +column() int
        +type() WasteType
        +accepts(Trash item) boolean
    }
    TrashBin --> WasteType
    TrashBin ..> Trash
    class Player {
        -int hp
        -int score
        -int combo
        +correctSort(int points)
        +wrongSort(boolean protectedByShield)
        +resetForLevel(int startScore)
    }
    class LearningFact {
        <<record>>
        +topic() String
        +message() String
    }
    class LevelConfig {
        <<record>>
        +number() int
        +setting() String
        +themeId() String
        +target() int
        +fallSeconds() double
        +powerUpComboInterval() int
        +itemIds() List
        +facts() List
    }
    LevelConfig "1" *-- "3..*" LearningFact
    class SortResult {
        <<record>>
        +correct() boolean
        +selectedCategory() WasteType
        +correctCategory() WasteType
        +explanation() String
        +awardedPoints() int
        +damagePrevented() boolean
    }
    SortResult --> WasteType
    class ItemView {
        <<record>>
        +transformed() boolean
        +id() String
        +name() String
        +column() int
        +y() double
    }
    class GameState {
        <<enumeration>>
        READY
        HELP
        LEVEL_SELECTION
        HIGH_SCORES
        CLEANUP_REVIEW
        CLEANUP_PREVIEW
        RUNNING
        CHALLENGE
        PAUSED
        FEEDBACK
        LEVEL_COMPLETE
        REVIEW_MISTAKES
        GAME_OVER
        CAMPAIGN_COMPLETE
    }
    class TrashCatalog {
        +ids() Set
        +create(String id, int column, double fallSeconds) Trash
    }
    TrashCatalog ..> Trash : creates subclasses
    class StandardLevels {
        +all() List
        +hospitalSafetyNotice() String
    }
    StandardLevels ..> LevelConfig
    class GameEngine {
        -int levelIndex
        -int progress
        -int levelStartScore
        +startCampaign()
        +startLevel(int number) boolean
        +showLevelSelection()
        +showHelp()
        +getChallengeSnapshot() Optional~ChallengeSnapshot~
        +configureChallengeRandoms(Random mutation, Random shuffle, Random order, Random replacement)
        +markTutorialSeen(ChallengeType type) boolean
        +getProfile() ProgressProfile
        +resetProgress() boolean
        +clearHighScores() boolean
        +getActiveEffects() List~ActiveEffect~
        +getRewardNotice() Optional~RewardNotice~
        +getNextPowerUpCombo() long
        +takeProgressWarning() Optional~String~
        +moveLeft()
        +moveRight()
        +update(double deltaSeconds)
        +hardDrop()
        +reviewMistakes()
        +closeReview()
        +getMistakes() List~Mistake~
        +canSelectLevel(int number) boolean
        +returnToLevelSelection()
        +pause()
        +resume()
        +togglePause()
        +retry()
        +continueLevel()
        +returnToMenu()
        +getActiveItem() Optional~ItemView~
    }
    GameEngine "1" *-- "1" Player
    GameEngine "1" *-- "0..1" Trash : active
    GameEngine "1" *-- "4" TrashBin
    GameEngine "1" --> "1..*" LevelConfig
    GameEngine --> GameState
    GameEngine --> SortResult
    GameEngine --> TrashCatalog
    GameEngine ..> ItemView
    GameEngine ..> StandardLevels
    class ProgressProfile {
        <<record>>
        +mutationTutorialSeen() boolean
        +shuffleTutorialSeen() boolean
        +seeTutorial(ChallengeType type) ProgressProfile
        +completed() Set
        +completedLevels() int
        +isAvailable(int level) boolean
        +isCompleted(int level) boolean
        +complete(int level) ProgressProfile
    }
    class ProgressRepository {
        +ProgressRepository(Path file)
        +defaultPath() Path
        +load() ProgressProfile
        +save(ProgressProfile profile)
    }
    GameEngine --> ProgressProfile : owns immutable snapshot
    GameEngine --> ProgressRepository : loads once and saves new clears
    ProgressRepository ..> ProgressProfile
    class LaunchConfig {
        <<record>>
        +developerMode() boolean
        +progressFile() Path
    }
    class Mistake {
        <<record>>
        +itemId() String
        +shieldProtected() boolean
        +itemName() String
        +selectedCategory() WasteType
        +correctCategory() WasteType
        +explanation() String
    }
    class PowerUpType {
        <<enumeration>>
        SLOW_MOTION
        SHIELD
        DOUBLE_POINTS
    }
    class ActiveEffect {
        <<record>>
        +type() PowerUpType
        +remainingSeconds() double
    }
    class RewardNotice {
        <<record>>
        +type() PowerUpType
        +sequence() long
    }
    class PowerUps {
        ~award()
        ~elapse(double seconds)
        ~consumeShield() boolean
        ~clear()
        ~snapshots() List~ActiveEffect~
    }
    GameEngine *-- PowerUps
    PowerUps --> PowerUpType
    PowerUps ..> ActiveEffect
    PowerUps ..> RewardNotice
    GameScreen ..> ActiveEffect
    ConsoleRunner ..> RewardNotice
    class GameTiming
    class GameplayOverlay
    GameEngine --> LaunchConfig
    GameEngine --> GameTiming
    GameEngine --> Mistake
    GameScreen --> GameplayOverlay
    class ConsoleRunner {
        +main(String[] args)
    }
    ConsoleRunner --> GameEngine
    class Launcher {
        +main(String[] args)
    }
    class TrashFallApp {
        +start(Stage stage)
        +stop()
        +main(String[] args)
    }
    class GameController {
        +start()
        +stop()
    }
    class FreshKeys {
        ~press(KeyCode key) boolean
        ~release(KeyCode key)
        ~screenChanged()
    }
    class ItemGuideView
    MenuViews --> ItemGuideView
    ItemGuideView --> TrashCatalog
    class MenuViews {
        ~hospitalSafetyGuide() VBox
        ~selection() Node
        ~help() Node
        ~scores() Node
        ~learning() Node
    }
    GameScreen --> MenuViews : local presentation
    class SettingsPanel {
        ~focusDefault()
        ~cancelOrClose()
    }
    GameScreen --> SettingsPanel : home-only modal
    SettingsPanel --> GameEngine : confirmed reset commands
    MenuViews --> GameEngine : reads and commands
    MenuViews --> AssetManager
    class GameScreen {
        +render()
        +setActionHandler(Consumer actions)
        +closeMenuModal() boolean
    }
    class Board {
        -draw()
    }
    class AssetManager {
        +image(String resource) Optional~Image~
        +itemTile(String id, String name) Label
    }
    Launcher ..> TrashFallApp
    TrashFallApp --> GameController
    TrashFallApp --> GameScreen
    TrashFallApp --> GameEngine
    TrashFallApp --> AssetManager
    GameController --> GameEngine
    GameController --> GameScreen
    GameController *-- FreshKeys
    GameScreen --> GameEngine
    GameScreen --> AssetManager
    GameScreen *-- Board
    class FallingItemView {
        ~show(ItemView item, double width, double playableHeight)
    }
    Board *-- FallingItemView
    FallingItemView --> AssetManager
    FallingItemView ..> ItemView
    class Scenery
    class GameplayHud {
        ~update(GameEngine game)
    }
    GameScreen *-- Scenery
    GameScreen *-- GameplayHud
    GameplayHud --> AssetManager
    GameplayHud --> GameEngine : reads snapshots
    Scenery --> SceneScenery
    class HighScoreEntry {
        <<record>>
        +board() String
        +score() int
        +recordedAt() Instant
    }
    class HighScoreRepository {
        +load() List~HighScoreEntry~
        +save(List entries)
        +rank(List entries) List~HighScoreEntry~
    }
    class CleanupProgress {
        +stage(int progress, int target) int
    }
    class SceneScenery
    class CleanupPresentation
    GameEngine --> HighScoreRepository
    GameEngine ..> HighScoreEntry
    GameEngine --> CleanupProgress
    HighScoreRepository ..> HighScoreEntry
    GameScreen --> CleanupPresentation
    GameScreen --> SceneScenery
    CleanupPresentation --> SceneScenery
    class GameMode {
        <<enumeration>>
        STANDARD
        INFINITE
    }
    class CleanupPhase {
        <<enumeration>>
        CLEANING
        CLEAN_HOLD
        TRANSITION
    }
    class InfiniteConfig {
        <<record>>
        +standard() InfiniteConfig
        +tier(int backgroundsCleared) int
        +fallSeconds(int backgroundsCleared) double
    }
    class ChallengeType {
        <<enumeration>>
        MUTATION
        SHUFFLE
    }
    class ChallengeSnapshot {
        <<record>>
        +remaining() Map
        +animation() Optional
        +order() List
    }
    class ChallengeScheduler {
        +correctLanding(int totalCorrect, int backgroundsCleared, double baseFallSeconds, boolean terminal)
        +advance(double seconds)
        +snapshot() ChallengeSnapshot
        +busy() boolean
    }
    GameEngine *-- ChallengeScheduler
    GameEngine ..> ChallengeSnapshot
    GameScreen ..> ChallengeSnapshot
    ChallengeScheduler --> ChallengeType
    ChallengeScheduler ..> ChallengeSnapshot
    class InfiniteSnapshot {
        <<record>>
        +backgroundsCleared() int
        +sceneOrdinal() int
        +cleanupTarget() int
        +phase() CleanupPhase
    }
    class InfiniteScenes {
        +correct(int spawnedScene)
        +update(double seconds)
        +snapshot(int totalCorrect, double itemFallSeconds) InfiniteSnapshot
    }
    GameEngine --> GameMode
    GameEngine *-- InfiniteScenes
    GameEngine --> InfiniteConfig
    InfiniteScenes --> InfiniteConfig
    InfiniteScenes --> CleanupPhase
    InfiniteScenes ..> InfiniteSnapshot
    InfiniteSnapshot --> LevelConfig
    GameScreen ..> InfiniteSnapshot
    ConsoleRunner ..> InfiniteSnapshot
    class FeedbackPresentation {
        +observe(int attemptId, GameState state, SortResult result, RewardNotice notice)
        +advance(double seconds, boolean running)
        +clear()
    }
    class RewardToast {
        +refresh(FeedbackPresentation clock)
    }
    GameScreen *-- FeedbackPresentation
    GameScreen *-- RewardToast
    FeedbackPresentation ..> SortResult
    FeedbackPresentation ..> RewardNotice
    RewardToast --> AssetManager
    class EffectPresentation {
        +observe(int attemptId, GameState state, List effects, SortResult result, ItemView landed)
        +advance(double delta, boolean running)
        +clear()
    }
    class PlayfieldEffects {
        +draw(double width, double height, Bounds object, Bounds name)
    }
    GameScreen *-- EffectPresentation
    GameScreen *-- PlayfieldEffects
    PlayfieldEffects --> EffectPresentation
    PlayfieldEffects --> AssetManager
    PlayfieldEffects ..> FallingItemView : rendered bounds
    EffectPresentation ..> ActiveEffect
    EffectPresentation ..> SortResult
    class RaisedEffectTitle {
        +show(double width, boolean slow, boolean gold, Bounds obstacles) Bounds
    }
    class SnowField {
        +position(double width, double height, double seconds)
        +count() int
    }
    class PixelFrame {
        +fill(GraphicsContext g, double x, double y, double w, double h, Color color)
        +ring(GraphicsContext g, double x, double y, double w, double h, double thickness, Color color)
    }
    PlayfieldEffects *-- RaisedEffectTitle
    PlayfieldEffects *-- SnowField
    PlayfieldEffects ..> PixelFrame
    RaisedEffectTitle ..> PixelFrame
    class ItemLessons {
        +forId(String id) Lesson
        +ids() Set
    }
    class Lesson {
        <<record>>
        +why() String
        +hazardSafetyTip() Optional
    }
    class TeachingViews
    ItemLessons ..> Lesson
    Trash ..> ItemLessons : concrete explanations
    ItemGuideView ..> ItemLessons
    TeachingViews ..> ItemLessons
    GameScreen ..> TeachingViews
    MenuViews ..> TeachingViews
    class StoryCatalog
    class StoryProgress {
        <<record>>
        +introOffered() boolean
        +pendingEnding() boolean
        +encountered() Set
    }
    class StoryDirector
    class StorySession
    class StoryView
    class StoryRecap
    class ShowmanFrames
    class ShowmanCameo
    class Corruption
    class AudioService {
        <<interface>>
        +play(String id)
        +stopAll()
        +configure(AudioPreferences value)
        +close()
    }
    class DesktopAudioService
    class SoundEvents
    class AudioPreferences {
        <<record>>
    }
    class AudioPreferencesRepository
    class AudioSettings
    ProgressProfile *-- StoryProgress
    StoryDirector --> GameEngine
    StoryDirector --> StoryCatalog
    StoryDirector ..> StorySession
    StoryView --> StorySession
    StoryView --> ShowmanFrames
    StoryRecap --> StoryCatalog
    GameScreen *-- StoryDirector
    GameScreen ..> StoryView
    GameScreen ..> StoryRecap
    GameScreen *-- SoundEvents
    SoundEvents --> AudioService
    DesktopAudioService ..|> AudioService
    DesktopAudioService --> AudioPreferences
    AudioSettings --> AudioService
    AudioSettings --> AudioPreferencesRepository
    AudioPreferencesRepository ..> AudioPreferences
    ShowmanCameo --> ShowmanFrames
    SceneScenery ..> Corruption
    class StoryFinale {
        +at(double seconds) Snapshot
    }
    StorySession ..> StoryFinale
    StoryView ..> StoryFinale
    class SlimeLayout
    class PixelReveal
    class BackNavigation
    Corruption --> SlimeLayout
    Corruption --> PixelReveal
    SceneScenery --> Corruption
    GameScreen --> BackNavigation
    MenuViews --> BackNavigation
    StoryRecap --> BackNavigation
```
