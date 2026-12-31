package net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.minibosses;

import net.riezebos.bruus.tbd.game.gameobjects.enemies.Enemy;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.EnemyConfiguration;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.EnemyManager;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.*;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.items.effects.effectimplementations.SpawnCoinsOnDeath;
import net.riezebos.bruus.tbd.game.movement.MovementConfiguration;
import net.riezebos.bruus.tbd.game.movement.Point;
import net.riezebos.bruus.tbd.game.movement.pathfinders.PathFinder;
import net.riezebos.bruus.tbd.game.movement.pathfinders.StraightLinePathFinder;
import net.riezebos.bruus.tbd.visualsandaudio.data.DataClass;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.AnimationManager;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

import java.util.ArrayList;
import java.util.List;

/*
    Warps in somewhere on the screen (never on top of the player) and spawns a full ring of bullets around itself.
    The bullets fly straight to its centre and disappear there. The next ring only spawns once every bullet of the
    previous ring is gone, so the radius sets the rhythm: big rings take longer to close than small ones.
    The ring grows each wave until the cap, then shrinks. Once it is back at its smallest, the boss warps elsewhere.
 */
public class CircularMiniBoss extends Enemy {

    private enum Phase {WarpingIn, Attacking}

    private Phase phase = Phase.WarpingIn;
    private boolean hasTeleported = false;
    private double warpStartTime;
    private SpriteAnimation warpInAnimation;
    private Point lastTeleportLocation = null;

    private List<Missile> currentRing = new ArrayList<>();
    private float currentRadius;
    private boolean ringIsGrowing = true;

    // Tuning values
    private float minimumRadius;
    private float maximumRadius;
    private float radiusGrowthPerRing = 20;
    private float bulletSpacing = 70; // Distance between two bullets on a ring, bigger rings get more bullets
    private float bulletMovementSpeed = 8; // Fixed, so bigger rings take longer to reach the centre
    private double maxWarpDuration = 2; // Fallback in case the warp-in animation never reports its last frame

    public CircularMiniBoss(SpriteAnimationConfiguration spriteAnimationConfiguration, EnemyConfiguration enemyConfiguration, MovementConfiguration movementConfiguration) {
        super(spriteAnimationConfiguration, enemyConfiguration, movementConfiguration);
        SpriteConfiguration explosionSpriteConfig = new SpriteConfiguration();
        explosionSpriteConfig.setxCoordinate(-500);
        explosionSpriteConfig.setyCoordinate(-500);
        explosionSpriteConfig.setScale(1);
        explosionSpriteConfig.setImageEnum(this.enemyType.getDestructionType());
        SpriteAnimationConfiguration destroyedExplosionfiguration = new SpriteAnimationConfiguration(explosionSpriteConfig, 0, false);
        this.destructionAnimation = new SpriteAnimation(destroyedExplosionfiguration);
        initBossDeathExplosions(destroyedExplosionfiguration);
        this.detonateOnCollision = false;
        this.knockbackStrength = 10;
        this.setAllowedVisualsToRotate(false);

        this.minimumRadius = Math.max(this.getWidth(), this.getHeight()) * 0.75f; // Starts close by
        this.maximumRadius = DataClass.getInstance().getPlayableWindowMaxHeight() * 0.4f;
        this.radiusGrowthPerRing = 20 + EnemyManager.getInstance().getEnemyDifficultyModifier() * 6;
        this.currentRadius = minimumRadius;

        SpawnCoinsOnDeath goldOnDeathEffect = new SpawnCoinsOnDeath(25, 3, 1.0f);
        this.addEffect(goldOnDeathEffect);
    }


    @Override
    public void fireAction() {
        this.allowedToMove = false; //should NEVER move, just teleport around
        if (isAllowedToFire()) {
            if (!hasTeleported) {
                teleportToRandomLocation(); // Spawns outside the screen, so the first warp brings it in
                return;
            }


            if (phase == Phase.WarpingIn) {
                if (isWarpInFinished() && isAllowedToFire()) {
                    phase = Phase.Attacking;
                    currentRadius = minimumRadius;
                    ringIsGrowing = true;
                    spawnRing();
                }
                return;
            }

            if (currentRing.isEmpty()) {
                advanceRadius();
            }
        }
        removeBulletsThatReachedTheCentre();
    }


