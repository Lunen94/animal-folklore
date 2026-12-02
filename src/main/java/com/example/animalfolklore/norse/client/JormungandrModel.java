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
 * 요르문간드 모델 (텍스처 128x128): 땅을 길게 기어가는 세계뱀. 목을 높이 쳐든 머리 뒤로 굵은 몸통이 마디마디 이어져 S자로 굽이치며
 * 꼬리로 갈수록 가늘어지고, 꼬리 끝에 붉은 갈퀴. 검푸른 비늘, 금빛 배, 마디마다 끝이 붉은 가시, 뒤로 휜 붉은 뿔과 볏, 보석 박힌 관.
 * 자세: 0 기어감 · 1 홍수(높이 일으킴) · 2 잠수(용암 속) · 3 우로보로스(몸을 둥글게 말아 꼬리를 묾). 좌표계: Y=24 지면, 앞 -Z.
 */
public class JormungandrModel extends EntityModel<PerilRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("jormungandr"), "main");
    private static final int SEG = 14, NECK = 4;
    private static final float SEG_LEN = 10.0f;

    private final ModelPart all, head, jaw;
    private final ModelPart[] neck = new ModelPart[NECK];
    private final ModelPart[] seg = new ModelPart[SEG];

    public JormungandrModel(ModelPart root) {
        super(root);
        this.all = root.getChild("all");
        ModelPart q = this.all;
        for (int i = 0; i < SEG; i++) {
            q = q.getChild("seg" + i);
            this.seg[i] = q;
        }
        ModelPart p = this.seg[0];
        for (int i = 0; i < NECK; i++) {
            p = p.getChild("neck" + i);
            this.neck[i] = p;
        }
        this.head = p.getChild("head");
        this.jaw = this.head.getChild("jaw");
    }

    private static void spikes(PartDefinition seg, int n, float len, float half) {
        for (int k = 0; k < n; k++) {
            float z = (k + 0.5f) * len / n;
            seg.addOrReplaceChild("spike" + k, CubeListBuilder.create().texOffs(36, 56).addBox(-1.0f, -6.0f, -1.0f, 2.0f, 6.0f, 2.0f),
                    PartPose.offsetAndRotation(0.0f, -half, z, -0.35f, 0.0f, 0.0f));
        }
    }

    /** 마디 굵기: 앞 다섯은 8, 가운데 다섯은 6, 꼬리 쪽 넷은 4 (텍스처 자리가 셋). */
    private static int width(int i) { return i < 5 ? 8 : i < 10 ? 6 : 4; }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.ZERO);
        // 몸통: 머리 밑에서 시작해 뒤(+Z)로 마디마다 이어진다. 각 마디는 앞 마디의 끝에 붙어 바닥에 깔린다.
        PartDefinition prev = all;
        for (int i = 0; i < SEG; i++) {
            int w = width(i);
            int u = w == 8 ? 0 : w == 6 ? 40 : 76;
            float y = i == 0 ? 24.0f - w / 2.0f : (width(i - 1) - w) / 2.0f;       // 바닥에 닿게: 굵기가 줄면 그만큼 내려 앉힌다
            PartDefinition sg = prev.addOrReplaceChild("seg" + i, CubeListBuilder.create().texOffs(u, 96).addBox(-w / 2.0f, -w / 2.0f, 0.0f, w, w, SEG_LEN),
                    PartPose.offset(0.0f, y, i == 0 ? -6.0f : SEG_LEN - 0.6f));
            spikes(sg, 2, SEG_LEN, w / 2.0f);
            prev = sg;
        }
        // 꼬리 끝: 가는 마디 + 붉은 갈퀴
        PartDefinition tail = prev.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(24, 72).addBox(-2.0f, -2.0f, 0.0f, 4.0f, 4.0f, 8.0f),
                PartPose.offset(0.0f, 0.0f, SEG_LEN - 0.6f));
        tail.addOrReplaceChild("fin", CubeListBuilder.create().texOffs(0, 72).addBox(-0.5f, -6.0f, 0.0f, 1.0f, 10.0f, 10.0f), PartPose.offset(0.0f, 0.0f, 7.0f));
        // 목: 첫 마디 앞에서 솟아 머리를 앞으로 내민다 (각 마디는 위(-Y)로 뻗는다)
        PartDefinition p = all.getChild("seg0");
        float[][] pose = {{0, 1, 2, -0.55f}, {0, -10, 0, 0.2f}, {0, -10, 0, 0.3f}, {0, -10, 0, 0.35f}};
        for (int i = 0; i < NECK; i++) {
            float w = 6.0f - i * 0.4f;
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
        // 몸통: 머리에서 꼬리로 흘러가는 물결로 S자로 굽이친다 (마디마다 앞 마디 기준으로 꺾이므로 각도가 쌓인다)
        float move = Math.min(1.0f, s.walkAnimationSpeed);
        for (int i = 0; i < SEG; i++) {
            this.seg[i].yRot = (i == 0 ? 0.0f : 0.28f + move * 0.08f) * Mth.sin(t * (0.07f + move * 0.12f) - i * 0.75f);
            this.seg[i].xRot = 0.0f;
        }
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
            case 3 -> {   // 우로보로스: 몸을 한 바퀴 둥글게 말고, 고개를 숙여 꼬리 끝을 문다
                for (int i = 1; i < SEG; i++) this.seg[i].yRot = (float) (Math.PI * 2 / SEG) * 0.98f;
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
