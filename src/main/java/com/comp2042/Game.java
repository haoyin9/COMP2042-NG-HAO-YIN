package com.comp2042;

import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.scene.paint.Color;

/**
 * Tracks round settings, the coin target, awarded points and remaining gold immunity.
 */
public class Game {
    static final int GOLD_POWER_SECONDS = 10;

    private Color color = Color.web("feffe4");
    private int width;
    private int height;
    private int score;
    private int maxScore;
    private double multiplier;
    private final ReadOnlyIntegerWrapper scorePoints = new ReadOnlyIntegerWrapper();
    private double speed;
    private boolean powerUp;
    private boolean noBorder;
    private int goldSecondsRemaining;

    /**
     * Sets the board size and initial target, allowing two cells for the starting snake.
     *
     * @param x board width in cells
     * @param y board height in cells
     * @param powerUp whether special coins are enabled
     * @param difficulty E for easy, N for normal or H for hard
     */
    public Game(int x, int y, boolean powerUp, char difficulty) {
        if (difficulty == 'E') {
            speed = 8.5;
            noBorder = true;
        } else if (difficulty == 'N') {
            speed = 8.5;
            noBorder = false;
        } else if (difficulty == 'H') {
            speed = 13;
            noBorder = false;
        }
        this.powerUp = powerUp;
        width = x;
        height = y;
        maxScore = x * y - 2;
        this.powerUp = powerUp;
        if (height > 50) {
            multiplier = 10;
        } else {
            multiplier = 20;
        }
    }

    /**
     * Checks the coin count against the target adjusted for rocks.
     *
     * @return true when the target has been reached exactly
     */
    public boolean gameWon() {
        return score == maxScore;
    }

    /**
     * Counts one collected coin towards victory, regardless of its point value.
     */
    public void incScore() {
        score++;
    }

    /**
     * Reads progress towards the round target.
     *
     * @return the number of coins collected since the last reset
     */
    int getCoinsCollected() {
        return score;
    }

    /**
     * Starts or refreshes ten seconds of gold immunity.
     */
    void activateGoldPower() {
        goldSecondsRemaining = GOLD_POWER_SECONDS;
    }

    /**
     * Consumes one second of immunity, stopping at zero.
     */
    void tickGoldPower() {
        goldSecondsRemaining = Math.max(0, goldSecondsRemaining - 1);
    }

    /**
     * Reads the gold countdown.
     *
     * @return whole seconds left, or zero when inactive
     */
    int getGoldSecondsRemaining() {
        return goldSecondsRemaining;
    }

    /**
     * Ends gold immunity immediately.
     */
    void clearGoldPower() {
        goldSecondsRemaining = 0;
    }

    /**
     * Reduces the number of coins needed to fill the remaining board.
     *
     * @param num number of newly occupied rock cells
     */
    public void decMaxScore(int num) {
        this.maxScore -= num;
    }

    /**
     * Reads the horizontal board size.
     *
     * @return the number of columns
     */
    public int getWidth() {
        return width;
    }

    /**
     * Reads the vertical board size.
     *
     * @return the number of rows
     */
    public int getHeight() {
        return height;
    }

    /**
     * Clears points and pickups and restores the target for a board without rocks.
     */
    public void resetScore() {
        score = 0;
        scorePoints.set(0);
        maxScore = width * height - 2;
    }

    /**
     * Reads the base board colour.
     *
     * @return the configured JavaFX colour
     */
    public Color getColor() {
        return color;
    }

    /**
     * Determines the cell size before fullscreen scaling.
     *
     * @return pixels per cell
     */
    public double getMultiplier() {
        return multiplier;
    }

    /**
     * Applies a reward or penalty to the displayed score.
     *
     * @param n signed change in points
     */
    public void addPoints(int n) {
        scorePoints.set(scorePoints.get() + n);
    }

    /**
     * Reads the current points total.
     *
     * @return points after rewards and penalties, possibly negative
     */
    public int getScorePoints() {
        return scorePoints.get();
    }

    /**
     * Exposes score changes to the record tracker.
     *
     * @return a read-only observable points total
     */
    ReadOnlyIntegerProperty scorePointsProperty() {
        return scorePoints.getReadOnlyProperty();
    }

    /**
     * Checks whether special coins can appear.
     *
     * @return true when power-ups are enabled
     */
    public boolean isPowerUp() {
        return powerUp;
    }

    /**
     * Reads the movement rate before temporary bonuses.
     *
     * @return base movement ticks per second
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Checks the default wall rule for this difficulty.
     *
     * @return true if the snake can wrap without a coin
     */
    public boolean isNoBorder() {
        return noBorder;
    }
}
