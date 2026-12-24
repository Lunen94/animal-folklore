package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** humbaba (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class HumbabaGeo {
    private HumbabaGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;head=hips/waist/chest/head;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;right_foot=hips/right_leg/right_shin/right_foot;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;left_hand=hips/waist/chest/left_arm/left_fore/left_hand;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;left_foot=hips/left_leg/left_shin/left_foot;bark_ch=hips/waist/chest/bark_ch;kilt=hips/kilt;mane=hips/waist/chest/head/mane;tuftm0=hips/waist/chest/head/tuftm0;tuftm1=hips/waist/chest/head/tuftm1;tuftm2=hips/waist/chest/head/tuftm2;tuftm3=hips/waist/chest/head/tuftm3;tuftm4=hips/waist/chest/head/tuftm4;tuftm5=hips/waist/chest/head/tuftm5;tuftm6=hips/waist/chest/head/tuftm6;tuftm7=hips/waist/chest/head/tuftm7;tuftm8=hips/waist/chest/head/tuftm8;beard0=hips/waist/chest/head/beard0;shpad_r=hips/waist/chest/right_arm/shpad_r;shpad_l=hips/waist/chest/left_arm/shpad_l;tail0=hips/tail0;tail1=hips/tail0/tail1;tail2=hips/tail0/tail1/tail2;tail3=hips/tail0/tail1/tail2/tail3;tail4=hips/tail0/tail1/tail2/tail3/tail4;tail5=hips/tail0/tail1/tail2/tail3/tail4/tail5;snake=hips/tail0/tail1/tail2/tail3/tail4/tail5/snake;sjaw=hips/tail0/tail1/tail2/tail3/tail4/tail5/snake/sjaw;aura0=hips/aura0;aura1=hips/aura1;aura2=hips/aura2;aura3=hips/aura3;aura4=hips/aura4;aura5=hips/aura5;aura6=hips/aura6";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(198, 16).addBox(-4.7f, -1.4f, -2.9f, 9.4f, 3.0f, 5.8f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(211, 0).addBox(-4.5f, -4.4f, -2.8f, 9.0f, 4.8f, 5.6f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(65, 0).addBox(-5.3f, -7.2f, -3.2f, 10.6f, 7.8f, 6.4f),
                PartPose.offset(0.0f, -4.0f, 0.0f));
        PartDefinition p3 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(86, 36).addBox(-1.7f, -0.8f, -1.6f, 3.4f, 1.6f, 3.2f).texOffs(33, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f),
                PartPose.offset(0.0f, -7.0f, 0.0f));
        PartDefinition p4 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(148, 0).addBox(-2.4f, -1.6f, -2.4f, 4.8f, 7.4f, 4.8f),
                PartPose.offset(-7.2f, -5.6f, 0.0f));
        PartDefinition p5 = p4.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(90, 16).addBox(-2.2f, -0.3f, -2.2f, 4.4f, 5.4f, 4.4f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p6 = p5.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(134, 27).addBox(-1.5f, 0.0f, -1.6f, 3.0f, 2.6f, 3.2f).texOffs(169, 42).addBox(1.4f, 0.3f, -1.2f, 1.0f, 1.6f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p7 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.4f, -0.6f, -2.4f, 4.8f, 6.2f, 4.8f),
                PartPose.offset(-2.15f, 1.0f, 0.0f));
        PartDefinition p8 = p7.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(108, 16).addBox(-2.2f, -0.3f, -2.2f, 4.4f, 5.4f, 4.4f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p9 = p8.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(229, 16).addBox(-2.5f, -0.6f, -3.8f, 5.0f, 1.8f, 6.6f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p10 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(168, 0).addBox(-2.4f, -1.6f, -2.4f, 4.8f, 7.4f, 4.8f),
                PartPose.offset(7.2f, -5.6f, 0.0f));
        PartDefinition p11 = p10.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(126, 16).addBox(-2.2f, -0.3f, -2.2f, 4.4f, 5.4f, 4.4f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p12 = p11.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(147, 27).addBox(-1.5f, 0.0f, -1.6f, 3.0f, 2.6f, 3.2f).texOffs(174, 42).addBox(-2.4f, 0.3f, -1.2f, 1.0f, 1.6f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p13 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(20, 16).addBox(-2.4f, -0.6f, -2.4f, 4.8f, 6.2f, 4.8f),
                PartPose.offset(2.15f, 1.0f, 0.0f));
        PartDefinition p14 = p13.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(144, 16).addBox(-2.2f, -0.3f, -2.2f, 4.4f, 5.4f, 4.4f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p15 = p14.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(0, 27).addBox(-2.5f, -0.6f, -3.8f, 5.0f, 1.8f, 6.6f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p2.addOrReplaceChild("bark_ch", CubeListBuilder.create().texOffs(124, 0).addBox(-5.6f, -7.6f, -3.7f, 4.4f, 5.6f, 7.4f).texOffs(188, 0).addBox(1.6f, -7.4f, -3.6f, 4.0f, 4.8f, 7.2f).texOffs(94, 42).addBox(-3.0f, -3.0f, -3.6f, 6.0f, 3.0f, 0.8f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p0.addOrReplaceChild("kilt", CubeListBuilder.create().texOffs(162, 16).addBox(-5.4f, 0.0f, -3.4f, 10.8f, 2.0f, 6.8f).texOffs(92, 27).addBox(-5.0f, 1.6f, -3.2f, 10.0f, 5.0f, 0.1f).texOffs(113, 27).addBox(-5.0f, 1.6f, 3.2f, 10.0f, 5.0f, 0.1f),
                PartPose.offset(0.0f, -0.6f, 0.0f));
        p3.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(0, 0).addBox(-5.6f, -5.4f, -2.0f, 11.2f, 11.0f, 5.0f).texOffs(99, 0).addBox(-4.9f, -4.8f, 2.6f, 9.8f, 11.0f, 2.4f).texOffs(61, 36).addBox(-4.4f, -5.0f, -4.6f, 8.8f, 1.6f, 3.4f),
                PartPose.offset(0.0f, -4.0f, 0.4f));
        p3.addOrReplaceChild("tuftm0", CubeListBuilder.create().texOffs(231, 27).addBox(-1.7f, -5.0f, 0.0f, 3.4f, 5.4f, 0.0f),
                PartPose.offsetAndRotation(-5.0f, -4.0f, -0.6f, 0.0f, 0.0f, 4.7124f));
        p3.addOrReplaceChild("tuftm1", CubeListBuilder.create().texOffs(238, 27).addBox(-1.7f, -5.0f, 0.0f, 3.4f, 5.4f, 0.0f),
                PartPose.offsetAndRotation(-4.6194f, -5.9134f, -0.6f, 0.0f, 0.0f, 5.1051f));
        p3.addOrReplaceChild("tuftm2", CubeListBuilder.create().texOffs(245, 27).addBox(-1.7f, -5.0f, 0.0f, 3.4f, 5.4f, 0.0f),
                PartPose.offsetAndRotation(-3.5355f, -7.5355f, -0.6f, 0.0f, 0.0f, 5.4978f));
        p3.addOrReplaceChild("tuftm3", CubeListBuilder.create().texOffs(0, 36).addBox(-1.7f, -5.0f, 0.0f, 3.4f, 5.4f, 0.0f),
                PartPose.offsetAndRotation(-1.9134f, -8.6194f, -0.6f, 0.0f, 0.0f, 5.8905f));
        p3.addOrReplaceChild("tuftm4", CubeListBuilder.create().texOffs(7, 36).addBox(-1.7f, -5.0f, 0.0f, 3.4f, 5.4f, 0.0f),
                PartPose.offsetAndRotation(-0.0f, -9.0f, -0.6f, 0.0f, 0.0f, 6.2832f));
        p3.addOrReplaceChild("tuftm5", CubeListBuilder.create().texOffs(14, 36).addBox(-1.7f, -5.0f, 0.0f, 3.4f, 5.4f, 0.0f),
                PartPose.offsetAndRotation(1.9134f, -8.6194f, -0.6f, 0.0f, 0.0f, 6.6759f));
        p3.addOrReplaceChild("tuftm6", CubeListBuilder.create().texOffs(21, 36).addBox(-1.7f, -5.0f, 0.0f, 3.4f, 5.4f, 0.0f),
                PartPose.offsetAndRotation(3.5355f, -7.5355f, -0.6f, 0.0f, 0.0f, 7.0686f));
        p3.addOrReplaceChild("tuftm7", CubeListBuilder.create().texOffs(28, 36).addBox(-1.7f, -5.0f, 0.0f, 3.4f, 5.4f, 0.0f),
                PartPose.offsetAndRotation(4.6194f, -5.9134f, -0.6f, 0.0f, 0.0f, 7.4613f));
        p3.addOrReplaceChild("tuftm8", CubeListBuilder.create().texOffs(35, 36).addBox(-1.7f, -5.0f, 0.0f, 3.4f, 5.4f, 0.0f),
                PartPose.offsetAndRotation(5.0f, -4.0f, -0.6f, 0.0f, 0.0f, 7.854f));
        p3.addOrReplaceChild("beard0", CubeListBuilder.create().texOffs(24, 27).addBox(-3.4f, 0.0f, -0.3f, 6.8f, 6.0f, 0.6f),
                PartPose.offsetAndRotation(0.0f, -0.4f, -4.0f, 0.08f, 0.0f, 0.0f));
        PartDefinition p29 = p3.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(52, 27).addBox(-1.3f, -3.4f, -1.3f, 2.6f, 3.8f, 2.6f),
                PartPose.offsetAndRotation(-3.8f, -7.0f, -0.6f, 0.0f, 0.0f, -1.35f));
        PartDefinition p30 = p29.addOrReplaceChild("horn1_r", CubeListBuilder.create().texOffs(74, 27).addBox(-1.05f, -3.8f, -1.05f, 2.1f, 4.0f, 2.1f),
                PartPose.offsetAndRotation(0.0f, -3.1f, 0.0f, -0.15f, 0.0f, 0.6f));
        p30.addOrReplaceChild("horn2_r", CubeListBuilder.create().texOffs(42, 36).addBox(-0.7f, -4.0f, -0.7f, 1.4f, 4.2f, 1.4f),
                PartPose.offsetAndRotation(0.0f, -3.5f, 0.0f, -0.2f, 0.0f, 0.65f));
        PartDefinition p32 = p4.addOrReplaceChild("shpad_r", CubeListBuilder.create().texOffs(40, 16).addBox(-3.2f, -1.6f, -3.0f, 6.4f, 3.4f, 6.0f).texOffs(113, 36).addBox(-2.8f, 1.4f, -2.7f, 5.6f, 4.4f, 0.1f),
                PartPose.offsetAndRotation(-0.4f, -1.4f, 0.0f, 0.0f, 0.0f, -0.15f));
        p32.addOrReplaceChild("twig0_r", CubeListBuilder.create().texOffs(78, 42).addBox(-0.4f, -3.6f, -0.4f, 0.8f, 4.0f, 0.8f).texOffs(125, 36).addBox(-1.6f, -4.6f, -1.2f, 3.2f, 1.8f, 2.4f),
                PartPose.offsetAndRotation(-0.4f, -1.4f, -1.6f, -0.25f, 0.0f, -0.3f));
        p32.addOrReplaceChild("twig1_r", CubeListBuilder.create().texOffs(82, 42).addBox(-0.4f, -3.1f, -0.4f, 0.8f, 3.5f, 0.8f).texOffs(137, 36).addBox(-1.6f, -4.1f, -1.2f, 3.2f, 1.8f, 2.4f),
                PartPose.offsetAndRotation(-1.1f, -1.4f, 0.0f, 0.0f, 0.0f, -0.5f));
        p32.addOrReplaceChild("twig2_r", CubeListBuilder.create().texOffs(131, 42).addBox(-0.4f, -2.6f, -0.4f, 0.8f, 3.0f, 0.8f).texOffs(149, 36).addBox(-1.6f, -3.6f, -1.2f, 3.2f, 1.8f, 2.4f),
                PartPose.offsetAndRotation(-1.8f, -1.4f, 1.6f, 0.25f, 0.0f, -0.7f));
        p6.addOrReplaceChild("c_a0r", CubeListBuilder.create().texOffs(139, 42).addBox(-0.32f, 0.0f, -0.4f, 0.64f, 2.6f, 0.8f),
                PartPose.offsetAndRotation(-1.275f, 2.2f, -1.2f, 0.45f, 0.0f, 0.0f));
        p6.addOrReplaceChild("c_a1r", CubeListBuilder.create().texOffs(142, 42).addBox(-0.32f, 0.0f, -0.4f, 0.64f, 2.6f, 0.8f),
                PartPose.offsetAndRotation(-0.425f, 2.2f, -1.2f, 0.45f, 0.0f, 0.0f));
        p6.addOrReplaceChild("c_a2r", CubeListBuilder.create().texOffs(145, 42).addBox(-0.32f, 0.0f, -0.4f, 0.64f, 2.6f, 0.8f),
                PartPose.offsetAndRotation(0.425f, 2.2f, -1.2f, 0.45f, 0.0f, 0.0f));
        p6.addOrReplaceChild("c_a3r", CubeListBuilder.create().texOffs(148, 42).addBox(-0.32f, 0.0f, -0.4f, 0.64f, 2.6f, 0.8f),
                PartPose.offsetAndRotation(1.275f, 2.2f, -1.2f, 0.45f, 0.0f, 0.0f));
        p9.addOrReplaceChild("c_f0r", CubeListBuilder.create().texOffs(30, 42).addBox(-0.5f, -0.5f, -2.4f, 1.0f, 1.4f, 2.8f),
                PartPose.offsetAndRotation(-1.6f, 0.4f, -3.4f, 0.25f, 0.2f, 0.0f));
        p9.addOrReplaceChild("c_f1r", CubeListBuilder.create().texOffs(38, 42).addBox(-0.5f, -0.5f, -2.4f, 1.0f, 1.4f, 2.8f),
                PartPose.offsetAndRotation(0.0f, 0.4f, -3.4f, 0.25f, 0.0f, 0.0f));
        p9.addOrReplaceChild("c_f2r", CubeListBuilder.create().texOffs(46, 42).addBox(-0.5f, -0.5f, -2.4f, 1.0f, 1.4f, 2.8f),
                PartPose.offsetAndRotation(1.6f, 0.4f, -3.4f, 0.25f, -0.2f, 0.0f));
        p9.addOrReplaceChild("c_hr", CubeListBuilder.create().texOffs(117, 42).addBox(-0.45f, -0.4f, 0.0f, 0.9f, 1.2f, 2.4f),
                PartPose.offsetAndRotation(0.0f, 0.3f, 2.2f, -0.2f, 0.0f, 0.0f));
        PartDefinition p44 = p3.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(63, 27).addBox(-1.3f, -3.4f, -1.3f, 2.6f, 3.8f, 2.6f),
                PartPose.offsetAndRotation(3.8f, -7.0f, -0.6f, 0.0f, 0.0f, 1.35f));
        PartDefinition p45 = p44.addOrReplaceChild("horn1_l", CubeListBuilder.create().texOffs(83, 27).addBox(-1.05f, -3.8f, -1.05f, 2.1f, 4.0f, 2.1f),
                PartPose.offsetAndRotation(0.0f, -3.1f, 0.0f, -0.15f, 0.0f, -0.6f));
        p45.addOrReplaceChild("horn2_l", CubeListBuilder.create().texOffs(48, 36).addBox(-0.7f, -4.0f, -0.7f, 1.4f, 4.2f, 1.4f),
                PartPose.offsetAndRotation(0.0f, -3.5f, 0.0f, -0.2f, 0.0f, -0.65f));
        PartDefinition p47 = p10.addOrReplaceChild("shpad_l", CubeListBuilder.create().texOffs(65, 16).addBox(-3.2f, -1.6f, -3.0f, 6.4f, 3.4f, 6.0f).texOffs(161, 36).addBox(-2.8f, 1.4f, -2.7f, 5.6f, 4.4f, 0.1f),
                PartPose.offsetAndRotation(0.4f, -1.4f, 0.0f, 0.0f, 0.0f, 0.15f));
        p47.addOrReplaceChild("twig0_l", CubeListBuilder.create().texOffs(86, 42).addBox(-0.4f, -3.6f, -0.4f, 0.8f, 4.0f, 0.8f).texOffs(173, 36).addBox(-1.6f, -4.6f, -1.2f, 3.2f, 1.8f, 2.4f),
                PartPose.offsetAndRotation(0.4f, -1.4f, -1.6f, -0.25f, 0.0f, 0.3f));
        p47.addOrReplaceChild("twig1_l", CubeListBuilder.create().texOffs(90, 42).addBox(-0.4f, -3.1f, -0.4f, 0.8f, 3.5f, 0.8f).texOffs(185, 36).addBox(-1.6f, -4.1f, -1.2f, 3.2f, 1.8f, 2.4f),
                PartPose.offsetAndRotation(1.1f, -1.4f, 0.0f, 0.0f, 0.0f, 0.5f));
        p47.addOrReplaceChild("twig2_l", CubeListBuilder.create().texOffs(135, 42).addBox(-0.4f, -2.6f, -0.4f, 0.8f, 3.0f, 0.8f).texOffs(197, 36).addBox(-1.6f, -3.6f, -1.2f, 3.2f, 1.8f, 2.4f),
                PartPose.offsetAndRotation(1.8f, -1.4f, 1.6f, 0.25f, 0.0f, 0.7f));
        p12.addOrReplaceChild("c_a0l", CubeListBuilder.create().texOffs(151, 42).addBox(-0.32f, 0.0f, -0.4f, 0.64f, 2.6f, 0.8f),
                PartPose.offsetAndRotation(-1.275f, 2.2f, -1.2f, 0.45f, 0.0f, 0.0f));
        p12.addOrReplaceChild("c_a1l", CubeListBuilder.create().texOffs(154, 42).addBox(-0.32f, 0.0f, -0.4f, 0.64f, 2.6f, 0.8f),
                PartPose.offsetAndRotation(-0.425f, 2.2f, -1.2f, 0.45f, 0.0f, 0.0f));
        p12.addOrReplaceChild("c_a2l", CubeListBuilder.create().texOffs(157, 42).addBox(-0.32f, 0.0f, -0.4f, 0.64f, 2.6f, 0.8f),
                PartPose.offsetAndRotation(0.425f, 2.2f, -1.2f, 0.45f, 0.0f, 0.0f));
        p12.addOrReplaceChild("c_a3l", CubeListBuilder.create().texOffs(160, 42).addBox(-0.32f, 0.0f, -0.4f, 0.64f, 2.6f, 0.8f),
                PartPose.offsetAndRotation(1.275f, 2.2f, -1.2f, 0.45f, 0.0f, 0.0f));
        p15.addOrReplaceChild("c_f0l", CubeListBuilder.create().texOffs(54, 42).addBox(-0.5f, -0.5f, -2.4f, 1.0f, 1.4f, 2.8f),
                PartPose.offsetAndRotation(-1.6f, 0.4f, -3.4f, 0.25f, 0.2f, 0.0f));
        p15.addOrReplaceChild("c_f1l", CubeListBuilder.create().texOffs(62, 42).addBox(-0.5f, -0.5f, -2.4f, 1.0f, 1.4f, 2.8f),
                PartPose.offsetAndRotation(0.0f, 0.4f, -3.4f, 0.25f, 0.0f, 0.0f));
        p15.addOrReplaceChild("c_f2l", CubeListBuilder.create().texOffs(70, 42).addBox(-0.5f, -0.5f, -2.4f, 1.0f, 1.4f, 2.8f),
                PartPose.offsetAndRotation(1.6f, 0.4f, -3.4f, 0.25f, -0.2f, 0.0f));
        p15.addOrReplaceChild("c_hl", CubeListBuilder.create().texOffs(124, 42).addBox(-0.45f, -0.4f, 0.0f, 0.9f, 1.2f, 2.4f),
                PartPose.offsetAndRotation(0.0f, 0.3f, 2.2f, -0.2f, 0.0f, 0.0f));
        PartDefinition p59 = p0.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(39, 27).addBox(-1.3f, -1.3f, -0.2f, 2.6f, 2.6f, 3.5f),
                PartPose.offsetAndRotation(0.0f, 0.2f, 2.4f, 0.35f, 0.0f, 0.0f));
        PartDefinition p60 = p59.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(173, 27).addBox(-1.22f, -1.22f, -0.2f, 2.44f, 2.44f, 3.5f),
                PartPose.offset(0.0f, 0.0f, 3.0f));
        PartDefinition p61 = p60.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(185, 27).addBox(-1.14f, -1.14f, -0.2f, 2.28f, 2.28f, 3.5f),
                PartPose.offset(0.0f, 0.0f, 3.0f));
        PartDefinition p62 = p61.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(197, 27).addBox(-1.06f, -1.06f, -0.2f, 2.12f, 2.12f, 3.5f),
                PartPose.offset(0.0f, 0.0f, 3.0f));
        PartDefinition p63 = p62.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(209, 27).addBox(-0.98f, -0.98f, -0.2f, 1.96f, 1.96f, 3.5f),
                PartPose.offset(0.0f, 0.0f, 3.0f));
        PartDefinition p64 = p63.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(220, 27).addBox(-0.9f, -0.9f, -0.2f, 1.8f, 1.8f, 3.5f),
                PartPose.offset(0.0f, 0.0f, 3.0f));
        PartDefinition p65 = p64.addOrReplaceChild("snake", CubeListBuilder.create().texOffs(160, 27).addBox(-1.5f, -1.2f, 0.0f, 3.0f, 2.2f, 3.4f).texOffs(108, 42).addBox(-1.1f, -0.8f, 3.0f, 2.2f, 1.6f, 2.0f).texOffs(179, 42).addBox(-1.55f, -0.9f, 1.8f, 0.3f, 0.8f, 1.0f).texOffs(182, 42).addBox(1.25f, -0.9f, 1.8f, 0.3f, 0.8f, 1.0f).texOffs(163, 42).addBox(-0.15f, 0.4f, 4.6f, 0.3f, 0.2f, 2.4f),
                PartPose.offset(0.0f, 0.0f, 3.0f));
        p65.addOrReplaceChild("sjaw", CubeListBuilder.create().texOffs(100, 36).addBox(-1.0f, 0.0f, 0.0f, 2.0f, 0.6f, 4.4f),
                PartPose.offset(0.0f, 0.9f, 0.4f));
        p0.addOrReplaceChild("aura0", CubeListBuilder.create().texOffs(209, 36).addBox(-1.2f, -1.2f, -1.2f, 2.4f, 2.4f, 2.4f).texOffs(185, 42).addBox(-2.6f, -0.1f, -0.1f, 5.2f, 0.2f, 0.2f).texOffs(54, 36).addBox(-0.1f, -2.6f, -0.1f, 0.2f, 5.2f, 0.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p0.addOrReplaceChild("aura1", CubeListBuilder.create().texOffs(219, 36).addBox(-1.2f, -1.2f, -1.2f, 2.4f, 2.4f, 2.4f).texOffs(196, 42).addBox(-2.6f, -0.1f, -0.1f, 5.2f, 0.2f, 0.2f).texOffs(55, 36).addBox(-0.1f, -2.6f, -0.1f, 0.2f, 5.2f, 0.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p0.addOrReplaceChild("aura2", CubeListBuilder.create().texOffs(229, 36).addBox(-1.2f, -1.2f, -1.2f, 2.4f, 2.4f, 2.4f).texOffs(207, 42).addBox(-2.6f, -0.1f, -0.1f, 5.2f, 0.2f, 0.2f).texOffs(56, 36).addBox(-0.1f, -2.6f, -0.1f, 0.2f, 5.2f, 0.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p0.addOrReplaceChild("aura3", CubeListBuilder.create().texOffs(239, 36).addBox(-1.2f, -1.2f, -1.2f, 2.4f, 2.4f, 2.4f).texOffs(218, 42).addBox(-2.6f, -0.1f, -0.1f, 5.2f, 0.2f, 0.2f).texOffs(57, 36).addBox(-0.1f, -2.6f, -0.1f, 0.2f, 5.2f, 0.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p0.addOrReplaceChild("aura4", CubeListBuilder.create().texOffs(0, 42).addBox(-1.2f, -1.2f, -1.2f, 2.4f, 2.4f, 2.4f).texOffs(229, 42).addBox(-2.6f, -0.1f, -0.1f, 5.2f, 0.2f, 0.2f).texOffs(58, 36).addBox(-0.1f, -2.6f, -0.1f, 0.2f, 5.2f, 0.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p0.addOrReplaceChild("aura5", CubeListBuilder.create().texOffs(10, 42).addBox(-1.2f, -1.2f, -1.2f, 2.4f, 2.4f, 2.4f).texOffs(240, 42).addBox(-2.6f, -0.1f, -0.1f, 5.2f, 0.2f, 0.2f).texOffs(59, 36).addBox(-0.1f, -2.6f, -0.1f, 0.2f, 5.2f, 0.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p0.addOrReplaceChild("aura6", CubeListBuilder.create().texOffs(20, 42).addBox(-1.2f, -1.2f, -1.2f, 2.4f, 2.4f, 2.4f).texOffs(0, 47).addBox(-2.6f, -0.1f, -0.1f, 5.2f, 0.2f, 0.2f).texOffs(60, 36).addBox(-0.1f, -2.6f, -0.1f, 0.2f, 5.2f, 0.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
