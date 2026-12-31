package net.riezebos.bruus.tbd.guiboards.boards;

import net.riezebos.bruus.tbd.DevTestSettings;
import net.riezebos.bruus.tbd.controllerInput.ControllerManager;
import net.riezebos.bruus.tbd.controllerInput.ControllerNotices;
import net.riezebos.bruus.tbd.controllerInput.MenuAction;
import net.riezebos.bruus.tbd.controllerInput.MenuInput;
import net.riezebos.bruus.tbd.game.UI.GameBoardCreator;
import net.riezebos.bruus.tbd.game.UI.UIObject;
import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.Enemy;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.EnemyManager;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.bosses.finalboss.FinalBoss;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.bosses.twinboss.TwinBossManager;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.FriendlyManager;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.PlaceholderDrone;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.drones.Drone;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.Missile;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileManager;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.laserbeams.Laserbeam;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.laserbeams.LaserbeamIndicator;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.SpecialAttack;
import net.riezebos.bruus.tbd.game.gameobjects.neutral.ExplosionManager;
import net.riezebos.bruus.tbd.game.gameobjects.neutral.interactable.InteractableManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.gameobjects.player.SpaceShipReviver;
import net.riezebos.bruus.tbd.game.gameobjects.player.boons.BoonManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.boons.boonimplementations.BoonActivationEnums;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SecondaryPlayerGun;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.gamestate.GameStatsTracker;
import net.riezebos.bruus.tbd.game.gamestate.GameStatusEnums;
import net.riezebos.bruus.tbd.game.gamestate.ShopManager;
import net.riezebos.bruus.tbd.game.gamestate.save.SaveManager;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.items.StuiversBestFriend;
import net.riezebos.bruus.tbd.game.items.items.WisdomBall;
import net.riezebos.bruus.tbd.game.items.items.util.ContractHelper;
import net.riezebos.bruus.tbd.game.items.items.util.WisdomBallRollManager;
import net.riezebos.bruus.tbd.game.level.LevelManager;
import net.riezebos.bruus.tbd.game.level.LevelPreloader;
import net.riezebos.bruus.tbd.game.level.directors.DirectorManager;
import net.riezebos.bruus.tbd.game.level.directors.GodRunDetector;
import net.riezebos.bruus.tbd.game.level.enums.LevelTypes;
import net.riezebos.bruus.tbd.game.movement.Direction;
import net.riezebos.bruus.tbd.game.util.OnScreenText;
import net.riezebos.bruus.tbd.game.util.OnScreenTextManager;
import net.riezebos.bruus.tbd.game.util.ThornsDamageDealer;
import net.riezebos.bruus.tbd.game.util.VisualLayer;
import net.riezebos.bruus.tbd.game.util.performancelogger.LOG_GameLoadLogger;
import net.riezebos.bruus.tbd.game.util.performancelogger.PerformanceLogger;
import net.riezebos.bruus.tbd.game.util.performancelogger.PerformanceLoggerManager;
import net.riezebos.bruus.tbd.guiboards.BoardManager;
import net.riezebos.bruus.tbd.guiboards.TimerHolder;
import net.riezebos.bruus.tbd.guiboards.background.BackgroundManager;
import net.riezebos.bruus.tbd.guiboards.background.BackgroundObject;
import net.riezebos.bruus.tbd.guiboards.boardEnums.MenuFunctionEnums;
import net.riezebos.bruus.tbd.guiboards.guicomponents.BossHealthBar;
import net.riezebos.bruus.tbd.guiboards.guicomponents.GUIComponent;
import net.riezebos.bruus.tbd.guiboards.guicomponents.MenuWindow;
import net.riezebos.bruus.tbd.guiboards.guicomponents.SettingsWindow;
import net.riezebos.bruus.tbd.visualsandaudio.data.DataClass;
import net.riezebos.bruus.tbd.visualsandaudio.data.audio.AudioDatabase;
import net.riezebos.bruus.tbd.visualsandaudio.data.audio.AudioManager;
import net.riezebos.bruus.tbd.visualsandaudio.data.audio.enums.MusicTrack;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.RotationGeometry;
import net.riezebos.bruus.tbd.visualsandaudio.objects.AnimationManager;
import net.riezebos.bruus.tbd.visualsandaudio.objects.Sprite;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

public class GameBoard extends JPanel implements ActionListener, TimerHolder {

    private Timer drawTimer;

    private GameStatusEnums lastKnownState = null;
    private final Map<Integer, Font> onScreenTextFonts = new HashMap<>();
    private final AlphaComposite[] onScreenTextComposites = createOnScreenTextComposites();

    private DataClass data = DataClass.getInstance();
    private AudioDatabase audioDatabase = AudioDatabase.getInstance();
    private GameState gameState = GameState.getInstance();

    private float zoningInAlpha = 1.0f;
    private float zoningOutAlpha = 0.0f;

    private GameStatusEnums lastMenuState = null; //To see the moment the relic screen, score card or game over opens

    private boolean hasResetManagersForNextLevel = false;
    private boolean hasChosenRelic = false;
    private BoardManager boardManager = BoardManager.getInstance();
    private AnimationManager animationManager = AnimationManager.getInstance();
    private EnemyManager enemyManager = EnemyManager.getInstance();
    private MissileManager missileManager = MissileManager.getInstance();
    private LevelManager levelManager = LevelManager.getInstance();
    private PlayerManager playerManager = PlayerManager.getInstance();
    private AudioManager audioManager = AudioManager.getInstance();
    private BackgroundManager backgroundManager = BackgroundManager.getInstance();
    private ExplosionManager explosionManager = ExplosionManager.getInstance();
    private FriendlyManager friendlyManager = FriendlyManager.getInstance();
    private PlayerStats playerStats = PlayerStats.getInstance();
    private GameBoardCreator gameUICreator = GameBoardCreator.getInstance();
    private OnScreenTextManager textManager = OnScreenTextManager.getInstance();
    private ControllerManager controllerManager = ControllerManager.getInstance();
    private int firstTextColumnXCoordinate = 0;
    private int secondTextColumnXCoordinate = 0;
    private PerformanceLogger performanceLogger;

    private List<GUIComponent> floatingIcons = new ArrayList<>();
    private List<BossHealthBar> bossHealthBars = new ArrayList<>();
    private MenuWindow pauseWindow;
    private MenuWindow exitRunQuestion;
    private MenuWindow openWindow; //The window shown and steered while paused: the pause window or the exit run question (the settings page steers itself)

    private List<GUIComponent> relicBackgroundCards = new ArrayList<>();
    private List<GUIComponent> relicSelectionGrid = new ArrayList<>();
    private GUIComponent chooseOne;
    private GUIComponent cursor;
    private GUIComponent selectedComponent;
    private int selectedComponentIndex = 0;


    public GameBoard() {
        animationManager = AnimationManager.getInstance();
        enemyManager = EnemyManager.getInstance();
        missileManager = MissileManager.getInstance();
        levelManager = LevelManager.getInstance();
        playerManager = PlayerManager.getInstance();
        audioManager = AudioManager.getInstance();
        backgroundManager = BackgroundManager.getInstance();
        explosionManager = ExplosionManager.getInstance();
        friendlyManager = FriendlyManager.getInstance();
        playerStats = PlayerStats.getInstance();
        gameUICreator = GameBoardCreator.getInstance();
        textManager = OnScreenTextManager.getInstance();

        firstTextColumnXCoordinate = Math.round(DataClass.getInstance().getWindowWidth() * 0.7f);
        secondTextColumnXCoordinate = Math.round(DataClass.getInstance().getWindowWidth() * 0.85f);
        this.performanceLogger = new PerformanceLogger("GameBoard");
        cursor = GameBoardCreator.getInstance().createCursor();
        initBoard();
    }

