package com.example.playerhighlight.mixin;

import com.example.playerhighlight.HighlightAccess;
import com.example.playerhighlight.HighlightContext;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    /** Tint color (ARGB) of the body. Vanilla multiplies this with the texture, alpha = opacity. */
    @Inject(method = "getMixColor", at = @At("HEAD"), cancellable = true)
    private void playerhighlight$mixColor(LivingEntityRenderState state, CallbackInfoReturnable<Integer> cir) {
        if (state instanceof HighlightAccess access) {
            int color = access.playerhighlight$getColor();
            if (color != 0) {
                cir.setReturnValue(color);
            }
        }
    }

    /** Alpha only works with a translucent render layer, so force it for highlighted players. */
    @WrapMethod(method = "getRenderLayer")
    private RenderLayer playerhighlight$layer(LivingEntityRenderState state, boolean showBody, boolean translucent,
                                              boolean showOutline, Operation<RenderLayer> original) {
        if (state instanceof HighlightAccess access && access.playerhighlight$getColor() != 0 && showBody) {
            translucent = true;
        }
        return original.call(state, showBody, translucent, showOutline);
    }

    /**
     * While a highlighted player is being rendered, remember its color so that armor, elytra, cape ...
     * (rendered by feature renderers) get the same tint. Restored in finally, even if rendering throws.
     */
    @WrapMethod(method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V")
    private void playerhighlight$renderScope(LivingEntityRenderState state, MatrixStack matrices,
                                             OrderedRenderCommandQueue queue, CameraRenderState camera,
                                             Operation<Void> original) {
        int previous = HighlightContext.color;
        HighlightContext.color = (state instanceof HighlightAccess access) ? access.playerhighlight$getColor() : 0;
        try {
            original.call(state, matrices, queue, camera);
        } finally {
            HighlightContext.color = previous;
        }
    }
}
