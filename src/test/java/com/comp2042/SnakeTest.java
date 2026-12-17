package com.comp2042;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks self-collision with a moving tail and temporary immunity.
 */
class SnakeTest {
    /**
     * Checks the same body crossing with and without immunity.
     */
    @Test
    void crossingTheBodyIsSafeOnlyWhileInvincible() {
        Point middle = new Point(2, 1);
        List<Point> body = List.of(new Point(1, 1), middle, new Point(2, 2));

        assertFalse(Snake.isFatalSelfCollision(middle, body, true));
        assertTrue(Snake.isFatalSelfCollision(middle, body, false));
    }

    /**
     * Checks that a second segment can make a vacating tail cell fatal.
     */
    @Test
    void aVacatingTailCellIsSafeUnlessAnotherSegmentStillOccupiesIt() {
        Point tail = new Point(1, 1);
        Point middle = new Point(2, 1);

        assertFalse(Snake.isFatalSelfCollision(tail, List.of(tail, middle), false));
        assertTrue(Snake.isFatalSelfCollision(tail, List.of(tail, middle, tail), false));
    }
}
