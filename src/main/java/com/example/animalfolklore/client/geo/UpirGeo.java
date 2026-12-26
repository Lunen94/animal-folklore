package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** upir (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class UpirGeo {
    private UpirGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;medal=hips/waist/chest/medal;head=hips/waist/chest/head;jaw=hips/waist/chest/head/jaw;nose=hips/waist/chest/head/nose;scalp=hips/waist/chest/head/scalp;hairb0=hips/waist/chest/head/hairb0;hairb1=hips/waist/chest/head/hairb0/hairb1;ear_r=hips/waist/chest/head/ear_r;coll_r=hips/waist/chest/coll_r;ear_l=hips/waist/chest/head/ear_l;coll_l=hips/waist/chest/coll_l;coll_b=hips/waist/chest/coll_b;wing_r=hips/waist/chest/wing_r;wing1_r=hips/waist/chest/wing_r/wing1_r;wing2_r=hips/waist/chest/wing_r/wing1_r/wing2_r;wing_l=hips/waist/chest/wing_l;wing1_l=hips/waist/chest/wing_l/wing1_l;wing2_l=hips/waist/chest/wing_l/wing1_l/wing2_l;coat_r=hips/coat_r;coat_l=hips/coat_l;cape0=hips/cape0;cape1=hips/cape0/cape1;cape2=hips/cape0/cape1/cape2;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;right_foot=hips/right_leg/right_shin/right_foot;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;left_foot=hips/left_leg/left_shin/left_foot;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;left_hand=hips/waist/chest/left_arm/left_fore/left_hand";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(50, 27).addBox(-3.5f, -1.4f, -2.0f, 7.0f, 2.6f, 4.0f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(176, 16).addBox(-3.5f, -4.2f, -2.0f, 7.0f, 4.8f, 4.0f).texOffs(198, 27).addBox(-1.5f, -4.2f, -2.25f, 3.0f, 4.6f, 0.5f).texOffs(133, 27).addBox(-3.7f, -0.8f, -2.2f, 7.4f, 1.1f, 4.4f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(224, 0).addBox(-4.2f, -6.4f, -2.3f, 8.4f, 7.0f, 4.6f).texOffs(125, 27).addBox(-1.7f, -6.0f, -2.55f, 3.4f, 6.4f, 0.5f).texOffs(0, 27).addBox(-5.1f, -6.7f, -2.6f, 2.4f, 2.0f, 5.2f).texOffs(16, 27).addBox(2.7f, -6.7f, -2.6f, 2.4f, 2.0f, 5.2f),
                PartPose.offset(0.0f, -3.8f, 0.0f));
        p2.addOrReplaceChild("medal", CubeListBuilder.create().texOffs(9, 40).addBox(-1.0f, 0.0f, -0.4f, 2.0f, 2.0f, 0.5f),
                PartPose.offset(0.0f, -3.6f, -2.7f));
        PartDefinition p4 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(35, 35).addBox(-1.5f, -0.8f, -1.4f, 3.0f, 2.0f, 2.8f).texOffs(0, 0).addBox(-3.8f, -8.6f, -3.6f, 7.6f, 8.0f, 7.2f).texOffs(224, 27).addBox(-2.6f, -1.4f, -3.75f, 5.2f, 1.6f, 3.4f),
                PartPose.offset(0.0f, -6.2f, -0.4f));
        p4.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(65, 35).addBox(-1.7f, -0.5f, -0.75f, 3.4f, 1.1f, 2.0f).texOffs(232, 35).addBox(-1.5f, 0.5f, -0.8f, 3.0f, 0.7f, 2.0f),
                PartPose.offsetAndRotation(0.0f, -1.4f, -3.3f, 0.08f, 0.0f, 0.0f));
        p4.addOrReplaceChild("fang_0", CubeListBuilder.create().texOffs(14, 40).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 1.7f, 0.6f),
                PartPose.offset(-1.15f, -1.7f, -3.9f));
        p4.addOrReplaceChild("fang_2", CubeListBuilder.create().texOffs(17, 40).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 1.7f, 0.6f),
                PartPose.offset(1.15f, -1.7f, -3.9f));
        p4.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(119, 35).addBox(-0.55f, -1.0f, -1.0f, 1.1f, 2.4f, 1.2f),
                PartPose.offsetAndRotation(0.0f, -4.2f, -3.5f, 0.1f, 0.0f, 0.0f));
        p4.addOrReplaceChild("scalp", CubeListBuilder.create().texOffs(146, 16).addBox(-4.1f, -0.7f, -2.6f, 8.2f, 2.2f, 6.6f).texOffs(98, 35).addBox(-0.9f, -0.5f, -3.9f, 1.8f, 1.8f, 1.6f).texOffs(72, 16).addBox(-4.05f, 0.8f, 0.2f, 8.1f, 5.4f, 3.7f),
                PartPose.offset(0.0f, -8.4f, 0.0f));
        PartDefinition p10 = p4.addOrReplaceChild("hairb0", CubeListBuilder.create().texOffs(72, 27).addBox(-3.6f, 0.0f, -0.5f, 7.2f, 5.4f, 1.1f),
                PartPose.offsetAndRotation(0.0f, -3.6f, 3.4f, 0.1f, 0.0f, 0.0f));
        p10.addOrReplaceChild("hairb1", CubeListBuilder.create().texOffs(157, 27).addBox(-3.2f, 0.0f, -0.45f, 6.4f, 5.0f, 0.95f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        p4.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(242, 35).addBox(-3.6f, -1.1f, -0.35f, 3.6f, 2.1f, 0.8f).texOffs(78, 40).addBox(-4.8f, -1.0f, -0.25f, 1.6f, 1.1f, 0.6f),
                PartPose.offsetAndRotation(-3.6f, -4.4f, 0.2f, 0.0f, 0.5f, 0.45f));
        p2.addOrReplaceChild("coll_r", CubeListBuilder.create().texOffs(105, 27).addBox(-1.9f, -5.0f, -0.4f, 3.8f, 5.4f, 0.8f),
                PartPose.offsetAndRotation(-2.6f, -6.2f, -0.4f, 0.05f, 0.5f, -0.24f));
        p4.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(0, 40).addBox(0.0f, -1.1f, -0.35f, 3.6f, 2.1f, 0.8f).texOffs(83, 40).addBox(3.2f, -1.0f, -0.25f, 1.6f, 1.1f, 0.6f),
                PartPose.offsetAndRotation(3.6f, -4.4f, 0.2f, 0.0f, -0.5f, -0.45f));
        p2.addOrReplaceChild("coll_l", CubeListBuilder.create().texOffs(115, 27).addBox(-1.9f, -5.0f, -0.4f, 3.8f, 5.4f, 0.8f),
                PartPose.offsetAndRotation(2.6f, -6.2f, -0.4f, 0.05f, -0.5f, 0.24f));
        p2.addOrReplaceChild("coll_b", CubeListBuilder.create().texOffs(89, 27).addBox(-3.4f, -5.4f, -0.4f, 6.8f, 5.8f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -6.2f, 2.0f, -0.14f, 0.0f, 0.0f));
        PartDefinition p17 = p2.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(194, 35).addBox(-8.0f, -0.6f, -0.7f, 8.0f, 1.2f, 1.4f).texOffs(148, 0).addBox(-8.0f, -0.05f, 0.4f, 8.0f, 0.1f, 11.0f),
                PartPose.offsetAndRotation(-1.8f, -4.8f, 2.3f, -1.42f, 0.62f, 0.62f));
        PartDefinition p18 = p17.addOrReplaceChild("wing1_r", CubeListBuilder.create().texOffs(148, 35).addBox(-10.0f, -0.5f, -0.55f, 10.0f, 1.0f, 1.1f).texOffs(60, 0).addBox(-10.0f, -0.04f, 0.3f, 10.0f, 0.1f, 12.0f),
                PartPose.offsetAndRotation(-7.8f, 0.0f, 0.0f, 0.0f, 0.75f, 0.0f));
        p18.addOrReplaceChild("wing2_r", CubeListBuilder.create().texOffs(42, 40).addBox(-8.0f, -0.35f, -0.4f, 8.0f, 0.7f, 0.8f).texOffs(0, 16).addBox(-8.0f, -0.03f, 0.2f, 8.0f, 0.1f, 10.0f),
                PartPose.offsetAndRotation(-9.8f, 0.0f, 0.0f, 0.0f, 0.7f, 0.0f));
        p18.addOrReplaceChild("c_wr", CubeListBuilder.create().texOffs(105, 35).addBox(-0.35f, -0.35f, -2.6f, 0.7f, 0.7f, 2.8f),
                PartPose.offset(0.0f, 0.0f, -0.4f));
        PartDefinition p21 = p2.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(213, 35).addBox(0.0f, -0.6f, -0.7f, 8.0f, 1.2f, 1.4f).texOffs(186, 0).addBox(0.0f, -0.05f, 0.4f, 8.0f, 0.1f, 11.0f),
                PartPose.offsetAndRotation(1.8f, -4.8f, 2.3f, -1.42f, -0.62f, -0.62f));
        PartDefinition p22 = p21.addOrReplaceChild("wing1_l", CubeListBuilder.create().texOffs(171, 35).addBox(0.0f, -0.5f, -0.55f, 10.0f, 1.0f, 1.1f).texOffs(104, 0).addBox(0.0f, -0.04f, 0.3f, 10.0f, 0.1f, 12.0f),
                PartPose.offsetAndRotation(7.8f, 0.0f, 0.0f, 0.0f, -0.75f, 0.0f));
        p22.addOrReplaceChild("wing2_l", CubeListBuilder.create().texOffs(60, 40).addBox(0.0f, -0.35f, -0.4f, 8.0f, 0.7f, 0.8f).texOffs(36, 16).addBox(0.0f, -0.03f, 0.2f, 8.0f, 0.1f, 10.0f),
                PartPose.offsetAndRotation(9.8f, 0.0f, 0.0f, 0.0f, -0.7f, 0.0f));
        p22.addOrReplaceChild("c_wl", CubeListBuilder.create().texOffs(112, 35).addBox(-0.35f, -0.35f, -2.6f, 0.7f, 0.7f, 2.8f),
                PartPose.offset(0.0f, 0.0f, -0.4f));
        p0.addOrReplaceChild("coat_r", CubeListBuilder.create().texOffs(30, 0).addBox(-1.1f, 0.0f, -2.4f, 2.4f, 8.6f, 4.8f),
                PartPose.offsetAndRotation(-2.6f, 0.0f, 0.0f, 0.0f, 0.0f, 0.1f));
        p0.addOrReplaceChild("coat_l", CubeListBuilder.create().texOffs(45, 0).addBox(-1.1f, 0.0f, -2.4f, 2.4f, 8.6f, 4.8f),
                PartPose.offsetAndRotation(2.6f, 0.0f, 0.0f, 0.0f, 0.0f, -0.1f));
        PartDefinition p27 = p0.addOrReplaceChild("cape0", CubeListBuilder.create().texOffs(18, 35).addBox(-3.7f, 0.0f, -0.4f, 7.4f, 4.2f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -0.4f, 2.0f, 0.08f, 0.0f, 0.0f));
        PartDefinition p28 = p27.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(0, 35).addBox(-3.9f, 0.0f, -0.4f, 7.8f, 4.2f, 0.8f),
                PartPose.offset(0.0f, 4.0f, 0.0f));
        p28.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(205, 27).addBox(-4.1f, 0.0f, -0.4f, 8.2f, 4.2f, 0.8f),
                PartPose.offset(0.0f, 4.0f, 0.0f));
        PartDefinition p30 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(122, 16).addBox(-1.45f, -0.6f, -1.55f, 2.9f, 6.4f, 3.1f),
                PartPose.offset(-1.8f, 0.4f, 0.0f));
        PartDefinition p31 = p30.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(228, 16).addBox(-1.3f, -0.4f, -1.4f, 2.6f, 5.3f, 2.8f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p32 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(134, 16).addBox(-1.45f, -0.6f, -1.55f, 2.9f, 6.4f, 3.1f),
                PartPose.offset(1.8f, 0.4f, 0.0f));
        PartDefinition p33 = p32.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(239, 16).addBox(-1.3f, -0.4f, -1.4f, 2.6f, 5.3f, 2.8f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p31.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(172, 27).addBox(-1.55f, -0.5f, -1.6f, 3.1f, 2.1f, 3.3f).texOffs(76, 35).addBox(-1.35f, 0.3f, -3.9f, 2.7f, 1.3f, 2.5f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p35 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(96, 16).addBox(-1.5f, -1.3f, -1.6f, 3.0f, 6.6f, 3.2f),
                PartPose.offset(-4.8f, -5.2f, 0.0f));
        PartDefinition p36 = p35.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(32, 27).addBox(-1.05f, -0.3f, -1.1f, 2.1f, 5.8f, 2.2f).texOffs(198, 16).addBox(-1.8f, -0.6f, -1.9f, 3.6f, 4.8f, 3.8f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        PartDefinition p37 = p36.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(47, 35).addBox(-0.8f, 0.0f, -1.4f, 1.6f, 2.2f, 2.8f),
                PartPose.offset(0.0f, 5.3f, 0.0f));
        PartDefinition p38 = p37.addOrReplaceChild("fing0r", CubeListBuilder.create().texOffs(124, 35).addBox(-0.35f, 0.0f, -0.33f, 0.7f, 2.4f, 0.66f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -1.125f, -0.18f, 0.0f, -0.08f));
        p38.addOrReplaceChild("c_h0r", CubeListBuilder.create().texOffs(26, 40).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 2.2f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 2.2f, 0.0f, 0.0f, 0.0f, -0.25f));
        PartDefinition p40 = p37.addOrReplaceChild("fing1r", CubeListBuilder.create().texOffs(127, 35).addBox(-0.35f, 0.0f, -0.33f, 0.7f, 2.4f, 0.66f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -0.375f, -0.06f, 0.0f, -0.08f));
        p40.addOrReplaceChild("c_h1r", CubeListBuilder.create().texOffs(28, 40).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 2.2f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 2.2f, 0.0f, 0.0f, 0.0f, -0.25f));
        PartDefinition p42 = p37.addOrReplaceChild("fing2r", CubeListBuilder.create().texOffs(130, 35).addBox(-0.35f, 0.0f, -0.33f, 0.7f, 2.4f, 0.66f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.375f, 0.06f, 0.0f, -0.08f));
        p42.addOrReplaceChild("c_h2r", CubeListBuilder.create().texOffs(30, 40).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 2.2f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 2.2f, 0.0f, 0.0f, 0.0f, -0.25f));
        PartDefinition p44 = p37.addOrReplaceChild("fing3r", CubeListBuilder.create().texOffs(133, 35).addBox(-0.35f, 0.0f, -0.33f, 0.7f, 2.4f, 0.66f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 1.125f, 0.18f, 0.0f, -0.08f));
        p44.addOrReplaceChild("c_h3r", CubeListBuilder.create().texOffs(32, 40).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 2.2f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 2.2f, 0.0f, 0.0f, 0.0f, -0.25f));
        p37.addOrReplaceChild("c_tr", CubeListBuilder.create().texOffs(20, 40).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 2.4f, 0.6f),
                PartPose.offsetAndRotation(0.5f, 0.5f, -1.3f, -0.5f, 0.0f, -0.4f));
        p33.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(185, 27).addBox(-1.55f, -0.5f, -1.6f, 3.1f, 2.1f, 3.3f).texOffs(87, 35).addBox(-1.35f, 0.3f, -3.9f, 2.7f, 1.3f, 2.5f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p48 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(109, 16).addBox(-1.5f, -1.3f, -1.6f, 3.0f, 6.6f, 3.2f),
                PartPose.offset(4.8f, -5.2f, 0.0f));
        PartDefinition p49 = p48.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(41, 27).addBox(-1.05f, -0.3f, -1.1f, 2.1f, 5.8f, 2.2f).texOffs(213, 16).addBox(-1.8f, -0.6f, -1.9f, 3.6f, 4.8f, 3.8f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        PartDefinition p50 = p49.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(56, 35).addBox(-0.8f, 0.0f, -1.4f, 1.6f, 2.2f, 2.8f),
                PartPose.offset(0.0f, 5.3f, 0.0f));
        PartDefinition p51 = p50.addOrReplaceChild("fing0l", CubeListBuilder.create().texOffs(136, 35).addBox(-0.35f, 0.0f, -0.33f, 0.7f, 2.4f, 0.66f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -1.125f, -0.18f, 0.0f, 0.08f));
        p51.addOrReplaceChild("c_h0l", CubeListBuilder.create().texOffs(34, 40).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 2.2f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 2.2f, 0.0f, 0.0f, 0.0f, 0.25f));
        PartDefinition p53 = p50.addOrReplaceChild("fing1l", CubeListBuilder.create().texOffs(139, 35).addBox(-0.35f, 0.0f, -0.33f, 0.7f, 2.4f, 0.66f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -0.375f, -0.06f, 0.0f, 0.08f));
        p53.addOrReplaceChild("c_h1l", CubeListBuilder.create().texOffs(36, 40).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 2.2f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 2.2f, 0.0f, 0.0f, 0.0f, 0.25f));
        PartDefinition p55 = p50.addOrReplaceChild("fing2l", CubeListBuilder.create().texOffs(142, 35).addBox(-0.35f, 0.0f, -0.33f, 0.7f, 2.4f, 0.66f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.375f, 0.06f, 0.0f, 0.08f));
        p55.addOrReplaceChild("c_h2l", CubeListBuilder.create().texOffs(38, 40).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 2.2f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 2.2f, 0.0f, 0.0f, 0.0f, 0.25f));
        PartDefinition p57 = p50.addOrReplaceChild("fing3l", CubeListBuilder.create().texOffs(145, 35).addBox(-0.35f, 0.0f, -0.33f, 0.7f, 2.4f, 0.66f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 1.125f, 0.18f, 0.0f, 0.08f));
        p57.addOrReplaceChild("c_h3l", CubeListBuilder.create().texOffs(40, 40).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 2.2f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 2.2f, 0.0f, 0.0f, 0.0f, 0.25f));
        p50.addOrReplaceChild("c_tl", CubeListBuilder.create().texOffs(23, 40).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 2.4f, 0.6f),
                PartPose.offsetAndRotation(-0.5f, 0.5f, -1.3f, -0.5f, 0.0f, 0.4f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
