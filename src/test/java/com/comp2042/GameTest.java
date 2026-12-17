package com.comp2042;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the win target, score reset and gold countdown.
 */
class GameTest {
    /**
     * Checks activation, refresh, expiry and explicit cancellation of gold immunity.
     */
    @Test
    void goldPowerLastsTenSecondsAndAnotherGoldCoinRefreshesIt() {
        Game game = new Game(20, 20, true, 'N');
        assertEquals(0, game.getGoldSecondsRemaining());
        game.activateGoldPower();
        assertEquals(10, game.getGoldSecondsRemaining());
        game.tickGoldPower();
        assertEquals(9, game.getGoldSecondsRemaining());
        game.activateGoldPower();
        assertEquals(10, game.getGoldSecondsRemaining());

        for (int i = 0; i < 9; i++) {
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

    /**
     * Checks that replay restores the target after rocks reduce it.
     */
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

    /**
     * Checks that reaching the pickup target wins and resetting clears the result.
     */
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
