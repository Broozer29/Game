package net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.bosses.gravityboss.behaviour;


import net.riezebos.bruus.tbd.game.gameobjects.enemies.Enemy;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.EnemyCreator;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.EnemyManager;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.bosses.BossActionable;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.bosses.gravityboss.GravityBoss;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enums.EnemyCategory;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enums.EnemyEnums;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enums.EnemyTribes;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.effectimplementations.CaughtInGravityEffectForEnemies;
import net.riezebos.bruus.tbd.game.level.LevelManager;
import net.riezebos.bruus.tbd.game.movement.Direction;
import net.riezebos.bruus.tbd.game.movement.Point;
import net.riezebos.bruus.tbd.game.movement.pathfinders.StraightLinePathFinder;
import net.riezebos.bruus.tbd.game.util.WithinVisualBoundariesCalculator;
import net.riezebos.bruus.tbd.game.util.collision.CollisionDetector;
import net.riezebos.bruus.tbd.visualsandaudio.data.DataClass;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.AnimationManager;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/*
    Behaviour 5: medium ships of the previous level's enemy tribe (Pirates as the fallback) spawn just outside the
    screen edge and are slowly pulled into the centre, where they detonate. They keep their normal attacks, only their
    movement is replaced by a StraightLinePathFinder towards the boss. They are caught, not attacking: a
    CaughtInGravityEffectForEnemies turns them away from the boss, as if they try to fly away while being dragged backwards, and
    lets them fire only at a player that is close by and in front of them (on the side away from the boss).
    Plays a placeholder animation, then spawns the ships. The boss calls detonateShipsTouchingBoss() every tick, so the
    ships detonate on contact while other behaviours run.
    Design: docs/design/boss-design.md, "Design in progress: a third first boss".
 */
public class GravityBossSpawnPulledShips implements BossActionable {
    private double lastAttackedTime = 0;
    private double attackCooldown = 13; // Placeholder value
    private int priority = 1; // Placeholder value

    private SpriteAnimation attackingAnimation;

    private int shipsPerWave = 3; // Placeholder value
    private float movementSpeedMultiplier = 0.75f; // Placeholder value, the ships' own speed times this, so they drift in slowly
    private int attackRange = 500; // Placeholder value, ships only fire at a player this close
    private float fieldOfViewDegrees = 180; // Placeholder value, ships only fire at a player within this angle of the direction away from the boss
    private double maxRotationPerTick = 10; // Placeholder value, degrees a ship may turn every tick, so it doesn't snap between facing the player and facing away
    private float outsideScreenFraction = 0.95f; // How much of the ship starts outside the screen. Below 1, otherwise the out of bounds check removes it

    private static final List<EnemyEnums> excludedShips = Arrays.asList(EnemyEnums.ZergQueen, EnemyEnums.RoyalGuardCaptain, EnemyEnums.RoyalGuardFlagbearer,
            EnemyEnums.Energizer, EnemyEnums.Bomba);
    private static final List<EnemyEnums> aimingShips = Arrays.asList(EnemyEnums.Seeker, EnemyEnums.Tazer, EnemyEnums.ZergDevourer,
            EnemyEnums.ZergGuardian, EnemyEnums.RoyalGuardGuardsmen, EnemyEnums.RoyalGuardBarricade, EnemyEnums.ZergMutalisk);

    private List<Enemy> pulledShips = new ArrayList<>();
    private Random random = new Random();

    @Override
    public boolean activateBehaviour(Enemy enemy) {
        double currentTime = GameState.getInstance().getGameSeconds();
        if (attackingAnimation == null) {
            initAttackAnimation(enemy);
        }


        if (enemy.isAllowedToFire() && currentTime >= lastAttackedTime + attackCooldown && WithinVisualBoundariesCalculator.isWithinBoundaries(enemy)) {
            updateAttackAnimationLocation(enemy);
            if (!attackingAnimation.isPlaying()) {
                attackingAnimation.refreshAnimation();
                enemy.setAttacking(true);
                AnimationManager.getInstance().addUpperAnimation(attackingAnimation);
            }


            if (attackingAnimation.isPlaying() && attackingAnimation.getCurrentFrame() == attackingAnimation.getTotalFrames() - 1) {
                spawnPulledShips(enemy);
                lastAttackedTime = currentTime;
                enemy.setAttacking(false);
                return true; //We finished
            }
            return false; //We still running this behaviour
        }
        return true; //Not allowed to attack yet, so there is nothing to run

    }


    private void initAttackAnimation(Enemy enemy) {
        SpriteConfiguration spriteConfiguration = new SpriteConfiguration();
        spriteConfiguration.setxCoordinate(enemy.getCenterXCoordinate());
        spriteConfiguration.setyCoordinate(enemy.getCenterYCoordinate());
        spriteConfiguration.setScale(1);
        spriteConfiguration.setImageEnum(ImageEnums.WarpIn); //Placeholder, replace with the actual animation

        SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(spriteConfiguration, 1, false);
        attackingAnimation = new SpriteAnimation(spriteAnimationConfiguration);
        attackingAnimation.setAnimationScale(0.5f);
        attackingAnimation.setCenterCoordinates(enemy.getCenterXCoordinate(), enemy.getCenterYCoordinate());
    }

    private void updateAttackAnimationLocation(Enemy enemy) {
        attackingAnimation.setCenterCoordinates(enemy.getCenterXCoordinate(), enemy.getCenterYCoordinate());
    }

