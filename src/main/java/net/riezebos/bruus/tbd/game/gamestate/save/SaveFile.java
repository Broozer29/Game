package net.riezebos.bruus.tbd.game.gamestate.save;

import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.gameobjects.player.boons.BoonEnums;
import net.riezebos.bruus.tbd.game.gameobjects.player.boons.BoonManager;
import net.riezebos.bruus.tbd.game.gamestate.*;
import net.riezebos.bruus.tbd.game.gamestate.shop.ShopContents;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.level.LevelManager;
import net.riezebos.bruus.tbd.game.level.enums.LevelDifficulty;
import net.riezebos.bruus.tbd.game.level.enums.MiniBossConfig;

import java.util.HashMap;
import java.util.Map;

public class SaveFile {

    private PlayerClass playerclass;
    private int playerLevel;
    private float playerXP;
    private GameMode gameMode;
    private GameStatusEnums gameStateEnums;

    private Map<ItemEnums, Integer> items;

    private float difficultyCoefficient = GameState.getInstance().getDifficultyCoefficient();
    private int stagesCompleted;
    private int bossesDefeated;
    private int enemiesKilled;
    private long gameTicksExecuted;
    private float money;
    private int lastKnownDifficultyScore = 0;
    private LevelDifficulty lastKnownLevelDifficulty = LevelDifficulty.Easy;
    private MiniBossConfig lastKnownMiniBossConfig = MiniBossConfig.Easy;

    //Run score stats from GameStatsTracker
    private int normalLevelsScored;
    private double killRatioSum;
    private double riskPointsSum;
    private double godRunSeconds;
    private double normalLevelSeconds;

    private BoonEnums selectedBoon;

    // The shop as the player left it. SaveManager.loadSaveFile reads this part of the file on its own, so a shop that can't be read doesn't stop the rest of the run from loading
    private ShopContents shopContents;


    public SaveFile() {
        gameMode = GameState.getInstance().getGameMode();
        playerclass = PlayerStats.getInstance().getPlayerClass();
        playerLevel = PlayerStats.getInstance().getCurrentLevel();
        playerXP = PlayerStats.getInstance().getCurrentXP();
        stagesCompleted = GameState.getInstance().getStagesCompleted();
        bossesDefeated = GameState.getInstance().getBossesDefeated();
        gameTicksExecuted = GameState.getInstance().getGameTicksExecuted();
        money = PlayerInventory.getInstance().getCashMoney();
        gameStateEnums = GameState.getInstance().getGameState();
        lastKnownDifficultyScore = LevelManager.getInstance().getDifficultyScore();
        lastKnownLevelDifficulty = LevelManager.getInstance().getCurrentLevelDifficulty();
        lastKnownMiniBossConfig = LevelManager.getInstance().getCurrentMiniBossConfig();
        enemiesKilled = GameStatsTracker.getInstance().getEnemiesKilled();
        normalLevelsScored = GameStatsTracker.getInstance().getNormalLevelsScored();
        killRatioSum = GameStatsTracker.getInstance().getKillRatioSum();
        riskPointsSum = GameStatsTracker.getInstance().getRiskPointsSum();
        godRunSeconds = GameStatsTracker.getInstance().getGodRunSeconds();
        normalLevelSeconds = GameStatsTracker.getInstance().getNormalLevelSeconds();
        shopContents = ShopManager.getInstance().getContents();

        selectedBoon = BoonManager.getInstance().getActiveBoon() != null ? BoonManager.getInstance().getActiveBoon().getBoonEnum() : null;

        this.items = new HashMap<>();
        for (Map.Entry<ItemEnums, Item> entry : PlayerInventory.getInstance().getItems().entrySet()) {
            this.items.put(entry.getKey(), entry.getValue().getQuantity());
        }
    }


    public PlayerClass getPlayerclass() {
        return playerclass;
    }

    public void setPlayerclass(PlayerClass playerclass) {
        this.playerclass = playerclass;
    }

    public int getPlayerLevel() {
        return playerLevel;
    }

    public void setPlayerLevel(int playerLevel) {
        this.playerLevel = playerLevel;
    }

