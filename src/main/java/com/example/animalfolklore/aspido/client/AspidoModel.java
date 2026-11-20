package com.example.animalfolklore.aspido.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.aspido.AspidochelonEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 아스피도켈론의 머리·지느러미발·꼬리 (등딱지는 등에 진 섬 블록이 대신한다). 렌더러가 4배로 키운다 (1칸 = 1/4 블록).
 * 앞이 -z. 등딱지(섬) 반지름 약 7.5블록 = 30칸.
 */
public class AspidoModel extends EntityModel<AspidoRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("aspidochelone"), "main");
    private final ModelPart head, jaw, frontR, frontL, backR, backL, tail;

    public AspidoModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.frontR = root.getChild("front_r");
        this.frontL = root.getChild("front_l");
        this.backR = root.getChild("back_r");
        this.backL = root.getChild("back_l");
        this.tail = root.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-8, -6, -14, 16, 10, 14),
                PartPose.offset(0, 14, -28));
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(60, 0).addBox(-7, 0, -13, 14, 3, 13), PartPose.offset(0, 4, -1));
        root.addOrReplaceChild("front_r", CubeListBuilder.create().texOffs(0, 26).addBox(-30, -2, -6, 30, 4, 12), PartPose.offset(-24, 18, -16));
        root.addOrReplaceChild("front_l", CubeListBuilder.create().texOffs(0, 26).mirror().addBox(0, -2, -6, 30, 4, 12), PartPose.offset(24, 18, -16));
        root.addOrReplaceChild("back_r", CubeListBuilder.create().texOffs(0, 42).addBox(-18, -2, -5, 18, 4, 10), PartPose.offset(-22, 19, 20));
        root.addOrReplaceChild("back_l", CubeListBuilder.create().texOffs(0, 42).mirror().addBox(0, -2, -5, 18, 4, 10), PartPose.offset(22, 19, 20));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 56).addBox(-3, -2, 0, 6, 4, 10), PartPose.offset(0, 19, 28));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(AspidoRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        float swim = Mth.sin(t * 0.05f);
        this.frontR.zRot = 0.25f + swim * 0.35f;
        this.frontL.zRot = -0.25f - swim * 0.35f;
        this.frontR.yRot = swim * 0.3f;
        this.frontL.yRot = -swim * 0.3f;
        this.backR.zRot = 0.1f - swim * 0.2f;
        this.backL.zRot = -0.1f + swim * 0.2f;
        this.tail.yRot = Mth.sin(t * 0.04f) * 0.2f;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD * 0.5f;
        this.head.xRot = Mth.sin(t * 0.03f) * 0.05f;
        this.jaw.xRot = 0.05f;
        switch (s.cast) {
            case AspidochelonEntity.SUCK -> this.jaw.xRot = 0.75f;
            case AspidochelonEntity.BITE -> this.jaw.xRot = Mth.abs(Mth.sin(t * 0.6f)) * 0.8f;
            case AspidochelonEntity.VINES, AspidochelonEntity.COLLAPSE -> {
                this.head.xRot = -0.3f;
                this.jaw.xRot = 0.4f;
            }
            case AspidochelonEntity.GEYSER -> this.head.xRot = 0.25f;
            default -> { }
        }
    }
}
