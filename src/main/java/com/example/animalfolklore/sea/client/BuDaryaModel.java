package com.example.animalfolklore.sea.client;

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

/** 부 다리야 (텍스처 64x64): 마르고 구부정한 몸, 해초 머리카락, 긴 팔과 갈퀴손, 등지느러미. */
public class BuDaryaModel extends EntityModel<SeaMobRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("bu_darya"), "main");
    private final ModelPart body, head, hair, rightArm, leftArm, rightLeg, leftLeg;

    public BuDaryaModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.hair = this.head.getChild("hair");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8)
                        .texOffs(32, 0).addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(0.4f)),
                PartPose.offset(0, 1, -1));
        head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(0, 48).addBox(-4.5f, 0, 0, 9, 12, 0), PartPose.offset(0, -5, 4.4f));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4, 0, -2, 8, 12, 4),
                PartPose.offsetAndRotation(0, 1, -1, 0.25f, 0, 0));
        body.addOrReplaceChild("fin", CubeListBuilder.create().texOffs(52, 0).addBox(0, 0, 0, 0, 10, 4), PartPose.offset(0, 1, 2));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-2, -2, -1.5f, 3, 15, 3), PartPose.offset(-5, 3, -1));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1, -2, -1.5f, 3, 15, 3), PartPose.offset(5, 3, -1));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.5f, 0, -1.5f, 3, 12, 3), PartPose.offset(-2, 12, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.5f, 0, -1.5f, 3, 12, 3), PartPose.offset(2, 12, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(SeaMobRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, pos = s.walkAnimationPos, speed = Math.min(1.0f, s.walkAnimationSpeed);
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD + 0.2f - s.swim * 1.1f;
        this.hair.xRot = 0.1f + Mth.sin(t * 0.1f) * 0.15f + s.swim * 1.2f;
        float swing = Mth.cos(pos * 0.6662f) * 1.2f * speed;
        this.rightLeg.xRot = swing * (1 - s.swim) + Mth.sin(t * 0.3f) * 0.4f * s.swim;
        this.leftLeg.xRot = -swing * (1 - s.swim) - Mth.sin(t * 0.3f) * 0.4f * s.swim;
        this.rightArm.xRot = -0.35f + Mth.sin(t * 0.07f) * 0.08f;
        this.leftArm.xRot = -0.35f - Mth.sin(t * 0.07f) * 0.08f;
        this.rightArm.zRot = 0.1f;
        this.leftArm.zRot = -0.1f;
        if (s.swim > 0.1f) {
            this.rightArm.xRot = 2.9f; this.leftArm.xRot = 2.9f;
        }
        if (s.dashing) {
            this.rightArm.xRot = -2.9f; this.leftArm.xRot = -2.9f;           // 솟구치며 두 팔을 뻗는다
            this.rightArm.zRot = 0.3f; this.leftArm.zRot = -0.3f;
        } else if (s.attackTime > 0) {
            float a = Mth.sin(s.attackTime * Mth.PI);
            this.rightArm.xRot = -0.35f - 1.6f * a; this.leftArm.xRot = -0.35f - 1.6f * a;
        }
    }
}
