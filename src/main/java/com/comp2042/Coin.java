package com.comp2042;

import javafx.scene.image.Image;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Random;

/**
 * The red coin provides the standard pickup and chooses free cells for all coin types.
 */
public class Coin {
    private Point pos;
    private Image image = new Image("resources/views/res/redcoin.png");

    /**
     * Places a red coin away from the snake and rocks. A bomb yields its cell if necessary.
     *
     * @param x board width in cells
     * @param y board height in cells
     * @param snek snake for this round
     * @param obstacle board containing rocks and bombs
     */
    public Coin(int x, int y, Snake snek, Obstacle obstacle) {
        Set<Point> occupied = new HashSet<>(snek.getBody());
        occupied.add(snek.getHead());
        occupied.addAll(obstacle.getObstacles());
        List<Point> available = new ArrayList<>();
        List<Point> bombCells = new ArrayList<>();
        for (int row = 0; row < y; row++) {
            for (int column = 0; column < x; column++) {
                Point cell = new Point(column, row);
                if (!occupied.contains(cell)) {
                    if (obstacle.getBombs().contains(cell)) {
                        bombCells.add(cell);
                    } else {
                        available.add(cell);
                    }
                }
            }
        }
        // Keep the next coin reachable even when bombs occupy the last free cells.
        List<Point> choices = available.isEmpty() ? bombCells : available;
        pos = choices.get(new Random().nextInt(choices.size()));
        obstacle.removeBomb(pos);
    }

    /**
     * Reads the coin location.
     *
     * @return a copy of its board coordinates
     */
    public Point getPos() {
        return new Point(pos);
    }

    /**
     * Determines the reward for this red coin.
     *
     * @return 10 points
     */
    public int getPoints() {
        return 10;
    }

    /**
     * Provides the red coin sprite.
     *
     * @return the image drawn on the board
     */
    public Image getImage() {
        return image;
    }
}
