package com.example.animalfolklore.palace.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 메기 신하 (텍스처 64x64): 넓적한 메기 머리에 긴 수염 둘, 검은 사모(양옆 날개), 남색 단령(가슴에 흉배), 두 손에 홀.
 */
public class CatfishMinisterModel extends EntityModel<PalaceRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("catfish_minister"), "main");
    private final ModelPart head, whiskerR, whiskerL, rightArm, leftArm, rightFoot, leftFoot;

    public CatfishMinisterModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.whiskerR = this.head.getChild("whisker_r");
        this.whiskerL = this.head.getChild("whisker_l");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightFoot = root.getChild("right_foot");
        this.leftFoot = root.getChild("left_foot");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5f, -7, -5, 9, 7, 9), PartPose.ZERO);
        head.addOrReplaceChild("whisker_r", CubeListBuilder.create().texOffs(40, 0).addBox(-0.5f, 0, -7, 1, 1, 7),
                PartPose.offsetAndRotation(-4, -2, -4, 0.6f, 0.5f, 0));
        head.addOrReplaceChild("whisker_l", CubeListBuilder.create().texOffs(40, 0).mirror().addBox(-0.5f, 0, -7, 1, 1, 7),
                PartPose.offsetAndRotation(4, -2, -4, 0.6f, -0.5f, 0));
        head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(0, 16).addBox(-3, -4, -3, 6, 4, 6)
                .texOffs(24, 16).addBox(-8, -3.5f, 2.5f, 16, 3, 0), PartPose.offset(0, -7, 0.5f));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 28).addBox(-4, 0, -2.5f, 8, 12, 5)
                .texOffs(26, 28).addBox(-4.5f, 12, -3, 9, 11, 6), PartPose.ZERO);
        PartDefinition ra = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 46).addBox(-3, -1, -2, 4, 11, 4), PartPose.offset(-4, 1, 0));
        ra.addOrReplaceChild("tablet", CubeListBuilder.create().texOffs(32, 46).addBox(-1, -3, -0.5f, 2, 5, 1), PartPose.offset(1.5f, 9, -2.5f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(16, 46).addBox(-1, -1, -2, 4, 11, 4), PartPose.offset(4, 1, 0));
        root.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(40, 46).addBox(-1.5f, 0, -3, 3, 1, 4), PartPose.offset(-2, 23, 0));
        root.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(40, 46).mirror().addBox(-1.5f, 0, -3, 3, 1, 4), PartPose.offset(2, 23, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(PalaceRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        this.whiskerR.xRot = 0.6f + Mth.sin(t * 0.09f) * 0.12f;
        this.whiskerL.xRot = 0.6f + Mth.sin(t * 0.09f + 1.3f) * 0.12f;
        float walk = s.walkAnimationPos, amt = Math.min(1.0f, s.walkAnimationSpeed);
        this.rightFoot.xRot = Mth.cos(walk * 0.6662f) * 0.9f * amt;
        this.leftFoot.xRot = Mth.cos(walk * 0.6662f + Mth.PI) * 0.9f * amt;
        // 두 손을 모아 홀을 받쳐 든다
        this.rightArm.xRot = -0.9f + Mth.sin(t * 0.05f) * 0.03f;
        this.leftArm.xRot = -0.9f + Mth.sin(t * 0.05f) * 0.03f;
        this.rightArm.yRot = -0.35f;
        this.leftArm.yRot = 0.35f;
    }
}
