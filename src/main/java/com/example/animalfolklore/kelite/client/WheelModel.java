package com.example.animalfolklore.kelite.client;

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

/** 와뉴도 (64x64): 불타는 소달구지 바퀴(테·살 여덟) 한가운데 성난 남자의 얼굴. 굴러갈 때 바퀴가 돈다. */
public class WheelModel extends EntityModel<EliteRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("wanyudo"), "main");
    private final ModelPart wheel;

    public WheelModel(ModelPart root) {
        super(root);
        this.wheel = root.getChild("hub").getChild("wheel");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition hub = mesh.getRoot().addOrReplaceChild("hub", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -5, -3, 10, 10, 6), PartPose.offset(0, 9, 0));
        PartDefinition wheel = hub.addOrReplaceChild("wheel", CubeListBuilder.create(), PartPose.ZERO);
        for (int i = 0; i < 8; i++) {
            float a = i * Mth.PI / 4;
            wheel.addOrReplaceChild("rim" + i, CubeListBuilder.create().texOffs(0, 16).addBox(-6, 13, -1.5f, 12, 2, 3), PartPose.rotation(0, 0, a));
            wheel.addOrReplaceChild("spoke" + i, CubeListBuilder.create().texOffs(32, 16).addBox(-0.5f, 5, -0.5f, 1, 8, 1), PartPose.rotation(0, 0, a));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        this.wheel.zRot = s.flag ? s.ageInTicks * 0.6f : s.walkAnimationPos * 0.3f;
    }
}
