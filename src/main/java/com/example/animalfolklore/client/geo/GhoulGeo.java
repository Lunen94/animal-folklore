package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** ghoul (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class GhoulGeo {
    private GhoulGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hyena=hyena;ghoul=ghoul;h_body=hyena/h_body;mane0=hyena/h_body/mane0;mane1=hyena/h_body/mane1;h_neck=hyena/h_body/h_neck;h_head=hyena/h_body/h_neck/h_head;h_jaw=hyena/h_body/h_neck/h_head/h_jaw;h_ear_r=hyena/h_body/h_neck/h_head/h_ear_r;h_eye_r=hyena/h_body/h_neck/h_head/h_eye_r;h_fang_r=hyena/h_body/h_neck/h_head/h_fang_r;h_lfang_r=hyena/h_body/h_neck/h_head/h_jaw/h_lfang_r;h_ear_l=hyena/h_body/h_neck/h_head/h_ear_l;h_eye_l=hyena/h_body/h_neck/h_head/h_eye_l;h_fang_l=hyena/h_body/h_neck/h_head/h_fang_l;h_lfang_l=hyena/h_body/h_neck/h_head/h_jaw/h_lfang_l;h_leg0=hyena/h_leg0;h_low0=hyena/h_leg0/h_low0;h_foot0=hyena/h_leg0/h_low0/h_foot0;h_leg1=hyena/h_leg1;h_low1=hyena/h_leg1/h_low1;h_foot1=hyena/h_leg1/h_low1/h_foot1;h_leg2=hyena/h_leg2;h_low2=hyena/h_leg2/h_low2;h_foot2=hyena/h_leg2/h_low2/h_foot2;h_leg3=hyena/h_leg3;h_low3=hyena/h_leg3/h_low3;h_foot3=hyena/h_leg3/h_low3/h_foot3;h_tail0=hyena/h_body/h_tail0;h_tail1=hyena/h_body/h_tail0/h_tail1;h_tail2=hyena/h_body/h_tail0/h_tail1/h_tail2;hips=ghoul/hips;waist=ghoul/hips/waist;chest=ghoul/hips/waist/chest;head=ghoul/hips/waist/chest/head;jaw=ghoul/hips/waist/chest/head/jaw;tongue0=ghoul/hips/waist/chest/head/jaw/tongue0;tongue1=ghoul/hips/waist/chest/head/jaw/tongue0/tongue1;scalp=ghoul/hips/waist/chest/head/scalp;lock_r=ghoul/hips/waist/chest/head/lock_r;ear_r=ghoul/hips/waist/chest/head/ear_r;lock_l=ghoul/hips/waist/chest/head/lock_l;ear_l=ghoul/hips/waist/chest/head/ear_l;hairb0=ghoul/hips/waist/chest/head/hairb0;hairb1=ghoul/hips/waist/chest/head/hairb0/hairb1;loinf=ghoul/hips/loinf;loinb=ghoul/hips/loinb;right_leg=ghoul/hips/right_leg;right_shin=ghoul/hips/right_leg/right_shin;left_leg=ghoul/hips/left_leg;left_shin=ghoul/hips/left_leg/left_shin;right_foot=ghoul/hips/right_leg/right_shin/right_foot;right_arm=ghoul/hips/waist/chest/right_arm;right_fore=ghoul/hips/waist/chest/right_arm/right_fore;rag_r=ghoul/hips/waist/chest/right_arm/right_fore/rag_r;right_hand=ghoul/hips/waist/chest/right_arm/right_fore/right_hand;left_foot=ghoul/hips/left_leg/left_shin/left_foot;left_arm=ghoul/hips/waist/chest/left_arm;left_fore=ghoul/hips/waist/chest/left_arm/left_fore;rag_l=ghoul/hips/waist/chest/left_arm/left_fore/rag_l;left_hand=ghoul/hips/waist/chest/left_arm/left_fore/left_hand";

    /** 앞·뒤 발의 {발 높이, 발이 놓이는 앞뒤 자리}. */
    public static final float[] RIG = {1.9f, -0.3f, 3.3f, 1.2f};

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hyena", CubeListBuilder.create(),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        PartDefinition p1 = root.addOrReplaceChild("ghoul", CubeListBuilder.create(),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        PartDefinition p2 = p0.addOrReplaceChild("h_body", CubeListBuilder.create().texOffs(32, 0).addBox(-3.2f, -4.6f, -6.6f, 6.4f, 8.0f, 5.4f).texOffs(82, 0).addBox(-2.9f, -3.6f, -1.8f, 5.8f, 6.6f, 5.0f).texOffs(0, 14).addBox(-2.7f, -2.4f, 2.6f, 5.4f, 5.4f, 4.0f),
                PartPose.offset(0.0f, 11.0f, 1.0f));
        p2.addOrReplaceChild("mane0", CubeListBuilder.create().texOffs(148, 14).addBox(-0.9f, -2.2f, -3.0f, 1.8f, 2.8f, 4.4f).texOffs(187, 14).addBox(0.0f, -3.4f, -3.0f, 0.0f, 2.6f, 5.0f),
                PartPose.offset(0.0f, -4.4f, -4.0f));
        p2.addOrReplaceChild("mane1", CubeListBuilder.create().texOffs(158, 24).addBox(-0.7f, -1.6f, -1.4f, 1.4f, 2.0f, 4.4f).texOffs(192, 24).addBox(0.0f, -2.6f, -1.0f, 0.0f, 1.8f, 4.4f),
                PartPose.offsetAndRotation(0.0f, -3.4f, 0.4f, -0.2f, 0.0f, 0.0f));
        PartDefinition p5 = p2.addOrReplaceChild("h_neck", CubeListBuilder.create().texOffs(19, 14).addBox(-2.2f, -2.6f, -3.8f, 4.4f, 5.0f, 5.0f).texOffs(48, 31).addBox(-0.7f, -4.2f, -3.4f, 1.4f, 2.0f, 4.0f).texOffs(201, 24).addBox(0.0f, -5.2f, -3.4f, 0.0f, 2.0f, 4.4f),
                PartPose.offsetAndRotation(0.0f, -2.2f, -6.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p6 = p5.addOrReplaceChild("h_head", CubeListBuilder.create().texOffs(224, 0).addBox(-2.8f, -2.8f, -4.0f, 5.6f, 5.0f, 4.4f).texOffs(118, 24).addBox(-1.7f, -0.9f, -7.2f, 3.4f, 2.7f, 3.6f).texOffs(199, 31).addBox(-1.2f, -1.4f, -6.4f, 2.4f, 0.9f, 3.0f).texOffs(127, 37).addBox(-0.85f, -1.2f, -7.8f, 1.7f, 1.2f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -0.8f, -3.4f, 0.05f, 0.0f, 0.0f));
        PartDefinition p7 = p6.addOrReplaceChild("h_jaw", CubeListBuilder.create().texOffs(228, 24).addBox(-1.4f, 0.0f, -3.5f, 2.8f, 1.2f, 4.2f).texOffs(210, 31).addBox(-1.0f, -0.15f, -3.2f, 2.0f, 0.3f, 3.2f),
                PartPose.offsetAndRotation(0.0f, 1.5f, -3.4f, 0.06f, 0.0f, 0.0f));
        p6.addOrReplaceChild("h_ear_r", CubeListBuilder.create().texOffs(9, 37).addBox(-1.2f, -2.4f, -0.4f, 2.4f, 2.7f, 0.8f).texOffs(40, 41).addBox(-0.75f, -1.9f, -0.55f, 1.5f, 1.9f, 0.3f),
                PartPose.offsetAndRotation(-2.2f, -2.4f, -1.0f, 0.0f, 0.3f, -0.35f));
        p6.addOrReplaceChild("h_eye_r", CubeListBuilder.create().texOffs(87, 41).addBox(-0.65f, -0.5f, -0.2f, 1.3f, 1.0f, 0.4f),
                PartPose.offsetAndRotation(-1.75f, -1.1f, -4.0f, 0.0f, 0.25f, 0.2f));
        p6.addOrReplaceChild("h_fang_r", CubeListBuilder.create().texOffs(95, 41).addBox(-0.28f, 0.0f, -0.28f, 0.56f, 1.3f, 0.56f),
                PartPose.offset(-1.2f, 1.6f, -6.6f));
        p7.addOrReplaceChild("h_lfang_r", CubeListBuilder.create().texOffs(101, 41).addBox(-0.22f, -1.0f, -0.22f, 0.44f, 1.1f, 0.44f),
                PartPose.offset(-0.95f, 0.1f, -3.0f));
        p6.addOrReplaceChild("h_ear_l", CubeListBuilder.create().texOffs(16, 37).addBox(-1.2f, -2.4f, -0.4f, 2.4f, 2.7f, 0.8f).texOffs(44, 41).addBox(-0.75f, -1.9f, -0.55f, 1.5f, 1.9f, 0.3f),
                PartPose.offsetAndRotation(2.2f, -2.4f, -1.0f, 0.0f, -0.3f, 0.35f));
        p6.addOrReplaceChild("h_eye_l", CubeListBuilder.create().texOffs(91, 41).addBox(-0.65f, -0.5f, -0.2f, 1.3f, 1.0f, 0.4f),
                PartPose.offsetAndRotation(1.75f, -1.1f, -4.0f, 0.0f, -0.25f, -0.2f));
        p6.addOrReplaceChild("h_fang_l", CubeListBuilder.create().texOffs(98, 41).addBox(-0.28f, 0.0f, -0.28f, 0.56f, 1.3f, 0.56f),
                PartPose.offset(1.2f, 1.6f, -6.6f));
        p7.addOrReplaceChild("h_lfang_l", CubeListBuilder.create().texOffs(103, 41).addBox(-0.22f, -1.0f, -0.22f, 0.44f, 1.1f, 0.44f),
                PartPose.offset(0.95f, 0.1f, -3.0f));
        PartDefinition p16 = p0.addOrReplaceChild("h_leg0", CubeListBuilder.create().texOffs(128, 0).addBox(-1.2f, -3.0f, -1.5f, 2.4f, 8.4f, 3.0f).texOffs(82, 14).addBox(-1.5f, -3.6f, -2.0f, 3.0f, 5.0f, 4.0f),
                PartPose.offset(-2.3f, 11.6f, -4.0f));
        PartDefinition p17 = p16.addOrReplaceChild("h_low0", CubeListBuilder.create().texOffs(110, 14).addBox(-0.85f, -1.0f, -0.95f, 1.7f, 6.2f, 1.9f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p18 = p17.addOrReplaceChild("h_foot0", CubeListBuilder.create().texOffs(0, 31).addBox(-1.25f, -0.1f, -2.108f, 2.5f, 2.0f, 3.4f).texOffs(133, 37).addBox(-1.495f, 0.2f, -2.708f, 1.44f, 1.7f, 1.2f).texOffs(139, 37).addBox(-0.72f, 0.2f, -2.708f, 1.44f, 1.7f, 1.2f).texOffs(145, 37).addBox(0.055f, 0.2f, -2.708f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        p18.addOrReplaceChild("c_0_0", CubeListBuilder.create().texOffs(205, 37).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-0.775f, 1.0f, -2.608f, 0.35f, 0.0f, 0.0f));
        p18.addOrReplaceChild("c_0_1", CubeListBuilder.create().texOffs(210, 37).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.0f, -2.608f, 0.35f, 0.0f, 0.0f));
        p18.addOrReplaceChild("c_0_2", CubeListBuilder.create().texOffs(215, 37).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.775f, 1.0f, -2.608f, 0.35f, 0.0f, 0.0f));
        PartDefinition p22 = p0.addOrReplaceChild("h_leg1", CubeListBuilder.create().texOffs(139, 0).addBox(-1.2f, -3.0f, -1.5f, 2.4f, 8.4f, 3.0f).texOffs(96, 14).addBox(-1.5f, -3.6f, -2.0f, 3.0f, 5.0f, 4.0f),
                PartPose.offset(2.3f, 11.6f, -4.0f));
        PartDefinition p23 = p22.addOrReplaceChild("h_low1", CubeListBuilder.create().texOffs(118, 14).addBox(-0.85f, -1.0f, -0.95f, 1.7f, 6.2f, 1.9f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p24 = p23.addOrReplaceChild("h_foot1", CubeListBuilder.create().texOffs(12, 31).addBox(-1.25f, -0.1f, -2.108f, 2.5f, 2.0f, 3.4f).texOffs(151, 37).addBox(-1.495f, 0.2f, -2.708f, 1.44f, 1.7f, 1.2f).texOffs(157, 37).addBox(-0.72f, 0.2f, -2.708f, 1.44f, 1.7f, 1.2f).texOffs(163, 37).addBox(0.055f, 0.2f, -2.708f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        p24.addOrReplaceChild("c_1_0", CubeListBuilder.create().texOffs(220, 37).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-0.775f, 1.0f, -2.608f, 0.35f, 0.0f, 0.0f));
        p24.addOrReplaceChild("c_1_1", CubeListBuilder.create().texOffs(225, 37).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.0f, -2.608f, 0.35f, 0.0f, 0.0f));
        p24.addOrReplaceChild("c_1_2", CubeListBuilder.create().texOffs(230, 37).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.775f, 1.0f, -2.608f, 0.35f, 0.0f, 0.0f));
        PartDefinition p28 = p0.addOrReplaceChild("h_leg2", CubeListBuilder.create().texOffs(168, 0).addBox(-1.5f, -3.4f, -2.2f, 3.0f, 6.0f, 4.4f).texOffs(170, 24).addBox(-1.1f, 2.0f, -1.5f, 2.2f, 3.4f, 3.0f),
                PartPose.offset(-2.1f, 12.4f, 5.6f));
        PartDefinition p29 = p28.addOrReplaceChild("h_low2", CubeListBuilder.create().texOffs(217, 14).addBox(-0.85f, -1.0f, -0.95f, 1.7f, 5.8f, 1.9f),
                PartPose.offset(0.0f, 4.2f, 0.0f));
        PartDefinition p30 = p29.addOrReplaceChild("h_foot2", CubeListBuilder.create().texOffs(23, 37).addBox(-0.75f, -1.0f, -0.75f, 1.5f, 2.7f, 1.3f).texOffs(24, 31).addBox(-1.25f, 1.3f, -2.108f, 2.5f, 2.0f, 3.4f).texOffs(169, 37).addBox(-1.495f, 1.6f, -2.708f, 1.44f, 1.7f, 1.2f).texOffs(175, 37).addBox(-0.72f, 1.6f, -2.708f, 1.44f, 1.7f, 1.2f).texOffs(181, 37).addBox(0.055f, 1.6f, -2.708f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p30.addOrReplaceChild("c_2_0", CubeListBuilder.create().texOffs(235, 37).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-0.775f, 2.4f, -2.608f, 0.35f, 0.0f, 0.0f));
        p30.addOrReplaceChild("c_2_1", CubeListBuilder.create().texOffs(240, 37).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 2.4f, -2.608f, 0.35f, 0.0f, 0.0f));
        p30.addOrReplaceChild("c_2_2", CubeListBuilder.create().texOffs(245, 37).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.775f, 2.4f, -2.608f, 0.35f, 0.0f, 0.0f));
        PartDefinition p34 = p0.addOrReplaceChild("h_leg3", CubeListBuilder.create().texOffs(183, 0).addBox(-1.5f, -3.4f, -2.2f, 3.0f, 6.0f, 4.4f).texOffs(181, 24).addBox(-1.1f, 2.0f, -1.5f, 2.2f, 3.4f, 3.0f),
                PartPose.offset(2.1f, 12.4f, 5.6f));
        PartDefinition p35 = p34.addOrReplaceChild("h_low3", CubeListBuilder.create().texOffs(225, 14).addBox(-0.85f, -1.0f, -0.95f, 1.7f, 5.8f, 1.9f),
                PartPose.offset(0.0f, 4.2f, 0.0f));
        PartDefinition p36 = p35.addOrReplaceChild("h_foot3", CubeListBuilder.create().texOffs(29, 37).addBox(-0.75f, -1.0f, -0.75f, 1.5f, 2.7f, 1.3f).texOffs(36, 31).addBox(-1.25f, 1.3f, -2.108f, 2.5f, 2.0f, 3.4f).texOffs(187, 37).addBox(-1.495f, 1.6f, -2.708f, 1.44f, 1.7f, 1.2f).texOffs(193, 37).addBox(-0.72f, 1.6f, -2.708f, 1.44f, 1.7f, 1.2f).texOffs(199, 37).addBox(0.055f, 1.6f, -2.708f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p36.addOrReplaceChild("c_3_0", CubeListBuilder.create().texOffs(250, 37).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-0.775f, 2.4f, -2.608f, 0.35f, 0.0f, 0.0f));
        p36.addOrReplaceChild("c_3_1", CubeListBuilder.create().texOffs(0, 41).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 2.4f, -2.608f, 0.35f, 0.0f, 0.0f));
        p36.addOrReplaceChild("c_3_2", CubeListBuilder.create().texOffs(5, 41).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.775f, 2.4f, -2.608f, 0.35f, 0.0f, 0.0f));
        PartDefinition p40 = p2.addOrReplaceChild("h_tail0", CubeListBuilder.create().texOffs(94, 31).addBox(-0.8f, -0.8f, -0.2f, 1.6f, 1.6f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -1.4f, 6.2f, -0.9f, 0.0f, 0.0f));
        PartDefinition p41 = p40.addOrReplaceChild("h_tail1", CubeListBuilder.create().texOffs(59, 31).addBox(-1.1f, -1.1f, -0.2f, 2.2f, 2.2f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.6f, 0.1f, 0.0f, 0.0f));
        p41.addOrReplaceChild("h_tail2", CubeListBuilder.create().texOffs(70, 31).addBox(-1.2f, -1.2f, -0.2f, 2.4f, 2.4f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.6f, 0.1f, 0.0f, 0.0f));
        PartDefinition p43 = p1.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(126, 14).addBox(-3.2f, -1.6f, -2.3f, 6.4f, 3.2f, 4.6f).texOffs(0, 24).addBox(-3.5f, -1.8f, -2.6f, 7.0f, 1.3f, 5.2f),
                PartPose.offset(0.0f, 12.5f, 2.0f));
        PartDefinition p44 = p43.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(62, 14).addBox(-3.0f, -4.4f, -2.0f, 6.0f, 5.0f, 4.0f).texOffs(81, 31).addBox(-0.7f, -4.6f, 1.7f, 1.4f, 5.0f, 0.9f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p45 = p44.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(0, 0).addBox(-4.8f, -6.8f, -3.0f, 9.6f, 7.2f, 6.0f).texOffs(50, 24).addBox(-3.8f, -6.2f, 2.4f, 7.6f, 5.0f, 1.5f).texOffs(233, 14).addBox(-0.8f, -6.6f, 3.5f, 1.6f, 7.0f, 1.0f),
                PartPose.offset(0.0f, -4.0f, 0.0f));
        p45.addOrReplaceChild("spk_0", CubeListBuilder.create().texOffs(124, 31).addBox(-0.65f, -2.42f, -0.65f, 1.3f, 3.02f, 1.3f).texOffs(48, 41).addBox(-0.38f, -4.4f, -0.38f, 0.76f, 2.2f, 0.76f),
                PartPose.offsetAndRotation(-3.8f, -6.2f, 0.6f, -0.2f, 0.0f, -0.5f));
        p45.addOrReplaceChild("spk_1", CubeListBuilder.create().texOffs(35, 37).addBox(-0.65f, -1.87f, -0.65f, 1.3f, 2.47f, 1.3f).texOffs(52, 41).addBox(-0.38f, -3.4f, -0.38f, 0.76f, 1.7f, 0.76f),
                PartPose.offsetAndRotation(3.9f, -5.8f, 0.4f, -0.2f, 0.0f, 0.5f));
        p45.addOrReplaceChild("spk_2", CubeListBuilder.create().texOffs(130, 31).addBox(-0.65f, -2.31f, -0.65f, 1.3f, 2.91f, 1.3f).texOffs(56, 41).addBox(-0.38f, -4.2f, -0.38f, 0.76f, 2.1f, 0.76f),
                PartPose.offsetAndRotation(-1.7f, -5.8f, 3.4f, -0.9f, 0.0f, -0.25f));
        p45.addOrReplaceChild("spk_3", CubeListBuilder.create().texOffs(41, 37).addBox(-0.65f, -2.09f, -0.65f, 1.3f, 2.69f, 1.3f).texOffs(60, 41).addBox(-0.38f, -3.8f, -0.38f, 0.76f, 1.9f, 0.76f),
                PartPose.offsetAndRotation(1.8f, -3.8f, 3.4f, -1.1f, 0.0f, 0.25f));
        p45.addOrReplaceChild("spk_4", CubeListBuilder.create().texOffs(47, 37).addBox(-0.65f, -1.65f, -0.65f, 1.3f, 2.25f, 1.3f).texOffs(64, 41).addBox(-0.38f, -3.0f, -0.38f, 0.76f, 1.5f, 0.76f),
                PartPose.offsetAndRotation(0.0f, -1.6f, 3.8f, -1.3f, 0.0f, 0.0f));
        PartDefinition p51 = p45.addOrReplaceChild("head", CubeListBuilder.create().texOffs(242, 24).addBox(-1.7f, -1.4f, -1.4f, 3.4f, 2.6f, 3.4f).texOffs(56, 0).addBox(-3.2f, -6.6f, -4.6f, 6.4f, 6.2f, 6.4f).texOffs(144, 31).addBox(-2.6f, -1.2f, -4.9f, 5.2f, 1.0f, 3.0f).texOffs(68, 41).addBox(-2.2f, -0.4f, -4.7f, 4.4f, 1.0f, 0.6f),
                PartPose.offset(0.0f, -5.8f, -2.2f));
        PartDefinition p52 = p51.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(210, 24).addBox(-2.3f, 0.0f, -3.4f, 4.6f, 1.5f, 4.0f).texOffs(161, 31).addBox(-1.9f, -0.15f, -3.1f, 3.8f, 0.3f, 3.2f).texOffs(78, 41).addBox(-1.9f, -0.8f, -3.4f, 3.8f, 0.9f, 0.5f),
                PartPose.offsetAndRotation(0.0f, -0.4f, -1.6f, 0.3f, 0.0f, 0.0f));
        PartDefinition p53 = p52.addOrReplaceChild("tongue0", CubeListBuilder.create().texOffs(241, 31).addBox(-0.8f, -0.1f, -2.4f, 1.6f, 0.5f, 2.8f),
                PartPose.offsetAndRotation(0.3f, 0.0f, -3.0f, 0.5f, 0.0f, 0.0f));
        p53.addOrReplaceChild("tongue1", CubeListBuilder.create().texOffs(0, 37).addBox(-0.65f, -0.1f, -2.6f, 1.3f, 0.45f, 2.8f),
                PartPose.offsetAndRotation(0.0f, 0.1f, -2.3f, 1.0f, 0.0f, 0.0f));
        p51.addOrReplaceChild("scalp", CubeListBuilder.create().texOffs(25, 24).addBox(-3.5f, -0.5f, -2.6f, 7.0f, 1.6f, 5.2f).texOffs(69, 24).addBox(-3.4f, 0.8f, 0.2f, 6.8f, 4.4f, 2.6f),
                PartPose.offset(0.0f, -6.6f, -0.6f));
        p51.addOrReplaceChild("lock_r", CubeListBuilder.create().texOffs(150, 0).addBox(-0.4f, 0.0f, -1.6f, 0.8f, 8.6f, 3.4f),
                PartPose.offsetAndRotation(-3.3f, -6.2f, -1.6f, 0.0f, 0.0f, 0.1f));
        p51.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(109, 37).addBox(-3.4f, -0.9f, -0.3f, 3.4f, 1.8f, 0.7f),
                PartPose.offsetAndRotation(-3.0f, -3.6f, -0.6f, 0.0f, 0.6f, 0.35f));
        p51.addOrReplaceChild("lock_l", CubeListBuilder.create().texOffs(159, 0).addBox(-0.4f, 0.0f, -1.6f, 0.8f, 8.6f, 3.4f),
                PartPose.offsetAndRotation(3.3f, -6.2f, -1.6f, 0.0f, 0.0f, -0.1f));
        p51.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(118, 37).addBox(0.0f, -0.9f, -0.3f, 3.4f, 1.8f, 0.7f),
                PartPose.offsetAndRotation(3.0f, -3.6f, -0.6f, 0.0f, -0.6f, -0.35f));
        PartDefinition p60 = p51.addOrReplaceChild("hairb0", CubeListBuilder.create().texOffs(88, 24).addBox(-3.1f, 0.0f, -0.5f, 6.2f, 5.4f, 1.1f),
                PartPose.offsetAndRotation(0.0f, -5.6f, 1.6f, 0.2f, 0.0f, 0.0f));
        p60.addOrReplaceChild("hairb1", CubeListBuilder.create().texOffs(103, 24).addBox(-3.1f, 0.0f, -0.5f, 6.2f, 5.4f, 1.1f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        p43.addOrReplaceChild("loinf", CubeListBuilder.create().texOffs(161, 14).addBox(-2.7f, 0.0f, -0.35f, 5.4f, 6.4f, 0.7f),
                PartPose.offsetAndRotation(0.0f, -0.4f, -2.4f, -0.05f, 0.0f, 0.0f));
        p43.addOrReplaceChild("loinb", CubeListBuilder.create().texOffs(174, 14).addBox(-2.7f, 0.0f, -0.35f, 5.4f, 6.4f, 0.7f),
                PartPose.offsetAndRotation(0.0f, -0.4f, 2.4f, 0.08f, 0.0f, 0.0f));
        PartDefinition p64 = p43.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(38, 14).addBox(-1.35f, -0.6f, -1.45f, 2.7f, 6.2f, 2.9f),
                PartPose.offset(-2.2f, 0.5f, 0.0f));
        PartDefinition p65 = p64.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(197, 14).addBox(-1.2f, -0.4f, -1.3f, 2.4f, 5.3f, 2.6f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        PartDefinition p66 = p43.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(50, 14).addBox(-1.35f, -0.6f, -1.45f, 2.7f, 6.2f, 2.9f),
                PartPose.offset(2.2f, 0.5f, 0.0f));
        PartDefinition p67 = p66.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(207, 14).addBox(-1.2f, -0.4f, -1.3f, 2.4f, 5.3f, 2.6f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        PartDefinition p68 = p65.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(104, 31).addBox(-1.2f, -0.5f, -1.3f, 2.4f, 1.8f, 2.6f).texOffs(175, 31).addBox(-1.5f, 0.1f, -3.6f, 3.0f, 1.1f, 2.6f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        p68.addOrReplaceChild("c_f0r", CubeListBuilder.create().texOffs(10, 41).addBox(-0.35f, -0.35f, -1.6f, 0.7f, 0.8f, 1.8f),
                PartPose.offsetAndRotation(-1.0f, 0.6f, -3.4f, 0.15f, 0.2f, 0.0f));
        p68.addOrReplaceChild("c_f1r", CubeListBuilder.create().texOffs(15, 41).addBox(-0.35f, -0.35f, -1.6f, 0.7f, 0.8f, 1.8f),
                PartPose.offsetAndRotation(0.0f, 0.6f, -3.4f, 0.15f, -0.0f, 0.0f));
        p68.addOrReplaceChild("c_f2r", CubeListBuilder.create().texOffs(20, 41).addBox(-0.35f, -0.35f, -1.6f, 0.7f, 0.8f, 1.8f),
                PartPose.offsetAndRotation(1.0f, 0.6f, -3.4f, 0.15f, -0.2f, 0.0f));
        PartDefinition p72 = p45.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(104, 0).addBox(-1.4f, -1.5f, -1.6f, 2.8f, 8.0f, 3.2f),
                PartPose.offset(-5.4f, -5.0f, -0.4f));
        PartDefinition p73 = p72.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(198, 0).addBox(-1.5f, -0.5f, -1.7f, 3.0f, 7.4f, 3.4f).texOffs(221, 31).addBox(-1.2f, 6.0f, -1.3f, 2.4f, 1.4f, 2.6f),
                PartPose.offset(0.0f, 6.4f, 0.0f));
        p73.addOrReplaceChild("spk_er", CubeListBuilder.create().texOffs(136, 31).addBox(-0.5f, -3.2f, -0.5f, 1.0f, 3.6f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 0.2f, 1.3f, -1.9f, 0.0f, 0.0f));
        p73.addOrReplaceChild("rag_r", CubeListBuilder.create().texOffs(86, 31).addBox(-0.15f, 0.0f, -0.8f, 0.3f, 4.4f, 1.6f),
                PartPose.offsetAndRotation(-1.3f, 4.0f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p76 = p73.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(132, 24).addBox(-1.2f, 0.0f, -1.9f, 2.4f, 2.4f, 3.8f),
                PartPose.offset(0.0f, 6.9f, 0.0f));
        PartDefinition p77 = p76.addOrReplaceChild("fing0r", CubeListBuilder.create().texOffs(53, 37).addBox(-0.45f, 0.0f, -0.42f, 0.9f, 2.2f, 0.84f),
                PartPose.offsetAndRotation(0.0f, 2.1f, -1.5f, -0.225f, 0.0f, -0.12f));
        p77.addOrReplaceChild("c_h0r", CubeListBuilder.create().texOffs(85, 37).addBox(-0.33f, 0.0f, -0.33f, 0.66f, 2.6f, 0.66f),
                PartPose.offsetAndRotation(0.0f, 1.9f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p79 = p76.addOrReplaceChild("fing1r", CubeListBuilder.create().texOffs(57, 37).addBox(-0.45f, 0.0f, -0.42f, 0.9f, 2.2f, 0.84f),
                PartPose.offsetAndRotation(0.0f, 2.1f, -0.5f, -0.075f, 0.0f, -0.12f));
        p79.addOrReplaceChild("c_h1r", CubeListBuilder.create().texOffs(88, 37).addBox(-0.33f, 0.0f, -0.33f, 0.66f, 2.6f, 0.66f),
                PartPose.offsetAndRotation(0.0f, 1.9f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p81 = p76.addOrReplaceChild("fing2r", CubeListBuilder.create().texOffs(61, 37).addBox(-0.45f, 0.0f, -0.42f, 0.9f, 2.2f, 0.84f),
                PartPose.offsetAndRotation(0.0f, 2.1f, 0.5f, 0.075f, 0.0f, -0.12f));
        p81.addOrReplaceChild("c_h2r", CubeListBuilder.create().texOffs(91, 37).addBox(-0.33f, 0.0f, -0.33f, 0.66f, 2.6f, 0.66f),
                PartPose.offsetAndRotation(0.0f, 1.9f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p83 = p76.addOrReplaceChild("fing3r", CubeListBuilder.create().texOffs(65, 37).addBox(-0.45f, 0.0f, -0.42f, 0.9f, 2.2f, 0.84f),
                PartPose.offsetAndRotation(0.0f, 2.1f, 1.5f, 0.225f, 0.0f, -0.12f));
        p83.addOrReplaceChild("c_h3r", CubeListBuilder.create().texOffs(94, 37).addBox(-0.33f, 0.0f, -0.33f, 0.66f, 2.6f, 0.66f),
                PartPose.offsetAndRotation(0.0f, 1.9f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p85 = p67.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(114, 31).addBox(-1.2f, -0.5f, -1.3f, 2.4f, 1.8f, 2.6f).texOffs(187, 31).addBox(-1.5f, 0.1f, -3.6f, 3.0f, 1.1f, 2.6f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        p85.addOrReplaceChild("c_f0l", CubeListBuilder.create().texOffs(25, 41).addBox(-0.35f, -0.35f, -1.6f, 0.7f, 0.8f, 1.8f),
                PartPose.offsetAndRotation(-1.0f, 0.6f, -3.4f, 0.15f, 0.2f, 0.0f));
        p85.addOrReplaceChild("c_f1l", CubeListBuilder.create().texOffs(30, 41).addBox(-0.35f, -0.35f, -1.6f, 0.7f, 0.8f, 1.8f),
                PartPose.offsetAndRotation(0.0f, 0.6f, -3.4f, 0.15f, -0.0f, 0.0f));
        p85.addOrReplaceChild("c_f2l", CubeListBuilder.create().texOffs(35, 41).addBox(-0.35f, -0.35f, -1.6f, 0.7f, 0.8f, 1.8f),
                PartPose.offsetAndRotation(1.0f, 0.6f, -3.4f, 0.15f, -0.2f, 0.0f));
        PartDefinition p89 = p45.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(116, 0).addBox(-1.4f, -1.5f, -1.6f, 2.8f, 8.0f, 3.2f),
                PartPose.offset(5.4f, -5.0f, -0.4f));
        PartDefinition p90 = p89.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(211, 0).addBox(-1.5f, -0.5f, -1.7f, 3.0f, 7.4f, 3.4f).texOffs(231, 31).addBox(-1.2f, 6.0f, -1.3f, 2.4f, 1.4f, 2.6f),
                PartPose.offset(0.0f, 6.4f, 0.0f));
        p90.addOrReplaceChild("spk_el", CubeListBuilder.create().texOffs(140, 31).addBox(-0.5f, -3.2f, -0.5f, 1.0f, 3.6f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 0.2f, 1.3f, -1.9f, 0.0f, 0.0f));
        p90.addOrReplaceChild("rag_l", CubeListBuilder.create().texOffs(90, 31).addBox(-0.15f, 0.0f, -0.8f, 0.3f, 4.4f, 1.6f),
                PartPose.offsetAndRotation(1.3f, 4.0f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p93 = p90.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(145, 24).addBox(-1.2f, 0.0f, -1.9f, 2.4f, 2.4f, 3.8f),
                PartPose.offset(0.0f, 6.9f, 0.0f));
        PartDefinition p94 = p93.addOrReplaceChild("fing0l", CubeListBuilder.create().texOffs(69, 37).addBox(-0.45f, 0.0f, -0.42f, 0.9f, 2.2f, 0.84f),
                PartPose.offsetAndRotation(0.0f, 2.1f, -1.5f, -0.225f, 0.0f, 0.12f));
        p94.addOrReplaceChild("c_h0l", CubeListBuilder.create().texOffs(97, 37).addBox(-0.33f, 0.0f, -0.33f, 0.66f, 2.6f, 0.66f),
                PartPose.offsetAndRotation(0.0f, 1.9f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p96 = p93.addOrReplaceChild("fing1l", CubeListBuilder.create().texOffs(73, 37).addBox(-0.45f, 0.0f, -0.42f, 0.9f, 2.2f, 0.84f),
                PartPose.offsetAndRotation(0.0f, 2.1f, -0.5f, -0.075f, 0.0f, 0.12f));
        p96.addOrReplaceChild("c_h1l", CubeListBuilder.create().texOffs(100, 37).addBox(-0.33f, 0.0f, -0.33f, 0.66f, 2.6f, 0.66f),
                PartPose.offsetAndRotation(0.0f, 1.9f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p98 = p93.addOrReplaceChild("fing2l", CubeListBuilder.create().texOffs(77, 37).addBox(-0.45f, 0.0f, -0.42f, 0.9f, 2.2f, 0.84f),
                PartPose.offsetAndRotation(0.0f, 2.1f, 0.5f, 0.075f, 0.0f, 0.12f));
        p98.addOrReplaceChild("c_h2l", CubeListBuilder.create().texOffs(103, 37).addBox(-0.33f, 0.0f, -0.33f, 0.66f, 2.6f, 0.66f),
                PartPose.offsetAndRotation(0.0f, 1.9f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p100 = p93.addOrReplaceChild("fing3l", CubeListBuilder.create().texOffs(81, 37).addBox(-0.45f, 0.0f, -0.42f, 0.9f, 2.2f, 0.84f),
                PartPose.offsetAndRotation(0.0f, 2.1f, 1.5f, 0.225f, 0.0f, 0.12f));
        p100.addOrReplaceChild("c_h3l", CubeListBuilder.create().texOffs(106, 37).addBox(-0.33f, 0.0f, -0.33f, 0.66f, 2.6f, 0.66f),
                PartPose.offsetAndRotation(0.0f, 1.9f, 0.0f, 0.0f, 0.0f, 0.3f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
