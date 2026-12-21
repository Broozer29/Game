package net.riezebos.bruus.tbd.game.gamestate;

import net.riezebos.bruus.tbd.game.gamestate.save.SaveFile;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.items.mutalisk.Consume;
import net.riezebos.bruus.tbd.game.level.LevelManager;
import net.riezebos.bruus.tbd.game.level.directors.GodRunDetector;
import net.riezebos.bruus.tbd.game.level.enums.LevelTypes;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;

public class GameStatsTracker {
    private static GameStatsTracker instance = new GameStatsTracker();
    private int enemiesKilled;// done
    private int enemiesSpawned;// done
    private double mineralsAcquired;// done

    private int amountOfEnemiesMissedThisRound; //Used to score the grade
    private int enemiesSpawnedThisRound;
    private int enemiesKilledThisRound;
    private double mineralsGainedThisRound;

    //Run score: tracked over the normal levels of the run and saved with the run, so loading a save keeps them
    private int normalLevelsScored;
    private double killRatioSum; //the kill ratio (0 to 1) of every normal level added up
    private double riskPointsSum; //the risk points (0 to MAX_RISK_POINTS_PER_LEVEL) of every normal level added up
    private double godRunSeconds; //seconds in normal levels in which the god run detector was active
    private double normalLevelSeconds; //seconds in normal levels in which the directors were active

    //Seconds of the level being played, added to the run totals when the level is completed. A level that is left and restarted through CONTINUE RUN starts these over
    private double godRunSecondsThisRound;
    private double normalLevelSecondsThisRound;
    private double lastTrackedGameSeconds = -1;

    //Run score weights, the maximum score is the sum of these
    private static final float SPEED_POINTS = 500f;
    private static final float KILL_RATIO_POINTS = 225f;
    private static final float GOD_RUN_POINTS = 75f;
    private static final float RISK_POINTS = 200f;
    public static final int MAX_RUN_SCORE = 1000;

    //Points for the speed factor by the amount of normal bosses defeated before the final boss: index 1 = 1 boss, index 2 = 2 bosses, etc. More bosses than the table gives 0
    private static final float[] SPEED_FRACTION_BY_BOSSES_BEFORE_FINAL = {1f, 1f, 0.65f, 0.38f, 0.18f, 0.06f};

    //A level's kill ratio gives 0 points at this ratio or lower and full points at the upper ratio or higher, matching the level grades (Bronze below 40%, Grand Master from 90%)
    private static final float KILL_RATIO_FOR_ZERO_POINTS = 0.4f;
    private static final float KILL_RATIO_FOR_FULL_POINTS = 0.9f;

    //Per level: 0-2 for the chosen difficulty, plus 0-2 for mini bosses (half for choosing them, half for killing them)
    private static final float MAX_RISK_POINTS_PER_LEVEL = 4f;


    private GameStatsTracker() {

    }

    public static GameStatsTracker getInstance() {
        return instance;
    }

    public void resetGameStatsTracker() {
        enemiesKilled = 0;
        mineralsAcquired = 0;
        enemiesSpawned = 0;
        amountOfEnemiesMissedThisRound = 0;
        normalLevelsScored = 0;
        killRatioSum = 0;
        riskPointsSum = 0;
        godRunSeconds = 0;
        normalLevelSeconds = 0;
        godRunSecondsThisRound = 0;
        normalLevelSecondsThisRound = 0;
        lastTrackedGameSeconds = -1;
    }

    public void resetStatsForNextRound() {
        amountOfEnemiesMissedThisRound = 0;
        enemiesKilledThisRound = 0;
        enemiesSpawnedThisRound = 0;
        mineralsGainedThisRound = 0;
        godRunSecondsThisRound = 0;
        normalLevelSecondsThisRound = 0;
        lastTrackedGameSeconds = -1;
    }

