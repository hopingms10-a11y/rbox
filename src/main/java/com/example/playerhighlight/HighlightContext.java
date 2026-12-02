package com.example.playerhighlight;

/**
 * Holds the tint of the player that is being rendered right now.
 * Everything that player submits to the render queue (body, armor, elytra, cape ...)
 * gets this color while the value is non-zero.
 */
public final class HighlightContext {
    /** ARGB, 0 = no highlight active. */
    public static int color = 0;

    private HighlightContext() {}

    public static int apply(int original) {
        return color != 0 ? color : original;
    }
}
