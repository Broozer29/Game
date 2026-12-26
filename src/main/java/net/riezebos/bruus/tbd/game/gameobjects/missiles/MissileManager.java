package net.riezebos.bruus.tbd.game.gameobjects.missiles;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.Enemy;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.EnemyManager;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.FriendlyManager;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.PlaceholderDrone;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.drones.Drone;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.drones.droneTypes.protoss.ProtossUtils;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.laserbeams.Laserbeam;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.laserbeams.LaserbeamIndicator;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.missiletypes.ReflectiveBlocks;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.FireShield;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.FlameThrower;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.FrontShield;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.SpecialAttack;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.items.BarrierBackfire;
import net.riezebos.bruus.tbd.game.movement.MovementConfiguration;
import net.riezebos.bruus.tbd.game.movement.Point;
import net.riezebos.bruus.tbd.game.movement.pathfinders.PathFinder;
import net.riezebos.bruus.tbd.game.movement.pathfinders.StraightLinePathFinder;
import net.riezebos.bruus.tbd.game.util.ThornsDamageDealer;
import net.riezebos.bruus.tbd.game.util.VisualLayer;
import net.riezebos.bruus.tbd.game.util.collision.CollisionDetector;
import net.riezebos.bruus.tbd.game.util.collision.CollisionInfo;
import net.riezebos.bruus.tbd.game.util.performancelogger.PerformanceLogger;
import net.riezebos.bruus.tbd.game.util.performancelogger.PerformanceLoggerManager;
import net.riezebos.bruus.tbd.visualsandaudio.objects.AnimationManager;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;


public class MissileManager {

    private static MissileManager instance = new MissileManager();
    private EnemyManager enemyManager = EnemyManager.getInstance();
    private AnimationManager animationManager = AnimationManager.getInstance();
    private PlayerManager playerManager = PlayerManager.getInstance();
    private CollisionDetector collisionDetector = CollisionDetector.getInstance();
    private CopyOnWriteArrayList<Missile> missiles = new CopyOnWriteArrayList<Missile>();
    private CopyOnWriteArrayList<SpecialAttack> specialAttacks = new CopyOnWriteArrayList<SpecialAttack>();
    private CopyOnWriteArrayList<Laserbeam> laserbeams = new CopyOnWriteArrayList<>();
    private List<LaserbeamIndicator> laserbeamIndicators = new ArrayList<>();
    private MissileSpatialGrid missileGrid = new MissileSpatialGrid();
    private PerformanceLogger performanceLogger = null;
    private static float laserBeamCooldownBetweenHits = 0.045f;


    private MissileManager() {
        this.performanceLogger = new PerformanceLogger("Missile Manager");
    }

    public static MissileManager getInstance() {
        return instance;
    }

    public void resetManager() {
        for (Missile missile : missiles) {
            missile.setVisible(false);
        }

        for (SpecialAttack specialAttack : specialAttacks) {
            specialAttack.setVisible(false);
        }

        for (Laserbeam laserbeam : laserbeams) {
            laserbeam.setVisible(false);
        }

        for (LaserbeamIndicator laserbeamIndicator : laserbeamIndicators) {
            laserbeamIndicator.setActive(false);
        }

        removeInvisibleProjectiles();

        laserbeamIndicators.clear();
        missiles.clear();
        specialAttacks.clear();
        laserbeams.clear();
        missileGrid.clear();
        performanceLogger.reset();
    }


    private void initManagersIfNull() {
        if (enemyManager == null) {
            enemyManager = EnemyManager.getInstance();
        }

        if (animationManager == null) {
            animationManager = AnimationManager.getInstance();
        }

        if (playerManager == null) {
            playerManager = PlayerManager.getInstance();
        }
    }

