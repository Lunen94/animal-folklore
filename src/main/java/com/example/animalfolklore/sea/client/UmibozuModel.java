package com.example.animalfolklore.sea.client;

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

/** 우미보즈 (텍스처 128x64): 둥근 중머리와 넓은 어깨만 물 위로 드러난 거인. 렌더러가 4배로 키워 그린다. */
public class UmibozuModel extends EntityModel<SeaMobRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("umibozu"), "main");
    private final ModelPart head, body, rightArm, leftArm;

    public UmibozuModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition body = mesh.getRoot().addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-8, 0, -5, 16, 14, 10), PartPose.offset(0, 10, 0));
        body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 24).addBox(-6, -12, -6, 12, 12, 12)
                        .texOffs(52, 24).addBox(-5, -14, -5, 10, 2, 10),
                PartPose.offset(0, 1, 0));
        body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(56, 0).addBox(-3, -2, -3, 6, 16, 6), PartPose.offset(-11, 3, 0));
        body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(56, 0).mirror().addBox(-3, -2, -3, 6, 16, 6), PartPose.offset(11, 3, 0));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(SeaMobRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        this.body.xRot = Mth.sin(t * 0.03f) * 0.04f;
        this.body.zRot = Mth.sin(t * 0.025f) * 0.05f;
        this.head.yRot = Mth.clamp(s.yRot, -40, 40) * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD * 0.5f;
        this.rightArm.xRot = Mth.sin(t * 0.04f) * 0.1f;
        this.leftArm.xRot = -Mth.sin(t * 0.04f) * 0.1f;
        this.rightArm.zRot = 0.15f;
        this.leftArm.zRot = -0.15f;
        if (s.attackTime > 0) {
            // 물 밖으로 두 팔을 치켜들었다 내리친다
            float a = Mth.sin(s.attackTime * Mth.PI);
            this.rightArm.xRot = -2.8f * a;
            this.leftArm.xRot = -2.8f * a;
        }
    }
}
