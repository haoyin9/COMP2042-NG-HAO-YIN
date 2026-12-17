package com.comp2042;

import javafx.scene.paint.Color;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tracks rocks and temporary bombs and resolves movement at walls and rocks.
 */
public class Obstacle {
    private static final int MAX_ROCKS = 10;
    private static final int MIN_OBSTACLE_DISTANCE = 3;
    private static final int[][] NEIGHBORS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    private final Set<Point> bombs = new HashSet<>();
    private Color color = Color.BLACK;
    private ArrayList<Point> obstacles = new ArrayList<>();
    private int x;
    private int y;

    /**
     * Creates an empty hazard board of the given dimensions.
     *
     * @param x board width in cells
     * @param y board height in cells
     */
    public Obstacle(int x, int y) {
       this.x = x;
       this.y = y;
    }

    /**
     * Checks the rock count before a silver coin roll.
     *
     * @return true if the board has fewer than ten rocks
     */
    boolean hasRoomForRock() {
        return obstacles.size() < MAX_ROCKS;
    }

    /**
     * Requests rock placement using the current snake and coin positions.
     *
     * @param snek snake for this round
     * @param coin current coin
     * @param amount requested number of additional rocks
     */
    public void newObstacles(Snake snek, Coin coin, int amount) {
        newObstacles(snek.getHead(), snek.getBody(), coin.getPos(), amount);
    }

    /**
     * Tries shuffled cells, preserving head clearance, rock spacing and connected paths.
     *
     * @param head current head cell
     * @param body body cells in tail-to-neck order
     * @param coin coin cell to reserve
     * @param amount requested number of additional rocks
     */
    void newObstacles(Point head, List<Point> body, Point coin, int amount) {
        amount = Math.min(amount, MAX_ROCKS - obstacles.size());
        if (amount <= 0) {
            return;
        }

        Set<Point> blocked = new HashSet<>(obstacles);
        Set<Point> occupied = new HashSet<>(blocked);
        occupied.addAll(body);
        occupied.add(coin);
        occupied.addAll(bombs);

        List<Point> available = new ArrayList<>();
        for (int row = 0; row < y; row++) {
            for (int column = 0; column < x; column++) {
                Point cell = new Point(column, row);
                if (!withinFourCells(cell, head) && !occupied.contains(cell)) {
                    available.add(cell);
                }
            }
        }
        Collections.shuffle(available);
        for (Point cell : available) {
            if (blocked.stream().anyMatch(other ->
                    Math.abs(cell.x - other.x) < MIN_OBSTACLE_DISTANCE
                            && Math.abs(cell.y - other.y) < MIN_OBSTACLE_DISTANCE)) {
                continue;
            }
            blocked.add(cell);
            if (keepsBoardConnected(head, blocked)) {
                obstacles.add(cell);
                if (--amount == 0) {
                    break;
                }
            } else {
                blocked.remove(cell);
            }
        }
    }

    /**
     * Checks the square safety zone, including its diagonal corners.
     *
     * @param cell board position to check
     * @param segment centre of the safety zone
     * @return true if both coordinate differences are at most four
     */
    private boolean withinFourCells(Point cell, Point segment) {
        return Math.max(Math.abs(cell.x - segment.x), Math.abs(cell.y - segment.y)) <= 4;
    }

    /**
     * Floods the board from the head with the candidate rock in place.
     *
     * @param head current head cell
     * @param blocked rock positions including the proposed placement
     * @return true when every non-rock cell is reachable
     */
    private boolean keepsBoardConnected(Point head, Set<Point> blocked) {
        Set<Point> visited = new HashSet<>();
        ArrayDeque<Point> pending = new ArrayDeque<>();
        visited.add(head);
        pending.add(head);
        while (!pending.isEmpty()) {
            Point cell = pending.remove();
            for (int[] offset : NEIGHBORS) {
                Point neighbor = new Point(cell.x + offset[0], cell.y + offset[1]);
                if (isInside(neighbor) && !blocked.contains(neighbor) && visited.add(neighbor)) {
                    pending.add(neighbor);
                }
            }
        }
        return visited.size() == x * y - blocked.size();
    }

    /**
     * Applies wall wrapping before checking the landing cell for a rock.
     *
     * @param next proposed head position before wrapping
     * @param wrap whether ordinary wall wrapping is enabled
     * @param invincible whether gold immunity is active
     * @return the legal destination, or {@code null} for a fatal wall or rock collision
     */
    Point resolveDestination(Point next, boolean wrap, boolean invincible) {
        if (!isInside(next)) {
            if (!wrap && !invincible) {
                return null;
            }
            next = new Point(Math.floorMod(next.x, x), Math.floorMod(next.y, y));
        }
        return !invincible && obstacles.contains(next) ? null : next;
    }

    /**
     * Tests the board boundaries.
     *
     * @param cell board position to check
     * @return true for a valid column and row
     */
    private boolean isInside(Point cell) {
        return cell.x >= 0 && cell.x < x && cell.y >= 0 && cell.y < y;
    }

    /**
     * Reads the base obstacle colour.
     *
     * @return the configured JavaFX colour
     */
    public Color getColor() {
        return color;
    }

    /**
     * Provides the rock positions used by movement and drawing.
     *
     * @return the live, mutable list of rock cells
     */
    public ArrayList<Point> getObstacles() {
        return obstacles;
    }

    /**
     * Provides the active bomb locations.
     *
     * @return an unmodifiable view of the bomb set
     */
    Set<Point> getBombs() {
        return Collections.unmodifiableSet(bombs);
    }

    /**
     * Removes a bomb at the given position if present.
     *
     * @param cell board position to check
     * @return true if a bomb was removed
     */
    boolean removeBomb(Point cell) {
        return bombs.remove(cell);
    }

    /**
     * Expires all bombs from the current batch.
     */
    void clearBombs() {
        bombs.clear();
    }

    /**
     * Replaces the previous batch with up to two distinct bombs outside the head safety zone.
     *
     * @param head current head cell
     * @param body body cells in tail-to-neck order
     * @param coin coin cell to reserve
     */
    void spawnBombs(Point head, List<Point> body, Point coin) {
        clearBombs();
        Set<Point> occupied = new HashSet<>(body);
        occupied.addAll(obstacles);
        occupied.add(coin);
        List<Point> available = new ArrayList<>();
        for (int row = 0; row < y; row++) {
            for (int column = 0; column < x; column++) {
                Point cell = new Point(column, row);
                if (!withinFourCells(cell, head) && !occupied.contains(cell)) {
                    available.add(cell);
                }
            }
        }
        Collections.shuffle(available);
        bombs.addAll(available.subList(0, Math.min(2, available.size())));
    }

    /**
     * Removes all rocks and bombs for the next round.
     */
    public void reset() {
        obstacles.clear();
        clearBombs();
    }
}
