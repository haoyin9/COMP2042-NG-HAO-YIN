package com.comp2042;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/**
 * Tracks the head, tail-first body, movement rules and selected sprites.
 */
public class Snake {
    private Color headColor = Color.web("2eb872");
    private Color bodyColor = Color.web("a3de83");
    private boolean dead = false;
    private final Point head = new Point();
    private final ArrayList<Point> body = new ArrayList<>();
    private boolean ignoreBorders = false;
    private boolean noBorder;
    private Obstacle obstacle;
    private Image imgInputHead = new Image("resources/views/res/snakehead.png");
    private ImageView imageHead = new ImageView(imgInputHead);
    private Image imgInputBody = new Image("resources/views/res/snakebody.png");
    private ImageView imageBody = new ImageView(imgInputBody);
    private Image imgInputTurn = new Image("resources/views/res/snaketurnleft.png");
    private ImageView imageTurn = new ImageView(imgInputTurn);
    private Image imgInputTail = new Image("resources/views/res/snaketail.png");
    private ImageView imageTail = new ImageView(imgInputTail);
    private int snakeDir = 270;

    private final SnakeSkin skin;

    /**
     * Reads the appearance used when replaying.
     *
     * @return the current skin
     */
    SnakeSkin getSkin() {
        return skin;
    }

    /**
     * Creates a two-cell snake at the board centre using the classic skin.
     *
     * @param x board width in cells
     * @param y board height in cells
     * @param noBorder whether the difficulty allows permanent wall wrapping
     * @param obstacle board containing rocks and bombs
     */
    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        this(x, y, noBorder, obstacle, SnakeSkin.CLASSIC);
    }

    /**
     * Creates a two-cell snake facing left and applies the chosen skin to every sprite.
     *
     * @param x board width in cells
     * @param y board height in cells
     * @param noBorder whether the difficulty allows permanent wall wrapping
     * @param obstacle board containing rocks and bombs
     * @param skin colour scheme for all segments
     */
    Snake(int x, int y, boolean noBorder, Obstacle obstacle, SnakeSkin skin) {
        this.skin = skin;
        for (ImageView sprite : List.of(imageHead, imageBody, imageTurn, imageTail)) {
            skin.applyTo(sprite);
        }
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.head.setLocation(x / 2, y / 2);
        this.body.add(new Point(x / 2 + 1, y / 2));
    }

    /**
     * Attempts a one-cell move with ordinary collision rules.
     *
     * @param dir direction code U, D, L or R
     */
    public void move(char dir) {
        move(dir, false);
    }

    /**
     * Moves the head and appends its previous position. The pickup check handles tail removal.
     *
     * @param dir direction code U, D, L or R
     * @param invincible whether gold immunity is active
     */
    void move(char dir, boolean invincible) {
        Point next = new Point(head);
        switch (dir) {
            case 'U':
                snakeDir = 0;
                next.translate(0, -1);
                break;

            case 'D':
                snakeDir = 180;
                next.translate(0, 1);
                break;

            case 'L':
                snakeDir = 270;
                next.translate(-1, 0);
                break;

            case 'R':
                snakeDir = 90;
                next.translate(1, 0);
                break;
            default:
                return;
        }

        Point destination = obstacle.resolveDestination(next, ignoreBorders || noBorder, invincible);
        if (destination == null) {
            dead = true;
            return;
        }

        body.add(new Point(head));
        head.setLocation(destination);
        if (isFatalSelfCollision(head, body, invincible)) {
            dead = true;
        }
    }

    /**
     * Checks body overlap while allowing the tail cell to empty on this step.
     *
     * @param head current head cell
     * @param body body cells in tail-to-neck order
     * @param invincible whether gold immunity is active
     * @return true if a segment beyond the tail occupies the new head cell without immunity
     */
    static boolean isFatalSelfCollision(Point head, List<Point> body, boolean invincible) {
        // Index zero is the tail, which leaves its cell on a move without a coin.
        return !invincible && body.lastIndexOf(head) > 0;
    }

    /**
     * Determines the rotation for a straight body segment.
     *
     * @param bodyCount segment index starting at the tail
     * @return 270 degrees for a horizontal segment or zero for a vertical segment or index zero
     */
    public int getBodyDir(int bodyCount) {
        if (bodyCount == 0) {
            return 0;
        } else if (body.get(bodyCount).getY() == body.get(bodyCount - 1).getY()) {
            return 270;
        } else {
            return 0;
        }
    }

    /**
     * Completes a move by removing the tail unless the head collected the coin.
     *
     * @param coin current coin
     * @return true if the snake grew on this move
     */
    public boolean ateCoin(Coin coin) {
        if (!head.equals(coin.getPos())) {
            body.remove(0);
        }
        return head.equals(coin.getPos());
    }

    /**
     * Checks head overlap independently of the gold effect.
     *
     * @return true if the body contains the head position
     */
    public boolean hitSelf() {
        return body.contains(head);
    }

    /**
     * Reads the body in order from tail to neck.
     *
     * @return a shallow copy of the segment list
     */
    public ArrayList<Point> getBody() {
        return new ArrayList<>(body);
    }

    /**
     * Reads the current head coordinates.
     *
     * @return a copy of the head position
     */
    public Point getHead() {
        return new Point(head);
    }

    /**
     * Reads the base head colour.
     *
     * @return the configured head colour
     */
    public Color getHeadColor() {
        return headColor;
    }

    /**
     * Reads the base body colour.
     *
     * @return the configured body colour
     */
    public Color getBodyColor() {
        return bodyColor;
    }

    /**
     * Checks whether a fatal collision occurred.
     *
     * @return true if the snake has died
     */
    public boolean getDead() {
        return dead;
    }

    /**
     * Changes temporary wall wrapping for the blue coin effect.
     *
     * @param ign whether to enable temporary wall wrapping
     */
    public void ignoreBorders(boolean ign) {
        ignoreBorders = ign;
    }

    /**
     * Provides the skinned head sprite for drawing.
     *
     * @return the reusable image view
     */
    public ImageView getImageViewHead() {
        return imageHead;
    }

    /**
     * Provides the skinned body sprite for drawing.
     *
     * @return the reusable image view
     */
    public ImageView getImageViewBody() {
        return imageBody;
    }

    /**
     * Provides the skinned turn sprite for drawing.
     *
     * @return the reusable image view
     */
    public ImageView getImageViewTurn() {
        return imageTurn;
    }

    /**
     * Reads the heading used to rotate the head sprite.
     *
     * @return clockwise degrees from upward
     */
    public int getSnakeDir() {
        return snakeDir;
    }

    /**
     * Provides the skinned tail sprite for drawing.
     *
     * @return the reusable image view
     */
    public ImageView getImageViewTail() {
        return imageTail;
    }
}
