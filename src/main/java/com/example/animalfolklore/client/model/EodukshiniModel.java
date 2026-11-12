package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.EodukshiniRenderState;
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
 * 어둑시니 모델 (텍스처 64x64): 새카만 그림자 사람. 흰 눈 둘, 무릎까지 늘어진 긴 팔, 너덜너덜한 가장자리.
 * 크기는 SCALE 속성이 알아서 키우고 줄인다.
 */
public class EodukshiniModel extends EntityModel<EodukshiniRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("eodukshini"), "main");

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public EodukshiniModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f),
                PartPose.ZERO);
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 16).addBox(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f),
                PartPose.ZERO);
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(40, 16).addBox(-1.5f, -1.0f, -1.5f, 3.0f, 18.0f, 3.0f),
                PartPose.offset(-5.5f, 2.0f, 0.0f));
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.5f, -1.0f, -1.5f, 3.0f, 18.0f, 3.0f),
                PartPose.offset(5.5f, 2.0f, 0.0f));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(0, 16).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f),
                PartPose.offset(-2.0f, 12.0f, 0.0f));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f),
                PartPose.offset(2.0f, 12.0f, 0.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(EodukshiniRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD + 0.15f;   // 늘 내려다본다
        float pos = state.walkAnimationPos;
        float speed = state.walkAnimationSpeed;
        float swing = Mth.cos(pos * 0.5f) * 1.0f * speed;       // 느릿느릿 미끄러지듯
        this.rightLeg.xRot = swing;
        this.leftLeg.xRot = -swing;
        float sway = Mth.sin(t * 0.06f) * 0.08f;
        this.rightArm.xRot = -swing * 0.4f + sway;
        this.leftArm.xRot = swing * 0.4f - sway;
        this.rightArm.zRot = 0.08f;
        this.leftArm.zRot = -0.08f;
        if (state.aggressive) {
            // 긴 두 팔을 앞으로 뻗어 덮친다
            float reach = Mth.sin(state.attackProgress * Mth.PI);
            this.rightArm.xRot = -1.2f - reach * 0.4f + sway;
            this.leftArm.xRot = -1.2f - reach * 0.4f - sway;
        }
    }
}
