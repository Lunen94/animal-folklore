package com.example.animalfolklore.kelite.client;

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
import net.minecraft.util.Mth;

/**
 * 네발 큰 짐승 (128x64) — 용마(말 몸에 뿔·수염·비늘 갈기, 안장) · 켄타우로스(말 몸 위에 사람 상반신·활)가 같이 쓴다.
 * UV: 몸 (0,0) 10x10x20 · 목 (0,30) 6x10x6 · 머리 (24,30) 6x6x10 · 다리 (64,0) 4x11x4 · 켄타우로스 팔 (64,16) 3x11x3 · 꼬리 (0,46) 3x12x3 · 갈기 (12,46) 2x10x6.
 */
public class QuadBeastModel extends EntityModel<EliteRenderState> {
    public static final net.minecraft.client.model.geom.ModelLayerLocation YONGMA_ARMOR = new net.minecraft.client.model.geom.ModelLayerLocation(com.example.animalfolklore.AnimalFolklore.id("yongma"), "armor");
    public static final net.minecraft.client.model.geom.ModelLayerLocation SLEIPNIR_ARMOR = new net.minecraft.client.model.geom.ModelLayerLocation(com.example.animalfolklore.AnimalFolklore.id("sleipnir"), "armor");
    public static final ModelLayerLocation YONGMA = new ModelLayerLocation(AnimalFolklore.id("yongma"), "main");
    public static final ModelLayerLocation CENTAUR = new ModelLayerLocation(AnimalFolklore.id("centaur"), "main");

    private final boolean centaur;
    private final ModelPart neck, tail;
    private final ModelPart[] legs;
    private final ModelPart saddle, rightArm, leftArm, torso;

    public QuadBeastModel(ModelPart root, boolean centaur) {
        super(root);
        this.centaur = centaur;
        ModelPart body = root.getChild("body");
        this.neck = root.getChild("neck");
        this.tail = body.getChild("tail");
        int n = root.hasChild("leg7") ? 8 : 4;
        this.legs = new ModelPart[n];
        for (int i = 0; i < n; i++) this.legs[i] = root.getChild("leg" + i);
        this.saddle = centaur ? null : body.getChild("saddle");
        this.torso = centaur ? this.neck : null;
        this.rightArm = centaur ? this.neck.getChild("right_arm") : null;
        this.leftArm = centaur ? this.neck.getChild("left_arm") : null;
    }

    public static LayerDefinition create(boolean centaur) {
        return create(centaur, false);
    }

    /** eight: 슬레이프니르처럼 다리 여덟. */
    public static LayerDefinition create(boolean centaur, boolean eight) {
        return create(centaur, eight, CubeDeformation.NONE);
    }

    /** def만큼 부풀린 같은 모양 (마갑 겹 그림용). */
    public static LayerDefinition create(boolean centaur, boolean eight, CubeDeformation def) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -5, -10, 10, 10, 20, def), PartPose.offset(0, 11, 2));
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 46).addBox(-1.5f, 0, -1.5f, 3, 12, 3, def), PartPose.offsetAndRotation(0, -4, 10, 0.5f, 0, 0));
        if (centaur) {
            // 사람 상반신: 말 가슴 위에 선다 (목 자리)
            PartDefinition torso = root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 30).addBox(-4, -12, -2, 8, 12, 4, def), PartPose.offset(0, 7, -7));
            torso.addOrReplaceChild("head", CubeListBuilder.create().texOffs(24, 30).addBox(-4, -8, -4, 8, 8, 8, def), PartPose.offset(0, -12, 0));
            PartDefinition r = torso.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(64, 16).addBox(-3, -1, -2, 3, 11, 3, def), PartPose.offset(-4, -11, 0));
            r.addOrReplaceChild("bow", CubeListBuilder.create().texOffs(12, 46).addBox(-0.5f, -6, -0.5f, 1, 12, 1, def), PartPose.offsetAndRotation(-1.5f, 9, -1, 0, 0, 0));
            torso.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(64, 16).mirror().addBox(0, -1, -2, 3, 11, 3, def), PartPose.offset(4, -11, 0));
        } else {
            PartDefinition neck = root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 30).addBox(-3, -10, -3, 6, 10, 6, def)
                    .texOffs(12, 46).addBox(-1, -10, 2, 2, 10, 6, def), PartPose.offsetAndRotation(0, 8, -7, 0.5f, 0, 0));
            PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(24, 30).addBox(-3, -3, -9, 6, 6, 10, def), PartPose.offsetAndRotation(0, -9, 0, -0.4f, 0, 0));
            head.addOrReplaceChild("horns", CubeListBuilder.create().texOffs(28, 46).addBox(-2.5f, -6, -1, 1, 4, 1, def).texOffs(28, 46).addBox(1.5f, -6, -1, 1, 4, 1, def), PartPose.ZERO);
            head.addOrReplaceChild("whiskers", CubeListBuilder.create().texOffs(32, 46).addBox(-5, 0, 0, 3, 1, 1, def).texOffs(32, 46).addBox(2, 0, 0, 3, 1, 1, def), PartPose.offset(0, 1, -8));
            body.addOrReplaceChild("saddle", CubeListBuilder.create().texOffs(40, 46).addBox(-5.5f, -1, -4, 11, 2, 8, def), PartPose.offset(0, -5, -2));
        }
        float[][] at = eight ? new float[][]{{-2.9f, -7}, {2.9f, -7}, {-2.9f, 9}, {2.9f, 9}, {-2.9f, -3}, {2.9f, -3}, {-2.9f, 5}, {2.9f, 5}} : new float[][]{{-2.9f, -7}, {2.9f, -7}, {-2.9f, 9}, {2.9f, 9}};   // 다리 바깥면이 몸 옆면과 겹치면 깜빡이므로 0.1 안쪽으로
        for (int i = 0; i < at.length; i++) root.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(64, 0).addBox(-2, 0, -2, 4, 11, 4, def), PartPose.offset(at[i][0], 13, at[i][1]));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        float swing = Mth.cos(s.walkAnimationPos * 0.6662f) * s.walkAnimationSpeed;
        for (int i = 0; i < this.legs.length; i++) this.legs[i].xRot = ((i % 4 == 0 || i % 4 == 3) ? swing : -swing) * 1.2f;
        this.tail.zRot = Mth.sin(s.ageInTicks * 0.1f) * 0.15f;
        this.tail.xRot = 0.5f + s.walkAnimationSpeed * 0.4f;
        if (this.centaur) {
            this.torso.yRot = s.yRot * Mth.DEG_TO_RAD * 0.6f;
            this.rightArm.xRot = s.hunting ? -1.4f : -swing * 0.6f;
            this.leftArm.xRot = s.hunting ? -1.4f : swing * 0.6f;
            this.leftArm.yRot = s.hunting ? 0.4f : 0;
            this.rightArm.xRot -= Mth.sin(s.attackTime * Mth.PI) * 0.6f;
        } else {
            this.neck.yRot = s.yRot * Mth.DEG_TO_RAD * 0.5f;
            this.neck.xRot = 0.5f + s.xRot * Mth.DEG_TO_RAD * 0.5f;
            this.saddle.visible = s.flag;
        }
    }
}
