package com.example.playerhighlight.mixin;

import com.example.playerhighlight.HighlightAccess;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PlayerEntityRenderState.class)
public class PlayerEntityRenderStateMixin implements HighlightAccess {
    @Unique
    private int playerhighlight$color = 0;

    @Override
    public int playerhighlight$getColor() {
        return playerhighlight$color;
    }

    @Override
    public void playerhighlight$setColor(int argb) {
        this.playerhighlight$color = argb;
    }
}
