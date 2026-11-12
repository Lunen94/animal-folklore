package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.KappaRenderState;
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
 * 갓파 모델 (텍스처 64x64): 초록 피부, 노란 부리, 단발 머리 위 접시(물이 담김), 등에 등딱지.
 * 몸통의 축이 엉덩이라서 숙이면 상체 전체가 앞으로 기운다(절).
 */
public class KappaModel extends EntityModel<KappaRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("kappa"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public KappaModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // 몸통: 엉덩이(y 18)를 축으로
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 21).addBox(-3.0f, -7.0f, -2.0f, 6.0f, 7.0f, 4.0f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        body.addOrReplaceChild("shell",
                CubeListBuilder.create().texOffs(20, 21).addBox(-3.0f, -7.0f, 0.0f, 6.0f, 7.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.0f, -0.05f, 0.0f, 0.0f));
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0f, -6.0f, -3.0f, 6.0f, 6.0f, 6.0f)
                        .texOffs(24, 0).addBox(-1.0f, -3.0f, -5.5f, 2.0f, 2.0f, 3.0f)      // 부리
                        .texOffs(0, 12).addBox(-3.5f, -6.5f, -3.5f, 7.0f, 2.0f, 7.0f),     // 단발 머리
                PartPose.offset(0.0f, -7.0f, 0.0f));
        head.addOrReplaceChild("dish",
                CubeListBuilder.create().texOffs(28, 12).addBox(-2.5f, -1.0f, -2.5f, 5.0f, 1.0f, 5.0f),
                PartPose.offset(0.0f, -6.5f, 0.0f));
        body.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(36, 21).addBox(-1.0f, -1.0f, -1.0f, 2.0f, 7.0f, 2.0f),
                PartPose.offset(-4.0f, -6.0f, 0.0f));
        body.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(36, 21).mirror().addBox(-1.0f, -1.0f, -1.0f, 2.0f, 7.0f, 2.0f),
                PartPose.offset(4.0f, -6.0f, 0.0f));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(44, 21).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 6.0f, 2.0f),
                PartPose.offset(-1.5f, 18.0f, 0.0f));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(44, 21).mirror().addBox(-1.0f, 0.0f, -1.0f, 2.0f, 6.0f, 2.0f),
                PartPose.offset(1.5f, 18.0f, 0.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(KappaRenderState state) {
        super.setupAnim(state);
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
        float pos = state.walkAnimationPos;
        float speed = state.walkAnimationSpeed;
        float swing = Mth.cos(pos * 0.8f) * 1.3f * speed;     // 뒤뚱뒤뚱
        this.rightLeg.xRot = swing;
        this.leftLeg.xRot = -swing;
        this.rightArm.xRot = -swing * 0.8f;
        this.leftArm.xRot = swing * 0.8f;
        this.body.zRot = Mth.cos(pos * 0.8f) * 0.08f * speed;
        // 붙잡기: 두 팔을 앞으로 뻗는다
        float grab = Mth.sin(state.attackProgress * Mth.PI);
        this.rightArm.xRot -= grab * 1.4f;
        this.leftArm.xRot -= grab * 1.4f;
        // 절: 상체를 깊이 숙이고 손을 모은다
        if (state.bow > 0.0f) {
            this.body.xRot = state.bow * 0.9f;
            this.head.xRot = state.bow * 0.5f;
            this.rightArm.xRot = -state.bow * 0.3f;
            this.leftArm.xRot = -state.bow * 0.3f;
            this.rightArm.zRot = state.bow * 0.3f;
            this.leftArm.zRot = -state.bow * 0.3f;
        }
    }
}
