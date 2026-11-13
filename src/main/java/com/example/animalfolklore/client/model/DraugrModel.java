package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.DraugrRenderState;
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
 * 드라우그 모델 (텍스처 128x64). 렌더러가 1.25배로 키운다 (서 있는 키 약 2.5블록).
 * 서리 낀 쇠투구(코 가리개), 얼음 맺힌 긴 수염, 넓은 어깨와 굵은 팔, 털 두른 가죽 치마, 두 손에 외날 도끼.
 * 좌표계: Y가 아래로 증가하고 Y=24가 지면, 앞쪽은 -Z.
 */
public class DraugrModel extends EntityModel<DraugrRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("draugr"), "main");

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart skirt;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public DraugrModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.skirt = root.getChild("skirt");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    private static void axe(PartDefinition arm) {
        // 주먹에서 앞으로 뻗은 자루 + 끝의 외날
        arm.addOrReplaceChild("axe",
                CubeListBuilder.create()
                        .texOffs(40, 34).addBox(-0.5f, -0.5f, -11.0f, 1.0f, 1.0f, 13.0f)
                        .texOffs(68, 34).addBox(-0.5f, -6.5f, -11.5f, 1.0f, 7.0f, 3.0f),
                PartPose.offset(0.0f, 11.0f, 0.0f));
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f)
                        .texOffs(32, 0).addBox(-4.5f, -9.0f, -4.5f, 9.0f, 3.0f, 9.0f)     // 쇠투구
                        .texOffs(68, 0).addBox(-0.5f, -6.0f, -5.0f, 1.0f, 3.0f, 1.0f)     // 코 가리개
                        .texOffs(72, 0).addBox(-3.5f, -3.0f, -4.6f, 7.0f, 6.0f, 2.0f),    // 수염 (가슴까지)
                PartPose.offset(0.0f, 0.0f, -0.5f));
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 16).addBox(-6.0f, 0.0f, -3.0f, 12.0f, 12.0f, 6.0f),
                PartPose.ZERO);
        root.addOrReplaceChild("skirt",
                CubeListBuilder.create().texOffs(36, 16).addBox(-6.5f, 0.0f, -3.5f, 13.0f, 5.0f, 7.0f),
                PartPose.offset(0.0f, 10.0f, 0.0f));

        PartDefinition rightArm = root.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(0, 34).addBox(-2.5f, -2.0f, -2.5f, 5.0f, 14.0f, 5.0f)
                        .texOffs(76, 16).addBox(-3.0f, -3.0f, -3.0f, 6.0f, 4.0f, 6.0f),   // 털 어깨
                PartPose.offset(-8.5f, 2.0f, 0.0f));
        axe(rightArm);
        PartDefinition leftArm = root.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(0, 34).mirror().addBox(-2.5f, -2.0f, -2.5f, 5.0f, 14.0f, 5.0f)
                        .texOffs(76, 16).mirror().addBox(-3.0f, -3.0f, -3.0f, 6.0f, 4.0f, 6.0f),
                PartPose.offset(8.5f, 2.0f, 0.0f));
        axe(leftArm);

        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(20, 34).addBox(-2.5f, 0.0f, -2.5f, 5.0f, 12.0f, 5.0f),
                PartPose.offset(-3.0f, 12.0f, 0.0f));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(20, 34).mirror().addBox(-2.5f, 0.0f, -2.5f, 5.0f, 12.0f, 5.0f),
                PartPose.offset(3.0f, 12.0f, 0.0f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(DraugrRenderState state) {
        super.setupAnim(state);
        float pos = state.walkAnimationPos, speed = Math.min(state.walkAnimationSpeed, 1.0f);
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;

        // 무겁게 터벅터벅
        float swing = Mth.cos(pos * 0.5f) * 1.0f * speed;
        this.rightLeg.xRot = swing;
        this.leftLeg.xRot = -swing;
        this.rightArm.xRot = -swing * 0.6f - 0.25f;
        this.leftArm.xRot = swing * 0.6f - 0.25f;
        this.rightArm.zRot = 0.12f;
        this.leftArm.zRot = -0.12f;
        this.skirt.xRot = Math.abs(swing) * 0.15f;
        this.body.xRot = 0.08f + (state.enraged ? 0.08f : 0.0f);   // 앞으로 구부정
        // 숨 쉬듯 어깨가 들썩
        float breathe = Mth.sin(state.ageInTicks * 0.07f) * 0.04f;
        this.rightArm.zRot += breathe;
        this.leftArm.zRot -= breathe;

        // 내리찍기: 한쪽 도끼를 머리 위로 들었다가 내리친다
        float a = state.attackTime;
        if (a > 0.0f) {
            float chop = Mth.sin(a * Mth.PI);
            float raise = a < 0.4f ? a / 0.4f : 1.0f - (a - 0.4f) / 0.6f;
            ModelPart arm = state.leftSwing ? this.leftArm : this.rightArm;
            arm.xRot = -2.8f * raise + 0.6f * chop * (a > 0.4f ? 1.0f : 0.0f);
            arm.zRot *= 0.3f;
            this.body.xRot += chop * 0.25f;
        }
    }
}
