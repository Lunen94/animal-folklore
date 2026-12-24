package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** 아스피도켈론 (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class AspidocheloneGeo {
    private AspidocheloneGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "neck=neck;head=head;jaw=head/jaw;moss0=head/jaw/moss0;moss1=head/jaw/moss1;moss2=head/jaw/moss2;moss3=head/jaw/moss3;moss4=head/jaw/moss4;eye_r=head/eye_r;coral0_r=head/coral0_r;coral1_r=head/coral1_r;coral2_r=head/coral2_r;nose_r=head/nose_r;front_r=front_r;fronta_r=front_r/fronta_r;frontb_r=front_r/fronta_r/frontb_r;barn0_r=front_r/barn0_r;barn1_r=front_r/barn1_r;barn2_r=front_r/barn2_r;back_r=back_r;backa_r=back_r/backa_r;eye_l=head/eye_l;coral0_l=head/coral0_l;coral1_l=head/coral1_l;coral2_l=head/coral2_l;nose_l=head/nose_l;front_l=front_l;fronta_l=front_l/fronta_l;frontb_l=front_l/fronta_l/frontb_l;barn0_l=front_l/barn0_l;barn1_l=front_l/barn1_l;barn2_l=front_l/barn2_l;back_l=back_l;backa_l=back_l/backa_l;tail0=tail0;tail1=tail0/tail1;tail2=tail0/tail1/tail2;tail3=tail0/tail1/tail2/tail3";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0f, -5.4f, -7.4f, 14.0f, 11.0f, 12.0f).texOffs(176, 23).addBox(-5.0f, -6.4f, -7.0f, 10.0f, 1.4f, 11.0f),
                PartPose.offset(0.0f, 14.0f, -22.0f));
        PartDefinition p1 = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(52, 0).addBox(-8.4f, -6.6f, -10.0f, 16.8f, 10.4f, 11.0f).texOffs(431, 0).addBox(-6.6f, -5.0f, -15.6f, 13.2f, 8.4f, 6.4f).texOffs(441, 23).addBox(-4.6f, -3.4f, -17.8f, 9.2f, 5.4f, 3.0f).texOffs(241, 37).addBox(-2.2f, 1.0f, -18.4f, 4.4f, 3.4f, 2.0f).texOffs(218, 23).addBox(-7.4f, -8.0f, -8.6f, 14.8f, 1.8f, 9.0f).texOffs(412, 23).addBox(-3.6f, -6.2f, -14.6f, 7.2f, 1.6f, 7.0f).texOffs(0, 23).addBox(-6.0f, 3.4f, -15.0f, 12.0f, 0.6f, 13.0f),
                PartPose.offset(0.0f, 14.0f, -28.0f));
        PartDefinition p2 = p1.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(210, 0).addBox(-7.0f, 0.0f, -13.6f, 14.0f, 3.4f, 14.4f).texOffs(130, 23).addBox(-5.4f, -0.5f, -13.0f, 10.8f, 0.8f, 12.0f).texOffs(128, 37).addBox(-3.4f, -1.0f, -15.4f, 6.8f, 3.4f, 3.0f),
                PartPose.offset(0.0f, 4.0f, -1.0f));
        p2.addOrReplaceChild("moss0", CubeListBuilder.create().texOffs(482, 37).addBox(-2.0f, 0.0f, 0.0f, 4.0f, 5.0f, 0.0f).texOffs(487, 23).addBox(0.0f, 0.0f, -1.6f, 0.0f, 5.0f, 3.2f),
                PartPose.offset(-5.0f, 3.0f, -11.0f));
        p2.addOrReplaceChild("moss1", CubeListBuilder.create().texOffs(350, 37).addBox(-2.0f, 0.0f, 0.0f, 4.0f, 6.0f, 0.0f).texOffs(494, 23).addBox(0.0f, 0.0f, -1.6f, 0.0f, 5.0f, 3.2f),
                PartPose.offsetAndRotation(-2.5f, 3.0f, -9.5f, 0.0f, 0.3f, 0.0f));
        p2.addOrReplaceChild("moss2", CubeListBuilder.create().texOffs(163, 37).addBox(-2.0f, 0.0f, 0.0f, 4.0f, 7.0f, 0.0f).texOffs(501, 23).addBox(0.0f, 0.0f, -1.6f, 0.0f, 5.0f, 3.2f),
                PartPose.offsetAndRotation(0.0f, 3.0f, -11.0f, 0.0f, 0.6f, 0.0f));
        p2.addOrReplaceChild("moss3", CubeListBuilder.create().texOffs(490, 37).addBox(-2.0f, 0.0f, 0.0f, 4.0f, 5.0f, 0.0f).texOffs(0, 37).addBox(0.0f, 0.0f, -1.6f, 0.0f, 5.0f, 3.2f),
                PartPose.offsetAndRotation(2.5f, 3.0f, -9.5f, 0.0f, 0.9f, 0.0f));
        p2.addOrReplaceChild("moss4", CubeListBuilder.create().texOffs(358, 37).addBox(-2.0f, 0.0f, 0.0f, 4.0f, 6.0f, 0.0f).texOffs(7, 37).addBox(0.0f, 0.0f, -1.6f, 0.0f, 5.0f, 3.2f),
                PartPose.offsetAndRotation(5.0f, 3.0f, -11.0f, 0.0f, 1.2f, 0.0f));
        p1.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(213, 37).addBox(-2.4f, -1.7f, -0.9f, 4.8f, 3.4f, 1.8f).texOffs(0, 46).addBox(-1.8f, -1.15f, -1.2f, 3.6f, 2.3f, 0.8f),
                PartPose.offsetAndRotation(-7.2f, -2.4f, -10.0f, 0.0f, 0.6f, 0.0f));
        p1.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(171, 37).addBox(-3.4f, -1.1f, -1.4f, 6.8f, 2.2f, 3.4f),
                PartPose.offsetAndRotation(-6.8f, -5.0f, -10.4f, 0.1f, 0.5f, 0.3f));
        p1.addOrReplaceChild("coral0_r", CubeListBuilder.create().texOffs(366, 37).addBox(-0.7f, -4.0f, -0.7f, 1.4f, 4.4f, 1.4f).texOffs(18, 46).addBox(-0.45f, -6.0f, -0.45f, 0.9f, 2.4f, 0.9f).texOffs(102, 46).addBox(-2.0f, -3.0f, -0.4f, 1.6f, 0.9f, 0.9f).texOffs(54, 46).addBox(-2.0f, -4.6f, -0.4f, 0.8f, 1.8f, 0.8f).texOffs(107, 46).addBox(0.6f, -2.2f, -0.4f, 1.6f, 0.9f, 0.9f).texOffs(58, 46).addBox(1.4f, -3.8f, -0.4f, 0.8f, 1.8f, 0.8f),
                PartPose.offsetAndRotation(-3.0f, -7.6f, -6.0f, -0.0f, 0.0f, -0.15f));
        p1.addOrReplaceChild("coral1_r", CubeListBuilder.create().texOffs(372, 37).addBox(-0.7f, -3.4f, -0.7f, 1.4f, 3.8f, 1.4f).texOffs(22, 46).addBox(-0.45f, -5.2f, -0.45f, 0.9f, 2.4f, 0.9f).texOffs(112, 46).addBox(-2.0f, -3.0f, -0.4f, 1.6f, 0.9f, 0.9f).texOffs(62, 46).addBox(-2.0f, -4.6f, -0.4f, 0.8f, 1.8f, 0.8f).texOffs(117, 46).addBox(0.6f, -2.2f, -0.4f, 1.6f, 0.9f, 0.9f).texOffs(66, 46).addBox(1.4f, -3.8f, -0.4f, 0.8f, 1.8f, 0.8f),
                PartPose.offsetAndRotation(-5.0f, -7.6f, -3.4f, -0.2f, 1.0f, -0.3f));
        p1.addOrReplaceChild("coral2_r", CubeListBuilder.create().texOffs(498, 37).addBox(-0.7f, -2.8f, -0.7f, 1.4f, 3.2f, 1.4f).texOffs(26, 46).addBox(-0.45f, -4.4f, -0.45f, 0.9f, 2.4f, 0.9f).texOffs(122, 46).addBox(-2.0f, -3.0f, -0.4f, 1.6f, 0.9f, 0.9f).texOffs(70, 46).addBox(-2.0f, -4.6f, -0.4f, 0.8f, 1.8f, 0.8f).texOffs(127, 46).addBox(0.6f, -2.2f, -0.4f, 1.6f, 0.9f, 0.9f).texOffs(74, 46).addBox(1.4f, -3.8f, -0.4f, 0.8f, 1.8f, 0.8f),
                PartPose.offsetAndRotation(-7.0f, -7.6f, -0.8f, -0.4f, 2.0f, -0.45f));
        p1.addOrReplaceChild("nose_r", CubeListBuilder.create().texOffs(42, 46).addBox(-0.8f, -0.7f, -0.6f, 1.6f, 1.4f, 1.2f),
                PartPose.offset(-2.0f, -3.6f, -17.6f));
        PartDefinition p14 = root.addOrReplaceChild("front_r", CubeListBuilder.create().texOffs(108, 0).addBox(-11.0f, -2.8f, -6.6f, 12.0f, 5.6f, 13.2f).texOffs(267, 0).addBox(-17.0f, -2.0f, -5.6f, 8.0f, 4.0f, 12.4f),
                PartPose.offset(-24.0f, 18.0f, -16.0f));
        PartDefinition p15 = p14.addOrReplaceChild("fronta_r", CubeListBuilder.create().texOffs(50, 23).addBox(-8.0f, -1.5f, -5.0f, 9.0f, 3.0f, 11.0f).texOffs(266, 23).addBox(-13.0f, -1.0f, -3.6f, 7.0f, 2.0f, 8.4f),
                PartPose.offsetAndRotation(-16.0f, 0.0f, 0.6f, 0.0f, 0.12f, 0.0f));
        p15.addOrReplaceChild("frontb_r", CubeListBuilder.create().texOffs(14, 37).addBox(-6.4f, -0.7f, -2.8f, 7.0f, 1.4f, 6.4f).texOffs(390, 37).addBox(-9.0f, -0.45f, -1.2f, 4.0f, 0.9f, 3.6f),
                PartPose.offsetAndRotation(-12.0f, 0.0f, 1.0f, 0.0f, 0.2f, 0.0f));
        p14.addOrReplaceChild("c_f0r", CubeListBuilder.create().texOffs(254, 37).addBox(-1.0f, -0.8f, -3.0f, 2.0f, 1.8f, 3.6f),
                PartPose.offsetAndRotation(-6.0f, 0.0f, -5.6f, 0.0f, 0.2f, 0.0f));
        p14.addOrReplaceChild("c_f1r", CubeListBuilder.create().texOffs(266, 37).addBox(-1.0f, -0.8f, -3.0f, 2.0f, 1.8f, 3.6f),
                PartPose.offsetAndRotation(-11.0f, 0.0f, -5.6f, 0.0f, 0.2f, 0.0f));
        p15.addOrReplaceChild("c_f2r", CubeListBuilder.create().texOffs(278, 37).addBox(-1.0f, -0.8f, -3.0f, 2.0f, 1.8f, 3.6f),
                PartPose.offsetAndRotation(-6.0f, 0.0f, -4.6f, 0.0f, 0.2f, 0.0f));
        p15.addOrReplaceChild("c_f3r", CubeListBuilder.create().texOffs(290, 37).addBox(-1.0f, -0.8f, -3.0f, 2.0f, 1.8f, 3.6f),
                PartPose.offsetAndRotation(-11.0f, 0.0f, -4.6f, 0.0f, 0.2f, 0.0f));
        p14.addOrReplaceChild("barn0_r", CubeListBuilder.create().texOffs(422, 37).addBox(-1.2f, -1.4f, -1.2f, 2.4f, 1.8f, 2.4f),
                PartPose.offsetAndRotation(-4.0f, -2.8f, -1.0f, 0.0f, 0.0f, -0.2f));
        p14.addOrReplaceChild("barn1_r", CubeListBuilder.create().texOffs(432, 37).addBox(-1.2f, -1.4f, -1.2f, 2.4f, 1.8f, 2.4f),
                PartPose.offsetAndRotation(-8.0f, -2.4f, 1.0f, 0.0f, 1.0f, -0.2f));
        p14.addOrReplaceChild("barn2_r", CubeListBuilder.create().texOffs(442, 37).addBox(-1.2f, -1.4f, -1.2f, 2.4f, 1.8f, 2.4f),
                PartPose.offsetAndRotation(-12.0f, -2.0f, 3.0f, 0.0f, 2.0f, -0.2f));
        PartDefinition p24 = root.addOrReplaceChild("back_r", CubeListBuilder.create().texOffs(349, 0).addBox(-9.0f, -2.2f, -5.0f, 10.0f, 4.4f, 10.4f),
                PartPose.offset(-22.0f, 19.0f, 20.0f));
        p24.addOrReplaceChild("backa_r", CubeListBuilder.create().texOffs(328, 23).addBox(-6.0f, -1.4f, -3.8f, 6.6f, 2.8f, 8.0f).texOffs(86, 37).addBox(-10.0f, -0.8f, -2.4f, 5.0f, 1.6f, 5.4f),
                PartPose.offsetAndRotation(-8.4f, 0.0f, 0.4f, 0.0f, 0.2f, 0.0f));
        p1.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(227, 37).addBox(-2.4f, -1.7f, -0.9f, 4.8f, 3.4f, 1.8f).texOffs(9, 46).addBox(-1.8f, -1.15f, -1.2f, 3.6f, 2.3f, 0.8f),
                PartPose.offsetAndRotation(7.2f, -2.4f, -10.0f, 0.0f, -0.6f, 0.0f));
        p1.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(192, 37).addBox(-3.4f, -1.1f, -1.4f, 6.8f, 2.2f, 3.4f),
                PartPose.offsetAndRotation(6.8f, -5.0f, -10.4f, 0.1f, -0.5f, -0.3f));
        p1.addOrReplaceChild("coral0_l", CubeListBuilder.create().texOffs(378, 37).addBox(-0.7f, -4.0f, -0.7f, 1.4f, 4.4f, 1.4f).texOffs(30, 46).addBox(-0.45f, -6.0f, -0.45f, 0.9f, 2.4f, 0.9f).texOffs(132, 46).addBox(-2.0f, -3.0f, -0.4f, 1.6f, 0.9f, 0.9f).texOffs(78, 46).addBox(-2.0f, -4.6f, -0.4f, 0.8f, 1.8f, 0.8f).texOffs(137, 46).addBox(0.6f, -2.2f, -0.4f, 1.6f, 0.9f, 0.9f).texOffs(82, 46).addBox(1.4f, -3.8f, -0.4f, 0.8f, 1.8f, 0.8f),
                PartPose.offsetAndRotation(3.0f, -7.6f, -6.0f, -0.0f, 0.0f, 0.15f));
        p1.addOrReplaceChild("coral1_l", CubeListBuilder.create().texOffs(384, 37).addBox(-0.7f, -3.4f, -0.7f, 1.4f, 3.8f, 1.4f).texOffs(34, 46).addBox(-0.45f, -5.2f, -0.45f, 0.9f, 2.4f, 0.9f).texOffs(142, 46).addBox(-2.0f, -3.0f, -0.4f, 1.6f, 0.9f, 0.9f).texOffs(86, 46).addBox(-2.0f, -4.6f, -0.4f, 0.8f, 1.8f, 0.8f).texOffs(147, 46).addBox(0.6f, -2.2f, -0.4f, 1.6f, 0.9f, 0.9f).texOffs(90, 46).addBox(1.4f, -3.8f, -0.4f, 0.8f, 1.8f, 0.8f),
                PartPose.offsetAndRotation(5.0f, -7.6f, -3.4f, -0.2f, 1.0f, 0.3f));
        p1.addOrReplaceChild("coral2_l", CubeListBuilder.create().texOffs(504, 37).addBox(-0.7f, -2.8f, -0.7f, 1.4f, 3.2f, 1.4f).texOffs(38, 46).addBox(-0.45f, -4.4f, -0.45f, 0.9f, 2.4f, 0.9f).texOffs(152, 46).addBox(-2.0f, -3.0f, -0.4f, 1.6f, 0.9f, 0.9f).texOffs(94, 46).addBox(-2.0f, -4.6f, -0.4f, 0.8f, 1.8f, 0.8f).texOffs(157, 46).addBox(0.6f, -2.2f, -0.4f, 1.6f, 0.9f, 0.9f).texOffs(98, 46).addBox(1.4f, -3.8f, -0.4f, 0.8f, 1.8f, 0.8f),
                PartPose.offsetAndRotation(7.0f, -7.6f, -0.8f, -0.4f, 2.0f, 0.45f));
        p1.addOrReplaceChild("nose_l", CubeListBuilder.create().texOffs(48, 46).addBox(-0.8f, -0.7f, -0.6f, 1.6f, 1.4f, 1.2f),
                PartPose.offset(2.0f, -3.6f, -17.6f));
        PartDefinition p32 = root.addOrReplaceChild("front_l", CubeListBuilder.create().texOffs(159, 0).addBox(-1.0f, -2.8f, -6.6f, 12.0f, 5.6f, 13.2f).texOffs(308, 0).addBox(9.0f, -2.0f, -5.6f, 8.0f, 4.0f, 12.4f),
                PartPose.offset(24.0f, 18.0f, -16.0f));
        PartDefinition p33 = p32.addOrReplaceChild("fronta_l", CubeListBuilder.create().texOffs(90, 23).addBox(-1.0f, -1.5f, -5.0f, 9.0f, 3.0f, 11.0f).texOffs(297, 23).addBox(6.0f, -1.0f, -3.6f, 7.0f, 2.0f, 8.4f),
                PartPose.offsetAndRotation(16.0f, 0.0f, 0.6f, 0.0f, -0.12f, 0.0f));
        p33.addOrReplaceChild("frontb_l", CubeListBuilder.create().texOffs(41, 37).addBox(-0.6f, -0.7f, -2.8f, 7.0f, 1.4f, 6.4f).texOffs(406, 37).addBox(5.0f, -0.45f, -1.2f, 4.0f, 0.9f, 3.6f),
                PartPose.offsetAndRotation(12.0f, 0.0f, 1.0f, 0.0f, -0.2f, 0.0f));
        p32.addOrReplaceChild("c_f0l", CubeListBuilder.create().texOffs(302, 37).addBox(-1.0f, -0.8f, -3.0f, 2.0f, 1.8f, 3.6f),
                PartPose.offsetAndRotation(6.0f, 0.0f, -5.6f, 0.0f, -0.2f, 0.0f));
        p32.addOrReplaceChild("c_f1l", CubeListBuilder.create().texOffs(314, 37).addBox(-1.0f, -0.8f, -3.0f, 2.0f, 1.8f, 3.6f),
                PartPose.offsetAndRotation(11.0f, 0.0f, -5.6f, 0.0f, -0.2f, 0.0f));
        p33.addOrReplaceChild("c_f2l", CubeListBuilder.create().texOffs(326, 37).addBox(-1.0f, -0.8f, -3.0f, 2.0f, 1.8f, 3.6f),
                PartPose.offsetAndRotation(6.0f, 0.0f, -4.6f, 0.0f, -0.2f, 0.0f));
        p33.addOrReplaceChild("c_f3l", CubeListBuilder.create().texOffs(338, 37).addBox(-1.0f, -0.8f, -3.0f, 2.0f, 1.8f, 3.6f),
                PartPose.offsetAndRotation(11.0f, 0.0f, -4.6f, 0.0f, -0.2f, 0.0f));
        p32.addOrReplaceChild("barn0_l", CubeListBuilder.create().texOffs(452, 37).addBox(-1.2f, -1.4f, -1.2f, 2.4f, 1.8f, 2.4f),
                PartPose.offsetAndRotation(4.0f, -2.8f, -1.0f, 0.0f, 0.0f, 0.2f));
        p32.addOrReplaceChild("barn1_l", CubeListBuilder.create().texOffs(462, 37).addBox(-1.2f, -1.4f, -1.2f, 2.4f, 1.8f, 2.4f),
                PartPose.offsetAndRotation(8.0f, -2.4f, 1.0f, 0.0f, 1.0f, 0.2f));
        p32.addOrReplaceChild("barn2_l", CubeListBuilder.create().texOffs(472, 37).addBox(-1.2f, -1.4f, -1.2f, 2.4f, 1.8f, 2.4f),
                PartPose.offsetAndRotation(12.0f, -2.0f, 3.0f, 0.0f, 2.0f, 0.2f));
        PartDefinition p42 = root.addOrReplaceChild("back_l", CubeListBuilder.create().texOffs(390, 0).addBox(-1.0f, -2.2f, -5.0f, 10.0f, 4.4f, 10.4f),
                PartPose.offset(22.0f, 19.0f, 20.0f));
        p42.addOrReplaceChild("backa_l", CubeListBuilder.create().texOffs(358, 23).addBox(-0.6f, -1.4f, -3.8f, 6.6f, 2.8f, 8.0f).texOffs(107, 37).addBox(5.0f, -0.8f, -2.4f, 5.0f, 1.6f, 5.4f),
                PartPose.offsetAndRotation(8.4f, 0.0f, 0.4f, 0.0f, -0.2f, 0.0f));
        PartDefinition p44 = root.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(388, 23).addBox(-3.2f, -2.4f, -0.3f, 6.4f, 4.8f, 5.2f),
                PartPose.offset(0.0f, 19.0f, 28.0f));
        PartDefinition p45 = p44.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(466, 23).addBox(-2.5f, -1.9f, -0.3f, 5.0f, 3.8f, 5.2f),
                PartPose.offset(0.0f, 0.0f, 4.6f));
        PartDefinition p46 = p45.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(68, 37).addBox(-1.8f, -1.4f, -0.3f, 3.6f, 2.8f, 5.2f),
                PartPose.offset(0.0f, 0.0f, 4.6f));
        p46.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(148, 37).addBox(-1.1f, -0.9f, -0.3f, 2.2f, 1.8f, 5.2f),
                PartPose.offset(0.0f, 0.0f, 4.6f));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
