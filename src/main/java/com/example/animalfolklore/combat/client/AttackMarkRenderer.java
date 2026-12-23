package com.example.animalfolklore.combat.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.combat.AttackMark;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 공격 예고 판: 땅의 높낮이를 따라 깔리고, 안쪽부터 차오르며, 가장자리는 밝은 테두리. 어두운 곳에서도 스스로 빛난다. */
public class AttackMarkRenderer extends EntityRenderer<AttackMark, AttackMarkRenderer.State> {
    private static final Identifier WHITE = AnimalFolklore.id("textures/entity/attack_mark.png");
    private static final float LIFT = 0.07f;

    public static class State extends EntityRenderState {
        int shape, color, nu, ns;
        float a, b, progress, yaw, time;
        float[] h = new float[0];
    }

    public AttackMarkRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public boolean shouldRender(AttackMark e, Frustum frustum, double x, double y, double z) {
        return true;   // 몹보다 훨씬 큰 판이라 크기로 가리지 않는다
    }

    @Override
    public void extractRenderState(AttackMark e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        s.shape = e.shape();
        s.color = e.color();
        s.a = e.a();
        s.b = e.b();
        s.time = e.time();
        s.progress = Mth.clamp((e.tickCount + partial) / s.time, 0.0f, 1.0f);
        s.yaw = e.getYRot();
        float span = s.shape == AttackMark.LINE ? s.b : s.shape == AttackMark.CONE ? s.a * s.b * 2.0f * Mth.DEG_TO_RAD : s.a * Mth.TWO_PI;
        s.nu = Mth.clamp(Mth.ceil(s.a), 3, 40);
        s.ns = Mth.clamp(Mth.ceil(span * 0.8f), s.shape == AttackMark.LINE ? 2 : 8, 72);
        boolean moved = Math.abs(e.heightsX - e.getX()) + Math.abs(e.heightsZ - e.getZ()) > 0.4 || Math.abs(Mth.wrapDegrees(e.heightsYaw - s.yaw)) > 4.0f;
        if (e.heights == null || e.heights.length != (s.nu + 1) * (s.ns + 1) || moved && e.tickCount % 2 == 0) {
            float[] h = new float[(s.nu + 1) * (s.ns + 1)];
            float[] p = new float[2];
            for (int u = 0; u <= s.nu; u++) {
                for (int k = 0; k <= s.ns; k++) {
                    at(s, u / (float) s.nu, k / (float) s.ns, p);
                    h[u * (s.ns + 1) + k] = ground(e.level(), e.getX() + p[0], e.getY(), e.getZ() + p[1]);
                }
            }
            e.heights = h;
            e.heightsX = e.getX();
            e.heightsZ = e.getZ();
            e.heightsYaw = s.yaw;
        }
        s.h = e.heights;
    }

    /** 판 위의 점: u = 안→밖(또는 앞으로), v = 돌아가는 방향(또는 옆). */
    private static void at(State s, float u, float v, float[] out) {
        float yaw = s.yaw * Mth.DEG_TO_RAD, fx = -Mth.sin(yaw), fz = Mth.cos(yaw);
        if (s.shape == AttackMark.LINE) {
            float f = u * s.a, side = (v - 0.5f) * s.b;
            out[0] = fx * f - fz * side;
            out[1] = fz * f + fx * side;
            return;
        }
        float inner = s.shape == AttackMark.RING || s.shape == AttackMark.WAVE ? s.b : 0.0f;
        float r = Mth.lerp(u, inner, s.a);
        float ang = s.shape == AttackMark.CONE ? (v - 0.5f) * 2.0f * s.b * Mth.DEG_TO_RAD : v * Mth.TWO_PI;
        float c = Mth.cos(ang), n = Mth.sin(ang);
        out[0] = (fx * c - fz * n) * r;
        out[1] = (fz * c + fx * n) * r;
    }

    /** 그 자리 땅 높이 (표시 기준 높이와의 차이). 위 4칸 ~ 아래 14칸에서 찾고 (물 밖에서 내려오면 물낯), 없으면 기준 높이. */
    private static float ground(Level level, double x, double y, double z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int top = Mth.floor(y + 0.01) + 4;
        boolean open = false, air = false;
        for (int i = 0; i <= 18; i++) {
            p.set(Mth.floor(x), top - i, Mth.floor(z));
            var state = level.getBlockState(p);
            VoxelShape shape = state.getCollisionShape(level, p);
            boolean solid = !shape.isEmpty();
            boolean fluid = !solid && !state.getFluidState().isEmpty();
            if (fluid && air) return (float) (p.getY() + 0.9 - y);
            if (!solid && !fluid) air = true;
            if (solid && open) return (float) (p.getY() + shape.max(net.minecraft.core.Direction.Axis.Y) - y);
            if (!solid) open = true;
        }
        return 0.0f;
    }

