package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** giant_venom_spider (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class GiantVenomSpiderGeo {
    private GiantVenomSpiderGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;abdomen=body/abdomen;head=body/head;chel_r=body/head/chel_r;venomf_r=body/head/chel_r/venomf_r;palp_r=body/head/palp_r;palpb_r=body/head/palp_r/palpb_r;lg0_r=body/lg0_r;lg0_rb=body/lg0_r/lg0_rb;lg0_rc=body/lg0_r/lg0_rb/lg0_rc;lg1_r=body/lg1_r;lg1_rb=body/lg1_r/lg1_rb;lg1_rc=body/lg1_r/lg1_rb/lg1_rc;lg2_r=body/lg2_r;lg2_rb=body/lg2_r/lg2_rb;lg2_rc=body/lg2_r/lg2_rb/lg2_rc;lg3_r=body/lg3_r;lg3_rb=body/lg3_r/lg3_rb;lg3_rc=body/lg3_r/lg3_rb/lg3_rc;chel_l=body/head/chel_l;venomf_l=body/head/chel_l/venomf_l;palp_l=body/head/palp_l;palpb_l=body/head/palp_l/palpb_l;lg0_l=body/lg0_l;lg0_lb=body/lg0_l/lg0_lb;lg0_lc=body/lg0_l/lg0_lb/lg0_lc;lg1_l=body/lg1_l;lg1_lb=body/lg1_l/lg1_lb;lg1_lc=body/lg1_l/lg1_lb/lg1_lc;lg2_l=body/lg2_l;lg2_lb=body/lg2_l/lg2_lb;lg2_lc=body/lg2_l/lg2_lb/lg2_lc;lg3_l=body/lg3_l;lg3_lb=body/lg3_l/lg3_lb;lg3_lc=body/lg3_l/lg3_lb/lg3_lc";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(76, 0).addBox(-3.6f, -2.4f, -4.4f, 7.2f, 4.6f, 7.6f).texOffs(172, 0).addBox(-2.8f, -3.1f, -3.6f, 5.6f, 1.0f, 5.6f),
                PartPose.offset(0.0f, 15.6f, -2.0f));
        p0.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(153, 19).addBox(-1.1f, -1.0f, -0.6f, 2.2f, 2.0f, 1.6f).texOffs(0, 0).addBox(-4.8f, -5.4f, 0.6f, 9.6f, 8.6f, 10.0f).texOffs(106, 0).addBox(-3.8f, -6.2f, 1.8f, 7.6f, 1.0f, 7.6f).texOffs(40, 0).addBox(-5.5f, -4.0f, 2.2f, 11.0f, 5.8f, 6.6f).texOffs(156, 0).addBox(-3.4f, -4.2f, 10.4f, 6.8f, 6.0f, 1.2f).texOffs(76, 24).addBox(-1.0f, 1.0f, 11.0f, 0.8f, 0.8f, 1.6f).texOffs(81, 24).addBox(0.2f, 1.0f, 11.0f, 0.8f, 0.8f, 1.6f),
                PartPose.offsetAndRotation(0.0f, -0.8f, 3.0f, 0.2f, 0.0f, 0.0f));
        PartDefinition p2 = p0.addOrReplaceChild("head", CubeListBuilder.create().texOffs(137, 0).addBox(-2.9f, -2.3f, -3.2f, 5.8f, 4.2f, 3.6f).texOffs(86, 24).addBox(-1.7f, -1.85f, -3.55f, 1.5f, 1.5f, 0.8f).texOffs(91, 24).addBox(0.2f, -1.85f, -3.55f, 1.5f, 1.5f, 0.8f).texOffs(232, 24).addBox(-2.75f, -1.85f, -3.55f, 0.9f, 0.9f, 0.8f).texOffs(236, 24).addBox(1.85f, -1.85f, -3.55f, 0.9f, 0.9f, 0.8f).texOffs(240, 24).addBox(-1.05f, -2.65f, -3.55f, 0.7f, 0.7f, 0.8f).texOffs(243, 24).addBox(0.35f, -2.65f, -3.55f, 0.7f, 0.7f, 0.8f).texOffs(246, 24).addBox(-2.1f, -2.7f, -3.55f, 0.6f, 0.6f, 0.8f).texOffs(249, 24).addBox(1.5f, -2.7f, -3.55f, 0.6f, 0.6f, 0.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -4.0f, 0.08f, 0.0f, 0.0f));
        PartDefinition p3 = p2.addOrReplaceChild("chel_r", CubeListBuilder.create().texOffs(219, 0).addBox(-1.25f, -0.6f, -1.5f, 2.5f, 3.6f, 2.4f),
                PartPose.offsetAndRotation(-1.35f, 1.0f, -2.8f, -0.1f, 0.0f, 0.0f));
        p3.addOrReplaceChild("venomf_r", CubeListBuilder.create().texOffs(161, 19).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 2.7f, -0.6f, 0.2f, 0.0f, -0.12f));
        PartDefinition p5 = p2.addOrReplaceChild("palp_r", CubeListBuilder.create().texOffs(195, 0).addBox(-0.7f, -0.7f, -4.0f, 1.4f, 1.4f, 4.4f),
                PartPose.offsetAndRotation(-2.6f, 0.8f, -2.4f, 0.1f, 0.25f, 0.0f));
        p5.addOrReplaceChild("palpb_r", CubeListBuilder.create().texOffs(239, 0).addBox(-0.6f, -0.6f, -3.0f, 1.2f, 1.2f, 3.2f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -3.8f, 0.9f, 0.0f, 0.0f));
        PartDefinition p7 = p0.addOrReplaceChild("lg0_r", CubeListBuilder.create().texOffs(9, 19).addBox(-7.2f, -0.85f, -0.85f, 7.2f, 1.7f, 1.7f),
                PartPose.offsetAndRotation(-3.0f, 0.4f, -2.6f, 0.0f, -0.85f, 0.75f));
        PartDefinition p8 = p7.addOrReplaceChild("lg0_rb", CubeListBuilder.create().texOffs(169, 19).addBox(-8.0f, -0.663f, -0.663f, 8.0f, 1.326f, 1.326f),
                PartPose.offsetAndRotation(-7.0f, 0.0f, 0.0f, 0.0f, 0.0f, -1.55f));
        p8.addOrReplaceChild("lg0_rc", CubeListBuilder.create().texOffs(96, 24).addBox(-7.4f, -0.4675f, -0.4675f, 7.4f, 0.935f, 0.935f),
                PartPose.offsetAndRotation(-7.8f, 0.0f, 0.0f, 0.0f, 0.0f, -0.32f));
        PartDefinition p10 = p0.addOrReplaceChild("lg1_r", CubeListBuilder.create().texOffs(27, 19).addBox(-7.2f, -0.85f, -0.85f, 7.2f, 1.7f, 1.7f),
                PartPose.offsetAndRotation(-3.0f, 0.4f, -1.0f, 0.0f, -0.3f, 0.75f));
        PartDefinition p11 = p10.addOrReplaceChild("lg1_rb", CubeListBuilder.create().texOffs(188, 19).addBox(-8.0f, -0.663f, -0.663f, 8.0f, 1.326f, 1.326f),
                PartPose.offsetAndRotation(-7.0f, 0.0f, 0.0f, 0.0f, 0.0f, -1.55f));
        p11.addOrReplaceChild("lg1_rc", CubeListBuilder.create().texOffs(113, 24).addBox(-7.4f, -0.4675f, -0.4675f, 7.4f, 0.935f, 0.935f),
                PartPose.offsetAndRotation(-7.8f, 0.0f, 0.0f, 0.0f, 0.0f, -0.32f));
        PartDefinition p13 = p0.addOrReplaceChild("lg2_r", CubeListBuilder.create().texOffs(45, 19).addBox(-7.2f, -0.85f, -0.85f, 7.2f, 1.7f, 1.7f),
                PartPose.offsetAndRotation(-3.0f, 0.4f, 0.6f, 0.0f, 0.25f, 0.75f));
        PartDefinition p14 = p13.addOrReplaceChild("lg2_rb", CubeListBuilder.create().texOffs(207, 19).addBox(-8.0f, -0.663f, -0.663f, 8.0f, 1.326f, 1.326f),
                PartPose.offsetAndRotation(-7.0f, 0.0f, 0.0f, 0.0f, 0.0f, -1.55f));
        p14.addOrReplaceChild("lg2_rc", CubeListBuilder.create().texOffs(130, 24).addBox(-7.4f, -0.4675f, -0.4675f, 7.4f, 0.935f, 0.935f),
                PartPose.offsetAndRotation(-7.8f, 0.0f, 0.0f, 0.0f, 0.0f, -0.32f));
        PartDefinition p16 = p0.addOrReplaceChild("lg3_r", CubeListBuilder.create().texOffs(63, 19).addBox(-7.2f, -0.85f, -0.85f, 7.2f, 1.7f, 1.7f),
                PartPose.offsetAndRotation(-3.0f, 0.4f, 2.2f, 0.0f, 0.8f, 0.75f));
        PartDefinition p17 = p16.addOrReplaceChild("lg3_rb", CubeListBuilder.create().texOffs(226, 19).addBox(-8.0f, -0.663f, -0.663f, 8.0f, 1.326f, 1.326f),
                PartPose.offsetAndRotation(-7.0f, 0.0f, 0.0f, 0.0f, 0.0f, -1.55f));
        p17.addOrReplaceChild("lg3_rc", CubeListBuilder.create().texOffs(147, 24).addBox(-7.4f, -0.4675f, -0.4675f, 7.4f, 0.935f, 0.935f),
                PartPose.offsetAndRotation(-7.8f, 0.0f, 0.0f, 0.0f, 0.0f, -0.32f));
        PartDefinition p19 = p2.addOrReplaceChild("chel_l", CubeListBuilder.create().texOffs(229, 0).addBox(-1.25f, -0.6f, -1.5f, 2.5f, 3.6f, 2.4f),
                PartPose.offsetAndRotation(1.35f, 1.0f, -2.8f, -0.1f, 0.0f, 0.0f));
        p19.addOrReplaceChild("venomf_l", CubeListBuilder.create().texOffs(165, 19).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 2.7f, -0.6f, 0.2f, 0.0f, 0.12f));
        PartDefinition p21 = p2.addOrReplaceChild("palp_l", CubeListBuilder.create().texOffs(207, 0).addBox(-0.7f, -0.7f, -4.0f, 1.4f, 1.4f, 4.4f),
                PartPose.offsetAndRotation(2.6f, 0.8f, -2.4f, 0.1f, -0.25f, 0.0f));
        p21.addOrReplaceChild("palpb_l", CubeListBuilder.create().texOffs(0, 19).addBox(-0.6f, -0.6f, -3.0f, 1.2f, 1.2f, 3.2f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -3.8f, 0.9f, 0.0f, 0.0f));
        PartDefinition p23 = p0.addOrReplaceChild("lg0_l", CubeListBuilder.create().texOffs(81, 19).addBox(0.0f, -0.85f, -0.85f, 7.2f, 1.7f, 1.7f),
                PartPose.offsetAndRotation(3.0f, 0.4f, -2.6f, 0.0f, 0.85f, -0.75f));
        PartDefinition p24 = p23.addOrReplaceChild("lg0_lb", CubeListBuilder.create().texOffs(0, 24).addBox(0.0f, -0.663f, -0.663f, 8.0f, 1.326f, 1.326f),
                PartPose.offsetAndRotation(7.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.55f));
        p24.addOrReplaceChild("lg0_lc", CubeListBuilder.create().texOffs(164, 24).addBox(0.0f, -0.4675f, -0.4675f, 7.4f, 0.935f, 0.935f),
                PartPose.offsetAndRotation(7.8f, 0.0f, 0.0f, 0.0f, 0.0f, 0.32f));
        PartDefinition p26 = p0.addOrReplaceChild("lg1_l", CubeListBuilder.create().texOffs(99, 19).addBox(0.0f, -0.85f, -0.85f, 7.2f, 1.7f, 1.7f),
                PartPose.offsetAndRotation(3.0f, 0.4f, -1.0f, 0.0f, 0.3f, -0.75f));
        PartDefinition p27 = p26.addOrReplaceChild("lg1_lb", CubeListBuilder.create().texOffs(19, 24).addBox(0.0f, -0.663f, -0.663f, 8.0f, 1.326f, 1.326f),
                PartPose.offsetAndRotation(7.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.55f));
        p27.addOrReplaceChild("lg1_lc", CubeListBuilder.create().texOffs(181, 24).addBox(0.0f, -0.4675f, -0.4675f, 7.4f, 0.935f, 0.935f),
                PartPose.offsetAndRotation(7.8f, 0.0f, 0.0f, 0.0f, 0.0f, 0.32f));
        PartDefinition p29 = p0.addOrReplaceChild("lg2_l", CubeListBuilder.create().texOffs(117, 19).addBox(0.0f, -0.85f, -0.85f, 7.2f, 1.7f, 1.7f),
                PartPose.offsetAndRotation(3.0f, 0.4f, 0.6f, 0.0f, -0.25f, -0.75f));
        PartDefinition p30 = p29.addOrReplaceChild("lg2_lb", CubeListBuilder.create().texOffs(38, 24).addBox(0.0f, -0.663f, -0.663f, 8.0f, 1.326f, 1.326f),
                PartPose.offsetAndRotation(7.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.55f));
        p30.addOrReplaceChild("lg2_lc", CubeListBuilder.create().texOffs(198, 24).addBox(0.0f, -0.4675f, -0.4675f, 7.4f, 0.935f, 0.935f),
                PartPose.offsetAndRotation(7.8f, 0.0f, 0.0f, 0.0f, 0.0f, 0.32f));
        PartDefinition p32 = p0.addOrReplaceChild("lg3_l", CubeListBuilder.create().texOffs(135, 19).addBox(0.0f, -0.85f, -0.85f, 7.2f, 1.7f, 1.7f),
                PartPose.offsetAndRotation(3.0f, 0.4f, 2.2f, 0.0f, -0.8f, -0.75f));
        PartDefinition p33 = p32.addOrReplaceChild("lg3_lb", CubeListBuilder.create().texOffs(57, 24).addBox(0.0f, -0.663f, -0.663f, 8.0f, 1.326f, 1.326f),
                PartPose.offsetAndRotation(7.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.55f));
        p33.addOrReplaceChild("lg3_lc", CubeListBuilder.create().texOffs(215, 24).addBox(0.0f, -0.4675f, -0.4675f, 7.4f, 0.935f, 0.935f),
                PartPose.offsetAndRotation(7.8f, 0.0f, 0.0f, 0.0f, 0.0f, 0.32f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
