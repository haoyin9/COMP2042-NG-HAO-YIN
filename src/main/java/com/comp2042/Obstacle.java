package com.comp2042;

import javafx.scene.paint.Color;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Obstacle {
    private Color color = Color.BLACK;
    private ArrayList<Point> obstacles = new ArrayList<>();
    private int x;
    private int y;

    public Obstacle(int x, int y) {
       this.x = x;
       this.y = y;
    }

    public void newObstacles(Snake snek, Coin coin, int amount) {
        newObstacles(snek.getHead(), snek.getBody(), coin.getPos(), amount);
    }

    void newObstacles(Point head, List<Point> body, Point coin, int amount) {
        if (amount <= 0 || obstacles.size() > 50) {
            return;
        }

        Set<Point> occupied = new HashSet<>(obstacles);
        occupied.add(head);
        occupied.addAll(body);
        occupied.add(coin);

        List<Point> available = new ArrayList<>();
        for (int row = 0; row < y; row++) {
            for (int column = 0; column < x; column++) {
                Point cell = new Point(column, row);
                if (!occupied.contains(cell)) {
                    available.add(cell);
                }
            }
        }
        Collections.shuffle(available);
        obstacles.addAll(available.subList(0, Math.min(amount, available.size())));
    }

    public Color getColor() {
        return color;
    }

    public ArrayList<Point> getObstacles() {
        return obstacles;
    }

    public void reset() {
        obstacles.clear();
    }
}
