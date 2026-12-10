package com.comp2042;

import javafx.scene.paint.Color;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Obstacle {
    private static final int MAX_ROCKS = 10;
    private static final int MIN_OBSTACLE_DISTANCE = 3;
    private static final int[][] NEIGHBORS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    private final Set<Point> bombs = new HashSet<>();
    private Color color = Color.BLACK;
    private ArrayList<Point> obstacles = new ArrayList<>();
    private int x;
    private int y;

    public Obstacle(int x, int y) {
       this.x = x;
       this.y = y;
    }

    boolean hasRoomForRock() {
        return obstacles.size() < MAX_ROCKS;
    }

    public void newObstacles(Snake snek, Coin coin, int amount) {
        newObstacles(snek.getHead(), snek.getBody(), coin.getPos(), amount);
    }

    void newObstacles(Point head, List<Point> body, Point coin, int amount) {
        amount = Math.min(amount, MAX_ROCKS - obstacles.size());
        if (amount <= 0) {
            return;
        }

        Set<Point> blocked = new HashSet<>(obstacles);
        Set<Point> occupied = new HashSet<>(blocked);
        List<Point> snakeCells = new ArrayList<>(body);
        snakeCells.add(head);
        occupied.add(coin);
        occupied.addAll(bombs);

        List<Point> available = new ArrayList<>();
        for (int row = 0; row < y; row++) {
            for (int column = 0; column < x; column++) {
                Point cell = new Point(column, row);
                if (!occupied.contains(cell) && snakeCells.stream().noneMatch(segment -> withinFourCells(cell, segment))) {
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

    private boolean withinFourCells(Point cell, Point segment) {
        return Math.max(Math.abs(cell.x - segment.x), Math.abs(cell.y - segment.y)) <= 4;
    }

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

    Point resolveDestination(Point next, boolean wrap, boolean invincible) {
        if (!isInside(next)) {
            if (!wrap && !invincible) {
                return null;
            }
            next = new Point(Math.floorMod(next.x, x), Math.floorMod(next.y, y));
        }
        return !invincible && obstacles.contains(next) ? null : next;
    }

    private boolean isInside(Point cell) {
        return cell.x >= 0 && cell.x < x && cell.y >= 0 && cell.y < y;
    }

    public Color getColor() {
        return color;
    }

    public ArrayList<Point> getObstacles() {
        return obstacles;
    }

    Set<Point> getBombs() {
        return Collections.unmodifiableSet(bombs);
    }

    boolean removeBomb(Point cell) {
        return bombs.remove(cell);
    }

    void clearBombs() {
        bombs.clear();
    }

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

    public void reset() {
        obstacles.clear();
        clearBombs();
    }
}
