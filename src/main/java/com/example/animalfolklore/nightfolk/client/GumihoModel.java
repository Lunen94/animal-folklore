package com.example.animalfolklore.nightfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 구미호 모델 (텍스처 128x64): 한 모델에 두 모습이 들어 있고 {@code fox}에 따라 한쪽만 보인다.
 * <ul>
 *   <li>미인: 백옥 같은 흰 피부, 다홍 치마, 연분홍 저고리, 허리까지 오는 검은 머리에 붉은 댕기. 소매에 두 손을 모은 채 미끄러지듯 걷는다.</li>
 *   <li>본모습: 눈처럼 흰 털의 큰 여우, 다리 끝과 귀 끝은 짙은 회보라. 등 뒤로 꼬리 아홉 개가 부채처럼 펼쳐진다.</li>
 * </ul>
 * 좌표계: Y=24 지면, 앞 -Z.
 */
public class GumihoModel extends EntityModel<NightfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("gumiho"), "main");
    private static final int TAILS = 9;

    private final ModelPart all, human, fox;
    private final ModelPart hHead, hRightArm, hLeftArm, hSkirt, hBraid;
    private final ModelPart fHead, fBody, fFrontRight, fFrontLeft, fHindRight, fHindLeft;
    private final ModelPart[] tails = new ModelPart[TAILS];

    public GumihoModel(ModelPart root) {
        super(root);
        this.all = root.getChild("all");
        this.human = this.all.getChild("human");
        this.fox = this.all.getChild("fox");
        this.hHead = this.human.getChild("head");
        this.hBraid = this.human.getChild("braid");
        this.hRightArm = this.human.getChild("right_arm");
        this.hLeftArm = this.human.getChild("left_arm");
        this.hSkirt = this.human.getChild("skirt");
        this.fBody = this.fox.getChild("body");
        this.fHead = this.fox.getChild("head");
        this.fFrontRight = this.fox.getChild("front_right");
        this.fFrontLeft = this.fox.getChild("front_left");
        this.fHindRight = this.fox.getChild("hind_right");
        this.fHindLeft = this.fox.getChild("hind_left");
        for (int i = 0; i < TAILS; i++) this.tails[i] = this.fox.getChild("tail" + i);
    }

    private static float tailSpread(int i) {
        return (i - (TAILS - 1) / 2.0f) * 0.27f;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition all = root.addOrReplaceChild("all", CubeListBuilder.create(), PartPose.ZERO);

        // ---- 미인
        PartDefinition human = all.addOrReplaceChild("human", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition head = human.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f)
                        .texOffs(32, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, new CubeDeformation(0.4f)),
                PartPose.offset(0.0f, 4.0f, 0.0f));
        head.addOrReplaceChild("hair_back", CubeListBuilder.create().texOffs(0, 16).addBox(-4.0f, 0.0f, 0.0f, 8.0f, 14.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -1.0f, 3.9f, 0.06f, 0.0f, 0.0f));
        human.addOrReplaceChild("braid", CubeListBuilder.create().texOffs(18, 16).addBox(-1.0f, 0.0f, 0.0f, 2.0f, 12.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 4.0f, 3.2f, 0.12f, 0.0f, 0.0f));
        human.addOrReplaceChild("body", CubeListBuilder.create().texOffs(24, 16).addBox(-4.0f, 0.0f, -2.0f, 8.0f, 7.0f, 4.0f),
                PartPose.offset(0.0f, 4.0f, 0.0f));
        human.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(0, 32).addBox(-5.0f, 0.0f, -3.0f, 10.0f, 13.0f, 6.0f),
                PartPose.offset(0.0f, 11.0f, 0.0f));
        human.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(48, 16).addBox(-1.5f, -1.0f, -1.5f, 3.0f, 11.0f, 3.0f),
                PartPose.offset(-5.5f, 5.0f, 0.0f));
        human.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(48, 16).mirror().addBox(-1.5f, -1.0f, -1.5f, 3.0f, 11.0f, 3.0f),
                PartPose.offset(5.5f, 5.0f, 0.0f));

        // ---- 본모습: 아홉 꼬리 여우
        PartDefinition fox = all.addOrReplaceChild("fox", CubeListBuilder.create(), PartPose.ZERO);
        fox.addOrReplaceChild("body", CubeListBuilder.create().texOffs(64, 0).addBox(-3.5f, 0.0f, -7.0f, 7.0f, 7.0f, 14.0f),
                PartPose.offset(0.0f, 10.0f, 0.0f));
        PartDefinition fhead = fox.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(64, 22).addBox(-3.0f, -3.0f, -5.0f, 6.0f, 5.0f, 5.0f)
                        .texOffs(88, 22).addBox(-1.5f, 0.0f, -8.0f, 3.0f, 2.0f, 3.0f),
                PartPose.offset(0.0f, 9.0f, -7.0f));
        fhead.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(100, 22).addBox(-1.0f, -3.0f, -0.5f, 2.0f, 3.0f, 1.0f),
                PartPose.offset(-2.0f, -3.0f, -2.5f));
        fhead.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(100, 22).mirror().addBox(-1.0f, -3.0f, -0.5f, 2.0f, 3.0f, 1.0f),
                PartPose.offset(2.0f, -3.0f, -2.5f));
        CubeListBuilder leg = CubeListBuilder.create().texOffs(64, 34).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 7.0f, 2.0f);
        fox.addOrReplaceChild("front_right", leg, PartPose.offset(-2.0f, 17.0f, -5.0f));
        fox.addOrReplaceChild("front_left", leg, PartPose.offset(2.0f, 17.0f, -5.0f));
        fox.addOrReplaceChild("hind_right", leg, PartPose.offset(-2.0f, 17.0f, 5.0f));
        fox.addOrReplaceChild("hind_left", leg, PartPose.offset(2.0f, 17.0f, 5.0f));
        for (int i = 0; i < TAILS; i++) {
            fox.addOrReplaceChild("tail" + i, CubeListBuilder.create().texOffs(72, 34).addBox(-1.5f, -12.0f, -1.5f, 3.0f, 12.0f, 3.0f),
                    PartPose.offsetAndRotation(0.0f, 12.0f, 7.0f, -0.45f, 0.0f, tailSpread(i)));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(NightfolkRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        boolean isFox = s.fox;
        this.human.visible = !isFox;
        this.fox.visible = isFox;
        float swing = s.walkAnimationPos, speed = s.walkAnimationSpeed;
        float atk = Mth.sin(s.attackTime * Mth.PI);

        if (!isFox) {
            // 미끄러지듯 걷는다: 치맛자락이 살짝 흔들리고, 소매에 두 손을 모은다
            this.all.y = Mth.sin(age * 0.1f) * 0.4f;
            this.hSkirt.xRot = Mth.sin(swing * 0.5f) * speed * 0.15f;
            this.hSkirt.zRot = Mth.sin(age * 0.06f) * 0.02f;
            this.hBraid.xRot = 0.12f + Mth.sin(age * 0.08f) * 0.05f + speed * 0.3f;
            this.hHead.yRot = s.yRot * Mth.DEG_TO_RAD;
            this.hHead.xRot = s.xRot * Mth.DEG_TO_RAD;
            this.hHead.zRot = Mth.sin(age * 0.04f) * 0.05f;      // 고개를 살짝 갸웃
            this.hRightArm.xRot = -0.95f - atk * 0.9f;
            this.hLeftArm.xRot = -0.95f - atk * 0.9f;
            this.hRightArm.yRot = -0.5f;
            this.hLeftArm.yRot = 0.5f;
            this.hRightArm.zRot = 0.0f;
            this.hLeftArm.zRot = 0.0f;
            return;
        }

        // 본모습: 네 발로 달리고, 꼬리 아홉이 부채처럼 하늘거린다
        this.all.y = 0.0f;
        this.fHead.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.fHead.xRot = s.xRot * Mth.DEG_TO_RAD + atk * 0.5f;
        float run = Mth.cos(swing * 0.6662f) * 1.4f * speed;
        this.fFrontRight.xRot = run;
        this.fHindLeft.xRot = run;
        this.fFrontLeft.xRot = -run;
        this.fHindRight.xRot = -run;
        this.fBody.xRot = -atk * 0.2f;
        for (int i = 0; i < TAILS; i++) {
            ModelPart t = this.tails[i];
            float phase = age * 0.07f + i * 0.7f;
            t.zRot = tailSpread(i) + Mth.sin(phase) * 0.05f;
            t.xRot = -0.45f - Math.abs(i - (TAILS - 1) / 2.0f) * 0.04f + Mth.cos(phase * 0.8f) * 0.05f - speed * 0.25f;
        }
    }
}
