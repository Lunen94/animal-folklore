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
 * 불사조 모델 (텍스처 128x64).
 * <ul>
 *   <li>땅에서는 날개를 접고(접은 날개), 날 때는 양옆으로 크게 펼친다(펼친 날개: 안쪽 + 바깥쪽 두 마디).</li>
 *   <li>꼬리깃 세 가닥 끝에 불꽃 뭉치, 머리에 볏 세 가닥.</li>
 *   <li>진 각성: 날개 끝에 불꽃 깃, 긴 꼬리깃 두 가닥과 불꽃 꼬리 부채가 더해지고,
 *       땅에 서 있을 때도 날개를 하늘로 치켜든다.</li>
 * </ul>
 * 좌표계: Y가 아래로 증가하고 Y=24가 지면, 앞쪽은 -Z.
 */
public class PhoenixModel extends EntityModel<PhoenixRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("phoenix"), "main");

    private static final float STAND_TILT = -0.35f;
    private static final float WING_FOLDED = 0.08f;

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightFolded;
    private final ModelPart leftFolded;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart rightOuter;
    private final ModelPart leftOuter;
    private final ModelPart rightPlume;
    private final ModelPart leftPlume;
    private final ModelPart tail;
    private final ModelPart longTail;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public PhoenixModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.rightFolded = this.body.getChild("right_folded_wing");
        this.leftFolded = this.body.getChild("left_folded_wing");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
        this.rightOuter = this.rightWing.getChild("outer");
        this.leftOuter = this.leftWing.getChild("outer");
        this.rightPlume = this.rightOuter.getChild("plume");
        this.leftPlume = this.leftOuter.getChild("plume");
        this.tail = this.body.getChild("tail");
        this.longTail = this.tail.getChild("long_tail");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.5f, -2.5f, -4.0f, 5.0f, 5.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, 16.0f, 0.0f, STAND_TILT, 0.0f, 0.0f));

        // 접은 날개: 몸통 옆에 붙어 아래·뒤로 늘어진다
        body.addOrReplaceChild("right_folded_wing",
                CubeListBuilder.create().texOffs(0, 13).addBox(-1.0f, 0.0f, 0.0f, 1.0f, 6.0f, 9.0f),
                PartPose.offsetAndRotation(-2.5f, -2.0f, -3.5f, 0.0f, 0.0f, WING_FOLDED));
        body.addOrReplaceChild("left_folded_wing",
                CubeListBuilder.create().texOffs(0, 13).mirror().addBox(0.0f, 0.0f, 0.0f, 1.0f, 6.0f, 9.0f),
                PartPose.offsetAndRotation(2.5f, -2.0f, -3.5f, 0.0f, 0.0f, -WING_FOLDED));

        // 펼친 날개: 어깨에서 옆으로 뻗은 판. 안쪽 10 + 바깥쪽 9 (+ 각성 시 불꽃 깃 5) = 한쪽 최대 24픽셀
        for (int side = -1; side <= 1; side += 2) {
            boolean right = side < 0;
            CubeListBuilder inner = CubeListBuilder.create().texOffs(64, 0);
            CubeListBuilder outer = CubeListBuilder.create().texOffs(64, 10);
            CubeListBuilder plume = CubeListBuilder.create().texOffs(100, 0);
            if (!right) {
                inner.mirror();
                outer.mirror();
                plume.mirror();
            }
            PartDefinition wing = body.addOrReplaceChild(right ? "right_wing" : "left_wing",
                    inner.addBox(right ? -10.0f : 0.0f, -0.5f, 0.0f, 10.0f, 1.0f, 8.0f),
                    PartPose.offset(side * 2.5f, -2.0f, -3.0f));
            PartDefinition outerPart = wing.addOrReplaceChild("outer",
                    outer.addBox(right ? -9.0f : 0.0f, -0.5f, 0.0f, 9.0f, 1.0f, 7.0f),
                    PartPose.offset(side * 10.0f, 0.0f, 0.5f));
            outerPart.addOrReplaceChild("plume",
                    plume.addBox(right ? -5.0f : 0.0f, -0.5f, 0.0f, 5.0f, 1.0f, 7.0f),
                    PartPose.offset(side * 9.0f, 0.0f, 0.0f));
        }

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
        // 각성: 긴 꼬리깃 두 가닥 + 그 아래 넓게 퍼지는 불꽃 꼬리 부채
        PartDefinition longTail = tail.addOrReplaceChild("long_tail", CubeListBuilder.create(), PartPose.ZERO);
        for (int side = -1; side <= 1; side += 2) {
            PartDefinition feather = longTail.addOrReplaceChild(side < 0 ? "long_right" : "long_left",
                    CubeListBuilder.create().texOffs(0, 30).addBox(-0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 14.0f),
                    PartPose.rotation(0.05f, side * 0.5f, 0.0f));
            feather.addOrReplaceChild("tip",
                    CubeListBuilder.create().texOffs(42, 13).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 3.0f),
                    PartPose.offset(0.0f, 0.0f, 13.5f));
        }
        longTail.addOrReplaceChild("fan",
                CubeListBuilder.create().texOffs(32, 30).addBox(-3.0f, 0.0f, 0.0f, 6.0f, 1.0f, 12.0f),
                PartPose.offsetAndRotation(0.0f, 0.6f, 1.0f, 0.05f, 0.0f, 0.0f));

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

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(PhoenixRenderState state) {
        super.setupAnim(state); // 기본 자세로 되돌림
        float t = state.ageInTicks;
        boolean awakened = state.awakened;

        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
        this.tail.yRot = Mth.sin(t * 0.09f) * 0.12f;
        this.longTail.visible = awakened;
        this.rightPlume.visible = awakened;
        this.leftPlume.visible = awakened;

        boolean spread = !state.sitting && (state.flying || awakened);
        this.rightWing.visible = spread;
        this.leftWing.visible = spread;
        this.rightFolded.visible = !spread;
        this.leftFolded.visible = !spread;

        if (state.sitting) {
            this.body.y += 5.0f;
            this.body.xRot = -0.1f;
            this.head.y += 5.5f;
            this.head.z -= 0.5f;
            this.tail.xRot = 0.05f;
            this.rightLeg.visible = false;
            this.leftLeg.visible = false;
        } else if (state.flying) {
            // 몸을 눕히고 다리를 뒤로 접은 채 크게 날갯짓 (바깥 마디가 한 박자 늦게 따라온다)
            this.body.xRot = 0.05f;
            this.head.y += 1.0f;
            this.head.z -= 1.0f;
            this.tail.xRot = 0.1f + Mth.sin(t * 0.3f) * 0.08f;
            float speed = awakened ? 0.4f : 0.5f;  // 커진 각성체는 느리고 묵직하게
            float flap = Mth.sin(t * speed);
            float lag = Mth.sin(t * speed - 0.9f);
            this.setWings(flap * 0.6f + 0.1f, lag * 0.45f);
            this.rightLeg.xRot = 1.2f;
            this.leftLeg.xRot = 1.2f;
            this.rightLeg.z += 1.5f;
            this.leftLeg.z += 1.5f;
            this.rightLeg.y -= 2.0f;
            this.leftLeg.y -= 2.0f;
        } else {
            float pos = state.walkAnimationPos;
            float speed = state.walkAnimationSpeed;
            float swing = Mth.cos(pos * 0.6662f) * 1.4f * speed;
            this.rightLeg.xRot = swing;
            this.leftLeg.xRot = -swing;
            this.head.z += Mth.cos(pos * 1.3324f) * 0.6f * speed;
            if (awakened) {
                // 각성체는 땅에서도 날개를 하늘로 치켜들고 천천히 숨 쉬듯 움직인다
                float breathe = Mth.sin(t * 0.07f) * 0.06f;
                this.setWings(1.05f + breathe, -0.55f - breathe);
                this.tail.xRot = -0.35f;
            }
        }

        // 공격: 고개를 앞으로 내리꽂고 날개를 활짝 편다
        float attack = Mth.sin(state.attackProgress * Mth.PI);
        if (attack > 0.0f) {
            this.head.xRot += attack * 0.8f;
            this.head.z -= attack * 1.5f;
            if (spread) {
                this.setWings(Math.max(this.rightWing.zRot, attack * 0.9f), -attack * 0.3f);
            }
        }
    }

    /** 오른쪽 기준 각도로 양쪽 날개를 대칭으로 둔다 (양수 = 날개 끝이 위로). */
    private void setWings(float inner, float outer) {
        this.rightWing.zRot = inner;
        this.leftWing.zRot = -inner;
        this.rightOuter.zRot = outer;
        this.leftOuter.zRot = -outer;
        this.rightWing.yRot = 0.15f;  // 살짝 뒤로 젖힌 날개
        this.leftWing.yRot = -0.15f;
    }
}
