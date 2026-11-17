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

/** 핀코야 (텍스처 64x64): 허리까지 내려오는 금빛 머리, 해초 치마. 두 팔을 들고 돌며 춤춘다. */
public class PincoyaModel extends EntityModel<SeaMobRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("pincoya"), "main");
    private final ModelPart head, hair, body, skirt, rightArm, leftArm, rightLeg, leftLeg;

    public PincoyaModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.hair = this.head.getChild("hair");
        this.body = root.getChild("body");
        this.skirt = root.getChild("skirt");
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
                        .texOffs(32, 0).addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(0.45f)),
                PartPose.ZERO);
        head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(0, 46).addBox(-4.5f, 0, 0, 9, 16, 1), PartPose.offset(0, -6.5f, 3.8f));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-3.5f, 0, -2, 7, 11, 4), PartPose.ZERO);
        root.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(20, 31).addBox(-4.5f, 0, -2.5f, 9, 9, 5), PartPose.offset(0, 10, 0));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-1.5f, -1, -1.5f, 3, 11, 3), PartPose.offset(-5, 1, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.5f, -1, -1.5f, 3, 11, 3), PartPose.offset(5, 1, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.5f, 0, -1.5f, 3, 13, 3), PartPose.offset(-1.8f, 11, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.5f, 0, -1.5f, 3, 13, 3), PartPose.offset(1.8f, 11, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(SeaMobRenderState s) {
        super.setupAnim(s);
        float t = s.dance;
        this.head.yRot = Mth.sin(t * 0.1f) * 0.4f;
        this.head.xRot = -0.15f + Mth.sin(t * 0.2f) * 0.1f;
        this.head.zRot = Mth.sin(t * 0.13f) * 0.2f;
        this.hair.xRot = 0.25f + Mth.sin(t * 0.14f) * 0.25f;
        this.hair.zRot = Mth.sin(t * 0.1f) * 0.2f;
        this.body.zRot = Mth.sin(t * 0.13f) * 0.08f;
        this.skirt.zRot = Mth.sin(t * 0.13f + 0.6f) * 0.15f;
        this.skirt.xRot = Mth.sin(t * 0.2f) * 0.08f;
        // 두 팔을 머리 위로 들고 물결처럼 흔든다
        this.rightArm.xRot = -2.6f + Mth.sin(t * 0.2f) * 0.35f;
        this.leftArm.xRot = -2.6f + Mth.sin(t * 0.2f + Mth.PI) * 0.35f;
        this.rightArm.zRot = 0.35f + Mth.sin(t * 0.15f) * 0.25f;
        this.leftArm.zRot = -0.35f - Mth.sin(t * 0.15f) * 0.25f;
        // 발끝으로 번갈아 디딘다
        this.rightLeg.xRot = Mth.sin(t * 0.25f) * 0.35f;
        this.leftLeg.xRot = -Mth.sin(t * 0.25f) * 0.35f;
    }
}
