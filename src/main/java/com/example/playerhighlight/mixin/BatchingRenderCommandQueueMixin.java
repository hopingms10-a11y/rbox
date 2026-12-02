package com.example.playerhighlight.mixin;

import com.example.playerhighlight.HighlightContext;
import net.minecraft.client.render.command.BatchingRenderCommandQueue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Equipment (armor / elytra / ...) is submitted through the batching queue. Same signature as above. */
@Mixin(BatchingRenderCommandQueue.class)
public class BatchingRenderCommandQueueMixin {
    @ModifyVariable(method = "submitModel", at = @At("HEAD"), argsOnly = true, ordinal = 2, require = 0)
    private int playerhighlight$tint(int tintedColor) {
        return HighlightContext.apply(tintedColor);
    }
}
