package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** loki (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class LokiGeo {
    private LokiGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;head=hips/waist/chest/head;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;right_foot=hips/right_leg/right_shin/right_foot;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;left_hand=hips/waist/chest/left_arm/left_fore/left_hand;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;left_foot=hips/left_leg/left_shin/left_foot;chestp=hips/waist/chest/chestp;belt=hips/waist/belt;kilt=hips/kilt;tail_r=hips/tail_r;tail_l=hips/tail_l;collarh=hips/waist/chest/collarh;furcol=hips/waist/chest/furcol;helm=hips/waist/chest/head/helm;lock_r=hips/waist/chest/head/lock_r;pauld_r=hips/waist/chest/right_arm/pauld_r;cuff_r=hips/waist/chest/right_arm/right_fore/cuff_r;lock_l=hips/waist/chest/head/lock_l;pauld_l=hips/waist/chest/left_arm/pauld_l;cuff_l=hips/waist/chest/left_arm/left_fore/cuff_l;hairt=hips/waist/chest/head/hairt;hairb=hips/waist/chest/head/hairb;beard0=hips/waist/chest/head/beard0;cape0=hips/waist/chest/cape0;cape1=hips/waist/chest/cape0/cape1;cape2=hips/waist/chest/cape0/cape1/cape2;cape3=hips/waist/chest/cape0/cape1/cape2/cape3;dagger=hips/waist/chest/right_arm/right_fore/right_hand/dagger;flame0=hips/waist/chest/left_arm/left_fore/left_hand/flame0";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(152, 16).addBox(-3.7f, -1.4f, -2.1f, 7.4f, 3.0f, 4.2f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(0, 16).addBox(-3.5f, -4.4f, -2.0f, 7.0f, 4.8f, 4.0f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(32, 0).addBox(-4.3f, -7.2f, -2.4f, 8.6f, 7.8f, 4.8f),
                PartPose.offset(0.0f, -4.0f, 0.0f));
        PartDefinition p3 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(55, 33).addBox(-1.7f, -0.8f, -1.6f, 3.4f, 1.6f, 3.2f).texOffs(0, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f),
                PartPose.offset(0.0f, -7.0f, 0.0f));
        PartDefinition p4 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(82, 0).addBox(-1.75f, -1.6f, -1.75f, 3.5f, 7.4f, 3.5f),
                PartPose.offset(-5.7f, -5.6f, 0.0f));
        PartDefinition p5 = p4.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(50, 16).addBox(-1.55f, -0.3f, -1.55f, 3.1f, 5.4f, 3.1f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p6 = p5.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(181, 25).addBox(-1.5f, 0.0f, -1.6f, 3.0f, 2.6f, 3.2f).texOffs(133, 33).addBox(1.4f, 0.3f, -1.2f, 1.0f, 1.6f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p7 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(196, 0).addBox(-1.9f, -0.6f, -1.9f, 3.8f, 6.2f, 3.8f),
                PartPose.offset(-2.15f, 1.0f, 0.0f));
        PartDefinition p8 = p7.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(22, 16).addBox(-1.7f, -0.3f, -1.7f, 3.4f, 5.4f, 3.4f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p8.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(176, 16).addBox(-2.0f, -0.6f, -3.3f, 4.0f, 1.8f, 5.6f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p10 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(96, 0).addBox(-1.75f, -1.6f, -1.75f, 3.5f, 7.4f, 3.5f),
                PartPose.offset(5.7f, -5.6f, 0.0f));
        PartDefinition p11 = p10.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(63, 16).addBox(-1.55f, -0.3f, -1.55f, 3.1f, 5.4f, 3.1f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p12 = p11.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(194, 25).addBox(-1.5f, 0.0f, -1.6f, 3.0f, 2.6f, 3.2f).texOffs(138, 33).addBox(-2.4f, 0.3f, -1.2f, 1.0f, 1.6f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p13 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(212, 0).addBox(-1.9f, -0.6f, -1.9f, 3.8f, 6.2f, 3.8f),
                PartPose.offset(2.15f, 1.0f, 0.0f));
        PartDefinition p14 = p13.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(36, 16).addBox(-1.7f, -0.3f, -1.7f, 3.4f, 5.4f, 3.4f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p14.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(196, 16).addBox(-2.0f, -0.6f, -3.3f, 4.0f, 1.8f, 5.6f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p2.addOrReplaceChild("chestp", CubeListBuilder.create().texOffs(0, 25).addBox(-1.3f, -3.2f, -0.5f, 2.6f, 7.0f, 0.9f).texOffs(110, 33).addBox(-3.8f, -3.4f, -0.3f, 7.6f, 1.6f, 0.8f).texOffs(127, 33).addBox(-1.0f, -2.0f, -1.0f, 2.0f, 2.0f, 0.8f),
                PartPose.offset(0.0f, -3.6f, -2.4f));
        p1.addOrReplaceChild("belt", CubeListBuilder.create().texOffs(7, 25).addBox(-4.1f, -0.8f, -2.5f, 8.2f, 1.7f, 5.0f).texOffs(84, 33).addBox(-1.3f, -1.1f, -3.0f, 2.6f, 2.3f, 1.0f),
                PartPose.offset(0.0f, -0.4f, 0.0f));
        p0.addOrReplaceChild("kilt", CubeListBuilder.create().texOffs(59, 0).addBox(-4.2f, 0.0f, -0.4f, 8.4f, 9.0f, 2.8f),
                PartPose.offset(0.0f, 0.2f, 0.0f));
        p0.addOrReplaceChild("tail_r", CubeListBuilder.create().texOffs(228, 0).addBox(-1.4f, 0.0f, -0.7f, 2.8f, 8.4f, 1.2f),
                PartPose.offsetAndRotation(-2.8f, 0.2f, -1.8f, -0.05f, 0.0f, 0.05f));
        p0.addOrReplaceChild("tail_l", CubeListBuilder.create().texOffs(236, 0).addBox(-1.4f, 0.0f, -0.7f, 2.8f, 8.4f, 1.2f),
                PartPose.offsetAndRotation(2.8f, 0.2f, -1.8f, -0.05f, 0.0f, -0.05f));
        p2.addOrReplaceChild("collarh", CubeListBuilder.create().texOffs(5, 33).addBox(-4.6f, -3.0f, 0.8f, 9.2f, 4.0f, 0.8f).texOffs(66, 25).addBox(-4.8f, -2.4f, -1.8f, 0.9f, 3.4f, 3.2f).texOffs(75, 25).addBox(3.9f, -2.4f, -1.8f, 0.9f, 3.4f, 3.2f),
                PartPose.offsetAndRotation(0.0f, -6.6f, 0.8f, -0.15f, 0.0f, 0.0f));
        p2.addOrReplaceChild("furcol", CubeListBuilder.create().texOffs(88, 16).addBox(-5.6f, -0.9f, -2.7f, 11.2f, 2.0f, 5.8f),
                PartPose.offset(0.0f, -6.4f, 0.3f));
        PartDefinition p23 = p3.addOrReplaceChild("helm", CubeListBuilder.create().texOffs(122, 16).addBox(-4.3f, -1.4f, -4.4f, 8.6f, 1.8f, 6.0f).texOffs(69, 33).addBox(-1.3f, -3.0f, -4.8f, 2.6f, 4.0f, 0.9f),
                PartPose.offset(0.0f, -5.6f, 0.0f));
        PartDefinition p24 = p23.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(217, 25).addBox(-0.95f, -3.6f, -0.95f, 1.9f, 4.0f, 1.9f),
                PartPose.offsetAndRotation(-2.4f, -1.2f, -3.6f, 0.5f, 0.0f, -0.16f));
        PartDefinition p25 = p24.addOrReplaceChild("horn1_r", CubeListBuilder.create().texOffs(233, 25).addBox(-0.78f, -4.0f, -0.78f, 1.56f, 4.2f, 1.56f),
                PartPose.offsetAndRotation(0.0f, -3.3f, 0.0f, -0.5f, 0.0f, -0.05f));
        PartDefinition p26 = p25.addOrReplaceChild("horn2_r", CubeListBuilder.create().texOffs(247, 25).addBox(-0.6f, -4.0f, -0.6f, 1.2f, 4.2f, 1.2f),
                PartPose.offsetAndRotation(0.0f, -3.7f, 0.0f, -0.55f, 0.0f, 0.0f));
        p26.addOrReplaceChild("horn3_r", CubeListBuilder.create().texOffs(76, 33).addBox(-0.38f, -3.4f, -0.38f, 0.76f, 3.6f, 0.76f),
                PartPose.offsetAndRotation(0.0f, -3.7f, 0.0f, -0.5f, 0.0f, 0.0f));
        p3.addOrReplaceChild("lock_r", CubeListBuilder.create().texOffs(76, 16).addBox(-0.8f, 0.0f, -0.7f, 1.6f, 7.6f, 1.4f),
                PartPose.offsetAndRotation(-3.6f, -5.6f, -3.4f, 0.04f, 0.0f, 0.05f));
        p4.addOrReplaceChild("pauld_r", CubeListBuilder.create().texOffs(216, 16).addBox(-2.4f, -1.2f, -2.4f, 4.8f, 2.4f, 4.8f).texOffs(25, 33).addBox(-2.0f, -2.0f, -1.6f, 4.0f, 1.0f, 3.2f),
                PartPose.offsetAndRotation(-0.3f, -1.4f, 0.0f, 0.0f, 0.0f, -0.16f));
        p5.addOrReplaceChild("cuff_r", CubeListBuilder.create().texOffs(34, 25).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 2.6f, 4.0f),
                PartPose.offset(0.0f, 2.4f, 0.0f));
        PartDefinition p31 = p23.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(225, 25).addBox(-0.95f, -3.6f, -0.95f, 1.9f, 4.0f, 1.9f),
                PartPose.offsetAndRotation(2.4f, -1.2f, -3.6f, 0.5f, 0.0f, 0.16f));
        PartDefinition p32 = p31.addOrReplaceChild("horn1_l", CubeListBuilder.create().texOffs(240, 25).addBox(-0.78f, -4.0f, -0.78f, 1.56f, 4.2f, 1.56f),
                PartPose.offsetAndRotation(0.0f, -3.3f, 0.0f, -0.5f, 0.0f, 0.05f));
        PartDefinition p33 = p32.addOrReplaceChild("horn2_l", CubeListBuilder.create().texOffs(0, 33).addBox(-0.6f, -4.0f, -0.6f, 1.2f, 4.2f, 1.2f),
                PartPose.offsetAndRotation(0.0f, -3.7f, 0.0f, -0.55f, 0.0f, 0.0f));
        p33.addOrReplaceChild("horn3_l", CubeListBuilder.create().texOffs(80, 33).addBox(-0.38f, -3.4f, -0.38f, 0.76f, 3.6f, 0.76f),
                PartPose.offsetAndRotation(0.0f, -3.7f, 0.0f, -0.5f, 0.0f, 0.0f));
        p3.addOrReplaceChild("lock_l", CubeListBuilder.create().texOffs(82, 16).addBox(-0.8f, 0.0f, -0.7f, 1.6f, 7.6f, 1.4f),
                PartPose.offsetAndRotation(3.6f, -5.6f, -3.4f, 0.04f, 0.0f, -0.05f));
        p10.addOrReplaceChild("pauld_l", CubeListBuilder.create().texOffs(236, 16).addBox(-2.4f, -1.2f, -2.4f, 4.8f, 2.4f, 4.8f).texOffs(40, 33).addBox(-2.0f, -2.0f, -1.6f, 4.0f, 1.0f, 3.2f),
                PartPose.offsetAndRotation(0.3f, -1.4f, 0.0f, 0.0f, 0.0f, 0.16f));
        p11.addOrReplaceChild("cuff_l", CubeListBuilder.create().texOffs(50, 25).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 2.6f, 4.0f),
                PartPose.offset(0.0f, 2.4f, 0.0f));
        p3.addOrReplaceChild("hairt", CubeListBuilder.create().texOffs(120, 0).addBox(-4.3f, -0.5f, -3.0f, 8.6f, 2.2f, 7.4f).texOffs(152, 0).addBox(-4.35f, 0.6f, 0.6f, 8.7f, 6.0f, 3.8f),
                PartPose.offset(0.0f, -8.0f, 0.0f));
        p3.addOrReplaceChild("hairb", CubeListBuilder.create().texOffs(177, 0).addBox(-4.0f, 0.0f, 0.0f, 8.0f, 8.4f, 1.2f),
                PartPose.offsetAndRotation(0.0f, -4.0f, 3.6f, 0.12f, 0.0f, 0.0f));
        p3.addOrReplaceChild("beard0", CubeListBuilder.create().texOffs(100, 33).addBox(-0.9f, 0.0f, -0.4f, 1.8f, 2.6f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -1.0f, -4.1f, 0.05f, 0.0f, 0.0f));
        PartDefinition p41 = p2.addOrReplaceChild("cape0", CubeListBuilder.create().texOffs(162, 25).addBox(-4.5f, 0.0f, -0.25f, 9.0f, 5.5f, 0.5f),
                PartPose.offsetAndRotation(0.0f, -6.4f, 3.0f, 0.1f, 0.0f, 0.0f));
        PartDefinition p42 = p41.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(140, 25).addBox(-5.1667f, 0.0f, -0.25f, 10.3333f, 5.5f, 0.5f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        PartDefinition p43 = p42.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(115, 25).addBox(-5.8333f, 0.0f, -0.25f, 11.6667f, 5.5f, 0.5f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        p43.addOrReplaceChild("cape3", CubeListBuilder.create().texOffs(88, 25).addBox(-6.5f, 0.0f, -0.25f, 13.0f, 5.5f, 0.5f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        p6.addOrReplaceChild("dagger", CubeListBuilder.create().texOffs(106, 33).addBox(-0.4f, -1.4f, -0.4f, 0.8f, 2.8f, 0.8f).texOffs(146, 33).addBox(-1.4f, -1.9f, -0.5f, 2.8f, 0.8f, 1.0f).texOffs(84, 25).addBox(-0.75f, -7.4f, -0.25f, 1.5f, 5.6f, 0.5f).texOffs(143, 33).addBox(-0.4f, -9.6f, -0.2f, 0.8f, 2.4f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.4f, 0.0f, 1.57f, 0.0f, 0.0f));
        p12.addOrReplaceChild("flame0", CubeListBuilder.create().texOffs(207, 25).addBox(-2.4f, -1.0f, 0.0f, 4.8f, 6.0f, 0.0f).texOffs(110, 0).addBox(0.0f, -1.0f, -2.4f, 0.0f, 6.0f, 4.8f).texOffs(92, 33).addBox(-0.9f, -0.4f, -0.9f, 1.8f, 1.8f, 1.8f),
                PartPose.offset(0.0f, 3.6f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
