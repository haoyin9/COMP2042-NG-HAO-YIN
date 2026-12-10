package com.comp2042;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObstacleTest {
    @Test
    void fillsOnlyFreeCellsInsideTheBoardEvenWhenAskedForMore() {
        Obstacle obstacle = new Obstacle(3, 2);
        Point head = new Point(1, 0);
        List<Point> body = List.of(new Point(2, 0));
        Point coin = new Point(1, 1);

        obstacle.newObstacles(head, body, coin, 10);

        assertEquals(3, obstacle.getObstacles().size());
        assertEquals(Set.of(new Point(0, 0), new Point(0, 1), new Point(2, 1)),
                new HashSet<>(obstacle.getObstacles()));
        obstacle.newObstacles(head, body, coin, 10);
        assertEquals(3, obstacle.getObstacles().size());
    }

    @Test
    void repeatedPlacementsKeepExistingObstaclesAndAddDistinctCells() {
        Obstacle obstacle = new Obstacle(4, 4);
        Point head = new Point(1, 1);
        List<Point> body = List.of(new Point(2, 1));
        Point coin = new Point(3, 3);

        obstacle.newObstacles(head, body, coin, 4);
        Set<Point> firstBatch = new HashSet<>(obstacle.getObstacles());
        obstacle.newObstacles(head, body, coin, 4);

        assertEquals(8, obstacle.getObstacles().size());
        Set<Point> all = new HashSet<>(obstacle.getObstacles());
        assertEquals(8, all.size());
        assertTrue(all.containsAll(firstBatch));
    }
}
