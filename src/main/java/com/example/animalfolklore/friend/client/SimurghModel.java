package com.example.animalfolklore.friend.client;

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
 * 시무르그 모델 (텍스처 128x64, 렌더 1.6배): 청록·금빛 깃털의 신조. 굽은 목, 볏, 두 마디 날개,
 * 공작처럼 길게 늘어진 세 갈래 꽁지깃. 땅에서는 날개를 접고, 날 때는 크게 퍼덕인다. 좌표계: Y=24 지면, 앞 -Z.
 */
public class SimurghModel extends EntityModel<FriendRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("simurgh"), "main");

    private final ModelPart body, neck, head, rightWing, leftWing, rightOuter, leftOuter, tailMid, tailL, tailR, rightLeg, leftLeg;

    public SimurghModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
        this.rightOuter = this.rightWing.getChild("right_outer");
        this.leftOuter = this.leftWing.getChild("left_outer");
        this.tailMid = this.body.getChild("tail_mid");
        this.tailL = this.body.getChild("tail_left");
        this.tailR = this.body.getChild("tail_right");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -4.0f, -7.0f, 8.0f, 8.0f, 14.0f),
                PartPose.offsetAndRotation(0.0f, 13.0f, 0.0f, -0.15f, 0.0f, 0.0f));
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(44, 0).addBox(-2.0f, -6.0f, -2.0f, 4.0f, 6.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, -2.0f, -6.0f, 0.35f, 0.0f, 0.0f));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(60, 0).addBox(-2.5f, -5.0f, -4.0f, 5.0f, 5.0f, 6.0f)
                        .texOffs(86, 0).addBox(-1.0f, -3.5f, -7.0f, 2.0f, 3.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -6.0f, 0.0f, -0.35f, 0.0f, 0.0f));
        head.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(96, 0).addBox(-0.5f, -3.0f, 0.0f, 1.0f, 3.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, -4.5f, -1.0f, -0.9f, 0.0f, 0.0f));
        PartDefinition rw = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 22).addBox(-16.0f, -0.5f, -3.0f, 16.0f, 1.0f, 10.0f),
                PartPose.offset(-4.0f, -3.0f, -3.0f));
        rw.addOrReplaceChild("right_outer", CubeListBuilder.create().texOffs(0, 33).addBox(-14.0f, -0.5f, -3.0f, 14.0f, 1.0f, 8.0f),
                PartPose.offset(-16.0f, 0.0f, 0.0f));
        PartDefinition lw = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(0.0f, -0.5f, -3.0f, 16.0f, 1.0f, 10.0f),
                PartPose.offset(4.0f, -3.0f, -3.0f));
        lw.addOrReplaceChild("left_outer", CubeListBuilder.create().texOffs(0, 33).mirror().addBox(0.0f, -0.5f, -3.0f, 14.0f, 1.0f, 8.0f),
                PartPose.offset(16.0f, 0.0f, 0.0f));
        body.addOrReplaceChild("tail_mid", CubeListBuilder.create().texOffs(52, 22).addBox(-2.0f, -0.5f, 0.0f, 4.0f, 1.0f, 20.0f),
                PartPose.offsetAndRotation(0.0f, -1.0f, 6.0f, -0.25f, 0.0f, 0.0f));
        body.addOrReplaceChild("tail_left", CubeListBuilder.create().texOffs(52, 22).mirror().addBox(-2.0f, -0.5f, 0.0f, 4.0f, 1.0f, 20.0f),
                PartPose.offsetAndRotation(2.0f, -1.5f, 6.0f, -0.2f, 0.35f, 0.0f));
        body.addOrReplaceChild("tail_right", CubeListBuilder.create().texOffs(52, 22).addBox(-2.0f, -0.5f, 0.0f, 4.0f, 1.0f, 20.0f),
                PartPose.offsetAndRotation(-2.0f, -1.5f, 6.0f, -0.2f, -0.35f, 0.0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(100, 22).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 7.0f, 2.0f),
                PartPose.offset(-2.0f, 17.0f, 1.0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(100, 22).mirror().addBox(-1.0f, 0.0f, -1.0f, 2.0f, 7.0f, 2.0f),
                PartPose.offset(2.0f, 17.0f, 1.0f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(FriendRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD * 0.6f;
        this.neck.yRot = s.yRot * Mth.DEG_TO_RAD * 0.4f;
        this.head.xRot = -0.35f + s.xRot * Mth.DEG_TO_RAD;
        if (s.flying) {
            float flap = Mth.sin(age * 0.35f);
            this.rightOuter.visible = this.leftOuter.visible = true;
            this.rightWing.zRot = flap * 0.55f;
            this.leftWing.zRot = -flap * 0.55f;
            this.rightOuter.zRot = flap * 0.4f;
            this.leftOuter.zRot = -flap * 0.4f;
            this.rightWing.yRot = this.leftWing.yRot = 0.0f;
            this.body.y = 13.0f + Mth.cos(age * 0.35f) * 1.0f;
            this.rightLeg.xRot = this.leftLeg.xRot = 0.9f;
        } else {
            // 날개를 뒤로 접어 등 위에 포갠다 (바깥 마디는 안쪽 마디 밑에 숨긴다)
            this.rightWing.yRot = 1.4f;
            this.leftWing.yRot = -1.4f;
            this.rightWing.zRot = -0.3f;
            this.leftWing.zRot = 0.3f;
            this.rightOuter.visible = this.leftOuter.visible = false;
            this.body.y = 13.0f;
            float walk = Mth.cos(s.walkAnimationPos * 0.8f) * 0.9f * s.walkAnimationSpeed;
            this.rightLeg.xRot = walk;
            this.leftLeg.xRot = -walk;
        }
        float sway = Mth.sin(age * 0.08f) * 0.06f;
        this.tailMid.yRot = sway;
        this.tailL.yRot = 0.35f + sway;
        this.tailR.yRot = -0.35f + sway;
    }
}
