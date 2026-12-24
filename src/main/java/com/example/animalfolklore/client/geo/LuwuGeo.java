package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** luwu (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class LuwuGeo {
    private LuwuGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;saddle=body/saddle;ruff=body/ruff;collar=body/ruff/collar;head=body/head;crown=body/head/crown;jaw=body/head/jaw;beard0=body/head/jaw/beard0;pin_r=body/head/crown/pin_r;mous_r=body/head/mous_r;pin_l=body/head/crown/pin_l;mous_l=body/head/mous_l;leg0=leg0;low0=leg0/low0;foot0=leg0/low0/foot0;leg1=leg1;low1=leg1/low1;foot1=leg1/low1/foot1;leg2=leg2;low2=leg2/low2;foot2=leg2/low2/foot2;leg3=leg3;low3=leg3/low3;foot3=leg3/low3/foot3;tails=body/tails;tail0_0=body/tails/tail0_0;tail0_1=body/tails/tail0_0/tail0_1;tail0_2=body/tails/tail0_0/tail0_1/tail0_2;tail0_3=body/tails/tail0_0/tail0_1/tail0_2/tail0_3;tail0_4=body/tails/tail0_0/tail0_1/tail0_2/tail0_3/tail0_4;tail1_0=body/tails/tail1_0;tail1_1=body/tails/tail1_0/tail1_1;tail1_2=body/tails/tail1_0/tail1_1/tail1_2;tail1_3=body/tails/tail1_0/tail1_1/tail1_2/tail1_3;tail1_4=body/tails/tail1_0/tail1_1/tail1_2/tail1_3/tail1_4;tail2_0=body/tails/tail2_0;tail2_1=body/tails/tail2_0/tail2_1;tail2_2=body/tails/tail2_0/tail2_1/tail2_2;tail2_3=body/tails/tail2_0/tail2_1/tail2_2/tail2_3;tail2_4=body/tails/tail2_0/tail2_1/tail2_2/tail2_3/tail2_4;tail3_0=body/tails/tail3_0;tail3_1=body/tails/tail3_0/tail3_1;tail3_2=body/tails/tail3_0/tail3_1/tail3_2;tail3_3=body/tails/tail3_0/tail3_1/tail3_2/tail3_3;tail3_4=body/tails/tail3_0/tail3_1/tail3_2/tail3_3/tail3_4;tail4_0=body/tails/tail4_0;tail4_1=body/tails/tail4_0/tail4_1;tail4_2=body/tails/tail4_0/tail4_1/tail4_2;tail4_3=body/tails/tail4_0/tail4_1/tail4_2/tail4_3;tail4_4=body/tails/tail4_0/tail4_1/tail4_2/tail4_3/tail4_4;tail5_0=body/tails/tail5_0;tail5_1=body/tails/tail5_0/tail5_1;tail5_2=body/tails/tail5_0/tail5_1/tail5_2;tail5_3=body/tails/tail5_0/tail5_1/tail5_2/tail5_3;tail5_4=body/tails/tail5_0/tail5_1/tail5_2/tail5_3/tail5_4;tail6_0=body/tails/tail6_0;tail6_1=body/tails/tail6_0/tail6_1;tail6_2=body/tails/tail6_0/tail6_1/tail6_2;tail6_3=body/tails/tail6_0/tail6_1/tail6_2/tail6_3;tail6_4=body/tails/tail6_0/tail6_1/tail6_2/tail6_3/tail6_4;tail7_0=body/tails/tail7_0;tail7_1=body/tails/tail7_0/tail7_1;tail7_2=body/tails/tail7_0/tail7_1/tail7_2;tail7_3=body/tails/tail7_0/tail7_1/tail7_2/tail7_3;tail7_4=body/tails/tail7_0/tail7_1/tail7_2/tail7_3/tail7_4;tail8_0=body/tails/tail8_0;tail8_1=body/tails/tail8_0/tail8_1;tail8_2=body/tails/tail8_0/tail8_1/tail8_2;tail8_3=body/tails/tail8_0/tail8_1/tail8_2/tail8_3;tail8_4=body/tails/tail8_0/tail8_1/tail8_2/tail8_3/tail8_4";

    /** 앞·뒤 발의 {발 높이, 발이 놓이는 앞뒤 자리}. */
    public static final float[] RIG = {2.3f, -0.5f, 4.2f, 1.6f};

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5.3f, -5.4f, -11.2f, 10.6f, 10.8f, 9.4f).texOffs(40, 0).addBox(-4.6f, -4.8f, -2.4f, 9.2f, 9.2f, 8.0f).texOffs(110, 0).addBox(-5.0f, -5.2f, 4.6f, 10.0f, 9.8f, 6.6f),
                PartPose.offset(0.0f, 9.0f, 0.0f));
        p0.addOrReplaceChild("saddle", CubeListBuilder.create().texOffs(118, 21).addBox(-5.6f, -0.5f, -5.4f, 11.2f, 1.0f, 9.6f).texOffs(175, 0).addBox(-5.9f, -0.2f, -5.6f, 1.0f, 6.6f, 10.0f).texOffs(197, 0).addBox(4.9f, -0.2f, -5.6f, 1.0f, 6.6f, 10.0f),
                PartPose.offset(0.0f, -5.3f, -2.0f));
        PartDefinition p2 = p0.addOrReplaceChild("ruff", CubeListBuilder.create().texOffs(75, 0).addBox(-6.0f, -6.4f, -2.0f, 12.0f, 12.0f, 5.4f).texOffs(54, 21).addBox(-5.4f, -5.8f, -3.8f, 10.8f, 11.6f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -1.4f, -10.6f, 0.12f, 0.0f, 0.0f));
        p2.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(194, 48).addBox(-4.8f, -0.9f, -0.8f, 9.6f, 1.8f, 1.8f).texOffs(179, 48).addBox(-1.6f, -0.2f, -1.6f, 3.2f, 3.4f, 1.2f),
                PartPose.offsetAndRotation(0.0f, 3.4f, -3.6f, 0.2f, 0.0f, 0.0f));
        PartDefinition p4 = p0.addOrReplaceChild("head", CubeListBuilder.create().texOffs(144, 0).addBox(-4.1f, -5.0f, -6.6f, 8.2f, 9.2f, 7.0f).texOffs(14, 37).addBox(-4.7f, -6.0f, -5.6f, 9.4f, 2.4f, 7.4f).texOffs(25, 21).addBox(-4.9f, -4.4f, -3.8f, 9.8f, 9.6f, 4.6f).texOffs(224, 48).addBox(-0.8f, -0.7f, -7.4f, 1.6f, 2.2f, 1.2f),
                PartPose.offset(0.0f, -3.0f, -12.4f));
        PartDefinition p5 = p4.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(48, 37).addBox(-3.6f, -1.6f, -3.2f, 7.2f, 1.8f, 6.4f).texOffs(91, 48).addBox(-2.2f, -4.0f, -2.0f, 4.4f, 2.6f, 4.0f).texOffs(217, 48).addBox(-1.0f, -3.6f, -3.2f, 2.0f, 2.4f, 1.4f),
                PartPose.offsetAndRotation(0.0f, -5.8f, -2.8f, -0.08f, 0.0f, 0.0f));
        PartDefinition p6 = p4.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(154, 48).addBox(-2.6f, -0.6f, -3.3f, 5.2f, 1.6f, 3.6f),
                PartPose.offset(0.0f, 3.6f, -3.2f));
        p6.addOrReplaceChild("beard0", CubeListBuilder.create().texOffs(146, 48).addBox(-1.8f, 0.0f, 0.0f, 3.6f, 6.4f, 0.0f).texOffs(172, 48).addBox(-1.7f, 0.0f, 0.7f, 3.4f, 5.4f, 0.0f),
                PartPose.offsetAndRotation(0.0f, 0.6f, -3.1f, 0.12f, 0.0f, 0.0f));
        p5.addOrReplaceChild("pin_r", CubeListBuilder.create().texOffs(188, 48).addBox(-0.3f, -4.0f, -0.3f, 0.6f, 4.4f, 0.6f).texOffs(230, 48).addBox(-0.7f, -5.0f, -0.7f, 1.4f, 1.4f, 1.4f),
                PartPose.offsetAndRotation(-2.2f, -3.0f, 0.4f, 0.0f, 0.0f, -1.2f));
        p4.addOrReplaceChild("mous_r", CubeListBuilder.create().texOffs(120, 56).addBox(-5.6f, -0.5f, 0.0f, 5.6f, 1.0f, 0.0f),
                PartPose.offsetAndRotation(-0.6f, 1.3f, -6.85f, 0.0f, 0.0f, -0.75f));
        p5.addOrReplaceChild("pin_l", CubeListBuilder.create().texOffs(191, 48).addBox(-0.3f, -4.0f, -0.3f, 0.6f, 4.4f, 0.6f).texOffs(236, 48).addBox(-0.7f, -5.0f, -0.7f, 1.4f, 1.4f, 1.4f),
                PartPose.offsetAndRotation(2.2f, -3.0f, 0.4f, 0.0f, 0.0f, 1.2f));
        p4.addOrReplaceChild("mous_l", CubeListBuilder.create().texOffs(132, 56).addBox(0.0f, -0.5f, 0.0f, 5.6f, 1.0f, 0.0f),
                PartPose.offsetAndRotation(0.6f, 1.3f, -6.85f, 0.0f, 0.0f, 0.75f));
        PartDefinition p12 = root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(82, 21).addBox(-2.2f, -3.0f, -2.3f, 4.4f, 9.6f, 4.6f).texOffs(160, 21).addBox(-2.5f, -3.6f, -2.8f, 5.0f, 5.0f, 5.6f),
                PartPose.offset(-3.8f, 10.0f, -7.2f));
        PartDefinition p13 = p12.addOrReplaceChild("low0", CubeListBuilder.create().texOffs(204, 21).addBox(-1.6f, -1.0f, -1.7f, 3.2f, 7.2f, 3.4f).texOffs(228, 37).addBox(-1.95f, 0.8f, -2.05f, 3.9f, 3.8f, 4.1f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        PartDefinition p14 = p13.addOrReplaceChild("foot0", CubeListBuilder.create().texOffs(108, 37).addBox(-2.3f, 0.3f, -3.472f, 4.6f, 2.0f, 5.6f).texOffs(242, 48).addBox(-2.146f, 0.6f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(248, 48).addBox(-0.72f, 0.6f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(0, 56).addBox(0.706f, 0.6f, -4.072f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 5.8f, 0.0f));
        p14.addOrReplaceChild("c_0_0", CubeListBuilder.create().texOffs(60, 56).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.426f, 1.4f, -3.972f, 0.35f, 0.0f, 0.0f));
        p14.addOrReplaceChild("c_0_1", CubeListBuilder.create().texOffs(65, 56).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.4f, -3.972f, 0.35f, 0.0f, 0.0f));
        p14.addOrReplaceChild("c_0_2", CubeListBuilder.create().texOffs(70, 56).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.426f, 1.4f, -3.972f, 0.35f, 0.0f, 0.0f));
        PartDefinition p18 = root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(100, 21).addBox(-2.2f, -3.0f, -2.3f, 4.4f, 9.6f, 4.6f).texOffs(182, 21).addBox(-2.5f, -3.6f, -2.8f, 5.0f, 5.0f, 5.6f),
                PartPose.offset(3.8f, 10.0f, -7.2f));
        PartDefinition p19 = p18.addOrReplaceChild("low1", CubeListBuilder.create().texOffs(218, 21).addBox(-1.6f, -1.0f, -1.7f, 3.2f, 7.2f, 3.4f).texOffs(0, 48).addBox(-1.95f, 0.8f, -2.05f, 3.9f, 3.8f, 4.1f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        PartDefinition p20 = p19.addOrReplaceChild("foot1", CubeListBuilder.create().texOffs(129, 37).addBox(-2.3f, 0.3f, -3.472f, 4.6f, 2.0f, 5.6f).texOffs(6, 56).addBox(-2.146f, 0.6f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(12, 56).addBox(-0.72f, 0.6f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(18, 56).addBox(0.706f, 0.6f, -4.072f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 5.8f, 0.0f));
        p20.addOrReplaceChild("c_1_0", CubeListBuilder.create().texOffs(75, 56).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.426f, 1.4f, -3.972f, 0.35f, 0.0f, 0.0f));
        p20.addOrReplaceChild("c_1_1", CubeListBuilder.create().texOffs(80, 56).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.4f, -3.972f, 0.35f, 0.0f, 0.0f));
        p20.addOrReplaceChild("c_1_2", CubeListBuilder.create().texOffs(85, 56).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.426f, 1.4f, -3.972f, 0.35f, 0.0f, 0.0f));
        PartDefinition p24 = root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(219, 0).addBox(-2.5f, -3.4f, -3.6f, 5.0f, 8.8f, 7.2f).texOffs(192, 37).addBox(-2.1f, 4.8f, -2.3f, 4.2f, 3.4f, 4.6f),
                PartPose.offset(-3.8f, 8.8f, 7.4f));
        PartDefinition p25 = p24.addOrReplaceChild("low2", CubeListBuilder.create().texOffs(232, 21).addBox(-1.6f, -1.0f, -1.7f, 3.2f, 7.4f, 3.4f).texOffs(76, 37).addBox(-1.95f, 0.8f, -2.05f, 3.9f, 4.0f, 4.1f),
                PartPose.offset(0.0f, 7.0f, 0.0f));
        PartDefinition p26 = p25.addOrReplaceChild("foot2", CubeListBuilder.create().texOffs(122, 48).addBox(-1.5f, -1.0f, -1.5f, 3.0f, 3.6f, 2.8f).texOffs(150, 37).addBox(-2.3f, 2.2f, -3.472f, 4.6f, 2.0f, 5.6f).texOffs(24, 56).addBox(-2.146f, 2.5f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(30, 56).addBox(-0.72f, 2.5f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(36, 56).addBox(0.706f, 2.5f, -4.072f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        p26.addOrReplaceChild("c_2_0", CubeListBuilder.create().texOffs(90, 56).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.426f, 3.3f, -3.972f, 0.35f, 0.0f, 0.0f));
        p26.addOrReplaceChild("c_2_1", CubeListBuilder.create().texOffs(95, 56).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 3.3f, -3.972f, 0.35f, 0.0f, 0.0f));
        p26.addOrReplaceChild("c_2_2", CubeListBuilder.create().texOffs(100, 56).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.426f, 3.3f, -3.972f, 0.35f, 0.0f, 0.0f));
        PartDefinition p30 = root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(0, 21).addBox(-2.5f, -3.4f, -3.6f, 5.0f, 8.8f, 7.2f).texOffs(210, 37).addBox(-2.1f, 4.8f, -2.3f, 4.2f, 3.4f, 4.6f),
                PartPose.offset(3.8f, 8.8f, 7.4f));
        PartDefinition p31 = p30.addOrReplaceChild("low3", CubeListBuilder.create().texOffs(0, 37).addBox(-1.6f, -1.0f, -1.7f, 3.2f, 7.4f, 3.4f).texOffs(92, 37).addBox(-1.95f, 0.8f, -2.05f, 3.9f, 4.0f, 4.1f),
                PartPose.offset(0.0f, 7.0f, 0.0f));
        PartDefinition p32 = p31.addOrReplaceChild("foot3", CubeListBuilder.create().texOffs(134, 48).addBox(-1.5f, -1.0f, -1.5f, 3.0f, 3.6f, 2.8f).texOffs(171, 37).addBox(-2.3f, 2.2f, -3.472f, 4.6f, 2.0f, 5.6f).texOffs(42, 56).addBox(-2.146f, 2.5f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(48, 56).addBox(-0.72f, 2.5f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(54, 56).addBox(0.706f, 2.5f, -4.072f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        p32.addOrReplaceChild("c_3_0", CubeListBuilder.create().texOffs(105, 56).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.426f, 3.3f, -3.972f, 0.35f, 0.0f, 0.0f));
        p32.addOrReplaceChild("c_3_1", CubeListBuilder.create().texOffs(110, 56).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 3.3f, -3.972f, 0.35f, 0.0f, 0.0f));
        p32.addOrReplaceChild("c_3_2", CubeListBuilder.create().texOffs(115, 56).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.426f, 3.3f, -3.972f, 0.35f, 0.0f, 0.0f));
        PartDefinition p36 = p0.addOrReplaceChild("tails", CubeListBuilder.create(),
                PartPose.offset(0.0f, -3.0f, 10.5f));
        PartDefinition p37 = p36.addOrReplaceChild("tail0_0", CubeListBuilder.create().texOffs(16, 48).addBox(-0.85f, -0.85f, -0.3f, 1.7f, 1.7f, 5.5f),
                PartPose.offsetAndRotation(-2.2f, 0.0f, 0.0f, 0.51f, -0.8f, 0.0f));
        PartDefinition p38 = p37.addOrReplaceChild("tail0_1", CubeListBuilder.create().texOffs(31, 48).addBox(-0.82f, -0.82f, -0.3f, 1.64f, 1.64f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p39 = p38.addOrReplaceChild("tail0_2", CubeListBuilder.create().texOffs(46, 48).addBox(-0.79f, -0.79f, -0.3f, 1.58f, 1.58f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p40 = p39.addOrReplaceChild("tail0_3", CubeListBuilder.create().texOffs(61, 48).addBox(-0.76f, -0.76f, -0.3f, 1.52f, 1.52f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        p40.addOrReplaceChild("tail0_4", CubeListBuilder.create().texOffs(108, 48).addBox(-0.73f, -0.73f, -0.3f, 1.46f, 1.46f, 5.5f).texOffs(76, 48).addBox(-1.3f, -1.3f, 2.4f, 2.6f, 2.6f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p42 = p36.addOrReplaceChild("tail1_0", CubeListBuilder.create().texOffs(16, 48).addBox(-0.85f, -0.85f, -0.3f, 1.7f, 1.7f, 5.5f),
                PartPose.offsetAndRotation(-1.65f, 0.0f, 0.0f, 0.57f, -0.6f, 0.0f));
        PartDefinition p43 = p42.addOrReplaceChild("tail1_1", CubeListBuilder.create().texOffs(31, 48).addBox(-0.82f, -0.82f, -0.3f, 1.64f, 1.64f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p44 = p43.addOrReplaceChild("tail1_2", CubeListBuilder.create().texOffs(46, 48).addBox(-0.79f, -0.79f, -0.3f, 1.58f, 1.58f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p45 = p44.addOrReplaceChild("tail1_3", CubeListBuilder.create().texOffs(61, 48).addBox(-0.76f, -0.76f, -0.3f, 1.52f, 1.52f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        p45.addOrReplaceChild("tail1_4", CubeListBuilder.create().texOffs(108, 48).addBox(-0.73f, -0.73f, -0.3f, 1.46f, 1.46f, 5.5f).texOffs(76, 48).addBox(-1.3f, -1.3f, 2.4f, 2.6f, 2.6f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p47 = p36.addOrReplaceChild("tail2_0", CubeListBuilder.create().texOffs(16, 48).addBox(-0.85f, -0.85f, -0.3f, 1.7f, 1.7f, 5.5f),
                PartPose.offsetAndRotation(-1.1f, 0.0f, 0.0f, 0.63f, -0.4f, 0.0f));
        PartDefinition p48 = p47.addOrReplaceChild("tail2_1", CubeListBuilder.create().texOffs(31, 48).addBox(-0.82f, -0.82f, -0.3f, 1.64f, 1.64f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p49 = p48.addOrReplaceChild("tail2_2", CubeListBuilder.create().texOffs(46, 48).addBox(-0.79f, -0.79f, -0.3f, 1.58f, 1.58f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p50 = p49.addOrReplaceChild("tail2_3", CubeListBuilder.create().texOffs(61, 48).addBox(-0.76f, -0.76f, -0.3f, 1.52f, 1.52f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        p50.addOrReplaceChild("tail2_4", CubeListBuilder.create().texOffs(108, 48).addBox(-0.73f, -0.73f, -0.3f, 1.46f, 1.46f, 5.5f).texOffs(76, 48).addBox(-1.3f, -1.3f, 2.4f, 2.6f, 2.6f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p52 = p36.addOrReplaceChild("tail3_0", CubeListBuilder.create().texOffs(16, 48).addBox(-0.85f, -0.85f, -0.3f, 1.7f, 1.7f, 5.5f),
                PartPose.offsetAndRotation(-0.55f, 0.0f, 0.0f, 0.69f, -0.2f, 0.0f));
        PartDefinition p53 = p52.addOrReplaceChild("tail3_1", CubeListBuilder.create().texOffs(31, 48).addBox(-0.82f, -0.82f, -0.3f, 1.64f, 1.64f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p54 = p53.addOrReplaceChild("tail3_2", CubeListBuilder.create().texOffs(46, 48).addBox(-0.79f, -0.79f, -0.3f, 1.58f, 1.58f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p55 = p54.addOrReplaceChild("tail3_3", CubeListBuilder.create().texOffs(61, 48).addBox(-0.76f, -0.76f, -0.3f, 1.52f, 1.52f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        p55.addOrReplaceChild("tail3_4", CubeListBuilder.create().texOffs(108, 48).addBox(-0.73f, -0.73f, -0.3f, 1.46f, 1.46f, 5.5f).texOffs(76, 48).addBox(-1.3f, -1.3f, 2.4f, 2.6f, 2.6f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p57 = p36.addOrReplaceChild("tail4_0", CubeListBuilder.create().texOffs(16, 48).addBox(-0.85f, -0.85f, -0.3f, 1.7f, 1.7f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.75f, 0.0f, 0.0f));
        PartDefinition p58 = p57.addOrReplaceChild("tail4_1", CubeListBuilder.create().texOffs(31, 48).addBox(-0.82f, -0.82f, -0.3f, 1.64f, 1.64f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p59 = p58.addOrReplaceChild("tail4_2", CubeListBuilder.create().texOffs(46, 48).addBox(-0.79f, -0.79f, -0.3f, 1.58f, 1.58f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p60 = p59.addOrReplaceChild("tail4_3", CubeListBuilder.create().texOffs(61, 48).addBox(-0.76f, -0.76f, -0.3f, 1.52f, 1.52f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        p60.addOrReplaceChild("tail4_4", CubeListBuilder.create().texOffs(108, 48).addBox(-0.73f, -0.73f, -0.3f, 1.46f, 1.46f, 5.5f).texOffs(76, 48).addBox(-1.3f, -1.3f, 2.4f, 2.6f, 2.6f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p62 = p36.addOrReplaceChild("tail5_0", CubeListBuilder.create().texOffs(16, 48).addBox(-0.85f, -0.85f, -0.3f, 1.7f, 1.7f, 5.5f),
                PartPose.offsetAndRotation(0.55f, 0.0f, 0.0f, 0.69f, 0.2f, 0.0f));
        PartDefinition p63 = p62.addOrReplaceChild("tail5_1", CubeListBuilder.create().texOffs(31, 48).addBox(-0.82f, -0.82f, -0.3f, 1.64f, 1.64f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p64 = p63.addOrReplaceChild("tail5_2", CubeListBuilder.create().texOffs(46, 48).addBox(-0.79f, -0.79f, -0.3f, 1.58f, 1.58f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p65 = p64.addOrReplaceChild("tail5_3", CubeListBuilder.create().texOffs(61, 48).addBox(-0.76f, -0.76f, -0.3f, 1.52f, 1.52f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        p65.addOrReplaceChild("tail5_4", CubeListBuilder.create().texOffs(108, 48).addBox(-0.73f, -0.73f, -0.3f, 1.46f, 1.46f, 5.5f).texOffs(76, 48).addBox(-1.3f, -1.3f, 2.4f, 2.6f, 2.6f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p67 = p36.addOrReplaceChild("tail6_0", CubeListBuilder.create().texOffs(16, 48).addBox(-0.85f, -0.85f, -0.3f, 1.7f, 1.7f, 5.5f),
                PartPose.offsetAndRotation(1.1f, 0.0f, 0.0f, 0.63f, 0.4f, 0.0f));
        PartDefinition p68 = p67.addOrReplaceChild("tail6_1", CubeListBuilder.create().texOffs(31, 48).addBox(-0.82f, -0.82f, -0.3f, 1.64f, 1.64f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p69 = p68.addOrReplaceChild("tail6_2", CubeListBuilder.create().texOffs(46, 48).addBox(-0.79f, -0.79f, -0.3f, 1.58f, 1.58f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p70 = p69.addOrReplaceChild("tail6_3", CubeListBuilder.create().texOffs(61, 48).addBox(-0.76f, -0.76f, -0.3f, 1.52f, 1.52f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        p70.addOrReplaceChild("tail6_4", CubeListBuilder.create().texOffs(108, 48).addBox(-0.73f, -0.73f, -0.3f, 1.46f, 1.46f, 5.5f).texOffs(76, 48).addBox(-1.3f, -1.3f, 2.4f, 2.6f, 2.6f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p72 = p36.addOrReplaceChild("tail7_0", CubeListBuilder.create().texOffs(16, 48).addBox(-0.85f, -0.85f, -0.3f, 1.7f, 1.7f, 5.5f),
                PartPose.offsetAndRotation(1.65f, 0.0f, 0.0f, 0.57f, 0.6f, 0.0f));
        PartDefinition p73 = p72.addOrReplaceChild("tail7_1", CubeListBuilder.create().texOffs(31, 48).addBox(-0.82f, -0.82f, -0.3f, 1.64f, 1.64f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p74 = p73.addOrReplaceChild("tail7_2", CubeListBuilder.create().texOffs(46, 48).addBox(-0.79f, -0.79f, -0.3f, 1.58f, 1.58f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p75 = p74.addOrReplaceChild("tail7_3", CubeListBuilder.create().texOffs(61, 48).addBox(-0.76f, -0.76f, -0.3f, 1.52f, 1.52f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        p75.addOrReplaceChild("tail7_4", CubeListBuilder.create().texOffs(108, 48).addBox(-0.73f, -0.73f, -0.3f, 1.46f, 1.46f, 5.5f).texOffs(76, 48).addBox(-1.3f, -1.3f, 2.4f, 2.6f, 2.6f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p77 = p36.addOrReplaceChild("tail8_0", CubeListBuilder.create().texOffs(16, 48).addBox(-0.85f, -0.85f, -0.3f, 1.7f, 1.7f, 5.5f),
                PartPose.offsetAndRotation(2.2f, 0.0f, 0.0f, 0.51f, 0.8f, 0.0f));
        PartDefinition p78 = p77.addOrReplaceChild("tail8_1", CubeListBuilder.create().texOffs(31, 48).addBox(-0.82f, -0.82f, -0.3f, 1.64f, 1.64f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p79 = p78.addOrReplaceChild("tail8_2", CubeListBuilder.create().texOffs(46, 48).addBox(-0.79f, -0.79f, -0.3f, 1.58f, 1.58f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p80 = p79.addOrReplaceChild("tail8_3", CubeListBuilder.create().texOffs(61, 48).addBox(-0.76f, -0.76f, -0.3f, 1.52f, 1.52f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        p80.addOrReplaceChild("tail8_4", CubeListBuilder.create().texOffs(108, 48).addBox(-0.73f, -0.73f, -0.3f, 1.46f, 1.46f, 5.5f).texOffs(76, 48).addBox(-1.3f, -1.3f, 2.4f, 2.6f, 2.6f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.12f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
