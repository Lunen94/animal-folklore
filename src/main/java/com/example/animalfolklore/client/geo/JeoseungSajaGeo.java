package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** jeoseung_saja (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class JeoseungSajaGeo {
    private JeoseungSajaGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;git_r=hips/waist/chest/git_r;git_l=hips/waist/chest/git_l;rib0=hips/waist/chest/rib0;rib1=hips/waist/chest/rib0/rib1;head=hips/waist/chest/head;scalp=hips/waist/chest/head/scalp;hat=hips/waist/chest/head/hat;beadr0=hips/waist/chest/head/hat/beadr0;beadr1=hips/waist/chest/head/hat/beadr0/beadr1;beadl0=hips/waist/chest/head/hat/beadl0;beadl1=hips/waist/chest/head/hat/beadl0/beadl1;skirtf0=hips/skirtf0;skirtf1=hips/skirtf0/skirtf1;skirtb0=hips/skirtb0;skirtb1=hips/skirtb0/skirtb1;skirtr0=hips/skirtr0;skirtr1=hips/skirtr0/skirtr1;skirtl0=hips/skirtl0;skirtl1=hips/skirtl0/skirtl1;over0=hips/over0;over1=hips/over0/over1;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;right_foot=hips/right_leg/right_shin/right_foot;left_foot=hips/left_leg/left_shin/left_foot;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;sleeve_r=hips/waist/chest/right_arm/right_fore/sleeve_r;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;sleeve_l=hips/waist/chest/left_arm/left_fore/sleeve_l;left_hand=hips/waist/chest/left_arm/left_fore/left_hand;cape0=hips/waist/chest/cape0;cape1=hips/waist/chest/cape0/cape1;cape2=hips/waist/chest/cape0/cape1/cape2;cape3=hips/waist/chest/cape0/cape1/cape2/cape3;scroll=hips/waist/chest/left_arm/left_fore/left_hand/scroll;page=hips/waist/chest/left_arm/left_fore/left_hand/scroll/page";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(180, 16).addBox(-3.7f, -1.6f, -2.1f, 7.4f, 3.0f, 4.2f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(75, 16).addBox(-3.6f, -4.2f, -1.95f, 7.2f, 4.8f, 3.9f).texOffs(124, 26).addBox(-3.9f, -4.7f, -2.25f, 7.8f, 1.3f, 4.5f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(147, 0).addBox(-4.1f, -6.0f, -2.15f, 8.2f, 6.4f, 4.3f),
                PartPose.offset(0.0f, -3.8f, 0.0f));
        p2.addOrReplaceChild("git_r", CubeListBuilder.create().texOffs(116, 26).addBox(-0.6f, -2.6f, -0.2f, 1.2f, 6.0f, 0.5f),
                PartPose.offsetAndRotation(-1.4f, -4.0f, -2.35f, 0.0f, 0.0f, -0.42f));
        p2.addOrReplaceChild("git_l", CubeListBuilder.create().texOffs(120, 26).addBox(-0.6f, -2.6f, -0.2f, 1.2f, 6.0f, 0.5f),
                PartPose.offsetAndRotation(1.4f, -4.0f, -2.35f, 0.0f, 0.0f, 0.42f));
        PartDefinition p5 = p2.addOrReplaceChild("rib0", CubeListBuilder.create().texOffs(50, 34).addBox(-0.55f, 0.0f, -0.15f, 1.1f, 5.0f, 0.3f),
                PartPose.offsetAndRotation(0.9f, -1.4f, -2.6f, -0.05f, 0.0f, 0.1f));
        p5.addOrReplaceChild("rib1", CubeListBuilder.create().texOffs(53, 34).addBox(-0.55f, 0.0f, -0.13f, 1.1f, 5.2f, 0.26f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p7 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(78, 34).addBox(-1.3f, -0.8f, -1.2f, 2.6f, 2.0f, 2.4f).texOffs(61, 0).addBox(-3.5f, -8.0f, -3.3f, 7.0f, 8.0f, 6.6f),
                PartPose.offset(0.0f, -5.8f, -0.4f));
        p7.addOrReplaceChild("scalp", CubeListBuilder.create().texOffs(98, 16).addBox(-3.7f, 0.8f, -0.4f, 7.4f, 4.6f, 4.0f),
                PartPose.offset(0.0f, -8.0f, 0.0f));
        PartDefinition p9 = p7.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(0, 0).addBox(-7.6f, -0.2f, -7.6f, 15.2f, 0.35f, 15.2f).texOffs(0, 16).addBox(-2.9f, -4.2f, -2.9f, 5.8f, 4.2f, 5.8f).texOffs(155, 16).addBox(-3.1f, -1.2f, -3.1f, 6.2f, 1.0f, 6.2f).texOffs(170, 26).addBox(-2.5f, -4.7f, -2.5f, 5.0f, 0.7f, 5.0f).texOffs(46, 16).addBox(-3.65f, -0.1f, -3.6f, 7.3f, 1.1f, 7.2f),
                PartPose.offsetAndRotation(0.0f, -7.0f, 0.0f, -0.05f, 0.0f, 0.0f));
        PartDefinition p10 = p9.addOrReplaceChild("beadr0", CubeListBuilder.create().texOffs(49, 26).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 7.4f, 0.6f),
                PartPose.offsetAndRotation(-3.95f, 0.0f, -2.4f, 0.0f, 0.0f, -0.06f));
        p10.addOrReplaceChild("beadr1", CubeListBuilder.create().texOffs(52, 26).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 6.6f, 0.6f),
                PartPose.offsetAndRotation(0.0f, 7.2f, 0.0f, 0.0f, 0.0f, -0.16f));
        PartDefinition p12 = p9.addOrReplaceChild("beadl0", CubeListBuilder.create().texOffs(55, 26).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 7.4f, 0.6f),
                PartPose.offsetAndRotation(3.95f, 0.0f, -2.4f, 0.0f, 0.0f, 0.06f));
        p12.addOrReplaceChild("beadl1", CubeListBuilder.create().texOffs(58, 26).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 6.6f, 0.6f),
                PartPose.offsetAndRotation(0.0f, 7.2f, 0.0f, 0.0f, 0.0f, 0.16f));
        PartDefinition p14 = p0.addOrReplaceChild("skirtf0", CubeListBuilder.create().texOffs(204, 16).addBox(-4.2f, 0.0f, -0.4f, 8.4f, 6.4f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -0.8f, -2.5f, -0.078f, 0.0f, 0.0f));
        p14.addOrReplaceChild("skirtf1", CubeListBuilder.create().texOffs(61, 26).addBox(-4.7f, 0.0f, -0.4f, 9.4f, 5.6f, 0.9f),
                PartPose.offset(0.0f, 6.2f, 0.0f));
        PartDefinition p16 = p0.addOrReplaceChild("skirtb0", CubeListBuilder.create().texOffs(223, 16).addBox(-4.2f, 0.0f, -0.4f, 8.4f, 6.4f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -0.8f, 2.5f, 0.13f, 0.0f, 0.0f));
        p16.addOrReplaceChild("skirtb1", CubeListBuilder.create().texOffs(82, 26).addBox(-4.7f, 0.0f, -0.4f, 9.4f, 5.6f, 0.9f),
                PartPose.offset(0.0f, 6.2f, 0.0f));
        PartDefinition p18 = p0.addOrReplaceChild("skirtr0", CubeListBuilder.create().texOffs(119, 0).addBox(-0.45f, 0.0f, -2.9f, 0.9f, 6.4f, 5.8f),
                PartPose.offsetAndRotation(-3.8f, -0.8f, 0.0f, 0.0f, 0.0f, 0.13f));
        p18.addOrReplaceChild("skirtr1", CubeListBuilder.create().texOffs(89, 0).addBox(-0.4f, 0.0f, -3.3f, 0.8f, 5.6f, 6.6f),
                PartPose.offset(0.0f, 6.2f, 0.0f));
        PartDefinition p20 = p0.addOrReplaceChild("skirtl0", CubeListBuilder.create().texOffs(133, 0).addBox(-0.45f, 0.0f, -2.9f, 0.9f, 6.4f, 5.8f),
                PartPose.offsetAndRotation(3.8f, -0.8f, 0.0f, 0.0f, 0.0f, -0.13f));
        p20.addOrReplaceChild("skirtl1", CubeListBuilder.create().texOffs(104, 0).addBox(-0.4f, 0.0f, -3.3f, 0.8f, 5.6f, 6.6f),
                PartPose.offset(0.0f, 6.2f, 0.0f));
        PartDefinition p22 = p0.addOrReplaceChild("over0", CubeListBuilder.create().texOffs(36, 34).addBox(-1.4f, 0.0f, -0.2f, 2.8f, 5.6f, 0.4f),
                PartPose.offsetAndRotation(0.0f, -1.0f, -2.9f, -0.05f, 0.0f, 0.0f));
        p22.addOrReplaceChild("over1", CubeListBuilder.create().texOffs(43, 34).addBox(-1.4f, 0.0f, -0.2f, 2.8f, 5.0f, 0.4f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p24 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(24, 16).addBox(-1.3f, -0.6f, -1.4f, 2.6f, 6.4f, 2.8f),
                PartPose.offset(-1.8f, 0.4f, 0.0f));
        PartDefinition p25 = p24.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(15, 26).addBox(-1.15f, -0.4f, -1.25f, 2.3f, 5.3f, 2.5f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p26 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(35, 16).addBox(-1.3f, -0.6f, -1.4f, 2.6f, 6.4f, 2.8f),
                PartPose.offset(1.8f, 0.4f, 0.0f));
        PartDefinition p27 = p26.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(25, 26).addBox(-1.15f, -0.4f, -1.25f, 2.3f, 5.3f, 2.5f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p25.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(56, 34).addBox(-1.25f, -0.4f, -1.3f, 2.5f, 2.0f, 2.7f).texOffs(102, 34).addBox(-1.3f, 0.5f, -3.0f, 2.6f, 1.1f, 2.2f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        p27.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(67, 34).addBox(-1.25f, -0.4f, -1.3f, 2.5f, 2.0f, 2.7f).texOffs(112, 34).addBox(-1.3f, 0.5f, -3.0f, 2.6f, 1.1f, 2.2f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p30 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(172, 0).addBox(-1.8f, -1.3f, -1.9f, 3.6f, 6.6f, 3.8f),
                PartPose.offset(-4.9f, -4.8f, 0.0f));
        PartDefinition p31 = p30.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(35, 26).addBox(-0.8f, 0.0f, -0.85f, 1.6f, 6.0f, 1.7f).texOffs(121, 16).addBox(-2.05f, -0.5f, -2.1f, 4.1f, 4.4f, 4.2f).texOffs(0, 34).addBox(-2.2f, 3.1f, -2.25f, 4.4f, 1.4f, 4.5f),
                PartPose.offset(0.0f, 4.9f, 0.0f));
        p31.addOrReplaceChild("sleeve_r", CubeListBuilder.create().texOffs(187, 0).addBox(-2.0f, 0.0f, -0.9f, 4.0f, 7.0f, 3.48f),
                PartPose.offset(0.0f, 2.7f, 0.5f));
        PartDefinition p33 = p31.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(88, 34).addBox(-0.6f, 0.0f, -1.1f, 1.2f, 1.9f, 2.2f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p34 = p33.addOrReplaceChild("fing0r", CubeListBuilder.create().texOffs(122, 34).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.87f, -0.135f, 0.0f, -0.06f));
        p34.addOrReplaceChild("c_h0r", CubeListBuilder.create().texOffs(146, 34).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.2f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p36 = p33.addOrReplaceChild("fing1r", CubeListBuilder.create().texOffs(125, 34).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.29f, -0.045f, 0.0f, -0.06f));
        p36.addOrReplaceChild("c_h1r", CubeListBuilder.create().texOffs(148, 34).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.2f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p38 = p33.addOrReplaceChild("fing2r", CubeListBuilder.create().texOffs(128, 34).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.29f, 0.045f, 0.0f, -0.06f));
        p38.addOrReplaceChild("c_h2r", CubeListBuilder.create().texOffs(150, 34).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.2f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p40 = p33.addOrReplaceChild("fing3r", CubeListBuilder.create().texOffs(131, 34).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.87f, 0.135f, 0.0f, -0.06f));
        p40.addOrReplaceChild("c_h3r", CubeListBuilder.create().texOffs(152, 34).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.2f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p42 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(202, 0).addBox(-1.8f, -1.3f, -1.9f, 3.6f, 6.6f, 3.8f),
                PartPose.offset(4.9f, -4.8f, 0.0f));
        PartDefinition p43 = p42.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(42, 26).addBox(-0.8f, 0.0f, -0.85f, 1.6f, 6.0f, 1.7f).texOffs(138, 16).addBox(-2.05f, -0.5f, -2.1f, 4.1f, 4.4f, 4.2f).texOffs(18, 34).addBox(-2.2f, 3.1f, -2.25f, 4.4f, 1.4f, 4.5f),
                PartPose.offset(0.0f, 4.9f, 0.0f));
        p43.addOrReplaceChild("sleeve_l", CubeListBuilder.create().texOffs(217, 0).addBox(-2.0f, 0.0f, -0.9f, 4.0f, 7.0f, 3.48f),
                PartPose.offset(0.0f, 2.7f, 0.5f));
        PartDefinition p45 = p43.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(95, 34).addBox(-0.6f, 0.0f, -1.1f, 1.2f, 1.9f, 2.2f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p46 = p45.addOrReplaceChild("fing0l", CubeListBuilder.create().texOffs(134, 34).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.87f, -0.135f, 0.0f, 0.06f));
        p46.addOrReplaceChild("c_h0l", CubeListBuilder.create().texOffs(154, 34).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.2f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p48 = p45.addOrReplaceChild("fing1l", CubeListBuilder.create().texOffs(137, 34).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.29f, -0.045f, 0.0f, 0.06f));
        p48.addOrReplaceChild("c_h1l", CubeListBuilder.create().texOffs(156, 34).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.2f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p50 = p45.addOrReplaceChild("fing2l", CubeListBuilder.create().texOffs(140, 34).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.29f, 0.045f, 0.0f, 0.06f));
        p50.addOrReplaceChild("c_h2l", CubeListBuilder.create().texOffs(158, 34).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.2f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p52 = p45.addOrReplaceChild("fing3l", CubeListBuilder.create().texOffs(143, 34).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.87f, 0.135f, 0.0f, 0.06f));
        p52.addOrReplaceChild("c_h3l", CubeListBuilder.create().texOffs(160, 34).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.2f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p54 = p2.addOrReplaceChild("cape0", CubeListBuilder.create().texOffs(230, 26).addBox(-4.2f, 0.0f, -0.4f, 8.4f, 4.8f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -5.6f, 2.3f, 0.06f, 0.0f, 0.0f));
        PartDefinition p55 = p54.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(190, 26).addBox(-4.35f, 0.0f, -0.4f, 8.7f, 4.8f, 0.8f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p56 = p55.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(210, 26).addBox(-4.5f, 0.0f, -0.4f, 9.0f, 4.8f, 0.8f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        p56.addOrReplaceChild("cape3", CubeListBuilder.create().texOffs(149, 26).addBox(-4.65f, 0.0f, -0.4f, 9.3f, 4.8f, 0.8f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p58 = p45.addOrReplaceChild("scroll", CubeListBuilder.create().texOffs(103, 26).addBox(-0.6f, -0.6f, -2.6f, 1.2f, 1.2f, 5.2f).texOffs(0, 26).addBox(-0.45f, -0.45f, -3.2f, 0.9f, 0.9f, 6.4f),
                PartPose.offset(0.0f, 1.6f, -0.4f));
        p58.addOrReplaceChild("page", CubeListBuilder.create().texOffs(232, 0).addBox(-0.12f, 0.0f, -2.2f, 0.24f, 6.4f, 4.4f),
                PartPose.offset(0.0f, 0.5f, 0.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
