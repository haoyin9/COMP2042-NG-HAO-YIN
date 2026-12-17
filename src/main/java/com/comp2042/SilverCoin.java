package com.comp2042;

import javafx.scene.image.Image;

/**
 * The silver coin requests one rock when a safe cell is available.
 */
public class SilverCoin extends Coin {
    private Image image = new Image("resources/views/res/silvercoin.png");

    /**
     * Places a silver coin away from the snake and rocks. A bomb yields its cell if necessary.
     *
     * @param x board width in cells
     * @param y board height in cells
     * @param snek snake for this round
     * @param obstacle board containing rocks and bombs
     */
    public SilverCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /**
     * Provides the silver coin sprite.
     *
     * @return the image drawn on the board
     */
    public Image getImage() {
        return image;
    }

    /**
     * Determines the reward for this silver coin.
     *
     * @return 40 points
     */
    public int getPoints() {
        return 40;
    }
}
