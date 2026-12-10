package com.comp2042;

import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.scene.paint.Color;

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

    public boolean gameWon() {
        return score == maxScore;
    }

    public void incScore() {
        score++;
    }

    int getCoinsCollected() {
        return score;
    }

    void activateGoldPower() {
        goldSecondsRemaining = GOLD_POWER_SECONDS;
    }

    void tickGoldPower() {
        goldSecondsRemaining = Math.max(0, goldSecondsRemaining - 1);
    }

    int getGoldSecondsRemaining() {
        return goldSecondsRemaining;
    }

    void clearGoldPower() {
        goldSecondsRemaining = 0;
    }

    public void decMaxScore(int num) {
        this.maxScore -= num;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void resetScore() {
        score = 0;
        scorePoints.set(0);
        maxScore = width * height - 2;
    }

    public Color getColor() {
        return color;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public void addPoints(int n) {
        scorePoints.set(scorePoints.get() + n);
    }

    public int getScorePoints() {
        return scorePoints.get();
    }

    ReadOnlyIntegerProperty scorePointsProperty() {
        return scorePoints.getReadOnlyProperty();
    }

    public boolean isPowerUp() {
        return powerUp;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean isNoBorder() {
        return noBorder;
    }
}
