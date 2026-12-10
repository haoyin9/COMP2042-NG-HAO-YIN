package com.comp2042;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObstacleTest {
    @Test
    void silverCoinPlacesTenRocksOnTheStandardBoard() {
        Obstacle obstacle = new Obstacle(20, 20);
        Point head = new Point(10, 10);
        obstacle.newObstacles(head, List.of(new Point(11, 10)), head, Obstacle.SILVER_OBSTACLE_COUNT);
        assertEquals(10, obstacle.getObstacles().size());
    }

    @Test
    void capsTotalObstaclesAcrossPlacements() {
        Obstacle obstacle = new Obstacle(20, 20);
        Point head = new Point(10, 10);
        obstacle.newObstacles(head, List.of(), head, 6);
        assertEquals(6, obstacle.getObstacles().size());
        obstacle.newObstacles(head, List.of(), head, 20);
        assertEquals(10, obstacle.getObstacles().size());
        obstacle.newObstacles(head, List.of(), head, 1);
        assertEquals(10, obstacle.getObstacles().size());
    }

    @Test
    void usesOnlyFreeCellsAndStopsWhenTheBoardIsTooSmallForMore() {
        Obstacle obstacle = new Obstacle(3, 2);
        Point head = new Point(1, 0);
        List<Point> body = List.of(new Point(2, 0));
        Point coin = new Point(1, 1);

        obstacle.newObstacles(head, body, coin, 10);

        assertEquals(1, obstacle.getObstacles().size());
        Point placed = obstacle.getObstacles().getFirst();
        assertTrue(Set.of(new Point(0, 0), new Point(0, 1), new Point(2, 1)).contains(placed));
        obstacle.newObstacles(head, body, coin, 10);
        assertEquals(List.of(placed), obstacle.getObstacles());
    }

    @Test
    void refusesToBlockTheOnlyRouteToAnEmptyPartOfTheBoard() {
        Obstacle obstacle = new Obstacle(4, 1);
        Point head = new Point(0, 0);

        obstacle.newObstacles(head, List.of(), head, 1);

        assertEquals(List.of(new Point(3, 0)), obstacle.getObstacles());
    }

    @Test
    void checksCollisionAtTheWrappedDestination() {
        Obstacle obstacle = new Obstacle(4, 4);
        obstacle.getObstacles().add(new Point(3, 1));
        obstacle.getObstacles().add(new Point(2, 0));

        assertNull(obstacle.resolveDestination(new Point(-1, 1), true, false));
        assertNull(obstacle.resolveDestination(new Point(2, 4), true, false));
        assertNull(obstacle.resolveDestination(new Point(-1, 2), false, false));
        assertEquals(new Point(3, 2), obstacle.resolveDestination(new Point(-1, 2), true, false));
        assertEquals(new Point(1, 0), obstacle.resolveDestination(new Point(1, 4), true, false));
    }

    @Test
    void goldPowerAllowsPassingThroughObstaclesAndWrappingWithoutBluePower() {
        Obstacle obstacle = new Obstacle(4, 4);
        Point blocked = new Point(3, 1);
        obstacle.getObstacles().add(blocked);

        assertNull(obstacle.resolveDestination(blocked, false, false));
        assertEquals(blocked, obstacle.resolveDestination(blocked, false, true));
        assertEquals(blocked, obstacle.resolveDestination(new Point(-1, 1), false, true));
    }

    @Test
    void repeatedPlacementsKeepTwoClearCellsBetweenObstacles() {
        Obstacle obstacle = new Obstacle(12, 12);
        Point head = new Point(1, 1);
        List<Point> body = List.of(new Point(2, 1));
        Point coin = new Point(3, 3);

        obstacle.newObstacles(head, body, coin, 2);
        Set<Point> firstBatch = new HashSet<>(obstacle.getObstacles());
        obstacle.newObstacles(head, body, coin, 2);

        assertEquals(4, obstacle.getObstacles().size());
        Set<Point> all = new HashSet<>(obstacle.getObstacles());
        assertEquals(4, all.size());
        assertTrue(all.containsAll(firstBatch));
        for (Point first : all) {
            for (Point second : all) {
                if (!first.equals(second)) {
                    assertTrue(Math.max(Math.abs(first.x - second.x), Math.abs(first.y - second.y)) >= 3,
                            () -> "Obstacles are too close: " + first + " and " + second);
                }
            }
        }
    }
}
