package com.example.animalfolklore.peril.client;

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
 * 궁기 모델 (텍스처 128x64, 렌더 1.7배): 검붉은 줄무늬 범에 등에서 솟은 커다란 박쥐 날개 한 쌍. 날 때는 날개를 크게 친다.
 * 좌표계: Y=24 지면, 앞 -Z.
 */
public class QiongqiModel extends EntityModel<PerilRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("qiongqi"), "main");

    private final ModelPart body, head, rightWing, leftWing, tail, fr, fl, hr, hl;

    public QiongqiModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
        this.tail = this.body.getChild("tail");
        this.fr = root.getChild("front_right_leg");
        this.fl = root.getChild("front_left_leg");
        this.hr = root.getChild("hind_right_leg");
        this.hl = root.getChild("hind_left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -4.0f, -9.0f, 8.0f, 8.0f, 18.0f),
                PartPose.offset(0.0f, 11.0f, 0.0f));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(52, 0).addBox(-3.5f, -3.5f, -6.0f, 7.0f, 7.0f, 6.0f)
                        .texOffs(78, 0).addBox(-2.0f, 0.0f, -8.0f, 4.0f, 3.0f, 2.0f),
                PartPose.offset(0.0f, -2.0f, -9.0f));
        body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(12, 26).addBox(-14.0f, -0.5f, -3.0f, 14.0f, 1.0f, 9.0f),
                PartPose.offsetAndRotation(-3.0f, -4.0f, -3.0f, 0.0f, 0.0f, -0.4f));
        body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(12, 26).mirror().addBox(0.0f, -0.5f, -3.0f, 14.0f, 1.0f, 9.0f),
                PartPose.offsetAndRotation(3.0f, -4.0f, -3.0f, 0.0f, 0.0f, 0.4f));
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(58, 26).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 12.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, -3.0f, 9.0f, 0.9f, 0.0f, 0.0f));
        for (String[] l : new String[][] {{"front_right_leg", "-2.5", "-6"}, {"front_left_leg", "2.5", "-6"}, {"hind_right_leg", "-2.5", "6"}, {"hind_left_leg", "2.5", "6"}}) {
            root.addOrReplaceChild(l[0], CubeListBuilder.create().texOffs(0, 26).mirror(l[1].charAt(0) != '-').addBox(-1.5f, 0.0f, -1.5f, 3.0f, 9.0f, 3.0f),
                    PartPose.offset(Float.parseFloat(l[1]), 15.0f, Float.parseFloat(l[2])));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(PerilRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        float swing = Mth.cos(s.walkAnimationPos * 0.6662f) * s.walkAnimationSpeed;
        this.fr.xRot = swing * 1.1f;
        this.hl.xRot = swing * 1.1f;
        this.fl.xRot = -swing * 1.1f;
        this.hr.xRot = -swing * 1.1f;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        this.tail.zRot = Mth.sin(age * 0.15f) * 0.3f;
        float flap = s.flying ? Mth.sin(age * 0.8f) * 0.9f : Mth.sin(age * 0.08f) * 0.05f;
        this.rightWing.zRot = (s.flying ? 0.0f : -0.4f) + flap;
        this.leftWing.zRot = (s.flying ? 0.0f : 0.4f) - flap;
        if (s.flying) {
            this.fr.xRot = this.fl.xRot = -0.9f;
            this.hr.xRot = this.hl.xRot = 0.9f;
        }
        float a = Mth.sin(s.attackTime * Mth.PI);
        this.fr.xRot -= a * 1.3f;
        this.fl.xRot -= a * 1.3f;
        this.head.xRot -= a * 0.3f;
    }
}
