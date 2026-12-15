package com.rinko1231.peyroscythe.utils.tempest;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.rinko1231.peyroscythe.PeyroScythe;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;


public final class TempestEdgeVisual {

    public static final ResourceLocation SLASH =
            PeyroScythe.id("textures/entity/tempest_edge/tempest_slash.png");
    public static final ResourceLocation GLOW =
            PeyroScythe.id("textures/entity/tempest_edge/tempest_slash_glow.png");
    public static final ResourceLocation EDGE =
            PeyroScythe.id("textures/entity/tempest_edge/tempest_slash_edge.png");

    private static final RenderType SLASH_TYPE = TempestRenderTypes.swordQi(SLASH);
    private static final RenderType GLOW_TYPE = TempestRenderTypes.swordQi(GLOW);
    private static final RenderType EDGE_TYPE = TempestRenderTypes.swordQi(EDGE);


    private static final float VISUAL_SCALE = 0.65F;
    /** 整体再透明 15%。 */
    private static final float TRANSPARENCY = 0.85F;

    private TempestEdgeVisual() {
    }

    public static void render(PoseStack poseStack, MultiBufferSource buffer,
                              float width, float time, int seed, int ageTicks) {
        if (width <= 0.01F) {
            return;
        }

        float fade = ageTicks > 120 ? Mth.clamp(1.0F - (ageTicks - 120) / 40.0F, 0.0F, 1.0F) : 1.0F;
        float pulse = 1.0F + 0.015F * Mth.sin((time + seed) * 0.25F);
        float alpha = (0.82F + 0.08F * Mth.sin((time + seed) * 0.5F)) * fade * TRANSPARENCY;
        float half = width * 0.5F * VISUAL_SCALE * pulse;

        Matrix4f matrix = poseStack.last().pose();

        // 1. 外辉光
        drawQuad(buffer.getBuffer(GLOW_TYPE), matrix,
                half * 1.22F, 0.0F, 0.55F, 1.0F, 0.80F, 0.20F * alpha);

        // 2. 暗色边（增加刀口的可读性）
        drawQuad(buffer.getBuffer(EDGE_TYPE), matrix,
                half * 1.01F, 0.005F, 0.42F, 0.92F, 0.70F, 0.30F * alpha);

        // 3. 主刀光（贴图本身是浅青绿+白芯）
        drawQuad(buffer.getBuffer(SLASH_TYPE), matrix,
                half, 0.0F, 0.92F, 1.0F, 0.95F, 0.88F * alpha);

        // 4. 沿飞行反方向的 3 层滞后残影，做出 fading
        for (int i = 1; i <= 3; i++) {
            poseStack.pushPose();
            poseStack.translate(0.0F, 0.0F, -half * 0.26F * i);
            float ghostAlpha = alpha * (0.30F / i);
            float ghostScale = 1.0F - 0.07F * i;
            drawQuad(buffer.getBuffer(SLASH_TYPE), poseStack.last().pose(),
                    half * ghostScale, 0.01F, 0.85F, 1.0F, 0.92F, ghostAlpha);
            poseStack.popPose();
        }
    }

    private static void drawQuad(VertexConsumer consumer, Matrix4f matrix,
                                 float half, float y, float r, float g, float b, float a) {
        consumer.vertex(matrix, -half, y, -half).color(r, g, b, a).uv(0.0F, 1.0F).endVertex();
        consumer.vertex(matrix, half, y, -half).color(r, g, b, a).uv(1.0F, 1.0F).endVertex();
        consumer.vertex(matrix, half, y, half).color(r, g, b, a).uv(1.0F, 0.0F).endVertex();
        consumer.vertex(matrix, -half, y, half).color(r, g, b, a).uv(0.0F, 0.0F).endVertex();
    }
}
