package com.example.animalfolklore.wfolk.client;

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

/** 가라카사 오바케 (64x64): 세 겹으로 접힌 기름종이 우산 갓(앞에 외눈), 대나무 손잡이 외다리에 게다 한 짝, 갓 밑으로 늘어진 혀. */
public class KarakasaModel extends EntityModel<WfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("karakasa"), "main");
    private final ModelPart canopy, leg, tongue;

    public KarakasaModel(ModelPart root) {
        super(root);
        this.canopy = root.getChild("canopy");
        this.leg = root.getChild("leg");
        this.tongue = this.canopy.getChild("tongue");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition c = root.addOrReplaceChild("canopy", CubeListBuilder.create().texOffs(0, 0).addBox(-8, 0, -8, 16, 2, 16)
                .texOffs(0, 18).addBox(-6, -2, -6, 12, 2, 12).texOffs(0, 32).addBox(-3, -4, -3, 6, 2, 6).texOffs(24, 32).addBox(-0.5f, -7, -0.5f, 1, 3, 1), PartPose.offset(0, 9, 0));
        c.addOrReplaceChild("tongue", CubeListBuilder.create().texOffs(50, 32).addBox(-1, 0, -4, 2, 1, 4), PartPose.offsetAndRotation(0, 2, -5, -0.6f, 0, 0));
        root.addOrReplaceChild("leg", CubeListBuilder.create().texOffs(28, 32).addBox(-1, 0, -1, 2, 12, 2).texOffs(36, 32).addBox(-1.5f, 12, -2.5f, 3, 1, 4), PartPose.offset(0, 11, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(WfolkRenderState s) {
        super.setupAnim(s);
        this.canopy.yRot = s.yRot * Mth.DEG_TO_RAD * 0.3f;
        this.canopy.zRot = Mth.sin(s.walkAnimationPos * 0.8f) * s.walkAnimationSpeed * 0.2f;
        this.leg.xRot = Mth.sin(s.walkAnimationPos * 0.8f) * s.walkAnimationSpeed * 0.3f;
        this.tongue.xRot = -0.6f + Mth.sin(s.ageInTicks * 0.2f) * 0.15f - Mth.sin(s.attackTime * Mth.PI) * 0.9f;
        this.tongue.zScale = 1.0f + Mth.sin(s.attackTime * Mth.PI) * 1.5f;
    }
}
