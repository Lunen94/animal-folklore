package com.example.animalfolklore.kfolk.client;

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

/** 암팽이 (64x32): 눈이 큰 작은 귀신, 짧은 뿔 둘. 체를 보면 쪼그려 앉아 손가락으로 구멍을 센다. */
public class AmpaengiModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("ampaengi"), "main");
    private final ModelPart head, body, rightArm, leftArm, rightLeg, leftLeg;

    public AmpaengiModel(ModelPart root) {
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
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0f, -6.0f, -3.0f, 6.0f, 6.0f, 6.0f), PartPose.offset(0, 13.0f, 0));
        head.addOrReplaceChild("right_horn", CubeListBuilder.create().texOffs(24, 0).addBox(-0.5f, -2.0f, -0.5f, 1.0f, 2.0f, 1.0f), PartPose.offsetAndRotation(-2.0f, -6.0f, 0, 0, 0, -0.3f));
        head.addOrReplaceChild("left_horn", CubeListBuilder.create().texOffs(24, 0).addBox(-0.5f, -2.0f, -0.5f, 1.0f, 2.0f, 1.0f), PartPose.offsetAndRotation(2.0f, -6.0f, 0, 0, 0, 0.3f));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 12).addBox(-2.5f, 0.0f, -1.5f, 5.0f, 6.0f, 3.0f), PartPose.offset(0, 13.0f, 0));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(16, 12).addBox(-1.0f, -0.5f, -1.0f, 2.0f, 6.0f, 2.0f), PartPose.offset(-3.5f, 13.5f, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(16, 12).mirror().addBox(-1.0f, -0.5f, -1.0f, 2.0f, 6.0f, 2.0f), PartPose.offset(3.5f, 13.5f, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(24, 12).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 5.0f, 2.0f), PartPose.offset(-1.2f, 19.0f, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(24, 12).mirror().addBox(-1.0f, 0.0f, -1.0f, 2.0f, 5.0f, 2.0f), PartPose.offset(1.2f, 19.0f, 0));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        float swing = Mth.cos(s.walkAnimationPos * 1.2f) * s.walkAnimationSpeed;
        this.rightLeg.xRot = swing * 1.4f;
        this.leftLeg.xRot = -swing * 1.4f;
        this.rightArm.xRot = -swing * 1.2f;
        this.leftArm.xRot = swing * 1.2f;
        if (s.counting) {
            for (ModelPart p : new ModelPart[]{this.head, this.body, this.rightArm, this.leftArm}) p.y += 3.0f;
            this.rightLeg.xRot = this.leftLeg.xRot = -1.4f;
            this.rightLeg.y = this.leftLeg.y = 21.0f;
            this.head.xRot = 0.6f;
            this.rightArm.xRot = -1.0f + Mth.sin(s.ageInTicks * 0.6f) * 0.25f;   // 하나, 둘, 셋…
            this.leftArm.xRot = -0.5f;
        }
        this.rightArm.xRot -= Mth.sin(s.attackTime * Mth.PI) * 1.3f;
    }
}
