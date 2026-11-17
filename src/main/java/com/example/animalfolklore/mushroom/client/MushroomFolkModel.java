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

/** 버섯 백성 (텍스처 64x64): 짧은 다리, 굵은 대(얼굴은 대 위쪽), 넓은 갓 두 겹, 작은 팔. 보로비크는 갓 위에 왕관. 렌더러가 종류마다 크기를 바꾼다. */
public class MushroomFolkModel extends EntityModel<FolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("mushroom_folk"), "main");
    private final ModelPart body, cap, crown, rightArm, leftArm, rightLeg, leftLeg;

    public MushroomFolkModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.cap = this.body.getChild("cap");
        this.crown = this.cap.getChild("crown");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -12, -3.5f, 8, 12, 7), PartPose.offset(0, 19, 0));
        PartDefinition cap = body.addOrReplaceChild("cap", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-7, -5, -7, 14, 5, 14)
                .texOffs(0, 39).addBox(-5, -8, -5, 10, 3, 10), PartPose.offset(0, -11, 0));
        cap.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(40, 39).addBox(-3, -3, -3, 6, 3, 6), PartPose.offset(0, -8, 0));
        body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(30, 0).addBox(-2, 0, -1, 2, 7, 2), PartPose.offset(-4, -10, 0));
        body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(30, 0).mirror().addBox(0, 0, -1, 2, 7, 2), PartPose.offset(4, -10, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(38, 0).addBox(-1.5f, 0, -1.5f, 3, 5, 3), PartPose.offset(-2, 19, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(38, 0).mirror().addBox(-1.5f, 0, -1.5f, 3, 5, 3), PartPose.offset(2, 19, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(FolkRenderState s) {
        super.setupAnim(s);
        float walk = s.walkAnimationPos, amt = Math.min(1.0f, s.walkAnimationSpeed);
        this.crown.visible = s.kind == WarFolkEntity.Kind.BOROVIK;
        this.rightLeg.xRot = Mth.cos(walk * 0.9f) * 1.2f * amt;
        this.leftLeg.xRot = Mth.cos(walk * 0.9f + Mth.PI) * 1.2f * amt;
        this.body.zRot = Mth.cos(walk * 0.9f) * 0.08f * amt;
        this.body.yRot = s.yRot * Mth.DEG_TO_RAD * 0.5f;
        this.cap.yRot = s.yRot * Mth.DEG_TO_RAD * 0.3f;
        this.cap.xRot = s.xRot * Mth.DEG_TO_RAD * 0.3f;
        this.rightArm.xRot = Mth.cos(walk * 0.9f + Mth.PI) * 0.8f * amt;
        this.leftArm.xRot = Mth.cos(walk * 0.9f) * 0.8f * amt;
        this.rightArm.zRot = 0.2f;
        this.leftArm.zRot = -0.2f;
        if (s.atWar) { this.rightArm.xRot -= 0.6f; }
        if (s.attackTime > 0) {
            float a = Mth.sin(s.attackTime * Mth.PI);
            this.rightArm.xRot = -2.2f * a;
            this.leftArm.xRot = -2.2f * a;
        }
    }
}
