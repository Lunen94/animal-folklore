package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** eodukshini (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class EodukshiniGeo {
    private EodukshiniGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;head=hips/waist/chest/head;wisp0=hips/waist/chest/head/wisp0;wisp1=hips/waist/chest/head/wisp1;wisp2=hips/waist/chest/head/wisp2;wisp3=hips/waist/chest/head/wisp3;wisp4=hips/waist/chest/head/wisp4;smoke_r=hips/waist/chest/smoke_r;smoke2_r=hips/waist/chest/smoke2_r;smoke_l=hips/waist/chest/smoke_l;smoke2_l=hips/waist/chest/smoke2_l;cape0=hips/waist/chest/cape0;cape1=hips/waist/chest/cape0/cape1;cape2=hips/waist/chest/cape0/cape1/cape2;cape3=hips/waist/chest/cape0/cape1/cape2/cape3;tatf=hips/tatf;tatb=hips/tatb;tats_r=hips/tats_r;tats_l=hips/tats_l;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;right_foot=hips/right_leg/right_shin/right_foot;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;left_foot=hips/left_leg/left_shin/left_foot;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;left_hand=hips/waist/chest/left_arm/left_fore/left_hand";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(163, 15).addBox(-2.8f, -1.8f, -1.7f, 5.6f, 3.6f, 3.4f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(201, 0).addBox(-2.7f, -4.6f, -1.6f, 5.4f, 5.4f, 3.2f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(109, 0).addBox(-4.2f, -6.0f, -2.2f, 8.4f, 6.4f, 4.4f).texOffs(79, 0).addBox(-4.9f, -6.4f, -2.6f, 9.8f, 5.2f, 5.2f),
                PartPose.offset(0.0f, -4.0f, 0.0f));
        PartDefinition p3 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(237, 15).addBox(-1.3f, -0.8f, -1.2f, 2.6f, 2.0f, 2.4f).texOffs(0, 0).addBox(-3.7f, -7.6f, -3.5f, 7.4f, 7.6f, 7.0f).texOffs(29, 0).addBox(-4.0f, -8.0f, -3.1f, 8.0f, 5.0f, 7.0f),
                PartPose.offset(0.0f, -6.2f, -0.6f));
        p3.addOrReplaceChild("wisp0", CubeListBuilder.create().texOffs(44, 15).addBox(-1.2f, -4.6f, -1.1f, 2.4f, 5.4f, 2.2f),
                PartPose.offsetAndRotation(-2.4f, -7.4f, -1.0f, 0.1f, 0.0f, -0.3f));
        p3.addOrReplaceChild("wisp1", CubeListBuilder.create().texOffs(243, 0).addBox(-1.2f, -6.0f, -1.1f, 2.4f, 6.8f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -7.4f, 0.8f, -0.2f, 0.0f, 0.04f));
        p3.addOrReplaceChild("wisp2", CubeListBuilder.create().texOffs(54, 15).addBox(-1.2f, -5.0f, -1.1f, 2.4f, 5.8f, 2.2f),
                PartPose.offsetAndRotation(2.4f, -7.4f, -0.6f, 0.05f, 0.0f, 0.32f));
        p3.addOrReplaceChild("wisp3", CubeListBuilder.create().texOffs(64, 15).addBox(-1.2f, -4.4f, -1.1f, 2.4f, 5.2f, 2.2f),
                PartPose.offsetAndRotation(-1.2f, -7.4f, 2.6f, -0.5f, 0.0f, -0.14f));
        p3.addOrReplaceChild("wisp4", CubeListBuilder.create().texOffs(74, 15).addBox(-1.2f, -4.6f, -1.1f, 2.4f, 5.4f, 2.2f),
                PartPose.offsetAndRotation(1.6f, -7.4f, 2.4f, -0.5f, 0.0f, 0.2f));
        p2.addOrReplaceChild("smoke_r", CubeListBuilder.create().texOffs(20, 15).addBox(-1.4f, -4.4f, -1.3f, 2.8f, 5.0f, 2.8f),
                PartPose.offsetAndRotation(-4.2f, -5.6f, 0.3f, -0.25f, 0.0f, -0.5f));
        p2.addOrReplaceChild("smoke2_r", CubeListBuilder.create().texOffs(199, 15).addBox(-1.2f, -4.4f, -0.8f, 2.4f, 5.0f, 1.8f),
                PartPose.offsetAndRotation(-2.2f, -5.4f, 1.8f, -0.7f, 0.0f, -0.2f));
        p2.addOrReplaceChild("smoke_l", CubeListBuilder.create().texOffs(32, 15).addBox(-1.4f, -4.4f, -1.3f, 2.8f, 5.0f, 2.8f),
                PartPose.offsetAndRotation(4.2f, -5.6f, 0.3f, -0.25f, 0.0f, 0.5f));
        p2.addOrReplaceChild("smoke2_l", CubeListBuilder.create().texOffs(208, 15).addBox(-1.2f, -4.4f, -0.8f, 2.4f, 5.0f, 1.8f),
                PartPose.offsetAndRotation(2.2f, -5.4f, 1.8f, -0.7f, 0.0f, 0.2f));
        PartDefinition p13 = p2.addOrReplaceChild("cape0", CubeListBuilder.create().texOffs(123, 15).addBox(-4.3f, 0.0f, -0.5f, 8.6f, 5.2f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -5.6f, 2.2f, 0.12f, 0.0f, 0.0f));
        PartDefinition p14 = p13.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(102, 15).addBox(-4.6f, 0.0f, -0.5f, 9.2f, 5.2f, 1.0f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        PartDefinition p15 = p14.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(143, 15).addBox(-4.5f, 0.0f, -0.5f, 9.0f, 5.2f, 1.0f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        p15.addOrReplaceChild("cape3", CubeListBuilder.create().texOffs(181, 15).addBox(-4.0f, 0.0f, -0.5f, 8.0f, 5.2f, 1.0f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        p0.addOrReplaceChild("tatf", CubeListBuilder.create().texOffs(155, 0).addBox(-3.2f, 0.0f, -0.4f, 6.4f, 8.4f, 0.8f),
                PartPose.offsetAndRotation(0.0f, 0.8f, -1.6f, -0.05f, 0.0f, 0.0f));
        p0.addOrReplaceChild("tatb", CubeListBuilder.create().texOffs(170, 0).addBox(-3.2f, 0.0f, -0.4f, 6.4f, 8.4f, 0.8f),
                PartPose.offsetAndRotation(0.0f, 0.8f, 1.6f, 0.08f, 0.0f, 0.0f));
        p0.addOrReplaceChild("tats_r", CubeListBuilder.create().texOffs(59, 0).addBox(-0.4f, 0.0f, -1.9f, 0.8f, 7.6f, 3.8f),
                PartPose.offsetAndRotation(-2.8f, 0.6f, 0.0f, 0.0f, 0.0f, 0.1f));
        p0.addOrReplaceChild("tats_l", CubeListBuilder.create().texOffs(69, 0).addBox(-0.4f, 0.0f, -1.9f, 0.8f, 7.6f, 3.8f),
                PartPose.offsetAndRotation(2.8f, 0.6f, 0.0f, 0.0f, 0.0f, -0.1f));
        PartDefinition p21 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 15).addBox(-1.15f, -0.6f, -1.25f, 2.3f, 6.4f, 2.5f),
                PartPose.offset(-1.7f, 0.4f, 0.0f));
        PartDefinition p22 = p21.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(84, 15).addBox(-1.0f, -0.4f, -1.1f, 2.0f, 5.3f, 2.2f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p23 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(10, 15).addBox(-1.15f, -0.6f, -1.25f, 2.3f, 6.4f, 2.5f),
                PartPose.offset(1.7f, 0.4f, 0.0f));
        PartDefinition p24 = p23.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(93, 15).addBox(-1.0f, -0.4f, -1.1f, 2.0f, 5.3f, 2.2f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p25 = p22.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(0, 24).addBox(-1.2f, -0.5f, -1.3f, 2.4f, 2.1f, 2.6f).texOffs(20, 24).addBox(-1.4f, 0.2f, -3.4f, 2.8f, 1.4f, 2.4f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        p25.addOrReplaceChild("c_f0r", CubeListBuilder.create().texOffs(82, 24).addBox(-0.3f, -0.3f, -1.5f, 0.6f, 0.8f, 1.7f),
                PartPose.offsetAndRotation(-0.95f, 1.0f, -3.2f, 0.15f, 0.2f, 0.0f));
        p25.addOrReplaceChild("c_f1r", CubeListBuilder.create().texOffs(87, 24).addBox(-0.3f, -0.3f, -1.5f, 0.6f, 0.8f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.0f, -3.2f, 0.15f, -0.0f, 0.0f));
        p25.addOrReplaceChild("c_f2r", CubeListBuilder.create().texOffs(92, 24).addBox(-0.3f, -0.3f, -1.5f, 0.6f, 0.8f, 1.7f),
                PartPose.offsetAndRotation(0.95f, 1.0f, -3.2f, 0.15f, -0.2f, 0.0f));
        PartDefinition p29 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(135, 0).addBox(-1.1f, -1.2f, -1.2f, 2.2f, 8.2f, 2.4f),
                PartPose.offset(-4.7f, -5.0f, 0.0f));
        PartDefinition p30 = p29.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(185, 0).addBox(-0.95f, -0.4f, -1.0f, 1.9f, 8.0f, 2.0f).texOffs(219, 0).addBox(-1.4f, 0.6f, -1.5f, 2.8f, 5.4f, 3.0f),
                PartPose.offset(0.0f, 6.8f, 0.0f));
        PartDefinition p31 = p30.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(217, 15).addBox(-0.8f, 0.0f, -1.5f, 1.6f, 2.2f, 3.0f),
                PartPose.offset(0.0f, 7.4f, 0.0f));
        PartDefinition p32 = p31.addOrReplaceChild("fing0r", CubeListBuilder.create().texOffs(42, 24).addBox(-0.34f, 0.0f, -0.34f, 0.68f, 2.8f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -1.275f, -0.24f, 0.0f, -0.1f));
        p32.addOrReplaceChild("c_h0r", CubeListBuilder.create().texOffs(66, 24).addBox(-0.24f, 0.0f, -0.24f, 0.48f, 2.6f, 0.48f),
                PartPose.offsetAndRotation(0.0f, 2.6f, 0.0f, 0.0f, 0.0f, -0.22f));
        PartDefinition p34 = p31.addOrReplaceChild("fing1r", CubeListBuilder.create().texOffs(45, 24).addBox(-0.34f, 0.0f, -0.34f, 0.68f, 2.8f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -0.425f, -0.08f, 0.0f, -0.1f));
        p34.addOrReplaceChild("c_h1r", CubeListBuilder.create().texOffs(68, 24).addBox(-0.24f, 0.0f, -0.24f, 0.48f, 2.6f, 0.48f),
                PartPose.offsetAndRotation(0.0f, 2.6f, 0.0f, 0.0f, 0.0f, -0.22f));
        PartDefinition p36 = p31.addOrReplaceChild("fing2r", CubeListBuilder.create().texOffs(48, 24).addBox(-0.34f, 0.0f, -0.34f, 0.68f, 2.8f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.425f, 0.08f, 0.0f, -0.1f));
        p36.addOrReplaceChild("c_h2r", CubeListBuilder.create().texOffs(70, 24).addBox(-0.24f, 0.0f, -0.24f, 0.48f, 2.6f, 0.48f),
                PartPose.offsetAndRotation(0.0f, 2.6f, 0.0f, 0.0f, 0.0f, -0.22f));
        PartDefinition p38 = p31.addOrReplaceChild("fing3r", CubeListBuilder.create().texOffs(51, 24).addBox(-0.34f, 0.0f, -0.34f, 0.68f, 2.8f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 1.275f, 0.24f, 0.0f, -0.1f));
        p38.addOrReplaceChild("c_h3r", CubeListBuilder.create().texOffs(72, 24).addBox(-0.24f, 0.0f, -0.24f, 0.48f, 2.6f, 0.48f),
                PartPose.offsetAndRotation(0.0f, 2.6f, 0.0f, 0.0f, 0.0f, -0.22f));
        PartDefinition p40 = p24.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(10, 24).addBox(-1.2f, -0.5f, -1.3f, 2.4f, 2.1f, 2.6f).texOffs(31, 24).addBox(-1.4f, 0.2f, -3.4f, 2.8f, 1.4f, 2.4f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        p40.addOrReplaceChild("c_f0l", CubeListBuilder.create().texOffs(97, 24).addBox(-0.3f, -0.3f, -1.5f, 0.6f, 0.8f, 1.7f),
                PartPose.offsetAndRotation(-0.95f, 1.0f, -3.2f, 0.15f, 0.2f, 0.0f));
        p40.addOrReplaceChild("c_f1l", CubeListBuilder.create().texOffs(102, 24).addBox(-0.3f, -0.3f, -1.5f, 0.6f, 0.8f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.0f, -3.2f, 0.15f, -0.0f, 0.0f));
        p40.addOrReplaceChild("c_f2l", CubeListBuilder.create().texOffs(107, 24).addBox(-0.3f, -0.3f, -1.5f, 0.6f, 0.8f, 1.7f),
                PartPose.offsetAndRotation(0.95f, 1.0f, -3.2f, 0.15f, -0.2f, 0.0f));
        PartDefinition p44 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(145, 0).addBox(-1.1f, -1.2f, -1.2f, 2.2f, 8.2f, 2.4f),
                PartPose.offset(4.7f, -5.0f, 0.0f));
        PartDefinition p45 = p44.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(193, 0).addBox(-0.95f, -0.4f, -1.0f, 1.9f, 8.0f, 2.0f).texOffs(231, 0).addBox(-1.4f, 0.6f, -1.5f, 2.8f, 5.4f, 3.0f),
                PartPose.offset(0.0f, 6.8f, 0.0f));
        PartDefinition p46 = p45.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(227, 15).addBox(-0.8f, 0.0f, -1.5f, 1.6f, 2.2f, 3.0f),
                PartPose.offset(0.0f, 7.4f, 0.0f));
        PartDefinition p47 = p46.addOrReplaceChild("fing0l", CubeListBuilder.create().texOffs(54, 24).addBox(-0.34f, 0.0f, -0.34f, 0.68f, 2.8f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -1.275f, -0.24f, 0.0f, 0.1f));
        p47.addOrReplaceChild("c_h0l", CubeListBuilder.create().texOffs(74, 24).addBox(-0.24f, 0.0f, -0.24f, 0.48f, 2.6f, 0.48f),
                PartPose.offsetAndRotation(0.0f, 2.6f, 0.0f, 0.0f, 0.0f, 0.22f));
        PartDefinition p49 = p46.addOrReplaceChild("fing1l", CubeListBuilder.create().texOffs(57, 24).addBox(-0.34f, 0.0f, -0.34f, 0.68f, 2.8f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -0.425f, -0.08f, 0.0f, 0.1f));
        p49.addOrReplaceChild("c_h1l", CubeListBuilder.create().texOffs(76, 24).addBox(-0.24f, 0.0f, -0.24f, 0.48f, 2.6f, 0.48f),
                PartPose.offsetAndRotation(0.0f, 2.6f, 0.0f, 0.0f, 0.0f, 0.22f));
        PartDefinition p51 = p46.addOrReplaceChild("fing2l", CubeListBuilder.create().texOffs(60, 24).addBox(-0.34f, 0.0f, -0.34f, 0.68f, 2.8f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.425f, 0.08f, 0.0f, 0.1f));
        p51.addOrReplaceChild("c_h2l", CubeListBuilder.create().texOffs(78, 24).addBox(-0.24f, 0.0f, -0.24f, 0.48f, 2.6f, 0.48f),
                PartPose.offsetAndRotation(0.0f, 2.6f, 0.0f, 0.0f, 0.0f, 0.22f));
        PartDefinition p53 = p46.addOrReplaceChild("fing3l", CubeListBuilder.create().texOffs(63, 24).addBox(-0.34f, 0.0f, -0.34f, 0.68f, 2.8f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 1.275f, 0.24f, 0.0f, 0.1f));
        p53.addOrReplaceChild("c_h3l", CubeListBuilder.create().texOffs(80, 24).addBox(-0.24f, 0.0f, -0.24f, 0.48f, 2.6f, 0.48f),
                PartPose.offsetAndRotation(0.0f, 2.6f, 0.0f, 0.0f, 0.0f, 0.22f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