    public void updateGameTick() {
        initManagersIfNull();
        PerformanceLoggerManager.timeAndLog(performanceLogger, "Move Missiles", this::moveMissiles);
        PerformanceLoggerManager.timeAndLog(performanceLogger, "Remove Invisible Projects", this::removeInvisibleProjectiles);
        PerformanceLoggerManager.timeAndLog(performanceLogger, "Trigger Missile Actions", this::triggerMissileActions);
        PerformanceLoggerManager.timeAndLog(performanceLogger, "Check Missile Collision", this::checkMissileCollisions);
        PerformanceLoggerManager.timeAndLog(performanceLogger, "Update Laserbeams", this::updateLaserBeams);
    }


    private void updateLaserBeams() {
        laserbeamIndicators.removeIf(laserbeamIndicator -> !laserbeamIndicator.isActive() || laserbeamIndicator.getOwner() == null || !laserbeamIndicator.getOwner().isVisible());
        laserbeams.removeIf(laserbeam -> !laserbeam.isVisible());

        for (Laserbeam laserbeam : laserbeams) {
            if (!laserbeam.getOwner().isVisible()) {
                laserbeam.setVisible(false);
            }

            laserbeam.update();
            for (SpaceShip spaceship : PlayerManager.getInstance().getAllSpaceShips()) {
                CollisionInfo collisionInfo = CollisionDetector.getInstance().detectCollision(spaceship, laserbeam);
                if (collisionInfo.isCollided()) {
                    if (laserbeam.isBlocksMovement()) {
                        spaceship.resetToPreviousPosition();
                        spaceship.applyKnockback(collisionInfo, laserbeam.getKnockBackStrength());
                    }


                    if (GameState.getInstance().getGameSeconds() - spaceship.getLastTimeDamageTakenFromLaserbeams() >= laserBeamCooldownBetweenHits) {
                        spaceship.takeDamage(laserbeam.getDamage());
                        spaceship.setLastTimeDamageTakenFromLaserbeams(GameState.getInstance().getGameSeconds());
                    }
                }


                //check all protoss drones, list is only filled if the playerclass is carrier
                for (Drone drone : FriendlyManager.getInstance().getAllProtossDrones(spaceship)) {
                    double currentTime = GameState.getInstance().getGameSeconds();
                    double timeSinceLastDamage = currentTime - drone.getLastTimeDamageTakenFromLaserbeams();
                    // Only check for collisions if enough time has passed since the last damage
                    if (timeSinceLastDamage >= laserBeamCooldownBetweenHits) {
                        collisionInfo = CollisionDetector.getInstance().detectCollision(drone, laserbeam);

                        if (collisionInfo.isCollided()) {
                            drone.takeDamage(laserbeam.getDamage());
                            drone.setLastTimeDamageTakenFromLaserbeams(currentTime);
                        }
                    }
                }
            }

            for (PlaceholderDrone station : FriendlyManager.getInstance().getFriendlyStations()) {
                CollisionInfo collisionInfo = CollisionDetector.getInstance().detectCollision(station, laserbeam);
                if (collisionInfo.isCollided() && GameState.getInstance().getGameSeconds() - station.getLastTimeDamageTakenFromLaserbeams() >= laserBeamCooldownBetweenHits) {
                    station.takeDamage(laserbeam.getDamage());
                    station.setLastTimeDamageTakenFromLaserbeams(GameState.getInstance().getGameSeconds());
                }
            }
        }

    }


    private void removeInvisibleProjectiles() {
        missiles.removeIf(missile -> !missile.isVisible());
        specialAttacks.removeIf(missile -> !missile.isVisible());
        laserbeams.removeIf(missile -> !missile.isVisible());
    }

    private void moveMissiles() {
        for (Missile missile : missiles) {
            if (missile.isVisible()) {
                missile.move();
                missile.updateGameObjectEffects();
            }
        }
    }

