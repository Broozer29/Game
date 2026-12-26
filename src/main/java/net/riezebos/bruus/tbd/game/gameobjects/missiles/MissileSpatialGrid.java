package net.riezebos.bruus.tbd.game.gameobjects.missiles;

import java.awt.*;
import java.util.*;
import java.util.List;

// Sorts the missiles into square cells of the screen once per tick, so a missile only has to test the missiles in the cells
// it overlaps instead of every missile in the game. Two missiles whose bounds intersect always share at least one cell,
// so no collision that the full loop would find is skipped.
// Should only provide noticeable performance improvements in very late-game stages of the game against the finalboss's reflective blocks
public class MissileSpatialGrid {

    private static final int CELL_SIZE = 128;

    private final Map<Long, List<Missile>> cells = new HashMap<>();
    private final Set<Missile> alreadyAdded = Collections.newSetFromMap(new IdentityHashMap<>());

    public void rebuild(List<Missile> missiles) {
        // The cell lists are kept and emptied, so they don't have to be created again every tick
        for (List<Missile> cell : cells.values()) {
            cell.clear();
        }

        for (Missile missile : missiles) {
            Rectangle bounds = missile.getBounds();
            int minCellX = Math.floorDiv(bounds.x, CELL_SIZE);
            int maxCellX = Math.floorDiv(bounds.x + bounds.width, CELL_SIZE);
            int minCellY = Math.floorDiv(bounds.y, CELL_SIZE);
            int maxCellY = Math.floorDiv(bounds.y + bounds.height, CELL_SIZE);

            for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
                for (int cellY = minCellY; cellY <= maxCellY; cellY++) {
                    cells.computeIfAbsent(toKey(cellX, cellY), key -> new ArrayList<>()).add(missile);
                }
            }
        }
    }

    // Returns every missile that shares a cell with the given missile, each one once and without the missile itself
    public List<Missile> getNearbyMissiles(Missile missile) {
        List<Missile> nearbyMissiles = new ArrayList<>();
        alreadyAdded.clear();

        Rectangle bounds = missile.getBounds();
        int minCellX = Math.floorDiv(bounds.x, CELL_SIZE);
        int maxCellX = Math.floorDiv(bounds.x + bounds.width, CELL_SIZE);
        int minCellY = Math.floorDiv(bounds.y, CELL_SIZE);
        int maxCellY = Math.floorDiv(bounds.y + bounds.height, CELL_SIZE);

        for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
            for (int cellY = minCellY; cellY <= maxCellY; cellY++) {
                List<Missile> cell = cells.get(toKey(cellX, cellY));
                if (cell == null) {
                    continue;
                }
                for (Missile otherMissile : cell) {
                    if (otherMissile != missile && alreadyAdded.add(otherMissile)) {
                        nearbyMissiles.add(otherMissile);
                    }
                }
            }
        }
        return nearbyMissiles;
    }

    public void clear() {
        cells.clear();
        alreadyAdded.clear();
    }

    private long toKey(int cellX, int cellY) {
        return ((long) cellX << 32) | (cellY & 0xFFFFFFFFL);
    }
}
