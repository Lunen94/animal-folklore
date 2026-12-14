package com.example.animalfolklore.vermin.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kfolk.client.KfolkRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** 거대 전갈 (64x64): 납작한 몸, 큰 집게 한 쌍, 등 위로 말아 올린 꼬리 마디 4개와 독침, 다리 네 쌍. */
public class ScorpionModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("giant_scorpion"), "main");
    private static final int TAIL = 4;
    private final ModelPart body, rightArm, leftArm, rightPincer, leftPincer;
    private final ModelPart[] tail = new ModelPart[TAIL], rLegs = new ModelPart[4], lLegs = new ModelPart[4];

    public ScorpionModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightPincer = this.rightArm.getChild("pincer");
        this.leftPincer = this.leftArm.getChild("pincer");
        ModelPart p = this.body;
        for (int i = 0; i < TAIL; i++) {
            p = p.getChild("tail" + i);
            this.tail[i] = p;
        }
        for (int i = 0; i < 4; i++) {
            this.rLegs[i] = this.body.getChild("right_leg" + i);
            this.lLegs[i] = this.body.getChild("left_leg" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -2.0f, -5.0f, 8, 4, 10), PartPose.offset(0, 20.0f, 0));
        body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 14).addBox(-3.0f, -1.5f, -3.0f, 6, 3, 3), PartPose.offset(0, 0.5f, -5.0f));
        for (int side = -1; side <= 1; side += 2) {
            PartDefinition arm = body.addOrReplaceChild(side < 0 ? "right_arm" : "left_arm", CubeListBuilder.create().texOffs(20, 14).addBox(-1.0f, -1.0f, -5.0f, 2, 2, 5),
                    PartPose.offsetAndRotation(side * 3.0f, 0.5f, -6.0f, 0, side * -0.5f, 0));
            arm.addOrReplaceChild("pincer", CubeListBuilder.create().texOffs(36, 0).addBox(-1.5f, -1.5f, -4.0f, 3, 3, 4),
                    PartPose.offsetAndRotation(0, 0, -5.0f, 0, side * 0.6f, 0));
        }
        PartDefinition parent = body;
        for (int i = 0; i < TAIL; i++) {
            parent = parent.addOrReplaceChild("tail" + i, CubeListBuilder.create().texOffs(0, 22).addBox(-1.5f, -1.5f, 0, 3, 3, 4),
                    i == 0 ? PartPose.offsetAndRotation(0, -1.0f, 5.0f, 0.7f, 0, 0) : PartPose.offsetAndRotation(0, 0, 4.0f, 0.55f, 0, 0));
        }
        parent.addOrReplaceChild("stinger", CubeListBuilder.create().texOffs(16, 22).addBox(-1.0f, -1.0f, 0, 2, 2, 3), PartPose.offsetAndRotation(0, 0, 4.0f, 0.9f, 0, 0));
        for (int i = 0; i < 4; i++) {
            float z = -3.0f + i * 2.2f;
            body.addOrReplaceChild("right_leg" + i, CubeListBuilder.create().texOffs(40, 14).addBox(-6.0f, -0.5f, -0.5f, 6, 1, 1), PartPose.offsetAndRotation(-4.0f, 1.0f, z, 0, 0, -0.5f));
            body.addOrReplaceChild("left_leg" + i, CubeListBuilder.create().texOffs(40, 14).mirror().addBox(0, -0.5f, -0.5f, 6, 1, 1), PartPose.offsetAndRotation(4.0f, 1.0f, z, 0, 0, 0.5f));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, move = Math.min(1.0f, s.walkAnimationSpeed * 1.5f), pos = s.walkAnimationPos;
        float atk = Mth.sin(s.attackTime * Mth.PI);
        this.tail[0].xRot = 0.7f + atk * 0.5f;                       // 찌를 때 꼬리를 앞으로 내리꽂는다
        for (int i = 1; i < TAIL; i++) this.tail[i].xRot = 0.55f + atk * 0.25f + Mth.sin(t * 0.1f + i) * 0.04f;
        float snap = s.hunting ? Mth.sin(t * 0.6f) * 0.25f : 0;
        this.rightPincer.yRot = -0.6f - snap;
        this.leftPincer.yRot = 0.6f + snap;
        this.rightArm.xRot = -atk * 0.4f;
        this.leftArm.xRot = -atk * 0.4f;
        for (int i = 0; i < 4; i++) {
            float step = Mth.cos(pos * 1.4f + i * 1.6f) * 0.4f * move;
            this.rLegs[i].yRot = step;
            this.lLegs[i].yRot = -step;
        }
    }
}