    private void checkMissileCollisions() {
        // Missiles only test the missiles near them, see checkMissileCollisionWithMissiles
        missileGrid.rebuild(missiles);

        for (Missile missile : missiles) {
            if (missile.isVisible()) {
                if (missile.isNeutral()) { //
                    checkMissileCollisionWithPlayer(missile);
                    checkMissileCollisionWithEnemies(missile);
                } else if (missile.isFriendly()) {  //Then generic friendly missiles on enemies
                    checkMissileCollisionWithEnemies(missile);
                } else { // Then generic enemy missiles on friendlies
                    checkMissileCollisionWithPlayer(missile);
                }

                if (!missile.isFriendly()) { //removes checking with friendly missiles and thus saves some performance
                    checkMissileCollisionWitFriendlyStations(missile);
                }
                if (checksOtherMissiles(missile)) {
                    checkMissileCollisionWithMissiles(missile);
                }
            }
        }

        // Handle special attacks
        for (SpecialAttack specialAttack : specialAttacks) {
            if (specialAttack.getAnimation().isVisible()) {
                //todo slordige implementatie van neutral in deze if statements
                if (specialAttack.isFriendly() || specialAttack.isNeutral()) {
                    checkSpecialAttackWithEnemyCollision(specialAttack);
                    checkSpecialAttackWithEnemyMissileCollision(specialAttack);
                } else if (!specialAttack.isFriendly() || specialAttack.isNeutral()) {
                    for (SpaceShip spaceship : PlayerManager.getInstance().getAllSpaceShips()) {
                        specialAttack.checkEnemySpecialAttackCollision(spaceship);
                    }
                    checkEnemySpecialAttackMissileCollision(specialAttack);
                    checkSpecialAttackWithFriendlyStationCollision(specialAttack);
                }


                //todo uitvogelen waarom shielbearer shields soms blijven bestaan
                if (specialAttack instanceof FrontShield frontShield) {
                    if (!frontShield.getOwnerOrCreator().isVisible() && !frontShield.isDissipating()) {
                        frontShield.startDissipating();
                        System.out.println("Frontshield is handmatig in de missile manager verwijderd, dit zou niet mogen gebeuren en moet in de shieldbearer opgelost worden");
                    }
                }
            }
        }
    }


    private void checkEnemySpecialAttackMissileCollision(SpecialAttack specialAttack) {
        if (specialAttack.getSpecialAttackMissiles().isEmpty() && specialAttack.isDestroysMissiles()) {
            for (Missile missile : missiles) {
                if (missile.isFriendly()) {
                    CollisionInfo collisionInfo = collisionDetector.detectCollision(missile, specialAttack);
                    if (collisionInfo != null) {
                        missile.destroyMissile();
                    }
                }
            }
        }
    }

    // Checks collision between special attacks and enemies
    private void checkSpecialAttackWithEnemyCollision(SpecialAttack specialAttack) {
        for (Enemy enemy : enemyManager.getEnemies()) {
            CollisionInfo collisionInfo = collisionDetector.detectCollision(enemy, specialAttack);
            if (collisionInfo != null) {
                specialAttack.tryDealDamageAndApplyEffects(enemy, collisionInfo);
            }
        }
    }

    // Checks collision between special attacks and enemies
    private void checkSpecialAttackWithFriendlyStationCollision(SpecialAttack specialAttack) {
        for (PlaceholderDrone station : FriendlyManager.getInstance().getFriendlyStations()) {
            CollisionInfo collisionInfo = collisionDetector.detectCollision(station, specialAttack);
            if (collisionInfo != null) {
                specialAttack.tryDealDamageAndApplyEffects(station, collisionInfo);
            }
        }
    }


