package com.rinko1231.peyroscythe.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.rinko1231.peyroscythe.spellentity.TempestEdgeProjectile;
import com.rinko1231.peyroscythe.utils.tempest.TempestEdgeVisual;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 竖向剑气（站姿施放）：高伤害、可破坏方块的那一刀。
 * 刀光采用浅青绿色的加色多层渲染，并沿飞行反方向拖出残影。
 */
public class TempestEdgeRenderer extends EntityRenderer<TempestEdgeProjectile> {

    public TempestEdgeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(TempestEdgeProjectile entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int light) {
        poseStack.pushPose();

        // 朝向：偏航 + 俯仰，竖直刀光再绕 Z 轴转 90°
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot())));
        poseStack.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
        poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));

        float oldWidth = (float) entity.oldBB.getYsize();
        float width = entity.getBbHeight();
        width = oldWidth + (width - oldWidth) * Math.min(partialTicks, 1.0F);

        TempestEdgeVisual.render(poseStack, bufferSource, width,
                entity.tickCount + partialTicks, entity.animationSeed,
                entity.isNoAiFrozen() ? 0 : entity.tickCount);

        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, bufferSource, light);
    }

    @Override
    public ResourceLocation getTextureLocation(TempestEdgeProjectile entity) {
        return TempestEdgeVisual.SLASH;
    }
}
