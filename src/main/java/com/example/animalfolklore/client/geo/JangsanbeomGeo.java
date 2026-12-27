package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** jangsanbeom (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class JangsanbeomGeo {
    private JangsanbeomGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;furr0=body/furr0;furtr0=body/furr0/furtr0;furr1=body/furr1;furtr1=body/furr1/furtr1;furr2=body/furr2;furtr2=body/furr2/furtr2;furl0=body/furl0;furtl0=body/furl0/furtl0;furl1=body/furl1;furtl1=body/furl1/furtl1;furl2=body/furl2;furtl2=body/furl2/furtl2;ridge=body/ridge;rumph=body/rumph;neck=body/neck;nfur_r=body/neck/nfur_r;nfur_l=body/neck/nfur_l;head=body/neck/head;jaw=body/neck/head/jaw;mop=body/neck/head/mop;bang_r=body/neck/head/bang_r;hside_r=body/neck/head/hside_r;bang_l=body/neck/head/bang_l;hside_l=body/neck/head/hside_l;wisp=body/neck/head/wisp;leg0=leg0;low0=leg0/low0;foot0=leg0/low0/foot0;leg1=leg1;low1=leg1/low1;foot1=leg1/low1/foot1;leg2=leg2;low2=leg2/low2;foot2=leg2/low2/foot2;leg3=leg3;low3=leg3/low3;foot3=leg3/low3/foot3;tail0=body/tail0;tail1=body/tail0/tail1;tail2=body/tail0/tail1/tail2";

    /** 앞·뒤 발의 {발 높이, 발이 놓이는 앞뒤 자리}. */
    public static final float[] RIG = {1.6f, -0.6f, 2.0f, 0.8f};

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(67, 0).addBox(-3.2f, -3.2f, -7.0f, 6.4f, 6.4f, 7.2f).texOffs(117, 0).addBox(-2.8f, -2.8f, 0.0f, 5.6f, 5.8f, 7.0f),
                PartPose.offset(0.0f, 11.6f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("furr0", CubeListBuilder.create().texOffs(143, 0).addBox(-0.6f, 0.0f, -2.5f, 1.2f, 6.2f, 5.0f),
                PartPose.offsetAndRotation(-2.9f, -3.0f, -4.4f, 0.0f, 0.0f, 0.16f));
        p1.addOrReplaceChild("furtr0", CubeListBuilder.create().texOffs(116, 16).addBox(-0.5f, 0.0f, -2.4f, 1.0f, 6.0f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 6.0f, 0.0f, 0.0f, 0.0f, -0.08f));
        PartDefinition p3 = p0.addOrReplaceChild("furr1", CubeListBuilder.create().texOffs(156, 0).addBox(-0.6f, 0.0f, -2.5f, 1.2f, 6.2f, 5.0f),
                PartPose.offsetAndRotation(-2.9f, -3.0f, 0.2f, 0.0f, 0.0f, 0.16f));
        p3.addOrReplaceChild("furtr1", CubeListBuilder.create().texOffs(128, 16).addBox(-0.5f, 0.0f, -2.4f, 1.0f, 6.0f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 6.0f, 0.0f, 0.0f, 0.0f, -0.08f));
        PartDefinition p5 = p0.addOrReplaceChild("furr2", CubeListBuilder.create().texOffs(169, 0).addBox(-0.6f, 0.0f, -2.5f, 1.2f, 6.2f, 5.0f),
                PartPose.offsetAndRotation(-2.9f, -3.0f, 5.0f, 0.0f, 0.0f, 0.16f));
        p5.addOrReplaceChild("furtr2", CubeListBuilder.create().texOffs(140, 16).addBox(-0.5f, 0.0f, -2.4f, 1.0f, 6.0f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 6.0f, 0.0f, 0.0f, 0.0f, -0.08f));
        PartDefinition p7 = p0.addOrReplaceChild("furl0", CubeListBuilder.create().texOffs(182, 0).addBox(-0.6f, 0.0f, -2.5f, 1.2f, 6.2f, 5.0f),
                PartPose.offsetAndRotation(2.9f, -3.0f, -4.4f, 0.0f, 0.0f, -0.16f));
        p7.addOrReplaceChild("furtl0", CubeListBuilder.create().texOffs(152, 16).addBox(-0.5f, 0.0f, -2.4f, 1.0f, 6.0f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 6.0f, 0.0f, 0.0f, 0.0f, 0.08f));
        PartDefinition p9 = p0.addOrReplaceChild("furl1", CubeListBuilder.create().texOffs(195, 0).addBox(-0.6f, 0.0f, -2.5f, 1.2f, 6.2f, 5.0f),
                PartPose.offsetAndRotation(2.9f, -3.0f, 0.2f, 0.0f, 0.0f, -0.16f));
        p9.addOrReplaceChild("furtl1", CubeListBuilder.create().texOffs(164, 16).addBox(-0.5f, 0.0f, -2.4f, 1.0f, 6.0f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 6.0f, 0.0f, 0.0f, 0.0f, 0.08f));
        PartDefinition p11 = p0.addOrReplaceChild("furl2", CubeListBuilder.create().texOffs(208, 0).addBox(-0.6f, 0.0f, -2.5f, 1.2f, 6.2f, 5.0f),
                PartPose.offsetAndRotation(2.9f, -3.0f, 5.0f, 0.0f, 0.0f, -0.16f));
        p11.addOrReplaceChild("furtl2", CubeListBuilder.create().texOffs(176, 16).addBox(-0.5f, 0.0f, -2.4f, 1.0f, 6.0f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 6.0f, 0.0f, 0.0f, 0.0f, 0.08f));
        p0.addOrReplaceChild("ridge", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5f, -0.6f, -7.2f, 7.0f, 1.2f, 14.4f),
                PartPose.offset(0.0f, -3.2f, 0.0f));
        p0.addOrReplaceChild("rumph", CubeListBuilder.create().texOffs(74, 16).addBox(-2.8f, 0.0f, -0.5f, 5.6f, 9.0f, 1.2f),
                PartPose.offsetAndRotation(0.0f, -2.8f, 7.0f, 0.16f, 0.0f, 0.0f));
        PartDefinition p15 = p0.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(200, 16).addBox(-1.9f, -2.0f, -3.6f, 3.8f, 4.2f, 4.6f).texOffs(78, 28).addBox(-2.8f, -2.6f, -2.8f, 5.6f, 1.4f, 4.0f),
                PartPose.offsetAndRotation(0.0f, -1.2f, -6.4f, -0.1f, 0.0f, 0.0f));
        p15.addOrReplaceChild("nfur_r", CubeListBuilder.create().texOffs(95, 0).addBox(-0.5f, 0.0f, -2.2f, 1.0f, 9.4f, 4.2f),
                PartPose.offsetAndRotation(-2.5f, -2.0f, -1.0f, 0.0f, 0.0f, 0.12f));
        p15.addOrReplaceChild("nfur_l", CubeListBuilder.create().texOffs(106, 0).addBox(-0.5f, 0.0f, -2.2f, 1.0f, 9.4f, 4.2f),
                PartPose.offsetAndRotation(2.5f, -2.0f, -1.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p18 = p15.addOrReplaceChild("head", CubeListBuilder.create().texOffs(22, 16).addBox(-2.6f, -3.4f, -4.0f, 5.2f, 5.6f, 4.6f).texOffs(190, 28).addBox(-2.3f, 1.7f, -4.2f, 4.6f, 0.9f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -0.6f, -3.2f, 0.2f, 0.0f, 0.0f));
        p18.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(98, 28).addBox(-2.4f, 0.0f, -3.3f, 4.8f, 1.3f, 3.8f).texOffs(170, 36).addBox(-2.1f, -0.7f, -3.35f, 4.2f, 0.9f, 0.4f).texOffs(206, 28).addBox(-2.0f, -0.1f, -3.0f, 4.0f, 0.2f, 3.2f),
                PartPose.offsetAndRotation(0.0f, 2.2f, -0.8f, 0.06f, 0.0f, 0.0f));
        p18.addOrReplaceChild("mop", CubeListBuilder.create().texOffs(217, 16).addBox(-3.1f, -0.8f, -2.7f, 6.2f, 1.8f, 5.6f).texOffs(0, 28).addBox(-3.0f, 0.8f, 0.5f, 6.0f, 5.0f, 2.4f),
                PartPose.offset(0.0f, -3.4f, -1.6f));
        p18.addOrReplaceChild("bang_r", CubeListBuilder.create().texOffs(188, 16).addBox(-3.1f, 0.0f, -0.4f, 1.9f, 9.4f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -3.2f, -4.15f, -0.05f, 0.0f, 0.04f));
        p18.addOrReplaceChild("hside_r", CubeListBuilder.create().texOffs(43, 0).addBox(-0.45f, 0.0f, -2.3f, 0.9f, 10.4f, 5.0f),
                PartPose.offsetAndRotation(-2.9f, -3.2f, -1.6f, 0.0f, 0.0f, 0.1f));
        p18.addOrReplaceChild("bang_l", CubeListBuilder.create().texOffs(194, 16).addBox(1.2f, 0.0f, -0.4f, 1.9f, 9.4f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -3.2f, -4.15f, -0.05f, 0.0f, -0.04f));
        p18.addOrReplaceChild("hside_l", CubeListBuilder.create().texOffs(55, 0).addBox(-0.45f, 0.0f, -2.3f, 0.9f, 10.4f, 5.0f),
                PartPose.offsetAndRotation(2.9f, -3.2f, -1.6f, 0.0f, 0.0f, -0.1f));
        p18.addOrReplaceChild("wisp", CubeListBuilder.create().texOffs(75, 28).addBox(-0.6f, 0.0f, -0.3f, 1.0f, 6.0f, 0.5f),
                PartPose.offsetAndRotation(0.3f, -3.4f, -4.3f, -0.04f, 0.0f, 0.03f));
        PartDefinition p26 = root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(0, 16).addBox(-1.25f, -2.4f, -1.35f, 2.5f, 8.4f, 2.8f).texOffs(88, 16).addBox(-1.6f, -1.0f, -1.75f, 3.2f, 6.8f, 3.6f),
                PartPose.offset(-2.5f, 12.4f, -5.0f));
        PartDefinition p27 = p26.addOrReplaceChild("low0", CubeListBuilder.create().texOffs(37, 28).addBox(-0.8f, -0.7f, -0.85f, 1.6f, 6.2f, 1.7f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p28 = p27.addOrReplaceChild("foot0", CubeListBuilder.create().texOffs(116, 28).addBox(-1.2f, 0.3f, -2.0f, 2.4f, 1.3f, 3.0f).texOffs(221, 28).addBox(-0.75f, -0.4f, -0.8f, 1.5f, 1.6f, 1.6f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        PartDefinition p29 = p28.addOrReplaceChild("fing0_0", CubeListBuilder.create().texOffs(249, 28).addBox(-0.28f, -0.3f, -2.2f, 0.56f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(-1.02f, 0.9f, -1.8f, 0.08f, 0.27f, 0.0f));
        p29.addOrReplaceChild("c_0_0", CubeListBuilder.create().texOffs(90, 36).addBox(-0.22f, -0.25f, -1.9f, 0.44f, 0.55f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p31 = p28.addOrReplaceChild("fing0_1", CubeListBuilder.create().texOffs(0, 36).addBox(-0.28f, -0.3f, -2.2f, 0.56f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(-0.34f, 0.9f, -1.8f, 0.08f, 0.09f, 0.0f));
        p31.addOrReplaceChild("c_0_1", CubeListBuilder.create().texOffs(95, 36).addBox(-0.22f, -0.25f, -1.9f, 0.44f, 0.55f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p33 = p28.addOrReplaceChild("fing0_2", CubeListBuilder.create().texOffs(6, 36).addBox(-0.28f, -0.3f, -2.2f, 0.56f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(0.34f, 0.9f, -1.8f, 0.08f, -0.09f, 0.0f));
        p33.addOrReplaceChild("c_0_2", CubeListBuilder.create().texOffs(100, 36).addBox(-0.22f, -0.25f, -1.9f, 0.44f, 0.55f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p35 = p28.addOrReplaceChild("fing0_3", CubeListBuilder.create().texOffs(12, 36).addBox(-0.28f, -0.3f, -2.2f, 0.56f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(1.02f, 0.9f, -1.8f, 0.08f, -0.27f, 0.0f));
        p35.addOrReplaceChild("c_0_3", CubeListBuilder.create().texOffs(105, 36).addBox(-0.22f, -0.25f, -1.9f, 0.44f, 0.55f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p37 = root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(11, 16).addBox(-1.25f, -2.4f, -1.35f, 2.5f, 8.4f, 2.8f).texOffs(102, 16).addBox(-1.6f, -1.0f, -1.75f, 3.2f, 6.8f, 3.6f),
                PartPose.offset(2.5f, 12.4f, -5.0f));
        PartDefinition p38 = p37.addOrReplaceChild("low1", CubeListBuilder.create().texOffs(44, 28).addBox(-0.8f, -0.7f, -0.85f, 1.6f, 6.2f, 1.7f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p39 = p38.addOrReplaceChild("foot1", CubeListBuilder.create().texOffs(127, 28).addBox(-1.2f, 0.3f, -2.0f, 2.4f, 1.3f, 3.0f).texOffs(228, 28).addBox(-0.75f, -0.4f, -0.8f, 1.5f, 1.6f, 1.6f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        PartDefinition p40 = p39.addOrReplaceChild("fing1_0", CubeListBuilder.create().texOffs(18, 36).addBox(-0.28f, -0.3f, -2.2f, 0.56f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(-1.02f, 0.9f, -1.8f, 0.08f, 0.27f, 0.0f));
        p40.addOrReplaceChild("c_1_0", CubeListBuilder.create().texOffs(110, 36).addBox(-0.22f, -0.25f, -1.9f, 0.44f, 0.55f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p42 = p39.addOrReplaceChild("fing1_1", CubeListBuilder.create().texOffs(24, 36).addBox(-0.28f, -0.3f, -2.2f, 0.56f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(-0.34f, 0.9f, -1.8f, 0.08f, 0.09f, 0.0f));
        p42.addOrReplaceChild("c_1_1", CubeListBuilder.create().texOffs(115, 36).addBox(-0.22f, -0.25f, -1.9f, 0.44f, 0.55f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p44 = p39.addOrReplaceChild("fing1_2", CubeListBuilder.create().texOffs(30, 36).addBox(-0.28f, -0.3f, -2.2f, 0.56f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(0.34f, 0.9f, -1.8f, 0.08f, -0.09f, 0.0f));
        p44.addOrReplaceChild("c_1_2", CubeListBuilder.create().texOffs(120, 36).addBox(-0.22f, -0.25f, -1.9f, 0.44f, 0.55f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p46 = p39.addOrReplaceChild("fing1_3", CubeListBuilder.create().texOffs(36, 36).addBox(-0.28f, -0.3f, -2.2f, 0.56f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(1.02f, 0.9f, -1.8f, 0.08f, -0.27f, 0.0f));
        p46.addOrReplaceChild("c_1_3", CubeListBuilder.create().texOffs(125, 36).addBox(-0.22f, -0.25f, -1.9f, 0.44f, 0.55f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p48 = root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(221, 0).addBox(-1.5f, -2.4f, -1.6f, 3.0f, 8.2f, 3.3f).texOffs(42, 16).addBox(-1.85f, -1.0f, -2.0f, 3.7f, 6.6f, 4.1f),
                PartPose.offset(-2.5f, 12.4f, 5.4f));
        PartDefinition p49 = p48.addOrReplaceChild("low2", CubeListBuilder.create().texOffs(51, 28).addBox(-0.8f, -0.7f, -0.85f, 1.6f, 6.0f, 1.7f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        PartDefinition p50 = p49.addOrReplaceChild("foot2", CubeListBuilder.create().texOffs(138, 28).addBox(-1.2f, 0.7f, -2.0f, 2.4f, 1.3f, 3.0f).texOffs(235, 28).addBox(-0.75f, -0.4f, -0.8f, 1.5f, 2.0f, 1.6f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p51 = p50.addOrReplaceChild("fing2_0", CubeListBuilder.create().texOffs(42, 36).addBox(-0.28f, -0.3f, -2.2f, 0.56f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(-1.02f, 1.3f, -1.8f, 0.08f, 0.27f, 0.0f));
        p51.addOrReplaceChild("c_2_0", CubeListBuilder.create().texOffs(130, 36).addBox(-0.22f, -0.25f, -1.9f, 0.44f, 0.55f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p53 = p50.addOrReplaceChild("fing2_1", CubeListBuilder.create().texOffs(48, 36).addBox(-0.28f, -0.3f, -2.2f, 0.56f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(-0.34f, 1.3f, -1.8f, 0.08f, 0.09f, 0.0f));
        p53.addOrReplaceChild("c_2_1", CubeListBuilder.create().texOffs(135, 36).addBox(-0.22f, -0.25f, -1.9f, 0.44f, 0.55f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p55 = p50.addOrReplaceChild("fing2_2", CubeListBuilder.create().texOffs(54, 36).addBox(-0.28f, -0.3f, -2.2f, 0.56f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(0.34f, 1.3f, -1.8f, 0.08f, -0.09f, 0.0f));
        p55.addOrReplaceChild("c_2_2", CubeListBuilder.create().texOffs(140, 36).addBox(-0.22f, -0.25f, -1.9f, 0.44f, 0.55f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p57 = p50.addOrReplaceChild("fing2_3", CubeListBuilder.create().texOffs(60, 36).addBox(-0.28f, -0.3f, -2.2f, 0.56f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(1.02f, 1.3f, -1.8f, 0.08f, -0.27f, 0.0f));
        p57.addOrReplaceChild("c_2_3", CubeListBuilder.create().texOffs(145, 36).addBox(-0.22f, -0.25f, -1.9f, 0.44f, 0.55f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p59 = root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(234, 0).addBox(-1.5f, -2.4f, -1.6f, 3.0f, 8.2f, 3.3f).texOffs(58, 16).addBox(-1.85f, -1.0f, -2.0f, 3.7f, 6.6f, 4.1f),
                PartPose.offset(2.5f, 12.4f, 5.4f));
        PartDefinition p60 = p59.addOrReplaceChild("low3", CubeListBuilder.create().texOffs(58, 28).addBox(-0.8f, -0.7f, -0.85f, 1.6f, 6.0f, 1.7f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        PartDefinition p61 = p60.addOrReplaceChild("foot3", CubeListBuilder.create().texOffs(149, 28).addBox(-1.2f, 0.7f, -2.0f, 2.4f, 1.3f, 3.0f).texOffs(242, 28).addBox(-0.75f, -0.4f, -0.8f, 1.5f, 2.0f, 1.6f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p62 = p61.addOrReplaceChild("fing3_0", CubeListBuilder.create().texOffs(66, 36).addBox(-0.28f, -0.3f, -2.2f, 0.56f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(-1.02f, 1.3f, -1.8f, 0.08f, 0.27f, 0.0f));
        p62.addOrReplaceChild("c_3_0", CubeListBuilder.create().texOffs(150, 36).addBox(-0.22f, -0.25f, -1.9f, 0.44f, 0.55f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p64 = p61.addOrReplaceChild("fing3_1", CubeListBuilder.create().texOffs(72, 36).addBox(-0.28f, -0.3f, -2.2f, 0.56f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(-0.34f, 1.3f, -1.8f, 0.08f, 0.09f, 0.0f));
        p64.addOrReplaceChild("c_3_1", CubeListBuilder.create().texOffs(155, 36).addBox(-0.22f, -0.25f, -1.9f, 0.44f, 0.55f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p66 = p61.addOrReplaceChild("fing3_2", CubeListBuilder.create().texOffs(78, 36).addBox(-0.28f, -0.3f, -2.2f, 0.56f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(0.34f, 1.3f, -1.8f, 0.08f, -0.09f, 0.0f));
        p66.addOrReplaceChild("c_3_2", CubeListBuilder.create().texOffs(160, 36).addBox(-0.22f, -0.25f, -1.9f, 0.44f, 0.55f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p68 = p61.addOrReplaceChild("fing3_3", CubeListBuilder.create().texOffs(84, 36).addBox(-0.28f, -0.3f, -2.2f, 0.56f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(1.02f, 1.3f, -1.8f, 0.08f, -0.27f, 0.0f));
        p68.addOrReplaceChild("c_3_3", CubeListBuilder.create().texOffs(165, 36).addBox(-0.22f, -0.25f, -1.9f, 0.44f, 0.55f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p70 = p0.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(160, 28).addBox(-0.7f, -0.7f, -0.2f, 1.4f, 1.4f, 3.4f).texOffs(65, 28).addBox(-0.9f, 0.2f, 0.0f, 1.8f, 3.6f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -1.6f, 6.8f, -0.9f, 0.0f, 0.0f));
        PartDefinition p71 = p70.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(170, 28).addBox(-0.7f, -0.7f, -0.2f, 1.4f, 1.4f, 3.4f).texOffs(17, 28).addBox(-0.9f, 0.2f, 0.0f, 1.8f, 4.4f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.0f, 0.2f, 0.0f, 0.0f));
        p71.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(180, 28).addBox(-0.7f, -0.7f, -0.2f, 1.4f, 1.4f, 3.4f).texOffs(27, 28).addBox(-0.9f, 0.2f, 0.0f, 1.8f, 5.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.0f, 0.2f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
