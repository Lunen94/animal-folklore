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
 * 요르문간드 모델 (텍스처 128x128): 두 겹으로 똬리를 튼 세계뱀이 목을 높이 쳐들었다. 검푸른 비늘, 금빛 배, 마디마다 끝이 붉은 가시,
 * 뒤로 휜 붉은 뿔과 볏, 보석 박힌 관, 꼬리 끝의 붉은 갈퀴. 자세: 0 똬리 · 1 홍수(높이 일으킴) · 2 잠수(용암 속) · 3 우로보로스(꼬리를 묾).
 * 좌표계: Y=24 지면, 앞 -Z.
 */
public class JormungandrModel extends EntityModel<PerilRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("jormungandr"), "main");
    private static final int N1 = 14, N2 = 10, NECK = 4;
    private static final float R1 = 22.0f, R2 = 15.0f;

    private final ModelPart all, head, jaw;
    private final ModelPart[] neck = new ModelPart[NECK];
    private final ModelPart[] ring1 = new ModelPart[N1], ring2 = new ModelPart[N2];

    public JormungandrModel(ModelPart root) {
        super(root);
        this.all = root.getChild("all");
        for (int i = 0; i < N1; i++) this.ring1[i] = this.all.getChild("r1_" + i);
        for (int i = 0; i < N2; i++) this.ring2[i] = this.all.getChild("r2_" + i);
        ModelPart p = this.all;
        for (int i = 0; i < NECK; i++) {
            p = p.getChild("neck" + i);
            this.neck[i] = p;
        }
        this.head = p.getChild("head");
        this.jaw = this.head.getChild("jaw");
    }

    private static void spikes(PartDefinition seg, int n, float len, float half) {
        for (int k = 0; k < n; k++) {
            float z = -len / 2 + (k + 0.5f) * len / n;
            seg.addOrReplaceChild("spike" + k, CubeListBuilder.create().texOffs(36, 56).addBox(-1.0f, -6.0f, -1.0f, 2.0f, 6.0f, 2.0f),
                    PartPose.offsetAndRotation(0.0f, -half, z, -0.25f, 0.0f, 0.0f));
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.ZERO);
        // 아래 똬리 (지름 약 50px) : 마디마다 원의 접선 방향으로 놓는다
        for (int i = 0; i < N1; i++) {
            float a = (float) (i * Math.PI * 2 / N1);
            PartDefinition seg = all.addOrReplaceChild("r1_" + i, CubeListBuilder.create().texOffs(0, 0).addBox(-3.5f, -3.5f, -5.5f, 7.0f, 7.0f, 11.0f),
                    PartPose.offsetAndRotation(R1 * Mth.cos(a), 20.5f, R1 * Mth.sin(a), 0.0f, -a, 0.0f));
            spikes(seg, 2, 11.0f, 3.5f);
        }
        // 꼬리: 아래 똬리 끝에서 바깥으로 빠져나와 붉은 갈퀴
        PartDefinition tail = all.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(24, 72).addBox(-2.0f, -2.0f, 0.0f, 4.0f, 4.0f, 8.0f),
                PartPose.offsetAndRotation(R1 + 1.0f, 21.5f, 4.0f, 0.0f, 0.6f, 0.0f));
        tail.addOrReplaceChild("fin", CubeListBuilder.create().texOffs(0, 72).addBox(-0.5f, -6.0f, 0.0f, 1.0f, 10.0f, 10.0f), PartPose.offset(0.0f, 0.0f, 7.0f));
        // 위 똬리
        for (int i = 0; i < N2; i++) {
            float a = (float) (i * Math.PI * 2 / N2 + 0.3);
            PartDefinition seg = all.addOrReplaceChild("r2_" + i, CubeListBuilder.create().texOffs(0, 0).addBox(-3.0f, -3.0f, -5.0f, 6.0f, 6.0f, 10.0f),
                    PartPose.offsetAndRotation(R2 * Mth.cos(a), 14.0f, R2 * Mth.sin(a), 0.0f, -a, 0.0f));
            spikes(seg, 2, 10.0f, 3.0f);
        }
        // 목: 위 똬리 앞쪽에서 솟아 머리를 앞으로 내민다 (각 마디는 위(-Y)로 뻗는다)
        PartDefinition p = all;
        float[][] pose = {{0, 13, -12, -0.35f}, {0, -10, 0, 0.15f}, {0, -10, 0, 0.3f}, {0, -10, 0, 0.35f}};
        for (int i = 0; i < NECK; i++) {
            float w = 5.5f - i * 0.4f;
            PartDefinition n = p.addOrReplaceChild("neck" + i, CubeListBuilder.create().texOffs(40, 0).addBox(-w / 2, -10.0f, -w / 2, w, 10.0f, w),
                    PartPose.offsetAndRotation(pose[i][0], pose[i][1], pose[i][2], pose[i][3], 0.0f, 0.0f));
            n.addOrReplaceChild("nspike", CubeListBuilder.create().texOffs(36, 56).addBox(-1.0f, -6.0f, -1.0f, 2.0f, 6.0f, 2.0f),
                    PartPose.offsetAndRotation(0.0f, -5.0f, w / 2, 1.2f, 0.0f, 0.0f));
            p = n;
        }
        // 머리: 길쭉한 머리뼈, 주둥이, 벌어지는 아래턱과 독니, 뒤로 휜 뿔 둘, 볏, 이마의 관과 보석
        PartDefinition head = p.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 32).addBox(-5.0f, -8.0f, -8.0f, 10.0f, 8.0f, 12.0f)
                        .texOffs(44, 32).addBox(-3.0f, -6.0f, -16.0f, 6.0f, 4.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, -9.0f, 0.0f, -0.45f, 0.0f, 0.0f));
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

    @Override
    public void setupAnim(PerilRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        // 똬리가 숨쉬듯 꿈틀
        for (int i = 0; i < N1; i++) this.ring1[i].y += Mth.sin(t * 0.08f + i * 0.7f) * 0.4f;
        for (int i = 0; i < N2; i++) this.ring2[i].y += Mth.sin(t * 0.08f + i * 0.9f + 1.0f) * 0.4f;
        // 목이 흔들리고 머리가 바라보는 쪽으로
        float sway = Mth.sin(t * 0.06f);
        for (int i = 0; i < NECK; i++) this.neck[i].zRot = sway * 0.05f * (i + 1);
        this.neck[0].yRot = Mth.clamp(s.yRot, -50.0f, 50.0f) * Mth.DEG_TO_RAD * 0.5f;
        this.head.yRot = Mth.clamp(s.yRot, -50.0f, 50.0f) * Mth.DEG_TO_RAD * 0.5f;
        this.head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.5f;
        this.jaw.xRot = 0.15f + Mth.sin(s.attackTime * Mth.PI) * 0.8f + (s.hunting ? 0.25f : 0.0f);
        switch (s.mode) {
            case 1 -> {   // 홍수: 몸을 높이 일으키고 입을 크게 벌린다
                this.neck[0].xRot -= 0.35f;
                this.neck[1].xRot -= 0.25f;
                this.head.xRot -= 0.4f;
                this.jaw.xRot = 1.0f;
            }
            case 2 -> this.all.y += 70.0f;   // 잠수: 용암 속으로
            case 3 -> {   // 우로보로스: 고개를 숙여 똬리 끝(꼬리)을 문다
                this.neck[0].xRot = 0.9f;
                this.neck[1].xRot = 0.9f;
                this.neck[2].xRot = 0.6f;
                this.neck[3].xRot = 0.4f;
                this.head.xRot = 0.6f;
                this.jaw.xRot = 0.6f;
            }
            default -> {}
        }
    }
}
