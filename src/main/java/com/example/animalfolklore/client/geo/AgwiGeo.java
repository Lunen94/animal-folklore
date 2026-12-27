package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** agwi (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class AgwiGeo {
    private AgwiGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;belly=hips/waist/belly;chest=hips/waist/chest;neck0=hips/waist/chest/neck0;head=hips/waist/chest/neck0/head;jaw=hips/waist/chest/neck0/head/jaw;fire0=hips/waist/chest/neck0/head/jaw/fire0;scalp=hips/waist/chest/neck0/head/scalp;hairb0=hips/waist/chest/neck0/head/hairb0;hairb1=hips/waist/chest/neck0/head/hairb0/hairb1;hairb2=hips/waist/chest/neck0/head/hairb0/hairb1/hairb2;lockr0=hips/waist/chest/neck0/head/lockr0;ear_r=hips/waist/chest/neck0/head/ear_r;lockl0=hips/waist/chest/neck0/head/lockl0;ear_l=hips/waist/chest/neck0/head/ear_l;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;right_foot=hips/right_leg/right_shin/right_foot;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;left_foot=hips/left_leg/left_shin/left_foot;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;left_hand=hips/waist/chest/left_arm/left_fore/left_hand";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(235, 0).addBox(-2.6f, -1.4f, -1.9f, 5.2f, 2.8f, 3.8f).texOffs(89, 0).addBox(-3.1f, 0.2f, -2.4f, 6.2f, 4.0f, 4.8f),
                PartPose.offset(0.0f, 13.0f, 0.4f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(177, 0).addBox(-2.4f, -4.6f, -1.4f, 4.8f, 5.0f, 3.0f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        p1.addOrReplaceChild("belly", CubeListBuilder.create().texOffs(0, 0).addBox(-4.4f, -3.9f, -4.6f, 8.8f, 7.6f, 7.0f).texOffs(32, 0).addBox(-3.6f, -4.6f, -3.9f, 7.2f, 9.0f, 5.8f).texOffs(158, 0).addBox(-3.6f, -3.1f, -5.5f, 7.2f, 6.0f, 2.0f),
                PartPose.offset(0.0f, -1.8f, -0.8f));
        PartDefinition p3 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(111, 0).addBox(-3.3f, -4.8f, -1.9f, 6.6f, 5.0f, 3.8f),
                PartPose.offset(0.0f, -4.4f, 0.2f));
        PartDefinition p4 = p3.addOrReplaceChild("neck0", CubeListBuilder.create().texOffs(129, 15).addBox(-0.6f, -3.0f, -0.6f, 1.2f, 3.4f, 1.2f),
                PartPose.offsetAndRotation(0.0f, -4.6f, -0.2f, 0.35f, 0.0f, 0.0f));
        PartDefinition p5 = p4.addOrReplaceChild("head", CubeListBuilder.create().texOffs(58, 0).addBox(-3.1f, -6.0f, -3.2f, 6.2f, 5.0f, 6.0f).texOffs(213, 0).addBox(-2.7f, -1.2f, -3.35f, 5.4f, 1.0f, 5.4f).texOffs(19, 22).addBox(-2.3f, -0.35f, -3.2f, 4.6f, 0.8f, 0.5f),
                PartPose.offsetAndRotation(0.0f, -2.8f, 0.0f, -0.35f, 0.0f, 0.0f));
        PartDefinition p6 = p5.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(41, 15).addBox(-2.6f, 0.4f, -2.7f, 5.2f, 1.4f, 4.0f).texOffs(30, 22).addBox(-2.1f, -0.2f, -2.65f, 4.2f, 0.9f, 0.5f).texOffs(134, 15).addBox(-2.0f, 0.1f, -2.3f, 4.0f, 0.4f, 3.4f),
                PartPose.offsetAndRotation(0.0f, -0.4f, -0.6f, 0.32f, 0.0f, 0.0f));
        p6.addOrReplaceChild("fire0", CubeListBuilder.create().texOffs(215, 15).addBox(-1.5f, -3.2f, 0.0f, 3.0f, 3.6f, 0.0f).texOffs(0, 15).addBox(0.0f, -3.2f, -1.5f, 0.0f, 3.6f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 0.2f, -1.2f, 0.2f, 0.0f, 0.0f));
        p5.addOrReplaceChild("scalp", CubeListBuilder.create().texOffs(18, 15).addBox(-3.3f, -0.4f, -1.6f, 6.6f, 1.2f, 4.8f).texOffs(60, 15).addBox(-3.2f, 0.7f, 0.6f, 6.4f, 3.4f, 2.4f),
                PartPose.offset(0.0f, -6.0f, 0.0f));
        PartDefinition p9 = p5.addOrReplaceChild("hairb0", CubeListBuilder.create().texOffs(78, 15).addBox(-2.7f, 0.0f, -0.4f, 5.4f, 4.4f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -5.0f, 2.8f, 0.12f, 0.0f, 0.0f));
        PartDefinition p10 = p9.addOrReplaceChild("hairb1", CubeListBuilder.create().texOffs(91, 15).addBox(-2.4f, 0.0f, -0.4f, 4.8f, 4.4f, 0.8f),
                PartPose.offset(0.0f, 4.2f, 0.0f));
        p10.addOrReplaceChild("hairb2", CubeListBuilder.create().texOffs(103, 15).addBox(-2.1f, 0.0f, -0.4f, 4.2f, 4.4f, 0.8f),
                PartPose.offset(0.0f, 4.2f, 0.0f));
        p5.addOrReplaceChild("lockr0", CubeListBuilder.create().texOffs(207, 0).addBox(-0.35f, 0.0f, -0.9f, 0.7f, 5.6f, 2.0f),
                PartPose.offsetAndRotation(-3.0f, -5.4f, -1.2f, 0.0f, 0.0f, 0.06f));
        p5.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(221, 15).addBox(-2.6f, -0.9f, -0.3f, 2.6f, 1.8f, 0.6f),
                PartPose.offsetAndRotation(-2.9f, -3.0f, 0.2f, 0.0f, 0.6f, 0.35f));
        p5.addOrReplaceChild("lockl0", CubeListBuilder.create().texOffs(83, 0).addBox(-0.35f, 0.0f, -0.9f, 0.7f, 7.6f, 2.0f),
                PartPose.offsetAndRotation(3.0f, -5.4f, -1.2f, 0.0f, 0.0f, -0.06f));
        p5.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(228, 15).addBox(0.0f, -0.9f, -0.3f, 2.6f, 1.8f, 0.6f),
                PartPose.offsetAndRotation(2.9f, -3.0f, 0.2f, 0.0f, -0.6f, -0.35f));
        PartDefinition p16 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(193, 0).addBox(-0.75f, -0.6f, -0.85f, 1.5f, 6.0f, 1.7f),
                PartPose.offset(-1.8f, 0.4f, 0.0f));
        PartDefinition p17 = p16.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(6, 15).addBox(-0.6f, -0.4f, -0.7f, 1.2f, 4.7f, 1.4f).texOffs(169, 15).addBox(-0.95f, -0.7f, -1.0f, 1.9f, 1.4f, 2.0f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        PartDefinition p18 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(200, 0).addBox(-0.75f, -0.6f, -0.85f, 1.5f, 6.0f, 1.7f),
                PartPose.offset(1.8f, 0.4f, 0.0f));
        PartDefinition p19 = p18.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(12, 15).addBox(-0.6f, -0.4f, -0.7f, 1.2f, 4.7f, 1.4f).texOffs(177, 15).addBox(-0.95f, -0.7f, -1.0f, 1.9f, 1.4f, 2.0f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        PartDefinition p20 = p17.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(201, 15).addBox(-0.75f, -0.4f, -0.8f, 1.5f, 1.8f, 1.6f).texOffs(149, 15).addBox(-1.1f, 0.6f, -2.8f, 2.2f, 1.0f, 2.6f),
                PartPose.offset(0.0f, 4.0f, 0.0f));
        p20.addOrReplaceChild("c_f0r", CubeListBuilder.create().texOffs(40, 22).addBox(-0.25f, -0.25f, -1.1f, 0.5f, 0.6f, 1.3f),
                PartPose.offsetAndRotation(-0.75f, 1.1f, -2.6f, 0.1f, 0.2f, 0.0f));
        p20.addOrReplaceChild("c_f1r", CubeListBuilder.create().texOffs(44, 22).addBox(-0.25f, -0.25f, -1.1f, 0.5f, 0.6f, 1.3f),
                PartPose.offsetAndRotation(0.0f, 1.1f, -2.6f, 0.1f, -0.0f, 0.0f));
        p20.addOrReplaceChild("c_f2r", CubeListBuilder.create().texOffs(48, 22).addBox(-0.25f, -0.25f, -1.1f, 0.5f, 0.6f, 1.3f),
                PartPose.offsetAndRotation(0.75f, 1.1f, -2.6f, 0.1f, -0.2f, 0.0f));
        PartDefinition p24 = p3.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(132, 0).addBox(-0.75f, -1.0f, -0.8f, 1.5f, 7.2f, 1.6f),
                PartPose.offset(-3.7f, -4.0f, 0.0f));
        PartDefinition p25 = p24.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(146, 0).addBox(-0.65f, -0.3f, -0.7f, 1.3f, 7.0f, 1.4f).texOffs(185, 15).addBox(-0.9f, -0.7f, -0.95f, 1.8f, 1.4f, 1.9f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        PartDefinition p26 = p25.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(113, 15).addBox(-0.6f, 0.0f, -1.3f, 1.2f, 1.9f, 2.6f),
                PartPose.offset(0.0f, 6.5f, 0.0f));
        PartDefinition p27 = p26.addOrReplaceChild("fing0r", CubeListBuilder.create().texOffs(235, 15).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 2.0f, 0.6f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -1.05f, -0.21f, 0.0f, -0.1f));
        p27.addOrReplaceChild("c_h0r", CubeListBuilder.create().texOffs(3, 22).addBox(-0.23f, 0.0f, -0.23f, 0.46f, 1.7f, 0.46f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.0f, 0.0f, 0.0f, -0.2f));
        PartDefinition p29 = p26.addOrReplaceChild("fing1r", CubeListBuilder.create().texOffs(238, 15).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 2.0f, 0.6f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.35f, -0.07f, 0.0f, -0.1f));
        p29.addOrReplaceChild("c_h1r", CubeListBuilder.create().texOffs(5, 22).addBox(-0.23f, 0.0f, -0.23f, 0.46f, 1.7f, 0.46f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.0f, 0.0f, 0.0f, -0.2f));
        PartDefinition p31 = p26.addOrReplaceChild("fing2r", CubeListBuilder.create().texOffs(241, 15).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 2.0f, 0.6f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.35f, 0.07f, 0.0f, -0.1f));
        p31.addOrReplaceChild("c_h2r", CubeListBuilder.create().texOffs(7, 22).addBox(-0.23f, 0.0f, -0.23f, 0.46f, 1.7f, 0.46f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.0f, 0.0f, 0.0f, -0.2f));
        PartDefinition p33 = p26.addOrReplaceChild("fing3r", CubeListBuilder.create().texOffs(244, 15).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 2.0f, 0.6f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 1.05f, 0.21f, 0.0f, -0.1f));
        p33.addOrReplaceChild("c_h3r", CubeListBuilder.create().texOffs(9, 22).addBox(-0.23f, 0.0f, -0.23f, 0.46f, 1.7f, 0.46f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.0f, 0.0f, 0.0f, -0.2f));
        PartDefinition p35 = p19.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(208, 15).addBox(-0.75f, -0.4f, -0.8f, 1.5f, 1.8f, 1.6f).texOffs(159, 15).addBox(-1.1f, 0.6f, -2.8f, 2.2f, 1.0f, 2.6f),
                PartPose.offset(0.0f, 4.0f, 0.0f));
        p35.addOrReplaceChild("c_f0l", CubeListBuilder.create().texOffs(52, 22).addBox(-0.25f, -0.25f, -1.1f, 0.5f, 0.6f, 1.3f),
                PartPose.offsetAndRotation(-0.75f, 1.1f, -2.6f, 0.1f, 0.2f, 0.0f));
        p35.addOrReplaceChild("c_f1l", CubeListBuilder.create().texOffs(56, 22).addBox(-0.25f, -0.25f, -1.1f, 0.5f, 0.6f, 1.3f),
                PartPose.offsetAndRotation(0.0f, 1.1f, -2.6f, 0.1f, -0.0f, 0.0f));
        p35.addOrReplaceChild("c_f2l", CubeListBuilder.create().texOffs(60, 22).addBox(-0.25f, -0.25f, -1.1f, 0.5f, 0.6f, 1.3f),
                PartPose.offsetAndRotation(0.75f, 1.1f, -2.6f, 0.1f, -0.2f, 0.0f));
        PartDefinition p39 = p3.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(139, 0).addBox(-0.75f, -1.0f, -0.8f, 1.5f, 7.2f, 1.6f),
                PartPose.offset(3.7f, -4.0f, 0.0f));
        PartDefinition p40 = p39.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(152, 0).addBox(-0.65f, -0.3f, -0.7f, 1.3f, 7.0f, 1.4f).texOffs(193, 15).addBox(-0.9f, -0.7f, -0.95f, 1.8f, 1.4f, 1.9f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        PartDefinition p41 = p40.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(121, 15).addBox(-0.6f, 0.0f, -1.3f, 1.2f, 1.9f, 2.6f),
                PartPose.offset(0.0f, 6.5f, 0.0f));
        PartDefinition p42 = p41.addOrReplaceChild("fing0l", CubeListBuilder.create().texOffs(247, 15).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 2.0f, 0.6f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -1.05f, -0.21f, 0.0f, 0.1f));
        p42.addOrReplaceChild("c_h0l", CubeListBuilder.create().texOffs(11, 22).addBox(-0.23f, 0.0f, -0.23f, 0.46f, 1.7f, 0.46f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.0f, 0.0f, 0.0f, 0.2f));
        PartDefinition p44 = p41.addOrReplaceChild("fing1l", CubeListBuilder.create().texOffs(250, 15).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 2.0f, 0.6f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.35f, -0.07f, 0.0f, 0.1f));
        p44.addOrReplaceChild("c_h1l", CubeListBuilder.create().texOffs(13, 22).addBox(-0.23f, 0.0f, -0.23f, 0.46f, 1.7f, 0.46f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.0f, 0.0f, 0.0f, 0.2f));
        PartDefinition p46 = p41.addOrReplaceChild("fing2l", CubeListBuilder.create().texOffs(253, 15).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 2.0f, 0.6f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.35f, 0.07f, 0.0f, 0.1f));
        p46.addOrReplaceChild("c_h2l", CubeListBuilder.create().texOffs(15, 22).addBox(-0.23f, 0.0f, -0.23f, 0.46f, 1.7f, 0.46f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.0f, 0.0f, 0.0f, 0.2f));
        PartDefinition p48 = p41.addOrReplaceChild("fing3l", CubeListBuilder.create().texOffs(0, 22).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 2.0f, 0.6f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 1.05f, 0.21f, 0.0f, 0.1f));
        p48.addOrReplaceChild("c_h3l", CubeListBuilder.create().texOffs(17, 22).addBox(-0.23f, 0.0f, -0.23f, 0.46f, 1.7f, 0.46f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.0f, 0.0f, 0.0f, 0.2f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
