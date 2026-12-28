package net.riezebos.bruus.tbd.game.level;

import net.riezebos.bruus.tbd.DevTestSettings;
import net.riezebos.bruus.tbd.game.UI.GameBoardCreator;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.Enemy;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.EnemyCreator;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.EnemyManager;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.bosses.finalboss.FinalBoss;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enums.EnemyCategory;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enums.EnemyEnums;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enums.EnemyTribes;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.boons.BoonManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.boons.boonimplementations.BoonActivationEnums;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gamestate.GameMode;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.gamestate.GameStatusEnums;
import net.riezebos.bruus.tbd.game.gamestate.ShopManager;
import net.riezebos.bruus.tbd.game.gamestate.save.SaveFile;
import net.riezebos.bruus.tbd.game.level.directors.DirectorManager;
import net.riezebos.bruus.tbd.game.level.enums.LevelDifficulty;
import net.riezebos.bruus.tbd.game.level.enums.LevelTypes;
import net.riezebos.bruus.tbd.game.level.enums.MiniBossConfig;
import net.riezebos.bruus.tbd.game.movement.Direction;
import net.riezebos.bruus.tbd.game.movement.Point;
import net.riezebos.bruus.tbd.game.util.performancelogger.PerformanceLogger;
import net.riezebos.bruus.tbd.game.util.performancelogger.PerformanceLoggerManager;
import net.riezebos.bruus.tbd.visualsandaudio.data.audio.AudioManager;
import net.riezebos.bruus.tbd.visualsandaudio.data.audio.enums.MusicTrack;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class LevelManager {

    private static LevelManager instance = new LevelManager();
    private AudioManager audioManager = AudioManager.getInstance();
    private EnemyManager enemyManager = EnemyManager.getInstance();
    private SpawningCoordinator spawningCoordinator = SpawningCoordinator.getInstance();
    private GameState gameState = GameState.getInstance();


    private LevelDifficulty currentLevelDifficulty;
    private MiniBossConfig currentMiniBossConfig;
    private LevelDifficulty lastSelectedDifficulty = null;
    private MiniBossConfig lastSelectedMiniBossConfig = null;

    private int currentLevelDifficultyScore;
    private LevelTypes levelType;
    private EnemyTribes currentEnemyTribe;
    private EnemyTribes lastRegularLevelEnemyTribe; // Kept through boss levels, so a boss knows which tribe the player just fought
    private int stagesBeforeBoss = 3;
    private PerformanceLogger performanceLogger = null;
    private EnemyEnums selectedBoss = null;
    private boolean levelPlanned = false;
    private List<EnemyEnums> plannedMiniBosses = new ArrayList<>();
    private final Random random = new Random();

    private LevelManager() {
        this.performanceLogger = new PerformanceLogger("Level Manager");
        resetManager();
    }

    public static LevelManager getInstance() {
        return instance;
    }

    public void resetManager() {
        levelType = LevelTypes.Regular;
        currentLevelDifficulty = LevelDifficulty.Easy;
        currentMiniBossConfig = MiniBossConfig.Easy;
        currentEnemyTribe = EnemyTribes.Pirates;
        lastRegularLevelEnemyTribe = EnemyTribes.Pirates;
        performanceLogger.reset();
        loopBreaker = 0;
        clearPlan();
    }


    public void updateGameTick() {
        // Check if the song has ended, then create the moving out portal
        if (gameState.getGameState() == GameStatusEnums.Playing) {
            PerformanceLoggerManager.timeAndLog(performanceLogger, "Handle End Of Song Behaviour", this::handleEndOfSongBehaviour);
        }

        //NextLevelPortal spawns in friendlymanager, now we wait for the player to enter the portal to set it to Level_Completed to show the score card
        if (gameState.getGameState() == GameStatusEnums.Level_Completed) {
            PerformanceLoggerManager.timeAndLog(performanceLogger, "Finish Level", this::finishLevel);
            //Now the GameBoard handles the following transition into "going to shop" or "back to main menu"
        }
    }

    private void handleEndOfSongBehaviour() {
        if (levelType == LevelTypes.Regular || levelType == LevelTypes.Special) {
            if (audioManager.isBackgroundMusicInitializing()) {
                //We are still initializing the audio it seems
                return;
            }
            if (audioManager.isLevelMusicFinished()) {
                gameState.setGameState(GameStatusEnums.Level_Finished);
                DirectorManager.getInstance().setEnabled(false);
                enemyManager.removeOutOfBoundsEnemies();
                enemyManager.startBurningEnemies();
                audioManager.tryToDisposeBackgroundMusic();
                AudioManager.getInstance().getAlarakBarker().playLevelFinishedBark();
            }
        } else if (levelType == LevelTypes.Boss) {
            boolean bossAlive = EnemyManager.getInstance().isBossAlive();

            if (bossAlive) {
                audioManager.isLevelMusicFinished(); //todo VERY sloppy way of restarting music through the isFinished() method but it works for now
            }
            // For boss levels, music is set to loop=true at start, so no need to check if finished
            // Only end the level when boss is defeated
            if (!bossAlive) {
                AudioManager.getInstance().getAlarakBarker().playBossRandomDeathBark();
                gameState.setGameState(GameStatusEnums.Level_Finished);
                DirectorManager.getInstance().setEnabled(false);

                enemyManager.deleteAllEnemies();
            }
        }
    }

    public void finishLevel() {
        ShopManager shopManager = ShopManager.getInstance();
        shopManager.setLastLevelDifficulty(this.currentLevelDifficulty);
        shopManager.setLastMiniBossConfig(this.currentMiniBossConfig);
        shopManager.setLastLevelDifficultyScore(this.currentLevelDifficultyScore);
        shopManager.setRowsUnlockedByDifficulty(this.currentLevelDifficultyScore);

        for (SpaceShip spaceShip : PlayerManager.getInstance().getAllSpaceShips()) {
            spaceShip.setImmune(true);
        }
    }


    public void startLevel() {
        BoonManager.getInstance().activateBoons(BoonActivationEnums.Start_of_Level);
        GameState.getInstance().setLevelStartTime(GameState.getInstance().getGameSeconds());

        planNextLevel();

        if (this.levelType.equals(LevelTypes.Boss)) {
            if (!selectedBoss.equals(EnemyEnums.FinalBoss)) {
                AudioManager.getInstance().getAlarakBarker().playBossSpawnBark();
            }
        } else {
            AudioManager.getInstance().getAlarakBarker().playLevelStartBark();
        }

        GameBoardCreator.getInstance().createDifficultyWings(this.levelType.equals(LevelTypes.Boss), getDifficultyScore());
        GameBoardCreator.getInstance().createProgressBar();
        GameBoardCreator.getInstance().createMineralIcon();

        for (SpaceShip spaceShip : PlayerManager.getInstance().getAllSpaceShips()) {
            spaceShip.allowMovementBeyondBoundaries = DevTestSettings.enablePlayerMovingPastBoundaries;
        }

        if (!DevTestSettings.blockDirectors) {
            activateDirectors(this.levelType);
        }

        if (!DevTestSettings.blockMusic) {
            activateMusic(this.levelType);
        }
        gameState.setGameState(GameStatusEnums.Playing);

        if (DevTestSettings.spawnTargetDummy) {
            EnemyEnums enemyType = EnemyEnums.CircularMiniBoss;
            Enemy dummy = EnemyCreator.createEnemy(enemyType, 1000, 500, Direction.LEFT, enemyType.getDefaultScale()
                    , enemyType.getMovementSpeed());
//            dummy.setXCoordinate(600);
            dummy.setMaxHitPoints(1000);
            dummy.setCurrentHitpoints(1000);
//            dummy.setAllowedToFire(false);
//            dummy.setAllowedToMove(false);
            EnemyManager.getInstance().addEnemy(dummy);
        }

        if (DevTestSettings.instantlySpawnPortal) {
            gameState.setGameState(GameStatusEnums.Level_Finished);
        }
    }

    //Decides the level type, difficulty, boss and mini bosses of the next level, once; startLevel uses the result
    public void planNextLevel() {
        if (levelPlanned) {
            return;
        }

        initDifficulty();

        if (this.levelType.equals(LevelTypes.Boss)) {
            selectedBoss = getNextBoss();
        } else {
            List<EnemyEnums> availableMiniBosses = DirectorManager.getInstance().getAvailableMiniBosses();
            if (!availableMiniBosses.isEmpty()) {
                List<EnemyEnums> miniBosses = new ArrayList<>();
                for (int i = 0; i < currentMiniBossConfig.getMiniBossesPerLevel(); i++) {
                    miniBosses.add(availableMiniBosses.get(random.nextInt(availableMiniBosses.size())));
                }
                plannedMiniBosses = miniBosses;
            }
        }
        levelPlanned = true;
    }

    public void clearPlan() {
        levelPlanned = false;
        selectedBoss = null;
        plannedMiniBosses = new ArrayList<>(); //a new list, the mini-boss director still holds the old one
    }

    public List<EnemyEnums> getPlannedMiniBosses() {
        return plannedMiniBosses;
    }

    private void initDifficulty() {
        if (currentLevelDifficulty == null) {
            currentLevelDifficulty = LevelDifficulty.Medium;
        }
        if (currentMiniBossConfig == null) {
            currentMiniBossConfig = MiniBossConfig.Medium;
        }

        boolean nextLevelABossLevel = isNextLevelABossLevel();
        if (nextLevelABossLevel) {
            this.levelType = LevelTypes.Boss;
            // Save non-boss settings before overwriting for boss level
            lastSelectedDifficulty = currentLevelDifficulty;
            lastSelectedMiniBossConfig = currentMiniBossConfig;
            currentLevelDifficulty = LevelDifficulty.Hard;
            currentMiniBossConfig = MiniBossConfig.Hard;
        } else {
            this.levelType = LevelTypes.Regular;
            // For non-boss levels, restore the last selected difficulty
            if (lastSelectedDifficulty != null) {
                currentLevelDifficulty = lastSelectedDifficulty;
            }
            if (lastSelectedMiniBossConfig != null) {
                currentMiniBossConfig = lastSelectedMiniBossConfig;
            }
        }

        if (!nextLevelABossLevel) {
            currentLevelDifficultyScore = getDifficultyScore();
        } else {
            currentLevelDifficultyScore = 6; //safety guard for boss levels
        }
        selectEnemyTribe();

    }

    private void selectEnemyTribe() {
        if (this.isNextLevelABossLevel()) {
            //Theoretically, this attribute is never used in boss levels, but keeping it for now
            this.currentEnemyTribe = EnemyTribes.Pirates;
            return;
        }

        switch (this.currentLevelDifficulty) {
            case Easy -> {
                this.currentEnemyTribe = EnemyTribes.Pirates;
            }
            case Medium -> {
                this.currentEnemyTribe = EnemyTribes.Zerg;
            }
            case Hard -> {
                this.currentEnemyTribe = EnemyTribes.RoyalGuard;
            }
        }
        this.lastRegularLevelEnemyTribe = this.currentEnemyTribe;
    }


    private List<EnemyEnums> lastSpawnedBosses = new ArrayList<>();
    private int loopBreaker = 0;

    public EnemyEnums getNextBoss() {
        if (DevTestSettings.testSpecificBossMode) {
            return EnemyEnums.GravityBoss;
        }

        if (GameState.getInstance().isSpawnFinalBoss()) {
            return EnemyEnums.FinalBoss;
        }

        List<EnemyEnums> eligibleBosses = Arrays.stream(EnemyEnums.values()).filter(enemyEnums ->
                enemyEnums.getEnemyCategory().equals(EnemyCategory.Boss) &&
                        GameState.getInstance().getBossesDefeated() >= enemyEnums.getBossKillCountRequiredBeforeAllowedToSpawn()
        ).toList();
        int randomlySelectedBoss = (int) (Math.random() * eligibleBosses.size());

        if (lastSpawnedBosses.contains(eligibleBosses.get(randomlySelectedBoss))) {
            loopBreaker++;
            if (loopBreaker > 1000) {
                lastSpawnedBosses.clear(); //if no bosses can be spawned, clear last used so we can re-use them again
            }
            return getNextBoss();
        }
        lastSpawnedBosses.add(eligibleBosses.get(randomlySelectedBoss));

        EnemyEnums chosenBoss = eligibleBosses.get(randomlySelectedBoss);
        if (chosenBoss.equals(EnemyEnums.FinalBoss)) {
            FinalBoss.initBossAssets();
        }
        loopBreaker = 0;

        return chosenBoss;
    }

    public EnemyEnums getSelectedBoss() {
        return selectedBoss;
    }

    public void setSelectedBoss(EnemyEnums selectedBoss) {
        this.selectedBoss = selectedBoss;
    }

    //Returns the bossDifficultyLevel which is basically the bosses killed so far, creative enough?
    public int getBossDifficultyLevel() {
        return GameState.getInstance().getBossesDefeated();
    }


    private void activateDirectors(LevelTypes levelType) {
        DirectorManager directorManager = DirectorManager.getInstance();
        directorManager.setEnabled(true);
        directorManager.createMonsterCards();
        directorManager.createDirectors(levelType);
    }

    private void activateMusic(LevelTypes levelType) {
        switch (levelType) {
            case Regular -> {
                audioManager.playDefaultBackgroundMusicForALevel();
            }
            case Boss -> {
                audioManager.playDefaultBackgroundMusicForALevel(MusicTrack.getBossTheme(selectedBoss), true);
                //to implement
            }
            case Special -> {
                //to implement
            }
        }
    }

    public void spawnEnemy(int xCoordinate, int yCoordinate, EnemyEnums enemyType,
                           Direction direction, float scale, boolean random, float xMovementSpeed) {
        Point coordinates = new Point(xCoordinate, yCoordinate);

        PerformanceLoggerManager.timeAndLog(performanceLogger, "Spawn Enemy", () -> {
            if (random) {
                List<Integer> coordinatesList = spawningCoordinator.getSpawnCoordinatesByDirection(direction);
                coordinates.setX(coordinatesList.get(0));
                coordinates.setY(coordinatesList.get(1));
            }
            if (validSpawnCoordinates(coordinates.getX(), coordinates.getY(), enemyType, scale) || !random) {
                Enemy enemy = EnemyCreator.createEnemy(enemyType, coordinates.getX(), coordinates.getY(), direction, scale, xMovementSpeed);
                if (!random) {
                    Point originalDestination = enemy.getMovementConfiguration().getDestination();
                    enemy.setCenterCoordinates(coordinates.getX(), coordinates.getY());
                    enemy.resetMovementPath();

                    if (originalDestination != null) {
                        if ((direction.equals(Direction.LEFT) || direction.equals(Direction.RIGHT)) && originalDestination.getY() != enemy.getYCoordinate()) {
                            originalDestination.setY(enemy.getYCoordinate()); //er is een verschil van minder dan 1, corrigeer het anders gaan visuals trillen
                        }
                        enemy.getMovementConfiguration().setDestination(originalDestination);
                    }
                }

                enemyManager.addEnemy(enemy);
            }
        });
    }


    private boolean validSpawnCoordinates(int xCoordinate, int yCoordinate, EnemyEnums enemyType, float scale) {
        if (enemyType.getEnemyCategory().equals(EnemyCategory.Boss) ||
                enemyType.getEnemyCategory().equals(EnemyCategory.Special) ||
                enemyType.getEnemyCategory().equals(EnemyCategory.Summon)) {
            return true;
        }

        int actualWidth = Math.round(enemyType.getBaseWidth() * scale);
        int actualHeight = Math.round(enemyType.getBaseHeight() * scale);

        if (spawningCoordinator.checkValidEnemyXCoordinate(enemyManager.getEnemies(), xCoordinate,
                actualWidth)
                || spawningCoordinator.checkValidEnemyYCoordinate(enemyManager.getEnemies(),
                yCoordinate, actualHeight)) {
            return true;
        }
        return false;
    }

    public boolean isNextLevelTheFinalBossLevel() {
        if (GameState.getInstance().isSpawnFinalBoss()) {
            return true;
        }
        return DevTestSettings.testSpecificBossMode && isNextLevelABossLevel();
    }

    public boolean isNextLevelABossLevel() {
        if (GameState.getInstance().getGameMode().equals(GameMode.ManMode) || DevTestSettings.onlyBossLevels) {
            return true;
        }

        if (GameState.getInstance().isSpawnFinalBoss()) {
            return true;
        }

        int stagesCompleted = GameState.getInstance().getStagesCompleted();
        if (stagesCompleted == 0) {
            return false;
        }

        //Initially 3 levels between bosses, then after the second boss every other level is a boss level
        if (stagesCompleted >= 6) {
            stagesBeforeBoss = 2;
        } else {
            stagesBeforeBoss = 3;
        }
        return stagesCompleted % stagesBeforeBoss == 0;
    }

    public LevelDifficulty getCurrentLevelDifficulty() {
        if (currentLevelDifficulty == null) {
            currentLevelDifficulty = LevelDifficulty.getRandomDifficulty();
        }
        return currentLevelDifficulty;
    }

    public void setCurrentLevelDifficulty(LevelDifficulty currentLevelDifficulty) {
        if (!isNextLevelABossLevel()) {
            this.currentLevelDifficulty = currentLevelDifficulty;
            DirectorManager.getInstance().setCashCarrierCooldownModifier(currentLevelDifficulty.toCashCarrierCooldownModifier());
        }
    }

    public MiniBossConfig getCurrentMiniBossConfig() {
        if (currentMiniBossConfig == null) {
            currentMiniBossConfig = MiniBossConfig.getRandomMiniBossConfig();
        }
        return currentMiniBossConfig;
    }

    public void setCurrentMiniBossConfig(MiniBossConfig currentMiniBossConfig) {
        if (!isNextLevelABossLevel()) {
            this.currentMiniBossConfig = currentMiniBossConfig;
        }
    }

    public int getCurrentLevelDifficultyScore() {
        return currentLevelDifficultyScore;
    }

    public void setCurrentLevelDifficultyScore(int currentLevelDifficultyScore) {
        this.currentLevelDifficultyScore = currentLevelDifficultyScore;
    }

    public LevelTypes getLevelType() {
        return levelType;
    }

    // Only for the startup image build, which creates the Zerg version of the cash carrier and restores the tribe afterwards
    void setCurrentEnemyTribeForPreload(EnemyTribes tribe) {
        this.currentEnemyTribe = tribe;
    }

    public EnemyTribes getLastRegularLevelEnemyTribe() {
        return lastRegularLevelEnemyTribe;
    }

    public EnemyTribes getCurrentEnemyTribe() {
        return currentEnemyTribe;
    }

    public PerformanceLogger getPerformanceLogger() {
        return this.performanceLogger;
    }

    public MiniBossConfig getLastSelectedMiniBossConfig() {
        if (lastSelectedMiniBossConfig == null) {
            return getCurrentMiniBossConfig();
        }
        return lastSelectedMiniBossConfig;
    }

    public void setLastSelectedMiniBossConfig(MiniBossConfig lastSelectedMiniBossConfig) {
        this.lastSelectedMiniBossConfig = lastSelectedMiniBossConfig;
    }

    public LevelDifficulty getLastSelectedDifficulty() {
        if (lastSelectedDifficulty == null) {
            return getCurrentLevelDifficulty();
        }

        return lastSelectedDifficulty;
    }

    public void setLastSelectedDifficulty(LevelDifficulty lastSelectedDifficulty) {
        this.lastSelectedDifficulty = lastSelectedDifficulty;
    }

    public int getDifficultyScore() {
        LevelDifficulty difficulty = this.lastSelectedDifficulty == null ? getCurrentLevelDifficulty() : this.lastSelectedDifficulty;
        MiniBossConfig length = this.lastSelectedMiniBossConfig == null ? getCurrentMiniBossConfig() : this.lastSelectedMiniBossConfig;


        int difficultyWeight = difficulty.ordinal() + 1; // Assuming Enum order is EASY, MEDIUM, HARD
        int lengthWeight = length.ordinal() + 1; // Assuming Enum order is SHORT, MEDIUM, LONG
        return difficultyWeight + lengthWeight;
    }

    public int getSelectedDifficultyScore() {
        LevelDifficulty difficulty = this.lastSelectedDifficulty == null ? getCurrentLevelDifficulty() : this.lastSelectedDifficulty;
        MiniBossConfig length = this.lastSelectedMiniBossConfig == null ? getCurrentMiniBossConfig() : this.lastSelectedMiniBossConfig;


        int difficultyWeight = difficulty.ordinal() + 1; // Assuming Enum order is EASY, MEDIUM, HARD
        int lengthWeight = length.ordinal() + 1; // Assuming Enum order is SHORT, MEDIUM, LONG
        return difficultyWeight + lengthWeight;
    }

    public ImageEnums getImageEnumByDifficultyScore(int difficultyScore) {
        if (difficultyScore <= 2) return ImageEnums.PurpleWings1; // Image 1
        if (difficultyScore == 3) return ImageEnums.PurpleWings2; // Image 2
        if (difficultyScore == 4) return ImageEnums.PurpleWings3; // Image 3
        if (difficultyScore == 5) return ImageEnums.PurpleWings4; // Image 4
        return ImageEnums.PurpleWings5; // Image 5
    }

    public void resetBossUsed() {
        lastSpawnedBosses.clear();
    }

    public void loadInSaveFile(SaveFile saveFile) {
        this.currentLevelDifficulty = saveFile.getLastKnownLevelDifficulty();
        this.currentLevelDifficultyScore = saveFile.getLastKnownDifficultyScore();

        this.currentMiniBossConfig = saveFile.getLastKnownMiniBossConfig();
        this.lastSelectedDifficulty = saveFile.getLastKnownLevelDifficulty();
        this.lastSelectedMiniBossConfig = saveFile.getLastKnownMiniBossConfig();
        DirectorManager.getInstance().setCashCarrierCooldownModifier(saveFile.getLastKnownLevelDifficulty().toCashCarrierCooldownModifier());
    }
}
