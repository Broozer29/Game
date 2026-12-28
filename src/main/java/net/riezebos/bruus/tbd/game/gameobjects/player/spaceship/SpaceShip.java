package net.riezebos.bruus.tbd.game.gameobjects.player.spaceship;

import net.riezebos.bruus.tbd.DevTestSettings;
import net.riezebos.bruus.tbd.controllerInput.ControllerInputEnums;
import net.riezebos.bruus.tbd.controllerInput.ControllerInputReader;
import net.riezebos.bruus.tbd.controllerInput.Seat;
import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.FriendlyManager;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.drones.droneTypes.DroneTypes;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.drones.droneTypes.protoss.ProtossUtils;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileManager;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.PlasmaBarrierStorm;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.SpecialAttack;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.primary.CaptainPrimaryGun;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.primary.CarrierPrimaryGun;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.primary.FireFighterPrimaryGun;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.primary.MutaliskPrimaryGun;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.secondary.CaptainSecondaryGun;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.secondary.CarrierSecondaryGun;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.secondary.FireFighterSecondaryGun;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.secondary.MutaliskSecondaryGun;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.gamestate.GameStatusEnums;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.EffectInterface;
import net.riezebos.bruus.tbd.game.items.effects.effectimplementations.DamageOverTime;
import net.riezebos.bruus.tbd.game.items.effects.effectimplementations.PassiveHealthRegeneration;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;
import net.riezebos.bruus.tbd.game.items.items.BombasticBarrier;
import net.riezebos.bruus.tbd.game.items.items.PlasmaBarrier;
import net.riezebos.bruus.tbd.game.items.items.carrier.KineticDynamo;
import net.riezebos.bruus.tbd.game.items.items.mutalisk.Consume;
import net.riezebos.bruus.tbd.game.level.LevelManager;
import net.riezebos.bruus.tbd.game.level.directors.DirectorManager;
import net.riezebos.bruus.tbd.game.level.enums.LevelTypes;
import net.riezebos.bruus.tbd.game.movement.Point;
import net.riezebos.bruus.tbd.game.settings.BindableAction;
import net.riezebos.bruus.tbd.game.settings.InputBindings;
import net.riezebos.bruus.tbd.game.settings.SettingsManager;
import net.riezebos.bruus.tbd.game.util.OrbitingObjectsFormatter;
import net.riezebos.bruus.tbd.game.util.collision.CollisionInfo;
import net.riezebos.bruus.tbd.visualsandaudio.data.DataClass;
import net.riezebos.bruus.tbd.visualsandaudio.data.audio.AudioManager;
import net.riezebos.bruus.tbd.visualsandaudio.data.audio.enums.AudioEnums;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.AnimationManager;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

