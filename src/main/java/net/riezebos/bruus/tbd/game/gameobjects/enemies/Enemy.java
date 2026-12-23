package net.riezebos.bruus.tbd.game.gameobjects.enemies;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enums.EnemyCategory;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enums.EnemyEnums;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.FriendlyCreator;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.FriendlyManager;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gamestate.GameMode;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.gamestate.GameStatsTracker;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.EffectInterface;
import net.riezebos.bruus.tbd.game.items.items.Placeholder;
import net.riezebos.bruus.tbd.game.level.LevelManager;
import net.riezebos.bruus.tbd.game.level.directors.DirectorManager;
import net.riezebos.bruus.tbd.game.level.directors.GodRunDetector;
import net.riezebos.bruus.tbd.game.movement.*;
import net.riezebos.bruus.tbd.game.movement.pathfinders.DestinationPathFinder;
import net.riezebos.bruus.tbd.game.playerprofile.PlayerProfileManager;
import net.riezebos.bruus.tbd.guiboards.BoardManager;
import net.riezebos.bruus.tbd.guiboards.guicomponents.BossHealthBar;
import net.riezebos.bruus.tbd.visualsandaudio.data.DataClass;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

import java.util.Random;

public class Enemy extends GameObject {

    protected MissileManager missileManager = MissileManager.getInstance();
    protected Random random = new Random();
    protected boolean allowedToFire;
    protected boolean isAttacking;

    protected EnemyEnums enemyType;
    protected PathFinderEnums missileTypePathFinders;
    protected double lastAttackTime = 0.0;
    protected float level = 0;

    protected boolean detonateOnCollision;


    public Enemy(SpriteConfiguration spriteConfiguration, EnemyConfiguration enemyConfiguration, MovementConfiguration movementConfiguration) {
        super(spriteConfiguration);
        if (movementConfiguration != null) {
            initMovementConfiguration(movementConfiguration);
        }
        configureEnemy(enemyConfiguration);
        modifyStatsBasedOnLevelAndDifficulty();
        initChargingUpAnimation(spriteConfiguration);
        initBossHealthBar();
    }

    public Enemy(SpriteAnimationConfiguration spriteAnimationConfigurationion, EnemyConfiguration enemyConfiguration, MovementConfiguration movementConfiguration) {
        super(spriteAnimationConfigurationion);
        if (movementConfiguration != null) {
            initMovementConfiguration(movementConfiguration);
        }

        configureEnemy(enemyConfiguration);
        modifyStatsBasedOnLevelAndDifficulty();
        initChargingUpAnimation(spriteAnimationConfigurationion.getSpriteConfiguration());
        initBossHealthBar();
    }

    private void initBossHealthBar() {
        if (this.enemyType.getEnemyCategory().equals(EnemyCategory.Boss)) {
            SpriteConfiguration healthBarConfig = new SpriteConfiguration();
            healthBarConfig.setImageType(ImageEnums.BossHealthBarFront);
            healthBarConfig.setyCoordinate(10);
            healthBarConfig.setxCoordinate(Math.round(DataClass.getInstance().getWindowWidth() * 0.5));
            healthBarConfig.setScale(0.25f);

            BossHealthBar bossHealthBar = new BossHealthBar(healthBarConfig, this);
            bossHealthBar.centerHealthBar();
            bossHealthBar.setTransparancyAlpha(false, 0.8f, 0);

            //a level preload also adds bars here; GameBoard.startGame clears them
            if (BoardManager.getInstance().getGameBoard() != null) {
                BoardManager.getInstance().getGameBoard().addBossHealthBar(bossHealthBar);
            }
        }
    }

