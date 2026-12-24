package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** 도철 (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class TaotieGeo {
    private TaotieGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "head=head;throat=head/throat;jaw=head/jaw;tongue=head/jaw/tongue;eye_r=head/eye_r;nose_r=head/nose_r;ear_r=head/ear_r;fin_r=head/fin_r;eye_l=head/eye_l;nose_l=head/nose_l;ear_l=head/ear_l;fin_l=head/fin_l;body=body;leg0=leg0;low0=leg0/low0;foot0=leg0/low0/foot0;leg1=leg1;low1=leg1/low1;foot1=leg1/low1/foot1;leg2=leg2;low2=leg2/low2;foot2=leg2/low2/foot2;leg3=leg3;low3=leg3/low3;foot3=leg3/low3/foot3;tail0=body/tail0;tail1=body/tail0/tail1;tail2=body/tail0/tail1/tail2;tail3=body/tail0/tail1/tail2/tail3";

    /** 앞·뒤 발의 {발 높이, 발이 놓이는 앞뒤 자리}. */
    public static final float[] RIG = {2.1f, -0.6f, 2.8f, 0.8f};

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-8.5f, -12.4f, -8.0f, 17.0f, 12.6f, 12.0f).texOffs(0, 25).addBox(-9.1f, -13.4f, -7.2f, 18.2f, 2.4f, 11.0f).texOffs(136, 0).addBox(-9.3f, -7.6f, -5.6f, 18.6f, 6.4f, 8.6f).texOffs(85, 25).addBox(-7.6f, 0.1f, -7.6f, 15.2f, 0.6f, 10.8f).texOffs(153, 51).addBox(-2.6f, -4.4f, -9.4f, 5.2f, 3.2f, 2.4f).texOffs(68, 51).addBox(-1.1f, -10.4f, -8.7f, 2.2f, 6.0f, 1.2f),
                PartPose.offset(0.0f, 16.0f, -2.0f));
        p0.addOrReplaceChild("throat", CubeListBuilder.create().texOffs(171, 39).addBox(-6.8f, 0.0f, 0.0f, 13.6f, 6.0f, 2.0f),
                PartPose.offset(0.0f, 0.4f, 1.4f));
        PartDefinition p2 = p0.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(191, 0).addBox(-8.0f, 0.0f, -11.0f, 16.0f, 3.4f, 11.4f).texOffs(137, 25).addBox(-7.0f, -0.4f, -10.2f, 14.0f, 0.7f, 10.4f).texOffs(111, 51).addBox(-8.4f, 1.6f, -11.6f, 16.8f, 1.4f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 0.6f, 2.4f, 0.15f, 0.0f, 0.0f));
        p2.addOrReplaceChild("tongue", CubeListBuilder.create().texOffs(44, 39).addBox(-3.2f, -0.6f, -8.6f, 6.4f, 1.0f, 9.0f),
                PartPose.offsetAndRotation(0.0f, -0.6f, -1.0f, -0.08f, 0.0f, 0.0f));
        p0.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(40, 59).addBox(-2.1f, -1.35f, -0.6f, 4.2f, 2.7f, 1.2f),
                PartPose.offsetAndRotation(-4.4f, -7.2f, -8.0f, 0.0f, 0.0f, 0.12f));
        p0.addOrReplaceChild("nose_r", CubeListBuilder.create().texOffs(62, 59).addBox(-1.2f, -1.0f, -0.5f, 2.4f, 2.0f, 1.2f).texOffs(36, 64).addBox(-0.6f, -0.4f, -0.7f, 1.2f, 1.0f, 0.4f),
                PartPose.offset(-1.7f, -1.9f, -9.2f));
        PartDefinition p6 = p0.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(75, 39).addBox(-1.9f, -4.0f, -1.9f, 3.8f, 4.6f, 3.8f),
                PartPose.offsetAndRotation(-6.0f, -12.6f, -2.6f, 0.0f, 0.0f, -0.7f));
        PartDefinition p7 = p6.addOrReplaceChild("horn1_r", CubeListBuilder.create().texOffs(44, 51).addBox(-1.5f, -4.2f, -1.5f, 3.0f, 4.6f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -3.6f, 0.0f, 0.0f, 0.0f, -0.55f));
        PartDefinition p8 = p7.addOrReplaceChild("horn2_r", CubeListBuilder.create().texOffs(75, 51).addBox(-1.1f, -4.0f, -1.1f, 2.2f, 4.4f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -3.8f, 0.0f, 0.0f, 0.0f, 0.95f));
        p8.addOrReplaceChild("horn3_r", CubeListBuilder.create().texOffs(220, 51).addBox(-0.7f, -3.6f, -0.7f, 1.4f, 4.0f, 1.4f),
                PartPose.offsetAndRotation(0.0f, -3.6f, 0.0f, 0.0f, 0.0f, 0.95f));
        p0.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(84, 51).addBox(-1.6f, -4.6f, -0.6f, 3.2f, 5.0f, 1.2f).texOffs(246, 59).addBox(-0.9f, -3.6f, -0.9f, 1.8f, 3.4f, 0.5f),
                PartPose.offsetAndRotation(-9.0f, -8.6f, -1.6f, 0.0f, 0.5f, -1.0f));
        p0.addOrReplaceChild("fin_r", CubeListBuilder.create().texOffs(20, 39).addBox(-0.5f, -3.6f, 0.0f, 1.0f, 7.0f, 5.0f),
                PartPose.offsetAndRotation(-9.1f, -4.0f, 2.0f, 0.0f, -0.5f, 0.0f));
        p0.addOrReplaceChild("fang0_r", CubeListBuilder.create().texOffs(0, 64).addBox(-0.65f, 0.0f, -0.65f, 1.3f, 1.6f, 1.3f),
                PartPose.offset(-1.5f, 0.2f, -7.2f));
        p2.addOrReplaceChild("lfang0_r", CubeListBuilder.create().texOffs(6, 64).addBox(-0.65f, -1.2f, -0.65f, 1.3f, 1.28f, 1.3f),
                PartPose.offset(-2.4f, 0.2f, -10.4f));
        p0.addOrReplaceChild("fang1_r", CubeListBuilder.create().texOffs(162, 59).addBox(-0.7f, 0.0f, -0.7f, 1.4f, 2.0f, 1.4f),
                PartPose.offset(-3.6f, 0.2f, -7.2f));
        p2.addOrReplaceChild("lfang1_r", CubeListBuilder.create().texOffs(12, 64).addBox(-0.7f, -1.5f, -0.7f, 1.4f, 1.6f, 1.4f),
                PartPose.offset(-4.5f, 0.2f, -10.4f));
        p0.addOrReplaceChild("fang2_r", CubeListBuilder.create().texOffs(204, 51).addBox(-0.9f, 0.0f, -0.9f, 1.8f, 3.8f, 1.8f),
                PartPose.offset(-6.6f, 0.2f, -7.2f));
        p2.addOrReplaceChild("lfang2_r", CubeListBuilder.create().texOffs(0, 59).addBox(-0.9f, -2.85f, -0.9f, 1.8f, 3.04f, 1.8f),
                PartPose.offset(-5.2f, 0.2f, -10.4f));
        p0.addOrReplaceChild("fang3_r", CubeListBuilder.create().texOffs(168, 59).addBox(-0.6f, 0.0f, -0.8f, 1.2f, 1.8f, 1.6f),
                PartPose.offset(-7.2f, 0.2f, -4.6f));
        p2.addOrReplaceChild("lfang3_r", CubeListBuilder.create().texOffs(174, 59).addBox(-0.6f, -1.4f, -0.8f, 1.2f, 1.6f, 1.6f),
                PartPose.offset(-7.0f, 0.2f, -7.6f));
        p0.addOrReplaceChild("fang4_r", CubeListBuilder.create().texOffs(180, 59).addBox(-0.6f, 0.0f, -0.8f, 1.2f, 1.8f, 1.6f),
                PartPose.offset(-7.2f, 0.2f, -2.0f));
        p2.addOrReplaceChild("lfang4_r", CubeListBuilder.create().texOffs(186, 59).addBox(-0.6f, -1.4f, -0.8f, 1.2f, 1.6f, 1.6f),
                PartPose.offset(-7.0f, 0.2f, -5.0f));
        p0.addOrReplaceChild("fang5_r", CubeListBuilder.create().texOffs(192, 59).addBox(-0.6f, 0.0f, -0.8f, 1.2f, 1.8f, 1.6f),
                PartPose.offset(-7.2f, 0.2f, 0.6f));
        p2.addOrReplaceChild("lfang5_r", CubeListBuilder.create().texOffs(198, 59).addBox(-0.6f, -1.4f, -0.8f, 1.2f, 1.6f, 1.6f),
                PartPose.offset(-7.0f, 0.2f, -2.4f));
        p0.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(51, 59).addBox(-2.1f, -1.35f, -0.6f, 4.2f, 2.7f, 1.2f),
                PartPose.offsetAndRotation(4.4f, -7.2f, -8.0f, 0.0f, 0.0f, -0.12f));
        p0.addOrReplaceChild("nose_l", CubeListBuilder.create().texOffs(70, 59).addBox(-1.2f, -1.0f, -0.5f, 2.4f, 2.0f, 1.2f).texOffs(40, 64).addBox(-0.6f, -0.4f, -0.7f, 1.2f, 1.0f, 0.4f),
                PartPose.offset(1.7f, -1.9f, -9.2f));
        PartDefinition p26 = p0.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(91, 39).addBox(-1.9f, -4.0f, -1.9f, 3.8f, 4.6f, 3.8f),
                PartPose.offsetAndRotation(6.0f, -12.6f, -2.6f, 0.0f, 0.0f, 0.7f));
        PartDefinition p27 = p26.addOrReplaceChild("horn1_l", CubeListBuilder.create().texOffs(56, 51).addBox(-1.5f, -4.2f, -1.5f, 3.0f, 4.6f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -3.6f, 0.0f, 0.0f, 0.0f, 0.55f));
        PartDefinition p28 = p27.addOrReplaceChild("horn2_l", CubeListBuilder.create().texOffs(93, 51).addBox(-1.1f, -4.0f, -1.1f, 2.2f, 4.4f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -3.8f, 0.0f, 0.0f, 0.0f, -0.95f));
        p28.addOrReplaceChild("horn3_l", CubeListBuilder.create().texOffs(226, 51).addBox(-0.7f, -3.6f, -0.7f, 1.4f, 4.0f, 1.4f),
                PartPose.offsetAndRotation(0.0f, -3.6f, 0.0f, 0.0f, 0.0f, -0.95f));
        p0.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(102, 51).addBox(-1.6f, -4.6f, -0.6f, 3.2f, 5.0f, 1.2f).texOffs(251, 59).addBox(-0.9f, -3.6f, -0.9f, 1.8f, 3.4f, 0.5f),
                PartPose.offsetAndRotation(9.0f, -8.6f, -1.6f, 0.0f, -0.5f, 1.0f));
        p0.addOrReplaceChild("fin_l", CubeListBuilder.create().texOffs(32, 39).addBox(-0.5f, -3.6f, 0.0f, 1.0f, 7.0f, 5.0f),
                PartPose.offsetAndRotation(9.1f, -4.0f, 2.0f, 0.0f, 0.5f, 0.0f));
        p0.addOrReplaceChild("fang0_l", CubeListBuilder.create().texOffs(18, 64).addBox(-0.65f, 0.0f, -0.65f, 1.3f, 1.6f, 1.3f),
                PartPose.offset(1.5f, 0.2f, -7.2f));
        p2.addOrReplaceChild("lfang0_l", CubeListBuilder.create().texOffs(24, 64).addBox(-0.65f, -1.2f, -0.65f, 1.3f, 1.28f, 1.3f),
                PartPose.offset(2.4f, 0.2f, -10.4f));
        p0.addOrReplaceChild("fang1_l", CubeListBuilder.create().texOffs(204, 59).addBox(-0.7f, 0.0f, -0.7f, 1.4f, 2.0f, 1.4f),
                PartPose.offset(3.6f, 0.2f, -7.2f));
        p2.addOrReplaceChild("lfang1_l", CubeListBuilder.create().texOffs(30, 64).addBox(-0.7f, -1.5f, -0.7f, 1.4f, 1.6f, 1.4f),
                PartPose.offset(4.5f, 0.2f, -10.4f));
        p0.addOrReplaceChild("fang2_l", CubeListBuilder.create().texOffs(212, 51).addBox(-0.9f, 0.0f, -0.9f, 1.8f, 3.8f, 1.8f),
                PartPose.offset(6.6f, 0.2f, -7.2f));
        p2.addOrReplaceChild("lfang2_l", CubeListBuilder.create().texOffs(8, 59).addBox(-0.9f, -2.85f, -0.9f, 1.8f, 3.04f, 1.8f),
                PartPose.offset(5.2f, 0.2f, -10.4f));
        p0.addOrReplaceChild("fang3_l", CubeListBuilder.create().texOffs(210, 59).addBox(-0.6f, 0.0f, -0.8f, 1.2f, 1.8f, 1.6f),
                PartPose.offset(7.2f, 0.2f, -4.6f));
        p2.addOrReplaceChild("lfang3_l", CubeListBuilder.create().texOffs(216, 59).addBox(-0.6f, -1.4f, -0.8f, 1.2f, 1.6f, 1.6f),
                PartPose.offset(7.0f, 0.2f, -7.6f));
        p0.addOrReplaceChild("fang4_l", CubeListBuilder.create().texOffs(222, 59).addBox(-0.6f, 0.0f, -0.8f, 1.2f, 1.8f, 1.6f),
                PartPose.offset(7.2f, 0.2f, -2.0f));
        p2.addOrReplaceChild("lfang4_l", CubeListBuilder.create().texOffs(228, 59).addBox(-0.6f, -1.4f, -0.8f, 1.2f, 1.6f, 1.6f),
                PartPose.offset(7.0f, 0.2f, -5.0f));
        p0.addOrReplaceChild("fang5_l", CubeListBuilder.create().texOffs(234, 59).addBox(-0.6f, 0.0f, -0.8f, 1.2f, 1.8f, 1.6f),
                PartPose.offset(7.2f, 0.2f, 0.6f));
        p2.addOrReplaceChild("lfang5_l", CubeListBuilder.create().texOffs(240, 59).addBox(-0.6f, -1.4f, -0.8f, 1.2f, 1.6f, 1.6f),
                PartPose.offset(7.0f, 0.2f, -2.4f));
        PartDefinition p44 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(58, 0).addBox(-7.0f, -7.0f, 0.0f, 14.0f, 12.0f, 7.0f).texOffs(100, 0).addBox(-6.0f, -6.2f, 6.0f, 12.0f, 10.6f, 5.6f).texOffs(59, 25).addBox(-1.0f, -8.8f, -0.6f, 2.0f, 2.4f, 11.0f),
                PartPose.offset(0.0f, 14.0f, 2.0f));
        p44.addOrReplaceChild("spine0", CubeListBuilder.create().texOffs(16, 59).addBox(-0.6f, -2.4f, -0.7f, 1.2f, 2.8f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -8.0f, 1.6f, -0.5f, 0.0f, 0.0f));
        p44.addOrReplaceChild("spine1", CubeListBuilder.create().texOffs(22, 59).addBox(-0.6f, -2.4f, -0.7f, 1.2f, 2.8f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -8.0f, 4.2f, -0.5f, 0.0f, 0.0f));
        p44.addOrReplaceChild("spine2", CubeListBuilder.create().texOffs(28, 59).addBox(-0.6f, -2.4f, -0.7f, 1.2f, 2.8f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -8.0f, 6.8f, -0.5f, 0.0f, 0.0f));
        p44.addOrReplaceChild("spine3", CubeListBuilder.create().texOffs(34, 59).addBox(-0.6f, -2.4f, -0.7f, 1.2f, 2.8f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -8.0f, 9.4f, -0.5f, 0.0f, 0.0f));
        PartDefinition p49 = root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(186, 25).addBox(-2.3f, -2.4f, -2.5f, 4.6f, 6.2f, 5.0f),
                PartPose.offset(-6.6f, 16.0f, -3.2f));
        PartDefinition p50 = p49.addOrReplaceChild("low0", CubeListBuilder.create().texOffs(107, 39).addBox(-1.8f, -0.8f, -2.0f, 3.6f, 4.4f, 4.0f),
                PartPose.offset(0.0f, 3.2f, 0.0f));
        PartDefinition p51 = p50.addOrReplaceChild("foot0", CubeListBuilder.create().texOffs(203, 39).addBox(-2.6f, 0.0f, -3.4f, 5.2f, 2.1f, 5.8f),
                PartPose.offset(0.0f, 3.0f, 0.0f));
        p51.addOrReplaceChild("c_0_0", CubeListBuilder.create().texOffs(78, 59).addBox(-0.5f, -0.6f, -2.0f, 1.0f, 1.4f, 2.3f),
                PartPose.offsetAndRotation(-1.7f, 1.2f, -3.2f, 0.3f, 0.0f, 0.0f));
        p51.addOrReplaceChild("c_0_1", CubeListBuilder.create().texOffs(85, 59).addBox(-0.5f, -0.6f, -2.0f, 1.0f, 1.4f, 2.3f),
                PartPose.offsetAndRotation(0.0f, 1.2f, -3.2f, 0.3f, 0.0f, 0.0f));
        p51.addOrReplaceChild("c_0_2", CubeListBuilder.create().texOffs(92, 59).addBox(-0.5f, -0.6f, -2.0f, 1.0f, 1.4f, 2.3f),
                PartPose.offsetAndRotation(1.7f, 1.2f, -3.2f, 0.3f, 0.0f, 0.0f));
        PartDefinition p55 = root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(206, 25).addBox(-2.3f, -2.4f, -2.5f, 4.6f, 6.2f, 5.0f),
                PartPose.offset(6.6f, 16.0f, -3.2f));
        PartDefinition p56 = p55.addOrReplaceChild("low1", CubeListBuilder.create().texOffs(123, 39).addBox(-1.8f, -0.8f, -2.0f, 3.6f, 4.4f, 4.0f),
                PartPose.offset(0.0f, 3.2f, 0.0f));
        PartDefinition p57 = p56.addOrReplaceChild("foot1", CubeListBuilder.create().texOffs(225, 39).addBox(-2.6f, 0.0f, -3.4f, 5.2f, 2.1f, 5.8f),
                PartPose.offset(0.0f, 3.0f, 0.0f));
        p57.addOrReplaceChild("c_1_0", CubeListBuilder.create().texOffs(99, 59).addBox(-0.5f, -0.6f, -2.0f, 1.0f, 1.4f, 2.3f),
                PartPose.offsetAndRotation(-1.7f, 1.2f, -3.2f, 0.3f, 0.0f, 0.0f));
        p57.addOrReplaceChild("c_1_1", CubeListBuilder.create().texOffs(106, 59).addBox(-0.5f, -0.6f, -2.0f, 1.0f, 1.4f, 2.3f),
                PartPose.offsetAndRotation(0.0f, 1.2f, -3.2f, 0.3f, 0.0f, 0.0f));
        p57.addOrReplaceChild("c_1_2", CubeListBuilder.create().texOffs(113, 59).addBox(-0.5f, -0.6f, -2.0f, 1.0f, 1.4f, 2.3f),
                PartPose.offsetAndRotation(1.7f, 1.2f, -3.2f, 0.3f, 0.0f, 0.0f));
        PartDefinition p61 = root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(226, 25).addBox(-2.3f, -2.4f, -2.5f, 4.6f, 7.0f, 5.0f),
                PartPose.offset(-5.0f, 14.4f, 8.6f));
        PartDefinition p62 = p61.addOrReplaceChild("low2", CubeListBuilder.create().texOffs(139, 39).addBox(-1.8f, -0.8f, -2.0f, 3.6f, 5.0f, 4.0f),
                PartPose.offset(0.0f, 4.0f, 0.0f));
        PartDefinition p63 = p62.addOrReplaceChild("foot2", CubeListBuilder.create().texOffs(0, 51).addBox(-2.6f, 0.7f, -3.4f, 5.2f, 2.1f, 5.8f),
                PartPose.offset(0.0f, 3.6f, 0.0f));
        p63.addOrReplaceChild("c_2_0", CubeListBuilder.create().texOffs(120, 59).addBox(-0.5f, -0.6f, -2.0f, 1.0f, 1.4f, 2.3f),
                PartPose.offsetAndRotation(-1.7f, 1.9f, -3.2f, 0.3f, 0.0f, 0.0f));
        p63.addOrReplaceChild("c_2_1", CubeListBuilder.create().texOffs(127, 59).addBox(-0.5f, -0.6f, -2.0f, 1.0f, 1.4f, 2.3f),
                PartPose.offsetAndRotation(0.0f, 1.9f, -3.2f, 0.3f, 0.0f, 0.0f));
        p63.addOrReplaceChild("c_2_2", CubeListBuilder.create().texOffs(134, 59).addBox(-0.5f, -0.6f, -2.0f, 1.0f, 1.4f, 2.3f),
                PartPose.offsetAndRotation(1.7f, 1.9f, -3.2f, 0.3f, 0.0f, 0.0f));
        PartDefinition p67 = root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(0, 39).addBox(-2.3f, -2.4f, -2.5f, 4.6f, 7.0f, 5.0f),
                PartPose.offset(5.0f, 14.4f, 8.6f));
        PartDefinition p68 = p67.addOrReplaceChild("low3", CubeListBuilder.create().texOffs(155, 39).addBox(-1.8f, -0.8f, -2.0f, 3.6f, 5.0f, 4.0f),
                PartPose.offset(0.0f, 4.0f, 0.0f));
        PartDefinition p69 = p68.addOrReplaceChild("foot3", CubeListBuilder.create().texOffs(22, 51).addBox(-2.6f, 0.7f, -3.4f, 5.2f, 2.1f, 5.8f),
                PartPose.offset(0.0f, 3.6f, 0.0f));
        p69.addOrReplaceChild("c_3_0", CubeListBuilder.create().texOffs(141, 59).addBox(-0.5f, -0.6f, -2.0f, 1.0f, 1.4f, 2.3f),
                PartPose.offsetAndRotation(-1.7f, 1.9f, -3.2f, 0.3f, 0.0f, 0.0f));
        p69.addOrReplaceChild("c_3_1", CubeListBuilder.create().texOffs(148, 59).addBox(-0.5f, -0.6f, -2.0f, 1.0f, 1.4f, 2.3f),
                PartPose.offsetAndRotation(0.0f, 1.9f, -3.2f, 0.3f, 0.0f, 0.0f));
        p69.addOrReplaceChild("c_3_2", CubeListBuilder.create().texOffs(155, 59).addBox(-0.5f, -0.6f, -2.0f, 1.0f, 1.4f, 2.3f),
                PartPose.offsetAndRotation(1.7f, 1.9f, -3.2f, 0.3f, 0.0f, 0.0f));
        PartDefinition p73 = p44.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(169, 51).addBox(-1.3f, -1.3f, -0.3f, 2.6f, 2.6f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -3.4f, 11.4f, -0.3f, 0.0f, 0.0f));
        PartDefinition p74 = p73.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(193, 51).addBox(-1.15f, -1.15f, -0.3f, 2.3f, 2.3f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.4f, 0.25f, 0.0f, 0.0f));
        PartDefinition p75 = p74.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(232, 51).addBox(-1.0f, -1.0f, -0.3f, 2.0f, 2.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.4f, 0.25f, 0.0f, 0.0f));
        p75.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(242, 51).addBox(-0.85f, -0.85f, -0.3f, 1.7f, 1.7f, 3.0f).texOffs(181, 51).addBox(-1.6f, -1.6f, 1.6f, 3.2f, 3.2f, 2.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.4f, 0.25f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
