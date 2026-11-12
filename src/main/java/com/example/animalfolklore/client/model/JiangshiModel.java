package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.JiangshiRenderState;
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
 * 강시 모델 (텍스처 64x64).
 * 청나라 관복(가슴에 흉배, 아랫자락에 물결 무늬)과 붉은 술이 달린 관모. 두 팔을 앞으로 곧게 뻗고 있다.
 * 부적은 굳었을 때만 관모 챙에서 얼굴 앞으로 늘어진다.
 * 좌표계: Y가 아래로 증가하고 Y=24가 지면, 앞쪽은 -Z.
 */
public class JiangshiModel extends EntityModel<JiangshiRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("jiangshi"), "main");

    private static final float ARMS_FORWARD = -Mth.HALF_PI;

    private final ModelPart head;
    private final ModelPart talisman;
    private final ModelPart skirt;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public JiangshiModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.talisman = this.head.getChild("talisman");
        this.skirt = root.getChild("skirt");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // 머리 + 관모(챙, 붉은 술 덮인 정수리, 꼭대기 구슬) + 부적
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f)
                        .texOffs(0, 16).addBox(-5.0f, -9.0f, -5.0f, 10.0f, 1.0f, 10.0f)
                        .texOffs(32, 0).addBox(-3.5f, -12.0f, -3.5f, 7.0f, 3.0f, 7.0f)
                        .texOffs(40, 16).addBox(-1.0f, -14.0f, -1.0f, 2.0f, 2.0f, 2.0f),
                PartPose.ZERO);
        head.addOrReplaceChild("talisman",
                CubeListBuilder.create().texOffs(48, 16).addBox(-2.0f, 0.0f, 0.0f, 4.0f, 9.0f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -9.0f, -5.1f, -0.06f, 0.0f, 0.0f));

        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 28).addBox(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f),
                PartPose.ZERO);
        // 관복 아랫자락 (무릎까지): 뛸 때 펄럭인다
        root.addOrReplaceChild("skirt",
                CubeListBuilder.create().texOffs(24, 28).addBox(-4.5f, 0.0f, -2.5f, 9.0f, 7.0f, 5.0f),
                PartPose.offset(0.0f, 12.0f, 0.0f));

        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(0, 44).addBox(-2.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f),
                PartPose.offsetAndRotation(-6.0f, 2.0f, 0.0f, ARMS_FORWARD, 0.0f, 0.0f));
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(0, 44).mirror().addBox(-2.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f),
                PartPose.offsetAndRotation(6.0f, 2.0f, 0.0f, ARMS_FORWARD, 0.0f, 0.0f));

        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(16, 44).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f),
                PartPose.offset(-2.0f, 12.0f, 0.0f));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(16, 44).mirror().addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f),
                PartPose.offset(2.0f, 12.0f, 0.0f));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(JiangshiRenderState state) {
        super.setupAnim(state); // 기본 자세로 되돌림
        float t = state.ageInTicks;
        this.talisman.visible = state.sealed;

        if (state.sealed) {
            // 굳어서 꼼짝 못 한다: 부적만 바람에 살랑
            this.talisman.xRot = -0.06f - Mth.sin(t * 0.15f) * 0.05f;
            return;
        }

        // 목이 굳어 고개를 조금만 돌린다
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.35f;
        this.head.xRot = Mth.clamp(state.xRot, -15.0f, 15.0f) * Mth.DEG_TO_RAD * 0.5f;

        // 뻗은 팔이 숨 쉬듯 미세하게 흔들린다
        float sway = Mth.sin(t * 0.08f) * 0.04f;
        this.rightArm.xRot = ARMS_FORWARD + sway;
        this.leftArm.xRot = ARMS_FORWARD - sway;

        if (state.hopping) {
            // 공중: 팔을 조금 치켜들고 자락이 뒤로 펄럭
            this.rightArm.xRot -= 0.18f;
            this.leftArm.xRot -= 0.18f;
            this.skirt.xRot = 0.3f;
            this.rightLeg.xRot = 0.12f;
            this.leftLeg.xRot = 0.12f;
        }

        // 할퀴기: 뻗은 두 팔을 아래로 내리찍는다
        float attack = Mth.sin(state.attackProgress * Mth.PI);
        this.rightArm.xRot += attack * 0.8f;
        this.leftArm.xRot += attack * 0.8f;
        this.head.xRot += attack * 0.2f;
    }
}
