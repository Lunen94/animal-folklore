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
 * 도올 모델 (텍스처 128x64, 렌더 1.7배): 긴 털 덮인 범의 몸에 성난 사람 얼굴과 멧돼지 엄니, 몸보다 긴 세 마디 꼬리.
 * 들이받을 때는 고개를 숙이고 내달린다. 좌표계: Y=24 지면, 앞 -Z.
 */
public class TaowuModel extends EntityModel<PerilRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("taowu"), "main");

    private final ModelPart body, head, tail1, tail2, tail3, fr, fl, hr, hl;

    public TaowuModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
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
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5f, -4.5f, -10.0f, 9.0f, 9.0f, 20.0f),
                PartPose.offset(0.0f, 11.5f, 0.0f));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(58, 0).addBox(-4.0f, -4.0f, -7.0f, 8.0f, 8.0f, 7.0f),
                PartPose.offset(0.0f, -1.0f, -10.0f));
        // 으르렁대는 범 주둥이 (윗니·송곳니가 드러난다) + 아래턱에서 치솟은 멧돼지 엄니
        head.addOrReplaceChild("muzzle", CubeListBuilder.create().texOffs(92, 0).addBox(-3.0f, 0.0f, -3.0f, 6.0f, 3.0f, 3.0f),
                PartPose.offset(0.0f, 1.0f, -6.9f));
        head.addOrReplaceChild("right_tusk", CubeListBuilder.create().texOffs(88, 0).addBox(-0.5f, -4.0f, -0.5f, 1.0f, 4.0f, 1.0f),
                PartPose.offsetAndRotation(-3.4f, 4.3f, -8.8f, -0.25f, 0.0f, -0.35f));
        head.addOrReplaceChild("left_tusk", CubeListBuilder.create().texOffs(88, 0).addBox(-0.5f, -4.0f, -0.5f, 1.0f, 4.0f, 1.0f),
                PartPose.offsetAndRotation(3.4f, 4.3f, -8.8f, -0.25f, 0.0f, 0.35f));
        PartDefinition t1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(16, 29).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 10.0f),
                PartPose.offsetAndRotation(0.0f, -3.0f, 10.0f, -0.2f, 0.0f, 0.0f));
        PartDefinition t2 = t1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(16, 29).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 10.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 10.0f, 0.3f, 0.0f, 0.0f));
        t2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(16, 29).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 10.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 10.0f, 0.3f, 0.0f, 0.0f));
        for (String[] l : new String[][] {{"front_right_leg", "-2.8", "-7"}, {"front_left_leg", "2.8", "-7"}, {"hind_right_leg", "-2.8", "7"}, {"hind_left_leg", "2.8", "7"}}) {
            root.addOrReplaceChild(l[0], CubeListBuilder.create().texOffs(0, 29).mirror(l[1].charAt(0) != '-').addBox(-2.0f, 0.0f, -2.0f, 4.0f, 8.0f, 4.0f),
                    PartPose.offset(Float.parseFloat(l[1]), 16.0f, Float.parseFloat(l[2])));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(PerilRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        float speed = s.mode == 1 ? 1.0f : s.walkAnimationSpeed;
        float pos = s.mode == 1 ? age * 1.2f : s.walkAnimationPos;
        float swing = Mth.cos(pos * 0.6662f) * speed;
        this.fr.xRot = swing * 1.1f;
        this.hl.xRot = swing * 1.1f;
        this.fl.xRot = -swing * 1.1f;
        this.hr.xRot = -swing * 1.1f;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD + (s.mode == 1 ? 0.45f : 0.0f);   // 들이받을 땐 고개를 숙인다
        if (s.mode == 2) this.head.zRot = Mth.sin(age * 0.3f) * 0.2f;            // 멍하니 고개를 흔든다
        this.tail1.yRot = Mth.sin(age * 0.1f) * 0.3f;
        this.tail2.yRot = Mth.sin(age * 0.1f - 0.8f) * 0.4f;
        this.tail3.yRot = Mth.sin(age * 0.1f - 1.6f) * 0.5f;
        float a = Mth.sin(s.attackTime * Mth.PI);
        this.head.xRot += a * 0.5f;
    }
}
