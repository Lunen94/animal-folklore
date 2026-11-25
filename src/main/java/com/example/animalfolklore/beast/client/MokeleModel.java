package com.example.animalfolklore.beast.client;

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
 * 모켈레음벰베 모델 (텍스처 128x64, 렌더 1.5배): 코끼리만 한 회갈색 몸, 세 마디로 솟은 긴 목에 작은 머리, 세 마디로 끌리는 긴 꼬리,
 * 굵은 네 다리. 좌표계: Y=24 지면, 앞 -Z.
 */
public class MokeleModel extends EntityModel<BeastRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("mokele_mbembe"), "main");

    private final ModelPart body, neck1, neck2, neck3, head, tail1, tail2, tail3, fr, fl, hr, hl;

    public MokeleModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.neck1 = this.body.getChild("neck1");
        this.neck2 = this.neck1.getChild("neck2");
        this.neck3 = this.neck2.getChild("neck3");
        this.head = this.neck3.getChild("head");
        this.tail1 = this.body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        this.fr = root.getChild("front_right_leg");
        this.fl = root.getChild("front_left_leg");
        this.hr = root.getChild("hind_right_leg");
        this.hl = root.getChild("hind_left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0f, -11.0f, -9.0f, 12.0f, 11.0f, 18.0f),
                PartPose.offset(0.0f, 16.0f, 0.0f));
        PartDefinition n1 = body.addOrReplaceChild("neck1", CubeListBuilder.create().texOffs(16, 29).addBox(-2.0f, -8.0f, -2.0f, 4.0f, 8.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, -8.0f, -8.0f, -0.6f, 0.0f, 0.0f));
        PartDefinition n2 = n1.addOrReplaceChild("neck2", CubeListBuilder.create().texOffs(16, 29).addBox(-2.0f, -8.0f, -2.0f, 4.0f, 8.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, -8.0f, 0.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition n3 = n2.addOrReplaceChild("neck3", CubeListBuilder.create().texOffs(16, 29).addBox(-2.0f, -8.0f, -2.0f, 4.0f, 8.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, -8.0f, 0.0f, 0.25f, 0.0f, 0.0f));
        n3.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 29).addBox(-2.0f, -3.0f, -5.0f, 4.0f, 4.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, -8.0f, 0.0f, 0.1f, 0.0f, 0.0f));
        PartDefinition t1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(60, 0).addBox(-2.5f, -2.0f, 0.0f, 5.0f, 4.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, -7.0f, 9.0f, 0.3f, 0.0f, 0.0f));
        PartDefinition t2 = t1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(60, 0).addBox(-2.0f, -1.5f, 0.0f, 4.0f, 3.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 8.0f, 0.15f, 0.0f, 0.0f));
        t2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(60, 0).addBox(-1.5f, -1.0f, 0.0f, 3.0f, 2.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 8.0f, 0.1f, 0.0f, 0.0f));
        for (String[] l : new String[][] {{"front_right_leg", "-4", "-6"}, {"front_left_leg", "4", "-6"}, {"hind_right_leg", "-4", "6"}, {"hind_left_leg", "4", "6"}}) {
            root.addOrReplaceChild(l[0], CubeListBuilder.create().texOffs(0, 29).mirror(l[1].charAt(0) != '-').addBox(-2.0f, 0.0f, -2.0f, 4.0f, 8.0f, 4.0f),
                    PartPose.offset(Float.parseFloat(l[1]), 16.0f, Float.parseFloat(l[2])));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(BeastRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        float swing = Mth.cos(s.walkAnimationPos * 0.45f) * s.walkAnimationSpeed;
        this.fr.xRot = swing * 0.7f;
        this.hl.xRot = swing * 0.7f;
        this.fl.xRot = -swing * 0.7f;
        this.hr.xRot = -swing * 0.7f;
        // 긴 목이 천천히 흔들리고 고개를 돌린다
        this.neck1.yRot = s.yRot * Mth.DEG_TO_RAD * 0.4f;
        this.neck2.yRot = s.yRot * Mth.DEG_TO_RAD * 0.3f;
        this.neck3.xRot = 0.25f + Mth.sin(age * 0.05f) * 0.06f;
        this.head.xRot = 0.1f + s.xRot * Mth.DEG_TO_RAD * 0.5f;
        this.tail1.yRot = Mth.sin(age * 0.08f) * 0.15f;
        this.tail2.yRot = Mth.sin(age * 0.08f - 0.7f) * 0.2f;
        this.tail3.yRot = Mth.sin(age * 0.08f - 1.4f) * 0.25f;
        float a = Mth.sin(s.attackTime * Mth.PI);
        // 머리를 내리꽂듯 들이받는다
        this.neck1.xRot = -0.6f + a * 0.6f;
        this.neck2.xRot = 0.25f + a * 0.3f;
    }
}
