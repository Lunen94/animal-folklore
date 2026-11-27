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

/** 크라수에 (64x32): 긴 머리를 늘어뜨린 여자 머리 하나, 그 밑으로 심장·허파와 창자 가닥이 대롱대롱 매달려 흔들린다. */
public class KrasueModel extends EntityModel<WfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("krasue"), "main");
    private final ModelPart head, organs;
    private final ModelPart[] strands = new ModelPart[3];

    public KrasueModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.organs = this.head.getChild("organs");
        for (int i = 0; i < 3; i++) this.strands[i] = this.organs.getChild("strand" + i);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8)
                .texOffs(32, 0).addBox(-4.5f, -8.5f, -2, 9, 6, 7), PartPose.offset(0, 12, 0));
        PartDefinition org = head.addOrReplaceChild("organs", CubeListBuilder.create().texOffs(0, 16).addBox(-1.5f, 0, -1.5f, 3, 3, 3)
                .texOffs(12, 16).addBox(-3.5f, 0, -1, 2, 4, 2).texOffs(12, 16).addBox(1.5f, 0, -1, 2, 4, 2), PartPose.ZERO);
        for (int i = 0; i < 3; i++) {
            org.addOrReplaceChild("strand" + i, CubeListBuilder.create().texOffs(20, 16).addBox(-0.5f, 0, -0.5f, 1, 8, 1), PartPose.offset(-1.5f + i * 1.5f, 3, 0.5f * (i - 1)));
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(WfolkRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD * 0.5f;
        this.head.y = 12.0f + Mth.sin(t * 0.1f) * 1.0f;
        this.organs.xRot = -this.head.xRot + Mth.sin(t * 0.12f) * 0.1f;
        for (int i = 0; i < 3; i++) {
            this.strands[i].xRot = Mth.sin(t * 0.15f + i) * 0.25f;
            this.strands[i].zRot = Mth.cos(t * 0.11f + i * 1.7f) * 0.2f;
        }
    }
}
