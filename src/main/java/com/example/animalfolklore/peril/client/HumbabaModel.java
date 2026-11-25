package com.example.animalfolklore.peril.client;

import com.example.animalfolklore.AnimalFolklore;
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
 * 훔바바 모델 (텍스처 128x64, 렌더 1.8배 → 키 약 3.6블록): 얽힌 창자 무늬의 얼굴에 사자 갈기, 이끼 낀 거인의 몸, 사자 발톱 손,
 * 짐승 다리. 좌표계: Y=24 지면, 앞 -Z.
 */
public class HumbabaModel extends EntityModel<PerilRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("humbaba"), "main");

    private final ModelPart body, head, rightArm, leftArm, rightLeg, leftLeg;

    public HumbabaModel(ModelPart root) {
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
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 16).addBox(-5.0f, -12.0f, -3.0f, 10.0f, 12.0f, 6.0f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f),
                PartPose.offset(0.0f, -12.0f, -0.5f));
        head.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(32, 0).addBox(-5.0f, -9.0f, -1.0f, 10.0f, 10.0f, 6.0f),
                PartPose.ZERO);
        PartDefinition ra = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(32, 16).addBox(-2.0f, -1.0f, -2.0f, 4.0f, 13.0f, 4.0f),
                PartPose.offsetAndRotation(-7.0f, -11.0f, 0.0f, 0.0f, 0.0f, 0.1f));
        ra.addOrReplaceChild("right_claws", CubeListBuilder.create().texOffs(48, 16).addBox(-2.0f, 0.0f, -2.5f, 4.0f, 3.0f, 4.0f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition la = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 16).mirror().addBox(-2.0f, -1.0f, -2.0f, 4.0f, 13.0f, 4.0f),
                PartPose.offsetAndRotation(7.0f, -11.0f, 0.0f, 0.0f, 0.0f, -0.1f));
        la.addOrReplaceChild("left_claws", CubeListBuilder.create().texOffs(48, 16).mirror().addBox(-2.0f, 0.0f, -2.5f, 4.0f, 3.0f, 4.0f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(64, 16).addBox(-2.5f, 0.0f, -2.5f, 5.0f, 12.0f, 5.0f),
                PartPose.offset(-2.6f, 12.0f, 0.0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(64, 16).mirror().addBox(-2.5f, 0.0f, -2.5f, 5.0f, 12.0f, 5.0f),
                PartPose.offset(2.6f, 12.0f, 0.0f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(PerilRenderState s) {
        super.setupAnim(s);
        float swing = Mth.cos(s.walkAnimationPos * 0.6662f) * s.walkAnimationSpeed;
        this.rightLeg.xRot = swing * 1.0f;
        this.leftLeg.xRot = -swing * 1.0f;
        this.rightArm.xRot = -swing * 0.8f;
        this.leftArm.xRot = swing * 0.8f;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        this.body.xRot = s.hunting ? 0.15f : 0.0f;
        if (s.hunting) {
            this.rightArm.xRot -= 0.4f;
            this.leftArm.xRot -= 0.4f;
        }
        float a = Mth.sin(s.attackTime * Mth.PI);
        this.rightArm.xRot -= a * 1.8f;
        this.leftArm.xRot -= a * 0.8f;
    }
}
