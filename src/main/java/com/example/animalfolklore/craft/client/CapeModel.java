package com.example.animalfolklore.craft.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

/** 검은 물결비단 망토: 어깨에서 등 뒤로 늘어진 비단 한 장 (64×32). 걸으면 뒤로 날린다. */
public class CapeModel extends EntityModel<HumanoidRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("black_wave_silk_cape"), "main");
    private final ModelPart body, cape;

    public CapeModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.cape = this.body.getChild("cape");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(0, 0).addBox(-5.5f, 0, 0, 11, 18, 1), PartPose.offset(0, 0.2f, 3.1f));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(HumanoidRenderState state) {
        super.setupAnim(state);
        if (state.isCrouching) {
            this.body.xRot = 0.5f;
            this.body.y = 3.2f;
        }
        this.cape.xRot = 0.08f + Math.min(0.75f, state.walkAnimationSpeed * 0.9f);
    }
}
