package com.example.animalfolklore.kfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 사람꼴 귀신 넷 (텍스처 64x64, 좌표계 Y=24 지면, 앞 -Z):
 * 손각시(흰 소복 저고리·치마, 긴 머리 뒤로 땋은 머리에 붉은 댕기, 발 없이 떠다님) · 몽달귀신(흰 바지저고리, 총각 댕기머리)
 * · 객귀(헤진 옷, 삿갓, 허리춤의 바가지) · 아귀(바늘 같은 목, 앙상한 팔다리, 불룩한 배).
 * UV는 tools/kfolk_gen.py 와 같아야 한다.
 */
public class KHumanoidModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation SON_GAKSI = new ModelLayerLocation(AnimalFolklore.id("son_gaksi"), "main");
    public static final ModelLayerLocation MONGDAL = new ModelLayerLocation(AnimalFolklore.id("mongdal_ghost"), "main");
    public static final ModelLayerLocation GAEKGWI = new ModelLayerLocation(AnimalFolklore.id("gaekgwi"), "main");
    public static final ModelLayerLocation AGWI = new ModelLayerLocation(AnimalFolklore.id("agwi"), "main");

    private final ModelPart head, body, rightArm, leftArm, rightLeg, leftLeg;
    private final boolean floating, clawing;

    public KHumanoidModel(ModelPart root, boolean floating, boolean clawing) {
        super(root);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.floating = floating;
        this.clawing = clawing;
    }

    /** 머리·몸·팔·다리 기본 (팔은 3x12x3). */
    private static PartDefinition base(MeshDefinition mesh, boolean legs) {
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f), PartPose.offset(0, 0, 0));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f), PartPose.offset(0, 0, 0));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-1.5f, -2.0f, -1.5f, 3.0f, 12.0f, 3.0f), PartPose.offset(-5.5f, 2.0f, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.5f, -2.0f, -1.5f, 3.0f, 12.0f, 3.0f), PartPose.offset(5.5f, 2.0f, 0));
        CubeListBuilder leg = legs ? CubeListBuilder.create().texOffs(0, 16).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f) : CubeListBuilder.create();
        root.addOrReplaceChild("right_leg", leg, PartPose.offset(-2.0f, 12.0f, 0));
        CubeListBuilder leg2 = legs ? CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f) : CubeListBuilder.create();
        root.addOrReplaceChild("left_leg", leg2, PartPose.offset(2.0f, 12.0f, 0));
        return root;
    }

    /** 뒤로 늘어뜨린 땋은 머리 끝에 댕기. */
    private static void braid(PartDefinition head, float length) {
        PartDefinition b = head.addOrReplaceChild("braid", CubeListBuilder.create().texOffs(52, 32).addBox(-1.0f, 0.0f, 0.0f, 2.0f, length, 2.0f),
                PartPose.offsetAndRotation(0, -3.0f, 3.5f, 0.12f, 0, 0));
        b.addOrReplaceChild("ribbon", CubeListBuilder.create().texOffs(52, 46).addBox(-1.5f, 0.0f, -0.5f, 3.0f, 4.0f, 1.0f),
                PartPose.offset(0, length - 1.0f, 1.0f));
    }

    public static LayerDefinition sonGaksi() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = base(mesh, false);
        PartDefinition head = root.getChild("head");
        head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(34, 32).addBox(-4.0f, 0.0f, 0.0f, 8.0f, 16.0f, 1.0f), PartPose.offset(0, -8.0f, 4.0f));
        braid(head, 10.0f);
        root.getChild("body").addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(0, 32).addBox(-5.0f, 0.0f, -3.5f, 10.0f, 14.0f, 7.0f), PartPose.offset(0, 6.0f, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition mongdal() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = base(mesh, true);
        braid(root.getChild("head"), 12.0f);
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition gaekgwi() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = base(mesh, true);
        PartDefinition head = root.getChild("head");
        PartDefinition hat = head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(0, 40).addBox(-5.5f, 0.0f, -5.5f, 11.0f, 1.0f, 11.0f), PartPose.offset(0, -8.5f, 0));
        hat.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(44, 40).addBox(-2.5f, -2.0f, -2.5f, 5.0f, 2.0f, 5.0f), PartPose.ZERO);
        root.getChild("body").addOrReplaceChild("gourd", CubeListBuilder.create().texOffs(34, 32).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 4.0f, 3.0f),
                PartPose.offsetAndRotation(4.5f, 9.0f, -1.0f, 0, 0, -0.2f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition agwi() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0f, -6.0f, -3.0f, 6.0f, 6.0f, 6.0f), PartPose.offset(0, 0, -1.0f));
        head.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 4.0f, 2.0f), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-3.0f, 0.0f, -2.0f, 6.0f, 5.0f, 4.0f), PartPose.offset(0, 4.0f, 0));
        body.addOrReplaceChild("belly", CubeListBuilder.create().texOffs(0, 32).addBox(-5.0f, 0.0f, -5.5f, 10.0f, 9.0f, 9.0f), PartPose.offset(0, 4.0f, 0));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-1.0f, -1.0f, -1.0f, 2.0f, 14.0f, 2.0f), PartPose.offset(-4.0f, 5.0f, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0f, -1.0f, -1.0f, 2.0f, 14.0f, 2.0f), PartPose.offset(4.0f, 5.0f, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 11.0f, 2.0f), PartPose.offset(-2.0f, 13.0f, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.0f, 0.0f, -1.0f, 2.0f, 11.0f, 2.0f), PartPose.offset(2.0f, 13.0f, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        float pos = s.walkAnimationPos, spd = s.walkAnimationSpeed;
        float swing = Mth.cos(pos * 0.6662f) * spd;
        this.rightLeg.xRot = swing * 1.2f;
        this.leftLeg.xRot = -swing * 1.2f;
        this.rightArm.xRot = -swing * 0.9f;
        this.leftArm.xRot = swing * 0.9f;
        this.rightArm.zRot = this.leftArm.zRot = 0;
        if (this.floating) {
            float bob = Mth.sin(s.ageInTicks * 0.08f) * 1.2f;
            for (ModelPart p : new ModelPart[]{this.head, this.body, this.rightArm, this.leftArm}) p.y += bob - 2.0f;
            this.body.xRot = 0.08f;
        }
        if (s.hunting && this.clawing) {   // 팔을 앞으로 뻗고 다가온다
            float sway = Mth.sin(s.ageInTicks * 0.1f) * 0.06f;
            this.rightArm.xRot = -1.35f + sway;
            this.leftArm.xRot = -1.35f - sway;
        }
        if (s.attackTime > 0) {
            float a = Mth.sin(s.attackTime * Mth.PI);
            this.rightArm.xRot -= a * 1.1f;
            this.leftArm.xRot -= a * 0.8f;
            this.body.yRot = a * 0.2f;
        }
        if (s.wedding) {   // 혼례: 두 손을 모으고 고개를 숙인다
            this.rightArm.xRot = this.leftArm.xRot = -0.7f;
            this.rightArm.zRot = 0.35f;
            this.leftArm.zRot = -0.35f;
            this.head.xRot = 0.35f;
        }
    }
}
