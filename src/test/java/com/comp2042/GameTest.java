package com.comp2042;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {
    @Test
    void goldPowerLastsFifteenSecondsAndAnotherGoldCoinRefreshesIt() {
        Game game = new Game(20, 20, true, 'N');
        assertEquals(0, game.getGoldSecondsRemaining());
        game.activateGoldPower();
        assertEquals(15, game.getGoldSecondsRemaining());
        game.tickGoldPower();
        assertEquals(14, game.getGoldSecondsRemaining());
        game.activateGoldPower();
        assertEquals(15, game.getGoldSecondsRemaining());

        for (int i = 0; i < 14; i++) {
            game.tickGoldPower();
        }
        assertEquals(1, game.getGoldSecondsRemaining());
        game.tickGoldPower();
        game.tickGoldPower();
        assertEquals(0, game.getGoldSecondsRemaining());

        game.activateGoldPower();
        game.clearGoldPower();
        assertEquals(0, game.getGoldSecondsRemaining());
    }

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