    private void configureEnemy(EnemyConfiguration enemyConfiguration) {
        this.enemyType = enemyConfiguration.getEnemyType();
        this.maxHitPoints = enemyConfiguration.getMaxHitPoints();
        this.currentHitpoints = maxHitPoints;
        this.damage = enemyConfiguration.getBaseDamage();
        this.hasAttack = true;
        this.showHealthBar = false;
        this.deathSound = enemyConfiguration.getDeathSound();
        this.currentLocation = new Point(xCoordinate, yCoordinate);
        this.currentBoardBlock = BoardBlockUpdater.getBoardBlock(xCoordinate);
        this.baseArmor = enemyConfiguration.getBaseArmor();
        this.cashMoneyWorth = this.enemyType.getCashMoneyWorth();
        this.xpOnDeath = enemyConfiguration.getXpOnDeath();
        this.isAttacking = false;
        this.setVisible(true);
        this.setFriendly(false);

        if (!enemyType.equals(EnemyEnums.ShurikenMiniBoss)) {
            this.rotateGameObjectTowards(movementRotation, true);
        }

        this.allowedToFire = true;
    }

    private void modifyStatsBasedOnLevelAndDifficulty() {
        level = GameState.getInstance().getMonsterLevel();

        if (this.ownerOrCreator instanceof Enemy enemy && enemy.getEnemyType().getEnemyCategory().equals(EnemyCategory.Boss)) {
            level = enemy.getLevel(); //Prevents summons from bosses to outscale, only noticeable on man mode
        }


        if (level > 1) {
            this.maxHitPoints *= Math.pow(getScalingFactor(), level - 1);

            if (PlayerManager.getInstance().getPlayerCount() > 1) {
                this.maxHitPoints *= (1 + PlayerManager.getInstance().getPlayerCount() * 0.5f); //voor elke extra speler, 50% max hp
            }
            this.currentHitpoints = maxHitPoints;

            //damage groei staat weer uit omdat speler max HP niet meer groeit
            this.damage += (level * 0.5f);

            // XP on death is multiplied by 50% of difficulty coefficient
            this.cashMoneyWorth *= PlayerStats.getInstance().getMineralModifier();


            if (!enemyType.getEnemyCategory().equals(EnemyCategory.Boss)) {
                this.cashMoneyWorth *= DirectorManager.getInstance().getMineralPenaltyModifier();
            }

            if (PlayerManager.getInstance().getPlayerCount() > 1 && !this.enemyType.getEnemyCategory().equals(EnemyCategory.Boss)) {
                this.cashMoneyWorth *= Math.max(1.15 - (PlayerManager.getInstance().getPlayerCount() * 0.25f), 0.35f); //-15% for each player, 100% for 1 player, min 50% for 5+ players
            }
        }


        if (GameState.getInstance().getGameMode().equals(GameMode.DoubleTrouble) && !(this.enemyType.getEnemyCategory().equals(EnemyCategory.Boss) || this.enemyType.getEnemyCategory().equals(EnemyCategory.MiniBoss))) {
            this.maxHitPoints *= 0.5f;
            this.currentHitpoints = maxHitPoints;
            this.xpOnDeath *= 0.5f;
            this.cashMoneyWorth *= 0.5f;
        }
    }

    private float getScalingFactor() {
        if (this.enemyType.getEnemyCategory().equals(EnemyCategory.Boss)) {
            return 1.2f;
        }

        if (GodRunDetector.getInstance().getGodRunScore() >= 3) {
            return 1.25f;
        }

        return 1.175f;
    }

    private void initChargingUpAnimation(SpriteConfiguration spriteConfiguration) {
        SpriteConfiguration newSpriteConfig = spriteConfiguration;
        if (spriteConfiguration.getScale() < 0.85f) {
            newSpriteConfig.setScale(0.85f);
        }
        SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(newSpriteConfig, 2, false);
        spriteAnimationConfiguration.getSpriteConfiguration().setImageType(ImageEnums.Charging);
        this.chargingUpAttackAnimation = new SpriteAnimation(spriteAnimationConfiguration);
    }

