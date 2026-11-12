package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.SalamanderRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** 살라만더 모델 (텍스처 64x32): 납작한 도마뱀, 옆으로 벌린 네 다리, 가늘어지는 세 마디 꼬리, 등에 불꽃 지느러미. */
public class SalamanderModel extends EntityModel<SalamanderRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("salamander"), "main");

    private final ModelPart body, head, jaw, tail1, tail2, tail3;
    private final ModelPart[] legs = new ModelPart[4];   // 오른앞, 왼앞, 오른뒤, 왼뒤
    private final ModelPart[] frills = new ModelPart[3];

    public SalamanderModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tail1 = this.body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        String[] names = {"right_front_leg", "left_front_leg", "right_hind_leg", "left_hind_leg"};
        for (int i = 0; i < 4; i++) {
            this.legs[i] = this.body.getChild(names[i]);
        }
        for (int i = 0; i < 3; i++) {
            this.frills[i] = this.body.getChild("frill_" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.5f, -1.5f, -5.0f, 5.0f, 3.0f, 10.0f),
                PartPose.offset(0.0f, 21.0f, 0.0f));
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(30, 0).addBox(-2.5f, -1.5f, -5.0f, 5.0f, 2.0f, 5.0f),
                PartPose.offset(0.0f, -0.2f, -5.0f));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(30, 7).addBox(-2.0f, 0.0f, -4.0f, 4.0f, 1.0f, 4.0f),
                PartPose.offset(0.0f, 0.5f, -0.5f));
        for (int i = 0; i < 3; i++) {
            body.addOrReplaceChild("frill_" + i,
                    CubeListBuilder.create().texOffs(48, 13).addBox(-0.5f, -2.0f, -1.0f, 1.0f, 2.0f, 2.0f),
                    PartPose.offsetAndRotation(0.0f, -1.5f, -3.0f + i * 3.0f, 0.3f, 0.0f, 0.0f));
        }
        PartDefinition t1 = body.addOrReplaceChild("tail1",
                CubeListBuilder.create().texOffs(0, 13).addBox(-1.5f, -1.0f, 0.0f, 3.0f, 2.0f, 6.0f),
                PartPose.offset(0.0f, -0.3f, 5.0f));
        PartDefinition t2 = t1.addOrReplaceChild("tail2",
                CubeListBuilder.create().texOffs(18, 13).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 6.0f),
                PartPose.offset(0.0f, 0.2f, 5.5f));
        t2.addOrReplaceChild("tail3",
                CubeListBuilder.create().texOffs(34, 13).addBox(-0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 6.0f),
                PartPose.offset(0.0f, 0.3f, 5.5f));
        String[] names = {"right_front_leg", "left_front_leg", "right_hind_leg", "left_hind_leg"};
        for (int i = 0; i < 4; i++) {
            int side = (i % 2 == 0) ? -1 : 1;
            float z = i < 2 ? -3.5f : 3.5f;
            CubeListBuilder upper = CubeListBuilder.create().texOffs(46, 7);
            if (side > 0) {
                upper.mirror();
            }
            PartDefinition leg = body.addOrReplaceChild(names[i],
                    upper.addBox(side < 0 ? -3.0f : 0.0f, -0.5f, -0.5f, 3.0f, 1.0f, 1.0f),
                    PartPose.offset(side * 2.5f, 0.5f, z));
            leg.addOrReplaceChild("foot",
                    CubeListBuilder.create().texOffs(54, 7).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 2.0f, 1.0f),
                    PartPose.offset(side * 2.5f, 0.0f, 0.0f));
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(SalamanderRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float pos = state.walkAnimationPos;
        float speed = state.walkAnimationSpeed;
        // 도마뱀 걸음: 몸을 S자로 흔들고 대각선 다리가 함께 나간다
        float wiggle = Mth.sin(pos * 0.9f) * 0.25f * speed;
        this.body.yRot = wiggle;
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD - wiggle * 1.5f;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD * 0.5f;
        float step = Mth.cos(pos * 0.9f) * 0.8f * speed;
        this.legs[0].yRot = -step;   // 오른앞 + 왼뒤가 함께
        this.legs[3].yRot = step;
        this.legs[1].yRot = -step;   // 왼앞 + 오른뒤가 반대 박자로
        this.legs[2].yRot = step;
        float idle = Mth.sin(t * 0.08f) * 0.15f;
        this.tail1.yRot = -wiggle * 1.2f + idle;
        this.tail2.yRot = -wiggle * 1.4f + Mth.sin(t * 0.08f - 0.8f) * 0.2f;
        this.tail3.yRot = -wiggle * 1.6f + Mth.sin(t * 0.08f - 1.6f) * 0.25f;
        this.jaw.xRot = state.spitting ? 0.6f : 0.0f;
        if (state.spitting) {
            this.head.xRot -= 0.25f;
        }
        for (int i = 0; i < 3; i++) {
            this.frills[i].yScale = 1.0f + Mth.sin(t * 0.6f + i * 1.9f) * 0.25f + (state.spitting ? 0.4f : 0.0f);
        }
    }
}
