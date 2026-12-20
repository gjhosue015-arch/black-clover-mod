package com.blackclover.client;

import com.blackclover.BlackCloverMod;
import com.blackclover.GrimoireType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * Dibuja el grimorio abierto con aura, halo y circulo magico.
 * El marco de referencia es: +x = derecha de quien lo mira, +y = arriba, +z = hacia quien lo lee.
 */
public final class GrimoireBookRenderer {
    private static final ResourceLocation[] BOOK = new ResourceLocation[5];
    private static final ResourceLocation[] GLOW = new ResourceLocation[5];
    private static final ResourceLocation[] HALO = new ResourceLocation[5];
    private static final ResourceLocation[] CIRCLE = new ResourceLocation[5];

    static {
        for (int i = 0; i < 5; i++) {
            String n = String.valueOf(i + 1);
            BOOK[i] = tex("grimoire_book_" + n);
            GLOW[i] = tex("grimoire_book_" + n + "_glow");
            HALO[i] = tex("aura_" + n);
            CIRCLE[i] = tex("circle_" + n);
        }
    }

    /** El modelo del libro esta de pie con el lado de lectura hacia +x; lo giramos para que mire a +z. */
    private static final Quaternionf BOOK_ROT = new Quaternionf().rotationAxis((float) Math.PI, 1.0F, 0.0F, 1.0F);

    private static GrimoireBookModel model;

    private GrimoireBookRenderer() {}

    private static ResourceLocation tex(String name) {
        return new ResourceLocation(BlackCloverMod.MODID, "textures/entity/" + name + ".png");
    }

    private static GrimoireBookModel model() {
        if (model == null) {
            model = new GrimoireBookModel(Minecraft.getInstance().getEntityModels().bakeLayer(GrimoireBookModel.LAYER));
        }
        return model;
    }

    public static void renderOpenBook(GrimoireType type, GrimoireState state, float partialTick, float time,
                                      PoseStack pose, MultiBufferSource buffer, int light, float scale) {
        float rawOpen = state.openAt(partialTick);
        float open = rawOpen * rawOpen * (3.0F - 2.0F * rawOpen); // suavizado
        float phase = state.phaseAt(partialTick);
        float flip0 = Mth.clamp(Mth.frac(phase + 0.25F) * 1.6F - 0.3F, 0.0F, 1.0F);
        float flip1 = Mth.clamp(Mth.frac(phase + 0.75F) * 1.6F - 0.3F, 0.0F, 1.0F);
        float pulse = 0.75F + 0.25F * Mth.sin(time * 0.15F);
        int i = type.leaves - 1;

        pose.pushPose();
        pose.scale(scale, scale, scale);

        // Halo suave y circulo magico detras del libro
        if (open > 0.05F) {
            pose.pushPose();
            pose.translate(0.0F, 0.0F, -0.12F);
            drawQuad(pose, buffer.getBuffer(RenderType.eyes(HALO[i])), 0.95F, 0.85F * pulse * open);
            pose.translate(0.0F, 0.0F, -0.02F);
            pose.mulPose(Axis.ZP.rotationDegrees(time * 1.2F));
            drawQuad(pose, buffer.getBuffer(RenderType.eyes(CIRCLE[i])), 0.80F, 0.9F * open);
            pose.popPose();
        }

        // El libro
        pose.pushPose();
        pose.mulPose(BOOK_ROT);
        float inv = 1.0F / GrimoireBookModel.S;
        pose.scale(inv, inv, inv);
        GrimoireBookModel m = model();
        m.animate(time, flip0, flip1, open);
        m.render(pose, buffer.getBuffer(RenderType.entityCutoutNoCull(BOOK[i])), light, OverlayTexture.NO_OVERLAY);
        m.render(pose, buffer.getBuffer(RenderType.eyes(GLOW[i])), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        pose.popPose();

        pose.popPose();
    }

    private static void drawQuad(PoseStack pose, VertexConsumer vc, float half, float alpha) {
        PoseStack.Pose last = pose.last();
        Matrix4f m = last.pose();
        Matrix3f n = last.normal();
        int a = Mth.clamp((int) (alpha * 255.0F), 0, 255);
        vertex(vc, m, n, -half, -half, 0.0F, 1.0F, a);
        vertex(vc, m, n, half, -half, 1.0F, 1.0F, a);
        vertex(vc, m, n, half, half, 1.0F, 0.0F, a);
        vertex(vc, m, n, -half, half, 0.0F, 0.0F, a);
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, Matrix3f n, float x, float y, float u, float v, int alpha) {
        vc.vertex(m, x, y, 0.0F).color(255, 255, 255, alpha).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                .normal(n, 0.0F, 0.0F, 1.0F).endVertex();
    }
}
