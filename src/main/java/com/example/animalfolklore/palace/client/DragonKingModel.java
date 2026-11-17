package com.example.animalfolklore.palace.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import com.example.animalfolklore.palace.DragonKingEntity;

/**
 * 용왕 (텍스처 128x128): 용의 머리(주둥이·아래턱·뿔 둘·수염·갈기·턱수염)에 면류관, 붉은 곤룡포(소매 넓은 팔·긴 치마),
 * 오른손에 금 홀, 왼손에 여의주. 사람 크기로 그리고 렌더러가 2.2배로 키운다.
 */
public class DragonKingModel extends EntityModel<PalaceRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("dragon_king"), "main");
    private final ModelPart head, jaw, body, rightArm, leftArm, rightFoot, leftFoot, skirt, whiskerR, whiskerL, mane;

    public DragonKingModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.mane = this.head.getChild("mane");
        this.whiskerR = this.head.getChild("whisker_r");
        this.whiskerL = this.head.getChild("whisker_l");
        this.body = root.getChild("body");
        this.skirt = this.body.getChild("skirt");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightFoot = root.getChild("right_foot");
        this.leftFoot = root.getChild("left_foot");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8)
                .texOffs(32, 0).addBox(-3, -5, -9, 6, 4, 5), PartPose.ZERO);
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(32, 10).addBox(-2.5f, 0, -5, 5, 2, 5), PartPose.offset(0, -1, -4));
        head.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(56, 0).addBox(-0.5f, -6, -0.5f, 1, 6, 1),
                PartPose.offsetAndRotation(-2.5f, -8, 1, -0.7f, 0, -0.25f));
        head.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(56, 0).mirror().addBox(-0.5f, -6, -0.5f, 1, 6, 1),
                PartPose.offsetAndRotation(2.5f, -8, 1, -0.7f, 0, 0.25f));
        head.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(64, 0).addBox(-5, 0, 0, 10, 12, 0), PartPose.offset(0, -8, 4.1f));
        head.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(84, 0).addBox(-5, -2, -5, 10, 2, 10)
                .texOffs(64, 12).addBox(-5, 0, -5.2f, 10, 4, 0), PartPose.offset(0, -8, 0));
        head.addOrReplaceChild("whisker_r", CubeListBuilder.create().texOffs(0, 120).addBox(-8, -0.5f, 0, 8, 1, 0),
                PartPose.offsetAndRotation(-3, -3, -8, 0, 0.5f, 0.3f));
        head.addOrReplaceChild("whisker_l", CubeListBuilder.create().texOffs(0, 120).mirror().addBox(0, -0.5f, 0, 8, 1, 0),
                PartPose.offsetAndRotation(3, -3, -8, 0, -0.5f, -0.3f));
        head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(100, 18).addBox(-2, 0, 0, 4, 6, 0), PartPose.offset(0, 1, -7));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 18).addBox(-5, 0, -3, 10, 12, 6), PartPose.ZERO);
        body.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(0, 38).addBox(-6, 0, -4, 12, 10, 8), PartPose.offset(0, 12, 0));
        PartDefinition ra = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 18).addBox(-3, -2, -2.5f, 4, 12, 5),
                PartPose.offset(-6, 2, 0));
        ra.addOrReplaceChild("scepter", CubeListBuilder.create().texOffs(80, 18).addBox(-0.5f, -12, -0.5f, 1, 14, 1),
                PartPose.offsetAndRotation(-1, 10, -1, -0.35f, 0, 0));
        PartDefinition la = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(60, 18).addBox(-1, -2, -2.5f, 4, 12, 5),
                PartPose.offset(6, 2, 0));
        la.addOrReplaceChild("pearl", CubeListBuilder.create().texOffs(86, 18).addBox(-1.5f, 0, -1.5f, 3, 3, 3), PartPose.offset(1, 10, -2.5f));
        root.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(42, 38).addBox(-2, 0, -3, 4, 2, 5), PartPose.offset(-2.5f, 22, 0));
        root.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(42, 38).mirror().addBox(-2, 0, -3, 4, 2, 5), PartPose.offset(2.5f, 22, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(PalaceRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        this.jaw.xRot = (s.angry ? 0.15f : 0.05f) + Mth.sin(t * 0.07f) * 0.04f;
        this.mane.xRot = 0.1f + Mth.sin(t * 0.06f) * 0.06f;
        this.whiskerR.yRot = 0.5f + Mth.sin(t * 0.08f) * 0.15f;
        this.whiskerL.yRot = -0.5f - Mth.sin(t * 0.08f + 1.0f) * 0.15f;
        float walk = s.walkAnimationPos, amt = Math.min(1.0f, s.walkAnimationSpeed);
        this.rightFoot.xRot = Mth.cos(walk * 0.6662f) * 1.0f * amt;
        this.leftFoot.xRot = Mth.cos(walk * 0.6662f + Mth.PI) * 1.0f * amt;
        this.skirt.xRot = 0;
        this.rightArm.xRot = -0.15f + Mth.cos(walk * 0.6662f + Mth.PI) * 0.4f * amt + Mth.sin(t * 0.05f) * 0.03f;
        this.leftArm.xRot = -0.45f + Mth.cos(walk * 0.6662f) * 0.3f * amt;
        this.rightArm.zRot = 0.08f;
        this.leftArm.zRot = -0.08f;
        this.rightArm.yRot = 0;
        this.leftArm.yRot = 0;
        switch (s.cast) {
            case DragonKingEntity.CAST_WAVE -> { this.rightArm.xRot = -2.6f; this.leftArm.xRot = -2.6f; }
            case DragonKingEntity.CAST_GEYSER -> { this.rightArm.xRot = -3.0f; this.leftArm.xRot = -3.0f; this.rightArm.zRot = 0.5f; this.leftArm.zRot = -0.5f; }
            case DragonKingEntity.CAST_WRATH -> { this.rightArm.xRot = -3.1f; this.leftArm.xRot = -1.2f; }
            case DragonKingEntity.CAST_SUMMON -> { this.rightArm.zRot = 1.3f; this.leftArm.zRot = -1.3f; this.rightArm.xRot = -0.4f; this.leftArm.xRot = -0.4f; }
            default -> { }
        }
        if (s.attackTime > 0) {
            float a = Mth.sin(s.attackTime * Mth.PI);
            this.rightArm.xRot = -2.4f + a * 2.2f;
        }
    }
}
