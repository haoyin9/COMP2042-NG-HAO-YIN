package com.comp2042;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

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

    SnakeSkin getSkin() {
        return skin;
    }

    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        this(x, y, noBorder, obstacle, SnakeSkin.CLASSIC);
    }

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

    public void move(char dir) {
        move(dir, false);
    }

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

    static boolean isFatalSelfCollision(Point head, List<Point> body, boolean invincible) {
        // Index zero is the tail, which leaves its cell on a move without a coin.
        return !invincible && body.lastIndexOf(head) > 0;
    }

    public int getBodyDir(int bodyCount) {
        if (bodyCount == 0) {
            return 0;
        } else if (body.get(bodyCount).getY() == body.get(bodyCount - 1).getY()) {
            return 270;
        } else {
            return 0;
        }
    }

    public boolean ateCoin(Coin coin) {
        if (!head.equals(coin.getPos())) {
            body.remove(0);
        }
        return head.equals(coin.getPos());
    }

    public boolean hitSelf() {
        return body.contains(head);
    }

    public ArrayList<Point> getBody() {
        return new ArrayList<>(body);
    }

    public Point getHead() {
        return new Point(head);
    }

    public Color getHeadColor() {
        return headColor;
    }

    public Color getBodyColor() {
        return bodyColor;
    }

    public boolean getDead() {
        return dead;
    }

    public void ignoreBorders(boolean ign) {
        ignoreBorders = ign;
    }

    public ImageView getImageViewHead() {
        return imageHead;
    }

    public ImageView getImageViewBody() {
        return imageBody;
    }

    public ImageView getImageViewTurn() {
        return imageTurn;
    }

    public int getSnakeDir() {
        return snakeDir;
    }

    public ImageView getImageViewTail() {
        return imageTail;
    }
}
