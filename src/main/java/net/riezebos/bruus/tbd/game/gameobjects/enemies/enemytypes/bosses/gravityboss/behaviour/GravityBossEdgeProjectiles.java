package net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.bosses.gravityboss.behaviour;


import net.riezebos.bruus.tbd.game.gameobjects.enemies.Enemy;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.*;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.movement.Direction;
import net.riezebos.bruus.tbd.game.movement.MovementConfiguration;
import net.riezebos.bruus.tbd.game.movement.Point;
import net.riezebos.bruus.tbd.game.movement.pathfinders.StraightLinePathFinder;
import net.riezebos.bruus.tbd.visualsandaudio.data.DataClass;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/*
    Behaviour 1: implosion orbs "rain" on the whole field outside a safe ellipse around the boss, like raindrops on a
    puddle. Each orb stays in place, appears and disappears by its own animation, and only hurts on contact.
    Not a scheduled behaviour: the boss calls rain() every tick for the whole fight, so it runs alongside the other
    attacks, like the Yellow Boss's orbs.
    Even spread: the area outside the circle is split into a grid of cells. The cells are visited in a shuffled order
    and each visit drops one orb at a random spot in that cell. Every cell is visited once before any cell is visited
    again, so no side of the screen gets a downpour while another side gets a dribble, while the drops still look random.
    Design: docs/design/boss-design.md, "Design in progress: a third first boss".
 */
public class GravityBossEdgeProjectiles {

    private float safeRadiusX = 600; // Horizontal radius of the orb-free ellipse around the boss centre
    private float safeRadiusY = 380; // Vertical radius, smaller so the ellipse stays inside the window height and orbs fall above and below the boss
    private int cellSize = 40; // Smaller cells give a more even spread, larger cells a more random one
    private float cellVisitsPerSecond = 0.45f; // How often each cell gets an orb; the density, independent of the screen size
    private float orbScale = 0.5f;

    private Random random = new Random();

    private double lastRainTime = -1;
    private float orbsOwed = 0; // Fraction of an orb carried over to the next tick, so the rate stays exact
    private List<Point> cells = new ArrayList<>(); // Top left corner of every cell outside the safe ellipse
    private int nextCellIndex = 0;

    // Spawns as many orbs as the time since the last tick asks for, so the rain stays even when the game runs slower or faster
    public void rain(Enemy enemy) {
        double currentTime = GameState.getInstance().getGameSeconds();
        // First tick of the fight, or no cell lies outside the safe ellipse
        if (lastRainTime < 0 || cells.isEmpty()) {
            buildCells(enemy);
            lastRainTime = currentTime;
            return;
        }

        orbsOwed += (float) (currentTime - lastRainTime) * cells.size() * cellVisitsPerSecond;
        lastRainTime = currentTime;
        while (orbsOwed >= 1) {
            Point spawnPoint = findSpawnPointInCell(enemy, nextCell(enemy));
            if (spawnPoint != null) {
                spawnOrb(enemy, spawnPoint);
            }
            orbsOwed--;
        }
    }

    // The cells are worked out again every round, so a changed window size or boss position is picked up, should effectively be irrelevant but's it's a safety guard should boss placement fail.
    private void buildCells(Enemy enemy) {
        cells.clear();
        int windowWidth = DataClass.getInstance().getWindowWidth();
        int minHeight = DataClass.getInstance().getPlayableWindowMinHeight();
        int maxHeight = DataClass.getInstance().getPlayableWindowMaxHeight();

        for (int x = 0; x < windowWidth; x += cellSize) {
            for (int y = minHeight; y < maxHeight; y += cellSize) {
                // A cell takes part if its corner furthest from the boss lies outside the safe ellipse
                int furthestX = Math.abs(x - enemy.getCenterXCoordinate()) > Math.abs(x + cellSize - enemy.getCenterXCoordinate()) ? x : x + cellSize;
                int furthestY = Math.abs(y - enemy.getCenterYCoordinate()) > Math.abs(y + cellSize - enemy.getCenterYCoordinate()) ? y : y + cellSize;
                if (isOutsideSafeZone(enemy, furthestX, furthestY)) {
                    cells.add(new Point(x, y));
                }
            }
        }
        Collections.shuffle(cells, random);
        nextCellIndex = 0;
    }

    // Walks through the shuffled cells; after the last one the cells are built and shuffled again
    private Point nextCell(Enemy enemy) {
        if (nextCellIndex >= cells.size()) {
            buildCells(enemy);
        }
        return cells.get(nextCellIndex++);
    }

    // A random spot in the cell, outside the safe ellipse and inside the playable area. Cells cut by the ellipse may miss
    private Point findSpawnPointInCell(Enemy enemy, Point cell) {
        int windowWidth = DataClass.getInstance().getWindowWidth();
        int maxHeight = DataClass.getInstance().getPlayableWindowMaxHeight();
        for (int attempt = 0; attempt < 10; attempt++) {
            int x = cell.getX() + random.nextInt(cellSize);
            int y = cell.getY() + random.nextInt(cellSize);
            if (x < windowWidth && y < maxHeight && isOutsideSafeZone(enemy, x, y)) {
                return new Point(x, y);
            }
        }
        return null;
    }

    // Ellipse test: the point lies outside when (deltaX / radiusX)^2 + (deltaY / radiusY)^2 > 1
    private boolean isOutsideSafeZone(Enemy enemy, int x, int y) {
        float deltaX = (x - enemy.getCenterXCoordinate()) / safeRadiusX;
        float deltaY = (y - enemy.getCenterYCoordinate()) / safeRadiusY;
        return deltaX * deltaX + deltaY * deltaY > 1;
    }

    // A stationary missile: its animation does not loop, so it disappears by itself once the orb has imploded
    private void spawnOrb(Enemy enemy, Point spawnPoint) {
        MissileEnums missileType = MissileEnums.GravityBossImplosionOrb;
        SpriteConfiguration spriteConfiguration = MissileCreator.getInstance().createMissileSpriteConfig(spawnPoint.getX(), spawnPoint.getY(),
                missileType.getImageType(), orbScale);

        MovementConfiguration movementConfiguration = MissileCreator.getInstance().createMissileMovementConfig(
                0, new StraightLinePathFinder(), Direction.LEFT
        );

        boolean isFriendly = false;
        MissileConfiguration missileConfiguration = MissileCreator.getInstance().createMissileConfiguration(missileType,
                enemy.getDamage(), null, isFriendly, //todo needs a collision animation, maybe just shrinking rapidly or becoming transparant almost instantly, currently it's too "snappy"
                false, true, false);

        Missile missile = MissileCreator.getInstance().createMissile(spriteConfiguration, missileConfiguration, movementConfiguration);
        missile.setCenterCoordinates(spawnPoint.getX(), spawnPoint.getY());
        missile.setAllowedToMove(false);
        missile.setOwnerOrCreator(enemy);
        missile.setTransparancyAlpha(false, 0.7f, 0);
        MissileManager.getInstance().addExistingMissile(missile);
    }
}