    public float getPlayerXP() {
        return playerXP;
    }

    public void setPlayerXP(float playerXP) {
        this.playerXP = playerXP;
    }


    public float getDifficultyCoefficient() {
        return difficultyCoefficient;
    }

    public void setDifficultyCoefficient(float difficultyCoefficient) {
        this.difficultyCoefficient = difficultyCoefficient;
    }

    public int getStagesCompleted() {
        return stagesCompleted;
    }

    public void setStagesCompleted(int stagesCompleted) {
        this.stagesCompleted = stagesCompleted;
    }

    public int getBossesDefeated() {
        return bossesDefeated;
    }

    public void setBossesDefeated(int bossesDefeated) {
        this.bossesDefeated = bossesDefeated;
    }

    public int getNormalLevelsScored() {
        return normalLevelsScored;
    }

    public void setNormalLevelsScored(int normalLevelsScored) {
        this.normalLevelsScored = normalLevelsScored;
    }

    public double getKillRatioSum() {
        return killRatioSum;
    }

    public void setKillRatioSum(double killRatioSum) {
        this.killRatioSum = killRatioSum;
    }

    public double getRiskPointsSum() {
        return riskPointsSum;
    }

    public void setRiskPointsSum(double riskPointsSum) {
        this.riskPointsSum = riskPointsSum;
    }

    public double getGodRunSeconds() {
        return godRunSeconds;
    }

    public void setGodRunSeconds(double godRunSeconds) {
        this.godRunSeconds = godRunSeconds;
    }

    public double getNormalLevelSeconds() {
        return normalLevelSeconds;
    }

    public void setNormalLevelSeconds(double normalLevelSeconds) {
        this.normalLevelSeconds = normalLevelSeconds;
    }

    public long getGameTicksExecuted() {
        return gameTicksExecuted;
    }

    public void setGameTicksExecuted(long gameTicksExecuted) {
        this.gameTicksExecuted = gameTicksExecuted;
    }

    public Map<ItemEnums, Integer> getItems() {
        return items;
    }

    public void setItems(Map<ItemEnums, Integer> items) {
        this.items = items;
    }

    public float getMoney() {
        return money;
    }

    public void setMoney(float money) {
        this.money = money;
    }

    public BoonEnums getSelectedBoon() {
        return selectedBoon;
    }

    public void setSelectedBoon(BoonEnums selectedBoon) {
        this.selectedBoon = selectedBoon;
    }

    public GameMode getGameModes() {
        return gameMode;
    }

    public void setGameModes(GameMode gameMode) {
        this.gameMode = gameMode;
    }

    public GameStatusEnums getGameStateEnums() {
        return gameStateEnums;
    }

    public void setGameStateEnums(GameStatusEnums gameStateEnums) {
        this.gameStateEnums = gameStateEnums;
    }

    public int getLastKnownDifficultyScore() {
        return lastKnownDifficultyScore;
    }

    public void setLastKnownDifficultyScore(int lastKnownDifficultyScore) {
        this.lastKnownDifficultyScore = lastKnownDifficultyScore;
    }

    public LevelDifficulty getLastKnownLevelDifficulty() {
        return lastKnownLevelDifficulty;
    }

    public void setLastKnownLevelDifficulty(LevelDifficulty lastKnownLevelDifficulty) {
        this.lastKnownLevelDifficulty = lastKnownLevelDifficulty;
    }

    public MiniBossConfig getLastKnownMiniBossConfig() {
        return lastKnownMiniBossConfig;
    }

    public void setLastKnownMiniBossConfig(MiniBossConfig lastKnownMiniBossConfig) {
        this.lastKnownMiniBossConfig = lastKnownMiniBossConfig;
    }

    public ShopContents getShopContents() {
        return shopContents;
    }

    public void setShopContents(ShopContents shopContents) {
        this.shopContents = shopContents;
    }

    public int getEnemiesKilled() {
        return enemiesKilled;
    }

    public void setEnemiesKilled(int enemiesKilled) {
        this.enemiesKilled = enemiesKilled;
    }
}