    //Called every game tick in which the directors are active
    public void trackGodRunTime(int godRunScore) {
        double now = GameState.getInstance().getGameSeconds();
        double secondsPassed = lastTrackedGameSeconds < 0 ? 0 : now - lastTrackedGameSeconds;
        lastTrackedGameSeconds = now;

        //Only normal levels count, and a jump in time (pausing, loading) is not counted
        if (LevelManager.getInstance().getLevelType() == LevelTypes.Boss || secondsPassed <= 0 || secondsPassed > 1) {
            return;
        }

        normalLevelSecondsThisRound += secondsPassed;
        if (godRunScore >= 1) {
            godRunSecondsThisRound += secondsPassed;
        }
    }

    //Called once when a level is completed and the player moves on to the shop, before the stats of the round are reset
    public void recordCompletedLevelForRunScore() {
        if (LevelManager.getInstance().getLevelType() == LevelTypes.Boss) {
            return;
        }

        float killRatio = enemiesSpawnedThisRound > 0 ? (float) enemiesKilledThisRound / enemiesSpawnedThisRound : 0;
        killRatioSum += Math.min(killRatio, 1f);

        int difficultyPoints = LevelManager.getInstance().getCurrentLevelDifficulty().ordinal(); //Easy 0, Medium 1, Hard 2
        int miniBossesChosen = LevelManager.getInstance().getCurrentMiniBossConfig().getMiniBossesPerLevel();
        int miniBossesKilled = Math.min(GameState.getInstance().getMiniBossesDefeatedThisLevel(), miniBossesChosen);
        riskPointsSum += difficultyPoints + 0.5f * miniBossesChosen + 0.5f * miniBossesKilled;

        godRunSeconds += godRunSecondsThisRound;
        normalLevelSeconds += normalLevelSecondsThisRound;
        normalLevelsScored++;
    }

    public int getAmountOfEnemiesMissedThisRound() {
        amountOfEnemiesMissedThisRound = enemiesSpawnedThisRound - enemiesKilledThisRound;
        return amountOfEnemiesMissedThisRound;
    }

    public int getEnemiesKilledThisRound() {
        return this.enemiesKilledThisRound;
    }

    public int getEnemiesSpawnedThisRound() {
        return this.enemiesSpawnedThisRound;
    }


    public void addEnemySpawned(int amount) {
        enemiesSpawned += amount;
        enemiesSpawnedThisRound += amount;
    }

