package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** odin (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class OdinGeo {
    private OdinGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;head=hips/waist/chest/head;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;right_foot=hips/right_leg/right_shin/right_foot;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;left_hand=hips/waist/chest/left_arm/left_fore/left_hand;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;left_foot=hips/left_leg/left_shin/left_foot;chestp=hips/waist/chest/chestp;belt=hips/waist/belt;kilt=hips/kilt;kiltb=hips/kilt/kiltb;furcol=hips/waist/chest/furcol;helm=hips/waist/chest/head/helm;pauld_r=hips/waist/chest/right_arm/pauld_r;raven_r=hips/waist/chest/right_arm/pauld_r/raven_r;rwing0_r=hips/waist/chest/right_arm/pauld_r/raven_r/rwing0_r;rwing1_r=hips/waist/chest/right_arm/pauld_r/raven_r/rwing1_r;pauld_l=hips/waist/chest/left_arm/pauld_l;raven_l=hips/waist/chest/left_arm/pauld_l/raven_l;rwing0_l=hips/waist/chest/left_arm/pauld_l/raven_l/rwing0_l;rwing1_l=hips/waist/chest/left_arm/pauld_l/raven_l/rwing1_l;hairb=hips/waist/chest/head/hairb;beard0=hips/waist/chest/head/beard0;mous=hips/waist/chest/head/mous;cape0=hips/waist/chest/cape0;cape1=hips/waist/chest/cape0/cape1;cape2=hips/waist/chest/cape0/cape1/cape2;cape3=hips/waist/chest/cape0/cape1/cape2/cape3;spear=hips/waist/chest/right_arm/right_fore/right_hand/spear";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(73, 42).addBox(-4.2f, -1.4f, -2.4f, 8.4f, 3.0f, 4.8f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(121, 31).addBox(-4.0f, -4.4f, -2.3f, 8.0f, 4.8f, 4.6f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(67, 0).addBox(-4.8f, -7.2f, -2.7f, 9.6f, 7.8f, 5.4f),
                PartPose.offset(0.0f, -4.0f, 0.0f));
        PartDefinition p3 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(236, 51).addBox(-1.7f, -0.8f, -1.6f, 3.4f, 1.6f, 3.2f).texOffs(4, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f),
                PartPose.offset(0.0f, -7.0f, 0.0f));
        PartDefinition p4 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(153, 0).addBox(-2.0f, -1.6f, -2.0f, 4.0f, 7.4f, 4.0f),
                PartPose.offset(-6.6f, -5.6f, 0.0f));
        PartDefinition p5 = p4.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(0, 42).addBox(-1.8f, -0.3f, -1.8f, 3.6f, 5.4f, 3.6f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p6 = p5.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(140, 51).addBox(-1.5f, 0.0f, -1.6f, 3.0f, 2.6f, 3.2f).texOffs(124, 58).addBox(1.4f, 0.3f, -1.2f, 1.0f, 1.6f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p7 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(72, 31).addBox(-2.1f, -0.6f, -2.1f, 4.2f, 6.2f, 4.2f),
                PartPose.offset(-2.15f, 1.0f, 0.0f));
        PartDefinition p8 = p7.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(164, 31).addBox(-1.9f, -0.3f, -1.9f, 3.8f, 5.4f, 3.8f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p8.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(126, 42).addBox(-2.2f, -0.6f, -3.5f, 4.4f, 1.8f, 6.0f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p10 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(169, 0).addBox(-2.0f, -1.6f, -2.0f, 4.0f, 7.4f, 4.0f),
                PartPose.offset(6.6f, -5.6f, 0.0f));
        PartDefinition p11 = p10.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(15, 42).addBox(-1.8f, -0.3f, -1.8f, 3.6f, 5.4f, 3.6f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p11.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(153, 51).addBox(-1.5f, 0.0f, -1.6f, 3.0f, 2.6f, 3.2f).texOffs(129, 58).addBox(-2.4f, 0.3f, -1.2f, 1.0f, 1.6f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p13 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(89, 31).addBox(-2.1f, -0.6f, -2.1f, 4.2f, 6.2f, 4.2f),
                PartPose.offset(2.15f, 1.0f, 0.0f));
        PartDefinition p14 = p13.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(180, 31).addBox(-1.9f, -0.3f, -1.9f, 3.8f, 5.4f, 3.8f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p14.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(147, 42).addBox(-2.2f, -0.6f, -3.5f, 4.4f, 1.8f, 6.0f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p2.addOrReplaceChild("chestp", CubeListBuilder.create().texOffs(216, 42).addBox(-4.2f, -3.4f, -0.4f, 8.4f, 6.0f, 1.0f).texOffs(68, 58).addBox(-1.4f, -1.8f, -1.0f, 2.8f, 2.8f, 0.9f),
                PartPose.offset(0.0f, -3.2f, -2.7f));
        p1.addOrReplaceChild("belt", CubeListBuilder.create().texOffs(43, 42).addBox(-4.7f, -0.9f, -2.8f, 9.4f, 2.0f, 5.6f).texOffs(41, 58).addBox(-1.5f, -1.3f, -3.4f, 3.0f, 2.8f, 1.1f),
                PartPose.offset(0.0f, -0.4f, 0.0f));
        PartDefinition p18 = p0.addOrReplaceChild("kilt", CubeListBuilder.create().texOffs(36, 0).addBox(-4.7f, 0.0f, -2.9f, 9.4f, 9.2f, 5.8f).texOffs(196, 31).addBox(-1.8f, 0.2f, -3.3f, 3.6f, 9.4f, 0.5f),
                PartPose.offset(0.0f, 0.2f, 0.0f));
        p18.addOrReplaceChild("kiltb", CubeListBuilder.create().texOffs(38, 31).addBox(-5.2f, 0.0f, -3.3f, 10.4f, 4.0f, 6.6f),
                PartPose.offset(0.0f, 6.4f, 0.0f));
        p2.addOrReplaceChild("furcol", CubeListBuilder.create().texOffs(185, 0).addBox(-6.4f, -1.6f, -3.3f, 12.8f, 3.6f, 7.0f),
                PartPose.offset(0.0f, -6.6f, 0.4f));
        PartDefinition p21 = p3.addOrReplaceChild("helm", CubeListBuilder.create().texOffs(97, 0).addBox(-4.4f, -3.2f, -4.4f, 8.8f, 3.6f, 8.8f).texOffs(100, 42).addBox(-3.2f, -4.4f, -3.2f, 6.4f, 1.6f, 6.4f).texOffs(168, 42).addBox(-0.9f, -5.0f, -4.9f, 1.8f, 6.4f, 0.8f).texOffs(0, 31).addBox(-4.7f, 0.0f, -4.7f, 9.4f, 1.1f, 9.4f),
                PartPose.offset(0.0f, -5.2f, 0.0f));
        PartDefinition p22 = p21.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(166, 51).addBox(-1.3f, -3.0f, -1.3f, 2.6f, 3.4f, 2.6f),
                PartPose.offsetAndRotation(-4.2f, -1.6f, -1.0f, 0.0f, 0.0f, -1.25f));
        PartDefinition p23 = p22.addOrReplaceChild("horn1_r", CubeListBuilder.create().texOffs(13, 51).addBox(-1.05f, -3.8f, -1.05f, 2.1f, 4.0f, 2.1f),
                PartPose.offsetAndRotation(0.0f, -2.7f, 0.0f, -0.2f, 0.0f, 0.6f));
        PartDefinition p24 = p23.addOrReplaceChild("horn2_r", CubeListBuilder.create().texOffs(224, 51).addBox(-0.75f, -3.8f, -0.75f, 1.5f, 4.0f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -3.5f, 0.0f, -0.25f, 0.0f, 0.55f));
        p24.addOrReplaceChild("horn3_r", CubeListBuilder.create().texOffs(33, 58).addBox(-0.45f, -3.0f, -0.45f, 0.9f, 3.2f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -3.5f, 0.0f, -0.25f, 0.0f, 0.4f));
        PartDefinition p26 = p4.addOrReplaceChild("pauld_r", CubeListBuilder.create().texOffs(205, 31).addBox(-2.9f, -1.5f, -2.9f, 5.8f, 3.0f, 5.8f).texOffs(174, 42).addBox(-2.5f, 1.3f, -2.6f, 5.0f, 1.8f, 5.2f),
                PartPose.offsetAndRotation(-0.4f, -1.2f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p27 = p26.addOrReplaceChild("raven_r", CubeListBuilder.create().texOffs(235, 42).addBox(-1.2f, -3.2f, -1.6f, 2.4f, 2.6f, 4.0f).texOffs(0, 58).addBox(-1.0f, -4.8f, -2.4f, 2.0f, 2.0f, 2.2f).texOffs(106, 58).addBox(-0.4f, -4.2f, -4.0f, 0.8f, 0.8f, 1.8f).texOffs(50, 58).addBox(-0.9f, -2.6f, 2.0f, 1.8f, 0.7f, 2.6f).texOffs(142, 58).addBox(-1.05f, -4.3f, -2.0f, 2.1f, 0.5f, 0.5f).texOffs(134, 58).addBox(-0.7f, -0.7f, -0.4f, 0.5f, 0.8f, 0.5f).texOffs(136, 58).addBox(0.2f, -0.7f, -0.4f, 0.5f, 0.8f, 0.5f),
                PartPose.offsetAndRotation(-0.6f, -1.6f, 0.0f, 0.0f, 0.3f, 0.0f));
        p27.addOrReplaceChild("rwing0_r", CubeListBuilder.create().texOffs(188, 51).addBox(-0.25f, 0.0f, -0.8f, 0.5f, 2.4f, 3.6f),
                PartPose.offsetAndRotation(-1.1f, -2.6f, -0.2f, 0.0f, 0.0f, 0.15f));
        p27.addOrReplaceChild("rwing1_r", CubeListBuilder.create().texOffs(197, 51).addBox(-0.25f, 0.0f, -0.8f, 0.5f, 2.4f, 3.6f),
                PartPose.offsetAndRotation(1.1f, -2.6f, -0.2f, 0.0f, 0.0f, -0.15f));
        PartDefinition p30 = p21.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(177, 51).addBox(-1.3f, -3.0f, -1.3f, 2.6f, 3.4f, 2.6f),
                PartPose.offsetAndRotation(4.2f, -1.6f, -1.0f, 0.0f, 0.0f, 1.25f));
        PartDefinition p31 = p30.addOrReplaceChild("horn1_l", CubeListBuilder.create().texOffs(22, 51).addBox(-1.05f, -3.8f, -1.05f, 2.1f, 4.0f, 2.1f),
                PartPose.offsetAndRotation(0.0f, -2.7f, 0.0f, -0.2f, 0.0f, -0.6f));
        PartDefinition p32 = p31.addOrReplaceChild("horn2_l", CubeListBuilder.create().texOffs(230, 51).addBox(-0.75f, -3.8f, -0.75f, 1.5f, 4.0f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -3.5f, 0.0f, -0.25f, 0.0f, -0.55f));
        p32.addOrReplaceChild("horn3_l", CubeListBuilder.create().texOffs(37, 58).addBox(-0.45f, -3.0f, -0.45f, 0.9f, 3.2f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -3.5f, 0.0f, -0.25f, 0.0f, -0.4f));
        PartDefinition p34 = p10.addOrReplaceChild("pauld_l", CubeListBuilder.create().texOffs(229, 31).addBox(-2.9f, -1.5f, -2.9f, 5.8f, 3.0f, 5.8f).texOffs(195, 42).addBox(-2.5f, 1.3f, -2.6f, 5.0f, 1.8f, 5.2f),
                PartPose.offsetAndRotation(0.4f, -1.2f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p35 = p34.addOrReplaceChild("raven_l", CubeListBuilder.create().texOffs(0, 51).addBox(-1.2f, -3.2f, -1.6f, 2.4f, 2.6f, 4.0f).texOffs(9, 58).addBox(-1.0f, -4.8f, -2.4f, 2.0f, 2.0f, 2.2f).texOffs(112, 58).addBox(-0.4f, -4.2f, -4.0f, 0.8f, 0.8f, 1.8f).texOffs(59, 58).addBox(-0.9f, -2.6f, 2.0f, 1.8f, 0.7f, 2.6f).texOffs(148, 58).addBox(-1.05f, -4.3f, -2.0f, 2.1f, 0.5f, 0.5f).texOffs(138, 58).addBox(-0.7f, -0.7f, -0.4f, 0.5f, 0.8f, 0.5f).texOffs(140, 58).addBox(0.2f, -0.7f, -0.4f, 0.5f, 0.8f, 0.5f),
                PartPose.offsetAndRotation(0.6f, -1.6f, 0.0f, 0.0f, -0.3f, 0.0f));
        p35.addOrReplaceChild("rwing0_l", CubeListBuilder.create().texOffs(206, 51).addBox(-0.25f, 0.0f, -0.8f, 0.5f, 2.4f, 3.6f),
                PartPose.offsetAndRotation(-1.1f, -2.6f, -0.2f, 0.0f, 0.0f, 0.15f));
        p35.addOrReplaceChild("rwing1_l", CubeListBuilder.create().texOffs(215, 51).addBox(-0.25f, 0.0f, -0.8f, 0.5f, 2.4f, 3.6f),
                PartPose.offsetAndRotation(1.1f, -2.6f, -0.2f, 0.0f, 0.0f, -0.15f));
        p3.addOrReplaceChild("hairb", CubeListBuilder.create().texOffs(133, 0).addBox(-4.3f, 0.0f, 0.0f, 8.6f, 10.0f, 1.3f).texOffs(147, 31).addBox(-3.6f, 0.4f, 0.8f, 7.2f, 8.4f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -5.0f, 3.4f, 0.08f, 0.0f, 0.0f));
        p3.addOrReplaceChild("beard0", CubeListBuilder.create().texOffs(106, 31).addBox(-3.3f, 0.0f, -0.4f, 6.6f, 9.6f, 0.8f).texOffs(30, 42).addBox(-2.7f, 0.0f, -1.1f, 5.4f, 7.68f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -2.4f, -4.1f, 0.05f, 0.0f, 0.0f));
        p3.addOrReplaceChild("mous", CubeListBuilder.create().texOffs(94, 58).addBox(-2.5f, 0.0f, -0.3f, 5.0f, 1.5f, 0.8f),
                PartPose.offset(0.0f, -3.0f, -4.6f));
        PartDefinition p41 = p2.addOrReplaceChild("cape0", CubeListBuilder.create().texOffs(117, 51).addBox(-5.5f, 0.0f, -0.25f, 11.0f, 5.5f, 0.5f),
                PartPose.offsetAndRotation(0.0f, -6.4f, 3.0f, 0.1f, 0.0f, 0.0f));
        PartDefinition p42 = p41.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(91, 51).addBox(-6.1667f, 0.0f, -0.25f, 12.3333f, 5.5f, 0.5f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        PartDefinition p43 = p42.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(62, 51).addBox(-6.8333f, 0.0f, -0.25f, 13.6667f, 5.5f, 0.5f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        p43.addOrReplaceChild("cape3", CubeListBuilder.create().texOffs(31, 51).addBox(-7.5f, 0.0f, -0.25f, 15.0f, 5.5f, 0.5f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        PartDefinition p45 = p6.addOrReplaceChild("spear", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, -17.0f, -0.5f, 1.0f, 30.0f, 1.0f).texOffs(76, 58).addBox(-0.9f, -18.6f, -0.9f, 1.8f, 2.0f, 1.8f).texOffs(18, 58).addBox(-1.8f, -21.4f, -0.35f, 3.6f, 3.4f, 0.7f).texOffs(27, 58).addBox(-1.2f, -25.0f, -0.3f, 2.4f, 4.0f, 0.6f).texOffs(84, 58).addBox(-0.6f, -27.4f, -0.25f, 1.2f, 2.8f, 0.5f).texOffs(118, 58).addBox(-0.7f, 12.6f, -0.7f, 1.4f, 1.6f, 1.4f),
                PartPose.offset(0.0f, 1.4f, 0.0f));
        p45.addOrReplaceChild("hornsp_r", CubeListBuilder.create().texOffs(88, 58).addBox(-0.4f, -2.6f, -0.3f, 0.8f, 3.0f, 0.6f),
                PartPose.offsetAndRotation(-1.5f, -19.6f, 0.0f, 0.0f, 0.0f, -0.5f));
        p45.addOrReplaceChild("hornsp_l", CubeListBuilder.create().texOffs(91, 58).addBox(-0.4f, -2.6f, -0.3f, 0.8f, 3.0f, 0.6f),
                PartPose.offsetAndRotation(1.5f, -19.6f, 0.0f, 0.0f, 0.0f, 0.5f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
