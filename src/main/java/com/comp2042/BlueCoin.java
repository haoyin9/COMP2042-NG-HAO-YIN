package com.comp2042;

import javafx.scene.image.Image;

/**
 * The blue coin enables wall wrapping until the next coin.
 */
public class BlueCoin extends Coin {
    private Image image = new Image("resources/views/res/bluecoin.png");

    /**
     * Places a blue coin away from the snake and rocks. A bomb yields its cell if necessary.
     *
     * @param x board width in cells
     * @param y board height in cells
     * @param snek snake for this round
     * @param obstacle board containing rocks and bombs
     */
    public BlueCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /**
     * Determines the reward for this blue coin.
     *
     * @return 20 points
     */
    public int getPoints() {
        return 20;
    }

    /**
     * Provides the blue coin sprite.
     *
     * @return the image drawn on the board
     */
    public Image getImage() {
        return image;
    }
}
