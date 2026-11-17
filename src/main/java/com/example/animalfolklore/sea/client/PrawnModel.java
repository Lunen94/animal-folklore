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

/** 대하 (텍스처 32x32): 머리가슴 + 배 마디 3개 + 꼬리 부채 + 긴 더듬이 + 다리. 앞(-Z)이 머리. */
public class PrawnModel extends EntityModel<SeaFishRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("prawn"), "main");
    private final ModelPart seg1, seg2, seg3, fan, antL, antR;
    private final ModelPart[] legs = new ModelPart[4];

    public PrawnModel(ModelPart root) {
        super(root);
        ModelPart head = root.getChild("head");
        this.seg1 = head.getChild("seg1");
        this.seg2 = this.seg1.getChild("seg2");
        this.seg3 = this.seg2.getChild("seg3");
        this.fan = this.seg3.getChild("fan");
        this.antL = head.getChild("ant_l");
        this.antR = head.getChild("ant_r");
        for (int i = 0; i < 4; i++) this.legs[i] = head.getChild("leg" + i);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.5f, -1.5f, -4.0f, 3, 3, 4)
                        .texOffs(14, 0).addBox(-0.5f, -1.0f, -6.0f, 1, 1, 2),          // 뿔(액각)
                PartPose.offset(0, 22.0f, -1.0f));
        PartDefinition s1 = head.addOrReplaceChild("seg1", CubeListBuilder.create().texOffs(0, 7).addBox(-1.5f, -1.4f, 0, 3, 3, 2), PartPose.ZERO);
        PartDefinition s2 = s1.addOrReplaceChild("seg2", CubeListBuilder.create().texOffs(10, 7).addBox(-1.0f, -1.2f, 0, 2, 2, 2), PartPose.offset(0, 0.2f, 2.0f));
        PartDefinition s3 = s2.addOrReplaceChild("seg3", CubeListBuilder.create().texOffs(18, 7).addBox(-1.0f, -1.0f, 0, 2, 2, 2), PartPose.offset(0, 0.2f, 2.0f));
        s3.addOrReplaceChild("fan", CubeListBuilder.create().texOffs(0, 12).addBox(-2.0f, 0, 0, 4, 0, 3), PartPose.offset(0, 0, 2.0f));
        head.addOrReplaceChild("ant_l", CubeListBuilder.create().texOffs(0, 16).addBox(0, 0, -9.0f, 0, 1, 9), PartPose.offsetAndRotation(0.5f, -1.0f, -4.0f, 0.3f, 0.25f, 0));
        head.addOrReplaceChild("ant_r", CubeListBuilder.create().texOffs(0, 16).addBox(0, 0, -9.0f, 0, 1, 9), PartPose.offsetAndRotation(-0.5f, -1.0f, -4.0f, 0.3f, -0.25f, 0));
        for (int i = 0; i < 4; i++) {
            float side = i % 2 == 0 ? 1 : -1;
            head.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(20, 0).addBox(0, 0, -0.5f, 0, 2, 1),
                    PartPose.offsetAndRotation(side * 1.2f, 1.5f, -3.0f + (i / 2) * 1.5f, 0, 0, side * 0.5f));
        }
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void setupAnim(SeaFishRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float flex = state.inWater ? 0.12f : 0.35f;
        this.seg1.xRot = Mth.sin(t * 0.3f) * flex;
        this.seg2.xRot = Mth.sin(t * 0.3f - 0.6f) * flex;
        this.seg3.xRot = Mth.sin(t * 0.3f - 1.2f) * flex;
        this.fan.xRot = Mth.sin(t * 0.3f - 1.8f) * flex * 1.5f;
        this.antL.yRot = 0.25f + Mth.sin(t * 0.13f) * 0.12f;
        this.antR.yRot = -0.25f - Mth.sin(t * 0.11f + 1) * 0.12f;
        for (int i = 0; i < 4; i++) this.legs[i].xRot = Mth.sin(t * 0.8f + i * 1.3f) * 0.5f;
    }
}
