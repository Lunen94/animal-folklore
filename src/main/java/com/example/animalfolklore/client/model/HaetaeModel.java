package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.HaetaeRenderState;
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
 * 해태 모델 (텍스처 128x64). 사자를 닮은 네발 짐승, 이마에 외뿔, 머리를 감싼 곱슬 갈기.
 * <ul>
 *   <li>깨어 있을 때: 네 발로 서서 걷고 문다.</li>
 *   <li>석상일 때: 광화문 해태상처럼 앞발을 세우고 뒷다리를 접어 앉은 자세.</li>
 * </ul>
 * 좌표계: Y가 아래로 증가하고 Y=24가 지면, 모델의 앞쪽은 -Z.
 */
public class HaetaeModel extends EntityModel<HaetaeRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("haetae"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;

    public HaetaeModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.tail = this.body.getChild("tail");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-5.0f, -5.0f, -8.0f, 10.0f, 10.0f, 16.0f),
                PartPose.offset(0.0f, 10.0f, 0.0f));

        // 꼬리: 위로 말려 올라간 꼬리 + 끝의 곱슬 털뭉치
        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(48, 26).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, -3.0f, 8.0f, 0.9f, 0.0f, 0.0f));
        tail.addOrReplaceChild("tail_tuft",
                CubeListBuilder.create().texOffs(64, 26).addBox(-2.0f, -2.0f, -1.0f, 4.0f, 4.0f, 3.0f),
                PartPose.offset(0.0f, 0.0f, 6.0f));

        // 머리 + 주둥이 + 갈기 + 외뿔
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(52, 0).addBox(-4.0f, -5.0f, -7.0f, 8.0f, 9.0f, 7.0f)
                        .texOffs(82, 0).addBox(-2.5f, 0.0f, -10.0f, 5.0f, 3.0f, 3.0f)
                        .texOffs(0, 26).addBox(-6.0f, -7.0f, -2.0f, 12.0f, 12.0f, 4.0f),
                PartPose.offset(0.0f, 7.0f, -8.0f));
        head.addOrReplaceChild("horn",
                CubeListBuilder.create().texOffs(98, 0).addBox(-1.0f, -4.0f, -1.0f, 2.0f, 4.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, -5.0f, -4.5f, -0.35f, 0.0f, 0.0f));

        // 다리 (Y 15~24)
        CubeListBuilder leg = CubeListBuilder.create().texOffs(32, 26).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 9.0f, 4.0f);
        CubeListBuilder legMirror = CubeListBuilder.create().texOffs(32, 26).mirror().addBox(-2.0f, 0.0f, -2.0f, 4.0f, 9.0f, 4.0f);
        root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-3.0f, 15.0f, 5.5f));
        root.addOrReplaceChild("left_hind_leg", legMirror, PartPose.offset(3.0f, 15.0f, 5.5f));
        root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-3.0f, 15.0f, -5.5f));
        root.addOrReplaceChild("left_front_leg", legMirror, PartPose.offset(3.0f, 15.0f, -5.5f));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(HaetaeRenderState state) {
        super.setupAnim(state); // 기본(서 있는) 자세로 되돌림

        if (state.statue) {
            this.applySeatedPose();
            return;
        }

        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;

        float pos = state.walkAnimationPos;
        float speed = state.walkAnimationSpeed;
        this.rightHindLeg.xRot = Mth.cos(pos * 0.6662f) * 1.4f * speed;
        this.leftHindLeg.xRot = Mth.cos(pos * 0.6662f + Mth.PI) * 1.4f * speed;
        this.rightFrontLeg.xRot = Mth.cos(pos * 0.6662f + Mth.PI) * 1.4f * speed;
        this.leftFrontLeg.xRot = Mth.cos(pos * 0.6662f) * 1.4f * speed;

        this.tail.yRot = Mth.sin(state.ageInTicks * 0.15f) * 0.3f;

        if (state.pinning) {
            this.applyPinningPose(state.ageInTicks);
            return;
        }
        if (state.charging) {
            this.applyChargingPose(state.ageInTicks);
            return;
        }

        // 물기: 머리를 내밀며 고개를 숙인다
        float bite = Mth.sin(state.biteProgress * Mth.PI);
        this.head.z -= bite * 2.0f;
        this.head.xRot += bite * 0.35f;
    }

    /** 순간이동 직전: 몸을 낮추고 고개를 숙여 외뿔을 앞세운 채 부르르 떤다. */
    private void applyChargingPose(float age) {
        float tremble = Mth.sin(age * 2.2f) * 0.05f;
        this.body.y = 11.5f;
        this.head.y = 9.0f;
        this.head.xRot = 0.6f + tremble;
        this.head.yRot = 0.0f;
        this.rightFrontLeg.xRot = -0.35f;
        this.leftFrontLeg.xRot = -0.35f;
        this.rightHindLeg.xRot = 0.45f;
        this.leftHindLeg.xRot = 0.45f;
        this.rightFrontLeg.y = 16.5f;
        this.leftFrontLeg.y = 16.5f;
        this.rightHindLeg.y = 16.5f;
        this.leftHindLeg.y = 16.5f;
        this.tail.xRot = 0.1f + tremble;
        this.tail.yRot = 0.0f;
    }

    /** 붙잡기: 뒷발로 버티고 상체를 일으켜, 뿔에 꿴 상대를 앞발로 번갈아 할퀸다. */
    private void applyPinningPose(float age) {
        this.body.y = 9.0f;
        this.body.xRot = -0.3f;
        this.head.y = 5.0f;
        this.head.xRot = 0.25f;
        this.head.yRot = 0.0f;
        this.rightFrontLeg.y = 12.0f;
        this.leftFrontLeg.y = 12.0f;
        this.rightFrontLeg.z = -6.5f;
        this.leftFrontLeg.z = -6.5f;
        float swipe = Mth.sin(age * 0.63f) * 0.65f;   // 약 0.5초마다 한 번씩 번갈아 할퀴기
        this.rightFrontLeg.xRot = -1.25f + swipe;
        this.leftFrontLeg.xRot = -1.25f - swipe;
        this.rightFrontLeg.zRot = 0.15f;
        this.leftFrontLeg.zRot = -0.15f;
        this.rightHindLeg.xRot = 0.3f;
        this.leftHindLeg.xRot = 0.3f;
        this.tail.xRot = 0.5f;
    }

    /** 석상 자세: 앞발로 버티고 앉아 정면을 응시한다. */
    private void applySeatedPose() {
        this.body.y = 14.0f;
        this.body.xRot = -0.6f;

        this.head.y = 4.5f;
        this.head.z = -5.0f;

        this.rightFrontLeg.z = -7.0f;
        this.leftFrontLeg.z = -7.0f;

        // 뒷다리는 몸 옆에 앞으로 접어 깔고 앉는다
        this.rightHindLeg.x = -4.0f;
        this.leftHindLeg.x = 4.0f;
        this.rightHindLeg.y = 21.0f;
        this.leftHindLeg.y = 21.0f;
        this.rightHindLeg.z = 4.0f;
        this.leftHindLeg.z = 4.0f;
        this.rightHindLeg.xRot = -Mth.HALF_PI;
        this.leftHindLeg.xRot = -Mth.HALF_PI;

        this.tail.xRot = 1.6f;
    }
}
