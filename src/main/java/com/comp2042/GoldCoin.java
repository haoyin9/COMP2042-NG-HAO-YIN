package com.comp2042;

import javafx.scene.image.Image;

/**
 * The gold coin grants ten seconds of collision immunity and wall wrapping.
 */
public class GoldCoin extends Coin {
    private Image image = new Image("resources/views/res/goldcoin.png");

    /**
     * Places a gold coin away from the snake and rocks. A bomb yields its cell if necessary.
     *
     * @param x board width in cells
     * @param y board height in cells
     * @param snek snake for this round
     * @param obstacle board containing rocks and bombs
     */
    public GoldCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /**
     * Provides the gold coin sprite.
     *
     * @return the image drawn on the board
     */
    public Image getImage() {
        return image;
    }

    /**
     * Determines the reward for this gold coin.
     *
     * @return 50 points
     */
    public int getPoints() {
        return 50;
    }
}
