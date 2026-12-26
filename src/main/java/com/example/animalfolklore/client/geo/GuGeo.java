package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** gu (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class GuGeo {
    private GuGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "jar=jar;jard=jar/jard;lid=jar/lid;lidd=jar/lid/lidd;ropej=jar/ropej;ropejd=jar/ropej/ropejd;ta0=jar/ta0;tal0=jar/ta0/tal0;ta1=jar/ta1;tal1=jar/ta1/tal1;ta2=jar/ta2;tal2=jar/ta2/tal2;ta3=jar/ta3;tal3=jar/ta3/tal3;knotj=jar/knotj;mid=mid;bk0=mid/bk0;lg_bk0_r=mid/bk0/lg_bk0_r;lg_bk0_rb=mid/bk0/lg_bk0_r/lg_bk0_rb;lg_bk0_rc=mid/bk0/lg_bk0_r/lg_bk0_rb/lg_bk0_rc;lg_bk0_l=mid/bk0/lg_bk0_l;lg_bk0_lb=mid/bk0/lg_bk0_l/lg_bk0_lb;lg_bk0_lc=mid/bk0/lg_bk0_l/lg_bk0_lb/lg_bk0_lc;bk1=mid/bk0/bk1;lg_bk1_r=mid/bk0/bk1/lg_bk1_r;lg_bk1_rb=mid/bk0/bk1/lg_bk1_r/lg_bk1_rb;lg_bk1_rc=mid/bk0/bk1/lg_bk1_r/lg_bk1_rb/lg_bk1_rc;lg_bk1_l=mid/bk0/bk1/lg_bk1_l;lg_bk1_lb=mid/bk0/bk1/lg_bk1_l/lg_bk1_lb;lg_bk1_lc=mid/bk0/bk1/lg_bk1_l/lg_bk1_lb/lg_bk1_lc;bk2=mid/bk0/bk1/bk2;lg_bk2_r=mid/bk0/bk1/bk2/lg_bk2_r;lg_bk2_rb=mid/bk0/bk1/bk2/lg_bk2_r/lg_bk2_rb;lg_bk2_rc=mid/bk0/bk1/bk2/lg_bk2_r/lg_bk2_rb/lg_bk2_rc;lg_bk2_l=mid/bk0/bk1/bk2/lg_bk2_l;lg_bk2_lb=mid/bk0/bk1/bk2/lg_bk2_l/lg_bk2_lb;lg_bk2_lc=mid/bk0/bk1/bk2/lg_bk2_l/lg_bk2_lb/lg_bk2_lc;bk3=mid/bk0/bk1/bk2/bk3;lg_bk3_r=mid/bk0/bk1/bk2/bk3/lg_bk3_r;lg_bk3_rb=mid/bk0/bk1/bk2/bk3/lg_bk3_r/lg_bk3_rb;lg_bk3_rc=mid/bk0/bk1/bk2/bk3/lg_bk3_r/lg_bk3_rb/lg_bk3_rc;lg_bk3_l=mid/bk0/bk1/bk2/bk3/lg_bk3_l;lg_bk3_lb=mid/bk0/bk1/bk2/bk3/lg_bk3_l/lg_bk3_lb;lg_bk3_lc=mid/bk0/bk1/bk2/bk3/lg_bk3_l/lg_bk3_lb/lg_bk3_lc;tl0=mid/bk0/bk1/bk2/bk3/tl0;tl1=mid/bk0/bk1/bk2/bk3/tl0/tl1;tl2=mid/bk0/bk1/bk2/bk3/tl0/tl1/tl2;tl3=mid/bk0/bk1/bk2/bk3/tl0/tl1/tl2/tl3;tl4=mid/bk0/bk1/bk2/bk3/tl0/tl1/tl2/tl3/tl4;telson=mid/bk0/bk1/bk2/bk3/tl0/tl1/tl2/tl3/tl4/telson;sting=mid/bk0/bk1/bk2/bk3/tl0/tl1/tl2/tl3/tl4/telson/sting;fr0=mid/fr0;lg_fr0_r=mid/fr0/lg_fr0_r;lg_fr0_rb=mid/fr0/lg_fr0_r/lg_fr0_rb;lg_fr0_rc=mid/fr0/lg_fr0_r/lg_fr0_rb/lg_fr0_rc;lg_fr0_l=mid/fr0/lg_fr0_l;lg_fr0_lb=mid/fr0/lg_fr0_l/lg_fr0_lb;lg_fr0_lc=mid/fr0/lg_fr0_l/lg_fr0_lb/lg_fr0_lc;fr1=mid/fr0/fr1;fr2=mid/fr0/fr1/fr2;head=mid/fr0/fr1/fr2/head;jaw_r=mid/fr0/fr1/fr2/head/jaw_r;jawt_r=mid/fr0/fr1/fr2/head/jaw_r/jawt_r;ant0_r=mid/fr0/fr1/fr2/head/ant0_r;ant1_r=mid/fr0/fr1/fr2/head/ant0_r/ant1_r;arm_r=mid/fr0/fr1/arm_r;fore_r=mid/fr0/fr1/arm_r/fore_r;claw_r=mid/fr0/fr1/arm_r/fore_r/claw_r;nip_r=mid/fr0/fr1/arm_r/fore_r/claw_r/nip_r;wing_r=mid/bk0/wing_r;jaw_l=mid/fr0/fr1/fr2/head/jaw_l;jawt_l=mid/fr0/fr1/fr2/head/jaw_l/jawt_l;ant0_l=mid/fr0/fr1/fr2/head/ant0_l;ant1_l=mid/fr0/fr1/fr2/head/ant0_l/ant1_l;arm_l=mid/fr0/fr1/arm_l;fore_l=mid/fr0/fr1/arm_l/fore_l;claw_l=mid/fr0/fr1/arm_l/fore_l/claw_l;nip_l=mid/fr0/fr1/arm_l/fore_l/claw_l/nip_l;wing_l=mid/bk0/wing_l";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("jar", CubeListBuilder.create().texOffs(90, 110).addBox(-5.0f, -1.2f, -2.071f, 10.0f, 1.2f, 4.142f).texOffs(30, 52).addBox(-2.071f, -1.199f, -5.0f, 4.142f, 1.2f, 10.0f).texOffs(162, 85).addBox(-6.6f, -3.6f, -2.7337f, 13.2f, 2.4f, 5.4674f).texOffs(122, 19).addBox(-2.7337f, -3.599f, -6.6f, 5.4674f, 2.4f, 13.2f).texOffs(0, 75).addBox(-7.7f, -6.6f, -3.1893f, 15.4f, 3.0f, 6.3787f).texOffs(182, 0).addBox(-3.1893f, -6.599f, -7.7f, 6.3787f, 3.0f, 15.4f).texOffs(70, 64).addBox(-8.0f, -9.6f, -3.3136f, 16.0f, 3.0f, 6.6272f).texOffs(0, 0).addBox(-3.3136f, -9.599f, -8.0f, 6.6272f, 3.0f, 16.0f).texOffs(162, 64).addBox(-7.8f, -12.2f, -3.2308f, 15.6f, 2.6f, 6.4615f).texOffs(92, 0).addBox(-3.2308f, -12.199f, -7.8f, 6.4615f, 2.6f, 15.6f).texOffs(84, 85).addBox(-6.8f, -14.2f, -2.8166f, 13.6f, 2.0f, 5.6331f).texOffs(44, 19).addBox(-2.8166f, -14.199f, -6.8f, 5.6331f, 2.0f, 13.6f).texOffs(158, 102).addBox(-5.4f, -15.4f, -2.2367f, 10.8f, 1.2f, 4.4734f).texOffs(101, 38).addBox(-2.2367f, -15.399f, -5.4f, 4.4734f, 1.2f, 10.8f).texOffs(148, 110).addBox(-4.4f, -16.8f, -1.8225f, 8.8f, 1.4f, 3.645f).texOffs(167, 52).addBox(-1.8225f, -16.799f, -4.4f, 3.645f, 1.4f, 8.8f).texOffs(220, 102).addBox(-5.3f, -18.0f, -2.1953f, 10.6f, 1.2f, 4.3905f).texOffs(163, 38).addBox(-2.1953f, -17.999f, -5.3f, 4.3905f, 1.2f, 10.6f),
                PartPose.offset(0.0f, 24.0f, 0.0f));
        p0.addOrReplaceChild("jard", CubeListBuilder.create().texOffs(119, 110).addBox(-5.0f, -1.2f, -2.071f, 10.0f, 1.2f, 4.142f).texOffs(59, 52).addBox(-2.071f, -1.199f, -5.0f, 4.142f, 1.2f, 10.0f).texOffs(200, 85).addBox(-6.6f, -3.6f, -2.7337f, 13.2f, 2.4f, 5.4674f).texOffs(160, 19).addBox(-2.7337f, -3.599f, -6.6f, 5.4674f, 2.4f, 13.2f).texOffs(44, 75).addBox(-7.7f, -6.6f, -3.1893f, 15.4f, 3.0f, 6.3787f).texOffs(0, 19).addBox(-3.1893f, -6.599f, -7.7f, 6.3787f, 3.0f, 15.4f).texOffs(116, 64).addBox(-8.0f, -9.6f, -3.3136f, 16.0f, 3.0f, 6.6272f).texOffs(46, 0).addBox(-3.3136f, -9.599f, -8.0f, 6.6272f, 3.0f, 16.0f).texOffs(207, 64).addBox(-7.8f, -12.2f, -3.2308f, 15.6f, 2.6f, 6.4615f).texOffs(137, 0).addBox(-3.2308f, -12.199f, -7.8f, 6.4615f, 2.6f, 15.6f).texOffs(123, 85).addBox(-6.8f, -14.2f, -2.8166f, 13.6f, 2.0f, 5.6331f).texOffs(83, 19).addBox(-2.8166f, -14.199f, -6.8f, 5.6331f, 2.0f, 13.6f).texOffs(189, 102).addBox(-5.4f, -15.4f, -2.2367f, 10.8f, 1.2f, 4.4734f).texOffs(132, 38).addBox(-2.2367f, -15.399f, -5.4f, 4.4734f, 1.2f, 10.8f).texOffs(173, 110).addBox(-4.4f, -16.8f, -1.8225f, 8.8f, 1.4f, 3.645f).texOffs(192, 52).addBox(-1.8225f, -16.799f, -4.4f, 3.645f, 1.4f, 8.8f).texOffs(0, 110).addBox(-5.3f, -18.0f, -2.1953f, 10.6f, 1.2f, 4.3905f).texOffs(193, 38).addBox(-2.1953f, -17.999f, -5.3f, 4.3905f, 1.2f, 10.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 0.7854f, 0.0f));
        PartDefinition p2 = p0.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 94).addBox(-5.75f, -2.4f, -2.3817f, 11.5f, 2.4f, 4.7633f).texOffs(198, 19).addBox(-2.3817f, -2.399f, -5.75f, 4.7633f, 2.4f, 11.5f).texOffs(30, 110).addBox(-5.3f, -3.5f, -2.1953f, 10.6f, 1.1f, 4.3905f).texOffs(223, 38).addBox(-2.1953f, -3.499f, -5.3f, 4.3905f, 1.1f, 10.6f).texOffs(22, 116).addBox(-4.3f, -4.4f, -1.7811f, 8.6f, 0.9f, 3.5621f).texOffs(88, 75).addBox(-1.7811f, -4.399f, -4.3f, 3.5621f, 0.9f, 8.6f).texOffs(108, 122).addBox(-2.6f, -4.9f, -1.0769f, 5.2f, 0.5f, 2.1538f).texOffs(198, 110).addBox(-1.0769f, -4.899f, -2.6f, 2.1538f, 0.5f, 5.2f),
                PartPose.offset(0.0f, -15.5f, 0.0f));
        p2.addOrReplaceChild("lidd", CubeListBuilder.create().texOffs(33, 94).addBox(-5.75f, -2.4f, -2.3817f, 11.5f, 2.4f, 4.7633f).texOffs(0, 38).addBox(-2.3817f, -2.399f, -5.75f, 4.7633f, 2.4f, 11.5f).texOffs(60, 110).addBox(-5.3f, -3.5f, -2.1953f, 10.6f, 1.1f, 4.3905f).texOffs(0, 52).addBox(-2.1953f, -3.499f, -5.3f, 4.3905f, 1.1f, 10.6f).texOffs(47, 116).addBox(-4.3f, -4.4f, -1.7811f, 8.6f, 0.9f, 3.5621f).texOffs(113, 75).addBox(-1.7811f, -4.399f, -4.3f, 3.5621f, 0.9f, 8.6f).texOffs(123, 122).addBox(-2.6f, -4.9f, -1.0769f, 5.2f, 0.5f, 2.1538f).texOffs(213, 110).addBox(-1.0769f, -4.899f, -2.6f, 2.1538f, 0.5f, 5.2f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 0.7854f, 0.0f));
        PartDefinition p4 = p0.addOrReplaceChild("ropej", CubeListBuilder.create().texOffs(90, 102).addBox(-5.95f, -0.9f, -2.4645f, 11.9f, 0.9f, 4.929f).texOffs(33, 38).addBox(-2.4645f, -0.899f, -5.95f, 4.929f, 0.9f, 11.9f),
                PartPose.offset(0.0f, -16.6f, 0.0f));
        p4.addOrReplaceChild("ropejd", CubeListBuilder.create().texOffs(124, 102).addBox(-5.95f, -0.9f, -2.4645f, 11.9f, 0.9f, 4.929f).texOffs(67, 38).addBox(-2.4645f, -0.899f, -5.95f, 4.929f, 0.9f, 11.9f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 0.7854f, 0.0f));
        PartDefinition p6 = p0.addOrReplaceChild("ta0", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 0.12f, 0.0f));
        p6.addOrReplaceChild("tal0", CubeListBuilder.create().texOffs(0, 102).addBox(-1.6f, 0.0f, -0.1f, 3.2f, 7.4f, 0.12f),
                PartPose.offsetAndRotation(0.3f, -14.3f, -6.0f, -0.42f, 0.0f, 0.05f));
        PartDefinition p8 = p0.addOrReplaceChild("ta1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 1.4508f, 0.0f));
        p8.addOrReplaceChild("tal1", CubeListBuilder.create().texOffs(7, 102).addBox(-1.6f, 0.0f, -0.1f, 3.2f, 7.4f, 0.12f),
                PartPose.offsetAndRotation(-0.3f, -14.3f, -6.0f, -0.42f, 0.0f, -0.05f));
        PartDefinition p10 = p0.addOrReplaceChild("ta2", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 3.2616f, 0.0f));
        p10.addOrReplaceChild("tal2", CubeListBuilder.create().texOffs(14, 102).addBox(-1.6f, 0.0f, -0.1f, 3.2f, 7.4f, 0.12f),
                PartPose.offsetAndRotation(0.3f, -14.3f, -6.0f, -0.42f, 0.0f, 0.05f));
        PartDefinition p12 = p0.addOrReplaceChild("ta3", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 4.5924f, 0.0f));
        p12.addOrReplaceChild("tal3", CubeListBuilder.create().texOffs(21, 102).addBox(-1.6f, 0.0f, -0.1f, 3.2f, 7.4f, 0.12f),
                PartPose.offsetAndRotation(-0.3f, -14.3f, -6.0f, -0.42f, 0.0f, -0.05f));
        p0.addOrReplaceChild("knotj", CubeListBuilder.create().texOffs(9, 127).addBox(-1.0f, -0.8f, -0.6f, 2.0f, 1.8f, 1.2f).texOffs(38, 122).addBox(-0.8f, 0.6f, -0.3f, 0.5f, 4.6f, 0.4f).texOffs(106, 122).addBox(0.3f, 0.6f, -0.3f, 0.5f, 3.6f, 0.4f),
                PartPose.offsetAndRotation(4.6f, -17.0f, -3.8f, 0.0f, -0.9f, 0.1f));
        PartDefinition p15 = root.addOrReplaceChild("mid", CubeListBuilder.create(),
                PartPose.offset(0.0f, 19.4f, 1.0f));
        PartDefinition p16 = p15.addOrReplaceChild("bk0", CubeListBuilder.create().texOffs(88, 52).addBox(-4.7f, -4.0f, 0.0f, 9.4f, 8.0f, 3.8f).texOffs(72, 116).addBox(-3.7f, -4.9f, 0.3f, 7.4f, 1.4f, 3.2f).texOffs(39, 85).addBox(-5.5f, -2.6f, 0.4f, 11.0f, 5.2f, 3.0f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        PartDefinition p17 = p16.addOrReplaceChild("lg_bk0_r", CubeListBuilder.create().texOffs(172, 122).addBox(-3.4f, -0.55f, -0.55f, 3.4f, 1.1f, 1.1f),
                PartPose.offsetAndRotation(-5.0f, 2.2f, 1.9f, 0.0f, 0.0f, 0.35f));
        PartDefinition p18 = p17.addOrReplaceChild("lg_bk0_rb", CubeListBuilder.create().texOffs(26, 127).addBox(-3.9f, -0.429f, -0.429f, 3.9f, 0.858f, 0.858f),
                PartPose.offsetAndRotation(-3.2f, 0.0f, 0.0f, 0.0f, 0.0f, -1.25f));
        p18.addOrReplaceChild("lg_bk0_rc", CubeListBuilder.create().texOffs(126, 127).addBox(-1.6f, -0.3025f, -0.3025f, 1.6f, 0.605f, 0.605f),
                PartPose.offsetAndRotation(-3.7f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p20 = p16.addOrReplaceChild("lg_bk0_l", CubeListBuilder.create().texOffs(181, 122).addBox(0.0f, -0.55f, -0.55f, 3.4f, 1.1f, 1.1f),
                PartPose.offsetAndRotation(5.0f, 2.2f, 1.9f, 0.0f, 0.0f, -0.35f));
        PartDefinition p21 = p20.addOrReplaceChild("lg_bk0_lb", CubeListBuilder.create().texOffs(36, 127).addBox(0.0f, -0.429f, -0.429f, 3.9f, 0.858f, 0.858f),
                PartPose.offsetAndRotation(3.2f, 0.0f, 0.0f, 0.0f, 0.0f, 1.25f));
        p21.addOrReplaceChild("lg_bk0_lc", CubeListBuilder.create().texOffs(131, 127).addBox(0.0f, -0.3025f, -0.3025f, 1.6f, 0.605f, 0.605f),
                PartPose.offsetAndRotation(3.7f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p23 = p16.addOrReplaceChild("bk1", CubeListBuilder.create().texOffs(115, 52).addBox(-4.6f, -3.9f, 0.0f, 9.2f, 7.8f, 3.8f).texOffs(94, 116).addBox(-3.6f, -4.8f, 0.3f, 7.2f, 1.4f, 3.2f).texOffs(66, 94).addBox(-5.4f, -2.5f, 0.4f, 10.8f, 5.0f, 3.0f),
                PartPose.offset(0.0f, 0.15f, 3.5f));
        PartDefinition p24 = p23.addOrReplaceChild("lg_bk1_r", CubeListBuilder.create().texOffs(190, 122).addBox(-3.4f, -0.55f, -0.55f, 3.4f, 1.1f, 1.1f),
                PartPose.offsetAndRotation(-4.9f, 2.1f, 1.9f, 0.0f, 0.0f, 0.35f));
        PartDefinition p25 = p24.addOrReplaceChild("lg_bk1_rb", CubeListBuilder.create().texOffs(46, 127).addBox(-3.9f, -0.429f, -0.429f, 3.9f, 0.858f, 0.858f),
                PartPose.offsetAndRotation(-3.2f, 0.0f, 0.0f, 0.0f, 0.0f, -1.25f));
        p25.addOrReplaceChild("lg_bk1_rc", CubeListBuilder.create().texOffs(136, 127).addBox(-1.6f, -0.3025f, -0.3025f, 1.6f, 0.605f, 0.605f),
                PartPose.offsetAndRotation(-3.7f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p27 = p23.addOrReplaceChild("lg_bk1_l", CubeListBuilder.create().texOffs(199, 122).addBox(0.0f, -0.55f, -0.55f, 3.4f, 1.1f, 1.1f),
                PartPose.offsetAndRotation(4.9f, 2.1f, 1.9f, 0.0f, 0.0f, -0.35f));
        PartDefinition p28 = p27.addOrReplaceChild("lg_bk1_lb", CubeListBuilder.create().texOffs(56, 127).addBox(0.0f, -0.429f, -0.429f, 3.9f, 0.858f, 0.858f),
                PartPose.offsetAndRotation(3.2f, 0.0f, 0.0f, 0.0f, 0.0f, 1.25f));
        p28.addOrReplaceChild("lg_bk1_lc", CubeListBuilder.create().texOffs(141, 127).addBox(0.0f, -0.3025f, -0.3025f, 1.6f, 0.605f, 0.605f),
                PartPose.offsetAndRotation(3.7f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p30 = p23.addOrReplaceChild("bk2", CubeListBuilder.create().texOffs(217, 52).addBox(-4.2f, -3.6f, 0.0f, 8.4f, 7.2f, 3.8f).texOffs(136, 116).addBox(-3.2f, -4.5f, 0.3f, 6.4f, 1.4f, 3.2f).texOffs(122, 94).addBox(-5.0f, -2.2f, 0.4f, 10.0f, 4.4f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 0.15f, 3.5f, -0.04f, 0.0f, 0.0f));
        PartDefinition p31 = p30.addOrReplaceChild("lg_bk2_r", CubeListBuilder.create().texOffs(208, 122).addBox(-3.4f, -0.55f, -0.55f, 3.4f, 1.1f, 1.1f),
                PartPose.offsetAndRotation(-4.5f, 1.8f, 1.9f, 0.0f, 0.0f, 0.35f));
        PartDefinition p32 = p31.addOrReplaceChild("lg_bk2_rb", CubeListBuilder.create().texOffs(66, 127).addBox(-3.9f, -0.429f, -0.429f, 3.9f, 0.858f, 0.858f),
                PartPose.offsetAndRotation(-3.2f, 0.0f, 0.0f, 0.0f, 0.0f, -1.25f));
        p32.addOrReplaceChild("lg_bk2_rc", CubeListBuilder.create().texOffs(146, 127).addBox(-1.6f, -0.3025f, -0.3025f, 1.6f, 0.605f, 0.605f),
                PartPose.offsetAndRotation(-3.7f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p34 = p30.addOrReplaceChild("lg_bk2_l", CubeListBuilder.create().texOffs(217, 122).addBox(0.0f, -0.55f, -0.55f, 3.4f, 1.1f, 1.1f),
                PartPose.offsetAndRotation(4.5f, 1.8f, 1.9f, 0.0f, 0.0f, -0.35f));
        PartDefinition p35 = p34.addOrReplaceChild("lg_bk2_lb", CubeListBuilder.create().texOffs(76, 127).addBox(0.0f, -0.429f, -0.429f, 3.9f, 0.858f, 0.858f),
                PartPose.offsetAndRotation(3.2f, 0.0f, 0.0f, 0.0f, 0.0f, 1.25f));
        p35.addOrReplaceChild("lg_bk2_lc", CubeListBuilder.create().texOffs(151, 127).addBox(0.0f, -0.3025f, -0.3025f, 1.6f, 0.605f, 0.605f),
                PartPose.offsetAndRotation(3.7f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p37 = p30.addOrReplaceChild("bk3", CubeListBuilder.create().texOffs(138, 75).addBox(-3.5f, -3.0f, 0.0f, 7.0f, 6.0f, 3.8f).texOffs(194, 116).addBox(-2.5f, -3.9f, 0.3f, 5.0f, 1.4f, 3.2f).texOffs(28, 102).addBox(-4.3f, -1.6f, 0.4f, 8.6f, 3.2f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 0.15f, 3.5f, -0.04f, 0.0f, 0.0f));
        PartDefinition p38 = p37.addOrReplaceChild("lg_bk3_r", CubeListBuilder.create().texOffs(226, 122).addBox(-3.4f, -0.55f, -0.55f, 3.4f, 1.1f, 1.1f),
                PartPose.offsetAndRotation(-3.8f, 1.2f, 1.9f, 0.0f, 0.0f, 0.35f));
        PartDefinition p39 = p38.addOrReplaceChild("lg_bk3_rb", CubeListBuilder.create().texOffs(86, 127).addBox(-3.9f, -0.429f, -0.429f, 3.9f, 0.858f, 0.858f),
                PartPose.offsetAndRotation(-3.2f, 0.0f, 0.0f, 0.0f, 0.0f, -1.25f));
        p39.addOrReplaceChild("lg_bk3_rc", CubeListBuilder.create().texOffs(156, 127).addBox(-1.6f, -0.3025f, -0.3025f, 1.6f, 0.605f, 0.605f),
                PartPose.offsetAndRotation(-3.7f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p41 = p37.addOrReplaceChild("lg_bk3_l", CubeListBuilder.create().texOffs(235, 122).addBox(0.0f, -0.55f, -0.55f, 3.4f, 1.1f, 1.1f),
                PartPose.offsetAndRotation(3.8f, 1.2f, 1.9f, 0.0f, 0.0f, -0.35f));
        PartDefinition p42 = p41.addOrReplaceChild("lg_bk3_lb", CubeListBuilder.create().texOffs(96, 127).addBox(0.0f, -0.429f, -0.429f, 3.9f, 0.858f, 0.858f),
                PartPose.offsetAndRotation(3.2f, 0.0f, 0.0f, 0.0f, 0.0f, 1.25f));
        p42.addOrReplaceChild("lg_bk3_lc", CubeListBuilder.create().texOffs(161, 127).addBox(0.0f, -0.3025f, -0.3025f, 1.6f, 0.605f, 0.605f),
                PartPose.offsetAndRotation(3.7f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p44 = p37.addOrReplaceChild("tl0", CubeListBuilder.create().texOffs(160, 75).addBox(-2.5f, -2.5f, 0.0f, 5.0f, 5.0f, 4.1f),
                PartPose.offsetAndRotation(0.0f, 0.15f, 3.5f, 0.05f, 0.0f, 0.0f));
        PartDefinition p45 = p44.addOrReplaceChild("tl1", CubeListBuilder.create().texOffs(67, 85).addBox(-2.1f, -2.1f, 0.0f, 4.2f, 4.2f, 4.1f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.7f, 0.35f, 0.0f, 0.0f));
        PartDefinition p46 = p45.addOrReplaceChild("tl2", CubeListBuilder.create().texOffs(174, 94).addBox(-1.75f, -1.75f, 0.0f, 3.5f, 3.5f, 4.1f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.7f, 0.6f, 0.0f, 0.0f));
        PartDefinition p47 = p46.addOrReplaceChild("tl3", CubeListBuilder.create().texOffs(238, 94).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 4.1f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.7f, 0.7f, 0.0f, 0.0f));
        PartDefinition p48 = p47.addOrReplaceChild("tl4", CubeListBuilder.create().texOffs(76, 102).addBox(-1.35f, -1.35f, 0.0f, 2.7f, 2.7f, 4.1f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.7f, 0.7f, 0.0f, 0.0f));
        PartDefinition p49 = p48.addOrReplaceChild("telson", CubeListBuilder.create().texOffs(190, 94).addBox(-1.9f, -2.0f, 0.0f, 3.8f, 3.9f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.6f, 0.6f, 0.0f, 0.0f));
        p49.addOrReplaceChild("sting", CubeListBuilder.create().texOffs(92, 122).addBox(-0.6f, -0.6f, 0.0f, 1.2f, 1.2f, 2.2f).texOffs(99, 122).addBox(-0.35f, -0.45f, 2.0f, 0.7f, 0.8f, 2.8f),
                PartPose.offsetAndRotation(0.0f, -0.5f, 3.6f, 0.5f, 0.0f, 0.0f));
        PartDefinition p51 = p15.addOrReplaceChild("fr0", CubeListBuilder.create().texOffs(141, 52).addBox(-4.6f, -3.9f, -3.8f, 9.2f, 7.8f, 3.8f).texOffs(115, 116).addBox(-3.6f, -4.8f, -3.5f, 7.2f, 1.4f, 3.2f).texOffs(94, 94).addBox(-5.4f, -2.5f, -3.4f, 10.8f, 5.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.2f, -0.4f, 0.0f, 0.0f));
        PartDefinition p52 = p51.addOrReplaceChild("lg_fr0_r", CubeListBuilder.create().texOffs(244, 122).addBox(-3.4f, -0.55f, -0.55f, 3.4f, 1.1f, 1.1f),
                PartPose.offsetAndRotation(-4.9f, 2.1f, -1.9f, 0.0f, 0.0f, 0.35f));
        PartDefinition p53 = p52.addOrReplaceChild("lg_fr0_rb", CubeListBuilder.create().texOffs(106, 127).addBox(-3.9f, -0.429f, -0.429f, 3.9f, 0.858f, 0.858f),
                PartPose.offsetAndRotation(-3.2f, 0.0f, 0.0f, 0.0f, 0.0f, -1.25f));
        p53.addOrReplaceChild("lg_fr0_rc", CubeListBuilder.create().texOffs(166, 127).addBox(-1.6f, -0.3025f, -0.3025f, 1.6f, 0.605f, 0.605f),
                PartPose.offsetAndRotation(-3.7f, 0.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p55 = p51.addOrReplaceChild("lg_fr0_l", CubeListBuilder.create().texOffs(0, 127).addBox(0.0f, -0.55f, -0.55f, 3.4f, 1.1f, 1.1f),
                PartPose.offsetAndRotation(4.9f, 2.1f, -1.9f, 0.0f, 0.0f, -0.35f));
        PartDefinition p56 = p55.addOrReplaceChild("lg_fr0_lb", CubeListBuilder.create().texOffs(116, 127).addBox(0.0f, -0.429f, -0.429f, 3.9f, 0.858f, 0.858f),
                PartPose.offsetAndRotation(3.2f, 0.0f, 0.0f, 0.0f, 0.0f, 1.25f));
        p56.addOrReplaceChild("lg_fr0_lc", CubeListBuilder.create().texOffs(171, 127).addBox(0.0f, -0.3025f, -0.3025f, 1.6f, 0.605f, 0.605f),
                PartPose.offsetAndRotation(3.7f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p58 = p51.addOrReplaceChild("fr1", CubeListBuilder.create().texOffs(0, 64).addBox(-4.2f, -3.6f, -3.8f, 8.4f, 7.2f, 3.8f).texOffs(156, 116).addBox(-3.2f, -4.5f, -3.5f, 6.4f, 1.4f, 3.2f).texOffs(148, 94).addBox(-5.0f, -2.2f, -3.4f, 10.0f, 4.4f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -3.5f, -0.5f, 0.0f, 0.0f));
        PartDefinition p59 = p58.addOrReplaceChild("fr2", CubeListBuilder.create().texOffs(25, 64).addBox(-3.7f, -3.3f, -3.8f, 7.4f, 6.6f, 3.8f).texOffs(176, 116).addBox(-2.7f, -4.2f, -3.5f, 5.4f, 1.4f, 3.2f).texOffs(52, 102).addBox(-4.5f, -1.9f, -3.4f, 9.0f, 3.8f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -3.5f, 0.1f, 0.0f, 0.0f));
        PartDefinition p60 = p59.addOrReplaceChild("head", CubeListBuilder.create().texOffs(48, 64).addBox(-3.0f, -2.8f, -4.2f, 6.0f, 5.6f, 4.6f).texOffs(211, 116).addBox(-2.2f, -3.4f, -3.4f, 4.4f, 1.0f, 3.4f).texOffs(162, 122).addBox(-1.6f, 1.6f, -4.7f, 3.2f, 1.6f, 1.4f).texOffs(16, 127).addBox(-1.65f, -1.5f, -4.55f, 1.4f, 1.4f, 0.8f).texOffs(21, 127).addBox(0.25f, -1.5f, -4.55f, 1.4f, 1.4f, 0.8f).texOffs(176, 127).addBox(-2.65f, -1.65f, -4.55f, 0.9f, 0.9f, 0.8f).texOffs(180, 127).addBox(1.75f, -1.65f, -4.55f, 0.9f, 0.9f, 0.8f).texOffs(184, 127).addBox(-1.0f, -2.35f, -4.55f, 0.7f, 0.7f, 0.8f).texOffs(187, 127).addBox(0.3f, -2.35f, -4.55f, 0.7f, 0.7f, 0.8f).texOffs(190, 127).addBox(-1.9f, -2.5f, -4.55f, 0.6f, 0.6f, 0.8f).texOffs(193, 127).addBox(1.3f, -2.5f, -4.55f, 0.6f, 0.6f, 0.8f),
                PartPose.offsetAndRotation(0.0f, 0.4f, -3.4f, 0.62f, 0.0f, 0.0f));
        PartDefinition p61 = p60.addOrReplaceChild("jaw_r", CubeListBuilder.create().texOffs(0, 122).addBox(-0.8f, -0.8f, -3.0f, 1.6f, 1.6f, 3.4f),
                PartPose.offsetAndRotation(-2.5f, 1.6f, -2.6f, 0.1f, 0.1f, 0.0f));
        p61.addOrReplaceChild("jawt_r", CubeListBuilder.create().texOffs(20, 122).addBox(-0.5f, -0.5f, -3.0f, 1.0f, 1.0f, 3.2f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.7f, 0.0f, -0.8f, 0.0f));
        PartDefinition p63 = p60.addOrReplaceChild("ant0_r", CubeListBuilder.create().texOffs(228, 110).addBox(-0.35f, -0.35f, -4.4f, 0.7f, 0.7f, 4.6f),
                PartPose.offsetAndRotation(-1.3f, -2.8f, -3.0f, -0.7f, 0.5f, 0.0f));
        p63.addOrReplaceChild("ant1_r", CubeListBuilder.create().texOffs(239, 110).addBox(-0.35f, -0.35f, -4.4f, 0.7f, 0.7f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -4.2f, 0.5f, 0.2f, 0.0f));
        PartDefinition p65 = p58.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(40, 122).addBox(-4.8f, -0.95f, -0.95f, 4.8f, 1.9f, 1.9f),
                PartPose.offsetAndRotation(-4.2f, 0.8f, -2.0f, 0.5f, -0.75f, 0.0f));
        PartDefinition p66 = p65.addOrReplaceChild("fore_r", CubeListBuilder.create().texOffs(227, 116).addBox(-3.8f, -1.15f, -1.15f, 3.8f, 2.3f, 2.3f),
                PartPose.offsetAndRotation(-4.6f, 0.0f, 0.0f, 0.0f, -0.85f, 0.0f));
        PartDefinition p67 = p66.addOrReplaceChild("claw_r", CubeListBuilder.create().texOffs(206, 94).addBox(-4.0f, -1.7f, -1.9f, 4.0f, 3.4f, 3.8f).texOffs(68, 122).addBox(-8.2f, -0.85f, -1.8f, 4.6f, 1.7f, 1.4f),
                PartPose.offsetAndRotation(-3.6f, 0.0f, 0.0f, 0.0f, 0.3f, 0.0f));
        p67.addOrReplaceChild("nip_r", CubeListBuilder.create().texOffs(138, 122).addBox(-4.4f, -0.75f, -0.6f, 4.4f, 1.5f, 1.3f),
                PartPose.offsetAndRotation(-3.6f, 0.0f, 1.2f, 0.0f, 0.16f, 0.0f));
        p16.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(179, 75).addBox(-11.0f, -0.05f, -3.4f, 11.0f, 0.1f, 8.4f),
                PartPose.offsetAndRotation(-2.6f, -4.6f, 0.0f, 0.25f, 0.55f, 0.45f));
        PartDefinition p70 = p60.addOrReplaceChild("jaw_l", CubeListBuilder.create().texOffs(10, 122).addBox(-0.8f, -0.8f, -3.0f, 1.6f, 1.6f, 3.4f),
                PartPose.offsetAndRotation(2.5f, 1.6f, -2.6f, 0.1f, -0.1f, 0.0f));
        p70.addOrReplaceChild("jawt_l", CubeListBuilder.create().texOffs(29, 122).addBox(-0.5f, -0.5f, -3.0f, 1.0f, 1.0f, 3.2f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.7f, 0.0f, 0.8f, 0.0f));
        PartDefinition p72 = p60.addOrReplaceChild("ant0_l", CubeListBuilder.create().texOffs(0, 116).addBox(-0.35f, -0.35f, -4.4f, 0.7f, 0.7f, 4.6f),
                PartPose.offsetAndRotation(1.3f, -2.8f, -3.0f, -0.7f, -0.5f, 0.0f));
        p72.addOrReplaceChild("ant1_l", CubeListBuilder.create().texOffs(11, 116).addBox(-0.35f, -0.35f, -4.4f, 0.7f, 0.7f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -4.2f, 0.5f, -0.2f, 0.0f));
        PartDefinition p74 = p58.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(54, 122).addBox(0.0f, -0.95f, -0.95f, 4.8f, 1.9f, 1.9f),
                PartPose.offsetAndRotation(4.2f, 0.8f, -2.0f, 0.5f, 0.75f, 0.0f));
        PartDefinition p75 = p74.addOrReplaceChild("fore_l", CubeListBuilder.create().texOffs(240, 116).addBox(0.0f, -1.15f, -1.15f, 3.8f, 2.3f, 2.3f),
                PartPose.offsetAndRotation(4.6f, 0.0f, 0.0f, 0.0f, 0.85f, 0.0f));
        PartDefinition p76 = p75.addOrReplaceChild("claw_l", CubeListBuilder.create().texOffs(222, 94).addBox(0.0f, -1.7f, -1.9f, 4.0f, 3.4f, 3.8f).texOffs(80, 122).addBox(3.6f, -0.85f, -1.8f, 4.6f, 1.7f, 1.4f),
                PartPose.offsetAndRotation(3.6f, 0.0f, 0.0f, 0.0f, -0.3f, 0.0f));
        p76.addOrReplaceChild("nip_l", CubeListBuilder.create().texOffs(150, 122).addBox(0.0f, -0.75f, -0.6f, 4.4f, 1.5f, 1.3f),
                PartPose.offsetAndRotation(3.6f, 0.0f, 1.2f, 0.0f, -0.16f, 0.0f));
        p16.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(0, 85).addBox(0.0f, -0.05f, -3.4f, 11.0f, 0.1f, 8.4f),
                PartPose.offsetAndRotation(2.6f, -4.6f, 0.0f, 0.25f, -0.55f, -0.45f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
