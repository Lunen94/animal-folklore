package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.peril.client.PerilRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 요르문간드 모델 (텍스처 128x128): 땅을 길게 기어가는 세계뱀. 이무기처럼 몸 중심선을 매 프레임 이어진 곡선으로 계산하고,
 * 마디마다 그 곡선의 점과 점 사이를 잇는다 (각도·길이를 맞추므로 마디 사이가 벌어지거나 꺾여 보이지 않는다).
 * 목은 코브라처럼 S자로 솟아 머리를 들고, 몸통은 머리에서 꼬리로 흘러가는 물결로 좌우로 굽이치며 꼬리로 갈수록 가늘어진다.
 * 검푸른 비늘, 금빛 배, 마디마다 끝이 붉은 가시, 뒤로 휜 붉은 뿔과 볏, 보석 박힌 관, 꼬리 끝 붉은 갈퀴.
 * 자세: 0 기어감 · 1 홍수(높이 일으킴) · 2 잠수(용암 속) · 3 우로보로스(몸을 둥글게 말아 꼬리를 묾). 좌표계: Y=24 지면, 앞 -Z.
 */
public class JormungandrModel extends EntityModel<PerilRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("jormungandr"), "main");
    private static final int NECK = 5, BODY = 17, SEGS = NECK + BODY, N = SEGS + 1;
    private static final float SEG = 10.0f, W = 8.0f;

    private final ModelPart head, jaw, tail;
    private final ModelPart[] segs = new ModelPart[SEGS];

    public JormungandrModel(ModelPart root) {
        super(root);
        for (int i = 0; i < SEGS; i++) this.segs[i] = root.getChild("seg" + i);
        this.head = root.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tail = root.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        for (int i = 0; i < SEGS; i++) {
            PartDefinition sg = root.addOrReplaceChild("seg" + i, CubeListBuilder.create().texOffs(0, 96).addBox(-W / 2, -W / 2, 0.0f, W, W, SEG), PartPose.ZERO);
            for (int k = 0; k < 2; k++) {
                sg.addOrReplaceChild("spike" + k, CubeListBuilder.create().texOffs(36, 56).addBox(-1.0f, -6.0f, -1.0f, 2.0f, 6.0f, 2.0f),
                        PartPose.offsetAndRotation(0.0f, -W / 2, (k + 0.5f) * SEG / 2, 0.35f, 0.0f, 0.0f));
            }
        }
        PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(24, 72).addBox(-2.0f, -2.0f, 0.0f, 4.0f, 4.0f, 8.0f), PartPose.ZERO);
        tail.addOrReplaceChild("fin", CubeListBuilder.create().texOffs(0, 72).addBox(-0.5f, -6.0f, 0.0f, 1.0f, 10.0f, 10.0f), PartPose.offset(0.0f, 0.0f, 7.0f));
        // 머리: 길쭉한 머리뼈, 주둥이, 벌어지는 아래턱과 독니, 뒤로 휜 뿔 둘, 볏, 이마의 관과 보석
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 32).addBox(-5.0f, -8.0f, -8.0f, 10.0f, 8.0f, 12.0f)
                        .texOffs(44, 32).addBox(-3.0f, -6.0f, -16.0f, 6.0f, 4.0f, 8.0f),
                PartPose.ZERO);
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(72, 32).addBox(-3.0f, 0.0f, -8.0f, 6.0f, 2.0f, 8.0f), PartPose.offset(0.0f, -2.0f, -8.0f));
        for (int s = -1; s <= 1; s += 2) {
            head.addOrReplaceChild("fang" + (s < 0 ? "r" : "l"), CubeListBuilder.create().texOffs(100, 32).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 4.0f, 1.0f),
                    PartPose.offset(s * 2.0f, -2.0f, -14.5f));
            jaw.addOrReplaceChild("lfang" + (s < 0 ? "r" : "l"), CubeListBuilder.create().texOffs(100, 32).addBox(-0.5f, -3.0f, -0.5f, 1.0f, 3.0f, 1.0f),
                    PartPose.offset(s * 2.0f, 0.0f, -6.5f));
            PartDefinition horn = head.addOrReplaceChild("horn" + (s < 0 ? "r" : "l"), CubeListBuilder.create().texOffs(0, 56).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 8.0f),
                    PartPose.offsetAndRotation(s * 4.0f, -7.0f, -2.0f, 0.5f, s * 0.35f, 0.0f));
            horn.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(20, 56).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 6.0f), PartPose.offsetAndRotation(0.0f, 0.0f, 7.5f, -0.6f, 0.0f, 0.0f));
            head.addOrReplaceChild("cheek" + (s < 0 ? "r" : "l"), CubeListBuilder.create().texOffs(36, 56).addBox(-1.0f, -6.0f, -1.0f, 2.0f, 6.0f, 2.0f),
                    PartPose.offsetAndRotation(s * 5.0f, -2.0f, 1.0f, 1.0f, 0.0f, s * 0.6f));
        }
        head.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(48, 72).addBox(-0.5f, -4.0f, 0.0f, 1.0f, 4.0f, 6.0f), PartPose.offsetAndRotation(0.0f, -8.0f, -2.0f, 0.5f, 0.0f, 0.0f));
        head.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(44, 56).addBox(-5.0f, -2.0f, 0.0f, 10.0f, 3.0f, 1.0f)
                .texOffs(66, 56).addBox(-1.0f, -3.0f, -0.5f, 2.0f, 3.0f, 1.0f), PartPose.offset(0.0f, -7.0f, -8.5f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** 마디 굵기 배율: 목 1.0 → 몸통 앞 1.0 → 꼬리 끝 0.35. */
    private static float girth(int i) {
        if (i <= NECK) return 0.9f + 0.1f * i / NECK;
        return 1.0f - 0.65f * (i - NECK) / (float) BODY;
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
        float[] top = {sway * 3.0f, -18.0f - lift, -18.0f - lift * 0.3f};
        float[] c1 = {sway * 1.5f, -20.0f - lift, -3.0f};   // 머리 밑에서는 목이 뒤로 눕는다
        float[] c2 = {0.0f, 18.0f, -16.0f};
        float[] base = {0.0f, 24.0f - W / 2, 2.0f};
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
            float amp = 0.32f + 0.18f * j / BODY;
            float h = amp * (Mth.sin(phase - j * 0.55f) - Mth.sin(phase)) ;
            x += Mth.sin(h) * SEG;
            z += Mth.cos(h) * SEG;
            int i = NECK + j;
            p[i] = new float[]{x, 24.0f - W * girth(i) / 2, z};
        }
        if (s.mode == 2) for (float[] q : p) q[1] += 70.0f;   // 잠수: 용암 속으로
        return p;
    }

    @Override
    public void setupAnim(PerilRenderState s) {
        super.setupAnim(s);
        float[][] p = points(s);
        for (int i = 0; i < SEGS; i++) {
            aim(this.segs[i], p[i], p[i + 1], true);
            float g = (girth(i) + girth(i + 1)) / 2;
            this.segs[i].xScale = this.segs[i].yScale = g;
        }
        this.head.x = p[0][0];
        this.head.y = p[0][1] + 4.0f;   // 머리뼈 가운데가 목 중심선에 오게 (머리 상자는 밑동에서 위로 8)
        this.head.z = p[0][2];
        if (s.mode == 3) {   // 제 꼬리를 문 고리: 목이 뻗은 쪽 그대로
            this.head.yRot = (float) Mth.atan2(p[1][0] - p[0][0], p[1][2] - p[0][2]);
            this.head.xRot = 0.0f;
        } else {             // 목이 어떻게 휘었든 머리는 상대를 바라본다 (목 방향을 따라가면 하늘을 본다)
            this.head.yRot = Mth.clamp(s.yRot, -50.0f, 50.0f) * Mth.DEG_TO_RAD;
            this.head.xRot = Mth.clamp(s.xRot, -30.0f, 60.0f) * Mth.DEG_TO_RAD + (s.mode == 1 ? 0.1f : 0.15f);
        }
        this.jaw.xRot = 0.15f + Mth.sin(s.attackTime * Mth.PI) * 0.8f + (s.hunting ? 0.25f : 0.0f);
        if (s.mode == 1) this.jaw.xRot = 1.0f;
        if (s.mode == 3) this.jaw.xRot = 0.6f;
        float[] last = p[N - 1], prev = p[N - 2];
        aim(this.tail, last, new float[]{2 * last[0] - prev[0], 2 * last[1] - prev[1], 2 * last[2] - prev[2]}, false);
        this.tail.xScale = this.tail.yScale = this.tail.zScale = 0.8f;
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
