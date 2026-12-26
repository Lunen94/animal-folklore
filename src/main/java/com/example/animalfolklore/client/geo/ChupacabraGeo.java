package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** chupacabra (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class ChupacabraGeo {
    private ChupacabraGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;chest=body/chest;neck=body/chest/neck;head=body/chest/neck/head;jaw=body/chest/neck/head/jaw;eye_r=body/chest/neck/head/eye_r;ear_r=body/chest/neck/head/ear_r;arm_r=body/chest/arm_r;fore_r=body/chest/arm_r/fore_r;hand_r=body/chest/arm_r/fore_r/hand_r;thigh_r=thigh_r;shin_r=thigh_r/shin_r;foot_r=thigh_r/shin_r/foot_r;toe_r=thigh_r/shin_r/foot_r/toe_r;eye_l=body/chest/neck/head/eye_l;ear_l=body/chest/neck/head/ear_l;arm_l=body/chest/arm_l;fore_l=body/chest/arm_l/fore_l;hand_l=body/chest/arm_l/fore_l/hand_l;thigh_l=thigh_l;shin_l=thigh_l/shin_l;foot_l=thigh_l/shin_l/foot_l;toe_l=thigh_l/shin_l/foot_l/toe_l;ridge0=body/chest/neck/head/ridge0;ridge1=body/chest/ridge1;ridge2=body/chest/ridge2;ridge3=body/chest/ridge3;ridge4=body/ridge4;ridge5=body/ridge5;tail0=body/tail0;tail1=body/tail0/tail1;tail2=body/tail0/tail1/tail2;tail3=body/tail0/tail1/tail2/tail3";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(50, 0).addBox(-2.9f, -4.4f, -2.5f, 5.8f, 5.4f, 5.2f).texOffs(175, 13).addBox(-2.4f, -1.6f, -2.9f, 4.8f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 13.2f, 2.4f, 0.62f, 0.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(0, 0).addBox(-3.4f, -6.0f, -2.9f, 6.8f, 6.6f, 5.8f).texOffs(16, 13).addBox(-2.6f, -5.0f, -3.3f, 5.2f, 4.6f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -4.0f, 0.0f, 0.16f, 0.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(140, 0).addBox(-1.7f, -3.6f, -1.7f, 3.4f, 4.4f, 3.6f),
                PartPose.offsetAndRotation(0.0f, -5.4f, -0.6f, 0.35f, 0.0f, 0.0f));
        PartDefinition p3 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(26, 0).addBox(-3.0f, -4.6f, -3.4f, 6.0f, 5.0f, 6.0f).texOffs(207, 0).addBox(-2.5f, -5.4f, -2.2f, 5.0f, 1.2f, 4.6f).texOffs(0, 13).addBox(-2.0f, -2.4f, -6.6f, 4.0f, 2.2f, 3.8f).texOffs(187, 13).addBox(-1.5f, -2.7f, -7.4f, 3.0f, 1.8f, 1.4f).texOffs(161, 13).addBox(-1.7f, -0.35f, -6.4f, 3.4f, 0.5f, 3.4f),
                PartPose.offsetAndRotation(0.0f, -3.2f, -0.4f, -1.1f, 0.0f, 0.0f));
        PartDefinition p4 = p3.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(227, 0).addBox(-1.8f, 0.0f, -3.9f, 3.6f, 1.2f, 4.6f).texOffs(79, 13).addBox(-1.5f, -0.3f, -3.7f, 3.0f, 0.4f, 3.8f),
                PartPose.offsetAndRotation(0.0f, -0.2f, -2.8f, 0.16f, 0.0f, 0.0f));
        p3.addOrReplaceChild("fang_01", CubeListBuilder.create().texOffs(45, 19).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 2.0f, 0.64f),
                PartPose.offset(-1.35f, -0.6f, -7.0f));
        p3.addOrReplaceChild("fang_11", CubeListBuilder.create().texOffs(48, 19).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 2.0f, 0.64f),
                PartPose.offset(1.35f, -0.6f, -7.0f));
        p3.addOrReplaceChild("fang_00", CubeListBuilder.create().texOffs(71, 19).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 1.1f, 0.64f),
                PartPose.offset(-1.5f, -0.6f, -5.2f));
        p3.addOrReplaceChild("fang_10", CubeListBuilder.create().texOffs(74, 19).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 1.1f, 0.64f),
                PartPose.offset(1.5f, -0.6f, -5.2f));
        p4.addOrReplaceChild("lfang_0", CubeListBuilder.create().texOffs(77, 19).addBox(-0.28f, -1.3f, -0.28f, 0.56f, 1.4f, 0.56f),
                PartPose.offset(-1.2f, 0.2f, -3.5f));
        p4.addOrReplaceChild("lfang_1", CubeListBuilder.create().texOffs(80, 19).addBox(-0.28f, -1.3f, -0.28f, 0.56f, 1.4f, 0.56f),
                PartPose.offset(1.2f, 0.2f, -3.5f));
        p3.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(196, 13).addBox(-1.5f, -1.0f, -0.7f, 3.0f, 2.0f, 1.2f).texOffs(51, 19).addBox(-1.7f, -1.4f, -0.4f, 3.4f, 0.7f, 1.3f),
                PartPose.offsetAndRotation(-2.3f, -2.9f, -3.0f, 0.0f, 0.62f, 0.42f));
        p3.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(119, 13).addBox(-0.8f, -3.4f, -0.3f, 1.6f, 3.8f, 0.7f).texOffs(83, 19).addBox(-0.4f, -4.6f, -0.2f, 0.8f, 1.4f, 0.5f),
                PartPose.offsetAndRotation(-2.6f, -4.2f, 1.2f, -0.5f, 0.3f, -0.5f));
        PartDefinition p13 = p1.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(102, 0).addBox(-1.1f, -1.0f, -1.2f, 2.2f, 6.2f, 2.4f),
                PartPose.offsetAndRotation(-3.3f, -4.4f, -1.2f, -1.2f, 0.0f, 0.12f));
        PartDefinition p14 = p13.addOrReplaceChild("fore_r", CubeListBuilder.create().texOffs(154, 0).addBox(-0.85f, -0.4f, -0.9f, 1.7f, 5.4f, 1.8f),
                PartPose.offsetAndRotation(0.0f, 4.9f, 0.0f, -0.95f, 0.0f, 0.0f));
        PartDefinition p15 = p14.addOrReplaceChild("hand_r", CubeListBuilder.create().texOffs(214, 13).addBox(-1.1f, 0.0f, -0.8f, 2.2f, 1.6f, 1.6f),
                PartPose.offsetAndRotation(0.0f, 4.8f, 0.0f, 0.7f, 0.0f, 0.0f));
        p15.addOrReplaceChild("c_a0r", CubeListBuilder.create().texOffs(246, 13).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 3.0f, 0.64f),
                PartPose.offsetAndRotation(-0.8f, 1.3f, -0.2f, -0.25f, 0.0f, 0.22f));
        p15.addOrReplaceChild("c_a1r", CubeListBuilder.create().texOffs(249, 13).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 3.0f, 0.64f),
                PartPose.offsetAndRotation(0.0f, 1.3f, -0.2f, -0.25f, 0.0f, -0.0f));
        p15.addOrReplaceChild("c_a2r", CubeListBuilder.create().texOffs(252, 13).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 3.0f, 0.64f),
                PartPose.offsetAndRotation(0.8f, 1.3f, -0.2f, -0.25f, 0.0f, -0.22f));
        PartDefinition p19 = root.addOrReplaceChild("thigh_r", CubeListBuilder.create().texOffs(72, 0).addBox(-1.7f, -1.6f, -2.0f, 3.4f, 6.6f, 4.0f),
                PartPose.offsetAndRotation(-2.7f, 13.4f, 2.6f, -0.62f, 0.12f, 0.0f));
        PartDefinition p20 = p19.addOrReplaceChild("shin_r", CubeListBuilder.create().texOffs(122, 0).addBox(-1.1f, -0.6f, -1.1f, 2.2f, 6.0f, 2.2f),
                PartPose.offsetAndRotation(0.0f, 4.4f, -0.4f, 1.35f, 0.0f, 0.0f));
        PartDefinition p21 = p20.addOrReplaceChild("foot_r", CubeListBuilder.create().texOffs(51, 13).addBox(-0.9f, -0.5f, -0.9f, 1.8f, 4.2f, 1.8f),
                PartPose.offsetAndRotation(0.0f, 5.0f, 0.0f, -1.15f, 0.0f, 0.0f));
        PartDefinition p22 = p21.addOrReplaceChild("toe_r", CubeListBuilder.create().texOffs(93, 13).addBox(-1.4f, -0.4f, -2.6f, 2.8f, 1.2f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 3.3f, 0.0f, 0.42f, 0.0f, 0.0f));
        p22.addOrReplaceChild("c_f0r", CubeListBuilder.create().texOffs(9, 19).addBox(-0.35f, -0.35f, -2.0f, 0.7f, 0.8f, 2.2f),
                PartPose.offsetAndRotation(-0.95f, 0.2f, -2.4f, 0.1f, 0.2f, 0.0f));
        p22.addOrReplaceChild("c_f1r", CubeListBuilder.create().texOffs(15, 19).addBox(-0.35f, -0.35f, -2.0f, 0.7f, 0.8f, 2.2f),
                PartPose.offsetAndRotation(0.0f, 0.2f, -2.4f, 0.1f, -0.0f, 0.0f));
        p22.addOrReplaceChild("c_f2r", CubeListBuilder.create().texOffs(21, 19).addBox(-0.35f, -0.35f, -2.0f, 0.7f, 0.8f, 2.2f),
                PartPose.offsetAndRotation(0.95f, 0.2f, -2.4f, 0.1f, -0.2f, 0.0f));
        p3.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(205, 13).addBox(-1.5f, -1.0f, -0.7f, 3.0f, 2.0f, 1.2f).texOffs(61, 19).addBox(-1.7f, -1.4f, -0.4f, 3.4f, 0.7f, 1.3f),
                PartPose.offsetAndRotation(2.3f, -2.9f, -3.0f, 0.0f, -0.62f, -0.42f));
        p3.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(124, 13).addBox(-0.8f, -3.4f, -0.3f, 1.6f, 3.8f, 0.7f).texOffs(86, 19).addBox(-0.4f, -4.6f, -0.2f, 0.8f, 1.4f, 0.5f),
                PartPose.offsetAndRotation(2.6f, -4.2f, 1.2f, -0.5f, -0.3f, 0.5f));
        PartDefinition p28 = p1.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(112, 0).addBox(-1.1f, -1.0f, -1.2f, 2.2f, 6.2f, 2.4f),
                PartPose.offsetAndRotation(3.3f, -4.4f, -1.2f, -1.2f, 0.0f, -0.12f));
        PartDefinition p29 = p28.addOrReplaceChild("fore_l", CubeListBuilder.create().texOffs(161, 0).addBox(-0.85f, -0.4f, -0.9f, 1.7f, 5.4f, 1.8f),
                PartPose.offsetAndRotation(0.0f, 4.9f, 0.0f, -0.95f, 0.0f, 0.0f));
        PartDefinition p30 = p29.addOrReplaceChild("hand_l", CubeListBuilder.create().texOffs(222, 13).addBox(-1.1f, 0.0f, -0.8f, 2.2f, 1.6f, 1.6f),
                PartPose.offsetAndRotation(0.0f, 4.8f, 0.0f, 0.7f, 0.0f, 0.0f));
        p30.addOrReplaceChild("c_a0l", CubeListBuilder.create().texOffs(0, 19).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 3.0f, 0.64f),
                PartPose.offsetAndRotation(-0.8f, 1.3f, -0.2f, -0.25f, 0.0f, 0.22f));
        p30.addOrReplaceChild("c_a1l", CubeListBuilder.create().texOffs(3, 19).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 3.0f, 0.64f),
                PartPose.offsetAndRotation(0.0f, 1.3f, -0.2f, -0.25f, 0.0f, -0.0f));
        p30.addOrReplaceChild("c_a2l", CubeListBuilder.create().texOffs(6, 19).addBox(-0.32f, 0.0f, -0.32f, 0.64f, 3.0f, 0.64f),
                PartPose.offsetAndRotation(0.8f, 1.3f, -0.2f, -0.25f, 0.0f, -0.22f));
        PartDefinition p34 = root.addOrReplaceChild("thigh_l", CubeListBuilder.create().texOffs(87, 0).addBox(-1.7f, -1.6f, -2.0f, 3.4f, 6.6f, 4.0f),
                PartPose.offsetAndRotation(2.7f, 13.4f, 2.6f, -0.62f, -0.12f, 0.0f));
        PartDefinition p35 = p34.addOrReplaceChild("shin_l", CubeListBuilder.create().texOffs(131, 0).addBox(-1.1f, -0.6f, -1.1f, 2.2f, 6.0f, 2.2f),
                PartPose.offsetAndRotation(0.0f, 4.4f, -0.4f, 1.35f, 0.0f, 0.0f));
        PartDefinition p36 = p35.addOrReplaceChild("foot_l", CubeListBuilder.create().texOffs(59, 13).addBox(-0.9f, -0.5f, -0.9f, 1.8f, 4.2f, 1.8f),
                PartPose.offsetAndRotation(0.0f, 5.0f, 0.0f, -1.15f, 0.0f, 0.0f));
        PartDefinition p37 = p36.addOrReplaceChild("toe_l", CubeListBuilder.create().texOffs(106, 13).addBox(-1.4f, -0.4f, -2.6f, 2.8f, 1.2f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 3.3f, 0.0f, 0.42f, 0.0f, 0.0f));
        p37.addOrReplaceChild("c_f0l", CubeListBuilder.create().texOffs(27, 19).addBox(-0.35f, -0.35f, -2.0f, 0.7f, 0.8f, 2.2f),
                PartPose.offsetAndRotation(-0.95f, 0.2f, -2.4f, 0.1f, 0.2f, 0.0f));
        p37.addOrReplaceChild("c_f1l", CubeListBuilder.create().texOffs(33, 19).addBox(-0.35f, -0.35f, -2.0f, 0.7f, 0.8f, 2.2f),
                PartPose.offsetAndRotation(0.0f, 0.2f, -2.4f, 0.1f, -0.0f, 0.0f));
        p37.addOrReplaceChild("c_f2l", CubeListBuilder.create().texOffs(39, 19).addBox(-0.35f, -0.35f, -2.0f, 0.7f, 0.8f, 2.2f),
                PartPose.offsetAndRotation(0.95f, 0.2f, -2.4f, 0.1f, -0.2f, 0.0f));
        PartDefinition p41 = p3.addOrReplaceChild("ridge0", CubeListBuilder.create().texOffs(129, 13).addBox(-0.5f, -2.6f, -0.5f, 1.0f, 3.2f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -5.2f, 1.0f, -0.5f, 0.0f, 0.0f));
        p41.addOrReplaceChild("spk_00", CubeListBuilder.create().texOffs(230, 13).addBox(-0.38f, -1.872f, -0.38f, 0.76f, 2.372f, 0.76f),
                PartPose.offsetAndRotation(-0.9f, 0.2f, 0.0f, 0.0f, 0.0f, -0.36f));
        p41.addOrReplaceChild("spk_02", CubeListBuilder.create().texOffs(234, 13).addBox(-0.38f, -1.872f, -0.38f, 0.76f, 2.372f, 0.76f),
                PartPose.offsetAndRotation(0.9f, 0.2f, 0.0f, 0.0f, 0.0f, 0.36f));
        PartDefinition p44 = p1.addOrReplaceChild("ridge1", CubeListBuilder.create().texOffs(195, 0).addBox(-0.5f, -4.6f, -0.5f, 1.0f, 5.2f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -5.2f, 2.6f, -1.0f, 0.0f, 0.0f));
        p44.addOrReplaceChild("spk_10", CubeListBuilder.create().texOffs(133, 13).addBox(-0.38f, -3.312f, -0.38f, 0.76f, 3.812f, 0.76f),
                PartPose.offsetAndRotation(-0.9f, 0.2f, 0.0f, 0.0f, 0.0f, -0.36f));
        p44.addOrReplaceChild("spk_12", CubeListBuilder.create().texOffs(137, 13).addBox(-0.38f, -3.312f, -0.38f, 0.76f, 3.812f, 0.76f),
                PartPose.offsetAndRotation(0.9f, 0.2f, 0.0f, 0.0f, 0.0f, 0.36f));
        PartDefinition p47 = p1.addOrReplaceChild("ridge2", CubeListBuilder.create().texOffs(199, 0).addBox(-0.5f, -5.4f, -0.5f, 1.0f, 6.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -3.2f, 2.8f, -1.0f, 0.0f, 0.0f));
        p47.addOrReplaceChild("spk_20", CubeListBuilder.create().texOffs(67, 13).addBox(-0.38f, -3.888f, -0.38f, 0.76f, 4.388f, 0.76f),
                PartPose.offsetAndRotation(-0.9f, 0.2f, 0.0f, 0.0f, 0.0f, -0.36f));
        p47.addOrReplaceChild("spk_22", CubeListBuilder.create().texOffs(71, 13).addBox(-0.38f, -3.888f, -0.38f, 0.76f, 4.388f, 0.76f),
                PartPose.offsetAndRotation(0.9f, 0.2f, 0.0f, 0.0f, 0.0f, 0.36f));
        PartDefinition p50 = p1.addOrReplaceChild("ridge3", CubeListBuilder.create().texOffs(203, 0).addBox(-0.5f, -5.0f, -0.5f, 1.0f, 5.6f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -1.2f, 2.8f, -1.0f, 0.0f, 0.0f));
        p50.addOrReplaceChild("spk_30", CubeListBuilder.create().texOffs(141, 13).addBox(-0.38f, -3.6f, -0.38f, 0.76f, 4.1f, 0.76f),
                PartPose.offsetAndRotation(-0.9f, 0.2f, 0.0f, 0.0f, 0.0f, -0.36f));
        p50.addOrReplaceChild("spk_32", CubeListBuilder.create().texOffs(145, 13).addBox(-0.38f, -3.6f, -0.38f, 0.76f, 4.1f, 0.76f),
                PartPose.offsetAndRotation(0.9f, 0.2f, 0.0f, 0.0f, 0.0f, 0.36f));
        PartDefinition p53 = p0.addOrReplaceChild("ridge4", CubeListBuilder.create().texOffs(75, 13).addBox(-0.5f, -4.4f, -0.5f, 1.0f, 5.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -2.8f, 2.5f, -1.0f, 0.0f, 0.0f));
        p53.addOrReplaceChild("spk_40", CubeListBuilder.create().texOffs(149, 13).addBox(-0.38f, -3.168f, -0.38f, 0.76f, 3.668f, 0.76f),
                PartPose.offsetAndRotation(-0.9f, 0.2f, 0.0f, 0.0f, 0.0f, -0.36f));
        p53.addOrReplaceChild("spk_42", CubeListBuilder.create().texOffs(153, 13).addBox(-0.38f, -3.168f, -0.38f, 0.76f, 3.668f, 0.76f),
                PartPose.offsetAndRotation(0.9f, 0.2f, 0.0f, 0.0f, 0.0f, 0.36f));
        PartDefinition p56 = p0.addOrReplaceChild("ridge5", CubeListBuilder.create().texOffs(157, 13).addBox(-0.5f, -3.4f, -0.5f, 1.0f, 4.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -0.8f, 2.5f, -1.0f, 0.0f, 0.0f));
        p56.addOrReplaceChild("spk_50", CubeListBuilder.create().texOffs(238, 13).addBox(-0.38f, -2.448f, -0.38f, 0.76f, 2.948f, 0.76f),
                PartPose.offsetAndRotation(-0.9f, 0.2f, 0.0f, 0.0f, 0.0f, -0.36f));
        p56.addOrReplaceChild("spk_52", CubeListBuilder.create().texOffs(242, 13).addBox(-0.38f, -2.448f, -0.38f, 0.76f, 2.948f, 0.76f),
                PartPose.offsetAndRotation(0.9f, 0.2f, 0.0f, 0.0f, 0.0f, 0.36f));
        PartDefinition p59 = p0.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(168, 0).addBox(-1.4f, -1.4f, 0.0f, 2.8f, 2.8f, 4.2f),
                PartPose.offsetAndRotation(0.0f, 0.2f, 2.2f, -1.0f, 0.0f, 0.0f));
        PartDefinition p60 = p59.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(182, 0).addBox(-1.1f, -1.1f, 0.0f, 2.2f, 2.2f, 4.2f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.0f, 0.16f, 0.0f, 0.0f));
        PartDefinition p61 = p60.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(28, 13).addBox(-0.8f, -0.8f, 0.0f, 1.6f, 1.6f, 4.2f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.0f, 0.2f, 0.0f, 0.0f));
        p61.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(40, 13).addBox(-0.55f, -0.55f, 0.0f, 1.1f, 1.1f, 4.2f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.0f, 0.24f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
