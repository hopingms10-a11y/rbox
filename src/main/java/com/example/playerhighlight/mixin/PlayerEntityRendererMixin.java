package com.example.playerhighlight.mixin;

import com.example.playerhighlight.HighlightAccess;
import com.example.playerhighlight.HighlightConfig;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class PlayerEntityRendererMixin {

    /** Render states are reused, so the color must be (re)written on every update. */
    @Inject(method = "updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"))
    private void playerhighlight$storeColor(LivingEntity entity, LivingEntityRenderState state,
                                            float tickDelta, CallbackInfo ci) {
        // Only player render states carry the HighlightAccess mixin
        if (state instanceof HighlightAccess access) {
            int color = HighlightConfig.INSTANCE.getColorFor(entity.getName().getString());
            access.playerhighlight$setColor(color);
        }
    }
}
