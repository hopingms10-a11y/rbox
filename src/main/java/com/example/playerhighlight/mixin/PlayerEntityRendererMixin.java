package com.example.playerhighlight.mixin;

import com.example.playerhighlight.HighlightAccess;
import com.example.playerhighlight.HighlightConfig;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {

    /** Render states are reused, so the color must be (re)written on every update. */
    @Inject(method = "updateRenderState", at = @At("TAIL"))
    private void playerhighlight$storeColor(AbstractClientPlayerEntity player, PlayerEntityRenderState state,
                                            float tickDelta, CallbackInfo ci) {
        int color = HighlightConfig.INSTANCE.getColorFor(player.getName().getString());
        ((HighlightAccess) state).playerhighlight$setColor(color);
    }
}
