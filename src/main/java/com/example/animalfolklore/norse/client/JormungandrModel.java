package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.peril.client.PerilRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/**
 * 요르문간드 (모양: tools/boss3d/jorm.py): 땅을 길게 기어가는 세계뱀. 몸 중심선을 매 프레임 이어진 곡선으로 계산하고 마디마다 점과 점 사이를 잇는다.
 * 목은 S자로 솟아 머리를 들고, 몸통은 머리에서 꼬리로 흘러가는 물결로 굽이친다. 옆줄과 눈이 빛난다.
 * 자세: 0 기어감 · 1 홍수(높이 일으킴) · 2 잠수(용암 속) · 3 우로보로스(몸을 둥글게 말아 꼬리를 묾). 좌표계: Y=24 지면, 앞 -Z.
 */
public class JormungandrModel extends EntityModel<PerilRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("jormungandr"), "main");
    private static final int NECK = 7, BODY = 19, SEGS = NECK + BODY, N = SEGS + 1;
    private static final float SEG = 10.0f, W = 9.0f;

    private final ModelPart head, jaw, tail, fan, tongue, frillR, frillL, crest, whiskR, whiskL;
    private final ModelPart[] segs = new ModelPart[SEGS];

    public JormungandrModel(ModelPart root) {
        super(root);
        for (int i = 0; i < SEGS; i++) this.segs[i] = root.getChild("seg" + i);
        this.head = root.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tail = root.getChild("tail");
        this.fan = this.tail.getChild("fan");
        this.tongue = this.jaw.getChild("tongue");
        this.frillR = this.head.getChild("frill_r");
        this.frillL = this.head.getChild("frill_l");
        this.crest = this.head.getChild("crest");
        this.whiskR = this.head.getChild("whisk_r");
        this.whiskL = this.head.getChild("whisk_l");
    }

    public static LayerDefinition createBodyLayer() {
        return NorseBossGeo.jormungandr();
    }

    /** 마디 굵기 배율: 목 → 몸통 가운데가 불룩 → 꼬리 끝으로 가늘게. */
    private static float girth(int i) {
        if (i <= NECK) return 0.92f + 0.08f * i / NECK;
        float mid = 1.0f + 0.12f * Mth.sin(Mth.PI * Math.min(1.0f, (i - NECK) / 9.0f));
        return mid * (1.0f - 0.68f * (float) Math.pow(Math.max(0.0f, (i - NECK - 5) / (float) (BODY - 5)), 1.15));
    }

    private static float[] bezier(float[] a, float[] b, float[] c, float[] d, float t) {
        float u = 1 - t, A = u * u * u, B = 3 * u * u * t, C = 3 * u * t * t, D = t * t * t;
        return new float[]{A * a[0] + B * b[0] + C * c[0] + D * d[0], A * a[1] + B * b[1] + C * c[1] + D * d[1], A * a[2] + B * b[2] + C * c[2] + D * d[2]};
    }

    /** 몸 중심선의 점들 (0 = 머리 밑, N-1 = 꼬리 끝). */
    private static float[][] points(PerilRenderState s) {
        float[][] p = new float[N][];
        float t = s.ageInTicks, move = Math.min(1.0f, s.walkAnimationSpeed);
        if (s.mode == 3) {   // 우로보로스: 몸 전체가 땅 위에서 거의 한 바퀴 원을 그리고, 머리가 꼬리 끝을 문다
            float arc = (float) (Math.PI * 2 * 0.9);
            float r = SEGS * SEG / arc;
            for (int i = 0; i < N; i++) {
                float a = arc * i / SEGS;
                p[i] = new float[]{r * Mth.sin(a), 24.0f - W * girth(i) / 2, r - r * Mth.cos(a)};
            }
            return p;
        }
        // 목: 땅에 닿은 밑동에서 코브라처럼 S자로 솟아 머리를 앞으로 내민다
        float lift = s.mode == 1 ? 16.0f : 0.0f;
        float look = Mth.clamp(s.yRot, -50.0f, 50.0f) * Mth.DEG_TO_RAD * 0.6f;
        float sway = Mth.sin(t * 0.06f);
        float[] top = {sway * 3.0f, -26.0f - lift, -20.0f - lift * 0.3f};
        float[] c1 = {sway * 1.5f, -31.0f - lift, 2.0f};   // 머리 밑에서는 목이 뒤로 눕는다
        float[] c2 = {0.0f, 20.0f, -26.0f};
        float[] base = {0.0f, 24.0f - W / 2, 6.0f};
        for (int i = 0; i <= NECK; i++) {
            float[] q = bezier(top, c1, c2, base, i / (float) NECK);
            float k = 1.0f - i / (float) NECK;                       // 머리 쪽일수록 바라보는 쪽으로 더 돈다
            float ca = Mth.cos(look * k), sa = Mth.sin(look * k), dz = q[2] - base[2];
            p[i] = new float[]{q[0] * ca + dz * sa, q[1], base[2] + dz * ca - q[0] * sa};
        }
        // 몸통: 밑동에서 뒤로, 머리에서 꼬리로 흘러가는 물결을 따라 마디 길이를 지키며 이어 간다
        float phase = t * (0.07f + move * 0.12f);
        float x = 0.0f, z = base[2];
        for (int j = 1; j <= BODY; j++) {
            float amp = 0.32f + 0.2f * j / BODY;
            float h = amp * (Mth.sin(phase - j * 0.5f) - Mth.sin(phase)) ;
            x += Mth.sin(h) * SEG;
            z += Mth.cos(h) * SEG;
            int i = NECK + j;
            p[i] = new float[]{x, 24.0f - W * girth(i) / 2, z};
        }
        if (s.mode == 2) for (float[] q : p) q[1] += 90.0f;   // 잠수: 용암 속으로
        return p;
    }

    @Override
    public void setupAnim(PerilRenderState s) {
        super.setupAnim(s);
        float[][] p = points(s);
        float look = Mth.clamp(s.yRot, -50.0f, 50.0f) * Mth.DEG_TO_RAD * 0.6f;
        for (int i = SEGS - 1; i >= 0; i--) {
            aim(this.segs[i], p[i], p[i + 1], true);
            if (s.mode != 3 && i < NECK) {   // 곧게 선 목: 방향만으로 돌리면 배가 옆을 본다. 바라보는 쪽을 앞으로 못 박고 그 안에서만 굽힌다
                float yaw = look * (1.0f - (i + 0.5f) / NECK), dx = p[i + 1][0] - p[i][0], dz = p[i + 1][2] - p[i][2];
                this.segs[i].yRot = yaw;
                this.segs[i].xRot = (float) Mth.atan2(-(p[i + 1][1] - p[i][1]), dx * Mth.sin(yaw) + dz * Mth.cos(yaw));
            }
            float g = (girth(i) + girth(i + 1)) / 2;
            this.segs[i].xScale = this.segs[i].yScale = g;
        }
        this.head.x = p[0][0];
        this.head.y = p[0][1] + 3.5f;   // 머리뼈 가운데가 목 중심선에 오게
        this.head.z = p[0][2];
        if (s.mode == 3) {   // 제 꼬리를 문 고리: 목이 뻗은 쪽 그대로
            this.head.yRot = (float) Mth.atan2(p[1][0] - p[0][0], p[1][2] - p[0][2]);
            this.head.xRot = 0.0f;
        } else {             // 목이 어떻게 휘었든 머리는 상대를 바라본다 (목 방향을 따라가면 하늘을 본다)
            this.head.yRot = Mth.clamp(s.yRot, -50.0f, 50.0f) * Mth.DEG_TO_RAD;
            this.head.xRot = Mth.clamp(s.xRot, -30.0f, 60.0f) * Mth.DEG_TO_RAD + (s.mode == 1 ? 0.1f : 0.15f);
        }
        this.jaw.xRot = 0.12f + Mth.sin(s.attackTime * Mth.PI) * 0.8f + (s.hunting ? 0.25f : 0.0f);
        if (s.mode == 1) this.jaw.xRot = 1.0f;
        if (s.mode == 3) this.jaw.xRot = 0.6f;
        float[] last = p[N - 1], prev = p[N - 2];
        aim(this.tail, last, new float[]{2 * last[0] - prev[0], 2 * last[1] - prev[1], 2 * last[2] - prev[2]}, false);
        this.tail.xScale = this.tail.yScale = 0.7f;
        this.tail.zScale = 0.9f;
        // 꼬리 갈퀴·볼 지느러미·볏·수염·혀
        float t = s.ageInTicks, open = s.mode == 1 ? 0.45f : s.hunting ? 0.25f : 0.0f;
        this.fan.yRot += Mth.sin(t * 0.1f) * 0.2f;
        this.frillR.yRot -= open + 0.06f * Mth.sin(t * 0.09f);
        this.frillL.yRot += open + 0.06f * Mth.sin(t * 0.09f);
        this.crest.xRot += open * 0.5f + 0.03f * Mth.sin(t * 0.11f);
        this.whiskR.yRot += 0.12f * Mth.sin(t * 0.08f);
        this.whiskL.yRot -= 0.12f * Mth.sin(t * 0.08f + 0.7f);
        this.tongue.zScale = 0.55f + 0.45f * Math.max(0.0f, Mth.sin(t * 0.18f)) + open;
    }

    private static void aim(ModelPart part, float[] a, float[] b, boolean stretch) {
        float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
        float len = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        part.x = a[0];
        part.y = a[1];
        part.z = a[2];
        part.xRot = (float) Math.asin(Mth.clamp(-dy / Math.max(1.0e-4f, len), -1.0f, 1.0f));
        part.yRot = (float) Mth.atan2(dx, dz);
        part.zRot = 0.0f;
        if (stretch) part.zScale = len / SEG;
    }
}
