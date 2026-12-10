package com.comp2042;

import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;

enum SnakeSkin {
    CLASSIC("Classic Green", 0),
    OCEAN("Ocean Blue", 0.66),
    EMBER("Ember Red", -0.66);

    private final String label;
    private final double hue;

    SnakeSkin(String label, double hue) {
        this.label = label;
        this.hue = hue;
    }

    void applyTo(ImageView sprite) {
        sprite.setEffect(hue == 0 ? null : new ColorAdjust(hue, 0, 0, 0));
    }

    @Override
    public String toString() {
        return label;
    }
}