    // Mini boss death: the centre explosion plus three more spread over the boss, all at scale 1 so no enlarged copy is built.
    // Each row is the x and y direction of the offset (a third of the boss's width and height) and the frame delay.
    protected void initBossDeathExplosions(SpriteAnimationConfiguration explosionConfiguration) {
        this.destructionAnimation.setAnimationScale(1f);
        int[][] offsetsAndFrameDelays = {{-1, -1, 1}, {1, -1, 1}, {0, 1, 2}};
        for (int[] offsetAndFrameDelay : offsetsAndFrameDelays) {
            SpriteAnimation explosion = new SpriteAnimation(explosionConfiguration);
            explosion.setAnimationScale(1f);
            explosion.addXOffset(offsetAndFrameDelay[0] * this.getWidth() / 3);
            explosion.addYOffset(offsetAndFrameDelay[1] * this.getHeight() / 3);
            explosion.setFrameDelay(offsetAndFrameDelay[2]);
            this.bossDeathExplosions.add(explosion);
        }
    }

    @Override
    public void addEffect(EffectInterface effect) {
        if (this.enemyType.getEnemyCategory().equals(EnemyCategory.Boss) && isBossImmuneEffect(effect)) {
            return;
        }
        super.addEffect(effect);
    }

    private boolean isBossImmuneEffect(EffectInterface effect) {
        EffectIdentifiers identifier = effect.getEffectIdentifier();
        return identifier == EffectIdentifiers.ElectricDestabilizerFreeze || identifier == EffectIdentifiers.ElectricDestabilizerDormentExplosion;
    }

