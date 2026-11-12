package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.RedcapRenderState;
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
 * 레드캡 모델 (텍스처 64x64).
 * 구부정한 작은 노인: 큰 매부리코, 뾰족한 귀, 붉은 눈, 긴 흰 수염, 끝이 뒤로 처진 핏빛 고깔모자,
 * 해진 갈색 옷, 쇠장화, 오른손엔 창.
 * 좌표계: Y가 아래로 증가하고 Y=24가 지면, 앞쪽은 -Z.
 */
public class RedcapModel extends EntityModel<RedcapRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("redcap"), "main");

    private final ModelPart head;
    private final ModelPart capTip;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public RedcapModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.capTip = this.head.getChild("cap").getChild("cap_mid").getChild("cap_tip");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // 머리 + 코 + 수염 + 귀
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0f, -6.0f, -3.0f, 6.0f, 6.0f, 6.0f)
                        .texOffs(24, 0).addBox(-1.0f, -3.5f, -5.0f, 2.0f, 2.0f, 2.0f)      // 매부리코
                        .texOffs(0, 40).addBox(-2.0f, -1.0f, -3.2f, 4.0f, 4.0f, 1.0f),     // 수염
                PartPose.offset(0.0f, 9.0f, -1.0f));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(24, 4).addBox(-3.0f, -1.0f, 0.0f, 3.0f, 2.0f, 1.0f),
                PartPose.offsetAndRotation(-3.0f, -3.5f, 0.0f, 0.0f, 0.3f, 0.25f));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(24, 4).mirror().addBox(0.0f, -1.0f, 0.0f, 3.0f, 2.0f, 1.0f),
                PartPose.offsetAndRotation(3.0f, -3.5f, 0.0f, 0.0f, -0.3f, -0.25f));
        // 고깔모자: 챙 -> 가운데 -> 뒤로 처진 끝
        PartDefinition cap = head.addOrReplaceChild("cap",
                CubeListBuilder.create().texOffs(32, 0).addBox(-3.5f, -2.0f, -3.5f, 7.0f, 2.0f, 7.0f),
                PartPose.offset(0.0f, -5.5f, 0.0f));
        PartDefinition capMid = cap.addOrReplaceChild("cap_mid",
                CubeListBuilder.create().texOffs(32, 9).addBox(-2.5f, -3.0f, -2.5f, 5.0f, 3.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, -2.0f, 0.5f, -0.2f, 0.0f, 0.0f));
        capMid.addOrReplaceChild("cap_tip",
                CubeListBuilder.create().texOffs(52, 9).addBox(-1.5f, -3.0f, -1.5f, 3.0f, 3.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -3.0f, 1.0f, -0.6f, 0.0f, 0.0f));

        // 구부정한 몸통
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 12).addBox(-3.0f, 0.0f, -1.5f, 6.0f, 7.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 10.0f, 0.0f, 0.25f, 0.0f, 0.0f));

        // 긴 팔 (오른손엔 창)
        PartDefinition rightArm = root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(18, 12).addBox(-1.0f, -1.0f, -1.0f, 2.0f, 8.0f, 2.0f),
                PartPose.offset(-4.0f, 11.0f, 0.0f));
        rightArm.addOrReplaceChild("pike",
                CubeListBuilder.create()
                        .texOffs(0, 22).addBox(-0.5f, -10.0f, -0.5f, 1.0f, 16.0f, 1.0f)
                        .texOffs(4, 22).addBox(-0.5f, -14.0f, -1.5f, 1.0f, 4.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 6.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(18, 12).mirror().addBox(-1.0f, -1.0f, -1.0f, 2.0f, 8.0f, 2.0f),
                PartPose.offset(4.0f, 11.0f, 0.0f));

        // 짧은 다리 + 쇠장화
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(26, 12).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 7.0f, 2.0f),
                PartPose.offset(-1.5f, 17.0f, 1.0f));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(26, 12).mirror().addBox(-1.0f, 0.0f, -1.0f, 2.0f, 7.0f, 2.0f),
                PartPose.offset(1.5f, 17.0f, 1.0f));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(RedcapRenderState state) {
        super.setupAnim(state); // 기본 자세로 되돌림
        float t = state.ageInTicks;
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
        this.capTip.xRot = -0.6f + Mth.sin(t * 0.12f) * 0.08f; // 모자 끝이 달랑달랑

        float pos = state.walkAnimationPos;
        float speed = state.walkAnimationSpeed;
        float swing = Mth.cos(pos * 0.9f) * 1.5f * speed;     // 종종걸음
        this.rightLeg.xRot = swing;
        this.leftLeg.xRot = -swing;
        this.leftArm.xRot = swing * 0.8f;
        this.rightArm.xRot = -0.35f - swing * 0.3f;            // 창을 비스듬히 들고
        this.body.y = 10.0f + Math.abs(Mth.cos(pos * 0.9f)) * speed * 0.6f;

        if (state.aggressive) {
            // 추격: 창을 앞으로 겨누고 몸을 더 숙인다
            this.rightArm.xRot = -1.1f;
            this.body.xRot = 0.4f;
            this.head.z = -2.0f;
        }
        // 찌르기: 팔을 앞으로 쭉 내민다
        float attack = Mth.sin(state.attackProgress * Mth.PI);
        this.rightArm.xRot -= attack * 0.6f;
        this.rightArm.z -= attack * 2.0f;
    }
}
