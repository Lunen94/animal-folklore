package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** giant_toad (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class GiantToadGeo {
    private GiantToadGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;throat=body/throat;head=body/head;jaw=body/head/jaw;eyet_r=body/head/eyet_r;gland_r=body/gland_r;arm_r=body/arm_r;fore_r=body/arm_r/fore_r;thigh_r=body/thigh_r;foot_r=body/thigh_r/foot_r;eyet_l=body/head/eyet_l;gland_l=body/gland_l;arm_l=body/arm_l;fore_l=body/arm_l/fore_l;thigh_l=body/thigh_l;foot_l=body/thigh_l/foot_l;tongue=body/head/tongue";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.6f, -5.0f, -6.4f, 13.2f, 9.0f, 13.4f).texOffs(103, 0).addBox(-5.4f, -6.4f, -4.6f, 10.8f, 2.0f, 10.4f).texOffs(54, 0).addBox(-7.4f, -2.6f, -4.0f, 14.8f, 6.0f, 9.6f),
                PartPose.offsetAndRotation(0.0f, 17.6f, 1.0f, -0.22f, 0.0f, 0.0f));
        p0.addOrReplaceChild("throat", CubeListBuilder.create().texOffs(123, 23).addBox(-4.4f, -1.8f, -2.2f, 8.8f, 4.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 2.6f, -5.6f, 0.2f, 0.0f, 0.0f));
        PartDefinition p2 = p0.addOrReplaceChild("head", CubeListBuilder.create().texOffs(196, 0).addBox(-5.8f, -3.4f, -5.6f, 11.6f, 4.4f, 6.4f).texOffs(24, 32).addBox(-4.4f, -2.6f, -7.2f, 8.8f, 3.4f, 2.0f).texOffs(187, 23).addBox(-5.0f, 0.7f, -6.6f, 10.0f, 0.4f, 6.4f),
                PartPose.offsetAndRotation(0.0f, -1.6f, -5.6f, 0.18f, 0.0f, 0.0f));
        p2.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(89, 23).addBox(-5.6f, 0.0f, -5.4f, 11.2f, 1.9f, 5.8f).texOffs(40, 39).addBox(-4.2f, 0.0f, -7.0f, 8.4f, 1.6f, 2.0f).texOffs(220, 23).addBox(-4.8f, -0.2f, -6.4f, 9.6f, 0.3f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 1.0f, -0.2f, 0.04f, 0.0f, 0.0f));
        p2.addOrReplaceChild("eyet_r", CubeListBuilder.create().texOffs(46, 32).addBox(-1.6f, -2.2f, -1.6f, 3.2f, 2.8f, 3.2f).texOffs(72, 32).addBox(-1.9f, -2.8f, -1.7f, 3.8f, 1.2f, 3.8f).texOffs(88, 32).addBox(-1.9f, -0.2f, -1.8f, 3.8f, 1.0f, 3.8f),
                PartPose.offsetAndRotation(-4.0f, -3.2f, -2.8f, 0.0f, 0.35f, -0.12f));
        p0.addOrReplaceChild("gland_r", CubeListBuilder.create().texOffs(21, 23).addBox(-1.6f, -1.6f, -2.4f, 3.2f, 2.6f, 6.4f),
                PartPose.offsetAndRotation(-5.0f, -4.6f, -3.2f, 0.0f, -0.2f, -0.35f));
        PartDefinition p6 = p0.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(61, 23).addBox(-1.7f, -1.0f, -1.8f, 3.4f, 5.0f, 3.6f),
                PartPose.offsetAndRotation(-6.0f, 1.4f, -4.2f, -0.1f, 0.0f, 0.35f));
        PartDefinition p7 = p6.addOrReplaceChild("fore_r", CubeListBuilder.create().texOffs(0, 32).addBox(-1.4f, -0.4f, -1.5f, 2.8f, 3.4f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 3.4f, 0.0f, 0.3f, 0.0f, -0.55f));
        p7.addOrReplaceChild("fing_0r", CubeListBuilder.create().texOffs(136, 32).addBox(-0.5f, -0.3f, -3.6f, 1.0f, 0.9f, 3.8f).texOffs(93, 39).addBox(-0.7f, -0.35f, -4.2f, 1.4f, 1.0f, 1.2f),
                PartPose.offsetAndRotation(0.0f, 2.7f, -0.6f, 0.0f, 0.63f, 0.0f));
        p7.addOrReplaceChild("fing_1r", CubeListBuilder.create().texOffs(146, 32).addBox(-0.5f, -0.3f, -3.6f, 1.0f, 0.9f, 3.8f).texOffs(99, 39).addBox(-0.7f, -0.35f, -4.2f, 1.4f, 1.0f, 1.2f),
                PartPose.offsetAndRotation(0.0f, 2.7f, -0.6f, 0.0f, 0.21f, 0.0f));
        p7.addOrReplaceChild("fing_2r", CubeListBuilder.create().texOffs(156, 32).addBox(-0.5f, -0.3f, -3.6f, 1.0f, 0.9f, 3.8f).texOffs(105, 39).addBox(-0.7f, -0.35f, -4.2f, 1.4f, 1.0f, 1.2f),
                PartPose.offsetAndRotation(0.0f, 2.7f, -0.6f, 0.0f, -0.21f, 0.0f));
        p7.addOrReplaceChild("fing_3r", CubeListBuilder.create().texOffs(166, 32).addBox(-0.5f, -0.3f, -3.6f, 1.0f, 0.9f, 3.8f).texOffs(111, 39).addBox(-0.7f, -0.35f, -4.2f, 1.4f, 1.0f, 1.2f),
                PartPose.offsetAndRotation(0.0f, 2.7f, -0.6f, 0.0f, -0.63f, 0.0f));
        PartDefinition p12 = p0.addOrReplaceChild("thigh_r", CubeListBuilder.create().texOffs(146, 0).addBox(-2.2f, -2.4f, -6.0f, 4.4f, 5.0f, 8.0f).texOffs(232, 0).addBox(-1.9f, 1.6f, -4.4f, 3.8f, 2.4f, 6.6f),
                PartPose.offsetAndRotation(-6.2f, 0.4f, 4.2f, 0.22f, 0.35f, 0.0f));
        PartDefinition p13 = p12.addOrReplaceChild("foot_r", CubeListBuilder.create().texOffs(149, 23).addBox(-1.5f, -0.6f, -5.0f, 3.0f, 1.5f, 6.4f),
                PartPose.offsetAndRotation(-0.6f, 4.0f, 1.6f, 0.0f, 0.25f, 0.0f));
        p13.addOrReplaceChild("fing_h0r", CubeListBuilder.create().texOffs(176, 32).addBox(-0.5f, -0.3f, -3.4f, 1.0f, 0.8f, 3.6f),
                PartPose.offsetAndRotation(-1.2f, 0.5f, -4.6f, 0.0f, 0.42f, 0.0f));
        p13.addOrReplaceChild("fing_h1r", CubeListBuilder.create().texOffs(186, 32).addBox(-0.5f, -0.3f, -3.4f, 1.0f, 0.8f, 3.6f),
                PartPose.offsetAndRotation(-0.4f, 0.5f, -4.6f, 0.0f, 0.14f, 0.0f));
        p13.addOrReplaceChild("fing_h2r", CubeListBuilder.create().texOffs(196, 32).addBox(-0.5f, -0.3f, -3.4f, 1.0f, 0.8f, 3.6f),
                PartPose.offsetAndRotation(0.4f, 0.5f, -4.6f, 0.0f, -0.14f, 0.0f));
        p13.addOrReplaceChild("fing_h3r", CubeListBuilder.create().texOffs(206, 32).addBox(-0.5f, -0.3f, -3.4f, 1.0f, 0.8f, 3.6f),
                PartPose.offsetAndRotation(1.2f, 0.5f, -4.6f, 0.0f, -0.42f, 0.0f));
        p13.addOrReplaceChild("fingwr", CubeListBuilder.create().texOffs(61, 39).addBox(-2.4f, 0.0f, -3.0f, 4.8f, 0.1f, 3.0f),
                PartPose.offset(0.0f, 0.6f, -4.4f));
        p2.addOrReplaceChild("eyet_l", CubeListBuilder.create().texOffs(59, 32).addBox(-1.6f, -2.2f, -1.6f, 3.2f, 2.8f, 3.2f).texOffs(104, 32).addBox(-1.9f, -2.8f, -1.7f, 3.8f, 1.2f, 3.8f).texOffs(120, 32).addBox(-1.9f, -0.2f, -1.8f, 3.8f, 1.0f, 3.8f),
                PartPose.offsetAndRotation(4.0f, -3.2f, -2.8f, 0.0f, -0.35f, 0.12f));
        p0.addOrReplaceChild("gland_l", CubeListBuilder.create().texOffs(41, 23).addBox(-1.6f, -1.6f, -2.4f, 3.2f, 2.6f, 6.4f),
                PartPose.offsetAndRotation(5.0f, -4.6f, -3.2f, 0.0f, 0.2f, 0.35f));
        PartDefinition p21 = p0.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(75, 23).addBox(-1.7f, -1.0f, -1.8f, 3.4f, 5.0f, 3.6f),
                PartPose.offsetAndRotation(6.0f, 1.4f, -4.2f, -0.1f, 0.0f, -0.35f));
        PartDefinition p22 = p21.addOrReplaceChild("fore_l", CubeListBuilder.create().texOffs(12, 32).addBox(-1.4f, -0.4f, -1.5f, 2.8f, 3.4f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 3.4f, 0.0f, 0.3f, 0.0f, 0.55f));
        p22.addOrReplaceChild("fing_0l", CubeListBuilder.create().texOffs(216, 32).addBox(-0.5f, -0.3f, -3.6f, 1.0f, 0.9f, 3.8f).texOffs(117, 39).addBox(-0.7f, -0.35f, -4.2f, 1.4f, 1.0f, 1.2f),
                PartPose.offsetAndRotation(0.0f, 2.7f, -0.6f, 0.0f, 0.63f, 0.0f));
        p22.addOrReplaceChild("fing_1l", CubeListBuilder.create().texOffs(226, 32).addBox(-0.5f, -0.3f, -3.6f, 1.0f, 0.9f, 3.8f).texOffs(123, 39).addBox(-0.7f, -0.35f, -4.2f, 1.4f, 1.0f, 1.2f),
                PartPose.offsetAndRotation(0.0f, 2.7f, -0.6f, 0.0f, 0.21f, 0.0f));
        p22.addOrReplaceChild("fing_2l", CubeListBuilder.create().texOffs(236, 32).addBox(-0.5f, -0.3f, -3.6f, 1.0f, 0.9f, 3.8f).texOffs(129, 39).addBox(-0.7f, -0.35f, -4.2f, 1.4f, 1.0f, 1.2f),
                PartPose.offsetAndRotation(0.0f, 2.7f, -0.6f, 0.0f, -0.21f, 0.0f));
        p22.addOrReplaceChild("fing_3l", CubeListBuilder.create().texOffs(246, 32).addBox(-0.5f, -0.3f, -3.6f, 1.0f, 0.9f, 3.8f).texOffs(135, 39).addBox(-0.7f, -0.35f, -4.2f, 1.4f, 1.0f, 1.2f),
                PartPose.offsetAndRotation(0.0f, 2.7f, -0.6f, 0.0f, -0.63f, 0.0f));
        PartDefinition p27 = p0.addOrReplaceChild("thigh_l", CubeListBuilder.create().texOffs(171, 0).addBox(-2.2f, -2.4f, -6.0f, 4.4f, 5.0f, 8.0f).texOffs(0, 23).addBox(-1.9f, 1.6f, -4.4f, 3.8f, 2.4f, 6.6f),
                PartPose.offsetAndRotation(6.2f, 0.4f, 4.2f, 0.22f, -0.35f, 0.0f));
        PartDefinition p28 = p27.addOrReplaceChild("foot_l", CubeListBuilder.create().texOffs(168, 23).addBox(-1.5f, -0.6f, -5.0f, 3.0f, 1.5f, 6.4f),
                PartPose.offsetAndRotation(0.6f, 4.0f, 1.6f, 0.0f, -0.25f, 0.0f));
        p28.addOrReplaceChild("fing_h0l", CubeListBuilder.create().texOffs(0, 39).addBox(-0.5f, -0.3f, -3.4f, 1.0f, 0.8f, 3.6f),
                PartPose.offsetAndRotation(-1.2f, 0.5f, -4.6f, 0.0f, 0.42f, 0.0f));
        p28.addOrReplaceChild("fing_h1l", CubeListBuilder.create().texOffs(10, 39).addBox(-0.5f, -0.3f, -3.4f, 1.0f, 0.8f, 3.6f),
                PartPose.offsetAndRotation(-0.4f, 0.5f, -4.6f, 0.0f, 0.14f, 0.0f));
        p28.addOrReplaceChild("fing_h2l", CubeListBuilder.create().texOffs(20, 39).addBox(-0.5f, -0.3f, -3.4f, 1.0f, 0.8f, 3.6f),
                PartPose.offsetAndRotation(0.4f, 0.5f, -4.6f, 0.0f, -0.14f, 0.0f));
        p28.addOrReplaceChild("fing_h3l", CubeListBuilder.create().texOffs(30, 39).addBox(-0.5f, -0.3f, -3.4f, 1.0f, 0.8f, 3.6f),
                PartPose.offsetAndRotation(1.2f, 0.5f, -4.6f, 0.0f, -0.42f, 0.0f));
        p28.addOrReplaceChild("fingwl", CubeListBuilder.create().texOffs(77, 39).addBox(-2.4f, 0.0f, -3.0f, 4.8f, 0.1f, 3.0f),
                PartPose.offset(0.0f, 0.6f, -4.4f));
        p2.addOrReplaceChild("tongue", CubeListBuilder.create().texOffs(141, 39).addBox(-1.1f, -0.2f, -1.0f, 2.2f, 0.6f, 1.0f),
                PartPose.offset(0.0f, 0.7f, -6.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