    // Grows the ring until the cap, then shrinks it. Back at the smallest size, the boss warps elsewhere
    private void advanceRadius() {
        if (ringIsGrowing) {
            currentRadius = Math.min(currentRadius + radiusGrowthPerRing, maximumRadius);
            if (currentRadius >= maximumRadius) {
                ringIsGrowing = false;
            }
        } else {
            currentRadius = currentRadius - radiusGrowthPerRing;
            if (currentRadius <= minimumRadius) {
                teleportToRandomLocation();
                return;
            }
        }
        spawnRing();
    }

    private void removeBulletsThatReachedTheCentre() {
        float despawnDistance = bulletMovementSpeed * 1.5f;
        for (Missile missile : currentRing) {
            float deltaX = missile.getCenterXCoordinate() - this.getCenterXCoordinate();
            float deltaY = missile.getCenterYCoordinate() - this.getCenterYCoordinate();
            if (Math.sqrt(deltaX * deltaX + deltaY * deltaY) <= despawnDistance) {
                missile.setVisible(false);
            }
        }
        // Also drops bullets the player destroyed or that left the screen
        currentRing.removeIf(missile -> !missile.isVisible());
    }

    private void spawnRing() {
        int bulletCount = Math.max(8, Math.round((float) (2 * Math.PI * currentRadius) / bulletSpacing));
        double angleStep = 360.0 / bulletCount;
        for (int i = 0; i < bulletCount; i++) {
            Point spawnPoint = calculatePointOnCircle(i * angleStep, currentRadius);
                currentRing.add(shootMissile(spawnPoint));
        }
    }

    private Missile shootMissile(Point spawnPoint) {
        MissileEnums missileType = MissileEnums.DefaultLaserBullet;
        SpriteConfiguration spriteConfiguration = MissileCreator.getInstance().createMissileSpriteConfig(spawnPoint.getX(), spawnPoint.getY(),
                missileType.getImageType(), 0.75f);

        PathFinder missilePathFinder = new StraightLinePathFinder();
        MovementConfiguration movementConfiguration = MissileCreator.getInstance().createMissileMovementConfig(
                bulletMovementSpeed, missilePathFinder, this.movementRotation
        );

        boolean isFriendly = false;
        MissileConfiguration missileConfiguration = MissileCreator.getInstance().createMissileConfiguration(missileType,
                this.getDamage(), missileType.getDeathOrExplosionImageEnum(), isFriendly,
                false, true, true);

        Missile missile = MissileCreator.getInstance().createMissile(spriteConfiguration, missileConfiguration, movementConfiguration);

        Point destination = new Point(
                this.getCenterXCoordinate() - missile.getWidth() / 2,
                this.getCenterYCoordinate() - missile.getHeight() / 2
        );

        missile.resetMovementPath();
        missile.setCenterCoordinates(spawnPoint.getX(), spawnPoint.getY());
        missile.getMovementConfiguration().setDestination(destination); // again because reset removes it
        missile.rotateObjectTowardsDestination(true);
        missile.setCenterCoordinates(spawnPoint.getX(), spawnPoint.getY());
        missile.setAllowedVisualsToRotate(false); //Prevent it from being rotated again by the SpriteMover
        missile.setOwnerOrCreator(this);
        missile.setTransparancyAlpha(true, 0.2f, 0.05f);

        MissileManager.getInstance().addExistingMissile(missile);
        return missile;
    }

    private Point calculatePointOnCircle(double angleDegrees, float radius) {
        double angleRadians = Math.toRadians(angleDegrees);
        int x = this.getCenterXCoordinate() + (int) (Math.cos(angleRadians) * radius);
        int y = this.getCenterYCoordinate() + (int) (Math.sin(angleRadians) * radius);
        return new Point(x, y);
    }

    //*****************TELEPORTING*******************************

