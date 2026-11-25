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
 * 도철 모델 (텍스처 128x64, 렌더 2.2배): 청동기 무늬의 거대한 얼굴이 몸의 대부분이고, 굽은 뿔 둘, 크게 벌어지는 아래턱, 머리 밑의 앞발과
 * 뒤에 붙은 작은 몸. 삼킬 때는 턱을 활짝 벌리고, 배부르면 늘어진다. 좌표계: Y=24 지면, 앞 -Z.
 */
public class TaotieModel extends EntityModel<PerilRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("taotie"), "main");

    private final ModelPart head, jaw, body, fr, fl, hr, hl;

    public TaotieModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.body = root.getChild("body");
        this.fr = root.getChild("front_right_leg");
        this.fl = root.getChild("front_left_leg");
        this.hr = root.getChild("hind_right_leg");
        this.hl = root.getChild("hind_left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0f, -12.0f, -8.0f, 16.0f, 12.0f, 12.0f),
                PartPose.offset(0.0f, 16.0f, -2.0f));
        head.addOrReplaceChild("right_horn", CubeListBuilder.create().texOffs(56, 0).addBox(-1.0f, -8.0f, -1.0f, 2.0f, 8.0f, 2.0f),
                PartPose.offsetAndRotation(-6.0f, -12.0f, -2.0f, 0.4f, 0.0f, -0.6f));
        head.addOrReplaceChild("left_horn", CubeListBuilder.create().texOffs(56, 0).mirror().addBox(-1.0f, -8.0f, -1.0f, 2.0f, 8.0f, 2.0f),
                PartPose.offsetAndRotation(6.0f, -12.0f, -2.0f, 0.4f, 0.0f, 0.6f));
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 24).addBox(-7.0f, 0.0f, -10.0f, 14.0f, 2.0f, 10.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.0f, 0.15f, 0.0f, 0.0f));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(48, 24).addBox(-6.0f, -6.0f, 0.0f, 12.0f, 10.0f, 10.0f),
                PartPose.offset(0.0f, 14.0f, 2.0f));
        for (String[] l : new String[][] {{"front_right_leg", "-6", "-3"}, {"front_left_leg", "6", "-3"}, {"hind_right_leg", "-4.5", "9"}, {"hind_left_leg", "4.5", "9"}}) {
            root.addOrReplaceChild(l[0], CubeListBuilder.create().texOffs(0, 36).mirror(l[1].charAt(0) != '-').addBox(-1.5f, 0.0f, -1.5f, 3.0f, 8.0f, 3.0f),
                    PartPose.offset(Float.parseFloat(l[1]), 16.0f, Float.parseFloat(l[2])));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(PerilRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        float swing = Mth.cos(s.walkAnimationPos * 0.6f) * s.walkAnimationSpeed;
        this.fr.xRot = swing;
        this.hl.xRot = swing;
        this.fl.xRot = -swing;
        this.hr.xRot = -swing;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD * 0.6f;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD * 0.4f;
        float a = Mth.sin(s.attackTime * Mth.PI);
        this.jaw.xRot = 0.15f + Mth.sin(age * 0.08f) * 0.05f + a * 0.5f;
        if (s.mode == 1) {
            // 삼키기: 턱을 활짝 벌리고 머리를 치켜든다
            this.jaw.xRot = 1.0f + Mth.sin(age * 0.6f) * 0.08f;
            this.head.xRot = -0.25f;
        } else if (s.mode == 2) {
            // 배부름: 늘어져 헐떡인다
            this.head.y = 17.5f;
            this.head.xRot = 0.15f;
            this.jaw.xRot = 0.3f + Mth.sin(age * 0.2f) * 0.1f;
            this.body.yScale = 1.15f;
            this.body.xScale = 1.25f;
        }
    }
}
