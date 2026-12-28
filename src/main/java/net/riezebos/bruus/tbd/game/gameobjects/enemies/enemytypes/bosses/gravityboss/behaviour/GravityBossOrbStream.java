package net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.bosses.gravityboss.behaviour;


import net.riezebos.bruus.tbd.game.gameobjects.enemies.Enemy;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.bosses.BossActionable;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.*;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.effectimplementations.GravitationalPullEffectForMissiles;
import net.riezebos.bruus.tbd.game.movement.MovementConfiguration;
import net.riezebos.bruus.tbd.game.movement.Point;
import net.riezebos.bruus.tbd.game.movement.pathfinders.PathFinder;
import net.riezebos.bruus.tbd.game.movement.pathfinders.StraightLinePathFinder;
import net.riezebos.bruus.tbd.game.util.WithinVisualBoundariesCalculator;
import net.riezebos.bruus.tbd.visualsandaudio.data.DataClass;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

import java.util.List;
import java.util.Random;

/*
    Behaviour 2: a continuous stream of bullets that spawn in the edge projectiles field (outside the safe ellipse) and
    get pulled into the boss, so the player must dodge them from behind. The Final Boss's phase one barrage in reverse,
    with far fewer bullets. Foreshadows the Yellow Boss's orb stream.
    Not a scheduled behaviour, like FinalBossPeriodicMissileBarrage: the boss calls activateBehaviour() every tick for
    the whole fight, so it runs alongside the other attacks.
    Subtle aiming: part of the bullets spawn behind a player (seen from the boss), so their path towards the boss passes
    close to that player, but never straight through him. The rest spawn anywhere in the field.
    The pull is a GravitationalPullEffectForMissiles on every bullet: it starts slow, speeds up the longer the boss pulls it, and
    the bullet disappears once it reaches the boss centre.
    Design: docs/design/boss-design.md, "Design in progress: a third first boss".
 */
public class GravityBossOrbStream implements BossActionable {
    private double lastAttackedTime = 0;
    private double attackCooldown = 0.4; // Placeholder value, time between two bullets
    private int priority = 2; // Placeholder value

    private float movementSpeed = 1f; // Placeholder value, the starting speed, slower than the Final Boss's barrage (2)
    private float pullSpeedModifierPerSecond = 0.85f; // Placeholder value, speed modifier the pull adds every second (1 = the starting speed)
    private float maximumPullSpeedModifier = 6f; // Placeholder value, so at most 5 times the starting speed
    private float centreRadius = 40; // Placeholder value, bullets disappear within this distance of the boss centre
    private float bulletScale = 0.8f;
    private float safeRadiusX = 600; // Same as GravityBossEdgeProjectiles.safeRadiusX: bullets spawn only in the edge field
    private float safeRadiusY = 380; // Same as GravityBossEdgeProjectiles.safeRadiusY
    private int edgeMargin = 10; // Keeps spawn points this far inside the playable area, so bullets don't appear half off-screen

    // Subtle aiming, all placeholder values
    private float aimedBulletChance = 0.35f; // Fraction of the bullets that spawn behind a player
    private int minimumAimOffset = 90; // Pixels the bullet's path passes beside the player at least, so it never flies straight at him
    private int maximumAimOffset = 250; // Pixels the bullet's path passes beside the player at most
    private int minimumDistanceBehindPlayer = 180; // Aimed bullets spawn at least this much further from the boss than the player

    private Random random = new Random();

    @Override
    public boolean activateBehaviour(Enemy enemy) {
        double currentTime = GameState.getInstance().getGameSeconds();

        if (enemy.isAllowedToFire() && currentTime >= lastAttackedTime + attackCooldown && WithinVisualBoundariesCalculator.isWithinBoundaries(enemy)) {
            Point spawnPoint = null;
            if (random.nextFloat() < aimedBulletChance) {
                spawnPoint = findAimedSpawnPoint(enemy);
            }
            if (spawnPoint == null) {
                spawnPoint = findRandomSpawnPoint(enemy);
            }
            if (spawnPoint != null) {
                MissileManager.getInstance().addExistingMissile(createMissile(enemy, spawnPoint));
            }
            lastAttackedTime = currentTime;
        }
        return true; //return value is ignored
    }

    // Behind a random player, seen from the boss, with the path towards the boss passing beside that player.
    // Returns null when there is no room behind the player inside the field, then a random spawn point is used
    private Point findAimedSpawnPoint(Enemy enemy) {
        List<SpaceShip> spaceShips = PlayerManager.getInstance().getAllSpaceShips();
        if (spaceShips.isEmpty()) {
            return null;
        }
        SpaceShip spaceShip = spaceShips.get(random.nextInt(spaceShips.size()));
        if (!spaceShip.isVisible()) {
            return null;
        }

        double deltaX = spaceShip.getCenterXCoordinate() - enemy.getCenterXCoordinate();
        double deltaY = spaceShip.getCenterYCoordinate() - enemy.getCenterYCoordinate();
        double playerDistance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
        double playerAngle = Math.atan2(deltaY, deltaX);

        // Turn the wanted sideways offset at the player's distance into an angle around the boss
        int aimOffset = minimumAimOffset + random.nextInt(maximumAimOffset - minimumAimOffset + 1);
        double angleOffset = Math.asin(Math.min(1, aimOffset / Math.max(1, playerDistance)));
        double spawnAngle = playerAngle + (random.nextBoolean() ? angleOffset : -angleOffset);

        double minimumDistance = Math.max(distanceToSafeZoneEdge(spawnAngle), playerDistance + minimumDistanceBehindPlayer);
        double maximumDistance = distanceToFieldEdge(enemy, spawnAngle) - edgeMargin;
        if (minimumDistance > maximumDistance) {
            return null;
        }

        double spawnDistance = minimumDistance + random.nextDouble() * (maximumDistance - minimumDistance);
        return new Point(enemy.getCenterXCoordinate() + Math.cos(spawnAngle) * spawnDistance,
                enemy.getCenterYCoordinate() + Math.sin(spawnAngle) * spawnDistance);
    }

