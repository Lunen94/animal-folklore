package com.example.animalfolklore.nightfolk.client;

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
 * 그슨새 모델 (텍스처 64x64): 짚을 세 겹으로 엮은 주젱이가 원뿔처럼 내려오고, 맨 위 고깔 아래 시커먼 얼굴 구멍에
 * 하얀 눈 둘과 작은 부리. 밑으로 가는 새 다리 둘이 보인다. 좌표계: Y=24 지면, 앞 -Z.
 */
public class GusnsaeModel extends EntityModel<NightfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("gusnsae"), "main");

    private final ModelPart body, tier1, tier2, tier3, rightLeg, leftLeg;

    public GusnsaeModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.tier1 = this.body.getChild("tier1");
        this.tier2 = this.body.getChild("tier2");
        this.tier3 = this.body.getChild("tier3");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0f, 20.0f, 0.0f));
        body.addOrReplaceChild("tier1", CubeListBuilder.create().texOffs(0, 32).addBox(-6.0f, 0.0f, -6.0f, 12.0f, 5.0f, 12.0f),
                PartPose.offset(0.0f, -5.0f, 0.0f));
        body.addOrReplaceChild("tier2", CubeListBuilder.create().texOffs(0, 49).addBox(-5.0f, 0.0f, -5.0f, 10.0f, 5.0f, 10.0f),
                PartPose.offset(0.0f, -9.0f, 0.0f));
        PartDefinition t3 = body.addOrReplaceChild("tier3", CubeListBuilder.create().texOffs(0, 19).addBox(-4.0f, 0.0f, -4.0f, 8.0f, 5.0f, 8.0f),
                PartPose.offset(0.0f, -13.0f, 0.0f));
        // 얼굴 구멍에서 삐죽 나온 부리
        t3.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(8, 0).addBox(-0.5f, 0.0f, -2.0f, 1.0f, 1.0f, 2.0f),
                PartPose.offset(0.0f, 3.0f, -4.0f));
        // 고깔과 꼭지
        PartDefinition cap = body.addOrReplaceChild("cap", CubeListBuilder.create().texOffs(16, 0).addBox(-2.5f, 0.0f, -2.5f, 5.0f, 5.0f, 5.0f),
                PartPose.offset(0.0f, -17.0f, 0.0f));
        cap.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(36, 0).addBox(-1.0f, -3.0f, -1.0f, 2.0f, 3.0f, 2.0f),
                PartPose.rotation(0.0f, 0.0f, 0.15f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 4.0f, 1.0f),
                PartPose.offset(-1.5f, 20.0f, 0.0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 4.0f, 1.0f),
                PartPose.offset(1.5f, 20.0f, 0.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(NightfolkRenderState s) {
        super.setupAnim(s);
        float swing = Mth.cos(s.walkAnimationPos * 0.9f) * s.walkAnimationSpeed;
        this.rightLeg.xRot = swing * 1.2f;
        this.leftLeg.xRot = -swing * 1.2f;
        // 걸을 때 짚이 사락사락 흔들린다
        float sway = Mth.sin(s.walkAnimationPos * 0.9f) * s.walkAnimationSpeed * 0.12f + Mth.sin(s.ageInTicks * 0.07f) * 0.02f;
        this.body.zRot = sway;
        this.tier1.yRot = Mth.sin(s.ageInTicks * 0.05f) * 0.05f;
        this.tier2.yRot = -this.tier1.yRot;
        this.body.yRot = s.yRot * Mth.DEG_TO_RAD * 0.3f;
        // 덮칠 때 짚을 활짝 펼친다
        float a = Mth.sin(s.attackTime * Mth.PI);
        this.tier1.xScale = this.tier1.zScale = 1.0f + a * 0.35f;
        this.tier2.xScale = this.tier2.zScale = 1.0f + a * 0.25f;
        this.body.xRot = a * 0.3f;
    }
}
