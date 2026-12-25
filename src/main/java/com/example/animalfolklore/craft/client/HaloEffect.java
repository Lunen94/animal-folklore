package com.example.animalfolklore.craft.client;

import com.example.animalfolklore.AnimalFolklore;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * 천상천하 유아독존의 광배 (사용자 요청 2026-12-26: 판을 댄 것 같으니 이펙트처럼).
 * 단단한 원반 대신 늘 카메라를 향하는 반투명한 빛을 겹친다: 숨 쉬는 후광, 서로 반대로 도는 빛살 두 겹, 도는 고리, 몸을 맴도는 금·은 빛가루.
 * 그림은 256×256 에 128칸 넷 (tools/craft_gen.py halo_texture).
 */
final class HaloEffect {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/worn/cheonsang_halo.png");
    private static final int GLOW = 0, RAYS = 1, RING = 2, SPARK = 3;
    private static final int WHITE = 0xFFFFFF, GOLD = 0xFFCE60, SILVER = 0xE2ECFF;
    private static final int SPARKS = 10, TRAIL = 4;
    private static final float PX = 1.0f / 16.0f;

    private HaloEffect() {}

    static void submit(PoseStack pose, SubmitNodeCollector collector, ModelPart headPart, float t) {
        // 가방 화면의 인형은 카메라와 상관없이 정면으로 그린다
        boolean gui = RenderSystem.outputColorTextureOverride != null;
        Quaternionf facing = gui ? new Quaternionf() : new Quaternionf(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
        Matrix4f body = new Matrix4f(pose.last().pose());
        float scale = body.getScale(new Vector3f()).y * PX;
        pose.pushPose();
        headPart.translateAndRotate(pose);
        Vector3f head = pose.last().pose().transformPosition(new Vector3f(0.0f, -4.0f * PX, 5.5f * PX));   // 머리 한가운데의 뒤쪽
        pose.popPose();
        // 정점은 이미 다 옮긴 자리로 넘긴다
        collector.order(1).submitCustomGeometry(new PoseStack(), RenderTypes.eyes(TEXTURE), (last, out) -> {
            Brush b = new Brush(out, facing, scale, gui);
            float swell = 1.0f + 0.04f * Mth.sin(t * 0.06f);
            b.quad(head, GLOW, 17.0f * swell, 0.0f, 0.9f, WHITE);
            b.quad(head, RAYS, 17.0f * (1.0f + 0.05f * Mth.sin(t * 0.09f)), t * 0.45f, 0.8f, WHITE);
            b.quad(head, RAYS, 13.5f * (1.0f + 0.05f * Mth.sin(t * 0.09f + 2.0f)), 7.5f - t * 0.3f, 0.45f, WHITE);
            b.quad(head, RING, 16.0f, -t * 0.7f, 0.88f + 0.1f * Mth.sin(t * 0.12f), WHITE);
            for (int i = 0; i < SPARKS; i++) {
                for (int j = 0; j < TRAIL; j++) {                       // 앞 하나와 뒤따르는 꼬리
                    float at = t - j * 1.6f;
                    float a = at * (i % 2 == 0 ? -0.07f : 0.07f) + i * 2.4f;
                    float r = 10.0f + 2.5f * Mth.sin(at * 0.05f + i);
                    float y = 6.0f + 13.0f * Mth.sin(at * 0.031f + i * 1.9f);
                    float twinkle = 0.65f + 0.35f * Mth.sin(at * 0.35f + i * 2.0f);
                    Vector3f p = body.transformPosition(new Vector3f(Mth.cos(a) * r * PX, y * PX, Mth.sin(a) * r * PX));
                    b.quad(p, SPARK, (i % 3 == 0 ? 2.4f : 1.7f) * (1.0f - 0.2f * j), 0.0f, twinkle * (1.0f - 0.25f * j) * (j == 0 ? 1.0f : 0.45f), i % 2 == 0 ? SILVER : GOLD);
                }
            }
        });
    }

    private record Brush(VertexConsumer out, Quaternionf facing, float scale, boolean bothSides) {
        /** 가운데 c, 반지름 half(모델 픽셀), 돌린 각도(도), 투명도, 색. */
        void quad(Vector3f c, int cell, float half, float degrees, float alpha, int rgb) {
            float s = half * this.scale, a = degrees * Mth.DEG_TO_RAD, cos = Mth.cos(a) * s, sin = Mth.sin(a) * s;
            float u = (cell % 2) * 0.5f, v = (cell / 2) * 0.5f;
            int color = (int) (Mth.clamp(alpha, 0.0f, 1.0f) * 255.0f) << 24 | rgb;
            Vector3f n = this.facing.transform(new Vector3f(0.0f, 0.0f, 1.0f));
            Vector3f[] p = {at(c, -cos + sin, -sin - cos), at(c, cos + sin, sin - cos), at(c, cos - sin, sin + cos), at(c, -cos - sin, -sin + cos)};
            float[] us = {u, u + 0.5f, u + 0.5f, u}, vs = {v + 0.5f, v + 0.5f, v, v};
            for (int i = 0; i < 4; i++) vertex(p[i], us[i], vs[i], color, n);
            if (this.bothSides) for (int i = 3; i >= 0; i--) vertex(p[i], us[i], vs[i], color, n);
        }

        private Vector3f at(Vector3f c, float x, float y) {
            return this.facing.transform(new Vector3f(x, y, 0.0f)).add(c);
        }

        private void vertex(Vector3f p, float u, float v, int color, Vector3f n) {
            this.out.addVertex(p.x, p.y, p.z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(n.x, n.y, n.z);
        }
    }
}
