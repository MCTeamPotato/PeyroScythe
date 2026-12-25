package com.rinko1231.peyroscythe.mixin;

import com.rinko1231.peyroscythe.client.SinfireScreenFire;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {

    @Inject(method = "renderScreenEffect", at = @At("TAIL"))
    private static void peyro$renderSinfire(Minecraft minecraft, PoseStack poseStack, CallbackInfo ci) {
        SinfireScreenFire.render(minecraft, poseStack);
    }
}
