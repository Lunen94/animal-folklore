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

/** 별주부 (64x64): 납작한 자라 등딱지, 길쭉한 주둥이 머리, 짧은 네 발. 맞으면 머리·발을 등딱지 속으로 넣는다. */
public class ByeoljubuModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("byeoljubu"), "main");
    private final ModelPart shell, head, tail;
    private final ModelPart[] legs = new ModelPart[4];

    public ByeoljubuModel(ModelPart root) {
        super(root);
        this.shell = root.getChild("shell");
        this.head = root.getChild("head");
        this.tail = root.getChild("tail");
        for (int i = 0; i < 4; i++) this.legs[i] = root.getChild("leg" + i);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition shell = root.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0f, -5.0f, -7.0f, 12.0f, 5.0f, 14.0f), PartPose.offset(0, 21.0f, 0));
        shell.addOrReplaceChild("plastron", CubeListBuilder.create().texOffs(0, 19).addBox(-5.0f, 0.0f, -6.0f, 10.0f, 1.0f, 12.0f), PartPose.ZERO);
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0f, -2.0f, -5.0f, 4.0f, 4.0f, 5.0f), PartPose.offset(0, 20.0f, -7.0f));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(30, 32).addBox(-0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 3.0f), PartPose.offset(0, 20.0f, 7.0f));
        float[][] at = {{-4.5f, -4.5f}, {4.5f, -4.5f}, {-4.5f, 4.5f}, {4.5f, 4.5f}};
        for (int i = 0; i < 4; i++) {
            root.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(18, 32).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 3.0f, 3.0f), PartPose.offset(at[i][0], 21.0f, at[i][1]));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        if (s.shell) {
            this.shell.y = 22.0f;
            this.head.z = -4.5f;
            this.head.y = 21.0f;
            this.head.xScale = this.head.yScale = this.head.zScale = 0.6f;
            this.tail.visible = false;
            for (ModelPart l : this.legs) l.y = 20.5f;
            return;
        }
        this.tail.visible = true;
        this.head.yRot = Mth.clamp(s.yRot, -40, 40) * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        this.head.z = -7.0f - Mth.sin(s.attackTime * Mth.PI) * 3.0f;
        float swing = Mth.cos(s.walkAnimationPos * 0.9f) * s.walkAnimationSpeed;
        for (int i = 0; i < 4; i++) this.legs[i].xRot = ((i == 0 || i == 3) ? swing : -swing) * 0.8f;
        this.tail.yRot = swing * 0.4f;
    }
}
