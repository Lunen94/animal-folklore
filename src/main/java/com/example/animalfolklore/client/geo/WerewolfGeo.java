package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** werewolf (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class WerewolfGeo {
    private WerewolfGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;shirt=hips/waist/chest/shirt;mane=hips/waist/chest/mane;neck=hips/waist/chest/neck;head=hips/waist/chest/neck/head;jaw=hips/waist/chest/neck/head/jaw;tongue=hips/waist/chest/neck/head/jaw/tongue;ear_r=hips/waist/chest/neck/head/ear_r;eye_r=hips/waist/chest/neck/head/eye_r;cheek_r=hips/waist/chest/neck/head/cheek_r;ear_l=hips/waist/chest/neck/head/ear_l;eye_l=hips/waist/chest/neck/head/eye_l;cheek_l=hips/waist/chest/neck/head/cheek_l;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;right_foot=hips/right_leg/right_shin/right_foot;hock_r=hips/right_leg/right_shin/right_foot/hock_r;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;left_foot=hips/left_leg/left_shin/left_foot;hock_l=hips/left_leg/left_shin/left_foot/hock_l;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;left_hand=hips/waist/chest/left_arm/left_fore/left_hand;tail0=hips/tail0;tail1=hips/tail0/tail1;tail2=hips/tail0/tail1/tail2";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(0, 15).addBox(-3.7f, -1.8f, -2.5f, 7.4f, 3.6f, 5.0f).texOffs(0, 24).addBox(-4.0f, -2.0f, -2.8f, 8.0f, 1.1f, 5.6f).texOffs(149, 31).addBox(-0.9f, -2.3f, -3.2f, 1.8f, 1.7f, 0.7f),
                PartPose.offset(0.0f, 11.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(156, 0).addBox(-3.4f, -4.2f, -2.3f, 6.8f, 5.0f, 4.6f).texOffs(210, 24).addBox(-2.4f, -4.2f, -2.6f, 4.8f, 4.8f, 0.8f),
                PartPose.offset(0.0f, -1.2f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(0, 0).addBox(-5.4f, -7.4f, -3.3f, 10.8f, 7.8f, 6.6f).texOffs(169, 15).addBox(-3.4f, -6.4f, -3.8f, 6.8f, 6.4f, 1.2f).texOffs(25, 15).addBox(-4.6f, -7.9f, 1.6f, 9.2f, 5.4f, 2.8f),
                PartPose.offset(0.0f, -3.8f, 0.0f));
        p2.addOrReplaceChild("shirt", CubeListBuilder.create().texOffs(35, 0).addBox(-5.7f, 0.0f, -3.6f, 3.2f, 6.8f, 7.2f).texOffs(56, 0).addBox(3.2f, 0.0f, -3.6f, 2.5f, 4.6f, 7.2f),
                PartPose.offset(0.0f, -7.2f, 0.0f));
        p2.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(108, 0).addBox(-3.9f, -2.6f, -2.6f, 7.8f, 5.6f, 5.0f).texOffs(132, 15).addBox(-3.0f, -2.9f, 0.4f, 6.0f, 4.6f, 3.2f).texOffs(113, 15).addBox(0.0f, -4.4f, 0.0f, 0.0f, 4.0f, 4.4f),
                PartPose.offsetAndRotation(0.0f, -7.0f, 0.6f, 0.1f, 0.0f, 0.0f));
        PartDefinition p5 = p2.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(179, 0).addBox(-2.3f, -4.0f, -2.2f, 4.6f, 5.4f, 4.4f).texOffs(49, 31).addBox(-1.7f, -2.8f, -2.7f, 3.4f, 4.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -6.4f, -1.4f, 0.45f, 0.0f, 0.0f));
        PartDefinition p6 = p5.addOrReplaceChild("head", CubeListBuilder.create().texOffs(134, 0).addBox(-3.0f, -3.6f, -3.6f, 6.0f, 5.2f, 5.0f).texOffs(128, 24).addBox(-2.2f, -1.6f, -5.6f, 4.4f, 3.0f, 2.6f).texOffs(28, 24).addBox(-1.5f, -1.2f, -8.8f, 3.0f, 2.3f, 3.8f).texOffs(24, 31).addBox(-1.1f, -1.7f, -8.2f, 2.2f, 0.8f, 4.2f).texOffs(206, 31).addBox(-0.8f, -1.6f, -9.2f, 1.6f, 1.1f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -3.6f, -0.6f, -0.45f, 0.0f, 0.0f));
        PartDefinition p7 = p6.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(151, 15).addBox(-1.3f, 0.0f, -5.4f, 2.6f, 1.2f, 6.0f).texOffs(142, 24).addBox(-1.0f, -0.15f, -5.0f, 2.0f, 0.3f, 4.8f).texOffs(37, 31).addBox(-1.5f, 0.9f, -2.0f, 3.0f, 1.6f, 2.6f),
                PartPose.offsetAndRotation(0.0f, 1.1f, -3.0f, 0.08f, 0.0f, 0.0f));
        p7.addOrReplaceChild("tongue", CubeListBuilder.create().texOffs(72, 31).addBox(-0.6f, -0.15f, -2.6f, 1.2f, 0.4f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -0.2f, -3.0f, 0.05f, 0.0f, 0.0f));
        p6.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(58, 31).addBox(-1.1f, -3.2f, -0.45f, 2.2f, 3.6f, 1.0f).texOffs(211, 31).addBox(-0.7f, -4.2f, -0.35f, 1.4f, 1.2f, 0.8f).texOffs(81, 31).addBox(-0.65f, -2.8f, -0.65f, 1.3f, 2.8f, 0.3f),
                PartPose.offsetAndRotation(-2.1f, -3.2f, 0.2f, -0.15f, 0.3f, -0.22f));
        p6.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(216, 31).addBox(-0.85f, -0.45f, -0.25f, 1.7f, 0.95f, 0.5f).texOffs(192, 31).addBox(-1.2f, -1.0f, -0.4f, 2.4f, 0.7f, 0.9f),
                PartPose.offsetAndRotation(-1.75f, -1.6f, -3.7f, 0.0f, 0.25f, 0.3f));
        p6.addOrReplaceChild("cheek_r", CubeListBuilder.create().texOffs(217, 15).addBox(-0.35f, -1.8f, -0.6f, 0.7f, 4.8f, 3.0f),
                PartPose.offsetAndRotation(-2.9f, -0.6f, -1.4f, 0.0f, 0.6f, -0.1f));
        p6.addOrReplaceChild("fang0_r", CubeListBuilder.create().texOffs(186, 31).addBox(-0.27f, 0.0f, -0.27f, 0.54f, 1.9f, 0.54f),
                PartPose.offset(-1.05f, 0.9f, -8.2f));
        p6.addOrReplaceChild("fang1_r", CubeListBuilder.create().texOffs(231, 31).addBox(-0.27f, 0.0f, -0.27f, 0.54f, 1.1f, 0.54f),
                PartPose.offset(-1.3f, 0.9f, -6.6f));
        p6.addOrReplaceChild("fang2_r", CubeListBuilder.create().texOffs(234, 31).addBox(-0.27f, 0.0f, -0.27f, 0.54f, 1.0f, 0.54f),
                PartPose.offset(-1.3f, 0.9f, -5.4f));
        p7.addOrReplaceChild("lfang_r", CubeListBuilder.create().texOffs(243, 31).addBox(-0.24f, -1.4f, -0.24f, 0.48f, 1.5f, 0.48f),
                PartPose.offset(-0.95f, 0.1f, -4.8f));
        p6.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(65, 31).addBox(-1.1f, -3.2f, -0.45f, 2.2f, 3.6f, 1.0f).texOffs(221, 31).addBox(-0.7f, -4.2f, -0.35f, 1.4f, 1.2f, 0.8f).texOffs(85, 31).addBox(-0.65f, -2.8f, -0.65f, 1.3f, 2.8f, 0.3f),
                PartPose.offsetAndRotation(2.1f, -3.2f, 0.2f, -0.15f, -0.3f, 0.22f));
        p6.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(226, 31).addBox(-0.85f, -0.45f, -0.25f, 1.7f, 0.95f, 0.5f).texOffs(199, 31).addBox(-1.2f, -1.0f, -0.4f, 2.4f, 0.7f, 0.9f),
                PartPose.offsetAndRotation(1.75f, -1.6f, -3.7f, 0.0f, -0.25f, -0.3f));
        p6.addOrReplaceChild("cheek_l", CubeListBuilder.create().texOffs(225, 15).addBox(-0.35f, -1.8f, -0.6f, 0.7f, 4.8f, 3.0f),
                PartPose.offsetAndRotation(2.9f, -0.6f, -1.4f, 0.0f, -0.6f, 0.1f));
        p6.addOrReplaceChild("fang0_l", CubeListBuilder.create().texOffs(189, 31).addBox(-0.27f, 0.0f, -0.27f, 0.54f, 1.9f, 0.54f),
                PartPose.offset(1.05f, 0.9f, -8.2f));
        p6.addOrReplaceChild("fang1_l", CubeListBuilder.create().texOffs(237, 31).addBox(-0.27f, 0.0f, -0.27f, 0.54f, 1.1f, 0.54f),
                PartPose.offset(1.3f, 0.9f, -6.6f));
        p6.addOrReplaceChild("fang2_l", CubeListBuilder.create().texOffs(240, 31).addBox(-0.27f, 0.0f, -0.27f, 0.54f, 1.0f, 0.54f),
                PartPose.offset(1.3f, 0.9f, -5.4f));
        p7.addOrReplaceChild("lfang_l", CubeListBuilder.create().texOffs(245, 31).addBox(-0.24f, -1.4f, -0.24f, 0.48f, 1.5f, 0.48f),
                PartPose.offset(0.95f, 0.1f, -4.8f));
        PartDefinition p23 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(197, 0).addBox(-1.75f, -0.6f, -1.85f, 3.5f, 5.6f, 3.7f).texOffs(156, 24).addBox(-1.6f, 2.6f, -1.7f, 3.2f, 2.6f, 3.4f),
                PartPose.offset(-2.4f, 0.4f, 0.0f));
        PartDefinition p24 = p23.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(85, 15).addBox(-1.6f, -0.4f, -1.7f, 3.2f, 4.9f, 3.4f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p25 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(212, 0).addBox(-1.75f, -0.6f, -1.85f, 3.5f, 5.6f, 3.7f).texOffs(170, 24).addBox(-1.6f, 2.6f, -1.7f, 3.2f, 2.6f, 3.4f),
                PartPose.offset(2.4f, 0.4f, 0.0f));
        PartDefinition p26 = p25.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(99, 15).addBox(-1.6f, -0.4f, -1.7f, 3.2f, 4.9f, 3.4f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p27 = p24.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(98, 24).addBox(-1.6f, 2.3f, -4.2f, 3.2f, 1.5f, 4.0f),
                PartPose.offset(0.0f, 4.2f, 0.0f));
        p27.addOrReplaceChild("hock_r", CubeListBuilder.create().texOffs(56, 24).addBox(-1.1f, -0.8f, -1.1f, 2.2f, 4.4f, 2.2f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, -0.55f, 0.0f, 0.0f));
        p27.addOrReplaceChild("c_f0r", CubeListBuilder.create().texOffs(113, 31).addBox(-0.38f, -0.4f, -1.7f, 0.76f, 0.9f, 1.9f),
                PartPose.offsetAndRotation(-1.05f, 3.1f, -4.0f, 0.2f, 0.15f, 0.0f));
        p27.addOrReplaceChild("c_f1r", CubeListBuilder.create().texOffs(119, 31).addBox(-0.38f, -0.4f, -1.7f, 0.76f, 0.9f, 1.9f),
                PartPose.offsetAndRotation(0.0f, 3.1f, -4.0f, 0.2f, -0.0f, 0.0f));
        p27.addOrReplaceChild("c_f2r", CubeListBuilder.create().texOffs(125, 31).addBox(-0.38f, -0.4f, -1.7f, 0.76f, 0.9f, 1.9f),
                PartPose.offsetAndRotation(1.05f, 3.1f, -4.0f, 0.2f, -0.15f, 0.0f));
        PartDefinition p32 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(76, 0).addBox(-1.8f, -1.8f, -2.0f, 3.6f, 8.0f, 4.0f).texOffs(49, 15).addBox(-2.1f, -2.1f, -2.3f, 4.2f, 4.0f, 4.6f),
                PartPose.offset(-6.2f, -5.4f, 0.0f));
        PartDefinition p33 = p32.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(227, 0).addBox(-1.5f, -0.6f, -1.7f, 3.0f, 6.4f, 3.4f).texOffs(122, 15).addBox(0.0f, 0.0f, 1.4f, 0.0f, 6.0f, 2.4f).texOffs(185, 15).addBox(-1.9f, 1.0f, -2.0f, 3.8f, 4.0f, 4.0f),
                PartPose.offset(0.0f, 5.8f, 0.0f));
        PartDefinition p34 = p33.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(222, 24).addBox(-1.2f, 0.0f, -1.8f, 2.4f, 2.4f, 3.6f).texOffs(184, 24).addBox(-1.35f, -0.4f, -1.9f, 2.7f, 1.6f, 3.8f),
                PartPose.offset(0.0f, 5.8f, 0.0f));
        PartDefinition p35 = p34.addOrReplaceChild("fing0r", CubeListBuilder.create().texOffs(154, 31).addBox(-0.44f, 0.0f, -0.42f, 0.88f, 1.9f, 0.84f),
                PartPose.offsetAndRotation(0.0f, 2.1f, -1.425f, -0.21f, 0.0f, -0.1f));
        p35.addOrReplaceChild("c_h0r", CubeListBuilder.create().texOffs(89, 31).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 2.6f, 0.64f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.0f, 0.0f, 0.0f, -0.28f));
        PartDefinition p37 = p34.addOrReplaceChild("fing1r", CubeListBuilder.create().texOffs(158, 31).addBox(-0.44f, 0.0f, -0.42f, 0.88f, 1.9f, 0.84f),
                PartPose.offsetAndRotation(0.0f, 2.1f, -0.475f, -0.07f, 0.0f, -0.1f));
        p37.addOrReplaceChild("c_h1r", CubeListBuilder.create().texOffs(92, 31).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 2.6f, 0.64f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.0f, 0.0f, 0.0f, -0.28f));
        PartDefinition p39 = p34.addOrReplaceChild("fing2r", CubeListBuilder.create().texOffs(162, 31).addBox(-0.44f, 0.0f, -0.42f, 0.88f, 1.9f, 0.84f),
                PartPose.offsetAndRotation(0.0f, 2.1f, 0.475f, 0.07f, 0.0f, -0.1f));
        p39.addOrReplaceChild("c_h2r", CubeListBuilder.create().texOffs(95, 31).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 2.6f, 0.64f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.0f, 0.0f, 0.0f, -0.28f));
        PartDefinition p41 = p34.addOrReplaceChild("fing3r", CubeListBuilder.create().texOffs(166, 31).addBox(-0.44f, 0.0f, -0.42f, 0.88f, 1.9f, 0.84f),
                PartPose.offsetAndRotation(0.0f, 2.1f, 1.425f, 0.21f, 0.0f, -0.1f));
        p41.addOrReplaceChild("c_h3r", CubeListBuilder.create().texOffs(98, 31).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 2.6f, 0.64f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.0f, 0.0f, 0.0f, -0.28f));
        PartDefinition p43 = p26.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(113, 24).addBox(-1.6f, 2.3f, -4.2f, 3.2f, 1.5f, 4.0f),
                PartPose.offset(0.0f, 4.2f, 0.0f));
        p43.addOrReplaceChild("hock_l", CubeListBuilder.create().texOffs(65, 24).addBox(-1.1f, -0.8f, -1.1f, 2.2f, 4.4f, 2.2f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, -0.55f, 0.0f, 0.0f));
        p43.addOrReplaceChild("c_f0l", CubeListBuilder.create().texOffs(131, 31).addBox(-0.38f, -0.4f, -1.7f, 0.76f, 0.9f, 1.9f),
                PartPose.offsetAndRotation(-1.05f, 3.1f, -4.0f, 0.2f, 0.15f, 0.0f));
        p43.addOrReplaceChild("c_f1l", CubeListBuilder.create().texOffs(137, 31).addBox(-0.38f, -0.4f, -1.7f, 0.76f, 0.9f, 1.9f),
                PartPose.offsetAndRotation(0.0f, 3.1f, -4.0f, 0.2f, -0.0f, 0.0f));
        p43.addOrReplaceChild("c_f2l", CubeListBuilder.create().texOffs(143, 31).addBox(-0.38f, -0.4f, -1.7f, 0.76f, 0.9f, 1.9f),
                PartPose.offsetAndRotation(1.05f, 3.1f, -4.0f, 0.2f, -0.15f, 0.0f));
        PartDefinition p48 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(92, 0).addBox(-1.8f, -1.8f, -2.0f, 3.6f, 8.0f, 4.0f).texOffs(67, 15).addBox(-2.1f, -2.1f, -2.3f, 4.2f, 4.0f, 4.6f),
                PartPose.offset(6.2f, -5.4f, 0.0f));
        PartDefinition p49 = p48.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(240, 0).addBox(-1.5f, -0.6f, -1.7f, 3.0f, 6.4f, 3.4f).texOffs(127, 15).addBox(0.0f, 0.0f, 1.4f, 0.0f, 6.0f, 2.4f).texOffs(201, 15).addBox(-1.9f, 1.0f, -2.0f, 3.8f, 4.0f, 4.0f),
                PartPose.offset(0.0f, 5.8f, 0.0f));
        PartDefinition p50 = p49.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(234, 24).addBox(-1.2f, 0.0f, -1.8f, 2.4f, 2.4f, 3.6f).texOffs(197, 24).addBox(-1.35f, -0.4f, -1.9f, 2.7f, 1.6f, 3.8f),
                PartPose.offset(0.0f, 5.8f, 0.0f));
        PartDefinition p51 = p50.addOrReplaceChild("fing0l", CubeListBuilder.create().texOffs(170, 31).addBox(-0.44f, 0.0f, -0.42f, 0.88f, 1.9f, 0.84f),
                PartPose.offsetAndRotation(0.0f, 2.1f, -1.425f, -0.21f, 0.0f, 0.1f));
        p51.addOrReplaceChild("c_h0l", CubeListBuilder.create().texOffs(101, 31).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 2.6f, 0.64f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.0f, 0.0f, 0.0f, 0.28f));
        PartDefinition p53 = p50.addOrReplaceChild("fing1l", CubeListBuilder.create().texOffs(174, 31).addBox(-0.44f, 0.0f, -0.42f, 0.88f, 1.9f, 0.84f),
                PartPose.offsetAndRotation(0.0f, 2.1f, -0.475f, -0.07f, 0.0f, 0.1f));
        p53.addOrReplaceChild("c_h1l", CubeListBuilder.create().texOffs(104, 31).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 2.6f, 0.64f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.0f, 0.0f, 0.0f, 0.28f));
        PartDefinition p55 = p50.addOrReplaceChild("fing2l", CubeListBuilder.create().texOffs(178, 31).addBox(-0.44f, 0.0f, -0.42f, 0.88f, 1.9f, 0.84f),
                PartPose.offsetAndRotation(0.0f, 2.1f, 0.475f, 0.07f, 0.0f, 0.1f));
        p55.addOrReplaceChild("c_h2l", CubeListBuilder.create().texOffs(107, 31).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 2.6f, 0.64f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.0f, 0.0f, 0.0f, 0.28f));
        PartDefinition p57 = p50.addOrReplaceChild("fing3l", CubeListBuilder.create().texOffs(182, 31).addBox(-0.44f, 0.0f, -0.42f, 0.88f, 1.9f, 0.84f),
                PartPose.offsetAndRotation(0.0f, 2.1f, 1.425f, 0.21f, 0.0f, 0.1f));
        p57.addOrReplaceChild("c_h3l", CubeListBuilder.create().texOffs(110, 31).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 2.6f, 0.64f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.0f, 0.0f, 0.0f, 0.28f));
        PartDefinition p59 = p0.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(0, 31).addBox(-0.9f, -0.9f, -0.3f, 1.8f, 1.8f, 4.0f).texOffs(74, 24).addBox(0.0f, 0.0f, 0.0f, 0.0f, 2.6f, 3.6f),
                PartPose.offsetAndRotation(0.0f, -0.4f, 2.4f, -0.8f, 0.0f, 0.0f));
        PartDefinition p60 = p59.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(42, 24).addBox(-1.3f, -1.3f, -0.3f, 2.6f, 2.6f, 4.0f).texOffs(82, 24).addBox(0.0f, 0.0f, 0.0f, 0.0f, 2.6f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.4f, -0.1f, 0.0f, 0.0f));
        p60.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(12, 31).addBox(-1.0f, -1.0f, -0.3f, 2.0f, 2.0f, 4.0f).texOffs(90, 24).addBox(0.0f, 0.0f, 0.0f, 0.0f, 2.6f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.4f, -0.1f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
