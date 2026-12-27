package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** jackalope (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class JackalopeGeo {
    private JackalopeGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;tail=body/tail;chest=body/chest;neck=body/chest/neck;head=body/chest/neck/head;jaw=body/chest/neck/head/jaw;eye_r=body/chest/neck/head/eye_r;cheek_r=body/chest/neck/head/cheek_r;whisk_r=body/chest/neck/head/whisk_r;ear_r=body/chest/neck/head/ear_r;eartip_r=body/chest/neck/head/ear_r/eartip_r;arm_r=body/chest/arm_r;paw_r=body/chest/arm_r/paw_r;thigh_r=body/thigh_r;shank_r=body/thigh_r/shank_r;foot_r=body/thigh_r/shank_r/foot_r;eye_l=body/chest/neck/head/eye_l;cheek_l=body/chest/neck/head/cheek_l;whisk_l=body/chest/neck/head/whisk_l;ear_l=body/chest/neck/head/ear_l;eartip_l=body/chest/neck/head/ear_l/eartip_l;arm_l=body/chest/arm_l;paw_l=body/chest/arm_l/paw_l;thigh_l=body/thigh_l;shank_l=body/thigh_l/shank_l;foot_l=body/thigh_l/shank_l/foot_l";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.6f, -4.2f, -3.4f, 7.2f, 7.4f, 7.4f).texOffs(163, 0).addBox(-3.0f, -3.6f, 3.2f, 6.0f, 6.0f, 1.8f),
                PartPose.offset(0.0f, 16.4f, 3.0f));
        p0.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 15).addBox(-1.4f, -2.4f, -0.4f, 2.8f, 3.2f, 2.6f).texOffs(129, 15).addBox(-1.2f, -2.8f, -0.8f, 2.4f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -1.4f, 4.6f, -0.5f, 0.0f, 0.0f));
        PartDefinition p2 = p0.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(30, 0).addBox(-3.0f, -3.6f, -5.2f, 6.0f, 6.8f, 6.0f).texOffs(227, 0).addBox(-2.4f, -1.4f, -5.8f, 4.8f, 4.4f, 1.4f),
                PartPose.offset(0.0f, -0.4f, -3.0f));
        PartDefinition p3 = p2.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(110, 0).addBox(-2.1f, -3.2f, -2.2f, 4.2f, 5.0f, 4.2f).texOffs(47, 15).addBox(-1.7f, -2.0f, -2.6f, 3.4f, 4.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -2.0f, -3.8f, -0.5f, 0.0f, 0.0f));
        PartDefinition p4 = p3.addOrReplaceChild("head", CubeListBuilder.create().texOffs(88, 0).addBox(-2.6f, -3.6f, -4.0f, 5.2f, 5.0f, 5.4f).texOffs(240, 0).addBox(-1.7f, -1.7f, -6.2f, 3.4f, 2.9f, 2.6f).texOffs(172, 15).addBox(-1.35f, -0.6f, -6.6f, 2.7f, 1.7f, 0.9f).texOffs(218, 15).addBox(-0.6f, -1.5f, -6.55f, 1.2f, 0.8f, 0.6f).texOffs(222, 15).addBox(-0.55f, 0.9f, -6.4f, 1.1f, 0.9f, 0.5f),
                PartPose.offsetAndRotation(0.0f, -2.8f, -0.6f, 0.5f, 0.0f, 0.0f));
        p4.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(100, 15).addBox(-1.2f, 0.0f, -2.6f, 2.4f, 0.9f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 1.0f, -3.0f, 0.02f, 0.0f, 0.0f));
        p4.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(70, 15).addBox(-0.35f, -1.05f, -1.15f, 0.7f, 2.1f, 2.3f).texOffs(136, 15).addBox(-0.5f, -0.75f, -0.85f, 1.0f, 1.5f, 1.7f).texOffs(250, 15).addBox(-0.55f, -0.55f, -0.6f, 1.1f, 0.5f, 0.5f),
                PartPose.offset(-2.55f, -1.4f, -2.0f));
        p4.addOrReplaceChild("cheek_r", CubeListBuilder.create().texOffs(11, 15).addBox(-0.7f, -1.1f, -1.4f, 1.4f, 2.2f, 3.0f),
                PartPose.offsetAndRotation(-2.2f, 0.2f, -2.2f, 0.0f, 0.3f, 0.0f));
        p4.addOrReplaceChild("whisk_r", CubeListBuilder.create().texOffs(202, 15).addBox(-4.0f, -0.9f, 0.0f, 4.0f, 2.0f, 0.0f),
                PartPose.offsetAndRotation(-1.6f, -0.2f, -5.4f, 0.0f, 0.4f, 0.0f));
        PartDefinition p9 = p4.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(213, 0).addBox(-1.1f, -5.2f, -0.45f, 2.2f, 5.6f, 0.9f),
                PartPose.offsetAndRotation(-1.5f, -3.2f, 0.3f, -0.35f, 0.25f, -0.3f));
        p9.addOrReplaceChild("eartip_r", CubeListBuilder.create().texOffs(76, 15).addBox(-0.95f, -3.8f, -0.4f, 1.9f, 4.2f, 0.8f).texOffs(192, 15).addBox(-0.7f, -4.8f, -0.35f, 1.4f, 1.4f, 0.7f),
                PartPose.offsetAndRotation(0.0f, -5.0f, 0.0f, -0.2f, 0.0f, 0.0f));
        PartDefinition p11 = p4.addOrReplaceChild("hornA_r", CubeListBuilder.create().texOffs(180, 15).addBox(-0.75f, -0.7f, -0.75f, 1.5f, 1.2f, 1.5f).texOffs(29, 15).addBox(-0.55f, -4.4f, -0.55f, 1.1f, 4.8f, 1.1f),
                PartPose.offsetAndRotation(-1.3f, -3.4f, -2.1f, -0.2f, 0.0f, -0.55f));
        PartDefinition p12 = p11.addOrReplaceChild("hornB_r", CubeListBuilder.create().texOffs(39, 15).addBox(-0.48f, -4.0f, -0.48f, 0.96f, 4.3f, 0.96f),
                PartPose.offsetAndRotation(0.0f, -4.2f, 0.0f, -0.35f, 0.0f, 0.2f));
        PartDefinition p13 = p12.addOrReplaceChild("hornC_r", CubeListBuilder.create().texOffs(94, 15).addBox(-0.36f, -3.6f, -0.36f, 0.72f, 3.9f, 0.72f),
                PartPose.offsetAndRotation(0.0f, -3.8f, 0.0f, -0.2f, 0.0f, 0.5f));
        p11.addOrReplaceChild("tine0_r", CubeListBuilder.create().texOffs(148, 15).addBox(-0.32f, -2.8f, -0.32f, 0.64f, 3.0f, 0.64f),
                PartPose.offsetAndRotation(0.0f, -1.4f, 0.0f, 0.95f, 0.0f, -0.1f));
        p12.addOrReplaceChild("tine1_r", CubeListBuilder.create().texOffs(151, 15).addBox(-0.32f, -3.0f, -0.32f, 0.64f, 3.2f, 0.64f),
                PartPose.offsetAndRotation(0.0f, -0.4f, 0.0f, 0.8f, 0.0f, -0.35f));
        p12.addOrReplaceChild("tine2_r", CubeListBuilder.create().texOffs(154, 15).addBox(-0.32f, -2.8f, -0.32f, 0.64f, 3.0f, 0.64f),
                PartPose.offsetAndRotation(0.0f, -2.8f, 0.0f, 0.2f, 0.0f, -0.85f));
        p13.addOrReplaceChild("tine3_r", CubeListBuilder.create().texOffs(157, 15).addBox(-0.32f, -2.2f, -0.32f, 0.64f, 2.4f, 0.64f),
                PartPose.offsetAndRotation(0.0f, -1.4f, 0.0f, 0.7f, 0.0f, 0.3f));
        PartDefinition p18 = p2.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(179, 0).addBox(-1.0f, -2.0f, -1.2f, 2.0f, 4.4f, 2.4f),
                PartPose.offset(-1.9f, 1.6f, -2.8f));
        p18.addOrReplaceChild("paw_r", CubeListBuilder.create().texOffs(56, 15).addBox(-0.75f, -0.2f, -0.8f, 1.5f, 3.2f, 1.6f).texOffs(111, 15).addBox(-0.9f, 2.2f, -1.6f, 1.8f, 1.4f, 2.5f),
                PartPose.offset(0.0f, 2.2f, 0.0f));
        PartDefinition p20 = p0.addOrReplaceChild("thigh_r", CubeListBuilder.create().texOffs(54, 0).addBox(-1.3f, -3.0f, -2.8f, 2.6f, 6.2f, 5.6f),
                PartPose.offset(-3.1f, 0.4f, 0.6f));
        PartDefinition p21 = p20.addOrReplaceChild("shank_r", CubeListBuilder.create().texOffs(197, 0).addBox(-0.9f, -0.6f, -0.9f, 1.8f, 4.6f, 1.8f),
                PartPose.offset(0.0f, 2.4f, 1.6f));
        p21.addOrReplaceChild("foot_r", CubeListBuilder.create().texOffs(127, 0).addBox(-1.1f, -0.7f, -5.6f, 2.2f, 1.7f, 6.6f).texOffs(226, 15).addBox(-1.1f, -0.1f, -6.1f, 0.7f, 1.0f, 1.0f).texOffs(230, 15).addBox(-0.35f, -0.1f, -6.1f, 0.7f, 1.0f, 1.0f).texOffs(234, 15).addBox(0.4f, -0.1f, -6.1f, 0.7f, 1.0f, 1.0f),
                PartPose.offset(0.0f, 3.6f, 0.0f));
        p4.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(82, 15).addBox(-0.35f, -1.05f, -1.15f, 0.7f, 2.1f, 2.3f).texOffs(142, 15).addBox(-0.5f, -0.75f, -0.85f, 1.0f, 1.5f, 1.7f).texOffs(0, 21).addBox(-0.55f, -0.55f, -0.6f, 1.1f, 0.5f, 0.5f),
                PartPose.offset(2.55f, -1.4f, -2.0f));
        p4.addOrReplaceChild("cheek_l", CubeListBuilder.create().texOffs(20, 15).addBox(-0.7f, -1.1f, -1.4f, 1.4f, 2.2f, 3.0f),
                PartPose.offsetAndRotation(2.2f, 0.2f, -2.2f, 0.0f, -0.3f, 0.0f));
        p4.addOrReplaceChild("whisk_l", CubeListBuilder.create().texOffs(210, 15).addBox(0.0f, -0.9f, 0.0f, 4.0f, 2.0f, 0.0f),
                PartPose.offsetAndRotation(1.6f, -0.2f, -5.4f, 0.0f, -0.4f, 0.0f));
        PartDefinition p26 = p4.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(220, 0).addBox(-1.1f, -5.2f, -0.45f, 2.2f, 5.6f, 0.9f),
                PartPose.offsetAndRotation(1.5f, -3.2f, 0.3f, -0.35f, -0.25f, 0.3f));
        p26.addOrReplaceChild("eartip_l", CubeListBuilder.create().texOffs(88, 15).addBox(-0.95f, -3.8f, -0.4f, 1.9f, 4.2f, 0.8f).texOffs(197, 15).addBox(-0.7f, -4.8f, -0.35f, 1.4f, 1.4f, 0.7f),
                PartPose.offsetAndRotation(0.0f, -5.0f, 0.0f, -0.2f, 0.0f, 0.0f));
        PartDefinition p28 = p4.addOrReplaceChild("hornA_l", CubeListBuilder.create().texOffs(186, 15).addBox(-0.75f, -0.7f, -0.75f, 1.5f, 1.2f, 1.5f).texOffs(34, 15).addBox(-0.55f, -4.4f, -0.55f, 1.1f, 4.8f, 1.1f),
                PartPose.offsetAndRotation(1.3f, -3.4f, -2.1f, -0.2f, 0.0f, 0.55f));
        PartDefinition p29 = p28.addOrReplaceChild("hornB_l", CubeListBuilder.create().texOffs(43, 15).addBox(-0.48f, -4.0f, -0.48f, 0.96f, 4.3f, 0.96f),
                PartPose.offsetAndRotation(0.0f, -4.2f, 0.0f, -0.35f, 0.0f, -0.2f));
        PartDefinition p30 = p29.addOrReplaceChild("hornC_l", CubeListBuilder.create().texOffs(97, 15).addBox(-0.36f, -3.6f, -0.36f, 0.72f, 3.9f, 0.72f),
                PartPose.offsetAndRotation(0.0f, -3.8f, 0.0f, -0.2f, 0.0f, -0.5f));
        p28.addOrReplaceChild("tine0_l", CubeListBuilder.create().texOffs(160, 15).addBox(-0.32f, -2.8f, -0.32f, 0.64f, 3.0f, 0.64f),
                PartPose.offsetAndRotation(0.0f, -1.4f, 0.0f, 0.95f, 0.0f, 0.1f));
        p29.addOrReplaceChild("tine1_l", CubeListBuilder.create().texOffs(163, 15).addBox(-0.32f, -3.0f, -0.32f, 0.64f, 3.2f, 0.64f),
                PartPose.offsetAndRotation(0.0f, -0.4f, 0.0f, 0.8f, 0.0f, 0.35f));
        p29.addOrReplaceChild("tine2_l", CubeListBuilder.create().texOffs(166, 15).addBox(-0.32f, -2.8f, -0.32f, 0.64f, 3.0f, 0.64f),
                PartPose.offsetAndRotation(0.0f, -2.8f, 0.0f, 0.2f, 0.0f, 0.85f));
        p30.addOrReplaceChild("tine3_l", CubeListBuilder.create().texOffs(169, 15).addBox(-0.32f, -2.2f, -0.32f, 0.64f, 2.4f, 0.64f),
                PartPose.offsetAndRotation(0.0f, -1.4f, 0.0f, 0.7f, 0.0f, -0.3f));
        PartDefinition p35 = p2.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(188, 0).addBox(-1.0f, -2.0f, -1.2f, 2.0f, 4.4f, 2.4f),
                PartPose.offset(1.9f, 1.6f, -2.8f));
        p35.addOrReplaceChild("paw_l", CubeListBuilder.create().texOffs(63, 15).addBox(-0.75f, -0.2f, -0.8f, 1.5f, 3.2f, 1.6f).texOffs(120, 15).addBox(-0.9f, 2.2f, -1.6f, 1.8f, 1.4f, 2.5f),
                PartPose.offset(0.0f, 2.2f, 0.0f));
        PartDefinition p37 = p0.addOrReplaceChild("thigh_l", CubeListBuilder.create().texOffs(71, 0).addBox(-1.3f, -3.0f, -2.8f, 2.6f, 6.2f, 5.6f),
                PartPose.offset(3.1f, 0.4f, 0.6f));
        PartDefinition p38 = p37.addOrReplaceChild("shank_l", CubeListBuilder.create().texOffs(205, 0).addBox(-0.9f, -0.6f, -0.9f, 1.8f, 4.6f, 1.8f),
                PartPose.offset(0.0f, 2.4f, 1.6f));
        p38.addOrReplaceChild("foot_l", CubeListBuilder.create().texOffs(145, 0).addBox(-1.1f, -0.7f, -5.6f, 2.2f, 1.7f, 6.6f).texOffs(238, 15).addBox(-1.1f, -0.1f, -6.1f, 0.7f, 1.0f, 1.0f).texOffs(242, 15).addBox(-0.35f, -0.1f, -6.1f, 0.7f, 1.0f, 1.0f).texOffs(246, 15).addBox(0.4f, -0.1f, -6.1f, 0.7f, 1.0f, 1.0f),
                PartPose.offset(0.0f, 3.6f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