    // Checks collision between special attacks and enemy missiles
    private void checkSpecialAttackWithEnemyMissileCollision(SpecialAttack specialAttack) {
        if (specialAttack.getSpecialAttackMissiles().isEmpty() &&
                (specialAttack.isDestroysMissiles() || specialAttack.isDamagesMissiles())) {
            for (Missile missile : missiles) {
                if (!missile.isFriendly() && collisionDetector.detectCollision(missile, specialAttack) != null) {
                    if (specialAttack.isDestroysMissiles() && missile.isDestructable()) {
                        missile.destroyMissile();
                    } else if (specialAttack.isDamagesMissiles() && missile.isDamageable()) {
                        missile.takeDamage(getSpecialAttackMissileDamage(specialAttack, missile)); //min 1 for flamethrower/mutalisk interaction
                    }
                }

            }
        }
    }

    private float getSpecialAttackMissileDamage(SpecialAttack specialAttack, Missile missile) {
        if ((specialAttack instanceof FlameThrower || specialAttack instanceof FireShield) && missile.getMissileEnum().equals(MissileEnums.ReflectiveBlocks)) {
            return Math.max(1, missile.getMaxHitPoints() * (specialAttack.getMaxHPDamagePercentageForMissiles() * 0.25f));
        }

        return Math.max(1, missile.getMaxHitPoints() * specialAttack.getMaxHPDamagePercentageForMissiles());
    }

    private void checkMissileCollisionWithEnemies(Missile missile) {
        for (Enemy enemy : enemyManager.getEnemies()) {
            CollisionInfo collisionInfo = collisionDetector.detectCollision(missile, enemy);
            if (collisionInfo != null) {
                if (!missile.hasCollidedBeforeWith(enemy)) {
                    missile.applyBeforeCollisionItemEffects(enemy, collisionInfo);
                    missile.handleCollision(enemy);
                    missile.applyAfterCollisionItemEffects(enemy, collisionInfo);
                }

            }
        }
    }


