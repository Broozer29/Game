package net.riezebos.bruus.tbd.game.level.directors;

import net.riezebos.bruus.tbd.DevTestSettings;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enums.EnemyCategory;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enums.EnemyEnums;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enums.EnemyTribes;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerManager;
import net.riezebos.bruus.tbd.game.gamestate.GameMode;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.gamestate.GameStatsTracker;
import net.riezebos.bruus.tbd.game.level.LevelManager;
import net.riezebos.bruus.tbd.game.level.enums.LevelTypes;
import net.riezebos.bruus.tbd.game.util.performancelogger.PerformanceLogger;
import net.riezebos.bruus.tbd.game.util.performancelogger.PerformanceLoggerManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

public class DirectorManager {

    private static DirectorManager instance = new DirectorManager();
    private GodRunDetector godRunDetector = GodRunDetector.getInstance();
    private List<Director> directorList = new ArrayList<>();
    private List<MonsterCard> baseMonsterCards = new ArrayList<>();
    private boolean enabled;
    private float cashCarrierBaseCooldown = 45f;
    private float cashCarrierCooldownModifier = 1;

    private double lastCashCarrierSpawnTime;
    private double godRunCreditsBonus = 0.35;
    private PerformanceLogger performanceLogger = null;


    private DirectorManager() {
        this.performanceLogger = new PerformanceLogger("Director Manager");
    }


    public void createDirectors(LevelTypes levelType) {
        switch (levelType) {
            case Regular -> {
                createDirectorsForRegularLevel();
            }
            case Boss -> {
                createBossDirectors();
            }
            case Special -> {
                //to do
            }
        }
    }

    private void createBossDirectors() {
        directorList = new ArrayList<>();
        Director bossDirector = new Director(DirectorType.Boss, baseMonsterCards);
        directorList.add(bossDirector);
    }

    private void createDirectorsForRegularLevel() {
        directorList = new ArrayList<>();

//        Create fast & slow director(s)
        int loopCount = GameState.getInstance().getGameMode().equals(GameMode.DoubleTrouble) ? 2 : 1;

        for (int i = 0; i < loopCount; i++) {
            Director slowDirector = new Director(DirectorType.Slow, baseMonsterCards);
            directorList.add(slowDirector);

            Director fastDirector = new Director(DirectorType.Fast, baseMonsterCards);
            directorList.add(fastDirector);

            Director instantDirector = new Director(DirectorType.Instant, baseMonsterCards);

            int minMultiplier = GameState.getInstance().getGameMode().equals(GameMode.Formatted) ? 400 : 400;
            int maxAmount = GameState.getInstance().getGameMode().equals(GameMode.Formatted) ? 1200 : 950;

            if (LevelManager.getInstance().getCurrentEnemyTribe().equals(EnemyTribes.RoyalGuard)) {
                minMultiplier *= 1.5f;
                maxAmount *= 1.5f;
            }

            instantDirector.receiveCredits(Math.min(minMultiplier * GameState.getInstance().getDifficultyCoefficient(), maxAmount));
            directorList.add(instantDirector);
        }


        Director miniBossDirector = new Director(DirectorType.MiniBoss, List.of());
        miniBossDirector.setPlannedMiniBosses(LevelManager.getInstance().getPlannedMiniBosses());
        directorList.add(miniBossDirector);

        lastCashCarrierSpawnTime = 0;

    }

    public Director getTestDirector() {
        return new Director(DirectorType.Fast, baseMonsterCards);
    }

    public void resetManager() {
        directorList = new ArrayList<>();
        cashCarrierCooldownModifier = 1;
        performanceLogger.reset();
    }

    public void createMonsterCards() {
        if (!baseMonsterCards.isEmpty()) {
            baseMonsterCards = new ArrayList<>();
        }

        EnemyTribes enemyTribes = LevelManager.getInstance().getCurrentEnemyTribe();

        List<EnemyEnums> availableMonsters = new ArrayList<>();
        List<EnemyEnums> filteredEnemies = unlockedEnemies()
                .filter(enemyEnums -> enemyEnums.getEnemyCategory() != EnemyCategory.Special
                        && enemyEnums.getEnemyCategory() != EnemyCategory.Summon
                        && enemyEnums.getEnemyCategory() != EnemyCategory.Boss
                        && enemyEnums.getEnemyCategory() != EnemyCategory.MiniBoss
                        && enemyEnums.getEnemyTribe().equals(enemyTribes))
                .toList();

        if (GameState.getInstance().getGameMode().equals(GameMode.MonoCultural)) {
            Random random = new Random();
            if (!filteredEnemies.isEmpty()) {
                availableMonsters.add(filteredEnemies.get(random.nextInt(filteredEnemies.size())));
            }
        } else {
            availableMonsters = filteredEnemies;
        }

        for (EnemyEnums enemy : availableMonsters) {
            MonsterCard card = new MonsterCard(enemy, enemy.getCreditCost(), enemy.getWeight());
            baseMonsterCards.add(card);
        }
    }

