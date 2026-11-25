package com.example.animalfolklore.legend.client;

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
 * 누에 모델 (텍스처 64x64): 너구리처럼 둥근 갈색 몸, 붉은 원숭이 얼굴, 범 무늬 팔다리, 세 마디 뱀 꼬리 끝에 뱀 머리.
 * 좌표계: Y=24 지면, 앞 -Z.
 */
public class NueModel extends EntityModel<LegendRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("nue"), "main");

    private final ModelPart body, head, tail1, tail2, tail3, fr, fl, hr, hl;

    public NueModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.tail1 = this.body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        this.fr = this.body.getChild("front_right_leg");
        this.fl = this.body.getChild("front_left_leg");
        this.hr = this.body.getChild("hind_right_leg");
        this.hl = this.body.getChild("hind_left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0f, -3.0f, -5.5f, 6.0f, 6.0f, 11.0f),
                PartPose.offset(0.0f, 15.0f, 0.0f));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(34, 0).addBox(-3.0f, -3.5f, -5.0f, 6.0f, 6.0f, 5.0f)
                        .texOffs(56, 0).addBox(-1.5f, 0.0f, -6.0f, 3.0f, 2.0f, 1.0f),
                PartPose.offset(0.0f, -1.5f, -5.5f));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(56, 4).addBox(-1.0f, -1.0f, -0.5f, 2.0f, 2.0f, 1.0f),
                PartPose.offset(-3.2f, -1.5f, -2.5f));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(56, 4).mirror().addBox(-1.0f, -1.0f, -0.5f, 2.0f, 2.0f, 1.0f),
                PartPose.offset(3.2f, -1.5f, -2.5f));
        for (String[] l : new String[][] {{"front_right_leg", "-2", "-4"}, {"front_left_leg", "2", "-4"}, {"hind_right_leg", "-2", "4"}, {"hind_left_leg", "2", "4"}}) {
            body.addOrReplaceChild(l[0], CubeListBuilder.create().texOffs(0, 17).mirror(l[1].charAt(0) != '-').addBox(-1.0f, 0.0f, -1.0f, 2.0f, 6.0f, 2.0f),
                    PartPose.offset(Float.parseFloat(l[1]), 3.0f, Float.parseFloat(l[2])));
        }
        PartDefinition t1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(8, 17).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, -1.0f, 5.5f, 0.4f, 0.0f, 0.0f));
        PartDefinition t2 = t1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(8, 17).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.0f, -0.6f, 0.0f, 0.0f));
        PartDefinition t3 = t2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(8, 17).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.0f, -0.6f, 0.0f, 0.0f));
        // 꼬리 끝 뱀 머리 (뒤를 노려본다)
        t3.addOrReplaceChild("snake_head", CubeListBuilder.create().texOffs(20, 17).addBox(-1.5f, -1.0f, 0.0f, 3.0f, 2.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.0f, -0.3f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LegendRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        // 뱀 꼬리가 넘실댄다
        this.tail1.yRot = Mth.sin(age * 0.15f) * 0.4f;
        this.tail2.yRot = Mth.sin(age * 0.15f - 0.8f) * 0.5f;
        this.tail3.yRot = Mth.sin(age * 0.15f - 1.6f) * 0.6f;
        if (s.grounded) {
            float swing = Mth.cos(s.walkAnimationPos * 0.6662f) * s.walkAnimationSpeed;
            this.fr.xRot = swing * 1.2f;
            this.hl.xRot = swing * 1.2f;
            this.fl.xRot = -swing * 1.2f;
            this.hr.xRot = -swing * 1.2f;
            this.body.y = 15.0f;
        } else {
            // 구름 속: 다리를 늘어뜨리고 둥실둥실
            this.body.y = 14.0f + Mth.sin(age * 0.1f) * 1.0f;
            this.fr.xRot = this.fl.xRot = -0.5f + Mth.sin(age * 0.2f) * 0.1f;
            this.hr.xRot = this.hl.xRot = 0.6f + Mth.sin(age * 0.2f) * 0.1f;
        }
        float a = Mth.sin(s.attackTime * Mth.PI);
        this.fr.xRot -= a * 1.4f;
        this.fl.xRot -= a * 1.4f;
        this.head.xRot -= a * 0.3f;
    }
}
