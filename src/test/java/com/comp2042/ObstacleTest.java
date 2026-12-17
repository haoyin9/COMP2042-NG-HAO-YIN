package com.comp2042;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks safe placement, connectivity and hazard collisions.
 */
class ObstacleTest {
    /**
     * Checks bomb clearance, distinct placement, single collection and expiry.
     */
    @Test
    void bombsUseDistinctSafeCellsAndDisappearWhenCollectedOrCleared() {
        Obstacle board = new Obstacle(20, 20);
        Point head = new Point(8, 8);
        Point coin = new Point(1, 1);
        List<Point> body = List.of(new Point(8, 9), new Point(8, 10));
        board.newObstacles(head, body, coin, 10);
        board.spawnBombs(head, body, coin);
        assertEquals(2, board.getBombs().size());
        for (Point bomb : Set.copyOf(board.getBombs())) {
            assertTrue(Math.max(Math.abs(bomb.x - head.x), Math.abs(bomb.y - head.y)) > 4);
            assertTrue(!body.contains(bomb) && !board.getObstacles().contains(bomb) && !bomb.equals(coin));
            assertTrue(board.removeBomb(bomb));
            assertTrue(!board.removeBomb(bomb));
        }
        board.spawnBombs(head, body, coin);
        board.clearBombs();
        assertTrue(board.getBombs().isEmpty());
    }

    /**
     * Checks single-rock placement outside the head zone up to the ten-rock cap.
     */
    @Test
    void silverPickupsPlaceOneRockWithHeadClearance() {
        Obstacle obstacle = new Obstacle(20, 20);
        Point head = new Point(10, 10);
        List<Point> body = List.of(new Point(11, 10), new Point(12, 10));
        for (int count = 1; count <= 10; count++) {
            assertTrue(obstacle.hasRoomForRock());
            obstacle.newObstacles(head, body, head, 1);
            assertEquals(count, obstacle.getObstacles().size());
            Point rock = obstacle.getObstacles().getLast();
            assertTrue(Math.max(Math.abs(rock.x - head.x), Math.abs(rock.y - head.y)) >= 5);
            assertTrue(!body.contains(rock));
        }
        org.junit.jupiter.api.Assertions.assertFalse(obstacle.hasRoomForRock());
        assertEquals(10, obstacle.getObstacles().size());
    }

    /**
     * Checks that the cell beside the tail remains available when the tail itself is excluded.
     */
    @Test
    void rockCanSpawnBesideTailButCannotOccupySnakeCells() {
        Obstacle board = new Obstacle(6, 2);
        Point head = new Point(0, 0);
        List<Point> body = List.of(new Point(5, 0), new Point(4, 0), new Point(3, 0),
                new Point(2, 0), new Point(1, 0));
        board.newObstacles(head, body, head, 1);
        assertEquals(List.of(new Point(5, 1)), board.getObstacles());
    }

    /**
     * Checks that repeated batches cannot exceed ten rocks.
     */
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

    /**
     * Checks that a small board with no safe cells stays empty.
     */
    @Test
    void usesOnlyFreeCellsAndStopsWhenTheBoardIsTooSmallForMore() {
        Obstacle obstacle = new Obstacle(3, 2);
        Point head = new Point(1, 0);
        List<Point> body = List.of(new Point(2, 0));
        Point coin = new Point(1, 1);

        obstacle.newObstacles(head, body, coin, 10);

        assertTrue(obstacle.getObstacles().isEmpty());
    }

    /**
     * Checks that rock placement keeps a narrow corridor connected.
     */
    @Test
    void refusesToBlockTheOnlyRouteToAnEmptyPartOfTheBoard() {
        Obstacle obstacle = new Obstacle(7, 1);
        Point head = new Point(0, 0);

        obstacle.newObstacles(head, List.of(), head, 1);

        assertEquals(List.of(new Point(6, 0)), obstacle.getObstacles());
    }

    /**
     * Checks clear and blocked landing cells across the board edges.
     */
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

    /**
     * Checks that gold permits both rock traversal and wall wrapping.
     */
    @Test
    void goldPowerAllowsPassingThroughObstaclesAndWrappingWithoutBluePower() {
        Obstacle obstacle = new Obstacle(4, 4);
        Point blocked = new Point(3, 1);
        obstacle.getObstacles().add(blocked);

        assertNull(obstacle.resolveDestination(blocked, false, false));
        assertEquals(blocked, obstacle.resolveDestination(blocked, false, true));
        assertEquals(blocked, obstacle.resolveDestination(new Point(-1, 1), false, true));
    }

    /**
     * Checks rock spacing across successive batches, including diagonal separation.
     */
    @Test
    void repeatedPlacementsKeepTwoClearCellsBetweenObstacles() {
        Obstacle obstacle = new Obstacle(20, 20);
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
