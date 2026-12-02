package com.example.playerhighlight;

/** Duck interface added to PlayerEntityRenderState by a mixin. 0 = no highlight. */
public interface HighlightAccess {
    int playerhighlight$getColor();

    void playerhighlight$setColor(int argb);
}
