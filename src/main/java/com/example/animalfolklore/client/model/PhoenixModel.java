package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.PhoenixRenderState;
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
 * 불사조 모델 (텍스처 64x32).
 * 공작처럼 긴 꼬리깃 세 가닥 끝에 불꽃 뭉치, 머리에 볏 세 가닥.
 * 좌표계: Y가 아래로 증가하고 Y=24가 지면, 앞쪽은 -Z.
 */
public class PhoenixModel extends EntityModel<PhoenixRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("phoenix"), "main");

    private static final float STAND_TILT = -0.35f;  // 서 있을 때 가슴을 든다
    private static final float WING_FOLDED = 0.08f;

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart tail;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public PhoenixModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
        this.tail = this.body.getChild("tail");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.5f, -2.5f, -4.0f, 5.0f, 5.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, 16.0f, 0.0f, STAND_TILT, 0.0f, 0.0f));

        // 날개: 몸통 옆 윗부분에 붙어 아래·뒤로 늘어진다. zRot을 키우면 옆으로 펼쳐진다.
        body.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(0, 13).addBox(-1.0f, 0.0f, 0.0f, 1.0f, 6.0f, 9.0f),
                PartPose.offsetAndRotation(-2.5f, -2.0f, -3.5f, 0.0f, 0.0f, WING_FOLDED));
        body.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(0, 13).mirror().addBox(0.0f, 0.0f, 0.0f, 1.0f, 6.0f, 9.0f),
                PartPose.offsetAndRotation(2.5f, -2.0f, -3.5f, 0.0f, 0.0f, -WING_FOLDED));

        // 꼬리깃 세 가닥 + 끝의 불꽃 뭉치
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0f, -1.0f, 3.5f, -0.2f, 0.0f, 0.0f));
        float[] yaw = {0.0f, -0.28f, 0.28f};
        String[] names = {"tail_mid", "tail_right", "tail_left"};
        for (int i = 0; i < 3; i++) {
            float length = i == 0 ? 10.0f : 8.0f;
            PartDefinition feather = tail.addOrReplaceChild(names[i],
                    CubeListBuilder.create().texOffs(20, 13).addBox(-0.5f, -0.5f, 0.0f, 1.0f, 1.0f, length),
                    PartPose.rotation(i == 0 ? 0.0f : 0.1f, yaw[i], 0.0f));
            feather.addOrReplaceChild("tip",
                    CubeListBuilder.create().texOffs(42, 13).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 3.0f),
                    PartPose.offset(0.0f, 0.0f, length - 0.5f));
        }

        // 머리 + 부리 + 볏
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(26, 0).addBox(-2.0f, -4.0f, -2.5f, 4.0f, 4.0f, 4.0f)
                        .texOffs(42, 0).addBox(-0.5f, -2.5f, -4.5f, 1.0f, 2.0f, 2.0f),
                PartPose.offset(0.0f, 13.5f, -3.0f));
        float[] crestTilt = {-0.55f, -0.85f, -1.15f};
        for (int i = 0; i < 3; i++) {
            head.addOrReplaceChild("crest_" + i,
                    CubeListBuilder.create().texOffs(48, 0).addBox(-0.5f, -5.0f, -0.5f, 1.0f, 5.0f, 1.0f),
                    PartPose.offsetAndRotation(0.0f, -3.5f, -1.0f + i * 0.9f, crestTilt[i], 0.0f, 0.0f));
        }

        // 다리 + 발가락
        for (int side = -1; side <= 1; side += 2) {
            PartDefinition leg = root.addOrReplaceChild(side < 0 ? "right_leg" : "left_leg",
                    CubeListBuilder.create().texOffs(52, 0).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 4.0f, 1.0f),
                    PartPose.offset(side * 1.5f, 19.0f, 0.5f));
            leg.addOrReplaceChild("toes",
                    CubeListBuilder.create().texOffs(56, 0).addBox(-1.0f, 4.0f, -1.5f, 2.0f, 1.0f, 2.0f),
                    PartPose.ZERO);
        }

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(PhoenixRenderState state) {
        super.setupAnim(state); // 기본 자세로 되돌림
        float t = state.ageInTicks;

        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
        // 꼬리는 늘 살랑인다
        this.tail.yRot = Mth.sin(t * 0.09f) * 0.12f;

        if (state.sitting) {
            // 배를 깔고 앉는다: 몸을 낮추고 다리를 감춘다
            this.body.y += 5.0f;
            this.body.xRot = -0.1f;
            this.head.y += 5.5f;
            this.head.z -= 0.5f;
            this.tail.xRot = 0.05f;
            this.rightLeg.visible = false;
            this.leftLeg.visible = false;
        } else if (state.flying) {
            // 몸을 눕히고 다리를 뒤로 접은 채 크게 날갯짓
            this.body.xRot = 0.05f;
            this.head.y += 1.0f;
            this.head.z -= 1.0f;
            this.tail.xRot = 0.1f + Mth.sin(t * 0.3f) * 0.08f;
            float flap = Mth.sin(t * 0.55f);
            this.rightWing.zRot = 1.15f + flap * 0.55f;
            this.leftWing.zRot = -this.rightWing.zRot;
            this.rightLeg.xRot = 1.2f;
            this.leftLeg.xRot = 1.2f;
            this.rightLeg.z += 1.5f;
            this.leftLeg.z += 1.5f;
            this.rightLeg.y -= 2.0f;
            this.leftLeg.y -= 2.0f;
        } else {
            // 걷기: 다리를 번갈아 내딛고 고개를 까딱인다
            float pos = state.walkAnimationPos;
            float speed = state.walkAnimationSpeed;
            float swing = Mth.cos(pos * 0.6662f) * 1.4f * speed;
            this.rightLeg.xRot = swing;
            this.leftLeg.xRot = -swing;
            this.head.z += Mth.cos(pos * 1.3324f) * 0.6f * speed;
        }

        // 공격: 고개를 앞으로 내리꽂고 날개를 활짝 편다
        float attack = Mth.sin(state.attackProgress * Mth.PI);
        if (attack > 0.0f) {
            this.head.xRot += attack * 0.8f;
            this.head.z -= attack * 1.5f;
            this.rightWing.zRot = Math.max(this.rightWing.zRot, attack * 1.3f);
            this.leftWing.zRot = -this.rightWing.zRot;
        }
    }
}
