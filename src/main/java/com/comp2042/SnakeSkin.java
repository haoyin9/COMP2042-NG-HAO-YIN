package com.comp2042;

import javafx.scene.effect.ColorAdjust;
import javafx.scene.Node;

/**
 * Defines the colour adjustments shared by the skin preview and playing snake.
 */
enum SnakeSkin {
    CLASSIC("Classic Green", 0),
    OCEAN("Ocean Blue", 0.66),
    EMBER("Ember Red", -0.66);

    private final String label;
    private final double hue;

    /**
     * Pairs a menu label with its hue adjustment.
     *
     * @param label name displayed in the picker
     * @param hue JavaFX hue adjustment
     */
    SnakeSkin(String label, double hue) {
        this.label = label;
        this.hue = hue;
    }

    /**
     * Applies the selected hue or clears the colour effect for the classic skin.
     *
     * @param sprite snake sprite or preview group
     */
    void applyTo(Node sprite) {
        sprite.setEffect(hue == 0 ? null : new ColorAdjust(hue, 0, 0, 0));
    }

    /**
     * Provides the name shown in the skin picker.
     *
     * @return the display label
     */
    @Override
    public String toString() {
        return label;
    }
}