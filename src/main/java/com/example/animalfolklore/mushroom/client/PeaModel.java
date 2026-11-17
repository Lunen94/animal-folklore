package com.example.animalfolklore.mushroom.client;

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
import com.example.animalfolklore.mushroom.WarFolkEntity;

/** 완두콩 병사·차르 (텍스처 64x64): 둥근 완두콩 머리에 꼬투리 투구, 꼬투리 몸통. 차르는 투구 대신 왕관, 흰 수염, 붉은 망토. */
public class PeaModel extends EntityModel<FolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("pea_folk"), "main");
    private final ModelPart head, helmet, crown, beard, cape, rightArm, leftArm, rightLeg, leftLeg;

    public PeaModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.helmet = this.head.getChild("helmet");
        this.crown = this.head.getChild("crown");
        this.beard = this.head.getChild("beard");
        ModelPart body = root.getChild("body");
        this.cape = body.getChild("cape");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8), PartPose.offset(0, 9, 0));
        head.addOrReplaceChild("helmet", CubeListBuilder.create().texOffs(0, 16).addBox(-4.5f, -2, -4.5f, 9, 3, 9)
                .texOffs(36, 16).addBox(-0.5f, -5, -2, 1, 3, 4), PartPose.offset(0, -7, 0));
        head.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(32, 0).addBox(-3.5f, -3, -3.5f, 7, 3, 7), PartPose.offset(0, -8, 0));
        head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(48, 28).addBox(-3, 0, 0, 6, 6, 0), PartPose.offset(0, -2, -4.1f));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 28).addBox(-3, 0, -2.5f, 6, 10, 5), PartPose.offset(0, 9, 0));
        body.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(22, 28).addBox(-5, 0, 0, 10, 13, 0), PartPose.offsetAndRotation(0, 0, 2.6f, 0.08f, 0, 0));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 44).addBox(-2, 0, -1, 2, 8, 2), PartPose.offset(-3, 10, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 44).mirror().addBox(0, 0, -1, 2, 8, 2), PartPose.offset(3, 10, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(8, 44).addBox(-1, 0, -1, 2, 5, 2), PartPose.offset(-1.5f, 19, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(8, 44).mirror().addBox(-1, 0, -1, 2, 5, 2), PartPose.offset(1.5f, 19, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(FolkRenderState s) {
        super.setupAnim(s);
        boolean tsar = s.kind == WarFolkEntity.Kind.TSAR_GOROKH;
        this.helmet.visible = !tsar;
        this.crown.visible = tsar;
        this.beard.visible = tsar;
        this.cape.visible = tsar;
        float walk = s.walkAnimationPos, amt = Math.min(1.0f, s.walkAnimationSpeed);
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        this.rightLeg.xRot = Mth.cos(walk * 0.8f) * 1.1f * amt;
        this.leftLeg.xRot = Mth.cos(walk * 0.8f + Mth.PI) * 1.1f * amt;
        this.rightArm.xRot = Mth.cos(walk * 0.8f + Mth.PI) * 0.7f * amt;
        this.leftArm.xRot = Mth.cos(walk * 0.8f) * 0.7f * amt;
        this.cape.xRot = 0.08f + amt * 0.4f;
        if (s.atWar && !tsar) this.rightArm.xRot = -1.4f;   // 겨누는 자세
        if (s.attackTime > 0) {
            float a = Mth.sin(s.attackTime * Mth.PI);
            this.rightArm.xRot = -2.4f * a;
        }
    }
}
