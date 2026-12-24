package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** 라이주 (족제비·늑대) (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class RaijuGeo {
    private RaijuGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "weasel=weasel;w_body=weasel/w_body;w_neck=weasel/w_body/w_neck;w_head=weasel/w_body/w_neck/w_head;w_jaw=weasel/w_body/w_neck/w_head/w_jaw;w_ear_r=weasel/w_body/w_neck/w_head/w_ear_r;w_eye_r=weasel/w_body/w_neck/w_head/w_eye_r;w_ear_l=weasel/w_body/w_neck/w_head/w_ear_l;w_eye_l=weasel/w_body/w_neck/w_head/w_eye_l;w_leg0=weasel/w_leg0;w_low0=weasel/w_leg0/w_low0;w_foot0=weasel/w_leg0/w_low0/w_foot0;w_leg1=weasel/w_leg1;w_low1=weasel/w_leg1/w_low1;w_foot1=weasel/w_leg1/w_low1/w_foot1;w_leg2=weasel/w_leg2;w_low2=weasel/w_leg2/w_low2;w_foot2=weasel/w_leg2/w_low2/w_foot2;w_leg3=weasel/w_leg3;w_low3=weasel/w_leg3/w_low3;w_foot3=weasel/w_leg3/w_low3/w_foot3;w_tail0=weasel/w_body/w_tail0;w_tail1=weasel/w_body/w_tail0/w_tail1;w_tail2=weasel/w_body/w_tail0/w_tail1/w_tail2;w_tail3=weasel/w_body/w_tail0/w_tail1/w_tail2/w_tail3;w_tail4=weasel/w_body/w_tail0/w_tail1/w_tail2/w_tail3/w_tail4;wolf=wolf;f_body=wolf/f_body;fspine0=wolf/f_body/fspine0;fspine1=wolf/f_body/fspine1;fspine2=wolf/f_body/fspine2;fspine3=wolf/f_body/fspine3;fspine4=wolf/f_body/fspine4;fspine5=wolf/f_body/fspine5;fspine6=wolf/f_body/fspine6;ruff=wolf/f_body/ruff;f_neck=wolf/f_body/f_neck;f_head=wolf/f_body/f_neck/f_head;f_jaw=wolf/f_body/f_neck/f_head/f_jaw;f_ear_r=wolf/f_body/f_neck/f_head/f_ear_r;f_eye_r=wolf/f_body/f_neck/f_head/f_eye_r;cheek_r=wolf/f_body/f_neck/f_head/cheek_r;f_ear_l=wolf/f_body/f_neck/f_head/f_ear_l;f_eye_l=wolf/f_body/f_neck/f_head/f_eye_l;cheek_l=wolf/f_body/f_neck/f_head/cheek_l;f_leg0=wolf/f_leg0;f_low0=wolf/f_leg0/f_low0;f_foot0=wolf/f_leg0/f_low0/f_foot0;f_leg1=wolf/f_leg1;f_low1=wolf/f_leg1/f_low1;f_foot1=wolf/f_leg1/f_low1/f_foot1;f_leg2=wolf/f_leg2;f_low2=wolf/f_leg2/f_low2;f_foot2=wolf/f_leg2/f_low2/f_foot2;f_leg3=wolf/f_leg3;f_low3=wolf/f_leg3/f_low3;f_foot3=wolf/f_leg3/f_low3/f_foot3;f_tail0=wolf/f_body/f_tail0;f_tail1=wolf/f_body/f_tail0/f_tail1;f_tail2=wolf/f_body/f_tail0/f_tail1/f_tail2;f_tail3=wolf/f_body/f_tail0/f_tail1/f_tail2/f_tail3;f_tail4=wolf/f_body/f_tail0/f_tail1/f_tail2/f_tail3/f_tail4";
    /** 앞·뒤 발의 {발 높이, 발이 놓이는 앞뒤 자리}: 족제비, 늑대. */
    public static final float[] RIG_W = {1f, -0.1f, 1.3f, 0.5f}, RIG_F = {1.9f, -0.3f, 3.5f, 1.2f};

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("weasel", CubeListBuilder.create(),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("w_body", CubeListBuilder.create().texOffs(0, 14).addBox(-2.0f, -1.8f, -5.0f, 4.0f, 3.8f, 4.6f).texOffs(240, 14).addBox(-1.8f, -1.6f, -0.8f, 3.6f, 3.5f, 3.0f).texOffs(126, 14).addBox(-2.0f, -1.8f, 1.8f, 4.0f, 3.8f, 3.4f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p1.addOrReplaceChild("spine0", CubeListBuilder.create().texOffs(161, 35).addBox(-0.9f, -1.8f, 0.0f, 1.8f, 1.9f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -1.7f, -4.0f, -0.7f, 0.0f, 0.0f));
        p1.addOrReplaceChild("spine1", CubeListBuilder.create().texOffs(165, 35).addBox(-0.9f, -1.8f, 0.0f, 1.8f, 1.9f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -1.7f, -2.4f, -0.7f, 0.0f, 0.0f));
        p1.addOrReplaceChild("spine2", CubeListBuilder.create().texOffs(169, 35).addBox(-0.9f, -1.8f, 0.0f, 1.8f, 1.9f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -1.7f, -0.8f, -0.7f, 0.0f, 0.0f));
        p1.addOrReplaceChild("spine3", CubeListBuilder.create().texOffs(173, 35).addBox(-0.9f, -1.8f, 0.0f, 1.8f, 1.9f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -1.7f, 0.8f, -0.7f, 0.0f, 0.0f));
        p1.addOrReplaceChild("spine4", CubeListBuilder.create().texOffs(177, 35).addBox(-0.9f, -1.8f, 0.0f, 1.8f, 1.9f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -1.7f, 2.4f, -0.7f, 0.0f, 0.0f));
        p1.addOrReplaceChild("spine5", CubeListBuilder.create().texOffs(181, 35).addBox(-0.9f, -1.8f, 0.0f, 1.8f, 1.9f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -1.7f, 4.0f, -0.7f, 0.0f, 0.0f));
        PartDefinition p8 = p1.addOrReplaceChild("w_neck", CubeListBuilder.create().texOffs(103, 23).addBox(-1.7f, -1.6f, -1.4f, 3.4f, 3.4f, 2.4f),
                PartPose.offset(0.0f, -0.6f, -4.6f));
        PartDefinition p9 = p8.addOrReplaceChild("w_head", CubeListBuilder.create().texOffs(165, 14).addBox(-2.0f, -1.9f, -3.2f, 4.0f, 3.4f, 3.5f).texOffs(92, 30).addBox(-1.1f, -0.4f, -4.8f, 2.2f, 1.6f, 2.0f).texOffs(201, 35).addBox(-0.4f, -0.6f, -5.0f, 0.8f, 0.6f, 0.5f).texOffs(202, 30).addBox(-2.05f, -1.3f, -3.25f, 4.1f, 1.1f, 1.6f),
                PartPose.offset(0.0f, -0.4f, -1.1f));
        p9.addOrReplaceChild("w_jaw", CubeListBuilder.create().texOffs(214, 30).addBox(-0.9f, 0.0f, -2.0f, 1.8f, 0.6f, 2.4f),
                PartPose.offsetAndRotation(0.0f, 1.0f, -2.4f, 0.03f, 0.0f, 0.0f));
        p9.addOrReplaceChild("w_ear_r", CubeListBuilder.create().texOffs(54, 35).addBox(-0.8f, -1.7f, -0.3f, 1.6f, 1.9f, 0.6f).texOffs(204, 35).addBox(-0.45f, -1.2f, -0.4f, 0.9f, 1.2f, 0.2f),
                PartPose.offsetAndRotation(-1.4f, -1.6f, -1.2f, 0.0f, 0.0f, -0.35f));
        p9.addOrReplaceChild("w_eye_r", CubeListBuilder.create().texOffs(207, 35).addBox(-0.5f, -0.4f, -0.15f, 1.0f, 0.8f, 0.3f),
                PartPose.offset(-1.15f, -0.75f, -3.2f));
        p9.addOrReplaceChild("w_ear_l", CubeListBuilder.create().texOffs(59, 35).addBox(-0.8f, -1.7f, -0.3f, 1.6f, 1.9f, 0.6f).texOffs(210, 35).addBox(-0.45f, -1.2f, -0.4f, 0.9f, 1.2f, 0.2f),
                PartPose.offsetAndRotation(1.4f, -1.6f, -1.2f, 0.0f, 0.0f, 0.35f));
        p9.addOrReplaceChild("w_eye_l", CubeListBuilder.create().texOffs(213, 35).addBox(-0.5f, -0.4f, -0.15f, 1.0f, 0.8f, 0.3f),
                PartPose.offset(1.15f, -0.75f, -3.2f));
        PartDefinition p15 = p0.addOrReplaceChild("w_leg0", CubeListBuilder.create().texOffs(165, 23).addBox(-0.8f, -1.2f, -0.95f, 1.6f, 3.2f, 1.9f),
                PartPose.offset(-1.35f, 18.6f, -3.6f));
        PartDefinition p16 = p15.addOrReplaceChild("w_low0", CubeListBuilder.create().texOffs(182, 30).addBox(-0.6f, -0.4f, -0.65f, 1.2f, 2.4f, 1.3f),
                PartPose.offset(0.0f, 2.0f, 0.0f));
        p16.addOrReplaceChild("w_foot0", CubeListBuilder.create().texOffs(101, 30).addBox(-0.8f, 0.1f, -1.5f, 1.6f, 0.9f, 2.4f).texOffs(185, 35).addBox(-0.5f, -0.3f, -0.5f, 1.0f, 0.7f, 1.0f),
                PartPose.offset(0.0f, 1.8f, 0.0f));
        PartDefinition p18 = p0.addOrReplaceChild("w_leg1", CubeListBuilder.create().texOffs(172, 23).addBox(-0.8f, -1.2f, -0.95f, 1.6f, 3.2f, 1.9f),
                PartPose.offset(1.35f, 18.6f, -3.6f));
        PartDefinition p19 = p18.addOrReplaceChild("w_low1", CubeListBuilder.create().texOffs(187, 30).addBox(-0.6f, -0.4f, -0.65f, 1.2f, 2.4f, 1.3f),
                PartPose.offset(0.0f, 2.0f, 0.0f));
        p19.addOrReplaceChild("w_foot1", CubeListBuilder.create().texOffs(109, 30).addBox(-0.8f, 0.1f, -1.5f, 1.6f, 0.9f, 2.4f).texOffs(189, 35).addBox(-0.5f, -0.3f, -0.5f, 1.0f, 0.7f, 1.0f),
                PartPose.offset(0.0f, 1.8f, 0.0f));
        PartDefinition p21 = p0.addOrReplaceChild("w_leg2", CubeListBuilder.create().texOffs(149, 23).addBox(-0.8f, -1.2f, -0.95f, 1.6f, 3.2f, 2.2f),
                PartPose.offset(-1.4f, 18.4f, 3.6f));
        PartDefinition p22 = p21.addOrReplaceChild("w_low2", CubeListBuilder.create().texOffs(192, 30).addBox(-0.6f, -0.4f, -0.65f, 1.2f, 2.4f, 1.3f),
                PartPose.offset(0.0f, 2.1f, 0.0f));
        p22.addOrReplaceChild("w_foot2", CubeListBuilder.create().texOffs(117, 30).addBox(-0.8f, 0.4f, -1.5f, 1.6f, 0.9f, 2.4f).texOffs(193, 35).addBox(-0.5f, -0.3f, -0.5f, 1.0f, 1.0f, 1.0f),
                PartPose.offset(0.0f, 1.9f, 0.0f));
        PartDefinition p24 = p0.addOrReplaceChild("w_leg3", CubeListBuilder.create().texOffs(157, 23).addBox(-0.8f, -1.2f, -0.95f, 1.6f, 3.2f, 2.2f),
                PartPose.offset(1.4f, 18.4f, 3.6f));
        PartDefinition p25 = p24.addOrReplaceChild("w_low3", CubeListBuilder.create().texOffs(197, 30).addBox(-0.6f, -0.4f, -0.65f, 1.2f, 2.4f, 1.3f),
                PartPose.offset(0.0f, 2.1f, 0.0f));
        p25.addOrReplaceChild("w_foot3", CubeListBuilder.create().texOffs(125, 30).addBox(-0.8f, 0.4f, -1.5f, 1.6f, 0.9f, 2.4f).texOffs(197, 35).addBox(-0.5f, -0.3f, -0.5f, 1.0f, 1.0f, 1.0f),
                PartPose.offset(0.0f, 1.9f, 0.0f));
        PartDefinition p27 = p1.addOrReplaceChild("w_tail0", CubeListBuilder.create().texOffs(20, 30).addBox(-0.95f, -0.95f, -0.2f, 1.9f, 1.9f, 2.3f).texOffs(179, 23).addBox(0.0f, -1.75f, 0.0f, 0.0f, 3.5f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -0.8f, 4.8f, 0.55f, 0.0f, 0.0f));
        PartDefinition p28 = p27.addOrReplaceChild("w_tail1", CubeListBuilder.create().texOffs(0, 30).addBox(-1.2f, -1.2f, -0.2f, 2.4f, 2.4f, 2.3f).texOffs(65, 23).addBox(0.0f, -2.0f, 0.0f, 0.0f, 4.0f, 2.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 1.9f, 0.16f, 0.0f, 0.0f));
        PartDefinition p29 = p28.addOrReplaceChild("w_tail2", CubeListBuilder.create().texOffs(127, 23).addBox(-1.4f, -1.4f, -0.2f, 2.8f, 2.8f, 2.3f).texOffs(70, 23).addBox(0.0f, -2.2f, 0.0f, 0.0f, 4.4f, 2.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 1.9f, 0.16f, 0.0f, 0.0f));
        PartDefinition p30 = p29.addOrReplaceChild("w_tail3", CubeListBuilder.create().texOffs(10, 30).addBox(-1.3f, -1.3f, -0.2f, 2.6f, 2.6f, 2.3f).texOffs(75, 23).addBox(0.0f, -2.1f, 0.0f, 0.0f, 4.2f, 2.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 1.9f, 0.16f, 0.0f, 0.0f));
        p30.addOrReplaceChild("w_tail4", CubeListBuilder.create().texOffs(29, 30).addBox(-0.9f, -0.9f, -0.2f, 1.8f, 1.8f, 2.3f).texOffs(184, 23).addBox(0.0f, -1.7f, 0.0f, 0.0f, 3.4f, 2.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 1.9f, 0.16f, 0.0f, 0.0f));
        PartDefinition p32 = root.addOrReplaceChild("wolf", CubeListBuilder.create(),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        PartDefinition p33 = p32.addOrReplaceChild("f_body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.4f, -3.6f, -6.8f, 6.8f, 7.6f, 6.2f).texOffs(132, 0).addBox(-2.7f, -3.2f, -1.0f, 5.4f, 6.0f, 5.0f).texOffs(153, 0).addBox(-3.0f, -3.4f, 3.2f, 6.0f, 6.2f, 4.0f).texOffs(88, 14).addBox(-2.4f, -4.6f, -6.4f, 4.8f, 1.4f, 6.0f),
                PartPose.offset(0.0f, 11.0f, 1.0f));
        p33.addOrReplaceChild("fspine0", CubeListBuilder.create().texOffs(133, 30).addBox(-1.7f, -3.475f, 0.0f, 3.4f, 3.475f, 0.0f).texOffs(189, 23).addBox(0.0f, -3.475f, -0.4f, 0.0f, 3.475f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -4.0f, -5.6f, -0.8f, 0.0f, 0.0f));
        p33.addOrReplaceChild("fspine1", CubeListBuilder.create().texOffs(140, 30).addBox(-1.7f, -3.825f, 0.0f, 3.4f, 3.825f, 0.0f).texOffs(80, 23).addBox(0.0f, -3.825f, -0.4f, 0.0f, 3.825f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -4.0f, -3.7f, -0.8f, 0.0f, 0.0f));
        p33.addOrReplaceChild("fspine2", CubeListBuilder.create().texOffs(147, 30).addBox(-1.7f, -3.825f, 0.0f, 3.4f, 3.825f, 0.0f).texOffs(85, 23).addBox(0.0f, -3.825f, -0.4f, 0.0f, 3.825f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -4.0f, -1.8f, -0.8f, 0.0f, 0.0f));
        p33.addOrReplaceChild("fspine3", CubeListBuilder.create().texOffs(154, 30).addBox(-1.7f, -3.475f, 0.0f, 3.4f, 3.475f, 0.0f).texOffs(194, 23).addBox(0.0f, -3.475f, -0.4f, 0.0f, 3.475f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -3.0f, 0.1f, -0.8f, 0.0f, 0.0f));
        p33.addOrReplaceChild("fspine4", CubeListBuilder.create().texOffs(161, 30).addBox(-1.7f, -3.125f, 0.0f, 3.4f, 3.125f, 0.0f).texOffs(199, 23).addBox(0.0f, -3.125f, -0.4f, 0.0f, 3.125f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -3.0f, 2.0f, -0.8f, 0.0f, 0.0f));
        p33.addOrReplaceChild("fspine5", CubeListBuilder.create().texOffs(223, 30).addBox(-1.7f, -2.775f, 0.0f, 3.4f, 2.775f, 0.0f).texOffs(66, 30).addBox(0.0f, -2.775f, -0.4f, 0.0f, 2.775f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -3.0f, 3.9f, -0.8f, 0.0f, 0.0f));
        p33.addOrReplaceChild("fspine6", CubeListBuilder.create().texOffs(230, 30).addBox(-1.7f, -2.425f, 0.0f, 3.4f, 2.425f, 0.0f).texOffs(71, 30).addBox(0.0f, -2.425f, -0.4f, 0.0f, 2.425f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -3.0f, 5.8f, -0.8f, 0.0f, 0.0f));
        p33.addOrReplaceChild("ruff", CubeListBuilder.create().texOffs(26, 0).addBox(-4.2f, -4.4f, -1.6f, 8.4f, 9.0f, 3.6f).texOffs(173, 0).addBox(-3.7f, -4.0f, -2.8f, 7.4f, 8.4f, 2.0f),
                PartPose.offsetAndRotation(0.0f, -0.6f, -6.0f, 0.1f, 0.0f, 0.0f));
        PartDefinition p42 = p33.addOrReplaceChild("f_neck", CubeListBuilder.create().texOffs(18, 14).addBox(-2.4f, -2.6f, -2.6f, 4.8f, 5.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, -1.4f, -7.0f, 0.15f, 0.0f, 0.0f));
        PartDefinition p43 = p42.addOrReplaceChild("f_head", CubeListBuilder.create().texOffs(110, 0).addBox(-3.0f, -3.2f, -4.6f, 6.0f, 5.8f, 5.0f).texOffs(110, 14).addBox(-1.6f, -0.8f, -8.8f, 3.2f, 2.5f, 4.8f).texOffs(90, 23).addBox(-1.0f, -1.4f, -8.4f, 2.0f, 0.9f, 4.4f).texOffs(64, 35).addBox(-0.8f, -1.1f, -9.3f, 1.6f, 1.2f, 0.9f).texOffs(220, 23).addBox(-1.4f, 1.5f, -8.4f, 2.8f, 0.4f, 4.6f).texOffs(76, 30).addBox(-3.05f, -2.2f, -4.7f, 6.1f, 1.5f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -0.8f, -2.2f, -0.1f, 0.0f, 0.0f));
        PartDefinition p44 = p43.addOrReplaceChild("f_jaw", CubeListBuilder.create().texOffs(149, 14).addBox(-1.3f, 0.0f, -4.2f, 2.6f, 1.2f, 5.0f).texOffs(235, 23).addBox(-0.9f, -0.2f, -3.8f, 1.8f, 0.4f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 1.6f, -4.2f, 0.05f, 0.0f, 0.0f));
        p43.addOrReplaceChild("f_ear_r", CubeListBuilder.create().texOffs(168, 30).addBox(-1.1f, -2.6f, -0.45f, 2.2f, 2.8f, 0.9f).texOffs(129, 35).addBox(-0.7f, -4.2f, -0.3f, 1.4f, 1.9f, 0.6f).texOffs(133, 35).addBox(-0.65f, -2.1f, -0.6f, 1.3f, 2.0f, 0.3f),
                PartPose.offsetAndRotation(-2.0f, -3.0f, -1.0f, -0.1f, 0.0f, -0.22f));
        p43.addOrReplaceChild("f_eye_r", CubeListBuilder.create().texOffs(151, 35).addBox(-0.85f, -0.5f, -0.25f, 1.7f, 1.0f, 0.5f),
                PartPose.offsetAndRotation(-1.8f, -1.2f, -4.6f, 0.0f, 0.25f, 0.25f));
        p43.addOrReplaceChild("fang_r", CubeListBuilder.create().texOffs(145, 35).addBox(-0.28f, 0.0f, -0.28f, 0.56f, 1.7f, 0.56f),
                PartPose.offset(-1.2f, 1.6f, -8.0f));
        p44.addOrReplaceChild("lfang_r", CubeListBuilder.create().texOffs(216, 35).addBox(-0.24f, -1.2f, -0.24f, 0.48f, 1.3f, 0.48f),
                PartPose.offset(-1.0f, 0.1f, -3.6f));
        p43.addOrReplaceChild("cheek_r", CubeListBuilder.create().texOffs(54, 30).addBox(-2.8f, -2.2f, 0.0f, 2.8f, 5.0f, 0.0f),
                PartPose.offsetAndRotation(-2.8f, -0.4f, -1.6f, 0.0f, 0.6f, -0.15f));
        p43.addOrReplaceChild("f_ear_l", CubeListBuilder.create().texOffs(175, 30).addBox(-1.1f, -2.6f, -0.45f, 2.2f, 2.8f, 0.9f).texOffs(137, 35).addBox(-0.7f, -4.2f, -0.3f, 1.4f, 1.9f, 0.6f).texOffs(141, 35).addBox(-0.65f, -2.1f, -0.6f, 1.3f, 2.0f, 0.3f),
                PartPose.offsetAndRotation(2.0f, -3.0f, -1.0f, -0.1f, 0.0f, 0.22f));
        p43.addOrReplaceChild("f_eye_l", CubeListBuilder.create().texOffs(156, 35).addBox(-0.85f, -0.5f, -0.25f, 1.7f, 1.0f, 0.5f),
                PartPose.offsetAndRotation(1.8f, -1.2f, -4.6f, 0.0f, -0.25f, -0.25f));
        p43.addOrReplaceChild("fang_l", CubeListBuilder.create().texOffs(148, 35).addBox(-0.28f, 0.0f, -0.28f, 0.56f, 1.7f, 0.56f),
                PartPose.offset(1.2f, 1.6f, -8.0f));
        p44.addOrReplaceChild("lfang_l", CubeListBuilder.create().texOffs(218, 35).addBox(-0.24f, -1.2f, -0.24f, 0.48f, 1.3f, 0.48f),
                PartPose.offset(1.0f, 0.1f, -3.6f));
        p43.addOrReplaceChild("cheek_l", CubeListBuilder.create().texOffs(60, 30).addBox(0.0f, -2.2f, 0.0f, 2.8f, 5.0f, 0.0f),
                PartPose.offsetAndRotation(2.8f, -0.4f, -1.6f, 0.0f, -0.6f, 0.15f));
        PartDefinition p55 = p32.addOrReplaceChild("f_leg0", CubeListBuilder.create().texOffs(86, 0).addBox(-1.4f, -3.0f, -1.6f, 2.8f, 8.2f, 3.2f).texOffs(192, 0).addBox(-1.7f, -3.6f, -2.1f, 3.4f, 5.0f, 4.2f),
                PartPose.offset(-2.3f, 11.8f, -4.0f));
        PartDefinition p56 = p55.addOrReplaceChild("f_low0", CubeListBuilder.create().texOffs(36, 14).addBox(-1.05f, -1.0f, -1.15f, 2.1f, 6.2f, 2.3f).texOffs(204, 23).addBox(0.0f, 0.5f, 1.05f, 0.0f, 4.4f, 1.6f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p57 = p56.addOrReplaceChild("f_foot0", CubeListBuilder.create().texOffs(180, 14).addBox(-1.6f, -0.1f, -2.604f, 3.2f, 2.0f, 4.2f).texOffs(237, 30).addBox(-1.712f, 0.2f, -3.204f, 1.44f, 1.7f, 1.2f).texOffs(243, 30).addBox(-0.72f, 0.2f, -3.204f, 1.44f, 1.7f, 1.2f).texOffs(249, 30).addBox(0.272f, 0.2f, -3.204f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        p57.addOrReplaceChild("c_0_0", CubeListBuilder.create().texOffs(69, 35).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-0.992f, 1.0f, -3.104f, 0.35f, 0.0f, 0.0f));
        p57.addOrReplaceChild("c_0_1", CubeListBuilder.create().texOffs(74, 35).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.0f, -3.104f, 0.35f, 0.0f, 0.0f));
        p57.addOrReplaceChild("c_0_2", CubeListBuilder.create().texOffs(79, 35).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.992f, 1.0f, -3.104f, 0.35f, 0.0f, 0.0f));
        PartDefinition p61 = p32.addOrReplaceChild("f_leg1", CubeListBuilder.create().texOffs(98, 0).addBox(-1.4f, -3.0f, -1.6f, 2.8f, 8.2f, 3.2f).texOffs(208, 0).addBox(-1.7f, -3.6f, -2.1f, 3.4f, 5.0f, 4.2f),
                PartPose.offset(2.3f, 11.8f, -4.0f));
        PartDefinition p62 = p61.addOrReplaceChild("f_low1", CubeListBuilder.create().texOffs(45, 14).addBox(-1.05f, -1.0f, -1.15f, 2.1f, 6.2f, 2.3f).texOffs(208, 23).addBox(0.0f, 0.5f, 1.05f, 0.0f, 4.4f, 1.6f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p63 = p62.addOrReplaceChild("f_foot1", CubeListBuilder.create().texOffs(195, 14).addBox(-1.6f, -0.1f, -2.604f, 3.2f, 2.0f, 4.2f).texOffs(0, 35).addBox(-1.712f, 0.2f, -3.204f, 1.44f, 1.7f, 1.2f).texOffs(6, 35).addBox(-0.72f, 0.2f, -3.204f, 1.44f, 1.7f, 1.2f).texOffs(12, 35).addBox(0.272f, 0.2f, -3.204f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        p63.addOrReplaceChild("c_1_0", CubeListBuilder.create().texOffs(84, 35).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-0.992f, 1.0f, -3.104f, 0.35f, 0.0f, 0.0f));
        p63.addOrReplaceChild("c_1_1", CubeListBuilder.create().texOffs(89, 35).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.0f, -3.104f, 0.35f, 0.0f, 0.0f));
        p63.addOrReplaceChild("c_1_2", CubeListBuilder.create().texOffs(94, 35).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.992f, 1.0f, -3.104f, 0.35f, 0.0f, 0.0f));
        PartDefinition p67 = p32.addOrReplaceChild("f_leg2", CubeListBuilder.create().texOffs(50, 0).addBox(-1.7f, -3.4f, -2.6f, 3.4f, 6.8f, 5.2f).texOffs(41, 23).addBox(-1.3f, 2.8f, -1.6f, 2.6f, 3.4f, 3.2f),
                PartPose.offset(-2.3f, 11.0f, 6.0f));
        PartDefinition p68 = p67.addOrReplaceChild("f_low2", CubeListBuilder.create().texOffs(54, 14).addBox(-1.05f, -1.0f, -1.15f, 2.1f, 6.2f, 2.3f).texOffs(212, 23).addBox(0.0f, 0.5f, 1.05f, 0.0f, 4.4f, 1.6f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        PartDefinition p69 = p68.addOrReplaceChild("f_foot2", CubeListBuilder.create().texOffs(38, 30).addBox(-0.95f, -1.0f, -0.95f, 1.9f, 2.9f, 1.7f).texOffs(210, 14).addBox(-1.6f, 1.5f, -2.604f, 3.2f, 2.0f, 4.2f).texOffs(18, 35).addBox(-1.712f, 1.8f, -3.204f, 1.44f, 1.7f, 1.2f).texOffs(24, 35).addBox(-0.72f, 1.8f, -3.204f, 1.44f, 1.7f, 1.2f).texOffs(30, 35).addBox(0.272f, 1.8f, -3.204f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        p69.addOrReplaceChild("c_2_0", CubeListBuilder.create().texOffs(99, 35).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-0.992f, 2.6f, -3.104f, 0.35f, 0.0f, 0.0f));
        p69.addOrReplaceChild("c_2_1", CubeListBuilder.create().texOffs(104, 35).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 2.6f, -3.104f, 0.35f, 0.0f, 0.0f));
        p69.addOrReplaceChild("c_2_2", CubeListBuilder.create().texOffs(109, 35).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.992f, 2.6f, -3.104f, 0.35f, 0.0f, 0.0f));
        PartDefinition p73 = p32.addOrReplaceChild("f_leg3", CubeListBuilder.create().texOffs(68, 0).addBox(-1.7f, -3.4f, -2.6f, 3.4f, 6.8f, 5.2f).texOffs(53, 23).addBox(-1.3f, 2.8f, -1.6f, 2.6f, 3.4f, 3.2f),
                PartPose.offset(2.3f, 11.0f, 6.0f));
        PartDefinition p74 = p73.addOrReplaceChild("f_low3", CubeListBuilder.create().texOffs(63, 14).addBox(-1.05f, -1.0f, -1.15f, 2.1f, 6.2f, 2.3f).texOffs(216, 23).addBox(0.0f, 0.5f, 1.05f, 0.0f, 4.4f, 1.6f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        PartDefinition p75 = p74.addOrReplaceChild("f_foot3", CubeListBuilder.create().texOffs(46, 30).addBox(-0.95f, -1.0f, -0.95f, 1.9f, 2.9f, 1.7f).texOffs(225, 14).addBox(-1.6f, 1.5f, -2.604f, 3.2f, 2.0f, 4.2f).texOffs(36, 35).addBox(-1.712f, 1.8f, -3.204f, 1.44f, 1.7f, 1.2f).texOffs(42, 35).addBox(-0.72f, 1.8f, -3.204f, 1.44f, 1.7f, 1.2f).texOffs(48, 35).addBox(0.272f, 1.8f, -3.204f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        p75.addOrReplaceChild("c_3_0", CubeListBuilder.create().texOffs(114, 35).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-0.992f, 2.6f, -3.104f, 0.35f, 0.0f, 0.0f));
        p75.addOrReplaceChild("c_3_1", CubeListBuilder.create().texOffs(119, 35).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 2.6f, -3.104f, 0.35f, 0.0f, 0.0f));
        p75.addOrReplaceChild("c_3_2", CubeListBuilder.create().texOffs(124, 35).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.992f, 2.6f, -3.104f, 0.35f, 0.0f, 0.0f));
        PartDefinition p79 = p33.addOrReplaceChild("f_tail0", CubeListBuilder.create().texOffs(138, 23).addBox(-1.0f, -1.0f, -0.2f, 2.0f, 2.0f, 3.3f).texOffs(141, 14).addBox(0.0f, -2.1f, 0.0f, 0.0f, 4.2f, 3.6f),
                PartPose.offsetAndRotation(0.0f, -2.0f, 6.6f, 0.35f, 0.0f, 0.0f));
        PartDefinition p80 = p79.addOrReplaceChild("f_tail1", CubeListBuilder.create().texOffs(28, 23).addBox(-1.4f, -1.4f, -0.2f, 2.8f, 2.8f, 3.3f).texOffs(72, 14).addBox(0.0f, -2.5f, 0.0f, 0.0f, 5.0f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.8f, 0.14f, 0.0f, 0.0f));
        PartDefinition p81 = p80.addOrReplaceChild("f_tail2", CubeListBuilder.create().texOffs(0, 23).addBox(-1.7f, -1.7f, -0.2f, 3.4f, 3.4f, 3.3f).texOffs(224, 0).addBox(0.0f, -2.8f, 0.0f, 0.0f, 5.6f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.8f, 0.14f, 0.0f, 0.0f));
        PartDefinition p82 = p81.addOrReplaceChild("f_tail3", CubeListBuilder.create().texOffs(14, 23).addBox(-1.7f, -1.7f, -0.2f, 3.4f, 3.4f, 3.3f).texOffs(232, 0).addBox(0.0f, -2.8f, 0.0f, 0.0f, 5.6f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.8f, 0.14f, 0.0f, 0.0f));
        p82.addOrReplaceChild("f_tail4", CubeListBuilder.create().texOffs(115, 23).addBox(-1.2f, -1.2f, -0.2f, 2.4f, 2.4f, 3.3f).texOffs(80, 14).addBox(0.0f, -2.3f, 0.0f, 0.0f, 4.6f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.8f, 0.14f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
