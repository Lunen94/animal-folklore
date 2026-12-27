package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** wendigo (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class WendigoGeo {
    private WendigoGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;mane_r=hips/waist/chest/mane_r;mane_l=hips/waist/chest/mane_l;cape0=hips/waist/chest/cape0;cape1=hips/waist/chest/cape0/cape1;cape2=hips/waist/chest/cape0/cape1/cape2;neck=hips/waist/chest/neck;head=hips/waist/chest/neck/head;jaw=hips/waist/chest/neck/head/jaw;eye_r=hips/waist/chest/neck/head/eye_r;ear_r=hips/waist/chest/neck/head/ear_r;eye_l=hips/waist/chest/neck/head/eye_l;ear_l=hips/waist/chest/neck/head/ear_l;rag0=hips/waist/chest/neck/head/hornA_l/hornB_l/rag0;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;right_foot=hips/right_leg/right_shin/right_foot;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;left_foot=hips/left_leg/left_shin/left_foot;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;left_hand=hips/waist/chest/left_arm/left_fore/left_hand";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(47, 13).addBox(-2.9f, -1.5f, -1.9f, 5.8f, 2.8f, 3.8f).texOffs(201, 0).addBox(-3.3f, -1.2f, -2.3f, 6.6f, 2.6f, 4.6f),
                PartPose.offset(0.0f, 7.9f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(224, 0).addBox(-2.0f, -4.4f, -1.4f, 4.0f, 5.0f, 2.8f).texOffs(221, 13).addBox(-0.6f, -4.6f, 1.1f, 1.2f, 5.0f, 0.8f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(28, 0).addBox(-4.1f, -7.0f, -2.5f, 8.2f, 7.0f, 5.0f).texOffs(196, 0).addBox(-0.7f, -7.0f, 2.2f, 1.4f, 7.2f, 0.9f).texOffs(105, 0).addBox(-5.0f, -8.0f, -3.0f, 10.0f, 3.4f, 6.2f),
                PartPose.offset(0.0f, -4.0f, 0.0f));
        p2.addOrReplaceChild("mane_r", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, 0.0f, -2.9f, 1.0f, 6.4f, 5.8f),
                PartPose.offsetAndRotation(-4.6f, -7.2f, 0.0f, 0.0f, 0.0f, 0.12f));
        p2.addOrReplaceChild("mane_l", CubeListBuilder.create().texOffs(14, 0).addBox(-0.5f, 0.0f, -2.9f, 1.0f, 6.4f, 5.8f),
                PartPose.offsetAndRotation(4.6f, -7.2f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p5 = p2.addOrReplaceChild("cape0", CubeListBuilder.create().texOffs(25, 13).addBox(-4.7f, 0.0f, -0.6f, 9.4f, 5.2f, 1.3f),
                PartPose.offsetAndRotation(0.0f, -7.0f, 3.2f, 0.1f, 0.0f, 0.0f));
        PartDefinition p6 = p5.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(67, 13).addBox(-4.3f, 0.0f, -0.6f, 8.6f, 5.2f, 1.3f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        p6.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(87, 13).addBox(-3.7f, 0.0f, -0.6f, 7.4f, 5.2f, 1.3f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        PartDefinition p8 = p2.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(167, 13).addBox(-1.3f, -3.4f, -1.3f, 2.6f, 4.4f, 2.6f).texOffs(139, 13).addBox(-2.2f, -2.6f, 0.2f, 4.4f, 4.0f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -6.6f, -0.8f, 0.5f, 0.0f, 0.0f));
        PartDefinition p9 = p8.addOrReplaceChild("head", CubeListBuilder.create().texOffs(138, 0).addBox(-2.6f, -4.4f, -3.4f, 5.2f, 4.6f, 5.0f).texOffs(123, 13).addBox(-2.1f, -3.4f, -6.4f, 4.2f, 3.0f, 3.4f).texOffs(153, 13).addBox(-1.5f, -2.8f, -9.8f, 3.0f, 2.3f, 3.8f).texOffs(103, 21).addBox(-1.2f, -2.5f, -11.0f, 2.4f, 1.8f, 1.4f).texOffs(231, 21).addBox(-0.8f, -2.7f, -11.1f, 1.6f, 1.0f, 0.8f).texOffs(105, 13).addBox(-1.6f, -0.6f, -9.6f, 3.2f, 0.7f, 5.4f),
                PartPose.offsetAndRotation(0.0f, -3.2f, -0.4f, -0.5f, 0.0f, 0.0f));
        p9.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(175, 0).addBox(-1.5f, 0.0f, -6.6f, 3.0f, 1.0f, 7.4f).texOffs(188, 13).addBox(-1.3f, -0.55f, -6.4f, 2.6f, 0.6f, 4.6f).texOffs(12, 21).addBox(-0.9f, 0.9f, -4.0f, 1.8f, 1.8f, 2.4f),
                PartPose.offsetAndRotation(0.0f, 0.1f, -3.0f, 0.12f, 0.0f, 0.0f));
        p9.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(181, 21).addBox(-1.1f, -1.0f, -0.6f, 2.2f, 1.9f, 1.0f),
                PartPose.offsetAndRotation(-2.2f, -2.6f, -4.0f, 0.0f, 0.75f, 0.0f));
        p9.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(165, 21).addBox(-3.2f, -0.8f, -0.4f, 3.2f, 1.6f, 0.8f),
                PartPose.offsetAndRotation(-2.4f, -3.6f, 0.4f, 0.0f, 0.4f, 0.1f));
        PartDefinition p13 = p9.addOrReplaceChild("hornA_r", CubeListBuilder.create().texOffs(13, 13).addBox(-0.65f, -5.6f, -0.65f, 1.3f, 6.0f, 1.3f),
                PartPose.offsetAndRotation(-1.7f, -4.2f, -0.6f, -0.35f, 0.0f, -0.75f));
        PartDefinition p14 = p13.addOrReplaceChild("hornB_r", CubeListBuilder.create().texOffs(178, 13).addBox(-0.52f, -5.4f, -0.52f, 1.04f, 5.8f, 1.04f),
                PartPose.offsetAndRotation(0.0f, -5.4f, 0.0f, 0.1f, 0.0f, 0.55f));
        PartDefinition p15 = p14.addOrReplaceChild("hornC_r", CubeListBuilder.create().texOffs(225, 13).addBox(-0.38f, -4.8f, -0.38f, 0.76f, 5.2f, 0.76f),
                PartPose.offsetAndRotation(0.0f, -5.2f, 0.0f, 0.25f, 0.0f, 0.45f));
        p13.addOrReplaceChild("tine0_r", CubeListBuilder.create().texOffs(21, 21).addBox(-0.36f, -3.4f, -0.36f, 0.72f, 3.6f, 0.72f),
                PartPose.offsetAndRotation(0.0f, -1.6f, 0.0f, 1.0f, 0.0f, 0.2f));
        p13.addOrReplaceChild("tine1_r", CubeListBuilder.create().texOffs(24, 21).addBox(-0.36f, -3.6f, -0.36f, 0.72f, 3.8f, 0.72f),
                PartPose.offsetAndRotation(0.0f, -4.6f, 0.0f, 0.7f, 0.0f, -0.5f));
        p14.addOrReplaceChild("tine2_r", CubeListBuilder.create().texOffs(27, 21).addBox(-0.36f, -3.8f, -0.36f, 0.72f, 4.0f, 0.72f),
                PartPose.offsetAndRotation(0.0f, -2.6f, 0.0f, 0.5f, 0.0f, -0.8f));
        p14.addOrReplaceChild("tine3_r", CubeListBuilder.create().texOffs(30, 21).addBox(-0.36f, -3.2f, -0.36f, 0.72f, 3.4f, 0.72f),
                PartPose.offsetAndRotation(0.0f, -4.6f, 0.0f, -0.6f, 0.0f, -0.5f));
        p15.addOrReplaceChild("tine4_r", CubeListBuilder.create().texOffs(111, 21).addBox(-0.36f, -2.8f, -0.36f, 0.72f, 3.0f, 0.72f),
                PartPose.offsetAndRotation(0.0f, -2.4f, 0.0f, 0.3f, 0.0f, -0.8f));
        p9.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(188, 21).addBox(-1.1f, -1.0f, -0.6f, 2.2f, 1.9f, 1.0f),
                PartPose.offsetAndRotation(2.2f, -2.6f, -4.0f, 0.0f, -0.75f, 0.0f));
        p9.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(173, 21).addBox(0.0f, -0.8f, -0.4f, 3.2f, 1.6f, 0.8f),
                PartPose.offsetAndRotation(2.4f, -3.6f, 0.4f, 0.0f, -0.4f, -0.1f));
        PartDefinition p23 = p9.addOrReplaceChild("hornA_l", CubeListBuilder.create().texOffs(19, 13).addBox(-0.65f, -5.6f, -0.65f, 1.3f, 6.0f, 1.3f),
                PartPose.offsetAndRotation(1.7f, -4.2f, -0.6f, -0.35f, 0.0f, 0.75f));
        PartDefinition p24 = p23.addOrReplaceChild("hornB_l", CubeListBuilder.create().texOffs(183, 13).addBox(-0.52f, -5.4f, -0.52f, 1.04f, 5.8f, 1.04f),
                PartPose.offsetAndRotation(0.0f, -5.4f, 0.0f, 0.1f, 0.0f, -0.55f));
        PartDefinition p25 = p24.addOrReplaceChild("hornC_l", CubeListBuilder.create().texOffs(229, 13).addBox(-0.38f, -4.8f, -0.38f, 0.76f, 5.2f, 0.76f),
                PartPose.offsetAndRotation(0.0f, -5.2f, 0.0f, 0.25f, 0.0f, -0.45f));
        p23.addOrReplaceChild("tine0_l", CubeListBuilder.create().texOffs(33, 21).addBox(-0.36f, -3.4f, -0.36f, 0.72f, 3.6f, 0.72f),
                PartPose.offsetAndRotation(0.0f, -1.6f, 0.0f, 1.0f, 0.0f, -0.2f));
        p23.addOrReplaceChild("tine1_l", CubeListBuilder.create().texOffs(36, 21).addBox(-0.36f, -3.6f, -0.36f, 0.72f, 3.8f, 0.72f),
                PartPose.offsetAndRotation(0.0f, -4.6f, 0.0f, 0.7f, 0.0f, 0.5f));
        p24.addOrReplaceChild("tine2_l", CubeListBuilder.create().texOffs(39, 21).addBox(-0.36f, -3.8f, -0.36f, 0.72f, 4.0f, 0.72f),
                PartPose.offsetAndRotation(0.0f, -2.6f, 0.0f, 0.5f, 0.0f, 0.8f));
        p24.addOrReplaceChild("tine3_l", CubeListBuilder.create().texOffs(42, 21).addBox(-0.36f, -3.2f, -0.36f, 0.72f, 3.4f, 0.72f),
                PartPose.offsetAndRotation(0.0f, -4.6f, 0.0f, -0.6f, 0.0f, 0.5f));
        p25.addOrReplaceChild("tine4_l", CubeListBuilder.create().texOffs(114, 21).addBox(-0.36f, -2.8f, -0.36f, 0.72f, 3.0f, 0.72f),
                PartPose.offsetAndRotation(0.0f, -2.4f, 0.0f, 0.3f, 0.0f, 0.8f));
        p24.addOrReplaceChild("rag0", CubeListBuilder.create().texOffs(233, 13).addBox(-0.1f, 0.0f, -0.6f, 0.2f, 4.4f, 1.2f),
                PartPose.offset(0.0f, -2.6f, 0.0f));
        PartDefinition p32 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(73, 0).addBox(-1.05f, -0.6f, -1.15f, 2.1f, 8.4f, 2.3f).texOffs(238, 0).addBox(-1.5f, -0.8f, -1.6f, 3.0f, 4.4f, 3.2f),
                PartPose.offset(-1.9f, 0.4f, 0.0f));
        PartDefinition p33 = p32.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(159, 0).addBox(-0.9f, -0.4f, -1.0f, 1.8f, 7.3f, 2.0f).texOffs(45, 21).addBox(-1.3f, 0.3f, -1.35f, 2.6f, 1.2f, 2.7f),
                PartPose.offset(0.0f, 7.4f, 0.0f));
        PartDefinition p34 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(82, 0).addBox(-1.05f, -0.6f, -1.15f, 2.1f, 8.4f, 2.3f).texOffs(0, 13).addBox(-1.5f, -0.8f, -1.6f, 3.0f, 4.4f, 3.2f),
                PartPose.offset(1.9f, 0.4f, 0.0f));
        PartDefinition p35 = p34.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(167, 0).addBox(-0.9f, -0.4f, -1.0f, 1.8f, 7.3f, 2.0f).texOffs(56, 21).addBox(-1.3f, 0.3f, -1.35f, 2.6f, 1.2f, 2.7f),
                PartPose.offset(0.0f, 7.4f, 0.0f));
        PartDefinition p36 = p33.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(67, 21).addBox(-1.0f, -0.5f, -1.1f, 2.0f, 1.8f, 2.2f).texOffs(236, 13).addBox(-1.3f, 0.5f, -3.4f, 2.6f, 1.2f, 3.0f),
                PartPose.offset(0.0f, 6.6f, 0.0f));
        p36.addOrReplaceChild("c_f0r", CubeListBuilder.create().texOffs(195, 21).addBox(-0.3f, -0.3f, -1.8f, 0.6f, 0.75f, 2.0f),
                PartPose.offsetAndRotation(-0.85f, 1.0f, -3.2f, 0.15f, 0.2f, 0.0f));
        p36.addOrReplaceChild("c_f1r", CubeListBuilder.create().texOffs(201, 21).addBox(-0.3f, -0.3f, -1.8f, 0.6f, 0.75f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 1.0f, -3.2f, 0.15f, -0.0f, 0.0f));
        p36.addOrReplaceChild("c_f2r", CubeListBuilder.create().texOffs(207, 21).addBox(-0.3f, -0.3f, -1.8f, 0.6f, 0.75f, 2.0f),
                PartPose.offsetAndRotation(0.85f, 1.0f, -3.2f, 0.15f, -0.2f, 0.0f));
        PartDefinition p40 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(55, 0).addBox(-1.05f, -1.2f, -1.1f, 2.1f, 9.0f, 2.2f),
                PartPose.offset(-4.7f, -5.6f, 0.0f));
        PartDefinition p41 = p40.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(91, 0).addBox(-0.85f, -0.5f, -0.9f, 1.7f, 9.2f, 1.8f).texOffs(76, 21).addBox(-1.1f, -0.7f, -1.15f, 2.2f, 1.4f, 2.3f),
                PartPose.offset(0.0f, 7.8f, 0.0f));
        PartDefinition p42 = p41.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(203, 13).addBox(-0.75f, 0.0f, -1.5f, 1.5f, 2.4f, 3.0f),
                PartPose.offset(0.0f, 8.6f, 0.0f));
        PartDefinition p43 = p42.addOrReplaceChild("fing0r", CubeListBuilder.create().texOffs(117, 21).addBox(-0.34f, 0.0f, -0.34f, 0.68f, 2.8f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.2f, -1.2f, -0.225f, 0.0f, -0.1f));
        p43.addOrReplaceChild("c_h0r", CubeListBuilder.create().texOffs(120, 21).addBox(-0.26f, 0.0f, -0.26f, 0.52f, 3.0f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 2.6f, 0.0f, 0.0f, 0.0f, -0.22f));
        PartDefinition p45 = p42.addOrReplaceChild("fing1r", CubeListBuilder.create().texOffs(123, 21).addBox(-0.34f, 0.0f, -0.34f, 0.68f, 2.8f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.2f, -0.4f, -0.075f, 0.0f, -0.1f));
        p45.addOrReplaceChild("c_h1r", CubeListBuilder.create().texOffs(126, 21).addBox(-0.26f, 0.0f, -0.26f, 0.52f, 3.0f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 2.6f, 0.0f, 0.0f, 0.0f, -0.22f));
        PartDefinition p47 = p42.addOrReplaceChild("fing2r", CubeListBuilder.create().texOffs(129, 21).addBox(-0.34f, 0.0f, -0.34f, 0.68f, 2.8f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.2f, 0.4f, 0.075f, 0.0f, -0.1f));
        p47.addOrReplaceChild("c_h2r", CubeListBuilder.create().texOffs(132, 21).addBox(-0.26f, 0.0f, -0.26f, 0.52f, 3.0f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 2.6f, 0.0f, 0.0f, 0.0f, -0.22f));
        PartDefinition p49 = p42.addOrReplaceChild("fing3r", CubeListBuilder.create().texOffs(135, 21).addBox(-0.34f, 0.0f, -0.34f, 0.68f, 2.8f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.2f, 1.2f, 0.225f, 0.0f, -0.1f));
        p49.addOrReplaceChild("c_h3r", CubeListBuilder.create().texOffs(138, 21).addBox(-0.26f, 0.0f, -0.26f, 0.52f, 3.0f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 2.6f, 0.0f, 0.0f, 0.0f, -0.22f));
        PartDefinition p51 = p35.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(85, 21).addBox(-1.0f, -0.5f, -1.1f, 2.0f, 1.8f, 2.2f).texOffs(0, 21).addBox(-1.3f, 0.5f, -3.4f, 2.6f, 1.2f, 3.0f),
                PartPose.offset(0.0f, 6.6f, 0.0f));
        p51.addOrReplaceChild("c_f0l", CubeListBuilder.create().texOffs(213, 21).addBox(-0.3f, -0.3f, -1.8f, 0.6f, 0.75f, 2.0f),
                PartPose.offsetAndRotation(-0.85f, 1.0f, -3.2f, 0.15f, 0.2f, 0.0f));
        p51.addOrReplaceChild("c_f1l", CubeListBuilder.create().texOffs(219, 21).addBox(-0.3f, -0.3f, -1.8f, 0.6f, 0.75f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 1.0f, -3.2f, 0.15f, -0.0f, 0.0f));
        p51.addOrReplaceChild("c_f2l", CubeListBuilder.create().texOffs(225, 21).addBox(-0.3f, -0.3f, -1.8f, 0.6f, 0.75f, 2.0f),
                PartPose.offsetAndRotation(0.85f, 1.0f, -3.2f, 0.15f, -0.2f, 0.0f));
        PartDefinition p55 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(64, 0).addBox(-1.05f, -1.2f, -1.1f, 2.1f, 9.0f, 2.2f),
                PartPose.offset(4.7f, -5.6f, 0.0f));
        PartDefinition p56 = p55.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(98, 0).addBox(-0.85f, -0.5f, -0.9f, 1.7f, 9.2f, 1.8f).texOffs(94, 21).addBox(-1.1f, -0.7f, -1.15f, 2.2f, 1.4f, 2.3f),
                PartPose.offset(0.0f, 7.8f, 0.0f));
        PartDefinition p57 = p56.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(212, 13).addBox(-0.75f, 0.0f, -1.5f, 1.5f, 2.4f, 3.0f),
                PartPose.offset(0.0f, 8.6f, 0.0f));
        PartDefinition p58 = p57.addOrReplaceChild("fing0l", CubeListBuilder.create().texOffs(141, 21).addBox(-0.34f, 0.0f, -0.34f, 0.68f, 2.8f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.2f, -1.2f, -0.225f, 0.0f, 0.1f));
        p58.addOrReplaceChild("c_h0l", CubeListBuilder.create().texOffs(144, 21).addBox(-0.26f, 0.0f, -0.26f, 0.52f, 3.0f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 2.6f, 0.0f, 0.0f, 0.0f, 0.22f));
        PartDefinition p60 = p57.addOrReplaceChild("fing1l", CubeListBuilder.create().texOffs(147, 21).addBox(-0.34f, 0.0f, -0.34f, 0.68f, 2.8f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.2f, -0.4f, -0.075f, 0.0f, 0.1f));
        p60.addOrReplaceChild("c_h1l", CubeListBuilder.create().texOffs(150, 21).addBox(-0.26f, 0.0f, -0.26f, 0.52f, 3.0f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 2.6f, 0.0f, 0.0f, 0.0f, 0.22f));
        PartDefinition p62 = p57.addOrReplaceChild("fing2l", CubeListBuilder.create().texOffs(153, 21).addBox(-0.34f, 0.0f, -0.34f, 0.68f, 2.8f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.2f, 0.4f, 0.075f, 0.0f, 0.1f));
        p62.addOrReplaceChild("c_h2l", CubeListBuilder.create().texOffs(156, 21).addBox(-0.26f, 0.0f, -0.26f, 0.52f, 3.0f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 2.6f, 0.0f, 0.0f, 0.0f, 0.22f));
        PartDefinition p64 = p57.addOrReplaceChild("fing3l", CubeListBuilder.create().texOffs(159, 21).addBox(-0.34f, 0.0f, -0.34f, 0.68f, 2.8f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.2f, 1.2f, 0.225f, 0.0f, 0.1f));
        p64.addOrReplaceChild("c_h3l", CubeListBuilder.create().texOffs(162, 21).addBox(-0.26f, 0.0f, -0.26f, 0.52f, 3.0f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 2.6f, 0.0f, 0.0f, 0.0f, 0.22f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