    public void addEnemyKilled(int amount) {
        enemiesKilled += amount;
        enemiesKilledThisRound += amount;
        GodRunDetector.getInstance().addEnemyKilled();

        if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.Consume) != null) {
            Consume consume = (Consume) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.Consume);
            consume.applyEffectToObject(null); //recheck how much hitpoints should be given
        }
    }

    public void addMoneyAcquired(float amount) {
        mineralsAcquired += amount;
        mineralsGainedThisRound += amount;
    }


    public int getPercentageOfEnemiesKilledThisRound() {
        return Math.round(((float) enemiesKilledThisRound / enemiesSpawnedThisRound) * 100);
    }

    //1: The fewer normal bosses defeated before the final boss, the more points
    public int getRunSpeedScore() {
        int bossesBeforeFinalBoss = GameState.getInstance().getBossesDefeated() - 1; //-1 to offset the defeat of the finalboss, as this one shouldnt count
        if (bossesBeforeFinalBoss < 0 || bossesBeforeFinalBoss >= SPEED_FRACTION_BY_BOSSES_BEFORE_FINAL.length) {
            return 0;
        }
        return Math.round(SPEED_POINTS * SPEED_FRACTION_BY_BOSSES_BEFORE_FINAL[bossesBeforeFinalBoss]);
    }

    //2: The average kill ratio over the normal levels, plus the share of time the god run detector had to step in
    public int getRunKillScore() {
        if (normalLevelsScored == 0) {
            return 0;
        }
        float averageKillRatio = (float) (killRatioSum / normalLevelsScored);
        float killFraction = (averageKillRatio - KILL_RATIO_FOR_ZERO_POINTS) / (KILL_RATIO_FOR_FULL_POINTS - KILL_RATIO_FOR_ZERO_POINTS);
        float godRunFraction = normalLevelSeconds > 0 ? (float) (godRunSeconds / normalLevelSeconds) : 0;
        return Math.round(KILL_RATIO_POINTS * clamp(killFraction) + GOD_RUN_POINTS * clamp(godRunFraction));
    }

    //3: The average difficulty and mini bosses chosen in the shop over the normal levels
    public int getRunRiskScore() {
        if (normalLevelsScored == 0) {
            return 0;
        }
        float averageRiskFraction = (float) (riskPointsSum / normalLevelsScored) / MAX_RISK_POINTS_PER_LEVEL;
        return Math.round(RISK_POINTS * clamp(averageRiskFraction));
    }

    public int getRunScore() {
        return getRunSpeedScore() + getRunKillScore() + getRunRiskScore();
    }

    private float clamp(float fraction) {
        return Math.max(0f, Math.min(1f, fraction));
    }

    public ImageEnums getFinalBossScore() {
        int runScore = getRunScore();
        if (runScore >= 900) {
            return ImageEnums.GradeGrandMaster;
        } else if (runScore >= 780) {
            return ImageEnums.GradeMaster;
        } else if (runScore >= 650) {
            return ImageEnums.GradeDiamond;
        } else if (runScore >= 520) {
            return ImageEnums.GradePlatinum;
        } else if (runScore >= 400) {
            return ImageEnums.GradeGold;
        } else if (runScore >= 280) {
            return ImageEnums.GradeSilver;
        }
        return ImageEnums.GradeBronze;
    }

    public ImageEnums getGradeImageTypeByCurrentRoundScore() {
        double percentage = 0;
        if (enemiesKilledThisRound > 0 && enemiesSpawnedThisRound > 0) {
            percentage = ((double) enemiesKilledThisRound / enemiesSpawnedThisRound) * 100;
        }

        if (percentage < 40) {
            return ImageEnums.GradeBronze;
        } else if (percentage >= 40 && percentage < 50) {
            return ImageEnums.GradeSilver;
        } else if (percentage >= 50 && percentage < 60) {
            return ImageEnums.GradeGold;
        } else if (percentage >= 60 && percentage < 70) {
            return ImageEnums.GradePlatinum;
        } else if (percentage >= 70 && percentage < 80) {
            return ImageEnums.GradeDiamond;
        } else if (percentage >= 80 && percentage < 90) {
            return ImageEnums.GradeMaster;
        } else if (percentage >= 90) {
            return ImageEnums.GradeGrandMaster;
        }

        return ImageEnums.Test_Image;
    }

    public int getEnemiesKilled() {
        return enemiesKilled;
    }

    public long getMineralsAcquired() {
        return Math.round(mineralsAcquired);
    }

    public long getMineralsGainedThisRound() {
        return Math.round(mineralsGainedThisRound);
    }

    public int getEnemiesSpawned() {
        return enemiesSpawned;
    }

    public void loadInSaveFile(SaveFile saveFile) {
        this.enemiesKilled = saveFile.getEnemiesKilled();
        this.normalLevelsScored = saveFile.getNormalLevelsScored();
        this.killRatioSum = saveFile.getKillRatioSum();
        this.riskPointsSum = saveFile.getRiskPointsSum();
        this.godRunSeconds = saveFile.getGodRunSeconds();
        this.normalLevelSeconds = saveFile.getNormalLevelSeconds();
    }

    public int getNormalLevelsScored() {
        return normalLevelsScored;
    }

    public double getKillRatioSum() {
        return killRatioSum;
    }

    public double getRiskPointsSum() {
        return riskPointsSum;
    }

    public double getGodRunSeconds() {
        return godRunSeconds;
    }

    public double getNormalLevelSeconds() {
        return normalLevelSeconds;
    }
}