    private void initBoard() {
        drawTimer = new Timer(gameState.getDELAY(), this);
        setDoubleBuffered(true);
        addKeyListener(new KeyboardListener());
        setFocusable(true);
        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(data.getWindowWidth(), data.getWindowHeight()));
    }

    public void startGame() {
        animationManager.resetManager();
        this.bossHealthBars.clear();
        PlayerManager.getInstance().resetManager();
        PlayerManager.getInstance().createSpaceShip();
        gameUICreator.createGameBoardGUI();
        this.pauseWindow = new MenuWindow("PAUSED", List.of(
                new MenuWindow.MenuRow("RESUME", MenuFunctionEnums.Resume_Game),
                new MenuWindow.MenuRow("SETTINGS", MenuFunctionEnums.Open_Settings),
                new MenuWindow.MenuRow("EXIT RUN", MenuFunctionEnums.Exit_Run)));
        //The menu letters have no question mark, so the question has none
        this.exitRunQuestion = new MenuWindow("ARE YOU SURE", List.of(
                new MenuWindow.MenuRow("YES", MenuFunctionEnums.Confirm_Exit_Run),
                new MenuWindow.MenuRow("NO", MenuFunctionEnums.Cancel_Exit_Run)));
        this.openWindow = pauseWindow;
        SettingsWindow.getInstance().closeSilently();
        gameState.setGameState(GameStatusEnums.Zoning_In);
        GameState.getInstance().resetForNextLevel();
        lastMenuState = null;
        drawTimer.start();
        floatingIcons.clear();
        selectedComponent = null;
        SaveManager.getInstance().exportCurrentSave();
    }

    // Resets the game after dying
    public void resetGame() {
        GameStatsTracker.getInstance().resetGameStatsTracker();
        animationManager.resetManager();
        enemyManager.resetManager();
        missileManager.resetManager();
        levelManager.resetManager();
        DirectorManager.getInstance().resetManager();
        LevelPreloader.getInstance().clearLevel();
        playerManager.resetManager();
        audioManager.resetManager();
        GodRunDetector.getInstance().resetGodRunDetector();
        backgroundManager.resetManager();
        ContractHelper.getInstance().resetManager();
        explosionManager.resetManager();
        friendlyManager.resetManager();
        gameUICreator.resetManager();
        textManager.resetManager();
        playerStats.resetPlayerStats();
        gameState.resetGameState();
        ShopManager.getInstance().resetContents();
        this.bossHealthBars.clear();
        BoonManager.getInstance().resetManager();
        WisdomBallRollManager.getInstance().resetManager();
        ThornsDamageDealer.getInstance().resetThornsDamageDealer();
        this.drawTimer.setDelay(gameState.getDELAY());
        zoningInAlpha = 1.0f;
        zoningOutAlpha = 0.0f;
        lastMenuState = null;
        this.isPlayingDeathMusic = false;
        this.hasExportedLogs = false;
        this.showRelicSelection = false;
        hasChosenRelic = false;
        relicSelectionEnabled = false;
        selectedComponent = null;
        hasResetSave = false;
        BoardManager.getInstance().getShopBoard().updateSelectedDifficultyIcons(); //manually update the last selected difficulties
        BoardManager.getInstance().getDifficultySelectionBoard().updateSelectedDifficultyIcons(); //manually update the last selected difficulties


        WisdomBall.setCurrentBonusChance(0); //manually reset the wisdomball, regardless wether the player had it or not
    }

    private void resetManagersForNextLevel() {
        if (!hasResetManagersForNextLevel) {
            animationManager.resetManager();
            hasChosenRelic = false;
            TwinBossManager.getInstance().resetTwinBossManager();
            enemyManager.resetManager();
            missileManager.resetManager();
            levelManager = LevelManager.getInstance();
            levelManager.clearPlan();
            LevelPreloader.getInstance().clearLevel();
            relicBackgroundCards.clear();
            relicSelectionGrid.clear();
            GameBoardCreator.getInstance().resetRelicShopItems();
            selectedComponentIndex = 0;
            playerManager.resetManager();
            audioManager.resetManager();
            explosionManager.resetManager();
            friendlyManager.resetManager();
            friendlyManager.resetPortals();
            gameUICreator.resetManager();
            textManager.resetManager();
            GodRunDetector.getInstance().resetGodRunDetector();
            this.hasExportedLogs = false;
            selectedComponent = null;
            relicSelectionEnabled = false;

            //reset stuivers best friend if it exists
            if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.Stuivie) != null) {
                StuiversBestFriend stuiversBestFriend = (StuiversBestFriend) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.Stuivie);
                stuiversBestFriend.setHasActivatedThisRound(false);
            }

