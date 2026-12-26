package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** kobold (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class KoboldGeo {
    private KoboldGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;head=hips/waist/chest/head;nose=hips/waist/chest/head/nose;beard=hips/waist/chest/head/beard;ear_r=hips/waist/chest/head/ear_r;ear_l=hips/waist/chest/head/ear_l;hood=hips/waist/chest/head/hood;tip0=hips/waist/chest/head/hood/tip0;tip1=hips/waist/chest/head/hood/tip0/tip1;tip2=hips/waist/chest/head/hood/tip0/tip1/tip2;bell=hips/waist/chest/head/hood/tip0/tip1/tip2/bell;cowl=hips/waist/chest/cowl;apron=hips/waist/apron;tailp=hips/tailp;lamp=hips/waist/lamp;sack=hips/waist/chest/sack;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;right_foot=hips/right_leg/right_shin/right_foot;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;left_hand=hips/waist/chest/left_arm/left_fore/left_hand;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;left_foot=hips/left_leg/left_shin/left_foot;pick=hips/waist/chest/right_arm/right_fore/right_hand/pick;pk0_u=hips/waist/chest/right_arm/right_fore/right_hand/pick/pk0_u;pk1_u=hips/waist/chest/right_arm/right_fore/right_hand/pick/pk0_u/pk1_u;pk2_u=hips/waist/chest/right_arm/right_fore/right_hand/pick/pk0_u/pk1_u/pk2_u;pk0_d=hips/waist/chest/right_arm/right_fore/right_hand/pick/pk0_d;pk1_d=hips/waist/chest/right_arm/right_fore/right_hand/pick/pk0_d/pk1_d;pk2_d=hips/waist/chest/right_arm/right_fore/right_hand/pick/pk0_d/pk1_d/pk2_d";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(155, 18).addBox(-3.6f, -1.6f, -2.5f, 7.2f, 3.0f, 5.0f),
                PartPose.offset(0.0f, 17.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(59, 18).addBox(-3.9f, -3.0f, -2.8f, 7.8f, 3.4f, 5.6f).texOffs(126, 18).addBox(-4.1f, -1.0f, -3.0f, 8.2f, 1.4f, 6.0f).texOffs(204, 35).addBox(-1.1f, -1.2f, -3.4f, 2.2f, 1.8f, 0.7f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(174, 0).addBox(-4.2f, -5.0f, -2.7f, 8.4f, 5.4f, 5.4f),
                PartPose.offset(0.0f, -2.6f, 0.0f));
        PartDefinition p3 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(35, 0).addBox(-4.4f, -8.4f, -4.2f, 8.8f, 8.4f, 8.2f),
                PartPose.offset(0.0f, -4.8f, -0.4f));
        p3.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(136, 35).addBox(-0.75f, -1.3f, -0.9f, 1.5f, 1.8f, 1.4f).texOffs(12, 35).addBox(-1.15f, -0.1f, -1.9f, 2.3f, 1.9f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -3.8f, -4.1f, 0.12f, 0.0f, 0.0f));
        p3.addOrReplaceChild("browb", CubeListBuilder.create().texOffs(232, 35).addBox(-3.5f, -0.5f, -0.6f, 2.7f, 0.9f, 1.0f).texOffs(240, 35).addBox(0.8f, -0.5f, -0.6f, 2.7f, 0.9f, 1.0f),
                PartPose.offset(0.0f, -6.0f, -4.2f));
        p3.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(198, 18).addBox(-3.9f, 0.0f, -0.7f, 7.8f, 5.0f, 1.5f).texOffs(86, 18).addBox(-2.6f, 0.3f, -1.3f, 5.2f, 6.8f, 1.4f).texOffs(152, 35).addBox(-3.2f, -0.7f, -1.1f, 6.4f, 1.4f, 1.3f),
                PartPose.offsetAndRotation(0.0f, -1.9f, -3.9f, -0.06f, 0.0f, 0.0f));
        p3.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(77, 35).addBox(-4.4f, -1.4f, -0.4f, 4.4f, 2.6f, 0.9f).texOffs(210, 35).addBox(-6.4f, -1.0f, -0.3f, 2.2f, 1.5f, 0.7f),
                PartPose.offsetAndRotation(-4.3f, -4.4f, 0.2f, 0.0f, 0.45f, -0.28f));
        p3.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(88, 35).addBox(0.0f, -1.4f, -0.4f, 4.4f, 2.6f, 0.9f).texOffs(216, 35).addBox(4.2f, -1.0f, -0.3f, 2.2f, 1.5f, 0.7f),
                PartPose.offsetAndRotation(4.3f, -4.4f, 0.2f, 0.0f, -0.45f, 0.28f));
        PartDefinition p9 = p3.addOrReplaceChild("hood", CubeListBuilder.create().texOffs(69, 0).addBox(-4.9f, -2.9f, -4.6f, 9.8f, 3.0f, 9.2f).texOffs(107, 0).addBox(-4.9f, 0.0f, -0.6f, 9.8f, 7.0f, 5.2f).texOffs(0, 18).addBox(-4.2f, -4.4f, -3.8f, 8.4f, 1.8f, 7.8f),
                PartPose.offset(0.0f, -6.4f, 0.0f));
        PartDefinition p10 = p9.addOrReplaceChild("tip0", CubeListBuilder.create().texOffs(33, 18).addBox(-3.2f, -3.0f, -3.2f, 6.4f, 3.5f, 6.4f),
                PartPose.offsetAndRotation(0.0f, -4.0f, 0.4f, -0.32f, 0.0f, 0.0f));
        PartDefinition p11 = p10.addOrReplaceChild("tip1", CubeListBuilder.create().texOffs(180, 18).addBox(-2.2f, -3.0f, -2.2f, 4.4f, 3.5f, 4.4f),
                PartPose.offsetAndRotation(0.0f, -2.8f, 0.0f, -0.5f, 0.0f, 0.0f));
        PartDefinition p12 = p11.addOrReplaceChild("tip2", CubeListBuilder.create().texOffs(12, 28).addBox(-1.3f, -3.2f, -1.3f, 2.6f, 3.7f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -2.8f, 0.0f, -0.65f, 0.0f, 0.0f));
        p12.addOrReplaceChild("bell", CubeListBuilder.create().texOffs(121, 35).addBox(-1.0f, -1.4f, -1.0f, 2.0f, 2.0f, 2.0f),
                PartPose.offset(0.0f, -3.2f, 0.0f));
        p2.addOrReplaceChild("cowl", CubeListBuilder.create().texOffs(137, 0).addBox(-5.6f, -0.7f, -3.6f, 11.2f, 3.2f, 7.2f),
                PartPose.offset(0.0f, -5.0f, 0.0f));
        p1.addOrReplaceChild("apron", CubeListBuilder.create().texOffs(120, 28).addBox(-3.0f, 0.0f, -0.3f, 6.0f, 5.0f, 0.6f),
                PartPose.offsetAndRotation(0.0f, 0.3f, -2.9f, -0.05f, 0.0f, 0.0f));
        p0.addOrReplaceChild("tailp", CubeListBuilder.create().texOffs(45, 28).addBox(-3.4f, 0.0f, -0.3f, 6.8f, 4.6f, 0.6f),
                PartPose.offsetAndRotation(0.0f, -0.6f, 2.6f, 0.1f, 0.0f, 0.0f));
        p1.addOrReplaceChild("lamp", CubeListBuilder.create().texOffs(248, 35).addBox(-0.2f, -0.6f, -0.2f, 0.4f, 1.4f, 0.4f).texOffs(168, 35).addBox(-1.2f, 0.7f, -1.2f, 2.4f, 0.6f, 2.4f).texOffs(21, 35).addBox(-1.0f, 1.3f, -1.0f, 2.0f, 2.3f, 2.0f).texOffs(178, 35).addBox(-1.2f, 3.5f, -1.2f, 2.4f, 0.5f, 2.4f),
                PartPose.offset(4.4f, 0.2f, -1.6f));
        PartDefinition p18 = p2.addOrReplaceChild("sack", CubeListBuilder.create().texOffs(202, 0).addBox(-3.4f, -0.6f, 0.0f, 6.8f, 6.4f, 4.0f).texOffs(59, 35).addBox(-2.8f, -1.3f, 0.5f, 5.6f, 1.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -2.4f, 2.8f, 0.08f, 0.0f, 0.0f));
        p18.addOrReplaceChild("spk_o0", CubeListBuilder.create().texOffs(45, 35).addBox(-0.8f, -2.6f, -0.8f, 1.6f, 3.2f, 1.6f),
                PartPose.offsetAndRotation(-1.7f, -0.9f, 1.4f, -0.1f, 0.0f, -0.35f));
        p18.addOrReplaceChild("spk_o1", CubeListBuilder.create().texOffs(204, 28).addBox(-0.8f, -3.2f, -0.8f, 1.6f, 3.8f, 1.6f),
                PartPose.offsetAndRotation(0.2f, -0.9f, 2.2f, 0.3f, 0.4f, 0.1f));
        p18.addOrReplaceChild("spk_o2", CubeListBuilder.create().texOffs(52, 35).addBox(-0.8f, -2.4f, -0.8f, 1.6f, 3.0f, 1.6f),
                PartPose.offsetAndRotation(1.8f, -0.9f, 1.5f, -0.15f, 0.8f, 0.4f));
        PartDefinition p22 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(100, 18).addBox(-1.5f, -1.4f, -1.6f, 3.0f, 5.2f, 3.2f),
                PartPose.offset(-4.9f, -3.8f, 0.0f));
        PartDefinition p23 = p22.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(23, 28).addBox(-1.25f, -0.4f, -1.3f, 2.5f, 4.0f, 2.6f).texOffs(60, 28).addBox(-1.75f, -0.7f, -1.8f, 3.5f, 1.7f, 3.6f).texOffs(241, 28).addBox(-1.45f, 2.2f, -1.5f, 2.9f, 1.2f, 3.0f),
                PartPose.offset(0.0f, 3.6f, 0.0f));
        PartDefinition p24 = p23.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(134, 28).addBox(-1.5f, 0.0f, -1.7f, 3.0f, 2.5f, 3.4f).texOffs(222, 35).addBox(1.2f, 0.2f, -1.3f, 1.0f, 1.6f, 1.3f),
                PartPose.offset(0.0f, 3.5f, 0.0f));
        PartDefinition p25 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(217, 18).addBox(-1.6f, -0.5f, -1.7f, 3.2f, 3.4f, 3.4f),
                PartPose.offset(-1.95f, 0.4f, 0.0f));
        PartDefinition p26 = p25.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(160, 28).addBox(-1.45f, -0.3f, -1.5f, 2.9f, 2.8f, 3.0f).texOffs(211, 28).addBox(-1.75f, -0.2f, -1.8f, 3.5f, 0.9f, 3.6f),
                PartPose.offset(0.0f, 2.6f, 0.0f));
        p26.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(75, 28).addBox(-1.8f, -0.3f, -1.8f, 3.6f, 2.1f, 3.8f).texOffs(99, 35).addBox(-1.7f, 0.3f, -3.7f, 3.4f, 1.5f, 2.1f).texOffs(188, 35).addBox(-1.2f, -0.5f, -4.4f, 2.4f, 1.2f, 1.4f),
                PartPose.offset(0.0f, 2.2f, 0.0f));
        PartDefinition p28 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(113, 18).addBox(-1.5f, -1.4f, -1.6f, 3.0f, 5.2f, 3.2f),
                PartPose.offset(4.9f, -3.8f, 0.0f));
        PartDefinition p29 = p28.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(34, 28).addBox(-1.25f, -0.4f, -1.3f, 2.5f, 4.0f, 2.6f).texOffs(90, 28).addBox(-1.75f, -0.7f, -1.8f, 3.5f, 1.7f, 3.6f).texOffs(0, 35).addBox(-1.45f, 2.2f, -1.5f, 2.9f, 1.2f, 3.0f),
                PartPose.offset(0.0f, 3.6f, 0.0f));
        p29.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(147, 28).addBox(-1.5f, 0.0f, -1.7f, 3.0f, 2.5f, 3.4f).texOffs(227, 35).addBox(-2.2f, 0.2f, -1.3f, 1.0f, 1.6f, 1.3f),
                PartPose.offset(0.0f, 3.5f, 0.0f));
        PartDefinition p31 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(231, 18).addBox(-1.6f, -0.5f, -1.7f, 3.2f, 3.4f, 3.4f),
                PartPose.offset(1.95f, 0.4f, 0.0f));
        PartDefinition p32 = p31.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(172, 28).addBox(-1.45f, -0.3f, -1.5f, 2.9f, 2.8f, 3.0f).texOffs(226, 28).addBox(-1.75f, -0.2f, -1.8f, 3.5f, 0.9f, 3.6f),
                PartPose.offset(0.0f, 2.6f, 0.0f));
        p32.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(105, 28).addBox(-1.8f, -0.3f, -1.8f, 3.6f, 2.1f, 3.8f).texOffs(110, 35).addBox(-1.7f, 0.3f, -3.7f, 3.4f, 1.5f, 2.1f).texOffs(196, 35).addBox(-1.2f, -0.5f, -4.4f, 2.4f, 1.2f, 1.4f),
                PartPose.offset(0.0f, 2.2f, 0.0f));
        PartDefinition p34 = p24.addOrReplaceChild("pick", CubeListBuilder.create().texOffs(0, 0).addBox(-0.7f, -0.7f, -11.0f, 1.4f, 1.4f, 16.0f).texOffs(129, 35).addBox(-0.95f, -0.95f, 3.6f, 1.9f, 1.9f, 1.6f).texOffs(0, 28).addBox(-1.3f, -1.9f, -12.4f, 2.6f, 3.8f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 1.3f, 2.4f, 0.0f, 0.42f, 0.75f));
        PartDefinition p35 = p34.addOrReplaceChild("pk0_u", CubeListBuilder.create().texOffs(184, 28).addBox(-1.05f, -3.1f, -1.25f, 2.1f, 3.1f, 2.5f),
                PartPose.offsetAndRotation(0.0f, -1.6f, -11.0f, -0.22f, 0.0f, 0.0f));
        PartDefinition p36 = p35.addOrReplaceChild("pk1_u", CubeListBuilder.create().texOffs(29, 35).addBox(-0.85f, -2.9f, -1.0f, 1.7f, 2.9f, 2.0f),
                PartPose.offsetAndRotation(0.0f, -2.8f, 0.0f, -0.3f, 0.0f, 0.0f));
        p36.addOrReplaceChild("pk2_u", CubeListBuilder.create().texOffs(142, 35).addBox(-0.55f, -2.5f, -0.7f, 1.1f, 2.5f, 1.4f),
                PartPose.offsetAndRotation(0.0f, -2.6f, 0.0f, -0.34f, 0.0f, 0.0f));
        PartDefinition p38 = p34.addOrReplaceChild("pk0_d", CubeListBuilder.create().texOffs(194, 28).addBox(-1.05f, 0.0f, -1.25f, 2.1f, 3.1f, 2.5f),
                PartPose.offsetAndRotation(0.0f, 1.6f, -11.0f, 0.22f, 0.0f, 0.0f));
        PartDefinition p39 = p38.addOrReplaceChild("pk1_d", CubeListBuilder.create().texOffs(37, 35).addBox(-0.85f, 0.0f, -1.0f, 1.7f, 2.9f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 2.8f, 0.0f, 0.3f, 0.0f, 0.0f));
        p39.addOrReplaceChild("pk2_d", CubeListBuilder.create().texOffs(147, 35).addBox(-0.55f, 0.0f, -0.7f, 1.1f, 2.5f, 1.4f),
                PartPose.offsetAndRotation(0.0f, 2.6f, 0.0f, 0.34f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
