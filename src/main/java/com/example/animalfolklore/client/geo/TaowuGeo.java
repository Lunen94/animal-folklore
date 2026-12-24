package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** taowu (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class TaowuGeo {
    private TaowuGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;ruff=body/ruff;head=body/head;jaw=body/head/jaw;beard0=body/head/jaw/beard0;tusk_r=body/head/jaw/tusk_r;tusk1_r=body/head/jaw/tusk_r/tusk1_r;ear_r=body/head/ear_r;tusk_l=body/head/jaw/tusk_l;tusk1_l=body/head/jaw/tusk_l/tusk1_l;ear_l=body/head/ear_l;leg0=leg0;low0=leg0/low0;foot0=leg0/low0/foot0;leg1=leg1;low1=leg1/low1;foot1=leg1/low1/foot1;leg2=leg2;low2=leg2/low2;foot2=leg2/low2/foot2;leg3=leg3;low3=leg3/low3;foot3=leg3/low3/foot3;tail0=body/tail0;tail1=body/tail0/tail1;tail2=body/tail0/tail1/tail2;tail3=body/tail0/tail1/tail2/tail3;tail4=body/tail0/tail1/tail2/tail3/tail4;tail5=body/tail0/tail1/tail2/tail3/tail4/tail5;tail6=body/tail0/tail1/tail2/tail3/tail4/tail5/tail6;tail7=body/tail0/tail1/tail2/tail3/tail4/tail5/tail6/tail7;tail8=body/tail0/tail1/tail2/tail3/tail4/tail5/tail6/tail7/tail8";

    /** 앞·뒤 발의 {발 높이, 발이 놓이는 앞뒤 자리}. */
    public static final float[] RIG = {2.2f, -0.4f, 3.7f, 1.4f};

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0f, -5.4f, -10.4f, 10.0f, 10.2f, 9.0f).texOffs(38, 0).addBox(-4.2f, -4.6f, -2.0f, 8.4f, 8.6f, 7.6f).texOffs(102, 0).addBox(-4.6f, -4.8f, 4.6f, 9.2f, 9.0f, 6.0f).texOffs(95, 20).addBox(-3.6f, -7.0f, -9.4f, 7.2f, 2.4f, 8.4f).texOffs(0, 20).addBox(-2.6f, -5.6f, -1.4f, 5.2f, 1.4f, 11.0f),
                PartPose.offset(0.0f, 11.5f, 0.0f));
        p0.addOrReplaceChild("spine0", CubeListBuilder.create().texOffs(26, 48).addBox(-2.2f, -3.97f, 0.0f, 4.4f, 3.97f, 0.0f).texOffs(64, 41).addBox(0.0f, -3.97f, -1.0f, 0.0f, 3.97f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -6.4f, -9.0f, -0.8f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine1", CubeListBuilder.create().texOffs(206, 41).addBox(-2.2f, -4.39f, 0.0f, 4.4f, 4.39f, 0.0f).texOffs(69, 41).addBox(0.0f, -4.39f, -1.0f, 0.0f, 4.39f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -6.4f, -6.7f, -0.8f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine2", CubeListBuilder.create().texOffs(215, 41).addBox(-2.2f, -4.39f, 0.0f, 4.4f, 4.39f, 0.0f).texOffs(74, 41).addBox(0.0f, -4.39f, -1.0f, 0.0f, 4.39f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -6.4f, -4.4f, -0.8f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine3", CubeListBuilder.create().texOffs(35, 48).addBox(-2.2f, -3.97f, 0.0f, 4.4f, 3.97f, 0.0f).texOffs(79, 41).addBox(0.0f, -3.97f, -1.0f, 0.0f, 3.97f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -6.4f, -2.1f, -0.8f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine4", CubeListBuilder.create().texOffs(44, 48).addBox(-2.2f, -3.55f, 0.0f, 4.4f, 3.55f, 0.0f).texOffs(136, 41).addBox(0.0f, -3.55f, -1.0f, 0.0f, 3.55f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -4.8f, 0.2f, -0.8f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine5", CubeListBuilder.create().texOffs(53, 48).addBox(-2.2f, -3.13f, 0.0f, 4.4f, 3.13f, 0.0f).texOffs(141, 41).addBox(0.0f, -3.13f, -1.0f, 0.0f, 3.13f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -4.8f, 2.5f, -0.8f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine6", CubeListBuilder.create().texOffs(89, 48).addBox(-2.2f, -2.71f, 0.0f, 4.4f, 2.71f, 0.0f).texOffs(146, 41).addBox(0.0f, -2.71f, -1.0f, 0.0f, 2.71f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -4.8f, 4.8f, -0.8f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine7", CubeListBuilder.create().texOffs(98, 48).addBox(-2.2f, -2.29f, 0.0f, 4.4f, 2.29f, 0.0f).texOffs(0, 48).addBox(0.0f, -2.29f, -1.0f, 0.0f, 2.29f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -4.8f, 7.1f, -0.8f, 0.0f, 0.0f));
        p0.addOrReplaceChild("ruff", CubeListBuilder.create().texOffs(70, 0).addBox(-5.8f, -6.0f, -2.0f, 11.6f, 11.6f, 4.4f).texOffs(163, 0).addBox(-5.2f, -5.4f, -3.6f, 10.4f, 11.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -1.0f, -9.8f, 0.1f, 0.0f, 0.0f));
        PartDefinition p10 = p0.addOrReplaceChild("head", CubeListBuilder.create().texOffs(133, 0).addBox(-4.0f, -4.8f, -6.0f, 8.0f, 8.4f, 6.6f).texOffs(167, 20).addBox(-4.5f, -6.0f, -5.4f, 9.0f, 2.2f, 7.0f).texOffs(33, 20).addBox(-4.7f, -4.6f, -3.6f, 9.4f, 8.6f, 4.4f).texOffs(178, 41).addBox(-3.0f, 1.6f, -7.2f, 6.0f, 2.4f, 2.0f).texOffs(62, 48).addBox(-0.9f, -0.9f, -7.0f, 1.8f, 2.0f, 1.4f),
                PartPose.offset(0.0f, -1.4f, -11.4f));
        PartDefinition p11 = p10.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(188, 33).addBox(-3.2f, 0.0f, -4.8f, 6.4f, 1.9f, 5.0f).texOffs(159, 41).addBox(-2.6f, -0.2f, -4.5f, 5.2f, 0.5f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 3.0f, -3.0f, 0.05f, 0.0f, 0.0f));
        p11.addOrReplaceChild("beard0", CubeListBuilder.create().texOffs(194, 41).addBox(-2.8f, 0.0f, 0.0f, 5.6f, 4.6f, 0.0f).texOffs(15, 48).addBox(-2.6f, 0.0f, 2.0f, 5.2f, 3.8f, 0.0f),
                PartPose.offsetAndRotation(0.0f, 1.5f, -4.0f, 0.15f, 0.0f, 0.0f));
        PartDefinition p13 = p11.addOrReplaceChild("tusk_r", CubeListBuilder.create().texOffs(224, 41).addBox(-0.8f, -3.0f, -0.8f, 1.6f, 3.2f, 1.6f),
                PartPose.offsetAndRotation(-2.9f, 0.8f, -4.0f, -0.35f, 0.0f, -0.4f));
        p13.addOrReplaceChild("tusk1_r", CubeListBuilder.create().texOffs(5, 48).addBox(-0.55f, -3.0f, -0.55f, 1.1f, 3.2f, 1.1f),
                PartPose.offsetAndRotation(0.0f, -2.8f, 0.0f, 0.3f, 0.0f, 0.5f));
        PartDefinition p15 = p10.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(231, 41).addBox(-0.8f, -2.8f, -0.8f, 1.6f, 3.0f, 1.6f),
                PartPose.offsetAndRotation(-2.6f, -5.4f, -3.4f, -0.55f, 0.0f, -0.5f));
        p15.addOrReplaceChild("horn1_r", CubeListBuilder.create().texOffs(81, 48).addBox(-0.5f, -2.6f, -0.5f, 1.0f, 2.8f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -2.6f, 0.0f, 0.5f, 0.0f, 0.3f));
        p10.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(69, 48).addBox(-0.9f, -2.8f, -0.4f, 1.8f, 3.0f, 0.8f),
                PartPose.offsetAndRotation(-4.4f, -2.4f, -1.6f, 0.0f, 0.4f, -0.9f));
        PartDefinition p18 = p11.addOrReplaceChild("tusk_l", CubeListBuilder.create().texOffs(238, 41).addBox(-0.8f, -3.0f, -0.8f, 1.6f, 3.2f, 1.6f),
                PartPose.offsetAndRotation(2.9f, 0.8f, -4.0f, -0.35f, 0.0f, 0.4f));
        p18.addOrReplaceChild("tusk1_l", CubeListBuilder.create().texOffs(10, 48).addBox(-0.55f, -3.0f, -0.55f, 1.1f, 3.2f, 1.1f),
                PartPose.offsetAndRotation(0.0f, -2.8f, 0.0f, 0.3f, 0.0f, -0.5f));
        PartDefinition p20 = p10.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(245, 41).addBox(-0.8f, -2.8f, -0.8f, 1.6f, 3.0f, 1.6f),
                PartPose.offsetAndRotation(2.6f, -5.4f, -3.4f, -0.55f, 0.0f, 0.5f));
        p20.addOrReplaceChild("horn1_l", CubeListBuilder.create().texOffs(85, 48).addBox(-0.5f, -2.6f, -0.5f, 1.0f, 2.8f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -2.6f, 0.0f, 0.5f, 0.0f, -0.3f));
        p10.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(75, 48).addBox(-0.9f, -2.8f, -0.4f, 1.8f, 3.0f, 0.8f),
                PartPose.offsetAndRotation(4.4f, -2.4f, -1.6f, 0.0f, -0.4f, 0.9f));
        PartDefinition p23 = root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(61, 20).addBox(-2.0f, -3.0f, -2.1f, 4.0f, 8.6f, 4.2f).texOffs(127, 20).addBox(-2.3f, -3.6f, -2.6f, 4.6f, 5.0f, 5.2f),
                PartPose.offset(-3.3f, 12.0f, -6.8f));
        PartDefinition p24 = p23.addOrReplaceChild("low0", CubeListBuilder.create().texOffs(199, 20).addBox(-1.5f, -1.0f, -1.6f, 3.0f, 6.2f, 3.2f).texOffs(151, 41).addBox(0.0f, 0.5f, 1.5f, 0.0f, 4.4f, 1.6f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        PartDefinition p25 = p24.addOrReplaceChild("foot0", CubeListBuilder.create().texOffs(0, 33).addBox(-2.2f, 0.2f, -3.348f, 4.4f, 2.0f, 5.4f).texOffs(107, 48).addBox(-2.084f, 0.5f, -3.948f, 1.44f, 1.7f, 1.2f).texOffs(113, 48).addBox(-0.72f, 0.5f, -3.948f, 1.44f, 1.7f, 1.2f).texOffs(119, 48).addBox(0.644f, 0.5f, -3.948f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        p25.addOrReplaceChild("c_0_0", CubeListBuilder.create().texOffs(179, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.364f, 1.3f, -3.848f, 0.35f, 0.0f, 0.0f));
        p25.addOrReplaceChild("c_0_1", CubeListBuilder.create().texOffs(184, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.3f, -3.848f, 0.35f, 0.0f, 0.0f));
        p25.addOrReplaceChild("c_0_2", CubeListBuilder.create().texOffs(189, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.364f, 1.3f, -3.848f, 0.35f, 0.0f, 0.0f));
        PartDefinition p29 = root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(78, 20).addBox(-2.0f, -3.0f, -2.1f, 4.0f, 8.6f, 4.2f).texOffs(147, 20).addBox(-2.3f, -3.6f, -2.6f, 4.6f, 5.0f, 5.2f),
                PartPose.offset(3.3f, 12.0f, -6.8f));
        PartDefinition p30 = p29.addOrReplaceChild("low1", CubeListBuilder.create().texOffs(212, 20).addBox(-1.5f, -1.0f, -1.6f, 3.0f, 6.2f, 3.2f).texOffs(155, 41).addBox(0.0f, 0.5f, 1.5f, 0.0f, 4.4f, 1.6f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        PartDefinition p31 = p30.addOrReplaceChild("foot1", CubeListBuilder.create().texOffs(20, 33).addBox(-2.2f, 0.2f, -3.348f, 4.4f, 2.0f, 5.4f).texOffs(125, 48).addBox(-2.084f, 0.5f, -3.948f, 1.44f, 1.7f, 1.2f).texOffs(131, 48).addBox(-0.72f, 0.5f, -3.948f, 1.44f, 1.7f, 1.2f).texOffs(137, 48).addBox(0.644f, 0.5f, -3.948f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        p31.addOrReplaceChild("c_1_0", CubeListBuilder.create().texOffs(194, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.364f, 1.3f, -3.848f, 0.35f, 0.0f, 0.0f));
        p31.addOrReplaceChild("c_1_1", CubeListBuilder.create().texOffs(199, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.3f, -3.848f, 0.35f, 0.0f, 0.0f));
        p31.addOrReplaceChild("c_1_2", CubeListBuilder.create().texOffs(204, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.364f, 1.3f, -3.848f, 0.35f, 0.0f, 0.0f));
        PartDefinition p35 = root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(190, 0).addBox(-2.2f, -3.4f, -3.2f, 4.4f, 7.6f, 6.4f).texOffs(80, 33).addBox(-1.9f, 3.6f, -2.1f, 3.8f, 3.4f, 4.2f),
                PartPose.offset(-3.4f, 11.0f, 7.0f));
        PartDefinition p36 = p35.addOrReplaceChild("low2", CubeListBuilder.create().texOffs(225, 20).addBox(-1.5f, -1.0f, -1.6f, 3.0f, 6.4f, 3.2f).texOffs(84, 41).addBox(0.0f, 0.5f, 1.5f, 0.0f, 4.6f, 1.6f),
                PartPose.offset(0.0f, 5.8f, 0.0f));
        PartDefinition p37 = p36.addOrReplaceChild("foot2", CubeListBuilder.create().texOffs(114, 41).addBox(-1.4f, -1.0f, -1.4f, 2.8f, 3.1f, 2.6f).texOffs(40, 33).addBox(-2.2f, 1.7f, -3.348f, 4.4f, 2.0f, 5.4f).texOffs(143, 48).addBox(-2.084f, 2.0f, -3.948f, 1.44f, 1.7f, 1.2f).texOffs(149, 48).addBox(-0.72f, 2.0f, -3.948f, 1.44f, 1.7f, 1.2f).texOffs(155, 48).addBox(0.644f, 2.0f, -3.948f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        p37.addOrReplaceChild("c_2_0", CubeListBuilder.create().texOffs(209, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.364f, 2.8f, -3.848f, 0.35f, 0.0f, 0.0f));
        p37.addOrReplaceChild("c_2_1", CubeListBuilder.create().texOffs(214, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 2.8f, -3.848f, 0.35f, 0.0f, 0.0f));
        p37.addOrReplaceChild("c_2_2", CubeListBuilder.create().texOffs(219, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.364f, 2.8f, -3.848f, 0.35f, 0.0f, 0.0f));
        PartDefinition p41 = root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(212, 0).addBox(-2.2f, -3.4f, -3.2f, 4.4f, 7.6f, 6.4f).texOffs(96, 33).addBox(-1.9f, 3.6f, -2.1f, 3.8f, 3.4f, 4.2f),
                PartPose.offset(3.4f, 11.0f, 7.0f));
        PartDefinition p42 = p41.addOrReplaceChild("low3", CubeListBuilder.create().texOffs(238, 20).addBox(-1.5f, -1.0f, -1.6f, 3.0f, 6.4f, 3.2f).texOffs(88, 41).addBox(0.0f, 0.5f, 1.5f, 0.0f, 4.6f, 1.6f),
                PartPose.offset(0.0f, 5.8f, 0.0f));
        PartDefinition p43 = p42.addOrReplaceChild("foot3", CubeListBuilder.create().texOffs(125, 41).addBox(-1.4f, -1.0f, -1.4f, 2.8f, 3.1f, 2.6f).texOffs(60, 33).addBox(-2.2f, 1.7f, -3.348f, 4.4f, 2.0f, 5.4f).texOffs(161, 48).addBox(-2.084f, 2.0f, -3.948f, 1.44f, 1.7f, 1.2f).texOffs(167, 48).addBox(-0.72f, 2.0f, -3.948f, 1.44f, 1.7f, 1.2f).texOffs(173, 48).addBox(0.644f, 2.0f, -3.948f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        p43.addOrReplaceChild("c_3_0", CubeListBuilder.create().texOffs(224, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.364f, 2.8f, -3.848f, 0.35f, 0.0f, 0.0f));
        p43.addOrReplaceChild("c_3_1", CubeListBuilder.create().texOffs(229, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 2.8f, -3.848f, 0.35f, 0.0f, 0.0f));
        p43.addOrReplaceChild("c_3_2", CubeListBuilder.create().texOffs(234, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.364f, 2.8f, -3.848f, 0.35f, 0.0f, 0.0f));
        PartDefinition p47 = p0.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(128, 33).addBox(-1.1f, -1.1f, -0.3f, 2.2f, 2.2f, 5.0f),
                PartPose.offsetAndRotation(0.0f, -3.4f, 10.0f, -0.35f, 0.0f, 0.0f));
        PartDefinition p48 = p47.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(143, 33).addBox(-1.07f, -1.07f, -0.3f, 2.14f, 2.14f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.4f, 0.09f, 0.0f, 0.0f));
        PartDefinition p49 = p48.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(158, 33).addBox(-1.04f, -1.04f, -0.3f, 2.08f, 2.08f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.4f, 0.09f, 0.0f, 0.0f));
        PartDefinition p50 = p49.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(173, 33).addBox(-1.01f, -1.01f, -0.3f, 2.02f, 2.02f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.4f, 0.09f, 0.0f, 0.0f));
        PartDefinition p51 = p50.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(211, 33).addBox(-0.98f, -0.98f, -0.3f, 1.96f, 1.96f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.4f, 0.09f, 0.0f, 0.0f));
        PartDefinition p52 = p51.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(225, 33).addBox(-0.95f, -0.95f, -0.3f, 1.9f, 1.9f, 5.0f).texOffs(28, 41).addBox(0.0f, -2.6f, 0.0f, 0.0f, 2.0f, 4.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.4f, 0.09f, 0.0f, 0.0f));
        PartDefinition p53 = p52.addOrReplaceChild("tail6", CubeListBuilder.create().texOffs(239, 33).addBox(-0.92f, -0.92f, -0.3f, 1.84f, 1.84f, 5.0f).texOffs(37, 41).addBox(0.0f, -2.6f, 0.0f, 0.0f, 2.0f, 4.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.4f, 0.09f, 0.0f, 0.0f));
        PartDefinition p54 = p53.addOrReplaceChild("tail7", CubeListBuilder.create().texOffs(0, 41).addBox(-0.89f, -0.89f, -0.3f, 1.78f, 1.78f, 5.0f).texOffs(46, 41).addBox(0.0f, -2.6f, 0.0f, 0.0f, 2.0f, 4.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.4f, 0.09f, 0.0f, 0.0f));
        p54.addOrReplaceChild("tail8", CubeListBuilder.create().texOffs(14, 41).addBox(-0.86f, -0.86f, -0.3f, 1.72f, 1.72f, 5.0f).texOffs(55, 41).addBox(0.0f, -2.6f, 0.0f, 0.0f, 2.0f, 4.4f).texOffs(112, 33).addBox(-1.5f, -1.5f, 1.4f, 3.0f, 3.0f, 5.0f).texOffs(92, 41).addBox(-2.4f, 0.0f, 2.0f, 4.8f, 0.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.4f, 0.09f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
