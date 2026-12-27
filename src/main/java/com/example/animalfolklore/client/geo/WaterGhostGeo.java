package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** water_ghost (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class WaterGhostGeo {
    private WaterGhostGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;git_r=hips/waist/chest/git_r;git_l=hips/waist/chest/git_l;rib0=hips/waist/chest/rib0;rib1=hips/waist/chest/rib0/rib1;head=hips/waist/chest/head;scalp=hips/waist/chest/head/scalp;lock0_r=hips/waist/chest/head/lock0_r;lock1_r=hips/waist/chest/head/lock0_r/lock1_r;side0_r=hips/waist/chest/head/side0_r;side1_r=hips/waist/chest/head/side0_r/side1_r;lock0_l=hips/waist/chest/head/lock0_l;lock1_l=hips/waist/chest/head/lock0_l/lock1_l;side0_l=hips/waist/chest/head/side0_l;side1_l=hips/waist/chest/head/side0_l/side1_l;strand=hips/waist/chest/head/strand;hairb0=hips/waist/chest/head/hairb0;hairb1=hips/waist/chest/head/hairb0/hairb1;hairb2=hips/waist/chest/head/hairb0/hairb1/hairb2;hairb3=hips/waist/chest/head/hairb0/hairb1/hairb2/hairb3;weedh=hips/waist/chest/head/weedh;skirtf0=hips/skirtf0;skirtf1=hips/skirtf0/skirtf1;skirtb0=hips/skirtb0;skirtb1=hips/skirtb0/skirtb1;skirts0_r=hips/skirts0_r;skirts1_r=hips/skirts0_r/skirts1_r;skirts0_l=hips/skirts0_l;skirts1_l=hips/skirts0_l/skirts1_l;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;right_foot=hips/right_leg/right_shin/right_foot;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;sleeve_r=hips/waist/chest/right_arm/right_fore/sleeve_r;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;left_foot=hips/left_leg/left_shin/left_foot;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;sleeve_l=hips/waist/chest/left_arm/left_fore/sleeve_l;left_hand=hips/waist/chest/left_arm/left_fore/left_hand";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(135, 15).addBox(-3.4f, -1.6f, -2.1f, 6.8f, 3.0f, 4.2f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(0, 15).addBox(-3.3f, -4.2f, -1.9f, 6.6f, 4.8f, 3.8f).texOffs(65, 24).addBox(-3.6f, -4.6f, -2.2f, 7.2f, 1.3f, 4.4f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(78, 0).addBox(-3.9f, -6.0f, -2.1f, 7.8f, 6.4f, 4.2f),
                PartPose.offset(0.0f, -3.8f, 0.0f));
        p2.addOrReplaceChild("git_r", CubeListBuilder.create().texOffs(57, 24).addBox(-0.65f, -2.6f, -0.2f, 1.3f, 6.0f, 0.5f),
                PartPose.offsetAndRotation(-1.4f, -4.0f, -2.3f, 0.0f, 0.0f, -0.42f));
        p2.addOrReplaceChild("git_l", CubeListBuilder.create().texOffs(61, 24).addBox(-0.65f, -2.6f, -0.2f, 1.3f, 6.0f, 0.5f),
                PartPose.offsetAndRotation(1.4f, -4.0f, -2.3f, 0.0f, 0.0f, 0.42f));
        PartDefinition p5 = p2.addOrReplaceChild("rib0", CubeListBuilder.create().texOffs(89, 24).addBox(-0.55f, 0.0f, -0.15f, 1.1f, 5.0f, 0.3f),
                PartPose.offsetAndRotation(0.9f, -1.2f, -2.5f, -0.05f, 0.0f, 0.1f));
        p5.addOrReplaceChild("rib1", CubeListBuilder.create().texOffs(92, 24).addBox(-0.55f, 0.0f, -0.13f, 1.1f, 5.4f, 0.26f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p7 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(95, 24).addBox(-1.3f, -0.8f, -1.2f, 2.6f, 2.0f, 2.4f).texOffs(0, 0).addBox(-3.6f, -8.0f, -3.4f, 7.2f, 8.0f, 6.8f),
                PartPose.offset(0.0f, -5.8f, -0.4f));
        p7.addOrReplaceChild("scalp", CubeListBuilder.create().texOffs(173, 0).addBox(-3.95f, -0.6f, -3.6f, 7.9f, 1.8f, 7.5f).texOffs(102, 0).addBox(-3.9f, 1.0f, 0.2f, 7.8f, 7.2f, 3.7f),
                PartPose.offset(0.0f, -8.0f, 0.0f));
        PartDefinition p9 = p7.addOrReplaceChild("lock0_r", CubeListBuilder.create().texOffs(97, 15).addBox(-3.9f, 0.0f, -0.45f, 3.1f, 8.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -7.8f, -3.55f, -0.04f, 0.0f, 0.0f));
        p9.addOrReplaceChild("lock1_r", CubeListBuilder.create().texOffs(105, 15).addBox(-3.7f, 0.0f, -0.4f, 2.7f, 7.6f, 0.8f),
                PartPose.offsetAndRotation(0.0f, 7.8f, 0.0f, 0.05f, 0.0f, 0.0f));
        PartDefinition p11 = p7.addOrReplaceChild("side0_r", CubeListBuilder.create().texOffs(28, 0).addBox(-0.45f, 0.0f, -2.6f, 0.9f, 8.4f, 5.6f),
                PartPose.offsetAndRotation(-3.7f, -7.4f, -0.6f, 0.0f, 0.0f, 0.05f));
        p11.addOrReplaceChild("side1_r", CubeListBuilder.create().texOffs(151, 0).addBox(-0.4f, 0.0f, -2.0f, 0.8f, 6.0f, 4.4f),
                PartPose.offsetAndRotation(0.0f, 8.2f, 0.2f, 0.0f, 0.0f, 0.03f));
        PartDefinition p13 = p7.addOrReplaceChild("lock0_l", CubeListBuilder.create().texOffs(126, 15).addBox(1.9f, 0.0f, -0.45f, 2.0f, 8.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -7.8f, -3.55f, -0.04f, 0.0f, 0.0f));
        p13.addOrReplaceChild("lock1_l", CubeListBuilder.create().texOffs(52, 24).addBox(2.1f, 0.0f, -0.4f, 1.6f, 5.6f, 0.8f),
                PartPose.offsetAndRotation(0.0f, 7.8f, 0.0f, 0.05f, 0.0f, 0.0f));
        PartDefinition p15 = p7.addOrReplaceChild("side0_l", CubeListBuilder.create().texOffs(41, 0).addBox(-0.45f, 0.0f, -2.6f, 0.9f, 8.4f, 5.6f),
                PartPose.offsetAndRotation(3.7f, -7.4f, -0.6f, 0.0f, 0.0f, -0.05f));
        p15.addOrReplaceChild("side1_l", CubeListBuilder.create().texOffs(162, 0).addBox(-0.4f, 0.0f, -2.0f, 0.8f, 6.0f, 4.4f),
                PartPose.offsetAndRotation(0.0f, 8.2f, 0.2f, 0.0f, 0.0f, -0.03f));
        p7.addOrReplaceChild("strand", CubeListBuilder.create().texOffs(132, 15).addBox(-0.35f, 0.0f, -0.25f, 0.7f, 8.6f, 0.4f),
                PartPose.offsetAndRotation(0.7f, -7.8f, -3.75f, -0.03f, 0.0f, -0.03f));
        PartDefinition p18 = p7.addOrReplaceChild("hairb0", CubeListBuilder.create().texOffs(204, 0).addBox(-3.9f, 0.0f, -0.6f, 7.8f, 8.2f, 1.2f),
                PartPose.offsetAndRotation(0.0f, -7.6f, 3.5f, 0.1f, 0.0f, 0.0f));
        PartDefinition p19 = p18.addOrReplaceChild("hairb1", CubeListBuilder.create().texOffs(157, 15).addBox(-3.8f, 0.0f, -0.6f, 7.6f, 6.2f, 1.2f),
                PartPose.offset(0.0f, 8.0f, 0.0f));
        PartDefinition p20 = p19.addOrReplaceChild("hairb2", CubeListBuilder.create().texOffs(209, 15).addBox(-3.4f, 0.0f, -0.6f, 6.8f, 6.2f, 1.2f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        p20.addOrReplaceChild("hairb3", CubeListBuilder.create().texOffs(38, 24).addBox(-2.8f, 0.0f, -0.6f, 5.6f, 5.2f, 1.2f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        p7.addOrReplaceChild("weedh", CubeListBuilder.create().texOffs(105, 24).addBox(-0.5f, -0.5f, -1.2f, 1.0f, 0.8f, 3.6f).texOffs(189, 24).addBox(-1.9f, -0.2f, 0.6f, 1.7f, 0.4f, 0.8f).texOffs(241, 15).addBox(-2.2f, 0.0f, 0.6f, 0.5f, 6.4f, 0.7f),
                PartPose.offsetAndRotation(-2.2f, -8.2f, 1.0f, 0.0f, 0.0f, 0.1f));
        PartDefinition p23 = p0.addOrReplaceChild("skirtf0", CubeListBuilder.create().texOffs(175, 15).addBox(-3.7f, 0.0f, -0.4f, 7.4f, 6.6f, 0.9f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, -0.05f, 0.0f, 0.0f));
        p23.addOrReplaceChild("skirtf1", CubeListBuilder.create().texOffs(0, 24).addBox(-4.1f, 0.0f, -0.4f, 8.2f, 5.4f, 0.9f),
                PartPose.offset(0.0f, 6.4f, 0.0f));
        PartDefinition p25 = p0.addOrReplaceChild("skirtb0", CubeListBuilder.create().texOffs(192, 15).addBox(-3.7f, 0.0f, -0.4f, 7.4f, 6.6f, 0.9f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.0f, 0.1f, 0.0f, 0.0f));
        p25.addOrReplaceChild("skirtb1", CubeListBuilder.create().texOffs(19, 24).addBox(-4.1f, 0.0f, -0.4f, 8.2f, 5.4f, 0.9f),
                PartPose.offset(0.0f, 6.4f, 0.0f));
        PartDefinition p27 = p0.addOrReplaceChild("skirts0_r", CubeListBuilder.create().texOffs(54, 0).addBox(-0.45f, 0.0f, -2.3f, 0.9f, 6.6f, 4.8f),
                PartPose.offsetAndRotation(-3.3f, 0.0f, 0.0f, 0.0f, 0.0f, 0.1f));
        p27.addOrReplaceChild("skirts1_r", CubeListBuilder.create().texOffs(125, 0).addBox(-0.4f, 0.0f, -2.6f, 0.8f, 5.0f, 5.4f),
                PartPose.offsetAndRotation(0.0f, 6.4f, 0.0f, 0.0f, 0.0f, 0.02f));
        PartDefinition p29 = p0.addOrReplaceChild("skirts0_l", CubeListBuilder.create().texOffs(66, 0).addBox(-0.45f, 0.0f, -2.3f, 0.9f, 6.6f, 4.8f),
                PartPose.offsetAndRotation(3.3f, 0.0f, 0.0f, 0.0f, 0.0f, -0.1f));
        p29.addOrReplaceChild("skirts1_l", CubeListBuilder.create().texOffs(138, 0).addBox(-0.4f, 0.0f, -2.6f, 0.8f, 5.0f, 5.4f),
                PartPose.offsetAndRotation(0.0f, 6.4f, 0.0f, 0.0f, 0.0f, -0.02f));
        PartDefinition p31 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(77, 15).addBox(-1.1f, -0.6f, -1.2f, 2.2f, 6.4f, 2.4f),
                PartPose.offset(-1.6f, 0.4f, 0.0f));
        PartDefinition p32 = p31.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(225, 15).addBox(-0.95f, -0.4f, -1.05f, 1.9f, 5.3f, 2.1f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p33 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(87, 15).addBox(-1.1f, -0.6f, -1.2f, 2.2f, 6.4f, 2.4f),
                PartPose.offset(1.6f, 0.4f, 0.0f));
        PartDefinition p34 = p33.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(233, 15).addBox(-0.95f, -0.4f, -1.05f, 1.9f, 5.3f, 2.1f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p32.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(115, 24).addBox(-1.05f, -0.4f, -1.1f, 2.1f, 2.0f, 2.3f).texOffs(147, 24).addBox(-1.1f, 0.5f, -3.0f, 2.2f, 1.1f, 2.2f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p36 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(222, 0).addBox(-1.5f, -1.3f, -1.6f, 3.0f, 6.6f, 3.2f),
                PartPose.offset(-4.5f, -4.8f, 0.0f));
        PartDefinition p37 = p36.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(112, 15).addBox(-0.8f, 0.0f, -0.85f, 1.6f, 6.6f, 1.7f).texOffs(21, 15).addBox(-1.8f, -0.5f, -1.9f, 3.6f, 5.0f, 3.8f),
                PartPose.offset(0.0f, 4.9f, 0.0f));
        p37.addOrReplaceChild("sleeve_r", CubeListBuilder.create().texOffs(51, 15).addBox(-1.75f, 0.0f, -0.8f, 3.5f, 6.0f, 3.0f),
                PartPose.offset(0.0f, 3.0f, 0.6f));
        PartDefinition p39 = p37.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(133, 24).addBox(-0.6f, 0.0f, -1.1f, 1.2f, 2.0f, 2.2f),
                PartPose.offset(0.0f, 6.1f, 0.0f));
        PartDefinition p40 = p39.addOrReplaceChild("fing0r", CubeListBuilder.create().texOffs(165, 24).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 2.2f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.8f, -0.9f, -0.15f, 0.0f, -0.06f));
        p40.addOrReplaceChild("c_h0r", CubeListBuilder.create().texOffs(194, 24).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.5f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p42 = p39.addOrReplaceChild("fing1r", CubeListBuilder.create().texOffs(168, 24).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 2.2f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.8f, -0.3f, -0.05f, 0.0f, -0.06f));
        p42.addOrReplaceChild("c_h1r", CubeListBuilder.create().texOffs(196, 24).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.5f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p44 = p39.addOrReplaceChild("fing2r", CubeListBuilder.create().texOffs(171, 24).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 2.2f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.3f, 0.05f, 0.0f, -0.06f));
        p44.addOrReplaceChild("c_h2r", CubeListBuilder.create().texOffs(198, 24).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.5f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p46 = p39.addOrReplaceChild("fing3r", CubeListBuilder.create().texOffs(174, 24).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 2.2f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.9f, 0.15f, 0.0f, -0.06f));
        p46.addOrReplaceChild("c_h3r", CubeListBuilder.create().texOffs(200, 24).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.5f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.0f, 0.0f, 0.0f, -0.12f));
        p34.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(124, 24).addBox(-1.05f, -0.4f, -1.1f, 2.1f, 2.0f, 2.3f).texOffs(156, 24).addBox(-1.1f, 0.5f, -3.0f, 2.2f, 1.1f, 2.2f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p49 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(235, 0).addBox(-1.5f, -1.3f, -1.6f, 3.0f, 6.6f, 3.2f),
                PartPose.offset(4.5f, -4.8f, 0.0f));
        PartDefinition p50 = p49.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(119, 15).addBox(-0.8f, 0.0f, -0.85f, 1.6f, 6.6f, 1.7f).texOffs(36, 15).addBox(-1.8f, -0.5f, -1.9f, 3.6f, 5.0f, 3.8f),
                PartPose.offset(0.0f, 4.9f, 0.0f));
        p50.addOrReplaceChild("sleeve_l", CubeListBuilder.create().texOffs(64, 15).addBox(-1.75f, 0.0f, -0.8f, 3.5f, 6.0f, 3.0f),
                PartPose.offset(0.0f, 3.0f, 0.6f));
        PartDefinition p52 = p50.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(140, 24).addBox(-0.6f, 0.0f, -1.1f, 1.2f, 2.0f, 2.2f),
                PartPose.offset(0.0f, 6.1f, 0.0f));
        PartDefinition p53 = p52.addOrReplaceChild("fing0l", CubeListBuilder.create().texOffs(177, 24).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 2.2f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.8f, -0.9f, -0.15f, 0.0f, 0.06f));
        p53.addOrReplaceChild("c_h0l", CubeListBuilder.create().texOffs(202, 24).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.5f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p55 = p52.addOrReplaceChild("fing1l", CubeListBuilder.create().texOffs(180, 24).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 2.2f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.8f, -0.3f, -0.05f, 0.0f, 0.06f));
        p55.addOrReplaceChild("c_h1l", CubeListBuilder.create().texOffs(204, 24).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.5f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p57 = p52.addOrReplaceChild("fing2l", CubeListBuilder.create().texOffs(183, 24).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 2.2f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.3f, 0.05f, 0.0f, 0.06f));
        p57.addOrReplaceChild("c_h2l", CubeListBuilder.create().texOffs(206, 24).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.5f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p59 = p52.addOrReplaceChild("fing3l", CubeListBuilder.create().texOffs(186, 24).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 2.2f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.9f, 0.15f, 0.0f, 0.06f));
        p59.addOrReplaceChild("c_h3l", CubeListBuilder.create().texOffs(208, 24).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.5f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.0f, 0.0f, 0.0f, 0.12f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