import java.awt.event.KeyEvent;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class SpaceShip extends GameObject {

    private float directionx;
    private float directiony;

    private float accumulatedXCoordinate;
    private float accumulatedYCoordinate;
    private boolean overridePlayerControls = false;
    private ArrayList<Point> movementDirectionsToExecute = new ArrayList<>();
    private float knockbackDamping = 0.9f;  // How quickly knockback reduces each update

    private float currentShieldRegenDelayFrame;
    private Set<Integer> pressedKeys = new HashSet<>();
    private boolean isImmune;
    private boolean isAllowedToAttack = true;

    private SpriteAnimation exhaustAnimation = null;  //inherit from gameobject

    private PlayerStats playerStats = PlayerStats.getInstance();

    private List<SpriteAnimation> playerFollowingAnimations = new ArrayList<SpriteAnimation>();  //inherit from gameobject?
    private PrimaryPlayerGun primaryGun = null;
    private SecondaryPlayerGun secondaryGun = null;
    private List<SpecialAttack> playerFollowingSpecialAttacks = new ArrayList<SpecialAttack>();
    public boolean allowMovementBeyondBoundaries = false;
    private double lastTimeCollisionDamageTaken = 0;


    private float critDamageModifier = 2f;
    private float movementSpeedModifier = 1f;
    private float specialAttackDamageModifier = 1f;
    private float protossConstructionSpeedModifier = 1f;
    private float thornsDamageModifier = 0f; //starting at 0 causes thorns to be disabled by default
    private float igniteDamageModifier = 1f;
    private float droneDamageModifier = 1f;
    private float droneSpeedModifier = 1f;
    private float maxShieldModifier = 1;
    private int maxSpecialAttackCharges = 1;
    private float specialAttackRechargeCooldownModifier = 1f;
    private float shieldRegenModifier = 1;
    private boolean continueShieldRegenThroughDamage = false;
    private float maxHitpointsModifier = 1;

    //firefighter
    private float igniteDurationModifier = 1;
    private float fuelCannisterUsageModifier = 1;
    private float fuelCannisterMaxCapacityModifier = 1;
    private float fuelCannisterRegenModifier = 1;

    //mutalisk
    private int bonusBileBits = 0;
    private float bileBitSpeedModifier = 1;
    private float bileBitTravelRangeModifier = 1;

    private int droneOrbitRadius = 85;
    private DroneTypes droneTypes = DroneTypes.Missile;
    private SpecialAttack calmInChaosStorm = null;

    private Seat seat;

    public SpaceShip(SpriteConfiguration spriteConfiguration, Seat seat) {
        super(spriteConfiguration);
        playerStats = PlayerStats.getInstance();
        this.seat = seat;
        initShip();
    }

    public Seat getSeat() {
        return seat;
    }

    //This method should only be used to bring the player back after dying, not as a general "reset"
    // currently disabled because stuivie is disabled
    public void reviveSpaceShip() {
        boolean shouldLoadEngineAnim = (this.exhaustAnimation != null && this.exhaustAnimation.isVisible()) ? false : true;
        if (PlayerStats.getInstance().getPlayerClass().equals(PlayerClass.Carrier)) {
            SpriteConfiguration spriteConfiguration = new SpriteConfiguration();
            spriteConfiguration.setImageEnum(ImageEnums.ProtossCarrier);
            spriteConfiguration.setxCoordinate(this.xCoordinate);
            spriteConfiguration.setyCoordinate(this.yCoordinate);
            spriteConfiguration.setScale(0.9f);
            SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(spriteConfiguration, 2, true);
            setAnimation(new SpriteAnimation(spriteAnimationConfiguration));
            shouldLoadEngineAnim = false;
        } else if (PlayerStats.getInstance().getPlayerClass().equals(PlayerClass.Mutalisk)) {
            SpriteConfiguration spriteConfiguration = new SpriteConfiguration();
            spriteConfiguration.setImageEnum(ImageEnums.Mutalisk);
            spriteConfiguration.setxCoordinate(this.xCoordinate);
            spriteConfiguration.setyCoordinate(this.yCoordinate);
            spriteConfiguration.setScale(0.75f);
            SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(spriteConfiguration, 1, true);
            setAnimation(new SpriteAnimation(spriteAnimationConfiguration));
            shouldLoadEngineAnim = false;
        } else {
            setImage(playerStats.getSpaceShipImage());
        }
        this.setVisible(true);
        initDeathAnimation(ImageEnums.Destroyed_Explosion);

        currentShieldRegenDelayFrame = 0;
        if (shouldLoadEngineAnim) {
            initExhaustAnimation(ImageEnums.Default_Player_Engine);
            this.exhaustAnimation.setAnimationScale(0.3f);
        }
        this.currentShieldPoints = playerStats.getMaxShieldHitPoints();
        this.currentHitpoints = playerStats.getMaxHitPoints();
        this.setImmune(false);
    }

    public static final int MutaliskFrameDelay = 3;
    private void initShip() {
        this.isImmune = false;
        directionx = 0;
        directiony = 0;
        this.friendly = true;
        this.playerFollowingAnimations.clear();
        this.playerFollowingSpecialAttacks.clear();
        this.accumulatedYCoordinate = this.yCoordinate;
        this.accumulatedXCoordinate = this.xCoordinate;
        this.knockbackDamping = playerStats.getKnockBackDamping();
        pressedKeys = new HashSet<>();
        this.baseArmor = 0 + PlayerStats.baseArmor;
        this.attackSpeed = PlayerStats.getInstance().getBaseAttackSpeed();

        boolean shouldLoadEngineAnim = true;

        //todo deze if statement is code duplication
        if (PlayerStats.getInstance().getPlayerClass().equals(PlayerClass.Carrier)) {
            SpriteConfiguration spriteConfiguration = new SpriteConfiguration();
            spriteConfiguration.setImageEnum(ImageEnums.ProtossCarrier);
            spriteConfiguration.setxCoordinate(this.xCoordinate);
            spriteConfiguration.setyCoordinate(this.yCoordinate);
            spriteConfiguration.setScale(0.9f);
            SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(spriteConfiguration, 2, true);
            setAnimation(new SpriteAnimation(spriteAnimationConfiguration));
            shouldLoadEngineAnim = false;
        } else if (PlayerStats.getInstance().getPlayerClass().equals(PlayerClass.Mutalisk)) {
            SpriteConfiguration spriteConfiguration = new SpriteConfiguration();
            spriteConfiguration.setImageEnum(ImageEnums.Mutalisk);
            spriteConfiguration.setxCoordinate(this.xCoordinate);
            spriteConfiguration.setyCoordinate(this.yCoordinate);
            spriteConfiguration.setScale(0.55f);
            SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(spriteConfiguration, MutaliskFrameDelay, true);
            setAnimation(new SpriteAnimation(spriteAnimationConfiguration));
            shouldLoadEngineAnim = false;
        } else {
            setImage(playerStats.getSpaceShipImage());
        }


        currentShieldRegenDelayFrame = 0;

        switch (PlayerStats.getInstance().getPlayerClass()) {
            case Captain -> {
                this.primaryGun = new CaptainPrimaryGun();
                this.secondaryGun = new CaptainSecondaryGun();
            }
            case FireFighter -> {
                this.primaryGun = new FireFighterPrimaryGun();
                this.secondaryGun = new FireFighterSecondaryGun();
            }
            case Carrier -> {
                this.primaryGun = new CarrierPrimaryGun();
                this.secondaryGun = new CarrierSecondaryGun();
            }
            case Mutalisk -> {
                this.primaryGun = new MutaliskPrimaryGun();
                this.secondaryGun = new MutaliskSecondaryGun();
            }
        }

        if (shouldLoadEngineAnim) {
            initExhaustAnimation(ImageEnums.Default_Player_Engine);
            this.exhaustAnimation.setAnimationScale(0.3f);
        }

        initDeathAnimation(ImageEnums.Destroyed_Explosion);
        this.setObjectType("Player spaceship");
        this.effects = new CopyOnWriteArrayList<>();
        this.hasAttack = true;

        this.currentHitpoints = playerStats.getMaxHitPoints() * this.maxHitpointsModifier;
        this.maxHitPoints = playerStats.getMaxHitPoints() * this.maxHitpointsModifier;
        this.currentShieldPoints = playerStats.getMaxShieldHitPoints() * this.maxShieldModifier;
        this.maxShieldPoints = playerStats.getMaxShieldHitPoints() * this.maxShieldModifier;
        applyOnCreationEffects();

        //Again cause Glass Cannon modifies this, so we need to recalculate it if this item exists. Obvious code smell
        this.currentHitpoints = playerStats.getMaxHitPoints() * this.maxHitpointsModifier;
        this.maxHitPoints = playerStats.getMaxHitPoints() * this.maxHitpointsModifier;
    }

    private void applyOnCreationEffects() {
        if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.FocusCrystal) != null) {
            SpriteConfiguration focusCrystalConfig = new SpriteConfiguration();
            focusCrystalConfig.setxCoordinate(getXCoordinate());
            focusCrystalConfig.setyCoordinate(getYCoordinate());
            focusCrystalConfig.setScale(1);
            focusCrystalConfig.setTransparancyAlpha(0.15f);
            focusCrystalConfig.setImageEnum(ImageEnums.Highlight);

            SpriteAnimationConfiguration focusCrystalAnimConfig = new SpriteAnimationConfiguration(focusCrystalConfig, 10, true);
            SpriteAnimation focusCrystalAnimation = new SpriteAnimation(focusCrystalAnimConfig);

            focusCrystalAnimation.setAnimationScale(5.714f);

            addPlayerFollowingAnimation(focusCrystalAnimation);
            AnimationManager.getInstance().addUpperAnimation(focusCrystalAnimation);
        }

        if (PlayerStats.getInstance().getPlayerClass().equals(PlayerClass.Mutalisk)) {
            PassiveHealthRegeneration mutaliskPassiveHealingEffect = new PassiveHealthRegeneration(PlayerStats.mutaliskHealthRegeneration, EffectIdentifiers.MutaliskPassiveHealing);
            this.addEffect(mutaliskPassiveHealingEffect);
        }
    }

    private boolean firedPostCreationEffects = false;

    private void postCreationActivities() {
        //This method exists because some managers or methods REQUIRE the spaceship to have finished initializing
        if (!firedPostCreationEffects) {
            //todo deze is verplaatst uit applyOnCreationEffects dus dit kan buggy gevolgen hebben maar multiplayer he....
            for (Item item : PlayerInventory.getInstance().getItemsByApplicationMethod(ItemApplicationEnum.ApplyOnSpaceShipCreation)) {
                item.applyEffectToObject(this);
            }

            for (int i = 0; i < playerStats.getAmountOfDrones(); i++) {
                FriendlyManager.getInstance().addDrone(this);
            }

            if (PlayerStats.getInstance().getPlayerClass().equals(PlayerClass.Carrier)) {
                for (int i = 0; i < 2; i++) {
                    FriendlyManager.getInstance().addProtossShip(DroneTypes.ProtossScout, this);
                }
            }

            OrbitingObjectsFormatter.reformatOrbitingObjects(this, this.getDroneOrbitRadius());
            firedPostCreationEffects = true;
        }
    }


    private void initExhaustAnimation(ImageEnums imageType) {
        SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(this.spriteConfiguration, 2, true);
        spriteAnimationConfiguration.getSpriteConfiguration().setImageEnum(imageType);
        exhaustAnimation = new SpriteAnimation(spriteAnimationConfiguration);
        AnimationManager.getInstance().addLowerAnimation(exhaustAnimation);
    }

    private void initDeathAnimation(ImageEnums imageType) {
        SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(this.spriteConfiguration, 2, false);
        spriteAnimationConfiguration.getSpriteConfiguration().setImageEnum(imageType);
        destructionAnimation = new SpriteAnimation(spriteAnimationConfiguration);
        destructionAnimation.setAnimationScale(2.5f);
    }

    public void addShieldDamageAnimation() {
        long shieldAnimationCount = playerFollowingAnimations.stream()
                .filter(spriteAnimation -> spriteAnimation.getImageEnum().equals(ImageEnums.Default_Player_Shield_Damage)
                ).count();

        if (shieldAnimationCount < 10) {
            SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(this.spriteConfiguration, 1, false);
            spriteAnimationConfiguration.getSpriteConfiguration().setImageEnum(ImageEnums.Default_Player_Shield_Damage);

            SpriteAnimation shieldAnimation = new SpriteAnimation(spriteAnimationConfiguration);
            shieldAnimation.setOriginCoordinates(this.getCenterXCoordinate(), this.getCenterYCoordinate());
            playerFollowingAnimations.add(shieldAnimation);

            AnimationManager.getInstance().addUpperAnimation(shieldAnimation);
        }
    }

    @Override
    public void takeDamage(float damageTaken) {
        if (this.isImmune || DevTestSettings.playerIsImmune) {
            return; //The player is immune, we don't want to do anything here
        }

        if (damageTaken > 0) {
            lastGameSecondDamageTaken = GameState.getInstance().getGameSeconds();
            this.currentShieldRegenDelayFrame = 0;

            Item item = PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.Adrenaline);
            if (item != null) {
                item.applyEffectToObject(this); //apply adrenaline attack speed or refresh it
            }

            damageTaken = Math.max(damageTaken - PlayerStats.getInstance().getFlatDamageReduction(), Math.min(1, damageTaken));
            damageTaken = damageTaken * damageReductionMultiplier;

            AudioManager.getInstance().addAudio(AudioEnums.PlayerTakesDamage);

            // Check if the damage pierces the shield
            float shieldPiercingDamage = currentShieldPoints - damageTaken;
            if (shieldPiercingDamage < 0) {
                // Apply the damage that pierced through the shield to hit points
                changeHitPoints(shieldPiercingDamage); //Remove the "-" because shieldPiercingDamage is already a negative value
                //If there were any shields left, show the animation
                if (currentShieldPoints > 0) {
                    addShieldDamageAnimation();
                }

                BombasticBarrier bombasticBarrier = (BombasticBarrier) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.BombasticBarrier);
                if(bombasticBarrier != null && currentShieldPoints > 0) {
                    bombasticBarrier.applyEffectToObject(this);
                }
                currentShieldPoints = 0;
            } else {
                // Shield absorbs all damage
                changeShieldHitpoints(-damageTaken);
                addShieldDamageAnimation();
            }
        } else if (damageTaken < 0) {
            // Apply healing
            changeHitPoints(-damageTaken); //Negative to change the negative back to a positive
        }
    }

    private void changeHitPoints(float change) {
        this.currentHitpoints += change;
        float maxHitPoints = getMaxHitPoints();
        if (this.currentHitpoints > maxHitPoints) {
            this.currentHitpoints = maxHitPoints;
        }
    }

    public void changeShieldHitpoints(float change) {
        this.currentShieldPoints += change;
        float maxShieldPoints = playerStats.getMaxShieldHitPoints() * this.maxShieldModifier;
        if (currentShieldPoints > (maxShieldPoints)) {
            currentShieldPoints = maxShieldPoints;
        }
    }

    //The ship's total maximum shield: its own maximum (raised by Barrier Booster) times the max shield modifier
    public float getTotalMaxShieldPoints() {
        return this.maxShieldPoints * this.maxShieldModifier;
    }

    private void reduceOverloadedShieldPoints() {
        if (currentShieldPoints > playerStats.getMaxShieldHitPoints()) {
            currentShieldPoints -= playerStats.getOverloadedShieldDiminishAmount();
        }
    }


    public boolean isAllowedToBuildProtoss = true;
    public float protossShipBuilderTimer = 0.0f;
    public float protossShipBuildTime = 5;
    public float overBuildResidu = 0;
    private int scoutCount = PlayerStats.getDefaultCarrierStartingScouts();
    private int corsairCount = 0;
    private int arbiterCount = 0;
    private int shuttleCount = 0;

    public void updateGameTick() {
        this.currentShieldRegenDelayFrame++;
        postCreationActivities();
        primaryGun.updateFrameCount(this);
        secondaryGun.updateFrameCount(this);

        movePlayerAnimations();
        moveSpecialAttacks();
        removeInvisibleAnimations();
        updateGameObjectEffects();
        reduceOverloadedShieldPoints();
        updateItemEffects();
        super.updateOrbitingObjects();

        if (PlayerStats.getInstance().getPlayerClass().equals(PlayerClass.Carrier)) {
            ProtossUtils.getInstance().buildProtossShips(this);
        }

        boolean shouldRegenShields = false;

        if (this.isContinueShieldRegenThroughDamage() && currentShieldPoints < playerStats.getMaxShieldHitPoints()) {
            shouldRegenShields = true;
        } else if (currentShieldRegenDelayFrame >= playerStats.getShieldRegenDelay() && currentShieldPoints < playerStats.getMaxShieldHitPoints()) {
            shouldRegenShields = true;
        }

        if (shouldRegenShields) {
            repairShields(PlayerStats.getInstance().getShieldRegenPerTick() * shieldRegenModifier);
        }
    }

    private void updateItemEffects() {
        PlasmaBarrier plasmaBarrier = (PlasmaBarrier) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.PlasmaBarrier);
        if (plasmaBarrier != null) {
            if (currentShieldPoints >= (getTotalMaxShieldPoints() * PlasmaBarrier.hitPointRequirement) && !MissileManager.getInstance().getSpecialAttacks().contains(calmInChaosStorm)) {
                if (calmInChaosStorm == null) {
                    calmInChaosStorm = PlasmaBarrierStorm.createEffect(this);
                }
                this.objectsFollowingThis.add(calmInChaosStorm);
                this.playerFollowingSpecialAttacks.add(calmInChaosStorm);
                MissileManager.getInstance().getSpecialAttacks().add(calmInChaosStorm);
            } else {
                if (calmInChaosStorm != null && (calmInChaosStorm.isDissipating() && calmInChaosStorm.getTransparancyAlpha() <= 0.05f)) {
                    calmInChaosStorm.setVisible(false);
                    calmInChaosStorm = null;
                }
            }
        }
    }


    private void movePlayerAnimations() {
        for (SpriteAnimation anim : playerFollowingAnimations) {
            anim.setOriginCoordinates(getCenterXCoordinate(), getCenterYCoordinate());
        }
    }

    private void removeInvisibleAnimations() {
        playerFollowingAnimations.removeIf(animation -> !animation.isVisible());
    }


    private void moveSpecialAttacks() {
        Iterator<SpecialAttack> iterator = playerFollowingSpecialAttacks.iterator();
        while (iterator.hasNext()) {
            SpecialAttack specialAttack = iterator.next();
            if (!specialAttack.isVisible()) {
                iterator.remove();
            } else {
                if (specialAttack.centeredAroundPlayer()) {
                    specialAttack.setCenterCoordinates(this.getCenterXCoordinate(), this.getCenterYCoordinate());
                }
                specialAttack.updateBoardBlock();
                specialAttack.getAnimation().setAnimationBounds(specialAttack.getAnimation().getXCoordinate(), specialAttack.getAnimation().getYCoordinate());
            }
        }
    }


    // Moves the spaceship, constantly called
    private float knockbackVelocityX = 0;
    private float knockbackVelocityY = 0;
    private boolean knockbackActive = false;

    // A pull that lasts only one update: whatever applies it (such as the gravity boss) must set it again every tick,
    // so it stops by itself when its source is gone
    private float gravityPullX = 0;
    private float gravityPullY = 0;

    private float previousAccumulatedX;
    private float previousAccumulatedY;
    private int previousXCoordinate;
    private int previousYCoordinate;

    public void move() {
        if (overridePlayerControls) {
            return;  // Ignore movement if controls are overridden
        }

        // Update queued movements with player input
        if (directionx != 0 || directiony != 0) {
            movementDirectionsToExecute.add(new Point(directionx, directiony));
        }


        KineticDynamo kineticDynamo = (KineticDynamo) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.KineticDynamo);
        if (kineticDynamo != null) {
            kineticDynamo.buildUpEnergy(directionx, directiony);
        }

        // Process movement every frame
        Point playerInputMovement = new Point(0, 0); // Default to zero movement

        if (!movementDirectionsToExecute.isEmpty()) {
            playerInputMovement = movementDirectionsToExecute.get(0);
            // Remove player input movement from the queue after processing it
            movementDirectionsToExecute.remove(0);
        }

        // Combine player input with knockback velocities
        float totalMovementX = playerInputMovement.getX();
        float totalMovementY = playerInputMovement.getY();

        if (knockbackActive) {
            totalMovementX += knockbackVelocityX;
            totalMovementY += knockbackVelocityY;

            // Apply damping to knockback velocities
            knockbackVelocityX *= knockbackDamping;
            knockbackVelocityY *= knockbackDamping;

            // If knockback velocities are very small, stop knockback
            if (Math.abs(knockbackVelocityX) < 0.01f && Math.abs(knockbackVelocityY) < 0.01f) {
                knockbackVelocityX = 0;
                knockbackVelocityY = 0;
                knockbackActive = false;
            }
        }

        totalMovementX += gravityPullX;
        totalMovementY += gravityPullY;
        gravityPullX = 0;
        gravityPullY = 0;

        // Store previous coordinates
        previousAccumulatedX = accumulatedXCoordinate;
        previousAccumulatedY = accumulatedYCoordinate;
        previousXCoordinate = xCoordinate;
        previousYCoordinate = yCoordinate;

        // Update coordinates
        accumulatedXCoordinate += totalMovementX;
        accumulatedYCoordinate += totalMovementY;
        xCoordinate = Math.round(accumulatedXCoordinate);
        yCoordinate = Math.round(accumulatedYCoordinate);


        if (!allowMovementBeyondBoundaries) {
            // Get boundary limits
            int windowWidth = DataClass.getInstance().getWindowWidth();
            int playableWindowMaxHeight = DataClass.getInstance().getPlayableWindowMaxHeight();

            // Ensure X coordinate is within bounds
            if (xCoordinate < 0) {
                xCoordinate = 0;
                accumulatedXCoordinate = 0;  // Also reset accumulated to avoid future inconsistencies
            } else if (xCoordinate > windowWidth - this.getWidth()) {
                xCoordinate = windowWidth - this.getWidth();
                accumulatedXCoordinate = xCoordinate;  // Ensure accumulated matches new clamped position
            }

            // Ensure Y coordinate is within bounds
            if (yCoordinate < 0) {
                yCoordinate = 0;
                accumulatedYCoordinate = 0;  // Also reset accumulated to avoid future inconsistencies
            } else if (yCoordinate > playableWindowMaxHeight - this.getHeight()) {
                yCoordinate = playableWindowMaxHeight - this.getHeight();
                accumulatedYCoordinate = yCoordinate;  // Ensure accumulated matches new clamped position
            }
        }


        // Update bounds and other properties
        bounds.setBounds(xCoordinate + xOffset, yCoordinate + yOffset, width, height);
        this.currentLocation = new Point(this.xCoordinate, this.yCoordinate);

        if (this.exhaustAnimation != null) {
            this.exhaustAnimation.setXCoordinate(this.xCoordinate - (exhaustAnimation.getWidth() / 2));
            this.exhaustAnimation.setYCoordinate(this.getCenterYCoordinate() - (this.exhaustAnimation.getHeight() / 2) + 3);
        }

        if (this.destructionAnimation != null) {
            destructionAnimation.setCenterCoordinates(this.xCoordinate, this.yCoordinate);
        }

        if (this.animation != null) {
            this.animation.setXCoordinate(this.xCoordinate);
            this.animation.setYCoordinate(this.yCoordinate);
        }

        updateBoardBlock();
    }

    @Override
    public void setCenterCoordinates(int newXCoordinate, int newYCoordinate) {
        super.setCenterCoordinates(newXCoordinate, newYCoordinate);
        this.previousAccumulatedY = this.yCoordinate;
        this.previousAccumulatedX = this.xCoordinate;
        this.previousXCoordinate = this.xCoordinate;
        this.previousYCoordinate = this.yCoordinate;
        this.accumulatedXCoordinate = this.xCoordinate;
        this.accumulatedYCoordinate = this.yCoordinate;
        this.movementDirectionsToExecute.clear();
    }

    public void applyKnockback(CollisionInfo collisionInfo, float knockbackStrength) {
        Point collisionPoint = collisionInfo.getCollisionPoint();

        // Determine the knockback direction based on collision point
        float knockbackDirectionX = this.getCenterXCoordinate() - collisionPoint.getX();
        float knockbackDirectionY = this.getCenterYCoordinate() - collisionPoint.getY();

        // Normalize the knockback direction
        float length = (float) Math.sqrt(knockbackDirectionX * knockbackDirectionX + knockbackDirectionY * knockbackDirectionY);
        if (length != 0) {
            knockbackDirectionX /= length;
            knockbackDirectionY /= length;
        } else {
            // If length is zero, set a default knockback direction
            knockbackDirectionX = -1;
            knockbackDirectionY = 0; // Arbitrary direction upwards
        }

        // Set initial knockback velocities
        knockbackVelocityX = knockbackDirectionX * knockbackStrength;
        knockbackVelocityY = knockbackDirectionY * knockbackStrength;

        knockbackActive = true;
    }


    private LinkedList<Point> resetPositions = new LinkedList<>();

    public void resetToPreviousPosition() {
        // Reset to previous position
        accumulatedXCoordinate = previousAccumulatedX;
        accumulatedYCoordinate = previousAccumulatedY;
        xCoordinate = previousXCoordinate;
        yCoordinate = previousYCoordinate;

        // Update bounds and other properties
        bounds.setBounds(xCoordinate + xOffset, yCoordinate + yOffset, width, height);
        this.currentLocation = new Point(this.xCoordinate, this.yCoordinate);

        // Add the new position to resetPositions
        Point newPosition = new Point(xCoordinate, yCoordinate);
        resetPositions.add(newPosition);

        // Keep the list size up to 4
        if (resetPositions.size() > 4) {
            resetPositions.removeFirst();
        }

        // Check if we are bouncing between two positions
        if (resetPositions.size() == 4) {
            boolean isStuck = resetPositions.get(0).equals(resetPositions.get(1)) &&
                    resetPositions.get(1).equals(resetPositions.get(2)) &&
                    resetPositions.get(2).equals(resetPositions.get(3));

            if (isStuck) {
                // Player is stuck
                // Move the player to a safe position
                float addedDirectionX = -6;
                float addedDirectionY = -3;
                if (directionx != 0) {
                    addedDirectionX = directionx;
                }
                if (directiony != 0) {
                    addedDirectionY = directiony;
                }

                accumulatedXCoordinate += (addedDirectionX * 3);
                accumulatedYCoordinate += (addedDirectionY * 3);
                xCoordinate = Math.round(accumulatedXCoordinate);
                yCoordinate = Math.round(accumulatedYCoordinate);

                // Clear the resetPositions list
                resetPositions.clear();

                // Update bounds and other properties
                bounds.setBounds(xCoordinate + xOffset, yCoordinate + yOffset, width, height);
                this.currentLocation = new Point(this.xCoordinate, this.yCoordinate);
            }
        }
    }


    // Launch a missile from the center point of the spaceship
    private void startPrimaryFiring() {
        primaryGun.fire(this.xCoordinate + this.width, this.getCenterYCoordinate(), playerStats.getAttackType(), this);
    }

    public float getDamage() {
        float attackDamage = PlayerStats.getInstance().getBaseDamage() * this.bonusDamageMultiplier;
        if (attackDamage < 0.05) {
            return 0.05f;
        } else {
            return attackDamage;
        }
    }

    public float getCritModifier() {
        return this.critDamageModifier;
    }

    private void haltPrimaryFiring() {
        primaryGun.stopFiring(this);
    }

    private void haltSecondaryFiring() {
        secondaryGun.stopFiring(this);
    }

    private void fireSpecialAttack() {
        secondaryGun.fire(this.getCenterXCoordinate(), this.getCenterYCoordinate(),
                playerStats.getPlayerSpecialAttackType(), this);
    }

    public void repairHealth(float healAmount) {
        changeHitPoints(healAmount);
    }

    public void repairShields(float healAmount) {
        changeShieldHitpoints(healAmount);
    }

    public void addFollowingSpecialAttack(SpecialAttack specialAttack) {
        this.playerFollowingSpecialAttacks.add(specialAttack);
    }

    public SpriteAnimation getExhaustAnimation() {
        return this.exhaustAnimation;
    }


    public synchronized void keyPressed(KeyEvent e) {
        InputBindings bindings = SettingsManager.getInstance().getSettings().getInputBindings();
        int holdFireKey = bindings.getKey(BindableAction.HOLD_FIRE);
        int specialKey = bindings.getKey(BindableAction.SPECIAL_ATTACK);
        // The bound hold fire key toggles auto attack, once per press (holding it repeats the key event), with the same 1 s guard as the controller button
        if (holdFireKey != KeyEvent.VK_UNDEFINED && e.getKeyCode() == holdFireKey && !pressedKeys.contains(holdFireKey)
                && System.currentTimeMillis() - lastKeyboardHoldFireToggleMillis > 1000) {
            lastKeyboardHoldFireToggleMillis = System.currentTimeMillis();
            keyboardHoldFire = !keyboardHoldFire;
        }
        pressedKeys.add(e.getKeyCode());
        if (!pressedKeys.isEmpty()) {
            for (Iterator<Integer> it = pressedKeys.iterator(); it.hasNext(); ) {
                int pressedKey = it.next();
                if (specialKey != KeyEvent.VK_UNDEFINED && pressedKey == specialKey) { //0 means nothing is bound
                    fireSpecialAttack();
                }
                switch (pressedKey) {
                    case (KeyEvent.VK_A):
                    case (KeyEvent.VK_LEFT):
                        moveLeftQuick(1);
                        break;
                    case (KeyEvent.VK_D):
                    case (KeyEvent.VK_RIGHT):
                        moveRightQuick(1);
                        break;
                    case (KeyEvent.VK_W):
                    case (KeyEvent.VK_UP):
                        moveUpQuick(1);
                        break;
                    case (KeyEvent.VK_S):
                    case (KeyEvent.VK_DOWN):
                        moveDownQuick(1);
                        break;
                    case (KeyEvent.VK_SHIFT):
                        if (DevTestSettings.alloweSuicidebutton && GameState.getInstance().getGameState() == GameStatusEnums.Playing) {
                            this.takeDamage(1000000000f);
                        }
                        break;
                    case (KeyEvent.VK_Y):
                        if (DevTestSettings.enablePortalCheatKey) {
                            spawnPortal();
                        }
                        break;
                }
            }
        }
    }

    //Cheat code method
    private void spawnPortal() {
        DirectorManager.getInstance().setEnabled(false);
        if (LevelManager.getInstance().getLevelType().equals(LevelTypes.Boss)) {
            GameState.getInstance().setGameState(GameStatusEnums.Show_Level_Score_Card);
        } else {
            GameState.getInstance().setGameState(GameStatusEnums.Level_Finished);
        }

    }

    public synchronized void keyReleased(KeyEvent e) {
        pressedKeys.remove(e.getKeyCode());
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) {
            haltMoveLeft();
        }
        if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) {
            haltMoveRight();
        }
        if (key == KeyEvent.VK_W || key == KeyEvent.VK_UP) {
            haltMoveUp();
        }
        if (key == KeyEvent.VK_S || key == KeyEvent.VK_DOWN) {
            haltMoveDown();
        }
        int specialKey = SettingsManager.getInstance().getSettings().getInputBindings().getKey(BindableAction.SPECIAL_ATTACK);
        if (specialKey != KeyEvent.VK_UNDEFINED && key == specialKey) {
            haltSecondaryFiring();
        }
    }

    // Called by GameBoard every loop. The ship reads its seat's current controller, so a controller that left and came back drives it again.
    private boolean isFiringPrimary = false;
    private boolean keyboardHoldFire = false;
    private long lastKeyboardHoldFireToggleMillis = 0; //Real time, like the controller toggle, so a game clock reset cannot block it
    private boolean isFiringSecondary = false;

    public void update() {
        ControllerInputReader controllerInputReader = seat.getReader(); //null when the seat has no real controller

        // Direction is worked out from scratch each tick: the stick where it steers, else (seat 1 only) the held keys, else standing still
        boolean keyboardSeat = seat.getNumber() == 1;
        directionx = 0;
        directiony = 0;

        if (controllerInputReader != null && controllerInputReader.isInputActive(ControllerInputEnums.MOVE_LEFT)) {
            moveLeftQuick(controllerInputReader.getxAxisValue());
        } else if (controllerInputReader != null && controllerInputReader.isInputActive(ControllerInputEnums.MOVE_RIGHT)) {
            moveRightQuick(controllerInputReader.getxAxisValue());
        } else if (keyboardSeat) {
            boolean left = pressedKeys.contains(KeyEvent.VK_A) || pressedKeys.contains(KeyEvent.VK_LEFT);
            boolean right = pressedKeys.contains(KeyEvent.VK_D) || pressedKeys.contains(KeyEvent.VK_RIGHT);
            if (left && !right) {
                moveLeftQuick(1);
            } else if (right && !left) {
                moveRightQuick(1);
            }
        }

        if (controllerInputReader != null && controllerInputReader.isInputActive(ControllerInputEnums.MOVE_UP)) {
            moveUpQuick(controllerInputReader.getyAxisValue());
        } else if (controllerInputReader != null && controllerInputReader.isInputActive(ControllerInputEnums.MOVE_DOWN)) {
            moveDownQuick(controllerInputReader.getyAxisValue());
        } else if (keyboardSeat) {
            boolean up = pressedKeys.contains(KeyEvent.VK_W) || pressedKeys.contains(KeyEvent.VK_UP);
            boolean down = pressedKeys.contains(KeyEvent.VK_S) || pressedKeys.contains(KeyEvent.VK_DOWN);
            if (up && !down) {
                moveUpQuick(1);
            } else if (down && !up) {
                moveDownQuick(1);
            }
        }

        // Firing: the controller's bound fire button or auto attack, and for seat 1 also the bound fire key held or the keyboard's auto attack (the bound hold fire key)
        boolean captain = PlayerStats.getInstance().getPlayerClass().equals(PlayerClass.Captain);
        int fireKey = SettingsManager.getInstance().getSettings().getInputBindings().getKey(BindableAction.FIRE);
        boolean fireHeld = (controllerInputReader != null && controllerInputReader.isInputActive(ControllerInputEnums.FIRE))
                || (keyboardSeat && fireKey != KeyEvent.VK_UNDEFINED && pressedKeys.contains(fireKey));
        boolean autoAttack = captain && ((controllerInputReader != null && controllerInputReader.isInputActive(ControllerInputEnums.HOLD_FIRE))
                || (keyboardSeat && keyboardHoldFire));
        boolean specialHeld = controllerInputReader != null && controllerInputReader.isInputActive(ControllerInputEnums.SPECIAL_ATTACK);

        if (GameState.getInstance().getGameState() != GameStatusEnums.Paused && GameState.getInstance().getGameState() != GameStatusEnums.Dying) {
            if (fireHeld || autoAttack) {
                startPrimaryFiring();
                isFiringPrimary = true;
            }
            if (specialHeld) {
                fireSpecialAttack();
                isFiringSecondary = true;
            }
        }

        if (isFiringPrimary && !fireHeld) {
            haltPrimaryFiring();
            isFiringPrimary = false;
        }

        if (isFiringSecondary && !specialHeld) {
            haltSecondaryFiring();
            isFiringSecondary = false;
        }
    }

    private void moveLeftQuick(float multiplier) {
        directionx = -(Math.abs(multiplier) * this.getMovementSpeed());
    }

    public void stopMoving() {
        directionx = 0;
        directiony = 0;
    }

    public EffectInterface initIgniteEffect() {
        SpaceShip spaceShip = PlayerManager.getInstance().getRandomSpaceShip();
        float duration = PlayerStats.getInstance().getIgniteDuration() * spaceShip.getIgniteDurationModifier();
        float damage = PlayerStats.getInstance().getIgniteDamage() * spaceShip.getIgniteDamageModifier();
        return new DamageOverTime(damage, duration, EffectIdentifiers.Ignite);
    }

    private void haltMoveLeft() {
        directionx = 0;
    }


    private void moveRightQuick(float multiplier) {
        directionx = Math.abs(multiplier) * this.getMovementSpeed();
    }

    private void haltMoveRight() {
        directionx = 0;
    }


    private void moveUpQuick(float multiplier) {
        directiony = -(Math.abs(multiplier) * this.getMovementSpeed());
    }

    private void haltMoveUp() {
        directiony = 0;
    }


    private void moveDownQuick(float multiplier) {
        directiony = Math.abs(multiplier) * this.getMovementSpeed();
    }

    private void haltMoveDown() {
        directiony = 0;
    }

    public void addPlayerFollowingAnimation(SpriteAnimation spriteAnimation) {
        if (!this.playerFollowingAnimations.contains(spriteAnimation)) {
            playerFollowingAnimations.add(spriteAnimation);
        }
    }

    public boolean isImmune() {
        return isImmune;
    }

    public void setImmune(boolean immune) {
        isImmune = immune;
    }

    @Override
    public float getCurrentHitpoints() {
        return currentHitpoints;
    }

    @Override
    public float getMaxHitPoints() {
        float bonus = 0;
        if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.Consume) != null) {
            bonus = Consume.currentMaxHpBonus;
        }

        return PlayerStats.getInstance().getMaxHitPoints() * maxHitpointsModifier + bonus;
    }

    public PrimaryPlayerGun getPrimaryGun() {
        return primaryGun;
    }

    public SecondaryPlayerGun getSecondaryGun() {
        return secondaryGun;
    }

    public double getLastTimeCollisionDamageTaken() {
        return lastTimeCollisionDamageTaken;
    }

    public void setLastTimeCollisionDamageTaken(double lastTimeCollisionDamageTaken) {
        this.lastTimeCollisionDamageTaken = lastTimeCollisionDamageTaken;
    }

    public float getAttackSpeedModifier() {
        return (super.attackSpeedBonusPercentage) * 0.01f; //transform percentage back into a modifier, only used by bigiron so far
    }

    public float getMovementSpeedModifier() {
        return movementSpeedModifier;
    }

    // Pulls the spaceship towards the given point during its next update only. strength is in pixels per update
    public void applyGravityPull(int xCoordinate, int yCoordinate, float strength) {
        float directionX = xCoordinate - this.getCenterXCoordinate();
        float directionY = yCoordinate - this.getCenterYCoordinate();
        float distance = (float) Math.sqrt(directionX * directionX + directionY * directionY);
        if (distance <= strength) {
            return; // Already at the point, pulling would only make it jitter around it
        }
        gravityPullX = (directionX / distance) * strength;
        gravityPullY = (directionY / distance) * strength;
    }

    //True when the player is steering this tick, knockback and other forced movement don't count
    public boolean isMovingFromPlayerInput() {
        return directionx != 0 || directiony != 0;
    }

    public void modifyMovementSpeedModifier(float movementSpeedModifier) {
        this.movementSpeedModifier += movementSpeedModifier;
    }

    public float getProtossConstructionSpeedModifier() {
        return protossConstructionSpeedModifier;
    }

    public void modifyProtossConstructionSpeedModifier(float protossConstructionSpeedModifier) {
        this.protossConstructionSpeedModifier += protossConstructionSpeedModifier;
    }

    public float getThornsDamageModifier() {
        return thornsDamageModifier;
    }

    public void modifyThornsDamageModifier(float thornsDamageModifier) {
        this.thornsDamageModifier += thornsDamageModifier;
    }

    public float getIgniteDamageModifier() {
        return igniteDamageModifier;
    }

    public void modifyIgniteDamageModifier(float igniteDamageModifier) {
        this.igniteDamageModifier += igniteDamageModifier;
    }

    public float getDroneDamageModifier() {
        return this.droneDamageModifier;
    }

    public void modifyDroneDamageModifier(float droneDamageModifier) {
        this.droneDamageModifier += droneDamageModifier;
    }

    public float getDroneSpeedModifier() {
        return this.droneSpeedModifier;
    }

    public void modifyDroneSpeedModifier(float droneSpeedModifier) {
        this.droneSpeedModifier += droneSpeedModifier;
    }

    public float getMovementSpeed() {
        if (PlayerStats.getInstance().getPlayerClass().equals(PlayerClass.Carrier)) {
            return 2.5f * this.movementSpeedModifier; //todo voor de carrier move speed is dit een hele dirty hack
        }

        return PlayerStats.baseMoveSpeed * this.movementSpeedModifier;
    }


    public int getMaxSpecialAttackCharges() {
        return maxSpecialAttackCharges;
    }

    public void setMaxSpecialAttackCharges(int maxSpecialAttackCharges) {
        this.maxSpecialAttackCharges = maxSpecialAttackCharges;
    }

    public void modifySpecialAttackRechargeCooldown(float v) {
        this.specialAttackRechargeCooldownModifier += v;
    }

    public float getSpecialAttackRechargeCooldownModifier() {
        return specialAttackRechargeCooldownModifier;
    }

    public float getSpecialAttackDamage() {
        return ((PlayerStats.getInstance().getBaseDamage() * this.specialAttackDamageModifier) * this.bonusDamageMultiplier);
    }

    public void modifySpecialAttackDamageModifier(float modifier) {
        this.specialAttackDamageModifier += modifier;
    }

    public void modifyFuelCannisterUsageMultiplier(float modifier) {
        this.fuelCannisterUsageModifier += modifier;
    }

    public float getFuelCannisterUsageModifier() {
        return fuelCannisterUsageModifier;
    }

    public void modifyFuelCannisterMaxCapacityModifier(float modifier) {
        this.fuelCannisterMaxCapacityModifier += modifier;
    }

    public float getFuelCannisterMaxCapacityModifier() {
        return fuelCannisterMaxCapacityModifier;
    }

    public void modifyFuelCannisterRegenMultiplier(float modifier) {
        this.fuelCannisterRegenModifier += modifier;
    }

    public float getFuelCannisterRegenModifier() {
        return fuelCannisterRegenModifier;
    }

    public void modifyDroneOrbitRadius(float modifier) {
        this.droneOrbitRadius += modifier;
    }

    public float getDroneOrbitRadius() {
        return droneOrbitRadius;
    }

    public void setDroneType(DroneTypes droneTypes) {
        this.droneTypes = droneTypes;
    }

    public DroneTypes getDroneType() {
        return droneTypes;
    }

    public void modifyShieldRegenModifier(float modifier) {
        this.shieldRegenModifier += modifier;
    }

    public float getShieldRegenModifier() {
        return shieldRegenModifier;
    }

    public boolean isContinueShieldRegenThroughDamage() {
        return continueShieldRegenThroughDamage;
    }

    public void setContinueShieldRegenThroughDamage(boolean continueShieldRegenThroughDamage) {
        this.continueShieldRegenThroughDamage = continueShieldRegenThroughDamage;
    }

    public void modifyIgniteDurationModifier(float modifier) {
        this.igniteDurationModifier += modifier;
    }

    public float getIgniteDurationModifier() {
        return this.igniteDurationModifier;
    }

    public void modifyCritDamageModifier(float modifier) {
        this.critDamageModifier += modifier;
    }

    public float getCritDamageModifier() {
        return this.critDamageModifier;
    }

    public float getProtossShipBuilderTimer() {
        return protossShipBuilderTimer;
    }

    public float getProtossShipBuildTime() {
        return protossShipBuildTime;
    }

    public int getShuttleCount() {
        return shuttleCount;
    }

    public void setShuttleCount(int shuttleCount) {
        this.shuttleCount = shuttleCount;
    }

    public int getArbiterCount() {
        return arbiterCount;
    }

    public void setArbiterCount(int arbiterCount) {
        this.arbiterCount = arbiterCount;
    }

    public int getCorsairCount() {
        return corsairCount;
    }

    public void setCorsairCount(int corsairCount) {
        this.corsairCount = corsairCount;
    }

    public int getScoutCount() {
        return scoutCount;
    }

    public void setScoutCount(int scoutCount) {
        this.scoutCount = scoutCount;
    }

    public ImageEnums getElectroShredImageEnum() {
        if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.AnionInverter) != null) {
            return ImageEnums.NegativeElectroShred;
        } else if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.ElectricSupercharger) != null) {
            return ImageEnums.ElectroShredImproved;
        } else {
            return ImageEnums.Electroshred;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        SpaceShip spaceShip = (SpaceShip) o;
        return Objects.equals(seat, spaceShip.seat);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), seat);
    }

    public boolean isAllowedToAttack() {
        return isAllowedToAttack;
    }

    public void setAllowedToAttack(boolean allowedToAttack) {
        isAllowedToAttack = allowedToAttack;
    }

    public float getMaxHitpointsModifier() {
        return maxHitpointsModifier;
    }

    public void setMaxHitpointsModifier(float maxHitpointsModifier) {
        this.maxHitpointsModifier = maxHitpointsModifier;
    }

    public int getBonusBileBits() {
        return bonusBileBits;
    }

    public void addBonusBileBits(int bonusBileBits) {
        this.bonusBileBits += bonusBileBits;
    }

    public float getBileBitSpeedModifier() {
        return bileBitSpeedModifier;
    }

    public void modifyBileBitSpeedModifier(float modifier){
        this.bileBitSpeedModifier += modifier;
    }


    public float getBileBitTravelRangeModifier() {
        return bileBitTravelRangeModifier;
    }

    public void modifyBileBitTravelRangeModifier(float modifier){
        this.bileBitTravelRangeModifier += modifier;
    }
}