package com.example.animalfolklore.kfolk.client;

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

/** 거대 지네 (64x64): 붉은 머리에 큰 독니·더듬이, 검붉은 마디 7개(마디마다 노란 다리 한 쌍), 꼬리 끝 갈래. */
public class CentipedeModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("giant_centipede"), "main");
    private static final int SEGS = 7;
    private final ModelPart head, rightFang, leftFang;
    private final ModelPart[] segs = new ModelPart[SEGS], rLegs = new ModelPart[SEGS], lLegs = new ModelPart[SEGS];

    public CentipedeModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.rightFang = this.head.getChild("right_fang");
        this.leftFang = this.head.getChild("left_fang");
        ModelPart p = root;
        for (int i = 0; i < SEGS; i++) {
            p = p.getChild("seg" + i);
            this.segs[i] = p;
            this.rLegs[i] = p.getChild("right_leg");
            this.lLegs[i] = p.getChild("left_leg");
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0f, -2.0f, -4.0f, 6.0f, 4.0f, 4.0f), PartPose.offset(0, 21.0f, -8.0f));
        head.addOrReplaceChild("right_fang", CubeListBuilder.create().texOffs(20, 0).addBox(-0.5f, 0.0f, -3.0f, 1.0f, 1.0f, 3.0f), PartPose.offsetAndRotation(-2.0f, 0.5f, -4.0f, 0, 0.35f, 0));
        head.addOrReplaceChild("left_fang", CubeListBuilder.create().texOffs(20, 0).addBox(-0.5f, 0.0f, -3.0f, 1.0f, 1.0f, 3.0f), PartPose.offsetAndRotation(2.0f, 0.5f, -4.0f, 0, -0.35f, 0));
        head.addOrReplaceChild("right_antenna", CubeListBuilder.create().texOffs(28, 0).addBox(-0.5f, -0.5f, -6.0f, 1.0f, 1.0f, 6.0f), PartPose.offsetAndRotation(-1.5f, -1.5f, -4.0f, 0.6f, 0.3f, 0));
        head.addOrReplaceChild("left_antenna", CubeListBuilder.create().texOffs(28, 0).addBox(-0.5f, -0.5f, -6.0f, 1.0f, 1.0f, 6.0f), PartPose.offsetAndRotation(1.5f, -1.5f, -4.0f, 0.6f, -0.3f, 0));
        PartDefinition parent = root;
        for (int i = 0; i < SEGS; i++) {
            PartDefinition seg = parent.addOrReplaceChild("seg" + i, CubeListBuilder.create().texOffs(0, 8).addBox(-3.0f, -2.0f, 0.0f, 6.0f, 4.0f, 3.0f),
                    i == 0 ? PartPose.offset(0, 21.0f, -8.0f) : PartPose.offset(0, 0, 3.0f));
            seg.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(18, 8).addBox(-5.0f, -0.5f, -0.5f, 5.0f, 1.0f, 1.0f), PartPose.offsetAndRotation(-3.0f, 1.0f, 1.5f, 0, 0, -0.55f));
            seg.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(18, 8).mirror().addBox(0.0f, -0.5f, -0.5f, 5.0f, 1.0f, 1.0f), PartPose.offsetAndRotation(3.0f, 1.0f, 1.5f, 0, 0, 0.55f));
            if (i == SEGS - 1) {
                seg.addOrReplaceChild("right_tail", CubeListBuilder.create().texOffs(30, 8).addBox(-0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 4.0f), PartPose.offsetAndRotation(-1.5f, 0, 3.0f, 0.2f, -0.3f, 0));
                seg.addOrReplaceChild("left_tail", CubeListBuilder.create().texOffs(30, 8).addBox(-0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 4.0f), PartPose.offsetAndRotation(1.5f, 0, 3.0f, 0.2f, 0.3f, 0));
            }
            parent = seg;
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, move = Math.min(1.0f, s.walkAnimationSpeed * 1.5f);
        this.head.yRot = Mth.clamp(s.yRot, -30, 30) * Mth.DEG_TO_RAD;
        float bite = Mth.sin(s.attackTime * Mth.PI);
        this.rightFang.yRot = 0.35f + bite * 0.6f;
        this.leftFang.yRot = -0.35f - bite * 0.6f;
        for (int i = 0; i < SEGS; i++) {
            this.segs[i].yRot = Mth.sin(t * 0.5f - i * 0.9f) * (0.05f + 0.13f * move);
            float step = Mth.sin(t * 1.6f - i * 1.1f) * (0.15f + 0.45f * move);
            this.rLegs[i].yRot = step;
            this.lLegs[i].yRot = -step;
        }
    }
}