    private void teleportToRandomLocation() {
        Point teleportLocation = findTeleportLocation();
        this.setCenterCoordinates(teleportLocation.getX(), teleportLocation.getY());
        this.setAllowedToMove(false);
        this.lastTeleportLocation = teleportLocation;
        this.hasTeleported = true;
        this.phase = Phase.WarpingIn;
        this.warpStartTime = GameState.getInstance().getGameSeconds();
        playWarpInAnimation();
    }

    private void playWarpInAnimation() {
        if (warpInAnimation == null) {
            SpriteConfiguration spriteConfiguration = new SpriteConfiguration();
            spriteConfiguration.setxCoordinate(this.getCenterXCoordinate());
            spriteConfiguration.setyCoordinate(this.getCenterYCoordinate());
            spriteConfiguration.setScale(1);
            spriteConfiguration.setImageEnum(ImageEnums.WarpIn);
            warpInAnimation = new SpriteAnimation(new SpriteAnimationConfiguration(spriteConfiguration, 2, false));
        }

        warpInAnimation.refreshAnimation();
        warpInAnimation.setCenterCoordinates(this.getCenterXCoordinate(), this.getCenterYCoordinate());
        AnimationManager.getInstance().addUpperAnimation(warpInAnimation);
    }

    private boolean isWarpInFinished() {
        if (GameState.getInstance().getGameSeconds() >= warpStartTime + maxWarpDuration) {
            return true;
        }
        return warpInAnimation.getCurrentFrame() >= warpInAnimation.getTotalFrames() - 1;
    }

    // Picks a random spot that keeps the boss on the screen, away from every player and away from where it was.
    // If no spot meets both distances, the candidate furthest from the players is used
    private Point findTeleportLocation() {
        int windowWidth = DataClass.getInstance().getWindowWidth();
        int minHeight = DataClass.getInstance().getPlayableWindowMinHeight();
        int maxHeight = DataClass.getInstance().getPlayableWindowMaxHeight();
        int playableHeight = maxHeight - minHeight;

        int marginX = this.getWidth();
        int marginY = this.getHeight();
        float minimumDistanceToPlayer = playableHeight * 0.35f;
        float minimumDistanceToLastLocation = playableHeight * 0.4f;

        Point bestCandidate = null;
        float bestDistanceToPlayer = -1;

        for (int attempt = 0; attempt < 25; attempt++) {
            Point candidate = new Point(
                    random.nextInt(marginX, Math.max(marginX + 1, windowWidth - marginX)),
                    random.nextInt(minHeight + marginY, Math.max(minHeight + marginY + 1, maxHeight - marginY))
            );

            float distanceToPlayer = distanceToClosestPlayer(candidate);
            boolean farFromLastLocation = lastTeleportLocation == null || distanceBetween(candidate, lastTeleportLocation) >= minimumDistanceToLastLocation;
            if (distanceToPlayer >= minimumDistanceToPlayer && farFromLastLocation) {
                return candidate;
            }

            if (distanceToPlayer > bestDistanceToPlayer) {
                bestDistanceToPlayer = distanceToPlayer;
                bestCandidate = candidate;
            }
        }

        return bestCandidate;
    }

    private float distanceToClosestPlayer(Point point) {
        float closest = Float.MAX_VALUE;
        for (SpaceShip spaceShip : PlayerManager.getInstance().getAllSpaceShips()) {
            closest = Math.min(closest, distanceBetween(point, new Point(spaceShip.getCenterXCoordinate(), spaceShip.getCenterYCoordinate())));
        }
        return closest;
    }

    private float distanceBetween(Point a, Point b) {
        float deltaX = a.getX() - b.getX();
        float deltaY = a.getY() - b.getY();
        return (float) Math.sqrt(deltaX * deltaX + deltaY * deltaY);
    }

    @Override
    public void triggerOnDeathActions() {
        super.triggerOnDeathActions();
        // Without the boss there is no centre to fly to, so the ring disappears with it
        for (Missile missile : currentRing) {
            missile.setVisible(false);
        }
        currentRing.clear();
    }
}