    // A random spot anywhere in the field outside the safe ellipse, so the unaimed bullets spread evenly over the field
    private Point findRandomSpawnPoint(Enemy enemy) {
        int windowWidth = DataClass.getInstance().getWindowWidth();
        int minHeight = DataClass.getInstance().getPlayableWindowMinHeight();
        int maxHeight = DataClass.getInstance().getPlayableWindowMaxHeight();
        for (int attempt = 0; attempt < 20; attempt++) {
            int x = edgeMargin + random.nextInt(Math.max(1, windowWidth - 2 * edgeMargin));
            int y = minHeight + edgeMargin + random.nextInt(Math.max(1, maxHeight - minHeight - 2 * edgeMargin));
            double deltaX = (x - enemy.getCenterXCoordinate()) / safeRadiusX;
            double deltaY = (y - enemy.getCenterYCoordinate()) / safeRadiusY;
            if (deltaX * deltaX + deltaY * deltaY > 1) {
                return new Point(x, y);
            }
        }
        return null;
    }

    // How far a line from the boss centre at this angle goes before it leaves the safe ellipse
    private double distanceToSafeZoneEdge(double angleRadians) {
        double x = Math.cos(angleRadians) / safeRadiusX;
        double y = Math.sin(angleRadians) / safeRadiusY;
        return 1 / Math.sqrt(x * x + y * y);
    }

    // How far a line from the boss centre at this angle can go before it leaves the playable area
    private double distanceToFieldEdge(Enemy enemy, double angleRadians) {
        int windowWidth = DataClass.getInstance().getWindowWidth();
        int minHeight = DataClass.getInstance().getPlayableWindowMinHeight();
        int maxHeight = DataClass.getInstance().getPlayableWindowMaxHeight();
        double directionX = Math.cos(angleRadians);
        double directionY = Math.sin(angleRadians);

        double distance = Double.MAX_VALUE;
        if (directionX > 0) {
            distance = Math.min(distance, (windowWidth - enemy.getCenterXCoordinate()) / directionX);
        } else if (directionX < 0) {
            distance = Math.min(distance, (0 - enemy.getCenterXCoordinate()) / directionX);
        }
        if (directionY > 0) {
            distance = Math.min(distance, (maxHeight - enemy.getCenterYCoordinate()) / directionY);
        } else if (directionY < 0) {
            distance = Math.min(distance, (minHeight - enemy.getCenterYCoordinate()) / directionY);
        }
        return distance;
    }

    private Missile createMissile(Enemy enemy, Point spawnPoint) {
        MissileEnums missileType = MissileEnums.DefaultLaserBullet;
        //Create the sprite configuration which gets upgraded to spriteanimation if needed by the MissileCreator
        SpriteConfiguration spriteConfiguration = MissileCreator.getInstance().createMissileSpriteConfig(spawnPoint.getX(), spawnPoint.getY(),
                missileType.getImageType(), bulletScale);

        //Create missile movement attributes and create a movement configuration
        PathFinder missilePathFinder = new StraightLinePathFinder();
        MovementConfiguration movementConfiguration = MissileCreator.getInstance().createMissileMovementConfig(
                movementSpeed, missilePathFinder, enemy.getMovementConfiguration().getRotation()
        );

        //Create remaining missile attributes and a missile configuration
        boolean isFriendly = false;
        float damage = enemy.getDamage();

        MissileConfiguration missileConfiguration = MissileCreator.getInstance().createMissileConfiguration(missileType,
                damage, missileType.getDeathOrExplosionImageEnum(), isFriendly,
                false, true, true);

        //Create the missile and finalize the creation process, then add it to the manager and consequently the game
        Missile missile = MissileCreator.getInstance().createMissile(spriteConfiguration, missileConfiguration, movementConfiguration);

        missile.resetMovementPath();
        missile.setCenterCoordinates(spawnPoint.getX(), spawnPoint.getY());
        // The path runs from the missile's top left corner, so aim that corner at the spot that puts its centre on the boss centre
        Point destination = new Point(enemy.getCenterXCoordinate() - missile.getWidth() / 2,
                enemy.getCenterYCoordinate() - missile.getHeight() / 2);
        missile.getMovementConfiguration().setDestination(destination); // again because reset removes it
        missile.rotateObjectTowardsDestination(true);
        missile.setCenterCoordinates(spawnPoint.getX(), spawnPoint.getY());
        missile.setAllowedVisualsToRotate(false); //Prevent it from being rotated again by the SpriteMover
        missile.setOwnerOrCreator(enemy);
        missile.addEffect(new GravitationalPullEffectForMissiles(enemy, pullSpeedModifierPerSecond, maximumPullSpeedModifier, centreRadius, EffectIdentifiers.GravityBossPull));
        return missile;
    }

    @Override
    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    @Override
    public boolean isAvailable(Enemy enemy) {
        return false; //This behaviour is not supposed to be randomly selected
    }

}