    private void spawnPulledShips(Enemy enemy) {
        List<EnemyEnums> shipPool = getShipPool();
        if (shipPool.isEmpty()) {
            return;
        }
        for (int i = 0; i < shipsPerWave; i++) {
            EnemyEnums shipType = shipPool.get(random.nextInt(shipPool.size()));
            Enemy ship = createPulledShip(enemy, shipType);
            pulledShips.add(ship);
            EnemyManager.getInstance().addEnemy(ship);
        }
    }

    // The Medium ships of the tribe the player fought in the previous level, that the player could have met by now
    private List<EnemyEnums> getShipPool() {
        EnemyTribes tribe = LevelManager.getInstance().getLastRegularLevelEnemyTribe();
        int stagesCompleted = GameState.getInstance().getStagesCompleted();
        return Arrays.stream(EnemyEnums.values())
                .filter(type -> type.getEnemyTribe().equals(tribe))
                .filter(type -> (type.getEnemyCategory().equals(EnemyCategory.Medium) && !excludedShips.contains(type)))
                .filter(type -> stagesCompleted >= type.getMinimumStageLevelRequired())
                .toList();
    }

    private Enemy createPulledShip(Enemy boss, EnemyEnums shipType) {
        int shipWidth = Math.round(shipType.getBaseWidth() * shipType.getDefaultScale());
        int shipHeight = Math.round(shipType.getBaseHeight() * shipType.getDefaultScale());
        Point spawnPoint = getSpawnPointOutsideScreen(shipWidth, shipHeight);

        // The rotation decides which way the ship faces and, for some ships (Bomba, Barricade), the side they attack
        // from: away from the boss, the way the ship tries to escape
        Direction direction = spawnPoint.getX() < boss.getCenterXCoordinate() ? Direction.LEFT : Direction.RIGHT;
        Enemy ship = EnemyCreator.createEnemy(shipType, spawnPoint.getX(), spawnPoint.getY(), direction,
                shipType.getDefaultScale(), shipType.getMovementSpeed());
        ship.getMovementConfiguration().setPathFinder(new StraightLinePathFinder());
        ship.getMovementConfiguration().setMovementSpeed(ship.getMovementConfiguration().getMovementSpeed() * movementSpeedMultiplier);
        ship.setCenterCoordinates(spawnPoint.getX(), spawnPoint.getY());
        ship.resetMovementPath();

        // The path runs from the ship's top left corner, so aim that corner at the spot that puts its centre on the boss centre
        Point destination = new Point(boss.getCenterXCoordinate() - ship.getWidth() / 2,
                boss.getCenterYCoordinate() - ship.getHeight() / 2);
        ship.getMovementConfiguration().setDestination(destination);
        ship.setOwnerOrCreator(boss);

        CaughtInGravityEffectForEnemies caughtInGravity = new CaughtInGravityEffectForEnemies(boss, attackRange, fieldOfViewDegrees,
                aimingShips.contains(shipType), EffectIdentifiers.GravityBossCaughtInGravity);
        ship.addEffect(caughtInGravity);
        caughtInGravity.activateEffect(ship);
        ship.setMaxRotationPerTick(maxRotationPerTick);
        return ship;
    }

    // A random spot along the edge of the playable area, each side picked in proportion to its length, with the ship's
    // centre placed so that outsideScreenFraction of the ship lies outside the screen
    private Point getSpawnPointOutsideScreen(int shipWidth, int shipHeight) {
        int windowWidth = DataClass.getInstance().getWindowWidth();
        int minHeight = DataClass.getInstance().getPlayableWindowMinHeight();
        int maxHeight = DataClass.getInstance().getPlayableWindowMaxHeight();
        int playableHeight = maxHeight - minHeight;

        int horizontalOffset = Math.round(shipWidth * (outsideScreenFraction - 0.5f));
        int verticalOffset = Math.round(shipHeight * (outsideScreenFraction - 0.5f));

        int positionOnEdge = random.nextInt(2 * windowWidth + 2 * playableHeight);
        if (positionOnEdge < windowWidth) { // Top
            return new Point(positionOnEdge, minHeight - verticalOffset);
        }
        positionOnEdge -= windowWidth;
        if (positionOnEdge < windowWidth) { // Bottom
            return new Point(positionOnEdge, maxHeight + verticalOffset);
        }
        positionOnEdge -= windowWidth;
        if (positionOnEdge < playableHeight) { // Left
            return new Point(-horizontalOffset, minHeight + positionOnEdge);
        }
        positionOnEdge -= playableHeight;
        return new Point(windowWidth + horizontalOffset, minHeight + positionOnEdge); // Right
    }

    public void detonateShipsTouchingBoss(Enemy boss) {
        pulledShips.removeIf(ship -> !ship.isVisible() || ship.getCurrentHitpoints() <= 0);
        for (Enemy ship : pulledShips) {
            if (ship.getEffectIfExists(EffectIdentifiers.GravityBossCaughtInGravity) instanceof CaughtInGravityEffectForEnemies caughtInGravity) {
                caughtInGravity.updateFacing(ship);
            }
            if (CollisionDetector.getInstance().detectCollisionIgnoringOwnerRules(ship, boss) != null) {
                EnemyManager.getInstance().detonateEnemy(ship);
            }
        }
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
        if (enemy instanceof GravityBoss gravityBoss) {
            return gravityBoss.isAllowedToFire()
                    && GameState.getInstance().getGameSeconds() >= lastAttackedTime + attackCooldown
                    && WithinVisualBoundariesCalculator.isWithinBoundaries(gravityBoss);
        }
        return false;
    }

}
