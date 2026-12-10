package com.comp2042;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {
    @Test
    void replayRestoresTheOriginalWinTargetAfterObstacles() {
        Game game = new Game(3, 3, true, 'N');
        game.decMaxScore(3);
        for (int i = 0; i < 3; i++) {
            game.incScore();
            assertFalse(game.gameWon());
        }
        game.incScore();
        assertTrue(game.gameWon());

        game.resetScore();
        for (int i = 0; i < 6; i++) {
            game.incScore();
            assertFalse(game.gameWon());
        }
        game.incScore();
        assertTrue(game.gameWon());
    }

    @Test
    void winsAtTheCoinTargetAndClearsTheWinOnReset() {
        Game game = new Game(2, 2, false, 'N');
        game.addPoints(15);
        game.incScore();
        assertFalse(game.gameWon());

        game.addPoints(5);
        game.incScore();
        assertTrue(game.gameWon());
        assertEquals(20, game.getScorePoints());

        game.resetScore();
        assertFalse(game.gameWon());
        assertEquals(0, game.getScorePoints());
    }
}
