package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** qalupalik (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class QalupalikGeo {
    private QalupalikGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;head=hips/waist/chest/head;beaku=hips/waist/chest/head/beaku;jaw=hips/waist/chest/head/jaw;eye_r=hips/waist/chest/head/eye_r;fine_r=hips/waist/chest/head/fine_r;eye_l=hips/waist/chest/head/eye_l;fine_l=hips/waist/chest/head/fine_l;crest=hips/waist/chest/head/crest;lock0_r=hips/waist/chest/head/lock0_r;lock1_r=hips/waist/chest/head/lock1_r;lock0_l=hips/waist/chest/head/lock0_l;lock1_l=hips/waist/chest/head/lock1_l;scalp=hips/waist/chest/head/scalp;hairb0=hips/waist/chest/head/hairb0;hairb1=hips/waist/chest/head/hairb0/hairb1;hairb2=hips/waist/chest/head/hairb0/hairb1/hairb2;collar=hips/waist/chest/collar;pouch=hips/waist/chest/pouch;belt=hips/waist/belt;knot=hips/waist/belt/knot;skirtf=hips/skirtf;skirts_r=hips/skirts_r;skirts_l=hips/skirts_l;tailf0=hips/tailf0;tailf1=hips/tailf0/tailf1;tailf2=hips/tailf0/tailf1/tailf2;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;fina_r=hips/waist/chest/right_arm/right_fore/fina_r;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;web_r=hips/waist/chest/right_arm/right_fore/right_hand/web_r;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;finl_r=hips/right_leg/right_shin/finl_r;right_foot=hips/right_leg/right_shin/right_foot;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;fina_l=hips/waist/chest/left_arm/left_fore/fina_l;left_hand=hips/waist/chest/left_arm/left_fore/left_hand;web_l=hips/waist/chest/left_arm/left_fore/left_hand/web_l;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;finl_l=hips/left_leg/left_shin/finl_l;left_foot=hips/left_leg/left_shin/left_foot";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(151, 16).addBox(-3.4f, -1.4f, -2.1f, 6.8f, 3.0f, 4.2f),
                PartPose.offset(0.0f, 11.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(179, 0).addBox(-3.5f, -4.6f, -2.3f, 7.0f, 5.2f, 4.6f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(68, 0).addBox(-4.4f, -6.6f, -2.7f, 8.8f, 7.4f, 5.4f).texOffs(112, 16).addBox(-3.6f, -0.4f, -2.95f, 7.2f, 3.0f, 5.9f),
                PartPose.offset(0.0f, -4.0f, 0.0f));
        PartDefinition p3 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(189, 26).addBox(-1.5f, -0.9f, -1.4f, 3.0f, 2.4f, 2.8f).texOffs(14, 0).addBox(-3.3f, -7.2f, -3.4f, 6.6f, 6.8f, 6.8f).texOffs(27, 26).addBox(-2.7f, -8.0f, -2.8f, 5.4f, 1.0f, 5.6f),
                PartPose.offset(0.0f, -6.2f, -1.6f));
        p3.addOrReplaceChild("beaku", CubeListBuilder.create().texOffs(34, 33).addBox(-2.1f, -1.3f, -2.0f, 4.2f, 2.3f, 2.4f).texOffs(227, 33).addBox(-1.3f, -0.8f, -3.4f, 2.6f, 1.8f, 1.6f).texOffs(141, 38).addBox(-0.6f, 0.5f, -3.7f, 1.2f, 1.2f, 0.8f).texOffs(30, 38).addBox(-1.75f, 0.8f, -1.8f, 3.5f, 0.5f, 2.0f),
                PartPose.offsetAndRotation(0.0f, -3.4f, -3.2f, 0.14f, 0.0f, 0.0f));
        p3.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(48, 33).addBox(-1.8f, 0.0f, -2.6f, 3.6f, 1.2f, 3.0f).texOffs(41, 38).addBox(-1.5f, -0.45f, -2.4f, 3.0f, 0.5f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -1.6f, -2.8f, 0.1f, 0.0f, 0.0f));
        p3.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(68, 38).addBox(-0.85f, -0.75f, -0.5f, 1.7f, 1.5f, 1.0f).texOffs(52, 38).addBox(-1.25f, -1.35f, -0.7f, 2.5f, 0.8f, 1.3f).texOffs(127, 38).addBox(-1.15f, 0.6f, -0.45f, 2.3f, 0.6f, 1.0f),
                PartPose.offsetAndRotation(-2.35f, -4.9f, -3.2f, 0.0f, 0.42f, 0.0f));
        p3.addOrReplaceChild("fine_r", CubeListBuilder.create().texOffs(48, 16).addBox(0.0f, -2.6f, 0.0f, 0.1f, 5.4f, 4.0f),
                PartPose.offsetAndRotation(-3.2f, -3.6f, 0.6f, 0.0f, 0.55f, -0.1f));
        p3.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(74, 38).addBox(-0.85f, -0.75f, -0.5f, 1.7f, 1.5f, 1.0f).texOffs(60, 38).addBox(-1.25f, -1.35f, -0.7f, 2.5f, 0.8f, 1.3f).texOffs(134, 38).addBox(-1.15f, 0.6f, -0.45f, 2.3f, 0.6f, 1.0f),
                PartPose.offsetAndRotation(2.35f, -4.9f, -3.2f, 0.0f, -0.42f, 0.0f));
        p3.addOrReplaceChild("fine_l", CubeListBuilder.create().texOffs(57, 16).addBox(0.0f, -2.6f, 0.0f, 0.1f, 5.4f, 4.0f),
                PartPose.offsetAndRotation(3.2f, -3.6f, 0.6f, 0.0f, -0.55f, 0.1f));
        p3.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(34, 16).addBox(-0.05f, -3.0f, -3.0f, 0.1f, 3.2f, 6.6f),
                PartPose.offset(0.0f, -7.6f, 0.2f));
        p3.addOrReplaceChild("lock0_r", CubeListBuilder.create().texOffs(97, 0).addBox(-0.45f, 0.0f, -0.8f, 0.9f, 11.0f, 1.7f),
                PartPose.offsetAndRotation(-3.3f, -7.4f, -2.4f, 0.0f, 0.0f, 0.07f));
        p3.addOrReplaceChild("lock1_r", CubeListBuilder.create().texOffs(0, 0).addBox(-0.4f, 0.0f, -1.3f, 0.8f, 13.0f, 2.6f),
                PartPose.offsetAndRotation(-3.5f, -7.6f, -0.2f, 0.05f, 0.0f, 0.13f));
        p3.addOrReplaceChild("lock0_l", CubeListBuilder.create().texOffs(103, 0).addBox(-0.45f, 0.0f, -0.8f, 0.9f, 11.0f, 1.7f),
                PartPose.offsetAndRotation(3.3f, -7.4f, -2.4f, 0.0f, 0.0f, -0.07f));
        p3.addOrReplaceChild("lock1_l", CubeListBuilder.create().texOffs(7, 0).addBox(-0.4f, 0.0f, -1.3f, 0.8f, 13.0f, 2.6f),
                PartPose.offsetAndRotation(3.5f, -7.6f, -0.2f, 0.05f, 0.0f, -0.13f));
        p3.addOrReplaceChild("scalp", CubeListBuilder.create().texOffs(84, 16).addBox(-3.6f, -0.7f, -3.6f, 7.2f, 1.7f, 6.6f),
                PartPose.offset(0.0f, -7.6f, 0.6f));
        PartDefinition p16 = p3.addOrReplaceChild("hairb0", CubeListBuilder.create().texOffs(49, 26).addBox(-3.5f, 0.0f, -0.5f, 7.0f, 5.6f, 1.1f),
                PartPose.offsetAndRotation(0.0f, -6.8f, 3.2f, 0.12f, 0.0f, 0.0f));
        PartDefinition p17 = p16.addOrReplaceChild("hairb1", CubeListBuilder.create().texOffs(66, 26).addBox(-3.1f, 0.0f, -0.5f, 6.2f, 5.6f, 1.1f),
                PartPose.offset(0.0f, 5.3f, 0.0f));
        p17.addOrReplaceChild("hairb2", CubeListBuilder.create().texOffs(81, 26).addBox(-2.7f, 0.0f, -0.5f, 5.4f, 5.6f, 1.1f),
                PartPose.offset(0.0f, 5.3f, 0.0f));
        p2.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(232, 26).addBox(-5.0f, -1.2f, -3.4f, 10.0f, 2.4f, 2.0f).texOffs(190, 16).addBox(-5.2f, -1.2f, -1.8f, 2.4f, 2.4f, 5.0f).texOffs(205, 16).addBox(2.8f, -1.2f, -1.8f, 2.4f, 2.4f, 5.0f),
                PartPose.offsetAndRotation(0.0f, -6.2f, -0.2f, 0.12f, 0.0f, 0.0f));
        p2.addOrReplaceChild("pouch", CubeListBuilder.create().texOffs(41, 0).addBox(-4.4f, 0.2f, 0.0f, 8.8f, 9.4f, 4.4f).texOffs(136, 26).addBox(-3.6f, 8.8f, 0.4f, 7.2f, 2.0f, 3.4f).texOffs(205, 33).addBox(-3.7f, -0.05f, 0.6f, 7.4f, 0.3f, 3.2f).texOffs(182, 33).addBox(-4.9f, -1.2f, 3.4f, 9.8f, 2.2f, 1.7f).texOffs(94, 26).addBox(-5.0f, -1.1f, -0.2f, 1.5f, 2.0f, 4.4f).texOffs(106, 26).addBox(3.5f, -1.1f, -0.2f, 1.5f, 2.0f, 4.4f),
                PartPose.offsetAndRotation(0.0f, -5.6f, 2.4f, 0.1f, 0.0f, 0.0f));
        PartDefinition p21 = p1.addOrReplaceChild("belt", CubeListBuilder.create().texOffs(0, 26).addBox(-3.9f, -0.6f, -2.7f, 7.8f, 1.2f, 5.4f).texOffs(80, 38).addBox(0.7f, -0.9f, -3.3f, 1.6f, 1.6f, 0.8f),
                PartPose.offset(0.0f, -0.7f, 0.0f));
        p21.addOrReplaceChild("knot", CubeListBuilder.create().texOffs(236, 33).addBox(-1.7f, -0.7f, -0.3f, 1.5f, 2.6f, 0.5f).texOffs(240, 33).addBox(0.2f, -0.7f, -0.3f, 1.5f, 2.6f, 0.5f).texOffs(134, 26).addBox(-0.7f, 0.0f, -0.2f, 0.5f, 6.4f, 0.4f).texOffs(230, 26).addBox(0.2f, 0.0f, -0.2f, 0.5f, 5.0f, 0.4f).texOffs(145, 38).addBox(-0.95f, 6.0f, -0.35f, 1.0f, 1.2f, 0.8f),
                PartPose.offsetAndRotation(1.5f, 0.4f, -3.0f, -0.05f, 0.0f, -0.08f));
        p0.addOrReplaceChild("skirtf", CubeListBuilder.create().texOffs(173, 16).addBox(-3.7f, 0.0f, -0.5f, 7.4f, 6.4f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 0.6f, -2.0f, -0.06f, 0.0f, 0.0f));
        p0.addOrReplaceChild("skirts_r", CubeListBuilder.create().texOffs(135, 0).addBox(-0.5f, 0.0f, -2.4f, 1.0f, 5.6f, 4.8f),
                PartPose.offsetAndRotation(-3.3f, 0.6f, 0.0f, 0.0f, 0.0f, 0.12f));
        p0.addOrReplaceChild("skirts_l", CubeListBuilder.create().texOffs(147, 0).addBox(-0.5f, 0.0f, -2.4f, 1.0f, 5.6f, 4.8f),
                PartPose.offsetAndRotation(3.3f, 0.6f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p26 = p0.addOrReplaceChild("tailf0", CubeListBuilder.create().texOffs(158, 26).addBox(-3.7f, 0.0f, -0.5f, 7.4f, 4.3f, 1.1f),
                PartPose.offsetAndRotation(0.0f, 0.2f, 2.0f, 0.3f, 0.0f, 0.0f));
        PartDefinition p27 = p26.addOrReplaceChild("tailf1", CubeListBuilder.create().texOffs(175, 26).addBox(-2.95f, 0.0f, -0.5f, 5.9f, 4.3f, 1.1f),
                PartPose.offsetAndRotation(0.0f, 4.0f, 0.0f, 0.28f, 0.0f, 0.0f));
        p27.addOrReplaceChild("tailf2", CubeListBuilder.create().texOffs(201, 26).addBox(-2.2f, 0.0f, -0.5f, 4.4f, 4.3f, 1.1f),
                PartPose.offsetAndRotation(0.0f, 4.0f, 0.0f, 0.3f, 0.0f, 0.0f));
        PartDefinition p29 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(159, 0).addBox(-1.2f, -1.2f, -1.2f, 2.4f, 8.4f, 2.4f).texOffs(0, 16).addBox(-2.0f, -1.7f, -2.1f, 4.0f, 5.6f, 4.2f).texOffs(203, 0).addBox(-2.5f, 2.4f, -2.5f, 5.0f, 4.6f, 5.0f),
                PartPose.offset(-4.7f, -5.2f, -0.2f));
        PartDefinition p30 = p29.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(66, 16).addBox(-1.05f, -0.4f, -1.05f, 2.1f, 7.4f, 2.1f).texOffs(62, 33).addBox(-1.3f, -0.9f, -1.2f, 2.6f, 1.9f, 2.5f),
                PartPose.offset(0.0f, 7.0f, 0.0f));
        p30.addOrReplaceChild("fina_r", CubeListBuilder.create().texOffs(139, 16).addBox(-0.05f, -3.0f, 0.0f, 0.1f, 6.0f, 2.8f),
                PartPose.offset(0.0f, 3.2f, 0.8f));
        PartDefinition p32 = p30.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(212, 26).addBox(-0.7f, 0.0f, -1.5f, 1.5f, 2.2f, 3.0f),
                PartPose.offset(0.0f, 6.6f, 0.0f));
        p32.addOrReplaceChild("web_r", CubeListBuilder.create().texOffs(118, 26).addBox(-0.05f, -0.2f, -1.9f, 0.1f, 2.6f, 3.8f),
                PartPose.offset(0.0f, 2.0f, 0.0f));
        PartDefinition p34 = p32.addOrReplaceChild("fing0r", CubeListBuilder.create().texOffs(244, 33).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 2.6f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 1.9f, -1.35f, -0.24f, 0.0f, -0.1f));
        p34.addOrReplaceChild("c_h0r", CubeListBuilder.create().texOffs(115, 38).addBox(-0.25f, 0.0f, -0.28f, 0.5f, 2.35f, 0.56f),
                PartPose.offsetAndRotation(0.0f, 2.4f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p36 = p32.addOrReplaceChild("fing1r", CubeListBuilder.create().texOffs(247, 33).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 2.6f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 1.9f, -0.45f, -0.08f, 0.0f, -0.1f));
        p36.addOrReplaceChild("c_h1r", CubeListBuilder.create().texOffs(250, 33).addBox(-0.25f, 0.0f, -0.28f, 0.5f, 2.65f, 0.56f),
                PartPose.offsetAndRotation(0.0f, 2.4f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p38 = p32.addOrReplaceChild("fing2r", CubeListBuilder.create().texOffs(253, 33).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 2.6f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 1.9f, 0.45f, 0.08f, 0.0f, -0.1f));
        p38.addOrReplaceChild("c_h2r", CubeListBuilder.create().texOffs(0, 38).addBox(-0.25f, 0.0f, -0.28f, 0.5f, 2.65f, 0.56f),
                PartPose.offsetAndRotation(0.0f, 2.4f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p40 = p32.addOrReplaceChild("fing3r", CubeListBuilder.create().texOffs(3, 38).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 2.6f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 1.9f, 1.35f, 0.24f, 0.0f, -0.1f));
        p40.addOrReplaceChild("c_h3r", CubeListBuilder.create().texOffs(118, 38).addBox(-0.25f, 0.0f, -0.28f, 0.5f, 2.35f, 0.56f),
                PartPose.offsetAndRotation(0.0f, 2.4f, 0.0f, 0.0f, 0.0f, -0.3f));
        p32.addOrReplaceChild("c_tr", CubeListBuilder.create().texOffs(6, 38).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 2.6f, 0.6f),
                PartPose.offsetAndRotation(0.6f, 0.5f, -1.4f, -0.5f, 0.0f, -0.5f));
        PartDefinition p43 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(109, 0).addBox(-1.5f, -0.8f, -1.7f, 3.0f, 6.8f, 3.4f),
                PartPose.offset(-2.1f, 0.8f, 0.0f));
        PartDefinition p44 = p43.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(220, 16).addBox(-1.15f, -0.5f, -1.2f, 2.3f, 5.6f, 2.4f).texOffs(73, 33).addBox(-1.35f, -1.0f, -1.45f, 2.7f, 1.8f, 2.7f),
                PartPose.offset(0.0f, 5.8f, 0.0f));
        p44.addOrReplaceChild("finl_r", CubeListBuilder.create().texOffs(240, 16).addBox(-0.05f, -2.4f, 0.0f, 0.1f, 4.8f, 2.4f),
                PartPose.offset(0.0f, 2.6f, 1.0f));
        PartDefinition p46 = p44.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(84, 33).addBox(-1.2f, -0.6f, -1.4f, 2.4f, 2.0f, 2.8f).texOffs(0, 33).addBox(-2.2f, 1.15f, -4.8f, 4.4f, 0.1f, 4.0f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        p46.addOrReplaceChild("fingf0r", CubeListBuilder.create().texOffs(128, 33).addBox(-0.4f, -0.4f, -3.2f, 0.8f, 0.9f, 3.4f).texOffs(85, 38).addBox(-0.25f, -0.2f, -4.6f, 0.5f, 0.6f, 1.6f),
                PartPose.offsetAndRotation(-0.8f, 0.9f, -1.2f, 0.0f, 0.3f, 0.0f));
        p46.addOrReplaceChild("fingf1r", CubeListBuilder.create().texOffs(137, 33).addBox(-0.4f, -0.4f, -3.2f, 0.8f, 0.9f, 3.4f).texOffs(90, 38).addBox(-0.25f, -0.2f, -4.6f, 0.5f, 0.6f, 1.6f),
                PartPose.offset(0.0f, 0.9f, -1.2f));
        p46.addOrReplaceChild("fingf2r", CubeListBuilder.create().texOffs(146, 33).addBox(-0.4f, -0.4f, -3.2f, 0.8f, 0.9f, 3.4f).texOffs(95, 38).addBox(-0.25f, -0.2f, -4.6f, 0.5f, 0.6f, 1.6f),
                PartPose.offsetAndRotation(0.8f, 0.9f, -1.2f, 0.0f, -0.3f, 0.0f));
        PartDefinition p50 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(169, 0).addBox(-1.2f, -1.2f, -1.2f, 2.4f, 8.4f, 2.4f).texOffs(17, 16).addBox(-2.0f, -1.7f, -2.1f, 4.0f, 5.6f, 4.2f).texOffs(223, 0).addBox(-2.5f, 2.4f, -2.5f, 5.0f, 4.6f, 5.0f),
                PartPose.offset(4.7f, -5.2f, -0.2f));
        PartDefinition p51 = p50.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(75, 16).addBox(-1.05f, -0.4f, -1.05f, 2.1f, 7.4f, 2.1f).texOffs(95, 33).addBox(-1.3f, -0.9f, -1.2f, 2.6f, 1.9f, 2.5f),
                PartPose.offset(0.0f, 7.0f, 0.0f));
        p51.addOrReplaceChild("fina_l", CubeListBuilder.create().texOffs(145, 16).addBox(-0.05f, -3.0f, 0.0f, 0.1f, 6.0f, 2.8f),
                PartPose.offset(0.0f, 3.2f, 0.8f));
        PartDefinition p53 = p51.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(221, 26).addBox(-0.7f, 0.0f, -1.5f, 1.5f, 2.2f, 3.0f),
                PartPose.offset(0.0f, 6.6f, 0.0f));
        p53.addOrReplaceChild("web_l", CubeListBuilder.create().texOffs(126, 26).addBox(-0.05f, -0.2f, -1.9f, 0.1f, 2.6f, 3.8f),
                PartPose.offset(0.0f, 2.0f, 0.0f));
        PartDefinition p55 = p53.addOrReplaceChild("fing0l", CubeListBuilder.create().texOffs(9, 38).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 2.6f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 1.9f, -1.35f, -0.24f, 0.0f, 0.1f));
        p55.addOrReplaceChild("c_h0l", CubeListBuilder.create().texOffs(121, 38).addBox(-0.25f, 0.0f, -0.28f, 0.5f, 2.35f, 0.56f),
                PartPose.offsetAndRotation(0.0f, 2.4f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p57 = p53.addOrReplaceChild("fing1l", CubeListBuilder.create().texOffs(12, 38).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 2.6f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 1.9f, -0.45f, -0.08f, 0.0f, 0.1f));
        p57.addOrReplaceChild("c_h1l", CubeListBuilder.create().texOffs(15, 38).addBox(-0.25f, 0.0f, -0.28f, 0.5f, 2.65f, 0.56f),
                PartPose.offsetAndRotation(0.0f, 2.4f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p59 = p53.addOrReplaceChild("fing2l", CubeListBuilder.create().texOffs(18, 38).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 2.6f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 1.9f, 0.45f, 0.08f, 0.0f, 0.1f));
        p59.addOrReplaceChild("c_h2l", CubeListBuilder.create().texOffs(21, 38).addBox(-0.25f, 0.0f, -0.28f, 0.5f, 2.65f, 0.56f),
                PartPose.offsetAndRotation(0.0f, 2.4f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p61 = p53.addOrReplaceChild("fing3l", CubeListBuilder.create().texOffs(24, 38).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 2.6f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 1.9f, 1.35f, 0.24f, 0.0f, 0.1f));
        p61.addOrReplaceChild("c_h3l", CubeListBuilder.create().texOffs(124, 38).addBox(-0.25f, 0.0f, -0.28f, 0.5f, 2.35f, 0.56f),
                PartPose.offsetAndRotation(0.0f, 2.4f, 0.0f, 0.0f, 0.0f, 0.3f));
        p53.addOrReplaceChild("c_tl", CubeListBuilder.create().texOffs(27, 38).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 2.6f, 0.6f),
                PartPose.offsetAndRotation(-0.6f, 0.5f, -1.4f, -0.5f, 0.0f, 0.5f));
        PartDefinition p64 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(122, 0).addBox(-1.5f, -0.8f, -1.7f, 3.0f, 6.8f, 3.4f),
                PartPose.offset(2.1f, 0.8f, 0.0f));
        PartDefinition p65 = p64.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(230, 16).addBox(-1.15f, -0.5f, -1.2f, 2.3f, 5.6f, 2.4f).texOffs(106, 33).addBox(-1.35f, -1.0f, -1.45f, 2.7f, 1.8f, 2.7f),
                PartPose.offset(0.0f, 5.8f, 0.0f));
        p65.addOrReplaceChild("finl_l", CubeListBuilder.create().texOffs(245, 16).addBox(-0.05f, -2.4f, 0.0f, 0.1f, 4.8f, 2.4f),
                PartPose.offset(0.0f, 2.6f, 1.0f));
        PartDefinition p67 = p65.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(117, 33).addBox(-1.2f, -0.6f, -1.4f, 2.4f, 2.0f, 2.8f).texOffs(17, 33).addBox(-2.2f, 1.15f, -4.8f, 4.4f, 0.1f, 4.0f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        p67.addOrReplaceChild("fingf0l", CubeListBuilder.create().texOffs(155, 33).addBox(-0.4f, -0.4f, -3.2f, 0.8f, 0.9f, 3.4f).texOffs(100, 38).addBox(-0.25f, -0.2f, -4.6f, 0.5f, 0.6f, 1.6f),
                PartPose.offsetAndRotation(-0.8f, 0.9f, -1.2f, 0.0f, 0.3f, 0.0f));
        p67.addOrReplaceChild("fingf1l", CubeListBuilder.create().texOffs(164, 33).addBox(-0.4f, -0.4f, -3.2f, 0.8f, 0.9f, 3.4f).texOffs(105, 38).addBox(-0.25f, -0.2f, -4.6f, 0.5f, 0.6f, 1.6f),
                PartPose.offset(0.0f, 0.9f, -1.2f));
        p67.addOrReplaceChild("fingf2l", CubeListBuilder.create().texOffs(173, 33).addBox(-0.4f, -0.4f, -3.2f, 0.8f, 0.9f, 3.4f).texOffs(110, 38).addBox(-0.25f, -0.2f, -4.6f, 0.5f, 0.6f, 1.6f),
                PartPose.offsetAndRotation(0.8f, 0.9f, -1.2f, 0.0f, -0.3f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