    private void checkMissileCollisionWithPlayer(Missile missile) {
        for (SpaceShip spaceship : playerManager.getAllSpaceShips()) {
            CollisionInfo collisionInfo = collisionDetector.detectCollision(missile, spaceship);
            if (collisionInfo != null) {

                BarrierBackfire barrierBackfire = (BarrierBackfire) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.BarrierBackfire);
                if (barrierBackfire != null && barrierBackfire.attemptToReflectMissile(missile)
                        && spaceship.getCurrentShieldPoints() > 0) {
                    ThornsDamageDealer.getInstance().reflectMissile(spaceship, missile);
                    return; //don't want to continue since we reflected/blocked the missile
                }

                missile.handleCollision(spaceship);

                if (missile.getKnockbackStrength() > 0) {
                    spaceship.applyKnockback(collisionInfo, missile.getKnockbackStrength());
                }
            }

            checkMissileCollisionWithDrones(missile, spaceship);
        }
    }


    private void checkMissileCollisionWitFriendlyStations(Missile missile) {
        for (PlaceholderDrone station : FriendlyManager.getInstance().getFriendlyStations()) {
            CollisionInfo collisionInfo = collisionDetector.detectCollision(missile, station);
            if (collisionInfo != null) {
                missile.handleCollision(station);
            }
        }
    }

    private void checkMissileCollisionWithDrones(Missile missile, SpaceShip spaceship) {
        for (Drone drone : FriendlyManager.getInstance().getAllProtossDrones(spaceship)) {
            CollisionInfo collisionInfo = collisionDetector.detectCollision(missile, drone);
            if (collisionInfo != null) {
                missile.setShowDamage(false);
                missile.handleCollision(drone);
                drone.setShowHealthBar(true);
                ProtossUtils.getInstance().handleProtossThorns(missile.getOwnerOrCreator());
            }
        }


    }


    private void checkMissileCollisionWithMissiles(Missile missile) {
        if (checksOtherMissiles(missile)) {
            // Only the missiles in the same grid cells can touch this missile, so the rest of the list is skipped
            List<Missile> nearbyMissiles = missileGrid.getNearbyMissiles(missile);
            if (missile.isFriendly()) {
                //Check for all nearby non-friendly missiles, this is used by friendly missiles
                for (Missile enemyMissile : nearbyMissiles) {
                    if (!enemyMissile.isFriendly()) {
                        CollisionInfo collisionInfo = collisionDetector.detectCollision(missile, enemyMissile);
                        if (collisionInfo != null) {

                            if (enemyMissile instanceof ReflectiveBlocks reflectiveBlocks) {
                                handleReflection(missile, reflectiveBlocks);
                            } else if (missile instanceof ReflectiveBlocks reflectiveBlocks) {
                                handleReflection(enemyMissile, reflectiveBlocks);
                            } else if (missile.isDeletesMissiles() && enemyMissile.isDestructable()) {
                                enemyMissile.destroyMissile();
                            } else if (missile.isDamageable()) {
                                enemyMissile.dealDamageToGameObject(missile);
                                enemyMissile.destroyMissile();
                            }
                        }
                    }

                }

                // Also check same-team missiles if this missile has been reflected
                if (missile.getTimesReflected() > 0) {
                    for (Missile friendlyMissile : nearbyMissiles) {
                        if (friendlyMissile.isFriendly() && friendlyMissile instanceof ReflectiveBlocks reflectiveBlocks) {
                            CollisionInfo collisionInfo = collisionDetector.detectCollision(missile, friendlyMissile);
                            if (collisionInfo != null) {
                                handleReflection(missile, reflectiveBlocks);
                            }
                        }
                    }
                }
            } else {
                //Check for all nearby friendly missiles, this is used by enemy missiles
                for (Missile friendlyMissile : nearbyMissiles) {
                    if (friendlyMissile.isFriendly()) {
                        CollisionInfo collisionInfo = collisionDetector.detectCollision(missile, friendlyMissile);
                        if (collisionInfo != null) {

                            if (friendlyMissile instanceof ReflectiveBlocks reflectiveBlocks) {
                                handleReflection(missile, reflectiveBlocks);
                            } else if (missile instanceof ReflectiveBlocks reflectiveBlocks) {
                                handleReflection(friendlyMissile, reflectiveBlocks);
                            } else if (missile.isDeletesMissiles() && friendlyMissile.isDestructable()) {
                                friendlyMissile.destroyMissile();
                            } else if (missile.isDamageable()) {
                                friendlyMissile.dealDamageToGameObject(missile);
                                friendlyMissile.destroyMissile();
                            }
                        }
                    }
                }

                // Also check same-team missiles if this missile has been reflected
                if (missile.getTimesReflected() > 0) {
                    for (Missile enemyMissile : nearbyMissiles) {
                        if (!enemyMissile.isFriendly() && enemyMissile instanceof ReflectiveBlocks reflectiveBlocks) {
                            CollisionInfo collisionInfo = collisionDetector.detectCollision(missile, enemyMissile);
                            if (collisionInfo != null) {
                                handleReflection(missile, reflectiveBlocks);
                            }
                        }
                    }
                }
            }
        }
    }

    // Only missiles that act on other missiles, or can be damaged by them, need their own missile check.
    // A missile that can only be destroyed is handled by the check of the missile destroying it, and reflective blocks
    // are damageable so they reflect it from their own check. Reflected missiles keep their check for same-team blocks.
    private boolean checksOtherMissiles(Missile missile) {
        return missile.isDeletesMissiles() || missile.isDamageable()
                || (missile.isDestructable() && missile.getTimesReflected() > 0);
    }

    private void handleReflection(Missile nonReflectiveMissile, Missile reflectiveMissile) {
        if (reflectiveMissile instanceof ReflectiveBlocks reflectiveBlocks) {
            reflectiveBlocks.reflectMissile(nonReflectiveMissile);
        }
    }


    private void triggerMissileActions() {
        for (Missile missile : missiles) {
            missile.missileAction();
        }

        for (SpecialAttack specialAttack : specialAttacks) {
            specialAttack.updateSpecialAttackEnemyCollisionList();
            specialAttack.updateSpecialAttack();
        }
    }

    public void addSpecialAttack(SpecialAttack specialAttack) {
        this.specialAttacks.add(specialAttack);
    }

    public List<Missile> getMissiles() {
        return missiles;
    }

    public List<Missile> getMissilesByAllegiance(boolean friendly) {
        return missiles.stream().filter(missile -> missile.isFriendly() == friendly).toList();
    }

    public List<SpecialAttack> getSpecialAttacks() {
        return specialAttacks;
    }

    public List<SpecialAttack> getSpecialAttacksByAnimationLayer(VisualLayer layer) {
        return specialAttacks.stream().filter(specialAttack -> specialAttack.getVisualLayer().equals(layer)).collect(Collectors.toList());
    }

    public void addExistingMissile(Missile missile) {
        this.missiles.add(missile);
    }

    public CopyOnWriteArrayList<Laserbeam> getLaserbeams() {
        return laserbeams;
    }

    public void addLaserBeam(Laserbeam laserbeam) {
        if (!this.laserbeams.contains(laserbeam)) {
            laserbeams.add(laserbeam);
        }
    }

    public PerformanceLogger getPerformanceLogger() {
        return this.performanceLogger;
    }

    public static Missile createMissileToClosestPlayerFromCenter(GameObject gameObject, float missileSpeed) {
        return createMissileToSpecificTargetFromCenter(gameObject, PlayerManager.getInstance().getClosestSpaceShip(gameObject), missileSpeed);
    }

    public static Missile createMissileToSpecificTargetFromCenter(GameObject owner, GameObject target, float missileSpeed) {
        if (target == null) {
            target = PlayerManager.getInstance().getClosestSpaceShip(owner);
        }

        MissileEnums missileType = MissileEnums.DefaultLaserBullet;
        // The charging up attack animation has finished, create and fire the missile
        //Create the sprite configuration which gets upgraded to spriteanimation if needed by the MissileCreator
        SpriteConfiguration spriteConfiguration = MissileCreator.getInstance().createMissileSpriteConfig(owner.getCenterXCoordinate(), owner.getCenterYCoordinate(),
                missileType.getImageType(), 0.55f);


        PathFinder missilePathFinder = new StraightLinePathFinder();
        MovementConfiguration movementConfiguration = MissileCreator.getInstance().createMissileMovementConfig(
                missileSpeed, missilePathFinder, owner.getMovementConfiguration().getRotation()
        );


        //Create remaining missile attributes and a missile configuration
        boolean isFriendly = false;
        MissileConfiguration missileConfiguration = MissileCreator.getInstance().createMissileConfiguration(missileType,
                owner.getDamage(), missileType.getDeathOrExplosionImageEnum(), isFriendly,
                false, true, true);


        Missile missile = MissileCreator.getInstance().createMissile(spriteConfiguration, missileConfiguration, movementConfiguration);

        Point rotationCoordinates = new Point(
                target.getCenterXCoordinate() - missile.getWidth() / 2,
                target.getCenterYCoordinate() - missile.getHeight() / 2
        );

        missile.resetMovementPath();

        missile.setCenterCoordinates(owner.getCenterXCoordinate(), owner.getCenterYCoordinate());
        missile.getMovementConfiguration().setDestination(rotationCoordinates); // again because reset removes it
        missile.rotateObjectTowardsDestination(true);
        missile.setCenterCoordinates(owner.getCenterXCoordinate(), owner.getCenterYCoordinate());
        missile.setAllowedVisualsToRotate(false); //Prevent it from being rotated again by the SpriteMover

        missile.setOwnerOrCreator(owner);
        return missile;
    }

    public List<LaserbeamIndicator> getLaserbeamIndicators() {
        return laserbeamIndicators;
    }

    public void addLaserbeamIndicator(LaserbeamIndicator laserbeamIndicator) {
        this.laserbeamIndicators.add(laserbeamIndicator);
    }
}
