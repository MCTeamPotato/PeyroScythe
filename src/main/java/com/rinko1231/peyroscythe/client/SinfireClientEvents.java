package com.rinko1231.peyroscythe.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.rinko1231.peyroscythe.PeyroScythe;
import com.rinko1231.peyroscythe.init.MobEffectRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = PeyroScythe.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class SinfireClientEvents {

    private SinfireClientEvents() {
    }

    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Post<LivingEntity, ?> event) {
        LivingEntity entity = event.getEntity();
        if (!entity.hasEffect(MobEffectRegistry.SINFIRE_EMBRACE.get())) {
            return;
        }

        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(SinfireScreenFire.SINFIRE_FIRE);

        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource buffer = event.getMultiBufferSource();

        float width = Math.max(0.32F, entity.getBbWidth() * 0.9F);
        float height = Math.max(0.75F, entity.getBbHeight() * 1.05F);
        float alpha = 0.62F + 0.10F * Mth.sin((entity.tickCount + event.getPartialTick()) * 0.45F);

        poseStack.pushPose();
        poseStack.translate(0.0D, entity.getBbHeight() * 0.5D, 0.0D);
        Matrix4f matrix = poseStack.last().pose();
        VertexConsumer consumer = buffer.getBuffer(SinfireRenderTypes.fireAtlas());

        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();

        // 两片交叉的竖直火焰面，保留原版动画精灵的当前帧 UV
        drawPlaneXY(consumer, matrix, width * 0.5F, height * 0.5F, u0, u1, v0, v1, alpha);
        drawPlaneZY(consumer, matrix, width * 0.5F, height * 0.5F, u0, u1, v0, v1, alpha);

        poseStack.popPose();
    }

    private static void drawPlaneXY(VertexConsumer consumer, Matrix4f matrix,
                                    float halfWidth, float halfHeight,
                                    float u0, float u1, float v0, float v1, float alpha) {
        consumer.vertex(matrix, -halfWidth, -halfHeight, 0.0F).color(1.0F, 1.0F, 1.0F, alpha).uv(u0, v1).endVertex();
        consumer.vertex(matrix, halfWidth, -halfHeight, 0.0F).color(1.0F, 1.0F, 1.0F, alpha).uv(u1, v1).endVertex();
        consumer.vertex(matrix, halfWidth, halfHeight, 0.0F).color(1.0F, 1.0F, 1.0F, alpha).uv(u1, v0).endVertex();
        consumer.vertex(matrix, -halfWidth, halfHeight, 0.0F).color(1.0F, 1.0F, 1.0F, alpha).uv(u0, v0).endVertex();
    }

    private static void drawPlaneZY(VertexConsumer consumer, Matrix4f matrix,
                                    float halfWidth, float halfHeight,
                                    float u0, float u1, float v0, float v1, float alpha) {
        consumer.vertex(matrix, 0.0F, -halfHeight, -halfWidth).color(1.0F, 1.0F, 1.0F, alpha).uv(u0, v1).endVertex();
        consumer.vertex(matrix, 0.0F, -halfHeight, halfWidth).color(1.0F, 1.0F, 1.0F, alpha).uv(u1, v1).endVertex();
        consumer.vertex(matrix, 0.0F, halfHeight, halfWidth).color(1.0F, 1.0F, 1.0F, alpha).uv(u1, v0).endVertex();
        consumer.vertex(matrix, 0.0F, halfHeight, -halfWidth).color(1.0F, 1.0F, 1.0F, alpha).uv(u0, v0).endVertex();
    }
}