    @Override
    public void triggerOnDeathActions() {
        if (LevelManager.getInstance().isNextLevelABossLevel() && this.enemyType.getEnemyCategory().equals(EnemyCategory.Boss)) {
            GameStatsTracker.getInstance().addEnemyKilled(1);
//            PlayerProfileManager.getInstance().getLoadedProfile().addEmeralds(1);
            PlayerProfileManager.getInstance().exportCurrentProfile();
            BoardManager.getInstance().getGameBoard().startRelicSelection();
//            GUIComponent emeraldIcon = GameUICreator.getInstance().createEmeraldObtainedIcon(this.getCenterXCoordinate(), this.getCenterYCoordinate());
//            BoardManager.getInstance().getGameBoard().addGUIAnimation(emeraldIcon);


        } else if (!LevelManager.getInstance().isNextLevelABossLevel() && !this.enemyType.getEnemyCategory().equals(EnemyCategory.Summon)) {
            if (this.movementConfiguration == null) {
                //Already removed earlier in the same attack (for example a follower of an enemy that just died): no board block to add
            } else if (this.movementConfiguration.getRotation().equals(Direction.RIGHT)) {
                GodRunDetector.getInstance().addBoardBlock(Math.max(8 - this.currentBoardBlock, 0)); //the inverse with a minimum of 0
            } else if (this.movementConfiguration.getRotation().equals(Direction.UP) || this.movementConfiguration.getRotation().equals(Direction.DOWN)) {
                GodRunDetector.getInstance().addBoardBlock(5); //hardcoded 5 because these enemies dont change their boardblock when moving up or down so 5 is above average to easily maintain godrunscore
            } else {
                GodRunDetector.getInstance().addBoardBlock(this.currentBoardBlock);
            }

            if (!this.hasEffect(EffectIdentifiers.EndOfLevelBurn)) {
                GameStatsTracker.getInstance().addEnemyKilled(1);
            }
        }

        if (this.enemyType.getEnemyCategory().equals(EnemyCategory.Boss)) {
            GameState.getInstance().increaseBossDefeated();
        } else if(this.enemyType.getEnemyCategory().equals(EnemyCategory.MiniBoss)){
            GameState.getInstance().addMiniBossKilledThisLevel();
        }


        if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.Placeholder) != null &&
                FriendlyManager.getInstance().getFriendlyStations().size() < PlayerManager.getInstance().getPlayerCount() * Placeholder.maxStations) {
            FriendlyManager.getInstance().addFriendlyStation(FriendlyCreator.createFriendlyStation(PlayerManager.getInstance().getClosestSpaceShip(this), this.getCurrentCenterLocation()));
        }
    }

    public EnemyEnums getEnemyType() {
        return this.enemyType;
    }

    public void fireAction() {
        // This could contain default behaviour but SHOULD be overriden by specific enemytype
        // classes.
    }


    public void rotateAfterMovement() {
        if (!this.allowedVisualsToRotate) {
            return;
        }

        // Check for specific missile type pathfinders
        if (this.getMissileTypePathFinders() == PathFinderEnums.Homing
                || this.getMissileTypePathFinders() == PathFinderEnums.StraightLine) {
            // Rotate towards the player, assuming these are only used for enemies that aim

            SpaceShip closestSpaceShip = PlayerManager.getInstance().getClosestSpaceShip(this);
            Point point = new Point(
                    closestSpaceShip.getCenterXCoordinate(),
                    closestSpaceShip.getCenterYCoordinate());
            rotateObjectTowardsPoint(point, true);
            return;
        }

        if (this.getEnemyType().equals(EnemyEnums.Alien_Bomb)) {
            if (this.getOwnerOrCreator() != null) {
                this.rotateGameObjectTowards(this.getOwnerOrCreator().getMovementConfiguration().getRotation(), true);
                this.setAllowedVisualsToRotate(false);
            }
            return;
        }


        if (!movementConfiguration.getCurrentPath().getWaypoints().isEmpty()) {
            rotateObjectTowardsDestination(true);
            setAllowedVisualsToRotate(false);
        } else if (!(movementConfiguration.getPathFinder() instanceof DestinationPathFinder)) {
            setAllowedVisualsToRotate(false);
        }
    }

    @Override
    public void deleteObject() {
        if (this.animation != null) {
            this.animation.setVisible(false);
        }

        for (SpriteAnimation spriteAnimation : effectAnimations) {
            spriteAnimation.setVisible(false);
        }

        if (this.exhaustAnimation != null) {
            this.exhaustAnimation.setVisible(false);
        }

        if (this.shieldDamagedAnimation != null) {
            this.shieldDamagedAnimation.setVisible(false);
        }

        if (this.destructionAnimation != null &&
                this.currentHitpoints > 1 &&
                !this.destructionAnimation.isPlaying()) {
            this.destructionAnimation.setVisible(false);
        }

        if (this.chargingUpAttackAnimation != null) {
            this.chargingUpAttackAnimation.setVisible(false);
        }

        for (GameObject object : objectsFollowingThis) {
            object.deleteObject();
        }

        for (GameObject object : getObjectOrbitingThis()) {
            object.deleteObject();
        }

        this.objectToFollow = null;

        if (movementConfiguration != null) {
            this.movementConfiguration.deleteConfiguration();
        }
        this.movementConfiguration = null;
        this.ownerOrCreator = null;
        this.visible = false;
    }

    public SpriteAnimation getChargingUpAttackAnimation() {
        return chargingUpAttackAnimation;
    }

    public void setChargingUpAttackAnimation(SpriteAnimation chargingUpAttackAnimation) {
        this.chargingUpAttackAnimation = chargingUpAttackAnimation;
    }

    public PathFinderEnums getMissileTypePathFinders() {
        return missileTypePathFinders;
    }

    public void setMissileTypePathFinders(PathFinderEnums missileTypePathFinders) {
        this.missileTypePathFinders = missileTypePathFinders;
    }

    public boolean isAllowedToFire() {
        return allowedToFire;
    }

    public void setAllowedToFire(boolean allowedToFire) {
        this.allowedToFire = allowedToFire;
    }

    public double getLastAttackTime() {
        return lastAttackTime;
    }

    public void setLastAttackTime(double lastAttackTime) {
        this.lastAttackTime = lastAttackTime;
    }

    public boolean isAttacking() {
        return isAttacking;
    }

    public void setAttacking(boolean attacking) {
        isAttacking = attacking;
    }

    public boolean isDetonateOnCollision() {
        return detonateOnCollision;
    }

    public void setDetonateOnCollision(boolean detonateOnCollision) {
        this.detonateOnCollision = detonateOnCollision;
    }

    public float getLevel() {
        return level;
    }
}