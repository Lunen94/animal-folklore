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

/**
 * 푸카 (128x64): 세 모습을 한 모델에 두고 모습 번호로 보이는 것을 고른다.
 * 말(검은 몸·갈기·붉은 눈) (0,0) · 염소(굽은 뿔·수염) (0,30) · 토끼(큰 귀) (40,30). 다리 넷 (64,0)·말 목 (64,16)은 말·염소가 같이 쓴다.
 */
public class PookaModel extends EntityModel<EliteRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("pooka"), "main");
    private final ModelPart horse, goat, hare, horseNeck;
    private final ModelPart[] legs = new ModelPart[4];

    public PookaModel(ModelPart root) {
        super(root);
        this.horse = root.getChild("horse");
        this.horseNeck = this.horse.getChild("neck");
        this.goat = root.getChild("goat");
        this.hare = root.getChild("hare");
        for (int i = 0; i < 4; i++) this.legs[i] = root.getChild("leg" + i);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition horse = root.addOrReplaceChild("horse", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -4, -9, 8, 8, 18), PartPose.offset(0, 12, 0));
        PartDefinition neck = horse.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(64, 16).addBox(-2, -9, -2, 4, 9, 4), PartPose.offsetAndRotation(0, -2, -8, 0.5f, 0, 0));
        neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 26).addBox(-2.5f, -2.5f, -7, 5, 5, 8), PartPose.offsetAndRotation(0, -8, 0, -0.5f, 0, 0));
        horse.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(52, 13).addBox(-1, 0, -1, 2, 10, 2), PartPose.offsetAndRotation(0, -3, 9, 0.5f, 0, 0));
        PartDefinition goat = root.addOrReplaceChild("goat", CubeListBuilder.create().texOffs(26, 26).addBox(-3, -3, -6, 6, 6, 12), PartPose.offset(0, 14, 0));
        PartDefinition gHead = goat.addOrReplaceChild("goat_head", CubeListBuilder.create().texOffs(0, 39).addBox(-2, -3, -5, 4, 5, 5), PartPose.offset(0, -3, -6));
        gHead.addOrReplaceChild("horns", CubeListBuilder.create().texOffs(18, 39).addBox(-2.5f, -6, -0.5f, 1, 4, 3).texOffs(18, 39).addBox(1.5f, -6, -0.5f, 1, 4, 3), PartPose.ZERO);
        gHead.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(26, 44).addBox(-0.5f, 0, -0.5f, 1, 3, 1), PartPose.offset(0, 2, -4));
        PartDefinition hare = root.addOrReplaceChild("hare", CubeListBuilder.create().texOffs(30, 44).addBox(-3, -5, -4, 6, 5, 8), PartPose.offset(0, 24, 0));
        PartDefinition hHead = hare.addOrReplaceChild("hare_head", CubeListBuilder.create().texOffs(0, 49).addBox(-2, -4, -4, 4, 4, 4), PartPose.offset(0, -4, -4));
        hHead.addOrReplaceChild("ears", CubeListBuilder.create().texOffs(16, 49).addBox(-1.5f, -6, 0, 1, 6, 1).texOffs(16, 49).addBox(0.5f, -6, 0, 1, 6, 1), PartPose.offset(0, -4, -1));
        float[][] at = {{-2.5f, -6}, {2.5f, -6}, {-2.5f, 6}, {2.5f, 6}};
        for (int i = 0; i < 4; i++) root.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(64, 0).addBox(-1.5f, 0, -1.5f, 3, 8, 3), PartPose.offset(at[i][0], 16, at[i][1]));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        this.horse.visible = s.form == 0;
        this.goat.visible = s.form == 1;
        this.hare.visible = s.form == 2;
        float swing = Mth.cos(s.walkAnimationPos * 0.6662f) * s.walkAnimationSpeed;
        for (int i = 0; i < 4; i++) {
            this.legs[i].visible = s.form != 2;
            this.legs[i].xRot = ((i == 0 || i == 3) ? swing : -swing) * 1.2f;
            this.legs[i].yScale = s.form == 1 ? 0.75f : 1.0f;
            this.legs[i].y = s.form == 1 ? 18.0f : 16.0f;
        }
        this.horseNeck.yRot = s.yRot * Mth.DEG_TO_RAD * 0.5f;
        if (s.form == 2) this.hare.y = 24.0f - Math.abs(Mth.sin(s.walkAnimationPos * 0.6f)) * s.walkAnimationSpeed * 4.0f;
    }
}
