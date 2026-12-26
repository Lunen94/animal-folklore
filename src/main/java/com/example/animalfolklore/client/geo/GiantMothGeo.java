package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** giant_moth (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class GiantMothGeo {
    private GiantMothGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;head=body/head;eye_r=body/head/eye_r;ant0_r=body/head/ant0_r;wingf_r=body/wingf_r;wingb_r=body/wingb_r;lg0_r=body/lg0_r;lg0_rb=body/lg0_r/lg0_rb;lg1_r=body/lg1_r;lg1_rb=body/lg1_r/lg1_rb;lg2_r=body/lg2_r;lg2_rb=body/lg2_r/lg2_rb;eye_l=body/head/eye_l;ant0_l=body/head/ant0_l;wingf_l=body/wingf_l;wingb_l=body/wingb_l;lg0_l=body/lg0_l;lg0_lb=body/lg0_l/lg0_lb;lg1_l=body/lg1_l;lg1_lb=body/lg1_l/lg1_lb;lg2_l=body/lg2_l;lg2_lb=body/lg2_l/lg2_lb;ab0=body/ab0;ab1=body/ab0/ab1;ab2=body/ab0/ab1/ab2;ab3=body/ab0/ab1/ab2/ab3";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(194, 0).addBox(-2.7f, -2.6f, -2.8f, 5.4f, 5.0f, 5.6f).texOffs(83, 12).addBox(-3.1f, -3.0f, -3.4f, 6.2f, 3.6f, 2.4f).texOffs(137, 12).addBox(-2.2f, -3.0f, -0.8f, 4.4f, 1.0f, 3.4f),
                PartPose.offsetAndRotation(0.0f, 16.0f, 0.0f, -0.12f, 0.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("head", CubeListBuilder.create().texOffs(55, 12).addBox(-1.9f, -1.8f, -2.4f, 3.8f, 3.4f, 2.8f).texOffs(187, 12).addBox(-1.0f, -0.4f, -3.0f, 2.0f, 2.0f, 1.0f).texOffs(193, 12).addBox(-0.3f, 1.2f, -3.0f, 0.6f, 2.2f, 0.6f),
                PartPose.offsetAndRotation(0.0f, -0.6f, -3.2f, 0.15f, 0.0f, 0.0f));
        p1.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(163, 12).addBox(-0.8f, -1.1f, -1.0f, 1.6f, 2.1f, 2.0f),
                PartPose.offset(-1.8f, -0.4f, -1.5f));
        p1.addOrReplaceChild("ant0_r", CubeListBuilder.create().texOffs(216, 0).addBox(-1.9f, -0.05f, -8.0f, 3.8f, 0.1f, 8.0f),
                PartPose.offsetAndRotation(-1.0f, -1.6f, -1.8f, -0.55f, 0.55f, 0.0f));
        p0.addOrReplaceChild("wingf_r", CubeListBuilder.create().texOffs(0, 0).addBox(-16.0f, -0.05f, -4.4f, 16.0f, 0.1f, 11.0f),
                PartPose.offsetAndRotation(-2.0f, -2.2f, -1.0f, 0.0f, -0.12f, 0.0f));
        p0.addOrReplaceChild("wingb_r", CubeListBuilder.create().texOffs(108, 0).addBox(-11.5f, -0.05f, -2.0f, 11.5f, 0.1f, 10.0f),
                PartPose.offsetAndRotation(-2.0f, -1.9f, 1.6f, 0.0f, 0.4f, 0.0f));
        PartDefinition p6 = p0.addOrReplaceChild("lg0_r", CubeListBuilder.create().texOffs(244, 12).addBox(-2.4f, -0.4f, -0.4f, 2.4f, 0.8f, 0.8f),
                PartPose.offsetAndRotation(-1.8f, 2.0f, -1.8f, 0.0f, -0.6f, -0.45f));
        p6.addOrReplaceChild("lg0_rb", CubeListBuilder.create().texOffs(196, 12).addBox(-3.0f, -0.312f, -0.312f, 3.0f, 0.624f, 0.624f),
                PartPose.offsetAndRotation(-2.2f, 0.0f, 0.0f, 0.0f, 0.0f, -0.6f));
        PartDefinition p8 = p0.addOrReplaceChild("lg1_r", CubeListBuilder.create().texOffs(0, 21).addBox(-2.4f, -0.4f, -0.4f, 2.4f, 0.8f, 0.8f),
                PartPose.offsetAndRotation(-1.8f, 2.0f, -0.3f, 0.0f, -0.1f, -0.45f));
        p8.addOrReplaceChild("lg1_rb", CubeListBuilder.create().texOffs(204, 12).addBox(-3.0f, -0.312f, -0.312f, 3.0f, 0.624f, 0.624f),
                PartPose.offsetAndRotation(-2.2f, 0.0f, 0.0f, 0.0f, 0.0f, -0.6f));
        PartDefinition p10 = p0.addOrReplaceChild("lg2_r", CubeListBuilder.create().texOffs(7, 21).addBox(-2.4f, -0.4f, -0.4f, 2.4f, 0.8f, 0.8f),
                PartPose.offsetAndRotation(-1.8f, 2.0f, 1.2f, 0.0f, 0.4f, -0.45f));
        p10.addOrReplaceChild("lg2_rb", CubeListBuilder.create().texOffs(212, 12).addBox(-3.0f, -0.312f, -0.312f, 3.0f, 0.624f, 0.624f),
                PartPose.offsetAndRotation(-2.2f, 0.0f, 0.0f, 0.0f, 0.0f, -0.6f));
        p1.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(171, 12).addBox(-0.8f, -1.1f, -1.0f, 1.6f, 2.1f, 2.0f),
                PartPose.offset(1.8f, -0.4f, -1.5f));
        p1.addOrReplaceChild("ant0_l", CubeListBuilder.create().texOffs(0, 12).addBox(-1.9f, -0.05f, -8.0f, 3.8f, 0.1f, 8.0f),
                PartPose.offsetAndRotation(1.0f, -1.6f, -1.8f, -0.55f, -0.55f, 0.0f));
        p0.addOrReplaceChild("wingf_l", CubeListBuilder.create().texOffs(54, 0).addBox(0.0f, -0.05f, -4.4f, 16.0f, 0.1f, 11.0f),
                PartPose.offsetAndRotation(2.0f, -2.2f, -1.0f, 0.0f, 0.12f, 0.0f));
        p0.addOrReplaceChild("wingb_l", CubeListBuilder.create().texOffs(151, 0).addBox(0.0f, -0.05f, -2.0f, 11.5f, 0.1f, 10.0f),
                PartPose.offsetAndRotation(2.0f, -1.9f, 1.6f, 0.0f, -0.4f, 0.0f));
        PartDefinition p16 = p0.addOrReplaceChild("lg0_l", CubeListBuilder.create().texOffs(14, 21).addBox(0.0f, -0.4f, -0.4f, 2.4f, 0.8f, 0.8f),
                PartPose.offsetAndRotation(1.8f, 2.0f, -1.8f, 0.0f, 0.6f, 0.45f));
        p16.addOrReplaceChild("lg0_lb", CubeListBuilder.create().texOffs(220, 12).addBox(0.0f, -0.312f, -0.312f, 3.0f, 0.624f, 0.624f),
                PartPose.offsetAndRotation(2.2f, 0.0f, 0.0f, 0.0f, 0.0f, 0.6f));
        PartDefinition p18 = p0.addOrReplaceChild("lg1_l", CubeListBuilder.create().texOffs(21, 21).addBox(0.0f, -0.4f, -0.4f, 2.4f, 0.8f, 0.8f),
                PartPose.offsetAndRotation(1.8f, 2.0f, -0.3f, 0.0f, 0.1f, 0.45f));
        p18.addOrReplaceChild("lg1_lb", CubeListBuilder.create().texOffs(228, 12).addBox(0.0f, -0.312f, -0.312f, 3.0f, 0.624f, 0.624f),
                PartPose.offsetAndRotation(2.2f, 0.0f, 0.0f, 0.0f, 0.0f, 0.6f));
        PartDefinition p20 = p0.addOrReplaceChild("lg2_l", CubeListBuilder.create().texOffs(28, 21).addBox(0.0f, -0.4f, -0.4f, 2.4f, 0.8f, 0.8f),
                PartPose.offsetAndRotation(1.8f, 2.0f, 1.2f, 0.0f, -0.4f, 0.45f));
        p20.addOrReplaceChild("lg2_lb", CubeListBuilder.create().texOffs(236, 12).addBox(0.0f, -0.312f, -0.312f, 3.0f, 0.624f, 0.624f),
                PartPose.offsetAndRotation(2.2f, 0.0f, 0.0f, 0.0f, 0.0f, 0.6f));
        PartDefinition p22 = p0.addOrReplaceChild("ab0", CubeListBuilder.create().texOffs(24, 12).addBox(-2.4f, -2.4f, 0.0f, 4.8f, 4.8f, 2.8f).texOffs(101, 12).addBox(-2.6f, -2.6f, 1.9f, 5.2f, 5.2f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 0.2f, 2.4f, -0.06f, 0.0f, 0.0f));
        PartDefinition p23 = p22.addOrReplaceChild("ab1", CubeListBuilder.create().texOffs(40, 12).addBox(-2.2f, -2.2f, 0.0f, 4.4f, 4.4f, 2.8f).texOffs(113, 12).addBox(-2.4f, -2.4f, 1.9f, 4.8f, 4.8f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.5f, -0.06f, 0.0f, 0.0f));
        PartDefinition p24 = p23.addOrReplaceChild("ab2", CubeListBuilder.create().texOffs(69, 12).addBox(-1.9f, -1.9f, 0.0f, 3.8f, 3.8f, 2.8f).texOffs(153, 12).addBox(-2.1f, -2.1f, 1.9f, 4.2f, 4.2f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.5f, -0.06f, 0.0f, 0.0f));
        p24.addOrReplaceChild("ab3", CubeListBuilder.create().texOffs(125, 12).addBox(-1.4f, -1.4f, 0.0f, 2.8f, 2.8f, 2.8f).texOffs(179, 12).addBox(-1.6f, -1.6f, 1.9f, 3.2f, 3.2f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.5f, -0.06f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
