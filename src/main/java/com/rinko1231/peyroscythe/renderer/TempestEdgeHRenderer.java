package com.rinko1231.peyroscythe.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.rinko1231.peyroscythe.spellentity.TempestEdgeHProjectile;
import com.rinko1231.peyroscythe.utils.tempest.TempestEdgeVisual;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 横向剑气（潜行施放）：范围更大、可以砍树的那一刀。
 * 与竖向剑气共用浅青绿刀光材质，只改变刀面朝向。
 */
public class TempestEdgeHRenderer extends EntityRenderer<TempestEdgeHProjectile> {

    public TempestEdgeHRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(TempestEdgeHProjectile entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int light) {
        poseStack.pushPose();

        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot())));
        poseStack.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));

        float oldWidth = (float) entity.oldBB.getXsize();
        float width = entity.getBbWidth();
        width = oldWidth + (width - oldWidth) * Math.min(partialTicks, 1.0F);

        TempestEdgeVisual.render(poseStack, bufferSource, width,
                entity.tickCount + partialTicks, entity.animationSeed,
                entity.isNoAiFrozen() ? 0 : entity.tickCount);

        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, bufferSource, light);
    }

    @Override
    public ResourceLocation getTextureLocation(TempestEdgeHProjectile entity) {
        return TempestEdgeVisual.SLASH;
    }
}