//            LevelManager.getInstance().setLastSelectedDifficulty(LevelManager.getInstance().getCurrentLevelDifficulty());
//            LevelManager.getInstance().setLastSelectedMiniBossConfig(LevelManager.getInstance().getCurrentMiniBossConfig());

            //These should probably to be refactored into osmething new
            hasResetManagersForNextLevel = true;
        }
    }


    public void setDrawnTimerDelay(int amount) {
        this.drawTimer.setDelay(amount);
    }

    @Override
    public void paintComponent(Graphics g) {
        long loadDrawStart = System.nanoTime();
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create(); // A copy, so the screen scaling doesn't stick to the original graphics context
        DataClass.getInstance().applyScreenScaling(g2d);
        drawObjects(g2d);
        if (gameState.getGameState() == GameStatusEnums.Dying) {
            playerManager.startDyingScene();
        } else if (gameState.getGameState() == GameStatusEnums.Dead) {
            drawEndOfLevelScreen(g2d, false);
        } else if (gameState.getGameState() == GameStatusEnums.Show_Level_Score_Card) {
            drawEndOfLevelScreen(g2d, true);
        } else if (gameState.getGameState() == GameStatusEnums.Transition_To_Next_Stage) {
            drawZoningOut(g2d);
            goToNextLevel();
        } else if (gameState.getGameState() == GameStatusEnums.Zoning_In) {
            drawZoningIn(g2d);
        } else if (gameState.getGameState() == GameStatusEnums.Zoning_Out) {
            drawZoningOut(g2d);
        }

        //Achievement UI moet boven alles getekent worden, dit is een beetje een uitzonderlijke fix
        for (GUIComponent obj : this.floatingIcons) {
            drawImage(g2d, obj);
            obj.setYCoordinate(obj.getYCoordinate() - 1);
        }

        for (BossHealthBar obj : this.bossHealthBars) {
            obj.updateHealthbarLength();
            for (Sprite healthBarComponent : obj.getDrawableComponents()) {
                drawImage(g2d, healthBarComponent);
            }
        }

        ControllerNotices.getInstance().draw(g2d);
        g2d.dispose();

        Toolkit.getDefaultToolkit().sync();
        if (LOG_GameLoadLogger.getInstance().isEnabled()) {
            LOG_GameLoadLogger.getInstance().logDraw(loadDrawStart);
        }
    }

    private void goToNextLevel() {
        if (zoningOutAlpha >= 1) {
            GameStatsTracker.getInstance().recordCompletedLevelForRunScore(); //Before the next level is chosen and the save is made
            gameState.setGameState(GameStatusEnums.Shopping);
            gameState.setStagesCompleted(gameState.getStagesCompleted() + 1);
            gameState.giveEndOfLevelBoost();
            backgroundManager.resetManager();
            zoningInAlpha = 1;
            zoningOutAlpha = 0;
            hasResetManagersForNextLevel = false;

            resetManagersForNextLevel();

            drawTimer.stop();
            ShopManager.getInstance().enterShop(); //Rolls the shop, pays finished contracts, fills the free refreshes and computes the refresh cost, once per shop visit

//            if (PlayerInventory.getInstance().getCashMoney() >= CompoundWealth.mineralUnlockRequirement && PlayerProfileManager.getInstance().getLoadedProfile().getCompoundWealthLevel() < 1) {
//                PlayerProfileManager.getInstance().getLoadedProfile().setCompoundWealthLevel(1);
//                PlayerProfileManager.getInstance().exportCurrentProfile();
//                BoardManager.getInstance().getShopBoard().addGUIAnimation(AchievementUnlockHelper.createUnlockGUIComponent(BoonEnums.COMPOUND_WEALTH.getUnlockImage()));
//                AudioManager.getInstance().addAudio(AudioEnums.AchievementUnlocked);
//            }
            BoonManager.getInstance().activateBoons(BoonActivationEnums.Whenever_Entering_Shop);

            //The boons (Compound Wealth's interest) change the minerals, so the refresh cost and the entry save come after them
            ShopManager.getInstance().calculateRerollCost();
            SaveManager.getInstance().exportCurrentSave();
            BoardManager.getInstance().openShopWindow();

            GameStatsTracker.getInstance().resetStatsForNextRound();

        }
    }

    private void playDeathMusic() {
        audioManager.stopMusicAudio();
        audioManager.getAlarakBarker().playPlayerDeathBark();
        audioManager.playDefaultBackgroundMusicForALevel(MusicTrack.GAME_OVER, true);
    }

    // Draw the game over screen
    private boolean isPlayingDeathMusic = false;
    private boolean hasExportedLogs = false;
    private boolean hasResetSave = false;

    //todo this whole method is unbelievable inefficient and sloppily coded, requires a refactor
    private void drawEndOfLevelScreen(Graphics2D g, boolean hasSurvived) {
        GameStatsTracker gameStatsTracker = GameStatsTracker.getInstance();

        if (!hasExportedLogs && DevTestSettings.exportPerformanceLogs) {
            String stageNumber = String.valueOf(GameState.getInstance().getStagesCompleted());
            PerformanceLoggerManager.getInstance().exportToJson("Stage_" + stageNumber);
            PerformanceLoggerManager.getInstance().reset();
            hasExportedLogs = true;
        }

        if (!hasSurvived && !isPlayingDeathMusic) {
            if (LevelManager.getInstance().isNextLevelTheFinalBossLevel()) {
                FinalBoss.attemptMockingBark();
            } else {
                playDeathMusic();
            }
            isPlayingDeathMusic = true;
        }

        if ((!hasSurvived || GameState.getInstance().isFinalBossDefeated()) && !hasResetSave) {
            LevelManager.getInstance().resetBossUsed();
            SaveManager.getInstance().deleteSaveFile();
            hasResetSave = true;
        }

        //Create font
        Font font = new Font("Monospaced", Font.PLAIN, Math.round(15 * DataClass.getInstance().getResolutionFactor()));
        FontMetrics fm = getFontMetrics(font);
        g.setColor(Color.white);
        g.setFont(font);

        //Draw the background
        GameBoardCreator gameUICreator = GameBoardCreator.getInstance();
        UIObject gameOverCard = gameUICreator.getGameOverCard();
        drawImage(g, gameOverCard);


        //Draw the first column of messages


        int firstRowXCoordinate = Math.round(gameOverCard.getXCoordinate() + (gameOverCard.getWidth() * 0.1f));
        int firstRowYCoordinate = Math.round(gameOverCard.getYCoordinate() + (gameOverCard.getHeight() * 0.3f));
        int messageHeight = 24;
        String msgToDraw = "Enemies killed this level:             " + gameStatsTracker.getEnemiesKilledThisRound();


        if (hasSurvived) {

            if (GameState.getInstance().isFinalBossDefeated()) {
                //show something else, tbd

            } else {
                g.drawString(msgToDraw, firstRowXCoordinate, firstRowYCoordinate);

                firstRowYCoordinate += messageHeight;
                msgToDraw = "Enemies spawned this level:            " + gameStatsTracker.getEnemiesSpawnedThisRound();
                g.drawString(msgToDraw, firstRowXCoordinate, firstRowYCoordinate);

                firstRowYCoordinate += messageHeight;
                msgToDraw = "Enemies missed this level:             " + gameStatsTracker.getAmountOfEnemiesMissedThisRound();
                g.drawString(msgToDraw, firstRowXCoordinate, firstRowYCoordinate);

                firstRowYCoordinate += messageHeight;
                msgToDraw = "Minerals acquired this level:          " + gameStatsTracker.getMineralsGainedThisRound();
                g.drawString(msgToDraw, firstRowXCoordinate, firstRowYCoordinate);
            }

        } else {
            msgToDraw = "Total enemies killed:                  " + gameStatsTracker.getEnemiesKilled();
            g.drawString(msgToDraw, firstRowXCoordinate, firstRowYCoordinate);

            firstRowYCoordinate += messageHeight;
            msgToDraw = "Total enemies spawned:                 " + gameStatsTracker.getEnemiesSpawned();
            g.drawString(msgToDraw, firstRowXCoordinate, firstRowYCoordinate);

            firstRowYCoordinate += messageHeight;
            msgToDraw = "Amount of minerals collected:          " + gameStatsTracker.getMineralsAcquired();
            g.drawString(msgToDraw, firstRowXCoordinate, firstRowYCoordinate);
        }


        //Draw the UIObjects
        UIObject grade = gameUICreator.getGradeSC2iconObject();
        UIObject gradeText = gameUICreator.getGradeTextObject();
        UIObject titleText = gameUICreator.getGameOverCardTitle();


        if (hasSurvived) {
            if (GameState.getInstance().isFinalBossDefeated()) {
                grade.setCenterCoordinates(gameOverCard.getCenterXCoordinate(), gameOverCard.getCenterYCoordinate());
                grade.changeImage(gameStatsTracker.getFinalBossScore());
                grade.setImageDimensions(grade.getWidth() * 2, grade.getHeight() * 2);
                titleText.changeImage(ImageEnums.UIVictory);
                msgToDraw = "You have escaped!";
                int escapedXCoordinate = grade.getXCoordinate() + 10;
                int excapedYCoordinate = grade.getYCoordinate() + Math.round(grade.getHeight() * 1.2f);
                g.drawString(msgToDraw, escapedXCoordinate, excapedYCoordinate);

                msgToDraw = "Total run score: " + gameStatsTracker.getRunScore() + " / " + GameStatsTracker.MAX_RUN_SCORE;
                g.drawString(msgToDraw, escapedXCoordinate, excapedYCoordinate + 20); //todo 20 is temporary placeholder, should be calculated on fontsize
                msgToDraw = "Escape speed score: " + gameStatsTracker.getRunSpeedScore() + "   Kills per level score: " + gameStatsTracker.getRunKillScore() + "   Average level difficulty score: " + gameStatsTracker.getRunRiskScore();
                g.drawString(msgToDraw, escapedXCoordinate, excapedYCoordinate + 40);
            } else {
                grade.changeImage(gameStatsTracker.getGradeImageTypeByCurrentRoundScore());
                titleText.changeImage(ImageEnums.UILevelComplete);
                msgToDraw = "Enemy percentage killed: " + gameStatsTracker.getPercentageOfEnemiesKilledThisRound() + "%";
                int percentageKilledXCoordinate = gradeText.getXCoordinate() + 10;
                int percentageKilledYCoordinate = grade.getYCoordinate() + Math.round(grade.getHeight() * 1.2f);
                g.drawString(msgToDraw, percentageKilledXCoordinate, percentageKilledYCoordinate);
            }

        } else {
            ImageEnums randomGameOverPeepo = gameUICreator.getRandomGameOverPeepo();
            if (!grade.getImageEnum().equals(randomGameOverPeepo)) {
                int oldXCenter = grade.getCenterXCoordinate();
                int oldYCenter = grade.getCenterYCoordinate();
                grade.changeImage(randomGameOverPeepo);
                grade.setImageDimensions(112, 112);
                grade.rotateImage(Direction.LEFT);
                grade.setCenterCoordinates(oldXCenter, oldYCenter);
            }

            if (!titleText.getImageEnum().equals(ImageEnums.UIYouDied)) {
                int oldXCenter = titleText.getCenterXCoordinate();
                int oldYCenter = titleText.getCenterYCoordinate();
                titleText.changeImage(ImageEnums.UIYouDied);
                titleText.setCenterCoordinates(oldXCenter, oldYCenter);
            }

        }
        drawImage(g, grade);

        if (!GameState.getInstance().isFinalBossDefeated()) {
            drawImage(g, gradeText);
        }
        drawImage(g, titleText);


        //Draw the next level/main menu instructions
        msgToDraw = "Press any key to continue";
        int goNextYCoordinate = Math.round(gameOverCard.getYCoordinate() + (gameOverCard.getHeight() * 0.9f));
        g.drawString(msgToDraw, firstRowXCoordinate, goNextYCoordinate);

        //Reset the drawTimer delay to the regular speed because slow-mo death animation slows it
        drawTimer.setDelay(gameState.getDELAY());
    }

    private void drawZoningIn(Graphics2D g2d) {
        if (zoningInAlpha <= 0) {
            return;
        }
        // Set color to black with the current alpha
        g2d.setColor(new Color(0, 0, 0, zoningInAlpha));

        // Draw a rectangle covering the whole screen
        g2d.fillRect(0, 0, data.getWindowWidth(), data.getWindowHeight() + 5);

        // Decrease alpha for next time
        zoningInAlpha -= 0.02f; // Adjust this value to control the speed of the fade
    }

    private void drawZoningOut(Graphics2D g2d) {
        // If the black screen is already fully opaque, just return
        if (zoningOutAlpha >= 1) {
            return;
        }

        // Set color to black with the current alpha
        g2d.setColor(new Color(0, 0, 0, zoningOutAlpha));

        // Draw a rectangle covering the whole screen
        g2d.fillRect(0, 0, data.getWindowWidth(), data.getWindowHeight() + 5);

        // Increase alpha for next time
        zoningOutAlpha += 0.02f; // Adjust this value to control the speed of the fade
    }

    private void drawObjects(Graphics2D g) {
        double start = System.currentTimeMillis();
        // Draws all background objects
        for (BackgroundObject bgObject : backgroundManager.getAllBGO()) {
            drawImage(g, bgObject);
        }

        for (SpaceShipReviver reviver : PlayerManager.getInstance().getSpaceShipReviverList()) {
            drawCircle(g, Math.round(reviver.getReviveRadius() * reviver.getCharge()), reviver.getSpaceShip().getCenterXCoordinate(), reviver.getSpaceShip().getCenterYCoordinate(), Color.GREEN, 1, false);
            drawCircle(g, reviver.getReviveRadius(), reviver.getSpaceShip().getCenterXCoordinate(), reviver.getSpaceShip().getCenterYCoordinate(), Color.GREEN, reviver.getCharge() * reviver.getMaxAlphaTransparancy(), true);
        }

        for (LaserbeamIndicator laserbeamIndicator : missileManager.getLaserbeamIndicators()) {
            Color originalColor = g.getColor(); // store the original color
            Color color = new Color(1, 0, 0, 0.75f); //Red and slightly transparant
            g.setColor(color);
            g.drawLine(laserbeamIndicator.getStartingXCoordinate(), laserbeamIndicator.getStartingYCoordinate(), laserbeamIndicator.getEndingXCoordinate(), laserbeamIndicator.getEndingYCoordinate());
            g.setColor(originalColor);
        }

        for (Laserbeam laserbeam : missileManager.getLaserbeams()) {
            if (laserbeam.getLaserBodies() != null) {
                for (SpriteAnimation laserbeamBodyAnim : laserbeam.getLaserBodies()) {
                    drawAnimation(g, laserbeamBodyAnim);
                }
            }
        }

        // Draws lower level animations
        for (SpriteAnimation animation : animationManager.getLowerAnimations()) {
            drawAnimation(g, animation);
        }

        drawSpecialAttacks(VisualLayer.Lower, g);

        for (Missile missile : missileManager.getMissiles()) {
            if (missile.isVisible()) {
                if (missile.getAnimation() != null) {
                    drawAnimation(g, missile.getAnimation());
                } else {
                    drawImage(g, missile);
                }

                if (missile.isShowHealthBar())
                    drawHealthBars(g, missile);
            }
        }


        // Draw enemies
        for (Enemy enemy : enemyManager.getEnemies()) {
            if (enemy.isVisible()) {
                if (enemy.getAnimation() != null) {
                    drawAnimation(g, enemy.getAnimation());
                } else {
                    drawImage(g, enemy);
                }

                if (enemy.isShowHealthBar())
                    drawHealthBars(g, enemy);
            }
        }

        for (Drone drone : friendlyManager.getDrones()) {
            if (drone.isVisible()) {
                drawAnimation(g, drone.getAnimation());

                if (drone.isShowHealthBar()) {
                    drawHealthBars(g, drone);
                }
            }
        }

        for (PlaceholderDrone placeholderDrone : friendlyManager.getFriendlyStations()) {
            if (placeholderDrone.isVisible()) {
                drawImage(g, placeholderDrone); //doesnt have an animation (yet?)

                if (placeholderDrone.isShowHealthBar()) {
                    drawHealthBars(g, placeholderDrone);
                }
            }
        }

        for (SpaceShip spaceShip : playerManager.getAllSpaceShips()) {
            if (spaceShip.isVisible()) {
                if (spaceShip.getAnimation() != null) {
                    drawAnimation(g, spaceShip.getAnimation());
                } else {
                    drawImage(g, spaceShip);
                }
                drawPlayerSpecialAttackBar(g, spaceShip);
                drawPlayerSpecialBar(g, spaceShip);
            }
        }

        drawSpecialAttacks(VisualLayer.Upper, g);

        // Draws higher level animations
        for (SpriteAnimation animation : animationManager.getUpperAnimations()) {
            drawAnimation(g, animation);
        }

        Font originalTextFont = g.getFont();
        Color originalTextColor = g.getColor();
        Composite originalTextComposite = g.getComposite();
        int lastOnScreenTextSize = -1;
        for (OnScreenText text : textManager.getOnScreenTexts()) {
            if (text.getFontSize() != lastOnScreenTextSize) {
                lastOnScreenTextSize = text.getFontSize();
                g.setFont(onScreenTextFonts.computeIfAbsent(lastOnScreenTextSize, size -> new Font("Helvetica", Font.PLAIN, size)));
            }
            drawOnScreenText(g, text);
        }
        g.setFont(originalTextFont);
        g.setColor(originalTextColor);
        g.setComposite(originalTextComposite);

        drawLowHealthPlayerOverlay(g);

        //seperate loop at the end since the ordering of the drawing matters, healthbar should be on top of everything so its always visible
        for (SpaceShip spaceShip : PlayerManager.getInstance().getAllSpaceShips()) {
            drawHealthbarsAtSpaceship(g, spaceShip);
        }

        drawSongProgressBar(g);

        if (gameUICreator.getDifficultyWings() != null) {
            drawImage(g, gameUICreator.getDifficultyWings());
        }

        if (showRelicSelection) {
            for (int i = 0; i < this.relicBackgroundCards.size(); i++) {
                drawGUIComponent(g, this.relicBackgroundCards.get(i));
                drawGUIComponent(g, this.relicSelectionGrid.get(i));
                drawDescriptionInfo(g, this.relicSelectionGrid.get(i), this.relicBackgroundCards.get(i));
            }
            drawGUIComponent(g, chooseOne);
            drawGUIComponent(g, cursor);
        }

        if (gameState.getGameState().equals(GameStatusEnums.Paused)) {
            if (SettingsWindow.getInstance().isOpen()) {
                for (GUIComponent component : SettingsWindow.getInstance().getComponents()) {
                    drawGUIComponent(g, component);
                }
            } else {
                for (GUIComponent component : openWindow.getComponents()) {
                    drawGUIComponent(g, component);
                }
            }
        }


        double end = System.currentTimeMillis();
        this.performanceLogger.logMetric("Draw Objects", end - start);
    }


    public void drawCircle(Graphics2D g2d, int size, int centerX, int centerY, Color color, float alpha, boolean fill) {
        // Save original composite
        Composite originalComposite = g2d.getComposite();

        // Set transparency
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Set color
        g2d.setColor(color);

        // Draw filled circle (use drawOval for outline only)
        if (fill) {
            g2d.fillOval(centerX - size / 2, centerY - size / 2, size, size);
        } else {
            g2d.drawOval(centerX - size / 2, centerY - size / 2, size, size);
        }

        // Restore original composite
        g2d.setComposite(originalComposite);
    }

    private void drawLowHealthPlayerOverlay(Graphics2D g) {

        SpaceShip player = PlayerManager.getInstance().getAllSpaceShips().stream()
                .min(Comparator.comparing(SpaceShip::getCurrentHitpoints))
                .orElse(null);

        if (player == null) {
            return; // No players exist
        }

        float playerMaxHealth = player.getMaxHitPoints();
        float playerMaxShields = player.getMaxShieldPoints();

        float maxTotalHitpoints = playerMaxHealth + playerMaxShields;
        float currentTotalHitpoints = player.getCurrentHitpoints() + player.getCurrentShieldPoints();

        if (playerMaxHealth <= 0) {
            return; //something broke
        }

        if (currentTotalHitpoints <= maxTotalHitpoints * 0.4f) {

            float minHealthThreshold = maxTotalHitpoints * 0.01f;
            float maxHealthThreshold = maxTotalHitpoints * 0.8f;

            float clampedHitpoints = Math.max(minHealthThreshold, Math.min(currentTotalHitpoints, maxHealthThreshold));

            float transparencyRange = 0.75f;
            float newTransparancyAlpha = transparencyRange * (1 - (clampedHitpoints - minHealthThreshold) / (maxHealthThreshold - minHealthThreshold));

            UIObject damageOverlay = this.gameUICreator.getDamageOverlay();
            damageOverlay.setTransparancyAlpha(false, newTransparancyAlpha, 0);
            drawImage(g, damageOverlay);
        }
    }

    //Helper method to centralize drawing of special attacks
    private void drawSpecialAttacks(VisualLayer visualLayer, Graphics2D g2d) {
        for (SpecialAttack specialAttack : missileManager.getSpecialAttacksByAnimationLayer(visualLayer)) {
            if (specialAttack.isVisible()) {
                if (specialAttack.getAnimation() != null) {
                    drawAnimation(g2d, specialAttack.getAnimation());
                } else {
                    drawImage(g2d, specialAttack);
                }
            }
        }

    }

    private static AlphaComposite[] createOnScreenTextComposites() {
        AlphaComposite[] composites = new AlphaComposite[101];
        for (int i = 0; i < composites.length; i++) {
            composites[i] = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, i / 100f);
        }
        return composites;
    }

    private void drawOnScreenText(Graphics2D g, OnScreenText text) {
        // Ensure that transparency value is within the appropriate bounds.
        float transparency = Math.max(0, Math.min(1, text.getTransparencyValue()));

        // Set the text color and draw the fade through a cached composite, so no Color is created per text.
        g.setColor(text.getColor());
        g.setComposite(onScreenTextComposites[Math.round(transparency * 100)]);
        // Draw the text at the current coordinates.
        g.drawString(text.getText(), text.getXCoordinate(), text.getYCoordinate());

        // Update the Y coordinate of the text to make it scroll upwards.
        text.setYCoordinate(text.getYCoordinate() - 1);

        // Decrease the transparency for the next draw
        text.setTransparency(transparency - text.getTransparancyStepSize()); // decrease transparency
    }

    private void drawImage(Graphics2D g, Sprite sprite) {
        if (sprite.getImage() != null && sprite.isVisible()) {
            // Save the original composite
            Composite originalComposite = g.getComposite();

            // Set the alpha composite
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, sprite.getTransparancyAlpha()));

            // Draw the image
            RotationGeometry.Geometry geometry = sprite.getDrawGeometry();
            if (geometry != null) {
                drawRotated(g, sprite.getImage(), geometry, sprite.getXCoordinate(), sprite.getYCoordinate());
            } else {
                g.drawImage(sprite.getImage(), sprite.getXCoordinate(), sprite.getYCoordinate(), this);
            }

            // Reset to the original composite
            g.setComposite(originalComposite);
        }
    }

    private void drawGUIComponent(Graphics2D g, GUIComponent component) {
        if (component.getImage() != null) {
            //todo dit is een aparte methode omdat de displayonly guicomponenten een transparante value hebben van 0, dus het verschil met drawimage is dat er geen transparantie over de graphics gezet word
            g.drawImage(component.getImage(), component.getXCoordinate(), component.getYCoordinate(), this);
        }
    }


    private void drawAnimation(Graphics2D g, SpriteAnimation animation) {
        if (animation.getCurrentFrameImage(false) != null && animation.isVisible()) {
            // Save the original composite
            Composite originalComposite = g.getComposite();
            // Set the alpha composite
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, animation.getTransparancyAlpha()));

            BufferedImage frameImage = animation.getCurrentFrameImage(true);
            RotationGeometry.Geometry geometry = animation.getDrawnGeometry(); // Read after the call, which sets it for the frame drawn
            if (geometry != null) {
                drawRotated(g, frameImage, geometry, animation.getXCoordinate(), animation.getYCoordinate());
            } else {
                g.drawImage(frameImage, animation.getXCoordinate(), animation.getYCoordinate(),
                        this);
            }

            // Reset to the original composite
            g.setComposite(originalComposite);
        }
    }

    // Draws the unrotated picture through the geometry's transform, nearest neighbour like the rotated copy
    private void drawRotated(Graphics2D g, BufferedImage base, RotationGeometry.Geometry geometry, int x, int y) {
        if (base == null) {
            return;
        }
        RenderingHints oldHints = (RenderingHints) g.getRenderingHints();
        AffineTransform saved = g.getTransform();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.translate(x, y);
            g.drawImage(base, geometry.transform, this);
        } finally {
            g.setTransform(saved);
            g.setRenderingHints(oldHints);
        }
    }

    // Primitive healthbar generator for enemies
    private void drawHealthBars(Graphics2D g, GameObject gameobject) {
        float factor = gameobject.getCurrentHitpoints() / gameobject.getMaxHitPoints();
        int actualAmount = (int) Math.round(gameobject.getHeight() * factor);

        g.setColor(Color.RED);
        g.fillRect((gameobject.getXCoordinate() + gameobject.getWidth() + 10), gameobject.getYCoordinate(), 2, gameobject.getHeight());
        g.setColor(Color.GREEN);
        g.fillRect((gameobject.getXCoordinate() + gameobject.getWidth() + 10), gameobject.getYCoordinate(), 2, actualAmount);
    }

    private void drawPlayerSpecialAttackBar(Graphics2D g, SpaceShip player) {
        SecondaryPlayerGun gun = player.getSecondaryGun();
        int charges = gun.getSpecialAttackCharges();

        // Draw the cooldown progress bar only if there are no charges
        double remainingSeconds = gun.getSecondsUntilNextAttackCharge();
        double totalCooldown = playerStats.getSpecialAttackCooldown();
        float percentage = (float) (1.0 - remainingSeconds / totalCooldown); // Properly compute the fill percentage

        int playerHeight = player.getHeight();
        if (playerHeight <= 40) {
            playerHeight = 40; // Minimum height for the bar
        }
        int actualAmount = Math.round(playerHeight * percentage);

        // Save the original composite to restore after drawing
        if (playerHeight == actualAmount) {
            return; //dont draw
        }
        Composite originalComposite = g.getComposite();
        g.setColor(new Color(110, 69, 1));
        g.fillRect(
                (player.getXCoordinate() - Math.max(10, Math.round(player.getWidth() * 0.125f))),
                player.getYCoordinate(),
                3,
                playerHeight
        );

        // Draw the filled portion of the bar with slightly less transparency
        g.setColor(Color.YELLOW);
        g.fillRect(
                (player.getXCoordinate() - Math.max(10, Math.round(player.getWidth() * 0.125f))),
                player.getYCoordinate(),
                3,
                actualAmount
        );

        // Restore the original composite
        g.setComposite(originalComposite);
    }

    private void drawPlayerSpecialBar(Graphics2D g, SpaceShip player) {
        float currentValue = player.getPrimaryGun().getOrangeBarCurrentValue(player);
        float maxValue = player.getPrimaryGun().getOrangeBarMaxValue(player);

        if (currentValue < 0 || maxValue < 0) {
            return; // Don't draw
        }

        int playerHeight = player.getHeight();
        if (playerHeight <= 40) {
            playerHeight = 40; // Minimum height for the bar
        }
        int actualAmount = Math.round(playerHeight * currentValue / maxValue);

        // Save the original composite to restore after drawing
        Composite originalComposite = g.getComposite();

        // Draw the background bar with some transparency
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f)); // 50% transparent
        g.setColor(new Color(110, 69, 1));
        g.fillRect(
                (player.getXCoordinate() - Math.max(15, Math.round(player.getWidth() * 0.15f))),
                player.getYCoordinate(),
                3,
                playerHeight
        );

        // Draw the filled portion of the bar with slightly less transparency
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f)); // 80% opaque
        g.setColor(Color.ORANGE);
        g.fillRect(
                (player.getXCoordinate() - Math.max(15, Math.round(player.getWidth() * 0.15f))),
                player.getYCoordinate(),
                3,
                actualAmount
        );

        // Restore the original composite
        g.setComposite(originalComposite);
    }

    private void drawCurrentAmountOFMinerals(Graphics2D g) {
        UIObject mineralIcon = GameBoardCreator.getInstance().getMineralIcon();
        drawImage(g, mineralIcon);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Helvetica", Font.BOLD, 11));
        g.drawString("" + Math.round(PlayerInventory.getInstance().getCashMoney()),
                mineralIcon.getXCoordinate(),
                mineralIcon.getYCoordinate() + mineralIcon.getHeight() - 3);
    }


    @Deprecated
    private void drawPlayerHealthBars(Graphics2D g, SpaceShip player) {
        float playerHealth = player.getCurrentHitpoints();
        float playerMaxHealth = playerStats.getMaxHitPoints();
        UIObject healthFrame = gameUICreator.getHealthFrame();
        UIObject healthBar = gameUICreator.getHealthBar();

        GameBoardCreator gameUICreator = GameBoardCreator.getInstance();
        int healthBarWidth = gameUICreator.calculateHealthbarWidth(playerHealth, playerMaxHealth);
        if (healthBarWidth > healthFrame.getWidth()) {
            healthBarWidth = healthFrame.getWidth();
        }

        healthBar.resizeToDimensions(healthBarWidth, healthBar.getHeight());
        drawImage(g, healthBar);
        drawImage(g, healthFrame);
        g.setColor(Color.white);
        g.drawString("" + Math.round(playerHealth) + " / " + Math.round(playerMaxHealth),
                healthBar.getXCoordinate() + gameUICreator.getHealthBarWidth() * 0.35f,
                healthBar.getYCoordinate() + gameUICreator.getHealthBarHeight() * 0.85f);


        float playerShields = player.getCurrentShieldPoints();
        float playerMaxShields = playerStats.getMaxShieldHitPoints();
        UIObject shieldFrame = this.gameUICreator.getShieldFrame();
        UIObject shieldBar = this.gameUICreator.getShieldBar();

        int shieldBarWidth = gameUICreator.calculateHealthbarWidth(playerShields, playerMaxShields);
        if (shieldBarWidth > shieldFrame.getWidth()) {
            shieldBarWidth = shieldFrame.getWidth();
        }

        shieldBar.resizeToDimensions(shieldBarWidth, shieldBar.getHeight());
        drawImage(g, shieldBar);

        if (playerShields > playerMaxShields) {
            UIObject overloadingShieldBar = this.gameUICreator.getOverloadingShieldBar();

            int overloadingShieldBarWidth = gameUICreator.calculateHealthbarWidth(playerShields - playerMaxShields, playerMaxShields);
            if (overloadingShieldBarWidth > shieldFrame.getWidth()) {
                overloadingShieldBarWidth = shieldFrame.getWidth();
            }
            overloadingShieldBar.resizeToDimensions(overloadingShieldBarWidth, overloadingShieldBar.getHeight());
            drawImage(g, overloadingShieldBar);
        }

        float maxTotalHitpoints = playerMaxHealth + playerMaxShields;
        float currentTotalHitpoints = playerHealth + playerShields;

        if (currentTotalHitpoints <= maxTotalHitpoints * 0.35f) {

            float minHealthThreshold = maxTotalHitpoints * 0.01f;
            float maxHealthThreshold = maxTotalHitpoints * 0.8f;

            float clampedHitpoints = Math.max(minHealthThreshold, Math.min(currentTotalHitpoints, maxHealthThreshold));

            float transparencyRange = 0.75f;
            float newTransparancyAlpha = transparencyRange * (1 - (clampedHitpoints - minHealthThreshold) / (maxHealthThreshold - minHealthThreshold));

            UIObject damageOverlay = this.gameUICreator.getDamageOverlay();
            damageOverlay.setTransparancyAlpha(false, newTransparancyAlpha, 0);
            drawImage(g, damageOverlay);
        }

        g.drawString("" + Math.round(playerShields) + " / " + Math.round(playerMaxShields),
                shieldBar.getXCoordinate() + gameUICreator.getHealthBarWidth() * 0.35f,
                shieldBar.getYCoordinate() + gameUICreator.getHealthBarHeight() * 0.85f);

        drawImage(g, shieldFrame);

    }

    private void drawHealthbarsAtSpaceship(Graphics2D g, SpaceShip player) {
        float playerShields = player.getCurrentShieldPoints();
        float playerMaxShields = playerStats.getMaxShieldHitPoints();
        float playerHealth = player.getCurrentHitpoints();
        float playerMaxHealth = playerStats.getMaxHitPoints();

        //Lines at the player (Health and Shields)
        float factor = playerHealth / playerMaxHealth;
        int actualAmount = Math.round(player.getWidth() * factor);

        // Save the original composite
        Composite originalComposite = g.getComposite();

        // Draw the red background for health with transparency
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f)); // 50% opacity
        g.setColor(Color.RED);
        g.fillRect(player.getXCoordinate(), player.getYCoordinate() + (player.getHeight() + 3), player.getWidth(), 3);

        // Draw the green filled part of the health bar with transparency
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f)); // 80% opacity
        g.setColor(Color.GREEN);
        g.fillRect(player.getXCoordinate(), player.getYCoordinate() + (player.getHeight() + 3), actualAmount, 3);

        // Reset for shield bars
        if (!PlayerStats.getInstance().getPlayerClass().equals(PlayerClass.Mutalisk)) {
            factor = playerShields / playerMaxShields;
            if (factor > 1) {
                factor = 1;
            }
            actualAmount = Math.round(player.getWidth() * factor);

            // Draw the blue background for shields with transparency
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f)); // 50% opacity
            g.setColor(Color.BLUE);
            g.fillRect(player.getXCoordinate(), player.getYCoordinate() + (player.getHeight() + 7), player.getWidth(), 3);

            // Draw the cyan filled part of the shield bar with transparency
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f)); // 80% opacity
            g.setColor(Color.CYAN);
            g.fillRect(player.getXCoordinate(), player.getYCoordinate() + (player.getHeight() + 7), actualAmount, 3);

            if (playerShields > playerMaxShields) {
                float overloadingFactor = (playerShields - playerMaxShields) / playerMaxShields;
                int overloadingAmount = Math.round(player.getWidth() * overloadingFactor);

                // Set the color to orange and draw the overload bar
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
                g.setColor(Color.ORANGE);
                g.fillRect(player.getXCoordinate(), player.getYCoordinate() + (player.getHeight() + 7), overloadingAmount, 3);
            }
        }

        // Restore the original composite
        g.setComposite(originalComposite);
    }


    private void drawSongProgressBar(Graphics2D g) {
        if (GameState.getInstance().getCurrentLevelProgression() < 0 && AudioManager.getInstance().getPredictedEndGameSeconds() - GameState.getInstance().getLevelStartTime() < 0) {
            //If these values don't make sense, don't attempt to draw the bar
            return;
        }

        UIObject progressBar = gameUICreator.getProgressBarFrame();
        UIObject progressBarFilling = gameUICreator.getProgressBarFilling();
        UIObject spaceShipIndicator = gameUICreator.getProgressBarSpaceShipIndicator();

        if (!LevelManager.getInstance().getLevelType().equals(LevelTypes.Boss)) {
            // Calculate the width of the progress bar filling based on the current position of the song
            int progressBarWidth = GameBoardCreator.getInstance().calculateProgressBarFillingWidth(GameState.getInstance().getCurrentLevelProgression(), AudioManager.getInstance().getPredictedEndGameSeconds() - GameState.getInstance().getLevelStartTime());

            // Resize the progress bar filling
            progressBarFilling.resizeToDimensions(progressBarWidth, progressBarFilling.getHeight());

            // Place the spaceship indicator at the edge of the filling
            spaceShipIndicator.setXCoordinate((progressBarFilling.getXCoordinate() + progressBarFilling.getWidth()) - spaceShipIndicator.getWidth());


            // Draw the progress bar components
            drawImage(g, progressBar);
            drawImage(g, progressBarFilling);
            drawImage(g, spaceShipIndicator);
        }
    }

    private void drawSpecialAttackFrame(Graphics2D g, SpaceShip spaceship) {
        drawImage(g, gameUICreator.getSpecialAttackFrame());
        SecondaryPlayerGun gun = spaceship.getSecondaryGun();
        int charges = gun.getSpecialAttackCharges();

        if (charges > 0) {
            drawAnimation(g, gameUICreator.getSpecialAttackHighlight());
        }

        // Draw the cooldown progress bar only if there are no charges
        double remainingSeconds = gun.getSecondsUntilNextAttackCharge();
        double totalCooldown = playerStats.getSpecialAttackCooldown();
        float percentage = (float) (1.0 - remainingSeconds / totalCooldown); // Properly compute the fill percentage

        if (percentage <= 0.99) {
            int barWidth = (int) (gameUICreator.getSpecialAttackFrame().getWidth() * percentage);

            // Draw the cooldown progress bar
            g.setColor(new Color(160, 160, 160, 160)); // Semi-transparent gray
            g.fillRect(gameUICreator.getSpecialAttackFrame().getXCoordinate(),
                    gameUICreator.getSpecialAttackFrame().getYCoordinate(), barWidth,
                    gameUICreator.getSpecialAttackFrame().getHeight());
        }

        if (charges > 1) {
            g.setColor(Color.green);
            g.setFont(new Font("Helvetica", Font.PLAIN, 24));
            g.drawString(String.valueOf(charges),
                    gameUICreator.getSpecialAttackFrame().getCenterXCoordinate(),
                    gameUICreator.getSpecialAttackFrame().getCenterYCoordinate()
            );

        }
    }


    // Called on every action/input. Essentially the infinite loop that plays the game
    public void actionPerformed(ActionEvent e) {
        LOG_GameLoadLogger gameLoadLogger = LOG_GameLoadLogger.getInstance();
        long loadTickStart = gameLoadLogger.isEnabled() ? gameLoadLogger.startTick() : 0;
        try {
            if (gameState.getGameState() == GameStatusEnums.Zoning_In) {
                if (this.zoningInAlpha <= 0.05) {
                    levelManager.startLevel();
                    zoningInAlpha = 1.0f;
                }
            }

            if (gameState.getGameState() != GameStatusEnums.Dead && gameState.getGameState() != GameStatusEnums.Paused) {
                PerformanceLoggerManager.logUpdateGameTick(playerManager.getPerformanceLogger(), playerManager::updateGameTick);
                PerformanceLoggerManager.logUpdateGameTick(InteractableManager.getInstance().getPerformanceLogger(), InteractableManager.getInstance()::updateGameTick);
                PerformanceLoggerManager.logUpdateGameTick(missileManager.getPerformanceLogger(), missileManager::updateGameTick);
                PerformanceLoggerManager.logUpdateGameTick(enemyManager.getPerformanceLogger(), enemyManager::updateGameTick);
                PerformanceLoggerManager.logUpdateGameTick(levelManager.getPerformanceLogger(), levelManager::updateGameTick);
                PerformanceLoggerManager.logUpdateGameTick(animationManager.getPerformanceLogger(), animationManager::updateGameTick);
                PerformanceLoggerManager.logUpdateGameTick(backgroundManager.getPerformanceLogger(), backgroundManager::updateGameTick);
                PerformanceLoggerManager.logUpdateGameTick(audioDatabase.getPerformanceLogger(), audioDatabase::updateGameTick);
                PerformanceLoggerManager.logUpdateGameTick(explosionManager.getPerformanceLogger(), explosionManager::updateGametick);
                PerformanceLoggerManager.logUpdateGameTick(friendlyManager.getPerformanceLogger(), friendlyManager::updateGameTick);
                PerformanceLoggerManager.logUpdateGameTick(ThornsDamageDealer.getInstance().getPerformanceLogger(), ThornsDamageDealer.getInstance()::updateGameTick);
                PerformanceLoggerManager.logUpdateGameTick(DirectorManager.getInstance().getPerformanceLogger(), DirectorManager.getInstance()::updateGameTick);
                gameState.addGameTicks(1);
            }

            if (GameState.getInstance().getGameState() == GameStatusEnums.Level_Finished && !hasChosenRelic) {
                if (shouldShowRelicSelection()) {
                    showRelicSelection();
                }
            }

            executeControllerInput();

            if (lastKnownState == null || lastKnownState != gameState.getGameState()) {
                lastKnownState = gameState.getGameState();
                System.out.println("Last known gamestate: " + lastKnownState);
            }
            if (gameLoadLogger.isEnabled()) {
                gameLoadLogger.endTick(loadTickStart);
            }
            repaint(0, 0, DataClass.getInstance().getScreenWidth(), DataClass.getInstance().getScreenHeight() + 5);
        } catch (Exception ex) {
            try {
                java.io.FileWriter fw = new java.io.FileWriter("error_log.txt", true);
                java.io.PrintWriter pw = new java.io.PrintWriter(fw);
                pw.println("=== Error at " + java.time.LocalDateTime.now() + " ===");
                ex.printStackTrace(pw);
                pw.println();
                pw.close();
            } catch (java.io.IOException exe) {
                exe.printStackTrace();
            }
            ex.printStackTrace();
            System.exit(1);
        }
    }

    public Timer getTimer() {
        return drawTimer;
    }


    // Required to read key presses
    private class KeyboardListener extends KeyAdapter {
        @Override
        public void keyReleased(KeyEvent e) {
            SpaceShip spaceShip = findSeatOneSpaceShip();

            if (spaceShip != null) { //seat 1 has no ship when its player died or joined after the level started; the pause key below still works
                spaceShip.keyReleased(e);
            }

            if (e.getKeyCode() == KeyEvent.VK_P) { //Pause can not be rebound
                GameStatusEnums currentState = gameState.getGameState();
                if (currentState.equals(GameStatusEnums.Playing) || currentState.equals(GameStatusEnums.Level_Finished)) {
                    pauseGame(currentState);
                } else if (gameState.getGameState().equals(GameStatusEnums.Paused)) {
                    pauseKeyWhilePaused();
                }
            }

        }

        @Override
        public void keyPressed(KeyEvent e) {
            if (boardManager == null) {
                boardManager = BoardManager.getInstance();
            }

            controllerManager.keyboardUsed(); //Marks seat 1 as played by the keyboard; before the paused return so P after a disconnect pause counts

            if (gameState.getGameState() == GameStatusEnums.Paused) {
                return; //We only want to listen to unpause commands in keyrelease
            }

            if (gameState.getGameState() == GameStatusEnums.SelectingRelic || gameState.getGameState() == GameStatusEnums.Show_Level_Score_Card) {
                //MenuInput reads the keys on these screens; the ship does not get them
            } else {
                SpaceShip spaceShip = findSeatOneSpaceShip();

                if (spaceShip == null) { //seat 1 has no ship when its player died or joined after the level started
                    return;
                }
                spaceShip.keyPressed(e);
            }
        }
    }

    // The ship of seat 1, the one the keyboard steers. Dead ships leave the list, so the list index is not the seat.
    private SpaceShip findSeatOneSpaceShip() {
        for (SpaceShip spaceShip : playerManager.getAllSpaceShips()) {
            if (spaceShip != null && spaceShip.getSeat() != null && spaceShip.getSeat().getNumber() == 1) {
                return spaceShip;
            }
        }
        return null;
    }

    private void navigateLeft() {
        selectedComponentIndex--;
        if (selectedComponentIndex < 0) {
            selectedComponentIndex = relicSelectionGrid.size() - 1;
        }
        selectedComponent = relicSelectionGrid.get(selectedComponentIndex);
        cursor.setXCoordinate(selectedComponent.getXCoordinate() - cursor.getWidth());
        cursor.setCenterYCoordinate(selectedComponent.getCenterYCoordinate());
    }

    private void navigateRight() {
        selectedComponentIndex++;
        if (selectedComponentIndex >= relicSelectionGrid.size()) {
            selectedComponentIndex = 0;
        }
        selectedComponent = relicSelectionGrid.get(selectedComponentIndex);
        cursor.setXCoordinate(selectedComponent.getXCoordinate() - cursor.getWidth());
        cursor.setCenterYCoordinate(selectedComponent.getCenterYCoordinate());
    }

    private GameStatusEnums stateBeforePause = GameStatusEnums.Playing; //So a pause during the portal phase resumes there, not in Playing

    //The one place that pauses: the state and the audio. The press that paused must not act in the pause window, hence startScreen()
    private void pauseGame(GameStatusEnums stateToReturnTo) {
        stateBeforePause = stateToReturnTo;
        gameState.setGameState(GameStatusEnums.Paused);
        audioManager.pauseAllAudio();
        openWindow = pauseWindow;
        SettingsWindow.getInstance().closeSilently();
        pauseWindow.selectFirstOption();
        MenuInput.getInstance().startScreen();
    }

    //The one place that resumes; does nothing unless the game is paused
    public void resumeGame() {
        if (gameState.getGameState() != GameStatusEnums.Paused) {
            return;
        }
        openWindow = pauseWindow; //Closes the exit run question too
        SettingsWindow.getInstance().closeSilently(); //And the settings page
        gameState.setGameState(stateBeforePause);
        audioManager.resumeAllAudio();
    }

    //Shows the exit run question over the paused game, NO selected first so a double press does not leave the run
    public void openExitRunQuestion() {
        openWindow = exitRunQuestion;
        exitRunQuestion.selectOption(1);
        MenuInput.getInstance().startScreen();
    }

    //Back to the pause window with EXIT RUN selected
    public void closeExitRunQuestion() {
        openWindow = pauseWindow;
        pauseWindow.selectOption(2);
        MenuInput.getInstance().startScreen();
    }

    //P and the Menu button while paused: with unsaved settings they ask what to do with them first
    private void pauseKeyWhilePaused() {
        if (SettingsWindow.getInstance().isOpen() && SettingsWindow.getInstance().askBeforeLeaving()) {
            return; //The page asks about unsaved settings first; the player answers the question
        }
        resumeGame();
    }

    //Shows the settings page over the paused game; when it closes, back to the pause window with SETTINGS selected
    public void openSettings() {
        SettingsWindow.getInstance().open(() -> {
            openWindow = pauseWindow;
            pauseWindow.selectOption(1);
            MenuInput.getInstance().startScreen();
        });
    }

    //Leaves the run for the main menu like the game over screen does, but keeps the save so CONTINUE RUN restarts the level that was left
    public void exitRun() {
        resumeGame(); //Clears the paused flag of the clips, which stopping them does not
        boardManager.initMainMenu();
        audioManager.stopExternalMusicPlayer(); //Game over stops Apple Music or Spotify too; resuming above started it again
        GameStatsTracker.getInstance().resetGameStatsTracker();
        LevelManager.getInstance().resetBossUsed();
        drawTimer.stop();
    }

    private boolean isAnyLivingShipControlled() {
        for (SpaceShip spaceShip : playerManager.getAllSpaceShips()) {
            if (spaceShip.getSeat().hasController()) {
                return true;
            }
        }
        return false;
    }

    public void executeControllerInput() {
        if (boardManager == null) {
            boardManager = BoardManager.getInstance();
        }

        //Disconnect pause: no living ship has a controller (or seat 1's keyboard), so nobody can play.
        //Also while flying to the portal. Menu or P resumes it, joining does not.
        GameStatusEnums currentState = gameState.getGameState();
        if ((currentState == GameStatusEnums.Playing || currentState == GameStatusEnums.Level_Finished) && !isAnyLivingShipControlled()) {
            pauseGame(currentState);
        }

        if (!controllerManager.getControllerInputReaders().isEmpty()) { //if there are connected controllers, read their input
            //Pause or unpause
            if (controllerManager.isPausePressed()) {
                GameStatusEnums stateNow = gameState.getGameState(); //Read again, the disconnect pause above may have changed it
                if (stateNow.equals(GameStatusEnums.Playing) || stateNow.equals(GameStatusEnums.Level_Finished)) {
                    pauseGame(stateNow);
                } else if (stateNow.equals(GameStatusEnums.Paused)) {
                    pauseKeyWhilePaused();
                }
            }
        }

        //The pause window takes its input from MenuInput, with or without a controller
        if (gameState.getGameState() == GameStatusEnums.Paused) {
            executePauseInput();
        }

        //The relic screen, score card and game over take their input from MenuInput, with or without a controller
        GameStatusEnums menuScreenState = gameState.getGameState();
        if (menuScreenState != lastMenuState) {
            lastMenuState = menuScreenState;
            if (menuScreenState == GameStatusEnums.SelectingRelic || menuScreenState == GameStatusEnums.Show_Level_Score_Card || menuScreenState == GameStatusEnums.Dead) {
                MenuInput.getInstance().startScreen();
            }
        }
        if (menuScreenState == GameStatusEnums.SelectingRelic || menuScreenState == GameStatusEnums.Show_Level_Score_Card || menuScreenState == GameStatusEnums.Dead) {
            executeMenuScreenInput(menuScreenState);
        }

        //Ships always read their seat, whether or not a controller is connected right now
        if (gameState.getGameState() != GameStatusEnums.Dead && gameState.getGameState() != GameStatusEnums.Show_Level_Score_Card && gameState.getGameState() != GameStatusEnums.SelectingRelic) {
            for (SpaceShip spaceShip : playerManager.getAllSpaceShips()) {
                spaceShip.update();
            }
        } else {
            //Ships still move in these screens, so stop them; nothing reads their input here
            for (SpaceShip spaceShip : playerManager.getAllSpaceShips()) {
                spaceShip.stopMoving();
            }
        }
    }

    // The pause window acts on what MenuInput reports
    private void executePauseInput() {
        if (SettingsWindow.getInstance().isOpen()) {
            SettingsWindow.getInstance().handleInput(MenuInput.getInstance().poll());
            return;
        }
        for (MenuAction action : MenuInput.getInstance().poll()) {
            if (action == MenuAction.UP) {
                openWindow.selectPreviousOption();
            } else if (action == MenuAction.DOWN) {
                openWindow.selectNextOption();
            } else if (action == MenuAction.CONFIRM) {
                openWindow.activateSelectedOption();
                return;
            } else if (action == MenuAction.BACK) {
                if (openWindow == exitRunQuestion) {
                    closeExitRunQuestion();
                } else {
                    resumeGame();
                }
                return;
            }
        }
    }

    // The relic screen, score card and game over act on what MenuInput reports
    private double sysMillisSinceScoreScreenShowed = 0;
    private static double SCORE_SCREEN_DISPLAY_TIME = 4000;

    private void executeMenuScreenInput(GameStatusEnums screenState) {
        for (MenuAction action : MenuInput.getInstance().poll()) {
            if (screenState == GameStatusEnums.SelectingRelic) {
                if (action == MenuAction.LEFT) {
                    if (isUsersFirstInputForRelicselection) {
                        overRideFirstSelection(); //The first push only puts the cursor on the first relic
                    } else {
                        navigateLeft();
                    }
                } else if (action == MenuAction.RIGHT) {
                    if (isUsersFirstInputForRelicselection) {
                        overRideFirstSelection();
                    } else {
                        navigateRight();
                    }
                } else if (action == MenuAction.CONFIRM && selectedComponent != null) {
                    selectedComponent.activateComponent();
                    return;
                }
            } else if(screenState == GameStatusEnums.Dead && System.currentTimeMillis() > sysMillisSinceScoreScreenShowed + SCORE_SCREEN_DISPLAY_TIME){
                boardManager.initMainMenu();
                GameStatsTracker.getInstance().resetGameStatsTracker();
                drawTimer.stop();
            } else if(screenState == GameStatusEnums.Show_Level_Score_Card && System.currentTimeMillis() > sysMillisSinceScoreScreenShowed + SCORE_SCREEN_DISPLAY_TIME){
                if (!GameState.getInstance().isFinalBossDefeated()) {
                    gameState.setGameState(GameStatusEnums.Transition_To_Next_Stage);
                    return;
                } else if(GameState.getInstance().isFinalBossDefeated()){
                    resetGame();
                    return;
                }
                gameState.setGameState(GameStatusEnums.Level_Completed);
            }
        }
    }

    private void overRideFirstSelection() {
        cursor.setXCoordinate(relicSelectionGrid.get(0).getXCoordinate() - cursor.getWidth());
        cursor.setCenterYCoordinate(relicSelectionGrid.get(0).getCenterYCoordinate());
        selectedComponent = relicSelectionGrid.get(0);
        isUsersFirstInputForRelicselection = false;
    }

    public void addGUIAnimation(GUIComponent incomingComponent) {
        if (floatingIcons != null && !floatingIcons.isEmpty()) {
            GUIComponent lowestComponent = floatingIcons.stream()
                    .filter(floatinIcon -> !floatinIcon.getSpriteConfiguration().getImageType().equals(ImageEnums.EmeraldGem5))
                    .min(Comparator.comparingInt(GUIComponent::getYCoordinate))
                    .orElse(null);

            if (lowestComponent != null) {
                incomingComponent.setYCoordinate(lowestComponent.getYCoordinate() - incomingComponent.getHeight());
            }
        }
        floatingIcons.add(incomingComponent);
    }

    public void addBossHealthBar(BossHealthBar bossHealthBar) {
        this.bossHealthBars.add(bossHealthBar);
    }

    public void resetBossHealthBars() {
        this.bossHealthBars.clear();
    }

    public void signalThatRelicHasBeenChosen() {
        this.gameState.setGameState(GameStatusEnums.Level_Finished);
        showRelicSelection = false;
        hasChosenRelic = true;
        isUsersFirstInputForRelicselection = false;
    }

    private boolean showRelicSelection = false;
    private boolean isUsersFirstInputForRelicselection = false;
    private double gameSecondsSinceBossDied = 0;
    private boolean relicSelectionEnabled = false;

    // A boss died and its relic has not been chosen yet
    public boolean isRelicSelectionPending() {
        return relicSelectionEnabled && !hasChosenRelic;
    }

    private boolean shouldShowRelicSelection() {
        if (relicSelectionEnabled && gameSecondsSinceBossDied + 1 < GameState.getInstance().getGameSeconds()) {
            return true;
        }
        return false;
    }

    public void showRelicSelection() {
        this.gameState.setGameState(GameStatusEnums.SelectingRelic);
        chooseOne = GameBoardCreator.getInstance().getChooseOne();
        this.relicBackgroundCards.addAll(GameBoardCreator.getInstance().getRelicBackgroundCards());
        GameBoardCreator.getInstance().resetRelicShopItems(); //cause it to manually reset beforing refreshing the shop, ensuring rules are applied on the first shop
        this.relicSelectionGrid.addAll(GameBoardCreator.getInstance().getRelicShopItems());
        this.showRelicSelection = true;
        if (this.cursor == null) {
            this.cursor = GameBoardCreator.getInstance().createCursor();
        }
        isUsersFirstInputForRelicselection = true;
        this.selectedComponent = null;

        cursor.setCenterCoordinates(-500, -500); //zet hem buiten het scherm, nu word hij wel getekend maar verschijnt pas na de eerste input
    }

    public void startRelicSelection() {
        gameSecondsSinceBossDied = GameState.getInstance().getGameSeconds();
        relicSelectionEnabled = true;

        for (SpaceShip spaceShip : playerManager.getAllSpaceShips()) {
            spaceShip.setImmune(true); //make them immune so they can't be damaged by any surviving projectiles or enemies whilst choosing a relic
        }
    }

    private void drawDescriptionInfo(Graphics2D g2d, GUIComponent shopItem, GUIComponent backgroundCard) {
        int boxWidth = backgroundCard.getWidth();
        int boxHeight = backgroundCard.getHeight();
        String textFont = DataClass.getInstance().getTextFont();
        int maxTextWidth = Math.round(boxWidth - (50 * Math.min(DataClass.getInstance().getResolutionFactor(), DataClass.maxResolutionFactor)));

        int descriptionX = backgroundCard.getXCoordinate() + 25;
        int descriptionY = shopItem.getYCoordinate() + shopItem.getHeight() + 40;
        int titleY = shopItem.getYCoordinate() - 40;

        if (shopItem.getShopItemInformation() != null) {
            g2d.setFont(new Font(textFont, Font.BOLD, Math.round(17 * Math.min(DataClass.getInstance().getResolutionFactor(), DataClass.maxResolutionFactor))));
            FontMetrics titleMetrics = g2d.getFontMetrics();
            String itemName = shopItem.getShopItemInformation().getItem().getItemName();
            int textWidth = titleMetrics.stringWidth(itemName);
            int centeredX = shopItem.getCenterXCoordinate() - (textWidth / 2);
            g2d.setColor(shopItem.getShopItemInformation().getItemRarity().getColor());
            g2d.drawString(itemName, centeredX, titleY);
        }

        if (shopItem.getShopItemInformation() != null) {
            g2d.setFont(new Font(textFont, Font.PLAIN, Math.round(14 * Math.min(DataClass.getInstance().getResolutionFactor(), DataClass.maxResolutionFactor))));  // Larger font for the title
            drawDescriptionText(g2d, shopItem.getShopItemInformation().getItemDescription(), descriptionX, descriptionY, maxTextWidth, Color.WHITE);
            FontMetrics titleMetrics = g2d.getFontMetrics();
            descriptionY += titleMetrics.getHeight() + Math.round(10 * Math.min(DataClass.getInstance().getResolutionFactor(), DataClass.maxResolutionFactor));  // Spacing after the title
        }
    }

    //Helper method to centralize the actual drawing on the screen
    private void drawDescriptionText(Graphics2D g2d, String text, int x, int y, int maxWidth, Color color) {
        FontMetrics metrics = g2d.getFontMetrics();
        int lineHeight = metrics.getHeight() + 4;
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        g2d.setColor(color);

        for (String word : words) {
            // If adding the new word exceeds the maximum line width, draw the line and start a new one
            if (metrics.stringWidth(line.toString() + word) > maxWidth) {
                g2d.drawString(line.toString(), x, y);
                line = new StringBuilder(word).append(" ");
                y += lineHeight;
            } else {
                // Append the word to the current line
                line.append(word).append(" ");
            }
        }

        // Draw the remaining text
        if (line.length() > 0) {
            g2d.drawString(line.toString(), x, y);
        }
    }

    public double getSysMillisSinceScoreScreenShowed() {
        return sysMillisSinceScoreScreenShowed;
    }

    public void setSysMillisSinceScoreScreenShowed(double sysMillisSinceScoreScreenShowed) {
        this.sysMillisSinceScoreScreenShowed = sysMillisSinceScoreScreenShowed;
    }
}
