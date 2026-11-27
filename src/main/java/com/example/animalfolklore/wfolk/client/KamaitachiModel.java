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

/** 카마이타치 (64x32): 길쭉한 족제비 몸, 짧은 다리 넷, 북슬한 꼬리. 베는 놈은 앞발에 낫 발톱, 약 바르는 놈은 허리에 약 주머니. */
public class KamaitachiModel extends EntityModel<WfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("kamaitachi"), "main");
    private final ModelPart body, head, tail, pouch;
    private final ModelPart[] legs = new ModelPart[4];
    private final ModelPart[] sickles = new ModelPart[2];

    public KamaitachiModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.tail = this.body.getChild("tail");
        this.pouch = this.body.getChild("pouch");
        for (int i = 0; i < 4; i++) this.legs[i] = root.getChild("leg" + i);
        this.sickles[0] = this.legs[0].getChild("sickle");
        this.sickles[1] = this.legs[1].getChild("sickle");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5f, -2, -5, 3, 3, 10), PartPose.offset(0, 20, 0));
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(40, 0).addBox(-1, -1, 0, 2, 2, 8), PartPose.offsetAndRotation(0, -1, 5, 0.5f, 0, 0));
        body.addOrReplaceChild("pouch", CubeListBuilder.create().texOffs(12, 13).addBox(-1.5f, 0, -1, 3, 2, 2), PartPose.offset(0, 1, 1));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(26, 0).addBox(-1.5f, -1.5f, -4, 3, 3, 4)
                .texOffs(60, 0).addBox(-1.5f, -2.5f, -1.5f, 1, 1, 1).texOffs(60, 0).addBox(0.5f, -2.5f, -1.5f, 1, 1, 1), PartPose.offset(0, 19, -5));
        float[][] at = {{-1, -3.5f}, {1, -3.5f}, {-1, 3.5f}, {1, 3.5f}};
        for (int i = 0; i < 4; i++) {
            PartDefinition l = root.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(0, 13).addBox(-0.5f, 0, -0.5f, 1, 3, 1), PartPose.offset(at[i][0], 21, at[i][1]));
            if (i < 2) l.addOrReplaceChild("sickle", CubeListBuilder.create().texOffs(4, 13).addBox(-0.5f, 0, -3, 1, 1, 3), PartPose.offsetAndRotation(0, 2, 0, -0.3f, 0, 0));
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(WfolkRenderState s) {
        super.setupAnim(s);
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        float swing = Mth.cos(s.walkAnimationPos * 1.4f) * s.walkAnimationSpeed;
        for (int i = 0; i < 4; i++) this.legs[i].xRot = ((i == 0 || i == 3) ? swing : -swing) * 1.4f;
        this.body.xRot = Mth.sin(s.walkAnimationPos * 1.4f) * s.walkAnimationSpeed * 0.1f;
        this.tail.yRot = Mth.sin(s.ageInTicks * 0.3f) * 0.3f;
        this.sickles[0].visible = this.sickles[1].visible = s.role == 1;
        this.pouch.visible = s.role == 2;
        if (s.role == 1) this.legs[0].xRot -= Mth.sin(s.attackTime * Mth.PI) * 1.4f;
    }
}
