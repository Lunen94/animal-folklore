package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** 현무 (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class BlackTortoiseGeo {
    private BlackTortoiseGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;weed0=body/weed0;weed1=body/weed1;weed2=body/weed2;weed3=body/weed3;neck=body/neck;head=body/neck/head;jaw=body/neck/head/jaw;beard0=body/neck/head/jaw/beard0;eye_r=body/neck/head/eye_r;tusk_r=body/neck/head/jaw/tusk_r;cheek_r=body/neck/head/cheek_r;eye_l=body/neck/head/eye_l;tusk_l=body/neck/head/jaw/tusk_l;cheek_l=body/neck/head/cheek_l;leg0=leg0;low0=leg0/low0;foot0=leg0/low0/foot0;leg1=leg1;low1=leg1/low1;foot1=leg1/low1/foot1;leg2=leg2;low2=leg2/low2;foot2=leg2/low2/foot2;leg3=leg3;low3=leg3/low3;foot3=leg3/low3/foot3;tail0=body/tail0;tail1=body/tail0/tail1;tail2=body/tail0/tail1/tail2;snake0=snake0;snake1=snake1;snake2=snake2;snake3=snake3;snake4=snake4;snake5=snake5;snake6=snake6;snake7=snake7;snake8=snake8;snake9=snake9;snake10=snake10;snake11=snake11;snake12=snake12;snake13=snake13;snake14=snake14;snake15=snake15;snake16=snake16;snake17=snake17;snake18=snake18;snake19=snake19;snake20=snake20;snake21=snake21;snake22=snake22;snake23=snake23;shead=shead;sjaw=shead/sjaw;stongue=shead/sjaw/stongue;seye_r=shead/seye_r;hood_r=shead/hood_r;seye_l=shead/seye_l;hood_l=shead/hood_l";

    /** 앞·뒤 발의 {발 높이, 발이 놓이는 앞뒤 자리}. */
    public static final float[] RIG = {1.2f, -0.6f, 1.2f, 0.6f};

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7.4f, -1.2f, -8.6f, 14.8f, 2.4f, 17.2f).texOffs(64, 0).addBox(-6.6f, -4.4f, -7.8f, 13.2f, 3.6f, 15.6f).texOffs(176, 0).addBox(-5.5f, -7.2f, -6.2f, 11.0f, 3.2f, 12.4f).texOffs(0, 20).addBox(-3.7f, -9.2f, -4.2f, 7.4f, 2.4f, 8.4f).texOffs(122, 0).addBox(-6.0f, 1.0f, -7.4f, 12.0f, 1.2f, 14.8f),
                PartPose.offset(0.0f, 19.0f, 0.0f));
        p0.addOrReplaceChild("rimspk0_r", CubeListBuilder.create().texOffs(105, 44).addBox(-1.8f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(239, 49).addBox(-2.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(-7.2f, 0.1f, -7.6f, 0.0f, -0.5f, 0.25f));
        p0.addOrReplaceChild("rimspk0_l", CubeListBuilder.create().texOffs(113, 44).addBox(0.0f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(244, 49).addBox(1.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(7.2f, 0.1f, -7.6f, 0.0f, 0.5f, -0.25f));
        p0.addOrReplaceChild("rimspk1_r", CubeListBuilder.create().texOffs(121, 44).addBox(-1.8f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(249, 49).addBox(-2.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(-7.2f, 0.1f, -5.7f, 0.0f, -0.38f, 0.25f));
        p0.addOrReplaceChild("rimspk1_l", CubeListBuilder.create().texOffs(129, 44).addBox(0.0f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(0, 53).addBox(1.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(7.2f, 0.1f, -5.7f, 0.0f, 0.38f, -0.25f));
        p0.addOrReplaceChild("rimspk2_r", CubeListBuilder.create().texOffs(137, 44).addBox(-1.8f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(5, 53).addBox(-2.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(-7.2f, 0.1f, -3.8f, 0.0f, -0.26f, 0.25f));
        p0.addOrReplaceChild("rimspk2_l", CubeListBuilder.create().texOffs(145, 44).addBox(0.0f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(10, 53).addBox(1.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(7.2f, 0.1f, -3.8f, 0.0f, 0.26f, -0.25f));
        p0.addOrReplaceChild("rimspk3_r", CubeListBuilder.create().texOffs(153, 44).addBox(-1.8f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(15, 53).addBox(-2.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(-7.2f, 0.1f, -1.9f, 0.0f, -0.14f, 0.25f));
        p0.addOrReplaceChild("rimspk3_l", CubeListBuilder.create().texOffs(161, 44).addBox(0.0f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(20, 53).addBox(1.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(7.2f, 0.1f, -1.9f, 0.0f, 0.14f, -0.25f));
        p0.addOrReplaceChild("rimspk4_r", CubeListBuilder.create().texOffs(169, 44).addBox(-1.8f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(25, 53).addBox(-2.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(-7.2f, 0.1f, 0.0f, 0.0f, -0.02f, 0.25f));
        p0.addOrReplaceChild("rimspk4_l", CubeListBuilder.create().texOffs(177, 44).addBox(0.0f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(30, 53).addBox(1.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(7.2f, 0.1f, 0.0f, 0.0f, 0.02f, -0.25f));
        p0.addOrReplaceChild("rimspk5_r", CubeListBuilder.create().texOffs(185, 44).addBox(-1.8f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(35, 53).addBox(-2.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(-7.2f, 0.1f, 1.9f, 0.0f, 0.1f, 0.25f));
        p0.addOrReplaceChild("rimspk5_l", CubeListBuilder.create().texOffs(193, 44).addBox(0.0f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(40, 53).addBox(1.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(7.2f, 0.1f, 1.9f, 0.0f, -0.1f, -0.25f));
        p0.addOrReplaceChild("rimspk6_r", CubeListBuilder.create().texOffs(201, 44).addBox(-1.8f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(45, 53).addBox(-2.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(-7.2f, 0.1f, 3.8f, 0.0f, 0.22f, 0.25f));
        p0.addOrReplaceChild("rimspk6_l", CubeListBuilder.create().texOffs(209, 44).addBox(0.0f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(50, 53).addBox(1.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(7.2f, 0.1f, 3.8f, 0.0f, -0.22f, -0.25f));
        p0.addOrReplaceChild("rimspk7_r", CubeListBuilder.create().texOffs(217, 44).addBox(-1.8f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(55, 53).addBox(-2.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(-7.2f, 0.1f, 5.7f, 0.0f, 0.34f, 0.25f));
        p0.addOrReplaceChild("rimspk7_l", CubeListBuilder.create().texOffs(225, 44).addBox(0.0f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(60, 53).addBox(1.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(7.2f, 0.1f, 5.7f, 0.0f, -0.34f, -0.25f));
        p0.addOrReplaceChild("rimspk8_r", CubeListBuilder.create().texOffs(233, 44).addBox(-1.8f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(65, 53).addBox(-2.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(-7.2f, 0.1f, 7.6f, 0.0f, 0.46f, 0.25f));
        p0.addOrReplaceChild("rimspk8_l", CubeListBuilder.create().texOffs(241, 44).addBox(0.0f, -0.8f, -0.9f, 1.8f, 1.6f, 1.9f).texOffs(70, 53).addBox(1.6f, -0.45f, -0.5f, 1.0f, 0.9f, 1.1f),
                PartPose.offsetAndRotation(7.2f, 0.1f, 7.6f, 0.0f, -0.46f, -0.25f));
        p0.addOrReplaceChild("spine0", CubeListBuilder.create().texOffs(203, 38).addBox(-1.1f, -1.3f, -1.1f, 2.2f, 1.96f, 2.2f).texOffs(94, 49).addBox(-0.7f, -2.6f, -0.7f, 1.4f, 1.56f, 1.4f),
                PartPose.offsetAndRotation(0.0f, -9.0f, -2.6f, -0.122f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine1", CubeListBuilder.create().texOffs(212, 38).addBox(-1.1f, -1.6f, -1.1f, 2.2f, 2.32f, 2.2f).texOffs(39, 49).addBox(-0.7f, -3.2f, -0.7f, 1.4f, 1.92f, 1.4f),
                PartPose.offsetAndRotation(0.0f, -9.0f, 0.2f, -0.206f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine2", CubeListBuilder.create().texOffs(221, 38).addBox(-1.1f, -1.2f, -1.1f, 2.2f, 1.84f, 2.2f).texOffs(100, 49).addBox(-0.7f, -2.4f, -0.7f, 1.4f, 1.44f, 1.4f),
                PartPose.offsetAndRotation(0.0f, -9.0f, 3.0f, -0.29f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine3", CubeListBuilder.create().texOffs(51, 44).addBox(-1.1f, -1.0f, -1.1f, 2.2f, 1.6f, 2.2f).texOffs(106, 49).addBox(-0.7f, -2.0f, -0.7f, 1.4f, 1.2f, 1.4f),
                PartPose.offsetAndRotation(-3.6f, -7.0f, -3.6f, -0.092f, -1.44f, -0.36f));
        p0.addOrReplaceChild("spine4", CubeListBuilder.create().texOffs(60, 44).addBox(-1.1f, -1.0f, -1.1f, 2.2f, 1.6f, 2.2f).texOffs(112, 49).addBox(-0.7f, -2.0f, -0.7f, 1.4f, 1.2f, 1.4f),
                PartPose.offsetAndRotation(3.6f, -7.0f, -3.6f, -0.092f, 1.44f, 0.36f));
        p0.addOrReplaceChild("spine5", CubeListBuilder.create().texOffs(69, 44).addBox(-1.1f, -1.1f, -1.1f, 2.2f, 1.72f, 2.2f).texOffs(118, 49).addBox(-0.7f, -2.2f, -0.7f, 1.4f, 1.32f, 1.4f),
                PartPose.offsetAndRotation(-3.8f, -7.0f, 2.6f, -0.278f, -1.52f, -0.38f));
        p0.addOrReplaceChild("spine6", CubeListBuilder.create().texOffs(78, 44).addBox(-1.1f, -1.1f, -1.1f, 2.2f, 1.72f, 2.2f).texOffs(124, 49).addBox(-0.7f, -2.2f, -0.7f, 1.4f, 1.32f, 1.4f),
                PartPose.offsetAndRotation(3.8f, -7.0f, 2.6f, -0.278f, 1.52f, 0.38f));
        p0.addOrReplaceChild("spine7", CubeListBuilder.create().texOffs(87, 44).addBox(-1.1f, -0.9f, -1.1f, 2.2f, 1.48f, 2.2f).texOffs(130, 49).addBox(-0.7f, -1.8f, -0.7f, 1.4f, 1.08f, 1.4f),
                PartPose.offsetAndRotation(0.0f, -6.6f, -6.0f, -0.02f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine8", CubeListBuilder.create().texOffs(96, 44).addBox(-1.1f, -0.9f, -1.1f, 2.2f, 1.48f, 2.2f).texOffs(136, 49).addBox(-0.7f, -1.8f, -0.7f, 1.4f, 1.08f, 1.4f),
                PartPose.offsetAndRotation(0.0f, -6.6f, 6.4f, -0.392f, 0.0f, 0.0f));
        p0.addOrReplaceChild("weed0", CubeListBuilder.create().texOffs(27, 44).addBox(-1.4f, 0.0f, 0.0f, 2.8f, 4.6f, 0.0f).texOffs(99, 31).addBox(0.0f, 0.0f, -1.2f, 0.0f, 4.0f, 2.4f),
                PartPose.offset(-5.0f, -4.0f, -6.0f));
        p0.addOrReplaceChild("weed1", CubeListBuilder.create().texOffs(33, 44).addBox(-1.4f, 0.0f, 0.0f, 2.8f, 4.6f, 0.0f).texOffs(104, 31).addBox(0.0f, 0.0f, -1.2f, 0.0f, 4.0f, 2.4f),
                PartPose.offsetAndRotation(5.0f, -4.0f, -3.0f, 0.0f, 0.7f, 0.0f));
        p0.addOrReplaceChild("weed2", CubeListBuilder.create().texOffs(39, 44).addBox(-1.4f, 0.0f, 0.0f, 2.8f, 4.6f, 0.0f).texOffs(109, 31).addBox(0.0f, 0.0f, -1.2f, 0.0f, 4.0f, 2.4f),
                PartPose.offsetAndRotation(-5.4f, -4.0f, 3.0f, 0.0f, 1.4f, 0.0f));
        p0.addOrReplaceChild("weed3", CubeListBuilder.create().texOffs(45, 44).addBox(-1.4f, 0.0f, 0.0f, 2.8f, 4.6f, 0.0f).texOffs(114, 31).addBox(0.0f, 0.0f, -1.2f, 0.0f, 4.0f, 2.4f),
                PartPose.offsetAndRotation(4.6f, -4.0f, 6.4f, 0.0f, 2.1f, 0.0f));
        PartDefinition p32 = p0.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(223, 0).addBox(-2.4f, -2.4f, -5.4f, 4.8f, 4.8f, 6.6f).texOffs(80, 31).addBox(-1.7f, -2.9f, -5.0f, 3.4f, 0.8f, 6.0f),
                PartPose.offsetAndRotation(0.0f, -2.0f, -7.5f, 0.1f, 0.0f, 0.0f));
        PartDefinition p33 = p32.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 20).addBox(-2.9f, -2.9f, -4.4f, 5.8f, 4.5f, 5.0f).texOffs(172, 31).addBox(-2.1f, -1.6f, -7.0f, 4.2f, 2.8f, 3.0f).texOffs(0, 49).addBox(-1.4f, -1.9f, -7.4f, 2.8f, 2.0f, 1.2f).texOffs(148, 49).addBox(-0.7f, -0.2f, -7.6f, 1.4f, 2.0f, 0.9f).texOffs(119, 31).addBox(-2.3f, -3.5f, -4.0f, 4.6f, 0.9f, 4.4f).texOffs(137, 31).addBox(-1.8f, 1.0f, -6.6f, 3.6f, 0.3f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -5.0f, -0.1f, 0.0f, 0.0f));
        PartDefinition p34 = p33.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(130, 20).addBox(-2.2f, 0.0f, -5.8f, 4.4f, 1.2f, 6.0f).texOffs(155, 31).addBox(-1.6f, -0.2f, -5.4f, 3.2f, 0.3f, 5.0f),
                PartPose.offset(0.0f, 1.5f, -0.5f));
        p34.addOrReplaceChild("beard0", CubeListBuilder.create().texOffs(45, 49).addBox(-1.5f, 0.0f, 0.0f, 3.0f, 3.6f, 0.0f).texOffs(22, 38).addBox(0.0f, 0.0f, -0.6f, 0.0f, 3.0f, 2.2f),
                PartPose.offsetAndRotation(0.0f, 1.1f, -4.6f, 0.2f, 0.0f, 0.0f));
        p33.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(75, 53).addBox(-0.85f, -0.5f, -0.3f, 1.7f, 1.0f, 0.7f),
                PartPose.offsetAndRotation(-2.5f, -1.5f, -4.0f, 0.0f, 0.6f, 0.15f));
        p33.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(71, 49).addBox(-1.2f, -0.4f, -0.4f, 2.4f, 0.8f, 1.4f),
                PartPose.offsetAndRotation(-2.5f, -2.3f, -4.0f, 0.1f, 0.5f, 0.35f));
        PartDefinition p38 = p33.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(230, 38).addBox(-0.6f, -0.6f, 0.0f, 1.2f, 1.2f, 3.0f),
                PartPose.offsetAndRotation(-1.9f, -3.0f, -0.6f, 0.5f, -0.35f, 0.0f));
        p38.addOrReplaceChild("horn1_r", CubeListBuilder.create().texOffs(8, 49).addBox(-0.4f, -0.4f, 0.0f, 0.8f, 0.8f, 2.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.8f, 0.4f, 0.0f, 0.0f));
        p34.addOrReplaceChild("tusk_r", CubeListBuilder.create().texOffs(233, 49).addBox(-0.35f, -2.0f, -0.35f, 0.7f, 2.2f, 0.7f),
                PartPose.offsetAndRotation(-2.0f, 0.2f, -4.4f, -0.2f, 0.0f, -0.25f));
        p33.addOrReplaceChild("cheek_r", CubeListBuilder.create().texOffs(51, 49).addBox(-2.6f, -1.6f, 0.0f, 2.6f, 3.2f, 0.0f),
                PartPose.offsetAndRotation(-2.8f, 0.2f, -1.0f, 0.0f, 0.5f, -0.2f));
        p33.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(80, 53).addBox(-0.85f, -0.5f, -0.3f, 1.7f, 1.0f, 0.7f),
                PartPose.offsetAndRotation(2.5f, -1.5f, -4.0f, 0.0f, -0.6f, -0.15f));
        p33.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(79, 49).addBox(-1.2f, -0.4f, -0.4f, 2.4f, 0.8f, 1.4f),
                PartPose.offsetAndRotation(2.5f, -2.3f, -4.0f, 0.1f, -0.5f, -0.35f));
        PartDefinition p44 = p33.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(239, 38).addBox(-0.6f, -0.6f, 0.0f, 1.2f, 1.2f, 3.0f),
                PartPose.offsetAndRotation(1.9f, -3.0f, -0.6f, 0.5f, 0.35f, 0.0f));
        p44.addOrReplaceChild("horn1_l", CubeListBuilder.create().texOffs(16, 49).addBox(-0.4f, -0.4f, 0.0f, 0.8f, 0.8f, 2.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.8f, 0.4f, 0.0f, 0.0f));
        p34.addOrReplaceChild("tusk_l", CubeListBuilder.create().texOffs(236, 49).addBox(-0.35f, -2.0f, -0.35f, 0.7f, 2.2f, 0.7f),
                PartPose.offsetAndRotation(2.0f, 0.2f, -4.4f, -0.2f, 0.0f, 0.25f));
        p33.addOrReplaceChild("cheek_l", CubeListBuilder.create().texOffs(57, 49).addBox(0.0f, -1.6f, 0.0f, 2.6f, 3.2f, 0.0f),
                PartPose.offsetAndRotation(2.8f, 0.2f, -1.0f, 0.0f, -0.5f, 0.2f));
        PartDefinition p48 = root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(54, 20).addBox(-2.2f, -1.6f, -2.4f, 4.4f, 4.6f, 4.8f).texOffs(215, 20).addBox(-2.2f, -1.4f, -2.0f, 0.6f, 3.6f, 4.0f),
                PartPose.offset(-5.6f, 18.6f, -5.2f));
        PartDefinition p49 = p48.addOrReplaceChild("low0", CubeListBuilder.create().texOffs(151, 20).addBox(-1.8f, -0.8f, -2.0f, 3.6f, 3.6f, 4.0f),
                PartPose.offset(0.0f, 2.6f, 0.0f));
        PartDefinition p50 = p49.addOrReplaceChild("foot0", CubeListBuilder.create().texOffs(0, 31).addBox(-2.3f, -0.3f, -2.8f, 4.6f, 1.5f, 5.0f),
                PartPose.offset(0.0f, 2.4f, 0.0f));
        p50.addOrReplaceChild("c_0_0", CubeListBuilder.create().texOffs(153, 49).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(-1.725f, 0.6f, -2.6f, 0.25f, 0.0f, 0.0f));
        p50.addOrReplaceChild("c_0_1", CubeListBuilder.create().texOffs(158, 49).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(-0.575f, 0.6f, -2.6f, 0.25f, 0.0f, 0.0f));
        p50.addOrReplaceChild("c_0_2", CubeListBuilder.create().texOffs(163, 49).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(0.575f, 0.6f, -2.6f, 0.25f, 0.0f, 0.0f));
        p50.addOrReplaceChild("c_0_3", CubeListBuilder.create().texOffs(168, 49).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(1.725f, 0.6f, -2.6f, 0.25f, 0.0f, 0.0f));
        PartDefinition p55 = root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(73, 20).addBox(-2.2f, -1.6f, -2.4f, 4.4f, 4.6f, 4.8f).texOffs(225, 20).addBox(1.6f, -1.4f, -2.0f, 0.6f, 3.6f, 4.0f),
                PartPose.offset(5.6f, 18.6f, -5.2f));
        PartDefinition p56 = p55.addOrReplaceChild("low1", CubeListBuilder.create().texOffs(167, 20).addBox(-1.8f, -0.8f, -2.0f, 3.6f, 3.6f, 4.0f),
                PartPose.offset(0.0f, 2.6f, 0.0f));
        PartDefinition p57 = p56.addOrReplaceChild("foot1", CubeListBuilder.create().texOffs(20, 31).addBox(-2.3f, -0.3f, -2.8f, 4.6f, 1.5f, 5.0f),
                PartPose.offset(0.0f, 2.4f, 0.0f));
        p57.addOrReplaceChild("c_1_0", CubeListBuilder.create().texOffs(173, 49).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(-1.725f, 0.6f, -2.6f, 0.25f, 0.0f, 0.0f));
        p57.addOrReplaceChild("c_1_1", CubeListBuilder.create().texOffs(178, 49).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(-0.575f, 0.6f, -2.6f, 0.25f, 0.0f, 0.0f));
        p57.addOrReplaceChild("c_1_2", CubeListBuilder.create().texOffs(183, 49).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(0.575f, 0.6f, -2.6f, 0.25f, 0.0f, 0.0f));
        p57.addOrReplaceChild("c_1_3", CubeListBuilder.create().texOffs(188, 49).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(1.725f, 0.6f, -2.6f, 0.25f, 0.0f, 0.0f));
        PartDefinition p62 = root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(92, 20).addBox(-2.2f, -1.6f, -2.4f, 4.4f, 4.6f, 4.8f).texOffs(235, 20).addBox(-2.2f, -1.4f, -2.0f, 0.6f, 3.6f, 4.0f),
                PartPose.offset(-5.6f, 18.6f, 5.4f));
        PartDefinition p63 = p62.addOrReplaceChild("low2", CubeListBuilder.create().texOffs(183, 20).addBox(-1.8f, -0.8f, -2.0f, 3.6f, 3.6f, 4.0f),
                PartPose.offset(0.0f, 2.6f, 0.0f));
        PartDefinition p64 = p63.addOrReplaceChild("foot2", CubeListBuilder.create().texOffs(40, 31).addBox(-2.3f, -0.3f, -2.8f, 4.6f, 1.5f, 5.0f),
                PartPose.offset(0.0f, 2.4f, 0.0f));
        p64.addOrReplaceChild("c_2_0", CubeListBuilder.create().texOffs(193, 49).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(-1.725f, 0.6f, -2.6f, 0.25f, 0.0f, 0.0f));
        p64.addOrReplaceChild("c_2_1", CubeListBuilder.create().texOffs(198, 49).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(-0.575f, 0.6f, -2.6f, 0.25f, 0.0f, 0.0f));
        p64.addOrReplaceChild("c_2_2", CubeListBuilder.create().texOffs(203, 49).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(0.575f, 0.6f, -2.6f, 0.25f, 0.0f, 0.0f));
        p64.addOrReplaceChild("c_2_3", CubeListBuilder.create().texOffs(208, 49).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(1.725f, 0.6f, -2.6f, 0.25f, 0.0f, 0.0f));
        PartDefinition p69 = root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(111, 20).addBox(-2.2f, -1.6f, -2.4f, 4.4f, 4.6f, 4.8f).texOffs(245, 20).addBox(1.6f, -1.4f, -2.0f, 0.6f, 3.6f, 4.0f),
                PartPose.offset(5.6f, 18.6f, 5.4f));
        PartDefinition p70 = p69.addOrReplaceChild("low3", CubeListBuilder.create().texOffs(199, 20).addBox(-1.8f, -0.8f, -2.0f, 3.6f, 3.6f, 4.0f),
                PartPose.offset(0.0f, 2.6f, 0.0f));
        PartDefinition p71 = p70.addOrReplaceChild("foot3", CubeListBuilder.create().texOffs(60, 31).addBox(-2.3f, -0.3f, -2.8f, 4.6f, 1.5f, 5.0f),
                PartPose.offset(0.0f, 2.4f, 0.0f));
        p71.addOrReplaceChild("c_3_0", CubeListBuilder.create().texOffs(213, 49).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(-1.725f, 0.6f, -2.6f, 0.25f, 0.0f, 0.0f));
        p71.addOrReplaceChild("c_3_1", CubeListBuilder.create().texOffs(218, 49).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(-0.575f, 0.6f, -2.6f, 0.25f, 0.0f, 0.0f));
        p71.addOrReplaceChild("c_3_2", CubeListBuilder.create().texOffs(223, 49).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(0.575f, 0.6f, -2.6f, 0.25f, 0.0f, 0.0f));
        p71.addOrReplaceChild("c_3_3", CubeListBuilder.create().texOffs(228, 49).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(1.725f, 0.6f, -2.6f, 0.25f, 0.0f, 0.0f));
        PartDefinition p76 = p0.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(24, 49).addBox(-1.0f, -1.0f, -0.2f, 2.0f, 2.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, -0.6f, 8.2f, -0.25f, 0.0f, 0.0f));
        PartDefinition p77 = p76.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(32, 49).addBox(-0.75f, -0.75f, -0.2f, 1.5f, 1.5f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 1.6f, 0.1f, 0.0f, 0.0f));
        p77.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(142, 49).addBox(-0.5f, -0.5f, -0.2f, 1.0f, 1.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 1.6f, 0.1f, 0.0f, 0.0f));
        PartDefinition p79 = root.addOrReplaceChild("snake0", CubeListBuilder.create().texOffs(0, 44).addBox(-0.75f, -0.75f, -0.15f, 1.5f, 1.5f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p79.addOrReplaceChild("spine_s0", CubeListBuilder.create().texOffs(85, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -0.75f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p81 = root.addOrReplaceChild("snake1", CubeListBuilder.create().texOffs(9, 44).addBox(-0.7775f, -0.7775f, -0.15f, 1.555f, 1.555f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p81.addOrReplaceChild("spine_s1", CubeListBuilder.create().texOffs(88, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -0.7775f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p83 = root.addOrReplaceChild("snake2", CubeListBuilder.create().texOffs(18, 44).addBox(-0.805f, -0.805f, -0.15f, 1.61f, 1.61f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p83.addOrReplaceChild("spine_s2", CubeListBuilder.create().texOffs(91, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -0.805f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p85 = root.addOrReplaceChild("snake3", CubeListBuilder.create().texOffs(53, 38).addBox(-0.8325f, -0.8325f, -0.15f, 1.665f, 1.665f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p85.addOrReplaceChild("spine_s3", CubeListBuilder.create().texOffs(94, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -0.8325f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p87 = root.addOrReplaceChild("snake4", CubeListBuilder.create().texOffs(63, 38).addBox(-0.86f, -0.86f, -0.15f, 1.72f, 1.72f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p87.addOrReplaceChild("spine_s4", CubeListBuilder.create().texOffs(97, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -0.86f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p89 = root.addOrReplaceChild("snake5", CubeListBuilder.create().texOffs(73, 38).addBox(-0.8875f, -0.8875f, -0.15f, 1.775f, 1.775f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p89.addOrReplaceChild("spine_s5", CubeListBuilder.create().texOffs(100, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -0.8875f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p91 = root.addOrReplaceChild("snake6", CubeListBuilder.create().texOffs(83, 38).addBox(-0.915f, -0.915f, -0.15f, 1.83f, 1.83f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p91.addOrReplaceChild("spine_s6", CubeListBuilder.create().texOffs(103, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -0.915f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p93 = root.addOrReplaceChild("snake7", CubeListBuilder.create().texOffs(93, 38).addBox(-0.9425f, -0.9425f, -0.15f, 1.885f, 1.885f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p93.addOrReplaceChild("spine_s7", CubeListBuilder.create().texOffs(106, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -0.9425f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p95 = root.addOrReplaceChild("snake8", CubeListBuilder.create().texOffs(103, 38).addBox(-0.97f, -0.97f, -0.15f, 1.94f, 1.94f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p95.addOrReplaceChild("spine_s8", CubeListBuilder.create().texOffs(109, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -0.97f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p97 = root.addOrReplaceChild("snake9", CubeListBuilder.create().texOffs(113, 38).addBox(-0.9975f, -0.9975f, -0.15f, 1.995f, 1.995f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p97.addOrReplaceChild("spine_s9", CubeListBuilder.create().texOffs(112, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -0.9975f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p99 = root.addOrReplaceChild("snake10", CubeListBuilder.create().texOffs(123, 38).addBox(-1.025f, -1.025f, -0.15f, 2.05f, 2.05f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p99.addOrReplaceChild("spine_s10", CubeListBuilder.create().texOffs(115, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -1.025f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p101 = root.addOrReplaceChild("snake11", CubeListBuilder.create().texOffs(133, 38).addBox(-1.0525f, -1.0525f, -0.15f, 2.105f, 2.105f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p101.addOrReplaceChild("spine_s11", CubeListBuilder.create().texOffs(118, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -1.0525f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p103 = root.addOrReplaceChild("snake12", CubeListBuilder.create().texOffs(201, 31).addBox(-1.08f, -1.08f, -0.15f, 2.16f, 2.16f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p103.addOrReplaceChild("spine_s12", CubeListBuilder.create().texOffs(121, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -1.08f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p105 = root.addOrReplaceChild("snake13", CubeListBuilder.create().texOffs(212, 31).addBox(-1.1075f, -1.1075f, -0.15f, 2.215f, 2.215f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p105.addOrReplaceChild("spine_s13", CubeListBuilder.create().texOffs(124, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -1.1075f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p107 = root.addOrReplaceChild("snake14", CubeListBuilder.create().texOffs(223, 31).addBox(-1.15f, -1.15f, -0.15f, 2.3f, 2.3f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p107.addOrReplaceChild("spine_s14", CubeListBuilder.create().texOffs(127, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -1.15f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p109 = root.addOrReplaceChild("snake15", CubeListBuilder.create().texOffs(234, 31).addBox(-1.1325f, -1.1325f, -0.15f, 2.265f, 2.265f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p109.addOrReplaceChild("spine_s15", CubeListBuilder.create().texOffs(130, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -1.1325f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p111 = root.addOrReplaceChild("snake16", CubeListBuilder.create().texOffs(245, 31).addBox(-1.115f, -1.115f, -0.15f, 2.23f, 2.23f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p111.addOrReplaceChild("spine_s16", CubeListBuilder.create().texOffs(133, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -1.115f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p113 = root.addOrReplaceChild("snake17", CubeListBuilder.create().texOffs(0, 38).addBox(-1.0975f, -1.0975f, -0.15f, 2.195f, 2.195f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p113.addOrReplaceChild("spine_s17", CubeListBuilder.create().texOffs(136, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -1.0975f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p115 = root.addOrReplaceChild("snake18", CubeListBuilder.create().texOffs(11, 38).addBox(-1.08f, -1.08f, -0.15f, 2.16f, 2.16f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p115.addOrReplaceChild("spine_s18", CubeListBuilder.create().texOffs(139, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -1.08f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p117 = root.addOrReplaceChild("snake19", CubeListBuilder.create().texOffs(143, 38).addBox(-1.0625f, -1.0625f, -0.15f, 2.125f, 2.125f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p117.addOrReplaceChild("spine_s19", CubeListBuilder.create().texOffs(142, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -1.0625f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p119 = root.addOrReplaceChild("snake20", CubeListBuilder.create().texOffs(153, 38).addBox(-1.045f, -1.045f, -0.15f, 2.09f, 2.09f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p119.addOrReplaceChild("spine_s20", CubeListBuilder.create().texOffs(145, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -1.045f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p121 = root.addOrReplaceChild("snake21", CubeListBuilder.create().texOffs(163, 38).addBox(-1.0275f, -1.0275f, -0.15f, 2.055f, 2.055f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p121.addOrReplaceChild("spine_s21", CubeListBuilder.create().texOffs(148, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -1.0275f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p123 = root.addOrReplaceChild("snake22", CubeListBuilder.create().texOffs(173, 38).addBox(-1.01f, -1.01f, -0.15f, 2.02f, 2.02f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p123.addOrReplaceChild("spine_s22", CubeListBuilder.create().texOffs(151, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -1.01f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p125 = root.addOrReplaceChild("snake23", CubeListBuilder.create().texOffs(183, 38).addBox(-0.9925f, -0.9925f, -0.15f, 1.985f, 1.985f, 2.85f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p125.addOrReplaceChild("spine_s23", CubeListBuilder.create().texOffs(154, 53).addBox(-0.18f, -0.8f, -0.4f, 0.36f, 1.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -0.9925f, 0.8f, -0.8f, 0.0f, 0.0f));
        PartDefinition p127 = root.addOrReplaceChild("shead", CubeListBuilder.create().texOffs(187, 31).addBox(-1.7f, -1.3f, -2.6f, 3.4f, 2.2f, 3.4f).texOffs(193, 38).addBox(-1.2f, -0.8f, -4.8f, 2.4f, 1.5f, 2.6f).texOffs(41, 38).addBox(-1.0f, 0.6f, -4.4f, 2.0f, 0.2f, 4.0f),
                PartPose.offset(0.0f, 8.0f, -25.0f));
        PartDefinition p128 = p127.addOrReplaceChild("sjaw", CubeListBuilder.create().texOffs(27, 38).addBox(-1.2f, 0.0f, -4.0f, 2.4f, 0.7f, 4.2f),
                PartPose.offsetAndRotation(0.0f, 0.8f, -0.4f, 0.1f, 0.0f, 0.0f));
        p128.addOrReplaceChild("stongue", CubeListBuilder.create().texOffs(87, 49).addBox(-0.15f, -0.1f, -2.6f, 0.3f, 0.2f, 2.8f),
                PartPose.offset(0.0f, -0.1f, -3.0f));
        p127.addOrReplaceChild("seye_r", CubeListBuilder.create().texOffs(157, 53).addBox(-0.5f, -0.35f, -0.2f, 1.0f, 0.7f, 0.4f),
                PartPose.offsetAndRotation(-1.4f, -0.8f, -2.4f, 0.0f, 0.5f, 0.0f));
        p127.addOrReplaceChild("fang_sr", CubeListBuilder.create().texOffs(163, 53).addBox(-0.16f, 0.0f, -0.16f, 0.32f, 1.3f, 0.32f),
                PartPose.offset(-0.85f, 0.6f, -4.3f));
        p127.addOrReplaceChild("hood_r", CubeListBuilder.create().texOffs(63, 49).addBox(-1.9f, -1.7f, 0.0f, 1.9f, 3.4f, 0.0f),
                PartPose.offsetAndRotation(-1.5f, -0.2f, 0.2f, 0.0f, 0.35f, 0.0f));
        p127.addOrReplaceChild("seye_l", CubeListBuilder.create().texOffs(160, 53).addBox(-0.5f, -0.35f, -0.2f, 1.0f, 0.7f, 0.4f),
                PartPose.offsetAndRotation(1.4f, -0.8f, -2.4f, 0.0f, -0.5f, 0.0f));
        p127.addOrReplaceChild("fang_sl", CubeListBuilder.create().texOffs(165, 53).addBox(-0.16f, 0.0f, -0.16f, 0.32f, 1.3f, 0.32f),
                PartPose.offset(0.85f, 0.6f, -4.3f));
        p127.addOrReplaceChild("hood_l", CubeListBuilder.create().texOffs(67, 49).addBox(0.0f, -1.7f, 0.0f, 1.9f, 3.4f, 0.0f),
                PartPose.offsetAndRotation(1.5f, -0.2f, 0.2f, 0.0f, -0.35f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
