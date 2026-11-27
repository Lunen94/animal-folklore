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

/** 누레온나 (64x64): 젖은 긴 머리의 여자 머리와 상반신, 그 아래로 굵은 뱀 몸 여섯 마디. 유인할 때는 팔에 아기 보따리를 안고 있다. */
public class NureOnnaModel extends EntityModel<EliteRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("nure_onna"), "main");
    private static final int SEGS = 6;
    private final ModelPart torso, head, rightArm, leftArm, bundle;
    private final ModelPart[] segs = new ModelPart[SEGS];

    public NureOnnaModel(ModelPart root) {
        super(root);
        this.torso = root.getChild("torso");
        this.head = this.torso.getChild("head");
        this.rightArm = this.torso.getChild("right_arm");
        this.leftArm = this.torso.getChild("left_arm");
        this.bundle = this.torso.getChild("bundle");
        ModelPart p = root;
        for (int i = 0; i < SEGS; i++) {
            p = p.getChild("seg" + i);
            this.segs[i] = p;
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition torso = root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(16, 16).addBox(-4, -10, -2, 8, 10, 4), PartPose.offset(0, 18, -4));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8), PartPose.offset(0, -10, 0));
        head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(44, 32).addBox(-4.5f, 0, 0, 9, 16, 1), PartPose.offset(0, -8, 4));
        torso.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3, -1, -1.5f, 3, 10, 3), PartPose.offset(-4, -9, 0));
        torso.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(0, -1, -1.5f, 3, 10, 3), PartPose.offset(4, -9, 0));
        torso.addOrReplaceChild("bundle", CubeListBuilder.create().texOffs(0, 50).addBox(-2.5f, -2, -2, 5, 4, 3), PartPose.offset(0, -5, -4));
        PartDefinition parent = root;
        for (int i = 0; i < SEGS; i++) {
            PartDefinition seg = parent.addOrReplaceChild("seg" + i, CubeListBuilder.create().texOffs(0, 32).addBox(-3.5f, -3, 0, 7, 6, 6),
                    i == 0 ? PartPose.offset(0, 21, -5) : PartPose.offset(0, 0.1f, 5.8f));
            parent = seg;
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, move = Math.min(1.0f, s.walkAnimationSpeed * 1.5f);
        for (int i = 0; i < SEGS; i++) {
            this.segs[i].yRot = Mth.sin(t * 0.3f - i) * (0.1f + 0.3f * move);
            this.segs[i].xScale = this.segs[i].yScale = i == 0 ? 1.0f : 0.94f;
        }
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        this.bundle.visible = s.flag;
        if (s.flag) {
            this.rightArm.xRot = this.leftArm.xRot = -1.1f;
            this.rightArm.yRot = -0.5f;
            this.leftArm.yRot = 0.5f;
            this.head.xRot = 0.3f;
        } else {
            this.rightArm.xRot = -1.2f + Mth.sin(t * 0.2f) * 0.1f - Mth.sin(s.attackTime * Mth.PI);
            this.leftArm.xRot = -1.2f - Mth.sin(t * 0.2f) * 0.1f;
            this.torso.xRot = -Mth.sin(s.attackTime * Mth.PI) * 0.3f;
        }
    }
}
