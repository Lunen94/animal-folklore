package com.example.animalfolklore.craft.client;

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
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

/** 가벼운 흰 범 허리띠: 허리를 두른 흰 털 띠 + 앞에 매단 발톱 하나 (32×32). */
public class BeltModel extends EntityModel<HumanoidRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("light_white_tiger_belt"), "main");
    private final ModelPart body;

    public BeltModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("belt", CubeListBuilder.create().texOffs(0, 0).addBox(-4, 9.5f, -2, 8, 2, 4, new CubeDeformation(0.75f)), PartPose.ZERO);
        body.addOrReplaceChild("fang", CubeListBuilder.create().texOffs(0, 12).addBox(-0.5f, 11.2f, -3.6f, 1, 3, 1), PartPose.ZERO);
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void setupAnim(HumanoidRenderState state) {
        super.setupAnim(state);
        if (state.isCrouching) {
            this.body.xRot = 0.5f;
            this.body.y = 3.2f;
        }
    }
}
