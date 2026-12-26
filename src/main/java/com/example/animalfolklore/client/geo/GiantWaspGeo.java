package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** giant_wasp (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class GiantWaspGeo {
    private GiantWaspGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "thorax=thorax;head=thorax/head;eye_r=thorax/head/eye_r;mand_r=thorax/head/mand_r;ant0_r=thorax/head/ant0_r;ant1_r=thorax/head/ant0_r/ant1_r;wingf_r=thorax/wingf_r;wingb_r=thorax/wingb_r;lg0_r=thorax/lg0_r;lg0_rb=thorax/lg0_r/lg0_rb;lg0_rc=thorax/lg0_r/lg0_rb/lg0_rc;lg1_r=thorax/lg1_r;lg1_rb=thorax/lg1_r/lg1_rb;lg1_rc=thorax/lg1_r/lg1_rb/lg1_rc;lg2_r=thorax/lg2_r;lg2_rb=thorax/lg2_r/lg2_rb;lg2_rc=thorax/lg2_r/lg2_rb/lg2_rc;eye_l=thorax/head/eye_l;mand_l=thorax/head/mand_l;ant0_l=thorax/head/ant0_l;ant1_l=thorax/head/ant0_l/ant1_l;wingf_l=thorax/wingf_l;wingb_l=thorax/wingb_l;lg0_l=thorax/lg0_l;lg0_lb=thorax/lg0_l/lg0_lb;lg0_lc=thorax/lg0_l/lg0_lb/lg0_lc;lg1_l=thorax/lg1_l;lg1_lb=thorax/lg1_l/lg1_lb;lg1_lc=thorax/lg1_l/lg1_lb/lg1_lc;lg2_l=thorax/lg2_l;lg2_lb=thorax/lg2_l/lg2_lb;lg2_lc=thorax/lg2_l/lg2_lb/lg2_lc;waist=thorax/waist;ab0=thorax/waist/ab0;ab1=thorax/waist/ab0/ab1;ab2=thorax/waist/ab0/ab1/ab2;ab3=thorax/waist/ab0/ab1/ab2/ab3;sting=thorax/waist/ab0/ab1/ab2/ab3/sting";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("thorax", CubeListBuilder.create().texOffs(0, 0).addBox(-2.8f, -2.8f, -3.0f, 5.6f, 5.4f, 6.0f).texOffs(199, 0).addBox(-2.2f, -3.3f, -2.2f, 4.4f, 0.8f, 4.4f).texOffs(52, 12).addBox(-3.1f, -1.6f, -1.6f, 6.2f, 2.0f, 2.6f),
                PartPose.offset(0.0f, 16.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("head", CubeListBuilder.create().texOffs(24, 0).addBox(-2.7f, -2.6f, -3.4f, 5.4f, 5.0f, 3.6f).texOffs(99, 12).addBox(-1.4f, -2.9f, -3.1f, 2.8f, 1.0f, 2.8f).texOffs(169, 12).addBox(-1.6f, 1.2f, -3.9f, 3.2f, 1.6f, 1.4f),
                PartPose.offsetAndRotation(0.0f, -0.4f, -3.0f, 0.1f, 0.0f, 0.0f));
        p1.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(105, 0).addBox(-1.0f, -1.8f, -1.6f, 2.0f, 3.8f, 2.8f),
                PartPose.offsetAndRotation(-2.4f, -0.6f, -2.0f, 0.0f, 0.0f, -0.18f));
        p1.addOrReplaceChild("mand_r", CubeListBuilder.create().texOffs(157, 12).addBox(-0.7f, -0.3f, -0.8f, 1.4f, 2.4f, 1.3f),
                PartPose.offsetAndRotation(-1.2f, 2.2f, -3.4f, 0.2f, 0.0f, 0.1f));
        PartDefinition p4 = p1.addOrReplaceChild("ant0_r", CubeListBuilder.create().texOffs(133, 12).addBox(-0.35f, -0.35f, -2.8f, 0.7f, 0.7f, 3.0f),
                PartPose.offsetAndRotation(-0.9f, -2.0f, -3.2f, -0.6f, 0.4f, 0.0f));
        p4.addOrReplaceChild("ant1_r", CubeListBuilder.create().texOffs(217, 0).addBox(-0.35f, -0.35f, -4.4f, 0.7f, 0.7f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.7f, 1.0f, 0.2f, 0.0f));
        p0.addOrReplaceChild("wingf_r", CubeListBuilder.create().texOffs(125, 0).addBox(-13.0f, -0.05f, -2.0f, 13.0f, 0.1f, 5.4f),
                PartPose.offsetAndRotation(-1.8f, -2.8f, -0.8f, 0.0f, 0.42f, 0.0f));
        p0.addOrReplaceChild("wingb_r", CubeListBuilder.create().texOffs(0, 12).addBox(-9.0f, -0.05f, -1.4f, 9.0f, 0.1f, 4.0f),
                PartPose.offsetAndRotation(-1.8f, -2.6f, 1.0f, 0.0f, 0.75f, 0.0f));
        PartDefinition p8 = p0.addOrReplaceChild("lg0_r", CubeListBuilder.create().texOffs(239, 12).addBox(-3.0f, -0.45f, -0.45f, 3.0f, 0.9f, 0.9f),
                PartPose.offsetAndRotation(-2.2f, 2.0f, -1.8f, 0.0f, -0.5f, -0.35f));
        PartDefinition p9 = p8.addOrReplaceChild("lg0_rb", CubeListBuilder.create().texOffs(185, 12).addBox(-3.6f, -0.351f, -0.351f, 3.6f, 0.702f, 0.702f),
                PartPose.offsetAndRotation(-2.8f, 0.0f, 0.0f, 0.0f, 0.0f, -0.75f));
        p9.addOrReplaceChild("lg0_rc", CubeListBuilder.create().texOffs(32, 17).addBox(-3.0f, -0.2475f, -0.2475f, 3.0f, 0.495f, 0.495f),
                PartPose.offsetAndRotation(-3.4f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p11 = p0.addOrReplaceChild("lg1_r", CubeListBuilder.create().texOffs(247, 12).addBox(-3.0f, -0.45f, -0.45f, 3.0f, 0.9f, 0.9f),
                PartPose.offsetAndRotation(-2.2f, 2.0f, 0.0f, 0.0f, 0.0f, -0.35f));
        PartDefinition p12 = p11.addOrReplaceChild("lg1_rb", CubeListBuilder.create().texOffs(194, 12).addBox(-3.6f, -0.351f, -0.351f, 3.6f, 0.702f, 0.702f),
                PartPose.offsetAndRotation(-2.8f, 0.0f, 0.0f, 0.0f, 0.0f, -0.75f));
        p12.addOrReplaceChild("lg1_rc", CubeListBuilder.create().texOffs(39, 17).addBox(-3.0f, -0.2475f, -0.2475f, 3.0f, 0.495f, 0.495f),
                PartPose.offsetAndRotation(-3.4f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p14 = p0.addOrReplaceChild("lg2_r", CubeListBuilder.create().texOffs(0, 17).addBox(-3.0f, -0.45f, -0.45f, 3.0f, 0.9f, 0.9f),
                PartPose.offsetAndRotation(-2.2f, 2.0f, 1.8f, 0.0f, 0.5f, -0.35f));
        PartDefinition p15 = p14.addOrReplaceChild("lg2_rb", CubeListBuilder.create().texOffs(203, 12).addBox(-3.6f, -0.351f, -0.351f, 3.6f, 0.702f, 0.702f),
                PartPose.offsetAndRotation(-2.8f, 0.0f, 0.0f, 0.0f, 0.0f, -0.75f));
        p15.addOrReplaceChild("lg2_rc", CubeListBuilder.create().texOffs(46, 17).addBox(-3.0f, -0.2475f, -0.2475f, 3.0f, 0.495f, 0.495f),
                PartPose.offsetAndRotation(-3.4f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        p1.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(115, 0).addBox(-1.0f, -1.8f, -1.6f, 2.0f, 3.8f, 2.8f),
                PartPose.offsetAndRotation(2.4f, -0.6f, -2.0f, 0.0f, 0.0f, 0.18f));
        p1.addOrReplaceChild("mand_l", CubeListBuilder.create().texOffs(163, 12).addBox(-0.7f, -0.3f, -0.8f, 1.4f, 2.4f, 1.3f),
                PartPose.offsetAndRotation(1.2f, 2.2f, -3.4f, 0.2f, 0.0f, -0.1f));
        PartDefinition p19 = p1.addOrReplaceChild("ant0_l", CubeListBuilder.create().texOffs(141, 12).addBox(-0.35f, -0.35f, -2.8f, 0.7f, 0.7f, 3.0f),
                PartPose.offsetAndRotation(0.9f, -2.0f, -3.2f, -0.6f, -0.4f, 0.0f));
        p19.addOrReplaceChild("ant1_l", CubeListBuilder.create().texOffs(228, 0).addBox(-0.35f, -0.35f, -4.4f, 0.7f, 0.7f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.7f, 1.0f, -0.2f, 0.0f));
        p0.addOrReplaceChild("wingf_l", CubeListBuilder.create().texOffs(162, 0).addBox(0.0f, -0.05f, -2.0f, 13.0f, 0.1f, 5.4f),
                PartPose.offsetAndRotation(1.8f, -2.8f, -0.8f, 0.0f, -0.42f, 0.0f));
        p0.addOrReplaceChild("wingb_l", CubeListBuilder.create().texOffs(26, 12).addBox(0.0f, -0.05f, -1.4f, 9.0f, 0.1f, 4.0f),
                PartPose.offsetAndRotation(1.8f, -2.6f, 1.0f, 0.0f, -0.75f, 0.0f));
        PartDefinition p23 = p0.addOrReplaceChild("lg0_l", CubeListBuilder.create().texOffs(8, 17).addBox(0.0f, -0.45f, -0.45f, 3.0f, 0.9f, 0.9f),
                PartPose.offsetAndRotation(2.2f, 2.0f, -1.8f, 0.0f, 0.5f, 0.35f));
        PartDefinition p24 = p23.addOrReplaceChild("lg0_lb", CubeListBuilder.create().texOffs(212, 12).addBox(0.0f, -0.351f, -0.351f, 3.6f, 0.702f, 0.702f),
                PartPose.offsetAndRotation(2.8f, 0.0f, 0.0f, 0.0f, 0.0f, 0.75f));
        p24.addOrReplaceChild("lg0_lc", CubeListBuilder.create().texOffs(53, 17).addBox(0.0f, -0.2475f, -0.2475f, 3.0f, 0.495f, 0.495f),
                PartPose.offsetAndRotation(3.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p26 = p0.addOrReplaceChild("lg1_l", CubeListBuilder.create().texOffs(16, 17).addBox(0.0f, -0.45f, -0.45f, 3.0f, 0.9f, 0.9f),
                PartPose.offsetAndRotation(2.2f, 2.0f, 0.0f, 0.0f, 0.0f, 0.35f));
        PartDefinition p27 = p26.addOrReplaceChild("lg1_lb", CubeListBuilder.create().texOffs(221, 12).addBox(0.0f, -0.351f, -0.351f, 3.6f, 0.702f, 0.702f),
                PartPose.offsetAndRotation(2.8f, 0.0f, 0.0f, 0.0f, 0.0f, 0.75f));
        p27.addOrReplaceChild("lg1_lc", CubeListBuilder.create().texOffs(60, 17).addBox(0.0f, -0.2475f, -0.2475f, 3.0f, 0.495f, 0.495f),
                PartPose.offsetAndRotation(3.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p29 = p0.addOrReplaceChild("lg2_l", CubeListBuilder.create().texOffs(24, 17).addBox(0.0f, -0.45f, -0.45f, 3.0f, 0.9f, 0.9f),
                PartPose.offsetAndRotation(2.2f, 2.0f, 1.8f, 0.0f, -0.5f, 0.35f));
        PartDefinition p30 = p29.addOrReplaceChild("lg2_lb", CubeListBuilder.create().texOffs(230, 12).addBox(0.0f, -0.351f, -0.351f, 3.6f, 0.702f, 0.702f),
                PartPose.offsetAndRotation(2.8f, 0.0f, 0.0f, 0.0f, 0.0f, 0.75f));
        p30.addOrReplaceChild("lg2_lc", CubeListBuilder.create().texOffs(67, 17).addBox(0.0f, -0.2475f, -0.2475f, 3.0f, 0.495f, 0.495f),
                PartPose.offsetAndRotation(3.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p32 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(149, 12).addBox(-0.8f, -0.8f, 0.0f, 1.6f, 1.6f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.2f, 2.8f, -0.1f, 0.0f, 0.0f));
        PartDefinition p33 = p32.addOrReplaceChild("ab0", CubeListBuilder.create().texOffs(77, 0).addBox(-2.1f, -2.0f, 0.0f, 4.2f, 4.0f, 3.0f).texOffs(111, 12).addBox(-1.5f, -2.5f, 0.1f, 3.0f, 0.8f, 2.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 1.6f, -0.12f, 0.0f, 0.0f));
        PartDefinition p34 = p33.addOrReplaceChild("ab1", CubeListBuilder.create().texOffs(42, 0).addBox(-2.8f, -2.7f, 0.0f, 5.6f, 5.4f, 3.4f).texOffs(70, 12).addBox(-2.2f, -3.2f, 0.1f, 4.4f, 0.8f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.8f, -0.2f, 0.0f, 0.0f));
        PartDefinition p35 = p34.addOrReplaceChild("ab2", CubeListBuilder.create().texOffs(60, 0).addBox(-2.5f, -2.4f, 0.0f, 5.0f, 4.8f, 3.2f).texOffs(85, 12).addBox(-1.9f, -2.9f, 0.1f, 3.8f, 0.8f, 2.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.2f, -0.2f, 0.0f, 0.0f));
        PartDefinition p36 = p35.addOrReplaceChild("ab3", CubeListBuilder.create().texOffs(92, 0).addBox(-1.7f, -1.6f, 0.0f, 3.4f, 3.2f, 3.0f).texOffs(123, 12).addBox(-1.1f, -2.1f, 0.1f, 2.2f, 0.8f, 2.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.0f, -0.2f, 0.0f, 0.0f));
        p36.addOrReplaceChild("sting", CubeListBuilder.create().texOffs(179, 12).addBox(-0.7f, -0.7f, -0.2f, 1.4f, 1.4f, 1.6f).texOffs(239, 0).addBox(-0.32f, -0.32f, 1.2f, 0.64f, 0.64f, 4.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.8f, -0.15f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
