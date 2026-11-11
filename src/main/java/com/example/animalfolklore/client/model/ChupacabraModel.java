package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.ChupacabraRenderState;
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
 * 추파카브라 모델 (텍스처 64x32).
 * 고전적인 목격담 모습: 앞으로 구부정하게 선 두 발 짐승, 등을 따라 난 가시, 커다란 붉은 눈.
 * 좌표계: Y가 아래로 증가하고 Y=24가 지면, 모델의 앞쪽은 -Z.
 */
public class ChupacabraModel extends EntityModel<ChupacabraRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("chupacabra"), "main");

    private static final float ARM_BASE_ROT = -0.7f;

    private final ModelPart head;
    private final ModelPart spines;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public ChupacabraModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.spines = root.getChild("body").getChild("spines");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // 몸통: 엉덩이(Y 14)를 축으로 앞으로 0.5rad 숙임
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(12, 0).addBox(-3.0f, -9.0f, -2.5f, 6.0f, 9.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 14.0f, 2.0f, 0.5f, 0.0f, 0.0f));

        // 등 가시: 등 표면(z=2.5)을 축으로 두어, Z방향으로 늘리면 가시가 곤두선다
        body.addOrReplaceChild("spines",
                CubeListBuilder.create().texOffs(8, 16)
                        .addBox(-0.5f, -8.5f, -0.5f, 1.0f, 1.0f, 3.0f)
                        .addBox(-0.5f, -6.5f, -0.5f, 1.0f, 1.0f, 4.0f)
                        .addBox(-0.5f, -4.5f, -0.5f, 1.0f, 1.0f, 3.0f)
                        .addBox(-0.5f, -2.5f, -0.5f, 1.0f, 1.0f, 2.0f),
                PartPose.offset(0.0f, 0.0f, 2.5f));

        // 머리 + 주둥이
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(34, 0).addBox(-2.5f, -4.0f, -5.0f, 5.0f, 5.0f, 5.0f)
                        .texOffs(34, 10).addBox(-1.5f, -1.0f, -8.0f, 3.0f, 2.0f, 3.0f),
                PartPose.offset(0.0f, 6.0f, -4.0f));
        // 정수리 가시
        head.addOrReplaceChild("head_spine",
                CubeListBuilder.create().texOffs(8, 16).addBox(-0.5f, -1.0f, -0.5f, 1.0f, 1.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -4.0f, -2.0f, 0.4f, 0.0f, 0.0f));

        // 짧은 앞발 (앞으로 내밀고 있음)
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(0, 16).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 6.0f, 2.0f),
                PartPose.offsetAndRotation(-3.5f, 7.5f, -4.0f, ARM_BASE_ROT, 0.0f, 0.0f));
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.0f, 0.0f, -1.0f, 2.0f, 6.0f, 2.0f),
                PartPose.offsetAndRotation(3.5f, 7.5f, -4.0f, ARM_BASE_ROT, 0.0f, 0.0f));

        // 뒷다리 (Y 14~24)
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 10.0f, 3.0f),
                PartPose.offset(-2.5f, 14.0f, 2.0f));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5f, 0.0f, -1.5f, 3.0f, 10.0f, 3.0f),
                PartPose.offset(2.5f, 14.0f, 2.0f));

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(ChupacabraRenderState state) {
        super.setupAnim(state); // 기본 자세로 되돌림

        // 시선
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;

        // 두 발 걷기 + 앞발은 반대로 살짝
        float pos = state.walkAnimationPos;
        float speed = state.walkAnimationSpeed;
        float swing = Mth.cos(pos * 0.6662f) * speed;
        this.rightLeg.xRot = swing * 1.4f;
        this.leftLeg.xRot = -swing * 1.4f;
        this.rightArm.xRot = ARM_BASE_ROT - swing * 0.6f;
        this.leftArm.xRot = ARM_BASE_ROT + swing * 0.6f;

        // 사냥 중: 가시를 곤두세우고 앞발을 더 치켜든다
        if (state.hunting) {
            this.spines.zScale = 1.6f;
            this.rightArm.xRot -= 0.4f;
            this.leftArm.xRot -= 0.4f;
        }

        // 물기: 머리를 앞으로 내밀고 앞발로 할퀸다
        float bite = Mth.sin(state.biteProgress * Mth.PI);
        this.head.z -= bite * 2.5f;
        this.head.xRot += bite * 0.4f;
        this.rightArm.xRot -= bite * 1.0f;
        this.leftArm.xRot -= bite * 1.0f;
    }
}
