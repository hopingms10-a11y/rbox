package com.example.playerhighlight.mixin;

import com.example.playerhighlight.HighlightContext;
import net.minecraft.client.render.command.OrderedRenderCommandQueueImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * submitModel(model, state, matrices, renderLayer, light, overlay, tintedColor, sprite, outlineColor, crumbling)
 * ints in order: light(0) overlay(1) tintedColor(2) outlineColor(3)
 */
@Mixin(OrderedRenderCommandQueueImpl.class)
public class OrderedRenderCommandQueueImplMixin {
    @ModifyVariable(method = "submitModel", at = @At("HEAD"), argsOnly = true, ordinal = 2, require = 0)
    private int playerhighlight$tint(int tintedColor) {
        return HighlightContext.apply(tintedColor);
    }
}
