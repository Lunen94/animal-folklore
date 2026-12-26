package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** giant_centipede (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class GiantCentipedeGeo {
    private GiantCentipedeGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "mid=mid;bk0=mid/bk0;lg_bk0_r=mid/bk0/lg_bk0_r;lg_bk0_rb=mid/bk0/lg_bk0_r/lg_bk0_rb;lg_bk0_rc=mid/bk0/lg_bk0_r/lg_bk0_rb/lg_bk0_rc;lg_bk0_l=mid/bk0/lg_bk0_l;lg_bk0_lb=mid/bk0/lg_bk0_l/lg_bk0_lb;lg_bk0_lc=mid/bk0/lg_bk0_l/lg_bk0_lb/lg_bk0_lc;bk1=mid/bk0/bk1;lg_bk1_r=mid/bk0/bk1/lg_bk1_r;lg_bk1_rb=mid/bk0/bk1/lg_bk1_r/lg_bk1_rb;lg_bk1_rc=mid/bk0/bk1/lg_bk1_r/lg_bk1_rb/lg_bk1_rc;lg_bk1_l=mid/bk0/bk1/lg_bk1_l;lg_bk1_lb=mid/bk0/bk1/lg_bk1_l/lg_bk1_lb;lg_bk1_lc=mid/bk0/bk1/lg_bk1_l/lg_bk1_lb/lg_bk1_lc;bk2=mid/bk0/bk1/bk2;lg_bk2_r=mid/bk0/bk1/bk2/lg_bk2_r;lg_bk2_rb=mid/bk0/bk1/bk2/lg_bk2_r/lg_bk2_rb;lg_bk2_rc=mid/bk0/bk1/bk2/lg_bk2_r/lg_bk2_rb/lg_bk2_rc;lg_bk2_l=mid/bk0/bk1/bk2/lg_bk2_l;lg_bk2_lb=mid/bk0/bk1/bk2/lg_bk2_l/lg_bk2_lb;lg_bk2_lc=mid/bk0/bk1/bk2/lg_bk2_l/lg_bk2_lb/lg_bk2_lc;bk3=mid/bk0/bk1/bk2/bk3;lg_bk3_r=mid/bk0/bk1/bk2/bk3/lg_bk3_r;lg_bk3_rb=mid/bk0/bk1/bk2/bk3/lg_bk3_r/lg_bk3_rb;lg_bk3_rc=mid/bk0/bk1/bk2/bk3/lg_bk3_r/lg_bk3_rb/lg_bk3_rc;lg_bk3_l=mid/bk0/bk1/bk2/bk3/lg_bk3_l;lg_bk3_lb=mid/bk0/bk1/bk2/bk3/lg_bk3_l/lg_bk3_lb;lg_bk3_lc=mid/bk0/bk1/bk2/bk3/lg_bk3_l/lg_bk3_lb/lg_bk3_lc;bk4=mid/bk0/bk1/bk2/bk3/bk4;lg_bk4_r=mid/bk0/bk1/bk2/bk3/bk4/lg_bk4_r;lg_bk4_rb=mid/bk0/bk1/bk2/bk3/bk4/lg_bk4_r/lg_bk4_rb;lg_bk4_rc=mid/bk0/bk1/bk2/bk3/bk4/lg_bk4_r/lg_bk4_rb/lg_bk4_rc;lg_bk4_l=mid/bk0/bk1/bk2/bk3/bk4/lg_bk4_l;lg_bk4_lb=mid/bk0/bk1/bk2/bk3/bk4/lg_bk4_l/lg_bk4_lb;lg_bk4_lc=mid/bk0/bk1/bk2/bk3/bk4/lg_bk4_l/lg_bk4_lb/lg_bk4_lc;bk5=mid/bk0/bk1/bk2/bk3/bk4/bk5;lg_bk5_r=mid/bk0/bk1/bk2/bk3/bk4/bk5/lg_bk5_r;lg_bk5_rb=mid/bk0/bk1/bk2/bk3/bk4/bk5/lg_bk5_r/lg_bk5_rb;lg_bk5_rc=mid/bk0/bk1/bk2/bk3/bk4/bk5/lg_bk5_r/lg_bk5_rb/lg_bk5_rc;lg_bk5_l=mid/bk0/bk1/bk2/bk3/bk4/bk5/lg_bk5_l;lg_bk5_lb=mid/bk0/bk1/bk2/bk3/bk4/bk5/lg_bk5_l/lg_bk5_lb;lg_bk5_lc=mid/bk0/bk1/bk2/bk3/bk4/bk5/lg_bk5_l/lg_bk5_lb/lg_bk5_lc;tl_r=mid/bk0/bk1/bk2/bk3/bk4/bk5/tl_r;tl_rb=mid/bk0/bk1/bk2/bk3/bk4/bk5/tl_r/tl_rb;trail0_r=mid/bk0/bk1/bk2/bk3/bk4/bk5/trail0_r;trail1_r=mid/bk0/bk1/bk2/bk3/bk4/bk5/trail0_r/trail1_r;tl_l=mid/bk0/bk1/bk2/bk3/bk4/bk5/tl_l;tl_lb=mid/bk0/bk1/bk2/bk3/bk4/bk5/tl_l/tl_lb;trail0_l=mid/bk0/bk1/bk2/bk3/bk4/bk5/trail0_l;trail1_l=mid/bk0/bk1/bk2/bk3/bk4/bk5/trail0_l/trail1_l;fr0=mid/fr0;lg_fr0_r=mid/fr0/lg_fr0_r;lg_fr0_rb=mid/fr0/lg_fr0_r/lg_fr0_rb;lg_fr0_rc=mid/fr0/lg_fr0_r/lg_fr0_rb/lg_fr0_rc;lg_fr0_l=mid/fr0/lg_fr0_l;lg_fr0_lb=mid/fr0/lg_fr0_l/lg_fr0_lb;lg_fr0_lc=mid/fr0/lg_fr0_l/lg_fr0_lb/lg_fr0_lc;fr1=mid/fr0/fr1;lg_fr1_r=mid/fr0/fr1/lg_fr1_r;lg_fr1_rb=mid/fr0/fr1/lg_fr1_r/lg_fr1_rb;lg_fr1_rc=mid/fr0/fr1/lg_fr1_r/lg_fr1_rb/lg_fr1_rc;lg_fr1_l=mid/fr0/fr1/lg_fr1_l;lg_fr1_lb=mid/fr0/fr1/lg_fr1_l/lg_fr1_lb;lg_fr1_lc=mid/fr0/fr1/lg_fr1_l/lg_fr1_lb/lg_fr1_lc;fr2=mid/fr0/fr1/fr2;lg_fr2_r=mid/fr0/fr1/fr2/lg_fr2_r;lg_fr2_rb=mid/fr0/fr1/fr2/lg_fr2_r/lg_fr2_rb;lg_fr2_rc=mid/fr0/fr1/fr2/lg_fr2_r/lg_fr2_rb/lg_fr2_rc;lg_fr2_l=mid/fr0/fr1/fr2/lg_fr2_l;lg_fr2_lb=mid/fr0/fr1/fr2/lg_fr2_l/lg_fr2_lb;lg_fr2_lc=mid/fr0/fr1/fr2/lg_fr2_l/lg_fr2_lb/lg_fr2_lc;fr3=mid/fr0/fr1/fr2/fr3;lg_fr3_r=mid/fr0/fr1/fr2/fr3/lg_fr3_r;lg_fr3_rb=mid/fr0/fr1/fr2/fr3/lg_fr3_r/lg_fr3_rb;lg_fr3_rc=mid/fr0/fr1/fr2/fr3/lg_fr3_r/lg_fr3_rb/lg_fr3_rc;lg_fr3_l=mid/fr0/fr1/fr2/fr3/lg_fr3_l;lg_fr3_lb=mid/fr0/fr1/fr2/fr3/lg_fr3_l/lg_fr3_lb;lg_fr3_lc=mid/fr0/fr1/fr2/fr3/lg_fr3_l/lg_fr3_lb/lg_fr3_lc;head=mid/fr0/fr1/fr2/fr3/head;jaw_r=mid/fr0/fr1/fr2/fr3/head/jaw_r;jawt_r=mid/fr0/fr1/fr2/fr3/head/jaw_r/jawt_r;eyeb_r=mid/fr0/fr1/fr2/fr3/head/eyeb_r;ant0_r=mid/fr0/fr1/fr2/fr3/head/ant0_r;ant1_r=mid/fr0/fr1/fr2/fr3/head/ant0_r/ant1_r;ant2_r=mid/fr0/fr1/fr2/fr3/head/ant0_r/ant1_r/ant2_r;jaw_l=mid/fr0/fr1/fr2/fr3/head/jaw_l;jawt_l=mid/fr0/fr1/fr2/fr3/head/jaw_l/jawt_l;eyeb_l=mid/fr0/fr1/fr2/fr3/head/eyeb_l;ant0_l=mid/fr0/fr1/fr2/fr3/head/ant0_l;ant1_l=mid/fr0/fr1/fr2/fr3/head/ant0_l/ant1_l;ant2_l=mid/fr0/fr1/fr2/fr3/head/ant0_l/ant1_l/ant2_l";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("mid", CubeListBuilder.create(),
                PartPose.offset(0.0f, 20.6f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("bk0", CubeListBuilder.create().texOffs(23, 0).addBox(-3.5f, -1.7f, 0.0f, 7.0f, 2.9f, 4.0f).texOffs(105, 8).addBox(-3.9f, -2.1f, 0.3f, 7.8f, 1.3f, 3.5f).texOffs(83, 15).addBox(-2.9f, 1.0f, 0.2f, 5.8f, 0.7f, 3.6f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("lg_bk0_r", CubeListBuilder.create().texOffs(89, 20).addBox(-3.6f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(-3.1f, 0.4f, 2.0f, 0.0f, -0.12f, 0.5f));
        PartDefinition p3 = p2.addOrReplaceChild("lg_bk0_rb", CubeListBuilder.create().texOffs(52, 25).addBox(-4.6f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(-3.4f, 0.0f, 0.0f, 0.0f, 0.0f, -1.35f));
        p3.addOrReplaceChild("lg_bk0_rc", CubeListBuilder.create().texOffs(22, 28).addBox(-1.8f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(-4.4f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p5 = p1.addOrReplaceChild("lg_bk0_l", CubeListBuilder.create().texOffs(99, 20).addBox(0.0f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(3.1f, 0.4f, 2.0f, 0.0f, 0.12f, -0.5f));
        PartDefinition p6 = p5.addOrReplaceChild("lg_bk0_lb", CubeListBuilder.create().texOffs(63, 25).addBox(0.0f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(3.4f, 0.0f, 0.0f, 0.0f, 0.0f, 1.35f));
        p6.addOrReplaceChild("lg_bk0_lc", CubeListBuilder.create().texOffs(27, 28).addBox(0.0f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(4.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p8 = p1.addOrReplaceChild("bk1", CubeListBuilder.create().texOffs(45, 0).addBox(-3.325f, -1.7f, 0.0f, 6.65f, 2.9f, 4.0f).texOffs(174, 8).addBox(-3.725f, -2.1f, 0.3f, 7.45f, 1.3f, 3.5f).texOffs(102, 15).addBox(-2.725f, 1.0f, 0.2f, 5.45f, 0.7f, 3.6f),
                PartPose.offset(0.0f, 0.0f, 3.8f));
        PartDefinition p9 = p8.addOrReplaceChild("lg_bk1_r", CubeListBuilder.create().texOffs(109, 20).addBox(-3.6f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(-2.925f, 0.4f, 2.0f, 0.0f, -0.12f, 0.5f));
        PartDefinition p10 = p9.addOrReplaceChild("lg_bk1_rb", CubeListBuilder.create().texOffs(74, 25).addBox(-4.6f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(-3.4f, 0.0f, 0.0f, 0.0f, 0.0f, -1.35f));
        p10.addOrReplaceChild("lg_bk1_rc", CubeListBuilder.create().texOffs(32, 28).addBox(-1.8f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(-4.4f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p12 = p8.addOrReplaceChild("lg_bk1_l", CubeListBuilder.create().texOffs(119, 20).addBox(0.0f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(2.925f, 0.4f, 2.0f, 0.0f, 0.12f, -0.5f));
        PartDefinition p13 = p12.addOrReplaceChild("lg_bk1_lb", CubeListBuilder.create().texOffs(85, 25).addBox(0.0f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(3.4f, 0.0f, 0.0f, 0.0f, 0.0f, 1.35f));
        p13.addOrReplaceChild("lg_bk1_lc", CubeListBuilder.create().texOffs(37, 28).addBox(0.0f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(4.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p15 = p8.addOrReplaceChild("bk2", CubeListBuilder.create().texOffs(133, 0).addBox(-3.15f, -1.7f, 0.0f, 6.3f, 2.9f, 4.0f).texOffs(196, 8).addBox(-3.55f, -2.1f, 0.3f, 7.1f, 1.3f, 3.5f).texOffs(159, 15).addBox(-2.55f, 1.0f, 0.2f, 5.1f, 0.7f, 3.6f),
                PartPose.offset(0.0f, 0.0f, 3.8f));
        PartDefinition p16 = p15.addOrReplaceChild("lg_bk2_r", CubeListBuilder.create().texOffs(129, 20).addBox(-3.6f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(-2.75f, 0.4f, 2.0f, 0.0f, -0.12f, 0.5f));
        PartDefinition p17 = p16.addOrReplaceChild("lg_bk2_rb", CubeListBuilder.create().texOffs(96, 25).addBox(-4.6f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(-3.4f, 0.0f, 0.0f, 0.0f, 0.0f, -1.35f));
        p17.addOrReplaceChild("lg_bk2_rc", CubeListBuilder.create().texOffs(42, 28).addBox(-1.8f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(-4.4f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p19 = p15.addOrReplaceChild("lg_bk2_l", CubeListBuilder.create().texOffs(139, 20).addBox(0.0f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(2.75f, 0.4f, 2.0f, 0.0f, 0.12f, -0.5f));
        PartDefinition p20 = p19.addOrReplaceChild("lg_bk2_lb", CubeListBuilder.create().texOffs(107, 25).addBox(0.0f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(3.4f, 0.0f, 0.0f, 0.0f, 0.0f, 1.35f));
        p20.addOrReplaceChild("lg_bk2_lc", CubeListBuilder.create().texOffs(47, 28).addBox(0.0f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(4.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p22 = p15.addOrReplaceChild("bk3", CubeListBuilder.create().texOffs(175, 0).addBox(-2.975f, -1.7f, 0.0f, 5.95f, 2.9f, 4.0f).texOffs(22, 15).addBox(-3.375f, -2.1f, 0.3f, 6.75f, 1.3f, 3.5f).texOffs(0, 20).addBox(-2.375f, 1.0f, 0.2f, 4.75f, 0.7f, 3.6f),
                PartPose.offset(0.0f, 0.0f, 3.8f));
        PartDefinition p23 = p22.addOrReplaceChild("lg_bk3_r", CubeListBuilder.create().texOffs(149, 20).addBox(-3.6f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(-2.575f, 0.4f, 2.0f, 0.0f, -0.12f, 0.5f));
        PartDefinition p24 = p23.addOrReplaceChild("lg_bk3_rb", CubeListBuilder.create().texOffs(118, 25).addBox(-4.6f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(-3.4f, 0.0f, 0.0f, 0.0f, 0.0f, -1.35f));
        p24.addOrReplaceChild("lg_bk3_rc", CubeListBuilder.create().texOffs(52, 28).addBox(-1.8f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(-4.4f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p26 = p22.addOrReplaceChild("lg_bk3_l", CubeListBuilder.create().texOffs(159, 20).addBox(0.0f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(2.575f, 0.4f, 2.0f, 0.0f, 0.12f, -0.5f));
        PartDefinition p27 = p26.addOrReplaceChild("lg_bk3_lb", CubeListBuilder.create().texOffs(129, 25).addBox(0.0f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(3.4f, 0.0f, 0.0f, 0.0f, 0.0f, 1.35f));
        p27.addOrReplaceChild("lg_bk3_lc", CubeListBuilder.create().texOffs(57, 28).addBox(0.0f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(4.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p29 = p22.addOrReplaceChild("bk4", CubeListBuilder.create().texOffs(195, 0).addBox(-2.8f, -1.7f, 0.0f, 5.6f, 2.9f, 4.0f).texOffs(43, 15).addBox(-3.2f, -2.1f, 0.3f, 6.4f, 1.3f, 3.5f).texOffs(17, 20).addBox(-2.2f, 1.0f, 0.2f, 4.4f, 0.7f, 3.6f),
                PartPose.offset(0.0f, 0.0f, 3.8f));
        PartDefinition p30 = p29.addOrReplaceChild("lg_bk4_r", CubeListBuilder.create().texOffs(169, 20).addBox(-3.6f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(-2.4f, 0.4f, 2.0f, 0.0f, -0.12f, 0.5f));
        PartDefinition p31 = p30.addOrReplaceChild("lg_bk4_rb", CubeListBuilder.create().texOffs(140, 25).addBox(-4.6f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(-3.4f, 0.0f, 0.0f, 0.0f, 0.0f, -1.35f));
        p31.addOrReplaceChild("lg_bk4_rc", CubeListBuilder.create().texOffs(62, 28).addBox(-1.8f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(-4.4f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p33 = p29.addOrReplaceChild("lg_bk4_l", CubeListBuilder.create().texOffs(179, 20).addBox(0.0f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(2.4f, 0.4f, 2.0f, 0.0f, 0.12f, -0.5f));
        PartDefinition p34 = p33.addOrReplaceChild("lg_bk4_lb", CubeListBuilder.create().texOffs(151, 25).addBox(0.0f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(3.4f, 0.0f, 0.0f, 0.0f, 0.0f, 1.35f));
        p34.addOrReplaceChild("lg_bk4_lc", CubeListBuilder.create().texOffs(67, 28).addBox(0.0f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(4.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p36 = p29.addOrReplaceChild("bk5", CubeListBuilder.create().texOffs(215, 0).addBox(-2.625f, -1.7f, 0.0f, 5.25f, 2.9f, 4.0f).texOffs(63, 15).addBox(-3.025f, -2.1f, 0.3f, 6.05f, 1.3f, 3.5f).texOffs(33, 20).addBox(-2.025f, 1.0f, 0.2f, 4.05f, 0.7f, 3.6f),
                PartPose.offset(0.0f, 0.0f, 3.8f));
        PartDefinition p37 = p36.addOrReplaceChild("lg_bk5_r", CubeListBuilder.create().texOffs(189, 20).addBox(-3.6f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(-2.225f, 0.4f, 2.0f, 0.0f, -0.12f, 0.5f));
        PartDefinition p38 = p37.addOrReplaceChild("lg_bk5_rb", CubeListBuilder.create().texOffs(162, 25).addBox(-4.6f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(-3.4f, 0.0f, 0.0f, 0.0f, 0.0f, -1.35f));
        p38.addOrReplaceChild("lg_bk5_rc", CubeListBuilder.create().texOffs(72, 28).addBox(-1.8f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(-4.4f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p40 = p36.addOrReplaceChild("lg_bk5_l", CubeListBuilder.create().texOffs(199, 20).addBox(0.0f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(2.225f, 0.4f, 2.0f, 0.0f, 0.12f, -0.5f));
        PartDefinition p41 = p40.addOrReplaceChild("lg_bk5_lb", CubeListBuilder.create().texOffs(173, 25).addBox(0.0f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(3.4f, 0.0f, 0.0f, 0.0f, 0.0f, 1.35f));
        p41.addOrReplaceChild("lg_bk5_lc", CubeListBuilder.create().texOffs(77, 28).addBox(0.0f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(4.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p43 = p36.addOrReplaceChild("tl_r", CubeListBuilder.create().texOffs(122, 28).addBox(-0.1f, -0.05f, -0.05f, 0.1f, 0.1f, 0.1f),
                PartPose.offset(-1.6f, 0.1f, 3.7f));
        p43.addOrReplaceChild("tl_rb", CubeListBuilder.create().texOffs(123, 28).addBox(-0.1f, -0.039f, -0.039f, 0.1f, 0.078f, 0.078f),
                PartPose.offset(0.1f, 0.0f, 0.0f));
        PartDefinition p45 = p36.addOrReplaceChild("trail0_r", CubeListBuilder.create().texOffs(234, 0).addBox(-0.6f, -0.6f, 0.0f, 1.2f, 1.2f, 5.0f),
                PartPose.offsetAndRotation(-1.7f, -0.2f, 3.6f, 0.25f, -0.35f, 0.0f));
        p45.addOrReplaceChild("trail1_r", CubeListBuilder.create().texOffs(13, 8).addBox(-0.4f, -0.4f, 0.0f, 0.8f, 0.8f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.8f, -0.45f, -0.1f, 0.0f));
        PartDefinition p47 = p36.addOrReplaceChild("tl_l", CubeListBuilder.create().texOffs(124, 28).addBox(0.0f, -0.05f, -0.05f, 0.1f, 0.1f, 0.1f),
                PartPose.offset(1.6f, 0.1f, 3.7f));
        p47.addOrReplaceChild("tl_lb", CubeListBuilder.create().texOffs(125, 28).addBox(0.0f, -0.039f, -0.039f, 0.1f, 0.078f, 0.078f),
                PartPose.offset(-0.1f, 0.0f, 0.0f));
        PartDefinition p49 = p36.addOrReplaceChild("trail0_l", CubeListBuilder.create().texOffs(0, 8).addBox(-0.6f, -0.6f, 0.0f, 1.2f, 1.2f, 5.0f),
                PartPose.offsetAndRotation(1.7f, -0.2f, 3.6f, 0.25f, 0.35f, 0.0f));
        p49.addOrReplaceChild("trail1_l", CubeListBuilder.create().texOffs(25, 8).addBox(-0.4f, -0.4f, 0.0f, 0.8f, 0.8f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.8f, -0.45f, 0.1f, 0.0f));
        PartDefinition p51 = p0.addOrReplaceChild("fr0", CubeListBuilder.create().texOffs(67, 0).addBox(-3.5f, -1.7f, -4.0f, 7.0f, 2.9f, 4.0f).texOffs(128, 8).addBox(-3.9f, -2.1f, -3.9f, 7.8f, 1.3f, 3.5f).texOffs(121, 15).addBox(-2.9f, 1.0f, -3.8f, 5.8f, 0.7f, 3.6f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        PartDefinition p52 = p51.addOrReplaceChild("lg_fr0_r", CubeListBuilder.create().texOffs(209, 20).addBox(-3.6f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(-3.1f, 0.4f, -2.0f, 0.0f, 0.12f, 0.5f));
        PartDefinition p53 = p52.addOrReplaceChild("lg_fr0_rb", CubeListBuilder.create().texOffs(184, 25).addBox(-4.6f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(-3.4f, 0.0f, 0.0f, 0.0f, 0.0f, -1.35f));
        p53.addOrReplaceChild("lg_fr0_rc", CubeListBuilder.create().texOffs(82, 28).addBox(-1.8f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(-4.4f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p55 = p51.addOrReplaceChild("lg_fr0_l", CubeListBuilder.create().texOffs(219, 20).addBox(0.0f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(3.1f, 0.4f, -2.0f, 0.0f, -0.12f, -0.5f));
        PartDefinition p56 = p55.addOrReplaceChild("lg_fr0_lb", CubeListBuilder.create().texOffs(195, 25).addBox(0.0f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(3.4f, 0.0f, 0.0f, 0.0f, 0.0f, 1.35f));
        p56.addOrReplaceChild("lg_fr0_lc", CubeListBuilder.create().texOffs(87, 28).addBox(0.0f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(4.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p58 = p51.addOrReplaceChild("fr1", CubeListBuilder.create().texOffs(89, 0).addBox(-3.4f, -1.7f, -4.0f, 6.8f, 2.9f, 4.0f).texOffs(151, 8).addBox(-3.8f, -2.1f, -3.9f, 7.6f, 1.3f, 3.5f).texOffs(140, 15).addBox(-2.8f, 1.0f, -3.8f, 5.6f, 0.7f, 3.6f),
                PartPose.offset(0.0f, 0.0f, -3.8f));
        PartDefinition p59 = p58.addOrReplaceChild("lg_fr1_r", CubeListBuilder.create().texOffs(229, 20).addBox(-3.6f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(-3.0f, 0.4f, -2.0f, 0.0f, 0.12f, 0.5f));
        PartDefinition p60 = p59.addOrReplaceChild("lg_fr1_rb", CubeListBuilder.create().texOffs(206, 25).addBox(-4.6f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(-3.4f, 0.0f, 0.0f, 0.0f, 0.0f, -1.35f));
        p60.addOrReplaceChild("lg_fr1_rc", CubeListBuilder.create().texOffs(92, 28).addBox(-1.8f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(-4.4f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p62 = p58.addOrReplaceChild("lg_fr1_l", CubeListBuilder.create().texOffs(239, 20).addBox(0.0f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(3.0f, 0.4f, -2.0f, 0.0f, -0.12f, -0.5f));
        PartDefinition p63 = p62.addOrReplaceChild("lg_fr1_lb", CubeListBuilder.create().texOffs(217, 25).addBox(0.0f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(3.4f, 0.0f, 0.0f, 0.0f, 0.0f, 1.35f));
        p63.addOrReplaceChild("lg_fr1_lc", CubeListBuilder.create().texOffs(97, 28).addBox(0.0f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(4.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p65 = p58.addOrReplaceChild("fr2", CubeListBuilder.create().texOffs(111, 0).addBox(-3.3f, -1.7f, -4.0f, 6.6f, 2.9f, 4.0f).texOffs(218, 8).addBox(-3.7f, -2.1f, -3.9f, 7.4f, 1.3f, 3.5f).texOffs(177, 15).addBox(-2.7f, 1.0f, -3.8f, 5.4f, 0.7f, 3.6f),
                PartPose.offset(0.0f, 0.0f, -3.8f));
        PartDefinition p66 = p65.addOrReplaceChild("lg_fr2_r", CubeListBuilder.create().texOffs(0, 25).addBox(-3.6f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(-2.9f, 0.4f, -2.0f, 0.0f, 0.12f, 0.5f));
        PartDefinition p67 = p66.addOrReplaceChild("lg_fr2_rb", CubeListBuilder.create().texOffs(228, 25).addBox(-4.6f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(-3.4f, 0.0f, 0.0f, 0.0f, 0.0f, -1.35f));
        p67.addOrReplaceChild("lg_fr2_rc", CubeListBuilder.create().texOffs(102, 28).addBox(-1.8f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(-4.4f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p69 = p65.addOrReplaceChild("lg_fr2_l", CubeListBuilder.create().texOffs(10, 25).addBox(0.0f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(2.9f, 0.4f, -2.0f, 0.0f, -0.12f, -0.5f));
        PartDefinition p70 = p69.addOrReplaceChild("lg_fr2_lb", CubeListBuilder.create().texOffs(239, 25).addBox(0.0f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(3.4f, 0.0f, 0.0f, 0.0f, 0.0f, 1.35f));
        p70.addOrReplaceChild("lg_fr2_lc", CubeListBuilder.create().texOffs(107, 28).addBox(0.0f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(4.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p72 = p65.addOrReplaceChild("fr3", CubeListBuilder.create().texOffs(154, 0).addBox(-3.2f, -1.7f, -4.0f, 6.4f, 2.9f, 4.0f).texOffs(0, 15).addBox(-3.6f, -2.1f, -3.9f, 7.2f, 1.3f, 3.5f).texOffs(195, 15).addBox(-2.6f, 1.0f, -3.8f, 5.2f, 0.7f, 3.6f),
                PartPose.offset(0.0f, 0.0f, -3.8f));
        PartDefinition p73 = p72.addOrReplaceChild("lg_fr3_r", CubeListBuilder.create().texOffs(20, 25).addBox(-3.6f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(-2.8f, 0.4f, -2.0f, 0.0f, 0.12f, 0.5f));
        PartDefinition p74 = p73.addOrReplaceChild("lg_fr3_rb", CubeListBuilder.create().texOffs(0, 28).addBox(-4.6f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(-3.4f, 0.0f, 0.0f, 0.0f, 0.0f, -1.35f));
        p74.addOrReplaceChild("lg_fr3_rc", CubeListBuilder.create().texOffs(112, 28).addBox(-1.8f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(-4.4f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p76 = p72.addOrReplaceChild("lg_fr3_l", CubeListBuilder.create().texOffs(30, 25).addBox(0.0f, -0.525f, -0.525f, 3.6f, 1.05f, 1.05f),
                PartPose.offsetAndRotation(2.8f, 0.4f, -2.0f, 0.0f, -0.12f, -0.5f));
        PartDefinition p77 = p76.addOrReplaceChild("lg_fr3_lb", CubeListBuilder.create().texOffs(11, 28).addBox(0.0f, -0.4095f, -0.4095f, 4.6f, 0.819f, 0.819f),
                PartPose.offsetAndRotation(3.4f, 0.0f, 0.0f, 0.0f, 0.0f, 1.35f));
        p77.addOrReplaceChild("lg_fr3_lc", CubeListBuilder.create().texOffs(117, 28).addBox(0.0f, -0.2888f, -0.2888f, 1.8f, 0.5775f, 0.5775f),
                PartPose.offsetAndRotation(4.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p79 = p72.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.3f, -1.9f, -4.6f, 6.6f, 3.2f, 4.8f).texOffs(213, 15).addBox(-2.6f, -2.2f, -4.0f, 5.2f, 0.7f, 3.6f).texOffs(231, 15).addBox(-2.4f, 0.9f, -4.8f, 4.8f, 0.9f, 4.0f),
                PartPose.offset(0.0f, 0.0f, -3.8f));
        PartDefinition p80 = p79.addOrReplaceChild("jaw_r", CubeListBuilder.create().texOffs(37, 8).addBox(-0.95f, -0.95f, -3.6f, 1.9f, 1.9f, 4.0f),
                PartPose.offsetAndRotation(-2.9f, 0.7f, -2.0f, 0.0f, 0.12f, 0.0f));
        p80.addOrReplaceChild("jawt_r", CubeListBuilder.create().texOffs(49, 20).addBox(-0.6f, -0.6f, -3.4f, 1.2f, 1.2f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 0.1f, -3.3f, 0.0f, -0.75f, 0.0f));
        p79.addOrReplaceChild("eyeb_r", CubeListBuilder.create().texOffs(40, 25).addBox(-0.7f, -0.6f, -0.7f, 1.4f, 1.2f, 1.4f),
                PartPose.offset(-2.5f, -1.6f, -3.6f));
        PartDefinition p83 = p79.addOrReplaceChild("ant0_r", CubeListBuilder.create().texOffs(61, 8).addBox(-0.4f, -0.4f, -4.2f, 0.8f, 0.8f, 4.4f),
                PartPose.offsetAndRotation(-1.4f, -1.6f, -4.3f, -0.35f, 0.45f, 0.0f));
        PartDefinition p84 = p83.addOrReplaceChild("ant1_r", CubeListBuilder.create().texOffs(72, 8).addBox(-0.32f, -0.32f, -4.2f, 0.64f, 0.64f, 4.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -4.0f, 0.22f, 0.18f, 0.0f));
        p84.addOrReplaceChild("ant2_r", CubeListBuilder.create().texOffs(59, 20).addBox(-0.24f, -0.24f, -4.2f, 0.48f, 0.48f, 4.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -4.0f, 0.22f, 0.18f, 0.0f));
        PartDefinition p86 = p79.addOrReplaceChild("jaw_l", CubeListBuilder.create().texOffs(49, 8).addBox(-0.95f, -0.95f, -3.6f, 1.9f, 1.9f, 4.0f),
                PartPose.offsetAndRotation(2.9f, 0.7f, -2.0f, 0.0f, -0.12f, 0.0f));
        p86.addOrReplaceChild("jawt_l", CubeListBuilder.create().texOffs(69, 20).addBox(-0.6f, -0.6f, -3.4f, 1.2f, 1.2f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 0.1f, -3.3f, 0.0f, 0.75f, 0.0f));
        p79.addOrReplaceChild("eyeb_l", CubeListBuilder.create().texOffs(46, 25).addBox(-0.7f, -0.6f, -0.7f, 1.4f, 1.2f, 1.4f),
                PartPose.offset(2.5f, -1.6f, -3.6f));
        PartDefinition p89 = p79.addOrReplaceChild("ant0_l", CubeListBuilder.create().texOffs(83, 8).addBox(-0.4f, -0.4f, -4.2f, 0.8f, 0.8f, 4.4f),
                PartPose.offsetAndRotation(1.4f, -1.6f, -4.3f, -0.35f, -0.45f, 0.0f));
        PartDefinition p90 = p89.addOrReplaceChild("ant1_l", CubeListBuilder.create().texOffs(94, 8).addBox(-0.32f, -0.32f, -4.2f, 0.64f, 0.64f, 4.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -4.0f, 0.22f, -0.18f, 0.0f));
        p90.addOrReplaceChild("ant2_l", CubeListBuilder.create().texOffs(79, 20).addBox(-0.24f, -0.24f, -4.2f, 0.48f, 0.48f, 4.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -4.0f, 0.22f, -0.18f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
