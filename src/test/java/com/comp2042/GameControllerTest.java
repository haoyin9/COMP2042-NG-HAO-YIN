package com.comp2042;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

import static com.comp2042.GameController.CoinType.*;
import static org.junit.jupiter.api.Assertions.*;

class GameControllerTest {
    @Test
    void mapsWasdAndArrowKeysToTheSameDirections() {
        assertEquals(KeyCode.UP, GameController.movementDirection(KeyCode.UP));
        assertEquals(KeyCode.UP, GameController.movementDirection(KeyCode.W));
        assertEquals(KeyCode.LEFT, GameController.movementDirection(KeyCode.LEFT));
        assertEquals(KeyCode.LEFT, GameController.movementDirection(KeyCode.A));
        assertEquals(KeyCode.DOWN, GameController.movementDirection(KeyCode.DOWN));
        assertEquals(KeyCode.DOWN, GameController.movementDirection(KeyCode.S));
        assertEquals(KeyCode.RIGHT, GameController.movementDirection(KeyCode.RIGHT));
        assertEquals(KeyCode.RIGHT, GameController.movementDirection(KeyCode.D));
        assertNull(GameController.movementDirection(KeyCode.P));
    }

    @Test
    void appliesTheSameTurnRulesWhenMixingWasdAndArrows() {
        KeyCode up = GameController.movementDirection(KeyCode.W);
        assertFalse(GameController.canChangeDirection(up, GameController.movementDirection(KeyCode.DOWN)));
        assertTrue(GameController.canChangeDirection(up, GameController.movementDirection(KeyCode.LEFT)));
        assertFalse(GameController.canChangeDirection(KeyCode.LEFT, GameController.movementDirection(KeyCode.D)));
    }

    @Test
    void ignoresRepeatedDirectionAndAcceptsTheNextRealTurn() {
        KeyCode right = GameController.movementDirection(KeyCode.D);
        assertFalse(GameController.canChangeDirection(right, GameController.movementDirection(KeyCode.RIGHT)));
        assertTrue(GameController.canChangeDirection(right, GameController.movementDirection(KeyCode.W)));
    }

    @Test
    void rejectsReversalsInAllFourDirections() {
        assertFalse(GameController.canChangeDirection(KeyCode.UP, KeyCode.DOWN));
        assertFalse(GameController.canChangeDirection(KeyCode.DOWN, KeyCode.UP));
        assertFalse(GameController.canChangeDirection(KeyCode.LEFT, KeyCode.RIGHT));
        assertFalse(GameController.canChangeDirection(KeyCode.RIGHT, KeyCode.LEFT));
    }

    @Test
    void acceptsLegalTurnsAndRejectsNonArrowKeys() {
        assertTrue(GameController.canChangeDirection(KeyCode.LEFT, KeyCode.DOWN));
        assertTrue(GameController.canChangeDirection(KeyCode.DOWN, KeyCode.LEFT));
        assertFalse(GameController.canChangeDirection(KeyCode.LEFT, KeyCode.P));
    }

    @Test
    void mapsDistinctRollsToSpecialCoins() {
        assertEquals(24, GameController.COIN_ROLL_COUNT);
        int goldRolls = 0;
        for (int roll = 0; roll < GameController.COIN_ROLL_COUNT; roll++) {
            if (GameController.coinTypeFor(roll, true, 1) == GOLD) {
                goldRolls++;
            }
        }
        assertEquals(1, goldRolls);
        assertEquals(GOLD, GameController.coinTypeFor(1, true, 1));
        assertEquals(RAINBOW, GameController.coinTypeFor(2, true, 1));
        assertEquals(BLUE, GameController.coinTypeFor(3, true, 1));
        assertEquals(SILVER, GameController.coinTypeFor(4, true, 1));
    }

    @Test
    void usesRedCoinForDefaultRollsAndWhenSilverIsBlocked() {
        assertEquals(RED, GameController.coinTypeFor(0, true, 1));
        assertEquals(RED, GameController.coinTypeFor(11, true, 1));
        assertEquals(RED, GameController.coinTypeFor(4, false, 1));
    }

    @Test
    void guaranteesSilverAfterFivePickupsAndStartsFreshOnReplay() {
        Game game = new Game(20, 20, true, 'N');
        for (int i = 0; i < 4; i++) {
            game.incScore();
        }
        assertEquals(RED, GameController.coinTypeFor(0, true, game.getCoinsCollected()));
        assertEquals(SILVER, GameController.coinTypeFor(4, true, game.getCoinsCollected()));

        game.incScore();
        for (int roll = 0; roll < GameController.COIN_ROLL_COUNT; roll++) {
            assertEquals(SILVER, GameController.coinTypeFor(roll, true, game.getCoinsCollected()));
        }
        assertEquals(RED, GameController.coinTypeFor(4, false, game.getCoinsCollected()));
        assertEquals(GOLD, GameController.coinTypeFor(1, false, game.getCoinsCollected()));

        game.resetScore();
        assertEquals(RED, GameController.coinTypeFor(0, true, game.getCoinsCollected()));
    }
}