    private static float height(State s, float u, float v) {
        float gu = Mth.clamp(u, 0.0f, 1.0f) * s.nu, gv = Mth.clamp(v, 0.0f, 1.0f) * s.ns;
        int u0 = Math.min((int) gu, s.nu - 1), v0 = Math.min((int) gv, s.ns - 1);
        float fu = gu - u0, fv = gv - v0;
        int w = s.ns + 1;
        return Mth.lerp(fu, Mth.lerp(fv, s.h[u0 * w + v0], s.h[u0 * w + v0 + 1]), Mth.lerp(fv, s.h[(u0 + 1) * w + v0], s.h[(u0 + 1) * w + v0 + 1]));
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (s.h.length != (s.nu + 1) * (s.ns + 1)) return;
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(WHITE), (last, out) -> draw(s, last, out));
        super.submit(s, pose, collector, camera);
    }

    private static void draw(State s, PoseStack.Pose pose, VertexConsumer out) {
        float t = s.progress;
        if (s.shape == AttackMark.WAVE) {   // 퍼지는 고리
            float w = Math.max(0.6f, (s.a - s.b) * 0.16f) / Math.max(0.1f, s.a - s.b);
            float fade = 1.0f - t * t;
            band(s, pose, out, Math.max(0.0f, t - w * 2.0f), t, 0.0f, 1.0f, 0.10f * fade, 0.55f * fade, LIFT);
            band(s, pose, out, Math.max(0.0f, t - w * 0.35f), t, 0.0f, 1.0f, 0.95f * fade, 0.95f * fade, LIFT + 0.03f);
            return;
        }
        if (s.shape == AttackMark.POOL) {   // 머무는 자리: 그대로 은은하게
            float f = Math.min(1.0f, Math.min(t * s.time / 8.0f, (1.0f - t) * s.time / 10.0f)), w = 0.24f / Math.max(0.5f, s.a);
            band(s, pose, out, 0.0f, 1.0f, 0.0f, 1.0f, 0.22f * f, 0.40f * f, LIFT + 0.05f);
            band(s, pose, out, 1.0f - w, 1.0f, 0.0f, 1.0f, 0.95f * f, 0.95f * f, LIFT + 0.07f);
            return;
        }
        float in = Math.min(1.0f, t * 6.0f);
        boolean last = t > 0.78f;
        float pulse = last ? 0.5f + 0.5f * Mth.sin(t * s.time * 1.6f) : 0.0f;
        // 바탕 + 차오르는 안쪽
        band(s, pose, out, 0.0f, 1.0f, 0.0f, 1.0f, 0.20f * in, 0.26f * in, LIFT);
        band(s, pose, out, 0.0f, t, 0.0f, 1.0f, (0.18f + 0.25f * pulse) * in, (0.38f + 0.25f * pulse) * in, LIFT + 0.02f);
        // 테두리
        float eu = 0.28f / Math.max(0.5f, s.a - (s.shape == AttackMark.RING ? s.b : 0.0f));
        band(s, pose, out, 1.0f - eu, 1.0f, 0.0f, 1.0f, 0.95f * in, 0.95f * in, LIFT + 0.04f);
        if (s.shape == AttackMark.RING) band(s, pose, out, 0.0f, eu, 0.0f, 1.0f, 0.95f * in, 0.95f * in, LIFT + 0.04f);
        if (s.shape == AttackMark.LINE || s.shape == AttackMark.CONE) {
            float ev = s.shape == AttackMark.LINE ? 0.25f / Math.max(0.5f, s.b) : 0.22f / Math.max(0.5f, s.a * s.b * Mth.DEG_TO_RAD * 2.0f);
            band(s, pose, out, 0.0f, 1.0f, 0.0f, ev, 0.95f * in, 0.95f * in, LIFT + 0.04f);
            band(s, pose, out, 0.0f, 1.0f, 1.0f - ev, 1.0f, 0.95f * in, 0.95f * in, LIFT + 0.04f);
        }
        // 차오르는 앞쪽 선
        band(s, pose, out, Math.max(0.0f, t - eu * 0.8f), t, 0.0f, 1.0f, 0.75f * in, 0.75f * in, LIFT + 0.03f);
    }

    /** u0~u1, v0~v1 을 땅 높이에 맞춰 잘게 나눠 그린다. a0 = 안쪽 끝, a1 = 바깥 끝 투명도. */
    private static void band(State s, PoseStack.Pose pose, VertexConsumer out, float u0, float u1, float v0, float v1, float a0, float a1, float lift) {
        if (u1 - u0 < 1.0e-4f || v1 - v0 < 1.0e-4f || a0 <= 0.0f && a1 <= 0.0f) return;
        int nu = Math.max(1, Mth.ceil((u1 - u0) * s.nu)), nv = Math.max(1, Mth.ceil((v1 - v0) * s.ns));
        for (int i = 0; i < nu; i++) {
            float ua = Mth.lerp(i / (float) nu, u0, u1), ub = Mth.lerp((i + 1) / (float) nu, u0, u1);
            float aa = Mth.lerp(i / (float) nu, a0, a1), ab = Mth.lerp((i + 1) / (float) nu, a0, a1);
            for (int k = 0; k < nv; k++) {
                float va = Mth.lerp(k / (float) nv, v0, v1), vb = Mth.lerp((k + 1) / (float) nv, v0, v1);
                vertex(s, pose, out, ua, va, aa, lift);   // 위에서 보이는 쪽으로 감는다
                vertex(s, pose, out, ua, vb, aa, lift);
                vertex(s, pose, out, ub, vb, ab, lift);
                vertex(s, pose, out, ub, va, ab, lift);
            }
        }
    }

    private static final float[] P = new float[2];

    private static void vertex(State s, PoseStack.Pose pose, VertexConsumer out, float u, float v, float alpha, float lift) {
        at(s, u, v, P);
        int a = Mth.clamp((int) (alpha * 255.0f), 0, 255);
        out.addVertex(pose, P[0], height(s, u, v) + lift, P[1]).setColor(a << 24 | s.color & 0xFFFFFF).setUv(0.5f, 0.5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(pose, 0.0f, 1.0f, 0.0f);
    }
}
