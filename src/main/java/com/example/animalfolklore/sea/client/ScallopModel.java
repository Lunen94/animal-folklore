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

/** 가리비 (텍스처 32x32): 아래 껍데기 + 뒤쪽 경첩으로 열리는 위 껍데기 + 안쪽 살·파란 눈 줄. */
public class ScallopModel extends EntityModel<SeaFishRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("scallop"), "main");
    private final ModelPart top;

    public ScallopModel(ModelPart root) {
        super(root);
        this.top = root.getChild("bottom").getChild("top");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition bottom = root.addOrReplaceChild("bottom",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.5f, -1.0f, -3.0f, 7, 1, 6)
                        .texOffs(0, 14).addBox(-1.5f, -1.0f, 3.0f, 3, 1, 1)                 // 경첩 귀
                        .texOffs(0, 18).addBox(-3.0f, -2.0f, -2.5f, 6, 1, 5),               // 안쪽 살·눈 줄
                PartPose.offset(0, 24.0f, 0));
        bottom.addOrReplaceChild("top",
                CubeListBuilder.create().texOffs(0, 7).addBox(-3.5f, -1.0f, -6.0f, 7, 1, 6)
                        .texOffs(8, 14).addBox(-1.5f, -1.0f, 0, 3, 1, 1),
                PartPose.offset(0, -1.0f, 3.0f));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void setupAnim(SeaFishRenderState state) {
        super.setupAnim(state);
        this.top.xRot = -state.open * 0.8f;
    }
}
