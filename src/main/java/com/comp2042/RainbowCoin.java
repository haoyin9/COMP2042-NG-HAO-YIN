package com.comp2042;

import javafx.scene.image.Image;

/**
 * The rainbow coin increases speed until the next coin.
 */
public class RainbowCoin extends Coin {
    private Image image = new Image("resources/views/res/rainbowcoin.png");

    /**
     * Places a rainbow coin away from the snake and rocks. A bomb yields its cell if necessary.
     *
     * @param x board width in cells
     * @param y board height in cells
     * @param snek snake for this round
     * @param obstacle board containing rocks and bombs
     */
    public RainbowCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /**
     * Determines the reward for this rainbow coin.
     *
     * @return 30 points
     */
    public int getPoints() {
        return 30;
    }

    /**
     * Reads the temporary increase in movement speed.
     *
     * @return five additional movement ticks per second
     */
    public double getSpeedBonus() {
        double speedBonus = 5;
        return speedBonus;
    }

    /**
     * Provides the rainbow coin sprite.
     *
     * @return the image drawn on the board
     */
    public Image getImage() {
        return image;
    }
}
