package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.WhiteTigerRenderState;
import com.example.animalfolklore.entity.WhiteTigerEntity;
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
 * 백호 모델 (텍스처 128x64): 검은 줄무늬 흰 호랑이. 이마에 왕(王)자, 파란 눈.
 * 자세: 달리기, 덮치기 준비(몸 낮춤)·공중, 발톱 할퀴기, 꼬리 휘두르기, 포효, 엎드려 쉬기. 렌더러가 6배로 키운다.
 */
public class WhiteTigerModel extends EntityModel<WhiteTigerRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("white_tiger"), "main");

    private final ModelPart body, head, jaw, tail1, tail2, tail3;
    private final ModelPart[] legs = new ModelPart[4];   // 오른앞, 왼앞, 오른뒤, 왼뒤
    private final ModelPart[] paws = new ModelPart[4];

    public WhiteTigerModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tail1 = this.body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        for (int i = 0; i < 4; i++) {
            this.legs[i] = this.body.getChild("leg_" + i);
            this.paws[i] = this.legs[i].getChild("paw");
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-5.0f, -5.0f, -11.0f, 10.0f, 10.0f, 22.0f),
                PartPose.offset(0.0f, 10.0f, 0.0f));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(64, 0).addBox(-4.5f, -4.0f, -8.0f, 9.0f, 8.0f, 8.0f)
                        .texOffs(98, 0).addBox(-2.5f, -0.5f, -11.0f, 5.0f, 3.0f, 3.0f),       // 주둥이
                PartPose.offset(0.0f, -2.0f, -11.0f));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(64, 16).addBox(-2.5f, 0.0f, -3.0f, 5.0f, 2.0f, 3.0f),
                PartPose.offset(0.0f, 2.5f, -8.0f));
        for (int side = -1; side <= 1; side += 2) {
            CubeListBuilder ear = CubeListBuilder.create().texOffs(114, 0);
            if (side > 0) {
                ear.mirror();
            }
            head.addOrReplaceChild(side < 0 ? "right_ear" : "left_ear", ear.addBox(-1.0f, -2.0f, -0.5f, 2.0f, 2.0f, 1.0f),
                    PartPose.offsetAndRotation(side * 3.0f, -4.0f, -3.0f, 0.0f, 0.0f, side * 0.2f));
        }
        float[][] legPos = {{-2.9f, -7}, {2.9f, -7}, {-2.9f, 8}, {2.9f, 8}};   // 몸 옆면과 겹치지 않게 0.1 안쪽
        for (int i = 0; i < 4; i++) {
            PartDefinition leg = body.addOrReplaceChild("leg_" + i,
                    CubeListBuilder.create().texOffs(82, 16).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 11.0f, 4.0f),
                    PartPose.offset(legPos[i][0], 1.0f, legPos[i][1]));
            leg.addOrReplaceChild("paw",
                    CubeListBuilder.create().texOffs(98, 16).addBox(-2.5f, 0.0f, -3.5f, 5.0f, 2.0f, 6.0f),
                    PartPose.offset(0.0f, 11.0f, 0.0f));
        }
        PartDefinition t1 = body.addOrReplaceChild("tail1",
                CubeListBuilder.create().texOffs(0, 32).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 7.0f),
                PartPose.offsetAndRotation(0.0f, -3.0f, 11.0f, -0.9f, 0.0f, 0.0f));
        PartDefinition t2 = t1.addOrReplaceChild("tail2",
                CubeListBuilder.create().texOffs(0, 32).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 7.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.5f, 0.5f, 0.0f, 0.0f));
        t2.addOrReplaceChild("tail3",
                CubeListBuilder.create().texOffs(0, 32).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 7.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.5f, 0.7f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(WhiteTigerRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float age = state.stateAge;
        int s = state.bossState;
        float pos = state.walkAnimationPos, speed = Math.min(1.0f, state.walkAnimationSpeed);

        // 기본: 달리기 (대각선 다리가 함께), 몸이 살짝 출렁인다
        float gait = Mth.sin(pos * 0.5f);
        float[] leg = {gait * 0.7f * speed, -gait * 0.7f * speed, -gait * 0.7f * speed, gait * 0.7f * speed};
        this.body.y = 10.0f - Math.abs(Mth.cos(pos * 0.5f)) * speed * 0.8f;
        this.body.xRot = 0.0f;
        this.head.xRot = Mth.clamp(state.xRot, -30.0f, 30.0f) * Mth.DEG_TO_RAD * 0.5f;
        this.head.yRot = Mth.clamp(state.yRot, -40.0f, 40.0f) * Mth.DEG_TO_RAD;
        this.jaw.xRot = 0.0f;
        float tailA = -0.9f, tailB = 0.5f, tailC = 0.7f;
        float tailYaw = Mth.sin(t * 0.12f) * 0.35f;

        switch (s) {
            case WhiteTigerEntity.POUNCE -> {
                if (age < WhiteTigerEntity.POUNCE_CROUCH) {
                    // 몸을 낮추고 엉덩이를 씰룩인다
                    float k = Math.min(1.0f, age / 8.0f);
                    this.body.y = 10.0f + 3.0f * k;
                    leg = new float[] {-0.6f * k, -0.6f * k, 0.6f * k, 0.6f * k};
                    this.head.xRot = 0.2f * k;
                    tailYaw = Mth.sin(t * 0.9f) * 0.5f;
                } else {
                    // 공중: 앞발을 뻗고 뒷발을 차낸다
                    this.body.xRot = -0.15f;
                    leg = new float[] {-1.1f, -1.1f, 1.0f, 1.0f};
                    tailA = -0.2f;
                    tailB = 0.1f;
                    tailC = 0.2f;
                    this.jaw.xRot = 0.5f;
                }
            }
            case WhiteTigerEntity.CLAWS -> {
                // CLAW 틱마다 한 번: 앞발을 치켜들었다가 내리친다 (오른발·왼발 번갈아)
                float p = (age % WhiteTigerEntity.CLAW) / WhiteTigerEntity.CLAW;
                int i = ((int) (age / WhiteTigerEntity.CLAW)) % 2;
                float swing = p < 0.76f ? -1.7f * (p / 0.76f) : -1.7f + 2.1f * Math.min(1.0f, (p - 0.76f) / 0.08f);
                leg[0] = i == 0 ? swing : 0.1f;
                leg[1] = i == 1 ? swing : 0.1f;
                leg[2] = 0.1f;
                leg[3] = 0.1f;
                this.jaw.xRot = 0.4f;
            }
            case WhiteTigerEntity.TAIL -> {
                // 꼬리를 크게 휘두른다
                float k = Mth.clamp((age - WhiteTigerEntity.TAIL_HIT + 5.0f) / 11.0f, 0.0f, 1.0f);
                tailYaw = Mth.sin(k * Mth.PI * 2.0f) * 1.4f;
                tailA = -0.3f;
                tailB = 0.2f;
                tailC = 0.3f;
            }
            case WhiteTigerEntity.ROAR, WhiteTigerEntity.BLADES -> {
                // 고개를 쳐들고 크게 포효한다 (칼날 비는 하늘을 향해)
                float open = s == WhiteTigerEntity.ROAR ? WhiteTigerEntity.ROAR_HIT - 3.0f : 10.0f;
                float k = Mth.clamp(age / (open + 2.0f), 0.0f, 1.0f);
                this.head.xRot = (s == WhiteTigerEntity.BLADES ? -0.9f : -0.6f) * k;
                this.jaw.xRot = age > open && age < open + 19.0f ? 0.8f : 0.2f * k;
                this.body.xRot = -0.08f * k;
            }
            case WhiteTigerEntity.SPIKES -> {
                // 두 앞발로 땅을 내리친다
                float up = WhiteTigerEntity.SPIKES_HIT - 1.0f;
                float k = age < up ? age / up : Math.max(0.0f, 1.0f - (age - up) / 3.0f);
                leg[0] = -1.2f * k;
                leg[1] = -1.2f * k;
                this.body.xRot = -0.25f * k;
                this.jaw.xRot = 0.5f * k;
            }
            case WhiteTigerEntity.RESTING -> {
                // 엎드려 앞발에 턱을 괴고, 꼬리를 감는다
                float k = Math.min(1.0f, age / 20.0f);
                this.body.y = 10.0f + 8.0f * k;
                leg = new float[] {-1.5f * k, -1.5f * k, 1.5f * k, 1.5f * k};
                this.head.xRot = 0.15f * k;
                tailA = -0.1f;
                tailB = 0.0f;
                tailC = 0.3f;
                tailYaw = 0.6f + Mth.sin(t * 0.05f) * 0.1f;
            }
            default -> {
            }
        }
        for (int i = 0; i < 4; i++) {
            this.legs[i].xRot = leg[i];
            this.paws[i].xRot = -leg[i];   // 발은 늘 땅과 나란하게
        }
        this.tail1.xRot = tailA;
        this.tail1.yRot = tailYaw;
        this.tail2.xRot = tailB + Mth.sin(t * 0.15f) * 0.08f;
        this.tail3.xRot = tailC + Mth.sin(t * 0.15f + 0.8f) * 0.1f;
    }
}
