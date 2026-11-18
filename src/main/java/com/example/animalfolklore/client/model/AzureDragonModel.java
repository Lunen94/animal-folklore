package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.AzureDragonRenderState;
import com.example.animalfolklore.entity.AzureDragonBody;
import com.example.animalfolklore.entity.AzureDragonEntity;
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
 * 청룡 모델 (텍스처 128x64) — 푸른 비늘, 흰 배 비늘, 등지느러미, 뿔과 수염, 갈기, 네 다리, 오른 앞발의 여의주, 꼬리 끝 술.
 * 몸 마디는 {@link AzureDragonBody#points}의 점을 이어 매 프레임 각도와 길이를 맞춘다 (서버 히트박스와 같은 모양).
 */
public class AzureDragonModel extends EntityModel<AzureDragonRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("azure_dragon"), "main");
    private static final int SEGS = AzureDragonBody.N - 1;

    private final ModelPart[] segs = new ModelPart[SEGS];
    private final ModelPart head, jaw, tuft;
    private final ModelPart[] whiskers = new ModelPart[2];
    private final ModelPart[] legs = new ModelPart[4];   // 오른앞, 왼앞, 오른뒤, 왼뒤

    public AzureDragonModel(ModelPart root) {
        super(root);
        for (int i = 0; i < SEGS; i++) {
            this.segs[i] = root.getChild("seg_" + i);
        }
        this.head = root.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.whiskers[0] = this.head.getChild("whisker_0");
        this.whiskers[1] = this.head.getChild("whisker_1");
        this.tuft = root.getChild("tuft");
        this.legs[0] = this.segs[1].getChild("leg_0");
        this.legs[1] = this.segs[1].getChild("leg_1");
        this.legs[2] = this.segs[5].getChild("leg_2");
        this.legs[3] = this.segs[5].getChild("leg_3");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        for (int i = 0; i < SEGS; i++) {
            PartDefinition seg = root.addOrReplaceChild("seg_" + i,
                    CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -4.0f, 0.0f, 8.0f, 8.0f, AzureDragonBody.SEG),
                    PartPose.ZERO);
            seg.addOrReplaceChild("fin",
                    CubeListBuilder.create().texOffs(74, 21).addBox(-0.5f, -5.0f, -2.5f, 1.0f, 5.0f, 5.0f),
                    PartPose.offsetAndRotation(0.0f, -4.0f, 6.0f, -0.3f, 0.0f, 0.0f));
        }
        // 다리: 둘째 마디(앞다리)·여섯째 마디(뒷다리) 아래. 오른 앞발에 여의주.
        for (int i = 0; i < 4; i++) {
            int side = (i % 2 == 0) ? -1 : 1;
            PartDefinition seg = root.getChild("seg_" + (i < 2 ? 1 : 5));
            PartDefinition leg = seg.addOrReplaceChild("leg_" + i,
                    CubeListBuilder.create().texOffs(26, 21).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 7.0f, 3.0f),
                    PartPose.offsetAndRotation(side * 3.5f, 3.0f, 4.0f, 0.6f, 0.0f, side * 0.5f));
            PartDefinition claw = leg.addOrReplaceChild("claw",
                    CubeListBuilder.create().texOffs(38, 21).addBox(-2.5f, 0.0f, -2.5f, 5.0f, 1.0f, 5.0f),
                    PartPose.offset(0.0f, 7.0f, 0.0f));
            if (i == 0) {
                claw.addOrReplaceChild("pearl",
                        CubeListBuilder.create().texOffs(58, 21).addBox(-2.0f, -2.0f, -2.0f, 4.0f, 4.0f, 4.0f),
                        PartPose.offset(0.0f, 2.5f, -1.0f));
            }
        }
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-5.0f, -4.5f, -12.0f, 10.0f, 9.0f, 12.0f)
                        .texOffs(84, 0).addBox(-3.0f, -1.5f, -19.0f, 6.0f, 5.0f, 7.0f),          // 주둥이
                PartPose.ZERO);
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(84, 12).addBox(-3.0f, 0.0f, -7.0f, 6.0f, 2.0f, 7.0f),
                PartPose.offset(0.0f, 3.5f, -12.0f));
        for (int side = -1; side <= 1; side += 2) {
            head.addOrReplaceChild(side < 0 ? "horn_r" : "horn_l",
                    CubeListBuilder.create().texOffs(110, 0).addBox(-0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 7.0f),
                    PartPose.offsetAndRotation(side * 3.0f, -4.5f, -4.0f, 0.7f, side * 0.35f, 0.0f));
            head.addOrReplaceChild(side < 0 ? "whisker_0" : "whisker_1",
                    CubeListBuilder.create().texOffs(0, 21).addBox(-0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 12.0f),
                    PartPose.offsetAndRotation(side * 3.0f, 1.0f, -17.0f, 0.1f, side * 0.45f, 0.0f));
        }
        head.addOrReplaceChild("mane",
                CubeListBuilder.create().texOffs(0, 34).addBox(-5.0f, -1.5f, 0.0f, 10.0f, 3.0f, 7.0f),
                PartPose.offsetAndRotation(0.0f, -3.0f, -1.0f, 0.35f, 0.0f, 0.0f));
        root.addOrReplaceChild("tuft",
                CubeListBuilder.create().texOffs(86, 21).addBox(-4.0f, -0.5f, 0.0f, 8.0f, 1.0f, 10.0f),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(AzureDragonRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float[][] p = state.coiled ? AzureDragonBody.coilPoints(state.waveTime) : AzureDragonBody.points(state.waveTime, state.waveSpeed, state.waveCoil);
        for (int i = 0; i < SEGS; i++) {
            aim(this.segs[i], p[i], p[i + 1], true);
        }
        // 머리: 첫 점에서 목 방향 그대로 앞을 본다
        float[] neckDir = {p[0][0] - p[1][0], p[0][1] - p[1][1], p[0][2] - p[1][2]};
        float[] ahead = {p[0][0] + neckDir[0], p[0][1] + neckDir[1], p[0][2] + neckDir[2]};
        aim(this.head, p[0], ahead, false);
        this.head.yRot += Mth.PI;   // 머리 상자는 -z 로 뻗어 있다
        this.head.xRot = -this.head.xRot;
        int s = state.bossState;
        float open = 0.1f + Mth.sin(t * 0.05f) * 0.05f;
        if (s == AzureDragonEntity.BREATH) {
            open = state.stateAge < AzureDragonEntity.BREATH_WINDUP ? 0.3f : 0.7f;
        } else if (s == AzureDragonEntity.THUNDER || s == AzureDragonEntity.STORM_SHIFT || s == AzureDragonEntity.GATHERING) {
            open = 0.6f;
            this.head.xRot -= 0.3f;
        }
        this.jaw.xRot = open;
        for (int i = 0; i < 2; i++) {
            this.whiskers[i].xRot = 0.1f + Mth.sin(t * 0.15f + i * 1.3f) * 0.25f;
        }
        // 꼬리 끝 술
        int n = AzureDragonBody.N;
        float[] last = p[n - 1], prev = p[n - 2];
        float[] beyond = {last[0] + (last[0] - prev[0]), last[1] + (last[1] - prev[1]), last[2] + (last[2] - prev[2])};
        aim(this.tuft, last, beyond, false);
        this.tuft.zRot = Mth.sin(t * 0.2f) * 0.3f;
        // 다리: 헤엄치듯 젓는다. 여의주를 쥔 오른 앞발은 앞으로 내민다.
        for (int i = 0; i < 4; i++) {
            int side = (i % 2 == 0) ? -1 : 1;
            this.legs[i].xRot = 0.6f + Mth.sin(t * 0.12f + i * 1.6f) * 0.35f;
            this.legs[i].zRot = side * 0.5f;
        }
        if (s == AzureDragonEntity.BLADES) {
            this.legs[0].xRot = -1.1f;    // 여의주를 앞으로 내민다
        }
    }

    /** 마디를 a에 두고 b를 향하게 돌린다 (stretch면 길이도 맞춘다). */
    private static void aim(ModelPart part, float[] a, float[] b, boolean stretch) {
        float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
        float len = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        part.x = a[0];
        part.y = a[1];
        part.z = a[2];
        part.xRot = (float) Math.asin(Mth.clamp(-dy / Math.max(1.0e-4f, len), -1.0f, 1.0f));
        part.yRot = (float) Mth.atan2(dx, dz);
        part.zRot = 0.0f;
        if (stretch) {
            part.zScale = len / AzureDragonBody.SEG;
        }
    }
}