    private static Stream<EnemyEnums> unlockedEnemies() {
        return Arrays.stream(EnemyEnums.values())
                .filter(enemyEnums -> GameState.getInstance().getStagesCompleted() >= enemyEnums.getMinimumStageLevelRequired());
    }

    public List<EnemyEnums> getAvailableMiniBosses() {
        return unlockedEnemies()
                .filter(enemyEnums -> enemyEnums.getEnemyCategory().equals(EnemyCategory.MiniBoss))
                .toList();
    }


    public void updateGameTick() {
        if (enabled) {
            PerformanceLoggerManager.timeAndLog(performanceLogger, "Distribute Credits", this::distributeCredits);
            PerformanceLoggerManager.timeAndLog(performanceLogger, "Update Difficulty Coefficient", this::updateDifficultyCoefficient);
            for (Director director : directorList) {
                if (director.isActive()) {
                    PerformanceLoggerManager.timeAndLog(performanceLogger, "Update Director", director::update);
                }
            }
            godRunDetector.updateGodRunStatus();
            GameStatsTracker.getInstance().trackGodRunTime(godRunDetector.getGodRunScore());
        }
    }


    public void distributeCredits() {
        GameState gameStateInfo = GameState.getInstance();
        float creditAmount = (float) ((0.425f + 0.05 * gameStateInfo.getDifficultyCoefficient()));
        creditAmount *= 1 + (PlayerManager.getInstance().getPlayerCount() * 0.15f);
        if (DevTestSettings.stressTestSpawns) {
            creditAmount *= 5;
        }


        if (godRunDetector.getGodRunScore() >= 1) {
            if (godRunDetector.getGodRunScore() >= 3) {
                creditAmount *= (1 + (this.godRunCreditsBonus + 0.2f));
            } else {
                creditAmount *= (1 + this.godRunCreditsBonus);
            }
        }

        for (Director director : directorList) {
            director.receiveCredits(creditAmount);
        }
    }

    private void updateDifficultyCoefficient() {
        GameState.getInstance().updateDifficultyCoefficient();
    }

    public static DirectorManager getInstance() {
        return instance;
    }


    public List<Director> getDirectorList() {
        return directorList;
    }

    public List<MonsterCard> getBaseMonsterCards() {
        return baseMonsterCards;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!this.enabled) { //Disable all active directors if the directorManager is disabled
            for (Director director : directorList) {
                director.setIsActive(false);
            }
        }
    }

    public double getLastCashCarrierSpawnTime() {
        return lastCashCarrierSpawnTime;
    }

    public void setLastCashCarrierSpawnTime(double lastCashCarrierSpawnTime) {
        this.lastCashCarrierSpawnTime = lastCashCarrierSpawnTime;
    }

    public PerformanceLogger getPerformanceLogger() {
        return this.performanceLogger;
    }

    public float getMineralPenaltyModifier() {
        float minerals = GameStatsTracker.getInstance().getMineralsGainedThisRound();
        float multiplier = 1;

        if (minerals >= 0 && minerals <= 300) {
            multiplier = 1f;
        } else if (minerals >= 501 && minerals <= 700) {
            multiplier = 0.7f;
        } else if (minerals >= 701 && minerals <= 1100) {
            multiplier = 0.4f;
        } else if (minerals >= 1101) {
            multiplier = 0.2f;
        }

        return multiplier;
    }

    public float getCashCarrierCooldown(){
        return cashCarrierBaseCooldown * cashCarrierCooldownModifier;
    }

    //a setter for this modifier since only ONE "effect" should modify this
    public void setCashCarrierCooldownModifier(float modifier){
        this.cashCarrierCooldownModifier = modifier;
    }
}
