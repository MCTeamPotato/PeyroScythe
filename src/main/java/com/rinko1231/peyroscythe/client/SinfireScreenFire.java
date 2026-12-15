package com.rinko1231.peyroscythe.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.rinko1231.peyroscythe.PeyroScythe;
import com.rinko1231.peyroscythe.init.MobEffectRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Matrix4f;

/**
 * 复刻原版 ScreenEffectRenderer.renderFire 的两片交叉火面。
 * 贴图来自方块图集里的 peyroscythe:block/sinfire/fire_0，保留原版 16x512 动画。
 */
public final class SinfireScreenFire {

    public static final ResourceLocation SINFIRE_FIRE =
            PeyroScythe.id("block/sinfire/fire_0");

    private SinfireScreenFire() {
    }

    public static void render(Minecraft minecraft, PoseStack poseStack) {
        if (minecraft.player == null || minecraft.screen != null || minecraft.options.hideGui) {
            return;
        }
        if (!minecraft.options.getCameraType().isFirstPerson()) {
            return;
        }
        if (!minecraft.player.hasEffect(MobEffectRegistry.SINFIRE_EMBRACE.get())) {
            return;
        }

        TextureAtlasSprite sprite = minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(SINFIRE_FIRE);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();

        RenderSystem.setShader(GameRenderer::getPositionColorTexShader);
        RenderSystem.depthFunc(519); // GL_LEQUAL
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderTexture(0, sprite.atlasLocation());

        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float uMid = (u0 + u1) / 2.0F;
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();
        float vMid = (v0 + v1) / 2.0F;
        float shrink = sprite.uvShrinkRatio();
        float su0 = Mth.lerp(shrink, u0, uMid);
        float su1 = Mth.lerp(shrink, u1, uMid);
        float sv0 = Mth.lerp(shrink, v0, vMid);
        float sv1 = Mth.lerp(shrink, v1, vMid);

        for (int i = 0; i < 2; i++) {
            poseStack.pushPose();
            // 原版 -0.3；这里整体下移一些
            poseStack.translate(-(i * 2 - 1) * 0.24F, -0.38F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees((i * 2 - 1) * 10.0F));
            Matrix4f matrix = poseStack.last().pose();

            buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX);
            buffer.vertex(matrix, -0.5F, -0.5F, -0.5F).color(1.0F, 1.0F, 1.0F, 0.82F).uv(su1, sv1).endVertex();
            buffer.vertex(matrix, 0.5F, -0.5F, -0.5F).color(1.0F, 1.0F, 1.0F, 0.82F).uv(su0, sv1).endVertex();
            buffer.vertex(matrix, 0.5F, 0.5F, -0.5F).color(1.0F, 1.0F, 1.0F, 0.82F).uv(su0, sv0).endVertex();
            buffer.vertex(matrix, -0.5F, 0.5F, -0.5F).color(1.0F, 1.0F, 1.0F, 0.82F).uv(su1, sv0).endVertex();
            BufferUploader.drawWithShader(buffer.end());

            poseStack.popPose();
        }

        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.depthFunc(515);
    }
}
