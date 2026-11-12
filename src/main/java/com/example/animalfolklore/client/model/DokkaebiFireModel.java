package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.DokkaebiFireRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** 도깨비불 모델 (텍스처 64x32): 흰 심지 + 푸른 불꽃 껍질 + 위로 일렁이는 불꽃 혀. */
public class DokkaebiFireModel extends EntityModel<DokkaebiFireRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("dokkaebi_fire"), "main");

    private final ModelPart flame;
    private final ModelPart shell;
    private final ModelPart[] tongues = new ModelPart[3];

    public DokkaebiFireModel(ModelPart root) {
        super(root);
        this.flame = root.getChild("flame");
        this.shell = this.flame.getChild("shell");
        for (int i = 0; i < 3; i++) {
            this.tongues[i] = this.flame.getChild("tongue_" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition flame = root.addOrReplaceChild("flame",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.0f, -2.0f, -2.0f, 4.0f, 4.0f, 4.0f),
                PartPose.offset(0.0f, 20.0f, 0.0f));
        flame.addOrReplaceChild("shell",
                CubeListBuilder.create().texOffs(16, 0).addBox(-3.0f, -3.0f, -3.0f, 6.0f, 6.0f, 6.0f),
                PartPose.ZERO);
        float[][] at = {{0.0f, 0.0f}, {-1.5f, 1.0f}, {1.5f, -1.0f}};
        for (int i = 0; i < 3; i++) {
            flame.addOrReplaceChild("tongue_" + i,
                    CubeListBuilder.create().texOffs(i == 0 ? 40 : 48, 0)
                            .addBox(i == 0 ? -1.0f : -0.5f, i == 0 ? -4.0f : -3.0f, i == 0 ? -1.0f : -0.5f,
                                    i == 0 ? 2.0f : 1.0f, i == 0 ? 4.0f : 3.0f, i == 0 ? 2.0f : 1.0f),
                    PartPose.offset(at[i][0], -3.0f, at[i][1]));
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(DokkaebiFireRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        this.flame.y = 20.0f + Mth.sin(t * 0.15f) * 1.2f;   // 둥실둥실
        this.flame.yRot = t * 0.08f;
        this.shell.yRot = -t * 0.17f;
        this.shell.xRot = Mth.sin(t * 0.11f) * 0.3f;
        for (int i = 0; i < 3; i++) {                       // 불꽃 혀가 일렁인다
            float s = 0.8f + Mth.sin(t * 0.5f + i * 2.1f) * 0.3f;
            this.tongues[i].yScale = s;
            this.tongues[i].xRot = Mth.sin(t * 0.3f + i) * 0.25f;
        }
    }
}
