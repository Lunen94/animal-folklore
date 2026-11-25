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
 * 켈피 모델 (텍스처 64x64): 물기에 젖어 번들거리는 검푸른 말. 갈기와 꼬리는 다시마 가닥이고, 길들이면 은빛 굴레가 보인다.
 * 좌표계: Y=24 지면, 앞 -Z.
 */
public class KelpieModel extends EntityModel<LegendRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("kelpie"), "main");

    private final ModelPart body, neck, head, bridle, tail, fr, fl, hr, hl;

    public KelpieModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.neck = root.getChild("neck");
        this.head = this.neck.getChild("head");
        this.bridle = this.head.getChild("bridle");
        this.tail = this.body.getChild("tail");
        this.fr = root.getChild("front_right_leg");
        this.fl = root.getChild("front_left_leg");
        this.hr = root.getChild("hind_right_leg");
        this.hl = root.getChild("hind_left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -9.0f, -9.0f, 8.0f, 9.0f, 18.0f),
                PartPose.offset(0.0f, 13.0f, 0.0f));
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(12, 42).addBox(-1.0f, 0.0f, 0.0f, 2.0f, 10.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, -8.0f, 9.0f, 0.5f, 0.0f, 0.0f));
        PartDefinition neck = root.addOrReplaceChild("neck", CubeListBuilder.create()
                        .texOffs(0, 27).addBox(-2.0f, -10.0f, -2.0f, 4.0f, 10.0f, 5.0f)
                        .texOffs(44, 27).addBox(-0.5f, -11.0f, 2.0f, 1.0f, 12.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 6.0f, -7.0f, 0.5f, 0.0f, 0.0f));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(18, 27).addBox(-2.5f, -4.0f, -7.0f, 5.0f, 5.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, -10.0f, 0.0f, -0.4f, 0.0f, 0.0f));
        head.addOrReplaceChild("bridle", CubeListBuilder.create().texOffs(20, 42).addBox(-2.7f, -2.7f, -5.2f, 5.4f, 1.4f, 1.0f),
                PartPose.ZERO);
        for (String[] l : new String[][] {{"front_right_leg", "-2.5", "-7"}, {"front_left_leg", "2.5", "-7"}, {"hind_right_leg", "-2.5", "7"}, {"hind_left_leg", "2.5", "7"}}) {
            root.addOrReplaceChild(l[0], CubeListBuilder.create().texOffs(0, 42).mirror(l[1].charAt(0) != '-').addBox(-1.5f, 0.0f, -1.5f, 3.0f, 11.0f, 3.0f),
                    PartPose.offset(Float.parseFloat(l[1]), 13.0f, Float.parseFloat(l[2])));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LegendRenderState s) {
        super.setupAnim(s);
        this.bridle.visible = s.tamed;
        float swing = Mth.cos(s.walkAnimationPos * 0.6662f) * s.walkAnimationSpeed;
        this.fr.xRot = swing * 1.1f;
        this.hl.xRot = swing * 1.1f;
        this.fl.xRot = -swing * 1.1f;
        this.hr.xRot = -swing * 1.1f;
        this.neck.yRot = s.yRot * Mth.DEG_TO_RAD * 0.6f;
        this.head.xRot = -0.4f + s.xRot * Mth.DEG_TO_RAD * 0.5f;
        this.tail.zRot = Mth.sin(s.ageInTicks * 0.12f) * 0.2f;
        if (s.sticky) {
            // 고개를 숙이고 물로 내달린다
            this.neck.xRot = 0.9f;
        }
        float a = Mth.sin(s.attackTime * Mth.PI);
        this.fr.xRot -= a * 1.2f;
        this.fl.xRot -= a * 1.2f;
        this.neck.xRot -= a * 0.4f;
    }
}
